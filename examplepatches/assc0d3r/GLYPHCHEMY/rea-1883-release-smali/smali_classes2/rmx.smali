.class final Lrmx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/content/ServiceConnection;


# instance fields
.field final synthetic a:Lrnh;

.field private volatile b:Ladbr;


# direct methods
.method public constructor <init>(Lrnh;Ladbr;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lrmx;->a:Lrnh;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p2, p0, Lrmx;->b:Ladbr;

    .line 7
    .line 8
    return-void
.end method

.method private final b(Ljava/lang/String;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lrmx;->a:Lrnh;

    .line 2
    .line 3
    invoke-virtual {v0}, Lrnh;->k()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {p0, v1}, Lrmx;->c(Lkvx;)V

    .line 8
    .line 9
    .line 10
    new-instance p0, Ljava/util/ArrayList;

    .line 11
    .line 12
    iget-object v0, v0, Lrnh;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 13
    .line 14
    invoke-virtual {v0}, Lj$/util/concurrent/ConcurrentHashMap;->keySet()Ljava/util/Set;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    invoke-direct {p0, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {v0}, Lj$/util/concurrent/ConcurrentHashMap;->clear()V

    .line 22
    .line 23
    .line 24
    invoke-virtual {p0}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    const-string v0, "iterator(...)"

    .line 29
    .line 30
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    if-eqz v0, :cond_0

    .line 38
    .line 39
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    const-string v1, "next(...)"

    .line 44
    .line 45
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    check-cast v0, Lrmf;

    .line 49
    .line 50
    const/4 v1, 0x0

    .line 51
    :try_start_0
    invoke-interface {v0, v1, p1}, Lrmf;->e(ILjava/lang/String;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 52
    .line 53
    .line 54
    goto :goto_1

    .line 55
    :catch_0
    move-exception v0

    .line 56
    sget-object v1, Lrnh;->a:Lxhg;

    .line 57
    .line 58
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    check-cast v1, Lxhd;

    .line 63
    .line 64
    invoke-interface {v1, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    const/16 v1, 0x517

    .line 69
    .line 70
    const-string v2, "RemoteSuperIconRenderService.kt"

    .line 71
    .line 72
    const-string v3, "com/google/android/libraries/inputmethod/supericon/impl/RemoteSuperIconRenderService$RenderServiceConnection"

    .line 73
    .line 74
    const-string v4, "handleServiceDisconnected"

    .line 75
    .line 76
    invoke-interface {v0, v3, v4, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    check-cast v0, Lxhd;

    .line 81
    .line 82
    const-string v1, "Unhandled exception in %s"

    .line 83
    .line 84
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 85
    .line 86
    .line 87
    :goto_1
    goto :goto_0

    .line 88
    :cond_0
    return-void
.end method

.method private final c(Lkvx;)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lrmx;->a()Ladbr;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-interface {p0}, Ladbr;->j()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-interface {p0, p1}, Lacvx;->dp(Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method


# virtual methods
.method public final declared-synchronized a()Ladbr;
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lrmx;->b:Ladbr;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    iput-object v1, p0, Lrmx;->b:Ladbr;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 6
    .line 7
    monitor-exit p0

    .line 8
    return-object v0

    .line 9
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 10
    throw v0

    .line 11
    :catchall_0
    move-exception v0

    .line 12
    goto :goto_0
.end method

.method public final onBindingDied(Landroid/content/ComponentName;)V
    .locals 4

    .line 1
    const-string v0, "name"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object p1, Lrnh;->a:Lxhg;

    .line 7
    .line 8
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    const/16 v0, 0x501

    .line 13
    .line 14
    const-string v1, "RemoteSuperIconRenderService.kt"

    .line 15
    .line 16
    const-string v2, "com/google/android/libraries/inputmethod/supericon/impl/RemoteSuperIconRenderService$RenderServiceConnection"

    .line 17
    .line 18
    const-string v3, "onBindingDied"

    .line 19
    .line 20
    invoke-interface {p1, v2, v3, v0, v1}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Lxhd;

    .line 25
    .line 26
    const-string v0, "BindingDied"

    .line 27
    .line 28
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-direct {p0, v3}, Lrmx;->b(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    return-void
.end method

.method public final onNullBinding(Landroid/content/ComponentName;)V
    .locals 4

    .line 1
    const-string v0, "name"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object p1, Lrnh;->a:Lxhg;

    .line 7
    .line 8
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    const/16 v0, 0x4f7

    .line 13
    .line 14
    const-string v1, "RemoteSuperIconRenderService.kt"

    .line 15
    .line 16
    const-string v2, "com/google/android/libraries/inputmethod/supericon/impl/RemoteSuperIconRenderService$RenderServiceConnection"

    .line 17
    .line 18
    const-string v3, "onNullBinding"

    .line 19
    .line 20
    invoke-interface {p1, v2, v3, v0, v1}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Lxhd;

    .line 25
    .line 26
    invoke-interface {p1, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    iget-object p1, p0, Lrmx;->a:Lrnh;

    .line 30
    .line 31
    invoke-virtual {p1}, Lrnh;->k()V

    .line 32
    .line 33
    .line 34
    const/4 p1, 0x0

    .line 35
    invoke-direct {p0, p1}, Lrmx;->c(Lkvx;)V

    .line 36
    .line 37
    .line 38
    return-void
.end method

.method public final onServiceConnected(Landroid/content/ComponentName;Landroid/os/IBinder;)V
    .locals 4

    .line 1
    const-string v0, "name"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p1, "service"

    .line 7
    .line 8
    invoke-static {p2, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    if-nez p2, :cond_0

    .line 12
    .line 13
    const/4 p1, 0x0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const-string p1, "com.google.android.apps.miphone.astrea.supericon.aidl.ISuperIconRenderService"

    .line 16
    .line 17
    invoke-interface {p2, p1}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    instance-of v0, p1, Lkvx;

    .line 22
    .line 23
    if-eqz v0, :cond_1

    .line 24
    .line 25
    check-cast p1, Lkvx;

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_1
    new-instance p1, Lkvx;

    .line 29
    .line 30
    invoke-direct {p1, p2}, Lkvx;-><init>(Landroid/os/IBinder;)V

    .line 31
    .line 32
    .line 33
    :goto_0
    sget-object p2, Lrnh;->a:Lxhg;

    .line 34
    .line 35
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    const/16 v0, 0x4ec

    .line 40
    .line 41
    const-string v1, "RemoteSuperIconRenderService.kt"

    .line 42
    .line 43
    const-string v2, "com/google/android/libraries/inputmethod/supericon/impl/RemoteSuperIconRenderService$RenderServiceConnection"

    .line 44
    .line 45
    const-string v3, "onServiceConnected"

    .line 46
    .line 47
    invoke-interface {p2, v2, v3, v0, v1}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object p2

    .line 51
    check-cast p2, Lxhd;

    .line 52
    .line 53
    invoke-interface {p2, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    iget-object p2, p0, Lrmx;->a:Lrnh;

    .line 57
    .line 58
    iput-object p1, p2, Lrnh;->g:Lkvx;

    .line 59
    .line 60
    invoke-direct {p0, p1}, Lrmx;->c(Lkvx;)V

    .line 61
    .line 62
    .line 63
    return-void
.end method

.method public final onServiceDisconnected(Landroid/content/ComponentName;)V
    .locals 4

    .line 1
    const-string v0, "name"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object p1, Lrnh;->a:Lxhg;

    .line 7
    .line 8
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    const/16 v0, 0x4f2

    .line 13
    .line 14
    const-string v1, "RemoteSuperIconRenderService.kt"

    .line 15
    .line 16
    const-string v2, "com/google/android/libraries/inputmethod/supericon/impl/RemoteSuperIconRenderService$RenderServiceConnection"

    .line 17
    .line 18
    const-string v3, "onServiceDisconnected"

    .line 19
    .line 20
    invoke-interface {p1, v2, v3, v0, v1}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Lxhd;

    .line 25
    .line 26
    invoke-interface {p1, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    invoke-direct {p0, v3}, Lrmx;->b(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    return-void
.end method
