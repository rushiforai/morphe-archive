.class public final Lfvb;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lfvb;

.field public static final b:[Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 14

    .line 1
    new-instance v0, Lfvb;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lfvb;->a:Lfvb;

    .line 7
    .line 8
    const-string v12, "data9"

    .line 9
    .line 10
    const-string v13, "data10"

    .line 11
    .line 12
    const-string v0, "contact_id"

    .line 13
    .line 14
    const-string v1, "display_name"

    .line 15
    .line 16
    const-string v2, "photo_thumb_uri"

    .line 17
    .line 18
    const-string v3, "mimetype"

    .line 19
    .line 20
    const-string v4, "data1"

    .line 21
    .line 22
    const-string v5, "data2"

    .line 23
    .line 24
    const-string v6, "data3"

    .line 25
    .line 26
    const-string v7, "data4"

    .line 27
    .line 28
    const-string v8, "data5"

    .line 29
    .line 30
    const-string v9, "data6"

    .line 31
    .line 32
    const-string v10, "data7"

    .line 33
    .line 34
    const-string v11, "data8"

    .line 35
    .line 36
    filled-new-array/range {v0 .. v13}, [Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    sput-object v0, Lfvb;->b:[Ljava/lang/String;

    .line 41
    .line 42
    return-void
.end method

.method public static final a(Lrin;)Ljava/util/List;
    .locals 39

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const-string v1, "cursor"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    new-instance v2, Ljava/util/LinkedHashMap;

    .line 9
    .line 10
    invoke-direct {v2}, Ljava/util/LinkedHashMap;-><init>()V

    .line 11
    .line 12
    .line 13
    const-string v3, "contact_id"

    .line 14
    .line 15
    invoke-virtual {v0, v3}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    const-string v4, "display_name"

    .line 20
    .line 21
    invoke-virtual {v0, v4}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 22
    .line 23
    .line 24
    move-result v4

    .line 25
    const-string v5, "photo_thumb_uri"

    .line 26
    .line 27
    invoke-virtual {v0, v5}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 28
    .line 29
    .line 30
    move-result v5

    .line 31
    const-string v6, "mimetype"

    .line 32
    .line 33
    invoke-virtual {v0, v6}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 34
    .line 35
    .line 36
    move-result v6

    .line 37
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    new-instance v7, Lfwr;

    .line 41
    .line 42
    const-string v8, "data1"

    .line 43
    .line 44
    move-object v9, v8

    .line 45
    invoke-virtual {v0, v9}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 46
    .line 47
    .line 48
    move-result v8

    .line 49
    const-string v10, "data2"

    .line 50
    .line 51
    move-object v11, v9

    .line 52
    invoke-virtual {v0, v10}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 53
    .line 54
    .line 55
    move-result v9

    .line 56
    const-string v12, "data3"

    .line 57
    .line 58
    move-object v13, v10

    .line 59
    invoke-virtual {v0, v12}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 60
    .line 61
    .line 62
    move-result v10

    .line 63
    const-string v14, "data4"

    .line 64
    .line 65
    move-object v15, v11

    .line 66
    invoke-virtual {v0, v14}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 67
    .line 68
    .line 69
    move-result v11

    .line 70
    move/from16 v17, v6

    .line 71
    .line 72
    const-string v6, "data5"

    .line 73
    .line 74
    move-object/from16 v16, v12

    .line 75
    .line 76
    invoke-virtual {v0, v6}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 77
    .line 78
    .line 79
    move-result v12

    .line 80
    move-object/from16 v18, v2

    .line 81
    .line 82
    const-string v2, "data6"

    .line 83
    .line 84
    move-object/from16 v19, v13

    .line 85
    .line 86
    invoke-virtual {v0, v2}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 87
    .line 88
    .line 89
    move-result v13

    .line 90
    move/from16 v20, v5

    .line 91
    .line 92
    const-string v5, "data7"

    .line 93
    .line 94
    move-object/from16 v21, v14

    .line 95
    .line 96
    invoke-virtual {v0, v5}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 97
    .line 98
    .line 99
    move-result v14

    .line 100
    move/from16 v22, v4

    .line 101
    .line 102
    const-string v4, "data8"

    .line 103
    .line 104
    move-object/from16 v23, v15

    .line 105
    .line 106
    invoke-virtual {v0, v4}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 107
    .line 108
    .line 109
    move-result v15

    .line 110
    move/from16 v24, v3

    .line 111
    .line 112
    const-string v3, "data9"

    .line 113
    .line 114
    move-object/from16 v25, v16

    .line 115
    .line 116
    invoke-virtual {v0, v3}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 117
    .line 118
    .line 119
    move-result v16

    .line 120
    move-object/from16 v26, v23

    .line 121
    .line 122
    move-object/from16 v23, v2

    .line 123
    .line 124
    move-object/from16 v2, v26

    .line 125
    .line 126
    move-object/from16 v26, v3

    .line 127
    .line 128
    move-object/from16 v3, v21

    .line 129
    .line 130
    move-object/from16 v21, v5

    .line 131
    .line 132
    move-object/from16 v5, v19

    .line 133
    .line 134
    move-object/from16 v19, v4

    .line 135
    .line 136
    move-object/from16 v4, v25

    .line 137
    .line 138
    invoke-direct/range {v7 .. v16}, Lfwr;-><init>(IIIIIIIII)V

    .line 139
    .line 140
    .line 141
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    new-instance v8, Lfwk;

    .line 145
    .line 146
    invoke-virtual {v0, v2}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 147
    .line 148
    .line 149
    move-result v9

    .line 150
    invoke-virtual {v0, v5}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 151
    .line 152
    .line 153
    move-result v10

    .line 154
    invoke-virtual {v0, v4}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 155
    .line 156
    .line 157
    move-result v11

    .line 158
    invoke-direct {v8, v9, v10, v11}, Lfwk;-><init>(III)V

    .line 159
    .line 160
    .line 161
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 162
    .line 163
    .line 164
    new-instance v27, Lfwt;

    .line 165
    .line 166
    invoke-virtual {v0, v2}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 167
    .line 168
    .line 169
    move-result v28

    .line 170
    invoke-virtual {v0, v5}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 171
    .line 172
    .line 173
    move-result v29

    .line 174
    invoke-virtual {v0, v4}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 175
    .line 176
    .line 177
    move-result v30

    .line 178
    invoke-virtual {v0, v3}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 179
    .line 180
    .line 181
    move-result v31

    .line 182
    invoke-virtual {v0, v6}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 183
    .line 184
    .line 185
    move-result v32

    .line 186
    move-object/from16 v9, v23

    .line 187
    .line 188
    invoke-virtual {v0, v9}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 189
    .line 190
    .line 191
    move-result v33

    .line 192
    move-object/from16 v10, v21

    .line 193
    .line 194
    invoke-virtual {v0, v10}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 195
    .line 196
    .line 197
    move-result v34

    .line 198
    move-object/from16 v11, v19

    .line 199
    .line 200
    invoke-virtual {v0, v11}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 201
    .line 202
    .line 203
    move-result v35

    .line 204
    move-object/from16 v12, v26

    .line 205
    .line 206
    invoke-virtual {v0, v12}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 207
    .line 208
    .line 209
    move-result v36

    .line 210
    const-string v13, "data10"

    .line 211
    .line 212
    invoke-virtual {v0, v13}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 213
    .line 214
    .line 215
    move-result v37

    .line 216
    invoke-direct/range {v27 .. v37}, Lfwt;-><init>(IIIIIIIIII)V

    .line 217
    .line 218
    .line 219
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 220
    .line 221
    .line 222
    new-instance v15, Lfwp;

    .line 223
    .line 224
    move-object/from16 v16, v7

    .line 225
    .line 226
    invoke-virtual {v0, v2}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 227
    .line 228
    .line 229
    move-result v7

    .line 230
    invoke-virtual {v0, v5}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 231
    .line 232
    .line 233
    move-result v14

    .line 234
    move-object/from16 v19, v8

    .line 235
    .line 236
    invoke-virtual {v0, v4}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 237
    .line 238
    .line 239
    move-result v8

    .line 240
    invoke-direct {v15, v7, v14, v8}, Lfwp;-><init>(III)V

    .line 241
    .line 242
    .line 243
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 244
    .line 245
    .line 246
    new-instance v7, Lfwe;

    .line 247
    .line 248
    invoke-virtual {v0, v2}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 249
    .line 250
    .line 251
    move-result v8

    .line 252
    invoke-virtual {v0, v5}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 253
    .line 254
    .line 255
    move-result v14

    .line 256
    move-object/from16 v21, v15

    .line 257
    .line 258
    invoke-virtual {v0, v4}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 259
    .line 260
    .line 261
    move-result v15

    .line 262
    invoke-direct {v7, v8, v14, v15}, Lfwe;-><init>(III)V

    .line 263
    .line 264
    .line 265
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 266
    .line 267
    .line 268
    new-instance v28, Lfwn;

    .line 269
    .line 270
    invoke-virtual {v0, v2}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 271
    .line 272
    .line 273
    move-result v29

    .line 274
    invoke-virtual {v0, v5}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 275
    .line 276
    .line 277
    move-result v30

    .line 278
    invoke-virtual {v0, v4}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 279
    .line 280
    .line 281
    move-result v31

    .line 282
    invoke-virtual {v0, v3}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 283
    .line 284
    .line 285
    move-result v32

    .line 286
    invoke-virtual {v0, v6}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 287
    .line 288
    .line 289
    move-result v33

    .line 290
    invoke-virtual {v0, v9}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 291
    .line 292
    .line 293
    move-result v34

    .line 294
    invoke-virtual {v0, v10}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 295
    .line 296
    .line 297
    move-result v35

    .line 298
    invoke-virtual {v0, v11}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 299
    .line 300
    .line 301
    move-result v36

    .line 302
    invoke-virtual {v0, v12}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 303
    .line 304
    .line 305
    move-result v37

    .line 306
    invoke-virtual {v0, v13}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 307
    .line 308
    .line 309
    move-result v38

    .line 310
    invoke-direct/range {v28 .. v38}, Lfwn;-><init>(IIIIIIIIII)V

    .line 311
    .line 312
    .line 313
    move-object/from16 v3, v28

    .line 314
    .line 315
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 316
    .line 317
    .line 318
    new-instance v6, Lfww;

    .line 319
    .line 320
    invoke-virtual {v0, v2}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 321
    .line 322
    .line 323
    move-result v8

    .line 324
    invoke-virtual {v0, v5}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 325
    .line 326
    .line 327
    move-result v9

    .line 328
    invoke-virtual {v0, v4}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 329
    .line 330
    .line 331
    move-result v10

    .line 332
    invoke-direct {v6, v8, v9, v10}, Lfww;-><init>(III)V

    .line 333
    .line 334
    .line 335
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 336
    .line 337
    .line 338
    new-instance v8, Lfwg;

    .line 339
    .line 340
    invoke-virtual {v0, v2}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 341
    .line 342
    .line 343
    move-result v9

    .line 344
    invoke-virtual {v0, v5}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 345
    .line 346
    .line 347
    move-result v10

    .line 348
    invoke-virtual {v0, v4}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 349
    .line 350
    .line 351
    move-result v4

    .line 352
    invoke-direct {v8, v9, v10, v4}, Lfwg;-><init>(III)V

    .line 353
    .line 354
    .line 355
    invoke-virtual {v0, v2}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 356
    .line 357
    .line 358
    move-result v4

    .line 359
    :goto_0
    invoke-virtual {v0}, Lrin;->moveToNext()Z

    .line 360
    .line 361
    .line 362
    move-result v9

    .line 363
    if-eqz v9, :cond_d

    .line 364
    .line 365
    move/from16 v9, v24

    .line 366
    .line 367
    invoke-virtual {v0, v9}, Lrin;->getLong(I)J

    .line 368
    .line 369
    .line 370
    move-result-wide v10

    .line 371
    move/from16 v12, v22

    .line 372
    .line 373
    invoke-virtual {v0, v12}, Lrin;->getString(I)Ljava/lang/String;

    .line 374
    .line 375
    .line 376
    move-result-object v13

    .line 377
    if-eqz v13, :cond_b

    .line 378
    .line 379
    move/from16 v14, v20

    .line 380
    .line 381
    invoke-virtual {v0, v14}, Lrin;->getString(I)Ljava/lang/String;

    .line 382
    .line 383
    .line 384
    move-result-object v15

    .line 385
    if-eqz v15, :cond_0

    .line 386
    .line 387
    invoke-static {v15}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 388
    .line 389
    .line 390
    move-result-object v15

    .line 391
    move/from16 v24, v9

    .line 392
    .line 393
    const-string v9, "parse(...)"

    .line 394
    .line 395
    invoke-static {v15, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 396
    .line 397
    .line 398
    goto :goto_1

    .line 399
    :cond_0
    move/from16 v24, v9

    .line 400
    .line 401
    const/4 v15, 0x0

    .line 402
    :goto_1
    invoke-static {v10, v11}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 403
    .line 404
    .line 405
    move-result-object v9

    .line 406
    move/from16 v22, v12

    .line 407
    .line 408
    move-object/from16 v12, v18

    .line 409
    .line 410
    invoke-interface {v12, v9}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 411
    .line 412
    .line 413
    move-result-object v18

    .line 414
    move/from16 v20, v14

    .line 415
    .line 416
    if-nez v18, :cond_1

    .line 417
    .line 418
    new-instance v14, Lfux;

    .line 419
    .line 420
    invoke-direct {v14, v10, v11, v13, v15}, Lfux;-><init>(JLjava/lang/String;Landroid/net/Uri;)V

    .line 421
    .line 422
    .line 423
    invoke-interface {v12, v9, v14}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 424
    .line 425
    .line 426
    move-object/from16 v18, v14

    .line 427
    .line 428
    :cond_1
    move-object/from16 v9, v18

    .line 429
    .line 430
    check-cast v9, Lfux;

    .line 431
    .line 432
    move/from16 v10, v17

    .line 433
    .line 434
    invoke-virtual {v0, v10}, Lrin;->getString(I)Ljava/lang/String;

    .line 435
    .line 436
    .line 437
    move-result-object v11

    .line 438
    if-eqz v11, :cond_a

    .line 439
    .line 440
    invoke-virtual {v11}, Ljava/lang/String;->hashCode()I

    .line 441
    .line 442
    .line 443
    move-result v13

    .line 444
    move-object/from16 v23, v2

    .line 445
    .line 446
    move/from16 v17, v10

    .line 447
    .line 448
    sparse-switch v13, :sswitch_data_0

    .line 449
    .line 450
    .line 451
    goto/16 :goto_6

    .line 452
    .line 453
    :sswitch_0
    const-string v13, "vnd.android.cursor.item/nickname"

    .line 454
    .line 455
    invoke-virtual {v11, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 456
    .line 457
    .line 458
    move-result v11

    .line 459
    if-eqz v11, :cond_2

    .line 460
    .line 461
    iget-object v9, v9, Lfux;->e:Ljava/util/List;

    .line 462
    .line 463
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 464
    .line 465
    .line 466
    move-object/from16 v13, v19

    .line 467
    .line 468
    iget v11, v13, Lfwk;->a:I

    .line 469
    .line 470
    new-instance v14, Lfwj;

    .line 471
    .line 472
    invoke-virtual {v0, v11}, Lrin;->c(I)Ljava/lang/String;

    .line 473
    .line 474
    .line 475
    move-result-object v11

    .line 476
    iget v15, v13, Lfwk;->b:I

    .line 477
    .line 478
    invoke-virtual {v0, v15}, Lrin;->getInt(I)I

    .line 479
    .line 480
    .line 481
    move-result v15

    .line 482
    move/from16 v17, v10

    .line 483
    .line 484
    iget v10, v13, Lfwk;->c:I

    .line 485
    .line 486
    invoke-virtual {v0, v10}, Lrin;->c(I)Ljava/lang/String;

    .line 487
    .line 488
    .line 489
    move-result-object v10

    .line 490
    invoke-direct {v14, v11, v15, v10}, Lfwj;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 491
    .line 492
    .line 493
    invoke-interface {v9, v14}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 494
    .line 495
    .line 496
    goto/16 :goto_2

    .line 497
    .line 498
    :cond_2
    move/from16 v17, v10

    .line 499
    .line 500
    move-object/from16 v13, v19

    .line 501
    .line 502
    goto :goto_2

    .line 503
    :sswitch_1
    move-object/from16 v13, v19

    .line 504
    .line 505
    const-string v10, "vnd.com.google.cursor.item/contact_user_defined_field"

    .line 506
    .line 507
    invoke-virtual {v11, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 508
    .line 509
    .line 510
    move-result v10

    .line 511
    if-eqz v10, :cond_3

    .line 512
    .line 513
    iget-object v9, v9, Lfux;->m:Ljava/util/List;

    .line 514
    .line 515
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 516
    .line 517
    .line 518
    new-instance v10, Lfvy;

    .line 519
    .line 520
    invoke-virtual {v0, v2}, Lrin;->d(Ljava/lang/String;)Ljava/lang/String;

    .line 521
    .line 522
    .line 523
    move-result-object v11

    .line 524
    invoke-virtual {v0, v5}, Lrin;->d(Ljava/lang/String;)Ljava/lang/String;

    .line 525
    .line 526
    .line 527
    move-result-object v14

    .line 528
    invoke-direct {v10, v11, v14}, Lfvy;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 529
    .line 530
    .line 531
    invoke-interface {v9, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 532
    .line 533
    .line 534
    goto :goto_2

    .line 535
    :sswitch_2
    move-object/from16 v13, v19

    .line 536
    .line 537
    const-string v10, "vnd.android.cursor.item/organization"

    .line 538
    .line 539
    invoke-virtual {v11, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 540
    .line 541
    .line 542
    move-result v10

    .line 543
    if-eqz v10, :cond_3

    .line 544
    .line 545
    iget-object v9, v9, Lfux;->i:Ljava/util/List;

    .line 546
    .line 547
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 548
    .line 549
    .line 550
    iget v10, v3, Lfwn;->a:I

    .line 551
    .line 552
    new-instance v28, Lfwm;

    .line 553
    .line 554
    invoke-virtual {v0, v10}, Lrin;->c(I)Ljava/lang/String;

    .line 555
    .line 556
    .line 557
    move-result-object v29

    .line 558
    iget v10, v3, Lfwn;->b:I

    .line 559
    .line 560
    invoke-virtual {v0, v10}, Lrin;->getInt(I)I

    .line 561
    .line 562
    .line 563
    move-result v30

    .line 564
    iget v10, v3, Lfwn;->c:I

    .line 565
    .line 566
    invoke-virtual {v0, v10}, Lrin;->c(I)Ljava/lang/String;

    .line 567
    .line 568
    .line 569
    move-result-object v31

    .line 570
    iget v10, v3, Lfwn;->d:I

    .line 571
    .line 572
    invoke-virtual {v0, v10}, Lrin;->c(I)Ljava/lang/String;

    .line 573
    .line 574
    .line 575
    move-result-object v32

    .line 576
    iget v10, v3, Lfwn;->e:I

    .line 577
    .line 578
    invoke-virtual {v0, v10}, Lrin;->c(I)Ljava/lang/String;

    .line 579
    .line 580
    .line 581
    move-result-object v33

    .line 582
    iget v10, v3, Lfwn;->f:I

    .line 583
    .line 584
    invoke-virtual {v0, v10}, Lrin;->c(I)Ljava/lang/String;

    .line 585
    .line 586
    .line 587
    move-result-object v34

    .line 588
    iget v10, v3, Lfwn;->g:I

    .line 589
    .line 590
    invoke-virtual {v0, v10}, Lrin;->c(I)Ljava/lang/String;

    .line 591
    .line 592
    .line 593
    move-result-object v35

    .line 594
    iget v10, v3, Lfwn;->h:I

    .line 595
    .line 596
    invoke-virtual {v0, v10}, Lrin;->c(I)Ljava/lang/String;

    .line 597
    .line 598
    .line 599
    move-result-object v36

    .line 600
    iget v10, v3, Lfwn;->i:I

    .line 601
    .line 602
    invoke-virtual {v0, v10}, Lrin;->c(I)Ljava/lang/String;

    .line 603
    .line 604
    .line 605
    move-result-object v37

    .line 606
    iget v10, v3, Lfwn;->j:I

    .line 607
    .line 608
    invoke-virtual {v0, v10}, Lrin;->c(I)Ljava/lang/String;

    .line 609
    .line 610
    .line 611
    move-result-object v38

    .line 612
    invoke-direct/range {v28 .. v38}, Lfwm;-><init>(Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 613
    .line 614
    .line 615
    move-object/from16 v10, v28

    .line 616
    .line 617
    invoke-interface {v9, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 618
    .line 619
    .line 620
    :cond_3
    :goto_2
    move-object/from16 v23, v2

    .line 621
    .line 622
    move-object/from16 v28, v3

    .line 623
    .line 624
    move-object/from16 v15, v16

    .line 625
    .line 626
    goto/16 :goto_8

    .line 627
    .line 628
    :sswitch_3
    move-object/from16 v13, v19

    .line 629
    .line 630
    const-string v10, "vnd.android.cursor.item/phone_v2"

    .line 631
    .line 632
    invoke-virtual {v11, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 633
    .line 634
    .line 635
    move-result v10

    .line 636
    if-eqz v10, :cond_4

    .line 637
    .line 638
    iget-object v9, v9, Lfux;->g:Ljava/util/List;

    .line 639
    .line 640
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 641
    .line 642
    .line 643
    move-object/from16 v10, v21

    .line 644
    .line 645
    iget v11, v10, Lfwp;->a:I

    .line 646
    .line 647
    new-instance v14, Lfwo;

    .line 648
    .line 649
    invoke-virtual {v0, v11}, Lrin;->c(I)Ljava/lang/String;

    .line 650
    .line 651
    .line 652
    move-result-object v11

    .line 653
    iget v15, v10, Lfwp;->b:I

    .line 654
    .line 655
    invoke-virtual {v0, v15}, Lrin;->getInt(I)I

    .line 656
    .line 657
    .line 658
    move-result v15

    .line 659
    move-object/from16 v23, v2

    .line 660
    .line 661
    iget v2, v10, Lfwp;->c:I

    .line 662
    .line 663
    invoke-virtual {v0, v2}, Lrin;->c(I)Ljava/lang/String;

    .line 664
    .line 665
    .line 666
    move-result-object v2

    .line 667
    invoke-direct {v14, v11, v15, v2}, Lfwo;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 668
    .line 669
    .line 670
    invoke-interface {v9, v14}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 671
    .line 672
    .line 673
    goto :goto_3

    .line 674
    :cond_4
    move-object/from16 v23, v2

    .line 675
    .line 676
    move-object/from16 v10, v21

    .line 677
    .line 678
    goto :goto_3

    .line 679
    :sswitch_4
    move-object/from16 v13, v19

    .line 680
    .line 681
    move-object/from16 v10, v21

    .line 682
    .line 683
    const-string v2, "vnd.android.cursor.item/website"

    .line 684
    .line 685
    invoke-virtual {v11, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 686
    .line 687
    .line 688
    move-result v2

    .line 689
    if-eqz v2, :cond_5

    .line 690
    .line 691
    iget-object v2, v9, Lfux;->j:Ljava/util/List;

    .line 692
    .line 693
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 694
    .line 695
    .line 696
    iget v9, v6, Lfww;->a:I

    .line 697
    .line 698
    new-instance v11, Lfwv;

    .line 699
    .line 700
    invoke-virtual {v0, v9}, Lrin;->c(I)Ljava/lang/String;

    .line 701
    .line 702
    .line 703
    move-result-object v9

    .line 704
    iget v14, v6, Lfww;->b:I

    .line 705
    .line 706
    invoke-virtual {v0, v14}, Lrin;->getInt(I)I

    .line 707
    .line 708
    .line 709
    move-result v14

    .line 710
    iget v15, v6, Lfww;->c:I

    .line 711
    .line 712
    invoke-virtual {v0, v15}, Lrin;->c(I)Ljava/lang/String;

    .line 713
    .line 714
    .line 715
    move-result-object v15

    .line 716
    invoke-direct {v11, v9, v14, v15}, Lfwv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 717
    .line 718
    .line 719
    invoke-interface {v2, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 720
    .line 721
    .line 722
    :cond_5
    :goto_3
    move-object/from16 v28, v3

    .line 723
    .line 724
    move-object/from16 v15, v16

    .line 725
    .line 726
    goto/16 :goto_9

    .line 727
    .line 728
    :sswitch_5
    move-object/from16 v13, v19

    .line 729
    .line 730
    move-object/from16 v10, v21

    .line 731
    .line 732
    const-string v2, "vnd.android.cursor.item/postal-address_v2"

    .line 733
    .line 734
    invoke-virtual {v11, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 735
    .line 736
    .line 737
    move-result v2

    .line 738
    if-eqz v2, :cond_6

    .line 739
    .line 740
    iget-object v2, v9, Lfux;->f:Ljava/util/List;

    .line 741
    .line 742
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 743
    .line 744
    .line 745
    move-object/from16 v14, v27

    .line 746
    .line 747
    iget v9, v14, Lfwt;->a:I

    .line 748
    .line 749
    new-instance v25, Lfws;

    .line 750
    .line 751
    invoke-virtual {v0, v9}, Lrin;->c(I)Ljava/lang/String;

    .line 752
    .line 753
    .line 754
    move-result-object v26

    .line 755
    iget v9, v14, Lfwt;->b:I

    .line 756
    .line 757
    invoke-virtual {v0, v9}, Lrin;->getInt(I)I

    .line 758
    .line 759
    .line 760
    move-result v27

    .line 761
    iget v9, v14, Lfwt;->c:I

    .line 762
    .line 763
    invoke-virtual {v0, v9}, Lrin;->c(I)Ljava/lang/String;

    .line 764
    .line 765
    .line 766
    move-result-object v28

    .line 767
    iget v9, v14, Lfwt;->d:I

    .line 768
    .line 769
    invoke-virtual {v0, v9}, Lrin;->c(I)Ljava/lang/String;

    .line 770
    .line 771
    .line 772
    move-result-object v29

    .line 773
    iget v9, v14, Lfwt;->e:I

    .line 774
    .line 775
    invoke-virtual {v0, v9}, Lrin;->c(I)Ljava/lang/String;

    .line 776
    .line 777
    .line 778
    move-result-object v30

    .line 779
    iget v9, v14, Lfwt;->f:I

    .line 780
    .line 781
    invoke-virtual {v0, v9}, Lrin;->c(I)Ljava/lang/String;

    .line 782
    .line 783
    .line 784
    move-result-object v31

    .line 785
    iget v9, v14, Lfwt;->g:I

    .line 786
    .line 787
    invoke-virtual {v0, v9}, Lrin;->c(I)Ljava/lang/String;

    .line 788
    .line 789
    .line 790
    move-result-object v32

    .line 791
    iget v9, v14, Lfwt;->h:I

    .line 792
    .line 793
    invoke-virtual {v0, v9}, Lrin;->c(I)Ljava/lang/String;

    .line 794
    .line 795
    .line 796
    move-result-object v33

    .line 797
    iget v9, v14, Lfwt;->i:I

    .line 798
    .line 799
    invoke-virtual {v0, v9}, Lrin;->c(I)Ljava/lang/String;

    .line 800
    .line 801
    .line 802
    move-result-object v34

    .line 803
    iget v9, v14, Lfwt;->j:I

    .line 804
    .line 805
    invoke-virtual {v0, v9}, Lrin;->c(I)Ljava/lang/String;

    .line 806
    .line 807
    .line 808
    move-result-object v35

    .line 809
    invoke-direct/range {v25 .. v35}, Lfws;-><init>(Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 810
    .line 811
    .line 812
    move-object/from16 v9, v25

    .line 813
    .line 814
    invoke-interface {v2, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 815
    .line 816
    .line 817
    goto :goto_4

    .line 818
    :cond_6
    move-object/from16 v14, v27

    .line 819
    .line 820
    goto :goto_4

    .line 821
    :sswitch_6
    move-object/from16 v13, v19

    .line 822
    .line 823
    move-object/from16 v10, v21

    .line 824
    .line 825
    move-object/from16 v14, v27

    .line 826
    .line 827
    const-string v2, "vnd.android.cursor.item/note"

    .line 828
    .line 829
    invoke-virtual {v11, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 830
    .line 831
    .line 832
    move-result v2

    .line 833
    if-eqz v2, :cond_7

    .line 834
    .line 835
    iget-object v2, v9, Lfux;->l:Ljava/util/List;

    .line 836
    .line 837
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 838
    .line 839
    .line 840
    new-instance v9, Lfwl;

    .line 841
    .line 842
    invoke-virtual {v0, v4}, Lrin;->c(I)Ljava/lang/String;

    .line 843
    .line 844
    .line 845
    move-result-object v11

    .line 846
    invoke-direct {v9, v11}, Lfwl;-><init>(Ljava/lang/String;)V

    .line 847
    .line 848
    .line 849
    invoke-interface {v2, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 850
    .line 851
    .line 852
    :cond_7
    :goto_4
    move-object/from16 v28, v3

    .line 853
    .line 854
    move-object/from16 v15, v16

    .line 855
    .line 856
    goto/16 :goto_a

    .line 857
    .line 858
    :sswitch_7
    move-object/from16 v13, v19

    .line 859
    .line 860
    move-object/from16 v10, v21

    .line 861
    .line 862
    move-object/from16 v14, v27

    .line 863
    .line 864
    const-string v2, "vnd.android.cursor.item/name"

    .line 865
    .line 866
    invoke-virtual {v11, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 867
    .line 868
    .line 869
    move-result v2

    .line 870
    if-eqz v2, :cond_8

    .line 871
    .line 872
    iget-object v2, v9, Lfux;->d:Ljava/util/List;

    .line 873
    .line 874
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 875
    .line 876
    .line 877
    move-object/from16 v15, v16

    .line 878
    .line 879
    iget v9, v15, Lfwr;->a:I

    .line 880
    .line 881
    new-instance v25, Lfwq;

    .line 882
    .line 883
    invoke-virtual {v0, v9}, Lrin;->c(I)Ljava/lang/String;

    .line 884
    .line 885
    .line 886
    move-result-object v26

    .line 887
    iget v9, v15, Lfwr;->b:I

    .line 888
    .line 889
    invoke-virtual {v0, v9}, Lrin;->c(I)Ljava/lang/String;

    .line 890
    .line 891
    .line 892
    move-result-object v27

    .line 893
    iget v9, v15, Lfwr;->c:I

    .line 894
    .line 895
    invoke-virtual {v0, v9}, Lrin;->c(I)Ljava/lang/String;

    .line 896
    .line 897
    .line 898
    move-result-object v28

    .line 899
    iget v9, v15, Lfwr;->d:I

    .line 900
    .line 901
    invoke-virtual {v0, v9}, Lrin;->c(I)Ljava/lang/String;

    .line 902
    .line 903
    .line 904
    move-result-object v29

    .line 905
    iget v9, v15, Lfwr;->e:I

    .line 906
    .line 907
    invoke-virtual {v0, v9}, Lrin;->c(I)Ljava/lang/String;

    .line 908
    .line 909
    .line 910
    move-result-object v30

    .line 911
    iget v9, v15, Lfwr;->f:I

    .line 912
    .line 913
    invoke-virtual {v0, v9}, Lrin;->c(I)Ljava/lang/String;

    .line 914
    .line 915
    .line 916
    move-result-object v31

    .line 917
    iget v9, v15, Lfwr;->g:I

    .line 918
    .line 919
    invoke-virtual {v0, v9}, Lrin;->c(I)Ljava/lang/String;

    .line 920
    .line 921
    .line 922
    move-result-object v32

    .line 923
    iget v9, v15, Lfwr;->h:I

    .line 924
    .line 925
    invoke-virtual {v0, v9}, Lrin;->c(I)Ljava/lang/String;

    .line 926
    .line 927
    .line 928
    move-result-object v33

    .line 929
    iget v9, v15, Lfwr;->i:I

    .line 930
    .line 931
    invoke-virtual {v0, v9}, Lrin;->c(I)Ljava/lang/String;

    .line 932
    .line 933
    .line 934
    move-result-object v34

    .line 935
    invoke-direct/range {v25 .. v34}, Lfwq;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 936
    .line 937
    .line 938
    move-object/from16 v9, v25

    .line 939
    .line 940
    invoke-interface {v2, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 941
    .line 942
    .line 943
    goto :goto_5

    .line 944
    :cond_8
    move-object/from16 v15, v16

    .line 945
    .line 946
    goto :goto_5

    .line 947
    :sswitch_8
    move-object/from16 v15, v16

    .line 948
    .line 949
    move-object/from16 v13, v19

    .line 950
    .line 951
    move-object/from16 v10, v21

    .line 952
    .line 953
    move-object/from16 v14, v27

    .line 954
    .line 955
    const-string v2, "vnd.android.cursor.item/contact_event"

    .line 956
    .line 957
    invoke-virtual {v11, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 958
    .line 959
    .line 960
    move-result v2

    .line 961
    if-eqz v2, :cond_9

    .line 962
    .line 963
    iget-object v2, v9, Lfux;->k:Ljava/util/List;

    .line 964
    .line 965
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 966
    .line 967
    .line 968
    iget v9, v8, Lfwg;->a:I

    .line 969
    .line 970
    new-instance v11, Lfwf;

    .line 971
    .line 972
    invoke-virtual {v0, v9}, Lrin;->c(I)Ljava/lang/String;

    .line 973
    .line 974
    .line 975
    move-result-object v9

    .line 976
    move-object/from16 v28, v3

    .line 977
    .line 978
    iget v3, v8, Lfwg;->b:I

    .line 979
    .line 980
    invoke-virtual {v0, v3}, Lrin;->getInt(I)I

    .line 981
    .line 982
    .line 983
    move-result v3

    .line 984
    move/from16 v16, v4

    .line 985
    .line 986
    iget v4, v8, Lfwg;->c:I

    .line 987
    .line 988
    invoke-virtual {v0, v4}, Lrin;->c(I)Ljava/lang/String;

    .line 989
    .line 990
    .line 991
    move-result-object v4

    .line 992
    invoke-direct {v11, v9, v3, v4}, Lfwf;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 993
    .line 994
    .line 995
    invoke-interface {v2, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 996
    .line 997
    .line 998
    goto :goto_b

    .line 999
    :cond_9
    :goto_5
    move-object/from16 v28, v3

    .line 1000
    .line 1001
    goto :goto_a

    .line 1002
    :sswitch_9
    move-object/from16 v28, v3

    .line 1003
    .line 1004
    move/from16 v17, v10

    .line 1005
    .line 1006
    move-object/from16 v15, v16

    .line 1007
    .line 1008
    move-object/from16 v13, v19

    .line 1009
    .line 1010
    move-object/from16 v10, v21

    .line 1011
    .line 1012
    move-object/from16 v14, v27

    .line 1013
    .line 1014
    move/from16 v16, v4

    .line 1015
    .line 1016
    const-string v2, "vnd.android.cursor.item/email_v2"

    .line 1017
    .line 1018
    invoke-virtual {v11, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1019
    .line 1020
    .line 1021
    move-result v2

    .line 1022
    if-eqz v2, :cond_c

    .line 1023
    .line 1024
    iget-object v2, v9, Lfux;->h:Ljava/util/List;

    .line 1025
    .line 1026
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1027
    .line 1028
    .line 1029
    iget v3, v7, Lfwe;->a:I

    .line 1030
    .line 1031
    new-instance v4, Lfwd;

    .line 1032
    .line 1033
    invoke-virtual {v0, v3}, Lrin;->c(I)Ljava/lang/String;

    .line 1034
    .line 1035
    .line 1036
    move-result-object v3

    .line 1037
    iget v9, v7, Lfwe;->b:I

    .line 1038
    .line 1039
    invoke-virtual {v0, v9}, Lrin;->getInt(I)I

    .line 1040
    .line 1041
    .line 1042
    move-result v9

    .line 1043
    iget v11, v7, Lfwe;->c:I

    .line 1044
    .line 1045
    invoke-virtual {v0, v11}, Lrin;->c(I)Ljava/lang/String;

    .line 1046
    .line 1047
    .line 1048
    move-result-object v11

    .line 1049
    invoke-direct {v4, v3, v9, v11}, Lfwd;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 1050
    .line 1051
    .line 1052
    invoke-interface {v2, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1053
    .line 1054
    .line 1055
    goto :goto_b

    .line 1056
    :cond_a
    :goto_6
    move-object/from16 v23, v2

    .line 1057
    .line 1058
    move-object/from16 v28, v3

    .line 1059
    .line 1060
    move/from16 v17, v10

    .line 1061
    .line 1062
    move-object/from16 v15, v16

    .line 1063
    .line 1064
    goto :goto_7

    .line 1065
    :cond_b
    move-object/from16 v23, v2

    .line 1066
    .line 1067
    move-object/from16 v28, v3

    .line 1068
    .line 1069
    move/from16 v24, v9

    .line 1070
    .line 1071
    move/from16 v22, v12

    .line 1072
    .line 1073
    move-object/from16 v15, v16

    .line 1074
    .line 1075
    move-object/from16 v12, v18

    .line 1076
    .line 1077
    :goto_7
    move-object/from16 v13, v19

    .line 1078
    .line 1079
    :goto_8
    move-object/from16 v10, v21

    .line 1080
    .line 1081
    :goto_9
    move-object/from16 v14, v27

    .line 1082
    .line 1083
    :goto_a
    move/from16 v16, v4

    .line 1084
    .line 1085
    :cond_c
    :goto_b
    move-object/from16 v21, v10

    .line 1086
    .line 1087
    move-object/from16 v18, v12

    .line 1088
    .line 1089
    move-object/from16 v19, v13

    .line 1090
    .line 1091
    move-object/from16 v27, v14

    .line 1092
    .line 1093
    move/from16 v4, v16

    .line 1094
    .line 1095
    move-object/from16 v2, v23

    .line 1096
    .line 1097
    move-object/from16 v3, v28

    .line 1098
    .line 1099
    move-object/from16 v16, v15

    .line 1100
    .line 1101
    goto/16 :goto_0

    .line 1102
    .line 1103
    :cond_d
    move-object/from16 v12, v18

    .line 1104
    .line 1105
    invoke-interface {v12}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 1106
    .line 1107
    .line 1108
    move-result-object v0

    .line 1109
    new-instance v1, Ljava/util/ArrayList;

    .line 1110
    .line 1111
    const/16 v2, 0xa

    .line 1112
    .line 1113
    invoke-static {v0, v2}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 1114
    .line 1115
    .line 1116
    move-result v2

    .line 1117
    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 1118
    .line 1119
    .line 1120
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 1121
    .line 1122
    .line 1123
    move-result-object v0

    .line 1124
    :goto_c
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 1125
    .line 1126
    .line 1127
    move-result v2

    .line 1128
    if-eqz v2, :cond_e

    .line 1129
    .line 1130
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1131
    .line 1132
    .line 1133
    move-result-object v2

    .line 1134
    check-cast v2, Lfux;

    .line 1135
    .line 1136
    iget-wide v4, v2, Lfux;->a:J

    .line 1137
    .line 1138
    iget-object v6, v2, Lfux;->b:Ljava/lang/String;

    .line 1139
    .line 1140
    iget-object v7, v2, Lfux;->c:Landroid/net/Uri;

    .line 1141
    .line 1142
    iget-object v3, v2, Lfux;->d:Ljava/util/List;

    .line 1143
    .line 1144
    move-object v8, v3

    .line 1145
    new-instance v3, Lfuw;

    .line 1146
    .line 1147
    invoke-static {v8}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 1148
    .line 1149
    .line 1150
    move-result-object v8

    .line 1151
    iget-object v9, v2, Lfux;->e:Ljava/util/List;

    .line 1152
    .line 1153
    invoke-static {v9}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 1154
    .line 1155
    .line 1156
    move-result-object v9

    .line 1157
    iget-object v10, v2, Lfux;->f:Ljava/util/List;

    .line 1158
    .line 1159
    invoke-static {v10}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 1160
    .line 1161
    .line 1162
    move-result-object v10

    .line 1163
    iget-object v11, v2, Lfux;->g:Ljava/util/List;

    .line 1164
    .line 1165
    invoke-static {v11}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 1166
    .line 1167
    .line 1168
    move-result-object v11

    .line 1169
    iget-object v12, v2, Lfux;->h:Ljava/util/List;

    .line 1170
    .line 1171
    invoke-static {v12}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 1172
    .line 1173
    .line 1174
    move-result-object v12

    .line 1175
    iget-object v13, v2, Lfux;->i:Ljava/util/List;

    .line 1176
    .line 1177
    invoke-static {v13}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 1178
    .line 1179
    .line 1180
    move-result-object v13

    .line 1181
    iget-object v14, v2, Lfux;->j:Ljava/util/List;

    .line 1182
    .line 1183
    invoke-static {v14}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 1184
    .line 1185
    .line 1186
    move-result-object v14

    .line 1187
    iget-object v15, v2, Lfux;->k:Ljava/util/List;

    .line 1188
    .line 1189
    invoke-static {v15}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 1190
    .line 1191
    .line 1192
    move-result-object v15

    .line 1193
    move-object/from16 p0, v0

    .line 1194
    .line 1195
    iget-object v0, v2, Lfux;->l:Ljava/util/List;

    .line 1196
    .line 1197
    invoke-static {v0}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 1198
    .line 1199
    .line 1200
    move-result-object v16

    .line 1201
    iget-object v0, v2, Lfux;->m:Ljava/util/List;

    .line 1202
    .line 1203
    invoke-static {v0}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 1204
    .line 1205
    .line 1206
    move-result-object v17

    .line 1207
    invoke-direct/range {v3 .. v17}, Lfuw;-><init>(JLjava/lang/String;Landroid/net/Uri;Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/util/List;)V

    .line 1208
    .line 1209
    .line 1210
    invoke-interface {v1, v3}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 1211
    .line 1212
    .line 1213
    move-object/from16 v0, p0

    .line 1214
    .line 1215
    goto :goto_c

    .line 1216
    :cond_e
    return-object v1

    .line 1217
    :sswitch_data_0
    .sparse-switch
        -0x5d8d3afc -> :sswitch_9
        -0x4f32162a -> :sswitch_8
        -0x4053a7f0 -> :sswitch_7
        -0x40537289 -> :sswitch_6
        -0x23d6087c -> :sswitch_5
        0x1b3458f6 -> :sswitch_4
        0x28c7a9f2 -> :sswitch_3
        0x291e75b8 -> :sswitch_2
        0x49d22919 -> :sswitch_1
        0x794b3b73 -> :sswitch_0
    .end sparse-switch
.end method
