package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ForgeCatalogData
import com.example.data.model.CoachingConversation
import com.example.data.model.CoachingMessage
import com.example.data.model.MessageCardType
import com.example.ui.PortalUiState
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeCrimsonButton
import com.example.ui.components.ForgeStatusBadge
import com.example.ui.components.ForgeTagChip
import com.example.ui.theme.ForgeActiveCrimson
import com.example.ui.theme.ForgeBorder
import com.example.ui.theme.ForgeDeepCrimson
import com.example.ui.theme.ForgeElevated
import com.example.ui.theme.ForgePrimaryText
import com.example.ui.theme.ForgeSecondaryText
import com.example.ui.theme.ForgeSuccess
import com.example.ui.theme.ForgeSurface
import com.example.ui.theme.LocalForgeColors

@Composable
fun InboxScreen(
    portalState: PortalUiState,
    currentUserId: String,
    onSelectConversation: (String?) -> Unit,
    onCreateConversation: (title: String, type: String, initialMsg: String) -> Unit,
    onSendMessage: (
        conversationId: String,
        text: String,
        cardType: MessageCardType,
        cardTitle: String,
        cardSubtitle: String,
        cardPayloadId: String
    ) -> Unit,
    onStartWorkoutFromCard: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeConv = portalState.conversations.firstOrNull { it.id == portalState.activeConversationId }
    if (activeConv != null) {
        BackHandler { onSelectConversation(null) }
        ConversationDetailView(
            conversation = activeConv,
            messages = portalState.activeMessages,
            currentUserId = currentUserId,
            onBack = { onSelectConversation(null) },
            onSendMessage = { text, type, title, sub, payload ->
                onSendMessage(activeConv.id, text, type, title, sub, payload)
            },
            onStartWorkoutFromCard = onStartWorkoutFromCard,
            modifier = modifier
        )
    } else {
        ConversationListView(
            conversations = portalState.conversations,
            onSelectConversation = { onSelectConversation(it) },
            onCreateConversation = onCreateConversation,
            modifier = modifier
        )
    }
}

