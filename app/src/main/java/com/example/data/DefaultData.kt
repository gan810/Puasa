package com.example.data

import com.example.data.model.ExerciseItem
import com.example.data.model.FoodItem
import com.example.data.model.MealSlot
import java.util.Calendar

object DefaultData {
    val CATEGORIES = listOf(
        "Semua",
        "Karbohidrat",
        "Lauk & Protein",
        "Sayur & Buah",
        "Takjil & Camilan",
        "Minuman"
    )

    val DAYS_INDO = listOf(
        "Minggu",
        "Senin",
        "Selasa",
        "Rabu",
        "Kamis",
        "Jumat",
        "Sabtu"
    )

    val WEEK_ORDER = listOf(
        "Senin",
        "Selasa",
        "Rabu",
        "Kamis",
        "Jumat",
        "Sabtu",
        "Minggu"
    )

    val FASTING_SLOTS = listOf(
        MealSlot("sahur", "Sahur", "🌙", "Energi tahan lama & hidrasi"),
        MealSlot("buka", "Berbuka / Takjil", "🌴", "Batalkan puasa dengan yang ringan"),
        MealSlot("malam", "Makan Malam", "🍽️", "Makan seimbang setelah tarawih/isya")
    )

    val NORMAL_SLOTS = listOf(
        MealSlot("sarapan", "Sarapan", "🌅", "Awali hari dengan nutrisi"),
        MealSlot("siang", "Makan Siang", "☀️", "Asupan utama di tengah hari"),
        MealSlot("malam", "Makan Malam", "🌙", "Makan secukupnya sebelum istirahat"),
        MealSlot("camilan", "Camilan", "🍎", "Buah atau snack sehat")
    )

