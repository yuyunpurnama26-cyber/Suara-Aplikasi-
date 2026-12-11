package com.example.service

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.ClipDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.media.AudioManager
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.MainActivity
import com.example.R
import com.example.data.EdgeSide
import com.example.data.HandleStyle
import com.example.data.PopupAnimation
import com.example.data.PopupIconStyle
import com.example.data.TouchConfig
import com.example.data.TouchPreferencesRepository
import com.example.data.VolumeStreamMode
import kotlin.math.abs
import kotlin.math.roundToInt

class TouchOverlayService : Service() {

  private lateinit var windowManager: WindowManager
  private lateinit var audioManager: AudioManager
  private lateinit var repository: TouchPreferencesRepository

  private var edgeHandleView: FrameLayout? = null
  private var edgeLayoutParams: WindowManager.LayoutParams? = null

  private var popupBackdropView: FrameLayout? = null
  private var popupCardView: LinearLayout? = null
  private var popupSeekBar: SeekBar? = null
  private var popupPercentText: TextView? = null
  private var popupSpeakerView: ImageView? = null
  private var isPopupAnimatingOut = false
  private var lastNonZeroVolume = 5

  private var volumeReceiverRegistered = false
  private val volumeChangeReceiver =
    object : BroadcastReceiver() {
      override fun onReceive(context: Context?, intent: Intent?) {
        syncPopupVolumeUi()
      }
    }

  override fun onCreate() {
    super.onCreate()
    windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
    audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
    repository = TouchPreferencesRepository(this)
    createNotificationChannel()
  }

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    if (intent?.action == ACTION_STOP_SERVICE) {
      stopCleanlyByUser()
      return START_NOT_STICKY
    }

    val config = repository.currentConfig()
    if (!config.isServiceEnabled || !Settings.canDrawOverlays(this)) {
      stopCleanlyByUser()
      return START_NOT_STICKY
    }

