package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.ExperienceLevel
import com.example.data.model.FitnessGoal
import com.example.data.model.UnitSystem
import com.example.data.model.UserProfile
import com.example.domain.FitnessCalculators
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeCrimsonButton
import com.example.ui.components.ForgeHeightWheelPicker
import com.example.ui.components.ForgeWeightRulerPicker
import com.example.ui.theme.ForgeActiveCrimson
import com.example.ui.theme.ForgeAmbienceGradient
import com.example.ui.theme.ForgeBackground
import com.example.ui.theme.ForgeBorder
import com.example.ui.theme.ForgeElevated
import com.example.ui.theme.ForgePrimaryText
import com.example.ui.theme.ForgeSecondaryText
import com.example.ui.theme.ForgeSelectedGradient
import com.example.ui.theme.ForgeSurface

data class ClientOnboardingResult(
    val displayName: String,
    val gender: String,
    val ageRange: String,
    val goal: FitnessGoal,
    val experienceLevel: ExperienceLevel,
    val unitSystem: UnitSystem,
    val heightCm: Double,
    val currentWeightKg: Double,
    val targetWeightKg: Double,
    val equipment: List<String>,
    val trainingDaysPerWeek: Long,
    val sessionMinutes: Long,
    val dietaryPreference: String,
    val language: String,
    val dailyCalorieGoal: Long,
    val proteinGoalG: Long,
    val carbsGoalG: Long,
    val fatGoalG: Long,
    val optionalInviteToken: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClientOnboardingScreen(
    initialProfile: UserProfile,
    onSkip: () -> Unit,
    onComplete: (ClientOnboardingResult) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    val totalSteps = 5

    var displayName by remember { mutableStateOf(initialProfile.displayName.ifBlank { "Athlete" }) }
    var gender by remember { mutableStateOf(initialProfile.gender.ifBlank { "MALE" }) }
    var ageRange by remember { mutableStateOf(initialProfile.ageRange.ifBlank { "25-34" }) }
    var unitSystem by remember { mutableStateOf(UnitSystem.fromRaw(initialProfile.unitSystem)) }
    var heightCm by remember { mutableIntStateOf(initialProfile.heightCm.toInt().coerceIn(130, 220)) }
    var currentWeightKg by remember { mutableIntStateOf(initialProfile.currentWeightKg.toInt().coerceIn(35, 180)) }
    var targetWeightKg by remember { mutableIntStateOf(initialProfile.targetWeightKg.toInt().coerceIn(35, 180)) }
    var selectedGoal by remember { mutableStateOf(FitnessGoal.fromRaw(initialProfile.goal)) }
    var experienceLevel by remember { mutableStateOf(ExperienceLevel.fromRaw(initialProfile.experienceLevel)) }
    var selectedEquipment by remember {
        mutableStateOf(
            initialProfile.equipment.ifEmpty { listOf("Full Gym") }.toSet()
        )
    }
    var trainingDays by remember { mutableIntStateOf(initialProfile.trainingDaysPerWeek.toInt().coerceIn(2, 7)) }
    var sessionMinutes by remember { mutableIntStateOf(initialProfile.sessionMinutes.toInt().coerceIn(20, 90)) }
    var dietaryPreference by remember { mutableStateOf(initialProfile.dietaryPreference.ifBlank { "Balanced" }) }
    var language by remember { mutableStateOf(initialProfile.language.ifBlank { "English" }) }
    var inviteCode by remember { mutableStateOf("") }

    BackHandler(enabled = step > 0) { step -= 1 }

    val (targetCalories, targetMacros, targetNote) = remember(selectedGoal, currentWeightKg, heightCm) {
        FitnessCalculators.estimateOnboardingTargets(
            heightCm = heightCm.toDouble(),
            weightKg = currentWeightKg.toDouble(),
            goal = selectedGoal
        )
    }
    val (targetProteinG, targetCarbsG, targetFatG) = targetMacros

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
                .widthIn(max = 560.dp)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Top bar: Back, Progress Segments, Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (step > 0) {
                    Surface(
                        onClick = { step -= 1 },
                        shape = CircleShape,
                        color = ForgeSurface,
                        border = BorderStroke(1.dp, ForgeBorder),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Previous step",
                                tint = ForgePrimaryText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.width(44.dp))
                }

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(totalSteps) { idx ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(
                                    if (idx <= step) ForgeActiveCrimson else ForgeBorder.copy(alpha = 0.65f)
                                )
                        )
                    }
                }

                TextButton(
                    onClick = onSkip,
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text("Skip", color = ForgeSecondaryText, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (step) {
                    0 -> {
                        Text(
                            text = "What's your profile?",
                            style = MaterialTheme.typography.headlineLarge,
                            color = ForgePrimaryText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Optional biometric context helps personalize your calorie and macro estimates.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ForgeSecondaryText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it },
                            label = { Text("Your Display Name") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_name_input")
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GenderSelectTile(
                                label = "Male",
                                icon = Icons.Default.Male,
                                selected = gender == "MALE",
                                onClick = { gender = "MALE" },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("gender_tile_male")
                            )
                            GenderSelectTile(
                                label = "Female",
                                icon = Icons.Default.Female,
                                selected = gender == "FEMALE",
                                onClick = { gender = "FEMALE" },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("gender_tile_female")
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GenderSelectTile(
                                label = "Non-binary",
                                icon = Icons.Default.Person,
                                selected = gender == "NON_BINARY",
                                onClick = { gender = "NON_BINARY" },
                                compact = true,
                                modifier = Modifier.weight(1f)
                            )
                            GenderSelectTile(
                                label = "Prefer not to say",
                                icon = Icons.Default.Shield,
                                selected = gender == "PREFER_NOT_TO_SAY",
                                onClick = { gender = "PREFER_NOT_TO_SAY" },
                                compact = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "Age Range (Optional)",
                            style = MaterialTheme.typography.labelLarge,
                            color = ForgeSecondaryText,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf("18-24", "25-34", "35-44", "45-54", "55+").forEach { range ->
                                CrimsonChoiceChip(
                                    label = range,
                                    selected = ageRange == range,
                                    onClick = { ageRange = range }
                                )
                            }
                        }
                    }

                    1 -> {
                        Text(
                            text = "What's your height?",
                            style = MaterialTheme.typography.headlineLarge,
                            color = ForgePrimaryText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Used strictly to calculate baseline energy expenditure and body metrics.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ForgeSecondaryText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(22.dp))

                        ForgeHeightWheelPicker(
                            selectedCm = heightCm,
                            unitLabel = unitSystem.heightUnit,
                            onSelectCm = { heightCm = it }
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        UnitTogglePill(
                            unitSystem = unitSystem,
                            onSelect = { unitSystem = it }
                        )
                    }

                    2 -> {
                        Text(
                            text = "What's your current weight?",
                            style = MaterialTheme.typography.headlineLarge,
                            color = ForgePrimaryText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Scroll or tap the ruler to set your starting point. You can update anytime.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ForgeSecondaryText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))

                        ForgeWeightRulerPicker(
                            selectedKg = currentWeightKg,
                            unitLabel = unitSystem.weightUnit,
                            onSelectKg = { currentWeightKg = it }
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        UnitTogglePill(
                            unitSystem = unitSystem,
                            onSelect = { unitSystem = it }
                        )

                        Spacer(modifier = Modifier.height(20.dp))
                        ForgeCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Target Weight", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = FitnessCalculators.formatWeight(targetWeightKg.toDouble(), unitSystem),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = ForgeActiveCrimson
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        onClick = { targetWeightKg = (targetWeightKg - 1).coerceAtLeast(35) },
                                        shape = CircleShape,
                                        color = ForgeElevated,
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("-", style = MaterialTheme.typography.titleLarge, color = ForgePrimaryText)
                                        }
                                    }
                                    Surface(
                                        onClick = { targetWeightKg = (targetWeightKg + 1).coerceAtMost(180) },
                                        shape = CircleShape,
                                        color = ForgeElevated,
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("+", style = MaterialTheme.typography.titleLarge, color = ForgePrimaryText)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        Text(
                            text = "Your Fitness Goal",
                            style = MaterialTheme.typography.headlineLarge,
                            color = ForgePrimaryText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tailor your workouts, equipment, and fuel preferences.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ForgeSecondaryText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FitnessGoal.entries.forEach { g ->
                                CrimsonChoiceChip(
                                    label = g.label,
                                    selected = selectedGoal == g,
                                    onClick = { selectedGoal = g },
                                    testTagName = "onboarding_goal_${g.name.lowercase()}"
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        Text("Experience Level", style = MaterialTheme.typography.labelLarge, color = ForgeSecondaryText, modifier = Modifier.align(Alignment.Start))
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ExperienceLevel.entries.forEach { lvl ->
                                CrimsonChoiceChip(
                                    label = lvl.label,
                                    selected = experienceLevel == lvl,
                                    onClick = { experienceLevel = lvl },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Available Equipment", style = MaterialTheme.typography.labelLarge, color = ForgeSecondaryText, modifier = Modifier.align(Alignment.Start))
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf("Full Gym", "Dumbbells", "Barbell & Rack", "Resistance Bands", "Bodyweight").forEach { eq ->
                                val isPicked = eq in selectedEquipment
                                CrimsonChoiceChip(
                                    label = eq,
                                    selected = isPicked,
                                    onClick = {
                                        selectedEquipment = if (isPicked && selectedEquipment.size > 1) {
                                            selectedEquipment - eq
                                        } else {
                                            selectedEquipment + eq
                                        }
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Schedule & Diet", style = MaterialTheme.typography.labelLarge, color = ForgeSecondaryText, modifier = Modifier.align(Alignment.Start))
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf(3, 4, 5, 6).forEach { days ->
                                CrimsonChoiceChip(
                                    label = "$days days/wk",
                                    selected = trainingDays == days,
                                    onClick = { trainingDays = days }
                                )
                            }
                            listOf(30, 45, 60, 75).forEach { mins ->
                                CrimsonChoiceChip(
                                    label = "$mins min",
                                    selected = sessionMinutes == mins,
                                    onClick = { sessionMinutes = mins }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf("Balanced", "High Protein", "Vegetarian", "Eggetarian", "Vegan").forEach { diet ->
                                CrimsonChoiceChip(
                                    label = diet,
                                    selected = dietaryPreference == diet,
                                    onClick = { dietaryPreference = diet }
                                )
                            }
                        }
                    }

                    else -> {
                        Text(
                            text = "Your Personalized Plan",
                            style = MaterialTheme.typography.headlineLarge,
                            color = ForgePrimaryText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Ready to train, ${displayName.ifBlank { "Athlete" }}. Every target can be edited anytime in Settings.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ForgeSecondaryText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        // Highlight Crimson Plan Summary Card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(ForgeSelectedGradient)
                                .border(1.dp, ForgeActiveCrimson.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
                                .padding(20.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "${selectedGoal.label} · ${experienceLevel.label}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ForgePrimaryText.copy(alpha = 0.9f)
                                )
                                Text(
                                    text = "$targetCalories kcal / day",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = ForgePrimaryText
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    PlanMacroStat("Protein", "${targetProteinG}g")
                                    PlanMacroStat("Carbs", "${targetCarbsG}g")
                                    PlanMacroStat("Fat", "${targetFatG}g")
                                    PlanMacroStat("Split", "${trainingDays}d · ${sessionMinutes}m")
                                }
                                Text(
                                    text = targetNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ForgePrimaryText.copy(alpha = 0.78f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        ForgeCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Optional Gym or Coach Invitation", style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Have an invite code from your gym or trainer? Enter it here to connect immediately, or leave blank for solo training.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ForgeSecondaryText
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = inviteCode,
                                onValueChange = { inviteCode = it.uppercase() },
                                label = { Text("Invitation Code (Optional)") },
                                placeholder = { Text("FRG-XXXX-XXXX-XXXX") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        ForgeCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Preferred Language", style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("English", "Tamil", "Hindi").forEach { lang ->
                                    CrimsonChoiceChip(
                                        label = lang,
                                        selected = language == lang,
                                        onClick = { language = lang }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            ForgeCrimsonButton(
                text = if (step < totalSteps - 1) "Next" else "Start My FORGE Plan",
                onClick = {
                    if (step < totalSteps - 1) {
                        step += 1
                    } else {
                        onComplete(
                            ClientOnboardingResult(
                                displayName = displayName.trim().ifBlank { "Athlete" },
                                gender = gender,
                                ageRange = ageRange,
                                goal = selectedGoal,
                                experienceLevel = experienceLevel,
                                unitSystem = unitSystem,
                                heightCm = heightCm.toDouble(),
                                currentWeightKg = currentWeightKg.toDouble(),
                                targetWeightKg = targetWeightKg.toDouble(),
                                equipment = selectedEquipment.toList(),
                                trainingDaysPerWeek = trainingDays.toLong(),
                                sessionMinutes = sessionMinutes.toLong(),
                                dietaryPreference = dietaryPreference,
                                language = language,
                                dailyCalorieGoal = targetCalories,
                                proteinGoalG = targetProteinG,
                                carbsGoalG = targetCarbsG,
                                fatGoalG = targetFatG,
                                optionalInviteToken = inviteCode.trim()
                            )
                        )
                    }
                },
                modifier = Modifier.testTag("onboarding_next_button")
            )
        }
    }
}

@Composable
private fun GenderSelectTile(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .height(if (compact) 76.dp else 132.dp)
            .clip(shape)
            .background(
                brush = if (selected) ForgeSelectedGradient else androidx.compose.ui.graphics.SolidColor(ForgeSurface)
            )
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) ForgeActiveCrimson else ForgeBorder,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) ForgePrimaryText else ForgeSecondaryText,
                modifier = Modifier.size(if (compact) 22.dp else 34.dp)
            )
            Text(
                text = label,
                style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) ForgePrimaryText else ForgeSecondaryText,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun UnitTogglePill(
    unitSystem: UnitSystem,
    onSelect: (UnitSystem) -> Unit
) {
    Surface(
        shape = CircleShape,
        color = ForgeSurface,
        border = BorderStroke(1.dp, ForgeBorder)
    ) {
        Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            UnitSystem.entries.forEach { u ->
                val selected = unitSystem == u
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) ForgeActiveCrimson else Color.Transparent)
                        .clickable { onSelect(u) }
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (u == UnitSystem.METRIC) "cm / kg" else "ft / lb",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) ForgePrimaryText else ForgeSecondaryText
                    )
                }
            }
        }
    }
}

@Composable
private fun CrimsonChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTagName: String? = null
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) ForgeActiveCrimson.copy(alpha = 0.24f) else ForgeSurface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) ForgeActiveCrimson else ForgeBorder
        ),
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .let { if (testTagName != null) it.testTag(testTagName) else it }
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) ForgePrimaryText else ForgeSecondaryText
            )
        }
    }
}

@Composable
private fun PlanMacroStat(label: String, value: String) {
    Column {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForgePrimaryText)
        Text(label, style = MaterialTheme.typography.labelSmall, color = ForgePrimaryText.copy(alpha = 0.78f))
    }
}