    val DEFAULT_FOODS: List<FoodItem> = listOf(
        // Karbohidrat
        FoodItem("f1", "Nasi Putih", "1 centong (100g)", 130, 2.7, 28.0, 0.3, "Karbohidrat"),
        FoodItem("f2", "Nasi Merah", "1 centong (100g)", 110, 2.6, 23.0, 0.9, "Karbohidrat"),
        FoodItem("f3", "Roti Gandum", "2 lembar", 160, 7.0, 28.0, 2.2, "Karbohidrat"),
        FoodItem("f4", "Kentang Rebus", "1 buah sedang (150g)", 130, 3.0, 30.0, 0.2, "Karbohidrat"),
        FoodItem("f5", "Ubi Jalar Rebus", "1 buah sedang (120g)", 115, 2.0, 27.0, 0.1, "Karbohidrat"),
        FoodItem("f6", "Oatmeal Masak", "1 mangkok kecil", 150, 5.0, 27.0, 2.5, "Karbohidrat"),
        FoodItem("f7", "Singkong Rebus", "1 potong sedang (100g)", 160, 1.4, 38.0, 0.3, "Karbohidrat"),
        FoodItem("f8", "Lontong / Ketupat", "1 potong sedang (100g)", 145, 2.5, 32.0, 0.4, "Karbohidrat"),
        // Lauk & Protein
        FoodItem("f9", "Dada Ayam Bakar (tanpa kulit)", "1 potong (100g)", 165, 31.0, 0.0, 3.6, "Lauk & Protein"),
        FoodItem("f10", "Dada Ayam Rebus", "1 potong (100g)", 150, 29.0, 0.0, 3.1, "Lauk & Protein"),
        FoodItem("f11", "Ayam Goreng Bagian Paha", "1 potong", 260, 22.0, 4.0, 17.0, "Lauk & Protein"),
        FoodItem("f12", "Telur Rebus", "1 butir", 78, 6.3, 0.6, 5.3, "Lauk & Protein"),
        FoodItem("f13", "Telur Dadar", "1 butir", 115, 6.5, 1.0, 9.5, "Lauk & Protein"),
        FoodItem("f14", "Tempe Goreng", "2 potong sedang", 140, 9.0, 7.0, 9.0, "Lauk & Protein"),
        FoodItem("f15", "Tempe Rebus / Bacem", "2 potong sedang", 95, 9.5, 6.0, 3.8, "Lauk & Protein"),
        FoodItem("f16", "Tahu Putih Rebus / Kukus", "2 potong sedang", 80, 8.0, 2.0, 4.2, "Lauk & Protein"),
        FoodItem("f17", "Tahu Goreng", "2 potong sedang", 120, 8.0, 3.0, 8.5, "Lauk & Protein"),
        FoodItem("f18", "Ikan Kembung Bakar", "1 ekor sedang", 145, 21.0, 0.0, 6.5, "Lauk & Protein"),
        FoodItem("f19", "Ikan Lele Goreng", "1 ekor sedang", 205, 18.0, 2.0, 13.5, "Lauk & Protein"),
        FoodItem("f20", "Rendang Sapi", "1 potong sedang", 195, 17.0, 4.0, 12.5, "Lauk & Protein"),
        // Sayur & Buah
        FoodItem("f21", "Sayur Bayam Bening", "1 mangkok", 40, 2.5, 7.0, 0.4, "Sayur & Buah"),
        FoodItem("f22", "Tumis Kangkung", "1 mangkok", 85, 3.0, 6.0, 5.5, "Sayur & Buah"),
        FoodItem("f23", "Sayur Asem", "1 mangkok", 75, 3.0, 14.0, 1.0, "Sayur & Buah"),
        FoodItem("f24", "Capcay Kuah", "1 mangkok", 95, 5.0, 11.0, 3.5, "Sayur & Buah"),
        FoodItem("f25", "Pecel Sayur (bumbu tipis)", "1 piring", 210, 8.0, 22.0, 10.0, "Sayur & Buah"),
        FoodItem("f26", "Pisang Ambon / Cavendish", "1 buah sedang", 105, 1.3, 27.0, 0.4, "Sayur & Buah"),
        FoodItem("f27", "Apel Merah", "1 buah sedang", 95, 0.5, 25.0, 0.3, "Sayur & Buah"),
        FoodItem("f28", "Pepaya Potong", "1 mangkok (150g)", 60, 0.7, 15.0, 0.4, "Sayur & Buah"),
        FoodItem("f29", "Semangka Potong", "2 potong sedang", 60, 1.2, 15.0, 0.3, "Sayur & Buah"),
        FoodItem("f30", "Alpukat Mentega", "1/2 buah", 120, 1.5, 6.0, 11.0, "Sayur & Buah"),
        // Takjil & Camilan
        FoodItem("f31", "Kurma Ajwa / Sukkari", "3 butir", 70, 0.6, 18.0, 0.1, "Takjil & Camilan"),
        FoodItem("f32", "Kolak Pisang Ubi", "1 mangkok kecil", 280, 2.5, 48.0, 9.0, "Takjil & Camilan"),
        FoodItem("f38", "Bakso Sapi Kuah", "1 mangkok", 320, 18.0, 34.0, 12.0, "Takjil & Camilan"),
        FoodItem("f39", "Mie Goreng Spesial", "1 piring", 380, 11.0, 54.0, 13.0, "Takjil & Camilan"),
        FoodItem("f40", "Gado-gado Jakarta", "1 piring", 340, 14.0, 32.0, 17.0, "Takjil & Camilan"),
        FoodItem("f41", "Soto Ayam Lamongan", "1 mangkok", 290, 20.0, 26.0, 11.0, "Takjil & Camilan"),
        FoodItem("f42", "Bubur Ayam", "1 mangkok", 310, 14.0, 42.0, 9.0, "Takjil & Camilan"),
        // Minuman
        FoodItem("f33", "Teh Manis Hangat", "1 gelas", 70, 0.0, 18.0, 0.0, "Minuman"),
        FoodItem("f34", "Teh Tawar / Hijau", "1 gelas", 2, 0.0, 0.5, 0.0, "Minuman"),
        FoodItem("f35", "Kopi Hitam (tanpa gula)", "1 cangkir", 5, 0.3, 1.0, 0.0, "Minuman"),
        FoodItem("f36", "Susu Rendah Lemak", "1 gelas (250ml)", 105, 8.0, 12.0, 2.5, "Minuman"),
        FoodItem("f37", "Air Kelapa Muda", "1 gelas (250ml)", 45, 1.7, 9.0, 0.5, "Minuman")
    )

    val FASTING_EXERCISES: List<ExerciseItem> = listOf(
        ExerciseItem(
            id = "ex_f1",
            name = "Peregangan Pagi Ringan",
            durationMinutes = 10,
            calories = 35,
            recommendedTime = "Pagi (06:30)",
            description = "Stretching leher, bahu, dan punggung tanpa keringat berlebih.",
            emoji = "🧘"
        ),
        ExerciseItem(
            id = "ex_f2",
            name = "Jalan Santai Sore / Ngabuburit",
            durationMinutes = 25,
            calories = 110,
            recommendedTime = "Sore (20–30 mnt sebelum buka)",
            description = "Tempo santai di luar atau sekitar rumah menjelang waktu berbuka.",
            emoji = "🚶"
        ),
        ExerciseItem(
            id = "ex_f3",
            name = "Relaksasi & Mobility Malam",
            durationMinutes = 10,
            calories = 30,
            recommendedTime = "Malam (Setelah Isya)",
            description = "Gerakan mobilitas pinggul, punggung, dan pernapasan dalam.",
            emoji = "🌙"
        )
    )

