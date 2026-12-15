.class public final Lacia;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laclg;


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Lacdm;

.field public c:Ljava/lang/Runnable;

.field public d:Ljava/lang/Runnable;

.field public e:Ljava/lang/Runnable;

.field public f:Laclf;

.field public g:Ljava/util/Collection;

.field public volatile h:Laaup;

.field private final i:Lacak;

.field private final j:Ljava/util/concurrent/Executor;


# direct methods
.method public constructor <init>(Ljava/util/concurrent/Executor;Lacdm;)V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const-class v0, Lacia;

    .line 5
    .line 6
    invoke-static {v0}, Lacak;->b(Ljava/lang/Class;)Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    new-instance v1, Lacak;

    .line 11
    .line 12
    sget-object v2, Lacak;->a:Ljava/util/concurrent/atomic/AtomicLong;

    .line 13
    .line 14
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicLong;->incrementAndGet()J

    .line 15
    .line 16
    .line 17
    move-result-wide v2

    .line 18
    const/4 v4, 0x0

    .line 19
    invoke-direct {v1, v0, v4, v2, v3}, Lacak;-><init>(Ljava/lang/String;Ljava/lang/String;J)V

    .line 20
    .line 21
    .line 22
    iput-object v1, p0, Lacia;->i:Lacak;

    .line 23
    .line 24
    new-instance v0, Ljava/lang/Object;

    .line 25
    .line 26
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 27
    .line 28
    .line 29
    iput-object v0, p0, Lacia;->a:Ljava/lang/Object;

    .line 30
    .line 31
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 32
    .line 33
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 34
    .line 35
    .line 36
    iput-object v0, p0, Lacia;->g:Ljava/util/Collection;

    .line 37
    .line 38
    new-instance v0, Laaup;

    .line 39
    .line 40
    invoke-direct {v0, v4, v4}, Laaup;-><init>(Lacbb;Lacdg;)V

    .line 41
    .line 42
    .line 43
    iput-object v0, p0, Lacia;->h:Laaup;

    .line 44
    .line 45
    iput-object p1, p0, Lacia;->j:Ljava/util/concurrent/Executor;

    .line 46
    .line 47
    iput-object p2, p0, Lacia;->b:Lacdm;

    .line 48
    .line 49
    return-void
.end method

.method private static f(Lacax;)Ljava/lang/String;
    .locals 3

    .line 1
    if-eqz p0, :cond_2

    .line 2
    .line 3
    iget-object v0, p0, Lacax;->b:Lacba;

    .line 4
    .line 5
    if-nez v0, :cond_3

    .line 6
    .line 7
    iget-object v0, p0, Lacax;->c:Lacdg;

    .line 8
    .line 9
    invoke-virtual {v0}, Lacdg;->g()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-nez v1, :cond_1

    .line 14
    .line 15
    iget-object p0, v0, Lacdg;->o:Lacdd;

    .line 16
    .line 17
    iget-object v0, v0, Lacdg;->p:Ljava/lang/String;

    .line 18
    .line 19
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    if-nez v0, :cond_0

    .line 24
    .line 25
    const-string v0, ""

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    const-string v1, ": "

    .line 29
    .line 30
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    :goto_0
    new-instance v1, Ljava/lang/StringBuilder;

    .line 35
    .line 36
    const-string v2, "wait_for_ready RPC failed with status: "

    .line 37
    .line 38
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 42
    .line 43
    .line 44
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 45
    .line 46
    .line 47
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    goto :goto_1

    .line 52
    :cond_1
    iget-object p0, p0, Lacax;->f:Ljava/lang/String;

    .line 53
    .line 54
    if-nez p0, :cond_4

    .line 55
    .line 56
    :cond_2
    const-string p0, "client channel: waiting for picker"

    .line 57
    .line 58
    goto :goto_1

    .line 59
    :cond_3
    const-string p0, "subchannel returned by LB picker has no connected subchannel"

    .line 60
    .line 61
    :cond_4
    :goto_1
    return-object p0
.end method

.method private static g(Lacax;)Ljava/lang/String;
    .locals 1

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Lacax;->b:Lacba;

    .line 4
    .line 5
    if-nez v0, :cond_2

    .line 6
    .line 7
    iget-object v0, p0, Lacax;->c:Lacdg;

    .line 8
    .line 9
    invoke-virtual {v0}, Lacdg;->g()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    iget-object p0, p0, Lacax;->e:Ljava/lang/String;

    .line 16
    .line 17
    if-nez p0, :cond_3

    .line 18
    .line 19
    :cond_0
    const-string p0, "connecting"

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_1
    const-string p0, "picker_failing_with_wait_for_ready"

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_2
    const-string p0, "subchannel_state_mismatch"

    .line 26
    .line 27
    :cond_3
    :goto_0
    return-object p0
