package com.example.service

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.example.data.TouchPreferencesRepository

object TouchServiceController {

  fun canDrawOverlays(context: Context): Boolean {
    return Settings.canDrawOverlays(context)
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  fun isIgnoringBatteryOptimizations(context: Context): Boolean {
    val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return true
    return pm.isIgnoringBatteryOptimizations(context.packageName)
  }

  fun start(context: Context) {
    if (!canDrawOverlays(context)) return
    val repo = TouchPreferencesRepository(context)
    repo.setServiceEnabled(true)
    val intent =
      Intent(context, TouchOverlayService::class.java).apply {
        action = TouchOverlayService.ACTION_START_OR_UPDATE
      }
    ContextCompat.startForegroundService(context, intent)
  }

  fun refreshIfRunning(context: Context) {
    val repo = TouchPreferencesRepository(context)
    if (!repo.currentConfig().isServiceEnabled || !canDrawOverlays(context)) return
    val intent =
      Intent(context, TouchOverlayService::class.java).apply {
        action = TouchOverlayService.ACTION_START_OR_UPDATE
      }
    ContextCompat.startForegroundService(context, intent)
  }

  fun stop(context: Context) {
    val repo = TouchPreferencesRepository(context)
    repo.setServiceEnabled(false)
    val intent = Intent(context, TouchOverlayService::class.java)
    context.stopService(intent)
  }
}
