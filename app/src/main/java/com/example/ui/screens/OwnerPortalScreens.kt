package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.GymOrganization
import com.example.data.model.InvitationStatus
import com.example.data.model.LeadStage
import com.example.data.model.MembershipStatus
import com.example.data.model.WorkspaceRole
import com.example.ui.PortalUiState
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeCrimsonButton
import com.example.ui.components.ForgeStatusBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedPillRow
import com.example.ui.theme.ForgeActiveCrimson
import com.example.ui.theme.ForgeAmbienceGradient
import com.example.ui.theme.ForgeBackground
import com.example.ui.theme.ForgeBorder
import com.example.ui.theme.ForgePrimaryText
import com.example.ui.theme.ForgeSecondaryText
import com.example.ui.theme.ForgeSuccess
import com.example.ui.theme.ForgeSurface
import com.example.ui.theme.ForgeWarning

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnerOrgRegistrationScreen(
    defaultEmail: String,
    isSubmitting: Boolean,
    onCreateOrganization: (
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
        facilities: List<String>
    ) -> Unit,
    onJoinViaInvitation: (String) -> Unit,
    onSwitchToClient: () -> Unit
) {
    var pathTab by remember { mutableIntStateOf(0) } // 0 = Create new gym, 1 = Join existing via invite
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Strength & Conditioning") }
    var country by remember { mutableStateOf("India") }
    var currency by remember { mutableStateOf("INR") }
    var timeZone by remember { mutableStateOf("Asia/Kolkata") }
    var address by remember { mutableStateOf("") }
    var contactEmail by remember { mutableStateOf(defaultEmail) }
    var contactPhone by remember { mutableStateOf("") }
    var branchName by remember { mutableStateOf("Main Branch") }
    var hours by remember { mutableStateOf("05:30 AM - 10:00 PM") }
    var facilities by remember { mutableStateOf(setOf("Free Weights", "Power Racks", "Personal Training")) }
    var inviteToken by remember { mutableStateOf("") }

    val allFacilities = listOf("Free Weights", "Power Racks", "Cardio Zone", "Personal Training", "Group Studio", "Locker Rooms", "Recovery Sauna")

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
                ForgeStatusBadge(label = "FORGE OWNER", accentColor = ForgeActiveCrimson)
                TextButton(
                    onClick = onSwitchToClient,
                    modifier = Modifier.testTag("owner_reg_to_client")
                ) {
                    Text("Personal Fitness", color = ForgeSecondaryText)
                }
            }

            Text(
                text = "Launch your gym operating system",
                style = MaterialTheme.typography.headlineLarge,
                color = ForgePrimaryText
            )
            Text(
                text = "Register a new tenant-isolated gym organization or join an existing team with a verified invitation token.",
                style = MaterialTheme.typography.bodyMedium,
                color = ForgeSecondaryText
            )

            SegmentedPillRow(
                tabs = listOf("Create New Gym", "Join via Invite"),
                selectedIndex = pathTab,
                onSelect = { pathTab = it },
                testTagPrefix = "owner_reg_tab"
            )

            if (pathTab == 0) {
                ForgeCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Gym / Business Name *") },
                            placeholder = { Text("e.g., Ironhouse Performance Club") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("owner_gym_name_input")
                        )
                        Text("Business Category", style = MaterialTheme.typography.labelLarge, color = ForgeSecondaryText)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Strength & Conditioning", "Commercial Gym", "Boutique Studio", "Cross-Training").forEach { cat ->
                                FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = country,
                                onValueChange = { country = it },
                                label = { Text("Country") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = currency,
                                onValueChange = { currency = it.uppercase().take(5) },
                                label = { Text("Currency") },
                                singleLine = true,
                                modifier = Modifier.weight(0.7f)
                            )
                        }
                        OutlinedTextField(
                            value = timeZone,
                            onValueChange = { timeZone = it },
                            label = { Text("Time Zone") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Primary Location / Address") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = contactEmail,
                                onValueChange = { contactEmail = it },
                                label = { Text("Business Email") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = contactPhone,
                                onValueChange = { contactPhone = it },
                                label = { Text("Phone") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = branchName,
                                onValueChange = { branchName = it },
                                label = { Text("First Branch Name") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = hours,
                                onValueChange = { hours = it },
                                label = { Text("Operating Hours") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Text("Facilities", style = MaterialTheme.typography.labelLarge, color = ForgeSecondaryText)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            allFacilities.forEach { fac ->
                                val picked = fac in facilities
                                FilterChip(
                                    selected = picked,
                                    onClick = {
                                        facilities = if (picked) facilities - fac else facilities + fac
                                    },
                                    label = { Text(fac) }
                                )
                            }
                        }
                    }
                }

                ForgeCrimsonButton(
                    text = "Create Gym Organization",
                    loading = isSubmitting,
                    enabled = name.trim().length >= 2,
                    onClick = {
                        onCreateOrganization(
                            name.trim(),
                            category,
                            country,
                            currency,
                            timeZone,
                            address,
                            contactEmail,
                            contactPhone,
                            branchName,
                            hours,
                            facilities.toList()
                        )
                    },
                    modifier = Modifier.testTag("owner_create_org_button")
                )
            } else {
                ForgeCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Default.Key, contentDescription = null, tint = ForgeActiveCrimson, modifier = Modifier.size(28.dp))
                        Text("Join an Existing Gym Organization", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Access requires a verified single-use invitation token issued by the organization's owner or branch manager. Organizations cannot be joined by searching or guessing a name.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForgeSecondaryText
                        )
                        OutlinedTextField(
                            value = inviteToken,
                            onValueChange = { inviteToken = it.uppercase() },
                            label = { Text("Invitation Token") },
                            placeholder = { Text("FRG-XXXX-XXXX-XXXX") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("owner_join_token_input")
                        )
                        ForgeCrimsonButton(
                            text = "Redeem Invitation Token",
                            loading = isSubmitting,
                            enabled = inviteToken.trim().length >= 8,
                            onClick = { onJoinViaInvitation(inviteToken.trim()) },
                            modifier = Modifier.testTag("owner_redeem_invite_button")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OwnerBusinessWizardScreen(
    org: GymOrganization,
    portalState: PortalUiState,
    onSaveStep: (
        stepId: String,
        hours: String?,
        attendance: String?,
        tax: String?,
        crmStage: LeadStage?,
        channels: List<String>?,
        markCompleted: Boolean?
    ) -> Unit,
    onCreatePlan: (name: String, cycle: String, price: Double) -> Unit,
    onIssueInvite: (role: WorkspaceRole, email: String) -> Unit,
    onSkipToWorkspace: () -> Unit
) {
    val wizardSteps = listOf(
        "business_profile" to "Business Profile",
        "first_branch" to "First Branch Details",
        "membership_plans" to "Membership Plans",
        "staff_invitations" to "Staff & Trainer Invitations",
        "operating_schedule" to "Operating Schedule",
        "attendance_config" to "Attendance Configuration",
        "accounting_prefs" to "Accounting Preferences",
        "crm_config" to "CRM Configuration",
        "comm_channels" to "Communication Channels"
    )

    val completedSet = org.setupCompletedSteps.toSet()
    val progress = (completedSet.size.toFloat() / wizardSteps.size.toFloat()).coerceIn(0f, 1f)

    var showPlanDialog by remember { mutableStateOf(false) }
    var showInviteDialog by remember { mutableStateOf(false) }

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
                .widthIn(max = 600.dp)
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("OWNER SETUP WIZARD", style = MaterialTheme.typography.labelLarge, color = ForgeActiveCrimson)
                    Text(org.name, style = MaterialTheme.typography.headlineSmall, color = ForgePrimaryText)
                }
                TextButton(onClick = onSkipToWorkspace, modifier = Modifier.testTag("wizard_skip_to_os")) {
                    Text("Go to OS", color = ForgeSecondaryText)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = ForgeActiveCrimson,
                trackColor = ForgeBorder,
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${completedSet.size} of ${wizardSteps.size} operational modules configured",
                style = MaterialTheme.typography.labelSmall,
                color = ForgeSecondaryText
            )
            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(wizardSteps) { (id, title) ->
                    val done = id in completedSet
                    ForgeCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (done) ForgeSuccess else ForgeBorder
                                )
                                Column {
                                    Text(title, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = when (id) {
                                            "business_profile" -> "${org.businessCategory} · ${org.currency}"
                                            "first_branch" -> org.firstBranchName
                                            "membership_plans" -> "${portalState.orgPlans.size} plans configured"
                                            "staff_invitations" -> "${portalState.orgInvitations.size} invites issued"
                                            "operating_schedule" -> org.operatingHours
                                            "attendance_config" -> org.attendanceMethod
                                            "accounting_prefs" -> org.accountingTaxLabel
                                            "crm_config" -> "Default stage: ${LeadStage.fromRaw(org.crmDefaultStage).label}"
                                            else -> org.commChannels.joinToString(", ")
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ForgeSecondaryText
                                    )
                                }
                            }
                            when (id) {
                                "membership_plans" -> OutlinedButton(onClick = { showPlanDialog = true }) { Text("Add Plan") }
                                "staff_invitations" -> OutlinedButton(onClick = { showInviteDialog = true }) { Text("Invite") }
                                "operating_schedule" -> if (!done) OutlinedButton(onClick = { onSaveStep(id, org.operatingHours, null, null, null, null, null) }) { Text("Confirm") }
                                "attendance_config" -> if (!done) OutlinedButton(onClick = { onSaveStep(id, null, "QR Check-in + Front Desk", null, null, null, null) }) { Text("Enable QR") }
                                "accounting_prefs" -> if (!done) OutlinedButton(onClick = { onSaveStep(id, null, null, org.accountingTaxLabel, null, null, null) }) { Text("Confirm") }
                                "crm_config" -> if (!done) OutlinedButton(onClick = { onSaveStep(id, null, null, null, LeadStage.NEW, null, null) }) { Text("Activate") }
                                "comm_channels" -> if (!done) OutlinedButton(onClick = { onSaveStep(id, null, null, null, null, listOf("In-App Inbox", "Email"), null) }) { Text("Enable") }
                                else -> ForgeStatusBadge(label = "Ready", accentColor = ForgeSuccess)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            ForgeCrimsonButton(
                text = "Launch Owner Operating System",
                onClick = {
                    onSaveStep("wizard_done", null, null, null, null, null, true)
                    onSkipToWorkspace()
                },
                modifier = Modifier.testTag("wizard_launch_os_button")
            )
        }
    }

    if (showPlanDialog) {
        AddMembershipPlanDialog(
            currency = org.currency,
            onDismiss = { showPlanDialog = false },
            onSave = { n, c, p ->
                showPlanDialog = false
                onCreatePlan(n, c, p)
            }
        )
    }

    if (showInviteDialog) {
        IssueInvitationDialog(
            onDismiss = { showInviteDialog = false },
            onIssue = { role, email ->
                showInviteDialog = false
                onIssueInvite(role, email)
            }
        )
    }
}

@Composable
fun OwnerWorkspaceShell(
    org: GymOrganization?,
    portalState: PortalUiState,
    snackbarHostState: SnackbarHostState,
    onOpenWizard: () -> Unit,
    onOpenWorkspaceSwitcher: () -> Unit,
    onCreatePlan: (name: String, cycle: String, price: Double) -> Unit,
    onAddLead: (name: String, contact: String, goal: String) -> Unit,
    onUpdateLeadStage: (leadId: String, stage: LeadStage) -> Unit,
    onIssueInvite: (role: WorkspaceRole, email: String) -> Unit,
    onRevokeInvite: (token: String) -> Unit,
    onUpdateMemberStatus: (memberUid: String, status: MembershipStatus) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showPlanDialog by remember { mutableStateOf(false) }
    var showLeadDialog by remember { mutableStateOf(false) }
    var showInviteDialog by remember { mutableStateOf(false) }

    val orgName = org?.name ?: "Gym Workspace"
    val currency = org?.currency ?: "INR"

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
                        Text("FORGE OWNER OS", style = MaterialTheme.typography.labelLarge, color = ForgeActiveCrimson)
                        Text(orgName, style = MaterialTheme.typography.titleMedium, color = ForgePrimaryText)
                    }
                    IconButton(
                        onClick = onOpenWorkspaceSwitcher,
                        modifier = Modifier.testTag("owner_switch_workspace")
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = "Switch Workspace", tint = ForgePrimaryText)
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = ForgeSurface) {
                val tabs = listOf(
                    Triple("Overview", Icons.Default.Dashboard, "owner_tab_overview"),
                    Triple("Finance", Icons.Default.AccountBalance, "owner_tab_finance"),
                    Triple("CRM", Icons.Default.PersonAdd, "owner_tab_crm"),
                    Triple("Ops", Icons.Default.Groups, "owner_tab_ops"),
                    Triple("More", Icons.Default.MoreHoriz, "owner_tab_more")
                )
                tabs.forEachIndexed { idx, (label, icon, tag) ->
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
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ForgeBackground)
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        ForgeCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Organization Health", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${org?.firstBranchName ?: "Main Branch"} · ${org?.operatingHours ?: ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ForgeSecondaryText
                                    )
                                }
                                ForgeStatusBadge(label = "Live Tenant", accentColor = ForgeSuccess)
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                OwnerKpi("${portalState.orgMembers.size}", "Team & Members")
                                OwnerKpi("${portalState.orgPlans.size}", "Plans")
                                OwnerKpi("${portalState.orgLeads.size}", "CRM Leads")
                                OwnerKpi("${portalState.orgInvitations.count { it.status == InvitationStatus.PENDING.name }}", "Pending Invites")
                            }
                        }
                    }

                    item {
                        ForgeCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Revenue & Live Occupancy", style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "No verified billing transactions or check-ins recorded yet. Metrics update strictly from real organization records — zero estimated or placeholder numbers.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ForgeSecondaryText
                            )
                        }
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            ForgeCrimsonButton(
                                text = "Invite Staff / Trainer",
                                onClick = { showInviteDialog = true },
                                modifier = Modifier.weight(1f).testTag("owner_quick_invite")
                            )
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = onOpenWizard,
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 50.dp)
                        ) {
                            Text("Open 9-Step Setup Checklist (${org?.setupCompletedSteps?.size ?: 0}/9)")
                        }
                    }
                }

                1 -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeader(
                            title = "Membership Plans",
                            actionLabel = "+ Add Plan",
                            onActionClick = { showPlanDialog = true }
                        )
                    }
                    if (portalState.orgPlans.isEmpty()) {
                        item {
                            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                                Text("No membership plans configured", style = MaterialTheme.typography.titleSmall)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Create transparent monthly, quarterly, or personal training packages for your facility.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForgeSecondaryText
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                ForgeCrimsonButton(text = "Create First Membership Plan", onClick = { showPlanDialog = true })
                            }
                        }
                    } else {
                        items(portalState.orgPlans, key = { it.id }) { plan ->
                            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(plan.name, style = MaterialTheme.typography.titleMedium)
                                        Text(plan.billingCycle, style = MaterialTheme.typography.bodySmall, color = ForgeSecondaryText)
                                    }
                                    Text(
                                        text = "${plan.currency} ${plan.priceAmount.toInt()}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = ForgeActiveCrimson
                                    )
                                }
                            }
                        }
                    }
                    item {
                        ForgeCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Accounting & Tax Profile", style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Currency: $currency · Tax setting: ${org?.accountingTaxLabel ?: "Not configured"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ForgeSecondaryText
                            )
                        }
                    }
                }

                2 -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeader(
                            title = "CRM Lead Pipeline",
                            actionLabel = "+ Add Lead",
                            onActionClick = { showLeadDialog = true }
                        )
                    }
                    if (portalState.orgLeads.isEmpty()) {
                        item {
                            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                                Text("No leads in pipeline yet", style = MaterialTheme.typography.titleSmall)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Capture walk-ins, trial bookings, and coaching inquiries directly into your tenant-isolated CRM.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForgeSecondaryText
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                ForgeCrimsonButton(text = "Add Prospective Lead", onClick = { showLeadDialog = true })
                            }
                        }
                    } else {
                        items(portalState.orgLeads, key = { it.id }) { lead ->
                            val currentStage = LeadStage.fromRaw(lead.stage)
                            val nextStage = LeadStage.entries[(currentStage.ordinal + 1) % LeadStage.entries.size]
                            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(lead.fullName, style = MaterialTheme.typography.titleMedium)
                                        if (lead.contactInfo.isNotBlank()) {
                                            Text(lead.contactInfo, style = MaterialTheme.typography.bodySmall, color = ForgeSecondaryText)
                                        }
                                        if (lead.goalNote.isNotBlank()) {
                                            Text(lead.goalNote, style = MaterialTheme.typography.labelSmall, color = ForgeSecondaryText)
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        ForgeStatusBadge(label = currentStage.label, accentColor = ForgeActiveCrimson)
                                        TextButton(onClick = { onUpdateLeadStage(lead.id, nextStage) }) {
                                            Text("Move -> ${nextStage.label}")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeader(
                            title = "Staff & Trainer Invitations",
                            actionLabel = "+ Issue Token",
                            onActionClick = { showInviteDialog = true }
                        )
                    }
                    if (portalState.orgInvitations.isEmpty()) {
                        item {
                            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                                Text("No invitations issued yet", style = MaterialTheme.typography.titleSmall)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Generate secure single-use invitation tokens for trainers, branch managers, reception, accountants, or clients.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForgeSecondaryText
                                )
                            }
                        }
                    } else {
                        items(portalState.orgInvitations, key = { it.id }) { inv ->
                            val status = InvitationStatus.fromRaw(inv.status)
                            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(inv.token, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "${WorkspaceRole.fromRaw(inv.intendedRole).label} · ${inv.branchScope}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ForgeSecondaryText
                                        )
                                        if (inv.recipientEmail.isNotBlank()) {
                                            Text(inv.recipientEmail, style = MaterialTheme.typography.labelSmall, color = ForgeSecondaryText)
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        ForgeStatusBadge(
                                            label = status.label,
                                            accentColor = when (status) {
                                                InvitationStatus.PENDING -> ForgeWarning
                                                InvitationStatus.ACCEPTED -> ForgeSuccess
                                                else -> ForgeActiveCrimson
                                            }
                                        )
                                        Row {
                                            IconButton(
                                                onClick = {
                                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    clipboard.setPrimaryClip(ClipData.newPlainText("FORGE Invite Token", inv.token))
                                                }
                                            ) {
                                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy token", modifier = Modifier.size(18.dp))
                                            }
                                            if (status == InvitationStatus.PENDING) {
                                                TextButton(onClick = { onRevokeInvite(inv.token) }) {
                                                    Text("Revoke", color = MaterialTheme.colorScheme.error)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { SectionHeader(title = "Authorized Team & Members") }
                    items(portalState.orgMembers, key = { it.id }) { member ->
                        val role = WorkspaceRole.fromRaw(member.role)
                        val mStatus = MembershipStatus.fromRaw(member.status)
                        ForgeCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(member.displayName.ifBlank { "Member" }, style = MaterialTheme.typography.titleSmall)
                                    Text("${role.label} · ${member.branchName}", style = MaterialTheme.typography.bodySmall, color = ForgeSecondaryText)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ForgeStatusBadge(
                                        label = mStatus.label,
                                        accentColor = if (mStatus == MembershipStatus.ACTIVE) ForgeSuccess else ForgeWarning
                                    )
                                    if (role != WorkspaceRole.OWNER) {
                                        TextButton(
                                            onClick = {
                                                val next = if (mStatus == MembershipStatus.ACTIVE) MembershipStatus.REVOKED else MembershipStatus.ACTIVE
                                                onUpdateMemberStatus(member.userId, next)
                                            }
                                        ) {
                                            Text(if (mStatus == MembershipStatus.ACTIVE) "Revoke" else "Restore")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { SectionHeader(title = "Organization Controls") }
                    item {
                        ForgeCard(modifier = Modifier.fillMaxWidth()) {
                            Text(orgName, style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${org?.businessCategory.orEmpty()} · ${org?.country.orEmpty()} (${org?.timeZone.orEmpty()})",
                                style = MaterialTheme.typography.bodySmall,
                                color = ForgeSecondaryText
                            )
                            if (!org?.primaryAddress.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(org?.primaryAddress.orEmpty(), style = MaterialTheme.typography.labelSmall, color = ForgeSecondaryText)
                            }
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = onOpenWizard,
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 50.dp)
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Reopen Business Setup Wizard")
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = onOpenWorkspaceSwitcher,
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 50.dp)
                        ) {
                            Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Switch Workspace")
                        }
                    }
                }
            }
        }
    }

    if (showPlanDialog) {
        AddMembershipPlanDialog(
            currency = currency,
            onDismiss = { showPlanDialog = false },
            onSave = { n, c, p ->
                showPlanDialog = false
                onCreatePlan(n, c, p)
            }
        )
    }

    if (showLeadDialog) {
        AddCrmLeadDialog(
            onDismiss = { showLeadDialog = false },
            onSave = { n, contact, note ->
                showLeadDialog = false
                onAddLead(n, contact, note)
            }
        )
    }

    if (showInviteDialog) {
        IssueInvitationDialog(
            onDismiss = { showInviteDialog = false },
            onIssue = { role, email ->
                showInviteDialog = false
                onIssueInvite(role, email)
            }
        )
    }
}

@Composable
private fun OwnerKpi(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = ForgePrimaryText)
        Text(label, style = MaterialTheme.typography.labelSmall, color = ForgeSecondaryText)
    }
}

@Composable
private fun AddMembershipPlanDialog(
    currency: String,
    onDismiss: () -> Unit,
    onSave: (String, String, Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var cycle by remember { mutableStateOf("Monthly") }
    var priceText by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Membership Plan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Plan Name") }, singleLine = true)
                OutlinedTextField(value = cycle, onValueChange = { cycle = it }, label = { Text("Billing Cycle (Monthly / Quarterly)") }, singleLine = true)
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Price ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank() && (priceText.toDoubleOrNull() ?: -1.0) >= 0.0,
                onClick = { onSave(name.trim(), cycle.trim().ifBlank { "Monthly" }, priceText.toDoubleOrNull() ?: 0.0) }
            ) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddCrmLeadDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add CRM Lead") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name") }, singleLine = true)
                OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("Email or Phone") }, singleLine = true)
                OutlinedTextField(value = goal, onValueChange = { goal = it }, label = { Text("Fitness Goal / Interest") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(enabled = fullName.isNotBlank(), onClick = { onSave(fullName.trim(), contact.trim(), goal.trim()) }) {
                Text("Add Lead")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IssueInvitationDialog(
    onDismiss: () -> Unit,
    onIssue: (WorkspaceRole, String) -> Unit
) {
    var selectedRole by remember { mutableStateOf(WorkspaceRole.TRAINER) }
    var recipientEmail by remember { mutableStateOf("") }
    val roles = listOf(
        WorkspaceRole.TRAINER,
        WorkspaceRole.BRANCH_MANAGER,
        WorkspaceRole.RECEPTION,
        WorkspaceRole.ACCOUNTANT,
        WorkspaceRole.CLIENT
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Issue Single-Use Invitation") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Intended Role", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    roles.forEach { role ->
                        FilterChip(
                            selected = selectedRole == role,
                            onClick = { selectedRole = role },
                            label = { Text(role.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = recipientEmail,
                    onValueChange = { recipientEmail = it },
                    label = { Text("Recipient Email (Optional)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = { onIssue(selectedRole, recipientEmail.trim()) }) {
                Text("Generate Token")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
