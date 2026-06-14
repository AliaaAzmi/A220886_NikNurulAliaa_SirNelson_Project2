package com.example.a220886_niknurulaliaa_sirnelson_project2

// ══════════════════════════════════════════════════════════════════
//  SETUP DATA CLASS
// ══════════════════════════════════════════════════════════════════

data class SetupData(
    val userName: String = "",
    val gender: String = "",
    val age: Int = 0,
    val weight: Float = 0f,            // kg
    val height: Float = 0f,            // cm
    val activityLevel: String = "",
    val weightGoal: String = ""
)

