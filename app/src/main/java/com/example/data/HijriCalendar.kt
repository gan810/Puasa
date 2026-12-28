package com.example.data

import java.util.Calendar

enum class IslamicEventType(val label: String) {
    WAJIB("Puasa Wajib"),
    HARI_RAYA("Hari Raya & Besar"),
    SUNNAH("Puasa Sunnah"),
    HARAM("Haram Berpuasa")
}

data class HijriDate(
    val day: Int,
    val month: Int, // 1..12
    val year: Int
) {
    val monthName: String
        get() = HijriCalendar.HIJRI_MONTHS.getOrElse(month - 1) { "" }

    val shortMonthName: String
        get() = HijriCalendar.HIJRI_MONTHS_SHORT.getOrElse(month - 1) { "" }

    fun formatLong(): String = "$day $monthName $year H"
    fun formatShort(): String = "$day $shortMonthName"
}

data class IslamicEvent(
    val id: String,
    val title: String,
    val description: String,
    val type: IslamicEventType,
    val emoji: String
)

data class UpcomingIslamicEvent(
    val id: String,
    val title: String,
    val description: String,
    val type: IslamicEventType,
    val emoji: String,
    val hijriDate: HijriDate,
    val gregorianLabel: String,
    val daysUntil: Int
)

data class CalendarDayInfo(
    val gregorianYear: Int,
    val gregorianMonth: Int, // 1..12
    val gregorianDay: Int,
    val dayOfWeekMondayFirst: Int, // 0 = Senin .. 6 = Minggu
    val hijriDate: HijriDate,
    val isToday: Boolean,
    val events: List<IslamicEvent>,
    val primaryType: IslamicEventType?
) {
    val gregorianLabel: String
        get() = "${HijriCalendar.DAYS_MONDAY_FIRST[dayOfWeekMondayFirst]}, $gregorianDay ${HijriCalendar.GREGORIAN_MONTHS[gregorianMonth - 1]} $gregorianYear"

    val fastingRecommendation: String
        get() = when {
            events.any { it.type == IslamicEventType.HARAM } -> "Dilarang berpuasa (Hari Raya / Hari Tasyrik)"
            events.any { it.type == IslamicEventType.WAJIB } -> "Wajib berpuasa (Bulan Suci Ramadhan)"
            events.any { it.id == "arafah" } -> "Sangat dianjurkan: Puasa Arafah"
            events.any { it.id == "asyura" } -> "Sangat dianjurkan: Puasa Asyura"
            events.any { it.id == "tasua" } -> "Dianjurkan: Puasa Tasu'a"
            events.any { it.id == "ayyamul_bidh" } -> "Dianjurkan: Puasa Ayyamul Bidh"
            events.any { it.id == "syawal_6" } -> "Dianjurkan: Puasa Sunnah Syawal (6 hari)"
            events.any { it.id == "awal_dzulhijjah" } -> "Dianjurkan: Puasa Awal Dzulhijjah"
            events.any { it.id == "senin_kamis" } -> "Dianjurkan: Puasa Senin–Kamis"
            else -> "Hari biasa (bebas berpuasa sunnah sesuai kemampuan)"
        }
}

object HijriCalendar {
    val HIJRI_MONTHS = listOf(
        "Muharram",
        "Safar",
        "Rabiul Awal",
        "Rabiul Akhir",
        "Jumadil Awal",
        "Jumadil Akhir",
        "Rajab",
        "Sya'ban",
        "Ramadhan",
        "Syawal",
        "Dzulqa'dah",
        "Dzulhijjah"
    )

    val HIJRI_MONTHS_SHORT = listOf(
        "Muh", "Saf", "R.Aw", "R.Ak", "J.Aw", "J.Ak",
        "Raj", "Sya", "Ram", "Syw", "Dzq", "Dzh"
    )

    val GREGORIAN_MONTHS = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    val DAYS_MONDAY_FIRST = listOf(
        "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"
    )

    val DAY_HEADERS_SHORT = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

    private fun gregorianToJulianDay(year: Int, month: Int, day: Int): Long {
        val a = (14 - month) / 12
        val y2 = year + 4800 - a
        val m2 = month + 12 * a - 3
        return (day + (153 * m2 + 2) / 5 + 365 * y2 + y2 / 4 - y2 / 100 + y2 / 400 - 32045).toLong()
    }

