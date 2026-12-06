package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sports
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.core.onGoogleSignInClicked
import com.example.core.switchGoogleAccount
import com.example.data.model.PortalIntent
import com.example.ui.components.ForgeBrandMark
import com.example.ui.components.ForgeCrimsonButton
import com.example.ui.components.ForgeTagChip
import com.example.ui.components.OfficialGoogleSignInButton
import com.example.ui.theme.ForgeActiveCrimson
import com.example.ui.theme.ForgeAmbienceGradient
import com.example.ui.theme.ForgeBackground
import com.example.ui.theme.ForgeBorder
import com.example.ui.theme.ForgeCrimson
import com.example.ui.theme.ForgeDeepCrimson
import com.example.ui.theme.ForgePrimaryText
import com.example.ui.theme.ForgeSecondaryText
import com.example.ui.theme.ForgeSurface

@Composable
fun ForgeSplashScreen(
    statusLabel: String = "Checking session & workspaces..."
) {
    val infiniteTransition = rememberInfiniteTransition(label = "splash_glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.44f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ForgeBackground),
        contentAlignment = Alignment.Center
    ) {
        // Subtle crimson radial illumination
        Box(
            modifier = Modifier
                .size(340.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            ForgeCrimson.copy(alpha = glowAlpha),
                            ForgeDeepCrimson.copy(alpha = glowAlpha * 0.45f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            ForgeBrandMark(size = 82.dp)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "FORGE FITNESS",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 3.sp,
                    color = ForgePrimaryText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "CLIENT · TRAINER · OWNER",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 2.sp,
                    color = ForgeSecondaryText
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.5.dp,
                color = ForgeActiveCrimson
            )
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.bodySmall,
                color = ForgeSecondaryText,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun UniversalWelcomeScreen(
    initialSelection: PortalIntent = PortalIntent.CLIENT,
    onContinueToPortal: (PortalIntent) -> Unit
) {
    var selectedPortal by remember { mutableStateOf(initialSelection) }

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
                .widthIn(max = 620.dp)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Brand Header
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ForgeBrandMark(size = 42.dp)
                        Column {
                            Text(
                                text = "FORGE FITNESS",
                                style = MaterialTheme.typography.labelLarge,
                                letterSpacing = 2.sp,
                                color = ForgePrimaryText
                            )
                            Text(
                                text = "Unified Athletic & Gym Ecosystem",
                                style = MaterialTheme.typography.labelSmall,
                                color = ForgeSecondaryText
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "Built for every ambition.",
                        style = MaterialTheme.typography.displayMedium,
                        color = ForgePrimaryText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Train smarter. Coach better. Build a stronger business.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = ForgeSecondaryText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Choose how you want to start. One FORGE identity connects all your authorized workspaces.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ForgeSecondaryText.copy(alpha = 0.85f)
                    )
                }

                // Three Distinct Portal Selection Cards
                items(PortalIntent.entries) { portal ->
                    PortalSelectionCard(
                        portal = portal,
                        selected = selectedPortal == portal,
                        onSelect = { selectedPortal = portal }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }

            // Anchored CTA Bar
            Surface(
                color = ForgeBackground.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, ForgeBorder.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ForgeCrimsonButton(
                        text = "Continue to ${selectedPortal.portalName}",
                        onClick = { onContinueToPortal(selectedPortal) },
                        modifier = Modifier.testTag("welcome_continue_button")
                    )
                    Text(
                        text = "Role selection sets your onboarding path only. Privileged workspaces require server verification.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ForgeSecondaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun PortalSelectionCard(
    portal: PortalIntent,
    selected: Boolean,
    onSelect: () -> Unit
) {
    val imageRes = portalImageRes(portal)
    val icon: ImageVector = portalIcon(portal)

    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(24.dp),
        color = ForgeSurface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) ForgeActiveCrimson else ForgeBorder.copy(alpha = 0.7f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .testTag("portal_card_${portal.name.lowercase()}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = "${portal.portalName} portal",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Controlled directional charcoal + crimson gradient
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                if (selected) ForgeDeepCrimson.copy(alpha = 0.92f) else ForgeBackground.copy(alpha = 0.92f),
                                ForgeBackground.copy(alpha = 0.78f),
                                Color.Black.copy(alpha = 0.32f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) ForgeActiveCrimson else Color.White.copy(alpha = 0.14f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = ForgePrimaryText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = portal.shortTitle,
                            style = MaterialTheme.typography.labelLarge,
                            letterSpacing = 1.4.sp,
                            color = if (selected) ForgePrimaryText else ForgeSecondaryText
                        )
                    }
                    if (selected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected",
                            tint = ForgeActiveCrimson,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = portal.tagline,
                        style = MaterialTheme.typography.titleLarge,
                        color = ForgePrimaryText
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        portal.capabilities.take(3).forEach { cap ->
                            ForgeTagChip(
                                text = cap,
                                containerColor = if (selected) {
                                    ForgeCrimson.copy(alpha = 0.55f)
                                } else {
                                    Color.Black.copy(alpha = 0.52f)
                                },
                                contentColor = ForgePrimaryText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PortalSignInScreen(
    portalIntent: PortalIntent,
    onBackToPortals: () -> Unit,
    onAuthCompleted: () -> Unit = {}
) {
    BackHandler { onBackToPortals() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isSigningIn by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var statusNotice by remember { mutableStateOf<String?>(null) }

    val triggerGoogleSignIn: (Boolean) -> Unit = { forceAccountChooser ->
        isSigningIn = true
        errorMessage = null
        statusNotice = null
        val launcher = if (forceAccountChooser) ::switchGoogleAccount else ::onGoogleSignInClicked
        launcher(
            context,
            credentialManager,
            {
                isSigningIn = false
                onAuthCompleted()
            },
            { err ->
                isSigningIn = false
                errorMessage = err
            },
            scope,
            {
                isSigningIn = false
                statusNotice = "Sign-in was cancelled. Tap Continue with Google whenever you're ready."
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ForgeBackground)
    ) {
        // Top cinematic portal hero image
        Image(
            painter = painterResource(id = portalImageRes(portalIntent)),
            contentDescription = portalIntent.portalName,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(410.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Black.copy(alpha = 0.45f),
                            0.30f to ForgeDeepCrimson.copy(alpha = 0.40f),
                            0.52f to ForgeBackground.copy(alpha = 0.96f),
                            1.0f to ForgeBackground
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Back to portal selection + portal badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBackToPortals,
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.52f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("signin_back_to_portals")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Return to portal selection",
                            tint = ForgePrimaryText,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Portals",
                            style = MaterialTheme.typography.labelLarge,
                            color = ForgePrimaryText
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = ForgeCrimson.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, ForgeActiveCrimson.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = portalIcon(portalIntent),
                            contentDescription = null,
                            tint = ForgePrimaryText,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = portalIntent.portalName,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = ForgePrimaryText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(175.dp))

            // Main Portal Identity & Auth Stack
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ForgeBrandMark(size = 38.dp)
                    Text(
                        text = portalIntent.tagline,
                        style = MaterialTheme.typography.labelLarge,
                        color = ForgeActiveCrimson
                    )
                }

                Text(
                    text = portalIntent.signInHeadline,
                    style = MaterialTheme.typography.displayMedium,
                    color = ForgePrimaryText
                )

                Text(
                    text = portalIntent.signInSupporting,
                    style = MaterialTheme.typography.bodyLarge,
                    color = ForgeSecondaryText
                )

                // Capabilities row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    portalIntent.capabilities.take(3).forEach { cap ->
                        ForgeTagChip(
                            text = cap,
                            containerColor = ForgeSurface,
                            contentColor = ForgePrimaryText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Error or Cancellation Notice
                AnimatedVisibility(visible = errorMessage != null, enter = fadeIn()) {
                    errorMessage?.let { msg ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForgePrimaryText
                                )
                                OutlinedButton(
                                    onClick = { triggerGoogleSignIn(false) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("google_sign_in_retry")
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Retry Google Sign-In")
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = statusNotice != null && errorMessage == null, enter = fadeIn()) {
                    statusNotice?.let { notice ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ForgeSurface,
                            border = BorderStroke(1.dp, ForgeBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = notice,
                                style = MaterialTheme.typography.bodySmall,
                                color = ForgeSecondaryText,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                // Official Google Sign-In CTA
                OfficialGoogleSignInButton(
                    label = "Continue with Google",
                    loading = isSigningIn,
                    onClick = { triggerGoogleSignIn(false) },
                    modifier = Modifier.testTag("google_sign_in_button")
                )

                TextButton(
                    onClick = { triggerGoogleSignIn(true) },
                    enabled = !isSigningIn,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("google_choose_account_button")
                ) {
                    Text(
                        text = "Choose a different Google account",
                        style = MaterialTheme.typography.labelLarge,
                        color = ForgeSecondaryText
                    )
                }

                // Honest trust & auth provider note
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ForgeSurface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, ForgeBorder.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (portalIntent == PortalIntent.CLIENT) Icons.Default.VerifiedUser else Icons.Default.Lock,
                            contentDescription = null,
                            tint = ForgeActiveCrimson,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = when (portalIntent) {
                                PortalIntent.CLIENT -> "Google Sign-In syncs your personal workouts, nutrition, and coaching securely. Additional auth methods appear only when enabled on the backend."
                                PortalIntent.TRAINER -> "Signing in creates your FORGE identity. Trainer verification or an authorized gym invitation is required before coaching tools activate."
                                PortalIntent.OWNER -> "Signing in authenticates your FORGE identity. Register a new gym organization or redeem a verified invitation token next."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ForgeSecondaryText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

private fun portalImageRes(portal: PortalIntent): Int = when (portal) {
    PortalIntent.CLIENT -> R.drawable.img_portal_client_1796549625290
    PortalIntent.TRAINER -> R.drawable.img_portal_trainer_1796549676321
    PortalIntent.OWNER -> R.drawable.img_portal_owner_1796549626316
}

private fun portalIcon(portal: PortalIntent): ImageVector = when (portal) {
    PortalIntent.CLIENT -> Icons.Default.FitnessCenter
    PortalIntent.TRAINER -> Icons.Default.Sports
    PortalIntent.OWNER -> Icons.Default.Business
}
