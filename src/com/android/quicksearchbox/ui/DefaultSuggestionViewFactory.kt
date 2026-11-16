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
import com.android.quicksearchbox.Suggestion
import java.util.LinkedList

/** Suggestion view factory for web search suggestions. */
class DefaultSuggestionViewFactory : SuggestionViewFactory {
  private val mFactories: LinkedList<SuggestionViewFactory> = LinkedList<SuggestionViewFactory>()
  private val mDefaultFactory: SuggestionViewFactory = DefaultSuggestionView.Factory()
  private var mViewTypes: HashSet<String>? = null

  init {
    mFactories.addFirst(WebSearchSuggestionView.Factory())
  }

  override val suggestionViewTypes: Collection<String>
    get() {
      var types = mViewTypes
      if (types == null) {
        types = hashSetOf()
        types.addAll(mDefaultFactory.suggestionViewTypes)
        for (factory in mFactories) {
          types.addAll(factory.suggestionViewTypes)
        }
        mViewTypes = types
      }
      return types
    }

  override fun createView(viewType: String, parent: ViewGroup): View {
    for (factory in mFactories) {
      if (factory.suggestionViewTypes.contains(viewType)) {
        return factory.createView(viewType, parent)
      }
    }
    return mDefaultFactory.createView(viewType, parent)
  }

  override fun getViewType(suggestion: Suggestion?): String {
    for (factory in mFactories) {
      if (factory.canCreateView(suggestion)) {
        return factory.getViewType(suggestion)!!
      }
    }
    return mDefaultFactory.getViewType(suggestion)!!
  }

  override fun canCreateView(suggestion: Suggestion?): Boolean {
    return true
  }
}
