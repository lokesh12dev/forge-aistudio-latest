package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.attemptAutoSignIn
import com.example.core.authStateFlow
import com.example.core.configureAppCheck
import com.example.core.signOutUser
import com.example.core.switchGoogleAccount
import com.example.data.ai.ForgeAiService
import com.example.data.model.AppThemeMode
import com.example.data.model.PortalIntent
import com.example.data.model.UiState
import com.example.data.model.UnitSystem
import com.example.data.model.WorkspaceRole
import com.example.data.repository.ForgeRepository
import com.example.data.repository.PortalRepository
import com.example.ui.ForgeViewModel
import com.example.ui.PortalViewModel
import com.example.ui.routing.ForgeDestination
import com.example.ui.routing.RoutingInput
import com.example.ui.routing.SmartRouter
import com.example.ui.screens.AccessRestrictedScreen
import com.example.ui.screens.ClientOnboardingScreen
import com.example.ui.screens.ForgeSplashScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InboxScreen
import com.example.ui.screens.LearnAndGymsScreen
import com.example.ui.screens.LiveWorkoutRunnerScreen
import com.example.ui.screens.NutritionHubScreen
import com.example.ui.screens.OwnerBusinessWizardScreen
import com.example.ui.screens.OwnerOrgRegistrationScreen
import com.example.ui.screens.OwnerWorkspaceShell
import com.example.ui.screens.PortalSignInScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TrainAndLibraryScreen
import com.example.ui.screens.TrainerOnboardingScreen
import com.example.ui.screens.TrainerVerificationGateScreen
import com.example.ui.screens.TrainerWorkspaceShell
import com.example.ui.screens.UniversalWelcomeScreen
import com.example.ui.screens.WorkoutCompleteCelebrationDialog
import com.example.ui.screens.WorkspaceSelectorScreen
import com.example.ui.theme.ForgeFitnessTheme
import com.example.ui.theme.LocalForgeColors
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

private enum class ClientNavTab(
    val label: String,
    val icon: ImageVector,
    val tag: String
) {
    HOME("Home", Icons.Default.Home, "nav_home"),
    TRAIN("Train", Icons.Default.FitnessCenter, "nav_train"),
    FUEL("Fuel", Icons.Default.Restaurant, "nav_nutrition"),
    INBOX("Inbox", Icons.Default.Forum, "nav_inbox"),
    SETTINGS("Settings", Icons.Default.Person, "nav_profile")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must execute BEFORE any Firebase.ai / Firestore / ViewModel calls
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            ForgeAppRoot()
        }
    }
}

