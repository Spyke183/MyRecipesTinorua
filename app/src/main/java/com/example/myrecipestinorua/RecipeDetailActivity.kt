package com.example.myrecipestinorua

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import com.example.myrecipestinorua.data.remote.IMealDbApi
import com.example.myrecipestinorua.data.remote.RetrofitClient
import com.example.myrecipestinorua.databinding.ActivityRecipeDetailBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

const val RECIPE_ID_EXTRA_KEY = "recipe_id_extra_key"

class RecipeDetailActivity : AppCompatActivity() {
    private val LOGTAG = RecipeDetailActivity::class.simpleName
    private lateinit var binding: ActivityRecipeDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Init data binding
        binding = DataBindingUtil.setContentView<ActivityRecipeDetailBinding>(this, R.layout.activity_recipe_detail)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Retrieve activity extras
        val recipeId = intent.extras?.getString(RECIPE_ID_EXTRA_KEY) ?: ""
        Log.d(LOGTAG, "recipe id = $recipeId")

        loadRecipeDetail(recipeId)
    }

    private fun loadRecipeDetail(recipeId: String) {
        val api = RetrofitClient.create(IMealDbApi::class.java)
        lifecycleScope.launch {
            binding.loading = true
            try {
                val response = api.getRecipeDetail(recipeId)
                val recipe = response.meals[0]
                setTitle(recipe.strMeal)
                binding.ingredients = recipe.ingredients().joinToString("\n") { (name, measure) ->
                    if (measure.isEmpty()) "• $name" else "• $measure $name"
                }
                binding.recipe = recipe
                Log.d(LOGTAG, "Recipe: ${recipe.strMeal}")
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e(LOGTAG, "Unable to load recipe detail", e)
            } finally {
                binding.loading = false
            }
        }
    }
}
