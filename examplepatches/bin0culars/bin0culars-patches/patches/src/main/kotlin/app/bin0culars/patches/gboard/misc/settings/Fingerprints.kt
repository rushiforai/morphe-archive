package app.bin0culars.patches.gboard.misc.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal object FlagManagerDumpFingerprint : Fingerprint(
    filters = listOf(
        string("FlagManager (V5):"),
        string("Ignored flag names: "),
    ),
)

internal object CreateFlagFingerprint : Fingerprint(
    classFingerprint = FlagManagerDumpFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("Ljava/lang/Class;", "Ljava/lang/String;", "Ljava/lang/Object;", "Z"),
)

internal object ResourceFlagFingerprint : Fingerprint(
    classFingerprint = FlagManagerDumpFingerprint,
    accessFlags = listOf(AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("Ljava/lang/String;", "Z"),
)

internal object SignatureCheckFingerprint : Fingerprint(
    filters = listOf(
        string("APK is signed by unrecognized certificates: "),
    ),
)
