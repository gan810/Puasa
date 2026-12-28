package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.FoodAnalysisResult
import com.example.data.model.ScanHistoryItem
import com.example.ui.MainUiState
import com.example.ui.ScanUiState
import com.example.ui.components.SlotDropdownPicker
import com.example.ui.components.SoftCard
import com.example.ui.components.scanBannerBrush
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber200
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber800
import com.example.ui.theme.Amber900
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald200
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Emerald800
import com.example.ui.theme.Lime100
import com.example.ui.theme.Lime50
import com.example.ui.theme.Lime500
import com.example.ui.theme.Lime800
import com.example.ui.theme.Lime900
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose200
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose500
import com.example.ui.theme.Rose600
import com.example.ui.theme.Rose700
import com.example.ui.theme.Rose800
import com.example.ui.theme.Rose900
import com.example.ui.theme.Sage100
import com.example.ui.theme.Sage200
import com.example.ui.theme.Sage50
import com.example.ui.theme.Sage500
import com.example.ui.theme.Sage800
import com.example.ui.theme.Sage900
import com.example.ui.theme.Sky100
import com.example.ui.theme.Sky50
import com.example.ui.theme.Sky500
import com.example.ui.theme.Sky800
import com.example.ui.theme.Sky900
import java.io.File

@Composable
fun ScanScreen(
    uiState: MainUiState,
    scanUiState: ScanUiState,
    selectedSlotKey: String,
    onSlotChange: (String) -> Unit,
    onPhotoSelected: (String) -> Unit,
    onResetScan: () -> Unit,
    onAnalyzePhoto: () -> Unit,
    onAddResultToLog: (FoodAnalysisResult) -> Unit,
    onAddHistoryToLog: (ScanHistoryItem) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var permissionDeniedMessage by remember { mutableStateOf<String?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            permissionDeniedMessage = null
            onPhotoSelected(uri.toString())
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedMessage = null
            val uri = createTempFoodPhotoUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            permissionDeniedMessage = "Izin kamera ditolak. Anda tetap bisa memilih foto dari galeri."
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            permissionDeniedMessage = null
            onPhotoSelected(uri.toString())
        }
    }

    fun launchCamera() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            val uri = createTempFoodPhotoUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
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
            item {
                ScanIntroBanner()
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Amber50,
                    border = BorderStroke(1.dp, Amber200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = Amber800,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "Mode Sampel Lokal (Firebase Belum Aktif)",
                                style = MaterialTheme.typography.labelLarge,
                                color = Amber900
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Analisis foto langsung oleh Gemini AI memerlukan Firebase AI Logic. Saat ini fitur scan menampilkan contoh analisis nutrisi lokal yang diberi label [Sampel].",
                                style = MaterialTheme.typography.bodySmall,
                                color = Amber800
                            )
                        }
                    }
                }
            }

            item {
                SoftCard(contentPadding = 16.dp) {
                    when (scanUiState) {
                        is ScanUiState.Idle -> {
                            ScanPickerBox(
                                onOpenCamera = ::launchCamera,
                                onOpenGallery = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            )
                        }

                        is ScanUiState.PhotoSelected -> {
                            PhotoPreviewBox(
                                uriString = scanUiState.uriString,
                                onReplace = onResetScan,
                                onAnalyze = onAnalyzePhoto
                            )
                        }

                        is ScanUiState.Analyzing -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(
                                    color = Emerald600,
                                    strokeWidth = 4.dp,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    text = "Menganalisis Foto & Kandungan Gizi...",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Sage900
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Menyiapkan estimasi makronutrisi sampel lokal.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Sage500,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        is ScanUiState.ResultReady -> {
                            PhotoPreviewBox(
                                uriString = scanUiState.uriString,
                                onReplace = onResetScan,
                                onAnalyze = onAnalyzePhoto,
                                analyzeButtonText = "Analisis Ulang (Sampel)"
                            )
                        }

                        is ScanUiState.Error -> {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Rose50,
                                border = BorderStroke(1.dp, Rose200),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = Rose700
                                    )
                                    Text(
                                        text = scanUiState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Rose800,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = onResetScan,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Pilih Foto Lain", color = Sage800)
                            }
                        }
                    }

                    if (permissionDeniedMessage != null) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = permissionDeniedMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Rose700
                        )
                    }
                }
            }

            if (scanUiState is ScanUiState.ResultReady) {
                item {
                    AnalysisResultCard(
                        result = scanUiState.result,
                        uiState = uiState,
                        selectedSlotKey = selectedSlotKey,
                        onSlotChange = onSlotChange,
                        onAddToLog = { onAddResultToLog(scanUiState.result) }
                    )
                }
            }

            item {
                SoftCard(contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.scan_history_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = Sage900
                            )
                            Text(
                                text = "Tambahkan ulang hasil scan sebelumnya dengan satu ketukan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Sage500
                            )
                        }
                        if (uiState.scanHistory.isNotEmpty()) {
                            TextButton(
                                onClick = onClearHistory,
                                modifier = Modifier.testTag("clear_scan_history_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.scan_clear_history),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Rose600
                                )
                            }
                        }
                    }

                    if (uiState.scanHistory.isEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Sage50,
                            border = BorderStroke(1.dp, Sage100),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Belum ada riwayat scan makanan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Sage500,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 18.dp, horizontal = 12.dp)
                            )
                        }
                    }
                }
            }

            items(uiState.scanHistory, key = { it.id }) { item ->
                SoftCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = Sage900,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.portion} • ${item.calories} kkal",
                                style = MaterialTheme.typography.bodySmall,
                                color = Emerald700,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "P: ${formatMacro(item.protein)}g • K: ${formatMacro(item.carbs)}g • L: ${formatMacro(item.fat)}g • S: ${formatMacro(item.fiber)}g",
                                style = MaterialTheme.typography.labelSmall,
                                color = Sage500
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { onAddHistoryToLog(item) },
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier.testTag("readd_scan_${item.id}")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("Log", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun ScanIntroBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(scanBannerBrush())
            .padding(18.dp)
    ) {
        Box(
            modifier = Modifier
                .size(130.dp)
                .align(Alignment.TopEnd)
                .offset(x = 32.dp, y = (-32).dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.12f))
        )
        Column {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.22f)
            ) {
                Text(
                    text = "Estimasi Gizi Makanan",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.scan_title),
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.scan_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun ScanPickerBox(
    onOpenCamera: () -> Unit,
    onOpenGallery: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Sage50.copy(alpha = 0.7f),
        border = BorderStroke(1.5.dp, Sage200),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Emerald100),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = null,
                    tint = Emerald700,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Foto atau Unggah Makananmu",
                style = MaterialTheme.typography.titleMedium,
                color = Sage900,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Pastikan pencahayaan cukup dan seluruh porsi terlihat jelas di dalam bingkai.",
                style = MaterialTheme.typography.bodySmall,
                color = Sage500,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenCamera,
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("scan_camera_button")
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.scan_btn_camera), style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onOpenGallery,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Sage200),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("scan_gallery_button")
                ) {
                    Icon(
                        Icons.Rounded.PhotoLibrary,
                        contentDescription = null,
                        tint = Sage800,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(R.string.scan_btn_gallery),
                        style = MaterialTheme.typography.labelLarge,
                        color = Sage800
                    )
                }
            }
        }
    }
}