    val NORMAL_EXERCISES: Map<String, List<ExerciseItem>> = mapOf(
        "Senin" to listOf(
            ExerciseItem("ex_n_sen1", "Jalan Cepat Pagi", 30, 150, "Pagi", "Langkah konstan untuk memanaskan metabolisme.", "🚶"),
            ExerciseItem("ex_n_sen2", "Stretching Sore", 10, 30, "Sore", "Kurangi kaku otot setelah beraktivitas.", "🧘")
        ),
        "Selasa" to listOf(
            ExerciseItem("ex_n_sel1", "Low-Impact Cardio / Senam Ringan", 25, 160, "Pagi / Sore", "Gerakan ritmis tanpa lompatan tinggi.", "💃"),
            ExerciseItem("ex_n_sel2", "Jalan Santai Setelah Makan", 15, 60, "Malam", "Bantu pencernaan dan stabilkan gula darah.", "🚶")
        ),
        "Rabu" to listOf(
            ExerciseItem("ex_n_rab1", "Bodyweight Pemula", 20, 130, "Pagi / Sore", "Squat, wall push-up, dan plank ringan 2–3 set.", "💪"),
            ExerciseItem("ex_n_rab2", "Peregangan Bahu & Punggung", 10, 30, "Malam", "Bantu perbaiki postur tubuh.", "🧘")
        ),
        "Kamis" to listOf(
            ExerciseItem("ex_n_kam1", "Jalan Cepat / Jogging Ringan", 25, 155, "Pagi / Sore", "Jaga ritme napas tetap nyaman dan tidak ngos-ngosan.", "🏃"),
            ExerciseItem("ex_n_kam2", "Mobility & Napas Dalam", 10, 25, "Malam", "Relaksasi sebelum tidur nyenyak.", "🌙")
        ),
        "Jumat" to listOf(
            ExerciseItem("ex_n_jum1", "Yoga / Stretching Menyeluruh", 25, 95, "Pagi / Sore", "Fokus kelenturan tubuh dan ketenangan pikiran.", "🧘"),
            ExerciseItem("ex_n_jum2", "Jalan Santai Sore", 20, 85, "Sore", "Aktivitas ringan penutup hari kerja.", "🚶")
        ),
        "Sabtu" to listOf(
            ExerciseItem("ex_n_sab1", "Bodyweight & Core Ringan", 25, 145, "Pagi", "Latihan otot inti dan kekuatan kaki pemula.", "💪"),
            ExerciseItem("ex_n_sab2", "Low-Impact Cardio Ceria", 20, 130, "Sore", "Senam musik favorit untuk bakar kalori ekstra.", "💃")
        ),
        "Minggu" to listOf(
            ExerciseItem("ex_n_min1", "Istirahat Aktif (Jalan Santai)", 30, 120, "Pagi", "Nikmati udara segar pagi tanpa target berat.", "🌿"),
            ExerciseItem("ex_n_min2", "Peregangan Relaksasi", 15, 40, "Malam", "Siapkan tubuh agar bugar di awal pekan.", "🧘")
        )
    )

    fun todayKey(): String {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(year, month, day)
    }

    fun todayDayName(): String {
        val cal = Calendar.getInstance()
        return DAYS_INDO[cal.get(Calendar.DAY_OF_WEEK) - 1]
    }

    fun isAutoFastingToday(): Boolean {
        val dayOfWeek = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        return dayOfWeek == Calendar.MONDAY || dayOfWeek == Calendar.THURSDAY
    }

    fun todayFormattedDate(): String {
        val cal = Calendar.getInstance()
        val months = listOf(
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        )
        val dayName = todayDayName()
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = months[cal.get(Calendar.MONTH)]
        val year = cal.get(Calendar.YEAR)
        return "$dayName, $day $month $year"
    }

    fun currentTimeShort(): String {
        val cal = Calendar.getInstance()
        return "%02d:%02d".format(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
    }
}
