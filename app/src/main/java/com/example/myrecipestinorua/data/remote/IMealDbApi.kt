package com.example.myrecipestinorua.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

// https://www.themealdb.com/api/json/v1/1/categories.php
// https://www.themealdb.com/api/json/v1/1/filter.php?c=Seafood
// https://www.themealdb.com/api/json/v1/1/lookup.php?i=52772
// https://www.themealdb.com/api/json/v1/1/search.php?s=Arrabiata

interface IMealDbApi {
    @GET("categories.php")
    suspend fun getCategories() : CategoriesResponse

    @GET("filter.php")
    suspend fun getRecipesByCategory(@Query("c") category: String) : RecipesResponse

    @GET("lookup.php")
    suspend fun getRecipeDetail(@Query("i") id: String) : RecipeDetailResponse

    @GET("search.php")
    suspend fun searchRecipes(@Query("s") name: String) : RecipesResponse
}
