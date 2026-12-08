package com.example.myrecipestinorua

import com.example.myrecipestinorua.data.db.FavoriteEntity

interface OnFavoriteItemClickedListener {
    fun onFavoriteItemClicked(favorite: FavoriteEntity)
    fun onFavoriteDeleteClicked(favorite: FavoriteEntity)
}
