package app.ghostknow.patches.ultrasurf

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_ULTRASURF
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Ultrasurf VPN (us.ultrasurf.mobile.ultrasurf) gates almost everything on one
 * static boolean field, `UltraVpnService.D`, the app's global "is premium" flag.
 *
 * It is written from four places: the `mIsPro` SharedPreferences value at
 * startup (`MyApplication`), the RevenueCat customer-info callback (entitlement
 * `"premium"` active, or the "earned premium" expiry timestamp still in the
 * future), the purchase/restore callbacks, and the reward-expiry reset in
 * `MainActivity.onResume`. It is then read from ~17 places: the ad entry point
 * (`loadAds`, which returns immediately while premium), the interstitial and
 * app-open scheduling, the VPN server configuration in `UltraVpnService`, the
 * paywall/upgrade UI, and the subscription buttons.
 *
 * Instead of hooking each writer, this patch rewrites every read of the field:
 * all `sget-boolean vX, UltraVpnService.D` instructions are replaced with
 * `const vX, 0x1`, so the whole app behaves as a premium member regardless of
 * the subscription state, the stored preference or the earned-premium timer.
 * Because every ad surface checks the flag before loading, banner, interstitial
 * and app-open ads are skipped as well; the user-initiated rewarded videos on
 * the Rewards screen are untouched.
 *
 * The scan is by field reference, not by method name, so R8 re-obfuscation of
 * methods between releases does not break it. If a future release renames the
 * field, the patch fails fast with a clear error instead of silently doing
 * nothing.
 */
@Suppress("unused")
val paidVersionPatch = patch(
    name = "Paid version",
    description = "Forces the global premium flag to true everywhere, unlocking premium features and skipping banner, interstitial and app-open ads. Rewarded videos still work.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ULTRASURF)

    execute {
        // Fail fast if R8 renamed the premium field in a newer release.
        val owner = classDefBy(PREMIUM_FLAG_OWNER)
        val flagPresent = owner.fields.any {
            it.name == PREMIUM_FLAG_NAME &&
                it.type == "Z" &&
                (it.accessFlags and AccessFlags.STATIC.value) != 0
        }
        if (!flagPresent) {
            throw PatchException(
                "Premium flag field $PREMIUM_FLAG_NAME not found in $PREMIUM_FLAG_OWNER. " +
                    "The app may have renamed it in this release.",
            )
        }

        // Pass 1: collect the classes that read the flag. Immutable scan, no
        // class is made mutable unless it actually contains a read.
        val readerClasses = mutableListOf<String>()
        classDefForEach { classDef ->
            val readsFlag = classDef.methods.any { method ->
                method.instructionsOrNull?.any { it.isPremiumFlagRead() != null } == true
            }
            if (readsFlag) readerClasses += classDef.type
        }
        if (readerClasses.isEmpty()) {
            throw PatchException("No reads of the premium flag field were found.")
        }

        // Pass 2: replace every read with a constant true. The index is
        // re-scanned after each replacement: the smali builder normalizes
        // instruction sizes (payload alignment, goto widths) between
        // mutations, which can shift the following indexes.
        for (classType in readerClasses) {
            val mutableClass = mutableClassDefBy(classType)
            for (method in mutableClass.methods) {
                val instructions = method.instructionsOrNull ?: continue
                while (true) {
                    val index = instructions.indexOfFirst { it.isPremiumFlagRead() != null }
                    if (index < 0) break
                    val register = instructions[index].isPremiumFlagRead()!!
                    // const/4 only encodes 4-bit registers; const covers the rest.
                    val replacement = if (register <= 15) {
                        "const/4 v$register, 0x1"
                    } else {
                        "const v$register, 0x1"
                    }
                    method.replaceInstruction(index, replacement)
                }
            }
        }
    }
}

/**
 * Returns the destination register of an `sget-boolean` of the premium flag,
 * or null if this instruction is not one.
 */
private fun Instruction.isPremiumFlagRead(): Int? {
    if (this !is ReferenceInstruction) return null
    // sget-boolean has its own opcode in dexlib2, distinct from sget-object.
    if (opcode != Opcode.SGET_BOOLEAN) return null
    val reference = reference as? FieldReference ?: return null
    if (reference.definingClass != PREMIUM_FLAG_OWNER) return null
    if (reference.name != PREMIUM_FLAG_NAME) return null
    if (reference.type != "Z") return null
    return (this as OneRegisterInstruction).registerA
}

private const val PREMIUM_FLAG_OWNER = "Lus/ultrasurf/mobile/ultrasurf/UltraVpnService;"
private const val PREMIUM_FLAG_NAME = "D"
