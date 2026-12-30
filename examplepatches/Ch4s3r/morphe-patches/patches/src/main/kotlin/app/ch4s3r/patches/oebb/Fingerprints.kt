package app.ch4s3r.patches.oebb

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.AccessFlags

private const val CONNECTION_CLASS = "Lat/oebb/ts/data/models/hafas/Connection;"
private const val CONNECTION_VIEW_CLASS = "Lat/oebb/ts/views/custom/ConnectionView;"
private const val TICKET_INFO_CARD_ENTITY_CLASS = "Lat/oebb/ts/data/local/entities/TicketInfoCardEntity;"
private const val USER_TOKENS_CLASS = "Lat/oebb/ts/data/models/user/UserTokens;"

internal object BindConnectionViewFingerprint : Fingerprint(
    definingClass = CONNECTION_VIEW_CLASS,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf(
        CONNECTION_VIEW_CLASS,
        CONNECTION_CLASS,
        "Z",
        "Ljava/util/List;",
        "Ljava/time/LocalDateTime;",
        "Z",
        "I",
    ),
)

internal object TicketInfoCardConstructorFingerprint : Fingerprint(
    definingClass = TICKET_INFO_CARD_ENTITY_CLASS,
    name = "<init>",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.size > 10 },
)

internal object AccessTokenGetterFingerprint : Fingerprint(
    definingClass = USER_TOKENS_CLASS,
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(definingClass = USER_TOKENS_CLASS, name = "accessToken"),
    ),
)
