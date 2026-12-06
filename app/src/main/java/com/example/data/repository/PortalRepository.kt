package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.CoachingConversation
import com.example.data.model.CoachingMessage
import com.example.data.model.CrmLead
import com.example.data.model.ForgeInvitation
import com.example.data.model.GymOrganization
import com.example.data.model.InvitationStatus
import com.example.data.model.LeadStage
import com.example.data.model.MembershipStatus
import com.example.data.model.MessageCardType
import com.example.data.model.OrgMembershipPlan
import com.example.data.model.TrainerProfile
import com.example.data.model.TrainerVerificationStatus
import com.example.data.model.WorkspaceMembership
import com.example.data.model.WorkspaceRole
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom
import java.util.Date

class PortalRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Google Sign-In required before accessing portal resources.")

    private fun generateSecureToken(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val random = SecureRandom()
        val raw = (1..12).map { alphabet[random.nextInt(alphabet.length)] }.joinToString("")
        return "FRG-${raw.substring(0, 4)}-${raw.substring(4, 8)}-${raw.substring(8, 12)}"
    }

    private fun handleStreamError(error: Throwable, op: OperationType, path: String, expectedUid: String) {
        val fsErr = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        val exceptionToLog = fsErr ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }

    // --- Real-Time Observations ---

    fun observeTrainerProfile(userId: String): Flow<TrainerProfile?> = flow {
        val path = "trainerProfiles/$userId"
        emitAll(
            db.collection("trainerProfiles").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(TrainerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { handleStreamError(it, OperationType.GET, path, userId) }
        )
    }

    fun observeUserMemberships(userId: String): Flow<List<WorkspaceMembership>> = flow {
        val path = "memberships"
        emitAll(
            db.collection("memberships")
                .whereEqualTo("userId", userId)
                .limit(25)
                .snapshots()
                .map { snap ->
                    snap.toObjects(WorkspaceMembership::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { handleStreamError(it, OperationType.LIST, path, userId) }
        )
    }

    fun observeOwnedOrganizations(userId: String): Flow<List<GymOrganization>> = flow {
        val path = "organizations"
        emitAll(
            db.collection("organizations")
                .whereEqualTo("ownerUserId", userId)
                .limit(10)
                .snapshots()
                .map { snap ->
                    snap.toObjects(GymOrganization::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { handleStreamError(it, OperationType.LIST, path, userId) }
        )
    }

    fun observeOrganization(orgId: String, expectedUid: String): Flow<GymOrganization?> = flow {
        val path = "organizations/$orgId"
        emitAll(
            db.collection("organizations").document(orgId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(GymOrganization::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { handleStreamError(it, OperationType.GET, path, expectedUid) }
        )
    }

    fun observeOrgMembers(orgId: String, expectedUid: String): Flow<List<WorkspaceMembership>> = flow {
        val path = "organizations/$orgId/members"
        emitAll(
            db.collection("organizations").document(orgId).collection("members")
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(WorkspaceMembership::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { handleStreamError(it, OperationType.LIST, path, expectedUid) }
        )
    }

    fun observeOrgInvitations(orgId: String, expectedUid: String): Flow<List<ForgeInvitation>> = flow {
        val path = "invitations?issuerUserId=$expectedUid"
        emitAll(
            db.collection("invitations")
                .whereEqualTo("issuerUserId", expectedUid)
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ForgeInvitation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.orgId == orgId }
                }
                .catch { handleStreamError(it, OperationType.LIST, path, expectedUid) }
        )
    }

    fun observeOrgPlans(orgId: String, expectedUid: String): Flow<List<OrgMembershipPlan>> = flow {
        val path = "organizations/$orgId/membershipPlans"
        emitAll(
            db.collection("organizations").document(orgId).collection("membershipPlans")
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(OrgMembershipPlan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { handleStreamError(it, OperationType.LIST, path, expectedUid) }
        )
    }

    fun observeOrgLeads(orgId: String, expectedUid: String): Flow<List<CrmLead>> = flow {
        val path = "organizations/$orgId/leads"
        emitAll(
            db.collection("organizations").document(orgId).collection("leads")
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CrmLead::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { handleStreamError(it, OperationType.LIST, path, expectedUid) }
        )
    }

    fun observeConversations(userId: String): Flow<List<CoachingConversation>> = flow {
        val path = "conversations"
        emitAll(
            db.collection("conversations")
                .whereArrayContains("participantUids", userId)
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CoachingConversation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { handleStreamError(it, OperationType.LIST, path, userId) }
        )
    }

    fun observeMessages(conversationId: String, expectedUid: String): Flow<List<CoachingMessage>> = flow {
        val path = "conversations/$conversationId/messages"
        emitAll(
            db.collection("conversations").document(conversationId).collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CoachingMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { handleStreamError(it, OperationType.LIST, path, expectedUid) }
        )
    }

    // --- Trainer Onboarding & Verification ---

    suspend fun submitTrainerProfile(
        displayName: String,
        bio: String,
        yearsExperience: Long,
        specializations: List<String>,
        qualifications: String,
        certifications: String,
        languages: List<String>,
        availability: String,
        practiceMode: String,
        submitForReview: Boolean
    ): Result<Unit> {
        var path = "trainerProfiles/unauthenticated"
        return try {
            val uid = requireUserId()
            path = "trainerProfiles/$uid"
            val docRef = db.collection("trainerProfiles").document(uid)
            val snap = docRef.get().await()
            val targetStatus = if (submitForReview) {
                TrainerVerificationStatus.VERIFICATION_PENDING.name
            } else {
                TrainerVerificationStatus.PROFILE_INCOMPLETE.name
            }

            if (snap.exists()) {
                val existingStatus = snap.getString("verificationStatus") ?: targetStatus
                val safeStatus = if (existingStatus == TrainerVerificationStatus.APPROVED.name) {
                    existingStatus
                } else {
                    targetStatus
                }
                docRef.update(
                    mapOf(
                        "displayName" to displayName.trim().ifBlank { "Coach" }.take(80),
                        "bio" to bio.trim().take(600),
                        "yearsExperience" to yearsExperience.coerceIn(0L, 60L),
                        "specializations" to specializations.take(12),
                        "qualifications" to qualifications.trim().take(300),
                        "certifications" to certifications.trim().take(300),
                        "languages" to languages.ifEmpty { listOf("English") }.take(10),
                        "availability" to availability.trim().take(120),
                        "practiceMode" to if (practiceMode == "GYM_EMPLOYED") "GYM_EMPLOYED" else "INDEPENDENT",
                        "verificationStatus" to safeStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to displayName.trim().ifBlank { "Coach" }.take(80),
                        "bio" to bio.trim().take(600),
                        "yearsExperience" to yearsExperience.coerceIn(0L, 60L),
                        "specializations" to specializations.take(12),
                        "qualifications" to qualifications.trim().take(300),
                        "certifications" to certifications.trim().take(300),
                        "languages" to languages.ifEmpty { listOf("English") }.take(10),
                        "availability" to availability.trim().take(120),
                        "practiceMode" to if (practiceMode == "GYM_EMPLOYED") "GYM_EMPLOYED" else "INDEPENDENT",
                        "verificationStatus" to targetStatus,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Owner Organization Creation (Atomic Org + Owner Membership) ---

    suspend fun createOrganizationAtomically(
        name: String,
        businessCategory: String,
        country: String,
        currency: String,
        timeZone: String,
        primaryAddress: String,
        contactEmail: String,
        contactPhone: String,
        firstBranchName: String,
        operatingHours: String,
        facilities: List<String>,
        ownerDisplayName: String,
        ownerEmail: String
    ): Result<String> {
        var path = "organizations"
        return try {
            val uid = requireUserId()
            val orgRef = db.collection("organizations").document()
            val orgId = orgRef.id
            path = orgRef.path
            val membershipRef = db.collection("memberships").document("${orgId}_${uid}")

            val safeName = name.trim().ifBlank { "My Gym" }.take(100)
            val safeBranch = firstBranchName.trim().ifBlank { "Main Branch" }.take(80)

            val batch = db.batch()
            batch.set(
                orgRef,
                mapOf(
                    "name" to safeName,
                    "businessCategory" to businessCategory.trim().ifBlank { "Strength & Conditioning" }.take(60),
                    "country" to country.trim().ifBlank { "India" }.take(60),
                    "currency" to currency.trim().ifBlank { "INR" }.take(10),
                    "timeZone" to timeZone.trim().ifBlank { "Asia/Kolkata" }.take(60),
                    "primaryAddress" to primaryAddress.trim().take(240),
                    "contactEmail" to contactEmail.trim().take(120),
                    "contactPhone" to contactPhone.trim().take(40),
                    "firstBranchName" to safeBranch,
                    "operatingHours" to operatingHours.trim().ifBlank { "05:30 AM - 10:00 PM" }.take(100),
                    "facilities" to facilities.take(20),
                    "ownerUserId" to uid,
                    "setupCompletedSteps" to listOf("business_profile", "first_branch"),
                    "attendanceMethod" to "QR Check-in",
                    "accountingTaxLabel" to "GST 18%",
                    "crmDefaultStage" to LeadStage.NEW.name,
                    "commChannels" to listOf("In-App Inbox"),
                    "wizardCompleted" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val membershipPayload = mapOf(
                "userId" to uid,
                "orgId" to orgId,
                "orgName" to safeName,
                "role" to WorkspaceRole.OWNER.name,
                "branchName" to safeBranch,
                "status" to MembershipStatus.ACTIVE.name,
                "displayName" to ownerDisplayName.trim().ifBlank { "Owner" }.take(80),
                "email" to ownerEmail.trim().take(120),
                "invitationToken" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.set(membershipRef, membershipPayload)
            batch.set(orgRef.collection("members").document(uid), membershipPayload)
            batch.commit().await()
            Result.success(orgId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOrganizationSetup(
        orgId: String,
        completedSteps: List<String>,
        operatingHours: String? = null,
        attendanceMethod: String? = null,
        accountingTaxLabel: String? = null,
        crmDefaultStage: LeadStage? = null,
        commChannels: List<String>? = null,
        wizardCompleted: Boolean? = null
    ): Result<Unit> {
        val path = "organizations/$orgId"
        return try {
            requireUserId()
            val updates = mutableMapOf<String, Any>(
                "setupCompletedSteps" to completedSteps.distinct().take(15),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            operatingHours?.let { updates["operatingHours"] = it.trim().take(100) }
            attendanceMethod?.let { updates["attendanceMethod"] = it.trim().take(60) }
            accountingTaxLabel?.let { updates["accountingTaxLabel"] = it.trim().take(60) }
            crmDefaultStage?.let { updates["crmDefaultStage"] = it.name }
            commChannels?.let { updates["commChannels"] = it.take(10) }
            wizardCompleted?.let { updates["wizardCompleted"] = it }
            db.collection("organizations").document(orgId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createOrgMembershipPlan(
        orgId: String,
        name: String,
        billingCycle: String,
        priceAmount: Double,
        currency: String,
        features: List<String>
    ): Result<Unit> {
        val path = "organizations/$orgId/membershipPlans"
        return try {
            requireUserId()
            db.collection("organizations").document(orgId).collection("membershipPlans").document()
                .set(
                    mapOf(
                        "orgId" to orgId,
                        "name" to name.trim().ifBlank { "Standard Membership" }.take(80),
                        "billingCycle" to billingCycle.trim().ifBlank { "Monthly" }.take(40),
                        "priceAmount" to priceAmount.coerceIn(0.0, 10_000_000.0),
                        "currency" to currency.trim().ifBlank { "INR" }.take(10),
                        "features" to features.take(15),
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun createOrgLead(
        orgId: String,
        fullName: String,
        contactInfo: String,
        goalNote: String
    ): Result<Unit> {
        val path = "organizations/$orgId/leads"
        return try {
            val uid = requireUserId()
            db.collection("organizations").document(orgId).collection("leads").document()
                .set(
                    mapOf(
                        "orgId" to orgId,
                        "fullName" to fullName.trim().ifBlank { "Prospect" }.take(80),
                        "contactInfo" to contactInfo.trim().take(120),
                        "goalNote" to goalNote.trim().take(300),
                        "stage" to LeadStage.NEW.name,
                        "assignedToUserId" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOrgLeadStage(orgId: String, leadId: String, stage: LeadStage): Result<Unit> {
        val path = "organizations/$orgId/leads/$leadId"
        return try {
            requireUserId()
            db.collection("organizations").document(orgId).collection("leads").document(leadId)
                .update(
                    mapOf(
                        "stage" to stage.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Secure Single-Use Invitations ---

    suspend fun createInvitation(
        orgId: String,
        orgName: String,
        intendedRole: WorkspaceRole,
        branchScope: String,
        recipientEmail: String,
        expiresInDays: Int = 7
    ): Result<String> {
        val token = generateSecureToken()
        val path = "invitations/$token"
        return try {
            val uid = requireUserId()
            require(intendedRole != WorkspaceRole.OWNER) { "Owner role cannot be issued via invite token." }
            val expiresAtDate = Date(System.currentTimeMillis() + expiresInDays.coerceIn(1, 30) * 86_400_000L)
            db.collection("invitations").document(token).set(
                mapOf(
                    "token" to token,
                    "orgId" to orgId,
                    "orgName" to orgName.trim().take(100),
                    "intendedRole" to intendedRole.name,
                    "branchScope" to branchScope.trim().ifBlank { "Main Branch" }.take(80),
                    "recipientEmail" to recipientEmail.trim().take(120),
                    "issuerUserId" to uid,
                    "status" to InvitationStatus.PENDING.name,
                    "acceptedByUserId" to "",
                    "expiresAt" to Timestamp(expiresAtDate),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(token)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun revokeInvitation(token: String): Result<Unit> {
        val path = "invitations/$token"
        return try {
            requireUserId()
            db.collection("invitations").document(token).update(
                mapOf(
                    "status" to InvitationStatus.REVOKED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun redeemInvitationToken(
        rawToken: String,
        userDisplayName: String,
        userEmail: String
    ): Result<WorkspaceMembership> {
        val cleanToken = rawToken.trim().uppercase()
        val path = "invitations/$cleanToken"
        return try {
            val uid = requireUserId()
            if (cleanToken.length < 8) {
                return Result.failure(IllegalArgumentException("Enter a valid invitation token (e.g. FRG-XXXX-XXXX-XXXX)."))
            }
            val inviteRef = db.collection("invitations").document(cleanToken)
            val snap = inviteRef.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalArgumentException("Invitation token not found. Verify the code with your gym admin."))
            }
            val invite = snap.toObject(ForgeInvitation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Unable to read invitation record."))

            if (invite.status == InvitationStatus.REVOKED.name) {
                return Result.failure(IllegalStateException("This invitation has been revoked by the organization."))
            }
            if (invite.status == InvitationStatus.ACCEPTED.name) {
                return Result.failure(IllegalStateException("This single-use invitation has already been redeemed."))
            }
            val expiresMs = invite.expiresAt?.toDate()?.time ?: 0L
            if (expiresMs <= System.currentTimeMillis()) {
                return Result.failure(IllegalStateException("This invitation token has expired. Request a new code."))
            }

            val membershipId = "${invite.orgId}_${uid}"
            val membershipRef = db.collection("memberships").document(membershipId)
            val batch = db.batch()
            batch.update(
                inviteRef,
                mapOf(
                    "status" to InvitationStatus.ACCEPTED.name,
                    "acceptedByUserId" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val memberPayload = mapOf(
                "userId" to uid,
                "orgId" to invite.orgId,
                "orgName" to invite.orgName,
                "role" to invite.intendedRole,
                "branchName" to invite.branchScope.ifBlank { "Main Branch" },
                "status" to MembershipStatus.ACTIVE.name,
                "displayName" to userDisplayName.trim().ifBlank { "Member" }.take(80),
                "email" to userEmail.trim().take(120),
                "invitationToken" to cleanToken,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.set(membershipRef, memberPayload)
            batch.set(
                db.collection("organizations").document(invite.orgId).collection("members").document(uid),
                memberPayload
            )
            batch.commit().await()
            Result.success(
                WorkspaceMembership(
                    id = membershipId,
                    userId = uid,
                    orgId = invite.orgId,
                    orgName = invite.orgName,
                    role = invite.intendedRole,
                    branchName = invite.branchScope,
                    status = MembershipStatus.ACTIVE.name,
                    displayName = userDisplayName,
                    email = userEmail,
                    invitationToken = cleanToken
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMemberStatus(orgId: String, memberUserId: String, status: MembershipStatus): Result<Unit> {
        val membershipId = "${orgId}_${memberUserId}"
        val path = "memberships/$membershipId"
        return try {
            requireUserId()
            val updateMap = mapOf(
                "status" to status.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val batch = db.batch()
            batch.update(db.collection("memberships").document(membershipId), updateMap)
            batch.update(db.collection("organizations").document(orgId).collection("members").document(memberUserId), updateMap)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun leaveOrganization(orgId: String): Result<Unit> {
        var path = "memberships/unauthenticated"
        return try {
            val uid = requireUserId()
            val membershipId = "${orgId}_${uid}"
            path = "memberships/$membershipId"
            val batch = db.batch()
            batch.delete(db.collection("memberships").document(membershipId))
            batch.delete(db.collection("organizations").document(orgId).collection("members").document(uid))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- FORGE Connect Coaching & Support Inbox ---

    suspend fun createConversation(
        title: String,
        conversationType: String,
        participantUids: List<String>,
        participantNames: Map<String, String>,
        orgId: String = "",
        initialMessage: String = ""
    ): Result<String> {
        var path = "conversations"
        return try {
            val uid = requireUserId()
            val allParticipants = (participantUids + uid).distinct()
            val convRef = db.collection("conversations").document()
            path = convRef.path
            val preview = initialMessage.trim().take(240)
            convRef.set(
                mapOf(
                    "participantUids" to allParticipants,
                    "participantNames" to participantNames,
                    "conversationType" to if (conversationType == "GYM_SUPPORT") "GYM_SUPPORT" else "COACHING",
                    "orgId" to orgId.take(128),
                    "title" to title.trim().ifBlank { "Coaching Thread" }.take(100),
                    "lastMessagePreview" to preview.ifBlank { "Conversation started" },
                    "createdByUserId" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (initialMessage.isNotBlank()) {
                sendMessage(
                    conversationId = convRef.id,
                    senderName = participantNames[uid] ?: "You",
                    text = initialMessage
                )
            }
            Result.success(convRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        conversationId: String,
        senderName: String,
        text: String,
        cardType: MessageCardType = MessageCardType.TEXT,
        cardTitle: String = "",
        cardSubtitle: String = "",
        cardPayloadId: String = ""
    ): Result<Unit> {
        val path = "conversations/$conversationId/messages"
        return try {
            val uid = requireUserId()
            val convRef = db.collection("conversations").document(conversationId)
            val msgRef = convRef.collection("messages").document()
            val cleanText = text.trim().take(1500)
            val preview = when (cardType) {
                MessageCardType.TEXT -> cleanText.take(120)
                else -> "${cardTitle.ifBlank { cardType.name }}: $cleanText".take(120)
            }

            val batch = db.batch()
            batch.set(
                msgRef,
                mapOf(
                    "senderUserId" to uid,
                    "senderName" to senderName.trim().ifBlank { "Member" }.take(80),
                    "text" to cleanText,
                    "cardType" to cardType.name,
                    "cardTitle" to cardTitle.trim().take(120),
                    "cardSubtitle" to cardSubtitle.trim().take(200),
                    "cardPayloadId" to cardPayloadId.trim().take(128),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                convRef,
                mapOf(
                    "lastMessagePreview" to preview.ifBlank { "Sent a fitness card" },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Account Deletion Safeguard ---

    suspend fun deletePersonalAccountProfileOnly(): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            // Check whether user owns any organization first — never orphan or wipe shared business records!
            val ownedOrgs = db.collection("organizations")
                .whereEqualTo("ownerUserId", uid)
                .limit(1)
                .get()
                .await()
            if (!ownedOrgs.isEmpty) {
                return Result.failure(
                    IllegalStateException(
                        "Transfer or close your owned gym organization before deleting your personal account so shared business records remain protected."
                    )
                )
            }
            db.collection("users").document(uid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
