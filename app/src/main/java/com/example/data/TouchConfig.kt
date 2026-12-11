package com.example.data

enum class PopupAnimation {
  SMOOTH,
  SLIDE,
  NONE,
}

enum class EdgeSide {
  LEFT,
  RIGHT,
}

enum class HandleStyle {
  GAME_BAR,
  DOT,
  PILL,
}

enum class PopupIconStyle {
  CLASSIC,
  MINIMAL,
  WAVES,
}

enum class VolumeStreamMode {
  MEDIA,
  RING,
}

data class TouchConfig(
  val isServiceEnabled: Boolean = false,
  val onboardingCompleted: Boolean = false,
  val popupAnimation: PopupAnimation = PopupAnimation.SMOOTH,
  val edgeSide: EdgeSide = EdgeSide.RIGHT,
  val handleStyle: HandleStyle = HandleStyle.GAME_BAR,
  val popupIconStyle: PopupIconStyle = PopupIconStyle.CLASSIC,
  val handleSizePercent: Int = 55,
  val handleOpacityPercent: Int = 75,
  val handleVerticalFraction: Float = 0.42f,
  val volumeStreamMode: VolumeStreamMode = VolumeStreamMode.MEDIA,
  val autoStartOnBoot: Boolean = true,
)
