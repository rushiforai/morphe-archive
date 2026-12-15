.class public final synthetic Lrpg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqnj;


# instance fields
.field public final synthetic a:Z


# direct methods
.method public synthetic constructor <init>(Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-boolean p1, p0, Lrpg;->a:Z

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lqnx;)Lqnk;
    .locals 34

    .line 1
    move-object/from16 v1, p1

    .line 2
    .line 3
    iget-object v0, v1, Lqnx;->e:Laawg;

    .line 4
    .line 5
    sget-object v2, Lrph;->a:Lrph;

    .line 6
    .line 7
    new-instance v2, Lorg/json/JSONObject;

    .line 8
    .line 9
    invoke-virtual {v0}, Laawg;->w()Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-direct {v2, v0}, Lorg/json/JSONObject;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    new-instance v3, Lrph;

    .line 17
    .line 18
    const-string v0, "next"

    .line 19
    .line 20
    const-string v4, ""

    .line 21
    .line 22
    invoke-virtual {v2, v0, v4}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v5

    .line 26
    const-string v0, "results"

    .line 27
    .line 28
    invoke-virtual {v2, v0}, Lorg/json/JSONObject;->getJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    new-instance v6, Lwys;

    .line 33
    .line 34
    const/4 v0, 0x4

    .line 35
    invoke-direct {v6, v0}, Lwym;-><init>(I)V

    .line 36
    .line 37
    .line 38
    const/4 v7, 0x0

    .line 39
    move v8, v7

    .line 40
    :goto_0
    invoke-virtual {v2}, Lorg/json/JSONArray;->length()I

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    if-ge v8, v0, :cond_15

    .line 45
    .line 46
    invoke-virtual {v2, v8}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    .line 47
    .line 48
    .line 49
    move-result-object v9

    .line 50
    const-string v0, "bg_color"

    .line 51
    .line 52
    invoke-virtual {v9, v0}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v12

    .line 56
    invoke-virtual {v12}, Ljava/lang/String;->isEmpty()Z

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    if-nez v0, :cond_0

    .line 61
    .line 62
    :try_start_0
    invoke-static {v12}, Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I

    .line 63
    .line 64
    .line 65
    move-result v0
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 66
    move-object/from16 v10, p0

    .line 67
    .line 68
    goto :goto_1

    .line 69
    :catch_0
    move-exception v0

    .line 70
    move-object/from16 v17, v0

    .line 71
    .line 72
    sget-object v0, Lrpx;->a:Lxhg;

    .line 73
    .line 74
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 75
    .line 76
    .line 77
    move-result-object v10

    .line 78
    const/16 v15, 0x85

    .line 79
    .line 80
    const-string v16, "TenorResult.java"

    .line 81
    .line 82
    const-string v11, "Can\'t parse background color: %s"

    .line 83
    .line 84
    const-string v13, "com/google/android/libraries/inputmethod/tenor/TenorResult"

    .line 85
    .line 86
    const-string v14, "parse"

    .line 87
    .line 88
    invoke-static/range {v10 .. v17}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 89
    .line 90
    .line 91
    :cond_0
    move-object/from16 v10, p0

    .line 92
    .line 93
    move v0, v7

    .line 94
    :goto_1
    iget-boolean v11, v10, Lrpg;->a:Z

    .line 95
    .line 96
    sget-object v12, Lxed;->a:Lwyx;

    .line 97
    .line 98
    if-eqz v11, :cond_2

    .line 99
    .line 100
    const-string v11, "tags"

    .line 101
    .line 102
    invoke-virtual {v9, v11}, Lorg/json/JSONObject;->optJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;

    .line 103
    .line 104
    .line 105
    move-result-object v11

    .line 106
    if-eqz v11, :cond_2

    .line 107
    .line 108
    invoke-virtual {v11}, Lorg/json/JSONArray;->length()I

    .line 109
    .line 110
    .line 111
    move-result v13

    .line 112
    const-string v14, "expectedSize"

    .line 113
    .line 114
    invoke-static {v13, v14}, Lwcs;->aY(ILjava/lang/String;)V

    .line 115
    .line 116
    .line 117
    new-instance v14, Lwys;

    .line 118
    .line 119
    invoke-direct {v14, v13}, Lwym;-><init>(I)V

    .line 120
    .line 121
    .line 122
    move v13, v7

    .line 123
    :goto_2
    invoke-virtual {v11}, Lorg/json/JSONArray;->length()I

    .line 124
    .line 125
    .line 126
    move-result v15

    .line 127
    if-ge v13, v15, :cond_1

    .line 128
    .line 129
    invoke-virtual {v11, v13}, Lorg/json/JSONArray;->getString(I)Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object v15

    .line 133
    invoke-virtual {v14, v15}, Lwys;->h(Ljava/lang/Object;)V

    .line 134
    .line 135
    .line 136
    add-int/lit8 v13, v13, 0x1

    .line 137
    .line 138
    goto :goto_2

    .line 139
    :cond_1
    invoke-virtual {v14}, Lwys;->g()Lwyx;

    .line 140
    .line 141
    .line 142
    move-result-object v11

    .line 143
    goto :goto_3

    .line 144
    :cond_2
    move-object v11, v12

    .line 145
    :goto_3
    new-instance v13, Lrpw;

    .line 146
    .line 147
    invoke-direct {v13}, Ljava/lang/Object;-><init>()V

    .line 148
    .line 149
    .line 150
    invoke-virtual {v13, v4}, Lrpw;->a(Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    invoke-virtual {v13, v12}, Lrpw;->b(Lwyx;)V

    .line 154
    .line 155
    .line 156
    const-string v12, "id"

    .line 157
    .line 158
    invoke-virtual {v9, v12}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 159
    .line 160
    .line 161
    move-result-object v12

    .line 162
    if-eqz v12, :cond_14

    .line 163
    .line 164
    iput-object v12, v13, Lrpw;->a:Ljava/lang/String;

    .line 165
    .line 166
    const-string v12, "content_description"

    .line 167
    .line 168
    invoke-virtual {v9, v12}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    .line 169
    .line 170
    .line 171
    move-result-object v12

    .line 172
    iput-object v12, v13, Lrpw;->b:Ljava/lang/String;

    .line 173
    .line 174
    const-string v12, "url"

    .line 175
    .line 176
    invoke-virtual {v9, v12}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 177
    .line 178
    .line 179
    move-result-object v14

    .line 180
    invoke-static {v14}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 181
    .line 182
    .line 183
    move-result-object v14

    .line 184
    if-eqz v14, :cond_13

    .line 185
    .line 186
    iput-object v14, v13, Lrpw;->c:Landroid/net/Uri;

    .line 187
    .line 188
    const-string v14, "media_formats"

    .line 189
    .line 190
    invoke-virtual {v9, v14}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    .line 191
    .line 192
    .line 193
    move-result v15

    .line 194
    if-eqz v15, :cond_3

    .line 195
    .line 196
    invoke-virtual {v9, v14}, Lorg/json/JSONObject;->getJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    .line 197
    .line 198
    .line 199
    move-result-object v14

    .line 200
    goto :goto_4

    .line 201
    :cond_3
    const-string v14, "media"

    .line 202
    .line 203
    invoke-virtual {v9, v14}, Lorg/json/JSONObject;->getJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;

    .line 204
    .line 205
    .line 206
    move-result-object v14

    .line 207
    invoke-virtual {v14, v7}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    .line 208
    .line 209
    .line 210
    move-result-object v14

    .line 211
    :goto_4
    new-instance v15, Ljava/util/EnumMap;

    .line 212
    .line 213
    const-class v7, Lrpk;

    .line 214
    .line 215
    invoke-direct {v15, v7}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 216
    .line 217
    .line 218
    invoke-static {}, Lrpk;->values()[Lrpk;

    .line 219
    .line 220
    .line 221
    move-result-object v7

    .line 222
    move-object/from16 v17, v2

    .line 223
    .line 224
    array-length v2, v7

    .line 225
    move-object/from16 v18, v4

    .line 226
    .line 227
    move-object/from16 v19, v7

    .line 228
    .line 229
    const/4 v4, 0x0

    .line 230
    :goto_5
    if-ge v4, v2, :cond_7

    .line 231
    .line 232
    aget-object v7, v19, v4

    .line 233
    .line 234
    move/from16 v21, v2

    .line 235
    .line 236
    iget-object v2, v7, Lrpk;->g:Ljava/lang/String;

    .line 237
    .line 238
    invoke-virtual {v14, v2}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    .line 239
    .line 240
    .line 241
    move-result-object v2

    .line 242
    move/from16 v22, v4

    .line 243
    .line 244
    if-nez v2, :cond_4

    .line 245
    .line 246
    move/from16 v23, v8

    .line 247
    .line 248
    move-object/from16 v24, v12

    .line 249
    .line 250
    move-object/from16 v16, v14

    .line 251
    .line 252
    const/4 v8, 0x0

    .line 253
    goto :goto_7

    .line 254
    :cond_4
    const-string v4, "dims"

    .line 255
    .line 256
    invoke-virtual {v2, v4}, Lorg/json/JSONObject;->getJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;

    .line 257
    .line 258
    .line 259
    move-result-object v4

    .line 260
    move/from16 v23, v8

    .line 261
    .line 262
    const-string v8, "preview"

    .line 263
    .line 264
    invoke-virtual {v2, v8}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    .line 265
    .line 266
    .line 267
    move-result-object v8

    .line 268
    move-object/from16 v20, v8

    .line 269
    .line 270
    new-instance v8, Lrpi;

    .line 271
    .line 272
    invoke-static/range {v20 .. v20}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 273
    .line 274
    .line 275
    move-result v24

    .line 276
    if-eqz v24, :cond_5

    .line 277
    .line 278
    sget-object v20, Landroid/net/Uri;->EMPTY:Landroid/net/Uri;

    .line 279
    .line 280
    goto :goto_6

    .line 281
    :cond_5
    invoke-static/range {v20 .. v20}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 282
    .line 283
    .line 284
    move-result-object v20

    .line 285
    :goto_6
    move-object/from16 v10, v20

    .line 286
    .line 287
    invoke-virtual {v2, v12}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 288
    .line 289
    .line 290
    move-result-object v2

    .line 291
    invoke-static {v2}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 292
    .line 293
    .line 294
    move-result-object v2

    .line 295
    move-object/from16 v24, v12

    .line 296
    .line 297
    move-object/from16 v16, v14

    .line 298
    .line 299
    const/4 v12, 0x0

    .line 300
    invoke-virtual {v4, v12}, Lorg/json/JSONArray;->getInt(I)I

    .line 301
    .line 302
    .line 303
    move-result v14

    .line 304
    const/4 v12, 0x1

    .line 305
    invoke-virtual {v4, v12}, Lorg/json/JSONArray;->getInt(I)I

    .line 306
    .line 307
    .line 308
    move-result v4

    .line 309
    invoke-direct {v8, v10, v2, v14, v4}, Lrpi;-><init>(Landroid/net/Uri;Landroid/net/Uri;II)V

    .line 310
    .line 311
    .line 312
    :goto_7
    if-eqz v8, :cond_6

    .line 313
    .line 314
    invoke-virtual {v15, v7, v8}, Ljava/util/EnumMap;->put(Ljava/lang/Enum;Ljava/lang/Object;)Ljava/lang/Object;

    .line 315
    .line 316
    .line 317
    :cond_6
    add-int/lit8 v4, v22, 0x1

    .line 318
    .line 319
    move-object/from16 v14, v16

    .line 320
    .line 321
    move/from16 v2, v21

    .line 322
    .line 323
    move/from16 v8, v23

    .line 324
    .line 325
    move-object/from16 v12, v24

    .line 326
    .line 327
    goto :goto_5

    .line 328
    :cond_7
    move/from16 v23, v8

    .line 329
    .line 330
    new-instance v2, Lrpj;

    .line 331
    .line 332
    invoke-static {v15}, Lwcs;->T(Ljava/util/Map;)Lwze;

    .line 333
    .line 334
    .line 335
    move-result-object v4

    .line 336
    invoke-direct {v2, v4}, Lrpj;-><init>(Lwze;)V

    .line 337
    .line 338
    .line 339
    iput-object v2, v13, Lrpw;->d:Lrpj;

    .line 340
    .line 341
    iput v0, v13, Lrpw;->e:I

    .line 342
    .line 343
    const/4 v12, 0x1

    .line 344
    iput-byte v12, v13, Lrpw;->i:B

    .line 345
    .line 346
    const-string v0, "flags"

    .line 347
    .line 348
    invoke-virtual {v9, v0}, Lorg/json/JSONObject;->optJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;

    .line 349
    .line 350
    .line 351
    move-result-object v0

    .line 352
    if-nez v0, :cond_8

    .line 353
    .line 354
    sget-object v0, Lxej;->a:Lxej;

    .line 355
    .line 356
    goto :goto_9

    .line 357
    :cond_8
    new-instance v2, Lxad;

    .line 358
    .line 359
    invoke-direct {v2}, Lxad;-><init>()V

    .line 360
    .line 361
    .line 362
    const/4 v4, 0x0

    .line 363
    :goto_8
    invoke-virtual {v0}, Lorg/json/JSONArray;->length()I

    .line 364
    .line 365
    .line 366
    move-result v7

    .line 367
    if-ge v4, v7, :cond_9

    .line 368
    .line 369
    invoke-virtual {v0, v4}, Lorg/json/JSONArray;->getString(I)Ljava/lang/String;

    .line 370
    .line 371
    .line 372
    move-result-object v7

    .line 373
    invoke-virtual {v2, v7}, Lxad;->h(Ljava/lang/Object;)V

    .line 374
    .line 375
    .line 376
    add-int/lit8 v4, v4, 0x1

    .line 377
    .line 378
    goto :goto_8

    .line 379
    :cond_9
    invoke-virtual {v2}, Lxad;->g()Lxaf;

    .line 380
    .line 381
    .line 382
    move-result-object v0

    .line 383
    :goto_9
    const-string v2, "static"

    .line 384
    .line 385
    invoke-virtual {v0, v2}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 386
    .line 387
    .line 388
    move-result v2

    .line 389
    const-string v4, "sticker"

    .line 390
    .line 391
    invoke-virtual {v0, v4}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 392
    .line 393
    .line 394
    move-result v0

    .line 395
    new-instance v4, Lrpy;

    .line 396
    .line 397
    invoke-direct {v4, v2, v0}, Lrpy;-><init>(ZZ)V

    .line 398
    .line 399
    .line 400
    iput-object v4, v13, Lrpw;->f:Lrpy;

    .line 401
    .line 402
    const-string v0, "result_token"

    .line 403
    .line 404
    invoke-virtual {v9, v0}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    .line 405
    .line 406
    .line 407
    move-result-object v0

    .line 408
    invoke-virtual {v13, v0}, Lrpw;->a(Ljava/lang/String;)V

    .line 409
    .line 410
    .line 411
    invoke-virtual {v13, v11}, Lrpw;->b(Lwyx;)V

    .line 412
    .line 413
    .line 414
    iget-object v0, v13, Lrpw;->b:Ljava/lang/String;

    .line 415
    .line 416
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 417
    .line 418
    .line 419
    move-result v0

    .line 420
    if-eqz v0, :cond_a

    .line 421
    .line 422
    const/4 v0, 0x0

    .line 423
    iput-object v0, v13, Lrpw;->b:Ljava/lang/String;

    .line 424
    .line 425
    :cond_a
    iget-byte v0, v13, Lrpw;->i:B

    .line 426
    .line 427
    const/4 v12, 0x1

    .line 428
    if-ne v0, v12, :cond_b

    .line 429
    .line 430
    iget-object v0, v13, Lrpw;->a:Ljava/lang/String;

    .line 431
    .line 432
    if-eqz v0, :cond_b

    .line 433
    .line 434
    iget-object v2, v13, Lrpw;->c:Landroid/net/Uri;

    .line 435
    .line 436
    if-eqz v2, :cond_b

    .line 437
    .line 438
    iget-object v4, v13, Lrpw;->d:Lrpj;

    .line 439
    .line 440
    if-eqz v4, :cond_b

    .line 441
    .line 442
    iget-object v7, v13, Lrpw;->f:Lrpy;

    .line 443
    .line 444
    if-eqz v7, :cond_b

    .line 445
    .line 446
    iget-object v8, v13, Lrpw;->g:Ljava/lang/String;

    .line 447
    .line 448
    if-eqz v8, :cond_b

    .line 449
    .line 450
    iget-object v9, v13, Lrpw;->h:Lwyx;

    .line 451
    .line 452
    if-eqz v9, :cond_b

    .line 453
    .line 454
    new-instance v25, Lrpx;

    .line 455
    .line 456
    iget-object v10, v13, Lrpw;->b:Ljava/lang/String;

    .line 457
    .line 458
    iget v11, v13, Lrpw;->e:I

    .line 459
    .line 460
    move-object/from16 v26, v0

    .line 461
    .line 462
    move-object/from16 v28, v2

    .line 463
    .line 464
    move-object/from16 v29, v4

    .line 465
    .line 466
    move-object/from16 v31, v7

    .line 467
    .line 468
    move-object/from16 v32, v8

    .line 469
    .line 470
    move-object/from16 v33, v9

    .line 471
    .line 472
    move-object/from16 v27, v10

    .line 473
    .line 474
    move/from16 v30, v11

    .line 475
    .line 476
    invoke-direct/range {v25 .. v33}, Lrpx;-><init>(Ljava/lang/String;Ljava/lang/String;Landroid/net/Uri;Lrpj;ILrpy;Ljava/lang/String;Lwyx;)V

    .line 477
    .line 478
    .line 479
    move-object/from16 v0, v25

    .line 480
    .line 481
    invoke-virtual {v6, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 482
    .line 483
    .line 484
    add-int/lit8 v8, v23, 0x1

    .line 485
    .line 486
    move-object/from16 v2, v17

    .line 487
    .line 488
    move-object/from16 v4, v18

    .line 489
    .line 490
    const/4 v7, 0x0

    .line 491
    goto/16 :goto_0

    .line 492
    .line 493
    :cond_b
    new-instance v0, Ljava/lang/StringBuilder;

    .line 494
    .line 495
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 496
    .line 497
    .line 498
    iget-object v1, v13, Lrpw;->a:Ljava/lang/String;

    .line 499
    .line 500
    if-nez v1, :cond_c

    .line 501
    .line 502
    const-string v1, " id"

    .line 503
    .line 504
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 505
    .line 506
    .line 507
    :cond_c
    iget-object v1, v13, Lrpw;->c:Landroid/net/Uri;

    .line 508
    .line 509
    if-nez v1, :cond_d

    .line 510
    .line 511
    const-string v1, " url"

    .line 512
    .line 513
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 514
    .line 515
    .line 516
    :cond_d
    iget-object v1, v13, Lrpw;->d:Lrpj;

    .line 517
    .line 518
    if-nez v1, :cond_e

    .line 519
    .line 520
    const-string v1, " mediaCollection"

    .line 521
    .line 522
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 523
    .line 524
    .line 525
    :cond_e
    iget-byte v1, v13, Lrpw;->i:B

    .line 526
    .line 527
    if-nez v1, :cond_f

    .line 528
    .line 529
    const-string v1, " backgroundColor"

    .line 530
    .line 531
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 532
    .line 533
    .line 534
    :cond_f
    iget-object v1, v13, Lrpw;->f:Lrpy;

    .line 535
    .line 536
    if-nez v1, :cond_10

    .line 537
    .line 538
    const-string v1, " flags"

    .line 539
    .line 540
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 541
    .line 542
    .line 543
    :cond_10
    iget-object v1, v13, Lrpw;->g:Ljava/lang/String;

    .line 544
    .line 545
    if-nez v1, :cond_11

    .line 546
    .line 547
    const-string v1, " resultToken"

    .line 548
    .line 549
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 550
    .line 551
    .line 552
    :cond_11
    iget-object v1, v13, Lrpw;->h:Lwyx;

    .line 553
    .line 554
    if-nez v1, :cond_12

    .line 555
    .line 556
    const-string v1, " tags"

    .line 557
    .line 558
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 559
    .line 560
    .line 561
    :cond_12
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 562
    .line 563
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 564
    .line 565
    .line 566
    move-result-object v0

    .line 567
    const-string v2, "Missing required properties:"

    .line 568
    .line 569
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 570
    .line 571
    .line 572
    move-result-object v0

    .line 573
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 574
    .line 575
    .line 576
    throw v1

    .line 577
    :cond_13
    new-instance v0, Ljava/lang/NullPointerException;

    .line 578
    .line 579
    const-string v1, "Null url"

    .line 580
    .line 581
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 582
    .line 583
    .line 584
    throw v0

    .line 585
    :cond_14
    new-instance v0, Ljava/lang/NullPointerException;

    .line 586
    .line 587
    const-string v1, "Null id"

    .line 588
    .line 589
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 590
    .line 591
    .line 592
    throw v0

    .line 593
    :cond_15
    invoke-virtual {v6}, Lwys;->g()Lwyx;

    .line 594
    .line 595
    .line 596
    move-result-object v0

    .line 597
    invoke-direct {v3, v5, v0, v1}, Lrph;-><init>(Ljava/lang/String;Lwyx;Lqnx;)V

    .line 598
    .line 599
    .line 600
    return-object v3
.end method
