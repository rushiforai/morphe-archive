.class final Lham;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldwk;


# instance fields
.field private final a:Landroid/content/Context;

.field private final b:Landroid/net/Uri;

.field private final c:Lcom/google/android/apps/inputmethod/libs/expression/tenoranimation/TenorAnimationJni;


# direct methods
.method public constructor <init>(Landroid/content/Context;Landroid/net/Uri;Lcom/google/android/apps/inputmethod/libs/expression/tenoranimation/TenorAnimationJni;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lham;->a:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lham;->b:Landroid/net/Uri;

    .line 7
    .line 8
    iput-object p3, p0, Lham;->c:Lcom/google/android/apps/inputmethod/libs/expression/tenoranimation/TenorAnimationJni;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Class;
    .locals 0

    .line 1
    const-class p0, Ljava/nio/ByteBuffer;

    .line 2
    .line 3
    return-object p0
.end method

.method public final d()V
    .locals 0

    .line 1
    return-void
.end method

.method public final eo()V
    .locals 0

    .line 1
    return-void
.end method

.method public final f(Lduk;Ldwj;)V
    .locals 29

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p2

    .line 4
    .line 5
    const-string v3, "Failed to clean up temp file"

    .line 6
    .line 7
    const-string v4, "loadData"

    .line 8
    .line 9
    const-string v5, "com/google/android/apps/inputmethod/libs/expression/sticker/DynamicArtStickerLoader$ByteBufferUriFetcher"

    .line 10
    .line 11
    sget-object v0, Lhbr;->b:Lhbr;

    .line 12
    .line 13
    invoke-virtual {v0}, Lhbr;->a()Lwrk;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 18
    .line 19
    .line 20
    move-result v6

    .line 21
    const-string v11, "DynamicArtStickerLoader.java"

    .line 22
    .line 23
    if-nez v6, :cond_0

    .line 24
    .line 25
    new-instance v12, Ljava/lang/IllegalStateException;

    .line 26
    .line 27
    const-string v0, "Skia fonts information is unavailable"

    .line 28
    .line 29
    invoke-direct {v12, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    sget-object v0, Lhan;->a:Lxhg;

    .line 33
    .line 34
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object v7

    .line 38
    const-string v9, "loadData"

    .line 39
    .line 40
    const/16 v10, 0x4b

    .line 41
    .line 42
    const-string v8, "com/google/android/apps/inputmethod/libs/expression/sticker/DynamicArtStickerLoader$ByteBufferUriFetcher"

    .line 43
    .line 44
    invoke-static/range {v7 .. v12}, Ldkc;->g(Lxhu;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 45
    .line 46
    .line 47
    invoke-interface {v2, v12}, Ldwj;->e(Ljava/lang/Exception;)V

    .line 48
    .line 49
    .line 50
    return-void

    .line 51
    :cond_0
    :try_start_0
    const-string v6, "dynamicart"

    .line 52
    .line 53
    const-string v7, ".png"

    .line 54
    .line 55
    iget-object v8, v1, Lham;->a:Landroid/content/Context;

    .line 56
    .line 57
    invoke-virtual {v8}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 58
    .line 59
    .line 60
    move-result-object v8

    .line 61
    invoke-static {v6, v7, v8}, Ljava/io/File;->createTempFile(Ljava/lang/String;Ljava/lang/String;Ljava/io/File;)Ljava/io/File;

    .line 62
    .line 63
    .line 64
    move-result-object v6
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_a

    .line 65
    :try_start_1
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    check-cast v0, Lhbx;

    .line 70
    .line 71
    iget-object v8, v1, Lham;->b:Landroid/net/Uri;

    .line 72
    .line 73
    invoke-static {v8}, Lhca;->t(Landroid/net/Uri;)Z

    .line 74
    .line 75
    .line 76
    move-result v9

    .line 77
    if-eqz v9, :cond_12

    .line 78
    .line 79
    invoke-static {}, Lhca;->s()Lhbz;

    .line 80
    .line 81
    .line 82
    move-result-object v9

    .line 83
    const-string v10, "animation"

    .line 84
    .line 85
    invoke-virtual {v8, v10}, Landroid/net/Uri;->getQueryParameter(Ljava/lang/String;)Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v10

    .line 89
    if-eqz v10, :cond_1

    .line 90
    .line 91
    invoke-virtual {v9, v10}, Lhbz;->b(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    :cond_1
    const-string v10, "line"

    .line 95
    .line 96
    invoke-virtual {v8, v10}, Landroid/net/Uri;->getQueryParameters(Ljava/lang/String;)Ljava/util/List;

    .line 97
    .line 98
    .line 99
    move-result-object v10

    .line 100
    if-eqz v10, :cond_2

    .line 101
    .line 102
    invoke-interface {v10}, Ljava/util/List;->isEmpty()Z

    .line 103
    .line 104
    .line 105
    move-result v12

    .line 106
    if-nez v12, :cond_2

    .line 107
    .line 108
    invoke-virtual {v9, v10}, Lhbz;->d(Ljava/util/List;)V

    .line 109
    .line 110
    .line 111
    :cond_2
    const-string v10, "width"

    .line 112
    .line 113
    invoke-virtual {v8, v10}, Landroid/net/Uri;->getQueryParameter(Ljava/lang/String;)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v10

    .line 117
    if-eqz v10, :cond_3

    .line 118
    .line 119
    invoke-static {v10}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 120
    .line 121
    .line 122
    move-result v10

    .line 123
    invoke-virtual {v9, v10}, Lhbz;->g(I)V

    .line 124
    .line 125
    .line 126
    :cond_3
    const-string v10, "height"

    .line 127
    .line 128
    invoke-virtual {v8, v10}, Landroid/net/Uri;->getQueryParameter(Ljava/lang/String;)Ljava/lang/String;

    .line 129
    .line 130
    .line 131
    move-result-object v10

    .line 132
    if-eqz v10, :cond_4

    .line 133
    .line 134
    invoke-static {v10}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 135
    .line 136
    .line 137
    move-result v10

    .line 138
    invoke-virtual {v9, v10}, Lhbz;->c(I)V

    .line 139
    .line 140
    .line 141
    :cond_4
    const-string v10, "start_percent"

    .line 142
    .line 143
    invoke-virtual {v8, v10}, Landroid/net/Uri;->getQueryParameter(Ljava/lang/String;)Ljava/lang/String;

    .line 144
    .line 145
    .line 146
    move-result-object v10

    .line 147
    if-eqz v10, :cond_5

    .line 148
    .line 149
    invoke-static {v10}, Ljava/lang/Float;->parseFloat(Ljava/lang/String;)F

    .line 150
    .line 151
    .line 152
    move-result v10

    .line 153
    invoke-virtual {v9, v10}, Lhbz;->e(F)V

    .line 154
    .line 155
    .line 156
    :cond_5
    const-string v10, "stop_percent"

    .line 157
    .line 158
    invoke-virtual {v8, v10}, Landroid/net/Uri;->getQueryParameter(Ljava/lang/String;)Ljava/lang/String;

    .line 159
    .line 160
    .line 161
    move-result-object v10

    .line 162
    if-eqz v10, :cond_6

    .line 163
    .line 164
    invoke-static {v10}, Ljava/lang/Float;->parseFloat(Ljava/lang/String;)F

    .line 165
    .line 166
    .line 167
    move-result v10

    .line 168
    invoke-virtual {v9, v10}, Lhbz;->f(F)V

    .line 169
    .line 170
    .line 171
    :cond_6
    invoke-virtual {v9}, Lhbz;->a()Lhca;

    .line 172
    .line 173
    .line 174
    move-result-object v9

    .line 175
    invoke-static {}, Lqht;->b()Lqhw;

    .line 176
    .line 177
    .line 178
    move-result-object v10

    .line 179
    sget-object v12, Lcom/google/android/apps/inputmethod/libs/expression/tenoranimation/TenorAnimationJni;->b:Lwsj;

    .line 180
    .line 181
    invoke-interface {v12}, Lwsj;->get()Ljava/lang/Object;

    .line 182
    .line 183
    .line 184
    move-result-object v12

    .line 185
    check-cast v12, Ljava/lang/Boolean;

    .line 186
    .line 187
    invoke-virtual {v12}, Ljava/lang/Boolean;->booleanValue()Z

    .line 188
    .line 189
    .line 190
    move-result v12
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_9
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_8
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    .line 191
    const-string v13, "render"

    .line 192
    .line 193
    const-string v14, "TenorAnimationJni.java"

    .line 194
    .line 195
    const-string v15, "com/google/android/apps/inputmethod/libs/expression/tenoranimation/TenorAnimationJni"

    .line 196
    .line 197
    const/16 v16, 0x0

    .line 198
    .line 199
    if-eqz v12, :cond_11

    .line 200
    .line 201
    :try_start_2
    iget-object v12, v0, Lhbx;->b:Ljava/io/File;

    .line 202
    .line 203
    invoke-virtual {v12}, Ljava/io/File;->exists()Z

    .line 204
    .line 205
    .line 206
    move-result v17

    .line 207
    if-eqz v17, :cond_10

    .line 208
    .line 209
    invoke-virtual {v6}, Ljava/io/File;->exists()Z

    .line 210
    .line 211
    .line 212
    move-result v17

    .line 213
    if-eqz v17, :cond_10

    .line 214
    .line 215
    iget-object v13, v0, Lhbx;->c:Lwze;

    .line 216
    .line 217
    const/16 v17, 0x1

    .line 218
    .line 219
    iget-object v7, v9, Lhca;->a:Ljava/lang/String;

    .line 220
    .line 221
    invoke-virtual {v13, v7}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 222
    .line 223
    .line 224
    move-result-object v13

    .line 225
    check-cast v13, Lhbt;
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_9
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_8
    .catchall {:try_start_2 .. :try_end_2} :catchall_3

    .line 226
    .line 227
    const/16 v18, 0x0

    .line 228
    .line 229
    move-object/from16 v19, v6

    .line 230
    .line 231
    const-string v6, "createRenderRequest"

    .line 232
    .line 233
    if-nez v13, :cond_7

    .line 234
    .line 235
    :try_start_3
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/expression/tenoranimation/TenorAnimationJni;->a:Lxhg;

    .line 236
    .line 237
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 238
    .line 239
    .line 240
    move-result-object v0

    .line 241
    check-cast v0, Lxhd;

    .line 242
    .line 243
    const/16 v7, 0x62

    .line 244
    .line 245
    invoke-interface {v0, v15, v6, v7, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 246
    .line 247
    .line 248
    move-result-object v0

    .line 249
    check-cast v0, Lxhd;

    .line 250
    .line 251
    const-string v6, "Couldn\'t find animation file template info."

    .line 252
    .line 253
    invoke-interface {v0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 254
    .line 255
    .line 256
    move-object/from16 v22, v3

    .line 257
    .line 258
    move-object/from16 v28, v4

    .line 259
    .line 260
    move-object/from16 v20, v8

    .line 261
    .line 262
    move-object/from16 v21, v12

    .line 263
    .line 264
    goto/16 :goto_2

    .line 265
    .line 266
    :cond_7
    iget-object v13, v13, Lhbt;->d:Lwyx;

    .line 267
    .line 268
    move-object/from16 v20, v8

    .line 269
    .line 270
    iget-object v8, v9, Lhca;->b:Lwyx;

    .line 271
    .line 272
    move-object/from16 v21, v12

    .line 273
    .line 274
    invoke-virtual {v8}, Lwyx;->size()I

    .line 275
    .line 276
    .line 277
    move-result v12

    .line 278
    move-object v1, v13

    .line 279
    check-cast v1, Lxed;

    .line 280
    .line 281
    iget v1, v1, Lxed;->d:I

    .line 282
    .line 283
    if-eq v12, v1, :cond_8

    .line 284
    .line 285
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/expression/tenoranimation/TenorAnimationJni;->a:Lxhg;

    .line 286
    .line 287
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 288
    .line 289
    .line 290
    move-result-object v0

    .line 291
    check-cast v0, Lxhd;

    .line 292
    .line 293
    const/16 v1, 0x67

    .line 294
    .line 295
    invoke-interface {v0, v15, v6, v1, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 296
    .line 297
    .line 298
    move-result-object v0

    .line 299
    check-cast v0, Lxhd;

    .line 300
    .line 301
    const-string v1, "Either line breaking is wrong or it doesn\'t have enough line info."

    .line 302
    .line 303
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 304
    .line 305
    .line 306
    move-object/from16 v22, v3

    .line 307
    .line 308
    move-object/from16 v28, v4

    .line 309
    .line 310
    goto/16 :goto_2

    .line 311
    .line 312
    :cond_8
    sget-object v1, Lyzg;->a:Lyzg;

    .line 313
    .line 314
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 315
    .line 316
    .line 317
    move-result-object v1

    .line 318
    invoke-interface {v8}, Ljava/util/List;->size()I

    .line 319
    .line 320
    .line 321
    move-result v12
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_5
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_4
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 322
    move-object/from16 v22, v3

    .line 323
    .line 324
    move/from16 v2, v16

    .line 325
    .line 326
    move v3, v2

    .line 327
    :goto_0
    if-ge v2, v12, :cond_a

    .line 328
    .line 329
    :try_start_4
    invoke-interface {v8, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 330
    .line 331
    .line 332
    move-result-object v23

    .line 333
    move/from16 v24, v2

    .line 334
    .line 335
    move-object/from16 v2, v23

    .line 336
    .line 337
    check-cast v2, Ljava/lang/String;

    .line 338
    .line 339
    invoke-virtual {v13, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 340
    .line 341
    .line 342
    move-result-object v23

    .line 343
    move/from16 v25, v3

    .line 344
    .line 345
    move-object/from16 v3, v23

    .line 346
    .line 347
    check-cast v3, Lhby;

    .line 348
    .line 349
    sget-object v23, Lyzj;->a:Lyzj;

    .line 350
    .line 351
    move-object/from16 v26, v8

    .line 352
    .line 353
    invoke-virtual/range {v23 .. v23}, Laaxe;->n()Laawz;

    .line 354
    .line 355
    .line 356
    move-result-object v8

    .line 357
    move/from16 v23, v12

    .line 358
    .line 359
    iget-object v12, v3, Lhby;->a:Ljava/lang/String;

    .line 360
    .line 361
    invoke-virtual {v8}, Laawz;->O()V

    .line 362
    .line 363
    .line 364
    move-object/from16 v27, v13

    .line 365
    .line 366
    iget-object v13, v8, Laawz;->b:Laaxe;

    .line 367
    .line 368
    check-cast v13, Lyzj;

    .line 369
    .line 370
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_1
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 371
    .line 372
    .line 373
    move-object/from16 v28, v4

    .line 374
    .line 375
    :try_start_5
    iget v4, v13, Lyzj;->b:I

    .line 376
    .line 377
    or-int/lit8 v4, v4, 0x1

    .line 378
    .line 379
    iput v4, v13, Lyzj;->b:I

    .line 380
    .line 381
    iput-object v12, v13, Lyzj;->c:Ljava/lang/String;

    .line 382
    .line 383
    iget v4, v3, Lhby;->d:I

    .line 384
    .line 385
    int-to-float v4, v4

    .line 386
    invoke-virtual {v8}, Laawz;->O()V

    .line 387
    .line 388
    .line 389
    iget-object v12, v8, Laawz;->b:Laaxe;

    .line 390
    .line 391
    check-cast v12, Lyzj;

    .line 392
    .line 393
    iget v13, v12, Lyzj;->b:I

    .line 394
    .line 395
    or-int/lit8 v13, v13, 0x8

    .line 396
    .line 397
    iput v13, v12, Lyzj;->b:I

    .line 398
    .line 399
    iput v4, v12, Lyzj;->e:F

    .line 400
    .line 401
    iget v3, v3, Lhby;->e:I

    .line 402
    .line 403
    int-to-float v3, v3

    .line 404
    invoke-virtual {v8}, Laawz;->O()V

    .line 405
    .line 406
    .line 407
    iget-object v4, v8, Laawz;->b:Laaxe;

    .line 408
    .line 409
    check-cast v4, Lyzj;

    .line 410
    .line 411
    iget v12, v4, Lyzj;->b:I

    .line 412
    .line 413
    or-int/lit8 v12, v12, 0x10

    .line 414
    .line 415
    iput v12, v4, Lyzj;->b:I

    .line 416
    .line 417
    iput v3, v4, Lyzj;->f:F

    .line 418
    .line 419
    invoke-virtual {v8}, Laawz;->O()V

    .line 420
    .line 421
    .line 422
    iget-object v3, v8, Laawz;->b:Laaxe;

    .line 423
    .line 424
    check-cast v3, Lyzj;

    .line 425
    .line 426
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 427
    .line 428
    .line 429
    iget v4, v3, Lyzj;->b:I

    .line 430
    .line 431
    or-int/lit8 v4, v4, 0x2

    .line 432
    .line 433
    iput v4, v3, Lyzj;->b:I

    .line 434
    .line 435
    iput-object v2, v3, Lyzj;->d:Ljava/lang/String;

    .line 436
    .line 437
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 438
    .line 439
    .line 440
    move-result-object v2

    .line 441
    check-cast v2, Lyzj;

    .line 442
    .line 443
    invoke-virtual {v1}, Laawz;->O()V

    .line 444
    .line 445
    .line 446
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 447
    .line 448
    check-cast v3, Lyzg;

    .line 449
    .line 450
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 451
    .line 452
    .line 453
    iget-object v4, v3, Lyzg;->b:Laaxu;

    .line 454
    .line 455
    invoke-interface {v4}, Laaxu;->c()Z

    .line 456
    .line 457
    .line 458
    move-result v8

    .line 459
    if-nez v8, :cond_9

    .line 460
    .line 461
    invoke-static {v4}, Laaxe;->E(Laaxu;)Laaxu;

    .line 462
    .line 463
    .line 464
    move-result-object v4

    .line 465
    iput-object v4, v3, Lyzg;->b:Laaxu;

    .line 466
    .line 467
    :cond_9
    iget-object v3, v3, Lyzg;->b:Laaxu;

    .line 468
    .line 469
    invoke-interface {v3, v2}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 470
    .line 471
    .line 472
    add-int/lit8 v2, v24, 0x1

    .line 473
    .line 474
    add-int/lit8 v3, v25, 0x1

    .line 475
    .line 476
    move/from16 v12, v23

    .line 477
    .line 478
    move-object/from16 v8, v26

    .line 479
    .line 480
    move-object/from16 v13, v27

    .line 481
    .line 482
    move-object/from16 v4, v28

    .line 483
    .line 484
    goto/16 :goto_0

    .line 485
    .line 486
    :catchall_0
    move-exception v0

    .line 487
    move-object/from16 v28, v4

    .line 488
    .line 489
    goto/16 :goto_4

    .line 490
    .line 491
    :catch_0
    move-exception v0

    .line 492
    goto :goto_1

    .line 493
    :catch_1
    move-exception v0

    .line 494
    :goto_1
    move-object/from16 v28, v4

    .line 495
    .line 496
    goto/16 :goto_5

    .line 497
    .line 498
    :cond_a
    move-object/from16 v28, v4

    .line 499
    .line 500
    new-instance v2, Ljava/io/File;

    .line 501
    .line 502
    iget-object v0, v0, Lhbx;->a:Ljava/io/File;

    .line 503
    .line 504
    invoke-direct {v2, v0, v7}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 505
    .line 506
    .line 507
    invoke-static {v2}, Lskp;->n(Ljava/io/File;)[B

    .line 508
    .line 509
    .line 510
    move-result-object v0

    .line 511
    if-nez v0, :cond_b

    .line 512
    .line 513
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/expression/tenoranimation/TenorAnimationJni;->a:Lxhg;

    .line 514
    .line 515
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 516
    .line 517
    .line 518
    move-result-object v0

    .line 519
    check-cast v0, Lxhd;

    .line 520
    .line 521
    const/16 v1, 0x7c

    .line 522
    .line 523
    invoke-interface {v0, v15, v6, v1, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 524
    .line 525
    .line 526
    move-result-object v0

    .line 527
    check-cast v0, Lxhd;

    .line 528
    .line 529
    const-string v1, "Reading animation file failed."

    .line 530
    .line 531
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 532
    .line 533
    .line 534
    goto/16 :goto_2

    .line 535
    .line 536
    :cond_b
    invoke-static {v0}, Laawg;->s([B)Laawg;

    .line 537
    .line 538
    .line 539
    move-result-object v0

    .line 540
    sget-object v2, Lyzi;->a:Lyzi;

    .line 541
    .line 542
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 543
    .line 544
    .line 545
    move-result-object v2

    .line 546
    sget-object v3, Lyzf;->a:Lyzf;

    .line 547
    .line 548
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 549
    .line 550
    .line 551
    move-result-object v3

    .line 552
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 553
    .line 554
    .line 555
    move-result-object v1

    .line 556
    check-cast v1, Lyzg;

    .line 557
    .line 558
    invoke-virtual {v3}, Laawz;->O()V

    .line 559
    .line 560
    .line 561
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 562
    .line 563
    check-cast v4, Lyzf;

    .line 564
    .line 565
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 566
    .line 567
    .line 568
    iput-object v1, v4, Lyzf;->e:Lyzg;

    .line 569
    .line 570
    iget v1, v4, Lyzf;->b:I

    .line 571
    .line 572
    or-int/lit8 v1, v1, 0x1

    .line 573
    .line 574
    iput v1, v4, Lyzf;->b:I

    .line 575
    .line 576
    invoke-virtual {v3}, Laawz;->O()V

    .line 577
    .line 578
    .line 579
    iget-object v1, v3, Laawz;->b:Laaxe;

    .line 580
    .line 581
    check-cast v1, Lyzf;

    .line 582
    .line 583
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 584
    .line 585
    .line 586
    const/4 v4, 0x5

    .line 587
    iput v4, v1, Lyzf;->c:I

    .line 588
    .line 589
    iput-object v0, v1, Lyzf;->d:Ljava/lang/Object;

    .line 590
    .line 591
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 592
    .line 593
    .line 594
    move-result-object v0

    .line 595
    check-cast v0, Lyzf;

    .line 596
    .line 597
    invoke-virtual {v2}, Laawz;->O()V

    .line 598
    .line 599
    .line 600
    iget-object v1, v2, Laawz;->b:Laaxe;

    .line 601
    .line 602
    check-cast v1, Lyzi;

    .line 603
    .line 604
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 605
    .line 606
    .line 607
    iput-object v0, v1, Lyzi;->d:Lyzf;

    .line 608
    .line 609
    iget v0, v1, Lyzi;->b:I

    .line 610
    .line 611
    or-int/lit8 v0, v0, 0x2

    .line 612
    .line 613
    iput v0, v1, Lyzi;->b:I

    .line 614
    .line 615
    sget-object v0, Lyzh;->a:Lyzh;

    .line 616
    .line 617
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 618
    .line 619
    .line 620
    move-result-object v0

    .line 621
    iget v1, v9, Lhca;->c:I

    .line 622
    .line 623
    invoke-virtual {v0}, Laawz;->O()V

    .line 624
    .line 625
    .line 626
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 627
    .line 628
    check-cast v3, Lyzh;

    .line 629
    .line 630
    iget v4, v3, Lyzh;->b:I

    .line 631
    .line 632
    or-int/lit8 v4, v4, 0x1

    .line 633
    .line 634
    iput v4, v3, Lyzh;->b:I

    .line 635
    .line 636
    iput v1, v3, Lyzh;->c:I

    .line 637
    .line 638
    iget v1, v9, Lhca;->d:I

    .line 639
    .line 640
    invoke-virtual {v0}, Laawz;->O()V

    .line 641
    .line 642
    .line 643
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 644
    .line 645
    check-cast v3, Lyzh;

    .line 646
    .line 647
    iget v4, v3, Lyzh;->b:I

    .line 648
    .line 649
    or-int/lit8 v4, v4, 0x2

    .line 650
    .line 651
    iput v4, v3, Lyzh;->b:I

    .line 652
    .line 653
    iput v1, v3, Lyzh;->d:I

    .line 654
    .line 655
    iget v1, v9, Lhca;->e:F

    .line 656
    .line 657
    invoke-virtual {v0}, Laawz;->O()V

    .line 658
    .line 659
    .line 660
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 661
    .line 662
    check-cast v3, Lyzh;

    .line 663
    .line 664
    iget v4, v3, Lyzh;->b:I

    .line 665
    .line 666
    or-int/lit8 v4, v4, 0x20

    .line 667
    .line 668
    iput v4, v3, Lyzh;->b:I

    .line 669
    .line 670
    iput v1, v3, Lyzh;->f:F

    .line 671
    .line 672
    iget v1, v9, Lhca;->f:F

    .line 673
    .line 674
    invoke-virtual {v0}, Laawz;->O()V

    .line 675
    .line 676
    .line 677
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 678
    .line 679
    check-cast v3, Lyzh;

    .line 680
    .line 681
    iget v4, v3, Lyzh;->b:I

    .line 682
    .line 683
    or-int/lit8 v4, v4, 0x40

    .line 684
    .line 685
    iput v4, v3, Lyzh;->b:I

    .line 686
    .line 687
    iput v1, v3, Lyzh;->g:F

    .line 688
    .line 689
    invoke-virtual {v0}, Laawz;->O()V

    .line 690
    .line 691
    .line 692
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 693
    .line 694
    check-cast v1, Lyzh;

    .line 695
    .line 696
    const/4 v3, 0x3

    .line 697
    iput v3, v1, Lyzh;->e:I

    .line 698
    .line 699
    iget v3, v1, Lyzh;->b:I

    .line 700
    .line 701
    or-int/lit8 v3, v3, 0x8

    .line 702
    .line 703
    iput v3, v1, Lyzh;->b:I

    .line 704
    .line 705
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 706
    .line 707
    .line 708
    move-result-object v0

    .line 709
    check-cast v0, Lyzh;

    .line 710
    .line 711
    invoke-virtual {v2}, Laawz;->O()V

    .line 712
    .line 713
    .line 714
    iget-object v1, v2, Laawz;->b:Laaxe;

    .line 715
    .line 716
    check-cast v1, Lyzi;

    .line 717
    .line 718
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 719
    .line 720
    .line 721
    iput-object v0, v1, Lyzi;->c:Lyzh;

    .line 722
    .line 723
    iget v0, v1, Lyzi;->b:I

    .line 724
    .line 725
    or-int/lit8 v0, v0, 0x1

    .line 726
    .line 727
    iput v0, v1, Lyzi;->b:I

    .line 728
    .line 729
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 730
    .line 731
    .line 732
    move-result-object v0

    .line 733
    move-object/from16 v18, v0

    .line 734
    .line 735
    check-cast v18, Lyzi;

    .line 736
    .line 737
    :goto_2
    if-eqz v18, :cond_f

    .line 738
    .line 739
    sget-object v0, Lgyr;->w:Lgyr;

    .line 740
    .line 741
    invoke-interface {v10, v0}, Lqhw;->e(Lqif;)Lqib;

    .line 742
    .line 743
    .line 744
    move-result-object v0

    .line 745
    invoke-virtual/range {v18 .. v18}, Laavp;->j()[B

    .line 746
    .line 747
    .line 748
    move-result-object v1

    .line 749
    invoke-virtual/range {v21 .. v21}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 750
    .line 751
    .line 752
    move-result-object v2

    .line 753
    invoke-virtual/range {v19 .. v19}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 754
    .line 755
    .line 756
    move-result-object v3

    .line 757
    invoke-static {v1, v2, v3}, Lcom/google/android/apps/inputmethod/libs/expression/tenoranimation/TenorAnimationJni;->nativeRender([BLjava/lang/String;Ljava/lang/String;)Z

    .line 758
    .line 759
    .line 760
    move-result v1

    .line 761
    invoke-interface {v0}, Lqib;->b()V

    .line 762
    .line 763
    .line 764
    sget-object v0, Lgyq;->c:Lgyq;

    .line 765
    .line 766
    if-eqz v1, :cond_c

    .line 767
    .line 768
    sget-object v2, Lgyb;->a:Lgyb;

    .line 769
    .line 770
    goto :goto_3

    .line 771
    :cond_c
    sget-object v2, Lgyb;->e:Lgyb;

    .line 772
    .line 773
    :goto_3
    move/from16 v3, v17

    .line 774
    .line 775
    new-array v3, v3, [Ljava/lang/Object;

    .line 776
    .line 777
    aput-object v2, v3, v16

    .line 778
    .line 779
    invoke-interface {v10, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 780
    .line 781
    .line 782
    if-eqz v1, :cond_e

    .line 783
    .line 784
    invoke-static/range {v19 .. v19}, Legx;->a(Ljava/io/File;)Ljava/nio/ByteBuffer;

    .line 785
    .line 786
    .line 787
    move-result-object v0
    :try_end_5
    .catch Ljava/lang/RuntimeException; {:try_start_5 .. :try_end_5} :catch_3
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_2
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 788
    invoke-virtual/range {v19 .. v19}, Ljava/io/File;->delete()Z

    .line 789
    .line 790
    .line 791
    move-result v1

    .line 792
    if-nez v1, :cond_d

    .line 793
    .line 794
    sget-object v1, Lhan;->a:Lxhg;

    .line 795
    .line 796
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 797
    .line 798
    .line 799
    move-result-object v1

    .line 800
    check-cast v1, Lxhd;

    .line 801
    .line 802
    move-object/from16 v2, v28

    .line 803
    .line 804
    const/16 v3, 0x60

    .line 805
    .line 806
    invoke-interface {v1, v5, v2, v3, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 807
    .line 808
    .line 809
    move-result-object v1

    .line 810
    check-cast v1, Lxhd;

    .line 811
    .line 812
    move-object/from16 v3, v22

    .line 813
    .line 814
    invoke-interface {v1, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 815
    .line 816
    .line 817
    :cond_d
    move-object/from16 v1, p2

    .line 818
    .line 819
    invoke-interface {v1, v0}, Ldwj;->b(Ljava/lang/Object;)V

    .line 820
    .line 821
    .line 822
    return-void

    .line 823
    :cond_e
    move-object/from16 v1, p2

    .line 824
    .line 825
    move-object/from16 v3, v22

    .line 826
    .line 827
    move-object/from16 v2, v28

    .line 828
    .line 829
    goto/16 :goto_7

    .line 830
    .line 831
    :cond_f
    move-object/from16 v1, p2

    .line 832
    .line 833
    move-object/from16 v3, v22

    .line 834
    .line 835
    move-object/from16 v2, v28

    .line 836
    .line 837
    :try_start_6
    sget-object v0, Lgyq;->c:Lgyq;

    .line 838
    .line 839
    const/4 v4, 0x1

    .line 840
    new-array v4, v4, [Ljava/lang/Object;

    .line 841
    .line 842
    sget-object v6, Lgyb;->b:Lgyb;

    .line 843
    .line 844
    aput-object v6, v4, v16

    .line 845
    .line 846
    invoke-interface {v10, v0, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 847
    .line 848
    .line 849
    goto/16 :goto_7

    .line 850
    .line 851
    :catchall_1
    move-exception v0

    .line 852
    :goto_4
    move-object/from16 v3, v22

    .line 853
    .line 854
    move-object/from16 v2, v28

    .line 855
    .line 856
    goto/16 :goto_a

    .line 857
    .line 858
    :catch_2
    move-exception v0

    .line 859
    goto :goto_5

    .line 860
    :catch_3
    move-exception v0

    .line 861
    :goto_5
    move-object/from16 v1, p2

    .line 862
    .line 863
    move-object/from16 v3, v22

    .line 864
    .line 865
    move-object/from16 v2, v28

    .line 866
    .line 867
    goto/16 :goto_9

    .line 868
    .line 869
    :catchall_2
    move-exception v0

    .line 870
    move-object v2, v4

    .line 871
    goto/16 :goto_a

    .line 872
    .line 873
    :catch_4
    move-exception v0

    .line 874
    goto :goto_6

    .line 875
    :catch_5
    move-exception v0

    .line 876
    :goto_6
    move-object v1, v2

    .line 877
    move-object v2, v4

    .line 878
    goto/16 :goto_9

    .line 879
    .line 880
    :cond_10
    move-object v1, v2

    .line 881
    move-object v2, v4

    .line 882
    move-object/from16 v19, v6

    .line 883
    .line 884
    move-object/from16 v20, v8

    .line 885
    .line 886
    move-object/from16 v21, v12

    .line 887
    .line 888
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/expression/tenoranimation/TenorAnimationJni;->a:Lxhg;

    .line 889
    .line 890
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 891
    .line 892
    .line 893
    move-result-object v0

    .line 894
    check-cast v0, Lxhd;

    .line 895
    .line 896
    const/16 v4, 0x3d

    .line 897
    .line 898
    invoke-interface {v0, v15, v13, v4, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 899
    .line 900
    .line 901
    move-result-object v0

    .line 902
    check-cast v0, Lxhd;

    .line 903
    .line 904
    const-string v4, "fontDir: %s, outputFile: %s doesn\'t exist."

    .line 905
    .line 906
    invoke-virtual/range {v21 .. v21}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 907
    .line 908
    .line 909
    move-result-object v6

    .line 910
    invoke-virtual/range {v19 .. v19}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 911
    .line 912
    .line 913
    move-result-object v7

    .line 914
    invoke-interface {v0, v4, v6, v7}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 915
    .line 916
    .line 917
    sget-object v0, Lgyq;->c:Lgyq;

    .line 918
    .line 919
    const/4 v4, 0x1

    .line 920
    new-array v4, v4, [Ljava/lang/Object;

    .line 921
    .line 922
    sget-object v6, Lgyb;->d:Lgyb;

    .line 923
    .line 924
    aput-object v6, v4, v16

    .line 925
    .line 926
    invoke-interface {v10, v0, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 927
    .line 928
    .line 929
    goto :goto_7

    .line 930
    :cond_11
    move-object v1, v2

    .line 931
    move-object v2, v4

    .line 932
    move-object/from16 v19, v6

    .line 933
    .line 934
    move-object/from16 v20, v8

    .line 935
    .line 936
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/expression/tenoranimation/TenorAnimationJni;->a:Lxhg;

    .line 937
    .line 938
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 939
    .line 940
    .line 941
    move-result-object v0

    .line 942
    check-cast v0, Lxhd;

    .line 943
    .line 944
    const/16 v4, 0x34

    .line 945
    .line 946
    invoke-interface {v0, v15, v13, v4, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 947
    .line 948
    .line 949
    move-result-object v0

    .line 950
    check-cast v0, Lxhd;

    .line 951
    .line 952
    const-string v4, "Failed to load tenoranimation jni."

    .line 953
    .line 954
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 955
    .line 956
    .line 957
    sget-object v0, Lgyq;->c:Lgyq;

    .line 958
    .line 959
    const/4 v4, 0x1

    .line 960
    new-array v4, v4, [Ljava/lang/Object;

    .line 961
    .line 962
    sget-object v6, Lgyb;->c:Lgyb;

    .line 963
    .line 964
    aput-object v6, v4, v16

    .line 965
    .line 966
    invoke-interface {v10, v0, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 967
    .line 968
    .line 969
    :goto_7
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 970
    .line 971
    invoke-static/range {v20 .. v20}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 972
    .line 973
    .line 974
    move-result-object v4

    .line 975
    const-string v6, "Failed to render dynamic art uri "

    .line 976
    .line 977
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 978
    .line 979
    .line 980
    move-result-object v4

    .line 981
    invoke-virtual {v6, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 982
    .line 983
    .line 984
    move-result-object v4

    .line 985
    invoke-direct {v0, v4}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 986
    .line 987
    .line 988
    throw v0

    .line 989
    :cond_12
    move-object v1, v2

    .line 990
    move-object v2, v4

    .line 991
    move-object/from16 v19, v6

    .line 992
    .line 993
    move-object/from16 v20, v8

    .line 994
    .line 995
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 996
    .line 997
    invoke-static/range {v20 .. v20}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 998
    .line 999
    .line 1000
    move-result-object v4

    .line 1001
    const-string v6, " is not dynamic art"

    .line 1002
    .line 1003
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1004
    .line 1005
    .line 1006
    move-result-object v4

    .line 1007
    invoke-virtual {v4, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1008
    .line 1009
    .line 1010
    move-result-object v4

    .line 1011
    invoke-direct {v0, v4}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1012
    .line 1013
    .line 1014
    throw v0
    :try_end_6
    .catch Ljava/lang/RuntimeException; {:try_start_6 .. :try_end_6} :catch_7
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 1015
    :catch_6
    move-exception v0

    .line 1016
    goto :goto_9

    .line 1017
    :catch_7
    move-exception v0

    .line 1018
    goto :goto_9

    .line 1019
    :catchall_3
    move-exception v0

    .line 1020
    move-object v2, v4

    .line 1021
    move-object/from16 v19, v6

    .line 1022
    .line 1023
    goto :goto_a

    .line 1024
    :catch_8
    move-exception v0

    .line 1025
    goto :goto_8

    .line 1026
    :catch_9
    move-exception v0

    .line 1027
    :goto_8
    move-object v1, v2

    .line 1028
    move-object v2, v4

    .line 1029
    move-object/from16 v19, v6

    .line 1030
    .line 1031
    :goto_9
    :try_start_7
    sget-object v4, Lhan;->a:Lxhg;

    .line 1032
    .line 1033
    invoke-virtual {v4}, Lxgw;->c()Lxhu;

    .line 1034
    .line 1035
    .line 1036
    move-result-object v4

    .line 1037
    check-cast v4, Lxhd;

    .line 1038
    .line 1039
    invoke-interface {v4, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 1040
    .line 1041
    .line 1042
    move-result-object v4

    .line 1043
    check-cast v4, Lxhd;

    .line 1044
    .line 1045
    const/16 v6, 0x5b

    .line 1046
    .line 1047
    invoke-interface {v4, v5, v2, v6, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1048
    .line 1049
    .line 1050
    move-result-object v4

    .line 1051
    check-cast v4, Lxhd;

    .line 1052
    .line 1053
    const-string v6, "Dynamic art load failed for %s"

    .line 1054
    .line 1055
    move-object/from16 v7, p0

    .line 1056
    .line 1057
    iget-object v7, v7, Lham;->b:Landroid/net/Uri;

    .line 1058
    .line 1059
    invoke-interface {v4, v6, v7}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1060
    .line 1061
    .line 1062
    invoke-interface {v1, v0}, Ldwj;->e(Ljava/lang/Exception;)V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_4

    .line 1063
    .line 1064
    .line 1065
    invoke-virtual/range {v19 .. v19}, Ljava/io/File;->delete()Z

    .line 1066
    .line 1067
    .line 1068
    move-result v0

    .line 1069
    if-nez v0, :cond_14

    .line 1070
    .line 1071
    sget-object v0, Lhan;->a:Lxhg;

    .line 1072
    .line 1073
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1074
    .line 1075
    .line 1076
    move-result-object v0

    .line 1077
    check-cast v0, Lxhd;

    .line 1078
    .line 1079
    const/16 v1, 0x60

    .line 1080
    .line 1081
    invoke-interface {v0, v5, v2, v1, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1082
    .line 1083
    .line 1084
    move-result-object v0

    .line 1085
    check-cast v0, Lxhd;

    .line 1086
    .line 1087
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 1088
    .line 1089
    .line 1090
    goto :goto_b

    .line 1091
    :catchall_4
    move-exception v0

    .line 1092
    :goto_a
    invoke-virtual/range {v19 .. v19}, Ljava/io/File;->delete()Z

    .line 1093
    .line 1094
    .line 1095
    move-result v1

    .line 1096
    if-nez v1, :cond_13

    .line 1097
    .line 1098
    sget-object v1, Lhan;->a:Lxhg;

    .line 1099
    .line 1100
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 1101
    .line 1102
    .line 1103
    move-result-object v1

    .line 1104
    check-cast v1, Lxhd;

    .line 1105
    .line 1106
    const/16 v4, 0x60

    .line 1107
    .line 1108
    invoke-interface {v1, v5, v2, v4, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1109
    .line 1110
    .line 1111
    move-result-object v1

    .line 1112
    check-cast v1, Lxhd;

    .line 1113
    .line 1114
    invoke-interface {v1, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 1115
    .line 1116
    .line 1117
    :cond_13
    throw v0

    .line 1118
    :catch_a
    move-exception v0

    .line 1119
    move-object v1, v2

    .line 1120
    move-object v13, v0

    .line 1121
    sget-object v0, Lhan;->a:Lxhg;

    .line 1122
    .line 1123
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 1124
    .line 1125
    .line 1126
    move-result-object v7

    .line 1127
    const-string v10, "loadData"

    .line 1128
    .line 1129
    move-object v12, v11

    .line 1130
    const/16 v11, 0x53

    .line 1131
    .line 1132
    const-string v8, "Failed to create temp file."

    .line 1133
    .line 1134
    const-string v9, "com/google/android/apps/inputmethod/libs/expression/sticker/DynamicArtStickerLoader$ByteBufferUriFetcher"

    .line 1135
    .line 1136
    invoke-static/range {v7 .. v13}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 1137
    .line 1138
    .line 1139
    invoke-interface {v1, v13}, Ldwj;->e(Ljava/lang/Exception;)V

    .line 1140
    .line 1141
    .line 1142
    :cond_14
    :goto_b
    return-void
.end method

.method public final g()I
    .locals 0

    .line 1
    const/4 p0, 0x2

    .line 2
    return p0
.end method
