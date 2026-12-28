package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ExerciseItem
import com.example.data.model.MealLogEntry
import com.example.data.model.MealSlot
import com.example.ui.AppTab
import com.example.ui.MainUiState
import com.example.ui.components.SoftCard
import com.example.ui.components.UpcomingEventRow
import com.example.ui.components.fastingBannerBrush
import com.example.ui.components.normalBannerBrush
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber200
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.Amber700
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Orange500
import com.example.ui.theme.Rose500
import com.example.ui.theme.Rose600
import com.example.ui.theme.Sage100
import com.example.ui.theme.Sage200
import com.example.ui.theme.Sage400
import com.example.ui.theme.Sage50
import com.example.ui.theme.Sage500
import com.example.ui.theme.Sage600
import com.example.ui.theme.Sage800
import com.example.ui.theme.Sage900
import com.example.ui.theme.Sky100
import com.example.ui.theme.Sky200
import com.example.ui.theme.Sky50
import com.example.ui.theme.Sky500
import com.example.ui.theme.Sky600
import com.example.ui.theme.Teal500
import kotlin.math.abs

@Composable
fun BerandaScreen(
    uiState: MainUiState,
    onNavigateTab: (AppTab) -> Unit,
    onSelectFoodSlotAndNavigate: (String) -> Unit,
    onDeleteMealLog: (MealLogEntry) -> Unit,
    onSetWaterCount: (Int) -> Unit,
    onResetWater: () -> Unit,
    onToggleRecommendedExercise: (ExerciseItem) -> Unit,
    onDeleteCustomExercise: (ExerciseItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                StatusModeBanner(uiState = uiState)
            }

            item {
                CalorieSummaryCard(
                    uiState = uiState,
                    onEditTarget = { onNavigateTab(AppTab.JADWAL) }
                )
            }

            item {
                HydrationTrackerCard(
                    waterCount = uiState.waterCount,
                    isFastingMode = uiState.isFastingMode,
                    onSetWater = onSetWaterCount,
                    onResetWater = onResetWater
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.today_meal_log),
                        style = MaterialTheme.typography.titleLarge,
                        color = Sage900,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onNavigateTab(AppTab.SCAN) },
                            colors = ButtonDefaults.buttonColors(containerColor = Amber500),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier.testTag("dashboard_scan_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = stringResource(R.string.btn_scan_photo),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        Button(
                            onClick = { onNavigateTab(AppTab.MAKANAN) },
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier.testTag("dashboard_add_food_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Makan",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }

            uiState.activeSlots.forEach { slot ->
                val slotLogs = uiState.todayLogs.filter { it.slotKey == slot.key }
                item(key = "slot_${slot.key}") {
                    MealSlotCard(
                        slot = slot,
                        logs = slotLogs,
                        onAddToSlot = { onSelectFoodSlotAndNavigate(slot.key) },
                        onDeleteLog = onDeleteMealLog
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.today_exercise_summary),
                        style = MaterialTheme.typography.titleLarge,
                        color = Sage900,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { onNavigateTab(AppTab.OLAHRAGA) },
                        modifier = Modifier.testTag("manage_exercise_button")
                    ) {
                        Text(
                            text = stringResource(R.string.manage_exercise),
                            style = MaterialTheme.typography.labelMedium,
                            color = Emerald700
                        )
                    }
                }
            }

            item {
                val completedList = uiState.recommendedExercises.filter { it.isCompleted } +
                    uiState.customExercises.filter { it.isCompleted }
                DashboardExerciseSummaryCard(
                    completedExercises = completedList,
                    onOpenExercises = { onNavigateTab(AppTab.OLAHRAGA) },
                    onRemoveExercise = { item ->
                        if (item.isCustom) onDeleteCustomExercise(item) else onToggleRecommendedExercise(item)
                    }
                )
            }

            item {
                UpcomingIslamicPreviewCard(
                    uiState = uiState,
                    onOpenCalendar = { onNavigateTab(AppTab.JADWAL) }
                )
            }

            item {
                InspirationBannerCard(onExploreFoods = { onNavigateTab(AppTab.MAKANAN) })
            }

            item {
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun StatusModeBanner(uiState: MainUiState) {
    val brush = if (uiState.isFastingMode) fastingBannerBrush() else normalBannerBrush()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(brush)
            .padding(18.dp)
    ) {
        // Decorative translucent circles matching prototype
        Box(
            modifier = Modifier
                .size(130.dp)
                .align(Alignment.TopEnd)
                .offset(x = 36.dp, y = (-36).dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.12f))
        )
        Box(
            modifier = Modifier
                .size(92.dp)
                .align(Alignment.BottomEnd)
                .offset(x = (-16).dp, y = 40.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f))
        )

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = "Hari ${uiState.todayDayName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = uiState.todayIslamicInfo.hijriDate.formatLong(),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (uiState.isSimulatedMode) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.22f)
                        ) {
                            Text(
                                text = stringResource(R.string.mode_simulation),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = when {
                        uiState.todayIslamicInfo.hijriDate.month == 9 && !uiState.isSimulatedMode -> "Mode Puasa Ramadhan"
                        uiState.isFastingMode -> "Mode Puasa Senin-Kamis"
                        else -> "Mode Hari Biasa"
                    },
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (uiState.isFastingMode) {
                        "Atur asupan sahur, takjil berbuka, dan makan malam dengan seimbang."
                    } else {
                        "Jaga defisit kalori dengan sarapan, makan siang, makan malam, dan camilan sehat."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }

            // Countdown box
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.Black.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.countdown.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (uiState.isFastingMode) {
                                    "Sahur ${uiState.preferences.sahurTime} • Buka ${uiState.preferences.bukaTime} WIB"
                                } else {
                                    "Puasa: Senin & Kamis (${uiState.preferences.sahurTime}–${uiState.preferences.bukaTime})"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = uiState.countdown.timerText,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun CalorieSummaryCard(
    uiState: MainUiState,
    onEditTarget: () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (uiState.progressPercent / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "calorie_progress"
    )
    val isOver = uiState.netCalories > uiState.preferences.targetCalories
    val barBrush = when {
        isOver -> Brush.horizontalGradient(listOf(Rose500, Orange500))
        uiState.progressPercent >= 80 -> Brush.horizontalGradient(listOf(Amber500, Emerald500))
        else -> Brush.horizontalGradient(listOf(Emerald500, Teal500))
    }
    val statusMsg = when {
        isOver -> "Kalori bersih melebihi target harian. Tetap semangat!"
        uiState.progressPercent >= 80 -> "Mendekati target kalori bersih harian."
        uiState.totalCaloriesIn == 0 -> "Belum ada catatan makan hari ini."
        else -> "Progres kalori harian berjalan baik!"
    }

    SoftCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Emerald500)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.summary_calories_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = Sage900
                )
            }
            TextButton(
                onClick = onEditTarget,
                modifier = Modifier.testTag("edit_target_button")
            ) {
                Text(
                    text = stringResource(R.string.edit_target),
                    style = MaterialTheme.typography.labelMedium,
                    color = Emerald700
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = uiState.totalCaloriesIn.toString(),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = Sage900
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "/ ${uiState.preferences.targetCalories} kkal",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Sage600,
                    modifier = Modifier.padding(bottom = 7.dp)
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(R.string.remaining_calories),
                    style = MaterialTheme.typography.bodySmall,
                    color = Sage500
                )
                Text(
                    text = if (uiState.remainingCalories >= 0) {
                        "${uiState.remainingCalories} kkal"
                    } else {
                        "Lebih ${abs(uiState.remainingCalories)} kkal"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                    color = if (uiState.remainingCalories >= 0) Emerald600 else Rose600
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .clip(CircleShape)
                .background(Sage100)
                .padding(2.dp)
        ) {
            if (animatedProgress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress.coerceAtLeast(0.03f))
                        .height(12.dp)
                        .clip(CircleShape)
                        .background(barBrush)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricMiniBox(
                label = stringResource(R.string.cal_in),
                value = "${uiState.totalCaloriesIn} kkal",
                containerColor = Sage50,
                borderColor = Sage100,
                labelColor = Sage500,
                valueColor = Sage900,
                modifier = Modifier.weight(1f)
            )
            MetricMiniBox(
                label = stringResource(R.string.cal_burned),
                value = "${uiState.totalCaloriesBurned} kkal",
                containerColor = Amber50,
                borderColor = Amber100,
                labelColor = Amber700,
                valueColor = Amber600,
                modifier = Modifier.weight(1f)
            )
            MetricMiniBox(
                label = stringResource(R.string.cal_net),
                value = "${uiState.netCalories} kkal",
                containerColor = Emerald50,
                borderColor = Emerald500.copy(alpha = 0.25f),
                labelColor = Emerald700,
                valueColor = Emerald700,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = Sage100)
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = statusMsg,
                style = MaterialTheme.typography.bodySmall,
                color = Sage600,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${uiState.progressPercent}%",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Sage800
            )
        }
    }
}

