package com.example.myrecipestinorua

import android.app.Application
import com.example.myrecipestinorua.data.db.MyRecipesDataBase

class MyRecipesApplication : Application() {
    // the database is created the first time it is used
    val database by lazy {
        MyRecipesDataBase.getInstance(this)
    }
}
