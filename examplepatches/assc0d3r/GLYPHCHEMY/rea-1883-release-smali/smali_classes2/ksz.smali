.class public final Lksz;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final b:Lxhg;


# instance fields
.field public final a:Ljava/util/ArrayList;

.field private final c:Lktf;

.field private final d:Lksu;

.field private final e:Lqhw;

.field private f:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/voiceime/backend/ondevice/SodaRecognizerCallback"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lksz;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lktf;Lksu;Lqhw;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput-boolean v0, p0, Lksz;->f:Z

    .line 6
    .line 7
    iput-object p1, p0, Lksz;->c:Lktf;

    .line 8
    .line 9
    iput-object p2, p0, Lksz;->d:Lksu;

    .line 10
    .line 11
    new-instance p1, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object p1, p0, Lksz;->a:Ljava/util/ArrayList;

    .line 17
    .line 18
    iput-object p3, p0, Lksz;->e:Lqhw;

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final a(Lablc;)V
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget v2, v1, Lablc;->b:I

    .line 6
    .line 7
    const/4 v3, 0x2

    .line 8
    and-int/2addr v2, v3

    .line 9
    const-string v4, "handleSodaEvent"

    .line 10
    .line 11
    const-string v5, "com/google/android/apps/inputmethod/libs/voiceime/backend/ondevice/SodaRecognizerCallback"

    .line 12
    .line 13
    const-wide/16 v6, -0x1

    .line 14
    .line 15
    const/4 v10, 0x1

    .line 16
    const-string v11, "SodaRecognizerCallback.java"

    .line 17
    .line 18
    if-eqz v2, :cond_15

    .line 19
    .line 20
    iget-object v2, v1, Lablc;->d:Lablb;

    .line 21
    .line 22
    if-nez v2, :cond_0

    .line 23
    .line 24
    sget-object v2, Lablb;->a:Lablb;

    .line 25
    .line 26
    :cond_0
    iget v2, v2, Lablb;->b:I

    .line 27
    .line 28
    const/4 v12, 0x0

    .line 29
    if-ne v2, v10, :cond_1

    .line 30
    .line 31
    move v2, v10

    .line 32
    goto :goto_0

    .line 33
    :cond_1
    move v2, v12

    .line 34
    :goto_0
    if-eqz v2, :cond_4

    .line 35
    .line 36
    iget-object v13, v1, Lablc;->d:Lablb;

    .line 37
    .line 38
    if-nez v13, :cond_2

    .line 39
    .line 40
    sget-object v13, Lablb;->a:Lablb;

    .line 41
    .line 42
    :cond_2
    iget v14, v13, Lablb;->b:I

    .line 43
    .line 44
    if-ne v14, v10, :cond_3

    .line 45
    .line 46
    iget-object v13, v13, Lablb;->c:Ljava/lang/Object;

    .line 47
    .line 48
    check-cast v13, Labkt;

    .line 49
    .line 50
    goto :goto_1

    .line 51
    :cond_3
    sget-object v13, Labkt;->a:Labkt;

    .line 52
    .line 53
    :goto_1
    iget-object v13, v13, Labkt;->c:Laaxu;

    .line 54
    .line 55
    goto :goto_3

    .line 56
    :cond_4
    iget-object v13, v1, Lablc;->d:Lablb;

    .line 57
    .line 58
    if-nez v13, :cond_5

    .line 59
    .line 60
    sget-object v13, Lablb;->a:Lablb;

    .line 61
    .line 62
    :cond_5
    iget v14, v13, Lablb;->b:I

    .line 63
    .line 64
    if-ne v14, v3, :cond_6

    .line 65
    .line 66
    iget-object v13, v13, Lablb;->c:Ljava/lang/Object;

    .line 67
    .line 68
    check-cast v13, Labky;

    .line 69
    .line 70
    goto :goto_2

    .line 71
    :cond_6
    sget-object v13, Labky;->a:Labky;

    .line 72
    .line 73
    :goto_2
    iget-object v13, v13, Labky;->b:Laaxu;

    .line 74
    .line 75
    :goto_3
    invoke-interface {v13}, Ljava/util/List;->isEmpty()Z

    .line 76
    .line 77
    .line 78
    move-result v14

    .line 79
    if-nez v14, :cond_13

    .line 80
    .line 81
    invoke-interface {v13, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v14

    .line 85
    check-cast v14, Ljava/lang/String;

    .line 86
    .line 87
    invoke-virtual {v14}, Ljava/lang/String;->isEmpty()Z

    .line 88
    .line 89
    .line 90
    move-result v14

    .line 91
    if-nez v14, :cond_13

    .line 92
    .line 93
    if-eqz v2, :cond_7

    .line 94
    .line 95
    iget-object v14, v0, Lksz;->e:Lqhw;

    .line 96
    .line 97
    sget-object v15, Lsmt;->G:Lsmt;

    .line 98
    .line 99
    const-wide/16 v16, 0x0

    .line 100
    .line 101
    new-array v8, v10, [Ljava/lang/Object;

    .line 102
    .line 103
    sget-object v9, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 104
    .line 105
    aput-object v9, v8, v12

    .line 106
    .line 107
    invoke-interface {v14, v15, v8}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 108
    .line 109
    .line 110
    iput-boolean v10, v0, Lksz;->f:Z

    .line 111
    .line 112
    goto :goto_4

    .line 113
    :cond_7
    const-wide/16 v16, 0x0

    .line 114
    .line 115
    iput-boolean v12, v0, Lksz;->f:Z

    .line 116
    .line 117
    :goto_4
    sget-object v8, Labhx;->a:Labhx;

    .line 118
    .line 119
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 120
    .line 121
    .line 122
    move-result-object v8

    .line 123
    if-eqz v2, :cond_a

    .line 124
    .line 125
    new-instance v9, Ljava/util/ArrayList;

    .line 126
    .line 127
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    .line 128
    .line 129
    .line 130
    invoke-interface {v13}, Ljava/util/List;->isEmpty()Z

    .line 131
    .line 132
    .line 133
    move-result v14

    .line 134
    if-nez v14, :cond_8

    .line 135
    .line 136
    invoke-interface {v13, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object v12

    .line 140
    check-cast v12, Ljava/lang/String;

    .line 141
    .line 142
    goto :goto_5

    .line 143
    :cond_8
    const-string v12, ""

    .line 144
    .line 145
    :goto_5
    invoke-virtual {v12}, Ljava/lang/String;->isEmpty()Z

    .line 146
    .line 147
    .line 148
    move-result v13

    .line 149
    if-nez v13, :cond_9

    .line 150
    .line 151
    sget-object v13, Labib;->a:Labib;

    .line 152
    .line 153
    invoke-virtual {v13}, Laaxe;->n()Laawz;

    .line 154
    .line 155
    .line 156
    move-result-object v13

    .line 157
    invoke-virtual {v13}, Laawz;->O()V

    .line 158
    .line 159
    .line 160
    iget-object v14, v13, Laawz;->b:Laaxe;

    .line 161
    .line 162
    check-cast v14, Labib;

    .line 163
    .line 164
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 165
    .line 166
    .line 167
    iget v15, v14, Labib;->b:I

    .line 168
    .line 169
    or-int/2addr v15, v10

    .line 170
    iput v15, v14, Labib;->b:I

    .line 171
    .line 172
    iput-object v12, v14, Labib;->c:Ljava/lang/String;

    .line 173
    .line 174
    invoke-virtual {v13}, Laawz;->O()V

    .line 175
    .line 176
    .line 177
    iget-object v12, v13, Laawz;->b:Laaxe;

    .line 178
    .line 179
    check-cast v12, Labib;

    .line 180
    .line 181
    iget v14, v12, Labib;->b:I

    .line 182
    .line 183
    or-int/2addr v14, v3

    .line 184
    iput v14, v12, Labib;->b:I

    .line 185
    .line 186
    iput-boolean v10, v12, Labib;->d:Z

    .line 187
    .line 188
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 189
    .line 190
    .line 191
    move-result-object v12

    .line 192
    check-cast v12, Labib;

    .line 193
    .line 194
    invoke-interface {v9, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 195
    .line 196
    .line 197
    :cond_9
    invoke-virtual {v8, v9}, Laawz;->cK(Ljava/lang/Iterable;)V

    .line 198
    .line 199
    .line 200
    move/from16 v18, v3

    .line 201
    .line 202
    goto :goto_8

    .line 203
    :cond_a
    new-instance v9, Ljava/util/ArrayList;

    .line 204
    .line 205
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    .line 206
    .line 207
    .line 208
    invoke-interface {v13}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 209
    .line 210
    .line 211
    move-result-object v13

    .line 212
    :goto_6
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    .line 213
    .line 214
    .line 215
    move-result v14

    .line 216
    if-eqz v14, :cond_c

    .line 217
    .line 218
    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 219
    .line 220
    .line 221
    move-result-object v14

    .line 222
    check-cast v14, Ljava/lang/String;

    .line 223
    .line 224
    invoke-virtual {v14}, Ljava/lang/String;->isEmpty()Z

    .line 225
    .line 226
    .line 227
    move-result v15

    .line 228
    if-nez v15, :cond_b

    .line 229
    .line 230
    sget-object v15, Labib;->a:Labib;

    .line 231
    .line 232
    invoke-virtual {v15}, Laaxe;->n()Laawz;

    .line 233
    .line 234
    .line 235
    move-result-object v15

    .line 236
    invoke-virtual {v15}, Laawz;->O()V

    .line 237
    .line 238
    .line 239
    move/from16 v18, v3

    .line 240
    .line 241
    iget-object v3, v15, Laawz;->b:Laaxe;

    .line 242
    .line 243
    check-cast v3, Labib;

    .line 244
    .line 245
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 246
    .line 247
    .line 248
    move/from16 v19, v10

    .line 249
    .line 250
    iget v10, v3, Labib;->b:I

    .line 251
    .line 252
    or-int/lit8 v10, v10, 0x1

    .line 253
    .line 254
    iput v10, v3, Labib;->b:I

    .line 255
    .line 256
    iput-object v14, v3, Labib;->c:Ljava/lang/String;

    .line 257
    .line 258
    invoke-virtual {v15}, Laawz;->O()V

    .line 259
    .line 260
    .line 261
    iget-object v3, v15, Laawz;->b:Laaxe;

    .line 262
    .line 263
    check-cast v3, Labib;

    .line 264
    .line 265
    iget v10, v3, Labib;->b:I

    .line 266
    .line 267
    or-int/lit8 v10, v10, 0x2

    .line 268
    .line 269
    iput v10, v3, Labib;->b:I

    .line 270
    .line 271
    iput-boolean v12, v3, Labib;->d:Z

    .line 272
    .line 273
    invoke-virtual {v15}, Laawz;->J()Laaxe;

    .line 274
    .line 275
    .line 276
    move-result-object v3

    .line 277
    check-cast v3, Labib;

    .line 278
    .line 279
    invoke-interface {v9, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 280
    .line 281
    .line 282
    goto :goto_7

    .line 283
    :cond_b
    move/from16 v18, v3

    .line 284
    .line 285
    move/from16 v19, v10

    .line 286
    .line 287
    :goto_7
    move/from16 v3, v18

    .line 288
    .line 289
    move/from16 v10, v19

    .line 290
    .line 291
    goto :goto_6

    .line 292
    :cond_c
    move/from16 v18, v3

    .line 293
    .line 294
    invoke-virtual {v8, v9}, Laawz;->cK(Ljava/lang/Iterable;)V

    .line 295
    .line 296
    .line 297
    :goto_8
    iget-object v3, v8, Laawz;->b:Laaxe;

    .line 298
    .line 299
    check-cast v3, Labhx;

    .line 300
    .line 301
    iget-object v3, v3, Labhx;->b:Laaxu;

    .line 302
    .line 303
    invoke-interface {v3}, Laaxu;->size()I

    .line 304
    .line 305
    .line 306
    move-result v3

    .line 307
    if-nez v3, :cond_d

    .line 308
    .line 309
    if-eqz v2, :cond_22

    .line 310
    .line 311
    iget-object v0, v0, Lksz;->d:Lksu;

    .line 312
    .line 313
    invoke-virtual {v0}, Lksu;->b()V

    .line 314
    .line 315
    .line 316
    return-void

    .line 317
    :cond_d
    iget-object v3, v0, Lksz;->c:Lktf;

    .line 318
    .line 319
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 320
    .line 321
    .line 322
    move-result-object v8

    .line 323
    check-cast v8, Labhx;

    .line 324
    .line 325
    invoke-interface {v3, v8}, Lktf;->k(Labhx;)V

    .line 326
    .line 327
    .line 328
    iget-object v3, v0, Lksz;->d:Lksu;

    .line 329
    .line 330
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 331
    .line 332
    .line 333
    move-result-wide v8

    .line 334
    iget-wide v12, v3, Lksu;->a:J

    .line 335
    .line 336
    cmp-long v10, v12, v16

    .line 337
    .line 338
    if-lez v10, :cond_f

    .line 339
    .line 340
    iget-wide v12, v3, Lksu;->e:J

    .line 341
    .line 342
    cmp-long v10, v12, v16

    .line 343
    .line 344
    if-gez v10, :cond_f

    .line 345
    .line 346
    iget-wide v12, v3, Lksu;->a:J

    .line 347
    .line 348
    sub-long v12, v8, v12

    .line 349
    .line 350
    iput-wide v12, v3, Lksu;->e:J

    .line 351
    .line 352
    sget-object v10, Lkrh;->o:Lkrh;

    .line 353
    .line 354
    sget-object v12, Lkrh;->c:Lkrh;

    .line 355
    .line 356
    iget-wide v13, v3, Lksu;->e:J

    .line 357
    .line 358
    invoke-virtual {v3, v10, v12, v13, v14}, Lksu;->a(Lkrh;Lkrh;J)V

    .line 359
    .line 360
    .line 361
    iget-wide v12, v3, Lksu;->b:J

    .line 362
    .line 363
    cmp-long v10, v12, v16

    .line 364
    .line 365
    if-lez v10, :cond_e

    .line 366
    .line 367
    iget-wide v12, v3, Lksu;->g:J

    .line 368
    .line 369
    cmp-long v10, v12, v16

    .line 370
    .line 371
    if-gez v10, :cond_e

    .line 372
    .line 373
    iget-wide v12, v3, Lksu;->b:J

    .line 374
    .line 375
    sub-long v12, v8, v12

    .line 376
    .line 377
    iput-wide v12, v3, Lksu;->g:J

    .line 378
    .line 379
    sget-object v10, Lkrh;->p:Lkrh;

    .line 380
    .line 381
    sget-object v12, Lkrh;->d:Lkrh;

    .line 382
    .line 383
    iget-wide v13, v3, Lksu;->g:J

    .line 384
    .line 385
    invoke-virtual {v3, v10, v12, v13, v14}, Lksu;->a(Lkrh;Lkrh;J)V

    .line 386
    .line 387
    .line 388
    :cond_e
    iget-wide v12, v3, Lksu;->c:J

    .line 389
    .line 390
    cmp-long v10, v12, v16

    .line 391
    .line 392
    if-lez v10, :cond_f

    .line 393
    .line 394
    iget-wide v12, v3, Lksu;->j:J

    .line 395
    .line 396
    cmp-long v10, v12, v16

    .line 397
    .line 398
    if-gez v10, :cond_f

    .line 399
    .line 400
    iget-wide v12, v3, Lksu;->c:J

    .line 401
    .line 402
    sub-long v12, v8, v12

    .line 403
    .line 404
    iput-wide v12, v3, Lksu;->j:J

    .line 405
    .line 406
    sget-object v10, Lkrh;->q:Lkrh;

    .line 407
    .line 408
    sget-object v12, Lkrh;->g:Lkrh;

    .line 409
    .line 410
    iget-wide v13, v3, Lksu;->j:J

    .line 411
    .line 412
    invoke-virtual {v3, v10, v12, v13, v14}, Lksu;->a(Lkrh;Lkrh;J)V

    .line 413
    .line 414
    .line 415
    :cond_f
    if-eqz v2, :cond_12

    .line 416
    .line 417
    iget-object v2, v3, Lksu;->o:Lktg;

    .line 418
    .line 419
    sget-object v10, Lktg;->b:Lktg;

    .line 420
    .line 421
    if-eq v2, v10, :cond_11

    .line 422
    .line 423
    iget-wide v12, v3, Lksu;->k:J

    .line 424
    .line 425
    cmp-long v2, v12, v16

    .line 426
    .line 427
    if-lez v2, :cond_10

    .line 428
    .line 429
    cmp-long v2, v8, v12

    .line 430
    .line 431
    if-ltz v2, :cond_10

    .line 432
    .line 433
    iget-object v2, v3, Lksu;->m:Lqhw;

    .line 434
    .line 435
    sget-object v10, Lkrh;->e:Lkrh;

    .line 436
    .line 437
    sub-long v12, v8, v12

    .line 438
    .line 439
    invoke-interface {v2, v10, v12, v13}, Lqhw;->p(Lqif;J)V

    .line 440
    .line 441
    .line 442
    :cond_10
    iget-wide v12, v3, Lksu;->l:J

    .line 443
    .line 444
    cmp-long v2, v12, v16

    .line 445
    .line 446
    if-lez v2, :cond_11

    .line 447
    .line 448
    cmp-long v2, v8, v12

    .line 449
    .line 450
    if-ltz v2, :cond_11

    .line 451
    .line 452
    iget-object v2, v3, Lksu;->m:Lqhw;

    .line 453
    .line 454
    sget-object v10, Lkrh;->f:Lkrh;

    .line 455
    .line 456
    sub-long/2addr v8, v12

    .line 457
    invoke-interface {v2, v10, v8, v9}, Lqhw;->p(Lqif;J)V

    .line 458
    .line 459
    .line 460
    :cond_11
    iput-wide v6, v3, Lksu;->k:J

    .line 461
    .line 462
    iput-wide v6, v3, Lksu;->l:J

    .line 463
    .line 464
    goto :goto_a

    .line 465
    :cond_12
    iput-wide v8, v3, Lksu;->k:J

    .line 466
    .line 467
    goto :goto_a

    .line 468
    :cond_13
    move/from16 v19, v10

    .line 469
    .line 470
    sget-object v1, Lksz;->b:Lxhg;

    .line 471
    .line 472
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 473
    .line 474
    .line 475
    move-result-object v3

    .line 476
    check-cast v3, Lxhd;

    .line 477
    .line 478
    const/16 v6, 0x47

    .line 479
    .line 480
    invoke-interface {v3, v5, v4, v6, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 481
    .line 482
    .line 483
    move-result-object v3

    .line 484
    check-cast v3, Lxhd;

    .line 485
    .line 486
    const-string v6, "Ignored a recognition event with no results."

    .line 487
    .line 488
    invoke-interface {v3, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 489
    .line 490
    .line 491
    if-eqz v2, :cond_22

    .line 492
    .line 493
    iget-boolean v2, v0, Lksz;->f:Z

    .line 494
    .line 495
    if-nez v2, :cond_14

    .line 496
    .line 497
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 498
    .line 499
    .line 500
    move-result-object v1

    .line 501
    check-cast v1, Lxhd;

    .line 502
    .line 503
    const/16 v2, 0x4a

    .line 504
    .line 505
    invoke-interface {v1, v5, v4, v2, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 506
    .line 507
    .line 508
    move-result-object v1

    .line 509
    check-cast v1, Lxhd;

    .line 510
    .line 511
    const-string v2, "Empty final recognition after non-empty partial. [on-device]"

    .line 512
    .line 513
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 514
    .line 515
    .line 516
    iget-object v1, v0, Lksz;->e:Lqhw;

    .line 517
    .line 518
    sget-object v2, Lsmt;->G:Lsmt;

    .line 519
    .line 520
    move/from16 v3, v19

    .line 521
    .line 522
    new-array v4, v3, [Ljava/lang/Object;

    .line 523
    .line 524
    sget-object v5, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 525
    .line 526
    aput-object v5, v4, v12

    .line 527
    .line 528
    invoke-interface {v1, v2, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 529
    .line 530
    .line 531
    goto :goto_9

    .line 532
    :cond_14
    move/from16 v3, v19

    .line 533
    .line 534
    :goto_9
    iput-boolean v3, v0, Lksz;->f:Z

    .line 535
    .line 536
    iget-object v0, v0, Lksz;->d:Lksu;

    .line 537
    .line 538
    invoke-virtual {v0}, Lksu;->b()V

    .line 539
    .line 540
    .line 541
    return-void

    .line 542
    :cond_15
    move/from16 v18, v3

    .line 543
    .line 544
    const-wide/16 v16, 0x0

    .line 545
    .line 546
    :goto_a
    iget v2, v1, Lablc;->b:I

    .line 547
    .line 548
    and-int/lit8 v2, v2, 0x10

    .line 549
    .line 550
    if-eqz v2, :cond_20

    .line 551
    .line 552
    iget-object v2, v1, Lablc;->e:Labks;

    .line 553
    .line 554
    if-nez v2, :cond_16

    .line 555
    .line 556
    sget-object v2, Labks;->a:Labks;

    .line 557
    .line 558
    :cond_16
    iget v2, v2, Labks;->b:I

    .line 559
    .line 560
    iget-object v2, v1, Lablc;->e:Labks;

    .line 561
    .line 562
    if-nez v2, :cond_17

    .line 563
    .line 564
    sget-object v2, Labks;->a:Labks;

    .line 565
    .line 566
    :cond_17
    iget v2, v2, Labks;->b:I

    .line 567
    .line 568
    invoke-static {v2}, La;->av(I)I

    .line 569
    .line 570
    .line 571
    move-result v2

    .line 572
    if-nez v2, :cond_18

    .line 573
    .line 574
    const/4 v2, 0x1

    .line 575
    :cond_18
    add-int/lit8 v2, v2, -0x1

    .line 576
    .line 577
    if-eqz v2, :cond_1e

    .line 578
    .line 579
    const/4 v3, 0x1

    .line 580
    if-eq v2, v3, :cond_1d

    .line 581
    .line 582
    sget-object v2, Lksz;->b:Lxhg;

    .line 583
    .line 584
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 585
    .line 586
    .line 587
    move-result-object v2

    .line 588
    check-cast v2, Lxhd;

    .line 589
    .line 590
    const/16 v3, 0x7e

    .line 591
    .line 592
    invoke-interface {v2, v5, v4, v3, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 593
    .line 594
    .line 595
    move-result-object v2

    .line 596
    check-cast v2, Lxhd;

    .line 597
    .line 598
    iget-object v3, v1, Lablc;->e:Labks;

    .line 599
    .line 600
    if-nez v3, :cond_19

    .line 601
    .line 602
    sget-object v3, Labks;->a:Labks;

    .line 603
    .line 604
    :cond_19
    iget v3, v3, Labks;->b:I

    .line 605
    .line 606
    invoke-static {v3}, La;->av(I)I

    .line 607
    .line 608
    .line 609
    move-result v3

    .line 610
    if-eqz v3, :cond_1c

    .line 611
    .line 612
    const/4 v4, 0x1

    .line 613
    if-eq v3, v4, :cond_1c

    .line 614
    .line 615
    move/from16 v4, v18

    .line 616
    .line 617
    if-eq v3, v4, :cond_1b

    .line 618
    .line 619
    const/4 v4, 0x3

    .line 620
    if-eq v3, v4, :cond_1a

    .line 621
    .line 622
    const-string v3, "END_OF_UTTERANCE"

    .line 623
    .line 624
    goto :goto_b

    .line 625
    :cond_1a
    const-string v3, "END_OF_AUDIO"

    .line 626
    .line 627
    goto :goto_b

    .line 628
    :cond_1b
    const-string v3, "END_OF_SPEECH"

    .line 629
    .line 630
    goto :goto_b

    .line 631
    :cond_1c
    const-string v3, "START_OF_SPEECH"

    .line 632
    .line 633
    :goto_b
    const-string v4, "ignoring endpoint event: %s"

    .line 634
    .line 635
    invoke-interface {v2, v4, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 636
    .line 637
    .line 638
    goto :goto_c

    .line 639
    :cond_1d
    iget-object v2, v0, Lksz;->d:Lksu;

    .line 640
    .line 641
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 642
    .line 643
    .line 644
    move-result-wide v3

    .line 645
    iput-wide v3, v2, Lksu;->l:J

    .line 646
    .line 647
    iget-object v2, v0, Lksz;->c:Lktf;

    .line 648
    .line 649
    invoke-interface {v2}, Lktf;->a()V

    .line 650
    .line 651
    .line 652
    goto :goto_c

    .line 653
    :cond_1e
    iget-object v2, v0, Lksz;->d:Lksu;

    .line 654
    .line 655
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 656
    .line 657
    .line 658
    move-result-wide v3

    .line 659
    iput-wide v6, v2, Lksu;->k:J

    .line 660
    .line 661
    iput-wide v6, v2, Lksu;->l:J

    .line 662
    .line 663
    iget-object v5, v2, Lksu;->o:Lktg;

    .line 664
    .line 665
    iget-object v6, v2, Lksu;->n:Lkrs;

    .line 666
    .line 667
    invoke-virtual {v6, v3, v4, v5}, Lkrs;->c(JLktg;)V

    .line 668
    .line 669
    .line 670
    iget-wide v5, v2, Lksu;->a:J

    .line 671
    .line 672
    cmp-long v5, v5, v16

    .line 673
    .line 674
    if-lez v5, :cond_1f

    .line 675
    .line 676
    iget-wide v5, v2, Lksu;->b:J

    .line 677
    .line 678
    cmp-long v5, v5, v16

    .line 679
    .line 680
    if-gez v5, :cond_1f

    .line 681
    .line 682
    iput-wide v3, v2, Lksu;->b:J

    .line 683
    .line 684
    iget-wide v3, v2, Lksu;->b:J

    .line 685
    .line 686
    iget-wide v5, v2, Lksu;->a:J

    .line 687
    .line 688
    sub-long/2addr v3, v5

    .line 689
    iput-wide v3, v2, Lksu;->f:J

    .line 690
    .line 691
    sget-object v3, Lkrh;->n:Lkrh;

    .line 692
    .line 693
    sget-object v4, Lkrh;->b:Lkrh;

    .line 694
    .line 695
    iget-wide v5, v2, Lksu;->f:J

    .line 696
    .line 697
    invoke-virtual {v2, v3, v4, v5, v6}, Lksu;->a(Lkrh;Lkrh;J)V

    .line 698
    .line 699
    .line 700
    :cond_1f
    iget-object v2, v0, Lksz;->c:Lktf;

    .line 701
    .line 702
    invoke-interface {v2}, Lktf;->d()V

    .line 703
    .line 704
    .line 705
    :cond_20
    :goto_c
    iget v2, v1, Lablc;->b:I

    .line 706
    .line 707
    and-int/lit8 v2, v2, 0x40

    .line 708
    .line 709
    if-eqz v2, :cond_22

    .line 710
    .line 711
    iget-object v1, v1, Lablc;->f:Labkr;

    .line 712
    .line 713
    if-nez v1, :cond_21

    .line 714
    .line 715
    sget-object v1, Labkr;->a:Labkr;

    .line 716
    .line 717
    :cond_21
    iget v1, v1, Labkr;->b:F

    .line 718
    .line 719
    const/high16 v2, 0x42c80000    # 100.0f

    .line 720
    .line 721
    mul-float/2addr v1, v2

    .line 722
    iget-object v0, v0, Lksz;->c:Lktf;

    .line 723
    .line 724
    float-to-int v1, v1

    .line 725
    invoke-interface {v0, v1}, Lktf;->e(I)V

    .line 726
    .line 727
    .line 728
    :cond_22
    return-void
.end method
