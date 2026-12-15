.class public final Laeaf;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:I

.field public b:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 14
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/16 v0, 0x8

    new-array v0, v0, [Ladzd;

    iput-object v0, p0, Laeaf;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(I)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Laeaf;->a:I

    .line 6
    .line 7
    new-array p1, p1, [I

    .line 8
    .line 9
    iput-object p1, p0, Laeaf;->b:Ljava/lang/Object;

    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>([B)V
    .locals 0

    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 p1, 0x3

    iput p1, p0, Laeaf;->a:I

    return-void
.end method

.method public constructor <init>([B[B)V
    .locals 0

    .line 13
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 p1, 0x0

    iput p1, p0, Laeaf;->a:I

    return-void
.end method


# virtual methods
.method public final a()Ladzd;
    .locals 1

    .line 1
    iget-object p0, p0, Laeaf;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, [Ladzd;

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    aget-object p0, p0, v0

    .line 7
    .line 8
    return-object p0
.end method

.method public final b(ILadzd;)V
    .locals 6

    .line 1
    :goto_0
    shr-int/lit8 v0, p1, 0x1

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v1, p0, Laeaf;->b:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v1, [Ladzd;

    .line 8
    .line 9
    aget-object v1, v1, v0

    .line 10
    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    invoke-static {}, Lacyo;->g()V

    .line 14
    .line 15
    .line 16
    :cond_0
    iget-wide v2, v1, Ladzd;->j:J

    .line 17
    .line 18
    iget-wide v4, p2, Ladzd;->j:J

    .line 19
    .line 20
    sub-long/2addr v4, v2

    .line 21
    const-wide/16 v2, 0x0

    .line 22
    .line 23
    invoke-static {v2, v3, v4, v5}, Lacyo;->b(JJ)I

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    if-lez v2, :cond_1

    .line 28
    .line 29
    iput p1, v1, Ladzd;->i:I

    .line 30
    .line 31
    iget-object v2, p0, Laeaf;->b:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast v2, [Ladzd;

    .line 34
    .line 35
    aput-object v1, v2, p1

    .line 36
    .line 37
    move p1, v0

    .line 38
    goto :goto_0

    .line 39
    :cond_1
    iget-object p0, p0, Laeaf;->b:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast p0, [Ladzd;

    .line 42
    .line 43
    aput-object p2, p0, p1

    .line 44
    .line 45
    iput p1, p2, Ladzd;->i:I

    .line 46
    .line 47
    return-void
.end method

.method public final c(Ladzd;)V
    .locals 9

    .line 1
    iget v0, p1, Ladzd;->i:I

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    if-eq v0, v1, :cond_9

    .line 5
    .line 6
    iget v2, p0, Laeaf;->a:I

    .line 7
    .line 8
    iget-object v3, p0, Laeaf;->b:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast v3, [Ladzd;

    .line 11
    .line 12
    aget-object v3, v3, v2

    .line 13
    .line 14
    if-nez v3, :cond_0

    .line 15
    .line 16
    invoke-static {}, Lacyo;->g()V

    .line 17
    .line 18
    .line 19
    :cond_0
    iput v1, p1, Ladzd;->i:I

    .line 20
    .line 21
    iget-object v4, p0, Laeaf;->b:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast v4, [Ladzd;

    .line 24
    .line 25
    const/4 v5, 0x0

    .line 26
    aput-object v5, v4, v2

    .line 27
    .line 28
    add-int/2addr v2, v1

    .line 29
    iput v2, p0, Laeaf;->a:I

    .line 30
    .line 31
    if-eq p1, v3, :cond_8

    .line 32
    .line 33
    iget-wide v1, p1, Ladzd;->j:J

    .line 34
    .line 35
    iget-wide v5, v3, Ladzd;->j:J

    .line 36
    .line 37
    sub-long/2addr v5, v1

    .line 38
    const-wide/16 v1, 0x0

    .line 39
    .line 40
    invoke-static {v1, v2, v5, v6}, Lacyo;->b(JJ)I

    .line 41
    .line 42
    .line 43
    move-result p1

    .line 44
    if-nez p1, :cond_1

    .line 45
    .line 46
    aput-object v3, v4, v0

    .line 47
    .line 48
    iput v0, v3, Ladzd;->i:I

    .line 49
    .line 50
    goto :goto_2

    .line 51
    :cond_1
    if-gez p1, :cond_7

    .line 52
    .line 53
    :goto_0
    shl-int/lit8 p1, v0, 0x1

    .line 54
    .line 55
    add-int/lit8 v4, p1, 0x1

    .line 56
    .line 57
    iget v5, p0, Laeaf;->a:I

    .line 58
    .line 59
    if-gt v4, v5, :cond_4

    .line 60
    .line 61
    iget-object v5, p0, Laeaf;->b:Ljava/lang/Object;

    .line 62
    .line 63
    check-cast v5, [Ladzd;

    .line 64
    .line 65
    aget-object p1, v5, p1

    .line 66
    .line 67
    if-nez p1, :cond_2

    .line 68
    .line 69
    invoke-static {}, Lacyo;->g()V

    .line 70
    .line 71
    .line 72
    :cond_2
    iget-object v5, p0, Laeaf;->b:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast v5, [Ladzd;

    .line 75
    .line 76
    aget-object v4, v5, v4

    .line 77
    .line 78
    if-nez v4, :cond_3

    .line 79
    .line 80
    invoke-static {}, Lacyo;->g()V

    .line 81
    .line 82
    .line 83
    :cond_3
    iget-wide v5, p1, Ladzd;->j:J

    .line 84
    .line 85
    iget-wide v7, v4, Ladzd;->j:J

    .line 86
    .line 87
    sub-long/2addr v7, v5

    .line 88
    invoke-static {v1, v2, v7, v8}, Lacyo;->b(JJ)I

    .line 89
    .line 90
    .line 91
    move-result v5

    .line 92
    if-ltz v5, :cond_5

    .line 93
    .line 94
    move-object p1, v4

    .line 95
    goto :goto_1

    .line 96
    :cond_4
    if-gt p1, v5, :cond_6

    .line 97
    .line 98
    iget-object v4, p0, Laeaf;->b:Ljava/lang/Object;

    .line 99
    .line 100
    check-cast v4, [Ladzd;

    .line 101
    .line 102
    aget-object p1, v4, p1

    .line 103
    .line 104
    if-nez p1, :cond_5

    .line 105
    .line 106
    invoke-static {}, Lacyo;->g()V

    .line 107
    .line 108
    .line 109
    :cond_5
    :goto_1
    iget-wide v4, v3, Ladzd;->j:J

    .line 110
    .line 111
    iget-wide v6, p1, Ladzd;->j:J

    .line 112
    .line 113
    sub-long/2addr v6, v4

    .line 114
    invoke-static {v1, v2, v6, v7}, Lacyo;->b(JJ)I

    .line 115
    .line 116
    .line 117
    move-result v4

    .line 118
    if-lez v4, :cond_6

    .line 119
    .line 120
    iget v4, p1, Ladzd;->i:I

    .line 121
    .line 122
    iput v0, p1, Ladzd;->i:I

    .line 123
    .line 124
    iget-object v5, p0, Laeaf;->b:Ljava/lang/Object;

    .line 125
    .line 126
    check-cast v5, [Ladzd;

    .line 127
    .line 128
    aput-object p1, v5, v0

    .line 129
    .line 130
    move v0, v4

    .line 131
    goto :goto_0

    .line 132
    :cond_6
    iget-object p0, p0, Laeaf;->b:Ljava/lang/Object;

    .line 133
    .line 134
    check-cast p0, [Ladzd;

    .line 135
    .line 136
    aput-object v3, p0, v0

    .line 137
    .line 138
    iput v0, v3, Ladzd;->i:I

    .line 139
    .line 140
    goto :goto_2

    .line 141
    :cond_7
    invoke-virtual {p0, v0, v3}, Laeaf;->b(ILadzd;)V

    .line 142
    .line 143
    .line 144
    :cond_8
    :goto_2
    return-void

    .line 145
    :cond_9
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 146
    .line 147
    const-string p1, "Failed requirement."

    .line 148
    .line 149
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    throw p0
.end method

.method public final d()Lxyw;
    .locals 2

    .line 1
    iget v0, p0, Laeaf;->a:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lxyw;->a:Lxyw;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    new-instance v0, Lxyw;

    .line 9
    .line 10
    iget-object v1, p0, Laeaf;->b:Ljava/lang/Object;

    .line 11
    .line 12
    iget p0, p0, Laeaf;->a:I

    .line 13
    .line 14
    check-cast v1, [I

    .line 15
    .line 16
    invoke-direct {v0, v1, p0}, Lxyw;-><init>([II)V

    .line 17
    .line 18
    .line 19
    move-object p0, v0

    .line 20
    :goto_0
    return-object p0
.end method

.method public final e(I)V
    .locals 3

    .line 1
    iget v0, p0, Laeaf;->a:I

    .line 2
    .line 3
    add-int/2addr v0, p1

    .line 4
    iget-object p1, p0, Laeaf;->b:Ljava/lang/Object;

    .line 5
    .line 6
    check-cast p1, [I

    .line 7
    .line 8
    array-length v1, p1

    .line 9
    if-le v0, v1, :cond_2

    .line 10
    .line 11
    shr-int/lit8 v2, v1, 0x1

    .line 12
    .line 13
    add-int/2addr v1, v2

    .line 14
    add-int/lit8 v1, v1, 0x1

    .line 15
    .line 16
    if-ge v1, v0, :cond_0

    .line 17
    .line 18
    add-int/lit8 v0, v0, -0x1

    .line 19
    .line 20
    invoke-static {v0}, Ljava/lang/Integer;->highestOneBit(I)I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    shl-int/lit8 v1, v0, 0x1

    .line 25
    .line 26
    :cond_0
    if-gez v1, :cond_1

    .line 27
    .line 28
    const v1, 0x7fffffff

    .line 29
    .line 30
    .line 31
    :cond_1
    invoke-static {p1, v1}, Ljava/util/Arrays;->copyOf([II)[I

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    iput-object p1, p0, Laeaf;->b:Ljava/lang/Object;

    .line 36
    .line 37
    :cond_2
    return-void
.end method

.method public final f(I)V
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-virtual {p0, v0}, Laeaf;->e(I)V

    .line 3
    .line 4
    .line 5
    iget-object v1, p0, Laeaf;->b:Ljava/lang/Object;

    .line 6
    .line 7
    iget v2, p0, Laeaf;->a:I

    .line 8
    .line 9
    check-cast v1, [I

    .line 10
    .line 11
    aput p1, v1, v2

    .line 12
    .line 13
    add-int/2addr v2, v0

    .line 14
    iput v2, p0, Laeaf;->a:I

    .line 15
    .line 16
    return-void
.end method

.method public final declared-synchronized g()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    const/4 v0, 0x0

    .line 3
    :try_start_0
    iput-object v0, p0, Laeaf;->b:Ljava/lang/Object;

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    iput v0, p0, Laeaf;->a:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 7
    .line 8
    monitor-exit p0

    .line 9
    return-void

    .line 10
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 11
    throw v0

    .line 12
    :catchall_0
    move-exception v0

    .line 13
    goto :goto_0
.end method

.method public final declared-synchronized h(Ljava/lang/String;I)Z
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Laeaf;->b:Ljava/lang/Object;

    .line 3
    .line 4
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_2

    .line 9
    .line 10
    if-eqz p2, :cond_0

    .line 11
    .line 12
    iget v0, p0, Laeaf;->a:I

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    if-ne v0, p2, :cond_2

    .line 17
    .line 18
    :cond_0
    if-eqz p2, :cond_1

    .line 19
    .line 20
    iput p2, p0, Laeaf;->a:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    .line 22
    :cond_1
    monitor-exit p0

    .line 23
    const/4 p0, 0x0

    .line 24
    goto :goto_0

    .line 25
    :cond_2
    :try_start_1
    iput-object p1, p0, Laeaf;->b:Ljava/lang/Object;

    .line 26
    .line 27
    iput p2, p0, Laeaf;->a:I
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 28
    .line 29
    monitor-exit p0

    .line 30
    const/4 p0, 0x1

    .line 31
    :goto_0
    return p0

    .line 32
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 33
    throw p1

    .line 34
    :catchall_0
    move-exception p1

    .line 35
    goto :goto_1
.end method
