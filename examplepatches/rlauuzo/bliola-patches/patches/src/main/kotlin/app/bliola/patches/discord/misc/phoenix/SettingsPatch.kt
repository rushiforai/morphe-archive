// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.patches.discord.misc.phoenix

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources

internal const val SETTINGS = "${EXTENSION_PACKAGE}settings/Settings;"
private const val SWITCH = "${EXTENSION_PACKAGE}settings/Switch;"
private const val APPLIES = "${EXTENSION_PACKAGE}settings/Applies;"

/** When a switch's change shows. The extension's `settings/Applies` has the same constants. */
internal enum class Applies { AT_ONCE, AFTER_RESTART }

/**
 * One feature controlled by a switch in the Bliola menu. An [early] one gets its switch when Discord attaches its
 * application, before crash reporting, activities or Phoenix start, so it cannot use Phoenix there.
 */
internal data class SwitchedFeature(
    val label: String,
    val description: String,
    val feature: String,
    val applies: Applies,
    val default: Boolean = true,
    val early: Boolean = false
)

/** Keeps the switches of the features that have one and adds the menu. Each switch patch depends on it. */
internal val settingsPatch = patch {
    dependsOn(phoenixBridgePatch)

    execute {
        copyResources("settings", ResourceGroup("drawable", "ic_bliola.xml"))

        // Both methods take nothing, and each call added to them sets the registers it reads, so v0 to v5 are free
        // at their start.
        registerMethod(early = true).method.addFreeRegisters(6)
        val (registerFeatures) = registerMethod(early = false).method.addFreeRegisters(6)
        registerFeatures.addInstruction(0, "invoke-static { }, $SETTINGS->addEntry()V")
    }
}

/** The method of the extension that registers the [early] features, or the others. */
internal fun registerMethod(early: Boolean) =
    if (early) Fingerprint(definingClass = SETTINGS, name = "registerEarlyFeatures") else guestRuntimeMethod("registerFeatures")

/** The instructions for a [registerMethod] that add the switch of [feature] under [group] and pass it to [feature]. */
internal fun switchedFeatureCall(group: String, feature: SwitchedFeature) =
    """
        const-string v0, "${feature.feature.substringAfter("->").smaliEscaped()}"
        const-string v1, "${group.smaliEscaped()}"
        const-string v2, "${feature.label.smaliEscaped()}"
        const-string v3, "${feature.description.smaliEscaped()}"
        const/4 v4, ${if (feature.default) "0x1" else "0x0"}
        sget-object v5, $APPLIES->${feature.applies.name}:$APPLIES
        invoke-static/range { v0 .. v5 }, $SETTINGS->addSwitch(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z$APPLIES)$SWITCH
        move-result-object v0
        invoke-static { v0 }, $EXTENSION_PACKAGE${feature.feature}($SWITCH)V
    """.trimIndent()

private fun String.smaliEscaped() = replace("\\", "\\\\").replace("\"", "\\\"")
