package com.example.myrecipestinorua

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.inputmethod.InputMethodManager
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myrecipestinorua.data.remote.IMealDbApi
import com.example.myrecipestinorua.data.remote.Recipe
import com.example.myrecipestinorua.data.remote.RetrofitClient
import com.example.myrecipestinorua.databinding.ActivitySearchBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class SearchActivity : AppCompatActivity(), OnRecipeItemClickedListener {
    private val LOGTAG = SearchActivity::class.simpleName

    private lateinit var binding: ActivitySearchBinding
    private lateinit var recipeAdapter: RecipeAdapter
    private var recipes = arrayListOf<Recipe>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Init data binding
        binding = DataBindingUtil.setContentView<ActivitySearchBinding>(this, R.layout.activity_search)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Init recycler view
        binding.resultsRv.setHasFixedSize(true)
        binding.resultsRv.layoutManager = LinearLayoutManager(this)
        recipeAdapter = RecipeAdapter(recipes)
        recipeAdapter.setRecipeItemClickedListener(this)
        binding.resultsRv.adapter = recipeAdapter

        binding.searchBt.setOnClickListener {
            searchRecipes(binding.searchEt.text.toString().trim())
        }
    }

    private fun searchRecipes(name: String) {
        if (name.isEmpty()) return
        // hide the keyboard so that the results can be seen
        val inputMethodManager = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.hideSoftInputFromWindow(binding.searchEt.windowToken, 0)

        val api = RetrofitClient.create(IMealDbApi::class.java)
        lifecycleScope.launch {
            binding.loading = true
            binding.noResult = false
            try {
                val response = api.searchRecipes(name)
                val results = response.meals ?: arrayListOf()
                recipes.clear()
                recipes.addAll(results)
                recipeAdapter.notifyDataSetChanged()
                binding.query = name
                binding.noResult = results.isEmpty()
                Log.d(LOGTAG, "Results for $name: ${results.size}")
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e(LOGTAG, "Unable to search recipes", e)
            } finally {
                binding.loading = false
            }
        }
    }

    override fun onRecipeItemClicked(recipe: Recipe) {
        Log.d(LOGTAG, "${recipe.strMeal} clicked !")
        startActivity(
            Intent(
                this,
                RecipeDetailActivity::class.java
            ).putExtra(RECIPE_ID_EXTRA_KEY, recipe.idMeal)
        )
    }
}
