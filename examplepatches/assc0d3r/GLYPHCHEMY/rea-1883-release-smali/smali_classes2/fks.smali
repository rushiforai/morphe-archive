.class public final Lfks;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lfkr;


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
    sget-object v2, Lfkv;->c:Lfkv;

    .line 6
    .line 7
    aput-object v2, v0, v1

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    sget-object v2, Lfkv;->b:Lfkv;

    .line 11
    .line 12
    aput-object v2, v0, v1

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    sget-object v2, Lfkv;->a:Lfkv;

    .line 16
    .line 17
    aput-object v2, v0, v1

    .line 18
    .line 19
    sput-object v0, Lfks;->a:[Lqic;

    .line 20
    .line 21
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/metrics/AgenticDictationMetricsProcessorHelper"

    .line 22
    .line 23
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sput-object v0, Lfks;->f:Lxhg;

    .line 28
    .line 29
    return-void
.end method

.method public constructor <init>(Lfkr;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfks;->g:Lfkr;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lfks;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    sget-object v2, Lfkv;->c:Lfkv;

    .line 6
    .line 7
    const-string v3, "AgenticDictationMetricsProcessor.java"

    .line 8
    .line 9
    const-string v4, "com/google/android/apps/inputmethod/libs/agenticdictation/metrics/AgenticDictationMetricsProcessor"

    .line 10
    .line 11
    const/4 v5, 0x2

    .line 12
    const/4 v6, 0x1

    .line 13
    const/4 v7, 0x0

    .line 14
    if-ne v2, v1, :cond_4

    .line 15
    .line 16
    iget-object v0, v0, Lfks;->g:Lfkr;

    .line 17
    .line 18
    aget-object v1, p2, v7

    .line 19
    .line 20
    check-cast v1, Lwyx;

    .line 21
    .line 22
    aget-object v2, p2, v6

    .line 23
    .line 24
    check-cast v2, Ljava/util/Locale;

    .line 25
    .line 26
    if-eqz v1, :cond_3

    .line 27
    .line 28
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 29
    .line 30
    .line 31
    move-result v8

    .line 32
    if-nez v8, :cond_3

    .line 33
    .line 34
    sget-object v8, Lxwr;->a:Lxwr;

    .line 35
    .line 36
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 37
    .line 38
    .line 39
    move-result-object v8

    .line 40
    invoke-virtual {v2}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v9

    .line 44
    invoke-virtual {v8}, Laawz;->O()V

    .line 45
    .line 46
    .line 47
    iget-object v10, v8, Laawz;->b:Laaxe;

    .line 48
    .line 49
    check-cast v10, Lxwr;

    .line 50
    .line 51
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    iget v11, v10, Lxwr;->b:I

    .line 55
    .line 56
    or-int/lit8 v11, v11, 0x8

    .line 57
    .line 58
    iput v11, v10, Lxwr;->b:I

    .line 59
    .line 60
    iput-object v9, v10, Lxwr;->f:Ljava/lang/String;

    .line 61
    .line 62
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 63
    .line 64
    .line 65
    move-result-object v8

    .line 66
    check-cast v8, Lxwr;

    .line 67
    .line 68
    sget-object v9, Lxwv;->a:Lxwv;

    .line 69
    .line 70
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    .line 71
    .line 72
    .line 73
    move-result-object v9

    .line 74
    invoke-virtual {v2}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    invoke-virtual {v9}, Laawz;->O()V

    .line 79
    .line 80
    .line 81
    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 82
    .line 83
    check-cast v10, Lxwv;

    .line 84
    .line 85
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    iget v11, v10, Lxwv;->b:I

    .line 89
    .line 90
    or-int/2addr v11, v6

    .line 91
    iput v11, v10, Lxwv;->b:I

    .line 92
    .line 93
    iput-object v2, v10, Lxwv;->c:Ljava/lang/String;

    .line 94
    .line 95
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 96
    .line 97
    .line 98
    move-result-object v2

    .line 99
    check-cast v2, Lxwv;

    .line 100
    .line 101
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 102
    .line 103
    .line 104
    move-result v9

    .line 105
    move v10, v7

    .line 106
    :goto_0
    if-ge v10, v9, :cond_3

    .line 107
    .line 108
    invoke-interface {v1, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object v11

    .line 112
    check-cast v11, Ljava/lang/Integer;

    .line 113
    .line 114
    invoke-virtual {v11}, Ljava/lang/Integer;->intValue()I

    .line 115
    .line 116
    .line 117
    move-result v11

    .line 118
    if-lez v11, :cond_1

    .line 119
    .line 120
    sget-object v12, Lxwu;->a:Lxwu;

    .line 121
    .line 122
    invoke-virtual {v12}, Laaxe;->n()Laawz;

    .line 123
    .line 124
    .line 125
    move-result-object v12

    .line 126
    invoke-virtual {v12}, Laawz;->O()V

    .line 127
    .line 128
    .line 129
    iget-object v13, v12, Laawz;->b:Laaxe;

    .line 130
    .line 131
    check-cast v13, Lxwu;

    .line 132
    .line 133
    iget v14, v13, Lxwu;->b:I

    .line 134
    .line 135
    or-int/2addr v14, v5

    .line 136
    iput v14, v13, Lxwu;->b:I

    .line 137
    .line 138
    iput v11, v13, Lxwu;->e:I

    .line 139
    .line 140
    invoke-virtual {v12}, Laawz;->O()V

    .line 141
    .line 142
    .line 143
    iget-object v13, v12, Laawz;->b:Laaxe;

    .line 144
    .line 145
    check-cast v13, Lxwu;

    .line 146
    .line 147
    iget v14, v13, Lxwu;->b:I

    .line 148
    .line 149
    or-int/2addr v14, v6

    .line 150
    iput v14, v13, Lxwu;->b:I

    .line 151
    .line 152
    iput v11, v13, Lxwu;->d:I

    .line 153
    .line 154
    invoke-virtual {v12}, Laawz;->O()V

    .line 155
    .line 156
    .line 157
    iget-object v11, v12, Laawz;->b:Laaxe;

    .line 158
    .line 159
    check-cast v11, Lxwu;

    .line 160
    .line 161
    iget v13, v11, Lxwu;->b:I

    .line 162
    .line 163
    or-int/lit8 v13, v13, 0x4

    .line 164
    .line 165
    iput v13, v11, Lxwu;->b:I

    .line 166
    .line 167
    iput-boolean v7, v11, Lxwu;->f:Z

    .line 168
    .line 169
    invoke-virtual {v12}, Laawz;->O()V

    .line 170
    .line 171
    .line 172
    iget-object v11, v12, Laawz;->b:Laaxe;

    .line 173
    .line 174
    check-cast v11, Lxwu;

    .line 175
    .line 176
    iget v13, v11, Lxwu;->b:I

    .line 177
    .line 178
    or-int/lit16 v13, v13, 0x200

    .line 179
    .line 180
    iput v13, v11, Lxwu;->b:I

    .line 181
    .line 182
    iput-boolean v7, v11, Lxwu;->i:Z

    .line 183
    .line 184
    invoke-virtual {v12}, Laawz;->O()V

    .line 185
    .line 186
    .line 187
    iget-object v11, v12, Laawz;->b:Laaxe;

    .line 188
    .line 189
    check-cast v11, Lxwu;

    .line 190
    .line 191
    iget v13, v11, Lxwu;->c:I

    .line 192
    .line 193
    or-int/2addr v13, v5

    .line 194
    iput v13, v11, Lxwu;->c:I

    .line 195
    .line 196
    iput v7, v11, Lxwu;->B:I

    .line 197
    .line 198
    invoke-virtual {v12}, Laawz;->O()V

    .line 199
    .line 200
    .line 201
    iget-object v11, v12, Laawz;->b:Laaxe;

    .line 202
    .line 203
    check-cast v11, Lxwu;

    .line 204
    .line 205
    iget v13, v11, Lxwu;->b:I

    .line 206
    .line 207
    or-int/lit16 v13, v13, 0x1000

    .line 208
    .line 209
    iput v13, v11, Lxwu;->b:I

    .line 210
    .line 211
    iput v7, v11, Lxwu;->k:I

    .line 212
    .line 213
    invoke-virtual {v12}, Laawz;->O()V

    .line 214
    .line 215
    .line 216
    iget-object v11, v12, Laawz;->b:Laaxe;

    .line 217
    .line 218
    check-cast v11, Lxwu;

    .line 219
    .line 220
    iget v13, v11, Lxwu;->b:I

    .line 221
    .line 222
    const/high16 v14, 0x2000000

    .line 223
    .line 224
    or-int/2addr v13, v14

    .line 225
    iput v13, v11, Lxwu;->b:I

    .line 226
    .line 227
    iput-boolean v7, v11, Lxwu;->w:Z

    .line 228
    .line 229
    invoke-virtual {v12}, Laawz;->O()V

    .line 230
    .line 231
    .line 232
    iget-object v11, v12, Laawz;->b:Laaxe;

    .line 233
    .line 234
    check-cast v11, Lxwu;

    .line 235
    .line 236
    iget v13, v11, Lxwu;->b:I

    .line 237
    .line 238
    or-int/lit16 v13, v13, 0x800

    .line 239
    .line 240
    iput v13, v11, Lxwu;->b:I

    .line 241
    .line 242
    iput-boolean v6, v11, Lxwu;->j:Z

    .line 243
    .line 244
    invoke-virtual {v12}, Laawz;->O()V

    .line 245
    .line 246
    .line 247
    iget-object v11, v12, Laawz;->b:Laaxe;

    .line 248
    .line 249
    check-cast v11, Lxwu;

    .line 250
    .line 251
    iget v13, v11, Lxwu;->b:I

    .line 252
    .line 253
    const/high16 v14, 0x800000

    .line 254
    .line 255
    or-int/2addr v13, v14

    .line 256
    iput v13, v11, Lxwu;->b:I

    .line 257
    .line 258
    const/16 v13, 0xe

    .line 259
    .line 260
    iput v13, v11, Lxwu;->u:I

    .line 261
    .line 262
    sget-object v11, Lxpk;->a:Lxpk;

    .line 263
    .line 264
    invoke-virtual {v12}, Laawz;->O()V

    .line 265
    .line 266
    .line 267
    iget-object v13, v12, Laawz;->b:Laaxe;

    .line 268
    .line 269
    check-cast v13, Lxwu;

    .line 270
    .line 271
    invoke-static {v11}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 272
    .line 273
    .line 274
    iput-object v11, v13, Lxwu;->g:Lxpk;

    .line 275
    .line 276
    iget v11, v13, Lxwu;->b:I

    .line 277
    .line 278
    or-int/lit8 v11, v11, 0x20

    .line 279
    .line 280
    iput v11, v13, Lxwu;->b:I

    .line 281
    .line 282
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    .line 283
    .line 284
    .line 285
    move-result-object v11

    .line 286
    check-cast v11, Lxwu;

    .line 287
    .line 288
    invoke-virtual {v0}, Lfkr;->d()Laawz;

    .line 289
    .line 290
    .line 291
    move-result-object v12

    .line 292
    invoke-virtual {v12}, Laawz;->O()V

    .line 293
    .line 294
    .line 295
    iget-object v13, v12, Laawz;->b:Laaxe;

    .line 296
    .line 297
    check-cast v13, Lxqz;

    .line 298
    .line 299
    sget-object v14, Lxqz;->a:Lxqz;

    .line 300
    .line 301
    invoke-static {v11}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 302
    .line 303
    .line 304
    iput-object v11, v13, Lxqz;->i:Lxwu;

    .line 305
    .line 306
    iget v11, v13, Lxqz;->b:I

    .line 307
    .line 308
    or-int/2addr v11, v5

    .line 309
    iput v11, v13, Lxqz;->b:I

    .line 310
    .line 311
    invoke-virtual {v12}, Laawz;->O()V

    .line 312
    .line 313
    .line 314
    iget-object v11, v12, Laawz;->b:Laaxe;

    .line 315
    .line 316
    check-cast v11, Lxqz;

    .line 317
    .line 318
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 319
    .line 320
    .line 321
    iput-object v8, v11, Lxqz;->Q:Lxwr;

    .line 322
    .line 323
    iget v13, v11, Lxqz;->c:I

    .line 324
    .line 325
    const/high16 v14, 0x1000000

    .line 326
    .line 327
    or-int/2addr v13, v14

    .line 328
    iput v13, v11, Lxqz;->c:I

    .line 329
    .line 330
    invoke-virtual {v12}, Laawz;->O()V

    .line 331
    .line 332
    .line 333
    iget-object v11, v12, Laawz;->b:Laaxe;

    .line 334
    .line 335
    check-cast v11, Lxqz;

    .line 336
    .line 337
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 338
    .line 339
    .line 340
    iput-object v2, v11, Lxqz;->A:Lxwv;

    .line 341
    .line 342
    iget v13, v11, Lxqz;->b:I

    .line 343
    .line 344
    const/high16 v14, 0x4000000

    .line 345
    .line 346
    or-int/2addr v13, v14

    .line 347
    iput v13, v11, Lxqz;->b:I

    .line 348
    .line 349
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    .line 350
    .line 351
    .line 352
    move-result-object v11

    .line 353
    move-object v12, v11

    .line 354
    check-cast v12, Lxqz;

    .line 355
    .line 356
    sget-object v11, Lqqx;->a:Lomh;

    .line 357
    .line 358
    invoke-interface {v11}, Lomh;->g()Ljava/lang/Object;

    .line 359
    .line 360
    .line 361
    move-result-object v11

    .line 362
    check-cast v11, Ljava/lang/Boolean;

    .line 363
    .line 364
    invoke-virtual {v11}, Ljava/lang/Boolean;->booleanValue()Z

    .line 365
    .line 366
    .line 367
    move-result v11

    .line 368
    if-eqz v11, :cond_2

    .line 369
    .line 370
    iget-object v11, v0, Lfkr;->c:Lqhy;

    .line 371
    .line 372
    if-eqz v11, :cond_0

    .line 373
    .line 374
    sget-object v13, Lqrn;->a:Lqrn;

    .line 375
    .line 376
    const/4 v14, 0x3

    .line 377
    invoke-static {v14}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 378
    .line 379
    .line 380
    move-result-object v14

    .line 381
    new-array v15, v5, [Ljava/lang/Object;

    .line 382
    .line 383
    aput-object v12, v15, v7

    .line 384
    .line 385
    aput-object v14, v15, v6

    .line 386
    .line 387
    invoke-interface {v11, v13, v15}, Lqhy;->k(Lqic;[Ljava/lang/Object;)V

    .line 388
    .line 389
    .line 390
    goto :goto_1

    .line 391
    :cond_0
    sget-object v11, Lfkr;->a:Lxhg;

    .line 392
    .line 393
    invoke-virtual {v11}, Lxgw;->d()Lxhu;

    .line 394
    .line 395
    .line 396
    move-result-object v11

    .line 397
    check-cast v11, Lxhd;

    .line 398
    .line 399
    const-string v12, "processJetsonSessionCommitted"

    .line 400
    .line 401
    const/16 v13, 0x87

    .line 402
    .line 403
    invoke-interface {v11, v4, v12, v13, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 404
    .line 405
    .line 406
    move-result-object v11

    .line 407
    check-cast v11, Lxhd;

    .line 408
    .line 409
    const-string v12, "metricsDelegate is null."

    .line 410
    .line 411
    invoke-interface {v11, v12}, Lxhd;->t(Ljava/lang/String;)V

    .line 412
    .line 413
    .line 414
    :cond_1
    :goto_1
    move/from16 v18, v5

    .line 415
    .line 416
    move/from16 v19, v6

    .line 417
    .line 418
    goto :goto_2

    .line 419
    :cond_2
    iget-object v11, v0, Lfkr;->b:Lqhs;

    .line 420
    .line 421
    invoke-virtual {v0}, Lfkr;->c()Lqia;

    .line 422
    .line 423
    .line 424
    move-result-object v13

    .line 425
    check-cast v13, Lqhj;

    .line 426
    .line 427
    iget-wide v14, v13, Lqhj;->c:J

    .line 428
    .line 429
    invoke-virtual {v0}, Lfkr;->c()Lqia;

    .line 430
    .line 431
    .line 432
    move-result-object v13

    .line 433
    check-cast v13, Lqhj;

    .line 434
    .line 435
    move/from16 v18, v5

    .line 436
    .line 437
    move/from16 v19, v6

    .line 438
    .line 439
    iget-wide v5, v13, Lqhj;->d:J

    .line 440
    .line 441
    const/4 v13, 0x3

    .line 442
    move-wide/from16 v16, v5

    .line 443
    .line 444
    invoke-interface/range {v11 .. v17}, Lqhs;->f(Lxqz;IJJ)V

    .line 445
    .line 446
    .line 447
    :goto_2
    add-int/lit8 v10, v10, 0x1

    .line 448
    .line 449
    move/from16 v5, v18

    .line 450
    .line 451
    move/from16 v6, v19

    .line 452
    .line 453
    goto/16 :goto_0

    .line 454
    .line 455
    :cond_3
    move/from16 v19, v6

    .line 456
    .line 457
    goto/16 :goto_3

    .line 458
    .line 459
    :cond_4
    move/from16 v18, v5

    .line 460
    .line 461
    move/from16 v19, v6

    .line 462
    .line 463
    sget-object v2, Lfkv;->b:Lfkv;

    .line 464
    .line 465
    if-ne v2, v1, :cond_5

    .line 466
    .line 467
    iget-object v0, v0, Lfks;->g:Lfkr;

    .line 468
    .line 469
    aget-object v1, p2, v7

    .line 470
    .line 471
    check-cast v1, Lxsf;

    .line 472
    .line 473
    sget-object v2, Lxsa;->a:Lxsa;

    .line 474
    .line 475
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 476
    .line 477
    .line 478
    move-result-object v2

    .line 479
    sget-object v3, Lxrz;->c:Lxrz;

    .line 480
    .line 481
    invoke-virtual {v2}, Laawz;->O()V

    .line 482
    .line 483
    .line 484
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 485
    .line 486
    check-cast v4, Lxsa;

    .line 487
    .line 488
    iget v3, v3, Lxrz;->d:I

    .line 489
    .line 490
    iput v3, v4, Lxsa;->c:I

    .line 491
    .line 492
    iget v3, v4, Lxsa;->b:I

    .line 493
    .line 494
    or-int/lit8 v3, v3, 0x1

    .line 495
    .line 496
    iput v3, v4, Lxsa;->b:I

    .line 497
    .line 498
    invoke-virtual {v2}, Laawz;->O()V

    .line 499
    .line 500
    .line 501
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 502
    .line 503
    check-cast v3, Lxsa;

    .line 504
    .line 505
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 506
    .line 507
    .line 508
    iput-object v1, v3, Lxsa;->e:Lxsf;

    .line 509
    .line 510
    iget v1, v3, Lxsa;->b:I

    .line 511
    .line 512
    or-int/lit8 v1, v1, 0x4

    .line 513
    .line 514
    iput v1, v3, Lxsa;->b:I

    .line 515
    .line 516
    invoke-virtual {v0, v2}, Lfkr;->e(Laawz;)V

    .line 517
    .line 518
    .line 519
    goto :goto_3

    .line 520
    :cond_5
    sget-object v2, Lfkv;->a:Lfkv;

    .line 521
    .line 522
    const-string v5, "doProcessMetrics"

    .line 523
    .line 524
    const-string v6, "com/google/android/apps/inputmethod/libs/agenticdictation/metrics/AgenticDictationMetricsProcessorHelper"

    .line 525
    .line 526
    const-string v8, "AgenticDictationMetricsProcessorHelper.java"

    .line 527
    .line 528
    if-ne v2, v1, :cond_7

    .line 529
    .line 530
    aget-object v1, p2, v7

    .line 531
    .line 532
    if-nez v1, :cond_6

    .line 533
    .line 534
    sget-object v0, Lfks;->f:Lxhg;

    .line 535
    .line 536
    sget-object v1, Lood;->a:Lood;

    .line 537
    .line 538
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 539
    .line 540
    .line 541
    move-result-object v0

    .line 542
    const/16 v1, 0x25

    .line 543
    .line 544
    invoke-interface {v0, v6, v5, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 545
    .line 546
    .line 547
    move-result-object v0

    .line 548
    check-cast v0, Lxhd;

    .line 549
    .line 550
    const-string v1, "the 0th argument is null!"

    .line 551
    .line 552
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 553
    .line 554
    .line 555
    goto :goto_4

    .line 556
    :cond_6
    iget-object v0, v0, Lfks;->g:Lfkr;

    .line 557
    .line 558
    check-cast v1, Ljava/lang/Number;

    .line 559
    .line 560
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 561
    .line 562
    .line 563
    move-result v1

    .line 564
    sget-object v2, Lfkr;->a:Lxhg;

    .line 565
    .line 566
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 567
    .line 568
    .line 569
    move-result-object v2

    .line 570
    check-cast v2, Lxhd;

    .line 571
    .line 572
    const-string v5, "processJetsonUserRetry"

    .line 573
    .line 574
    const/16 v6, 0x4a

    .line 575
    .line 576
    invoke-interface {v2, v4, v5, v6, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 577
    .line 578
    .line 579
    move-result-object v2

    .line 580
    check-cast v2, Lxhd;

    .line 581
    .line 582
    const-string v3, "Processing user retry click, consecutive retries: %d"

    .line 583
    .line 584
    invoke-interface {v2, v3, v1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 585
    .line 586
    .line 587
    sget-object v2, Lxsa;->a:Lxsa;

    .line 588
    .line 589
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 590
    .line 591
    .line 592
    move-result-object v2

    .line 593
    sget-object v3, Lxrz;->b:Lxrz;

    .line 594
    .line 595
    invoke-virtual {v2}, Laawz;->O()V

    .line 596
    .line 597
    .line 598
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 599
    .line 600
    check-cast v4, Lxsa;

    .line 601
    .line 602
    iget v3, v3, Lxrz;->d:I

    .line 603
    .line 604
    iput v3, v4, Lxsa;->c:I

    .line 605
    .line 606
    iget v3, v4, Lxsa;->b:I

    .line 607
    .line 608
    or-int/lit8 v3, v3, 0x1

    .line 609
    .line 610
    iput v3, v4, Lxsa;->b:I

    .line 611
    .line 612
    invoke-virtual {v2}, Laawz;->O()V

    .line 613
    .line 614
    .line 615
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 616
    .line 617
    check-cast v3, Lxsa;

    .line 618
    .line 619
    iget v4, v3, Lxsa;->b:I

    .line 620
    .line 621
    or-int/lit8 v4, v4, 0x2

    .line 622
    .line 623
    iput v4, v3, Lxsa;->b:I

    .line 624
    .line 625
    iput v1, v3, Lxsa;->d:I

    .line 626
    .line 627
    invoke-virtual {v0, v2}, Lfkr;->e(Laawz;)V

    .line 628
    .line 629
    .line 630
    :goto_3
    move/from16 v6, v19

    .line 631
    .line 632
    goto :goto_5

    .line 633
    :cond_7
    sget-object v0, Lfks;->f:Lxhg;

    .line 634
    .line 635
    sget-object v2, Lood;->a:Lood;

    .line 636
    .line 637
    invoke-virtual {v0, v2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 638
    .line 639
    .line 640
    move-result-object v0

    .line 641
    const/16 v2, 0x2b

    .line 642
    .line 643
    invoke-interface {v0, v6, v5, v2, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 644
    .line 645
    .line 646
    move-result-object v0

    .line 647
    check-cast v0, Lxhd;

    .line 648
    .line 649
    const-string v2, "unhandled metricsType: %s"

    .line 650
    .line 651
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 652
    .line 653
    .line 654
    :goto_4
    move v6, v7

    .line 655
    :goto_5
    return v6
.end method
