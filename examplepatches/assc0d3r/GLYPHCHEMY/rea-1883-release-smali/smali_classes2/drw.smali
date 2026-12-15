.class public final Ldrw;
.super Ldom;
.source "PG"


# virtual methods
.method public final synthetic a(Landroid/os/Bundle;Ljava/util/Set;)Ldon;
    .locals 30

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    const-string v1, "bundle"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    new-instance v2, Ldrx;

    .line 9
    .line 10
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    const-string v1, "titles"

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    if-nez v1, :cond_0

    .line 20
    .line 21
    sget-object v0, Lacuo;->a:Lacuo;

    .line 22
    .line 23
    goto/16 :goto_b

    .line 24
    .line 25
    :cond_0
    const-string v3, "sub_titles"

    .line 26
    .line 27
    invoke-virtual {v0, v3}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    if-nez v3, :cond_1

    .line 32
    .line 33
    sget-object v0, Lacuo;->a:Lacuo;

    .line 34
    .line 35
    goto/16 :goto_b

    .line 36
    .line 37
    :cond_1
    const-string v4, "location_names"

    .line 38
    .line 39
    invoke-virtual {v0, v4}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 40
    .line 41
    .line 42
    move-result-object v4

    .line 43
    if-nez v4, :cond_2

    .line 44
    .line 45
    sget-object v0, Lacuo;->a:Lacuo;

    .line 46
    .line 47
    goto/16 :goto_b

    .line 48
    .line 49
    :cond_2
    const-string v5, "element_types"

    .line 50
    .line 51
    invoke-virtual {v0, v5}, Landroid/os/Bundle;->getIntegerArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 52
    .line 53
    .line 54
    move-result-object v5

    .line 55
    if-nez v5, :cond_3

    .line 56
    .line 57
    sget-object v0, Lacuo;->a:Lacuo;

    .line 58
    .line 59
    goto/16 :goto_b

    .line 60
    .line 61
    :cond_3
    const-string v6, "sources"

    .line 62
    .line 63
    invoke-virtual {v0, v6}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 64
    .line 65
    .line 66
    move-result-object v6

    .line 67
    if-nez v6, :cond_4

    .line 68
    .line 69
    sget-object v0, Lacuo;->a:Lacuo;

    .line 70
    .line 71
    goto/16 :goto_b

    .line 72
    .line 73
    :cond_4
    const-string v7, "latitudes"

    .line 74
    .line 75
    invoke-virtual {v0, v7}, Landroid/os/Bundle;->getSerializable(Ljava/lang/String;)Ljava/io/Serializable;

    .line 76
    .line 77
    .line 78
    move-result-object v7

    .line 79
    instance-of v8, v7, Ljava/util/ArrayList;

    .line 80
    .line 81
    if-eqz v8, :cond_5

    .line 82
    .line 83
    check-cast v7, Ljava/util/ArrayList;

    .line 84
    .line 85
    goto :goto_0

    .line 86
    :cond_5
    const/4 v7, 0x0

    .line 87
    :goto_0
    if-nez v7, :cond_6

    .line 88
    .line 89
    sget-object v0, Lacuo;->a:Lacuo;

    .line 90
    .line 91
    goto/16 :goto_b

    .line 92
    .line 93
    :cond_6
    const-string v8, "longitudes"

    .line 94
    .line 95
    invoke-virtual {v0, v8}, Landroid/os/Bundle;->getSerializable(Ljava/lang/String;)Ljava/io/Serializable;

    .line 96
    .line 97
    .line 98
    move-result-object v8

    .line 99
    instance-of v10, v8, Ljava/util/ArrayList;

    .line 100
    .line 101
    if-eqz v10, :cond_7

    .line 102
    .line 103
    check-cast v8, Ljava/util/ArrayList;

    .line 104
    .line 105
    goto :goto_1

    .line 106
    :cond_7
    const/4 v8, 0x0

    .line 107
    :goto_1
    if-nez v8, :cond_8

    .line 108
    .line 109
    sget-object v0, Lacuo;->a:Lacuo;

    .line 110
    .line 111
    goto/16 :goto_b

    .line 112
    .line 113
    :cond_8
    const-string v10, "source_l1_data_ids"

    .line 114
    .line 115
    invoke-virtual {v0, v10}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 116
    .line 117
    .line 118
    move-result-object v10

    .line 119
    if-nez v10, :cond_9

    .line 120
    .line 121
    sget-object v0, Lacuo;->a:Lacuo;

    .line 122
    .line 123
    goto/16 :goto_b

    .line 124
    .line 125
    :cond_9
    const-string v11, "start_times"

    .line 126
    .line 127
    invoke-virtual {v0, v11}, Landroid/os/Bundle;->getSerializable(Ljava/lang/String;)Ljava/io/Serializable;

    .line 128
    .line 129
    .line 130
    move-result-object v11

    .line 131
    instance-of v12, v11, Ljava/util/ArrayList;

    .line 132
    .line 133
    if-eqz v12, :cond_a

    .line 134
    .line 135
    check-cast v11, Ljava/util/ArrayList;

    .line 136
    .line 137
    goto :goto_2

    .line 138
    :cond_a
    const/4 v11, 0x0

    .line 139
    :goto_2
    if-eqz v11, :cond_14

    .line 140
    .line 141
    new-instance v12, Ljava/util/ArrayList;

    .line 142
    .line 143
    const/16 v13, 0xa

    .line 144
    .line 145
    invoke-static {v11, v13}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 146
    .line 147
    .line 148
    move-result v14

    .line 149
    invoke-direct {v12, v14}, Ljava/util/ArrayList;-><init>(I)V

    .line 150
    .line 151
    .line 152
    invoke-interface {v11}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 153
    .line 154
    .line 155
    move-result-object v11

    .line 156
    :goto_3
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 157
    .line 158
    .line 159
    move-result v14

    .line 160
    if-eqz v14, :cond_c

    .line 161
    .line 162
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 163
    .line 164
    .line 165
    move-result-object v14

    .line 166
    check-cast v14, Ljava/lang/Long;

    .line 167
    .line 168
    if-eqz v14, :cond_b

    .line 169
    .line 170
    invoke-virtual {v14}, Ljava/lang/Number;->longValue()J

    .line 171
    .line 172
    .line 173
    move-result-wide v14

    .line 174
    invoke-static {v14, v15}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 175
    .line 176
    .line 177
    move-result-object v14

    .line 178
    goto :goto_4

    .line 179
    :cond_b
    const/4 v14, 0x0

    .line 180
    :goto_4
    invoke-interface {v12, v14}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 181
    .line 182
    .line 183
    goto :goto_3

    .line 184
    :cond_c
    const-string v11, "end_times"

    .line 185
    .line 186
    invoke-virtual {v0, v11}, Landroid/os/Bundle;->getSerializable(Ljava/lang/String;)Ljava/io/Serializable;

    .line 187
    .line 188
    .line 189
    move-result-object v11

    .line 190
    instance-of v14, v11, Ljava/util/ArrayList;

    .line 191
    .line 192
    if-eqz v14, :cond_d

    .line 193
    .line 194
    check-cast v11, Ljava/util/ArrayList;

    .line 195
    .line 196
    goto :goto_5

    .line 197
    :cond_d
    const/4 v11, 0x0

    .line 198
    :goto_5
    if-eqz v11, :cond_14

    .line 199
    .line 200
    new-instance v14, Ljava/util/ArrayList;

    .line 201
    .line 202
    invoke-static {v11, v13}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 203
    .line 204
    .line 205
    move-result v15

    .line 206
    invoke-direct {v14, v15}, Ljava/util/ArrayList;-><init>(I)V

    .line 207
    .line 208
    .line 209
    invoke-interface {v11}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 210
    .line 211
    .line 212
    move-result-object v11

    .line 213
    :goto_6
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 214
    .line 215
    .line 216
    move-result v15

    .line 217
    if-eqz v15, :cond_f

    .line 218
    .line 219
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    move-result-object v15

    .line 223
    check-cast v15, Ljava/lang/Long;

    .line 224
    .line 225
    if-eqz v15, :cond_e

    .line 226
    .line 227
    invoke-virtual {v15}, Ljava/lang/Number;->longValue()J

    .line 228
    .line 229
    .line 230
    move-result-wide v15

    .line 231
    invoke-static/range {v15 .. v16}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 232
    .line 233
    .line 234
    move-result-object v15

    .line 235
    goto :goto_7

    .line 236
    :cond_e
    const/4 v15, 0x0

    .line 237
    :goto_7
    invoke-interface {v14, v15}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 238
    .line 239
    .line 240
    goto :goto_6

    .line 241
    :cond_f
    const-string v11, "event_titles"

    .line 242
    .line 243
    invoke-virtual {v0, v11}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 244
    .line 245
    .line 246
    move-result-object v11

    .line 247
    if-nez v11, :cond_10

    .line 248
    .line 249
    sget-object v0, Lacuo;->a:Lacuo;

    .line 250
    .line 251
    goto/16 :goto_b

    .line 252
    .line 253
    :cond_10
    const-string v15, "images"

    .line 254
    .line 255
    invoke-virtual {v0, v15}, Landroid/os/Bundle;->getParcelableArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 256
    .line 257
    .line 258
    move-result-object v0

    .line 259
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 260
    .line 261
    .line 262
    move-result v15

    .line 263
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 264
    .line 265
    .line 266
    move-result-object v15

    .line 267
    const/16 v9, 0xb

    .line 268
    .line 269
    new-array v9, v9, [Ljava/lang/Integer;

    .line 270
    .line 271
    const/16 v16, 0x0

    .line 272
    .line 273
    aput-object v15, v9, v16

    .line 274
    .line 275
    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    .line 276
    .line 277
    .line 278
    move-result v15

    .line 279
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 280
    .line 281
    .line 282
    move-result-object v15

    .line 283
    const/16 v17, 0x1

    .line 284
    .line 285
    aput-object v15, v9, v17

    .line 286
    .line 287
    invoke-virtual {v4}, Ljava/util/ArrayList;->size()I

    .line 288
    .line 289
    .line 290
    move-result v15

    .line 291
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 292
    .line 293
    .line 294
    move-result-object v15

    .line 295
    const/16 v17, 0x2

    .line 296
    .line 297
    aput-object v15, v9, v17

    .line 298
    .line 299
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    .line 300
    .line 301
    .line 302
    move-result v15

    .line 303
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 304
    .line 305
    .line 306
    move-result-object v15

    .line 307
    const/16 v17, 0x3

    .line 308
    .line 309
    aput-object v15, v9, v17

    .line 310
    .line 311
    invoke-virtual {v6}, Ljava/util/ArrayList;->size()I

    .line 312
    .line 313
    .line 314
    move-result v15

    .line 315
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 316
    .line 317
    .line 318
    move-result-object v15

    .line 319
    const/16 v17, 0x4

    .line 320
    .line 321
    aput-object v15, v9, v17

    .line 322
    .line 323
    invoke-virtual {v7}, Ljava/util/ArrayList;->size()I

    .line 324
    .line 325
    .line 326
    move-result v15

    .line 327
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 328
    .line 329
    .line 330
    move-result-object v15

    .line 331
    const/16 v17, 0x5

    .line 332
    .line 333
    aput-object v15, v9, v17

    .line 334
    .line 335
    invoke-virtual {v8}, Ljava/util/ArrayList;->size()I

    .line 336
    .line 337
    .line 338
    move-result v15

    .line 339
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 340
    .line 341
    .line 342
    move-result-object v15

    .line 343
    const/16 v17, 0x6

    .line 344
    .line 345
    aput-object v15, v9, v17

    .line 346
    .line 347
    invoke-virtual {v10}, Ljava/util/ArrayList;->size()I

    .line 348
    .line 349
    .line 350
    move-result v15

    .line 351
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 352
    .line 353
    .line 354
    move-result-object v15

    .line 355
    const/16 v17, 0x7

    .line 356
    .line 357
    aput-object v15, v9, v17

    .line 358
    .line 359
    invoke-interface {v12}, Ljava/util/List;->size()I

    .line 360
    .line 361
    .line 362
    move-result v15

    .line 363
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 364
    .line 365
    .line 366
    move-result-object v15

    .line 367
    const/16 v17, 0x8

    .line 368
    .line 369
    aput-object v15, v9, v17

    .line 370
    .line 371
    invoke-interface {v14}, Ljava/util/List;->size()I

    .line 372
    .line 373
    .line 374
    move-result v15

    .line 375
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 376
    .line 377
    .line 378
    move-result-object v15

    .line 379
    const/16 v17, 0x9

    .line 380
    .line 381
    aput-object v15, v9, v17

    .line 382
    .line 383
    invoke-virtual {v11}, Ljava/util/ArrayList;->size()I

    .line 384
    .line 385
    .line 386
    move-result v15

    .line 387
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 388
    .line 389
    .line 390
    move-result-object v15

    .line 391
    aput-object v15, v9, v13

    .line 392
    .line 393
    invoke-static {v9}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 394
    .line 395
    .line 396
    move-result-object v9

    .line 397
    invoke-static {v9}, Lzws;->aK(Ljava/lang/Iterable;)Ljava/lang/Comparable;

    .line 398
    .line 399
    .line 400
    move-result-object v9

    .line 401
    check-cast v9, Ljava/lang/Integer;

    .line 402
    .line 403
    if-eqz v9, :cond_11

    .line 404
    .line 405
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 406
    .line 407
    .line 408
    move-result v9

    .line 409
    goto :goto_8

    .line 410
    :cond_11
    move/from16 v9, v16

    .line 411
    .line 412
    :goto_8
    new-instance v13, Ljava/util/ArrayList;

    .line 413
    .line 414
    invoke-direct {v13, v9}, Ljava/util/ArrayList;-><init>(I)V

    .line 415
    .line 416
    .line 417
    move/from16 v15, v16

    .line 418
    .line 419
    :goto_9
    if-ge v15, v9, :cond_13

    .line 420
    .line 421
    new-instance v16, Ldrv;

    .line 422
    .line 423
    move/from16 p1, v9

    .line 424
    .line 425
    invoke-virtual {v1, v15}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 426
    .line 427
    .line 428
    move-result-object v9

    .line 429
    move-object/from16 v29, v1

    .line 430
    .line 431
    const-string v1, "get(...)"

    .line 432
    .line 433
    invoke-static {v9, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 434
    .line 435
    .line 436
    move-object/from16 v17, v9

    .line 437
    .line 438
    check-cast v17, Ljava/lang/String;

    .line 439
    .line 440
    invoke-virtual {v3, v15}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 441
    .line 442
    .line 443
    move-result-object v9

    .line 444
    invoke-static {v9, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 445
    .line 446
    .line 447
    move-object/from16 v18, v9

    .line 448
    .line 449
    check-cast v18, Ljava/lang/String;

    .line 450
    .line 451
    invoke-virtual {v4, v15}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 452
    .line 453
    .line 454
    move-result-object v9

    .line 455
    invoke-static {v9, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 456
    .line 457
    .line 458
    move-object/from16 v19, v9

    .line 459
    .line 460
    check-cast v19, Ljava/lang/String;

    .line 461
    .line 462
    invoke-virtual {v5, v15}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 463
    .line 464
    .line 465
    move-result-object v9

    .line 466
    invoke-static {v9, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 467
    .line 468
    .line 469
    check-cast v9, Ljava/lang/Number;

    .line 470
    .line 471
    invoke-virtual {v9}, Ljava/lang/Number;->intValue()I

    .line 472
    .line 473
    .line 474
    move-result v20

    .line 475
    invoke-virtual {v6, v15}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 476
    .line 477
    .line 478
    move-result-object v1

    .line 479
    move-object/from16 v21, v1

    .line 480
    .line 481
    check-cast v21, Ljava/lang/String;

    .line 482
    .line 483
    invoke-virtual {v7, v15}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 484
    .line 485
    .line 486
    move-result-object v1

    .line 487
    move-object/from16 v22, v1

    .line 488
    .line 489
    check-cast v22, Ljava/lang/Double;

    .line 490
    .line 491
    invoke-virtual {v8, v15}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 492
    .line 493
    .line 494
    move-result-object v1

    .line 495
    move-object/from16 v23, v1

    .line 496
    .line 497
    check-cast v23, Ljava/lang/Double;

    .line 498
    .line 499
    invoke-virtual {v10, v15}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 500
    .line 501
    .line 502
    move-result-object v1

    .line 503
    move-object/from16 v24, v1

    .line 504
    .line 505
    check-cast v24, Ljava/lang/String;

    .line 506
    .line 507
    invoke-interface {v12, v15}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 508
    .line 509
    .line 510
    move-result-object v1

    .line 511
    move-object/from16 v25, v1

    .line 512
    .line 513
    check-cast v25, Lj$/time/Instant;

    .line 514
    .line 515
    invoke-interface {v14, v15}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 516
    .line 517
    .line 518
    move-result-object v1

    .line 519
    move-object/from16 v26, v1

    .line 520
    .line 521
    check-cast v26, Lj$/time/Instant;

    .line 522
    .line 523
    invoke-virtual {v11, v15}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 524
    .line 525
    .line 526
    move-result-object v1

    .line 527
    move-object/from16 v27, v1

    .line 528
    .line 529
    check-cast v27, Ljava/lang/String;

    .line 530
    .line 531
    if-eqz v0, :cond_12

    .line 532
    .line 533
    invoke-static {v0, v15}, Lzws;->aP(Ljava/util/List;I)Ljava/lang/Object;

    .line 534
    .line 535
    .line 536
    move-result-object v1

    .line 537
    check-cast v1, Landroid/graphics/Bitmap;

    .line 538
    .line 539
    move-object/from16 v28, v1

    .line 540
    .line 541
    goto :goto_a

    .line 542
    :cond_12
    const/16 v28, 0x0

    .line 543
    .line 544
    :goto_a
    invoke-direct/range {v16 .. v28}, Ldrv;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;Ljava/lang/Double;Ljava/lang/Double;Ljava/lang/String;Lj$/time/Instant;Lj$/time/Instant;Ljava/lang/String;Landroid/graphics/Bitmap;)V

    .line 545
    .line 546
    .line 547
    move-object/from16 v1, v16

    .line 548
    .line 549
    invoke-virtual {v13, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 550
    .line 551
    .line 552
    add-int/lit8 v15, v15, 0x1

    .line 553
    .line 554
    move/from16 v9, p1

    .line 555
    .line 556
    move-object/from16 v1, v29

    .line 557
    .line 558
    goto/16 :goto_9

    .line 559
    .line 560
    :cond_13
    move-object/from16 v1, p2

    .line 561
    .line 562
    move-object v0, v13

    .line 563
    goto :goto_c

    .line 564
    :cond_14
    sget-object v0, Lacuo;->a:Lacuo;

    .line 565
    .line 566
    :goto_b
    move-object/from16 v1, p2

    .line 567
    .line 568
    :goto_c
    invoke-direct {v2, v0, v1}, Ldrx;-><init>(Ljava/util/List;Ljava/util/Collection;)V

    .line 569
    .line 570
    .line 571
    return-object v2
.end method
