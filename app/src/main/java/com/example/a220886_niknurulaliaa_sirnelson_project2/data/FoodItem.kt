package com.example.a220886_niknurulaliaa_sirnelson_project2

// ══════════════════════════════════════════════════════════════════
//  FOOD ITEM (UI model only — NOT a Room entity)
//  Room entity is FoodEntity in RoomEntities.kt
// ══════════════════════════════════════════════════════════════════

data class FoodItem(
    val id: Int = 0,
    val name: String = "",
    val calories: Int = 0,
    val mealType: String = ""          // Breakfast / Lunch / Dinner
)