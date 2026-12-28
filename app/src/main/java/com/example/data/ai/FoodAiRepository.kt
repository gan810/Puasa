package com.example.data.ai

import com.example.data.model.FoodAnalysisResult
import kotlinx.coroutines.delay

/**
 * Abstraction for food photo nutritional analysis.
 * Backed by a clearly labeled local sample implementation while Firebase AI Logic is disabled.
 */
interface FoodAiRepository {
    suspend fun analyzeFoodImage(imageUriString: String, isFastingMode: Boolean): FoodAnalysisResult
}

class SampleFoodAiRepository : FoodAiRepository {
    private val sampleMeals = listOf(
        FoodAnalysisResult(
            name = "[Sampel] Nasi Merah & Dada Ayam Bakar",
            portion = "1 piring sedang (sekitar 320g)",
            calories = 375,
            protein = 35.0,
            carbs = 34.0,
            fat = 8.5,
            fiber = 5.2,
            tip = "Kombinasi protein tinggi dan karbohidrat kompleks ini membantu kenyang lebih lama saat sahur maupun makan malam setelah berbuka. (Contoh hasil lokal — aktifkan Firebase untuk analisis foto asli dengan Gemini AI.)",
            isSample = true
        ),
        FoodAnalysisResult(
            name = "[Sampel] Soto Ayam Lamongan",
            portion = "1 mangkok (sekitar 350g)",
            calories = 290,
            protein = 20.0,
            carbs = 26.0,
            fat = 11.0,
            fiber = 2.8,
            tip = "Tambahkan perasan jeruk nipis dan kurangi kerupuk agar asupan natrium dan kalori tetap terjaga. Cocok untuk menu hangat setelah berbuka. (Contoh hasil lokal — aktifkan Firebase untuk analisis foto asli dengan Gemini AI.)",
            isSample = true
        ),
        FoodAnalysisResult(
            name = "[Sampel] Gado-gado Sayur Segar",
            portion = "1 piring (sekitar 280g)",
            calories = 340,
            protein = 14.0,
            carbs = 32.0,
            fat = 17.0,
            fiber = 7.4,
            tip = "Kaya serat dan protein nabati dari tahu-tempe. Minta bumbu kacang secukupnya atau disajikan terpisah untuk menjaga defisit kalori. (Contoh hasil lokal — aktifkan Firebase untuk analisis foto asli dengan Gemini AI.)",
            isSample = true
        ),
        FoodAnalysisResult(
            name = "[Sampel] Kurma Ajwa & Air Kelapa Muda",
            portion = "3 butir kurma + 1 gelas (250ml)",
            calories = 115,
            protein = 2.3,
            carbs = 27.0,
            fat = 0.6,
            fiber = 2.4,
            tip = "Pilihan takjil sunnah yang sangat baik untuk memulihkan energi dan elektrolit secara lembut sebelum makan utama. (Contoh hasil lokal — aktifkan Firebase untuk analisis foto asli dengan Gemini AI.)",
            isSample = true
        )
    )

    override suspend fun analyzeFoodImage(
        imageUriString: String,
        isFastingMode: Boolean
    ): FoodAnalysisResult {
        delay(900)
        val index = if (isFastingMode && imageUriString.hashCode() % 2 == 0) {
            3
        } else {
            kotlin.math.abs(imageUriString.hashCode()) % sampleMeals.size
        }
        return sampleMeals[index]
    }
}
