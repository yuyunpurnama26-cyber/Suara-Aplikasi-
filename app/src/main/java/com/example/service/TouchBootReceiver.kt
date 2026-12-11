package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.TouchPreferencesRepository

class TouchBootReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent?) {
    val action = intent?.action ?: return
    val repo = TouchPreferencesRepository(context)
    val config = repo.currentConfig()

    if (!config.isServiceEnabled || !TouchServiceController.canDrawOverlays(context)) {
      return
    }

    when (action) {
      Intent.ACTION_BOOT_COMPLETED -> {
        if (config.autoStartOnBoot) {
          TouchServiceController.start(context)
        }
      }
      Intent.ACTION_MY_PACKAGE_REPLACED,
      ACTION_RESTART_SERVICE -> {
        TouchServiceController.start(context)
      }
    }
  }

  companion object {
    const val ACTION_RESTART_SERVICE = "com.aistudio.touch.RESTART_SERVICE"
  }
}
