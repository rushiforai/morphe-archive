.class public final Loey;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Lqhw;

.field private final c:Ljava/util/concurrent/Executor;

.field private final d:Lpmi;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lqhw;Ljava/util/concurrent/Executor;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Loey;->a:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Loey;->b:Lqhw;

    .line 7
    .line 8
    iput-object p3, p0, Loey;->c:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    new-instance p1, Loex;

    .line 11
    .line 12
    invoke-direct {p1, p0}, Loex;-><init>(Loey;)V

    .line 13
    .line 14
    .line 15
    iput-object p1, p0, Loey;->d:Lpmi;

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 2
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 1

    .line 1
    const-string v0, "EmojiCompatModule.onCreate"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "applicationContext"

    .line 7
    .line 8
    if-nez p1, :cond_0

    .line 9
    .line 10
    :try_start_0
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    :cond_0
    const-string p1, "def"

    .line 14
    .line 15
    if-nez p2, :cond_1

    .line 16
    .line 17
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    :cond_1
    iget-object p1, p0, Loey;->d:Lpmi;

    .line 21
    .line 22
    iget-object p0, p0, Loey;->c:Ljava/util/concurrent/Executor;

    .line 23
    .line 24
    invoke-virtual {p1, p0}, Lpmi;->f(Ljava/util/concurrent/Executor;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    .line 26
    .line 27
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

.method public final gc()V
    .locals 1

    .line 1
    const-string v0, "EmojiCompatModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object p0, p0, Loey;->d:Lpmi;

    .line 7
    .line 8
    invoke-virtual {p0}, Lpmi;->g()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    .line 11
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 12
    .line 13
    .line 14
    return-void

    .line 15
    :catchall_0
    move-exception p0

    .line 16
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 17
    .line 18
    .line 19
    throw p0
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "EmojiCompatModule"

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
