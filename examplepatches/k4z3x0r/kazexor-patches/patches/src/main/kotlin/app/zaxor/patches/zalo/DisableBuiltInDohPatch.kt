/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags

private const val NATIVE_SOCKET = "Lcom/zing/zalocore/connection/socket/NativeSocket;"

private object NativeSocketSetDohFingerprint : Fingerprint(
    definingClass = NATIVE_SOCKET,
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        methodCall(
            definingClass = NATIVE_SOCKET,
            name = "nativeSetDohUrl",
        ),
    ),
)

@Suppress("unused")
val disableBuiltInDohPatch = patch(
    name = "Disable built-in DoH",
    description = "Opt-in toggle in Zaxor Settings to skip Zalo's built-in DoH setup so Android Private DNS, AdGuard, or NextDNS takes effect.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.DISABLE_BUILT_IN_DOH)
        check(NativeSocketSetDohFingerprint.matchAll(1..1).size == 1)

        val method = NativeSocketSetDohFingerprint.method
        val impl = method.implementation!!
        check(impl.registerCount - 1 >= 1) { "NativeSocket.setDohUrl has no free local register" }

        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->isBuiltInDohDisabled()Z
                move-result v0
                if-eqz v0, :zaxor_allow_doh
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_allow_doh", impl.instructions.first()),
        )

        registerHooks(PatchId.DISABLE_BUILT_IN_DOH, method)
        attachZaxorSettings("attachDisableBuiltInDoh")
    }
}
