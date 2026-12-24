/*
 * Original work Copyright © 2026 hxreborn (GPL-3.0-only)
 * https://github.com/hxreborn/morphe-patches
 * Modified for DarkBytePatches structure.
 */
package app.darkbyte.patches.hinducalendar

import app.darkbyte.patches.shared.Constants.HINDUCALENDAR_COMPATIBILITY
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.darkbyte.patches.shared.misc.pairip.removePairipVirtualizationPatch
import app.darkbyte.patches.shared.misc.pairip.replaceVirtualizedMethod

private const val RECEIVER_BASE = "Lcom/alokm/hinducalendar"
private const val EVENT_ACTION = "com.alokm.hinducalendar.EVENT_NOTIFY_TICK"
private const val BOOT_ACTION = "android.intent.action.BOOT_COMPLETED"

private fun patchEventReceiver() {
    mutableClassDefBy("$RECEIVER_BASE/EventNotifReceiver;").replaceVirtualizedMethod(
        "onReceive",
        7,
        """
            invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;
            move-result-object v0
            const-string v1, "$EVENT_ACTION"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :done
            invoke-virtual {p0}, Landroid/content/BroadcastReceiver;->goAsync()Landroid/content/BroadcastReceiver${'$'}PendingResult;
            move-result-object v0
            invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;
            move-result-object v1
            new-instance v2, Lgb;
            const/4 v3, 0x7
            invoke-direct {v2, v1, v0, v3}, Lgb;-><init>(Ljava/lang/Object;Ljava/lang/Object;B)V
            new-instance v0, Ljava/lang/Thread;
            invoke-direct {v0, v2}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;)V
            invoke-virtual {v0}, Ljava/lang/Thread;->start()V
            :done
            return-void
        """,
    )
}

private fun patchBootReceiver() {
    mutableClassDefBy("$RECEIVER_BASE/BootReceiver;").replaceVirtualizedMethod(
        "onReceive",
        5,
        """
            invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;
            move-result-object v0
            const-string v1, "$BOOT_ACTION"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :done
            invoke-static {p1}, Law0;->K(Landroid/content/Context;)V
            :done
            return-void
        """,
    )
}

internal val restoreReminderReceiversPatch = patch {
    compatibleWith(HINDUCALENDAR_COMPATIBILITY)
    dependsOn(removePairipVirtualizationPatch)

    execute {
        patchEventReceiver()
        patchBootReceiver()
    }
}