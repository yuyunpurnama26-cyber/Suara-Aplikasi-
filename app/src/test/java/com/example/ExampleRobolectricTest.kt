package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.EdgeSide
import com.example.data.HandleStyle
import com.example.data.PopupAnimation
import com.example.data.PopupIconStyle
import com.example.data.TouchPreferencesRepository
import com.example.data.VolumeStreamMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Touch", appName)
  }

  @Test
  fun `preferences repository persists overlay and popup settings`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = TouchPreferencesRepository(context)

    repo.setServiceEnabled(true)
    repo.setPopupAnimation(PopupAnimation.SLIDE)
    repo.setEdgeSide(EdgeSide.LEFT)
    repo.setHandleStyle(HandleStyle.PILL)
    repo.setPopupIconStyle(PopupIconStyle.WAVES)
    repo.setHandleSizePercent(80)
    repo.setHandleOpacityPercent(60)
    repo.setVolumeStreamMode(VolumeStreamMode.RING)
    repo.setAutoStartOnBoot(false)

    val loaded = TouchPreferencesRepository(context).currentConfig()
    assertTrue(loaded.isServiceEnabled)
    assertEquals(PopupAnimation.SLIDE, loaded.popupAnimation)
    assertEquals(EdgeSide.LEFT, loaded.edgeSide)
    assertEquals(HandleStyle.PILL, loaded.handleStyle)
    assertEquals(PopupIconStyle.WAVES, loaded.popupIconStyle)
    assertEquals(80, loaded.handleSizePercent)
    assertEquals(60, loaded.handleOpacityPercent)
    assertEquals(VolumeStreamMode.RING, loaded.volumeStreamMode)
    assertFalse(loaded.autoStartOnBoot)
  }
}
