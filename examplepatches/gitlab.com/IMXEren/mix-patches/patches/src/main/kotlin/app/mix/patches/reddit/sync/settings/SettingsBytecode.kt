/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.settings

import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val OAUTH_CLIENT_SETTINGS = "Lapp/mix/extension/syncforreddit/oauth/OAuthClientSettings;"
internal const val MORPHE_SETTINGS = "Lapp/mix/extension/syncforreddit/settings/MorpheSettings;"
internal const val SETTINGS_UI_BRIDGE = "Lapp/mix/extension/syncforreddit/settings/SettingsUiBridge;"
internal const val SPOOF_CLIENT_UI = "Lapp/mix/extension/syncforreddit/settings/SpoofClientSettingsUi;"
internal const val DIAGNOSTICS_UI = "Lapp/mix/extension/syncforreddit/settings/DiagnosticsSettingsUi;"
internal const val TRANSLATION_UI = "Lapp/mix/extension/syncforreddit/translation/TranslationSettingsUi;"
internal const val FONTS_UI = "Lapp/mix/extension/syncforreddit/fonts/FontSettingsUi;"
internal const val FRAGMENT = "Landroidx/fragment/app/Fragment;"
internal const val PREFERENCE = "Landroidx/preference/Preference;"
internal const val INPUT =
    "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/bottom/material_dialogs/base/AbstractInputDialogBottomSheet;"

internal fun Method.references() =
    implementation!!.instructions.mapNotNull { it.getReference<MethodReference>() }.toList()

internal fun Method.strings() =
    implementation?.instructions?.mapNotNull { it.getReference<StringReference>()?.string }?.toList().orEmpty()

internal fun MutableClass.define(
    name: String,
    parameters: List<String>,
    result: String,
    body: String,
    flags: Int = AccessFlags.PUBLIC.value,
): MutableMethod {
    // Replaces the extension's stub of the same signature.
    methods.removeAll { it.name == name && it.parameterTypes == parameters }
    return addMethod(name, AccessFlags.getAccessFlagsForMethod(flags).toList(), result, parameters, body)
}

internal fun MutableClass.constructor(superType: String) = define(
    "<init>", emptyList(), "V",
    """
        invoke-direct {p0}, $superType-><init>()V
        return-void
    """.trimIndent(),
    AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
)
