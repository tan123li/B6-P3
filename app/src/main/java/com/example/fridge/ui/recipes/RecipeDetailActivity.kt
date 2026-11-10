package com.example.fridge.ui.recipes

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.activity.viewModels
import com.example.fridge.FridgeApp
import com.example.fridge.R
import com.example.fridge.data.model.Recipe
import com.example.fridge.databinding.ActivityRecipeDetailBinding
import com.example.fridge.logic.ExpiryChecker
import com.example.fridge.logic.ExpiryStatus
import com.example.fridge.ui.FridgeViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class RecipeDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "extra_recipe_id"
    }

    private lateinit var binding: ActivityRecipeDetailBinding
    private val viewModel: FridgeViewModel by viewModels()
    private var currentRecipe: Recipe? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecipeDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val id = intent.getLongExtra(EXTRA_ID, -1)
        if (id == -1L) {
            finish()
            return
        }
        loadRecipe(id)

        binding.btnEaten.setOnClickListener {
            currentRecipe?.let { recipe ->
                viewModel.logEaten(recipe)
                Snackbar.make(binding.root, R.string.eaten_logged, Snackbar.LENGTH_SHORT).show()
            }
        }

        binding.btnEdit.setOnClickListener {
            currentRecipe?.let { recipe ->
                startActivity(
                    Intent(this, RecipeEditActivity::class.java)
                        .putExtra(RecipeEditActivity.EXTRA_ID, recipe.id)
                )
            }
        }

        binding.btnDelete.setOnClickListener {
            currentRecipe?.let { recipe ->
                AlertDialog.Builder(this)
                    .setTitle(R.string.recipe_delete_confirm_title)
                    .setMessage(getString(R.string.recipe_delete_confirm_msg, recipe.name))
                    .setPositiveButton(R.string.confirm) { _, _ ->
                        viewModel.deleteRecipe(recipe.id)
                        finish()
                    }
                    .setNegativeButton(R.string.cancel, null)
                    .show()
            }
        }
    }

    private fun loadRecipe(id: Long) {
        lifecycleScope.launch {
            val repo = (application as FridgeApp).repository
            val recipe = repo.getRecipe(id) ?: run {
                finish()
                return@launch
            }
            currentRecipe = recipe
            title = recipe.name

            // 对照库存，标出哪些食材有 / 缺（过期食材算没有）
            val stockNames = repo.getIngredients()
                .filter { ExpiryChecker.status(it) != ExpiryStatus.EXPIRED }
                .map { it.name.trim() }
                .toSet()
            bind(recipe, stockNames)
        }
    }

    private fun bind(recipe: Recipe, stockNames: Set<String>) {
        binding.textDesc.text = recipe.desc
        binding.textMeta.text = getString(
            R.string.recipe_meta,
            recipe.ingredientList().size,
            recipe.cookMinutes
        )

        val lines = recipe.ingredientList().joinToString("\n") { name ->
            if (name in stockNames) {
                getString(R.string.recipe_have_prefix) + name
            } else {
                getString(R.string.recipe_missing_prefix) + name
            }
        }
        binding.textIngredients.text = lines
        binding.textSteps.text = recipe.steps
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    override fun onResume() {
        super.onResume()
        // 从编辑页返回时刷新数据
        currentRecipe?.let { loadRecipe(it.id) }
    }
}
