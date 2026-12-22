package me.toidicakhia.patches.tdtu.ui

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import me.toidicakhia.patches.shared.Constants.TDTU_COMPATIBILITY
import me.toidicakhia.patches.tdtu.TDTU_BIT_SETTINGS_MENU
import me.toidicakhia.patches.tdtu.TDTU_EXTRA_ENTRY_TYPE
import me.toidicakhia.patches.tdtu.findFlutterFragmentActivityClass
import me.toidicakhia.patches.tdtu.findMethodOnClass
import me.toidicakhia.patches.tdtu.hasDirectChildWithAndroidName
import me.toidicakhia.patches.tdtu.hookBeforeAllReturnVoid
import me.toidicakhia.patches.tdtu.requireApplicationElement
import me.toidicakhia.patches.tdtu.setAndroidAttr
import me.toidicakhia.patches.tdtu.setTdtuAppliedPatchBit
import me.toidicakhia.patches.tdtu.setTdtuConfigBoolean
import me.toidicakhia.patches.tdtu.tdtuNotificationHookPatch
import me.toidicakhia.patches.tdtu.tdtuPrefsHookPatch
import me.toidicakhia.patches.tdtu.tdtuPrefsSetStringHookPatch
import me.toidicakhia.patches.tdtu.tdtuWindowHookPatch
import me.toidicakhia.patches.tdtu.validateInstanceVoidHook
import org.w3c.dom.Document

private const val TILE_SERVICE_CLASS = "me.toidicakhia.extension.tdtu.TdtuSettingsTile"
private const val TILE_LABEL = "TDTU Patches"
private const val QS_TILE_PERMISSION = "android.permission.BIND_QUICK_SETTINGS_TILE"
private const val QS_TILE_ACTION = "android.service.quicksettings.action.QS_TILE"

private object SettingsMenuSession {
    private val lock = Any()

    @Volatile
    private var _shouldRegisterTile: Boolean = false

    var shouldRegisterTile: Boolean
        get() = synchronized(lock) { _shouldRegisterTile }
        set(value) = synchronized(lock) { _shouldRegisterTile = value }

    fun reset() = synchronized(lock) {
        _shouldRegisterTile = false
    }
}

internal fun applySettingsTileManifest(doc: Document) {
    val application = doc.requireApplicationElement()

    if (application.hasDirectChildWithAndroidName("service", TILE_SERVICE_CLASS)) {
        return
    }

    val service = doc.createElement("service").apply {
        setAndroidAttr("name", TILE_SERVICE_CLASS)
        setAndroidAttr("label", TILE_LABEL)
        setAndroidAttr("permission", QS_TILE_PERMISSION)
        setAndroidAttr("exported", "true")
    }
    val intentFilter = doc.createElement("intent-filter")
    val action = doc.createElement("action").apply {
        setAndroidAttr("name", QS_TILE_ACTION)
    }
    intentFilter.appendChild(action)
    service.appendChild(intentFilter)
    application.appendChild(service)
}

internal val tdtuSettingsTileResourcePatch = patch {
    compatibleWith(TDTU_COMPATIBILITY)

    execute {
        SettingsMenuSession.reset()
    }

    finalize {
        try {
            if (!SettingsMenuSession.shouldRegisterTile) return@finalize
            document("AndroidManifest.xml").use(::applySettingsTileManifest)
        } finally {
            SettingsMenuSession.reset()
        }
    }
}

internal fun hookExtraEntryOnPostResume(method: MutableMethod) {
    validateInstanceVoidHook(method, emptyList(), "onPostResume")
    hookBeforeAllReturnVoid(
        method,
        "invoke-static/range {p0 .. p0}, $TDTU_EXTRA_ENTRY_TYPE->install(Landroid/app/Activity;)V",
    )
}

internal fun hookExtraEntryOnNewIntent(method: MutableMethod) {
    validateInstanceVoidHook(method, listOf("Landroid/content/Intent;"), "onNewIntent")
    hookBeforeAllReturnVoid(
        method,
        "invoke-static/range {p0 .. p1}, $TDTU_EXTRA_ENTRY_TYPE->handleIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
    )
}

@Suppress("unused")
val tdtuSettingsMenuPatch = patch(
    name = "Patches settings menu",
    description = "Adds an in-app Material 3 Expressive TDTU Patches settings sheet (in-app entry, launcher shortcut, Quick Settings tile, or Classic long-press fallback) to configure M3E themes, motion, refresh intervals, keep screen awake, update suppression, and notification channels live.",
    default = true,
) {
    compatibleWith(TDTU_COMPATIBILITY)
    dependsOn(
        tdtuSettingsTileResourcePatch,
        tdtuWindowHookPatch,
        tdtuPrefsHookPatch,
        tdtuPrefsSetStringHookPatch,
        tdtuNotificationHookPatch,
    )

    val registerQuickSettingsTile by booleanOption(
        key = "registerQuickSettingsTile",
        default = true,
        title = "Register Quick Settings tile",
        description = "Registers a Quick Settings 'TDTU Patches' tile (Android 7+) to open the settings sheet directly.",
    )

    execute {
        val activityClass = findFlutterFragmentActivityClass()
        val onPostResumeMethod = findMethodOnClass(activityClass, "onPostResume", emptyList(), "V")
        val onNewIntentMethod = findMethodOnClass(
            activityClass,
            "onNewIntent",
            listOf("Landroid/content/Intent;"),
            "V",
        )
        hookExtraEntryOnPostResume(onPostResumeMethod)
        hookExtraEntryOnNewIntent(onNewIntentMethod)
        setTdtuConfigBoolean("settingsMenuEnabled", true)
        setTdtuAppliedPatchBit(TDTU_BIT_SETTINGS_MENU)
        SettingsMenuSession.shouldRegisterTile = registerQuickSettingsTile == true
    }
}
