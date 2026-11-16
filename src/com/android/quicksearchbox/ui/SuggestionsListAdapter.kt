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

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.android.quicksearchbox.SuggestionPosition

/** Uses a [Suggestions] object to back a [SuggestionsView]. */
class SuggestionsListAdapter(viewFactory: SuggestionViewFactory) :
  SuggestionsAdapterBase<RecyclerView.Adapter<*>>(viewFactory) {
  private val mAdapter = SuggestionsRecyclerAdapter()

  @get:Override
  override val isEmpty: Boolean
    get() = mAdapter.itemCount == 0

  @Override
  override fun getSuggestion(suggestionId: Long): SuggestionPosition {
    return SuggestionPosition(currentSuggestions, suggestionId.toInt())
  }

  @get:Override
  override val listAdapter: RecyclerView.Adapter<*>
    get() = mAdapter

  @Override
  public override fun notifyDataSetChanged() {
    mAdapter.notifyDataSetChanged()
  }

  @Override
  public override fun notifyDataSetInvalidated() {
    // RecyclerView has no notion of an invalidated data set; with no cursor the count is zero.
    mAdapter.notifyDataSetChanged()
  }

  /** View holder for a suggestion view. */
  class SuggestionViewHolder(view: View) : RecyclerView.ViewHolder(view)

  internal inner class SuggestionsRecyclerAdapter : RecyclerView.Adapter<SuggestionViewHolder>() {
    @Override
    override fun getItemCount(): Int {
      return currentSuggestions?.count ?: 0
    }

    @Override
    override fun getItemViewType(position: Int): Int {
      return getSuggestionViewType(currentSuggestions, position)
    }

    @Override
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SuggestionViewHolder {
      return SuggestionViewHolder(createSuggestionView(viewType, parent))
    }

    @Override
    override fun onBindViewHolder(holder: SuggestionViewHolder, position: Int) {
      bindSuggestionView(holder.itemView, currentSuggestions, position, position.toLong())
      (holder.itemView as? BaseSuggestionView)?.setSegment(position, itemCount)
    }
  }
}
