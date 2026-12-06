/*
 * Copyright 2026 humzakh, IMXEren.
 * https://github.com/humzakh/HK-Morphe-Patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.upstream.humzakh.fix.random

import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object RandomRequestBuildUrlFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    strings = listOf("r/random.json", "r/randnsfw.json"),
    custom = { _, classDef -> classDef.sourceFile == "RandomRequest.java" }
)

internal object ParseRandomNetworkResponseFingerprint : Fingerprint(
    name = "parseNetworkResponse",
    returnType = "Lcom/android/volley/Response;",
    custom = { _, classDef -> classDef.sourceFile == "RandomRequest.java" }
)
