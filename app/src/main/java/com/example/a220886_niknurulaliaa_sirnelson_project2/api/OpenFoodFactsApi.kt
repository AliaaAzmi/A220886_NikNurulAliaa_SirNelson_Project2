package com.example.a220886_niknurulaliaa_sirnelson_project2

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// ══════════════════════════════════════════════════════════════════
//  OPEN FOOD FACTS — Search-a-licious API (Retrofit)
//  No registration • No API key
//  Docs: https://search.openfoodfacts.org
// ══════════════════════════════════════════════════════════════════

interface OpenFoodFactsApi {
    @GET("search")
    suspend fun searchProducts(
        @Query("q")         query: String,
        @Query("page_size") pageSize: Int = 15,
        @Query("fields")    fields: String = "product_name,nutriments,serving_size"
    ): SearchResponse
}

// ── Response Models ──────────────────────────────────────────────
data class SearchResponse(
    @SerializedName("hits") val hits: List<FoodProduct>?
)

data class FoodProduct(
    @SerializedName("product_name") val productName: String?,
    @SerializedName("serving_size") val servingSize: String?,
    @SerializedName("nutriments")   val nutriments: Nutriments?
)

data class Nutriments(
    @SerializedName("energy-kcal_100g")   val energyKcal100g:   Double?,
    @SerializedName("energy_100g")        val energy100g:       Double?,
    @SerializedName("proteins_100g")      val proteins100g:     Double?,
    @SerializedName("carbohydrates_100g") val carbohydrates100g: Double?,
    @SerializedName("fat_100g")           val fat100g:          Double?,
    @SerializedName("fiber_100g")         val fiber100g:        Double?,
    @SerializedName("sugars_100g")        val sugars100g:       Double?
)

// ── Retrofit Client ──────────────────────────────────────────────
object RetrofitClient {
    private const val BASE_URL = "https://search.openfoodfacts.org/"

    val api: OpenFoodFactsApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenFoodFactsApi::class.java)
    }
}