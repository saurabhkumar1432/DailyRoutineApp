package com.dailyflow.routine

import android.Manifest
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.dailyflow.routine.databinding.ActivityMainBinding
import com.dailyflow.routine.ui.*

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: SharedPreferences
    
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        prefs.edit().putBoolean("notification_permission_asked", true).apply()
        if (isGranted) {
            prefs.edit().putBoolean("notifications_enabled", true).apply()
        }
        // Dismiss any showing dialog
        currentPermissionDialog?.dismiss()
        currentPermissionDialog = null
    }
    
    private var currentPermissionDialog: AlertDialog? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        prefs = getSharedPreferences("DailyFlow", MODE_PRIVATE)
        
        // Handle back press
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (supportFragmentManager.backStackEntryCount > 0) {
                    supportFragmentManager.popBackStack()
                } else {
                    finish()
                }
            }
        })
        
        if (savedInstanceState == null) {
            val isFirstLaunch = prefs.getBoolean("first_launch", true)
            if (isFirstLaunch) {
                loadFragment(WelcomeFragment(), addToBackStack = false)
            } else {
                loadFragment(DashboardFragment(), addToBackStack = false)
            }
        }
        
        // Request notification permission
        checkNotificationPermission()
    }
    
    override fun onResume() {
        super.onResume()
        // Check permission every time app opens
        checkNotificationPermission()
    }
    
    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            
            if (!hasPermission && currentPermissionDialog == null) {
                // Show dialog explaining why we need permission
                currentPermissionDialog = AlertDialog.Builder(this)
                    .setTitle("Enable Notifications")
                    .setMessage("DailyFlow needs notification permission to remind you about your tasks at the scheduled time.")
                    .setPositiveButton("Allow") { dialog, _ ->
                        dialog.dismiss()
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    .setNegativeButton("Not Now") { dialog, _ ->
                        prefs.edit().putBoolean("notification_permission_asked", true).apply()
                        currentPermissionDialog = null
                        dialog.dismiss()
                    }
                    .setCancelable(false)
                    .create()
                currentPermissionDialog?.show()
            } else if (hasPermission) {
                prefs.edit().putBoolean("notifications_enabled", true).apply()
                currentPermissionDialog?.dismiss()
                currentPermissionDialog = null
            }
        } else {
            // For Android 12 and below, notifications are enabled by default
            prefs.edit().putBoolean("notifications_enabled", true).apply()
        }
    }
    
    fun loadFragment(fragment: Fragment, addToBackStack: Boolean = true) {
        val transaction = supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
        
        if (addToBackStack) {
            transaction.addToBackStack(null)
        }
        
        transaction.commit()
    }
    
    fun markOnboardingComplete() {
        prefs.edit().putBoolean("first_launch", false).apply()
    }
}
