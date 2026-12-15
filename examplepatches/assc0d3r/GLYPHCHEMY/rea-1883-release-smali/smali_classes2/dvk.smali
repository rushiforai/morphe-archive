.class public final Ldvk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldvg;


# instance fields
.field public a:Ljava/nio/ByteBuffer;

.field public b:[B

.field public c:[B

.field public d:[I

.field public e:I

.field public f:Ldvi;

.field public g:Landroid/graphics/Bitmap;

.field public h:Ljava/lang/Boolean;

.field public i:Landroid/graphics/Bitmap$Config;

.field public final j:Lgna;

.field private k:[I

.field private final l:[I

.field private m:[S

.field private n:[B

.field private o:[B

.field private p:Z

.field private q:I

.field private r:I

.field private s:I

.field private t:I


# direct methods
.method static constructor <clinit>()V
    .locals 0

    .line 1
    return-void
.end method

.method public constructor <init>(Lgna;Ldvi;Ljava/nio/ByteBuffer;I)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/16 v0, 0x100

    .line 5
    .line 6
    new-array v0, v0, [I

    .line 7
    .line 8
    iput-object v0, p0, Ldvk;->l:[I

    .line 9
    .line 10
    sget-object v0, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    .line 11
    .line 12
    iput-object v0, p0, Ldvk;->i:Landroid/graphics/Bitmap$Config;

    .line 13
    .line 14
    iput-object p1, p0, Ldvk;->j:Lgna;

    .line 15
    .line 16
    new-instance p1, Ldvi;

    .line 17
    .line 18
    invoke-direct {p1}, Ldvi;-><init>()V

    .line 19
    .line 20
    .line 21
    iput-object p1, p0, Ldvk;->f:Ldvi;

    .line 22
    .line 23
    invoke-virtual {p0, p2, p3, p4}, Ldvk;->c(Ldvi;Ljava/nio/ByteBuffer;I)V

    .line 24
    .line 25
    .line 26
    return-void
.end method

.method private final d()I
    .locals 0

    .line 1
    iget-object p0, p0, Ldvk;->a:Ljava/nio/ByteBuffer;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->get()B

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    and-int/lit16 p0, p0, 0xff

    .line 8
    .line 9
    return p0
.end method

.method private final e()Landroid/graphics/Bitmap;
    .locals 3

    .line 1
    iget-object v0, p0, Ldvk;->h:Ljava/lang/Boolean;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Ldvk;->i:Landroid/graphics/Bitmap$Config;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    sget-object v0, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    .line 15
    .line 16
    :goto_0
    iget-object v1, p0, Ldvk;->j:Lgna;

    .line 17
    .line 18
    iget v2, p0, Ldvk;->t:I

    .line 19
    .line 20
    iget p0, p0, Ldvk;->s:I

    .line 21
    .line 22
    iget-object v1, v1, Lgna;->a:Ljava/lang/Object;

    .line 23
    .line 24
    invoke-interface {v1, v2, p0, v0}, Ldys;->b(IILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    const/4 v0, 0x1

    .line 29
    invoke-virtual {p0, v0}, Landroid/graphics/Bitmap;->setHasAlpha(Z)V

    .line 30
    .line 31
    .line 32
    return-object p0
.end method


# virtual methods
.method public final declared-synchronized a()Landroid/graphics/Bitmap;
    .locals 37

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    :try_start_0
    iget-object v0, v1, Ldvk;->f:Ldvi;

    .line 5
    .line 6
    iget v0, v0, Ldvi;->c:I

    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    if-lez v0, :cond_0

    .line 10
    .line 11
    iget v0, v1, Ldvk;->e:I

    .line 12
    .line 13
    if-gez v0, :cond_1

    .line 14
    .line 15
    :cond_0
    iput v2, v1, Ldvk;->q:I

    .line 16
    .line 17
    :cond_1
    iget v0, v1, Ldvk;->q:I

    .line 18
    .line 19
    const/4 v3, 0x0

    .line 20
    if-eq v0, v2, :cond_43

    .line 21
    .line 22
    const/4 v4, 0x2

    .line 23
    if-eq v0, v4, :cond_43

    .line 24
    .line 25
    const/4 v0, 0x0

    .line 26
    iput v0, v1, Ldvk;->q:I

    .line 27
    .line 28
    iget-object v5, v1, Ldvk;->b:[B

    .line 29
    .line 30
    const/16 v6, 0xff

    .line 31
    .line 32
    if-nez v5, :cond_2

    .line 33
    .line 34
    iget-object v5, v1, Ldvk;->j:Lgna;

    .line 35
    .line 36
    invoke-virtual {v5, v6}, Lgna;->r(I)[B

    .line 37
    .line 38
    .line 39
    move-result-object v5

    .line 40
    iput-object v5, v1, Ldvk;->b:[B

    .line 41
    .line 42
    :cond_2
    iget-object v5, v1, Ldvk;->f:Ldvi;

    .line 43
    .line 44
    iget-object v5, v5, Ldvi;->e:Ljava/util/List;

    .line 45
    .line 46
    iget v7, v1, Ldvk;->e:I

    .line 47
    .line 48
    invoke-interface {v5, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v5

    .line 52
    check-cast v5, Ldvh;

    .line 53
    .line 54
    iget v7, v1, Ldvk;->e:I

    .line 55
    .line 56
    const/4 v8, -0x1

    .line 57
    add-int/2addr v7, v8

    .line 58
    if-ltz v7, :cond_3

    .line 59
    .line 60
    iget-object v9, v1, Ldvk;->f:Ldvi;

    .line 61
    .line 62
    iget-object v9, v9, Ldvi;->e:Ljava/util/List;

    .line 63
    .line 64
    invoke-interface {v9, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v7

    .line 68
    check-cast v7, Ldvh;

    .line 69
    .line 70
    goto :goto_0

    .line 71
    :cond_3
    move-object v7, v3

    .line 72
    :goto_0
    iget-object v9, v5, Ldvh;->k:[I

    .line 73
    .line 74
    if-nez v9, :cond_4

    .line 75
    .line 76
    iget-object v9, v1, Ldvk;->f:Ldvi;

    .line 77
    .line 78
    iget-object v9, v9, Ldvi;->a:[I

    .line 79
    .line 80
    :cond_4
    iput-object v9, v1, Ldvk;->k:[I

    .line 81
    .line 82
    if-nez v9, :cond_5

    .line 83
    .line 84
    iput v2, v1, Ldvk;->q:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 85
    .line 86
    monitor-exit p0

    .line 87
    return-object v3

    .line 88
    :cond_5
    :try_start_1
    iget-boolean v10, v5, Ldvh;->f:Z

    .line 89
    .line 90
    if-eqz v10, :cond_6

    .line 91
    .line 92
    iget-object v10, v1, Ldvk;->l:[I

    .line 93
    .line 94
    const/16 v11, 0x100

    .line 95
    .line 96
    invoke-static {v9, v0, v10, v0, v11}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 97
    .line 98
    .line 99
    iput-object v10, v1, Ldvk;->k:[I

    .line 100
    .line 101
    iget v9, v5, Ldvh;->h:I

    .line 102
    .line 103
    aput v0, v10, v9

    .line 104
    .line 105
    iget v9, v5, Ldvh;->g:I

    .line 106
    .line 107
    if-ne v9, v4, :cond_6

    .line 108
    .line 109
    iget v9, v1, Ldvk;->e:I

    .line 110
    .line 111
    if-nez v9, :cond_6

    .line 112
    .line 113
    sget-object v9, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 114
    .line 115
    iput-object v9, v1, Ldvk;->h:Ljava/lang/Boolean;

    .line 116
    .line 117
    :cond_6
    iget-object v10, v1, Ldvk;->d:[I

    .line 118
    .line 119
    if-nez v7, :cond_8

    .line 120
    .line 121
    iget-object v9, v1, Ldvk;->g:Landroid/graphics/Bitmap;

    .line 122
    .line 123
    if-eqz v9, :cond_7

    .line 124
    .line 125
    iget-object v11, v1, Ldvk;->j:Lgna;

    .line 126
    .line 127
    invoke-virtual {v11, v9}, Lgna;->p(Landroid/graphics/Bitmap;)V

    .line 128
    .line 129
    .line 130
    :cond_7
    iput-object v3, v1, Ldvk;->g:Landroid/graphics/Bitmap;

    .line 131
    .line 132
    invoke-static {v10, v0}, Ljava/util/Arrays;->fill([II)V

    .line 133
    .line 134
    .line 135
    :cond_8
    const/4 v3, 0x3

    .line 136
    if-eqz v7, :cond_9

    .line 137
    .line 138
    iget v9, v7, Ldvh;->g:I

    .line 139
    .line 140
    if-ne v9, v3, :cond_9

    .line 141
    .line 142
    iget-object v9, v1, Ldvk;->g:Landroid/graphics/Bitmap;

    .line 143
    .line 144
    if-nez v9, :cond_9

    .line 145
    .line 146
    invoke-static {v10, v0}, Ljava/util/Arrays;->fill([II)V

    .line 147
    .line 148
    .line 149
    :cond_9
    if-eqz v7, :cond_e

    .line 150
    .line 151
    iget v9, v7, Ldvh;->g:I

    .line 152
    .line 153
    if-lez v9, :cond_e

    .line 154
    .line 155
    if-ne v9, v4, :cond_d

    .line 156
    .line 157
    iget-boolean v9, v5, Ldvh;->f:Z

    .line 158
    .line 159
    if-nez v9, :cond_a

    .line 160
    .line 161
    iget-object v9, v1, Ldvk;->f:Ldvi;

    .line 162
    .line 163
    iget v11, v9, Ldvi;->l:I

    .line 164
    .line 165
    iget-object v12, v5, Ldvh;->k:[I

    .line 166
    .line 167
    if-eqz v12, :cond_b

    .line 168
    .line 169
    iget v9, v9, Ldvi;->j:I

    .line 170
    .line 171
    iget v12, v5, Ldvh;->h:I

    .line 172
    .line 173
    if-ne v9, v12, :cond_b

    .line 174
    .line 175
    :cond_a
    move v11, v0

    .line 176
    :cond_b
    iget v9, v7, Ldvh;->d:I

    .line 177
    .line 178
    iget v12, v1, Ldvk;->r:I

    .line 179
    .line 180
    div-int/2addr v9, v12

    .line 181
    iget v13, v7, Ldvh;->b:I

    .line 182
    .line 183
    div-int/2addr v13, v12

    .line 184
    iget v14, v7, Ldvh;->c:I

    .line 185
    .line 186
    div-int/2addr v14, v12

    .line 187
    iget v7, v7, Ldvh;->a:I

    .line 188
    .line 189
    div-int/2addr v7, v12

    .line 190
    iget v12, v1, Ldvk;->t:I

    .line 191
    .line 192
    mul-int/2addr v13, v12

    .line 193
    add-int/2addr v13, v7

    .line 194
    mul-int/2addr v9, v12

    .line 195
    move v7, v13

    .line 196
    :goto_1
    add-int v12, v13, v9

    .line 197
    .line 198
    if-ge v7, v12, :cond_e

    .line 199
    .line 200
    add-int v12, v7, v14

    .line 201
    .line 202
    move v15, v7

    .line 203
    :goto_2
    if-ge v15, v12, :cond_c

    .line 204
    .line 205
    aput v11, v10, v15

    .line 206
    .line 207
    add-int/lit8 v15, v15, 0x1

    .line 208
    .line 209
    goto :goto_2

    .line 210
    :cond_c
    iget v12, v1, Ldvk;->t:I

    .line 211
    .line 212
    add-int/2addr v7, v12

    .line 213
    goto :goto_1

    .line 214
    :cond_d
    if-ne v9, v3, :cond_e

    .line 215
    .line 216
    iget-object v9, v1, Ldvk;->g:Landroid/graphics/Bitmap;

    .line 217
    .line 218
    if-eqz v9, :cond_e

    .line 219
    .line 220
    iget v12, v1, Ldvk;->t:I

    .line 221
    .line 222
    iget v7, v1, Ldvk;->s:I

    .line 223
    .line 224
    const/4 v11, 0x0

    .line 225
    const/4 v13, 0x0

    .line 226
    const/4 v14, 0x0

    .line 227
    move v15, v12

    .line 228
    move/from16 v16, v7

    .line 229
    .line 230
    invoke-virtual/range {v9 .. v16}, Landroid/graphics/Bitmap;->getPixels([IIIIIII)V

    .line 231
    .line 232
    .line 233
    :cond_e
    if-eqz v5, :cond_f

    .line 234
    .line 235
    iget-object v7, v1, Ldvk;->a:Ljava/nio/ByteBuffer;

    .line 236
    .line 237
    iget v9, v5, Ldvh;->j:I

    .line 238
    .line 239
    invoke-virtual {v7, v9}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 240
    .line 241
    .line 242
    iget v7, v5, Ldvh;->c:I

    .line 243
    .line 244
    iget v9, v5, Ldvh;->d:I

    .line 245
    .line 246
    mul-int/2addr v7, v9

    .line 247
    goto :goto_3

    .line 248
    :cond_f
    iget-object v7, v1, Ldvk;->f:Ldvi;

    .line 249
    .line 250
    iget v9, v7, Ldvi;->f:I

    .line 251
    .line 252
    iget v7, v7, Ldvi;->g:I

    .line 253
    .line 254
    mul-int/2addr v7, v9

    .line 255
    :goto_3
    iget-object v9, v1, Ldvk;->c:[B

    .line 256
    .line 257
    if-eqz v9, :cond_10

    .line 258
    .line 259
    array-length v11, v9

    .line 260
    if-ge v11, v7, :cond_11

    .line 261
    .line 262
    :cond_10
    iget-object v9, v1, Ldvk;->j:Lgna;

    .line 263
    .line 264
    invoke-virtual {v9, v7}, Lgna;->r(I)[B

    .line 265
    .line 266
    .line 267
    move-result-object v9

    .line 268
    iput-object v9, v1, Ldvk;->c:[B

    .line 269
    .line 270
    :cond_11
    iget-object v11, v1, Ldvk;->m:[S

    .line 271
    .line 272
    const/16 v12, 0x1000

    .line 273
    .line 274
    if-nez v11, :cond_12

    .line 275
    .line 276
    new-array v11, v12, [S

    .line 277
    .line 278
    iput-object v11, v1, Ldvk;->m:[S

    .line 279
    .line 280
    :cond_12
    iget-object v13, v1, Ldvk;->n:[B

    .line 281
    .line 282
    if-nez v13, :cond_13

    .line 283
    .line 284
    new-array v13, v12, [B

    .line 285
    .line 286
    iput-object v13, v1, Ldvk;->n:[B

    .line 287
    .line 288
    :cond_13
    iget-object v14, v1, Ldvk;->o:[B

    .line 289
    .line 290
    if-nez v14, :cond_14

    .line 291
    .line 292
    const/16 v14, 0x1001

    .line 293
    .line 294
    new-array v14, v14, [B

    .line 295
    .line 296
    iput-object v14, v1, Ldvk;->o:[B

    .line 297
    .line 298
    :cond_14
    invoke-direct {v1}, Ldvk;->d()I

    .line 299
    .line 300
    .line 301
    move-result v15

    .line 302
    shl-int v4, v2, v15

    .line 303
    .line 304
    move/from16 v17, v2

    .line 305
    .line 306
    add-int/lit8 v2, v4, 0x1

    .line 307
    .line 308
    add-int/lit8 v18, v4, 0x2

    .line 309
    .line 310
    add-int/lit8 v15, v15, 0x1

    .line 311
    .line 312
    shl-int v19, v17, v15

    .line 313
    .line 314
    add-int/lit8 v19, v19, -0x1

    .line 315
    .line 316
    move v12, v0

    .line 317
    :goto_4
    if-ge v12, v4, :cond_15

    .line 318
    .line 319
    aput-short v0, v11, v12

    .line 320
    .line 321
    move/from16 v21, v8

    .line 322
    .line 323
    int-to-byte v8, v12

    .line 324
    aput-byte v8, v13, v12

    .line 325
    .line 326
    add-int/lit8 v12, v12, 0x1

    .line 327
    .line 328
    move/from16 v8, v21

    .line 329
    .line 330
    goto :goto_4

    .line 331
    :cond_15
    move/from16 v21, v8

    .line 332
    .line 333
    iget-object v8, v1, Ldvk;->b:[B

    .line 334
    .line 335
    move v6, v0

    .line 336
    move/from16 v22, v6

    .line 337
    .line 338
    move/from16 v23, v22

    .line 339
    .line 340
    move/from16 v24, v23

    .line 341
    .line 342
    move/from16 v25, v24

    .line 343
    .line 344
    move/from16 v26, v25

    .line 345
    .line 346
    move/from16 v30, v26

    .line 347
    .line 348
    move/from16 v31, v30

    .line 349
    .line 350
    move/from16 v29, v15

    .line 351
    .line 352
    move/from16 v27, v18

    .line 353
    .line 354
    move/from16 v28, v19

    .line 355
    .line 356
    move/from16 v12, v21

    .line 357
    .line 358
    :goto_5
    const/16 v32, 0x8

    .line 359
    .line 360
    if-ge v6, v7, :cond_20

    .line 361
    .line 362
    if-nez v22, :cond_18

    .line 363
    .line 364
    invoke-direct {v1}, Ldvk;->d()I

    .line 365
    .line 366
    .line 367
    move-result v3

    .line 368
    if-gtz v3, :cond_16

    .line 369
    .line 370
    move/from16 v22, v0

    .line 371
    .line 372
    move/from16 v33, v6

    .line 373
    .line 374
    move-object/from16 v34, v8

    .line 375
    .line 376
    goto :goto_6

    .line 377
    :cond_16
    iget-object v0, v1, Ldvk;->a:Ljava/nio/ByteBuffer;

    .line 378
    .line 379
    move/from16 v33, v6

    .line 380
    .line 381
    iget-object v6, v1, Ldvk;->b:[B

    .line 382
    .line 383
    move-object/from16 v34, v8

    .line 384
    .line 385
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->remaining()I

    .line 386
    .line 387
    .line 388
    move-result v8

    .line 389
    invoke-static {v3, v8}, Ljava/lang/Math;->min(II)I

    .line 390
    .line 391
    .line 392
    move-result v8

    .line 393
    move/from16 v22, v3

    .line 394
    .line 395
    const/4 v3, 0x0

    .line 396
    invoke-virtual {v0, v6, v3, v8}, Ljava/nio/ByteBuffer;->get([BII)Ljava/nio/ByteBuffer;

    .line 397
    .line 398
    .line 399
    :goto_6
    if-gtz v22, :cond_17

    .line 400
    .line 401
    const/4 v0, 0x3

    .line 402
    iput v0, v1, Ldvk;->q:I

    .line 403
    .line 404
    const/4 v3, 0x0

    .line 405
    goto/16 :goto_d

    .line 406
    .line 407
    :cond_17
    const/16 v25, 0x0

    .line 408
    .line 409
    goto :goto_7

    .line 410
    :cond_18
    move/from16 v33, v6

    .line 411
    .line 412
    move-object/from16 v34, v8

    .line 413
    .line 414
    :goto_7
    aget-byte v0, v34, v25

    .line 415
    .line 416
    const/16 v3, 0xff

    .line 417
    .line 418
    and-int/2addr v0, v3

    .line 419
    shl-int v0, v0, v23

    .line 420
    .line 421
    add-int v24, v24, v0

    .line 422
    .line 423
    add-int/lit8 v25, v25, 0x1

    .line 424
    .line 425
    add-int/lit8 v22, v22, -0x1

    .line 426
    .line 427
    add-int/lit8 v23, v23, 0x8

    .line 428
    .line 429
    move/from16 v0, v23

    .line 430
    .line 431
    move/from16 v3, v27

    .line 432
    .line 433
    move/from16 v8, v29

    .line 434
    .line 435
    move/from16 v6, v30

    .line 436
    .line 437
    move/from16 v23, v33

    .line 438
    .line 439
    :goto_8
    move/from16 v27, v0

    .line 440
    .line 441
    if-lt v0, v8, :cond_1f

    .line 442
    .line 443
    and-int v0, v24, v28

    .line 444
    .line 445
    shr-int v24, v24, v8

    .line 446
    .line 447
    sub-int v27, v27, v8

    .line 448
    .line 449
    if-ne v0, v4, :cond_19

    .line 450
    .line 451
    move/from16 v30, v2

    .line 452
    .line 453
    move v8, v15

    .line 454
    move/from16 v3, v18

    .line 455
    .line 456
    move/from16 v28, v19

    .line 457
    .line 458
    move/from16 v12, v21

    .line 459
    .line 460
    goto :goto_c

    .line 461
    :cond_19
    if-eq v0, v2, :cond_1f

    .line 462
    .line 463
    add-int/lit8 v23, v23, 0x1

    .line 464
    .line 465
    add-int/lit8 v29, v26, 0x1

    .line 466
    .line 467
    move/from16 v30, v2

    .line 468
    .line 469
    move/from16 v2, v21

    .line 470
    .line 471
    if-ne v12, v2, :cond_1a

    .line 472
    .line 473
    aget-byte v2, v13, v0

    .line 474
    .line 475
    aput-byte v2, v9, v26

    .line 476
    .line 477
    move v6, v0

    .line 478
    move v12, v6

    .line 479
    goto :goto_b

    .line 480
    :cond_1a
    if-lt v0, v3, :cond_1b

    .line 481
    .line 482
    int-to-byte v2, v6

    .line 483
    aput-byte v2, v14, v31

    .line 484
    .line 485
    add-int/lit8 v31, v31, 0x1

    .line 486
    .line 487
    move v2, v12

    .line 488
    goto :goto_9

    .line 489
    :cond_1b
    move v2, v0

    .line 490
    :goto_9
    if-lt v2, v4, :cond_1c

    .line 491
    .line 492
    aget-byte v6, v13, v2

    .line 493
    .line 494
    aput-byte v6, v14, v31

    .line 495
    .line 496
    aget-short v2, v11, v2

    .line 497
    .line 498
    add-int/lit8 v31, v31, 0x1

    .line 499
    .line 500
    goto :goto_9

    .line 501
    :cond_1c
    aget-byte v2, v13, v2

    .line 502
    .line 503
    const/16 v6, 0xff

    .line 504
    .line 505
    and-int/2addr v2, v6

    .line 506
    int-to-byte v6, v2

    .line 507
    aput-byte v6, v9, v26

    .line 508
    .line 509
    :goto_a
    if-lez v31, :cond_1d

    .line 510
    .line 511
    add-int/lit8 v31, v31, -0x1

    .line 512
    .line 513
    aget-byte v26, v14, v31

    .line 514
    .line 515
    aput-byte v26, v9, v29

    .line 516
    .line 517
    add-int/lit8 v23, v23, 0x1

    .line 518
    .line 519
    add-int/lit8 v29, v29, 0x1

    .line 520
    .line 521
    goto :goto_a

    .line 522
    :cond_1d
    move/from16 v20, v0

    .line 523
    .line 524
    const/16 v0, 0x1000

    .line 525
    .line 526
    if-ge v3, v0, :cond_1e

    .line 527
    .line 528
    int-to-short v12, v12

    .line 529
    aput-short v12, v11, v3

    .line 530
    .line 531
    aput-byte v6, v13, v3

    .line 532
    .line 533
    add-int/lit8 v3, v3, 0x1

    .line 534
    .line 535
    and-int v6, v3, v28

    .line 536
    .line 537
    if-nez v6, :cond_1e

    .line 538
    .line 539
    if-ge v3, v0, :cond_1e

    .line 540
    .line 541
    add-int v28, v28, v3

    .line 542
    .line 543
    add-int/lit8 v8, v8, 0x1

    .line 544
    .line 545
    :cond_1e
    move v6, v2

    .line 546
    move/from16 v12, v20

    .line 547
    .line 548
    :goto_b
    move/from16 v26, v29

    .line 549
    .line 550
    :goto_c
    move/from16 v0, v27

    .line 551
    .line 552
    move/from16 v2, v30

    .line 553
    .line 554
    const/16 v21, -0x1

    .line 555
    .line 556
    goto :goto_8

    .line 557
    :cond_1f
    move/from16 v30, v2

    .line 558
    .line 559
    move/from16 v29, v8

    .line 560
    .line 561
    move/from16 v2, v30

    .line 562
    .line 563
    move-object/from16 v8, v34

    .line 564
    .line 565
    const/4 v0, 0x0

    .line 566
    const/16 v21, -0x1

    .line 567
    .line 568
    move/from16 v30, v6

    .line 569
    .line 570
    move/from16 v6, v23

    .line 571
    .line 572
    move/from16 v23, v27

    .line 573
    .line 574
    move/from16 v27, v3

    .line 575
    .line 576
    goto/16 :goto_5

    .line 577
    .line 578
    :cond_20
    move v3, v0

    .line 579
    :goto_d
    move/from16 v0, v26

    .line 580
    .line 581
    invoke-static {v9, v0, v7, v3}, Ljava/util/Arrays;->fill([BIIB)V

    .line 582
    .line 583
    .line 584
    iget-boolean v0, v5, Ldvh;->e:Z

    .line 585
    .line 586
    if-nez v0, :cond_29

    .line 587
    .line 588
    iget v0, v1, Ldvk;->r:I

    .line 589
    .line 590
    move/from16 v2, v17

    .line 591
    .line 592
    if-ne v0, v2, :cond_29

    .line 593
    .line 594
    iget-object v0, v1, Ldvk;->d:[I

    .line 595
    .line 596
    iget v2, v5, Ldvh;->d:I

    .line 597
    .line 598
    iget v4, v5, Ldvh;->b:I

    .line 599
    .line 600
    iget v6, v5, Ldvh;->c:I

    .line 601
    .line 602
    iget v7, v5, Ldvh;->a:I

    .line 603
    .line 604
    iget v8, v1, Ldvk;->e:I

    .line 605
    .line 606
    iget v9, v1, Ldvk;->t:I

    .line 607
    .line 608
    iget-object v11, v1, Ldvk;->c:[B

    .line 609
    .line 610
    iget-object v12, v1, Ldvk;->k:[I

    .line 611
    .line 612
    move v14, v3

    .line 613
    const/4 v13, -0x1

    .line 614
    :goto_e
    if-ge v14, v2, :cond_25

    .line 615
    .line 616
    add-int v15, v14, v4

    .line 617
    .line 618
    mul-int/2addr v15, v9

    .line 619
    add-int v16, v15, v7

    .line 620
    .line 621
    add-int v3, v16, v6

    .line 622
    .line 623
    add-int/2addr v15, v9

    .line 624
    move-object/from16 v18, v0

    .line 625
    .line 626
    iget v0, v5, Ldvh;->c:I

    .line 627
    .line 628
    mul-int/2addr v0, v14

    .line 629
    move/from16 v36, v16

    .line 630
    .line 631
    move/from16 v16, v0

    .line 632
    .line 633
    move/from16 v0, v36

    .line 634
    .line 635
    :goto_f
    move/from16 v19, v2

    .line 636
    .line 637
    if-ge v15, v3, :cond_21

    .line 638
    .line 639
    move v2, v15

    .line 640
    goto :goto_10

    .line 641
    :cond_21
    move v2, v3

    .line 642
    :goto_10
    if-ge v0, v2, :cond_24

    .line 643
    .line 644
    aget-byte v2, v11, v16

    .line 645
    .line 646
    move/from16 v20, v0

    .line 647
    .line 648
    and-int/lit16 v0, v2, 0xff

    .line 649
    .line 650
    if-eq v0, v13, :cond_23

    .line 651
    .line 652
    aget v0, v12, v0

    .line 653
    .line 654
    if-eqz v0, :cond_22

    .line 655
    .line 656
    aput v0, v18, v20

    .line 657
    .line 658
    goto :goto_11

    .line 659
    :cond_22
    move v13, v2

    .line 660
    :cond_23
    :goto_11
    add-int/lit8 v0, v20, 0x1

    .line 661
    .line 662
    add-int/lit8 v16, v16, 0x1

    .line 663
    .line 664
    move/from16 v2, v19

    .line 665
    .line 666
    goto :goto_f

    .line 667
    :cond_24
    add-int/lit8 v14, v14, 0x1

    .line 668
    .line 669
    move-object/from16 v0, v18

    .line 670
    .line 671
    move/from16 v2, v19

    .line 672
    .line 673
    goto :goto_e

    .line 674
    :cond_25
    iget-object v0, v1, Ldvk;->h:Ljava/lang/Boolean;

    .line 675
    .line 676
    if-eqz v0, :cond_26

    .line 677
    .line 678
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 679
    .line 680
    .line 681
    move-result v0

    .line 682
    if-nez v0, :cond_27

    .line 683
    .line 684
    :cond_26
    iget-object v0, v1, Ldvk;->h:Ljava/lang/Boolean;

    .line 685
    .line 686
    if-nez v0, :cond_28

    .line 687
    .line 688
    if-nez v8, :cond_28

    .line 689
    .line 690
    const/4 v2, -0x1

    .line 691
    if-eq v13, v2, :cond_28

    .line 692
    .line 693
    :cond_27
    const/4 v0, 0x1

    .line 694
    goto :goto_12

    .line 695
    :cond_28
    const/4 v0, 0x0

    .line 696
    :goto_12
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 697
    .line 698
    .line 699
    move-result-object v0

    .line 700
    iput-object v0, v1, Ldvk;->h:Ljava/lang/Boolean;

    .line 701
    .line 702
    goto/16 :goto_20

    .line 703
    .line 704
    :cond_29
    iget-object v0, v1, Ldvk;->d:[I

    .line 705
    .line 706
    iget v2, v5, Ldvh;->d:I

    .line 707
    .line 708
    iget v3, v1, Ldvk;->r:I

    .line 709
    .line 710
    div-int/2addr v2, v3

    .line 711
    iget v4, v5, Ldvh;->b:I

    .line 712
    .line 713
    div-int/2addr v4, v3

    .line 714
    iget v6, v5, Ldvh;->c:I

    .line 715
    .line 716
    div-int/2addr v6, v3

    .line 717
    iget v7, v5, Ldvh;->a:I

    .line 718
    .line 719
    div-int/2addr v7, v3

    .line 720
    iget v8, v1, Ldvk;->e:I

    .line 721
    .line 722
    iget v9, v1, Ldvk;->t:I

    .line 723
    .line 724
    iget v11, v1, Ldvk;->s:I

    .line 725
    .line 726
    iget-object v12, v1, Ldvk;->c:[B

    .line 727
    .line 728
    iget-object v13, v1, Ldvk;->k:[I

    .line 729
    .line 730
    iget-object v14, v1, Ldvk;->h:Ljava/lang/Boolean;

    .line 731
    .line 732
    move-object/from16 v18, v0

    .line 733
    .line 734
    move-object v15, v14

    .line 735
    move/from16 v20, v32

    .line 736
    .line 737
    const/4 v0, 0x0

    .line 738
    const/4 v14, 0x0

    .line 739
    const/16 v19, 0x1

    .line 740
    .line 741
    :goto_13
    if-ge v14, v2, :cond_3d

    .line 742
    .line 743
    move/from16 v21, v4

    .line 744
    .line 745
    iget-boolean v4, v5, Ldvh;->e:Z

    .line 746
    .line 747
    if-eqz v4, :cond_2e

    .line 748
    .line 749
    if-lt v0, v2, :cond_2c

    .line 750
    .line 751
    add-int/lit8 v4, v19, 0x1

    .line 752
    .line 753
    move/from16 v22, v0

    .line 754
    .line 755
    const/4 v0, 0x2

    .line 756
    if-eq v4, v0, :cond_2b

    .line 757
    .line 758
    const/4 v0, 0x3

    .line 759
    if-eq v4, v0, :cond_2a

    .line 760
    .line 761
    const/4 v0, 0x4

    .line 762
    move/from16 v19, v4

    .line 763
    .line 764
    if-ne v4, v0, :cond_2d

    .line 765
    .line 766
    const/16 v20, 0x2

    .line 767
    .line 768
    const/16 v22, 0x1

    .line 769
    .line 770
    goto :goto_14

    .line 771
    :cond_2a
    const/4 v0, 0x4

    .line 772
    move/from16 v20, v0

    .line 773
    .line 774
    move/from16 v19, v4

    .line 775
    .line 776
    const/16 v22, 0x2

    .line 777
    .line 778
    goto :goto_14

    .line 779
    :cond_2b
    const/4 v0, 0x4

    .line 780
    move/from16 v22, v0

    .line 781
    .line 782
    move/from16 v19, v4

    .line 783
    .line 784
    goto :goto_14

    .line 785
    :cond_2c
    move/from16 v22, v0

    .line 786
    .line 787
    :cond_2d
    :goto_14
    add-int v0, v22, v20

    .line 788
    .line 789
    goto :goto_15

    .line 790
    :cond_2e
    move/from16 v22, v14

    .line 791
    .line 792
    :goto_15
    add-int v4, v22, v21

    .line 793
    .line 794
    if-ge v4, v11, :cond_3b

    .line 795
    .line 796
    mul-int/2addr v4, v9

    .line 797
    add-int v22, v4, v7

    .line 798
    .line 799
    move/from16 v23, v0

    .line 800
    .line 801
    add-int v0, v22, v6

    .line 802
    .line 803
    add-int/2addr v4, v9

    .line 804
    mul-int v24, v14, v3

    .line 805
    .line 806
    move/from16 v25, v2

    .line 807
    .line 808
    iget v2, v5, Ldvh;->c:I

    .line 809
    .line 810
    mul-int v24, v24, v2

    .line 811
    .line 812
    if-ge v4, v0, :cond_2f

    .line 813
    .line 814
    move v0, v4

    .line 815
    :cond_2f
    const/4 v2, 0x1

    .line 816
    if-ne v3, v2, :cond_32

    .line 817
    .line 818
    move/from16 v2, v22

    .line 819
    .line 820
    :goto_16
    if-ge v2, v0, :cond_3c

    .line 821
    .line 822
    aget-byte v4, v12, v24

    .line 823
    .line 824
    move/from16 v22, v2

    .line 825
    .line 826
    const/16 v2, 0xff

    .line 827
    .line 828
    and-int/2addr v4, v2

    .line 829
    aget v2, v13, v4

    .line 830
    .line 831
    if-eqz v2, :cond_30

    .line 832
    .line 833
    aput v2, v18, v22

    .line 834
    .line 835
    goto :goto_17

    .line 836
    :cond_30
    if-nez v8, :cond_31

    .line 837
    .line 838
    if-nez v15, :cond_31

    .line 839
    .line 840
    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 841
    .line 842
    move-object v15, v2

    .line 843
    :cond_31
    :goto_17
    add-int/lit8 v2, v22, 0x1

    .line 844
    .line 845
    add-int/lit8 v24, v24, 0x1

    .line 846
    .line 847
    goto :goto_16

    .line 848
    :cond_32
    sub-int v2, v0, v22

    .line 849
    .line 850
    mul-int/2addr v2, v3

    .line 851
    add-int v2, v24, v2

    .line 852
    .line 853
    move/from16 v4, v22

    .line 854
    .line 855
    :goto_18
    if-ge v4, v0, :cond_3c

    .line 856
    .line 857
    move/from16 v22, v0

    .line 858
    .line 859
    iget v0, v5, Ldvh;->c:I

    .line 860
    .line 861
    move/from16 v31, v0

    .line 862
    .line 863
    move/from16 v33, v3

    .line 864
    .line 865
    move/from16 v0, v24

    .line 866
    .line 867
    const/16 v26, 0x0

    .line 868
    .line 869
    const/16 v27, 0x0

    .line 870
    .line 871
    const/16 v28, 0x0

    .line 872
    .line 873
    const/16 v29, 0x0

    .line 874
    .line 875
    const/16 v30, 0x0

    .line 876
    .line 877
    :goto_19
    iget v3, v1, Ldvk;->r:I

    .line 878
    .line 879
    add-int v3, v24, v3

    .line 880
    .line 881
    if-ge v0, v3, :cond_34

    .line 882
    .line 883
    iget-object v3, v1, Ldvk;->c:[B

    .line 884
    .line 885
    move/from16 v34, v4

    .line 886
    .line 887
    array-length v4, v3

    .line 888
    if-ge v0, v4, :cond_35

    .line 889
    .line 890
    if-ge v0, v2, :cond_35

    .line 891
    .line 892
    aget-byte v3, v3, v0

    .line 893
    .line 894
    const/16 v4, 0xff

    .line 895
    .line 896
    and-int/2addr v3, v4

    .line 897
    iget-object v4, v1, Ldvk;->k:[I

    .line 898
    .line 899
    aget v3, v4, v3

    .line 900
    .line 901
    if-eqz v3, :cond_33

    .line 902
    .line 903
    shr-int/lit8 v4, v3, 0x18

    .line 904
    .line 905
    move/from16 v35, v0

    .line 906
    .line 907
    const/16 v0, 0xff

    .line 908
    .line 909
    and-int/2addr v4, v0

    .line 910
    add-int v26, v26, v4

    .line 911
    .line 912
    shr-int/lit8 v4, v3, 0x10

    .line 913
    .line 914
    and-int/2addr v4, v0

    .line 915
    add-int v27, v27, v4

    .line 916
    .line 917
    shr-int/lit8 v4, v3, 0x8

    .line 918
    .line 919
    and-int/2addr v4, v0

    .line 920
    add-int v28, v28, v4

    .line 921
    .line 922
    and-int/lit16 v3, v3, 0xff

    .line 923
    .line 924
    add-int v29, v29, v3

    .line 925
    .line 926
    add-int/lit8 v30, v30, 0x1

    .line 927
    .line 928
    goto :goto_1a

    .line 929
    :cond_33
    move/from16 v35, v0

    .line 930
    .line 931
    :goto_1a
    add-int/lit8 v0, v35, 0x1

    .line 932
    .line 933
    move/from16 v4, v34

    .line 934
    .line 935
    goto :goto_19

    .line 936
    :cond_34
    move/from16 v34, v4

    .line 937
    .line 938
    :cond_35
    add-int v0, v24, v31

    .line 939
    .line 940
    move v3, v0

    .line 941
    :goto_1b
    iget v4, v1, Ldvk;->r:I

    .line 942
    .line 943
    add-int/2addr v4, v0

    .line 944
    if-ge v3, v4, :cond_37

    .line 945
    .line 946
    iget-object v4, v1, Ldvk;->c:[B

    .line 947
    .line 948
    move/from16 v31, v0

    .line 949
    .line 950
    array-length v0, v4

    .line 951
    if-ge v3, v0, :cond_37

    .line 952
    .line 953
    if-ge v3, v2, :cond_37

    .line 954
    .line 955
    aget-byte v0, v4, v3

    .line 956
    .line 957
    const/16 v4, 0xff

    .line 958
    .line 959
    and-int/2addr v0, v4

    .line 960
    iget-object v4, v1, Ldvk;->k:[I

    .line 961
    .line 962
    aget v0, v4, v0

    .line 963
    .line 964
    if-eqz v0, :cond_36

    .line 965
    .line 966
    shr-int/lit8 v4, v0, 0x18

    .line 967
    .line 968
    move/from16 v35, v2

    .line 969
    .line 970
    const/16 v2, 0xff

    .line 971
    .line 972
    and-int/2addr v4, v2

    .line 973
    add-int v26, v26, v4

    .line 974
    .line 975
    shr-int/lit8 v4, v0, 0x10

    .line 976
    .line 977
    and-int/2addr v4, v2

    .line 978
    add-int v27, v27, v4

    .line 979
    .line 980
    shr-int/lit8 v4, v0, 0x8

    .line 981
    .line 982
    and-int/2addr v4, v2

    .line 983
    add-int v28, v28, v4

    .line 984
    .line 985
    and-int/lit16 v0, v0, 0xff

    .line 986
    .line 987
    add-int v29, v29, v0

    .line 988
    .line 989
    add-int/lit8 v30, v30, 0x1

    .line 990
    .line 991
    goto :goto_1c

    .line 992
    :cond_36
    move/from16 v35, v2

    .line 993
    .line 994
    :goto_1c
    add-int/lit8 v3, v3, 0x1

    .line 995
    .line 996
    move/from16 v0, v31

    .line 997
    .line 998
    move/from16 v2, v35

    .line 999
    .line 1000
    goto :goto_1b

    .line 1001
    :cond_37
    move/from16 v35, v2

    .line 1002
    .line 1003
    if-nez v30, :cond_38

    .line 1004
    .line 1005
    const/4 v3, 0x0

    .line 1006
    goto :goto_1d

    .line 1007
    :cond_38
    div-int v26, v26, v30

    .line 1008
    .line 1009
    shl-int/lit8 v26, v26, 0x18

    .line 1010
    .line 1011
    div-int v27, v27, v30

    .line 1012
    .line 1013
    shl-int/lit8 v27, v27, 0x10

    .line 1014
    .line 1015
    div-int v28, v28, v30

    .line 1016
    .line 1017
    shl-int/lit8 v28, v28, 0x8

    .line 1018
    .line 1019
    div-int v29, v29, v30

    .line 1020
    .line 1021
    or-int v26, v26, v27

    .line 1022
    .line 1023
    or-int v26, v26, v28

    .line 1024
    .line 1025
    or-int v3, v26, v29

    .line 1026
    .line 1027
    :goto_1d
    if-eqz v3, :cond_39

    .line 1028
    .line 1029
    aput v3, v18, v34

    .line 1030
    .line 1031
    goto :goto_1e

    .line 1032
    :cond_39
    if-nez v8, :cond_3a

    .line 1033
    .line 1034
    if-nez v15, :cond_3a

    .line 1035
    .line 1036
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 1037
    .line 1038
    move-object v15, v0

    .line 1039
    :cond_3a
    :goto_1e
    add-int v24, v24, v33

    .line 1040
    .line 1041
    add-int/lit8 v4, v34, 0x1

    .line 1042
    .line 1043
    move/from16 v0, v22

    .line 1044
    .line 1045
    move/from16 v3, v33

    .line 1046
    .line 1047
    move/from16 v2, v35

    .line 1048
    .line 1049
    goto/16 :goto_18

    .line 1050
    .line 1051
    :cond_3b
    move/from16 v23, v0

    .line 1052
    .line 1053
    move/from16 v25, v2

    .line 1054
    .line 1055
    :cond_3c
    move/from16 v33, v3

    .line 1056
    .line 1057
    add-int/lit8 v14, v14, 0x1

    .line 1058
    .line 1059
    move/from16 v4, v21

    .line 1060
    .line 1061
    move/from16 v0, v23

    .line 1062
    .line 1063
    move/from16 v2, v25

    .line 1064
    .line 1065
    move/from16 v3, v33

    .line 1066
    .line 1067
    goto/16 :goto_13

    .line 1068
    .line 1069
    :cond_3d
    iget-object v0, v1, Ldvk;->h:Ljava/lang/Boolean;

    .line 1070
    .line 1071
    if-nez v0, :cond_3f

    .line 1072
    .line 1073
    if-nez v15, :cond_3e

    .line 1074
    .line 1075
    const/4 v0, 0x0

    .line 1076
    goto :goto_1f

    .line 1077
    :cond_3e
    invoke-virtual {v15}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1078
    .line 1079
    .line 1080
    move-result v0

    .line 1081
    :goto_1f
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1082
    .line 1083
    .line 1084
    move-result-object v0

    .line 1085
    iput-object v0, v1, Ldvk;->h:Ljava/lang/Boolean;

    .line 1086
    .line 1087
    :cond_3f
    :goto_20
    iget-boolean v0, v1, Ldvk;->p:Z

    .line 1088
    .line 1089
    if-eqz v0, :cond_42

    .line 1090
    .line 1091
    iget v0, v5, Ldvh;->g:I

    .line 1092
    .line 1093
    if-eqz v0, :cond_40

    .line 1094
    .line 1095
    const/4 v2, 0x1

    .line 1096
    if-ne v0, v2, :cond_42

    .line 1097
    .line 1098
    :cond_40
    iget-object v0, v1, Ldvk;->g:Landroid/graphics/Bitmap;

    .line 1099
    .line 1100
    if-nez v0, :cond_41

    .line 1101
    .line 1102
    invoke-direct {v1}, Ldvk;->e()Landroid/graphics/Bitmap;

    .line 1103
    .line 1104
    .line 1105
    move-result-object v0

    .line 1106
    iput-object v0, v1, Ldvk;->g:Landroid/graphics/Bitmap;

    .line 1107
    .line 1108
    :cond_41
    move-object v9, v0

    .line 1109
    iget v12, v1, Ldvk;->t:I

    .line 1110
    .line 1111
    iget v0, v1, Ldvk;->s:I

    .line 1112
    .line 1113
    const/4 v11, 0x0

    .line 1114
    const/4 v13, 0x0

    .line 1115
    const/4 v14, 0x0

    .line 1116
    move v15, v12

    .line 1117
    move/from16 v16, v0

    .line 1118
    .line 1119
    invoke-virtual/range {v9 .. v16}, Landroid/graphics/Bitmap;->setPixels([IIIIIII)V

    .line 1120
    .line 1121
    .line 1122
    :cond_42
    invoke-direct {v1}, Ldvk;->e()Landroid/graphics/Bitmap;

    .line 1123
    .line 1124
    .line 1125
    move-result-object v9

    .line 1126
    iget v12, v1, Ldvk;->t:I

    .line 1127
    .line 1128
    iget v0, v1, Ldvk;->s:I

    .line 1129
    .line 1130
    const/4 v11, 0x0

    .line 1131
    const/4 v13, 0x0

    .line 1132
    const/4 v14, 0x0

    .line 1133
    move v15, v12

    .line 1134
    move/from16 v16, v0

    .line 1135
    .line 1136
    invoke-virtual/range {v9 .. v16}, Landroid/graphics/Bitmap;->setPixels([IIIIIII)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 1137
    .line 1138
    .line 1139
    monitor-exit p0

    .line 1140
    move-object v3, v9

    .line 1141
    goto :goto_21

    .line 1142
    :cond_43
    monitor-exit p0

    .line 1143
    :goto_21
    return-object v3

    .line 1144
    :goto_22
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 1145
    throw v0

    .line 1146
    :catchall_0
    move-exception v0

    .line 1147
    goto :goto_22
.end method

.method public final b()V
    .locals 2

    .line 1
    iget v0, p0, Ldvk;->e:I

    .line 2
    .line 3
    add-int/lit8 v0, v0, 0x1

    .line 4
    .line 5
    iget-object v1, p0, Ldvk;->f:Ldvi;

    .line 6
    .line 7
    iget v1, v1, Ldvi;->c:I

    .line 8
    .line 9
    rem-int/2addr v0, v1

    .line 10
    iput v0, p0, Ldvk;->e:I

    .line 11
    .line 12
    return-void
.end method

.method public final declared-synchronized c(Ldvi;Ljava/nio/ByteBuffer;I)V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    if-lez p3, :cond_3

    .line 3
    .line 4
    :try_start_0
    invoke-static {p3}, Ljava/lang/Integer;->highestOneBit(I)I

    .line 5
    .line 6
    .line 7
    move-result p3

    .line 8
    const/4 v0, 0x0

    .line 9
    iput v0, p0, Ldvk;->q:I

    .line 10
    .line 11
    iput-object p1, p0, Ldvk;->f:Ldvi;

    .line 12
    .line 13
    const/4 v1, -0x1

    .line 14
    iput v1, p0, Ldvk;->e:I

    .line 15
    .line 16
    invoke-virtual {p2}, Ljava/nio/ByteBuffer;->asReadOnlyBuffer()Ljava/nio/ByteBuffer;

    .line 17
    .line 18
    .line 19
    move-result-object p2

    .line 20
    iput-object p2, p0, Ldvk;->a:Ljava/nio/ByteBuffer;

    .line 21
    .line 22
    invoke-virtual {p2, v0}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 23
    .line 24
    .line 25
    iget-object p2, p0, Ldvk;->a:Ljava/nio/ByteBuffer;

    .line 26
    .line 27
    sget-object v1, Ljava/nio/ByteOrder;->LITTLE_ENDIAN:Ljava/nio/ByteOrder;

    .line 28
    .line 29
    invoke-virtual {p2, v1}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 30
    .line 31
    .line 32
    iput-boolean v0, p0, Ldvk;->p:Z

    .line 33
    .line 34
    iget-object p2, p1, Ldvi;->e:Ljava/util/List;

    .line 35
    .line 36
    invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 37
    .line 38
    .line 39
    move-result-object p2

    .line 40
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    if-eqz v0, :cond_1

    .line 45
    .line 46
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    check-cast v0, Ldvh;

    .line 51
    .line 52
    iget v0, v0, Ldvh;->g:I

    .line 53
    .line 54
    const/4 v1, 0x3

    .line 55
    if-ne v0, v1, :cond_0

    .line 56
    .line 57
    const/4 p2, 0x1

    .line 58
    iput-boolean p2, p0, Ldvk;->p:Z

    .line 59
    .line 60
    goto :goto_1

    .line 61
    :cond_0
    goto :goto_0

    .line 62
    :cond_1
    :goto_1
    iput p3, p0, Ldvk;->r:I

    .line 63
    .line 64
    iget p2, p1, Ldvi;->f:I

    .line 65
    .line 66
    div-int v0, p2, p3

    .line 67
    .line 68
    iput v0, p0, Ldvk;->t:I

    .line 69
    .line 70
    iget p1, p1, Ldvi;->g:I

    .line 71
    .line 72
    div-int p3, p1, p3

    .line 73
    .line 74
    iput p3, p0, Ldvk;->s:I

    .line 75
    .line 76
    iget-object p3, p0, Ldvk;->j:Lgna;

    .line 77
    .line 78
    mul-int/2addr p2, p1

    .line 79
    invoke-virtual {p3, p2}, Lgna;->r(I)[B

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    iput-object p1, p0, Ldvk;->c:[B

    .line 84
    .line 85
    iget p1, p0, Ldvk;->t:I

    .line 86
    .line 87
    iget p2, p0, Ldvk;->s:I

    .line 88
    .line 89
    mul-int/2addr p1, p2

    .line 90
    iget-object p2, p3, Lgna;->b:Ljava/lang/Object;

    .line 91
    .line 92
    if-nez p2, :cond_2

    .line 93
    .line 94
    new-array p1, p1, [I

    .line 95
    .line 96
    goto :goto_2

    .line 97
    :cond_2
    const-class p3, [I

    .line 98
    .line 99
    check-cast p2, Ldyz;

    .line 100
    .line 101
    invoke-virtual {p2, p1, p3}, Ldyz;->a(ILjava/lang/Class;)Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object p1

    .line 105
    check-cast p1, [I

    .line 106
    .line 107
    :goto_2
    iput-object p1, p0, Ldvk;->d:[I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 108
    .line 109
    monitor-exit p0

    .line 110
    return-void

    .line 111
    :cond_3
    :try_start_1
    const-string p1, "Sample size must be >=0, not: "

    .line 112
    .line 113
    new-instance p2, Ljava/lang/IllegalArgumentException;

    .line 114
    .line 115
    invoke-static {p3, p1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object p1

    .line 119
    invoke-direct {p2, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 120
    .line 121
    .line 122
    throw p2

    .line 123
    :goto_3
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 124
    throw p1

    .line 125
    :catchall_0
    move-exception p1

    .line 126
    goto :goto_3
.end method
