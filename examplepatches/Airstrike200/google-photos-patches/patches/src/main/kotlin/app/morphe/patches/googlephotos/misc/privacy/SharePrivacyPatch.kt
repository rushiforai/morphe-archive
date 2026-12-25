/*
 * The way shares are intercepted follows the "Share privacy & EXIF scrubber" patch of
 * https://github.com/Akash-Sriram/morphe-google-photos (GPLv3).
 */
package app.morphe.patches.googlephotos.misc.privacy

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.all.misc.transformation.transformInstructionsPatch
import app.morphe.patches.googlephotos.misc.flags.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element
import java.util.logging.Logger

private const val HOOK_CLASS = "Lapp/morphe/extension/shared/patches/privacy/SharePrivacy;"
private const val PROVIDER_CLASS =
    "app.morphe.extension.shared.patches.privacy.CleanShareProvider"
private const val INTENT = "Landroid/content/Intent;"

private val STARTS = setOf("startActivity", "startActivityForResult", "startActivityIfNeeded")
private val STATIC_CALLS = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)

/** The register that holds the intent when [instruction] starts an activity or makes a chooser. */
private fun intentRegister(instruction: Instruction): Int? {
    val method = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        ?: return null
    if (method.parameterTypes.firstOrNull()?.toString() != INTENT) return null
    val isStatic = instruction.opcode in STATIC_CALLS
    val isShare = if (isStatic) {
        method.definingClass == INTENT && method.name == "createChooser"
    } else {
        method.name in STARTS
    }
    if (!isShare) return null
    return when (instruction) {
        is Instruction35c -> if (isStatic) instruction.registerC else instruction.registerD
        is Instruction3rc -> instruction.startRegister + if (isStatic) 0 else 1
        else -> null
    }
}

private val cleanShareProviderPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.getElementsByTagName("manifest").item(0) as Element
            val application = doc.getElementsByTagName("application").item(0) as Element
            application.appendChild(
                doc.createElement("provider").apply {
                    setAttribute("android:name", PROVIDER_CLASS)
                    setAttribute(
                        "android:authorities",
                        manifest.getAttribute("package") + ".cleanshare",
                    )
                    setAttribute("android:exported", "false")
                    setAttribute("android:grantUriPermissions", "true")
                },
            )
        }
    }
}

private var hooks = 0

@Suppress("unused")
val sharePrivacyPatch = bytecodePatch(
    name = "Share privacy",
    description = "Adds a switch in Morphe Settings that removes location, camera and dates from " +
        "the JPEG and HEIC photos you share with other apps. Off until you turn it on.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(
        settingsPatch,
        cleanShareProviderPatch,
        transformInstructionsPatch(
            filterMap = filterMap@{ classDef, _, instruction, index ->
                if (classDef.type.startsWith("Lapp/morphe/")) return@filterMap null
                intentRegister(instruction)?.let { index to it }
            },
            transform = { method, (index, register) ->
                method.addInstructionsAtControlFlowLabel(
                    index,
                    "invoke-static/range { v$register .. v$register }, " +
                        "$HOOK_CLASS->onShare($INTENT)V",
                )
                hooks++
            },
        ),
    )

    execute {
        val logger = Logger.getLogger("SharePrivacy")
        if (hooks == 0) {
            // Without the hooks the switch would do nothing, so it is not offered.
            logger.warning("No activity starts found: the share privacy switch is left out")
        } else {
            setExtensionIsPatchIncluded(HOOK_CLASS)
            logger.info("Bound $hooks activity starts and choosers")
        }
        hooks = 0
    }
}
