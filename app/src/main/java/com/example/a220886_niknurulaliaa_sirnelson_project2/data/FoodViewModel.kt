package com.example.a220886_niknurulaliaa_sirnelson_project2

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a220886_niknurulaliaa_sirnelson_project2.data.FireStore
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class SwiftBiteViewModel(application: Application) : AndroidViewModel(application) {

    // ── Room Database ─────────────────────────────────────────────────────
    private val db = AppDatabase.getInstance(application)
    private val foodDao = db.foodDao()
    private val profileDao = db.userProfileDao()

    // ── Food Log (from Room) ──────────────────────────────────────────────
    var foodLog = mutableStateListOf<FoodItem>()
        private set

    // ── Setup ─────────────────────────────────────────────────────────────
    var isProfileSetup by mutableStateOf(false)
    var userName by mutableStateOf("")
    var gender by mutableStateOf("")
    var age by mutableStateOf(0)
    var weight by mutableStateOf(0f)
    var height by mutableStateOf(0f)
    var activityLevel by mutableStateOf("")
    var weightGoal by mutableStateOf("")
    var calorieGoal by mutableStateOf(2000)
    val waterGoal = "8 glasses"

    // ── 1. Motivational Quotes ────────────────────────────────────────────
    private val quoteList = listOf(
        "\"Your health is an investment, not an expense.\"",
        "\"Take care of your body. It's the only place you have to live.\"",
        "\"Small steps every day lead to big results.\"",
        "\"Eat well, live well, be well.\"",
        "\"A healthy outside starts from the inside.\"",
        "\"You don't have to be great to start, but you have to start to be great.\"",
        "\"Every bite counts. Make it worth it.\"",
        "\"Discipline is choosing between what you want now and what you want most.\""
    )
    val dailyQuote: String = quoteList.random()

    // ── 2. Dark Mode ──────────────────────────────────────────────────────
    var isDarkMode by mutableStateOf(false)

    // ── 3. Water Intake ───────────────────────────────────────────────────
    var waterIntake by mutableStateOf(0)
    val waterGoalCount = 8

    fun addWater() { if (waterIntake < waterGoalCount) waterIntake++ }
    fun removeWater() { if (waterIntake > 0) waterIntake-- }

    // ── 4. Step Tracker ───────────────────────────────────────────────────
    var stepCount by mutableStateOf(0)
        private set
    var stepGoalCount by mutableStateOf(10000)
        private set

    fun setStepGoal(goal: Int) { if (goal > 0) stepGoalCount = goal }
    fun addStep() { stepCount++ }
    fun resetSteps() { stepCount = 0 }

    fun getStepProgressPercent(): Float =
        (stepCount.toFloat() / stepGoalCount).coerceIn(0f, 1f)

    fun getCaloriesBurnedFromSteps(): Int {
        if (weight == 0f) return 0
        val minutes = stepCount / 100f
        val hours = minutes / 60f
        return (3.5f * weight * hours).toInt()
    }

    fun getNetCalories(): Int = getTotalCalories() - getCaloriesBurnedFromSteps()

    // ── 5. Web API State ──────────────────────────────────────────────────
    var apiSearchResults by mutableStateOf<List<NutritionResult>>(emptyList())
        private set
    var isApiLoading by mutableStateOf(false)
        private set
    var apiError by mutableStateOf<String?>(null)
        private set

    fun searchFoodNutrition(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            isApiLoading = true
            apiError = null
            apiSearchResults = emptyList()
            val results = NutritionApiService.searchNutrition(query)
            if (results.isEmpty()) {
                apiError = "No results found for \"$query\". Try another name."
            } else {
                apiSearchResults = results
            }
            isApiLoading = false
        }
    }

    fun clearApiResults() {
        apiSearchResults = emptyList()
        apiError = null
    }

    // ── Room: Load food log on init ───────────────────────────────────────
    init {
        viewModelScope.launch {
            foodDao.getAllFoods().collectLatest { entities ->
                foodLog.clear()
                foodLog.addAll(entities.map {
                    FoodItem(id = it.id, name = it.name, calories = it.calories, mealType = it.mealType)
                })
            }
        }
        viewModelScope.launch {
            profileDao.getProfile().collectLatest { profile ->
                if (profile != null) {
                    userName = profile.userName
                    gender = profile.gender
                    age = profile.age
                    weight = profile.weight
                    height = profile.height
                    activityLevel = profile.activityLevel
                    weightGoal = profile.weightGoal
                    calorieGoal = profile.calorieGoal
                    stepGoalCount = profile.stepGoal
                    isProfileSetup = true
                }
            }
        }
    }

    // ── Room: Save profile ────────────────────────────────────────────────
    fun saveProfile() {
        viewModelScope.launch {
            profileDao.saveProfile(
                UserProfileEntity(
                    userName = userName,
                    gender = gender,
                    age = age,
                    weight = weight,
                    height = height,
                    activityLevel = activityLevel,
                    weightGoal = weightGoal,
                    calorieGoal = calorieGoal,
                    stepGoal = stepGoalCount
                )
            )
            isProfileSetup = true
        }
    }

    // ── Room: Add food ────────────────────────────────────────────────────
    fun addFood(name: String, calories: Int, mealType: String) {
        viewModelScope.launch {
            foodDao.insertFood(FoodEntity(name = name, calories = calories, mealType = mealType))
            // ✅ Sync to Firestore (cloud backup)
            FireStore.addFood(FoodItem(name = name, calories = calories, mealType = mealType))
        }
    }

    // ── Room: Delete food ─────────────────────────────────────────────────
    fun deleteFood(food: FoodItem) {
        viewModelScope.launch {
            foodDao.deleteFood(FoodEntity(id = food.id, name = food.name, calories = food.calories, mealType = food.mealType))
        }
    }

    // ── Calorie Calculation (Mifflin-St Jeor) ────────────────────────────
    fun calculateCalorieGoal() {
        val bmr = if (gender == "Female") {
            (10 * weight) + (6.25f * height) - (5 * age) - 161
        } else {
            (10 * weight) + (6.25f * height) - (5 * age) + 5
        }
        val activityMultiplier = when (activityLevel) {
            "Sedentary"         -> 1.2f
            "Lightly Active"    -> 1.375f
            "Moderately Active" -> 1.55f
            "Very Active"       -> 1.725f
            else                -> 1.2f
        }
        val maintenance = bmr * activityMultiplier
        val finalCalories = when (weightGoal) {
            "Lose Weight"     -> maintenance - 500
            "Maintain Weight" -> maintenance
            "Gain Weight"     -> maintenance + 500
            else              -> maintenance
        }
        calorieGoal = finalCalories.roundToInt().coerceAtLeast(1200)
    }

    // ── Macro Calculation ─────────────────────────────────────────────────
    fun getProteinGrams(): Int {
        val pct = when (weightGoal) { "Lose Weight" -> 0.35f; "Gain Weight" -> 0.30f; else -> 0.25f }
        return ((calorieGoal * pct) / 4).roundToInt()
    }
    fun getCarbsGrams(): Int {
        val pct = when (weightGoal) { "Lose Weight" -> 0.35f; else -> 0.50f }
        return ((calorieGoal * pct) / 4).roundToInt()
    }
    fun getFatGrams(): Int {
        val pct = when (weightGoal) { "Lose Weight" -> 0.30f; "Gain Weight" -> 0.20f; else -> 0.25f }
        return ((calorieGoal * pct) / 9).roundToInt()
    }

    // ── BMI ───────────────────────────────────────────────────────────────
    fun getBMI(): Float {
        if (height == 0f) return 0f
        val h = height / 100f
        return weight / (h * h)
    }
    fun getBMIStatus(): String = when {
        getBMI() < 18.5f -> "Underweight"
        getBMI() < 25.0f -> "Normal ✅"
        getBMI() < 30.0f -> "Overweight"
        else             -> "Obese"
    }

    // ── Food Log Helpers ──────────────────────────────────────────────────
    fun getTotalCalories(): Int = foodLog.sumOf { it.calories }
    fun getTotalFoodCount(): Int = foodLog.size
    fun getFoodCountByMeal(mealType: String): Int = foodLog.count { it.mealType == mealType }
}