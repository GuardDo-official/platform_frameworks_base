package com.android.systemui.statusbar.chips.temporaryaccess.ui.viewmodel

import android.content.ContentResolver
import android.content.Context
import com.android.systemui.dagger.SysUISingleton
import com.android.systemui.dagger.qualifiers.Application
import com.android.systemui.statusbar.chips.ui.model.OngoingActivityChipModel
import com.android.systemui.statusbar.chips.ui.viewmodel.OngoingActivityChipViewModel
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Stub. The temporary-access chip is inert in this build: it never activates and
 * never broadcasts.
 */
@SysUISingleton
class TemporaryAccessChipViewModel
    @Inject
    constructor(
        @Application private val applicationScope: CoroutineScope,
        private val contentResolver: ContentResolver,
        @Application private val context: Context,
    ) : OngoingActivityChipViewModel {
        override val chip: StateFlow<OngoingActivityChipModel> =
            MutableStateFlow(OngoingActivityChipModel.Inactive())
    }
