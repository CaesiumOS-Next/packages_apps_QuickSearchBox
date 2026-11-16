/*
 * Copyright (C) 2022 The Android Open Source Project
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

import android.content.Context
import android.text.TextUtils
import android.util.AttributeSet
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.android.quicksearchbox.R
import com.android.quicksearchbox.Suggestion
import com.google.android.material.card.MaterialCardView

/**
 * Base class for suggestion views.
 *
 * Each suggestion is a Material card. Consecutive suggestions form a segmented list in the Material
 * 3 Expressive style: large corners on the outside of the group, small corners between neighbours.
 */
abstract class BaseSuggestionView(context: Context, attrs: AttributeSet?) :
  MaterialCardView(context, attrs), SuggestionView {
  @JvmField protected var mText1: TextView? = null
  @JvmField protected var mText2: TextView? = null
  @JvmField protected var mIcon1: ImageView? = null
  @JvmField protected var mIcon2: ImageView? = null
  private var mSuggestionId: Long = 0
  private var mAdapter: SuggestionsAdapter<*>? = null
  private var mSegmentState = SEGMENT_UNSET

  @Override
  protected override fun onFinishInflate() {
    super.onFinishInflate()
    mText1 = findViewById<TextView>(R.id.text1)
    mText2 = findViewById<TextView>(R.id.text2)
    mIcon1 = findViewById<ImageView>(R.id.icon1)
    mIcon2 = findViewById<ImageView>(R.id.icon2)
  }

  @Override
  override fun bindAsSuggestion(suggestion: Suggestion?, userQuery: String?) {
    setOnClickListener { onSuggestionClicked() }
  }

  @Override
  override fun bindAdapter(adapter: SuggestionsAdapter<*>?, position: Long) {
    mAdapter = adapter
    mSuggestionId = position
  }

  /**
   * Shapes this card for its place in the list.
   *
   * @param position Position of this suggestion in the list.
   * @param count Number of suggestions in the list.
   */
  fun setSegment(position: Int, count: Int) {
    val first = position == 0
    val last = position == count - 1
    val state = (if (first) SEGMENT_FIRST else 0) or (if (last) SEGMENT_LAST else 0)
    if (state == mSegmentState) return
    mSegmentState = state
    val outer = resources.getDimension(R.dimen.suggestion_corner_outer)
    val inner = resources.getDimension(R.dimen.suggestion_corner_inner)
    shapeAppearanceModel =
      shapeAppearanceModel
        .toBuilder()
        .setTopLeftCornerSize(if (first) outer else inner)
        .setTopRightCornerSize(if (first) outer else inner)
        .setBottomLeftCornerSize(if (last) outer else inner)
        .setBottomRightCornerSize(if (last) outer else inner)
        .build()
  }

  protected fun isFromHistory(suggestion: Suggestion?): Boolean {
    return suggestion?.isSuggestionShortcut == true || suggestion?.isHistorySuggestion == true
  }

  /** Sets the first text line. */
  protected fun setText1(text: CharSequence?) {
    mText1?.setText(text)
  }

  /** Sets the second text line. */
  protected fun setText2(text: CharSequence?) {
    mText2?.setText(text)
    if (TextUtils.isEmpty(text)) {
      mText2?.setVisibility(View.GONE)
    } else {
      mText2?.setVisibility(View.VISIBLE)
    }
  }

  protected fun onSuggestionClicked() {
    mAdapter?.onSuggestionClicked(mSuggestionId)
  }

  protected fun onSuggestionQueryRefineClicked() {
    mAdapter?.onSuggestionQueryRefineClicked(mSuggestionId)
  }

  private companion object {
    const val SEGMENT_UNSET = -1
    const val SEGMENT_FIRST = 1
    const val SEGMENT_LAST = 2
  }
}
