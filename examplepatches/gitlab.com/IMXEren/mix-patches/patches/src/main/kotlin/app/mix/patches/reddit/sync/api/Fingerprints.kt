/*
 * Copyright 2026 wchill, IMXEren.
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.api

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal object BearerTokenFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf(string("Basic ", StringComparisonType.CONTAINS)),
    custom = { _, classDef -> classDef.sourceFile == "OAuthLoginHelper.java" },
)

internal object AuthorizationUrlFingerprint : Fingerprint(
    strings = listOf(string("authorize.compact?client_id=", StringComparisonType.CONTAINS)),
)

internal object RedirectUriFingerprint : Fingerprint(
    strings = listOf("http://redditsync/auth"),
)

internal object UserAgentFingerprint : Fingerprint(
    strings = listOf(
        string("android:com.laurencedawson.reddit_sync", StringComparisonType.CONTAINS),
    ),
    custom = { _, classDef -> classDef.sourceFile == "AccountSingleton.java" },
)

internal object PiracyDetectionFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference?.toString() == "Lcom/github/javiersantos/piracychecker/PiracyChecker;"
        } == true
    },
)
