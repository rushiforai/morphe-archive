.class public abstract Laddi;
.super Laddd;
.source "PG"

# interfaces
.implements Ladcq;


# instance fields
.field private final a:Ladbd;

.field public final e:Ladbg;

.field public final f:Ladbg;


# direct methods
.method public constructor <init>()V
    .locals 3

    .line 1
    invoke-direct {p0}, Laddd;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Ladbh;->a:Ladbh;

    .line 5
    .line 6
    new-instance v1, Ladbg;

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    invoke-direct {v1, v2, v0}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 10
    .line 11
    .line 12
    iput-object v1, p0, Laddi;->e:Ladbg;

    .line 13
    .line 14
    new-instance v1, Ladbg;

    .line 15
    .line 16
    invoke-direct {v1, v2, v0}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 17
    .line 18
    .line 19
    iput-object v1, p0, Laddi;->f:Ladbg;

    .line 20
    .line 21
    new-instance v1, Ladbd;

    .line 22
    .line 23
    const/4 v2, 0x0

    .line 24
    invoke-direct {v1, v2, v0}, Ladbd;-><init>(ZLacyz;)V

    .line 25
    .line 26
    .line 27
    iput-object v1, p0, Laddi;->a:Ladbd;

    .line 28
    .line 29
    return-void
.end method

.method private final w()V
    .locals 9

    .line 1
    iget-object v0, p0, Laddi;->f:Ladbg;

    .line 2
    .line 3
    iget-object v0, v0, Ladbg;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v0, Laddh;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    invoke-virtual {v0}, Ladmj;->g()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-nez v1, :cond_1

    .line 14
    .line 15
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 16
    .line 17
    .line 18
    move-result-wide v1

    .line 19
    :goto_0
    monitor-enter v0

    .line 20
    :try_start_0
    invoke-virtual {v0}, Ladmj;->b()Ladmk;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    const/4 v4, 0x0

    .line 25
    if-eqz v3, :cond_0

    .line 26
    .line 27
    check-cast v3, Laddg;

    .line 28
    .line 29
    iget-wide v5, v3, Laddg;->b:J

    .line 30
    .line 31
    sub-long v5, v1, v5

    .line 32
    .line 33
    const-wide/16 v7, 0x0

    .line 34
    .line 35
    cmp-long v5, v5, v7

    .line 36
    .line 37
    if-ltz v5, :cond_0

    .line 38
    .line 39
    invoke-direct {p0, v3}, Laddi;->x(Ljava/lang/Runnable;)Z

    .line 40
    .line 41
    .line 42
    move-result v3

    .line 43
    if-eqz v3, :cond_0

    .line 44
    .line 45
    const/4 v3, 0x0

    .line 46
    invoke-virtual {v0, v3}, Ladmj;->d(I)Ladmk;

    .line 47
    .line 48
    .line 49
    move-result-object v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 50
    move-object v4, v3

    .line 51
    :cond_0
    monitor-exit v0

    .line 52
    check-cast v4, Laddg;

    .line 53
    .line 54
    if-eqz v4, :cond_1

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :catchall_0
    move-exception p0

    .line 58
    monitor-exit v0

    .line 59
    throw p0

    .line 60
    :cond_1
    return-void
.end method

