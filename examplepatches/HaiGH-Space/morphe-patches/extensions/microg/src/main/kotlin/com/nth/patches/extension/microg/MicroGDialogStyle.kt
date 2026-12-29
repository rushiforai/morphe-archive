/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from hxreborn/morphe-patches (extensions/shared/.../gms/MicroGDialogStyle.java).
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package com.nth.patches.extension.microg

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import kotlin.math.roundToInt

internal class MicroGDialogStyle(private val context: Context) {
    private val dark: Boolean =
        (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

    fun theme(): Int =
        if (dark) android.R.style.Theme_DeviceDefault_Dialog_Alert
        else android.R.style.Theme_DeviceDefault_Light_Dialog_Alert

    fun apply(dialog: AlertDialog) {
        dialog.window?.let { window ->
            val surface = GradientDrawable().apply {
                setColor(surfaceContainerHigh())
                cornerRadius = dp(CORNER_DP).toFloat()
            }
            window.setBackgroundDrawable(surface)
            val metrics = context.resources.displayMetrics
            window.setLayout(
                minOf(metrics.widthPixels - 2 * dp(SCREEN_MARGIN_DP), dp(MAX_WIDTH_DP)),
                ViewGroup.LayoutParams.WRAP_CONTENT,
            )
        }
        dialog.findViewById<View>(systemId("contentPanel"))?.minimumHeight = 0
        dialog.findViewById<TextView>(systemId("alertTitle"))?.let { headline ->
            headline.isSingleLine = false
            headline.setTextSize(TypedValue.COMPLEX_UNIT_SP, HEADLINE_SP)
            headline.setTextColor(onSurface())
            headline.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }
        dialog.findViewById<TextView>(android.R.id.message)?.let { body ->
            body.setTextSize(TypedValue.COMPLEX_UNIT_SP, BODY_SP)
            body.setTextColor(onSurfaceVariant())
        }
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.let(::styleAction)
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.let(::styleAction)
    }

    private fun styleAction(action: Button) {
        action.isAllCaps = false
        action.setTextColor(primary())
        action.setTextSize(TypedValue.COMPLEX_UNIT_SP, LABEL_SP)
        action.letterSpacing = LABEL_LETTER_SPACING
        action.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }

    private fun surfaceContainerHigh(): Int = when {
        Build.VERSION.SDK_INT >= 34 -> color(
            android.R.color.system_surface_container_high_light,
            android.R.color.system_surface_container_high_dark,
        )
        Build.VERSION.SDK_INT >= 31 -> color(
            android.R.color.system_neutral1_100,
            android.R.color.system_neutral1_800,
        )
        dark -> 0xFF2B2930.toInt()
        else -> 0xFFECE6F0.toInt()
    }

    private fun onSurface(): Int = when {
        Build.VERSION.SDK_INT >= 34 -> color(
            android.R.color.system_on_surface_light,
            android.R.color.system_on_surface_dark,
        )
        Build.VERSION.SDK_INT >= 31 -> color(
            android.R.color.system_neutral1_900,
            android.R.color.system_neutral1_100,
        )
        dark -> 0xFFE6E0E9.toInt()
        else -> 0xFF1D1B20.toInt()
    }

    private fun onSurfaceVariant(): Int = when {
        Build.VERSION.SDK_INT >= 34 -> color(
            android.R.color.system_on_surface_variant_light,
            android.R.color.system_on_surface_variant_dark,
        )
        Build.VERSION.SDK_INT >= 31 -> color(
            android.R.color.system_neutral2_700,
            android.R.color.system_neutral2_200,
        )
        dark -> 0xFFCAC4D0.toInt()
        else -> 0xFF49454F.toInt()
    }

    private fun primary(): Int = when {
        Build.VERSION.SDK_INT >= 34 -> color(
            android.R.color.system_primary_light,
            android.R.color.system_primary_dark,
        )
        Build.VERSION.SDK_INT >= 31 -> color(
            android.R.color.system_accent1_600,
            android.R.color.system_accent1_200,
        )
        dark -> 0xFFD0BCFF.toInt()
        else -> 0xFF6750A4.toInt()
    }

    private fun color(lightId: Int, darkId: Int): Int =
        context.getColor(if (dark) darkId else lightId)

    private fun dp(value: Float): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value,
            context.resources.displayMetrics,
        ).roundToInt()

    private companion object {
        const val CORNER_DP = 28f
        const val MAX_WIDTH_DP = 560f
        const val SCREEN_MARGIN_DP = 24f
        const val HEADLINE_SP = 24f
        const val BODY_SP = 14f
        const val LABEL_SP = 14f
        const val LABEL_LETTER_SPACING = 0.00714f

        @SuppressLint("DiscouragedApi")
        fun systemId(name: String): Int = Resources.getSystem().getIdentifier(name, "id", "android")
    }
}
