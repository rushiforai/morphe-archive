.class public final Ladjd;
.super Ladjj;
.source "PG"

# interfaces
.implements Ladhd;
.implements Ladkb;
.implements Ladjb;
.implements Ladil;


# instance fields
.field private final a:Ladbg;

.field private b:I


# direct methods
.method public constructor <init>(Ljava/lang/Object;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ladjj;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Ladbh;->a:Ladbh;

    .line 5
    .line 6
    new-instance v1, Ladbg;

    .line 7
    .line 8
    invoke-direct {v1, p1, v0}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 9
    .line 10
    .line 11
    iput-object v1, p0, Ladjd;->a:Ladbg;

    .line 12
    .line 13
    return-void
.end method

.method private final g(Ljava/lang/Object;Ljava/lang/Object;)Z
    .locals 9

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Ladjd;->a:Ladbg;

    .line 3
    .line 4
    iget-object v1, v0, Ladbg;->a:Ljava/lang/Object;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    invoke-static {v1, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 13
    if-nez p1, :cond_0

    .line 14
    .line 15
    monitor-exit p0

    .line 16
    goto :goto_5

    .line 17
    :cond_0
    :try_start_1
    invoke-static {v1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    const/4 v1, 0x1

    .line 22
    if-nez p1, :cond_7

    .line 23
    .line 24
    invoke-virtual {v0, p2}, Ladbg;->c(Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    iget p1, p0, Ladjd;->b:I

    .line 28
    .line 29
    and-int/lit8 p2, p1, 0x1

    .line 30
    .line 31
    if-nez p2, :cond_6

    .line 32
    .line 33
    add-int/2addr p1, v1

    .line 34
    iput p1, p0, Ladjd;->b:I

    .line 35
    .line 36
    iget-object p2, p0, Ladjj;->d:[Ladjl;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 37
    .line 38
    monitor-exit p0

    .line 39
    :goto_0
    check-cast p2, [Ladjf;

    .line 40
    .line 41
    if-eqz p2, :cond_4

    .line 42
    .line 43
    move v0, v2

    .line 44
    :goto_1
    array-length v3, p2

    .line 45
    if-ge v0, v3, :cond_4

    .line 46
    .line 47
    aget-object v3, p2, v0

    .line 48
    .line 49
    if-eqz v3, :cond_3

    .line 50
    .line 51
    :goto_2
    iget-object v4, v3, Ladjf;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 52
    .line 53
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v5

    .line 57
    if-eqz v5, :cond_3

    .line 58
    .line 59
    sget-object v6, Ladje;->b:Ladme;

    .line 60
    .line 61
    if-eq v5, v6, :cond_3

    .line 62
    .line 63
    sget-object v7, Ladje;->a:Ladme;

    .line 64
    .line 65
    if-ne v5, v7, :cond_1

    .line 66
    .line 67
    invoke-static {v4, v5, v6}, La;->m(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 68
    .line 69
    .line 70
    move-result v4

    .line 71
    if-eqz v4, :cond_2

    .line 72
    .line 73
    goto :goto_3

    .line 74
    :cond_1
    invoke-static {v4, v5, v7}, La;->m(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 75
    .line 76
    .line 77
    move-result v4

    .line 78
    if-eqz v4, :cond_2

    .line 79
    .line 80
    check-cast v5, Ladbs;

    .line 81
    .line 82
    sget-object v3, Lactx;->a:Lactx;

    .line 83
    .line 84
    invoke-interface {v5, v3}, Lacvx;->dp(Ljava/lang/Object;)V

    .line 85
    .line 86
    .line 87
    goto :goto_3

    .line 88
    :cond_2
    goto :goto_2

    .line 89
    :cond_3
    :goto_3
    add-int/lit8 v0, v0, 0x1

    .line 90
    .line 91
    goto :goto_1

    .line 92
    :cond_4
    monitor-enter p0

    .line 93
    :try_start_2
    iget p2, p0, Ladjd;->b:I

    .line 94
    .line 95
    if-ne p2, p1, :cond_5

    .line 96
    .line 97
    add-int/2addr p1, v1

    .line 98
    iput p1, p0, Ladjd;->b:I
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 99
    .line 100
    monitor-exit p0

    .line 101
    goto :goto_4

    .line 102
    :cond_5
    :try_start_3
    iget-object p1, p0, Ladjj;->d:[Ladjl;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 103
    .line 104
    monitor-exit p0

    .line 105
    move v8, p2

    .line 106
    move-object p2, p1

    .line 107
    move p1, v8

    .line 108
    goto :goto_0

    .line 109
    :catchall_0
    move-exception p1

    .line 110
    monitor-exit p0

    .line 111
    throw p1

    .line 112
    :cond_6
    add-int/lit8 p1, p1, 0x2

    .line 113
    .line 114
    :try_start_4
    iput p1, p0, Ladjd;->b:I
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 115
    .line 116
    :cond_7
    monitor-exit p0

    .line 117
    :goto_4
    move v2, v1

    .line 118
    :goto_5
    return v2

    .line 119
    :catchall_1
    move-exception p1

    .line 120
    monitor-exit p0

    .line 121
    throw p1
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Ladjd;->e(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    sget-object p0, Lactx;->a:Lactx;

    .line 5
    .line 6
    return-object p0
.end method

.method public final c()Ljava/lang/Object;
    .locals 1

    .line 1
    sget-object v0, Ladke;->a:Ladme;

    .line 2
    .line 3
    iget-object p0, p0, Ladjd;->a:Ladbg;

    .line 4
    .line 5
    iget-object p0, p0, Ladbg;->a:Ljava/lang/Object;

    .line 6
    .line 7
    if-ne p0, v0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    :cond_0
    return-object p0
.end method

.method public final d(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Ladjd;->e(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    const/4 p0, 0x1

    .line 5
    return p0
.end method

.method public final e(Ljava/lang/Object;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    sget-object p1, Ladke;->a:Ladme;

    .line 4
    .line 5
    :cond_0
    const/4 v0, 0x0

    .line 6
    invoke-direct {p0, v0, p1}, Ladjd;->g(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final f(Ljava/lang/Object;Ljava/lang/Object;)Z
    .locals 0

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    sget-object p1, Ladke;->a:Ladme;

    .line 4
    .line 5
    :cond_0
    if-nez p2, :cond_1

    .line 6
    .line 7
    sget-object p2, Ladke;->a:Ladme;

    .line 8
    .line 9
    :cond_1
    invoke-direct {p0, p1, p2}, Ladjd;->g(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method public final synthetic h()Ladjl;
    .locals 0

    .line 1
    new-instance p0, Ladjf;

    .line 2
    .line 3
    invoke-direct {p0}, Ladjf;-><init>()V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method

.method public final jR(Lacwc;II)Ladhd;
    .locals 0

    .line 1
    invoke-static {p0, p1, p2, p3}, Ladje;->b(Ladjb;Lacwc;II)Ladhd;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final jS(Ladhe;Lacvx;)Ljava/lang/Object;
    .locals 12

    .line 1
    instance-of v0, p2, Ladjc;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Ladjc;

    .line 7
    .line 8
    iget v1, v0, Ladjc;->f:I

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
    iput v1, v0, Ladjc;->f:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ladjc;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Ladjc;-><init>(Ladjd;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Ladjc;->d:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Ladjc;->f:I

    .line 30
    .line 31
    const/4 v3, 0x3

    .line 32
    const/4 v4, 0x2

    .line 33
    const/4 v5, 0x0

    .line 34
    const/4 v6, 0x1

    .line 35
    if-eqz v2, :cond_4

    .line 36
    .line 37
    if-eq v2, v6, :cond_3

    .line 38
    .line 39
    if-eq v2, v4, :cond_2

    .line 40
    .line 41
    if-ne v2, v3, :cond_1

    .line 42
    .line 43
    iget-object p1, v0, Ladjc;->c:Ljava/lang/Object;

    .line 44
    .line 45
    iget-object v2, v0, Ladjc;->b:Ljava/lang/Object;

    .line 46
    .line 47
    iget-object v7, v0, Ladjc;->g:Ladjf;

    .line 48
    .line 49
    iget-object v8, v0, Ladjc;->a:Ljava/lang/Object;

    .line 50
    .line 51
    :try_start_0
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 52
    .line 53
    .line 54
    goto :goto_2

    .line 55
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 56
    .line 57
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 58
    .line 59
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    throw p0

    .line 63
    :cond_2
    iget-object p1, v0, Ladjc;->c:Ljava/lang/Object;

    .line 64
    .line 65
    iget-object v2, v0, Ladjc;->b:Ljava/lang/Object;

    .line 66
    .line 67
    iget-object v7, v0, Ladjc;->g:Ladjf;

    .line 68
    .line 69
    iget-object v8, v0, Ladjc;->a:Ljava/lang/Object;

    .line 70
    .line 71
    :try_start_1
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 72
    .line 73
    .line 74
    goto :goto_4

    .line 75
    :cond_3
    iget-object v7, v0, Ladjc;->g:Ladjf;

    .line 76
    .line 77
    iget-object p1, v0, Ladjc;->a:Ljava/lang/Object;

    .line 78
    .line 79
    :try_start_2
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 80
    .line 81
    .line 82
    goto :goto_1

    .line 83
    :cond_4
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {p0}, Ladjj;->l()Ladjl;

    .line 87
    .line 88
    .line 89
    move-result-object p2

    .line 90
    move-object v7, p2

    .line 91
    check-cast v7, Ladjf;

    .line 92
    .line 93
    :try_start_3
    instance-of p2, p1, Ladjg;

    .line 94
    .line 95
    if-nez p2, :cond_f

    .line 96
    .line 97
    :goto_1
    invoke-interface {v0}, Lacvx;->dm()Lacwc;

    .line 98
    .line 99
    .line 100
    move-result-object p2

    .line 101
    sget-object v2, Ladds;->d:Lcin;

    .line 102
    .line 103
    invoke-interface {p2, v2}, Lacwc;->get(Lacwb;)Lacwa;

    .line 104
    .line 105
    .line 106
    move-result-object p2

    .line 107
    move-object v2, p2

    .line 108
    check-cast v2, Ladds;

    .line 109
    .line 110
    move-object v8, p1

    .line 111
    move-object p1, v5

    .line 112
    :goto_2
    iget-object p2, p0, Ladjd;->a:Ladbg;

    .line 113
    .line 114
    iget-object p2, p2, Ladbg;->a:Ljava/lang/Object;

    .line 115
    .line 116
    if-eqz v2, :cond_5

    .line 117
    .line 118
    invoke-static {v2}, Lacyz;->E(Ladds;)V

    .line 119
    .line 120
    .line 121
    :cond_5
    if-eqz p1, :cond_6

    .line 122
    .line 123
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 124
    .line 125
    .line 126
    move-result v9

    .line 127
    if-nez v9, :cond_8

    .line 128
    .line 129
    :cond_6
    sget-object p1, Ladke;->a:Ladme;

    .line 130
    .line 131
    if-ne p2, p1, :cond_7

    .line 132
    .line 133
    move-object p1, v5

    .line 134
    goto :goto_3

    .line 135
    :cond_7
    move-object p1, p2

    .line 136
    :goto_3
    iput-object v8, v0, Ladjc;->a:Ljava/lang/Object;

    .line 137
    .line 138
    iput-object v7, v0, Ladjc;->g:Ladjf;

    .line 139
    .line 140
    iput-object v2, v0, Ladjc;->b:Ljava/lang/Object;

    .line 141
    .line 142
    iput-object p2, v0, Ladjc;->c:Ljava/lang/Object;

    .line 143
    .line 144
    iput v4, v0, Ladjc;->f:I

    .line 145
    .line 146
    invoke-interface {v8, p1, v0}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    move-result-object p1

    .line 150
    if-eq p1, v1, :cond_e

    .line 151
    .line 152
    move-object p1, p2

    .line 153
    :cond_8
    :goto_4
    iget-object p2, v7, Ladjf;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 154
    .line 155
    sget-object v9, Ladje;->a:Ladme;

    .line 156
    .line 157
    invoke-virtual {p2, v9}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object v10

    .line 161
    if-nez v10, :cond_9

    .line 162
    .line 163
    invoke-static {}, Lacyo;->g()V

    .line 164
    .line 165
    .line 166
    :cond_9
    sget-boolean v11, Ladck;->a:Z

    .line 167
    .line 168
    sget-object v11, Ladje;->b:Ladme;

    .line 169
    .line 170
    if-eq v10, v11, :cond_d

    .line 171
    .line 172
    iput-object v8, v0, Ladjc;->a:Ljava/lang/Object;

    .line 173
    .line 174
    iput-object v7, v0, Ladjc;->g:Ladjf;

    .line 175
    .line 176
    iput-object v2, v0, Ladjc;->b:Ljava/lang/Object;

    .line 177
    .line 178
    iput-object p1, v0, Ladjc;->c:Ljava/lang/Object;

    .line 179
    .line 180
    iput v3, v0, Ladjc;->f:I

    .line 181
    .line 182
    new-instance v10, Ladbs;

    .line 183
    .line 184
    invoke-static {v0}, Lzws;->D(Lacvx;)Lacvx;

    .line 185
    .line 186
    .line 187
    move-result-object v11

    .line 188
    invoke-direct {v10, v11, v6}, Ladbs;-><init>(Lacvx;I)V

    .line 189
    .line 190
    .line 191
    invoke-virtual {v10}, Ladbs;->A()V

    .line 192
    .line 193
    .line 194
    invoke-static {p2, v9, v10}, La;->m(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 195
    .line 196
    .line 197
    move-result p2

    .line 198
    if-nez p2, :cond_a

    .line 199
    .line 200
    sget-object p2, Lactx;->a:Lactx;

    .line 201
    .line 202
    invoke-interface {v10, p2}, Lacvx;->dp(Ljava/lang/Object;)V

    .line 203
    .line 204
    .line 205
    :cond_a
    invoke-virtual {v10}, Ladbs;->n()Ljava/lang/Object;

    .line 206
    .line 207
    .line 208
    move-result-object p2

    .line 209
    if-ne p2, v1, :cond_b

    .line 210
    .line 211
    const-string v9, "frame"

    .line 212
    .line 213
    if-nez v0, :cond_b

    .line 214
    .line 215
    invoke-static {v9}, Lacyo;->i(Ljava/lang/String;)V

    .line 216
    .line 217
    .line 218
    :cond_b
    if-eq p2, v1, :cond_c

    .line 219
    .line 220
    sget-object p2, Lactx;->a:Lactx;

    .line 221
    .line 222
    :cond_c
    if-eq p2, v1, :cond_e

    .line 223
    .line 224
    :cond_d
    goto :goto_2

    .line 225
    :cond_e
    return-object v1

    .line 226
    :cond_f
    move-object p2, p1

    .line 227
    check-cast p2, Ladjg;

    .line 228
    .line 229
    iput-object p1, v0, Ladjc;->a:Ljava/lang/Object;

    .line 230
    .line 231
    iput-object v7, v0, Ladjc;->g:Ladjf;

    .line 232
    .line 233
    iput v6, v0, Ladjc;->f:I

    .line 234
    .line 235
    throw v5
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 236
    :catchall_0
    move-exception p1

    .line 237
    invoke-virtual {p0, v7}, Ladjj;->m(Ladjl;)V

    .line 238
    .line 239
    .line 240
    throw p1
.end method

.method public final jT()V
    .locals 1

    .line 1
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 2
    .line 3
    const-string v0, "MutableStateFlow.resetReplayCache is not supported"

    .line 4
    .line 5
    invoke-direct {p0, v0}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    throw p0
.end method

.method public final bridge synthetic k()[Ladjl;
    .locals 0

    .line 1
    const/4 p0, 0x2

    .line 2
    new-array p0, p0, [Ladjf;

    .line 3
    .line 4
    return-object p0
.end method
