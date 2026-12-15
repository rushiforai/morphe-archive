.class public final Liwf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Livg;


# static fields
.field public static final a:Locc;

.field public static final b:Ljava/util/concurrent/atomic/AtomicInteger;


# instance fields
.field public final c:Livu;

.field public final d:Ljava/lang/Object;

.field public e:Lycb;

.field public volatile f:Lskw;

.field public volatile g:Lovu;

.field public volatile h:Ljava/lang/String;

.field public final i:Lwyx;

.field public volatile j:I

.field public volatile k:Lycb;

.field public final l:Lycf;

.field public final m:Lqhw;

.field public final n:Landroid/content/Context;

.field private final o:Lvon;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Locc;

    .line 2
    .line 3
    const-string v1, "AiCoreClient"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Locc;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Liwf;->a:Locc;

    .line 9
    .line 10
    new-instance v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Liwf;->b:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Livu;Lycf;)V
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
    iput-object v0, p0, Liwf;->d:Ljava/lang/Object;

    .line 10
    .line 11
    const-string v0, "rewriter.unknown"

    .line 12
    .line 13
    iput-object v0, p0, Liwf;->h:Ljava/lang/String;

    .line 14
    .line 15
    const/4 v0, -0x1

    .line 16
    iput v0, p0, Liwf;->j:I

    .line 17
    .line 18
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 19
    .line 20
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    iput-object v0, p0, Liwf;->k:Lycb;

    .line 25
    .line 26
    iput-object p1, p0, Liwf;->n:Landroid/content/Context;

    .line 27
    .line 28
    iput-object p3, p0, Liwf;->c:Livu;

    .line 29
    .line 30
    iput-object p4, p0, Liwf;->l:Lycf;

    .line 31
    .line 32
    iput-object p2, p0, Liwf;->m:Lqhw;

    .line 33
    .line 34
    invoke-static {p1}, Lkii;->k(Landroid/content/Context;)Lvon;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    iput-object p1, p0, Liwf;->o:Lvon;

    .line 39
    .line 40
    sget-object p1, Livs;->l:Lomh;

    .line 41
    .line 42
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    check-cast p1, Ljava/lang/String;

    .line 47
    .line 48
    invoke-static {p1}, Liuz;->c(Ljava/lang/String;)Lwyx;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    iput-object p1, p0, Liwf;->i:Lwyx;

    .line 53
    .line 54
    iget-object p1, p3, Livu;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 55
    .line 56
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 57
    .line 58
    .line 59
    move-result p1

    .line 60
    if-eqz p1, :cond_1

    .line 61
    .line 62
    sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 63
    .line 64
    invoke-static {p1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 65
    .line 66
    .line 67
    move-result-object p1

    .line 68
    iput-object p1, p0, Liwf;->k:Lycb;

    .line 69
    .line 70
    iget-object p1, p3, Livu;->g:Ljava/lang/String;

    .line 71
    .line 72
    if-eqz p1, :cond_0

    .line 73
    .line 74
    iput-object p1, p0, Liwf;->h:Ljava/lang/String;

    .line 75
    .line 76
    :cond_0
    iget p1, p3, Livu;->i:I

    .line 77
    .line 78
    iput p1, p0, Liwf;->j:I

    .line 79
    .line 80
    :cond_1
    return-void
.end method

.method private final k(Lskw;Lovu;)Lycb;
    .locals 4

    .line 1
    iget-object v0, p0, Liwf;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Liwf;->e:Lycb;

    .line 5
    .line 6
    if-eqz v1, :cond_1

    .line 7
    .line 8
    iget-object v1, p0, Liwf;->f:Lskw;

    .line 9
    .line 10
    invoke-static {p1, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    iget-object v1, p0, Liwf;->g:Lovu;

    .line 17
    .line 18
    if-ne p2, v1, :cond_0

    .line 19
    .line 20
    iget-object p0, p0, Liwf;->e:Lycb;

    .line 21
    .line 22
    monitor-exit v0

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    invoke-direct {p0}, Liwf;->l()V

    .line 25
    .line 26
    .line 27
    :cond_1
    iget-object v1, p0, Liwf;->l:Lycf;

    .line 28
    .line 29
    new-instance v2, Liep;

    .line 30
    .line 31
    const/4 v3, 0x3

    .line 32
    invoke-direct {v2, p0, p1, p2, v3}, Liep;-><init>(Liwf;Lskw;Lovu;I)V

    .line 33
    .line 34
    .line 35
    invoke-interface {v1, v2}, Lycf;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    iput-object p1, p0, Liwf;->f:Lskw;

    .line 40
    .line 41
    iput-object p2, p0, Liwf;->g:Lovu;

    .line 42
    .line 43
    iget-object p1, p0, Liwf;->c:Livu;

    .line 44
    .line 45
    iget-object p1, p1, Livu;->g:Ljava/lang/String;

    .line 46
    .line 47
    if-nez p1, :cond_2

    .line 48
    .line 49
    const-string p1, "rewriter.unknown"

    .line 50
    .line 51
    :cond_2
    iput-object p1, p0, Liwf;->h:Ljava/lang/String;

    .line 52
    .line 53
    iput-object v1, p0, Liwf;->e:Lycb;

    .line 54
    .line 55
    new-instance p1, Liwe;

    .line 56
    .line 57
    const/4 p2, 0x0

    .line 58
    invoke-direct {p1, p0, v1, p2}, Liwe;-><init>(Liwf;Lycb;I)V

    .line 59
    .line 60
    .line 61
    sget-object p0, Lyav;->a:Lyav;

    .line 62
    .line 63
    invoke-static {v1, p1, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 64
    .line 65
    .line 66
    monitor-exit v0

    .line 67
    move-object p0, v1

    .line 68
    :goto_0
    return-object p0

    .line 69
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 70
    throw p0

    .line 71
    :catchall_0
    move-exception p0

    .line 72
    goto :goto_1
.end method

.method private final l()V
    .locals 4

    .line 1
    iget-object v0, p0, Liwf;->e:Lycb;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    new-instance v2, Lfli;

    .line 7
    .line 8
    const/16 v3, 0xc

    .line 9
    .line 10
    invoke-direct {v2, p0, v3}, Lfli;-><init>(Liwf;I)V

    .line 11
    .line 12
    .line 13
    iget-object v3, p0, Liwf;->l:Lycf;

    .line 14
    .line 15
    invoke-static {v0, v2, v3}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 16
    .line 17
    .line 18
    iput-object v1, p0, Liwf;->e:Lycb;

    .line 19
    .line 20
    :cond_0
    iput-object v1, p0, Liwf;->f:Lskw;

    .line 21
    .line 22
    iput-object v1, p0, Liwf;->g:Lovu;

    .line 23
    .line 24
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 25
    .line 26
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    iput-object v0, p0, Liwf;->k:Lycb;

    .line 31
    .line 32
    return-void
.end method


# virtual methods
.method public final a(Lskw;)Lycb;
    .locals 3

    .line 1
    sget-object v0, Lovu;->f:Lovu;

    .line 2
    .line 3
    invoke-direct {p0, p1, v0}, Liwf;->k(Lskw;Lovu;)Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-static {p1}, Lybv;->v(Lycb;)Lybv;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    new-instance v1, Livy;

    .line 12
    .line 13
    const/4 v2, 0x2

    .line 14
    invoke-direct {v1, p0, p1, v2}, Livy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    iget-object p1, p0, Liwf;->l:Lycf;

    .line 18
    .line 19
    invoke-virtual {v0, v1, p1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    new-instance v0, Lied;

    .line 24
    .line 25
    const/4 v1, 0x6

    .line 26
    invoke-direct {v0, p0, v1}, Lied;-><init>(Ljava/lang/Object;I)V

    .line 27
    .line 28
    .line 29
    sget-object p0, Lyav;->a:Lyav;

    .line 30
    .line 31
    const-class v1, Ljava/lang/Throwable;

    .line 32
    .line 33
    invoke-virtual {p1, v1, v0, p0}, Lybv;->u(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    return-object p0
.end method

.method public final b(Lskw;Z)Lycb;
    .locals 7

    .line 1
    sget-object v0, Lovu;->f:Lovu;

    .line 2
    .line 3
    invoke-direct {p0, p1, v0}, Liwf;->k(Lskw;Lovu;)Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object v2

    .line 7
    invoke-static {v2}, Lybv;->v(Lycb;)Lybv;

    .line 8
    .line 9
    .line 10
    move-result-object v6

    .line 11
    new-instance v0, Livx;

    .line 12
    .line 13
    const/4 v5, 0x3

    .line 14
    move-object v1, p0

    .line 15
    move-object v3, p1

    .line 16
    move v4, p2

    .line 17
    invoke-direct/range {v0 .. v5}, Livx;-><init>(Liwf;Lycb;Lskw;ZI)V

    .line 18
    .line 19
    .line 20
    iget-object p0, v1, Liwf;->l:Lycf;

    .line 21
    .line 22
    invoke-virtual {v6, v0, p0}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    new-instance p2, Lisx;

    .line 27
    .line 28
    const/16 v0, 0xe

    .line 29
    .line 30
    invoke-direct {p2, v1, v0}, Lisx;-><init>(Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    const-class v0, Ljava/lang/Throwable;

    .line 34
    .line 35
    invoke-virtual {p1, v0, p2, p0}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    return-object p0
.end method

.method public final c(Ljava/lang/String;Lskw;Lyxf;Lj$/time/Duration;Lote;)Lycb;
    .locals 0

    .line 1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 2
    .line 3
    const-string p1, "Proofread is not supported in rewriter."

    .line 4
    .line 5
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Liwf;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    invoke-direct {p0}, Liwf;->l()V

    .line 5
    .line 6
    .line 7
    monitor-exit v0

    .line 8
    return-void

    .line 9
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 10
    throw p0

    .line 11
    :catchall_0
    move-exception p0

    .line 12
    goto :goto_0
.end method

.method public final d(Ljava/lang/String;Lskw;Lyxf;Lovu;Lj$/time/Duration;Lote;)Lycb;
    .locals 1

    .line 1
    sget-object p3, Lovu;->e:Lovu;

    .line 2
    .line 3
    if-ne p4, p3, :cond_0

    .line 4
    .line 5
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 6
    .line 7
    const-string p1, "Proofread is not supported in rewriter."

    .line 8
    .line 9
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    invoke-direct {p0, p2, p4}, Liwf;->k(Lskw;Lovu;)Lycb;

    .line 18
    .line 19
    .line 20
    move-result-object p2

    .line 21
    invoke-static {p2}, Lybv;->v(Lycb;)Lybv;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    move-object p3, p1

    .line 26
    move-object p1, p0

    .line 27
    new-instance p0, Lhzd;

    .line 28
    .line 29
    move-object p4, p6

    .line 30
    const/4 p6, 0x6

    .line 31
    invoke-direct/range {p0 .. p6}, Lhzd;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Lote;Lj$/time/Duration;I)V

    .line 32
    .line 33
    .line 34
    iget-object p1, p1, Liwf;->l:Lycf;

    .line 35
    .line 36
    invoke-virtual {v0, p0, p1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    :goto_0
    return-object p0
.end method

.method public final synthetic e(Ljava/lang/String;Lzpg;Ljava/io/File;Lskw;Lj$/time/Duration;)Lycb;
    .locals 0

    .line 1
    invoke-static {}, Lfhf;->bg()Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic f(Ljava/lang/String;Ljava/io/File;Lskw;Lj$/time/Duration;)Lycb;
    .locals 0

    .line 1
    invoke-static {}, Lfhf;->bf()Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final g(Lzyd;)Lycb;
    .locals 5

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    new-instance v0, Livw;

    .line 5
    .line 6
    const/4 v1, 0x4

    .line 7
    invoke-direct {v0, p1, v1}, Livw;-><init>(Laasx;I)V

    .line 8
    .line 9
    .line 10
    iget-object v2, p0, Liwf;->n:Landroid/content/Context;

    .line 11
    .line 12
    sget-object v3, Liuz;->a:Lj$/time/Duration;

    .line 13
    .line 14
    iget-object v4, p0, Liwf;->l:Lycf;

    .line 15
    .line 16
    invoke-static {v0, v2, v3, v4}, Livd;->d(Liva;Landroid/content/Context;Lj$/time/Duration;Ljava/util/concurrent/ScheduledExecutorService;)Lycb;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    new-instance v2, Livy;

    .line 25
    .line 26
    invoke-direct {v2, p0, p1, v1}, Livy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v0, v2, v4}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    new-instance v0, Lisx;

    .line 34
    .line 35
    const/16 v1, 0x11

    .line 36
    .line 37
    invoke-direct {v0, p0, v1}, Lisx;-><init>(Ljava/lang/Object;I)V

    .line 38
    .line 39
    .line 40
    sget-object p0, Lyav;->a:Lyav;

    .line 41
    .line 42
    invoke-virtual {p1, v0, p0}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    new-instance p1, Lfyx;

    .line 47
    .line 48
    const/16 v0, 0xa

    .line 49
    .line 50
    invoke-direct {p1, v0}, Lfyx;-><init>(I)V

    .line 51
    .line 52
    .line 53
    const-class v0, Ljava/util/concurrent/TimeoutException;

    .line 54
    .line 55
    invoke-virtual {p0, v0, p1, v4}, Lybv;->u(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    return-object p0
.end method

.method public final h(Lzyd;Lj$/time/Duration;)Lycb;
    .locals 4

    .line 1
    sget-object v0, Livs;->e:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    iget-object v0, p0, Liwf;->c:Livu;

    .line 16
    .line 17
    invoke-virtual {v0}, Livu;->d()Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    sget-object p0, Lybx;->a:Lycb;

    .line 24
    .line 25
    goto :goto_1

    .line 26
    :cond_0
    sget-object v0, Liwf;->a:Locc;

    .line 27
    .line 28
    iget-object v1, p0, Liwf;->g:Lovu;

    .line 29
    .line 30
    iget-object v2, p0, Liwf;->f:Lskw;

    .line 31
    .line 32
    const-string v3, "Rewriter.prepareInferenceEngine %s,%s start"

    .line 33
    .line 34
    invoke-virtual {v0, v3, v1, v2}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    if-nez p2, :cond_1

    .line 38
    .line 39
    const/4 v0, 0x0

    .line 40
    goto :goto_0

    .line 41
    :cond_1
    iget-object v0, p0, Liwf;->m:Lqhw;

    .line 42
    .line 43
    sget-object v1, Lota;->x:Lota;

    .line 44
    .line 45
    invoke-interface {v0, v1}, Lqhw;->e(Lqif;)Lqib;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    :goto_0
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    new-instance v1, Livw;

    .line 53
    .line 54
    const/4 v2, 0x5

    .line 55
    invoke-direct {v1, p1, v2}, Livw;-><init>(Laasx;I)V

    .line 56
    .line 57
    .line 58
    iget-object p1, p0, Liwf;->n:Landroid/content/Context;

    .line 59
    .line 60
    invoke-static {v1, p1}, Livd;->a(Liva;Landroid/content/Context;)Lycb;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    new-instance v1, Lfkj;

    .line 65
    .line 66
    const/16 v2, 0x14

    .line 67
    .line 68
    invoke-direct {v1, p0, v0, v2}, Lfkj;-><init>(Liwf;Lqib;I)V

    .line 69
    .line 70
    .line 71
    iget-object v0, p0, Liwf;->l:Lycf;

    .line 72
    .line 73
    invoke-static {p1, v1, v0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 74
    .line 75
    .line 76
    iget-object v1, p0, Liwf;->o:Lvon;

    .line 77
    .line 78
    invoke-virtual {v1}, Lvon;->g()Z

    .line 79
    .line 80
    .line 81
    move-result v1

    .line 82
    if-eqz v1, :cond_2

    .line 83
    .line 84
    sget-object p0, Lybx;->a:Lycb;

    .line 85
    .line 86
    goto :goto_1

    .line 87
    :cond_2
    if-nez p2, :cond_3

    .line 88
    .line 89
    move-object p0, p1

    .line 90
    goto :goto_1

    .line 91
    :cond_3
    invoke-static {p1}, Lybv;->v(Lycb;)Lybv;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    invoke-virtual {p1, p2, v0}, Lybv;->y(Lj$/time/Duration;Ljava/util/concurrent/ScheduledExecutorService;)Lybv;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    new-instance p2, Lied;

    .line 100
    .line 101
    const/16 v0, 0x8

    .line 102
    .line 103
    invoke-direct {p2, p0, v0}, Lied;-><init>(Ljava/lang/Object;I)V

    .line 104
    .line 105
    .line 106
    sget-object p0, Lyav;->a:Lyav;

    .line 107
    .line 108
    const-class v0, Ljava/util/concurrent/TimeoutException;

    .line 109
    .line 110
    invoke-virtual {p1, v0, p2, p0}, Lybv;->u(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    :goto_1
    return-object p0
.end method

.method public final i(Ljava/lang/String;)Lzyh;
    .locals 3

    .line 1
    new-instance v0, Lzyg;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    if-eqz p1, :cond_4

    .line 7
    .line 8
    iput-object p1, v0, Lzyg;->d:Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-virtual {v0, v1}, Lzyg;->a(I)V

    .line 12
    .line 13
    .line 14
    const/4 v1, 0x1

    .line 15
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    iput-object v2, v0, Lzyg;->c:Ljava/lang/Object;

    .line 20
    .line 21
    sget-object v2, Livs;->m:Lomh;

    .line 22
    .line 23
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    check-cast v2, Ljava/lang/Boolean;

    .line 28
    .line 29
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    if-eqz v2, :cond_0

    .line 34
    .line 35
    iget-object v2, p0, Liwf;->g:Lovu;

    .line 36
    .line 37
    if-eqz v2, :cond_0

    .line 38
    .line 39
    iget-object p0, p0, Liwf;->g:Lovu;

    .line 40
    .line 41
    invoke-static {p1, p0}, Liuz;->a(Ljava/lang/String;Lovu;)I

    .line 42
    .line 43
    .line 44
    move-result p0

    .line 45
    invoke-virtual {v0, p0}, Lzyg;->a(I)V

    .line 46
    .line 47
    .line 48
    :cond_0
    iget-byte p0, v0, Lzyg;->b:B

    .line 49
    .line 50
    if-ne p0, v1, :cond_1

    .line 51
    .line 52
    iget-object p0, v0, Lzyg;->d:Ljava/lang/Object;

    .line 53
    .line 54
    if-eqz p0, :cond_1

    .line 55
    .line 56
    new-instance p1, Lzyh;

    .line 57
    .line 58
    iget-object v1, v0, Lzyg;->c:Ljava/lang/Object;

    .line 59
    .line 60
    iget v0, v0, Lzyg;->a:I

    .line 61
    .line 62
    check-cast v1, Ljava/lang/Integer;

    .line 63
    .line 64
    check-cast p0, Ljava/lang/String;

    .line 65
    .line 66
    invoke-direct {p1, v1, p0, v0}, Lzyh;-><init>(Ljava/lang/Integer;Ljava/lang/String;I)V

    .line 67
    .line 68
    .line 69
    return-object p1

    .line 70
    :cond_1
    new-instance p0, Ljava/lang/StringBuilder;

    .line 71
    .line 72
    invoke-direct {p0}, Ljava/lang/StringBuilder;-><init>()V

    .line 73
    .line 74
    .line 75
    iget-object p1, v0, Lzyg;->d:Ljava/lang/Object;

    .line 76
    .line 77
    if-nez p1, :cond_2

    .line 78
    .line 79
    const-string p1, " text"

    .line 80
    .line 81
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 82
    .line 83
    .line 84
    :cond_2
    iget-byte p1, v0, Lzyg;->b:B

    .line 85
    .line 86
    if-nez p1, :cond_3

    .line 87
    .line 88
    const-string p1, " maxDecodeSteps"

    .line 89
    .line 90
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 91
    .line 92
    .line 93
    :cond_3
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 94
    .line 95
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    const-string v0, "Missing required properties:"

    .line 100
    .line 101
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    throw p1

    .line 109
    :cond_4
    new-instance p0, Ljava/lang/NullPointerException;

    .line 110
    .line 111
    const-string p1, "Null text"

    .line 112
    .line 113
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    throw p0
.end method

.method public final j(Lycb;)Z
    .locals 1

    .line 1
    iget-object v0, p0, Liwf;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object p0, p0, Liwf;->e:Lycb;

    .line 5
    .line 6
    if-eq p0, p1, :cond_0

    .line 7
    .line 8
    const/4 p0, 0x1

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    monitor-exit v0

    .line 12
    return p0

    .line 13
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    throw p0

    .line 15
    :catchall_0
    move-exception p0

    .line 16
    goto :goto_1
.end method
