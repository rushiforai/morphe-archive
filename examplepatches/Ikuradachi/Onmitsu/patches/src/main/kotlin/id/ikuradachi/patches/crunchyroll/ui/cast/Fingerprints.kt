package id.ikuradachi.patches.crunchyroll.ui.cast

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

object CastDependenciesCtorGateFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    custom = { _, classDef ->
        "Lcom/ellation/crunchyroll/cast/dependencies/CastDependencies;" in classDef.interfaces
    },
    filters = listOf(
        opcode(Opcode.SGET_OBJECT),
        methodCall(
            returnType = "Z",
            parameters = listOf("L"),
            location = InstructionLocation.MatchAfterImmediately(),
        ),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
        opcode(Opcode.IPUT_BOOLEAN, InstructionLocation.MatchAfterImmediately()),
        string("getLocale()Ljava/util/Locale;"),
    ),
)

object PlayServicesStatusCheckerIsCastApiAvailableFingerprint : Fingerprint(
    definingClass = "Lcom/ellation/crunchyroll/cast/PlayServicesStatusCheckerImpl;",
    name = "isCastApiAvailable",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = emptyList(),
    returnType = "Z",
    filters = listOf(
        methodCall(
            definingClass = "Lcom/ellation/crunchyroll/cast/dependencies/CastDependencies;",
            name = "isCastSupported",
            returnType = "Z",
        ),
        methodCall(
            definingClass = "Lcom/google/android/gms/cast/framework/CastContext;",
            name = "getSharedInstance",
        ),
    ),
)
