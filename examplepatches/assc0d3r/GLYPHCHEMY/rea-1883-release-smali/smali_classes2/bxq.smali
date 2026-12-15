.class public final Lbxq;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Lbma;

.field public final c:Ljava/lang/Object;

.field public d:Landroid/os/Handler;

.field public e:Ljava/util/concurrent/Executor;

.field public f:Lbxr;

.field public g:Landroid/database/ContentObserver;

.field public h:Ljava/lang/Runnable;

.field i:Lacjv;

.field private j:Ljava/util/concurrent/ThreadPoolExecutor;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lbma;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/lang/Object;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lbxq;->c:Ljava/lang/Object;

    .line 10
    .line 11
    const-string v0, "FontRequest cannot be null"

    .line 12
    .line 13
    invoke-static {p2, v0}, Lbou;->n(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    iput-object p1, p0, Lbxq;->a:Landroid/content/Context;

    .line 21
    .line 22
    iput-object p2, p0, Lbxq;->b:Lbma;

    .line 23
    .line 24
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 4

    .line 1
    iget-object v0, p0, Lbxq;->c:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    const/4 v1, 0x0

    .line 5
    :try_start_0
    iput-object v1, p0, Lbxq;->i:Lacjv;

    .line 6
    .line 7
    iget-object v2, p0, Lbxq;->g:Landroid/database/ContentObserver;

    .line 8
    .line 9
    if-eqz v2, :cond_0

    .line 10
    .line 11
    iget-object v3, p0, Lbxq;->a:Landroid/content/Context;

    .line 12
    .line 13
    invoke-virtual {v3}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    invoke-virtual {v3, v2}, Landroid/content/ContentResolver;->unregisterContentObserver(Landroid/database/ContentObserver;)V

    .line 18
    .line 19
    .line 20
    iput-object v1, p0, Lbxq;->g:Landroid/database/ContentObserver;

    .line 21
    .line 22
    :cond_0
    iget-object v2, p0, Lbxq;->d:Landroid/os/Handler;

    .line 23
    .line 24
    if-eqz v2, :cond_1

    .line 25
    .line 26
    iget-object v3, p0, Lbxq;->h:Ljava/lang/Runnable;

    .line 27
    .line 28
    invoke-virtual {v2, v3}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 29
    .line 30
    .line 31
    :cond_1
    iput-object v1, p0, Lbxq;->d:Landroid/os/Handler;

    .line 32
    .line 33
    iget-object v2, p0, Lbxq;->j:Ljava/util/concurrent/ThreadPoolExecutor;

    .line 34
    .line 35
    if-eqz v2, :cond_2

    .line 36
    .line 37
    invoke-virtual {v2}, Ljava/util/concurrent/ThreadPoolExecutor;->shutdown()V

    .line 38
    .line 39
    .line 40
    :cond_2
    iput-object v1, p0, Lbxq;->e:Ljava/util/concurrent/Executor;

    .line 41
    .line 42
    iput-object v1, p0, Lbxq;->j:Ljava/util/concurrent/ThreadPoolExecutor;

    .line 43
    .line 44
    monitor-exit v0

    .line 45
    return-void

    .line 46
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 47
    throw p0

    .line 48
    :catchall_0
    move-exception p0

    .line 49
    goto :goto_0
.end method

.method public final b()V
    .locals 10

    .line 1
    iget-object v1, p0, Lbxq;->c:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v1

    .line 4
    :try_start_0
    iget-object v0, p0, Lbxq;->i:Lacjv;

    .line 5
    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    monitor-exit v1

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object v0, p0, Lbxq;->e:Ljava/util/concurrent/Executor;

    .line 11
    .line 12
    if-nez v0, :cond_1

    .line 13
    .line 14
    new-instance v9, Lzxi;

    .line 15
    .line 16
    const/4 v0, 0x1

    .line 17
    invoke-direct {v9, v0}, Lzxi;-><init>(I)V

    .line 18
    .line 19
    .line 20
    new-instance v2, Ljava/util/concurrent/ThreadPoolExecutor;

    .line 21
    .line 22
    sget-object v7, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 23
    .line 24
    new-instance v8, Ljava/util/concurrent/LinkedBlockingDeque;

    .line 25
    .line 26
    invoke-direct {v8}, Ljava/util/concurrent/LinkedBlockingDeque;-><init>()V

    .line 27
    .line 28
    .line 29
    const/4 v3, 0x0

    .line 30
    const/4 v4, 0x1

    .line 31
    const-wide/16 v5, 0xf

    .line 32
    .line 33
    invoke-direct/range {v2 .. v9}, Ljava/util/concurrent/ThreadPoolExecutor;-><init>(IIJLjava/util/concurrent/TimeUnit;Ljava/util/concurrent/BlockingQueue;Ljava/util/concurrent/ThreadFactory;)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v2, v0}, Ljava/util/concurrent/ThreadPoolExecutor;->allowCoreThreadTimeOut(Z)V

    .line 37
    .line 38
    .line 39
    iput-object v2, p0, Lbxq;->j:Ljava/util/concurrent/ThreadPoolExecutor;

    .line 40
    .line 41
    iput-object v2, p0, Lbxq;->e:Ljava/util/concurrent/Executor;

    .line 42
    .line 43
    :cond_1
    iget-object v0, p0, Lbxq;->e:Ljava/util/concurrent/Executor;

    .line 44
    .line 45
    new-instance v2, Lbxo;

    .line 46
    .line 47
    invoke-direct {v2, p0}, Lbxo;-><init>(Lbxq;)V

    .line 48
    .line 49
    .line 50
    invoke-interface {v0, v2}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 51
    .line 52
    .line 53
    monitor-exit v1

    .line 54
    :goto_0
    return-void

    .line 55
    :goto_1
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 56
    throw p0

    .line 57
    :catchall_0
    move-exception v0

    .line 58
    move-object p0, v0

    .line 59
    goto :goto_1
.end method
