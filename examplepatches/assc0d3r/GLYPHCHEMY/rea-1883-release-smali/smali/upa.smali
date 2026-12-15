.class public final Lupa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lukn;


# instance fields
.field public final a:Lunb;

.field public final b:Luka;

.field public final d:Luka;

.field public final e:Luka;

.field public final f:Lumn;

.field public final g:Luom;

.field public final h:Ljava/util/Map;

.field public final i:Ljava/util/Map;

.field public final j:Lwyx;

.field public final k:Luip;

.field public final l:Ladxy;

.field private final m:Lyce;


# direct methods
.method public constructor <init>(Lunb;Luka;Luka;Luka;Lyce;Lumn;Luip;ILwyx;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/HashMap;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lupa;->h:Ljava/util/Map;

    .line 10
    .line 11
    new-instance v0, Ljava/util/HashMap;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lupa;->i:Ljava/util/Map;

    .line 17
    .line 18
    iput-object p1, p0, Lupa;->a:Lunb;

    .line 19
    .line 20
    iput-object p2, p0, Lupa;->b:Luka;

    .line 21
    .line 22
    iput-object p3, p0, Lupa;->d:Luka;

    .line 23
    .line 24
    iput-object p4, p0, Lupa;->e:Luka;

    .line 25
    .line 26
    iput-object p5, p0, Lupa;->m:Lyce;

    .line 27
    .line 28
    iput-object p6, p0, Lupa;->f:Lumn;

    .line 29
    .line 30
    iput-object p7, p0, Lupa;->k:Luip;

    .line 31
    .line 32
    new-instance p2, Ladxy;

    .line 33
    .line 34
    invoke-direct {p2, p0}, Ladxy;-><init>(Lupa;)V

    .line 35
    .line 36
    .line 37
    iput-object p2, p0, Lupa;->l:Ladxy;

    .line 38
    .line 39
    new-instance p3, Luom;

    .line 40
    .line 41
    invoke-direct {p3, p1, p5, p2, p8}, Luom;-><init>(Lunb;Lyce;Ladxy;I)V

    .line 42
    .line 43
    .line 44
    iput-object p3, p0, Lupa;->g:Luom;

    .line 45
    .line 46
    iput-object p9, p0, Lupa;->j:Lwyx;

    .line 47
    .line 48
    return-void
.end method

.method private final declared-synchronized j(Ljava/lang/String;Lupf;)Lupf;
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lupa;->h:Ljava/util/Map;

    .line 3
    .line 4
    invoke-interface {v0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    check-cast v1, Lupf;

    .line 9
    .line 10
    invoke-interface {v0, p1, p2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    .line 12
    .line 13
    monitor-exit p0

    .line 14
    return-object v1

    .line 15
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 16
    throw p1

    .line 17
    :catchall_0
    move-exception p1

    .line 18
    goto :goto_0
.end method


# virtual methods
.method public final a(Ljava/lang/String;Ljava/util/Set;)Lycb;
    .locals 2

    .line 1
    new-instance v0, Ltbd;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, p0, p1, p2, v1}, Ltbd;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    new-instance p1, Lycw;

    .line 8
    .line 9
    invoke-direct {p1, v0}, Lycw;-><init>(Lyag;)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lupa;->m:Lyce;

    .line 13
    .line 14
    invoke-interface {p0, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 15
    .line 16
    .line 17
    return-object p1
.end method

.method public final b(Ljava/lang/String;Ljava/util/Set;Ljava/util/Set;)Lycb;
    .locals 11

    .line 1
    :try_start_0
    iget-object v0, p0, Lupa;->f:Lumn;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Lumn;->b(Ljava/lang/String;)Ljava/util/List;

    .line 4
    .line 5
    .line 6
    move-result-object v0
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 7
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 14
    .line 15
    new-instance p1, Lybx;

    .line 16
    .line 17
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    return-object p1

    .line 21
    :cond_0
    sget-object v1, Lujt;->a:Lxin;

    .line 22
    .line 23
    new-instance v1, Ljava/util/ArrayList;

    .line 24
    .line 25
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 26
    .line 27
    .line 28
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    const/16 v3, 0xb

    .line 37
    .line 38
    const/4 v4, 0x1

    .line 39
    if-eqz v2, :cond_6

    .line 40
    .line 41
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    check-cast v2, Lumm;

    .line 46
    .line 47
    iget-object v5, v2, Lumm;->a:Lukd;

    .line 48
    .line 49
    invoke-interface {p2, v5}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    move-result v6

    .line 53
    if-nez v6, :cond_5

    .line 54
    .line 55
    iget-object v6, p0, Lupa;->a:Lunb;

    .line 56
    .line 57
    move-object v7, v5

    .line 58
    check-cast v7, Luix;

    .line 59
    .line 60
    iget-object v7, v7, Luix;->a:Ljava/lang/String;

    .line 61
    .line 62
    invoke-virtual {v6, v7}, Lunb;->s(Ljava/lang/String;)Z

    .line 63
    .line 64
    .line 65
    move-result v6

    .line 66
    if-nez v6, :cond_2

    .line 67
    .line 68
    invoke-interface {p3, v5}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 69
    .line 70
    .line 71
    move-result v6

    .line 72
    if-eq v4, v6, :cond_1

    .line 73
    .line 74
    const/4 v6, 0x2

    .line 75
    goto :goto_1

    .line 76
    :cond_1
    const/4 v6, 0x3

    .line 77
    goto :goto_1

    .line 78
    :cond_2
    move v6, v4

    .line 79
    :goto_1
    sget-object v7, Lujt;->a:Lxin;

    .line 80
    .line 81
    iget-object v7, p0, Lupa;->g:Luom;

    .line 82
    .line 83
    sget-object v8, Lujt;->c:Lxin;

    .line 84
    .line 85
    iget-object v8, v7, Luom;->a:Ljava/util/Map;

    .line 86
    .line 87
    invoke-interface {v8, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v8

    .line 91
    check-cast v8, Lyay;

    .line 92
    .line 93
    if-eqz v8, :cond_3

    .line 94
    .line 95
    iget-object v8, v8, Lyay;->c:Ljava/lang/Object;

    .line 96
    .line 97
    invoke-interface {v8, v4}, Lycb;->cancel(Z)Z

    .line 98
    .line 99
    .line 100
    :cond_3
    new-instance v4, Ljava/util/ArrayList;

    .line 101
    .line 102
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 103
    .line 104
    .line 105
    iget-object v8, v7, Luom;->f:Ladxy;

    .line 106
    .line 107
    invoke-virtual {v8}, Ladxy;->g()Ljava/lang/Iterable;

    .line 108
    .line 109
    .line 110
    move-result-object v9

    .line 111
    invoke-virtual {v8}, Ladxy;->h()Ljava/lang/Iterable;

    .line 112
    .line 113
    .line 114
    move-result-object v10

    .line 115
    invoke-virtual {v8}, Ladxy;->i()Ljava/lang/Iterable;

    .line 116
    .line 117
    .line 118
    move-result-object v8

    .line 119
    invoke-static {v9, v10, v8}, Lwxp;->b(Ljava/lang/Iterable;Ljava/lang/Iterable;Ljava/lang/Iterable;)Lwxp;

    .line 120
    .line 121
    .line 122
    move-result-object v8

    .line 123
    invoke-interface {v8}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 124
    .line 125
    .line 126
    move-result-object v8

    .line 127
    :goto_2
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 128
    .line 129
    .line 130
    move-result v9

    .line 131
    if-eqz v9, :cond_4

    .line 132
    .line 133
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    move-result-object v9

    .line 137
    check-cast v9, Luji;

    .line 138
    .line 139
    invoke-interface {v9, v5}, Luji;->b(Lukd;)Lycb;

    .line 140
    .line 141
    .line 142
    move-result-object v9

    .line 143
    invoke-static {v9}, Lxku;->aj(Lycb;)Lycb;

    .line 144
    .line 145
    .line 146
    move-result-object v9

    .line 147
    invoke-interface {v4, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 148
    .line 149
    .line 150
    goto :goto_2

    .line 151
    :cond_4
    new-instance v8, Laccp;

    .line 152
    .line 153
    const/4 v9, 0x0

    .line 154
    invoke-static {v4}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 155
    .line 156
    .line 157
    move-result-object v10

    .line 158
    invoke-direct {v8, v9, v10}, Laccp;-><init>(ZLwyx;)V

    .line 159
    .line 160
    .line 161
    new-instance v9, Lgbc;

    .line 162
    .line 163
    invoke-direct {v9, v4, v5, v3}, Lgbc;-><init>(Ljava/util/List;Lukd;I)V

    .line 164
    .line 165
    .line 166
    iget-object v3, v7, Luom;->b:Lyce;

    .line 167
    .line 168
    invoke-virtual {v8, v9, v3}, Laccp;->b(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 169
    .line 170
    .line 171
    move-result-object v3

    .line 172
    new-instance v4, Luow;

    .line 173
    .line 174
    invoke-direct {v4, p0, p1, v2, v6}, Luow;-><init>(Lupa;Ljava/lang/String;Lumm;I)V

    .line 175
    .line 176
    .line 177
    iget-object v2, p0, Lupa;->m:Lyce;

    .line 178
    .line 179
    sget v5, Lyab;->c:I

    .line 180
    .line 181
    new-instance v5, Lxzz;

    .line 182
    .line 183
    invoke-direct {v5, v3, v4}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 184
    .line 185
    .line 186
    invoke-static {v2, v5}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 187
    .line 188
    .line 189
    move-result-object v2

    .line 190
    invoke-interface {v3, v5, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 191
    .line 192
    .line 193
    invoke-interface {v1, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 194
    .line 195
    .line 196
    sget-object v2, Lujt;->a:Lxin;

    .line 197
    .line 198
    :cond_5
    goto/16 :goto_0

    .line 199
    .line 200
    :cond_6
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 201
    .line 202
    .line 203
    move-result p1

    .line 204
    if-lez p1, :cond_7

    .line 205
    .line 206
    sget-object p1, Lujt;->a:Lxin;

    .line 207
    .line 208
    new-instance p1, Lyaq;

    .line 209
    .line 210
    invoke-static {v1}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 211
    .line 212
    .line 213
    move-result-object p2

    .line 214
    invoke-direct {p1, p2, v4}, Lyaq;-><init>(Lwyn;Z)V

    .line 215
    .line 216
    .line 217
    new-instance p2, Lsdc;

    .line 218
    .line 219
    invoke-direct {p2, v3}, Lsdc;-><init>(I)V

    .line 220
    .line 221
    .line 222
    iget-object p0, p0, Lupa;->m:Lyce;

    .line 223
    .line 224
    sget p3, Lyab;->c:I

    .line 225
    .line 226
    new-instance p3, Lxzz;

    .line 227
    .line 228
    invoke-direct {p3, p1, p2}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 229
    .line 230
    .line 231
    invoke-static {p0, p3}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 232
    .line 233
    .line 234
    move-result-object p0

    .line 235
    invoke-interface {p1, p3, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 236
    .line 237
    .line 238
    move-object p1, p3

    .line 239
    goto :goto_3

    .line 240
    :cond_7
    sget-object p0, Lujt;->a:Lxin;

    .line 241
    .line 242
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 243
    .line 244
    new-instance p1, Lybx;

    .line 245
    .line 246
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 247
    .line 248
    .line 249
    goto :goto_3

    .line 250
    :catch_0
    move-exception p0

    .line 251
    new-instance p1, Lyco;

    .line 252
    .line 253
    invoke-direct {p1, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 254
    .line 255
    .line 256
    :goto_3
    return-object p1
.end method

.method public final c(Ljava/lang/String;Ljava/util/Collection;Ljava/util/Set;)Lycb;
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    new-array v1, v0, [Ljava/lang/Object;

    .line 3
    .line 4
    const/4 v2, 0x0

    .line 5
    aput-object p2, v1, v2

    .line 6
    .line 7
    invoke-static {v1, v0}, Lxku;->y([Ljava/lang/Object;I)V

    .line 8
    .line 9
    .line 10
    new-instance p2, Lxed;

    .line 11
    .line 12
    invoke-direct {p2, v1, v0}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0, p1, p2, p3}, Lupa;->d(Ljava/lang/String;Ljava/util/List;Ljava/util/Set;)Lycb;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method

.method public final declared-synchronized d(Ljava/lang/String;Ljava/util/List;Ljava/util/Set;)Lycb;
    .locals 9

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    new-instance v1, Lupf;

    .line 3
    .line 4
    invoke-direct {v1, p1, p2, p3, p0}, Lupf;-><init>(Ljava/lang/String;Ljava/util/List;Ljava/util/Set;Lupa;)V

    .line 5
    .line 6
    .line 7
    invoke-direct {p0, p1, v1}, Lupa;->j(Ljava/lang/String;Lupf;)Lupf;

    .line 8
    .line 9
    .line 10
    move-result-object p2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 11
    if-eqz p2, :cond_0

    .line 12
    .line 13
    :try_start_1
    invoke-virtual {p2}, Lupf;->a()V

    .line 14
    .line 15
    .line 16
    invoke-virtual {v1, p2}, Lupf;->b(Lupf;)V

    .line 17
    .line 18
    .line 19
    sget-object p2, Lujt;->a:Lxin;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :catchall_0
    move-exception v0

    .line 23
    move-object p1, v0

    .line 24
    move-object v1, p0

    .line 25
    goto :goto_1

    .line 26
    :cond_0
    :goto_0
    :try_start_2
    iget-object v2, p0, Lupa;->a:Lunb;

    .line 27
    .line 28
    iget-object v3, p0, Lupa;->m:Lyce;

    .line 29
    .line 30
    iget-object v4, p0, Lupa;->f:Lumn;

    .line 31
    .line 32
    iget-object v5, p0, Lupa;->l:Ladxy;

    .line 33
    .line 34
    iget-object v6, p0, Lupa;->g:Luom;

    .line 35
    .line 36
    const/4 p2, 0x1

    .line 37
    new-array p3, p2, [Lycb;

    .line 38
    .line 39
    iget-object v0, v1, Lupf;->e:Lycb;

    .line 40
    .line 41
    const/4 v7, 0x0

    .line 42
    aput-object v0, p3, v7

    .line 43
    .line 44
    new-instance v8, Laccp;

    .line 45
    .line 46
    invoke-static {p3}, Lwyx;->p([Ljava/lang/Object;)Lwyx;

    .line 47
    .line 48
    .line 49
    move-result-object p3

    .line 50
    invoke-direct {v8, v7, p3}, Laccp;-><init>(ZLwyx;)V

    .line 51
    .line 52
    .line 53
    new-instance v0, Lupd;

    .line 54
    .line 55
    invoke-direct/range {v0 .. v6}, Lupd;-><init>(Lupf;Lunb;Lyce;Lumn;Ladxy;Luom;)V

    .line 56
    .line 57
    .line 58
    move-object p3, v3

    .line 59
    invoke-virtual {v8, v0, p3}, Laccp;->c(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 60
    .line 61
    .line 62
    move-result-object v4

    .line 63
    invoke-virtual {v1, v4}, Lupf;->d(Lycb;)V

    .line 64
    .line 65
    .line 66
    new-array p2, p2, [Lycb;

    .line 67
    .line 68
    aput-object v4, p2, v7

    .line 69
    .line 70
    new-instance v6, Laccp;

    .line 71
    .line 72
    invoke-static {p2}, Lwyx;->p([Ljava/lang/Object;)Lwyx;

    .line 73
    .line 74
    .line 75
    move-result-object p2

    .line 76
    invoke-direct {v6, v7, p2}, Laccp;-><init>(ZLwyx;)V

    .line 77
    .line 78
    .line 79
    new-instance v0, Luov;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 80
    .line 81
    const/4 v5, 0x0

    .line 82
    move-object v2, p1

    .line 83
    move-object v3, v1

    .line 84
    move-object v1, p0

    .line 85
    :try_start_3
    invoke-direct/range {v0 .. v5}, Luov;-><init>(Lupa;Ljava/lang/String;Lupf;Lycb;I)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {v6, v0, p3}, Laccp;->c(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    invoke-static {p0}, Lxku;->aj(Lycb;)Lycb;

    .line 93
    .line 94
    .line 95
    move-result-object p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 96
    monitor-exit v1

    .line 97
    return-object p0

    .line 98
    :catchall_1
    move-exception v0

    .line 99
    move-object v1, p0

    .line 100
    move-object p1, v0

    .line 101
    :goto_1
    :try_start_4
    monitor-exit v1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 102
    throw p1

    .line 103
    :catchall_2
    move-exception v0

    .line 104
    move-object p1, v0

    .line 105
    goto :goto_1
.end method

.method public final declared-synchronized e(Ljava/io/PrintWriter;Z)V
    .locals 11

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    const-string v0, "## Pending pack fetches"

    .line 3
    .line 4
    invoke-virtual {p1, v0}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 5
    .line 6
    .line 7
    invoke-static {}, Luku;->a()Lukt;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const/16 v1, 0x7c

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Lukt;->b(C)V

    .line 14
    .line 15
    .line 16
    const-string v1, "id"

    .line 17
    .line 18
    invoke-static {}, Lulc;->a()Luks;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    iput-object v1, v0, Lukt;->a:Ljava/lang/String;

    .line 23
    .line 24
    invoke-virtual {v0}, Lukt;->a()Luku;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    invoke-virtual {v2, v1}, Luks;->b(Luku;)V

    .line 29
    .line 30
    .line 31
    const-string v1, "-There are no pending fetches-"

    .line 32
    .line 33
    iput-object v1, v2, Luks;->b:Ljava/lang/String;

    .line 34
    .line 35
    iget-object v1, p0, Lupa;->h:Ljava/util/Map;

    .line 36
    .line 37
    invoke-interface {v1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 46
    .line 47
    .line 48
    move-result v3

    .line 49
    const/4 v4, 0x0

    .line 50
    const/4 v5, 0x1

    .line 51
    if-eqz v3, :cond_0

    .line 52
    .line 53
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v3

    .line 57
    check-cast v3, Ljava/lang/String;

    .line 58
    .line 59
    new-array v5, v5, [Ljava/lang/Object;

    .line 60
    .line 61
    aput-object v3, v5, v4

    .line 62
    .line 63
    invoke-virtual {v2, v5}, Luks;->c([Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_0
    invoke-virtual {v2}, Luks;->a()Lukx;

    .line 68
    .line 69
    .line 70
    move-result-object v1

    .line 71
    invoke-virtual {v1, p1}, Lukx;->m(Ljava/io/PrintWriter;)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {p1}, Ljava/io/PrintWriter;->println()V

    .line 75
    .line 76
    .line 77
    const-string v1, "## Namespace download priorities"

    .line 78
    .line 79
    invoke-virtual {p1, v1}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    const-string v1, "namespace"

    .line 83
    .line 84
    invoke-static {}, Lulc;->a()Luks;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    iput-object v1, v0, Lukt;->a:Ljava/lang/String;

    .line 89
    .line 90
    invoke-virtual {v0}, Lukt;->a()Luku;

    .line 91
    .line 92
    .line 93
    move-result-object v1

    .line 94
    invoke-virtual {v2, v1}, Luks;->b(Luku;)V

    .line 95
    .line 96
    .line 97
    const-string v1, "priority"

    .line 98
    .line 99
    iput-object v1, v0, Lukt;->a:Ljava/lang/String;

    .line 100
    .line 101
    invoke-virtual {v0}, Lukt;->a()Luku;

    .line 102
    .line 103
    .line 104
    move-result-object v1

    .line 105
    invoke-virtual {v2, v1}, Luks;->b(Luku;)V

    .line 106
    .line 107
    .line 108
    const-string v1, "-There are no pending fetches-"

    .line 109
    .line 110
    iput-object v1, v2, Luks;->b:Ljava/lang/String;

    .line 111
    .line 112
    iget-object v1, p0, Lupa;->i:Ljava/util/Map;

    .line 113
    .line 114
    invoke-interface {v1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 115
    .line 116
    .line 117
    move-result-object v1

    .line 118
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 119
    .line 120
    .line 121
    move-result-object v1

    .line 122
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 123
    .line 124
    .line 125
    move-result v3

    .line 126
    const/4 v6, 0x2

    .line 127
    if-eqz v3, :cond_1

    .line 128
    .line 129
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 130
    .line 131
    .line 132
    move-result-object v3

    .line 133
    check-cast v3, Ljava/util/Map$Entry;

    .line 134
    .line 135
    invoke-interface {v3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    move-result-object v7

    .line 139
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 140
    .line 141
    .line 142
    move-result-object v3

    .line 143
    new-array v6, v6, [Ljava/lang/Object;

    .line 144
    .line 145
    aput-object v7, v6, v4

    .line 146
    .line 147
    aput-object v3, v6, v5

    .line 148
    .line 149
    invoke-virtual {v2, v6}, Luks;->c([Ljava/lang/Object;)V

    .line 150
    .line 151
    .line 152
    goto :goto_1

    .line 153
    :cond_1
    invoke-virtual {v2}, Luks;->a()Lukx;

    .line 154
    .line 155
    .line 156
    move-result-object v1

    .line 157
    invoke-virtual {v1, p1}, Lukx;->m(Ljava/io/PrintWriter;)V

    .line 158
    .line 159
    .line 160
    invoke-virtual {p1}, Ljava/io/PrintWriter;->println()V

    .line 161
    .line 162
    .line 163
    const-string v1, "## Pipeline components"

    .line 164
    .line 165
    invoke-virtual {p1, v1}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 166
    .line 167
    .line 168
    const-string v1, "type"

    .line 169
    .line 170
    invoke-static {}, Lulc;->a()Luks;

    .line 171
    .line 172
    .line 173
    move-result-object v2

    .line 174
    iput-object v1, v0, Lukt;->a:Ljava/lang/String;

    .line 175
    .line 176
    invoke-virtual {v0}, Lukt;->a()Luku;

    .line 177
    .line 178
    .line 179
    move-result-object v1

    .line 180
    invoke-virtual {v2, v1}, Luks;->b(Luku;)V

    .line 181
    .line 182
    .line 183
    const-string v1, "name"

    .line 184
    .line 185
    iput-object v1, v0, Lukt;->a:Ljava/lang/String;

    .line 186
    .line 187
    invoke-virtual {v0}, Lukt;->a()Luku;

    .line 188
    .line 189
    .line 190
    move-result-object v0

    .line 191
    invoke-virtual {v2, v0}, Luks;->b(Luku;)V

    .line 192
    .line 193
    .line 194
    const-string v0, "-There are no pending fetches-"

    .line 195
    .line 196
    iput-object v0, v2, Luks;->b:Ljava/lang/String;

    .line 197
    .line 198
    iget-object v0, p0, Lupa;->b:Luka;

    .line 199
    .line 200
    iget-object v1, p0, Lupa;->d:Luka;

    .line 201
    .line 202
    iget-object v3, p0, Lupa;->e:Luka;

    .line 203
    .line 204
    invoke-static {v0, v1, v3}, Lwxp;->b(Ljava/lang/Iterable;Ljava/lang/Iterable;Ljava/lang/Iterable;)Lwxp;

    .line 205
    .line 206
    .line 207
    move-result-object v7

    .line 208
    invoke-interface {v7}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 209
    .line 210
    .line 211
    move-result-object v7

    .line 212
    :goto_2
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 213
    .line 214
    .line 215
    move-result v8

    .line 216
    if-eqz v8, :cond_5

    .line 217
    .line 218
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 219
    .line 220
    .line 221
    move-result-object v8

    .line 222
    check-cast v8, Luji;

    .line 223
    .line 224
    instance-of v9, v8, Lulk;

    .line 225
    .line 226
    if-eqz v9, :cond_2

    .line 227
    .line 228
    const-string v9, "fetcher"

    .line 229
    .line 230
    goto :goto_3

    .line 231
    :cond_2
    instance-of v9, v8, Lult;

    .line 232
    .line 233
    if-eqz v9, :cond_3

    .line 234
    .line 235
    const-string v9, "unpacker"

    .line 236
    .line 237
    goto :goto_3

    .line 238
    :cond_3
    instance-of v9, v8, Lunq;

    .line 239
    .line 240
    if-eqz v9, :cond_4

    .line 241
    .line 242
    const-string v9, "validator"

    .line 243
    .line 244
    goto :goto_3

    .line 245
    :cond_4
    const-string v9, "?"

    .line 246
    .line 247
    :goto_3
    invoke-static {v8}, Lvki;->E(Ljava/lang/Object;)Ljava/lang/String;

    .line 248
    .line 249
    .line 250
    move-result-object v8

    .line 251
    new-array v10, v6, [Ljava/lang/Object;

    .line 252
    .line 253
    aput-object v9, v10, v4

    .line 254
    .line 255
    aput-object v8, v10, v5

    .line 256
    .line 257
    invoke-virtual {v2, v10}, Luks;->c([Ljava/lang/Object;)V

    .line 258
    .line 259
    .line 260
    goto :goto_2

    .line 261
    :cond_5
    invoke-virtual {v2}, Luks;->a()Lukx;

    .line 262
    .line 263
    .line 264
    move-result-object v2

    .line 265
    invoke-virtual {v2, p1}, Lukx;->m(Ljava/io/PrintWriter;)V

    .line 266
    .line 267
    .line 268
    invoke-virtual {p1}, Ljava/io/PrintWriter;->println()V

    .line 269
    .line 270
    .line 271
    iget-object v2, p0, Lupa;->f:Lumn;

    .line 272
    .line 273
    check-cast v2, Lumt;

    .line 274
    .line 275
    iget-object v2, v2, Lumt;->b:Lukn;

    .line 276
    .line 277
    invoke-interface {v2, p1, p2}, Lukn;->e(Ljava/io/PrintWriter;Z)V

    .line 278
    .line 279
    .line 280
    invoke-virtual {p1}, Ljava/io/PrintWriter;->println()V

    .line 281
    .line 282
    .line 283
    invoke-static {v0, v1, v3}, Lwxp;->b(Ljava/lang/Iterable;Ljava/lang/Iterable;Ljava/lang/Iterable;)Lwxp;

    .line 284
    .line 285
    .line 286
    move-result-object v0

    .line 287
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 288
    .line 289
    .line 290
    move-result-object v0

    .line 291
    :goto_4
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 292
    .line 293
    .line 294
    move-result v1

    .line 295
    if-eqz v1, :cond_7

    .line 296
    .line 297
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 298
    .line 299
    .line 300
    move-result-object v1

    .line 301
    check-cast v1, Luji;

    .line 302
    .line 303
    instance-of v2, v1, Lukn;

    .line 304
    .line 305
    if-eqz v2, :cond_6

    .line 306
    .line 307
    check-cast v1, Lukn;

    .line 308
    .line 309
    invoke-interface {v1, p1, p2}, Lukn;->e(Ljava/io/PrintWriter;Z)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 310
    .line 311
    .line 312
    :cond_6
    goto :goto_4

    .line 313
    :cond_7
    monitor-exit p0

    .line 314
    return-void

    .line 315
    :goto_5
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 316
    throw p1

    .line 317
    :catchall_0
    move-exception p1

    .line 318
    goto :goto_5
.end method

.method public final declared-synchronized f(Ljava/lang/String;Lupf;)V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lupa;->h:Ljava/util/Map;

    .line 3
    .line 4
    invoke-interface {v0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    if-ne v1, p2, :cond_0

    .line 9
    .line 10
    invoke-interface {v0, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    .line 12
    .line 13
    :cond_0
    monitor-exit p0

    .line 14
    return-void

    .line 15
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 16
    throw p1

    .line 17
    :catchall_0
    move-exception p1

    .line 18
    goto :goto_0
.end method

.method public final declared-synchronized g(Lulk;)V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lupa;->b:Luka;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    invoke-virtual {v0, p1, v1}, Luka;->a(Ljava/lang/Object;I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 6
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
    throw p1

    .line 12
    :catchall_0
    move-exception p1

    .line 13
    goto :goto_0
.end method

.method public final declared-synchronized h(Lult;)V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lupa;->d:Luka;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    invoke-virtual {v0, p1, v1}, Luka;->a(Ljava/lang/Object;I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 6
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
    throw p1

    .line 12
    :catchall_0
    move-exception p1

    .line 13
    goto :goto_0
.end method

.method public final i(Ljava/lang/String;Lumm;I)V
    .locals 4

    .line 1
    iget-object v0, p2, Lumm;->a:Lukd;

    .line 2
    .line 3
    iget-object p2, p2, Lumm;->b:Ljava/lang/String;

    .line 4
    .line 5
    invoke-static {v0, p2}, Luju;->a(Lukd;Ljava/lang/String;)Lukd;

    .line 6
    .line 7
    .line 8
    move-result-object p2

    .line 9
    invoke-static {v0}, Luju;->b(Lukd;)Lukd;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    iget-object v2, p0, Lupa;->a:Lunb;

    .line 14
    .line 15
    invoke-virtual {v2, p2}, Lunb;->u(Lukd;)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {v2, v1}, Lunb;->u(Lukd;)V

    .line 19
    .line 20
    .line 21
    const/4 p2, 0x1

    .line 22
    if-eq p3, p2, :cond_2

    .line 23
    .line 24
    const/4 v1, 0x2

    .line 25
    if-eq p3, v1, :cond_1

    .line 26
    .line 27
    move-object p3, v0

    .line 28
    check-cast p3, Luix;

    .line 29
    .line 30
    iget-object p3, p3, Luix;->a:Ljava/lang/String;

    .line 31
    .line 32
    iget-object v3, v2, Lunb;->b:Ljava/lang/Object;

    .line 33
    .line 34
    monitor-enter v3

    .line 35
    :try_start_0
    invoke-virtual {v2, p3}, Lunb;->d(Ljava/lang/String;)Lunk;

    .line 36
    .line 37
    .line 38
    move-result-object p3

    .line 39
    invoke-virtual {p3}, Lunk;->a()V

    .line 40
    .line 41
    .line 42
    iget-object p3, v2, Lunb;->e:Lumc;

    .line 43
    .line 44
    invoke-interface {p3, v0}, Lumc;->a(Lukd;)Lumb;

    .line 45
    .line 46
    .line 47
    move-result-object v2

    .line 48
    check-cast v2, Lulu;

    .line 49
    .line 50
    iget v2, v2, Lulu;->d:I

    .line 51
    .line 52
    if-ge v2, v1, :cond_0

    .line 53
    .line 54
    monitor-exit v3

    .line 55
    goto :goto_1

    .line 56
    :cond_0
    invoke-interface {p3, v0, p2}, Lumc;->c(Lukd;I)V

    .line 57
    .line 58
    .line 59
    monitor-exit v3

    .line 60
    goto :goto_1

    .line 61
    :goto_0
    monitor-exit v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 62
    throw p0

    .line 63
    :catchall_0
    move-exception p0

    .line 64
    goto :goto_0

    .line 65
    :cond_1
    iget-object p2, p0, Lupa;->a:Lunb;

    .line 66
    .line 67
    invoke-virtual {p2, v0}, Lunb;->u(Lukd;)V

    .line 68
    .line 69
    .line 70
    :cond_2
    :goto_1
    iget-object p0, p0, Lupa;->f:Lumn;

    .line 71
    .line 72
    :try_start_1
    move-object p2, p0

    .line 73
    check-cast p2, Lumt;

    .line 74
    .line 75
    iget-object p2, p2, Lumt;->a:Luly;

    .line 76
    .line 77
    invoke-interface {p2}, Luly;->getWritableDatabase()Landroid/database/sqlite/SQLiteDatabase;

    .line 78
    .line 79
    .line 80
    move-result-object p2

    .line 81
    const-string p3, "pending_packs"

    .line 82
    .line 83
    const-string v1, "parent_id=? AND pack_name=?"

    .line 84
    .line 85
    invoke-virtual {v0}, Lukd;->toString()Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v2

    .line 89
    filled-new-array {p1, v2}, [Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object v2

    .line 93
    invoke-virtual {p2, p3, v1, v2}, Landroid/database/sqlite/SQLiteDatabase;->delete(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;)I
    :try_end_1
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_1 .. :try_end_1} :catch_0

    .line 94
    .line 95
    .line 96
    return-void

    .line 97
    :catch_0
    move-exception p2

    .line 98
    check-cast p0, Lumt;

    .line 99
    .line 100
    iget-object p0, p0, Lumt;->a:Luly;

    .line 101
    .line 102
    new-instance p3, Ljava/io/IOException;

    .line 103
    .line 104
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    new-instance v1, Ljava/lang/StringBuilder;

    .line 109
    .line 110
    const-string v2, "SqlitePendingPacks#remove, SQL delete failed, parentId: "

    .line 111
    .line 112
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 113
    .line 114
    .line 115
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 116
    .line 117
    .line 118
    const-string p1, ", packName: "

    .line 119
    .line 120
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 121
    .line 122
    .line 123
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 124
    .line 125
    .line 126
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 127
    .line 128
    .line 129
    move-result-object p1

    .line 130
    invoke-direct {p3, p1, p2}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 131
    .line 132
    .line 133
    invoke-interface {p0, p3}, Luly;->a(Ljava/io/IOException;)V

    .line 134
    .line 135
    .line 136
    throw p3
.end method
