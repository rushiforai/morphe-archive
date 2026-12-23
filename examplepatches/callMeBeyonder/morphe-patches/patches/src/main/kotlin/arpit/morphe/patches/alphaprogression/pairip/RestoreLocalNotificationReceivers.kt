package arpit.morphe.patches.alphaprogression.pairip

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val TIMED_PUBLISHER =
    "Lcom/capacitorjs/plugins/localnotifications/TimedNotificationPublisher;"
private const val DISMISS_RECEIVER =
    "Lcom/capacitorjs/plugins/localnotifications/NotificationDismissReceiver;"
private const val RESTORE_RECEIVER =
    "Lcom/capacitorjs/plugins/localnotifications/LocalNotificationRestoreReceiver;"

private const val ON_RECEIVE_PARAMS =
    "Landroid/content/Context;Landroid/content/Intent;"

/**
 * Restores the three local-notification receivers whose `onReceive` bodies PairIP
 * virtualized into its VM payload.
 *
 * `PairIpBypassPatch` step 6 replaces every `VMRunner.invoke` call site with a default
 * return, which turns these receivers into no-ops. Their real bodies were inlined against
 * the app's obfuscated helpers (`a4/l` NotificationStorage, `a4/c` LocalNotification,
 * `a4/f` LocalNotificationSchedule, `a4/b` DateMatch, `a4/e` LocalNotificationManager,
 * `a4/i` LocalNotificationsPlugin, `f7/f` Capacitor Logger), so the upstream
 * `@capacitor/local-notifications` 8.3.1 Kotlin sources are reconstructed in smali and
 * injected as private static helpers. The original `onReceive` stubs call the helper and
 * return; the unreachable VM code is left in place, matching `devirtualizePairIpMethods`.
 */
internal fun BytecodePatchContext.restoreLocalNotificationReceivers() {
    val timedPublisher = mutableClassDefBy(TIMED_PUBLISHER)
    addHelper(
        timedPublisher,
        "morpheOnReceive",
        listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
        "V",
        registers = 16,
        body = TIMED_PUBLISHER_ON_RECEIVE,
    )
    addHelper(
        timedPublisher,
        "morpheFromMatchString",
        listOf("Ljava/lang/String;"),
        "La4/b;",
        registers = 12,
        body = DATE_MATCH_FROM_MATCH_STRING,
    )
    redirectOnReceive(timedPublisher, TIMED_PUBLISHER)

    val dismissReceiver = mutableClassDefBy(DISMISS_RECEIVER)
    addHelper(
        dismissReceiver,
        "morpheOnReceive",
        listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
        "V",
        registers = 12,
        body = DISMISS_RECEIVER_ON_RECEIVE,
    )
    redirectOnReceive(dismissReceiver, DISMISS_RECEIVER)

    val restoreReceiver = mutableClassDefBy(RESTORE_RECEIVER)
    addHelper(
        restoreReceiver,
        "morpheOnReceive",
        listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
        "V",
        registers = 16,
        body = RESTORE_RECEIVER_ON_RECEIVE,
    )
    redirectOnReceive(restoreReceiver, RESTORE_RECEIVER)
}

private fun BytecodePatchContext.addHelper(
    holder: MutableClass,
    name: String,
    params: List<String>,
    returnType: String,
    registers: Int,
    body: String,
) {
    check(holder.methods.none { it.name == name }) {
        "${holder.type} already has a $name method."
    }
    val helper = ImmutableMethod(
        holder.type,
        name,
        params.map { ImmutableMethodParameter(it, null, null) },
        returnType,
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
        null,
        null,
        ImmutableMethodImplementation(registers, emptyList(), null, null),
    ).toMutable()
    holder.methods.add(helper)
    helper.addInstructions(0, body)
}

private fun redirectOnReceive(holder: MutableClass, type: String) {
    val onReceive = holder.methods.firstOrNull {
        it.name == "onReceive" && it.parameterTypes.joinToString("") == ON_RECEIVE_PARAMS
    } ?: error("Missing $type->onReceive")
    onReceive.addInstructions(
        0,
        """
            invoke-static {p1, p2}, $type->morpheOnReceive($ON_RECEIVE_PARAMS)V
            return-void
        """.trimIndent(),
    )
}

/**
 * `TimedNotificationPublisher.onReceive`, plus `rescheduleNotificationIfNeeded` inlined
 * (the receiver does not call it through a separate method in the app's R8 output).
 *
 * Registers (16): p0=context, p1=intent; v0=notificationManager, v1=notification,
 * v2=id, v3=storage, v4=idString, v5..v13 scratch (v8/v9 = trigger long).
 */