@Composable
private fun MetricMiniBox(
    label: String,
    value: String,
    containerColor: Color,
    borderColor: Color,
    labelColor: Color,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = labelColor,
                maxLines = 1
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HydrationTrackerCard(
    waterCount: Int,
    isFastingMode: Boolean,
    onSetWater: (Int) -> Unit,
    onResetWater: () -> Unit
) {
    SoftCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.WaterDrop,
                    contentDescription = null,
                    tint = Sky500,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.hydration_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = Sage900
                )
            }
            Surface(
                shape = CircleShape,
                color = Sky50
            ) {
                Text(
                    text = "$waterCount/8 Gelas",
                    style = MaterialTheme.typography.labelMedium,
                    color = Sky600,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(
            text = if (isFastingMode) {
                "Pola puasa: 2 gelas buka, 4 gelas malam, 2 gelas sahur."
            } else {
                "Target 8 gelas air putih (2 liter) merata sepanjang hari."
            },
            style = MaterialTheme.typography.bodySmall,
            color = Sage500
        )

        Spacer(Modifier.height(12.dp))

        // Two rows of 4 glasses for crisp symmetry on mobile
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1..4, 5..8).forEach { range ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    range.forEach { glassIndex ->
                        val isFilled = glassIndex <= waterCount
                        val bg by animateColorAsState(
                            targetValue = if (isFilled) Sky500 else Sky50,
                            animationSpec = tween(200),
                            label = "water_bg"
                        )
                        val borderCol by animateColorAsState(
                            targetValue = if (isFilled) Sky600 else Sky200,
                            animationSpec = tween(200),
                            label = "water_border"
                        )
                        val tint by animateColorAsState(
                            targetValue = if (isFilled) Color.White else Sky500.copy(alpha = 0.45f),
                            animationSpec = tween(200),
                            label = "water_tint"
                        )
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onSetWater(if (glassIndex == waterCount) glassIndex - 1 else glassIndex)
                                }
                                .testTag("water_glass_$glassIndex"),
                            shape = RoundedCornerShape(12.dp),
                            color = bg,
                            border = BorderStroke(1.dp, borderCol)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.WaterDrop,
                                        contentDescription = "Gelas $glassIndex",
                                        tint = tint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(2.dp))
                                    Text(
                                        text = glassIndex.toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isFilled) Color.White else Sky600
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = Sage100)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${waterCount * 250} ml / 2000 ml",
                style = MaterialTheme.typography.bodySmall,
                color = Sage500
            )
            TextButton(
                onClick = onResetWater,
                modifier = Modifier.testTag("reset_water_button")
            ) {
                Text(
                    text = stringResource(R.string.reset_water),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (waterCount > 0) Rose600 else Sage400
                )
            }
        }
    }
}

