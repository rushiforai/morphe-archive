package io.github.wunderwungiel.patches.mobioffice

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val LICENSE_LEVEL_TYPE = "Lcom/mobisystems/registration2/types/LicenseLevel;"

/** Compares the premium flag and the plan's level with the premium level, so it names all three. */
internal object LicenseLevelPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/mobisystems/registration2/SerialNumber2Office;",
    name = "isLicenseLevelPremium",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = LICENSE_LEVEL_TYPE, type = LICENSE_LEVEL_TYPE),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = LICENSE_LEVEL_TYPE),
    ),
)

/** The license state, `SerialNumber2` before obfuscation. The string is the seed of its encryption key. */
internal object LicenseStateConstructorFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/Object;", name = "<init>"),
        string("soif re0398u snf483sf"),
    ),
)

internal object TrialFingerprint : Fingerprint(
    classFingerprint = LicenseStateConstructorFingerprint,
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(string("isTrial")),
)

internal object LicenseLevelConstructorFingerprint : Fingerprint(
    definingClass = LICENSE_LEVEL_TYPE,
    name = "<init>",
    filters = listOf(fieldAccess(opcode = Opcode.IPUT, definingClass = "this", name = "_oldLicenseType")),
)

internal object OldLicenseTypeFingerprint : Fingerprint(
    definingClass = LICENSE_LEVEL_TYPE,
    returnType = "I",
    parameters = listOf(),
    filters = listOf(fieldAccess(opcode = Opcode.IGET, definingClass = "this", name = "_oldLicenseType")),
)

/** Picks the level of a pricing plan, `PricingPlan` before obfuscation. */
internal object PricingPlanLevelFingerprint : Fingerprint(
    returnType = LICENSE_LEVEL_TYPE,
    parameters = listOf(LICENSE_LEVEL_TYPE, "Ljava/util/Map;"),
    filters = listOf(string("OSP-A"), string("yes")),
)

internal object PricingPlanFeatureFingerprint : Fingerprint(
    classFingerprint = PricingPlanLevelFingerprint,
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", type = "Ljava/util/HashMap;"),
        methodCall(definingClass = "Ljava/util/HashMap;", name = "get", location = MatchAfterWithin(3)),
    ),
)

/** The default for all purchase screens. The two overrides already return false. */
internal object ShouldCheckIfPurchasedFingerprint : Fingerprint(
    name = "shouldCheckIfPurchased",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(literal(1)),
)

internal object StartAddOnsFingerprint : Fingerprint(
    definingClass = "Lcom/mobisystems/office/GoPremium/GoPremium;",
    name = "startAddOnsIfPremiumAndFinish",
    returnType = "V",
    parameters = listOf(),
)
