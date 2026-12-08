package app.fdroidbackends.settings

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemSecurityUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import app.fdroidbackends.extension.InstallBackendPrefs
import me.zhanghai.compose.preference.preference
import me.zhanghai.compose.preference.preferenceCategory
import java.lang.ref.WeakReference

object SettingsHook {

    @Volatile
    private var lastScopeRef: WeakReference<LazyListScope>? = null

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
