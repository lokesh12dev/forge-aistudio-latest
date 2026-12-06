package com.example.ui.routing

import com.example.data.model.AuthorizedWorkspaceOption
import com.example.data.model.GymOrganization
import com.example.data.model.MembershipStatus
import com.example.data.model.PortalIntent
import com.example.data.model.TrainerProfile
import com.example.data.model.TrainerVerificationStatus
import com.example.data.model.UserProfile
import com.example.data.model.WorkspaceMembership
import com.example.data.model.WorkspaceRole

sealed interface ForgeDestination {
    data object Splash : ForgeDestination
    data object UniversalWelcome : ForgeDestination
    data class PortalSignIn(val intent: PortalIntent) : ForgeDestination
    data object ClientOnboarding : ForgeDestination
    data object ClientWorkspace : ForgeDestination
    data object TrainerOnboarding : ForgeDestination
    data class TrainerVerificationGate(val status: TrainerVerificationStatus) : ForgeDestination
    data class TrainerWorkspace(val orgId: String?) : ForgeDestination
    data object OwnerOrgRegistration : ForgeDestination
    data class OwnerBusinessWizard(val orgId: String) : ForgeDestination
    data class OwnerWorkspace(val orgId: String) : ForgeDestination
    data object WorkspaceSelector : ForgeDestination
    data class AccessRestricted(val title: String, val reason: String) : ForgeDestination
}

data class RoutingInput(
    val isHydrated: Boolean,
    val profile: UserProfile?,
    val trainerProfile: TrainerProfile?,
    val memberships: List<WorkspaceMembership>,
    val ownedOrganizations: List<GymOrganization>,
    val pendingIntent: PortalIntent?,
    val requestedWorkspace: WorkspaceRole?,
    val requestedOrgId: String?,
    val forceClientOnboarding: Boolean,
    val forceTrainerOnboarding: Boolean,
    val forceOwnerRegistration: Boolean,
    val forceOwnerWizardOrgId: String?,
    val forceWorkspaceSelector: Boolean,
    val clientOnboardingDismissed: Boolean,
    val ownerWizardDismissedForOrgId: String?
)

object SmartRouter {

    fun computeAuthorizedWorkspaces(
        trainerProfile: TrainerProfile?,
        memberships: List<WorkspaceMembership>,
        ownedOrganizations: List<GymOrganization>
    ): List<AuthorizedWorkspaceOption> {
        val options = mutableListOf<AuthorizedWorkspaceOption>()

        // Every authenticated user always has Personal Fitness access
        options += AuthorizedWorkspaceOption(
            id = "client_personal",
            title = "FORGE CLIENT",
            subtitle = "Personal workouts, nutrition, AI coach & progress",
            role = WorkspaceRole.CLIENT,
            status = MembershipStatus.ACTIVE
        )

        val activeTrainerMemberships = memberships.filter {
            WorkspaceRole.fromRaw(it.role) == WorkspaceRole.TRAINER &&
                MembershipStatus.fromRaw(it.status) == MembershipStatus.ACTIVE
        }
        val isVerifiedIndependentTrainer =
            trainerProfile != null &&
                TrainerVerificationStatus.fromRaw(trainerProfile.verificationStatus) == TrainerVerificationStatus.APPROVED

        if (isVerifiedIndependentTrainer || activeTrainerMemberships.isNotEmpty()) {
            val primaryGym = activeTrainerMemberships.firstOrNull()
            options += AuthorizedWorkspaceOption(
                id = "trainer_${primaryGym?.orgId ?: "independent"}",
                title = "FORGE TRAINER",
                subtitle = primaryGym?.let { "${it.orgName} · ${it.branchName}" } ?: "Verified Independent Coach",
                role = WorkspaceRole.TRAINER,
                orgId = primaryGym?.orgId.orEmpty(),
                orgName = primaryGym?.orgName.orEmpty(),
                status = MembershipStatus.ACTIVE
            )
        }

        // Owned or staff-authorized business workspaces
        val businessOrgIdsSeen = mutableSetOf<String>()
        memberships
            .filter {
                val r = WorkspaceRole.fromRaw(it.role)
                r.isBusinessRole() && MembershipStatus.fromRaw(it.status) == MembershipStatus.ACTIVE
            }
            .forEach { m ->
                businessOrgIdsSeen += m.orgId
                val r = WorkspaceRole.fromRaw(m.role)
                options += AuthorizedWorkspaceOption(
                    id = "org_${m.orgId}_${r.name}",
                    title = m.orgName.ifBlank { "Gym Organization" },
                    subtitle = "${r.label} · ${m.branchName}",
                    role = r,
                    orgId = m.orgId,
                    orgName = m.orgName,
                    status = MembershipStatus.ACTIVE
                )
            }

        ownedOrganizations
            .filter { it.id !in businessOrgIdsSeen }
            .forEach { org ->
                options += AuthorizedWorkspaceOption(
                    id = "org_${org.id}_OWNER",
                    title = org.name.ifBlank { "Gym Organization" },
                    subtitle = "Gym Owner · ${org.firstBranchName}",
                    role = WorkspaceRole.OWNER,
                    orgId = org.id,
                    orgName = org.name,
                    status = MembershipStatus.ACTIVE
                )
            }

        return options
    }

