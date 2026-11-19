package com.example.fridge.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.fridge.R
import com.example.fridge.databinding.ActivityMainBinding
import com.example.fridge.notify.ReminderScheduler
import com.example.fridge.ui.device.DeviceFragment
import com.example.fridge.ui.inventory.InventoryFragment
import com.example.fridge.ui.nutrition.NutritionFragment
import com.example.fridge.ui.recipes.RecipesFragment
import com.example.fridge.ui.recommend.RecommendFragment
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // Android 13+ 通知权限申请；拒绝后走应用内横幅降级，不影响其他功能
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) {
                Snackbar.make(
                    binding.root,
                    R.string.notify_permission_denied,
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            switchTo(InventoryFragment())
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_inventory -> switchTo(InventoryFragment())
                R.id.nav_recommend -> switchTo(RecommendFragment())
                R.id.nav_recipes -> switchTo(RecipesFragment())
                R.id.nav_report -> switchTo(NutritionFragment())
                R.id.nav_device -> switchTo(DeviceFragment())
            }
            true
        }

        maybeRequestNotificationPermission()
    }

    override fun onStart() {
        super.onStart()
        // 每次进入应用自动跑一次临期检测（走 WorkManager 发通知）
        ReminderScheduler.checkNow(this)
    }

    private fun switchTo(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.nav_host, fragment)
            .commit()
    }

    private fun maybeRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT < 33) return
        val granted = checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!granted) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
