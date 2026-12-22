package app.template.patches.copilot.debug

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COPILOT_COMPATIBILITY
import app.template.patches.shared.enablePhaseAiStatus
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val FLUID_DEV_ACTIVITY =
    "com.microsoft.office.officemobile.dashboard.settingsHub.FluidDeveloperSettingsActivity"
private const val FLUID_DEV_ALIAS = "com.microsoft.office.officehubrow.morphe.DeveloperSettings"
private const val FLUID_DEV_HANDLE_FINGERPRINT = "FluidDeveloperSettingsActivity.handleOnCreate"
private const val COPILOT_HOOKS = "Lapp/template/extension/phaseai/copilot/CopilotHooks;"
private const val COPILOT_STATUS = "Lapp/template/extension/phaseai/copilot/CopilotSettingsStatus;"

internal val fluidDeveloperSettingsHandleOnCreate = Fingerprint(
    definingClass = "Lcom/microsoft/office/officemobile/dashboard/settingsHub/FluidDeveloperSettingsActivity;",
    name = "handleOnCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * Exposes Copilot's shipped Compose Fluid Developer Settings activity from a launcher entry.
 * The production gate in that activity is rewritten only inside this activity to call our
 * runtime hook (blocked unless the Morphe developer-tools switch is enabled); APKIdentifier
 * itself is never changed globally (it selects CDN, experiment and build-channel behaviour
 * elsewhere).
 */
@Suppress("unused")
val copilotDeveloperSettingsPatch = patch(
    name = "Show hidden developer settings",
    description = "Adds an optional 'Copilot dev settings' launcher entry for Copilot's built-in " +
        "Fluid Developer Settings and Discover Diagnostics UI (client request overrides such as " +
        "endpoint, force-generate and tier hints). It does not bypass Microsoft account or M365 " +
        "entitlements. Off by default.",
    default = false,
) {
    category("Debug")
    compatibleWith(COPILOT_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus(COPILOT_STATUS, "developerTools")
        val method = fluidDeveloperSettingsHandleOnCreate.matchOrNull()?.method
            ?: throw PatchException("Missing Copilot $FLUID_DEV_HANDLE_FINGERPRINT")
        val instructions = method.implementation?.instructions
            ?: throw PatchException("Copilot $FLUID_DEV_HANDLE_FINGERPRINT has no body")
        val replacementIndices = mutableListOf<Int>()
        for (index in instructions.indices) {
            val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
                ?: continue
            if (reference.definingClass == "Lcom/microsoft/office/appidentifier/APKIdentifier;" &&
                (reference.name == "d" || reference.name == "g") &&
                reference.parameterTypes.isEmpty() &&
                reference.returnType == "Z"
            ) {
                replacementIndices += index
            }
        }
        if (replacementIndices.size != 2) {
            throw PatchException(
                "Copilot $FLUID_DEV_HANDLE_FINGERPRINT expected APKIdentifier.d/g calls; " +
                    "found ${replacementIndices.size}",
            )
        }
        replacementIndices.forEach { index ->
            method.replaceInstruction(
                index,
                "invoke-static {}, ${COPILOT_HOOKS}->developerSettingsBlocked()Z",
            )
        }
        document("AndroidManifest.xml").use(::applyCopilotDeveloperSettingsManifest)
    }
}

/** Idempotent launcher alias for the hidden Copilot developer settings activity. */
internal fun applyCopilotDeveloperSettingsManifest(document: Document) {
    val activities = document.getElementsByTagName("activity")
    val present = (0 until activities.length)
        .map { activities.item(it) as? Element }
        .filterNotNull()
        .any { it.getAttribute("android:name") == FLUID_DEV_ACTIVITY }
    if (!present) throw PatchException("Copilot $FLUID_DEV_ACTIVITY is missing")

    val aliases = document.getElementsByTagName("activity-alias")
    val existing = (0 until aliases.length)
        .map { aliases.item(it) as? Element }
        .filterNotNull()
        .any { it.getAttribute("android:name") == FLUID_DEV_ALIAS }
    if (existing) return

    val application = document.getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("Copilot manifest has no <application> element")
    val alias = document.createElement("activity-alias")
    alias.setAttribute("android:name", FLUID_DEV_ALIAS)
    alias.setAttribute("android:targetActivity", FLUID_DEV_ACTIVITY)
    alias.setAttribute("android:exported", "true")
    alias.setAttribute("android:label", "Copilot dev settings")
    val filter = document.createElement("intent-filter")
    val action = document.createElement("action")
    action.setAttribute("android:name", "android.intent.action.MAIN")
    filter.appendChild(action)
    val category = document.createElement("category")
    category.setAttribute("android:name", "android.intent.category.LAUNCHER")
    filter.appendChild(category)
    alias.appendChild(filter)
    application.appendChild(alias)
}
