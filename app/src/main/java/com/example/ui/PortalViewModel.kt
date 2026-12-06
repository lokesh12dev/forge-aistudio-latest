package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AuthorizedWorkspaceOption
import com.example.data.model.CoachingConversation
import com.example.data.model.CoachingMessage
import com.example.data.model.CrmLead
import com.example.data.model.ForgeInvitation
import com.example.data.model.GymOrganization
import com.example.data.model.LeadStage
import com.example.data.model.MembershipStatus
import com.example.data.model.MessageCardType
import com.example.data.model.OrgMembershipPlan
import com.example.data.model.TrainerProfile
import com.example.data.model.WorkspaceMembership
import com.example.data.model.WorkspaceRole
import com.example.data.repository.ForgeRepository
import com.example.data.repository.PortalRepository
import com.example.ui.routing.SmartRouter
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PortalUiState(
    val trainerHydrated: Boolean = false,
    val membershipsHydrated: Boolean = false,
    val orgsHydrated: Boolean = false,
    val trainerProfile: TrainerProfile? = null,
    val memberships: List<WorkspaceMembership> = emptyList(),
    val ownedOrganizations: List<GymOrganization> = emptyList(),
    val activeOrg: GymOrganization? = null,
    val orgMembers: List<WorkspaceMembership> = emptyList(),
    val orgInvitations: List<ForgeInvitation> = emptyList(),
    val orgPlans: List<OrgMembershipPlan> = emptyList(),
    val orgLeads: List<CrmLead> = emptyList(),
    val conversations: List<CoachingConversation> = emptyList(),
    val activeConversationId: String? = null,
    val activeMessages: List<CoachingMessage> = emptyList(),
    val isSubmitting: Boolean = false,
    val bannerMessage: String? = null,
    val lastGeneratedInviteToken: String? = null
) {
    val isHydrated: Boolean
        get() = trainerHydrated && membershipsHydrated && orgsHydrated

    val authorizedWorkspaces: List<AuthorizedWorkspaceOption>
        get() = SmartRouter.computeAuthorizedWorkspaces(
            trainerProfile = trainerProfile,
            memberships = memberships,
            ownedOrganizations = ownedOrganizations
        )
}

