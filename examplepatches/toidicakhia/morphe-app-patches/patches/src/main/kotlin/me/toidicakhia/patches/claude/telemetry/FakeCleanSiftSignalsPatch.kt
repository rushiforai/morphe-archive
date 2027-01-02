/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.claude.telemetry

import app.morphe.patcher.patch.*

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.AccessFlags
import me.toidicakhia.patches.shared.Constants.CLAUDE_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CLAUDE_XAPK_COMPATIBILITY

/**
 * Sift device-properties model (`AndroidDeviceProperties`). The
 * constructor copies in the collector's evidence lists (su files,
 * root-related packages, suspicious properties, writable system dirs)
 * and `Build.TAGS`. Overwriting those fields just before the
 * constructor returns keeps the real device identity (manufacturer,
 * model, Android ID, carrier, …) while reporting no root evidence and
 * a release build tag.
 *
 * Since 1.261228.19 the app no longer ships the separate device/build signal lambda
 * groups that the patch used to fake (ADB, device-secure, VPN, proxy,
 * SIM, boot count, Android ID, memory, sensors, su, qemu, debugger and
 * shell getprop/service dumps). The remaining Sift payload is the
 * device-properties model, whose root-evidence lists and build tags
 * are cleaned below.
 */
private object SiftDevicePropertiesInitFingerprint : Fingerprint(
    definingClass = "Lk19/c;",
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
    strings = listOf("1.3.1"),
)

private fun cleanPropertiesSmali(owner: String): String =
    """
        sget-object v0, Lq14/b7;->CJ:Lq14/b7;
        iput-object v0, p0, $owner->N:Ljava/util/List;
        iput-object v0, p0, $owner->P:Ljava/util/List;
        iput-object v0, p0, $owner->Q:Ljava/util/List;
        iput-object v0, p0, $owner->R:Ljava/util/List;
        const-string v0, "release-keys"
        iput-object v0, p0, $owner->M:Ljava/lang/String;
    """.trimIndent()

@Suppress("unused")
val claudeFakeCleanSiftSignalsPatch = patch(
    name = "Fake clean Sift device signals",
    description = "Reports clean values for Sift's device-properties model (no root " +
        "evidence, release build tags) while keeping the real device identity in Sift events.",
    default = false,
) {
    compatibleWith(CLAUDE_COMPATIBILITY, CLAUDE_XAPK_COMPATIBILITY)

    execute {
        val propertiesMatch = SiftDevicePropertiesInitFingerprint.match()
        val propertiesInit = propertiesMatch.method
        val returnIndex = propertiesInit.implementation!!.instructions.size - 1
        propertiesInit.addInstructions(returnIndex, cleanPropertiesSmali(propertiesMatch.originalClassDef.type))
    }
}
