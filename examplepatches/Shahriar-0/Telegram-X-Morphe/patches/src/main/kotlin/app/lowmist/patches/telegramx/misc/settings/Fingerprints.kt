package app.lowmist.patches.telegramx.misc.settings

import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral

internal const val SETTINGS_EXTENSION_CLASS = "$EXTENSION_PACKAGE/settings/SettingsPatch;"

/**
 * Creates the rows of the settings. Each row is a new object that is added to a list:
 *
 *     items.add(new ListItem(TYPE_SETTING, R.id.btn_tweakSettings, R.drawable.baseline_extension_24, R.string.TweakSettings));
 *     items.add(new ListItem(TYPE_SEPARATOR));
 */
internal object CreateSettingsRowsFingerprint : Fingerprint(
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "btn_tweakSettings"),
        methodCall(
            name = "<init>",
            parameters = listOf("I", "I", "I", "I"),
            location = MatchAfterWithin(5)
        ),
        methodCall(
            smali = "Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z",
            location = MatchAfterImmediately()
        ),
        methodCall(
            name = "<init>",
            parameters = listOf("I"),
            location = MatchAfterWithin(5)
        )
    )
)

internal object SettingsRowClickedFingerprint : Fingerprint(
    classFingerprint = CreateSettingsRowsFingerprint,
    name = "onClick",
    returnType = "V",
    parameters = listOf("Landroid/view/View;")
)

internal object CreateRowExtensionFingerprint : Fingerprint(
    definingClass = SETTINGS_EXTENSION_CLASS,
    name = "createRow"
)

internal object CreateSeparatorExtensionFingerprint : Fingerprint(
    definingClass = SETTINGS_EXTENSION_CLASS,
    name = "createSeparator"
)

internal object AddIncludedSettingsExtensionFingerprint : Fingerprint(
    definingClass = SETTINGS_EXTENSION_CLASS,
    name = "addIncludedSettings"
)
