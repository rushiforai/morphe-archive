.class public final Lzqf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Llub;


# instance fields
.field public final a:Llub;

.field public final b:Lzqj;

.field private final c:Ljava/util/concurrent/Executor;

.field private final d:Lzrr;

.field private e:Ljava/util/Deque;

.field private final f:I


# direct methods
.method public constructor <init>(Landroid/content/Context;Ljava/util/concurrent/Executor;Lzrr;Llub;ILzrj;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lzqf;->e:Ljava/util/Deque;

    .line 6
    .line 7
    new-instance v0, Lycn;

    .line 8
    .line 9
    invoke-direct {v0, p2}, Lycn;-><init>(Ljava/util/concurrent/Executor;)V

    .line 10
    .line 11
    .line 12
    iput-object v0, p0, Lzqf;->c:Ljava/util/concurrent/Executor;

    .line 13
    .line 14
    new-instance p2, Lzqj;

    .line 15
    .line 16
    iget v0, p3, Lzrr;->b:I

    .line 17
    .line 18
    and-int/lit8 v0, v0, 0x8

    .line 19
    .line 20
    if-eqz v0, :cond_1

    .line 21
    .line 22
    iget-object v0, p3, Lzrr;->e:Lzrt;

    .line 23
    .line 24
    if-nez v0, :cond_0

    .line 25
    .line 26
    sget-object v0, Lzrt;->a:Lzrt;

    .line 27
    .line 28
    :cond_0
    iget-object v0, v0, Lzrt;->c:Lzrp;

    .line 29
    .line 30
    if-nez v0, :cond_3

    .line 31
    .line 32
    sget-object v0, Lzrp;->a:Lzrp;

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    iget-object v0, p3, Lzrr;->c:Lzrs;

    .line 36
    .line 37
    if-nez v0, :cond_2

    .line 38
    .line 39
    sget-object v0, Lzrs;->a:Lzrs;

    .line 40
    .line 41
    :cond_2
    iget-object v0, v0, Lzrs;->b:Lzrp;

    .line 42
    .line 43
    if-nez v0, :cond_3

    .line 44
    .line 45
    sget-object v0, Lzrp;->a:Lzrp;

    .line 46
    .line 47
    :cond_3
    :goto_0
    invoke-direct {p2, p1, v0, p6}, Lzqj;-><init>(Landroid/content/Context;Lzrp;Lzrj;)V

    .line 48
    .line 49
    .line 50
    iput-object p2, p0, Lzqf;->b:Lzqj;

    .line 51
    .line 52
    iput-object p3, p0, Lzqf;->d:Lzrr;

    .line 53
    .line 54
    iput-object p4, p0, Lzqf;->a:Llub;

    .line 55
    .line 56
    iput p5, p0, Lzqf;->f:I

    .line 57
    .line 58
    return-void
.end method

.method private final d()Z
    .locals 11

    .line 1
    new-instance v0, Lyco;

    .line 2
    .line 3
    invoke-direct {v0}, Lyco;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Lzqe;

    .line 7
    .line 8
    invoke-direct {v1, p0, v0}, Lzqe;-><init>(Lzqf;Lyco;)V

    .line 9
    .line 10
    .line 11
    iget-object v2, p0, Lzqf;->a:Llub;

    .line 12
    .line 13
    invoke-interface {v2, v1}, Llub;->a(Llua;)V

    .line 14
    .line 15
    .line 16
    :try_start_0
    invoke-virtual {v0}, Lxzq;->r()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    check-cast v0, Lwrk;
    :try_end_0
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_1

    .line 21
    .line 22
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    const/4 v2, 0x1

    .line 27
    if-eqz v1, :cond_f

    .line 28
    .line 29
    :try_start_1
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    check-cast v0, [B

    .line 34
    .line 35
    sget-object v1, Laawt;->a:Laawt;

    .line 36
    .line 37
    sget-object v3, Laeip;->a:Laeip;

    .line 38
    .line 39
    invoke-static {v3, v0, v1}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    check-cast v0, Laeip;
    :try_end_1
    .catch Laaya; {:try_start_1 .. :try_end_1} :catch_0

    .line 44
    .line 45
    iget-object p0, p0, Lzqf;->b:Lzqj;

    .line 46
    .line 47
    new-instance v1, Landroid/content/ContentValues;

    .line 48
    .line 49
    invoke-direct {v1}, Landroid/content/ContentValues;-><init>()V

    .line 50
    .line 51
    .line 52
    iget-object v0, v0, Laeip;->c:Laeiu;

    .line 53
    .line 54
    if-nez v0, :cond_0

    .line 55
    .line 56
    sget-object v0, Laeiu;->a:Laeiu;

    .line 57
    .line 58
    :cond_0
    iget-object v0, v0, Laeiu;->b:Laayf;

    .line 59
    .line 60
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 73
    .line 74
    .line 75
    move-result v3

    .line 76
    const/4 v4, 0x0

    .line 77
    if-eqz v3, :cond_d

    .line 78
    .line 79
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v3

    .line 83
    check-cast v3, Ljava/util/Map$Entry;

    .line 84
    .line 85
    invoke-interface {v3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object v5

    .line 89
    check-cast v5, Ljava/lang/String;

    .line 90
    .line 91
    iget-object v6, p0, Lzqj;->c:Lxaf;

    .line 92
    .line 93
    invoke-virtual {v6, v5}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 94
    .line 95
    .line 96
    move-result v6

    .line 97
    const/4 v7, 0x3

    .line 98
    const/4 v8, 0x2

    .line 99
    if-eqz v6, :cond_a

    .line 100
    .line 101
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object v3

    .line 105
    check-cast v3, Laeir;

    .line 106
    .line 107
    invoke-virtual {v1, v5}, Landroid/content/ContentValues;->containsKey(Ljava/lang/String;)Z

    .line 108
    .line 109
    .line 110
    move-result v6

    .line 111
    xor-int/2addr v6, v2

    .line 112
    const-string v9, "Column name `%s` already present in the specified contentValues."

    .line 113
    .line 114
    invoke-static {v6, v9, v5}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 115
    .line 116
    .line 117
    iget v6, v3, Laeir;->b:I

    .line 118
    .line 119
    invoke-static {v6}, Laeiq;->a(I)Laeiq;

    .line 120
    .line 121
    .line 122
    move-result-object v6

    .line 123
    invoke-virtual {v6}, Laeiq;->ordinal()I

    .line 124
    .line 125
    .line 126
    move-result v6

    .line 127
    if-eqz v6, :cond_7

    .line 128
    .line 129
    if-eq v6, v2, :cond_4

    .line 130
    .line 131
    if-ne v6, v8, :cond_3

    .line 132
    .line 133
    iget v6, v3, Laeir;->b:I

    .line 134
    .line 135
    if-ne v6, v7, :cond_1

    .line 136
    .line 137
    iget-object v3, v3, Laeir;->c:Ljava/lang/Object;

    .line 138
    .line 139
    check-cast v3, Laeiw;

    .line 140
    .line 141
    goto :goto_1

    .line 142
    :cond_1
    sget-object v3, Laeiw;->a:Laeiw;

    .line 143
    .line 144
    :goto_1
    iget-object v6, v3, Laeiw;->b:Laaxo;

    .line 145
    .line 146
    invoke-interface {v6}, Laaxo;->size()I

    .line 147
    .line 148
    .line 149
    move-result v6

    .line 150
    if-ne v6, v2, :cond_2

    .line 151
    .line 152
    move v6, v2

    .line 153
    goto :goto_2

    .line 154
    :cond_2
    move v6, v4

    .line 155
    :goto_2
    iget-object v7, v3, Laeiw;->b:Laaxo;

    .line 156
    .line 157
    invoke-interface {v7}, Laaxo;->size()I

    .line 158
    .line 159
    .line 160
    move-result v7

    .line 161
    const-string v8, "Expected %s to be scalar, but int64_list.value count was: %d"

    .line 162
    .line 163
    invoke-static {v6, v8, v7}, Lwcs;->bk(ZLjava/lang/String;I)V

    .line 164
    .line 165
    .line 166
    iget-object v3, v3, Laeiw;->b:Laaxo;

    .line 167
    .line 168
    invoke-interface {v3, v4}, Laaxo;->a(I)J

    .line 169
    .line 170
    .line 171
    move-result-wide v3

    .line 172
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 173
    .line 174
    .line 175
    move-result-object v3

    .line 176
    invoke-virtual {v1, v5, v3}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/Long;)V

    .line 177
    .line 178
    .line 179
    goto/16 :goto_8

    .line 180
    .line 181
    :cond_3
    new-instance p0, Ljava/lang/AssertionError;

    .line 182
    .line 183
    invoke-direct {p0}, Ljava/lang/AssertionError;-><init>()V

    .line 184
    .line 185
    .line 186
    throw p0

    .line 187
    :cond_4
    iget v6, v3, Laeir;->b:I

    .line 188
    .line 189
    if-ne v6, v8, :cond_5

    .line 190
    .line 191
    iget-object v3, v3, Laeir;->c:Ljava/lang/Object;

    .line 192
    .line 193
    check-cast v3, Laeiv;

    .line 194
    .line 195
    goto :goto_3

    .line 196
    :cond_5
    sget-object v3, Laeiv;->a:Laeiv;

    .line 197
    .line 198
    :goto_3
    iget-object v6, v3, Laeiv;->b:Laaxk;

    .line 199
    .line 200
    invoke-interface {v6}, Laaxk;->size()I

    .line 201
    .line 202
    .line 203
    move-result v6

    .line 204
    if-ne v6, v2, :cond_6

    .line 205
    .line 206
    move v6, v2

    .line 207
    goto :goto_4

    .line 208
    :cond_6
    move v6, v4

    .line 209
    :goto_4
    iget-object v7, v3, Laeiv;->b:Laaxk;

    .line 210
    .line 211
    invoke-interface {v7}, Laaxk;->size()I

    .line 212
    .line 213
    .line 214
    move-result v7

    .line 215
    const-string v8, "Expected %s to be scalar, but float_list.value count was: %d"

    .line 216
    .line 217
    invoke-static {v6, v8, v7}, Lwcs;->bk(ZLjava/lang/String;I)V

    .line 218
    .line 219
    .line 220
    iget-object v3, v3, Laeiv;->b:Laaxk;

    .line 221
    .line 222
    invoke-interface {v3, v4}, Laaxk;->d(I)F

    .line 223
    .line 224
    .line 225
    move-result v3

    .line 226
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 227
    .line 228
    .line 229
    move-result-object v3

    .line 230
    invoke-virtual {v1, v5, v3}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/Float;)V

    .line 231
    .line 232
    .line 233
    goto/16 :goto_8

    .line 234
    .line 235
    :cond_7
    iget v6, v3, Laeir;->b:I

    .line 236
    .line 237
    if-ne v6, v2, :cond_8

    .line 238
    .line 239
    iget-object v3, v3, Laeir;->c:Ljava/lang/Object;

    .line 240
    .line 241
    check-cast v3, Laeio;

    .line 242
    .line 243
    goto :goto_5

    .line 244
    :cond_8
    sget-object v3, Laeio;->a:Laeio;

    .line 245
    .line 246
    :goto_5
    iget-object v6, v3, Laeio;->b:Laaxu;

    .line 247
    .line 248
    invoke-interface {v6}, Laaxu;->size()I

    .line 249
    .line 250
    .line 251
    move-result v6

    .line 252
    if-ne v6, v2, :cond_9

    .line 253
    .line 254
    move v6, v2

    .line 255
    goto :goto_6

    .line 256
    :cond_9
    move v6, v4

    .line 257
    :goto_6
    iget-object v7, v3, Laeio;->b:Laaxu;

    .line 258
    .line 259
    invoke-interface {v7}, Laaxu;->size()I

    .line 260
    .line 261
    .line 262
    move-result v7

    .line 263
    const-string v8, "Expected %s to be scalar, but bytes_list.value count was: %d"

    .line 264
    .line 265
    invoke-static {v6, v8, v7}, Lwcs;->bk(ZLjava/lang/String;I)V

    .line 266
    .line 267
    .line 268
    iget-object v3, v3, Laeio;->b:Laaxu;

    .line 269
    .line 270
    invoke-interface {v3, v4}, Laaxu;->get(I)Ljava/lang/Object;

    .line 271
    .line 272
    .line 273
    move-result-object v3

    .line 274
    check-cast v3, Laawg;

    .line 275
    .line 276
    invoke-virtual {v3}, Laawg;->A()[B

    .line 277
    .line 278
    .line 279
    move-result-object v3

    .line 280
    invoke-virtual {v1, v5, v3}, Landroid/content/ContentValues;->put(Ljava/lang/String;[B)V

    .line 281
    .line 282
    .line 283
    goto/16 :goto_8

    .line 284
    .line 285
    :cond_a
    iget-object v6, p0, Lzqj;->d:Ljava/util/Map;

    .line 286
    .line 287
    invoke-interface {v6, v5}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 288
    .line 289
    .line 290
    move-result v9

    .line 291
    if-eqz v9, :cond_c

    .line 292
    .line 293
    iget-object v9, p0, Lzqj;->e:Ljava/util/Map;

    .line 294
    .line 295
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 296
    .line 297
    .line 298
    move-result-object v3

    .line 299
    check-cast v3, Laeir;

    .line 300
    .line 301
    invoke-interface {v6, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 302
    .line 303
    .line 304
    move-result-object v6

    .line 305
    check-cast v6, Lzvz;

    .line 306
    .line 307
    sget-object v10, Lzqw;->a:Lzqw;

    .line 308
    .line 309
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    .line 310
    .line 311
    .line 312
    move-result-object v10

    .line 313
    invoke-virtual {v6}, Lzvz;->ordinal()I

    .line 314
    .line 315
    .line 316
    move-result v6

    .line 317
    packed-switch v6, :pswitch_data_0

    .line 318
    .line 319
    .line 320
    goto/16 :goto_7

    .line 321
    .line 322
    :pswitch_0
    sget-object v4, Lzqv;->a:Lzqv;

    .line 323
    .line 324
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 325
    .line 326
    .line 327
    move-result-object v4

    .line 328
    invoke-static {v3}, Lzvx;->k(Laeir;)Laawg;

    .line 329
    .line 330
    .line 331
    move-result-object v3

    .line 332
    invoke-virtual {v3}, Laawg;->w()Ljava/lang/String;

    .line 333
    .line 334
    .line 335
    move-result-object v3

    .line 336
    invoke-virtual {v4, v3}, Laawz;->cB(Ljava/lang/String;)V

    .line 337
    .line 338
    .line 339
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 340
    .line 341
    .line 342
    move-result-object v3

    .line 343
    check-cast v3, Lzqv;

    .line 344
    .line 345
    invoke-virtual {v10}, Laawz;->O()V

    .line 346
    .line 347
    .line 348
    iget-object v4, v10, Laawz;->b:Laaxe;

    .line 349
    .line 350
    check-cast v4, Lzqw;

    .line 351
    .line 352
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 353
    .line 354
    .line 355
    iput-object v3, v4, Lzqw;->c:Ljava/lang/Object;

    .line 356
    .line 357
    const/4 v3, 0x6

    .line 358
    iput v3, v4, Lzqw;->b:I

    .line 359
    .line 360
    goto/16 :goto_7

    .line 361
    .line 362
    :pswitch_1
    sget-object v4, Lzqq;->a:Lzqq;

    .line 363
    .line 364
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 365
    .line 366
    .line 367
    move-result-object v4

    .line 368
    invoke-static {v3}, Lzvx;->k(Laeir;)Laawg;

    .line 369
    .line 370
    .line 371
    move-result-object v3

    .line 372
    invoke-virtual {v4, v3}, Laawz;->cw(Laawg;)V

    .line 373
    .line 374
    .line 375
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 376
    .line 377
    .line 378
    move-result-object v3

    .line 379
    check-cast v3, Lzqq;

    .line 380
    .line 381
    invoke-virtual {v10}, Laawz;->O()V

    .line 382
    .line 383
    .line 384
    iget-object v4, v10, Laawz;->b:Laaxe;

    .line 385
    .line 386
    check-cast v4, Lzqw;

    .line 387
    .line 388
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 389
    .line 390
    .line 391
    iput-object v3, v4, Lzqw;->c:Ljava/lang/Object;

    .line 392
    .line 393
    const/4 v3, 0x7

    .line 394
    iput v3, v4, Lzqw;->b:I

    .line 395
    .line 396
    goto/16 :goto_7

    .line 397
    .line 398
    :pswitch_2
    sget-object v4, Lzqr;->a:Lzqr;

    .line 399
    .line 400
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 401
    .line 402
    .line 403
    move-result-object v4

    .line 404
    invoke-static {v3}, Lzvx;->i(Laeir;)F

    .line 405
    .line 406
    .line 407
    move-result v3

    .line 408
    float-to-double v6, v3

    .line 409
    invoke-virtual {v4, v6, v7}, Laawz;->cx(D)V

    .line 410
    .line 411
    .line 412
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 413
    .line 414
    .line 415
    move-result-object v3

    .line 416
    check-cast v3, Lzqr;

    .line 417
    .line 418
    invoke-virtual {v10}, Laawz;->O()V

    .line 419
    .line 420
    .line 421
    iget-object v4, v10, Laawz;->b:Laaxe;

    .line 422
    .line 423
    check-cast v4, Lzqw;

    .line 424
    .line 425
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 426
    .line 427
    .line 428
    iput-object v3, v4, Lzqw;->c:Ljava/lang/Object;

    .line 429
    .line 430
    const/4 v3, 0x5

    .line 431
    iput v3, v4, Lzqw;->b:I

    .line 432
    .line 433
    goto/16 :goto_7

    .line 434
    .line 435
    :pswitch_3
    sget-object v4, Lzqs;->a:Lzqs;

    .line 436
    .line 437
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 438
    .line 439
    .line 440
    move-result-object v4

    .line 441
    invoke-static {v3}, Lzvx;->i(Laeir;)F

    .line 442
    .line 443
    .line 444
    move-result v3

    .line 445
    invoke-virtual {v4, v3}, Laawz;->cy(F)V

    .line 446
    .line 447
    .line 448
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 449
    .line 450
    .line 451
    move-result-object v3

    .line 452
    check-cast v3, Lzqs;

    .line 453
    .line 454
    invoke-virtual {v10}, Laawz;->O()V

    .line 455
    .line 456
    .line 457
    iget-object v4, v10, Laawz;->b:Laaxe;

    .line 458
    .line 459
    check-cast v4, Lzqw;

    .line 460
    .line 461
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 462
    .line 463
    .line 464
    iput-object v3, v4, Lzqw;->c:Ljava/lang/Object;

    .line 465
    .line 466
    const/4 v3, 0x4

    .line 467
    iput v3, v4, Lzqw;->b:I

    .line 468
    .line 469
    goto :goto_7

    .line 470
    :pswitch_4
    sget-object v6, Lzqp;->a:Lzqp;

    .line 471
    .line 472
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 473
    .line 474
    .line 475
    move-result-object v6

    .line 476
    invoke-static {v3}, Lzvx;->j(Laeir;)I

    .line 477
    .line 478
    .line 479
    move-result v3

    .line 480
    if-ne v3, v2, :cond_b

    .line 481
    .line 482
    move v4, v2

    .line 483
    :cond_b
    invoke-virtual {v6, v4}, Laawz;->cv(Z)V

    .line 484
    .line 485
    .line 486
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 487
    .line 488
    .line 489
    move-result-object v3

    .line 490
    check-cast v3, Lzqp;

    .line 491
    .line 492
    invoke-virtual {v10}, Laawz;->O()V

    .line 493
    .line 494
    .line 495
    iget-object v4, v10, Laawz;->b:Laaxe;

    .line 496
    .line 497
    check-cast v4, Lzqw;

    .line 498
    .line 499
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 500
    .line 501
    .line 502
    iput-object v3, v4, Lzqw;->c:Ljava/lang/Object;

    .line 503
    .line 504
    iput v7, v4, Lzqw;->b:I

    .line 505
    .line 506
    goto :goto_7

    .line 507
    :pswitch_5
    sget-object v4, Lzqu;->a:Lzqu;

    .line 508
    .line 509
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 510
    .line 511
    .line 512
    move-result-object v4

    .line 513
    invoke-static {v3}, Lzvx;->j(Laeir;)I

    .line 514
    .line 515
    .line 516
    move-result v3

    .line 517
    int-to-long v6, v3

    .line 518
    invoke-virtual {v4, v6, v7}, Laawz;->cA(J)V

    .line 519
    .line 520
    .line 521
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 522
    .line 523
    .line 524
    move-result-object v3

    .line 525
    check-cast v3, Lzqu;

    .line 526
    .line 527
    invoke-virtual {v10}, Laawz;->O()V

    .line 528
    .line 529
    .line 530
    iget-object v4, v10, Laawz;->b:Laaxe;

    .line 531
    .line 532
    check-cast v4, Lzqw;

    .line 533
    .line 534
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 535
    .line 536
    .line 537
    iput-object v3, v4, Lzqw;->c:Ljava/lang/Object;

    .line 538
    .line 539
    iput v8, v4, Lzqw;->b:I

    .line 540
    .line 541
    goto :goto_7

    .line 542
    :pswitch_6
    sget-object v4, Lzqt;->a:Lzqt;

    .line 543
    .line 544
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 545
    .line 546
    .line 547
    move-result-object v4

    .line 548
    invoke-static {v3}, Lzvx;->j(Laeir;)I

    .line 549
    .line 550
    .line 551
    move-result v3

    .line 552
    invoke-virtual {v4, v3}, Laawz;->cz(I)V

    .line 553
    .line 554
    .line 555
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 556
    .line 557
    .line 558
    move-result-object v3

    .line 559
    check-cast v3, Lzqt;

    .line 560
    .line 561
    invoke-virtual {v10}, Laawz;->O()V

    .line 562
    .line 563
    .line 564
    iget-object v4, v10, Laawz;->b:Laaxe;

    .line 565
    .line 566
    check-cast v4, Lzqw;

    .line 567
    .line 568
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 569
    .line 570
    .line 571
    iput-object v3, v4, Lzqw;->c:Ljava/lang/Object;

    .line 572
    .line 573
    iput v2, v4, Lzqw;->b:I

    .line 574
    .line 575
    goto :goto_7

    .line 576
    :pswitch_7
    new-instance p0, Ljava/lang/AssertionError;

    .line 577
    .line 578
    invoke-direct {p0}, Ljava/lang/AssertionError;-><init>()V

    .line 579
    .line 580
    .line 581
    throw p0

    .line 582
    :goto_7
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 583
    .line 584
    .line 585
    move-result-object v3

    .line 586
    check-cast v3, Lzqw;

    .line 587
    .line 588
    invoke-interface {v9, v5, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 589
    .line 590
    .line 591
    :cond_c
    :goto_8
    goto/16 :goto_0

    .line 592
    .line 593
    :cond_d
    iget-object v0, p0, Lzqj;->b:Lzru;

    .line 594
    .line 595
    iget-object v2, v0, Lzru;->d:Ljava/lang/String;

    .line 596
    .line 597
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 598
    .line 599
    .line 600
    move-result v2

    .line 601
    if-nez v2, :cond_e

    .line 602
    .line 603
    iget-object v2, v0, Lzru;->d:Ljava/lang/String;

    .line 604
    .line 605
    const-string v3, "Outis"

    .line 606
    .line 607
    invoke-virtual {v1, v2, v3}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 608
    .line 609
    .line 610
    :cond_e
    iget-object p0, p0, Lzqj;->a:Landroid/database/sqlite/SQLiteOpenHelper;

    .line 611
    .line 612
    invoke-virtual {p0}, Landroid/database/sqlite/SQLiteOpenHelper;->getWritableDatabase()Landroid/database/sqlite/SQLiteDatabase;

    .line 613
    .line 614
    .line 615
    move-result-object p0

    .line 616
    iget-object v0, v0, Lzru;->b:Ljava/lang/String;

    .line 617
    .line 618
    const/4 v2, 0x0

    .line 619
    invoke-virtual {p0, v0, v2, v1}, Landroid/database/sqlite/SQLiteDatabase;->insertOrThrow(Ljava/lang/String;Ljava/lang/String;Landroid/content/ContentValues;)J

    .line 620
    .line 621
    .line 622
    move v2, v4

    .line 623
    :cond_f
    return v2

    .line 624
    :catch_0
    move-exception p0

    .line 625
    new-instance v0, Lzqc;

    .line 626
    .line 627
    invoke-direct {v0, p0}, Lzqc;-><init>(Laaya;)V

    .line 628
    .line 629
    .line 630
    throw v0

    .line 631
    :catch_1
    move-exception p0

    .line 632
    invoke-virtual {p0}, Ljava/util/concurrent/ExecutionException;->getCause()Ljava/lang/Throwable;

    .line 633
    .line 634
    .line 635
    move-result-object v0

    .line 636
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 637
    .line 638
    .line 639
    move-result-object v0

    .line 640
    check-cast v0, Lzqg;

    .line 641
    .line 642
    iget v1, v0, Lzqd;->a:I

    .line 643
    .line 644
    new-instance v2, Lzqg;

    .line 645
    .line 646
    invoke-virtual {v0}, Lzqg;->getMessage()Ljava/lang/String;

    .line 647
    .line 648
    .line 649
    move-result-object v0

    .line 650
    invoke-direct {v2, v1, v0, p0}, Lzqg;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 651
    .line 652
    .line 653
    throw v2

    .line 654
    nop

    .line 655
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
        :pswitch_7
    .end packed-switch
.end method


# virtual methods
.method public final a(Llua;)V
    .locals 3

    .line 1
    new-instance v0, Lysi;

    .line 2
    .line 3
    const/16 v1, 0x10

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, p0, p1, v1, v2}, Lysi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lzqf;->c:Ljava/util/concurrent/Executor;

    .line 10
    .line 11
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final b(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic c(Llua;)V
    .locals 27

    move-object/from16 v0, p0

    .line 1
    iget-object v2, v0, Lzqf;->e:Ljava/util/Deque;

    if-nez v2, :cond_41

    :goto_0
    :try_start_0
    invoke-direct {v0}, Lzqf;->d()Z

    move-result v2

    if-eqz v2, :cond_40

    new-instance v2, Ljava/util/ArrayDeque;

    .line 2
    invoke-direct {v2}, Ljava/util/ArrayDeque;-><init>()V

    iput-object v2, v0, Lzqf;->e:Ljava/util/Deque;

    iget v2, v0, Lzqf;->f:I
    :try_end_0
    .catch Lzqd; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_0 .. :try_end_0} :catch_0

    add-int/lit8 v2, v2, -0x2

    const-string v3, "Unsupported column type for column `%s`: %d"

    const/4 v4, -0x1

    if-eq v2, v4, :cond_34

    if-eqz v2, :cond_34

    :try_start_1
    iget-object v2, v0, Lzqf;->d:Lzrr;

    iget-object v10, v2, Lzrr;->e:Lzrt;

    if-nez v10, :cond_0

    .line 3
    sget-object v10, Lzrt;->a:Lzrt;

    :cond_0
    iget-object v10, v10, Lzrt;->b:Laayf;

    .line 4
    invoke-static {v10}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    move-result-object v10

    iget-object v0, v0, Lzqf;->b:Lzqj;

    iget-object v2, v2, Lzrr;->f:Laayf;

    .line 5
    invoke-static {v2}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    move-result-object v2

    .line 6
    sget-object v11, Lzqx;->a:Lzqx;

    .line 7
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    move-result-object v11

    new-instance v12, Ljava/util/HashMap;

    .line 8
    invoke-direct {v12}, Ljava/util/HashMap;-><init>()V

    .line 9
    invoke-interface {v10}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    move-result-object v10

    invoke-interface {v10}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v10

    const/4 v13, 0x0

    :goto_1
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    move-result v14

    if-eqz v14, :cond_32

    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v14

    check-cast v14, Ljava/util/Map$Entry;

    .line 10
    invoke-interface {v14}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Ljava/lang/String;

    .line 11
    invoke-interface {v14}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v14

    check-cast v14, Lzrs;

    const/16 v16, 0x0

    iget-object v8, v14, Lzrs;->d:Laaxu;

    iget-object v14, v14, Lzrs;->c:Ljava/lang/String;

    .line 12
    invoke-virtual {v0, v14}, Lzqj;->a(Ljava/lang/String;)Landroid/database/Cursor;

    move-result-object v14
    :try_end_1
    .catch Lzqd; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_1 .. :try_end_1} :catch_0

    :try_start_2
    new-instance v4, Ljava/lang/StringBuilder;

    .line 13
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v4, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const/16 v9, 0x2f

    invoke-virtual {v4, v9}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    iget-object v9, v0, Lzqj;->d:Ljava/util/Map;

    iget-object v7, v0, Lzqj;->e:Ljava/util/Map;

    new-instance v6, Ljava/util/HashMap;

    .line 14
    invoke-direct {v6}, Ljava/util/HashMap;-><init>()V

    .line 15
    invoke-interface {v14}, Landroid/database/Cursor;->getCount()I

    move-result v5
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    move-object/from16 v20, v7

    const-string v7, "Unspecified type for column `%s`"

    if-nez v5, :cond_3

    .line 16
    :try_start_3
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v5

    :goto_2
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    move-result v8

    if-eqz v8, :cond_2

    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Lzro;

    iget-object v9, v8, Lzro;->b:Ljava/lang/String;

    move-object/from16 v20, v5

    invoke-static {v9}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v4, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    .line 17
    sget-object v21, Lzqw;->a:Lzqw;

    move-object/from16 v22, v9

    .line 18
    invoke-virtual/range {v21 .. v21}, Laaxe;->n()Laawz;

    move-result-object v9

    iget v8, v8, Lzro;->c:I

    invoke-static {v8}, Lzvz;->b(I)Lzvz;

    move-result-object v8

    if-nez v8, :cond_1

    sget-object v8, Lzvz;->i:Lzvz;

    .line 19
    :cond_1
    invoke-virtual {v8}, Lzvz;->ordinal()I

    move-result v8

    packed-switch v8, :pswitch_data_0

    move-object/from16 v21, v10

    goto/16 :goto_3

    .line 20
    :pswitch_0
    sget-object v8, Lzqv;->a:Lzqv;

    .line 21
    invoke-virtual {v9}, Laawz;->O()V

    move-object/from16 v21, v10

    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 22
    check-cast v10, Lzqw;

    .line 23
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v8, v10, Lzqw;->c:Ljava/lang/Object;

    const/4 v8, 0x6

    iput v8, v10, Lzqw;->b:I

    goto/16 :goto_3

    :pswitch_1
    move-object/from16 v21, v10

    .line 24
    sget-object v8, Lzqq;->a:Lzqq;

    .line 25
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 26
    check-cast v10, Lzqw;

    .line 27
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v8, v10, Lzqw;->c:Ljava/lang/Object;

    const/4 v8, 0x7

    iput v8, v10, Lzqw;->b:I

    goto/16 :goto_3

    :pswitch_2
    move-object/from16 v21, v10

    .line 28
    sget-object v8, Lzqr;->a:Lzqr;

    .line 29
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 30
    check-cast v10, Lzqw;

    .line 31
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v8, v10, Lzqw;->c:Ljava/lang/Object;

    const/4 v8, 0x5

    iput v8, v10, Lzqw;->b:I

    goto :goto_3

    :pswitch_3
    move-object/from16 v21, v10

    .line 32
    sget-object v8, Lzqs;->a:Lzqs;

    .line 33
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 34
    check-cast v10, Lzqw;

    .line 35
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v8, v10, Lzqw;->c:Ljava/lang/Object;

    const/4 v8, 0x4

    iput v8, v10, Lzqw;->b:I

    goto :goto_3

    :pswitch_4
    move-object/from16 v21, v10

    .line 36
    sget-object v8, Lzqp;->a:Lzqp;

    .line 37
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 38
    check-cast v10, Lzqw;

    .line 39
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v8, v10, Lzqw;->c:Ljava/lang/Object;

    const/4 v8, 0x3

    iput v8, v10, Lzqw;->b:I

    goto :goto_3

    :pswitch_5
    move-object/from16 v21, v10

    .line 40
    sget-object v8, Lzqu;->a:Lzqu;

    .line 41
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 42
    check-cast v10, Lzqw;

    .line 43
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v8, v10, Lzqw;->c:Ljava/lang/Object;

    const/4 v8, 0x2

    iput v8, v10, Lzqw;->b:I

    goto :goto_3

    :pswitch_6
    move-object/from16 v21, v10

    .line 44
    sget-object v8, Lzqt;->a:Lzqt;

    .line 45
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 46
    check-cast v10, Lzqw;

    .line 47
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v8, v10, Lzqw;->c:Ljava/lang/Object;

    const/4 v8, 0x1

    iput v8, v10, Lzqw;->b:I

    goto :goto_3

    .line 48
    :pswitch_7
    new-instance v0, Ljava/lang/UnsupportedOperationException;

    const/4 v8, 0x1

    new-array v2, v8, [Ljava/lang/Object;

    aput-object v22, v2, v16

    .line 49
    invoke-static {v7, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v2

    invoke-direct {v0, v2}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 50
    :goto_3
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    move-result-object v8

    check-cast v8, Lzqw;

    invoke-interface {v6, v5, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-object/from16 v5, v20

    move-object/from16 v10, v21

    goto/16 :goto_2

    :cond_2
    move-object/from16 v21, v10

    move-object/from16 v26, v2

    move-object/from16 v25, v12

    move/from16 v23, v13

    goto/16 :goto_15

    :cond_3
    move-object/from16 v21, v10

    .line 51
    new-instance v10, Ljava/util/HashMap;

    .line 52
    invoke-direct {v10}, Ljava/util/HashMap;-><init>()V

    .line 53
    :goto_4
    invoke-interface {v14}, Landroid/database/Cursor;->moveToNext()Z

    move-result v22

    if-eqz v22, :cond_12

    .line 54
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v22

    :goto_5
    invoke-interface/range {v22 .. v22}, Ljava/util/Iterator;->hasNext()Z

    move-result v23

    if-eqz v23, :cond_11

    invoke-interface/range {v22 .. v22}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v23

    move-object/from16 v24, v8

    move-object/from16 v8, v23

    check-cast v8, Lzro;

    iget-object v1, v8, Lzro;->b:Ljava/lang/String;

    move/from16 v23, v13

    .line 55
    invoke-interface {v14, v1}, Landroid/database/Cursor;->getColumnIndex(Ljava/lang/String;)I

    move-result v13

    move-object/from16 v25, v12

    const/4 v12, -0x1

    if-eq v13, v12, :cond_10

    .line 56
    invoke-interface {v14, v13}, Landroid/database/Cursor;->isNull(I)Z

    move-result v17

    if-nez v17, :cond_f

    iget v8, v8, Lzro;->c:I

    invoke-static {v8}, Lzvz;->b(I)Lzvz;

    move-result-object v8

    if-nez v8, :cond_4

    sget-object v8, Lzvz;->i:Lzvz;

    .line 57
    :cond_4
    invoke-virtual {v8}, Lzvz;->ordinal()I

    move-result v8

    packed-switch v8, :pswitch_data_1

    move-object/from16 v26, v2

    goto/16 :goto_8

    .line 58
    :pswitch_8
    invoke-interface {v10, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Laawz;

    if-nez v8, :cond_5

    .line 59
    sget-object v8, Lzqv;->a:Lzqv;

    .line 60
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    move-result-object v8

    .line 61
    invoke-interface {v10, v1, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 62
    :cond_5
    invoke-interface {v14, v13}, Landroid/database/Cursor;->getType(I)I

    move-result v12

    move-object/from16 v26, v2

    const/4 v2, 0x3

    if-eq v12, v2, :cond_7

    const/4 v2, 0x4

    if-ne v12, v2, :cond_6

    .line 63
    invoke-interface {v14, v13}, Landroid/database/Cursor;->getBlob(I)[B

    move-result-object v1

    invoke-static {v1}, Laawg;->s([B)Laawg;

    move-result-object v1

    invoke-virtual {v1}, Laawg;->w()Ljava/lang/String;

    move-result-object v1

    goto :goto_6

    .line 64
    :cond_6
    new-instance v0, Ljava/lang/UnsupportedOperationException;

    .line 65
    invoke-interface {v14, v13}, Landroid/database/Cursor;->getType(I)I

    move-result v2

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    const/4 v8, 0x2

    new-array v4, v8, [Ljava/lang/Object;

    aput-object v1, v4, v16

    const/16 v18, 0x1

    aput-object v2, v4, v18

    .line 66
    invoke-static {v3, v4}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 67
    :cond_7
    invoke-interface {v14, v13}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;

    move-result-object v1

    .line 68
    :goto_6
    invoke-static {v1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 69
    invoke-virtual {v8, v1}, Laawz;->cB(Ljava/lang/String;)V

    goto/16 :goto_8

    :pswitch_9
    move-object/from16 v26, v2

    .line 70
    invoke-interface {v10, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Laawz;

    if-nez v2, :cond_8

    .line 71
    sget-object v2, Lzqq;->a:Lzqq;

    .line 72
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    .line 73
    invoke-interface {v10, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 74
    :cond_8
    invoke-interface {v14, v13}, Landroid/database/Cursor;->getBlob(I)[B

    move-result-object v1

    invoke-static {v1}, Laawg;->s([B)Laawg;

    move-result-object v1

    invoke-virtual {v2, v1}, Laawz;->cw(Laawg;)V

    goto/16 :goto_8

    :pswitch_a
    move-object/from16 v26, v2

    .line 75
    invoke-interface {v10, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Laawz;

    if-nez v2, :cond_9

    .line 76
    sget-object v2, Lzqr;->a:Lzqr;

    .line 77
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    .line 78
    invoke-interface {v10, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 79
    :cond_9
    invoke-interface {v14, v13}, Landroid/database/Cursor;->getDouble(I)D

    move-result-wide v12

    invoke-virtual {v2, v12, v13}, Laawz;->cx(D)V

    goto/16 :goto_8

    :pswitch_b
    move-object/from16 v26, v2

    .line 80
    invoke-interface {v10, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Laawz;

    if-nez v2, :cond_a

    .line 81
    sget-object v2, Lzqs;->a:Lzqs;

    .line 82
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    .line 83
    invoke-interface {v10, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 84
    :cond_a
    invoke-interface {v14, v13}, Landroid/database/Cursor;->getFloat(I)F

    move-result v1

    invoke-virtual {v2, v1}, Laawz;->cy(F)V

    goto :goto_8

    :pswitch_c
    move-object/from16 v26, v2

    .line 85
    invoke-interface {v10, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Laawz;

    if-nez v2, :cond_b

    .line 86
    sget-object v2, Lzqp;->a:Lzqp;

    .line 87
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    .line 88
    invoke-interface {v10, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 89
    :cond_b
    invoke-interface {v14, v13}, Landroid/database/Cursor;->getInt(I)I

    move-result v1

    const/4 v8, 0x1

    if-ne v1, v8, :cond_c

    const/4 v1, 0x1

    goto :goto_7

    :cond_c
    move/from16 v1, v16

    :goto_7
    invoke-virtual {v2, v1}, Laawz;->cv(Z)V

    goto :goto_8

    :pswitch_d
    move-object/from16 v26, v2

    .line 90
    invoke-interface {v10, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Laawz;

    if-nez v2, :cond_d

    .line 91
    sget-object v2, Lzqu;->a:Lzqu;

    .line 92
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    .line 93
    invoke-interface {v10, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 94
    :cond_d
    invoke-interface {v14, v13}, Landroid/database/Cursor;->getLong(I)J

    move-result-wide v12

    invoke-virtual {v2, v12, v13}, Laawz;->cA(J)V

    goto :goto_8

    :pswitch_e
    move-object/from16 v26, v2

    .line 95
    invoke-interface {v10, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Laawz;

    if-nez v2, :cond_e

    .line 96
    sget-object v2, Lzqt;->a:Lzqt;

    .line 97
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    .line 98
    invoke-interface {v10, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 99
    :cond_e
    invoke-interface {v14, v13}, Landroid/database/Cursor;->getInt(I)I

    move-result v1

    invoke-virtual {v2, v1}, Laawz;->cz(I)V

    goto :goto_8

    .line 100
    :pswitch_f
    new-instance v0, Ljava/lang/UnsupportedOperationException;

    const/4 v8, 0x1

    new-array v2, v8, [Ljava/lang/Object;

    aput-object v1, v2, v16

    .line 101
    invoke-static {v7, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    throw v0

    :goto_8
    move/from16 v13, v23

    move-object/from16 v8, v24

    move-object/from16 v12, v25

    move-object/from16 v2, v26

    goto/16 :goto_5

    .line 102
    :cond_f
    new-instance v0, Lzqb;

    .line 103
    invoke-direct {v0, v1}, Lzqb;-><init>(Ljava/lang/String;)V

    throw v0

    .line 104
    :cond_10
    new-instance v0, Ljava/lang/UnsupportedOperationException;

    const-string v2, "Column `%s` not found in the query result"

    const/4 v8, 0x1

    new-array v3, v8, [Ljava/lang/Object;

    aput-object v1, v3, v16

    .line 105
    invoke-static {v2, v3}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    throw v0

    :cond_11
    goto/16 :goto_4

    :cond_12
    move-object/from16 v26, v2

    move-object/from16 v24, v8

    move-object/from16 v25, v12

    move/from16 v23, v13

    .line 106
    invoke-interface/range {v24 .. v24}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :goto_9
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-eqz v2, :cond_15

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lzro;

    iget-object v8, v2, Lzro;->b:Ljava/lang/String;

    iget v2, v2, Lzro;->c:I

    invoke-static {v2}, Lzvz;->b(I)Lzvz;

    move-result-object v2

    if-nez v2, :cond_13

    sget-object v2, Lzvz;->i:Lzvz;

    .line 107
    :cond_13
    invoke-interface {v10, v8}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v12

    if-eqz v12, :cond_14

    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v13

    invoke-virtual {v4, v13}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v13

    .line 108
    invoke-virtual {v2}, Lzvz;->ordinal()I

    move-result v2

    packed-switch v2, :pswitch_data_2

    goto/16 :goto_a

    .line 109
    :pswitch_10
    check-cast v12, Laawz;

    .line 110
    sget-object v2, Lzqw;->a:Lzqw;

    .line 111
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    .line 112
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    move-result-object v8

    check-cast v8, Lzqv;

    .line 113
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v12, v2, Laawz;->b:Laaxe;

    .line 114
    check-cast v12, Lzqw;

    .line 115
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v8, v12, Lzqw;->c:Ljava/lang/Object;

    const/4 v8, 0x6

    iput v8, v12, Lzqw;->b:I

    .line 116
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Lzqw;

    .line 117
    invoke-interface {v6, v13, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto/16 :goto_a

    .line 118
    :pswitch_11
    check-cast v12, Laawz;

    .line 119
    sget-object v2, Lzqw;->a:Lzqw;

    .line 120
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    .line 121
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    move-result-object v8

    check-cast v8, Lzqq;

    .line 122
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v12, v2, Laawz;->b:Laaxe;

    .line 123
    check-cast v12, Lzqw;

    .line 124
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v8, v12, Lzqw;->c:Ljava/lang/Object;

    const/4 v8, 0x7

    iput v8, v12, Lzqw;->b:I

    .line 125
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Lzqw;

    .line 126
    invoke-interface {v6, v13, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto/16 :goto_a

    .line 127
    :pswitch_12
    check-cast v12, Laawz;

    .line 128
    sget-object v2, Lzqw;->a:Lzqw;

    .line 129
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    .line 130
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    move-result-object v8

    check-cast v8, Lzqr;

    .line 131
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v12, v2, Laawz;->b:Laaxe;

    .line 132
    check-cast v12, Lzqw;

    .line 133
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v8, v12, Lzqw;->c:Ljava/lang/Object;

    const/4 v8, 0x5

    iput v8, v12, Lzqw;->b:I

    .line 134
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Lzqw;

    .line 135
    invoke-interface {v6, v13, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto/16 :goto_a

    .line 136
    :pswitch_13
    check-cast v12, Laawz;

    .line 137
    sget-object v2, Lzqw;->a:Lzqw;

    .line 138
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    .line 139
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    move-result-object v8

    check-cast v8, Lzqs;

    .line 140
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v12, v2, Laawz;->b:Laaxe;

    .line 141
    check-cast v12, Lzqw;

    .line 142
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v8, v12, Lzqw;->c:Ljava/lang/Object;

    const/4 v8, 0x4

    iput v8, v12, Lzqw;->b:I

    .line 143
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Lzqw;

    .line 144
    invoke-interface {v6, v13, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto/16 :goto_a

    .line 145
    :pswitch_14
    check-cast v12, Laawz;

    .line 146
    sget-object v2, Lzqw;->a:Lzqw;

    .line 147
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    .line 148
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    move-result-object v8

    check-cast v8, Lzqp;

    .line 149
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v12, v2, Laawz;->b:Laaxe;

    .line 150
    check-cast v12, Lzqw;

    .line 151
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v8, v12, Lzqw;->c:Ljava/lang/Object;

    const/4 v8, 0x3

    iput v8, v12, Lzqw;->b:I

    .line 152
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Lzqw;

    .line 153
    invoke-interface {v6, v13, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto :goto_a

    .line 154
    :pswitch_15
    check-cast v12, Laawz;

    .line 155
    sget-object v2, Lzqw;->a:Lzqw;

    .line 156
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    .line 157
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    move-result-object v8

    check-cast v8, Lzqu;

    .line 158
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v12, v2, Laawz;->b:Laaxe;

    .line 159
    check-cast v12, Lzqw;

    .line 160
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v8, v12, Lzqw;->c:Ljava/lang/Object;

    const/4 v8, 0x2

    iput v8, v12, Lzqw;->b:I

    .line 161
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Lzqw;

    .line 162
    invoke-interface {v6, v13, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto :goto_a

    .line 163
    :pswitch_16
    check-cast v12, Laawz;

    .line 164
    sget-object v2, Lzqw;->a:Lzqw;

    .line 165
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    .line 166
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    move-result-object v8

    check-cast v8, Lzqt;

    .line 167
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v12, v2, Laawz;->b:Laaxe;

    .line 168
    check-cast v12, Lzqw;

    .line 169
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v8, v12, Lzqw;->c:Ljava/lang/Object;

    const/4 v8, 0x1

    iput v8, v12, Lzqw;->b:I

    .line 170
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Lzqw;

    .line 171
    invoke-interface {v6, v13, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto :goto_a

    .line 172
    :pswitch_17
    new-instance v0, Ljava/lang/UnsupportedOperationException;

    const/4 v1, 0x1

    new-array v1, v1, [Ljava/lang/Object;

    aput-object v8, v1, v16

    .line 173
    invoke-static {v7, v1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    throw v0

    :goto_a
    goto/16 :goto_9

    .line 174
    :cond_14
    new-instance v0, Ljava/lang/UnsupportedOperationException;

    const-string v1, "Unexpected NULL value in column `%s`"

    const/4 v2, 0x1

    new-array v2, v2, [Ljava/lang/Object;

    aput-object v8, v2, v16

    .line 175
    invoke-static {v1, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 176
    :cond_15
    invoke-interface/range {v20 .. v20}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    move-result-object v1

    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :goto_b
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-eqz v2, :cond_24

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/util/Map$Entry;

    .line 177
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Ljava/lang/String;

    .line 178
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lzqw;

    .line 179
    invoke-interface {v9, v8}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Lzvz;

    invoke-static {v10}, Lwcs;->bA(Ljava/lang/Object;)V

    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v12

    invoke-virtual {v4, v12}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v12

    .line 180
    invoke-virtual {v10}, Lzvz;->ordinal()I

    move-result v10

    packed-switch v10, :pswitch_data_3

    move-object/from16 v20, v1

    goto/16 :goto_e

    .line 181
    :pswitch_18
    sget-object v8, Lzqv;->a:Lzqv;

    .line 182
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    move-result-object v10

    iget v13, v2, Lzqw;->b:I

    move-object/from16 v20, v1

    const/4 v1, 0x6

    if-ne v13, v1, :cond_16

    iget-object v1, v2, Lzqw;->c:Ljava/lang/Object;

    .line 183
    move-object v8, v1

    check-cast v8, Lzqv;

    :cond_16
    iget-object v1, v8, Lzqv;->b:Laaxu;

    move/from16 v2, v16

    .line 184
    invoke-interface {v1, v2}, Laaxu;->get(I)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/String;

    const/4 v2, 0x0

    :goto_c
    if-ge v2, v5, :cond_17

    .line 185
    invoke-virtual {v10, v1}, Laawz;->cB(Ljava/lang/String;)V

    add-int/lit8 v2, v2, 0x1

    goto :goto_c

    :cond_17
    sget-object v1, Lzqw;->a:Lzqw;

    .line 186
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    move-result-object v1

    .line 187
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Lzqv;

    .line 188
    invoke-virtual {v1}, Laawz;->O()V

    iget-object v8, v1, Laawz;->b:Laaxe;

    .line 189
    check-cast v8, Lzqw;

    .line 190
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v2, v8, Lzqw;->c:Ljava/lang/Object;

    const/4 v10, 0x6

    iput v10, v8, Lzqw;->b:I

    .line 191
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    move-result-object v1

    check-cast v1, Lzqw;

    .line 192
    invoke-interface {v6, v12, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto :goto_e

    :pswitch_19
    move-object/from16 v20, v1

    .line 193
    sget-object v1, Lzqq;->a:Lzqq;

    .line 194
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    move-result-object v8

    iget v13, v2, Lzqw;->b:I

    const/4 v10, 0x7

    if-ne v13, v10, :cond_18

    iget-object v1, v2, Lzqw;->c:Ljava/lang/Object;

    .line 195
    check-cast v1, Lzqq;

    :cond_18
    iget-object v1, v1, Lzqq;->b:Laaxu;

    const/4 v2, 0x0

    .line 196
    invoke-interface {v1, v2}, Laaxu;->get(I)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Laawg;

    const/4 v2, 0x0

    :goto_d
    if-ge v2, v5, :cond_19

    .line 197
    invoke-virtual {v8, v1}, Laawz;->cw(Laawg;)V

    add-int/lit8 v2, v2, 0x1

    goto :goto_d

    :cond_19
    sget-object v1, Lzqw;->a:Lzqw;

    .line 198
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    move-result-object v1

    .line 199
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Lzqq;

    .line 200
    invoke-virtual {v1}, Laawz;->O()V

    iget-object v8, v1, Laawz;->b:Laaxe;

    .line 201
    check-cast v8, Lzqw;

    .line 202
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v2, v8, Lzqw;->c:Ljava/lang/Object;

    const/4 v10, 0x7

    iput v10, v8, Lzqw;->b:I

    .line 203
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    move-result-object v1

    check-cast v1, Lzqw;

    .line 204
    invoke-interface {v6, v12, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :goto_e
    move-object v13, v9

    goto/16 :goto_14

    :pswitch_1a
    move-object/from16 v20, v1

    .line 205
    sget-object v1, Lzqr;->a:Lzqr;

    .line 206
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    move-result-object v8

    iget v13, v2, Lzqw;->b:I

    const/4 v10, 0x5

    if-ne v13, v10, :cond_1a

    iget-object v1, v2, Lzqw;->c:Ljava/lang/Object;

    .line 207
    check-cast v1, Lzqr;

    :cond_1a
    iget-object v1, v1, Lzqr;->b:Laaxh;

    move-object v13, v9

    const/4 v2, 0x0

    .line 208
    invoke-interface {v1, v2}, Laaxh;->d(I)D

    move-result-wide v9

    const/4 v1, 0x0

    :goto_f
    if-ge v1, v5, :cond_1b

    .line 209
    invoke-virtual {v8, v9, v10}, Laawz;->cx(D)V

    add-int/lit8 v1, v1, 0x1

    goto :goto_f

    :cond_1b
    sget-object v1, Lzqw;->a:Lzqw;

    .line 210
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    move-result-object v1

    .line 211
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Lzqr;

    .line 212
    invoke-virtual {v1}, Laawz;->O()V

    iget-object v8, v1, Laawz;->b:Laaxe;

    .line 213
    check-cast v8, Lzqw;

    .line 214
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v2, v8, Lzqw;->c:Ljava/lang/Object;

    const/4 v10, 0x5

    iput v10, v8, Lzqw;->b:I

    .line 215
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    move-result-object v1

    check-cast v1, Lzqw;

    .line 216
    invoke-interface {v6, v12, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto/16 :goto_14

    :pswitch_1b
    move-object/from16 v20, v1

    move-object v13, v9

    .line 217
    sget-object v1, Lzqs;->a:Lzqs;

    .line 218
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    move-result-object v8

    iget v9, v2, Lzqw;->b:I

    const/4 v10, 0x4

    if-ne v9, v10, :cond_1c

    iget-object v1, v2, Lzqw;->c:Ljava/lang/Object;

    .line 219
    check-cast v1, Lzqs;

    :cond_1c
    iget-object v1, v1, Lzqs;->b:Laaxk;

    const/4 v2, 0x0

    .line 220
    invoke-interface {v1, v2}, Laaxk;->d(I)F

    move-result v1

    const/4 v2, 0x0

    :goto_10
    if-ge v2, v5, :cond_1d

    .line 221
    invoke-virtual {v8, v1}, Laawz;->cy(F)V

    add-int/lit8 v2, v2, 0x1

    goto :goto_10

    :cond_1d
    sget-object v1, Lzqw;->a:Lzqw;

    .line 222
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    move-result-object v1

    .line 223
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Lzqs;

    .line 224
    invoke-virtual {v1}, Laawz;->O()V

    iget-object v8, v1, Laawz;->b:Laaxe;

    .line 225
    check-cast v8, Lzqw;

    .line 226
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v2, v8, Lzqw;->c:Ljava/lang/Object;

    const/4 v2, 0x4

    iput v2, v8, Lzqw;->b:I

    .line 227
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    move-result-object v1

    check-cast v1, Lzqw;

    .line 228
    invoke-interface {v6, v12, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto/16 :goto_14

    :pswitch_1c
    move-object/from16 v20, v1

    move-object v13, v9

    .line 229
    sget-object v1, Lzqp;->a:Lzqp;

    .line 230
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    move-result-object v8

    iget v9, v2, Lzqw;->b:I

    const/4 v10, 0x3

    if-ne v9, v10, :cond_1e

    iget-object v1, v2, Lzqw;->c:Ljava/lang/Object;

    .line 231
    check-cast v1, Lzqp;

    :cond_1e
    iget-object v1, v1, Lzqp;->b:Laaxg;

    const/4 v2, 0x0

    .line 232
    invoke-interface {v1, v2}, Laaxg;->g(I)Z

    move-result v1

    const/4 v2, 0x0

    :goto_11
    if-ge v2, v5, :cond_1f

    .line 233
    invoke-virtual {v8, v1}, Laawz;->cv(Z)V

    add-int/lit8 v2, v2, 0x1

    goto :goto_11

    :cond_1f
    sget-object v1, Lzqw;->a:Lzqw;

    .line 234
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    move-result-object v1

    .line 235
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Lzqp;

    .line 236
    invoke-virtual {v1}, Laawz;->O()V

    iget-object v8, v1, Laawz;->b:Laaxe;

    .line 237
    check-cast v8, Lzqw;

    .line 238
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v2, v8, Lzqw;->c:Ljava/lang/Object;

    const/4 v2, 0x3

    iput v2, v8, Lzqw;->b:I

    .line 239
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    move-result-object v1

    check-cast v1, Lzqw;

    .line 240
    invoke-interface {v6, v12, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto/16 :goto_14

    :pswitch_1d
    move-object/from16 v20, v1

    move-object v13, v9

    .line 241
    sget-object v1, Lzqu;->a:Lzqu;

    .line 242
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    move-result-object v8

    iget v9, v2, Lzqw;->b:I

    const/4 v10, 0x2

    if-ne v9, v10, :cond_20

    iget-object v1, v2, Lzqw;->c:Ljava/lang/Object;

    .line 243
    check-cast v1, Lzqu;

    :cond_20
    iget-object v1, v1, Lzqu;->b:Laaxo;

    const/4 v2, 0x0

    .line 244
    invoke-interface {v1, v2}, Laaxo;->a(I)J

    move-result-wide v9

    const/4 v1, 0x0

    :goto_12
    if-ge v1, v5, :cond_21

    .line 245
    invoke-virtual {v8, v9, v10}, Laawz;->cA(J)V

    add-int/lit8 v1, v1, 0x1

    goto :goto_12

    :cond_21
    sget-object v1, Lzqw;->a:Lzqw;

    .line 246
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    move-result-object v1

    .line 247
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Lzqu;

    .line 248
    invoke-virtual {v1}, Laawz;->O()V

    iget-object v8, v1, Laawz;->b:Laaxe;

    .line 249
    check-cast v8, Lzqw;

    .line 250
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v2, v8, Lzqw;->c:Ljava/lang/Object;

    const/4 v10, 0x2

    iput v10, v8, Lzqw;->b:I

    .line 251
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    move-result-object v1

    check-cast v1, Lzqw;

    .line 252
    invoke-interface {v6, v12, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto :goto_14

    :pswitch_1e
    move-object/from16 v20, v1

    move-object v13, v9

    .line 253
    sget-object v1, Lzqt;->a:Lzqt;

    .line 254
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    move-result-object v8

    iget v9, v2, Lzqw;->b:I

    const/4 v10, 0x1

    if-ne v9, v10, :cond_22

    iget-object v1, v2, Lzqw;->c:Ljava/lang/Object;

    .line 255
    check-cast v1, Lzqt;

    :cond_22
    iget-object v1, v1, Lzqt;->b:Laaxl;

    const/4 v2, 0x0

    .line 256
    invoke-interface {v1, v2}, Laaxl;->d(I)I

    move-result v1

    const/4 v2, 0x0

    :goto_13
    if-ge v2, v5, :cond_23

    .line 257
    invoke-virtual {v8, v1}, Laawz;->cz(I)V

    add-int/lit8 v2, v2, 0x1

    goto :goto_13

    :cond_23
    sget-object v1, Lzqw;->a:Lzqw;

    .line 258
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    move-result-object v1

    .line 259
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Lzqt;

    .line 260
    invoke-virtual {v1}, Laawz;->O()V

    iget-object v8, v1, Laawz;->b:Laaxe;

    .line 261
    check-cast v8, Lzqw;

    .line 262
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v2, v8, Lzqw;->c:Ljava/lang/Object;

    const/4 v2, 0x1

    iput v2, v8, Lzqw;->b:I

    .line 263
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    move-result-object v1

    check-cast v1, Lzqw;

    .line 264
    invoke-interface {v6, v12, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto :goto_14

    .line 265
    :pswitch_1f
    new-instance v0, Ljava/lang/UnsupportedOperationException;

    const/4 v2, 0x1

    new-array v1, v2, [Ljava/lang/Object;

    const/16 v16, 0x0

    aput-object v8, v1, v16

    .line 266
    invoke-static {v7, v1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    throw v0

    :goto_14
    move-object v9, v13

    move-object/from16 v1, v20

    const/16 v16, 0x0

    goto/16 :goto_b

    .line 267
    :cond_24
    :goto_15
    invoke-virtual {v11}, Laawz;->O()V

    iget-object v1, v11, Laawz;->b:Laaxe;

    .line 268
    check-cast v1, Lzqx;

    iget-object v2, v1, Lzqx;->b:Laayf;

    iget-boolean v4, v2, Laayf;->b:Z

    if-nez v4, :cond_25

    .line 269
    invoke-virtual {v2}, Laayf;->a()Laayf;

    move-result-object v2

    iput-object v2, v1, Lzqx;->b:Laayf;

    :cond_25
    iget-object v1, v1, Lzqx;->b:Laayf;

    .line 270
    invoke-interface {v1, v6}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 271
    invoke-interface {v14}, Landroid/database/Cursor;->getCount()I

    move-result v1

    add-int v13, v23, v1

    .line 272
    invoke-interface {v14}, Landroid/database/Cursor;->getCount()I

    move-result v1

    if-lez v1, :cond_2f

    move-object/from16 v1, v26

    .line 273
    invoke-interface {v1, v15}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cond_26

    move-object/from16 v4, v25

    goto/16 :goto_18

    .line 274
    :cond_26
    invoke-interface {v1, v15}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lzrq;

    iget-object v2, v2, Lzrq;->b:Ljava/lang/String;

    new-instance v4, Ljava/lang/StringBuilder;

    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v4, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const/16 v5, 0x2f

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    iget-object v4, v11, Laawz;->b:Laaxe;

    .line 275
    check-cast v4, Lzqx;

    iget-object v4, v4, Lzqx;->b:Laayf;

    .line 276
    invoke-static {v4}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    move-result-object v4

    .line 277
    invoke-static {v4}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    move-result-object v4

    .line 278
    invoke-interface {v4, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lzqw;

    if-eqz v2, :cond_2e

    .line 279
    invoke-interface {v1, v15}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lzrq;

    iget v4, v4, Lzrq;->c:I

    invoke-static {v4}, La;->au(I)I

    move-result v4

    if-nez v4, :cond_27

    const/4 v4, 0x1

    :cond_27
    const/4 v8, 0x3

    if-eq v4, v8, :cond_28

    const/4 v8, 0x4

    if-eq v4, v8, :cond_28

    .line 280
    new-instance v0, Ljava/lang/UnsupportedOperationException;

    const-string v1, "Currently only EventTimeFormat.LOCAL_DATE_DECIMAL/UTC_DATE_DECIMAL is supported."

    .line 281
    invoke-direct {v0, v1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 282
    :cond_28
    iget v4, v2, Lzqw;->b:I

    const/4 v8, 0x2

    if-ne v4, v8, :cond_2d

    new-instance v5, Ljava/util/HashSet;

    if-ne v4, v8, :cond_29

    iget-object v4, v2, Lzqw;->c:Ljava/lang/Object;

    .line 283
    check-cast v4, Lzqu;

    goto :goto_16

    .line 284
    :cond_29
    sget-object v4, Lzqu;->a:Lzqu;

    .line 285
    :goto_16
    iget-object v4, v4, Lzqu;->b:Laaxo;

    .line 286
    invoke-direct {v5, v4}, Ljava/util/HashSet;-><init>(Ljava/util/Collection;)V

    .line 287
    invoke-interface {v5}, Ljava/util/Set;->size()I

    move-result v4

    const/4 v8, 0x1

    if-gt v4, v8, :cond_2c

    .line 288
    invoke-interface {v5}, Ljava/util/Set;->isEmpty()Z

    move-result v4

    if-nez v4, :cond_2b

    iget v4, v2, Lzqw;->b:I

    const/4 v8, 0x2

    if-ne v4, v8, :cond_2a

    iget-object v2, v2, Lzqw;->c:Ljava/lang/Object;

    .line 289
    check-cast v2, Lzqu;

    goto :goto_17

    .line 290
    :cond_2a
    sget-object v2, Lzqu;->a:Lzqu;

    .line 291
    :goto_17
    iget-object v2, v2, Lzqu;->b:Laaxo;

    const/4 v4, 0x0

    .line 292
    invoke-interface {v2, v4}, Laaxo;->a(I)J

    move-result-wide v5

    .line 293
    sget-object v2, Labnx;->a:Labnx;

    .line 294
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    const-wide/16 v7, 0x2710

    div-long v7, v5, v7

    long-to-int v4, v7

    .line 295
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v7, v2, Laawz;->b:Laaxe;

    .line 296
    check-cast v7, Labnx;

    iput v4, v7, Labnx;->b:I

    const-wide/16 v7, 0x64

    div-long v9, v5, v7

    rem-long/2addr v9, v7

    long-to-int v4, v9

    .line 297
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v9, v2, Laawz;->b:Laaxe;

    .line 298
    check-cast v9, Labnx;

    iput v4, v9, Labnx;->c:I

    rem-long/2addr v5, v7

    long-to-int v4, v5

    .line 299
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 300
    check-cast v5, Labnx;

    iput v4, v5, Labnx;->d:I

    .line 301
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Labnx;

    .line 302
    sget-object v4, Lzqm;->a:Lzqm;

    .line 303
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    move-result-object v4

    .line 304
    invoke-virtual {v4}, Laawz;->O()V

    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 305
    check-cast v5, Lzqm;

    .line 306
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v2, v5, Lzqm;->c:Labnx;

    iget v6, v5, Lzqm;->b:I

    const/16 v18, 0x1

    or-int/lit8 v6, v6, 0x1

    iput v6, v5, Lzqm;->b:I

    .line 307
    invoke-virtual {v4}, Laawz;->O()V

    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 308
    check-cast v5, Lzqm;

    .line 309
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v2, v5, Lzqm;->d:Labnx;

    iget v2, v5, Lzqm;->b:I

    const/16 v19, 0x2

    or-int/lit8 v2, v2, 0x2

    iput v2, v5, Lzqm;->b:I

    .line 310
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Lzqm;

    move-object/from16 v4, v25

    .line 311
    invoke-interface {v4, v15, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto :goto_18

    .line 312
    :cond_2b
    new-instance v0, Ljava/lang/UnsupportedOperationException;

    const-string v1, "Query %s has no local date decimal returned."

    const/4 v8, 0x1

    new-array v2, v8, [Ljava/lang/Object;

    const/16 v16, 0x0

    aput-object v15, v2, v16

    .line 313
    invoke-static {v1, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 314
    :cond_2c
    new-instance v0, Ljava/lang/UnsupportedOperationException;

    const-string v1, "Query %s has more than one distinct local date decimal value returned."

    const/4 v8, 0x1

    new-array v2, v8, [Ljava/lang/Object;

    const/16 v16, 0x0

    aput-object v15, v2, v16

    .line 315
    invoke-static {v1, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 316
    :cond_2d
    new-instance v0, Ljava/lang/UnsupportedOperationException;

    const-string v1, "Currently only Int64Values is supported for EventTimeFormat.LOCAL_DATE_DECIMAL/UTC_DATE_DECIMAL."

    .line 317
    invoke-direct {v0, v1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 318
    :cond_2e
    new-instance v0, Ljava/lang/UnsupportedOperationException;

    const-string v1, "The requested event time column is not returned by the Query %s."

    const/4 v8, 0x1

    new-array v2, v8, [Ljava/lang/Object;

    const/16 v16, 0x0

    aput-object v15, v2, v16

    .line 319
    invoke-static {v1, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    throw v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    :cond_2f
    move-object/from16 v4, v25

    move-object/from16 v1, v26

    :goto_18
    if-eqz v14, :cond_30

    .line 320
    :try_start_4
    invoke-interface {v14}, Landroid/database/Cursor;->close()V
    :try_end_4
    .catch Lzqd; {:try_start_4 .. :try_end_4} :catch_2
    .catch Ljava/lang/InterruptedException; {:try_start_4 .. :try_end_4} :catch_1
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_4 .. :try_end_4} :catch_0

    :cond_30
    move-object v2, v1

    move-object v12, v4

    move-object/from16 v10, v21

    goto/16 :goto_1

    :catchall_0
    move-exception v0

    move-object v1, v0

    if-eqz v14, :cond_31

    .line 321
    :try_start_5
    invoke-interface {v14}, Landroid/database/Cursor;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    goto :goto_19

    :catchall_1
    move-exception v0

    :try_start_6
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :cond_31
    :goto_19
    throw v1

    :cond_32
    move-object v4, v12

    move/from16 v23, v13

    .line 322
    sget-object v0, Lzqy;->a:Lzqy;

    .line 323
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    move-result-object v0

    .line 324
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    move-result-object v1

    check-cast v1, Lzqx;

    .line 325
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 326
    check-cast v2, Lzqy;

    .line 327
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v1, v2, Lzqy;->c:Lzqx;

    iget v1, v2, Lzqy;->b:I

    const/16 v18, 0x1

    or-int/lit8 v1, v1, 0x1

    iput v1, v2, Lzqy;->b:I

    .line 328
    sget-object v1, Lzqo;->a:Lzqo;

    .line 329
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    move-result-object v1

    .line 330
    invoke-virtual {v1}, Laawz;->O()V

    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 331
    check-cast v2, Lzqo;

    move/from16 v8, v23

    iput v8, v2, Lzqo;->b:I

    .line 332
    invoke-virtual {v1}, Laawz;->O()V

    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 333
    check-cast v2, Lzqo;

    iget-object v3, v2, Lzqo;->c:Laayf;

    iget-boolean v5, v3, Laayf;->b:Z

    if-nez v5, :cond_33

    .line 334
    invoke-virtual {v3}, Laayf;->a()Laayf;

    move-result-object v3

    iput-object v3, v2, Lzqo;->c:Laayf;

    :cond_33
    iget-object v2, v2, Lzqo;->c:Laayf;

    .line 335
    invoke-interface {v2, v4}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 336
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 337
    check-cast v2, Lzqy;

    invoke-virtual {v1}, Laawz;->J()Laaxe;

    move-result-object v1

    check-cast v1, Lzqo;

    .line 338
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v1, v2, Lzqy;->d:Lzqo;

    iget v1, v2, Lzqy;->b:I

    const/16 v19, 0x2

    or-int/lit8 v1, v1, 0x2

    iput v1, v2, Lzqy;->b:I

    .line 339
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    move-result-object v0

    check-cast v0, Lzqy;

    .line 340
    invoke-virtual {v0}, Laavp;->j()[B

    move-result-object v0

    goto/16 :goto_1e

    .line 341
    :cond_34
    iget-object v1, v0, Lzqf;->b:Lzqj;

    iget-object v2, v0, Lzqf;->d:Lzrr;

    iget-object v2, v2, Lzrr;->c:Lzrs;

    if-nez v2, :cond_35

    .line 342
    sget-object v2, Lzrs;->a:Lzrs;

    :cond_35
    iget-object v2, v2, Lzrs;->c:Ljava/lang/String;

    .line 343
    invoke-virtual {v1, v2}, Lzqj;->a(Ljava/lang/String;)Landroid/database/Cursor;

    move-result-object v1
    :try_end_6
    .catch Lzqd; {:try_start_6 .. :try_end_6} :catch_2
    .catch Ljava/lang/InterruptedException; {:try_start_6 .. :try_end_6} :catch_1
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_6 .. :try_end_6} :catch_0

    .line 344
    :try_start_7
    invoke-interface {v1}, Landroid/database/Cursor;->getCount()I

    move-result v2

    new-instance v4, Ljava/util/ArrayDeque;

    .line 345
    invoke-direct {v4, v2}, Ljava/util/ArrayDeque;-><init>(I)V

    .line 346
    :goto_1a
    invoke-interface {v1}, Landroid/database/Cursor;->moveToNext()Z

    move-result v2

    if-eqz v2, :cond_3c

    .line 347
    sget-object v2, Laeiu;->a:Laeiu;

    .line 348
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    const/4 v5, 0x0

    .line 349
    :goto_1b
    invoke-interface {v1}, Landroid/database/Cursor;->getColumnCount()I

    move-result v6

    if-ge v5, v6, :cond_3b

    .line 350
    sget-object v6, Laeir;->a:Laeir;

    .line 351
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    move-result-object v6

    .line 352
    invoke-interface {v1, v5}, Landroid/database/Cursor;->getType(I)I

    move-result v7

    if-eqz v7, :cond_3a

    const/4 v8, 0x1

    if-eq v7, v8, :cond_39

    const/4 v8, 0x2

    if-eq v7, v8, :cond_38

    const/4 v8, 0x3

    if-eq v7, v8, :cond_37

    const/4 v8, 0x4

    if-ne v7, v8, :cond_36

    .line 353
    sget-object v7, Laeio;->a:Laeio;

    .line 354
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    move-result-object v7

    .line 355
    invoke-interface {v1, v5}, Landroid/database/Cursor;->getBlob(I)[B

    move-result-object v9

    invoke-static {v9}, Laawg;->s([B)Laawg;

    move-result-object v9

    invoke-virtual {v7, v9}, Laawz;->dd(Laawg;)V

    .line 356
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    move-result-object v7

    check-cast v7, Laeio;

    .line 357
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v9, v6, Laawz;->b:Laaxe;

    .line 358
    check-cast v9, Laeir;

    .line 359
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v7, v9, Laeir;->c:Ljava/lang/Object;

    const/4 v10, 0x1

    iput v10, v9, Laeir;->b:I

    goto/16 :goto_1c

    .line 360
    :cond_36
    invoke-interface {v1, v5}, Landroid/database/Cursor;->getType(I)I

    move-result v0

    new-instance v2, Ljava/lang/UnsupportedOperationException;

    .line 361
    invoke-interface {v1, v5}, Landroid/database/Cursor;->getColumnName(I)Ljava/lang/String;

    move-result-object v4

    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    const/4 v8, 0x2

    new-array v5, v8, [Ljava/lang/Object;

    const/16 v16, 0x0

    aput-object v4, v5, v16

    const/16 v18, 0x1

    aput-object v0, v5, v18

    .line 362
    invoke-static {v3, v5}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    invoke-direct {v2, v0}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    throw v2

    .line 363
    :cond_37
    sget-object v7, Laeio;->a:Laeio;

    .line 364
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    move-result-object v7

    .line 365
    invoke-interface {v1, v5}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;

    move-result-object v9

    invoke-static {v9}, Lwcs;->bA(Ljava/lang/Object;)V

    invoke-static {v9}, Laawg;->u(Ljava/lang/String;)Laawg;

    move-result-object v9

    invoke-virtual {v7, v9}, Laawz;->dd(Laawg;)V

    .line 366
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    move-result-object v7

    check-cast v7, Laeio;

    .line 367
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v9, v6, Laawz;->b:Laaxe;

    .line 368
    check-cast v9, Laeir;

    .line 369
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v7, v9, Laeir;->c:Ljava/lang/Object;

    const/4 v10, 0x1

    iput v10, v9, Laeir;->b:I

    goto :goto_1c

    .line 370
    :cond_38
    sget-object v7, Laeiv;->a:Laeiv;

    .line 371
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    move-result-object v7

    .line 372
    invoke-interface {v1, v5}, Landroid/database/Cursor;->getFloat(I)F

    move-result v9

    invoke-virtual {v7, v9}, Laawz;->df(F)V

    invoke-virtual {v7}, Laawz;->J()Laaxe;

    move-result-object v7

    check-cast v7, Laeiv;

    .line 373
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v9, v6, Laawz;->b:Laaxe;

    .line 374
    check-cast v9, Laeir;

    .line 375
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v7, v9, Laeir;->c:Ljava/lang/Object;

    const/4 v10, 0x2

    iput v10, v9, Laeir;->b:I

    goto :goto_1c

    .line 376
    :cond_39
    sget-object v7, Laeiw;->a:Laeiw;

    .line 377
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    move-result-object v7

    .line 378
    invoke-interface {v1, v5}, Landroid/database/Cursor;->getLong(I)J

    move-result-wide v11

    invoke-virtual {v7, v11, v12}, Laawz;->dh(J)V

    invoke-virtual {v7}, Laawz;->J()Laaxe;

    move-result-object v7

    check-cast v7, Laeiw;

    .line 379
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v9, v6, Laawz;->b:Laaxe;

    .line 380
    check-cast v9, Laeir;

    .line 381
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v7, v9, Laeir;->c:Ljava/lang/Object;

    const/4 v7, 0x3

    iput v7, v9, Laeir;->b:I

    .line 382
    :goto_1c
    invoke-interface {v1, v5}, Landroid/database/Cursor;->getColumnName(I)Ljava/lang/String;

    move-result-object v7

    invoke-virtual {v6}, Laawz;->J()Laaxe;

    move-result-object v6

    check-cast v6, Laeir;

    invoke-virtual {v2, v7, v6}, Laawz;->de(Ljava/lang/String;Laeir;)V

    add-int/lit8 v5, v5, 0x1

    goto/16 :goto_1b

    .line 383
    :cond_3a
    new-instance v0, Lzqb;

    .line 384
    invoke-interface {v1, v5}, Landroid/database/Cursor;->getColumnName(I)Ljava/lang/String;

    move-result-object v2

    invoke-direct {v0, v2}, Lzqb;-><init>(Ljava/lang/String;)V

    throw v0

    .line 385
    :cond_3b
    sget-object v5, Laeip;->a:Laeip;

    .line 386
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    move-result-object v5

    .line 387
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Laeiu;

    .line 388
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 389
    check-cast v6, Laeip;

    .line 390
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v2, v6, Laeip;->c:Laeiu;

    iget v2, v6, Laeip;->b:I

    const/16 v18, 0x1

    or-int/lit8 v2, v2, 0x1

    iput v2, v6, Laeip;->b:I

    .line 391
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Laeip;

    .line 392
    invoke-interface {v4, v2}, Ljava/util/Deque;->add(Ljava/lang/Object;)Z
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    goto/16 :goto_1a

    :cond_3c
    if-eqz v1, :cond_3d

    .line 393
    :try_start_8
    invoke-interface {v1}, Landroid/database/Cursor;->close()V

    .line 394
    :cond_3d
    invoke-interface {v4}, Ljava/util/Deque;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :goto_1d
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-eqz v2, :cond_3e

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Laeip;

    iget-object v3, v0, Lzqf;->e:Ljava/util/Deque;

    .line 395
    invoke-static {v3}, Lwcs;->bA(Ljava/lang/Object;)V

    invoke-virtual {v2}, Laavp;->j()[B

    move-result-object v2

    invoke-interface {v3, v2}, Ljava/util/Deque;->addLast(Ljava/lang/Object;)V

    goto :goto_1d

    .line 396
    :cond_3e
    sget-object v0, Laeip;->a:Laeip;

    .line 397
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    move-result-object v0

    .line 398
    sget-object v1, Laeiu;->a:Laeiu;

    .line 399
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    move-result-object v1

    const-string v2, "client_sql_version"

    .line 400
    sget-object v3, Laeir;->a:Laeir;

    .line 401
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    move-result-object v3

    .line 402
    sget-object v4, Laeiw;->a:Laeiw;

    .line 403
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    move-result-object v4

    const-wide/16 v5, 0x6

    .line 404
    invoke-virtual {v4, v5, v6}, Laawz;->dh(J)V

    .line 405
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 406
    check-cast v5, Laeir;

    invoke-virtual {v4}, Laawz;->J()Laaxe;

    move-result-object v4

    check-cast v4, Laeiw;

    .line 407
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v4, v5, Laeir;->c:Ljava/lang/Object;

    const/4 v8, 0x3

    iput v8, v5, Laeir;->b:I

    .line 408
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    move-result-object v3

    check-cast v3, Laeir;

    .line 409
    invoke-virtual {v1, v2, v3}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 410
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    move-result-object v1

    check-cast v1, Laeiu;

    .line 411
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 412
    check-cast v2, Laeip;

    .line 413
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v1, v2, Laeip;->c:Laeiu;

    iget v1, v2, Laeip;->b:I

    const/16 v18, 0x1

    or-int/lit8 v1, v1, 0x1

    iput v1, v2, Laeip;->b:I

    .line 414
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    move-result-object v0

    check-cast v0, Laeip;

    .line 415
    invoke-virtual {v0}, Laavp;->j()[B

    move-result-object v0
    :try_end_8
    .catch Lzqd; {:try_start_8 .. :try_end_8} :catch_2
    .catch Ljava/lang/InterruptedException; {:try_start_8 .. :try_end_8} :catch_1
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_8 .. :try_end_8} :catch_0

    :goto_1e
    move-object/from16 v3, p1

    goto :goto_21

    :catchall_2
    move-exception v0

    move-object v2, v0

    if-eqz v1, :cond_3f

    .line 416
    :try_start_9
    invoke-interface {v1}, Landroid/database/Cursor;->close()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    goto :goto_1f

    :catchall_3
    move-exception v0

    :try_start_a
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :cond_3f
    :goto_1f
    throw v2
    :try_end_a
    .catch Lzqd; {:try_start_a .. :try_end_a} :catch_2
    .catch Ljava/lang/InterruptedException; {:try_start_a .. :try_end_a} :catch_1
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_a .. :try_end_a} :catch_0

    :cond_40
    goto/16 :goto_0

    :catch_0
    move-exception v0

    goto :goto_20

    :catch_1
    move-exception v0

    :goto_20
    const/16 v1, 0x8

    .line 417
    invoke-virtual {v0}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    move-result-object v0

    move-object/from16 v3, p1

    invoke-interface {v3, v1, v0}, Llua;->a(ILjava/lang/String;)V

    goto :goto_22

    :catch_2
    move-exception v0

    move-object/from16 v3, p1

    .line 418
    iget v1, v0, Lzqd;->a:I

    .line 419
    invoke-virtual {v0}, Lzqd;->getMessage()Ljava/lang/String;

    move-result-object v0

    invoke-interface {v3, v1, v0}, Llua;->a(ILjava/lang/String;)V

    goto :goto_22

    :cond_41
    move-object/from16 v3, p1

    .line 420
    invoke-interface {v2}, Ljava/util/Deque;->pollFirst()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, [B

    :goto_21
    const/4 v1, 0x0

    .line 421
    invoke-interface {v3, v0, v1}, Llua;->b([B[B)V

    :goto_22
    return-void

    nop

    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
        :pswitch_7
    .end packed-switch

    :pswitch_data_1
    .packed-switch 0x0
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_f
    .end packed-switch

    :pswitch_data_2
    .packed-switch 0x0
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_17
    .end packed-switch

    :pswitch_data_3
    .packed-switch 0x0
        :pswitch_1f
        :pswitch_1e
        :pswitch_1d
        :pswitch_1c
        :pswitch_1b
        :pswitch_1a
        :pswitch_19
        :pswitch_18
        :pswitch_1f
    .end packed-switch
.end method

.method public final close()V
    .locals 2

    .line 1
    new-instance v0, Lweo;

    .line 2
    .line 3
    const/16 v1, 0x13

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lweo;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lzqf;->c:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method