    val notification = buildNotification()
    ServiceCompat.startForeground(
      this,
      NOTIFICATION_ID,
      notification,
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
      } else {
        0
      },
    )

    attachOrUpdateEdgeHandle(config)
    if (popupBackdropView != null) {
      syncPopupVolumeUi()
    }

    return START_STICKY
  }

  override fun onTaskRemoved(rootIntent: Intent?) {
    super.onTaskRemoved(rootIntent)
    if (repository.currentConfig().isServiceEnabled && Settings.canDrawOverlays(this)) {
      scheduleRestartCheck()
    }
  }

  override fun onDestroy() {
    unregisterVolumeReceiverIfNeeded()
    removePopupImmediate()
    removeEdgeHandle()
    super.onDestroy()
  }

  override fun onBind(intent: Intent?): IBinder? = null

  private fun stopCleanlyByUser() {
    repository.setServiceEnabled(false)
    cancelRestartCheck()
    unregisterVolumeReceiverIfNeeded()
    removePopupImmediate()
    removeEdgeHandle()
    ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
    stopSelf()
  }

  private fun scheduleRestartCheck() {
    val alarmManager = getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val restartIntent =
      Intent(this, TouchBootReceiver::class.java).apply {
        action = TouchBootReceiver.ACTION_RESTART_SERVICE
      }
    val pendingIntent =
      PendingIntent.getBroadcast(
        this,
        RESTART_REQUEST_CODE,
        restartIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    alarmManager.set(
      AlarmManager.ELAPSED_REALTIME,
      SystemClock.elapsedRealtime() + 800L,
      pendingIntent,
    )
  }

  private fun cancelRestartCheck() {
    val alarmManager = getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val restartIntent =
      Intent(this, TouchBootReceiver::class.java).apply {
        action = TouchBootReceiver.ACTION_RESTART_SERVICE
      }
    val pendingIntent =
      PendingIntent.getBroadcast(
        this,
        RESTART_REQUEST_CODE,
        restartIntent,
        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
      )
    if (pendingIntent != null) {
      alarmManager.cancel(pendingIntent)
      pendingIntent.cancel()
    }
  }

  private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = getSystemService(NotificationManager::class.java) ?: return
      val channel =
        NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notif_channel_name),
            NotificationManager.IMPORTANCE_MIN,
          )
          .apply {
            description = getString(R.string.notif_channel_desc)
            setShowBadge(false)
            enableLights(false)
            enableVibration(false)
          }
      manager.createNotificationChannel(channel)
    }
  }

  private fun buildNotification(): Notification {
    val openIntent =
      Intent(this, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
      }
    val openPending =
      PendingIntent.getActivity(
        this,
        0,
        openIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val stopIntent =
      Intent(this, TouchOverlayService::class.java).apply { action = ACTION_STOP_SERVICE }
    val stopPending =
      PendingIntent.getService(
        this,
        1,
        stopIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    return NotificationCompat.Builder(this, CHANNEL_ID)
      .setSmallIcon(R.drawable.ic_touch_notif)
      .setContentTitle(getString(R.string.notif_title))
      .setContentText(getString(R.string.notif_text))
      .setOngoing(true)
      .setSilent(true)
      .setPriority(NotificationCompat.PRIORITY_MIN)
      .setContentIntent(openPending)
      .addAction(0, getString(R.string.notif_action_stop), stopPending)
      .build()
  }

  @SuppressLint("ClickableViewAccessibility")
  private fun attachOrUpdateEdgeHandle(config: TouchConfig) {
    val screenHeight = currentScreenHeight()
    val scale = 0.7f + (config.handleSizePercent / 100f) * 0.6f

    val touchAreaWidthPx: Int
    val touchAreaHeightPx: Int
    when (config.handleStyle) {
      HandleStyle.GAME_BAR -> {
        touchAreaWidthPx = dp(24)
        touchAreaHeightPx = (dp(76) * scale).roundToInt()
      }
      HandleStyle.DOT -> {
        val diameter = (dp(38) * scale).roundToInt()
        touchAreaWidthPx = diameter + dp(8)
        touchAreaHeightPx = diameter + dp(8)
      }
      HandleStyle.PILL -> {
        touchAreaWidthPx = dp(28)
        touchAreaHeightPx = (dp(62) * scale).roundToInt()
      }
    }

    val gravity =
      Gravity.TOP or if (config.edgeSide == EdgeSide.LEFT) Gravity.START else Gravity.END
    val targetY = ((screenHeight - touchAreaHeightPx) * config.handleVerticalFraction).roundToInt()

    val existing = edgeHandleView
    val params =
      edgeLayoutParams
        ?: WindowManager.LayoutParams(
            touchAreaWidthPx,
            touchAreaHeightPx,
            overlayWindowType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
              WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
          )
          .also { edgeLayoutParams = it }

    params.width = touchAreaWidthPx
    params.height = touchAreaHeightPx
    params.gravity = gravity
    params.x = 0
    params.y = targetY.coerceIn(dp(24), (screenHeight - touchAreaHeightPx - dp(24)).coerceAtLeast(dp(24)))

    val container =
      existing
        ?: FrameLayout(this).also { frame ->
          edgeHandleView = frame
          bindEdgeTouchListener(frame)
        }

    renderEdgeHandleVisual(container, config, scale)

    if (existing == null) {
      windowManager.addView(container, params)
    } else {
      windowManager.updateViewLayout(container, params)
    }
  }

  private fun renderEdgeHandleVisual(container: FrameLayout, config: TouchConfig, scale: Float) {
    container.removeAllViews()
    container.alpha = config.handleOpacityPercent / 100f

    val isLeft = config.edgeSide == EdgeSide.LEFT
    val handleView = View(this)

    when (config.handleStyle) {
      HandleStyle.GAME_BAR -> {
        val barWidth = (dp(7) * scale).roundToInt().coerceAtLeast(dp(5))
        val barHeight = (dp(64) * scale).roundToInt()
        val radii =
          if (isLeft) {
            floatArrayOf(0f, 0f, dpF(8), dpF(8), dpF(8), dpF(8), 0f, 0f)
          } else {
            floatArrayOf(dpF(8), dpF(8), 0f, 0f, 0f, 0f, dpF(8), dpF(8))
          }
        handleView.background =
          GradientDrawable().apply {
            setColor(COLOR_HANDLE_BG)
            setStroke(dp(1), COLOR_HANDLE_BORDER)
            cornerRadii = radii
          }
        val lp =
          FrameLayout.LayoutParams(
            barWidth,
            barHeight,
            Gravity.CENTER_VERTICAL or if (isLeft) Gravity.START else Gravity.END,
          )
        container.addView(handleView, lp)

        val innerIndicator =
          View(this).apply {
            background =
              GradientDrawable().apply {
                setColor(COLOR_HANDLE_ACCENT)
                cornerRadius = dpF(4)
              }
          }
        val innerLp =
          FrameLayout.LayoutParams(
              dp(2).coerceAtLeast(2),
              (barHeight * 0.45f).roundToInt(),
              Gravity.CENTER_VERTICAL or if (isLeft) Gravity.START else Gravity.END,
            )
            .apply {
              if (isLeft) leftMargin = dp(2) else rightMargin = dp(2)
            }
        container.addView(innerIndicator, innerLp)
      }

      HandleStyle.DOT -> {
        val size = (dp(34) * scale).roundToInt()
        handleView.background =
          GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(COLOR_HANDLE_BG)
            setStroke(dp(1), COLOR_HANDLE_BORDER)
          }
        val lp =
          FrameLayout.LayoutParams(
              size,
              size,
              Gravity.CENTER_VERTICAL or if (isLeft) Gravity.START else Gravity.END,
            )
            .apply {
              if (isLeft) leftMargin = dp(4) else rightMargin = dp(4)
            }
        container.addView(handleView, lp)

        val centerDot =
          View(this).apply {
            background =
              GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(COLOR_HANDLE_ACCENT)
              }
          }
        val dotSize = (size * 0.38f).roundToInt()
        val dotLp =
          FrameLayout.LayoutParams(
              dotSize,
              dotSize,
              Gravity.CENTER_VERTICAL or if (isLeft) Gravity.START else Gravity.END,
            )
            .apply {
              val sideOffset = dp(4) + (size - dotSize) / 2
              if (isLeft) leftMargin = sideOffset else rightMargin = sideOffset
            }
        container.addView(centerDot, dotLp)
      }

      HandleStyle.PILL -> {
        val width = (dp(14) * scale).roundToInt().coerceAtLeast(dp(10))
        val height = (dp(52) * scale).roundToInt()
        val radii =
          if (isLeft) {
            floatArrayOf(0f, 0f, dpF(12), dpF(12), dpF(12), dpF(12), 0f, 0f)
          } else {
            floatArrayOf(dpF(12), dpF(12), 0f, 0f, 0f, 0f, dpF(12), dpF(12))
          }
        handleView.background =
          GradientDrawable().apply {
            setColor(COLOR_HANDLE_BG)
            setStroke(dp(1), COLOR_HANDLE_BORDER)
            cornerRadii = radii
          }
        val lp =
          FrameLayout.LayoutParams(
            width,
            height,
            Gravity.CENTER_VERTICAL or if (isLeft) Gravity.START else Gravity.END,
          )
        container.addView(handleView, lp)

        val notch =
          View(this).apply {
            background =
              GradientDrawable().apply {
                setColor(COLOR_HANDLE_ACCENT)
                cornerRadius = dpF(3)
              }
          }
        val notchLp =
          FrameLayout.LayoutParams(
              dp(3),
              (height * 0.4f).roundToInt(),
              Gravity.CENTER_VERTICAL or if (isLeft) Gravity.START else Gravity.END,
            )
            .apply {
              val offset = (width - dp(3)) / 2
              if (isLeft) leftMargin = offset else rightMargin = offset
            }
        container.addView(notch, notchLp)
      }
    }
  }

  @SuppressLint("ClickableViewAccessibility")
  private fun bindEdgeTouchListener(view: FrameLayout) {
    val touchSlop = ViewConfiguration.get(this).scaledTouchSlop
    val slideTriggerPx = dpF(18)

    var downRawX = 0f
    var downRawY = 0f
    var startWindowY = 0
    var isVerticalDrag = false
    var slideTriggered = false

    view.setOnTouchListener { _, event ->
      val params = edgeLayoutParams ?: return@setOnTouchListener false
      val config = repository.currentConfig()

      when (event.actionMasked) {
        MotionEvent.ACTION_DOWN -> {
          downRawX = event.rawX
          downRawY = event.rawY
          startWindowY = params.y
          isVerticalDrag = false
          slideTriggered = false
          true
        }

        MotionEvent.ACTION_MOVE -> {
          if (slideTriggered) return@setOnTouchListener true
          val dx = event.rawX - downRawX
          val dy = event.rawY - downRawY

          val isInwardSlide =
            if (config.edgeSide == EdgeSide.LEFT) dx > slideTriggerPx else dx < -slideTriggerPx

          if (!isVerticalDrag && isInwardSlide && abs(dx) > abs(dy) * 0.85f) {
            slideTriggered = true
            showVolumePopup()
            return@setOnTouchListener true
          }

          if (!isVerticalDrag && abs(dy) > touchSlop && abs(dy) > abs(dx)) {
            isVerticalDrag = true
          }

          if (isVerticalDrag) {
            val screenHeight = currentScreenHeight()
            val maxY = (screenHeight - params.height - dp(24)).coerceAtLeast(dp(24))
            params.y = (startWindowY + dy.roundToInt()).coerceIn(dp(24), maxY)
            windowManager.updateViewLayout(view, params)
          }
          true
        }

        MotionEvent.ACTION_UP -> {
          if (isVerticalDrag) {
            val screenHeight = currentScreenHeight()
            val usable = (screenHeight - params.height).coerceAtLeast(1)
            val fraction = params.y.toFloat() / usable.toFloat()
            repository.setHandleVerticalFraction(fraction)
          } else if (!slideTriggered) {
            showVolumePopup()
          }
          true
        }

        MotionEvent.ACTION_CANCEL -> true
        else -> false
      }
    }
  }

  private fun showVolumePopup() {
    if (popupBackdropView != null) {
      if (isPopupAnimatingOut) {
        removePopupImmediate()
      } else {
        syncPopupVolumeUi()
        return
      }
    }

    val config = repository.currentConfig()
    isPopupAnimatingOut = false

    val backdrop =
      FrameLayout(this).apply {
        setBackgroundColor(COLOR_SCRIM)
        isClickable = true
        setOnClickListener { dismissVolumePopup() }
      }

    val card =
      LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        isClickable = true
        setPadding(dp(20), dp(18), dp(20), dp(18))
        background =
          GradientDrawable().apply {
            setColor(COLOR_POPUP_BG)
            setStroke(dp(1), COLOR_POPUP_BORDER)
            cornerRadius = dpF(20)
          }
      }

    // Header row: SVG Speaker icon + Stream Label + Volume Percentage
    val headerRow =
      LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
      }

    val speakerIcon =
      ImageView(this).apply {
        contentDescription = getString(R.string.volume_mute_desc)
        setPadding(dp(6), dp(6), dp(6), dp(6))
        background =
          GradientDrawable().apply {
            setColor(COLOR_BUTTON_BG)
            cornerRadius = dpF(10)
          }
        setOnClickListener { toggleMute() }
      }
    popupSpeakerView = speakerIcon

    val streamTitle =
      TextView(this).apply {
        text =
          if (config.volumeStreamMode == VolumeStreamMode.RING) {
            getString(R.string.stream_ring)
          } else {
            getString(R.string.stream_media)
          }
        setTextColor(COLOR_TEXT_SECONDARY)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
        setPadding(dp(10), 0, dp(10), 0)
      }

    val percentText =
      TextView(this).apply {
        setTextColor(COLOR_TEXT_PRIMARY)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        gravity = Gravity.END
      }
    popupPercentText = percentText

    headerRow.addView(speakerIcon, LinearLayout.LayoutParams(dp(38), dp(38)))
    headerRow.addView(
      streamTitle,
      LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f),
    )
    headerRow.addView(
      percentText,
      LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT),
    )

    // Control row: [-] button + SeekBar + [+] button
    val controlsRow =
      LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, dp(14), 0, 0)
      }

    val minusButton =
      ImageButton(this).apply {
        setImageResource(R.drawable.ic_volume_minus)
        contentDescription = getString(R.string.volume_down_desc)
        scaleType = ImageView.ScaleType.CENTER_INSIDE
        background =
          GradientDrawable().apply {
            setColor(COLOR_BUTTON_BG)
            setStroke(dp(1), COLOR_POPUP_BORDER)
            cornerRadius = dpF(12)
          }
        setOnClickListener { adjustVolume(AudioManager.ADJUST_LOWER) }
      }

    val seekBar =
      SeekBar(this).apply {
        splitTrack = false
        progressDrawable = createSeekBarDrawable()
        thumb =
          GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setSize(dp(16), dp(16))
            setColor(COLOR_TEXT_PRIMARY)
          }
        setPadding(dp(12), dp(8), dp(12), dp(8))
        setOnSeekBarChangeListener(
          object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
              if (fromUser) {
                setAbsoluteVolume(progress)
              }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
          }
        )
      }
    popupSeekBar = seekBar

    val plusButton =
      ImageButton(this).apply {
        setImageResource(R.drawable.ic_volume_plus)
        contentDescription = getString(R.string.volume_up_desc)
        scaleType = ImageView.ScaleType.CENTER_INSIDE
        background =
          GradientDrawable().apply {
            setColor(COLOR_BUTTON_BG)
            setStroke(dp(1), COLOR_POPUP_BORDER)
            cornerRadius = dpF(12)
          }
        setOnClickListener { adjustVolume(AudioManager.ADJUST_RAISE) }
      }

    controlsRow.addView(minusButton, LinearLayout.LayoutParams(dp(48), dp(48)))
    controlsRow.addView(
      seekBar,
      LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
        leftMargin = dp(8)
        rightMargin = dp(8)
      },
    )
    controlsRow.addView(plusButton, LinearLayout.LayoutParams(dp(48), dp(48)))

    card.addView(
      headerRow,
      LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT),
    )
    card.addView(
      controlsRow,
      LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT),
    )

    val cardLp =
      FrameLayout.LayoutParams(dp(286), FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER)
    backdrop.addView(card, cardLp)

    val backdropLp =
      WindowManager.LayoutParams(
        WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.MATCH_PARENT,
        overlayWindowType(),
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
          WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT,
      )

    popupBackdropView = backdrop
    popupCardView = card

    syncPopupVolumeUi()
    registerVolumeReceiverIfNeeded()
    windowManager.addView(backdrop, backdropLp)
    animatePopupIn(backdrop, card, config)
  }

  private fun dismissVolumePopup() {
    val backdrop = popupBackdropView ?: return
    val card = popupCardView ?: return
    if (isPopupAnimatingOut) return

    val config = repository.currentConfig()
    isPopupAnimatingOut = true
    unregisterVolumeReceiverIfNeeded()

    when (config.popupAnimation) {
      PopupAnimation.NONE -> removePopupImmediate()
      PopupAnimation.SMOOTH -> {
        backdrop.animate().alpha(0f).setDuration(110L).start()
        card
          .animate()
          .alpha(0f)
          .scaleX(0.92f)
          .scaleY(0.92f)
          .setDuration(110L)
          .withEndAction { removePopupImmediate() }
          .start()
      }
      PopupAnimation.SLIDE -> {
        val offset = if (config.edgeSide == EdgeSide.LEFT) -dpF(40) else dpF(40)
        backdrop.animate().alpha(0f).setDuration(120L).start()
        card
          .animate()
          .alpha(0f)
          .translationX(offset)
          .setDuration(120L)
          .withEndAction { removePopupImmediate() }
          .start()
      }
    }
  }

  private fun animatePopupIn(backdrop: View, card: View, config: TouchConfig) {
    when (config.popupAnimation) {
      PopupAnimation.NONE -> {
        backdrop.alpha = 1f
        card.alpha = 1f
      }
      PopupAnimation.SMOOTH -> {
        backdrop.alpha = 0f
        card.alpha = 0f
        card.scaleX = 0.90f
        card.scaleY = 0.90f
        backdrop.animate().alpha(1f).setDuration(150L).start()
        card
          .animate()
          .alpha(1f)
          .scaleX(1f)
          .scaleY(1f)
          .setDuration(150L)
          .setInterpolator(DecelerateInterpolator())
          .start()
      }
      PopupAnimation.SLIDE -> {
        val startOffset = if (config.edgeSide == EdgeSide.LEFT) -dpF(48) else dpF(48)
        backdrop.alpha = 0f
        card.alpha = 0f
        card.translationX = startOffset
        backdrop.animate().alpha(1f).setDuration(160L).start()
        card
          .animate()
          .alpha(1f)
          .translationX(0f)
          .setDuration(160L)
          .setInterpolator(DecelerateInterpolator())
          .start()
      }
    }
  }

  private fun removePopupImmediate() {
    val backdrop = popupBackdropView ?: return
    popupBackdropView = null
    popupCardView = null
    popupSeekBar = null
    popupPercentText = null
    popupSpeakerView = null
    isPopupAnimatingOut = false
    runCatching { windowManager.removeViewImmediate(backdrop) }
  }

  private fun removeEdgeHandle() {
    val view = edgeHandleView ?: return
    edgeHandleView = null
    edgeLayoutParams = null
    runCatching { windowManager.removeViewImmediate(view) }
  }

  private fun activeAudioStream(): Int {
    return when (repository.currentConfig().volumeStreamMode) {
      VolumeStreamMode.MEDIA -> AudioManager.STREAM_MUSIC
      VolumeStreamMode.RING -> AudioManager.STREAM_RING
    }
  }

  private fun adjustVolume(direction: Int) {
    val stream = activeAudioStream()
    audioManager.adjustStreamVolume(stream, direction, 0)
    syncPopupVolumeUi()
  }

  private fun setAbsoluteVolume(level: Int) {
    val stream = activeAudioStream()
    val max = audioManager.getStreamMaxVolume(stream).coerceAtLeast(1)
    audioManager.setStreamVolume(stream, level.coerceIn(0, max), 0)
    syncPopupVolumeUi()
  }

  private fun toggleMute() {
    val stream = activeAudioStream()
    val current = audioManager.getStreamVolume(stream)
    val max = audioManager.getStreamMaxVolume(stream).coerceAtLeast(1)
    if (current > 0) {
      lastNonZeroVolume = current
      audioManager.setStreamVolume(stream, 0, 0)
    } else {
      val restore = lastNonZeroVolume.coerceIn(1, max)
      audioManager.setStreamVolume(stream, restore, 0)
    }
    syncPopupVolumeUi()
  }

  private fun syncPopupVolumeUi() {
    val stream = activeAudioStream()
    val max = audioManager.getStreamMaxVolume(stream).coerceAtLeast(1)
    val current = audioManager.getStreamVolume(stream).coerceIn(0, max)
    if (current > 0) {
      lastNonZeroVolume = current
    }
    val percent = ((current.toFloat() / max.toFloat()) * 100f).roundToInt()

    popupSeekBar?.let { bar ->
      if (bar.max != max) bar.max = max
      if (bar.progress != current) bar.progress = current
    }
    popupPercentText?.text = "$percent%"

    val iconStyle = repository.currentConfig().popupIconStyle
    val iconRes =
      if (current == 0) {
        R.drawable.ic_speaker_muted
      } else {
        when (iconStyle) {
          PopupIconStyle.CLASSIC -> R.drawable.ic_speaker_classic
          PopupIconStyle.MINIMAL -> R.drawable.ic_speaker_minimal
          PopupIconStyle.WAVES -> R.drawable.ic_speaker_waves
        }
      }
    popupSpeakerView?.setImageResource(iconRes)
  }

  private fun createSeekBarDrawable(): LayerDrawable {
    val track =
      GradientDrawable().apply {
        setColor(COLOR_SEEKBAR_TRACK)
        cornerRadius = dpF(4)
        setSize(-1, dp(6))
      }
    val progress =
      ClipDrawable(
        GradientDrawable().apply {
          setColor(COLOR_TEXT_PRIMARY)
          cornerRadius = dpF(4)
          setSize(-1, dp(6))
        },
        Gravity.START,
        ClipDrawable.HORIZONTAL,
      )
    return LayerDrawable(arrayOf(track, progress)).apply {
      setId(0, android.R.id.background)
      setId(1, android.R.id.progress)
    }
  }

  private fun registerVolumeReceiverIfNeeded() {
    if (volumeReceiverRegistered) return
    val filter = IntentFilter("android.media.VOLUME_CHANGED_ACTION")
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      registerReceiver(volumeChangeReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
    } else {
      @Suppress("UnspecifiedRegisterReceiverFlag")
      registerReceiver(volumeChangeReceiver, filter)
    }
    volumeReceiverRegistered = true
  }

  private fun unregisterVolumeReceiverIfNeeded() {
    if (!volumeReceiverRegistered) return
    runCatching { unregisterReceiver(volumeChangeReceiver) }
    volumeReceiverRegistered = false
  }

  private fun currentScreenHeight(): Int {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      windowManager.currentWindowMetrics.bounds.height()
    } else {
      resources.displayMetrics.heightPixels
    }
  }

  private fun overlayWindowType(): Int {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
    } else {
      @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE
    }
  }

  private fun dp(value: Int): Int {
    return TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value.toFloat(),
        resources.displayMetrics,
      )
      .roundToInt()
  }

  private fun dpF(value: Int): Float {
    return TypedValue.applyDimension(
      TypedValue.COMPLEX_UNIT_DIP,
      value.toFloat(),
      resources.displayMetrics,
    )
  }

  companion object {
    const val ACTION_START_OR_UPDATE = "com.aistudio.touch.START_OR_UPDATE"
    const val ACTION_STOP_SERVICE = "com.aistudio.touch.STOP_SERVICE"
    private const val CHANNEL_ID = "touch_overlay_channel"
    private const val NOTIFICATION_ID = 1042
    private const val RESTART_REQUEST_CODE = 1043

    private val COLOR_SCRIM = Color.parseColor("#33000000")
    private val COLOR_POPUP_BG = Color.parseColor("#FF222428")
    private val COLOR_POPUP_BORDER = Color.parseColor("#FF3B3F46")
    private val COLOR_BUTTON_BG = Color.parseColor("#FF2D3036")
    private val COLOR_SEEKBAR_TRACK = Color.parseColor("#FF3C4047")
    private val COLOR_HANDLE_BG = Color.parseColor("#FF25282D")
    private val COLOR_HANDLE_BORDER = Color.parseColor("#FF4A4F57")
    private val COLOR_HANDLE_ACCENT = Color.parseColor("#FFD2D6DC")
    private val COLOR_TEXT_PRIMARY = Color.parseColor("#FFE8EAED")
    private val COLOR_TEXT_SECONDARY = Color.parseColor("#FF9BA1A8")
  }
}
