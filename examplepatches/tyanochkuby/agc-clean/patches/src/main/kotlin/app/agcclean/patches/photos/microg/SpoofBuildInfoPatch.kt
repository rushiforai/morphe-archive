/*
 * Forked from De-Vanced (https://github.com/RookieEnough/De-Vanced), which forked it from:
 * https://gitlab.com/ReVanced/revanced-patches/-/blob/main/patches/src/main/kotlin/app/revanced/patches/googlephotos/misc/features/SpoofBuildInfoPatch.kt
 * Changed in December 2026 to cover only Google Photos.
 */
package app.agcclean.patches.photos.microg

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findMutableMethodOf
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/** The first Pixel, whose backups get unlimited storage. */
private val PIXEL_XL = mapOf(
    "BRAND" to "google",
    "MANUFACTURER" to "Google",
    "DEVICE" to "marlin",
    "PRODUCT" to "marlin",
    "HARDWARE" to "marlin",
    "ID" to "QP1A.191005.007.A3",
    "MODEL" to "Pixel XL",
    "FINGERPRINT" to "google/marlin/marlin:10/QP1A.191005.007.A3/5972272:user/release-keys",
)

private fun Instruction.spoofedValue() =
    getReference<FieldReference>()?.takeIf { it.definingClass == "Landroid/os/Build;" }?.let { PIXEL_XL[it.name] }

private fun Method.readsBuildInfo() = implementation?.instructions?.any { it.spoofedValue() != null } == true

internal val spoofBuildInfoPatch = patch {
    execute {
        buildList {
            classDefForEach { classDef -> if (classDef.methods.any(Method::readsBuildInfo)) add(classDef) }
        }.forEach { classDef ->
            val mutableClass = mutableClassDefBy(classDef)
            classDef.methods.filter(Method::readsBuildInfo).map(mutableClass::findMutableMethodOf).forEach { method ->
                method.implementation!!.instructions.toList().forEachIndexed { index, instruction ->
                    val value = instruction.spoofedValue() ?: return@forEachIndexed
                    method.replaceInstruction(index, "const-string v${(instruction as OneRegisterInstruction).registerA}, \"$value\"")
                }
            }
        }
    }
}
