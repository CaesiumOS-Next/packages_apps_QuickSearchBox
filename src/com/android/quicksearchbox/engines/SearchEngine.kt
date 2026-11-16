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

package com.android.quicksearchbox.engines

import com.android.quicksearchbox.google.GoogleSearch
import java.net.URLEncoder
import java.util.Locale

/**
 * A web search provider.
 *
 * URLs are OpenSearch-style templates. [QUERY_PLACEHOLDER] is replaced with the URL-encoded query,
 * and [LANGUAGE_PLACEHOLDER] with the language tag of the current locale.
 *
 * @param suggestUrl Template for a suggestions endpoint that returns the de-facto standard
 * OpenSearch suggestions JSON (`["query", ["suggestion", ...], ...]`), or `null` if the provider
 * has no such endpoint.
 */
data class SearchEngine(
  val id: String,
  val name: String,
  val searchUrl: String,
  val suggestUrl: String?,
) {
  val isGoogle: Boolean
    get() = id == SearchEngines.GOOGLE_ID

  val isCustom: Boolean
    get() = id == SearchEngines.CUSTOM_ID

  /** The host that results are served from, for display. */
  val host: String?
    get() = Regex("^https?://([^/?#]+)").find(searchUrl)?.groupValues?.get(1)

  fun buildSearchUrl(query: String): String = fill(searchUrl, query)

  fun buildSuggestUrl(query: String): String? = suggestUrl?.let { fill(it, query) }

  private fun fill(template: String, query: String): String =
    template
      .replace(LANGUAGE_PLACEHOLDER, GoogleSearch.getLanguage(Locale.getDefault()))
      .replace(QUERY_PLACEHOLDER, URLEncoder.encode(query, "UTF-8"))

  companion object {
    const val QUERY_PLACEHOLDER = "{searchTerms}"
    const val LANGUAGE_PLACEHOLDER = "{language}"
  }
}
