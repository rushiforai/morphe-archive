.class public final synthetic Lhey;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lhez;

.field public final synthetic b:Ljava/util/List;


# direct methods
.method public synthetic constructor <init>(Lhez;Ljava/util/List;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhey;->a:Lhez;

    .line 5
    .line 6
    iput-object p2, p0, Lhey;->b:Ljava/util/List;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 42

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    sget-object v1, Lhez;->a:Lxhg;

    .line 4
    .line 5
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    check-cast v2, Lxhd;

    .line 10
    .line 11
    const/16 v3, 0x162

    .line 12
    .line 13
    const-string v4, "com/google/android/apps/inputmethod/libs/genaivoice/SmartEdit"

    .line 14
    .line 15
    const-string v5, "classifyCommandCandidates"

    .line 16
    .line 17
    const-string v6, "SmartEdit.java"

    .line 18
    .line 19
    invoke-interface {v2, v4, v5, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    check-cast v2, Lxhd;

    .line 24
    .line 25
    iget-object v3, v0, Lhey;->b:Ljava/util/List;

    .line 26
    .line 27
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 28
    .line 29
    .line 30
    move-result v7

    .line 31
    const-string v8, "SmartEdit callClassifier with n commands: %d [SDG]"

    .line 32
    .line 33
    invoke-interface {v2, v8, v7}, Lxhd;->u(Ljava/lang/String;I)V

    .line 34
    .line 35
    .line 36
    new-instance v2, Ljava/util/ArrayList;

    .line 37
    .line 38
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 39
    .line 40
    .line 41
    new-instance v7, Ljava/util/ArrayList;

    .line 42
    .line 43
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 44
    .line 45
    .line 46
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 47
    .line 48
    .line 49
    move-result-object v8

    .line 50
    :goto_0
    iget-object v9, v0, Lhey;->a:Lhez;

    .line 51
    .line 52
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 53
    .line 54
    .line 55
    move-result v10

    .line 56
    if-eqz v10, :cond_23

    .line 57
    .line 58
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v10

    .line 62
    check-cast v10, Lhgl;

    .line 63
    .line 64
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 65
    .line 66
    .line 67
    move-result-object v13

    .line 68
    iget-object v14, v10, Lhgl;->b:Ljava/lang/String;

    .line 69
    .line 70
    iget-object v15, v10, Lhgl;->c:Ljava/lang/String;

    .line 71
    .line 72
    iget-object v10, v10, Lhgl;->d:Ljava/lang/String;

    .line 73
    .line 74
    const/16 v16, 0x0

    .line 75
    .line 76
    sget-object v11, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 77
    .line 78
    invoke-virtual {v10, v11}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object v10

    .line 82
    move-object/from16 v17, v13

    .line 83
    .line 84
    iget-wide v12, v9, Lhez;->n:J

    .line 85
    .line 86
    const-wide/16 v18, 0x0

    .line 87
    .line 88
    cmp-long v20, v12, v18

    .line 89
    .line 90
    if-lez v20, :cond_0

    .line 91
    .line 92
    invoke-virtual {v15}, Ljava/lang/String;->length()I

    .line 93
    .line 94
    .line 95
    move-result v11

    .line 96
    move-object/from16 v21, v1

    .line 97
    .line 98
    int-to-long v0, v11

    .line 99
    cmp-long v0, v0, v12

    .line 100
    .line 101
    if-lez v0, :cond_1

    .line 102
    .line 103
    const/4 v11, 0x1

    .line 104
    goto :goto_1

    .line 105
    :cond_0
    move-object/from16 v21, v1

    .line 106
    .line 107
    :cond_1
    move/from16 v11, v16

    .line 108
    .line 109
    :goto_1
    const-string v0, "callClassifier"

    .line 110
    .line 111
    if-eqz v11, :cond_2

    .line 112
    .line 113
    invoke-virtual/range {v21 .. v21}, Lxgw;->b()Lxhu;

    .line 114
    .line 115
    .line 116
    move-result-object v1

    .line 117
    check-cast v1, Lxhd;

    .line 118
    .line 119
    move-object/from16 v22, v8

    .line 120
    .line 121
    const/16 v8, 0x24e

    .line 122
    .line 123
    invoke-interface {v1, v4, v0, v8, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 124
    .line 125
    .line 126
    move-result-object v1

    .line 127
    check-cast v1, Lxhd;

    .line 128
    .line 129
    invoke-virtual {v15}, Ljava/lang/String;->length()I

    .line 130
    .line 131
    .line 132
    move-result v8

    .line 133
    move/from16 v23, v11

    .line 134
    .line 135
    const-string v11, "SmartEdit: Command over length limit: %d>%d [SDG]"

    .line 136
    .line 137
    invoke-interface {v1, v11, v8, v12, v13}, Lxhd;->A(Ljava/lang/String;IJ)V

    .line 138
    .line 139
    .line 140
    goto :goto_2

    .line 141
    :cond_2
    move-object/from16 v22, v8

    .line 142
    .line 143
    move/from16 v23, v11

    .line 144
    .line 145
    :goto_2
    iget-object v1, v9, Lhez;->g:Lhfk;

    .line 146
    .line 147
    if-eqz v1, :cond_22

    .line 148
    .line 149
    if-nez v23, :cond_22

    .line 150
    .line 151
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 152
    .line 153
    .line 154
    move-result-object v8

    .line 155
    check-cast v1, Lhfe;

    .line 156
    .line 157
    iget-object v9, v1, Lhfe;->f:Ljava/lang/String;

    .line 158
    .line 159
    if-eqz v9, :cond_1f

    .line 160
    .line 161
    const-string v11, "en"

    .line 162
    .line 163
    invoke-virtual {v9, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 164
    .line 165
    .line 166
    move-result v9

    .line 167
    if-eqz v9, :cond_1f

    .line 168
    .line 169
    invoke-virtual {v1}, Lhfe;->b()Z

    .line 170
    .line 171
    .line 172
    move-result v9

    .line 173
    const-string v13, "classifyIntentEn"

    .line 174
    .line 175
    const-string v11, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/CompositeIntentClassifier"

    .line 176
    .line 177
    const-string v12, "CompositeIntentClassifier.java"

    .line 178
    .line 179
    if-nez v9, :cond_3

    .line 180
    .line 181
    sget-object v1, Lhfe;->a:Lxhg;

    .line 182
    .line 183
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 184
    .line 185
    .line 186
    move-result-object v1

    .line 187
    check-cast v1, Lxhd;

    .line 188
    .line 189
    const/16 v9, 0x69

    .line 190
    .line 191
    invoke-interface {v1, v11, v13, v9, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 192
    .line 193
    .line 194
    move-result-object v1

    .line 195
    check-cast v1, Lxhd;

    .line 196
    .line 197
    const-string v9, "SmartEdit: classifier is not initialized. Returning default CONTINUATION intent."

    .line 198
    .line 199
    invoke-interface {v1, v9}, Lxhd;->t(Ljava/lang/String;)V

    .line 200
    .line 201
    .line 202
    sget-object v1, Labbf;->i:Labbf;

    .line 203
    .line 204
    sget-object v9, Lxei;->b:Lwze;

    .line 205
    .line 206
    sget-object v10, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 207
    .line 208
    const/4 v11, 0x0

    .line 209
    invoke-static {v1, v11, v9, v10}, Lhfl;->a(Labbf;FLwze;Lj$/time/Duration;)Lhfl;

    .line 210
    .line 211
    .line 212
    move-result-object v1

    .line 213
    move-object/from16 v40, v0

    .line 214
    .line 215
    move-object/from16 v39, v2

    .line 216
    .line 217
    move-object/from16 v37, v3

    .line 218
    .line 219
    move-object/from16 v36, v5

    .line 220
    .line 221
    move-object/from16 v41, v6

    .line 222
    .line 223
    move-object/from16 v38, v7

    .line 224
    .line 225
    goto/16 :goto_17

    .line 226
    .line 227
    :cond_3
    sget-object v9, Lovx;->j:Lomh;

    .line 228
    .line 229
    invoke-interface {v9}, Lomh;->g()Ljava/lang/Object;

    .line 230
    .line 231
    .line 232
    move-result-object v9

    .line 233
    check-cast v9, Ljava/lang/String;

    .line 234
    .line 235
    sget-object v24, Lovx;->k:Lomh;

    .line 236
    .line 237
    invoke-interface/range {v24 .. v24}, Lomh;->g()Ljava/lang/Object;

    .line 238
    .line 239
    .line 240
    move-result-object v24

    .line 241
    move-object/from16 v25, v11

    .line 242
    .line 243
    move-object/from16 v11, v24

    .line 244
    .line 245
    check-cast v11, Ljava/lang/String;

    .line 246
    .line 247
    move-object/from16 v36, v5

    .line 248
    .line 249
    new-instance v5, Lwza;

    .line 250
    .line 251
    move-object/from16 v37, v3

    .line 252
    .line 253
    const/4 v3, 0x4

    .line 254
    invoke-direct {v5, v3}, Lwza;-><init>(I)V

    .line 255
    .line 256
    .line 257
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 258
    .line 259
    .line 260
    move-result-object v3

    .line 261
    sget-object v26, Labbd;->a:Labbd;

    .line 262
    .line 263
    invoke-virtual {v9}, Ljava/lang/String;->isEmpty()Z

    .line 264
    .line 265
    .line 266
    move-result v27

    .line 267
    if-nez v27, :cond_9

    .line 268
    .line 269
    move-object/from16 v38, v7

    .line 270
    .line 271
    iget-object v7, v1, Lhfe;->d:Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/Interpreter;

    .line 272
    .line 273
    if-nez v7, :cond_4

    .line 274
    .line 275
    sget-object v7, Lhfu;->a:Lhfu;

    .line 276
    .line 277
    goto :goto_3

    .line 278
    :cond_4
    invoke-static {v15, v9}, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/Interpreter;->a(Ljava/lang/String;Ljava/lang/String;)Lhfu;

    .line 279
    .line 280
    .line 281
    move-result-object v7

    .line 282
    :goto_3
    move-object/from16 v39, v2

    .line 283
    .line 284
    iget v2, v7, Lhfu;->b:I

    .line 285
    .line 286
    move-object/from16 v40, v0

    .line 287
    .line 288
    const/4 v0, 0x1

    .line 289
    if-ne v2, v0, :cond_8

    .line 290
    .line 291
    if-ne v2, v0, :cond_5

    .line 292
    .line 293
    move-object/from16 v0, v25

    .line 294
    .line 295
    iget-object v2, v7, Lhfu;->c:Ljava/lang/Object;

    .line 296
    .line 297
    check-cast v2, Lhft;

    .line 298
    .line 299
    goto :goto_4

    .line 300
    :cond_5
    move-object/from16 v0, v25

    .line 301
    .line 302
    sget-object v2, Lhft;->a:Lhft;

    .line 303
    .line 304
    :goto_4
    iget-boolean v7, v2, Lhft;->c:Z

    .line 305
    .line 306
    if-eqz v7, :cond_7

    .line 307
    .line 308
    iget v2, v2, Lhft;->d:I

    .line 309
    .line 310
    invoke-static {v2}, Labbd;->b(I)Labbd;

    .line 311
    .line 312
    .line 313
    move-result-object v2

    .line 314
    if-eqz v2, :cond_6

    .line 315
    .line 316
    move-object/from16 v26, v2

    .line 317
    .line 318
    :cond_6
    move-object/from16 v29, v26

    .line 319
    .line 320
    const/16 v27, 0x1

    .line 321
    .line 322
    goto :goto_6

    .line 323
    :cond_7
    sget-object v2, Lhfe;->a:Lxhg;

    .line 324
    .line 325
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 326
    .line 327
    .line 328
    move-result-object v2

    .line 329
    check-cast v2, Lxhd;

    .line 330
    .line 331
    const/16 v7, 0x88

    .line 332
    .line 333
    invoke-interface {v2, v0, v13, v7, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 334
    .line 335
    .line 336
    move-result-object v2

    .line 337
    check-cast v2, Lxhd;

    .line 338
    .line 339
    const-string v7, "SmartEdit: Failed to pass regex filter (regex version: %s)"

    .line 340
    .line 341
    invoke-interface {v2, v7, v9}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 342
    .line 343
    .line 344
    goto :goto_5

    .line 345
    :cond_8
    move-object/from16 v0, v25

    .line 346
    .line 347
    goto :goto_5

    .line 348
    :cond_9
    move-object/from16 v40, v0

    .line 349
    .line 350
    move-object/from16 v39, v2

    .line 351
    .line 352
    move-object/from16 v38, v7

    .line 353
    .line 354
    move-object/from16 v0, v25

    .line 355
    .line 356
    sget-object v2, Lhfe;->a:Lxhg;

    .line 357
    .line 358
    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    .line 359
    .line 360
    .line 361
    move-result-object v2

    .line 362
    check-cast v2, Lxhd;

    .line 363
    .line 364
    const/16 v7, 0x8d

    .line 365
    .line 366
    invoke-interface {v2, v0, v13, v7, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 367
    .line 368
    .line 369
    move-result-object v2

    .line 370
    check-cast v2, Lxhd;

    .line 371
    .line 372
    const-string v7, "SmartEdit: Regex version is empty"

    .line 373
    .line 374
    invoke-interface {v2, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 375
    .line 376
    .line 377
    :goto_5
    move/from16 v27, v16

    .line 378
    .line 379
    move-object/from16 v29, v26

    .line 380
    .line 381
    :goto_6
    invoke-virtual {v11}, Ljava/lang/String;->isEmpty()Z

    .line 382
    .line 383
    .line 384
    move-result v2

    .line 385
    if-nez v2, :cond_c

    .line 386
    .line 387
    iget-object v2, v1, Lhfe;->d:Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/Interpreter;

    .line 388
    .line 389
    if-nez v2, :cond_a

    .line 390
    .line 391
    sget-object v2, Lhfu;->a:Lhfu;

    .line 392
    .line 393
    goto :goto_7

    .line 394
    :cond_a
    invoke-static {v15, v11}, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/Interpreter;->a(Ljava/lang/String;Ljava/lang/String;)Lhfu;

    .line 395
    .line 396
    .line 397
    move-result-object v2

    .line 398
    :goto_7
    iget v7, v2, Lhfu;->b:I

    .line 399
    .line 400
    const/4 v11, 0x1

    .line 401
    if-ne v7, v11, :cond_d

    .line 402
    .line 403
    if-ne v7, v11, :cond_b

    .line 404
    .line 405
    iget-object v2, v2, Lhfu;->c:Ljava/lang/Object;

    .line 406
    .line 407
    check-cast v2, Lhft;

    .line 408
    .line 409
    goto :goto_8

    .line 410
    :cond_b
    sget-object v2, Lhft;->a:Lhft;

    .line 411
    .line 412
    :goto_8
    iget-boolean v2, v2, Lhft;->c:Z

    .line 413
    .line 414
    if-eqz v2, :cond_d

    .line 415
    .line 416
    const/16 v28, 0x1

    .line 417
    .line 418
    goto :goto_9

    .line 419
    :cond_c
    sget-object v2, Lhfe;->a:Lxhg;

    .line 420
    .line 421
    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    .line 422
    .line 423
    .line 424
    move-result-object v2

    .line 425
    check-cast v2, Lxhd;

    .line 426
    .line 427
    const/16 v7, 0x9a

    .line 428
    .line 429
    invoke-interface {v2, v0, v13, v7, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 430
    .line 431
    .line 432
    move-result-object v2

    .line 433
    check-cast v2, Lxhd;

    .line 434
    .line 435
    const-string v7, "SmartEdit: strict regex version is empty"

    .line 436
    .line 437
    invoke-interface {v2, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 438
    .line 439
    .line 440
    :cond_d
    move/from16 v28, v16

    .line 441
    .line 442
    :goto_9
    invoke-virtual {v15}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 443
    .line 444
    .line 445
    move-result-object v2

    .line 446
    sget-object v7, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 447
    .line 448
    invoke-virtual {v2, v7}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 449
    .line 450
    .line 451
    move-result-object v2

    .line 452
    sget-object v7, Labbf;->b:Labbf;

    .line 453
    .line 454
    iget-object v11, v1, Lhfe;->d:Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/Interpreter;

    .line 455
    .line 456
    move-object/from16 v25, v7

    .line 457
    .line 458
    if-nez v11, :cond_e

    .line 459
    .line 460
    sget-object v11, Lhfx;->a:Lhfx;

    .line 461
    .line 462
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    .line 463
    .line 464
    .line 465
    move-result-object v11

    .line 466
    sget-object v18, Lhfv;->a:Lhfv;

    .line 467
    .line 468
    invoke-virtual/range {v18 .. v18}, Laaxe;->n()Laawz;

    .line 469
    .line 470
    .line 471
    move-result-object v7

    .line 472
    invoke-virtual {v7}, Laawz;->O()V

    .line 473
    .line 474
    .line 475
    move-object/from16 v31, v9

    .line 476
    .line 477
    iget-object v9, v7, Laawz;->b:Laaxe;

    .line 478
    .line 479
    check-cast v9, Lhfv;

    .line 480
    .line 481
    move-object/from16 v18, v7

    .line 482
    .line 483
    const/4 v7, 0x3

    .line 484
    iput v7, v9, Lhfv;->c:I

    .line 485
    .line 486
    iget v7, v9, Lhfv;->b:I

    .line 487
    .line 488
    const/16 v20, 0x1

    .line 489
    .line 490
    or-int/lit8 v7, v7, 0x1

    .line 491
    .line 492
    iput v7, v9, Lhfv;->b:I

    .line 493
    .line 494
    invoke-virtual {v11}, Laawz;->O()V

    .line 495
    .line 496
    .line 497
    iget-object v7, v11, Laawz;->b:Laaxe;

    .line 498
    .line 499
    check-cast v7, Lhfx;

    .line 500
    .line 501
    invoke-virtual/range {v18 .. v18}, Laawz;->J()Laaxe;

    .line 502
    .line 503
    .line 504
    move-result-object v9

    .line 505
    check-cast v9, Lhfv;

    .line 506
    .line 507
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 508
    .line 509
    .line 510
    iput-object v9, v7, Lhfx;->c:Ljava/lang/Object;

    .line 511
    .line 512
    const/4 v9, 0x2

    .line 513
    iput v9, v7, Lhfx;->b:I

    .line 514
    .line 515
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    .line 516
    .line 517
    .line 518
    move-result-object v7

    .line 519
    check-cast v7, Lhfx;

    .line 520
    .line 521
    move-object/from16 v41, v6

    .line 522
    .line 523
    goto :goto_a

    .line 524
    :cond_e
    move-object/from16 v41, v6

    .line 525
    .line 526
    move-object/from16 v31, v9

    .line 527
    .line 528
    iget-wide v6, v11, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/Interpreter;->a:J

    .line 529
    .line 530
    cmp-long v9, v6, v18

    .line 531
    .line 532
    if-nez v9, :cond_f

    .line 533
    .line 534
    sget-object v6, Lhfx;->a:Lhfx;

    .line 535
    .line 536
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 537
    .line 538
    .line 539
    move-result-object v6

    .line 540
    sget-object v7, Lhfv;->a:Lhfv;

    .line 541
    .line 542
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 543
    .line 544
    .line 545
    move-result-object v7

    .line 546
    invoke-virtual {v7}, Laawz;->O()V

    .line 547
    .line 548
    .line 549
    iget-object v9, v7, Laawz;->b:Laaxe;

    .line 550
    .line 551
    check-cast v9, Lhfv;

    .line 552
    .line 553
    const/4 v11, 0x3

    .line 554
    iput v11, v9, Lhfv;->c:I

    .line 555
    .line 556
    iget v11, v9, Lhfv;->b:I

    .line 557
    .line 558
    const/16 v20, 0x1

    .line 559
    .line 560
    or-int/lit8 v11, v11, 0x1

    .line 561
    .line 562
    iput v11, v9, Lhfv;->b:I

    .line 563
    .line 564
    invoke-virtual {v6}, Laawz;->O()V

    .line 565
    .line 566
    .line 567
    iget-object v9, v6, Laawz;->b:Laaxe;

    .line 568
    .line 569
    check-cast v9, Lhfx;

    .line 570
    .line 571
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 572
    .line 573
    .line 574
    move-result-object v7

    .line 575
    check-cast v7, Lhfv;

    .line 576
    .line 577
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 578
    .line 579
    .line 580
    iput-object v7, v9, Lhfx;->c:Ljava/lang/Object;

    .line 581
    .line 582
    const/4 v7, 0x2

    .line 583
    iput v7, v9, Lhfx;->b:I

    .line 584
    .line 585
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 586
    .line 587
    .line 588
    move-result-object v6

    .line 589
    move-object v7, v6

    .line 590
    check-cast v7, Lhfx;

    .line 591
    .line 592
    goto :goto_a

    .line 593
    :cond_f
    invoke-static {v6, v7, v14, v2}, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/Interpreter;->nativeInterpret(JLjava/lang/String;Ljava/lang/String;)[B

    .line 594
    .line 595
    .line 596
    move-result-object v6

    .line 597
    :try_start_0
    sget-object v7, Lhfx;->a:Lhfx;

    .line 598
    .line 599
    invoke-static {v7, v6}, Laaxe;->u(Laaxe;[B)Laaxe;

    .line 600
    .line 601
    .line 602
    move-result-object v6

    .line 603
    move-object v7, v6

    .line 604
    check-cast v7, Lhfx;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 605
    .line 606
    :goto_a
    const/4 v6, 0x2

    .line 607
    goto :goto_b

    .line 608
    :catch_0
    sget-object v6, Lhfv;->a:Lhfv;

    .line 609
    .line 610
    sget-object v7, Lhfx;->a:Lhfx;

    .line 611
    .line 612
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 613
    .line 614
    .line 615
    move-result-object v7

    .line 616
    invoke-virtual {v7}, Laawz;->O()V

    .line 617
    .line 618
    .line 619
    iget-object v9, v7, Laawz;->b:Laaxe;

    .line 620
    .line 621
    check-cast v9, Lhfx;

    .line 622
    .line 623
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 624
    .line 625
    .line 626
    iput-object v6, v9, Lhfx;->c:Ljava/lang/Object;

    .line 627
    .line 628
    const/4 v6, 0x2

    .line 629
    iput v6, v9, Lhfx;->b:I

    .line 630
    .line 631
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 632
    .line 633
    .line 634
    move-result-object v7

    .line 635
    check-cast v7, Lhfx;

    .line 636
    .line 637
    :goto_b
    iget v9, v7, Lhfx;->b:I

    .line 638
    .line 639
    if-ne v9, v6, :cond_1b

    .line 640
    .line 641
    sget-object v6, Lhfe;->a:Lxhg;

    .line 642
    .line 643
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 644
    .line 645
    .line 646
    move-result-object v6

    .line 647
    check-cast v6, Lxhd;

    .line 648
    .line 649
    const/16 v9, 0xb4

    .line 650
    .line 651
    invoke-interface {v6, v0, v13, v9, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 652
    .line 653
    .line 654
    move-result-object v0

    .line 655
    check-cast v0, Lxhd;

    .line 656
    .line 657
    const-string v6, "ParserInterpreter returns an error; proceeding to ML classifier"

    .line 658
    .line 659
    invoke-interface {v0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 660
    .line 661
    .line 662
    iget-object v0, v1, Lhfe;->e:Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;

    .line 663
    .line 664
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->b()Z

    .line 665
    .line 666
    .line 667
    move-result v6

    .line 668
    const-string v9, "classifyIntent"

    .line 669
    .line 670
    const-string v12, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier"

    .line 671
    .line 672
    const-string v13, "MobileBertIntentClassifier.java"

    .line 673
    .line 674
    if-nez v6, :cond_10

    .line 675
    .line 676
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->a:Lxhg;

    .line 677
    .line 678
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 679
    .line 680
    .line 681
    move-result-object v0

    .line 682
    check-cast v0, Lxhd;

    .line 683
    .line 684
    const/16 v2, 0xbc

    .line 685
    .line 686
    invoke-interface {v0, v12, v9, v2, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 687
    .line 688
    .line 689
    move-result-object v0

    .line 690
    check-cast v0, Lxhd;

    .line 691
    .line 692
    const-string v2, "MobileBertIntentClassifier is not initialized, therefore a default CONTINUATION intent is being returned."

    .line 693
    .line 694
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 695
    .line 696
    .line 697
    sget-object v0, Labbf;->i:Labbf;

    .line 698
    .line 699
    sget-object v2, Lxei;->b:Lwze;

    .line 700
    .line 701
    sget-object v6, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 702
    .line 703
    const/4 v11, 0x0

    .line 704
    invoke-static {v0, v11, v2, v6}, Lhfl;->a(Labbf;FLwze;Lj$/time/Duration;)Lhfl;

    .line 705
    .line 706
    .line 707
    move-result-object v0

    .line 708
    goto :goto_d

    .line 709
    :cond_10
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 710
    .line 711
    .line 712
    move-result-object v6

    .line 713
    sget-object v11, Lovx;->p:Lomh;

    .line 714
    .line 715
    invoke-interface {v11}, Lomh;->g()Ljava/lang/Object;

    .line 716
    .line 717
    .line 718
    move-result-object v11

    .line 719
    check-cast v11, Ljava/lang/Boolean;

    .line 720
    .line 721
    invoke-virtual {v11}, Ljava/lang/Boolean;->booleanValue()Z

    .line 722
    .line 723
    .line 724
    move-result v11

    .line 725
    if-eqz v11, :cond_11

    .line 726
    .line 727
    invoke-virtual {v0, v14, v10}, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->c(Ljava/lang/String;Ljava/lang/String;)Lwrk;

    .line 728
    .line 729
    .line 730
    move-result-object v2

    .line 731
    goto :goto_c

    .line 732
    :cond_11
    invoke-virtual {v0, v14, v2}, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->c(Ljava/lang/String;Ljava/lang/String;)Lwrk;

    .line 733
    .line 734
    .line 735
    move-result-object v2

    .line 736
    :goto_c
    invoke-virtual {v2}, Lwrk;->f()Z

    .line 737
    .line 738
    .line 739
    move-result v10

    .line 740
    if-nez v10, :cond_12

    .line 741
    .line 742
    sget-object v0, Labbf;->i:Labbf;

    .line 743
    .line 744
    sget-object v2, Lxei;->b:Lwze;

    .line 745
    .line 746
    sget-object v6, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 747
    .line 748
    const/4 v11, 0x0

    .line 749
    invoke-static {v0, v11, v2, v6}, Lhfl;->a(Labbf;FLwze;Lj$/time/Duration;)Lhfl;

    .line 750
    .line 751
    .line 752
    move-result-object v0

    .line 753
    :goto_d
    move-object/from16 v18, v7

    .line 754
    .line 755
    goto/16 :goto_11

    .line 756
    .line 757
    :cond_12
    invoke-virtual {v2}, Lwrk;->b()Ljava/lang/Object;

    .line 758
    .line 759
    .line 760
    move-result-object v2

    .line 761
    new-instance v10, Lwza;

    .line 762
    .line 763
    const/4 v11, 0x4

    .line 764
    invoke-direct {v10, v11}, Lwza;-><init>(I)V

    .line 765
    .line 766
    .line 767
    move/from16 v11, v16

    .line 768
    .line 769
    :goto_e
    move-object v14, v2

    .line 770
    check-cast v14, [F

    .line 771
    .line 772
    move-object/from16 v19, v2

    .line 773
    .line 774
    array-length v2, v14

    .line 775
    if-ge v11, v2, :cond_14

    .line 776
    .line 777
    invoke-static {v11}, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->d(I)Labbf;

    .line 778
    .line 779
    .line 780
    move-result-object v2

    .line 781
    move/from16 v20, v11

    .line 782
    .line 783
    sget-object v11, Labbf;->a:Labbf;

    .line 784
    .line 785
    if-eq v2, v11, :cond_13

    .line 786
    .line 787
    aget v11, v14, v20

    .line 788
    .line 789
    invoke-static {v11}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 790
    .line 791
    .line 792
    move-result-object v11

    .line 793
    invoke-virtual {v10, v2, v11}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 794
    .line 795
    .line 796
    :cond_13
    add-int/lit8 v11, v20, 0x1

    .line 797
    .line 798
    move-object/from16 v2, v19

    .line 799
    .line 800
    goto :goto_e

    .line 801
    :cond_14
    const/4 v11, 0x1

    .line 802
    invoke-virtual {v10, v11}, Lwza;->f(Z)Lwze;

    .line 803
    .line 804
    .line 805
    move-result-object v10

    .line 806
    sget-object v18, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->a:Lxhg;

    .line 807
    .line 808
    invoke-virtual/range {v18 .. v18}, Lxgw;->b()Lxhu;

    .line 809
    .line 810
    .line 811
    move-result-object v18

    .line 812
    move-object/from16 v11, v18

    .line 813
    .line 814
    check-cast v11, Lxhd;

    .line 815
    .line 816
    move-object/from16 v18, v14

    .line 817
    .line 818
    const/16 v14, 0xd3

    .line 819
    .line 820
    invoke-interface {v11, v12, v9, v14, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 821
    .line 822
    .line 823
    move-result-object v9

    .line 824
    check-cast v9, Lxhd;

    .line 825
    .line 826
    invoke-static/range {v18 .. v18}, Ljava/util/Arrays;->toString([F)Ljava/lang/String;

    .line 827
    .line 828
    .line 829
    move-result-object v11

    .line 830
    const-string v12, "Done calling interpreter, outputs = %s"

    .line 831
    .line 832
    invoke-interface {v9, v12, v11}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 833
    .line 834
    .line 835
    sget-object v9, Labbf;->b:Labbf;

    .line 836
    .line 837
    const/16 v23, 0x0

    .line 838
    .line 839
    invoke-static/range {v23 .. v23}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 840
    .line 841
    .line 842
    move-result-object v11

    .line 843
    invoke-virtual {v10, v9, v11}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 844
    .line 845
    .line 846
    move-result-object v12

    .line 847
    check-cast v12, Ljava/lang/Float;

    .line 848
    .line 849
    invoke-virtual {v12}, Ljava/lang/Float;->floatValue()F

    .line 850
    .line 851
    .line 852
    move-result v12

    .line 853
    sget-object v13, Labbf;->i:Labbf;

    .line 854
    .line 855
    invoke-virtual {v10, v13, v11}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 856
    .line 857
    .line 858
    move-result-object v11

    .line 859
    check-cast v11, Ljava/lang/Float;

    .line 860
    .line 861
    invoke-virtual {v11}, Ljava/lang/Float;->floatValue()F

    .line 862
    .line 863
    .line 864
    const/high16 v11, -0x800000    # Float.NEGATIVE_INFINITY

    .line 865
    .line 866
    move v13, v11

    .line 867
    move v14, v13

    .line 868
    move/from16 v11, v16

    .line 869
    .line 870
    move/from16 v19, v11

    .line 871
    .line 872
    move/from16 v23, v19

    .line 873
    .line 874
    :goto_f
    if-ge v11, v2, :cond_18

    .line 875
    .line 876
    aget v24, v18, v11

    .line 877
    .line 878
    cmpl-float v25, v24, v13

    .line 879
    .line 880
    if-lez v25, :cond_15

    .line 881
    .line 882
    move/from16 v19, v11

    .line 883
    .line 884
    move/from16 v13, v24

    .line 885
    .line 886
    :cond_15
    move/from16 v20, v2

    .line 887
    .line 888
    const/4 v2, 0x1

    .line 889
    if-eq v11, v2, :cond_16

    .line 890
    .line 891
    move v2, v11

    .line 892
    cmpl-float v25, v24, v14

    .line 893
    .line 894
    if-lez v25, :cond_17

    .line 895
    .line 896
    move/from16 v23, v2

    .line 897
    .line 898
    move/from16 v14, v24

    .line 899
    .line 900
    goto :goto_10

    .line 901
    :cond_16
    move v2, v11

    .line 902
    :cond_17
    :goto_10
    add-int/lit8 v2, v2, 0x1

    .line 903
    .line 904
    move v11, v2

    .line 905
    move/from16 v2, v20

    .line 906
    .line 907
    goto :goto_f

    .line 908
    :cond_18
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 909
    .line 910
    .line 911
    move-result-object v2

    .line 912
    invoke-static {v6, v2}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 913
    .line 914
    .line 915
    move-result-object v2

    .line 916
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->d:Lwrk;

    .line 917
    .line 918
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 919
    .line 920
    .line 921
    move-result v6

    .line 922
    move-object/from16 v18, v7

    .line 923
    .line 924
    if-eqz v6, :cond_1a

    .line 925
    .line 926
    float-to-double v6, v12

    .line 927
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 928
    .line 929
    .line 930
    move-result-object v0

    .line 931
    check-cast v0, Ljava/lang/Double;

    .line 932
    .line 933
    invoke-virtual {v0}, Ljava/lang/Double;->doubleValue()D

    .line 934
    .line 935
    .line 936
    move-result-wide v19

    .line 937
    cmpl-double v0, v6, v19

    .line 938
    .line 939
    if-lez v0, :cond_19

    .line 940
    .line 941
    invoke-static {v9, v12, v10, v2}, Lhfl;->a(Labbf;FLwze;Lj$/time/Duration;)Lhfl;

    .line 942
    .line 943
    .line 944
    move-result-object v0

    .line 945
    goto :goto_11

    .line 946
    :cond_19
    invoke-static/range {v23 .. v23}, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->d(I)Labbf;

    .line 947
    .line 948
    .line 949
    move-result-object v0

    .line 950
    invoke-static {v0, v14, v10, v2}, Lhfl;->a(Labbf;FLwze;Lj$/time/Duration;)Lhfl;

    .line 951
    .line 952
    .line 953
    move-result-object v0

    .line 954
    goto :goto_11

    .line 955
    :cond_1a
    invoke-static/range {v19 .. v19}, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->d(I)Labbf;

    .line 956
    .line 957
    .line 958
    move-result-object v0

    .line 959
    invoke-static {v0, v13, v10, v2}, Lhfl;->a(Labbf;FLwze;Lj$/time/Duration;)Lhfl;

    .line 960
    .line 961
    .line 962
    move-result-object v0

    .line 963
    :goto_11
    iget-object v2, v0, Lhfl;->i:Lwze;

    .line 964
    .line 965
    invoke-virtual {v5, v2}, Lwza;->j(Ljava/util/Map;)V

    .line 966
    .line 967
    .line 968
    iget-object v7, v0, Lhfl;->a:Labbf;

    .line 969
    .line 970
    iget v0, v0, Lhfl;->h:F

    .line 971
    .line 972
    move-object/from16 v25, v7

    .line 973
    .line 974
    goto :goto_12

    .line 975
    :cond_1b
    move-object/from16 v18, v7

    .line 976
    .line 977
    const/high16 v0, 0x3f800000    # 1.0f

    .line 978
    .line 979
    :goto_12
    move/from16 v32, v0

    .line 980
    .line 981
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 982
    .line 983
    .line 984
    move-result-object v0

    .line 985
    invoke-static {v3, v0}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 986
    .line 987
    .line 988
    move-result-object v34

    .line 989
    iget-boolean v0, v1, Lhfe;->b:Z

    .line 990
    .line 991
    sget-object v2, Labbe;->a:Labbe;

    .line 992
    .line 993
    if-eqz v0, :cond_1c

    .line 994
    .line 995
    iget-object v0, v1, Lhfe;->c:Ljava/lang/String;

    .line 996
    .line 997
    iget-object v2, v1, Lhfe;->f:Ljava/lang/String;

    .line 998
    .line 999
    invoke-static {v15, v0, v2}, Lcom/google/android/apps/inputmethod/libs/genaivoice/rewrite/RewriteCommands;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Z

    .line 1000
    .line 1001
    .line 1002
    move-result v2

    .line 1003
    iget-object v1, v1, Lhfe;->f:Ljava/lang/String;

    .line 1004
    .line 1005
    invoke-static {v15, v0, v1}, Lcom/google/android/apps/inputmethod/libs/genaivoice/rewrite/RewriteCommands;->a(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Labbe;

    .line 1006
    .line 1007
    .line 1008
    move-result-object v0

    .line 1009
    move/from16 v30, v2

    .line 1010
    .line 1011
    move-object v2, v0

    .line 1012
    goto :goto_13

    .line 1013
    :cond_1c
    move/from16 v30, v16

    .line 1014
    .line 1015
    :goto_13
    const/4 v11, 0x1

    .line 1016
    invoke-virtual {v5, v11}, Lwza;->f(Z)Lwze;

    .line 1017
    .line 1018
    .line 1019
    move-result-object v33

    .line 1020
    move-object/from16 v7, v18

    .line 1021
    .line 1022
    iget v0, v7, Lhfx;->b:I

    .line 1023
    .line 1024
    if-ne v0, v11, :cond_1e

    .line 1025
    .line 1026
    if-ne v0, v11, :cond_1d

    .line 1027
    .line 1028
    iget-object v0, v7, Lhfx;->c:Ljava/lang/Object;

    .line 1029
    .line 1030
    check-cast v0, Lhfw;

    .line 1031
    .line 1032
    goto :goto_14

    .line 1033
    :cond_1d
    sget-object v0, Lhfw;->a:Lhfw;

    .line 1034
    .line 1035
    :goto_14
    iget-object v0, v0, Lhfw;->b:Ljava/lang/String;

    .line 1036
    .line 1037
    invoke-static {v0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 1038
    .line 1039
    .line 1040
    move-result-object v0

    .line 1041
    goto :goto_15

    .line 1042
    :cond_1e
    sget-object v0, Lwpr;->a:Lwpr;

    .line 1043
    .line 1044
    :goto_15
    move-object/from16 v35, v0

    .line 1045
    .line 1046
    new-instance v24, Lhfl;

    .line 1047
    .line 1048
    move-object/from16 v26, v31

    .line 1049
    .line 1050
    move-object/from16 v31, v2

    .line 1051
    .line 1052
    invoke-direct/range {v24 .. v35}, Lhfl;-><init>(Labbf;Ljava/lang/String;ZZLabbd;ZLabbe;FLwze;Lj$/time/Duration;Lwrk;)V

    .line 1053
    .line 1054
    .line 1055
    move-object/from16 v1, v24

    .line 1056
    .line 1057
    goto :goto_17

    .line 1058
    :cond_1f
    move-object/from16 v40, v0

    .line 1059
    .line 1060
    move-object/from16 v39, v2

    .line 1061
    .line 1062
    move-object/from16 v37, v3

    .line 1063
    .line 1064
    move-object/from16 v36, v5

    .line 1065
    .line 1066
    move-object/from16 v41, v6

    .line 1067
    .line 1068
    move-object/from16 v38, v7

    .line 1069
    .line 1070
    sget-object v0, Lovx;->j:Lomh;

    .line 1071
    .line 1072
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 1073
    .line 1074
    .line 1075
    move-result-object v0

    .line 1076
    move-object/from16 v25, v0

    .line 1077
    .line 1078
    check-cast v25, Ljava/lang/String;

    .line 1079
    .line 1080
    invoke-static {}, Lhes;->g()Z

    .line 1081
    .line 1082
    .line 1083
    move-result v0

    .line 1084
    if-eqz v0, :cond_21

    .line 1085
    .line 1086
    iget-object v0, v1, Lhfe;->c:Ljava/lang/String;

    .line 1087
    .line 1088
    iget-object v2, v1, Lhfe;->f:Ljava/lang/String;

    .line 1089
    .line 1090
    invoke-static {v15, v0, v2}, Lcom/google/android/apps/inputmethod/libs/genaivoice/rewrite/RewriteCommands;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Z

    .line 1091
    .line 1092
    .line 1093
    move-result v29

    .line 1094
    iget-object v1, v1, Lhfe;->f:Ljava/lang/String;

    .line 1095
    .line 1096
    invoke-static {v15, v0, v1}, Lcom/google/android/apps/inputmethod/libs/genaivoice/rewrite/RewriteCommands;->a(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Labbe;

    .line 1097
    .line 1098
    .line 1099
    move-result-object v0

    .line 1100
    sget-object v1, Labbf;->i:Labbf;

    .line 1101
    .line 1102
    sget-object v2, Labbe;->b:Labbe;

    .line 1103
    .line 1104
    if-eq v0, v2, :cond_20

    .line 1105
    .line 1106
    sget-object v1, Labbf;->e:Labbf;

    .line 1107
    .line 1108
    :cond_20
    move-object/from16 v24, v1

    .line 1109
    .line 1110
    sget-object v28, Labbd;->a:Labbd;

    .line 1111
    .line 1112
    sget-object v32, Lxei;->b:Lwze;

    .line 1113
    .line 1114
    sget-object v33, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 1115
    .line 1116
    sget-object v34, Lwpr;->a:Lwpr;

    .line 1117
    .line 1118
    new-instance v23, Lhfl;

    .line 1119
    .line 1120
    const/16 v27, 0x0

    .line 1121
    .line 1122
    const/high16 v31, 0x3f800000    # 1.0f

    .line 1123
    .line 1124
    const/16 v26, 0x0

    .line 1125
    .line 1126
    move-object/from16 v30, v0

    .line 1127
    .line 1128
    invoke-direct/range {v23 .. v34}, Lhfl;-><init>(Labbf;Ljava/lang/String;ZZLabbd;ZLabbe;FLwze;Lj$/time/Duration;Lwrk;)V

    .line 1129
    .line 1130
    .line 1131
    goto :goto_16

    .line 1132
    :cond_21
    sget-object v24, Labbf;->i:Labbf;

    .line 1133
    .line 1134
    sget-object v28, Labbd;->a:Labbd;

    .line 1135
    .line 1136
    sget-object v30, Labbe;->a:Labbe;

    .line 1137
    .line 1138
    sget-object v32, Lxei;->b:Lwze;

    .line 1139
    .line 1140
    sget-object v33, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 1141
    .line 1142
    sget-object v34, Lwpr;->a:Lwpr;

    .line 1143
    .line 1144
    new-instance v23, Lhfl;

    .line 1145
    .line 1146
    const/16 v29, 0x0

    .line 1147
    .line 1148
    const/high16 v31, 0x3f800000    # 1.0f

    .line 1149
    .line 1150
    const/16 v26, 0x0

    .line 1151
    .line 1152
    const/16 v27, 0x0

    .line 1153
    .line 1154
    invoke-direct/range {v23 .. v34}, Lhfl;-><init>(Labbf;Ljava/lang/String;ZZLabbd;ZLabbe;FLwze;Lj$/time/Duration;Lwrk;)V

    .line 1155
    .line 1156
    .line 1157
    :goto_16
    move-object/from16 v1, v23

    .line 1158
    .line 1159
    :goto_17
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 1160
    .line 1161
    .line 1162
    move-result-object v0

    .line 1163
    invoke-static {v8, v0}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 1164
    .line 1165
    .line 1166
    move-result-object v0

    .line 1167
    invoke-virtual/range {v21 .. v21}, Lxgw;->b()Lxhu;

    .line 1168
    .line 1169
    .line 1170
    move-result-object v2

    .line 1171
    check-cast v2, Lxhd;

    .line 1172
    .line 1173
    const/16 v3, 0x263

    .line 1174
    .line 1175
    move-object/from16 v5, v40

    .line 1176
    .line 1177
    move-object/from16 v6, v41

    .line 1178
    .line 1179
    invoke-interface {v2, v4, v5, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1180
    .line 1181
    .line 1182
    move-result-object v2

    .line 1183
    check-cast v2, Lxhd;

    .line 1184
    .line 1185
    const-string v3, "SmartEdit intent classifier call latency: %s"

    .line 1186
    .line 1187
    invoke-interface {v2, v3, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1188
    .line 1189
    .line 1190
    goto :goto_18

    .line 1191
    :cond_22
    move-object/from16 v39, v2

    .line 1192
    .line 1193
    move-object/from16 v37, v3

    .line 1194
    .line 1195
    move-object/from16 v36, v5

    .line 1196
    .line 1197
    move-object/from16 v38, v7

    .line 1198
    .line 1199
    sget-object v24, Labbf;->i:Labbf;

    .line 1200
    .line 1201
    sget-object v28, Labbd;->a:Labbd;

    .line 1202
    .line 1203
    sget-object v30, Labbe;->a:Labbe;

    .line 1204
    .line 1205
    sget-object v32, Lxei;->b:Lwze;

    .line 1206
    .line 1207
    sget-object v33, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 1208
    .line 1209
    sget-object v34, Lwpr;->a:Lwpr;

    .line 1210
    .line 1211
    new-instance v23, Lhfl;

    .line 1212
    .line 1213
    const/16 v29, 0x0

    .line 1214
    .line 1215
    const/16 v31, 0x0

    .line 1216
    .line 1217
    const-string v25, ""

    .line 1218
    .line 1219
    const/16 v26, 0x0

    .line 1220
    .line 1221
    const/16 v27, 0x0

    .line 1222
    .line 1223
    invoke-direct/range {v23 .. v34}, Lhfl;-><init>(Labbf;Ljava/lang/String;ZZLabbd;ZLabbe;FLwze;Lj$/time/Duration;Lwrk;)V

    .line 1224
    .line 1225
    .line 1226
    move-object/from16 v1, v23

    .line 1227
    .line 1228
    :goto_18
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 1229
    .line 1230
    .line 1231
    move-result-object v0

    .line 1232
    move-object/from16 v2, v17

    .line 1233
    .line 1234
    invoke-static {v2, v0}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 1235
    .line 1236
    .line 1237
    move-result-object v0

    .line 1238
    move-object/from16 v2, v39

    .line 1239
    .line 1240
    invoke-interface {v2, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1241
    .line 1242
    .line 1243
    move-object/from16 v0, v38

    .line 1244
    .line 1245
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1246
    .line 1247
    .line 1248
    move-object v7, v0

    .line 1249
    move-object/from16 v1, v21

    .line 1250
    .line 1251
    move-object/from16 v8, v22

    .line 1252
    .line 1253
    move-object/from16 v5, v36

    .line 1254
    .line 1255
    move-object/from16 v3, v37

    .line 1256
    .line 1257
    move-object/from16 v0, p0

    .line 1258
    .line 1259
    goto/16 :goto_0

    .line 1260
    .line 1261
    :cond_23
    move-object/from16 v21, v1

    .line 1262
    .line 1263
    move-object/from16 v37, v3

    .line 1264
    .line 1265
    move-object/from16 v36, v5

    .line 1266
    .line 1267
    move-object v0, v7

    .line 1268
    const/16 v16, 0x0

    .line 1269
    .line 1270
    iget-object v1, v9, Lhez;->f:Lqhw;

    .line 1271
    .line 1272
    sget-object v3, Lisg;->b:Lisg;

    .line 1273
    .line 1274
    const/4 v11, 0x1

    .line 1275
    new-array v5, v11, [Ljava/lang/Object;

    .line 1276
    .line 1277
    aput-object v2, v5, v16

    .line 1278
    .line 1279
    invoke-interface {v1, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1280
    .line 1281
    .line 1282
    new-instance v1, Ljava/util/ArrayList;

    .line 1283
    .line 1284
    invoke-interface/range {v37 .. v37}, Ljava/util/List;->size()I

    .line 1285
    .line 1286
    .line 1287
    move-result v2

    .line 1288
    const/4 v3, 0x0

    .line 1289
    invoke-static {v2, v3}, Ljava/util/Collections;->nCopies(ILjava/lang/Object;)Ljava/util/List;

    .line 1290
    .line 1291
    .line 1292
    move-result-object v2

    .line 1293
    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 1294
    .line 1295
    .line 1296
    move/from16 v2, v16

    .line 1297
    .line 1298
    :goto_19
    invoke-interface/range {v37 .. v37}, Ljava/util/List;->size()I

    .line 1299
    .line 1300
    .line 1301
    move-result v3

    .line 1302
    if-ge v2, v3, :cond_26

    .line 1303
    .line 1304
    move-object/from16 v3, v37

    .line 1305
    .line 1306
    invoke-interface {v3, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1307
    .line 1308
    .line 1309
    move-result-object v5

    .line 1310
    check-cast v5, Lhgl;

    .line 1311
    .line 1312
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1313
    .line 1314
    .line 1315
    move-result-object v7

    .line 1316
    check-cast v7, Lhfl;

    .line 1317
    .line 1318
    iget-object v8, v9, Lhez;->m:Lhfc;

    .line 1319
    .line 1320
    invoke-virtual {v8, v7}, Lhfc;->a(Lhfl;)Lheq;

    .line 1321
    .line 1322
    .line 1323
    move-result-object v8

    .line 1324
    invoke-interface {v1, v2, v8}, Ljava/util/List;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 1325
    .line 1326
    .line 1327
    sget-object v10, Lheq;->e:Lheq;

    .line 1328
    .line 1329
    if-ne v8, v10, :cond_25

    .line 1330
    .line 1331
    iget-object v10, v7, Lhfl;->a:Labbf;

    .line 1332
    .line 1333
    sget-object v11, Labbf;->e:Labbf;

    .line 1334
    .line 1335
    if-ne v10, v11, :cond_24

    .line 1336
    .line 1337
    iget-object v10, v7, Lhfl;->g:Labbe;

    .line 1338
    .line 1339
    sget-object v11, Labbe;->b:Labbe;

    .line 1340
    .line 1341
    if-eq v10, v11, :cond_25

    .line 1342
    .line 1343
    :cond_24
    invoke-virtual/range {v21 .. v21}, Lxgw;->b()Lxhu;

    .line 1344
    .line 1345
    .line 1346
    move-result-object v0

    .line 1347
    check-cast v0, Lxhd;

    .line 1348
    .line 1349
    const/16 v1, 0x17e

    .line 1350
    .line 1351
    move-object/from16 v10, v36

    .line 1352
    .line 1353
    invoke-interface {v0, v4, v10, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1354
    .line 1355
    .line 1356
    move-result-object v0

    .line 1357
    check-cast v0, Lxhd;

    .line 1358
    .line 1359
    const-string v1, "SmartEdit non-ambiguous SmartEditCommand [SDG]"

    .line 1360
    .line 1361
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1362
    .line 1363
    .line 1364
    invoke-virtual {v9, v7, v5, v8}, Lhez;->c(Lhfl;Lhgl;Lheq;)V

    .line 1365
    .line 1366
    .line 1367
    goto :goto_1b

    .line 1368
    :cond_25
    move-object/from16 v10, v36

    .line 1369
    .line 1370
    add-int/lit8 v2, v2, 0x1

    .line 1371
    .line 1372
    move-object/from16 v37, v3

    .line 1373
    .line 1374
    move-object/from16 v36, v10

    .line 1375
    .line 1376
    goto :goto_19

    .line 1377
    :cond_26
    move-object/from16 v10, v36

    .line 1378
    .line 1379
    move-object/from16 v3, v37

    .line 1380
    .line 1381
    move/from16 v2, v16

    .line 1382
    .line 1383
    :goto_1a
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 1384
    .line 1385
    .line 1386
    move-result v5

    .line 1387
    if-ge v2, v5, :cond_29

    .line 1388
    .line 1389
    invoke-interface {v3, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1390
    .line 1391
    .line 1392
    move-result-object v5

    .line 1393
    check-cast v5, Lhgl;

    .line 1394
    .line 1395
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1396
    .line 1397
    .line 1398
    move-result-object v7

    .line 1399
    check-cast v7, Lhfl;

    .line 1400
    .line 1401
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1402
    .line 1403
    .line 1404
    move-result-object v8

    .line 1405
    check-cast v8, Lheq;

    .line 1406
    .line 1407
    if-nez v8, :cond_27

    .line 1408
    .line 1409
    iget-object v8, v9, Lhez;->m:Lhfc;

    .line 1410
    .line 1411
    invoke-virtual {v8, v7}, Lhfc;->a(Lhfl;)Lheq;

    .line 1412
    .line 1413
    .line 1414
    move-result-object v8

    .line 1415
    :cond_27
    sget-object v11, Lheq;->b:Lheq;

    .line 1416
    .line 1417
    if-eq v8, v11, :cond_28

    .line 1418
    .line 1419
    sget-object v11, Lheq;->c:Lheq;

    .line 1420
    .line 1421
    if-eq v8, v11, :cond_28

    .line 1422
    .line 1423
    add-int/lit8 v2, v2, 0x1

    .line 1424
    .line 1425
    goto :goto_1a

    .line 1426
    :cond_28
    invoke-virtual/range {v21 .. v21}, Lxgw;->b()Lxhu;

    .line 1427
    .line 1428
    .line 1429
    move-result-object v0

    .line 1430
    check-cast v0, Lxhd;

    .line 1431
    .line 1432
    const/16 v1, 0x18d

    .line 1433
    .line 1434
    invoke-interface {v0, v4, v10, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1435
    .line 1436
    .line 1437
    move-result-object v0

    .line 1438
    check-cast v0, Lxhd;

    .line 1439
    .line 1440
    const-string v1, "SmartEdit ambiguous SmartEditCommand [SDG]"

    .line 1441
    .line 1442
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1443
    .line 1444
    .line 1445
    invoke-virtual {v9, v7, v5, v8}, Lhez;->c(Lhfl;Lhgl;Lheq;)V

    .line 1446
    .line 1447
    .line 1448
    goto :goto_1b

    .line 1449
    :cond_29
    move/from16 v2, v16

    .line 1450
    .line 1451
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1452
    .line 1453
    .line 1454
    move-result-object v0

    .line 1455
    check-cast v0, Lhfl;

    .line 1456
    .line 1457
    invoke-interface {v3, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1458
    .line 1459
    .line 1460
    move-result-object v3

    .line 1461
    check-cast v3, Lhgl;

    .line 1462
    .line 1463
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1464
    .line 1465
    .line 1466
    move-result-object v1

    .line 1467
    check-cast v1, Lheq;

    .line 1468
    .line 1469
    invoke-virtual {v9, v0, v3, v1}, Lhez;->c(Lhfl;Lhgl;Lheq;)V

    .line 1470
    .line 1471
    .line 1472
    :goto_1b
    return-void
.end method
