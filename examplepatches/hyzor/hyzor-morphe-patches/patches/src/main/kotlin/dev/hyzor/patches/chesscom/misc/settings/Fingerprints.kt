package dev.hyzor.patches.chesscom.misc.settings

import app.morphe.patcher.Fingerprint

/** toString() of the More tab's state (its list of headers and rows). */
internal object MoreMenuStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("MoreMenuUiState(items="),
)

/** The More screen's tap handler: a Compose function reference. */
internal object HomeMoreMenuClickFingerprint : Fingerprint(
    definingClass = "Lcom/chess/home/more/HomeMoreScreen",
    superclass = "Lkotlin/jvm/internal/FunctionReferenceImpl;",
    returnType = "V",
    parameters = listOf("Lcom/chess/home/more/MoreMenuItemKey;"),
)
