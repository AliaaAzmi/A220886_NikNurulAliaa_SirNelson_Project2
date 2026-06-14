package com.example.a220886_niknurulaliaa_sirnelson_project2

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ══════════════════════════════════════════════════════════════════
//  FOOD DAO
// ══════════════════════════════════════════════════════════════════

@Dao
interface FoodDao {

    @Query("SELECT * FROM food_log ORDER BY id DESC")
    fun getAllFoods(): Flow<List<FoodEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFood(food: FoodEntity)

    @Delete
    suspend fun deleteFood(food: FoodEntity)

    @Query("DELETE FROM food_log")
    suspend fun deleteAllFoods()
}

// ══════════════════════════════════════════════════════════════════
//  USER PROFILE DAO
// ══════════════════════════════════════════════════════════════════

@Dao
interface UserProfileDao {

    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: UserProfileEntity)
}