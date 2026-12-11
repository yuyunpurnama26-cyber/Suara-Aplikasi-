package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TouchPreferencesRepository(context: Context) {

  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val _config = MutableStateFlow(readConfig())
  val config: StateFlow<TouchConfig> = _config.asStateFlow()

  private val listener =
    SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> _config.value = readConfig() }

  init {
    prefs.registerOnSharedPreferenceChangeListener(listener)
  }

  fun currentConfig(): TouchConfig = readConfig()

  fun setServiceEnabled(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_SERVICE_ENABLED, enabled).apply()
    _config.value = readConfig()
  }

  fun setOnboardingCompleted(completed: Boolean) {
    prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, completed).apply()
    _config.value = readConfig()
  }

  fun setPopupAnimation(animation: PopupAnimation) {
    prefs.edit().putString(KEY_POPUP_ANIMATION, animation.name).apply()
    _config.value = readConfig()
  }

  fun setEdgeSide(side: EdgeSide) {
    prefs.edit().putString(KEY_EDGE_SIDE, side.name).apply()
    _config.value = readConfig()
  }

  fun setHandleStyle(style: HandleStyle) {
    prefs.edit().putString(KEY_HANDLE_STYLE, style.name).apply()
    _config.value = readConfig()
  }

  fun setPopupIconStyle(style: PopupIconStyle) {
    prefs.edit().putString(KEY_POPUP_ICON_STYLE, style.name).apply()
    _config.value = readConfig()
  }

  fun setHandleSizePercent(percent: Int) {
    prefs.edit().putInt(KEY_HANDLE_SIZE, percent.coerceIn(30, 100)).apply()
    _config.value = readConfig()
  }

  fun setHandleOpacityPercent(percent: Int) {
    prefs.edit().putInt(KEY_HANDLE_OPACITY, percent.coerceIn(25, 100)).apply()
    _config.value = readConfig()
  }

  fun setHandleVerticalFraction(fraction: Float) {
    prefs.edit().putFloat(KEY_HANDLE_Y_FRACTION, fraction.coerceIn(0.10f, 0.85f)).apply()
    _config.value = readConfig()
  }

  fun resetHandlePosition() {
    prefs.edit().putFloat(KEY_HANDLE_Y_FRACTION, 0.42f).apply()
    _config.value = readConfig()
  }

  fun setVolumeStreamMode(mode: VolumeStreamMode) {
    prefs.edit().putString(KEY_STREAM_MODE, mode.name).apply()
    _config.value = readConfig()
  }

  fun setAutoStartOnBoot(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_AUTO_START_BOOT, enabled).apply()
    _config.value = readConfig()
  }

  private fun readConfig(): TouchConfig {
    return TouchConfig(
      isServiceEnabled = prefs.getBoolean(KEY_SERVICE_ENABLED, false),
      onboardingCompleted = prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false),
      popupAnimation =
        enumValueOrDefault(prefs.getString(KEY_POPUP_ANIMATION, null), PopupAnimation.SMOOTH),
      edgeSide = enumValueOrDefault(prefs.getString(KEY_EDGE_SIDE, null), EdgeSide.RIGHT),
      handleStyle = enumValueOrDefault(prefs.getString(KEY_HANDLE_STYLE, null), HandleStyle.GAME_BAR),
      popupIconStyle =
        enumValueOrDefault(prefs.getString(KEY_POPUP_ICON_STYLE, null), PopupIconStyle.CLASSIC),
      handleSizePercent = prefs.getInt(KEY_HANDLE_SIZE, 55).coerceIn(30, 100),
      handleOpacityPercent = prefs.getInt(KEY_HANDLE_OPACITY, 75).coerceIn(25, 100),
      handleVerticalFraction = prefs.getFloat(KEY_HANDLE_Y_FRACTION, 0.42f).coerceIn(0.10f, 0.85f),
      volumeStreamMode =
        enumValueOrDefault(prefs.getString(KEY_STREAM_MODE, null), VolumeStreamMode.MEDIA),
      autoStartOnBoot = prefs.getBoolean(KEY_AUTO_START_BOOT, true),
    )
  }

  private inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String?, default: T): T {
    if (raw.isNullOrBlank()) return default
    return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
  }

  companion object {
    private const val PREFS_NAME = "touch_preferences"
    private const val KEY_SERVICE_ENABLED = "service_enabled"
    private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
    private const val KEY_POPUP_ANIMATION = "popup_animation"
    private const val KEY_EDGE_SIDE = "edge_side"
    private const val KEY_HANDLE_STYLE = "handle_style"
    private const val KEY_POPUP_ICON_STYLE = "popup_icon_style"
    private const val KEY_HANDLE_SIZE = "handle_size"
    private const val KEY_HANDLE_OPACITY = "handle_opacity"
    private const val KEY_HANDLE_Y_FRACTION = "handle_y_fraction"
    private const val KEY_STREAM_MODE = "stream_mode"
    private const val KEY_AUTO_START_BOOT = "auto_start_boot"
  }
}
