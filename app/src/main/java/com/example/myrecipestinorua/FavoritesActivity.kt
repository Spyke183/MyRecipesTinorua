package com.example.myrecipestinorua

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myrecipestinorua.data.db.FavoriteEntity
import com.example.myrecipestinorua.databinding.ActivityFavoritesBinding

class FavoritesActivity : AppCompatActivity(), OnFavoriteItemClickedListener {
    private val LOGTAG = FavoritesActivity::class.simpleName

    private lateinit var binding: ActivityFavoritesBinding
    private lateinit var favoriteAdapter: FavoriteAdapter
    private var favorites = arrayListOf<FavoriteEntity>()

    private val viewModel by viewModels<FavoriteViewModel> {
        FavoriteViewModel.FavoriteViewModelFactory(
            (application as MyRecipesApplication).database.favoriteDao()
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Init data binding
        binding = DataBindingUtil.setContentView<ActivityFavoritesBinding>(this, R.layout.activity_favorites)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Init recycler view
        binding.favoritesRv.setHasFixedSize(true)
        binding.favoritesRv.layoutManager = LinearLayoutManager(this)
        favoriteAdapter = FavoriteAdapter(favorites)
        favoriteAdapter.setFavoriteItemClickedListener(this)
        binding.favoritesRv.adapter = favoriteAdapter

        // Favorites of the local database, the most recent first
        viewModel.favorites.observe(this) { list ->
            favorites.clear()
            favorites.addAll(list)
            favoriteAdapter.notifyDataSetChanged()
            binding.empty = list.isEmpty()
            Log.d(LOGTAG, "Favorites: ${list.size}")
        }
    }

    override fun onFavoriteItemClicked(favorite: FavoriteEntity) {
        Log.d(LOGTAG, "${favorite.recipeName} clicked !")
        startActivity(
            Intent(
                this,
                RecipeDetailActivity::class.java
            ).putExtra(RECIPE_ID_EXTRA_KEY, favorite.recipeId)
        )
    }

    // the favorite is removed only after confirmation
    override fun onFavoriteDeleteClicked(favorite: FavoriteEntity) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_favorite_title)
            .setMessage(getString(R.string.delete_favorite_message, favorite.recipeName))
            .setNegativeButton(R.string.delete_favorite_cancel, null)
            .setPositiveButton(R.string.delete_favorite_confirm) { _, _ ->
                viewModel.delete(favorite)
            }
            .show()
    }
}