@Composable
private fun ForgeAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val authFlow = remember { Firebase.auth.authStateFlow() }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    var autoSignInChecked by remember { mutableStateOf(Firebase.auth.currentUser != null) }
    var selectedPortalIntent by remember { mutableStateOf<PortalIntent?>(null) }

    LaunchedEffect(Unit) {
        if (!autoSignInChecked) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { autoSignInChecked = true },
                onUnauthenticated = { autoSignInChecked = true },
                scope = scope
            )
        }
    }

    val user = currentUser
    when {
        !autoSignInChecked -> {
            ForgeFitnessTheme(themeMode = AppThemeMode.DARK) {
                ForgeSplashScreen(statusLabel = "Checking FORGE session...")
            }
        }

        user == null -> {
            ForgeFitnessTheme(themeMode = AppThemeMode.DARK) {
                val chosenPortal = selectedPortalIntent
                if (chosenPortal == null) {
                    UniversalWelcomeScreen(
                        onContinueToPortal = { selectedPortalIntent = it }
                    )
                } else {
                    PortalSignInScreen(
                        portalIntent = chosenPortal,
                        onBackToPortals = { selectedPortalIntent = null }
                    )
                }
            }
        }

        else -> {
            key(user.uid) {
                AuthenticatedForgeRouter(
                    userId = user.uid,
                    userDisplayName = user.displayName.orEmpty().ifBlank { "Athlete" },
                    userEmail = user.email.orEmpty(),
                    initialPortalIntent = selectedPortalIntent,
                    onConsumePortalIntent = { selectedPortalIntent = null }
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedForgeRouter(
    userId: String,
    userDisplayName: String,
    userEmail: String,
    initialPortalIntent: PortalIntent?,
    onConsumePortalIntent: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val forgeViewModel: ForgeViewModel = viewModel(
        key = "forge_$userId",
        factory = viewModelFactory {
            initializer {
                ForgeViewModel(
                    repository = ForgeRepository(context.applicationContext),
                    aiService = ForgeAiService(),
                    currentUserId = userId,
                    initialDisplayName = userDisplayName
                )
            }
        }
    )

    val portalViewModel: PortalViewModel = viewModel(
        key = "portal_$userId",
        factory = viewModelFactory {
            initializer {
                PortalViewModel(
                    portalRepository = PortalRepository(context.applicationContext),
                    forgeRepository = ForgeRepository(context.applicationContext),
                    currentUserId = userId,
                    currentDisplayName = userDisplayName,
                    currentEmail = userEmail
                )
            }
        }
    )

    val uiState by forgeViewModel.uiState.collectAsStateWithLifecycle()
    val portalState by portalViewModel.uiState.collectAsStateWithLifecycle()

    val themeMode = AppThemeMode.fromRaw(uiState.profile.themeMode)
    val unitSystem = UnitSystem.fromRaw(uiState.profile.unitSystem)
    val snackbarHostState = remember { SnackbarHostState() }

    // Router session overrides (strictly revalidated against server state by SmartRouter)
    var sessionIntent by remember { mutableStateOf(initialPortalIntent) }
    var requestedWorkspace by remember { mutableStateOf<WorkspaceRole?>(null) }
    var requestedOrgId by remember { mutableStateOf<String?>(null) }
    var forceClientOnboarding by remember { mutableStateOf(false) }
    var forceTrainerOnboarding by remember { mutableStateOf(false) }
    var forceOwnerRegistration by remember { mutableStateOf(false) }
    var forceOwnerWizardOrgId by remember { mutableStateOf<String?>(null) }
    var forceWorkspaceSelector by remember { mutableStateOf(false) }
    var ownerWizardDismissedForOrgId by remember { mutableStateOf<String?>(null) }

    val profileLoaded = uiState.profileState is UiState.Success || uiState.profileState is UiState.Error
    val resolvedDestination = remember(
        profileLoaded,
        uiState.profile,
        uiState.onboardingDismissedThisSession,
        portalState.isHydrated,
        portalState.trainerProfile,
        portalState.memberships,
        portalState.ownedOrganizations,
        sessionIntent,
        requestedWorkspace,
        requestedOrgId,
        forceClientOnboarding,
        forceTrainerOnboarding,
        forceOwnerRegistration,
        forceOwnerWizardOrgId,
        forceWorkspaceSelector,
        ownerWizardDismissedForOrgId
    ) {
        SmartRouter.resolveAuthenticatedDestination(
            RoutingInput(
                isHydrated = profileLoaded && portalState.isHydrated,
                profile = if (profileLoaded) uiState.profile else null,
                trainerProfile = portalState.trainerProfile,
                memberships = portalState.memberships,
                ownedOrganizations = portalState.ownedOrganizations,
                pendingIntent = sessionIntent,
                requestedWorkspace = requestedWorkspace,
                requestedOrgId = requestedOrgId,
                forceClientOnboarding = forceClientOnboarding || uiState.showOnboardingOverlay,
                forceTrainerOnboarding = forceTrainerOnboarding,
                forceOwnerRegistration = forceOwnerRegistration,
                forceOwnerWizardOrgId = forceOwnerWizardOrgId,
                forceWorkspaceSelector = forceWorkspaceSelector,
                clientOnboardingDismissed = uiState.onboardingDismissedThisSession,
                ownerWizardDismissedForOrgId = ownerWizardDismissedForOrgId
            )
        )
    }

    // Observe org context whenever entering an org-scoped destination
    LaunchedEffect(resolvedDestination) {
        when (resolvedDestination) {
            is ForgeDestination.OwnerBusinessWizard -> portalViewModel.observeOrganizationContext(resolvedDestination.orgId)
            is ForgeDestination.OwnerWorkspace -> portalViewModel.observeOrganizationContext(resolvedDestination.orgId)
            is ForgeDestination.TrainerWorkspace -> resolvedDestination.orgId?.let { portalViewModel.observeOrganizationContext(it) }
            else -> Unit
        }
    }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            forgeViewModel.clearStatusBanner()
        }
    }
    LaunchedEffect(portalState.bannerMessage) {
        val msg = portalState.bannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            portalViewModel.clearBanner()
        }
    }

    val switchToClient: () -> Unit = {
        onConsumePortalIntent()
        sessionIntent = null
        forceClientOnboarding = false
        forceTrainerOnboarding = false
        forceOwnerRegistration = false
        forceOwnerWizardOrgId = null
        forceWorkspaceSelector = false
        requestedWorkspace = WorkspaceRole.CLIENT
        requestedOrgId = null
        portalViewModel.persistWorkspacePreference(WorkspaceRole.CLIENT, "")
    }

    val handleSignOut: () -> Unit = {
        onConsumePortalIntent()
        signOutUser(credentialManager = credentialManager, scope = scope)
    }

    ForgeFitnessTheme(themeMode = themeMode) {
        // Active Live Workout Runner takes full-screen precedence across portals
        if (uiState.activeWorkout != null) {
            LiveWorkoutRunnerScreen(
                activeWorkout = uiState.activeWorkout!!,
                unitSystem = unitSystem,
                onUpdateSet = { exIdx, setIdx, w, reps, rpe, kind, toggle ->
                    forgeViewModel.updateActiveSet(exIdx, setIdx, w, reps, rpe, kind, toggle)
                },
                onUpdateNote = { exIdx, note -> forgeViewModel.updateActiveExerciseNote(exIdx, note) },
                onAddSet = { exIdx -> forgeViewModel.addSetToActiveExercise(exIdx) },
                onAddExercise = { ex -> forgeViewModel.addExerciseToActiveWorkout(ex) },
                onStartRest = { sec -> forgeViewModel.startRestTimer(sec) },
                onAddRestSeconds = { delta -> forgeViewModel.addRestSeconds(delta) },
                onToggleRestPause = { forgeViewModel.toggleRestPause() },
                onSkipRest = { forgeViewModel.skipRestTimer() },
                onFinishWorkout = { forgeViewModel.finishActiveWorkout() },
                onDiscardWorkout = { forgeViewModel.discardActiveWorkout() }
            )
        } else {
            when (val dest = resolvedDestination) {
                is ForgeDestination.Splash -> {
                    ForgeSplashScreen(statusLabel = "Loading your FORGE profile & authorized workspaces...")
                }

                is ForgeDestination.ClientOnboarding -> {
                    ClientOnboardingScreen(
                        initialProfile = uiState.profile,
                        onSkip = {
                            forceClientOnboarding = false
                            sessionIntent = null
                            onConsumePortalIntent()
                            forgeViewModel.skipOnboarding()
                        },
                        onComplete = { result ->
                            forceClientOnboarding = false
                            sessionIntent = null
                            onConsumePortalIntent()
                            forgeViewModel.saveClientOnboarding(result, themeMode)
                            if (result.optionalInviteToken.length >= 8) {
                                portalViewModel.redeemInvitation(result.optionalInviteToken) { }
                            }
                        }
                    )
                }

                is ForgeDestination.TrainerOnboarding -> {
                    TrainerOnboardingScreen(
                        existingProfile = portalState.trainerProfile,
                        defaultName = uiState.profile.displayName.ifBlank { userDisplayName },
                        isSubmitting = portalState.isSubmitting,
                        onSubmitApplication = { name, bio, yrs, specs, qual, cert, langs, avail, mode ->
                            portalViewModel.submitTrainerApplication(
                                displayName = name,
                                bio = bio,
                                yearsExperience = yrs,
                                specializations = specs,
                                qualifications = qual,
                                certifications = cert,
                                languages = langs,
                                availability = avail,
                                practiceMode = mode,
                                onSubmitted = {
                                    forceTrainerOnboarding = false
                                    requestedWorkspace = WorkspaceRole.TRAINER
                                }
                            )
                        },
                        onRedeemGymInvite = { token ->
                            portalViewModel.redeemInvitation(token) { membership ->
                                forceTrainerOnboarding = false
                                sessionIntent = null
                                onConsumePortalIntent()
                                requestedWorkspace = WorkspaceRole.fromRaw(membership.role)
                                requestedOrgId = membership.orgId
                            }
                        },
                        onSwitchToClient = switchToClient
                    )
                }

                is ForgeDestination.TrainerVerificationGate -> {
                    TrainerVerificationGateScreen(
                        status = dest.status,
                        trainerProfile = portalState.trainerProfile,
                        isSubmitting = portalState.isSubmitting,
                        onEditApplication = { forceTrainerOnboarding = true },
                        onRedeemGymInvite = { token ->
                            portalViewModel.redeemInvitation(token) { membership ->
                                sessionIntent = null
                                onConsumePortalIntent()
                                requestedWorkspace = WorkspaceRole.fromRaw(membership.role)
                                requestedOrgId = membership.orgId
                            }
                        },
                        onSwitchToClient = switchToClient
                    )
                }

                is ForgeDestination.TrainerWorkspace -> {
                    TrainerWorkspaceShell(
                        orgId = dest.orgId,
                        forgeState = uiState,
                        portalState = portalState,
                        currentUserId = userId,
                        snackbarHostState = snackbarHostState,
                        onOpenWorkspaceSwitcher = { forceWorkspaceSelector = true },
                        onStartConversation = { title, otherUid, otherName ->
                            portalViewModel.startConversation(
                                title = title,
                                conversationType = "COACHING",
                                otherParticipantUid = otherUid,
                                otherParticipantName = otherName,
                                orgId = dest.orgId.orEmpty()
                            )
                        },
                        onSelectConversation = { portalViewModel.selectConversation(it) },
                        onSendMessage = { convId, text, type, title, sub, payload ->
                            portalViewModel.sendInboxMessage(convId, text, type, title, sub, payload)
                        },
                        onStartWorkoutFromCard = { planId ->
                            forgeViewModel.startWorkoutByStarterId(planId)
                        }
                    )
                }

                is ForgeDestination.OwnerOrgRegistration -> {
                    OwnerOrgRegistrationScreen(
                        defaultEmail = userEmail,
                        isSubmitting = portalState.isSubmitting,
                        onCreateOrganization = { name, cat, country, curr, tz, addr, email, phone, branch, hours, facs ->
                            portalViewModel.createGymOrganization(
                                name = name,
                                businessCategory = cat,
                                country = country,
                                currency = curr,
                                timeZone = tz,
                                primaryAddress = addr,
                                contactEmail = email,
                                contactPhone = phone,
                                firstBranchName = branch,
                                operatingHours = hours,
                                facilities = facs,
                                onCreated = { newOrgId ->
                                    forceOwnerRegistration = false
                                    sessionIntent = null
                                    onConsumePortalIntent()
                                    requestedWorkspace = WorkspaceRole.OWNER
                                    requestedOrgId = newOrgId
                                    forceOwnerWizardOrgId = newOrgId
                                }
                            )
                        },
                        onJoinViaInvitation = { token ->
                            portalViewModel.redeemInvitation(token) { membership ->
                                forceOwnerRegistration = false
                                sessionIntent = null
                                onConsumePortalIntent()
                                requestedWorkspace = WorkspaceRole.fromRaw(membership.role)
                                requestedOrgId = membership.orgId
                            }
                        },
                        onSwitchToClient = switchToClient
                    )
                }

                is ForgeDestination.OwnerBusinessWizard -> {
                    val activeOrg = portalState.activeOrg
                        ?: portalState.ownedOrganizations.firstOrNull { it.id == dest.orgId }
                    if (activeOrg != null) {
                        OwnerBusinessWizardScreen(
                            org = activeOrg,
                            portalState = portalState,
                            onSaveStep = { stepId, hours, attendance, tax, crmStage, channels, done ->
                                portalViewModel.updateWizardSetup(
                                    orgId = activeOrg.id,
                                    completedStepId = stepId,
                                    operatingHours = hours,
                                    attendanceMethod = attendance,
                                    accountingTaxLabel = tax,
                                    crmDefaultStage = crmStage,
                                    commChannels = channels,
                                    markWizardCompleted = done
                                )
                            },
                            onCreatePlan = { n, c, p ->
                                portalViewModel.createMembershipPlan(activeOrg.id, n, c, p, activeOrg.currency, emptyList())
                            },
                            onIssueInvite = { role, email ->
                                portalViewModel.issueInvitation(activeOrg.id, activeOrg.name, role, activeOrg.firstBranchName, email)
                            },
                            onSkipToWorkspace = {
                                forceOwnerWizardOrgId = null
                                ownerWizardDismissedForOrgId = activeOrg.id
                                requestedWorkspace = WorkspaceRole.OWNER
                                requestedOrgId = activeOrg.id
                            }
                        )
                    } else {
                        ForgeSplashScreen(statusLabel = "Loading organization wizard...")
                    }
                }

                is ForgeDestination.OwnerWorkspace -> {
                    val activeOrg = portalState.activeOrg
                        ?: portalState.ownedOrganizations.firstOrNull { it.id == dest.orgId }
                    OwnerWorkspaceShell(
                        org = activeOrg,
                        portalState = portalState,
                        snackbarHostState = snackbarHostState,
                        onOpenWizard = { forceOwnerWizardOrgId = dest.orgId },
                        onOpenWorkspaceSwitcher = { forceWorkspaceSelector = true },
                        onCreatePlan = { n, c, p ->
                            portalViewModel.createMembershipPlan(dest.orgId, n, c, p, activeOrg?.currency ?: "INR", emptyList())
                        },
                        onAddLead = { n, contact, note ->
                            portalViewModel.addCrmLead(dest.orgId, n, contact, note)
                        },
                        onUpdateLeadStage = { leadId, stage ->
                            portalViewModel.updateLeadStage(dest.orgId, leadId, stage)
                        },
                        onIssueInvite = { role, email ->
                            portalViewModel.issueInvitation(
                                orgId = dest.orgId,
                                orgName = activeOrg?.name ?: "Gym Organization",
                                intendedRole = role,
                                branchScope = activeOrg?.firstBranchName ?: "Main Branch",
                                recipientEmail = email
                            )
                        },
                        onRevokeInvite = { token -> portalViewModel.revokeInvitation(token) },
                        onUpdateMemberStatus = { mUid, status ->
                            portalViewModel.updateMemberAccess(dest.orgId, mUid, status)
                        }
                    )
                }

                is ForgeDestination.WorkspaceSelector -> {
                    BackHandler { forceWorkspaceSelector = false }
                    WorkspaceSelectorScreen(
                        workspaces = portalState.authorizedWorkspaces,
                        onSelectWorkspace = { opt ->
                            forceWorkspaceSelector = false
                            sessionIntent = null
                            onConsumePortalIntent()
                            requestedWorkspace = opt.role
                            requestedOrgId = opt.orgId.ifBlank { null }
                            portalViewModel.persistWorkspacePreference(opt.role, opt.orgId)
                        },
                        onApplyAsTrainer = {
                            forceWorkspaceSelector = false
                            forceTrainerOnboarding = true
                        },
                        onRegisterGym = {
                            forceWorkspaceSelector = false
                            forceOwnerRegistration = true
                        }
                    )
                }

                is ForgeDestination.AccessRestricted -> {
                    AccessRestrictedScreen(
                        title = dest.title,
                        reason = dest.reason,
                        onReturnToPersonal = switchToClient,
                        onSignOut = handleSignOut
                    )
                }

                else -> {
                    ClientWorkspaceShell(
                        userId = userId,
                        userEmail = userEmail,
                        uiState = uiState,
                        portalState = portalState,
                        forgeViewModel = forgeViewModel,
                        portalViewModel = portalViewModel,
                        snackbarHostState = snackbarHostState,
                        onOpenOnboarding = { forceClientOnboarding = true },
                        onSelectWorkspace = { opt ->
                            sessionIntent = null
                            onConsumePortalIntent()
                            requestedWorkspace = opt.role
                            requestedOrgId = opt.orgId.ifBlank { null }
                            portalViewModel.persistWorkspacePreference(opt.role, opt.orgId)
                        },
                        onApplyAsTrainer = { forceTrainerOnboarding = true },
                        onRegisterGym = { forceOwnerRegistration = true },
                        onSwitchGoogleAccount = {
                            switchGoogleAccount(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = { },
                                onAuthError = { },
                                scope = scope
                            )
                        },
                        onDeleteAccount = {
                            portalViewModel.deletePersonalAccountSafely {
                                handleSignOut()
                            }
                        },
                        onSignOut = handleSignOut
                    )
                }
            }
        }

        uiState.completedWorkoutSummary?.let { summary ->
            WorkoutCompleteCelebrationDialog(
                summary = summary,
                unitSystem = unitSystem,
                onDismiss = { forgeViewModel.dismissCompletedSummary() }
            )
        }
    }
}

@Composable
private fun ClientWorkspaceShell(
    userId: String,
    userEmail: String,
    uiState: com.example.ui.ForgeUiSnapshot,
    portalState: com.example.ui.PortalUiState,
    forgeViewModel: ForgeViewModel,
    portalViewModel: PortalViewModel,
    snackbarHostState: SnackbarHostState,
    onOpenOnboarding: () -> Unit,
    onSelectWorkspace: (com.example.data.model.AuthorizedWorkspaceOption) -> Unit,
    onApplyAsTrainer: () -> Unit,
    onRegisterGym: () -> Unit,
    onSwitchGoogleAccount: () -> Unit,
    onDeleteAccount: () -> Unit,
    onSignOut: () -> Unit
) {
    val themeMode = AppThemeMode.fromRaw(uiState.profile.themeMode)
    val unitSystem = UnitSystem.fromRaw(uiState.profile.unitSystem)

    var selectedTab by remember { mutableIntStateOf(0) }
    var pendingNutritionSubTab by remember { mutableIntStateOf(-1) }
    var learnOverlaySubTab by remember { mutableIntStateOf(-1) }

    if (learnOverlaySubTab >= 0) {
        BackHandler { learnOverlaySubTab = -1 }
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, LocalForgeColors.current.cardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(onClick = { learnOverlaySubTab = -1 }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Text("Learn, Tools & Gyms", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                LearnAndGymsScreen(
                    initialSubTab = learnOverlaySubTab,
                    onConsumeInitialSubTab = { },
                    onLogRecipe = { recipe, meal -> forgeViewModel.logRecipe(recipe, meal) },
                    modifier = Modifier.fillMaxSize().widthIn(max = 720.dp)
                )
            }
        }
        return
    }

    BackHandler(enabled = selectedTab != 0) { selectedTab = 0 }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp
        val tabs = ClientNavTab.entries

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(containerColor = LocalForgeColors.current.navSurface) {
                        tabs.forEachIndexed { idx, tab ->
                            NavigationBarItem(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(containerColor = LocalForgeColors.current.navSurface) {
                        tabs.forEachIndexed { idx, tab ->
                            NavigationRailItem(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentModifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp)

                        when (selectedTab) {
                            0 -> HomeScreen(
                                uiState = uiState,
                                onSelectDate = { forgeViewModel.selectDate(it) },
                                onShiftWeek = { forgeViewModel.shiftWeek(it) },
                                onStartFeaturedPlan = { forgeViewModel.startWorkoutFromStarterPlan(it) },
                                onAddWater = { forgeViewModel.addWater(it) },
                                onNavigateToScan = {
                                    pendingNutritionSubTab = 1
                                    selectedTab = 2
                                },
                                onNavigateToCoach = {
                                    pendingNutritionSubTab = 2
                                    selectedTab = 2
                                },
                                onNavigateToTools = { learnOverlaySubTab = 2 },
                                onNavigateToGyms = { learnOverlaySubTab = 3 },
                                onNavigateToTrain = { selectedTab = 1 },
                                onNavigateToNutrition = {
                                    pendingNutritionSubTab = 0
                                    selectedTab = 2
                                },
                                modifier = contentModifier
                            )

                            1 -> TrainAndLibraryScreen(
                                uiState = uiState,
                                onStartStarterPlan = { forgeViewModel.startWorkoutFromStarterPlan(it) },
                                onStartCustomPlan = { forgeViewModel.startWorkoutFromCustomPlan(it) },
                                onStartSingleExercise = { forgeViewModel.startWorkoutFromSingleExercise(it) },
                                onCreateCustomPlan = { name, cat, lvl, mins, exList ->
                                    forgeViewModel.createCustomPlan(name, cat, lvl, mins, exList)
                                },
                                onDeletePlan = { forgeViewModel.deletePlan(it) },
                                onDeleteWorkout = { forgeViewModel.deleteWorkout(it) },
                                modifier = contentModifier
                            )

                            2 -> NutritionHubScreen(
                                uiState = uiState,
                                initialSubTab = if (pendingNutritionSubTab >= 0) pendingNutritionSubTab else 0,
                                onConsumeInitialSubTab = { pendingNutritionSubTab = -1 },
                                onLogCatalogFood = { item, meal, servings ->
                                    forgeViewModel.logFoodFromCatalog(item, meal, servings)
                                },
                                onLogCustomFood = { meal, name, serving, cal, p, c, f, fib, src ->
                                    forgeViewModel.logCustomFood(meal, name, serving, cal, p, c, f, fib, src)
                                },
                                onDeleteFoodLog = { forgeViewModel.deleteFoodLog(it) },
                                onAnalyzeFoodBitmap = { bmp, mode -> forgeViewModel.analyzeFoodBitmap(bmp, mode) },
                                onClearAiScan = { forgeViewModel.clearAiScanResult() },
                                onSendCoachPrompt = { forgeViewModel.sendCoachMessage(it) },
                                onLogWeight = { kg, note -> forgeViewModel.logBodyWeight(kg, note) },
                                modifier = contentModifier
                            )

                            3 -> InboxScreen(
                                portalState = portalState,
                                currentUserId = userId,
                                onSelectConversation = { portalViewModel.selectConversation(it) },
                                onCreateConversation = { title, type, msg ->
                                    portalViewModel.startConversation(
                                        title = title,
                                        conversationType = type,
                                        initialMessage = msg
                                    )
                                },
                                onSendMessage = { convId, text, type, title, sub, payload ->
                                    portalViewModel.sendInboxMessage(convId, text, type, title, sub, payload)
                                },
                                onStartWorkoutFromCard = { planId ->
                                    forgeViewModel.startWorkoutByStarterId(planId)
                                },
                                modifier = contentModifier
                            )

                            else -> ProfileScreen(
                                uiState = uiState,
                                portalState = portalState,
                                userEmail = userEmail,
                                onUpdateTheme = { forgeViewModel.updateThemeMode(it) },
                                onUpdateUnits = { forgeViewModel.updateUnitSystem(it) },
                                onToggleNotifications = { forgeViewModel.toggleNotifications(it) },
                                onSaveMetricsAndGoals = { name, goal, level, h, w, tw, cal, p, c, f ->
                                    forgeViewModel.saveProfileSettings(
                                        displayName = name,
                                        goal = goal,
                                        experienceLevel = level,
                                        unitSystem = unitSystem,
                                        themeMode = themeMode,
                                        heightCm = h,
                                        currentWeightKg = w,
                                        targetWeightKg = tw,
                                        dailyCalorieGoal = cal,
                                        proteinGoalG = p,
                                        carbsGoalG = c,
                                        fatGoalG = f,
                                        onboardingCompleted = true
                                    )
                                },
                                onReopenOnboarding = onOpenOnboarding,
                                onSelectWorkspace = onSelectWorkspace,
                                onApplyAsTrainer = onApplyAsTrainer,
                                onRegisterGym = onRegisterGym,
                                onRedeemInvitationToken = { token ->
                                    portalViewModel.redeemInvitation(token) { membership ->
                                        val role = WorkspaceRole.fromRaw(membership.role)
                                        onSelectWorkspace(
                                            com.example.data.model.AuthorizedWorkspaceOption(
                                                id = "redeemed_${membership.orgId}",
                                                title = membership.orgName,
                                                subtitle = role.label,
                                                role = role,
                                                orgId = membership.orgId,
                                                orgName = membership.orgName
                                            )
                                        )
                                    }
                                },
                                onSwitchGoogleAccount = onSwitchGoogleAccount,
                                onDeleteAccount = onDeleteAccount,
                                onSignOut = onSignOut,
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }
        }
    }
}
