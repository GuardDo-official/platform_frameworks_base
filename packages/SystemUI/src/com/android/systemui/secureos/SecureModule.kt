/*
 * Copyright (C) 2023 SecureOS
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

package com.android.systemui.secureos

import com.android.systemui.qs.QsEventLogger
import com.android.systemui.qs.pipeline.shared.TileSpec
import com.android.systemui.qs.shared.model.TileCategory
import com.android.systemui.qs.tileimpl.QSTileImpl
import com.android.systemui.qs.tiles.FactResetTile
import com.android.systemui.qs.tiles.RemoveAppsTile
import com.android.systemui.qs.tiles.base.shared.model.QSTileConfig
import com.android.systemui.qs.tiles.base.shared.model.QSTilePolicy
import com.android.systemui.qs.tiles.base.shared.model.QSTileUIConfig
import com.android.systemui.qs.tiles.base.ui.viewmodel.QSTileViewModel
import com.android.systemui.qs.tiles.base.ui.viewmodel.QSTileViewModelFactory
import com.android.systemui.qs.tiles.base.ui.viewmodel.StubQSTileViewModel
import com.android.systemui.res.R

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.multibindings.IntoMap
import dagger.multibindings.StringKey

@Module
interface SecureModule {

    /** Inject FactResetTile into tileMap in QSModule */
    @Binds
    @IntoMap
    @StringKey(FactResetTile.TILE_SPEC)
    fun bindFactResetTile(factResetTile: FactResetTile): QSTileImpl<*>

    /** Inject RemoveAppsTile into tileMap in QSModule */
    @Binds
    @IntoMap
    @StringKey(RemoveAppsTile.TILE_SPEC)
    fun bindRemoveAppsTile(removeAppsTile: RemoveAppsTile): QSTileImpl<*>

    companion object {
        @Provides
        @IntoMap
        @StringKey(FactResetTile.TILE_SPEC)
        fun provideFactResetTileConfig(uiEventLogger: QsEventLogger): QSTileConfig {
            return QSTileConfig(
                tileSpec = TileSpec.create(FactResetTile.TILE_SPEC),
                uiConfig = QSTileUIConfig.Resource(
                    iconRes = R.drawable.ic_del_new,
                    labelRes = R.string.quick_settings_factreset_label
                ),
                instanceId = uiEventLogger.getNewInstanceId(),
                category = TileCategory.UTILITIES
            )
        }

        @Provides
        @IntoMap
        @StringKey(FactResetTile.TILE_SPEC)
        fun provideFactResetTileViewModel(): QSTileViewModel = StubQSTileViewModel

        @Provides
        @IntoMap
        @StringKey(RemoveAppsTile.TILE_SPEC)
        fun provideRemoveAppsTileConfig(uiEventLogger: QsEventLogger): QSTileConfig {
            return QSTileConfig(
                tileSpec = TileSpec.create(RemoveAppsTile.TILE_SPEC),
                uiConfig = QSTileUIConfig.Resource(
                    iconRes = R.drawable.ink_eraser,
                    labelRes = R.string.quick_settings_removeapps_label
                ),
                instanceId = uiEventLogger.getNewInstanceId(),
                category = TileCategory.UTILITIES
            )
        }

        @Provides
        @IntoMap
        @StringKey(RemoveAppsTile.TILE_SPEC)
        fun provideRemoveAppsTileViewModel(): QSTileViewModel = StubQSTileViewModel
    }
}
