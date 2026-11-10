package com.example.fridge.ui.inventory

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fridge.FridgeApp
import com.example.fridge.R
import com.example.fridge.data.model.Ingredient
import com.example.fridge.databinding.ActivityIngredientDetailBinding
import com.example.fridge.logic.ExpiryChecker
import com.example.fridge.ui.FridgeViewModel
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

class IngredientDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "extra_ingredient_id"
    }

    private lateinit var binding: ActivityIngredientDetailBinding
    private val viewModel: FridgeViewModel by viewModels()

    private var ingredient: Ingredient? = null
    private var ingredientId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIngredientDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        ingredientId = intent.getLongExtra(EXTRA_ID, -1)
        if (ingredientId == -1L) {
            finish()
            return
        }

        binding.btnEdit.setOnClickListener {
            startActivity(
                Intent(this, IngredientEditActivity::class.java)
                    .putExtra(IngredientEditActivity.EXTRA_ID, ingredientId)
            )
        }
        binding.btnDelete.setOnClickListener { confirmDelete() }
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        lifecycleScope.launch {
            val repo = (application as FridgeApp).repository
            val item = repo.getIngredient(ingredientId)
            if (item == null) {
                finish()
                return@launch
            }
            ingredient = item
            bind(item)
        }
    }

    private fun bind(item: Ingredient) {
        title = item.name
        binding.textName.text = item.name
        binding.textCategory.text = "分类：${item.category}"
        binding.textQuantity.text = "数量：${formatQuantity(item.quantity)}${item.unit}"
        binding.textExpiry.text =
            "到期日期：${item.expiryDate.format(DateTimeFormatter.ISO_LOCAL_DATE)}"

        val days = ExpiryChecker.daysLeft(item)
        val (label, colorRes) = when {
            days < 0 -> getString(R.string.status_expired, -days) to R.color.status_expired
            days == 0L -> getString(R.string.status_today) to R.color.status_soon
            days <= ExpiryChecker.SOON_DAYS ->
                getString(R.string.status_left, days) to R.color.status_soon
            else -> getString(R.string.status_left, days) to R.color.status_fresh
        }
        binding.textStatus.text = label
        binding.textStatus.setTextColor(getColor(colorRes))
    }

    private fun confirmDelete() {
        val item = ingredient ?: return
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_confirm_title)
            .setMessage(getString(R.string.delete_confirm_msg, item.name))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.confirm) { _, _ ->
                viewModel.deleteIngredient(item.id)
                finish()
            }
            .show()
    }

    private fun formatQuantity(q: Double): String =
        if (q % 1.0 == 0.0) q.toLong().toString() else q.toString()

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
