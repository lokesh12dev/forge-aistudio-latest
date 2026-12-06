package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ForgeCatalogData
import com.example.data.model.MessageCardType
import com.example.data.model.TrainerProfile
import com.example.data.model.TrainerVerificationStatus
import com.example.data.model.WorkspaceRole
import com.example.ui.ForgeUiSnapshot
import com.example.ui.PortalUiState
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeCrimsonButton
import com.example.ui.components.ForgeStatusBadge
import com.example.ui.components.ForgeTagChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedPillRow
import com.example.ui.theme.ForgeActiveCrimson
import com.example.ui.theme.ForgeAmbienceGradient
import com.example.ui.theme.ForgeBackground
import com.example.ui.theme.ForgeBorder
import com.example.ui.theme.ForgeDeepCrimson
import com.example.ui.theme.ForgePrimaryText
import com.example.ui.theme.ForgeSecondaryText
import com.example.ui.theme.ForgeSuccess
import com.example.ui.theme.ForgeSurface
import com.example.ui.theme.ForgeWarning

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrainerOnboardingScreen(
    existingProfile: TrainerProfile?,
    defaultName: String,
    isSubmitting: Boolean,
    onSubmitApplication: (
        displayName: String,
        bio: String,
        yearsExperience: Long,
        specializations: List<String>,
        qualifications: String,
        certifications: String,
        languages: List<String>,
        availability: String,
        practiceMode: String
    ) -> Unit,
    onRedeemGymInvite: (String) -> Unit,
    onSwitchToClient: () -> Unit
) {
    var pathTab by remember { mutableIntStateOf(0) } // 0 = Independent Application, 1 = Gym Invite Token
    var displayName by remember { mutableStateOf(existingProfile?.displayName?.ifBlank { defaultName } ?: defaultName) }
    var bio by remember { mutableStateOf(existingProfile?.bio.orEmpty()) }
    var yearsText by remember { mutableStateOf((existingProfile?.yearsExperience ?: 2L).toString()) }
    var specializations by remember {
        mutableStateOf(
            existingProfile?.specializations?.ifEmpty { listOf("Strength & Hypertrophy") }?.toSet()
                ?: setOf("Strength & Hypertrophy")
        )
    }
    var qualifications by remember { mutableStateOf(existingProfile?.qualifications.orEmpty()) }
    var certifications by remember { mutableStateOf(existingProfile?.certifications.orEmpty()) }
    var languagesText by remember { mutableStateOf(existingProfile?.languages?.joinToString(", ") ?: "English") }
    var availability by remember { mutableStateOf(existingProfile?.availability?.ifBlank { "Mon–Sat · 06:00 AM – 08:00 PM" } ?: "Mon–Sat · 06:00 AM – 08:00 PM") }
    var inviteToken by remember { mutableStateOf("") }

    val allSpecs = listOf(
        "Strength & Hypertrophy",
        "Fat Loss",
        "Athletic Conditioning",
        "Powerlifting",
        "Mobility & Rehab",
        "Nutrition Coaching"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ForgeAmbienceGradient)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ForgeStatusBadge(label = "FORGE TRAINER", accentColor = ForgeActiveCrimson)
                TextButton(
                    onClick = onSwitchToClient,
                    modifier = Modifier.testTag("trainer_onboarding_to_client")
                ) {
                    Text("Personal Fitness", color = ForgeSecondaryText)
                }
            }

            Text(
                text = "Set up your coaching workspace",
                style = MaterialTheme.typography.headlineLarge,
                color = ForgePrimaryText
            )
            Text(
                text = "Submit your professional credentials for verification, or redeem an authorized gym invitation token.",
                style = MaterialTheme.typography.bodyMedium,
                color = ForgeSecondaryText
            )

            SegmentedPillRow(
                tabs = listOf("Apply Independently", "Join via Gym Invite"),
                selectedIndex = pathTab,
                onSelect = { pathTab = it },
                testTagPrefix = "trainer_path_tab"
            )

            if (pathTab == 0) {
                ForgeCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it },
                            label = { Text("Coach Display Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("trainer_name_input")
                        )
                        OutlinedTextField(
                            value = bio,
                            onValueChange = { bio = it },
                            label = { Text("Professional Coaching Bio") },
                            placeholder = { Text("Coaching philosophy, clientele focus, and training methodology") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = yearsText,
                            onValueChange = { yearsText = it.filter(Char::isDigit).take(2) },
                            label = { Text("Years of Coaching Experience") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("Specializations", style = MaterialTheme.typography.labelLarge, color = ForgeSecondaryText)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            allSpecs.forEach { spec ->
                                val picked = spec in specializations
                                FilterChip(
                                    selected = picked,
                                    onClick = {
                                        specializations = if (picked && specializations.size > 1) {
                                            specializations - spec
                                        } else specializations + spec
                                    },
                                    label = { Text(spec) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = qualifications,
                            onValueChange = { qualifications = it },
                            label = { Text("Qualifications & Education") },
                            placeholder = { Text("e.g., B.Sc. Exercise Science, CSCS") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = certifications,
                            onValueChange = { certifications = it },
                            label = { Text("Certifications (ACE, NASM, ISSA, etc.)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = languagesText,
                            onValueChange = { languagesText = it },
                            label = { Text("Coaching Languages (comma separated)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = availability,
                            onValueChange = { availability = it },
                            label = { Text("Coaching Availability") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                ForgeCrimsonButton(
                    text = "Submit for Trainer Verification",
                    loading = isSubmitting,
                    enabled = displayName.isNotBlank() && qualifications.isNotBlank(),
                    onClick = {
                        onSubmitApplication(
                            displayName,
                            bio,
                            yearsText.toLongOrNull() ?: 1L,
                            specializations.toList(),
                            qualifications,
                            certifications,
                            languagesText.split(",").map { it.trim() }.filter { it.isNotBlank() }.ifEmpty { listOf("English") },
                            availability,
                            "INDEPENDENT"
                        )
                    },
                    modifier = Modifier.testTag("trainer_submit_verification_button")
                )

                Text(
                    text = "Submitting sets your status to Verification Pending. Verified coaching badges and client roster tools unlock only after approval or an authorized gym invitation.",
                    style = MaterialTheme.typography.labelSmall,
                    color = ForgeSecondaryText
                )
            } else {
                ForgeCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Default.Key, contentDescription = null, tint = ForgeActiveCrimson, modifier = Modifier.size(28.dp))
                        Text("Redeem Gym Trainer Invitation", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Enter the single-use invitation token generated by your gym owner or branch manager to activate your verified gym trainer workspace.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForgeSecondaryText
                        )
                        OutlinedTextField(
                            value = inviteToken,
                            onValueChange = { inviteToken = it.uppercase() },
                            label = { Text("Invitation Token") },
                            placeholder = { Text("FRG-XXXX-XXXX-XXXX") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("trainer_invite_token_input")
                        )
                        ForgeCrimsonButton(
                            text = "Verify & Join Gym as Trainer",
                            loading = isSubmitting,
                            enabled = inviteToken.trim().length >= 8,
                            onClick = { onRedeemGymInvite(inviteToken.trim()) },
                            modifier = Modifier.testTag("trainer_redeem_invite_button")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TrainerVerificationGateScreen(
    status: TrainerVerificationStatus,
    trainerProfile: TrainerProfile?,
    isSubmitting: Boolean,
    onEditApplication: () -> Unit,
    onRedeemGymInvite: (String) -> Unit,
    onSwitchToClient: () -> Unit
) {
    var showInviteDialog by remember { mutableStateOf(false) }
    var tokenInput by remember { mutableStateOf("") }

    val badgeColor = when (status) {
        TrainerVerificationStatus.VERIFICATION_PENDING -> ForgeWarning
        TrainerVerificationStatus.INFO_REQUIRED -> ForgeWarning
        TrainerVerificationStatus.APPROVED -> ForgeSuccess
        else -> ForgeActiveCrimson
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ForgeAmbienceGradient)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ForgeStatusBadge(label = status.label, accentColor = badgeColor)
            Text(
                text = when (status) {
                    TrainerVerificationStatus.VERIFICATION_PENDING -> "Your Trainer Profile Is Under Review"
                    TrainerVerificationStatus.INFO_REQUIRED -> "Additional Credentials Needed"
                    TrainerVerificationStatus.RESTRICTED -> "Trainer Workspace Restricted"
                    TrainerVerificationStatus.SUSPENDED -> "Trainer Access Suspended"
                    else -> "Trainer Status"
                },
                style = MaterialTheme.typography.headlineLarge,
                color = ForgePrimaryText
            )
            Text(
                text = status.guidance,
                style = MaterialTheme.typography.bodyLarge,
                color = ForgeSecondaryText
            )

            trainerProfile?.let { tp ->
                ForgeCard(modifier = Modifier.fillMaxWidth()) {
                    Text(tp.displayName, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${tp.yearsExperience} yrs experience · ${tp.specializations.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ForgeSecondaryText
                    )
                    if (tp.certifications.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Certifications: ${tp.certifications}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ForgeSecondaryText
                        )
                    }
                }
            }

            ForgeCrimsonButton(
                text = "Redeem Gym Invitation Token",
                onClick = { showInviteDialog = true },
                modifier = Modifier.testTag("trainer_gate_redeem_button")
            )

            OutlinedButton(
                onClick = onEditApplication,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 50.dp)
            ) {
                Text("Edit Coaching Application")
            }

            OutlinedButton(
                onClick = onSwitchToClient,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 50.dp)
                    .testTag("trainer_gate_to_client")
            ) {
                Text("Use Personal Fitness Workspace")
            }
        }
    }

    if (showInviteDialog) {
        AlertDialog(
            onDismissRequest = { showInviteDialog = false },
            title = { Text("Enter Gym Invitation Token") },
            text = {
                OutlinedTextField(
                    value = tokenInput,
                    onValueChange = { tokenInput = it.uppercase() },
                    label = { Text("Invitation Code") },
                    placeholder = { Text("FRG-XXXX-XXXX-XXXX") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    enabled = !isSubmitting && tokenInput.trim().length >= 8,
                    onClick = {
                        showInviteDialog = false
                        onRedeemGymInvite(tokenInput.trim())
                    }
                ) { Text("Verify & Join") }
            },
            dismissButton = {
                TextButton(onClick = { showInviteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun TrainerWorkspaceShell(
    orgId: String?,
    forgeState: ForgeUiSnapshot,
    portalState: PortalUiState,
    currentUserId: String,
    snackbarHostState: SnackbarHostState,
    onOpenWorkspaceSwitcher: () -> Unit,
    onStartConversation: (title: String, otherUid: String?, otherName: String?) -> Unit,
    onSelectConversation: (String?) -> Unit,
    onSendMessage: (String, String, MessageCardType, String, String, String) -> Unit,
    onStartWorkoutFromCard: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showInboxOverlay by remember { mutableStateOf(false) }

    val trainerMembership = portalState.memberships.firstOrNull {
        WorkspaceRole.fromRaw(it.role) == WorkspaceRole.TRAINER && (orgId == null || it.orgId == orgId)
    }
    val orgTitle = trainerMembership?.orgName?.ifBlank { "Independent Coach" } ?: "Independent Coach"

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(
                color = ForgeSurface,
                border = BorderStroke(1.dp, ForgeBorder.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("FORGE TRAINER", style = MaterialTheme.typography.labelLarge, color = ForgeActiveCrimson)
                        Text(orgTitle, style = MaterialTheme.typography.titleMedium, color = ForgePrimaryText)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = { showInboxOverlay = !showInboxOverlay },
                            shape = CircleShape,
                            color = if (showInboxOverlay) ForgeActiveCrimson else ForgeDeepCrimson,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("trainer_inbox_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Forum, contentDescription = "Coaching Inbox", tint = ForgePrimaryText, modifier = Modifier.size(18.dp))
                                Text("Inbox", style = MaterialTheme.typography.labelMedium, color = ForgePrimaryText)
                            }
                        }
                        IconButton(
                            onClick = onOpenWorkspaceSwitcher,
                            modifier = Modifier.testTag("trainer_switch_workspace")
                        ) {
                            Icon(Icons.Default.SwapHoriz, contentDescription = "Switch Workspace", tint = ForgePrimaryText)
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (!showInboxOverlay) {
                NavigationBar(containerColor = ForgeSurface) {
                    val items = listOf(
                        Triple("Dashboard", Icons.Default.Dashboard, "trainer_tab_dashboard"),
                        Triple("Roster", Icons.Default.Groups, "trainer_tab_roster"),
                        Triple("Programs", Icons.Default.FitnessCenter, "trainer_tab_programs"),
                        Triple("Schedule", Icons.Default.CalendarMonth, "trainer_tab_schedule")
                    )
                    items.forEachIndexed { idx, (label, icon, tag) ->
                        NavigationBarItem(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) },
                            modifier = Modifier.testTag(tag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ForgeBackground)
                .padding(innerPadding)
        ) {
            if (showInboxOverlay) {
                InboxScreen(
                    portalState = portalState,
                    currentUserId = currentUserId,
                    onSelectConversation = onSelectConversation,
                    onCreateConversation = { title, type, msg ->
                        onStartConversation(title, null, null)
                    },
                    onSendMessage = onSendMessage,
                    onStartWorkoutFromCard = onStartWorkoutFromCard
                )
            } else {
                when (selectedTab) {
                    0 -> TrainerDashboardTab(
                        orgTitle = orgTitle,
                        rosterCount = portalState.orgMembers.count { WorkspaceRole.fromRaw(it.role) == WorkspaceRole.CLIENT },
                        programCount = forgeState.plans.size + ForgeCatalogData.starterPlans.size,
                        conversationCount = portalState.conversations.size,
                        onOpenInbox = { showInboxOverlay = true },
                        onOpenPrograms = { selectedTab = 2 }
                    )

                    1 -> TrainerRosterTab(
                        members = portalState.orgMembers.filter { it.userId != currentUserId },
                        onMessageMember = { member ->
                            onStartConversation(
                                "Coaching · ${member.displayName.ifBlank { member.email }}",
                                member.userId,
                                member.displayName
                            )
                            showInboxOverlay = true
                        }
                    )

                    2 -> TrainerProgramsTab(
                        customPlans = forgeState.plans,
                        onStartPlan = onStartWorkoutFromCard
                    )

                    else -> TrainerScheduleTab(
                        availability = portalState.trainerProfile?.availability.orEmpty()
                    )
                }
            }
        }
    }
}

@Composable
private fun TrainerDashboardTab(
    orgTitle: String,
    rosterCount: Int,
    programCount: Int,
    conversationCount: Int,
    onOpenInbox: () -> Unit,
    onOpenPrograms: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                ForgeStatusBadge(label = "Authorized Coaching Workspace", accentColor = ForgeSuccess)
                Spacer(modifier = Modifier.height(10.dp))
                Text(orgTitle, style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Only verified clients assigned to your coaching roster appear here. Zero fabricated client telemetry.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ForgeSecondaryText
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TrainerMetricPill("$rosterCount", "Assigned Clients")
                    TrainerMetricPill("$programCount", "Programs")
                    TrainerMetricPill("$conversationCount", "Active Threads")
                }
            }
        }
        item {
            ForgeCrimsonButton(
                text = "Open Coaching Inbox (FORGE Connect)",
                onClick = onOpenInbox
            )
        }
        item {
            OutlinedButton(
                onClick = onOpenPrograms,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 50.dp)
            ) {
                Text("Browse & Program Training Templates")
            }
        }
    }
}

@Composable
private fun TrainerRosterTab(
    members: List<com.example.data.model.WorkspaceMembership>,
    onMessageMember: (com.example.data.model.WorkspaceMembership) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(title = "Assigned Roster")
        }
        if (members.isEmpty()) {
            item {
                ForgeCard(modifier = Modifier.fillMaxWidth()) {
                    Text("No assigned clients yet", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Clients appear here strictly after accepting a coaching or gym invitation. Unassigned user profiles are never exposed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ForgeSecondaryText
                    )
                }
            }
        } else {
            items(members, key = { it.id }) { m ->
                ForgeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(m.displayName.ifBlank { "Member" }, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${WorkspaceRole.fromRaw(m.role).label} · ${m.branchName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ForgeSecondaryText
                            )
                        }
                        OutlinedButton(onClick = { onMessageMember(m) }) {
                            Text("Message")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrainerProgramsTab(
    customPlans: List<com.example.data.model.WorkoutPlan>,
    onStartPlan: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SectionHeader(title = "Programming Library") }
        items(ForgeCatalogData.starterPlans, key = { it.id }) { plan ->
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(plan.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${plan.category} · ${plan.estimatedMinutes} min · ${plan.difficulty.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForgeSecondaryText
                        )
                    }
                    OutlinedButton(onClick = { onStartPlan(plan.id) }) {
                        Text("Preview")
                    }
                }
            }
        }
        if (customPlans.isNotEmpty()) {
            item { SectionHeader(title = "Your Custom Programs") }
            items(customPlans, key = { it.id }) { plan ->
                ForgeCard(modifier = Modifier.fillMaxWidth()) {
                    Text(plan.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${plan.category} · ${plan.estimatedMinutes} min · ${plan.exercises.size} exercises",
                        style = MaterialTheme.typography.bodySmall,
                        color = ForgeSecondaryText
                    )
                }
            }
        }
    }
}

@Composable
private fun TrainerScheduleTab(availability: String) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SectionHeader(title = "Coaching Schedule") }
        item {
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = ForgeActiveCrimson)
                    Column {
                        Text("Active Availability Window", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = availability.ifBlank { "Mon–Sat · 06:00 AM – 08:00 PM" },
                            style = MaterialTheme.typography.bodySmall,
                            color = ForgeSecondaryText
                        )
                    }
                }
            }
        }
        item {
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                Text("No booked coaching sessions today", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Confirmed client bookings will appear chronologically on your coaching calendar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ForgeSecondaryText
                )
            }
        }
    }
}

@Composable
private fun TrainerMetricPill(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = ForgePrimaryText)
        Text(label, style = MaterialTheme.typography.labelSmall, color = ForgeSecondaryText)
    }
}
