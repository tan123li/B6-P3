package com.example.fridge.ui.recipes

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fridge.R
import com.example.fridge.data.model.Recipe
import com.example.fridge.databinding.FragmentRecipesBinding
import com.example.fridge.ui.FridgeViewModel
import kotlinx.coroutines.launch

class RecipesFragment : Fragment() {

    private var _binding: FragmentRecipesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FridgeViewModel by activityViewModels()
    private lateinit var adapter: RecipeAdapter

    /** 全量菜谱缓存，搜索时在此基础上过滤 */
    private var fullList: List<Recipe> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecipesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = RecipeAdapter(
            onClick = { recipe -> openDetail(recipe.id) },
            onLongClick = { recipe -> confirmDelete(recipe) }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        binding.fabAddRecipe.setOnClickListener {
            startActivity(Intent(requireContext(), RecipeEditActivity::class.java))
        }

        // 搜索框：实时过滤菜名/描述/食材
        binding.inputSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = applyFilter()
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
        })

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.recipes.collect { list ->
                    fullList = list
                    applyFilter()
                }
            }
        }
    }

    /** 按搜索关键词过滤并刷新列表和空态提示 */
    private fun applyFilter() {
        val query = binding.inputSearch.text.toString().trim()
        val filtered = if (query.isEmpty()) {
            fullList
        } else {
            fullList.filter { recipe ->
                recipe.name.contains(query, ignoreCase = true) ||
                    recipe.desc.contains(query, ignoreCase = true) ||
                    recipe.requiredIngredients.contains(query, ignoreCase = true)
            }
        }
        adapter.submitList(filtered)

        binding.textEmpty.text = if (query.isEmpty()) {
            getString(R.string.recipes_empty)
        } else {
            getString(R.string.search_no_result, query)
        }
        binding.textEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun openDetail(id: Long) {
        startActivity(
            Intent(requireContext(), RecipeDetailActivity::class.java)
                .putExtra(RecipeDetailActivity.EXTRA_ID, id)
        )
    }

    private fun confirmDelete(recipe: Recipe) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.recipe_delete_confirm_title)
            .setMessage(getString(R.string.recipe_delete_confirm_msg, recipe.name))
            .setPositiveButton(R.string.confirm) { _, _ ->
                viewModel.deleteRecipe(recipe.id)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
