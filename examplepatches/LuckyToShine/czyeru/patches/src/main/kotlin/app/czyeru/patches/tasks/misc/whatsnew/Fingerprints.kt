package app.czyeru.patches.tasks.misc.whatsnew

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val BANNER_APP_UPDATED = "Lorg/tasks/ui/Banner\$AppUpdated;"
internal const val PREFERENCES = "Lorg/tasks/preferences/Preferences;"

// R.string.p_just_updated in 15.14.1.
internal const val P_JUST_UPDATED = 0x7f1202cc

/** `Upgrader.upgrade(int)`, which sets p_just_updated after a major or minor version change. */
internal object UpgraderFingerprint : Fingerprint(
    definingClass = "Lcom/todoroo/astrid/service/Upgrader;",
    name = "upgrade",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        literal(P_JUST_UPDATED),
        methodCall(definingClass = PREFERENCES, name = "setBoolean")
    )
)

/**
 * The task list's banner choice (`TaskListViewModel`'s `when`). R8 merged that coroutine into
 * `androidx.datastore.core.SimpleActor$offer$2`, so it is matched by the p_just_updated read that picks
 * `Banner.AppUpdated`.
 */
internal object AppUpdatedBannerFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        fieldAccess(definingClass = "Lorg/tasks/ui/TaskListViewModel;", name = "inventory"),
        literal(P_JUST_UPDATED),
        methodCall(definingClass = PREFERENCES, name = "getBoolean"),
        fieldAccess(definingClass = BANNER_APP_UPDATED, name = "INSTANCE", opcode = Opcode.SGET_OBJECT)
    )
)