@Composable
private fun MealSlotCard(
    slot: MealSlot,
    logs: List<MealLogEntry>,
    onAddToSlot: () -> Unit,
    onDeleteLog: (MealLogEntry) -> Unit
) {
    val slotCalories = logs.sumOf { it.calories }
    SoftCard(contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Sage50,
                    border = BorderStroke(1.dp, Sage100),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = slot.emoji, fontSize = 18.sp)
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = slot.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = Sage900
                    )
                    Text(
                        text = slot.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = Sage500,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.width(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$slotCalories kkal",
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = if (slotCalories > 0) Emerald700 else Sage400
                )
                IconButton(
                    onClick = onAddToSlot,
                    modifier = Modifier.testTag("add_to_slot_${slot.key}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Emerald50),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Tambah ke ${slot.label}",
                            tint = Emerald700,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        if (logs.isEmpty()) {
            Spacer(Modifier.height(6.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onAddToSlot),
                shape = RoundedCornerShape(10.dp),
                color = Sage50.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, Sage100)
            ) {
                Text(
                    text = "Belum ada catatan — ketuk untuk menambah menu ${slot.label.lowercase()}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Sage500,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp)
                )
            }
        } else {
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = Sage100)
            logs.forEachIndexed { idx, entry ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.name,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = Sage900,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${entry.portion} • ${entry.timeText}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Sage500
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${entry.calories} kkal",
                            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                            color = Sage800
                        )
                        IconButton(
                            onClick = { onDeleteLog(entry) },
                            modifier = Modifier.testTag("delete_meal_${entry.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Hapus ${entry.name}",
                                tint = Sage400,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                if (idx < logs.lastIndex) {
                    HorizontalDivider(color = Sage100.copy(alpha = 0.7f))
                }
            }
        }
    }
}

