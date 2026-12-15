.class public final Lkqk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkth;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lkth;

.field public final c:Lkth;

.field public final d:Lkti;

.field public volatile e:Lktg;

.field public f:Z

.field public g:Z

.field public final h:Laalq;

.field public final i:Laalq;

.field private final j:[B

.field private final k:[B

.field private final l:Lktt;

.field private final m:Lktt;

.field private n:Z

.field private o:Lkte;

.field private p:Lkte;

.field private q:J


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/voiceime/ParallelBatchRecognizer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkqk;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lkth;Lkth;[B[BLktt;Lktt;Lkti;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lktg;->d:Lktg;

    .line 5
    .line 6
    iput-object v0, p0, Lkqk;->e:Lktg;

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-boolean v0, p0, Lkqk;->n:Z

    .line 10
    .line 11
    iput-boolean v0, p0, Lkqk;->f:Z

    .line 12
    .line 13
    iput-boolean v0, p0, Lkqk;->g:Z

    .line 14
    .line 15
    sget-object v0, Lkte;->e:Lkte;

    .line 16
    .line 17
    iput-object v0, p0, Lkqk;->o:Lkte;

    .line 18
    .line 19
    iput-object v0, p0, Lkqk;->p:Lkte;

    .line 20
    .line 21
    new-instance v0, Laalq;

    .line 22
    .line 23
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 24
    .line 25
    .line 26
    iput-object v0, p0, Lkqk;->h:Laalq;

    .line 27
    .line 28
    new-instance v0, Laalq;

    .line 29
    .line 30
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 31
    .line 32
    .line 33
    iput-object v0, p0, Lkqk;->i:Laalq;

    .line 34
    .line 35
    iput-object p1, p0, Lkqk;->b:Lkth;

    .line 36
    .line 37
    iput-object p2, p0, Lkqk;->c:Lkth;

    .line 38
    .line 39
    iput-object p3, p0, Lkqk;->j:[B

    .line 40
    .line 41
    iput-object p4, p0, Lkqk;->k:[B

    .line 42
    .line 43
    iput-object p5, p0, Lkqk;->l:Lktt;

    .line 44
    .line 45
    iput-object p6, p0, Lkqk;->m:Lktt;

    .line 46
    .line 47
    iput-object p7, p0, Lkqk;->d:Lkti;

    .line 48
    .line 49
    return-void
.end method

.method private final f()Lkte;
    .locals 2

    .line 1
    iget-object v0, p0, Lkqk;->i:Laalq;

    .line 2
    .line 3
    iget-object v0, v0, Laalq;->d:Ljava/lang/Object;

    .line 4
    .line 5
    sget-object v1, Lktl;->a:Lktl;

    .line 6
    .line 7
    if-ne v0, v1, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lkqk;->p:Lkte;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget-object p0, p0, Lkqk;->o:Lkte;

    .line 13
    .line 14
    :goto_0
    return-object p0
.end method

.method private static h(Z)Lktj;
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    sget-object p0, Lktj;->a:Lktj;

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    sget-object p0, Lktj;->b:Lktj;

    .line 7
    .line 8
    :goto_0
    return-object p0
.end method

.method private final k()V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lkqk;->f:Z

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    monitor-exit p0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 v0, 0x1

    .line 9
    iput-boolean v0, p0, Lkqk;->f:Z

    .line 10
    .line 11
    invoke-virtual {p0}, Lkqk;->c()Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iget-object v1, p0, Lkqk;->h:Laalq;

    .line 16
    .line 17
    sget-object v2, Lktl;->g:Lktl;

    .line 18
    .line 19
    invoke-virtual {v1, v2, v0}, Laalq;->q(Lktl;Lj$/time/Duration;)V

    .line 20
    .line 21
    .line 22
    iget-object v1, p0, Lkqk;->i:Laalq;

    .line 23
    .line 24
    invoke-virtual {v1, v2, v0}, Laalq;->q(Lktl;Lj$/time/Duration;)V

    .line 25
    .line 26
    .line 27
    sget-object v0, Lktm;->d:Lktm;

    .line 28
    .line 29
    invoke-virtual {p0, v0}, Lkqk;->b(Lktm;)Lktn;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 34
    iget-object p0, p0, Lkqk;->d:Lkti;

    .line 35
    .line 36
    invoke-interface {p0, v0}, Lkti;->a(Lktn;)V

    .line 37
    .line 38
    .line 39
    :goto_0
    return-void

    .line 40
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 41
    throw v0

    .line 42
    :catchall_0
    move-exception v0

    .line 43
    goto :goto_1
.end method

.method private static p([B)Z
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    array-length p0, p0

    .line 4
    if-lez p0, :cond_0

    .line 5
    .line 6
    const/4 p0, 0x1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return p0
.end method


# virtual methods
.method public final a()Lktg;
    .locals 0

    .line 1
    iget-object p0, p0, Lkqk;->e:Lktg;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b(Lktm;)Lktn;
    .locals 2

    .line 1
    iget-object v0, p0, Lkqk;->i:Laalq;

    .line 2
    .line 3
    iget-object p0, p0, Lkqk;->h:Laalq;

    .line 4
    .line 5
    new-instance v1, Lktn;

    .line 6
    .line 7
    invoke-virtual {p0}, Laalq;->p()Lktk;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-virtual {v0}, Laalq;->p()Lktk;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-direct {v1, p0, v0, p1}, Lktn;-><init>(Lktk;Lktk;Lktm;)V

    .line 16
    .line 17
    .line 18
    return-object v1
.end method

.method public final c()Lj$/time/Duration;
    .locals 4

    .line 1
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    iget-wide v2, p0, Lkqk;->q:J

    .line 6
    .line 7
    sub-long/2addr v0, v2

    .line 8
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public final d(Lktg;ILkte;Lktf;)V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lkqk;->f:Z

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    monitor-exit p0

    .line 7
    goto :goto_2

    .line 8
    :cond_0
    sget-object v0, Lktg;->c:Lktg;

    .line 9
    .line 10
    if-ne p1, v0, :cond_1

    .line 11
    .line 12
    iput-object p3, p0, Lkqk;->o:Lkte;

    .line 13
    .line 14
    :cond_1
    invoke-virtual {p0, p1}, Lkqk;->e(Lktg;)Laalq;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    invoke-virtual {v1}, Laalq;->u()Z

    .line 19
    .line 20
    .line 21
    move-result v2

    .line 22
    if-eqz v2, :cond_2

    .line 23
    .line 24
    monitor-exit p0

    .line 25
    goto :goto_2

    .line 26
    :cond_2
    sget-object v2, Lktg;->d:Lktg;

    .line 27
    .line 28
    if-ne p1, v2, :cond_3

    .line 29
    .line 30
    iput-object p3, p0, Lkqk;->p:Lkte;

    .line 31
    .line 32
    :cond_3
    invoke-virtual {p0}, Lkqk;->c()Lj$/time/Duration;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    const/4 v2, 0x1

    .line 37
    if-ne p2, v2, :cond_4

    .line 38
    .line 39
    sget-object p2, Lktl;->d:Lktl;

    .line 40
    .line 41
    const/4 p3, 0x0

    .line 42
    invoke-virtual {v1, p2, p3, p1}, Laalq;->r(Lktl;Lkte;Lj$/time/Duration;)V

    .line 43
    .line 44
    .line 45
    goto :goto_1

    .line 46
    :cond_4
    invoke-virtual {v1}, Laalq;->t()Z

    .line 47
    .line 48
    .line 49
    move-result p2

    .line 50
    if-eqz p2, :cond_5

    .line 51
    .line 52
    sget-object p2, Lktl;->e:Lktl;

    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_5
    sget-object p2, Lktl;->b:Lktl;

    .line 56
    .line 57
    :goto_0
    invoke-virtual {v1, p2, p3, p1}, Laalq;->r(Lktl;Lkte;Lj$/time/Duration;)V

    .line 58
    .line 59
    .line 60
    :goto_1
    iget-object p1, p0, Lkqk;->h:Laalq;

    .line 61
    .line 62
    invoke-virtual {p1}, Laalq;->u()Z

    .line 63
    .line 64
    .line 65
    move-result p1

    .line 66
    if-eqz p1, :cond_6

    .line 67
    .line 68
    iget-object p1, p0, Lkqk;->i:Laalq;

    .line 69
    .line 70
    invoke-virtual {p1}, Laalq;->u()Z

    .line 71
    .line 72
    .line 73
    move-result p1

    .line 74
    if-eqz p1, :cond_6

    .line 75
    .line 76
    iput-boolean v2, p0, Lkqk;->f:Z

    .line 77
    .line 78
    iput-object v0, p0, Lkqk;->e:Lktg;

    .line 79
    .line 80
    invoke-direct {p0}, Lkqk;->f()Lkte;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    sget-object p2, Lktm;->c:Lktm;

    .line 85
    .line 86
    invoke-virtual {p0, p2}, Lkqk;->b(Lktm;)Lktn;

    .line 87
    .line 88
    .line 89
    move-result-object p2

    .line 90
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 91
    iget-object p0, p0, Lkqk;->d:Lkti;

    .line 92
    .line 93
    invoke-interface {p0, p2}, Lkti;->a(Lktn;)V

    .line 94
    .line 95
    .line 96
    invoke-interface {p4, p1}, Lktf;->b(Lkte;)V

    .line 97
    .line 98
    .line 99
    goto :goto_2

    .line 100
    :cond_6
    :try_start_1
    monitor-exit p0

    .line 101
    :goto_2
    return-void

    .line 102
    :goto_3
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 103
    throw p1

    .line 104
    :catchall_0
    move-exception p1

    .line 105
    goto :goto_3
.end method

.method public final e(Lktg;)Laalq;
    .locals 1

    .line 1
    sget-object v0, Lktg;->d:Lktg;

    .line 2
    .line 3
    if-ne p1, v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lkqk;->h:Laalq;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    iget-object p0, p0, Lkqk;->i:Laalq;

    .line 9
    .line 10
    :goto_0
    return-object p0
.end method

.method public final g()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lkqk;->k()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lkqk;->b:Lkth;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-interface {v0}, Lkth;->g()V

    .line 9
    .line 10
    .line 11
    :cond_0
    iget-object p0, p0, Lkqk;->c:Lkth;

    .line 12
    .line 13
    if-eqz p0, :cond_1

    .line 14
    .line 15
    invoke-interface {p0}, Lkth;->g()V

    .line 16
    .line 17
    .line 18
    :cond_1
    return-void
.end method

.method public final i(Lsna;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lkqk;->k()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lkqk;->b:Lkth;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-interface {v0, p1}, Lkth;->i(Lsna;)V

    .line 9
    .line 10
    .line 11
    :cond_0
    iget-object p0, p0, Lkqk;->c:Lkth;

    .line 12
    .line 13
    if-eqz p0, :cond_1

    .line 14
    .line 15
    invoke-interface {p0, p1}, Lkth;->i(Lsna;)V

    .line 16
    .line 17
    .line 18
    :cond_1
    return-void
.end method

.method public final j()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lkqk;->k()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lkqk;->b:Lkth;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-interface {v0}, Lkth;->j()V

    .line 9
    .line 10
    .line 11
    :cond_0
    iget-object p0, p0, Lkqk;->c:Lkth;

    .line 12
    .line 13
    if-eqz p0, :cond_1

    .line 14
    .line 15
    invoke-interface {p0}, Lkth;->j()V

    .line 16
    .line 17
    .line 18
    :cond_1
    return-void
.end method

.method public final l()[B
    .locals 0

    .line 1
    iget-object p0, p0, Lkqk;->j:[B

    .line 2
    .line 3
    return-object p0
.end method

.method public final m(Lsme;)[B
    .locals 1

    .line 1
    invoke-virtual {p1}, Lsme;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-eqz p1, :cond_1

    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    if-ne p1, v0, :cond_0

    .line 9
    .line 10
    iget-object p0, p0, Lkqk;->k:[B

    .line 11
    .line 12
    return-object p0

    .line 13
    :cond_0
    new-instance p0, Ljava/lang/RuntimeException;

    .line 14
    .line 15
    const/4 p1, 0x0

    .line 16
    invoke-direct {p0, p1, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 17
    .line 18
    .line 19
    throw p0

    .line 20
    :cond_1
    iget-object p0, p0, Lkqk;->j:[B

    .line 21
    .line 22
    return-object p0
.end method

.method public final n([BLktt;Lksl;Lktf;)V
    .locals 6

    .line 1
    iget-object p1, p0, Lkqk;->j:[B

    .line 2
    .line 3
    invoke-static {p1}, Lkqk;->p([B)Z

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    iget-object p2, p0, Lkqk;->b:Lkth;

    .line 8
    .line 9
    const-string v0, "ParallelBatchRecognizer.java"

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    const/4 v2, 0x0

    .line 13
    if-eqz p2, :cond_0

    .line 14
    .line 15
    if-eqz p1, :cond_0

    .line 16
    .line 17
    move p2, v1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    move p2, v2

    .line 20
    :goto_0
    iget-object v3, p0, Lkqk;->k:[B

    .line 21
    .line 22
    iget-object v4, p0, Lkqk;->c:Lkth;

    .line 23
    .line 24
    invoke-static {v3}, Lkqk;->p([B)Z

    .line 25
    .line 26
    .line 27
    move-result v3

    .line 28
    if-eqz v4, :cond_1

    .line 29
    .line 30
    if-eqz v3, :cond_1

    .line 31
    .line 32
    move v2, v1

    .line 33
    :cond_1
    monitor-enter p0

    .line 34
    :try_start_0
    iget-boolean v4, p0, Lkqk;->n:Z

    .line 35
    .line 36
    if-eqz v4, :cond_2

    .line 37
    .line 38
    sget-object p1, Lkqk;->a:Lxhg;

    .line 39
    .line 40
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    check-cast p1, Lxhd;

    .line 45
    .line 46
    const-string p2, "com/google/android/apps/inputmethod/libs/voiceime/ParallelBatchRecognizer"

    .line 47
    .line 48
    const-string p3, "retryBatchRecognition"

    .line 49
    .line 50
    const/16 p4, 0x83

    .line 51
    .line 52
    invoke-interface {p1, p2, p3, p4, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    check-cast p1, Lxhd;

    .line 57
    .line 58
    const-string p2, "retryBatchRecognition() called twice; ignoring."

    .line 59
    .line 60
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    monitor-exit p0

    .line 64
    goto :goto_1

    .line 65
    :cond_2
    iput-boolean v1, p0, Lkqk;->n:Z

    .line 66
    .line 67
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 68
    .line 69
    .line 70
    move-result-wide v4

    .line 71
    iput-wide v4, p0, Lkqk;->q:J

    .line 72
    .line 73
    if-nez p2, :cond_3

    .line 74
    .line 75
    iget-object v0, p0, Lkqk;->h:Laalq;

    .line 76
    .line 77
    invoke-static {p1}, Lkqk;->h(Z)Lktj;

    .line 78
    .line 79
    .line 80
    move-result-object p1

    .line 81
    invoke-virtual {v0, p1}, Laalq;->s(Lktj;)V

    .line 82
    .line 83
    .line 84
    :cond_3
    if-nez v2, :cond_4

    .line 85
    .line 86
    iget-object p1, p0, Lkqk;->i:Laalq;

    .line 87
    .line 88
    invoke-static {v3}, Lkqk;->h(Z)Lktj;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    invoke-virtual {p1, v0}, Laalq;->s(Lktj;)V

    .line 93
    .line 94
    .line 95
    :cond_4
    invoke-direct {p0}, Lkqk;->f()Lkte;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    const/4 v0, 0x0

    .line 100
    if-nez p2, :cond_5

    .line 101
    .line 102
    if-nez v2, :cond_5

    .line 103
    .line 104
    iput-boolean v1, p0, Lkqk;->f:Z

    .line 105
    .line 106
    sget-object v0, Lktg;->c:Lktg;

    .line 107
    .line 108
    iput-object v0, p0, Lkqk;->e:Lktg;

    .line 109
    .line 110
    sget-object v0, Lktm;->c:Lktm;

    .line 111
    .line 112
    invoke-virtual {p0, v0}, Lkqk;->b(Lktm;)Lktn;

    .line 113
    .line 114
    .line 115
    move-result-object v0

    .line 116
    :cond_5
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 117
    if-eqz v0, :cond_6

    .line 118
    .line 119
    iget-object p0, p0, Lkqk;->d:Lkti;

    .line 120
    .line 121
    invoke-interface {p0, v0}, Lkti;->a(Lktn;)V

    .line 122
    .line 123
    .line 124
    invoke-interface {p4, p1}, Lktf;->b(Lkte;)V

    .line 125
    .line 126
    .line 127
    goto :goto_1

    .line 128
    :cond_6
    if-eqz p2, :cond_7

    .line 129
    .line 130
    iget-object p1, p0, Lkqk;->b:Lkth;

    .line 131
    .line 132
    if-eqz p1, :cond_7

    .line 133
    .line 134
    iget-object p2, p0, Lkqk;->j:[B

    .line 135
    .line 136
    if-eqz p2, :cond_7

    .line 137
    .line 138
    iget-object v0, p0, Lkqk;->l:Lktt;

    .line 139
    .line 140
    sget-object v1, Lktg;->d:Lktg;

    .line 141
    .line 142
    new-instance v3, Lkqj;

    .line 143
    .line 144
    invoke-direct {v3, p0, v1, p4}, Lkqj;-><init>(Lkqk;Lktg;Lktf;)V

    .line 145
    .line 146
    .line 147
    invoke-interface {p1, p2, v0, p3, v3}, Lkth;->n([BLktt;Lksl;Lktf;)V

    .line 148
    .line 149
    .line 150
    :cond_7
    if-eqz v2, :cond_8

    .line 151
    .line 152
    iget-object p1, p0, Lkqk;->c:Lkth;

    .line 153
    .line 154
    if-eqz p1, :cond_8

    .line 155
    .line 156
    iget-object p2, p0, Lkqk;->k:[B

    .line 157
    .line 158
    if-eqz p2, :cond_8

    .line 159
    .line 160
    iget-object v0, p0, Lkqk;->m:Lktt;

    .line 161
    .line 162
    sget-object v1, Lktg;->c:Lktg;

    .line 163
    .line 164
    new-instance v2, Lkqj;

    .line 165
    .line 166
    invoke-direct {v2, p0, v1, p4}, Lkqj;-><init>(Lkqk;Lktg;Lktf;)V

    .line 167
    .line 168
    .line 169
    invoke-interface {p1, p2, v0, p3, v2}, Lkth;->n([BLktt;Lksl;Lktf;)V

    .line 170
    .line 171
    .line 172
    :cond_8
    :goto_1
    return-void

    .line 173
    :goto_2
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 174
    throw p1

    .line 175
    :catchall_0
    move-exception p1

    .line 176
    goto :goto_2
.end method

.method public final o(Lktt;Lksl;Lktf;)V
    .locals 0

    .line 1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 2
    .line 3
    const-string p1, "ParallelBatchRecognizer only supports retryBatchRecognition."

    .line 4
    .line 5
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    throw p0
.end method
