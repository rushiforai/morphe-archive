.class public Lsbg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lsbe;
.implements Lomf;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Lmph;

.field public final d:Ljava/util/concurrent/Executor;

.field public final e:Lqzm;

.field public final f:Lqhw;

.field private final g:Lrjn;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintainerModule"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lsbg;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lmph;Ljava/util/concurrent/Executor;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lsbf;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lsbf;-><init>(Lsbg;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lsbg;->g:Lrjn;

    .line 10
    .line 11
    iput-object p1, p0, Lsbg;->b:Landroid/content/Context;

    .line 12
    .line 13
    iput-object p2, p0, Lsbg;->f:Lqhw;

    .line 14
    .line 15
    iput-object p3, p0, Lsbg;->c:Lmph;

    .line 16
    .line 17
    iput-object p4, p0, Lsbg;->d:Ljava/util/concurrent/Executor;

    .line 18
    .line 19
    const/4 p2, 0x0

    .line 20
    invoke-static {p1, p2}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    iput-object p1, p0, Lsbg;->e:Lqzm;

    .line 25
    .line 26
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

.method public final flagUpdated(Lomh;)V
    .locals 1

    .line 1
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    check-cast p1, Ljava/lang/Boolean;

    .line 6
    .line 7
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    iget-object v0, p0, Lsbg;->g:Lrjn;

    .line 12
    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    iget-object p0, p0, Lsbg;->d:Ljava/util/concurrent/Executor;

    .line 16
    .line 17
    invoke-virtual {v0, p0}, Lrjn;->e(Ljava/util/concurrent/Executor;)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    invoke-virtual {v0}, Lrjn;->f()V

    .line 22
    .line 23
    .line 24
    :goto_0
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 1

    .line 1
    const-string p2, "MaintainerModule.onCreate"

    .line 2
    .line 3
    invoke-static {p2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    sget-object p2, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;->d:Lxhg;

    .line 7
    .line 8
    invoke-static {p1}, Ltsp;->g(Landroid/content/Context;)Ltsi;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    const-string p2, "traning_cache_storage_maintenance_work"

    .line 13
    .line 14
    sget-object v0, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;->h:Lluk;

    .line 15
    .line 16
    invoke-interface {p1, p2, v0}, Ltsi;->f(Ljava/lang/String;Lluk;)Lycb;

    .line 17
    .line 18
    .line 19
    iget-object p1, p0, Lsbg;->g:Lrjn;

    .line 20
    .line 21
    iget-object p0, p0, Lsbg;->d:Ljava/util/concurrent/Executor;

    .line 22
    .line 23
    invoke-virtual {p1, p0}, Lrjn;->e(Ljava/util/concurrent/Executor;)V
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
    .locals 4

    .line 1
    const-string v0, "MaintainerModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lsbg;->g:Lrjn;

    .line 7
    .line 8
    invoke-virtual {v0}, Lrjn;->f()V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lsbg;->b:Landroid/content/Context;

    .line 12
    .line 13
    sget-object v1, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;->d:Lxhg;

    .line 14
    .line 15
    invoke-static {v0}, Ltsp;->g(Landroid/content/Context;)Ltsi;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    const-string v2, "traning_cache_storage_maintenance_work"

    .line 20
    .line 21
    invoke-interface {v1, v2}, Ltsi;->a(Ljava/lang/String;)Lycb;

    .line 22
    .line 23
    .line 24
    iget-object v1, p0, Lsbg;->f:Lqhw;

    .line 25
    .line 26
    iget-object v2, p0, Lsbg;->d:Ljava/util/concurrent/Executor;

    .line 27
    .line 28
    invoke-static {v0, v1, v2}, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;->k(Landroid/content/Context;Lqhw;Ljava/util/concurrent/Executor;)Lycb;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    new-instance v1, Lryy;

    .line 33
    .line 34
    const/4 v3, 0x4

    .line 35
    invoke-direct {v1, p0, v3}, Lryy;-><init>(Lsbg;I)V

    .line 36
    .line 37
    .line 38
    invoke-static {v0, v1, v2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 39
    .line 40
    .line 41
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 42
    .line 43
    .line 44
    return-void

    .line 45
    :catchall_0
    move-exception p0

    .line 46
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 47
    .line 48
    .line 49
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
