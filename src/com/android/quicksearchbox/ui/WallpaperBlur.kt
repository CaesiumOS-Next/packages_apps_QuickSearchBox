/*
 * Copyright (C) 2025 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.quicksearchbox.ui

import android.app.Activity
import java.util.function.Consumer

/**
 * Blurs the wallpaper behind an activity.
 *
 * The activity's theme makes its window translucent and asks for the wallpaper to be shown behind
 * it (`windowShowWallpaper`), so the wallpaper *is* the backdrop. This class blurs that backdrop
 * with the window background blur, and falls back to a stronger dim wherever the system has cross
 * window blur turned off (battery saver, some low-end devices, a developer option).
 */
class WallpaperBlur(private val mActivity: Activity) {
  private var mEnabled = true
  private var mRadiusPx = 0
  private var mListening = false
  private val mBlurStateListener = Consumer<Boolean> { refresh() }

  /** Sets whether to blur, and how strongly. */
  fun update(enabled: Boolean, radiusDp: Int) {
    mEnabled = enabled
    mRadiusPx = (radiusDp * mActivity.resources.displayMetrics.density).toInt()
    refresh()
  }

  /** Starts following whether the system allows blurring. Call from onResume. */
  fun start() {
    if (!mListening) {
      mActivity.windowManager.addCrossWindowBlurEnabledListener(
        mActivity.mainExecutor,
        mBlurStateListener
      )
      mListening = true
    }
    refresh()
  }

  /** Stops following the system blur setting. Call from onPause. */
  fun stop() {
    if (mListening) {
      mActivity.windowManager.removeCrossWindowBlurEnabledListener(mBlurStateListener)
      mListening = false
    }
  }

  private fun refresh() {
    val blurred = mEnabled && mRadiusPx > 0 && mActivity.windowManager.isCrossWindowBlurEnabled
    val window = mActivity.window
    window.setBackgroundBlurRadius(if (blurred) mRadiusPx else 0)
    window.setDimAmount(if (blurred) DIM_WITH_BLUR else DIM_WITHOUT_BLUR)
  }

  private companion object {
    // A light scrim keeps text legible over a blurred wallpaper; without the blur the wallpaper is
    // sharp and busy, so it needs a heavier one.
    const val DIM_WITH_BLUR = 0.2f
    const val DIM_WITHOUT_BLUR = 0.55f
  }
}
