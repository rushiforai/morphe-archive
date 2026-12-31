package io.github.fitbit.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

/**
 * HomeTabScaffoldUiState controls whether the top-nav/four-tab home and its
 * Coach popup are built. The Coach popup requires isTopNavBarEnabled=true and
 * isCoachV2Enabled=false; force those two fields while preserving the rest of
 * the scaffold state.
 */
object HomeScaffoldStateFingerprint : Fingerprint(
    definingClass = "Lakot;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Ltkj;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/util/List;",
        "Lcbzv;",
        "Z",
        "Z",
        "Ljava/util/Set;",
        "Ljava/util/Map;",
    ),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IPUT_BOOLEAN,
            definingClass = "this",
            type = "Z",
        ),
        fieldAccess(
            opcode = Opcode.IPUT_BOOLEAN,
            definingClass = "this",
            type = "Z",
        ),
        opcode(Opcode.RETURN_VOID),
    ),
)
