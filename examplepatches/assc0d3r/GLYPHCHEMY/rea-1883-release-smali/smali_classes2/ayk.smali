.class public final Layk;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Layk;


# instance fields
.field public final b:Layg;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Layk;

    .line 2
    .line 3
    new-instance v1, Layg;

    .line 4
    .line 5
    invoke-direct {v1}, Layg;-><init>()V

    .line 6
    .line 7
    .line 8
    invoke-direct {v0, v1}, Layk;-><init>(Layg;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Layk;->a:Layk;

    .line 12
    .line 13
    return-void
.end method

.method private constructor <init>(Layg;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Layk;->b:Layg;

    .line 5
    .line 6
    return-void
.end method

.method public static final b(Landroid/content/Context;)Lycb;
    .locals 7

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p0}, Lbou;->m(Ljava/lang/Object;)V

    .line 7
    .line 8
    .line 9
    sget-object v0, Layk;->a:Layk;

    .line 10
    .line 11
    iget-object v0, v0, Layk;->b:Layg;

    .line 12
    .line 13
    const-string v1, "context"

    .line 14
    .line 15
    invoke-static {p0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    iget-object v1, v0, Layg;->a:Ljava/lang/Object;

    .line 19
    .line 20
    monitor-enter v1

    .line 21
    :try_start_0
    invoke-static {p0}, Latu;->a(Landroid/content/Context;)I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    sget-object v3, Layh;->a:Ljava/util/Map;

    .line 26
    .line 27
    monitor-enter v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 28
    :try_start_1
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    invoke-interface {v3, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v4

    .line 36
    if-nez v4, :cond_0

    .line 37
    .line 38
    new-instance v4, Layj;

    .line 39
    .line 40
    const/4 v5, 0x0

    .line 41
    invoke-direct {v4, v5}, Layj;-><init>([B)V

    .line 42
    .line 43
    .line 44
    invoke-interface {v3, v2, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    :cond_0
    check-cast v4, Layj;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 48
    .line 49
    :try_start_2
    monitor-exit v3

    .line 50
    iput-object v4, v0, Layg;->e:Layj;

    .line 51
    .line 52
    iget-object v2, v0, Layg;->b:Lycb;

    .line 53
    .line 54
    const/4 v3, 0x3

    .line 55
    if-nez v2, :cond_1

    .line 56
    .line 57
    new-instance v2, Lala;

    .line 58
    .line 59
    invoke-direct {v2, p0}, Lala;-><init>(Landroid/content/Context;)V

    .line 60
    .line 61
    .line 62
    iget-object v4, v0, Layg;->c:Lycb;

    .line 63
    .line 64
    invoke-static {v4}, Laux;->a(Lycb;)Laux;

    .line 65
    .line 66
    .line 67
    move-result-object v4

    .line 68
    new-instance v5, Ladp;

    .line 69
    .line 70
    const/4 v6, 0x7

    .line 71
    invoke-direct {v5, v2, v6}, Ladp;-><init>(Ljava/lang/Object;I)V

    .line 72
    .line 73
    .line 74
    new-instance v6, Laxz;

    .line 75
    .line 76
    invoke-direct {v6, v5, v3}, Laxz;-><init>(Ljava/lang/Object;I)V

    .line 77
    .line 78
    .line 79
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 80
    .line 81
    .line 82
    move-result-object v5

    .line 83
    invoke-static {v4, v6, v5}, Laus;->r(Lycb;Lauu;Ljava/util/concurrent/Executor;)Lycb;

    .line 84
    .line 85
    .line 86
    move-result-object v4

    .line 87
    new-instance v5, Lwv;

    .line 88
    .line 89
    const/4 v6, 0x2

    .line 90
    invoke-direct {v5, v0, v2, p0, v6}, Lwv;-><init>(Layg;Lala;Landroid/content/Context;I)V

    .line 91
    .line 92
    .line 93
    new-instance p0, Lapf;

    .line 94
    .line 95
    invoke-direct {p0, v5, v6}, Lapf;-><init>(Ljava/lang/Object;I)V

    .line 96
    .line 97
    .line 98
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 99
    .line 100
    .line 101
    move-result-object v2

    .line 102
    invoke-static {v4, p0, v2}, Laus;->q(Lycb;Loo;Ljava/util/concurrent/Executor;)Lycb;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    iput-object p0, v0, Layg;->b:Lycb;

    .line 107
    .line 108
    new-instance v2, Lalu;

    .line 109
    .line 110
    invoke-direct {v2, v0, v3}, Lalu;-><init>(Ljava/lang/Object;I)V

    .line 111
    .line 112
    .line 113
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    invoke-static {p0, v2, v0}, Laus;->t(Lycb;Lauw;Ljava/util/concurrent/Executor;)V

    .line 118
    .line 119
    .line 120
    invoke-static {p0}, Laus;->p(Lycb;)Lycb;

    .line 121
    .line 122
    .line 123
    move-result-object v2

    .line 124
    const-string p0, "nonCancellationPropagating(...)"

    .line 125
    .line 126
    invoke-static {v2, p0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 127
    .line 128
    .line 129
    :cond_1
    monitor-exit v1

    .line 130
    new-instance p0, Lpl;

    .line 131
    .line 132
    const/16 v0, 0xe

    .line 133
    .line 134
    invoke-direct {p0, v0}, Lpl;-><init>(I)V

    .line 135
    .line 136
    .line 137
    new-instance v0, Lapf;

    .line 138
    .line 139
    invoke-direct {v0, p0, v3}, Lapf;-><init>(Ljava/lang/Object;I)V

    .line 140
    .line 141
    .line 142
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    invoke-static {v2, v0, p0}, Laus;->q(Lycb;Loo;Ljava/util/concurrent/Executor;)Lycb;

    .line 147
    .line 148
    .line 149
    move-result-object p0

    .line 150
    return-object p0

    .line 151
    :catchall_0
    move-exception p0

    .line 152
    :try_start_3
    monitor-exit v3

    .line 153
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 154
    :catchall_1
    move-exception p0

    .line 155
    monitor-exit v1

    .line 156
    throw p0
.end method


# virtual methods
.method public final varargs a(Lcdh;Laku;[Lans;)Lakj;
    .locals 20

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    move-object/from16 v2, p3

    .line 6
    .line 7
    const-string v3, "lifecycleOwner"

    .line 8
    .line 9
    invoke-static {v0, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    const-string v3, "cameraSelector"

    .line 13
    .line 14
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    const-string v3, "useCases"

    .line 18
    .line 19
    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    array-length v3, v2

    .line 23
    invoke-static {v2, v3}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    check-cast v2, [Lans;

    .line 28
    .line 29
    const-string v3, "lifecycleOwner"

    .line 30
    .line 31
    invoke-static {v0, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    const-string v3, "cameraSelector"

    .line 35
    .line 36
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    const-string v3, "useCases"

    .line 40
    .line 41
    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    const-string v3, "CX:bindToLifecycle"

    .line 45
    .line 46
    invoke-static {v3}, Lcii;->v(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    move-object/from16 v3, p0

    .line 50
    .line 51
    iget-object v3, v3, Layk;->b:Layg;

    .line 52
    .line 53
    :try_start_0
    iget-object v4, v3, Layg;->d:Lala;

    .line 54
    .line 55
    if-eqz v4, :cond_0

    .line 56
    .line 57
    invoke-virtual {v4}, Lala;->d()Lpe;

    .line 58
    .line 59
    .line 60
    move-result-object v4

    .line 61
    iget-object v4, v4, Lpe;->f:Lpd;

    .line 62
    .line 63
    invoke-virtual {v4}, Lpd;->b()V

    .line 64
    .line 65
    .line 66
    :cond_0
    const/4 v4, 0x1

    .line 67
    invoke-virtual {v3, v4}, Layg;->e(I)V

    .line 68
    .line 69
    .line 70
    new-instance v5, Lanf;

    .line 71
    .line 72
    invoke-static {v2}, Lacsp;->q([Ljava/lang/Object;)Ljava/util/List;

    .line 73
    .line 74
    .line 75
    move-result-object v2

    .line 76
    sget-object v6, Lacuo;->a:Lacuo;

    .line 77
    .line 78
    invoke-direct {v5, v2, v6}, Lanf;-><init>(Ljava/util/List;Ljava/util/List;)V

    .line 79
    .line 80
    .line 81
    sget-object v11, Lale;->a:Lale;

    .line 82
    .line 83
    const-string v2, "DEFAULT"

    .line 84
    .line 85
    invoke-static {v11, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    const-string v2, "DEFAULT"

    .line 89
    .line 90
    invoke-static {v11, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    const-string v2, "CX:bindToLifecycle-internal"

    .line 94
    .line 95
    invoke-static {v2}, Lcii;->v(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_b

    .line 96
    .line 97
    .line 98
    :try_start_1
    invoke-static {}, Laus;->h()V

    .line 99
    .line 100
    .line 101
    invoke-virtual {v3}, Layg;->c()Lala;

    .line 102
    .line 103
    .line 104
    move-result-object v2

    .line 105
    iget-object v6, v3, Layg;->e:Layj;

    .line 106
    .line 107
    if-eqz v6, :cond_21

    .line 108
    .line 109
    new-instance v7, Lactk;

    .line 110
    .line 111
    const/4 v8, 0x0

    .line 112
    invoke-direct {v7, v1, v8}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 113
    .line 114
    .line 115
    iget-object v1, v7, Lactk;->a:Ljava/lang/Object;

    .line 116
    .line 117
    check-cast v1, Laku;

    .line 118
    .line 119
    iget-object v7, v7, Lactk;->b:Ljava/lang/Object;

    .line 120
    .line 121
    check-cast v7, Laku;

    .line 122
    .line 123
    invoke-virtual {v3, v1}, Layg;->b(Laku;)Laku;

    .line 124
    .line 125
    .line 126
    move-result-object v1

    .line 127
    if-eqz v7, :cond_1

    .line 128
    .line 129
    invoke-virtual {v3, v7}, Layg;->b(Laku;)Laku;

    .line 130
    .line 131
    .line 132
    move-result-object v7

    .line 133
    goto :goto_0

    .line 134
    :cond_1
    move-object v7, v8

    .line 135
    :goto_0
    if-nez v7, :cond_4

    .line 136
    .line 137
    iget-object v9, v1, Laku;->d:Ljava/lang/String;

    .line 138
    .line 139
    if-eqz v9, :cond_4

    .line 140
    .line 141
    iget-object v10, v5, Lanf;->f:Ljava/util/List;

    .line 142
    .line 143
    new-instance v12, Ljava/util/ArrayList;

    .line 144
    .line 145
    invoke-direct {v12}, Ljava/util/ArrayList;-><init>()V

    .line 146
    .line 147
    .line 148
    invoke-interface {v10}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 149
    .line 150
    .line 151
    move-result-object v10

    .line 152
    :goto_1
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 153
    .line 154
    .line 155
    move-result v13

    .line 156
    if-eqz v13, :cond_3

    .line 157
    .line 158
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 159
    .line 160
    .line 161
    move-result-object v13

    .line 162
    move-object v14, v13

    .line 163
    check-cast v14, Lans;

    .line 164
    .line 165
    iget-object v14, v14, Lans;->o:Ljava/lang/String;

    .line 166
    .line 167
    if-nez v14, :cond_2

    .line 168
    .line 169
    invoke-interface {v12, v13}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 170
    .line 171
    .line 172
    :cond_2
    goto :goto_1

    .line 173
    :cond_3
    invoke-interface {v12}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 174
    .line 175
    .line 176
    move-result-object v10

    .line 177
    :goto_2
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 178
    .line 179
    .line 180
    move-result v12

    .line 181
    if-eqz v12, :cond_4

    .line 182
    .line 183
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    move-result-object v12

    .line 187
    check-cast v12, Lans;

    .line 188
    .line 189
    iput-object v9, v12, Lans;->o:Ljava/lang/String;

    .line 190
    .line 191
    goto :goto_2

    .line 192
    :cond_4
    iget-object v9, v2, Lala;->c:Laqo;

    .line 193
    .line 194
    invoke-virtual {v9}, Laqo;->c()Ljava/util/LinkedHashSet;

    .line 195
    .line 196
    .line 197
    move-result-object v10

    .line 198
    invoke-virtual {v1, v10}, Laku;->a(Ljava/util/LinkedHashSet;)Laqf;

    .line 199
    .line 200
    .line 201
    move-result-object v10

    .line 202
    const-string v12, "select(...)"

    .line 203
    .line 204
    invoke-static {v10, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 205
    .line 206
    .line 207
    invoke-interface {v10, v4}, Laqf;->p(Z)V

    .line 208
    .line 209
    .line 210
    invoke-virtual {v3, v1}, Layg;->a(Laku;)Laks;

    .line 211
    .line 212
    .line 213
    move-result-object v1

    .line 214
    const/4 v12, 0x0

    .line 215
    if-eqz v7, :cond_5

    .line 216
    .line 217
    invoke-virtual {v9}, Laqo;->c()Ljava/util/LinkedHashSet;

    .line 218
    .line 219
    .line 220
    move-result-object v9

    .line 221
    invoke-virtual {v7, v9}, Laku;->a(Ljava/util/LinkedHashSet;)Laqf;

    .line 222
    .line 223
    .line 224
    move-result-object v9

    .line 225
    invoke-interface {v9, v12}, Laqf;->p(Z)V

    .line 226
    .line 227
    .line 228
    invoke-virtual {v3, v7}, Layg;->a(Laku;)Laks;

    .line 229
    .line 230
    .line 231
    move-result-object v7

    .line 232
    goto :goto_3

    .line 233
    :cond_5
    move-object v7, v8

    .line 234
    move-object v9, v7

    .line 235
    :goto_3
    move-object v13, v7

    .line 236
    check-cast v13, Lapg;

    .line 237
    .line 238
    move-object v14, v1

    .line 239
    check-cast v14, Lapg;

    .line 240
    .line 241
    invoke-static {v14, v13}, Laki;->f(Lapg;Lapg;)Lakr;

    .line 242
    .line 243
    .line 244
    move-result-object v13

    .line 245
    iget-object v14, v6, Layj;->a:Ljava/lang/Object;

    .line 246
    .line 247
    monitor-enter v14
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_a

    .line 248
    :try_start_2
    invoke-static {v0, v13}, Layi;->a(Lcdh;Lakr;)Layi;

    .line 249
    .line 250
    .line 251
    move-result-object v15

    .line 252
    iget-object v8, v6, Layj;->b:Ljava/util/Map;

    .line 253
    .line 254
    invoke-interface {v8, v15}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 255
    .line 256
    .line 257
    move-result-object v8

    .line 258
    check-cast v8, Landroidx/camera/lifecycle/LifecycleCamera;

    .line 259
    .line 260
    if-eqz v8, :cond_6

    .line 261
    .line 262
    iget-object v15, v8, Landroidx/camera/lifecycle/LifecycleCamera;->c:Lavj;

    .line 263
    .line 264
    invoke-virtual {v15}, Lavj;->k()Z

    .line 265
    .line 266
    .line 267
    move-result v15

    .line 268
    if-eqz v15, :cond_6

    .line 269
    .line 270
    invoke-virtual {v6, v8}, Layj;->d(Landroidx/camera/lifecycle/LifecycleCamera;)V

    .line 271
    .line 272
    .line 273
    monitor-exit v14

    .line 274
    const/4 v8, 0x0

    .line 275
    goto :goto_4

    .line 276
    :cond_6
    monitor-exit v14
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_9

    .line 277
    :goto_4
    :try_start_3
    iget-object v14, v6, Layj;->a:Ljava/lang/Object;

    .line 278
    .line 279
    monitor-enter v14
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_a

    .line 280
    :try_start_4
    iget-object v15, v6, Layj;->b:Ljava/util/Map;

    .line 281
    .line 282
    invoke-interface {v15}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 283
    .line 284
    .line 285
    move-result-object v15

    .line 286
    invoke-static {v15}, Lj$/util/DesugarCollections;->unmodifiableCollection(Ljava/util/Collection;)Ljava/util/Collection;

    .line 287
    .line 288
    .line 289
    move-result-object v15

    .line 290
    monitor-exit v14
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_8

    .line 291
    :try_start_5
    iget-object v14, v5, Lanf;->f:Ljava/util/List;

    .line 292
    .line 293
    invoke-interface {v14}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 294
    .line 295
    .line 296
    move-result-object v14

    .line 297
    :goto_5
    invoke-interface {v14}, Ljava/util/Iterator;->hasNext()Z

    .line 298
    .line 299
    .line 300
    move-result v16

    .line 301
    if-eqz v16, :cond_9

    .line 302
    .line 303
    invoke-interface {v14}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 304
    .line 305
    .line 306
    move-result-object v16

    .line 307
    move/from16 p2, v12

    .line 308
    .line 309
    move-object/from16 v12, v16

    .line 310
    .line 311
    check-cast v12, Lans;

    .line 312
    .line 313
    invoke-interface {v15}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 314
    .line 315
    .line 316
    move-result-object v16

    .line 317
    :goto_6
    invoke-interface/range {v16 .. v16}, Ljava/util/Iterator;->hasNext()Z

    .line 318
    .line 319
    .line 320
    move-result v17

    .line 321
    if-eqz v17, :cond_8

    .line 322
    .line 323
    invoke-interface/range {v16 .. v16}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 324
    .line 325
    .line 326
    move-result-object v4

    .line 327
    move-object/from16 v17, v1

    .line 328
    .line 329
    const-string v1, "next(...)"

    .line 330
    .line 331
    invoke-static {v4, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 332
    .line 333
    .line 334
    check-cast v4, Landroidx/camera/lifecycle/LifecycleCamera;

    .line 335
    .line 336
    iget-object v1, v4, Landroidx/camera/lifecycle/LifecycleCamera;->a:Ljava/lang/Object;

    .line 337
    .line 338
    monitor-enter v1
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_a

    .line 339
    move-object/from16 v18, v6

    .line 340
    .line 341
    :try_start_6
    iget-object v6, v4, Landroidx/camera/lifecycle/LifecycleCamera;->c:Lavj;

    .line 342
    .line 343
    invoke-virtual {v6}, Lavj;->b()Ljava/util/List;

    .line 344
    .line 345
    .line 346
    move-result-object v6

    .line 347
    invoke-interface {v6, v12}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 348
    .line 349
    .line 350
    move-result v6

    .line 351
    monitor-exit v1
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 352
    if-eqz v6, :cond_7

    .line 353
    .line 354
    :try_start_7
    invoke-virtual {v4}, Landroidx/camera/lifecycle/LifecycleCamera;->b()Lcdh;

    .line 355
    .line 356
    .line 357
    move-result-object v1

    .line 358
    invoke-static {v1, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 359
    .line 360
    .line 361
    move-result v1

    .line 362
    if-nez v1, :cond_7

    .line 363
    .line 364
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 365
    .line 366
    const-string v1, "Use case %s already bound to a different lifecycle."

    .line 367
    .line 368
    const/4 v2, 0x1

    .line 369
    new-array v3, v2, [Ljava/lang/Object;

    .line 370
    .line 371
    aput-object v12, v3, p2

    .line 372
    .line 373
    invoke-static {v3, v2}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 374
    .line 375
    .line 376
    move-result-object v2

    .line 377
    invoke-static {v1, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 378
    .line 379
    .line 380
    move-result-object v1

    .line 381
    const-string v2, "format(...)"

    .line 382
    .line 383
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 384
    .line 385
    .line 386
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 387
    .line 388
    .line 389
    throw v0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_a

    .line 390
    :cond_7
    move-object/from16 v1, v17

    .line 391
    .line 392
    move-object/from16 v6, v18

    .line 393
    .line 394
    goto :goto_6

    .line 395
    :goto_7
    :try_start_8
    monitor-exit v1
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    .line 396
    :try_start_9
    throw v0

    .line 397
    :catchall_0
    move-exception v0

    .line 398
    goto :goto_7

    .line 399
    :cond_8
    move/from16 v12, p2

    .line 400
    .line 401
    goto :goto_5

    .line 402
    :cond_9
    move-object/from16 v17, v1

    .line 403
    .line 404
    move-object/from16 v18, v6

    .line 405
    .line 406
    if-nez v8, :cond_10

    .line 407
    .line 408
    iget-object v1, v2, Lala;->t:Laxn;

    .line 409
    .line 410
    if-eqz v1, :cond_f

    .line 411
    .line 412
    const-string v4, "camera"

    .line 413
    .line 414
    invoke-static {v10, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 415
    .line 416
    .line 417
    const-string v4, "compositionSettings"

    .line 418
    .line 419
    invoke-static {v11, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 420
    .line 421
    .line 422
    const-string v4, "secondaryCompositionSettings"

    .line 423
    .line 424
    invoke-static {v11, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 425
    .line 426
    .line 427
    new-instance v6, Lavj;

    .line 428
    .line 429
    iget-object v4, v1, Laxn;->c:Ljava/lang/Object;

    .line 430
    .line 431
    iget-object v14, v1, Laxn;->b:Ljava/lang/Object;

    .line 432
    .line 433
    iget-object v15, v1, Laxn;->a:Ljava/lang/Object;

    .line 434
    .line 435
    check-cast v4, Lpd;

    .line 436
    .line 437
    check-cast v7, Lapg;

    .line 438
    .line 439
    move-object/from16 v1, v17

    .line 440
    .line 441
    check-cast v1, Lapg;

    .line 442
    .line 443
    move-object v12, v11

    .line 444
    move-object v8, v10

    .line 445
    move-object v10, v7

    .line 446
    move-object v7, v8

    .line 447
    move-object v8, v9

    .line 448
    move-object/from16 v19, v13

    .line 449
    .line 450
    move-object v9, v1

    .line 451
    move-object v13, v4

    .line 452
    move-object/from16 v4, v18

    .line 453
    .line 454
    const/4 v1, 0x0

    .line 455
    invoke-direct/range {v6 .. v15}, Lavj;-><init>(Laqf;Laqf;Lapg;Lapg;Lale;Lale;Lpd;Lavp;Lato;)V

    .line 456
    .line 457
    .line 458
    iget-object v7, v2, Lala;->n:Lacth;

    .line 459
    .line 460
    invoke-interface {v7}, Lacth;->a()Ljava/lang/Object;

    .line 461
    .line 462
    .line 463
    move-result-object v7

    .line 464
    check-cast v7, Lanc;

    .line 465
    .line 466
    iget-object v7, v4, Layj;->a:Ljava/lang/Object;

    .line 467
    .line 468
    monitor-enter v7
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_a

    .line 469
    :try_start_a
    iget-object v8, v6, Lavj;->c:Lakr;

    .line 470
    .line 471
    invoke-static {v0, v8}, Layi;->a(Lcdh;Lakr;)Layi;

    .line 472
    .line 473
    .line 474
    move-result-object v8

    .line 475
    iget-object v9, v4, Layj;->b:Ljava/util/Map;

    .line 476
    .line 477
    invoke-interface {v9, v8}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 478
    .line 479
    .line 480
    move-result-object v8

    .line 481
    if-nez v8, :cond_a

    .line 482
    .line 483
    const/4 v12, 0x1

    .line 484
    goto :goto_8

    .line 485
    :cond_a
    const/4 v12, 0x0

    .line 486
    :goto_8
    const-string v8, "LifecycleCamera already exists for the given LifecycleOwner and set of cameras"

    .line 487
    .line 488
    invoke-static {v12, v8}, Lbou;->h(ZLjava/lang/Object;)V

    .line 489
    .line 490
    .line 491
    new-instance v8, Landroidx/camera/lifecycle/LifecycleCamera;

    .line 492
    .line 493
    invoke-direct {v8, v0, v6}, Landroidx/camera/lifecycle/LifecycleCamera;-><init>(Lcdh;Lavj;)V

    .line 494
    .line 495
    .line 496
    invoke-virtual {v6}, Lavj;->b()Ljava/util/List;

    .line 497
    .line 498
    .line 499
    move-result-object v6

    .line 500
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    .line 501
    .line 502
    .line 503
    move-result v6

    .line 504
    if-eqz v6, :cond_b

    .line 505
    .line 506
    invoke-virtual {v8}, Landroidx/camera/lifecycle/LifecycleCamera;->d()V

    .line 507
    .line 508
    .line 509
    :cond_b
    invoke-interface {v0}, Lcdh;->M()Lcdc;

    .line 510
    .line 511
    .line 512
    move-result-object v6

    .line 513
    iget-object v6, v6, Lcdc;->c:Lcdb;

    .line 514
    .line 515
    sget-object v10, Lcdb;->a:Lcdb;

    .line 516
    .line 517
    if-ne v6, v10, :cond_c

    .line 518
    .line 519
    monitor-exit v7

    .line 520
    goto :goto_c

    .line 521
    :cond_c
    monitor-enter v7
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_2

    .line 522
    :try_start_b
    invoke-virtual {v8}, Landroidx/camera/lifecycle/LifecycleCamera;->b()Lcdh;

    .line 523
    .line 524
    .line 525
    move-result-object v6

    .line 526
    iget-object v10, v8, Landroidx/camera/lifecycle/LifecycleCamera;->c:Lavj;

    .line 527
    .line 528
    iget-object v10, v10, Lavj;->c:Lakr;

    .line 529
    .line 530
    invoke-static {v6, v10}, Layi;->a(Lcdh;Lakr;)Layi;

    .line 531
    .line 532
    .line 533
    move-result-object v10

    .line 534
    invoke-virtual {v4, v6}, Layj;->a(Lcdh;)Landroidx/camera/lifecycle/LifecycleCameraRepository$LifecycleCameraRepositoryObserver;

    .line 535
    .line 536
    .line 537
    move-result-object v11

    .line 538
    if-eqz v11, :cond_d

    .line 539
    .line 540
    iget-object v12, v4, Layj;->c:Ljava/util/Map;

    .line 541
    .line 542
    invoke-interface {v12, v11}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 543
    .line 544
    .line 545
    move-result-object v12

    .line 546
    check-cast v12, Ljava/util/Set;

    .line 547
    .line 548
    goto :goto_9

    .line 549
    :cond_d
    new-instance v12, Ljava/util/HashSet;

    .line 550
    .line 551
    invoke-direct {v12}, Ljava/util/HashSet;-><init>()V

    .line 552
    .line 553
    .line 554
    :goto_9
    invoke-interface {v12, v10}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 555
    .line 556
    .line 557
    invoke-interface {v9, v10, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 558
    .line 559
    .line 560
    if-nez v11, :cond_e

    .line 561
    .line 562
    new-instance v9, Landroidx/camera/lifecycle/LifecycleCameraRepository$LifecycleCameraRepositoryObserver;

    .line 563
    .line 564
    invoke-direct {v9, v6, v4}, Landroidx/camera/lifecycle/LifecycleCameraRepository$LifecycleCameraRepositoryObserver;-><init>(Lcdh;Layj;)V

    .line 565
    .line 566
    .line 567
    iget-object v10, v4, Layj;->c:Ljava/util/Map;

    .line 568
    .line 569
    invoke-interface {v10, v9, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 570
    .line 571
    .line 572
    invoke-interface {v6}, Lcdh;->M()Lcdc;

    .line 573
    .line 574
    .line 575
    move-result-object v6

    .line 576
    invoke-virtual {v6, v9}, Lcdc;->a(Lcdg;)V

    .line 577
    .line 578
    .line 579
    :cond_e
    monitor-exit v7
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_1

    .line 580
    :try_start_c
    monitor-exit v7
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_2

    .line 581
    goto :goto_c

    .line 582
    :goto_a
    :try_start_d
    monitor-exit v7
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_1

    .line 583
    :try_start_e
    throw v0

    .line 584
    :catchall_1
    move-exception v0

    .line 585
    goto :goto_a

    .line 586
    :goto_b
    monitor-exit v7
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_2

    .line 587
    :try_start_f
    throw v0

    .line 588
    :catchall_2
    move-exception v0

    .line 589
    goto :goto_b

    .line 590
    :cond_f
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 591
    .line 592
    const-string v1, "CameraX not initialized yet."

    .line 593
    .line 594
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 595
    .line 596
    .line 597
    throw v0

    .line 598
    :cond_10
    move-object/from16 v19, v13

    .line 599
    .line 600
    move-object/from16 v4, v18

    .line 601
    .line 602
    const/4 v1, 0x0

    .line 603
    :goto_c
    iget-object v6, v5, Lanf;->f:Ljava/util/List;

    .line 604
    .line 605
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    .line 606
    .line 607
    .line 608
    move-result v7

    .line 609
    if-nez v7, :cond_1d

    .line 610
    .line 611
    invoke-virtual {v2}, Lala;->d()Lpe;

    .line 612
    .line 613
    .line 614
    move-result-object v2

    .line 615
    iget-object v2, v2, Lpe;->f:Lpd;

    .line 616
    .line 617
    iget-object v7, v4, Layj;->a:Ljava/lang/Object;

    .line 618
    .line 619
    monitor-enter v7
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_a

    .line 620
    :try_start_10
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    .line 621
    .line 622
    .line 623
    move-result v9

    .line 624
    const/4 v10, 0x1

    .line 625
    xor-int/2addr v9, v10

    .line 626
    invoke-static {v9}, Lbou;->g(Z)V

    .line 627
    .line 628
    .line 629
    iput-object v2, v4, Layj;->d:Lpd;

    .line 630
    .line 631
    invoke-virtual {v8}, Landroidx/camera/lifecycle/LifecycleCamera;->b()Lcdh;

    .line 632
    .line 633
    .line 634
    move-result-object v2

    .line 635
    invoke-virtual {v4, v2}, Layj;->a(Lcdh;)Landroidx/camera/lifecycle/LifecycleCameraRepository$LifecycleCameraRepositoryObserver;

    .line 636
    .line 637
    .line 638
    move-result-object v9

    .line 639
    if-eqz v9, :cond_13

    .line 640
    .line 641
    new-instance v10, Ljava/util/HashSet;

    .line 642
    .line 643
    invoke-direct {v10}, Ljava/util/HashSet;-><init>()V

    .line 644
    .line 645
    .line 646
    iget-object v11, v4, Layj;->c:Ljava/util/Map;

    .line 647
    .line 648
    invoke-interface {v11, v9}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 649
    .line 650
    .line 651
    move-result-object v9

    .line 652
    check-cast v9, Ljava/util/Set;

    .line 653
    .line 654
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 655
    .line 656
    .line 657
    move-result-object v9

    .line 658
    check-cast v9, Ljava/util/Set;

    .line 659
    .line 660
    invoke-interface {v9}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 661
    .line 662
    .line 663
    move-result-object v9

    .line 664
    :goto_d
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 665
    .line 666
    .line 667
    move-result v11

    .line 668
    if-eqz v11, :cond_12

    .line 669
    .line 670
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 671
    .line 672
    .line 673
    move-result-object v11

    .line 674
    check-cast v11, Layi;

    .line 675
    .line 676
    iget-object v12, v4, Layj;->b:Ljava/util/Map;

    .line 677
    .line 678
    invoke-interface {v12, v11}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 679
    .line 680
    .line 681
    move-result-object v12

    .line 682
    check-cast v12, Landroidx/camera/lifecycle/LifecycleCamera;

    .line 683
    .line 684
    if-eqz v12, :cond_11

    .line 685
    .line 686
    iget-object v12, v12, Landroidx/camera/lifecycle/LifecycleCamera;->c:Lavj;

    .line 687
    .line 688
    invoke-virtual {v12}, Lavj;->k()Z

    .line 689
    .line 690
    .line 691
    move-result v12

    .line 692
    if-eqz v12, :cond_11

    .line 693
    .line 694
    invoke-interface {v10, v11}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 695
    .line 696
    .line 697
    :cond_11
    goto :goto_d

    .line 698
    :cond_12
    invoke-interface {v10}, Ljava/util/Set;->isEmpty()Z

    .line 699
    .line 700
    .line 701
    move-result v9

    .line 702
    if-nez v9, :cond_13

    .line 703
    .line 704
    const-string v9, "LifecycleCameraRepository"

    .line 705
    .line 706
    new-instance v11, Ljava/lang/StringBuilder;

    .line 707
    .line 708
    invoke-direct {v11}, Ljava/lang/StringBuilder;-><init>()V

    .line 709
    .line 710
    .line 711
    const-string v12, "Removing "

    .line 712
    .line 713
    invoke-virtual {v11, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 714
    .line 715
    .line 716
    invoke-interface {v10}, Ljava/util/Set;->size()I

    .line 717
    .line 718
    .line 719
    move-result v12

    .line 720
    invoke-virtual {v11, v12}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 721
    .line 722
    .line 723
    const-string v12, " stale LifecycleCamera(s)."

    .line 724
    .line 725
    invoke-virtual {v11, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 726
    .line 727
    .line 728
    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 729
    .line 730
    .line 731
    move-result-object v11

    .line 732
    invoke-static {v9, v11}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 733
    .line 734
    .line 735
    invoke-interface {v10}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 736
    .line 737
    .line 738
    move-result-object v9

    .line 739
    :goto_e
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 740
    .line 741
    .line 742
    move-result v10

    .line 743
    if-eqz v10, :cond_13

    .line 744
    .line 745
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 746
    .line 747
    .line 748
    move-result-object v10

    .line 749
    check-cast v10, Layi;

    .line 750
    .line 751
    iget-object v11, v4, Layj;->b:Ljava/util/Map;

    .line 752
    .line 753
    invoke-interface {v11, v10}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 754
    .line 755
    .line 756
    move-result-object v10

    .line 757
    check-cast v10, Landroidx/camera/lifecycle/LifecycleCamera;

    .line 758
    .line 759
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 760
    .line 761
    .line 762
    move-result-object v10

    .line 763
    check-cast v10, Landroidx/camera/lifecycle/LifecycleCamera;

    .line 764
    .line 765
    invoke-virtual {v4, v10}, Layj;->d(Landroidx/camera/lifecycle/LifecycleCamera;)V

    .line 766
    .line 767
    .line 768
    goto :goto_e

    .line 769
    :cond_13
    invoke-virtual {v4, v2}, Layj;->a(Lcdh;)Landroidx/camera/lifecycle/LifecycleCameraRepository$LifecycleCameraRepositoryObserver;

    .line 770
    .line 771
    .line 772
    move-result-object v9

    .line 773
    if-nez v9, :cond_14

    .line 774
    .line 775
    monitor-exit v7

    .line 776
    goto/16 :goto_14

    .line 777
    .line 778
    :cond_14
    iget-object v10, v4, Layj;->c:Ljava/util/Map;

    .line 779
    .line 780
    invoke-interface {v10, v9}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 781
    .line 782
    .line 783
    move-result-object v9

    .line 784
    check-cast v9, Ljava/util/Set;

    .line 785
    .line 786
    iget-object v10, v4, Layj;->d:Lpd;

    .line 787
    .line 788
    if-eqz v10, :cond_15

    .line 789
    .line 790
    invoke-virtual {v10}, Lpd;->b()V

    .line 791
    .line 792
    .line 793
    :cond_15
    invoke-interface {v9}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 794
    .line 795
    .line 796
    move-result-object v9

    .line 797
    :goto_f
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 798
    .line 799
    .line 800
    move-result v10

    .line 801
    if-eqz v10, :cond_17

    .line 802
    .line 803
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 804
    .line 805
    .line 806
    move-result-object v10

    .line 807
    check-cast v10, Layi;

    .line 808
    .line 809
    iget-object v11, v4, Layj;->b:Ljava/util/Map;

    .line 810
    .line 811
    invoke-interface {v11, v10}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 812
    .line 813
    .line 814
    move-result-object v10

    .line 815
    check-cast v10, Landroidx/camera/lifecycle/LifecycleCamera;

    .line 816
    .line 817
    invoke-static {v10}, Lbou;->m(Ljava/lang/Object;)V

    .line 818
    .line 819
    .line 820
    invoke-virtual {v10, v8}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 821
    .line 822
    .line 823
    move-result v11

    .line 824
    if-nez v11, :cond_16

    .line 825
    .line 826
    invoke-virtual {v10}, Landroidx/camera/lifecycle/LifecycleCamera;->c()Ljava/util/List;

    .line 827
    .line 828
    .line 829
    move-result-object v11

    .line 830
    invoke-interface {v11}, Ljava/util/List;->isEmpty()Z

    .line 831
    .line 832
    .line 833
    move-result v11

    .line 834
    if-nez v11, :cond_16

    .line 835
    .line 836
    iget-object v1, v10, Landroidx/camera/lifecycle/LifecycleCamera;->a:Ljava/lang/Object;

    .line 837
    .line 838
    monitor-enter v1
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_7

    .line 839
    :try_start_11
    monitor-exit v1
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_3

    .line 840
    :try_start_12
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 841
    .line 842
    const-string v1, "Multiple LifecycleCameras with use cases are registered to the same LifecycleOwner. Please unbind first."

    .line 843
    .line 844
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 845
    .line 846
    .line 847
    throw v0
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_7

    .line 848
    :goto_10
    :try_start_13
    monitor-exit v1
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_3

    .line 849
    :try_start_14
    throw v0
    :try_end_14
    .catchall {:try_start_14 .. :try_end_14} :catchall_7

    .line 850
    :catchall_3
    move-exception v0

    .line 851
    goto :goto_10

    .line 852
    :cond_16
    goto :goto_f

    .line 853
    :cond_17
    :try_start_15
    iget-object v9, v8, Landroidx/camera/lifecycle/LifecycleCamera;->a:Ljava/lang/Object;

    .line 854
    .line 855
    monitor-enter v9
    :try_end_15
    .catch Lavi; {:try_start_15 .. :try_end_15} :catch_3
    .catchall {:try_start_15 .. :try_end_15} :catchall_7

    .line 856
    :try_start_16
    invoke-virtual {v8}, Landroidx/camera/lifecycle/LifecycleCamera;->a()Laks;

    .line 857
    .line 858
    .line 859
    move-result-object v10

    .line 860
    const-string v11, "ResolvedFeatureGroup"

    .line 861
    .line 862
    invoke-interface {v10}, Laqd;->b()I

    .line 863
    .line 864
    .line 865
    invoke-virtual {v5}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 866
    .line 867
    .line 868
    const/4 v10, 0x3

    .line 869
    invoke-static {v11, v10}, Lamq;->f(Ljava/lang/String;I)Z

    .line 870
    .line 871
    .line 872
    iget-object v11, v8, Landroidx/camera/lifecycle/LifecycleCamera;->e:Lanf;

    .line 873
    .line 874
    if-nez v11, :cond_18

    .line 875
    .line 876
    iput-object v5, v8, Landroidx/camera/lifecycle/LifecycleCamera;->e:Lanf;

    .line 877
    .line 878
    goto :goto_11

    .line 879
    :cond_18
    new-instance v12, Ljava/util/ArrayList;

    .line 880
    .line 881
    iget-object v13, v11, Lanf;->f:Ljava/util/List;

    .line 882
    .line 883
    invoke-direct {v12, v13}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 884
    .line 885
    .line 886
    invoke-interface {v12, v6}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 887
    .line 888
    .line 889
    new-instance v13, Lanf;

    .line 890
    .line 891
    iget-object v14, v5, Lanf;->a:Ljava/util/List;

    .line 892
    .line 893
    invoke-direct {v13, v12, v14}, Lanf;-><init>(Ljava/util/List;Ljava/util/List;)V

    .line 894
    .line 895
    .line 896
    iput-object v13, v8, Landroidx/camera/lifecycle/LifecycleCamera;->e:Lanf;

    .line 897
    .line 898
    :goto_11
    iget-object v12, v8, Landroidx/camera/lifecycle/LifecycleCamera;->c:Lavj;

    .line 899
    .line 900
    invoke-virtual {v12}, Lavj;->p()V

    .line 901
    .line 902
    .line 903
    iget-object v13, v5, Lanf;->a:Ljava/util/List;

    .line 904
    .line 905
    invoke-virtual {v12, v13}, Lavj;->h(Ljava/util/List;)V

    .line 906
    .line 907
    .line 908
    invoke-virtual {v12}, Lavj;->o()V

    .line 909
    .line 910
    .line 911
    iget-object v13, v5, Lanf;->b:Landroid/util/Range;

    .line 912
    .line 913
    invoke-virtual {v12, v13}, Lavj;->i(Landroid/util/Range;)V

    .line 914
    .line 915
    .line 916
    iget-object v13, v5, Lanf;->e:Laqz;

    .line 917
    .line 918
    invoke-virtual {v12, v13}, Lavj;->j(Laqz;)V

    .line 919
    .line 920
    .line 921
    iget-object v5, v5, Lanf;->h:Ljava/util/concurrent/Executor;

    .line 922
    .line 923
    new-instance v13, Laww;

    .line 924
    .line 925
    const/4 v14, 0x2

    .line 926
    invoke-direct {v13, v14}, Laww;-><init>(I)V

    .line 927
    .line 928
    .line 929
    invoke-interface {v5, v13}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V
    :try_end_16
    .catchall {:try_start_16 .. :try_end_16} :catchall_6

    .line 930
    .line 931
    .line 932
    :try_start_17
    invoke-virtual {v12}, Lavj;->m()V

    .line 933
    .line 934
    .line 935
    const-string v5, "CameraUseCaseAdapter"

    .line 936
    .line 937
    invoke-static {v6}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 938
    .line 939
    .line 940
    invoke-static {v5, v10}, Lamq;->f(Ljava/lang/String;I)Z

    .line 941
    .line 942
    .line 943
    iget-object v5, v12, Lavj;->f:Ljava/lang/Object;

    .line 944
    .line 945
    monitor-enter v5
    :try_end_17
    .catch Lavi; {:try_start_17 .. :try_end_17} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_17 .. :try_end_17} :catch_1
    .catchall {:try_start_17 .. :try_end_17} :catchall_6

    .line 946
    :try_start_18
    iget-object v10, v12, Lavj;->a:Laph;

    .line 947
    .line 948
    iget-object v13, v12, Lavj;->e:Lapt;

    .line 949
    .line 950
    invoke-virtual {v10, v13}, Laph;->o(Lapt;)V

    .line 951
    .line 952
    .line 953
    iget-object v10, v12, Lavj;->b:Laph;

    .line 954
    .line 955
    if-eqz v10, :cond_19

    .line 956
    .line 957
    const/4 v14, 0x0

    .line 958
    goto :goto_12

    .line 959
    :cond_19
    const/4 v14, 0x1

    .line 960
    :goto_12
    if-eqz v10, :cond_1a

    .line 961
    .line 962
    invoke-virtual {v10, v13}, Laph;->o(Lapt;)V

    .line 963
    .line 964
    .line 965
    :cond_1a
    new-instance v10, Ljava/util/LinkedHashSet;

    .line 966
    .line 967
    iget-object v13, v12, Lavj;->d:Ljava/util/List;

    .line 968
    .line 969
    invoke-direct {v10, v13}, Ljava/util/LinkedHashSet;-><init>(Ljava/util/Collection;)V

    .line 970
    .line 971
    .line 972
    invoke-interface {v10, v6}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 973
    .line 974
    .line 975
    new-instance v6, Ljava/util/HashMap;

    .line 976
    .line 977
    invoke-direct {v6}, Ljava/util/HashMap;-><init>()V

    .line 978
    .line 979
    .line 980
    invoke-interface {v10}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 981
    .line 982
    .line 983
    move-result-object v13

    .line 984
    :goto_13
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    .line 985
    .line 986
    .line 987
    move-result v15

    .line 988
    if-eqz v15, :cond_1b

    .line 989
    .line 990
    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 991
    .line 992
    .line 993
    move-result-object v15

    .line 994
    check-cast v15, Lans;
    :try_end_18
    .catchall {:try_start_18 .. :try_end_18} :catchall_5

    .line 995
    .line 996
    :try_start_19
    iget-object v1, v15, Lans;->i:Ljava/util/Set;

    .line 997
    .line 998
    invoke-interface {v6, v15, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_19
    .catchall {:try_start_19 .. :try_end_19} :catchall_4

    .line 999
    .line 1000
    .line 1001
    const/4 v1, 0x0

    .line 1002
    :try_start_1a
    invoke-virtual {v15, v1}, Lans;->N(Ljava/util/Set;)V
    :try_end_1a
    .catchall {:try_start_1a .. :try_end_1a} :catchall_5

    .line 1003
    .line 1004
    .line 1005
    goto :goto_13

    .line 1006
    :catchall_4
    move-exception v0

    .line 1007
    const/4 v1, 0x0

    .line 1008
    goto :goto_16

    .line 1009
    :cond_1b
    const/4 v13, 0x1

    .line 1010
    xor-int/2addr v14, v13

    .line 1011
    :try_start_1b
    invoke-virtual {v12, v10, v14}, Lavj;->l(Ljava/util/Collection;Z)Lavf;

    .line 1012
    .line 1013
    .line 1014
    move-result-object v10

    .line 1015
    invoke-virtual {v12, v10}, Lavj;->d(Lavf;)V
    :try_end_1b
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1b .. :try_end_1b} :catch_0
    .catchall {:try_start_1b .. :try_end_1b} :catchall_5

    .line 1016
    .line 1017
    .line 1018
    :try_start_1c
    monitor-exit v5
    :try_end_1c
    .catchall {:try_start_1c .. :try_end_1c} :catchall_5

    .line 1019
    :try_start_1d
    monitor-exit v9
    :try_end_1d
    .catchall {:try_start_1d .. :try_end_1d} :catchall_6

    .line 1020
    :try_start_1e
    invoke-interface {v2}, Lcdh;->M()Lcdc;

    .line 1021
    .line 1022
    .line 1023
    move-result-object v1

    .line 1024
    iget-object v1, v1, Lcdc;->c:Lcdb;

    .line 1025
    .line 1026
    sget-object v5, Lcdb;->d:Lcdb;

    .line 1027
    .line 1028
    invoke-virtual {v1, v5}, Lcdb;->a(Lcdb;)Z

    .line 1029
    .line 1030
    .line 1031
    move-result v1

    .line 1032
    if-eqz v1, :cond_1c

    .line 1033
    .line 1034
    invoke-virtual {v4, v2}, Layj;->b(Lcdh;)V

    .line 1035
    .line 1036
    .line 1037
    :cond_1c
    monitor-exit v7
    :try_end_1e
    .catchall {:try_start_1e .. :try_end_1e} :catchall_7

    .line 1038
    :goto_14
    :try_start_1f
    iget-object v1, v3, Layg;->g:Ljava/util/HashSet;

    .line 1039
    .line 1040
    move-object/from16 v2, v19

    .line 1041
    .line 1042
    invoke-static {v0, v2}, Layi;->a(Lcdh;Lakr;)Layi;

    .line 1043
    .line 1044
    .line 1045
    move-result-object v0

    .line 1046
    invoke-virtual {v1, v0}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z
    :try_end_1f
    .catchall {:try_start_1f .. :try_end_1f} :catchall_a

    .line 1047
    .line 1048
    .line 1049
    :cond_1d
    :try_start_20
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_20
    .catchall {:try_start_20 .. :try_end_20} :catchall_b

    .line 1050
    .line 1051
    .line 1052
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1053
    .line 1054
    .line 1055
    return-object v8

    .line 1056
    :catch_0
    move-exception v0

    .line 1057
    :try_start_21
    invoke-interface {v6}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 1058
    .line 1059
    .line 1060
    move-result-object v2

    .line 1061
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 1062
    .line 1063
    .line 1064
    move-result-object v2

    .line 1065
    :goto_15
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 1066
    .line 1067
    .line 1068
    move-result v3

    .line 1069
    if-eqz v3, :cond_1e

    .line 1070
    .line 1071
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1072
    .line 1073
    .line 1074
    move-result-object v3

    .line 1075
    check-cast v3, Ljava/util/Map$Entry;

    .line 1076
    .line 1077
    invoke-interface {v3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 1078
    .line 1079
    .line 1080
    move-result-object v4

    .line 1081
    check-cast v4, Lans;

    .line 1082
    .line 1083
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 1084
    .line 1085
    .line 1086
    move-result-object v3

    .line 1087
    check-cast v3, Ljava/util/Set;

    .line 1088
    .line 1089
    invoke-virtual {v4, v3}, Lans;->N(Ljava/util/Set;)V

    .line 1090
    .line 1091
    .line 1092
    goto :goto_15

    .line 1093
    :cond_1e
    new-instance v2, Lavi;

    .line 1094
    .line 1095
    invoke-direct {v2, v0}, Lavi;-><init>(Ljava/lang/Throwable;)V

    .line 1096
    .line 1097
    .line 1098
    throw v2

    .line 1099
    :goto_16
    monitor-exit v5
    :try_end_21
    .catchall {:try_start_21 .. :try_end_21} :catchall_5

    .line 1100
    :try_start_22
    throw v0
    :try_end_22
    .catch Lavi; {:try_start_22 .. :try_end_22} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_22 .. :try_end_22} :catch_1
    .catchall {:try_start_22 .. :try_end_22} :catchall_6

    .line 1101
    :catchall_5
    move-exception v0

    .line 1102
    goto :goto_16

    .line 1103
    :catch_1
    move-exception v0

    .line 1104
    goto :goto_17

    .line 1105
    :catch_2
    move-exception v0

    .line 1106
    :goto_17
    :try_start_23
    iput-object v11, v8, Landroidx/camera/lifecycle/LifecycleCamera;->e:Lanf;

    .line 1107
    .line 1108
    iget-object v2, v8, Landroidx/camera/lifecycle/LifecycleCamera;->c:Lavj;

    .line 1109
    .line 1110
    invoke-virtual {v2}, Lavj;->m()V

    .line 1111
    .line 1112
    .line 1113
    iget-object v3, v8, Landroidx/camera/lifecycle/LifecycleCamera;->e:Lanf;

    .line 1114
    .line 1115
    if-eqz v3, :cond_1f

    .line 1116
    .line 1117
    iget-object v1, v3, Lanf;->e:Laqz;

    .line 1118
    .line 1119
    :cond_1f
    invoke-virtual {v2, v1}, Lavj;->j(Laqz;)V

    .line 1120
    .line 1121
    .line 1122
    iget-object v1, v8, Landroidx/camera/lifecycle/LifecycleCamera;->e:Lanf;

    .line 1123
    .line 1124
    if-eqz v1, :cond_20

    .line 1125
    .line 1126
    invoke-virtual {v2}, Lavj;->p()V

    .line 1127
    .line 1128
    .line 1129
    iget-object v1, v8, Landroidx/camera/lifecycle/LifecycleCamera;->e:Lanf;

    .line 1130
    .line 1131
    iget-object v1, v1, Lanf;->a:Ljava/util/List;

    .line 1132
    .line 1133
    invoke-virtual {v2, v1}, Lavj;->h(Ljava/util/List;)V

    .line 1134
    .line 1135
    .line 1136
    invoke-virtual {v2}, Lavj;->o()V

    .line 1137
    .line 1138
    .line 1139
    iget-object v1, v8, Landroidx/camera/lifecycle/LifecycleCamera;->e:Lanf;

    .line 1140
    .line 1141
    iget-object v1, v1, Lanf;->b:Landroid/util/Range;

    .line 1142
    .line 1143
    invoke-virtual {v2, v1}, Lavj;->i(Landroid/util/Range;)V

    .line 1144
    .line 1145
    .line 1146
    goto :goto_18

    .line 1147
    :cond_20
    sget-object v1, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 1148
    .line 1149
    invoke-virtual {v2, v1}, Lavj;->h(Ljava/util/List;)V

    .line 1150
    .line 1151
    .line 1152
    :goto_18
    throw v0

    .line 1153
    :goto_19
    monitor-exit v9
    :try_end_23
    .catchall {:try_start_23 .. :try_end_23} :catchall_6

    .line 1154
    :try_start_24
    throw v0
    :try_end_24
    .catch Lavi; {:try_start_24 .. :try_end_24} :catch_3
    .catchall {:try_start_24 .. :try_end_24} :catchall_7

    .line 1155
    :catchall_6
    move-exception v0

    .line 1156
    goto :goto_19

    .line 1157
    :catch_3
    move-exception v0

    .line 1158
    :try_start_25
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 1159
    .line 1160
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/Throwable;)V

    .line 1161
    .line 1162
    .line 1163
    throw v1

    .line 1164
    :goto_1a
    monitor-exit v7
    :try_end_25
    .catchall {:try_start_25 .. :try_end_25} :catchall_7

    .line 1165
    :try_start_26
    throw v0
    :try_end_26
    .catchall {:try_start_26 .. :try_end_26} :catchall_a

    .line 1166
    :catchall_7
    move-exception v0

    .line 1167
    goto :goto_1a

    .line 1168
    :goto_1b
    :try_start_27
    monitor-exit v14
    :try_end_27
    .catchall {:try_start_27 .. :try_end_27} :catchall_8

    .line 1169
    :try_start_28
    throw v0
    :try_end_28
    .catchall {:try_start_28 .. :try_end_28} :catchall_a

    .line 1170
    :catchall_8
    move-exception v0

    .line 1171
    goto :goto_1b

    .line 1172
    :goto_1c
    :try_start_29
    monitor-exit v14
    :try_end_29
    .catchall {:try_start_29 .. :try_end_29} :catchall_9

    .line 1173
    :try_start_2a
    throw v0

    .line 1174
    :catchall_9
    move-exception v0

    .line 1175
    goto :goto_1c

    .line 1176
    :cond_21
    const-string v0, "CameraX is not initialized."

    .line 1177
    .line 1178
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 1179
    .line 1180
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1181
    .line 1182
    .line 1183
    throw v1
    :try_end_2a
    .catchall {:try_start_2a .. :try_end_2a} :catchall_a

    .line 1184
    :catchall_a
    move-exception v0

    .line 1185
    :try_start_2b
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1186
    .line 1187
    .line 1188
    throw v0
    :try_end_2b
    .catchall {:try_start_2b .. :try_end_2b} :catchall_b

    .line 1189
    :catchall_b
    move-exception v0

    .line 1190
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1191
    .line 1192
    .line 1193
    throw v0
.end method

.method public final c()V
    .locals 0

    .line 1
    iget-object p0, p0, Layk;->b:Layg;

    .line 2
    .line 3
    invoke-virtual {p0}, Layg;->f()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
