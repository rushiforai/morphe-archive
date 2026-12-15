.class public final Lkjb;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lkja;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/4 v0, 0x3

    .line 2
    new-array v0, v0, [Lqic;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    sget-object v2, Lfkv;->h:Lfkv;

    .line 6
    .line 7
    aput-object v2, v0, v1

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    sget-object v2, Lqij;->a:Lqij;

    .line 11
    .line 12
    aput-object v2, v0, v1

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    sget-object v2, Lqij;->b:Lqij;

    .line 16
    .line 17
    aput-object v2, v0, v1

    .line 18
    .line 19
    sput-object v0, Lkjb;->a:[Lqic;

    .line 20
    .line 21
    const-string v0, "com/google/android/apps/inputmethod/libs/trainingcache/ramblerprocessor/RamblerTrainingCacheMetricsProcessorHelper"

    .line 22
    .line 23
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sput-object v0, Lkjb;->f:Lxhg;

    .line 28
    .line 29
    return-void
.end method

.method public constructor <init>(Lkja;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkjb;->g:Lkja;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lkjb;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 22

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    sget-object v2, Lfkv;->h:Lfkv;

    .line 6
    .line 7
    const/4 v3, 0x1

    .line 8
    const/4 v4, 0x0

    .line 9
    const-wide/16 v5, 0x0

    .line 10
    .line 11
    if-ne v2, v1, :cond_13

    .line 12
    .line 13
    iget-object v0, v0, Lkjb;->g:Lkja;

    .line 14
    .line 15
    aget-object v1, p2, v4

    .line 16
    .line 17
    check-cast v1, Lflc;

    .line 18
    .line 19
    iget-wide v7, v0, Lkja;->g:J

    .line 20
    .line 21
    cmp-long v2, v7, v5

    .line 22
    .line 23
    if-eqz v2, :cond_16

    .line 24
    .line 25
    iget-object v2, v1, Lflc;->e:Lktg;

    .line 26
    .line 27
    const/4 v8, 0x3

    .line 28
    const/4 v9, 0x2

    .line 29
    if-eqz v2, :cond_0

    .line 30
    .line 31
    invoke-virtual {v2}, Lktg;->ordinal()I

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    if-eq v2, v9, :cond_2

    .line 36
    .line 37
    if-eq v2, v8, :cond_1

    .line 38
    .line 39
    :cond_0
    move v2, v9

    .line 40
    goto :goto_0

    .line 41
    :cond_1
    move v2, v8

    .line 42
    goto :goto_0

    .line 43
    :cond_2
    const/4 v2, 0x4

    .line 44
    :goto_0
    const-string v10, "processVoiceTurn"

    .line 45
    .line 46
    const-string v11, "com/google/android/apps/inputmethod/libs/trainingcache/ramblerprocessor/RamblerTrainingCacheMetricsProcessor"

    .line 47
    .line 48
    const-string v12, "RamblerTrainingCacheMetricsProcessor.java"

    .line 49
    .line 50
    if-ne v2, v9, :cond_3

    .line 51
    .line 52
    sget-object v0, Lkja;->a:Lxhg;

    .line 53
    .line 54
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    check-cast v0, Lxhd;

    .line 59
    .line 60
    const/16 v2, 0x78

    .line 61
    .line 62
    invoke-interface {v0, v11, v10, v2, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    check-cast v0, Lxhd;

    .line 67
    .line 68
    iget-object v1, v1, Lflc;->e:Lktg;

    .line 69
    .line 70
    const-string v2, "Skip Rambler voice turn with recognizer %s."

    .line 71
    .line 72
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    return v3

    .line 76
    :cond_3
    iget-object v13, v1, Lflc;->b:Laawg;

    .line 77
    .line 78
    invoke-virtual {v13}, Laawg;->y()Z

    .line 79
    .line 80
    .line 81
    move-result v14

    .line 82
    if-nez v14, :cond_12

    .line 83
    .line 84
    invoke-virtual {v13}, Laawg;->c()I

    .line 85
    .line 86
    .line 87
    move-result v14

    .line 88
    int-to-long v14, v14

    .line 89
    sget-object v16, Lkja;->b:Lomh;

    .line 90
    .line 91
    invoke-interface/range {v16 .. v16}, Lomh;->g()Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object v16

    .line 95
    check-cast v16, Ljava/lang/Long;

    .line 96
    .line 97
    invoke-virtual/range {v16 .. v16}, Ljava/lang/Long;->longValue()J

    .line 98
    .line 99
    .line 100
    move-result-wide v16

    .line 101
    cmp-long v14, v14, v16

    .line 102
    .line 103
    if-gtz v14, :cond_12

    .line 104
    .line 105
    iget v14, v0, Lkja;->h:I

    .line 106
    .line 107
    sget-object v15, Lzmy;->a:Lzmy;

    .line 108
    .line 109
    invoke-virtual {v15}, Laaxe;->n()Laawz;

    .line 110
    .line 111
    .line 112
    move-result-object v15

    .line 113
    invoke-virtual {v15}, Laawz;->O()V

    .line 114
    .line 115
    .line 116
    const/16 p0, 0x4

    .line 117
    .line 118
    iget-object v7, v15, Laawz;->b:Laaxe;

    .line 119
    .line 120
    check-cast v7, Lzmy;

    .line 121
    .line 122
    move/from16 v16, v4

    .line 123
    .line 124
    iget v4, v7, Lzmy;->b:I

    .line 125
    .line 126
    or-int/2addr v4, v3

    .line 127
    iput v4, v7, Lzmy;->b:I

    .line 128
    .line 129
    iput v14, v7, Lzmy;->c:I

    .line 130
    .line 131
    iget-object v4, v1, Lflc;->g:Ljava/lang/String;

    .line 132
    .line 133
    invoke-virtual {v15}, Laawz;->O()V

    .line 134
    .line 135
    .line 136
    iget-object v7, v15, Laawz;->b:Laaxe;

    .line 137
    .line 138
    check-cast v7, Lzmy;

    .line 139
    .line 140
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    iget v14, v7, Lzmy;->b:I

    .line 144
    .line 145
    or-int/2addr v14, v9

    .line 146
    iput v14, v7, Lzmy;->b:I

    .line 147
    .line 148
    iput-object v4, v7, Lzmy;->d:Ljava/lang/String;

    .line 149
    .line 150
    iget-object v4, v1, Lflc;->f:Labia;

    .line 151
    .line 152
    iget v7, v4, Labia;->c:I

    .line 153
    .line 154
    invoke-static {v7}, Labju;->b(I)Labju;

    .line 155
    .line 156
    .line 157
    move-result-object v7

    .line 158
    if-nez v7, :cond_4

    .line 159
    .line 160
    sget-object v7, Labju;->h:Labju;

    .line 161
    .line 162
    :cond_4
    invoke-virtual {v7}, Labju;->a()I

    .line 163
    .line 164
    .line 165
    move-result v7

    .line 166
    invoke-virtual {v15}, Laawz;->O()V

    .line 167
    .line 168
    .line 169
    iget-object v14, v15, Laawz;->b:Laaxe;

    .line 170
    .line 171
    check-cast v14, Lzmy;

    .line 172
    .line 173
    move-wide/from16 v17, v5

    .line 174
    .line 175
    iget v5, v14, Lzmy;->b:I

    .line 176
    .line 177
    or-int/lit8 v5, v5, 0x4

    .line 178
    .line 179
    iput v5, v14, Lzmy;->b:I

    .line 180
    .line 181
    iput v7, v14, Lzmy;->e:I

    .line 182
    .line 183
    iget-object v5, v4, Labia;->d:Ljava/lang/String;

    .line 184
    .line 185
    invoke-virtual {v15}, Laawz;->O()V

    .line 186
    .line 187
    .line 188
    iget-object v6, v15, Laawz;->b:Laaxe;

    .line 189
    .line 190
    check-cast v6, Lzmy;

    .line 191
    .line 192
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    iget v7, v6, Lzmy;->b:I

    .line 196
    .line 197
    const/16 v14, 0x8

    .line 198
    .line 199
    or-int/2addr v7, v14

    .line 200
    iput v7, v6, Lzmy;->b:I

    .line 201
    .line 202
    iput-object v5, v6, Lzmy;->f:Ljava/lang/String;

    .line 203
    .line 204
    iget v4, v4, Labia;->b:I

    .line 205
    .line 206
    and-int/lit8 v4, v4, 0x10

    .line 207
    .line 208
    if-eqz v4, :cond_5

    .line 209
    .line 210
    move v4, v3

    .line 211
    goto :goto_1

    .line 212
    :cond_5
    move/from16 v4, v16

    .line 213
    .line 214
    :goto_1
    invoke-virtual {v15}, Laawz;->O()V

    .line 215
    .line 216
    .line 217
    iget-object v5, v15, Laawz;->b:Laaxe;

    .line 218
    .line 219
    check-cast v5, Lzmy;

    .line 220
    .line 221
    iget v6, v5, Lzmy;->b:I

    .line 222
    .line 223
    or-int/lit16 v6, v6, 0x200

    .line 224
    .line 225
    iput v6, v5, Lzmy;->b:I

    .line 226
    .line 227
    iput-boolean v4, v5, Lzmy;->l:Z

    .line 228
    .line 229
    iget-object v4, v1, Lflc;->d:Lskw;

    .line 230
    .line 231
    iget-object v4, v4, Lskw;->n:Ljava/lang/String;

    .line 232
    .line 233
    invoke-virtual {v15}, Laawz;->O()V

    .line 234
    .line 235
    .line 236
    iget-object v5, v15, Laawz;->b:Laaxe;

    .line 237
    .line 238
    check-cast v5, Lzmy;

    .line 239
    .line 240
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 241
    .line 242
    .line 243
    iget v6, v5, Lzmy;->b:I

    .line 244
    .line 245
    or-int/lit16 v6, v6, 0x400

    .line 246
    .line 247
    iput v6, v5, Lzmy;->b:I

    .line 248
    .line 249
    iput-object v4, v5, Lzmy;->m:Ljava/lang/String;

    .line 250
    .line 251
    invoke-virtual {v15}, Laawz;->O()V

    .line 252
    .line 253
    .line 254
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 255
    .line 256
    check-cast v4, Lzmy;

    .line 257
    .line 258
    invoke-static {v8}, La;->ap(I)I

    .line 259
    .line 260
    .line 261
    move-result v5

    .line 262
    iput v5, v4, Lzmy;->n:I

    .line 263
    .line 264
    iget v5, v4, Lzmy;->b:I

    .line 265
    .line 266
    or-int/lit16 v5, v5, 0x800

    .line 267
    .line 268
    iput v5, v4, Lzmy;->b:I

    .line 269
    .line 270
    invoke-virtual {v15}, Laawz;->O()V

    .line 271
    .line 272
    .line 273
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 274
    .line 275
    check-cast v4, Lzmy;

    .line 276
    .line 277
    invoke-static {v2}, La;->ap(I)I

    .line 278
    .line 279
    .line 280
    move-result v2

    .line 281
    iput v2, v4, Lzmy;->o:I

    .line 282
    .line 283
    iget v2, v4, Lzmy;->b:I

    .line 284
    .line 285
    or-int/lit16 v2, v2, 0x1000

    .line 286
    .line 287
    iput v2, v4, Lzmy;->b:I

    .line 288
    .line 289
    iget-object v2, v1, Lflc;->c:Lfib;

    .line 290
    .line 291
    const/4 v4, 0x6

    .line 292
    if-nez v2, :cond_6

    .line 293
    .line 294
    move v7, v8

    .line 295
    goto :goto_2

    .line 296
    :cond_6
    invoke-virtual {v2}, Lfib;->ordinal()I

    .line 297
    .line 298
    .line 299
    move-result v2

    .line 300
    if-eqz v2, :cond_a

    .line 301
    .line 302
    if-eq v2, v3, :cond_9

    .line 303
    .line 304
    if-eq v2, v9, :cond_8

    .line 305
    .line 306
    if-eq v2, v8, :cond_7

    .line 307
    .line 308
    move v7, v9

    .line 309
    goto :goto_2

    .line 310
    :cond_7
    const/4 v7, 0x7

    .line 311
    goto :goto_2

    .line 312
    :cond_8
    move v7, v4

    .line 313
    goto :goto_2

    .line 314
    :cond_9
    const/4 v7, 0x5

    .line 315
    goto :goto_2

    .line 316
    :cond_a
    move/from16 v7, p0

    .line 317
    .line 318
    :goto_2
    invoke-virtual {v15}, Laawz;->O()V

    .line 319
    .line 320
    .line 321
    iget-object v2, v15, Laawz;->b:Laaxe;

    .line 322
    .line 323
    check-cast v2, Lzmy;

    .line 324
    .line 325
    invoke-static {v7}, La;->an(I)I

    .line 326
    .line 327
    .line 328
    move-result v5

    .line 329
    iput v5, v2, Lzmy;->p:I

    .line 330
    .line 331
    iget v5, v2, Lzmy;->b:I

    .line 332
    .line 333
    or-int/lit16 v5, v5, 0x2000

    .line 334
    .line 335
    iput v5, v2, Lzmy;->b:I

    .line 336
    .line 337
    invoke-virtual {v13}, Laawg;->c()I

    .line 338
    .line 339
    .line 340
    move-result v2

    .line 341
    add-int/lit8 v2, v2, -0x1b

    .line 342
    .line 343
    :goto_3
    const/4 v5, -0x1

    .line 344
    if-ltz v2, :cond_b

    .line 345
    .line 346
    sget-object v6, Lkja;->c:Laawg;

    .line 347
    .line 348
    invoke-static {v13, v2, v6}, Lkja;->d(Laawg;ILaawg;)Z

    .line 349
    .line 350
    .line 351
    move-result v6

    .line 352
    if-nez v6, :cond_c

    .line 353
    .line 354
    add-int/lit8 v2, v2, -0x1

    .line 355
    .line 356
    goto :goto_3

    .line 357
    :cond_b
    move v2, v5

    .line 358
    :cond_c
    if-ltz v2, :cond_d

    .line 359
    .line 360
    add-int/2addr v2, v4

    .line 361
    invoke-static {v13, v2, v14}, Lkja;->c(Laawg;II)J

    .line 362
    .line 363
    .line 364
    move-result-wide v6

    .line 365
    cmp-long v2, v6, v17

    .line 366
    .line 367
    if-gez v2, :cond_e

    .line 368
    .line 369
    :cond_d
    move-wide/from16 v6, v17

    .line 370
    .line 371
    goto :goto_5

    .line 372
    :cond_e
    invoke-virtual {v13}, Laawg;->c()I

    .line 373
    .line 374
    .line 375
    move-result v2

    .line 376
    const/16 v4, 0x1a

    .line 377
    .line 378
    if-le v2, v4, :cond_f

    .line 379
    .line 380
    invoke-virtual {v13, v4}, Laawg;->a(I)B

    .line 381
    .line 382
    .line 383
    move-result v2

    .line 384
    and-int/lit16 v2, v2, 0xff

    .line 385
    .line 386
    add-int/lit8 v4, v2, 0x1b

    .line 387
    .line 388
    sget-object v8, Lkja;->d:Laawg;

    .line 389
    .line 390
    invoke-static {v13, v4, v8}, Lkja;->d(Laawg;ILaawg;)Z

    .line 391
    .line 392
    .line 393
    move-result v4

    .line 394
    if-eqz v4, :cond_f

    .line 395
    .line 396
    add-int/lit8 v4, v2, 0x27

    .line 397
    .line 398
    invoke-virtual {v13}, Laawg;->c()I

    .line 399
    .line 400
    .line 401
    move-result v8

    .line 402
    if-gt v4, v8, :cond_f

    .line 403
    .line 404
    add-int/lit8 v2, v2, 0x25

    .line 405
    .line 406
    invoke-static {v13, v2, v9}, Lkja;->c(Laawg;II)J

    .line 407
    .line 408
    .line 409
    move-result-wide v8

    .line 410
    goto :goto_4

    .line 411
    :cond_f
    move-wide/from16 v8, v17

    .line 412
    .line 413
    :goto_4
    sub-long/2addr v6, v8

    .line 414
    move-wide/from16 v8, v17

    .line 415
    .line 416
    invoke-static {v8, v9, v6, v7}, Ljava/lang/Math;->max(JJ)J

    .line 417
    .line 418
    .line 419
    move-result-wide v6

    .line 420
    const-wide/16 v8, 0x3e8

    .line 421
    .line 422
    mul-long/2addr v6, v8

    .line 423
    const-wide/32 v8, 0xbb80

    .line 424
    .line 425
    .line 426
    div-long/2addr v6, v8

    .line 427
    :goto_5
    invoke-virtual {v15}, Laawz;->O()V

    .line 428
    .line 429
    .line 430
    iget-object v2, v15, Laawz;->b:Laaxe;

    .line 431
    .line 432
    check-cast v2, Lzmy;

    .line 433
    .line 434
    iget v4, v2, Lzmy;->b:I

    .line 435
    .line 436
    or-int/lit16 v4, v4, 0x4000

    .line 437
    .line 438
    iput v4, v2, Lzmy;->b:I

    .line 439
    .line 440
    iput-wide v6, v2, Lzmy;->q:J

    .line 441
    .line 442
    invoke-virtual {v13}, Laawg;->c()I

    .line 443
    .line 444
    .line 445
    move-result v2

    .line 446
    int-to-long v6, v2

    .line 447
    invoke-virtual {v15}, Laawz;->O()V

    .line 448
    .line 449
    .line 450
    iget-object v2, v15, Laawz;->b:Laaxe;

    .line 451
    .line 452
    check-cast v2, Lzmy;

    .line 453
    .line 454
    iget v4, v2, Lzmy;->b:I

    .line 455
    .line 456
    const v8, 0x8000

    .line 457
    .line 458
    .line 459
    or-int/2addr v4, v8

    .line 460
    iput v4, v2, Lzmy;->b:I

    .line 461
    .line 462
    iput-wide v6, v2, Lzmy;->r:J

    .line 463
    .line 464
    iget-object v1, v1, Lflc;->a:Lpgo;

    .line 465
    .line 466
    if-eqz v1, :cond_10

    .line 467
    .line 468
    invoke-virtual {v1}, Lpgo;->o()Ljava/lang/CharSequence;

    .line 469
    .line 470
    .line 471
    move-result-object v2

    .line 472
    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 473
    .line 474
    .line 475
    move-result-object v2

    .line 476
    invoke-virtual {v15}, Laawz;->O()V

    .line 477
    .line 478
    .line 479
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 480
    .line 481
    check-cast v4, Lzmy;

    .line 482
    .line 483
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 484
    .line 485
    .line 486
    iget v5, v4, Lzmy;->b:I

    .line 487
    .line 488
    or-int/lit8 v5, v5, 0x10

    .line 489
    .line 490
    iput v5, v4, Lzmy;->b:I

    .line 491
    .line 492
    iput-object v2, v4, Lzmy;->g:Ljava/lang/String;

    .line 493
    .line 494
    invoke-virtual {v1}, Lpgo;->m()Ljava/lang/CharSequence;

    .line 495
    .line 496
    .line 497
    move-result-object v2

    .line 498
    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 499
    .line 500
    .line 501
    move-result-object v2

    .line 502
    invoke-virtual {v15}, Laawz;->O()V

    .line 503
    .line 504
    .line 505
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 506
    .line 507
    check-cast v4, Lzmy;

    .line 508
    .line 509
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 510
    .line 511
    .line 512
    iget v5, v4, Lzmy;->b:I

    .line 513
    .line 514
    or-int/lit8 v5, v5, 0x20

    .line 515
    .line 516
    iput v5, v4, Lzmy;->b:I

    .line 517
    .line 518
    iput-object v2, v4, Lzmy;->h:Ljava/lang/String;

    .line 519
    .line 520
    invoke-virtual {v1}, Lpgo;->n()Ljava/lang/CharSequence;

    .line 521
    .line 522
    .line 523
    move-result-object v2

    .line 524
    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 525
    .line 526
    .line 527
    move-result-object v2

    .line 528
    invoke-virtual {v15}, Laawz;->O()V

    .line 529
    .line 530
    .line 531
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 532
    .line 533
    check-cast v4, Lzmy;

    .line 534
    .line 535
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 536
    .line 537
    .line 538
    iget v5, v4, Lzmy;->b:I

    .line 539
    .line 540
    or-int/lit8 v5, v5, 0x40

    .line 541
    .line 542
    iput v5, v4, Lzmy;->b:I

    .line 543
    .line 544
    iput-object v2, v4, Lzmy;->i:Ljava/lang/String;

    .line 545
    .line 546
    invoke-virtual {v15}, Laawz;->O()V

    .line 547
    .line 548
    .line 549
    iget-object v2, v15, Laawz;->b:Laaxe;

    .line 550
    .line 551
    check-cast v2, Lzmy;

    .line 552
    .line 553
    iget v4, v2, Lzmy;->b:I

    .line 554
    .line 555
    or-int/lit16 v4, v4, 0x80

    .line 556
    .line 557
    iput v4, v2, Lzmy;->b:I

    .line 558
    .line 559
    iget v4, v1, Lpgo;->e:I

    .line 560
    .line 561
    iput v4, v2, Lzmy;->j:I

    .line 562
    .line 563
    invoke-virtual {v15}, Laawz;->O()V

    .line 564
    .line 565
    .line 566
    iget-object v2, v15, Laawz;->b:Laaxe;

    .line 567
    .line 568
    check-cast v2, Lzmy;

    .line 569
    .line 570
    iget v4, v2, Lzmy;->b:I

    .line 571
    .line 572
    or-int/lit16 v4, v4, 0x100

    .line 573
    .line 574
    iput v4, v2, Lzmy;->b:I

    .line 575
    .line 576
    iget-boolean v1, v1, Lpgo;->g:Z

    .line 577
    .line 578
    iput-boolean v1, v2, Lzmy;->k:Z

    .line 579
    .line 580
    goto :goto_6

    .line 581
    :cond_10
    invoke-virtual {v15}, Laawz;->O()V

    .line 582
    .line 583
    .line 584
    iget-object v1, v15, Laawz;->b:Laaxe;

    .line 585
    .line 586
    check-cast v1, Lzmy;

    .line 587
    .line 588
    iget v2, v1, Lzmy;->b:I

    .line 589
    .line 590
    or-int/lit16 v2, v2, 0x80

    .line 591
    .line 592
    iput v2, v1, Lzmy;->b:I

    .line 593
    .line 594
    iput v5, v1, Lzmy;->j:I

    .line 595
    .line 596
    :goto_6
    invoke-virtual {v15}, Laawz;->J()Laaxe;

    .line 597
    .line 598
    .line 599
    move-result-object v1

    .line 600
    move-object/from16 v16, v1

    .line 601
    .line 602
    check-cast v16, Lzmy;

    .line 603
    .line 604
    iget-object v1, v0, Lkja;->f:Lscy;

    .line 605
    .line 606
    invoke-interface {v1}, Lscy;->e()Ljava/io/File;

    .line 607
    .line 608
    .line 609
    move-result-object v1

    .line 610
    if-nez v1, :cond_11

    .line 611
    .line 612
    sget-object v0, Lkja;->a:Lxhg;

    .line 613
    .line 614
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 615
    .line 616
    .line 617
    move-result-object v0

    .line 618
    check-cast v0, Lxhd;

    .line 619
    .line 620
    const/16 v1, 0x8a

    .line 621
    .line 622
    invoke-interface {v0, v11, v10, v1, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 623
    .line 624
    .line 625
    move-result-object v0

    .line 626
    check-cast v0, Lxhd;

    .line 627
    .line 628
    const-string v1, "Failed to create a temp file for Rambler audio."

    .line 629
    .line 630
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 631
    .line 632
    .line 633
    return v3

    .line 634
    :cond_11
    :try_start_0
    new-instance v2, Ljava/io/FileOutputStream;

    .line 635
    .line 636
    invoke-direct {v2, v1}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1

    .line 637
    .line 638
    .line 639
    :try_start_1
    invoke-virtual {v13, v2}, Laawg;->m(Ljava/io/OutputStream;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 640
    .line 641
    .line 642
    :try_start_2
    invoke-virtual {v2}, Ljava/io/OutputStream;->close()V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_1

    .line 643
    .line 644
    .line 645
    iget-object v14, v0, Lkja;->f:Lscy;

    .line 646
    .line 647
    iget-object v2, v0, Lkja;->e:Lqia;

    .line 648
    .line 649
    sget-object v15, Lsac;->j:Lsac;

    .line 650
    .line 651
    invoke-interface {v2}, Lqia;->f()Lj$/time/Instant;

    .line 652
    .line 653
    .line 654
    move-result-object v18

    .line 655
    iget-wide v4, v0, Lkja;->g:J

    .line 656
    .line 657
    const/16 v17, 0x0

    .line 658
    .line 659
    move-object/from16 v21, v1

    .line 660
    .line 661
    move-wide/from16 v19, v4

    .line 662
    .line 663
    invoke-interface/range {v14 .. v21}, Lscy;->d(Lrdg;Laayi;Lrdp;Lj$/time/Instant;JLjava/io/File;)V

    .line 664
    .line 665
    .line 666
    iget v1, v0, Lkja;->h:I

    .line 667
    .line 668
    add-int/2addr v1, v3

    .line 669
    iput v1, v0, Lkja;->h:I

    .line 670
    .line 671
    return v3

    .line 672
    :catchall_0
    move-exception v0

    .line 673
    move-object/from16 v21, v1

    .line 674
    .line 675
    move-object v1, v0

    .line 676
    :try_start_3
    invoke-virtual {v2}, Ljava/io/OutputStream;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 677
    .line 678
    .line 679
    goto :goto_7

    .line 680
    :catchall_1
    move-exception v0

    .line 681
    :try_start_4
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 682
    .line 683
    .line 684
    :goto_7
    throw v1
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0

    .line 685
    :catch_0
    move-exception v0

    .line 686
    goto :goto_8

    .line 687
    :catch_1
    move-exception v0

    .line 688
    move-object/from16 v21, v1

    .line 689
    .line 690
    :goto_8
    move-object/from16 v18, v0

    .line 691
    .line 692
    sget-object v0, Lkja;->a:Lxhg;

    .line 693
    .line 694
    move-object/from16 v17, v12

    .line 695
    .line 696
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 697
    .line 698
    .line 699
    move-result-object v12

    .line 700
    const-string v15, "processVoiceTurn"

    .line 701
    .line 702
    const/16 v16, 0x90

    .line 703
    .line 704
    const-string v13, "Failed to write Rambler audio."

    .line 705
    .line 706
    const-string v14, "com/google/android/apps/inputmethod/libs/trainingcache/ramblerprocessor/RamblerTrainingCacheMetricsProcessor"

    .line 707
    .line 708
    invoke-static/range {v12 .. v18}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 709
    .line 710
    .line 711
    move-object/from16 v1, v17

    .line 712
    .line 713
    invoke-virtual/range {v21 .. v21}, Ljava/io/File;->delete()Z

    .line 714
    .line 715
    .line 716
    move-result v2

    .line 717
    if-nez v2, :cond_16

    .line 718
    .line 719
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 720
    .line 721
    .line 722
    move-result-object v0

    .line 723
    check-cast v0, Lxhd;

    .line 724
    .line 725
    const/16 v2, 0x92

    .line 726
    .line 727
    invoke-interface {v0, v11, v10, v2, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 728
    .line 729
    .line 730
    move-result-object v0

    .line 731
    check-cast v0, Lxhd;

    .line 732
    .line 733
    const-string v1, "Failed to delete the Rambler audio temp file."

    .line 734
    .line 735
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 736
    .line 737
    .line 738
    goto :goto_9

    .line 739
    :cond_12
    move-object v1, v12

    .line 740
    sget-object v0, Lkja;->a:Lxhg;

    .line 741
    .line 742
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 743
    .line 744
    .line 745
    move-result-object v0

    .line 746
    check-cast v0, Lxhd;

    .line 747
    .line 748
    const/16 v2, 0x82

    .line 749
    .line 750
    invoke-interface {v0, v11, v10, v2, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 751
    .line 752
    .line 753
    move-result-object v0

    .line 754
    check-cast v0, Lxhd;

    .line 755
    .line 756
    invoke-virtual {v13}, Laawg;->c()I

    .line 757
    .line 758
    .line 759
    move-result v1

    .line 760
    const-string v2, "Skip Rambler voice turn with audio size %d."

    .line 761
    .line 762
    invoke-interface {v0, v2, v1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 763
    .line 764
    .line 765
    goto :goto_9

    .line 766
    :cond_13
    move/from16 v16, v4

    .line 767
    .line 768
    sget-object v2, Lqij;->a:Lqij;

    .line 769
    .line 770
    if-ne v2, v1, :cond_14

    .line 771
    .line 772
    iget-object v0, v0, Lkjb;->g:Lkja;

    .line 773
    .line 774
    aget-object v1, p2, v16

    .line 775
    .line 776
    check-cast v1, Lqid;

    .line 777
    .line 778
    aget-object v2, p2, v3

    .line 779
    .line 780
    check-cast v2, Lqih;

    .line 781
    .line 782
    sget-object v4, Lsbp;->a:Lsbp;

    .line 783
    .line 784
    if-ne v1, v4, :cond_16

    .line 785
    .line 786
    invoke-virtual {v2}, Lqih;->a()J

    .line 787
    .line 788
    .line 789
    move-result-wide v1

    .line 790
    iput-wide v1, v0, Lkja;->g:J

    .line 791
    .line 792
    move/from16 v2, v16

    .line 793
    .line 794
    iput v2, v0, Lkja;->h:I

    .line 795
    .line 796
    goto :goto_9

    .line 797
    :cond_14
    move/from16 v2, v16

    .line 798
    .line 799
    sget-object v4, Lqij;->b:Lqij;

    .line 800
    .line 801
    if-ne v4, v1, :cond_15

    .line 802
    .line 803
    iget-object v0, v0, Lkjb;->g:Lkja;

    .line 804
    .line 805
    aget-object v1, p2, v2

    .line 806
    .line 807
    check-cast v1, Lqid;

    .line 808
    .line 809
    aget-object v4, p2, v3

    .line 810
    .line 811
    check-cast v4, Lqih;

    .line 812
    .line 813
    sget-object v5, Lsbp;->a:Lsbp;

    .line 814
    .line 815
    if-ne v1, v5, :cond_16

    .line 816
    .line 817
    invoke-virtual {v4}, Lqih;->a()J

    .line 818
    .line 819
    .line 820
    move-result-wide v4

    .line 821
    iget-wide v6, v0, Lkja;->g:J

    .line 822
    .line 823
    cmp-long v1, v4, v6

    .line 824
    .line 825
    if-nez v1, :cond_16

    .line 826
    .line 827
    const-wide/16 v8, 0x0

    .line 828
    .line 829
    iput-wide v8, v0, Lkja;->g:J

    .line 830
    .line 831
    iput v2, v0, Lkja;->h:I

    .line 832
    .line 833
    goto :goto_9

    .line 834
    :cond_15
    sget-object v0, Lkjb;->f:Lxhg;

    .line 835
    .line 836
    sget-object v3, Lood;->a:Lood;

    .line 837
    .line 838
    invoke-virtual {v0, v3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 839
    .line 840
    .line 841
    move-result-object v0

    .line 842
    const/16 v3, 0x28

    .line 843
    .line 844
    const-string v4, "RamblerTrainingCacheMetricsProcessorHelper.java"

    .line 845
    .line 846
    const-string v5, "com/google/android/apps/inputmethod/libs/trainingcache/ramblerprocessor/RamblerTrainingCacheMetricsProcessorHelper"

    .line 847
    .line 848
    const-string v6, "doProcessMetrics"

    .line 849
    .line 850
    invoke-interface {v0, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 851
    .line 852
    .line 853
    move-result-object v0

    .line 854
    check-cast v0, Lxhd;

    .line 855
    .line 856
    const-string v3, "unhandled metricsType: %s"

    .line 857
    .line 858
    invoke-interface {v0, v3, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 859
    .line 860
    .line 861
    move v3, v2

    .line 862
    :cond_16
    :goto_9
    return v3
.end method
