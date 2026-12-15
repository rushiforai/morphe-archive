.class public final Lcbd;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/util/List;

.field public final b:J

.field public final c:Ljava/util/List;


# direct methods
.method public constructor <init>(Ljava/util/List;J)V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    const-string v2, "features"

    .line 6
    .line 7
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    iput-object v1, v0, Lcbd;->a:Ljava/util/List;

    .line 14
    .line 15
    move-wide/from16 v2, p2

    .line 16
    .line 17
    iput-wide v2, v0, Lcbd;->b:J

    .line 18
    .line 19
    new-instance v2, Lacvd;

    .line 20
    .line 21
    const/16 v3, 0xa

    .line 22
    .line 23
    invoke-direct {v2, v3}, Lacvd;-><init>(I)V

    .line 24
    .line 25
    .line 26
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 27
    .line 28
    .line 29
    move-result v3

    .line 30
    const/4 v5, 0x0

    .line 31
    if-lez v3, :cond_0

    .line 32
    .line 33
    invoke-interface {v1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    check-cast v3, Lcax;

    .line 38
    .line 39
    iget-object v3, v3, Lcax;->b:Ljava/util/List;

    .line 40
    .line 41
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 42
    .line 43
    .line 44
    move-result v3

    .line 45
    const/4 v6, 0x3

    .line 46
    if-ne v3, v6, :cond_0

    .line 47
    .line 48
    invoke-interface {v1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v3

    .line 52
    check-cast v3, Lcax;

    .line 53
    .line 54
    iget-object v3, v3, Lcax;->b:Ljava/util/List;

    .line 55
    .line 56
    const/4 v6, 0x1

    .line 57
    invoke-interface {v3, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    check-cast v3, Lcas;

    .line 62
    .line 63
    const/high16 v7, 0x3f000000    # 0.5f

    .line 64
    .line 65
    invoke-virtual {v3, v7}, Lcas;->j(F)Lactk;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    iget-object v7, v3, Lactk;->a:Ljava/lang/Object;

    .line 70
    .line 71
    check-cast v7, Lcas;

    .line 72
    .line 73
    iget-object v3, v3, Lactk;->b:Ljava/lang/Object;

    .line 74
    .line 75
    check-cast v3, Lcas;

    .line 76
    .line 77
    const/4 v8, 0x2

    .line 78
    new-array v9, v8, [Lcas;

    .line 79
    .line 80
    invoke-interface {v1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v10

    .line 84
    check-cast v10, Lcax;

    .line 85
    .line 86
    iget-object v10, v10, Lcax;->b:Ljava/util/List;

    .line 87
    .line 88
    invoke-interface {v10, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v10

    .line 92
    check-cast v10, Lcas;

    .line 93
    .line 94
    aput-object v10, v9, v5

    .line 95
    .line 96
    aput-object v7, v9, v6

    .line 97
    .line 98
    invoke-static {v9}, Lzws;->ao([Ljava/lang/Object;)Ljava/util/List;

    .line 99
    .line 100
    .line 101
    move-result-object v7

    .line 102
    new-array v9, v8, [Lcas;

    .line 103
    .line 104
    aput-object v3, v9, v5

    .line 105
    .line 106
    invoke-interface {v1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object v3

    .line 110
    check-cast v3, Lcax;

    .line 111
    .line 112
    iget-object v3, v3, Lcax;->b:Ljava/util/List;

    .line 113
    .line 114
    invoke-interface {v3, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v3

    .line 118
    check-cast v3, Lcas;

    .line 119
    .line 120
    aput-object v3, v9, v6

    .line 121
    .line 122
    invoke-static {v9}, Lzws;->ao([Ljava/lang/Object;)Ljava/util/List;

    .line 123
    .line 124
    .line 125
    move-result-object v3

    .line 126
    goto :goto_0

    .line 127
    :cond_0
    const/4 v3, 0x0

    .line 128
    const/4 v7, 0x0

    .line 129
    :goto_0
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 130
    .line 131
    .line 132
    move-result v1

    .line 133
    const v6, 0x38d1b717    # 1.0E-4f

    .line 134
    .line 135
    .line 136
    if-ltz v1, :cond_a

    .line 137
    .line 138
    move v8, v5

    .line 139
    const/4 v9, 0x0

    .line 140
    const/4 v10, 0x0

    .line 141
    :goto_1
    if-nez v8, :cond_2

    .line 142
    .line 143
    if-eqz v3, :cond_1

    .line 144
    .line 145
    move-object v11, v3

    .line 146
    move v8, v5

    .line 147
    goto :goto_2

    .line 148
    :cond_1
    move v8, v5

    .line 149
    :cond_2
    iget-object v11, v0, Lcbd;->a:Ljava/util/List;

    .line 150
    .line 151
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 152
    .line 153
    .line 154
    move-result v11

    .line 155
    if-ne v8, v11, :cond_3

    .line 156
    .line 157
    if-eqz v7, :cond_9

    .line 158
    .line 159
    move-object v11, v7

    .line 160
    goto :goto_2

    .line 161
    :cond_3
    iget-object v11, v0, Lcbd;->a:Ljava/util/List;

    .line 162
    .line 163
    invoke-interface {v11, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    move-result-object v11

    .line 167
    check-cast v11, Lcax;

    .line 168
    .line 169
    iget-object v11, v11, Lcax;->b:Ljava/util/List;

    .line 170
    .line 171
    :goto_2
    invoke-interface {v11}, Ljava/util/Collection;->size()I

    .line 172
    .line 173
    .line 174
    move-result v12

    .line 175
    move v13, v5

    .line 176
    :goto_3
    if-ge v13, v12, :cond_8

    .line 177
    .line 178
    invoke-interface {v11, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 179
    .line 180
    .line 181
    move-result-object v14

    .line 182
    check-cast v14, Lcas;

    .line 183
    .line 184
    invoke-virtual {v14}, Lcas;->a()F

    .line 185
    .line 186
    .line 187
    move-result v15

    .line 188
    invoke-virtual {v14}, Lcas;->c()F

    .line 189
    .line 190
    .line 191
    move-result v16

    .line 192
    sub-float v15, v15, v16

    .line 193
    .line 194
    invoke-static {v15}, Ljava/lang/Math;->abs(F)F

    .line 195
    .line 196
    .line 197
    move-result v15

    .line 198
    cmpg-float v15, v15, v6

    .line 199
    .line 200
    if-gez v15, :cond_5

    .line 201
    .line 202
    invoke-virtual {v14}, Lcas;->b()F

    .line 203
    .line 204
    .line 205
    move-result v15

    .line 206
    invoke-virtual {v14}, Lcas;->d()F

    .line 207
    .line 208
    .line 209
    move-result v16

    .line 210
    sub-float v15, v15, v16

    .line 211
    .line 212
    invoke-static {v15}, Ljava/lang/Math;->abs(F)F

    .line 213
    .line 214
    .line 215
    move-result v15

    .line 216
    cmpg-float v15, v15, v6

    .line 217
    .line 218
    if-gez v15, :cond_5

    .line 219
    .line 220
    if-eqz v10, :cond_4

    .line 221
    .line 222
    new-instance v15, Lcas;

    .line 223
    .line 224
    iget-object v10, v10, Lcas;->a:[F

    .line 225
    .line 226
    array-length v4, v10

    .line 227
    invoke-static {v10, v4}, Ljava/util/Arrays;->copyOf([FI)[F

    .line 228
    .line 229
    .line 230
    move-result-object v4

    .line 231
    const-string v10, "copyOf(...)"

    .line 232
    .line 233
    invoke-static {v4, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 234
    .line 235
    .line 236
    invoke-direct {v15, v4}, Lcas;-><init>([F)V

    .line 237
    .line 238
    .line 239
    iget-object v4, v15, Lcas;->a:[F

    .line 240
    .line 241
    const/4 v10, 0x6

    .line 242
    invoke-virtual {v14}, Lcas;->c()F

    .line 243
    .line 244
    .line 245
    move-result v16

    .line 246
    aput v16, v4, v10

    .line 247
    .line 248
    iget-object v4, v15, Lcas;->a:[F

    .line 249
    .line 250
    const/4 v10, 0x7

    .line 251
    invoke-virtual {v14}, Lcas;->d()F

    .line 252
    .line 253
    .line 254
    move-result v14

    .line 255
    aput v14, v4, v10

    .line 256
    .line 257
    move-object v10, v15

    .line 258
    goto :goto_4

    .line 259
    :cond_4
    const/4 v10, 0x0

    .line 260
    goto :goto_4

    .line 261
    :cond_5
    if-eqz v10, :cond_6

    .line 262
    .line 263
    invoke-interface {v2, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 264
    .line 265
    .line 266
    :cond_6
    if-nez v9, :cond_7

    .line 267
    .line 268
    move-object v9, v14

    .line 269
    move-object v10, v9

    .line 270
    goto :goto_4

    .line 271
    :cond_7
    move-object v10, v14

    .line 272
    :goto_4
    add-int/lit8 v13, v13, 0x1

    .line 273
    .line 274
    goto :goto_3

    .line 275
    :cond_8
    if-eq v8, v1, :cond_9

    .line 276
    .line 277
    add-int/lit8 v8, v8, 0x1

    .line 278
    .line 279
    goto/16 :goto_1

    .line 280
    .line 281
    :cond_9
    move-object v4, v10

    .line 282
    goto :goto_5

    .line 283
    :cond_a
    const/4 v4, 0x0

    .line 284
    const/4 v9, 0x0

    .line 285
    :goto_5
    if-eqz v4, :cond_b

    .line 286
    .line 287
    if-eqz v9, :cond_b

    .line 288
    .line 289
    invoke-virtual {v4}, Lcas;->a()F

    .line 290
    .line 291
    .line 292
    move-result v10

    .line 293
    invoke-virtual {v4}, Lcas;->b()F

    .line 294
    .line 295
    .line 296
    move-result v11

    .line 297
    invoke-virtual {v4}, Lcas;->e()F

    .line 298
    .line 299
    .line 300
    move-result v12

    .line 301
    invoke-virtual {v4}, Lcas;->f()F

    .line 302
    .line 303
    .line 304
    move-result v13

    .line 305
    invoke-virtual {v4}, Lcas;->g()F

    .line 306
    .line 307
    .line 308
    move-result v14

    .line 309
    invoke-virtual {v4}, Lcas;->h()F

    .line 310
    .line 311
    .line 312
    move-result v15

    .line 313
    invoke-virtual {v9}, Lcas;->a()F

    .line 314
    .line 315
    .line 316
    move-result v16

    .line 317
    invoke-virtual {v9}, Lcas;->b()F

    .line 318
    .line 319
    .line 320
    move-result v17

    .line 321
    invoke-static/range {v10 .. v17}, Lbrq;->n(FFFFFFFF)Lcas;

    .line 322
    .line 323
    .line 324
    move-result-object v1

    .line 325
    invoke-interface {v2, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 326
    .line 327
    .line 328
    goto :goto_6

    .line 329
    :cond_b
    invoke-virtual {v0}, Lcbd;->a()F

    .line 330
    .line 331
    .line 332
    move-result v7

    .line 333
    invoke-virtual {v0}, Lcbd;->b()F

    .line 334
    .line 335
    .line 336
    move-result v8

    .line 337
    invoke-virtual {v0}, Lcbd;->a()F

    .line 338
    .line 339
    .line 340
    move-result v9

    .line 341
    invoke-virtual {v0}, Lcbd;->b()F

    .line 342
    .line 343
    .line 344
    move-result v10

    .line 345
    invoke-virtual {v0}, Lcbd;->a()F

    .line 346
    .line 347
    .line 348
    move-result v11

    .line 349
    invoke-virtual {v0}, Lcbd;->b()F

    .line 350
    .line 351
    .line 352
    move-result v12

    .line 353
    invoke-virtual {v0}, Lcbd;->a()F

    .line 354
    .line 355
    .line 356
    move-result v13

    .line 357
    invoke-virtual {v0}, Lcbd;->b()F

    .line 358
    .line 359
    .line 360
    move-result v14

    .line 361
    invoke-static/range {v7 .. v14}, Lbrq;->n(FFFFFFFF)Lcas;

    .line 362
    .line 363
    .line 364
    move-result-object v1

    .line 365
    invoke-interface {v2, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 366
    .line 367
    .line 368
    :goto_6
    invoke-virtual {v2}, Lacvd;->f()Ljava/util/List;

    .line 369
    .line 370
    .line 371
    move-result-object v1

    .line 372
    iput-object v1, v0, Lcbd;->c:Ljava/util/List;

    .line 373
    .line 374
    move-object v2, v1

    .line 375
    check-cast v2, Lacvd;

    .line 376
    .line 377
    iget v2, v2, Lacvd;->b:I

    .line 378
    .line 379
    add-int/lit8 v2, v2, -0x1

    .line 380
    .line 381
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 382
    .line 383
    .line 384
    move-result-object v2

    .line 385
    check-cast v1, Lacvd;

    .line 386
    .line 387
    iget v1, v1, Lacvd;->b:I

    .line 388
    .line 389
    :goto_7
    if-ge v5, v1, :cond_d

    .line 390
    .line 391
    iget-object v3, v0, Lcbd;->c:Ljava/util/List;

    .line 392
    .line 393
    invoke-interface {v3, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 394
    .line 395
    .line 396
    move-result-object v3

    .line 397
    check-cast v3, Lcas;

    .line 398
    .line 399
    invoke-virtual {v3}, Lcas;->a()F

    .line 400
    .line 401
    .line 402
    move-result v4

    .line 403
    check-cast v2, Lcas;

    .line 404
    .line 405
    invoke-virtual {v2}, Lcas;->c()F

    .line 406
    .line 407
    .line 408
    move-result v7

    .line 409
    sub-float/2addr v4, v7

    .line 410
    invoke-static {v4}, Ljava/lang/Math;->abs(F)F

    .line 411
    .line 412
    .line 413
    move-result v4

    .line 414
    cmpl-float v4, v4, v6

    .line 415
    .line 416
    if-gtz v4, :cond_c

    .line 417
    .line 418
    invoke-virtual {v3}, Lcas;->b()F

    .line 419
    .line 420
    .line 421
    move-result v4

    .line 422
    invoke-virtual {v2}, Lcas;->d()F

    .line 423
    .line 424
    .line 425
    move-result v2

    .line 426
    sub-float/2addr v4, v2

    .line 427
    invoke-static {v4}, Ljava/lang/Math;->abs(F)F

    .line 428
    .line 429
    .line 430
    move-result v2

    .line 431
    cmpl-float v2, v2, v6

    .line 432
    .line 433
    if-gtz v2, :cond_c

    .line 434
    .line 435
    add-int/lit8 v5, v5, 0x1

    .line 436
    .line 437
    move-object v2, v3

    .line 438
    goto :goto_7

    .line 439
    :cond_c
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 440
    .line 441
    const-string v1, "RoundedPolygon must be contiguous, with the anchor points of all curves matching the anchor points of the preceding and succeeding cubics"

    .line 442
    .line 443
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 444
    .line 445
    .line 446
    throw v0

    .line 447
    :cond_d
    return-void
.end method


# virtual methods
.method public final a()F
    .locals 2

    .line 1
    iget-wide v0, p0, Lcbd;->b:J

    .line 2
    .line 3
    invoke-static {v0, v1}, Lboq;->t(J)F

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final b()F
    .locals 2

    .line 1
    iget-wide v0, p0, Lcbd;->b:J

    .line 2
    .line 3
    invoke-static {v0, v1}, Lboq;->u(J)F

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    if-ne p0, p1, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x1

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    instance-of v0, p1, Lcbd;

    .line 6
    .line 7
    if-nez v0, :cond_1

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_1
    iget-object p0, p0, Lcbd;->a:Ljava/util/List;

    .line 12
    .line 13
    check-cast p1, Lcbd;

    .line 14
    .line 15
    iget-object p1, p1, Lcbd;->a:Ljava/util/List;

    .line 16
    .line 17
    invoke-static {p0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    :goto_0
    return p0
.end method

.method public final hashCode()I
    .locals 0

    .line 1
    iget-object p0, p0, Lcbd;->a:Ljava/util/List;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/lang/Object;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 7

    .line 1
    iget-object v0, p0, Lcbd;->a:Ljava/util/List;

    .line 2
    .line 3
    iget-object v1, p0, Lcbd;->c:Ljava/util/List;

    .line 4
    .line 5
    const/4 v5, 0x0

    .line 6
    const/16 v6, 0x3f

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    const/4 v3, 0x0

    .line 10
    const/4 v4, 0x0

    .line 11
    invoke-static/range {v1 .. v6}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v6

    .line 15
    const/16 v5, 0x3f

    .line 16
    .line 17
    const/4 v1, 0x0

    .line 18
    invoke-static/range {v0 .. v5}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-virtual {p0}, Lcbd;->a()F

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    invoke-virtual {p0}, Lcbd;->b()F

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    new-instance v2, Ljava/lang/StringBuilder;

    .line 31
    .line 32
    const-string v3, "[RoundedPolygon. Cubics = "

    .line 33
    .line 34
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v2, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 38
    .line 39
    .line 40
    const-string v3, " || Features = "

    .line 41
    .line 42
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    const-string v0, " || Center = ("

    .line 49
    .line 50
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 54
    .line 55
    .line 56
    const-string v0, ", "

    .line 57
    .line 58
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 59
    .line 60
    .line 61
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 62
    .line 63
    .line 64
    const-string p0, ")]"

    .line 65
    .line 66
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 67
    .line 68
    .line 69
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    return-object p0
.end method
