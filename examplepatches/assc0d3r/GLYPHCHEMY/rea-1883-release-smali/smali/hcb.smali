.class public final synthetic Lhcb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lorf;


# instance fields
.field public final synthetic a:Lhcc;


# direct methods
.method public synthetic constructor <init>(Lhcc;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhcb;->a:Lhcc;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 24

    .line 1
    const-string v1, "metadata"

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    check-cast v2, Lfyv;

    .line 6
    .line 7
    if-eqz v2, :cond_11

    .line 8
    .line 9
    :try_start_0
    const-string v0, "fonts"

    .line 10
    .line 11
    invoke-static {v0, v2}, Lrfl;->S(Ljava/lang/String;Lfyv;)Ljava/io/File;

    .line 12
    .line 13
    .line 14
    move-result-object v3

    .line 15
    const-string v0, "animation"

    .line 16
    .line 17
    invoke-static {v0, v2}, Lrfl;->S(Ljava/lang/String;Lfyv;)Ljava/io/File;

    .line 18
    .line 19
    .line 20
    move-result-object v4

    .line 21
    invoke-static {v1, v2}, Lrfl;->S(Ljava/lang/String;Lfyv;)Ljava/io/File;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    if-eqz v3, :cond_10

    .line 26
    .line 27
    if-eqz v4, :cond_10

    .line 28
    .line 29
    invoke-virtual {v4}, Ljava/io/File;->list()[Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v5

    .line 33
    if-eqz v5, :cond_0

    .line 34
    .line 35
    invoke-static {v5}, Lwyx;->p([Ljava/lang/Object;)Lwyx;

    .line 36
    .line 37
    .line 38
    move-result-object v5

    .line 39
    goto :goto_0

    .line 40
    :cond_0
    sget-object v5, Lxed;->a:Lwyx;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_4

    .line 41
    .line 42
    :goto_0
    move-object/from16 v6, p0

    .line 43
    .line 44
    iget-object v6, v6, Lhcb;->a:Lhcc;

    .line 45
    .line 46
    const-wide/16 v8, 0x0

    .line 47
    .line 48
    const/4 v10, 0x4

    .line 49
    if-nez v0, :cond_a

    .line 50
    .line 51
    :try_start_1
    iget-object v6, v6, Lhcc;->e:Lhbr;

    .line 52
    .line 53
    new-instance v11, Lwza;

    .line 54
    .line 55
    invoke-direct {v11, v10}, Lwza;-><init>(I)V

    .line 56
    .line 57
    .line 58
    new-instance v10, Lxad;

    .line 59
    .line 60
    invoke-direct {v10}, Lxad;-><init>()V

    .line 61
    .line 62
    .line 63
    new-instance v12, Lxag;

    .line 64
    .line 65
    invoke-direct {v12}, Ljava/lang/Object;-><init>()V

    .line 66
    .line 67
    .line 68
    new-instance v13, Lxag;

    .line 69
    .line 70
    invoke-direct {v13}, Ljava/lang/Object;-><init>()V

    .line 71
    .line 72
    .line 73
    const/4 v0, 0x0

    .line 74
    invoke-virtual {v5, v0}, Lwyx;->E(I)Lxfp;

    .line 75
    .line 76
    .line 77
    move-result-object v5

    .line 78
    :goto_1
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 79
    .line 80
    .line 81
    move-result v0

    .line 82
    if-eqz v0, :cond_9

    .line 83
    .line 84
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    move-object v14, v0

    .line 89
    check-cast v14, Ljava/lang/String;

    .line 90
    .line 91
    new-instance v0, Ljava/io/File;

    .line 92
    .line 93
    invoke-virtual {v4}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 94
    .line 95
    .line 96
    move-result-object v15

    .line 97
    invoke-direct {v0, v15, v14}, Ljava/io/File;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 98
    .line 99
    .line 100
    sget-object v15, Lhbv;->a:Lxhg;

    .line 101
    .line 102
    new-instance v15, Ljava/util/HashMap;

    .line 103
    .line 104
    invoke-direct {v15}, Ljava/util/HashMap;-><init>()V

    .line 105
    .line 106
    .line 107
    invoke-virtual {v0}, Ljava/io/File;->isDirectory()Z

    .line 108
    .line 109
    .line 110
    move-result v16

    .line 111
    const-string v22, "DynamicArtAnimationUtils.java"

    .line 112
    .line 113
    if-nez v16, :cond_6

    .line 114
    .line 115
    invoke-virtual {v0}, Ljava/io/File;->canRead()Z

    .line 116
    .line 117
    .line 118
    move-result v16

    .line 119
    if-eqz v16, :cond_6

    .line 120
    .line 121
    invoke-virtual {v0}, Ljava/io/File;->length()J

    .line 122
    .line 123
    .line 124
    move-result-wide v16
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_4

    .line 125
    cmp-long v16, v16, v8

    .line 126
    .line 127
    if-nez v16, :cond_1

    .line 128
    .line 129
    move-object/from16 v18, v1

    .line 130
    .line 131
    move-wide/from16 p0, v8

    .line 132
    .line 133
    goto/16 :goto_8

    .line 134
    .line 135
    :cond_1
    move-wide/from16 p0, v8

    .line 136
    .line 137
    :try_start_2
    new-instance v8, Landroid/util/JsonReader;

    .line 138
    .line 139
    new-instance v9, Ljava/io/InputStreamReader;

    .line 140
    .line 141
    new-instance v7, Ljava/io/FileInputStream;

    .line 142
    .line 143
    invoke-direct {v7, v0}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V

    .line 144
    .line 145
    .line 146
    invoke-direct {v9, v7}, Ljava/io/InputStreamReader;-><init>(Ljava/io/InputStream;)V

    .line 147
    .line 148
    .line 149
    invoke-direct {v8, v9}, Landroid/util/JsonReader;-><init>(Ljava/io/Reader;)V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_4

    .line 150
    .line 151
    .line 152
    :try_start_3
    invoke-virtual {v8}, Landroid/util/JsonReader;->beginObject()V

    .line 153
    .line 154
    .line 155
    :goto_2
    invoke-virtual {v8}, Landroid/util/JsonReader;->hasNext()Z

    .line 156
    .line 157
    .line 158
    move-result v0

    .line 159
    if-eqz v0, :cond_5

    .line 160
    .line 161
    invoke-virtual {v8}, Landroid/util/JsonReader;->nextName()Ljava/lang/String;

    .line 162
    .line 163
    .line 164
    move-result-object v0

    .line 165
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 166
    .line 167
    .line 168
    move-result v0

    .line 169
    if-eqz v0, :cond_4

    .line 170
    .line 171
    invoke-virtual {v8}, Landroid/util/JsonReader;->beginObject()V

    .line 172
    .line 173
    .line 174
    :goto_3
    invoke-virtual {v8}, Landroid/util/JsonReader;->hasNext()Z

    .line 175
    .line 176
    .line 177
    move-result v0

    .line 178
    if-eqz v0, :cond_3

    .line 179
    .line 180
    invoke-virtual {v8}, Landroid/util/JsonReader;->nextName()Ljava/lang/String;

    .line 181
    .line 182
    .line 183
    move-result-object v0

    .line 184
    const-string v7, "customProps"

    .line 185
    .line 186
    invoke-virtual {v7, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 187
    .line 188
    .line 189
    move-result v0

    .line 190
    if-eqz v0, :cond_2

    .line 191
    .line 192
    invoke-static {v8}, Lhbv;->b(Landroid/util/JsonReader;)Ljava/util/Map;

    .line 193
    .line 194
    .line 195
    move-result-object v0

    .line 196
    move-object v15, v0

    .line 197
    goto :goto_4

    .line 198
    :cond_2
    invoke-virtual {v8}, Landroid/util/JsonReader;->skipValue()V

    .line 199
    .line 200
    .line 201
    goto :goto_3

    .line 202
    :cond_3
    :goto_4
    invoke-virtual {v8}, Landroid/util/JsonReader;->endObject()V

    .line 203
    .line 204
    .line 205
    goto :goto_5

    .line 206
    :cond_4
    invoke-virtual {v8}, Landroid/util/JsonReader;->skipValue()V

    .line 207
    .line 208
    .line 209
    :goto_5
    goto :goto_2

    .line 210
    :cond_5
    invoke-virtual {v8}, Landroid/util/JsonReader;->endObject()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 211
    .line 212
    .line 213
    :try_start_4
    invoke-virtual {v8}, Landroid/util/JsonReader;->close()V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 214
    .line 215
    .line 216
    goto :goto_7

    .line 217
    :catchall_0
    move-exception v0

    .line 218
    move-object v7, v0

    .line 219
    :try_start_5
    invoke-virtual {v8}, Landroid/util/JsonReader;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 220
    .line 221
    .line 222
    goto :goto_6

    .line 223
    :catchall_1
    move-exception v0

    .line 224
    :try_start_6
    invoke-virtual {v7, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 225
    .line 226
    .line 227
    :goto_6
    throw v7
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_0
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 228
    :catch_0
    move-exception v0

    .line 229
    move-object/from16 v23, v0

    .line 230
    .line 231
    :try_start_7
    sget-object v0, Lhbv;->a:Lxhg;

    .line 232
    .line 233
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 234
    .line 235
    .line 236
    move-result-object v17

    .line 237
    const-string v20, "getDynamicArtInfoMapFromJsonFile"

    .line 238
    .line 239
    const-string v19, "com/google/android/apps/inputmethod/libs/expression/tenoranimation/DynamicArtAnimationUtils"

    .line 240
    .line 241
    const-string v18, "Error loading json string"

    .line 242
    .line 243
    const/16 v21, 0x95

    .line 244
    .line 245
    invoke-static/range {v17 .. v23}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 246
    .line 247
    .line 248
    :goto_7
    move-object/from16 v18, v1

    .line 249
    .line 250
    goto :goto_8

    .line 251
    :cond_6
    move-wide/from16 p0, v8

    .line 252
    .line 253
    move-object/from16 v7, v22

    .line 254
    .line 255
    sget-object v8, Lhbv;->a:Lxhg;

    .line 256
    .line 257
    invoke-virtual {v8}, Lxgw;->c()Lxhu;

    .line 258
    .line 259
    .line 260
    move-result-object v8

    .line 261
    check-cast v8, Lxhd;

    .line 262
    .line 263
    const-string v9, "getDynamicArtInfoMapFromJsonFile"

    .line 264
    .line 265
    move-object/from16 v17, v0

    .line 266
    .line 267
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/tenoranimation/DynamicArtAnimationUtils"

    .line 268
    .line 269
    move-object/from16 v18, v1

    .line 270
    .line 271
    const/16 v1, 0x77

    .line 272
    .line 273
    invoke-interface {v8, v0, v9, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 274
    .line 275
    .line 276
    move-result-object v0

    .line 277
    check-cast v0, Lxhd;

    .line 278
    .line 279
    invoke-virtual/range {v17 .. v17}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 280
    .line 281
    .line 282
    move-result-object v1

    .line 283
    const-string v7, "Cannot read from %s"

    .line 284
    .line 285
    invoke-interface {v0, v7, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 286
    .line 287
    .line 288
    :goto_8
    invoke-static {v15}, Lhbv;->a(Ljava/util/Map;)Lwrk;

    .line 289
    .line 290
    .line 291
    move-result-object v0

    .line 292
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 293
    .line 294
    .line 295
    move-result v1

    .line 296
    if-eqz v1, :cond_8

    .line 297
    .line 298
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 299
    .line 300
    .line 301
    move-result-object v1

    .line 302
    invoke-virtual {v11, v14, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 303
    .line 304
    .line 305
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 306
    .line 307
    .line 308
    move-result-object v1

    .line 309
    check-cast v1, Lhbt;

    .line 310
    .line 311
    iget-boolean v1, v1, Lhbt;->a:Z

    .line 312
    .line 313
    if-eqz v1, :cond_7

    .line 314
    .line 315
    invoke-virtual {v10, v14}, Lxad;->h(Ljava/lang/Object;)V

    .line 316
    .line 317
    .line 318
    :cond_7
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 319
    .line 320
    .line 321
    move-result-object v1

    .line 322
    check-cast v1, Lhbt;

    .line 323
    .line 324
    iget-object v1, v1, Lhbt;->b:Lwyx;

    .line 325
    .line 326
    invoke-static {v14, v12, v1}, Lhbv;->c(Ljava/lang/String;Lxag;Lwyx;)V

    .line 327
    .line 328
    .line 329
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 330
    .line 331
    .line 332
    move-result-object v0

    .line 333
    check-cast v0, Lhbt;

    .line 334
    .line 335
    iget-object v0, v0, Lhbt;->c:Lwyx;

    .line 336
    .line 337
    invoke-static {v14, v13, v0}, Lhbv;->c(Ljava/lang/String;Lxag;Lwyx;)V

    .line 338
    .line 339
    .line 340
    :cond_8
    move-wide/from16 v8, p0

    .line 341
    .line 342
    move-object/from16 v1, v18

    .line 343
    .line 344
    goto/16 :goto_1

    .line 345
    .line 346
    :cond_9
    new-instance v0, Lhbw;

    .line 347
    .line 348
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 349
    .line 350
    .line 351
    iput-object v4, v0, Lhbw;->a:Ljava/io/File;

    .line 352
    .line 353
    iput-object v3, v0, Lhbw;->b:Ljava/io/File;

    .line 354
    .line 355
    const/4 v1, 0x1

    .line 356
    invoke-virtual {v11, v1}, Lwza;->f(Z)Lwze;

    .line 357
    .line 358
    .line 359
    move-result-object v1

    .line 360
    iput-object v1, v0, Lhbw;->c:Lwze;

    .line 361
    .line 362
    invoke-virtual {v10}, Lxad;->g()Lxaf;

    .line 363
    .line 364
    .line 365
    move-result-object v1

    .line 366
    invoke-virtual {v0, v1}, Lhbw;->d(Lxaf;)V

    .line 367
    .line 368
    .line 369
    invoke-virtual {v12}, Lxag;->a()Lxai;

    .line 370
    .line 371
    .line 372
    move-result-object v1

    .line 373
    invoke-virtual {v0, v1}, Lhbw;->c(Lxai;)V

    .line 374
    .line 375
    .line 376
    invoke-virtual {v13}, Lxag;->a()Lxai;

    .line 377
    .line 378
    .line 379
    move-result-object v1

    .line 380
    invoke-virtual {v0, v1}, Lhbw;->e(Lxai;)V

    .line 381
    .line 382
    .line 383
    invoke-virtual {v0}, Lhbw;->a()Lhbx;

    .line 384
    .line 385
    .line 386
    move-result-object v0

    .line 387
    iget-object v1, v6, Lhbr;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 388
    .line 389
    invoke-virtual {v1, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 390
    .line 391
    .line 392
    goto/16 :goto_a

    .line 393
    .line 394
    :cond_a
    move-wide/from16 p0, v8

    .line 395
    .line 396
    iget-object v1, v6, Lhcc;->e:Lhbr;

    .line 397
    .line 398
    new-instance v5, Ljava/io/File;

    .line 399
    .line 400
    invoke-virtual {v0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 401
    .line 402
    .line 403
    move-result-object v0

    .line 404
    const-string v6, "parsed_metadata.json"

    .line 405
    .line 406
    invoke-direct {v5, v0, v6}, Ljava/io/File;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 407
    .line 408
    .line 409
    sget-object v0, Lhbv;->a:Lxhg;

    .line 410
    .line 411
    invoke-virtual {v5}, Ljava/io/File;->isDirectory()Z

    .line 412
    .line 413
    .line 414
    move-result v0

    .line 415
    if-nez v0, :cond_f

    .line 416
    .line 417
    invoke-virtual {v5}, Ljava/io/File;->canRead()Z

    .line 418
    .line 419
    .line 420
    move-result v0

    .line 421
    if-eqz v0, :cond_f

    .line 422
    .line 423
    invoke-virtual {v5}, Ljava/io/File;->length()J

    .line 424
    .line 425
    .line 426
    move-result-wide v6

    .line 427
    cmp-long v0, v6, p0

    .line 428
    .line 429
    if-eqz v0, :cond_e

    .line 430
    .line 431
    new-instance v0, Lwza;

    .line 432
    .line 433
    invoke-direct {v0, v10}, Lwza;-><init>(I)V

    .line 434
    .line 435
    .line 436
    new-instance v6, Lxad;

    .line 437
    .line 438
    invoke-direct {v6}, Lxad;-><init>()V

    .line 439
    .line 440
    .line 441
    new-instance v7, Lxag;

    .line 442
    .line 443
    invoke-direct {v7}, Ljava/lang/Object;-><init>()V

    .line 444
    .line 445
    .line 446
    new-instance v8, Lxag;

    .line 447
    .line 448
    invoke-direct {v8}, Ljava/lang/Object;-><init>()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_4

    .line 449
    .line 450
    .line 451
    :try_start_8
    new-instance v9, Landroid/util/JsonReader;

    .line 452
    .line 453
    new-instance v10, Ljava/io/InputStreamReader;

    .line 454
    .line 455
    new-instance v11, Ljava/io/FileInputStream;

    .line 456
    .line 457
    invoke-direct {v11, v5}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V

    .line 458
    .line 459
    .line 460
    invoke-direct {v10, v11}, Ljava/io/InputStreamReader;-><init>(Ljava/io/InputStream;)V

    .line 461
    .line 462
    .line 463
    invoke-direct {v9, v10}, Landroid/util/JsonReader;-><init>(Ljava/io/Reader;)V
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_1
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 464
    .line 465
    .line 466
    :try_start_9
    invoke-virtual {v9}, Landroid/util/JsonReader;->beginArray()V

    .line 467
    .line 468
    .line 469
    :goto_9
    invoke-virtual {v9}, Landroid/util/JsonReader;->hasNext()Z

    .line 470
    .line 471
    .line 472
    move-result v5

    .line 473
    if-eqz v5, :cond_d

    .line 474
    .line 475
    invoke-static {v9}, Lhbv;->b(Landroid/util/JsonReader;)Ljava/util/Map;

    .line 476
    .line 477
    .line 478
    move-result-object v5

    .line 479
    const-string v10, "file-name"

    .line 480
    .line 481
    invoke-interface {v5, v10}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 482
    .line 483
    .line 484
    move-result-object v10

    .line 485
    instance-of v11, v10, Ljava/lang/String;

    .line 486
    .line 487
    if-eqz v11, :cond_c

    .line 488
    .line 489
    check-cast v10, Ljava/lang/String;

    .line 490
    .line 491
    invoke-static {v5}, Lhbv;->a(Ljava/util/Map;)Lwrk;

    .line 492
    .line 493
    .line 494
    move-result-object v5

    .line 495
    invoke-virtual {v5}, Lwrk;->f()Z

    .line 496
    .line 497
    .line 498
    move-result v11

    .line 499
    if-eqz v11, :cond_c

    .line 500
    .line 501
    invoke-virtual {v5}, Lwrk;->b()Ljava/lang/Object;

    .line 502
    .line 503
    .line 504
    move-result-object v11

    .line 505
    check-cast v11, Lhbt;

    .line 506
    .line 507
    iget-boolean v11, v11, Lhbt;->a:Z

    .line 508
    .line 509
    if-eqz v11, :cond_b

    .line 510
    .line 511
    invoke-virtual {v6, v10}, Lxad;->h(Ljava/lang/Object;)V

    .line 512
    .line 513
    .line 514
    :cond_b
    invoke-virtual {v5}, Lwrk;->b()Ljava/lang/Object;

    .line 515
    .line 516
    .line 517
    move-result-object v11

    .line 518
    invoke-virtual {v0, v10, v11}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 519
    .line 520
    .line 521
    invoke-virtual {v5}, Lwrk;->b()Ljava/lang/Object;

    .line 522
    .line 523
    .line 524
    move-result-object v11

    .line 525
    check-cast v11, Lhbt;

    .line 526
    .line 527
    iget-object v11, v11, Lhbt;->b:Lwyx;

    .line 528
    .line 529
    invoke-static {v10, v7, v11}, Lhbv;->c(Ljava/lang/String;Lxag;Lwyx;)V

    .line 530
    .line 531
    .line 532
    invoke-virtual {v5}, Lwrk;->b()Ljava/lang/Object;

    .line 533
    .line 534
    .line 535
    move-result-object v5

    .line 536
    check-cast v5, Lhbt;

    .line 537
    .line 538
    iget-object v5, v5, Lhbt;->c:Lwyx;

    .line 539
    .line 540
    invoke-static {v10, v8, v5}, Lhbv;->c(Ljava/lang/String;Lxag;Lwyx;)V

    .line 541
    .line 542
    .line 543
    :cond_c
    goto :goto_9

    .line 544
    :cond_d
    invoke-virtual {v9}, Landroid/util/JsonReader;->endArray()V

    .line 545
    .line 546
    .line 547
    new-instance v5, Lhbw;

    .line 548
    .line 549
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 550
    .line 551
    .line 552
    iput-object v4, v5, Lhbw;->a:Ljava/io/File;

    .line 553
    .line 554
    iput-object v3, v5, Lhbw;->b:Ljava/io/File;

    .line 555
    .line 556
    const/4 v3, 0x1

    .line 557
    invoke-virtual {v0, v3}, Lwza;->f(Z)Lwze;

    .line 558
    .line 559
    .line 560
    move-result-object v0

    .line 561
    iput-object v0, v5, Lhbw;->c:Lwze;

    .line 562
    .line 563
    invoke-virtual {v6}, Lxad;->g()Lxaf;

    .line 564
    .line 565
    .line 566
    move-result-object v0

    .line 567
    invoke-virtual {v5, v0}, Lhbw;->d(Lxaf;)V

    .line 568
    .line 569
    .line 570
    invoke-virtual {v7}, Lxag;->a()Lxai;

    .line 571
    .line 572
    .line 573
    move-result-object v0

    .line 574
    invoke-virtual {v5, v0}, Lhbw;->c(Lxai;)V

    .line 575
    .line 576
    .line 577
    invoke-virtual {v8}, Lxag;->a()Lxai;

    .line 578
    .line 579
    .line 580
    move-result-object v0

    .line 581
    invoke-virtual {v5, v0}, Lhbw;->e(Lxai;)V

    .line 582
    .line 583
    .line 584
    invoke-virtual {v5}, Lhbw;->a()Lhbx;

    .line 585
    .line 586
    .line 587
    move-result-object v0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_2

    .line 588
    :try_start_a
    invoke-virtual {v9}, Landroid/util/JsonReader;->close()V
    :try_end_a
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_1
    .catchall {:try_start_a .. :try_end_a} :catchall_4

    .line 589
    .line 590
    .line 591
    :try_start_b
    iget-object v1, v1, Lhbr;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 592
    .line 593
    invoke-virtual {v1, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_4

    .line 594
    .line 595
    .line 596
    :goto_a
    invoke-virtual {v2}, Lfyv;->close()V

    .line 597
    .line 598
    .line 599
    return-object v0

    .line 600
    :catchall_2
    move-exception v0

    .line 601
    move-object v1, v0

    .line 602
    :try_start_c
    invoke-virtual {v9}, Landroid/util/JsonReader;->close()V
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_3

    .line 603
    .line 604
    .line 605
    goto :goto_b

    .line 606
    :catchall_3
    move-exception v0

    .line 607
    :try_start_d
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 608
    .line 609
    .line 610
    :goto_b
    throw v1
    :try_end_d
    .catch Ljava/io/IOException; {:try_start_d .. :try_end_d} :catch_1
    .catchall {:try_start_d .. :try_end_d} :catchall_4

    .line 611
    :catch_1
    move-exception v0

    .line 612
    :try_start_e
    new-instance v1, Lwsr;

    .line 613
    .line 614
    invoke-virtual {v0}, Ljava/io/IOException;->getCause()Ljava/lang/Throwable;

    .line 615
    .line 616
    .line 617
    move-result-object v0

    .line 618
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 619
    .line 620
    .line 621
    move-result-object v0

    .line 622
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 623
    .line 624
    .line 625
    move-result-object v0

    .line 626
    const-string v3, "Failed to parse metadata."

    .line 627
    .line 628
    invoke-virtual {v3, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 629
    .line 630
    .line 631
    move-result-object v0

    .line 632
    invoke-direct {v1, v0}, Lwsr;-><init>(Ljava/lang/String;)V

    .line 633
    .line 634
    .line 635
    throw v1

    .line 636
    :cond_e
    const-string v0, "Metadata file is empty"

    .line 637
    .line 638
    new-instance v1, Lwsr;

    .line 639
    .line 640
    invoke-direct {v1, v0}, Lwsr;-><init>(Ljava/lang/String;)V

    .line 641
    .line 642
    .line 643
    throw v1

    .line 644
    :cond_f
    new-instance v0, Lwsr;

    .line 645
    .line 646
    invoke-virtual {v5}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 647
    .line 648
    .line 649
    move-result-object v1

    .line 650
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 651
    .line 652
    .line 653
    move-result-object v1

    .line 654
    const-string v3, "Cannot read metadata file: "

    .line 655
    .line 656
    invoke-virtual {v3, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 657
    .line 658
    .line 659
    move-result-object v1

    .line 660
    invoke-direct {v0, v1}, Lwsr;-><init>(Ljava/lang/String;)V

    .line 661
    .line 662
    .line 663
    throw v0

    .line 664
    :cond_10
    new-instance v0, Ljava/lang/NullPointerException;

    .line 665
    .line 666
    const-string v1, "Cannot find fontsDir or animationDir"

    .line 667
    .line 668
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 669
    .line 670
    .line 671
    throw v0
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_4

    .line 672
    :catchall_4
    move-exception v0

    .line 673
    invoke-virtual {v2}, Lfyv;->close()V

    .line 674
    .line 675
    .line 676
    throw v0

    .line 677
    :cond_11
    new-instance v0, Ljava/lang/NullPointerException;

    .line 678
    .line 679
    const-string v1, "No new PackSet available"

    .line 680
    .line 681
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 682
    .line 683
    .line 684
    throw v0
.end method
