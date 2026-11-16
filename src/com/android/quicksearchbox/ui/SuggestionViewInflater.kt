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

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.android.quicksearchbox.Suggestion

/**
 * Suggestion view factory that inflates views from XML.
 *
 * @param viewType The unique type of views inflated by this factory.
 * @param layoutId Resource ID of the layout to use. Its root must be a [SuggestionView].
 */
open class SuggestionViewInflater(private val mViewType: String, private val mLayoutId: Int) :
  SuggestionViewFactory {

  override val suggestionViewTypes: Collection<String>
    get() = listOf(mViewType)

  override fun createView(viewType: String, parent: ViewGroup): View {
    // Inflate with the parent's context so that the views pick up the theme of the activity they
    // are shown in, including dynamic colors.
    val view = LayoutInflater.from(parent.context).inflate(mLayoutId, parent, false)
    require(view is SuggestionView) { "Not a SuggestionView: $view" }
    return view
  }

  override fun getViewType(suggestion: Suggestion?): String {
    return mViewType
  }

  override fun canCreateView(suggestion: Suggestion?): Boolean {
    return true
  }
}
