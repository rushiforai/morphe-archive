package app.fdroidbackends.settings

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemSecurityUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.fdroidbackends.extension.FDroidAccentHelper
import app.fdroidbackends.extension.InstallBackendPrefs
import me.zhanghai.compose.preference.preference
import me.zhanghai.compose.preference.preferenceCategory
import java.lang.ref.WeakReference

object SettingsHook {

    @Volatile
    private var lastScopeRef: WeakReference<LazyListScope>? = null

    @Volatile
    private var lastAccentScopeRef: WeakReference<LazyListScope>? = null

    @JvmStatic
    fun addAccentColorSetting(scope: LazyListScope, context: Context) {
        if (lastAccentScopeRef?.get() === scope) return
        lastAccentScopeRef = WeakReference(scope)
        FDroidAccentHelper.ensureLoaded(context)
        scope.preference(
            key = "pref_custom_accent_color",
            title = {
                Text(FDroidAccentHelper.getAccentTitle(context))
            },
            // Blank 24dp slot keeps text aligned directly beneath "Use system colors" without duplicating the palette icon
            icon = {
                Box(modifier = Modifier.size(24.dp))
            },
            summary = {
                val argb = FDroidAccentHelper.getAccentArgb()
                Text(FDroidAccentHelper.getAccentSubtitle(context, argb))
            },
            widgetContainer = {
                val argb = FDroidAccentHelper.getAccentArgb()
                val outlineColor = MaterialTheme.colorScheme.outlineVariant
                val fill = if (argb != 0) Color(argb) else Color.Transparent
                val borderColor = if (argb != 0) outlineColor else MaterialTheme.colorScheme.onSurfaceVariant
                Box(
                    modifier = Modifier
                        .padding(start = 12.dp, end = 4.dp)
                        .size(22.dp)
                        .background(color = fill, shape = CircleShape)
                        .border(width = 1.5.dp, color = borderColor, shape = CircleShape),
                )
            },
            onClick = {
                FDroidAccentHelper.openColorPicker(context)
            },
        )
    }

    @JvmStatic
    fun addInstallerSettings(scope: LazyListScope, context: Context) {
        if (lastScopeRef?.get() === scope) return
        lastScopeRef = WeakReference(scope)
        InstallBackendPrefs.ensureLoaded(context)
        val ru = InstallBackendPrefs.isRussian(context)
        scope.preferenceCategory(
            key = "pref_category_installer",
            title = {
                Text(if (ru) "Установка" else "Installer")
            },
        )
        scope.preference(
            key = "pref_installer_backend",
            title = {
                Text(if (ru) "Источник установки" else "Installation source")
            },
            icon = {
                Icon(
                    imageVector = Icons.Filled.SystemSecurityUpdate,
                    contentDescription = null,
                )
            },
            summary = {
                val cfg by InstallBackendPrefs.configFlow.collectAsState()
                // Depend on cfg so summary recomposes when returning from settings activity
                @Suppress("UNUSED_EXPRESSION")
                cfg
                Text(InstallBackendPrefs.getSummaryText(context))
            },
            onClick = {
                val intent = Intent(context, InstallBackendSettingsActivity::class.java).apply {
                    if (context !is android.app.Activity) {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                }
                context.startActivity(intent)
            },
        )
    }
}
