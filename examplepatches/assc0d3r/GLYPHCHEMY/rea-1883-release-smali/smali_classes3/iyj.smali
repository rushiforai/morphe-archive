.class public final Liyj;
.super Lhml;
.source "PG"


# static fields
.field protected static final d:[Ljava/lang/String;

.field public static e:Liyj;

.field private static final f:[Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 7

    .line 1
    const-string v0, "9key_without_english_setting_scheme"

    .line 2
    .line 3
    const-string v1, "9key_with_english_setting_scheme"

    .line 4
    .line 5
    const-string v2, "qwerty_without_english_setting_scheme"

    .line 6
    .line 7
    const-string v3, "qwerty_with_english_setting_scheme"

    .line 8
    .line 9
    filled-new-array {v2, v3, v0, v1}, [Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    sput-object v0, Liyj;->f:[Ljava/lang/String;

    .line 14
    .line 15
    const-string v5, "zh_t_i0_shuangpin_ziguang_android_token_id_table"

    .line 16
    .line 17
    const-string v6, "zh_t_i0_shuangpin_ziranma_android_token_id_table"

    .line 18
    .line 19
    const-string v0, ""

    .line 20
    .line 21
    const-string v1, "zh_t_i0_shuangpin_abc_android_token_id_table"

    .line 22
    .line 23
    const-string v2, "zh_t_i0_shuangpin_flypy_android_token_id_table"

    .line 24
    .line 25
    const-string v3, "zh_t_i0_shuangpin_jiajia_android_token_id_table"

    .line 26
    .line 27
    const-string v4, "zh_t_i0_shuangpin_ms_android_token_id_table"

    .line 28
    .line 29
    filled-new-array/range {v0 .. v6}, [Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    sput-object v0, Liyj;->d:[Ljava/lang/String;

    .line 34
    .line 35
    return-void
.end method

.method protected constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 1
    invoke-static {p1}, Liyi;->n(Landroid/content/Context;)Liyi;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0, p1, v0}, Lhml;-><init>(Landroid/content/Context;Lhkn;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method protected final c()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "gesture_data_scheme"

    .line 2
    .line 3
    return-object p0
.end method

.method protected final d()[I
    .locals 1

    .line 1
    const p0, 0x7f14098a

    .line 2
    .line 3
    .line 4
    const v0, 0x7f140a45

    .line 5
    .line 6
    .line 7
    filled-new-array {p0, v0}, [I

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method protected final e()[Ljava/lang/String;
    .locals 0

    .line 1
    sget-object p0, Liyj;->f:[Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final g(Ljava/lang/String;Laawz;)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    iget-object v3, v0, Liyj;->a:Lqzm;

    .line 8
    .line 9
    const v4, 0x7f140a45

    .line 10
    .line 11
    .line 12
    const-string v5, ""

    .line 13
    .line 14
    invoke-virtual {v3, v4, v5}, Lcgm;->o(ILjava/lang/String;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v4

    .line 18
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 19
    .line 20
    .line 21
    move-result v5

    .line 22
    const/4 v6, 0x0

    .line 23
    if-nez v5, :cond_0

    .line 24
    .line 25
    sget v5, Liyi;->r:I

    .line 26
    .line 27
    move v5, v6

    .line 28
    :goto_0
    const/4 v7, 0x7

    .line 29
    if-ge v5, v7, :cond_0

    .line 30
    .line 31
    iget-object v7, v0, Liyj;->c:Landroid/content/Context;

    .line 32
    .line 33
    sget-object v8, Liyi;->a:[I

    .line 34
    .line 35
    aget v8, v8, v5

    .line 36
    .line 37
    invoke-virtual {v7, v8}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v7

    .line 41
    invoke-virtual {v4, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    move-result v7

    .line 45
    if-nez v7, :cond_1

    .line 46
    .line 47
    add-int/lit8 v5, v5, 0x1

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    move v5, v6

    .line 51
    :cond_1
    const-string v0, "zh_pinyin"

    .line 52
    .line 53
    const/4 v4, 0x2

    .line 54
    const/4 v7, 0x1

    .line 55
    if-eqz v5, :cond_10

    .line 56
    .line 57
    iget-object v8, v2, Laawz;->b:Laaxe;

    .line 58
    .line 59
    check-cast v8, Lyyx;

    .line 60
    .line 61
    iget-object v8, v8, Lyyx;->i:Lyyk;

    .line 62
    .line 63
    if-nez v8, :cond_2

    .line 64
    .line 65
    sget-object v8, Lyyk;->a:Lyyk;

    .line 66
    .line 67
    :cond_2
    invoke-virtual {v8}, Laaxe;->q()Laawz;

    .line 68
    .line 69
    .line 70
    move-result-object v8

    .line 71
    move v9, v6

    .line 72
    :goto_1
    iget-object v10, v8, Laawz;->b:Laaxe;

    .line 73
    .line 74
    check-cast v10, Lyyk;

    .line 75
    .line 76
    iget-object v10, v10, Lyyk;->b:Laaxu;

    .line 77
    .line 78
    invoke-interface {v10}, Laaxu;->size()I

    .line 79
    .line 80
    .line 81
    move-result v10

    .line 82
    if-ge v9, v10, :cond_f

    .line 83
    .line 84
    invoke-virtual {v8, v9}, Laawz;->bD(I)Lyyi;

    .line 85
    .line 86
    .line 87
    move-result-object v10

    .line 88
    iget-object v11, v10, Lyyi;->c:Ljava/lang/String;

    .line 89
    .line 90
    invoke-virtual {v11, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 91
    .line 92
    .line 93
    move-result v11

    .line 94
    if-nez v11, :cond_3

    .line 95
    .line 96
    move/from16 p0, v7

    .line 97
    .line 98
    goto/16 :goto_4

    .line 99
    .line 100
    :cond_3
    invoke-virtual {v10}, Laaxe;->q()Laawz;

    .line 101
    .line 102
    .line 103
    move-result-object v11

    .line 104
    if-eqz v5, :cond_b

    .line 105
    .line 106
    const-string v12, "zh_pinyin_9key_with_english"

    .line 107
    .line 108
    invoke-virtual {v1, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 109
    .line 110
    .line 111
    move-result v12

    .line 112
    if-nez v12, :cond_4

    .line 113
    .line 114
    const-string v12, "zh_pinyin_9key_without_english"

    .line 115
    .line 116
    invoke-virtual {v1, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 117
    .line 118
    .line 119
    move-result v12

    .line 120
    if-eqz v12, :cond_b

    .line 121
    .line 122
    :cond_4
    iget-object v12, v10, Lyyi;->d:Lyyg;

    .line 123
    .line 124
    if-nez v12, :cond_5

    .line 125
    .line 126
    sget-object v12, Lyyg;->a:Lyyg;

    .line 127
    .line 128
    :cond_5
    iget-object v12, v12, Lyyg;->c:Lziv;

    .line 129
    .line 130
    if-nez v12, :cond_6

    .line 131
    .line 132
    sget-object v12, Lziv;->a:Lziv;

    .line 133
    .line 134
    :cond_6
    iget-object v12, v12, Lziv;->c:Lzix;

    .line 135
    .line 136
    if-nez v12, :cond_7

    .line 137
    .line 138
    sget-object v12, Lzix;->a:Lzix;

    .line 139
    .line 140
    :cond_7
    invoke-virtual {v12}, Laaxe;->q()Laawz;

    .line 141
    .line 142
    .line 143
    move-result-object v12

    .line 144
    invoke-virtual {v12}, Laawz;->O()V

    .line 145
    .line 146
    .line 147
    iget-object v13, v12, Laawz;->b:Laaxe;

    .line 148
    .line 149
    check-cast v13, Lzix;

    .line 150
    .line 151
    iget v14, v13, Lzix;->b:I

    .line 152
    .line 153
    const v15, 0x8000

    .line 154
    .line 155
    .line 156
    or-int/2addr v14, v15

    .line 157
    iput v14, v13, Lzix;->b:I

    .line 158
    .line 159
    const/high16 v14, -0x3f600000    # -5.0f

    .line 160
    .line 161
    iput v14, v13, Lzix;->c:F

    .line 162
    .line 163
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    .line 164
    .line 165
    .line 166
    move-result-object v12

    .line 167
    check-cast v12, Lzix;

    .line 168
    .line 169
    iget-object v13, v10, Lyyi;->d:Lyyg;

    .line 170
    .line 171
    if-nez v13, :cond_8

    .line 172
    .line 173
    sget-object v13, Lyyg;->a:Lyyg;

    .line 174
    .line 175
    :cond_8
    iget-object v13, v13, Lyyg;->c:Lziv;

    .line 176
    .line 177
    if-nez v13, :cond_9

    .line 178
    .line 179
    sget-object v13, Lziv;->a:Lziv;

    .line 180
    .line 181
    :cond_9
    invoke-virtual {v13}, Laaxe;->q()Laawz;

    .line 182
    .line 183
    .line 184
    move-result-object v13

    .line 185
    invoke-virtual {v13}, Laawz;->O()V

    .line 186
    .line 187
    .line 188
    iget-object v14, v13, Laawz;->b:Laaxe;

    .line 189
    .line 190
    check-cast v14, Lziv;

    .line 191
    .line 192
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    iput-object v12, v14, Lziv;->c:Lzix;

    .line 196
    .line 197
    iget v12, v14, Lziv;->b:I

    .line 198
    .line 199
    or-int/2addr v12, v4

    .line 200
    iput v12, v14, Lziv;->b:I

    .line 201
    .line 202
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 203
    .line 204
    .line 205
    move-result-object v12

    .line 206
    check-cast v12, Lziv;

    .line 207
    .line 208
    iget-object v13, v10, Lyyi;->d:Lyyg;

    .line 209
    .line 210
    if-nez v13, :cond_a

    .line 211
    .line 212
    sget-object v13, Lyyg;->a:Lyyg;

    .line 213
    .line 214
    :cond_a
    invoke-virtual {v13}, Laaxe;->q()Laawz;

    .line 215
    .line 216
    .line 217
    move-result-object v13

    .line 218
    invoke-virtual {v13}, Laawz;->O()V

    .line 219
    .line 220
    .line 221
    iget-object v14, v13, Laawz;->b:Laaxe;

    .line 222
    .line 223
    check-cast v14, Lyyg;

    .line 224
    .line 225
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 226
    .line 227
    .line 228
    iput-object v12, v14, Lyyg;->c:Lziv;

    .line 229
    .line 230
    iget v12, v14, Lyyg;->b:I

    .line 231
    .line 232
    or-int/2addr v12, v7

    .line 233
    iput v12, v14, Lyyg;->b:I

    .line 234
    .line 235
    invoke-virtual {v11}, Laawz;->O()V

    .line 236
    .line 237
    .line 238
    iget-object v12, v11, Laawz;->b:Laaxe;

    .line 239
    .line 240
    check-cast v12, Lyyi;

    .line 241
    .line 242
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 243
    .line 244
    .line 245
    move-result-object v13

    .line 246
    check-cast v13, Lyyg;

    .line 247
    .line 248
    invoke-static {v13}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 249
    .line 250
    .line 251
    iput-object v13, v12, Lyyi;->d:Lyyg;

    .line 252
    .line 253
    iget v13, v12, Lyyi;->b:I

    .line 254
    .line 255
    or-int/2addr v13, v4

    .line 256
    iput v13, v12, Lyyi;->b:I

    .line 257
    .line 258
    :cond_b
    move v12, v6

    .line 259
    :goto_2
    iget-object v13, v10, Lyyi;->e:Laaxu;

    .line 260
    .line 261
    invoke-interface {v13}, Laaxu;->size()I

    .line 262
    .line 263
    .line 264
    move-result v13

    .line 265
    if-ge v12, v13, :cond_e

    .line 266
    .line 267
    iget-object v13, v10, Lyyi;->e:Laaxu;

    .line 268
    .line 269
    invoke-interface {v13, v12}, Laaxu;->get(I)Ljava/lang/Object;

    .line 270
    .line 271
    .line 272
    move-result-object v13

    .line 273
    check-cast v13, Lyyh;

    .line 274
    .line 275
    iget v13, v13, Lyyh;->c:I

    .line 276
    .line 277
    invoke-static {v13}, La;->aH(I)I

    .line 278
    .line 279
    .line 280
    move-result v13

    .line 281
    if-nez v13, :cond_c

    .line 282
    .line 283
    move v13, v7

    .line 284
    :cond_c
    add-int/lit8 v13, v13, -0x1

    .line 285
    .line 286
    if-eqz v13, :cond_d

    .line 287
    .line 288
    iget-object v13, v10, Lyyi;->e:Laaxu;

    .line 289
    .line 290
    invoke-interface {v13, v12}, Laaxu;->get(I)Ljava/lang/Object;

    .line 291
    .line 292
    .line 293
    move-result-object v13

    .line 294
    check-cast v13, Lyyh;

    .line 295
    .line 296
    invoke-virtual {v13}, Laaxe;->q()Laawz;

    .line 297
    .line 298
    .line 299
    move-result-object v13

    .line 300
    sget-object v14, Liyj;->d:[Ljava/lang/String;

    .line 301
    .line 302
    aget-object v14, v14, v5

    .line 303
    .line 304
    invoke-virtual {v13}, Laawz;->O()V

    .line 305
    .line 306
    .line 307
    iget-object v15, v13, Laawz;->b:Laaxe;

    .line 308
    .line 309
    check-cast v15, Lyyh;

    .line 310
    .line 311
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 312
    .line 313
    .line 314
    move/from16 p0, v7

    .line 315
    .line 316
    iget v7, v15, Lyyh;->b:I

    .line 317
    .line 318
    or-int/lit8 v7, v7, 0x8

    .line 319
    .line 320
    iput v7, v15, Lyyh;->b:I

    .line 321
    .line 322
    iput-object v14, v15, Lyyh;->e:Ljava/lang/String;

    .line 323
    .line 324
    invoke-virtual {v11, v12, v13}, Laawz;->cf(ILaawz;)V

    .line 325
    .line 326
    .line 327
    goto :goto_3

    .line 328
    :cond_d
    move/from16 p0, v7

    .line 329
    .line 330
    iget-object v7, v10, Lyyi;->e:Laaxu;

    .line 331
    .line 332
    invoke-interface {v7, v12}, Laaxu;->get(I)Ljava/lang/Object;

    .line 333
    .line 334
    .line 335
    move-result-object v7

    .line 336
    check-cast v7, Lyyh;

    .line 337
    .line 338
    invoke-virtual {v7}, Laaxe;->q()Laawz;

    .line 339
    .line 340
    .line 341
    move-result-object v7

    .line 342
    sget-object v13, Liyi;->b:[Ljava/lang/String;

    .line 343
    .line 344
    aget-object v13, v13, v5

    .line 345
    .line 346
    invoke-virtual {v7}, Laawz;->O()V

    .line 347
    .line 348
    .line 349
    iget-object v14, v7, Laawz;->b:Laaxe;

    .line 350
    .line 351
    check-cast v14, Lyyh;

    .line 352
    .line 353
    invoke-static {v13}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 354
    .line 355
    .line 356
    iget v15, v14, Lyyh;->b:I

    .line 357
    .line 358
    or-int/lit8 v15, v15, 0x4

    .line 359
    .line 360
    iput v15, v14, Lyyh;->b:I

    .line 361
    .line 362
    iput-object v13, v14, Lyyh;->d:Ljava/lang/String;

    .line 363
    .line 364
    invoke-virtual {v11, v12, v7}, Laawz;->cf(ILaawz;)V

    .line 365
    .line 366
    .line 367
    :goto_3
    add-int/lit8 v12, v12, 0x1

    .line 368
    .line 369
    move/from16 v7, p0

    .line 370
    .line 371
    goto :goto_2

    .line 372
    :cond_e
    move/from16 p0, v7

    .line 373
    .line 374
    invoke-virtual {v8, v9, v11}, Laawz;->ce(ILaawz;)V

    .line 375
    .line 376
    .line 377
    :goto_4
    add-int/lit8 v9, v9, 0x1

    .line 378
    .line 379
    move/from16 v7, p0

    .line 380
    .line 381
    goto/16 :goto_1

    .line 382
    .line 383
    :cond_f
    move/from16 p0, v7

    .line 384
    .line 385
    invoke-virtual {v2}, Laawz;->O()V

    .line 386
    .line 387
    .line 388
    iget-object v1, v2, Laawz;->b:Laaxe;

    .line 389
    .line 390
    check-cast v1, Lyyx;

    .line 391
    .line 392
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 393
    .line 394
    .line 395
    move-result-object v7

    .line 396
    check-cast v7, Lyyk;

    .line 397
    .line 398
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 399
    .line 400
    .line 401
    iput-object v7, v1, Lyyx;->i:Lyyk;

    .line 402
    .line 403
    iget v7, v1, Lyyx;->b:I

    .line 404
    .line 405
    or-int/lit16 v7, v7, 0x4000

    .line 406
    .line 407
    iput v7, v1, Lyyx;->b:I

    .line 408
    .line 409
    goto :goto_5

    .line 410
    :cond_10
    move/from16 p0, v7

    .line 411
    .line 412
    move v5, v6

    .line 413
    :goto_5
    const v1, 0x7f14098a

    .line 414
    .line 415
    .line 416
    invoke-virtual {v3, v1, v6}, Lcgm;->x(IZ)Z

    .line 417
    .line 418
    .line 419
    move-result v1

    .line 420
    if-eqz v1, :cond_15

    .line 421
    .line 422
    iget-object v1, v2, Laawz;->b:Laaxe;

    .line 423
    .line 424
    check-cast v1, Lyyx;

    .line 425
    .line 426
    iget-object v1, v1, Lyyx;->i:Lyyk;

    .line 427
    .line 428
    if-nez v1, :cond_11

    .line 429
    .line 430
    sget-object v1, Lyyk;->a:Lyyk;

    .line 431
    .line 432
    :cond_11
    invoke-virtual {v1}, Laaxe;->q()Laawz;

    .line 433
    .line 434
    .line 435
    move-result-object v1

    .line 436
    move v3, v6

    .line 437
    :goto_6
    iget-object v7, v1, Laawz;->b:Laaxe;

    .line 438
    .line 439
    check-cast v7, Lyyk;

    .line 440
    .line 441
    iget-object v7, v7, Lyyk;->b:Laaxu;

    .line 442
    .line 443
    invoke-interface {v7}, Laaxu;->size()I

    .line 444
    .line 445
    .line 446
    move-result v7

    .line 447
    if-ge v3, v7, :cond_14

    .line 448
    .line 449
    invoke-virtual {v1, v3}, Laawz;->bD(I)Lyyi;

    .line 450
    .line 451
    .line 452
    move-result-object v7

    .line 453
    iget-object v8, v7, Lyyi;->c:Ljava/lang/String;

    .line 454
    .line 455
    invoke-virtual {v8, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 456
    .line 457
    .line 458
    move-result v8

    .line 459
    if-eqz v8, :cond_13

    .line 460
    .line 461
    move v8, v6

    .line 462
    :goto_7
    iget-object v9, v7, Lyyi;->e:Laaxu;

    .line 463
    .line 464
    invoke-interface {v9}, Laaxu;->size()I

    .line 465
    .line 466
    .line 467
    move-result v9

    .line 468
    if-ge v8, v9, :cond_13

    .line 469
    .line 470
    iget-object v9, v7, Lyyi;->e:Laaxu;

    .line 471
    .line 472
    invoke-interface {v9, v8}, Laaxu;->get(I)Ljava/lang/Object;

    .line 473
    .line 474
    .line 475
    move-result-object v9

    .line 476
    check-cast v9, Lyyh;

    .line 477
    .line 478
    iget v9, v9, Lyyh;->c:I

    .line 479
    .line 480
    invoke-static {v9}, La;->aH(I)I

    .line 481
    .line 482
    .line 483
    move-result v9

    .line 484
    if-eqz v9, :cond_12

    .line 485
    .line 486
    if-ne v9, v4, :cond_12

    .line 487
    .line 488
    iget-object v9, v7, Lyyi;->e:Laaxu;

    .line 489
    .line 490
    invoke-interface {v9, v8}, Laaxu;->get(I)Ljava/lang/Object;

    .line 491
    .line 492
    .line 493
    move-result-object v9

    .line 494
    check-cast v9, Lyyh;

    .line 495
    .line 496
    invoke-virtual {v9}, Laaxe;->q()Laawz;

    .line 497
    .line 498
    .line 499
    move-result-object v9

    .line 500
    sget-object v10, Lyyj;->a:Lyyj;

    .line 501
    .line 502
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    .line 503
    .line 504
    .line 505
    move-result-object v10

    .line 506
    sget-object v11, Liyi;->b:[Ljava/lang/String;

    .line 507
    .line 508
    aget-object v11, v11, v5

    .line 509
    .line 510
    invoke-virtual {v10}, Laawz;->O()V

    .line 511
    .line 512
    .line 513
    iget-object v12, v10, Laawz;->b:Laaxe;

    .line 514
    .line 515
    check-cast v12, Lyyj;

    .line 516
    .line 517
    invoke-static {v11}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 518
    .line 519
    .line 520
    iget v13, v12, Lyyj;->b:I

    .line 521
    .line 522
    or-int/lit8 v13, v13, 0x1

    .line 523
    .line 524
    iput v13, v12, Lyyj;->b:I

    .line 525
    .line 526
    iput-object v11, v12, Lyyj;->c:Ljava/lang/String;

    .line 527
    .line 528
    invoke-virtual {v10}, Laawz;->O()V

    .line 529
    .line 530
    .line 531
    iget-object v11, v10, Laawz;->b:Laaxe;

    .line 532
    .line 533
    check-cast v11, Lyyj;

    .line 534
    .line 535
    const-string v12, "zh-t-i0-pinyin-x-f0-delight"

    .line 536
    .line 537
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 538
    .line 539
    .line 540
    iget v13, v11, Lyyj;->b:I

    .line 541
    .line 542
    or-int/2addr v13, v4

    .line 543
    iput v13, v11, Lyyj;->b:I

    .line 544
    .line 545
    iput-object v12, v11, Lyyj;->d:Ljava/lang/String;

    .line 546
    .line 547
    invoke-virtual {v9}, Laawz;->O()V

    .line 548
    .line 549
    .line 550
    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 551
    .line 552
    check-cast v11, Lyyh;

    .line 553
    .line 554
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 555
    .line 556
    .line 557
    move-result-object v10

    .line 558
    check-cast v10, Lyyj;

    .line 559
    .line 560
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 561
    .line 562
    .line 563
    iput-object v10, v11, Lyyh;->f:Lyyj;

    .line 564
    .line 565
    iget v10, v11, Lyyh;->b:I

    .line 566
    .line 567
    or-int/lit8 v10, v10, 0x10

    .line 568
    .line 569
    iput v10, v11, Lyyh;->b:I

    .line 570
    .line 571
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 572
    .line 573
    .line 574
    move-result-object v9

    .line 575
    check-cast v9, Lyyh;

    .line 576
    .line 577
    invoke-virtual {v7}, Laaxe;->q()Laawz;

    .line 578
    .line 579
    .line 580
    move-result-object v7

    .line 581
    invoke-virtual {v7}, Laawz;->O()V

    .line 582
    .line 583
    .line 584
    iget-object v10, v7, Laawz;->b:Laaxe;

    .line 585
    .line 586
    check-cast v10, Lyyi;

    .line 587
    .line 588
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 589
    .line 590
    .line 591
    invoke-virtual {v10}, Lyyi;->b()V

    .line 592
    .line 593
    .line 594
    iget-object v10, v10, Lyyi;->e:Laaxu;

    .line 595
    .line 596
    invoke-interface {v10, v8, v9}, Laaxu;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 597
    .line 598
    .line 599
    invoke-virtual {v1, v3, v7}, Laawz;->ce(ILaawz;)V

    .line 600
    .line 601
    .line 602
    goto :goto_8

    .line 603
    :cond_12
    add-int/lit8 v8, v8, 0x1

    .line 604
    .line 605
    goto/16 :goto_7

    .line 606
    .line 607
    :cond_13
    :goto_8
    add-int/lit8 v3, v3, 0x1

    .line 608
    .line 609
    goto/16 :goto_6

    .line 610
    .line 611
    :cond_14
    invoke-virtual {v2}, Laawz;->O()V

    .line 612
    .line 613
    .line 614
    iget-object v0, v2, Laawz;->b:Laaxe;

    .line 615
    .line 616
    check-cast v0, Lyyx;

    .line 617
    .line 618
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 619
    .line 620
    .line 621
    move-result-object v1

    .line 622
    check-cast v1, Lyyk;

    .line 623
    .line 624
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 625
    .line 626
    .line 627
    iput-object v1, v0, Lyyx;->i:Lyyk;

    .line 628
    .line 629
    iget v1, v0, Lyyx;->b:I

    .line 630
    .line 631
    or-int/lit16 v1, v1, 0x4000

    .line 632
    .line 633
    iput v1, v0, Lyyx;->b:I

    .line 634
    .line 635
    :cond_15
    return-void
.end method
