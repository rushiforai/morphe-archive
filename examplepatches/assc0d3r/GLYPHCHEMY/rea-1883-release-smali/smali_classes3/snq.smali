.class public final synthetic Lsnq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lsnq;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v0, v0, Lsnq;->$cid:I

    .line 4
    .line 5
    const/high16 v1, 0x3f800000    # 1.0f

    .line 6
    .line 7
    const-string v2, "$this$copy"

    .line 8
    .line 9
    const-string v3, "it"

    .line 10
    .line 11
    const/4 v4, 0x0

    .line 12
    packed-switch v0, :pswitch_data_0

    .line 13
    .line 14
    .line 15
    move-object/from16 v0, p1

    .line 16
    .line 17
    check-cast v0, Lwky;

    .line 18
    .line 19
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0}, Lwky;->a()Lwjj;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    new-instance v2, Lwkp;

    .line 27
    .line 28
    const/16 v3, 0xd

    .line 29
    .line 30
    invoke-direct {v2, v3}, Lwkp;-><init>(I)V

    .line 31
    .line 32
    .line 33
    invoke-static {v1, v2}, Lswn;->q(Lwjj;Lacxs;)Lwjj;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    iput-object v1, v0, Lwky;->f:Lwjj;

    .line 38
    .line 39
    invoke-virtual {v0}, Lwky;->f()Lwkb;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    new-instance v2, Lwkp;

    .line 44
    .line 45
    const/16 v3, 0xe

    .line 46
    .line 47
    invoke-direct {v2, v3}, Lwkp;-><init>(I)V

    .line 48
    .line 49
    .line 50
    invoke-static {v1, v2}, Lswn;->D(Lwkb;Lacxs;)Lwkb;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    iput-object v1, v0, Lwky;->h:Lwkb;

    .line 55
    .line 56
    invoke-virtual {v0}, Lwky;->b()Lwjl;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    new-instance v2, Lwkp;

    .line 61
    .line 62
    const/16 v3, 0xf

    .line 63
    .line 64
    invoke-direct {v2, v3}, Lwkp;-><init>(I)V

    .line 65
    .line 66
    .line 67
    invoke-static {v1, v2}, Lswn;->r(Lwjl;Lacxs;)Lwjl;

    .line 68
    .line 69
    .line 70
    move-result-object v1

    .line 71
    iput-object v1, v0, Lwky;->j:Lwjl;

    .line 72
    .line 73
    invoke-virtual {v0}, Lwky;->g()Lwkd;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    new-instance v2, Lwkp;

    .line 78
    .line 79
    const/16 v3, 0x10

    .line 80
    .line 81
    invoke-direct {v2, v3}, Lwkp;-><init>(I)V

    .line 82
    .line 83
    .line 84
    invoke-static {v1, v2}, Lswn;->E(Lwkd;Lacxs;)Lwkd;

    .line 85
    .line 86
    .line 87
    move-result-object v1

    .line 88
    iput-object v1, v0, Lwky;->e:Lwkd;

    .line 89
    .line 90
    sget-object v0, Lactx;->a:Lactx;

    .line 91
    .line 92
    return-object v0

    .line 93
    :pswitch_0
    move-object/from16 v0, p1

    .line 94
    .line 95
    check-cast v0, Lwkl;

    .line 96
    .line 97
    invoke-static {v0}, Lwkm;->e(Lwkl;)Lactx;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    return-object v0

    .line 102
    :pswitch_1
    move-object/from16 v0, p1

    .line 103
    .line 104
    check-cast v0, Lwkm;

    .line 105
    .line 106
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    iput v1, v0, Lwkm;->j:F

    .line 110
    .line 111
    sget-object v0, Lactx;->a:Lactx;

    .line 112
    .line 113
    return-object v0

    .line 114
    :pswitch_2
    move-object/from16 v0, p1

    .line 115
    .line 116
    check-cast v0, Lwlh;

    .line 117
    .line 118
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 119
    .line 120
    .line 121
    iput v1, v0, Lwlh;->a:F

    .line 122
    .line 123
    const/high16 v1, 0x40b00000    # 5.5f

    .line 124
    .line 125
    iput v1, v0, Lwlh;->f:F

    .line 126
    .line 127
    sget-object v0, Lactx;->a:Lactx;

    .line 128
    .line 129
    return-object v0

    .line 130
    :pswitch_3
    move-object/from16 v0, p1

    .line 131
    .line 132
    check-cast v0, Lwkv;

    .line 133
    .line 134
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 135
    .line 136
    .line 137
    iput v1, v0, Lwkv;->a:F

    .line 138
    .line 139
    sget-object v0, Lactx;->a:Lactx;

    .line 140
    .line 141
    return-object v0

    .line 142
    :pswitch_4
    move-object/from16 v0, p1

    .line 143
    .line 144
    check-cast v0, Lwkl;

    .line 145
    .line 146
    const-string v1, "$this$transition"

    .line 147
    .line 148
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 149
    .line 150
    .line 151
    const-wide/16 v1, 0x1a90

    .line 152
    .line 153
    iput-wide v1, v0, Lwkj;->b:J

    .line 154
    .line 155
    const-wide/16 v1, 0x4b0

    .line 156
    .line 157
    iput-wide v1, v0, Lwkj;->a:J

    .line 158
    .line 159
    sget-object v0, Lactx;->a:Lactx;

    .line 160
    .line 161
    return-object v0

    .line 162
    :pswitch_5
    move-object/from16 v0, p1

    .line 163
    .line 164
    check-cast v0, Ljava/lang/Float;

    .line 165
    .line 166
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 167
    .line 168
    .line 169
    sget v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->h:I

    .line 170
    .line 171
    sget-object v0, Lactx;->a:Lactx;

    .line 172
    .line 173
    return-object v0

    .line 174
    :pswitch_6
    move-object/from16 v0, p1

    .line 175
    .line 176
    check-cast v0, Ljava/lang/Float;

    .line 177
    .line 178
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 179
    .line 180
    .line 181
    sget v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->h:I

    .line 182
    .line 183
    sget-object v0, Lactx;->a:Lactx;

    .line 184
    .line 185
    return-object v0

    .line 186
    :pswitch_7
    move-object/from16 v0, p1

    .line 187
    .line 188
    check-cast v0, Ljava/lang/Float;

    .line 189
    .line 190
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 191
    .line 192
    .line 193
    sget v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->h:I

    .line 194
    .line 195
    sget-object v0, Lactx;->a:Lactx;

    .line 196
    .line 197
    return-object v0

    .line 198
    :pswitch_8
    move-object/from16 v0, p1

    .line 199
    .line 200
    check-cast v0, Ljava/lang/Boolean;

    .line 201
    .line 202
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 203
    .line 204
    .line 205
    sget v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->h:I

    .line 206
    .line 207
    sget-object v0, Lactx;->a:Lactx;

    .line 208
    .line 209
    return-object v0

    .line 210
    :pswitch_9
    move-object/from16 v0, p1

    .line 211
    .line 212
    check-cast v0, Ljava/lang/Float;

    .line 213
    .line 214
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 215
    .line 216
    .line 217
    move-result v0

    .line 218
    sget v2, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->h:I

    .line 219
    .line 220
    const/4 v2, 0x0

    .line 221
    cmpl-float v2, v0, v2

    .line 222
    .line 223
    const-string v3, "Check failed."

    .line 224
    .line 225
    if-ltz v2, :cond_1

    .line 226
    .line 227
    cmpg-float v0, v0, v1

    .line 228
    .line 229
    if-gtz v0, :cond_0

    .line 230
    .line 231
    sget-object v0, Lactx;->a:Lactx;

    .line 232
    .line 233
    return-object v0

    .line 234
    :cond_0
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 235
    .line 236
    invoke-direct {v0, v3}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 237
    .line 238
    .line 239
    throw v0

    .line 240
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 241
    .line 242
    invoke-direct {v0, v3}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 243
    .line 244
    .line 245
    throw v0

    .line 246
    :pswitch_a
    move-object/from16 v0, p1

    .line 247
    .line 248
    check-cast v0, Ljava/lang/Float;

    .line 249
    .line 250
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 251
    .line 252
    .line 253
    sget v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->h:I

    .line 254
    .line 255
    sget-object v0, Lactx;->a:Lactx;

    .line 256
    .line 257
    return-object v0

    .line 258
    :pswitch_b
    move-object/from16 v0, p1

    .line 259
    .line 260
    check-cast v0, Ljava/lang/Float;

    .line 261
    .line 262
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 263
    .line 264
    .line 265
    sget v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->h:I

    .line 266
    .line 267
    sget-object v0, Lactx;->a:Lactx;

    .line 268
    .line 269
    return-object v0

    .line 270
    :pswitch_c
    move-object/from16 v0, p1

    .line 271
    .line 272
    check-cast v0, Landroid/view/View;

    .line 273
    .line 274
    invoke-static {v0, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 275
    .line 276
    .line 277
    return-object v0

    .line 278
    :pswitch_d
    move-object/from16 v0, p1

    .line 279
    .line 280
    check-cast v0, Labin;

    .line 281
    .line 282
    invoke-static {v0, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 283
    .line 284
    .line 285
    iget-object v0, v0, Labin;->c:Ljava/lang/String;

    .line 286
    .line 287
    const-string v1, "getText(...)"

    .line 288
    .line 289
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 290
    .line 291
    .line 292
    return-object v0

    .line 293
    :pswitch_e
    move-object/from16 v0, p1

    .line 294
    .line 295
    check-cast v0, Labib;

    .line 296
    .line 297
    iget-object v0, v0, Labib;->h:Laaxu;

    .line 298
    .line 299
    const-string v1, "getAnnotatedSubspansList(...)"

    .line 300
    .line 301
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 302
    .line 303
    .line 304
    instance-of v1, v0, Ljava/util/Collection;

    .line 305
    .line 306
    const/4 v2, 0x1

    .line 307
    if-eqz v1, :cond_2

    .line 308
    .line 309
    invoke-interface {v0}, Ljava/util/Collection;->isEmpty()Z

    .line 310
    .line 311
    .line 312
    move-result v1

    .line 313
    if-nez v1, :cond_4

    .line 314
    .line 315
    :cond_2
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 316
    .line 317
    .line 318
    move-result-object v0

    .line 319
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 320
    .line 321
    .line 322
    move-result v1

    .line 323
    if-eqz v1, :cond_4

    .line 324
    .line 325
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 326
    .line 327
    .line 328
    move-result-object v1

    .line 329
    check-cast v1, Labhz;

    .line 330
    .line 331
    iget v1, v1, Labhz;->e:I

    .line 332
    .line 333
    invoke-static {v1}, Labhy;->b(I)Labhy;

    .line 334
    .line 335
    .line 336
    move-result-object v1

    .line 337
    if-nez v1, :cond_3

    .line 338
    .line 339
    sget-object v1, Labhy;->a:Labhy;

    .line 340
    .line 341
    :cond_3
    sget-object v3, Labhy;->c:Labhy;

    .line 342
    .line 343
    if-eq v1, v3, :cond_5

    .line 344
    .line 345
    goto :goto_0

    .line 346
    :cond_4
    move v4, v2

    .line 347
    :cond_5
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 348
    .line 349
    .line 350
    move-result-object v0

    .line 351
    return-object v0

    .line 352
    :pswitch_f
    move-object/from16 v5, p1

    .line 353
    .line 354
    check-cast v5, Ltaq;

    .line 355
    .line 356
    invoke-static {v5, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 357
    .line 358
    .line 359
    iget-object v0, v5, Ltaq;->d:Ltao;

    .line 360
    .line 361
    const/4 v1, 0x7

    .line 362
    invoke-static {v0, v4, v4, v1}, Ltao;->a(Ltao;ZZI)Ltao;

    .line 363
    .line 364
    .line 365
    move-result-object v9

    .line 366
    const/16 v19, 0x0

    .line 367
    .line 368
    const/16 v20, 0x3ff7

    .line 369
    .line 370
    const/4 v6, 0x0

    .line 371
    const/4 v7, 0x0

    .line 372
    const/4 v8, 0x0

    .line 373
    const/4 v10, 0x0

    .line 374
    const/4 v11, 0x0

    .line 375
    const/4 v12, 0x0

    .line 376
    const/4 v13, 0x0

    .line 377
    const/4 v14, 0x0

    .line 378
    const/4 v15, 0x0

    .line 379
    const/16 v16, 0x0

    .line 380
    .line 381
    const/16 v17, 0x0

    .line 382
    .line 383
    const/16 v18, 0x0

    .line 384
    .line 385
    invoke-static/range {v5 .. v20}, Ltaq;->f(Ltaq;Ltjn;Lycb;ZLtao;Lkyp;ILkxw;ZLtan;Lwyx;ZLkyi;Lj$/util/Optional;ZI)Ltaq;

    .line 386
    .line 387
    .line 388
    move-result-object v0

    .line 389
    goto :goto_1

    .line 390
    :pswitch_10
    move-object/from16 v5, p1

    .line 391
    .line 392
    check-cast v5, Ltaq;

    .line 393
    .line 394
    invoke-static {v5, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 395
    .line 396
    .line 397
    new-instance v9, Ltao;

    .line 398
    .line 399
    invoke-direct {v9, v4, v4, v4, v4}, Ltao;-><init>(ZZZZ)V

    .line 400
    .line 401
    .line 402
    iget-object v10, v5, Ltaq;->i:Ltan;

    .line 403
    .line 404
    const/4 v14, 0x0

    .line 405
    const/16 v15, 0x9

    .line 406
    .line 407
    const/4 v11, 0x0

    .line 408
    const/4 v12, 0x0

    .line 409
    const/4 v13, 0x1

    .line 410
    invoke-static/range {v10 .. v15}, Ltan;->a(Ltan;ZZZLtar;I)Ltan;

    .line 411
    .line 412
    .line 413
    move-result-object v14

    .line 414
    const/16 v19, 0x0

    .line 415
    .line 416
    const/16 v20, 0x3e73

    .line 417
    .line 418
    const/4 v6, 0x0

    .line 419
    const/4 v7, 0x0

    .line 420
    const/4 v8, 0x0

    .line 421
    const/4 v10, 0x0

    .line 422
    const/4 v12, 0x0

    .line 423
    const/4 v15, 0x0

    .line 424
    const/16 v16, 0x0

    .line 425
    .line 426
    const/16 v17, 0x0

    .line 427
    .line 428
    const/16 v18, 0x0

    .line 429
    .line 430
    invoke-static/range {v5 .. v20}, Ltaq;->f(Ltaq;Ltjn;Lycb;ZLtao;Lkyp;ILkxw;ZLtan;Lwyx;ZLkyi;Lj$/util/Optional;ZI)Ltaq;

    .line 431
    .line 432
    .line 433
    move-result-object v0

    .line 434
    goto :goto_1

    .line 435
    :pswitch_11
    move-object/from16 v4, p1

    .line 436
    .line 437
    check-cast v4, Ltaq;

    .line 438
    .line 439
    invoke-static {v4, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 440
    .line 441
    .line 442
    const/16 v18, 0x1

    .line 443
    .line 444
    const/16 v19, 0x1fff

    .line 445
    .line 446
    const/4 v5, 0x0

    .line 447
    const/4 v6, 0x0

    .line 448
    const/4 v7, 0x0

    .line 449
    const/4 v8, 0x0

    .line 450
    const/4 v9, 0x0

    .line 451
    const/4 v10, 0x0

    .line 452
    const/4 v11, 0x0

    .line 453
    const/4 v12, 0x0

    .line 454
    const/4 v13, 0x0

    .line 455
    const/4 v14, 0x0

    .line 456
    const/4 v15, 0x0

    .line 457
    const/16 v16, 0x0

    .line 458
    .line 459
    const/16 v17, 0x0

    .line 460
    .line 461
    invoke-static/range {v4 .. v19}, Ltaq;->f(Ltaq;Ltjn;Lycb;ZLtao;Lkyp;ILkxw;ZLtan;Lwyx;ZLkyi;Lj$/util/Optional;ZI)Ltaq;

    .line 462
    .line 463
    .line 464
    move-result-object v0

    .line 465
    goto :goto_1

    .line 466
    :pswitch_12
    move-object/from16 v0, p1

    .line 467
    .line 468
    check-cast v0, Landroid/graphics/Bitmap;

    .line 469
    .line 470
    invoke-static {v0, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 471
    .line 472
    .line 473
    sget-object v0, Lactx;->a:Lactx;

    .line 474
    .line 475
    goto :goto_1

    .line 476
    :pswitch_13
    move-object/from16 v0, p1

    .line 477
    .line 478
    check-cast v0, Lacsc;

    .line 479
    .line 480
    const-string v1, "delegate"

    .line 481
    .line 482
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 483
    .line 484
    .line 485
    invoke-interface {v0}, Lacsc;->a()V

    .line 486
    .line 487
    .line 488
    sget-object v0, Lactx;->a:Lactx;

    .line 489
    .line 490
    :goto_1
    return-object v0

    .line 491
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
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
