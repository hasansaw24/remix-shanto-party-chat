package com.example.data

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
): Job? {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return null
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return null
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return null
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    return scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                withTimeout(AUTH_SIGN_IN_TIMEOUT_MS) {
                    Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                }
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: TimeoutCancellationException) {
            Log.w("Auth", "Auto sign-in timed out: ${e.message}")
            onUnauthenticated()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onAuthCancelled: () -> Unit = {},
): Job? {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Google Sign-In without an Activity context.")
        return null
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found.")
        return null
    }
    if (clientId.isBlank()) {
        onAuthError("Google Sign-In configuration invalid: default_web_client_id is empty.")
        return null
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    return scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                withTimeout(AUTH_SIGN_IN_TIMEOUT_MS) {
                    Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                }
                if (Firebase.auth.currentUser != null) {
                    onAuthSuccess()
                } else {
                    onAuthError("Google account was verified, but Firebase session could not be established.")
                }
            } else {
                onAuthError("Unexpected credential type returned by Google (${cred.type}).")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e("Auth", "Firebase signInWithCredential timed out", e)
            onAuthError("Sign-in timed out while contacting Firebase. Check your internet connection and try again.")
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            val detail = e.errorMessage?.toString().orEmpty().ifBlank { e.message.orEmpty() }
            if (isConfigurationOrServiceCancellation(detail)) {
                onAuthError("Google Sign-In was interrupted by Google Play Services: $detail")
            } else {
                onAuthCancelled()
            }
        } catch (e: NoCredentialException) {
            Log.w("Auth", "No Google credential available: ${e.message}", e)
            onAuthError("No Google account available for sign-in. Add a Google account in device Settings and try again.")
        } catch (e: GoogleIdTokenParsingException) {
            Log.e("Auth", "Invalid Google ID token response", e)
            onAuthError("Could not verify Google account token (${e.localizedMessage ?: "parse error"}). Please retry.")
        } catch (e: GetCredentialException) {
            Log.e("Auth", "Credential Manager error type=${e.type} message=${e.errorMessage}", e)
            val detail = e.errorMessage?.toString().orEmpty().ifBlank { e.localizedMessage ?: e.type }
            onAuthError("Google Sign-In failed ($detail). Verify Google Play Services and Firebase OAuth setup.")
        } catch (e: FirebaseAuthException) {
            Log.e("Auth", "FirebaseAuthException code=${e.errorCode} message=${e.message}", e)
            onAuthError("Firebase sign-in failed [${e.errorCode}]: ${e.localizedMessage ?: "Please try again."}")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Sign in failed. Please try again.")
        }
    }
}

private const val AUTH_SIGN_IN_TIMEOUT_MS = 30_000L

private fun isConfigurationOrServiceCancellation(detail: String): Boolean {
    if (detail.isBlank()) return false
    val lower = detail.lowercase()
    // Plain user dismissal (Back press / tapping outside chooser) should stay quiet.
    if (lower.contains("cancelled by the user") || lower.contains("canceled by the user")) {
        return false
    }
    return lower.contains("[") ||
        lower.contains("reauth") ||
        lower.contains("developer") ||
        lower.contains("mismatch") ||
        lower.contains("blocked") ||
        lower.contains("failed") ||
        lower.contains("error")
}

fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {},
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
