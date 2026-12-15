.class public final synthetic Lnuj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field public final synthetic a:Lnul;

.field public final synthetic b:Ltwi;


# direct methods
.method public synthetic constructor <init>(Lnul;Ltwi;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnuj;->a:Lnul;

    .line 5
    .line 6
    iput-object p2, p0, Lnuj;->b:Ltwi;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 27

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lnuj;->b:Ltwi;

    .line 4
    .line 5
    sget-object v2, Lwpr;->a:Lwpr;

    .line 6
    .line 7
    iget v8, v1, Ltwi;->f:I

    .line 8
    .line 9
    iget-object v3, v1, Ltwi;->h:Laaxu;

    .line 10
    .line 11
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 12
    .line 13
    .line 14
    move-result-object v3

    .line 15
    move-object v4, v2

    .line 16
    move-object v5, v4

    .line 17
    move-object v6, v5

    .line 18
    move-object v7, v6

    .line 19
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    const-string v9, "EmojiKitchenDataMddDownloader.java"

    .line 24
    .line 25
    const-string v10, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataMddDownloader"

    .line 26
    .line 27
    if-eqz v2, :cond_5

    .line 28
    .line 29
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    check-cast v2, Ltwh;

    .line 34
    .line 35
    iget-object v11, v2, Ltwh;->c:Ljava/lang/String;

    .line 36
    .line 37
    const-string v12, "ek_db_info.pb"

    .line 38
    .line 39
    invoke-virtual {v11, v12}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    .line 40
    .line 41
    .line 42
    move-result v13

    .line 43
    const-string v14, "ek_mapping.pb"

    .line 44
    .line 45
    const-string v15, "emoji_kitchen.db"

    .line 46
    .line 47
    move-object/from16 v16, v3

    .line 48
    .line 49
    const-string v3, "keyword_allowlists.pb"

    .line 50
    .line 51
    if-nez v13, :cond_0

    .line 52
    .line 53
    invoke-virtual {v11, v15}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    .line 54
    .line 55
    .line 56
    move-result v13

    .line 57
    if-nez v13, :cond_0

    .line 58
    .line 59
    invoke-virtual {v11, v14}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    .line 60
    .line 61
    .line 62
    move-result v13

    .line 63
    if-nez v13, :cond_0

    .line 64
    .line 65
    invoke-virtual {v11, v3}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    .line 66
    .line 67
    .line 68
    move-result v11

    .line 69
    if-nez v11, :cond_0

    .line 70
    .line 71
    sget-object v3, Lnul;->a:Lxhg;

    .line 72
    .line 73
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 74
    .line 75
    .line 76
    move-result-object v3

    .line 77
    check-cast v3, Lxhd;

    .line 78
    .line 79
    const-string v11, "getEmojiKitchenDataFromMdd"

    .line 80
    .line 81
    const/16 v12, 0xcd

    .line 82
    .line 83
    invoke-interface {v3, v10, v11, v12, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 84
    .line 85
    .line 86
    move-result-object v3

    .line 87
    check-cast v3, Lxhd;

    .line 88
    .line 89
    iget-object v2, v2, Ltwh;->c:Ljava/lang/String;

    .line 90
    .line 91
    iget-object v9, v1, Ltwi;->c:Ljava/lang/String;

    .line 92
    .line 93
    const-string v10, "Skipping invalid clientFile: %s in clientFileGroup: %s"

    .line 94
    .line 95
    invoke-interface {v3, v10, v2, v9}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    goto :goto_1

    .line 99
    :cond_0
    iget-object v9, v2, Ltwh;->c:Ljava/lang/String;

    .line 100
    .line 101
    iget-object v9, v2, Ltwh;->d:Ljava/lang/String;

    .line 102
    .line 103
    iget-wide v10, v2, Ltwh;->e:J

    .line 104
    .line 105
    invoke-static {v9}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 106
    .line 107
    .line 108
    move-result-object v9

    .line 109
    iget-object v10, v2, Ltwh;->c:Ljava/lang/String;

    .line 110
    .line 111
    invoke-virtual {v10, v3}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    .line 112
    .line 113
    .line 114
    move-result v3

    .line 115
    if-eqz v3, :cond_1

    .line 116
    .line 117
    new-instance v2, Lwrt;

    .line 118
    .line 119
    invoke-virtual {v9}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 120
    .line 121
    .line 122
    invoke-direct {v2, v9}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 123
    .line 124
    .line 125
    move-object v6, v2

    .line 126
    goto :goto_1

    .line 127
    :cond_1
    iget-object v3, v2, Ltwh;->c:Ljava/lang/String;

    .line 128
    .line 129
    invoke-virtual {v3, v14}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    .line 130
    .line 131
    .line 132
    move-result v3

    .line 133
    if-eqz v3, :cond_2

    .line 134
    .line 135
    new-instance v2, Lwrt;

    .line 136
    .line 137
    invoke-virtual {v9}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 138
    .line 139
    .line 140
    invoke-direct {v2, v9}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 141
    .line 142
    .line 143
    move-object v5, v2

    .line 144
    goto :goto_1

    .line 145
    :cond_2
    iget-object v3, v2, Ltwh;->c:Ljava/lang/String;

    .line 146
    .line 147
    invoke-virtual {v3, v15}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    .line 148
    .line 149
    .line 150
    move-result v3

    .line 151
    if-eqz v3, :cond_3

    .line 152
    .line 153
    new-instance v2, Lwrt;

    .line 154
    .line 155
    invoke-virtual {v9}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 156
    .line 157
    .line 158
    invoke-direct {v2, v9}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 159
    .line 160
    .line 161
    move-object v4, v2

    .line 162
    goto :goto_1

    .line 163
    :cond_3
    iget-object v2, v2, Ltwh;->c:Ljava/lang/String;

    .line 164
    .line 165
    invoke-virtual {v2, v12}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    .line 166
    .line 167
    .line 168
    move-result v2

    .line 169
    if-eqz v2, :cond_4

    .line 170
    .line 171
    new-instance v2, Lwrt;

    .line 172
    .line 173
    invoke-virtual {v9}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 174
    .line 175
    .line 176
    invoke-direct {v2, v9}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 177
    .line 178
    .line 179
    move-object v7, v2

    .line 180
    :cond_4
    :goto_1
    move-object/from16 v3, v16

    .line 181
    .line 182
    goto/16 :goto_0

    .line 183
    .line 184
    :cond_5
    iget-object v12, v0, Lnuj;->a:Lnul;

    .line 185
    .line 186
    sget-object v0, Lntv;->a:Lntv;

    .line 187
    .line 188
    sget-object v1, Lxqg;->a:Lxqg;

    .line 189
    .line 190
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 191
    .line 192
    .line 193
    move-result-object v1

    .line 194
    invoke-virtual {v1}, Laawz;->O()V

    .line 195
    .line 196
    .line 197
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 198
    .line 199
    check-cast v2, Lxqg;

    .line 200
    .line 201
    iget v3, v2, Lxqg;->b:I

    .line 202
    .line 203
    const/4 v11, 0x1

    .line 204
    or-int/2addr v3, v11

    .line 205
    iput v3, v2, Lxqg;->b:I

    .line 206
    .line 207
    iput v8, v2, Lxqg;->c:I

    .line 208
    .line 209
    invoke-virtual {v1}, Laawz;->O()V

    .line 210
    .line 211
    .line 212
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 213
    .line 214
    check-cast v2, Lxqg;

    .line 215
    .line 216
    const/4 v13, 0x2

    .line 217
    iput v13, v2, Lxqg;->d:I

    .line 218
    .line 219
    iget v3, v2, Lxqg;->b:I

    .line 220
    .line 221
    or-int/2addr v3, v13

    .line 222
    iput v3, v2, Lxqg;->b:I

    .line 223
    .line 224
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 225
    .line 226
    .line 227
    move-result-object v1

    .line 228
    new-array v2, v11, [Ljava/lang/Object;

    .line 229
    .line 230
    const/4 v14, 0x0

    .line 231
    aput-object v1, v2, v14

    .line 232
    .line 233
    iget-object v1, v12, Lnul;->j:Lqhw;

    .line 234
    .line 235
    invoke-interface {v1, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 236
    .line 237
    .line 238
    new-instance v3, Lnud;

    .line 239
    .line 240
    invoke-direct/range {v3 .. v8}, Lnud;-><init>(Lwrk;Lwrk;Lwrk;Lwrk;I)V

    .line 241
    .line 242
    .line 243
    sget-object v0, Lntv;->c:Lntv;

    .line 244
    .line 245
    new-array v2, v11, [Ljava/lang/Object;

    .line 246
    .line 247
    sget-object v4, Lntw;->a:Lntw;

    .line 248
    .line 249
    aput-object v4, v2, v14

    .line 250
    .line 251
    invoke-interface {v1, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 252
    .line 253
    .line 254
    iget v1, v3, Lnud;->e:I

    .line 255
    .line 256
    const/4 v2, -0x1

    .line 257
    const-string v4, "initDataInternal"

    .line 258
    .line 259
    const/4 v5, 0x3

    .line 260
    if-eq v1, v2, :cond_18

    .line 261
    .line 262
    iget-object v0, v3, Lnud;->d:Lwrk;

    .line 263
    .line 264
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 265
    .line 266
    .line 267
    move-result v6

    .line 268
    if-eqz v6, :cond_17

    .line 269
    .line 270
    iget-object v6, v3, Lnud;->b:Lwrk;

    .line 271
    .line 272
    invoke-virtual {v6}, Lwrk;->f()Z

    .line 273
    .line 274
    .line 275
    move-result v7

    .line 276
    if-eqz v7, :cond_17

    .line 277
    .line 278
    iget-object v7, v3, Lnud;->c:Lwrk;

    .line 279
    .line 280
    invoke-virtual {v7}, Lwrk;->f()Z

    .line 281
    .line 282
    .line 283
    move-result v8

    .line 284
    if-eqz v8, :cond_17

    .line 285
    .line 286
    iget-object v8, v3, Lnud;->a:Lwrk;

    .line 287
    .line 288
    invoke-virtual {v8}, Lwrk;->f()Z

    .line 289
    .line 290
    .line 291
    move-result v15

    .line 292
    if-eqz v15, :cond_17

    .line 293
    .line 294
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 295
    .line 296
    .line 297
    move-result-object v17

    .line 298
    invoke-virtual {v6}, Lwrk;->b()Ljava/lang/Object;

    .line 299
    .line 300
    .line 301
    move-result-object v3

    .line 302
    invoke-virtual {v7}, Lwrk;->b()Ljava/lang/Object;

    .line 303
    .line 304
    .line 305
    move-result-object v6

    .line 306
    invoke-virtual {v8}, Lwrk;->b()Ljava/lang/Object;

    .line 307
    .line 308
    .line 309
    move-result-object v7

    .line 310
    :try_start_0
    iget-object v0, v12, Lnul;->i:Lqbu;

    .line 311
    .line 312
    sget-object v15, Lntk;->a:Lntk;

    .line 313
    .line 314
    invoke-interface {v15}, Laayi;->I()Laayo;

    .line 315
    .line 316
    .line 317
    move-result-object v15
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1

    .line 318
    const/16 p0, 0x0

    .line 319
    .line 320
    :try_start_1
    new-instance v8, Lvnx;

    .line 321
    .line 322
    invoke-direct {v8, v15}, Lvnx;-><init>(Laayo;)V

    .line 323
    .line 324
    .line 325
    move-object/from16 v15, v17

    .line 326
    .line 327
    check-cast v15, Landroid/net/Uri;

    .line 328
    .line 329
    invoke-virtual {v0, v15, v8}, Lqbu;->c(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;

    .line 330
    .line 331
    .line 332
    move-result-object v0

    .line 333
    check-cast v0, Lntk;

    .line 334
    .line 335
    new-instance v8, Lwrt;

    .line 336
    .line 337
    if-eqz v0, :cond_6

    .line 338
    .line 339
    invoke-direct {v8, v0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 340
    .line 341
    .line 342
    move-object/from16 v26, v8

    .line 343
    .line 344
    move-object/from16 v8, v17

    .line 345
    .line 346
    goto :goto_3

    .line 347
    :cond_6
    throw p0
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0

    .line 348
    :catch_0
    move-exception v0

    .line 349
    goto :goto_2

    .line 350
    :catch_1
    move-exception v0

    .line 351
    const/16 p0, 0x0

    .line 352
    .line 353
    :goto_2
    move-object/from16 v22, v0

    .line 354
    .line 355
    sget-object v0, Lnul;->a:Lxhg;

    .line 356
    .line 357
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 358
    .line 359
    .line 360
    move-result-object v15

    .line 361
    const/16 v20, 0x2a8

    .line 362
    .line 363
    const-string v21, "EmojiKitchenDataMddDownloader.java"

    .line 364
    .line 365
    const-string v16, "Failed to load ek database info from file: %s"

    .line 366
    .line 367
    const-string v18, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataMddDownloader"

    .line 368
    .line 369
    const-string v19, "getEmojiKitchenDbInfoFromFileUri"

    .line 370
    .line 371
    invoke-static/range {v15 .. v22}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 372
    .line 373
    .line 374
    move-object/from16 v8, v17

    .line 375
    .line 376
    sget-object v0, Lwpr;->a:Lwpr;

    .line 377
    .line 378
    move-object/from16 v26, v0

    .line 379
    .line 380
    :goto_3
    invoke-virtual/range {v26 .. v26}, Lwrk;->f()Z

    .line 381
    .line 382
    .line 383
    move-result v0

    .line 384
    const/4 v15, 0x4

    .line 385
    if-nez v0, :cond_7

    .line 386
    .line 387
    sget-object v0, Lnul;->a:Lxhg;

    .line 388
    .line 389
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 390
    .line 391
    .line 392
    move-result-object v0

    .line 393
    check-cast v0, Lxhd;

    .line 394
    .line 395
    const/16 v2, 0x172

    .line 396
    .line 397
    invoke-interface {v0, v10, v4, v2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 398
    .line 399
    .line 400
    move-result-object v0

    .line 401
    check-cast v0, Lxhd;

    .line 402
    .line 403
    const-string v2, "No EmojiKitchenDatabaseInfo available."

    .line 404
    .line 405
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 406
    .line 407
    .line 408
    invoke-virtual {v12, v1, v15}, Lnul;->c(II)V

    .line 409
    .line 410
    .line 411
    sget-object v0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 412
    .line 413
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 414
    .line 415
    .line 416
    move-result-object v1

    .line 417
    const-string v2, "Failed to load ek_db_info.pb (dataVersion=%d, uri=%s)."

    .line 418
    .line 419
    invoke-virtual {v0, v2, v1, v8}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 420
    .line 421
    .line 422
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 423
    .line 424
    sget-object v1, Lorm;->a:Lxhg;

    .line 425
    .line 426
    new-instance v1, Lybx;

    .line 427
    .line 428
    invoke-direct {v1, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 429
    .line 430
    .line 431
    invoke-static {v1}, Lorm;->i(Lycb;)Lorm;

    .line 432
    .line 433
    .line 434
    move-result-object v0

    .line 435
    return-object v0

    .line 436
    :cond_7
    sget-object v0, Lnul;->a:Lxhg;

    .line 437
    .line 438
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 439
    .line 440
    .line 441
    move-result-object v0

    .line 442
    check-cast v0, Lxhd;

    .line 443
    .line 444
    const/16 v8, 0x179

    .line 445
    .line 446
    invoke-interface {v0, v10, v4, v8, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 447
    .line 448
    .line 449
    move-result-object v0

    .line 450
    check-cast v0, Lxhd;

    .line 451
    .line 452
    invoke-virtual/range {v26 .. v26}, Lwrk;->b()Ljava/lang/Object;

    .line 453
    .line 454
    .line 455
    move-result-object v8

    .line 456
    check-cast v8, Lntk;

    .line 457
    .line 458
    iget v8, v8, Lntk;->b:I

    .line 459
    .line 460
    move/from16 v16, v14

    .line 461
    .line 462
    const-string v14, "EmojiKitchenDatabaseInfo version: %d, current schema version: %d"

    .line 463
    .line 464
    invoke-interface {v0, v14, v8, v5}, Lxhd;->z(Ljava/lang/String;II)V

    .line 465
    .line 466
    .line 467
    invoke-virtual/range {v26 .. v26}, Lwrk;->b()Ljava/lang/Object;

    .line 468
    .line 469
    .line 470
    move-result-object v0

    .line 471
    check-cast v0, Lntk;

    .line 472
    .line 473
    iget v0, v0, Lntk;->b:I

    .line 474
    .line 475
    if-le v0, v5, :cond_8

    .line 476
    .line 477
    sget-object v0, Lnul;->a:Lxhg;

    .line 478
    .line 479
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 480
    .line 481
    .line 482
    move-result-object v0

    .line 483
    check-cast v0, Lxhd;

    .line 484
    .line 485
    const/16 v2, 0x17d

    .line 486
    .line 487
    invoke-interface {v0, v10, v4, v2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 488
    .line 489
    .line 490
    move-result-object v0

    .line 491
    check-cast v0, Lxhd;

    .line 492
    .line 493
    invoke-virtual/range {v26 .. v26}, Lwrk;->b()Ljava/lang/Object;

    .line 494
    .line 495
    .line 496
    move-result-object v2

    .line 497
    check-cast v2, Lntk;

    .line 498
    .line 499
    iget v2, v2, Lntk;->b:I

    .line 500
    .line 501
    const-string v3, "Don\'t support downgrade. Ignored data pack with schema version: %d, while current database schema version is: %d."

    .line 502
    .line 503
    invoke-interface {v0, v3, v2, v5}, Lxhd;->z(Ljava/lang/String;II)V

    .line 504
    .line 505
    .line 506
    invoke-virtual {v12, v1, v5}, Lnul;->c(II)V

    .line 507
    .line 508
    .line 509
    sget-object v0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 510
    .line 511
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 512
    .line 513
    .line 514
    move-result-object v1

    .line 515
    invoke-virtual/range {v26 .. v26}, Lwrk;->b()Ljava/lang/Object;

    .line 516
    .line 517
    .line 518
    move-result-object v2

    .line 519
    check-cast v2, Lntk;

    .line 520
    .line 521
    iget v2, v2, Lntk;->b:I

    .line 522
    .line 523
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 524
    .line 525
    .line 526
    move-result-object v2

    .line 527
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 528
    .line 529
    .line 530
    move-result-object v3

    .line 531
    new-array v4, v11, [Ljava/lang/Object;

    .line 532
    .line 533
    aput-object v3, v4, v16

    .line 534
    .line 535
    const-string v3, "Ignored data pack with unsupported schema downgrade (dataVersion=%d, packSchemaVersion=%d, clientSchemaVersion=%d)."

    .line 536
    .line 537
    invoke-virtual {v0, v3, v1, v2, v4}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 538
    .line 539
    .line 540
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 541
    .line 542
    sget-object v1, Lorm;->a:Lxhg;

    .line 543
    .line 544
    new-instance v1, Lybx;

    .line 545
    .line 546
    invoke-direct {v1, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 547
    .line 548
    .line 549
    invoke-static {v1}, Lorm;->i(Lycb;)Lorm;

    .line 550
    .line 551
    .line 552
    move-result-object v0

    .line 553
    return-object v0

    .line 554
    :cond_8
    :try_start_2
    iget-object v0, v12, Lnul;->i:Lqbu;

    .line 555
    .line 556
    sget-object v8, Lntl;->a:Lntl;

    .line 557
    .line 558
    invoke-interface {v8}, Laayi;->I()Laayo;

    .line 559
    .line 560
    .line 561
    move-result-object v8

    .line 562
    new-instance v14, Lvnx;

    .line 563
    .line 564
    invoke-direct {v14, v8}, Lvnx;-><init>(Laayo;)V

    .line 565
    .line 566
    .line 567
    move-object v8, v3

    .line 568
    check-cast v8, Landroid/net/Uri;

    .line 569
    .line 570
    invoke-virtual {v0, v8, v14}, Lqbu;->c(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;

    .line 571
    .line 572
    .line 573
    move-result-object v0

    .line 574
    check-cast v0, Lntl;

    .line 575
    .line 576
    iget-object v8, v0, Lntl;->b:Laayf;

    .line 577
    .line 578
    invoke-static {v8}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 579
    .line 580
    .line 581
    move-result-object v8

    .line 582
    invoke-interface {v8}, Ljava/util/Map;->size()I

    .line 583
    .line 584
    .line 585
    iget-object v0, v0, Lntl;->b:Laayf;

    .line 586
    .line 587
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 588
    .line 589
    .line 590
    move-result-object v0

    .line 591
    invoke-static {v0}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 592
    .line 593
    .line 594
    move-result-object v0

    .line 595
    new-instance v8, Lwrt;

    .line 596
    .line 597
    if-eqz v0, :cond_9

    .line 598
    .line 599
    invoke-direct {v8, v0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 600
    .line 601
    .line 602
    goto :goto_4

    .line 603
    :cond_9
    throw p0
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_2

    .line 604
    :catch_2
    move-exception v0

    .line 605
    move-object/from16 v25, v0

    .line 606
    .line 607
    sget-object v0, Lnul;->a:Lxhg;

    .line 608
    .line 609
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 610
    .line 611
    .line 612
    move-result-object v18

    .line 613
    const/16 v23, 0x2b7

    .line 614
    .line 615
    const-string v24, "EmojiKitchenDataMddDownloader.java"

    .line 616
    .line 617
    const-string v19, "Failed to load ek mapping from file: %s"

    .line 618
    .line 619
    const-string v21, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataMddDownloader"

    .line 620
    .line 621
    const-string v22, "getEmojiKitchenMappingFromFileUri"

    .line 622
    .line 623
    move-object/from16 v20, v3

    .line 624
    .line 625
    invoke-static/range {v18 .. v25}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 626
    .line 627
    .line 628
    sget-object v8, Lwpr;->a:Lwpr;

    .line 629
    .line 630
    :goto_4
    move-object v14, v8

    .line 631
    invoke-virtual {v14}, Lwrk;->f()Z

    .line 632
    .line 633
    .line 634
    move-result v0

    .line 635
    if-nez v0, :cond_a

    .line 636
    .line 637
    sget-object v0, Lnul;->a:Lxhg;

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
    const/16 v2, 0x18e

    .line 646
    .line 647
    invoke-interface {v0, v10, v4, v2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 648
    .line 649
    .line 650
    move-result-object v0

    .line 651
    check-cast v0, Lxhd;

    .line 652
    .line 653
    const-string v2, "No EmojiKitchenMapping available."

    .line 654
    .line 655
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 656
    .line 657
    .line 658
    invoke-virtual {v12, v1, v15}, Lnul;->c(II)V

    .line 659
    .line 660
    .line 661
    sget-object v0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 662
    .line 663
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 664
    .line 665
    .line 666
    move-result-object v1

    .line 667
    const-string v2, "Failed to load ek_mapping.pb (dataVersion=%d, uri=%s)."

    .line 668
    .line 669
    invoke-virtual {v0, v2, v1, v3}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 670
    .line 671
    .line 672
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 673
    .line 674
    sget-object v1, Lorm;->a:Lxhg;

    .line 675
    .line 676
    new-instance v1, Lybx;

    .line 677
    .line 678
    invoke-direct {v1, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 679
    .line 680
    .line 681
    invoke-static {v1}, Lorm;->i(Lycb;)Lorm;

    .line 682
    .line 683
    .line 684
    move-result-object v0

    .line 685
    return-object v0

    .line 686
    :cond_a
    :try_start_3
    iget-object v0, v12, Lnul;->i:Lqbu;

    .line 687
    .line 688
    sget-object v3, Lntp;->a:Lntp;

    .line 689
    .line 690
    invoke-interface {v3}, Laayi;->I()Laayo;

    .line 691
    .line 692
    .line 693
    move-result-object v3

    .line 694
    new-instance v8, Lvnx;

    .line 695
    .line 696
    invoke-direct {v8, v3}, Lvnx;-><init>(Laayo;)V

    .line 697
    .line 698
    .line 699
    move-object v3, v6

    .line 700
    check-cast v3, Landroid/net/Uri;

    .line 701
    .line 702
    invoke-virtual {v0, v3, v8}, Lqbu;->c(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;

    .line 703
    .line 704
    .line 705
    move-result-object v0

    .line 706
    check-cast v0, Lntp;

    .line 707
    .line 708
    new-instance v3, Lwrt;

    .line 709
    .line 710
    if-eqz v0, :cond_b

    .line 711
    .line 712
    invoke-direct {v3, v0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 713
    .line 714
    .line 715
    move-object v0, v3

    .line 716
    move-object v3, v6

    .line 717
    goto :goto_5

    .line 718
    :cond_b
    throw p0
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_3

    .line 719
    :catch_3
    move-exception v0

    .line 720
    move-object/from16 v25, v0

    .line 721
    .line 722
    sget-object v0, Lnul;->a:Lxhg;

    .line 723
    .line 724
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 725
    .line 726
    .line 727
    move-result-object v18

    .line 728
    const/16 v23, 0x2c5

    .line 729
    .line 730
    const-string v24, "EmojiKitchenDataMddDownloader.java"

    .line 731
    .line 732
    const-string v19, "Failed to load keyword allowlists from file: %s"

    .line 733
    .line 734
    const-string v21, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataMddDownloader"

    .line 735
    .line 736
    const-string v22, "getKeywordAllowlistsFromFileUri"

    .line 737
    .line 738
    move-object/from16 v20, v6

    .line 739
    .line 740
    invoke-static/range {v18 .. v25}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 741
    .line 742
    .line 743
    move-object/from16 v3, v20

    .line 744
    .line 745
    sget-object v0, Lwpr;->a:Lwpr;

    .line 746
    .line 747
    :goto_5
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 748
    .line 749
    .line 750
    move-result v6

    .line 751
    if-nez v6, :cond_c

    .line 752
    .line 753
    sget-object v0, Lnul;->a:Lxhg;

    .line 754
    .line 755
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 756
    .line 757
    .line 758
    move-result-object v0

    .line 759
    check-cast v0, Lxhd;

    .line 760
    .line 761
    const/16 v2, 0x198

    .line 762
    .line 763
    invoke-interface {v0, v10, v4, v2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 764
    .line 765
    .line 766
    move-result-object v0

    .line 767
    check-cast v0, Lxhd;

    .line 768
    .line 769
    const-string v2, "No keyword allowlist available."

    .line 770
    .line 771
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 772
    .line 773
    .line 774
    invoke-virtual {v12, v1, v15}, Lnul;->c(II)V

    .line 775
    .line 776
    .line 777
    sget-object v0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 778
    .line 779
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 780
    .line 781
    .line 782
    move-result-object v1

    .line 783
    const-string v2, "Failed to load keyword_allowlists.pb (dataVersion=%d, uri=%s)."

    .line 784
    .line 785
    invoke-virtual {v0, v2, v1, v3}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 786
    .line 787
    .line 788
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 789
    .line 790
    sget-object v1, Lorm;->a:Lxhg;

    .line 791
    .line 792
    new-instance v1, Lybx;

    .line 793
    .line 794
    invoke-direct {v1, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 795
    .line 796
    .line 797
    invoke-static {v1}, Lorm;->i(Lycb;)Lorm;

    .line 798
    .line 799
    .line 800
    move-result-object v0

    .line 801
    return-object v0

    .line 802
    :cond_c
    sget-object v3, Lwpr;->a:Lwpr;

    .line 803
    .line 804
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 805
    .line 806
    .line 807
    move-result-object v0

    .line 808
    check-cast v0, Lntp;

    .line 809
    .line 810
    iget-object v0, v0, Lntp;->b:Laaxu;

    .line 811
    .line 812
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 813
    .line 814
    .line 815
    move-result-object v0

    .line 816
    move-object v6, v3

    .line 817
    move-object v8, v6

    .line 818
    :goto_6
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 819
    .line 820
    .line 821
    move-result v17

    .line 822
    if-eqz v17, :cond_10

    .line 823
    .line 824
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 825
    .line 826
    .line 827
    move-result-object v17

    .line 828
    move-object/from16 v13, v17

    .line 829
    .line 830
    check-cast v13, Lnto;

    .line 831
    .line 832
    iget v2, v13, Lnto;->b:I

    .line 833
    .line 834
    invoke-static {v2}, La;->aw(I)I

    .line 835
    .line 836
    .line 837
    move-result v11

    .line 838
    if-eqz v11, :cond_d

    .line 839
    .line 840
    const/4 v15, 0x5

    .line 841
    if-ne v11, v15, :cond_d

    .line 842
    .line 843
    iget-object v2, v13, Lnto;->c:Laaxu;

    .line 844
    .line 845
    invoke-static {v2}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 846
    .line 847
    .line 848
    move-result-object v2

    .line 849
    new-instance v6, Lwrt;

    .line 850
    .line 851
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 852
    .line 853
    .line 854
    invoke-direct {v6, v2}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 855
    .line 856
    .line 857
    goto :goto_7

    .line 858
    :cond_d
    invoke-static {v2}, La;->aw(I)I

    .line 859
    .line 860
    .line 861
    move-result v11

    .line 862
    if-eqz v11, :cond_e

    .line 863
    .line 864
    if-ne v11, v5, :cond_e

    .line 865
    .line 866
    iget-object v2, v13, Lnto;->c:Laaxu;

    .line 867
    .line 868
    invoke-static {v2}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 869
    .line 870
    .line 871
    move-result-object v2

    .line 872
    new-instance v3, Lwrt;

    .line 873
    .line 874
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 875
    .line 876
    .line 877
    invoke-direct {v3, v2}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 878
    .line 879
    .line 880
    goto :goto_7

    .line 881
    :cond_e
    invoke-static {v2}, La;->aw(I)I

    .line 882
    .line 883
    .line 884
    move-result v2

    .line 885
    if-eqz v2, :cond_f

    .line 886
    .line 887
    const/4 v11, 0x4

    .line 888
    if-ne v2, v11, :cond_f

    .line 889
    .line 890
    iget-object v2, v13, Lnto;->c:Laaxu;

    .line 891
    .line 892
    invoke-static {v2}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 893
    .line 894
    .line 895
    move-result-object v2

    .line 896
    new-instance v8, Lwrt;

    .line 897
    .line 898
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 899
    .line 900
    .line 901
    invoke-direct {v8, v2}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 902
    .line 903
    .line 904
    :cond_f
    :goto_7
    goto :goto_6

    .line 905
    :cond_10
    invoke-virtual {v3}, Lwrk;->f()Z

    .line 906
    .line 907
    .line 908
    move-result v0

    .line 909
    const/4 v2, 0x7

    .line 910
    if-nez v0, :cond_11

    .line 911
    .line 912
    sget-object v0, Lnul;->a:Lxhg;

    .line 913
    .line 914
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 915
    .line 916
    .line 917
    move-result-object v0

    .line 918
    check-cast v0, Lxhd;

    .line 919
    .line 920
    const/16 v3, 0x1ad

    .line 921
    .line 922
    invoke-interface {v0, v10, v4, v3, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 923
    .line 924
    .line 925
    move-result-object v0

    .line 926
    check-cast v0, Lxhd;

    .line 927
    .line 928
    const-string v3, "No ek keyword allowlist available."

    .line 929
    .line 930
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 931
    .line 932
    .line 933
    invoke-virtual {v12, v1, v2}, Lnul;->c(II)V

    .line 934
    .line 935
    .line 936
    sget-object v0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 937
    .line 938
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 939
    .line 940
    .line 941
    move-result-object v1

    .line 942
    invoke-virtual {v6}, Lwrk;->f()Z

    .line 943
    .line 944
    .line 945
    move-result v2

    .line 946
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 947
    .line 948
    .line 949
    move-result-object v2

    .line 950
    invoke-virtual {v8}, Lwrk;->f()Z

    .line 951
    .line 952
    .line 953
    move-result v3

    .line 954
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 955
    .line 956
    .line 957
    move-result-object v3

    .line 958
    const/4 v4, 0x1

    .line 959
    new-array v4, v4, [Ljava/lang/Object;

    .line 960
    .line 961
    aput-object v3, v4, v16

    .line 962
    .line 963
    const-string v3, "Missing ek keyword allowlist (dataVersion=%d, hasAe=%s, hasContextualEk=%s)."

    .line 964
    .line 965
    invoke-virtual {v0, v3, v1, v2, v4}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 966
    .line 967
    .line 968
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 969
    .line 970
    sget-object v1, Lorm;->a:Lxhg;

    .line 971
    .line 972
    new-instance v1, Lybx;

    .line 973
    .line 974
    invoke-direct {v1, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 975
    .line 976
    .line 977
    invoke-static {v1}, Lorm;->i(Lycb;)Lorm;

    .line 978
    .line 979
    .line 980
    move-result-object v0

    .line 981
    return-object v0

    .line 982
    :cond_11
    invoke-virtual {v6}, Lwrk;->f()Z

    .line 983
    .line 984
    .line 985
    move-result v0

    .line 986
    if-nez v0, :cond_12

    .line 987
    .line 988
    sget-object v0, Lnul;->a:Lxhg;

    .line 989
    .line 990
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 991
    .line 992
    .line 993
    move-result-object v0

    .line 994
    check-cast v0, Lxhd;

    .line 995
    .line 996
    const/16 v3, 0x1b5

    .line 997
    .line 998
    invoke-interface {v0, v10, v4, v3, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 999
    .line 1000
    .line 1001
    move-result-object v0

    .line 1002
    check-cast v0, Lxhd;

    .line 1003
    .line 1004
    const-string v3, "No ae keyword allowlist available."

    .line 1005
    .line 1006
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 1007
    .line 1008
    .line 1009
    invoke-virtual {v12, v1, v2}, Lnul;->c(II)V

    .line 1010
    .line 1011
    .line 1012
    sget-object v0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 1013
    .line 1014
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1015
    .line 1016
    .line 1017
    move-result-object v1

    .line 1018
    invoke-virtual {v8}, Lwrk;->f()Z

    .line 1019
    .line 1020
    .line 1021
    move-result v2

    .line 1022
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1023
    .line 1024
    .line 1025
    move-result-object v2

    .line 1026
    const-string v3, "Missing ae keyword allowlist (dataVersion=%d, hasContextualEk=%s)."

    .line 1027
    .line 1028
    invoke-virtual {v0, v3, v1, v2}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1029
    .line 1030
    .line 1031
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 1032
    .line 1033
    sget-object v1, Lorm;->a:Lxhg;

    .line 1034
    .line 1035
    new-instance v1, Lybx;

    .line 1036
    .line 1037
    invoke-direct {v1, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 1038
    .line 1039
    .line 1040
    invoke-static {v1}, Lorm;->i(Lycb;)Lorm;

    .line 1041
    .line 1042
    .line 1043
    move-result-object v0

    .line 1044
    return-object v0

    .line 1045
    :cond_12
    invoke-virtual {v8}, Lwrk;->f()Z

    .line 1046
    .line 1047
    .line 1048
    move-result v0

    .line 1049
    if-nez v0, :cond_13

    .line 1050
    .line 1051
    sget-object v0, Lnul;->a:Lxhg;

    .line 1052
    .line 1053
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1054
    .line 1055
    .line 1056
    move-result-object v0

    .line 1057
    check-cast v0, Lxhd;

    .line 1058
    .line 1059
    const/16 v3, 0x1bd

    .line 1060
    .line 1061
    invoke-interface {v0, v10, v4, v3, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1062
    .line 1063
    .line 1064
    move-result-object v0

    .line 1065
    check-cast v0, Lxhd;

    .line 1066
    .line 1067
    const-string v3, "No contextual ek keyword allowlist available."

    .line 1068
    .line 1069
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 1070
    .line 1071
    .line 1072
    invoke-virtual {v12, v1, v2}, Lnul;->c(II)V

    .line 1073
    .line 1074
    .line 1075
    sget-object v0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 1076
    .line 1077
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1078
    .line 1079
    .line 1080
    move-result-object v1

    .line 1081
    const-string v2, "Missing contextual ek keyword allowlist (dataVersion=%d)."

    .line 1082
    .line 1083
    invoke-virtual {v0, v2, v1}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1084
    .line 1085
    .line 1086
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 1087
    .line 1088
    sget-object v1, Lorm;->a:Lxhg;

    .line 1089
    .line 1090
    new-instance v1, Lybx;

    .line 1091
    .line 1092
    invoke-direct {v1, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 1093
    .line 1094
    .line 1095
    invoke-static {v1}, Lorm;->i(Lycb;)Lorm;

    .line 1096
    .line 1097
    .line 1098
    move-result-object v0

    .line 1099
    return-object v0

    .line 1100
    :cond_13
    invoke-virtual {v3}, Lwrk;->b()Ljava/lang/Object;

    .line 1101
    .line 1102
    .line 1103
    move-result-object v0

    .line 1104
    invoke-virtual {v6}, Lwrk;->b()Ljava/lang/Object;

    .line 1105
    .line 1106
    .line 1107
    move-result-object v2

    .line 1108
    invoke-virtual {v8}, Lwrk;->b()Ljava/lang/Object;

    .line 1109
    .line 1110
    .line 1111
    move-result-object v3

    .line 1112
    invoke-virtual/range {v26 .. v26}, Lwrk;->b()Ljava/lang/Object;

    .line 1113
    .line 1114
    .line 1115
    move-result-object v4

    .line 1116
    iget-object v6, v12, Lnul;->h:Lqzm;

    .line 1117
    .line 1118
    iget-object v8, v12, Lnul;->g:Landroid/content/Context;

    .line 1119
    .line 1120
    sget-object v11, Lnuo;->a:Lxhg;

    .line 1121
    .line 1122
    const-string v11, "pref_emoji_kitchen_data_version"

    .line 1123
    .line 1124
    const/4 v13, -0x1

    .line 1125
    invoke-virtual {v6, v11, v13}, Lcgm;->b(Ljava/lang/String;I)I

    .line 1126
    .line 1127
    .line 1128
    move-result v15

    .line 1129
    if-ne v15, v1, :cond_14

    .line 1130
    .line 1131
    invoke-static {v8, v15}, Lnuo;->b(Landroid/content/Context;I)Z

    .line 1132
    .line 1133
    .line 1134
    move-result v13

    .line 1135
    if-nez v13, :cond_15

    .line 1136
    .line 1137
    :cond_14
    const/4 v13, 0x1

    .line 1138
    goto :goto_8

    .line 1139
    :cond_15
    move/from16 v13, v16

    .line 1140
    .line 1141
    :goto_8
    check-cast v4, Lntk;

    .line 1142
    .line 1143
    iget v15, v4, Lntk;->b:I

    .line 1144
    .line 1145
    move/from16 v21, v5

    .line 1146
    .line 1147
    invoke-static {v1}, Lnuo;->a(I)Ljava/lang/String;

    .line 1148
    .line 1149
    .line 1150
    move-result-object v5

    .line 1151
    if-nez v13, :cond_16

    .line 1152
    .line 1153
    sget-object v6, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 1154
    .line 1155
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1156
    .line 1157
    .line 1158
    move-result-object v7

    .line 1159
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1160
    .line 1161
    .line 1162
    move-result-object v9

    .line 1163
    const/4 v10, 0x2

    .line 1164
    new-array v11, v10, [Ljava/lang/Object;

    .line 1165
    .line 1166
    aput-object v9, v11, v16

    .line 1167
    .line 1168
    invoke-static/range {v21 .. v21}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1169
    .line 1170
    .line 1171
    move-result-object v9

    .line 1172
    const/16 v19, 0x1

    .line 1173
    .line 1174
    aput-object v9, v11, v19

    .line 1175
    .line 1176
    const-string v9, "Loading existing database: %s (dataVersion=%d, packSchemaVersion=%d, targetSchemaVersion=%d)."

    .line 1177
    .line 1178
    invoke-virtual {v6, v9, v5, v7, v11}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 1179
    .line 1180
    .line 1181
    invoke-static {v8, v5}, Lnul;->a(Landroid/content/Context;Ljava/lang/String;)Lcib;

    .line 1182
    .line 1183
    .line 1184
    move-result-object v5

    .line 1185
    invoke-virtual {v5}, Lcib;->a()Lcig;

    .line 1186
    .line 1187
    .line 1188
    move-result-object v5

    .line 1189
    check-cast v5, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;

    .line 1190
    .line 1191
    move-object/from16 v22, v0

    .line 1192
    .line 1193
    goto :goto_9

    .line 1194
    :cond_16
    const/4 v13, -0x1

    .line 1195
    invoke-virtual {v6, v11, v13}, Lcgm;->b(Ljava/lang/String;I)I

    .line 1196
    .line 1197
    .line 1198
    move-result v6

    .line 1199
    sget-object v11, Lnul;->a:Lxhg;

    .line 1200
    .line 1201
    invoke-virtual {v11}, Lxgw;->b()Lxhu;

    .line 1202
    .line 1203
    .line 1204
    move-result-object v11

    .line 1205
    check-cast v11, Lxhd;

    .line 1206
    .line 1207
    const-string v13, "getOrCreateEmojiKitchenDatabase"

    .line 1208
    .line 1209
    move-object/from16 v22, v0

    .line 1210
    .line 1211
    const/16 v0, 0x23a

    .line 1212
    .line 1213
    invoke-interface {v11, v10, v13, v0, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1214
    .line 1215
    .line 1216
    move-result-object v0

    .line 1217
    check-cast v0, Lxhd;

    .line 1218
    .line 1219
    const-string v9, "Creating new EmojiKitchenDatabase with version: %d"

    .line 1220
    .line 1221
    invoke-interface {v0, v9, v1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 1222
    .line 1223
    .line 1224
    sget-object v0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 1225
    .line 1226
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1227
    .line 1228
    .line 1229
    move-result-object v9

    .line 1230
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1231
    .line 1232
    .line 1233
    move-result-object v6

    .line 1234
    move/from16 v10, v21

    .line 1235
    .line 1236
    new-array v11, v10, [Ljava/lang/Object;

    .line 1237
    .line 1238
    aput-object v6, v11, v16

    .line 1239
    .line 1240
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1241
    .line 1242
    .line 1243
    move-result-object v6

    .line 1244
    const/16 v19, 0x1

    .line 1245
    .line 1246
    aput-object v6, v11, v19

    .line 1247
    .line 1248
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1249
    .line 1250
    .line 1251
    move-result-object v6

    .line 1252
    const/16 v18, 0x2

    .line 1253
    .line 1254
    aput-object v6, v11, v18

    .line 1255
    .line 1256
    const-string v6, "Creating new database: %s (dataVersion=%d, prevDataVersion=%d, prepackagedSchemaVersion=%d, targetSchemaVersion=%d)."

    .line 1257
    .line 1258
    invoke-virtual {v0, v6, v5, v9, v11}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 1259
    .line 1260
    .line 1261
    new-instance v0, Lkfv;

    .line 1262
    .line 1263
    const/16 v6, 0x8

    .line 1264
    .line 1265
    invoke-direct {v0, v12, v7, v6}, Lkfv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 1266
    .line 1267
    .line 1268
    invoke-static {v8, v5}, Lnul;->a(Landroid/content/Context;Ljava/lang/String;)Lcib;

    .line 1269
    .line 1270
    .line 1271
    move-result-object v6

    .line 1272
    new-instance v7, Lcid;

    .line 1273
    .line 1274
    invoke-direct {v7, v5, v15}, Lcid;-><init>(Ljava/lang/String;I)V

    .line 1275
    .line 1276
    .line 1277
    iput-object v7, v6, Lcib;->a:Lcid;

    .line 1278
    .line 1279
    iput-object v0, v6, Lcib;->i:Ljava/util/concurrent/Callable;

    .line 1280
    .line 1281
    invoke-virtual {v6}, Lcib;->c()V

    .line 1282
    .line 1283
    .line 1284
    invoke-virtual {v6}, Lcib;->a()Lcig;

    .line 1285
    .line 1286
    .line 1287
    move-result-object v0

    .line 1288
    move-object v5, v0

    .line 1289
    check-cast v5, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;

    .line 1290
    .line 1291
    :goto_9
    move/from16 v6, v16

    .line 1292
    .line 1293
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 1294
    .line 1295
    .line 1296
    move-result-wide v16

    .line 1297
    invoke-virtual {v5}, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->A()Lnus;

    .line 1298
    .line 1299
    .line 1300
    move-result-object v0

    .line 1301
    check-cast v0, Lnuv;

    .line 1302
    .line 1303
    iget-object v0, v0, Lnuv;->a:Lcig;

    .line 1304
    .line 1305
    new-instance v7, Lexv;

    .line 1306
    .line 1307
    const/4 v8, 0x6

    .line 1308
    invoke-direct {v7, v8}, Lexv;-><init>(I)V

    .line 1309
    .line 1310
    .line 1311
    invoke-static {v0, v7}, Lcii;->n(Lcig;Lacxs;)Lycb;

    .line 1312
    .line 1313
    .line 1314
    move-result-object v0

    .line 1315
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 1316
    .line 1317
    .line 1318
    move-result-object v0

    .line 1319
    invoke-virtual {v5}, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->z()Lnty;

    .line 1320
    .line 1321
    .line 1322
    move-result-object v7

    .line 1323
    check-cast v7, Lnua;

    .line 1324
    .line 1325
    iget-object v7, v7, Lnua;->a:Lcig;

    .line 1326
    .line 1327
    new-instance v8, Lexv;

    .line 1328
    .line 1329
    const/4 v11, 0x4

    .line 1330
    invoke-direct {v8, v11}, Lexv;-><init>(I)V

    .line 1331
    .line 1332
    .line 1333
    invoke-static {v7, v8}, Lcii;->n(Lcig;Lacxs;)Lycb;

    .line 1334
    .line 1335
    .line 1336
    move-result-object v7

    .line 1337
    invoke-static {v7}, Lorm;->i(Lycb;)Lorm;

    .line 1338
    .line 1339
    .line 1340
    move-result-object v7

    .line 1341
    const/4 v10, 0x2

    .line 1342
    new-array v8, v10, [Lycb;

    .line 1343
    .line 1344
    aput-object v0, v8, v6

    .line 1345
    .line 1346
    const/16 v19, 0x1

    .line 1347
    .line 1348
    aput-object v7, v8, v19

    .line 1349
    .line 1350
    new-instance v9, Llut;

    .line 1351
    .line 1352
    new-instance v10, Laccp;

    .line 1353
    .line 1354
    invoke-static {v8}, Lwyx;->p([Ljava/lang/Object;)Lwyx;

    .line 1355
    .line 1356
    .line 1357
    move-result-object v8

    .line 1358
    invoke-direct {v10, v6, v8}, Laccp;-><init>(ZLwyx;)V

    .line 1359
    .line 1360
    .line 1361
    move-object/from16 v6, p0

    .line 1362
    .line 1363
    invoke-direct {v9, v10, v6}, Llut;-><init>(Ljava/lang/Object;[B)V

    .line 1364
    .line 1365
    .line 1366
    new-instance v15, Lnuh;

    .line 1367
    .line 1368
    move-object/from16 v18, v0

    .line 1369
    .line 1370
    move/from16 v21, v1

    .line 1371
    .line 1372
    move-object/from16 v20, v4

    .line 1373
    .line 1374
    move-object/from16 v19, v7

    .line 1375
    .line 1376
    invoke-direct/range {v15 .. v21}, Lnuh;-><init>(JLorm;Lorm;Lntk;I)V

    .line 1377
    .line 1378
    .line 1379
    move/from16 v13, v21

    .line 1380
    .line 1381
    iget-object v0, v12, Lnul;->f:Ljava/util/concurrent/Executor;

    .line 1382
    .line 1383
    invoke-virtual {v9, v15, v0}, Llut;->l(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 1384
    .line 1385
    .line 1386
    move-result-object v1

    .line 1387
    new-instance v4, Lnug;

    .line 1388
    .line 1389
    invoke-direct {v4, v12, v13, v5}, Lnug;-><init>(Lnul;ILcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;)V

    .line 1390
    .line 1391
    .line 1392
    invoke-virtual {v1, v4, v0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 1393
    .line 1394
    .line 1395
    move-result-object v1

    .line 1396
    new-instance v11, Lnuf;

    .line 1397
    .line 1398
    move-object/from16 v17, v3

    .line 1399
    .line 1400
    check-cast v17, Lxaf;

    .line 1401
    .line 1402
    move-object/from16 v16, v2

    .line 1403
    .line 1404
    check-cast v16, Lxaf;

    .line 1405
    .line 1406
    move-object/from16 v15, v22

    .line 1407
    .line 1408
    check-cast v15, Lxaf;

    .line 1409
    .line 1410
    move-object/from16 v18, v26

    .line 1411
    .line 1412
    invoke-direct/range {v11 .. v18}, Lnuf;-><init>(Lnul;ILwrk;Lxaf;Lxaf;Lxaf;Lwrk;)V

    .line 1413
    .line 1414
    .line 1415
    invoke-virtual {v1, v11, v0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 1416
    .line 1417
    .line 1418
    move-result-object v0

    .line 1419
    goto :goto_b

    .line 1420
    :cond_17
    move v13, v1

    .line 1421
    move v1, v13

    .line 1422
    goto :goto_a

    .line 1423
    :cond_18
    const/4 v1, -0x1

    .line 1424
    :goto_a
    sget-object v0, Lnul;->a:Lxhg;

    .line 1425
    .line 1426
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1427
    .line 1428
    .line 1429
    move-result-object v0

    .line 1430
    check-cast v0, Lxhd;

    .line 1431
    .line 1432
    const/16 v2, 0x15d

    .line 1433
    .line 1434
    invoke-interface {v0, v10, v4, v2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1435
    .line 1436
    .line 1437
    move-result-object v0

    .line 1438
    check-cast v0, Lxhd;

    .line 1439
    .line 1440
    const-string v2, "Got invalid emoji kitchen data: %s."

    .line 1441
    .line 1442
    invoke-interface {v0, v2, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1443
    .line 1444
    .line 1445
    const/4 v13, -0x1

    .line 1446
    if-eq v1, v13, :cond_19

    .line 1447
    .line 1448
    const/4 v10, 0x2

    .line 1449
    invoke-virtual {v12, v1, v10}, Lnul;->c(II)V

    .line 1450
    .line 1451
    .line 1452
    :cond_19
    iget-object v0, v3, Lnud;->d:Lwrk;

    .line 1453
    .line 1454
    sget-object v2, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 1455
    .line 1456
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1457
    .line 1458
    .line 1459
    move-result-object v1

    .line 1460
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 1461
    .line 1462
    .line 1463
    move-result v0

    .line 1464
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1465
    .line 1466
    .line 1467
    move-result-object v0

    .line 1468
    iget-object v4, v3, Lnud;->b:Lwrk;

    .line 1469
    .line 1470
    invoke-virtual {v4}, Lwrk;->f()Z

    .line 1471
    .line 1472
    .line 1473
    move-result v4

    .line 1474
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1475
    .line 1476
    .line 1477
    move-result-object v4

    .line 1478
    const/4 v10, 0x3

    .line 1479
    new-array v5, v10, [Ljava/lang/Object;

    .line 1480
    .line 1481
    const/16 v16, 0x0

    .line 1482
    .line 1483
    aput-object v4, v5, v16

    .line 1484
    .line 1485
    iget-object v4, v3, Lnud;->c:Lwrk;

    .line 1486
    .line 1487
    invoke-virtual {v4}, Lwrk;->f()Z

    .line 1488
    .line 1489
    .line 1490
    move-result v4

    .line 1491
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1492
    .line 1493
    .line 1494
    move-result-object v4

    .line 1495
    const/16 v19, 0x1

    .line 1496
    .line 1497
    aput-object v4, v5, v19

    .line 1498
    .line 1499
    iget-object v3, v3, Lnud;->a:Lwrk;

    .line 1500
    .line 1501
    invoke-virtual {v3}, Lwrk;->f()Z

    .line 1502
    .line 1503
    .line 1504
    move-result v3

    .line 1505
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1506
    .line 1507
    .line 1508
    move-result-object v3

    .line 1509
    const/16 v18, 0x2

    .line 1510
    .line 1511
    aput-object v3, v5, v18

    .line 1512
    .line 1513
    const-string v3, "Invalid MDD data (dataVersion=%d, hasDbInfo=%s, hasMapping=%s, hasAllowlists=%s, hasDb=%s)."

    .line 1514
    .line 1515
    invoke-virtual {v2, v3, v1, v0, v5}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 1516
    .line 1517
    .line 1518
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 1519
    .line 1520
    sget-object v1, Lorm;->a:Lxhg;

    .line 1521
    .line 1522
    new-instance v1, Lybx;

    .line 1523
    .line 1524
    invoke-direct {v1, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 1525
    .line 1526
    .line 1527
    invoke-static {v1}, Lorm;->i(Lycb;)Lorm;

    .line 1528
    .line 1529
    .line 1530
    move-result-object v0

    .line 1531
    :goto_b
    return-object v0
.end method