private val TIMED_PUBLISHER_ON_RECEIVE = """
    const-string v0, "notification"
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Landroid/app/NotificationManager;

    sget v5, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
    const/16 v6, 0x21
    if-lt v5, v6, :tnp_legacy
    const-string v5, "NotificationPublisher.notification"
    const-class v6, Landroid/app/Notification;
    invoke-virtual {p1, v5, v6}, Landroid/content/Intent;->getParcelableExtra(Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;
    move-result-object v5
    goto :tnp_got_notification
    :tnp_legacy
    const-string v5, "NotificationPublisher.notification"
    invoke-virtual {p1, v5}, Landroid/content/Intent;->getParcelableExtra(Ljava/lang/String;)Landroid/os/Parcelable;
    move-result-object v5
    :tnp_got_notification
    move-object v1, v5
    check-cast v1, Landroid/app/Notification;
    if-eqz v1, :tnp_return

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J
    move-result-wide v6
    iput-wide v6, v1, Landroid/app/Notification;->when:J

    const/high16 v5, -0x80000000
    const-string v6, "LocalNotificationId"
    invoke-virtual {p1, v6, v5}, Landroid/content/Intent;->getIntExtra(Ljava/lang/String;I)I
    move-result v2

    if-ne v2, v5, :tnp_id_valid
    const-string v5, "LN"
    filled-new-array {v5}, [Ljava/lang/String;
    move-result-object v5
    invoke-static {v5}, Lf7/f;->n([Ljava/lang/String;)Ljava/lang/String;
    move-result-object v5
    const-string v6, "No valid id supplied"
    const/4 v7, 0x0
    invoke-static {v5, v6, v7}, Lf7/f;->k(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V
    :tnp_id_valid

    new-instance v3, La4/l;
    invoke-direct {v3, p0}, La4/l;-><init>(Landroid/content/Context;)V
    invoke-static {v2}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;
    move-result-object v4

    invoke-virtual {v3, v4}, La4/l;->c(Ljava/lang/String;)La4/c;
    move-result-object v11
    const/4 v10, 0x0
    if-eqz v11, :tnp_fire
    iget-object v5, v11, La4/c;->q:Ljava/lang/String;
    if-eqz v5, :tnp_fire
    new-instance v10, Lcom/getcapacitor/y;
    invoke-direct {v10, v5}, Lorg/json/JSONObject;-><init>(Ljava/lang/String;)V
    :tnp_fire
    invoke-static {v10}, La4/i;->a(Lcom/getcapacitor/y;)V

    invoke-virtual {v0, v2, v1}, Landroid/app/NotificationManager;->notify(ILandroid/app/Notification;)V

    const-string v5, "NotificationPublisher.cron"
    invoke-virtual {p1, v5}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v5
    if-eqz v5, :tnp_return
    invoke-static {v5}, Lcom/capacitorjs/plugins/localnotifications/TimedNotificationPublisher;->morpheFromMatchString(Ljava/lang/String;)La4/b;
    move-result-object v6

    const-string v5, "alarm"
    invoke-virtual {p0, v5}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
    move-result-object v7
    check-cast v7, Landroid/app/AlarmManager;

    new-instance v5, Ljava/util/Date;
    invoke-direct {v5}, Ljava/util/Date;-><init>()V
    invoke-virtual {v6, v5}, La4/b;->a(Ljava/util/Date;)J
    move-result-wide v8

    invoke-virtual {p1}, Landroid/content/Intent;->clone()Ljava/lang/Object;
    move-result-object v5
    check-cast v5, Landroid/content/Intent;

    const v10, 0x10000000
    sget v11, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
    const/16 v12, 0x1f
    if-lt v11, v12, :tnp_flags_ready
    const v12, 0x02000000
    or-int/2addr v10, v12
    :tnp_flags_ready
    invoke-static {p0, v2, v5, v10}, Landroid/app/PendingIntent;->getBroadcast(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;
    move-result-object v10

    invoke-virtual {v3, v4}, La4/l;->c(Ljava/lang/String;)La4/c;
    move-result-object v11
    const/4 v5, 0x1
    if-eqz v11, :tnp_wants_exact_ready
    iget-boolean v5, v11, La4/c;->t:Z
    :tnp_wants_exact_ready

    sget v12, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
    const/16 v13, 0x1f
    if-lt v12, v13, :tnp_can_exact_true
    invoke-virtual {v7}, Landroid/app/AlarmManager;->canScheduleExactAlarms()Z
    move-result v12
    goto :tnp_exact_decide
    :tnp_can_exact_true
    const/4 v12, 0x1
    :tnp_exact_decide

    if-eqz v5, :tnp_non_exact
    if-eqz v12, :tnp_warn_exact
    const/4 v5, 0x1
    invoke-virtual {v7, v5, v8, v9, v10}, Landroid/app/AlarmManager;->setExact(IJLandroid/app/PendingIntent;)V
    goto :tnp_after_schedule
    :tnp_warn_exact
    const-string v5, "Capacitor/LocalNotification"
    const-string v12, "Exact alarms not allowed in user settings.  Notification scheduled with non-exact alarm."
    invoke-static {v5, v12}, Lf7/f;->p(Ljava/lang/String;Ljava/lang/String;)V
    :tnp_non_exact
    const/4 v5, 0x1
    invoke-virtual {v7, v5, v8, v9, v10}, Landroid/app/AlarmManager;->set(IJLandroid/app/PendingIntent;)V
    :tnp_after_schedule

    new-instance v5, Ljava/text/SimpleDateFormat;
    const-string v11, "yyyy/MM/dd HH:mm:ss"
    invoke-direct {v5, v11}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;)V
    new-instance v11, Ljava/lang/StringBuilder;
    invoke-direct {v11}, Ljava/lang/StringBuilder;-><init>()V
    const-string v12, "notification "
    invoke-virtual {v11, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    invoke-virtual {v11, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;
    const-string v12, " will next fire at "
    invoke-virtual {v11, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    new-instance v12, Ljava/util/Date;
    invoke-direct {v12, v8, v9}, Ljava/util/Date;-><init>(J)V
    invoke-virtual {v5, v12}, Ljava/text/DateFormat;->format(Ljava/util/Date;)Ljava/lang/String;
    move-result-object v12
    invoke-virtual {v11, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v11
    const-string v5, "LN"
    filled-new-array {v5}, [Ljava/lang/String;
    move-result-object v5
    invoke-static {v5}, Lf7/f;->n([Ljava/lang/String;)Ljava/lang/String;
    move-result-object v5
    invoke-static {v5, v11}, Lf7/f;->f(Ljava/lang/String;Ljava/lang/String;)V
    :tnp_return
    return-void
""".trimIndent()

