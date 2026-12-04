package app.template.patches.flashscore.spoiler

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

// The "new updater" gate (26.11.6: s7h.a(int sportId)Z): true sends a sport's match lists to the Compose
// screens, false to the legacy View lists (EventListActivity.onCreate and the other callers route on it).
// Stock = built-in sport AND NOT in the remote list NEW_UPDATER_DISABLED_SPORT_IDS. Found by shape, never by
// name: public final (I)Z that reads Boolean.FALSE and a kotlin Intrinsics check, then Boolean.TRUE, then
// two ArrayList.contains and a List.contains (the remote list), in that order.
internal object NewUpdaterGateFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("I"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        fieldAccess(definingClass = "Ljava/lang/Boolean;", name = "FALSE"),
        methodCall(definingClass = "Lkotlin/jvm/internal/Intrinsics;"),
        fieldAccess(definingClass = "Ljava/lang/Boolean;", name = "TRUE"),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "contains"),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "contains"),
        methodCall(definingClass = "Ljava/util/List;", name = "contains"),
    ),
)
