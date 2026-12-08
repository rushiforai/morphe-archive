package app.zaxor.patches.maps.location

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

/** 26.44 keeps the same manager/listener split with new names: ajjm/ajjl. */
internal object GpsOnlyModeFingerprint2644 : Fingerprint(
    name = "c",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", name = "l"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", name = "z", location = MatchAfterImmediately()),
        methodCall(definingClass = "Lajjl;", name = "b", opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", name = "m", location = MatchAfterImmediately()),
        methodCall(definingClass = "Lajjl;", name = "a", opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately()),
    ),
)

/** 26.49+ version-agnostic structural platform-provider GPS-only branch (matches Lajzj;->c on 26.49 and future builds). */
internal object GpsOnlyModeFingerprintStructural : Fingerprint(
    name = "c",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", name = "l"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", name = "z", type = "Landroid/os/Looper;", location = MatchAfterImmediately()),
        methodCall(name = "b", parameters = listOf("Landroid/os/Looper;"), returnType = "V", opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", name = "m", location = MatchAfterImmediately()),
        methodCall(name = "a", parameters = emptyList(), returnType = "V", opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately()),
    ),
)

/** 26.47 keeps the manager/listener split as ajvh/ajvg. */
internal object GpsOnlyModeFingerprint2647 : Fingerprint(
    name = "c",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", name = "l"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", name = "z", location = MatchAfterImmediately()),
        methodCall(definingClass = "Lajvg;", name = "b", opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", name = "m", location = MatchAfterImmediately()),
        methodCall(definingClass = "Lajvg;", name = "a", opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately()),
    ),
    custom = { _, classDef -> classDef.type == "Lajvh;" },
)

/**
 * The platform-provider mode dispatcher's GPS-only branch: start the GPS
 * listener, then stop the network one. This exact five-step sequence (l
 * field, z field, the START call on l, m field, the STOP call on m) is what
 * distinguishes this branch from the GPS+network branch, which restarts BOTH
 * l and m, and from the passive-only branch, which starts from n rather than
 * l. Verified unique across all ten dex files.
 */
internal object GpsOnlyModeFingerprint : Fingerprint(
    name = "c",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", name = "l"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", name = "z", location = MatchAfterImmediately()),
        methodCall(definingClass = "Lajea;", name = "b", opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", name = "m", location = MatchAfterImmediately()),
        methodCall(definingClass = "Lajea;", name = "a", opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately()),
    ),
)
