@file:Suppress("MagicNumber") // layout: dp sizes

package app.morphe.extension.shared.ui

import android.app.Activity
import android.app.Dialog
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.LinearLayout
import android.widget.ScrollView
import app.morphe.extension.shared.patches.PhenotypeFlagManager
import app.morphe.extension.shared.settings.MorpheUiPrimitives
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme

/** A full-screen page: a top bar over a scrolling list of [ListRows]. */
class ListPage(private val activity: Activity, private val theme: Theme) {
    val rows = ListRows(activity, theme)
    private val dialog = Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar)
    private val list =
        LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, rows.dip(24))
        }

    fun add(view: View) {
        list.addView(view)
    }

    fun add(view: View, params: LinearLayout.LayoutParams) {
        list.addView(view, params)
    }

    fun show(title: String, subtitle: String?, onClosed: () -> Unit) {
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val topBar = rows.topBar(title, subtitle) { dialog.dismiss() }
        val root =
            LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(theme.surface)
                addView(topBar)
                addView(
                    ScrollView(activity).apply { addView(list) },
                    LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f),
                )
            }
        MorpheUiPrimitives.applyEdgeToEdgeInsets(
            root,
            topBar,
            list,
            0,
            rows.dip(4),
            rows.dip(24),
            MorpheUiPrimitives.resolveFallbackStatusBarHeight(
                activity,
                activity.resources.displayMetrics.density,
            ),
        )
        dialog.window?.let { MorpheUiPrimitives.applyWindowChrome(it, theme) }
        dialog.setContentView(root)
        dialog.setOnDismissListener {
            if (PhenotypeFlagManager.getCurrentOpenDialog() == dialog) {
                PhenotypeFlagManager.setCurrentOpenDialog(null)
            }
            onClosed()
        }
        dialog.show()
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
        )
        PhenotypeFlagManager.setCurrentOpenDialog(dialog)
    }

    fun dismiss() {
        dialog.dismiss()
    }
}
