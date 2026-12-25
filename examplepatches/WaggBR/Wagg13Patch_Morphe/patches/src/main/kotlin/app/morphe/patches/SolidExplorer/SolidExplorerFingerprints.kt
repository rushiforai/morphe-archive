package app.morphe.patches.solidexplorer

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * LicenseDetails.<init>: único construtor com 6 params; escreve o campo LicenseState.
 * Único ponto onde o estado de licença pode ser reescrito.
 */
object LicenseDetailsCtorFingerprint : Fingerprint(
    definingClass = LICENSE_DETAILS,
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        LICENSE_STATE,
        "Ljava/lang/String;",
        "Ljava/lang/Long;",
        "Ljava/lang/Long;",
        "Ljava/lang/String;",
        "I",
    ),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            definingClass = LICENSE_DETAILS,
            type = LICENSE_STATE,
        ),
    ),
)

/**
 * LicenseDetails.isPro(): ordinal() comparado com 5 (SUBSCRIBER) e 6 (PREMIUM_PRO).
 * Usado como condição do hook, o nome do método é derivado daqui.
 */
object LicenseDetailsIsProFingerprint : Fingerprint(
    definingClass = LICENSE_DETAILS,
    returnType = "Z",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        methodCall(
            definingClass = "Ljava/lang/Enum;",
            name = "ordinal",
        ),
        literal(5),
        literal(6),
    ),
)

/**
 * LicensingManager.initialize(...): único método que faz sput-boolean do flag isInitialized
 * e loga "initialize() done: state=".
 */
object LicensingManagerInitializeFingerprint : Fingerprint(
    definingClass = LICENSING_MANAGER,
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        string("initialize() done: state="),
        fieldAccess(
            opcode = Opcode.SPUT_BOOLEAN,
            definingClass = LICENSING_MANAGER,
            type = "Z",
        ),
    ),
)

/**
 * LicensingManager.<clinit>: o único static initializer da classe.
 * Sem filtro de campo de propósito: o tipo do StateFlow muda entre builds.
 */
object LicensingManagerClinitFingerprint : Fingerprint(
    definingClass = LICENSING_MANAGER,
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
)
