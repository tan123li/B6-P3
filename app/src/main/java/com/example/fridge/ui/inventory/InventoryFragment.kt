package com.example.fridge.ui.inventory

import android.content.Intent
import android.os.Bundle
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
import com.example.fridge.databinding.FragmentInventoryBinding
import com.example.fridge.ui.FridgeViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class InventoryFragment : Fragment() {

    private var _binding: FragmentInventoryBinding? = null
    private val binding get() = _binding!!

    // activityViewModels：和推荐页共享同一份库存数据
    private val viewModel: FridgeViewModel by activityViewModels()

    private lateinit var adapter: IngredientAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInventoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = IngredientAdapter { ingredient ->
            startActivity(
                Intent(requireContext(), IngredientDetailActivity::class.java)
                    .putExtra(IngredientDetailActivity.EXTRA_ID, ingredient.id)
            )
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(requireContext(), IngredientEditActivity::class.java))
        }

        // 手动触发一次后台临期检查（会走 WorkManager → 发通知）
        binding.btnCheckNow.setOnClickListener {
            viewModel.checkExpiryNow()
            Snackbar.make(binding.root, "已开始检查，稍后留意通知栏", Snackbar.LENGTH_SHORT).show()
        }

        observeData()
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // 库存列表
                launch {
                    viewModel.inventory.collect { list ->
                        adapter.submitList(list)
                        binding.textEmpty.visibility =
                            if (list.isEmpty()) View.VISIBLE else View.GONE
                        binding.textEmpty.text = getString(R.string.inventory_empty)
                    }
                }
                // 过期检测横幅
                launch {
                    viewModel.expiryReport.collect { report ->
                        binding.bannerText.text = when {
                            report.expired.isNotEmpty() ->
                                getString(R.string.banner_expired, report.expired.size) +
                                    "，" + getString(R.string.banner_soon, report.soon.size)
                            report.soon.isNotEmpty() ->
                                getString(R.string.banner_soon, report.soon.size)
                            else -> getString(R.string.banner_ok)
                        }
                    }
                }
                // 错误提示
                launch {
                    viewModel.error.collect { msg ->
                        if (msg != null) {
                            Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
                            viewModel.consumeError()
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
