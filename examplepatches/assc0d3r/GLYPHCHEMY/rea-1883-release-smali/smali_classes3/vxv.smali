.class public final Lvxv;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method static a(Landroid/graphics/Outline;Landroid/graphics/Path;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Landroid/graphics/Outline;->setConvexPath(Landroid/graphics/Path;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static b(Landroid/content/Context;I)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x1

    .line 6
    invoke-virtual {v0, p1, v1}, Landroid/content/res/Resources$Theme;->applyStyle(IZ)V

    .line 7
    .line 8
    .line 9
    instance-of v0, p0, Landroid/app/Activity;

    .line 10
    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    check-cast p0, Landroid/app/Activity;

    .line 14
    .line 15
    invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    const/4 v0, 0x0

    .line 20
    if-eqz p0, :cond_0

    .line 21
    .line 22
    invoke-virtual {p0}, Landroid/view/Window;->peekDecorView()Landroid/view/View;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    if-eqz p0, :cond_0

    .line 27
    .line 28
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    if-eqz p0, :cond_0

    .line 33
    .line 34
    invoke-virtual {p0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    :cond_0
    if-eqz v0, :cond_1

    .line 39
    .line 40
    invoke-virtual {v0, p1, v1}, Landroid/content/res/Resources$Theme;->applyStyle(IZ)V

    .line 41
    .line 42
    .line 43
    :cond_1
    return-void
.end method

.method public static c(Landroid/content/Context;Ljava/util/Map;)Z
    .locals 13

    .line 1
    const-string v0, "ColorResLoaderCreator"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, 0x0

    .line 6
    :try_start_0
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 7
    .line 8
    .line 9
    move-result-object v4

    .line 10
    invoke-interface {v4}, Ljava/util/Set;->isEmpty()Z

    .line 11
    .line 12
    .line 13
    move-result v4

    .line 14
    if-nez v4, :cond_10

    .line 15
    .line 16
    new-instance v4, Laekn;

    .line 17
    .line 18
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v5

    .line 22
    const/16 v6, 0x7f

    .line 23
    .line 24
    invoke-direct {v4, v6, v5}, Laekn;-><init>(ILjava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    new-instance v5, Ljava/util/HashMap;

    .line 28
    .line 29
    invoke-direct {v5}, Ljava/util/HashMap;-><init>()V

    .line 30
    .line 31
    .line 32
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    move-object v7, v1

    .line 41
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 42
    .line 43
    .line 44
    move-result v8

    .line 45
    if-eqz v8, :cond_4

    .line 46
    .line 47
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v7

    .line 51
    check-cast v7, Ljava/util/Map$Entry;

    .line 52
    .line 53
    new-instance v8, Lvxa;

    .line 54
    .line 55
    invoke-interface {v7}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v9

    .line 59
    check-cast v9, Ljava/lang/Integer;

    .line 60
    .line 61
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 62
    .line 63
    .line 64
    move-result v9

    .line 65
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 66
    .line 67
    .line 68
    move-result-object v10

    .line 69
    invoke-interface {v7}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v11

    .line 73
    check-cast v11, Ljava/lang/Integer;

    .line 74
    .line 75
    invoke-virtual {v11}, Ljava/lang/Integer;->intValue()I

    .line 76
    .line 77
    .line 78
    move-result v11

    .line 79
    invoke-virtual {v10, v11}, Landroid/content/res/Resources;->getResourceEntryName(I)Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object v10

    .line 83
    invoke-interface {v7}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v11

    .line 87
    check-cast v11, Ljava/lang/Integer;

    .line 88
    .line 89
    invoke-virtual {v11}, Ljava/lang/Integer;->intValue()I

    .line 90
    .line 91
    .line 92
    move-result v11

    .line 93
    invoke-direct {v8, v9, v10, v11}, Lvxa;-><init>(ILjava/lang/String;I)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 97
    .line 98
    .line 99
    move-result-object v9

    .line 100
    invoke-interface {v7}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v7

    .line 104
    check-cast v7, Ljava/lang/Integer;

    .line 105
    .line 106
    invoke-virtual {v7}, Ljava/lang/Integer;->intValue()I

    .line 107
    .line 108
    .line 109
    move-result v7

    .line 110
    invoke-virtual {v9, v7}, Landroid/content/res/Resources;->getResourceTypeName(I)Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    move-result-object v7

    .line 114
    const-string v9, "color"

    .line 115
    .line 116
    invoke-virtual {v7, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 117
    .line 118
    .line 119
    move-result v7

    .line 120
    if-eqz v7, :cond_3

    .line 121
    .line 122
    iget-byte v7, v8, Lvxa;->a:B

    .line 123
    .line 124
    if-ne v7, v2, :cond_0

    .line 125
    .line 126
    sget-object v7, Lvxg;->c:Laekn;

    .line 127
    .line 128
    goto :goto_1

    .line 129
    :cond_0
    if-ne v7, v6, :cond_2

    .line 130
    .line 131
    move-object v7, v4

    .line 132
    :goto_1
    invoke-interface {v5, v7}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 133
    .line 134
    .line 135
    move-result v9

    .line 136
    if-nez v9, :cond_1

    .line 137
    .line 138
    new-instance v9, Ljava/util/ArrayList;

    .line 139
    .line 140
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    .line 141
    .line 142
    .line 143
    invoke-interface {v5, v7, v9}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    :cond_1
    invoke-interface {v5, v7}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    move-result-object v7

    .line 150
    check-cast v7, Ljava/util/List;

    .line 151
    .line 152
    invoke-interface {v7, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 153
    .line 154
    .line 155
    move-object v7, v8

    .line 156
    goto :goto_0

    .line 157
    :cond_2
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 158
    .line 159
    iget-byte v4, v8, Lvxa;->a:B

    .line 160
    .line 161
    new-instance v5, Ljava/lang/StringBuilder;

    .line 162
    .line 163
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 164
    .line 165
    .line 166
    const-string v6, "Not supported with unknown package id: "

    .line 167
    .line 168
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 169
    .line 170
    .line 171
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 172
    .line 173
    .line 174
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 175
    .line 176
    .line 177
    move-result-object v4

    .line 178
    invoke-direct {p1, v4}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    throw p1

    .line 182
    :cond_3
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 183
    .line 184
    iget-object v4, v8, Lvxa;->d:Ljava/lang/String;

    .line 185
    .line 186
    iget-byte v5, v8, Lvxa;->b:B

    .line 187
    .line 188
    and-int/lit16 v5, v5, 0xff

    .line 189
    .line 190
    invoke-static {v5}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 191
    .line 192
    .line 193
    move-result-object v5

    .line 194
    new-instance v6, Ljava/lang/StringBuilder;

    .line 195
    .line 196
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 197
    .line 198
    .line 199
    const-string v7, "Non color resource found: name="

    .line 200
    .line 201
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 202
    .line 203
    .line 204
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 205
    .line 206
    .line 207
    const-string v4, ", typeId="

    .line 208
    .line 209
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 210
    .line 211
    .line 212
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 213
    .line 214
    .line 215
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 216
    .line 217
    .line 218
    move-result-object v4

    .line 219
    invoke-direct {p1, v4}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 220
    .line 221
    .line 222
    throw p1

    .line 223
    :cond_4
    iget-byte p1, v7, Lvxa;->b:B

    .line 224
    .line 225
    sput-byte p1, Lvxg;->a:B

    .line 226
    .line 227
    if-eqz p1, :cond_f

    .line 228
    .line 229
    new-instance p1, Ljava/io/ByteArrayOutputStream;

    .line 230
    .line 231
    invoke-direct {p1}, Ljava/io/ByteArrayOutputStream;-><init>()V

    .line 232
    .line 233
    .line 234
    new-instance v4, Lvxf;

    .line 235
    .line 236
    invoke-direct {v4, v5}, Lvxf;-><init>(Ljava/util/Map;)V

    .line 237
    .line 238
    .line 239
    iget-object v5, v4, Lvxf;->b:Ljava/lang/Object;

    .line 240
    .line 241
    check-cast v5, Lvxb;

    .line 242
    .line 243
    invoke-virtual {v5, p1}, Lvxb;->a(Ljava/io/ByteArrayOutputStream;)V

    .line 244
    .line 245
    .line 246
    iget v5, v4, Lvxf;->a:I

    .line 247
    .line 248
    invoke-static {v5}, Lvxg;->c(I)[B

    .line 249
    .line 250
    .line 251
    move-result-object v5

    .line 252
    invoke-virtual {p1, v5}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 253
    .line 254
    .line 255
    iget-object v5, v4, Lvxf;->c:Ljava/lang/Object;

    .line 256
    .line 257
    check-cast v5, Lvxd;

    .line 258
    .line 259
    invoke-virtual {v5, p1}, Lvxd;->a(Ljava/io/ByteArrayOutputStream;)V

    .line 260
    .line 261
    .line 262
    iget-object v4, v4, Lvxf;->d:Ljava/lang/Object;

    .line 263
    .line 264
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 265
    .line 266
    .line 267
    move-result-object v4

    .line 268
    :goto_2
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 269
    .line 270
    .line 271
    move-result v5

    .line 272
    if-eqz v5, :cond_a

    .line 273
    .line 274
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 275
    .line 276
    .line 277
    move-result-object v5

    .line 278
    check-cast v5, Laalr;

    .line 279
    .line 280
    iget-object v6, v5, Laalr;->d:Ljava/lang/Object;

    .line 281
    .line 282
    check-cast v6, Lvxb;

    .line 283
    .line 284
    invoke-virtual {v6, p1}, Lvxb;->a(Ljava/io/ByteArrayOutputStream;)V

    .line 285
    .line 286
    .line 287
    iget-object v6, v5, Laalr;->a:Ljava/lang/Object;

    .line 288
    .line 289
    move-object v7, v6

    .line 290
    check-cast v7, Laekn;

    .line 291
    .line 292
    iget v7, v7, Laekn;->a:I

    .line 293
    .line 294
    invoke-static {v7}, Lvxg;->c(I)[B

    .line 295
    .line 296
    .line 297
    move-result-object v7

    .line 298
    invoke-virtual {p1, v7}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 299
    .line 300
    .line 301
    check-cast v6, Laekn;

    .line 302
    .line 303
    iget-object v6, v6, Laekn;->b:Ljava/lang/Object;

    .line 304
    .line 305
    check-cast v6, Ljava/lang/String;

    .line 306
    .line 307
    invoke-virtual {v6}, Ljava/lang/String;->toCharArray()[C

    .line 308
    .line 309
    .line 310
    move-result-object v6

    .line 311
    move v7, v3

    .line 312
    :goto_3
    const/16 v8, 0x80

    .line 313
    .line 314
    if-ge v7, v8, :cond_6

    .line 315
    .line 316
    array-length v8, v6

    .line 317
    if-ge v7, v8, :cond_5

    .line 318
    .line 319
    aget-char v8, v6, v7

    .line 320
    .line 321
    invoke-static {v8}, Lvxg;->a(C)[B

    .line 322
    .line 323
    .line 324
    move-result-object v8

    .line 325
    invoke-virtual {p1, v8}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 326
    .line 327
    .line 328
    goto :goto_4

    .line 329
    :cond_5
    invoke-static {v3}, Lvxg;->a(C)[B

    .line 330
    .line 331
    .line 332
    move-result-object v8

    .line 333
    invoke-virtual {p1, v8}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 334
    .line 335
    .line 336
    :goto_4
    add-int/lit8 v7, v7, 0x1

    .line 337
    .line 338
    goto :goto_3

    .line 339
    :cond_6
    const/16 v6, 0x120

    .line 340
    .line 341
    invoke-static {v6}, Lvxg;->c(I)[B

    .line 342
    .line 343
    .line 344
    move-result-object v7

    .line 345
    invoke-virtual {p1, v7}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 346
    .line 347
    .line 348
    invoke-static {v3}, Lvxg;->c(I)[B

    .line 349
    .line 350
    .line 351
    move-result-object v7

    .line 352
    invoke-virtual {p1, v7}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 353
    .line 354
    .line 355
    iget-object v7, v5, Laalr;->c:Ljava/lang/Object;

    .line 356
    .line 357
    move-object v8, v7

    .line 358
    check-cast v8, Lvxd;

    .line 359
    .line 360
    iget v8, v8, Lvxd;->a:I

    .line 361
    .line 362
    add-int/2addr v8, v6

    .line 363
    invoke-static {v8}, Lvxg;->c(I)[B

    .line 364
    .line 365
    .line 366
    move-result-object v6

    .line 367
    invoke-virtual {p1, v6}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 368
    .line 369
    .line 370
    invoke-static {v3}, Lvxg;->c(I)[B

    .line 371
    .line 372
    .line 373
    move-result-object v6

    .line 374
    invoke-virtual {p1, v6}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 375
    .line 376
    .line 377
    invoke-static {v3}, Lvxg;->c(I)[B

    .line 378
    .line 379
    .line 380
    move-result-object v6

    .line 381
    invoke-virtual {p1, v6}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 382
    .line 383
    .line 384
    check-cast v7, Lvxd;

    .line 385
    .line 386
    invoke-virtual {v7, p1}, Lvxd;->a(Ljava/io/ByteArrayOutputStream;)V

    .line 387
    .line 388
    .line 389
    iget-object v6, v5, Laalr;->e:Ljava/lang/Object;

    .line 390
    .line 391
    check-cast v6, Lvxd;

    .line 392
    .line 393
    invoke-virtual {v6, p1}, Lvxd;->a(Ljava/io/ByteArrayOutputStream;)V

    .line 394
    .line 395
    .line 396
    iget-object v5, v5, Laalr;->b:Ljava/lang/Object;

    .line 397
    .line 398
    move-object v6, v5

    .line 399
    check-cast v6, Lvxf;

    .line 400
    .line 401
    iget-object v6, v6, Lvxf;->b:Ljava/lang/Object;

    .line 402
    .line 403
    check-cast v6, Lvxb;

    .line 404
    .line 405
    invoke-virtual {v6, p1}, Lvxb;->a(Ljava/io/ByteArrayOutputStream;)V

    .line 406
    .line 407
    .line 408
    const/4 v6, 0x4

    .line 409
    new-array v7, v6, [B

    .line 410
    .line 411
    sget-byte v8, Lvxg;->a:B

    .line 412
    .line 413
    aput-byte v8, v7, v3

    .line 414
    .line 415
    aput-byte v3, v7, v2

    .line 416
    .line 417
    const/4 v8, 0x2

    .line 418
    aput-byte v3, v7, v8

    .line 419
    .line 420
    const/4 v9, 0x3

    .line 421
    aput-byte v3, v7, v9

    .line 422
    .line 423
    invoke-virtual {p1, v7}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 424
    .line 425
    .line 426
    move-object v7, v5

    .line 427
    check-cast v7, Lvxf;

    .line 428
    .line 429
    iget v7, v7, Lvxf;->a:I

    .line 430
    .line 431
    invoke-static {v7}, Lvxg;->c(I)[B

    .line 432
    .line 433
    .line 434
    move-result-object v7

    .line 435
    invoke-virtual {p1, v7}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 436
    .line 437
    .line 438
    move-object v7, v5

    .line 439
    check-cast v7, Lvxf;

    .line 440
    .line 441
    iget-object v7, v7, Lvxf;->c:Ljava/lang/Object;

    .line 442
    .line 443
    move-object v10, v7

    .line 444
    check-cast v10, [I

    .line 445
    .line 446
    array-length v10, v10

    .line 447
    move v11, v3

    .line 448
    :goto_5
    if-ge v11, v10, :cond_7

    .line 449
    .line 450
    move-object v12, v7

    .line 451
    check-cast v12, [I

    .line 452
    .line 453
    aget v12, v12, v11

    .line 454
    .line 455
    invoke-static {v12}, Lvxg;->c(I)[B

    .line 456
    .line 457
    .line 458
    move-result-object v12

    .line 459
    invoke-virtual {p1, v12}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 460
    .line 461
    .line 462
    add-int/lit8 v11, v11, 0x1

    .line 463
    .line 464
    goto :goto_5

    .line 465
    :cond_7
    check-cast v5, Lvxf;

    .line 466
    .line 467
    iget-object v5, v5, Lvxf;->d:Ljava/lang/Object;

    .line 468
    .line 469
    move-object v7, v5

    .line 470
    check-cast v7, Lvxe;

    .line 471
    .line 472
    iget-object v7, v7, Lvxe;->b:Ljava/lang/Object;

    .line 473
    .line 474
    check-cast v7, Lvxb;

    .line 475
    .line 476
    invoke-virtual {v7, p1}, Lvxb;->a(Ljava/io/ByteArrayOutputStream;)V

    .line 477
    .line 478
    .line 479
    new-array v6, v6, [B

    .line 480
    .line 481
    sget-byte v7, Lvxg;->a:B

    .line 482
    .line 483
    aput-byte v7, v6, v3

    .line 484
    .line 485
    aput-byte v3, v6, v2

    .line 486
    .line 487
    aput-byte v3, v6, v8

    .line 488
    .line 489
    aput-byte v3, v6, v9

    .line 490
    .line 491
    invoke-virtual {p1, v6}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 492
    .line 493
    .line 494
    move-object v6, v5

    .line 495
    check-cast v6, Lvxe;

    .line 496
    .line 497
    iget v6, v6, Lvxe;->a:I

    .line 498
    .line 499
    invoke-static {v6}, Lvxg;->c(I)[B

    .line 500
    .line 501
    .line 502
    move-result-object v6

    .line 503
    invoke-virtual {p1, v6}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 504
    .line 505
    .line 506
    move-object v6, v5

    .line 507
    check-cast v6, Lvxe;

    .line 508
    .line 509
    invoke-virtual {v6}, Lvxe;->b()I

    .line 510
    .line 511
    .line 512
    move-result v6

    .line 513
    add-int/lit8 v6, v6, 0x54

    .line 514
    .line 515
    invoke-static {v6}, Lvxg;->c(I)[B

    .line 516
    .line 517
    .line 518
    move-result-object v6

    .line 519
    invoke-virtual {p1, v6}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 520
    .line 521
    .line 522
    move-object v6, v5

    .line 523
    check-cast v6, Lvxe;

    .line 524
    .line 525
    iget-object v6, v6, Lvxe;->c:Ljava/lang/Object;

    .line 526
    .line 527
    check-cast v6, [B

    .line 528
    .line 529
    invoke-virtual {p1, v6}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 530
    .line 531
    .line 532
    move-object v6, v5

    .line 533
    check-cast v6, Lvxe;

    .line 534
    .line 535
    iget-object v6, v6, Lvxe;->d:Ljava/lang/Object;

    .line 536
    .line 537
    move-object v7, v6

    .line 538
    check-cast v7, [I

    .line 539
    .line 540
    array-length v7, v7

    .line 541
    move v9, v3

    .line 542
    :goto_6
    if-ge v9, v7, :cond_8

    .line 543
    .line 544
    move-object v10, v6

    .line 545
    check-cast v10, [I

    .line 546
    .line 547
    aget v10, v10, v9

    .line 548
    .line 549
    invoke-static {v10}, Lvxg;->c(I)[B

    .line 550
    .line 551
    .line 552
    move-result-object v10

    .line 553
    invoke-virtual {p1, v10}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 554
    .line 555
    .line 556
    add-int/lit8 v9, v9, 0x1

    .line 557
    .line 558
    goto :goto_6

    .line 559
    :cond_8
    check-cast v5, Lvxe;

    .line 560
    .line 561
    iget-object v5, v5, Lvxe;->e:Ljava/lang/Object;

    .line 562
    .line 563
    move-object v6, v5

    .line 564
    check-cast v6, [Lvxc;

    .line 565
    .line 566
    array-length v6, v6

    .line 567
    move v7, v3

    .line 568
    :goto_7
    if-ge v7, v6, :cond_9

    .line 569
    .line 570
    move-object v9, v5

    .line 571
    check-cast v9, [Lvxc;

    .line 572
    .line 573
    aget-object v9, v9, v7

    .line 574
    .line 575
    const/16 v10, 0x8

    .line 576
    .line 577
    invoke-static {v10}, Lvxg;->d(S)[B

    .line 578
    .line 579
    .line 580
    move-result-object v11

    .line 581
    invoke-virtual {p1, v11}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 582
    .line 583
    .line 584
    invoke-static {v8}, Lvxg;->d(S)[B

    .line 585
    .line 586
    .line 587
    move-result-object v11

    .line 588
    invoke-virtual {p1, v11}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 589
    .line 590
    .line 591
    iget v11, v9, Lvxc;->a:I

    .line 592
    .line 593
    invoke-static {v11}, Lvxg;->c(I)[B

    .line 594
    .line 595
    .line 596
    move-result-object v11

    .line 597
    invoke-virtual {p1, v11}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 598
    .line 599
    .line 600
    invoke-static {v10}, Lvxg;->d(S)[B

    .line 601
    .line 602
    .line 603
    move-result-object v10

    .line 604
    invoke-virtual {p1, v10}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 605
    .line 606
    .line 607
    new-array v10, v8, [B

    .line 608
    .line 609
    fill-array-data v10, :array_0

    .line 610
    .line 611
    .line 612
    invoke-virtual {p1, v10}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 613
    .line 614
    .line 615
    iget v9, v9, Lvxc;->b:I

    .line 616
    .line 617
    invoke-static {v9}, Lvxg;->c(I)[B

    .line 618
    .line 619
    .line 620
    move-result-object v9

    .line 621
    invoke-virtual {p1, v9}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 622
    .line 623
    .line 624
    add-int/lit8 v7, v7, 0x1

    .line 625
    .line 626
    goto :goto_7

    .line 627
    :cond_9
    goto/16 :goto_2

    .line 628
    .line 629
    :cond_a
    invoke-virtual {p1}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    .line 630
    .line 631
    .line 632
    move-result-object p1

    .line 633
    array-length v4, p1

    .line 634
    const-string v5, "Table created, length: "

    .line 635
    .line 636
    invoke-static {v4, v5}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 637
    .line 638
    .line 639
    move-result-object v5

    .line 640
    invoke-static {v0, v5}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 641
    .line 642
    .line 643
    if-eqz v4, :cond_11

    .line 644
    .line 645
    :try_start_1
    const-string v4, "temp.arsc"

    .line 646
    .line 647
    invoke-static {v4, v3}, Lqy$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/String;I)Ljava/io/FileDescriptor;

    .line 648
    .line 649
    .line 650
    move-result-object v4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_5

    .line 651
    if-nez v4, :cond_b

    .line 652
    .line 653
    :try_start_2
    const-string p1, "Cannot create memory file descriptor."

    .line 654
    .line 655
    invoke-static {v0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 656
    .line 657
    .line 658
    goto :goto_b

    .line 659
    :cond_b
    new-instance v5, Ljava/io/FileOutputStream;

    .line 660
    .line 661
    invoke-direct {v5, v4}, Ljava/io/FileOutputStream;-><init>(Ljava/io/FileDescriptor;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_4

    .line 662
    .line 663
    .line 664
    :try_start_3
    invoke-virtual {v5, p1}, Ljava/io/OutputStream;->write([B)V

    .line 665
    .line 666
    .line 667
    invoke-static {v4}, Landroid/os/ParcelFileDescriptor;->dup(Ljava/io/FileDescriptor;)Landroid/os/ParcelFileDescriptor;

    .line 668
    .line 669
    .line 670
    move-result-object p1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 671
    :try_start_4
    new-instance v6, Landroid/content/res/loader/ResourcesLoader;

    .line 672
    .line 673
    invoke-direct {v6}, Landroid/content/res/loader/ResourcesLoader;-><init>()V

    .line 674
    .line 675
    .line 676
    invoke-static {p1, v1}, Lqy$$ExternalSyntheticApiModelOutline0;->m(Landroid/os/ParcelFileDescriptor;Landroid/content/res/loader/AssetsProvider;)Landroid/content/res/loader/ResourcesProvider;

    .line 677
    .line 678
    .line 679
    move-result-object v7

    .line 680
    invoke-static {v6, v7}, Lqy$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/res/loader/ResourcesLoader;Landroid/content/res/loader/ResourcesProvider;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 681
    .line 682
    .line 683
    if-eqz p1, :cond_c

    .line 684
    .line 685
    :try_start_5
    invoke-virtual {p1}, Landroid/os/ParcelFileDescriptor;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 686
    .line 687
    .line 688
    :cond_c
    :try_start_6
    invoke-virtual {v5}, Ljava/io/OutputStream;->close()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 689
    .line 690
    .line 691
    :try_start_7
    invoke-static {v4}, Landroid/system/Os;->close(Ljava/io/FileDescriptor;)V
    :try_end_7
    .catch Ljava/lang/Exception; {:try_start_7 .. :try_end_7} :catch_0

    .line 692
    .line 693
    .line 694
    move-object v1, v6

    .line 695
    goto :goto_b

    .line 696
    :catchall_0
    move-exception v6

    .line 697
    if-eqz p1, :cond_d

    .line 698
    .line 699
    :try_start_8
    invoke-virtual {p1}, Landroid/os/ParcelFileDescriptor;->close()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_1

    .line 700
    .line 701
    .line 702
    goto :goto_8

    .line 703
    :catchall_1
    move-exception p1

    .line 704
    :try_start_9
    invoke-virtual {v6, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 705
    .line 706
    .line 707
    :cond_d
    :goto_8
    throw v6
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_2

    .line 708
    :catchall_2
    move-exception p1

    .line 709
    :try_start_a
    invoke-virtual {v5}, Ljava/io/OutputStream;->close()V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_3

    .line 710
    .line 711
    .line 712
    goto :goto_9

    .line 713
    :catchall_3
    move-exception v5

    .line 714
    :try_start_b
    invoke-virtual {p1, v5}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 715
    .line 716
    .line 717
    :goto_9
    throw p1
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_4

    .line 718
    :catchall_4
    move-exception p1

    .line 719
    goto :goto_a

    .line 720
    :catchall_5
    move-exception p1

    .line 721
    move-object v4, v1

    .line 722
    :goto_a
    if-eqz v4, :cond_e

    .line 723
    .line 724
    :try_start_c
    invoke-static {v4}, Landroid/system/Os;->close(Ljava/io/FileDescriptor;)V

    .line 725
    .line 726
    .line 727
    :cond_e
    throw p1

    .line 728
    :cond_f
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 729
    .line 730
    const-string v4, "No color resources found for harmonization."

    .line 731
    .line 732
    invoke-direct {p1, v4}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 733
    .line 734
    .line 735
    throw p1

    .line 736
    :cond_10
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 737
    .line 738
    const-string v4, "No color resources provided for harmonization."

    .line 739
    .line 740
    invoke-direct {p1, v4}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 741
    .line 742
    .line 743
    throw p1
    :try_end_c
    .catch Ljava/lang/Exception; {:try_start_c .. :try_end_c} :catch_0

    .line 744
    :catch_0
    move-exception p1

    .line 745
    const-string v4, "Failed to create the ColorResourcesTableCreator."

    .line 746
    .line 747
    invoke-static {v0, v4, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 748
    .line 749
    .line 750
    :cond_11
    :goto_b
    if-eqz v1, :cond_12

    .line 751
    .line 752
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 753
    .line 754
    .line 755
    move-result-object p0

    .line 756
    new-array p1, v2, [Landroid/content/res/loader/ResourcesLoader;

    .line 757
    .line 758
    aput-object v1, p1, v3

    .line 759
    .line 760
    invoke-static {p0, p1}, Lqy$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/res/Resources;[Landroid/content/res/loader/ResourcesLoader;)V

    .line 761
    .line 762
    .line 763
    goto :goto_c

    .line 764
    :cond_12
    move v2, v3

    .line 765
    :goto_c
    return v2

    .line 766
    nop

    .line 767
    :array_0
    .array-data 1
        0x0t
        0x1ct
    .end array-data
.end method

.method public static d(II)I
    .locals 1

    .line 1
    invoke-static {p0}, Landroid/graphics/Color;->alpha(I)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    mul-int/2addr v0, p1

    .line 6
    div-int/lit16 v0, v0, 0xff

    .line 7
    .line 8
    invoke-static {p0, v0}, Lbky;->d(II)I

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    return p0
.end method

.method public static e(Landroid/view/View;I)I
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {p0, p1}, Lwcs;->r(Landroid/view/View;I)Landroid/util/TypedValue;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-static {v0, p0}, Lvxv;->q(Landroid/content/Context;Landroid/util/TypedValue;)I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method public static f(Landroid/content/Context;II)I
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lvxv;->k(Landroid/content/Context;I)Ljava/lang/Integer;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 8
    .line 9
    .line 10
    move-result p2

    .line 11
    :cond_0
    return p2
.end method

.method public static g(Landroid/content/Context;ILjava/lang/String;)I
    .locals 0

    .line 1
    invoke-static {p0, p1, p2}, Lwcs;->s(Landroid/content/Context;ILjava/lang/String;)Landroid/util/TypedValue;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-static {p0, p1}, Lvxv;->q(Landroid/content/Context;Landroid/util/TypedValue;)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public static h(Landroid/view/View;II)I
    .locals 0

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0, p1, p2}, Lvxv;->f(Landroid/content/Context;II)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public static i(IIF)I
    .locals 1

    .line 1
    invoke-static {p1}, Landroid/graphics/Color;->alpha(I)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    int-to-float v0, v0

    .line 6
    mul-float/2addr v0, p2

    .line 7
    invoke-static {v0}, Ljava/lang/Math;->round(F)I

    .line 8
    .line 9
    .line 10
    move-result p2

    .line 11
    invoke-static {p1, p2}, Lbky;->d(II)I

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    invoke-static {p1, p0}, Lbky;->c(II)I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    return p0
.end method

.method public static j(Landroid/content/Context;I)Landroid/content/res/ColorStateList;
    .locals 1

    .line 1
    invoke-static {p0, p1}, Lwcs;->p(Landroid/content/Context;I)Landroid/util/TypedValue;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    if-eqz p1, :cond_1

    .line 6
    .line 7
    iget v0, p1, Landroid/util/TypedValue;->resourceId:I

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget p1, p1, Landroid/util/TypedValue;->resourceId:I

    .line 12
    .line 13
    invoke-static {p0, p1}, Lbkj;->d(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    iget p0, p1, Landroid/util/TypedValue;->data:I

    .line 19
    .line 20
    if-eqz p0, :cond_1

    .line 21
    .line 22
    iget p0, p1, Landroid/util/TypedValue;->data:I

    .line 23
    .line 24
    invoke-static {p0}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    const/4 p0, 0x0

    .line 30
    :goto_0
    return-object p0
.end method

.method public static k(Landroid/content/Context;I)Ljava/lang/Integer;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lwcs;->p(Landroid/content/Context;I)Landroid/util/TypedValue;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    invoke-static {p0, p1}, Lvxv;->q(Landroid/content/Context;Landroid/util/TypedValue;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 p0, 0x0

    .line 17
    :goto_0
    return-object p0
.end method

.method public static l(I)Z
    .locals 4

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-static {p0}, Lbky;->a(I)D

    .line 4
    .line 5
    .line 6
    move-result-wide v0

    .line 7
    const-wide/high16 v2, 0x3fe0000000000000L    # 0.5

    .line 8
    .line 9
    cmpl-double p0, v0, v2

    .line 10
    .line 11
    if-lez p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method

.method public static m(Landroid/animation/AnimatorSet;Ljava/util/List;)V
    .locals 10

    .line 1
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    const-wide/16 v2, 0x0

    .line 7
    .line 8
    move v4, v1

    .line 9
    :goto_0
    if-ge v4, v0, :cond_0

    .line 10
    .line 11
    invoke-interface {p1, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v5

    .line 15
    check-cast v5, Landroid/animation/Animator;

    .line 16
    .line 17
    invoke-virtual {v5}, Landroid/animation/Animator;->getStartDelay()J

    .line 18
    .line 19
    .line 20
    move-result-wide v6

    .line 21
    invoke-virtual {v5}, Landroid/animation/Animator;->getDuration()J

    .line 22
    .line 23
    .line 24
    move-result-wide v8

    .line 25
    add-long/2addr v6, v8

    .line 26
    invoke-static {v2, v3, v6, v7}, Ljava/lang/Math;->max(JJ)J

    .line 27
    .line 28
    .line 29
    move-result-wide v2

    .line 30
    add-int/lit8 v4, v4, 0x1

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    filled-new-array {v1, v1}, [I

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    invoke-static {v0}, Landroid/animation/ValueAnimator;->ofInt([I)Landroid/animation/ValueAnimator;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    invoke-virtual {v0, v2, v3}, Landroid/animation/Animator;->setDuration(J)Landroid/animation/Animator;

    .line 42
    .line 43
    .line 44
    invoke-interface {p1, v1, v0}, Ljava/util/List;->add(ILjava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {p0, p1}, Landroid/animation/AnimatorSet;->playTogether(Ljava/util/Collection;)V

    .line 48
    .line 49
    .line 50
    return-void
.end method

.method public static n(ILabfp;Lvqt;)Z
    .locals 7

    .line 1
    iget-object v0, p1, Labfp;->g:Laaxu;

    .line 2
    .line 3
    invoke-interface {v0}, Laaxu;->size()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    if-ge p0, v0, :cond_15

    .line 9
    .line 10
    iget-object p1, p1, Labfp;->g:Laaxu;

    .line 11
    .line 12
    invoke-interface {p1, p0}, Laaxu;->get(I)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    check-cast p0, Labfv;

    .line 17
    .line 18
    iget-boolean p1, p0, Labfv;->j:Z

    .line 19
    .line 20
    const/4 v0, 0x1

    .line 21
    if-eqz p1, :cond_14

    .line 22
    .line 23
    new-instance p1, Lwys;

    .line 24
    .line 25
    const/4 v2, 0x4

    .line 26
    invoke-direct {p1, v2}, Lwym;-><init>(I)V

    .line 27
    .line 28
    .line 29
    iget v3, p0, Labfv;->i:I

    .line 30
    .line 31
    invoke-static {v3}, La;->aD(I)I

    .line 32
    .line 33
    .line 34
    move-result v3

    .line 35
    if-nez v3, :cond_0

    .line 36
    .line 37
    move v3, v0

    .line 38
    :cond_0
    add-int/lit8 v3, v3, -0x2

    .line 39
    .line 40
    const/4 v4, 0x3

    .line 41
    const/4 v5, 0x2

    .line 42
    if-eq v3, v0, :cond_6

    .line 43
    .line 44
    if-eq v3, v5, :cond_2

    .line 45
    .line 46
    if-ne v3, v4, :cond_a

    .line 47
    .line 48
    iget p1, p0, Labfv;->c:I

    .line 49
    .line 50
    const/4 v3, 0x6

    .line 51
    if-ne p1, v3, :cond_1

    .line 52
    .line 53
    iget-object p0, p0, Labfv;->d:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast p0, Labfx;

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_1
    sget-object p0, Labfx;->a:Labfx;

    .line 59
    .line 60
    :goto_0
    iget-object p0, p0, Labfx;->d:Laaxl;

    .line 61
    .line 62
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    goto :goto_5

    .line 67
    :cond_2
    iget v3, p0, Labfv;->c:I

    .line 68
    .line 69
    const/4 v6, 0x5

    .line 70
    if-ne v3, v6, :cond_3

    .line 71
    .line 72
    iget-object p0, p0, Labfv;->d:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast p0, Labfn;

    .line 75
    .line 76
    goto :goto_1

    .line 77
    :cond_3
    sget-object p0, Labfn;->a:Labfn;

    .line 78
    .line 79
    :goto_1
    iget-object p0, p0, Labfn;->c:Laben;

    .line 80
    .line 81
    if-nez p0, :cond_4

    .line 82
    .line 83
    sget-object p0, Laben;->a:Laben;

    .line 84
    .line 85
    :cond_4
    iget-object p0, p0, Laben;->b:Laaxu;

    .line 86
    .line 87
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 92
    .line 93
    .line 94
    move-result v3

    .line 95
    if-eqz v3, :cond_a

    .line 96
    .line 97
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v3

    .line 101
    check-cast v3, Labem;

    .line 102
    .line 103
    iget-boolean v6, v3, Labem;->f:Z

    .line 104
    .line 105
    if-eqz v6, :cond_5

    .line 106
    .line 107
    iget v3, v3, Labem;->d:I

    .line 108
    .line 109
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 110
    .line 111
    .line 112
    move-result-object v3

    .line 113
    invoke-virtual {p1, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 114
    .line 115
    .line 116
    :cond_5
    goto :goto_2

    .line 117
    :cond_6
    iget v3, p0, Labfv;->c:I

    .line 118
    .line 119
    if-ne v3, v2, :cond_7

    .line 120
    .line 121
    iget-object p0, p0, Labfv;->d:Ljava/lang/Object;

    .line 122
    .line 123
    check-cast p0, Labgf;

    .line 124
    .line 125
    goto :goto_3

    .line 126
    :cond_7
    sget-object p0, Labgf;->a:Labgf;

    .line 127
    .line 128
    :goto_3
    iget-object p0, p0, Labgf;->c:Laben;

    .line 129
    .line 130
    if-nez p0, :cond_8

    .line 131
    .line 132
    sget-object p0, Laben;->a:Laben;

    .line 133
    .line 134
    :cond_8
    iget-object p0, p0, Laben;->b:Laaxu;

    .line 135
    .line 136
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    :goto_4
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 141
    .line 142
    .line 143
    move-result v3

    .line 144
    if-eqz v3, :cond_a

    .line 145
    .line 146
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    move-result-object v3

    .line 150
    check-cast v3, Labem;

    .line 151
    .line 152
    iget-boolean v6, v3, Labem;->f:Z

    .line 153
    .line 154
    if-eqz v6, :cond_9

    .line 155
    .line 156
    iget v3, v3, Labem;->d:I

    .line 157
    .line 158
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 159
    .line 160
    .line 161
    move-result-object v3

    .line 162
    invoke-virtual {p1, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 163
    .line 164
    .line 165
    :cond_9
    goto :goto_4

    .line 166
    :cond_a
    invoke-virtual {p1}, Lwys;->g()Lwyx;

    .line 167
    .line 168
    .line 169
    move-result-object p0

    .line 170
    :goto_5
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 171
    .line 172
    .line 173
    move-result p1

    .line 174
    if-nez p1, :cond_15

    .line 175
    .line 176
    new-instance p1, Ljava/util/ArrayList;

    .line 177
    .line 178
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 179
    .line 180
    .line 181
    iget-object p2, p2, Lvqt;->a:Labfg;

    .line 182
    .line 183
    iget v3, p2, Labfg;->b:I

    .line 184
    .line 185
    invoke-static {v3}, Lzzh;->a(I)I

    .line 186
    .line 187
    .line 188
    move-result v6

    .line 189
    if-eqz v6, :cond_13

    .line 190
    .line 191
    add-int/lit8 v6, v6, -0x1

    .line 192
    .line 193
    if-eqz v6, :cond_f

    .line 194
    .line 195
    if-eq v6, v0, :cond_d

    .line 196
    .line 197
    if-ne v6, v5, :cond_12

    .line 198
    .line 199
    if-ne v3, v2, :cond_b

    .line 200
    .line 201
    iget-object p2, p2, Labfg;->c:Ljava/lang/Object;

    .line 202
    .line 203
    check-cast p2, Labfd;

    .line 204
    .line 205
    goto :goto_6

    .line 206
    :cond_b
    sget-object p2, Labfd;->a:Labfd;

    .line 207
    .line 208
    :goto_6
    iget-object p2, p2, Labfd;->c:Labfe;

    .line 209
    .line 210
    if-nez p2, :cond_c

    .line 211
    .line 212
    sget-object p2, Labfe;->a:Labfe;

    .line 213
    .line 214
    :cond_c
    iget p2, p2, Labfe;->c:I

    .line 215
    .line 216
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 217
    .line 218
    .line 219
    move-result-object p2

    .line 220
    invoke-interface {p1, p2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 221
    .line 222
    .line 223
    goto :goto_a

    .line 224
    :cond_d
    if-ne v3, v4, :cond_e

    .line 225
    .line 226
    iget-object p2, p2, Labfg;->c:Ljava/lang/Object;

    .line 227
    .line 228
    check-cast p2, Labfb;

    .line 229
    .line 230
    goto :goto_7

    .line 231
    :cond_e
    sget-object p2, Labfb;->a:Labfb;

    .line 232
    .line 233
    :goto_7
    iget-object p2, p2, Labfb;->b:Laaxu;

    .line 234
    .line 235
    invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 236
    .line 237
    .line 238
    move-result-object p2

    .line 239
    :goto_8
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 240
    .line 241
    .line 242
    move-result v2

    .line 243
    if-eqz v2, :cond_12

    .line 244
    .line 245
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 246
    .line 247
    .line 248
    move-result-object v2

    .line 249
    check-cast v2, Labfe;

    .line 250
    .line 251
    iget v2, v2, Labfe;->c:I

    .line 252
    .line 253
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 254
    .line 255
    .line 256
    move-result-object v2

    .line 257
    invoke-interface {p1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 258
    .line 259
    .line 260
    goto :goto_8

    .line 261
    :cond_f
    if-ne v3, v5, :cond_10

    .line 262
    .line 263
    iget-object p2, p2, Labfg;->c:Ljava/lang/Object;

    .line 264
    .line 265
    check-cast p2, Labff;

    .line 266
    .line 267
    goto :goto_9

    .line 268
    :cond_10
    sget-object p2, Labff;->a:Labff;

    .line 269
    .line 270
    :goto_9
    iget-object p2, p2, Labff;->c:Labfe;

    .line 271
    .line 272
    if-nez p2, :cond_11

    .line 273
    .line 274
    sget-object p2, Labfe;->a:Labfe;

    .line 275
    .line 276
    :cond_11
    iget p2, p2, Labfe;->c:I

    .line 277
    .line 278
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 279
    .line 280
    .line 281
    move-result-object p2

    .line 282
    invoke-interface {p1, p2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 283
    .line 284
    .line 285
    :cond_12
    :goto_a
    invoke-static {p1, p0}, Ljava/util/Collections;->disjoint(Ljava/util/Collection;Ljava/util/Collection;)Z

    .line 286
    .line 287
    .line 288
    move-result p0

    .line 289
    if-nez p0, :cond_15

    .line 290
    .line 291
    goto :goto_b

    .line 292
    :cond_13
    const/4 p0, 0x0

    .line 293
    throw p0

    .line 294
    :cond_14
    :goto_b
    move v1, v0

    .line 295
    :cond_15
    return v1
.end method

.method public static o(ZLabfp;Lvqt;)Z
    .locals 3

    .line 1
    sget-object v0, Lvri;->c:Lswj;

    .line 2
    .line 3
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    invoke-static {v0}, Lvri;->b(Z)Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    const/4 v2, 0x0

    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    invoke-static {v2, p1, p2}, Lvxv;->n(ILabfp;Lvqt;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-eqz p0, :cond_1

    .line 20
    .line 21
    :cond_0
    move v0, v2

    .line 22
    :cond_1
    return v0
.end method

.method public static p()Lvxv;
    .locals 2

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1e

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 8
    .line 9
    const/16 v1, 0x21

    .line 10
    .line 11
    if-le v0, v1, :cond_1

    .line 12
    .line 13
    :cond_0
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 14
    .line 15
    const/16 v1, 0x22

    .line 16
    .line 17
    if-ge v0, v1, :cond_1

    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    goto :goto_0

    .line 21
    :cond_1
    sget-object v0, Lvxp;->a:Lvxv;

    .line 22
    .line 23
    :goto_0
    return-object v0
.end method

.method private static q(Landroid/content/Context;Landroid/util/TypedValue;)I
    .locals 1

    .line 1
    iget v0, p1, Landroid/util/TypedValue;->resourceId:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget p1, p1, Landroid/util/TypedValue;->resourceId:I

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Landroid/content/Context;->getColor(I)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget p0, p1, Landroid/util/TypedValue;->data:I

    .line 13
    .line 14
    :goto_0
    return p0
.end method
