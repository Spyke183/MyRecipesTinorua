package com.example.myrecipestinorua

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.myrecipestinorua.data.db.FavoriteDao
import com.example.myrecipestinorua.data.db.FavoriteEntity
import kotlinx.coroutines.launch

class FavoriteViewModel(private val favoriteDao: FavoriteDao) : ViewModel() {

    val favorites: LiveData<List<FavoriteEntity>> = favoriteDao.getAllFavorites().asLiveData()

    fun getFavorite(recipeId: String): LiveData<FavoriteEntity?> = favoriteDao.getFavorite(recipeId).asLiveData()

    class FavoriteViewModelFactory(private val favoriteDao: FavoriteDao) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(FavoriteViewModel::class.java)) {
                "Unknown ViewModel class ${modelClass.name}"
            }
            return FavoriteViewModel(favoriteDao) as T
        }
    }

    fun save(favoriteEntity: FavoriteEntity) = viewModelScope.launch {
        favoriteDao.upsert(favoriteEntity)
    }

    fun delete(favoriteEntity: FavoriteEntity) = viewModelScope.launch {
        favoriteDao.delete(favoriteEntity)
    }
}
