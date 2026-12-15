.class public final Lacgp;
.super Lacir;
.source "PG"


# instance fields
.field public final a:Lacho;

.field public final b:Ljava/lang/String;

.field public final c:Ljava/util/concurrent/atomic/AtomicInteger;

.field final synthetic d:Lacgq;

.field private volatile e:Lacdg;

.field private f:Lacdg;

.field private g:Lacdg;

.field private final h:Ladxy;


# direct methods
.method public constructor <init>(Lacgq;Lacho;Ljava/lang/String;)V
    .locals 1

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lacgp;->d:Lacgq;

    .line 5
    .line 6
    invoke-direct {p0}, Lacir;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance p1, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 10
    .line 11
    const v0, -0x7fffffff

    .line 12
    .line 13
    .line 14
    invoke-direct {p1, v0}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 15
    .line 16
    .line 17
    iput-object p1, p0, Lacgp;->c:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 18
    .line 19
    new-instance p1, Ladxy;

    .line 20
    .line 21
    invoke-direct {p1, p0}, Ladxy;-><init>(Lacgp;)V

    .line 22
    .line 23
    .line 24
    iput-object p1, p0, Lacgp;->h:Ladxy;

    .line 25
    .line 26
    iput-object p2, p0, Lacgp;->a:Lacho;

    .line 27
    .line 28
    if-eqz p3, :cond_0

    .line 29
    .line 30
    iput-object p3, p0, Lacgp;->b:Ljava/lang/String;

    .line 31
    .line 32
    return-void

    .line 33
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 34
    .line 35
    const-string p1, "authority"

    .line 36
    .line 37
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    throw p0
.end method


