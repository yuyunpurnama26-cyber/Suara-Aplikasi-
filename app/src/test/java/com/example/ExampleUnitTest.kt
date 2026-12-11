package com.example

import com.example.data.EdgeSide
import com.example.data.HandleStyle
import com.example.data.PopupAnimation
import com.example.data.PopupIconStyle
import com.example.data.TouchConfig
import com.example.data.VolumeStreamMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun defaultTouchConfig_isLightweightAndConsistent() {
    val config = TouchConfig()
    assertFalse(config.isServiceEnabled)
    assertFalse(config.onboardingCompleted)
    assertEquals(PopupAnimation.SMOOTH, config.popupAnimation)
    assertEquals(EdgeSide.RIGHT, config.edgeSide)
    assertEquals(HandleStyle.GAME_BAR, config.handleStyle)
    assertEquals(PopupIconStyle.CLASSIC, config.popupIconStyle)
    assertEquals(55, config.handleSizePercent)
    assertEquals(75, config.handleOpacityPercent)
    assertEquals(VolumeStreamMode.MEDIA, config.volumeStreamMode)
    assertTrue(config.autoStartOnBoot)
  }
}
