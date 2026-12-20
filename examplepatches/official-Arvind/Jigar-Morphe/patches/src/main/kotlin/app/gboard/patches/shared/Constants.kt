/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.gboard.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/** Gboard. */
object Constants {
    const val PACKAGE = "com.google.android.inputmethod.latin"

    /**
     * SHA-256 of the certificate Gboard ships signed with (the API-33 signer). Gboard keeps the same digest in
     * `SignatureUtils` and compares it with its own signature before enabling features that only Google's build
     * is allowed to use. A patched build can never match, so the signature patch makes that comparison answer yes.
     */
    const val SIGNATURE = "7CE83C1B71F3D572FED04C8D40C5CB10FF75E6D87D9DF6FBD53F0468C2905053"

    /** The APKMirror upload is a bundle (base + ABI + density splits), so it is declared as APKM. */
    val COMPATIBILITY_GBOARD = Compatibility(
        name = "Gboard",
        packageName = PACKAGE,
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x4285F4,
        targets = listOf(
            AppTarget(version = "18.8.3.1022711984-release-arm64-v8a"),
            AppTarget(version = "18.8.4.1022711984-release-arm64-v8a"),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}

/** The experiments and feature settings Gboard uses, and the switches that decide which ones this patch turns on. */
internal object FlagGroups {
    /** `Lrqn;->g()Ljava/lang/Object;` sits in the value of every one of these, so it is found without a class name. */
    const val MISSING_VALUE = "Invalid flag: "

    /** Gboard's three groups of switches; the keys are the ones the Jigar Morphe screen writes. */
    const val FEATURES = "gboard_features"
    const val LOOK = "gboard_look"
    const val CLIPBOARD = "gboard_clipboard"
}