/**
 * `DateMatch.fromMatchString`, which R8 inlined into the virtualized `onReceive`.
 *
 * Registers (12): p0=matchString; v0=DateMatch, v1=split list, v2=index/size,
 * v3=token, v4=Integer result, v5=separator.
 */
private val DATE_MATCH_FROM_MATCH_STRING = """
    new-instance v0, La4/b;
    invoke-direct {v0}, La4/b;-><init>()V
    const-string v5, " "
    invoke-static {p0, v5}, Lpd/g;->D1(Ljava/lang/CharSequence;Ljava/lang/String;)Ljava/util/List;
    move-result-object v1
    invoke-interface {v1}, Ljava/util/List;->size()I
    move-result v2
    const/4 v3, 0x7
    if-ne v2, v3, :dm_check_eight

    const/4 v2, 0x0
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Ljava/lang/String;
    invoke-static {v3}, La4/m;->j(Ljava/lang/String;)Ljava/lang/Integer;
    move-result-object v4
    iput-object v4, v0, La4/b;->a:Ljava/lang/Integer;
    const/4 v2, 0x1
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Ljava/lang/String;
    invoke-static {v3}, La4/m;->j(Ljava/lang/String;)Ljava/lang/Integer;
    move-result-object v4
    iput-object v4, v0, La4/b;->b:Ljava/lang/Integer;
    const/4 v2, 0x2
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Ljava/lang/String;
    invoke-static {v3}, La4/m;->j(Ljava/lang/String;)Ljava/lang/Integer;
    move-result-object v4
    iput-object v4, v0, La4/b;->c:Ljava/lang/Integer;
    const/4 v2, 0x3
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Ljava/lang/String;
    invoke-static {v3}, La4/m;->j(Ljava/lang/String;)Ljava/lang/Integer;
    move-result-object v4
    iput-object v4, v0, La4/b;->d:Ljava/lang/Integer;
    const/4 v2, 0x4
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Ljava/lang/String;
    invoke-static {v3}, La4/m;->j(Ljava/lang/String;)Ljava/lang/Integer;
    move-result-object v4
    iput-object v4, v0, La4/b;->e:Ljava/lang/Integer;
    const/4 v2, 0x5
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Ljava/lang/String;
    invoke-static {v3}, La4/m;->j(Ljava/lang/String;)Ljava/lang/Integer;
    move-result-object v4
    iput-object v4, v0, La4/b;->f:Ljava/lang/Integer;
    const/4 v2, 0x6
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Ljava/lang/String;
    invoke-static {v3}, La4/m;->j(Ljava/lang/String;)Ljava/lang/Integer;
    move-result-object v4
    if-eqz v4, :dm_done
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I
    move-result v2
    iput v2, v0, La4/b;->h:I
    return-object v0

    :dm_check_eight
    const/16 v3, 0x8
    if-ne v2, v3, :dm_done

    const/4 v2, 0x0
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Ljava/lang/String;
    invoke-static {v3}, La4/m;->j(Ljava/lang/String;)Ljava/lang/Integer;
    move-result-object v4
    iput-object v4, v0, La4/b;->a:Ljava/lang/Integer;
    const/4 v2, 0x1
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Ljava/lang/String;
    invoke-static {v3}, La4/m;->j(Ljava/lang/String;)Ljava/lang/Integer;
    move-result-object v4
    iput-object v4, v0, La4/b;->b:Ljava/lang/Integer;
    const/4 v2, 0x2
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Ljava/lang/String;
    invoke-static {v3}, La4/m;->j(Ljava/lang/String;)Ljava/lang/Integer;
    move-result-object v4
    iput-object v4, v0, La4/b;->c:Ljava/lang/Integer;
    const/4 v2, 0x3
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Ljava/lang/String;
    invoke-static {v3}, La4/m;->j(Ljava/lang/String;)Ljava/lang/Integer;
    move-result-object v4
    iput-object v4, v0, La4/b;->d:Ljava/lang/Integer;
    const/4 v2, 0x4
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Ljava/lang/String;
    invoke-static {v3}, La4/m;->j(Ljava/lang/String;)Ljava/lang/Integer;
    move-result-object v4
    iput-object v4, v0, La4/b;->e:Ljava/lang/Integer;
    const/4 v2, 0x5
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Ljava/lang/String;
    invoke-static {v3}, La4/m;->j(Ljava/lang/String;)Ljava/lang/Integer;
    move-result-object v4
    iput-object v4, v0, La4/b;->f:Ljava/lang/Integer;
    const/4 v2, 0x6
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Ljava/lang/String;
    invoke-static {v3}, La4/m;->j(Ljava/lang/String;)Ljava/lang/Integer;
    move-result-object v4
    iput-object v4, v0, La4/b;->g:Ljava/lang/Integer;
    const/4 v2, 0x7
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Ljava/lang/String;
    invoke-static {v3}, La4/m;->j(Ljava/lang/String;)Ljava/lang/Integer;
    move-result-object v4
    if-eqz v4, :dm_done
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I
    move-result v2
    iput v2, v0, La4/b;->h:I
    :dm_done
    return-object v0
""".trimIndent()

