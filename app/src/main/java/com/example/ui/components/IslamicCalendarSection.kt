package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalendarDayInfo
import com.example.data.HijriCalendar
import com.example.data.IslamicEventType
import com.example.data.UpcomingIslamicEvent
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber200
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber700
import com.example.ui.theme.Amber800
import com.example.ui.theme.Amber900
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald200
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Emerald800
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose200
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose500
import com.example.ui.theme.Rose700
import com.example.ui.theme.Rose800
import com.example.ui.theme.Sage100
import com.example.ui.theme.Sage200
import com.example.ui.theme.Sage400
import com.example.ui.theme.Sage50
import com.example.ui.theme.Sage500
import com.example.ui.theme.Sage600
import com.example.ui.theme.Sage700
import com.example.ui.theme.Sage800
import com.example.ui.theme.Sage900
import com.example.ui.theme.Sky50
import com.example.ui.theme.Sky200
import com.example.ui.theme.Sky500
import com.example.ui.theme.Sky600
import com.example.ui.theme.Sky800
import java.util.Calendar

private data class EventPalette(
    val bg: Color,
    val border: Color,
    val dot: Color,
    val text: Color
)

private fun paletteFor(type: IslamicEventType?): EventPalette = when (type) {
    IslamicEventType.WAJIB -> EventPalette(Emerald100, Emerald500, Emerald600, Emerald800)
    IslamicEventType.HARI_RAYA -> EventPalette(Amber100, Amber500, Amber500, Amber900)
    IslamicEventType.SUNNAH -> EventPalette(Sky50, Sky200, Sky500, Sky800)
    IslamicEventType.HARAM -> EventPalette(Rose100, Rose200, Rose500, Rose800)
    null -> EventPalette(Color.White, Sage100, Color.Transparent, Sage900)
}

@Composable
fun IslamicMonthlyCalendarCard(
    todayInfo: CalendarDayInfo,
    modifier: Modifier = Modifier
) {
    val initCal = remember { Calendar.getInstance() }
    var viewYear by remember { mutableIntStateOf(initCal.get(Calendar.YEAR)) }
    var viewMonth by remember { mutableIntStateOf(initCal.get(Calendar.MONTH) + 1) } // 1..12
    var selectedDay by remember { mutableStateOf(todayInfo) }

    val cells = remember(viewYear, viewMonth) {
        HijriCalendar.buildMonthCells(viewYear, viewMonth)
    }
    val hijriRange = remember(viewYear, viewMonth) {
        HijriCalendar.hijriMonthRangeLabel(viewYear, viewMonth)
    }
    val gregorianMonthLabel = "${HijriCalendar.GREGORIAN_MONTHS[viewMonth - 1]} $viewYear"

    fun shiftMonth(delta: Int) {
        val c = Calendar.getInstance().apply {
            set(Calendar.YEAR, viewYear)
            set(Calendar.MONTH, viewMonth - 1 + delta)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        viewYear = c.get(Calendar.YEAR)
        viewMonth = c.get(Calendar.MONTH) + 1
    }

    SoftCard(modifier = modifier, contentPadding = 16.dp) {
        // Header with prev/next month controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { shiftMonth(-1) },
                modifier = Modifier.testTag("calendar_prev_month_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Bulan sebelumnya",
                    tint = Sage800
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = gregorianMonthLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Sage900
                )
                Text(
                    text = hijriRange,
                    style = MaterialTheme.typography.labelMedium,
                    color = Emerald700,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = { shiftMonth(1) },
                modifier = Modifier.testTag("calendar_next_month_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Bulan berikutnya",
                    tint = Sage800
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        // Quick jump buttons (Bulan Ini & Ramadhan)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickJumpChip(
                label = "Hari Ini",
                onClick = {
                    val now = Calendar.getInstance()
                    viewYear = now.get(Calendar.YEAR)
                    viewMonth = now.get(Calendar.MONTH) + 1
                    selectedDay = todayInfo
                }
            )
            QuickJumpChip(
                label = "🌙 Ramadhan 1448 H (Feb 2027)",
                onClick = {
                    viewYear = 2027
                    viewMonth = 2
                    val ramCells = HijriCalendar.buildMonthCells(2027, 2)
                    ramCells.filterNotNull().firstOrNull { it.hijriDate.month == 9 && it.hijriDate.day == 1 }?.let {
                        selectedDay = it
                    }
                }
            )
            QuickJumpChip(
                label = "🎉 Idul Fitri 1448 H (Mar 2027)",
                onClick = {
                    viewYear = 2027
                    viewMonth = 3
                    val eidCells = HijriCalendar.buildMonthCells(2027, 3)
                    eidCells.filterNotNull().firstOrNull { it.hijriDate.month == 10 && it.hijriDate.day == 1 }?.let {
                        selectedDay = it
                    }
                }
            )
            QuickJumpChip(
                label = "🕋 Idul Adha 1448 H (Mei 2027)",
                onClick = {
                    viewYear = 2027
                    viewMonth = 5
                    val adhaCells = HijriCalendar.buildMonthCells(2027, 5)
                    adhaCells.filterNotNull().firstOrNull { it.hijriDate.month == 12 && it.hijriDate.day == 10 }?.let {
                        selectedDay = it
                    }
                }
            )
        }

        Spacer(Modifier.height(12.dp))

        // Day headers
        Row(modifier = Modifier.fillMaxWidth()) {
            HijriCalendar.DAY_HEADERS_SHORT.forEachIndexed { idx, label ->
                val isSunnahCol = idx == 0 || idx == 3
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isSunnahCol) Emerald700 else Sage500,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        // Calendar grid rows
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            cells.chunked(7).forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    week.forEach { dayInfo ->
                        if (dayInfo == null) {
                            Spacer(modifier = Modifier.weight(1f).height(48.dp))
                        } else {
                            val isSelected =
                                selectedDay.gregorianYear == dayInfo.gregorianYear &&
                                    selectedDay.gregorianMonth == dayInfo.gregorianMonth &&
                                    selectedDay.gregorianDay == dayInfo.gregorianDay
                            val palette = paletteFor(dayInfo.primaryType)

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedDay = dayInfo },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) Emerald600 else palette.bg,
                                border = BorderStroke(
                                    width = if (dayInfo.isToday || isSelected) 2.dp else 1.dp,
                                    color = when {
                                        isSelected -> Emerald700
                                        dayInfo.isToday -> Emerald600
                                        else -> palette.border.copy(alpha = 0.7f)
                                    }
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = dayInfo.gregorianDay.toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (dayInfo.isToday || isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                        color = if (isSelected) Color.White else palette.text,
                                        lineHeight = 14.sp
                                    )
                                    Text(
                                        text = dayInfo.hijriDate.day.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = if (isSelected) Emerald100 else Sage500,
                                        lineHeight = 10.sp
                                    )
                                    if (dayInfo.primaryType != null) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 1.dp)
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) Color.White else palette.dot)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Compact legend
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(Emerald600, "Ramadhan")
            LegendDot(Amber500, "Hari Raya/Besar")
            LegendDot(Sky500, "Puasa Sunnah")
            LegendDot(Rose500, "Haram Puasa")
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = Sage100)
        Spacer(Modifier.height(12.dp))

        // Selected day details panel
        SelectedDayDetailBox(dayInfo = selectedDay)

        Spacer(Modifier.height(10.dp))
        Text(
            text = "Catatan: Tanggal Hijriah bersifat estimasi astronomis (hisab) dan dapat berbeda 1 hari mengikuti ketetapan rukyatul hilal Kemenag RI.",
            style = MaterialTheme.typography.bodySmall,
            color = Sage400
        )
    }
}

