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
import android.content.DialogInterface
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import com.android.quicksearchbox.R
import com.android.quicksearchbox.engines.SearchEngine
import com.android.quicksearchbox.engines.SearchEngines
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

/** Dialog for adding, editing and removing the user's own search provider. */
object CustomEngineDialog {
  /**
   * Shows the dialog.
   *
   * @param existing The provider being edited, or `null` to add one.
   * @param onSaved Called with the new provider when the user saves valid input.
   * @param onRemoved Called when the user removes the existing provider.
   */
  fun show(
    activity: Activity,
    existing: SearchEngine?,
    onSaved: (SearchEngine) -> Unit,
    onRemoved: () -> Unit
  ) {
    val content = LayoutInflater.from(activity).inflate(R.layout.dialog_custom_engine, null)
    val nameLayout = content.findViewById<TextInputLayout>(R.id.name_layout)
    val nameField = content.findViewById<TextInputEditText>(R.id.name)
    val searchLayout = content.findViewById<TextInputLayout>(R.id.search_url_layout)
    val searchField = content.findViewById<TextInputEditText>(R.id.search_url)
    val suggestLayout = content.findViewById<TextInputLayout>(R.id.suggest_url_layout)
    val suggestField = content.findViewById<TextInputEditText>(R.id.suggest_url)
    nameField.setText(existing?.name)
    searchField.setText(existing?.searchUrl)
    suggestField.setText(existing?.suggestUrl)

    val builder =
      MaterialAlertDialogBuilder(activity)
        .setTitle(R.string.custom_engine_title)
        .setView(content)
        .setPositiveButton(R.string.custom_engine_save, null)
        .setNegativeButton(android.R.string.cancel, null)
    if (existing != null) {
      builder.setNeutralButton(R.string.custom_engine_remove) { _, _ -> onRemoved() }
    }
    val dialog: AlertDialog = builder.create()
    dialog.show()

    // Set the listener after show() so that invalid input keeps the dialog open.
    dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
      val name = nameField.text?.toString().orEmpty().trim()
      val searchUrl = SearchEngines.normalizeTemplate(searchField.text?.toString().orEmpty())
      val suggestRaw = suggestField.text?.toString().orEmpty().trim()
      val suggestUrl = if (suggestRaw.isEmpty()) null else SearchEngines.normalizeTemplate(suggestRaw)

      nameLayout.error = if (name.isEmpty()) activity.getString(R.string.custom_engine_name_error) else null
      searchLayout.error =
        if (searchUrl == null) activity.getString(R.string.custom_engine_url_error) else null
      suggestLayout.error =
        if (suggestRaw.isNotEmpty() && suggestUrl == null) {
          activity.getString(R.string.custom_engine_url_error)
        } else {
          null
        }

      if (name.isNotEmpty() && searchUrl != null && (suggestRaw.isEmpty() || suggestUrl != null)) {
        onSaved(SearchEngine(SearchEngines.CUSTOM_ID, name, searchUrl, suggestUrl))
        dialog.dismiss()
      }
    }
  }
}
