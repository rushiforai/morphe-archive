.class public final synthetic Lquv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmgf;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lqva;Ljava/lang/String;I)V
    .locals 0

    .line 1
    iput p3, p0, Lquv;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lquv;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lquv;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Lqva;Lqur;I)V
    .locals 0

    .line 11
    iput p3, p0, Lquv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lquv;->b:Ljava/lang/Object;

    iput-object p2, p0, Lquv;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Lmgt;)Ljava/lang/Object;
    .locals 25

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const-string v1, "Get empty configurations."

    .line 4
    .line 5
    iget v2, v0, Lquv;->$cid:I

    .line 6
    .line 7
    if-eqz v2, :cond_b

    .line 8
    .line 9
    invoke-virtual/range {p1 .. p1}, Lmgt;->e()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    check-cast v2, Lmeh;

    .line 14
    .line 15
    const-string v3, "PhenotypeModule.handlePhenotypeConfigurationUpdates"

    .line 16
    .line 17
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    iget-object v3, v0, Lquv;->a:Ljava/lang/Object;

    .line 21
    .line 22
    iget-object v0, v0, Lquv;->b:Ljava/lang/Object;

    .line 23
    .line 24
    const-string v4, "handlePhenotypeConfigurationUpdates"

    .line 25
    .line 26
    const-string v5, "PhenotypeModule.java"

    .line 27
    .line 28
    const-string v6, "com/google/android/libraries/inputmethod/phenotype/PhenotypeModule"

    .line 29
    .line 30
    if-eqz v2, :cond_a

    .line 31
    .line 32
    :try_start_0
    iget-object v7, v2, Lmeh;->d:[Lmeg;

    .line 33
    .line 34
    if-eqz v7, :cond_a

    .line 35
    .line 36
    array-length v8, v7

    .line 37
    if-eqz v8, :cond_a

    .line 38
    .line 39
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 40
    .line 41
    .line 42
    move-result-wide v9

    .line 43
    const-string v1, "PhenotypeModule.handlePhenotypeConfigurationUpdatesInternal"

    .line 44
    .line 45
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 46
    .line 47
    .line 48
    :try_start_1
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 49
    .line 50
    .line 51
    move-result-wide v11

    .line 52
    sget-object v15, Lonp;->c:Lonp;

    .line 53
    .line 54
    iget-boolean v1, v2, Lmeh;->f:Z

    .line 55
    .line 56
    const/4 v13, 0x1

    .line 57
    xor-int/lit8 v16, v1, 0x1

    .line 58
    .line 59
    sget-object v1, Lomk;->a:Lomh;

    .line 60
    .line 61
    new-instance v13, Lomi;

    .line 62
    .line 63
    sget-object v14, Lomq;->a:Lomq;

    .line 64
    .line 65
    const/16 v18, 0x0

    .line 66
    .line 67
    const/16 v19, 0x0

    .line 68
    .line 69
    const/16 v17, 0x0

    .line 70
    .line 71
    invoke-direct/range {v13 .. v19}, Lomi;-><init>(Lomq;Lonp;ZZLjava/lang/String;Z)V

    .line 72
    .line 73
    .line 74
    sget-object v14, Lqvb;->a:Lomh;

    .line 75
    .line 76
    iget-object v15, v2, Lmeh;->c:Ljava/lang/String;

    .line 77
    .line 78
    invoke-virtual {v13, v14, v15}, Lomi;->h(Lomh;Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 79
    .line 80
    .line 81
    const/4 v14, 0x0

    .line 82
    const/4 v15, 0x0

    .line 83
    const/16 v20, 0x0

    .line 84
    .line 85
    :goto_0
    const-string v1, "handlePhenotypeConfigurationUpdatesInternal"

    .line 86
    .line 87
    move-object/from16 v17, v0

    .line 88
    .line 89
    if-ge v15, v8, :cond_9

    .line 90
    .line 91
    :try_start_2
    aget-object v0, v7, v15

    .line 92
    .line 93
    if-eqz v0, :cond_7

    .line 94
    .line 95
    move-object/from16 v18, v3

    .line 96
    .line 97
    iget-object v3, v0, Lmeg;->b:[Lmeo;

    .line 98
    .line 99
    move-object/from16 v19, v7

    .line 100
    .line 101
    array-length v7, v3

    .line 102
    move/from16 p1, v8

    .line 103
    .line 104
    const/4 v8, 0x0

    .line 105
    :goto_1
    if-ge v8, v7, :cond_5

    .line 106
    .line 107
    move/from16 v21, v7

    .line 108
    .line 109
    aget-object v7, v3, v8

    .line 110
    .line 111
    move/from16 v22, v8

    .line 112
    .line 113
    iget v8, v7, Lmeo;->g:I

    .line 114
    .line 115
    move-wide/from16 v23, v9

    .line 116
    .line 117
    const/4 v9, 0x1

    .line 118
    if-eq v8, v9, :cond_4

    .line 119
    .line 120
    const/4 v10, 0x2

    .line 121
    if-eq v8, v10, :cond_3

    .line 122
    .line 123
    const/4 v10, 0x3

    .line 124
    if-eq v8, v10, :cond_2

    .line 125
    .line 126
    const/4 v10, 0x4

    .line 127
    if-eq v8, v10, :cond_1

    .line 128
    .line 129
    const/4 v10, 0x5

    .line 130
    if-eq v8, v10, :cond_0

    .line 131
    .line 132
    sget-object v7, Lqva;->a:Lxhg;

    .line 133
    .line 134
    invoke-virtual {v7}, Lxgw;->c()Lxhu;

    .line 135
    .line 136
    .line 137
    move-result-object v7

    .line 138
    check-cast v7, Lxhd;

    .line 139
    .line 140
    const/16 v10, 0x212

    .line 141
    .line 142
    invoke-interface {v7, v6, v1, v10, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 143
    .line 144
    .line 145
    move-result-object v7

    .line 146
    check-cast v7, Lxhd;

    .line 147
    .line 148
    const-string v10, "Unhandled type: %s"

    .line 149
    .line 150
    invoke-interface {v7, v10, v8}, Lxhd;->u(Ljava/lang/String;I)V

    .line 151
    .line 152
    .line 153
    goto :goto_2

    .line 154
    :cond_0
    iget-object v8, v7, Lmeo;->a:Ljava/lang/String;

    .line 155
    .line 156
    invoke-virtual {v7}, Lmeo;->f()[B

    .line 157
    .line 158
    .line 159
    move-result-object v7

    .line 160
    invoke-virtual {v13, v8, v7}, Lomi;->f(Ljava/lang/String;[B)V

    .line 161
    .line 162
    .line 163
    goto :goto_2

    .line 164
    :cond_1
    iget-object v8, v7, Lmeo;->a:Ljava/lang/String;

    .line 165
    .line 166
    invoke-virtual {v7}, Lmeo;->c()Ljava/lang/String;

    .line 167
    .line 168
    .line 169
    move-result-object v7

    .line 170
    invoke-virtual {v13, v8, v7}, Lomi;->j(Ljava/lang/String;Ljava/lang/String;)V

    .line 171
    .line 172
    .line 173
    goto :goto_2

    .line 174
    :cond_2
    iget-object v8, v7, Lmeo;->a:Ljava/lang/String;

    .line 175
    .line 176
    invoke-virtual {v7}, Lmeo;->a()D

    .line 177
    .line 178
    .line 179
    move-result-wide v9

    .line 180
    invoke-virtual {v13, v8, v9, v10}, Lomi;->g(Ljava/lang/String;D)V

    .line 181
    .line 182
    .line 183
    goto :goto_2

    .line 184
    :cond_3
    iget-object v8, v7, Lmeo;->a:Ljava/lang/String;

    .line 185
    .line 186
    invoke-virtual {v7}, Lmeo;->e()Z

    .line 187
    .line 188
    .line 189
    move-result v7

    .line 190
    invoke-virtual {v13, v8, v7}, Lomi;->e(Ljava/lang/String;Z)V

    .line 191
    .line 192
    .line 193
    goto :goto_2

    .line 194
    :cond_4
    iget-object v8, v7, Lmeo;->a:Ljava/lang/String;

    .line 195
    .line 196
    invoke-virtual {v7}, Lmeo;->b()J

    .line 197
    .line 198
    .line 199
    move-result-wide v9

    .line 200
    invoke-virtual {v13, v8, v9, v10}, Lomi;->i(Ljava/lang/String;J)V

    .line 201
    .line 202
    .line 203
    :goto_2
    add-int/lit8 v8, v22, 0x1

    .line 204
    .line 205
    move/from16 v7, v21

    .line 206
    .line 207
    move-wide/from16 v9, v23

    .line 208
    .line 209
    goto :goto_1

    .line 210
    :cond_5
    move-wide/from16 v23, v9

    .line 211
    .line 212
    array-length v1, v3

    .line 213
    add-int/2addr v14, v1

    .line 214
    iget-object v0, v0, Lmeg;->c:[Ljava/lang/String;

    .line 215
    .line 216
    if-eqz v0, :cond_8

    .line 217
    .line 218
    array-length v1, v0

    .line 219
    const/4 v3, 0x0

    .line 220
    :goto_3
    if-ge v3, v1, :cond_6

    .line 221
    .line 222
    aget-object v7, v0, v3

    .line 223
    .line 224
    invoke-virtual {v13, v7}, Lomi;->d(Ljava/lang/String;)V

    .line 225
    .line 226
    .line 227
    add-int/lit8 v3, v3, 0x1

    .line 228
    .line 229
    goto :goto_3

    .line 230
    :cond_6
    array-length v0, v0

    .line 231
    move/from16 v3, v20

    .line 232
    .line 233
    add-int v20, v3, v0

    .line 234
    .line 235
    goto :goto_4

    .line 236
    :cond_7
    move-object/from16 v18, v3

    .line 237
    .line 238
    move-object/from16 v19, v7

    .line 239
    .line 240
    move/from16 p1, v8

    .line 241
    .line 242
    move-wide/from16 v23, v9

    .line 243
    .line 244
    :cond_8
    :goto_4
    add-int/lit8 v15, v15, 0x1

    .line 245
    .line 246
    move/from16 v8, p1

    .line 247
    .line 248
    move-object/from16 v0, v17

    .line 249
    .line 250
    move-object/from16 v3, v18

    .line 251
    .line 252
    move-object/from16 v7, v19

    .line 253
    .line 254
    move-wide/from16 v9, v23

    .line 255
    .line 256
    goto/16 :goto_0

    .line 257
    .line 258
    :cond_9
    move-object/from16 v18, v3

    .line 259
    .line 260
    move-wide/from16 v23, v9

    .line 261
    .line 262
    move/from16 v3, v20

    .line 263
    .line 264
    invoke-virtual {v13}, Lomi;->close()V

    .line 265
    .line 266
    .line 267
    move-object/from16 v0, v18

    .line 268
    .line 269
    check-cast v0, Lqur;

    .line 270
    .line 271
    invoke-virtual {v0, v2}, Lqur;->h(Lmeh;)V

    .line 272
    .line 273
    .line 274
    move-object/from16 v0, v18

    .line 275
    .line 276
    check-cast v0, Lqur;

    .line 277
    .line 278
    invoke-virtual {v0, v14}, Lqur;->c(I)V

    .line 279
    .line 280
    .line 281
    move-object/from16 v0, v18

    .line 282
    .line 283
    check-cast v0, Lqur;

    .line 284
    .line 285
    invoke-virtual {v0, v3}, Lqur;->b(I)V

    .line 286
    .line 287
    .line 288
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 289
    .line 290
    .line 291
    move-result-wide v7

    .line 292
    sget-object v0, Lqva;->a:Lxhg;

    .line 293
    .line 294
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 295
    .line 296
    .line 297
    move-result-object v0

    .line 298
    check-cast v0, Lxhd;

    .line 299
    .line 300
    const/16 v3, 0x224

    .line 301
    .line 302
    invoke-interface {v0, v6, v1, v3, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 303
    .line 304
    .line 305
    move-result-object v0

    .line 306
    check-cast v0, Lxhd;

    .line 307
    .line 308
    const-string v1, "Latency of updating configurations from phenotype (experiment v4): %s"

    .line 309
    .line 310
    sub-long/2addr v7, v11

    .line 311
    invoke-interface {v0, v1, v7, v8}, Lxhd;->v(Ljava/lang/String;J)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 312
    .line 313
    .line 314
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 315
    .line 316
    .line 317
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 318
    .line 319
    .line 320
    move-result-wide v0

    .line 321
    sub-long v0, v0, v23

    .line 322
    .line 323
    move-object/from16 v3, v17

    .line 324
    .line 325
    check-cast v3, Lqva;

    .line 326
    .line 327
    iget-object v3, v3, Lqva;->i:Lqhw;

    .line 328
    .line 329
    sget-object v7, Lomt;->j:Lomt;

    .line 330
    .line 331
    invoke-interface {v3, v7, v0, v1}, Lqhw;->p(Lqif;J)V

    .line 332
    .line 333
    .line 334
    sget-object v3, Lqva;->a:Lxhg;

    .line 335
    .line 336
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 337
    .line 338
    .line 339
    move-result-object v3

    .line 340
    check-cast v3, Lxhd;

    .line 341
    .line 342
    const/16 v7, 0x1ec

    .line 343
    .line 344
    invoke-interface {v3, v6, v4, v7, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 345
    .line 346
    .line 347
    move-result-object v3

    .line 348
    check-cast v3, Lxhd;

    .line 349
    .line 350
    const-string v4, "Latency of updating configurations from phenotype (ExperimentV4): %s"

    .line 351
    .line 352
    invoke-interface {v3, v4, v0, v1}, Lxhd;->v(Ljava/lang/String;J)V

    .line 353
    .line 354
    .line 355
    new-instance v0, Lmgy;

    .line 356
    .line 357
    invoke-direct {v0}, Lmgy;-><init>()V

    .line 358
    .line 359
    .line 360
    invoke-virtual {v0, v2}, Lmgy;->q(Ljava/lang/Object;)V

    .line 361
    .line 362
    .line 363
    goto :goto_5

    .line 364
    :catchall_0
    move-exception v0

    .line 365
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 366
    .line 367
    .line 368
    throw v0

    .line 369
    :cond_a
    move-object/from16 v18, v3

    .line 370
    .line 371
    sget-object v0, Lqva;->a:Lxhg;

    .line 372
    .line 373
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 374
    .line 375
    .line 376
    move-result-object v0

    .line 377
    check-cast v0, Lxhd;

    .line 378
    .line 379
    const/16 v3, 0x1e3

    .line 380
    .line 381
    invoke-interface {v0, v6, v4, v3, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 382
    .line 383
    .line 384
    move-result-object v0

    .line 385
    check-cast v0, Lxhd;

    .line 386
    .line 387
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 388
    .line 389
    .line 390
    move-object/from16 v3, v18

    .line 391
    .line 392
    check-cast v3, Lqur;

    .line 393
    .line 394
    invoke-virtual {v3, v2}, Lqur;->h(Lmeh;)V

    .line 395
    .line 396
    .line 397
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 398
    .line 399
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 400
    .line 401
    .line 402
    invoke-static {v0}, Lpjh;->br(Ljava/lang/Exception;)Lmgt;

    .line 403
    .line 404
    .line 405
    move-result-object v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 406
    :goto_5
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 407
    .line 408
    .line 409
    goto :goto_6

    .line 410
    :catchall_1
    move-exception v0

    .line 411
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 412
    .line 413
    .line 414
    throw v0

    .line 415
    :cond_b
    sget-object v1, Lmet;->a:Lrig;

    .line 416
    .line 417
    iget-object v1, v0, Lquv;->a:Ljava/lang/Object;

    .line 418
    .line 419
    new-instance v2, Lmfb;

    .line 420
    .line 421
    check-cast v1, Lqva;

    .line 422
    .line 423
    iget-object v3, v1, Lqva;->e:Landroid/content/Context;

    .line 424
    .line 425
    invoke-direct {v2, v3}, Lmfb;-><init>(Landroid/content/Context;)V

    .line 426
    .line 427
    .line 428
    iget-object v1, v1, Lqva;->f:Ljava/lang/String;

    .line 429
    .line 430
    iget-object v0, v0, Lquv;->b:Ljava/lang/Object;

    .line 431
    .line 432
    const-string v3, ""

    .line 433
    .line 434
    check-cast v0, Ljava/lang/String;

    .line 435
    .line 436
    invoke-virtual {v2, v1, v3, v0}, Lmfb;->c(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lmgt;

    .line 437
    .line 438
    .line 439
    move-result-object v0

    .line 440
    :goto_6
    return-object v0
.end method