.method private final x(Ljava/lang/Runnable;)Z
    .locals 7

    .line 1
    :goto_0
    iget-object v0, p0, Laddi;->e:Ladbg;

    .line 2
    .line 3
    iget-object v1, v0, Ladbg;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-virtual {p0}, Laddi;->u()Z

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    const/4 v3, 0x0

    .line 10
    if-nez v2, :cond_5

    .line 11
    .line 12
    invoke-static {v1}, Lacyo;->aO(Ljava/lang/Object;)I

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    const/4 v4, -0x1

    .line 17
    const/4 v5, 0x0

    .line 18
    const/4 v6, 0x1

    .line 19
    if-eq v2, v4, :cond_3

    .line 20
    .line 21
    if-eqz v2, :cond_1

    .line 22
    .line 23
    sget-object v2, Laddj;->b:Ladme;

    .line 24
    .line 25
    if-eq v1, v2, :cond_5

    .line 26
    .line 27
    new-instance v2, Ladlx;

    .line 28
    .line 29
    const/16 v3, 0x8

    .line 30
    .line 31
    invoke-direct {v2, v3, v6}, Ladlx;-><init>(IZ)V

    .line 32
    .line 33
    .line 34
    if-nez v1, :cond_0

    .line 35
    .line 36
    const-string v1, "null cannot be cast to non-null type java.lang.Runnable"

    .line 37
    .line 38
    invoke-static {v1}, Lacyo;->h(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    move-object v1, v5

    .line 42
    :cond_0
    move-object v3, v1

    .line 43
    check-cast v3, Ljava/lang/Runnable;

    .line 44
    .line 45
    invoke-virtual {v2, v3}, Ladlx;->a(Ljava/lang/Object;)I

    .line 46
    .line 47
    .line 48
    invoke-virtual {v2, p1}, Ladlx;->a(Ljava/lang/Object;)I

    .line 49
    .line 50
    .line 51
    invoke-virtual {v0, v1, v2}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    if-eqz v0, :cond_6

    .line 56
    .line 57
    goto :goto_1

    .line 58
    :cond_1
    if-nez v1, :cond_2

    .line 59
    .line 60
    const-string v1, "null cannot be cast to non-null type kotlinx.coroutines.internal.LockFreeTaskQueueCore<java.lang.Runnable>"

    .line 61
    .line 62
    invoke-static {v1}, Lacyo;->h(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    move-object v1, v5

    .line 66
    :cond_2
    move-object v2, v1

    .line 67
    check-cast v2, Ladlx;

    .line 68
    .line 69
    invoke-virtual {v2, p1}, Ladlx;->a(Ljava/lang/Object;)I

    .line 70
    .line 71
    .line 72
    move-result v4

    .line 73
    if-eqz v4, :cond_4

    .line 74
    .line 75
    if-ne v4, v6, :cond_5

    .line 76
    .line 77
    invoke-virtual {v2}, Ladlx;->c()Ladlx;

    .line 78
    .line 79
    .line 80
    move-result-object v2

    .line 81
    invoke-virtual {v0, v1, v2}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 82
    .line 83
    .line 84
    goto :goto_2

    .line 85
    :cond_3
    invoke-virtual {v0, v5, p1}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 86
    .line 87
    .line 88
    move-result v0

    .line 89
    if-eqz v0, :cond_6

    .line 90
    .line 91
    :cond_4
    :goto_1
    move v3, v6

    .line 92
    :cond_5
    return v3

    .line 93
    :cond_6
    :goto_2
    goto :goto_0
.end method


# virtual methods
.method public final a(Lacwc;Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p2}, Laddi;->g(Ljava/lang/Runnable;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public bridge f(JLjava/lang/Runnable;Lacwc;)Ladcz;
    .locals 0

    .line 1
    sget-object p0, Ladcn;->a:Ladcq;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2, p3, p4}, Ladcq;->f(JLjava/lang/Runnable;Lacwc;)Ladcz;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public g(Ljava/lang/Runnable;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Laddi;->w()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0, p1}, Laddi;->x(Ljava/lang/Runnable;)Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Laddd;->r()V

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    sget-object p0, Ladcm;->a:Ladcm;

    .line 15
    .line 16
    invoke-virtual {p0, p1}, Laddi;->g(Ljava/lang/Runnable;)V

    .line 17
    .line 18
    .line 19
    :goto_0
    return-void
.end method

.method public i()V
    .locals 6

    .line 1
    sget-object v0, Ladfd;->a:Ljava/lang/ThreadLocal;

    .line 2
    .line 3
    sget-object v0, Ladfd;->a:Ljava/lang/ThreadLocal;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-virtual {v0, v1}, Ljava/lang/ThreadLocal;->set(Ljava/lang/Object;)V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Laddi;->a:Ladbd;

    .line 10
    .line 11
    const/4 v2, 0x1

    .line 12
    iput v2, v0, Ladbd;->b:I

    .line 13
    .line 14
    sget-boolean v0, Ladck;->a:Z

    .line 15
    .line 16
    :goto_0
    iget-object v0, p0, Laddi;->e:Ladbg;

    .line 17
    .line 18
    iget-object v3, v0, Ladbg;->a:Ljava/lang/Object;

    .line 19
    .line 20
    invoke-static {v3}, Lacyo;->aO(Ljava/lang/Object;)I

    .line 21
    .line 22
    .line 23
    move-result v4

    .line 24
    const/4 v5, -0x1

    .line 25
    if-eq v4, v5, :cond_2

    .line 26
    .line 27
    if-eqz v4, :cond_1

    .line 28
    .line 29
    sget-object v4, Laddj;->b:Ladme;

    .line 30
    .line 31
    if-eq v3, v4, :cond_3

    .line 32
    .line 33
    new-instance v4, Ladlx;

    .line 34
    .line 35
    const/16 v5, 0x8

    .line 36
    .line 37
    invoke-direct {v4, v5, v2}, Ladlx;-><init>(IZ)V

    .line 38
    .line 39
    .line 40
    if-nez v3, :cond_0

    .line 41
    .line 42
    const-string v5, "null cannot be cast to non-null type java.lang.Runnable"

    .line 43
    .line 44
    invoke-static {v5}, Lacyo;->h(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    :cond_0
    move-object v5, v3

    .line 48
    check-cast v5, Ljava/lang/Runnable;

    .line 49
    .line 50
    invoke-virtual {v4, v5}, Ladlx;->a(Ljava/lang/Object;)I

    .line 51
    .line 52
    .line 53
    invoke-virtual {v0, v3, v4}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    if-eqz v0, :cond_7

    .line 58
    .line 59
    goto :goto_1

    .line 60
    :cond_1
    check-cast v3, Ladlx;

    .line 61
    .line 62
    invoke-virtual {v3}, Ladlx;->d()Z

    .line 63
    .line 64
    .line 65
    goto :goto_1

    .line 66
    :cond_2
    sget-object v3, Laddj;->b:Ladme;

    .line 67
    .line 68
    invoke-virtual {v0, v1, v3}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 69
    .line 70
    .line 71
    move-result v0

    .line 72
    if-eqz v0, :cond_7

    .line 73
    .line 74
    :cond_3
    :goto_1
    invoke-virtual {p0}, Laddd;->k()J

    .line 75
    .line 76
    .line 77
    move-result-wide v2

    .line 78
    const-wide/16 v4, 0x0

    .line 79
    .line 80
    cmp-long v0, v2, v4

    .line 81
    .line 82
    if-lez v0, :cond_6

    .line 83
    .line 84
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 85
    .line 86
    .line 87
    move-result-wide v2

    .line 88
    :goto_2
    iget-object v0, p0, Laddi;->f:Ladbg;

    .line 89
    .line 90
    iget-object v0, v0, Ladbg;->a:Ljava/lang/Object;

    .line 91
    .line 92
    check-cast v0, Laddh;

    .line 93
    .line 94
    if-eqz v0, :cond_5

    .line 95
    .line 96
    monitor-enter v0

    .line 97
    :try_start_0
    invoke-virtual {v0}, Ladmj;->a()I

    .line 98
    .line 99
    .line 100
    move-result v4

    .line 101
    if-lez v4, :cond_4

    .line 102
    .line 103
    const/4 v4, 0x0

    .line 104
    invoke-virtual {v0, v4}, Ladmj;->d(I)Ladmk;

    .line 105
    .line 106
    .line 107
    move-result-object v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 108
    goto :goto_3

    .line 109
    :cond_4
    move-object v4, v1

    .line 110
    :goto_3
    monitor-exit v0

    .line 111
    check-cast v4, Laddg;

    .line 112
    .line 113
    if-eqz v4, :cond_5

    .line 114
    .line 115
    invoke-virtual {p0, v2, v3, v4}, Laddd;->h(JLaddg;)V

    .line 116
    .line 117
    .line 118
    goto :goto_2

    .line 119
    :catchall_0
    move-exception p0

    .line 120
    monitor-exit v0

    .line 121
    throw p0

    .line 122
    :cond_5
    return-void

    .line 123
    :cond_6
    goto :goto_1

    .line 124
    :cond_7
    goto :goto_0
.end method

.method public final j(JLadbr;)V
    .locals 3

    .line 1
    invoke-static {p1, p2}, Laddj;->a(J)J

    .line 2
    .line 3
    .line 4
    move-result-wide p1

    .line 5
    const-wide v0, 0x3fffffffffffffffL    # 1.9999999999999998

    .line 6
    .line 7
    .line 8
    .line 9
    .line 10
    cmp-long v0, p1, v0

    .line 11
    .line 12
    if-gez v0, :cond_0

    .line 13
    .line 14
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 15
    .line 16
    .line 17
    move-result-wide v0

    .line 18
    add-long/2addr p1, v0

    .line 19
    new-instance v2, Ladde;

    .line 20
    .line 21
    invoke-direct {v2, p0, p1, p2, p3}, Ladde;-><init>(Laddi;JLadbr;)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {p0, v0, v1, v2}, Laddi;->t(JLaddg;)V

    .line 25
    .line 26
    .line 27
    new-instance p0, Ladda;

    .line 28
    .line 29
    const/4 p1, 0x0

    .line 30
    invoke-direct {p0, v2, p1}, Ladda;-><init>(Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    check-cast p3, Ladbs;

    .line 34
    .line 35
    invoke-virtual {p3, p0}, Ladbs;->B(Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    :cond_0
    return-void
.end method

.method public final k()J
    .locals 8

    .line 1
    invoke-virtual {p0}, Laddd;->q()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const-wide/16 v1, 0x0

    .line 6
    .line 7
    if-nez v0, :cond_c

    .line 8
    .line 9
    invoke-direct {p0}, Laddi;->w()V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Laddi;->e:Ladbg;

    .line 13
    .line 14
    :goto_0
    iget-object v3, v0, Ladbg;->a:Ljava/lang/Object;

    .line 15
    .line 16
    invoke-static {v3}, Lacyo;->aO(Ljava/lang/Object;)I

    .line 17
    .line 18
    .line 19
    move-result v4

    .line 20
    const/4 v5, -0x1

    .line 21
    const/4 v6, 0x0

    .line 22
    if-eq v4, v5, :cond_5

    .line 23
    .line 24
    if-eqz v4, :cond_1

    .line 25
    .line 26
    sget-object v4, Laddj;->b:Ladme;

    .line 27
    .line 28
    if-eq v3, v4, :cond_5

    .line 29
    .line 30
    invoke-virtual {v0, v3, v6}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    move-result v4

    .line 34
    if-eqz v4, :cond_4

    .line 35
    .line 36
    if-nez v3, :cond_0

    .line 37
    .line 38
    const-string v3, "null cannot be cast to non-null type java.lang.Runnable"

    .line 39
    .line 40
    invoke-static {v3}, Lacyo;->h(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    move-object v3, v6

    .line 44
    :cond_0
    move-object v6, v3

    .line 45
    check-cast v6, Ljava/lang/Runnable;

    .line 46
    .line 47
    goto :goto_1

    .line 48
    :cond_1
    if-nez v3, :cond_2

    .line 49
    .line 50
    const-string v3, "null cannot be cast to non-null type kotlinx.coroutines.internal.LockFreeTaskQueueCore<java.lang.Runnable>"

    .line 51
    .line 52
    invoke-static {v3}, Lacyo;->h(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    move-object v3, v6

    .line 56
    :cond_2
    move-object v4, v3

    .line 57
    check-cast v4, Ladlx;

    .line 58
    .line 59
    invoke-virtual {v4}, Ladlx;->b()Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v5

    .line 63
    sget-object v6, Ladlx;->a:Ladme;

    .line 64
    .line 65
    if-eq v5, v6, :cond_3

    .line 66
    .line 67
    move-object v6, v5

    .line 68
    check-cast v6, Ljava/lang/Runnable;

    .line 69
    .line 70
    goto :goto_1

    .line 71
    :cond_3
    invoke-virtual {v4}, Ladlx;->c()Ladlx;

    .line 72
    .line 73
    .line 74
    move-result-object v4

    .line 75
    invoke-virtual {v0, v3, v4}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    :cond_4
    goto :goto_0

    .line 79
    :cond_5
    :goto_1
    if-nez v6, :cond_b

    .line 80
    .line 81
    iget-object v3, p0, Laddd;->d:Lacul;

    .line 82
    .line 83
    const-wide v4, 0x7fffffffffffffffL

    .line 84
    .line 85
    .line 86
    .line 87
    .line 88
    if-eqz v3, :cond_6

    .line 89
    .line 90
    invoke-virtual {v3}, Lacul;->isEmpty()Z

    .line 91
    .line 92
    .line 93
    move-result v3

    .line 94
    if-eqz v3, :cond_7

    .line 95
    .line 96
    :cond_6
    move-wide v6, v4

    .line 97
    goto :goto_2

    .line 98
    :cond_7
    move-wide v6, v1

    .line 99
    :goto_2
    cmp-long v3, v6, v1

    .line 100
    .line 101
    if-eqz v3, :cond_c

    .line 102
    .line 103
    iget-object v0, v0, Ladbg;->a:Ljava/lang/Object;

    .line 104
    .line 105
    if-eqz v0, :cond_9

    .line 106
    .line 107
    instance-of v3, v0, Ladlx;

    .line 108
    .line 109
    if-eqz v3, :cond_8

    .line 110
    .line 111
    check-cast v0, Ladlx;

    .line 112
    .line 113
    invoke-virtual {v0}, Ladlx;->e()Z

    .line 114
    .line 115
    .line 116
    move-result v0

    .line 117
    if-nez v0, :cond_9

    .line 118
    .line 119
    goto :goto_4

    .line 120
    :cond_8
    sget-object p0, Laddj;->b:Ladme;

    .line 121
    .line 122
    if-ne v0, p0, :cond_c

    .line 123
    .line 124
    goto :goto_3

    .line 125
    :cond_9
    iget-object p0, p0, Laddi;->f:Ladbg;

    .line 126
    .line 127
    iget-object p0, p0, Ladbg;->a:Ljava/lang/Object;

    .line 128
    .line 129
    check-cast p0, Laddh;

    .line 130
    .line 131
    if-eqz p0, :cond_a

    .line 132
    .line 133
    invoke-virtual {p0}, Ladmj;->c()Ladmk;

    .line 134
    .line 135
    .line 136
    move-result-object p0

    .line 137
    check-cast p0, Laddg;

    .line 138
    .line 139
    if-eqz p0, :cond_a

    .line 140
    .line 141
    iget-wide v3, p0, Laddg;->b:J

    .line 142
    .line 143
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 144
    .line 145
    .line 146
    move-result-wide v5

    .line 147
    sub-long/2addr v3, v5

    .line 148
    cmp-long p0, v3, v1

    .line 149
    .line 150
    if-ltz p0, :cond_c

    .line 151
    .line 152
    move-wide v1, v3

    .line 153
    goto :goto_4

    .line 154
    :cond_a
    :goto_3
    move-wide v1, v4

    .line 155
    goto :goto_4

    .line 156
    :cond_b
    invoke-interface {v6}, Ljava/lang/Runnable;->run()V

    .line 157
    .line 158
    .line 159
    :cond_c
    :goto_4
    return-wide v1
.end method

.method protected final s(JLjava/lang/Runnable;)Ladcz;
    .locals 3

    .line 1
    invoke-static {p1, p2}, Laddj;->a(J)J

    .line 2
    .line 3
    .line 4
    move-result-wide p1

    .line 5
    const-wide v0, 0x3fffffffffffffffL    # 1.9999999999999998

    .line 6
    .line 7
    .line 8
    .line 9
    .line 10
    cmp-long v0, p1, v0

    .line 11
    .line 12
    if-gez v0, :cond_0

    .line 13
    .line 14
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 15
    .line 16
    .line 17
    move-result-wide v0

    .line 18
    add-long/2addr p1, v0

    .line 19
    new-instance v2, Laddf;

    .line 20
    .line 21
    invoke-direct {v2, p1, p2, p3}, Laddf;-><init>(JLjava/lang/Runnable;)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {p0, v0, v1, v2}, Laddi;->t(JLaddg;)V

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    sget-object v2, Ladem;->a:Ladem;

    .line 29
    .line 30
    :goto_0
    return-object v2
.end method

.method public final t(JLaddg;)V
    .locals 10

    .line 1
    invoke-virtual {p0}, Laddi;->u()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_2

    .line 6
    .line 7
    iget-object v0, p0, Laddi;->f:Ladbg;

    .line 8
    .line 9
    iget-object v1, v0, Ladbg;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast v1, Laddh;

    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    if-nez v1, :cond_1

    .line 15
    .line 16
    new-instance v1, Laddh;

    .line 17
    .line 18
    invoke-direct {v1, p1, p2}, Laddh;-><init>(J)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {v0, v2, v1}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    iget-object v1, v0, Ladbg;->a:Ljava/lang/Object;

    .line 25
    .line 26
    if-nez v1, :cond_0

    .line 27
    .line 28
    invoke-static {}, Lacyo;->g()V

    .line 29
    .line 30
    .line 31
    :cond_0
    check-cast v1, Laddh;

    .line 32
    .line 33
    :cond_1
    monitor-enter p3

    .line 34
    :try_start_0
    iget-object v3, p3, Laddg;->_heap:Ljava/lang/Object;

    .line 35
    .line 36
    sget-object v4, Laddj;->a:Ladme;

    .line 37
    .line 38
    if-eq v3, v4, :cond_b

    .line 39
    .line 40
    monitor-enter v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 41
    :try_start_1
    invoke-virtual {v1}, Ladmj;->b()Ladmk;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    check-cast v3, Laddg;

    .line 46
    .line 47
    invoke-virtual {p0}, Laddi;->u()Z

    .line 48
    .line 49
    .line 50
    move-result v4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 51
    if-eqz v4, :cond_3

    .line 52
    .line 53
    :try_start_2
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 54
    monitor-exit p3

    .line 55
    :cond_2
    invoke-virtual {p0, p1, p2, p3}, Laddd;->h(JLaddg;)V

    .line 56
    .line 57
    .line 58
    goto :goto_2

    .line 59
    :cond_3
    const-wide/16 v4, 0x0

    .line 60
    .line 61
    if-nez v3, :cond_4

    .line 62
    .line 63
    :try_start_3
    iput-wide p1, v1, Laddh;->a:J

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_4
    iget-wide v6, v3, Laddg;->b:J

    .line 67
    .line 68
    sub-long v8, v6, p1

    .line 69
    .line 70
    cmp-long v3, v8, v4

    .line 71
    .line 72
    if-gez v3, :cond_5

    .line 73
    .line 74
    move-wide p1, v6

    .line 75
    :cond_5
    iget-wide v6, v1, Laddh;->a:J

    .line 76
    .line 77
    sub-long v8, p1, v6

    .line 78
    .line 79
    cmp-long v3, v8, v4

    .line 80
    .line 81
    if-lez v3, :cond_6

    .line 82
    .line 83
    iput-wide p1, v1, Laddh;->a:J

    .line 84
    .line 85
    goto :goto_0

    .line 86
    :cond_6
    move-wide p1, v6

    .line 87
    :goto_0
    iget-wide v6, p3, Laddg;->b:J

    .line 88
    .line 89
    sub-long/2addr v6, p1

    .line 90
    cmp-long v3, v6, v4

    .line 91
    .line 92
    if-gez v3, :cond_7

    .line 93
    .line 94
    iput-wide p1, p3, Laddg;->b:J

    .line 95
    .line 96
    :cond_7
    sget-boolean p1, Ladck;->a:Z

    .line 97
    .line 98
    invoke-interface {p3, v1}, Ladmk;->d(Ladmj;)V

    .line 99
    .line 100
    .line 101
    iget-object p1, v1, Ladmj;->b:[Ladmk;

    .line 102
    .line 103
    if-nez p1, :cond_8

    .line 104
    .line 105
    const/4 p1, 0x4

    .line 106
    new-array p1, p1, [Ladmk;

    .line 107
    .line 108
    iput-object p1, v1, Ladmj;->b:[Ladmk;

    .line 109
    .line 110
    goto :goto_1

    .line 111
    :cond_8
    invoke-virtual {v1}, Ladmj;->a()I

    .line 112
    .line 113
    .line 114
    move-result p2

    .line 115
    array-length v3, p1

    .line 116
    if-lt p2, v3, :cond_9

    .line 117
    .line 118
    invoke-virtual {v1}, Ladmj;->a()I

    .line 119
    .line 120
    .line 121
    move-result p2

    .line 122
    shl-int/lit8 p2, p2, 0x1

    .line 123
    .line 124
    invoke-static {p1, p2}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object p1

    .line 128
    const-string p2, "copyOf(...)"

    .line 129
    .line 130
    invoke-static {p1, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 131
    .line 132
    .line 133
    check-cast p1, [Ladmk;

    .line 134
    .line 135
    iput-object p1, v1, Ladmj;->b:[Ladmk;

    .line 136
    .line 137
    :cond_9
    :goto_1
    invoke-virtual {v1}, Ladmj;->a()I

    .line 138
    .line 139
    .line 140
    move-result p2

    .line 141
    add-int/lit8 v3, p2, 0x1

    .line 142
    .line 143
    invoke-virtual {v1, v3}, Ladmj;->e(I)V

    .line 144
    .line 145
    .line 146
    aput-object p3, p1, p2

    .line 147
    .line 148
    invoke-interface {p3, p2}, Ladmk;->e(I)V

    .line 149
    .line 150
    .line 151
    invoke-virtual {v1, p2}, Ladmj;->f(I)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 152
    .line 153
    .line 154
    :try_start_4
    monitor-exit v1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 155
    monitor-exit p3

    .line 156
    iget-object p1, v0, Ladbg;->a:Ljava/lang/Object;

    .line 157
    .line 158
    check-cast p1, Laddh;

    .line 159
    .line 160
    if-eqz p1, :cond_a

    .line 161
    .line 162
    invoke-virtual {p1}, Ladmj;->c()Ladmk;

    .line 163
    .line 164
    .line 165
    move-result-object p1

    .line 166
    move-object v2, p1

    .line 167
    check-cast v2, Laddg;

    .line 168
    .line 169
    :cond_a
    if-ne v2, p3, :cond_c

    .line 170
    .line 171
    invoke-virtual {p0}, Laddd;->r()V

    .line 172
    .line 173
    .line 174
    goto :goto_2

    .line 175
    :catchall_0
    move-exception p0

    .line 176
    :try_start_5
    monitor-exit v1

    .line 177
    throw p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 178
    :cond_b
    monitor-exit p3

    .line 179
    :cond_c
    :goto_2
    return-void

    .line 180
    :catchall_1
    move-exception p0

    .line 181
    monitor-exit p3

    .line 182
    throw p0
.end method

.method public final u()Z
    .locals 0

    .line 1
    iget-object p0, p0, Laddi;->a:Ladbd;

    .line 2
    .line 3
    invoke-virtual {p0}, Ladbd;->a()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method protected final v()Z
    .locals 4

    .line 1
    invoke-virtual {p0}, Laddd;->p()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_3

    .line 7
    .line 8
    iget-object v0, p0, Laddi;->f:Ladbg;

    .line 9
    .line 10
    iget-object v0, v0, Ladbg;->a:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast v0, Laddh;

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    invoke-virtual {v0}, Ladmj;->g()Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-eqz v0, :cond_3

    .line 21
    .line 22
    :cond_0
    iget-object p0, p0, Laddi;->e:Ladbg;

    .line 23
    .line 24
    iget-object p0, p0, Ladbg;->a:Ljava/lang/Object;

    .line 25
    .line 26
    invoke-static {p0}, Lacyo;->aO(Ljava/lang/Object;)I

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    const/4 v2, -0x1

    .line 31
    const/4 v3, 0x1

    .line 32
    if-eq v0, v2, :cond_2

    .line 33
    .line 34
    if-eqz v0, :cond_1

    .line 35
    .line 36
    sget-object v0, Laddj;->b:Ladme;

    .line 37
    .line 38
    if-eq p0, v0, :cond_2

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    check-cast p0, Ladlx;

    .line 42
    .line 43
    invoke-virtual {p0}, Ladlx;->e()Z

    .line 44
    .line 45
    .line 46
    move-result v1

    .line 47
    goto :goto_0

    .line 48
    :cond_2
    move v1, v3

    .line 49
    :cond_3
    :goto_0
    return v1
.end method