@Composable
private fun DashboardExerciseSummaryCard(
    completedExercises: List<ExerciseItem>,
    onOpenExercises: () -> Unit,
    onRemoveExercise: (ExerciseItem) -> Unit
) {
    SoftCard(contentPadding = 14.dp) {
        if (completedExercises.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Belum ada olahraga yang dicentang selesai hari ini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Sage500,
                    textAlign = TextAlign.Center
                )
                TextButton(onClick = onOpenExercises) {
                    Text(
                        text = "Lihat Jadwal Olahraga",
                        style = MaterialTheme.typography.labelMedium,
                        color = Emerald700
                    )
                }
            }
        } else {
            completedExercises.forEachIndexed { idx, ex ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${ex.emoji} ${ex.name}",
                            style = MaterialTheme.typography.titleSmall,
                            color = Sage900,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${ex.durationMinutes} menit • Selesai",
                            style = MaterialTheme.typography.bodySmall,
                            color = Sage500
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Amber50,
                            border = BorderStroke(1.dp, Amber200)
                        ) {
                            Text(
                                text = "-${ex.calories} kkal",
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                color = Amber700,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        IconButton(onClick = { onRemoveExercise(ex) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Hapus ${ex.name}",
                                tint = Sage400,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                if (idx < completedExercises.lastIndex) {
                    HorizontalDivider(color = Sage100)
                }
            }
        }
    }
}

@Composable
private fun UpcomingIslamicPreviewCard(
    uiState: MainUiState,
    onOpenCalendar: () -> Unit
) {
    val nextEvents = uiState.upcomingIslamicEvents.take(3)
    if (nextEvents.isEmpty()) return

    SoftCard(contentPadding = 16.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Kalender Islam Terdekat",
                    style = MaterialTheme.typography.titleMedium,
                    color = Sage900
                )
                Text(
                    text = uiState.todayIslamicInfo.hijriDate.formatLong(),
                    style = MaterialTheme.typography.bodySmall,
                    color = Emerald700
                )
            }
            TextButton(
                onClick = onOpenCalendar,
                modifier = Modifier.testTag("open_islamic_calendar_button")
            ) {
                Text(
                    text = "Lihat Kalender →",
                    style = MaterialTheme.typography.labelMedium,
                    color = Emerald700
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            nextEvents.forEach { ev ->
                UpcomingEventRow(event = ev)
            }
        }
    }
}

@Composable
private fun InspirationBannerCard(onExploreFoods: () -> Unit) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_sehat_banner_1798450262846)
    } else {
        null
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onExploreFoods),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Sage200.copy(alpha = 0.8f)),
        color = Color.White
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 7.5f)
        ) {
            AsyncImage(
                model = R.drawable.img_sehat_banner_1798450262846,
                contentDescription = "Inspirasi menu sehat Indonesia seimbang",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Sage900.copy(alpha = 0.86f),
                                Sage900.copy(alpha = 0.45f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(18.dp)
                    .fillMaxWidth(0.68f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Amber500.copy(alpha = 0.9f)
                ) {
                    Text(
                        text = "Menu Seimbang",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "42+ Makanan Indonesia Siap Dicatat",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Lengkap dengan protein, karbo, dan lemak.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.88f)
                )
            }
        }
    }
}
