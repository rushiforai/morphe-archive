package me.toidicakhia.patches.gnav.account

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.gnav.premium.ForcedSignOutWipeFingerprint
import me.toidicakhia.patches.gnav.setRegisterConstAfter
import me.toidicakhia.patches.gnav.stubReturnBoolean
import me.toidicakhia.patches.gnav.stubVoid
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY

internal object ForcedSignOutUiHandlerFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Lcom/gnavigation/mobile/MainActivity;", "Ljava/lang/String;"),
    strings = listOf(
        "signed_out_elsewhere",
        "SIGNED_IN_ELSEWHERE",
    ),
    custom = { method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags)
    },
)

internal object MainActivityOnResumeForcedSignOutFingerprint : Fingerprint(
    definingClass = "Lcom/gnavigation/mobile/MainActivity;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("signed_out_elsewhere"),
)

@Suppress("unused")
val gnavDisableForcedSignOutPatch = bytecodePatch(
    name = "Ignore single-device forced sign-out",
    description = "Prevents forced sign-out banners and local session wipes when using the same account across multiple devices.",
    default = false,
) {
    compatibleWith(GNAV_COMPATIBILITY)

    dependsOn(gnavBypassIntegrityPatch)

    execute {
        val uiHandlerMethod = ForcedSignOutUiHandlerFingerprint.method

        // Resolve the forced sign-out wipe helper before mutating anything.
        // Prefer ForcedSignOutWipeFingerprint directly; fall back to the static (Context, Z)V
        // call site inside the UI handler if UnlockPremiumPatch already NOPed wipe strings earlier.
        val wipeMethod = ForcedSignOutWipeFingerprint.methodOrNull
            ?: run {
                val wipeRef = uiHandlerMethod.implementation?.instructions
                    ?.asSequence()
                    ?.filter { it.opcode == Opcode.INVOKE_STATIC }
                    ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                    ?.singleOrNull { ref ->
                        ref.returnType == "V" &&
                            ref.parameterTypes.size == 2 &&
                            ref.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                            ref.parameterTypes[1].toString() == "Z"
                    }
                    ?: throw PatchException(
                        "Failed to locate forced sign-out wipe helper from ${uiHandlerMethod.definingClass}->${uiHandlerMethod.name}",
                    )
                mutableClassDefBy(wipeRef.definingClass).methods.singleOrNull { m ->
                    m.name == wipeRef.name &&
                        m.returnType == wipeRef.returnType &&
                        m.parameterTypes.map { it.toString() } == wipeRef.parameterTypes.map { it.toString() }
                } ?: throw PatchException("Failed to resolve mutable method for $wipeRef")
            }

        // Prevent triggering logout, clearing session prefs, or showing the forced-sign-out banner.
        uiHandlerMethod.stubReturnBoolean(false)

        // Prepend return-void at index 0 without deleting existing instructions so UnlockPremiumPatch's
        // instruction scan over the same method remains intact regardless of execution order.
        wipeMethod.stubVoid()

        // Neutralize MainActivity.onResume()'s direct signed_out_elsewhere SharedPreferences check
        // so an existing flag never triggers logout/wipe or shows the forced-sign-out banner.
        val onResumeMethod = MainActivityOnResumeForcedSignOutFingerprint.method
        val onResumeInsns = onResumeMethod.implementation?.instructions
            ?: throw PatchException(
                "Missing implementation in ${onResumeMethod.definingClass}->${onResumeMethod.name}",
            )
        val keyIdx = onResumeInsns.indexOfFirst { insn ->
            (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                "signed_out_elsewhere"
        }
        if (keyIdx < 0) {
            throw PatchException(
                "Missing 'signed_out_elsewhere' string in ${onResumeMethod.definingClass}->${onResumeMethod.name}",
            )
        }
        val getBooleanIdx = ((keyIdx + 1)..minOf(keyIdx + 6, onResumeInsns.lastIndex)).firstOrNull { idx ->
            val ref = (onResumeInsns[idx] as? ReferenceInstruction)?.reference as? MethodReference
            ref != null &&
                ref.definingClass == "Landroid/content/SharedPreferences;" &&
                ref.name == "getBoolean" &&
                ref.parameterTypes.size == 2 &&
                ref.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                ref.parameterTypes[1].toString() == "Z" &&
                ref.returnType == "Z"
        } ?: throw PatchException(
            "Missing SharedPreferences.getBoolean(String, Z)Z after 'signed_out_elsewhere' in ${onResumeMethod.definingClass}->${onResumeMethod.name}",
        )
        val moveResultIndex = getBooleanIdx + 1
        if (moveResultIndex > onResumeInsns.lastIndex || onResumeInsns[moveResultIndex].opcode != Opcode.MOVE_RESULT) {
            throw PatchException(
                "Expected MOVE_RESULT immediately after SharedPreferences.getBoolean in ${onResumeMethod.definingClass}->${onResumeMethod.name}",
            )
        }
        onResumeMethod.setRegisterConstAfter(moveResultIndex, 0)
    }
}
