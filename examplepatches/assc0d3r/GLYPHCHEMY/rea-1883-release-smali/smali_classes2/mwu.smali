.class public abstract Lmwu;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field private static final m:Lj$/time/Duration;


# instance fields
.field protected final b:Landroid/content/Context;

.field public final c:Ljava/lang/String;

.field public final d:Lomh;

.field public e:Lomf;

.field public f:Lqpd;

.field public g:Z

.field public h:Lmws;

.field public i:Ljava/lang/Runnable;

.field public j:Lycb;

.field public k:Lycb;

.field public l:I

.field private n:Lmvl;

.field private o:Lj$/time/Instant;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/accesspoint/impl/AbstractPersonalizeTopBarHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lmwu;->a:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x1

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofHours(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lmwu;->m:Lj$/time/Duration;

    .line 16
    .line 17
    return-void
.end method

.method protected constructor <init>(Landroid/content/Context;Ljava/lang/String;Lomh;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 5
    .line 6
    iput-object v0, p0, Lmwu;->o:Lj$/time/Instant;

    .line 7
    .line 8
    const/4 v0, -0x1

    .line 9
    iput v0, p0, Lmwu;->l:I

    .line 10
    .line 11
    iput-object p1, p0, Lmwu;->b:Landroid/content/Context;

    .line 12
    .line 13
    iput-object p2, p0, Lmwu;->c:Ljava/lang/String;

    .line 14
    .line 15
    iput-object p3, p0, Lmwu;->d:Lomh;

    .line 16
    .line 17
    return-void
.end method

.method public static bridge synthetic o(Lmwu;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lmwu;->k:Lycb;

    .line 3
    .line 4
    return-void
.end method

.method public static bridge synthetic p(Lmwu;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lmwu;->j:Lycb;

    .line 3
    .line 4
    return-void
.end method

.method private final q()V
    .locals 2

    .line 1
    iget-object v0, p0, Lmwu;->j:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lmwu;->j:Lycb;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method private final r()V
    .locals 1

    .line 1
    iget-object v0, p0, Lmwu;->n:Lmvl;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lmwt;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Lmwt;-><init>(Lmwu;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lmwu;->n:Lmvl;

    .line 11
    .line 12
    sget-object p0, Lyav;->a:Lyav;

    .line 13
    .line 14
    invoke-virtual {v0, p0}, Lmvl;->g(Ljava/util/concurrent/Executor;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    iget-object v0, p0, Lmwu;->k:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lmwu;->k:Lycb;

    .line 11
    .line 12
    invoke-virtual {p0}, Lmwu;->l()V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method protected final b(Lj$/time/Instant;Ljava/lang/Runnable;)V
    .locals 8

    .line 1
    sget-object v0, Lmve;->i:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Long;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 10
    .line 11
    .line 12
    move-result-wide v3

    .line 13
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-static {p1, v0}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    invoke-virtual {p1}, Lj$/time/Duration;->toDays()J

    .line 22
    .line 23
    .line 24
    move-result-wide v0

    .line 25
    cmp-long p1, v3, v0

    .line 26
    .line 27
    if-gtz p1, :cond_2

    .line 28
    .line 29
    iget p1, p0, Lmwu;->l:I

    .line 30
    .line 31
    if-ltz p1, :cond_0

    .line 32
    .line 33
    int-to-long p0, p1

    .line 34
    cmp-long p0, p0, v3

    .line 35
    .line 36
    if-ltz p0, :cond_2

    .line 37
    .line 38
    invoke-interface {p2}, Ljava/lang/Runnable;->run()V

    .line 39
    .line 40
    .line 41
    goto :goto_1

    .line 42
    :cond_0
    invoke-virtual {p0}, Lmwu;->a()V

    .line 43
    .line 44
    .line 45
    invoke-direct {p0}, Lmwu;->r()V

    .line 46
    .line 47
    .line 48
    iget-object p1, p0, Lmwu;->b:Landroid/content/Context;

    .line 49
    .line 50
    const-class v2, Lsgi;

    .line 51
    .line 52
    invoke-static {p1, v2}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    check-cast p1, Lsgi;

    .line 57
    .line 58
    invoke-interface {p1}, Lsgi;->bh()Lsgf;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    iget-object v2, p0, Lmwu;->j:Lycb;

    .line 63
    .line 64
    if-eqz v2, :cond_1

    .line 65
    .line 66
    invoke-static {v2}, Lxku;->aj(Lycb;)Lycb;

    .line 67
    .line 68
    .line 69
    move-result-object v2

    .line 70
    new-instance v5, Llbd;

    .line 71
    .line 72
    const/4 v6, 0x3

    .line 73
    const/4 v7, 0x0

    .line 74
    invoke-direct {v5, p0, p1, v6, v7}, Llbd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 75
    .line 76
    .line 77
    sget-object p1, Lyav;->a:Lyav;

    .line 78
    .line 79
    invoke-static {v2, v5, p1}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    goto :goto_0

    .line 84
    :cond_1
    iget-object v2, p0, Lmwu;->c:Ljava/lang/String;

    .line 85
    .line 86
    invoke-virtual {p1, v2}, Lsgf;->b(Ljava/lang/String;)Lycb;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    :goto_0
    new-instance v2, Lhzg;

    .line 91
    .line 92
    const/4 v5, 0x2

    .line 93
    invoke-direct {v2, p0, v0, v1, v5}, Lhzg;-><init>(Ljava/lang/Object;JI)V

    .line 94
    .line 95
    .line 96
    sget-object v0, Lyav;->a:Lyav;

    .line 97
    .line 98
    invoke-static {p1, v2, v0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 99
    .line 100
    .line 101
    move-result-object v2

    .line 102
    iput-object v2, p0, Lmwu;->k:Lycb;

    .line 103
    .line 104
    new-instance v0, Lrxw;

    .line 105
    .line 106
    const/4 v6, 0x1

    .line 107
    move-object v1, p0

    .line 108
    move-object v5, p2

    .line 109
    invoke-direct/range {v0 .. v6}, Lrxw;-><init>(Lmwu;Lycb;JLjava/lang/Runnable;I)V

    .line 110
    .line 111
    .line 112
    sget-object p0, Lnqi;->a:Lnqi;

    .line 113
    .line 114
    invoke-static {v2, v0, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 115
    .line 116
    .line 117
    :cond_2
    :goto_1
    return-void
.end method

.method public final c()V
    .locals 3

    .line 1
    iget-boolean v0, p0, Lmwu;->g:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget-object v1, p0, Lmwu;->o:Lj$/time/Instant;

    .line 10
    .line 11
    invoke-static {v1, v0}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    sget-object v2, Lmwu;->m:Lj$/time/Duration;

    .line 16
    .line 17
    invoke-virtual {v1, v2}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-ltz v1, :cond_0

    .line 22
    .line 23
    invoke-direct {p0}, Lmwu;->q()V

    .line 24
    .line 25
    .line 26
    const/4 v1, -0x1

    .line 27
    iput v1, p0, Lmwu;->l:I

    .line 28
    .line 29
    iget-object v1, p0, Lmwu;->b:Landroid/content/Context;

    .line 30
    .line 31
    const-class v2, Lsgi;

    .line 32
    .line 33
    invoke-static {v1, v2}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    check-cast v1, Lsgi;

    .line 38
    .line 39
    invoke-interface {v1}, Lsgi;->bh()Lsgf;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    iget-object v2, p0, Lmwu;->c:Ljava/lang/String;

    .line 44
    .line 45
    invoke-virtual {v1, v2}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    iput-object v1, p0, Lmwu;->j:Lycb;

    .line 50
    .line 51
    iput-object v0, p0, Lmwu;->o:Lj$/time/Instant;

    .line 52
    .line 53
    new-instance v0, Liwe;

    .line 54
    .line 55
    const/16 v2, 0xa

    .line 56
    .line 57
    invoke-direct {v0, p0, v1, v2}, Liwe;-><init>(Lmwu;Lycb;I)V

    .line 58
    .line 59
    .line 60
    sget-object v2, Lnqi;->a:Lnqi;

    .line 61
    .line 62
    invoke-static {v1, v0, v2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 63
    .line 64
    .line 65
    :cond_0
    invoke-virtual {p0}, Lmwu;->d()V

    .line 66
    .line 67
    .line 68
    :cond_1
    return-void
.end method

.method protected abstract d()V
.end method

.method protected final e()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lmwu;->a()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lmwu;->n()Z

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0}, Lmwu;->f()V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0}, Lmwu;->l()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final f()V
    .locals 1

    .line 1
    iget-object v0, p0, Lmwu;->h:Lmws;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lmws;->a()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lmwu;->h:Lmws;

    .line 10
    .line 11
    :cond_0
    invoke-virtual {p0}, Lmwu;->l()V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method protected final g()V
    .locals 4

    .line 1
    new-instance v0, Lmvn;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, p0, v1}, Lmvn;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    const/4 v1, 0x2

    .line 8
    new-array v1, v1, [Lqpc;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    sget-object v3, Lskh;->b:Lqpc;

    .line 12
    .line 13
    aput-object v3, v1, v2

    .line 14
    .line 15
    const/4 v2, 0x1

    .line 16
    sget-object v3, Lrjp;->a:Lrjp;

    .line 17
    .line 18
    aput-object v3, v1, v2

    .line 19
    .line 20
    invoke-static {v0, v1}, Lqpg;->b(Ljava/lang/Runnable;[Lqpc;)Lqpd;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    iput-object v0, p0, Lmwu;->f:Lqpd;

    .line 25
    .line 26
    sget-object p0, Lnqi;->a:Lnqi;

    .line 27
    .line 28
    invoke-virtual {v0, p0}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 29
    .line 30
    .line 31
    return-void
.end method

.method public final h()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lmwu;->h:Lmws;

    .line 3
    .line 4
    invoke-virtual {p0}, Lmwu;->l()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public i()V
    .locals 3

    .line 1
    iget-object v0, p0, Lmwu;->e:Lomf;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object v2, p0, Lmwu;->d:Lomh;

    .line 7
    .line 8
    invoke-interface {v2, v0}, Lomh;->k(Lomf;)V

    .line 9
    .line 10
    .line 11
    iput-object v1, p0, Lmwu;->e:Lomf;

    .line 12
    .line 13
    :cond_0
    iget-object v0, p0, Lmwu;->f:Lqpd;

    .line 14
    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    invoke-virtual {v0}, Lqpd;->g()V

    .line 18
    .line 19
    .line 20
    iput-object v1, p0, Lmwu;->f:Lqpd;

    .line 21
    .line 22
    :cond_1
    invoke-virtual {p0}, Lmwu;->a()V

    .line 23
    .line 24
    .line 25
    invoke-direct {p0}, Lmwu;->q()V

    .line 26
    .line 27
    .line 28
    invoke-virtual {p0}, Lmwu;->l()V

    .line 29
    .line 30
    .line 31
    return-void
.end method

.method protected abstract j(Z)V
.end method

.method protected final k(Lmws;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lmwu;->h:Lmws;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lmws;->a()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iput-object p1, p0, Lmwu;->h:Lmws;

    .line 9
    .line 10
    invoke-direct {p0}, Lmwu;->r()V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0}, Lmwu;->n()Z

    .line 14
    .line 15
    .line 16
    new-instance v0, Lmvn;

    .line 17
    .line 18
    const/4 v1, 0x5

    .line 19
    invoke-direct {v0, p0, v1}, Lmvn;-><init>(Ljava/lang/Object;I)V

    .line 20
    .line 21
    .line 22
    iput-object v0, p0, Lmwu;->i:Ljava/lang/Runnable;

    .line 23
    .line 24
    const-wide/16 v1, 0x320

    .line 25
    .line 26
    invoke-static {v0, v1, v2}, Lvmf;->d(Ljava/lang/Runnable;J)V

    .line 27
    .line 28
    .line 29
    iget-object p0, p1, Lmws;->b:Ljava/lang/Runnable;

    .line 30
    .line 31
    if-nez p0, :cond_1

    .line 32
    .line 33
    iget-boolean p0, p1, Lmws;->c:Z

    .line 34
    .line 35
    if-nez p0, :cond_1

    .line 36
    .line 37
    new-instance p0, Lmvn;

    .line 38
    .line 39
    const/4 v0, 0x2

    .line 40
    invoke-direct {p0, p1, v0}, Lmvn;-><init>(Ljava/lang/Object;I)V

    .line 41
    .line 42
    .line 43
    iput-object p0, p1, Lmws;->b:Ljava/lang/Runnable;

    .line 44
    .line 45
    iget-object p0, p1, Lmws;->b:Ljava/lang/Runnable;

    .line 46
    .line 47
    const-wide/16 v0, 0x1f4

    .line 48
    .line 49
    invoke-static {p0, v0, v1}, Lvmf;->d(Ljava/lang/Runnable;J)V

    .line 50
    .line 51
    .line 52
    :cond_1
    return-void
.end method

.method public final l()V
    .locals 1

    .line 1
    iget-object v0, p0, Lmwu;->n:Lmvl;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lmvl;->i()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lmwu;->n:Lmvl;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final m()V
    .locals 2

    .line 1
    iget-object v0, p0, Lmwu;->d:Lomh;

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
    iput-boolean v0, p0, Lmwu;->g:Z

    .line 14
    .line 15
    const/4 v1, -0x1

    .line 16
    iput v1, p0, Lmwu;->l:I

    .line 17
    .line 18
    invoke-virtual {p0, v0}, Lmwu;->j(Z)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final n()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lmwu;->i:Ljava/lang/Runnable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {v0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lmwu;->i:Ljava/lang/Runnable;

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method
