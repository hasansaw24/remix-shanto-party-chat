package com.example

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.test.core.app.ApplicationProvider
import com.example.data.findActivity
import com.example.data.formatCredentialErrorMessage
import com.example.data.formatSha1Fingerprint
import com.example.data.isConfigurationOrServiceCancellation
import com.example.data.isReauthOrSignatureError
import com.example.data.isValidWebClientId
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.File
import java.security.KeyStore
import java.util.Base64

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AuthFlowTest {

    private fun resolveProjectFile(relativePath: String): File {
        val candidates = listOf(
            File(relativePath),
            File("..", relativePath),
        )
        return candidates.firstOrNull { it.exists() }
            ?: error("Could not locate $relativePath from ${File(".").absolutePath}")
    }

    @Test
    fun `user dismissal cancellation stays quiet while Play Services errors are surfaced`() {
        assertFalse(isConfigurationOrServiceCancellation(""))
        assertFalse(isConfigurationOrServiceCancellation("Activity is cancelled by the user."))
        assertFalse(isConfigurationOrServiceCancellation("Passkey retrieval was canceled by the user"))

        assertTrue(isConfigurationOrServiceCancellation("[16] Account reauth failed."))
        assertTrue(isConfigurationOrServiceCancellation("[28433] Cannot find a matching credential"))
        assertTrue(isConfigurationOrServiceCancellation("DEVELOPER_ERROR"))
    }

    @Test
    fun `reauth and signature error classification matches code 16 and SHA mismatches`() {
        assertTrue(isReauthOrSignatureError("[16] Account reauth failed."))
        assertTrue(isReauthOrSignatureError("10: Developer error"))
        assertTrue(isReauthOrSignatureError("[10]"))
        assertTrue(isReauthOrSignatureError("UNREGISTERED_ON_API_CONSOLE"))
        assertTrue(isReauthOrSignatureError("[28433] Cannot find a matching credential"))
        assertFalse(isReauthOrSignatureError("Temporary network unavailable"))
    }

    @Test
    fun `reauth error message guides user cleanly without crashing`() {
        val reauthMsg = formatCredentialErrorMessage("[16] Account reauth failed.", isReauthOrSignature = true)
        assertTrue(reauthMsg.contains("Account reauth failed"))
        assertTrue(reauthMsg.contains("Cached sign-in state was cleared"))
        assertTrue(reauthMsg.contains("SHA-1"))

        val genericMsg = formatCredentialErrorMessage("Temporary error", isReauthOrSignature = false)
        assertTrue(genericMsg.contains("Temporary error"))
    }

    @Test
    fun `web client ID validation rejects blanks and non-OAuth strings`() {
        assertFalse(isValidWebClientId(""))
        assertFalse(isValidWebClientId("   "))
        assertFalse(isValidWebClientId("12345-not-a-client-id"))
        assertTrue(isValidWebClientId("695116030546-k0d6prde3hml2m41ubhrhki940t00bbe.apps.googleusercontent.com"))
    }

    @Test
    fun `findActivity unwraps nested ContextWrappers safely`() {
        assertNull((null as Context?).findActivity())

        val appContext = ApplicationProvider.getApplicationContext<Context>()
        assertNull(appContext.findActivity())

        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        val wrapped = ContextWrapper(ContextWrapper(activity))
        assertEquals(activity, wrapped.findActivity())
    }

    @Test
    fun `formatSha1Fingerprint produces uppercase colon-separated 20-byte digest`() {
        val formatted = formatSha1Fingerprint("voxparty-cert-fixture".toByteArray(Charsets.UTF_8))
        val parts = formatted.split(":")
        assertEquals(20, parts.size)
        assertTrue(parts.all { it.length == 2 && it.all { ch -> ch in '0'..'9' || ch in 'A'..'F' } })
    }

    @Test
    fun `google-services json matches package name, web client ID, and keystore SHA-1`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val gsFile = resolveProjectFile("app/google-services.json")
        val json = JSONObject(gsFile.readText(Charsets.UTF_8))
        val client = json.getJSONArray("client").getJSONObject(0)

        val expectedPackage = client
            .getJSONObject("client_info")
            .getJSONObject("android_client_info")
            .getString("package_name")
        assertEquals("com.aistudio.shantoparty.bdqrmx", expectedPackage)

        val oauthClients = client.getJSONArray("oauth_client")
        var webClientId: String? = null
        val registeredSha1s = mutableSetOf<String>()
        for (i in 0 until oauthClients.length()) {
            val item = oauthClients.getJSONObject(i)
            when (item.getInt("client_type")) {
                3 -> webClientId = item.getString("client_id")
                1 -> {
                    val info = item.getJSONObject("android_info")
                    if (info.getString("package_name") == expectedPackage) {
                        registeredSha1s += info.getString("certificate_hash").lowercase().replace(":", "")
                    }
                }
            }
        }

        assertTrue("Missing client_type=3 Web OAuth client in google-services.json", !webClientId.isNullOrBlank())
        assertTrue("Invalid Web OAuth client format", isValidWebClientId(webClientId!!))
        assertEquals(webClientId, context.getString(R.string.default_web_client_id))
        assertTrue("No Android OAuth SHA-1 found for $expectedPackage", registeredSha1s.isNotEmpty())

        // Verify debug.keystore.base64 (used by CI fallback) matches google-services.json SHA-1
        val b64File = resolveProjectFile("debug.keystore.base64")
        val cleanB64 = b64File.readText(Charsets.UTF_8).replace(Regex("\\s+"), "")
        val ksBytes = Base64.getDecoder().decode(cleanB64)
        val ks = KeyStore.getInstance(KeyStore.getDefaultType())
        ks.load(ByteArrayInputStream(ksBytes), "android".toCharArray())
        val cert = ks.getCertificate("androiddebugkey")
        val repoSha1 = formatSha1Fingerprint(cert.encoded).lowercase().replace(":", "")
        assertTrue(
            "debug.keystore.base64 SHA-1 ($repoSha1) must match google-services.json ($registeredSha1s)",
            repoSha1 in registeredSha1s,
        )
    }
}
