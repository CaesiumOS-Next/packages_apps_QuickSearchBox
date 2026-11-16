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
import android.graphics.Rect
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.quicksearchbox.R

/** Holds a list of suggestions. */
class SuggestionsView(context: Context, attrs: AttributeSet?) :
  RecyclerView(context, attrs), SuggestionsListView<RecyclerView.Adapter<*>> {
  private var mSuggestionsAdapter: SuggestionsAdapter<RecyclerView.Adapter<*>>? = null
  private var mBackdropClickListener: OnClickListener? = null

  // Taps on the part of the list that has no suggestion on it count as taps on the backdrop.
  private val mTapDetector =
    GestureDetector(
      context,
      object : GestureDetector.SimpleOnGestureListener() {
        override fun onSingleTapUp(e: MotionEvent): Boolean {
          if (findChildViewUnder(e.x, e.y) == null) {
            mBackdropClickListener?.onClick(this@SuggestionsView)
            return true
          }
          return false
        }
      }
    )

  init {
    layoutManager = LinearLayoutManager(context)
    addItemDecoration(GapDecoration(resources.getDimensionPixelSize(R.dimen.suggestion_gap)))
  }

  @Override
  override fun setSuggestionsAdapter(adapter: SuggestionsAdapter<RecyclerView.Adapter<*>>?) {
    mSuggestionsAdapter = adapter
    setAdapter(adapter?.listAdapter)
  }

  @Override
  override fun getSuggestionsAdapter(): SuggestionsAdapter<RecyclerView.Adapter<*>>? {
    return mSuggestionsAdapter
  }

  @Override
  override fun getSelectedItemId(): Long {
    val focused = focusedChild ?: return NO_ID
    val position = findContainingViewHolder(focused)?.bindingAdapterPosition ?: return NO_ID
    // Suggestion IDs are list positions.
    return if (position == NO_POSITION) NO_ID else position.toLong()
  }

  /** Sets the listener to be notified of taps on the area of the list that has no items. */
  fun setBackdropClickListener(listener: OnClickListener?) {
    mBackdropClickListener = listener
  }

  @Override
  override fun onTouchEvent(e: MotionEvent): Boolean {
    mTapDetector.onTouchEvent(e)
    return super.onTouchEvent(e)
  }

  /** Puts a gap between consecutive suggestions. */
  private class GapDecoration(private val mGap: Int) : RecyclerView.ItemDecoration() {
    override fun getItemOffsets(
      outRect: Rect,
      view: View,
      parent: RecyclerView,
      state: RecyclerView.State
    ) {
      if (parent.getChildAdapterPosition(view) > 0) {
        outRect.top = mGap
      }
    }
  }
}
