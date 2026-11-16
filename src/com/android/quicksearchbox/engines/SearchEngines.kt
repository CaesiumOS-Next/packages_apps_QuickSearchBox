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

import com.android.quicksearchbox.SearchSettings

/** The search providers QSB knows about. Google is the default. */
object SearchEngines {
  const val GOOGLE_ID = "google"
  const val CUSTOM_ID = "custom"

  val GOOGLE =
    SearchEngine(
      id = GOOGLE_ID,
      name = "Google",
      // Searches for Google are routed through SearchBaseUrlHelper so that the country-specific
      // domain keeps working; this template is only the fallback and what the UI shows.
      searchUrl = "https://www.google.com/search?hl={language}&q={searchTerms}",
      suggestUrl = "https://www.google.com/complete/search?hl={language}&client=android&q={searchTerms}",
    )

  /** All built-in providers, in the order they are listed in settings. */
  val BUILT_IN: List<SearchEngine> =
    listOf(
      GOOGLE,
      SearchEngine(
        id = "duckduckgo",
        name = "DuckDuckGo",
        searchUrl = "https://duckduckgo.com/?q={searchTerms}",
        suggestUrl = "https://duckduckgo.com/ac/?type=list&q={searchTerms}",
      ),
      SearchEngine(
        id = "bing",
        name = "Bing",
        searchUrl = "https://www.bing.com/search?q={searchTerms}",
        suggestUrl = "https://www.bing.com/osjson.aspx?query={searchTerms}",
      ),
      SearchEngine(
        id = "brave",
        name = "Brave Search",
        searchUrl = "https://search.brave.com/search?q={searchTerms}",
        suggestUrl = "https://search.brave.com/api/suggest?rich=false&q={searchTerms}",
      ),
      SearchEngine(
        id = "ecosia",
        name = "Ecosia",
        searchUrl = "https://www.ecosia.org/search?q={searchTerms}",
        suggestUrl = "https://ac.ecosia.org/autocomplete?type=list&q={searchTerms}",
      ),
      SearchEngine(
        id = "startpage",
        name = "Startpage",
        searchUrl = "https://www.startpage.com/sp/search?query={searchTerms}",
        suggestUrl = "https://www.startpage.com/osuggestions?q={searchTerms}",
      ),
      SearchEngine(
        id = "qwant",
        name = "Qwant",
        searchUrl = "https://www.qwant.com/?q={searchTerms}",
        suggestUrl = "https://api.qwant.com/api/suggest/?client=opensearch&q={searchTerms}",
      ),
      SearchEngine(
        id = "yahoo",
        name = "Yahoo",
        searchUrl = "https://search.yahoo.com/search?p={searchTerms}",
        suggestUrl =
          "https://search.yahoo.com/sugg/ff?output=fxjson&appid=ffd&command={searchTerms}",
      ),
      SearchEngine(
        id = "yandex",
        name = "Yandex",
        searchUrl = "https://yandex.com/search/?text={searchTerms}",
        suggestUrl = "https://suggest.yandex.com/suggest-ff.cgi?part={searchTerms}",
      ),
      SearchEngine(
        id = "baidu",
        name = "Baidu",
        searchUrl = "https://www.baidu.com/s?wd={searchTerms}",
        suggestUrl = null,
      ),
    )

  /** Looks up a built-in provider by id. */
  fun findBuiltIn(id: String?): SearchEngine? = BUILT_IN.firstOrNull { it.id == id }

  /**
   * The provider the user picked. Falls back to Google if the stored id is unknown, or if "custom"
   * was selected but no custom provider is stored.
   */
  @JvmStatic
  fun selected(settings: SearchSettings): SearchEngine {
    val id = settings.searchEngineId
    if (id == CUSTOM_ID) {
      return settings.customSearchEngine ?: GOOGLE
    }
    return findBuiltIn(id) ?: GOOGLE
  }

  /**
   * Validates a user-entered URL template and returns it in canonical form, or `null` if it is not
   * usable. Accepts `%s` as a synonym of [SearchEngine.QUERY_PLACEHOLDER]. Only https is accepted,
   * because queries are private.
   */
  fun normalizeTemplate(raw: String): String? {
    val template = raw.trim().replace("%s", SearchEngine.QUERY_PLACEHOLDER)
    if (!template.startsWith("https://", ignoreCase = true)) return null
    if (!template.contains(SearchEngine.QUERY_PLACEHOLDER)) return null
    // Must have a host, i.e. something between "https://" and the next separator.
    val host = template.substring("https://".length).substringBefore('/').substringBefore('?')
    if (host.isEmpty() || host.contains(SearchEngine.QUERY_PLACEHOLDER)) return null
    return template
  }
}
