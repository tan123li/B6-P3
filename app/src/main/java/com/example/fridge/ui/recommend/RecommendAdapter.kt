package com.example.fridge.ui.recommend

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.fridge.R
import com.example.fridge.databinding.ItemRecommendBinding
import com.example.fridge.logic.RecommendResult

class RecommendAdapter(
    private val onClick: (RecommendResult) -> Unit
) : ListAdapter<RecommendResult, RecommendAdapter.VH>(DIFF) {

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<RecommendResult>() {
            override fun areItemsTheSame(a: RecommendResult, b: RecommendResult) =
                a.recipe.id == b.recipe.id

            override fun areContentsTheSame(a: RecommendResult, b: RecommendResult) = a == b
        }
    }

    inner class VH(val binding: ItemRecommendBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemRecommendBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        val ctx = holder.binding.root.context
        with(holder.binding) {
            textName.text = item.recipe.name
            textScore.text = ctx.getString(R.string.recommend_score, item.score)
            progressScore.progress = item.score

            // 分组标签（三种颜色）
            textGroupLabel.text = item.group.zh
            when (item.group) {
                RecommendResult.Group.TOP -> {
                    textGroupLabel.setBackgroundColor(Color.parseColor("#FF6F00"))  // 亮橙=现在就该吃
                    textGroupLabel.setTextColor(Color.WHITE)
                }
                RecommendResult.Group.MATCHABLE -> {
                    textGroupLabel.setBackgroundResource(R.drawable.bg_chip_fresh) // 绿色=能做
                    textGroupLabel.setTextColor(Color.WHITE)
                }
                RecommendResult.Group.INSPIRATION -> {
                    textGroupLabel.setBackgroundColor(Color.parseColor("#BDBDBD"))  // 灰色=灵感
                    textGroupLabel.setTextColor(Color.WHITE)
                }
            }

            // 时段匹配提示
            textMealMatch.text = item.mealMatch
            textMealMatch.visibility = if (item.mealMatch != null) View.VISIBLE else View.GONE

            // 命中临期食材高亮
            textUrgent.text = ctx.getString(R.string.recommend_urgent, item.expiring.joinToString("、"))
            textUrgent.visibility = if (item.expiring.isNotEmpty()) View.VISIBLE else View.GONE

            // 灵感组才显示 matched（能做的组 matched 信息冗余了）
            textMatched.text = ctx.getString(R.string.recommend_have, item.matched.joinToString("、"))
            textMatched.visibility =
                if (item.group == RecommendResult.Group.INSPIRATION && item.matched.isNotEmpty())
                    View.VISIBLE else View.GONE

            textMissing.text = ctx.getString(R.string.recommend_missing, item.missing.joinToString("、"))

            root.setOnClickListener { onClick(item) }
        }
    }
}
