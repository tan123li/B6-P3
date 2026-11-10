package com.example.fridge.ui.nutrition

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.fridge.R
import com.example.fridge.databinding.FragmentNutritionBinding
import com.example.fridge.logic.NutritionCategory
import com.example.fridge.logic.NutritionReport
import com.example.fridge.ui.FridgeViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate

/** 营养周报页：近 7 天三大类营养覆盖情况 + 补充建议 + 饮食明细 */
class NutritionFragment : Fragment() {

    private var _binding: FragmentNutritionBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FridgeViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNutritionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.nutritionReport.collect { report ->
                    report?.let { bind(it) }
                }
            }
        }
    }

    private fun bind(report: NutritionReport) {
        binding.textTitle.text = getString(R.string.nutrition_title, report.days)
        binding.textTotal.text = getString(R.string.nutrition_total, report.totalMeals)

        if (report.totalMeals == 0) {
            binding.textEmpty.visibility = View.VISIBLE
            listOf(
                binding.textWeakest, binding.textProtein, binding.progressProtein,
                binding.textVeg, binding.progressVeg, binding.textCarb, binding.progressCarb,
                binding.labelSuggestions, binding.textSuggestions,
                binding.labelRecent, binding.textRecent
            ).forEach { it.visibility = View.GONE }
            return
        }
        binding.textEmpty.visibility = View.GONE

        // 三大类覆盖进度
        bindCategory(
            NutritionCategory.PROTEIN, report,
            binding.textProtein, binding.progressProtein
        )
        bindCategory(
            NutritionCategory.VEG, report,
            binding.textVeg, binding.progressVeg
        )
        bindCategory(
            NutritionCategory.CARB, report,
            binding.textCarb, binding.progressCarb
        )

        // 最缺类别高亮；都不缺时给正反馈
        if (report.weakest != null) {
            binding.textWeakest.text = getString(
                R.string.nutrition_weakest, report.weakest.zh, report.weakest.foods
            )
        } else {
            binding.textWeakest.text = getString(R.string.nutrition_balanced)
        }
        binding.textWeakest.visibility = View.VISIBLE

        // 补充建议列表
        if (report.suggestions.isNotEmpty()) {
            binding.textSuggestions.text =
                report.suggestions.joinToString("\n\n") { "• $it" }
            binding.labelSuggestions.visibility = View.VISIBLE
            binding.textSuggestions.visibility = View.VISIBLE
        } else {
            binding.labelSuggestions.visibility = View.GONE
            binding.textSuggestions.visibility = View.GONE
        }

        // 最近吃了明细（日期 + 餐段 + 菜名）
        if (report.recentMeals.isNotEmpty()) {
            binding.textRecent.text = report.recentMeals.joinToString("\n") { r ->
                val date = LocalDate.ofEpochDay(r.dateEpochDay)
                val meal = runCatching {
                    com.example.fridge.data.model.MealType.valueOf(r.mealType).zh
                }.getOrDefault(r.mealType)
                "${date.monthValue}月${date.dayOfMonth}日 · $meal · ${r.recipeName}"
            }
            binding.labelRecent.visibility = View.VISIBLE
            binding.textRecent.visibility = View.VISIBLE
        } else {
            binding.labelRecent.visibility = View.GONE
            binding.textRecent.visibility = View.GONE
        }
    }

    private fun bindCategory(
        cat: NutritionCategory,
        report: NutritionReport,
        label: android.widget.TextView,
        bar: android.widget.ProgressBar
    ) {
        val count = report.categoryCounts[cat] ?: 0
        label.text = getString(R.string.nutrition_count, cat.zh, count)
        bar.max = report.totalMeals
        bar.progress = count
        label.visibility = View.VISIBLE
        bar.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
