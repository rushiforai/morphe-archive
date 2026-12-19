package app.template.patches.aquamail.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_AQUAMAIL
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes ads."
) {
    compatibleWith(COMPATIBILITY_AQUAMAIL)

    execute {
        // 1. PromoManager_Market's "ads allowed" check (d1 in 2.8.2: a static debug flag, else
        // the free-user check) answers false. It gates the banner/native ad views (the promo view
        // factory returns null, which every caller already handles), the interstitial controller
        // (not created) and its show() call, and the ad consent prompt. AdMost is initialised
        // only once one of those controllers loads an ad, so the SDK stays uninitialised too.
        // The free-user check itself is not touched: config and upgrade promos also read it.
        val freeUserCheck = FreeUserCheckFingerprint.method
        val promoManager = mutableClassDefBy(PROMO_MANAGER)
        // The sibling promo-notification check (e1) has the same shape but reads three debug
        // flags; the ads check reads exactly one.
        val adsAllowed = promoManager.methods.filter { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Z" &&
                method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;") &&
                method.implementation != null
        }.filter { method ->
            val insns = method.implementation!!.instructions
            val callsFreeUserCheck = insns.any { insn ->
                val call = (insn as? ReferenceInstruction)?.reference as? MethodReference
                call != null && call.definingClass == freeUserCheck.definingClass &&
                    call.name == freeUserCheck.name && call.returnType == "Z" &&
                    call.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;")
            }
            val ownFlagReads = insns.count { insn ->
                insn.opcode == Opcode.SGET_BOOLEAN &&
                    ((insn as ReferenceInstruction).reference as FieldReference).definingClass == PROMO_MANAGER
            }
            callsFreeUserCheck && ownFlagReads == 1
        }
        if (adsAllowed.size != 1) {
            throw PatchException(
                "Disable ads (Aqua Mail): expected one ads-allowed check in $PROMO_MANAGER (static (Context)Z reading " +
                    "one debug flag and calling ${freeUserCheck.definingClass}->${freeUserCheck.name}), " +
                    "found ${adsAllowed.map { it.name }}",
            )
        }
        adsAllowed.single().returnEarly(false)

        // 2. The exit ad is never shown: the account list's back handling asks this check, which
        // stock answers false only for licensed users.
        AppExitAdShouldShowFingerprint.method.returnEarly(false)
    }
}
