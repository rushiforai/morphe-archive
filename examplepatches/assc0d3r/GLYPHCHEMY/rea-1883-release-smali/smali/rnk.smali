.class public final Lrnk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;


# static fields
.field public static final a:Lxhg;

.field public static final e:Lkwf;


# instance fields
.field public final b:Lacwc;

.field public final c:Lacwc;

.field public d:Lrnh;

.field private f:Landroid/content/Context;

.field private g:Lpmi;

.field private final h:Lrni;

.field private final i:Lrni;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lkwf;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lrnk;->e:Lkwf;

    .line 7
    .line 8
    const-string v0, "com/google/android/libraries/inputmethod/supericon/impl/RemoteSuperIconRendererModule"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lrnk;->a:Lxhg;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Lacwc;Lacwc;)V
    .locals 1

    .line 1
    const-string v0, "lightweightContext"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "mainContext"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Lrnk;->b:Lacwc;

    .line 15
    .line 16
    iput-object p2, p0, Lrnk;->c:Lacwc;

    .line 17
    .line 18
    new-instance p1, Lrni;

    .line 19
    .line 20
    const/4 p2, 0x2

    .line 21
    invoke-direct {p1, p0, p2}, Lrni;-><init>(Lrnk;I)V

    .line 22
    .line 23
    .line 24
    iput-object p1, p0, Lrnk;->i:Lrni;

    .line 25
    .line 26
    new-instance p1, Lrni;

    .line 27
    .line 28
    const/4 p2, 0x0

    .line 29
    invoke-direct {p1, p0, p2}, Lrni;-><init>(Lrnk;I)V

    .line 30
    .line 31
    .line 32
    iput-object p1, p0, Lrnk;->h:Lrni;

    .line 33
    .line 34
    return-void
.end method


# virtual methods
.method public final a()Lrnh;
    .locals 3

    .line 1
    iget-object v0, p0, Lrnk;->d:Lrnh;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    const-class v1, Lpmj;

    .line 10
    .line 11
    invoke-virtual {v0, v1}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lpmj;

    .line 16
    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    iget v0, v0, Lpmj;->a:I

    .line 20
    .line 21
    const/4 v1, 0x3

    .line 22
    if-eq v0, v1, :cond_1

    .line 23
    .line 24
    iget-object v0, p0, Lrnk;->f:Landroid/content/Context;

    .line 25
    .line 26
    if-nez v0, :cond_0

    .line 27
    .line 28
    const/4 p0, 0x0

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    iget-object v1, p0, Lrnk;->b:Lacwc;

    .line 31
    .line 32
    new-instance v2, Lrnh;

    .line 33
    .line 34
    invoke-direct {v2, v0, v1}, Lrnh;-><init>(Landroid/content/Context;Lacwc;)V

    .line 35
    .line 36
    .line 37
    iput-object v2, p0, Lrnk;->d:Lrnh;

    .line 38
    .line 39
    :cond_1
    iget-object p0, p0, Lrnk;->d:Lrnh;

    .line 40
    .line 41
    :goto_0
    return-object p0
.end method

.method public final b()V
    .locals 1

    .line 1
    iget-object v0, p0, Lrnk;->d:Lrnh;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lrnh;->close()V

    .line 6
    .line 7
    .line 8
    :cond_0
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lrnk;->d:Lrnh;

    .line 10
    .line 11
    return-void
