package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EdgeSide
import com.example.data.HandleStyle
import com.example.data.PopupAnimation
import com.example.data.PopupIconStyle
import com.example.data.TouchConfig
import com.example.data.VolumeStreamMode
import com.example.ui.theme.TouchAccent
import com.example.ui.theme.TouchAccentSecondary
import com.example.ui.theme.TouchBg
import com.example.ui.theme.TouchBorder
import com.example.ui.theme.TouchOnAccent
import com.example.ui.theme.TouchSurface
import com.example.ui.theme.TouchSurfaceElevated
import com.example.ui.theme.TouchSurfaceHover
import com.example.ui.theme.TouchTextMuted
import com.example.ui.theme.TouchTextPrimary
import com.example.ui.theme.TouchTextSecondary

@Composable
fun PermissionOnboardingScreen(
  permissions: PermissionStatus,
  onRequestOverlay: () -> Unit,
  onRequestNotification: () -> Unit,
  onRequestBattery: () -> Unit,
  onContinue: (Boolean) -> Unit,
) {
  Scaffold(
    containerColor = TouchBg,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.labelMedium,
              color = TouchTextSecondary,
            )
            Text(
              text = stringResource(R.string.onboarding_title),
              style = MaterialTheme.typography.headlineSmall,
              color = TouchTextPrimary,
            )
            Text(
              text = stringResource(R.string.onboarding_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = TouchTextSecondary,
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
        }

        item {
          PermissionRowCard(
            icon = Icons.Rounded.Layers,
            title = stringResource(R.string.perm_overlay_title),
            description = stringResource(R.string.perm_overlay_desc),
            granted = permissions.overlayGranted,
            testTag = "onboarding_overlay_button",
            onClick = onRequestOverlay,
          )
        }

        item {
          PermissionRowCard(
            icon = Icons.Rounded.Notifications,
            title = stringResource(R.string.perm_notification_title),
            description = stringResource(R.string.perm_notification_desc),
            granted = permissions.notificationGranted,
            testTag = "onboarding_notification_button",
            onClick = onRequestNotification,
          )
        }

        item {
          PermissionRowCard(
            icon = Icons.Rounded.BatteryChargingFull,
            title = stringResource(R.string.perm_battery_title),
            description = stringResource(R.string.perm_battery_desc),
            granted = permissions.batteryOptimizationIgnored,
            testTag = "onboarding_battery_button",
            onClick = onRequestBattery,
          )
        }

        item {
          Spacer(modifier = Modifier.height(8.dp))
          Button(
            onClick = { onContinue(true) },
            enabled = permissions.overlayGranted,
            shape = RoundedCornerShape(12.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = TouchAccent,
                contentColor = TouchOnAccent,
                disabledContainerColor = TouchSurfaceElevated,
                disabledContentColor = TouchTextMuted,
              ),
            modifier =
              Modifier.fillMaxWidth().height(52.dp).testTag("onboarding_continue_button"),
          ) {
            Text(
              text = stringResource(R.string.onboarding_continue),
              style = MaterialTheme.typography.titleSmall,
            )
          }
        }

        item {
          Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            TextButton(
              onClick = { onContinue(false) },
              modifier = Modifier.testTag("onboarding_skip_button"),
            ) {
              Text(
                text = stringResource(R.string.onboarding_skip),
                style = MaterialTheme.typography.bodyMedium,
                color = TouchTextSecondary,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun TouchHomeScreen(
  config: TouchConfig,
  permissions: PermissionStatus,
  onToggleService: () -> Unit,
  onOpenSettings: () -> Unit,
  onRequestOverlay: () -> Unit,
  onRequestNotification: () -> Unit,
  onRequestBattery: () -> Unit,
) {
  Scaffold(
    containerColor = TouchBg,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall,
                color = TouchTextPrimary,
              )
              StatusBadge(isActive = config.isServiceEnabled && permissions.overlayGranted)
            }

            Surface(
              color = TouchSurface,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, TouchBorder),
            ) {
              IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.size(48.dp).testTag("open_settings_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Settings,
                  contentDescription = stringResource(R.string.cd_settings),
                  tint = TouchTextPrimary,
                )
              }
            }
          }
        }

        // Primary On/Off Control Card
        item {
          val isRunning = config.isServiceEnabled && permissions.overlayGranted
          Surface(
            color = TouchSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, TouchBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text =
                      if (isRunning) stringResource(R.string.status_active)
                      else stringResource(R.string.status_inactive),
                    style = MaterialTheme.typography.titleMedium,
                    color = TouchTextPrimary,
                  )
                  Text(
                    text =
                      if (isRunning) stringResource(R.string.status_active_desc)
                      else stringResource(R.string.status_inactive_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TouchTextSecondary,
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                EdgePreviewMiniature(config = config)
              }

              Button(
                onClick = onToggleService,
                shape = RoundedCornerShape(12.dp),
                colors =
                  if (isRunning) {
                    ButtonDefaults.buttonColors(
                      containerColor = TouchSurfaceHover,
                      contentColor = TouchTextPrimary,
                    )
                  } else {
                    ButtonDefaults.buttonColors(
                      containerColor = TouchAccent,
                      contentColor = TouchOnAccent,
                    )
                  },
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("power_toggle_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.PowerSettingsNew,
                  contentDescription = stringResource(R.string.cd_power),
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text =
                    if (isRunning) stringResource(R.string.toggle_turn_off)
                    else stringResource(R.string.toggle_turn_on),
                  style = MaterialTheme.typography.titleSmall,
                )
              }
            }
          }
        }

        // Settings entry button
        item {
          Surface(
            color = TouchSurface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, TouchBorder),
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenSettings)
                .testTag("settings_card_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(38.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .background(TouchSurfaceElevated),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = TouchTextPrimary,
                    modifier = Modifier.size(20.dp),
                  )
                }
                Column {
                  Text(
                    text = stringResource(R.string.nav_settings),
                    style = MaterialTheme.typography.titleSmall,
                    color = TouchTextPrimary,
                  )
                  Text(
                    text =
                      "${animationLabel(config.popupAnimation)} • ${edgeLabel(config.edgeSide)} • ${handleLabel(config.handleStyle)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TouchTextSecondary,
                  )
                }
              }
            }
          }
        }

        // Permissions status section
        item {
          Text(
            text = stringResource(R.string.section_permissions),
            style = MaterialTheme.typography.labelMedium,
            color = TouchTextSecondary,
            modifier = Modifier.padding(top = 4.dp),
          )
        }

        item {
          PermissionRowCard(
            icon = Icons.Rounded.Layers,
            title = stringResource(R.string.perm_overlay_title),
            description = stringResource(R.string.perm_overlay_desc),
            granted = permissions.overlayGranted,
            testTag = "home_overlay_perm_button",
            onClick = onRequestOverlay,
          )
        }

        item {
          PermissionRowCard(
            icon = Icons.Rounded.Notifications,
            title = stringResource(R.string.perm_notification_title),
            description = stringResource(R.string.perm_notification_desc),
            granted = permissions.notificationGranted,
            testTag = "home_notification_perm_button",
            onClick = onRequestNotification,
          )
        }

        item {
          PermissionRowCard(
            icon = Icons.Rounded.BatteryChargingFull,
            title = stringResource(R.string.perm_battery_title),
            description = stringResource(R.string.perm_battery_desc),
            granted = permissions.batteryOptimizationIgnored,
            testTag = "home_battery_perm_button",
            onClick = onRequestBattery,
          )
        }
      }
    }
  }
}