# virtual methods
.method protected final a()Lacho;
    .locals 0

    .line 1
    iget-object p0, p0, Lacgp;->a:Lacho;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b(Lacce;Lacca;Labyz;[Labzf;)Lachb;
    .locals 9

    .line 1
    iget-object v0, p3, Labyz;->g:Laakh;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    move-object v0, v1

    .line 7
    :cond_0
    if-eqz v0, :cond_6

    .line 8
    .line 9
    iget-object v3, p0, Lacgp;->a:Lacho;

    .line 10
    .line 11
    iget-object v7, p0, Lacgp;->h:Ladxy;

    .line 12
    .line 13
    new-instance v2, Labyw;

    .line 14
    .line 15
    move-object v4, p1

    .line 16
    move-object v5, p2

    .line 17
    move-object v6, p3

    .line 18
    move-object v8, p4

    .line 19
    invoke-direct/range {v2 .. v8}, Labyw;-><init>(Lache;Lacce;Lacca;Labyz;Ladxy;[Labzf;)V

    .line 20
    .line 21
    .line 22
    iget-object p1, p0, Lacgp;->c:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 23
    .line 24
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    if-gtz p1, :cond_5

    .line 29
    .line 30
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    :try_start_0
    move-object p1, v0

    .line 34
    check-cast p1, Lacdu;

    .line 35
    .line 36
    iget-boolean p1, p1, Lacdu;->f:Z

    .line 37
    .line 38
    if-eqz p1, :cond_1

    .line 39
    .line 40
    iget-object p1, v6, Labyz;->c:Ljava/util/concurrent/Executor;

    .line 41
    .line 42
    if-nez p1, :cond_2

    .line 43
    .line 44
    :cond_1
    iget-object p1, p0, Lacgp;->d:Lacgq;

    .line 45
    .line 46
    iget-object p1, p1, Lacgq;->a:Ljava/util/concurrent/Executor;

    .line 47
    .line 48
    :cond_2
    invoke-static {p0}, Laakg;->a(Lacgp;)Lacda;

    .line 49
    .line 50
    .line 51
    move-result-object p2

    .line 52
    move-object p3, v0

    .line 53
    check-cast p3, Lacdu;

    .line 54
    .line 55
    iget-boolean p3, p3, Lacdu;->b:Z

    .line 56
    .line 57
    if-eqz p3, :cond_3

    .line 58
    .line 59
    sget-object p3, Lacda;->c:Lacda;

    .line 60
    .line 61
    invoke-static {p0}, Laakg;->a(Lacgp;)Lacda;

    .line 62
    .line 63
    .line 64
    move-result-object p4

    .line 65
    invoke-virtual {p4, p3}, Lacda;->compareTo(Ljava/lang/Enum;)I

    .line 66
    .line 67
    .line 68
    move-result p3

    .line 69
    if-gez p3, :cond_3

    .line 70
    .line 71
    sget-object p0, Lacdg;->g:Lacdg;

    .line 72
    .line 73
    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    const-string p2, "Credentials require channel with PRIVACY_AND_INTEGRITY security level. Observed security level: "

    .line 78
    .line 79
    invoke-virtual {p2, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    invoke-virtual {p0, p1}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    invoke-virtual {v2, p0}, Labyw;->a(Lacdg;)V

    .line 88
    .line 89
    .line 90
    goto :goto_0

    .line 91
    :cond_3
    iget-object p0, p0, Lacgp;->b:Ljava/lang/String;

    .line 92
    .line 93
    invoke-static {v1, p0}, Lwcs;->bJ(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    check-cast p0, Ljava/lang/String;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 98
    .line 99
    :try_start_1
    invoke-static {p0, v4}, Lacdu;->a(Ljava/lang/String;Lacce;)V
    :try_end_1
    .catch Lacdh; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 100
    .line 101
    .line 102
    :try_start_2
    move-object p0, v0

    .line 103
    check-cast p0, Lacdu;

    .line 104
    .line 105
    iget-object p0, p0, Lacdu;->c:Lwox;

    .line 106
    .line 107
    new-instance p2, Lacdr;

    .line 108
    .line 109
    check-cast v0, Lacdu;

    .line 110
    .line 111
    invoke-direct {p2, v0, v2}, Lacdr;-><init>(Lacdu;Labyw;)V

    .line 112
    .line 113
    .line 114
    invoke-virtual {p0, p1, p2}, Lwox;->a(Ljava/util/concurrent/Executor;Lacdr;)V

    .line 115
    .line 116
    .line 117
    goto :goto_0

    .line 118
    :catch_0
    move-exception v0

    .line 119
    move-object p0, v0

    .line 120
    iget-object p0, p0, Lacdh;->a:Lacdg;

    .line 121
    .line 122
    invoke-virtual {v2, p0}, Labyw;->a(Lacdg;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 123
    .line 124
    .line 125
    goto :goto_0

    .line 126
    :catchall_0
    move-exception v0

    .line 127
    move-object p0, v0

    .line 128
    sget-object p1, Lacdg;->g:Lacdg;

    .line 129
    .line 130
    const-string p2, "Credentials should use fail() instead of throwing exceptions"

    .line 131
    .line 132
    invoke-virtual {p1, p2}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 133
    .line 134
    .line 135
    move-result-object p1

    .line 136
    invoke-virtual {p1, p0}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    invoke-virtual {v2, p0}, Labyw;->a(Lacdg;)V

    .line 141
    .line 142
    .line 143
    :goto_0
    iget-object p1, v2, Labyw;->g:Ljava/lang/Object;

    .line 144
    .line 145
    monitor-enter p1

    .line 146
    :try_start_3
    iget-object p0, v2, Labyw;->h:Lachb;

    .line 147
    .line 148
    if-nez p0, :cond_4

    .line 149
    .line 150
    new-instance p0, Lacid;

    .line 151
    .line 152
    const-string p2, "call_credentials"

    .line 153
    .line 154
    invoke-direct {p0, p2}, Lacid;-><init>(Ljava/lang/String;)V

    .line 155
    .line 156
    .line 157
    iput-object p0, v2, Labyw;->j:Lacid;

    .line 158
    .line 159
    iget-object p0, v2, Labyw;->j:Lacid;

    .line 160
    .line 161
    iput-object p0, v2, Labyw;->h:Lachb;

    .line 162
    .line 163
    monitor-exit p1

    .line 164
    goto :goto_3

    .line 165
    :cond_4
    monitor-exit p1

    .line 166
    goto :goto_3

    .line 167
    :goto_1
    monitor-exit p1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 168
    throw p0

    .line 169
    :catchall_1
    move-exception v0

    .line 170
    move-object p0, v0

    .line 171
    goto :goto_1

    .line 172
    :cond_5
    invoke-virtual {v7}, Ladxy;->c()V

    .line 173
    .line 174
    .line 175
    new-instance p1, Lacil;

    .line 176
    .line 177
    iget-object p0, p0, Lacgp;->e:Lacdg;

    .line 178
    .line 179
    invoke-direct {p1, p0, v8}, Lacil;-><init>(Lacdg;[Labzf;)V

    .line 180
    .line 181
    .line 182
    goto :goto_2

    .line 183
    :cond_6
    move-object v4, p1

    .line 184
    move-object v5, p2

    .line 185
    move-object v6, p3

    .line 186
    move-object v8, p4

    .line 187
    iget-object p1, p0, Lacgp;->c:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 188
    .line 189
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 190
    .line 191
    .line 192
    move-result p1

    .line 193
    if-ltz p1, :cond_7

    .line 194
    .line 195
    new-instance p1, Lacil;

    .line 196
    .line 197
    iget-object p0, p0, Lacgp;->e:Lacdg;

    .line 198
    .line 199
    invoke-direct {p1, p0, v8}, Lacil;-><init>(Lacdg;[Labzf;)V

    .line 200
    .line 201
    .line 202
    :goto_2
    move-object p0, p1

    .line 203
    goto :goto_3

    .line 204
    :cond_7
    iget-object p0, p0, Lacgp;->a:Lacho;

    .line 205
    .line 206
    invoke-interface {p0, v4, v5, v6, v8}, Lacho;->b(Lacce;Lacca;Labyz;[Labzf;)Lachb;

    .line 207
    .line 208
    .line 209
    move-result-object p0

    .line 210
    :goto_3
    return-object p0
.end method

.method public final e()V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lacgp;->c:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 3
    .line 4
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    monitor-exit p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget-object v0, p0, Lacgp;->f:Lacdg;

    .line 13
    .line 14
    iget-object v1, p0, Lacgp;->g:Lacdg;

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    iput-object v2, p0, Lacgp;->f:Lacdg;

    .line 18
    .line 19
    iput-object v2, p0, Lacgp;->g:Lacdg;

    .line 20
    .line 21
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    invoke-super {p0, v0}, Lacir;->q(Lacdg;)V

    .line 25
    .line 26
    .line 27
    :cond_1
    if-eqz v1, :cond_2

    .line 28
    .line 29
    invoke-super {p0, v1}, Lacir;->r(Lacdg;)V

    .line 30
    .line 31
    .line 32
    :cond_2
    :goto_0
    return-void

    .line 33
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 34
    throw v0

    .line 35
    :catchall_0
    move-exception v0

    .line 36
    goto :goto_1
.end method

.method public final q(Lacdg;)V
    .locals 2

    .line 1
    const-string v0, "status"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    monitor-enter p0

    .line 7
    :try_start_0
    iget-object v0, p0, Lacgp;->c:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-gez v1, :cond_1

    .line 14
    .line 15
    iput-object p1, p0, Lacgp;->e:Lacdg;

    .line 16
    .line 17
    const v1, 0x7fffffff

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;->addAndGet(I)I

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    iput-object p1, p0, Lacgp;->f:Lacdg;

    .line 30
    .line 31
    monitor-exit p0

    .line 32
    goto :goto_0

    .line 33
    :cond_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 34
    invoke-super {p0, p1}, Lacir;->q(Lacdg;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_1
    :try_start_1
    monitor-exit p0

    .line 39
    :goto_0
    return-void

    .line 40
    :goto_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 41
    throw p1

    .line 42
    :catchall_0
    move-exception p1

    .line 43
    goto :goto_1
.end method

.method public final r(Lacdg;)V
    .locals 2

    .line 1
    const-string v0, "status"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    monitor-enter p0

    .line 7
    :try_start_0
    iget-object v0, p0, Lacgp;->c:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-gez v1, :cond_0

    .line 14
    .line 15
    iput-object p1, p0, Lacgp;->e:Lacdg;

    .line 16
    .line 17
    const v1, 0x7fffffff

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;->addAndGet(I)I

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    iget-object v1, p0, Lacgp;->g:Lacdg;

    .line 25
    .line 26
    if-eqz v1, :cond_1

    .line 27
    .line 28
    monitor-exit p0

    .line 29
    goto :goto_1

    .line 30
    :cond_1
    :goto_0
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    if-eqz v0, :cond_2

    .line 35
    .line 36
    iput-object p1, p0, Lacgp;->g:Lacdg;

    .line 37
    .line 38
    monitor-exit p0

    .line 39
    goto :goto_1

    .line 40
    :cond_2
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 41
    invoke-super {p0, p1}, Lacir;->r(Lacdg;)V

    .line 42
    .line 43
    .line 44
    :goto_1
    return-void

    .line 45
    :goto_2
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 46
    throw p1

    .line 47
    :catchall_0
    move-exception p1

    .line 48
    goto :goto_2
.end method
