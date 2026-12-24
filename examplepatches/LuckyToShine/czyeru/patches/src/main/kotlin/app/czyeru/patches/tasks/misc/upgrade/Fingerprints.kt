package app.czyeru.patches.tasks.misc.upgrade

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val BANNER_BEG_FOR_MONEY = "Lorg/tasks/ui/Banner\$BegForMoney;"
internal const val PRO_CARD_STATE_UPGRADE = "Lorg/tasks/compose/settings/ProCardState\$Upgrade;"

/**
 * The Settings screen composable. R8 merged it into `ColorPickerKt`, so it is matched by its name, its
 * parameters and the call that draws the Upgrade / account card.
 */
internal object MainSettingsScreenFingerprint : Fingerprint(
    name = "MainSettingsScreen",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Ljava/util/List;",
        "Lorg/tasks/compose/settings/ProCardState;",
        "Ljava/lang/String;",
        "Z",
        "Z",
        "Z",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function2;",
        "Landroidx/compose/runtime/Composer;",
        "I",
        "I"
    ),
    filters = listOf(
        methodCall(definingClass = "Lorg/tasks/compose/settings/AccountSettingsCardKt;", name = "AccountSettingsCard")
    )
)

/**
 * The task list's banner choice (`TaskListViewModel`'s `when`). R8 merged that coroutine into
 * `androidx.datastore.core.SimpleActor$offer$2`, so it is matched by the inlined `inventory.begForMoney` check
 * that picks `Banner.BegForMoney`.
 */
internal object BegForMoneyBannerFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        fieldAccess(definingClass = "Lorg/tasks/ui/TaskListViewModel;", name = "inventory"),
        methodCall(definingClass = "Lorg/tasks/billing/Inventory;", name = "getHasTasksAccount"),
        fieldAccess(definingClass = BANNER_BEG_FOR_MONEY, name = "INSTANCE", opcode = Opcode.SGET_OBJECT)
    )
)
