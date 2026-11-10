package com.example.fridge.ui.inventory

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.fridge.R
import com.example.fridge.data.model.Ingredient
import com.example.fridge.databinding.ItemIngredientBinding
import com.example.fridge.logic.ExpiryChecker

class IngredientAdapter(
    private val onClick: (Ingredient) -> Unit
) : ListAdapter<Ingredient, IngredientAdapter.VH>(DIFF) {

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Ingredient>() {
            override fun areItemsTheSame(a: Ingredient, b: Ingredient) = a.id == b.id
            override fun areContentsTheSame(a: Ingredient, b: Ingredient) = a == b
        }
    }

    inner class VH(val binding: ItemIngredientBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemIngredientBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        val ctx = holder.binding.root.context
        with(holder.binding) {
            textName.text = item.name
            textMeta.text = "${item.category} · ${formatQuantity(item.quantity)}${item.unit}"

            // 过期状态标签：文字和底色随状态变化
            val days = ExpiryChecker.daysLeft(item)
            val (label, bg) = when {
                days < 0 -> ctx.getString(R.string.status_expired, -days) to R.drawable.bg_chip_expired
                days == 0L -> ctx.getString(R.string.status_today) to R.drawable.bg_chip_soon
                days <= ExpiryChecker.SOON_DAYS ->
                    ctx.getString(R.string.status_left, days) to R.drawable.bg_chip_soon
                else -> ctx.getString(R.string.status_left, days) to R.drawable.bg_chip_fresh
            }
            textStatus.text = label
            textStatus.setBackgroundResource(bg)

            root.setOnClickListener { onClick(item) }
        }
    }

    /** 数量是整数就别显示小数点，比如 3 而不是 3.0 */
    private fun formatQuantity(q: Double): String =
        if (q % 1.0 == 0.0) q.toLong().toString() else q.toString()
}
