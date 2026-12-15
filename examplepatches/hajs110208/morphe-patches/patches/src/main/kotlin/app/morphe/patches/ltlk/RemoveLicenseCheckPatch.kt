package app.morphe.patches.ltlk

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

internal val ltlkCompatibility = Compatibility(
    packageName = "com.ltlk",
    name = "슈퍼로찌",
)

/**
 * The APKPure xapk is a split bundle. Once merged into one apk the manifest must not
 * claim that splits are still required, otherwise the installer refuses it.
 */
private val removeSplitRequirementsPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            listOf("android:requiredSplitTypes", "android:splitTypes").forEach {
                if (manifest.hasAttribute(it)) manifest.removeAttribute(it)
            }

            val metaData = manifest.getElementsByTagName("meta-data")
            val remove = mutableListOf<Element>()
            for (i in 0 until metaData.length) {
                val element = metaData.item(i) as Element
                if (element.getAttribute("android:name") == "com.android.vending.splits.required") {
                    remove += element
                }
            }
            remove.forEach { it.parentNode.removeChild(it) }
        }
    }
}

@Suppress("unused")
val removeLicenseCheckPatch = bytecodePatch(
    name = "Remove license check",
    description = "Removes the Play Integrity based pairip license check done on app start.",
    default = true,
) {
    compatibleWith(ltlkCompatibility)
    dependsOn(removeSplitRequirementsPatch)

    execute {
        PairipAttachBaseContextFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val index = instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_STATIC &&
                    ((it as ReferenceInstruction).reference as MethodReference).name == "checkLicense"
            }
            if (index < 0) throw PatchException("LicenseClient.checkLicense call not found")

            removeInstruction(index)
        }
    }
}
