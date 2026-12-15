.class public final Lwb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwo;


# instance fields
.field public final a:Lth;

.field public final b:Ljava/lang/Object;

.field public c:Lwu;

.field public final d:Ljava/util/List;

.field public e:J

.field public f:I

.field public g:I

.field public h:Z

.field public i:Ljava/lang/Integer;

.field public j:Ljava/lang/Integer;

.field private final k:Lrq;

.field private final l:Laalt;


# direct methods
.method public constructor <init>(Lth;Lrq;Laalt;)V
    .locals 1

    .line 1
    const-string v0, "cameraProperties"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "threads"

    .line 7
    .line 8
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Lwb;->a:Lth;

    .line 15
    .line 16
    iput-object p2, p0, Lwb;->k:Lrq;

    .line 17
    .line 18
    iput-object p3, p0, Lwb;->l:Laalt;

    .line 19
    .line 20
    new-instance p1, Ljava/lang/Object;

    .line 21
    .line 22
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 23
    .line 24
    .line 25
    iput-object p1, p0, Lwb;->b:Ljava/lang/Object;

    .line 26
    .line 27
    new-instance p1, Ljava/util/ArrayList;

    .line 28
    .line 29
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 30
    .line 31
    .line 32
    iput-object p1, p0, Lwb;->d:Ljava/util/List;

    .line 33
    .line 34
    const/4 p1, 0x2

    .line 35
    iput p1, p0, Lwb;->f:I

    .line 36
    .line 37
    const/4 p1, 0x1

    .line 38
    iput p1, p0, Lwb;->g:I

    .line 39
    .line 40
    return-void
.end method


