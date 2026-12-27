package dev.hyzor.patches.solidexplorer.pro

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/** `LicenseDetails.toString()`. The class is renamed in 3.7.x, but its data-class text is not. */
object LicenseDetailsToStringFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("LicenseDetails(state="),
)

/**
 * `LicensingManager.initialize(...)`, the only writer of the `isInitialized` flag. The parameter
 * list is not pinned because it contains obfuscated types.
 */
object LicensingManagerInitializeFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("initialize() done: state="),
        fieldAccess(opcode = Opcode.SPUT_BOOLEAN, type = "Z"),
    ),
)
