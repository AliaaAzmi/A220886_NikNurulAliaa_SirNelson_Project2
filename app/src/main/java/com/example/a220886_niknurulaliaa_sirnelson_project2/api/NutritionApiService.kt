package com.example.a220886_niknurulaliaa_sirnelson_project2

import android.util.Log

// ══════════════════════════════════════════════════════════════════
//  NUTRITION API SERVICE
//  Source: Open Food Facts (Search-a-licious API)
//  Uses RetrofitClient from OpenFoodFactsApi.kt
//  Free, no API key required
// ══════════════════════════════════════════════════════════════════

object NutritionApiService {

    private const val TAG = "NutritionApiService"

    suspend fun searchNutrition(query: String): List<NutritionResult> {
        return try {
            val response = RetrofitClient.api.searchProducts(query = query)
            val hits = response.hits ?: emptyList()

            Log.d(TAG, "Raw hits count: ${hits.size}")

            hits.mapNotNull { product ->
                try {
                    val name = product.productName?.trim()
                    if (name.isNullOrEmpty()) return@mapNotNull null

                    val nutriments = product.nutriments ?: return@mapNotNull null

                    // Calories per 100g — try energy-kcal first, fallback to energy (kJ -> kcal)
                    val calories: Int = when {
                        nutriments.energyKcal100g != null ->
                            nutriments.energyKcal100g.toInt()

                        nutriments.energy100g != null ->
                            (nutriments.energy100g / 4.184).toInt()

                        else -> 0
                    }

                    if (calories <= 0) return@mapNotNull null

                    NutritionResult(
                        name = name,
                        calories = calories,
                        protein = nutriments.proteins100g ?: 0.0,
                        carbs = nutriments.carbohydrates100g ?: 0.0,
                        fat = nutriments.fat100g ?: 0.0,
                        fiber = nutriments.fiber100g ?: 0.0,
                        sugar = nutriments.sugars100g ?: 0.0,
                        servingSize = 100.0,
                        serving = product.servingSize ?: "100 g",
                        category = ""
                    )
                } catch (itemError: Exception) {
                    Log.e(TAG, "Failed to parse one item: ${itemError.message}")
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "searchNutrition failed: ${e.message}", e)
            emptyList()
        }
    }
}