/**
 * `NotificationDismissReceiver.onReceive`.
 *
 * Registers (12): p0=context, p1=intent; v0..v9 scratch.
 */
private val DISMISS_RECEIVER_ON_RECEIVE = """
    const/high16 v0, -0x80000000
    const-string v1, "LocalNotificationId"
    invoke-virtual {p1, v1, v0}, Landroid/content/Intent;->getIntExtra(Ljava/lang/String;I)I
    move-result v2
    if-ne v2, v0, :dismiss_valid

    const-string v0, "LN"
    filled-new-array {v0}, [Ljava/lang/String;
    move-result-object v0
    invoke-static {v0}, Lf7/f;->n([Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
    const-string v1, "Invalid notification dismiss operation"
    const/4 v3, 0x0
    invoke-static {v0, v1, v3}, Lf7/f;->k(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V
    return-void

    :dismiss_valid
    new-instance v3, La4/l;
    invoke-direct {v3, p0}, La4/l;-><init>(Landroid/content/Context;)V
    invoke-static {v2}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;
    move-result-object v4
    invoke-virtual {v3, v4}, La4/l;->c(Ljava/lang/String;)La4/c;
    move-result-object v5

    const/4 v6, 0x1
    if-eqz v5, :dismiss_safe_ready
    iget-object v7, v5, La4/c;->o:La4/f;
    if-eqz v7, :dismiss_not_perpetual
    invoke-virtual {v7}, La4/f;->a()Z
    move-result v7
    if-eqz v7, :dismiss_not_perpetual
    iget-boolean v6, v5, La4/c;->v:Z
    goto :dismiss_safe_ready
    :dismiss_not_perpetual
    invoke-virtual {v5}, La4/c;->a()Z
    move-result v6
    :dismiss_safe_ready
    if-eqz v6, :dismiss_done
    invoke-virtual {v3, v4}, La4/l;->b(Ljava/lang/String;)V
    :dismiss_done
    return-void
""".trimIndent()

