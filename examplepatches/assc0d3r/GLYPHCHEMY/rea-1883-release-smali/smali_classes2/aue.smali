.class public final Laue;
.super Ljava/io/FilterOutputStream;
.source "PG"


# static fields
.field private static final a:[B


# instance fields
.field private final b:Laud;

.field private final c:[B

.field private final d:Ljava/nio/ByteBuffer;

.field private e:I

.field private f:I

.field private g:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "Exif\u0000\u0000"

    .line 2
    .line 3
    sget-object v1, Latz;->a:Ljava/nio/charset/Charset;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Laue;->a:[B

    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Ljava/io/OutputStream;Laud;)V
    .locals 2

    .line 1
    new-instance v0, Ljava/io/BufferedOutputStream;

    .line 2
    .line 3
    const/high16 v1, 0x10000

    .line 4
    .line 5
    invoke-direct {v0, p1, v1}, Ljava/io/BufferedOutputStream;-><init>(Ljava/io/OutputStream;I)V

    .line 6
    .line 7
    .line 8
    invoke-direct {p0, v0}, Ljava/io/FilterOutputStream;-><init>(Ljava/io/OutputStream;)V

    .line 9
    .line 10
    .line 11
    const/4 p1, 0x1

    .line 12
    new-array p1, p1, [B

    .line 13
    .line 14
    iput-object p1, p0, Laue;->c:[B

    .line 15
    .line 16
    const/4 p1, 0x4

    .line 17
    invoke-static {p1}, Ljava/nio/ByteBuffer;->allocate(I)Ljava/nio/ByteBuffer;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    iput-object p1, p0, Laue;->d:Ljava/nio/ByteBuffer;

    .line 22
    .line 23
    const/4 p1, 0x0

    .line 24
    iput p1, p0, Laue;->e:I

    .line 25
    .line 26
    iput-object p2, p0, Laue;->b:Laud;

    .line 27
    .line 28
    return-void
.end method

.method private final a(I[BII)I
    .locals 1

    .line 1
    iget-object p0, p0, Laue;->d:Ljava/nio/ByteBuffer;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->position()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    sub-int/2addr p1, v0

    .line 8
    invoke-static {p4, p1}, Ljava/lang/Math;->min(II)I

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    invoke-virtual {p0, p2, p3, p1}, Ljava/nio/ByteBuffer;->put([BII)Ljava/nio/ByteBuffer;

    .line 13
    .line 14
    .line 15
    return p1
.end method


# virtual methods
.method public final write(I)V
    .locals 2

    and-int/lit16 p1, p1, 0xff

    int-to-byte p1, p1

    .line 825
    iget-object v0, p0, Laue;->c:[B

    const/4 v1, 0x0

    aput-byte p1, v0, v1

    .line 826
    invoke-virtual {p0, v0}, Laue;->write([B)V

    return-void
.end method

.method public final write([B)V
    .locals 2

    const/4 v0, 0x0

    .line 824
    array-length v1, p1

    invoke-virtual {p0, p1, v0, v1}, Laue;->write([BII)V

    return-void
.end method

.method public final write([BII)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    move/from16 v3, p3

    .line 8
    .line 9
    :goto_0
    iget v4, v0, Laue;->f:I

    .line 10
    .line 11
    const/4 v5, 0x2

    .line 12
    if-gtz v4, :cond_0

    .line 13
    .line 14
    iget v6, v0, Laue;->g:I

    .line 15
    .line 16
    if-gtz v6, :cond_0

    .line 17
    .line 18
    iget v6, v0, Laue;->e:I

    .line 19
    .line 20
    if-eq v6, v5, :cond_1e

    .line 21
    .line 22
    :cond_0
    if-lez v3, :cond_1e

    .line 23
    .line 24
    if-lez v4, :cond_1

    .line 25
    .line 26
    invoke-static {v3, v4}, Ljava/lang/Math;->min(II)I

    .line 27
    .line 28
    .line 29
    move-result v4

    .line 30
    sub-int/2addr v3, v4

    .line 31
    iget v6, v0, Laue;->f:I

    .line 32
    .line 33
    sub-int/2addr v6, v4

    .line 34
    iput v6, v0, Laue;->f:I

    .line 35
    .line 36
    add-int/2addr v2, v4

    .line 37
    :cond_1
    iget v4, v0, Laue;->g:I

    .line 38
    .line 39
    if-lez v4, :cond_2

    .line 40
    .line 41
    invoke-static {v3, v4}, Ljava/lang/Math;->min(II)I

    .line 42
    .line 43
    .line 44
    move-result v4

    .line 45
    iget-object v6, v0, Laue;->out:Ljava/io/OutputStream;

    .line 46
    .line 47
    invoke-virtual {v6, v1, v2, v4}, Ljava/io/OutputStream;->write([BII)V

    .line 48
    .line 49
    .line 50
    sub-int/2addr v3, v4

    .line 51
    iget v6, v0, Laue;->g:I

    .line 52
    .line 53
    sub-int/2addr v6, v4

    .line 54
    iput v6, v0, Laue;->g:I

    .line 55
    .line 56
    add-int/2addr v2, v4

    .line 57
    :cond_2
    if-eqz v3, :cond_1f

    .line 58
    .line 59
    iget v4, v0, Laue;->e:I

    .line 60
    .line 61
    const/16 v6, -0x1f

    .line 62
    .line 63
    const/4 v7, 0x1

    .line 64
    const/4 v8, 0x0

    .line 65
    const/4 v9, 0x4

    .line 66
    if-eqz v4, :cond_6

    .line 67
    .line 68
    if-ne v4, v7, :cond_1c

    .line 69
    .line 70
    invoke-direct {v0, v9, v1, v2, v3}, Laue;->a(I[BII)I

    .line 71
    .line 72
    .line 73
    move-result v4

    .line 74
    add-int/2addr v2, v4

    .line 75
    sub-int/2addr v3, v4

    .line 76
    iget-object v4, v0, Laue;->d:Ljava/nio/ByteBuffer;

    .line 77
    .line 78
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->position()I

    .line 79
    .line 80
    .line 81
    move-result v7

    .line 82
    if-ne v7, v5, :cond_3

    .line 83
    .line 84
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->getShort()S

    .line 85
    .line 86
    .line 87
    move-result v7

    .line 88
    const/16 v10, -0x27

    .line 89
    .line 90
    if-ne v7, v10, :cond_3

    .line 91
    .line 92
    iget-object v7, v0, Laue;->out:Ljava/io/OutputStream;

    .line 93
    .line 94
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->array()[B

    .line 95
    .line 96
    .line 97
    move-result-object v10

    .line 98
    invoke-virtual {v7, v10, v8, v5}, Ljava/io/OutputStream;->write([BII)V

    .line 99
    .line 100
    .line 101
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->rewind()Ljava/nio/Buffer;

    .line 102
    .line 103
    .line 104
    :cond_3
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->position()I

    .line 105
    .line 106
    .line 107
    move-result v7

    .line 108
    if-lt v7, v9, :cond_1f

    .line 109
    .line 110
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->rewind()Ljava/nio/Buffer;

    .line 111
    .line 112
    .line 113
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->getShort()S

    .line 114
    .line 115
    .line 116
    move-result v7

    .line 117
    if-ne v7, v6, :cond_4

    .line 118
    .line 119
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->getShort()S

    .line 120
    .line 121
    .line 122
    move-result v6

    .line 123
    int-to-char v6, v6

    .line 124
    add-int/lit8 v6, v6, -0x2

    .line 125
    .line 126
    iput v6, v0, Laue;->f:I

    .line 127
    .line 128
    iput v5, v0, Laue;->e:I

    .line 129
    .line 130
    goto :goto_1

    .line 131
    :cond_4
    const/16 v6, -0x40

    .line 132
    .line 133
    if-lt v7, v6, :cond_5

    .line 134
    .line 135
    const/16 v6, -0x31

    .line 136
    .line 137
    if-gt v7, v6, :cond_5

    .line 138
    .line 139
    const/16 v6, -0x3c

    .line 140
    .line 141
    if-eq v7, v6, :cond_5

    .line 142
    .line 143
    const/16 v6, -0x38

    .line 144
    .line 145
    if-eq v7, v6, :cond_5

    .line 146
    .line 147
    const/16 v6, -0x34

    .line 148
    .line 149
    if-eq v7, v6, :cond_5

    .line 150
    .line 151
    iget-object v6, v0, Laue;->out:Ljava/io/OutputStream;

    .line 152
    .line 153
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->array()[B

    .line 154
    .line 155
    .line 156
    move-result-object v7

    .line 157
    invoke-virtual {v6, v7, v8, v9}, Ljava/io/OutputStream;->write([BII)V

    .line 158
    .line 159
    .line 160
    iput v5, v0, Laue;->e:I

    .line 161
    .line 162
    goto :goto_1

    .line 163
    :cond_5
    iget-object v5, v0, Laue;->out:Ljava/io/OutputStream;

    .line 164
    .line 165
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->array()[B

    .line 166
    .line 167
    .line 168
    move-result-object v6

    .line 169
    invoke-virtual {v5, v6, v8, v9}, Ljava/io/OutputStream;->write([BII)V

    .line 170
    .line 171
    .line 172
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->getShort()S

    .line 173
    .line 174
    .line 175
    move-result v5

    .line 176
    int-to-char v5, v5

    .line 177
    add-int/lit8 v5, v5, -0x2

    .line 178
    .line 179
    iput v5, v0, Laue;->g:I

    .line 180
    .line 181
    :goto_1
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->rewind()Ljava/nio/Buffer;

    .line 182
    .line 183
    .line 184
    goto/16 :goto_d

    .line 185
    .line 186
    :cond_6
    invoke-direct {v0, v5, v1, v2, v3}, Laue;->a(I[BII)I

    .line 187
    .line 188
    .line 189
    move-result v4

    .line 190
    add-int/2addr v2, v4

    .line 191
    sub-int/2addr v3, v4

    .line 192
    iget-object v4, v0, Laue;->d:Ljava/nio/ByteBuffer;

    .line 193
    .line 194
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->position()I

    .line 195
    .line 196
    .line 197
    move-result v10

    .line 198
    if-lt v10, v5, :cond_1f

    .line 199
    .line 200
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->rewind()Ljava/nio/Buffer;

    .line 201
    .line 202
    .line 203
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->getShort()S

    .line 204
    .line 205
    .line 206
    move-result v10

    .line 207
    const/16 v11, -0x28

    .line 208
    .line 209
    if-ne v10, v11, :cond_1d

    .line 210
    .line 211
    iget-object v10, v0, Laue;->out:Ljava/io/OutputStream;

    .line 212
    .line 213
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->array()[B

    .line 214
    .line 215
    .line 216
    move-result-object v11

    .line 217
    invoke-virtual {v10, v11, v8, v5}, Ljava/io/OutputStream;->write([BII)V

    .line 218
    .line 219
    .line 220
    iput v7, v0, Laue;->e:I

    .line 221
    .line 222
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->rewind()Ljava/nio/Buffer;

    .line 223
    .line 224
    .line 225
    new-instance v4, Lats;

    .line 226
    .line 227
    iget-object v10, v0, Laue;->out:Ljava/io/OutputStream;

    .line 228
    .line 229
    sget-object v11, Ljava/nio/ByteOrder;->BIG_ENDIAN:Ljava/nio/ByteOrder;

    .line 230
    .line 231
    invoke-direct {v4, v10, v11}, Lats;-><init>(Ljava/io/OutputStream;Ljava/nio/ByteOrder;)V

    .line 232
    .line 233
    .line 234
    invoke-virtual {v4, v6}, Lats;->b(S)V

    .line 235
    .line 236
    .line 237
    sget-object v6, Laud;->b:Ljava/lang/String;

    .line 238
    .line 239
    new-array v6, v9, [I

    .line 240
    .line 241
    new-array v10, v9, [I

    .line 242
    .line 243
    sget-object v11, Laud;->d:[Lwnk;

    .line 244
    .line 245
    move v12, v8

    .line 246
    :goto_2
    if-ge v12, v9, :cond_8

    .line 247
    .line 248
    aget-object v13, v11, v12

    .line 249
    .line 250
    move v14, v8

    .line 251
    :goto_3
    if-ge v14, v9, :cond_7

    .line 252
    .line 253
    iget-object v15, v0, Laue;->b:Laud;

    .line 254
    .line 255
    invoke-virtual {v15, v14}, Laud;->a(I)Ljava/util/Map;

    .line 256
    .line 257
    .line 258
    move-result-object v15

    .line 259
    iget-object v9, v13, Lwnk;->d:Ljava/lang/Object;

    .line 260
    .line 261
    invoke-interface {v15, v9}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 262
    .line 263
    .line 264
    add-int/lit8 v14, v14, 0x1

    .line 265
    .line 266
    const/4 v9, 0x4

    .line 267
    goto :goto_3

    .line 268
    :cond_7
    add-int/lit8 v12, v12, 0x1

    .line 269
    .line 270
    const/4 v9, 0x4

    .line 271
    goto :goto_2

    .line 272
    :cond_8
    iget-object v9, v0, Laue;->b:Laud;

    .line 273
    .line 274
    invoke-virtual {v9, v7}, Laud;->a(I)Ljava/util/Map;

    .line 275
    .line 276
    .line 277
    move-result-object v12

    .line 278
    invoke-interface {v12}, Ljava/util/Map;->isEmpty()Z

    .line 279
    .line 280
    .line 281
    move-result v12

    .line 282
    const-wide/16 v13, 0x0

    .line 283
    .line 284
    if-nez v12, :cond_9

    .line 285
    .line 286
    invoke-virtual {v9, v8}, Laud;->a(I)Ljava/util/Map;

    .line 287
    .line 288
    .line 289
    move-result-object v12

    .line 290
    aget-object v15, v11, v7

    .line 291
    .line 292
    iget-object v15, v15, Lwnk;->d:Ljava/lang/Object;

    .line 293
    .line 294
    iget-object v7, v9, Laud;->c:Ljava/nio/ByteOrder;

    .line 295
    .line 296
    invoke-static {v13, v14, v7}, Latz;->b(JLjava/nio/ByteOrder;)Latz;

    .line 297
    .line 298
    .line 299
    move-result-object v7

    .line 300
    invoke-interface {v12, v15, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 301
    .line 302
    .line 303
    :cond_9
    invoke-virtual {v9, v5}, Laud;->a(I)Ljava/util/Map;

    .line 304
    .line 305
    .line 306
    move-result-object v7

    .line 307
    invoke-interface {v7}, Ljava/util/Map;->isEmpty()Z

    .line 308
    .line 309
    .line 310
    move-result v7

    .line 311
    if-nez v7, :cond_a

    .line 312
    .line 313
    invoke-virtual {v9, v8}, Laud;->a(I)Ljava/util/Map;

    .line 314
    .line 315
    .line 316
    move-result-object v7

    .line 317
    aget-object v12, v11, v5

    .line 318
    .line 319
    iget-object v12, v12, Lwnk;->d:Ljava/lang/Object;

    .line 320
    .line 321
    iget-object v15, v9, Laud;->c:Ljava/nio/ByteOrder;

    .line 322
    .line 323
    invoke-static {v13, v14, v15}, Latz;->b(JLjava/nio/ByteOrder;)Latz;

    .line 324
    .line 325
    .line 326
    move-result-object v15

    .line 327
    invoke-interface {v7, v12, v15}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 328
    .line 329
    .line 330
    :cond_a
    const/4 v7, 0x3

    .line 331
    invoke-virtual {v9, v7}, Laud;->a(I)Ljava/util/Map;

    .line 332
    .line 333
    .line 334
    move-result-object v12

    .line 335
    invoke-interface {v12}, Ljava/util/Map;->isEmpty()Z

    .line 336
    .line 337
    .line 338
    move-result v12

    .line 339
    if-nez v12, :cond_b

    .line 340
    .line 341
    const/4 v12, 0x1

    .line 342
    invoke-virtual {v9, v12}, Laud;->a(I)Ljava/util/Map;

    .line 343
    .line 344
    .line 345
    move-result-object v15

    .line 346
    aget-object v12, v11, v7

    .line 347
    .line 348
    iget-object v12, v12, Lwnk;->d:Ljava/lang/Object;

    .line 349
    .line 350
    iget-object v7, v9, Laud;->c:Ljava/nio/ByteOrder;

    .line 351
    .line 352
    invoke-static {v13, v14, v7}, Latz;->b(JLjava/nio/ByteOrder;)Latz;

    .line 353
    .line 354
    .line 355
    move-result-object v7

    .line 356
    invoke-interface {v15, v12, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 357
    .line 358
    .line 359
    :cond_b
    move v7, v8

    .line 360
    const/4 v12, 0x4

    .line 361
    :goto_4
    if-ge v7, v12, :cond_e

    .line 362
    .line 363
    invoke-virtual {v9, v7}, Laud;->a(I)Ljava/util/Map;

    .line 364
    .line 365
    .line 366
    move-result-object v12

    .line 367
    invoke-interface {v12}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 368
    .line 369
    .line 370
    move-result-object v12

    .line 371
    invoke-interface {v12}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 372
    .line 373
    .line 374
    move-result-object v12

    .line 375
    move v15, v8

    .line 376
    :goto_5
    invoke-interface {v12}, Ljava/util/Iterator;->hasNext()Z

    .line 377
    .line 378
    .line 379
    move-result v16

    .line 380
    if-eqz v16, :cond_d

    .line 381
    .line 382
    invoke-interface {v12}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 383
    .line 384
    .line 385
    move-result-object v16

    .line 386
    check-cast v16, Ljava/util/Map$Entry;

    .line 387
    .line 388
    invoke-interface/range {v16 .. v16}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 389
    .line 390
    .line 391
    move-result-object v16

    .line 392
    check-cast v16, Latz;

    .line 393
    .line 394
    invoke-virtual/range {v16 .. v16}, Latz;->a()I

    .line 395
    .line 396
    .line 397
    move-result v13

    .line 398
    const/4 v14, 0x4

    .line 399
    if-le v13, v14, :cond_c

    .line 400
    .line 401
    add-int/2addr v15, v13

    .line 402
    :cond_c
    goto :goto_5

    .line 403
    :cond_d
    aget v12, v10, v7

    .line 404
    .line 405
    add-int/2addr v12, v15

    .line 406
    aput v12, v10, v7

    .line 407
    .line 408
    add-int/lit8 v7, v7, 0x1

    .line 409
    .line 410
    const/4 v12, 0x4

    .line 411
    goto :goto_4

    .line 412
    :cond_e
    const/16 v7, 0x8

    .line 413
    .line 414
    move v12, v8

    .line 415
    :goto_6
    const/4 v14, 0x4

    .line 416
    if-ge v12, v14, :cond_10

    .line 417
    .line 418
    invoke-virtual {v9, v12}, Laud;->a(I)Ljava/util/Map;

    .line 419
    .line 420
    .line 421
    move-result-object v13

    .line 422
    invoke-interface {v13}, Ljava/util/Map;->isEmpty()Z

    .line 423
    .line 424
    .line 425
    move-result v13

    .line 426
    if-nez v13, :cond_f

    .line 427
    .line 428
    aput v7, v6, v12

    .line 429
    .line 430
    invoke-virtual {v9, v12}, Laud;->a(I)Ljava/util/Map;

    .line 431
    .line 432
    .line 433
    move-result-object v13

    .line 434
    invoke-interface {v13}, Ljava/util/Map;->size()I

    .line 435
    .line 436
    .line 437
    move-result v13

    .line 438
    mul-int/lit8 v13, v13, 0xc

    .line 439
    .line 440
    add-int/lit8 v13, v13, 0x6

    .line 441
    .line 442
    aget v14, v10, v12

    .line 443
    .line 444
    add-int/2addr v13, v14

    .line 445
    add-int/2addr v7, v13

    .line 446
    :cond_f
    add-int/lit8 v12, v12, 0x1

    .line 447
    .line 448
    goto :goto_6

    .line 449
    :cond_10
    add-int/lit8 v7, v7, 0x8

    .line 450
    .line 451
    const/4 v12, 0x1

    .line 452
    invoke-virtual {v9, v12}, Laud;->a(I)Ljava/util/Map;

    .line 453
    .line 454
    .line 455
    move-result-object v10

    .line 456
    invoke-interface {v10}, Ljava/util/Map;->isEmpty()Z

    .line 457
    .line 458
    .line 459
    move-result v10

    .line 460
    if-nez v10, :cond_11

    .line 461
    .line 462
    invoke-virtual {v9, v8}, Laud;->a(I)Ljava/util/Map;

    .line 463
    .line 464
    .line 465
    move-result-object v10

    .line 466
    aget-object v13, v11, v12

    .line 467
    .line 468
    iget-object v13, v13, Lwnk;->d:Ljava/lang/Object;

    .line 469
    .line 470
    aget v14, v6, v12

    .line 471
    .line 472
    int-to-long v14, v14

    .line 473
    iget-object v12, v9, Laud;->c:Ljava/nio/ByteOrder;

    .line 474
    .line 475
    invoke-static {v14, v15, v12}, Latz;->b(JLjava/nio/ByteOrder;)Latz;

    .line 476
    .line 477
    .line 478
    move-result-object v12

    .line 479
    invoke-interface {v10, v13, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 480
    .line 481
    .line 482
    :cond_11
    invoke-virtual {v9, v5}, Laud;->a(I)Ljava/util/Map;

    .line 483
    .line 484
    .line 485
    move-result-object v10

    .line 486
    invoke-interface {v10}, Ljava/util/Map;->isEmpty()Z

    .line 487
    .line 488
    .line 489
    move-result v10

    .line 490
    if-nez v10, :cond_12

    .line 491
    .line 492
    invoke-virtual {v9, v8}, Laud;->a(I)Ljava/util/Map;

    .line 493
    .line 494
    .line 495
    move-result-object v10

    .line 496
    aget-object v12, v11, v5

    .line 497
    .line 498
    iget-object v12, v12, Lwnk;->d:Ljava/lang/Object;

    .line 499
    .line 500
    aget v13, v6, v5

    .line 501
    .line 502
    int-to-long v13, v13

    .line 503
    iget-object v15, v9, Laud;->c:Ljava/nio/ByteOrder;

    .line 504
    .line 505
    invoke-static {v13, v14, v15}, Latz;->b(JLjava/nio/ByteOrder;)Latz;

    .line 506
    .line 507
    .line 508
    move-result-object v13

    .line 509
    invoke-interface {v10, v12, v13}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 510
    .line 511
    .line 512
    :cond_12
    const/4 v10, 0x3

    .line 513
    invoke-virtual {v9, v10}, Laud;->a(I)Ljava/util/Map;

    .line 514
    .line 515
    .line 516
    move-result-object v12

    .line 517
    invoke-interface {v12}, Ljava/util/Map;->isEmpty()Z

    .line 518
    .line 519
    .line 520
    move-result v12

    .line 521
    if-nez v12, :cond_13

    .line 522
    .line 523
    const/4 v12, 0x1

    .line 524
    invoke-virtual {v9, v12}, Laud;->a(I)Ljava/util/Map;

    .line 525
    .line 526
    .line 527
    move-result-object v12

    .line 528
    aget-object v11, v11, v10

    .line 529
    .line 530
    iget-object v11, v11, Lwnk;->d:Ljava/lang/Object;

    .line 531
    .line 532
    aget v10, v6, v10

    .line 533
    .line 534
    int-to-long v13, v10

    .line 535
    iget-object v10, v9, Laud;->c:Ljava/nio/ByteOrder;

    .line 536
    .line 537
    invoke-static {v13, v14, v10}, Latz;->b(JLjava/nio/ByteOrder;)Latz;

    .line 538
    .line 539
    .line 540
    move-result-object v10

    .line 541
    invoke-interface {v12, v11, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 542
    .line 543
    .line 544
    :cond_13
    int-to-short v7, v7

    .line 545
    invoke-virtual {v4, v7}, Lats;->b(S)V

    .line 546
    .line 547
    .line 548
    sget-object v7, Laue;->a:[B

    .line 549
    .line 550
    invoke-virtual {v4, v7}, Lats;->write([B)V

    .line 551
    .line 552
    .line 553
    iget-object v7, v9, Laud;->c:Ljava/nio/ByteOrder;

    .line 554
    .line 555
    sget-object v10, Ljava/nio/ByteOrder;->BIG_ENDIAN:Ljava/nio/ByteOrder;

    .line 556
    .line 557
    if-ne v7, v10, :cond_14

    .line 558
    .line 559
    const/16 v10, 0x4d4d

    .line 560
    .line 561
    goto :goto_7

    .line 562
    :cond_14
    const/16 v10, 0x4949

    .line 563
    .line 564
    :goto_7
    invoke-virtual {v4, v10}, Lats;->b(S)V

    .line 565
    .line 566
    .line 567
    iput-object v7, v4, Lats;->b:Ljava/nio/ByteOrder;

    .line 568
    .line 569
    const/16 v7, 0x2a

    .line 570
    .line 571
    invoke-virtual {v4, v7}, Lats;->b(S)V

    .line 572
    .line 573
    .line 574
    const-wide/16 v10, 0x8

    .line 575
    .line 576
    invoke-virtual {v4, v10, v11}, Lats;->c(J)V

    .line 577
    .line 578
    .line 579
    move v7, v8

    .line 580
    const/4 v14, 0x4

    .line 581
    :goto_8
    if-ge v7, v14, :cond_1b

    .line 582
    .line 583
    invoke-virtual {v9, v7}, Laud;->a(I)Ljava/util/Map;

    .line 584
    .line 585
    .line 586
    move-result-object v10

    .line 587
    invoke-interface {v10}, Ljava/util/Map;->isEmpty()Z

    .line 588
    .line 589
    .line 590
    move-result v10

    .line 591
    if-nez v10, :cond_19

    .line 592
    .line 593
    invoke-virtual {v9, v7}, Laud;->a(I)Ljava/util/Map;

    .line 594
    .line 595
    .line 596
    move-result-object v10

    .line 597
    invoke-interface {v10}, Ljava/util/Map;->size()I

    .line 598
    .line 599
    .line 600
    move-result v10

    .line 601
    int-to-short v10, v10

    .line 602
    invoke-virtual {v4, v10}, Lats;->b(S)V

    .line 603
    .line 604
    .line 605
    aget v10, v6, v7

    .line 606
    .line 607
    add-int/2addr v10, v5

    .line 608
    invoke-virtual {v9, v7}, Laud;->a(I)Ljava/util/Map;

    .line 609
    .line 610
    .line 611
    move-result-object v11

    .line 612
    invoke-interface {v11}, Ljava/util/Map;->size()I

    .line 613
    .line 614
    .line 615
    move-result v11

    .line 616
    mul-int/lit8 v11, v11, 0xc

    .line 617
    .line 618
    add-int/2addr v10, v11

    .line 619
    const/4 v14, 0x4

    .line 620
    add-int/2addr v10, v14

    .line 621
    invoke-virtual {v9, v7}, Laud;->a(I)Ljava/util/Map;

    .line 622
    .line 623
    .line 624
    move-result-object v11

    .line 625
    invoke-interface {v11}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 626
    .line 627
    .line 628
    move-result-object v11

    .line 629
    invoke-interface {v11}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 630
    .line 631
    .line 632
    move-result-object v11

    .line 633
    :goto_9
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 634
    .line 635
    .line 636
    move-result v12

    .line 637
    if-eqz v12, :cond_17

    .line 638
    .line 639
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 640
    .line 641
    .line 642
    move-result-object v12

    .line 643
    check-cast v12, Ljava/util/Map$Entry;

    .line 644
    .line 645
    sget-object v13, Lauc;->a:Ljava/util/List;

    .line 646
    .line 647
    invoke-interface {v13, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 648
    .line 649
    .line 650
    move-result-object v13

    .line 651
    check-cast v13, Ljava/util/HashMap;

    .line 652
    .line 653
    invoke-interface {v12}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 654
    .line 655
    .line 656
    move-result-object v14

    .line 657
    invoke-virtual {v13, v14}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 658
    .line 659
    .line 660
    move-result-object v13

    .line 661
    check-cast v13, Lwnk;

    .line 662
    .line 663
    new-instance v14, Ljava/lang/StringBuilder;

    .line 664
    .line 665
    const-string v15, "Tag not supported: "

    .line 666
    .line 667
    invoke-direct {v14, v15}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 668
    .line 669
    .line 670
    invoke-interface {v12}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 671
    .line 672
    .line 673
    move-result-object v15

    .line 674
    check-cast v15, Ljava/lang/String;

    .line 675
    .line 676
    invoke-virtual {v14, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 677
    .line 678
    .line 679
    const-string v15, ". Tag needs to be ported from ExifInterface to ExifData."

    .line 680
    .line 681
    invoke-virtual {v14, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 682
    .line 683
    .line 684
    invoke-virtual {v14}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 685
    .line 686
    .line 687
    move-result-object v14

    .line 688
    invoke-static {v13, v14}, Lbou;->n(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 689
    .line 690
    .line 691
    invoke-interface {v12}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 692
    .line 693
    .line 694
    move-result-object v12

    .line 695
    check-cast v12, Latz;

    .line 696
    .line 697
    invoke-virtual {v12}, Latz;->a()I

    .line 698
    .line 699
    .line 700
    move-result v14

    .line 701
    iget v13, v13, Lwnk;->b:I

    .line 702
    .line 703
    int-to-short v13, v13

    .line 704
    invoke-virtual {v4, v13}, Lats;->b(S)V

    .line 705
    .line 706
    .line 707
    iget v13, v12, Latz;->d:I

    .line 708
    .line 709
    int-to-short v13, v13

    .line 710
    invoke-virtual {v4, v13}, Lats;->b(S)V

    .line 711
    .line 712
    .line 713
    iget v13, v12, Latz;->e:I

    .line 714
    .line 715
    invoke-virtual {v4, v13}, Lats;->a(I)V

    .line 716
    .line 717
    .line 718
    const/4 v13, 0x4

    .line 719
    move-object v15, v6

    .line 720
    if-le v14, v13, :cond_15

    .line 721
    .line 722
    int-to-long v5, v10

    .line 723
    invoke-virtual {v4, v5, v6}, Lats;->c(J)V

    .line 724
    .line 725
    .line 726
    add-int/2addr v10, v14

    .line 727
    goto :goto_b

    .line 728
    :cond_15
    iget-object v5, v12, Latz;->f:[B

    .line 729
    .line 730
    invoke-virtual {v4, v5}, Lats;->write([B)V

    .line 731
    .line 732
    .line 733
    if-ge v14, v13, :cond_16

    .line 734
    .line 735
    :goto_a
    if-ge v14, v13, :cond_16

    .line 736
    .line 737
    iget-object v5, v4, Lats;->a:Ljava/io/OutputStream;

    .line 738
    .line 739
    invoke-virtual {v5, v8}, Ljava/io/OutputStream;->write(I)V

    .line 740
    .line 741
    .line 742
    add-int/lit8 v14, v14, 0x1

    .line 743
    .line 744
    const/4 v13, 0x4

    .line 745
    goto :goto_a

    .line 746
    :cond_16
    :goto_b
    move-object v6, v15

    .line 747
    goto :goto_9

    .line 748
    :cond_17
    move-object v15, v6

    .line 749
    const-wide/16 v5, 0x0

    .line 750
    .line 751
    invoke-virtual {v4, v5, v6}, Lats;->c(J)V

    .line 752
    .line 753
    .line 754
    invoke-virtual {v9, v7}, Laud;->a(I)Ljava/util/Map;

    .line 755
    .line 756
    .line 757
    move-result-object v10

    .line 758
    invoke-interface {v10}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 759
    .line 760
    .line 761
    move-result-object v10

    .line 762
    invoke-interface {v10}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 763
    .line 764
    .line 765
    move-result-object v10

    .line 766
    :goto_c
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 767
    .line 768
    .line 769
    move-result v11

    .line 770
    if-eqz v11, :cond_1a

    .line 771
    .line 772
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 773
    .line 774
    .line 775
    move-result-object v11

    .line 776
    check-cast v11, Ljava/util/Map$Entry;

    .line 777
    .line 778
    invoke-interface {v11}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 779
    .line 780
    .line 781
    move-result-object v11

    .line 782
    check-cast v11, Latz;

    .line 783
    .line 784
    iget-object v11, v11, Latz;->f:[B

    .line 785
    .line 786
    array-length v12, v11

    .line 787
    const/4 v14, 0x4

    .line 788
    if-le v12, v14, :cond_18

    .line 789
    .line 790
    invoke-virtual {v4, v11, v8, v12}, Lats;->write([BII)V

    .line 791
    .line 792
    .line 793
    :cond_18
    goto :goto_c

    .line 794
    :cond_19
    move-object v15, v6

    .line 795
    :cond_1a
    const/4 v14, 0x4

    .line 796
    add-int/lit8 v7, v7, 0x1

    .line 797
    .line 798
    move-object v6, v15

    .line 799
    const/4 v5, 0x2

    .line 800
    goto/16 :goto_8

    .line 801
    .line 802
    :cond_1b
    sget-object v5, Ljava/nio/ByteOrder;->BIG_ENDIAN:Ljava/nio/ByteOrder;

    .line 803
    .line 804
    iput-object v5, v4, Lats;->b:Ljava/nio/ByteOrder;

    .line 805
    .line 806
    :cond_1c
    :goto_d
    goto/16 :goto_0

    .line 807
    .line 808
    :cond_1d
    new-instance v0, Ljava/io/IOException;

    .line 809
    .line 810
    const-string v1, "Not a valid jpeg image, cannot write exif"

    .line 811
    .line 812
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 813
    .line 814
    .line 815
    throw v0

    .line 816
    :cond_1e
    if-lez v3, :cond_1f

    .line 817
    .line 818
    iget-object v0, v0, Laue;->out:Ljava/io/OutputStream;

    .line 819
    .line 820
    invoke-virtual {v0, v1, v2, v3}, Ljava/io/OutputStream;->write([BII)V

    .line 821
    .line 822
    .line 823
    :cond_1f
    return-void
.end method
