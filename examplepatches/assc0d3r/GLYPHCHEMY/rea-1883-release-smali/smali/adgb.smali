.class public Ladgb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladgf;


# instance fields
.field public final a:Lacxs;

.field public final b:Ladbf;

.field public final c:Ladbf;

.field public final d:Ladbg;

.field public final e:Ladbg;

.field private final g:I

.field private final h:Ladbf;

.field private final i:Ladbf;

.field private final j:Ladbg;

.field private final k:Lacxx;

.field private final l:Ladbg;

.field private final m:Ladbg;


# direct methods
.method public constructor <init>(ILacxs;)V
    .locals 7

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Ladgb;->g:I

    .line 5
    .line 6
    iput-object p2, p0, Ladgb;->a:Lacxs;

    .line 7
    .line 8
    if-ltz p1, :cond_4

    .line 9
    .line 10
    sget-object v0, Ladbh;->a:Ladbh;

    .line 11
    .line 12
    new-instance v1, Ladbf;

    .line 13
    .line 14
    const-wide/16 v2, 0x0

    .line 15
    .line 16
    invoke-direct {v1, v2, v3, v0}, Ladbf;-><init>(JLacyz;)V

    .line 17
    .line 18
    .line 19
    iput-object v1, p0, Ladgb;->b:Ladbf;

    .line 20
    .line 21
    new-instance v1, Ladbf;

    .line 22
    .line 23
    invoke-direct {v1, v2, v3, v0}, Ladbf;-><init>(JLacyz;)V

    .line 24
    .line 25
    .line 26
    iput-object v1, p0, Ladgb;->c:Ladbf;

    .line 27
    .line 28
    sget-object v1, Ladgd;->a:Ladgk;

    .line 29
    .line 30
    if-eqz p1, :cond_1

    .line 31
    .line 32
    const v1, 0x7fffffff

    .line 33
    .line 34
    .line 35
    if-eq p1, v1, :cond_0

    .line 36
    .line 37
    int-to-long v2, p1

    .line 38
    goto :goto_0

    .line 39
    :cond_0
    const-wide v2, 0x7fffffffffffffffL

    .line 40
    .line 41
    .line 42
    .line 43
    .line 44
    :cond_1
    :goto_0
    new-instance p1, Ladbf;

    .line 45
    .line 46
    invoke-direct {p1, v2, v3, v0}, Ladbf;-><init>(JLacyz;)V

    .line 47
    .line 48
    .line 49
    iput-object p1, p0, Ladgb;->h:Ladbf;

    .line 50
    .line 51
    invoke-direct {p0}, Ladgb;->D()J

    .line 52
    .line 53
    .line 54
    move-result-wide v1

    .line 55
    new-instance p1, Ladbf;

    .line 56
    .line 57
    invoke-direct {p1, v1, v2, v0}, Ladbf;-><init>(JLacyz;)V

    .line 58
    .line 59
    .line 60
    iput-object p1, p0, Ladgb;->i:Ladbf;

    .line 61
    .line 62
    new-instance v1, Ladgk;

    .line 63
    .line 64
    const/4 v4, 0x0

    .line 65
    const/4 v6, 0x3

    .line 66
    const-wide/16 v2, 0x0

    .line 67
    .line 68
    move-object v5, p0

    .line 69
    invoke-direct/range {v1 .. v6}, Ladgk;-><init>(JLadgk;Ladgb;I)V

    .line 70
    .line 71
    .line 72
    new-instance p0, Ladbg;

    .line 73
    .line 74
    invoke-direct {p0, v1, v0}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 75
    .line 76
    .line 77
    iput-object p0, v5, Ladgb;->d:Ladbg;

    .line 78
    .line 79
    new-instance p0, Ladbg;

    .line 80
    .line 81
    invoke-direct {p0, v1, v0}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 82
    .line 83
    .line 84
    iput-object p0, v5, Ladgb;->e:Ladbg;

    .line 85
    .line 86
    invoke-direct {v5}, Ladgb;->M()Z

    .line 87
    .line 88
    .line 89
    move-result p0

    .line 90
    if-eqz p0, :cond_2

    .line 91
    .line 92
    sget-object v1, Ladgd;->a:Ladgk;

    .line 93
    .line 94
    if-nez v1, :cond_2

    .line 95
    .line 96
    const-string p0, "null cannot be cast to non-null type kotlinx.coroutines.channels.ChannelSegment<E of kotlinx.coroutines.channels.BufferedChannel>"

    .line 97
    .line 98
    invoke-static {p0}, Lacyo;->h(Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    :cond_2
    new-instance p0, Ladbg;

    .line 102
    .line 103
    invoke-direct {p0, v1, v0}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 104
    .line 105
    .line 106
    iput-object p0, v5, Ladgb;->j:Ladbg;

    .line 107
    .line 108
    const/4 p0, 0x0

    .line 109
    if-eqz p2, :cond_3

    .line 110
    .line 111
    new-instance p1, Lrmh;

    .line 112
    .line 113
    const/4 p2, 0x2

    .line 114
    invoke-direct {p1, v5, p2}, Lrmh;-><init>(Ljava/lang/Object;I)V

    .line 115
    .line 116
    .line 117
    goto :goto_1

    .line 118
    :cond_3
    move-object p1, p0

    .line 119
    :goto_1
    iput-object p1, v5, Ladgb;->k:Lacxx;

    .line 120
    .line 121
    sget-object p1, Ladgd;->s:Ladme;

    .line 122
    .line 123
    new-instance p2, Ladbg;

    .line 124
    .line 125
    invoke-direct {p2, p1, v0}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 126
    .line 127
    .line 128
    iput-object p2, v5, Ladgb;->l:Ladbg;

    .line 129
    .line 130
    new-instance p1, Ladbg;

    .line 131
    .line 132
    invoke-direct {p1, p0, v0}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 133
    .line 134
    .line 135
    iput-object p1, v5, Ladgb;->m:Ladbg;

    .line 136
    .line 137
    return-void

    .line 138
    :cond_4
    const-string p0, "Invalid channel capacity: "

    .line 139
    .line 140
    const-string p2, ", should be >=0"

    .line 141
    .line 142
    invoke-static {p1, p0, p2}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 147
    .line 148
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 149
    .line 150
    .line 151
    throw p1
.end method

.method private final C(Ladgk;ILjava/lang/Object;JLjava/lang/Object;Z)I
    .locals 6

    .line 1
    :goto_0
    invoke-virtual {p1, p2}, Ladgk;->d(I)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x4

    .line 6
    const/4 v2, 0x0

    .line 7
    const/4 v3, 0x1

    .line 8
    const/4 v4, 0x0

    .line 9
    if-nez v0, :cond_3

    .line 10
    .line 11
    invoke-direct {p0, p4, p5}, Ladgb;->L(J)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    if-nez p7, :cond_2

    .line 18
    .line 19
    sget-object v0, Ladgd;->d:Ladme;

    .line 20
    .line 21
    invoke-virtual {p1, p2, v4, v0}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-eqz v0, :cond_4

    .line 26
    .line 27
    goto :goto_1

    .line 28
    :cond_0
    if-nez p7, :cond_2

    .line 29
    .line 30
    if-nez p6, :cond_1

    .line 31
    .line 32
    const/4 v1, 0x3

    .line 33
    goto :goto_3

    .line 34
    :cond_1
    invoke-virtual {p1, p2, v4, p6}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    if-eqz v0, :cond_4

    .line 39
    .line 40
    const/4 v1, 0x2

    .line 41
    goto :goto_3

    .line 42
    :cond_2
    sget-object v0, Ladgd;->j:Ladme;

    .line 43
    .line 44
    invoke-virtual {p1, p2, v4, v0}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    if-eqz v0, :cond_4

    .line 49
    .line 50
    invoke-virtual {p1, p2, v2}, Ladgk;->g(IZ)V

    .line 51
    .line 52
    .line 53
    goto :goto_3

    .line 54
    :cond_3
    sget-object v5, Ladgd;->e:Ladme;

    .line 55
    .line 56
    if-ne v0, v5, :cond_5

    .line 57
    .line 58
    sget-object v1, Ladgd;->d:Ladme;

    .line 59
    .line 60
    invoke-virtual {p1, p2, v0, v1}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    if-eqz v0, :cond_4

    .line 65
    .line 66
    :goto_1
    move v1, v3

    .line 67
    goto :goto_3

    .line 68
    :cond_4
    goto :goto_0

    .line 69
    :cond_5
    sget-object p4, Ladgd;->k:Ladme;

    .line 70
    .line 71
    const/4 p5, 0x5

    .line 72
    if-eq v0, p4, :cond_a

    .line 73
    .line 74
    sget-object p6, Ladgd;->h:Ladme;

    .line 75
    .line 76
    if-eq v0, p6, :cond_9

    .line 77
    .line 78
    sget-object p6, Ladgd;->l:Ladme;

    .line 79
    .line 80
    if-ne v0, p6, :cond_6

    .line 81
    .line 82
    invoke-virtual {p1, p2, v4}, Ladgk;->h(ILjava/lang/Object;)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {p0}, Ladgb;->y()Z

    .line 86
    .line 87
    .line 88
    goto :goto_3

    .line 89
    :cond_6
    sget-boolean p6, Ladck;->a:Z

    .line 90
    .line 91
    invoke-virtual {p1, p2, v4}, Ladgk;->h(ILjava/lang/Object;)V

    .line 92
    .line 93
    .line 94
    instance-of p6, v0, Ladgt;

    .line 95
    .line 96
    if-eqz p6, :cond_7

    .line 97
    .line 98
    check-cast v0, Ladgt;

    .line 99
    .line 100
    iget-object v0, v0, Ladgt;->a:Ladfk;

    .line 101
    .line 102
    :cond_7
    invoke-direct {p0, v0, p3}, Ladgb;->N(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 103
    .line 104
    .line 105
    move-result p0

    .line 106
    if-eqz p0, :cond_8

    .line 107
    .line 108
    sget-object p0, Ladgd;->i:Ladme;

    .line 109
    .line 110
    invoke-virtual {p1, p2, p0}, Ladgk;->i(ILjava/lang/Object;)V

    .line 111
    .line 112
    .line 113
    move v1, v2

    .line 114
    goto :goto_3

    .line 115
    :cond_8
    invoke-virtual {p1, p2, p4}, Ladgk;->b(ILjava/lang/Object;)Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    if-eq p0, p4, :cond_b

    .line 120
    .line 121
    invoke-virtual {p1, p2, v3}, Ladgk;->g(IZ)V

    .line 122
    .line 123
    .line 124
    goto :goto_2

    .line 125
    :cond_9
    invoke-virtual {p1, p2, v4}, Ladgk;->h(ILjava/lang/Object;)V

    .line 126
    .line 127
    .line 128
    goto :goto_2

    .line 129
    :cond_a
    invoke-virtual {p1, p2, v4}, Ladgk;->h(ILjava/lang/Object;)V

    .line 130
    .line 131
    .line 132
    :cond_b
    :goto_2
    move v1, p5

    .line 133
    :goto_3
    return v1
.end method

.method private final D()J
    .locals 2

    .line 1
    iget-object p0, p0, Ladgb;->h:Ladbf;

    .line 2
    .line 3
    iget-wide v0, p0, Ladbf;->b:J

    .line 4
    .line 5
    return-wide v0
.end method

.method private final E(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;
    .locals 3

    .line 1
    new-instance v0, Ladbs;

    .line 2
    .line 3
    invoke-static {p2}, Lzws;->D(Lacvx;)Lacvx;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const/4 v2, 0x1

    .line 8
    invoke-direct {v0, v1, v2}, Ladbs;-><init>(Lacvx;I)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0}, Ladbs;->A()V

    .line 12
    .line 13
    .line 14
    iget-object v1, p0, Ladgb;->a:Lacxs;

    .line 15
    .line 16
    if-eqz v1, :cond_1

    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    invoke-static {v1, p1, v2}, Lzzd;->b(Lacxs;Ljava/lang/Object;Ladmm;)Ladmm;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    if-eqz p1, :cond_1

    .line 24
    .line 25
    invoke-virtual {p0}, Ladgb;->n()Ljava/lang/Throwable;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    invoke-static {p1, p0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 30
    .line 31
    .line 32
    sget-boolean p0, Ladck;->b:Z

    .line 33
    .line 34
    if-eqz p0, :cond_0

    .line 35
    .line 36
    invoke-static {p1, v0}, Ladmd;->a(Ljava/lang/Throwable;Lacwp;)Ljava/lang/Throwable;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    :cond_0
    invoke-static {p1}, Lacsp;->O(Ljava/lang/Throwable;)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    invoke-interface {v0, p0}, Lacvx;->dp(Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_1
    invoke-virtual {p0}, Ladgb;->n()Ljava/lang/Throwable;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    sget-boolean p1, Ladck;->b:Z

    .line 53
    .line 54
    if-eqz p1, :cond_2

    .line 55
    .line 56
    invoke-static {p0, v0}, Ladmd;->a(Ljava/lang/Throwable;Lacwp;)Ljava/lang/Throwable;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    :cond_2
    invoke-static {p0}, Lacsp;->O(Ljava/lang/Throwable;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    invoke-interface {v0, p0}, Lacvx;->dp(Ljava/lang/Object;)V

    .line 65
    .line 66
    .line 67
    :goto_0
    invoke-virtual {v0}, Ladbs;->n()Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    sget-object p1, Lacwf;->a:Lacwf;

    .line 72
    .line 73
    if-ne p0, p1, :cond_3

    .line 74
    .line 75
    const-string p1, "frame"

    .line 76
    .line 77
    invoke-static {p2, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    goto :goto_1

    .line 81
    :cond_3
    sget-object p0, Lactx;->a:Lactx;

    .line 82
    .line 83
    :goto_1
    return-object p0
.end method

.method private final F(J)Ladgk;
    .locals 13

    .line 1
    iget-object v0, p0, Ladgb;->j:Ladbg;

    .line 2
    .line 3
    iget-object v0, v0, Ladbg;->a:Ljava/lang/Object;

    .line 4
    .line 5
    iget-object v1, p0, Ladgb;->d:Ladbg;

    .line 6
    .line 7
    iget-object v1, v1, Ladbg;->a:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast v1, Ladgk;

    .line 10
    .line 11
    iget-wide v2, v1, Ladgk;->b:J

    .line 12
    .line 13
    move-object v4, v0

    .line 14
    check-cast v4, Ladgk;

    .line 15
    .line 16
    iget-wide v4, v4, Ladgk;->b:J

    .line 17
    .line 18
    cmp-long v2, v2, v4

    .line 19
    .line 20
    if-lez v2, :cond_0

    .line 21
    .line 22
    move-object v0, v1

    .line 23
    :cond_0
    iget-object v1, p0, Ladgb;->e:Ladbg;

    .line 24
    .line 25
    iget-object v1, v1, Ladbg;->a:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast v1, Ladgk;

    .line 28
    .line 29
    iget-wide v2, v1, Ladgk;->b:J

    .line 30
    .line 31
    move-object v4, v0

    .line 32
    check-cast v4, Ladgk;

    .line 33
    .line 34
    iget-wide v4, v4, Ladgk;->b:J

    .line 35
    .line 36
    cmp-long v2, v2, v4

    .line 37
    .line 38
    if-lez v2, :cond_1

    .line 39
    .line 40
    move-object v0, v1

    .line 41
    :cond_1
    check-cast v0, Ladla;

    .line 42
    .line 43
    :goto_0
    invoke-virtual {v0}, Ladla;->l()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    sget-object v2, Ladkz;->a:Ladme;

    .line 48
    .line 49
    const/4 v3, 0x0

    .line 50
    if-eq v1, v2, :cond_2

    .line 51
    .line 52
    check-cast v1, Ladla;

    .line 53
    .line 54
    if-nez v1, :cond_12

    .line 55
    .line 56
    iget-object v1, v0, Ladla;->a:Ladbg;

    .line 57
    .line 58
    invoke-virtual {v1, v3, v2}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 59
    .line 60
    .line 61
    move-result v1

    .line 62
    if-eqz v1, :cond_13

    .line 63
    .line 64
    :cond_2
    check-cast v0, Ladgk;

    .line 65
    .line 66
    invoke-virtual {p0}, Ladgb;->z()Z

    .line 67
    .line 68
    .line 69
    move-result v1

    .line 70
    if-eqz v1, :cond_9

    .line 71
    .line 72
    move-object v1, v0

    .line 73
    :goto_1
    sget v2, Ladgd;->b:I

    .line 74
    .line 75
    add-int/lit8 v4, v2, -0x1

    .line 76
    .line 77
    :goto_2
    const-wide/16 v5, -0x1

    .line 78
    .line 79
    if-ltz v4, :cond_6

    .line 80
    .line 81
    iget-wide v7, v1, Ladgk;->b:J

    .line 82
    .line 83
    int-to-long v9, v2

    .line 84
    mul-long/2addr v7, v9

    .line 85
    invoke-virtual {p0}, Ladgb;->b()J

    .line 86
    .line 87
    .line 88
    move-result-wide v9

    .line 89
    int-to-long v11, v4

    .line 90
    add-long/2addr v7, v11

    .line 91
    cmp-long v9, v7, v9

    .line 92
    .line 93
    if-ltz v9, :cond_7

    .line 94
    .line 95
    :goto_3
    invoke-virtual {v1, v4}, Ladgk;->d(I)Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object v9

    .line 99
    if-eqz v9, :cond_3

    .line 100
    .line 101
    sget-object v10, Ladgd;->e:Ladme;

    .line 102
    .line 103
    if-eq v9, v10, :cond_3

    .line 104
    .line 105
    sget-object v10, Ladgd;->d:Ladme;

    .line 106
    .line 107
    if-ne v9, v10, :cond_4

    .line 108
    .line 109
    goto :goto_4

    .line 110
    :cond_3
    sget-object v10, Ladgd;->l:Ladme;

    .line 111
    .line 112
    invoke-virtual {v1, v4, v9, v10}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 113
    .line 114
    .line 115
    move-result v9

    .line 116
    if-eqz v9, :cond_5

    .line 117
    .line 118
    invoke-virtual {v1}, Ladla;->r()V

    .line 119
    .line 120
    .line 121
    :cond_4
    add-int/lit8 v4, v4, -0x1

    .line 122
    .line 123
    goto :goto_2

    .line 124
    :cond_5
    goto :goto_3

    .line 125
    :cond_6
    invoke-virtual {v1}, Ladla;->n()Ladla;

    .line 126
    .line 127
    .line 128
    move-result-object v1

    .line 129
    check-cast v1, Ladgk;

    .line 130
    .line 131
    if-nez v1, :cond_8

    .line 132
    .line 133
    :cond_7
    move-wide v7, v5

    .line 134
    :goto_4
    cmp-long v1, v7, v5

    .line 135
    .line 136
    if-eqz v1, :cond_9

    .line 137
    .line 138
    invoke-virtual {p0, v7, v8}, Ladgb;->q(J)V

    .line 139
    .line 140
    .line 141
    goto :goto_5

    .line 142
    :cond_8
    goto :goto_1

    .line 143
    :cond_9
    :goto_5
    move-object v1, v0

    .line 144
    :goto_6
    const/4 v2, 0x1

    .line 145
    if-eqz v1, :cond_f

    .line 146
    .line 147
    sget v4, Ladgd;->b:I

    .line 148
    .line 149
    add-int/lit8 v5, v4, -0x1

    .line 150
    .line 151
    :goto_7
    if-ltz v5, :cond_e

    .line 152
    .line 153
    iget-wide v6, v1, Ladgk;->b:J

    .line 154
    .line 155
    int-to-long v8, v4

    .line 156
    int-to-long v10, v5

    .line 157
    mul-long/2addr v6, v8

    .line 158
    add-long/2addr v6, v10

    .line 159
    cmp-long v6, v6, p1

    .line 160
    .line 161
    if-ltz v6, :cond_f

    .line 162
    .line 163
    :goto_8
    invoke-virtual {v1, v5}, Ladgk;->d(I)Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    move-result-object v6

    .line 167
    if-eqz v6, :cond_b

    .line 168
    .line 169
    sget-object v7, Ladgd;->e:Ladme;

    .line 170
    .line 171
    if-eq v6, v7, :cond_b

    .line 172
    .line 173
    instance-of v7, v6, Ladgt;

    .line 174
    .line 175
    if-eqz v7, :cond_a

    .line 176
    .line 177
    sget-object v7, Ladgd;->l:Ladme;

    .line 178
    .line 179
    invoke-virtual {v1, v5, v6, v7}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 180
    .line 181
    .line 182
    move-result v7

    .line 183
    if-eqz v7, :cond_d

    .line 184
    .line 185
    check-cast v6, Ladgt;

    .line 186
    .line 187
    iget-object v6, v6, Ladgt;->a:Ladfk;

    .line 188
    .line 189
    invoke-static {v3, v6}, Ladlp;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    move-result-object v3

    .line 193
    invoke-virtual {v1, v5, v2}, Ladgk;->g(IZ)V

    .line 194
    .line 195
    .line 196
    goto :goto_9

    .line 197
    :cond_a
    instance-of v7, v6, Ladfk;

    .line 198
    .line 199
    if-eqz v7, :cond_c

    .line 200
    .line 201
    sget-object v7, Ladgd;->l:Ladme;

    .line 202
    .line 203
    invoke-virtual {v1, v5, v6, v7}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 204
    .line 205
    .line 206
    move-result v7

    .line 207
    if-eqz v7, :cond_d

    .line 208
    .line 209
    invoke-static {v3, v6}, Ladlp;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 210
    .line 211
    .line 212
    move-result-object v3

    .line 213
    invoke-virtual {v1, v5, v2}, Ladgk;->g(IZ)V

    .line 214
    .line 215
    .line 216
    goto :goto_9

    .line 217
    :cond_b
    sget-object v7, Ladgd;->l:Ladme;

    .line 218
    .line 219
    invoke-virtual {v1, v5, v6, v7}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 220
    .line 221
    .line 222
    move-result v6

    .line 223
    if-eqz v6, :cond_d

    .line 224
    .line 225
    invoke-virtual {v1}, Ladla;->r()V

    .line 226
    .line 227
    .line 228
    :cond_c
    :goto_9
    add-int/lit8 v5, v5, -0x1

    .line 229
    .line 230
    goto :goto_7

    .line 231
    :cond_d
    goto :goto_8

    .line 232
    :cond_e
    invoke-virtual {v1}, Ladla;->n()Ladla;

    .line 233
    .line 234
    .line 235
    move-result-object v1

    .line 236
    check-cast v1, Ladgk;

    .line 237
    .line 238
    goto :goto_6

    .line 239
    :cond_f
    if-eqz v3, :cond_11

    .line 240
    .line 241
    instance-of p1, v3, Ljava/util/ArrayList;

    .line 242
    .line 243
    if-nez p1, :cond_10

    .line 244
    .line 245
    check-cast v3, Ladfk;

    .line 246
    .line 247
    invoke-direct {p0, v3, v2}, Ladgb;->K(Ladfk;Z)V

    .line 248
    .line 249
    .line 250
    goto :goto_b

    .line 251
    :cond_10
    check-cast v3, Ljava/util/ArrayList;

    .line 252
    .line 253
    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    .line 254
    .line 255
    .line 256
    move-result p1

    .line 257
    add-int/lit8 p1, p1, -0x1

    .line 258
    .line 259
    :goto_a
    if-ltz p1, :cond_11

    .line 260
    .line 261
    invoke-virtual {v3, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 262
    .line 263
    .line 264
    move-result-object p2

    .line 265
    check-cast p2, Ladfk;

    .line 266
    .line 267
    invoke-direct {p0, p2, v2}, Ladgb;->K(Ladfk;Z)V

    .line 268
    .line 269
    .line 270
    add-int/lit8 p1, p1, -0x1

    .line 271
    .line 272
    goto :goto_a

    .line 273
    :cond_11
    :goto_b
    return-object v0

    .line 274
    :cond_12
    move-object v0, v1

    .line 275
    :cond_13
    goto/16 :goto_0
.end method

.method private final G()V
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-direct {v0}, Ladgb;->M()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_16

    .line 8
    .line 9
    iget-object v1, v0, Ladgb;->j:Ladbg;

    .line 10
    .line 11
    iget-object v2, v1, Ladbg;->a:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast v2, Ladgk;

    .line 14
    .line 15
    :goto_0
    iget-object v3, v0, Ladgb;->h:Ladbf;

    .line 16
    .line 17
    invoke-virtual {v3}, Ladbf;->b()J

    .line 18
    .line 19
    .line 20
    move-result-wide v4

    .line 21
    sget v6, Ladgd;->b:I

    .line 22
    .line 23
    int-to-long v6, v6

    .line 24
    div-long v8, v4, v6

    .line 25
    .line 26
    invoke-virtual {v0}, Ladgb;->c()J

    .line 27
    .line 28
    .line 29
    move-result-wide v10

    .line 30
    cmp-long v10, v10, v4

    .line 31
    .line 32
    const-wide/16 v11, 0x1

    .line 33
    .line 34
    if-gtz v10, :cond_1

    .line 35
    .line 36
    iget-wide v3, v2, Ladgk;->b:J

    .line 37
    .line 38
    cmp-long v1, v3, v8

    .line 39
    .line 40
    if-gez v1, :cond_0

    .line 41
    .line 42
    invoke-virtual {v2}, Ladla;->m()Ladla;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    if-eqz v1, :cond_0

    .line 47
    .line 48
    invoke-direct {v0, v8, v9, v2}, Ladgb;->I(JLadgk;)V

    .line 49
    .line 50
    .line 51
    :cond_0
    invoke-direct {v0, v11, v12}, Ladgb;->H(J)V

    .line 52
    .line 53
    .line 54
    return-void

    .line 55
    :cond_1
    iget-wide v13, v2, Ladgk;->b:J

    .line 56
    .line 57
    cmp-long v10, v13, v8

    .line 58
    .line 59
    if-eqz v10, :cond_a

    .line 60
    .line 61
    sget-object v10, Ladgc;->a:Ladgc;

    .line 62
    .line 63
    :goto_1
    invoke-static {v2, v8, v9, v10}, Ladkz;->a(Ladla;JLacxw;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v14

    .line 67
    sget-object v15, Ladkz;->a:Ladme;

    .line 68
    .line 69
    if-ne v14, v15, :cond_2

    .line 70
    .line 71
    move-wide/from16 v16, v4

    .line 72
    .line 73
    goto :goto_3

    .line 74
    :cond_2
    invoke-static {v14}, Ladmc;->b(Ljava/lang/Object;)Ladla;

    .line 75
    .line 76
    .line 77
    move-result-object v13

    .line 78
    :goto_2
    iget-object v11, v1, Ladbg;->a:Ljava/lang/Object;

    .line 79
    .line 80
    check-cast v11, Ladla;

    .line 81
    .line 82
    move-wide/from16 v16, v4

    .line 83
    .line 84
    iget-wide v4, v11, Ladla;->b:J

    .line 85
    .line 86
    move-wide/from16 v18, v4

    .line 87
    .line 88
    iget-wide v4, v13, Ladla;->b:J

    .line 89
    .line 90
    cmp-long v4, v18, v4

    .line 91
    .line 92
    if-gez v4, :cond_4

    .line 93
    .line 94
    invoke-virtual {v13}, Ladla;->u()Z

    .line 95
    .line 96
    .line 97
    move-result v4

    .line 98
    if-nez v4, :cond_3

    .line 99
    .line 100
    move-wide/from16 v4, v16

    .line 101
    .line 102
    goto :goto_1

    .line 103
    :cond_3
    invoke-virtual {v1, v11, v13}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 104
    .line 105
    .line 106
    move-result v4

    .line 107
    if-eqz v4, :cond_8

    .line 108
    .line 109
    invoke-virtual {v11}, Ladla;->s()Z

    .line 110
    .line 111
    .line 112
    move-result v4

    .line 113
    if-eqz v4, :cond_4

    .line 114
    .line 115
    invoke-virtual {v11}, Ladla;->p()V

    .line 116
    .line 117
    .line 118
    :cond_4
    :goto_3
    if-ne v14, v15, :cond_5

    .line 119
    .line 120
    invoke-virtual {v0}, Ladgb;->y()Z

    .line 121
    .line 122
    .line 123
    invoke-direct {v0, v8, v9, v2}, Ladgb;->I(JLadgk;)V

    .line 124
    .line 125
    .line 126
    const-wide/16 v4, 0x1

    .line 127
    .line 128
    invoke-direct {v0, v4, v5}, Ladgb;->H(J)V

    .line 129
    .line 130
    .line 131
    goto :goto_4

    .line 132
    :cond_5
    const-wide/16 v4, 0x1

    .line 133
    .line 134
    invoke-static {v14}, Ladmc;->b(Ljava/lang/Object;)Ladla;

    .line 135
    .line 136
    .line 137
    move-result-object v10

    .line 138
    check-cast v10, Ladgk;

    .line 139
    .line 140
    iget-wide v11, v10, Ladgk;->b:J

    .line 141
    .line 142
    cmp-long v8, v11, v8

    .line 143
    .line 144
    if-lez v8, :cond_7

    .line 145
    .line 146
    add-long v8, v16, v4

    .line 147
    .line 148
    mul-long/2addr v11, v6

    .line 149
    invoke-virtual {v3, v8, v9, v11, v12}, Ladbf;->d(JJ)Z

    .line 150
    .line 151
    .line 152
    move-result v3

    .line 153
    if-eqz v3, :cond_6

    .line 154
    .line 155
    sub-long v11, v11, v16

    .line 156
    .line 157
    invoke-direct {v0, v11, v12}, Ladgb;->H(J)V

    .line 158
    .line 159
    .line 160
    goto :goto_4

    .line 161
    :cond_6
    invoke-direct {v0, v4, v5}, Ladgb;->H(J)V

    .line 162
    .line 163
    .line 164
    :goto_4
    const/4 v10, 0x0

    .line 165
    goto :goto_5

    .line 166
    :cond_7
    sget-boolean v3, Ladck;->a:Z

    .line 167
    .line 168
    :goto_5
    if-eqz v10, :cond_10

    .line 169
    .line 170
    move-object v2, v10

    .line 171
    goto :goto_6

    .line 172
    :cond_8
    invoke-virtual {v13}, Ladla;->s()Z

    .line 173
    .line 174
    .line 175
    move-result v4

    .line 176
    if-eqz v4, :cond_9

    .line 177
    .line 178
    invoke-virtual {v13}, Ladla;->p()V

    .line 179
    .line 180
    .line 181
    :cond_9
    move-wide/from16 v4, v16

    .line 182
    .line 183
    goto :goto_2

    .line 184
    :cond_a
    move-wide/from16 v16, v4

    .line 185
    .line 186
    :goto_6
    rem-long v4, v16, v6

    .line 187
    .line 188
    long-to-int v3, v4

    .line 189
    invoke-virtual {v2, v3}, Ladgk;->d(I)Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    move-result-object v4

    .line 193
    instance-of v5, v4, Ladfk;

    .line 194
    .line 195
    const/4 v6, 0x0

    .line 196
    if-eqz v5, :cond_c

    .line 197
    .line 198
    iget-object v5, v0, Ladgb;->c:Ladbf;

    .line 199
    .line 200
    iget-wide v7, v5, Ladbf;->b:J

    .line 201
    .line 202
    cmp-long v5, v16, v7

    .line 203
    .line 204
    if-ltz v5, :cond_c

    .line 205
    .line 206
    sget-object v5, Ladgd;->g:Ladme;

    .line 207
    .line 208
    invoke-virtual {v2, v3, v4, v5}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 209
    .line 210
    .line 211
    move-result v5

    .line 212
    if-eqz v5, :cond_c

    .line 213
    .line 214
    invoke-direct {v0, v4, v2, v3}, Ladgb;->O(Ljava/lang/Object;Ladgk;I)Z

    .line 215
    .line 216
    .line 217
    move-result v4

    .line 218
    if-eqz v4, :cond_b

    .line 219
    .line 220
    sget-object v1, Ladgd;->d:Ladme;

    .line 221
    .line 222
    invoke-virtual {v2, v3, v1}, Ladgk;->i(ILjava/lang/Object;)V

    .line 223
    .line 224
    .line 225
    goto/16 :goto_9

    .line 226
    .line 227
    :cond_b
    sget-object v4, Ladgd;->j:Ladme;

    .line 228
    .line 229
    invoke-virtual {v2, v3, v4}, Ladgk;->i(ILjava/lang/Object;)V

    .line 230
    .line 231
    .line 232
    invoke-virtual {v2, v3, v6}, Ladgk;->g(IZ)V

    .line 233
    .line 234
    .line 235
    goto :goto_8

    .line 236
    :cond_c
    :goto_7
    invoke-virtual {v2, v3}, Ladgk;->d(I)Ljava/lang/Object;

    .line 237
    .line 238
    .line 239
    move-result-object v4

    .line 240
    instance-of v5, v4, Ladfk;

    .line 241
    .line 242
    if-eqz v5, :cond_f

    .line 243
    .line 244
    iget-object v5, v0, Ladgb;->c:Ladbf;

    .line 245
    .line 246
    iget-wide v7, v5, Ladbf;->b:J

    .line 247
    .line 248
    cmp-long v5, v16, v7

    .line 249
    .line 250
    if-gez v5, :cond_d

    .line 251
    .line 252
    new-instance v5, Ladgt;

    .line 253
    .line 254
    move-object v7, v4

    .line 255
    check-cast v7, Ladfk;

    .line 256
    .line 257
    invoke-direct {v5, v7}, Ladgt;-><init>(Ladfk;)V

    .line 258
    .line 259
    .line 260
    invoke-virtual {v2, v3, v4, v5}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 261
    .line 262
    .line 263
    move-result v4

    .line 264
    if-eqz v4, :cond_13

    .line 265
    .line 266
    goto :goto_9

    .line 267
    :cond_d
    sget-object v5, Ladgd;->g:Ladme;

    .line 268
    .line 269
    invoke-virtual {v2, v3, v4, v5}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 270
    .line 271
    .line 272
    move-result v5

    .line 273
    if-eqz v5, :cond_13

    .line 274
    .line 275
    invoke-direct {v0, v4, v2, v3}, Ladgb;->O(Ljava/lang/Object;Ladgk;I)Z

    .line 276
    .line 277
    .line 278
    move-result v4

    .line 279
    if-eqz v4, :cond_e

    .line 280
    .line 281
    sget-object v1, Ladgd;->d:Ladme;

    .line 282
    .line 283
    invoke-virtual {v2, v3, v1}, Ladgk;->i(ILjava/lang/Object;)V

    .line 284
    .line 285
    .line 286
    goto :goto_9

    .line 287
    :cond_e
    sget-object v4, Ladgd;->j:Ladme;

    .line 288
    .line 289
    invoke-virtual {v2, v3, v4}, Ladgk;->i(ILjava/lang/Object;)V

    .line 290
    .line 291
    .line 292
    invoke-virtual {v2, v3, v6}, Ladgk;->g(IZ)V

    .line 293
    .line 294
    .line 295
    goto :goto_8

    .line 296
    :cond_f
    sget-object v5, Ladgd;->j:Ladme;

    .line 297
    .line 298
    if-ne v4, v5, :cond_11

    .line 299
    .line 300
    :goto_8
    const-wide/16 v4, 0x1

    .line 301
    .line 302
    invoke-direct {v0, v4, v5}, Ladgb;->H(J)V

    .line 303
    .line 304
    .line 305
    :cond_10
    goto/16 :goto_0

    .line 306
    .line 307
    :cond_11
    if-nez v4, :cond_12

    .line 308
    .line 309
    sget-object v4, Ladgd;->e:Ladme;

    .line 310
    .line 311
    const/4 v5, 0x0

    .line 312
    invoke-virtual {v2, v3, v5, v4}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 313
    .line 314
    .line 315
    move-result v4

    .line 316
    if-eqz v4, :cond_13

    .line 317
    .line 318
    goto :goto_9

    .line 319
    :cond_12
    sget-object v7, Ladgd;->d:Ladme;

    .line 320
    .line 321
    if-eq v4, v7, :cond_15

    .line 322
    .line 323
    sget-object v7, Ladgd;->h:Ladme;

    .line 324
    .line 325
    if-eq v4, v7, :cond_15

    .line 326
    .line 327
    sget-object v7, Ladgd;->i:Ladme;

    .line 328
    .line 329
    if-eq v4, v7, :cond_15

    .line 330
    .line 331
    sget-object v7, Ladgd;->k:Ladme;

    .line 332
    .line 333
    if-eq v4, v7, :cond_15

    .line 334
    .line 335
    sget-object v7, Ladgd;->l:Ladme;

    .line 336
    .line 337
    if-eq v4, v7, :cond_15

    .line 338
    .line 339
    sget-object v7, Ladgd;->f:Ladme;

    .line 340
    .line 341
    if-ne v4, v7, :cond_14

    .line 342
    .line 343
    :cond_13
    goto :goto_7

    .line 344
    :cond_14
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 345
    .line 346
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 347
    .line 348
    .line 349
    invoke-virtual {v4}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 350
    .line 351
    .line 352
    move-result-object v1

    .line 353
    const-string v2, "Unexpected cell state: "

    .line 354
    .line 355
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 356
    .line 357
    .line 358
    move-result-object v1

    .line 359
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 360
    .line 361
    .line 362
    throw v0

    .line 363
    :cond_15
    :goto_9
    const-wide/16 v4, 0x1

    .line 364
    .line 365
    invoke-direct {v0, v4, v5}, Ladgb;->H(J)V

    .line 366
    .line 367
    .line 368
    :cond_16
    return-void
.end method

.method private final H(J)V
    .locals 4

    .line 1
    iget-object p0, p0, Ladgb;->i:Ladbf;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Ladbf;->a(J)J

    .line 4
    .line 5
    .line 6
    move-result-wide p1

    .line 7
    const-wide/high16 v0, 0x4000000000000000L    # 2.0

    .line 8
    .line 9
    and-long/2addr p1, v0

    .line 10
    const-wide/16 v2, 0x0

    .line 11
    .line 12
    cmp-long p1, p1, v2

    .line 13
    .line 14
    if-eqz p1, :cond_0

    .line 15
    .line 16
    :goto_0
    iget-wide p1, p0, Ladbf;->b:J

    .line 17
    .line 18
    and-long/2addr p1, v0

    .line 19
    cmp-long p1, p1, v2

    .line 20
    .line 21
    if-eqz p1, :cond_0

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    return-void
.end method

.method private final I(JLadgk;)V
    .locals 4

    .line 1
    :goto_0
    iget-wide v0, p3, Ladgk;->b:J

    .line 2
    .line 3
    cmp-long v0, v0, p1

    .line 4
    .line 5
    if-gez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p3}, Ladla;->m()Ladla;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Ladgk;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    move-object p3, v0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    :goto_1
    invoke-virtual {p3}, Ladla;->t()Z

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    if-eqz p1, :cond_1

    .line 22
    .line 23
    invoke-virtual {p3}, Ladla;->m()Ladla;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    check-cast p1, Ladgk;

    .line 28
    .line 29
    if-eqz p1, :cond_1

    .line 30
    .line 31
    move-object p3, p1

    .line 32
    goto :goto_3

    .line 33
    :cond_1
    iget-object p1, p0, Ladgb;->j:Ladbg;

    .line 34
    .line 35
    :goto_2
    iget-object p2, p1, Ladbg;->a:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast p2, Ladla;

    .line 38
    .line 39
    iget-wide v0, p2, Ladla;->b:J

    .line 40
    .line 41
    iget-wide v2, p3, Ladla;->b:J

    .line 42
    .line 43
    cmp-long v0, v0, v2

    .line 44
    .line 45
    if-gez v0, :cond_3

    .line 46
    .line 47
    invoke-virtual {p3}, Ladla;->u()Z

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    if-nez v0, :cond_2

    .line 52
    .line 53
    :goto_3
    goto :goto_1

    .line 54
    :cond_2
    invoke-virtual {p1, p2, p3}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    move-result v0

    .line 58
    if-eqz v0, :cond_4

    .line 59
    .line 60
    invoke-virtual {p2}, Ladla;->s()Z

    .line 61
    .line 62
    .line 63
    move-result p0

    .line 64
    if-eqz p0, :cond_3

    .line 65
    .line 66
    invoke-virtual {p2}, Ladla;->p()V

    .line 67
    .line 68
    .line 69
    :cond_3
    return-void

    .line 70
    :cond_4
    invoke-virtual {p3}, Ladla;->s()Z

    .line 71
    .line 72
    .line 73
    move-result p2

    .line 74
    if-eqz p2, :cond_5

    .line 75
    .line 76
    invoke-virtual {p3}, Ladla;->p()V

    .line 77
    .line 78
    .line 79
    :cond_5
    goto :goto_2
.end method

.method private final J(Ljava/lang/Object;Ladbr;)V
    .locals 2

    .line 1
    iget-object v0, p0, Ladgb;->a:Lacxs;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {p2}, Ladbr;->dm()Lacwc;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-static {v0, p1, v1}, Lzzd;->c(Lacxs;Ljava/lang/Object;Lacwc;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    invoke-virtual {p0}, Ladgb;->n()Ljava/lang/Throwable;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    sget-boolean p1, Ladck;->b:Z

    .line 17
    .line 18
    if-eqz p1, :cond_1

    .line 19
    .line 20
    invoke-static {p0, p2}, Ladmd;->a(Ljava/lang/Throwable;Lacwp;)Ljava/lang/Throwable;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    :cond_1
    invoke-static {p0}, Lacsp;->O(Ljava/lang/Throwable;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    invoke-interface {p2, p0}, Lacvx;->dp(Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    return-void
.end method

.method private final K(Ladfk;Z)V
    .locals 2

    .line 1
    if-eqz p1, :cond_7

    .line 2
    .line 3
    instance-of v0, p1, Ladfv;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    if-nez v0, :cond_6

    .line 7
    .line 8
    instance-of v0, p1, Ladbr;

    .line 9
    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    check-cast p1, Lacvx;

    .line 13
    .line 14
    if-eqz p2, :cond_0

    .line 15
    .line 16
    invoke-virtual {p0}, Ladgb;->m()Ljava/lang/Throwable;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    invoke-virtual {p0}, Ladgb;->n()Ljava/lang/Throwable;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    :goto_0
    invoke-static {p0}, Lacsp;->O(Ljava/lang/Throwable;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    invoke-interface {p1, p0}, Lacvx;->dp(Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    goto :goto_1

    .line 33
    :cond_1
    instance-of p2, p1, Ladgq;

    .line 34
    .line 35
    if-eqz p2, :cond_2

    .line 36
    .line 37
    check-cast p1, Ladgq;

    .line 38
    .line 39
    iget-object p1, p1, Ladgq;->a:Ladbs;

    .line 40
    .line 41
    invoke-virtual {p0}, Ladgb;->l()Ljava/lang/Throwable;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    new-instance p2, Ladgh;

    .line 46
    .line 47
    invoke-direct {p2, p0}, Ladgh;-><init>(Ljava/lang/Throwable;)V

    .line 48
    .line 49
    .line 50
    new-instance p0, Ladgj;

    .line 51
    .line 52
    invoke-direct {p0, p2}, Ladgj;-><init>(Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    invoke-interface {p1, p0}, Lacvx;->dp(Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    goto :goto_1

    .line 59
    :cond_2
    instance-of p2, p1, Ladfu;

    .line 60
    .line 61
    if-eqz p2, :cond_5

    .line 62
    .line 63
    check-cast p1, Ladfu;

    .line 64
    .line 65
    iget-object p0, p1, Ladfu;->b:Ladbs;

    .line 66
    .line 67
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 68
    .line 69
    .line 70
    iput-object v1, p1, Ladfu;->b:Ladbs;

    .line 71
    .line 72
    sget-object p2, Ladgd;->l:Ladme;

    .line 73
    .line 74
    iput-object p2, p1, Ladfu;->a:Ljava/lang/Object;

    .line 75
    .line 76
    iget-object p1, p1, Ladfu;->c:Ladgb;

    .line 77
    .line 78
    invoke-virtual {p1}, Ladgb;->l()Ljava/lang/Throwable;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    if-nez p1, :cond_3

    .line 83
    .line 84
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 85
    .line 86
    invoke-interface {p0, p1}, Lacvx;->dp(Ljava/lang/Object;)V

    .line 87
    .line 88
    .line 89
    goto :goto_1

    .line 90
    :cond_3
    sget-boolean p2, Ladck;->b:Z

    .line 91
    .line 92
    if-eqz p2, :cond_4

    .line 93
    .line 94
    instance-of p2, p0, Lacwp;

    .line 95
    .line 96
    if-eqz p2, :cond_4

    .line 97
    .line 98
    invoke-static {p1, p0}, Ladmd;->a(Ljava/lang/Throwable;Lacwp;)Ljava/lang/Throwable;

    .line 99
    .line 100
    .line 101
    move-result-object p1

    .line 102
    :cond_4
    invoke-static {p1}, Lacsp;->O(Ljava/lang/Throwable;)Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object p1

    .line 106
    invoke-interface {p0, p1}, Lacvx;->dp(Ljava/lang/Object;)V

    .line 107
    .line 108
    .line 109
    goto :goto_1

    .line 110
    :cond_5
    instance-of p2, p1, Ladnk;

    .line 111
    .line 112
    if-eqz p2, :cond_7

    .line 113
    .line 114
    check-cast p1, Ladnk;

    .line 115
    .line 116
    sget-object p2, Ladgd;->l:Ladme;

    .line 117
    .line 118
    invoke-virtual {p1, p0, p2}, Ladnk;->g(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 119
    .line 120
    .line 121
    :goto_1
    return-void

    .line 122
    :cond_6
    check-cast p1, Ladfv;

    .line 123
    .line 124
    throw v1

    .line 125
    :cond_7
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 126
    .line 127
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 128
    .line 129
    .line 130
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 131
    .line 132
    .line 133
    move-result-object p1

    .line 134
    const-string p2, "Unexpected waiter: "

    .line 135
    .line 136
    invoke-virtual {p2, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 137
    .line 138
    .line 139
    move-result-object p1

    .line 140
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 141
    .line 142
    .line 143
    throw p0
.end method

.method private final L(J)Z
    .locals 4

    .line 1
    invoke-direct {p0}, Ladgb;->D()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    cmp-long v0, p1, v0

    .line 6
    .line 7
    if-ltz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Ladgb;->b()J

    .line 10
    .line 11
    .line 12
    move-result-wide v0

    .line 13
    iget p0, p0, Ladgb;->g:I

    .line 14
    .line 15
    int-to-long v2, p0

    .line 16
    add-long/2addr v0, v2

    .line 17
    cmp-long p0, p1, v0

    .line 18
    .line 19
    if-ltz p0, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p0, 0x1

    .line 24
    :goto_0
    return p0
.end method

.method private final M()Z
    .locals 4

    .line 1
    invoke-direct {p0}, Ladgb;->D()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    const-wide/16 v2, 0x0

    .line 6
    .line 7
    cmp-long p0, v0, v2

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const-wide v2, 0x7fffffffffffffffL

    .line 12
    .line 13
    .line 14
    .line 15
    .line 16
    cmp-long p0, v0, v2

    .line 17
    .line 18
    if-eqz p0, :cond_0

    .line 19
    .line 20
    const/4 p0, 0x0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const/4 p0, 0x1

    .line 23
    :goto_0
    return p0
.end method

.method private final N(Ljava/lang/Object;Ljava/lang/Object;)Z
    .locals 3

    .line 1
    if-eqz p1, :cond_7

    .line 2
    .line 3
    instance-of v0, p1, Ladnk;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p1, Ladnk;

    .line 8
    .line 9
    invoke-virtual {p1, p0, p2}, Ladnk;->g(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    instance-of v0, p1, Ladgq;

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    if-eqz v0, :cond_2

    .line 18
    .line 19
    check-cast p1, Ladgq;

    .line 20
    .line 21
    iget-object p1, p1, Ladgq;->a:Ladbs;

    .line 22
    .line 23
    new-instance v0, Ladgj;

    .line 24
    .line 25
    invoke-direct {v0, p2}, Ladgj;-><init>(Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    iget-object p2, p0, Ladgb;->a:Lacxs;

    .line 29
    .line 30
    if-eqz p2, :cond_1

    .line 31
    .line 32
    new-instance p2, Ladfw;

    .line 33
    .line 34
    const/4 v2, 0x2

    .line 35
    invoke-direct {p2, p0, v2, v1}, Ladfw;-><init>(Ljava/lang/Object;I[C)V

    .line 36
    .line 37
    .line 38
    move-object v1, p2

    .line 39
    :cond_1
    invoke-static {p1, v0, v1}, Ladgd;->a(Ladbr;Ljava/lang/Object;Lacxx;)Z

    .line 40
    .line 41
    .line 42
    move-result p0

    .line 43
    goto :goto_0

    .line 44
    :cond_2
    instance-of v0, p1, Ladfu;

    .line 45
    .line 46
    if-eqz v0, :cond_5

    .line 47
    .line 48
    check-cast p1, Ladfu;

    .line 49
    .line 50
    iget-object p0, p1, Ladfu;->b:Ladbs;

    .line 51
    .line 52
    if-nez p0, :cond_3

    .line 53
    .line 54
    invoke-static {}, Lacyo;->g()V

    .line 55
    .line 56
    .line 57
    :cond_3
    iput-object v1, p1, Ladfu;->b:Ladbs;

    .line 58
    .line 59
    iput-object p2, p1, Ladfu;->a:Ljava/lang/Object;

    .line 60
    .line 61
    iget-object p1, p1, Ladfu;->c:Ladgb;

    .line 62
    .line 63
    iget-object p1, p1, Ladgb;->a:Lacxs;

    .line 64
    .line 65
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 66
    .line 67
    if-eqz p1, :cond_4

    .line 68
    .line 69
    new-instance v1, Lzsd;

    .line 70
    .line 71
    const/4 v2, 0x5

    .line 72
    invoke-direct {v1, p1, p2, v2}, Lzsd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 73
    .line 74
    .line 75
    :cond_4
    invoke-static {p0, v0, v1}, Ladgd;->a(Ladbr;Ljava/lang/Object;Lacxx;)Z

    .line 76
    .line 77
    .line 78
    move-result p0

    .line 79
    goto :goto_0

    .line 80
    :cond_5
    instance-of v0, p1, Ladbr;

    .line 81
    .line 82
    if-eqz v0, :cond_7

    .line 83
    .line 84
    check-cast p1, Ladbr;

    .line 85
    .line 86
    iget-object v0, p0, Ladgb;->a:Lacxs;

    .line 87
    .line 88
    if-eqz v0, :cond_6

    .line 89
    .line 90
    new-instance v1, Ladfw;

    .line 91
    .line 92
    const/4 v0, 0x0

    .line 93
    invoke-direct {v1, p0, v0}, Ladfw;-><init>(Ljava/lang/Object;I)V

    .line 94
    .line 95
    .line 96
    :cond_6
    invoke-static {p1, p2, v1}, Ladgd;->a(Ladbr;Ljava/lang/Object;Lacxx;)Z

    .line 97
    .line 98
    .line 99
    move-result p0

    .line 100
    :goto_0
    return p0

    .line 101
    :cond_7
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 102
    .line 103
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    const-string p2, "Unexpected receiver type: "

    .line 111
    .line 112
    invoke-virtual {p2, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object p1

    .line 116
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 117
    .line 118
    .line 119
    throw p0
.end method

.method private final O(Ljava/lang/Object;Ladgk;I)Z
    .locals 3

    .line 1
    if-eqz p1, :cond_7

    .line 2
    .line 3
    instance-of v0, p1, Ladbr;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    check-cast p1, Ladbr;

    .line 9
    .line 10
    sget-object p0, Lactx;->a:Lactx;

    .line 11
    .line 12
    invoke-static {p1, p0, v1}, Ladgd;->a(Ladbr;Ljava/lang/Object;Lacxx;)Z

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    goto :goto_2

    .line 17
    :cond_0
    instance-of v0, p1, Ladnk;

    .line 18
    .line 19
    if-eqz v0, :cond_6

    .line 20
    .line 21
    check-cast p1, Ladnk;

    .line 22
    .line 23
    sget-object v0, Lactx;->a:Lactx;

    .line 24
    .line 25
    invoke-virtual {p1, p0, v0}, Ladnk;->a(Ljava/lang/Object;Ljava/lang/Object;)I

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    const/4 p1, 0x2

    .line 30
    const/4 v0, 0x1

    .line 31
    if-eqz p0, :cond_3

    .line 32
    .line 33
    if-eq p0, v0, :cond_2

    .line 34
    .line 35
    if-eq p0, p1, :cond_1

    .line 36
    .line 37
    const/4 p0, 0x4

    .line 38
    goto :goto_0

    .line 39
    :cond_1
    const/4 p0, 0x3

    .line 40
    goto :goto_0

    .line 41
    :cond_2
    move p0, p1

    .line 42
    goto :goto_0

    .line 43
    :cond_3
    move p0, v0

    .line 44
    :goto_0
    const/4 v2, 0x0

    .line 45
    if-ne p0, p1, :cond_4

    .line 46
    .line 47
    invoke-virtual {p2, p3, v1}, Ladgk;->h(ILjava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    goto :goto_1

    .line 51
    :cond_4
    if-eq p0, v0, :cond_5

    .line 52
    .line 53
    :goto_1
    move p0, v2

    .line 54
    goto :goto_2

    .line 55
    :cond_5
    move p0, v0

    .line 56
    :goto_2
    return p0

    .line 57
    :cond_6
    instance-of p0, p1, Ladfv;

    .line 58
    .line 59
    if-eqz p0, :cond_7

    .line 60
    .line 61
    check-cast p1, Ladfv;

    .line 62
    .line 63
    throw v1

    .line 64
    :cond_7
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 65
    .line 66
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    const-string p2, "Unexpected waiter: "

    .line 74
    .line 75
    invoke-virtual {p2, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object p1

    .line 79
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    throw p0
.end method

.method private static final P(Ladfk;Ladgk;I)V
    .locals 1

    .line 1
    sget v0, Ladgd;->b:I

    .line 2
    .line 3
    add-int/2addr p2, v0

    .line 4
    invoke-interface {p0, p1, p2}, Ladfk;->F(Ladla;I)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method static synthetic f(Ladgb;Lacvx;)Ljava/lang/Object;
    .locals 13

    .line 1
    instance-of v0, p1, Ladfz;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Ladfz;

    .line 7
    .line 8
    iget v1, v0, Ladfz;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Ladfz;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ladfz;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Ladfz;-><init>(Ladgb;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    move-object v5, v0

    .line 26
    iget-object p1, v5, Ladfz;->a:Ljava/lang/Object;

    .line 27
    .line 28
    sget-object v6, Lacwf;->a:Lacwf;

    .line 29
    .line 30
    iget v0, v5, Ladfz;->c:I

    .line 31
    .line 32
    const/4 v1, 0x1

    .line 33
    if-eqz v0, :cond_2

    .line 34
    .line 35
    if-ne v0, v1, :cond_1

    .line 36
    .line 37
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    check-cast p1, Ladgj;

    .line 41
    .line 42
    iget-object v6, p1, Ladgj;->b:Ljava/lang/Object;

    .line 43
    .line 44
    goto :goto_4

    .line 45
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 46
    .line 47
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 48
    .line 49
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    throw p0

    .line 53
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    iget-object p1, p0, Ladgb;->e:Ladbg;

    .line 57
    .line 58
    iget-object p1, p1, Ladbg;->a:Ljava/lang/Object;

    .line 59
    .line 60
    check-cast p1, Ladgk;

    .line 61
    .line 62
    :goto_1
    invoke-virtual {p0}, Ladgb;->x()Z

    .line 63
    .line 64
    .line 65
    move-result v0

    .line 66
    if-eqz v0, :cond_3

    .line 67
    .line 68
    invoke-virtual {p0}, Ladgb;->l()Ljava/lang/Throwable;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    new-instance v6, Ladgh;

    .line 73
    .line 74
    invoke-direct {v6, p0}, Ladgh;-><init>(Ljava/lang/Throwable;)V

    .line 75
    .line 76
    .line 77
    goto :goto_4

    .line 78
    :cond_3
    iget-object v0, p0, Ladgb;->c:Ladbf;

    .line 79
    .line 80
    invoke-virtual {v0}, Ladbf;->b()J

    .line 81
    .line 82
    .line 83
    move-result-wide v3

    .line 84
    sget v0, Ladgd;->b:I

    .line 85
    .line 86
    int-to-long v7, v0

    .line 87
    div-long v9, v3, v7

    .line 88
    .line 89
    rem-long v7, v3, v7

    .line 90
    .line 91
    long-to-int v2, v7

    .line 92
    iget-wide v7, p1, Ladgk;->b:J

    .line 93
    .line 94
    cmp-long v0, v7, v9

    .line 95
    .line 96
    if-eqz v0, :cond_5

    .line 97
    .line 98
    invoke-virtual {p0, v9, v10, p1}, Ladgb;->o(JLadgk;)Ladgk;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    if-eqz v0, :cond_4

    .line 103
    .line 104
    move-object v8, v0

    .line 105
    goto :goto_2

    .line 106
    :cond_4
    move-object v0, p0

    .line 107
    goto :goto_3

    .line 108
    :cond_5
    move-object v8, p1

    .line 109
    :goto_2
    const/4 v12, 0x0

    .line 110
    move-object v7, p0

    .line 111
    move v9, v2

    .line 112
    move-wide v10, v3

    .line 113
    invoke-virtual/range {v7 .. v12}, Ladgb;->k(Ladgk;IJLjava/lang/Object;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    move-object v0, v7

    .line 118
    sget-object p1, Ladgd;->m:Ladme;

    .line 119
    .line 120
    if-eq p0, p1, :cond_a

    .line 121
    .line 122
    sget-object p1, Ladgd;->o:Ladme;

    .line 123
    .line 124
    if-ne p0, p1, :cond_7

    .line 125
    .line 126
    invoke-virtual {v0}, Ladgb;->c()J

    .line 127
    .line 128
    .line 129
    move-result-wide p0

    .line 130
    cmp-long p0, v3, p0

    .line 131
    .line 132
    if-gez p0, :cond_6

    .line 133
    .line 134
    invoke-virtual {v8}, Ladla;->o()V

    .line 135
    .line 136
    .line 137
    :cond_6
    move-object p1, v8

    .line 138
    :goto_3
    move-object p0, v0

    .line 139
    goto :goto_1

    .line 140
    :cond_7
    sget-object p1, Ladgd;->n:Ladme;

    .line 141
    .line 142
    if-ne p0, p1, :cond_8

    .line 143
    .line 144
    iput v1, v5, Ladfz;->c:I

    .line 145
    .line 146
    move-object v1, v8

    .line 147
    invoke-virtual/range {v0 .. v5}, Ladgb;->g(Ladgk;IJLacvx;)Ljava/lang/Object;

    .line 148
    .line 149
    .line 150
    move-result-object p0

    .line 151
    if-ne p0, v6, :cond_9

    .line 152
    .line 153
    goto :goto_4

    .line 154
    :cond_8
    invoke-virtual {v8}, Ladla;->o()V

    .line 155
    .line 156
    .line 157
    :cond_9
    move-object v6, p0

    .line 158
    :goto_4
    return-object v6

    .line 159
    :cond_a
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 160
    .line 161
    const-string p1, "unexpected"

    .line 162
    .line 163
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    throw p0
.end method


# virtual methods
.method public final A()Ladfu;
    .locals 1

    .line 1
    new-instance v0, Ladfu;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Ladfu;-><init>(Ladgb;)V

    .line 4
    .line 5
    .line 6
    return-object v0
.end method

.method public final B()Ladng;
    .locals 4

    .line 1
    new-instance v0, Ladng;

    .line 2
    .line 3
    sget-object v1, Ladfx;->a:Ladfx;

    .line 4
    .line 5
    const/4 v2, 0x3

    .line 6
    invoke-static {v1, v2}, Lacyz;->d(Ljava/lang/Object;I)V

    .line 7
    .line 8
    .line 9
    sget-object v3, Ladfy;->a:Ladfy;

    .line 10
    .line 11
    invoke-static {v3, v2}, Lacyz;->d(Ljava/lang/Object;I)V

    .line 12
    .line 13
    .line 14
    iget-object v2, p0, Ladgb;->k:Lacxx;

    .line 15
    .line 16
    invoke-direct {v0, p0, v1, v3, v2}, Ladng;-><init>(Ljava/lang/Object;Lacxx;Lacxx;Lacxx;)V

    .line 17
    .line 18
    .line 19
    return-object v0
.end method

.method public final a(Ladgk;ILjava/lang/Object;JLjava/lang/Object;Z)I
    .locals 3

    .line 1
    invoke-virtual {p1, p2, p3}, Ladgk;->h(ILjava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    if-eqz p7, :cond_0

    .line 5
    .line 6
    const/4 p7, 0x1

    .line 7
    invoke-direct/range {p0 .. p7}, Ladgb;->C(Ladgk;ILjava/lang/Object;JLjava/lang/Object;Z)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-virtual {p1, p2}, Ladgk;->d(I)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p7

    .line 16
    const/4 v0, 0x1

    .line 17
    const/4 v1, 0x0

    .line 18
    if-nez p7, :cond_3

    .line 19
    .line 20
    invoke-direct {p0, p4, p5}, Ladgb;->L(J)Z

    .line 21
    .line 22
    .line 23
    move-result p7

    .line 24
    if-eqz p7, :cond_1

    .line 25
    .line 26
    sget-object p7, Ladgd;->d:Ladme;

    .line 27
    .line 28
    invoke-virtual {p1, p2, v1, p7}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    move-result p7

    .line 32
    if-eqz p7, :cond_6

    .line 33
    .line 34
    move p0, v0

    .line 35
    goto :goto_0

    .line 36
    :cond_1
    if-nez p6, :cond_2

    .line 37
    .line 38
    const/4 p0, 0x3

    .line 39
    goto :goto_0

    .line 40
    :cond_2
    invoke-virtual {p1, p2, v1, p6}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    move-result p7

    .line 44
    if-eqz p7, :cond_6

    .line 45
    .line 46
    const/4 p0, 0x2

    .line 47
    goto :goto_0

    .line 48
    :cond_3
    instance-of v2, p7, Ladfk;

    .line 49
    .line 50
    if-eqz v2, :cond_6

    .line 51
    .line 52
    invoke-virtual {p1, p2, v1}, Ladgk;->h(ILjava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    invoke-direct {p0, p7, p3}, Ladgb;->N(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 56
    .line 57
    .line 58
    move-result p0

    .line 59
    if-eqz p0, :cond_4

    .line 60
    .line 61
    sget-object p0, Ladgd;->i:Ladme;

    .line 62
    .line 63
    invoke-virtual {p1, p2, p0}, Ladgk;->i(ILjava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    const/4 p0, 0x0

    .line 67
    goto :goto_0

    .line 68
    :cond_4
    sget-object p0, Ladgd;->k:Ladme;

    .line 69
    .line 70
    invoke-virtual {p1, p2, p0}, Ladgk;->b(ILjava/lang/Object;)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object p3

    .line 74
    const/4 p4, 0x5

    .line 75
    if-eq p3, p0, :cond_5

    .line 76
    .line 77
    invoke-virtual {p1, p2, v0}, Ladgk;->g(IZ)V

    .line 78
    .line 79
    .line 80
    :cond_5
    move p0, p4

    .line 81
    goto :goto_0

    .line 82
    :cond_6
    const/4 p7, 0x0

    .line 83
    invoke-direct/range {p0 .. p7}, Ladgb;->C(Ladgk;ILjava/lang/Object;JLjava/lang/Object;Z)I

    .line 84
    .line 85
    .line 86
    move-result p0

    .line 87
    :goto_0
    return p0
.end method

.method public final b()J
    .locals 2

    .line 1
    iget-object p0, p0, Ladgb;->c:Ladbf;

    .line 2
    .line 3
    iget-wide v0, p0, Ladbf;->b:J

    .line 4
    .line 5
    return-wide v0
.end method

.method public final c()J
    .locals 4

    .line 1
    iget-object p0, p0, Ladgb;->b:Ladbf;

    .line 2
    .line 3
    iget-wide v0, p0, Ladbf;->b:J

    .line 4
    .line 5
    const-wide v2, 0xfffffffffffffffL

    .line 6
    .line 7
    .line 8
    .line 9
    .line 10
    and-long/2addr v0, v2

    .line 11
    return-wide v0
.end method

.method public final d(Lacvx;)Ljava/lang/Object;
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v6, v0, Ladgb;->e:Ladbg;

    .line 4
    .line 5
    iget-object v1, v6, Ladbg;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v1, Ladgk;

    .line 8
    .line 9
    :goto_0
    invoke-virtual {v0}, Ladgb;->x()Z

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    if-nez v2, :cond_12

    .line 14
    .line 15
    iget-object v7, v0, Ladgb;->c:Ladbf;

    .line 16
    .line 17
    invoke-virtual {v7}, Ladbf;->b()J

    .line 18
    .line 19
    .line 20
    move-result-wide v3

    .line 21
    sget v2, Ladgd;->b:I

    .line 22
    .line 23
    int-to-long v8, v2

    .line 24
    div-long v10, v3, v8

    .line 25
    .line 26
    rem-long v12, v3, v8

    .line 27
    .line 28
    long-to-int v2, v12

    .line 29
    iget-wide v12, v1, Ladgk;->b:J

    .line 30
    .line 31
    cmp-long v5, v12, v10

    .line 32
    .line 33
    if-eqz v5, :cond_0

    .line 34
    .line 35
    invoke-virtual {v0, v10, v11, v1}, Ladgb;->o(JLadgk;)Ladgk;

    .line 36
    .line 37
    .line 38
    move-result-object v5

    .line 39
    if-eqz v5, :cond_1

    .line 40
    .line 41
    move-object v1, v5

    .line 42
    :cond_0
    const/4 v5, 0x0

    .line 43
    invoke-virtual/range {v0 .. v5}, Ladgb;->k(Ladgk;IJLjava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v5

    .line 47
    sget-object v10, Ladgd;->m:Ladme;

    .line 48
    .line 49
    const-string v11, "unexpected"

    .line 50
    .line 51
    if-eq v5, v10, :cond_11

    .line 52
    .line 53
    sget-object v12, Ladgd;->o:Ladme;

    .line 54
    .line 55
    if-ne v5, v12, :cond_2

    .line 56
    .line 57
    invoke-virtual/range {p0 .. p0}, Ladgb;->c()J

    .line 58
    .line 59
    .line 60
    move-result-wide v7

    .line 61
    cmp-long v0, v3, v7

    .line 62
    .line 63
    if-gez v0, :cond_1

    .line 64
    .line 65
    invoke-virtual {v1}, Ladla;->o()V

    .line 66
    .line 67
    .line 68
    :cond_1
    move-object/from16 v0, p0

    .line 69
    .line 70
    goto :goto_0

    .line 71
    :cond_2
    sget-object v13, Ladgd;->n:Ladme;

    .line 72
    .line 73
    if-ne v5, v13, :cond_f

    .line 74
    .line 75
    invoke-static/range {p1 .. p1}, Lzws;->D(Lacvx;)Lacvx;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    invoke-static {v0}, Ladcl;->s(Lacvx;)Ladbs;

    .line 80
    .line 81
    .line 82
    move-result-object v5

    .line 83
    move-object/from16 v0, p0

    .line 84
    .line 85
    :try_start_0
    invoke-virtual/range {v0 .. v5}, Ladgb;->k(Ladgk;IJLjava/lang/Object;)Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object v14

    .line 89
    if-ne v14, v10, :cond_3

    .line 90
    .line 91
    invoke-interface {v5, v1, v2}, Ladfk;->F(Ladla;I)V

    .line 92
    .line 93
    .line 94
    goto/16 :goto_6

    .line 95
    .line 96
    :cond_3
    const/4 v15, 0x0

    .line 97
    const/16 v16, 0x0

    .line 98
    .line 99
    if-ne v14, v12, :cond_d

    .line 100
    .line 101
    invoke-virtual {v0}, Ladgb;->c()J

    .line 102
    .line 103
    .line 104
    move-result-wide v17

    .line 105
    cmp-long v2, v3, v17

    .line 106
    .line 107
    if-gez v2, :cond_4

    .line 108
    .line 109
    invoke-virtual {v1}, Ladla;->o()V

    .line 110
    .line 111
    .line 112
    :cond_4
    iget-object v1, v6, Ladbg;->a:Ljava/lang/Object;

    .line 113
    .line 114
    check-cast v1, Ladgk;

    .line 115
    .line 116
    :goto_1
    invoke-virtual {v0}, Ladgb;->x()Z

    .line 117
    .line 118
    .line 119
    move-result v2

    .line 120
    if-eqz v2, :cond_5

    .line 121
    .line 122
    invoke-virtual {v0}, Ladgb;->m()Ljava/lang/Throwable;

    .line 123
    .line 124
    .line 125
    move-result-object v0

    .line 126
    new-instance v1, Lactl;

    .line 127
    .line 128
    invoke-direct {v1, v0}, Lactl;-><init>(Ljava/lang/Throwable;)V

    .line 129
    .line 130
    .line 131
    invoke-interface {v5, v1}, Lacvx;->dp(Ljava/lang/Object;)V

    .line 132
    .line 133
    .line 134
    goto/16 :goto_6

    .line 135
    .line 136
    :cond_5
    invoke-virtual {v7}, Ladbf;->b()J

    .line 137
    .line 138
    .line 139
    move-result-wide v3

    .line 140
    move-wide/from16 v17, v3

    .line 141
    .line 142
    div-long v2, v17, v8
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 143
    .line 144
    move-object v6, v5

    .line 145
    :try_start_1
    rem-long v4, v17, v8

    .line 146
    .line 147
    long-to-int v4, v4

    .line 148
    move v14, v4

    .line 149
    iget-wide v4, v1, Ladgk;->b:J

    .line 150
    .line 151
    cmp-long v4, v4, v2

    .line 152
    .line 153
    if-eqz v4, :cond_7

    .line 154
    .line 155
    invoke-virtual {v0, v2, v3, v1}, Ladgb;->o(JLadgk;)Ladgk;

    .line 156
    .line 157
    .line 158
    move-result-object v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 159
    if-eqz v2, :cond_6

    .line 160
    .line 161
    move-object v1, v2

    .line 162
    goto :goto_2

    .line 163
    :cond_6
    move-object v5, v6

    .line 164
    goto :goto_3

    .line 165
    :cond_7
    :goto_2
    move-object v5, v6

    .line 166
    move v2, v14

    .line 167
    move-wide/from16 v3, v17

    .line 168
    .line 169
    :try_start_2
    invoke-virtual/range {v0 .. v5}, Ladgb;->k(Ladgk;IJLjava/lang/Object;)Ljava/lang/Object;

    .line 170
    .line 171
    .line 172
    move-result-object v6

    .line 173
    move v14, v2

    .line 174
    move-wide/from16 v17, v3

    .line 175
    .line 176
    if-ne v6, v10, :cond_8

    .line 177
    .line 178
    invoke-interface {v5, v1, v14}, Ladfk;->F(Ladla;I)V

    .line 179
    .line 180
    .line 181
    goto :goto_6

    .line 182
    :cond_8
    if-ne v6, v12, :cond_a

    .line 183
    .line 184
    invoke-virtual {v0}, Ladgb;->c()J

    .line 185
    .line 186
    .line 187
    move-result-wide v2

    .line 188
    cmp-long v2, v17, v2

    .line 189
    .line 190
    if-gez v2, :cond_9

    .line 191
    .line 192
    invoke-virtual {v1}, Ladla;->o()V

    .line 193
    .line 194
    .line 195
    :cond_9
    :goto_3
    goto :goto_1

    .line 196
    :cond_a
    if-eq v6, v13, :cond_c

    .line 197
    .line 198
    invoke-virtual {v1}, Ladla;->o()V

    .line 199
    .line 200
    .line 201
    iget-object v1, v0, Ladgb;->a:Lacxs;

    .line 202
    .line 203
    if-eqz v1, :cond_b

    .line 204
    .line 205
    new-instance v1, Ladfw;

    .line 206
    .line 207
    invoke-direct {v1, v0, v15}, Ladfw;-><init>(Ljava/lang/Object;I)V

    .line 208
    .line 209
    .line 210
    goto :goto_4

    .line 211
    :cond_b
    move-object/from16 v1, v16

    .line 212
    .line 213
    :goto_4
    invoke-virtual {v5, v6, v1}, Ladbs;->h(Ljava/lang/Object;Lacxx;)V

    .line 214
    .line 215
    .line 216
    goto :goto_6

    .line 217
    :cond_c
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 218
    .line 219
    invoke-direct {v0, v11}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 220
    .line 221
    .line 222
    throw v0

    .line 223
    :catchall_0
    move-exception v0

    .line 224
    move-object v5, v6

    .line 225
    goto :goto_7

    .line 226
    :cond_d
    invoke-virtual {v1}, Ladla;->o()V

    .line 227
    .line 228
    .line 229
    iget-object v1, v0, Ladgb;->a:Lacxs;

    .line 230
    .line 231
    if-eqz v1, :cond_e

    .line 232
    .line 233
    new-instance v1, Ladfw;

    .line 234
    .line 235
    invoke-direct {v1, v0, v15}, Ladfw;-><init>(Ljava/lang/Object;I)V

    .line 236
    .line 237
    .line 238
    goto :goto_5

    .line 239
    :cond_e
    move-object/from16 v1, v16

    .line 240
    .line 241
    :goto_5
    invoke-virtual {v5, v14, v1}, Ladbs;->h(Ljava/lang/Object;Lacxx;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 242
    .line 243
    .line 244
    :goto_6
    invoke-virtual {v5}, Ladbs;->n()Ljava/lang/Object;

    .line 245
    .line 246
    .line 247
    move-result-object v5

    .line 248
    sget-object v0, Lacwf;->a:Lacwf;

    .line 249
    .line 250
    if-ne v5, v0, :cond_10

    .line 251
    .line 252
    if-nez p1, :cond_10

    .line 253
    .line 254
    const-string v0, "frame"

    .line 255
    .line 256
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 257
    .line 258
    .line 259
    goto :goto_8

    .line 260
    :catchall_1
    move-exception v0

    .line 261
    :goto_7
    invoke-virtual {v5}, Ladbs;->C()V

    .line 262
    .line 263
    .line 264
    throw v0

    .line 265
    :cond_f
    invoke-virtual {v1}, Ladla;->o()V

    .line 266
    .line 267
    .line 268
    :cond_10
    :goto_8
    return-object v5

    .line 269
    :cond_11
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 270
    .line 271
    invoke-direct {v0, v11}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 272
    .line 273
    .line 274
    throw v0

    .line 275
    :cond_12
    invoke-virtual {v0}, Ladgb;->m()Ljava/lang/Throwable;

    .line 276
    .line 277
    .line 278
    move-result-object v0

    .line 279
    invoke-static {v0}, Ladmd;->b(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 280
    .line 281
    .line 282
    move-result-object v0

    .line 283
    throw v0
.end method

.method public final e(Lacvx;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Ladgb;->f(Ladgb;Lacvx;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final g(Ladgk;IJLacvx;)Ljava/lang/Object;
    .locals 15

    .line 1
    move-object/from16 v0, p5

    .line 2
    .line 3
    instance-of v1, v0, Ladga;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    move-object v1, v0

    .line 8
    check-cast v1, Ladga;

    .line 9
    .line 10
    iget v2, v1, Ladga;->c:I

    .line 11
    .line 12
    const/high16 v3, -0x80000000

    .line 13
    .line 14
    and-int v4, v2, v3

    .line 15
    .line 16
    if-eqz v4, :cond_0

    .line 17
    .line 18
    sub-int/2addr v2, v3

    .line 19
    iput v2, v1, Ladga;->c:I

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    new-instance v1, Ladga;

    .line 23
    .line 24
    invoke-direct {v1, p0, v0}, Ladga;-><init>(Ladgb;Lacvx;)V

    .line 25
    .line 26
    .line 27
    :goto_0
    iget-object v0, v1, Ladga;->a:Ljava/lang/Object;

    .line 28
    .line 29
    sget-object v2, Lacwf;->a:Lacwf;

    .line 30
    .line 31
    iget v3, v1, Ladga;->c:I

    .line 32
    .line 33
    const/4 v4, 0x1

    .line 34
    if-eqz v3, :cond_2

    .line 35
    .line 36
    if-ne v3, v4, :cond_1

    .line 37
    .line 38
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    goto/16 :goto_6

    .line 42
    .line 43
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 44
    .line 45
    const-string v0, "call to \'resume\' before \'invoke\' with coroutine"

    .line 46
    .line 47
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    throw p0

    .line 51
    :cond_2
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    iput v4, v1, Ladga;->c:I

    .line 55
    .line 56
    invoke-static {v1}, Lzws;->D(Lacvx;)Lacvx;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    invoke-static {v0}, Ladcl;->s(Lacvx;)Ladbs;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    :try_start_0
    new-instance v8, Ladgq;

    .line 65
    .line 66
    invoke-direct {v8, v1}, Ladgq;-><init>(Ladbs;)V

    .line 67
    .line 68
    .line 69
    move-object v3, p0

    .line 70
    move-object/from16 v4, p1

    .line 71
    .line 72
    move/from16 v5, p2

    .line 73
    .line 74
    move-wide/from16 v6, p3

    .line 75
    .line 76
    invoke-virtual/range {v3 .. v8}, Ladgb;->k(Ladgk;IJLjava/lang/Object;)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    sget-object v9, Ladgd;->m:Ladme;

    .line 81
    .line 82
    move-object/from16 v4, p1

    .line 83
    .line 84
    if-ne v0, v9, :cond_3

    .line 85
    .line 86
    move/from16 v5, p2

    .line 87
    .line 88
    invoke-interface {v8, v4, v5}, Ladfk;->F(Ladla;I)V

    .line 89
    .line 90
    .line 91
    goto/16 :goto_5

    .line 92
    .line 93
    :cond_3
    sget-object v10, Ladgd;->o:Ladme;

    .line 94
    .line 95
    if-ne v0, v10, :cond_d

    .line 96
    .line 97
    invoke-virtual {p0}, Ladgb;->c()J

    .line 98
    .line 99
    .line 100
    move-result-wide v5

    .line 101
    cmp-long v0, p3, v5

    .line 102
    .line 103
    if-gez v0, :cond_4

    .line 104
    .line 105
    invoke-virtual {v4}, Ladla;->o()V

    .line 106
    .line 107
    .line 108
    :cond_4
    iget-object v0, p0, Ladgb;->e:Ladbg;

    .line 109
    .line 110
    iget-object v0, v0, Ladbg;->a:Ljava/lang/Object;

    .line 111
    .line 112
    check-cast v0, Ladgk;

    .line 113
    .line 114
    :goto_1
    invoke-virtual {p0}, Ladgb;->x()Z

    .line 115
    .line 116
    .line 117
    move-result v4

    .line 118
    if-eqz v4, :cond_5

    .line 119
    .line 120
    invoke-virtual {p0}, Ladgb;->l()Ljava/lang/Throwable;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    new-instance v0, Ladgh;

    .line 125
    .line 126
    invoke-direct {v0, p0}, Ladgh;-><init>(Ljava/lang/Throwable;)V

    .line 127
    .line 128
    .line 129
    new-instance p0, Ladgj;

    .line 130
    .line 131
    invoke-direct {p0, v0}, Ladgj;-><init>(Ljava/lang/Object;)V

    .line 132
    .line 133
    .line 134
    invoke-interface {v1, p0}, Lacvx;->dp(Ljava/lang/Object;)V

    .line 135
    .line 136
    .line 137
    goto/16 :goto_5

    .line 138
    .line 139
    :cond_5
    iget-object v4, p0, Ladgb;->c:Ladbf;

    .line 140
    .line 141
    invoke-virtual {v4}, Ladbf;->b()J

    .line 142
    .line 143
    .line 144
    move-result-wide v6

    .line 145
    sget v4, Ladgd;->b:I

    .line 146
    .line 147
    int-to-long v4, v4

    .line 148
    div-long v13, v6, v4

    .line 149
    .line 150
    rem-long v4, v6, v4

    .line 151
    .line 152
    long-to-int v5, v4

    .line 153
    iget-wide v11, v0, Ladgk;->b:J

    .line 154
    .line 155
    cmp-long v4, v11, v13

    .line 156
    .line 157
    if-eqz v4, :cond_6

    .line 158
    .line 159
    invoke-virtual {p0, v13, v14, v0}, Ladgb;->o(JLadgk;)Ladgk;

    .line 160
    .line 161
    .line 162
    move-result-object v4

    .line 163
    if-eqz v4, :cond_9

    .line 164
    .line 165
    goto :goto_2

    .line 166
    :cond_6
    move-object v4, v0

    .line 167
    :goto_2
    move-object v3, p0

    .line 168
    invoke-virtual/range {v3 .. v8}, Ladgb;->k(Ladgk;IJLjava/lang/Object;)Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object v0

    .line 172
    if-ne v0, v9, :cond_7

    .line 173
    .line 174
    invoke-interface {v8, v4, v5}, Ladfk;->F(Ladla;I)V

    .line 175
    .line 176
    .line 177
    goto :goto_5

    .line 178
    :cond_7
    if-ne v0, v10, :cond_a

    .line 179
    .line 180
    invoke-virtual {p0}, Ladgb;->c()J

    .line 181
    .line 182
    .line 183
    move-result-wide v11

    .line 184
    cmp-long v0, v6, v11

    .line 185
    .line 186
    if-gez v0, :cond_8

    .line 187
    .line 188
    invoke-virtual {v4}, Ladla;->o()V

    .line 189
    .line 190
    .line 191
    :cond_8
    move-object v0, v4

    .line 192
    :cond_9
    goto :goto_1

    .line 193
    :cond_a
    sget-object v5, Ladgd;->n:Ladme;

    .line 194
    .line 195
    if-eq v0, v5, :cond_c

    .line 196
    .line 197
    invoke-virtual {v4}, Ladla;->o()V

    .line 198
    .line 199
    .line 200
    new-instance v4, Ladgj;

    .line 201
    .line 202
    invoke-direct {v4, v0}, Ladgj;-><init>(Ljava/lang/Object;)V

    .line 203
    .line 204
    .line 205
    iget-object v0, p0, Ladgb;->a:Lacxs;

    .line 206
    .line 207
    if-eqz v0, :cond_b

    .line 208
    .line 209
    new-instance v0, Ladfw;

    .line 210
    .line 211
    const/4 v5, 0x2

    .line 212
    const/4 v6, 0x0

    .line 213
    invoke-direct {v0, p0, v5, v6}, Ladfw;-><init>(Ljava/lang/Object;I[C)V

    .line 214
    .line 215
    .line 216
    goto :goto_3

    .line 217
    :cond_b
    const/4 v12, 0x0

    .line 218
    goto :goto_4

    .line 219
    :cond_c
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 220
    .line 221
    const-string v0, "unexpected"

    .line 222
    .line 223
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 224
    .line 225
    .line 226
    throw p0

    .line 227
    :cond_d
    invoke-virtual {v4}, Ladla;->o()V

    .line 228
    .line 229
    .line 230
    new-instance v4, Ladgj;

    .line 231
    .line 232
    invoke-direct {v4, v0}, Ladgj;-><init>(Ljava/lang/Object;)V

    .line 233
    .line 234
    .line 235
    iget-object v0, p0, Ladgb;->a:Lacxs;

    .line 236
    .line 237
    if-eqz v0, :cond_e

    .line 238
    .line 239
    new-instance v0, Ladfw;

    .line 240
    .line 241
    const/4 v5, 0x2

    .line 242
    const/4 v6, 0x0

    .line 243
    invoke-direct {v0, p0, v5, v6}, Ladfw;-><init>(Ljava/lang/Object;I[C)V

    .line 244
    .line 245
    .line 246
    :goto_3
    move-object v12, v0

    .line 247
    goto :goto_4

    .line 248
    :cond_e
    const/4 v6, 0x0

    .line 249
    move-object v12, v6

    .line 250
    :goto_4
    invoke-virtual {v1, v4, v12}, Ladbs;->h(Ljava/lang/Object;Lacxx;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 251
    .line 252
    .line 253
    :goto_5
    invoke-virtual {v1}, Ladbs;->n()Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    move-result-object v0

    .line 257
    if-eq v0, v2, :cond_f

    .line 258
    .line 259
    :goto_6
    check-cast v0, Ladgj;

    .line 260
    .line 261
    iget-object v2, v0, Ladgj;->b:Ljava/lang/Object;

    .line 262
    .line 263
    :cond_f
    return-object v2

    .line 264
    :catchall_0
    move-exception v0

    .line 265
    move-object p0, v0

    .line 266
    invoke-virtual {v1}, Ladbs;->C()V

    .line 267
    .line 268
    .line 269
    throw p0
.end method

.method public h(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v8, v0, Ladgb;->d:Ladbg;

    .line 4
    .line 5
    iget-object v1, v8, Ladbg;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v1, Ladgk;

    .line 8
    .line 9
    :goto_0
    iget-object v9, v0, Ladgb;->b:Ladbf;

    .line 10
    .line 11
    invoke-virtual {v9}, Ladbf;->b()J

    .line 12
    .line 13
    .line 14
    move-result-wide v2

    .line 15
    const-wide v10, 0xfffffffffffffffL

    .line 16
    .line 17
    .line 18
    .line 19
    .line 20
    and-long v4, v2, v10

    .line 21
    .line 22
    const/4 v12, 0x0

    .line 23
    invoke-virtual {v0, v2, v3, v12}, Ladgb;->w(JZ)Z

    .line 24
    .line 25
    .line 26
    move-result v7

    .line 27
    sget v2, Ladgd;->b:I

    .line 28
    .line 29
    int-to-long v13, v2

    .line 30
    div-long v2, v4, v13

    .line 31
    .line 32
    move-wide v15, v10

    .line 33
    rem-long v10, v4, v13

    .line 34
    .line 35
    long-to-int v6, v10

    .line 36
    iget-wide v10, v1, Ladgk;->b:J

    .line 37
    .line 38
    cmp-long v10, v10, v2

    .line 39
    .line 40
    if-eqz v10, :cond_1

    .line 41
    .line 42
    invoke-virtual {v0, v2, v3, v1}, Ladgb;->p(JLadgk;)Ladgk;

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    if-nez v2, :cond_0

    .line 47
    .line 48
    if-eqz v7, :cond_2

    .line 49
    .line 50
    invoke-direct/range {p0 .. p2}, Ladgb;->E(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    sget-object v1, Lacwf;->a:Lacwf;

    .line 55
    .line 56
    if-ne v0, v1, :cond_19

    .line 57
    .line 58
    return-object v0

    .line 59
    :cond_0
    move-object v1, v2

    .line 60
    :cond_1
    move v2, v6

    .line 61
    const/4 v6, 0x0

    .line 62
    move-object/from16 v3, p1

    .line 63
    .line 64
    invoke-virtual/range {v0 .. v7}, Ladgb;->a(Ladgk;ILjava/lang/Object;JLjava/lang/Object;Z)I

    .line 65
    .line 66
    .line 67
    move-result v6

    .line 68
    if-eqz v6, :cond_18

    .line 69
    .line 70
    const/4 v10, 0x1

    .line 71
    if-eq v6, v10, :cond_19

    .line 72
    .line 73
    const/4 v11, 0x2

    .line 74
    if-eq v6, v11, :cond_16

    .line 75
    .line 76
    const/4 v0, 0x3

    .line 77
    const/4 v3, 0x4

    .line 78
    if-eq v6, v0, :cond_5

    .line 79
    .line 80
    if-eq v6, v3, :cond_3

    .line 81
    .line 82
    invoke-virtual {v1}, Ladla;->o()V

    .line 83
    .line 84
    .line 85
    :cond_2
    move-object/from16 v0, p0

    .line 86
    .line 87
    goto :goto_0

    .line 88
    :cond_3
    invoke-virtual/range {p0 .. p0}, Ladgb;->b()J

    .line 89
    .line 90
    .line 91
    move-result-wide v2

    .line 92
    cmp-long v0, v4, v2

    .line 93
    .line 94
    if-gez v0, :cond_4

    .line 95
    .line 96
    invoke-virtual {v1}, Ladla;->o()V

    .line 97
    .line 98
    .line 99
    :cond_4
    invoke-direct/range {p0 .. p2}, Ladgb;->E(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    sget-object v1, Lacwf;->a:Lacwf;

    .line 104
    .line 105
    if-ne v0, v1, :cond_19

    .line 106
    .line 107
    return-object v0

    .line 108
    :cond_5
    invoke-static/range {p2 .. p2}, Lzws;->D(Lacvx;)Lacvx;

    .line 109
    .line 110
    .line 111
    move-result-object v6

    .line 112
    invoke-static {v6}, Ladcl;->s(Lacvx;)Ladbs;

    .line 113
    .line 114
    .line 115
    move-result-object v6

    .line 116
    const/4 v7, 0x0

    .line 117
    move-object/from16 v0, p0

    .line 118
    .line 119
    move-wide/from16 v17, v15

    .line 120
    .line 121
    move v15, v3

    .line 122
    move-object/from16 v3, p1

    .line 123
    .line 124
    :try_start_0
    invoke-virtual/range {v0 .. v7}, Ladgb;->a(Ladgk;ILjava/lang/Object;JLjava/lang/Object;Z)I

    .line 125
    .line 126
    .line 127
    move-result v7
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 128
    if-eqz v7, :cond_13

    .line 129
    .line 130
    if-eq v7, v10, :cond_12

    .line 131
    .line 132
    if-eq v7, v11, :cond_11

    .line 133
    .line 134
    if-eq v7, v15, :cond_f

    .line 135
    .line 136
    const/4 v2, 0x5

    .line 137
    const-string v4, "unexpected"

    .line 138
    .line 139
    if-ne v7, v2, :cond_e

    .line 140
    .line 141
    :try_start_1
    invoke-virtual {v1}, Ladla;->o()V

    .line 142
    .line 143
    .line 144
    iget-object v1, v8, Ladbg;->a:Ljava/lang/Object;

    .line 145
    .line 146
    check-cast v1, Ladgk;

    .line 147
    .line 148
    :goto_1
    invoke-virtual {v9}, Ladbf;->b()J

    .line 149
    .line 150
    .line 151
    move-result-wide v7

    .line 152
    and-long v19, v7, v17

    .line 153
    .line 154
    invoke-virtual {v0, v7, v8, v12}, Ladgb;->w(JZ)Z

    .line 155
    .line 156
    .line 157
    move-result v7

    .line 158
    move-wide/from16 v21, v13

    .line 159
    .line 160
    div-long v12, v19, v21

    .line 161
    .line 162
    move-object v14, v9

    .line 163
    rem-long v8, v19, v21

    .line 164
    .line 165
    long-to-int v2, v8

    .line 166
    iget-wide v8, v1, Ladgk;->b:J

    .line 167
    .line 168
    cmp-long v5, v8, v12

    .line 169
    .line 170
    if-eqz v5, :cond_7

    .line 171
    .line 172
    invoke-virtual {v0, v12, v13, v1}, Ladgb;->p(JLadgk;)Ladgk;

    .line 173
    .line 174
    .line 175
    move-result-object v5

    .line 176
    if-nez v5, :cond_6

    .line 177
    .line 178
    if-nez v7, :cond_10

    .line 179
    .line 180
    move-object v8, v4

    .line 181
    goto :goto_2

    .line 182
    :cond_6
    move-object v1, v5

    .line 183
    :cond_7
    move-object v8, v4

    .line 184
    move-wide/from16 v4, v19

    .line 185
    .line 186
    invoke-virtual/range {v0 .. v7}, Ladgb;->a(Ladgk;ILjava/lang/Object;JLjava/lang/Object;Z)I

    .line 187
    .line 188
    .line 189
    move-result v9

    .line 190
    if-eqz v9, :cond_d

    .line 191
    .line 192
    if-eq v9, v10, :cond_c

    .line 193
    .line 194
    if-eq v9, v11, :cond_a

    .line 195
    .line 196
    const/4 v12, 0x3

    .line 197
    if-eq v9, v12, :cond_9

    .line 198
    .line 199
    if-eq v9, v15, :cond_8

    .line 200
    .line 201
    invoke-virtual {v1}, Ladla;->o()V

    .line 202
    .line 203
    .line 204
    :goto_2
    move-object v4, v8

    .line 205
    move-object v9, v14

    .line 206
    move-wide/from16 v13, v21

    .line 207
    .line 208
    const/4 v12, 0x0

    .line 209
    goto :goto_1

    .line 210
    :cond_8
    invoke-virtual {v0}, Ladgb;->b()J

    .line 211
    .line 212
    .line 213
    move-result-wide v7

    .line 214
    cmp-long v2, v4, v7

    .line 215
    .line 216
    if-gez v2, :cond_10

    .line 217
    .line 218
    invoke-virtual {v1}, Ladla;->o()V

    .line 219
    .line 220
    .line 221
    goto :goto_3

    .line 222
    :cond_9
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 223
    .line 224
    invoke-direct {v0, v8}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 225
    .line 226
    .line 227
    throw v0

    .line 228
    :cond_a
    if-eqz v7, :cond_b

    .line 229
    .line 230
    invoke-virtual {v1}, Ladla;->r()V

    .line 231
    .line 232
    .line 233
    goto :goto_3

    .line 234
    :cond_b
    invoke-static {v6, v1, v2}, Ladgb;->P(Ladfk;Ladgk;I)V

    .line 235
    .line 236
    .line 237
    goto :goto_5

    .line 238
    :cond_c
    sget-object v0, Lactx;->a:Lactx;

    .line 239
    .line 240
    goto :goto_4

    .line 241
    :cond_d
    invoke-virtual {v1}, Ladla;->o()V

    .line 242
    .line 243
    .line 244
    sget-object v0, Lactx;->a:Lactx;

    .line 245
    .line 246
    goto :goto_4

    .line 247
    :cond_e
    move-object v8, v4

    .line 248
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 249
    .line 250
    invoke-direct {v0, v8}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 251
    .line 252
    .line 253
    throw v0

    .line 254
    :cond_f
    invoke-virtual {v0}, Ladgb;->b()J

    .line 255
    .line 256
    .line 257
    move-result-wide v7

    .line 258
    cmp-long v2, v4, v7

    .line 259
    .line 260
    if-gez v2, :cond_10

    .line 261
    .line 262
    invoke-virtual {v1}, Ladla;->o()V

    .line 263
    .line 264
    .line 265
    :cond_10
    :goto_3
    invoke-direct {v0, v3, v6}, Ladgb;->J(Ljava/lang/Object;Ladbr;)V

    .line 266
    .line 267
    .line 268
    goto :goto_5

    .line 269
    :cond_11
    invoke-static {v6, v1, v2}, Ladgb;->P(Ladfk;Ladgk;I)V

    .line 270
    .line 271
    .line 272
    goto :goto_5

    .line 273
    :cond_12
    sget-object v0, Lactx;->a:Lactx;

    .line 274
    .line 275
    goto :goto_4

    .line 276
    :cond_13
    invoke-virtual {v1}, Ladla;->o()V

    .line 277
    .line 278
    .line 279
    sget-object v0, Lactx;->a:Lactx;

    .line 280
    .line 281
    :goto_4
    invoke-interface {v6, v0}, Lacvx;->dp(Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 282
    .line 283
    .line 284
    :goto_5
    invoke-virtual {v6}, Ladbs;->n()Ljava/lang/Object;

    .line 285
    .line 286
    .line 287
    move-result-object v0

    .line 288
    sget-object v1, Lacwf;->a:Lacwf;

    .line 289
    .line 290
    if-ne v0, v1, :cond_14

    .line 291
    .line 292
    if-nez p2, :cond_14

    .line 293
    .line 294
    const-string v2, "frame"

    .line 295
    .line 296
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 297
    .line 298
    .line 299
    :cond_14
    if-eq v0, v1, :cond_15

    .line 300
    .line 301
    sget-object v0, Lactx;->a:Lactx;

    .line 302
    .line 303
    :cond_15
    if-ne v0, v1, :cond_19

    .line 304
    .line 305
    goto :goto_7

    .line 306
    :catchall_0
    move-exception v0

    .line 307
    invoke-virtual {v6}, Ladbs;->C()V

    .line 308
    .line 309
    .line 310
    throw v0

    .line 311
    :cond_16
    move-object/from16 v0, p0

    .line 312
    .line 313
    move-object/from16 v3, p1

    .line 314
    .line 315
    if-eqz v7, :cond_17

    .line 316
    .line 317
    invoke-virtual {v1}, Ladla;->r()V

    .line 318
    .line 319
    .line 320
    invoke-direct/range {p0 .. p2}, Ladgb;->E(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 321
    .line 322
    .line 323
    move-result-object v0

    .line 324
    sget-object v1, Lacwf;->a:Lacwf;

    .line 325
    .line 326
    if-ne v0, v1, :cond_19

    .line 327
    .line 328
    goto :goto_7

    .line 329
    :cond_17
    sget-boolean v0, Ladck;->a:Z

    .line 330
    .line 331
    goto :goto_6

    .line 332
    :cond_18
    invoke-virtual {v1}, Ladla;->o()V

    .line 333
    .line 334
    .line 335
    :cond_19
    :goto_6
    sget-object v0, Lactx;->a:Lactx;

    .line 336
    .line 337
    :goto_7
    return-object v0
.end method

.method public final i()Ljava/lang/Object;
    .locals 10

    .line 1
    iget-object v0, p0, Ladgb;->c:Ladbf;

    .line 2
    .line 3
    iget-wide v1, v0, Ladbf;->b:J

    .line 4
    .line 5
    iget-object v3, p0, Ladgb;->b:Ladbf;

    .line 6
    .line 7
    iget-wide v3, v3, Ladbf;->b:J

    .line 8
    .line 9
    const/4 v5, 0x1

    .line 10
    invoke-virtual {p0, v3, v4, v5}, Ladgb;->w(JZ)Z

    .line 11
    .line 12
    .line 13
    move-result v5

    .line 14
    if-eqz v5, :cond_0

    .line 15
    .line 16
    invoke-virtual {p0}, Ladgb;->l()Ljava/lang/Throwable;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    new-instance v0, Ladgh;

    .line 21
    .line 22
    invoke-direct {v0, p0}, Ladgh;-><init>(Ljava/lang/Throwable;)V

    .line 23
    .line 24
    .line 25
    goto :goto_3

    .line 26
    :cond_0
    const-wide v5, 0xfffffffffffffffL

    .line 27
    .line 28
    .line 29
    .line 30
    .line 31
    and-long/2addr v3, v5

    .line 32
    cmp-long v1, v1, v3

    .line 33
    .line 34
    if-ltz v1, :cond_1

    .line 35
    .line 36
    sget-object v0, Ladgj;->a:Ladgi;

    .line 37
    .line 38
    goto :goto_3

    .line 39
    :cond_1
    iget-object v1, p0, Ladgb;->e:Ladbg;

    .line 40
    .line 41
    sget-object v7, Ladgd;->k:Ladme;

    .line 42
    .line 43
    iget-object v1, v1, Ladbg;->a:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast v1, Ladgk;

    .line 46
    .line 47
    :goto_0
    invoke-virtual {p0}, Ladgb;->x()Z

    .line 48
    .line 49
    .line 50
    move-result v2

    .line 51
    if-eqz v2, :cond_2

    .line 52
    .line 53
    invoke-virtual {p0}, Ladgb;->l()Ljava/lang/Throwable;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    new-instance v0, Ladgh;

    .line 58
    .line 59
    invoke-direct {v0, p0}, Ladgh;-><init>(Ljava/lang/Throwable;)V

    .line 60
    .line 61
    .line 62
    goto :goto_3

    .line 63
    :cond_2
    invoke-virtual {v0}, Ladbf;->b()J

    .line 64
    .line 65
    .line 66
    move-result-wide v5

    .line 67
    sget v2, Ladgd;->b:I

    .line 68
    .line 69
    int-to-long v2, v2

    .line 70
    div-long v8, v5, v2

    .line 71
    .line 72
    rem-long v2, v5, v2

    .line 73
    .line 74
    long-to-int v4, v2

    .line 75
    iget-wide v2, v1, Ladgk;->b:J

    .line 76
    .line 77
    cmp-long v2, v2, v8

    .line 78
    .line 79
    if-eqz v2, :cond_4

    .line 80
    .line 81
    invoke-virtual {p0, v8, v9, v1}, Ladgb;->o(JLadgk;)Ladgk;

    .line 82
    .line 83
    .line 84
    move-result-object v2

    .line 85
    if-eqz v2, :cond_3

    .line 86
    .line 87
    move-object v3, v2

    .line 88
    goto :goto_1

    .line 89
    :cond_3
    move-object v2, p0

    .line 90
    goto :goto_2

    .line 91
    :cond_4
    move-object v3, v1

    .line 92
    :goto_1
    move-object v2, p0

    .line 93
    invoke-virtual/range {v2 .. v7}, Ladgb;->k(Ladgk;IJLjava/lang/Object;)Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    move-object v1, v3

    .line 98
    sget-object v3, Ladgd;->m:Ladme;

    .line 99
    .line 100
    if-ne p0, v3, :cond_5

    .line 101
    .line 102
    invoke-virtual {v2, v5, v6}, Ladgb;->s(J)V

    .line 103
    .line 104
    .line 105
    invoke-virtual {v1}, Ladla;->r()V

    .line 106
    .line 107
    .line 108
    sget-object v0, Ladgj;->a:Ladgi;

    .line 109
    .line 110
    goto :goto_3

    .line 111
    :cond_5
    sget-object v3, Ladgd;->o:Ladme;

    .line 112
    .line 113
    if-ne p0, v3, :cond_7

    .line 114
    .line 115
    invoke-virtual {v2}, Ladgb;->c()J

    .line 116
    .line 117
    .line 118
    move-result-wide v3

    .line 119
    cmp-long p0, v5, v3

    .line 120
    .line 121
    if-gez p0, :cond_6

    .line 122
    .line 123
    invoke-virtual {v1}, Ladla;->o()V

    .line 124
    .line 125
    .line 126
    :cond_6
    :goto_2
    move-object p0, v2

    .line 127
    goto :goto_0

    .line 128
    :cond_7
    sget-object v0, Ladgd;->n:Ladme;

    .line 129
    .line 130
    if-eq p0, v0, :cond_8

    .line 131
    .line 132
    invoke-virtual {v1}, Ladla;->o()V

    .line 133
    .line 134
    .line 135
    move-object v0, p0

    .line 136
    :goto_3
    return-object v0

    .line 137
    :cond_8
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 138
    .line 139
    const-string v0, "unexpected"

    .line 140
    .line 141
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    throw p0
.end method

.method public j(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v8, v0, Ladgb;->b:Ladbf;

    .line 4
    .line 5
    iget-wide v1, v8, Ladbf;->b:J

    .line 6
    .line 7
    const/4 v9, 0x0

    .line 8
    invoke-virtual {v0, v1, v2, v9}, Ladgb;->w(JZ)Z

    .line 9
    .line 10
    .line 11
    move-result v3

    .line 12
    const-wide v10, 0xfffffffffffffffL

    .line 13
    .line 14
    .line 15
    .line 16
    .line 17
    if-nez v3, :cond_0

    .line 18
    .line 19
    and-long/2addr v1, v10

    .line 20
    invoke-direct {v0, v1, v2}, Ladgb;->L(J)Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    if-nez v1, :cond_0

    .line 25
    .line 26
    sget-object v0, Ladgj;->a:Ladgi;

    .line 27
    .line 28
    return-object v0

    .line 29
    :cond_0
    iget-object v1, v0, Ladgb;->d:Ladbg;

    .line 30
    .line 31
    sget-object v6, Ladgd;->j:Ladme;

    .line 32
    .line 33
    iget-object v1, v1, Ladbg;->a:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast v1, Ladgk;

    .line 36
    .line 37
    :goto_0
    invoke-virtual {v8}, Ladbf;->b()J

    .line 38
    .line 39
    .line 40
    move-result-wide v2

    .line 41
    and-long v4, v2, v10

    .line 42
    .line 43
    invoke-virtual {v0, v2, v3, v9}, Ladgb;->w(JZ)Z

    .line 44
    .line 45
    .line 46
    move-result v7

    .line 47
    sget v2, Ladgd;->b:I

    .line 48
    .line 49
    int-to-long v2, v2

    .line 50
    div-long v12, v4, v2

    .line 51
    .line 52
    rem-long v2, v4, v2

    .line 53
    .line 54
    long-to-int v2, v2

    .line 55
    iget-wide v14, v1, Ladgk;->b:J

    .line 56
    .line 57
    cmp-long v3, v14, v12

    .line 58
    .line 59
    if-eqz v3, :cond_2

    .line 60
    .line 61
    invoke-virtual {v0, v12, v13, v1}, Ladgb;->p(JLadgk;)Ladgk;

    .line 62
    .line 63
    .line 64
    move-result-object v3

    .line 65
    if-nez v3, :cond_1

    .line 66
    .line 67
    if-eqz v7, :cond_3

    .line 68
    .line 69
    invoke-virtual {v0}, Ladgb;->n()Ljava/lang/Throwable;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    new-instance v1, Ladgh;

    .line 74
    .line 75
    invoke-direct {v1, v0}, Ladgh;-><init>(Ljava/lang/Throwable;)V

    .line 76
    .line 77
    .line 78
    goto :goto_1

    .line 79
    :cond_1
    move-object v1, v3

    .line 80
    :cond_2
    move-object/from16 v3, p1

    .line 81
    .line 82
    invoke-virtual/range {v0 .. v7}, Ladgb;->a(Ladgk;ILjava/lang/Object;JLjava/lang/Object;Z)I

    .line 83
    .line 84
    .line 85
    move-result v2

    .line 86
    if-eqz v2, :cond_a

    .line 87
    .line 88
    const/4 v0, 0x1

    .line 89
    if-eq v2, v0, :cond_9

    .line 90
    .line 91
    const/4 v0, 0x2

    .line 92
    if-eq v2, v0, :cond_7

    .line 93
    .line 94
    const/4 v0, 0x3

    .line 95
    if-eq v2, v0, :cond_6

    .line 96
    .line 97
    const/4 v0, 0x4

    .line 98
    if-eq v2, v0, :cond_4

    .line 99
    .line 100
    invoke-virtual {v1}, Ladla;->o()V

    .line 101
    .line 102
    .line 103
    :cond_3
    move-object/from16 v0, p0

    .line 104
    .line 105
    goto :goto_0

    .line 106
    :cond_4
    invoke-virtual/range {p0 .. p0}, Ladgb;->b()J

    .line 107
    .line 108
    .line 109
    move-result-wide v2

    .line 110
    cmp-long v0, v4, v2

    .line 111
    .line 112
    if-gez v0, :cond_5

    .line 113
    .line 114
    invoke-virtual {v1}, Ladla;->o()V

    .line 115
    .line 116
    .line 117
    :cond_5
    invoke-virtual/range {p0 .. p0}, Ladgb;->n()Ljava/lang/Throwable;

    .line 118
    .line 119
    .line 120
    move-result-object v0

    .line 121
    new-instance v1, Ladgh;

    .line 122
    .line 123
    invoke-direct {v1, v0}, Ladgh;-><init>(Ljava/lang/Throwable;)V

    .line 124
    .line 125
    .line 126
    goto :goto_1

    .line 127
    :cond_6
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 128
    .line 129
    const-string v1, "unexpected"

    .line 130
    .line 131
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 132
    .line 133
    .line 134
    throw v0

    .line 135
    :cond_7
    if-eqz v7, :cond_8

    .line 136
    .line 137
    invoke-virtual {v1}, Ladla;->r()V

    .line 138
    .line 139
    .line 140
    invoke-virtual/range {p0 .. p0}, Ladgb;->n()Ljava/lang/Throwable;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    new-instance v1, Ladgh;

    .line 145
    .line 146
    invoke-direct {v1, v0}, Ladgh;-><init>(Ljava/lang/Throwable;)V

    .line 147
    .line 148
    .line 149
    :goto_1
    move-object v0, v1

    .line 150
    goto :goto_2

    .line 151
    :cond_8
    invoke-virtual {v1}, Ladla;->r()V

    .line 152
    .line 153
    .line 154
    sget-object v0, Ladgj;->a:Ladgi;

    .line 155
    .line 156
    goto :goto_2

    .line 157
    :cond_9
    sget-object v0, Lactx;->a:Lactx;

    .line 158
    .line 159
    goto :goto_2

    .line 160
    :cond_a
    invoke-virtual {v1}, Ladla;->o()V

    .line 161
    .line 162
    .line 163
    sget-object v0, Lactx;->a:Lactx;

    .line 164
    .line 165
    :goto_2
    return-object v0
.end method

.method public final k(Ladgk;IJLjava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    invoke-virtual {p1, p2}, Ladgk;->d(I)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-wide v1, 0xfffffffffffffffL

    .line 6
    .line 7
    .line 8
    .line 9
    .line 10
    if-nez v0, :cond_1

    .line 11
    .line 12
    iget-object v0, p0, Ladgb;->b:Ladbf;

    .line 13
    .line 14
    iget-wide v3, v0, Ladbf;->b:J

    .line 15
    .line 16
    and-long/2addr v3, v1

    .line 17
    cmp-long v0, p3, v3

    .line 18
    .line 19
    if-ltz v0, :cond_2

    .line 20
    .line 21
    if-nez p5, :cond_0

    .line 22
    .line 23
    sget-object p0, Ladgd;->n:Ladme;

    .line 24
    .line 25
    return-object p0

    .line 26
    :cond_0
    const/4 v0, 0x0

    .line 27
    invoke-virtual {p1, p2, v0, p5}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    if-eqz v0, :cond_2

    .line 32
    .line 33
    invoke-direct {p0}, Ladgb;->G()V

    .line 34
    .line 35
    .line 36
    sget-object p0, Ladgd;->m:Ladme;

    .line 37
    .line 38
    return-object p0

    .line 39
    :cond_1
    sget-object v3, Ladgd;->d:Ladme;

    .line 40
    .line 41
    if-ne v0, v3, :cond_2

    .line 42
    .line 43
    sget-object v3, Ladgd;->i:Ladme;

    .line 44
    .line 45
    invoke-virtual {p1, p2, v0, v3}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    if-eqz v0, :cond_2

    .line 50
    .line 51
    invoke-direct {p0}, Ladgb;->G()V

    .line 52
    .line 53
    .line 54
    invoke-virtual {p1, p2}, Ladgk;->e(I)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    return-object p0

    .line 59
    :cond_2
    :goto_0
    invoke-virtual {p1, p2}, Ladgk;->d(I)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    if-eqz v0, :cond_a

    .line 64
    .line 65
    sget-object v3, Ladgd;->e:Ladme;

    .line 66
    .line 67
    if-eq v0, v3, :cond_a

    .line 68
    .line 69
    sget-object v3, Ladgd;->d:Ladme;

    .line 70
    .line 71
    if-ne v0, v3, :cond_3

    .line 72
    .line 73
    sget-object v3, Ladgd;->i:Ladme;

    .line 74
    .line 75
    invoke-virtual {p1, p2, v0, v3}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    move-result v0

    .line 79
    if-eqz v0, :cond_d

    .line 80
    .line 81
    invoke-direct {p0}, Ladgb;->G()V

    .line 82
    .line 83
    .line 84
    invoke-virtual {p1, p2}, Ladgk;->e(I)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    goto :goto_1

    .line 89
    :cond_3
    sget-object v3, Ladgd;->j:Ladme;

    .line 90
    .line 91
    if-eq v0, v3, :cond_4

    .line 92
    .line 93
    sget-object v4, Ladgd;->h:Ladme;

    .line 94
    .line 95
    if-ne v0, v4, :cond_5

    .line 96
    .line 97
    :cond_4
    sget-object p0, Ladgd;->o:Ladme;

    .line 98
    .line 99
    goto :goto_1

    .line 100
    :cond_5
    sget-object v4, Ladgd;->l:Ladme;

    .line 101
    .line 102
    if-ne v0, v4, :cond_6

    .line 103
    .line 104
    invoke-direct {p0}, Ladgb;->G()V

    .line 105
    .line 106
    .line 107
    sget-object p0, Ladgd;->o:Ladme;

    .line 108
    .line 109
    goto :goto_1

    .line 110
    :cond_6
    sget-object v4, Ladgd;->g:Ladme;

    .line 111
    .line 112
    if-eq v0, v4, :cond_d

    .line 113
    .line 114
    sget-object v4, Ladgd;->f:Ladme;

    .line 115
    .line 116
    invoke-virtual {p1, p2, v0, v4}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 117
    .line 118
    .line 119
    move-result v4

    .line 120
    if-eqz v4, :cond_d

    .line 121
    .line 122
    instance-of p3, v0, Ladgt;

    .line 123
    .line 124
    if-eqz p3, :cond_7

    .line 125
    .line 126
    check-cast v0, Ladgt;

    .line 127
    .line 128
    iget-object v0, v0, Ladgt;->a:Ladfk;

    .line 129
    .line 130
    :cond_7
    invoke-direct {p0, v0, p1, p2}, Ladgb;->O(Ljava/lang/Object;Ladgk;I)Z

    .line 131
    .line 132
    .line 133
    move-result p4

    .line 134
    if-eqz p4, :cond_8

    .line 135
    .line 136
    sget-object p3, Ladgd;->i:Ladme;

    .line 137
    .line 138
    invoke-virtual {p1, p2, p3}, Ladgk;->i(ILjava/lang/Object;)V

    .line 139
    .line 140
    .line 141
    invoke-direct {p0}, Ladgb;->G()V

    .line 142
    .line 143
    .line 144
    invoke-virtual {p1, p2}, Ladgk;->e(I)Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    goto :goto_1

    .line 149
    :cond_8
    invoke-virtual {p1, p2, v3}, Ladgk;->i(ILjava/lang/Object;)V

    .line 150
    .line 151
    .line 152
    const/4 p4, 0x0

    .line 153
    invoke-virtual {p1, p2, p4}, Ladgk;->g(IZ)V

    .line 154
    .line 155
    .line 156
    if-eqz p3, :cond_9

    .line 157
    .line 158
    invoke-direct {p0}, Ladgb;->G()V

    .line 159
    .line 160
    .line 161
    :cond_9
    sget-object p0, Ladgd;->o:Ladme;

    .line 162
    .line 163
    goto :goto_1

    .line 164
    :cond_a
    iget-object v3, p0, Ladgb;->b:Ladbf;

    .line 165
    .line 166
    iget-wide v3, v3, Ladbf;->b:J

    .line 167
    .line 168
    and-long/2addr v3, v1

    .line 169
    cmp-long v3, p3, v3

    .line 170
    .line 171
    if-gez v3, :cond_b

    .line 172
    .line 173
    sget-object v3, Ladgd;->h:Ladme;

    .line 174
    .line 175
    invoke-virtual {p1, p2, v0, v3}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 176
    .line 177
    .line 178
    move-result v0

    .line 179
    if-eqz v0, :cond_d

    .line 180
    .line 181
    invoke-direct {p0}, Ladgb;->G()V

    .line 182
    .line 183
    .line 184
    sget-object p0, Ladgd;->o:Ladme;

    .line 185
    .line 186
    goto :goto_1

    .line 187
    :cond_b
    if-nez p5, :cond_c

    .line 188
    .line 189
    sget-object p0, Ladgd;->n:Ladme;

    .line 190
    .line 191
    goto :goto_1

    .line 192
    :cond_c
    invoke-virtual {p1, p2, v0, p5}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 193
    .line 194
    .line 195
    move-result v0

    .line 196
    if-eqz v0, :cond_d

    .line 197
    .line 198
    invoke-direct {p0}, Ladgb;->G()V

    .line 199
    .line 200
    .line 201
    sget-object p0, Ladgd;->m:Ladme;

    .line 202
    .line 203
    :goto_1
    return-object p0

    .line 204
    :cond_d
    goto/16 :goto_0
.end method

.method protected final l()Ljava/lang/Throwable;
    .locals 0

    .line 1
    iget-object p0, p0, Ladgb;->l:Ladbg;

    .line 2
    .line 3
    iget-object p0, p0, Ladbg;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast p0, Ljava/lang/Throwable;

    .line 6
    .line 7
    return-object p0
.end method

.method public final m()Ljava/lang/Throwable;
    .locals 0

    .line 1
    invoke-virtual {p0}, Ladgb;->l()Ljava/lang/Throwable;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    new-instance p0, Ladgl;

    .line 8
    .line 9
    invoke-direct {p0}, Ladgl;-><init>()V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-object p0
.end method

.method protected final n()Ljava/lang/Throwable;
    .locals 1

    .line 1
    invoke-virtual {p0}, Ladgb;->l()Ljava/lang/Throwable;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    new-instance p0, Ladgm;

    .line 8
    .line 9
    const-string v0, "Channel was closed"

    .line 10
    .line 11
    invoke-direct {p0, v0}, Ladgm;-><init>(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-object p0
.end method

.method public final o(JLadgk;)Ladgk;
    .locals 9

    .line 1
    sget-object v0, Ladgd;->a:Ladgk;

    .line 2
    .line 3
    sget-object v0, Ladgc;->a:Ladgc;

    .line 4
    .line 5
    :goto_0
    invoke-static {p3, p1, p2, v0}, Ladkz;->a(Ladla;JLacxw;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-static {v1}, Ladmc;->a(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    if-nez v2, :cond_3

    .line 14
    .line 15
    invoke-static {v1}, Ladmc;->b(Ljava/lang/Object;)Ladla;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    :goto_1
    iget-object v3, p0, Ladgb;->e:Ladbg;

    .line 20
    .line 21
    iget-object v4, v3, Ladbg;->a:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast v4, Ladla;

    .line 24
    .line 25
    iget-wide v5, v4, Ladla;->b:J

    .line 26
    .line 27
    iget-wide v7, v2, Ladla;->b:J

    .line 28
    .line 29
    cmp-long v5, v5, v7

    .line 30
    .line 31
    if-gez v5, :cond_3

    .line 32
    .line 33
    invoke-virtual {v2}, Ladla;->u()Z

    .line 34
    .line 35
    .line 36
    move-result v5

    .line 37
    if-nez v5, :cond_0

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    invoke-virtual {v3, v4, v2}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    move-result v3

    .line 44
    if-eqz v3, :cond_1

    .line 45
    .line 46
    invoke-virtual {v4}, Ladla;->s()Z

    .line 47
    .line 48
    .line 49
    move-result v0

    .line 50
    if-eqz v0, :cond_3

    .line 51
    .line 52
    invoke-virtual {v4}, Ladla;->p()V

    .line 53
    .line 54
    .line 55
    goto :goto_2

    .line 56
    :cond_1
    invoke-virtual {v2}, Ladla;->s()Z

    .line 57
    .line 58
    .line 59
    move-result v3

    .line 60
    if-eqz v3, :cond_2

    .line 61
    .line 62
    invoke-virtual {v2}, Ladla;->p()V

    .line 63
    .line 64
    .line 65
    :cond_2
    goto :goto_1

    .line 66
    :cond_3
    :goto_2
    invoke-static {v1}, Ladmc;->a(Ljava/lang/Object;)Z

    .line 67
    .line 68
    .line 69
    move-result v0

    .line 70
    const/4 v2, 0x0

    .line 71
    if-eqz v0, :cond_4

    .line 72
    .line 73
    invoke-virtual {p0}, Ladgb;->y()Z

    .line 74
    .line 75
    .line 76
    iget-wide p1, p3, Ladgk;->b:J

    .line 77
    .line 78
    sget v0, Ladgd;->b:I

    .line 79
    .line 80
    int-to-long v0, v0

    .line 81
    mul-long/2addr p1, v0

    .line 82
    invoke-virtual {p0}, Ladgb;->c()J

    .line 83
    .line 84
    .line 85
    move-result-wide v0

    .line 86
    cmp-long p0, p1, v0

    .line 87
    .line 88
    if-gez p0, :cond_b

    .line 89
    .line 90
    invoke-virtual {p3}, Ladla;->o()V

    .line 91
    .line 92
    .line 93
    goto :goto_6

    .line 94
    :cond_4
    invoke-static {v1}, Ladmc;->b(Ljava/lang/Object;)Ladla;

    .line 95
    .line 96
    .line 97
    move-result-object p3

    .line 98
    check-cast p3, Ladgk;

    .line 99
    .line 100
    invoke-direct {p0}, Ladgb;->M()Z

    .line 101
    .line 102
    .line 103
    move-result v0

    .line 104
    if-nez v0, :cond_7

    .line 105
    .line 106
    invoke-direct {p0}, Ladgb;->D()J

    .line 107
    .line 108
    .line 109
    move-result-wide v0

    .line 110
    sget v3, Ladgd;->b:I

    .line 111
    .line 112
    int-to-long v3, v3

    .line 113
    div-long/2addr v0, v3

    .line 114
    cmp-long v0, p1, v0

    .line 115
    .line 116
    if-gtz v0, :cond_7

    .line 117
    .line 118
    iget-object v0, p0, Ladgb;->j:Ladbg;

    .line 119
    .line 120
    :goto_3
    iget-object v1, v0, Ladbg;->a:Ljava/lang/Object;

    .line 121
    .line 122
    check-cast v1, Ladla;

    .line 123
    .line 124
    iget-wide v3, v1, Ladla;->b:J

    .line 125
    .line 126
    iget-wide v5, p3, Ladla;->b:J

    .line 127
    .line 128
    cmp-long v3, v3, v5

    .line 129
    .line 130
    if-gez v3, :cond_7

    .line 131
    .line 132
    invoke-virtual {p3}, Ladla;->u()Z

    .line 133
    .line 134
    .line 135
    move-result v3

    .line 136
    if-eqz v3, :cond_7

    .line 137
    .line 138
    invoke-virtual {v0, v1, p3}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 139
    .line 140
    .line 141
    move-result v3

    .line 142
    if-eqz v3, :cond_5

    .line 143
    .line 144
    invoke-virtual {v1}, Ladla;->s()Z

    .line 145
    .line 146
    .line 147
    move-result v0

    .line 148
    if-eqz v0, :cond_7

    .line 149
    .line 150
    invoke-virtual {v1}, Ladla;->p()V

    .line 151
    .line 152
    .line 153
    goto :goto_4

    .line 154
    :cond_5
    invoke-virtual {p3}, Ladla;->s()Z

    .line 155
    .line 156
    .line 157
    move-result v1

    .line 158
    if-eqz v1, :cond_6

    .line 159
    .line 160
    invoke-virtual {p3}, Ladla;->p()V

    .line 161
    .line 162
    .line 163
    :cond_6
    goto :goto_3

    .line 164
    :cond_7
    :goto_4
    iget-wide v0, p3, Ladgk;->b:J

    .line 165
    .line 166
    cmp-long p1, v0, p1

    .line 167
    .line 168
    if-lez p1, :cond_a

    .line 169
    .line 170
    sget p1, Ladgd;->b:I

    .line 171
    .line 172
    int-to-long p1, p1

    .line 173
    iget-object v3, p0, Ladgb;->c:Ladbf;

    .line 174
    .line 175
    :goto_5
    mul-long v4, v0, p1

    .line 176
    .line 177
    iget-wide v6, v3, Ladbf;->b:J

    .line 178
    .line 179
    cmp-long v8, v6, v4

    .line 180
    .line 181
    if-gez v8, :cond_8

    .line 182
    .line 183
    invoke-virtual {v3, v6, v7, v4, v5}, Ladbf;->d(JJ)Z

    .line 184
    .line 185
    .line 186
    move-result v6

    .line 187
    if-eqz v6, :cond_9

    .line 188
    .line 189
    :cond_8
    invoke-virtual {p0}, Ladgb;->c()J

    .line 190
    .line 191
    .line 192
    move-result-wide p0

    .line 193
    cmp-long p0, v4, p0

    .line 194
    .line 195
    if-gez p0, :cond_b

    .line 196
    .line 197
    invoke-virtual {p3}, Ladla;->o()V

    .line 198
    .line 199
    .line 200
    goto :goto_6

    .line 201
    :cond_9
    goto :goto_5

    .line 202
    :cond_a
    sget-boolean p0, Ladck;->a:Z

    .line 203
    .line 204
    move-object v2, p3

    .line 205
    :cond_b
    :goto_6
    return-object v2
.end method

.method public final p(JLadgk;)Ladgk;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-wide/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v3, p3

    .line 6
    .line 7
    sget-object v4, Ladgd;->a:Ladgk;

    .line 8
    .line 9
    sget-object v4, Ladgc;->a:Ladgc;

    .line 10
    .line 11
    :goto_0
    invoke-static {v3, v1, v2, v4}, Ladkz;->a(Ladla;JLacxw;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v5

    .line 15
    invoke-static {v5}, Ladmc;->a(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v6

    .line 19
    if-nez v6, :cond_3

    .line 20
    .line 21
    invoke-static {v5}, Ladmc;->b(Ljava/lang/Object;)Ladla;

    .line 22
    .line 23
    .line 24
    move-result-object v6

    .line 25
    :goto_1
    iget-object v7, v0, Ladgb;->d:Ladbg;

    .line 26
    .line 27
    iget-object v8, v7, Ladbg;->a:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast v8, Ladla;

    .line 30
    .line 31
    iget-wide v9, v8, Ladla;->b:J

    .line 32
    .line 33
    iget-wide v11, v6, Ladla;->b:J

    .line 34
    .line 35
    cmp-long v9, v9, v11

    .line 36
    .line 37
    if-gez v9, :cond_3

    .line 38
    .line 39
    invoke-virtual {v6}, Ladla;->u()Z

    .line 40
    .line 41
    .line 42
    move-result v9

    .line 43
    if-nez v9, :cond_0

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_0
    invoke-virtual {v7, v8, v6}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 47
    .line 48
    .line 49
    move-result v7

    .line 50
    if-eqz v7, :cond_1

    .line 51
    .line 52
    invoke-virtual {v8}, Ladla;->s()Z

    .line 53
    .line 54
    .line 55
    move-result v4

    .line 56
    if-eqz v4, :cond_3

    .line 57
    .line 58
    invoke-virtual {v8}, Ladla;->p()V

    .line 59
    .line 60
    .line 61
    goto :goto_2

    .line 62
    :cond_1
    invoke-virtual {v6}, Ladla;->s()Z

    .line 63
    .line 64
    .line 65
    move-result v7

    .line 66
    if-eqz v7, :cond_2

    .line 67
    .line 68
    invoke-virtual {v6}, Ladla;->p()V

    .line 69
    .line 70
    .line 71
    :cond_2
    goto :goto_1

    .line 72
    :cond_3
    :goto_2
    invoke-static {v5}, Ladmc;->a(Ljava/lang/Object;)Z

    .line 73
    .line 74
    .line 75
    move-result v4

    .line 76
    const/4 v6, 0x0

    .line 77
    if-eqz v4, :cond_4

    .line 78
    .line 79
    invoke-virtual {v0}, Ladgb;->y()Z

    .line 80
    .line 81
    .line 82
    iget-wide v1, v3, Ladgk;->b:J

    .line 83
    .line 84
    sget v4, Ladgd;->b:I

    .line 85
    .line 86
    int-to-long v4, v4

    .line 87
    mul-long/2addr v1, v4

    .line 88
    invoke-virtual {v0}, Ladgb;->b()J

    .line 89
    .line 90
    .line 91
    move-result-wide v4

    .line 92
    cmp-long v0, v1, v4

    .line 93
    .line 94
    if-gez v0, :cond_8

    .line 95
    .line 96
    invoke-virtual {v3}, Ladla;->o()V

    .line 97
    .line 98
    .line 99
    goto :goto_4

    .line 100
    :cond_4
    invoke-static {v5}, Ladmc;->b(Ljava/lang/Object;)Ladla;

    .line 101
    .line 102
    .line 103
    move-result-object v3

    .line 104
    check-cast v3, Ladgk;

    .line 105
    .line 106
    iget-wide v4, v3, Ladgk;->b:J

    .line 107
    .line 108
    cmp-long v1, v4, v1

    .line 109
    .line 110
    if-lez v1, :cond_7

    .line 111
    .line 112
    sget v1, Ladgd;->b:I

    .line 113
    .line 114
    int-to-long v1, v1

    .line 115
    iget-object v7, v0, Ladgb;->b:Ladbf;

    .line 116
    .line 117
    :goto_3
    mul-long v8, v4, v1

    .line 118
    .line 119
    iget-wide v10, v7, Ladbf;->b:J

    .line 120
    .line 121
    const-wide v12, 0xfffffffffffffffL

    .line 122
    .line 123
    .line 124
    .line 125
    .line 126
    and-long/2addr v12, v10

    .line 127
    cmp-long v14, v12, v8

    .line 128
    .line 129
    if-gez v14, :cond_5

    .line 130
    .line 131
    const/16 p1, 0x3c

    .line 132
    .line 133
    shr-long v14, v10, p1

    .line 134
    .line 135
    long-to-int v14, v14

    .line 136
    int-to-long v14, v14

    .line 137
    shl-long v14, v14, p1

    .line 138
    .line 139
    add-long/2addr v14, v12

    .line 140
    invoke-virtual {v7, v10, v11, v14, v15}, Ladbf;->d(JJ)Z

    .line 141
    .line 142
    .line 143
    move-result v10

    .line 144
    if-eqz v10, :cond_6

    .line 145
    .line 146
    :cond_5
    invoke-virtual {v0}, Ladgb;->b()J

    .line 147
    .line 148
    .line 149
    move-result-wide v0

    .line 150
    cmp-long v0, v8, v0

    .line 151
    .line 152
    if-gez v0, :cond_8

    .line 153
    .line 154
    invoke-virtual {v3}, Ladla;->o()V

    .line 155
    .line 156
    .line 157
    goto :goto_4

    .line 158
    :cond_6
    goto :goto_3

    .line 159
    :cond_7
    sget-boolean v0, Ladck;->a:Z

    .line 160
    .line 161
    move-object v6, v3

    .line 162
    :cond_8
    :goto_4
    return-object v6
.end method

.method protected final q(J)V
    .locals 9

    .line 1
    sget-boolean v0, Ladck;->a:Z

    .line 2
    .line 3
    iget-object v0, p0, Ladgb;->e:Ladbg;

    .line 4
    .line 5
    iget-object v0, v0, Ladbg;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v0, Ladgk;

    .line 8
    .line 9
    :goto_0
    iget-object v1, p0, Ladgb;->c:Ladbf;

    .line 10
    .line 11
    iget v2, p0, Ladgb;->g:I

    .line 12
    .line 13
    iget-wide v6, v1, Ladbf;->b:J

    .line 14
    .line 15
    int-to-long v2, v2

    .line 16
    add-long/2addr v2, v6

    .line 17
    invoke-direct {p0}, Ladgb;->D()J

    .line 18
    .line 19
    .line 20
    move-result-wide v4

    .line 21
    invoke-static {v2, v3, v4, v5}, Ljava/lang/Math;->max(JJ)J

    .line 22
    .line 23
    .line 24
    move-result-wide v2

    .line 25
    cmp-long v2, p1, v2

    .line 26
    .line 27
    if-gez v2, :cond_0

    .line 28
    .line 29
    return-void

    .line 30
    :cond_0
    const-wide/16 v2, 0x1

    .line 31
    .line 32
    add-long/2addr v2, v6

    .line 33
    invoke-virtual {v1, v6, v7, v2, v3}, Ladbf;->d(JJ)Z

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    if-eqz v1, :cond_4

    .line 38
    .line 39
    sget v1, Ladgd;->b:I

    .line 40
    .line 41
    int-to-long v1, v1

    .line 42
    div-long v3, v6, v1

    .line 43
    .line 44
    rem-long v1, v6, v1

    .line 45
    .line 46
    long-to-int v5, v1

    .line 47
    iget-wide v1, v0, Ladgk;->b:J

    .line 48
    .line 49
    cmp-long v1, v1, v3

    .line 50
    .line 51
    if-eqz v1, :cond_1

    .line 52
    .line 53
    invoke-virtual {p0, v3, v4, v0}, Ladgb;->o(JLadgk;)Ladgk;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    if-eqz v1, :cond_4

    .line 58
    .line 59
    move-object v4, v1

    .line 60
    goto :goto_1

    .line 61
    :cond_1
    move-object v4, v0

    .line 62
    :goto_1
    const/4 v8, 0x0

    .line 63
    move-object v3, p0

    .line 64
    invoke-virtual/range {v3 .. v8}, Ladgb;->k(Ladgk;IJLjava/lang/Object;)Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    sget-object v0, Ladgd;->o:Ladme;

    .line 69
    .line 70
    if-ne p0, v0, :cond_2

    .line 71
    .line 72
    invoke-virtual {v3}, Ladgb;->c()J

    .line 73
    .line 74
    .line 75
    move-result-wide v0

    .line 76
    cmp-long p0, v6, v0

    .line 77
    .line 78
    if-gez p0, :cond_3

    .line 79
    .line 80
    invoke-virtual {v4}, Ladla;->o()V

    .line 81
    .line 82
    .line 83
    goto :goto_2

    .line 84
    :cond_2
    invoke-virtual {v4}, Ladla;->o()V

    .line 85
    .line 86
    .line 87
    iget-object v0, v3, Ladgb;->a:Lacxs;

    .line 88
    .line 89
    if-eqz v0, :cond_3

    .line 90
    .line 91
    const/4 v1, 0x0

    .line 92
    invoke-static {v0, p0, v1}, Lzzd;->b(Lacxs;Ljava/lang/Object;Ladmm;)Ladmm;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    if-eqz p0, :cond_3

    .line 97
    .line 98
    throw p0

    .line 99
    :cond_3
    :goto_2
    move-object v0, v4

    .line 100
    goto :goto_3

    .line 101
    :cond_4
    move-object v3, p0

    .line 102
    :goto_3
    move-object p0, v3

    .line 103
    goto :goto_0
.end method

.method public final r(Lacxs;)V
    .locals 3

    .line 1
    iget-object v0, p0, Ladgb;->m:Ladbg;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-virtual {v0, v1, p1}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    if-nez v1, :cond_3

    .line 9
    .line 10
    :goto_0
    iget-object v1, v0, Ladbg;->a:Ljava/lang/Object;

    .line 11
    .line 12
    sget-object v2, Ladgd;->q:Ladme;

    .line 13
    .line 14
    if-ne v1, v2, :cond_1

    .line 15
    .line 16
    sget-object v1, Ladgd;->r:Ladme;

    .line 17
    .line 18
    invoke-virtual {v0, v2, v1}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    if-eqz v1, :cond_0

    .line 23
    .line 24
    invoke-virtual {p0}, Ladgb;->l()Ljava/lang/Throwable;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    invoke-interface {p1, p0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    goto :goto_1

    .line 32
    :cond_0
    goto :goto_0

    .line 33
    :cond_1
    sget-object p0, Ladgd;->r:Ladme;

    .line 34
    .line 35
    if-ne v1, p0, :cond_2

    .line 36
    .line 37
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 38
    .line 39
    const-string p1, "Another handler was already registered and successfully invoked"

    .line 40
    .line 41
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    throw p0

    .line 45
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 46
    .line 47
    invoke-static {v1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    const-string v0, "Another handler is already registered: "

    .line 55
    .line 56
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    throw p0

    .line 64
    :cond_3
    :goto_1
    return-void
.end method

.method public final s(J)V
    .locals 13

    .line 1
    invoke-direct {p0}, Ladgb;->M()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_6

    .line 6
    .line 7
    :goto_0
    invoke-direct {p0}, Ladgb;->D()J

    .line 8
    .line 9
    .line 10
    move-result-wide v0

    .line 11
    cmp-long v0, v0, p1

    .line 12
    .line 13
    if-lez v0, :cond_5

    .line 14
    .line 15
    sget p1, Ladgd;->c:I

    .line 16
    .line 17
    const/4 p2, 0x0

    .line 18
    :goto_1
    const-wide v0, 0x3fffffffffffffffL    # 1.9999999999999998

    .line 19
    .line 20
    .line 21
    .line 22
    .line 23
    if-ge p2, p1, :cond_1

    .line 24
    .line 25
    invoke-direct {p0}, Ladgb;->D()J

    .line 26
    .line 27
    .line 28
    move-result-wide v2

    .line 29
    iget-object v4, p0, Ladgb;->i:Ladbf;

    .line 30
    .line 31
    iget-wide v4, v4, Ladbf;->b:J

    .line 32
    .line 33
    and-long/2addr v4, v0

    .line 34
    cmp-long v0, v2, v4

    .line 35
    .line 36
    if-nez v0, :cond_0

    .line 37
    .line 38
    invoke-direct {p0}, Ladgb;->D()J

    .line 39
    .line 40
    .line 41
    move-result-wide v0

    .line 42
    cmp-long v0, v2, v0

    .line 43
    .line 44
    if-eqz v0, :cond_6

    .line 45
    .line 46
    :cond_0
    add-int/lit8 p2, p2, 0x1

    .line 47
    .line 48
    goto :goto_1

    .line 49
    :cond_1
    iget-object v2, p0, Ladgb;->i:Ladbf;

    .line 50
    .line 51
    :goto_2
    iget-wide p1, v2, Ladbf;->b:J

    .line 52
    .line 53
    and-long v3, p1, v0

    .line 54
    .line 55
    const-wide/high16 v5, 0x4000000000000000L    # 2.0

    .line 56
    .line 57
    add-long/2addr v3, v5

    .line 58
    invoke-virtual {v2, p1, p2, v3, v4}, Ladbf;->d(JJ)Z

    .line 59
    .line 60
    .line 61
    move-result p1

    .line 62
    if-eqz p1, :cond_4

    .line 63
    .line 64
    :goto_3
    invoke-direct {p0}, Ladgb;->D()J

    .line 65
    .line 66
    .line 67
    move-result-wide p1

    .line 68
    iget-wide v3, v2, Ladbf;->b:J

    .line 69
    .line 70
    and-long v7, v3, v0

    .line 71
    .line 72
    and-long v9, v3, v5

    .line 73
    .line 74
    cmp-long v11, p1, v7

    .line 75
    .line 76
    if-nez v11, :cond_2

    .line 77
    .line 78
    invoke-direct {p0}, Ladgb;->D()J

    .line 79
    .line 80
    .line 81
    move-result-wide v11

    .line 82
    cmp-long p1, p1, v11

    .line 83
    .line 84
    if-nez p1, :cond_2

    .line 85
    .line 86
    :goto_4
    iget-wide p0, v2, Ladbf;->b:J

    .line 87
    .line 88
    and-long v3, p0, v0

    .line 89
    .line 90
    invoke-virtual {v2, p0, p1, v3, v4}, Ladbf;->d(JJ)Z

    .line 91
    .line 92
    .line 93
    move-result p0

    .line 94
    if-nez p0, :cond_6

    .line 95
    .line 96
    goto :goto_4

    .line 97
    :cond_2
    const-wide/16 p1, 0x0

    .line 98
    .line 99
    cmp-long p1, v9, p1

    .line 100
    .line 101
    if-nez p1, :cond_3

    .line 102
    .line 103
    add-long/2addr v7, v5

    .line 104
    invoke-virtual {v2, v3, v4, v7, v8}, Ladbf;->d(JJ)Z

    .line 105
    .line 106
    .line 107
    :cond_3
    goto :goto_3

    .line 108
    :cond_4
    goto :goto_2

    .line 109
    :cond_5
    goto :goto_0

    .line 110
    :cond_6
    return-void
.end method

.method public final t(Ljava/util/concurrent/CancellationException;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    new-instance p1, Ljava/util/concurrent/CancellationException;

    .line 4
    .line 5
    const-string v0, "Channel was cancelled"

    .line 6
    .line 7
    invoke-direct {p1, v0}, Ljava/util/concurrent/CancellationException;-><init>(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    const/4 v0, 0x1

    .line 11
    invoke-virtual {p0, p1, v0}, Ladgb;->v(Ljava/lang/Throwable;Z)Z

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final toString()Ljava/lang/String;
    .locals 15

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Ladgb;->b:Ladbf;

    .line 7
    .line 8
    iget-wide v1, v1, Ladbf;->b:J

    .line 9
    .line 10
    const/16 v3, 0x3c

    .line 11
    .line 12
    shr-long/2addr v1, v3

    .line 13
    long-to-int v1, v1

    .line 14
    const/4 v2, 0x3

    .line 15
    const/4 v3, 0x2

    .line 16
    if-eq v1, v3, :cond_0

    .line 17
    .line 18
    if-ne v1, v2, :cond_1

    .line 19
    .line 20
    const-string v1, "cancelled,"

    .line 21
    .line 22
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    const-string v1, "closed,"

    .line 27
    .line 28
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 29
    .line 30
    .line 31
    :cond_1
    :goto_0
    iget v1, p0, Ladgb;->g:I

    .line 32
    .line 33
    new-instance v4, Ljava/lang/StringBuilder;

    .line 34
    .line 35
    const-string v5, "capacity="

    .line 36
    .line 37
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    const/16 v1, 0x2c

    .line 44
    .line 45
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object v4

    .line 52
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 53
    .line 54
    .line 55
    const-string v4, "data=["

    .line 56
    .line 57
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 58
    .line 59
    .line 60
    iget-object v4, p0, Ladgb;->e:Ladbg;

    .line 61
    .line 62
    new-array v2, v2, [Ladgk;

    .line 63
    .line 64
    iget-object v4, v4, Ladbg;->a:Ljava/lang/Object;

    .line 65
    .line 66
    check-cast v4, Ladgk;

    .line 67
    .line 68
    const/4 v5, 0x0

    .line 69
    aput-object v4, v2, v5

    .line 70
    .line 71
    iget-object v4, p0, Ladgb;->d:Ladbg;

    .line 72
    .line 73
    iget-object v4, v4, Ladbg;->a:Ljava/lang/Object;

    .line 74
    .line 75
    check-cast v4, Ladgk;

    .line 76
    .line 77
    const/4 v6, 0x1

    .line 78
    aput-object v4, v2, v6

    .line 79
    .line 80
    iget-object v4, p0, Ladgb;->j:Ladbg;

    .line 81
    .line 82
    iget-object v4, v4, Ladbg;->a:Ljava/lang/Object;

    .line 83
    .line 84
    check-cast v4, Ladgk;

    .line 85
    .line 86
    aput-object v4, v2, v3

    .line 87
    .line 88
    invoke-static {v2}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 89
    .line 90
    .line 91
    move-result-object v2

    .line 92
    new-instance v3, Ljava/util/ArrayList;

    .line 93
    .line 94
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 95
    .line 96
    .line 97
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 98
    .line 99
    .line 100
    move-result-object v2

    .line 101
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 102
    .line 103
    .line 104
    move-result v4

    .line 105
    if-eqz v4, :cond_3

    .line 106
    .line 107
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v4

    .line 111
    move-object v6, v4

    .line 112
    check-cast v6, Ladgk;

    .line 113
    .line 114
    sget-object v7, Ladgd;->a:Ladgk;

    .line 115
    .line 116
    if-eq v6, v7, :cond_2

    .line 117
    .line 118
    invoke-interface {v3, v4}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 119
    .line 120
    .line 121
    :cond_2
    goto :goto_1

    .line 122
    :cond_3
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 123
    .line 124
    .line 125
    move-result-object v2

    .line 126
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 127
    .line 128
    .line 129
    move-result v3

    .line 130
    if-eqz v3, :cond_18

    .line 131
    .line 132
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object v3

    .line 136
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 137
    .line 138
    .line 139
    move-result v4

    .line 140
    if-eqz v4, :cond_5

    .line 141
    .line 142
    move-object v4, v3

    .line 143
    check-cast v4, Ladgk;

    .line 144
    .line 145
    iget-wide v6, v4, Ladgk;->b:J

    .line 146
    .line 147
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 148
    .line 149
    .line 150
    move-result-object v4

    .line 151
    move-object v8, v4

    .line 152
    check-cast v8, Ladgk;

    .line 153
    .line 154
    iget-wide v8, v8, Ladgk;->b:J

    .line 155
    .line 156
    cmp-long v10, v6, v8

    .line 157
    .line 158
    if-lez v10, :cond_4

    .line 159
    .line 160
    move-object v3, v4

    .line 161
    move-wide v6, v8

    .line 162
    :cond_4
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 163
    .line 164
    .line 165
    move-result v4

    .line 166
    if-eqz v4, :cond_5

    .line 167
    .line 168
    goto :goto_2

    .line 169
    :cond_5
    check-cast v3, Ladgk;

    .line 170
    .line 171
    invoke-virtual {p0}, Ladgb;->b()J

    .line 172
    .line 173
    .line 174
    move-result-wide v6

    .line 175
    invoke-virtual {p0}, Ladgb;->c()J

    .line 176
    .line 177
    .line 178
    move-result-wide v8

    .line 179
    :goto_3
    sget p0, Ladgd;->b:I

    .line 180
    .line 181
    move v2, v5

    .line 182
    :goto_4
    if-ge v2, p0, :cond_13

    .line 183
    .line 184
    iget-wide v10, v3, Ladgk;->b:J

    .line 185
    .line 186
    int-to-long v12, p0

    .line 187
    mul-long/2addr v10, v12

    .line 188
    int-to-long v12, v2

    .line 189
    add-long/2addr v10, v12

    .line 190
    cmp-long v4, v10, v8

    .line 191
    .line 192
    if-ltz v4, :cond_6

    .line 193
    .line 194
    cmp-long v12, v10, v6

    .line 195
    .line 196
    if-gez v12, :cond_14

    .line 197
    .line 198
    :cond_6
    invoke-virtual {v3, v2}, Ladgk;->d(I)Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    move-result-object v12

    .line 202
    invoke-virtual {v3, v2}, Ladgk;->c(I)Ljava/lang/Object;

    .line 203
    .line 204
    .line 205
    move-result-object v13

    .line 206
    instance-of v14, v12, Ladbr;

    .line 207
    .line 208
    if-eqz v14, :cond_9

    .line 209
    .line 210
    cmp-long v12, v8, v10

    .line 211
    .line 212
    if-gtz v12, :cond_7

    .line 213
    .line 214
    cmp-long v12, v10, v6

    .line 215
    .line 216
    if-gez v12, :cond_7

    .line 217
    .line 218
    const-string v4, "receive"

    .line 219
    .line 220
    goto/16 :goto_5

    .line 221
    .line 222
    :cond_7
    cmp-long v10, v6, v10

    .line 223
    .line 224
    if-gtz v10, :cond_8

    .line 225
    .line 226
    if-gez v4, :cond_8

    .line 227
    .line 228
    const-string v4, "send"

    .line 229
    .line 230
    goto/16 :goto_5

    .line 231
    .line 232
    :cond_8
    const-string v4, "cont"

    .line 233
    .line 234
    goto/16 :goto_5

    .line 235
    .line 236
    :cond_9
    instance-of v14, v12, Ladnk;

    .line 237
    .line 238
    if-eqz v14, :cond_c

    .line 239
    .line 240
    cmp-long v12, v8, v10

    .line 241
    .line 242
    if-gtz v12, :cond_a

    .line 243
    .line 244
    cmp-long v12, v10, v6

    .line 245
    .line 246
    if-gez v12, :cond_a

    .line 247
    .line 248
    const-string v4, "onReceive"

    .line 249
    .line 250
    goto/16 :goto_5

    .line 251
    .line 252
    :cond_a
    cmp-long v10, v6, v10

    .line 253
    .line 254
    if-gtz v10, :cond_b

    .line 255
    .line 256
    if-gez v4, :cond_b

    .line 257
    .line 258
    const-string v4, "onSend"

    .line 259
    .line 260
    goto/16 :goto_5

    .line 261
    .line 262
    :cond_b
    const-string v4, "select"

    .line 263
    .line 264
    goto :goto_5

    .line 265
    :cond_c
    instance-of v4, v12, Ladgq;

    .line 266
    .line 267
    if-eqz v4, :cond_d

    .line 268
    .line 269
    const-string v4, "receiveCatching"

    .line 270
    .line 271
    goto :goto_5

    .line 272
    :cond_d
    instance-of v4, v12, Ladfv;

    .line 273
    .line 274
    if-eqz v4, :cond_e

    .line 275
    .line 276
    const-string v4, "sendBroadcast"

    .line 277
    .line 278
    goto :goto_5

    .line 279
    :cond_e
    instance-of v4, v12, Ladgt;

    .line 280
    .line 281
    if-eqz v4, :cond_f

    .line 282
    .line 283
    const/16 v4, 0x29

    .line 284
    .line 285
    const-string v10, "EB("

    .line 286
    .line 287
    invoke-static {v4, v12, v10}, La;->ck(BLjava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 288
    .line 289
    .line 290
    move-result-object v4

    .line 291
    goto :goto_5

    .line 292
    :cond_f
    sget-object v4, Ladgd;->f:Ladme;

    .line 293
    .line 294
    invoke-static {v12, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 295
    .line 296
    .line 297
    move-result v4

    .line 298
    if-nez v4, :cond_10

    .line 299
    .line 300
    sget-object v4, Ladgd;->g:Ladme;

    .line 301
    .line 302
    invoke-static {v12, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 303
    .line 304
    .line 305
    move-result v4

    .line 306
    if-nez v4, :cond_10

    .line 307
    .line 308
    if-eqz v12, :cond_12

    .line 309
    .line 310
    sget-object v4, Ladgd;->e:Ladme;

    .line 311
    .line 312
    invoke-static {v12, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 313
    .line 314
    .line 315
    move-result v4

    .line 316
    if-nez v4, :cond_12

    .line 317
    .line 318
    sget-object v4, Ladgd;->i:Ladme;

    .line 319
    .line 320
    invoke-static {v12, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 321
    .line 322
    .line 323
    move-result v4

    .line 324
    if-nez v4, :cond_12

    .line 325
    .line 326
    sget-object v4, Ladgd;->h:Ladme;

    .line 327
    .line 328
    invoke-static {v12, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 329
    .line 330
    .line 331
    move-result v4

    .line 332
    if-nez v4, :cond_12

    .line 333
    .line 334
    sget-object v4, Ladgd;->k:Ladme;

    .line 335
    .line 336
    invoke-static {v12, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 337
    .line 338
    .line 339
    move-result v4

    .line 340
    if-nez v4, :cond_12

    .line 341
    .line 342
    sget-object v4, Ladgd;->j:Ladme;

    .line 343
    .line 344
    invoke-static {v12, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 345
    .line 346
    .line 347
    move-result v4

    .line 348
    if-nez v4, :cond_12

    .line 349
    .line 350
    sget-object v4, Ladgd;->l:Ladme;

    .line 351
    .line 352
    invoke-static {v12, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 353
    .line 354
    .line 355
    move-result v4

    .line 356
    if-nez v4, :cond_12

    .line 357
    .line 358
    invoke-virtual {v12}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 359
    .line 360
    .line 361
    move-result-object v4

    .line 362
    goto :goto_5

    .line 363
    :cond_10
    const-string v4, "resuming_sender"

    .line 364
    .line 365
    :goto_5
    if-eqz v13, :cond_11

    .line 366
    .line 367
    new-instance v10, Ljava/lang/StringBuilder;

    .line 368
    .line 369
    const-string v11, "("

    .line 370
    .line 371
    invoke-direct {v10, v11}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 372
    .line 373
    .line 374
    invoke-virtual {v10, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 375
    .line 376
    .line 377
    invoke-virtual {v10, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 378
    .line 379
    .line 380
    invoke-virtual {v10, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 381
    .line 382
    .line 383
    const-string v4, "),"

    .line 384
    .line 385
    invoke-virtual {v10, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 386
    .line 387
    .line 388
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 389
    .line 390
    .line 391
    move-result-object v4

    .line 392
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 393
    .line 394
    .line 395
    goto :goto_6

    .line 396
    :cond_11
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 397
    .line 398
    .line 399
    move-result-object v4

    .line 400
    const-string v10, ","

    .line 401
    .line 402
    invoke-virtual {v4, v10}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 403
    .line 404
    .line 405
    move-result-object v4

    .line 406
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 407
    .line 408
    .line 409
    :cond_12
    :goto_6
    add-int/lit8 v2, v2, 0x1

    .line 410
    .line 411
    goto/16 :goto_4

    .line 412
    .line 413
    :cond_13
    invoke-virtual {v3}, Ladla;->m()Ladla;

    .line 414
    .line 415
    .line 416
    move-result-object p0

    .line 417
    move-object v3, p0

    .line 418
    check-cast v3, Ladgk;

    .line 419
    .line 420
    if-nez v3, :cond_17

    .line 421
    .line 422
    :cond_14
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 423
    .line 424
    .line 425
    move-result p0

    .line 426
    if-eqz p0, :cond_16

    .line 427
    .line 428
    invoke-static {v0}, Lacyo;->aa(Ljava/lang/CharSequence;)I

    .line 429
    .line 430
    .line 431
    move-result p0

    .line 432
    invoke-interface {v0, p0}, Ljava/lang/CharSequence;->charAt(I)C

    .line 433
    .line 434
    .line 435
    move-result p0

    .line 436
    if-ne p0, v1, :cond_15

    .line 437
    .line 438
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->length()I

    .line 439
    .line 440
    .line 441
    move-result p0

    .line 442
    add-int/lit8 p0, p0, -0x1

    .line 443
    .line 444
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->deleteCharAt(I)Ljava/lang/StringBuilder;

    .line 445
    .line 446
    .line 447
    move-result-object p0

    .line 448
    const-string v1, "deleteCharAt(...)"

    .line 449
    .line 450
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 451
    .line 452
    .line 453
    :cond_15
    const/16 p0, 0x5d

    .line 454
    .line 455
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 456
    .line 457
    .line 458
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 459
    .line 460
    .line 461
    move-result-object p0

    .line 462
    return-object p0

    .line 463
    :cond_16
    new-instance p0, Ljava/util/NoSuchElementException;

    .line 464
    .line 465
    const-string v0, "Char sequence is empty."

    .line 466
    .line 467
    invoke-direct {p0, v0}, Ljava/util/NoSuchElementException;-><init>(Ljava/lang/String;)V

    .line 468
    .line 469
    .line 470
    throw p0

    .line 471
    :cond_17
    goto/16 :goto_3

    .line 472
    .line 473
    :cond_18
    new-instance p0, Ljava/util/NoSuchElementException;

    .line 474
    .line 475
    invoke-direct {p0}, Ljava/util/NoSuchElementException;-><init>()V

    .line 476
    .line 477
    .line 478
    throw p0
.end method

.method public final u(Ljava/lang/Throwable;)Z
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, p1, v0}, Ladgb;->v(Ljava/lang/Throwable;Z)Z

    .line 3
    .line 4
    .line 5
    move-result p0

    .line 6
    return p0
.end method

.method protected final v(Ljava/lang/Throwable;Z)Z
    .locals 13

    .line 1
    const/16 v0, 0x3c

    .line 2
    .line 3
    const-wide v1, 0xfffffffffffffffL

    .line 4
    .line 5
    .line 6
    .line 7
    .line 8
    if-eqz p2, :cond_0

    .line 9
    .line 10
    iget-object v3, p0, Ladgb;->b:Ladbf;

    .line 11
    .line 12
    :goto_0
    iget-wide v4, v3, Ladbf;->b:J

    .line 13
    .line 14
    shr-long v6, v4, v0

    .line 15
    .line 16
    long-to-int v6, v6

    .line 17
    if-nez v6, :cond_0

    .line 18
    .line 19
    and-long v6, v4, v1

    .line 20
    .line 21
    sget-object v8, Ladgd;->a:Ladgk;

    .line 22
    .line 23
    const-wide/high16 v8, 0x1000000000000000L

    .line 24
    .line 25
    add-long/2addr v6, v8

    .line 26
    invoke-virtual {v3, v4, v5, v6, v7}, Ladbf;->d(JJ)Z

    .line 27
    .line 28
    .line 29
    move-result v4

    .line 30
    if-nez v4, :cond_0

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    iget-object v3, p0, Ladgb;->l:Ladbg;

    .line 34
    .line 35
    sget-object v4, Ladgd;->s:Ladme;

    .line 36
    .line 37
    invoke-virtual {v3, v4, p1}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    move-result p1

    .line 41
    iget-object v3, p0, Ladgb;->b:Ladbf;

    .line 42
    .line 43
    const-wide/high16 v4, 0x3000000000000000L    # 1.727233711018889E-77

    .line 44
    .line 45
    const/4 v6, 0x1

    .line 46
    if-eqz p2, :cond_1

    .line 47
    .line 48
    :goto_1
    iget-wide v7, v3, Ladbf;->b:J

    .line 49
    .line 50
    and-long v9, v7, v1

    .line 51
    .line 52
    add-long/2addr v9, v4

    .line 53
    invoke-virtual {v3, v7, v8, v9, v10}, Ladbf;->d(JJ)Z

    .line 54
    .line 55
    .line 56
    move-result p2

    .line 57
    if-nez p2, :cond_3

    .line 58
    .line 59
    goto :goto_1

    .line 60
    :cond_1
    :goto_2
    iget-wide v7, v3, Ladbf;->b:J

    .line 61
    .line 62
    shr-long v9, v7, v0

    .line 63
    .line 64
    long-to-int p2, v9

    .line 65
    if-eqz p2, :cond_2

    .line 66
    .line 67
    if-ne p2, v6, :cond_3

    .line 68
    .line 69
    and-long v9, v7, v1

    .line 70
    .line 71
    add-long/2addr v9, v4

    .line 72
    goto :goto_3

    .line 73
    :cond_2
    and-long v9, v7, v1

    .line 74
    .line 75
    const-wide/high16 v11, 0x2000000000000000L

    .line 76
    .line 77
    add-long/2addr v9, v11

    .line 78
    :goto_3
    invoke-virtual {v3, v7, v8, v9, v10}, Ladbf;->d(JJ)Z

    .line 79
    .line 80
    .line 81
    move-result p2

    .line 82
    if-eqz p2, :cond_7

    .line 83
    .line 84
    :cond_3
    invoke-virtual {p0}, Ladgb;->y()Z

    .line 85
    .line 86
    .line 87
    if-eqz p1, :cond_6

    .line 88
    .line 89
    iget-object p2, p0, Ladgb;->m:Ladbg;

    .line 90
    .line 91
    :goto_4
    iget-object v0, p2, Ladbg;->a:Ljava/lang/Object;

    .line 92
    .line 93
    if-nez v0, :cond_4

    .line 94
    .line 95
    sget-object v1, Ladgd;->q:Ladme;

    .line 96
    .line 97
    goto :goto_5

    .line 98
    :cond_4
    sget-object v1, Ladgd;->r:Ladme;

    .line 99
    .line 100
    :goto_5
    invoke-virtual {p2, v0, v1}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 101
    .line 102
    .line 103
    move-result v1

    .line 104
    if-eqz v1, :cond_5

    .line 105
    .line 106
    if-eqz v0, :cond_6

    .line 107
    .line 108
    invoke-static {v0, v6}, Lacyz;->d(Ljava/lang/Object;I)V

    .line 109
    .line 110
    .line 111
    check-cast v0, Lacxs;

    .line 112
    .line 113
    invoke-virtual {p0}, Ladgb;->l()Ljava/lang/Throwable;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    invoke-interface {v0, p0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    move p1, v6

    .line 121
    goto :goto_6

    .line 122
    :cond_5
    goto :goto_4

    .line 123
    :cond_6
    :goto_6
    return p1

    .line 124
    :cond_7
    goto :goto_2
.end method

.method public final w(JZ)Z
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const/16 v1, 0x3c

    .line 4
    .line 5
    shr-long v1, p1, v1

    .line 6
    .line 7
    long-to-int v1, v1

    .line 8
    const/4 v2, 0x0

    .line 9
    if-eqz v1, :cond_14

    .line 10
    .line 11
    const/4 v3, 0x1

    .line 12
    if-eq v1, v3, :cond_14

    .line 13
    .line 14
    const/4 v4, 0x2

    .line 15
    const-wide v5, 0xfffffffffffffffL

    .line 16
    .line 17
    .line 18
    .line 19
    .line 20
    if-eq v1, v4, :cond_d

    .line 21
    .line 22
    const/4 v4, 0x3

    .line 23
    if-ne v1, v4, :cond_c

    .line 24
    .line 25
    and-long v5, p1, v5

    .line 26
    .line 27
    invoke-direct {v0, v5, v6}, Ladgb;->F(J)Ladgk;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    iget-object v4, v0, Ladgb;->a:Lacxs;

    .line 32
    .line 33
    const/4 v5, 0x0

    .line 34
    move-object v6, v5

    .line 35
    move-object v7, v6

    .line 36
    :goto_0
    sget v8, Ladgd;->b:I

    .line 37
    .line 38
    add-int/lit8 v9, v8, -0x1

    .line 39
    .line 40
    :goto_1
    if-ltz v9, :cond_7

    .line 41
    .line 42
    iget-wide v10, v1, Ladgk;->b:J

    .line 43
    .line 44
    int-to-long v12, v8

    .line 45
    mul-long/2addr v10, v12

    .line 46
    :goto_2
    invoke-virtual {v1, v9}, Ladgk;->d(I)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v12

    .line 50
    sget-object v13, Ladgd;->i:Ladme;

    .line 51
    .line 52
    if-eq v12, v13, :cond_8

    .line 53
    .line 54
    int-to-long v13, v9

    .line 55
    add-long/2addr v13, v10

    .line 56
    sget-object v15, Ladgd;->d:Ladme;

    .line 57
    .line 58
    if-ne v12, v15, :cond_1

    .line 59
    .line 60
    invoke-virtual {v0}, Ladgb;->b()J

    .line 61
    .line 62
    .line 63
    move-result-wide v15

    .line 64
    cmp-long v13, v13, v15

    .line 65
    .line 66
    if-ltz v13, :cond_8

    .line 67
    .line 68
    sget-object v13, Ladgd;->l:Ladme;

    .line 69
    .line 70
    invoke-virtual {v1, v9, v12, v13}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 71
    .line 72
    .line 73
    move-result v12

    .line 74
    if-eqz v12, :cond_6

    .line 75
    .line 76
    if-eqz v4, :cond_0

    .line 77
    .line 78
    invoke-virtual {v1, v9}, Ladgk;->c(I)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object v10

    .line 82
    invoke-static {v4, v10, v6}, Lzzd;->b(Lacxs;Ljava/lang/Object;Ladmm;)Ladmm;

    .line 83
    .line 84
    .line 85
    move-result-object v6

    .line 86
    :cond_0
    invoke-virtual {v1, v9, v5}, Ladgk;->h(ILjava/lang/Object;)V

    .line 87
    .line 88
    .line 89
    invoke-virtual {v1}, Ladla;->r()V

    .line 90
    .line 91
    .line 92
    goto :goto_4

    .line 93
    :cond_1
    sget-object v15, Ladgd;->e:Ladme;

    .line 94
    .line 95
    if-eq v12, v15, :cond_5

    .line 96
    .line 97
    if-eqz v12, :cond_5

    .line 98
    .line 99
    instance-of v15, v12, Ladfk;

    .line 100
    .line 101
    if-nez v15, :cond_2

    .line 102
    .line 103
    instance-of v15, v12, Ladgt;

    .line 104
    .line 105
    if-nez v15, :cond_2

    .line 106
    .line 107
    sget-object v13, Ladgd;->g:Ladme;

    .line 108
    .line 109
    if-eq v12, v13, :cond_8

    .line 110
    .line 111
    sget-object v14, Ladgd;->f:Ladme;

    .line 112
    .line 113
    if-eq v12, v14, :cond_8

    .line 114
    .line 115
    if-eq v12, v13, :cond_6

    .line 116
    .line 117
    goto :goto_4

    .line 118
    :cond_2
    invoke-virtual {v0}, Ladgb;->b()J

    .line 119
    .line 120
    .line 121
    move-result-wide v15

    .line 122
    cmp-long v13, v13, v15

    .line 123
    .line 124
    if-ltz v13, :cond_8

    .line 125
    .line 126
    instance-of v13, v12, Ladgt;

    .line 127
    .line 128
    if-eqz v13, :cond_3

    .line 129
    .line 130
    move-object v13, v12

    .line 131
    check-cast v13, Ladgt;

    .line 132
    .line 133
    iget-object v13, v13, Ladgt;->a:Ladfk;

    .line 134
    .line 135
    goto :goto_3

    .line 136
    :cond_3
    move-object v13, v12

    .line 137
    check-cast v13, Ladfk;

    .line 138
    .line 139
    :goto_3
    sget-object v14, Ladgd;->l:Ladme;

    .line 140
    .line 141
    invoke-virtual {v1, v9, v12, v14}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 142
    .line 143
    .line 144
    move-result v12

    .line 145
    if-eqz v12, :cond_6

    .line 146
    .line 147
    if-eqz v4, :cond_4

    .line 148
    .line 149
    invoke-virtual {v1, v9}, Ladgk;->c(I)Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object v10

    .line 153
    invoke-static {v4, v10, v6}, Lzzd;->b(Lacxs;Ljava/lang/Object;Ladmm;)Ladmm;

    .line 154
    .line 155
    .line 156
    move-result-object v6

    .line 157
    :cond_4
    invoke-static {v7, v13}, Ladlp;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object v7

    .line 161
    invoke-virtual {v1, v9, v5}, Ladgk;->h(ILjava/lang/Object;)V

    .line 162
    .line 163
    .line 164
    invoke-virtual {v1}, Ladla;->r()V

    .line 165
    .line 166
    .line 167
    goto :goto_4

    .line 168
    :cond_5
    sget-object v13, Ladgd;->l:Ladme;

    .line 169
    .line 170
    invoke-virtual {v1, v9, v12, v13}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 171
    .line 172
    .line 173
    move-result v12

    .line 174
    if-eqz v12, :cond_6

    .line 175
    .line 176
    invoke-virtual {v1}, Ladla;->r()V

    .line 177
    .line 178
    .line 179
    :goto_4
    add-int/lit8 v9, v9, -0x1

    .line 180
    .line 181
    goto/16 :goto_1

    .line 182
    .line 183
    :cond_6
    goto/16 :goto_2

    .line 184
    .line 185
    :cond_7
    invoke-virtual {v1}, Ladla;->n()Ladla;

    .line 186
    .line 187
    .line 188
    move-result-object v1

    .line 189
    check-cast v1, Ladgk;

    .line 190
    .line 191
    if-nez v1, :cond_b

    .line 192
    .line 193
    :cond_8
    if-eqz v7, :cond_a

    .line 194
    .line 195
    instance-of v1, v7, Ljava/util/ArrayList;

    .line 196
    .line 197
    if-nez v1, :cond_9

    .line 198
    .line 199
    check-cast v7, Ladfk;

    .line 200
    .line 201
    invoke-direct {v0, v7, v2}, Ladgb;->K(Ladfk;Z)V

    .line 202
    .line 203
    .line 204
    goto :goto_6

    .line 205
    :cond_9
    check-cast v7, Ljava/util/ArrayList;

    .line 206
    .line 207
    invoke-virtual {v7}, Ljava/util/ArrayList;->size()I

    .line 208
    .line 209
    .line 210
    move-result v1

    .line 211
    add-int/lit8 v1, v1, -0x1

    .line 212
    .line 213
    :goto_5
    if-ltz v1, :cond_a

    .line 214
    .line 215
    invoke-virtual {v7, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 216
    .line 217
    .line 218
    move-result-object v4

    .line 219
    check-cast v4, Ladfk;

    .line 220
    .line 221
    invoke-direct {v0, v4, v2}, Ladgb;->K(Ladfk;Z)V

    .line 222
    .line 223
    .line 224
    add-int/lit8 v1, v1, -0x1

    .line 225
    .line 226
    goto :goto_5

    .line 227
    :cond_a
    :goto_6
    if-eqz v6, :cond_13

    .line 228
    .line 229
    throw v6

    .line 230
    :cond_b
    goto/16 :goto_0

    .line 231
    .line 232
    :cond_c
    const-string v0, "unexpected close status: "

    .line 233
    .line 234
    invoke-static {v1, v0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 235
    .line 236
    .line 237
    move-result-object v0

    .line 238
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 239
    .line 240
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 241
    .line 242
    .line 243
    throw v1

    .line 244
    :cond_d
    and-long v5, p1, v5

    .line 245
    .line 246
    invoke-direct {v0, v5, v6}, Ladgb;->F(J)Ladgk;

    .line 247
    .line 248
    .line 249
    if-eqz p3, :cond_13

    .line 250
    .line 251
    :goto_7
    iget-object v1, v0, Ladgb;->e:Ladbg;

    .line 252
    .line 253
    iget-object v4, v1, Ladbg;->a:Ljava/lang/Object;

    .line 254
    .line 255
    check-cast v4, Ladgk;

    .line 256
    .line 257
    invoke-virtual {v0}, Ladgb;->b()J

    .line 258
    .line 259
    .line 260
    move-result-wide v5

    .line 261
    invoke-virtual {v0}, Ladgb;->c()J

    .line 262
    .line 263
    .line 264
    move-result-wide v7

    .line 265
    cmp-long v7, v7, v5

    .line 266
    .line 267
    if-lez v7, :cond_13

    .line 268
    .line 269
    sget v7, Ladgd;->b:I

    .line 270
    .line 271
    int-to-long v7, v7

    .line 272
    div-long v9, v5, v7

    .line 273
    .line 274
    iget-wide v11, v4, Ladgk;->b:J

    .line 275
    .line 276
    cmp-long v11, v11, v9

    .line 277
    .line 278
    if-eqz v11, :cond_e

    .line 279
    .line 280
    invoke-virtual {v0, v9, v10, v4}, Ladgb;->o(JLadgk;)Ladgk;

    .line 281
    .line 282
    .line 283
    move-result-object v4

    .line 284
    if-nez v4, :cond_e

    .line 285
    .line 286
    iget-object v1, v1, Ladbg;->a:Ljava/lang/Object;

    .line 287
    .line 288
    check-cast v1, Ladgk;

    .line 289
    .line 290
    iget-wide v4, v1, Ladgk;->b:J

    .line 291
    .line 292
    cmp-long v1, v4, v9

    .line 293
    .line 294
    if-gez v1, :cond_11

    .line 295
    .line 296
    goto :goto_9

    .line 297
    :cond_e
    invoke-virtual {v4}, Ladla;->o()V

    .line 298
    .line 299
    .line 300
    rem-long v7, v5, v7

    .line 301
    .line 302
    long-to-int v1, v7

    .line 303
    :goto_8
    invoke-virtual {v4, v1}, Ladgk;->d(I)Ljava/lang/Object;

    .line 304
    .line 305
    .line 306
    move-result-object v7

    .line 307
    if-eqz v7, :cond_f

    .line 308
    .line 309
    sget-object v8, Ladgd;->e:Ladme;

    .line 310
    .line 311
    if-eq v7, v8, :cond_f

    .line 312
    .line 313
    sget-object v1, Ladgd;->d:Ladme;

    .line 314
    .line 315
    if-eq v7, v1, :cond_14

    .line 316
    .line 317
    sget-object v1, Ladgd;->j:Ladme;

    .line 318
    .line 319
    if-eq v7, v1, :cond_10

    .line 320
    .line 321
    sget-object v1, Ladgd;->l:Ladme;

    .line 322
    .line 323
    if-eq v7, v1, :cond_10

    .line 324
    .line 325
    sget-object v1, Ladgd;->i:Ladme;

    .line 326
    .line 327
    if-eq v7, v1, :cond_10

    .line 328
    .line 329
    sget-object v1, Ladgd;->h:Ladme;

    .line 330
    .line 331
    if-eq v7, v1, :cond_10

    .line 332
    .line 333
    sget-object v1, Ladgd;->g:Ladme;

    .line 334
    .line 335
    if-eq v7, v1, :cond_14

    .line 336
    .line 337
    sget-object v1, Ladgd;->f:Ladme;

    .line 338
    .line 339
    if-eq v7, v1, :cond_10

    .line 340
    .line 341
    invoke-virtual {v0}, Ladgb;->b()J

    .line 342
    .line 343
    .line 344
    move-result-wide v7

    .line 345
    cmp-long v1, v5, v7

    .line 346
    .line 347
    if-nez v1, :cond_10

    .line 348
    .line 349
    goto :goto_a

    .line 350
    :cond_f
    sget-object v8, Ladgd;->h:Ladme;

    .line 351
    .line 352
    invoke-virtual {v4, v1, v7, v8}, Ladgk;->j(ILjava/lang/Object;Ljava/lang/Object;)Z

    .line 353
    .line 354
    .line 355
    move-result v7

    .line 356
    if-eqz v7, :cond_12

    .line 357
    .line 358
    invoke-direct {v0}, Ladgb;->G()V

    .line 359
    .line 360
    .line 361
    :cond_10
    iget-object v1, v0, Ladgb;->c:Ladbf;

    .line 362
    .line 363
    const-wide/16 v7, 0x1

    .line 364
    .line 365
    add-long/2addr v7, v5

    .line 366
    invoke-virtual {v1, v5, v6, v7, v8}, Ladbf;->d(JJ)Z

    .line 367
    .line 368
    .line 369
    :cond_11
    goto :goto_7

    .line 370
    :cond_12
    goto :goto_8

    .line 371
    :cond_13
    :goto_9
    move v2, v3

    .line 372
    :cond_14
    :goto_a
    return v2
.end method

.method public final x()Z
    .locals 3

    .line 1
    iget-object v0, p0, Ladgb;->b:Ladbf;

    .line 2
    .line 3
    iget-wide v0, v0, Ladbf;->b:J

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    invoke-virtual {p0, v0, v1, v2}, Ladgb;->w(JZ)Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    return p0
.end method

.method public final y()Z
    .locals 3

    .line 1
    iget-object v0, p0, Ladgb;->b:Ladbf;

    .line 2
    .line 3
    iget-wide v0, v0, Ladbf;->b:J

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-virtual {p0, v0, v1, v2}, Ladgb;->w(JZ)Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    return p0
.end method

.method protected z()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
