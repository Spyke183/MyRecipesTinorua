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
import com.example.myrecipestinorua.databinding.ActivitySearchBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class SearchActivity : AppCompatActivity() {
    private val LOGTAG = SearchActivity::class.simpleName

    private lateinit var binding: ActivitySearchBinding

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

        binding.searchBt.setOnClickListener {
            searchRecipes(binding.searchEt.text.toString().trim())
        }
    }

    private fun searchRecipes(name: String) {
        if (name.isEmpty()) return
        val api = RetrofitClient.create(IMealDbApi::class.java)
        lifecycleScope.launch {
            try {
                val response = api.searchRecipes(name)
                val results = response.meals ?: arrayListOf()
                Log.d(LOGTAG, "Results for $name: ${results.size}")
                for (recipe in results) {
                    Log.d(LOGTAG, recipe.strMeal)
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e(LOGTAG, "Unable to search recipes", e)
            }
        }
    }
}