.end method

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
    .locals 6

    .line 1
    const-string v0, "executor"

    .line 2
    .line 3
    const-string v1, "getUiExecutor(...)"

    .line 4
    .line 5
    const-string v2, "RemoteSuperIconRendererModule.onCreate"

    .line 6
    .line 7
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    const-string v2, "RemoteSuperIconRendererModule.kt"

    .line 11
    .line 12
    const-string v3, "appContext"

    .line 13
    .line 14
    :try_start_0
    invoke-static {p1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    const-string v3, "def"

    .line 18
    .line 19
    invoke-static {p2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    sget-object p2, Lrnk;->a:Lxhg;

    .line 23
    .line 24
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    const-string v3, "com/google/android/libraries/inputmethod/supericon/impl/RemoteSuperIconRendererModule"

    .line 29
    .line 30
    const-string v4, "onCreate"

    .line 31
    .line 32
    const/16 v5, 0x57

    .line 33
    .line 34
    invoke-interface {p2, v3, v4, v5, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object p2

    .line 38
    check-cast p2, Lxhd;

    .line 39
    .line 40
    const-string v2, "RemoteSuperIconRendererModule#onCreate"

    .line 41
    .line 42
    invoke-interface {p2, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    iput-object p1, p0, Lrnk;->f:Landroid/content/Context;

    .line 46
    .line 47
    new-instance p2, Lrnj;

    .line 48
    .line 49
    invoke-direct {p2, p0, p1}, Lrnj;-><init>(Lrnk;Landroid/content/Context;)V

    .line 50
    .line 51
    .line 52
    sget-object p1, Lnqi;->a:Lnqi;

    .line 53
    .line 54
    invoke-virtual {p2, p1}, Lpmi;->f(Ljava/util/concurrent/Executor;)V

    .line 55
    .line 56
    .line 57
    iput-object p2, p0, Lrnk;->g:Lpmi;

    .line 58
    .line 59
    iget-object p2, p0, Lrnk;->i:Lrni;

    .line 60
    .line 61
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 68
    .line 69
    .line 70
    move-result-object v2

    .line 71
    const-class v3, Lrlz;

    .line 72
    .line 73
    invoke-virtual {v2, p2, v3, p1}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 74
    .line 75
    .line 76
    iget-object p0, p0, Lrnk;->h:Lrni;

    .line 77
    .line 78
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    const-string p2, "listener"

    .line 82
    .line 83
    invoke-static {p0, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 87
    .line 88
    .line 89
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 90
    .line 91
    .line 92
    move-result-object p2

    .line 93
    const-class v0, Lrly;

    .line 94
    .line 95
    invoke-virtual {p2, p0, v0, p1}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 96
    .line 97
    .line 98
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 99
    .line 100
    .line 101
    return-void

    .line 102
    :catchall_0
    move-exception p0

    .line 103
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 104
    .line 105
    .line 106
    throw p0
.end method

.method public final gc()V
    .locals 5

    .line 1
    const-string v0, "RemoteSuperIconRendererModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "RemoteSuperIconRendererModule.kt"

    .line 7
    .line 8
    :try_start_0
    sget-object v1, Lrnk;->a:Lxhg;

    .line 9
    .line 10
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    const-string v2, "com/google/android/libraries/inputmethod/supericon/impl/RemoteSuperIconRendererModule"

    .line 15
    .line 16
    const-string v3, "onDestroy"

    .line 17
    .line 18
    const/16 v4, 0x94

    .line 19
    .line 20
    invoke-interface {v1, v2, v3, v4, v0}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Lxhd;

    .line 25
    .line 26
    const-string v1, "RemoteSuperIconRendererModule#onDestroy"

    .line 27
    .line 28
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    iget-object v0, p0, Lrnk;->i:Lrni;

    .line 32
    .line 33
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    const-class v2, Lrlz;

    .line 38
    .line 39
    invoke-virtual {v1, v0, v2}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 40
    .line 41
    .line 42
    iget-object v0, p0, Lrnk;->h:Lrni;

    .line 43
    .line 44
    const-string v1, "listener"

    .line 45
    .line 46
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 50
    .line 51
    .line 52
    move-result-object v1

    .line 53
    const-class v2, Lrly;

    .line 54
    .line 55
    invoke-virtual {v1, v0, v2}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 56
    .line 57
    .line 58
    iget-object v0, p0, Lrnk;->g:Lpmi;

    .line 59
    .line 60
    if-eqz v0, :cond_0

    .line 61
    .line 62
    invoke-virtual {v0}, Lpmi;->g()V

    .line 63
    .line 64
    .line 65
    :cond_0
    invoke-virtual {p0}, Lrnk;->b()V

    .line 66
    .line 67
    .line 68
    const/4 v0, 0x0

    .line 69
    iput-object v0, p0, Lrnk;->f:Landroid/content/Context;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 70
    .line 71
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 72
    .line 73
    .line 74
    return-void

    .line 75
    :catchall_0
    move-exception p0

    .line 76
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 77
    .line 78
    .line 79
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
