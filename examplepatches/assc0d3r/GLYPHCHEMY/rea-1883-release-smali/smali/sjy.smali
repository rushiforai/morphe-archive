.class public final Lsjy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lsjw;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field private final c:Ljava/util/concurrent/Executor;

.field private final d:Lsgq;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/userfeaturecache/guarder/UfcGuarder"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lsjy;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/util/concurrent/Executor;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lsjx;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lsjx;-><init>(Lsjy;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lsjy;->d:Lsgq;

    .line 10
    .line 11
    iput-object p1, p0, Lsjy;->b:Landroid/content/Context;

    .line 12
    .line 13
    iput-object p2, p0, Lsjy;->c:Ljava/util/concurrent/Executor;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    const-string p0, "User feature cache guarder:"

    .line 2
    .line 3
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 7
    const-string p0, "User feature cache guarder:"

    invoke-interface {p2, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 3

    .line 1
    const-string p1, "onCreate"

    .line 2
    .line 3
    const-string p2, "UfcGuarder.onCreate"

    .line 4
    .line 5
    invoke-static {p2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const-string p2, "UfcGuarder.java"

    .line 9
    .line 10
    :try_start_0
    sget-object v0, Lsjy;->a:Lxhg;

    .line 11
    .line 12
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Lxhd;

    .line 17
    .line 18
    const-string v1, "com/google/android/libraries/inputmethod/userfeaturecache/guarder/UfcGuarder"

    .line 19
    .line 20
    const/16 v2, 0x39

    .line 21
    .line 22
    invoke-interface {v0, v1, p1, v2, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p2

    .line 26
    check-cast p2, Lxhd;

    .line 27
    .line 28
    invoke-interface {p2, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    iget-object p1, p0, Lsjy;->d:Lsgq;

    .line 32
    .line 33
    iget-object p0, p0, Lsjy;->c:Ljava/util/concurrent/Executor;

    .line 34
    .line 35
    invoke-virtual {p1, p0}, Lsgq;->c(Ljava/util/concurrent/Executor;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 36
    .line 37
    .line 38
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 39
    .line 40
    .line 41
    return-void

    .line 42
    :catchall_0
    move-exception p0

    .line 43
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 44
    .line 45
    .line 46
    throw p0
.end method

.method public final gc()V
    .locals 5

    .line 1
    const-string v0, "onDestroy"

    .line 2
    .line 3
    const-string v1, "UfcGuarder.onDestroy"

    .line 4
    .line 5
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const-string v1, "UfcGuarder.java"

    .line 9
    .line 10
    :try_start_0
    sget-object v2, Lsjy;->a:Lxhg;

    .line 11
    .line 12
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    check-cast v2, Lxhd;

    .line 17
    .line 18
    const-string v3, "com/google/android/libraries/inputmethod/userfeaturecache/guarder/UfcGuarder"

    .line 19
    .line 20
    const/16 v4, 0x3f

    .line 21
    .line 22
    invoke-interface {v2, v3, v0, v4, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    check-cast v1, Lxhd;

    .line 27
    .line 28
    invoke-interface {v1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    iget-object p0, p0, Lsjy;->d:Lsgq;

    .line 32
    .line 33
    invoke-virtual {p0}, Lsgq;->d()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 34
    .line 35
    .line 36
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 37
    .line 38
    .line 39
    return-void

    .line 40
    :catchall_0
    move-exception p0

    .line 41
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 42
    .line 43
    .line 44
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
