.class public final Luin;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Lump;

.field public final c:Lumn;

.field public final d:Luip;

.field public final e:Lupa;

.field public final f:Lunb;

.field public final g:Lyce;

.field public final h:Luly;

.field public final i:Lume;

.field public final j:I

.field public final k:Lukn;

.field public final l:Lugt;

.field public final m:Lucn;

.field public final n:Lucg;

.field public final o:Lucg;

.field private final p:Ljava/util/concurrent/atomic/AtomicBoolean;


# direct methods
.method public constructor <init>(Luim;)V
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    new-instance v2, Lucg;

    .line 9
    .line 10
    const/4 v3, 0x0

    .line 11
    invoke-direct {v2, v3}, Lucg;-><init>([C)V

    .line 12
    .line 13
    .line 14
    iput-object v2, v0, Luin;->n:Lucg;

    .line 15
    .line 16
    new-instance v2, Lucg;

    .line 17
    .line 18
    invoke-direct {v2, v3}, Lucg;-><init>([C)V

    .line 19
    .line 20
    .line 21
    iput-object v2, v0, Luin;->o:Lucg;

    .line 22
    .line 23
    new-instance v4, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 24
    .line 25
    const/4 v5, 0x0

    .line 26
    invoke-direct {v4, v5}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 27
    .line 28
    .line 29
    iput-object v4, v0, Luin;->p:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 30
    .line 31
    iget-object v4, v1, Luim;->a:Landroid/content/Context;

    .line 32
    .line 33
    iput-object v4, v0, Luin;->a:Landroid/content/Context;

    .line 34
    .line 35
    invoke-static {v4}, Lumv;->b(Landroid/content/Context;)Lumv;

    .line 36
    .line 37
    .line 38
    move-result-object v4

    .line 39
    iput-object v4, v0, Luin;->h:Luly;

    .line 40
    .line 41
    iget-object v5, v1, Luim;->f:Lyce;

    .line 42
    .line 43
    if-nez v5, :cond_0

    .line 44
    .line 45
    sget-object v5, Luko;->a:Lycf;

    .line 46
    .line 47
    :cond_0
    iput-object v5, v0, Luin;->g:Lyce;

    .line 48
    .line 49
    sget-object v9, Lukq;->a:Lukq;

    .line 50
    .line 51
    sget-object v10, Lujl;->a:Lujl;

    .line 52
    .line 53
    new-instance v13, Luip;

    .line 54
    .line 55
    invoke-direct {v13}, Luip;-><init>()V

    .line 56
    .line 57
    .line 58
    iput-object v13, v0, Luin;->d:Luip;

    .line 59
    .line 60
    iget-object v6, v1, Luim;->a:Landroid/content/Context;

    .line 61
    .line 62
    new-instance v7, Lpvb;

    .line 63
    .line 64
    const/16 v8, 0xf

    .line 65
    .line 66
    invoke-direct {v7, v6, v8}, Lpvb;-><init>(Ljava/lang/Object;I)V

    .line 67
    .line 68
    .line 69
    new-instance v6, Ladxy;

    .line 70
    .line 71
    invoke-direct {v6, v0}, Ladxy;-><init>(Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    new-instance v8, Lumr;

    .line 75
    .line 76
    invoke-direct {v8, v4, v6}, Lumr;-><init>(Luly;Ladxy;)V

    .line 77
    .line 78
    .line 79
    iget-wide v11, v1, Luim;->g:J

    .line 80
    .line 81
    sget v6, Lunb;->n:I

    .line 82
    .line 83
    const-wide/16 v14, 0x0

    .line 84
    .line 85
    cmp-long v6, v11, v14

    .line 86
    .line 87
    if-lez v6, :cond_5

    .line 88
    .line 89
    new-instance v6, Lunb;

    .line 90
    .line 91
    invoke-direct/range {v6 .. v13}, Lunb;-><init>(Lwsj;Lumc;Lukq;Lujl;JLuip;)V

    .line 92
    .line 93
    .line 94
    move-object/from16 v18, v13

    .line 95
    .line 96
    iput-object v6, v0, Luin;->f:Lunb;

    .line 97
    .line 98
    iget-object v7, v6, Lunb;->b:Ljava/lang/Object;

    .line 99
    .line 100
    const-string v8, "manifests"

    .line 101
    .line 102
    monitor-enter v7

    .line 103
    :try_start_0
    iget-object v9, v6, Lunb;->d:Ljava/util/Map;

    .line 104
    .line 105
    invoke-interface {v9, v8}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 106
    .line 107
    .line 108
    move-result v9

    .line 109
    if-nez v9, :cond_4

    .line 110
    .line 111
    iget-object v9, v6, Lunb;->d:Ljava/util/Map;

    .line 112
    .line 113
    new-instance v11, Lunk;

    .line 114
    .line 115
    const/4 v12, 0x1

    .line 116
    invoke-direct {v11, v8, v14, v15, v12}, Lunk;-><init>(Ljava/lang/String;JZ)V

    .line 117
    .line 118
    .line 119
    invoke-interface {v9, v8, v11}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    monitor-exit v7
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 123
    new-instance v7, Labyt;

    .line 124
    .line 125
    invoke-direct {v7}, Ljava/lang/Object;-><init>()V

    .line 126
    .line 127
    .line 128
    iget-object v8, v1, Luim;->i:Lwyx;

    .line 129
    .line 130
    invoke-virtual {v7, v8}, Labyt;->j(Lwyx;)V

    .line 131
    .line 132
    .line 133
    sget-object v8, Luhi;->a:Luhh;

    .line 134
    .line 135
    iput-object v8, v7, Labyt;->b:Ljava/lang/Object;

    .line 136
    .line 137
    invoke-virtual {v7}, Labyt;->i()Luhi;

    .line 138
    .line 139
    .line 140
    move-result-object v7

    .line 141
    iget-object v8, v1, Luim;->e:Ljava/util/Map;

    .line 142
    .line 143
    new-instance v9, Luhk;

    .line 144
    .line 145
    invoke-direct {v9, v7, v8, v3}, Luhk;-><init>(Luho;Ljava/util/Map;[B)V

    .line 146
    .line 147
    .line 148
    new-instance v3, Lugt;

    .line 149
    .line 150
    invoke-direct {v3, v6, v9}, Lugt;-><init>(Lunb;Luhk;)V

    .line 151
    .line 152
    .line 153
    iput-object v3, v0, Luin;->l:Lugt;

    .line 154
    .line 155
    new-instance v7, Lumt;

    .line 156
    .line 157
    invoke-direct {v7, v4}, Lumt;-><init>(Luly;)V

    .line 158
    .line 159
    .line 160
    iput-object v7, v0, Luin;->c:Lumn;

    .line 161
    .line 162
    new-instance v13, Luka;

    .line 163
    .line 164
    iget-object v8, v1, Luim;->b:Luka;

    .line 165
    .line 166
    invoke-direct {v13, v8}, Luka;-><init>(Luka;)V

    .line 167
    .line 168
    .line 169
    new-instance v14, Luka;

    .line 170
    .line 171
    iget-object v8, v1, Luim;->c:Luka;

    .line 172
    .line 173
    invoke-direct {v14, v8}, Luka;-><init>(Luka;)V

    .line 174
    .line 175
    .line 176
    new-instance v15, Luka;

    .line 177
    .line 178
    iget-object v8, v1, Luim;->d:Luka;

    .line 179
    .line 180
    invoke-direct {v15, v8}, Luka;-><init>(Luka;)V

    .line 181
    .line 182
    .line 183
    if-nez v5, :cond_1

    .line 184
    .line 185
    new-instance v5, Lycq;

    .line 186
    .line 187
    invoke-direct {v5}, Lycq;-><init>()V

    .line 188
    .line 189
    .line 190
    const-string v8, "superpacks-packs-control-%d"

    .line 191
    .line 192
    invoke-virtual {v5, v8}, Lycq;->c(Ljava/lang/String;)V

    .line 193
    .line 194
    .line 195
    invoke-static {v5}, Lycq;->a(Lycq;)Ljava/util/concurrent/ThreadFactory;

    .line 196
    .line 197
    .line 198
    move-result-object v5

    .line 199
    invoke-static {v5}, Ljava/util/concurrent/Executors;->newSingleThreadExecutor(Ljava/util/concurrent/ThreadFactory;)Ljava/util/concurrent/ExecutorService;

    .line 200
    .line 201
    .line 202
    move-result-object v5

    .line 203
    invoke-static {v5}, Lxku;->Z(Ljava/util/concurrent/ExecutorService;)Lyce;

    .line 204
    .line 205
    .line 206
    move-result-object v5

    .line 207
    :cond_1
    move-object/from16 v16, v5

    .line 208
    .line 209
    iget v5, v1, Luim;->j:I

    .line 210
    .line 211
    iget-object v8, v1, Luim;->i:Lwyx;

    .line 212
    .line 213
    new-instance v11, Lupa;

    .line 214
    .line 215
    move/from16 v19, v5

    .line 216
    .line 217
    move-object v12, v6

    .line 218
    move-object/from16 v17, v7

    .line 219
    .line 220
    move-object/from16 v20, v8

    .line 221
    .line 222
    invoke-direct/range {v11 .. v20}, Lupa;-><init>(Lunb;Luka;Luka;Luka;Lyce;Lumn;Luip;ILwyx;)V

    .line 223
    .line 224
    .line 225
    iput-object v11, v0, Luin;->e:Lupa;

    .line 226
    .line 227
    new-instance v5, Lumu;

    .line 228
    .line 229
    invoke-direct {v5, v4}, Lumu;-><init>(Luly;)V

    .line 230
    .line 231
    .line 232
    iput-object v5, v0, Luin;->b:Lump;

    .line 233
    .line 234
    new-instance v5, Lums;

    .line 235
    .line 236
    invoke-direct {v5, v4}, Lums;-><init>(Luly;)V

    .line 237
    .line 238
    .line 239
    new-instance v7, Lulw;

    .line 240
    .line 241
    invoke-direct {v7, v5}, Lulw;-><init>(Lums;)V

    .line 242
    .line 243
    .line 244
    iput-object v7, v0, Luin;->i:Lume;

    .line 245
    .line 246
    const/16 v5, 0x20

    .line 247
    .line 248
    iput v5, v0, Luin;->j:I

    .line 249
    .line 250
    new-instance v5, Lucn;

    .line 251
    .line 252
    invoke-direct {v5, v6, v10}, Lucn;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 253
    .line 254
    .line 255
    iput-object v5, v0, Luin;->m:Lucn;

    .line 256
    .line 257
    new-instance v7, Lugy;

    .line 258
    .line 259
    invoke-direct {v7, v2}, Lugy;-><init>(Lucg;)V

    .line 260
    .line 261
    .line 262
    iget-object v6, v6, Lunb;->m:Lucg;

    .line 263
    .line 264
    invoke-virtual {v6, v7}, Lucg;->t(Ljava/lang/Object;)V

    .line 265
    .line 266
    .line 267
    move-object v6, v4

    .line 268
    check-cast v6, Lumv;

    .line 269
    .line 270
    iget-object v4, v4, Lumv;->a:Lucg;

    .line 271
    .line 272
    invoke-virtual {v4, v7}, Lucg;->t(Ljava/lang/Object;)V

    .line 273
    .line 274
    .line 275
    iget-object v4, v11, Lupa;->g:Luom;

    .line 276
    .line 277
    iget-object v4, v4, Luom;->e:Lucg;

    .line 278
    .line 279
    invoke-virtual {v4, v7}, Lucg;->t(Ljava/lang/Object;)V

    .line 280
    .line 281
    .line 282
    iget-object v1, v1, Luim;->h:Luiq;

    .line 283
    .line 284
    if-eqz v1, :cond_2

    .line 285
    .line 286
    invoke-virtual {v2, v1}, Lucg;->t(Ljava/lang/Object;)V

    .line 287
    .line 288
    .line 289
    :cond_2
    invoke-virtual {v0}, Luin;->c()Luqs;

    .line 290
    .line 291
    .line 292
    move-result-object v1

    .line 293
    if-eqz v1, :cond_3

    .line 294
    .line 295
    iget-object v1, v1, Luqs;->b:Lucj;

    .line 296
    .line 297
    new-instance v2, Luhu;

    .line 298
    .line 299
    invoke-direct {v2, v1, v5, v3}, Luhu;-><init>(Lucj;Lucn;Lugt;)V

    .line 300
    .line 301
    .line 302
    goto :goto_0

    .line 303
    :cond_3
    sget-object v2, Lukn;->c:Lukn;

    .line 304
    .line 305
    :goto_0
    iput-object v2, v0, Luin;->k:Lukn;

    .line 306
    .line 307
    return-void

    .line 308
    :cond_4
    :try_start_1
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 309
    .line 310
    const-string v1, "Namespace is already registered: "

    .line 311
    .line 312
    invoke-static {v8, v1}, La;->cn(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 313
    .line 314
    .line 315
    move-result-object v1

    .line 316
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 317
    .line 318
    .line 319
    throw v0

    .line 320
    :goto_1
    monitor-exit v7
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 321
    throw v0

    .line 322
    :catchall_0
    move-exception v0

    .line 323
    goto :goto_1

    .line 324
    :cond_5
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 325
    .line 326
    const-string v1, "Quota must be a positive number: 0"

    .line 327
    .line 328
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 329
    .line 330
    .line 331
    throw v0
.end method


# virtual methods
.method public final a(Ljava/lang/String;ILjava/lang/String;)Luhz;
    .locals 7

    .line 1
    const-string v0, "getSuperpackManifest"

    .line 2
    .line 3
    const-string v1, "com/google/android/libraries/micore/superpacks/Superpacks"

    .line 4
    .line 5
    const-string v2, "Superpacks.java"

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    if-ltz p2, :cond_0

    .line 9
    .line 10
    :try_start_0
    iget-object v4, p0, Luin;->l:Lugt;

    .line 11
    .line 12
    const/4 v5, 0x0

    .line 13
    invoke-virtual {v4, p1, p2, v5}, Lugt;->a(Ljava/lang/String;IZ)Luhz;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    if-nez v3, :cond_0

    .line 18
    .line 19
    sget-object v4, Lujt;->a:Lxin;

    .line 20
    .line 21
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v4

    .line 25
    check-cast v4, Lxij;

    .line 26
    .line 27
    const/16 v5, 0x77c

    .line 28
    .line 29
    invoke-interface {v4, v1, v0, v5, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object v4

    .line 33
    check-cast v4, Lxij;

    .line 34
    .line 35
    const-string v5, "Manifest for %s is not available, version: %d"

    .line 36
    .line 37
    invoke-interface {v4, v5, p1, p2}, Lxij;->G(Ljava/lang/String;Ljava/lang/Object;I)V
    :try_end_0
    .catch Luhn; {:try_start_0 .. :try_end_0} :catch_0

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :catch_0
    move-exception v4

    .line 42
    sget-object v5, Lujt;->a:Lxin;

    .line 43
    .line 44
    invoke-virtual {v5}, Lxgw;->d()Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object v5

    .line 48
    check-cast v5, Lxij;

    .line 49
    .line 50
    invoke-interface {v5, v4}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 51
    .line 52
    .line 53
    move-result-object v5

    .line 54
    check-cast v5, Lxij;

    .line 55
    .line 56
    const/16 v6, 0x784

    .line 57
    .line 58
    invoke-interface {v5, v1, v0, v6, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    check-cast v0, Lxij;

    .line 63
    .line 64
    const-string v1, "Failed to parse manifest for %s, version: %d"

    .line 65
    .line 66
    invoke-interface {v0, v1, p1, p2}, Lxij;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 67
    .line 68
    .line 69
    iget-object p0, p0, Luin;->o:Lucg;

    .line 70
    .line 71
    new-instance v0, Luid;

    .line 72
    .line 73
    invoke-direct {v0, p1, p2, p3, v4}, Luid;-><init>(Ljava/lang/String;ILjava/lang/String;Luhn;)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {p0, v0}, Lucg;->r(Luen;)V

    .line 77
    .line 78
    .line 79
    :cond_0
    :goto_0
    return-object v3
.end method

.method public final b(Ljava/lang/String;)Lulq;
    .locals 12

    .line 1
    iget-object v0, p0, Luin;->i:Lume;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Lume;->a(Ljava/lang/String;)I

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Luin;->i()V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Luin;->b:Lump;

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-interface {v0, p1, v1}, Lump;->a(Ljava/lang/String;Z)Lumo;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    const/4 v2, 0x0

    .line 17
    if-nez v0, :cond_0

    .line 18
    .line 19
    new-instance p0, Lulq;

    .line 20
    .line 21
    sget-object v0, Lxei;->b:Lwze;

    .line 22
    .line 23
    sget-object v3, Lxed;->a:Lwyx;

    .line 24
    .line 25
    const/4 v4, 0x0

    .line 26
    invoke-direct {p0, v0, v3, v4}, Lulq;-><init>(Lwze;Lwyx;[B)V

    .line 27
    .line 28
    .line 29
    goto/16 :goto_7

    .line 30
    .line 31
    :cond_0
    iget-object v3, v0, Lumo;->a:Lwyx;

    .line 32
    .line 33
    invoke-virtual {v3}, Lwyx;->isEmpty()Z

    .line 34
    .line 35
    .line 36
    move-result v4

    .line 37
    if-eqz v4, :cond_1

    .line 38
    .line 39
    iget-object p0, v0, Lumo;->b:[B

    .line 40
    .line 41
    new-instance v0, Lulq;

    .line 42
    .line 43
    sget-object v3, Lxei;->b:Lwze;

    .line 44
    .line 45
    sget-object v4, Lxed;->a:Lwyx;

    .line 46
    .line 47
    invoke-direct {v0, v3, v4, p0}, Lulq;-><init>(Lwze;Lwyx;[B)V

    .line 48
    .line 49
    .line 50
    move-object p0, v0

    .line 51
    goto/16 :goto_7

    .line 52
    .line 53
    :cond_1
    invoke-virtual {p0, p1, v3}, Luin;->g(Ljava/lang/String;Ljava/util/List;)Ljava/util/List;

    .line 54
    .line 55
    .line 56
    move-result-object v3

    .line 57
    invoke-virtual {p0, p1, v3}, Luin;->k(Ljava/lang/String;Ljava/util/List;)V

    .line 58
    .line 59
    .line 60
    iget-object p0, p0, Luin;->e:Lupa;

    .line 61
    .line 62
    iget-object v0, v0, Lumo;->b:[B

    .line 63
    .line 64
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 65
    .line 66
    .line 67
    move-result v4

    .line 68
    if-eqz v4, :cond_2

    .line 69
    .line 70
    new-instance p0, Lulq;

    .line 71
    .line 72
    sget-object v3, Lxei;->b:Lwze;

    .line 73
    .line 74
    sget-object v4, Lxed;->a:Lwyx;

    .line 75
    .line 76
    invoke-direct {p0, v3, v4, v0}, Lulq;-><init>(Lwze;Lwyx;[B)V

    .line 77
    .line 78
    .line 79
    goto/16 :goto_7

    .line 80
    .line 81
    :cond_2
    new-instance v4, Ljava/util/ArrayList;

    .line 82
    .line 83
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 84
    .line 85
    .line 86
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 87
    .line 88
    .line 89
    move-result-object v5

    .line 90
    :goto_0
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 91
    .line 92
    .line 93
    move-result v6

    .line 94
    if-eqz v6, :cond_3

    .line 95
    .line 96
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v6

    .line 100
    check-cast v6, Lulo;

    .line 101
    .line 102
    invoke-virtual {v6}, Lulo;->o()Lukd;

    .line 103
    .line 104
    .line 105
    move-result-object v6

    .line 106
    sget v7, Luju;->a:I

    .line 107
    .line 108
    invoke-interface {v4, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 109
    .line 110
    .line 111
    goto :goto_0

    .line 112
    :cond_3
    iget-object v5, p0, Lupa;->a:Lunb;

    .line 113
    .line 114
    iget-object v6, v5, Lunb;->b:Ljava/lang/Object;

    .line 115
    .line 116
    monitor-enter v6

    .line 117
    :try_start_0
    invoke-interface {v4}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 118
    .line 119
    .line 120
    move-result-object v7

    .line 121
    :goto_1
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 122
    .line 123
    .line 124
    move-result v8

    .line 125
    if-eqz v8, :cond_5

    .line 126
    .line 127
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v8

    .line 131
    check-cast v8, Lukd;

    .line 132
    .line 133
    invoke-virtual {v5, v8}, Lunb;->g(Lukd;)Ljava/io/File;

    .line 134
    .line 135
    .line 136
    move-result-object v8

    .line 137
    invoke-virtual {v8}, Ljava/io/File;->exists()Z

    .line 138
    .line 139
    .line 140
    move-result v8

    .line 141
    if-nez v8, :cond_4

    .line 142
    .line 143
    sget-object v4, Lujt;->a:Lxin;

    .line 144
    .line 145
    sget-object v4, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 146
    .line 147
    monitor-exit v6

    .line 148
    goto :goto_5

    .line 149
    :cond_4
    goto :goto_1

    .line 150
    :cond_5
    new-instance v7, Ljava/util/ArrayList;

    .line 151
    .line 152
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 153
    .line 154
    .line 155
    invoke-interface {v4}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 156
    .line 157
    .line 158
    move-result-object v4

    .line 159
    :goto_2
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 160
    .line 161
    .line 162
    move-result v8

    .line 163
    if-eqz v8, :cond_7

    .line 164
    .line 165
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    move-result-object v8

    .line 169
    check-cast v8, Lukd;

    .line 170
    .line 171
    monitor-enter v6
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_4

    .line 172
    :try_start_1
    invoke-virtual {v8}, Lukd;->b()Ljava/lang/String;

    .line 173
    .line 174
    .line 175
    move-result-object v9

    .line 176
    invoke-virtual {v5, v9}, Lunb;->d(Ljava/lang/String;)Lunk;

    .line 177
    .line 178
    .line 179
    move-result-object v9

    .line 180
    invoke-virtual {v9}, Lunk;->a()V

    .line 181
    .line 182
    .line 183
    iget-object v9, v5, Lunb;->h:Lune;

    .line 184
    .line 185
    invoke-virtual {v5, v8}, Lunb;->g(Lukd;)Ljava/io/File;

    .line 186
    .line 187
    .line 188
    move-result-object v8

    .line 189
    iget-object v10, v9, Lune;->a:Ljava/util/Map;

    .line 190
    .line 191
    monitor-enter v10
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 192
    :try_start_2
    invoke-interface {v10, v8}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    move-result-object v11

    .line 196
    check-cast v11, Lund;

    .line 197
    .line 198
    if-nez v11, :cond_6

    .line 199
    .line 200
    new-instance v11, Lund;

    .line 201
    .line 202
    invoke-direct {v11, v8}, Lund;-><init>(Ljava/io/File;)V

    .line 203
    .line 204
    .line 205
    invoke-interface {v10, v8, v11}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 206
    .line 207
    .line 208
    invoke-virtual {v9, v8, v1}, Lune;->a(Ljava/io/File;I)V

    .line 209
    .line 210
    .line 211
    :cond_6
    new-instance v8, Lunc;

    .line 212
    .line 213
    invoke-direct {v8, v9, v11}, Lunc;-><init>(Lune;Lund;)V

    .line 214
    .line 215
    .line 216
    monitor-exit v10
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 217
    :try_start_3
    monitor-exit v6
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 218
    :try_start_4
    invoke-interface {v7, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 219
    .line 220
    .line 221
    goto :goto_2

    .line 222
    :goto_3
    :try_start_5
    monitor-exit v10
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 223
    :try_start_6
    throw p0

    .line 224
    :catchall_0
    move-exception p0

    .line 225
    goto :goto_3

    .line 226
    :goto_4
    monitor-exit v6
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 227
    :try_start_7
    throw p0

    .line 228
    :catchall_1
    move-exception p0

    .line 229
    goto :goto_4

    .line 230
    :cond_7
    invoke-static {v7}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 231
    .line 232
    .line 233
    move-result-object v4

    .line 234
    monitor-exit v6
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_4

    .line 235
    :goto_5
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 236
    .line 237
    .line 238
    move-result v5

    .line 239
    if-eqz v5, :cond_8

    .line 240
    .line 241
    sget-object p0, Lujt;->a:Lxin;

    .line 242
    .line 243
    new-instance p0, Lulq;

    .line 244
    .line 245
    sget-object v3, Lxei;->b:Lwze;

    .line 246
    .line 247
    sget-object v4, Lxed;->a:Lwyx;

    .line 248
    .line 249
    invoke-direct {p0, v3, v4, v0}, Lulq;-><init>(Lwze;Lwyx;[B)V

    .line 250
    .line 251
    .line 252
    goto :goto_7

    .line 253
    :cond_8
    new-instance v5, Lxnu;

    .line 254
    .line 255
    invoke-direct {v5}, Lxnu;-><init>()V

    .line 256
    .line 257
    .line 258
    :try_start_8
    new-instance v6, Lulp;

    .line 259
    .line 260
    new-instance v7, Ljava/util/HashMap;

    .line 261
    .line 262
    invoke-direct {v7}, Ljava/util/HashMap;-><init>()V

    .line 263
    .line 264
    .line 265
    invoke-direct {v6, v7}, Lulp;-><init>(Ljava/util/Map;)V

    .line 266
    .line 267
    .line 268
    invoke-virtual {v5, v6}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 269
    .line 270
    .line 271
    move v7, v2

    .line 272
    :goto_6
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 273
    .line 274
    .line 275
    move-result v8

    .line 276
    if-ge v7, v8, :cond_9

    .line 277
    .line 278
    invoke-interface {v4, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 279
    .line 280
    .line 281
    move-result-object v8

    .line 282
    check-cast v8, Lunc;

    .line 283
    .line 284
    invoke-virtual {v5, v8}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 285
    .line 286
    .line 287
    invoke-interface {v3, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 288
    .line 289
    .line 290
    move-result-object v9

    .line 291
    check-cast v9, Lulo;

    .line 292
    .line 293
    new-instance v10, Lulm;

    .line 294
    .line 295
    invoke-virtual {v8}, Lunc;->c()Lunc;

    .line 296
    .line 297
    .line 298
    move-result-object v8

    .line 299
    invoke-direct {v10, v8, v9}, Lulm;-><init>(Lunc;Lulo;)V

    .line 300
    .line 301
    .line 302
    invoke-virtual {v5, v10}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 303
    .line 304
    .line 305
    invoke-virtual {v6, v10}, Lulp;->c(Lulm;)V

    .line 306
    .line 307
    .line 308
    add-int/lit8 v7, v7, 0x1

    .line 309
    .line 310
    goto :goto_6

    .line 311
    :cond_9
    iget-object p0, p0, Lupa;->j:Lwyx;

    .line 312
    .line 313
    iput-object p0, v6, Lulp;->b:Lwyx;

    .line 314
    .line 315
    iput-object v0, v6, Lulp;->c:[B

    .line 316
    .line 317
    invoke-virtual {v6}, Lulp;->b()Lulq;

    .line 318
    .line 319
    .line 320
    move-result-object p0
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 321
    invoke-virtual {v5}, Lxnu;->close()V

    .line 322
    .line 323
    .line 324
    :goto_7
    sget-object v0, Lujt;->a:Lxin;

    .line 325
    .line 326
    sget-object v0, Lujr;->a:Lujr;

    .line 327
    .line 328
    invoke-virtual {v0, p1}, Lujr;->b(Ljava/lang/String;)Lujm;

    .line 329
    .line 330
    .line 331
    move-result-object p1

    .line 332
    const/4 v0, 0x3

    .line 333
    invoke-interface {p1, v0}, Lujm;->f(I)V

    .line 334
    .line 335
    .line 336
    invoke-virtual {p0}, Lulq;->b()I

    .line 337
    .line 338
    .line 339
    move-result v0

    .line 340
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 341
    .line 342
    .line 343
    move-result-object v0

    .line 344
    new-array v1, v1, [Ljava/lang/Object;

    .line 345
    .line 346
    aput-object v0, v1, v2

    .line 347
    .line 348
    const-string v0, "api"

    .line 349
    .line 350
    const-string v2, "open_packs"

    .line 351
    .line 352
    invoke-interface {p1, v0, v2, v1}, Lujm;->c(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 353
    .line 354
    .line 355
    return-object p0

    .line 356
    :catchall_2
    move-exception p0

    .line 357
    :try_start_9
    invoke-virtual {v5, p0}, Lxnu;->a(Ljava/lang/Throwable;)Ljava/lang/RuntimeException;

    .line 358
    .line 359
    .line 360
    move-result-object p0

    .line 361
    throw p0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 362
    :catchall_3
    move-exception p0

    .line 363
    invoke-virtual {v5}, Lxnu;->close()V

    .line 364
    .line 365
    .line 366
    throw p0

    .line 367
    :goto_8
    :try_start_a
    monitor-exit v6
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_4

    .line 368
    throw p0

    .line 369
    :catchall_4
    move-exception p0

    .line 370
    goto :goto_8
.end method

.method public final c()Luqs;
    .locals 2

    .line 1
    iget-object p0, p0, Luin;->e:Lupa;

    .line 2
    .line 3
    iget-object p0, p0, Lupa;->l:Ladxy;

    .line 4
    .line 5
    invoke-virtual {p0}, Ladxy;->g()Ljava/lang/Iterable;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Lulk;

    .line 24
    .line 25
    instance-of v1, v0, Luqs;

    .line 26
    .line 27
    if-eqz v1, :cond_0

    .line 28
    .line 29
    check-cast v0, Luqs;

    .line 30
    .line 31
    goto :goto_1

    .line 32
    :cond_0
    goto :goto_0

    .line 33
    :cond_1
    const/4 v0, 0x0

    .line 34
    :goto_1
    return-object v0
.end method

.method public final d(Ljava/lang/String;Z)Lycb;
    .locals 7

    .line 1
    new-instance v2, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Luin;->e:Lupa;

    .line 7
    .line 8
    iget-object v1, p0, Luin;->b:Lump;

    .line 9
    .line 10
    invoke-interface {v1, p1}, Lump;->c(Ljava/lang/String;)Ljava/util/List;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    invoke-static {v1}, Luke;->c(Ljava/util/Collection;)Ljava/util/Set;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    invoke-virtual {v0, p1, v1}, Lupa;->a(Ljava/lang/String;Ljava/util/Set;)Lycb;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-interface {v2, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :catch_0
    move-exception v0

    .line 27
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    invoke-interface {v2, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    :goto_0
    iget-object v0, p0, Luin;->e:Lupa;

    .line 35
    .line 36
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    const-string v3, "-manifest"

    .line 41
    .line 42
    invoke-virtual {v1, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    sget-object v3, Ljava/util/Collections;->EMPTY_SET:Ljava/util/Set;

    .line 47
    .line 48
    invoke-virtual {v0, v1, v3}, Lupa;->a(Ljava/lang/String;Ljava/util/Set;)Lycb;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    invoke-interface {v2, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    if-eqz v0, :cond_0

    .line 60
    .line 61
    const/4 p0, 0x0

    .line 62
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    goto :goto_1

    .line 67
    :cond_0
    invoke-static {v2}, Lxku;->aJ(Ljava/lang/Iterable;)Laccp;

    .line 68
    .line 69
    .line 70
    move-result-object v6

    .line 71
    new-instance v0, Luib;

    .line 72
    .line 73
    const/4 v5, 0x0

    .line 74
    move-object v1, p0

    .line 75
    move-object v3, p1

    .line 76
    move v4, p2

    .line 77
    invoke-direct/range {v0 .. v5}, Luib;-><init>(Luin;Ljava/util/List;Ljava/lang/String;ZI)V

    .line 78
    .line 79
    .line 80
    iget-object p0, v1, Luin;->g:Lyce;

    .line 81
    .line 82
    invoke-virtual {v6, v0, p0}, Laccp;->b(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    :goto_1
    return-object p0
.end method

.method public final e(Luld;Lukh;)Lycb;
    .locals 11

    .line 1
    new-instance v0, Luie;

    .line 2
    .line 3
    move-object v1, p2

    .line 4
    check-cast v1, Luiz;

    .line 5
    .line 6
    iget-object v10, v1, Luiz;->b:Ljava/lang/String;

    .line 7
    .line 8
    iget-object v3, v1, Luiz;->a:Ljava/lang/String;

    .line 9
    .line 10
    iget v8, v1, Luiz;->g:I

    .line 11
    .line 12
    iget v7, v1, Luiz;->f:I

    .line 13
    .line 14
    iget v6, v1, Luiz;->e:I

    .line 15
    .line 16
    iget v5, v1, Luiz;->d:I

    .line 17
    .line 18
    iget v4, v1, Luiz;->c:I

    .line 19
    .line 20
    move-object v1, p0

    .line 21
    move-object v2, p1

    .line 22
    move-object v9, p2

    .line 23
    invoke-direct/range {v0 .. v10}, Luie;-><init>(Luin;Luld;Ljava/lang/String;IIIIILukh;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    new-instance p0, Lycw;

    .line 27
    .line 28
    invoke-direct {p0, v0}, Lycw;-><init>(Lyag;)V

    .line 29
    .line 30
    .line 31
    iget-object p1, v1, Luin;->g:Lyce;

    .line 32
    .line 33
    invoke-interface {p1, p0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 34
    .line 35
    .line 36
    iget-object p2, v1, Luin;->n:Lucg;

    .line 37
    .line 38
    invoke-virtual {p2}, Lucg;->s()Z

    .line 39
    .line 40
    .line 41
    move-result p2

    .line 42
    if-nez p2, :cond_0

    .line 43
    .line 44
    new-instance p2, Lupc;

    .line 45
    .line 46
    const/4 v0, 0x1

    .line 47
    invoke-direct {p2, v1, v2, p0, v0}, Lupc;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 48
    .line 49
    .line 50
    sget v0, Lxzi;->d:I

    .line 51
    .line 52
    new-instance v0, Lxzg;

    .line 53
    .line 54
    const-class v1, Ljava/lang/Throwable;

    .line 55
    .line 56
    invoke-direct {v0, p0, v1, p2}, Lxzg;-><init>(Lycb;Ljava/lang/Class;Lyah;)V

    .line 57
    .line 58
    .line 59
    invoke-static {p1, v0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    invoke-interface {p0, v0, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 64
    .line 65
    .line 66
    move-object p0, v0

    .line 67
    :cond_0
    return-object p0
.end method

.method public final f(Ljava/lang/String;Lukc;)Lycb;
    .locals 6

    .line 1
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 2
    .line 3
    .line 4
    move-result-wide v4

    .line 5
    new-instance v0, Luig;

    .line 6
    .line 7
    move-object v1, p0

    .line 8
    move-object v2, p1

    .line 9
    move-object v3, p2

    .line 10
    invoke-direct/range {v0 .. v5}, Luig;-><init>(Luin;Ljava/lang/String;Lukc;J)V

    .line 11
    .line 12
    .line 13
    new-instance p0, Lycw;

    .line 14
    .line 15
    invoke-direct {p0, v0}, Lycw;-><init>(Lyag;)V

    .line 16
    .line 17
    .line 18
    iget-object p1, v1, Luin;->g:Lyce;

    .line 19
    .line 20
    invoke-interface {p1, p0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 21
    .line 22
    .line 23
    const/4 p2, 0x1

    .line 24
    new-array v0, p2, [Lycb;

    .line 25
    .line 26
    const/4 v3, 0x0

    .line 27
    aput-object p0, v0, v3

    .line 28
    .line 29
    new-instance v4, Laccp;

    .line 30
    .line 31
    invoke-static {v0}, Lwyx;->p([Ljava/lang/Object;)Lwyx;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    invoke-direct {v4, v3, v0}, Laccp;-><init>(ZLwyx;)V

    .line 36
    .line 37
    .line 38
    new-instance v0, Lsqh;

    .line 39
    .line 40
    const/4 v5, 0x6

    .line 41
    invoke-direct {v0, v1, v2, p0, v5}, Lsqh;-><init>(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;I)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {v4, v0, p1}, Laccp;->c(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    iget-object v4, v1, Luin;->n:Lucg;

    .line 49
    .line 50
    invoke-virtual {v4}, Lucg;->s()Z

    .line 51
    .line 52
    .line 53
    move-result v4

    .line 54
    if-nez v4, :cond_0

    .line 55
    .line 56
    new-array p2, p2, [Lycb;

    .line 57
    .line 58
    aput-object v0, p2, v3

    .line 59
    .line 60
    new-instance v0, Laccp;

    .line 61
    .line 62
    invoke-static {p2}, Lwyx;->p([Ljava/lang/Object;)Lwyx;

    .line 63
    .line 64
    .line 65
    move-result-object p2

    .line 66
    invoke-direct {v0, v3, p2}, Laccp;-><init>(ZLwyx;)V

    .line 67
    .line 68
    .line 69
    new-instance p2, Lsqh;

    .line 70
    .line 71
    const/4 v3, 0x7

    .line 72
    invoke-direct {p2, v1, p0, v2, v3}, Lsqh;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 73
    .line 74
    .line 75
    invoke-virtual {v0, p2, p1}, Laccp;->c(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    :cond_0
    return-object v0
.end method

.method public final g(Ljava/lang/String;Ljava/util/List;)Ljava/util/List;
    .locals 6

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Luin;->l:Lugt;

    .line 7
    .line 8
    iget-object v1, v1, Lugt;->b:Ljava/util/concurrent/locks/ReentrantLock;

    .line 9
    .line 10
    invoke-virtual {v1}, Ljava/util/concurrent/locks/ReentrantLock;->lock()V

    .line 11
    .line 12
    .line 13
    :try_start_0
    check-cast p2, Lwyx;

    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    invoke-virtual {p2, v1}, Lwyx;->E(I)Lxfp;

    .line 17
    .line 18
    .line 19
    move-result-object p2

    .line 20
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    if-eqz v1, :cond_2

    .line 25
    .line 26
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    check-cast v1, Luke;

    .line 31
    .line 32
    invoke-virtual {v1}, Luke;->a()I

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    const-string v3, "openPacks"

    .line 37
    .line 38
    invoke-virtual {p0, p1, v2, v3}, Luin;->a(Ljava/lang/String;ILjava/lang/String;)Luhz;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    if-eqz v2, :cond_1

    .line 43
    .line 44
    invoke-virtual {v1}, Luke;->b()Lukd;

    .line 45
    .line 46
    .line 47
    move-result-object v3

    .line 48
    check-cast v3, Luix;

    .line 49
    .line 50
    iget-object v3, v3, Luix;->b:Ljava/lang/String;

    .line 51
    .line 52
    move-object v4, v2

    .line 53
    check-cast v4, Lugq;

    .line 54
    .line 55
    iget-object v4, v4, Lugq;->c:Lwze;

    .line 56
    .line 57
    invoke-virtual {v4, v3}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 58
    .line 59
    .line 60
    move-result v5

    .line 61
    if-nez v5, :cond_0

    .line 62
    .line 63
    invoke-static {v3}, Lulo;->q(Ljava/lang/String;)Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object v3

    .line 67
    invoke-virtual {v4, v3}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 68
    .line 69
    .line 70
    move-result v3

    .line 71
    if-nez v3, :cond_0

    .line 72
    .line 73
    new-instance p1, Lujw;

    .line 74
    .line 75
    const-string p2, "The manifest does not contain "

    .line 76
    .line 77
    invoke-static {v1, p2}, Ldkc;->f(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object p2

    .line 81
    invoke-direct {p1, p2}, Lujw;-><init>(Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    throw p1

    .line 85
    :cond_0
    invoke-virtual {v1}, Luke;->b()Lukd;

    .line 86
    .line 87
    .line 88
    move-result-object v1

    .line 89
    invoke-virtual {v2, v1}, Luhz;->g(Lukd;)Lulo;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 94
    .line 95
    .line 96
    goto :goto_0

    .line 97
    :cond_1
    new-instance p1, Lujw;

    .line 98
    .line 99
    const-string p2, "A manifest could not be found for "

    .line 100
    .line 101
    invoke-static {v1, p2}, Ldkc;->f(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 102
    .line 103
    .line 104
    move-result-object p2

    .line 105
    invoke-direct {p1, p2}, Lujw;-><init>(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    throw p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 109
    :cond_2
    iget-object p0, p0, Luin;->l:Lugt;

    .line 110
    .line 111
    iget-object p0, p0, Lugt;->b:Ljava/util/concurrent/locks/ReentrantLock;

    .line 112
    .line 113
    invoke-virtual {p0}, Ljava/util/concurrent/locks/ReentrantLock;->unlock()V

    .line 114
    .line 115
    .line 116
    return-object v0

    .line 117
    :catchall_0
    move-exception p1

    .line 118
    iget-object p0, p0, Luin;->l:Lugt;

    .line 119
    .line 120
    iget-object p0, p0, Lugt;->b:Ljava/util/concurrent/locks/ReentrantLock;

    .line 121
    .line 122
    invoke-virtual {p0}, Ljava/util/concurrent/locks/ReentrantLock;->unlock()V

    .line 123
    .line 124
    .line 125
    throw p1
.end method

.method public final h(Ljava/lang/String;)V
    .locals 4

    .line 1
    iget-object v0, p0, Luin;->b:Lump;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-interface {v0, p1, v1}, Lump;->a(Ljava/lang/String;Z)Lumo;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    if-eqz v0, :cond_2

    .line 9
    .line 10
    iget-object v0, v0, Lumo;->a:Lwyx;

    .line 11
    .line 12
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-nez v1, :cond_1

    .line 17
    .line 18
    iget-object v1, p0, Luin;->f:Lunb;

    .line 19
    .line 20
    invoke-static {v0}, Luke;->c(Ljava/util/Collection;)Ljava/util/Set;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    iget-object v2, p0, Luin;->d:Luip;

    .line 25
    .line 26
    invoke-virtual {v2, p1}, Luip;->f(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    iget-object v2, v1, Lunb;->b:Ljava/lang/Object;

    .line 30
    .line 31
    monitor-enter v2

    .line 32
    :try_start_0
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 37
    .line 38
    .line 39
    move-result v3

    .line 40
    if-eqz v3, :cond_0

    .line 41
    .line 42
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    check-cast v3, Lukd;

    .line 47
    .line 48
    invoke-virtual {v1, v3}, Lunb;->u(Lukd;)V

    .line 49
    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_0
    monitor-exit v2

    .line 53
    goto :goto_2

    .line 54
    :goto_1
    monitor-exit v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 55
    throw p0

    .line 56
    :catchall_0
    move-exception p0

    .line 57
    goto :goto_1

    .line 58
    :cond_1
    :goto_2
    iget-object p0, p0, Luin;->b:Lump;

    .line 59
    .line 60
    :try_start_1
    move-object v0, p0

    .line 61
    check-cast v0, Lumu;

    .line 62
    .line 63
    iget-object v0, v0, Lumu;->a:Luly;

    .line 64
    .line 65
    invoke-interface {v0}, Luly;->getWritableDatabase()Landroid/database/sqlite/SQLiteDatabase;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    const-string v1, "selected_packs"

    .line 70
    .line 71
    const-string v2, "superpack_name=?"

    .line 72
    .line 73
    filled-new-array {p1}, [Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v3

    .line 77
    invoke-virtual {v0, v1, v2, v3}, Landroid/database/sqlite/SQLiteDatabase;->delete(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;)I
    :try_end_1
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_1 .. :try_end_1} :catch_0

    .line 78
    .line 79
    .line 80
    :cond_2
    return-void

    .line 81
    :catch_0
    move-exception v0

    .line 82
    check-cast p0, Lumu;

    .line 83
    .line 84
    iget-object p0, p0, Lumu;->a:Luly;

    .line 85
    .line 86
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    const-string v1, "SqliteSelectedPacks#remove, SQL delete failed, superpackName: "

    .line 91
    .line 92
    new-instance v2, Ljava/io/IOException;

    .line 93
    .line 94
    invoke-virtual {v1, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object p1

    .line 98
    invoke-direct {v2, p1, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 99
    .line 100
    .line 101
    invoke-interface {p0, v2}, Luly;->a(Ljava/io/IOException;)V

    .line 102
    .line 103
    .line 104
    throw v2
.end method

.method public final i()V
    .locals 2

    .line 1
    iget-object v0, p0, Luin;->p:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    iget-object p0, p0, Luin;->h:Luly;

    .line 11
    .line 12
    invoke-interface {p0}, Luly;->getReadableDatabase()Landroid/database/sqlite/SQLiteDatabase;

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final j(Ljava/lang/String;Luhx;)V
    .locals 1

    .line 1
    sget-object v0, Lujt;->a:Lxin;

    .line 2
    .line 3
    iget-object p0, p0, Luin;->d:Luip;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Luip;->d(Ljava/lang/String;Luhx;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final k(Ljava/lang/String;Ljava/util/List;)V
    .locals 0

    .line 1
    iget-object p0, p0, Luin;->d:Luip;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Luip;->a(Ljava/lang/String;)Luhs;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object p1, Luhs;->a:Luhs;

    .line 8
    .line 9
    if-eq p0, p1, :cond_0

    .line 10
    .line 11
    invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    if-eqz p1, :cond_0

    .line 20
    .line 21
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    check-cast p1, Lulo;

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    return-void
.end method
