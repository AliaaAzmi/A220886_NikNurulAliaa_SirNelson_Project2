package com.example.a220886_niknurulaliaa_sirnelson_project2

// ══════════════════════════════════════════════════════════════════
//  USER PROFILE (UI model only — NOT a Room entity)
//  Room entity is UserProfileEntity in RoomEntities.kt
// ══════════════════════════════════════════════════════════════════

data class UserProfile(
    val id: Int = 1,
    val userName: String = "",
    val gender: String = "",
    val age: Int = 0,
    val weight: Float = 0f,            // kg
    val height: Float = 0f,            // cm
    val activityLevel: String = "",
    val weightGoal: String = "",
    val calorieGoal: Int = 2000,
    val stepGoal: Int = 10000
)