@Composable
private fun PhotoPreviewBox(
    uriString: String,
    onReplace: () -> Unit,
    onAnalyze: () -> Unit,
    analyzeButtonText: String = stringResource(R.string.scan_btn_analyze)
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(16.dp))
                .background(Sage100)
        ) {
            AsyncImage(
                model = Uri.parse(uriString),
                contentDescription = "Preview foto makanan",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                onClick = onReplace,
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.65f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .testTag("scan_remove_photo_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Ganti", style = MaterialTheme.typography.labelMedium, color = Color.White)
                }
            }
        }

        Button(
            onClick = onAnalyze,
            colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(vertical = 14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("scan_analyze_button")
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = analyzeButtonText,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun AnalysisResultCard(
    result: FoodAnalysisResult,
    uiState: MainUiState,
    selectedSlotKey: String,
    onSlotChange: (String) -> Unit,
    onAddToLog: () -> Unit
) {
    SoftCard(
        borderColor = Emerald200,
        contentPadding = 16.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = CircleShape,
                    color = if (result.isSample) Amber100 else Emerald100
                ) {
                    Text(
                        text = if (result.isSample) "CONTOH SAMPEL LOKAL" else "HASIL ANALISIS AI",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (result.isSample) Amber900 else Emerald800,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = result.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = Sage900
                )
                Text(
                    text = "Estimasi porsi: ${result.portion}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Sage500
                )
            }
            Spacer(Modifier.width(10.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Emerald50,
                border = BorderStroke(1.dp, Emerald200)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "KALORI",
                        style = MaterialTheme.typography.labelSmall,
                        color = Emerald700
                    )
                    Text(
                        text = "${result.calories} kkal",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = Emerald800
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(color = Sage100)
        Spacer(Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MacroBarTile("Protein", result.protein, 50.0, Sky50, Sky100, Sky500, Sky800, Sky900, Modifier.weight(1f))
                MacroBarTile("Karbohidrat", result.carbs, 90.0, Amber50, Amber100, Amber500, Amber800, Amber900, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MacroBarTile("Lemak", result.fat, 35.0, Rose50, Rose100, Rose500, Rose800, Rose900, Modifier.weight(1f))
                MacroBarTile("Serat", result.fiber, 15.0, Lime50, Lime100, Lime500, Lime800, Lime900, Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(12.dp))

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Amber50,
            border = BorderStroke(1.dp, Amber200),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text("💡")
                Column {
                    Text(
                        text = "Saran Diet & Puasa Senin-Kamis",
                        style = MaterialTheme.typography.labelMedium,
                        color = Amber900
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = result.tip,
                        style = MaterialTheme.typography.bodySmall,
                        color = Amber800
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        SlotDropdownPicker(
            slots = uiState.activeSlots,
            selectedSlotKey = selectedSlotKey,
            onSelectSlot = onSlotChange,
            label = stringResource(R.string.add_to_slot_label)
        )

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = onAddToLog,
            colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(vertical = 14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_scanned_food_button")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.scan_add_to_log), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun MacroBarTile(
    label: String,
    grams: Double,
    referenceMax: Double,
    bgColor: Color,
    borderColor: Color,
    barColor: Color,
    labelColor: Color,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val pct = (grams / referenceMax).toFloat().coerceIn(0.05f, 1f)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = labelColor)
                Text(
                    "${formatMacro(grams)}g",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = valueColor
                )
            }
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(borderColor)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(pct)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(barColor)
                )
            }
        }
    }
}

private fun createTempFoodPhotoUri(context: Context): Uri {
    val dir = File(context.cacheDir, "food_photos").apply { mkdirs() }
    val file = File(dir, "scan_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
}
