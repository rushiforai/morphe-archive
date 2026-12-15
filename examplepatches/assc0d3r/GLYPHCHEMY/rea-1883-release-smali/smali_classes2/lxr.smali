.class public final Llxr;
.super Llxy;
.source "PG"


# instance fields
.field private final a:Llub;

.field private final b:Lwsp;

.field private final c:Ljava/lang/Object;

.field private d:Z


# direct methods
.method public constructor <init>(Llub;Lwsp;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Llxy;-><init>()V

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
    iput-object v0, p0, Llxr;->c:Ljava/lang/Object;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-boolean v0, p0, Llxr;->d:Z

    .line 13
    .line 14
    iput-object p1, p0, Llxr;->a:Llub;

    .line 15
    .line 16
    iput-object p2, p0, Llxr;->b:Lwsp;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Llxr;->c:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-boolean v1, p0, Llxr;->d:Z

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    const-string p0, "brella.ExampleStoreSvc"

    .line 9
    .line 10
    const-string v1, "IExampleStoreIterator.close called more than once"

    .line 11
    .line 12
    invoke-static {p0, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 13
    .line 14
    .line 15
    monitor-exit v0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 v1, 0x1

    .line 18
    iput-boolean v1, p0, Llxr;->d:Z

    .line 19
    .line 20
    iget-object p0, p0, Llxr;->a:Llub;

    .line 21
    .line 22
    invoke-interface {p0}, Llub;->close()V

    .line 23
    .line 24
    .line 25
    monitor-exit v0

    .line 26
    :goto_0
    return-void

    .line 27
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 28
    throw p0

    .line 29
    :catchall_0
    move-exception p0

    .line 30
    goto :goto_1
.end method

.method public final c(Llxw;)V
    .locals 3

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    const/4 v0, 0x0

    .line 6
    :goto_0
    invoke-static {v0}, Lwcs;->bh(Z)V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Llxr;->c:Ljava/lang/Object;

    .line 10
    .line 11
    monitor-enter v0

    .line 12
    :try_start_0
    iget-boolean v1, p0, Llxr;->d:Z

    .line 13
    .line 14
    if-eqz v1, :cond_1

    .line 15
    .line 16
    const-string p0, "brella.ExampleStoreSvc"

    .line 17
    .line 18
    const-string p1, "IExampleStoreIterator.next called after close"

    .line 19
    .line 20
    invoke-static {p0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 21
    .line 22
    .line 23
    monitor-exit v0

    .line 24
    goto :goto_1

    .line 25
    :cond_1
    new-instance v1, Llxs;

    .line 26
    .line 27
    iget-object v2, p0, Llxr;->b:Lwsp;

    .line 28
    .line 29
    invoke-direct {v1, p0, p1, v2}, Llxs;-><init>(Llxr;Llxw;Lwsp;)V

    .line 30
    .line 31
    .line 32
    iget-object p0, p0, Llxr;->a:Llub;

    .line 33
    .line 34
    invoke-interface {p0, v1}, Llub;->a(Llua;)V

    .line 35
    .line 36
    .line 37
    monitor-exit v0

    .line 38
    :goto_1
    return-void

    .line 39
    :goto_2
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 40
    throw p0

    .line 41
    :catchall_0
    move-exception p0

    .line 42
    goto :goto_2
.end method

.method public final d(I)V
    .locals 2

    .line 1
    iget-object v0, p0, Llxr;->c:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-boolean v1, p0, Llxr;->d:Z

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    const-string p0, "brella.ExampleStoreSvc"

    .line 9
    .line 10
    const-string p1, "IExampleStoreIterator.request called after close"

    .line 11
    .line 12
    invoke-static {p0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 13
    .line 14
    .line 15
    monitor-exit v0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    iget-object p0, p0, Llxr;->a:Llub;

    .line 18
    .line 19
    invoke-interface {p0, p1}, Llub;->b(I)V

    .line 20
    .line 21
    .line 22
    monitor-exit v0

    .line 23
    :goto_0
    return-void

    .line 24
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    throw p0

    .line 26
    :catchall_0
    move-exception p0

    .line 27
    goto :goto_1
.end method