@Composable
private fun QuickJumpChip(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Sage50,
        border = BorderStroke(1.dp, Sage200)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Sage700,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Sage600
        )
    }
}

@Composable
private fun SelectedDayDetailBox(dayInfo: CalendarDayInfo) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Sage50,
        border = BorderStroke(1.dp, Sage200),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dayInfo.gregorianLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = Sage900
                    )
                    Text(
                        text = dayInfo.hijriDate.formatLong(),
                        style = MaterialTheme.typography.labelMedium,
                        color = Emerald700
                    )
                }
                if (dayInfo.isToday) {
                    Surface(shape = CircleShape, color = Emerald600) {
                        Text(
                            text = "Hari Ini",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Sage100),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = dayInfo.fastingRecommendation,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = Sage800,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }

            dayInfo.events.forEach { ev ->
                val palette = paletteFor(ev.type)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.bg,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(ev.emoji, fontSize = 16.sp)
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ev.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.text
                            )
                            Text(
                                text = ev.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.text.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UpcomingIslamicEventsCard(
    events: List<UpcomingIslamicEvent>,
    modifier: Modifier = Modifier
) {
    val filters = listOf("Semua", "Hari Raya", "Ramadhan", "Puasa Sunnah")
    var selectedFilter by remember { mutableStateOf("Semua") }

    val filtered = remember(events, selectedFilter) {
        when (selectedFilter) {
            "Hari Raya" -> events.filter {
                it.type == IslamicEventType.HARI_RAYA || it.type == IslamicEventType.HARAM
            }
            "Ramadhan" -> events.filter {
                it.type == IslamicEventType.WAJIB || it.hijriDate.month == 9
            }
            "Puasa Sunnah" -> events.filter { it.type == IslamicEventType.SUNNAH }
            else -> events
        }
    }

    SoftCard(modifier = modifier, contentPadding = 16.dp) {
        Text(
            text = "Agenda Ramadhan & Hari Besar Islam",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Sage900
        )
        Text(
            text = "Hitung mundur estimasi hari perayaan dan puasa sunnah setahun ke depan.",
            style = MaterialTheme.typography.bodySmall,
            color = Sage500
        )

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.forEach { label ->
                val active = label == selectedFilter
                Surface(
                    onClick = { selectedFilter = label },
                    shape = CircleShape,
                    color = if (active) Emerald600 else Color.White,
                    border = BorderStroke(1.dp, if (active) Emerald600 else Sage200)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) Color.White else Sage700,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            filtered.forEach { ev ->
                UpcomingEventRow(event = ev)
            }
        }
    }
}

@Composable
fun UpcomingEventRow(
    event: UpcomingIslamicEvent,
    modifier: Modifier = Modifier
) {
    val palette = paletteFor(event.type)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = palette.bg.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, palette.border.copy(alpha = 0.8f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(event.emoji, fontSize = 18.sp)
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${event.gregorianLabel} • ${event.hijriDate.formatLong()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Sage600
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = event.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = Sage700,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = CircleShape,
                color = if (event.daysUntil == 0) Emerald600 else Color.White,
                border = BorderStroke(1.dp, if (event.daysUntil == 0) Emerald600 else palette.border)
            ) {
                Text(
                    text = if (event.daysUntil == 0) "Hari ini" else "${event.daysUntil} hr lagi",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (event.daysUntil == 0) Color.White else palette.text,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    maxLines = 1
                )
            }
        }
    }
}
