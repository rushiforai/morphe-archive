package app.zdrgon.patches.photoretouch.premium

import app.morphe.patcher.Fingerprint
import app.zdrgon.patches.photoretouch.shared.Strings
import com.android.tools.smali.dexlib2.AccessFlags

internal object IsProFingerprint : Fingerprint(
    definingClass = "Lzs;",
    name = "isPro",
    returnType = "Z",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object ProStateFingerprint : Fingerprint(
    definingClass = "Lsq0;",
    name = "n",
    returnType = "Z",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object ProStateReaderFingerprint : Fingerprint(
    definingClass = "Lsq0;",
    name = "d",
    returnType = "Z",
    parameters = listOf("Lcf3;", "Z"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

internal object ProStateWriterFingerprint : Fingerprint(
    definingClass = "Lsq0;",
    name = "q",
    returnType = "V",
    parameters = listOf("Lcf3;", "Ljava/lang/Object;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

internal object BaseActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lzs;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
    strings = listOf(Strings.UNLOCK_PREMIUM_ON_CREATE_ANCHOR),
)
