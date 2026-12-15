.class public final synthetic Lssk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Lssm;

.field public final synthetic b:Letu;

.field public final synthetic c:Lwyx;

.field public final synthetic d:Ljava/lang/String;

.field public final synthetic e:I

.field public final synthetic f:I


# direct methods
.method public synthetic constructor <init>(Lssm;Letu;IILwyx;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lssk;->a:Lssm;

    .line 5
    .line 6
    iput-object p2, p0, Lssk;->b:Letu;

    .line 7
    .line 8
    iput p3, p0, Lssk;->f:I

    .line 9
    .line 10
    iput p4, p0, Lssk;->e:I

    .line 11
    .line 12
    iput-object p5, p0, Lssk;->c:Lwyx;

    .line 13
    .line 14
    iput-object p6, p0, Lssk;->d:Ljava/lang/String;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    check-cast v1, Lsso;

    .line 6
    .line 7
    new-instance v2, Lssj;

    .line 8
    .line 9
    iget-object v3, v0, Lssk;->c:Lwyx;

    .line 10
    .line 11
    iget-object v4, v0, Lssk;->d:Ljava/lang/String;

    .line 12
    .line 13
    const/4 v5, 0x0

    .line 14
    invoke-direct {v2, v3, v4, v5}, Lssj;-><init>(Ljava/lang/Object;Ljava/lang/String;I)V

    .line 15
    .line 16
    .line 17
    iget-object v3, v0, Lssk;->a:Lssm;

    .line 18
    .line 19
    iget-object v4, v3, Lssm;->d:Letd;

    .line 20
    .line 21
    iget-object v4, v4, Letd;->c:Lesx;

    .line 22
    .line 23
    if-nez v4, :cond_0

    .line 24
    .line 25
    sget-object v4, Lesx;->a:Lesx;

    .line 26
    .line 27
    :cond_0
    iget v6, v0, Lssk;->f:I

    .line 28
    .line 29
    const/4 v7, 0x3

    .line 30
    const/4 v8, 0x1

    .line 31
    if-eq v6, v7, :cond_1

    .line 32
    .line 33
    move v9, v8

    .line 34
    goto :goto_0

    .line 35
    :cond_1
    move v9, v5

    .line 36
    :goto_0
    iget-boolean v10, v3, Lssm;->j:Z

    .line 37
    .line 38
    if-eqz v10, :cond_3

    .line 39
    .line 40
    if-eqz v9, :cond_2

    .line 41
    .line 42
    iget-boolean v10, v4, Lesx;->t:Z

    .line 43
    .line 44
    if-eqz v10, :cond_2

    .line 45
    .line 46
    move v10, v8

    .line 47
    goto :goto_1

    .line 48
    :cond_2
    move v10, v5

    .line 49
    goto :goto_1

    .line 50
    :cond_3
    move v10, v9

    .line 51
    :goto_1
    iget v11, v0, Lssk;->e:I

    .line 52
    .line 53
    const/4 v12, 0x2

    .line 54
    if-eq v11, v12, :cond_4

    .line 55
    .line 56
    move v13, v5

    .line 57
    goto :goto_2

    .line 58
    :cond_4
    move v13, v8

    .line 59
    :goto_2
    iget-object v0, v0, Lssk;->b:Letu;

    .line 60
    .line 61
    iget v14, v4, Lesx;->g:I

    .line 62
    .line 63
    const/4 v15, 0x6

    .line 64
    if-eq v6, v15, :cond_5

    .line 65
    .line 66
    move v6, v5

    .line 67
    goto :goto_3

    .line 68
    :cond_5
    move v6, v8

    .line 69
    :goto_3
    xor-int/2addr v6, v8

    .line 70
    sget-object v15, Letr;->a:Letr;

    .line 71
    .line 72
    invoke-virtual {v15}, Laaxe;->n()Laawz;

    .line 73
    .line 74
    .line 75
    move-result-object v15

    .line 76
    move/from16 p1, v12

    .line 77
    .line 78
    sget-object v12, Lssm;->b:Letr;

    .line 79
    .line 80
    iget-boolean v8, v12, Letr;->e:Z

    .line 81
    .line 82
    invoke-virtual {v15}, Laawz;->O()V

    .line 83
    .line 84
    .line 85
    iget-object v5, v15, Laawz;->b:Laaxe;

    .line 86
    .line 87
    check-cast v5, Letr;

    .line 88
    .line 89
    iput-boolean v8, v5, Letr;->e:Z

    .line 90
    .line 91
    iget v5, v12, Letr;->k:I

    .line 92
    .line 93
    invoke-virtual {v15}, Laawz;->O()V

    .line 94
    .line 95
    .line 96
    iget-object v8, v15, Laawz;->b:Laaxe;

    .line 97
    .line 98
    check-cast v8, Letr;

    .line 99
    .line 100
    iput v5, v8, Letr;->k:I

    .line 101
    .line 102
    invoke-virtual {v15}, Laawz;->O()V

    .line 103
    .line 104
    .line 105
    iget-object v5, v15, Laawz;->b:Laaxe;

    .line 106
    .line 107
    check-cast v5, Letr;

    .line 108
    .line 109
    iput-boolean v6, v5, Letr;->h:Z

    .line 110
    .line 111
    invoke-virtual {v15}, Laawz;->O()V

    .line 112
    .line 113
    .line 114
    iget-object v5, v15, Laawz;->b:Laaxe;

    .line 115
    .line 116
    check-cast v5, Letr;

    .line 117
    .line 118
    iput-boolean v13, v5, Letr;->i:Z

    .line 119
    .line 120
    invoke-virtual {v15}, Laawz;->O()V

    .line 121
    .line 122
    .line 123
    iget-object v5, v15, Laawz;->b:Laaxe;

    .line 124
    .line 125
    check-cast v5, Letr;

    .line 126
    .line 127
    iput v7, v5, Letr;->l:I

    .line 128
    .line 129
    iget-object v5, v0, Letu;->h:Ljava/lang/String;

    .line 130
    .line 131
    invoke-static {v5}, Lvki;->aR(Ljava/lang/String;)Ljava/lang/String;

    .line 132
    .line 133
    .line 134
    move-result-object v5

    .line 135
    const-string v6, "zh-TW"

    .line 136
    .line 137
    invoke-virtual {v5, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 138
    .line 139
    .line 140
    move-result v5

    .line 141
    if-eqz v5, :cond_6

    .line 142
    .line 143
    iget v5, v4, Lesx;->b:I

    .line 144
    .line 145
    and-int/lit8 v5, v5, 0x2

    .line 146
    .line 147
    if-eqz v5, :cond_6

    .line 148
    .line 149
    iget-boolean v5, v4, Lesx;->F:Z

    .line 150
    .line 151
    if-nez v5, :cond_6

    .line 152
    .line 153
    const/4 v5, 0x1

    .line 154
    goto :goto_4

    .line 155
    :cond_6
    const/4 v5, 0x0

    .line 156
    :goto_4
    invoke-virtual {v15}, Laawz;->O()V

    .line 157
    .line 158
    .line 159
    iget-object v6, v15, Laawz;->b:Laaxe;

    .line 160
    .line 161
    check-cast v6, Letr;

    .line 162
    .line 163
    iput-boolean v5, v6, Letr;->m:Z

    .line 164
    .line 165
    invoke-virtual {v15}, Laawz;->O()V

    .line 166
    .line 167
    .line 168
    iget-object v5, v15, Laawz;->b:Laaxe;

    .line 169
    .line 170
    check-cast v5, Letr;

    .line 171
    .line 172
    const/4 v6, 0x0

    .line 173
    iput-boolean v6, v5, Letr;->n:Z

    .line 174
    .line 175
    iget-boolean v5, v3, Lssm;->h:Z

    .line 176
    .line 177
    invoke-virtual {v15}, Laawz;->O()V

    .line 178
    .line 179
    .line 180
    iget-object v7, v15, Laawz;->b:Laaxe;

    .line 181
    .line 182
    check-cast v7, Letr;

    .line 183
    .line 184
    iput-boolean v5, v7, Letr;->o:Z

    .line 185
    .line 186
    iget-boolean v3, v3, Lssm;->i:Z

    .line 187
    .line 188
    invoke-virtual {v15}, Laawz;->O()V

    .line 189
    .line 190
    .line 191
    iget-object v5, v15, Laawz;->b:Laaxe;

    .line 192
    .line 193
    check-cast v5, Letr;

    .line 194
    .line 195
    iput-boolean v3, v5, Letr;->p:Z

    .line 196
    .line 197
    invoke-static {v14}, Lvki;->ba(I)Z

    .line 198
    .line 199
    .line 200
    move-result v3

    .line 201
    if-eqz v3, :cond_7

    .line 202
    .line 203
    invoke-virtual {v15}, Laawz;->O()V

    .line 204
    .line 205
    .line 206
    iget-object v3, v15, Laawz;->b:Laaxe;

    .line 207
    .line 208
    check-cast v3, Letr;

    .line 209
    .line 210
    const/4 v4, 0x1

    .line 211
    iput-boolean v4, v3, Letr;->g:Z

    .line 212
    .line 213
    invoke-virtual {v15}, Laawz;->J()Laaxe;

    .line 214
    .line 215
    .line 216
    move-result-object v3

    .line 217
    check-cast v3, Letr;

    .line 218
    .line 219
    goto/16 :goto_b

    .line 220
    .line 221
    :cond_7
    invoke-static {v14}, Lvki;->bb(I)Z

    .line 222
    .line 223
    .line 224
    move-result v3

    .line 225
    if-eqz v3, :cond_a

    .line 226
    .line 227
    iget-boolean v3, v12, Letr;->b:Z

    .line 228
    .line 229
    if-eqz v3, :cond_8

    .line 230
    .line 231
    if-eqz v9, :cond_8

    .line 232
    .line 233
    const/4 v3, 0x1

    .line 234
    goto :goto_5

    .line 235
    :cond_8
    move v3, v6

    .line 236
    :goto_5
    invoke-virtual {v15}, Laawz;->O()V

    .line 237
    .line 238
    .line 239
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 240
    .line 241
    check-cast v4, Letr;

    .line 242
    .line 243
    iput-boolean v3, v4, Letr;->b:Z

    .line 244
    .line 245
    iget-boolean v3, v12, Letr;->c:Z

    .line 246
    .line 247
    if-eqz v3, :cond_9

    .line 248
    .line 249
    if-eqz v9, :cond_9

    .line 250
    .line 251
    const/4 v5, 0x1

    .line 252
    goto :goto_6

    .line 253
    :cond_9
    move v5, v6

    .line 254
    :goto_6
    invoke-virtual {v15}, Laawz;->O()V

    .line 255
    .line 256
    .line 257
    iget-object v3, v15, Laawz;->b:Laaxe;

    .line 258
    .line 259
    check-cast v3, Letr;

    .line 260
    .line 261
    iput-boolean v5, v3, Letr;->c:Z

    .line 262
    .line 263
    iget-boolean v3, v12, Letr;->j:Z

    .line 264
    .line 265
    invoke-virtual {v15}, Laawz;->O()V

    .line 266
    .line 267
    .line 268
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 269
    .line 270
    check-cast v4, Letr;

    .line 271
    .line 272
    iput-boolean v3, v4, Letr;->j:Z

    .line 273
    .line 274
    invoke-virtual {v15}, Laawz;->J()Laaxe;

    .line 275
    .line 276
    .line 277
    move-result-object v3

    .line 278
    check-cast v3, Letr;

    .line 279
    .line 280
    goto/16 :goto_b

    .line 281
    .line 282
    :cond_a
    iget-object v3, v4, Lesx;->h:Ljava/lang/String;

    .line 283
    .line 284
    const-string v4, "com.google.android.gm"

    .line 285
    .line 286
    invoke-static {v3, v4}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 287
    .line 288
    .line 289
    move-result v3

    .line 290
    if-eqz v3, :cond_e

    .line 291
    .line 292
    invoke-static {v14}, Lvki;->bd(I)Z

    .line 293
    .line 294
    .line 295
    move-result v3

    .line 296
    if-eqz v3, :cond_e

    .line 297
    .line 298
    invoke-virtual {v15}, Laawz;->O()V

    .line 299
    .line 300
    .line 301
    iget-object v3, v15, Laawz;->b:Laaxe;

    .line 302
    .line 303
    check-cast v3, Letr;

    .line 304
    .line 305
    iput-boolean v10, v3, Letr;->f:Z

    .line 306
    .line 307
    iget-boolean v3, v12, Letr;->d:Z

    .line 308
    .line 309
    if-eqz v3, :cond_b

    .line 310
    .line 311
    if-eqz v10, :cond_b

    .line 312
    .line 313
    const/4 v3, 0x1

    .line 314
    goto :goto_7

    .line 315
    :cond_b
    move v3, v6

    .line 316
    :goto_7
    invoke-virtual {v15}, Laawz;->O()V

    .line 317
    .line 318
    .line 319
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 320
    .line 321
    check-cast v4, Letr;

    .line 322
    .line 323
    iput-boolean v3, v4, Letr;->d:Z

    .line 324
    .line 325
    iget-boolean v3, v12, Letr;->b:Z

    .line 326
    .line 327
    if-eqz v3, :cond_c

    .line 328
    .line 329
    if-eqz v9, :cond_c

    .line 330
    .line 331
    const/4 v3, 0x1

    .line 332
    goto :goto_8

    .line 333
    :cond_c
    move v3, v6

    .line 334
    :goto_8
    invoke-virtual {v15}, Laawz;->O()V

    .line 335
    .line 336
    .line 337
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 338
    .line 339
    check-cast v4, Letr;

    .line 340
    .line 341
    iput-boolean v3, v4, Letr;->b:Z

    .line 342
    .line 343
    iget-boolean v3, v12, Letr;->c:Z

    .line 344
    .line 345
    if-eqz v3, :cond_d

    .line 346
    .line 347
    if-eqz v9, :cond_d

    .line 348
    .line 349
    const/4 v5, 0x1

    .line 350
    goto :goto_9

    .line 351
    :cond_d
    move v5, v6

    .line 352
    :goto_9
    invoke-virtual {v15}, Laawz;->O()V

    .line 353
    .line 354
    .line 355
    iget-object v3, v15, Laawz;->b:Laaxe;

    .line 356
    .line 357
    check-cast v3, Letr;

    .line 358
    .line 359
    iput-boolean v5, v3, Letr;->c:Z

    .line 360
    .line 361
    iget-boolean v3, v12, Letr;->j:Z

    .line 362
    .line 363
    invoke-virtual {v15}, Laawz;->O()V

    .line 364
    .line 365
    .line 366
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 367
    .line 368
    check-cast v4, Letr;

    .line 369
    .line 370
    iput-boolean v3, v4, Letr;->j:Z

    .line 371
    .line 372
    invoke-virtual {v15}, Laawz;->J()Laaxe;

    .line 373
    .line 374
    .line 375
    move-result-object v3

    .line 376
    check-cast v3, Letr;

    .line 377
    .line 378
    goto :goto_b

    .line 379
    :cond_e
    iget-boolean v3, v12, Letr;->d:Z

    .line 380
    .line 381
    if-eqz v3, :cond_f

    .line 382
    .line 383
    if-eqz v10, :cond_f

    .line 384
    .line 385
    const/4 v5, 0x1

    .line 386
    goto :goto_a

    .line 387
    :cond_f
    move v5, v6

    .line 388
    :goto_a
    invoke-virtual {v15}, Laawz;->O()V

    .line 389
    .line 390
    .line 391
    iget-object v3, v15, Laawz;->b:Laaxe;

    .line 392
    .line 393
    check-cast v3, Letr;

    .line 394
    .line 395
    iput-boolean v5, v3, Letr;->d:Z

    .line 396
    .line 397
    iget-boolean v3, v12, Letr;->j:Z

    .line 398
    .line 399
    invoke-virtual {v15}, Laawz;->O()V

    .line 400
    .line 401
    .line 402
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 403
    .line 404
    check-cast v4, Letr;

    .line 405
    .line 406
    iput-boolean v3, v4, Letr;->j:Z

    .line 407
    .line 408
    invoke-virtual {v15}, Laawz;->J()Laaxe;

    .line 409
    .line 410
    .line 411
    move-result-object v3

    .line 412
    check-cast v3, Letr;

    .line 413
    .line 414
    :goto_b
    iget-object v4, v0, Letu;->d:Ljava/lang/String;

    .line 415
    .line 416
    :try_start_0
    invoke-interface {v1, v0, v3}, Lsso;->a(Letu;Letr;)Letv;

    .line 417
    .line 418
    .line 419
    move-result-object v0

    .line 420
    const-string v1, "InteractiveFormatter.java"

    .line 421
    .line 422
    iget v4, v0, Letv;->i:I

    .line 423
    .line 424
    invoke-static {v4}, Lets;->b(I)Lets;

    .line 425
    .line 426
    .line 427
    move-result-object v4

    .line 428
    if-nez v4, :cond_10

    .line 429
    .line 430
    sget-object v4, Lets;->g:Lets;

    .line 431
    .line 432
    :cond_10
    invoke-virtual {v4}, Lets;->ordinal()I

    .line 433
    .line 434
    .line 435
    move-result v4

    .line 436
    const/4 v5, 0x1

    .line 437
    if-eq v4, v5, :cond_12

    .line 438
    .line 439
    const/4 v5, 0x4

    .line 440
    if-eq v4, v5, :cond_12

    .line 441
    .line 442
    sget-object v4, Lssm;->a:Lxhg;

    .line 443
    .line 444
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 445
    .line 446
    .line 447
    move-result-object v4

    .line 448
    check-cast v4, Lxhd;

    .line 449
    .line 450
    const-string v5, "com/google/android/libraries/inputmethod/voice/smartdictation/service/formatter/InteractiveFormatter"

    .line 451
    .line 452
    const-string v6, "logFormattingStatus"

    .line 453
    .line 454
    const/16 v7, 0x1e9

    .line 455
    .line 456
    invoke-interface {v4, v5, v6, v7, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 457
    .line 458
    .line 459
    move-result-object v1

    .line 460
    check-cast v1, Lxhd;

    .line 461
    .line 462
    const-string v4, "Formatting failed (status code %s). Falling back. [SD]"

    .line 463
    .line 464
    iget v5, v0, Letv;->i:I

    .line 465
    .line 466
    invoke-static {v5}, Lets;->b(I)Lets;

    .line 467
    .line 468
    .line 469
    move-result-object v5

    .line 470
    if-nez v5, :cond_11

    .line 471
    .line 472
    sget-object v5, Lets;->g:Lets;

    .line 473
    .line 474
    :cond_11
    new-instance v6, Luuk;

    .line 475
    .line 476
    invoke-direct {v6, v5}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 477
    .line 478
    .line 479
    invoke-interface {v1, v4, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 480
    .line 481
    .line 482
    :cond_12
    iget-object v1, v0, Letv;->c:Ljava/lang/String;

    .line 483
    .line 484
    iget-object v1, v0, Letv;->e:Ljava/lang/String;

    .line 485
    .line 486
    iget v1, v0, Letv;->i:I

    .line 487
    .line 488
    invoke-static {v1}, Lets;->b(I)Lets;

    .line 489
    .line 490
    .line 491
    move-result-object v1

    .line 492
    if-nez v1, :cond_13

    .line 493
    .line 494
    sget-object v1, Lets;->g:Lets;

    .line 495
    .line 496
    :cond_13
    sget-object v4, Lets;->b:Lets;

    .line 497
    .line 498
    invoke-virtual {v1, v4}, Lets;->equals(Ljava/lang/Object;)Z

    .line 499
    .line 500
    .line 501
    move-result v1

    .line 502
    if-nez v1, :cond_14

    .line 503
    .line 504
    invoke-static {v2}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 505
    .line 506
    .line 507
    move-result-object v0

    .line 508
    check-cast v0, Letv;

    .line 509
    .line 510
    return-object v0

    .line 511
    :cond_14
    iget-boolean v1, v3, Letr;->d:Z

    .line 512
    .line 513
    if-nez v1, :cond_17

    .line 514
    .line 515
    move/from16 v1, p1

    .line 516
    .line 517
    if-eq v11, v1, :cond_17

    .line 518
    .line 519
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 520
    .line 521
    .line 522
    move-result-object v1

    .line 523
    iget-object v3, v0, Letv;->c:Ljava/lang/String;

    .line 524
    .line 525
    iget-object v4, v0, Letv;->e:Ljava/lang/String;

    .line 526
    .line 527
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 528
    .line 529
    .line 530
    move-result-object v3

    .line 531
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 532
    .line 533
    .line 534
    move-result-object v4

    .line 535
    invoke-virtual {v3, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 536
    .line 537
    .line 538
    move-result-object v3

    .line 539
    invoke-virtual {v1}, Laawz;->O()V

    .line 540
    .line 541
    .line 542
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 543
    .line 544
    check-cast v4, Letv;

    .line 545
    .line 546
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 547
    .line 548
    .line 549
    iput-object v3, v4, Letv;->c:Ljava/lang/String;

    .line 550
    .line 551
    const-string v3, ""

    .line 552
    .line 553
    invoke-virtual {v1}, Laawz;->O()V

    .line 554
    .line 555
    .line 556
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 557
    .line 558
    check-cast v4, Letv;

    .line 559
    .line 560
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 561
    .line 562
    .line 563
    iput-object v3, v4, Letv;->e:Ljava/lang/String;

    .line 564
    .line 565
    iget-object v3, v0, Letv;->d:Labbn;

    .line 566
    .line 567
    if-nez v3, :cond_15

    .line 568
    .line 569
    sget-object v3, Labbn;->a:Labbn;

    .line 570
    .line 571
    :cond_15
    invoke-virtual {v3}, Laaxe;->q()Laawz;

    .line 572
    .line 573
    .line 574
    move-result-object v3

    .line 575
    iget-object v0, v0, Letv;->f:Labbn;

    .line 576
    .line 577
    if-nez v0, :cond_16

    .line 578
    .line 579
    sget-object v0, Labbn;->a:Labbn;

    .line 580
    .line 581
    :cond_16
    iget-object v0, v0, Labbn;->b:Laaxu;

    .line 582
    .line 583
    invoke-virtual {v3}, Laawz;->O()V

    .line 584
    .line 585
    .line 586
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 587
    .line 588
    check-cast v4, Labbn;

    .line 589
    .line 590
    invoke-virtual {v4}, Labbn;->b()V

    .line 591
    .line 592
    .line 593
    iget-object v4, v4, Labbn;->b:Laaxu;

    .line 594
    .line 595
    invoke-static {v0, v4}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 596
    .line 597
    .line 598
    invoke-virtual {v1}, Laawz;->O()V

    .line 599
    .line 600
    .line 601
    iget-object v0, v1, Laawz;->b:Laaxe;

    .line 602
    .line 603
    check-cast v0, Letv;

    .line 604
    .line 605
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 606
    .line 607
    .line 608
    move-result-object v3

    .line 609
    check-cast v3, Labbn;

    .line 610
    .line 611
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 612
    .line 613
    .line 614
    iput-object v3, v0, Letv;->d:Labbn;

    .line 615
    .line 616
    iget v3, v0, Letv;->b:I

    .line 617
    .line 618
    const/16 v16, 0x1

    .line 619
    .line 620
    or-int/lit8 v3, v3, 0x1

    .line 621
    .line 622
    iput v3, v0, Letv;->b:I

    .line 623
    .line 624
    sget-object v0, Labbn;->a:Labbn;

    .line 625
    .line 626
    invoke-virtual {v1}, Laawz;->O()V

    .line 627
    .line 628
    .line 629
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 630
    .line 631
    check-cast v3, Letv;

    .line 632
    .line 633
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 634
    .line 635
    .line 636
    iput-object v0, v3, Letv;->f:Labbn;

    .line 637
    .line 638
    iget v0, v3, Letv;->b:I

    .line 639
    .line 640
    const/4 v4, 0x2

    .line 641
    or-int/2addr v0, v4

    .line 642
    iput v0, v3, Letv;->b:I

    .line 643
    .line 644
    invoke-virtual {v1}, Laawz;->O()V

    .line 645
    .line 646
    .line 647
    iget-object v0, v1, Laawz;->b:Laaxe;

    .line 648
    .line 649
    check-cast v0, Letv;

    .line 650
    .line 651
    sget-object v3, Laayr;->a:Laayr;

    .line 652
    .line 653
    iput-object v3, v0, Letv;->g:Laaxu;

    .line 654
    .line 655
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 656
    .line 657
    .line 658
    move-result-object v0

    .line 659
    check-cast v0, Letv;

    .line 660
    .line 661
    :cond_17
    iget-object v1, v0, Letv;->c:Ljava/lang/String;

    .line 662
    .line 663
    iget-object v1, v0, Letv;->e:Ljava/lang/String;

    .line 664
    .line 665
    iget v1, v0, Letv;->i:I
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 666
    .line 667
    goto :goto_c

    .line 668
    :catch_0
    move-exception v0

    .line 669
    move-object v9, v0

    .line 670
    sget-object v0, Lssm;->a:Lxhg;

    .line 671
    .line 672
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 673
    .line 674
    .line 675
    move-result-object v3

    .line 676
    const/16 v7, 0x1c2

    .line 677
    .line 678
    const-string v8, "InteractiveFormatter.java"

    .line 679
    .line 680
    const-string v4, "Failed to parse formatting output. [SD]"

    .line 681
    .line 682
    const-string v5, "com/google/android/libraries/inputmethod/voice/smartdictation/service/formatter/InteractiveFormatter"

    .line 683
    .line 684
    const-string v6, "callNativeFormatter"

    .line 685
    .line 686
    invoke-static/range {v3 .. v9}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 687
    .line 688
    .line 689
    invoke-static {v2}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 690
    .line 691
    .line 692
    move-result-object v0

    .line 693
    check-cast v0, Letv;

    .line 694
    .line 695
    :goto_c
    return-object v0
.end method
