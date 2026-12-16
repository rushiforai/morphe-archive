package dev.syrup.tekelsilen.patches.vodafone.updates

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.COMPATIBILITY_VODAFONE
import dev.syrup.tekelsilen.patches.vodafone.shared.methodOf
import org.w3c.dom.Element

private const val ORIGINAL = "com.vodafone.selfservis"

// The app switches to test servers if its name contains ".beta" or ".dev".
private const val RENAMED = "$ORIGINAL.tekelsilen"

private val permissionTags = setOf("permission", "uses-permission")

private fun rename(value: String) = RENAMED + value.removePrefix(ORIGINAL)

@Suppress("unused")
val changePackageNamePatch =
    patch(
        name = "Change package name",
        description = "Renames the app to $RENAMED, so that the Play Store does not recognize it and never offers " +
            "an update. It is installed as a separate app, so you need to log in again.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_VODAFONE)

        execute {
            document("AndroidManifest.xml").use { manifest ->
                manifest.documentElement.setAttribute("package", RENAMED)

                val elements = manifest.getElementsByTagName("*")
                (0 until elements.length).map { elements.item(it) as Element }.forEach { element ->
                    // Names that have to be unique on the device, or that the app puts together from its package name.
                    // All other names are those of classes, which stay the same.
                    val attributes =
                        buildList {
                            add("android:authorities")
                            add("android:permission")
                            add("android:host")
                            if (element.tagName in permissionTags || element.tagName == "activity-alias") {
                                add("android:name")
                            }
                        }
                    attributes.forEach { attribute ->
                        val value = element.getAttribute(attribute)
                        if (value == ORIGINAL || value.startsWith("$ORIGINAL.")) {
                            element.setAttribute(attribute, rename(value))
                        }
                    }
                }
            }

            // Vodafone's own library treats every other name as a test version of the app.
            methodOf("Lql/b;", "invokeSuspend").apply {
                val index =
                    instructions.indexOfFirst {
                        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == ORIGINAL
                    }
                if (index < 0) throw PatchException("Package name check not found")
                val register = (instructions[index] as OneRegisterInstruction).registerA
                replaceInstruction(index, "const-string v$register, \"$RENAMED\"")
            }
        }
    }
