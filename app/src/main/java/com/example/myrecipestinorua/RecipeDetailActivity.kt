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

// calories per portion used to estimate the nutri-score
private const val BASE_KCAL = 300
private const val RICH_INGREDIENT_KCAL = 70
private const val LIGHT_INGREDIENT_KCAL = 20
private const val MIN_KCAL = 200
private const val MAX_KCAL = 800

class RecipeDetailActivity : AppCompatActivity() {
    private val LOGTAG = RecipeDetailActivity::class.simpleName
    private lateinit var binding: ActivityRecipeDetailBinding

    private lateinit var scoreRatings: Array<String>
    private lateinit var scoreColors: Array<String>
    private lateinit var richIngredients: Array<String>
    private lateinit var lightIngredients: Array<String>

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

        scoreRatings = resources.getStringArray(R.array.nutri_score_rating)
        scoreColors = resources.getStringArray(R.array.nutri_score_colors)
        richIngredients = resources.getStringArray(R.array.rich_ingredients)
        lightIngredients = resources.getStringArray(R.array.light_ingredients)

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
                val ingredients = recipe.ingredients()
                binding.ingredients = ingredients.joinToString("\n") { (name, measure) ->
                    if (measure.isEmpty()) "• $name" else "• $measure $name"
                }

                val calories = estimateCalories(ingredients.map { it.first })
                val score = (MAX_KCAL - calories) * 100f / (MAX_KCAL - MIN_KCAL)
                binding.calories = getString(R.string.recipe_calories, calories)
                binding.scoreValue = score
                binding.scoreLabel = getRating(score, 100f)
                binding.scoreColor = getScoreColor(score, 100f)
                binding.recipe = recipe
                Log.d(LOGTAG, "Recipe: ${recipe.strMeal}, $calories kcal")
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e(LOGTAG, "Unable to load recipe detail", e)
            } finally {
                binding.loading = false
            }
        }
    }

    private fun estimateCalories(ingredients: List<String>): Int {
        var calories = BASE_KCAL
        for (ingredient in ingredients) {
            val name = " " + ingredient.lowercase()
            if (richIngredients.any { name.contains(" $it") }) {
                calories += RICH_INGREDIENT_KCAL
            } else if (lightIngredients.any { name.contains(" $it") }) {
                calories -= LIGHT_INGREDIENT_KCAL
            }
        }
        return calories.coerceIn(MIN_KCAL, MAX_KCAL)
    }

    private fun getRating(value: Float?, max: Float): String {
        val index = mapValueToIndex(value, max, scoreRatings.size)
        return scoreRatings[index]
    }

    private fun getScoreColor(value: Float?, max: Float): Int {
        val index = mapValueToIndex(value, max, scoreColors.size)
        return scoreColors[index].toInt()
    }

    private fun mapValueToIndex(value: Float?, max: Float, size: Int): Int =
        if (value != null && max > 0.0) ((size * value) / max).toInt().coerceAtMost(size - 1) else 0
}
