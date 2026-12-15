.class public final Lise;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;


# instance fields
.field private final a:Landroid/content/Context;

.field private final b:Lqhs;

.field private final c:Lqhw;

.field private d:Lisc;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lqhs;Lqhw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lise;->a:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lise;->b:Lqhs;

    .line 7
    .line 8
    iput-object p3, p0, Lise;->c:Lqhw;

    .line 9
    .line 10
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
    const-string p1, "SmartEditMetricsProcessorProvider.onCreate"

    .line 2
    .line 3
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    new-instance p1, Lisc;

    .line 7
    .line 8
    iget-object p2, p0, Lise;->a:Landroid/content/Context;

    .line 9
    .line 10
    iget-object v0, p0, Lise;->b:Lqhs;

    .line 11
    .line 12
    invoke-direct {p1, p2, v0}, Lisc;-><init>(Landroid/content/Context;Lqhs;)V

    .line 13
    .line 14
    .line 15
    iput-object p1, p0, Lise;->d:Lisc;

    .line 16
    .line 17
    iget-object p0, p0, Lise;->c:Lqhw;

    .line 18
    .line 19
    invoke-static {p1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    invoke-interface {p0, p1}, Lqhw;->b(Ljava/util/Collection;)Lqhw;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 24
    .line 25
    .line 26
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

.method public final gc()V
    .locals 2

    .line 1
    const-string v0, "SmartEditMetricsProcessorProvider.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lise;->d:Lisc;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget-object v1, p0, Lise;->c:Lqhw;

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
    iput-object v0, p0, Lise;->d:Lisc;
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
