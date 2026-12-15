.class public final Lail;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:I

.field final synthetic c:Laalt;


# direct methods
.method public constructor <init>(Laalt;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lail;->c:Laalt;

    .line 2
    .line 3
    const/4 p1, 0x2

    .line 4
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladci;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Lail;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lail;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    sget-object v1, Lacwf;->a:Lacwf;

    .line 4
    .line 5
    iget v2, v0, Lail;->b:I

    .line 6
    .line 7
    if-eqz v2, :cond_0

    .line 8
    .line 9
    iget-object v2, v0, Lail;->a:Ljava/lang/Object;

    .line 10
    .line 11
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    move-object/from16 v3, p1

    .line 15
    .line 16
    goto :goto_1

    .line 17
    :cond_0
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    iget-object v2, v0, Lail;->c:Laalt;

    .line 21
    .line 22
    iget-object v2, v2, Laalt;->g:Ljava/lang/Object;

    .line 23
    .line 24
    invoke-interface {v2}, Ladgf;->A()Ladfu;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    :goto_0
    iput-object v2, v0, Lail;->a:Ljava/lang/Object;

    .line 29
    .line 30
    const/4 v3, 0x1

    .line 31
    iput v3, v0, Lail;->b:I

    .line 32
    .line 33
    move-object v3, v2

    .line 34
    check-cast v3, Ladfu;

    .line 35
    .line 36
    invoke-virtual {v3, v0}, Ladfu;->a(Lacvx;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    if-eq v3, v1, :cond_11

    .line 41
    .line 42
    :goto_1
    check-cast v3, Ljava/lang/Boolean;

    .line 43
    .line 44
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 45
    .line 46
    .line 47
    move-result v3

    .line 48
    if-eqz v3, :cond_10

    .line 49
    .line 50
    move-object v3, v2

    .line 51
    check-cast v3, Ladfu;

    .line 52
    .line 53
    invoke-virtual {v3}, Ladfu;->b()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    iget-object v3, v0, Lail;->c:Laalt;

    .line 57
    .line 58
    iget-object v4, v3, Laalt;->b:Ljava/lang/Object;

    .line 59
    .line 60
    move-object v5, v4

    .line 61
    check-cast v5, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 62
    .line 63
    invoke-virtual {v5}, Ljava/util/concurrent/CopyOnWriteArrayList;->iterator()Ljava/util/Iterator;

    .line 64
    .line 65
    .line 66
    move-result-object v6

    .line 67
    const-string v7, "iterator(...)"

    .line 68
    .line 69
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    :goto_2
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 73
    .line 74
    .line 75
    move-result v7

    .line 76
    const/4 v9, 0x0

    .line 77
    if-eqz v7, :cond_4

    .line 78
    .line 79
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v7

    .line 83
    check-cast v7, Laiu;

    .line 84
    .line 85
    iget-object v10, v7, Laiu;->b:Lais;

    .line 86
    .line 87
    invoke-virtual {v10}, Lais;->a()Ljava/util/List;

    .line 88
    .line 89
    .line 90
    move-result-object v10

    .line 91
    iget-object v7, v7, Laiu;->c:Ljava/util/Map;

    .line 92
    .line 93
    invoke-interface {v7}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 94
    .line 95
    .line 96
    move-result-object v7

    .line 97
    invoke-interface {v7}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 98
    .line 99
    .line 100
    move-result-object v7

    .line 101
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 102
    .line 103
    .line 104
    move-result v11

    .line 105
    if-eqz v11, :cond_3

    .line 106
    .line 107
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    check-cast v0, Ljava/util/Map$Entry;

    .line 112
    .line 113
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object v1

    .line 117
    check-cast v1, Labm;

    .line 118
    .line 119
    iget v1, v1, Labm;->a:I

    .line 120
    .line 121
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    check-cast v0, Lajk;

    .line 126
    .line 127
    invoke-interface {v10}, Ljava/util/Collection;->isEmpty()Z

    .line 128
    .line 129
    .line 130
    move-result v2

    .line 131
    if-nez v2, :cond_2

    .line 132
    .line 133
    invoke-interface {v10}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 134
    .line 135
    .line 136
    move-result-object v2

    .line 137
    const/4 v8, 0x0

    .line 138
    :goto_3
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 139
    .line 140
    .line 141
    move-result v3

    .line 142
    if-eqz v3, :cond_2

    .line 143
    .line 144
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object v3

    .line 148
    check-cast v3, Labd;

    .line 149
    .line 150
    iget-object v3, v3, Labd;->a:Ljava/util/List;

    .line 151
    .line 152
    new-instance v4, Labm;

    .line 153
    .line 154
    invoke-direct {v4, v1}, Labm;-><init>(I)V

    .line 155
    .line 156
    .line 157
    invoke-interface {v3, v4}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 158
    .line 159
    .line 160
    move-result v3

    .line 161
    if-eqz v3, :cond_1

    .line 162
    .line 163
    add-int/lit8 v8, v8, 0x1

    .line 164
    .line 165
    if-gez v8, :cond_1

    .line 166
    .line 167
    invoke-static {}, Lzws;->ar()V

    .line 168
    .line 169
    .line 170
    :cond_1
    goto :goto_3

    .line 171
    :cond_2
    iget v1, v0, Lajk;->a:I

    .line 172
    .line 173
    iget-object v0, v0, Lajk;->b:Ladjb;

    .line 174
    .line 175
    throw v9

    .line 176
    :cond_3
    goto :goto_2

    .line 177
    :cond_4
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 178
    .line 179
    .line 180
    move-result-object v4

    .line 181
    const-wide/16 v10, 0x0

    .line 182
    .line 183
    :goto_4
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 184
    .line 185
    .line 186
    move-result v12

    .line 187
    if-eqz v12, :cond_c

    .line 188
    .line 189
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    move-result-object v12

    .line 193
    check-cast v12, Laiu;

    .line 194
    .line 195
    iget-object v13, v12, Laiu;->b:Lais;

    .line 196
    .line 197
    invoke-virtual {v13}, Lais;->a()Ljava/util/List;

    .line 198
    .line 199
    .line 200
    move-result-object v13

    .line 201
    invoke-interface {v13}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 202
    .line 203
    .line 204
    move-result-object v13

    .line 205
    const-wide/16 v14, 0x0

    .line 206
    .line 207
    :goto_5
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    .line 208
    .line 209
    .line 210
    move-result v16

    .line 211
    if-eqz v16, :cond_9

    .line 212
    .line 213
    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 214
    .line 215
    .line 216
    move-result-object v16

    .line 217
    move-object/from16 v6, v16

    .line 218
    .line 219
    check-cast v6, Labd;

    .line 220
    .line 221
    iget-object v6, v6, Labd;->a:Ljava/util/List;

    .line 222
    .line 223
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 224
    .line 225
    .line 226
    move-result-object v6

    .line 227
    :goto_6
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 228
    .line 229
    .line 230
    move-result v7

    .line 231
    if-eqz v7, :cond_8

    .line 232
    .line 233
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 234
    .line 235
    .line 236
    move-result-object v7

    .line 237
    check-cast v7, Labm;

    .line 238
    .line 239
    iget v7, v7, Labm;->a:I

    .line 240
    .line 241
    iget-object v8, v12, Laiu;->a:Labl;

    .line 242
    .line 243
    invoke-interface {v8, v7}, Labl;->b(I)Lzt;

    .line 244
    .line 245
    .line 246
    move-result-object v8

    .line 247
    if-eqz v8, :cond_5

    .line 248
    .line 249
    iget-object v8, v8, Lzt;->b:Ljava/util/List;

    .line 250
    .line 251
    invoke-interface {v8}, Ljava/util/List;->isEmpty()Z

    .line 252
    .line 253
    .line 254
    move-result v16

    .line 255
    if-eqz v16, :cond_6

    .line 256
    .line 257
    :cond_5
    move-object v0, v9

    .line 258
    goto :goto_7

    .line 259
    :cond_6
    iget-object v9, v12, Laiu;->c:Ljava/util/Map;

    .line 260
    .line 261
    new-instance v0, Labm;

    .line 262
    .line 263
    invoke-direct {v0, v7}, Labm;-><init>(I)V

    .line 264
    .line 265
    .line 266
    invoke-interface {v9, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 267
    .line 268
    .line 269
    move-result-object v0

    .line 270
    check-cast v0, Lajk;

    .line 271
    .line 272
    invoke-static {v8}, Lzws;->aM(Ljava/util/List;)Ljava/lang/Object;

    .line 273
    .line 274
    .line 275
    move-result-object v0

    .line 276
    check-cast v0, Laig;

    .line 277
    .line 278
    :goto_7
    if-eqz v0, :cond_7

    .line 279
    .line 280
    iget-object v7, v0, Laig;->b:Landroid/util/Size;

    .line 281
    .line 282
    iget v0, v0, Laig;->c:I

    .line 283
    .line 284
    invoke-virtual {v7}, Landroid/util/Size;->getWidth()I

    .line 285
    .line 286
    .line 287
    move-result v8

    .line 288
    invoke-virtual {v7}, Landroid/util/Size;->getHeight()I

    .line 289
    .line 290
    .line 291
    move-result v7

    .line 292
    invoke-static {v0, v8, v7}, Laki;->i(III)J

    .line 293
    .line 294
    .line 295
    move-result-wide v7

    .line 296
    add-long/2addr v14, v7

    .line 297
    :cond_7
    const/4 v9, 0x0

    .line 298
    goto :goto_6

    .line 299
    :cond_8
    goto :goto_5

    .line 300
    :cond_9
    const-wide/16 v17, 0x0

    .line 301
    .line 302
    invoke-virtual {v12}, Laiu;->o()J

    .line 303
    .line 304
    .line 305
    move-result-wide v6

    .line 306
    cmp-long v0, v6, v17

    .line 307
    .line 308
    if-lez v0, :cond_a

    .line 309
    .line 310
    invoke-virtual {v12}, Laiu;->o()J

    .line 311
    .line 312
    .line 313
    move-result-wide v6

    .line 314
    const-wide/16 v8, 0x3

    .line 315
    .line 316
    mul-long/2addr v6, v8

    .line 317
    invoke-virtual {v12}, Laiu;->o()J

    .line 318
    .line 319
    .line 320
    move-result-wide v8

    .line 321
    cmp-long v0, v8, v17

    .line 322
    .line 323
    if-lez v0, :cond_b

    .line 324
    .line 325
    iget-object v0, v12, Laiu;->e:Lya;

    .line 326
    .line 327
    iget v0, v12, Laiu;->d:I

    .line 328
    .line 329
    const-wide v19, 0x3fffffffffffffffL    # 1.9999999999999998

    .line 330
    .line 331
    .line 332
    .line 333
    .line 334
    div-long v8, v19, v8

    .line 335
    .line 336
    long-to-int v8, v8

    .line 337
    const/4 v9, 0x2

    .line 338
    invoke-static {v8, v9, v0}, Lacyo;->u(III)I

    .line 339
    .line 340
    .line 341
    move-result v0

    .line 342
    invoke-virtual {v12}, Laiu;->o()J

    .line 343
    .line 344
    .line 345
    move-result-wide v8

    .line 346
    int-to-long v12, v0

    .line 347
    mul-long/2addr v8, v12

    .line 348
    add-long/2addr v14, v6

    .line 349
    add-long/2addr v14, v8

    .line 350
    :cond_a
    add-long/2addr v10, v14

    .line 351
    const/4 v9, 0x0

    .line 352
    goto/16 :goto_4

    .line 353
    .line 354
    :cond_b
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 355
    .line 356
    const-string v1, "Check failed."

    .line 357
    .line 358
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 359
    .line 360
    .line 361
    throw v0

    .line 362
    :cond_c
    const-wide/16 v17, 0x0

    .line 363
    .line 364
    cmp-long v0, v10, v17

    .line 365
    .line 366
    if-lez v0, :cond_f

    .line 367
    .line 368
    iget-object v0, v3, Laalt;->a:Ljava/lang/Object;

    .line 369
    .line 370
    check-cast v0, Lya;

    .line 371
    .line 372
    invoke-virtual {v0, v10, v11}, Lya;->b(J)Z

    .line 373
    .line 374
    .line 375
    move-result v4

    .line 376
    if-nez v4, :cond_f

    .line 377
    .line 378
    invoke-virtual {v0, v10, v11}, Lya;->b(J)Z

    .line 379
    .line 380
    .line 381
    move-result v0

    .line 382
    if-nez v0, :cond_f

    .line 383
    .line 384
    invoke-virtual {v5}, Ljava/util/concurrent/CopyOnWriteArrayList;->size()I

    .line 385
    .line 386
    .line 387
    move-result v0

    .line 388
    if-eqz v0, :cond_f

    .line 389
    .line 390
    iget-object v4, v3, Laalt;->c:Ljava/lang/Object;

    .line 391
    .line 392
    check-cast v4, Ladbg;

    .line 393
    .line 394
    iget-object v4, v4, Ladbg;->a:Ljava/lang/Object;

    .line 395
    .line 396
    check-cast v4, Laiu;

    .line 397
    .line 398
    const/4 v8, 0x0

    .line 399
    :goto_8
    if-ge v8, v0, :cond_e

    .line 400
    .line 401
    iget-object v6, v3, Laalt;->d:Ljava/lang/Object;

    .line 402
    .line 403
    check-cast v6, Ladbe;

    .line 404
    .line 405
    invoke-virtual {v6}, Ladbe;->b()I

    .line 406
    .line 407
    .line 408
    move-result v6

    .line 409
    invoke-static {v5, v6, v0}, Lagq;->f(Ljava/util/concurrent/CopyOnWriteArrayList;II)Ljava/lang/Object;

    .line 410
    .line 411
    .line 412
    move-result-object v6

    .line 413
    check-cast v6, Laiu;

    .line 414
    .line 415
    if-eqz v6, :cond_d

    .line 416
    .line 417
    invoke-static {v6, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 418
    .line 419
    .line 420
    move-result v7

    .line 421
    if-nez v7, :cond_d

    .line 422
    .line 423
    invoke-virtual {v6}, Laiu;->p()V

    .line 424
    .line 425
    .line 426
    :cond_d
    add-int/lit8 v8, v8, 0x1

    .line 427
    .line 428
    goto :goto_8

    .line 429
    :cond_e
    if-eqz v4, :cond_f

    .line 430
    .line 431
    invoke-virtual {v5, v4}, Ljava/util/concurrent/CopyOnWriteArrayList;->contains(Ljava/lang/Object;)Z

    .line 432
    .line 433
    .line 434
    move-result v0

    .line 435
    if-eqz v0, :cond_f

    .line 436
    .line 437
    invoke-virtual {v4}, Laiu;->p()V

    .line 438
    .line 439
    .line 440
    :cond_f
    move-object/from16 v0, p0

    .line 441
    .line 442
    goto/16 :goto_0

    .line 443
    .line 444
    :cond_10
    sget-object v1, Lactx;->a:Lactx;

    .line 445
    .line 446
    :cond_11
    return-object v1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 0

    .line 1
    new-instance p1, Lail;

    .line 2
    .line 3
    iget-object p0, p0, Lail;->c:Laalt;

    .line 4
    .line 5
    invoke-direct {p1, p0, p2}, Lail;-><init>(Laalt;Lacvx;)V

    .line 6
    .line 7
    .line 8
    return-object p1
.end method
