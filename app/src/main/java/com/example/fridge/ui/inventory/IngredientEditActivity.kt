package com.example.fridge.ui.inventory

import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fridge.FridgeApp
import com.example.fridge.R
import com.example.fridge.data.model.Ingredient
import com.example.fridge.databinding.ActivityIngredientEditBinding
import com.example.fridge.ui.FridgeViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class IngredientEditActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "extra_ingredient_id"
    }

    private lateinit var binding: ActivityIngredientEditBinding
    private val viewModel: FridgeViewModel by viewModels()

    private var editingId: Long = 0   // 0 表示新增
    private var expiryDate: LocalDate = LocalDate.now().plusDays(7)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIngredientEditBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupCategorySpinner()
        setupDatePicker()

        editingId = intent.getLongExtra(EXTRA_ID, 0)
        if (editingId != 0L) {
            title = getString(R.string.edit_title_edit)
            loadExisting(editingId)
        } else {
            title = getString(R.string.edit_title_add)
        }
        updateDateLabel()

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

    private fun setupCategorySpinner() {
        val adapter = ArrayAdapter.createFromResource(
            this, R.array.categories, android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter
    }

    private fun setupDatePicker() {
        binding.btnPickDate.setOnClickListener {
            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    // DatePicker 的月份从 0 开始，LocalDate 从 1 开始
                    expiryDate = LocalDate.of(year, month + 1, dayOfMonth)
                    updateDateLabel()
                },
                expiryDate.year,
                expiryDate.monthValue - 1,
                expiryDate.dayOfMonth
            ).show()
        }
    }

    private fun updateDateLabel() {
        binding.textExpiry.text =
            getString(R.string.label_expiry) + "：" +
                expiryDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
    }

    private fun loadExisting(id: Long) {
        lifecycleScope.launch {
            val repo = (application as FridgeApp).repository
            repo.getIngredient(id)?.let { item ->
                binding.inputName.setText(item.name)
                binding.inputQuantity.setText(
                    if (item.quantity % 1.0 == 0.0) item.quantity.toLong().toString()
                    else item.quantity.toString()
                )
                binding.inputUnit.setText(item.unit)
                expiryDate = item.expiryDate
                updateDateLabel()

                val categories = resources.getStringArray(R.array.categories)
                val index = categories.indexOf(item.category)
                if (index >= 0) binding.spinnerCategory.setSelection(index)
            }
        }
    }

    private fun save() {
        val name = binding.inputName.text.toString().trim()
        if (name.isEmpty()) {
            binding.inputName.error = getString(R.string.error_name_required)
            return
        }
        val quantity = binding.inputQuantity.text.toString().toDoubleOrNull() ?: 1.0
        val unit = binding.inputUnit.text.toString().trim().ifEmpty { "个" }
        val category = binding.spinnerCategory.selectedItem.toString()

        val ingredient = Ingredient(
            id = editingId,
            name = name,
            category = category,
            quantity = quantity,
            unit = unit,
            expiryEpochDay = expiryDate.toEpochDay()
        )
        viewModel.saveIngredient(ingredient)
        Snackbar.make(binding.root, "已保存", Snackbar.LENGTH_SHORT).show()
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
