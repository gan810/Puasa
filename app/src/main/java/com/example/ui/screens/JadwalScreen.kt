package com.example.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DefaultData
import com.example.ui.MainUiState
import com.example.ui.components.IslamicMonthlyCalendarCard
import com.example.ui.components.SoftCard
import com.example.ui.components.UpcomingIslamicEventsCard
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber200
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber700
import com.example.ui.theme.Amber800
import com.example.ui.theme.Amber900
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose200
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose600
import com.example.ui.theme.Rose700
import com.example.ui.theme.Sage100
import com.example.ui.theme.Sage200
import com.example.ui.theme.Sage300
import com.example.ui.theme.Sage50
import com.example.ui.theme.Sage500
import com.example.ui.theme.Sage600
import com.example.ui.theme.Sage700
import com.example.ui.theme.Sage900

@Composable
fun JadwalScreen(
    uiState: MainUiState,
    onToggleWeeklyCheck: (String) -> Unit,
    onSaveCalorieTarget: (Int) -> Unit,
    onSaveScheduleTimes: (sahur: String, buka: String) -> Unit,
    onClearTodayLogs: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var activeSubTab by remember { mutableIntStateOf(0) } // 0 = Kalender Islam, 1 = Pengaturan
    var targetInput by remember { mutableStateOf(uiState.preferences.targetCalories.toString()) }
    var sahurTime by remember { mutableStateOf(uiState.preferences.sahurTime) }
    var bukaTime by remember { mutableStateOf(uiState.preferences.bukaTime) }
    var showConfirmClear by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.preferences.targetCalories) {
        targetInput = uiState.preferences.targetCalories.toString()
    }
    LaunchedEffect(uiState.preferences.sahurTime) {
        sahurTime = uiState.preferences.sahurTime
    }
    LaunchedEffect(uiState.preferences.bukaTime) {
        bukaTime = uiState.preferences.bukaTime
    }

    val doneDays = DefaultData.WEEK_ORDER.count { uiState.weeklyChecks[it] == true }

    fun openTimePicker(initial: String, onPicked: (String) -> Unit) {
        val parts = initial.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 4
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        TimePickerDialog(
            context,
            { _, selectedHour, selectedMin ->
                onPicked("%02d:%02d".format(selectedHour, selectedMin))
            },
            h,
            m,
            true
        ).show()
    }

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
            // Segmented Switcher: Kalender Islam | Pengaturan
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Sage100,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SubTabPill(
                            label = "🌙 Kalender Islam",
                            selected = activeSubTab == 0,
                            onClick = { activeSubTab = 0 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("jadwal_subtab_calendar")
                        )
                        SubTabPill(
                            label = "⚙️ Target & Pengaturan",
                            selected = activeSubTab == 1,
                            onClick = { activeSubTab = 1 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("jadwal_subtab_settings")
                        )
                    }
                }
            }

            if (activeSubTab == 0) {
                // Interactive Monthly Islamic / Hijri Calendar
                item {
                    IslamicMonthlyCalendarCard(todayInfo = uiState.todayIslamicInfo)
                }

                // Weekly Fasting Progress
                item {
                    SoftCard(contentPadding = 16.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.weekly_calendar_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Sage900
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = stringResource(R.string.weekly_calendar_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Sage500
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = CircleShape,
                                color = Emerald50
                            ) {
                                Text(
                                    text = "$doneDays/7 Selesai",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Emerald700,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DefaultData.WEEK_ORDER.take(4).forEach { day ->
                                    DayCheckTile(
                                        dayName = day,
                                        isFastingDay = day == "Senin" || day == "Kamis",
                                        isToday = day == uiState.todayDayName,
                                        checked = uiState.weeklyChecks[day] == true,
                                        onToggle = { onToggleWeeklyCheck(day) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DefaultData.WEEK_ORDER.drop(4).forEach { day ->
                                    DayCheckTile(
                                        dayName = day,
                                        isFastingDay = day == "Senin" || day == "Kamis",
                                        isToday = day == uiState.todayDayName,
                                        checked = uiState.weeklyChecks[day] == true,
                                        onToggle = { onToggleWeeklyCheck(day) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Upcoming Ramadan & Islamic Celebrations Agenda
                item {
                    UpcomingIslamicEventsCard(events = uiState.upcomingIslamicEvents)
                }
            } else {
                // Calorie Target Settings Card
                item {
                    SoftCard(contentPadding = 16.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Emerald100),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BarChart,
                                    contentDescription = null,
                                    tint = Emerald700,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.calorie_target_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Sage900
                                )
                                Text(
                                    text = stringResource(R.string.calorie_target_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Sage500
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = targetInput,
                                onValueChange = { targetInput = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Target (kkal/hari)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("calorie_target_input")
                            )
                            Button(
                                onClick = {
                                    val parsed = targetInput.toIntOrNull() ?: 0
                                    onSaveCalorieTarget(parsed)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
                                modifier = Modifier.testTag("save_calorie_target_button")
                            ) {
                                Text(stringResource(R.string.btn_save), style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        val presets = listOf(
                            "Defisit 1200" to 1200,
                            "Defisit 1500" to 1500,
                            "Standar 1800" to 1800,
                            "Maint 2000" to 2000
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            presets.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { (label, value) ->
                                        val selected = uiState.preferences.targetCalories == value
                                        Surface(
                                            onClick = {
                                                targetInput = value.toString()
                                                onSaveCalorieTarget(value)
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (selected) Emerald50 else Sage100,
                                            border = BorderStroke(
                                                1.dp,
                                                if (selected) Emerald500 else Color.Transparent
                                            ),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) Emerald700 else Sage700,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Sahur & Buka Schedule Card
                item {
                    SoftCard(contentPadding = 16.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Amber100),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = Amber700,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.schedule_times_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Sage900
                                )
                                Text(
                                    text = stringResource(R.string.schedule_times_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Sage500
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TimeSelectorBox(
                                label = "Waktu Sahur",
                                time = sahurTime,
                                onClick = { openTimePicker(sahurTime) { sahurTime = it } },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pick_sahur_time_button")
                            )
                            TimeSelectorBox(
                                label = "Waktu Berbuka",
                                time = bukaTime,
                                onClick = { openTimePicker(bukaTime) { bukaTime = it } },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pick_buka_time_button")
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        Button(
                            onClick = { onSaveScheduleTimes(sahurTime, bukaTime) },
                            colors = ButtonDefaults.buttonColors(containerColor = Amber500),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("save_schedule_times_button")
                        ) {
                            Text("Simpan Jadwal Waktu", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                // Local Data Management Card
                item {
                    SoftCard(
                        borderColor = Rose200,
                        contentPadding = 16.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.local_data_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Sage900
                                )
                                Text(
                                    text = stringResource(R.string.local_data_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Sage500
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            OutlinedButton(
                                onClick = { showConfirmClear = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Rose200),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = Rose50),
                                modifier = Modifier.testTag("clear_today_log_button")
                            ) {
                                Text(
                                    text = "Hapus Hari Ini",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Rose700
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showConfirmClear) {
        AlertDialog(
            onDismissRequest = { showConfirmClear = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Rose100),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = Rose600
                    )
                }
            },
            title = {
                Text(
                    text = stringResource(R.string.confirm_clear_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = Sage900,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.confirm_clear_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = Sage600,
                    textAlign = TextAlign.Center
                )
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showConfirmClear = false },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.btn_cancel), color = Sage700)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmClear = false
                        onClearTodayLogs()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Rose600),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("confirm_clear_today_button")
                ) {
                    Text(stringResource(R.string.btn_confirm_delete))
                }
            }
        )
    }
}

@Composable
private fun SubTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) Color.White else Color.Transparent,
        shadowElevation = if (selected) 1.dp else 0.dp,
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Emerald700 else Sage600,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            maxLines = 1
        )
    }
}

@Composable
private fun DayCheckTile(
    dayName: String,
    isFastingDay: Boolean,
    isToday: Boolean,
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        checked -> Emerald600
        isFastingDay -> Amber50
        else -> Color.White
    }
    val borderColor = when {
        checked -> Emerald600
        isToday -> Emerald500
        isFastingDay -> Amber200
        else -> Sage200
    }
    val borderWidth = if (isToday && !checked) 2.dp else 1.dp

    Surface(
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onToggle)
            .testTag("weekly_day_$dayName"),
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(borderWidth, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dayName.take(3),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        checked -> Color.White
                        isFastingDay -> Amber800
                        else -> Sage700
                    }
                )
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.dp, if (checked) Color.White else Sage300),
                    modifier = Modifier.size(18.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (checked) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selesai",
                                tint = Emerald600,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }

            Column {
                Surface(
                    shape = CircleShape,
                    color = when {
                        checked -> Color.White.copy(alpha = 0.22f)
                        isFastingDay -> Amber200.copy(alpha = 0.7f)
                        else -> Sage100
                    }
                ) {
                    Text(
                        text = if (isFastingDay) "🌙 Puasa" else "Biasa",
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            checked -> Color.White
                            isFastingDay -> Amber900
                            else -> Sage600
                        },
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        maxLines = 1
                    )
                }
                if (isToday) {
                    Text(
                        text = "• Hari ini",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (checked) Emerald100 else Emerald600,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeSelectorBox(
    label: String,
    time: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = Sage50,
        border = BorderStroke(1.dp, Sage200)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Sage600)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "$time WIB",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = Sage900
            )
        }
    }
}
