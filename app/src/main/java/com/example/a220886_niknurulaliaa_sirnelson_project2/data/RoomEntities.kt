package com.example.a220886_niknurulaliaa_sirnelson_project2

import androidx.room.Entity
import androidx.room.PrimaryKey

// ══════════════════════════════════════════════════════════════════
//  ROOM ENTITIES
// ══════════════════════════════════════════════════════════════════

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val userName: String = "",
    val gender: String = "",
    val age: Int = 0,
    val weight: Float = 0f,
    val height: Float = 0f,
    val activityLevel: String = "",
    val weightGoal: String = "",
    val calorieGoal: Int = 2000,
    val stepGoal: Int = 10000
)

@Entity(tableName = "food_log")
data class FoodEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String = "",
    val calories: Int = 0,
    val mealType: String = ""
)