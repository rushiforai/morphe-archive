.class public final Le/e/a/MediaCardClose;
.super Landroid/content/BroadcastReceiver;

.method public constructor <init>()V
    .registers 1
    invoke-direct {p0}, Landroid/content/BroadcastReceiver;-><init>()V
    return-void
.end method

.method static pending(Le/e/a/MediaControls$State;I)Landroid/app/PendingIntent;
    .registers 6
    iget-boolean v0, p0, Le/e/a/MediaControls$State;->popup:Z
    if-eqz v0, :local
    const-string v0, "stop"
    invoke-static {p0, v0, p1}, Le/e/a/MediaControls;->action(Le/e/a/MediaControls$State;Ljava/lang/String;I)Landroid/app/PendingIntent;
    move-result-object v0
    return-object v0

    :local
    iget-object v0, p0, Le/e/a/MediaControls$State;->context:Landroid/content/Context;
    const-class v1, Le/e/a/MediaCardClose;
    new-instance v2, Landroid/content/Intent;
    invoke-direct {v2, v0, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V
    const-string v1, "app.nicoid.CLOSE_MEDIA_CARD"
    invoke-virtual {v2, v1}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;
    invoke-static {p0, v2}, Le/e/a/MediaAction240;->sign(Ljava/lang/Object;Landroid/content/Intent;)Landroid/content/Intent;
    const-string v1, "nicoid_media_nonce"
    invoke-virtual {v2, v1}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v1
    invoke-static {v1}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;
    move-result-object v1
    invoke-virtual {v2, v1}, Landroid/content/Intent;->setData(Landroid/net/Uri;)Landroid/content/Intent;
    const/high16 v1, 0x4000000
    invoke-static {v0, p1, v2, v1}, Landroid/app/PendingIntent;->getBroadcast(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;
    move-result-object v0
    return-object v0
.end method

.method public onReceive(Landroid/content/Context;Landroid/content/Intent;)V
    .registers 6
    const-string v0, "app.nicoid.CLOSE_MEDIA_CARD"
    invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;
    move-result-object v1
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :done

    invoke-static {}, Le/e/a/MediaControls;->access$100()Le/e/a/MediaControls$State;
    move-result-object v0
    if-eqz v0, :orphan
    invoke-static {v0, p2}, Le/e/a/MediaAction240;->valid(Ljava/lang/Object;Landroid/content/Intent;)Z
    move-result v1
    if-eqz v1, :done
    const-string v1, "stop"
    invoke-static {v0, v1}, Le/e/a/MediaControls;->command(Le/e/a/MediaControls$State;Ljava/lang/String;)V
    return-void

    :orphan
    const-string v0, "notification"
    invoke-virtual {p1, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Landroid/app/NotificationManager;
    const v1, 0xa067
    invoke-virtual {v0, v1}, Landroid/app/NotificationManager;->cancel(I)V

    :done
    return-void
.end method
