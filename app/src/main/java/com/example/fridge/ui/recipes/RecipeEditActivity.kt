package com.example.fridge.ui.recipes

import android.content.Context
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fridge.FridgeApp
import com.example.fridge.R
import com.example.fridge.data.model.MealType
import com.example.fridge.data.model.Recipe
import com.example.fridge.databinding.ActivityRecipeEditBinding
import com.example.fridge.ui.FridgeViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class RecipeEditActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "extra_recipe_edit_id"
    }

    private lateinit var binding: ActivityRecipeEditBinding
    private val viewModel: FridgeViewModel by viewModels()

    private var editingId: Long = 0  // 0 表示新增

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecipeEditBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupMealTypeSpinner()

        editingId = intent.getLongExtra(EXTRA_ID, 0)
        if (editingId != 0L) {
            title = getString(R.string.recipe_edit_title_edit)
            loadExisting(editingId)
            binding.btnSave.text = getString(R.string.save)
        } else {
            title = getString(R.string.recipe_edit_title_add)
        }

        binding.btnSave.setOnClickListener {
            hideKeyboard()
            save()
        }
    }

    override fun onResume() {
        super.onResume()
        // 进入页面自动聚焦第一个输入框 + 弹键盘
        runCatching {
            binding.inputName.requestFocus()
            binding.inputName.postDelayed({
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showSoftInput(binding.inputName, InputMethodManager.SHOW_IMPLICIT)
            }, 100)
        }
    }

    private fun hideKeyboard() {
        runCatching {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            currentFocus?.let { imm.hideSoftInputFromWindow(it.windowToken, 0) }
        }
    }

    private fun setupMealTypeSpinner() {
        val labels = listOf("早餐", "午餐", "晚餐", "全天")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, labels)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerMealType.adapter = adapter
        binding.spinnerMealType.setSelection(1)  // 默认午餐
    }

    private fun loadExisting(id: Long) {
        lifecycleScope.launch {
            val repo = (application as FridgeApp).repository
            repo.getRecipe(id)?.let { recipe ->
                binding.inputName.setText(recipe.name)
                binding.inputDesc.setText(recipe.desc)
                // 把顿号/逗号统一成顿号展示
                val ings = recipe.ingredientList().joinToString("、")
                binding.inputIngredients.setText(ings)
                binding.inputSteps.setText(recipe.steps)
                binding.inputCookTime.setText(recipe.cookMinutes.toString())

                val index = when (recipe.mealTypeEnum()) {
                    MealType.BREAKFAST -> 0
                    MealType.LUNCH -> 1
                    MealType.DINNER -> 2
                    MealType.ANY -> 3
                }
                binding.spinnerMealType.setSelection(index)
            }
        }
    }

    private fun save() {
        val name = binding.inputName.text.toString().trim()
        if (name.isEmpty()) {
            binding.inputName.error = getString(R.string.error_name_required)
            return
        }

        val desc = binding.inputDesc.text.toString().trim()
        // 把用户输入的顿号或逗号都统一成顿号存
        val ingredientsRaw = binding.inputIngredients.text.toString().trim()
            .replace('，', '、').replace(',', '、')
        val ingredients = if (ingredientsRaw.isNotEmpty()) ingredientsRaw else "水"

        val steps = binding.inputSteps.text.toString().trim()
        val cookMinutes = binding.inputCookTime.text.toString().toIntOrNull() ?: 15

        val mealType = when (binding.spinnerMealType.selectedItemPosition) {
            0 -> MealType.BREAKFAST
            1 -> MealType.LUNCH
            2 -> MealType.DINNER
            else -> MealType.ANY
        }

        val recipe = Recipe(
            id = editingId,
            name = name,
            desc = desc,
            steps = steps,
            requiredIngredients = ingredients,
            cookMinutes = cookMinutes,
            mealType = mealType.name
        )
        viewModel.saveRecipe(recipe)
        Snackbar.make(binding.root, "已保存", Snackbar.LENGTH_SHORT).show()
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
