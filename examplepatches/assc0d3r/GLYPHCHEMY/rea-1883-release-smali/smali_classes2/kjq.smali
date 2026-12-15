.class final Lkjq;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/trainingcache/resulthandler/DecoderOovVerifier"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkjq;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public static a(Landroid/content/Context;Ljava/util/Collection;Ljava/util/List;)Lkjp;
    .locals 17

    .line 1
    invoke-interface/range {p1 .. p1}, Ljava/util/Collection;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x3

    .line 6
    const-string v2, "verify"

    .line 7
    .line 8
    const-string v3, "com/google/android/apps/inputmethod/libs/trainingcache/resulthandler/DecoderOovVerifier"

    .line 9
    .line 10
    const-string v9, "DecoderOovVerifier.java"

    .line 11
    .line 12
    if-nez v0, :cond_12

    .line 13
    .line 14
    const/16 v11, 0x9

    .line 15
    .line 16
    :try_start_0
    invoke-static/range {p0 .. p0}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->g(Landroid/content/Context;)Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    iget-object v4, v0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k:Lgba;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    .line 22
    if-nez v4, :cond_0

    .line 23
    .line 24
    sget-object v0, Lkjq;->a:Lxhg;

    .line 25
    .line 26
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Lxhd;

    .line 31
    .line 32
    const/16 v1, 0x86

    .line 33
    .line 34
    invoke-interface {v0, v3, v2, v1, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    check-cast v0, Lxhd;

    .line 39
    .line 40
    const-string v1, "[UserDictionaryTypoLc] Delight5DecoderWrapper is not available."

    .line 41
    .line 42
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    invoke-static {v11}, Lkjp;->a(I)Lkjp;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    return-object v0

    .line 50
    :cond_0
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->l()Ljava/util/List;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    if-eqz v0, :cond_11

    .line 55
    .line 56
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 57
    .line 58
    .line 59
    move-result v5

    .line 60
    if-nez v5, :cond_11

    .line 61
    .line 62
    new-instance v5, Ljava/util/HashSet;

    .line 63
    .line 64
    invoke-direct {v5}, Ljava/util/HashSet;-><init>()V

    .line 65
    .line 66
    .line 67
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 72
    .line 73
    .line 74
    move-result v6

    .line 75
    if-eqz v6, :cond_5

    .line 76
    .line 77
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v6

    .line 81
    check-cast v6, Lzin;

    .line 82
    .line 83
    iget v7, v6, Lzin;->e:I

    .line 84
    .line 85
    invoke-static {v7}, Lzim;->b(I)Lzim;

    .line 86
    .line 87
    .line 88
    move-result-object v7

    .line 89
    if-nez v7, :cond_1

    .line 90
    .line 91
    sget-object v7, Lzim;->a:Lzim;

    .line 92
    .line 93
    :cond_1
    sget-object v8, Lzim;->b:Lzim;

    .line 94
    .line 95
    if-ne v7, v8, :cond_4

    .line 96
    .line 97
    iget-object v7, v6, Lzin;->i:Ljava/lang/String;

    .line 98
    .line 99
    invoke-virtual {v7}, Ljava/lang/String;->isEmpty()Z

    .line 100
    .line 101
    .line 102
    move-result v7

    .line 103
    if-nez v7, :cond_2

    .line 104
    .line 105
    iget-object v7, v6, Lzin;->i:Ljava/lang/String;

    .line 106
    .line 107
    invoke-static {v7}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object v7

    .line 111
    invoke-interface {v5, v7}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 112
    .line 113
    .line 114
    :cond_2
    iget-object v6, v6, Lzin;->k:Laaxu;

    .line 115
    .line 116
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 117
    .line 118
    .line 119
    move-result-object v6

    .line 120
    :goto_1
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 121
    .line 122
    .line 123
    move-result v7

    .line 124
    if-eqz v7, :cond_4

    .line 125
    .line 126
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object v7

    .line 130
    check-cast v7, Ljava/lang/String;

    .line 131
    .line 132
    invoke-virtual {v7}, Ljava/lang/String;->isEmpty()Z

    .line 133
    .line 134
    .line 135
    move-result v8

    .line 136
    if-nez v8, :cond_3

    .line 137
    .line 138
    invoke-static {v7}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 139
    .line 140
    .line 141
    move-result-object v7

    .line 142
    invoke-interface {v5, v7}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 143
    .line 144
    .line 145
    :cond_3
    goto :goto_1

    .line 146
    :cond_4
    goto :goto_0

    .line 147
    :cond_5
    invoke-interface/range {p1 .. p1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 152
    .line 153
    .line 154
    move-result v6

    .line 155
    if-eqz v6, :cond_7

    .line 156
    .line 157
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object v6

    .line 161
    check-cast v6, Ljava/util/Locale;

    .line 162
    .line 163
    invoke-virtual {v6}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 164
    .line 165
    .line 166
    move-result-object v7

    .line 167
    invoke-static {v7}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 168
    .line 169
    .line 170
    move-result-object v7

    .line 171
    invoke-interface {v5, v7}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 172
    .line 173
    .line 174
    move-result v7

    .line 175
    if-nez v7, :cond_6

    .line 176
    .line 177
    sget-object v0, Lkjq;->a:Lxhg;

    .line 178
    .line 179
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 180
    .line 181
    .line 182
    move-result-object v0

    .line 183
    check-cast v0, Lxhd;

    .line 184
    .line 185
    const/16 v4, 0xa3

    .line 186
    .line 187
    invoke-interface {v0, v3, v2, v4, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 188
    .line 189
    .line 190
    move-result-object v0

    .line 191
    check-cast v0, Lxhd;

    .line 192
    .line 193
    const-string v2, "[UserDictionaryTypoLc] Main language model not loaded for locale: %s. Skipping verification."

    .line 194
    .line 195
    invoke-interface {v0, v2, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 196
    .line 197
    .line 198
    invoke-static {v1}, Lkjp;->a(I)Lkjp;

    .line 199
    .line 200
    .line 201
    move-result-object v0

    .line 202
    return-object v0

    .line 203
    :cond_6
    goto :goto_2

    .line 204
    :cond_7
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 205
    .line 206
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 207
    .line 208
    .line 209
    invoke-interface/range {p2 .. p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 210
    .line 211
    .line 212
    move-result-object v1

    .line 213
    :goto_3
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 214
    .line 215
    .line 216
    move-result v5

    .line 217
    if-eqz v5, :cond_10

    .line 218
    .line 219
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    move-result-object v5

    .line 223
    check-cast v5, Ljava/lang/String;

    .line 224
    .line 225
    new-instance v7, Ljava/util/LinkedHashSet;

    .line 226
    .line 227
    invoke-direct {v7}, Ljava/util/LinkedHashSet;-><init>()V

    .line 228
    .line 229
    .line 230
    invoke-interface {v7, v5}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 231
    .line 232
    .line 233
    invoke-static {v5}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 234
    .line 235
    .line 236
    move-result-object v8

    .line 237
    invoke-interface {v7, v8}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 238
    .line 239
    .line 240
    invoke-interface {v7}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 241
    .line 242
    .line 243
    move-result-object v7

    .line 244
    :goto_4
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 245
    .line 246
    .line 247
    move-result v8

    .line 248
    if-eqz v8, :cond_e

    .line 249
    .line 250
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 251
    .line 252
    .line 253
    move-result-object v8

    .line 254
    check-cast v8, Ljava/lang/String;

    .line 255
    .line 256
    new-instance v10, Ljava/util/ArrayList;

    .line 257
    .line 258
    invoke-direct {v10}, Ljava/util/ArrayList;-><init>()V

    .line 259
    .line 260
    .line 261
    sget-object v11, Lzfe;->a:Lzfe;

    .line 262
    .line 263
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    .line 264
    .line 265
    .line 266
    move-result-object v11

    .line 267
    invoke-virtual {v11}, Laawz;->O()V

    .line 268
    .line 269
    .line 270
    iget-object v12, v11, Laawz;->b:Laaxe;

    .line 271
    .line 272
    check-cast v12, Lzfe;

    .line 273
    .line 274
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 275
    .line 276
    .line 277
    iget-object v13, v12, Lzfe;->c:Laaxu;

    .line 278
    .line 279
    invoke-interface {v13}, Laaxu;->c()Z

    .line 280
    .line 281
    .line 282
    move-result v14

    .line 283
    if-nez v14, :cond_8

    .line 284
    .line 285
    invoke-static {v13}, Laaxe;->E(Laaxu;)Laaxu;

    .line 286
    .line 287
    .line 288
    move-result-object v13

    .line 289
    iput-object v13, v12, Lzfe;->c:Laaxu;

    .line 290
    .line 291
    :cond_8
    iget-object v12, v12, Lzfe;->c:Laaxu;

    .line 292
    .line 293
    invoke-interface {v12, v8}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 294
    .line 295
    .line 296
    iget-object v8, v4, Lgba;->g:Lgct;

    .line 297
    .line 298
    iget-object v12, v8, Lgct;->d:Llhc;

    .line 299
    .line 300
    invoke-virtual {v12}, Llhc;->m()J

    .line 301
    .line 302
    .line 303
    move-result-wide v12

    .line 304
    invoke-virtual {v11}, Laawz;->O()V

    .line 305
    .line 306
    .line 307
    iget-object v14, v11, Laawz;->b:Laaxe;

    .line 308
    .line 309
    check-cast v14, Lzfe;

    .line 310
    .line 311
    iget v15, v14, Lzfe;->b:I

    .line 312
    .line 313
    const/16 p0, 0x0

    .line 314
    .line 315
    const/4 v6, 0x1

    .line 316
    or-int/2addr v15, v6

    .line 317
    iput v15, v14, Lzfe;->b:I

    .line 318
    .line 319
    iput-wide v12, v14, Lzfe;->d:J

    .line 320
    .line 321
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 322
    .line 323
    .line 324
    move-result-wide v12

    .line 325
    sget-object v14, Lzfx;->s:Lzfx;

    .line 326
    .line 327
    invoke-virtual {v8, v14}, Lgct;->e(Lzfx;)V

    .line 328
    .line 329
    .line 330
    iget-object v15, v8, Lgct;->a:Lcom/google/android/keyboard/client/delight5/Decoder;

    .line 331
    .line 332
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    .line 333
    .line 334
    .line 335
    move-result-object v16

    .line 336
    move-object/from16 v6, v16

    .line 337
    .line 338
    check-cast v6, Lzfe;

    .line 339
    .line 340
    invoke-virtual {v15, v6}, Lcom/google/android/keyboard/client/delight5/Decoder;->getLanguageModelsContainingTerms(Lzfe;)Lzff;

    .line 341
    .line 342
    .line 343
    move-result-object v6

    .line 344
    invoke-virtual {v8, v14}, Lgct;->f(Lzfx;)V

    .line 345
    .line 346
    .line 347
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 348
    .line 349
    .line 350
    move-result-wide v14

    .line 351
    sub-long/2addr v14, v12

    .line 352
    iget-object v8, v8, Lgct;->b:Lqhw;

    .line 353
    .line 354
    sget-object v12, Lgbl;->j:Lgbl;

    .line 355
    .line 356
    invoke-interface {v8, v12, v14, v15}, Lqhw;->p(Lqif;J)V

    .line 357
    .line 358
    .line 359
    sget-object v12, Lgbi;->I:Lgbi;

    .line 360
    .line 361
    iget-object v11, v11, Laawz;->b:Laaxe;

    .line 362
    .line 363
    check-cast v11, Lzfe;

    .line 364
    .line 365
    iget-wide v13, v11, Lzfe;->d:J

    .line 366
    .line 367
    invoke-static {v13, v14}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 368
    .line 369
    .line 370
    move-result-object v11

    .line 371
    const/4 v13, 0x1

    .line 372
    new-array v14, v13, [Ljava/lang/Object;

    .line 373
    .line 374
    aput-object v11, v14, p0

    .line 375
    .line 376
    invoke-interface {v8, v12, v14}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 377
    .line 378
    .line 379
    iget-object v8, v6, Lzff;->b:Laaxu;

    .line 380
    .line 381
    invoke-interface {v8}, Laaxu;->size()I

    .line 382
    .line 383
    .line 384
    move-result v8

    .line 385
    const-string v11, "searchForTerm"

    .line 386
    .line 387
    const-string v12, "com/google/android/apps/inputmethod/libs/delight5/Delight5DecoderWrapper"

    .line 388
    .line 389
    const-string v13, "Delight5DecoderWrapper.java"

    .line 390
    .line 391
    if-nez v8, :cond_9

    .line 392
    .line 393
    sget-object v6, Lgba;->a:Lxin;

    .line 394
    .line 395
    invoke-virtual {v6}, Lxgw;->d()Lxhu;

    .line 396
    .line 397
    .line 398
    move-result-object v6

    .line 399
    check-cast v6, Lxij;

    .line 400
    .line 401
    const/16 v8, 0x7ea

    .line 402
    .line 403
    invoke-interface {v6, v12, v11, v8, v13}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 404
    .line 405
    .line 406
    move-result-object v6

    .line 407
    check-cast v6, Lxij;

    .line 408
    .line 409
    const-string v8, "searchForTerm() : Got NULL"

    .line 410
    .line 411
    invoke-interface {v6, v8}, Lxij;->t(Ljava/lang/String;)V

    .line 412
    .line 413
    .line 414
    goto :goto_5

    .line 415
    :cond_9
    iget-object v8, v6, Lzff;->b:Laaxu;

    .line 416
    .line 417
    invoke-interface {v8}, Laaxu;->size()I

    .line 418
    .line 419
    .line 420
    move-result v8

    .line 421
    const/4 v14, 0x1

    .line 422
    if-eq v8, v14, :cond_a

    .line 423
    .line 424
    sget-object v8, Lgba;->a:Lxin;

    .line 425
    .line 426
    invoke-virtual {v8}, Lxgw;->d()Lxhu;

    .line 427
    .line 428
    .line 429
    move-result-object v8

    .line 430
    check-cast v8, Lxij;

    .line 431
    .line 432
    const/16 v14, 0x7ee

    .line 433
    .line 434
    invoke-interface {v8, v12, v11, v14, v13}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 435
    .line 436
    .line 437
    move-result-object v8

    .line 438
    check-cast v8, Lxij;

    .line 439
    .line 440
    iget-object v6, v6, Lzff;->b:Laaxu;

    .line 441
    .line 442
    invoke-interface {v6}, Laaxu;->size()I

    .line 443
    .line 444
    .line 445
    move-result v6

    .line 446
    const-string v11, "searchForTerm() : %d results"

    .line 447
    .line 448
    invoke-interface {v8, v11, v6}, Lxij;->u(Ljava/lang/String;I)V

    .line 449
    .line 450
    .line 451
    goto :goto_5

    .line 452
    :cond_a
    iget-object v6, v6, Lzff;->b:Laaxu;

    .line 453
    .line 454
    move/from16 v8, p0

    .line 455
    .line 456
    invoke-interface {v6, v8}, Laaxu;->get(I)Ljava/lang/Object;

    .line 457
    .line 458
    .line 459
    move-result-object v6

    .line 460
    check-cast v6, Lzfw;

    .line 461
    .line 462
    iget-object v6, v6, Lzfw;->b:Laaxu;

    .line 463
    .line 464
    invoke-virtual {v10, v6}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 465
    .line 466
    .line 467
    :goto_5
    invoke-interface {v10}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 468
    .line 469
    .line 470
    move-result-object v6

    .line 471
    :goto_6
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 472
    .line 473
    .line 474
    move-result v8

    .line 475
    if-eqz v8, :cond_d

    .line 476
    .line 477
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 478
    .line 479
    .line 480
    move-result-object v8

    .line 481
    check-cast v8, Lzin;

    .line 482
    .line 483
    iget v10, v8, Lzin;->e:I

    .line 484
    .line 485
    invoke-static {v10}, Lzim;->b(I)Lzim;

    .line 486
    .line 487
    .line 488
    move-result-object v10

    .line 489
    if-nez v10, :cond_b

    .line 490
    .line 491
    sget-object v10, Lzim;->a:Lzim;

    .line 492
    .line 493
    :cond_b
    sget-object v11, Lzim;->d:Lzim;

    .line 494
    .line 495
    if-eq v10, v11, :cond_c

    .line 496
    .line 497
    iget-object v8, v8, Lzin;->f:Ljava/lang/String;

    .line 498
    .line 499
    invoke-virtual {v8}, Ljava/lang/String;->isEmpty()Z

    .line 500
    .line 501
    .line 502
    move-result v10

    .line 503
    if-nez v10, :cond_f

    .line 504
    .line 505
    new-instance v10, Ljava/io/File;

    .line 506
    .line 507
    invoke-direct {v10, v8}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 508
    .line 509
    .line 510
    invoke-virtual {v10}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 511
    .line 512
    .line 513
    move-result-object v8

    .line 514
    const-string v10, "UserHistory"

    .line 515
    .line 516
    invoke-virtual {v8, v10}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 517
    .line 518
    .line 519
    move-result v8

    .line 520
    if-eqz v8, :cond_f

    .line 521
    .line 522
    :cond_c
    goto :goto_6

    .line 523
    :cond_d
    goto/16 :goto_4

    .line 524
    .line 525
    :cond_e
    invoke-interface {v0, v5}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 526
    .line 527
    .line 528
    :cond_f
    goto/16 :goto_3

    .line 529
    .line 530
    :cond_10
    sget-object v1, Lkjq;->a:Lxhg;

    .line 531
    .line 532
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 533
    .line 534
    .line 535
    move-result-object v1

    .line 536
    check-cast v1, Lxhd;

    .line 537
    .line 538
    const/16 v4, 0xb2

    .line 539
    .line 540
    invoke-interface {v1, v3, v2, v4, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 541
    .line 542
    .line 543
    move-result-object v1

    .line 544
    check-cast v1, Lxhd;

    .line 545
    .line 546
    invoke-interface {v0}, Ljava/util/Set;->size()I

    .line 547
    .line 548
    .line 549
    move-result v2

    .line 550
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 551
    .line 552
    .line 553
    move-result-object v2

    .line 554
    invoke-interface/range {p2 .. p2}, Ljava/util/List;->size()I

    .line 555
    .line 556
    .line 557
    move-result v3

    .line 558
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 559
    .line 560
    .line 561
    move-result-object v3

    .line 562
    invoke-interface/range {p1 .. p1}, Ljava/util/Collection;->size()I

    .line 563
    .line 564
    .line 565
    move-result v4

    .line 566
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 567
    .line 568
    .line 569
    move-result-object v4

    .line 570
    const-string v5, "[UserDictionaryTypoLc] OOV verification kept %d of %d candidates across %d locale(s)."

    .line 571
    .line 572
    invoke-interface {v1, v5, v2, v3, v4}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 573
    .line 574
    .line 575
    new-instance v1, Lkjp;

    .line 576
    .line 577
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 578
    .line 579
    .line 580
    move-result-object v0

    .line 581
    const/4 v8, 0x0

    .line 582
    invoke-direct {v1, v8, v0}, Lkjp;-><init>(ILwyx;)V

    .line 583
    .line 584
    .line 585
    move-object v0, v1

    .line 586
    goto :goto_7

    .line 587
    :cond_11
    sget-object v0, Lkjq;->a:Lxhg;

    .line 588
    .line 589
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 590
    .line 591
    .line 592
    move-result-object v0

    .line 593
    check-cast v0, Lxhd;

    .line 594
    .line 595
    const/16 v4, 0x8d

    .line 596
    .line 597
    invoke-interface {v0, v3, v2, v4, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 598
    .line 599
    .line 600
    move-result-object v0

    .line 601
    check-cast v0, Lxhd;

    .line 602
    .line 603
    const-string v2, "[UserDictionaryTypoLc] No main language model descriptors loaded. Skipping verification."

    .line 604
    .line 605
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 606
    .line 607
    .line 608
    invoke-static {v1}, Lkjp;->a(I)Lkjp;

    .line 609
    .line 610
    .line 611
    move-result-object v0

    .line 612
    goto :goto_7

    .line 613
    :catchall_0
    move-exception v0

    .line 614
    move-object v10, v0

    .line 615
    sget-object v0, Lkjq;->a:Lxhg;

    .line 616
    .line 617
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 618
    .line 619
    .line 620
    move-result-object v4

    .line 621
    const-string v7, "verify"

    .line 622
    .line 623
    const/16 v8, 0x81

    .line 624
    .line 625
    const-string v5, "[UserDictionaryTypoLc] Delight5Facilitator is not available."

    .line 626
    .line 627
    const-string v6, "com/google/android/apps/inputmethod/libs/trainingcache/resulthandler/DecoderOovVerifier"

    .line 628
    .line 629
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 630
    .line 631
    .line 632
    invoke-static {v11}, Lkjp;->a(I)Lkjp;

    .line 633
    .line 634
    .line 635
    move-result-object v0

    .line 636
    goto :goto_7

    .line 637
    :cond_12
    sget-object v0, Lkjq;->a:Lxhg;

    .line 638
    .line 639
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 640
    .line 641
    .line 642
    move-result-object v0

    .line 643
    check-cast v0, Lxhd;

    .line 644
    .line 645
    const/16 v4, 0x75

    .line 646
    .line 647
    invoke-interface {v0, v3, v2, v4, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 648
    .line 649
    .line 650
    move-result-object v0

    .line 651
    check-cast v0, Lxhd;

    .line 652
    .line 653
    invoke-interface/range {p2 .. p2}, Ljava/util/List;->size()I

    .line 654
    .line 655
    .line 656
    move-result v2

    .line 657
    const-string v3, "[UserDictionaryTypoLc] No locale to verify against. Skipping %d candidates."

    .line 658
    .line 659
    invoke-interface {v0, v3, v2}, Lxhd;->u(Ljava/lang/String;I)V

    .line 660
    .line 661
    .line 662
    invoke-static {v1}, Lkjp;->a(I)Lkjp;

    .line 663
    .line 664
    .line 665
    move-result-object v0

    .line 666
    :goto_7
    return-object v0
.end method
