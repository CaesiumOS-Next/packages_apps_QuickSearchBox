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

import android.graphics.Rect
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.android.quicksearchbox.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.color.MaterialColors
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.radiobutton.MaterialRadioButton
import com.google.android.material.slider.Slider

/** One row of the settings screen. */
sealed class SettingsRow {
  /** Identifies the row across updates, so that [DiffUtil] can tell changed rows from new ones. */
  abstract val key: String

  data class Header(val title: Int) : SettingsRow() {
    override val key: String
      get() = "header:$title"
  }

  /** A search provider the user can pick. */
  data class Engine(
    val engineId: String,
    val name: String,
    val summary: String,
    val selected: Boolean,
    val editable: Boolean
  ) : SettingsRow() {
    override val key: String
      get() = "engine:$engineId"
  }

  data class Switch(val id: String, val title: Int, val summary: Int, val checked: Boolean) :
    SettingsRow() {
    override val key: String
      get() = "switch:$id"
  }

  data class BlurStrength(val radiusDp: Int, val enabled: Boolean, val available: Boolean) :
    SettingsRow() {
    override val key: String
      get() = "blur_strength"
  }

  companion object {
    const val SWITCH_SUGGESTIONS = "suggestions"
    const val SWITCH_BLUR = "blur"
  }
}

/** Receives the user's interactions with the settings screen. */
interface SettingsCallbacks {
  fun onEngineClicked(engineId: String)

  fun onEditCustomEngine()

  fun onSwitchToggled(id: String, checked: Boolean)

  fun onBlurRadiusChanged(radiusDp: Int)
}

/**
 * Shows the settings as groups of Material cards.
 *
 * The cards of a group are laid out as a segmented list in the Material 3 Expressive style: large
 * corners on the outside of the group, small corners where two cards meet.
 */
