package com.example.fridge.ui.recipes

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.fridge.R
import com.example.fridge.data.model.Recipe
import com.example.fridge.databinding.ItemRecipeBinding

class RecipeAdapter(
    private val onClick: (Recipe) -> Unit,
    private val onLongClick: (Recipe) -> Unit = {}
) : ListAdapter<Recipe, RecipeAdapter.VH>(DIFF) {

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Recipe>() {
            override fun areItemsTheSame(a: Recipe, b: Recipe) = a.id == b.id
            override fun areContentsTheSame(a: Recipe, b: Recipe) = a == b
        }
    }

    inner class VH(val binding: ItemRecipeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemRecipeBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        with(holder.binding) {
            textName.text = item.name
            textDesc.text = item.desc
            textMeta.text = root.context.getString(
                R.string.recipe_meta,
                item.ingredientList().size,
                item.cookMinutes
            )
            root.setOnClickListener { onClick(item) }
            root.setOnLongClickListener {
                onLongClick(item)
                true
            }
        }
    }
}