class PortalViewModel(
    private val portalRepository: PortalRepository,
    private val forgeRepository: ForgeRepository,
    private val currentUserId: String,
    private val currentDisplayName: String,
    private val currentEmail: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(PortalUiState())
    val uiState: StateFlow<PortalUiState> = _uiState.asStateFlow()

    private var activeOrgIdObserved: String? = null
    private var orgJobs: List<Job> = emptyList()
    private var messagesJob: Job? = null

    init {
        startCoreObservers()
    }

    private fun extractFsError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private fun startCoreObservers() {
        viewModelScope.launch {
            portalRepository.observeTrainerProfile(currentUserId)
                .catch { e ->
                    if (extractFsError(e) == null && e is CancellationException) throw e
                    _uiState.update { it.copy(trainerHydrated = true) }
                }
                .collect { profile ->
                    _uiState.update { it.copy(trainerProfile = profile, trainerHydrated = true) }
                }
        }

        viewModelScope.launch {
            portalRepository.observeUserMemberships(currentUserId)
                .catch { e ->
                    if (extractFsError(e) == null && e is CancellationException) throw e
                    _uiState.update { it.copy(membershipsHydrated = true) }
                }
                .collect { list ->
                    _uiState.update { it.copy(memberships = list, membershipsHydrated = true) }
                }
        }

        viewModelScope.launch {
            portalRepository.observeOwnedOrganizations(currentUserId)
                .catch { e ->
                    if (extractFsError(e) == null && e is CancellationException) throw e
                    _uiState.update { it.copy(orgsHydrated = true) }
                }
                .collect { list ->
                    _uiState.update { it.copy(ownedOrganizations = list, orgsHydrated = true) }
                }
        }

        viewModelScope.launch {
            portalRepository.observeConversations(currentUserId)
                .catch { e ->
                    if (extractFsError(e) == null && e is CancellationException) throw e
                }
                .collect { list ->
                    _uiState.update { it.copy(conversations = list) }
                }
        }
    }

    fun observeOrganizationContext(orgId: String) {
        if (orgId.isBlank() || orgId == activeOrgIdObserved) return
        activeOrgIdObserved = orgId
        orgJobs.forEach { it.cancel() }

        orgJobs = listOf(
            viewModelScope.launch {
                portalRepository.observeOrganization(orgId, currentUserId)
                    .catch { e -> if (extractFsError(e) == null && e is CancellationException) throw e }
                    .collect { org -> _uiState.update { it.copy(activeOrg = org) } }
            },
            viewModelScope.launch {
                portalRepository.observeOrgMembers(orgId, currentUserId)
                    .catch { e -> if (extractFsError(e) == null && e is CancellationException) throw e }
                    .collect { members -> _uiState.update { it.copy(orgMembers = members) } }
            },
            viewModelScope.launch {
                portalRepository.observeOrgInvitations(orgId, currentUserId)
                    .catch { e -> if (extractFsError(e) == null && e is CancellationException) throw e }
                    .collect { invites -> _uiState.update { it.copy(orgInvitations = invites) } }
            },
            viewModelScope.launch {
                portalRepository.observeOrgPlans(orgId, currentUserId)
                    .catch { e -> if (extractFsError(e) == null && e is CancellationException) throw e }
                    .collect { plans -> _uiState.update { it.copy(orgPlans = plans) } }
            },
            viewModelScope.launch {
                portalRepository.observeOrgLeads(orgId, currentUserId)
                    .catch { e -> if (extractFsError(e) == null && e is CancellationException) throw e }
                    .collect { leads -> _uiState.update { it.copy(orgLeads = leads) } }
            }
        )
    }

    fun clearBanner() {
        _uiState.update { it.copy(bannerMessage = null) }
    }

    fun persistWorkspacePreference(role: WorkspaceRole, orgId: String = "") {
        viewModelScope.launch {
            forgeRepository.updateWorkspacePreference(
                lastActiveWorkspace = role.name,
                lastActiveOrgId = orgId
            )
        }
    }

    // --- Trainer Actions ---

    fun submitTrainerApplication(
        displayName: String,
        bio: String,
        yearsExperience: Long,
        specializations: List<String>,
        qualifications: String,
        certifications: String,
        languages: List<String>,
        availability: String,
        practiceMode: String,
        onSubmitted: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = portalRepository.submitTrainerProfile(
                displayName = displayName,
                bio = bio,
                yearsExperience = yearsExperience,
                specializations = specializations,
                qualifications = qualifications,
                certifications = certifications,
                languages = languages,
                availability = availability,
                practiceMode = practiceMode,
                submitForReview = true
            )
            _uiState.update { it.copy(isSubmitting = false) }
            result.onSuccess {
                _uiState.update { it.copy(bannerMessage = "Trainer profile submitted for verification.") }
                onSubmitted()
            }.onFailure { err ->
                _uiState.update { it.copy(bannerMessage = err.localizedMessage ?: "Unable to submit trainer profile.") }
            }
        }
    }

    // --- Owner Organization & Setup Wizard Actions ---

    fun createGymOrganization(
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
        onCreated: (String) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = portalRepository.createOrganizationAtomically(
                name = name,
                businessCategory = businessCategory,
                country = country,
                currency = currency,
                timeZone = timeZone,
                primaryAddress = primaryAddress,
                contactEmail = contactEmail.ifBlank { currentEmail },
                contactPhone = contactPhone,
                firstBranchName = firstBranchName,
                operatingHours = operatingHours,
                facilities = facilities,
                ownerDisplayName = currentDisplayName,
                ownerEmail = currentEmail
            )
            _uiState.update { it.copy(isSubmitting = false) }
            result.onSuccess { orgId ->
                observeOrganizationContext(orgId)
                persistWorkspacePreference(WorkspaceRole.OWNER, orgId)
                _uiState.update { it.copy(bannerMessage = "$name registered! Complete your setup wizard.") }
                onCreated(orgId)
            }.onFailure { err ->
                _uiState.update { it.copy(bannerMessage = err.localizedMessage ?: "Failed to create gym organization.") }
            }
        }
    }

    fun updateWizardSetup(
        orgId: String,
        completedStepId: String,
        operatingHours: String? = null,
        attendanceMethod: String? = null,
        accountingTaxLabel: String? = null,
        crmDefaultStage: LeadStage? = null,
        commChannels: List<String>? = null,
        markWizardCompleted: Boolean? = null
    ) {
        val currentSteps = _uiState.value.activeOrg?.setupCompletedSteps.orEmpty()
        val updatedSteps = (currentSteps + completedStepId).distinct()
        viewModelScope.launch {
            portalRepository.updateOrganizationSetup(
                orgId = orgId,
                completedSteps = updatedSteps,
                operatingHours = operatingHours,
                attendanceMethod = attendanceMethod,
                accountingTaxLabel = accountingTaxLabel,
                crmDefaultStage = crmDefaultStage,
                commChannels = commChannels,
                wizardCompleted = markWizardCompleted
            ).onSuccess {
                _uiState.update { it.copy(bannerMessage = "Setup progress saved.") }
            }.onFailure { err ->
                _uiState.update { it.copy(bannerMessage = err.localizedMessage ?: "Unable to update setup.") }
            }
        }
    }

    fun createMembershipPlan(
        orgId: String,
        name: String,
        billingCycle: String,
        priceAmount: Double,
        currency: String,
        features: List<String>
    ) {
        viewModelScope.launch {
            portalRepository.createOrgMembershipPlan(orgId, name, billingCycle, priceAmount, currency, features)
                .onSuccess {
                    updateWizardSetup(orgId, "membership_plans")
                    _uiState.update { it.copy(bannerMessage = "Membership plan \"$name\" created.") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(bannerMessage = err.localizedMessage ?: "Failed to create membership plan.") }
                }
        }
    }

    fun addCrmLead(orgId: String, fullName: String, contactInfo: String, goalNote: String) {
        viewModelScope.launch {
            portalRepository.createOrgLead(orgId, fullName, contactInfo, goalNote)
                .onSuccess { _uiState.update { it.copy(bannerMessage = "Lead added to CRM pipeline.") } }
                .onFailure { err -> _uiState.update { it.copy(bannerMessage = err.localizedMessage ?: "Failed to add lead.") } }
        }
    }

    fun updateLeadStage(orgId: String, leadId: String, stage: LeadStage) {
        viewModelScope.launch {
            portalRepository.updateOrgLeadStage(orgId, leadId, stage)
                .onFailure { err -> _uiState.update { it.copy(bannerMessage = err.localizedMessage ?: "Failed to update lead stage.") } }
        }
    }

    // --- Invitations & Team Access ---

    fun issueInvitation(
        orgId: String,
        orgName: String,
        intendedRole: WorkspaceRole,
        branchScope: String,
        recipientEmail: String
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = portalRepository.createInvitation(
                orgId = orgId,
                orgName = orgName,
                intendedRole = intendedRole,
                branchScope = branchScope,
                recipientEmail = recipientEmail
            )
            _uiState.update { it.copy(isSubmitting = false) }
            result.onSuccess { token ->
                updateWizardSetup(orgId, "staff_invitations")
                _uiState.update {
                    it.copy(
                        lastGeneratedInviteToken = token,
                        bannerMessage = "Invitation created: $token"
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(bannerMessage = err.localizedMessage ?: "Unable to issue invitation.") }
            }
        }
    }

    fun revokeInvitation(token: String) {
        viewModelScope.launch {
            portalRepository.revokeInvitation(token)
                .onSuccess { _uiState.update { it.copy(bannerMessage = "Invitation $token revoked.") } }
                .onFailure { err -> _uiState.update { it.copy(bannerMessage = err.localizedMessage ?: "Failed to revoke invitation.") } }
        }
    }

    fun redeemInvitation(
        token: String,
        onRedeemed: (WorkspaceMembership) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = portalRepository.redeemInvitationToken(
                rawToken = token,
                userDisplayName = currentDisplayName,
                userEmail = currentEmail
            )
            _uiState.update { it.copy(isSubmitting = false) }
            result.onSuccess { membership ->
                val role = WorkspaceRole.fromRaw(membership.role)
                persistWorkspacePreference(role, membership.orgId)
                _uiState.update { it.copy(bannerMessage = "Joined ${membership.orgName} as ${role.label}!") }
                onRedeemed(membership)
            }.onFailure { err ->
                _uiState.update { it.copy(bannerMessage = err.localizedMessage ?: "Invalid or expired invitation code.") }
            }
        }
    }

    fun updateMemberAccess(orgId: String, memberUserId: String, status: MembershipStatus) {
        viewModelScope.launch {
            portalRepository.updateMemberStatus(orgId, memberUserId, status)
                .onSuccess { _uiState.update { it.copy(bannerMessage = "Member access updated to ${status.label}.") } }
                .onFailure { err -> _uiState.update { it.copy(bannerMessage = err.localizedMessage ?: "Unable to update member access.") } }
        }
    }

    fun leaveOrganization(orgId: String, onLeft: () -> Unit) {
        viewModelScope.launch {
            portalRepository.leaveOrganization(orgId)
                .onSuccess {
                    persistWorkspacePreference(WorkspaceRole.CLIENT, "")
                    _uiState.update { it.copy(bannerMessage = "Left organization workspace safely.") }
                    onLeft()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(bannerMessage = err.localizedMessage ?: "Unable to leave organization.") }
                }
        }
    }

    // --- FORGE Connect Inbox ---

    fun selectConversation(conversationId: String?) {
        messagesJob?.cancel()
        _uiState.update { it.copy(activeConversationId = conversationId, activeMessages = emptyList()) }
        if (conversationId != null) {
            messagesJob = viewModelScope.launch {
                portalRepository.observeMessages(conversationId, currentUserId)
                    .catch { e -> if (extractFsError(e) == null && e is CancellationException) throw e }
                    .collect { msgs -> _uiState.update { it.copy(activeMessages = msgs) } }
            }
        }
    }

    fun startConversation(
        title: String,
        conversationType: String,
        otherParticipantUid: String? = null,
        otherParticipantName: String? = null,
        orgId: String = "",
        initialMessage: String = ""
    ) {
        viewModelScope.launch {
            val uids = buildList {
                add(currentUserId)
                if (!otherParticipantUid.isNullOrBlank()) add(otherParticipantUid)
            }
            val names = buildMap {
                put(currentUserId, currentDisplayName)
                if (!otherParticipantUid.isNullOrBlank()) {
                    put(otherParticipantUid, otherParticipantName.orEmpty().ifBlank { "Member" })
                }
            }
            portalRepository.createConversation(
                title = title,
                conversationType = conversationType,
                participantUids = uids,
                participantNames = names,
                orgId = orgId,
                initialMessage = initialMessage
            ).onSuccess { convId ->
                selectConversation(convId)
            }.onFailure { err ->
                _uiState.update { it.copy(bannerMessage = err.localizedMessage ?: "Unable to open conversation.") }
            }
        }
    }

    fun sendInboxMessage(
        conversationId: String,
        text: String,
        cardType: MessageCardType = MessageCardType.TEXT,
        cardTitle: String = "",
        cardSubtitle: String = "",
        cardPayloadId: String = ""
    ) {
        if (text.isBlank() && cardType == MessageCardType.TEXT) return
        viewModelScope.launch {
            portalRepository.sendMessage(
                conversationId = conversationId,
                senderName = currentDisplayName,
                text = text,
                cardType = cardType,
                cardTitle = cardTitle,
                cardSubtitle = cardSubtitle,
                cardPayloadId = cardPayloadId
            ).onFailure { err ->
                _uiState.update { it.copy(bannerMessage = err.localizedMessage ?: "Message failed to send.") }
            }
        }
    }

    fun deletePersonalAccountSafely(onDeleted: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = portalRepository.deletePersonalAccountProfileOnly()
            _uiState.update { it.copy(isSubmitting = false) }
            result.onSuccess {
                onDeleted()
            }.onFailure { err ->
                _uiState.update { it.copy(bannerMessage = err.localizedMessage ?: "Cannot delete account right now.") }
            }
        }
    }

    override fun onCleared() {
        orgJobs.forEach { it.cancel() }
        messagesJob?.cancel()
        super.onCleared()
    }
}
