package com.example.myrecipestinorua.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_table")
data class FavoriteEntity(
    @PrimaryKey
    @ColumnInfo(name = "recipe_id")
    val recipeId: String,
    @ColumnInfo(name = "recipe_name")
    val recipeName: String,
    @ColumnInfo(name = "recipe_thumb")
    val recipeThumb: String,
    @ColumnInfo(name = "added_at")
    val addedAt: Long,
)
