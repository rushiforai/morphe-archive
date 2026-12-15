.class public final Lnzk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;


# instance fields
.field private final a:Lqhs;

.field private final b:Lqhw;

.field private c:Lnzm;


# direct methods
.method public constructor <init>(Lqhs;Lqhw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnzk;->a:Lqhs;

    .line 5
    .line 6
    iput-object p2, p0, Lnzk;->b:Lqhw;

    .line 7
    .line 8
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
    .locals 3

    .line 1
    const-string p2, "DailyPingProcessorProvider.onCreate"

    .line 2
    .line 3
    invoke-static {p2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    new-instance p2, Lnzm;

    .line 7
    .line 8
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iget-object v1, p0, Lnzk;->a:Lqhs;

    .line 13
    .line 14
    invoke-static {p1}, Lncg;->a(Landroid/content/Context;)Lnch;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    invoke-direct {p2, p1, v0, v1, v2}, Lnzm;-><init>(Landroid/content/Context;Lqzm;Lqhs;Lnch;)V

    .line 19
    .line 20
    .line 21
    iput-object p2, p0, Lnzk;->c:Lnzm;

    .line 22
    .line 23
    iget-object p0, p0, Lnzk;->b:Lqhw;

    .line 24
    .line 25
    const/4 p1, 0x1

    .line 26
    new-array v0, p1, [Ljava/lang/Object;

    .line 27
    .line 28
    const/4 v1, 0x0

    .line 29
    aput-object p2, v0, v1

    .line 30
    .line 31
    invoke-static {v0, p1}, Lxku;->y([Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    new-instance p2, Lxed;

    .line 35
    .line 36
    invoke-direct {p2, v0, p1}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 37
    .line 38
    .line 39
    invoke-interface {p0, p2}, Lqhw;->b(Ljava/util/Collection;)Lqhw;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 40
    .line 41
    .line 42
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 43
    .line 44
    .line 45
    return-void

    .line 46
    :catchall_0
    move-exception p0

    .line 47
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 48
    .line 49
    .line 50
    throw p0
.end method

.method public final gc()V
    .locals 2

    .line 1
    const-string v0, "DailyPingProcessorProvider.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lnzk;->c:Lnzm;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget-object v1, p0, Lnzk;->b:Lqhw;

    .line 11
    .line 12
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    invoke-interface {v1, v0}, Lqhw;->d(Ljava/util/Collection;)Lqhw;

    .line 21
    .line 22
    .line 23
    const/4 v0, 0x0

    .line 24
    iput-object v0, p0, Lnzk;->c:Lnzm;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    .line 26
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 27
    .line 28
    .line 29
    return-void

    .line 30
    :catchall_0
    move-exception p0

    .line 31
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 32
    .line 33
    .line 34
    throw p0
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