# virtual methods
.method public final c(IZLjava/lang/Integer;)I
    .locals 1

    .line 1
    const/4 v0, 0x3

    .line 2
    if-eqz p3, :cond_0

    .line 3
    .line 4
    invoke-virtual {p3}, Ljava/lang/Integer;->intValue()I

    .line 5
    .line 6
    .line 7
    move-result p1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    if-eqz p1, :cond_2

    .line 10
    .line 11
    const/4 p3, 0x1

    .line 12
    if-eq p1, p3, :cond_1

    .line 13
    .line 14
    move p1, p3

    .line 15
    goto :goto_0

    .line 16
    :cond_1
    move p1, v0

    .line 17
    goto :goto_0

    .line 18
    :cond_2
    iget-object p1, p0, Lwb;->k:Lrq;

    .line 19
    .line 20
    invoke-interface {p1}, Lrq;->a()I

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    :goto_0
    const-string p3, "CXCP"

    .line 25
    .line 26
    if-eqz p2, :cond_3

    .line 27
    .line 28
    iget-object p0, p0, Lwb;->a:Lth;

    .line 29
    .line 30
    invoke-interface {p0}, Lth;->a()Lzk;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    invoke-static {p0}, La;->bL(Lzk;)Z

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    if-eqz p0, :cond_3

    .line 39
    .line 40
    invoke-static {p3, v0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 41
    .line 42
    .line 43
    const/4 p1, 0x5

    .line 44
    :cond_3
    invoke-static {p3, v0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 45
    .line 46
    .line 47
    return p1
.end method

.method public final d()I
    .locals 5

    .line 1
    iget-object v0, p0, Lwb;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Lwb;->a:Lth;

    .line 5
    .line 6
    invoke-interface {v1}, Lth;->a()Lzk;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    iget v2, p0, Lwb;->f:I

    .line 11
    .line 12
    iget-boolean v3, p0, Lwb;->h:Z

    .line 13
    .line 14
    iget-object v4, p0, Lwb;->i:Ljava/lang/Integer;

    .line 15
    .line 16
    if-nez v4, :cond_0

    .line 17
    .line 18
    iget-object v4, p0, Lwb;->j:Ljava/lang/Integer;

    .line 19
    .line 20
    if-nez v4, :cond_0

    .line 21
    .line 22
    const/4 v4, 0x0

    .line 23
    :cond_0
    invoke-virtual {p0, v2, v3, v4}, Lwb;->c(IZLjava/lang/Integer;)I

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    invoke-static {v1, p0}, La;->bH(Lzk;I)I

    .line 28
    .line 29
    .line 30
    move-result p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 31
    monitor-exit v0

    .line 32
    return p0

    .line 33
    :catchall_0
    move-exception p0

    .line 34
    monitor-exit v0

    .line 35
    throw p0
.end method

.method public final dq()V
    .locals 3

    .line 1
    iget-object v0, p0, Lwb;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    const/4 v1, 0x0

    .line 5
    :try_start_0
    iput-boolean v1, p0, Lwb;->h:Z

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    iput-object v1, p0, Lwb;->i:Ljava/lang/Integer;

    .line 9
    .line 10
    iput-object v1, p0, Lwb;->j:Ljava/lang/Integer;

    .line 11
    .line 12
    const/4 v2, 0x2

    .line 13
    iput v2, p0, Lwb;->f:I

    .line 14
    .line 15
    const/4 v2, 0x1

    .line 16
    iput v2, p0, Lwb;->g:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 17
    .line 18
    monitor-exit v0

    .line 19
    invoke-virtual {p0, v1}, Lwb;->i(Lahe;)Ladco;

    .line 20
    .line 21
    .line 22
    return-void

    .line 23
    :catchall_0
    move-exception p0

    .line 24
    monitor-exit v0

    .line 25
    throw p0
.end method

.method public final dr(Lwu;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lwb;->c:Lwu;

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    invoke-virtual {p0, p1}, Lwb;->i(Lahe;)Ladco;

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final e()I
    .locals 1

    .line 1
    iget-object v0, p0, Lwb;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget p0, p0, Lwb;->g:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    monitor-exit v0

    .line 7
    return p0

    .line 8
    :catchall_0
    move-exception p0

    .line 9
    monitor-exit v0

    .line 10
    throw p0
.end method

.method public final f(Ljava/lang/Exception;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lwb;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object p0, p0, Lwb;->d:Ljava/util/List;

    .line 5
    .line 6
    invoke-static {p0}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-interface {p0}, Ljava/util/List;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    .line 12
    .line 13
    monitor-exit v0

    .line 14
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    check-cast v0, Ladby;

    .line 29
    .line 30
    invoke-virtual {v0, p1}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    return-void

    .line 35
    :catchall_0
    move-exception p0

    .line 36
    monitor-exit v0

    .line 37
    throw p0
.end method

.method public final g(Ljava/lang/Integer;Lahe;)Ladco;
    .locals 1

    .line 1
    iget-object v0, p0, Lwb;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iput-object p1, p0, Lwb;->j:Ljava/lang/Integer;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    monitor-exit v0

    .line 7
    invoke-virtual {p0, p2}, Lwb;->i(Lahe;)Ladco;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0

    .line 12
    :catchall_0
    move-exception p0

    .line 13
    monitor-exit v0

    .line 14
    throw p0
.end method

.method public final h(ZLahe;)Ladco;
    .locals 1

    .line 1
    iget-object v0, p0, Lwb;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iput-boolean p1, p0, Lwb;->h:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    monitor-exit v0

    .line 7
    invoke-virtual {p0, p2}, Lwb;->i(Lahe;)Ladco;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0

    .line 12
    :catchall_0
    move-exception p0

    .line 13
    monitor-exit v0

    .line 14
    throw p0
.end method

.method public final i(Lahe;)Ladco;
    .locals 10

    .line 1
    new-instance v0, Ladby;

    .line 2
    .line 3
    invoke-direct {v0}, Ladby;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v3, Lacyw;

    .line 7
    .line 8
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    iget-object v1, p0, Lwb;->b:Ljava/lang/Object;

    .line 12
    .line 13
    monitor-enter v1

    .line 14
    :try_start_0
    iget-object v2, p0, Lwb;->d:Ljava/util/List;

    .line 15
    .line 16
    invoke-interface {v2, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    iget-wide v4, p0, Lwb;->e:J

    .line 20
    .line 21
    const-wide/16 v6, 0x1

    .line 22
    .line 23
    add-long/2addr v4, v6

    .line 24
    iput-wide v4, p0, Lwb;->e:J

    .line 25
    .line 26
    iput-wide v4, v3, Lacyw;->a:J
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 27
    .line 28
    monitor-exit v1

    .line 29
    const/4 v7, 0x1

    .line 30
    if-eqz p1, :cond_0

    .line 31
    .line 32
    const/4 v1, 0x4

    .line 33
    move v8, v1

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    move v8, v7

    .line 36
    :goto_0
    iget-object v1, p0, Lwb;->l:Laalt;

    .line 37
    .line 38
    iget-object v9, v1, Laalt;->b:Ljava/lang/Object;

    .line 39
    .line 40
    new-instance v1, Lagu;

    .line 41
    .line 42
    const/4 v5, 0x0

    .line 43
    const/4 v6, 0x1

    .line 44
    move-object v2, p0

    .line 45
    move-object v4, p1

    .line 46
    invoke-direct/range {v1 .. v6}, Lagu;-><init>(Lwb;Lacyw;Lahe;Lacvx;I)V

    .line 47
    .line 48
    .line 49
    const/4 p0, 0x0

    .line 50
    invoke-static {v9, p0, v8, v1, v7}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 51
    .line 52
    .line 53
    return-object v0

    .line 54
    :catchall_0
    move-exception v0

    .line 55
    move-object p0, v0

    .line 56
    monitor-exit v1

    .line 57
    throw p0
.end method

.method public final j(I)V
    .locals 1

    .line 1
    iget-object v0, p0, Lwb;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iput p1, p0, Lwb;->g:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    monitor-exit v0

    .line 7
    const/4 p1, 0x0

    .line 8
    invoke-virtual {p0, p1}, Lwb;->i(Lahe;)Ladco;

    .line 9
    .line 10
    .line 11
    return-void

    .line 12
    :catchall_0
    move-exception p0

    .line 13
    monitor-exit v0

    .line 14
    throw p0
.end method
