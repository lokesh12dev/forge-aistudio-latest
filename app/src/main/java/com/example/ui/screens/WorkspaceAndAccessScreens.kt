package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Sports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AuthorizedWorkspaceOption
import com.example.data.model.WorkspaceRole
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeCrimsonButton
import com.example.ui.components.ForgeStatusBadge
import com.example.ui.theme.ForgeActiveCrimson
import com.example.ui.theme.ForgeAmbienceGradient
import com.example.ui.theme.ForgePrimaryText
import com.example.ui.theme.ForgeSecondaryText
import com.example.ui.theme.ForgeSuccess
import com.example.ui.theme.ForgeWarning

@Composable
fun WorkspaceSelectorScreen(
    workspaces: List<AuthorizedWorkspaceOption>,
    onSelectWorkspace: (AuthorizedWorkspaceOption) -> Unit,
    onApplyAsTrainer: () -> Unit,
    onRegisterGym: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ForgeAmbienceGradient)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                ForgeStatusBadge(label = "AUTHORIZED WORKSPACES", accentColor = ForgeActiveCrimson)
                Spacer(modifier = Modifier.height(10.dp))
                Text("Choose your workspace", style = MaterialTheme.typography.headlineLarge, color = ForgePrimaryText)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Only server-verified workspaces attached to your FORGE account appear below.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ForgeSecondaryText
                )
            }

            items(workspaces, key = { it.id }) { option ->
                val icon = when (option.role) {
                    WorkspaceRole.CLIENT -> Icons.Default.FitnessCenter
                    WorkspaceRole.TRAINER -> Icons.Default.Sports
                    else -> Icons.Default.Business
                }
                ForgeCard(
                    onClick = { onSelectWorkspace(option) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("workspace_option_${option.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(icon, contentDescription = null, tint = ForgeActiveCrimson, modifier = Modifier.size(28.dp))
                            Column {
                                Text(option.title, style = MaterialTheme.typography.titleMedium, color = ForgePrimaryText)
                                Text(option.subtitle, style = MaterialTheme.typography.bodySmall, color = ForgeSecondaryText)
                            }
                        }
                        ForgeStatusBadge(label = "Active", accentColor = ForgeSuccess)
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onApplyAsTrainer,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                    ) { Text("Coach / Trainer") }
                    OutlinedButton(
                        onClick = onRegisterGym,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                    ) { Text("Gym Owner") }
                }
            }
        }
    }
}

@Composable
fun AccessRestrictedScreen(
    title: String,
    reason: String,
    onReturnToPersonal: () -> Unit,
    onSignOut: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ForgeAmbienceGradient)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(Icons.Default.Lock, contentDescription = null, tint = ForgeWarning, modifier = Modifier.size(36.dp))
            ForgeStatusBadge(label = "Access Updated", accentColor = ForgeWarning)
            Text(title, style = MaterialTheme.typography.headlineMedium, color = ForgePrimaryText)
            Text(reason, style = MaterialTheme.typography.bodyLarge, color = ForgeSecondaryText)
            ForgeCrimsonButton(
                text = "Return to Personal Fitness",
                onClick = onReturnToPersonal,
                modifier = Modifier.testTag("restricted_return_client")
            )
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 50.dp)
            ) {
                Text("Sign Out")
            }
        }
    }
}
