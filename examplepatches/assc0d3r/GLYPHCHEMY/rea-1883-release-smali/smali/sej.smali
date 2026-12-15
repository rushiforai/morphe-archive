.class public abstract Lsej;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqpl;


# instance fields
.field private a:Lsek;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lsek;

    .line 5
    .line 6
    sget-object v1, Lsei;->a:Lsei;

    .line 7
    .line 8
    invoke-direct {v0, v1}, Lsek;-><init>(Lsei;)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Lsej;->a:Lsek;

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public abstract a(Lsei;Lsei;)V
.end method

.method public final c(Ljava/util/concurrent/Executor;)V
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "executor"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    const-class v0, Lsek;

    .line 9
    .line 10
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    invoke-virtual {v1, p0, v0, p1}, Lqpm;->e(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final d()V
    .locals 2

    .line 1
    const-class v0, Lsek;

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

.method public final synthetic ei(Ljava/lang/Class;)V
    .locals 0

    .line 1
    const-string p0, "UndoRangeNotification$Listener.onClear"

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
    .locals 2

    .line 1
    const-string v0, "UndoRangeNotification$Listener.onReceive"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    check-cast p1, Lsek;

    .line 7
    .line 8
    iget-object v0, p0, Lsej;->a:Lsek;

    .line 9
    .line 10
    invoke-static {v0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    iget-object v0, p0, Lsej;->a:Lsek;

    .line 17
    .line 18
    iget-object v0, v0, Lsek;->a:Lsei;

    .line 19
    .line 20
    iget-object v1, p1, Lsek;->a:Lsei;

    .line 21
    .line 22
    invoke-virtual {p0, v0, v1}, Lsej;->a(Lsei;Lsei;)V

    .line 23
    .line 24
    .line 25
    iput-object p1, p0, Lsej;->a:Lsek;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 26
    .line 27
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 28
    .line 29
    .line 30
    return-void

    .line 31
    :catchall_0
    move-exception p0

    .line 32
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 33
    .line 34
    .line 35
    throw p0
.end method
