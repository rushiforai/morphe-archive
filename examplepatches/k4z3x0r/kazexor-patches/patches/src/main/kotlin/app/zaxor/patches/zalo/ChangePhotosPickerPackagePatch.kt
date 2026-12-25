/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val GOOGLE_PHOTOS_PACKAGE = "com.google.android.apps.photos"
private const val GOOGLE_PHOTOS_PROVIDER = "com.google.android.apps.photos.contentprovider"
private const val DEFAULT_MORPHE_PHOTOS_PACKAGE = "app.morphe.android.apps.photos"
private const val ZALO_CLASS_PREFIX = "Lcom/zing/zalo/"
private const val QUICK_PICKER_VIEW = "Lcom/zing/zalo/ui/picker/QuickPickerView;"

private fun String.escapeSmali() = replace("\\", "\\\\").replace("\"", "\\\"")

@Suppress("unused")
val changePhotosPickerPackagePatch = patch(
    name = "Google Photos Picker Redirect",
    description = "[Opt-In] • Redirects Zalo's built-in Google Photos media picker & queries manifest to a patched/cloned Google Photos package",
    default = false,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("08 · Backup & System")

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    val photosPackage by stringOption(
        key = "photosPackage",
        default = DEFAULT_MORPHE_PHOTOS_PACKAGE,
        title = "Photos package name",
        description = "Package name of your patched Google Photos app. Its provider authority is derived as <package>.contentprovider.",
        required = true,
    ) { validPhotosPickerPackage(it) }

    execute {
        val newPackage = photosPackage?.trim().orEmpty()
        check(validPhotosPickerPackage(newPackage)) { "Enter a Photos application package name, not a URI or provider authority." }
        registerApplied(PatchId.CHANGE_PHOTOS_PICKER_PACKAGE, mapOf("photosPackage" to newPackage))

        fun replacement(classType: String, value: String): String? = when {
            value.contains(GOOGLE_PHOTOS_PROVIDER) -> value.replace(GOOGLE_PHOTOS_PACKAGE, newPackage)
            value == GOOGLE_PHOTOS_PACKAGE && classType.startsWith(ZALO_CLASS_PREFIX) -> newPackage
            else -> null
        }

        fun ClassDef.hasTarget() = methods.any { method ->
            method.implementation?.instructions?.any { instruction ->
                (instruction.opcode == Opcode.CONST_STRING || instruction.opcode == Opcode.CONST_STRING_JUMBO) &&
                    ((instruction as ReferenceInstruction).reference as? StringReference)
                        ?.string?.let { replacement(type, it) } != null
            } == true
        }

        val targets = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            if (classDef.hasTarget()) targets += classDef
        }

        var quickPickerReplaced = 0
        var providerReplaced = 0
        val touchedMethods = LinkedHashSet<app.morphe.patcher.util.proxy.mutableTypes.MutableMethod>()

        targets.forEach { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                instructions.forEachIndexed { index, instruction ->
                    val jumbo = instruction.opcode == Opcode.CONST_STRING_JUMBO
                    if (instruction.opcode != Opcode.CONST_STRING && !jumbo) return@forEachIndexed
                    val value = ((instruction as ReferenceInstruction).reference as? StringReference)
                        ?.string ?: return@forEachIndexed
                    val newValue = replacement(classDef.type, value) ?: return@forEachIndexed

                    val reg = (instruction as OneRegisterInstruction).registerA
                    val opcodeName = if (jumbo) "const-string/jumbo" else "const-string"
                    method.replaceInstruction(index, "$opcodeName v$reg, \"${newValue.escapeSmali()}\"")
                    touchedMethods += method

                    if (value == GOOGLE_PHOTOS_PACKAGE) {
                        if (classDef.type == QUICK_PICKER_VIEW) quickPickerReplaced++
                    } else {
                        providerReplaced++
                    }
                }
            }
        }

        if (quickPickerReplaced == 0) {
            throw PatchException("Could not find \"$GOOGLE_PHOTOS_PACKAGE\" in QuickPickerView")
        }
        if (providerReplaced == 0) {
            throw PatchException("Could not find \"$GOOGLE_PHOTOS_PROVIDER\" in Zalo")
        }

        document("AndroidManifest.xml").use { doc ->
            val queries = doc.getElementsByTagName("queries").item(0) as? Element
                ?: (doc.documentElement.appendChild(doc.createElement("queries")) as Element)
            val existing = queries.getElementsByTagName("package")
            val alreadyDeclared = (0 until existing.length).any {
                (existing.item(it) as Element).getAttribute("android:name") == newPackage
            }
            if (!alreadyDeclared) {
                val pkg = doc.createElement("package")
                pkg.setAttribute("android:name", newPackage)
                queries.appendChild(pkg)
            }
        }

        registerHooks(PatchId.CHANGE_PHOTOS_PICKER_PACKAGE, *touchedMethods.toTypedArray())
    }
}

private object PhotosPickerPackageSyntax {
    val pattern = Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+")
}

internal fun validPhotosPickerPackage(value: String?): Boolean {
    val name = value?.trim() ?: return false
    return PhotosPickerPackageSyntax.pattern.matches(name) && name != GOOGLE_PHOTOS_PROVIDER
}
