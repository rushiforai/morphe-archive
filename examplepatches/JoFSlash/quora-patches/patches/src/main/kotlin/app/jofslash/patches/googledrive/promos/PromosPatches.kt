package app.jofslash.patches.googledrive.promos

import app.jofslash.patches.googledrive.shared.Constants.COMPATIBILITY_GOOGLE_DRIVE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PROMO_CONTEXT =
    "Lcom/google/android/libraries/internal/growth/growthkit/internal/common/PromoContext;"
private const val PERMISSION_PROMPT =
    "Lcom/google/android/libraries/internal/growth/growthkit/internal/ui/impl/permissionprompt/PermissionRequestFragment;"
private const val UPDATE_NUDGE = "Lcom/google/android/libraries/appselements/appupdate/AppVersionNudgeActivity;"

/** The view model of the Google One banner above the file lists, as it names itself in the log. */
private const val BANNER_LOG_NAME =
    "com/google/android/apps/docs/drive/home/g1promobanner/presentation/G1PromoBannerViewModel"

private fun Method.uses(type: String) = implementation?.instructions?.any {
    (it.opcode == Opcode.CONST_CLASS || it.opcode == Opcode.NEW_INSTANCE) &&
            ((it as ReferenceInstruction).reference as TypeReference).type == type
} == true

/** GrowthKit's "show this promo in this activity, next to this view". */
private fun Method.showsPromo() = returnType == "V" && implementation != null && parameterTypes.size == 4 &&
        parameterTypes[1].toString() == "Landroid/view/View;" && parameterTypes[2].toString() == PROMO_CONTEXT

@Suppress("unused")
val hidePromosPatch = bytecodePatch(
    name = "Hide promos",
    description = "Hides the pop-ups and tips about Drive's features, requests to rate the app and reminders to " +
            "update it.",
    default = true
) {
    category("Ads and promos")
    compatibleWith(COMPATIBILITY_GOOGLE_DRIVE)

    execute {
        val found = mutableListOf<Method>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                // Requests for a permission, such as notifications, stay.
                val promo = method.showsPromo() && classDef.methods.none { it.uses(PERMISSION_PROMPT) }
                val nudge = method.returnType == "V" && method.parameterTypes.isEmpty() && method.uses(UPDATE_NUDGE)
                if (promo || nudge) found += method
            }
        }
        if (found.none { it.showsPromo() }) throw PatchException("Couldn't find where promos are shown")
        if (found.all { it.showsPromo() }) throw PatchException("Couldn't find where the update reminder is shown")

        found.forEach { method ->
            mutableClassDefBy(method.definingClass).methods.single {
                it.name == method.name && it.returnType == method.returnType &&
                        it.parameterTypes.map(Any::toString) == method.parameterTypes.map(Any::toString)
            }.returnEarly()
        }
    }
}

internal object BannerViewModelFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf(BANNER_LOG_NAME),
)

@Suppress("unused")
val hideGoogleOneBannersPatch = bytecodePatch(
    name = "Hide Google One banners",
    description = "Hides the Google One banners about storage above the file lists. Drive's side menu still shows " +
            "how much space is used.",
    default = true
) {
    category("Ads and promos")
    compatibleWith(COMPATIBILITY_GOOGLE_DRIVE)

    execute {
        // The banner is drawn from two Compose states of the view model, empty at first. Never fill them.
        val viewModel = BannerViewModelFingerprint.classDef
        val states = viewModel.fields.map { it.type }.toSet()
        var removed = 0
        viewModel.methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.indices.filter { i ->
                val insn = instructions[i]
                insn.opcode == Opcode.INVOKE_INTERFACE &&
                        ((insn as ReferenceInstruction).reference as MethodReference).let {
                            it.definingClass in states && it.returnType == "V" &&
                                    it.parameterTypes.map(Any::toString) == listOf("Ljava/lang/Object;")
                        }
            }.reversed().forEach { i ->
                method.removeInstruction(i)
                removed++
            }
        }
        if (removed == 0) throw PatchException("Couldn't find where the Google One banner is set")
    }
}
