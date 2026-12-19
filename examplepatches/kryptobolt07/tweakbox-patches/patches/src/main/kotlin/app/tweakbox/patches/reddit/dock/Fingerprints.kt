package app.tweakbox.patches.reddit.dock

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall

/**
 * Builds the bottom bar's tab list: reads the session mode to pick You or Incognito, gathers the tab models with
 * `Arrays.asList` and copies the non-null ones into an `ArrayList`.
 */
internal object BottomTabListFingerprint : Fingerprint(
    parameters = listOf("Z"),
    filters = listOf(
        fieldAccess(type = "Lcom/reddit/session/mode/common/SessionMode;"),
        methodCall(definingClass = "Ljava/util/Arrays;", name = "asList"),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "add"),
    ),
)
