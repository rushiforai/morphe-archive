package app.markgyoni.patches.beeper.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * Lambda with the rows of the settings screen. "Help" is the last row.
 * The last filter is the call that draws the row:
 * SettingsRow(modifier, colors, icon, title, subtitle, trailing, first, last, onClick, composer, changed, defaults)
 */
internal object SettingsListFingerprint : Fingerprint(
    name = "invoke",
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "settings_merged_chats"),
        resourceLiteral(ResourceType.STRING, "pref_category_help"),
        methodCall(opcode = Opcode.INVOKE_STATIC_RANGE, returnType = "V"),
    ),
)

/** Lambda with the content of the "Labs" settings page. It has an info card and section headers. */
internal object LabsPageContentFingerprint : Fingerprint(
    name = "invoke",
    filters = listOf(resourceLiteral(ResourceType.STRING, "pref_labs_intro_title")),
)

/** Draws one preference of the app. It calls the method that draws a switch preference. */
internal object PreferenceFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    filters = listOf(string("Don't know how to render pref ")),
)

/**
 * The "Signal bus stress" page: page(navigateBack, composer, changed).
 * It is an internal test page that normal users cannot open, but it is a real page of the settings
 * navigation. The Morphe page takes its place, so animations and the back gesture work as usual.
 */
internal object DebugPageFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    filters = listOf(string("Signal bus stress")),
    custom = { method, _ -> method.parameterTypes.size == 3 },
)

/** The navigation destination of [DebugPageFingerprint]. */
internal object DebugPageDestinationFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(string("SignalBusStressDestination")),
)