.end method


# virtual methods
.method final a(Lacbb;)V
    .locals 13

    .line 1
    iget-object v0, p0, Lacia;->a:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Lacia;->h:Laaup;

    .line 5
    .line 6
    new-instance v2, Laaup;

    .line 7
    .line 8
    iget-object v1, v1, Laaup;->a:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast v1, Lacdg;

    .line 11
    .line 12
    invoke-direct {v2, p1, v1}, Laaup;-><init>(Lacbb;Lacdg;)V

    .line 13
    .line 14
    .line 15
    iput-object v2, p0, Lacia;->h:Laaup;

    .line 16
    .line 17
    if-eqz p1, :cond_9

    .line 18
    .line 19
    invoke-virtual {p0}, Lacia;->e()Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-eqz v1, :cond_9

    .line 24
    .line 25
    new-instance v1, Ljava/util/ArrayList;

    .line 26
    .line 27
    iget-object v2, p0, Lacia;->g:Ljava/util/Collection;

    .line 28
    .line 29
    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 30
    .line 31
    .line 32
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 33
    new-instance v0, Ljava/util/ArrayList;

    .line 34
    .line 35
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 36
    .line 37
    .line 38
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 39
    .line 40
    .line 41
    move-result v2

    .line 42
    const/4 v3, 0x0

    .line 43
    :goto_0
    if-ge v3, v2, :cond_4

    .line 44
    .line 45
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v4

    .line 49
    check-cast v4, Lachz;

    .line 50
    .line 51
    iget-object v5, v4, Lachz;->a:Lacay;

    .line 52
    .line 53
    invoke-virtual {p1, v5}, Lacbb;->a(Lacay;)Lacax;

    .line 54
    .line 55
    .line 56
    move-result-object v6

    .line 57
    iget-object v7, v5, Lacay;->a:Labyz;

    .line 58
    .line 59
    invoke-virtual {v7}, Labyz;->g()Z

    .line 60
    .line 61
    .line 62
    move-result v8

    .line 63
    if-eqz v8, :cond_0

    .line 64
    .line 65
    invoke-virtual {v6}, Lacax;->c()Z

    .line 66
    .line 67
    .line 68
    move-result v8

    .line 69
    if-eqz v8, :cond_0

    .line 70
    .line 71
    iget-object v8, v6, Lacax;->c:Lacdg;

    .line 72
    .line 73
    iput-object v8, v4, Lachz;->d:Lacdg;

    .line 74
    .line 75
    :cond_0
    invoke-virtual {v7}, Labyz;->g()Z

    .line 76
    .line 77
    .line 78
    move-result v8

    .line 79
    invoke-static {v6, v8}, Lacjc;->c(Lacax;Z)Lache;

    .line 80
    .line 81
    .line 82
    move-result-object v8

    .line 83
    if-eqz v8, :cond_3

    .line 84
    .line 85
    invoke-virtual {v4}, Lachz;->q()V

    .line 86
    .line 87
    .line 88
    iget-object v6, p0, Lacia;->j:Ljava/util/concurrent/Executor;

    .line 89
    .line 90
    iget-object v9, v7, Labyz;->c:Ljava/util/concurrent/Executor;

    .line 91
    .line 92
    if-eqz v9, :cond_1

    .line 93
    .line 94
    move-object v6, v9

    .line 95
    :cond_1
    iget-object v9, v4, Lachz;->b:Labzq;

    .line 96
    .line 97
    invoke-virtual {v9}, Labzq;->a()Labzq;

    .line 98
    .line 99
    .line 100
    move-result-object v10

    .line 101
    :try_start_1
    iget-object v11, v5, Lacay;->c:Lacce;

    .line 102
    .line 103
    iget-object v5, v5, Lacay;->b:Lacca;

    .line 104
    .line 105
    iget-object v12, v4, Lachz;->c:[Labzf;

    .line 106
    .line 107
    invoke-interface {v8, v11, v5, v7, v12}, Lache;->b(Lacce;Lacca;Labyz;[Labzf;)Lachb;

    .line 108
    .line 109
    .line 110
    move-result-object v5
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 111
    invoke-virtual {v9, v10}, Labzq;->c(Labzq;)V

    .line 112
    .line 113
    .line 114
    invoke-virtual {v4, v5}, Lachz;->p(Lachb;)Ljava/lang/Runnable;

    .line 115
    .line 116
    .line 117
    move-result-object v5

    .line 118
    if-eqz v5, :cond_2

    .line 119
    .line 120
    invoke-interface {v6, v5}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 121
    .line 122
    .line 123
    :cond_2
    invoke-virtual {v0, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 124
    .line 125
    .line 126
    goto :goto_1

    .line 127
    :catchall_0
    move-exception p0

    .line 128
    iget-object p1, v4, Lachz;->b:Labzq;

    .line 129
    .line 130
    invoke-virtual {p1, v10}, Labzq;->c(Labzq;)V

    .line 131
    .line 132
    .line 133
    throw p0

    .line 134
    :cond_3
    invoke-static {v6}, Lacia;->g(Lacax;)Ljava/lang/String;

    .line 135
    .line 136
    .line 137
    move-result-object v5

    .line 138
    invoke-static {v6}, Lacia;->f(Lacax;)Ljava/lang/String;

    .line 139
    .line 140
    .line 141
    move-result-object v6

    .line 142
    invoke-virtual {v4, v5, v6}, Lachz;->s(Ljava/lang/String;Ljava/lang/String;)V

    .line 143
    .line 144
    .line 145
    :goto_1
    add-int/lit8 v3, v3, 0x1

    .line 146
    .line 147
    goto :goto_0

    .line 148
    :cond_4
    iget-object p1, p0, Lacia;->a:Ljava/lang/Object;

    .line 149
    .line 150
    monitor-enter p1

    .line 151
    :try_start_2
    invoke-virtual {p0}, Lacia;->e()Z

    .line 152
    .line 153
    .line 154
    move-result v1

    .line 155
    if-nez v1, :cond_5

    .line 156
    .line 157
    monitor-exit p1

    .line 158
    goto :goto_4

    .line 159
    :cond_5
    invoke-virtual {v0}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    .line 160
    .line 161
    .line 162
    move-result-object v0

    .line 163
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 164
    .line 165
    .line 166
    move-result v1

    .line 167
    if-eqz v1, :cond_6

    .line 168
    .line 169
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 170
    .line 171
    .line 172
    move-result-object v1

    .line 173
    check-cast v1, Lachz;

    .line 174
    .line 175
    iget-object v2, p0, Lacia;->g:Ljava/util/Collection;

    .line 176
    .line 177
    invoke-interface {v2, v1}, Ljava/util/Collection;->remove(Ljava/lang/Object;)Z

    .line 178
    .line 179
    .line 180
    goto :goto_2

    .line 181
    :cond_6
    iget-object v0, p0, Lacia;->g:Ljava/util/Collection;

    .line 182
    .line 183
    invoke-interface {v0}, Ljava/util/Collection;->isEmpty()Z

    .line 184
    .line 185
    .line 186
    move-result v0

    .line 187
    if-eqz v0, :cond_7

    .line 188
    .line 189
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 190
    .line 191
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 192
    .line 193
    .line 194
    iput-object v0, p0, Lacia;->g:Ljava/util/Collection;

    .line 195
    .line 196
    :cond_7
    invoke-virtual {p0}, Lacia;->e()Z

    .line 197
    .line 198
    .line 199
    move-result v0

    .line 200
    if-nez v0, :cond_8

    .line 201
    .line 202
    iget-object v0, p0, Lacia;->b:Lacdm;

    .line 203
    .line 204
    iget-object v1, p0, Lacia;->d:Ljava/lang/Runnable;

    .line 205
    .line 206
    invoke-virtual {v0, v1}, Lacdm;->b(Ljava/lang/Runnable;)V

    .line 207
    .line 208
    .line 209
    iget-object v1, p0, Lacia;->h:Laaup;

    .line 210
    .line 211
    iget-object v1, v1, Laaup;->a:Ljava/lang/Object;

    .line 212
    .line 213
    if-eqz v1, :cond_8

    .line 214
    .line 215
    iget-object v1, p0, Lacia;->e:Ljava/lang/Runnable;

    .line 216
    .line 217
    if-eqz v1, :cond_8

    .line 218
    .line 219
    invoke-virtual {v0, v1}, Lacdm;->b(Ljava/lang/Runnable;)V

    .line 220
    .line 221
    .line 222
    const/4 v0, 0x0

    .line 223
    iput-object v0, p0, Lacia;->e:Ljava/lang/Runnable;

    .line 224
    .line 225
    :cond_8
    monitor-exit p1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 226
    iget-object p0, p0, Lacia;->b:Lacdm;

    .line 227
    .line 228
    invoke-virtual {p0}, Lacdm;->a()V

    .line 229
    .line 230
    .line 231
    goto :goto_4

    .line 232
    :goto_3
    :try_start_3
    monitor-exit p1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 233
    throw p0

    .line 234
    :catchall_1
    move-exception p0

    .line 235
    goto :goto_3

    .line 236
    :cond_9
    :try_start_4
    monitor-exit v0

    .line 237
    :goto_4
    return-void

    .line 238
    :goto_5
    monitor-exit v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 239
    throw p0

    .line 240
    :catchall_2
    move-exception p0

    .line 241
    goto :goto_5
.end method

.method public final b(Lacce;Lacca;Labyz;[Labzf;)Lachb;
    .locals 6

    .line 1
    :try_start_0
    new-instance v2, Lacay;

    .line 2
    .line 3
    new-instance v0, Laclt;

    .line 4
    .line 5
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    invoke-direct {v2, p1, p2, p3, v0}, Lacay;-><init>(Lacce;Lacca;Labyz;Lacaw;)V

    .line 9
    .line 10
    .line 11
    iget-object p1, p0, Lacia;->h:Laaup;

    .line 12
    .line 13
    :goto_0
    iget-object p2, p1, Laaup;->a:Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_5

    .line 14
    .line 15
    if-eqz p2, :cond_0

    .line 16
    .line 17
    :try_start_1
    new-instance p1, Lacil;

    .line 18
    .line 19
    check-cast p2, Lacdg;

    .line 20
    .line 21
    invoke-direct {p1, p2, p4}, Lacil;-><init>(Lacdg;[Labzf;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 22
    .line 23
    .line 24
    goto :goto_1

    .line 25
    :cond_0
    :try_start_2
    iget-object p2, p1, Laaup;->b:Ljava/lang/Object;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_5

    .line 26
    .line 27
    if-eqz p2, :cond_1

    .line 28
    .line 29
    :try_start_3
    check-cast p2, Lacbb;

    .line 30
    .line 31
    invoke-virtual {p2, v2}, Lacbb;->a(Lacay;)Lacax;

    .line 32
    .line 33
    .line 34
    move-result-object p2

    .line 35
    iget-object p3, v2, Lacay;->a:Labyz;

    .line 36
    .line 37
    invoke-virtual {p3}, Labyz;->g()Z

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    invoke-static {p2, v0}, Lacjc;->c(Lacax;Z)Lache;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    if-eqz v0, :cond_2

    .line 46
    .line 47
    iget-object p1, v2, Lacay;->c:Lacce;

    .line 48
    .line 49
    iget-object p2, v2, Lacay;->b:Lacca;

    .line 50
    .line 51
    invoke-interface {v0, p1, p2, p3, p4}, Lache;->b(Lacce;Lacca;Labyz;[Labzf;)Lachb;

    .line 52
    .line 53
    .line 54
    move-result-object p1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 55
    :goto_1
    move-object v1, p0

    .line 56
    goto :goto_3

    .line 57
    :catchall_0
    move-exception v0

    .line 58
    move-object p1, v0

    .line 59
    move-object v1, p0

    .line 60
    goto/16 :goto_7

    .line 61
    .line 62
    :cond_1
    const/4 p2, 0x0

    .line 63
    :cond_2
    :try_start_4
    iget-object p3, p0, Lacia;->a:Ljava/lang/Object;

    .line 64
    .line 65
    monitor-enter p3
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_5

    .line 66
    :try_start_5
    iget-object v0, p0, Lacia;->h:Laaup;

    .line 67
    .line 68
    if-ne p1, v0, :cond_6

    .line 69
    .line 70
    invoke-static {p2}, Lacia;->g(Lacax;)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v4

    .line 74
    invoke-static {p2}, Lacia;->f(Lacax;)Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v5

    .line 78
    new-instance v0, Lachz;
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 79
    .line 80
    move-object v1, p0

    .line 81
    move-object v3, p4

    .line 82
    :try_start_6
    invoke-direct/range {v0 .. v5}, Lachz;-><init>(Lacia;Lacay;[Labzf;Ljava/lang/String;Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    iget-object p0, v2, Lacay;->a:Labyz;

    .line 86
    .line 87
    invoke-virtual {p0}, Labyz;->g()Z

    .line 88
    .line 89
    .line 90
    move-result p0

    .line 91
    if-eqz p0, :cond_3

    .line 92
    .line 93
    if-eqz p2, :cond_3

    .line 94
    .line 95
    invoke-virtual {p2}, Lacax;->c()Z

    .line 96
    .line 97
    .line 98
    move-result p0

    .line 99
    if-eqz p0, :cond_3

    .line 100
    .line 101
    iget-object p0, p2, Lacax;->c:Lacdg;

    .line 102
    .line 103
    iput-object p0, v0, Lachz;->d:Lacdg;

    .line 104
    .line 105
    :cond_3
    iget-object p0, v1, Lacia;->g:Ljava/util/Collection;

    .line 106
    .line 107
    invoke-interface {p0, v0}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 108
    .line 109
    .line 110
    monitor-enter p3
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 111
    :try_start_7
    iget-object p0, v1, Lacia;->g:Ljava/util/Collection;

    .line 112
    .line 113
    invoke-interface {p0}, Ljava/util/Collection;->size()I

    .line 114
    .line 115
    .line 116
    move-result p0

    .line 117
    monitor-exit p3
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 118
    const/4 p1, 0x1

    .line 119
    if-ne p0, p1, :cond_4

    .line 120
    .line 121
    :try_start_8
    iget-object p0, v1, Lacia;->b:Lacdm;

    .line 122
    .line 123
    iget-object p1, v1, Lacia;->c:Ljava/lang/Runnable;

    .line 124
    .line 125
    invoke-virtual {p0, p1}, Lacdm;->b(Ljava/lang/Runnable;)V

    .line 126
    .line 127
    .line 128
    :cond_4
    array-length p0, v3

    .line 129
    const/4 p1, 0x0

    .line 130
    :goto_2
    if-ge p1, p0, :cond_5

    .line 131
    .line 132
    aget-object p2, v3, p1

    .line 133
    .line 134
    add-int/lit8 p1, p1, 0x1

    .line 135
    .line 136
    goto :goto_2

    .line 137
    :cond_5
    monitor-exit p3
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 138
    move-object p1, v0

    .line 139
    :goto_3
    iget-object p0, v1, Lacia;->b:Lacdm;

    .line 140
    .line 141
    invoke-virtual {p0}, Lacdm;->a()V

    .line 142
    .line 143
    .line 144
    return-object p1

    .line 145
    :goto_4
    :try_start_9
    monitor-exit p3
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_1

    .line 146
    :try_start_a
    throw p0

    .line 147
    :catchall_1
    move-exception v0

    .line 148
    move-object p0, v0

    .line 149
    goto :goto_4

    .line 150
    :cond_6
    move-object v1, p0

    .line 151
    move-object v3, p4

    .line 152
    monitor-exit p3

    .line 153
    move-object p1, v0

    .line 154
    move-object p0, v1

    .line 155
    move-object p4, v3

    .line 156
    goto/16 :goto_0

    .line 157
    .line 158
    :catchall_2
    move-exception v0

    .line 159
    move-object v1, p0

    .line 160
    move-object p0, v0

    .line 161
    :goto_5
    monitor-exit p3
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_4

    .line 162
    :try_start_b
    throw p0
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_3

    .line 163
    :catchall_3
    move-exception v0

    .line 164
    goto :goto_6

    .line 165
    :catchall_4
    move-exception v0

    .line 166
    move-object p0, v0

    .line 167
    goto :goto_5

    .line 168
    :catchall_5
    move-exception v0

    .line 169
    move-object v1, p0

    .line 170
    :goto_6
    move-object p1, v0

    .line 171
    :goto_7
    iget-object p0, v1, Lacia;->b:Lacdm;

    .line 172
    .line 173
    invoke-virtual {p0}, Lacdm;->a()V

    .line 174
    .line 175
    .line 176
    throw p1
.end method

.method public final c()Lacak;
    .locals 0

    .line 1
    iget-object p0, p0, Lacia;->i:Lacak;

    .line 2
    .line 3
    return-object p0
.end method

.method public final d(Laclf;)Ljava/lang/Runnable;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final e()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lacia;->a:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object p0, p0, Lacia;->g:Ljava/util/Collection;

    .line 5
    .line 6
    invoke-interface {p0}, Ljava/util/Collection;->isEmpty()Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    xor-int/lit8 p0, p0, 0x1

    .line 11
    .line 12
    monitor-exit v0

    .line 13
    return p0

    .line 14
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    throw p0

    .line 16
    :catchall_0
    move-exception p0

    .line 17
    goto :goto_0
.end method

.method public final q(Lacdg;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lacia;->a:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Lacia;->h:Laaup;

    .line 5
    .line 6
    iget-object v1, v1, Laaup;->a:Ljava/lang/Object;

    .line 7
    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    monitor-exit v0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget-object v1, p0, Lacia;->h:Laaup;

    .line 13
    .line 14
    new-instance v2, Laaup;

    .line 15
    .line 16
    iget-object v1, v1, Laaup;->b:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast v1, Lacbb;

    .line 19
    .line 20
    invoke-direct {v2, v1, p1}, Laaup;-><init>(Lacbb;Lacdg;)V

    .line 21
    .line 22
    .line 23
    iput-object v2, p0, Lacia;->h:Laaup;

    .line 24
    .line 25
    iget-object p1, p0, Lacia;->b:Lacdm;

    .line 26
    .line 27
    new-instance v1, Lzxh;

    .line 28
    .line 29
    const/16 v2, 0xb

    .line 30
    .line 31
    invoke-direct {v1, p0, v2}, Lzxh;-><init>(Lacia;I)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {p1, v1}, Lacdm;->b(Ljava/lang/Runnable;)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p0}, Lacia;->e()Z

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    if-nez v1, :cond_1

    .line 42
    .line 43
    iget-object v1, p0, Lacia;->e:Ljava/lang/Runnable;

    .line 44
    .line 45
    if-eqz v1, :cond_1

    .line 46
    .line 47
    invoke-virtual {p1, v1}, Lacdm;->b(Ljava/lang/Runnable;)V

    .line 48
    .line 49
    .line 50
    const/4 p1, 0x0

    .line 51
    iput-object p1, p0, Lacia;->e:Ljava/lang/Runnable;

    .line 52
    .line 53
    :cond_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 54
    iget-object p0, p0, Lacia;->b:Lacdm;

    .line 55
    .line 56
    invoke-virtual {p0}, Lacdm;->a()V

    .line 57
    .line 58
    .line 59
    :goto_0
    return-void

    .line 60
    :goto_1
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 61
    throw p0

    .line 62
    :catchall_0
    move-exception p0

    .line 63
    goto :goto_1
.end method

.method public final r(Lacdg;)V
    .locals 6

    .line 1
    invoke-virtual {p0, p1}, Lacia;->q(Lacdg;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lacia;->a:Ljava/lang/Object;

    .line 5
    .line 6
    monitor-enter v0

    .line 7
    :try_start_0
    iget-object v1, p0, Lacia;->g:Ljava/util/Collection;

    .line 8
    .line 9
    iget-object v2, p0, Lacia;->e:Ljava/lang/Runnable;

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    iput-object v3, p0, Lacia;->e:Ljava/lang/Runnable;

    .line 13
    .line 14
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 15
    .line 16
    .line 17
    move-result v3

    .line 18
    if-nez v3, :cond_0

    .line 19
    .line 20
    sget-object v3, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 21
    .line 22
    iput-object v3, p0, Lacia;->g:Ljava/util/Collection;

    .line 23
    .line 24
    :cond_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    if-eqz v2, :cond_3

    .line 26
    .line 27
    invoke-interface {v1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    if-eqz v1, :cond_2

    .line 36
    .line 37
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    check-cast v1, Lachz;

    .line 42
    .line 43
    new-instance v3, Lacil;

    .line 44
    .line 45
    sget-object v4, Lachc;->b:Lachc;

    .line 46
    .line 47
    iget-object v5, v1, Lachz;->c:[Labzf;

    .line 48
    .line 49
    invoke-direct {v3, p1, v4, v5}, Lacil;-><init>(Lacdg;Lachc;[Labzf;)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {v1, v3}, Lachz;->p(Lachb;)Ljava/lang/Runnable;

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    if-eqz v1, :cond_1

    .line 57
    .line 58
    invoke-interface {v1}, Ljava/lang/Runnable;->run()V

    .line 59
    .line 60
    .line 61
    :cond_1
    goto :goto_0

    .line 62
    :cond_2
    iget-object p0, p0, Lacia;->b:Lacdm;

    .line 63
    .line 64
    invoke-virtual {p0, v2}, Lacdm;->execute(Ljava/lang/Runnable;)V

    .line 65
    .line 66
    .line 67
    :cond_3
    return-void

    .line 68
    :goto_1
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 69
    throw p0

    .line 70
    :catchall_0
    move-exception p0

    .line 71
    goto :goto_1
.end method