    fun resolveAuthenticatedDestination(input: RoutingInput): ForgeDestination {
        if (!input.isHydrated || input.profile == null) {
            return ForgeDestination.Splash
        }

        val profile = input.profile
        val authorized = computeAuthorizedWorkspaces(
            trainerProfile = input.trainerProfile,
            memberships = input.memberships,
            ownedOrganizations = input.ownedOrganizations
        )

        if (input.forceWorkspaceSelector && authorized.size > 1) {
            return ForgeDestination.WorkspaceSelector
        }
        if (input.forceClientOnboarding) {
            return ForgeDestination.ClientOnboarding
        }
        if (input.forceTrainerOnboarding) {
            return ForgeDestination.TrainerOnboarding
        }
        if (input.forceOwnerRegistration) {
            return ForgeDestination.OwnerOrgRegistration
        }
        if (!input.forceOwnerWizardOrgId.isNullOrBlank()) {
            val authorizedOwner = authorized.any { it.orgId == input.forceOwnerWizardOrgId && it.role.isManagementRole() }
            if (authorizedOwner) {
                return ForgeDestination.OwnerBusinessWizard(input.forceOwnerWizardOrgId)
            }
        }

        // 1. Explicit workspace switch requested during this session (revalidated strictly!)
        if (input.requestedWorkspace != null) {
            return routeToRequestedWorkspace(
                role = input.requestedWorkspace,
                orgId = input.requestedOrgId,
                input = input,
                authorized = authorized
            )
        }

        // 2. Onboarding intent from the pre-login portal selection screen (never grants privileges!)
        if (input.pendingIntent != null) {
            return when (input.pendingIntent) {
                PortalIntent.CLIENT -> {
                    if (!profile.onboardingCompleted && !input.clientOnboardingDismissed) {
                        ForgeDestination.ClientOnboarding
                    } else {
                        ForgeDestination.ClientWorkspace
                    }
                }
                PortalIntent.TRAINER -> resolveTrainerDestination(input, authorized)
                PortalIntent.OWNER -> resolveOwnerDestination(input, authorized)
            }
        }

        // 3. Returning authenticated user (no pending login intent): honor last authorized workspace
        val lastRole = WorkspaceRole.fromRaw(profile.lastActiveWorkspace)
        if (lastRole != WorkspaceRole.CLIENT) {
            val matching = authorized.firstOrNull { opt ->
                opt.role == lastRole && (profile.lastActiveOrgId.isBlank() || opt.orgId == profile.lastActiveOrgId)
            }
            if (matching != null) {
                return routeToRequestedWorkspace(matching.role, matching.orgId, input, authorized)
            }
            // Check if their previous membership was explicitly revoked or restricted
            val revokedOrRestricted = input.memberships.firstOrNull { m ->
                m.orgId == profile.lastActiveOrgId &&
                    MembershipStatus.fromRaw(m.status) != MembershipStatus.ACTIVE
            }
            if (revokedOrRestricted != null) {
                return ForgeDestination.AccessRestricted(
                    title = "${revokedOrRestricted.orgName} Access Updated",
                    reason = "Your ${WorkspaceRole.fromRaw(revokedOrRestricted.role).label} membership is currently ${MembershipStatus.fromRaw(revokedOrRestricted.status).label.lowercase()}. Your personal fitness account remains active."
                )
            }
        }

        // Default to Personal Fitness
        return if (!profile.onboardingCompleted && !input.clientOnboardingDismissed) {
            ForgeDestination.ClientOnboarding
        } else {
            ForgeDestination.ClientWorkspace
        }
    }

