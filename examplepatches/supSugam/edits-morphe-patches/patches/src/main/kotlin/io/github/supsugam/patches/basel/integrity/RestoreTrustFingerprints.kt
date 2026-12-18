package io.github.supsugam.patches.basel.integrity

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

internal object PackageSignaturesExtractFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/content/pm/SigningInfo;",
            name = "hasMultipleSigners",
            returnType = "Z",
        ),
        methodCall(
            definingClass = "Landroid/content/pm/SigningInfo;",
            name = "hasPastSigningCertificates",
            returnType = "Z",
        ),
        methodCall(
            definingClass = "Landroid/content/pm/SigningInfo;",
            name = "getApkContentsSigners",
            returnType = "[Landroid/content/pm/Signature;",
        ),
    ),
    custom = { method, classDef ->
        // Matches C176286wc.A00(): returns the obfuscated AppSignatures wrapper, not java.lang.Object.
        method.returnType != "Ljava/lang/Object;" &&
            classDef.fields.any { field -> field.type == "Landroid/content/pm/PackageInfo;" }
    },
)
