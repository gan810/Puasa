package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.MealSlot
import com.example.ui.theme.Amber200
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.Amber800
import com.example.ui.theme.Emerald200
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Emerald800
import com.example.ui.theme.Lime200
import com.example.ui.theme.Lime50
import com.example.ui.theme.Lime700
import com.example.ui.theme.Orange200
import com.example.ui.theme.Orange50
import com.example.ui.theme.Orange700
import com.example.ui.theme.Sage200
import com.example.ui.theme.Sage600
import com.example.ui.theme.Sage700
import com.example.ui.theme.Sage900
import com.example.ui.theme.Sky200
import com.example.ui.theme.Sky50
import com.example.ui.theme.Sky600

@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
    cornerRadius: Dp = 20.dp,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 1.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun SehatSunnahHeader(
    formattedDate: String,
    isFastingMode: Boolean,
    onToggleMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val toggleDesc = stringResource(R.string.cd_toggle_mode)
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shadowElevation = 1.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Emerald600, Sage700)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = Sage900,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.bodySmall,
                            color = Sage600,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    onClick = onToggleMode,
                    modifier = Modifier
                        .testTag("toggle_mode_button")
                        .semantics { contentDescription = toggleDesc },
                    shape = CircleShape,
                    color = if (isFastingMode) Amber50 else Emerald50,
                    border = BorderStroke(1.dp, if (isFastingMode) Amber200 else Emerald200)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isFastingMode) Amber500 else Emerald500)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isFastingMode) stringResource(R.string.mode_fasting) else stringResource(R.string.mode_normal),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isFastingMode) Amber800 else Emerald800
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = if (isFastingMode) Amber800 else Emerald800,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            HorizontalDivider(color = Sage200.copy(alpha = 0.7f))
        }
    }
}

@Composable
fun CategoryBadgeColors(category: String): Triple<Color, Color, Color> {
    return when (category) {
        "Karbohidrat" -> Triple(Amber50, Amber800, Amber200)
        "Lauk & Protein" -> Triple(Emerald50, Emerald700, Emerald200)
        "Sayur & Buah" -> Triple(Lime50, Lime700, Lime200)
        "Minuman" -> Triple(Sky50, Sky600, Sky200)
        else -> Triple(Orange50, Orange700, Orange200)
    }
}

@Composable
fun SlotDropdownPicker(
    slots: List<MealSlot>,
    selectedSlotKey: String,
    onSelectSlot: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedSlot = slots.find { it.key == selectedSlotKey } ?: slots.first()

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = Sage600
            )
            Spacer(Modifier.width(8.dp))
        }
        Box {
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { expanded = true }
                    .testTag("slot_picker_button"),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, Sage200)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${selectedSlot.emoji} ${selectedSlot.label}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Sage900,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "▾",
                        style = MaterialTheme.typography.labelMedium,
                        color = Sage600
                    )
                }
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                slots.forEach { slot ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "${slot.emoji} ${slot.label}",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        },
                        onClick = {
                            onSelectSlot(slot.key)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

fun fastingBannerBrush(): Brush = Brush.linearGradient(
    colors = listOf(Amber500, Amber600)
)

fun normalBannerBrush(): Brush = Brush.linearGradient(
    colors = listOf(Emerald500, Emerald700)
)

fun scanBannerBrush(): Brush = Brush.linearGradient(
    colors = listOf(Emerald600, Color(0xFF0D9488), Sage700)
)