    private fun julianDayToHijri(jd: Long): HijriDate {
        var l = jd - 1948440L + 10632L
        val n = (l - 1L) / 10631L
        l = l - 10631L * n + 354L
        val j = ((10985L - l) / 5316L) * ((50L * l) / 17719L) +
            (l / 5670L) * ((43L * l) / 15238L)
        l = l - ((30L - j) / 15L) * ((17719L * j) / 50L) -
            (j / 16L) * ((15238L * j) / 43L) + 29L
        val hMonth = ((24L * l) / 709L).toInt()
        val hDay = (l - (709L * hMonth) / 24L).toInt()
        val hYear = (30L * n + j - 30L).toInt()
        return HijriDate(day = hDay, month = hMonth, year = hYear)
    }

    fun gregorianToHijri(year: Int, month1To12: Int, day: Int): HijriDate {
        return julianDayToHijri(gregorianToJulianDay(year, month1To12, day))
    }

    fun todayHijri(): HijriDate {
        val cal = Calendar.getInstance()
        return gregorianToHijri(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun eventsForDate(hijri: HijriDate, dayOfWeekMondayFirst: Int): List<IslamicEvent> {
        val list = mutableListOf<IslamicEvent>()
        val isMondayOrThursday = dayOfWeekMondayFirst == 0 || dayOfWeekMondayFirst == 3

        val isEidFitri = hijri.month == 10 && hijri.day == 1
        val isEidAdha = hijri.month == 12 && hijri.day == 10
        val isTasyrik = hijri.month == 12 && hijri.day in 11..13
        val isForbiddenFasting = isEidFitri || isEidAdha || isTasyrik

        // Hari Raya & Hari Besar Islam
        when {
            hijri.month == 1 && hijri.day == 1 -> list.add(
                IslamicEvent(
                    "tahun_baru_islam",
                    "Tahun Baru Islam ${hijri.year} H",
                    "Peringatan hijrah Nabi Muhammad SAW dari Makkah ke Madinah sebagai awal penanggalan Hijriah.",
                    IslamicEventType.HARI_RAYA,
                    "✨"
                )
            )
            hijri.month == 3 && hijri.day == 12 -> list.add(
                IslamicEvent(
                    "maulid_nabi",
                    "Maulid Nabi Muhammad SAW",
                    "Memperingati kelahiran Rasulullah SAW, momentum meneladani akhlak dan sunnah beliau.",
                    IslamicEventType.HARI_RAYA,
                    "🕌"
                )
            )
            hijri.month == 7 && hijri.day == 27 -> list.add(
                IslamicEvent(
                    "isra_miraj",
                    "Isra Mi'raj Nabi Muhammad SAW",
                    "Peringatan perjalanan agung Nabi SAW dan diturunkannya perintah shalat lima waktu.",
                    IslamicEventType.HARI_RAYA,
                    "🌌"
                )
            )
            hijri.month == 8 && hijri.day == 15 -> list.add(
                IslamicEvent(
                    "nisfu_syaban",
                    "Nisfu Sya'ban",
                    "Pertengahan bulan Sya'ban, momentum memperbanyak istighfar, doa, dan persiapan menyambut Ramadhan.",
                    IslamicEventType.HARI_RAYA,
                    "🌕"
                )
            )
            hijri.month == 9 && hijri.day == 1 -> list.add(
                IslamicEvent(
                    "awal_ramadhan",
                    "Awal Puasa Ramadhan ${hijri.year} H",
                    "Hari pertama ibadah puasa wajib sebulan penuh di bulan suci Ramadhan.",
                    IslamicEventType.HARI_RAYA,
                    "🌙"
                )
            )
            hijri.month == 9 && hijri.day == 17 -> list.add(
                IslamicEvent(
                    "nuzulul_quran",
                    "Nuzulul Qur'an",
                    "Peringatan turunnya wahyu pertama Al-Qur'an kepada Nabi Muhammad SAW di bulan Ramadhan.",
                    IslamicEventType.HARI_RAYA,
                    "📖"
                )
            )
            hijri.month == 9 && hijri.day in listOf(21, 23, 25, 27, 29) -> list.add(
                IslamicEvent(
                    "lailatul_qadar",
                    "Malam Ganjil 10 Hari Terakhir",
                    "Malam yang dianjurkan untuk i'tikaf dan memperbanyak ibadah meraih keutamaan Lailatul Qadar.",
                    IslamicEventType.HARI_RAYA,
                    "🌟"
                )
            )
            isEidFitri -> list.add(
                IslamicEvent(
                    "idul_fitri",
                    "Hari Raya Idul Fitri ${hijri.year} H",
                    "Hari kemenangan umat Islam setelah menunaikan puasa Ramadhan. Haram berpuasa pada hari ini.",
                    IslamicEventType.HARAM,
                    "🎉"
                )
            )
            isEidAdha -> list.add(
                IslamicEvent(
                    "idul_adha",
                    "Hari Raya Idul Adha ${hijri.year} H",
                    "Hari Raya Kurban yang memperingati keteladanan Nabi Ibrahim AS dan Nabi Ismail AS. Haram berpuasa.",
                    IslamicEventType.HARAM,
                    "🕋"
                )
            )
        }

        // Hari Tasyrik
        if (isTasyrik) {
            list.add(
                IslamicEvent(
                    "tasyrik",
                    "Hari Tasyrik (${hijri.day} Dzulhijjah)",
                    "Hari makan, minum, dan berdzikir setelah Idul Adha. Umat Islam dilarang berpuasa pada hari Tasyrik.",
                    IslamicEventType.HARAM,
                    "⛔"
                )
            )
        }

        // Puasa Wajib Ramadhan
        if (hijri.month == 9) {
            list.add(
                IslamicEvent(
                    "ramadhan_fast",
                    "Puasa Ramadhan (Hari ke-${hijri.day})",
                    "Ibadah puasa wajib dari terbit fajar hingga terbenam matahari. Jaga hidrasi sahur dan berbuka.",
                    IslamicEventType.WAJIB,
                    "🌙"
                )
            )
        }

        // Puasa Sunnah Tahunan & Bulanan
        if (!isForbiddenFasting && hijri.month != 9) {
            if (hijri.month == 1 && hijri.day == 9) {
                list.add(
                    IslamicEvent(
                        "tasua",
                        "Puasa Tasu'a",
                        "Puasa sunnah pada 9 Muharram sebagai pendamping puasa Asyura.",
                        IslamicEventType.SUNNAH,
                        "🌿"
                    )
                )
            }
            if (hijri.month == 1 && hijri.day == 10) {
                list.add(
                    IslamicEvent(
                        "asyura",
                        "Puasa Asyura",
                        "Puasa sunnah 10 Muharram yang memiliki keutamaan menghapus dosa setahun yang lalu.",
                        IslamicEventType.SUNNAH,
                        "💎"
                    )
                )
            }
            if (hijri.month == 10 && hijri.day in 2..7) {
                list.add(
                    IslamicEvent(
                        "syawal_6",
                        "Puasa Sunnah Syawal",
                        "Menjalankan 6 hari puasa di bulan Syawal seperti berpuasa sepanjang tahun.",
                        IslamicEventType.SUNNAH,
                        "🌸"
                    )
                )
            }
            if (hijri.month == 12 && hijri.day in 1..8) {
                list.add(
                    IslamicEvent(
                        "awal_dzulhijjah",
                        "Puasa Awal Dzulhijjah",
                        "Salah satu amal utama di 10 hari pertama bulan Dzulhijjah.",
                        IslamicEventType.SUNNAH,
                        "🌿"
                    )
                )
            }
            if (hijri.month == 12 && hijri.day == 9) {
                list.add(
                    IslamicEvent(
                        "arafah",
                        "Puasa Arafah",
                        "Puasa sunnah sangat utama bagi yang tidak berhaji; menghapus dosa setahun lalu dan setahun mendatang.",
                        IslamicEventType.SUNNAH,
                        "⭐"
                    )
                )
            }
            if (hijri.day in 13..15) {
                list.add(
                    IslamicEvent(
                        "ayyamul_bidh",
                        "Puasa Ayyamul Bidh",
                        "Puasa sunnah pertengahan bulan Hijriah (tanggal 13, 14, dan 15) saat bulan purnama.",
                        IslamicEventType.SUNNAH,
                        "🌕"
                    )
                )
            }
            if (isMondayOrThursday) {
                list.add(
                    IslamicEvent(
                        "senin_kamis",
                        "Puasa Senin–Kamis",
                        "Puasa sunnah rutin yang diamalkan Rasulullah SAW setiap hari Senin dan Kamis.",
                        IslamicEventType.SUNNAH,
                        "🌙"
                    )
                )
            }
        }

        return list
    }

    private fun pickPrimaryType(events: List<IslamicEvent>): IslamicEventType? {
        return when {
            events.any { it.type == IslamicEventType.HARAM } -> IslamicEventType.HARAM
            events.any { it.type == IslamicEventType.HARI_RAYA } -> IslamicEventType.HARI_RAYA
            events.any { it.type == IslamicEventType.WAJIB } -> IslamicEventType.WAJIB
            events.any { it.type == IslamicEventType.SUNNAH } -> IslamicEventType.SUNNAH
            else -> null
        }
    }

    fun getTodayInfo(): CalendarDayInfo {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val dowMonday = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val hijri = gregorianToHijri(year, month, day)
        val events = eventsForDate(hijri, dowMonday)
        return CalendarDayInfo(
            gregorianYear = year,
            gregorianMonth = month,
            gregorianDay = day,
            dayOfWeekMondayFirst = dowMonday,
            hijriDate = hijri,
            isToday = true,
            events = events,
            primaryType = pickPrimaryType(events)
        )
    }

    fun buildMonthCells(year: Int, month1To12: Int): List<CalendarDayInfo?> {
        val today = Calendar.getInstance()
        val todayY = today.get(Calendar.YEAR)
        val todayM = today.get(Calendar.MONTH) + 1
        val todayD = today.get(Calendar.DAY_OF_MONTH)

        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1To12 - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val firstDayMondayOffset = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        val cells = mutableListOf<CalendarDayInfo?>()
        repeat(firstDayMondayOffset) { cells.add(null) }

        for (day in 1..daysInMonth) {
            cal.set(Calendar.DAY_OF_MONTH, day)
            val dowMonday = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
            val hijri = gregorianToHijri(year, month1To12, day)
            val events = eventsForDate(hijri, dowMonday)
            cells.add(
                CalendarDayInfo(
                    gregorianYear = year,
                    gregorianMonth = month1To12,
                    gregorianDay = day,
                    dayOfWeekMondayFirst = dowMonday,
                    hijriDate = hijri,
                    isToday = year == todayY && month1To12 == todayM && day == todayD,
                    events = events,
                    primaryType = pickPrimaryType(events)
                )
            )
        }

        while (cells.size % 7 != 0) {
            cells.add(null)
        }
        return cells
    }

    fun hijriMonthRangeLabel(year: Int, month1To12: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1To12 - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val start = gregorianToHijri(year, month1To12, 1)
        val endDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val end = gregorianToHijri(year, month1To12, endDay)
        return when {
            start.month == end.month -> "${start.monthName} ${start.year} H"
            start.year == end.year -> "${start.monthName} – ${end.monthName} ${end.year} H"
            else -> "${start.monthName} ${start.year} – ${end.monthName} ${end.year} H"
        }
    }

    /**
     * Scans the next 370 days to produce key upcoming Islamic celebrations & annual fasting moments.
     * Excludes repetitive weekly Senin-Kamis so the agenda stays clear and inspiring.
     */
    fun upcomingMajorEvents(limit: Int = 20): List<UpcomingIslamicEvent> {
        val results = mutableListOf<UpcomingIslamicEvent>()
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val seenAyyamulMonths = mutableSetOf<String>()
        var addedSyawal = false
        var addedDzulhijjah = false

        for (offset in 0..370) {
            val y = cal.get(Calendar.YEAR)
            val m = cal.get(Calendar.MONTH) + 1
            val d = cal.get(Calendar.DAY_OF_MONTH)
            val dowMonday = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
            val hijri = gregorianToHijri(y, m, d)
            val gLabel = "$d ${GREGORIAN_MONTHS[m - 1]} $y"

            fun push(id: String, title: String, desc: String, type: IslamicEventType, emoji: String) {
                results.add(
                    UpcomingIslamicEvent(
                        id = "${id}_${y}_${m}_${d}",
                        title = title,
                        description = desc,
                        type = type,
                        emoji = emoji,
                        hijriDate = hijri,
                        gregorianLabel = gLabel,
                        daysUntil = offset
                    )
                )
            }

            when {
                hijri.month == 1 && hijri.day == 1 ->
                    push("tahun_baru", "Tahun Baru Islam ${hijri.year} H", "1 Muharram • Awal tahun baru penanggalan Hijriah.", IslamicEventType.HARI_RAYA, "✨")
                hijri.month == 1 && hijri.day == 9 ->
                    push("tasua", "Puasa Sunnah Tasu'a", "9 Muharram • Sunnah pendamping puasa Asyura.", IslamicEventType.SUNNAH, "🌿")
                hijri.month == 1 && hijri.day == 10 ->
                    push("asyura", "Puasa Sunnah Asyura", "10 Muharram • Keutamaan menghapus dosa setahun yang lalu.", IslamicEventType.SUNNAH, "💎")
                hijri.month == 3 && hijri.day == 12 ->
                    push("maulid", "Maulid Nabi Muhammad SAW", "12 Rabiul Awal • Peringatan kelahiran Rasulullah SAW.", IslamicEventType.HARI_RAYA, "🕌")
                hijri.month == 7 && hijri.day == 27 ->
                    push("isra_miraj", "Isra Mi'raj Nabi Muhammad SAW", "27 Rajab • Peringatan perjalanan agung dan perintah shalat.", IslamicEventType.HARI_RAYA, "🌌")
                hijri.month == 8 && hijri.day == 15 ->
                    push("nisfu_syaban", "Nisfu Sya'ban", "15 Sya'ban • Pertengahan Sya'ban menuju bulan Ramadhan.", IslamicEventType.HARI_RAYA, "🌕")
                hijri.month == 9 && hijri.day == 1 ->
                    push("awal_ramadhan", "Awal Puasa Ramadhan ${hijri.year} H", "1 Ramadhan • Puasa wajib sebulan penuh dimulai.", IslamicEventType.WAJIB, "🌙")
                hijri.month == 9 && hijri.day == 17 ->
                    push("nuzulul_quran", "Nuzulul Qur'an", "17 Ramadhan • Peringatan turunnya Al-Qur'an.", IslamicEventType.HARI_RAYA, "📖")
                hijri.month == 9 && hijri.day == 21 ->
                    push("lailatul_qadar", "10 Malam Terakhir Ramadhan", "21–29 Ramadhan • Momentum mencari malam Lailatul Qadar.", IslamicEventType.HARI_RAYA, "🌟")
                hijri.month == 10 && hijri.day == 1 ->
                    push("idul_fitri", "Hari Raya Idul Fitri ${hijri.year} H", "1 Syawal • Hari kemenangan (haram berpuasa).", IslamicEventType.HARI_RAYA, "🎉")
                hijri.month == 10 && hijri.day == 2 && !addedSyawal -> {
                    addedSyawal = true
                    push("syawal_6", "Puasa Sunnah 6 Hari Syawal", "2–7 Syawal • Berpahalakan seperti puasa setahun penuh.", IslamicEventType.SUNNAH, "🌸")
                }
                hijri.month == 12 && hijri.day == 1 && !addedDzulhijjah -> {
                    addedDzulhijjah = true
                    push("awal_dzulhijjah", "Puasa Awal Dzulhijjah", "1–8 Dzulhijjah • Amalan utama 10 hari pertama Dzulhijjah.", IslamicEventType.SUNNAH, "🌿")
                }
                hijri.month == 12 && hijri.day == 9 ->
                    push("arafah", "Puasa Arafah", "9 Dzulhijjah • Sangat dianjurkan bagi yang tidak berhaji.", IslamicEventType.SUNNAH, "⭐")
                hijri.month == 12 && hijri.day == 10 ->
                    push("idul_adha", "Hari Raya Idul Adha ${hijri.year} H", "10 Dzulhijjah • Hari Raya Kurban (haram berpuasa).", IslamicEventType.HARI_RAYA, "🕋")
                hijri.month == 12 && hijri.day == 11 ->
                    push("tasyrik", "Hari Tasyrik (11–13 Dzulhijjah)", "Tiga hari setelah Idul Adha, dilarang berpuasa.", IslamicEventType.HARAM, "⛔")
            }

            // Include next 2 upcoming Ayyamul Bidh cycles (excluding Ramadhan & Dzulhijjah 13)
            val mKey = "${hijri.year}_${hijri.month}"
            if (hijri.day == 13 && hijri.month != 9 && hijri.month != 12 && seenAyyamulMonths.size < 2 && mKey !in seenAyyamulMonths) {
                seenAyyamulMonths.add(mKey)
                push("ayyamul_bidh", "Puasa Ayyamul Bidh (${hijri.monthName})", "13–15 ${hijri.monthName} ${hijri.year} H • Puasa sunnah tengah bulan.", IslamicEventType.SUNNAH, "🌕")
            }

            // Keep dowMonday used cleanly
            if (dowMonday < 0) break

            cal.add(Calendar.DAY_OF_YEAR, 1)
            if (results.size >= limit) break
        }

        return results.take(limit)
    }
}