    private fun routeToRequestedWorkspace(
        role: WorkspaceRole,
        orgId: String?,
        input: RoutingInput,
        authorized: List<AuthorizedWorkspaceOption>
    ): ForgeDestination {
        return when (role) {
            WorkspaceRole.CLIENT -> {
                if (input.profile?.onboardingCompleted == false && !input.clientOnboardingDismissed) {
                    ForgeDestination.ClientOnboarding
                } else {
                    ForgeDestination.ClientWorkspace
                }
            }
            WorkspaceRole.TRAINER -> resolveTrainerDestination(input, authorized)
            WorkspaceRole.OWNER,
            WorkspaceRole.BRANCH_MANAGER,
            WorkspaceRole.RECEPTION,
            WorkspaceRole.ACCOUNTANT -> {
                val matched = authorized.firstOrNull {
                    it.role.isBusinessRole() && (orgId.isNullOrBlank() || it.orgId == orgId)
                }
                if (matched != null) {
                    val org = input.ownedOrganizations.firstOrNull { it.id == matched.orgId }
                    if (org != null && !org.wizardCompleted && input.ownerWizardDismissedForOrgId != org.id && matched.role.isManagementRole()) {
                        ForgeDestination.OwnerBusinessWizard(org.id)
                    } else {
                        ForgeDestination.OwnerWorkspace(matched.orgId)
                    }
                } else {
                    val revoked = input.memberships.firstOrNull {
                        (orgId.isNullOrBlank() || it.orgId == orgId) &&
                            MembershipStatus.fromRaw(it.status) != MembershipStatus.ACTIVE
                    }
                    if (revoked != null) {
                        ForgeDestination.AccessRestricted(
                            title = "${revoked.orgName} Workspace Unavailable",
                            reason = "Your organization access is currently ${MembershipStatus.fromRaw(revoked.status).label.lowercase()}. Contact your gym owner or return to Personal Fitness."
                        )
                    } else {
                        ForgeDestination.OwnerOrgRegistration
                    }
                }
            }
        }
    }

    private fun resolveTrainerDestination(
        input: RoutingInput,
        authorized: List<AuthorizedWorkspaceOption>
    ): ForgeDestination {
        val authorizedTrainer = authorized.firstOrNull { it.role == WorkspaceRole.TRAINER }
        if (authorizedTrainer != null) {
            return ForgeDestination.TrainerWorkspace(authorizedTrainer.orgId.ifBlank { null })
        }
        val trainer = input.trainerProfile
        if (trainer == null) {
            return ForgeDestination.TrainerOnboarding
        }
        val status = TrainerVerificationStatus.fromRaw(trainer.verificationStatus)
        return when (status) {
            TrainerVerificationStatus.PROFILE_INCOMPLETE -> ForgeDestination.TrainerOnboarding
            TrainerVerificationStatus.APPROVED -> ForgeDestination.TrainerWorkspace(null)
            TrainerVerificationStatus.VERIFICATION_PENDING,
            TrainerVerificationStatus.INFO_REQUIRED,
            TrainerVerificationStatus.RESTRICTED,
            TrainerVerificationStatus.SUSPENDED -> ForgeDestination.TrainerVerificationGate(status)
        }
    }

    private fun resolveOwnerDestination(
        input: RoutingInput,
        authorized: List<AuthorizedWorkspaceOption>
    ): ForgeDestination {
        val authorizedBusiness = authorized.firstOrNull { it.role.isBusinessRole() }
        if (authorizedBusiness != null) {
            val org = input.ownedOrganizations.firstOrNull { it.id == authorizedBusiness.orgId }
            return if (org != null && !org.wizardCompleted && input.ownerWizardDismissedForOrgId != org.id && authorizedBusiness.role.isManagementRole()) {
                ForgeDestination.OwnerBusinessWizard(org.id)
            } else {
                ForgeDestination.OwnerWorkspace(authorizedBusiness.orgId)
            }
        }
        return ForgeDestination.OwnerOrgRegistration
    }
}
