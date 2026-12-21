package app.southstar21.patches.instagram.misc.tabs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

internal const val USER_SESSION = "Lcom/instagram/common/session/UserSession;"

/**
 * Builds the list of IgTab enum constants for the bottom bar (and the pages it swipes
 * between) from the server's tab config: for each of the 5 slots it reads the slot's tab name,
 * maps it to an IgTab and adds it unless it's already there.
 */
internal object TabListFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    parameters = listOf(USER_SESSION, "Z"),
    filters = listOf(
        methodCall(parameters = listOf(USER_SESSION, "I"), returnType = "Ljava/lang/String;"),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("Ljava/lang/String;")),
        methodCall(name = "contains"),
        methodCall(name = "add"),
        literal(5),
    ),
)

/**
 * Picks the tab to open at launch, from the saved or server chosen one, out of the tab list.
 * Takes (UserSession, String, String, List); 457 added a Boolean after the session.
 */
internal object StartTabFingerprint : Fingerprint(
    classFingerprint = TabListFingerprint,
    returnType = "L",
    custom = { method, _ ->
        val types = method.parameterTypes.map { it.toString() }
        types.firstOrNull() == USER_SESSION &&
            types.lastOrNull() == "Ljava/util/List;" &&
            types.count { it == "Ljava/lang/String;" } == 2 &&
            types.size <= 5
    },
)
