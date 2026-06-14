package com.example.a220886_niknurulaliaa_sirnelson_project2.data

import android.util.Log
import com.example.a220886_niknurulaliaa_sirnelson_project2.FoodItem
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

// ══════════════════════════════════════════════════════════════════
//  FIRESTORE — Cloud sync for food log
//  Collection: "food_log"
// ══════════════════════════════════════════════════════════════════

object FireStore {

    private const val TAG = "FireStore"
    private val db = FirebaseFirestore.getInstance()
    private const val COLLECTION_FOOD = "food_log"

    /**
     * Save a food entry to Firestore.
     * Call this alongside Room insert so data is synced to cloud.
     */
    suspend fun addFood(food: FoodItem) {
        try {
            val data = hashMapOf(
                "name" to food.name,
                "calories" to food.calories,
                "mealType" to food.mealType,
                "timestamp" to System.currentTimeMillis()
            )
            db.collection(COLLECTION_FOOD)
                .add(data)
                .await()
            Log.d(TAG, "Food synced to Firestore: ${food.name}")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sync food to Firestore: ${e.message}", e)
        }
    }

    /**
     * Fetch all food entries from Firestore.
     * Useful for verifying data or for a "cloud history" screen.
     */
    suspend fun getAllFoods(): List<FoodItem> {
        return try {
            val snapshot = db.collection(COLLECTION_FOOD).get().await()
            snapshot.documents.mapNotNull { doc ->
                val name = doc.getString("name") ?: return@mapNotNull null
                val calories = doc.getLong("calories")?.toInt() ?: 0
                val mealType = doc.getString("mealType") ?: ""
                FoodItem(name = name, calories = calories, mealType = mealType)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch foods from Firestore: ${e.message}", e)
            emptyList()
        }
    }
}