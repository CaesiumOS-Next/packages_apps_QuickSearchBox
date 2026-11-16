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

import android.content.ComponentName
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Handler
import android.util.Log
import com.android.quicksearchbox.Config
import com.android.quicksearchbox.R
import com.android.quicksearchbox.SearchSettings
import com.android.quicksearchbox.Source
import com.android.quicksearchbox.SourceResult
import com.android.quicksearchbox.google.AbstractGoogleSource
import com.android.quicksearchbox.google.AbstractGoogleSourceResult
import com.android.quicksearchbox.google.GoogleSearch
import com.android.quicksearchbox.SuggestionCursor
import com.android.quicksearchbox.util.NamedTaskExecutor
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import org.json.JSONArray
import org.json.JSONException

/**
 * Web suggestion source for whichever [SearchEngine] the user has selected. Google is the default.
 *
 * The provider is looked up on every query, so changing it in settings takes effect immediately.
 */
class SearchEngineSuggestClient(
  context: Context?,
  uiThread: Handler?,
  iconLoader: NamedTaskExecutor,
  config: Config,
  private val settings: SearchSettings
) : AbstractGoogleSource(context, uiThread, iconLoader) {
  private val mConnectTimeout: Int = config.httpConnectTimeout

  private val engine: SearchEngine
    get() = SearchEngines.selected(settings)

  override val intentComponent: ComponentName
    get() = ComponentName(context!!, GoogleSearch::class.java)

  override val label: CharSequence
    get() = engine.name

  override val hint: CharSequence
    get() = context!!.getString(R.string.search_hint_format, engine.name)

  override val settingsDescription: CharSequence
    get() = context!!.getString(R.string.search_suggestions_description, engine.name)

  override val sourceIconResource: Int
    get() = if (engine.isGoogle) R.mipmap.google_icon else R.mipmap.search_app_icon

  override fun queryInternal(query: String?): SourceResult? {
    return fetch(query)
  }

  override fun queryExternal(query: String?): SourceResult? {
    return fetch(query)
  }

  /**
   * Queries the selected provider for suggestions for a search term. Returns a cursor containing
   * suggestions ordered by best match, or `null` if there are none, suggestions are turned off, or
   * the provider has no suggestions endpoint.
   */
  private fun fetch(query: String?): SourceResult? {
    if (query.isNullOrEmpty() || !settings.showWebSuggestions) {
      return null
    }
    val suggestUrl = engine.buildSuggestUrl(query) ?: return null
    if (!isNetworkConnected) {
      Log.i(LOG_TAG, "Not connected to network.")
      return null
    }
    var connection: HttpURLConnection? = null
    try {
      if (DBG) Log.d(LOG_TAG, "Sending request: $suggestUrl")
      connection = URI.create(suggestUrl).toURL().openConnection() as HttpURLConnection
      connection.connectTimeout = mConnectTimeout
      connection.readTimeout = mConnectTimeout
      connection.requestMethod = "GET"
      connection.doInput = true
      connection.setRequestProperty("User-Agent", USER_AGENT)
      if (connection.responseCode != HttpURLConnection.HTTP_OK) {
        if (DBG) Log.d(LOG_TAG, "Request failed " + connection.responseMessage)
        return null
      }
      val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }

      // The response is OpenSearch suggestions JSON: an array whose second element holds the
      // suggestions and whose optional third element holds a description for each of them.
      val results = JSONArray(body)
      val suggestions = results.getJSONArray(1)
      if (DBG) Log.d(LOG_TAG, "Got " + suggestions.length() + " results")
      return EngineSuggestCursor(this, query, suggestions, results.optJSONArray(2))
    } catch (e: IOException) {
      Log.w(LOG_TAG, "Error", e)
    } catch (e: JSONException) {
      Log.w(LOG_TAG, "Error", e)
    } catch (e: IllegalArgumentException) {
      // A malformed URL template, which can only come from a custom provider.
      Log.w(LOG_TAG, "Bad suggestions URL", e)
    } finally {
      connection?.disconnect()
    }
    return null
  }

  override fun refreshShortcut(shortcutId: String?, extraData: String?): SuggestionCursor? {
    return null
  }

  private val isNetworkConnected: Boolean
    get() {
      val manager = context?.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
      val capabilities = manager.getNetworkCapabilities(manager.activeNetwork)
      return capabilities != null &&
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

  private class EngineSuggestCursor(
    source: Source,
    userQuery: String,
    private val suggestions: JSONArray,
    private val details: JSONArray?
  ) : AbstractGoogleSourceResult(source, userQuery) {
    override val count: Int
      get() = suggestions.length()

    override val suggestionQuery: String?
      get() = suggestions.optString(position).takeIf { it.isNotEmpty() }

    override val suggestionText2: String?
      get() = details?.optString(position)?.takeIf { it.isNotEmpty() }
  }

  companion object {
    private const val DBG = false
    private const val LOG_TAG = "QSB.EngineSuggest"
    private val USER_AGENT = "Android/" + Build.VERSION.RELEASE
  }
}
