package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.EdgeSide
import com.example.data.HandleStyle
import com.example.data.PopupAnimation
import com.example.data.PopupIconStyle
import com.example.data.TouchConfig
import com.example.data.TouchPreferencesRepository
import com.example.data.VolumeStreamMode
import com.example.service.TouchServiceController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppScreen {
  ONBOARDING,
  HOME,
  SETTINGS,
}

data class PermissionStatus(
  val overlayGranted: Boolean = false,
  val notificationGranted: Boolean = true,
  val batteryOptimizationIgnored: Boolean = false,
) {
  val allEssentialGranted: Boolean
    get() = overlayGranted && notificationGranted
}

data class TouchUiState(
  val currentScreen: AppScreen = AppScreen.HOME,
  val permissions: PermissionStatus = PermissionStatus(),
)

class TouchViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = TouchPreferencesRepository(application)
  val config: StateFlow<TouchConfig> = repository.config

  private val _uiState =
    MutableStateFlow(
      TouchUiState(
        currentScreen =
          if (repository.currentConfig().onboardingCompleted) AppScreen.HOME
          else AppScreen.ONBOARDING,
        permissions = readPermissions(),
      )
    )
  val uiState: StateFlow<TouchUiState> = _uiState.asStateFlow()

  init {
    val cfg = repository.currentConfig()
    if (cfg.isServiceEnabled && TouchServiceController.canDrawOverlays(application)) {
      TouchServiceController.refreshIfRunning(application)
    }
  }

  fun refreshPermissions() {
    val perms = readPermissions()
    _uiState.update { it.copy(permissions = perms) }
    val cfg = repository.currentConfig()
    if (!perms.overlayGranted && cfg.isServiceEnabled) {
      TouchServiceController.stop(getApplication())
    }
  }

  fun openSettings() {
    _uiState.update { it.copy(currentScreen = AppScreen.SETTINGS) }
  }

  fun navigateBackToHome() {
    _uiState.update { it.copy(currentScreen = AppScreen.HOME) }
  }

  fun completeOnboarding(startServiceIfPermitted: Boolean) {
    repository.setOnboardingCompleted(true)
    if (startServiceIfPermitted && TouchServiceController.canDrawOverlays(getApplication())) {
      TouchServiceController.start(getApplication())
    }
    _uiState.update { it.copy(currentScreen = AppScreen.HOME) }
  }

  fun toggleService(): Boolean {
    val context = getApplication<Application>()
    val currentlyEnabled = repository.currentConfig().isServiceEnabled
    return if (currentlyEnabled) {
      TouchServiceController.stop(context)
      true
    } else {
      if (!TouchServiceController.canDrawOverlays(context)) {
        false
      } else {
        TouchServiceController.start(context)
        true
      }
    }
  }

  fun setPopupAnimation(animation: PopupAnimation) {
    repository.setPopupAnimation(animation)
    TouchServiceController.refreshIfRunning(getApplication())
  }

  fun setEdgeSide(side: EdgeSide) {
    repository.setEdgeSide(side)
    TouchServiceController.refreshIfRunning(getApplication())
  }

  fun setHandleStyle(style: HandleStyle) {
    repository.setHandleStyle(style)
    TouchServiceController.refreshIfRunning(getApplication())
  }

  fun setPopupIconStyle(style: PopupIconStyle) {
    repository.setPopupIconStyle(style)
    TouchServiceController.refreshIfRunning(getApplication())
  }

  fun setHandleSizePercent(percent: Int) {
    repository.setHandleSizePercent(percent)
    TouchServiceController.refreshIfRunning(getApplication())
  }

  fun setHandleOpacityPercent(percent: Int) {
    repository.setHandleOpacityPercent(percent)
    TouchServiceController.refreshIfRunning(getApplication())
  }

  fun setVolumeStreamMode(mode: VolumeStreamMode) {
    repository.setVolumeStreamMode(mode)
    TouchServiceController.refreshIfRunning(getApplication())
  }

  fun setAutoStartOnBoot(enabled: Boolean) {
    repository.setAutoStartOnBoot(enabled)
  }

  fun resetHandlePosition() {
    repository.resetHandlePosition()
    TouchServiceController.refreshIfRunning(getApplication())
  }

  private fun readPermissions(): PermissionStatus {
    val ctx = getApplication<Application>()
    return PermissionStatus(
      overlayGranted = TouchServiceController.canDrawOverlays(ctx),
      notificationGranted = TouchServiceController.hasNotificationPermission(ctx),
      batteryOptimizationIgnored = TouchServiceController.isIgnoringBatteryOptimizations(ctx),
    )
  }
}
