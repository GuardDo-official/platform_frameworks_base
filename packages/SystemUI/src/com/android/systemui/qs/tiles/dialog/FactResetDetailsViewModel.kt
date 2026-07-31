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

package com.android.systemui.qs.tiles.dialog

import android.content.Context
import com.android.systemui.plugins.qs.TileDetailsViewModel
import com.android.systemui.res.R
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject

class FactResetDetailsViewModel
    @AssistedInject
    constructor(
        @Assisted private val context: Context,
    ) : TileDetailsViewModel {
        override val title: String
            get() = context.getString(R.string.quick_settings_factreset_label)

        override val subTitle: String
            get() = context.getString(R.string.quick_settings_factreset_warning)

        override fun clickOnSettingsButton() {
            // Factory reset doesn't have settings
        }

        fun onResetClick() {
            // No-op stub.
        }

        @AssistedFactory
        fun interface Factory {
            fun create(context: Context): FactResetDetailsViewModel
        }
    }
