.class public final Lpor;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Ljava/lang/String;

.field public static final c:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/keyboard/impl/JsonUtils"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpor;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "String"

    .line 10
    .line 11
    sput-object v0, Lpor;->b:Ljava/lang/String;

    .line 12
    .line 13
    const-string v0, "Integer"

    .line 14
    .line 15
    sput-object v0, Lpor;->c:Ljava/lang/String;

    .line 16
    .line 17
    return-void
.end method

.method public static a(Ljava/lang/String;)Lwyx;
    .locals 13

    .line 1
    new-instance v0, Lwys;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 5
    .line 6
    .line 7
    const-string v7, "JsonUtils.java"

    .line 8
    .line 9
    :try_start_0
    new-instance v2, Landroid/util/JsonReader;

    .line 10
    .line 11
    new-instance v3, Ljava/io/StringReader;

    .line 12
    .line 13
    invoke-direct {v3, p0}, Ljava/io/StringReader;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {v2, v3}, Landroid/util/JsonReader;-><init>(Ljava/io/Reader;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1

    .line 17
    .line 18
    .line 19
    :try_start_1
    invoke-virtual {v2}, Landroid/util/JsonReader;->beginArray()V

    .line 20
    .line 21
    .line 22
    :goto_0
    invoke-virtual {v2}, Landroid/util/JsonReader;->hasNext()Z

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    if-eqz p0, :cond_11

    .line 27
    .line 28
    invoke-virtual {v2}, Landroid/util/JsonReader;->beginObject()V

    .line 29
    .line 30
    .line 31
    :goto_1
    invoke-virtual {v2}, Landroid/util/JsonReader;->hasNext()Z

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    if-eqz p0, :cond_10

    .line 36
    .line 37
    invoke-virtual {v2}, Landroid/util/JsonReader;->nextName()Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    sget-object v3, Lpor;->c:Ljava/lang/String;

    .line 42
    .line 43
    invoke-virtual {p0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    move-result v3

    .line 47
    if-eqz v3, :cond_0

    .line 48
    .line 49
    invoke-virtual {v2}, Landroid/util/JsonReader;->nextInt()I

    .line 50
    .line 51
    .line 52
    move-result p0

    .line 53
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    invoke-virtual {v0, p0}, Lwys;->h(Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    goto/16 :goto_a

    .line 61
    .line 62
    :cond_0
    sget-object v3, Lpor;->b:Ljava/lang/String;

    .line 63
    .line 64
    invoke-virtual {p0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    move-result v3

    .line 68
    if-eqz v3, :cond_1

    .line 69
    .line 70
    invoke-virtual {v2}, Landroid/util/JsonReader;->nextString()Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    invoke-virtual {v0, p0}, Lwys;->h(Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    goto/16 :goto_a

    .line 78
    .line 79
    :cond_1
    const-string v3, "KeyData::keycode"

    .line 80
    .line 81
    invoke-virtual {p0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 82
    .line 83
    .line 84
    move-result v3

    .line 85
    if-eqz v3, :cond_2

    .line 86
    .line 87
    invoke-virtual {v2}, Landroid/util/JsonReader;->nextInt()I

    .line 88
    .line 89
    .line 90
    move-result p0

    .line 91
    invoke-static {v2, p0}, Lpor;->b(Landroid/util/JsonReader;I)Lqey;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    invoke-virtual {v0, p0}, Lwys;->h(Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    goto/16 :goto_a

    .line 99
    .line 100
    :cond_2
    const-string v3, "KeyHistory"

    .line 101
    .line 102
    invoke-virtual {p0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 103
    .line 104
    .line 105
    move-result v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 106
    const-string v4, "Invalid name: %s"

    .line 107
    .line 108
    const-string v5, "com/google/android/libraries/inputmethod/keyboard/impl/JsonUtils"

    .line 109
    .line 110
    if-nez v3, :cond_3

    .line 111
    .line 112
    :try_start_2
    sget-object v3, Lpor;->a:Lxhg;

    .line 113
    .line 114
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 115
    .line 116
    .line 117
    move-result-object v3

    .line 118
    check-cast v3, Lxhd;

    .line 119
    .line 120
    const-string v6, "jsonStrToList"

    .line 121
    .line 122
    const/16 v8, 0x70

    .line 123
    .line 124
    invoke-interface {v3, v5, v6, v8, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 125
    .line 126
    .line 127
    move-result-object v3

    .line 128
    check-cast v3, Lxhd;

    .line 129
    .line 130
    invoke-interface {v3, v4, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 131
    .line 132
    .line 133
    invoke-virtual {v2}, Landroid/util/JsonReader;->skipValue()V

    .line 134
    .line 135
    .line 136
    goto/16 :goto_a

    .line 137
    .line 138
    :cond_3
    invoke-virtual {v2}, Landroid/util/JsonReader;->beginObject()V

    .line 139
    .line 140
    .line 141
    const/4 p0, 0x0

    .line 142
    move-object v3, p0

    .line 143
    :goto_2
    invoke-virtual {v2}, Landroid/util/JsonReader;->hasNext()Z

    .line 144
    .line 145
    .line 146
    move-result v6
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 147
    const-string v8, "readKeyHistoryObject"

    .line 148
    .line 149
    const-string v9, "JsonUtils.java"

    .line 150
    .line 151
    if-eqz v6, :cond_d

    .line 152
    .line 153
    :try_start_3
    invoke-virtual {v2}, Landroid/util/JsonReader;->nextName()Ljava/lang/String;

    .line 154
    .line 155
    .line 156
    move-result-object v6

    .line 157
    const-string v10, "actionDefs"

    .line 158
    .line 159
    invoke-virtual {v6, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 160
    .line 161
    .line 162
    move-result v10

    .line 163
    if-eqz v10, :cond_c

    .line 164
    .line 165
    new-instance v3, Lwys;

    .line 166
    .line 167
    invoke-direct {v3, v1}, Lwym;-><init>(I)V

    .line 168
    .line 169
    .line 170
    invoke-virtual {v2}, Landroid/util/JsonReader;->beginArray()V

    .line 171
    .line 172
    .line 173
    :goto_3
    invoke-virtual {v2}, Landroid/util/JsonReader;->hasNext()Z

    .line 174
    .line 175
    .line 176
    move-result v6

    .line 177
    if-eqz v6, :cond_b

    .line 178
    .line 179
    new-instance v6, Lqea;

    .line 180
    .line 181
    invoke-direct {v6}, Lqea;-><init>()V

    .line 182
    .line 183
    .line 184
    invoke-virtual {v2}, Landroid/util/JsonReader;->beginObject()V

    .line 185
    .line 186
    .line 187
    :goto_4
    invoke-virtual {v2}, Landroid/util/JsonReader;->hasNext()Z

    .line 188
    .line 189
    .line 190
    move-result v8

    .line 191
    if-eqz v8, :cond_9

    .line 192
    .line 193
    invoke-virtual {v2}, Landroid/util/JsonReader;->nextName()Ljava/lang/String;

    .line 194
    .line 195
    .line 196
    move-result-object v8

    .line 197
    invoke-virtual {v8}, Ljava/lang/String;->hashCode()I

    .line 198
    .line 199
    .line 200
    move-result v10
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 201
    const v11, -0x54d081ca

    .line 202
    .line 203
    .line 204
    if-eq v10, v11, :cond_7

    .line 205
    .line 206
    const v11, 0x13af8bcb

    .line 207
    .line 208
    .line 209
    if-eq v10, v11, :cond_5

    .line 210
    .line 211
    const v11, 0x1c599aea    # 7.19995E-22f

    .line 212
    .line 213
    .line 214
    if-ne v10, v11, :cond_8

    .line 215
    .line 216
    const-string v10, "keyDatas"

    .line 217
    .line 218
    invoke-virtual {v8, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 219
    .line 220
    .line 221
    move-result v10

    .line 222
    if-eqz v10, :cond_8

    .line 223
    .line 224
    :try_start_4
    new-instance v8, Lwys;

    .line 225
    .line 226
    invoke-direct {v8, v1}, Lwym;-><init>(I)V

    .line 227
    .line 228
    .line 229
    invoke-virtual {v2}, Landroid/util/JsonReader;->beginArray()V

    .line 230
    .line 231
    .line 232
    :goto_5
    invoke-virtual {v2}, Landroid/util/JsonReader;->hasNext()Z

    .line 233
    .line 234
    .line 235
    move-result v10

    .line 236
    if-eqz v10, :cond_4

    .line 237
    .line 238
    invoke-virtual {v2}, Landroid/util/JsonReader;->beginObject()V

    .line 239
    .line 240
    .line 241
    const/4 v10, 0x0

    .line 242
    invoke-static {v2, v10}, Lpor;->b(Landroid/util/JsonReader;I)Lqey;

    .line 243
    .line 244
    .line 245
    move-result-object v10

    .line 246
    invoke-virtual {v2}, Landroid/util/JsonReader;->endObject()V

    .line 247
    .line 248
    .line 249
    invoke-virtual {v8, v10}, Lwys;->h(Ljava/lang/Object;)V

    .line 250
    .line 251
    .line 252
    goto :goto_5

    .line 253
    :cond_4
    invoke-virtual {v2}, Landroid/util/JsonReader;->endArray()V

    .line 254
    .line 255
    .line 256
    invoke-virtual {v8}, Lwys;->g()Lwyx;

    .line 257
    .line 258
    .line 259
    move-result-object v8

    .line 260
    invoke-virtual {v6, v8}, Lqea;->o(Ljava/util/List;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 261
    .line 262
    .line 263
    goto :goto_7

    .line 264
    :cond_5
    const-string v10, "popupLabels"

    .line 265
    .line 266
    invoke-virtual {v8, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 267
    .line 268
    .line 269
    move-result v10

    .line 270
    if-eqz v10, :cond_8

    .line 271
    .line 272
    :try_start_5
    new-instance v8, Ljava/util/ArrayList;

    .line 273
    .line 274
    invoke-direct {v8}, Ljava/util/ArrayList;-><init>()V

    .line 275
    .line 276
    .line 277
    invoke-virtual {v2}, Landroid/util/JsonReader;->beginArray()V

    .line 278
    .line 279
    .line 280
    :goto_6
    invoke-virtual {v2}, Landroid/util/JsonReader;->hasNext()Z

    .line 281
    .line 282
    .line 283
    move-result v10

    .line 284
    if-eqz v10, :cond_6

    .line 285
    .line 286
    invoke-static {v2}, Lpor;->c(Landroid/util/JsonReader;)Ljava/lang/String;

    .line 287
    .line 288
    .line 289
    move-result-object v10

    .line 290
    invoke-interface {v8, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 291
    .line 292
    .line 293
    goto :goto_6

    .line 294
    :cond_6
    invoke-virtual {v2}, Landroid/util/JsonReader;->endArray()V

    .line 295
    .line 296
    .line 297
    invoke-virtual {v6, v8}, Lqea;->s(Ljava/util/List;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 298
    .line 299
    .line 300
    goto :goto_7

    .line 301
    :cond_7
    const-string v10, "action"

    .line 302
    .line 303
    invoke-virtual {v8, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 304
    .line 305
    .line 306
    move-result v10

    .line 307
    if-eqz v10, :cond_8

    .line 308
    .line 309
    :try_start_6
    invoke-virtual {v2}, Landroid/util/JsonReader;->nextString()Ljava/lang/String;

    .line 310
    .line 311
    .line 312
    move-result-object v8

    .line 313
    invoke-static {v8}, Lqdz;->a(Ljava/lang/String;)Lqdz;

    .line 314
    .line 315
    .line 316
    move-result-object v8

    .line 317
    iput-object v8, v6, Lqea;->a:Lqdz;
    :try_end_6
    .catch Ljava/lang/IllegalArgumentException; {:try_start_6 .. :try_end_6} :catch_0
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 318
    .line 319
    goto :goto_7

    .line 320
    :cond_8
    :try_start_7
    sget-object v10, Lpor;->a:Lxhg;

    .line 321
    .line 322
    invoke-virtual {v10}, Lxgw;->c()Lxhu;

    .line 323
    .line 324
    .line 325
    move-result-object v10

    .line 326
    check-cast v10, Lxhd;

    .line 327
    .line 328
    const-string v11, "readActionDefObject"

    .line 329
    .line 330
    const/16 v12, 0xe8

    .line 331
    .line 332
    invoke-interface {v10, v5, v11, v12, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 333
    .line 334
    .line 335
    move-result-object v10

    .line 336
    check-cast v10, Lxhd;

    .line 337
    .line 338
    invoke-interface {v10, v4, v8}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 339
    .line 340
    .line 341
    invoke-virtual {v2}, Landroid/util/JsonReader;->skipValue()V

    .line 342
    .line 343
    .line 344
    :catch_0
    :goto_7
    goto/16 :goto_4

    .line 345
    .line 346
    :cond_9
    invoke-virtual {v2}, Landroid/util/JsonReader;->endObject()V

    .line 347
    .line 348
    .line 349
    invoke-virtual {v6}, Lqea;->b()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 350
    .line 351
    .line 352
    move-result-object v6

    .line 353
    if-eqz v6, :cond_a

    .line 354
    .line 355
    invoke-virtual {v3, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 356
    .line 357
    .line 358
    :cond_a
    goto/16 :goto_3

    .line 359
    .line 360
    :cond_b
    invoke-virtual {v2}, Landroid/util/JsonReader;->endArray()V

    .line 361
    .line 362
    .line 363
    invoke-virtual {v3}, Lwys;->g()Lwyx;

    .line 364
    .line 365
    .line 366
    move-result-object v3

    .line 367
    goto :goto_8

    .line 368
    :cond_c
    sget-object v10, Lpor;->a:Lxhg;

    .line 369
    .line 370
    invoke-virtual {v10}, Lxgw;->c()Lxhu;

    .line 371
    .line 372
    .line 373
    move-result-object v10

    .line 374
    check-cast v10, Lxhd;

    .line 375
    .line 376
    const/16 v11, 0x87

    .line 377
    .line 378
    invoke-interface {v10, v5, v8, v11, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 379
    .line 380
    .line 381
    move-result-object v8

    .line 382
    check-cast v8, Lxhd;

    .line 383
    .line 384
    const-string v9, "Unexpected field name: %s"

    .line 385
    .line 386
    invoke-interface {v8, v9, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 387
    .line 388
    .line 389
    invoke-virtual {v2}, Landroid/util/JsonReader;->skipValue()V

    .line 390
    .line 391
    .line 392
    :goto_8
    goto/16 :goto_2

    .line 393
    .line 394
    :cond_d
    invoke-virtual {v2}, Landroid/util/JsonReader;->endObject()V

    .line 395
    .line 396
    .line 397
    if-nez v3, :cond_e

    .line 398
    .line 399
    sget-object v3, Lpor;->a:Lxhg;

    .line 400
    .line 401
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 402
    .line 403
    .line 404
    move-result-object v3

    .line 405
    check-cast v3, Lxhd;

    .line 406
    .line 407
    const/16 v4, 0x8d

    .line 408
    .line 409
    invoke-interface {v3, v5, v8, v4, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 410
    .line 411
    .line 412
    move-result-object v3

    .line 413
    check-cast v3, Lxhd;

    .line 414
    .line 415
    const-string v4, "keyData and/or actionDefs is null"

    .line 416
    .line 417
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 418
    .line 419
    .line 420
    goto :goto_9

    .line 421
    :cond_e
    new-instance p0, Lppq;

    .line 422
    .line 423
    invoke-direct {p0, v3}, Lppq;-><init>(Ljava/util/List;)V

    .line 424
    .line 425
    .line 426
    :goto_9
    if-eqz p0, :cond_f

    .line 427
    .line 428
    invoke-virtual {v0, p0}, Lwys;->h(Ljava/lang/Object;)V

    .line 429
    .line 430
    .line 431
    :cond_f
    :goto_a
    goto/16 :goto_1

    .line 432
    .line 433
    :cond_10
    invoke-virtual {v2}, Landroid/util/JsonReader;->endObject()V

    .line 434
    .line 435
    .line 436
    goto/16 :goto_0

    .line 437
    .line 438
    :cond_11
    invoke-virtual {v2}, Landroid/util/JsonReader;->endArray()V

    .line 439
    .line 440
    .line 441
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 442
    .line 443
    .line 444
    move-result-object p0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 445
    :try_start_8
    invoke-virtual {v2}, Landroid/util/JsonReader;->close()V
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_1

    .line 446
    .line 447
    .line 448
    goto :goto_c

    .line 449
    :catchall_0
    move-exception v0

    .line 450
    move-object p0, v0

    .line 451
    :try_start_9
    invoke-virtual {v2}, Landroid/util/JsonReader;->close()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_1

    .line 452
    .line 453
    .line 454
    goto :goto_b

    .line 455
    :catchall_1
    move-exception v0

    .line 456
    :try_start_a
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 457
    .line 458
    .line 459
    :goto_b
    throw p0
    :try_end_a
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_1

    .line 460
    :catch_1
    move-exception v0

    .line 461
    move-object p0, v0

    .line 462
    move-object v8, p0

    .line 463
    sget-object p0, Lpor;->a:Lxhg;

    .line 464
    .line 465
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 466
    .line 467
    .line 468
    move-result-object v2

    .line 469
    const-string v5, "jsonStrToList"

    .line 470
    .line 471
    const/16 v6, 0x79

    .line 472
    .line 473
    const-string v3, "Error loading json string"

    .line 474
    .line 475
    const-string v4, "com/google/android/libraries/inputmethod/keyboard/impl/JsonUtils"

    .line 476
    .line 477
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 478
    .line 479
    .line 480
    sget-object p0, Lxed;->a:Lwyx;

    .line 481
    .line 482
    :goto_c
    return-object p0
.end method

.method private static b(Landroid/util/JsonReader;I)Lqey;
    .locals 8

    .line 1
    const/4 v0, 0x0

    .line 2
    move-object v1, v0

    .line 3
    :goto_0
    invoke-virtual {p0}, Landroid/util/JsonReader;->hasNext()Z

    .line 4
    .line 5
    .line 6
    move-result v2

    .line 7
    if-eqz v2, :cond_4

    .line 8
    .line 9
    invoke-virtual {p0}, Landroid/util/JsonReader;->nextName()Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    invoke-virtual {v2}, Ljava/lang/String;->hashCode()I

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    const v4, -0x785b32dd

    .line 18
    .line 19
    .line 20
    if-eq v3, v4, :cond_1

    .line 21
    .line 22
    const v4, -0x5514657d

    .line 23
    .line 24
    .line 25
    if-eq v3, v4, :cond_0

    .line 26
    .line 27
    const v4, -0x2160214d

    .line 28
    .line 29
    .line 30
    if-ne v3, v4, :cond_2

    .line 31
    .line 32
    const-string v3, "KeyData::data"

    .line 33
    .line 34
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    if-eqz v3, :cond_2

    .line 39
    .line 40
    invoke-static {p0}, Lpor;->c(Landroid/util/JsonReader;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    goto :goto_1

    .line 45
    :cond_0
    const-string v3, "KeyData::intention"

    .line 46
    .line 47
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    move-result v3

    .line 51
    if-eqz v3, :cond_2

    .line 52
    .line 53
    invoke-static {p0}, Lpor;->c(Landroid/util/JsonReader;)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object v2

    .line 57
    if-eqz v2, :cond_3

    .line 58
    .line 59
    const-string v3, "null"

    .line 60
    .line 61
    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    move-result v3

    .line 65
    if-nez v3, :cond_3

    .line 66
    .line 67
    :try_start_0
    const-class v0, Lqex;

    .line 68
    .line 69
    invoke-static {v0, v2}, Ljava/lang/Enum;->valueOf(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/Enum;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    check-cast v0, Lqex;
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 74
    .line 75
    goto :goto_1

    .line 76
    :catch_0
    sget-object v0, Lqex;->c:Lqex;

    .line 77
    .line 78
    goto :goto_1

    .line 79
    :cond_1
    const-string v3, "KeyData::keycode"

    .line 80
    .line 81
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 82
    .line 83
    .line 84
    move-result v3

    .line 85
    if-eqz v3, :cond_2

    .line 86
    .line 87
    invoke-virtual {p0}, Landroid/util/JsonReader;->nextInt()I

    .line 88
    .line 89
    .line 90
    move-result p1

    .line 91
    goto :goto_1

    .line 92
    :cond_2
    sget-object v3, Lpor;->a:Lxhg;

    .line 93
    .line 94
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 95
    .line 96
    .line 97
    move-result-object v3

    .line 98
    check-cast v3, Lxhd;

    .line 99
    .line 100
    const/16 v4, 0xbb

    .line 101
    .line 102
    const-string v5, "JsonUtils.java"

    .line 103
    .line 104
    const-string v6, "com/google/android/libraries/inputmethod/keyboard/impl/JsonUtils"

    .line 105
    .line 106
    const-string v7, "readKeyDataObjectImpl"

    .line 107
    .line 108
    invoke-interface {v3, v6, v7, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 109
    .line 110
    .line 111
    move-result-object v3

    .line 112
    check-cast v3, Lxhd;

    .line 113
    .line 114
    const-string v4, "Unexpected name: %s"

    .line 115
    .line 116
    invoke-interface {v3, v4, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 117
    .line 118
    .line 119
    invoke-virtual {p0}, Landroid/util/JsonReader;->skipValue()V

    .line 120
    .line 121
    .line 122
    :cond_3
    :goto_1
    goto :goto_0

    .line 123
    :cond_4
    new-instance p0, Lqey;

    .line 124
    .line 125
    const v2, 0x7fffffff

    .line 126
    .line 127
    .line 128
    invoke-direct {p0, p1, v0, v1, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 129
    .line 130
    .line 131
    return-object p0
.end method

.method private static c(Landroid/util/JsonReader;)Ljava/lang/String;
    .locals 7

    .line 1
    invoke-virtual {p0}, Landroid/util/JsonReader;->peek()Landroid/util/JsonToken;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lpoq;->a:[I

    .line 6
    .line 7
    invoke-virtual {v0}, Landroid/util/JsonToken;->ordinal()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    aget v1, v1, v2

    .line 12
    .line 13
    const/4 v2, 0x1

    .line 14
    if-eq v1, v2, :cond_1

    .line 15
    .line 16
    const/4 v2, 0x2

    .line 17
    const/4 v3, 0x0

    .line 18
    if-eq v1, v2, :cond_0

    .line 19
    .line 20
    sget-object v1, Lpor;->a:Lxhg;

    .line 21
    .line 22
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    check-cast v1, Lxhd;

    .line 27
    .line 28
    const/16 v2, 0x110

    .line 29
    .line 30
    const-string v4, "JsonUtils.java"

    .line 31
    .line 32
    const-string v5, "com/google/android/libraries/inputmethod/keyboard/impl/JsonUtils"

    .line 33
    .line 34
    const-string v6, "nextStringOrNull"

    .line 35
    .line 36
    invoke-interface {v1, v5, v6, v2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    check-cast v1, Lxhd;

    .line 41
    .line 42
    const-string v2, "Unsupported object type %s"

    .line 43
    .line 44
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {p0}, Landroid/util/JsonReader;->skipValue()V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    invoke-virtual {p0}, Landroid/util/JsonReader;->skipValue()V

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_1
    invoke-virtual {p0}, Landroid/util/JsonReader;->nextString()Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object v3

    .line 59
    :goto_0
    return-object v3
.end method
