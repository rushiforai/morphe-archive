/*
 * Copyright 2026 sqzass.
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Ported from hxreborn/morphe-patches
 * (protonvpn/misc/settings/Fingerprints.kt and protonvpn/misc/upselling/Fingerprints.kt).
 */

package app.morphe.patches.protonvpn.upsell

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.protonvpn.shared.anchors.resourceField
import com.android.tools.smali.dexlib2.Opcode

private const val WIDGET_ROW_CALL_DISTANCE = 8

internal object WidgetSettingsRowFingerprint : Fingerprint(
    filters = listOf(
        resourceField(ResourceType.STRING, "settings_widget_title"),
        methodCall(
            opcode = Opcode.INVOKE_STATIC_RANGE,
            returnType = "V",
            parameters = listOf("L", "I", "Ljava/lang/String;", "L", "L", "Z", "Z", "Z", "L", "L", "I", "I"),
            location = MatchAfterWithin(WIDGET_ROW_CALL_DISTANCE),
        ),
    ),
)

internal fun settingRowWithIconFingerprint(): Fingerprint {
    WidgetSettingsRowFingerprint.clearMatch()
    val (_, widgetRowCall) = WidgetSettingsRowFingerprint.match().instructionMatches
    val settingRow = widgetRowCall.methodReference
    return Fingerprint(
        definingClass = settingRow.definingClass,
        name = settingRow.name,
        returnType = "V",
        parameters = listOf("L", "I", "Ljava/lang/String;", "L", "Ljava/lang/Integer;", "Z", "Z", "Z", "L", "L", "I", "I"),
    )
}

private const val SETTINGS_VALUE_ITEM_GROUP_KEY = 0x7a5581ca

internal object SettingsValueItemFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L", "L", "L", "L", "I"),
    filters = listOf(literal(SETTINGS_VALUE_ITEM_GROUP_KEY)),
)
