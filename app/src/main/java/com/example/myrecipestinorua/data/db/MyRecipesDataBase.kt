package com.example.myrecipestinorua.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [FavoriteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MyRecipesDataBase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        private const val DB_NAME = "myrecipes.db"

        @Volatile
        private var instance: MyRecipesDataBase? = null

        fun getInstance(context: Context) =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MyRecipesDataBase::class.java,
                    DB_NAME
                ).build().also {
                    instance = it
                }
            }
    }
}
