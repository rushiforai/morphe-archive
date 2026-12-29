package app.jofslash.patches.mega.promos

import app.jofslash.patches.mega.shared.Constants.COMPATIBILITY_MEGA
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** MEGA's interface for the banners its servers send, such as "Try MEGA VPN". Its name is kept. */
private const val BANNER_REPOSITORY = "Lmega/privacy/android/domain/repository/BannerRepository;"

@Suppress("unused")
val hidePromoBannersPatch = bytecodePatch(
    name = "Hide promo banners",
    description = "Hides the cards on Home that advertise MEGA's other products, such as MEGA VPN and the password manager.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_MEGA)

    execute {
        // The repository asks MEGA's servers for the banners in the method that names the request "getBanners".
        val loads = buildList {
            classDefForEach { classDef ->
                if (BANNER_REPOSITORY !in classDef.interfaces) return@classDefForEach
                classDef.methods.filter { method ->
                    method.returnType == "Ljava/lang/Object;" &&
                        method.implementation?.instructions?.any {
                            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "getBanners"
                        } == true
                }.forEach { add(classDef to it) }
            }
        }
        if (loads.size != 1) throw PatchException("Expected one place that loads MEGA's banners, found ${loads.size}")
        val (classDef, method) = loads.single()
        // A suspend function may return its result at once: an empty list of banners.
        mutableClassDefBy(classDef).methods.single { it.name == method.name && it.parameterTypes == method.parameterTypes }
            .addInstructions(
                0,
                """
                    new-instance v0, Ljava/util/ArrayList;
                    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
                    return-object v0
                """,
            )
    }
}
