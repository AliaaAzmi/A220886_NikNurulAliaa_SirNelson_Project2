package com.example.a220886_niknurulaliaa_sirnelson_project2

// ══════════════════════════════════════════════════════════════════
//  NUTRITION RESULT (API only — not stored in Room)
//  Source: kalori-api.my
// ══════════════════════════════════════════════════════════════════

data class NutritionResult(
    val name: String,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val fiber: Double       = 0.0,
    val sugar: Double       = 0.0,
    val servingSize: Double = 100.0,
    val serving: String     = "1 serving",
    val category: String    = ""
)