@Composable
fun TouchSettingsScreen(
  config: TouchConfig,
  onBack: () -> Unit,
  onSelectAnimation: (PopupAnimation) -> Unit,
  onSelectEdgeSide: (EdgeSide) -> Unit,
  onSelectHandleStyle: (HandleStyle) -> Unit,
  onSelectPopupIcon: (PopupIconStyle) -> Unit,
  onChangeHandleSize: (Int) -> Unit,
  onChangeHandleOpacity: (Int) -> Unit,
  onSelectStreamMode: (VolumeStreamMode) -> Unit,
  onToggleAutoStart: (Boolean) -> Unit,
  onResetPosition: () -> Unit,
) {
  BackHandler(onBack = onBack)

  Scaffold(
    containerColor = TouchBg,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            IconButton(
              onClick = onBack,
              modifier = Modifier.size(48.dp).testTag("settings_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                tint = TouchTextPrimary,
              )
            }
            Text(
              text = stringResource(R.string.nav_settings),
              style = MaterialTheme.typography.headlineSmall,
              color = TouchTextPrimary,
            )
          }
        }

        // Popup Animation
        item {
          SettingsGroupCard(title = stringResource(R.string.settings_popup_anim)) {
            OptionRow(
              options =
                listOf(
                  PopupAnimation.SMOOTH to stringResource(R.string.anim_smooth),
                  PopupAnimation.SLIDE to stringResource(R.string.anim_slide),
                  PopupAnimation.NONE to stringResource(R.string.anim_none),
                ),
              selected = config.popupAnimation,
              onSelect = onSelectAnimation,
            )
          }
        }

        // Popup Speaker Icon
        item {
          SettingsGroupCard(title = stringResource(R.string.settings_popup_icon)) {
            OptionRow(
              options =
                listOf(
                  PopupIconStyle.CLASSIC to stringResource(R.string.icon_classic),
                  PopupIconStyle.MINIMAL to stringResource(R.string.icon_minimal),
                  PopupIconStyle.WAVES to stringResource(R.string.icon_waves),
                ),
              selected = config.popupIconStyle,
              onSelect = onSelectPopupIcon,
            )
          }
        }

        // Side Edge Position
        item {
          SettingsGroupCard(title = stringResource(R.string.settings_edge_side)) {
            OptionRow(
              options =
                listOf(
                  EdgeSide.LEFT to stringResource(R.string.edge_left),
                  EdgeSide.RIGHT to stringResource(R.string.edge_right),
                ),
              selected = config.edgeSide,
              onSelect = onSelectEdgeSide,
            )
          }
        }

        // Handle Style
        item {
          SettingsGroupCard(title = stringResource(R.string.settings_handle_style)) {
            OptionRow(
              options =
                listOf(
                  HandleStyle.GAME_BAR to stringResource(R.string.handle_bar),
                  HandleStyle.DOT to stringResource(R.string.handle_dot),
                  HandleStyle.PILL to stringResource(R.string.handle_pill),
                ),
              selected = config.handleStyle,
              onSelect = onSelectHandleStyle,
            )
          }
        }

        // Handle Size & Opacity
        item {
          SettingsGroupCard(title = stringResource(R.string.settings_handle_size)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = stringResource(R.string.settings_handle_size),
                  style = MaterialTheme.typography.bodyMedium,
                  color = TouchTextSecondary,
                )
                Text(
                  text = "${config.handleSizePercent}%",
                  style = MaterialTheme.typography.labelMedium,
                  color = TouchTextPrimary,
                )
              }
              Slider(
                value = config.handleSizePercent.toFloat(),
                onValueChange = { onChangeHandleSize(it.toInt()) },
                valueRange = 30f..100f,
                colors =
                  SliderDefaults.colors(
                    thumbColor = TouchAccent,
                    activeTrackColor = TouchAccent,
                    inactiveTrackColor = TouchBorder,
                  ),
              )

              HorizontalDivider(color = TouchBorder)

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = stringResource(R.string.settings_handle_opacity),
                  style = MaterialTheme.typography.bodyMedium,
                  color = TouchTextSecondary,
                )
                Text(
                  text = "${config.handleOpacityPercent}%",
                  style = MaterialTheme.typography.labelMedium,
                  color = TouchTextPrimary,
                )
              }
              Slider(
                value = config.handleOpacityPercent.toFloat(),
                onValueChange = { onChangeHandleOpacity(it.toInt()) },
                valueRange = 25f..100f,
                colors =
                  SliderDefaults.colors(
                    thumbColor = TouchAccent,
                    activeTrackColor = TouchAccent,
                    inactiveTrackColor = TouchBorder,
                  ),
              )
            }
          }
        }

        // Audio stream
        item {
          SettingsGroupCard(title = stringResource(R.string.settings_audio_stream)) {
            OptionRow(
              options =
                listOf(
                  VolumeStreamMode.MEDIA to stringResource(R.string.stream_media),
                  VolumeStreamMode.RING to stringResource(R.string.stream_ring),
                ),
              selected = config.volumeStreamMode,
              onSelect = onSelectStreamMode,
            )
          }
        }

        // Auto-start & reset position
        item {
          Surface(
            color = TouchSurface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, TouchBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = stringResource(R.string.settings_auto_start),
                    style = MaterialTheme.typography.titleSmall,
                    color = TouchTextPrimary,
                  )
                  Text(
                    text = stringResource(R.string.settings_auto_start_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TouchTextSecondary,
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Switch(
                  checked = config.autoStartOnBoot,
                  onCheckedChange = onToggleAutoStart,
                  colors =
                    SwitchDefaults.colors(
                      checkedThumbColor = TouchOnAccent,
                      checkedTrackColor = TouchAccent,
                      uncheckedThumbColor = TouchTextSecondary,
                      uncheckedTrackColor = TouchSurfaceElevated,
                      uncheckedBorderColor = TouchBorder,
                    ),
                )
              }

              Spacer(modifier = Modifier.height(12.dp))
              HorizontalDivider(color = TouchBorder)
              Spacer(modifier = Modifier.height(12.dp))

              OutlinedButton(
                onClick = onResetPosition,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, TouchBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TouchTextPrimary),
                modifier =
                  Modifier.fillMaxWidth().height(48.dp).testTag("reset_position_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.RestartAlt,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = stringResource(R.string.settings_reset_pos),
                  style = MaterialTheme.typography.labelMedium,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StatusBadge(isActive: Boolean) {
  Surface(
    color = if (isActive) TouchSurfaceHover else TouchSurface,
    shape = RoundedCornerShape(8.dp),
    border = BorderStroke(1.dp, TouchBorder),
  ) {
    Text(
      text =
        if (isActive) stringResource(R.string.status_active)
        else stringResource(R.string.status_inactive),
      style = MaterialTheme.typography.labelMedium,
      color = if (isActive) TouchTextPrimary else TouchTextMuted,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
private fun EdgePreviewMiniature(config: TouchConfig) {
  Box(
    modifier =
      Modifier.size(width = 44.dp, height = 62.dp)
        .clip(RoundedCornerShape(10.dp))
        .background(TouchBg)
        .border(1.dp, TouchBorder, RoundedCornerShape(10.dp))
  ) {
    val alignment =
      if (config.edgeSide == EdgeSide.LEFT) Alignment.CenterStart else Alignment.CenterEnd
    when (config.handleStyle) {
      HandleStyle.GAME_BAR -> {
        Box(
          modifier =
            Modifier.align(alignment)
              .size(width = 5.dp, height = 26.dp)
              .clip(RoundedCornerShape(3.dp))
              .background(TouchAccent)
        )
      }
      HandleStyle.DOT -> {
        Box(
          modifier =
            Modifier.align(alignment)
              .padding(horizontal = 3.dp)
              .size(14.dp)
              .clip(CircleShape)
              .background(TouchAccent)
        )
      }
      HandleStyle.PILL -> {
        Box(
          modifier =
            Modifier.align(alignment)
              .size(width = 8.dp, height = 22.dp)
              .clip(RoundedCornerShape(4.dp))
              .background(TouchAccent)
        )
      }
    }
  }
}

@Composable
private fun PermissionRowCard(
  icon: ImageVector,
  title: String,
  description: String,
  granted: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    color = TouchSurface,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, TouchBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(TouchSurfaceElevated),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = TouchTextPrimary,
          modifier = Modifier.size(20.dp),
        )
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = TouchTextPrimary,
        )
        Text(
          text = description,
          style = MaterialTheme.typography.bodyMedium,
          color = TouchTextSecondary,
        )
      }

      if (granted) {
        Surface(
          color = TouchSurfaceElevated,
          shape = RoundedCornerShape(8.dp),
          border = BorderStroke(1.dp, TouchBorder),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Check,
              contentDescription = null,
              tint = TouchTextPrimary,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = stringResource(R.string.perm_granted),
              style = MaterialTheme.typography.labelMedium,
              color = TouchTextPrimary,
            )
          }
        }
      } else {
        Button(
          onClick = onClick,
          shape = RoundedCornerShape(10.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = TouchAccent,
              contentColor = TouchOnAccent,
            ),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
          modifier = Modifier.height(48.dp).testTag(testTag),
        ) {
          Text(
            text = stringResource(R.string.perm_grant_action),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }
}

@Composable
private fun SettingsGroupCard(
  title: String,
  content: @Composable ColumnScope.() -> Unit,
) {
  Surface(
    color = TouchSurface,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, TouchBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = TouchTextPrimary,
      )
      content()
    }
  }
}

@Composable
private fun <T> OptionRow(
  options: List<Pair<T, String>>,
  selected: T,
  onSelect: (T) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    options.forEach { (value, label) ->
      val isSelected = value == selected
      Surface(
        color = if (isSelected) TouchAccent else TouchSurfaceElevated,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (isSelected) TouchAccent else TouchBorder),
        modifier =
          Modifier.weight(1f)
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable { onSelect(value) },
      ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
          Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) TouchOnAccent else TouchTextPrimary,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
private fun animationLabel(anim: PopupAnimation): String =
  when (anim) {
    PopupAnimation.SMOOTH -> stringResource(R.string.anim_smooth)
    PopupAnimation.SLIDE -> stringResource(R.string.anim_slide)
    PopupAnimation.NONE -> stringResource(R.string.anim_none)
  }

@Composable
private fun edgeLabel(side: EdgeSide): String =
  when (side) {
    EdgeSide.LEFT -> stringResource(R.string.edge_left)
    EdgeSide.RIGHT -> stringResource(R.string.edge_right)
  }

@Composable
private fun handleLabel(style: HandleStyle): String =
  when (style) {
    HandleStyle.GAME_BAR -> stringResource(R.string.handle_bar)
    HandleStyle.DOT -> stringResource(R.string.handle_dot)
    HandleStyle.PILL -> stringResource(R.string.handle_pill)
  }
