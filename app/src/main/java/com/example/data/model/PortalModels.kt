package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class PortalIntent(
    val shortTitle: String,
    val portalName: String,
    val tagline: String,
    val signInHeadline: String,
    val signInSupporting: String,
    val capabilities: List<String>
) {
    CLIENT(
        shortTitle = "CLIENT",
        portalName = "FORGE CLIENT",
        tagline = "Train smarter. Become stronger.",
        signInHeadline = "Your stronger self starts here.",
        signInSupporting = "Structured workouts, daily nutrition, AI coaching, and measurable progress in one personal workspace.",
        capabilities = listOf("Workouts", "Nutrition", "AI coaching", "Personal progress")
    ),
    TRAINER(
        shortTitle = "TRAINER",
        portalName = "FORGE TRAINER",
        tagline = "Coach with intelligence.",
        signInHeadline = "Great coaching changes everything.",
        signInSupporting = "Manage your client roster, program structured blocks, and deliver high-touch coaching directly.",
        capabilities = listOf("Client management", "Workout programming", "Private coaching", "Professional growth")
    ),
    OWNER(
        shortTitle = "OWNER",
        portalName = "FORGE OWNER",
        tagline = "Run your gym like a business.",
        signInHeadline = "Build a stronger business.",
        signInSupporting = "Control memberships, team access, CRM leads, finance setup, and multi-branch operations with precision.",
        capabilities = listOf("Membership management", "CRM", "Finance", "Gym operations")
    );

    companion object {
        fun fromRaw(raw: String?): PortalIntent? =
            entries.firstOrNull { it.name == raw }
    }
}

enum class WorkspaceRole(val label: String) {
    CLIENT("Personal Fitness"),
    TRAINER("Trainer Workspace"),
    OWNER("Gym Owner"),
    BRANCH_MANAGER("Branch Manager"),
    RECEPTION("Reception Desk"),
    ACCOUNTANT("Finance & Accounting");

    fun isBusinessRole(): Boolean = this == OWNER || this == BRANCH_MANAGER || this == RECEPTION || this == ACCOUNTANT
    fun isManagementRole(): Boolean = this == OWNER || this == BRANCH_MANAGER

    companion object {
        fun fromRaw(raw: String?): WorkspaceRole =
            entries.firstOrNull { it.name == raw } ?: CLIENT
    }
}

enum class TrainerVerificationStatus(val label: String, val guidance: String) {
    PROFILE_INCOMPLETE(
        "Profile Incomplete",
        "Complete your coaching profile, credentials, and specializations to request verification."
    ),
    VERIFICATION_PENDING(
        "Verification Pending",
        "Your coaching application is under review. You can edit your profile or accept an authorized gym invitation while you wait."
    ),
    INFO_REQUIRED(
        "Additional Info Required",
        "Please update your qualifications or certification details so our team can complete review."
    ),
    APPROVED(
        "Verified Trainer",
        "Your professional coaching profile is verified and active."
    ),
    RESTRICTED(
        "Workspace Restricted",
        "Your trainer workspace currently has limited access. Review your status or switch to your Personal Fitness workspace."
    ),
    SUSPENDED(
        "Trainer Access Suspended",
        "Coaching tools are temporarily unavailable on this account. Your personal fitness data remains accessible."
    );

    companion object {
        fun fromRaw(raw: String?): TrainerVerificationStatus =
            entries.firstOrNull { it.name == raw } ?: PROFILE_INCOMPLETE
    }
}

enum class MembershipStatus(val label: String) {
    ACTIVE("Active"),
    RESTRICTED("Restricted"),
    REVOKED("Revoked");

    companion object {
        fun fromRaw(raw: String?): MembershipStatus =
            entries.firstOrNull { it.name == raw } ?: ACTIVE
    }
}

enum class InvitationStatus(val label: String) {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    REVOKED("Revoked"),
    EXPIRED("Expired");