/**
 * `LocalNotificationRestoreReceiver.onReceive`.
 *
 * Registers (16): p0=context, p1=intent; v0=storage, v1=ids, v2=notifications,
 * v3=updated, v4=loop index, v5=id, v6=notification, v7=schedule, v8..v13 scratch.
 */
private val RESTORE_RECEIVER_ON_RECEIVE = """
    const-class v0, Landroid/os/UserManager;
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;
    move-result-object v0
    if-eqz v0, :restore_return
    check-cast v0, Landroid/os/UserManager;
    invoke-virtual {v0}, Landroid/os/UserManager;->isUserUnlocked()Z
    move-result v0
    if-eqz v0, :restore_return

    new-instance v0, La4/l;
    invoke-direct {v0, p0}, La4/l;-><init>(Landroid/content/Context;)V
    invoke-virtual {v0}, La4/l;->d()Ljava/util/ArrayList;
    move-result-object v1

    new-instance v2, Ljava/util/ArrayList;
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I
    move-result v3
    invoke-direct {v2, v3}, Ljava/util/ArrayList;-><init>(I)V

    new-instance v3, Ljava/util/ArrayList;
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    const/4 v4, 0x0
    :restore_loop
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I
    move-result v8
    if-ge v4, v8, :restore_loop_end

    invoke-virtual {v1, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;
    move-result-object v5
    check-cast v5, Ljava/lang/String;

    invoke-virtual {v0, v5}, La4/l;->c(Ljava/lang/String;)La4/c;
    move-result-object v6
    if-eqz v6, :restore_next

    iget-object v7, v6, La4/c;->o:La4/f;
    if-eqz v7, :restore_add

    invoke-virtual {v7}, La4/f;->a()Z
    move-result v8
    if-eqz v8, :restore_not_perpetual

    iget-boolean v8, v6, La4/c;->v:Z
    if-eqz v8, :restore_check_at
    goto :restore_delete_continue

    :restore_not_perpetual
    invoke-virtual {v6}, La4/c;->a()Z
    move-result v8
    if-nez v8, :restore_triggered

    :restore_check_at
    iget-object v8, v7, La4/f;->a:Ljava/util/Date;
    if-eqz v8, :restore_add
    new-instance v9, Ljava/util/Date;
    invoke-direct {v9}, Ljava/util/Date;-><init>()V
    invoke-virtual {v8, v9}, Ljava/util/Date;->before(Ljava/util/Date;)Z
    move-result v8
    if-eqz v8, :restore_add

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J
    move-result-wide v10
    const-wide/16 v12, 0x3a98
    add-long/2addr v10, v12
    new-instance v8, Ljava/util/Date;
    invoke-direct {v8, v10, v11}, Ljava/util/Date;-><init>(J)V
    iput-object v8, v7, La4/f;->a:Ljava/util/Date;
    iput-object v7, v6, La4/c;->o:La4/f;
    invoke-virtual {v3, v6}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    goto :restore_add

    :restore_triggered
    iget-boolean v8, v6, La4/c;->v:Z
    if-eqz v8, :restore_next
    :restore_delete_continue
    invoke-virtual {v0, v5}, La4/l;->b(Ljava/lang/String;)V
    goto :restore_next

    :restore_add
    invoke-virtual {v2, v6}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    :restore_next
    add-int/lit8 v4, v4, 0x1
    goto :restore_loop

    :restore_loop_end
    invoke-virtual {v3}, Ljava/util/ArrayList;->isEmpty()Z
    move-result v8
    if-eqz v8, :restore_skip_append
    invoke-virtual {v0, v3}, La4/l;->a(Ljava/util/List;)V
    :restore_skip_append

    invoke-static {p0}, Lcom/getcapacitor/t;->b(Landroid/content/Context;)Lcom/getcapacitor/t;
    move-result-object v8
    new-instance v9, La4/e;
    const/4 v10, 0x0
    invoke-direct {v9, v0, v10, p0, v8}, La4/e;-><init>(La4/l;Lg/i;Landroid/content/Context;Lcom/getcapacitor/t;)V
    const/4 v10, 0x0
    invoke-virtual {v9, v10, v2}, La4/e;->f(Lcom/getcapacitor/g0;Ljava/util/List;)Lorg/json/JSONArray;
    :restore_return
    return-void
""".trimIndent()
