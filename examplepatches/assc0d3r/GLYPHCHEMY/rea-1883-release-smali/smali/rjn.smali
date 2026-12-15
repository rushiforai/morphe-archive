.class public Lrjn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqpl;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public c()V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public d()V
    .locals 0

    .line 1
    return-void
.end method

.method public final e(Ljava/util/concurrent/Executor;)V
    .locals 2

    .line 1
    const-class v0, Lrjo;

    .line 2
    .line 3
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v1, p0, v0, p1}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final synthetic ei(Ljava/lang/Class;)V
    .locals 0

    .line 1
    const-string p0, "ScreenStatusNotification$Listener.onClear"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final bridge synthetic ej(Lqph;)V
    .locals 1

    .line 1
    const-string v0, "ScreenStatusNotification$Listener.onReceive"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    check-cast p1, Lrjo;

    .line 7
    .line 8
    iget-boolean p1, p1, Lrjo;->a:Z

    .line 9
    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0}, Lrjn;->d()V

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-virtual {p0}, Lrjn;->c()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 17
    .line 18
    .line 19
    :goto_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 20
    .line 21
    .line 22
    return-void

    .line 23
    :catchall_0
    move-exception p0

    .line 24
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 25
    .line 26
    .line 27
    throw p0
.end method

.method public final f()V
    .locals 2

    .line 1
    const-class v0, Lrjo;

    .line 2
    .line 3
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v1, p0, v0}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method
