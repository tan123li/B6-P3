package com.example.fridge.ui.recommend

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fridge.R
import com.example.fridge.databinding.FragmentRecommendBinding
import com.example.fridge.logic.MealClock
import com.example.fridge.logic.RecommendResult
import com.example.fridge.ui.FridgeViewModel
import com.example.fridge.ui.recipes.RecipeDetailActivity
import kotlinx.coroutines.launch

class RecommendFragment : Fragment() {

    private var _binding: FragmentRecommendBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FridgeViewModel by activityViewModels()
    private lateinit var adapter: RecommendAdapter

    /** 全量推荐结果缓存，搜索时在此基础上过滤 */
    private var fullList: List<RecommendResult> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecommendBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val period = MealClock.current()
        binding.textPeriodHeader.text =
            getString(R.string.recommend_period_header, period.zh)

        adapter = RecommendAdapter { result ->
            startActivity(
                Intent(requireContext(), RecipeDetailActivity::class.java)
                    .putExtra(RecipeDetailActivity.EXTRA_ID, result.recipe.id)
            )
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        // 搜索框：实时过滤菜名/食材
        binding.inputSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = applyFilter()
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
        })

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.recommendations.collect { list ->
                    fullList = list
                    applyFilter()
                }
            }
        }
    }

    /** 按搜索关键词过滤推荐结果并刷新列表和空态提示 */
    private fun applyFilter() {
        val query = binding.inputSearch.text.toString().trim()
        val filtered = if (query.isEmpty()) {
            fullList
        } else {
            fullList.filter { result ->
                result.recipe.name.contains(query, ignoreCase = true) ||
                    result.recipe.requiredIngredients.contains(query, ignoreCase = true)
            }
        }
        adapter.submitList(filtered)

        if (filtered.isEmpty()) {
            binding.textEmpty.text = if (query.isEmpty()) {
                getString(R.string.recommend_empty)
            } else {
                getString(R.string.search_no_result, query)
            }
        }
        binding.textEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
