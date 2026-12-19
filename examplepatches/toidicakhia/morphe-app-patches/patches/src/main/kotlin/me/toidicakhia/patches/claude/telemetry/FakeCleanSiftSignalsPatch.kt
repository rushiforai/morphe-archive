/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.claude.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import me.toidicakhia.patches.shared.Constants.CLAUDE_COMPATIBILITY

/**
 * Sift device-properties model (`AndroidDeviceProperties`). The
 * constructor copies in the collector's evidence lists (su files,
 * root-related packages, suspicious properties, writable system dirs)
 * and `Build.TAGS`. Overwriting those fields just before the
 * constructor returns keeps the real device identity (manufacturer,
 * model, Android ID, carrier, …) while reporting no root evidence and
 * a release build tag.
 */
private object SiftDevicePropertiesInitFingerprint : Fingerprint(
    definingClass = "Lj97/d;",
    name = "<init>",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/util/ArrayList;",
        "Ljava/util/List;",
        "Ljava/util/ArrayList;",
        "Ljava/util/ArrayList;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    strings = listOf("1.3.1")
)

/**
 * Device-signal lambdas registered by hex key into the Sift signal
 * registry. Byte cases: 10 = ADB enabled, 11 = device secure (keyguard),
 * 12 = VPN transport present, 13 = default proxy present,
 * 14 = SIM state. The patch answers with clean values for these cases
 * only; every other case runs the stock probe.
 */
private object DeviceSignalsFingerprint : Fingerprint(
    definingClass = "Ld42/fl;",
    name = "invoke",
    parameters = emptyList(),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf("adb_enabled")
)

/**
 * Companion signal lambdas: byte case 21 = su binary present,
 * 22 = qemu emulator artefacts present, 23 = debugger connected.
 * Cases are answered clean (false); the remaining identity probes
 * (Build fields, CPU info, codecs) keep their real values.
 */
private object BuildSignalsFingerprint : Fingerprint(
    definingClass = "Lh30/dd;",
    name = "invoke",
    parameters = emptyList(),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf(
        "/system/bin/su",
        "/vendor/bin/qemu-props",
    )
)

/**
 * Shell-dump companion signals: byte case 6 = raw `getprop` output,
 * 7 = `service list` output. Both are answered null.
 */
private object SystemDumpSignalsFingerprint : Fingerprint(
    definingClass = "Lh35/q;",
    name = "invoke",
    parameters = emptyList(),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf("getprop", "service")
)

private fun fakeBooleanReturnSmali(owner: String, case: Int, value: Boolean, label: String): String {
    val boolean = if (value) "TRUE" else "FALSE"
    return """
        iget-byte v0, p0, $owner->CF:B
        const/16 v1, 0x${case.toString(16)}
        if-ne v0, v1, :not_$label
        sget-object v0, Ljava/lang/Boolean;->$boolean:Ljava/lang/Boolean;
        return-object v0
        :not_$label
    """.trimIndent()
}

@Suppress("unused")
val claudeFakeCleanSiftSignalsPatch = bytecodePatch(
    name = "Fake clean Sift device signals",
    description = "Reports clean values for Sift's risk signals (no root evidence, " +
            "no emulator artefacts, no VPN/proxy/ADB/debugger, release build tags) " +
            "while keeping the real device identity in Sift events.",
    default = false
) {
    compatibleWith(CLAUDE_COMPATIBILITY)

    execute {
        // AndroidDeviceProperties: clear the evidence lists and build
        // tags right before the constructor returns.
        val propertiesInit = SiftDevicePropertiesInitFingerprint.match().method
        val returnIndex = propertiesInit.implementation!!.instructions.size - 1
        propertiesInit.addInstructions(
            returnIndex,
            """
                sget-object v0, Lp87/b9;->CF:Lp87/b9;
                iput-object v0, p0, Lj97/d;->N:Ljava/util/List;
                iput-object v0, p0, Lj97/d;->P:Ljava/util/List;
                iput-object v0, p0, Lj97/d;->Q:Ljava/util/List;
                iput-object v0, p0, Lj97/d;->R:Ljava/util/List;
                const-string v0, "release-keys"
                iput-object v0, p0, Lj97/d;->M:Ljava/lang/String;
            """.trimIndent()
        )

        // Device signals: ADB off, device secure, no VPN, no proxy,
        // SIM ready (state 5).
        val deviceSignals = DeviceSignalsFingerprint.match().method
        deviceSignals.addInstructions(
            0,
            """
                ${fakeBooleanReturnSmali("Ld42/fl;", 10, false, "adb")}
                ${fakeBooleanReturnSmali("Ld42/fl;", 11, true, "secure")}
                ${fakeBooleanReturnSmali("Ld42/fl;", 12, false, "vpn")}
                ${fakeBooleanReturnSmali("Ld42/fl;", 13, false, "proxy")}
                iget-byte v0, p0, Ld42/fl;->CF:B
                const/16 v1, 0xe
                if-ne v0, v1, :not_sim
                const/4 v0, 0x5
                invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v0
                return-object v0
                :not_sim
            """.trimIndent()
        )

        // Build signals: no su binaries, no qemu artefacts, no debugger.
        val buildSignals = BuildSignalsFingerprint.match().method
        buildSignals.addInstructions(
            0,
            """
                ${fakeBooleanReturnSmali("Lh30/dd;", 21, false, "su")}
                ${fakeBooleanReturnSmali("Lh30/dd;", 22, false, "qemu")}
                ${fakeBooleanReturnSmali("Lh30/dd;", 23, false, "debugger")}
            """.trimIndent()
        )

        // Shell dumps: answer no raw getprop / service list output.
        val systemDumps = SystemDumpSignalsFingerprint.match().method
        systemDumps.addInstructions(
            0,
            """
                iget-byte v0, p0, Lh35/q;->CF:B
                const/16 v1, 0x6
                if-ne v0, v1, :not_getprop
                const/4 v0, 0x0
                return-object v0
                :not_getprop
                iget-byte v0, p0, Lh35/q;->CF:B
                const/16 v1, 0x7
                if-ne v0, v1, :not_services
                const/4 v0, 0x0
                return-object v0
                :not_services
            """.trimIndent()
        )
    }
}
