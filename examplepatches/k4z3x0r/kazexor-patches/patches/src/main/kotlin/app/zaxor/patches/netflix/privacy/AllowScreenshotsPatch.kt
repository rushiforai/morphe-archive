// patches/src/main/kotlin/app/zaxor/patches/netflix/privacy/AllowScreenshotsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Strip Window FLAG_SECURE on app UI screens

package app.zaxor.patches.netflix.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PRIVACY
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.replaceVirtualWithStatic
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

@Suppress("unused")
val allowScreenshotsPatch = patch(
    name = "Allow UI screenshots",
    description = "Strips Window FLAG_SECURE on Netflix UI screens (note: hardware-protected Widevine L1 video surfaces remain OS-enforced). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.ALLOW_SCREENSHOTS)

        val addFlagsStatic = ImmutableMethodReference(
            RUNTIME_CLASS,
            "filterWindowAddFlags",
            listOf("Landroid/view/Window;", "I"),
            "V",
        )
        val setFlagsStatic = ImmutableMethodReference(
            RUNTIME_CLASS,
            "filterWindowSetFlags",
            listOf("Landroid/view/Window;", "I", "I"),
            "V",
        )

        var patchedCount = 0
        classDefForEach { classDef ->
            if (classDef.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach

            val hasWindowFlagCall = classDef.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                            ref.definingClass == "Landroid/view/Window;" &&
                                (
                                    (ref.name == "addFlags" && ref.parameterTypes.size == 1 && ref.parameterTypes[0].toString() == "I") ||
                                        (ref.name == "setFlags" && ref.parameterTypes.size == 2 && ref.parameterTypes[0].toString() == "I" && ref.parameterTypes[1].toString() == "I")
                                    )
                        } == true
                } == true
            }
            if (!hasWindowFlagCall) return@classDefForEach

            val mutableCls = mutableClassDefBy(classDef)
            for (method in mutableCls.methods) {
                val impl = method.implementation ?: continue
                val insns = impl.instructions.toList()
                for (i in insns.indices.reversed()) {
                    val ins = insns[i]
                    if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.definingClass != "Landroid/view/Window;") continue
                    if (ref.name == "addFlags" && ref.parameterTypes.size == 1 && ref.parameterTypes[0].toString() == "I") {
                        if (method.replaceVirtualWithStatic(i, ins, addFlagsStatic)) patchedCount++
                    } else if (ref.name == "setFlags" && ref.parameterTypes.size == 2 && ref.parameterTypes[0].toString() == "I" && ref.parameterTypes[1].toString() == "I") {
                        if (method.replaceVirtualWithStatic(i, ins, setFlagsStatic)) patchedCount++
                    }
                }
            }
        }

        if (patchedCount == 0) {
            throw PatchException("Netflix Window.addFlags/setFlags call sites not found")
        }
    }
}
