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

package com.android.quicksearchbox.settings

import android.app.Activity
import android.content.res.Configuration
import android.os.Bundle
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import com.android.quicksearchbox.QsbApplication
import com.android.quicksearchbox.R
import com.android.quicksearchbox.SearchSettings
import com.android.quicksearchbox.engines.SearchEngine
import com.android.quicksearchbox.engines.SearchEngines
import com.google.android.material.appbar.MaterialToolbar

/**
 * Settings: which web search provider to use (Google unless changed), whether to show its
 * suggestions, and how the wallpaper backdrop looks.
 */
class SettingsActivity : Activity() {
  private lateinit var mSettings: SearchSettings
  private lateinit var mAdapter: SettingsAdapter

  @Override
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    mSettings = QsbApplication[this].settings!!
    WindowCompat.setDecorFitsSystemWindows(window, false)
    setContentView(R.layout.settings_activity)

    val night =
      (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES
    WindowCompat.getInsetsController(window, window.decorView).apply {
      isAppearanceLightStatusBars = !night
      isAppearanceLightNavigationBars = !night
    }

    findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener { finish() }

    val list = findViewById<RecyclerView>(R.id.settings_list)
    mAdapter = SettingsAdapter(Callbacks())
    list.adapter = mAdapter
    list.addItemDecoration(
      SettingsAdapter.GapDecoration(resources.getDimensionPixelSize(R.dimen.settings_gap))
    )
    // Keep the last card clear of the navigation bar, and the list clear of display cutouts.
    val basePadding = intArrayOf(list.paddingLeft, list.paddingRight, list.paddingBottom)
    ViewCompat.setOnApplyWindowInsetsListener(list) { view, insets ->
      val bars =
        insets.getInsets(
          WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )
      view.setPadding(
        basePadding[0] + bars.left,
        view.paddingTop,
        basePadding[1] + bars.right,
        basePadding[2] + bars.bottom
      )
      insets
    }
    refresh()
  }

  private fun refresh() {
    mAdapter.submitList(buildRows())
  }

  private fun buildRows(): List<SettingsRow> {
    val selectedId = SearchEngines.selected(mSettings).id
    val rows = ArrayList<SettingsRow>()

    rows.add(SettingsRow.Header(R.string.settings_section_engine))
    for (engine in SearchEngines.BUILT_IN) {
      rows.add(engineRow(engine, selectedId))
    }
    val custom = mSettings.customSearchEngine
    rows.add(
      if (custom != null) {
        engineRow(custom, selectedId, editable = true)
      } else {
        SettingsRow.Engine(
          engineId = SearchEngines.CUSTOM_ID,
          name = getString(R.string.engine_custom),
          summary = getString(R.string.engine_custom_summary),
          selected = false,
          editable = false
        )
      }
    )

    rows.add(SettingsRow.Header(R.string.settings_section_suggestions))
    rows.add(
      SettingsRow.Switch(
        SettingsRow.SWITCH_SUGGESTIONS,
        R.string.show_suggestions_title,
        R.string.show_suggestions_summary,
        mSettings.showWebSuggestions
      )
    )

    rows.add(SettingsRow.Header(R.string.settings_section_appearance))
    rows.add(
      SettingsRow.Switch(
        SettingsRow.SWITCH_BLUR,
        R.string.blur_wallpaper_title,
        R.string.blur_wallpaper_summary,
        mSettings.blurWallpaper
      )
    )
    rows.add(
      SettingsRow.BlurStrength(
        mSettings.blurRadiusDp,
        enabled = mSettings.blurWallpaper,
        available = windowManager.isCrossWindowBlurEnabled
      )
    )
    return rows
  }

  private fun engineRow(
    engine: SearchEngine,
    selectedId: String,
    editable: Boolean = false
  ): SettingsRow.Engine {
    val host = engine.host.orEmpty()
    val summary =
      when {
        engine.isGoogle -> getString(R.string.engine_summary_default, host)
        engine.suggestUrl == null -> getString(R.string.engine_summary_no_suggestions, host)
        else -> host
      }
    return SettingsRow.Engine(engine.id, engine.name, summary, engine.id == selectedId, editable)
  }

  private fun showCustomEngineDialog() {
    CustomEngineDialog.show(
      this,
      mSettings.customSearchEngine,
      onSaved = { engine ->
        mSettings.customSearchEngine = engine
        mSettings.searchEngineId = SearchEngines.CUSTOM_ID
        refresh()
      },
      onRemoved = {
        mSettings.customSearchEngine = null
        if (mSettings.searchEngineId == SearchEngines.CUSTOM_ID) {
          mSettings.searchEngineId = SearchEngines.GOOGLE_ID
        }
        refresh()
      }
    )
  }

  private inner class Callbacks : SettingsCallbacks {
    @Override
    override fun onEngineClicked(engineId: String) {
      if (engineId == SearchEngines.CUSTOM_ID && mSettings.customSearchEngine == null) {
        // Nothing to select until the user has set up their provider.
        showCustomEngineDialog()
        return
      }
      mSettings.searchEngineId = engineId
      refresh()
    }

    @Override
    override fun onEditCustomEngine() {
      showCustomEngineDialog()
    }

    @Override
    override fun onSwitchToggled(id: String, checked: Boolean) {
      when (id) {
        SettingsRow.SWITCH_SUGGESTIONS -> mSettings.showWebSuggestions = checked
        SettingsRow.SWITCH_BLUR -> mSettings.blurWallpaper = checked
      }
      refresh()
    }

    @Override
    override fun onBlurRadiusChanged(radiusDp: Int) {
      mSettings.blurRadiusDp = radiusDp
      refresh()
    }
  }
}