class SettingsAdapter(private val mCallbacks: SettingsCallbacks) :
  ListAdapter<SettingsRow, RecyclerView.ViewHolder>(DIFF) {

  @Override
  override fun getItemViewType(position: Int): Int {
    return when (getItem(position)) {
      is SettingsRow.Header -> TYPE_HEADER
      is SettingsRow.Engine -> TYPE_ENGINE
      is SettingsRow.Switch -> TYPE_SWITCH
      is SettingsRow.BlurStrength -> TYPE_BLUR_STRENGTH
    }
  }

  @Override
  override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
    val inflater = LayoutInflater.from(parent.context)
    return when (viewType) {
      TYPE_HEADER -> HeaderHolder(inflater.inflate(R.layout.settings_header, parent, false))
      TYPE_ENGINE -> EngineHolder(inflater.inflate(R.layout.settings_engine_item, parent, false))
      TYPE_SWITCH -> SwitchHolder(inflater.inflate(R.layout.settings_switch_item, parent, false))
      else -> BlurStrengthHolder(inflater.inflate(R.layout.settings_slider_item, parent, false))
    }
  }

  @Override
  override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
    val first = position == 0 || getItem(position - 1) is SettingsRow.Header
    val last = position == itemCount - 1 || getItem(position + 1) is SettingsRow.Header
    when (val row = getItem(position)) {
      is SettingsRow.Header -> (holder as HeaderHolder).bind(row)
      is SettingsRow.Engine -> (holder as EngineHolder).bind(row, first, last)
      is SettingsRow.Switch -> (holder as SwitchHolder).bind(row, first, last)
      is SettingsRow.BlurStrength -> (holder as BlurStrengthHolder).bind(row, first, last)
    }
  }

  private class HeaderHolder(view: View) : RecyclerView.ViewHolder(view) {
    private val mTitle = view as TextView

    fun bind(row: SettingsRow.Header) {
      mTitle.setText(row.title)
    }
  }

  private inner class EngineHolder(view: View) : RecyclerView.ViewHolder(view) {
    private val mCard = view as MaterialCardView
    private val mMonogram = view.findViewById<TextView>(R.id.monogram)
    private val mTitle = view.findViewById<TextView>(R.id.title)
    private val mSummary = view.findViewById<TextView>(R.id.summary)
    private val mRadio = view.findViewById<MaterialRadioButton>(R.id.radio)
    private val mEdit = view.findViewById<MaterialButton>(R.id.edit_btn)

    fun bind(row: SettingsRow.Engine, first: Boolean, last: Boolean) {
      mCard.applySegment(first, last)
      mCard.setCardBackgroundColor(
        MaterialColors.getColor(
          mCard,
          if (row.selected) {
            com.google.android.material.R.attr.colorSecondaryContainer
          } else {
            com.google.android.material.R.attr.colorSurfaceContainer
          }
        )
      )
      mMonogram.text = row.name.take(1).uppercase()
      mTitle.text = row.name
      mSummary.text = row.summary
      mRadio.isChecked = row.selected
      mEdit.visibility = if (row.editable) View.VISIBLE else View.GONE
      mEdit.setOnClickListener { mCallbacks.onEditCustomEngine() }
      mCard.setOnClickListener { mCallbacks.onEngineClicked(row.engineId) }
    }
  }

  private inner class SwitchHolder(view: View) : RecyclerView.ViewHolder(view) {
    private val mCard = view as MaterialCardView
    private val mTitle = view.findViewById<TextView>(R.id.title)
    private val mSummary = view.findViewById<TextView>(R.id.summary)
    private val mSwitch = view.findViewById<MaterialSwitch>(R.id.switch_widget)

    fun bind(row: SettingsRow.Switch, first: Boolean, last: Boolean) {
      mCard.applySegment(first, last)
      mTitle.setText(row.title)
      mSummary.setText(row.summary)
      mSwitch.isChecked = row.checked
      mCard.setOnClickListener { mCallbacks.onSwitchToggled(row.id, !row.checked) }
    }
  }

  private inner class BlurStrengthHolder(view: View) : RecyclerView.ViewHolder(view) {
    private val mCard = view as MaterialCardView
    private val mSummary = view.findViewById<TextView>(R.id.summary)
    private val mSlider = view.findViewById<Slider>(R.id.slider)

    init {
      mSlider.addOnSliderTouchListener(
        object : Slider.OnSliderTouchListener {
          override fun onStartTrackingTouch(slider: Slider) {}

          override fun onStopTrackingTouch(slider: Slider) {
            mCallbacks.onBlurRadiusChanged(slider.value.toInt())
          }
        }
      )
    }

    fun bind(row: SettingsRow.BlurStrength, first: Boolean, last: Boolean) {
      mCard.applySegment(first, last)
      mSummary.setText(
        if (row.available) R.string.blur_strength_summary else R.string.blur_unavailable_summary
      )
      mSlider.value = snapToStep(row.radiusDp)
      mSlider.isEnabled = row.enabled
    }

    private fun snapToStep(radiusDp: Int): Float {
      val step = mSlider.stepSize
      return (Math.round(radiusDp.coerceIn(0, MAX_BLUR_DP) / step) * step).coerceIn(
        mSlider.valueFrom,
        mSlider.valueTo
      )
    }
  }

  /** Puts a small gap between the cards of a group. */
  class GapDecoration(private val mGap: Int) : RecyclerView.ItemDecoration() {
    override fun getItemOffsets(
      outRect: Rect,
      view: View,
      parent: RecyclerView,
      state: RecyclerView.State
    ) {
      val holder = parent.getChildViewHolder(view)
      if (holder.bindingAdapterPosition > 0 && holder !is HeaderHolder) {
        outRect.top = mGap
      }
    }
  }

  private companion object {
    const val TYPE_HEADER = 0
    const val TYPE_ENGINE = 1
    const val TYPE_SWITCH = 2
    const val TYPE_BLUR_STRENGTH = 3
    const val MAX_BLUR_DP = 100

    val DIFF =
      object : DiffUtil.ItemCallback<SettingsRow>() {
        override fun areItemsTheSame(oldItem: SettingsRow, newItem: SettingsRow): Boolean =
          oldItem.key == newItem.key

        override fun areContentsTheSame(oldItem: SettingsRow, newItem: SettingsRow): Boolean =
          oldItem == newItem
      }
  }
}

/** Gives this card large corners on the outside of its group and small ones next to neighbours. */
private fun MaterialCardView.applySegment(first: Boolean, last: Boolean) {
  val outer = resources.getDimension(R.dimen.settings_corner_outer)
  val inner = resources.getDimension(R.dimen.settings_corner_inner)
  shapeAppearanceModel =
    shapeAppearanceModel
      .toBuilder()
      .setTopLeftCornerSize(if (first) outer else inner)
      .setTopRightCornerSize(if (first) outer else inner)
      .setBottomLeftCornerSize(if (last) outer else inner)
      .setBottomRightCornerSize(if (last) outer else inner)
      .build()
}
