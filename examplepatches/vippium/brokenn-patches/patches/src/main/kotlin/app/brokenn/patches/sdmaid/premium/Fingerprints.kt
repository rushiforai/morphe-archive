package app.brokenn.patches.sdmaid.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

/**
 * `e8.h` is SD Maid's upgrade control. Every feature and screen asks it whether a licence is
 * owned through `uc.p.L3(...)`, which delegates to `SDMContext.getUpgradeControl().b(licence)`,
 * so this single boolean is the real paywall behind Databases, Duplicates, AppCleaner and the
 * Scheduler.
 */
internal object UpgradeControlFingerprint : Fingerprint(
    definingClass = "Le8/h;",
    name = "b",
    parameters = listOf("Le8/c;"),
    returnType = "Z",
)

/**
 * `AccountData` is the licence model built from the account response
 * (`LicenseType.SDM_PRO_VERSION`). Its `b()` set is what `c()` and the version tag in the
 * header are derived from, so the Pro licences have to be forced here rather than in the UI.
 */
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

/**
 * The remaining `e8.i` implementations the app can be constructed with: the billing backed
 * licence (`h8.a`), the grace period fallback (`g8.f`, also reached through `e8.b`) and the
 * empty no-op stub (`e8.a`). Any of them can own the upgrade control, so all of them report
 * Pro as well.
 */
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
