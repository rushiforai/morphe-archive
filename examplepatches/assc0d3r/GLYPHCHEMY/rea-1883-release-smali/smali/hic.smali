.class public final Lhic;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lhib;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/4 v0, 0x4

    .line 2
    new-array v0, v0, [Lqic;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    sget-object v2, Lhid;->f:Lhid;

    .line 6
    .line 7
    aput-object v2, v0, v1

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    sget-object v2, Lhid;->a:Lhid;

    .line 11
    .line 12
    aput-object v2, v0, v1

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    sget-object v2, Lhid;->b:Lhid;

    .line 16
    .line 17
    aput-object v2, v0, v1

    .line 18
    .line 19
    const/4 v1, 0x3

    .line 20
    sget-object v2, Lhid;->g:Lhid;

    .line 21
    .line 22
    aput-object v2, v0, v1

    .line 23
    .line 24
    sput-object v0, Lhic;->a:[Lqic;

    .line 25
    .line 26
    const-string v0, "com/google/android/apps/inputmethod/libs/handwriting/metrics/HandwritingMetricsProcessorHelper"

    .line 27
    .line 28
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    sput-object v0, Lhic;->f:Lxhg;

    .line 33
    .line 34
    return-void
.end method

.method public constructor <init>(Lhib;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhic;->g:Lhib;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lhic;->a:[Lqic;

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
    sget-object v2, Lhid;->f:Lhid;

    .line 6
    .line 7
    const/4 v3, -0x1

    .line 8
    const-string v4, ""

    .line 9
    .line 10
    const-string v5, "com/google/android/apps/inputmethod/libs/handwriting/metrics/HandwritingMetricsProcessor"

    .line 11
    .line 12
    const-string v6, "HandwritingMetricsProcessor.java"

    .line 13
    .line 14
    const/4 v7, 0x3

    .line 15
    const/4 v9, 0x1

    .line 16
    const/4 v10, 0x0

    .line 17
    if-ne v2, v1, :cond_6

    .line 18
    .line 19
    iget-object v0, v0, Lhic;->g:Lhib;

    .line 20
    .line 21
    aget-object v1, p2, v10

    .line 22
    .line 23
    check-cast v1, Ljava/lang/String;

    .line 24
    .line 25
    aget-object v2, p2, v9

    .line 26
    .line 27
    check-cast v2, Lskw;

    .line 28
    .line 29
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 30
    .line 31
    .line 32
    move-result v11

    .line 33
    if-eqz v11, :cond_0

    .line 34
    .line 35
    sget-object v0, Lhib;->a:Lxin;

    .line 36
    .line 37
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    check-cast v0, Lxij;

    .line 42
    .line 43
    const-string v1, "processCommitVoice"

    .line 44
    .line 45
    const/16 v2, 0x188

    .line 46
    .line 47
    invoke-interface {v0, v5, v1, v2, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    check-cast v0, Lxij;

    .line 52
    .line 53
    const-string v1, "COMMIT_VOICE: committedText is empty."

    .line 54
    .line 55
    invoke-interface {v0, v1}, Lxij;->t(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    goto/16 :goto_7

    .line 59
    .line 60
    :cond_0
    if-eqz v2, :cond_1

    .line 61
    .line 62
    iget-object v4, v2, Lskw;->n:Ljava/lang/String;

    .line 63
    .line 64
    invoke-virtual {v2}, Lskw;->t()Ljava/util/Locale;

    .line 65
    .line 66
    .line 67
    move-result-object v5

    .line 68
    goto :goto_0

    .line 69
    :cond_1
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 70
    .line 71
    .line 72
    move-result-object v5

    .line 73
    :goto_0
    invoke-static {v5}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/Locale;)Landroid/icu/text/BreakIterator;

    .line 74
    .line 75
    .line 76
    move-result-object v5

    .line 77
    invoke-static {v5, v1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    invoke-static {v5}, La$$ExternalSyntheticApiModelOutline1;->m$3(Landroid/icu/text/BreakIterator;)I

    .line 81
    .line 82
    .line 83
    move-result v6

    .line 84
    invoke-static {v5}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 85
    .line 86
    .line 87
    move-result v11

    .line 88
    move v12, v11

    .line 89
    move v11, v6

    .line 90
    move v6, v12

    .line 91
    move v12, v10

    .line 92
    :goto_1
    if-eq v6, v3, :cond_5

    .line 93
    .line 94
    sub-int v13, v6, v11

    .line 95
    .line 96
    add-int/2addr v12, v13

    .line 97
    invoke-virtual {v1, v11, v6}, Ljava/lang/String;->subSequence(II)Ljava/lang/CharSequence;

    .line 98
    .line 99
    .line 100
    move-result-object v11

    .line 101
    invoke-interface {v11}, Ljava/lang/CharSequence;->length()I

    .line 102
    .line 103
    .line 104
    move-result v14

    .line 105
    move v15, v10

    .line 106
    :goto_2
    if-ge v15, v14, :cond_4

    .line 107
    .line 108
    invoke-static {v11, v15}, Ljava/lang/Character;->codePointAt(Ljava/lang/CharSequence;I)I

    .line 109
    .line 110
    .line 111
    move-result v16

    .line 112
    invoke-static/range {v16 .. v16}, Ljava/lang/Character;->isLetterOrDigit(I)Z

    .line 113
    .line 114
    .line 115
    move-result v17

    .line 116
    if-eqz v17, :cond_3

    .line 117
    .line 118
    sget-object v11, Lxwu;->a:Lxwu;

    .line 119
    .line 120
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    .line 121
    .line 122
    .line 123
    move-result-object v11

    .line 124
    sget-object v14, Lxpk;->a:Lxpk;

    .line 125
    .line 126
    invoke-virtual {v14}, Laaxe;->n()Laawz;

    .line 127
    .line 128
    .line 129
    move-result-object v14

    .line 130
    invoke-virtual {v14}, Laawz;->O()V

    .line 131
    .line 132
    .line 133
    iget-object v15, v14, Laawz;->b:Laaxe;

    .line 134
    .line 135
    check-cast v15, Lxpk;

    .line 136
    .line 137
    move/from16 v17, v3

    .line 138
    .line 139
    iget v3, v15, Lxpk;->b:I

    .line 140
    .line 141
    or-int/lit16 v3, v3, 0x80

    .line 142
    .line 143
    iput v3, v15, Lxpk;->b:I

    .line 144
    .line 145
    iput v10, v15, Lxpk;->j:I

    .line 146
    .line 147
    invoke-virtual {v14}, Laawz;->O()V

    .line 148
    .line 149
    .line 150
    iget-object v3, v14, Laawz;->b:Laaxe;

    .line 151
    .line 152
    check-cast v3, Lxpk;

    .line 153
    .line 154
    iget v15, v3, Lxpk;->b:I

    .line 155
    .line 156
    or-int/lit16 v15, v15, 0x100

    .line 157
    .line 158
    iput v15, v3, Lxpk;->b:I

    .line 159
    .line 160
    iput v10, v3, Lxpk;->k:I

    .line 161
    .line 162
    invoke-virtual {v11}, Laawz;->O()V

    .line 163
    .line 164
    .line 165
    iget-object v3, v11, Laawz;->b:Laaxe;

    .line 166
    .line 167
    check-cast v3, Lxwu;

    .line 168
    .line 169
    invoke-virtual {v14}, Laawz;->J()Laaxe;

    .line 170
    .line 171
    .line 172
    move-result-object v14

    .line 173
    check-cast v14, Lxpk;

    .line 174
    .line 175
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 176
    .line 177
    .line 178
    iput-object v14, v3, Lxwu;->g:Lxpk;

    .line 179
    .line 180
    iget v14, v3, Lxwu;->b:I

    .line 181
    .line 182
    or-int/lit8 v14, v14, 0x20

    .line 183
    .line 184
    iput v14, v3, Lxwu;->b:I

    .line 185
    .line 186
    invoke-static {}, Lj$/util/concurrent/ThreadLocalRandom;->current()Lj$/util/concurrent/ThreadLocalRandom;

    .line 187
    .line 188
    .line 189
    move-result-object v3

    .line 190
    const-wide v14, 0x7fffffffffffffffL

    .line 191
    .line 192
    .line 193
    .line 194
    .line 195
    invoke-virtual {v3, v14, v15}, Lj$/util/concurrent/ThreadLocalRandom;->nextLong(J)J

    .line 196
    .line 197
    .line 198
    move-result-wide v14

    .line 199
    const-wide/16 v18, 0x1

    .line 200
    .line 201
    add-long v14, v14, v18

    .line 202
    .line 203
    invoke-virtual {v11}, Laawz;->O()V

    .line 204
    .line 205
    .line 206
    iget-object v3, v11, Laawz;->b:Laaxe;

    .line 207
    .line 208
    check-cast v3, Lxwu;

    .line 209
    .line 210
    const/16 v18, 0x2

    .line 211
    .line 212
    iget v8, v3, Lxwu;->b:I

    .line 213
    .line 214
    const/high16 v16, -0x80000000

    .line 215
    .line 216
    or-int v8, v8, v16

    .line 217
    .line 218
    iput v8, v3, Lxwu;->b:I

    .line 219
    .line 220
    iput-wide v14, v3, Lxwu;->A:J

    .line 221
    .line 222
    invoke-virtual {v11}, Laawz;->O()V

    .line 223
    .line 224
    .line 225
    iget-object v3, v11, Laawz;->b:Laaxe;

    .line 226
    .line 227
    check-cast v3, Lxwu;

    .line 228
    .line 229
    iget v8, v3, Lxwu;->b:I

    .line 230
    .line 231
    or-int/lit8 v8, v8, 0x2

    .line 232
    .line 233
    iput v8, v3, Lxwu;->b:I

    .line 234
    .line 235
    iput v13, v3, Lxwu;->e:I

    .line 236
    .line 237
    invoke-virtual {v11}, Laawz;->O()V

    .line 238
    .line 239
    .line 240
    iget-object v3, v11, Laawz;->b:Laaxe;

    .line 241
    .line 242
    check-cast v3, Lxwu;

    .line 243
    .line 244
    iget v8, v3, Lxwu;->b:I

    .line 245
    .line 246
    const/high16 v13, 0x800000

    .line 247
    .line 248
    or-int/2addr v8, v13

    .line 249
    iput v8, v3, Lxwu;->b:I

    .line 250
    .line 251
    const/16 v8, 0xe

    .line 252
    .line 253
    iput v8, v3, Lxwu;->u:I

    .line 254
    .line 255
    invoke-virtual {v11}, Laawz;->O()V

    .line 256
    .line 257
    .line 258
    iget-object v3, v11, Laawz;->b:Laaxe;

    .line 259
    .line 260
    check-cast v3, Lxwu;

    .line 261
    .line 262
    iget v8, v3, Lxwu;->b:I

    .line 263
    .line 264
    or-int/lit16 v8, v8, 0x800

    .line 265
    .line 266
    iput v8, v3, Lxwu;->b:I

    .line 267
    .line 268
    iput-boolean v9, v3, Lxwu;->j:Z

    .line 269
    .line 270
    sget-object v3, Lxqz;->a:Lxqz;

    .line 271
    .line 272
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 273
    .line 274
    .line 275
    move-result-object v3

    .line 276
    invoke-virtual {v3}, Laawz;->O()V

    .line 277
    .line 278
    .line 279
    iget-object v8, v3, Laawz;->b:Laaxe;

    .line 280
    .line 281
    check-cast v8, Lxqz;

    .line 282
    .line 283
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    .line 284
    .line 285
    .line 286
    move-result-object v13

    .line 287
    check-cast v13, Lxwu;

    .line 288
    .line 289
    invoke-static {v13}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 290
    .line 291
    .line 292
    iput-object v13, v8, Lxqz;->i:Lxwu;

    .line 293
    .line 294
    iget v13, v8, Lxqz;->b:I

    .line 295
    .line 296
    or-int/lit8 v13, v13, 0x2

    .line 297
    .line 298
    iput v13, v8, Lxqz;->b:I

    .line 299
    .line 300
    sget-object v8, Lxwv;->a:Lxwv;

    .line 301
    .line 302
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 303
    .line 304
    .line 305
    move-result-object v8

    .line 306
    invoke-virtual {v8}, Laawz;->O()V

    .line 307
    .line 308
    .line 309
    iget-object v13, v8, Laawz;->b:Laaxe;

    .line 310
    .line 311
    check-cast v13, Lxwv;

    .line 312
    .line 313
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 314
    .line 315
    .line 316
    iget v14, v13, Lxwv;->b:I

    .line 317
    .line 318
    or-int/2addr v14, v9

    .line 319
    iput v14, v13, Lxwv;->b:I

    .line 320
    .line 321
    iput-object v4, v13, Lxwv;->c:Ljava/lang/String;

    .line 322
    .line 323
    invoke-virtual {v3}, Laawz;->O()V

    .line 324
    .line 325
    .line 326
    iget-object v13, v3, Laawz;->b:Laaxe;

    .line 327
    .line 328
    check-cast v13, Lxqz;

    .line 329
    .line 330
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 331
    .line 332
    .line 333
    move-result-object v8

    .line 334
    check-cast v8, Lxwv;

    .line 335
    .line 336
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 337
    .line 338
    .line 339
    iput-object v8, v13, Lxqz;->A:Lxwv;

    .line 340
    .line 341
    iget v8, v13, Lxqz;->b:I

    .line 342
    .line 343
    const/high16 v14, 0x4000000

    .line 344
    .line 345
    or-int/2addr v8, v14

    .line 346
    iput v8, v13, Lxqz;->b:I

    .line 347
    .line 348
    invoke-virtual {v0, v3, v7, v2}, Lhib;->k(Laawz;ILskw;)V

    .line 349
    .line 350
    .line 351
    iget-object v3, v0, Lhib;->h:Ljava/util/ArrayDeque;

    .line 352
    .line 353
    new-instance v8, Lhhz;

    .line 354
    .line 355
    invoke-virtual {v11}, Laawz;->I()Laawz;

    .line 356
    .line 357
    .line 358
    move-result-object v11

    .line 359
    invoke-virtual {v11}, Laawz;->O()V

    .line 360
    .line 361
    .line 362
    iget-object v13, v11, Laawz;->b:Laaxe;

    .line 363
    .line 364
    check-cast v13, Lxwu;

    .line 365
    .line 366
    iget v14, v13, Lxwu;->b:I

    .line 367
    .line 368
    const v15, -0x20000001

    .line 369
    .line 370
    .line 371
    and-int/2addr v14, v15

    .line 372
    iput v14, v13, Lxwu;->b:I

    .line 373
    .line 374
    iput v10, v13, Lxwu;->z:I

    .line 375
    .line 376
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    .line 377
    .line 378
    .line 379
    move-result-object v11

    .line 380
    check-cast v11, Lxwu;

    .line 381
    .line 382
    invoke-direct {v8, v11, v2, v12}, Lhhz;-><init>(Lxwu;Lskw;I)V

    .line 383
    .line 384
    .line 385
    invoke-virtual {v3, v8}, Ljava/util/ArrayDeque;->add(Ljava/lang/Object;)Z

    .line 386
    .line 387
    .line 388
    :goto_3
    invoke-virtual {v3}, Ljava/util/ArrayDeque;->size()I

    .line 389
    .line 390
    .line 391
    move-result v8

    .line 392
    const/16 v11, 0x32

    .line 393
    .line 394
    if-le v8, v11, :cond_2

    .line 395
    .line 396
    invoke-virtual {v3}, Ljava/util/ArrayDeque;->pollFirst()Ljava/lang/Object;

    .line 397
    .line 398
    .line 399
    goto :goto_3

    .line 400
    :cond_2
    move v12, v10

    .line 401
    goto :goto_4

    .line 402
    :cond_3
    move/from16 v17, v3

    .line 403
    .line 404
    invoke-static/range {v16 .. v16}, Ljava/lang/Character;->charCount(I)I

    .line 405
    .line 406
    .line 407
    move-result v3

    .line 408
    add-int/2addr v15, v3

    .line 409
    move/from16 v3, v17

    .line 410
    .line 411
    goto/16 :goto_2

    .line 412
    .line 413
    :cond_4
    move/from16 v17, v3

    .line 414
    .line 415
    :goto_4
    invoke-static {v5}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 416
    .line 417
    .line 418
    move-result v3

    .line 419
    move v11, v6

    .line 420
    move v6, v3

    .line 421
    move/from16 v3, v17

    .line 422
    .line 423
    goto/16 :goto_1

    .line 424
    .line 425
    :cond_5
    if-lez v12, :cond_13

    .line 426
    .line 427
    invoke-virtual {v0}, Lhib;->e()Lhhz;

    .line 428
    .line 429
    .line 430
    move-result-object v0

    .line 431
    if-eqz v0, :cond_13

    .line 432
    .line 433
    iget v1, v0, Lhhz;->d:I

    .line 434
    .line 435
    add-int/2addr v1, v12

    .line 436
    iput v1, v0, Lhhz;->d:I

    .line 437
    .line 438
    goto/16 :goto_7

    .line 439
    .line 440
    :cond_6
    move/from16 v17, v3

    .line 441
    .line 442
    const/16 v18, 0x2

    .line 443
    .line 444
    sget-object v2, Lhid;->a:Lhid;

    .line 445
    .line 446
    const-string v3, "Failed to find counter name for metrics type: %s."

    .line 447
    .line 448
    const-string v11, "the 3th argument is null!"

    .line 449
    .line 450
    const-string v12, "the 2th argument is null!"

    .line 451
    .line 452
    const/4 v13, 0x4

    .line 453
    const-string v14, "doProcessMetrics"

    .line 454
    .line 455
    const-string v15, "com/google/android/apps/inputmethod/libs/handwriting/metrics/HandwritingMetricsProcessorHelper"

    .line 456
    .line 457
    move/from16 v16, v7

    .line 458
    .line 459
    const-string v7, "HandwritingMetricsProcessorHelper.java"

    .line 460
    .line 461
    if-ne v2, v1, :cond_14

    .line 462
    .line 463
    aget-object v1, p2, v18

    .line 464
    .line 465
    if-nez v1, :cond_7

    .line 466
    .line 467
    sget-object v0, Lhic;->f:Lxhg;

    .line 468
    .line 469
    sget-object v1, Lood;->a:Lood;

    .line 470
    .line 471
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 472
    .line 473
    .line 474
    move-result-object v0

    .line 475
    const/16 v1, 0x21

    .line 476
    .line 477
    invoke-interface {v0, v15, v14, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 478
    .line 479
    .line 480
    move-result-object v0

    .line 481
    check-cast v0, Lxhd;

    .line 482
    .line 483
    invoke-interface {v0, v12}, Lxhd;->t(Ljava/lang/String;)V

    .line 484
    .line 485
    .line 486
    goto/16 :goto_b

    .line 487
    .line 488
    :cond_7
    aget-object v2, p2, v16

    .line 489
    .line 490
    if-nez v2, :cond_8

    .line 491
    .line 492
    sget-object v0, Lhic;->f:Lxhg;

    .line 493
    .line 494
    sget-object v1, Lood;->a:Lood;

    .line 495
    .line 496
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 497
    .line 498
    .line 499
    move-result-object v0

    .line 500
    const/16 v1, 0x25

    .line 501
    .line 502
    invoke-interface {v0, v15, v14, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 503
    .line 504
    .line 505
    move-result-object v0

    .line 506
    check-cast v0, Lxhd;

    .line 507
    .line 508
    invoke-interface {v0, v11}, Lxhd;->t(Ljava/lang/String;)V

    .line 509
    .line 510
    .line 511
    goto/16 :goto_b

    .line 512
    .line 513
    :cond_8
    iget-object v0, v0, Lhic;->g:Lhib;

    .line 514
    .line 515
    aget-object v2, p2, v10

    .line 516
    .line 517
    check-cast v2, Lxra;

    .line 518
    .line 519
    aget-object v7, p2, v9

    .line 520
    .line 521
    check-cast v7, Lskw;

    .line 522
    .line 523
    check-cast v1, Ljava/lang/Number;

    .line 524
    .line 525
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 526
    .line 527
    .line 528
    move-result v1

    .line 529
    aget-object v11, p2, v16

    .line 530
    .line 531
    check-cast v11, Ljava/lang/Boolean;

    .line 532
    .line 533
    invoke-virtual {v11}, Ljava/lang/Boolean;->booleanValue()Z

    .line 534
    .line 535
    .line 536
    move-result v11

    .line 537
    iget-object v12, v0, Lhib;->e:Lqia;

    .line 538
    .line 539
    check-cast v12, Lqhj;

    .line 540
    .line 541
    iget-object v14, v12, Lqhj;->b:Lqic;

    .line 542
    .line 543
    sget-object v15, Lhib;->b:Lwze;

    .line 544
    .line 545
    invoke-virtual {v15, v14}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 546
    .line 547
    .line 548
    move-result-object v15

    .line 549
    check-cast v15, Ljava/lang/String;

    .line 550
    .line 551
    if-eqz v7, :cond_9

    .line 552
    .line 553
    iget-object v4, v7, Lskw;->g:Ljava/lang/String;

    .line 554
    .line 555
    :cond_9
    const/high16 v19, 0x40000000    # 2.0f

    .line 556
    .line 557
    sget-object v8, Lhib;->c:Lxaf;

    .line 558
    .line 559
    invoke-virtual {v8, v4}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 560
    .line 561
    .line 562
    move-result v8

    .line 563
    if-eqz v8, :cond_a

    .line 564
    .line 565
    const-string v4, "CJ"

    .line 566
    .line 567
    goto :goto_5

    .line 568
    :cond_a
    sget-object v8, Lhib;->d:Lxaf;

    .line 569
    .line 570
    invoke-virtual {v8, v4}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 571
    .line 572
    .line 573
    move-result v4

    .line 574
    if-eqz v4, :cond_b

    .line 575
    .line 576
    const-string v4, "Indic"

    .line 577
    .line 578
    goto :goto_5

    .line 579
    :cond_b
    const-string v4, "Other"

    .line 580
    .line 581
    :goto_5
    if-eqz v15, :cond_c

    .line 582
    .line 583
    iget-object v3, v0, Lhib;->f:Lqhs;

    .line 584
    .line 585
    sget-object v5, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 586
    .line 587
    move/from16 v8, v18

    .line 588
    .line 589
    new-array v14, v8, [Ljava/lang/Object;

    .line 590
    .line 591
    aput-object v15, v14, v10

    .line 592
    .line 593
    aput-object v4, v14, v9

    .line 594
    .line 595
    const-string v4, "%s.%s"

    .line 596
    .line 597
    invoke-static {v5, v4, v14}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 598
    .line 599
    .line 600
    move-result-object v4

    .line 601
    iget v5, v2, Lxra;->x:I

    .line 602
    .line 603
    invoke-interface {v3, v4, v5}, Lqhs;->d(Ljava/lang/String;I)V

    .line 604
    .line 605
    .line 606
    goto :goto_6

    .line 607
    :cond_c
    sget-object v4, Lhib;->a:Lxin;

    .line 608
    .line 609
    sget-object v8, Lood;->a:Lood;

    .line 610
    .line 611
    invoke-virtual {v4, v8}, Lxin;->h(Ljava/util/logging/Level;)Lxij;

    .line 612
    .line 613
    .line 614
    move-result-object v4

    .line 615
    const-string v8, "processHandwritingOperation"

    .line 616
    .line 617
    const/16 v10, 0x14c

    .line 618
    .line 619
    invoke-interface {v4, v5, v8, v10, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 620
    .line 621
    .line 622
    move-result-object v4

    .line 623
    check-cast v4, Lxij;

    .line 624
    .line 625
    invoke-interface {v4, v3, v14}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 626
    .line 627
    .line 628
    :goto_6
    sget-object v3, Lxra;->b:Lxra;

    .line 629
    .line 630
    if-eq v2, v3, :cond_d

    .line 631
    .line 632
    sget-object v4, Lxra;->r:Lxra;

    .line 633
    .line 634
    if-eq v2, v4, :cond_d

    .line 635
    .line 636
    sget-object v4, Lxra;->s:Lxra;

    .line 637
    .line 638
    if-eq v2, v4, :cond_d

    .line 639
    .line 640
    sget-object v4, Lxra;->f:Lxra;

    .line 641
    .line 642
    if-eq v2, v4, :cond_d

    .line 643
    .line 644
    sget-object v4, Lxra;->g:Lxra;

    .line 645
    .line 646
    if-eq v2, v4, :cond_d

    .line 647
    .line 648
    sget-object v4, Lxra;->p:Lxra;

    .line 649
    .line 650
    if-eq v2, v4, :cond_d

    .line 651
    .line 652
    sget-object v4, Lxra;->h:Lxra;

    .line 653
    .line 654
    if-eq v2, v4, :cond_d

    .line 655
    .line 656
    sget-object v4, Lxra;->q:Lxra;

    .line 657
    .line 658
    if-ne v2, v4, :cond_e

    .line 659
    .line 660
    :cond_d
    iget-object v4, v0, Lhib;->h:Ljava/util/ArrayDeque;

    .line 661
    .line 662
    invoke-virtual {v4}, Ljava/util/ArrayDeque;->clear()V

    .line 663
    .line 664
    .line 665
    :cond_e
    sget-boolean v4, Lskm;->b:Z

    .line 666
    .line 667
    if-eqz v4, :cond_11

    .line 668
    .line 669
    iget-object v4, v0, Lhib;->i:Lyay;

    .line 670
    .line 671
    if-ne v2, v3, :cond_f

    .line 672
    .line 673
    new-instance v3, Lhia;

    .line 674
    .line 675
    iget-object v5, v4, Lyay;->b:Ljava/lang/Object;

    .line 676
    .line 677
    invoke-direct {v3}, Lhia;-><init>()V

    .line 678
    .line 679
    .line 680
    iput-object v3, v4, Lyay;->c:Ljava/lang/Object;

    .line 681
    .line 682
    :cond_f
    iget-object v3, v4, Lyay;->a:Ljava/lang/Object;

    .line 683
    .line 684
    check-cast v3, Lhia;

    .line 685
    .line 686
    invoke-virtual {v3, v2, v1}, Lhia;->b(Lxra;I)Z

    .line 687
    .line 688
    .line 689
    move-result v5

    .line 690
    if-eqz v5, :cond_10

    .line 691
    .line 692
    sget-object v5, Lhib;->a:Lxin;

    .line 693
    .line 694
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 695
    .line 696
    .line 697
    move-result-object v5

    .line 698
    check-cast v5, Lxij;

    .line 699
    .line 700
    const-string v8, "recordAndLog"

    .line 701
    .line 702
    const/16 v10, 0xb4

    .line 703
    .line 704
    const-string v14, "com/google/android/apps/inputmethod/libs/handwriting/metrics/HandwritingMetricsProcessor$LocalQualityMetrics"

    .line 705
    .line 706
    invoke-interface {v5, v14, v8, v10, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 707
    .line 708
    .line 709
    move-result-object v5

    .line 710
    check-cast v5, Lxij;

    .line 711
    .line 712
    invoke-virtual {v3}, Lhia;->a()Ljava/lang/String;

    .line 713
    .line 714
    .line 715
    move-result-object v3

    .line 716
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 717
    .line 718
    .line 719
    move-result-object v3

    .line 720
    const-string v8, "%s"

    .line 721
    .line 722
    const-string v10, "Process Lifetime Stats: "

    .line 723
    .line 724
    invoke-virtual {v10, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 725
    .line 726
    .line 727
    move-result-object v3

    .line 728
    invoke-interface {v5, v8, v3}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 729
    .line 730
    .line 731
    :cond_10
    iget-object v3, v4, Lyay;->c:Ljava/lang/Object;

    .line 732
    .line 733
    check-cast v3, Lhia;

    .line 734
    .line 735
    invoke-virtual {v3, v2, v1}, Lhia;->b(Lxra;I)Z

    .line 736
    .line 737
    .line 738
    move-result v3

    .line 739
    if-eqz v3, :cond_11

    .line 740
    .line 741
    sget-object v3, Lhib;->a:Lxin;

    .line 742
    .line 743
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 744
    .line 745
    .line 746
    move-result-object v3

    .line 747
    check-cast v3, Lxij;

    .line 748
    .line 749
    const-string v5, "recordAndLog"

    .line 750
    .line 751
    const/16 v8, 0xb8

    .line 752
    .line 753
    const-string v10, "com/google/android/apps/inputmethod/libs/handwriting/metrics/HandwritingMetricsProcessor$LocalQualityMetrics"

    .line 754
    .line 755
    invoke-interface {v3, v10, v5, v8, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 756
    .line 757
    .line 758
    move-result-object v3

    .line 759
    check-cast v3, Lxij;

    .line 760
    .line 761
    iget-object v4, v4, Lyay;->c:Ljava/lang/Object;

    .line 762
    .line 763
    check-cast v4, Lhia;

    .line 764
    .line 765
    invoke-virtual {v4}, Lhia;->a()Ljava/lang/String;

    .line 766
    .line 767
    .line 768
    move-result-object v4

    .line 769
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 770
    .line 771
    .line 772
    move-result-object v4

    .line 773
    const-string v5, "%s"

    .line 774
    .line 775
    const-string v6, "Session Lifetime Stats: "

    .line 776
    .line 777
    invoke-virtual {v6, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 778
    .line 779
    .line 780
    move-result-object v4

    .line 781
    invoke-interface {v3, v5, v4}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 782
    .line 783
    .line 784
    :cond_11
    sget-object v3, Lxrb;->a:Lxrb;

    .line 785
    .line 786
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 787
    .line 788
    .line 789
    move-result-object v3

    .line 790
    invoke-virtual {v3}, Laawz;->O()V

    .line 791
    .line 792
    .line 793
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 794
    .line 795
    check-cast v4, Lxrb;

    .line 796
    .line 797
    iget v2, v2, Lxra;->x:I

    .line 798
    .line 799
    iput v2, v4, Lxrb;->c:I

    .line 800
    .line 801
    iget v2, v4, Lxrb;->b:I

    .line 802
    .line 803
    or-int/2addr v2, v9

    .line 804
    iput v2, v4, Lxrb;->b:I

    .line 805
    .line 806
    sget-object v2, Lxwv;->a:Lxwv;

    .line 807
    .line 808
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 809
    .line 810
    .line 811
    move-result-object v2

    .line 812
    iget-object v4, v7, Lskw;->n:Ljava/lang/String;

    .line 813
    .line 814
    invoke-virtual {v2}, Laawz;->O()V

    .line 815
    .line 816
    .line 817
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 818
    .line 819
    check-cast v5, Lxwv;

    .line 820
    .line 821
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 822
    .line 823
    .line 824
    iget v6, v5, Lxwv;->b:I

    .line 825
    .line 826
    or-int/2addr v6, v9

    .line 827
    iput v6, v5, Lxwv;->b:I

    .line 828
    .line 829
    iput-object v4, v5, Lxwv;->c:Ljava/lang/String;

    .line 830
    .line 831
    invoke-virtual {v3}, Laawz;->O()V

    .line 832
    .line 833
    .line 834
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 835
    .line 836
    check-cast v4, Lxrb;

    .line 837
    .line 838
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 839
    .line 840
    .line 841
    move-result-object v2

    .line 842
    check-cast v2, Lxwv;

    .line 843
    .line 844
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 845
    .line 846
    .line 847
    iput-object v2, v4, Lxrb;->d:Lxwv;

    .line 848
    .line 849
    iget v2, v4, Lxrb;->b:I

    .line 850
    .line 851
    const/16 v18, 0x2

    .line 852
    .line 853
    or-int/lit8 v2, v2, 0x2

    .line 854
    .line 855
    iput v2, v4, Lxrb;->b:I

    .line 856
    .line 857
    invoke-virtual {v3}, Laawz;->O()V

    .line 858
    .line 859
    .line 860
    iget-object v2, v3, Laawz;->b:Laaxe;

    .line 861
    .line 862
    check-cast v2, Lxrb;

    .line 863
    .line 864
    iget v4, v2, Lxrb;->b:I

    .line 865
    .line 866
    or-int/lit8 v4, v4, 0x10

    .line 867
    .line 868
    iput v4, v2, Lxrb;->b:I

    .line 869
    .line 870
    iput-boolean v11, v2, Lxrb;->f:Z

    .line 871
    .line 872
    if-lez v1, :cond_12

    .line 873
    .line 874
    sget-object v2, Lxpk;->a:Lxpk;

    .line 875
    .line 876
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 877
    .line 878
    .line 879
    move-result-object v2

    .line 880
    invoke-virtual {v2}, Laawz;->O()V

    .line 881
    .line 882
    .line 883
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 884
    .line 885
    check-cast v4, Lxpk;

    .line 886
    .line 887
    iget v5, v4, Lxpk;->b:I

    .line 888
    .line 889
    or-int/lit8 v5, v5, 0x40

    .line 890
    .line 891
    iput v5, v4, Lxpk;->b:I

    .line 892
    .line 893
    iput v1, v4, Lxpk;->i:I

    .line 894
    .line 895
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 896
    .line 897
    .line 898
    move-result-object v1

    .line 899
    check-cast v1, Lxpk;

    .line 900
    .line 901
    invoke-virtual {v3}, Laawz;->O()V

    .line 902
    .line 903
    .line 904
    iget-object v2, v3, Laawz;->b:Laaxe;

    .line 905
    .line 906
    check-cast v2, Lxrb;

    .line 907
    .line 908
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 909
    .line 910
    .line 911
    iput-object v1, v2, Lxrb;->e:Lxpk;

    .line 912
    .line 913
    iget v1, v2, Lxrb;->b:I

    .line 914
    .line 915
    or-int/2addr v1, v13

    .line 916
    iput v1, v2, Lxrb;->b:I

    .line 917
    .line 918
    :cond_12
    sget-object v1, Lxqz;->a:Lxqz;

    .line 919
    .line 920
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 921
    .line 922
    .line 923
    move-result-object v1

    .line 924
    invoke-virtual {v1}, Laawz;->O()V

    .line 925
    .line 926
    .line 927
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 928
    .line 929
    check-cast v2, Lxqz;

    .line 930
    .line 931
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 932
    .line 933
    .line 934
    move-result-object v3

    .line 935
    check-cast v3, Lxrb;

    .line 936
    .line 937
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 938
    .line 939
    .line 940
    iput-object v3, v2, Lxqz;->M:Lxrb;

    .line 941
    .line 942
    iget v3, v2, Lxqz;->c:I

    .line 943
    .line 944
    or-int/lit16 v3, v3, 0x800

    .line 945
    .line 946
    iput v3, v2, Lxqz;->c:I

    .line 947
    .line 948
    iget-object v2, v0, Lhib;->g:Landroid/content/Context;

    .line 949
    .line 950
    invoke-static {v2}, Lqjq;->a(Landroid/content/Context;)Lqjq;

    .line 951
    .line 952
    .line 953
    move-result-object v2

    .line 954
    iget-object v2, v2, Lqjq;->a:Lxtr;

    .line 955
    .line 956
    invoke-virtual {v1}, Laawz;->O()V

    .line 957
    .line 958
    .line 959
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 960
    .line 961
    check-cast v3, Lxqz;

    .line 962
    .line 963
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 964
    .line 965
    .line 966
    iput-object v2, v3, Lxqz;->E:Lxtr;

    .line 967
    .line 968
    iget v2, v3, Lxqz;->b:I

    .line 969
    .line 970
    or-int v2, v2, v19

    .line 971
    .line 972
    iput v2, v3, Lxqz;->b:I

    .line 973
    .line 974
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 975
    .line 976
    .line 977
    move-result-object v1

    .line 978
    move-object v2, v1

    .line 979
    check-cast v2, Lxqz;

    .line 980
    .line 981
    iget-object v1, v0, Lhib;->f:Lqhs;

    .line 982
    .line 983
    iget-wide v4, v12, Lqhj;->c:J

    .line 984
    .line 985
    iget-wide v6, v12, Lqhj;->d:J

    .line 986
    .line 987
    const/16 v3, 0x49

    .line 988
    .line 989
    invoke-interface/range {v1 .. v7}, Lqhs;->f(Lxqz;IJJ)V

    .line 990
    .line 991
    .line 992
    :cond_13
    :goto_7
    move/from16 v16, v9

    .line 993
    .line 994
    goto/16 :goto_a

    .line 995
    .line 996
    :cond_14
    const/high16 v19, 0x40000000    # 2.0f

    .line 997
    .line 998
    sget-object v2, Lhid;->b:Lhid;

    .line 999
    .line 1000
    const-string v4, "the 1th argument is null!"

    .line 1001
    .line 1002
    const-string v8, "the 0th argument is null!"

    .line 1003
    .line 1004
    if-ne v2, v1, :cond_1b

    .line 1005
    .line 1006
    aget-object v1, p2, v10

    .line 1007
    .line 1008
    if-nez v1, :cond_15

    .line 1009
    .line 1010
    sget-object v0, Lhic;->f:Lxhg;

    .line 1011
    .line 1012
    sget-object v1, Lood;->a:Lood;

    .line 1013
    .line 1014
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1015
    .line 1016
    .line 1017
    move-result-object v0

    .line 1018
    const/16 v1, 0x2c

    .line 1019
    .line 1020
    invoke-interface {v0, v15, v14, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1021
    .line 1022
    .line 1023
    move-result-object v0

    .line 1024
    check-cast v0, Lxhd;

    .line 1025
    .line 1026
    invoke-interface {v0, v8}, Lxhd;->t(Ljava/lang/String;)V

    .line 1027
    .line 1028
    .line 1029
    goto/16 :goto_b

    .line 1030
    .line 1031
    :cond_15
    aget-object v2, p2, v9

    .line 1032
    .line 1033
    if-nez v2, :cond_16

    .line 1034
    .line 1035
    sget-object v0, Lhic;->f:Lxhg;

    .line 1036
    .line 1037
    sget-object v1, Lood;->a:Lood;

    .line 1038
    .line 1039
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1040
    .line 1041
    .line 1042
    move-result-object v0

    .line 1043
    const/16 v1, 0x30

    .line 1044
    .line 1045
    invoke-interface {v0, v15, v14, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1046
    .line 1047
    .line 1048
    move-result-object v0

    .line 1049
    check-cast v0, Lxhd;

    .line 1050
    .line 1051
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 1052
    .line 1053
    .line 1054
    goto/16 :goto_b

    .line 1055
    .line 1056
    :cond_16
    const/16 v18, 0x2

    .line 1057
    .line 1058
    aget-object v2, p2, v18

    .line 1059
    .line 1060
    if-nez v2, :cond_17

    .line 1061
    .line 1062
    sget-object v0, Lhic;->f:Lxhg;

    .line 1063
    .line 1064
    sget-object v1, Lood;->a:Lood;

    .line 1065
    .line 1066
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1067
    .line 1068
    .line 1069
    move-result-object v0

    .line 1070
    const/16 v1, 0x34

    .line 1071
    .line 1072
    invoke-interface {v0, v15, v14, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1073
    .line 1074
    .line 1075
    move-result-object v0

    .line 1076
    check-cast v0, Lxhd;

    .line 1077
    .line 1078
    invoke-interface {v0, v12}, Lxhd;->t(Ljava/lang/String;)V

    .line 1079
    .line 1080
    .line 1081
    goto/16 :goto_b

    .line 1082
    .line 1083
    :cond_17
    aget-object v2, p2, v16

    .line 1084
    .line 1085
    if-nez v2, :cond_18

    .line 1086
    .line 1087
    sget-object v0, Lhic;->f:Lxhg;

    .line 1088
    .line 1089
    sget-object v1, Lood;->a:Lood;

    .line 1090
    .line 1091
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1092
    .line 1093
    .line 1094
    move-result-object v0

    .line 1095
    const/16 v1, 0x38

    .line 1096
    .line 1097
    invoke-interface {v0, v15, v14, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1098
    .line 1099
    .line 1100
    move-result-object v0

    .line 1101
    check-cast v0, Lxhd;

    .line 1102
    .line 1103
    invoke-interface {v0, v11}, Lxhd;->t(Ljava/lang/String;)V

    .line 1104
    .line 1105
    .line 1106
    goto/16 :goto_b

    .line 1107
    .line 1108
    :cond_18
    const/4 v2, 0x5

    .line 1109
    aget-object v4, p2, v2

    .line 1110
    .line 1111
    if-nez v4, :cond_19

    .line 1112
    .line 1113
    sget-object v0, Lhic;->f:Lxhg;

    .line 1114
    .line 1115
    sget-object v1, Lood;->a:Lood;

    .line 1116
    .line 1117
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1118
    .line 1119
    .line 1120
    move-result-object v0

    .line 1121
    const/16 v1, 0x3c

    .line 1122
    .line 1123
    invoke-interface {v0, v15, v14, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1124
    .line 1125
    .line 1126
    move-result-object v0

    .line 1127
    check-cast v0, Lxhd;

    .line 1128
    .line 1129
    const-string v1, "the 5th argument is null!"

    .line 1130
    .line 1131
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1132
    .line 1133
    .line 1134
    goto/16 :goto_b

    .line 1135
    .line 1136
    :cond_19
    iget-object v0, v0, Lhic;->g:Lhib;

    .line 1137
    .line 1138
    check-cast v1, Ljava/lang/Number;

    .line 1139
    .line 1140
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 1141
    .line 1142
    .line 1143
    move-result v1

    .line 1144
    aget-object v4, p2, v9

    .line 1145
    .line 1146
    check-cast v4, Ljava/lang/Number;

    .line 1147
    .line 1148
    invoke-virtual {v4}, Ljava/lang/Number;->intValue()I

    .line 1149
    .line 1150
    .line 1151
    move-result v4

    .line 1152
    const/16 v18, 0x2

    .line 1153
    .line 1154
    aget-object v7, p2, v18

    .line 1155
    .line 1156
    check-cast v7, Ljava/lang/Boolean;

    .line 1157
    .line 1158
    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1159
    .line 1160
    .line 1161
    move-result v7

    .line 1162
    aget-object v8, p2, v16

    .line 1163
    .line 1164
    check-cast v8, Ljava/lang/Number;

    .line 1165
    .line 1166
    invoke-virtual {v8}, Ljava/lang/Number;->intValue()I

    .line 1167
    .line 1168
    .line 1169
    move-result v8

    .line 1170
    aget-object v10, p2, v13

    .line 1171
    .line 1172
    check-cast v10, Lskw;

    .line 1173
    .line 1174
    aget-object v2, p2, v2

    .line 1175
    .line 1176
    check-cast v2, Ljava/lang/Boolean;

    .line 1177
    .line 1178
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1179
    .line 1180
    .line 1181
    move-result v2

    .line 1182
    iget-object v11, v0, Lhib;->e:Lqia;

    .line 1183
    .line 1184
    check-cast v11, Lqhj;

    .line 1185
    .line 1186
    iget-object v12, v11, Lqhj;->b:Lqic;

    .line 1187
    .line 1188
    sget-object v14, Lhib;->b:Lwze;

    .line 1189
    .line 1190
    invoke-virtual {v14, v12}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1191
    .line 1192
    .line 1193
    move-result-object v14

    .line 1194
    check-cast v14, Ljava/lang/String;

    .line 1195
    .line 1196
    if-nez v14, :cond_1a

    .line 1197
    .line 1198
    sget-object v14, Lhib;->a:Lxin;

    .line 1199
    .line 1200
    sget-object v15, Lood;->a:Lood;

    .line 1201
    .line 1202
    invoke-virtual {v14, v15}, Lxin;->h(Ljava/util/logging/Level;)Lxij;

    .line 1203
    .line 1204
    .line 1205
    move-result-object v14

    .line 1206
    const-string v15, "processCounterMetrics"

    .line 1207
    .line 1208
    move/from16 v16, v9

    .line 1209
    .line 1210
    const/16 v9, 0x118

    .line 1211
    .line 1212
    invoke-interface {v14, v5, v15, v9, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1213
    .line 1214
    .line 1215
    move-result-object v5

    .line 1216
    check-cast v5, Lxij;

    .line 1217
    .line 1218
    invoke-interface {v5, v3, v12}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1219
    .line 1220
    .line 1221
    goto :goto_8

    .line 1222
    :cond_1a
    move/from16 v16, v9

    .line 1223
    .line 1224
    :goto_8
    sget-object v3, Lxpk;->a:Lxpk;

    .line 1225
    .line 1226
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 1227
    .line 1228
    .line 1229
    move-result-object v3

    .line 1230
    invoke-virtual {v3}, Laawz;->O()V

    .line 1231
    .line 1232
    .line 1233
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 1234
    .line 1235
    check-cast v5, Lxpk;

    .line 1236
    .line 1237
    iget v6, v5, Lxpk;->b:I

    .line 1238
    .line 1239
    or-int/lit8 v6, v6, 0x40

    .line 1240
    .line 1241
    iput v6, v5, Lxpk;->b:I

    .line 1242
    .line 1243
    iput v4, v5, Lxpk;->i:I

    .line 1244
    .line 1245
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 1246
    .line 1247
    .line 1248
    move-result-object v3

    .line 1249
    check-cast v3, Lxpk;

    .line 1250
    .line 1251
    sget-object v4, Lxqz;->a:Lxqz;

    .line 1252
    .line 1253
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 1254
    .line 1255
    .line 1256
    move-result-object v4

    .line 1257
    sget-object v5, Lxrc;->a:Lxrc;

    .line 1258
    .line 1259
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 1260
    .line 1261
    .line 1262
    move-result-object v5

    .line 1263
    invoke-virtual {v5}, Laawz;->O()V

    .line 1264
    .line 1265
    .line 1266
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 1267
    .line 1268
    check-cast v6, Lxrc;

    .line 1269
    .line 1270
    iget v9, v6, Lxrc;->b:I

    .line 1271
    .line 1272
    or-int/lit8 v9, v9, 0x1

    .line 1273
    .line 1274
    iput v9, v6, Lxrc;->b:I

    .line 1275
    .line 1276
    iput v1, v6, Lxrc;->c:I

    .line 1277
    .line 1278
    invoke-virtual {v5}, Laawz;->O()V

    .line 1279
    .line 1280
    .line 1281
    iget-object v1, v5, Laawz;->b:Laaxe;

    .line 1282
    .line 1283
    check-cast v1, Lxrc;

    .line 1284
    .line 1285
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1286
    .line 1287
    .line 1288
    iput-object v3, v1, Lxrc;->e:Lxpk;

    .line 1289
    .line 1290
    iget v3, v1, Lxrc;->b:I

    .line 1291
    .line 1292
    or-int/2addr v3, v13

    .line 1293
    iput v3, v1, Lxrc;->b:I

    .line 1294
    .line 1295
    sget-object v1, Lxwv;->a:Lxwv;

    .line 1296
    .line 1297
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 1298
    .line 1299
    .line 1300
    move-result-object v1

    .line 1301
    iget-object v3, v10, Lskw;->n:Ljava/lang/String;

    .line 1302
    .line 1303
    invoke-virtual {v1}, Laawz;->O()V

    .line 1304
    .line 1305
    .line 1306
    iget-object v6, v1, Laawz;->b:Laaxe;

    .line 1307
    .line 1308
    check-cast v6, Lxwv;

    .line 1309
    .line 1310
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1311
    .line 1312
    .line 1313
    iget v9, v6, Lxwv;->b:I

    .line 1314
    .line 1315
    or-int/lit8 v9, v9, 0x1

    .line 1316
    .line 1317
    iput v9, v6, Lxwv;->b:I

    .line 1318
    .line 1319
    iput-object v3, v6, Lxwv;->c:Ljava/lang/String;

    .line 1320
    .line 1321
    invoke-virtual {v5}, Laawz;->O()V

    .line 1322
    .line 1323
    .line 1324
    iget-object v3, v5, Laawz;->b:Laaxe;

    .line 1325
    .line 1326
    check-cast v3, Lxrc;

    .line 1327
    .line 1328
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 1329
    .line 1330
    .line 1331
    move-result-object v1

    .line 1332
    check-cast v1, Lxwv;

    .line 1333
    .line 1334
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1335
    .line 1336
    .line 1337
    iput-object v1, v3, Lxrc;->f:Lxwv;

    .line 1338
    .line 1339
    iget v1, v3, Lxrc;->b:I

    .line 1340
    .line 1341
    or-int/lit8 v1, v1, 0x8

    .line 1342
    .line 1343
    iput v1, v3, Lxrc;->b:I

    .line 1344
    .line 1345
    invoke-virtual {v5}, Laawz;->O()V

    .line 1346
    .line 1347
    .line 1348
    iget-object v1, v5, Laawz;->b:Laaxe;

    .line 1349
    .line 1350
    check-cast v1, Lxrc;

    .line 1351
    .line 1352
    iget v3, v1, Lxrc;->b:I

    .line 1353
    .line 1354
    const/16 v18, 0x2

    .line 1355
    .line 1356
    or-int/lit8 v3, v3, 0x2

    .line 1357
    .line 1358
    iput v3, v1, Lxrc;->b:I

    .line 1359
    .line 1360
    iput-boolean v7, v1, Lxrc;->d:Z

    .line 1361
    .line 1362
    sget-object v1, Lxvz;->a:Lxvz;

    .line 1363
    .line 1364
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 1365
    .line 1366
    .line 1367
    move-result-object v1

    .line 1368
    invoke-virtual {v1}, Laawz;->O()V

    .line 1369
    .line 1370
    .line 1371
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 1372
    .line 1373
    check-cast v3, Lxvz;

    .line 1374
    .line 1375
    iget v6, v3, Lxvz;->b:I

    .line 1376
    .line 1377
    or-int/lit8 v6, v6, 0x1

    .line 1378
    .line 1379
    iput v6, v3, Lxvz;->b:I

    .line 1380
    .line 1381
    iput v8, v3, Lxvz;->c:I

    .line 1382
    .line 1383
    invoke-virtual {v5}, Laawz;->O()V

    .line 1384
    .line 1385
    .line 1386
    iget-object v3, v5, Laawz;->b:Laaxe;

    .line 1387
    .line 1388
    check-cast v3, Lxrc;

    .line 1389
    .line 1390
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 1391
    .line 1392
    .line 1393
    move-result-object v1

    .line 1394
    check-cast v1, Lxvz;

    .line 1395
    .line 1396
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1397
    .line 1398
    .line 1399
    iput-object v1, v3, Lxrc;->g:Lxvz;

    .line 1400
    .line 1401
    iget v1, v3, Lxrc;->b:I

    .line 1402
    .line 1403
    or-int/lit8 v1, v1, 0x10

    .line 1404
    .line 1405
    iput v1, v3, Lxrc;->b:I

    .line 1406
    .line 1407
    invoke-virtual {v5}, Laawz;->O()V

    .line 1408
    .line 1409
    .line 1410
    iget-object v1, v5, Laawz;->b:Laaxe;

    .line 1411
    .line 1412
    check-cast v1, Lxrc;

    .line 1413
    .line 1414
    iget v3, v1, Lxrc;->b:I

    .line 1415
    .line 1416
    or-int/lit8 v3, v3, 0x20

    .line 1417
    .line 1418
    iput v3, v1, Lxrc;->b:I

    .line 1419
    .line 1420
    iput-boolean v2, v1, Lxrc;->h:Z

    .line 1421
    .line 1422
    invoke-virtual {v4}, Laawz;->O()V

    .line 1423
    .line 1424
    .line 1425
    iget-object v1, v4, Laawz;->b:Laaxe;

    .line 1426
    .line 1427
    check-cast v1, Lxqz;

    .line 1428
    .line 1429
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 1430
    .line 1431
    .line 1432
    move-result-object v2

    .line 1433
    check-cast v2, Lxrc;

    .line 1434
    .line 1435
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1436
    .line 1437
    .line 1438
    iput-object v2, v1, Lxqz;->L:Lxrc;

    .line 1439
    .line 1440
    iget v2, v1, Lxqz;->c:I

    .line 1441
    .line 1442
    or-int/lit16 v2, v2, 0x400

    .line 1443
    .line 1444
    iput v2, v1, Lxqz;->c:I

    .line 1445
    .line 1446
    iget-object v1, v0, Lhib;->g:Landroid/content/Context;

    .line 1447
    .line 1448
    invoke-static {v1}, Lqjq;->a(Landroid/content/Context;)Lqjq;

    .line 1449
    .line 1450
    .line 1451
    move-result-object v1

    .line 1452
    iget-object v1, v1, Lqjq;->a:Lxtr;

    .line 1453
    .line 1454
    invoke-virtual {v4}, Laawz;->O()V

    .line 1455
    .line 1456
    .line 1457
    iget-object v2, v4, Laawz;->b:Laaxe;

    .line 1458
    .line 1459
    check-cast v2, Lxqz;

    .line 1460
    .line 1461
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1462
    .line 1463
    .line 1464
    iput-object v1, v2, Lxqz;->E:Lxtr;

    .line 1465
    .line 1466
    iget v1, v2, Lxqz;->b:I

    .line 1467
    .line 1468
    or-int v1, v1, v19

    .line 1469
    .line 1470
    iput v1, v2, Lxqz;->b:I

    .line 1471
    .line 1472
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 1473
    .line 1474
    .line 1475
    move-result-object v1

    .line 1476
    move-object v2, v1

    .line 1477
    check-cast v2, Lxqz;

    .line 1478
    .line 1479
    iget-object v1, v0, Lhib;->f:Lqhs;

    .line 1480
    .line 1481
    iget-wide v4, v11, Lqhj;->c:J

    .line 1482
    .line 1483
    iget-wide v6, v11, Lqhj;->d:J

    .line 1484
    .line 1485
    const/16 v3, 0x48

    .line 1486
    .line 1487
    invoke-interface/range {v1 .. v7}, Lqhs;->f(Lxqz;IJJ)V

    .line 1488
    .line 1489
    .line 1490
    goto/16 :goto_a

    .line 1491
    .line 1492
    :cond_1b
    move/from16 v16, v9

    .line 1493
    .line 1494
    sget-object v2, Lhid;->g:Lhid;

    .line 1495
    .line 1496
    if-ne v2, v1, :cond_21

    .line 1497
    .line 1498
    aget-object v1, p2, v10

    .line 1499
    .line 1500
    if-nez v1, :cond_1c

    .line 1501
    .line 1502
    sget-object v0, Lhic;->f:Lxhg;

    .line 1503
    .line 1504
    sget-object v1, Lood;->a:Lood;

    .line 1505
    .line 1506
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1507
    .line 1508
    .line 1509
    move-result-object v0

    .line 1510
    const/16 v1, 0x43

    .line 1511
    .line 1512
    invoke-interface {v0, v15, v14, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1513
    .line 1514
    .line 1515
    move-result-object v0

    .line 1516
    check-cast v0, Lxhd;

    .line 1517
    .line 1518
    invoke-interface {v0, v8}, Lxhd;->t(Ljava/lang/String;)V

    .line 1519
    .line 1520
    .line 1521
    goto/16 :goto_b

    .line 1522
    .line 1523
    :cond_1c
    aget-object v2, p2, v16

    .line 1524
    .line 1525
    if-nez v2, :cond_1d

    .line 1526
    .line 1527
    sget-object v0, Lhic;->f:Lxhg;

    .line 1528
    .line 1529
    sget-object v1, Lood;->a:Lood;

    .line 1530
    .line 1531
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1532
    .line 1533
    .line 1534
    move-result-object v0

    .line 1535
    const/16 v1, 0x47

    .line 1536
    .line 1537
    invoke-interface {v0, v15, v14, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1538
    .line 1539
    .line 1540
    move-result-object v0

    .line 1541
    check-cast v0, Lxhd;

    .line 1542
    .line 1543
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 1544
    .line 1545
    .line 1546
    goto :goto_b

    .line 1547
    :cond_1d
    iget-object v0, v0, Lhic;->g:Lhib;

    .line 1548
    .line 1549
    check-cast v1, Ljava/lang/Boolean;

    .line 1550
    .line 1551
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1552
    .line 1553
    .line 1554
    move-result v1

    .line 1555
    aget-object v2, p2, v16

    .line 1556
    .line 1557
    check-cast v2, Ljava/lang/Boolean;

    .line 1558
    .line 1559
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1560
    .line 1561
    .line 1562
    move-result v2

    .line 1563
    if-eqz v2, :cond_1e

    .line 1564
    .line 1565
    :goto_9
    iget-object v1, v0, Lhib;->h:Ljava/util/ArrayDeque;

    .line 1566
    .line 1567
    invoke-virtual {v1}, Ljava/util/ArrayDeque;->isEmpty()Z

    .line 1568
    .line 1569
    .line 1570
    move-result v2

    .line 1571
    if-nez v2, :cond_20

    .line 1572
    .line 1573
    invoke-virtual {v1}, Ljava/util/ArrayDeque;->pollLast()Ljava/lang/Object;

    .line 1574
    .line 1575
    .line 1576
    move-result-object v1

    .line 1577
    check-cast v1, Lhhz;

    .line 1578
    .line 1579
    invoke-virtual {v0, v1}, Lhib;->j(Lhhz;)V

    .line 1580
    .line 1581
    .line 1582
    goto :goto_9

    .line 1583
    :cond_1e
    invoke-virtual {v0}, Lhib;->e()Lhhz;

    .line 1584
    .line 1585
    .line 1586
    move-result-object v2

    .line 1587
    if-eqz v2, :cond_20

    .line 1588
    .line 1589
    if-eqz v1, :cond_1f

    .line 1590
    .line 1591
    iget-object v1, v0, Lhib;->h:Ljava/util/ArrayDeque;

    .line 1592
    .line 1593
    invoke-virtual {v1}, Ljava/util/ArrayDeque;->pollLast()Ljava/lang/Object;

    .line 1594
    .line 1595
    .line 1596
    invoke-virtual {v0, v2}, Lhib;->j(Lhhz;)V

    .line 1597
    .line 1598
    .line 1599
    goto :goto_a

    .line 1600
    :cond_1f
    iget v1, v2, Lhhz;->d:I

    .line 1601
    .line 1602
    add-int/lit8 v1, v1, -0x1

    .line 1603
    .line 1604
    iput v1, v2, Lhhz;->d:I

    .line 1605
    .line 1606
    if-gtz v1, :cond_20

    .line 1607
    .line 1608
    iget-object v1, v0, Lhib;->h:Ljava/util/ArrayDeque;

    .line 1609
    .line 1610
    invoke-virtual {v1}, Ljava/util/ArrayDeque;->pollLast()Ljava/lang/Object;

    .line 1611
    .line 1612
    .line 1613
    invoke-virtual {v0, v2}, Lhib;->j(Lhhz;)V

    .line 1614
    .line 1615
    .line 1616
    :cond_20
    :goto_a
    move/from16 v9, v16

    .line 1617
    .line 1618
    goto :goto_c

    .line 1619
    :cond_21
    sget-object v0, Lhic;->f:Lxhg;

    .line 1620
    .line 1621
    sget-object v2, Lood;->a:Lood;

    .line 1622
    .line 1623
    invoke-virtual {v0, v2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1624
    .line 1625
    .line 1626
    move-result-object v0

    .line 1627
    const/16 v2, 0x4d

    .line 1628
    .line 1629
    invoke-interface {v0, v15, v14, v2, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1630
    .line 1631
    .line 1632
    move-result-object v0

    .line 1633
    check-cast v0, Lxhd;

    .line 1634
    .line 1635
    const-string v2, "unhandled metricsType: %s"

    .line 1636
    .line 1637
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1638
    .line 1639
    .line 1640
    :goto_b
    move v9, v10

    .line 1641
    :goto_c
    return v9
.end method