@Composable
private fun ConversationListView(
    conversations: List<CoachingConversation>,
    onSelectConversation: (String) -> Unit,
    onCreateConversation: (title: String, type: String, initialMsg: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var showNewThreadDialog by remember { mutableStateOf(false) }

    val filtered = remember(conversations, searchQuery) {
        if (searchQuery.isBlank()) conversations
        else conversations.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.lastMessagePreview.contains(searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("FORGE Connect", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "Private coaching threads & gym support",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    onClick = { showNewThreadDialog = true },
                    shape = CircleShape,
                    color = ForgeActiveCrimson,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("inbox_new_thread_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "New thread", tint = ForgePrimaryText, modifier = Modifier.size(18.dp))
                        Text("New", style = MaterialTheme.typography.labelLarge, color = ForgePrimaryText)
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search coaching threads...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("inbox_search_input")
            )
        }

        if (filtered.isEmpty()) {
            item {
                ForgeCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(ForgeDeepCrimson),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Forum, contentDescription = null, tint = ForgePrimaryText, modifier = Modifier.size(26.dp))
                        }
                        Text("No conversations yet", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Start a private coaching check-in log or gym support thread. Private coaching threads stay visible strictly to participants.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        ForgeCrimsonButton(
                            text = "Start Coaching Check-in Thread",
                            onClick = { showNewThreadDialog = true },
                            modifier = Modifier.testTag("inbox_empty_start_button")
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { conv ->
                ForgeCard(
                    onClick = { onSelectConversation(conv.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("inbox_thread_${conv.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = conv.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                ForgeStatusBadge(
                                    label = if (conv.conversationType == "GYM_SUPPORT") "Gym Support" else "Coaching",
                                    accentColor = if (conv.conversationType == "GYM_SUPPORT") LocalForgeColors.current.warning else ForgeActiveCrimson
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = conv.lastMessagePreview.ifBlank { "Tap to open thread" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNewThreadDialog) {
        var title by remember { mutableStateOf("Weekly Coaching Check-In") }
        var type by remember { mutableStateOf("COACHING") }
        var firstMessage by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewThreadDialog = false },
            title = { Text("Start FORGE Connect Thread") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Thread Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ForgeTagChip(
                            text = "Private Coaching",
                            containerColor = if (type == "COACHING") ForgeActiveCrimson else ForgeElevated,
                            contentColor = ForgePrimaryText,
                            modifier = Modifier.clickable { type = "COACHING" }
                        )
                        ForgeTagChip(
                            text = "Gym Support",
                            containerColor = if (type == "GYM_SUPPORT") ForgeActiveCrimson else ForgeElevated,
                            contentColor = ForgePrimaryText,
                            modifier = Modifier.clickable { type = "GYM_SUPPORT" }
                        )
                    }
                    OutlinedTextField(
                        value = firstMessage,
                        onValueChange = { firstMessage = it },
                        label = { Text("Opening Note (Optional)") },
                        placeholder = { Text("Share today's readiness, form note, or question") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showNewThreadDialog = false
                        onCreateConversation(title.ifBlank { "Coaching Thread" }, type, firstMessage)
                    }
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewThreadDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ConversationDetailView(
    conversation: CoachingConversation,
    messages: List<CoachingMessage>,
    currentUserId: String,
    onBack: () -> Unit,
    onSendMessage: (String, MessageCardType, String, String, String) -> Unit,
    onStartWorkoutFromCard: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize()) {
        // Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, LocalForgeColors.current.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Inbox")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = conversation.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Participant-only private thread",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Messages
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    ForgeCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Send a message or attach a structured Workout, Check-In, or Macro Card below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    val isMine = msg.senderUserId == currentUserId
                    MessageBubble(
                        message = msg,
                        isMine = isMine,
                        onStartWorkoutFromCard = onStartWorkoutFromCard
                    )
                }
            }
        }

        // Interactive Fitness Card Quick-Share Bar
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                val featured = ForgeCatalogData.starterPlans.first()
                Surface(
                    onClick = {
                        onSendMessage(
                            "Assigned workout ready to start.",
                            MessageCardType.WORKOUT_CARD,
                            featured.name,
                            "${featured.category} · ${featured.estimatedMinutes} min · ${featured.difficulty.label}",
                            featured.id
                        )
                    },
                    shape = CircleShape,
                    color = ForgeElevated,
                    border = BorderStroke(1.dp, ForgeBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = ForgeActiveCrimson, modifier = Modifier.size(16.dp))
                        Text("Send Workout Card", style = MaterialTheme.typography.labelSmall, color = ForgePrimaryText)
                    }
                }
            }
            item {
                Surface(
                    onClick = {
                        onSendMessage(
                            "Daily readiness check-in completed.",
                            MessageCardType.CHECKIN_CARD,
                            "Readiness Check-In",
                            "Energy, soreness, sleep & adherence logged",
                            "checkin"
                        )
                    },
                    shape = CircleShape,
                    color = ForgeElevated,
                    border = BorderStroke(1.dp, ForgeBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ForgeSuccess, modifier = Modifier.size(16.dp))
                        Text("Check-In Card", style = MaterialTheme.typography.labelSmall, color = ForgePrimaryText)
                    }
                }
            }
            item {
                Surface(
                    onClick = {
                        onSendMessage(
                            "Macro focus for today's training session.",
                            MessageCardType.DIET_CARD,
                            "Fuel Target Card",
                            "Prioritize protein across 4 meals + 2.8L hydration",
                            "diet"
                        )
                    },
                    shape = CircleShape,
                    color = ForgeElevated,
                    border = BorderStroke(1.dp, ForgeBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Restaurant, contentDescription = null, tint = LocalForgeColors.current.warning, modifier = Modifier.size(16.dp))
                        Text("Diet Card", style = MaterialTheme.typography.labelSmall, color = ForgePrimaryText)
                    }
                }
            }
        }

        // Composer
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, LocalForgeColors.current.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Write a message...") },
                    maxLines = 3,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("inbox_composer_input")
                )
                Surface(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSendMessage(draft, MessageCardType.TEXT, "", "", "")
                            draft = ""
                        }
                    },
                    shape = CircleShape,
                    color = ForgeActiveCrimson,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("inbox_send_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message", tint = ForgePrimaryText, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(
    message: CoachingMessage,
    isMine: Boolean,
    onStartWorkoutFromCard: (String) -> Unit
) {
    val cardType = MessageCardType.fromRaw(message.cardType)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isMine) 18.dp else 4.dp,
                bottomEnd = if (isMine) 4.dp else 18.dp
            ),
            color = if (isMine) ForgeDeepCrimson else ForgeElevated,
            border = BorderStroke(
                1.dp,
                if (isMine) ForgeActiveCrimson.copy(alpha = 0.65f) else ForgeBorder
            ),
            modifier = Modifier.fillMaxWidth(0.84f)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = message.senderName,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isMine) ForgePrimaryText.copy(alpha = 0.78f) else ForgeSecondaryText
                )

                if (cardType != MessageCardType.TEXT) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ForgeSurface,
                        border = BorderStroke(1.dp, ForgeActiveCrimson.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = message.cardTitle.ifBlank { cardType.name },
                                style = MaterialTheme.typography.titleSmall,
                                color = ForgePrimaryText
                            )
                            if (message.cardSubtitle.isNotBlank()) {
                                Text(
                                    text = message.cardSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForgeSecondaryText
                                )
                            }
                            if (cardType == MessageCardType.WORKOUT_CARD && message.cardPayloadId.isNotBlank()) {
                                Button(
                                    onClick = { onStartWorkoutFromCard(message.cardPayloadId) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ForgeActiveCrimson,
                                        contentColor = ForgePrimaryText
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Start Workout")
                                }
                            }
                        }
                    }
                }

                if (message.text.isNotBlank()) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ForgePrimaryText
                    )
                }
            }
        }
    }
}
