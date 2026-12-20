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
    definingClass = "Lk04/c;",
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
 * registry. Byte cases 11 = ADB enabled, 12 = device secure (keyguard),
 * 13 = VPN transport present, 14 = default proxy present, 15 = SIM state.
 * The patch answers with clean values for these cases only; every other
 * case runs the stock probe.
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
 * Companion signal lambdas. Byte cases 14 = su binary present, 15 = qemu
 * emulator artefacts present, 16 = debugger connected. Cases are answered
 * clean (false); the remaining identity probes (Build fields, CPU info,
 * codecs) keep their real values.
 */
private object BuildSignalsFingerprint : Fingerprint(
    definingClass = "Lh40/c7;",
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
 * Default signal lambda branch: runs raw `getprop` (dispatched as byte
 * case 0x1d). Answered null.
 */
private object GetpropDumpFingerprint : Fingerprint(
    definingClass = "Lh40/c7;",
    name = "invoke",
    parameters = emptyList(),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf("getprop")
)

/**
 * Shell-dump companion lambda: byte case 0 runs raw `service list`.
 * Answered null.
 */
private object ServiceListDumpFingerprint : Fingerprint(
    definingClass = "Lh41/cd;",
    name = "invoke",
    parameters = emptyList(),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf("service", "list")
)

private fun fakeBooleanReturnSmali(
    owner: String,
    field: String,
    case: Int,
    value: Boolean,
    label: String
): String {
    val boolean = if (value) "TRUE" else "FALSE"
    return """
        iget-byte v0, p0, $owner->$field:B
        const/16 v1, 0x${case.toString(16)}
        if-ne v0, v1, :not_$label
        sget-object v0, Ljava/lang/Boolean;->$boolean:Ljava/lang/Boolean;
        return-object v0
        :not_$label
    """.trimIndent()
}

private fun cleanPropertiesSmali(owner: String): String =
    """
        sget-object v0, Lp96/bb;->CD:Lp96/bb;
        iput-object v0, p0, $owner->N:Ljava/util/List;
        iput-object v0, p0, $owner->P:Ljava/util/List;
        iput-object v0, p0, $owner->Q:Ljava/util/List;
        iput-object v0, p0, $owner->R:Ljava/util/List;
        const-string v0, "release-keys"
        iput-object v0, p0, $owner->M:Ljava/lang/String;
    """.trimIndent()

private fun deviceSignalsSmali(owner: String): String =
    """
        ${fakeBooleanReturnSmali(owner, "CD", 11, false, "adb")}
        ${fakeBooleanReturnSmali(owner, "CD", 12, true, "secure")}
        ${fakeBooleanReturnSmali(owner, "CD", 13, false, "vpn")}
        ${fakeBooleanReturnSmali(owner, "CD", 14, false, "proxy")}
        iget-byte v0, p0, $owner->CD:B
        const/16 v1, 0xf
        if-ne v0, v1, :not_sim
        const/4 v0, 0x5
        invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
        move-result-object v0
        return-object v0
        :not_sim
    """.trimIndent()

private fun buildSignalsSmali(owner: String): String =
    """
        ${fakeBooleanReturnSmali(owner, "CD", 14, false, "su")}
        ${fakeBooleanReturnSmali(owner, "CD", 15, false, "qemu")}
        ${fakeBooleanReturnSmali(owner, "CD", 16, false, "debugger")}
    """.trimIndent()

private fun getpropDumpSmali(owner: String): String =
    """
        iget-byte v0, p0, $owner->CD:B
        const/16 v1, 0x1d
        if-ne v0, v1, :not_getprop
        const/4 v0, 0x0
        return-object v0
        :not_getprop
    """.trimIndent()

private fun serviceListDumpSmali(owner: String): String =
    """
        iget-byte v0, p0, $owner->CD:B
        if-nez v0, :not_services
        const/4 v0, 0x0
        return-object v0
        :not_services
    """.trimIndent()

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
        val propertiesMatch = SiftDevicePropertiesInitFingerprint.match()
        val propertiesInit = propertiesMatch.method
        val returnIndex = propertiesInit.implementation!!.instructions.size - 1
        propertiesInit.addInstructions(
            returnIndex,
            cleanPropertiesSmali(propertiesMatch.originalClassDef.type)
        )

        val deviceSignals = DeviceSignalsFingerprint.match()
        deviceSignals.method.addInstructions(
            0,
            deviceSignalsSmali(deviceSignals.originalClassDef.type)
        )

        val buildSignals = BuildSignalsFingerprint.match()
        buildSignals.method.addInstructions(
            0,
            buildSignalsSmali(buildSignals.originalClassDef.type)
        )

        val getprop = GetpropDumpFingerprint.match()
        getprop.method.addInstructions(
            0,
            getpropDumpSmali(getprop.originalClassDef.type)
        )

        val serviceList = ServiceListDumpFingerprint.match()
        serviceList.method.addInstructions(
            0,
            serviceListDumpSmali(serviceList.originalClassDef.type)
        )
    }
}
