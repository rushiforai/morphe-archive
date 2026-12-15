.class public final Landroidx/work/impl/workers/ConstraintTrackingWorker;
.super Landroidx/work/CoroutineWorker;
.source "PG"


# instance fields
.field private final d:Landroidx/work/WorkerParameters;


# direct methods
.method public constructor <init>(Landroid/content/Context;Landroidx/work/WorkerParameters;)V
    .locals 1

    .line 1
    const-string v0, "appContext"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "workerParameters"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0, p1, p2}, Landroidx/work/CoroutineWorker;-><init>(Landroid/content/Context;Landroidx/work/WorkerParameters;)V

    .line 12
    .line 13
    .line 14
    iput-object p2, p0, Landroidx/work/impl/workers/ConstraintTrackingWorker;->d:Landroidx/work/WorkerParameters;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final c(Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    invoke-virtual {p0}, Lcvx;->h()Ljava/util/concurrent/Executor;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Lacyo;->aN(Ljava/util/concurrent/Executor;)Ladcf;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    new-instance v1, Laha;

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    const/16 v3, 0xd

    .line 13
    .line 14
    invoke-direct {v1, p0, v2, v3}, Laha;-><init>(Landroidx/work/impl/workers/ConstraintTrackingWorker;Lacvx;I)V

    .line 15
    .line 16
    .line 17
    invoke-static {v0, v1, p1}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0
.end method

.method public final k(Lacvx;)Ljava/lang/Object;
    .locals 16

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    instance-of v2, v0, Ldcu;

    .line 6
    .line 7
    if-eqz v2, :cond_0

    .line 8
    .line 9
    move-object v2, v0

    .line 10
    check-cast v2, Ldcu;

    .line 11
    .line 12
    iget v3, v2, Ldcu;->d:I

    .line 13
    .line 14
    const/high16 v4, -0x80000000

    .line 15
    .line 16
    and-int v5, v3, v4

    .line 17
    .line 18
    if-eqz v5, :cond_0

    .line 19
    .line 20
    sub-int/2addr v3, v4

    .line 21
    iput v3, v2, Ldcu;->d:I

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    new-instance v2, Ldcu;

    .line 25
    .line 26
    invoke-direct {v2, v1, v0}, Ldcu;-><init>(Landroidx/work/impl/workers/ConstraintTrackingWorker;Lacvx;)V

    .line 27
    .line 28
    .line 29
    :goto_0
    move-object v7, v2

    .line 30
    iget-object v0, v7, Ldcu;->b:Ljava/lang/Object;

    .line 31
    .line 32
    sget-object v8, Lacwf;->a:Lacwf;

    .line 33
    .line 34
    iget v2, v7, Ldcu;->d:I

    .line 35
    .line 36
    const/4 v9, 0x1

    .line 37
    if-eqz v2, :cond_2

    .line 38
    .line 39
    if-ne v2, v9, :cond_1

    .line 40
    .line 41
    iget-object v2, v7, Ldcu;->a:Ljava/lang/Object;

    .line 42
    .line 43
    :try_start_0
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_0

    .line 44
    .line 45
    .line 46
    goto/16 :goto_2

    .line 47
    .line 48
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 49
    .line 50
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 51
    .line 52
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    throw v0

    .line 56
    :cond_2
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {v1}, Lcvx;->f()Lcvl;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    const-string v2, "androidx.work.impl.workers.ConstraintTrackingWorker.ARGUMENT_CLASS_NAME"

    .line 64
    .line 65
    invoke-virtual {v0, v2}, Lcvl;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    if-eqz v0, :cond_e

    .line 70
    .line 71
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 72
    .line 73
    .line 74
    move-result v2

    .line 75
    if-eqz v2, :cond_e

    .line 76
    .line 77
    iget-object v2, v1, Lcvx;->a:Landroid/content/Context;

    .line 78
    .line 79
    invoke-static {v2}, Lcyd;->d(Landroid/content/Context;)Lcyd;

    .line 80
    .line 81
    .line 82
    move-result-object v2

    .line 83
    iget-object v3, v2, Lcyd;->d:Landroidx/work/impl/WorkDatabase;

    .line 84
    .line 85
    invoke-virtual {v3}, Landroidx/work/impl/WorkDatabase;->E()Ldbh;

    .line 86
    .line 87
    .line 88
    move-result-object v3

    .line 89
    invoke-virtual {v1}, Lcvx;->g()Ljava/util/UUID;

    .line 90
    .line 91
    .line 92
    move-result-object v4

    .line 93
    invoke-virtual {v4}, Ljava/util/UUID;->toString()Ljava/lang/String;

    .line 94
    .line 95
    .line 96
    move-result-object v4

    .line 97
    const-string v5, "toString(...)"

    .line 98
    .line 99
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    invoke-interface {v3, v4}, Ldbh;->c(Ljava/lang/String;)Ldbg;

    .line 103
    .line 104
    .line 105
    move-result-object v4

    .line 106
    if-nez v4, :cond_3

    .line 107
    .line 108
    new-instance v8, Lcvu;

    .line 109
    .line 110
    invoke-direct {v8}, Lcvu;-><init>()V

    .line 111
    .line 112
    .line 113
    return-object v8

    .line 114
    :cond_3
    iget-object v3, v2, Lcyd;->j:Lvet;

    .line 115
    .line 116
    new-instance v5, Llut;

    .line 117
    .line 118
    invoke-direct {v5, v3}, Llut;-><init>(Lvet;)V

    .line 119
    .line 120
    .line 121
    iget-object v3, v5, Llut;->a:Ljava/lang/Object;

    .line 122
    .line 123
    new-instance v10, Ljava/util/ArrayList;

    .line 124
    .line 125
    invoke-direct {v10}, Ljava/util/ArrayList;-><init>()V

    .line 126
    .line 127
    .line 128
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 129
    .line 130
    .line 131
    move-result-object v3

    .line 132
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 133
    .line 134
    .line 135
    move-result v6

    .line 136
    if-eqz v6, :cond_5

    .line 137
    .line 138
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    move-result-object v6

    .line 142
    move-object v11, v6

    .line 143
    check-cast v11, Lczo;

    .line 144
    .line 145
    invoke-interface {v11, v4}, Lczo;->c(Ldbg;)Z

    .line 146
    .line 147
    .line 148
    move-result v11

    .line 149
    if-eqz v11, :cond_4

    .line 150
    .line 151
    invoke-interface {v10, v6}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 152
    .line 153
    .line 154
    :cond_4
    goto :goto_1

    .line 155
    :cond_5
    invoke-interface {v10}, Ljava/util/Collection;->isEmpty()Z

    .line 156
    .line 157
    .line 158
    move-result v3

    .line 159
    if-nez v3, :cond_6

    .line 160
    .line 161
    invoke-static {}, Lcvy;->b()V

    .line 162
    .line 163
    .line 164
    sget-object v3, Lczj;->a:Ljava/lang/String;

    .line 165
    .line 166
    new-instance v14, Lcsk;

    .line 167
    .line 168
    const/16 v3, 0x8

    .line 169
    .line 170
    invoke-direct {v14, v3}, Lcsk;-><init>(I)V

    .line 171
    .line 172
    .line 173
    const/16 v15, 0x1f

    .line 174
    .line 175
    const/4 v11, 0x0

    .line 176
    const/4 v12, 0x0

    .line 177
    const/4 v13, 0x0

    .line 178
    invoke-static/range {v10 .. v15}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 179
    .line 180
    .line 181
    :cond_6
    invoke-interface {v10}, Ljava/util/List;->isEmpty()Z

    .line 182
    .line 183
    .line 184
    move-result v3

    .line 185
    if-nez v3, :cond_7

    .line 186
    .line 187
    sget-object v0, Ldcy;->a:Ljava/lang/String;

    .line 188
    .line 189
    invoke-static {}, Lcvy;->b()V

    .line 190
    .line 191
    .line 192
    new-instance v8, Lcvv;

    .line 193
    .line 194
    invoke-direct {v8}, Lcvv;-><init>()V

    .line 195
    .line 196
    .line 197
    return-object v8

    .line 198
    :cond_7
    sget-object v3, Ldcy;->a:Ljava/lang/String;

    .line 199
    .line 200
    invoke-static {}, Lcvy;->b()V

    .line 201
    .line 202
    .line 203
    :try_start_1
    iget-object v3, v1, Lcvx;->b:Landroidx/work/WorkerParameters;

    .line 204
    .line 205
    iget-object v3, v3, Landroidx/work/WorkerParameters;->f:Lcwl;

    .line 206
    .line 207
    iget-object v6, v1, Lcvx;->a:Landroid/content/Context;

    .line 208
    .line 209
    const-string v10, "getApplicationContext(...)"

    .line 210
    .line 211
    invoke-static {v6, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 212
    .line 213
    .line 214
    iget-object v10, v1, Landroidx/work/impl/workers/ConstraintTrackingWorker;->d:Landroidx/work/WorkerParameters;

    .line 215
    .line 216
    invoke-virtual {v3, v6, v0, v10}, Lcwl;->b(Landroid/content/Context;Ljava/lang/String;Landroidx/work/WorkerParameters;)Lcvx;

    .line 217
    .line 218
    .line 219
    move-result-object v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 220
    iget-object v0, v1, Landroidx/work/impl/workers/ConstraintTrackingWorker;->d:Landroidx/work/WorkerParameters;

    .line 221
    .line 222
    iget-object v0, v0, Landroidx/work/WorkerParameters;->h:Lvet;

    .line 223
    .line 224
    iget-object v0, v0, Lvet;->c:Ljava/lang/Object;

    .line 225
    .line 226
    const-string v3, "getMainThreadExecutor(...)"

    .line 227
    .line 228
    invoke-static {v0, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 229
    .line 230
    .line 231
    :try_start_2
    invoke-static {v0}, Lacyo;->aN(Ljava/util/concurrent/Executor;)Ladcf;

    .line 232
    .line 233
    .line 234
    move-result-object v10

    .line 235
    new-instance v0, Ldcs;

    .line 236
    .line 237
    move-object v3, v5

    .line 238
    const/4 v5, 0x0

    .line 239
    const/4 v6, 0x2

    .line 240
    invoke-direct/range {v0 .. v6}, Ldcs;-><init>(Landroidx/work/impl/workers/ConstraintTrackingWorker;Lcvx;Llut;Ldbg;Lacvx;I)V

    .line 241
    .line 242
    .line 243
    iput-object v2, v7, Ldcu;->a:Ljava/lang/Object;

    .line 244
    .line 245
    iput v9, v7, Ldcu;->d:I

    .line 246
    .line 247
    invoke-static {v10, v0, v7}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 248
    .line 249
    .line 250
    move-result-object v0

    .line 251
    if-eq v0, v8, :cond_f

    .line 252
    .line 253
    :goto_2
    move-object v8, v0

    .line 254
    check-cast v8, Lbou;
    :try_end_2
    .catch Ljava/util/concurrent/CancellationException; {:try_start_2 .. :try_end_2} :catch_0

    .line 255
    .line 256
    goto :goto_4

    .line 257
    :catch_0
    move-exception v0

    .line 258
    invoke-virtual/range {p0 .. p0}, Lcvx;->j()Z

    .line 259
    .line 260
    .line 261
    move-result v1

    .line 262
    if-nez v1, :cond_8

    .line 263
    .line 264
    instance-of v1, v0, Ldcq;

    .line 265
    .line 266
    if-eqz v1, :cond_b

    .line 267
    .line 268
    :cond_8
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 269
    .line 270
    const/16 v3, 0x1f

    .line 271
    .line 272
    if-ge v1, v3, :cond_9

    .line 273
    .line 274
    const/16 v1, -0x200

    .line 275
    .line 276
    goto :goto_3

    .line 277
    :cond_9
    invoke-virtual/range {p0 .. p0}, Lcvx;->j()Z

    .line 278
    .line 279
    .line 280
    move-result v1

    .line 281
    if-eqz v1, :cond_a

    .line 282
    .line 283
    invoke-virtual/range {p0 .. p0}, Lcvx;->e()I

    .line 284
    .line 285
    .line 286
    move-result v1

    .line 287
    goto :goto_3

    .line 288
    :cond_a
    instance-of v1, v0, Ldcq;

    .line 289
    .line 290
    if-eqz v1, :cond_d

    .line 291
    .line 292
    move-object v1, v0

    .line 293
    check-cast v1, Ldcq;

    .line 294
    .line 295
    iget v1, v1, Ldcq;->a:I

    .line 296
    .line 297
    :goto_3
    check-cast v2, Lcvx;

    .line 298
    .line 299
    invoke-virtual {v2, v1}, Lcvx;->i(I)V

    .line 300
    .line 301
    .line 302
    :cond_b
    instance-of v1, v0, Ldcq;

    .line 303
    .line 304
    if-eqz v1, :cond_c

    .line 305
    .line 306
    new-instance v8, Lcvv;

    .line 307
    .line 308
    invoke-direct {v8}, Lcvv;-><init>()V

    .line 309
    .line 310
    .line 311
    goto :goto_4

    .line 312
    :cond_c
    throw v0

    .line 313
    :cond_d
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 314
    .line 315
    const-string v1, "Unreachable"

    .line 316
    .line 317
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 318
    .line 319
    .line 320
    throw v0

    .line 321
    :catchall_0
    invoke-static {}, Lcvy;->b()V

    .line 322
    .line 323
    .line 324
    iget-object v0, v2, Lcyd;->c:Lcvf;

    .line 325
    .line 326
    iget-object v0, v0, Lcvf;->h:Lbmr;

    .line 327
    .line 328
    new-instance v8, Lcvu;

    .line 329
    .line 330
    invoke-direct {v8}, Lcvu;-><init>()V

    .line 331
    .line 332
    .line 333
    goto :goto_4

    .line 334
    :cond_e
    sget-object v0, Ldcy;->a:Ljava/lang/String;

    .line 335
    .line 336
    invoke-static {}, Lcvy;->b()V

    .line 337
    .line 338
    .line 339
    const-string v1, "No worker to delegate to."

    .line 340
    .line 341
    invoke-static {v0, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 342
    .line 343
    .line 344
    new-instance v8, Lcvu;

    .line 345
    .line 346
    invoke-direct {v8}, Lcvu;-><init>()V

    .line 347
    .line 348
    .line 349
    :cond_f
    :goto_4
    return-object v8
.end method

.method public final l(Lcvx;Llut;Ldbg;Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    instance-of v0, p4, Ldcr;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p4

    .line 6
    check-cast v0, Ldcr;

    .line 7
    .line 8
    iget v1, v0, Ldcr;->c:I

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
    iput v1, v0, Ldcr;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ldcr;

    .line 21
    .line 22
    invoke-direct {v0, p0, p4}, Ldcr;-><init>(Landroidx/work/impl/workers/ConstraintTrackingWorker;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p0, v0, Ldcr;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object p4, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v1, v0, Ldcr;->c:I

    .line 30
    .line 31
    const/4 v2, 0x1

    .line 32
    if-eqz v1, :cond_2

    .line 33
    .line 34
    if-ne v1, v2, :cond_1

    .line 35
    .line 36
    invoke-static {p0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 41
    .line 42
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 43
    .line 44
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    throw p0

    .line 48
    :cond_2
    invoke-static {p0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    new-instance p0, Ldct;

    .line 52
    .line 53
    const/4 v1, 0x0

    .line 54
    invoke-direct {p0, p1, p2, p3, v1}, Ldct;-><init>(Lcvx;Llut;Ldbg;Lacvx;)V

    .line 55
    .line 56
    .line 57
    iput v2, v0, Ldcr;->c:I

    .line 58
    .line 59
    invoke-static {p0, v0}, Ladcl;->f(Lacxw;Lacvx;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    if-eq p0, p4, :cond_3

    .line 64
    .line 65
    :goto_1
    const-string p1, "coroutineScope(...)"

    .line 66
    .line 67
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    move-object p4, p0

    .line 71
    :cond_3
    return-object p4
.end method
