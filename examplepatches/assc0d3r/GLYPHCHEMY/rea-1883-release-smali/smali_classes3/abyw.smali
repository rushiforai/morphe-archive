.class public final Labyw;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lache;

.field public final b:Lacce;

.field public final c:Lacca;

.field public final d:Labyz;

.field public final e:Labzq;

.field public final f:[Labzf;

.field public final g:Ljava/lang/Object;

.field public h:Lachb;

.field public i:Z

.field public j:Lacid;

.field private final k:Ladxy;


# direct methods
.method public constructor <init>(Lache;Lacce;Lacca;Labyz;Ladxy;[Labzf;)V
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
    iput-object v0, p0, Labyw;->g:Ljava/lang/Object;

    .line 10
    .line 11
    iput-object p1, p0, Labyw;->a:Lache;

    .line 12
    .line 13
    iput-object p2, p0, Labyw;->b:Lacce;

    .line 14
    .line 15
    iput-object p3, p0, Labyw;->c:Lacca;

    .line 16
    .line 17
    iput-object p4, p0, Labyw;->d:Labyz;

    .line 18
    .line 19
    invoke-static {}, Labzq;->b()Labzq;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    iput-object p1, p0, Labyw;->e:Labzq;

    .line 24
    .line 25
    iput-object p5, p0, Labyw;->k:Ladxy;

    .line 26
    .line 27
    iput-object p6, p0, Labyw;->f:[Labzf;

    .line 28
    .line 29
    return-void
.end method


# virtual methods
.method public final a(Lacdg;)V
    .locals 2

    .line 1
    invoke-virtual {p1}, Lacdg;->g()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    xor-int/lit8 v0, v0, 0x1

    .line 6
    .line 7
    const-string v1, "Cannot fail with OK status"

    .line 8
    .line 9
    invoke-static {v0, v1}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    iget-boolean v0, p0, Labyw;->i:Z

    .line 13
    .line 14
    xor-int/lit8 v0, v0, 0x1

    .line 15
    .line 16
    const-string v1, "apply() or fail() already called"

    .line 17
    .line 18
    invoke-static {v0, v1}, Lwcs;->bu(ZLjava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    new-instance v0, Lacil;

    .line 22
    .line 23
    invoke-static {p1}, Lacjc;->b(Lacdg;)Lacdg;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    iget-object v1, p0, Labyw;->f:[Labzf;

    .line 28
    .line 29
    invoke-direct {v0, p1, v1}, Lacil;-><init>(Lacdg;[Labzf;)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {p0, v0}, Labyw;->b(Lachb;)V

    .line 33
    .line 34
    .line 35
    return-void
.end method

.method public final b(Lachb;)V
    .locals 4

    .line 1
    iget-boolean v0, p0, Labyw;->i:Z

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    xor-int/2addr v0, v1

    .line 5
    const-string v2, "already finalized"

    .line 6
    .line 7
    invoke-static {v0, v2}, Lwcs;->bu(ZLjava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    iput-boolean v1, p0, Labyw;->i:Z

    .line 11
    .line 12
    iget-object v0, p0, Labyw;->g:Ljava/lang/Object;

    .line 13
    .line 14
    monitor-enter v0

    .line 15
    :try_start_0
    iget-object v2, p0, Labyw;->h:Lachb;

    .line 16
    .line 17
    const/4 v3, 0x0

    .line 18
    if-nez v2, :cond_0

    .line 19
    .line 20
    iput-object p1, p0, Labyw;->h:Lachb;

    .line 21
    .line 22
    move v2, v1

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    move v2, v3

    .line 25
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 26
    if-eqz v2, :cond_1

    .line 27
    .line 28
    iget-object p0, p0, Labyw;->k:Ladxy;

    .line 29
    .line 30
    invoke-virtual {p0}, Ladxy;->c()V

    .line 31
    .line 32
    .line 33
    goto :goto_1

    .line 34
    :cond_1
    iget-object v0, p0, Labyw;->j:Lacid;

    .line 35
    .line 36
    if-nez v0, :cond_2

    .line 37
    .line 38
    move v1, v3

    .line 39
    :cond_2
    const-string v0, "delayedStream is null"

    .line 40
    .line 41
    invoke-static {v1, v0}, Lwcs;->bu(ZLjava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    iget-object v0, p0, Labyw;->j:Lacid;

    .line 45
    .line 46
    invoke-virtual {v0, p1}, Lacid;->t(Lachb;)Ljava/lang/Runnable;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    if-eqz p1, :cond_3

    .line 51
    .line 52
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 53
    .line 54
    .line 55
    :cond_3
    iget-object p0, p0, Labyw;->k:Ladxy;

    .line 56
    .line 57
    invoke-virtual {p0}, Ladxy;->c()V

    .line 58
    .line 59
    .line 60
    :goto_1
    return-void

    .line 61
    :goto_2
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 62
    throw p0

    .line 63
    :catchall_0
    move-exception p0

    .line 64
    goto :goto_2
.end method
