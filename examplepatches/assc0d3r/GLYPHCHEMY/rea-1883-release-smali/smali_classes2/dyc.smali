.class public final Ldyc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lehp;


# instance fields
.field final a:Ldyb;

.field public final b:Lehs;

.field public c:Ldyd;

.field public d:Z

.field public e:Z

.field public f:Ldyk;

.field public g:Z

.field h:Ldyg;

.field public i:Z

.field j:Ldye;

.field public volatile k:Z

.field l:I

.field public final m:Luww;

.field public final n:Luww;

.field private final o:Lbmv;

.field private final p:Ldzu;

.field private final q:Ldzu;

.field private final r:Ldzu;

.field private final s:Ljava/util/concurrent/atomic/AtomicInteger;

.field private t:Z

.field private u:Ldxo;


# direct methods
.method public constructor <init>(Ldzu;Ldzu;Ldzu;Luww;Luww;Lbmv;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ldyb;

    .line 5
    .line 6
    new-instance v1, Ljava/util/ArrayList;

    .line 7
    .line 8
    const/4 v2, 0x2

    .line 9
    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 10
    .line 11
    .line 12
    invoke-direct {v0, v1}, Ldyb;-><init>(Ljava/util/List;)V

    .line 13
    .line 14
    .line 15
    iput-object v0, p0, Ldyc;->a:Ldyb;

    .line 16
    .line 17
    new-instance v0, Lehs;

    .line 18
    .line 19
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 20
    .line 21
    .line 22
    iput-object v0, p0, Ldyc;->b:Lehs;

    .line 23
    .line 24
    new-instance v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 25
    .line 26
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>()V

    .line 27
    .line 28
    .line 29
    iput-object v0, p0, Ldyc;->s:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 30
    .line 31
    iput-object p1, p0, Ldyc;->p:Ldzu;

    .line 32
    .line 33
    iput-object p2, p0, Ldyc;->q:Ldzu;

    .line 34
    .line 35
    iput-object p3, p0, Ldyc;->r:Ldzu;

    .line 36
    .line 37
    iput-object p4, p0, Ldyc;->n:Luww;

    .line 38
    .line 39
    iput-object p5, p0, Ldyc;->m:Luww;

    .line 40
    .line 41
    iput-object p6, p0, Ldyc;->o:Lbmv;

    .line 42
    .line 43
    return-void
.end method

.method private final j()Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Ldyc;->i:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-boolean v0, p0, Ldyc;->g:Z

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-boolean p0, p0, Ldyc;->k:Z

    .line 10
    .line 11
    if-nez p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x1

    .line 16
    :goto_0
    return p0
.end method


# virtual methods
.method public final b()Ldzu;
    .locals 1

    .line 1
    iget-boolean v0, p0, Ldyc;->t:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Ldyc;->r:Ldzu;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    iget-object p0, p0, Ldyc;->q:Ldzu;

    .line 9
    .line 10
    :goto_0
    return-object p0
.end method

.method final c()V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Ldyc;->b:Lehs;

    .line 3
    .line 4
    invoke-virtual {v0}, Lehs;->a()V

    .line 5
    .line 6
    .line 7
    invoke-direct {p0}, Ldyc;->j()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const-string v1, "Not yet complete!"

    .line 12
    .line 13
    invoke-static {v0, v1}, Ldtk;->n(ZLjava/lang/String;)V

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Ldyc;->s:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 17
    .line 18
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->decrementAndGet()I

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    not-int v1, v0

    .line 23
    ushr-int/lit8 v1, v1, 0x1f

    .line 24
    .line 25
    const-string v2, "Can\'t decrement below 0"

    .line 26
    .line 27
    invoke-static {v1, v2}, Ldtk;->n(ZLjava/lang/String;)V

    .line 28
    .line 29
    .line 30
    if-nez v0, :cond_0

    .line 31
    .line 32
    iget-object v0, p0, Ldyc;->j:Ldye;

    .line 33
    .line 34
    invoke-virtual {p0}, Ldyc;->e()V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    const/4 v0, 0x0

    .line 39
    :goto_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 40
    if-eqz v0, :cond_1

    .line 41
    .line 42
    invoke-virtual {v0}, Ldye;->f()V

    .line 43
    .line 44
    .line 45
    :cond_1
    return-void

    .line 46
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 47
    throw v0

    .line 48
    :catchall_0
    move-exception v0

    .line 49
    goto :goto_1
.end method

.method final declared-synchronized d(I)V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-direct {p0}, Ldyc;->j()Z

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    const-string v1, "Not yet complete!"

    .line 7
    .line 8
    invoke-static {v0, v1}, Ldtk;->n(ZLjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Ldyc;->s:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 12
    .line 13
    invoke-virtual {v0, p1}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndAdd(I)I

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    if-nez p1, :cond_0

    .line 18
    .line 19
    iget-object p1, p0, Ldyc;->j:Ldye;

    .line 20
    .line 21
    if-eqz p1, :cond_0

    .line 22
    .line 23
    invoke-virtual {p1}, Ldye;->d()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 24
    .line 25
    .line 26
    :cond_0
    monitor-exit p0

    .line 27
    return-void

    .line 28
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 29
    throw p1

    .line 30
    :catchall_0
    move-exception p1

    .line 31
    goto :goto_0
.end method

.method public final declared-synchronized e()V
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Ldyc;->c:Ldyd;

    .line 3
    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    iget-object v0, p0, Ldyc;->a:Ldyb;

    .line 7
    .line 8
    iget-object v0, v0, Ldyb;->a:Ljava/util/List;

    .line 9
    .line 10
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 11
    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    iput-object v0, p0, Ldyc;->c:Ldyd;

    .line 15
    .line 16
    iput-object v0, p0, Ldyc;->j:Ldye;

    .line 17
    .line 18
    iput-object v0, p0, Ldyc;->f:Ldyk;

    .line 19
    .line 20
    const/4 v1, 0x0

    .line 21
    iput-boolean v1, p0, Ldyc;->i:Z

    .line 22
    .line 23
    iput-boolean v1, p0, Ldyc;->k:Z

    .line 24
    .line 25
    iput-boolean v1, p0, Ldyc;->g:Z

    .line 26
    .line 27
    iget-object v2, p0, Ldyc;->u:Ldxo;

    .line 28
    .line 29
    iget-object v3, v2, Ldxo;->c:Ldxn;

    .line 30
    .line 31
    invoke-virtual {v3}, Ldxn;->d()Z

    .line 32
    .line 33
    .line 34
    move-result v3

    .line 35
    if-eqz v3, :cond_0

    .line 36
    .line 37
    invoke-virtual {v2}, Ldxo;->c()V

    .line 38
    .line 39
    .line 40
    :cond_0
    iput-object v0, p0, Ldyc;->u:Ldxo;

    .line 41
    .line 42
    iput-object v0, p0, Ldyc;->h:Ldyg;

    .line 43
    .line 44
    iput v1, p0, Ldyc;->l:I

    .line 45
    .line 46
    iget-object v0, p0, Ldyc;->o:Lbmv;

    .line 47
    .line 48
    invoke-interface {v0, p0}, Lbmv;->b(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 49
    .line 50
    .line 51
    monitor-exit p0

    .line 52
    return-void

    .line 53
    :cond_1
    :try_start_1
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 54
    .line 55
    invoke-direct {v0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 56
    .line 57
    .line 58
    throw v0

    .line 59
    :goto_0
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 60
    throw v0

    .line 61
    :catchall_0
    move-exception v0

    .line 62
    goto :goto_0
.end method

.method public final ep()Lehs;
    .locals 0

    .line 1
    iget-object p0, p0, Ldyc;->b:Lehs;

    .line 2
    .line 3
    return-object p0
.end method

.method public final declared-synchronized f(Ldxo;)V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iput-object p1, p0, Ldyc;->u:Ldxo;

    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    invoke-virtual {p1, v0}, Ldxo;->f(I)I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/4 v1, 0x2

    .line 10
    if-eq v0, v1, :cond_0

    .line 11
    .line 12
    const/4 v1, 0x3

    .line 13
    if-eq v0, v1, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0}, Ldyc;->b()Ldzu;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    iget-object v0, p0, Ldyc;->p:Ldzu;

    .line 21
    .line 22
    :goto_0
    invoke-virtual {v0, p1}, Ldzu;->execute(Ljava/lang/Runnable;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 23
    .line 24
    .line 25
    monitor-exit p0

    .line 26
    return-void

    .line 27
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 28
    throw p1

    .line 29
    :catchall_0
    move-exception p1

    .line 30
    goto :goto_1
.end method

.method public final declared-synchronized g(Legd;Ljava/util/concurrent/Executor;)V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Ldyc;->b:Lehs;

    .line 3
    .line 4
    invoke-virtual {v0}, Lehs;->a()V

    .line 5
    .line 6
    .line 7
    new-instance v0, Ldya;

    .line 8
    .line 9
    invoke-direct {v0, p1, p2}, Ldya;-><init>(Legd;Ljava/util/concurrent/Executor;)V

    .line 10
    .line 11
    .line 12
    iget-object v1, p0, Ldyc;->a:Ldyb;

    .line 13
    .line 14
    iget-object v1, v1, Ldyb;->a:Ljava/util/List;

    .line 15
    .line 16
    invoke-interface {v1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    iget-boolean v0, p0, Ldyc;->g:Z

    .line 20
    .line 21
    const/4 v1, 0x1

    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    invoke-virtual {p0, v1}, Ldyc;->d(I)V

    .line 25
    .line 26
    .line 27
    new-instance v0, Ldxz;

    .line 28
    .line 29
    const/4 v1, 0x0

    .line 30
    invoke-direct {v0, p0, p1, v1}, Ldxz;-><init>(Ldyc;Legd;I)V

    .line 31
    .line 32
    .line 33
    invoke-interface {p2, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 34
    .line 35
    .line 36
    monitor-exit p0

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    :try_start_1
    iget-boolean v0, p0, Ldyc;->i:Z

    .line 39
    .line 40
    if-eqz v0, :cond_1

    .line 41
    .line 42
    invoke-virtual {p0, v1}, Ldyc;->d(I)V

    .line 43
    .line 44
    .line 45
    new-instance v0, Ldxz;

    .line 46
    .line 47
    const/4 v2, 0x0

    .line 48
    invoke-direct {v0, p0, p1, v1, v2}, Ldxz;-><init>(Ldyc;Legd;I[B)V

    .line 49
    .line 50
    .line 51
    invoke-interface {p2, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 52
    .line 53
    .line 54
    monitor-exit p0

    .line 55
    goto :goto_0

    .line 56
    :cond_1
    :try_start_2
    iget-boolean p1, p0, Ldyc;->k:Z

    .line 57
    .line 58
    xor-int/2addr p1, v1

    .line 59
    const-string p2, "Cannot add callbacks to a cancelled EngineJob"

    .line 60
    .line 61
    invoke-static {p1, p2}, Ldtk;->n(ZLjava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 62
    .line 63
    .line 64
    monitor-exit p0

    .line 65
    :goto_0
    return-void

    .line 66
    :goto_1
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 67
    throw p1

    .line 68
    :catchall_0
    move-exception p1

    .line 69
    goto :goto_1
.end method

.method public final declared-synchronized h(Legd;)V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Ldyc;->b:Lehs;

    .line 3
    .line 4
    invoke-virtual {v0}, Lehs;->a()V

    .line 5
    .line 6
    .line 7
    new-instance v0, Ldya;

    .line 8
    .line 9
    sget-object v1, Lehc;->b:Ljava/util/concurrent/Executor;

    .line 10
    .line 11
    invoke-direct {v0, p1, v1}, Ldya;-><init>(Legd;Ljava/util/concurrent/Executor;)V

    .line 12
    .line 13
    .line 14
    iget-object p1, p0, Ldyc;->a:Ldyb;

    .line 15
    .line 16
    iget-object v1, p1, Ldyb;->a:Ljava/util/List;

    .line 17
    .line 18
    invoke-interface {v1, v0}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    invoke-virtual {p1}, Ldyb;->c()Z

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    if-eqz p1, :cond_3

    .line 26
    .line 27
    invoke-direct {p0}, Ldyc;->j()Z

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    if-nez p1, :cond_1

    .line 32
    .line 33
    const/4 p1, 0x1

    .line 34
    iput-boolean p1, p0, Ldyc;->k:Z

    .line 35
    .line 36
    iget-object v0, p0, Ldyc;->u:Ldxo;

    .line 37
    .line 38
    iput-boolean p1, v0, Ldxo;->p:Z

    .line 39
    .line 40
    iget-object p1, v0, Ldxo;->o:Ldxl;

    .line 41
    .line 42
    if-eqz p1, :cond_0

    .line 43
    .line 44
    invoke-interface {p1}, Ldxl;->a()V

    .line 45
    .line 46
    .line 47
    :cond_0
    iget-object p1, p0, Ldyc;->n:Luww;

    .line 48
    .line 49
    iget-object v0, p0, Ldyc;->c:Ldyd;

    .line 50
    .line 51
    invoke-virtual {p1, p0, v0}, Luww;->a(Ldyc;Ldyd;)V

    .line 52
    .line 53
    .line 54
    :cond_1
    iget-boolean p1, p0, Ldyc;->g:Z

    .line 55
    .line 56
    if-nez p1, :cond_2

    .line 57
    .line 58
    iget-boolean p1, p0, Ldyc;->i:Z

    .line 59
    .line 60
    if-eqz p1, :cond_3

    .line 61
    .line 62
    :cond_2
    iget-object p1, p0, Ldyc;->s:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 63
    .line 64
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 65
    .line 66
    .line 67
    move-result p1

    .line 68
    if-nez p1, :cond_3

    .line 69
    .line 70
    invoke-virtual {p0}, Ldyc;->e()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 71
    .line 72
    .line 73
    monitor-exit p0

    .line 74
    goto :goto_0

    .line 75
    :cond_3
    monitor-exit p0

    .line 76
    :goto_0
    return-void

    .line 77
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 78
    throw p1

    .line 79
    :catchall_0
    move-exception p1

    .line 80
    goto :goto_1
.end method

.method public final declared-synchronized i(Ldyd;ZZZ)V
    .locals 0

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iput-object p1, p0, Ldyc;->c:Ldyd;

    .line 3
    .line 4
    iput-boolean p2, p0, Ldyc;->d:Z

    .line 5
    .line 6
    iput-boolean p3, p0, Ldyc;->t:Z

    .line 7
    .line 8
    iput-boolean p4, p0, Ldyc;->e:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    monitor-exit p0

    .line 11
    return-void

    .line 12
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 13
    throw p1

    .line 14
    :catchall_0
    move-exception p1

    .line 15
    goto :goto_0
.end method
