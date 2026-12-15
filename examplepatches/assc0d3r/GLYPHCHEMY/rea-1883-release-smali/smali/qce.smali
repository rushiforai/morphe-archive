.class public final Lqce;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lqcd;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/4 v0, 0x5

    .line 2
    new-array v0, v0, [Lqic;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    sget-object v2, Lqcf;->e:Lqcf;

    .line 6
    .line 7
    aput-object v2, v0, v1

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    sget-object v2, Lqcf;->c:Lqcf;

    .line 11
    .line 12
    aput-object v2, v0, v1

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    sget-object v2, Lqcf;->d:Lqcf;

    .line 16
    .line 17
    aput-object v2, v0, v1

    .line 18
    .line 19
    const/4 v1, 0x3

    .line 20
    sget-object v2, Lqcf;->a:Lqcf;

    .line 21
    .line 22
    aput-object v2, v0, v1

    .line 23
    .line 24
    const/4 v1, 0x4

    .line 25
    sget-object v2, Lqcf;->b:Lqcf;

    .line 26
    .line 27
    aput-object v2, v0, v1

    .line 28
    .line 29
    sput-object v0, Lqce;->a:[Lqic;

    .line 30
    .line 31
    const-string v0, "com/google/android/libraries/inputmethod/mdd/MddMetricsProcessorHelper"

    .line 32
    .line 33
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    sput-object v0, Lqce;->f:Lxhg;

    .line 38
    .line 39
    return-void
.end method

.method public constructor <init>(Lqcd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqce;->g:Lqcd;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lqce;->a:[Lqic;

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
    sget-object v2, Lqcf;->e:Lqcf;

    .line 6
    .line 7
    const-string v3, "%s is not requested/started"

    .line 8
    .line 9
    const-string v4, "MddMetricsProcessor.java"

    .line 10
    .line 11
    const-string v5, "com/google/android/libraries/inputmethod/mdd/MddMetricsProcessor"

    .line 12
    .line 13
    const-string v6, "the 1th argument is null!"

    .line 14
    .line 15
    const-wide/16 v9, 0x0

    .line 16
    .line 17
    const-string v11, "doProcessMetrics"

    .line 18
    .line 19
    const-string v12, "com/google/android/libraries/inputmethod/mdd/MddMetricsProcessorHelper"

    .line 20
    .line 21
    const/4 v13, 0x2

    .line 22
    const/4 v14, 0x1

    .line 23
    const/4 v15, 0x0

    .line 24
    const-wide/16 v16, 0x3e8

    .line 25
    .line 26
    const-string v7, "MddMetricsProcessorHelper.java"

    .line 27
    .line 28
    if-ne v2, v1, :cond_2

    .line 29
    .line 30
    aget-object v1, p2, v14

    .line 31
    .line 32
    if-nez v1, :cond_0

    .line 33
    .line 34
    sget-object v0, Lqce;->f:Lxhg;

    .line 35
    .line 36
    sget-object v1, Lood;->a:Lood;

    .line 37
    .line 38
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    const/16 v1, 0x1c

    .line 43
    .line 44
    invoke-interface {v0, v12, v11, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    check-cast v0, Lxhd;

    .line 49
    .line 50
    invoke-interface {v0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    goto/16 :goto_2

    .line 54
    .line 55
    :cond_0
    iget-object v0, v0, Lqce;->g:Lqcd;

    .line 56
    .line 57
    aget-object v2, p2, v15

    .line 58
    .line 59
    check-cast v2, Ljava/lang/String;

    .line 60
    .line 61
    check-cast v1, Ljava/lang/Number;

    .line 62
    .line 63
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 64
    .line 65
    .line 66
    move-result v1

    .line 67
    aget-object v6, p2, v13

    .line 68
    .line 69
    check-cast v6, Lqbp;

    .line 70
    .line 71
    invoke-static {v2, v1}, Lqcd;->c(Ljava/lang/String;I)Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object v7

    .line 75
    invoke-static {v2, v1}, Lqcd;->e(Ljava/lang/String;I)Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object v8

    .line 79
    iget-object v11, v0, Lqcd;->c:Lqzm;

    .line 80
    .line 81
    invoke-virtual {v11, v7}, Lqzm;->al(Ljava/lang/String;)Z

    .line 82
    .line 83
    .line 84
    move-result v12

    .line 85
    if-eqz v12, :cond_1

    .line 86
    .line 87
    invoke-virtual {v11, v8}, Lqzm;->al(Ljava/lang/String;)Z

    .line 88
    .line 89
    .line 90
    move-result v12

    .line 91
    if-eqz v12, :cond_1

    .line 92
    .line 93
    invoke-virtual {v11, v7, v9, v10}, Lcgm;->c(Ljava/lang/String;J)J

    .line 94
    .line 95
    .line 96
    move-result-wide v3

    .line 97
    iget-object v5, v0, Lqcd;->b:Lqia;

    .line 98
    .line 99
    check-cast v5, Lqhj;

    .line 100
    .line 101
    move/from16 v18, v13

    .line 102
    .line 103
    move/from16 v19, v14

    .line 104
    .line 105
    iget-wide v13, v5, Lqhj;->c:J

    .line 106
    .line 107
    sub-long v3, v13, v3

    .line 108
    .line 109
    invoke-virtual {v11, v8, v9, v10}, Lcgm;->c(Ljava/lang/String;J)J

    .line 110
    .line 111
    .line 112
    move-result-wide v9

    .line 113
    sub-long/2addr v13, v9

    .line 114
    invoke-virtual {v11, v8}, Lqzm;->w(Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    sget-object v5, Lxsx;->a:Lxsx;

    .line 118
    .line 119
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 120
    .line 121
    .line 122
    move-result-object v5

    .line 123
    invoke-virtual {v5}, Laawz;->O()V

    .line 124
    .line 125
    .line 126
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 127
    .line 128
    check-cast v7, Lxsx;

    .line 129
    .line 130
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    iget v8, v7, Lxsx;->b:I

    .line 134
    .line 135
    or-int/lit8 v8, v8, 0x1

    .line 136
    .line 137
    iput v8, v7, Lxsx;->b:I

    .line 138
    .line 139
    iput-object v2, v7, Lxsx;->c:Ljava/lang/String;

    .line 140
    .line 141
    invoke-virtual {v5}, Laawz;->O()V

    .line 142
    .line 143
    .line 144
    iget-object v2, v5, Laawz;->b:Laaxe;

    .line 145
    .line 146
    check-cast v2, Lxsx;

    .line 147
    .line 148
    iget v7, v2, Lxsx;->b:I

    .line 149
    .line 150
    or-int/lit8 v7, v7, 0x2

    .line 151
    .line 152
    iput v7, v2, Lxsx;->b:I

    .line 153
    .line 154
    iput v1, v2, Lxsx;->d:I

    .line 155
    .line 156
    invoke-virtual {v5}, Laawz;->O()V

    .line 157
    .line 158
    .line 159
    iget-object v1, v5, Laawz;->b:Laaxe;

    .line 160
    .line 161
    check-cast v1, Lxsx;

    .line 162
    .line 163
    iget v2, v1, Lxsx;->b:I

    .line 164
    .line 165
    or-int/lit8 v2, v2, 0x10

    .line 166
    .line 167
    iput v2, v1, Lxsx;->b:I

    .line 168
    .line 169
    iput-boolean v15, v1, Lxsx;->g:Z

    .line 170
    .line 171
    invoke-virtual {v5}, Laawz;->O()V

    .line 172
    .line 173
    .line 174
    iget-object v1, v5, Laawz;->b:Laaxe;

    .line 175
    .line 176
    check-cast v1, Lxsx;

    .line 177
    .line 178
    iget v2, v1, Lxsx;->b:I

    .line 179
    .line 180
    or-int/lit8 v2, v2, 0x4

    .line 181
    .line 182
    iput v2, v1, Lxsx;->b:I

    .line 183
    .line 184
    div-long v3, v3, v16

    .line 185
    .line 186
    long-to-int v2, v3

    .line 187
    iput v2, v1, Lxsx;->e:I

    .line 188
    .line 189
    invoke-virtual {v5}, Laawz;->O()V

    .line 190
    .line 191
    .line 192
    iget-object v1, v5, Laawz;->b:Laaxe;

    .line 193
    .line 194
    check-cast v1, Lxsx;

    .line 195
    .line 196
    iget v2, v1, Lxsx;->b:I

    .line 197
    .line 198
    or-int/lit8 v2, v2, 0x8

    .line 199
    .line 200
    iput v2, v1, Lxsx;->b:I

    .line 201
    .line 202
    div-long v13, v13, v16

    .line 203
    .line 204
    long-to-int v2, v13

    .line 205
    iput v2, v1, Lxsx;->f:I

    .line 206
    .line 207
    invoke-virtual {v5}, Laawz;->O()V

    .line 208
    .line 209
    .line 210
    iget-object v1, v5, Laawz;->b:Laaxe;

    .line 211
    .line 212
    check-cast v1, Lxsx;

    .line 213
    .line 214
    const-string v2, "Cancelled"

    .line 215
    .line 216
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 217
    .line 218
    .line 219
    iget v3, v1, Lxsx;->b:I

    .line 220
    .line 221
    or-int/lit8 v3, v3, 0x20

    .line 222
    .line 223
    iput v3, v1, Lxsx;->b:I

    .line 224
    .line 225
    iput-object v2, v1, Lxsx;->h:Ljava/lang/String;

    .line 226
    .line 227
    iget-boolean v1, v6, Lqbp;->d:Z

    .line 228
    .line 229
    invoke-virtual {v5}, Laawz;->O()V

    .line 230
    .line 231
    .line 232
    iget-object v2, v5, Laawz;->b:Laaxe;

    .line 233
    .line 234
    check-cast v2, Lxsx;

    .line 235
    .line 236
    iget v3, v2, Lxsx;->b:I

    .line 237
    .line 238
    or-int/lit8 v3, v3, 0x40

    .line 239
    .line 240
    iput v3, v2, Lxsx;->b:I

    .line 241
    .line 242
    iput-boolean v1, v2, Lxsx;->i:Z

    .line 243
    .line 244
    iget-boolean v1, v6, Lqbp;->c:Z

    .line 245
    .line 246
    invoke-virtual {v5}, Laawz;->O()V

    .line 247
    .line 248
    .line 249
    iget-object v2, v5, Laawz;->b:Laaxe;

    .line 250
    .line 251
    check-cast v2, Lxsx;

    .line 252
    .line 253
    iget v3, v2, Lxsx;->b:I

    .line 254
    .line 255
    or-int/lit16 v3, v3, 0x80

    .line 256
    .line 257
    iput v3, v2, Lxsx;->b:I

    .line 258
    .line 259
    iput-boolean v1, v2, Lxsx;->j:Z

    .line 260
    .line 261
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 262
    .line 263
    .line 264
    move-result-object v1

    .line 265
    check-cast v1, Lxsx;

    .line 266
    .line 267
    invoke-virtual {v0, v1}, Lqcd;->d(Lxsx;)V

    .line 268
    .line 269
    .line 270
    goto/16 :goto_1

    .line 271
    .line 272
    :cond_1
    move/from16 v19, v14

    .line 273
    .line 274
    sget-object v0, Lqcd;->a:Lxhg;

    .line 275
    .line 276
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 277
    .line 278
    .line 279
    move-result-object v0

    .line 280
    check-cast v0, Lxhd;

    .line 281
    .line 282
    const-string v1, "processDownloadCancelled"

    .line 283
    .line 284
    const/16 v6, 0x4a

    .line 285
    .line 286
    invoke-interface {v0, v5, v1, v6, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 287
    .line 288
    .line 289
    move-result-object v0

    .line 290
    check-cast v0, Lxhd;

    .line 291
    .line 292
    invoke-interface {v0, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 293
    .line 294
    .line 295
    goto/16 :goto_1

    .line 296
    .line 297
    :cond_2
    move/from16 v18, v13

    .line 298
    .line 299
    move/from16 v19, v14

    .line 300
    .line 301
    sget-object v2, Lqcf;->c:Lqcf;

    .line 302
    .line 303
    if-ne v2, v1, :cond_5

    .line 304
    .line 305
    aget-object v1, p2, v19

    .line 306
    .line 307
    if-nez v1, :cond_3

    .line 308
    .line 309
    sget-object v0, Lqce;->f:Lxhg;

    .line 310
    .line 311
    sget-object v1, Lood;->a:Lood;

    .line 312
    .line 313
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 314
    .line 315
    .line 316
    move-result-object v0

    .line 317
    const/16 v1, 0x23

    .line 318
    .line 319
    invoke-interface {v0, v12, v11, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 320
    .line 321
    .line 322
    move-result-object v0

    .line 323
    check-cast v0, Lxhd;

    .line 324
    .line 325
    invoke-interface {v0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 326
    .line 327
    .line 328
    goto/16 :goto_2

    .line 329
    .line 330
    :cond_3
    iget-object v0, v0, Lqce;->g:Lqcd;

    .line 331
    .line 332
    aget-object v2, p2, v15

    .line 333
    .line 334
    check-cast v2, Ljava/lang/String;

    .line 335
    .line 336
    check-cast v1, Ljava/lang/Number;

    .line 337
    .line 338
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 339
    .line 340
    .line 341
    move-result v1

    .line 342
    aget-object v6, p2, v18

    .line 343
    .line 344
    check-cast v6, Lqbp;

    .line 345
    .line 346
    const/4 v7, 0x3

    .line 347
    aget-object v7, p2, v7

    .line 348
    .line 349
    check-cast v7, Ljava/lang/Exception;

    .line 350
    .line 351
    invoke-static {v2, v1}, Lqcd;->c(Ljava/lang/String;I)Ljava/lang/String;

    .line 352
    .line 353
    .line 354
    move-result-object v8

    .line 355
    invoke-static {v2, v1}, Lqcd;->e(Ljava/lang/String;I)Ljava/lang/String;

    .line 356
    .line 357
    .line 358
    move-result-object v11

    .line 359
    iget-object v12, v0, Lqcd;->c:Lqzm;

    .line 360
    .line 361
    invoke-virtual {v12, v8}, Lqzm;->al(Ljava/lang/String;)Z

    .line 362
    .line 363
    .line 364
    move-result v13

    .line 365
    if-eqz v13, :cond_4

    .line 366
    .line 367
    invoke-virtual {v12, v11}, Lqzm;->al(Ljava/lang/String;)Z

    .line 368
    .line 369
    .line 370
    move-result v13

    .line 371
    if-eqz v13, :cond_4

    .line 372
    .line 373
    invoke-virtual {v12, v8, v9, v10}, Lcgm;->c(Ljava/lang/String;J)J

    .line 374
    .line 375
    .line 376
    move-result-wide v3

    .line 377
    iget-object v5, v0, Lqcd;->b:Lqia;

    .line 378
    .line 379
    check-cast v5, Lqhj;

    .line 380
    .line 381
    iget-wide v13, v5, Lqhj;->c:J

    .line 382
    .line 383
    sub-long v3, v13, v3

    .line 384
    .line 385
    invoke-virtual {v12, v11, v9, v10}, Lcgm;->c(Ljava/lang/String;J)J

    .line 386
    .line 387
    .line 388
    move-result-wide v8

    .line 389
    sub-long/2addr v13, v8

    .line 390
    invoke-virtual {v12, v11}, Lqzm;->w(Ljava/lang/String;)V

    .line 391
    .line 392
    .line 393
    sget-object v5, Lxsx;->a:Lxsx;

    .line 394
    .line 395
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 396
    .line 397
    .line 398
    move-result-object v5

    .line 399
    invoke-virtual {v5}, Laawz;->O()V

    .line 400
    .line 401
    .line 402
    iget-object v8, v5, Laawz;->b:Laaxe;

    .line 403
    .line 404
    check-cast v8, Lxsx;

    .line 405
    .line 406
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 407
    .line 408
    .line 409
    iget v9, v8, Lxsx;->b:I

    .line 410
    .line 411
    or-int/lit8 v9, v9, 0x1

    .line 412
    .line 413
    iput v9, v8, Lxsx;->b:I

    .line 414
    .line 415
    iput-object v2, v8, Lxsx;->c:Ljava/lang/String;

    .line 416
    .line 417
    invoke-virtual {v5}, Laawz;->O()V

    .line 418
    .line 419
    .line 420
    iget-object v2, v5, Laawz;->b:Laaxe;

    .line 421
    .line 422
    check-cast v2, Lxsx;

    .line 423
    .line 424
    iget v8, v2, Lxsx;->b:I

    .line 425
    .line 426
    or-int/lit8 v8, v8, 0x2

    .line 427
    .line 428
    iput v8, v2, Lxsx;->b:I

    .line 429
    .line 430
    iput v1, v2, Lxsx;->d:I

    .line 431
    .line 432
    invoke-virtual {v5}, Laawz;->O()V

    .line 433
    .line 434
    .line 435
    iget-object v1, v5, Laawz;->b:Laaxe;

    .line 436
    .line 437
    check-cast v1, Lxsx;

    .line 438
    .line 439
    iget v2, v1, Lxsx;->b:I

    .line 440
    .line 441
    or-int/lit8 v2, v2, 0x10

    .line 442
    .line 443
    iput v2, v1, Lxsx;->b:I

    .line 444
    .line 445
    iput-boolean v15, v1, Lxsx;->g:Z

    .line 446
    .line 447
    invoke-virtual {v5}, Laawz;->O()V

    .line 448
    .line 449
    .line 450
    iget-object v1, v5, Laawz;->b:Laaxe;

    .line 451
    .line 452
    check-cast v1, Lxsx;

    .line 453
    .line 454
    iget v2, v1, Lxsx;->b:I

    .line 455
    .line 456
    or-int/lit8 v2, v2, 0x4

    .line 457
    .line 458
    iput v2, v1, Lxsx;->b:I

    .line 459
    .line 460
    div-long v3, v3, v16

    .line 461
    .line 462
    long-to-int v2, v3

    .line 463
    iput v2, v1, Lxsx;->e:I

    .line 464
    .line 465
    invoke-virtual {v5}, Laawz;->O()V

    .line 466
    .line 467
    .line 468
    iget-object v1, v5, Laawz;->b:Laaxe;

    .line 469
    .line 470
    check-cast v1, Lxsx;

    .line 471
    .line 472
    iget v2, v1, Lxsx;->b:I

    .line 473
    .line 474
    or-int/lit8 v2, v2, 0x8

    .line 475
    .line 476
    iput v2, v1, Lxsx;->b:I

    .line 477
    .line 478
    div-long v13, v13, v16

    .line 479
    .line 480
    long-to-int v2, v13

    .line 481
    iput v2, v1, Lxsx;->f:I

    .line 482
    .line 483
    invoke-virtual {v7}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 484
    .line 485
    .line 486
    move-result-object v1

    .line 487
    invoke-virtual {v1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 488
    .line 489
    .line 490
    move-result-object v1

    .line 491
    invoke-virtual {v5}, Laawz;->O()V

    .line 492
    .line 493
    .line 494
    iget-object v2, v5, Laawz;->b:Laaxe;

    .line 495
    .line 496
    check-cast v2, Lxsx;

    .line 497
    .line 498
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 499
    .line 500
    .line 501
    iget v3, v2, Lxsx;->b:I

    .line 502
    .line 503
    or-int/lit8 v3, v3, 0x20

    .line 504
    .line 505
    iput v3, v2, Lxsx;->b:I

    .line 506
    .line 507
    iput-object v1, v2, Lxsx;->h:Ljava/lang/String;

    .line 508
    .line 509
    iget-boolean v1, v6, Lqbp;->d:Z

    .line 510
    .line 511
    invoke-virtual {v5}, Laawz;->O()V

    .line 512
    .line 513
    .line 514
    iget-object v2, v5, Laawz;->b:Laaxe;

    .line 515
    .line 516
    check-cast v2, Lxsx;

    .line 517
    .line 518
    iget v3, v2, Lxsx;->b:I

    .line 519
    .line 520
    or-int/lit8 v3, v3, 0x40

    .line 521
    .line 522
    iput v3, v2, Lxsx;->b:I

    .line 523
    .line 524
    iput-boolean v1, v2, Lxsx;->i:Z

    .line 525
    .line 526
    iget-boolean v1, v6, Lqbp;->c:Z

    .line 527
    .line 528
    invoke-virtual {v5}, Laawz;->O()V

    .line 529
    .line 530
    .line 531
    iget-object v2, v5, Laawz;->b:Laaxe;

    .line 532
    .line 533
    check-cast v2, Lxsx;

    .line 534
    .line 535
    iget v3, v2, Lxsx;->b:I

    .line 536
    .line 537
    or-int/lit16 v3, v3, 0x80

    .line 538
    .line 539
    iput v3, v2, Lxsx;->b:I

    .line 540
    .line 541
    iput-boolean v1, v2, Lxsx;->j:Z

    .line 542
    .line 543
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 544
    .line 545
    .line 546
    move-result-object v1

    .line 547
    check-cast v1, Lxsx;

    .line 548
    .line 549
    invoke-virtual {v0, v1}, Lqcd;->d(Lxsx;)V

    .line 550
    .line 551
    .line 552
    goto/16 :goto_1

    .line 553
    .line 554
    :cond_4
    sget-object v0, Lqcd;->a:Lxhg;

    .line 555
    .line 556
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 557
    .line 558
    .line 559
    move-result-object v0

    .line 560
    check-cast v0, Lxhd;

    .line 561
    .line 562
    const-string v1, "processDownloadFailed"

    .line 563
    .line 564
    const/16 v6, 0x68

    .line 565
    .line 566
    invoke-interface {v0, v5, v1, v6, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 567
    .line 568
    .line 569
    move-result-object v0

    .line 570
    check-cast v0, Lxhd;

    .line 571
    .line 572
    invoke-interface {v0, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 573
    .line 574
    .line 575
    goto/16 :goto_1

    .line 576
    .line 577
    :cond_5
    sget-object v2, Lqcf;->d:Lqcf;

    .line 578
    .line 579
    if-ne v2, v1, :cond_8

    .line 580
    .line 581
    aget-object v1, p2, v19

    .line 582
    .line 583
    if-nez v1, :cond_6

    .line 584
    .line 585
    sget-object v0, Lqce;->f:Lxhg;

    .line 586
    .line 587
    sget-object v1, Lood;->a:Lood;

    .line 588
    .line 589
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 590
    .line 591
    .line 592
    move-result-object v0

    .line 593
    const/16 v1, 0x2a

    .line 594
    .line 595
    invoke-interface {v0, v12, v11, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 596
    .line 597
    .line 598
    move-result-object v0

    .line 599
    check-cast v0, Lxhd;

    .line 600
    .line 601
    invoke-interface {v0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 602
    .line 603
    .line 604
    goto/16 :goto_2

    .line 605
    .line 606
    :cond_6
    iget-object v0, v0, Lqce;->g:Lqcd;

    .line 607
    .line 608
    aget-object v2, p2, v15

    .line 609
    .line 610
    check-cast v2, Ljava/lang/String;

    .line 611
    .line 612
    check-cast v1, Ljava/lang/Number;

    .line 613
    .line 614
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 615
    .line 616
    .line 617
    move-result v1

    .line 618
    aget-object v6, p2, v18

    .line 619
    .line 620
    check-cast v6, Lqbp;

    .line 621
    .line 622
    invoke-static {v2, v1}, Lqcd;->c(Ljava/lang/String;I)Ljava/lang/String;

    .line 623
    .line 624
    .line 625
    move-result-object v7

    .line 626
    invoke-static {v2, v1}, Lqcd;->e(Ljava/lang/String;I)Ljava/lang/String;

    .line 627
    .line 628
    .line 629
    move-result-object v8

    .line 630
    iget-object v11, v0, Lqcd;->c:Lqzm;

    .line 631
    .line 632
    invoke-virtual {v11, v7}, Lqzm;->al(Ljava/lang/String;)Z

    .line 633
    .line 634
    .line 635
    move-result v12

    .line 636
    if-eqz v12, :cond_7

    .line 637
    .line 638
    invoke-virtual {v11, v8}, Lqzm;->al(Ljava/lang/String;)Z

    .line 639
    .line 640
    .line 641
    move-result v12

    .line 642
    if-eqz v12, :cond_7

    .line 643
    .line 644
    invoke-virtual {v11, v7, v9, v10}, Lcgm;->c(Ljava/lang/String;J)J

    .line 645
    .line 646
    .line 647
    move-result-wide v3

    .line 648
    iget-object v5, v0, Lqcd;->b:Lqia;

    .line 649
    .line 650
    check-cast v5, Lqhj;

    .line 651
    .line 652
    iget-wide v12, v5, Lqhj;->c:J

    .line 653
    .line 654
    sub-long v3, v12, v3

    .line 655
    .line 656
    invoke-virtual {v11, v8, v9, v10}, Lcgm;->c(Ljava/lang/String;J)J

    .line 657
    .line 658
    .line 659
    move-result-wide v9

    .line 660
    sub-long/2addr v12, v9

    .line 661
    invoke-virtual {v11, v8}, Lqzm;->w(Ljava/lang/String;)V

    .line 662
    .line 663
    .line 664
    invoke-virtual {v11, v7}, Lqzm;->w(Ljava/lang/String;)V

    .line 665
    .line 666
    .line 667
    sget-object v5, Lxsx;->a:Lxsx;

    .line 668
    .line 669
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 670
    .line 671
    .line 672
    move-result-object v5

    .line 673
    invoke-virtual {v5}, Laawz;->O()V

    .line 674
    .line 675
    .line 676
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 677
    .line 678
    check-cast v7, Lxsx;

    .line 679
    .line 680
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 681
    .line 682
    .line 683
    iget v8, v7, Lxsx;->b:I

    .line 684
    .line 685
    or-int/lit8 v8, v8, 0x1

    .line 686
    .line 687
    iput v8, v7, Lxsx;->b:I

    .line 688
    .line 689
    iput-object v2, v7, Lxsx;->c:Ljava/lang/String;

    .line 690
    .line 691
    invoke-virtual {v5}, Laawz;->O()V

    .line 692
    .line 693
    .line 694
    iget-object v2, v5, Laawz;->b:Laaxe;

    .line 695
    .line 696
    check-cast v2, Lxsx;

    .line 697
    .line 698
    iget v7, v2, Lxsx;->b:I

    .line 699
    .line 700
    or-int/lit8 v7, v7, 0x2

    .line 701
    .line 702
    iput v7, v2, Lxsx;->b:I

    .line 703
    .line 704
    iput v1, v2, Lxsx;->d:I

    .line 705
    .line 706
    invoke-virtual {v5}, Laawz;->O()V

    .line 707
    .line 708
    .line 709
    iget-object v1, v5, Laawz;->b:Laaxe;

    .line 710
    .line 711
    check-cast v1, Lxsx;

    .line 712
    .line 713
    iget v2, v1, Lxsx;->b:I

    .line 714
    .line 715
    or-int/lit8 v2, v2, 0x10

    .line 716
    .line 717
    iput v2, v1, Lxsx;->b:I

    .line 718
    .line 719
    move/from16 v2, v19

    .line 720
    .line 721
    iput-boolean v2, v1, Lxsx;->g:Z

    .line 722
    .line 723
    invoke-virtual {v5}, Laawz;->O()V

    .line 724
    .line 725
    .line 726
    iget-object v1, v5, Laawz;->b:Laaxe;

    .line 727
    .line 728
    check-cast v1, Lxsx;

    .line 729
    .line 730
    iget v2, v1, Lxsx;->b:I

    .line 731
    .line 732
    or-int/lit8 v2, v2, 0x4

    .line 733
    .line 734
    iput v2, v1, Lxsx;->b:I

    .line 735
    .line 736
    div-long v3, v3, v16

    .line 737
    .line 738
    long-to-int v2, v3

    .line 739
    iput v2, v1, Lxsx;->e:I

    .line 740
    .line 741
    invoke-virtual {v5}, Laawz;->O()V

    .line 742
    .line 743
    .line 744
    iget-object v1, v5, Laawz;->b:Laaxe;

    .line 745
    .line 746
    check-cast v1, Lxsx;

    .line 747
    .line 748
    iget v2, v1, Lxsx;->b:I

    .line 749
    .line 750
    or-int/lit8 v2, v2, 0x8

    .line 751
    .line 752
    iput v2, v1, Lxsx;->b:I

    .line 753
    .line 754
    div-long v12, v12, v16

    .line 755
    .line 756
    long-to-int v2, v12

    .line 757
    iput v2, v1, Lxsx;->f:I

    .line 758
    .line 759
    iget-boolean v1, v6, Lqbp;->d:Z

    .line 760
    .line 761
    invoke-virtual {v5}, Laawz;->O()V

    .line 762
    .line 763
    .line 764
    iget-object v2, v5, Laawz;->b:Laaxe;

    .line 765
    .line 766
    check-cast v2, Lxsx;

    .line 767
    .line 768
    iget v3, v2, Lxsx;->b:I

    .line 769
    .line 770
    or-int/lit8 v3, v3, 0x40

    .line 771
    .line 772
    iput v3, v2, Lxsx;->b:I

    .line 773
    .line 774
    iput-boolean v1, v2, Lxsx;->i:Z

    .line 775
    .line 776
    iget-boolean v1, v6, Lqbp;->c:Z

    .line 777
    .line 778
    invoke-virtual {v5}, Laawz;->O()V

    .line 779
    .line 780
    .line 781
    iget-object v2, v5, Laawz;->b:Laaxe;

    .line 782
    .line 783
    check-cast v2, Lxsx;

    .line 784
    .line 785
    iget v3, v2, Lxsx;->b:I

    .line 786
    .line 787
    or-int/lit16 v3, v3, 0x80

    .line 788
    .line 789
    iput v3, v2, Lxsx;->b:I

    .line 790
    .line 791
    iput-boolean v1, v2, Lxsx;->j:Z

    .line 792
    .line 793
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 794
    .line 795
    .line 796
    move-result-object v1

    .line 797
    check-cast v1, Lxsx;

    .line 798
    .line 799
    invoke-virtual {v0, v1}, Lqcd;->d(Lxsx;)V

    .line 800
    .line 801
    .line 802
    goto :goto_0

    .line 803
    :cond_7
    sget-object v0, Lqcd;->a:Lxhg;

    .line 804
    .line 805
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 806
    .line 807
    .line 808
    move-result-object v0

    .line 809
    check-cast v0, Lxhd;

    .line 810
    .line 811
    const-string v1, "processDownloadSuccess"

    .line 812
    .line 813
    const/16 v6, 0x85

    .line 814
    .line 815
    invoke-interface {v0, v5, v1, v6, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 816
    .line 817
    .line 818
    move-result-object v0

    .line 819
    check-cast v0, Lxhd;

    .line 820
    .line 821
    invoke-interface {v0, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 822
    .line 823
    .line 824
    goto :goto_0

    .line 825
    :cond_8
    sget-object v2, Lqcf;->a:Lqcf;

    .line 826
    .line 827
    if-ne v2, v1, :cond_b

    .line 828
    .line 829
    const/16 v19, 0x1

    .line 830
    .line 831
    aget-object v1, p2, v19

    .line 832
    .line 833
    if-nez v1, :cond_9

    .line 834
    .line 835
    sget-object v0, Lqce;->f:Lxhg;

    .line 836
    .line 837
    sget-object v1, Lood;->a:Lood;

    .line 838
    .line 839
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 840
    .line 841
    .line 842
    move-result-object v0

    .line 843
    const/16 v1, 0x31

    .line 844
    .line 845
    invoke-interface {v0, v12, v11, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 846
    .line 847
    .line 848
    move-result-object v0

    .line 849
    check-cast v0, Lxhd;

    .line 850
    .line 851
    invoke-interface {v0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 852
    .line 853
    .line 854
    goto/16 :goto_2

    .line 855
    .line 856
    :cond_9
    iget-object v0, v0, Lqce;->g:Lqcd;

    .line 857
    .line 858
    aget-object v2, p2, v15

    .line 859
    .line 860
    check-cast v2, Ljava/lang/String;

    .line 861
    .line 862
    check-cast v1, Ljava/lang/Number;

    .line 863
    .line 864
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 865
    .line 866
    .line 867
    move-result v1

    .line 868
    invoke-static {v2, v1}, Lqcd;->c(Ljava/lang/String;I)Ljava/lang/String;

    .line 869
    .line 870
    .line 871
    move-result-object v1

    .line 872
    iget-object v2, v0, Lqcd;->c:Lqzm;

    .line 873
    .line 874
    invoke-virtual {v2, v1}, Lqzm;->al(Ljava/lang/String;)Z

    .line 875
    .line 876
    .line 877
    move-result v3

    .line 878
    if-nez v3, :cond_a

    .line 879
    .line 880
    iget-object v0, v0, Lqcd;->b:Lqia;

    .line 881
    .line 882
    check-cast v0, Lqhj;

    .line 883
    .line 884
    iget-wide v3, v0, Lqhj;->c:J

    .line 885
    .line 886
    invoke-virtual {v2, v1, v3, v4}, Lcgm;->h(Ljava/lang/String;J)V

    .line 887
    .line 888
    .line 889
    :cond_a
    :goto_0
    const/16 v19, 0x1

    .line 890
    .line 891
    goto :goto_1

    .line 892
    :cond_b
    sget-object v2, Lqcf;->b:Lqcf;

    .line 893
    .line 894
    if-ne v2, v1, :cond_d

    .line 895
    .line 896
    const/16 v19, 0x1

    .line 897
    .line 898
    aget-object v1, p2, v19

    .line 899
    .line 900
    if-nez v1, :cond_c

    .line 901
    .line 902
    sget-object v0, Lqce;->f:Lxhg;

    .line 903
    .line 904
    sget-object v1, Lood;->a:Lood;

    .line 905
    .line 906
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 907
    .line 908
    .line 909
    move-result-object v0

    .line 910
    const/16 v1, 0x38

    .line 911
    .line 912
    invoke-interface {v0, v12, v11, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 913
    .line 914
    .line 915
    move-result-object v0

    .line 916
    check-cast v0, Lxhd;

    .line 917
    .line 918
    invoke-interface {v0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 919
    .line 920
    .line 921
    goto :goto_2

    .line 922
    :cond_c
    iget-object v0, v0, Lqce;->g:Lqcd;

    .line 923
    .line 924
    aget-object v2, p2, v15

    .line 925
    .line 926
    check-cast v2, Ljava/lang/String;

    .line 927
    .line 928
    check-cast v1, Ljava/lang/Number;

    .line 929
    .line 930
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 931
    .line 932
    .line 933
    move-result v1

    .line 934
    invoke-static {v2, v1}, Lqcd;->e(Ljava/lang/String;I)Ljava/lang/String;

    .line 935
    .line 936
    .line 937
    move-result-object v1

    .line 938
    iget-object v2, v0, Lqcd;->b:Lqia;

    .line 939
    .line 940
    check-cast v2, Lqhj;

    .line 941
    .line 942
    iget-wide v2, v2, Lqhj;->c:J

    .line 943
    .line 944
    iget-object v0, v0, Lqcd;->c:Lqzm;

    .line 945
    .line 946
    invoke-virtual {v0, v1, v2, v3}, Lcgm;->h(Ljava/lang/String;J)V

    .line 947
    .line 948
    .line 949
    :goto_1
    move/from16 v14, v19

    .line 950
    .line 951
    goto :goto_3

    .line 952
    :cond_d
    sget-object v0, Lqce;->f:Lxhg;

    .line 953
    .line 954
    sget-object v2, Lood;->a:Lood;

    .line 955
    .line 956
    invoke-virtual {v0, v2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 957
    .line 958
    .line 959
    move-result-object v0

    .line 960
    const/16 v2, 0x3e

    .line 961
    .line 962
    invoke-interface {v0, v12, v11, v2, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 963
    .line 964
    .line 965
    move-result-object v0

    .line 966
    check-cast v0, Lxhd;

    .line 967
    .line 968
    const-string v2, "unhandled metricsType: %s"

    .line 969
    .line 970
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 971
    .line 972
    .line 973
    :goto_2
    move v14, v15

    .line 974
    :goto_3
    return v14
.end method
