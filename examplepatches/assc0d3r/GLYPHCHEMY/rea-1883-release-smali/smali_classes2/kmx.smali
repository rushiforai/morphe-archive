.class public final synthetic Lkmx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lkmx;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkmx;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    iget v2, v0, Lkmx;->$cid:I

    .line 6
    .line 7
    const-string v3, "key"

    .line 8
    .line 9
    const-string v4, "point"

    .line 10
    .line 11
    const/4 v5, 0x1

    .line 12
    const/4 v6, 0x0

    .line 13
    const/4 v7, 0x0

    .line 14
    packed-switch v2, :pswitch_data_0

    .line 15
    .line 16
    .line 17
    move-object/from16 v2, p1

    .line 18
    .line 19
    check-cast v2, Ljava/lang/Integer;

    .line 20
    .line 21
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    check-cast v1, Lacwa;

    .line 26
    .line 27
    invoke-interface {v1}, Lacwa;->getKey()Lacwb;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    iget-object v0, v0, Lkmx;->a:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast v0, Ladkf;

    .line 34
    .line 35
    iget-object v0, v0, Ladkf;->b:Lacwc;

    .line 36
    .line 37
    invoke-interface {v0, v3}, Lacwc;->get(Lacwb;)Lacwa;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    sget-object v4, Ladds;->d:Lcin;

    .line 42
    .line 43
    if-eq v3, v4, :cond_17

    .line 44
    .line 45
    if-eq v1, v0, :cond_1a

    .line 46
    .line 47
    const/high16 v2, -0x80000000

    .line 48
    .line 49
    goto/16 :goto_6

    .line 50
    .line 51
    :pswitch_0
    move-object/from16 v10, p1

    .line 52
    .line 53
    check-cast v10, Ljava/lang/CharSequence;

    .line 54
    .line 55
    check-cast v1, Ljava/lang/Integer;

    .line 56
    .line 57
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 58
    .line 59
    .line 60
    move-result v1

    .line 61
    const-string v2, "$this$DelimitedRangesSequence"

    .line 62
    .line 63
    invoke-static {v10, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    iget-object v0, v0, Lkmx;->a:Ljava/lang/Object;

    .line 67
    .line 68
    invoke-interface {v0}, Ljava/util/Collection;->size()I

    .line 69
    .line 70
    .line 71
    move-result v2

    .line 72
    if-ne v2, v5, :cond_0

    .line 73
    .line 74
    invoke-static {v0}, Lzws;->aS(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    check-cast v0, Ljava/lang/String;

    .line 79
    .line 80
    invoke-static {v10, v0, v1, v6}, Lacyo;->ab(Ljava/lang/CharSequence;Ljava/lang/String;IZ)I

    .line 81
    .line 82
    .line 83
    move-result v1

    .line 84
    if-ltz v1, :cond_c

    .line 85
    .line 86
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    new-instance v2, Lactk;

    .line 91
    .line 92
    invoke-direct {v2, v1, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    goto/16 :goto_4

    .line 96
    .line 97
    :cond_0
    invoke-static {v1, v6}, Lacyo;->r(II)I

    .line 98
    .line 99
    .line 100
    move-result v1

    .line 101
    new-instance v2, Laczp;

    .line 102
    .line 103
    invoke-interface {v10}, Ljava/lang/CharSequence;->length()I

    .line 104
    .line 105
    .line 106
    move-result v3

    .line 107
    invoke-direct {v2, v1, v3}, Laczp;-><init>(II)V

    .line 108
    .line 109
    .line 110
    instance-of v1, v10, Ljava/lang/String;

    .line 111
    .line 112
    iget v3, v2, Laczn;->a:I

    .line 113
    .line 114
    if-eqz v1, :cond_6

    .line 115
    .line 116
    iget v1, v2, Laczn;->b:I

    .line 117
    .line 118
    iget v2, v2, Laczn;->c:I

    .line 119
    .line 120
    if-lez v2, :cond_1

    .line 121
    .line 122
    if-le v3, v1, :cond_2

    .line 123
    .line 124
    :cond_1
    if-gez v2, :cond_c

    .line 125
    .line 126
    if-gt v1, v3, :cond_c

    .line 127
    .line 128
    :cond_2
    move v14, v3

    .line 129
    :goto_0
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 130
    .line 131
    .line 132
    move-result-object v3

    .line 133
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 134
    .line 135
    .line 136
    move-result v4

    .line 137
    if-eqz v4, :cond_3

    .line 138
    .line 139
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 140
    .line 141
    .line 142
    move-result-object v4

    .line 143
    move-object v11, v4

    .line 144
    check-cast v11, Ljava/lang/String;

    .line 145
    .line 146
    move-object v13, v10

    .line 147
    check-cast v13, Ljava/lang/String;

    .line 148
    .line 149
    invoke-virtual {v11}, Ljava/lang/String;->length()I

    .line 150
    .line 151
    .line 152
    move-result v15

    .line 153
    const/16 v16, 0x0

    .line 154
    .line 155
    const/4 v12, 0x0

    .line 156
    invoke-static/range {v11 .. v16}, Lacyo;->X(Ljava/lang/String;ILjava/lang/String;IIZ)Z

    .line 157
    .line 158
    .line 159
    move-result v5

    .line 160
    if-nez v5, :cond_4

    .line 161
    .line 162
    goto :goto_1

    .line 163
    :cond_3
    move-object v4, v7

    .line 164
    :cond_4
    check-cast v4, Ljava/lang/String;

    .line 165
    .line 166
    if-eqz v4, :cond_5

    .line 167
    .line 168
    invoke-static {v14}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 169
    .line 170
    .line 171
    move-result-object v0

    .line 172
    new-instance v2, Lactk;

    .line 173
    .line 174
    invoke-direct {v2, v0, v4}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 175
    .line 176
    .line 177
    goto :goto_4

    .line 178
    :cond_5
    if-eq v14, v1, :cond_c

    .line 179
    .line 180
    add-int/2addr v14, v2

    .line 181
    goto :goto_0

    .line 182
    :cond_6
    iget v1, v2, Laczn;->b:I

    .line 183
    .line 184
    iget v2, v2, Laczn;->c:I

    .line 185
    .line 186
    if-lez v2, :cond_7

    .line 187
    .line 188
    if-le v3, v1, :cond_8

    .line 189
    .line 190
    :cond_7
    if-gez v2, :cond_c

    .line 191
    .line 192
    if-gt v1, v3, :cond_c

    .line 193
    .line 194
    :cond_8
    move v11, v3

    .line 195
    :goto_2
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 196
    .line 197
    .line 198
    move-result-object v3

    .line 199
    :goto_3
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 200
    .line 201
    .line 202
    move-result v4

    .line 203
    if-eqz v4, :cond_9

    .line 204
    .line 205
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 206
    .line 207
    .line 208
    move-result-object v4

    .line 209
    move-object v8, v4

    .line 210
    check-cast v8, Ljava/lang/String;

    .line 211
    .line 212
    invoke-virtual {v8}, Ljava/lang/String;->length()I

    .line 213
    .line 214
    .line 215
    move-result v12

    .line 216
    const/4 v13, 0x0

    .line 217
    const/4 v9, 0x0

    .line 218
    invoke-static/range {v8 .. v13}, Lacyo;->an(Ljava/lang/CharSequence;ILjava/lang/CharSequence;IIZ)Z

    .line 219
    .line 220
    .line 221
    move-result v5

    .line 222
    if-nez v5, :cond_a

    .line 223
    .line 224
    goto :goto_3

    .line 225
    :cond_9
    move-object v4, v7

    .line 226
    :cond_a
    check-cast v4, Ljava/lang/String;

    .line 227
    .line 228
    if-eqz v4, :cond_b

    .line 229
    .line 230
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 231
    .line 232
    .line 233
    move-result-object v0

    .line 234
    new-instance v2, Lactk;

    .line 235
    .line 236
    invoke-direct {v2, v0, v4}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 237
    .line 238
    .line 239
    goto :goto_4

    .line 240
    :cond_b
    if-eq v11, v1, :cond_c

    .line 241
    .line 242
    add-int/2addr v11, v2

    .line 243
    goto :goto_2

    .line 244
    :cond_c
    move-object v2, v7

    .line 245
    :goto_4
    if-eqz v2, :cond_1c

    .line 246
    .line 247
    iget-object v0, v2, Lactk;->b:Ljava/lang/Object;

    .line 248
    .line 249
    check-cast v0, Ljava/lang/String;

    .line 250
    .line 251
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 252
    .line 253
    .line 254
    move-result v0

    .line 255
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 256
    .line 257
    .line 258
    move-result-object v0

    .line 259
    iget-object v1, v2, Lactk;->a:Ljava/lang/Object;

    .line 260
    .line 261
    new-instance v7, Lactk;

    .line 262
    .line 263
    invoke-direct {v7, v1, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 264
    .line 265
    .line 266
    return-object v7

    .line 267
    :pswitch_1
    move-object/from16 v2, p1

    .line 268
    .line 269
    check-cast v2, Lwma;

    .line 270
    .line 271
    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 272
    .line 273
    .line 274
    const-string v3, "value"

    .line 275
    .line 276
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 277
    .line 278
    .line 279
    sget-object v3, Lwly;->a:Lwlp;

    .line 280
    .line 281
    new-instance v3, Lactk;

    .line 282
    .line 283
    invoke-direct {v3, v2, v1}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 284
    .line 285
    .line 286
    invoke-static {v3}, Lzws;->Z(Lactk;)Ljava/util/Map;

    .line 287
    .line 288
    .line 289
    move-result-object v1

    .line 290
    iget-object v0, v0, Lkmx;->a:Ljava/lang/Object;

    .line 291
    .line 292
    check-cast v0, Lwmh;

    .line 293
    .line 294
    iget v2, v0, Lwmh;->d:F

    .line 295
    .line 296
    iget-object v3, v0, Lwmh;->a:Lwjn;

    .line 297
    .line 298
    iget-object v3, v3, Lwjn;->j:Lwjl;

    .line 299
    .line 300
    invoke-static {v1, v2}, Lwly;->a(Ljava/util/Map;F)Ljava/util/Map;

    .line 301
    .line 302
    .line 303
    move-result-object v1

    .line 304
    iget-object v2, v0, Lwmh;->h:Lwln;

    .line 305
    .line 306
    invoke-static {v2, v1}, Lwov;->f(Landroid/graphics/RuntimeShader;Ljava/util/Map;)V

    .line 307
    .line 308
    .line 309
    invoke-virtual {v0}, Lwmh;->invalidateSelf()V

    .line 310
    .line 311
    .line 312
    sget-object v7, Lactx;->a:Lactx;

    .line 313
    .line 314
    return-object v7

    .line 315
    :pswitch_2
    move-object/from16 v2, p1

    .line 316
    .line 317
    check-cast v2, Lwjm;

    .line 318
    .line 319
    check-cast v1, Lwkf;

    .line 320
    .line 321
    const-string v3, "<unused var>"

    .line 322
    .line 323
    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 324
    .line 325
    .line 326
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 327
    .line 328
    .line 329
    iget-object v0, v0, Lkmx;->a:Ljava/lang/Object;

    .line 330
    .line 331
    check-cast v0, Lwmh;

    .line 332
    .line 333
    invoke-virtual {v0}, Lwmh;->i()Z

    .line 334
    .line 335
    .line 336
    move-result v0

    .line 337
    if-eqz v0, :cond_d

    .line 338
    .line 339
    const-string v0, "EnergyShaderDrawable"

    .line 340
    .line 341
    const-string v1, "Updating stating keyframes while animation is running!"

    .line 342
    .line 343
    invoke-static {v0, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 344
    .line 345
    .line 346
    :cond_d
    sget-object v7, Lactx;->a:Lactx;

    .line 347
    .line 348
    return-object v7

    .line 349
    :pswitch_3
    move-object/from16 v2, p1

    .line 350
    .line 351
    check-cast v2, Ljava/lang/String;

    .line 352
    .line 353
    check-cast v1, Lssy;

    .line 354
    .line 355
    iget-object v0, v0, Lkmx;->a:Ljava/lang/Object;

    .line 356
    .line 357
    invoke-interface {v0, v2, v1}, Lsuc;->b(Ljava/lang/String;Lssy;)Lycb;

    .line 358
    .line 359
    .line 360
    move-result-object v7

    .line 361
    return-object v7

    .line 362
    :pswitch_4
    move-object/from16 v2, p1

    .line 363
    .line 364
    check-cast v2, Ljava/lang/String;

    .line 365
    .line 366
    check-cast v1, Lsgo;

    .line 367
    .line 368
    if-eqz v1, :cond_e

    .line 369
    .line 370
    iget-object v0, v0, Lkmx;->a:Ljava/lang/Object;

    .line 371
    .line 372
    check-cast v0, Lsgn;

    .line 373
    .line 374
    iget-object v0, v0, Lsgn;->a:Laawz;

    .line 375
    .line 376
    new-instance v4, Labaa;

    .line 377
    .line 378
    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 379
    .line 380
    check-cast v5, Lsgp;

    .line 381
    .line 382
    iget-object v5, v5, Lsgp;->b:Laayf;

    .line 383
    .line 384
    invoke-static {v5}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 385
    .line 386
    .line 387
    move-result-object v5

    .line 388
    invoke-static {v5}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 389
    .line 390
    .line 391
    move-result-object v5

    .line 392
    const-string v6, "getUsagesMap(...)"

    .line 393
    .line 394
    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 395
    .line 396
    .line 397
    invoke-direct {v4, v5}, Labaa;-><init>(Ljava/util/Map;)V

    .line 398
    .line 399
    .line 400
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 401
    .line 402
    .line 403
    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 404
    .line 405
    .line 406
    invoke-virtual {v0, v2, v1}, Laawz;->aJ(Ljava/lang/String;Lsgo;)V

    .line 407
    .line 408
    .line 409
    :cond_e
    sget-object v7, Lactx;->a:Lactx;

    .line 410
    .line 411
    return-object v7

    .line 412
    :pswitch_5
    move-object/from16 v2, p1

    .line 413
    .line 414
    check-cast v2, Lkvz;

    .line 415
    .line 416
    check-cast v1, Lrmp;

    .line 417
    .line 418
    sget-object v3, Lrnh;->a:Lxhg;

    .line 419
    .line 420
    const-string v3, "superUi"

    .line 421
    .line 422
    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 423
    .line 424
    .line 425
    const-string v3, "activeUi"

    .line 426
    .line 427
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 428
    .line 429
    .line 430
    iget-object v0, v0, Lkmx;->a:Ljava/lang/Object;

    .line 431
    .line 432
    check-cast v0, Ljava/lang/ref/WeakReference;

    .line 433
    .line 434
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 435
    .line 436
    .line 437
    move-result-object v0

    .line 438
    check-cast v0, Lrnh;

    .line 439
    .line 440
    if-eqz v0, :cond_f

    .line 441
    .line 442
    invoke-virtual {v0, v2, v1}, Lrnh;->l(Lkvz;Lrmp;)Z

    .line 443
    .line 444
    .line 445
    move-result v0

    .line 446
    if-eq v0, v5, :cond_10

    .line 447
    .line 448
    :cond_f
    move v5, v6

    .line 449
    :cond_10
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 450
    .line 451
    .line 452
    move-result-object v7

    .line 453
    return-object v7

    .line 454
    :pswitch_6
    move-object/from16 v2, p1

    .line 455
    .line 456
    check-cast v2, Lmqm;

    .line 457
    .line 458
    check-cast v1, Lmqm;

    .line 459
    .line 460
    invoke-static {v1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 461
    .line 462
    .line 463
    iget-object v0, v0, Lkmx;->a:Ljava/lang/Object;

    .line 464
    .line 465
    check-cast v0, Lmqm;

    .line 466
    .line 467
    invoke-static {v1, v0}, Lppj;->n(Lmqm;Lmqm;)Lmqm;

    .line 468
    .line 469
    .line 470
    move-result-object v7

    .line 471
    return-object v7

    .line 472
    :pswitch_7
    move-object/from16 v2, p1

    .line 473
    .line 474
    check-cast v2, Lmqm;

    .line 475
    .line 476
    check-cast v1, Lmqm;

    .line 477
    .line 478
    invoke-static {v1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 479
    .line 480
    .line 481
    iget-object v0, v0, Lkmx;->a:Ljava/lang/Object;

    .line 482
    .line 483
    check-cast v0, Lmqm;

    .line 484
    .line 485
    invoke-static {v1, v0}, Lppj;->n(Lmqm;Lmqm;)Lmqm;

    .line 486
    .line 487
    .line 488
    move-result-object v7

    .line 489
    return-object v7

    .line 490
    :pswitch_8
    move-object/from16 v2, p1

    .line 491
    .line 492
    check-cast v2, Lmqm;

    .line 493
    .line 494
    check-cast v1, Lmqm;

    .line 495
    .line 496
    invoke-static {v1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 497
    .line 498
    .line 499
    iget-object v0, v0, Lkmx;->a:Ljava/lang/Object;

    .line 500
    .line 501
    check-cast v0, Lmqm;

    .line 502
    .line 503
    invoke-static {v1, v0}, Lppj;->n(Lmqm;Lmqm;)Lmqm;

    .line 504
    .line 505
    .line 506
    move-result-object v7

    .line 507
    return-object v7

    .line 508
    :pswitch_9
    move-object/from16 v2, p1

    .line 509
    .line 510
    check-cast v2, Lmqm;

    .line 511
    .line 512
    check-cast v1, Lmqm;

    .line 513
    .line 514
    invoke-static {v1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 515
    .line 516
    .line 517
    iget-object v0, v0, Lkmx;->a:Ljava/lang/Object;

    .line 518
    .line 519
    check-cast v0, Lmqm;

    .line 520
    .line 521
    invoke-static {v1, v0}, Lppj;->n(Lmqm;Lmqm;)Lmqm;

    .line 522
    .line 523
    .line 524
    move-result-object v7

    .line 525
    return-object v7

    .line 526
    :pswitch_a
    move-object/from16 v2, p1

    .line 527
    .line 528
    check-cast v2, Lwlk;

    .line 529
    .line 530
    check-cast v1, Ljava/lang/Long;

    .line 531
    .line 532
    const-string v3, "uniform"

    .line 533
    .line 534
    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 535
    .line 536
    .line 537
    const-string v3, "color"

    .line 538
    .line 539
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 540
    .line 541
    .line 542
    new-instance v3, Lylb;

    .line 543
    .line 544
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 545
    .line 546
    .line 547
    move-result-wide v4

    .line 548
    const/16 v1, 0x20

    .line 549
    .line 550
    shl-long/2addr v4, v1

    .line 551
    new-instance v1, Lbbv;

    .line 552
    .line 553
    invoke-direct {v1, v4, v5}, Lbbv;-><init>(J)V

    .line 554
    .line 555
    .line 556
    invoke-direct {v3, v2, v1}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 557
    .line 558
    .line 559
    iget-object v0, v0, Lkmx;->a:Ljava/lang/Object;

    .line 560
    .line 561
    check-cast v0, Lowb;

    .line 562
    .line 563
    invoke-virtual {v0, v3}, Lowb;->f(Lylb;)V

    .line 564
    .line 565
    .line 566
    sget-object v7, Lactx;->a:Lactx;

    .line 567
    .line 568
    return-object v7

    .line 569
    :pswitch_b
    move-object/from16 v2, p1

    .line 570
    .line 571
    check-cast v2, Ltqv;

    .line 572
    .line 573
    check-cast v1, Ljava/lang/Integer;

    .line 574
    .line 575
    sget-object v1, Lhwb;->a:Lxhg;

    .line 576
    .line 577
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 578
    .line 579
    .line 580
    move-result-object v3

    .line 581
    check-cast v3, Lxhd;

    .line 582
    .line 583
    const/16 v4, 0x199

    .line 584
    .line 585
    const-string v5, "com/google/android/apps/inputmethod/libs/jarvis/consent/JarvisConsentToggleController"

    .line 586
    .line 587
    const-string v8, "onRemoteSurfaceViewReceived"

    .line 588
    .line 589
    const-string v9, "JarvisConsentToggleController.java"

    .line 590
    .line 591
    invoke-interface {v3, v5, v8, v4, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 592
    .line 593
    .line 594
    move-result-object v3

    .line 595
    check-cast v3, Lxhd;

    .line 596
    .line 597
    const-string v4, "Remote surface view received for consent toggle"

    .line 598
    .line 599
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 600
    .line 601
    .line 602
    iget-object v0, v0, Lkmx;->a:Ljava/lang/Object;

    .line 603
    .line 604
    check-cast v0, Lhwb;

    .line 605
    .line 606
    iget-object v3, v0, Lhwb;->d:Ljava/util/concurrent/ScheduledFuture;

    .line 607
    .line 608
    if-eqz v3, :cond_11

    .line 609
    .line 610
    invoke-interface {v3, v6}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 611
    .line 612
    .line 613
    :cond_11
    iget-object v3, v0, Lhwb;->g:Landroid/widget/FrameLayout;

    .line 614
    .line 615
    if-eqz v3, :cond_15

    .line 616
    .line 617
    invoke-virtual {v3}, Landroid/widget/FrameLayout;->isAttachedToWindow()Z

    .line 618
    .line 619
    .line 620
    move-result v4

    .line 621
    if-eqz v4, :cond_15

    .line 622
    .line 623
    invoke-virtual {v2}, Ltqv;->getParent()Landroid/view/ViewParent;

    .line 624
    .line 625
    .line 626
    move-result-object v1

    .line 627
    if-nez v1, :cond_13

    .line 628
    .line 629
    invoke-virtual {v3}, Landroid/widget/FrameLayout;->getHeight()I

    .line 630
    .line 631
    .line 632
    move-result v1

    .line 633
    if-lez v1, :cond_12

    .line 634
    .line 635
    invoke-virtual {v3, v1}, Landroid/widget/FrameLayout;->setMinimumHeight(I)V

    .line 636
    .line 637
    .line 638
    invoke-virtual {v3}, Landroid/widget/FrameLayout;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 639
    .line 640
    .line 641
    move-result-object v4

    .line 642
    if-eqz v4, :cond_12

    .line 643
    .line 644
    iget v5, v4, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 645
    .line 646
    const/4 v7, -0x2

    .line 647
    if-ne v5, v7, :cond_12

    .line 648
    .line 649
    iput v1, v4, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 650
    .line 651
    invoke-virtual {v3, v4}, Landroid/widget/FrameLayout;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 652
    .line 653
    .line 654
    :cond_12
    new-instance v1, Landroid/widget/FrameLayout$LayoutParams;

    .line 655
    .line 656
    const/4 v4, -0x1

    .line 657
    invoke-direct {v1, v4, v4}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V

    .line 658
    .line 659
    .line 660
    invoke-virtual {v3, v2, v1}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 661
    .line 662
    .line 663
    :cond_13
    new-instance v1, Lhug;

    .line 664
    .line 665
    const/16 v4, 0x9

    .line 666
    .line 667
    invoke-direct {v1, v3, v4}, Lhug;-><init>(Ljava/lang/Object;I)V

    .line 668
    .line 669
    .line 670
    iput-object v1, v2, Ltqv;->j:Ljava/lang/Runnable;

    .line 671
    .line 672
    iget-object v1, v0, Lhwb;->f:Landroid/view/View;

    .line 673
    .line 674
    if-eqz v1, :cond_14

    .line 675
    .line 676
    invoke-virtual {v0, v6}, Lhwb;->f(I)V

    .line 677
    .line 678
    .line 679
    :cond_14
    sget-object v7, Lactx;->a:Lactx;

    .line 680
    .line 681
    goto :goto_7

    .line 682
    :cond_15
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 683
    .line 684
    .line 685
    move-result-object v0

    .line 686
    check-cast v0, Lxhd;

    .line 687
    .line 688
    const/16 v1, 0x19f

    .line 689
    .line 690
    invoke-interface {v0, v5, v8, v1, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 691
    .line 692
    .line 693
    move-result-object v0

    .line 694
    check-cast v0, Lxhd;

    .line 695
    .line 696
    const-string v1, "Consent toggle container is null or detached; releasing remote surface view holder."

    .line 697
    .line 698
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 699
    .line 700
    .line 701
    invoke-virtual {v2, v7}, Ltqv;->e(Lacxh;)V

    .line 702
    .line 703
    .line 704
    sget-object v7, Lactx;->a:Lactx;

    .line 705
    .line 706
    goto :goto_7

    .line 707
    :pswitch_c
    move-object/from16 v2, p1

    .line 708
    .line 709
    check-cast v2, Ljava/lang/Boolean;

    .line 710
    .line 711
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 712
    .line 713
    .line 714
    move-result v2

    .line 715
    check-cast v1, Ljava/lang/Boolean;

    .line 716
    .line 717
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 718
    .line 719
    .line 720
    iget-object v0, v0, Lkmx;->a:Ljava/lang/Object;

    .line 721
    .line 722
    check-cast v0, Lkng;

    .line 723
    .line 724
    iput-boolean v2, v0, Lkng;->r:Z

    .line 725
    .line 726
    if-eqz v2, :cond_16

    .line 727
    .line 728
    invoke-virtual {v0}, Lkng;->e()V

    .line 729
    .line 730
    .line 731
    sget-object v1, Lkna;->a:Lkna;

    .line 732
    .line 733
    iput-object v1, v0, Lkng;->t:Lktq;

    .line 734
    .line 735
    :cond_16
    sget-object v7, Lactx;->a:Lactx;

    .line 736
    .line 737
    goto :goto_7

    .line 738
    :cond_17
    check-cast v0, Ladds;

    .line 739
    .line 740
    const-string v3, "null cannot be cast to non-null type kotlinx.coroutines.Job"

    .line 741
    .line 742
    invoke-static {v1, v3}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 743
    .line 744
    .line 745
    check-cast v1, Ladds;

    .line 746
    .line 747
    :goto_5
    if-eqz v1, :cond_19

    .line 748
    .line 749
    if-eq v1, v0, :cond_18

    .line 750
    .line 751
    instance-of v3, v1, Ladmb;

    .line 752
    .line 753
    if-eqz v3, :cond_18

    .line 754
    .line 755
    check-cast v1, Ladmb;

    .line 756
    .line 757
    invoke-virtual {v1}, Ladef;->s()Ladds;

    .line 758
    .line 759
    .line 760
    move-result-object v1

    .line 761
    goto :goto_5

    .line 762
    :cond_18
    move-object v7, v1

    .line 763
    :cond_19
    if-ne v7, v0, :cond_1d

    .line 764
    .line 765
    if-eqz v0, :cond_1b

    .line 766
    .line 767
    :cond_1a
    add-int/lit8 v2, v2, 0x1

    .line 768
    .line 769
    :cond_1b
    :goto_6
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 770
    .line 771
    .line 772
    move-result-object v7

    .line 773
    :cond_1c
    :goto_7
    return-object v7

    .line 774
    :cond_1d
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 775
    .line 776
    const-string v2, "Flow invariant is violated:\n\t\tEmission from another coroutine is detected.\n\t\tChild of "

    .line 777
    .line 778
    const-string v3, ", expected child of "

    .line 779
    .line 780
    const-string v4, ".\n\t\tFlowCollector is not thread-safe and concurrent emissions are prohibited.\n\t\tTo mitigate this restriction please use \'channelFlow\' builder instead of \'flow\'"

    .line 781
    .line 782
    invoke-static {v0, v7, v2, v3, v4}, La;->cg(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 783
    .line 784
    .line 785
    move-result-object v0

    .line 786
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 787
    .line 788
    .line 789
    throw v1

    .line 790
    nop

    .line 791
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