    companion object {
        fun fromRaw(raw: String?): InvitationStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class LeadStage(val label: String) {
    NEW("New Lead"),
    CONTACTED("Contacted"),
    TRIAL_SCHEDULED("Trial Booked"),
    CONVERTED("Converted"),
    LOST("Closed");

    companion object {
        fun fromRaw(raw: String?): LeadStage =
            entries.firstOrNull { it.name == raw } ?: NEW
    }
}

enum class MessageCardType {
    TEXT,
    WORKOUT_CARD,
    EXERCISE_CARD,
    DIET_CARD,
    CHECKIN_CARD;

    companion object {
        fun fromRaw(raw: String?): MessageCardType =
            entries.firstOrNull { it.name == raw } ?: TEXT
    }
}

@Keep
@IgnoreExtraProperties
data class TrainerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val bio: String = "",
    val yearsExperience: Long = 1L,
    val specializations: List<String> = emptyList(),
    val qualifications: String = "",
    val certifications: String = "",
    val languages: List<String> = listOf("English"),
    val availability: String = "",
    val practiceMode: String = "INDEPENDENT", // INDEPENDENT or GYM_EMPLOYED
    val verificationStatus: String = TrainerVerificationStatus.PROFILE_INCOMPLETE.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GymOrganization(
    @DocumentId val id: String = "",
    val name: String = "",
    val businessCategory: String = "Strength & Conditioning",
    val country: String = "India",
    val currency: String = "INR",
    val timeZone: String = "Asia/Kolkata",
    val primaryAddress: String = "",
    val contactEmail: String = "",
    val contactPhone: String = "",
    val firstBranchName: String = "Main Branch",
    val operatingHours: String = "05:30 AM - 10:00 PM",
    val facilities: List<String> = emptyList(),
    val ownerUserId: String = "",
    val setupCompletedSteps: List<String> = listOf("business_profile", "first_branch"),
    val attendanceMethod: String = "QR Check-in",
    val accountingTaxLabel: String = "GST 18%",
    val crmDefaultStage: String = LeadStage.NEW.name,
    val commChannels: List<String> = listOf("In-App Inbox"),
    val wizardCompleted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WorkspaceMembership(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orgId: String = "",
    val orgName: String = "",
    val role: String = WorkspaceRole.CLIENT.name,
    val branchName: String = "Main Branch",
    val status: String = MembershipStatus.ACTIVE.name,
    val displayName: String = "",
    val email: String = "",
    val invitationToken: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ForgeInvitation(
    @DocumentId val id: String = "",
    val token: String = "",
    val orgId: String = "",
    val orgName: String = "",
    val intendedRole: String = WorkspaceRole.TRAINER.name,
    val branchScope: String = "Main Branch",
    val recipientEmail: String = "",
    val issuerUserId: String = "",
    val status: String = InvitationStatus.PENDING.name,
    val acceptedByUserId: String = "",
    val expiresAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OrgMembershipPlan(
    @DocumentId val id: String = "",
    val orgId: String = "",
    val name: String = "",
    val billingCycle: String = "Monthly",
    val priceAmount: Double = 0.0,
    val currency: String = "INR",
    val features: List<String> = emptyList(),
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CrmLead(
    @DocumentId val id: String = "",
    val orgId: String = "",
    val fullName: String = "",
    val contactInfo: String = "",
    val goalNote: String = "",
    val stage: String = LeadStage.NEW.name,
    val assignedToUserId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CoachingConversation(
    @DocumentId val id: String = "",
    val participantUids: List<String> = emptyList(),
    val participantNames: Map<String, String> = emptyMap(),
    val conversationType: String = "COACHING", // COACHING or GYM_SUPPORT
    val orgId: String = "",
    val title: String = "",
    val lastMessagePreview: String = "",
    val createdByUserId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CoachingMessage(
    @DocumentId val id: String = "",
    val senderUserId: String = "",
    val senderName: String = "",
    val text: String = "",
    val cardType: String = MessageCardType.TEXT.name,
    val cardTitle: String = "",
    val cardSubtitle: String = "",
    val cardPayloadId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class AuthorizedWorkspaceOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val role: WorkspaceRole,
    val orgId: String = "",
    val orgName: String = "",
    val status: MembershipStatus = MembershipStatus.ACTIVE
)
