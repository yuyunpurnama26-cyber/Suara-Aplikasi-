package com.example

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppScreen
import com.example.ui.PermissionOnboardingScreen
import com.example.ui.TouchHomeScreen
import com.example.ui.TouchSettingsScreen
import com.example.ui.TouchViewModel
import com.example.ui.theme.TouchTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )

    setContent {
      val viewModel: TouchViewModel = viewModel()
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()
      val config by viewModel.config.collectAsStateWithLifecycle()

      val lifecycleOwner = LocalLifecycleOwner.current
      DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
          if (event == Lifecycle.Event.ON_RESUME) {
            viewModel.refreshPermissions()
          }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
      }

      val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
          contract = ActivityResultContracts.RequestPermission(),
          onResult = { viewModel.refreshPermissions() },
        )

      val requestOverlay = {
        val intent =
          Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName"),
          )
        startActivity(intent)
      }

      val requestNotification = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
      }

      @SuppressLint("BatteryLife")
      val requestBatteryExemption: () -> Unit = {
        val intent =
          Intent(
            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
            Uri.parse("package:$packageName"),
          )
        try {
          startActivity(intent)
        } catch (_: Exception) {
          startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }
      }

      TouchTheme {
        when (uiState.currentScreen) {
          AppScreen.ONBOARDING -> {
            PermissionOnboardingScreen(
              permissions = uiState.permissions,
              onRequestOverlay = requestOverlay,
              onRequestNotification = requestNotification,
              onRequestBattery = requestBatteryExemption,
              onContinue = { startService -> viewModel.completeOnboarding(startService) },
            )
          }

          AppScreen.HOME -> {
            TouchHomeScreen(
              config = config,
              permissions = uiState.permissions,
              onToggleService = {
                val started = viewModel.toggleService()
                if (!started) {
                  requestOverlay()
                }
              },
              onOpenSettings = { viewModel.openSettings() },
              onRequestOverlay = requestOverlay,
              onRequestNotification = requestNotification,
              onRequestBattery = requestBatteryExemption,
            )
          }

          AppScreen.SETTINGS -> {
            TouchSettingsScreen(
              config = config,
              onBack = { viewModel.navigateBackToHome() },
              onSelectAnimation = viewModel::setPopupAnimation,
              onSelectEdgeSide = viewModel::setEdgeSide,
              onSelectHandleStyle = viewModel::setHandleStyle,
              onSelectPopupIcon = viewModel::setPopupIconStyle,
              onChangeHandleSize = viewModel::setHandleSizePercent,
              onChangeHandleOpacity = viewModel::setHandleOpacityPercent,
              onSelectStreamMode = viewModel::setVolumeStreamMode,
              onToggleAutoStart = viewModel::setAutoStartOnBoot,
              onResetPosition = viewModel::resetHandlePosition,
            )
          }
        }
      }
    }
  }
}
