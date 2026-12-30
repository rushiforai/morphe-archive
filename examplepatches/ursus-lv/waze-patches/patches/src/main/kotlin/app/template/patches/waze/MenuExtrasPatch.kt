package app.template.patches.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/template/extension/waze/PatchSettings;"

private const val NEEDS_PATCH_SETTINGS =
    "Needs \"Patch settings\", which is added automatically if it is not selected.\n\n"

/** Whether the marketplace is on. Waze's server sets this. */
private const val MARKETPLACE_CONFIG = "CONFIG_VALUE_COPILOT_MARKETPLACE_GALLERY_ENABLED"

private fun readsMarketplaceConfig() =
    listOf(fieldAccess(definingClass = CONFIG_VALUES, name = MARKETPLACE_CONFIG))

/** The class that reads the configuration for the main menu. */
private object MenuConfigsFingerprint : Fingerprint(
    returnType = STRING,
    parameters = listOf(),
    filters = listOf(
        fieldAccess(definingClass = CONFIG_VALUES, name = "CONFIG_VALUE_HELP_REWIRE_MAIN_MENU_URL")
    ),
)

/**
 * Tells the main menu if it has the marketplace when it is created.
 */
internal object MarketplaceValueFingerprint : Fingerprint(
    definingClass = { MenuConfigsFingerprint.originalClassDef.type },
    returnType = "Z",
    parameters = listOf(),
    filters = readsMarketplaceConfig(),
)

/**
 * Tells the main menu about later changes of that.
 */
internal object MarketplaceFlowFingerprint : Fingerprint(
    definingClass = { MenuConfigsFingerprint.originalClassDef.type },
    returnType = "L",
    parameters = listOf(),
    filters = readsMarketplaceConfig(),
)

/**
 * Checks for news in the marketplace, for the dot in the main menu.
 */
internal object MarketplaceNewsFingerprint : Fingerprint(
    name = "emit",
    returnType = OBJECT,
    filters = readsMarketplaceConfig(),
)

/** Where a method reads if the marketplace is on. */
private fun Method.marketplaceIndex(): Int {
    val index = instructions.indexOfFirst { it.fieldReference?.name == MARKETPLACE_CONFIG }
    if (index < 0) throw PatchException("Could not find where Waze checks if the marketplace is on")
    return index
}

/** Whether the menu has the marketplace switch. Changed by the patch for it. */
private object HasMarketplaceFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "hasMarketplace",
    returnType = "Z",
)

/** Whether the menu has the raw GPS switch. Changed by the patch for it. */
private object HasRawGpsFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "hasRawGps",
    returnType = "Z",
)

/** Whether the menu has the debug logging switch. Changed by the patch for it. */
private object HasDebugLoggingFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "hasDebugLogging",
    returnType = "Z",
)

/** Whether the menu has the row for the developer settings. Changed by the patch for it. */
private object HasDeveloperSettingsFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "hasDeveloperSettings",
    returnType = "Z",
)

@Suppress("unused")
val marketplacePatch = patch(
    name = "Sidekicks Marketplace",
    description = NEEDS_PATCH_SETTINGS +
        "Shows \"Pick a sidekick\" in Waze's main menu, also when Waze's server turns it off. A switch in " +
        "\"Ursus patch settings\" can turn this off.",
    default = true
) {
    category("Extras")

    compatibleWith(COMPATIBILITY_WAZE)

    dependsOn(patchSettingsPatch)

    execute {
        HasMarketplaceFingerprint.method.addInstructions(0, RETURN_TRUE)

        MarketplaceValueFingerprint.method.apply {
            marketplaceIndex()
            addInstructions(
                0,
                """
                    invoke-static { }, $EXTENSION_CLASS->isMarketplaceEnabled()Z
                    move-result v0
                    if-eqz v0, :original
                    return v0
                    :original
                    nop
                """
            )
        }

        MarketplaceFlowFingerprint.method.apply {
            marketplaceIndex()
            addInstructions(
                0,
                """
                    invoke-static { }, $EXTENSION_CLASS->marketplaceFlow()Ljava/lang/Object;
                    move-result-object v0
                    if-eqz v0, :original
                    check-cast v0, $returnType
                    return-object v0
                    :original
                    nop
                """
            )
        }

        MarketplaceNewsFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            val start = marketplaceIndex()
            val index = start + instructions.drop(start).indexOfFirst { it.opcode == Opcode.MOVE_RESULT }
            if (index < start) throw PatchException("Could not find the value of the marketplace")
            val value = (instructions[index] as OneRegisterInstruction).registerA
            addInstructions(
                index + 1,
                """
                    invoke-static/range { v$value .. v$value }, $EXTENSION_CLASS->isMarketplaceEnabled(Z)Z
                    move-result v$value
                """
            )
        }
    }
}

@Suppress("unused")
val rawGpsPatch = patch(
    name = "Raw GPS location switch",
    description = NEEDS_PATCH_SETTINGS +
        "Adds a switch to \"Ursus patch settings\" that also shows on the map where the GPS places you, before " +
        "Waze moves you onto the road.",
    default = true
) {
    category("Extras")

    compatibleWith(COMPATIBILITY_WAZE)

    dependsOn(patchSettingsPatch)

    execute {
        HasRawGpsFingerprint.method.addInstructions(0, RETURN_TRUE)
    }
}

@Suppress("unused")
val debugLoggingPatch = patch(
    name = "Debug logging switch",
    description = NEEDS_PATCH_SETTINGS +
        "Adds a switch to \"Ursus patch settings\" that lets Waze write more to its log, and record a GPS track " +
        "to a file.",
    default = true
) {
    category("Extras")

    compatibleWith(COMPATIBILITY_WAZE)

    dependsOn(patchSettingsPatch)

    execute {
        HasDebugLoggingFingerprint.method.addInstructions(0, RETURN_TRUE)
    }
}

@Suppress("unused")
val developerSettingsPatch = patch(
    name = "Developer settings link",
    description = NEEDS_PATCH_SETTINGS +
        "Adds a link to \"Ursus patch settings\" that opens Waze's list of internal settings. A wrong value " +
        "there can break Waze.",
    default = true
) {
    category("Extras")

    compatibleWith(COMPATIBILITY_WAZE)

    dependsOn(patchSettingsPatch)

    execute {
        HasDeveloperSettingsFingerprint.method.addInstructions(0, RETURN_TRUE)
    }
}
