/*
 * Copyright (C) 2021 The Android Open Source Project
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

import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.ContextThemeWrapper
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Space
import com.android.internal.jank.InteractionJankMonitor
import com.android.systemui.animation.DialogCuj
import com.android.systemui.animation.DialogTransitionAnimator
import com.android.systemui.animation.Expandable
import com.android.systemui.dagger.SysUISingleton
import com.android.systemui.res.R
import com.android.systemui.shade.domain.interactor.ShadeDialogContextInteractor
import com.android.systemui.statusbar.phone.SystemUIDialog
import javax.inject.Inject

private const val TAG = "FactResetDialogManager"
private val DEBUG = Log.isLoggable(TAG, Log.DEBUG)

@SysUISingleton
class FactResetDialogManager
@Inject
constructor(
    private val dialogTransitionAnimator: DialogTransitionAnimator,
    private val shadeDialogContextInteractor: ShadeDialogContextInteractor,
    private val systemUIDialogFactory: SystemUIDialog.Factory,
    private val factResetDetailsViewModelFactory: FactResetDetailsViewModel.Factory,
) {

    fun getDialogContext() = shadeDialogContextInteractor.context

    companion object {
        private const val INTERACTION_JANK_TAG = "factreset"
        private const val COUNTDOWN_SECONDS = 3
        var dialog: SystemUIDialog? = null
        private var countDownTimer: CountDownTimer? = null
    }

    /**
     * Delegate that builds the FactReset confirmation dialog. Mirrors the
     * [InternetDialogManager.InternetDialogDelegate] pattern: the dialog is created through
     * [SystemUIDialog.Factory] and its content/lifecycle are driven by this delegate instead of the
     * deprecated [SystemUIDialog] constructor.
     */
    private inner class FactResetDialogDelegate(
        private val viewModel: FactResetDetailsViewModel,
    ) : SystemUIDialog.Delegate {

        override fun createDialog(): SystemUIDialog =
            systemUIDialogFactory.create(this, getDialogContext())

        // beforeCreate runs before AlertDialog.installContent(), so this is where the title/message/
        // custom view have to be set for them to be picked up.
        override fun beforeCreate(dialog: SystemUIDialog, savedInstanceState: Bundle?) {
            val context = dialog.context
            val destroyLabel = context.getString(R.string.quick_settings_factreset_dialog_destroy)
            val countdownLabel = { s: Int ->
                context.getString(R.string.quick_settings_factreset_dialog_destroy_countdown, s)
            }

            val dp = context.resources.displayMetrics.density
            val dp16 = (16 * dp).toInt()
            val dp8 = (8 * dp).toInt()

            // Build the button row ourselves so ButtonBarLayout is never involved.
            // Close (left) | spacer | Destroy (right)
            val destroyBtn = Button(
                ContextThemeWrapper(context, R.style.Widget_Dialog_Button_Destroy),
                null, 0,
            ).apply {
                text = destroyLabel
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    0f,
                )
            }

            val closeBtn = Button(
                ContextThemeWrapper(context, R.style.Widget_Dialog_Button_BorderButton),
                null, 0,
            ).apply {
                text = context.getString(R.string.quick_settings_close_user_panel)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    0f,
                )
            }

            val buttonRow = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                setPaddingRelative(dp16, dp8, dp16, dp16)
                addView(closeBtn)
                addView(Space(context), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                addView(destroyBtn)
            }

            dialog.setTitle(viewModel.title)
            dialog.setMessage(viewModel.subTitle)
            dialog.setView(buttonRow)

            closeBtn.setOnClickListener { dialog.dismiss() }

            destroyBtn.setOnClickListener {
                destroyBtn.isEnabled = false
                countDownTimer = object : CountDownTimer(COUNTDOWN_SECONDS * 1000L, 1000L) {
                    override fun onTick(millisUntilFinished: Long) {
                        destroyBtn.text = countdownLabel(((millisUntilFinished + 999) / 1000).toInt())
                    }
                    override fun onFinish() {
                        viewModel.onResetClick()
                        dialog.dismiss()
                    }
                }.start()
            }
        }

        override fun onStop(dialog: SystemUIDialog) {
            countDownTimer?.cancel()
            countDownTimer = null
            destroyDialog()
        }
    }

    fun create(expandable: Expandable?) {
        if (dialog != null) {
            if (DEBUG) {
                Log.d(TAG, "FactResetDialog is showing, do not create it twice.")
            }
            return
        }

        val viewModel = factResetDetailsViewModelFactory.create(getDialogContext())
        val delegate = FactResetDialogDelegate(viewModel)
        dialog = delegate.createDialog()

        val controller = expandable?.dialogTransitionController(
            DialogCuj(InteractionJankMonitor.CUJ_SHADE_DIALOG_OPEN, INTERACTION_JANK_TAG)
        )

        controller?.let {
            dialogTransitionAnimator.show(
                dialog!!,
                it,
                animateBackgroundBoundsChange = true,
            )
        } ?: dialog?.show()
    }

    // Equivalent to InternetDialogManager.destroyDialog():
    // saves the reference first, nulls the manager ref, then dismisses via saved ref —
    // same pattern AOSP achieves via two separate references (Manager.dialog + Delegate.mDialog).
    fun destroyDialog() {
        if (DEBUG) {
            Log.d(TAG, "destroyDialog")
        }
        val dialogToDestroy = dialog
        dialog = null
        dialogToDestroy?.dismiss()
    }
}
