.class public final Le/e/a/CastPlaybackStart244;
.super Ljava/lang/Object;
.implements Ljava/lang/Runnable;

.field private final server:Le/e/a/o2;
.field private final sender:Lcom/sauzask/nicoid/NicoidChormecastSenderService;

.method private constructor <init>(Le/e/a/o2;Lcom/sauzask/nicoid/NicoidChormecastSenderService;)V
    .registers 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    iput-object p1, p0, Le/e/a/CastPlaybackStart244;->server:Le/e/a/o2;
    iput-object p2, p0, Le/e/a/CastPlaybackStart244;->sender:Lcom/sauzask/nicoid/NicoidChormecastSenderService;
    return-void
.end method

# Called from the server thread. Only Cast callbacks have a main-thread requirement.
.method public static post(Le/e/a/o2;)Z
    .registers 5
    iget-object v0, p0, Le/e/a/o2;->n:Le/e/a/l3/m;
    instance-of v1, v0, Lcom/sauzask/nicoid/NicoidChormecastSenderService;
    if-eqz v1, :other_callback

    check-cast v0, Lcom/sauzask/nicoid/NicoidChormecastSenderService;
    new-instance v1, Le/e/a/CastPlaybackStart244;
    invoke-direct {v1, p0, v0}, Le/e/a/CastPlaybackStart244;-><init>(Le/e/a/o2;Lcom/sauzask/nicoid/NicoidChormecastSenderService;)V

    new-instance v2, Landroid/os/Handler;
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;
    move-result-object v3
    invoke-direct {v2, v3}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V
    invoke-virtual {v2, v1}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z
    move-result v0
    if-nez v0, :handled

    const-string v0, "NicoidCast"
    const-string v1, "Playback dispatch rejected"
    invoke-static {v0, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    :handled
    const/4 v0, 0x1
    return v0

    :other_callback
    const/4 v0, 0x0
    return v0
.end method

.method public run()V
    .registers 5
    iget-object v0, p0, Le/e/a/CastPlaybackStart244;->sender:Lcom/sauzask/nicoid/NicoidChormecastSenderService;
    iget-object v1, p0, Le/e/a/CastPlaybackStart244;->server:Le/e/a/o2;
    iget-object v2, v0, Lcom/sauzask/nicoid/NicoidChormecastSenderService;->n:Le/e/a/o2;
    if-ne v1, v2, :discard

    iget-object v2, v1, Le/e/a/o2;->b:Ljava/lang/String;
    if-eqz v2, :discard
    iget-object v3, v0, Lcom/sauzask/nicoid/NicoidChormecastSenderService;->t:Ljava/lang/String;
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v2
    if-eqz v2, :discard

    iget-object v1, v0, Lcom/sauzask/nicoid/NicoidChormecastSenderService;->c:Lapp/nicoid/castmigration/NicoidCastServiceConnection;
    if-eqz v1, :discard
    iget-object v1, v0, Lcom/sauzask/nicoid/NicoidChormecastSenderService;->d:Lcom/google/android/gms/cast/CastDevice;
    if-eqz v1, :discard

    invoke-virtual {v0}, Lcom/sauzask/nicoid/NicoidChormecastSenderService;->e()V
    return-void

    :discard
    const-string v0, "NicoidCast"
    const-string v1, "Discarded playback for an inactive stream or connection"
    invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    return-void
.end method
