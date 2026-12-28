/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val CALL_AUDIO_ROUTE_GUARD = "Lapp/zaxor/extension/zalo/call/CallAudioRouteGuard;"

private object AudioGuardHelperFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(string("requestAudioFocus result "), string("CallAudioManagerRouter")),
)

private object AudioGuardManualRouteFingerprint : Fingerprint(
    classFingerprint = AudioGuardHelperFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(opcode(Opcode.INVOKE_INTERFACE)),
)

internal val callAudioRouteGuardPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.CALL_AUDIO_ROUTE_GUARD)
        check(AudioGuardHelperFingerprint.matchAll(1..1).size == 1)

        val helperCls = AudioGuardHelperFingerprint.originalClassDef
        val routeTo = AudioGuardManualRouteFingerprint.method
        val routeEnumType = routeTo.parameterTypes.single().toString()
        val routeCls = classDefBy(routeEnumType)
        check(routeCls.superclass == "Ljava/lang/Enum;") { "CallAudioRouteGuard: $routeEnumType is not an enum" }

        // 1. Record manual route selection by the user.
        routeTo.addInstructions(
            0,
            "invoke-static {p1}, $CALL_AUDIO_ROUTE_GUARD->onManualRouteSelected(Ljava/lang/Enum;)V",
        )
        registerHooks(PatchId.CALL_AUDIO_ROUTE_GUARD, routeTo)

        // 2. Guard CallAudioManagerRouter implementations accepting (RouteEnum, Z)V against auto-Bluetooth hijack.
        val routerImplCandidates = mutableListOf<String>()
        for (field in helperCls.fields) {
            val fType = field.type
            if (!fType.startsWith("L") || fType.startsWith("Ljava/") || fType.startsWith("Landroid/") || fType.startsWith("Lkotlinx/")) continue
            val fCls = classDefBy(fType)
            if (fCls.methods.any { m ->
                    m.returnType == "V" && m.parameterTypes.map(CharSequence::toString) == listOf(routeEnumType, "Z")
                }
            ) {
                routerImplCandidates += fType
            }
        }
        for (routerType in routerImplCandidates) {
            val routerCls = mutableClassDefBy(routerType)
            val selectMethod = routerCls.methods.firstOrNull { m ->
                m.returnType == "V" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf(routeEnumType, "Z") &&
                    m.implementation != null
            } ?: continue
            val impl = selectMethod.implementation!!
            if (impl.registerCount - 3 >= 1) {
                val first = impl.instructions.first()
                selectMethod.addInstructionsWithLabels(
                    0,
                    """
                    invoke-static {p1, p2}, $CALL_AUDIO_ROUTE_GUARD->shouldBlockAutoRoute(Ljava/lang/Enum;Z)Z
                    move-result v0
                    if-eqz v0, :allow_route
                    return-void
                    """.trimIndent(),
                    ExternalLabel("allow_route", first),
                )
                registerHooks(PatchId.CALL_AUDIO_ROUTE_GUARD, selectMethod)
            }
        }

        // 3. Reset preferred route on call service destroy.
        val destroy = ZaloVoipAndMessageAnchor.CallServiceDestroyFingerprint.methodOrNull
        if (destroy != null) {
            destroy.addInstructions(0, "invoke-static {}, $CALL_AUDIO_ROUTE_GUARD->resetSession()V")
            registerHooks(PatchId.CALL_AUDIO_ROUTE_GUARD, destroy)
        }

        attachZaxorSettings("attachCallAudioRouteGuard")
    }
}
