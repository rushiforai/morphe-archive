package app.brokenn.patches.sdmaid.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

internal object UpgradeControlFingerprint : Fingerprint(
    definingClass = "Le8/h;",
    name = "b",
    parameters = listOf("Le8/c;"),
    returnType = "Z",
)

internal object AccountLicenceSetFingerprint : Fingerprint(
    definingClass = "Leu/thedarken/sdm/main/core/upgrades/account/AccountData;",
    name = "b",
    parameters = listOf(),
    returnType = "Ljava/util/Set;",
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Le8/c;",
            name = "u",
            type = "Ljava/util/List;",
        ),
    ),
)

internal object AccountLicenceFingerprint : Fingerprint(
    definingClass = "Leu/thedarken/sdm/main/core/upgrades/account/AccountData;",
    name = "c",
    parameters = listOf(),
    returnType = "Z",
)

internal object StoreLicenceFingerprint : Fingerprint(
    definingClass = "Lh8/a;",
    name = "c",
    parameters = listOf(),
    returnType = "Z",
)

internal object GraceLicenceFingerprint : Fingerprint(
    definingClass = "Lg8/f;",
    name = "c",
    parameters = listOf(),
    returnType = "Z",
)

internal object NoLicenceFingerprint : Fingerprint(
    definingClass = "Le8/a;",
    name = "c",
    parameters = listOf(),
    returnType = "Z",
)
