.class public Lqca;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;


# instance fields
.field private final a:Lqhs;

.field private final b:Lqhw;

.field private c:Lqcd;


# direct methods
.method public constructor <init>(Lqhs;Lqhw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqca;->a:Lqhs;

    .line 5
    .line 6
    iput-object p2, p0, Lqca;->b:Lqhw;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 6
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    const/4 p1, 0x0

    .line 2
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 2

    .line 1
    const-string p2, "MddDownloadMetricsModuleProvider$MetricsProcessorProviderModule.onCreate"

    .line 2
    .line 3
    invoke-static {p2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    new-instance p2, Lqcd;

    .line 7
    .line 8
    iget-object v0, p0, Lqca;->a:Lqhs;

    .line 9
    .line 10
    invoke-direct {p2, v0, p1}, Lqcd;-><init>(Lqhs;Landroid/content/Context;)V

    .line 11
    .line 12
    .line 13
    iput-object p2, p0, Lqca;->c:Lqcd;

    .line 14
    .line 15
    iget-object p0, p0, Lqca;->b:Lqhw;

    .line 16
    .line 17
    const/4 p1, 0x1

    .line 18
    new-array v0, p1, [Ljava/lang/Object;

    .line 19
    .line 20
    const/4 v1, 0x0

    .line 21
    aput-object p2, v0, v1

    .line 22
    .line 23
    invoke-static {v0, p1}, Lxku;->y([Ljava/lang/Object;I)V

    .line 24
    .line 25
    .line 26
    new-instance p2, Lxed;

    .line 27
    .line 28
    invoke-direct {p2, v0, p1}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 29
    .line 30
    .line 31
    invoke-interface {p0, p2}, Lqhw;->b(Ljava/util/Collection;)Lqhw;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 32
    .line 33
    .line 34
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 35
    .line 36
    .line 37
    return-void

    .line 38
    :catchall_0
    move-exception p0

    .line 39
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 40
    .line 41
    .line 42
    throw p0
.end method

.method public final gc()V
    .locals 2

    .line 1
    const-string v0, "MddDownloadMetricsModuleProvider$MetricsProcessorProviderModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lqca;->c:Lqcd;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget-object v1, p0, Lqca;->b:Lqhw;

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
    iput-object v0, p0, Lqca;->c:Lqcd;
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

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "MDDMetricsProcessorProvider"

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
