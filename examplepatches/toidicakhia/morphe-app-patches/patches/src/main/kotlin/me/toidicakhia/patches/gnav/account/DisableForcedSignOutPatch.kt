package me.toidicakhia.patches.gnav.account

import app.morphe.patcher.patch.*

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.gnav.premium.ForcedSignOutWipeFingerprint
import me.toidicakhia.patches.gnav.referencesString
import me.toidicakhia.patches.gnav.setRegisterConstAfter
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
    definingClass = "Lcom/gnavigation/mobile/MainActivity;", name = "onResume", returnType = "V",
    parameters = emptyList(), strings = listOf("signed_out_elsewhere"))

internal object RouteSignedInElsewhereErrorMapperFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    parameters = listOf("I", "Ljava/lang/String;"),
    strings = listOf(
        "PREMIUM_REQUIRED",
        "UNAUTHORIZED",
        "SIGNED_IN_ELSEWHERE",
        "ROUTE_DAILY_LIMIT",
        "ROUTING_SIGNED_IN_ELSEWHERE",
    ),
    custom = { method, _ ->
        method.referencesString("ROUTING_PREMIUM_REQUIRED") &&
            method.referencesString("ROUTING_SIGN_IN_REQUIRED") &&
            method.referencesString("ROUTING_ACCOUNT_DAILY_LIMIT")
    },
)

/**
 * Replaces the route-layer `ROUTING_SIGNED_IN_ELSEWHERE` code emitted when the routing
 * server rejects a request with HTTP 401 / `SIGNED_IN_ELSEWHERE` with the generic
 * `ROUTING_HTTP_401` code. This keeps forced sign-out handling out of route refreshes
 * (including the Recalculate route action) and allows the regular route-provider
 * fallback chain to run instead of aborting with a sign-out error.
 */
internal fun rewriteRouteSignedInElsewhereErrorCode(method: MutableMethod): Int {
    val insns = method.implementation?.instructions
        ?: throw PatchException("Missing implementation in ${method.definingClass}->${method.name}")
    var replaced = 0
    for (index in insns.size - 1 downTo 0) {
        val insn = insns[index]
        if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) continue
        val literal = ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ?: continue
        if (literal != "ROUTING_SIGNED_IN_ELSEWHERE") continue
        val register = (insn as? OneRegisterInstruction)?.registerA
            ?: throw PatchException(
                "Unexpected ${insn.opcode} without destination register in ${method.definingClass}->${method.name}",
            )
        method.replaceInstruction(index, "const-string v$register, \"ROUTING_HTTP_401\"")
        replaced++
    }
    return replaced
}

@Suppress("unused")
val gnavDisableForcedSignOutPatch = patch(
    name = "Ignore single-device forced sign-out",
    description = "Prevents forced sign-out banners and local session wipes when using the same account across multiple devices.",
    default = true,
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
        uiHandlerMethod.returnEarly(false)

        // Prepend return-void at index 0 without deleting existing instructions so UnlockPremiumPatch's
        // instruction scan over the same method remains intact regardless of execution order.
        wipeMethod.returnEarly()

        // Neutralize MainActivity.onResume()'s direct signed_out_elsewhere SharedPreferences check
        // so an existing flag never triggers logout/wipe or shows the forced-sign-out banner.
        val onResumeMethod = MainActivityOnResumeForcedSignOutFingerprint.method
        val onResumeInsns = onResumeMethod.implementation?.instructions
            ?: throw PatchException(
                "Missing implementation in ${onResumeMethod.definingClass}->${onResumeMethod.name}",
            )
        val keyIdx = onResumeInsns.indexOfFirst { insn ->
            (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "signed_out_elsewhere"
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

        // Make route requests that the server rejects with SIGNED_IN_ELSEWHERE behave like a
        // generic HTTP 401 instead of a forced sign-out. This covers both the initial route
        // calculation and the Recalculate route button, and lets route-provider fallback run.
        val routeErrorMapper = RouteSignedInElsewhereErrorMapperFingerprint.method
        val rewritten = rewriteRouteSignedInElsewhereErrorCode(routeErrorMapper)
        if (rewritten != 1) {
            throw PatchException(
                "Expected exactly 1 ROUTING_SIGNED_IN_ELSEWHERE mapping in " +
                    "${routeErrorMapper.definingClass}->${routeErrorMapper.name}, found $rewritten",
            )
        }
    }
}
