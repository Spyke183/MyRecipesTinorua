package com.example.myrecipestinorua.data.remote

import com.google.gson.annotations.SerializedName


data class RecipeDetailResponse (

  @SerializedName("meals" ) var meals : ArrayList<RecipeDetail> = arrayListOf()

)
