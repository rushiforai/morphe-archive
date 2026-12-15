.class public final synthetic Lewh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lewh;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lewh;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 29

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lewh;->$cid:I

    .line 4
    .line 5
    const-string v2, "SELECT * FROM custom_sticker_metadata WHERE deleted = 0 ORDER BY createdAt DESC"

    .line 6
    .line 7
    const-string v3, "it"

    .line 8
    .line 9
    const-string v4, "Expected NON-NULL \'com.google.common.logging.GoogleKeyboardProto.ImageShareMetadata.ContentType\', but it was NULL."

    .line 10
    .line 11
    const-string v5, "segmented_sourceUri"

    .line 12
    .line 13
    const-string v6, "generated_emotion"

    .line 14
    .line 15
    const-string v7, "contentDescription"

    .line 16
    .line 17
    const-string v8, "generated_prompt"

    .line 18
    .line 19
    const-string v9, "generated_feedbackToken"

    .line 20
    .line 21
    const-string v10, "contentType"

    .line 22
    .line 23
    const-string v11, "uri"

    .line 24
    .line 25
    const-string v12, "id"

    .line 26
    .line 27
    const-string v13, "deleted"

    .line 28
    .line 29
    const-string v14, "Expected NON-NULL \'android.net.Uri\', but it was NULL."

    .line 30
    .line 31
    const-string v15, "Expected NON-NULL \'java.time.Instant\', but it was NULL."

    .line 32
    .line 33
    move/from16 v16, v1

    .line 34
    .line 35
    const-string v1, "createdAt"

    .line 36
    .line 37
    const-string v17, "$this$item"

    .line 38
    .line 39
    move-object/from16 v18, v3

    .line 40
    .line 41
    const/4 v3, 0x1

    .line 42
    const/16 v20, 0x0

    .line 43
    .line 44
    packed-switch v16, :pswitch_data_0

    .line 45
    .line 46
    .line 47
    move-object/from16 v1, p1

    .line 48
    .line 49
    check-cast v1, Lcib;

    .line 50
    .line 51
    const-string v2, "$this$createDiskDatabase"

    .line 52
    .line 53
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    sget-object v2, Lcic;->b:Lcic;

    .line 57
    .line 58
    iput-object v2, v1, Lcib;->g:Lcic;

    .line 59
    .line 60
    iget-object v0, v0, Lewh;->a:Ljava/lang/Object;

    .line 61
    .line 62
    if-eqz v0, :cond_50

    .line 63
    .line 64
    invoke-interface {v0}, Lj$/nio/file/Path;->toFile()Ljava/io/File;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    const-string v2, "toFile(...)"

    .line 69
    .line 70
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    const-string v2, "databaseFile"

    .line 74
    .line 75
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    iput-object v0, v1, Lcib;->h:Ljava/io/File;

    .line 79
    .line 80
    goto/16 :goto_31

    .line 81
    .line 82
    :pswitch_0
    move-object/from16 v1, p1

    .line 83
    .line 84
    check-cast v1, Lclq;

    .line 85
    .line 86
    const-string v2, "SELECT EXISTS (SELECT 1 FROM favorite_emoji_kitchen_metadata where id =?)"

    .line 87
    .line 88
    invoke-virtual {v1, v2}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 89
    .line 90
    .line 91
    move-result-object v1

    .line 92
    iget-object v0, v0, Lewh;->a:Ljava/lang/Object;

    .line 93
    .line 94
    :try_start_0
    check-cast v0, Ljava/lang/String;

    .line 95
    .line 96
    invoke-interface {v1, v3, v0}, Lckx;->j(ILjava/lang/String;)V

    .line 97
    .line 98
    .line 99
    invoke-interface {v1}, Lckx;->m()Z

    .line 100
    .line 101
    .line 102
    move-result v0

    .line 103
    if-eqz v0, :cond_1

    .line 104
    .line 105
    const/4 v0, 0x0

    .line 106
    invoke-interface {v1, v0}, Lckx;->c(I)J

    .line 107
    .line 108
    .line 109
    move-result-wide v4

    .line 110
    long-to-int v0, v4

    .line 111
    if-nez v0, :cond_0

    .line 112
    .line 113
    const/4 v3, 0x0

    .line 114
    :cond_0
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    goto :goto_0

    .line 119
    :cond_1
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 120
    .line 121
    :goto_0
    invoke-interface {v1}, Lckx;->close()V

    .line 122
    .line 123
    .line 124
    return-object v0

    .line 125
    :catchall_0
    move-exception v0

    .line 126
    invoke-interface {v1}, Lckx;->close()V

    .line 127
    .line 128
    .line 129
    throw v0

    .line 130
    :pswitch_1
    move-object/from16 v2, p1

    .line 131
    .line 132
    check-cast v2, Lclq;

    .line 133
    .line 134
    const-string v3, "SELECT * from favorite_emoji_kitchen_metadata ORDER BY createdAt DESC"

    .line 135
    .line 136
    invoke-virtual {v2, v3}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 137
    .line 138
    .line 139
    move-result-object v2

    .line 140
    iget-object v0, v0, Lewh;->a:Ljava/lang/Object;

    .line 141
    .line 142
    :try_start_1
    invoke-static {v2, v12}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 143
    .line 144
    .line 145
    move-result v3

    .line 146
    invoke-static {v2, v1}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 147
    .line 148
    .line 149
    move-result v1

    .line 150
    invoke-static {v2, v10}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 151
    .line 152
    .line 153
    move-result v5

    .line 154
    invoke-static {v2, v11}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 155
    .line 156
    .line 157
    move-result v6

    .line 158
    const-string v8, "tag"

    .line 159
    .line 160
    invoke-static {v2, v8}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 161
    .line 162
    .line 163
    move-result v8

    .line 164
    invoke-static {v2, v7}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 165
    .line 166
    .line 167
    move-result v7

    .line 168
    const-string v9, "tagsFromServer"

    .line 169
    .line 170
    invoke-static {v2, v9}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 171
    .line 172
    .line 173
    move-result v9

    .line 174
    new-instance v10, Ljava/util/ArrayList;

    .line 175
    .line 176
    invoke-direct {v10}, Ljava/util/ArrayList;-><init>()V

    .line 177
    .line 178
    .line 179
    :goto_1
    invoke-interface {v2}, Lckx;->m()Z

    .line 180
    .line 181
    .line 182
    move-result v11

    .line 183
    if-eqz v11, :cond_d

    .line 184
    .line 185
    invoke-interface {v2, v3}, Lckx;->e(I)Ljava/lang/String;

    .line 186
    .line 187
    .line 188
    move-result-object v22

    .line 189
    invoke-interface {v2, v1}, Lckx;->l(I)Z

    .line 190
    .line 191
    .line 192
    move-result v11

    .line 193
    if-eqz v11, :cond_2

    .line 194
    .line 195
    move-object/from16 v11, v20

    .line 196
    .line 197
    goto :goto_2

    .line 198
    :cond_2
    invoke-interface {v2, v1}, Lckx;->c(I)J

    .line 199
    .line 200
    .line 201
    move-result-wide v11

    .line 202
    invoke-static {v11, v12}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 203
    .line 204
    .line 205
    move-result-object v11

    .line 206
    :goto_2
    move-object v12, v0

    .line 207
    check-cast v12, Lgvf;

    .line 208
    .line 209
    invoke-virtual {v12}, Lgvf;->a()Lgui;

    .line 210
    .line 211
    .line 212
    move-result-object v12

    .line 213
    invoke-virtual {v12, v11}, Lgui;->d(Ljava/lang/Long;)Lj$/time/Instant;

    .line 214
    .line 215
    .line 216
    move-result-object v23

    .line 217
    if-eqz v23, :cond_c

    .line 218
    .line 219
    invoke-interface {v2, v5}, Lckx;->l(I)Z

    .line 220
    .line 221
    .line 222
    move-result v11

    .line 223
    if-eqz v11, :cond_3

    .line 224
    .line 225
    move-object/from16 v11, v20

    .line 226
    .line 227
    goto :goto_3

    .line 228
    :cond_3
    invoke-interface {v2, v5}, Lckx;->c(I)J

    .line 229
    .line 230
    .line 231
    move-result-wide v11

    .line 232
    long-to-int v11, v11

    .line 233
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 234
    .line 235
    .line 236
    move-result-object v11

    .line 237
    :goto_3
    move-object v12, v0

    .line 238
    check-cast v12, Lgvf;

    .line 239
    .line 240
    invoke-virtual {v12}, Lgvf;->a()Lgui;

    .line 241
    .line 242
    .line 243
    move-result-object v12

    .line 244
    invoke-virtual {v12, v11}, Lgui;->b(Ljava/lang/Integer;)Lxri;

    .line 245
    .line 246
    .line 247
    move-result-object v24

    .line 248
    if-eqz v24, :cond_b

    .line 249
    .line 250
    invoke-interface {v2, v6}, Lckx;->l(I)Z

    .line 251
    .line 252
    .line 253
    move-result v11

    .line 254
    if-eqz v11, :cond_4

    .line 255
    .line 256
    move-object/from16 v11, v20

    .line 257
    .line 258
    goto :goto_4

    .line 259
    :cond_4
    invoke-interface {v2, v6}, Lckx;->e(I)Ljava/lang/String;

    .line 260
    .line 261
    .line 262
    move-result-object v11

    .line 263
    :goto_4
    move-object v12, v0

    .line 264
    check-cast v12, Lgvf;

    .line 265
    .line 266
    invoke-virtual {v12}, Lgvf;->a()Lgui;

    .line 267
    .line 268
    .line 269
    move-result-object v12

    .line 270
    invoke-virtual {v12, v11}, Lgui;->a(Ljava/lang/String;)Landroid/net/Uri;

    .line 271
    .line 272
    .line 273
    move-result-object v25

    .line 274
    if-eqz v25, :cond_a

    .line 275
    .line 276
    invoke-interface {v2, v8}, Lckx;->l(I)Z

    .line 277
    .line 278
    .line 279
    move-result v11

    .line 280
    if-eqz v11, :cond_5

    .line 281
    .line 282
    move-object/from16 v26, v20

    .line 283
    .line 284
    goto :goto_5

    .line 285
    :cond_5
    invoke-interface {v2, v8}, Lckx;->e(I)Ljava/lang/String;

    .line 286
    .line 287
    .line 288
    move-result-object v11

    .line 289
    move-object/from16 v26, v11

    .line 290
    .line 291
    :goto_5
    invoke-interface {v2, v7}, Lckx;->l(I)Z

    .line 292
    .line 293
    .line 294
    move-result v11

    .line 295
    if-eqz v11, :cond_6

    .line 296
    .line 297
    move-object/from16 v27, v20

    .line 298
    .line 299
    goto :goto_6

    .line 300
    :cond_6
    invoke-interface {v2, v7}, Lckx;->e(I)Ljava/lang/String;

    .line 301
    .line 302
    .line 303
    move-result-object v11

    .line 304
    move-object/from16 v27, v11

    .line 305
    .line 306
    :goto_6
    invoke-interface {v2, v9}, Lckx;->l(I)Z

    .line 307
    .line 308
    .line 309
    move-result v11

    .line 310
    if-eqz v11, :cond_7

    .line 311
    .line 312
    move-object/from16 v11, v20

    .line 313
    .line 314
    goto :goto_7

    .line 315
    :cond_7
    invoke-interface {v2, v9}, Lckx;->e(I)Ljava/lang/String;

    .line 316
    .line 317
    .line 318
    move-result-object v11

    .line 319
    :goto_7
    move-object v12, v0

    .line 320
    check-cast v12, Lgvf;

    .line 321
    .line 322
    invoke-virtual {v12}, Lgvf;->a()Lgui;

    .line 323
    .line 324
    .line 325
    move-result-object v12
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 326
    if-nez v11, :cond_8

    .line 327
    .line 328
    move-object/from16 v28, v20

    .line 329
    .line 330
    goto :goto_8

    .line 331
    :cond_8
    :try_start_2
    iget-object v12, v12, Lgui;->b:Labqz;

    .line 332
    .line 333
    new-instance v13, Ladzg;

    .line 334
    .line 335
    invoke-direct {v13}, Ljava/lang/Object;-><init>()V

    .line 336
    .line 337
    .line 338
    invoke-virtual {v13, v11}, Ladzg;->W(Ljava/lang/String;)V

    .line 339
    .line 340
    .line 341
    new-instance v11, Labrf;

    .line 342
    .line 343
    invoke-direct {v11, v13}, Labrf;-><init>(Ladzi;)V

    .line 344
    .line 345
    .line 346
    invoke-virtual {v12, v11}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 347
    .line 348
    .line 349
    move-result-object v12

    .line 350
    invoke-virtual {v11}, Labre;->n()I

    .line 351
    .line 352
    .line 353
    move-result v11

    .line 354
    const/16 v13, 0xa

    .line 355
    .line 356
    if-ne v11, v13, :cond_9

    .line 357
    .line 358
    check-cast v12, Ljava/util/List;
    :try_end_2
    .catch Labrb; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 359
    .line 360
    move-object/from16 v28, v12

    .line 361
    .line 362
    :goto_8
    :try_start_3
    new-instance v21, Lgvj;

    .line 363
    .line 364
    invoke-direct/range {v21 .. v28}, Lgvj;-><init>(Ljava/lang/String;Lj$/time/Instant;Lxri;Landroid/net/Uri;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 365
    .line 366
    .line 367
    move-object/from16 v11, v21

    .line 368
    .line 369
    invoke-interface {v10, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 370
    .line 371
    .line 372
    goto/16 :goto_1

    .line 373
    .line 374
    :cond_9
    :try_start_4
    new-instance v0, Labrb;

    .line 375
    .line 376
    const-string v1, "JSON document was not fully consumed."

    .line 377
    .line 378
    invoke-direct {v0, v1}, Labrb;-><init>(Ljava/lang/String;)V

    .line 379
    .line 380
    .line 381
    throw v0
    :try_end_4
    .catch Labrb; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 382
    :catch_0
    move-exception v0

    .line 383
    :try_start_5
    new-instance v1, Lguh;

    .line 384
    .line 385
    const/4 v3, 0x3

    .line 386
    invoke-direct {v1, v3, v0}, Lguh;-><init>(ILjava/lang/Throwable;)V

    .line 387
    .line 388
    .line 389
    throw v1

    .line 390
    :cond_a
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 391
    .line 392
    invoke-direct {v0, v14}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 393
    .line 394
    .line 395
    throw v0

    .line 396
    :cond_b
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 397
    .line 398
    invoke-direct {v0, v4}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 399
    .line 400
    .line 401
    throw v0

    .line 402
    :cond_c
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 403
    .line 404
    invoke-direct {v0, v15}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 405
    .line 406
    .line 407
    throw v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 408
    :cond_d
    invoke-interface {v2}, Lckx;->close()V

    .line 409
    .line 410
    .line 411
    move-object v0, v10

    .line 412
    return-object v0

    .line 413
    :catchall_1
    move-exception v0

    .line 414
    invoke-interface {v2}, Lckx;->close()V

    .line 415
    .line 416
    .line 417
    throw v0

    .line 418
    :pswitch_2
    move-object/from16 v2, p1

    .line 419
    .line 420
    check-cast v2, Lclq;

    .line 421
    .line 422
    const-string v5, "SELECT * FROM external_image_metadata WHERE deleted = 0 ORDER BY createdAt DESC"

    .line 423
    .line 424
    invoke-virtual {v2, v5}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 425
    .line 426
    .line 427
    move-result-object v5

    .line 428
    iget-object v0, v0, Lewh;->a:Ljava/lang/Object;

    .line 429
    .line 430
    :try_start_6
    invoke-static {v5, v11}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 431
    .line 432
    .line 433
    move-result v6

    .line 434
    invoke-static {v5, v13}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 435
    .line 436
    .line 437
    move-result v8

    .line 438
    invoke-static {v5, v1}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 439
    .line 440
    .line 441
    move-result v1

    .line 442
    invoke-static {v5, v10}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 443
    .line 444
    .line 445
    move-result v9

    .line 446
    invoke-static {v5, v7}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 447
    .line 448
    .line 449
    move-result v7

    .line 450
    new-instance v10, Ljava/util/HashMap;

    .line 451
    .line 452
    invoke-direct {v10}, Ljava/util/HashMap;-><init>()V

    .line 453
    .line 454
    .line 455
    :goto_9
    invoke-interface {v5}, Lckx;->m()Z

    .line 456
    .line 457
    .line 458
    move-result v11

    .line 459
    if-eqz v11, :cond_f

    .line 460
    .line 461
    invoke-interface {v5, v6}, Lckx;->e(I)Ljava/lang/String;

    .line 462
    .line 463
    .line 464
    move-result-object v11

    .line 465
    invoke-virtual {v10, v11}, Ljava/util/HashMap;->containsKey(Ljava/lang/Object;)Z

    .line 466
    .line 467
    .line 468
    move-result v12

    .line 469
    if-nez v12, :cond_e

    .line 470
    .line 471
    new-instance v12, Ljava/util/ArrayList;

    .line 472
    .line 473
    invoke-direct {v12}, Ljava/util/ArrayList;-><init>()V

    .line 474
    .line 475
    .line 476
    invoke-virtual {v10, v11, v12}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 477
    .line 478
    .line 479
    :cond_e
    goto :goto_9

    .line 480
    :cond_f
    invoke-interface {v5}, Lckx;->k()V

    .line 481
    .line 482
    .line 483
    move-object v11, v0

    .line 484
    check-cast v11, Lguw;

    .line 485
    .line 486
    invoke-virtual {v11, v2, v10}, Lguw;->j(Lclq;Ljava/util/HashMap;)V

    .line 487
    .line 488
    .line 489
    new-instance v2, Ljava/util/ArrayList;

    .line 490
    .line 491
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 492
    .line 493
    .line 494
    :goto_a
    invoke-interface {v5}, Lckx;->m()Z

    .line 495
    .line 496
    .line 497
    move-result v11

    .line 498
    if-eqz v11, :cond_18

    .line 499
    .line 500
    invoke-interface {v5, v6}, Lckx;->l(I)Z

    .line 501
    .line 502
    .line 503
    move-result v11

    .line 504
    if-eqz v11, :cond_10

    .line 505
    .line 506
    move-object/from16 v11, v20

    .line 507
    .line 508
    goto :goto_b

    .line 509
    :cond_10
    invoke-interface {v5, v6}, Lckx;->e(I)Ljava/lang/String;

    .line 510
    .line 511
    .line 512
    move-result-object v11

    .line 513
    :goto_b
    move-object v12, v0

    .line 514
    check-cast v12, Lguw;

    .line 515
    .line 516
    invoke-virtual {v12}, Lguw;->i()Lgui;

    .line 517
    .line 518
    .line 519
    move-result-object v12

    .line 520
    invoke-virtual {v12, v11}, Lgui;->a(Ljava/lang/String;)Landroid/net/Uri;

    .line 521
    .line 522
    .line 523
    move-result-object v22

    .line 524
    if-eqz v22, :cond_17

    .line 525
    .line 526
    invoke-interface {v5, v8}, Lckx;->c(I)J

    .line 527
    .line 528
    .line 529
    move-result-wide v11

    .line 530
    long-to-int v11, v11

    .line 531
    if-eqz v11, :cond_11

    .line 532
    .line 533
    move/from16 v23, v3

    .line 534
    .line 535
    goto :goto_c

    .line 536
    :cond_11
    const/16 v23, 0x0

    .line 537
    .line 538
    :goto_c
    invoke-interface {v5, v1}, Lckx;->l(I)Z

    .line 539
    .line 540
    .line 541
    move-result v11

    .line 542
    if-eqz v11, :cond_12

    .line 543
    .line 544
    move-object/from16 v11, v20

    .line 545
    .line 546
    goto :goto_d

    .line 547
    :cond_12
    invoke-interface {v5, v1}, Lckx;->c(I)J

    .line 548
    .line 549
    .line 550
    move-result-wide v11

    .line 551
    invoke-static {v11, v12}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 552
    .line 553
    .line 554
    move-result-object v11

    .line 555
    :goto_d
    move-object v12, v0

    .line 556
    check-cast v12, Lguw;

    .line 557
    .line 558
    invoke-virtual {v12}, Lguw;->i()Lgui;

    .line 559
    .line 560
    .line 561
    move-result-object v12

    .line 562
    invoke-virtual {v12, v11}, Lgui;->d(Ljava/lang/Long;)Lj$/time/Instant;

    .line 563
    .line 564
    .line 565
    move-result-object v24

    .line 566
    if-eqz v24, :cond_16

    .line 567
    .line 568
    invoke-interface {v5, v9}, Lckx;->l(I)Z

    .line 569
    .line 570
    .line 571
    move-result v11

    .line 572
    if-eqz v11, :cond_13

    .line 573
    .line 574
    move-object/from16 v11, v20

    .line 575
    .line 576
    goto :goto_e

    .line 577
    :cond_13
    invoke-interface {v5, v9}, Lckx;->c(I)J

    .line 578
    .line 579
    .line 580
    move-result-wide v11

    .line 581
    long-to-int v11, v11

    .line 582
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 583
    .line 584
    .line 585
    move-result-object v11

    .line 586
    :goto_e
    move-object v12, v0

    .line 587
    check-cast v12, Lguw;

    .line 588
    .line 589
    invoke-virtual {v12}, Lguw;->i()Lgui;

    .line 590
    .line 591
    .line 592
    move-result-object v12

    .line 593
    invoke-virtual {v12, v11}, Lgui;->b(Ljava/lang/Integer;)Lxri;

    .line 594
    .line 595
    .line 596
    move-result-object v25

    .line 597
    if-eqz v25, :cond_15

    .line 598
    .line 599
    invoke-interface {v5, v7}, Lckx;->l(I)Z

    .line 600
    .line 601
    .line 602
    move-result v11

    .line 603
    if-eqz v11, :cond_14

    .line 604
    .line 605
    move-object/from16 v26, v20

    .line 606
    .line 607
    goto :goto_f

    .line 608
    :cond_14
    invoke-interface {v5, v7}, Lckx;->e(I)Ljava/lang/String;

    .line 609
    .line 610
    .line 611
    move-result-object v11

    .line 612
    move-object/from16 v26, v11

    .line 613
    .line 614
    :goto_f
    new-instance v21, Lgvd;

    .line 615
    .line 616
    invoke-direct/range {v21 .. v26}, Lgvd;-><init>(Landroid/net/Uri;ZLj$/time/Instant;Lxri;Ljava/lang/String;)V

    .line 617
    .line 618
    .line 619
    move-object/from16 v11, v21

    .line 620
    .line 621
    invoke-interface {v5, v6}, Lckx;->e(I)Ljava/lang/String;

    .line 622
    .line 623
    .line 624
    move-result-object v12

    .line 625
    invoke-virtual {v10, v12}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 626
    .line 627
    .line 628
    move-result-object v12

    .line 629
    check-cast v12, Ljava/util/ArrayList;

    .line 630
    .line 631
    new-instance v13, Lgve;

    .line 632
    .line 633
    invoke-direct {v13, v11, v12}, Lgve;-><init>(Lgvd;Ljava/util/List;)V

    .line 634
    .line 635
    .line 636
    invoke-interface {v2, v13}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 637
    .line 638
    .line 639
    goto/16 :goto_a

    .line 640
    .line 641
    :cond_15
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 642
    .line 643
    invoke-direct {v0, v4}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 644
    .line 645
    .line 646
    throw v0

    .line 647
    :cond_16
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 648
    .line 649
    invoke-direct {v0, v15}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 650
    .line 651
    .line 652
    throw v0

    .line 653
    :cond_17
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 654
    .line 655
    invoke-direct {v0, v14}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 656
    .line 657
    .line 658
    throw v0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 659
    :cond_18
    invoke-interface {v5}, Lckx;->close()V

    .line 660
    .line 661
    .line 662
    goto/16 :goto_2f

    .line 663
    .line 664
    :catchall_2
    move-exception v0

    .line 665
    invoke-interface {v5}, Lckx;->close()V

    .line 666
    .line 667
    .line 668
    throw v0

    .line 669
    :pswitch_3
    move-object/from16 v2, p1

    .line 670
    .line 671
    check-cast v2, Lclq;

    .line 672
    .line 673
    const-string v5, "SELECT * FROM external_image_metadata WHERE deleted = 1 ORDER BY createdAt DESC"

    .line 674
    .line 675
    invoke-virtual {v2, v5}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 676
    .line 677
    .line 678
    move-result-object v5

    .line 679
    iget-object v0, v0, Lewh;->a:Ljava/lang/Object;

    .line 680
    .line 681
    :try_start_7
    invoke-static {v5, v11}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 682
    .line 683
    .line 684
    move-result v6

    .line 685
    invoke-static {v5, v13}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 686
    .line 687
    .line 688
    move-result v8

    .line 689
    invoke-static {v5, v1}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 690
    .line 691
    .line 692
    move-result v1

    .line 693
    invoke-static {v5, v10}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 694
    .line 695
    .line 696
    move-result v9

    .line 697
    invoke-static {v5, v7}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 698
    .line 699
    .line 700
    move-result v7

    .line 701
    new-instance v10, Ljava/util/HashMap;

    .line 702
    .line 703
    invoke-direct {v10}, Ljava/util/HashMap;-><init>()V

    .line 704
    .line 705
    .line 706
    :goto_10
    invoke-interface {v5}, Lckx;->m()Z

    .line 707
    .line 708
    .line 709
    move-result v11

    .line 710
    if-eqz v11, :cond_1a

    .line 711
    .line 712
    invoke-interface {v5, v6}, Lckx;->e(I)Ljava/lang/String;

    .line 713
    .line 714
    .line 715
    move-result-object v11

    .line 716
    invoke-virtual {v10, v11}, Ljava/util/HashMap;->containsKey(Ljava/lang/Object;)Z

    .line 717
    .line 718
    .line 719
    move-result v12

    .line 720
    if-nez v12, :cond_19

    .line 721
    .line 722
    new-instance v12, Ljava/util/ArrayList;

    .line 723
    .line 724
    invoke-direct {v12}, Ljava/util/ArrayList;-><init>()V

    .line 725
    .line 726
    .line 727
    invoke-virtual {v10, v11, v12}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 728
    .line 729
    .line 730
    :cond_19
    goto :goto_10

    .line 731
    :cond_1a
    invoke-interface {v5}, Lckx;->k()V

    .line 732
    .line 733
    .line 734
    move-object v11, v0

    .line 735
    check-cast v11, Lguw;

    .line 736
    .line 737
    invoke-virtual {v11, v2, v10}, Lguw;->j(Lclq;Ljava/util/HashMap;)V

    .line 738
    .line 739
    .line 740
    new-instance v2, Ljava/util/ArrayList;

    .line 741
    .line 742
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 743
    .line 744
    .line 745
    :goto_11
    invoke-interface {v5}, Lckx;->m()Z

    .line 746
    .line 747
    .line 748
    move-result v11

    .line 749
    if-eqz v11, :cond_23

    .line 750
    .line 751
    invoke-interface {v5, v6}, Lckx;->l(I)Z

    .line 752
    .line 753
    .line 754
    move-result v11

    .line 755
    if-eqz v11, :cond_1b

    .line 756
    .line 757
    move-object/from16 v11, v20

    .line 758
    .line 759
    goto :goto_12

    .line 760
    :cond_1b
    invoke-interface {v5, v6}, Lckx;->e(I)Ljava/lang/String;

    .line 761
    .line 762
    .line 763
    move-result-object v11

    .line 764
    :goto_12
    move-object v12, v0

    .line 765
    check-cast v12, Lguw;

    .line 766
    .line 767
    invoke-virtual {v12}, Lguw;->i()Lgui;

    .line 768
    .line 769
    .line 770
    move-result-object v12

    .line 771
    invoke-virtual {v12, v11}, Lgui;->a(Ljava/lang/String;)Landroid/net/Uri;

    .line 772
    .line 773
    .line 774
    move-result-object v22

    .line 775
    if-eqz v22, :cond_22

    .line 776
    .line 777
    invoke-interface {v5, v8}, Lckx;->c(I)J

    .line 778
    .line 779
    .line 780
    move-result-wide v11

    .line 781
    long-to-int v11, v11

    .line 782
    if-eqz v11, :cond_1c

    .line 783
    .line 784
    move/from16 v23, v3

    .line 785
    .line 786
    goto :goto_13

    .line 787
    :cond_1c
    const/16 v23, 0x0

    .line 788
    .line 789
    :goto_13
    invoke-interface {v5, v1}, Lckx;->l(I)Z

    .line 790
    .line 791
    .line 792
    move-result v11

    .line 793
    if-eqz v11, :cond_1d

    .line 794
    .line 795
    move-object/from16 v11, v20

    .line 796
    .line 797
    goto :goto_14

    .line 798
    :cond_1d
    invoke-interface {v5, v1}, Lckx;->c(I)J

    .line 799
    .line 800
    .line 801
    move-result-wide v11

    .line 802
    invoke-static {v11, v12}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 803
    .line 804
    .line 805
    move-result-object v11

    .line 806
    :goto_14
    move-object v12, v0

    .line 807
    check-cast v12, Lguw;

    .line 808
    .line 809
    invoke-virtual {v12}, Lguw;->i()Lgui;

    .line 810
    .line 811
    .line 812
    move-result-object v12

    .line 813
    invoke-virtual {v12, v11}, Lgui;->d(Ljava/lang/Long;)Lj$/time/Instant;

    .line 814
    .line 815
    .line 816
    move-result-object v24

    .line 817
    if-eqz v24, :cond_21

    .line 818
    .line 819
    invoke-interface {v5, v9}, Lckx;->l(I)Z

    .line 820
    .line 821
    .line 822
    move-result v11

    .line 823
    if-eqz v11, :cond_1e

    .line 824
    .line 825
    move-object/from16 v11, v20

    .line 826
    .line 827
    goto :goto_15

    .line 828
    :cond_1e
    invoke-interface {v5, v9}, Lckx;->c(I)J

    .line 829
    .line 830
    .line 831
    move-result-wide v11

    .line 832
    long-to-int v11, v11

    .line 833
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 834
    .line 835
    .line 836
    move-result-object v11

    .line 837
    :goto_15
    move-object v12, v0

    .line 838
    check-cast v12, Lguw;

    .line 839
    .line 840
    invoke-virtual {v12}, Lguw;->i()Lgui;

    .line 841
    .line 842
    .line 843
    move-result-object v12

    .line 844
    invoke-virtual {v12, v11}, Lgui;->b(Ljava/lang/Integer;)Lxri;

    .line 845
    .line 846
    .line 847
    move-result-object v25

    .line 848
    if-eqz v25, :cond_20

    .line 849
    .line 850
    invoke-interface {v5, v7}, Lckx;->l(I)Z

    .line 851
    .line 852
    .line 853
    move-result v11

    .line 854
    if-eqz v11, :cond_1f

    .line 855
    .line 856
    move-object/from16 v26, v20

    .line 857
    .line 858
    goto :goto_16

    .line 859
    :cond_1f
    invoke-interface {v5, v7}, Lckx;->e(I)Ljava/lang/String;

    .line 860
    .line 861
    .line 862
    move-result-object v11

    .line 863
    move-object/from16 v26, v11

    .line 864
    .line 865
    :goto_16
    new-instance v21, Lgvd;

    .line 866
    .line 867
    invoke-direct/range {v21 .. v26}, Lgvd;-><init>(Landroid/net/Uri;ZLj$/time/Instant;Lxri;Ljava/lang/String;)V

    .line 868
    .line 869
    .line 870
    move-object/from16 v11, v21

    .line 871
    .line 872
    invoke-interface {v5, v6}, Lckx;->e(I)Ljava/lang/String;

    .line 873
    .line 874
    .line 875
    move-result-object v12

    .line 876
    invoke-virtual {v10, v12}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 877
    .line 878
    .line 879
    move-result-object v12

    .line 880
    check-cast v12, Ljava/util/ArrayList;

    .line 881
    .line 882
    new-instance v13, Lgve;

    .line 883
    .line 884
    invoke-direct {v13, v11, v12}, Lgve;-><init>(Lgvd;Ljava/util/List;)V

    .line 885
    .line 886
    .line 887
    invoke-interface {v2, v13}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 888
    .line 889
    .line 890
    goto/16 :goto_11

    .line 891
    .line 892
    :cond_20
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 893
    .line 894
    invoke-direct {v0, v4}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 895
    .line 896
    .line 897
    throw v0

    .line 898
    :cond_21
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 899
    .line 900
    invoke-direct {v0, v15}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 901
    .line 902
    .line 903
    throw v0

    .line 904
    :cond_22
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 905
    .line 906
    invoke-direct {v0, v14}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 907
    .line 908
    .line 909
    throw v0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 910
    :cond_23
    invoke-interface {v5}, Lckx;->close()V

    .line 911
    .line 912
    .line 913
    goto/16 :goto_2f

    .line 914
    .line 915
    :catchall_3
    move-exception v0

    .line 916
    invoke-interface {v5}, Lckx;->close()V

    .line 917
    .line 918
    .line 919
    throw v0

    .line 920
    :pswitch_4
    move-object/from16 v4, p1

    .line 921
    .line 922
    check-cast v4, Lclq;

    .line 923
    .line 924
    invoke-virtual {v4, v2}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 925
    .line 926
    .line 927
    move-result-object v2

    .line 928
    iget-object v0, v0, Lewh;->a:Ljava/lang/Object;

    .line 929
    .line 930
    :try_start_8
    invoke-static {v2, v12}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 931
    .line 932
    .line 933
    move-result v7

    .line 934
    invoke-static {v2, v13}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 935
    .line 936
    .line 937
    move-result v10

    .line 938
    invoke-static {v2, v1}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 939
    .line 940
    .line 941
    move-result v1

    .line 942
    invoke-static {v2, v9}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 943
    .line 944
    .line 945
    move-result v9

    .line 946
    invoke-static {v2, v8}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 947
    .line 948
    .line 949
    move-result v8

    .line 950
    invoke-static {v2, v6}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 951
    .line 952
    .line 953
    move-result v6

    .line 954
    invoke-static {v2, v5}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 955
    .line 956
    .line 957
    move-result v5

    .line 958
    new-instance v11, Ljava/util/HashMap;

    .line 959
    .line 960
    invoke-direct {v11}, Ljava/util/HashMap;-><init>()V

    .line 961
    .line 962
    .line 963
    :goto_17
    invoke-interface {v2}, Lckx;->m()Z

    .line 964
    .line 965
    .line 966
    move-result v12

    .line 967
    if-eqz v12, :cond_25

    .line 968
    .line 969
    invoke-interface {v2, v7}, Lckx;->e(I)Ljava/lang/String;

    .line 970
    .line 971
    .line 972
    move-result-object v12

    .line 973
    invoke-virtual {v11, v12}, Ljava/util/HashMap;->containsKey(Ljava/lang/Object;)Z

    .line 974
    .line 975
    .line 976
    move-result v13

    .line 977
    if-nez v13, :cond_24

    .line 978
    .line 979
    new-instance v13, Ljava/util/ArrayList;

    .line 980
    .line 981
    invoke-direct {v13}, Ljava/util/ArrayList;-><init>()V

    .line 982
    .line 983
    .line 984
    invoke-virtual {v11, v12, v13}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 985
    .line 986
    .line 987
    :cond_24
    goto :goto_17

    .line 988
    :cond_25
    invoke-interface {v2}, Lckx;->k()V

    .line 989
    .line 990
    .line 991
    move-object v12, v0

    .line 992
    check-cast v12, Lguk;

    .line 993
    .line 994
    invoke-virtual {v12, v4, v11}, Lguk;->j(Lclq;Ljava/util/HashMap;)V

    .line 995
    .line 996
    .line 997
    new-instance v4, Ljava/util/ArrayList;

    .line 998
    .line 999
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 1000
    .line 1001
    .line 1002
    :goto_18
    invoke-interface {v2}, Lckx;->m()Z

    .line 1003
    .line 1004
    .line 1005
    move-result v12

    .line 1006
    if-eqz v12, :cond_2e

    .line 1007
    .line 1008
    invoke-interface {v2, v7}, Lckx;->e(I)Ljava/lang/String;

    .line 1009
    .line 1010
    .line 1011
    move-result-object v22

    .line 1012
    invoke-interface {v2, v10}, Lckx;->c(I)J

    .line 1013
    .line 1014
    .line 1015
    move-result-wide v12

    .line 1016
    long-to-int v12, v12

    .line 1017
    if-eqz v12, :cond_26

    .line 1018
    .line 1019
    move/from16 v23, v3

    .line 1020
    .line 1021
    goto :goto_19

    .line 1022
    :cond_26
    const/16 v23, 0x0

    .line 1023
    .line 1024
    :goto_19
    invoke-interface {v2, v1}, Lckx;->l(I)Z

    .line 1025
    .line 1026
    .line 1027
    move-result v12

    .line 1028
    if-eqz v12, :cond_27

    .line 1029
    .line 1030
    move-object/from16 v12, v20

    .line 1031
    .line 1032
    goto :goto_1a

    .line 1033
    :cond_27
    invoke-interface {v2, v1}, Lckx;->c(I)J

    .line 1034
    .line 1035
    .line 1036
    move-result-wide v12

    .line 1037
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 1038
    .line 1039
    .line 1040
    move-result-object v12

    .line 1041
    :goto_1a
    move-object v13, v0

    .line 1042
    check-cast v13, Lguk;

    .line 1043
    .line 1044
    invoke-virtual {v13}, Lguk;->i()Lgui;

    .line 1045
    .line 1046
    .line 1047
    move-result-object v13

    .line 1048
    invoke-virtual {v13, v12}, Lgui;->d(Ljava/lang/Long;)Lj$/time/Instant;

    .line 1049
    .line 1050
    .line 1051
    move-result-object v24

    .line 1052
    if-eqz v24, :cond_2d

    .line 1053
    .line 1054
    invoke-interface {v2, v9}, Lckx;->l(I)Z

    .line 1055
    .line 1056
    .line 1057
    move-result v12

    .line 1058
    if-eqz v12, :cond_28

    .line 1059
    .line 1060
    invoke-interface {v2, v8}, Lckx;->l(I)Z

    .line 1061
    .line 1062
    .line 1063
    move-result v12

    .line 1064
    if-eqz v12, :cond_28

    .line 1065
    .line 1066
    invoke-interface {v2, v6}, Lckx;->l(I)Z

    .line 1067
    .line 1068
    .line 1069
    move-result v12

    .line 1070
    if-eqz v12, :cond_28

    .line 1071
    .line 1072
    move-object/from16 v16, v0

    .line 1073
    .line 1074
    move/from16 v27, v3

    .line 1075
    .line 1076
    move-object/from16 v25, v20

    .line 1077
    .line 1078
    goto :goto_1c

    .line 1079
    :cond_28
    invoke-interface {v2, v9}, Lckx;->e(I)Ljava/lang/String;

    .line 1080
    .line 1081
    .line 1082
    move-result-object v12

    .line 1083
    invoke-interface {v2, v8}, Lckx;->e(I)Ljava/lang/String;

    .line 1084
    .line 1085
    .line 1086
    move-result-object v13

    .line 1087
    invoke-interface {v2, v6}, Lckx;->l(I)Z

    .line 1088
    .line 1089
    .line 1090
    move-result v16

    .line 1091
    if-eqz v16, :cond_29

    .line 1092
    .line 1093
    move/from16 v27, v3

    .line 1094
    .line 1095
    move-object/from16 v3, v20

    .line 1096
    .line 1097
    goto :goto_1b

    .line 1098
    :cond_29
    invoke-interface {v2, v6}, Lckx;->e(I)Ljava/lang/String;

    .line 1099
    .line 1100
    .line 1101
    move-result-object v16

    .line 1102
    move/from16 v27, v3

    .line 1103
    .line 1104
    move-object/from16 v3, v16

    .line 1105
    .line 1106
    :goto_1b
    move-object/from16 v16, v0

    .line 1107
    .line 1108
    new-instance v0, Lgur;

    .line 1109
    .line 1110
    invoke-direct {v0, v12, v13, v3}, Lgur;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 1111
    .line 1112
    .line 1113
    move-object/from16 v25, v0

    .line 1114
    .line 1115
    :goto_1c
    invoke-interface {v2, v5}, Lckx;->l(I)Z

    .line 1116
    .line 1117
    .line 1118
    move-result v0

    .line 1119
    if-nez v0, :cond_2c

    .line 1120
    .line 1121
    invoke-interface {v2, v5}, Lckx;->l(I)Z

    .line 1122
    .line 1123
    .line 1124
    move-result v0

    .line 1125
    if-eqz v0, :cond_2a

    .line 1126
    .line 1127
    move-object/from16 v0, v20

    .line 1128
    .line 1129
    goto :goto_1d

    .line 1130
    :cond_2a
    invoke-interface {v2, v5}, Lckx;->e(I)Ljava/lang/String;

    .line 1131
    .line 1132
    .line 1133
    move-result-object v0

    .line 1134
    :goto_1d
    move-object/from16 v3, v16

    .line 1135
    .line 1136
    check-cast v3, Lguk;

    .line 1137
    .line 1138
    invoke-virtual {v3}, Lguk;->i()Lgui;

    .line 1139
    .line 1140
    .line 1141
    move-result-object v3

    .line 1142
    invoke-virtual {v3, v0}, Lgui;->a(Ljava/lang/String;)Landroid/net/Uri;

    .line 1143
    .line 1144
    .line 1145
    move-result-object v0

    .line 1146
    if-eqz v0, :cond_2b

    .line 1147
    .line 1148
    new-instance v3, Lgus;

    .line 1149
    .line 1150
    invoke-direct {v3, v0}, Lgus;-><init>(Landroid/net/Uri;)V

    .line 1151
    .line 1152
    .line 1153
    move-object/from16 v26, v3

    .line 1154
    .line 1155
    goto :goto_1e

    .line 1156
    :cond_2b
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1157
    .line 1158
    invoke-direct {v0, v14}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1159
    .line 1160
    .line 1161
    throw v0

    .line 1162
    :cond_2c
    move-object/from16 v26, v20

    .line 1163
    .line 1164
    :goto_1e
    new-instance v21, Lguu;

    .line 1165
    .line 1166
    invoke-direct/range {v21 .. v26}, Lguu;-><init>(Ljava/lang/String;ZLj$/time/Instant;Lgur;Lgus;)V

    .line 1167
    .line 1168
    .line 1169
    move-object/from16 v0, v21

    .line 1170
    .line 1171
    invoke-interface {v2, v7}, Lckx;->e(I)Ljava/lang/String;

    .line 1172
    .line 1173
    .line 1174
    move-result-object v3

    .line 1175
    invoke-virtual {v11, v3}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1176
    .line 1177
    .line 1178
    move-result-object v3

    .line 1179
    check-cast v3, Ljava/util/ArrayList;

    .line 1180
    .line 1181
    new-instance v12, Lguv;

    .line 1182
    .line 1183
    invoke-direct {v12, v0, v3}, Lguv;-><init>(Lguu;Ljava/util/List;)V

    .line 1184
    .line 1185
    .line 1186
    invoke-interface {v4, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1187
    .line 1188
    .line 1189
    move-object/from16 v0, v16

    .line 1190
    .line 1191
    move/from16 v3, v27

    .line 1192
    .line 1193
    goto/16 :goto_18

    .line 1194
    .line 1195
    :cond_2d
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1196
    .line 1197
    invoke-direct {v0, v15}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1198
    .line 1199
    .line 1200
    throw v0
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 1201
    :cond_2e
    invoke-interface {v2}, Lckx;->close()V

    .line 1202
    .line 1203
    .line 1204
    move-object v0, v4

    .line 1205
    return-object v0

    .line 1206
    :catchall_4
    move-exception v0

    .line 1207
    invoke-interface {v2}, Lckx;->close()V

    .line 1208
    .line 1209
    .line 1210
    throw v0

    .line 1211
    :pswitch_5
    move/from16 v27, v3

    .line 1212
    .line 1213
    move-object/from16 v3, p1

    .line 1214
    .line 1215
    check-cast v3, Lclq;

    .line 1216
    .line 1217
    invoke-virtual {v3, v2}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 1218
    .line 1219
    .line 1220
    move-result-object v2

    .line 1221
    iget-object v0, v0, Lewh;->a:Ljava/lang/Object;

    .line 1222
    .line 1223
    :try_start_9
    invoke-static {v2, v12}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 1224
    .line 1225
    .line 1226
    move-result v4

    .line 1227
    invoke-static {v2, v13}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 1228
    .line 1229
    .line 1230
    move-result v7

    .line 1231
    invoke-static {v2, v1}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 1232
    .line 1233
    .line 1234
    move-result v1

    .line 1235
    invoke-static {v2, v9}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 1236
    .line 1237
    .line 1238
    move-result v9

    .line 1239
    invoke-static {v2, v8}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 1240
    .line 1241
    .line 1242
    move-result v8

    .line 1243
    invoke-static {v2, v6}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 1244
    .line 1245
    .line 1246
    move-result v6

    .line 1247
    invoke-static {v2, v5}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 1248
    .line 1249
    .line 1250
    move-result v5

    .line 1251
    new-instance v10, Ljava/util/HashMap;

    .line 1252
    .line 1253
    invoke-direct {v10}, Ljava/util/HashMap;-><init>()V

    .line 1254
    .line 1255
    .line 1256
    :goto_1f
    invoke-interface {v2}, Lckx;->m()Z

    .line 1257
    .line 1258
    .line 1259
    move-result v11

    .line 1260
    if-eqz v11, :cond_30

    .line 1261
    .line 1262
    invoke-interface {v2, v4}, Lckx;->e(I)Ljava/lang/String;

    .line 1263
    .line 1264
    .line 1265
    move-result-object v11

    .line 1266
    invoke-virtual {v10, v11}, Ljava/util/HashMap;->containsKey(Ljava/lang/Object;)Z

    .line 1267
    .line 1268
    .line 1269
    move-result v12

    .line 1270
    if-nez v12, :cond_2f

    .line 1271
    .line 1272
    new-instance v12, Ljava/util/ArrayList;

    .line 1273
    .line 1274
    invoke-direct {v12}, Ljava/util/ArrayList;-><init>()V

    .line 1275
    .line 1276
    .line 1277
    invoke-virtual {v10, v11, v12}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1278
    .line 1279
    .line 1280
    :cond_2f
    goto :goto_1f

    .line 1281
    :cond_30
    invoke-interface {v2}, Lckx;->k()V

    .line 1282
    .line 1283
    .line 1284
    move-object v11, v0

    .line 1285
    check-cast v11, Lguk;

    .line 1286
    .line 1287
    invoke-virtual {v11, v3, v10}, Lguk;->j(Lclq;Ljava/util/HashMap;)V

    .line 1288
    .line 1289
    .line 1290
    new-instance v3, Ljava/util/ArrayList;

    .line 1291
    .line 1292
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 1293
    .line 1294
    .line 1295
    :goto_20
    invoke-interface {v2}, Lckx;->m()Z

    .line 1296
    .line 1297
    .line 1298
    move-result v11

    .line 1299
    if-eqz v11, :cond_39

    .line 1300
    .line 1301
    invoke-interface {v2, v4}, Lckx;->e(I)Ljava/lang/String;

    .line 1302
    .line 1303
    .line 1304
    move-result-object v22

    .line 1305
    invoke-interface {v2, v7}, Lckx;->c(I)J

    .line 1306
    .line 1307
    .line 1308
    move-result-wide v11

    .line 1309
    long-to-int v11, v11

    .line 1310
    if-eqz v11, :cond_31

    .line 1311
    .line 1312
    move/from16 v23, v27

    .line 1313
    .line 1314
    goto :goto_21

    .line 1315
    :cond_31
    const/16 v23, 0x0

    .line 1316
    .line 1317
    :goto_21
    invoke-interface {v2, v1}, Lckx;->l(I)Z

    .line 1318
    .line 1319
    .line 1320
    move-result v11

    .line 1321
    if-eqz v11, :cond_32

    .line 1322
    .line 1323
    move-object/from16 v11, v20

    .line 1324
    .line 1325
    goto :goto_22

    .line 1326
    :cond_32
    invoke-interface {v2, v1}, Lckx;->c(I)J

    .line 1327
    .line 1328
    .line 1329
    move-result-wide v11

    .line 1330
    invoke-static {v11, v12}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 1331
    .line 1332
    .line 1333
    move-result-object v11

    .line 1334
    :goto_22
    move-object v12, v0

    .line 1335
    check-cast v12, Lguk;

    .line 1336
    .line 1337
    invoke-virtual {v12}, Lguk;->i()Lgui;

    .line 1338
    .line 1339
    .line 1340
    move-result-object v12

    .line 1341
    invoke-virtual {v12, v11}, Lgui;->d(Ljava/lang/Long;)Lj$/time/Instant;

    .line 1342
    .line 1343
    .line 1344
    move-result-object v24

    .line 1345
    if-eqz v24, :cond_38

    .line 1346
    .line 1347
    invoke-interface {v2, v9}, Lckx;->l(I)Z

    .line 1348
    .line 1349
    .line 1350
    move-result v11

    .line 1351
    if-eqz v11, :cond_33

    .line 1352
    .line 1353
    invoke-interface {v2, v8}, Lckx;->l(I)Z

    .line 1354
    .line 1355
    .line 1356
    move-result v11

    .line 1357
    if-eqz v11, :cond_33

    .line 1358
    .line 1359
    invoke-interface {v2, v6}, Lckx;->l(I)Z

    .line 1360
    .line 1361
    .line 1362
    move-result v11

    .line 1363
    if-eqz v11, :cond_33

    .line 1364
    .line 1365
    move-object/from16 v16, v0

    .line 1366
    .line 1367
    move-object/from16 v25, v20

    .line 1368
    .line 1369
    goto :goto_24

    .line 1370
    :cond_33
    invoke-interface {v2, v9}, Lckx;->e(I)Ljava/lang/String;

    .line 1371
    .line 1372
    .line 1373
    move-result-object v11

    .line 1374
    invoke-interface {v2, v8}, Lckx;->e(I)Ljava/lang/String;

    .line 1375
    .line 1376
    .line 1377
    move-result-object v12

    .line 1378
    invoke-interface {v2, v6}, Lckx;->l(I)Z

    .line 1379
    .line 1380
    .line 1381
    move-result v13

    .line 1382
    if-eqz v13, :cond_34

    .line 1383
    .line 1384
    move-object/from16 v13, v20

    .line 1385
    .line 1386
    goto :goto_23

    .line 1387
    :cond_34
    invoke-interface {v2, v6}, Lckx;->e(I)Ljava/lang/String;

    .line 1388
    .line 1389
    .line 1390
    move-result-object v13

    .line 1391
    :goto_23
    move-object/from16 v16, v0

    .line 1392
    .line 1393
    new-instance v0, Lgur;

    .line 1394
    .line 1395
    invoke-direct {v0, v11, v12, v13}, Lgur;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 1396
    .line 1397
    .line 1398
    move-object/from16 v25, v0

    .line 1399
    .line 1400
    :goto_24
    invoke-interface {v2, v5}, Lckx;->l(I)Z

    .line 1401
    .line 1402
    .line 1403
    move-result v0

    .line 1404
    if-nez v0, :cond_37

    .line 1405
    .line 1406
    invoke-interface {v2, v5}, Lckx;->l(I)Z

    .line 1407
    .line 1408
    .line 1409
    move-result v0

    .line 1410
    if-eqz v0, :cond_35

    .line 1411
    .line 1412
    move-object/from16 v0, v20

    .line 1413
    .line 1414
    goto :goto_25

    .line 1415
    :cond_35
    invoke-interface {v2, v5}, Lckx;->e(I)Ljava/lang/String;

    .line 1416
    .line 1417
    .line 1418
    move-result-object v0

    .line 1419
    :goto_25
    move-object/from16 v11, v16

    .line 1420
    .line 1421
    check-cast v11, Lguk;

    .line 1422
    .line 1423
    invoke-virtual {v11}, Lguk;->i()Lgui;

    .line 1424
    .line 1425
    .line 1426
    move-result-object v11

    .line 1427
    invoke-virtual {v11, v0}, Lgui;->a(Ljava/lang/String;)Landroid/net/Uri;

    .line 1428
    .line 1429
    .line 1430
    move-result-object v0

    .line 1431
    if-eqz v0, :cond_36

    .line 1432
    .line 1433
    new-instance v11, Lgus;

    .line 1434
    .line 1435
    invoke-direct {v11, v0}, Lgus;-><init>(Landroid/net/Uri;)V

    .line 1436
    .line 1437
    .line 1438
    move-object/from16 v26, v11

    .line 1439
    .line 1440
    goto :goto_26

    .line 1441
    :cond_36
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1442
    .line 1443
    invoke-direct {v0, v14}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1444
    .line 1445
    .line 1446
    throw v0

    .line 1447
    :cond_37
    move-object/from16 v26, v20

    .line 1448
    .line 1449
    :goto_26
    new-instance v21, Lguu;

    .line 1450
    .line 1451
    invoke-direct/range {v21 .. v26}, Lguu;-><init>(Ljava/lang/String;ZLj$/time/Instant;Lgur;Lgus;)V

    .line 1452
    .line 1453
    .line 1454
    move-object/from16 v0, v21

    .line 1455
    .line 1456
    invoke-interface {v2, v4}, Lckx;->e(I)Ljava/lang/String;

    .line 1457
    .line 1458
    .line 1459
    move-result-object v11

    .line 1460
    invoke-virtual {v10, v11}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1461
    .line 1462
    .line 1463
    move-result-object v11

    .line 1464
    check-cast v11, Ljava/util/ArrayList;

    .line 1465
    .line 1466
    new-instance v12, Lguv;

    .line 1467
    .line 1468
    invoke-direct {v12, v0, v11}, Lguv;-><init>(Lguu;Ljava/util/List;)V

    .line 1469
    .line 1470
    .line 1471
    invoke-interface {v3, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1472
    .line 1473
    .line 1474
    move-object/from16 v0, v16

    .line 1475
    .line 1476
    goto/16 :goto_20

    .line 1477
    .line 1478
    :cond_38
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1479
    .line 1480
    invoke-direct {v0, v15}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1481
    .line 1482
    .line 1483
    throw v0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_5

    .line 1484
    :cond_39
    invoke-interface {v2}, Lckx;->close()V

    .line 1485
    .line 1486
    .line 1487
    move-object v0, v3

    .line 1488
    return-object v0

    .line 1489
    :catchall_5
    move-exception v0

    .line 1490
    invoke-interface {v2}, Lckx;->close()V

    .line 1491
    .line 1492
    .line 1493
    throw v0

    .line 1494
    :pswitch_6
    move/from16 v27, v3

    .line 1495
    .line 1496
    move-object/from16 v2, p1

    .line 1497
    .line 1498
    check-cast v2, Lclq;

    .line 1499
    .line 1500
    const-string v3, "SELECT * FROM custom_sticker_metadata WHERE deleted = 1 ORDER BY createdAt DESC"

    .line 1501
    .line 1502
    invoke-virtual {v2, v3}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 1503
    .line 1504
    .line 1505
    move-result-object v3

    .line 1506
    iget-object v0, v0, Lewh;->a:Ljava/lang/Object;

    .line 1507
    .line 1508
    :try_start_a
    invoke-static {v3, v12}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 1509
    .line 1510
    .line 1511
    move-result v4

    .line 1512
    invoke-static {v3, v13}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 1513
    .line 1514
    .line 1515
    move-result v7

    .line 1516
    invoke-static {v3, v1}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 1517
    .line 1518
    .line 1519
    move-result v1

    .line 1520
    invoke-static {v3, v9}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 1521
    .line 1522
    .line 1523
    move-result v9

    .line 1524
    invoke-static {v3, v8}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 1525
    .line 1526
    .line 1527
    move-result v8

    .line 1528
    invoke-static {v3, v6}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 1529
    .line 1530
    .line 1531
    move-result v6

    .line 1532
    invoke-static {v3, v5}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 1533
    .line 1534
    .line 1535
    move-result v5

    .line 1536
    new-instance v10, Ljava/util/HashMap;

    .line 1537
    .line 1538
    invoke-direct {v10}, Ljava/util/HashMap;-><init>()V

    .line 1539
    .line 1540
    .line 1541
    :goto_27
    invoke-interface {v3}, Lckx;->m()Z

    .line 1542
    .line 1543
    .line 1544
    move-result v11

    .line 1545
    if-eqz v11, :cond_3b

    .line 1546
    .line 1547
    invoke-interface {v3, v4}, Lckx;->e(I)Ljava/lang/String;

    .line 1548
    .line 1549
    .line 1550
    move-result-object v11

    .line 1551
    invoke-virtual {v10, v11}, Ljava/util/HashMap;->containsKey(Ljava/lang/Object;)Z

    .line 1552
    .line 1553
    .line 1554
    move-result v12

    .line 1555
    if-nez v12, :cond_3a

    .line 1556
    .line 1557
    new-instance v12, Ljava/util/ArrayList;

    .line 1558
    .line 1559
    invoke-direct {v12}, Ljava/util/ArrayList;-><init>()V

    .line 1560
    .line 1561
    .line 1562
    invoke-virtual {v10, v11, v12}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1563
    .line 1564
    .line 1565
    :cond_3a
    goto :goto_27

    .line 1566
    :cond_3b
    invoke-interface {v3}, Lckx;->k()V

    .line 1567
    .line 1568
    .line 1569
    move-object v11, v0

    .line 1570
    check-cast v11, Lguk;

    .line 1571
    .line 1572
    invoke-virtual {v11, v2, v10}, Lguk;->j(Lclq;Ljava/util/HashMap;)V

    .line 1573
    .line 1574
    .line 1575
    new-instance v2, Ljava/util/ArrayList;

    .line 1576
    .line 1577
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 1578
    .line 1579
    .line 1580
    :goto_28
    invoke-interface {v3}, Lckx;->m()Z

    .line 1581
    .line 1582
    .line 1583
    move-result v11

    .line 1584
    if-eqz v11, :cond_44

    .line 1585
    .line 1586
    invoke-interface {v3, v4}, Lckx;->e(I)Ljava/lang/String;

    .line 1587
    .line 1588
    .line 1589
    move-result-object v22

    .line 1590
    invoke-interface {v3, v7}, Lckx;->c(I)J

    .line 1591
    .line 1592
    .line 1593
    move-result-wide v11

    .line 1594
    long-to-int v11, v11

    .line 1595
    if-eqz v11, :cond_3c

    .line 1596
    .line 1597
    move/from16 v23, v27

    .line 1598
    .line 1599
    goto :goto_29

    .line 1600
    :cond_3c
    const/16 v23, 0x0

    .line 1601
    .line 1602
    :goto_29
    invoke-interface {v3, v1}, Lckx;->l(I)Z

    .line 1603
    .line 1604
    .line 1605
    move-result v11

    .line 1606
    if-eqz v11, :cond_3d

    .line 1607
    .line 1608
    move-object/from16 v11, v20

    .line 1609
    .line 1610
    goto :goto_2a

    .line 1611
    :cond_3d
    invoke-interface {v3, v1}, Lckx;->c(I)J

    .line 1612
    .line 1613
    .line 1614
    move-result-wide v11

    .line 1615
    invoke-static {v11, v12}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 1616
    .line 1617
    .line 1618
    move-result-object v11

    .line 1619
    :goto_2a
    move-object v12, v0

    .line 1620
    check-cast v12, Lguk;

    .line 1621
    .line 1622
    invoke-virtual {v12}, Lguk;->i()Lgui;

    .line 1623
    .line 1624
    .line 1625
    move-result-object v12

    .line 1626
    invoke-virtual {v12, v11}, Lgui;->d(Ljava/lang/Long;)Lj$/time/Instant;

    .line 1627
    .line 1628
    .line 1629
    move-result-object v24

    .line 1630
    if-eqz v24, :cond_43

    .line 1631
    .line 1632
    invoke-interface {v3, v9}, Lckx;->l(I)Z

    .line 1633
    .line 1634
    .line 1635
    move-result v11

    .line 1636
    if-eqz v11, :cond_3e

    .line 1637
    .line 1638
    invoke-interface {v3, v8}, Lckx;->l(I)Z

    .line 1639
    .line 1640
    .line 1641
    move-result v11

    .line 1642
    if-eqz v11, :cond_3e

    .line 1643
    .line 1644
    invoke-interface {v3, v6}, Lckx;->l(I)Z

    .line 1645
    .line 1646
    .line 1647
    move-result v11

    .line 1648
    if-eqz v11, :cond_3e

    .line 1649
    .line 1650
    move-object/from16 v16, v0

    .line 1651
    .line 1652
    move-object/from16 v25, v20

    .line 1653
    .line 1654
    goto :goto_2c

    .line 1655
    :cond_3e
    invoke-interface {v3, v9}, Lckx;->e(I)Ljava/lang/String;

    .line 1656
    .line 1657
    .line 1658
    move-result-object v11

    .line 1659
    invoke-interface {v3, v8}, Lckx;->e(I)Ljava/lang/String;

    .line 1660
    .line 1661
    .line 1662
    move-result-object v12

    .line 1663
    invoke-interface {v3, v6}, Lckx;->l(I)Z

    .line 1664
    .line 1665
    .line 1666
    move-result v13

    .line 1667
    if-eqz v13, :cond_3f

    .line 1668
    .line 1669
    move-object/from16 v13, v20

    .line 1670
    .line 1671
    goto :goto_2b

    .line 1672
    :cond_3f
    invoke-interface {v3, v6}, Lckx;->e(I)Ljava/lang/String;

    .line 1673
    .line 1674
    .line 1675
    move-result-object v13

    .line 1676
    :goto_2b
    move-object/from16 v16, v0

    .line 1677
    .line 1678
    new-instance v0, Lgur;

    .line 1679
    .line 1680
    invoke-direct {v0, v11, v12, v13}, Lgur;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 1681
    .line 1682
    .line 1683
    move-object/from16 v25, v0

    .line 1684
    .line 1685
    :goto_2c
    invoke-interface {v3, v5}, Lckx;->l(I)Z

    .line 1686
    .line 1687
    .line 1688
    move-result v0

    .line 1689
    if-nez v0, :cond_42

    .line 1690
    .line 1691
    invoke-interface {v3, v5}, Lckx;->l(I)Z

    .line 1692
    .line 1693
    .line 1694
    move-result v0

    .line 1695
    if-eqz v0, :cond_40

    .line 1696
    .line 1697
    move-object/from16 v0, v20

    .line 1698
    .line 1699
    goto :goto_2d

    .line 1700
    :cond_40
    invoke-interface {v3, v5}, Lckx;->e(I)Ljava/lang/String;

    .line 1701
    .line 1702
    .line 1703
    move-result-object v0

    .line 1704
    :goto_2d
    move-object/from16 v11, v16

    .line 1705
    .line 1706
    check-cast v11, Lguk;

    .line 1707
    .line 1708
    invoke-virtual {v11}, Lguk;->i()Lgui;

    .line 1709
    .line 1710
    .line 1711
    move-result-object v11

    .line 1712
    invoke-virtual {v11, v0}, Lgui;->a(Ljava/lang/String;)Landroid/net/Uri;

    .line 1713
    .line 1714
    .line 1715
    move-result-object v0

    .line 1716
    if-eqz v0, :cond_41

    .line 1717
    .line 1718
    new-instance v11, Lgus;

    .line 1719
    .line 1720
    invoke-direct {v11, v0}, Lgus;-><init>(Landroid/net/Uri;)V

    .line 1721
    .line 1722
    .line 1723
    move-object/from16 v26, v11

    .line 1724
    .line 1725
    goto :goto_2e

    .line 1726
    :cond_41
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1727
    .line 1728
    invoke-direct {v0, v14}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1729
    .line 1730
    .line 1731
    throw v0

    .line 1732
    :cond_42
    move-object/from16 v26, v20

    .line 1733
    .line 1734
    :goto_2e
    new-instance v21, Lguu;

    .line 1735
    .line 1736
    invoke-direct/range {v21 .. v26}, Lguu;-><init>(Ljava/lang/String;ZLj$/time/Instant;Lgur;Lgus;)V

    .line 1737
    .line 1738
    .line 1739
    move-object/from16 v0, v21

    .line 1740
    .line 1741
    invoke-interface {v3, v4}, Lckx;->e(I)Ljava/lang/String;

    .line 1742
    .line 1743
    .line 1744
    move-result-object v11

    .line 1745
    invoke-virtual {v10, v11}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1746
    .line 1747
    .line 1748
    move-result-object v11

    .line 1749
    check-cast v11, Ljava/util/ArrayList;

    .line 1750
    .line 1751
    new-instance v12, Lguv;

    .line 1752
    .line 1753
    invoke-direct {v12, v0, v11}, Lguv;-><init>(Lguu;Ljava/util/List;)V

    .line 1754
    .line 1755
    .line 1756
    invoke-interface {v2, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1757
    .line 1758
    .line 1759
    move-object/from16 v0, v16

    .line 1760
    .line 1761
    goto/16 :goto_28

    .line 1762
    .line 1763
    :cond_43
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1764
    .line 1765
    invoke-direct {v0, v15}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1766
    .line 1767
    .line 1768
    throw v0
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_6

    .line 1769
    :cond_44
    invoke-interface {v3}, Lckx;->close()V

    .line 1770
    .line 1771
    .line 1772
    :goto_2f
    move-object v0, v2

    .line 1773
    return-object v0

    .line 1774
    :catchall_6
    move-exception v0

    .line 1775
    invoke-interface {v3}, Lckx;->close()V

    .line 1776
    .line 1777
    .line 1778
    throw v0

    .line 1779
    :pswitch_7
    move-object/from16 v1, p1

    .line 1780
    .line 1781
    check-cast v1, Lwjm;

    .line 1782
    .line 1783
    const-string v2, "state"

    .line 1784
    .line 1785
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1786
    .line 1787
    .line 1788
    iget-object v0, v0, Lewh;->a:Ljava/lang/Object;

    .line 1789
    .line 1790
    sget-object v2, Lwjm;->b:Lwjm;

    .line 1791
    .line 1792
    if-ne v1, v2, :cond_45

    .line 1793
    .line 1794
    check-cast v0, Lggs;

    .line 1795
    .line 1796
    iget-object v0, v0, Lggs;->c:Lwmh;

    .line 1797
    .line 1798
    if-eqz v0, :cond_47

    .line 1799
    .line 1800
    sget-object v1, Lwjm;->c:Lwjm;

    .line 1801
    .line 1802
    const/4 v2, 0x0

    .line 1803
    invoke-virtual {v0, v1, v2}, Lwmh;->h(Lwjm;Z)V

    .line 1804
    .line 1805
    .line 1806
    goto :goto_30

    .line 1807
    :cond_45
    const/4 v2, 0x0

    .line 1808
    sget-object v3, Lwjm;->d:Lwjm;

    .line 1809
    .line 1810
    if-ne v1, v3, :cond_46

    .line 1811
    .line 1812
    check-cast v0, Lggs;

    .line 1813
    .line 1814
    iget-object v0, v0, Lggs;->c:Lwmh;

    .line 1815
    .line 1816
    if-eqz v0, :cond_47

    .line 1817
    .line 1818
    sget-object v1, Lwjm;->a:Lwjm;

    .line 1819
    .line 1820
    invoke-virtual {v0, v1, v2}, Lwmh;->h(Lwjm;Z)V

    .line 1821
    .line 1822
    .line 1823
    goto :goto_30

    .line 1824
    :cond_46
    sget-object v3, Lwjm;->a:Lwjm;

    .line 1825
    .line 1826
    if-ne v1, v3, :cond_47

    .line 1827
    .line 1828
    check-cast v0, Lggs;

    .line 1829
    .line 1830
    iput-boolean v2, v0, Lggs;->d:Z

    .line 1831
    .line 1832
    :cond_47
    :goto_30
    sget-object v0, Lactx;->a:Lactx;

    .line 1833
    .line 1834
    return-object v0

    .line 1835
    :pswitch_8
    move-object/from16 v1, p1

    .line 1836
    .line 1837
    check-cast v1, Lfuw;

    .line 1838
    .line 1839
    const-string v2, "contact"

    .line 1840
    .line 1841
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1842
    .line 1843
    .line 1844
    iget-wide v1, v1, Lfuw;->a:J

    .line 1845
    .line 1846
    iget-object v0, v0, Lewh;->a:Ljava/lang/Object;

    .line 1847
    .line 1848
    check-cast v0, Lfvo;

    .line 1849
    .line 1850
    iget-object v3, v0, Lfvo;->b:Lmph;

    .line 1851
    .line 1852
    new-instance v4, Lfwi;

    .line 1853
    .line 1854
    invoke-interface {v3}, Lmph;->e()Lj$/time/Instant;

    .line 1855
    .line 1856
    .line 1857
    move-result-object v3

    .line 1858
    const-string v5, "instant(...)"

    .line 1859
    .line 1860
    invoke-static {v3, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1861
    .line 1862
    .line 1863
    invoke-direct {v4, v1, v2, v3}, Lfwi;-><init>(JLj$/time/Instant;)V

    .line 1864
    .line 1865
    .line 1866
    iput-object v4, v0, Lfvo;->d:Lfwi;

    .line 1867
    .line 1868
    sget-object v0, Lactx;->a:Lactx;

    .line 1869
    .line 1870
    return-object v0

    .line 1871
    :pswitch_9
    move/from16 v27, v3

    .line 1872
    .line 1873
    move-object/from16 v1, p1

    .line 1874
    .line 1875
    check-cast v1, Lfwa;

    .line 1876
    .line 1877
    const-string v2, "item"

    .line 1878
    .line 1879
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1880
    .line 1881
    .line 1882
    iget-object v2, v1, Lfwa;->a:Ljava/lang/String;

    .line 1883
    .line 1884
    iget-object v1, v1, Lfwa;->b:Ljava/lang/CharSequence;

    .line 1885
    .line 1886
    const/4 v3, 0x2

    .line 1887
    new-array v3, v3, [Ljava/lang/Object;

    .line 1888
    .line 1889
    const/16 v19, 0x0

    .line 1890
    .line 1891
    aput-object v2, v3, v19

    .line 1892
    .line 1893
    aput-object v1, v3, v27

    .line 1894
    .line 1895
    iget-object v0, v0, Lewh;->a:Ljava/lang/Object;

    .line 1896
    .line 1897
    check-cast v0, Landroid/content/Context;

    .line 1898
    .line 1899
    const v1, 0x7f140229

    .line 1900
    .line 1901
    .line 1902
    invoke-virtual {v0, v1, v3}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 1903
    .line 1904
    .line 1905
    move-result-object v0

    .line 1906
    const-string v1, "getString(...)"

    .line 1907
    .line 1908
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1909
    .line 1910
    .line 1911
    return-object v0

    .line 1912
    :pswitch_a
    move/from16 v27, v3

    .line 1913
    .line 1914
    move-object/from16 v0, p1

    .line 1915
    .line 1916
    check-cast v0, Lexx;

    .line 1917
    .line 1918
    if-nez v0, :cond_48

    .line 1919
    .line 1920
    invoke-static/range {v17 .. v17}, Lacyo;->i(Ljava/lang/String;)V

    .line 1921
    .line 1922
    .line 1923
    :cond_48
    move/from16 v1, v27

    .line 1924
    .line 1925
    invoke-static {v0, v1}, Lexz;->b(Lexx;Z)V

    .line 1926
    .line 1927
    .line 1928
    const v1, 0x7f1700c8

    .line 1929
    .line 1930
    .line 1931
    invoke-virtual {v0, v1}, Lexx;->a(I)V

    .line 1932
    .line 1933
    .line 1934
    sget-object v0, Lactx;->a:Lactx;

    .line 1935
    .line 1936
    return-object v0

    .line 1937
    :pswitch_b
    move v1, v3

    .line 1938
    move-object/from16 v0, p1

    .line 1939
    .line 1940
    check-cast v0, Lexx;

    .line 1941
    .line 1942
    if-nez v0, :cond_49

    .line 1943
    .line 1944
    invoke-static/range {v17 .. v17}, Lacyo;->i(Ljava/lang/String;)V

    .line 1945
    .line 1946
    .line 1947
    :cond_49
    iput-boolean v1, v0, Lexx;->c:Z

    .line 1948
    .line 1949
    const-string v2, "US"

    .line 1950
    .line 1951
    iput-object v2, v0, Lexx;->d:Ljava/lang/String;

    .line 1952
    .line 1953
    invoke-static {v0, v1}, Lexz;->b(Lexx;Z)V

    .line 1954
    .line 1955
    .line 1956
    const v1, 0x7f17015d

    .line 1957
    .line 1958
    .line 1959
    invoke-virtual {v0, v1}, Lexx;->a(I)V

    .line 1960
    .line 1961
    .line 1962
    const v1, 0x7f170160

    .line 1963
    .line 1964
    .line 1965
    const v2, 0x7f17015e

    .line 1966
    .line 1967
    .line 1968
    filled-new-array {v1, v2}, [I

    .line 1969
    .line 1970
    .line 1971
    move-result-object v1

    .line 1972
    invoke-virtual {v0, v1}, Lexx;->b([I)V

    .line 1973
    .line 1974
    .line 1975
    sget-object v0, Lactx;->a:Lactx;

    .line 1976
    .line 1977
    return-object v0

    .line 1978
    :pswitch_c
    move-object/from16 v0, p1

    .line 1979
    .line 1980
    check-cast v0, Lexx;

    .line 1981
    .line 1982
    if-nez v0, :cond_4a

    .line 1983
    .line 1984
    invoke-static/range {v17 .. v17}, Lacyo;->i(Ljava/lang/String;)V

    .line 1985
    .line 1986
    .line 1987
    :cond_4a
    const/4 v1, 0x1

    .line 1988
    iput-boolean v1, v0, Lexx;->c:Z

    .line 1989
    .line 1990
    invoke-static {v0, v1}, Lexz;->b(Lexx;Z)V

    .line 1991
    .line 1992
    .line 1993
    const v1, 0x7f170332

    .line 1994
    .line 1995
    .line 1996
    invoke-virtual {v0, v1}, Lexx;->a(I)V

    .line 1997
    .line 1998
    .line 1999
    sget-object v0, Lactx;->a:Lactx;

    .line 2000
    .line 2001
    return-object v0

    .line 2002
    :pswitch_d
    move v1, v3

    .line 2003
    move-object/from16 v0, p1

    .line 2004
    .line 2005
    check-cast v0, Lexx;

    .line 2006
    .line 2007
    if-nez v0, :cond_4b

    .line 2008
    .line 2009
    invoke-static/range {v17 .. v17}, Lacyo;->i(Ljava/lang/String;)V

    .line 2010
    .line 2011
    .line 2012
    :cond_4b
    iput-boolean v1, v0, Lexx;->c:Z

    .line 2013
    .line 2014
    invoke-static {v0, v1}, Lexz;->b(Lexx;Z)V

    .line 2015
    .line 2016
    .line 2017
    const v1, 0x7f1702e6

    .line 2018
    .line 2019
    .line 2020
    invoke-virtual {v0, v1}, Lexx;->a(I)V

    .line 2021
    .line 2022
    .line 2023
    sget-object v0, Lactx;->a:Lactx;

    .line 2024
    .line 2025
    return-object v0

    .line 2026
    :pswitch_e
    move v1, v3

    .line 2027
    move-object/from16 v0, p1

    .line 2028
    .line 2029
    check-cast v0, Lexx;

    .line 2030
    .line 2031
    if-nez v0, :cond_4c

    .line 2032
    .line 2033
    invoke-static/range {v17 .. v17}, Lacyo;->i(Ljava/lang/String;)V

    .line 2034
    .line 2035
    .line 2036
    :cond_4c
    iput-boolean v1, v0, Lexx;->c:Z

    .line 2037
    .line 2038
    invoke-static {v0, v1}, Lexz;->b(Lexx;Z)V

    .line 2039
    .line 2040
    .line 2041
    const v1, 0x7f1702e5

    .line 2042
    .line 2043
    .line 2044
    invoke-virtual {v0, v1}, Lexx;->a(I)V

    .line 2045
    .line 2046
    .line 2047
    sget-object v0, Lactx;->a:Lactx;

    .line 2048
    .line 2049
    return-object v0

    .line 2050
    :pswitch_f
    move-object/from16 v0, p1

    .line 2051
    .line 2052
    check-cast v0, Lexx;

    .line 2053
    .line 2054
    if-nez v0, :cond_4d

    .line 2055
    .line 2056
    invoke-static/range {v17 .. v17}, Lacyo;->i(Ljava/lang/String;)V

    .line 2057
    .line 2058
    .line 2059
    :cond_4d
    const v1, 0x7f17024b

    .line 2060
    .line 2061
    .line 2062
    const v2, 0x7f17024e

    .line 2063
    .line 2064
    .line 2065
    filled-new-array {v1, v2}, [I

    .line 2066
    .line 2067
    .line 2068
    move-result-object v1

    .line 2069
    invoke-virtual {v0, v1}, Lexx;->b([I)V

    .line 2070
    .line 2071
    .line 2072
    const v1, 0x7f170194

    .line 2073
    .line 2074
    .line 2075
    invoke-virtual {v0, v1}, Lexx;->a(I)V

    .line 2076
    .line 2077
    .line 2078
    sget-object v0, Lactx;->a:Lactx;

    .line 2079
    .line 2080
    goto :goto_32

    .line 2081
    :pswitch_10
    move-object/from16 v0, p1

    .line 2082
    .line 2083
    check-cast v0, Lexx;

    .line 2084
    .line 2085
    if-nez v0, :cond_4e

    .line 2086
    .line 2087
    invoke-static/range {v17 .. v17}, Lacyo;->i(Ljava/lang/String;)V

    .line 2088
    .line 2089
    .line 2090
    :cond_4e
    const/4 v1, 0x1

    .line 2091
    invoke-static {v0, v1}, Lexz;->b(Lexx;Z)V

    .line 2092
    .line 2093
    .line 2094
    const v1, 0x7f1701df

    .line 2095
    .line 2096
    .line 2097
    invoke-virtual {v0, v1}, Lexx;->a(I)V

    .line 2098
    .line 2099
    .line 2100
    sget-object v0, Lactx;->a:Lactx;

    .line 2101
    .line 2102
    goto :goto_32

    .line 2103
    :pswitch_11
    move v1, v3

    .line 2104
    move-object/from16 v0, p1

    .line 2105
    .line 2106
    check-cast v0, Lexx;

    .line 2107
    .line 2108
    if-nez v0, :cond_4f

    .line 2109
    .line 2110
    invoke-static/range {v17 .. v17}, Lacyo;->i(Ljava/lang/String;)V

    .line 2111
    .line 2112
    .line 2113
    :cond_4f
    iput-boolean v1, v0, Lexx;->c:Z

    .line 2114
    .line 2115
    invoke-static {v0, v1}, Lexz;->b(Lexx;Z)V

    .line 2116
    .line 2117
    .line 2118
    const v1, 0x7f170156

    .line 2119
    .line 2120
    .line 2121
    invoke-virtual {v0, v1}, Lexx;->a(I)V

    .line 2122
    .line 2123
    .line 2124
    sget-object v0, Lactx;->a:Lactx;

    .line 2125
    .line 2126
    goto :goto_32

    .line 2127
    :pswitch_12
    move-object/from16 v1, p1

    .line 2128
    .line 2129
    check-cast v1, Landroid/service/personalcontext/Token;

    .line 2130
    .line 2131
    move-object/from16 v2, v18

    .line 2132
    .line 2133
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 2134
    .line 2135
    .line 2136
    iget-object v0, v0, Lewh;->a:Ljava/lang/Object;

    .line 2137
    .line 2138
    check-cast v0, Ldse;

    .line 2139
    .line 2140
    iget-object v0, v0, Ldse;->b:Landroid/service/personalcontext/insight/BundleInsight$Builder;

    .line 2141
    .line 2142
    invoke-virtual {v0, v1}, Landroid/service/personalcontext/insight/BundleInsight$Builder;->addToken(Landroid/service/personalcontext/Token;)Landroid/service/personalcontext/insight/BundleInsight$Builder;

    .line 2143
    .line 2144
    .line 2145
    move-result-object v0

    .line 2146
    const-string v1, "addToken(...)"

    .line 2147
    .line 2148
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 2149
    .line 2150
    .line 2151
    goto :goto_32

    .line 2152
    :pswitch_13
    move-object/from16 v2, v18

    .line 2153
    .line 2154
    move-object/from16 v1, p1

    .line 2155
    .line 2156
    check-cast v1, Ljava/lang/Integer;

    .line 2157
    .line 2158
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 2159
    .line 2160
    .line 2161
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 2162
    .line 2163
    .line 2164
    move-result v1

    .line 2165
    iget-object v0, v0, Lewh;->a:Ljava/lang/Object;

    .line 2166
    .line 2167
    check-cast v0, Laeaf;

    .line 2168
    .line 2169
    invoke-virtual {v0, v1}, Laeaf;->f(I)V

    .line 2170
    .line 2171
    .line 2172
    sget-object v0, Lactx;->a:Lactx;

    .line 2173
    .line 2174
    goto :goto_32

    .line 2175
    :cond_50
    :goto_31
    sget-object v0, Lactx;->a:Lactx;

    .line 2176
    .line 2177
    :goto_32
    return-object v0

    .line 2178
    nop

    .line 2179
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
