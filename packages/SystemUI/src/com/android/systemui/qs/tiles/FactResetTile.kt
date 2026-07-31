/*
 * Copyright (C) 2026 SecureOS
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

package com.android.systemui.qs.tiles

import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.UserHandle
import android.service.quicksettings.Tile
import com.android.internal.logging.MetricsLogger
import com.android.internal.logging.nano.MetricsProto.MetricsEvent
import com.android.systemui.animation.Expandable
import com.android.systemui.dagger.qualifiers.Background
import com.android.systemui.dagger.qualifiers.Main
import com.android.systemui.plugins.ActivityStarter
import com.android.systemui.plugins.FalsingManager
import com.android.systemui.plugins.qs.QSTile.BooleanState
import com.android.systemui.plugins.qs.QSTile.Icon
import com.android.systemui.plugins.qs.TileDetailsViewModel
import com.android.systemui.plugins.statusbar.StatusBarStateController
import com.android.systemui.qs.QSHost
import com.android.systemui.qs.QsEventLogger
import com.android.systemui.qs.logging.QSLogger
import com.android.systemui.qs.tiles.dialog.FactResetDetailsViewModel
import com.android.systemui.qs.tiles.dialog.FactResetDialogManager
import com.android.systemui.qs.tileimpl.QSTileImpl
import com.android.systemui.res.R
import javax.inject.Inject

class FactResetTile
    @Inject
    constructor(
        host: QSHost,
        uiEventLogger: QsEventLogger,
        @Background backgroundLooper: Looper,
        @Main private val mainHandler: Handler,
        falsingManager: FalsingManager,
        metricsLogger: MetricsLogger,
        statusBarStateController: StatusBarStateController,
        activityStarter: ActivityStarter,
        qsLogger: QSLogger,
        private val factResetDialogManager: FactResetDialogManager,
        private val factResetDetailsViewModelFactory: FactResetDetailsViewModel.Factory,
    ) : QSTileImpl<BooleanState>(
            host,
            uiEventLogger,
            backgroundLooper,
            mainHandler,
            falsingManager,
            metricsLogger,
            statusBarStateController,
            activityStarter,
            qsLogger,
        ) {
        private var icon: Icon? = null

        override fun newTileState(): BooleanState =
            BooleanState().apply {
                forceExpandIcon = true
            }

        override fun handleClick(expandable: Expandable?) {
            // No-op stub.
        }

        override fun getLongClickIntent(): Intent? = null

        override fun getDetailsViewModel(): TileDetailsViewModel =
            factResetDetailsViewModelFactory.create(mContext)

        override fun getTileLabel(): CharSequence = mContext.getString(R.string.quick_settings_factreset_label)

        override fun getMetricsCategory(): Int = MetricsEvent.AYOS

        override fun isAvailable(): Boolean = mHost.userContext.userId == UserHandle.USER_SYSTEM

        override fun handleUpdateState(
            state: BooleanState,
            arg: Any?,
        ) {
            state.state = Tile.STATE_AYSECURITY
            // No long-press target (getLongClickIntent() == null); without this the base
            // QSTileImpl.handleLongClick() would start an activity from a null Intent and crash.
            state.handlesLongClick = false
            if (icon == null) {
                icon = maybeLoadResourceIcon(R.drawable.ic_del_new)
            }
            state.icon = icon
            state.label = mContext.getString(R.string.quick_settings_factreset_label)
            state.secondaryLabel = mContext.getString(R.string.quick_settings_factreset_seclabel)
        }

        companion object {
            const val TILE_SPEC = "factreset"
        }
    }
