package com.example.data

import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.abs

class ShantoManagementRepository(private val base: ShantoRepository) {
    private val db: FirebaseFirestore get() = base.db

    private fun <T> Flow<T>.logErr(op: OperationType, path: String): Flow<T> =
        this.catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val toLog = fsError ?: (error as? Exception)
            if (toLog != null) handleFirestoreError(toLog, op, path)
            throw error
        }

    // ---- ROLE APPLICATIONS (ALL 5 ROLES) ----
    fun observeMyApplications(uid: String): Flow<List<RoleApplication>> =
        db.collection("role_applications")
            .whereEqualTo("applicantId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(RoleApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .logErr(OperationType.LIST, "role_applications")

    fun observePendingApplications(): Flow<List<RoleApplication>> =
        db.collection("role_applications")
            .whereEqualTo("status", "PENDING")
            .snapshots()
            .map { snap ->
                snap.toObjects(RoleApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .logErr(OperationType.LIST, "role_applications")

    suspend fun submitRoleApplication(
        profile: UserProfile,
        requestedRole: UserRole,
        agencyName: String,
        region: String,
        experience: String,
        motivation: String,
        contactHandle: String,
    ): Result<Unit> {
        val path = "role_applications"
        return try {
            val uid = base.requireUserId()
            require(region.trim().length >= 2) { "Region is required" }
            require(experience.trim().length >= 4) { "Please describe your experience (4+ chars)" }
            require(motivation.trim().length >= 4) { "Please add your motivation (4+ chars)" }
            val payload = mutableMapOf<String, Any>(
                "applicantId" to uid,
                "applicantName" to profile.displayName.ifBlank { "Applicant" }.take(60),
                "applicantUniqueId" to profile.uniqueUserId.ifBlank { "SP-000000" }.take(24),
                "requestedRole" to requestedRole.name,
                "region" to region.trim().take(60),
                "experience" to experience.trim().take(500),
                "motivation" to motivation.trim().take(500),
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (agencyName.trim().isNotBlank()) payload["agencyName"] = agencyName.trim().take(80)
            if (contactHandle.trim().isNotBlank()) payload["contactHandle"] = contactHandle.trim().take(80)
            db.collection("role_applications").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun reviewApplication(
        actor: UserProfile,
        application: RoleApplication,
        approve: Boolean,
        reviewNote: String,
    ): Result<Unit> {
        val path = "role_applications/${application.id}"
        return try {
            val uid = base.requireUserId()
            val newStatus = if (approve) "APPROVED" else "REJECTED"
            val batch = db.batch()
            batch.update(
                db.collection("role_applications").document(application.id),
                mapOf(
                    "status" to newStatus,
                    "reviewedBy" to uid,
                    "reviewNote" to reviewNote.trim().ifBlank { if (approve) "Approved by ${actor.parsedRole.titleEn}" else "Rejected" }.take(300),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )

            if (approve) {
                val targetUid = application.applicantId
                if (actor.parsedRole == UserRole.SUPER_ADMIN) {
                    batch.set(
                        db.collection("admins").document(targetUid),
                        mapOf(
                            "userId" to targetUid,
                            "role" to application.requestedRole,
                            "displayName" to application.applicantName.ifBlank { "Staff" }.take(60),
                            "appointedBy" to uid,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
                batch.update(
                    db.collection("users").document(targetUid),
                    mapOf(
                        "role" to application.requestedRole,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()
            writeAdminLog(
                actor,
                action = "APP_${newStatus}_${application.requestedRole}",
                targetId = application.applicantId,
                details = "${application.applicantName} -> ${application.requestedRole} ($newStatus)",
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ---- SUPER ADMIN / ADMIN CONTROLS ----
    suspend fun appointRoleDirectly(actor: UserProfile, target: UserProfile, role: UserRole): Result<Unit> {
        val path = "admins/${target.userId}"
        return try {
            val uid = base.requireUserId()
            db.collection("admins").document(target.userId).set(
                mapOf(
                    "userId" to target.userId,
                    "role" to role.name,
                    "displayName" to target.displayName.take(60),
                    "appointedBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            db.collection("users").document(target.userId).update(
                mapOf(
                    "role" to role.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAdminLog(actor, "APPOINT_ROLE", target.userId, "Set ${target.displayName} role to ${role.name}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun superAdminAdjustUser(
        actor: UserProfile,
        target: UserProfile,
        newCoins: Long,
        newVipLevel: Long,
        blocked: Boolean,
    ): Result<Unit> {
        val path = "users/${target.userId}"
        return try {
            base.requireUserId()
            val requestedCoins = newCoins.coerceIn(0L, 100_000_000L)
            val safeDelta = (requestedCoins - target.coins).coerceIn(-1_000_000L, 10_000_000L)
            val safeCoins = (target.coins + safeDelta).coerceIn(0L, 100_000_000L)
            val actualDelta = safeCoins - target.coins
            val safeVip = newVipLevel.coerceIn(1L, 10L)
            val batch = db.batch()
            batch.update(
                db.collection("users").document(target.userId),
                mapOf(
                    "coins" to safeCoins,
                    "vipLevel" to safeVip,
                    "blocked" to blocked,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            if (actualDelta != 0L) {
                batch.set(
                    db.collection("coin_transactions").document(),
                    mapOf(
                        "userId" to target.userId,
                        "delta" to actualDelta,
                        "txType" to "ADMIN_ADJUST",
                        "note" to "Adjusted by ${actor.parsedRole.titleEn}".take(200),
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()
            writeAdminLog(actor, "USER_CONTROL", target.userId, "Coins=$safeCoins, VIP=$safeVip, Blocked=$blocked")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminToggleUserBlock(actor: UserProfile, target: UserProfile, blocked: Boolean): Result<Unit> {
        val path = "users/${target.userId}"
        return try {
            base.requireUserId()
            db.collection("users").document(target.userId).update(
                mapOf(
                    "blocked" to blocked,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAdminLog(actor, if (blocked) "USER_BLOCK" else "USER_UNBLOCK", target.userId, target.displayName)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createOrUpdateGift(
        actor: UserProfile,
        nameEn: String,
        nameBn: String,
        emoji: String,
        coinCost: Long,
        vipRequired: Long,
    ): Result<Unit> {
        val path = "gifts"
        return try {
            base.requireUserId()
            require(nameEn.isNotBlank() && nameBn.isNotBlank()) { "Gift names required" }
            val doc = db.collection("gifts").document()
            doc.set(
                mapOf(
                    "nameEn" to nameEn.trim().take(40),
                    "nameBn" to nameBn.trim().take(60),
                    "emoji" to emoji.trim().ifBlank { "🎁" }.take(12),
                    "coinCost" to coinCost.coerceIn(1L, 10_000L),
                    "category" to "CUSTOM",
                    "vipRequired" to vipRequired.coerceIn(1L, 10L),
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAdminLog(actor, "CREATE_GIFT", doc.id, "$nameEn ($coinCost coins)")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveVipConfig(actor: UserProfile, tier: VipConfig): Result<Unit> {
        val path = "vip_config/vip_${tier.level}"
        return try {
            base.requireUserId()
            val safeLevel = tier.level.coerceIn(1L, 10L)
            db.collection("vip_config").document("vip_$safeLevel").set(
                mapOf(
                    "level" to safeLevel,
                    "titleEn" to tier.titleEn.trim().ifBlank { "VIP $safeLevel" }.take(40),
                    "titleBn" to tier.titleBn.trim().ifBlank { "VIP $safeLevel" }.take(60),
                    "badgeEmoji" to tier.badgeEmoji.trim().ifBlank { "👑" }.take(12),
                    "minCoins" to tier.minCoins.coerceAtLeast(0L),
                    "perks" to tier.perks.trim().ifBlank { "Exclusive VIP perks" }.take(200),
                    "active" to tier.active,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAdminLog(actor, "UPDATE_VIP", "vip_$safeLevel", "${tier.titleEn.ifBlank { "VIP $safeLevel" }} (min ${tier.minCoins})")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveGameConfig(actor: UserProfile, gameId: String, config: GameConfig): Result<Unit> {
        val safeGameId = gameId.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "game_custom" }.take(128)
        val path = "game_config/$safeGameId"
        return try {
            base.requireUserId()
            db.collection("game_config").document(safeGameId).set(
                mapOf(
                    "nameEn" to config.nameEn.trim().ifBlank { "Mini Game" }.take(40),
                    "nameBn" to config.nameBn.trim().ifBlank { "Mini Game" }.take(60),
                    "entryCoins" to config.entryCoins.coerceIn(0L, 10000L),
                    "maxWinCoins" to config.maxWinCoins.coerceIn(1L, 100000L),
                    "active" to config.active,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAdminLog(actor, "UPDATE_GAME", safeGameId, "${config.nameEn.ifBlank { "Mini Game" }} (active=${config.active})")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // ---- AGENCIES & HOSTS (BD MANAGER + AGENCY MANAGER) ----
    fun observeAgencies(): Flow<List<Agency>> =
        db.collection("agencies")
            .whereEqualTo("status", "ACTIVE")
            .snapshots()
            .map { snap -> snap.toObjects(Agency::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logErr(OperationType.LIST, "agencies")

    fun observeAgencyHosts(agencyId: String, uid: String): Flow<List<AgencyHost>> =
        db.collection("agencies").document(agencyId).collection("hosts")
            .whereEqualTo("managerId", uid)
            .snapshots()
            .map { snap -> snap.toObjects(AgencyHost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logErr(OperationType.LIST, "agencies/$agencyId/hosts")

    suspend fun registerAgency(
        actor: UserProfile,
        name: String,
        region: String,
    ): Result<String> {
        val path = "agencies"
        return try {
            val uid = base.requireUserId()
            val cleanName = name.trim().take(80)
            require(cleanName.length >= 2) { "Agency name required" }
            val code = "AG-BD-${(abs((cleanName + uid).hashCode()) % 9000) + 1000}"
            val docRef = db.collection("agencies").document()
            docRef.set(
                mapOf(
                    "agencyCode" to code,
                    "name" to cleanName,
                    "region" to region.trim().ifBlank { "Bangladesh" }.take(60),
                    "managerId" to uid,
                    "managerName" to actor.displayName.ifBlank { "Manager" }.take(60),
                    "hostCount" to 0L,
                    "totalCoins" to 0L,
                    "status" to "ACTIVE",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            if (actor.parsedRole in setOf(
                    UserRole.AGENCY_MANAGER,
                    UserRole.VD_MANAGER,
                    UserRole.BD_MANAGER,
                    UserRole.ADMIN,
                    UserRole.SUPER_ADMIN,
                )
            ) {
                writeAdminLog(actor, "REGISTER_AGENCY", docRef.id, "$cleanName ($code)")
            }
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun registerHostToAgency(
        actor: UserProfile,
        agency: Agency,
        hostUser: UserProfile,
        roomType: RoomCategory,
    ): Result<Unit> {
        val path = "agencies/${agency.id}/hosts/${hostUser.userId}"
        return try {
            val uid = base.requireUserId()
            val mappedRoom = when (roomType) {
                RoomCategory.VIP -> "VOICE"
                else -> roomType.name
            }
            val batch = db.batch()
            batch.set(
                db.collection("agencies").document(agency.id).collection("hosts").document(hostUser.userId),
                mapOf(
                    "userId" to hostUser.userId,
                    "uniqueUserId" to hostUser.uniqueUserId.trim().ifBlank { "SP-000000" }.take(24),
                    "displayName" to hostUser.displayName.trim().ifBlank { "Host" }.take(60),
                    "roomType" to mappedRoom,
                    "agencyId" to agency.id.take(64),
                    "managerId" to uid,
                    "status" to "ACTIVE",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                db.collection("agencies").document(agency.id),
                mapOf(
                    "hostCount" to agency.hostCount + 1L,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // ---- MODERATION REPORTS & ADMIN LOGS ----
    fun observeReports(): Flow<List<UserReport>> =
        db.collection("reports")
            .whereEqualTo("status", "OPEN")
            .snapshots()
            .map { snap ->
                snap.toObjects(UserReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .logErr(OperationType.LIST, "reports")

    suspend fun resolveReport(actor: UserProfile, reportId: String, status: String): Result<Unit> {
        val path = "reports/$reportId"
        return try {
            val uid = base.requireUserId()
            db.collection("reports").document(reportId).update(
                mapOf(
                    "status" to status,
                    "resolvedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAdminLog(actor, "REPORT_$status", reportId, "Report marked $status")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeAdminLogs(): Flow<List<AdminLog>> =
        db.collection("admin_logs")
            .snapshots()
            .map { snap ->
                snap.toObjects(AdminLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .logErr(OperationType.LIST, "admin_logs")

    fun observeVipConfigs(): Flow<List<VipConfig>> =
        db.collection("vip_config")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(VipConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.level }
            }
            .logErr(OperationType.LIST, "vip_config")

    fun observeGameConfigs(): Flow<List<GameConfig>> =
        db.collection("game_config")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap -> snap.toObjects(GameConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logErr(OperationType.LIST, "game_config")

    private suspend fun writeAdminLog(actor: UserProfile, action: String, targetId: String, details: String) {
        try {
            val uid = base.requireUserId()
            db.collection("admin_logs").document().set(
                mapOf(
                    "actorId" to uid,
                    "actorRole" to actor.role.take(30),
                    "action" to action.take(80),
                    "targetId" to targetId.take(128),
                    "details" to details.take(300),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "admin_logs")
        }
    }
}
