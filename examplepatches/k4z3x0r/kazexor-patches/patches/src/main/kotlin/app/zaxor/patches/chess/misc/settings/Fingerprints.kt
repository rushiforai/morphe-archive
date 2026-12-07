/*
 * Derived from hyzor/hyzor-morphe-patches & ImNoammm/Noams-Morphe-Patches (GPL-3.0) and adapted for KazeXor Chess X0R.
 */
package app.zaxor.patches.chess.misc.settings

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
    returnType = "V",
    parameters = listOf("Lcom/chess/home/more/MoreMenuItemKey;"),
    custom = { _, classDef ->
        classDef.superclass == "Lkotlin/jvm/internal/FunctionReferenceImpl;" &&
            classDef.type.startsWith("Lcom/chess/home/more/HomeMoreScreen")
    },
)
