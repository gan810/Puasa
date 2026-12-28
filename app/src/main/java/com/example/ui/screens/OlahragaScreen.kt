package com.example.ui.screens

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ExerciseItem
import com.example.ui.MainUiState
import com.example.ui.components.SoftCard
import com.example.ui.components.fastingBannerBrush
import com.example.ui.components.normalBannerBrush
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber700
import com.example.ui.theme.Amber800
import com.example.ui.theme.Emerald200
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Emerald800
import com.example.ui.theme.Sage100
import com.example.ui.theme.Sage300
import com.example.ui.theme.Sage400
import com.example.ui.theme.Sage500
import com.example.ui.theme.Sage600
import com.example.ui.theme.Sage700
import com.example.ui.theme.Sage900

@Composable
fun OlahragaScreen(
    uiState: MainUiState,
    onToggleRecommended: (ExerciseItem) -> Unit,
    onToggleCustom: (ExerciseItem) -> Unit,
    onDeleteCustom: (ExerciseItem) -> Unit,
    onAddCustomExercise: (name: String, duration: Int, calories: Int, time: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCustomDialog by remember { mutableStateOf(false) }

    val completedCount = uiState.recommendedExercises.count { it.isCompleted } +
        uiState.customExercises.count { it.isCompleted }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                ExerciseModeBanner(
                    isFastingMode = uiState.isFastingMode,
                    dayName = uiState.todayDayName,
                    totalBurned = uiState.totalCaloriesBurned,
                    completedCount = completedCount
                )
            }

            item {
                SoftCard(contentPadding = 14.dp) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Amber100),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = Amber700,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (uiState.isFastingMode) {
                                    "Tips Aman Berolahraga Saat Puasa"
                                } else {
                                    "Tips Hidrasi & Pemulihan"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = Sage900
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (uiState.isFastingMode) {
                                    "Waktu terbaik adalah 20–30 menit sebelum berbuka (ngabuburit) agar cairan tubuh segera tergantikan, atau setelah shalat Isya. Hindari latihan berat di siang terik."
                                } else {
                                    "Minum 1 gelas air putih 30 menit sebelum olahraga dan 1–2 gelas setelah selesai. Lakukan pemanasan ringan 3–5 menit sebelum mulai."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Sage600
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (uiState.isFastingMode) {
                                "Rekomendasi Hari Puasa"
                            } else {
                                "Rekomendasi Hari ${uiState.todayDayName}"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = Sage900
                        )
                        Text(
                            text = "Centang olahraga yang sudah selesai untuk menghitung kalori terbakar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Sage500
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { showCustomDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("open_custom_exercise_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Kustom", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            items(uiState.recommendedExercises, key = { it.id }) { ex ->
                ExerciseChecklistCard(
                    exercise = ex,
                    isFastingMode = uiState.isFastingMode,
                    onToggle = { onToggleRecommended(ex) },
                    onDelete = null
                )
            }

            if (uiState.customExercises.isNotEmpty()) {
                item {
                    Text(
                        text = "AKTIVITAS KUSTOM HARI INI",
                        style = MaterialTheme.typography.labelMedium,
                        color = Sage500,
                        modifier = Modifier.padding(top = 6.dp, start = 2.dp)
                    )
                }
                items(uiState.customExercises, key = { it.id }) { ex ->
                    ExerciseChecklistCard(
                        exercise = ex,
                        isFastingMode = uiState.isFastingMode,
                        onToggle = { onToggleCustom(ex) },
                        onDelete = { onDeleteCustom(ex) }
                    )
                }
            }

            item {
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showCustomDialog) {
        CustomExerciseDialog(
            onDismiss = { showCustomDialog = false },
            onSave = { name, duration, calories, time ->
                onAddCustomExercise(name, duration, calories, time)
                showCustomDialog = false
            }
        )
    }
}

@Composable
private fun ExerciseModeBanner(
    isFastingMode: Boolean,
    dayName: String,
    totalBurned: Int,
    completedCount: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(if (isFastingMode) fastingBannerBrush() else normalBannerBrush())
            .padding(18.dp)
    ) {
        Box(
            modifier = Modifier
                .size(130.dp)
                .align(Alignment.TopEnd)
                .offset(x = 34.dp, y = (-34).dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.12f))
        )
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.22f)
                ) {
                    Text(
                        text = if (isFastingMode) "Mode Puasa Senin-Kamis" else "Mode Hari Biasa • $dayName",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (isFastingMode) "Olahraga Ringan Aman Saat Puasa" else "Jadwal Olahraga Ringan Harian",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (isFastingMode) {
                        "Intensitas rendah agar tubuh tetap bugar tanpa dehidrasi."
                    } else {
                        "Kombinasi kardio ringan, bodyweight pemula, dan peregangan."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }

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
                    Column {
                        Text(
                            text = "KALORI TERBAKAR",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = "$completedCount aktivitas selesai",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Text(
                        text = "$totalBurned kkal",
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
private fun ExerciseChecklistCard(
    exercise: ExerciseItem,
    isFastingMode: Boolean,
    onToggle: () -> Unit,
    onDelete: (() -> Unit)?
) {
    val done = exercise.isCompleted
    SoftCard(
        containerColor = if (done) Emerald50.copy(alpha = 0.65f) else Color.White,
        borderColor = if (done) Emerald200 else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
        contentPadding = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(14.dp)
                .testTag("exercise_item_${exercise.id}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (done) Emerald600 else Color.White)
                        .then(
                            if (!done) {
                                Modifier.background(Color.White)
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (done) Emerald600 else Color.White,
                        border = BorderStroke(2.dp, if (done) Emerald600 else Sage300),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (done) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selesai",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(exercise.emoji, fontSize = 16.sp)
                        Text(
                            text = exercise.name,
                            style = MaterialTheme.typography.titleSmall.copy(
                                textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            color = if (done) Emerald800 else Sage900,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    if (exercise.recommendedTime.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            shape = CircleShape,
                            color = if (isFastingMode && !exercise.isCustom) Amber100 else Sage100
                        ) {
                            Text(
                                text = exercise.recommendedTime,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isFastingMode && !exercise.isCustom) Amber800 else Sage700,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = exercise.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = Sage500
                    )
                }
            }

            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${exercise.calories} kkal",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (done) Emerald700 else Sage900
                )
                Text(
                    text = "${exercise.durationMinutes} mnt",
                    style = MaterialTheme.typography.bodySmall,
                    color = Sage500
                )
                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_exercise_${exercise.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Hapus ${exercise.name}",
                            tint = Sage400,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomExerciseDialog(
    onDismiss: () -> Unit,
    onSave: (String, Int, Int, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var durationText by remember { mutableStateOf("") }
    var caloriesText by remember { mutableStateOf("") }
    var timeText by remember { mutableStateOf("") }

    val durationInt = durationText.toIntOrNull() ?: 0
    val caloriesInt = caloriesText.toIntOrNull() ?: 0
    val isValid = name.isNotBlank() && durationInt > 0 && caloriesInt > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Tambah Olahraga Kustom",
                style = MaterialTheme.typography.titleLarge,
                color = Sage900
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Aktivitas") },
                    placeholder = { Text("Misal: Bersepeda Santai") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Durasi (mnt)") },
                        placeholder = { Text("30") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = caloriesText,
                        onValueChange = { caloriesText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Kalori (kkal)") },
                        placeholder = { Text("120") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = timeText,
                    onValueChange = { timeText = it },
                    label = { Text("Waktu (opsional)") },
                    placeholder = { Text("Misal: Sore 17:00") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(stringResource(R.string.btn_cancel), color = Sage700)
            }
        },
        confirmButton = {
            Button(
                enabled = isValid,
                onClick = { onSave(name, durationInt, caloriesInt, timeText) },
                colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("save_custom_exercise_button")
            ) {
                Text(stringResource(R.string.btn_save))
            }
        }
    )
}
