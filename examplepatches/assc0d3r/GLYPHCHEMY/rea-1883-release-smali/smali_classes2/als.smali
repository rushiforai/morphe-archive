.class public abstract Lals;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Larr;


# instance fields
.field public volatile a:I

.field public volatile b:I

.field public volatile c:Z

.field public volatile d:Z

.field public e:Lane;

.field f:Ljava/nio/ByteBuffer;

.field g:Ljava/nio/ByteBuffer;

.field h:Ljava/nio/ByteBuffer;

.field i:Ljava/nio/ByteBuffer;

.field j:Ljava/nio/ByteBuffer;

.field k:Ljava/nio/ByteBuffer;

.field public final l:Ljava/lang/Object;

.field public volatile m:Z

.field private n:Lall;

.field private volatile o:I

.field private p:Ljava/util/concurrent/Executor;

.field private q:Landroid/media/ImageWriter;

.field private r:Landroid/graphics/Rect;

.field private s:Landroid/graphics/Rect;

.field private t:Landroid/graphics/Matrix;

.field private u:Landroid/graphics/Matrix;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput v0, p0, Lals;->b:I

    .line 6
    .line 7
    new-instance v1, Landroid/graphics/Rect;

    .line 8
    .line 9
    invoke-direct {v1}, Landroid/graphics/Rect;-><init>()V

    .line 10
    .line 11
    .line 12
    iput-object v1, p0, Lals;->r:Landroid/graphics/Rect;

    .line 13
    .line 14
    new-instance v1, Landroid/graphics/Rect;

    .line 15
    .line 16
    invoke-direct {v1}, Landroid/graphics/Rect;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object v1, p0, Lals;->s:Landroid/graphics/Rect;

    .line 20
    .line 21
    new-instance v1, Landroid/graphics/Matrix;

    .line 22
    .line 23
    invoke-direct {v1}, Landroid/graphics/Matrix;-><init>()V

    .line 24
    .line 25
    .line 26
    iput-object v1, p0, Lals;->t:Landroid/graphics/Matrix;

    .line 27
    .line 28
    new-instance v1, Landroid/graphics/Matrix;

    .line 29
    .line 30
    invoke-direct {v1}, Landroid/graphics/Matrix;-><init>()V

    .line 31
    .line 32
    .line 33
    iput-object v1, p0, Lals;->u:Landroid/graphics/Matrix;

    .line 34
    .line 35
    new-instance v1, Ljava/lang/Object;

    .line 36
    .line 37
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 38
    .line 39
    .line 40
    iput-object v1, p0, Lals;->l:Ljava/lang/Object;

    .line 41
    .line 42
    iput-boolean v0, p0, Lals;->m:Z

    .line 43
    .line 44
    return-void
.end method

.method public static f(Lamm;Lamm;)V
    .locals 0

    .line 1
    if-eq p0, p1, :cond_0

    .line 2
    .line 3
    invoke-interface {p0}, Lamm;->close()V

    .line 4
    .line 5
    .line 6
    :cond_0
    return-void
.end method


# virtual methods
.method public abstract a(Lars;)Lamm;
.end method

.method final b(Lamm;)Lycb;
    .locals 52

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v3, p1

    .line 4
    .line 5
    iget-boolean v0, v1, Lals;->c:Z

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget v0, v1, Lals;->a:I

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    move v0, v2

    .line 14
    :goto_0
    iget-object v4, v1, Lals;->l:Ljava/lang/Object;

    .line 15
    .line 16
    monitor-enter v4

    .line 17
    :try_start_0
    iget-object v5, v1, Lals;->p:Ljava/util/concurrent/Executor;

    .line 18
    .line 19
    iget-object v6, v1, Lals;->n:Lall;

    .line 20
    .line 21
    iget-boolean v7, v1, Lals;->c:Z

    .line 22
    .line 23
    const/4 v8, 0x1

    .line 24
    if-eqz v7, :cond_1

    .line 25
    .line 26
    iget v7, v1, Lals;->o:I

    .line 27
    .line 28
    if-eq v0, v7, :cond_1

    .line 29
    .line 30
    move/from16 v26, v8

    .line 31
    .line 32
    goto :goto_1

    .line 33
    :cond_1
    move/from16 v26, v2

    .line 34
    .line 35
    :goto_1
    iget-boolean v7, v1, Lals;->m:Z

    .line 36
    .line 37
    const/4 v9, 0x3

    .line 38
    const/4 v10, 0x2

    .line 39
    if-eqz v7, :cond_e

    .line 40
    .line 41
    if-eqz v6, :cond_e

    .line 42
    .line 43
    if-eqz v5, :cond_e

    .line 44
    .line 45
    if-eqz v26, :cond_6

    .line 46
    .line 47
    iget-object v7, v1, Lals;->e:Lane;

    .line 48
    .line 49
    if-eqz v7, :cond_6

    .line 50
    .line 51
    invoke-virtual {v7}, Lane;->k()V

    .line 52
    .line 53
    .line 54
    invoke-interface {v3}, Lamm;->c()I

    .line 55
    .line 56
    .line 57
    move-result v7

    .line 58
    invoke-interface {v3}, Lamm;->b()I

    .line 59
    .line 60
    .line 61
    move-result v11

    .line 62
    iget-object v12, v1, Lals;->e:Lane;

    .line 63
    .line 64
    invoke-virtual {v12}, Lane;->b()I

    .line 65
    .line 66
    .line 67
    move-result v14

    .line 68
    iget-object v12, v1, Lals;->e:Lane;

    .line 69
    .line 70
    invoke-virtual {v12}, Lane;->c()I

    .line 71
    .line 72
    .line 73
    move-result v15

    .line 74
    const/16 v12, 0x5a

    .line 75
    .line 76
    if-eq v0, v12, :cond_2

    .line 77
    .line 78
    const/16 v12, 0x10e

    .line 79
    .line 80
    if-eq v0, v12, :cond_2

    .line 81
    .line 82
    move v12, v2

    .line 83
    goto :goto_2

    .line 84
    :cond_2
    move v12, v8

    .line 85
    :goto_2
    if-eq v8, v12, :cond_3

    .line 86
    .line 87
    move v13, v7

    .line 88
    goto :goto_3

    .line 89
    :cond_3
    move v13, v11

    .line 90
    :goto_3
    if-eq v8, v12, :cond_4

    .line 91
    .line 92
    move v7, v11

    .line 93
    :cond_4
    new-instance v11, Lane;

    .line 94
    .line 95
    const-wide/16 v16, 0x0

    .line 96
    .line 97
    move v12, v13

    .line 98
    move v13, v7

    .line 99
    invoke-static/range {v12 .. v17}, Laki;->p(IIIIJ)Lars;

    .line 100
    .line 101
    .line 102
    move-result-object v7

    .line 103
    invoke-direct {v11, v7}, Lane;-><init>(Lars;)V

    .line 104
    .line 105
    .line 106
    iput-object v11, v1, Lals;->e:Lane;

    .line 107
    .line 108
    iget v7, v1, Lals;->b:I

    .line 109
    .line 110
    if-ne v7, v8, :cond_6

    .line 111
    .line 112
    iget-object v7, v1, Lals;->q:Landroid/media/ImageWriter;

    .line 113
    .line 114
    if-eqz v7, :cond_5

    .line 115
    .line 116
    invoke-virtual {v7}, Landroid/media/ImageWriter;->close()V

    .line 117
    .line 118
    .line 119
    :cond_5
    iget-object v7, v1, Lals;->e:Lane;

    .line 120
    .line 121
    invoke-virtual {v7}, Lane;->e()Landroid/view/Surface;

    .line 122
    .line 123
    .line 124
    move-result-object v7

    .line 125
    iget-object v11, v1, Lals;->e:Lane;

    .line 126
    .line 127
    invoke-virtual {v11}, Lane;->c()I

    .line 128
    .line 129
    .line 130
    move-result v11

    .line 131
    invoke-static {v7, v11}, Landroid/media/ImageWriter;->newInstance(Landroid/view/Surface;I)Landroid/media/ImageWriter;

    .line 132
    .line 133
    .line 134
    move-result-object v7

    .line 135
    iput-object v7, v1, Lals;->q:Landroid/media/ImageWriter;

    .line 136
    .line 137
    :cond_6
    iget-boolean v7, v1, Lals;->c:Z

    .line 138
    .line 139
    if-nez v7, :cond_7

    .line 140
    .line 141
    iget v7, v1, Lals;->b:I

    .line 142
    .line 143
    if-ne v7, v9, :cond_e

    .line 144
    .line 145
    :cond_7
    iget v7, v1, Lals;->b:I

    .line 146
    .line 147
    if-eq v7, v8, :cond_8

    .line 148
    .line 149
    iget v7, v1, Lals;->b:I

    .line 150
    .line 151
    if-eq v7, v9, :cond_8

    .line 152
    .line 153
    iget v7, v1, Lals;->b:I

    .line 154
    .line 155
    if-ne v7, v10, :cond_e

    .line 156
    .line 157
    iget-object v7, v1, Lals;->f:Ljava/nio/ByteBuffer;

    .line 158
    .line 159
    if-nez v7, :cond_e

    .line 160
    .line 161
    invoke-interface {v3}, Lamm;->c()I

    .line 162
    .line 163
    .line 164
    move-result v7

    .line 165
    invoke-interface {v3}, Lamm;->b()I

    .line 166
    .line 167
    .line 168
    move-result v11

    .line 169
    mul-int/2addr v7, v11

    .line 170
    shl-int/2addr v7, v10

    .line 171
    invoke-static {v7}, Ljava/nio/ByteBuffer;->allocateDirect(I)Ljava/nio/ByteBuffer;

    .line 172
    .line 173
    .line 174
    move-result-object v7

    .line 175
    iput-object v7, v1, Lals;->f:Ljava/nio/ByteBuffer;

    .line 176
    .line 177
    goto/16 :goto_4

    .line 178
    .line 179
    :cond_8
    iget-object v7, v1, Lals;->g:Ljava/nio/ByteBuffer;

    .line 180
    .line 181
    if-nez v7, :cond_9

    .line 182
    .line 183
    invoke-interface {v3}, Lamm;->c()I

    .line 184
    .line 185
    .line 186
    move-result v7

    .line 187
    invoke-interface {v3}, Lamm;->b()I

    .line 188
    .line 189
    .line 190
    move-result v11

    .line 191
    mul-int/2addr v7, v11

    .line 192
    invoke-static {v7}, Ljava/nio/ByteBuffer;->allocateDirect(I)Ljava/nio/ByteBuffer;

    .line 193
    .line 194
    .line 195
    move-result-object v7

    .line 196
    iput-object v7, v1, Lals;->g:Ljava/nio/ByteBuffer;

    .line 197
    .line 198
    :cond_9
    invoke-virtual {v7, v2}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 199
    .line 200
    .line 201
    iget-object v7, v1, Lals;->h:Ljava/nio/ByteBuffer;

    .line 202
    .line 203
    if-nez v7, :cond_a

    .line 204
    .line 205
    invoke-interface {v3}, Lamm;->c()I

    .line 206
    .line 207
    .line 208
    move-result v7

    .line 209
    invoke-interface {v3}, Lamm;->b()I

    .line 210
    .line 211
    .line 212
    move-result v11

    .line 213
    mul-int/2addr v7, v11

    .line 214
    div-int/lit8 v7, v7, 0x4

    .line 215
    .line 216
    invoke-static {v7}, Ljava/nio/ByteBuffer;->allocateDirect(I)Ljava/nio/ByteBuffer;

    .line 217
    .line 218
    .line 219
    move-result-object v7

    .line 220
    iput-object v7, v1, Lals;->h:Ljava/nio/ByteBuffer;

    .line 221
    .line 222
    :cond_a
    invoke-virtual {v7, v2}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 223
    .line 224
    .line 225
    iget-object v7, v1, Lals;->i:Ljava/nio/ByteBuffer;

    .line 226
    .line 227
    if-nez v7, :cond_b

    .line 228
    .line 229
    invoke-interface {v3}, Lamm;->c()I

    .line 230
    .line 231
    .line 232
    move-result v7

    .line 233
    invoke-interface {v3}, Lamm;->b()I

    .line 234
    .line 235
    .line 236
    move-result v11

    .line 237
    mul-int/2addr v7, v11

    .line 238
    div-int/lit8 v7, v7, 0x4

    .line 239
    .line 240
    invoke-static {v7}, Ljava/nio/ByteBuffer;->allocateDirect(I)Ljava/nio/ByteBuffer;

    .line 241
    .line 242
    .line 243
    move-result-object v7

    .line 244
    iput-object v7, v1, Lals;->i:Ljava/nio/ByteBuffer;

    .line 245
    .line 246
    :cond_b
    invoke-virtual {v7, v2}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 247
    .line 248
    .line 249
    iget v7, v1, Lals;->b:I

    .line 250
    .line 251
    if-ne v7, v9, :cond_e

    .line 252
    .line 253
    iget-object v7, v1, Lals;->j:Ljava/nio/ByteBuffer;

    .line 254
    .line 255
    if-nez v7, :cond_c

    .line 256
    .line 257
    invoke-interface {v3}, Lamm;->c()I

    .line 258
    .line 259
    .line 260
    move-result v7

    .line 261
    invoke-interface {v3}, Lamm;->b()I

    .line 262
    .line 263
    .line 264
    move-result v11

    .line 265
    mul-int/2addr v7, v11

    .line 266
    invoke-static {v7}, Ljava/nio/ByteBuffer;->allocateDirect(I)Ljava/nio/ByteBuffer;

    .line 267
    .line 268
    .line 269
    move-result-object v7

    .line 270
    iput-object v7, v1, Lals;->j:Ljava/nio/ByteBuffer;

    .line 271
    .line 272
    :cond_c
    invoke-virtual {v7, v2}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 273
    .line 274
    .line 275
    iget-object v7, v1, Lals;->k:Ljava/nio/ByteBuffer;

    .line 276
    .line 277
    if-nez v7, :cond_d

    .line 278
    .line 279
    invoke-interface {v3}, Lamm;->c()I

    .line 280
    .line 281
    .line 282
    move-result v7

    .line 283
    invoke-interface {v3}, Lamm;->b()I

    .line 284
    .line 285
    .line 286
    move-result v11

    .line 287
    mul-int/2addr v7, v11

    .line 288
    div-int/2addr v7, v10

    .line 289
    invoke-static {v7}, Ljava/nio/ByteBuffer;->allocateDirect(I)Ljava/nio/ByteBuffer;

    .line 290
    .line 291
    .line 292
    move-result-object v7

    .line 293
    iput-object v7, v1, Lals;->k:Ljava/nio/ByteBuffer;

    .line 294
    .line 295
    :cond_d
    invoke-virtual {v7, v2}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 296
    .line 297
    .line 298
    :cond_e
    :goto_4
    iget-object v7, v1, Lals;->e:Lane;

    .line 299
    .line 300
    iget-object v11, v1, Lals;->q:Landroid/media/ImageWriter;

    .line 301
    .line 302
    iget-object v12, v1, Lals;->f:Ljava/nio/ByteBuffer;

    .line 303
    .line 304
    iget-object v13, v1, Lals;->g:Ljava/nio/ByteBuffer;

    .line 305
    .line 306
    iget-object v14, v1, Lals;->h:Ljava/nio/ByteBuffer;

    .line 307
    .line 308
    iget-object v15, v1, Lals;->i:Ljava/nio/ByteBuffer;

    .line 309
    .line 310
    iget-object v9, v1, Lals;->j:Ljava/nio/ByteBuffer;

    .line 311
    .line 312
    iget-object v2, v1, Lals;->k:Ljava/nio/ByteBuffer;

    .line 313
    .line 314
    monitor-exit v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 315
    if-eqz v6, :cond_26

    .line 316
    .line 317
    if-eqz v5, :cond_26

    .line 318
    .line 319
    iget-boolean v4, v1, Lals;->m:Z

    .line 320
    .line 321
    if-eqz v4, :cond_26

    .line 322
    .line 323
    iget v4, v1, Lals;->b:I

    .line 324
    .line 325
    const/16 v49, 0x0

    .line 326
    .line 327
    if-eqz v7, :cond_18

    .line 328
    .line 329
    if-ne v4, v10, :cond_f

    .line 330
    .line 331
    iget-boolean v2, v1, Lals;->d:Z

    .line 332
    .line 333
    invoke-static {v3, v7, v12, v0, v2}, Landroidx/camera/core/ImageProcessingUtil;->a(Lamm;Lars;Ljava/nio/ByteBuffer;IZ)Lamm;

    .line 334
    .line 335
    .line 336
    move-result-object v2

    .line 337
    move v10, v0

    .line 338
    move-object v0, v1

    .line 339
    move-object v3, v2

    .line 340
    move-object/from16 v51, v5

    .line 341
    .line 342
    move-object/from16 v50, v6

    .line 343
    .line 344
    goto/16 :goto_b

    .line 345
    .line 346
    :cond_f
    iget v2, v1, Lals;->b:I

    .line 347
    .line 348
    if-ne v2, v8, :cond_17

    .line 349
    .line 350
    iget-boolean v2, v1, Lals;->d:Z

    .line 351
    .line 352
    if-eqz v2, :cond_10

    .line 353
    .line 354
    invoke-static {v3}, Landroidx/camera/core/ImageProcessingUtil;->e(Lamm;)V

    .line 355
    .line 356
    .line 357
    :cond_10
    if-eqz v11, :cond_17

    .line 358
    .line 359
    if-eqz v13, :cond_17

    .line 360
    .line 361
    if-eqz v14, :cond_17

    .line 362
    .line 363
    if-eqz v15, :cond_17

    .line 364
    .line 365
    invoke-static {v3}, Landroidx/camera/core/ImageProcessingUtil;->d(Lamm;)Z

    .line 366
    .line 367
    .line 368
    move-result v2

    .line 369
    if-nez v2, :cond_11

    .line 370
    .line 371
    const-string v2, "ImageProcessingUtil"

    .line 372
    .line 373
    const-string v4, "Unsupported format for rotate YUV"

    .line 374
    .line 375
    invoke-static {v2, v4}, Lamq;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 376
    .line 377
    .line 378
    goto :goto_5

    .line 379
    :cond_11
    invoke-static {v0}, Landroidx/camera/core/ImageProcessingUtil;->c(I)Z

    .line 380
    .line 381
    .line 382
    move-result v2

    .line 383
    if-nez v2, :cond_12

    .line 384
    .line 385
    const-string v2, "ImageProcessingUtil"

    .line 386
    .line 387
    const-string v4, "Unsupported rotation degrees for rotate YUV"

    .line 388
    .line 389
    invoke-static {v2, v4}, Lamq;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 390
    .line 391
    .line 392
    goto :goto_5

    .line 393
    :cond_12
    if-nez v0, :cond_13

    .line 394
    .line 395
    :goto_5
    move v10, v0

    .line 396
    move-object v0, v1

    .line 397
    move-object/from16 v51, v5

    .line 398
    .line 399
    move-object/from16 v50, v6

    .line 400
    .line 401
    goto/16 :goto_a

    .line 402
    .line 403
    :cond_13
    invoke-interface {v3}, Lamm;->c()I

    .line 404
    .line 405
    .line 406
    move-result v23

    .line 407
    invoke-interface {v3}, Lamm;->b()I

    .line 408
    .line 409
    .line 410
    move-result v24

    .line 411
    invoke-interface {v3}, Lamm;->f()Ljava/util/List;

    .line 412
    .line 413
    .line 414
    move-result-object v2

    .line 415
    const/4 v4, 0x0

    .line 416
    invoke-interface {v2, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 417
    .line 418
    .line 419
    move-result-object v9

    .line 420
    check-cast v9, Lajy;

    .line 421
    .line 422
    invoke-interface {v9}, Lajy;->b()I

    .line 423
    .line 424
    .line 425
    move-result v4

    .line 426
    invoke-interface {v2, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 427
    .line 428
    .line 429
    move-result-object v9

    .line 430
    check-cast v9, Lajy;

    .line 431
    .line 432
    invoke-interface {v9}, Lajy;->b()I

    .line 433
    .line 434
    .line 435
    move-result v9

    .line 436
    invoke-interface {v2, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 437
    .line 438
    .line 439
    move-result-object v12

    .line 440
    check-cast v12, Lajy;

    .line 441
    .line 442
    invoke-interface {v12}, Lajy;->b()I

    .line 443
    .line 444
    .line 445
    move-result v12

    .line 446
    invoke-interface {v2, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 447
    .line 448
    .line 449
    move-result-object v16

    .line 450
    check-cast v16, Lajy;

    .line 451
    .line 452
    invoke-interface/range {v16 .. v16}, Lajy;->a()I

    .line 453
    .line 454
    .line 455
    move-result v16

    .line 456
    invoke-virtual {v11}, Landroid/media/ImageWriter;->dequeueInputImage()Landroid/media/Image;

    .line 457
    .line 458
    .line 459
    move-result-object v10

    .line 460
    if-nez v10, :cond_14

    .line 461
    .line 462
    move v10, v0

    .line 463
    move-object/from16 v51, v5

    .line 464
    .line 465
    move-object/from16 v50, v6

    .line 466
    .line 467
    goto/16 :goto_6

    .line 468
    .line 469
    :cond_14
    const/4 v8, 0x0

    .line 470
    invoke-interface {v2, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 471
    .line 472
    .line 473
    move-result-object v20

    .line 474
    check-cast v20, Lajy;

    .line 475
    .line 476
    invoke-interface/range {v20 .. v20}, Lajy;->c()Ljava/nio/ByteBuffer;

    .line 477
    .line 478
    .line 479
    move-result-object v8

    .line 480
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 481
    .line 482
    .line 483
    move-result-object v8

    .line 484
    check-cast v8, Ljava/nio/ByteBuffer;

    .line 485
    .line 486
    move/from16 v25, v0

    .line 487
    .line 488
    const/4 v0, 0x1

    .line 489
    invoke-interface {v2, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 490
    .line 491
    .line 492
    move-result-object v20

    .line 493
    check-cast v20, Lajy;

    .line 494
    .line 495
    invoke-interface/range {v20 .. v20}, Lajy;->c()Ljava/nio/ByteBuffer;

    .line 496
    .line 497
    .line 498
    move-result-object v0

    .line 499
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 500
    .line 501
    .line 502
    move-result-object v0

    .line 503
    check-cast v0, Ljava/nio/ByteBuffer;

    .line 504
    .line 505
    move-object/from16 v20, v0

    .line 506
    .line 507
    const/4 v0, 0x2

    .line 508
    invoke-interface {v2, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 509
    .line 510
    .line 511
    move-result-object v2

    .line 512
    check-cast v2, Lajy;

    .line 513
    .line 514
    invoke-interface {v2}, Lajy;->c()Ljava/nio/ByteBuffer;

    .line 515
    .line 516
    .line 517
    move-result-object v0

    .line 518
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 519
    .line 520
    .line 521
    move-result-object v0

    .line 522
    check-cast v0, Ljava/nio/ByteBuffer;

    .line 523
    .line 524
    invoke-virtual {v10}, Landroid/media/Image;->getPlanes()[Landroid/media/Image$Plane;

    .line 525
    .line 526
    .line 527
    move-result-object v2

    .line 528
    const/16 v17, 0x0

    .line 529
    .line 530
    aget-object v2, v2, v17

    .line 531
    .line 532
    invoke-virtual {v2}, Landroid/media/Image$Plane;->getBuffer()Ljava/nio/ByteBuffer;

    .line 533
    .line 534
    .line 535
    move-result-object v2

    .line 536
    invoke-virtual {v10}, Landroid/media/Image;->getPlanes()[Landroid/media/Image$Plane;

    .line 537
    .line 538
    .line 539
    move-result-object v21

    .line 540
    aget-object v21, v21, v17

    .line 541
    .line 542
    invoke-virtual/range {v21 .. v21}, Landroid/media/Image$Plane;->getRowStride()I

    .line 543
    .line 544
    .line 545
    move-result v21

    .line 546
    invoke-virtual {v10}, Landroid/media/Image;->getPlanes()[Landroid/media/Image$Plane;

    .line 547
    .line 548
    .line 549
    move-result-object v22

    .line 550
    aget-object v17, v22, v17

    .line 551
    .line 552
    invoke-virtual/range {v17 .. v17}, Landroid/media/Image$Plane;->getPixelStride()I

    .line 553
    .line 554
    .line 555
    move-result v17

    .line 556
    invoke-virtual {v10}, Landroid/media/Image;->getPlanes()[Landroid/media/Image$Plane;

    .line 557
    .line 558
    .line 559
    move-result-object v22

    .line 560
    const/16 v19, 0x1

    .line 561
    .line 562
    aget-object v22, v22, v19

    .line 563
    .line 564
    invoke-virtual/range {v22 .. v22}, Landroid/media/Image$Plane;->getBuffer()Ljava/nio/ByteBuffer;

    .line 565
    .line 566
    .line 567
    move-result-object v22

    .line 568
    invoke-virtual {v10}, Landroid/media/Image;->getPlanes()[Landroid/media/Image$Plane;

    .line 569
    .line 570
    .line 571
    move-result-object v27

    .line 572
    aget-object v27, v27, v19

    .line 573
    .line 574
    invoke-virtual/range {v27 .. v27}, Landroid/media/Image$Plane;->getRowStride()I

    .line 575
    .line 576
    .line 577
    move-result v27

    .line 578
    invoke-virtual {v10}, Landroid/media/Image;->getPlanes()[Landroid/media/Image$Plane;

    .line 579
    .line 580
    .line 581
    move-result-object v28

    .line 582
    aget-object v19, v28, v19

    .line 583
    .line 584
    invoke-virtual/range {v19 .. v19}, Landroid/media/Image$Plane;->getPixelStride()I

    .line 585
    .line 586
    .line 587
    move-result v19

    .line 588
    invoke-virtual {v10}, Landroid/media/Image;->getPlanes()[Landroid/media/Image$Plane;

    .line 589
    .line 590
    .line 591
    move-result-object v28

    .line 592
    const/16 v18, 0x2

    .line 593
    .line 594
    aget-object v28, v28, v18

    .line 595
    .line 596
    invoke-virtual/range {v28 .. v28}, Landroid/media/Image$Plane;->getBuffer()Ljava/nio/ByteBuffer;

    .line 597
    .line 598
    .line 599
    move-result-object v28

    .line 600
    invoke-virtual {v10}, Landroid/media/Image;->getPlanes()[Landroid/media/Image$Plane;

    .line 601
    .line 602
    .line 603
    move-result-object v29

    .line 604
    aget-object v29, v29, v18

    .line 605
    .line 606
    invoke-virtual/range {v29 .. v29}, Landroid/media/Image$Plane;->getRowStride()I

    .line 607
    .line 608
    .line 609
    move-result v29

    .line 610
    invoke-virtual {v10}, Landroid/media/Image;->getPlanes()[Landroid/media/Image$Plane;

    .line 611
    .line 612
    .line 613
    move-result-object v30

    .line 614
    aget-object v30, v30, v18

    .line 615
    .line 616
    invoke-virtual/range {v30 .. v30}, Landroid/media/Image$Plane;->getPixelStride()I

    .line 617
    .line 618
    .line 619
    move-result v30

    .line 620
    move/from16 v1, v27

    .line 621
    .line 622
    move-object/from16 v27, v7

    .line 623
    .line 624
    move v7, v9

    .line 625
    move v9, v12

    .line 626
    move/from16 v12, v21

    .line 627
    .line 628
    move-object/from16 v21, v14

    .line 629
    .line 630
    move-object/from16 v14, v22

    .line 631
    .line 632
    move-object/from16 v22, v15

    .line 633
    .line 634
    move v15, v1

    .line 635
    move-object/from16 v51, v5

    .line 636
    .line 637
    move-object/from16 v50, v6

    .line 638
    .line 639
    move/from16 v1, v18

    .line 640
    .line 641
    move-object/from16 v6, v20

    .line 642
    .line 643
    move/from16 v18, v29

    .line 644
    .line 645
    move v5, v4

    .line 646
    move-object v4, v8

    .line 647
    move-object/from16 v20, v13

    .line 648
    .line 649
    move/from16 v13, v17

    .line 650
    .line 651
    move-object/from16 v17, v28

    .line 652
    .line 653
    move-object v8, v0

    .line 654
    move-object v0, v11

    .line 655
    move-object v11, v2

    .line 656
    move-object v2, v10

    .line 657
    move/from16 v10, v16

    .line 658
    .line 659
    move/from16 v16, v19

    .line 660
    .line 661
    move/from16 v19, v30

    .line 662
    .line 663
    invoke-static/range {v4 .. v25}, Landroidx/camera/core/ImageProcessingUtil;->nativeRotateYUV(Ljava/nio/ByteBuffer;ILjava/nio/ByteBuffer;ILjava/nio/ByteBuffer;IILjava/nio/ByteBuffer;IILjava/nio/ByteBuffer;IILjava/nio/ByteBuffer;IILjava/nio/ByteBuffer;Ljava/nio/ByteBuffer;Ljava/nio/ByteBuffer;III)I

    .line 664
    .line 665
    .line 666
    move-result v4

    .line 667
    move/from16 v10, v25

    .line 668
    .line 669
    if-nez v4, :cond_16

    .line 670
    .line 671
    invoke-virtual {v0, v2}, Landroid/media/ImageWriter;->queueInputImage(Landroid/media/Image;)V

    .line 672
    .line 673
    .line 674
    invoke-interface/range {v27 .. v27}, Lars;->f()Lamm;

    .line 675
    .line 676
    .line 677
    move-result-object v0

    .line 678
    if-nez v0, :cond_15

    .line 679
    .line 680
    const-string v0, "ImageProcessingUtil"

    .line 681
    .line 682
    const-string v1, "YUV rotation acquireLatestImage failure"

    .line 683
    .line 684
    invoke-static {v0, v1}, Lamq;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 685
    .line 686
    .line 687
    goto/16 :goto_9

    .line 688
    .line 689
    :cond_15
    new-instance v2, Lanh;

    .line 690
    .line 691
    invoke-direct {v2, v0}, Lanh;-><init>(Lamm;)V

    .line 692
    .line 693
    .line 694
    new-instance v0, Lamh;

    .line 695
    .line 696
    invoke-direct {v0, v3, v1}, Lamh;-><init>(Ljava/lang/Object;I)V

    .line 697
    .line 698
    .line 699
    invoke-virtual {v2, v0}, Lali;->i(Lalh;)V

    .line 700
    .line 701
    .line 702
    move-object/from16 v0, p0

    .line 703
    .line 704
    move-object v3, v2

    .line 705
    goto/16 :goto_b

    .line 706
    .line 707
    :cond_16
    :goto_6
    const-string v0, "ImageProcessingUtil"

    .line 708
    .line 709
    const-string v1, "rotate YUV failure"

    .line 710
    .line 711
    invoke-static {v0, v1}, Lamq;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 712
    .line 713
    .line 714
    goto/16 :goto_9

    .line 715
    .line 716
    :cond_17
    move v10, v0

    .line 717
    move-object/from16 v51, v5

    .line 718
    .line 719
    move-object/from16 v50, v6

    .line 720
    .line 721
    goto/16 :goto_9

    .line 722
    .line 723
    :cond_18
    move-object/from16 v51, v5

    .line 724
    .line 725
    move-object/from16 v50, v6

    .line 726
    .line 727
    move v1, v10

    .line 728
    move-object/from16 v20, v13

    .line 729
    .line 730
    move-object/from16 v21, v14

    .line 731
    .line 732
    move-object/from16 v22, v15

    .line 733
    .line 734
    move v10, v0

    .line 735
    const/4 v0, 0x3

    .line 736
    if-ne v4, v0, :cond_20

    .line 737
    .line 738
    move-object/from16 v0, p0

    .line 739
    .line 740
    iget-boolean v4, v0, Lals;->d:Z

    .line 741
    .line 742
    if-eqz v4, :cond_19

    .line 743
    .line 744
    invoke-static {v3}, Landroidx/camera/core/ImageProcessingUtil;->e(Lamm;)V

    .line 745
    .line 746
    .line 747
    :cond_19
    if-eqz v20, :cond_21

    .line 748
    .line 749
    if-eqz v21, :cond_21

    .line 750
    .line 751
    if-eqz v22, :cond_21

    .line 752
    .line 753
    if-eqz v9, :cond_21

    .line 754
    .line 755
    if-eqz v2, :cond_21

    .line 756
    .line 757
    invoke-static {v3}, Landroidx/camera/core/ImageProcessingUtil;->d(Lamm;)Z

    .line 758
    .line 759
    .line 760
    move-result v4

    .line 761
    if-nez v4, :cond_1a

    .line 762
    .line 763
    const-string v1, "ImageProcessingUtil"

    .line 764
    .line 765
    const-string v2, "Unsupported format for rotate YUV"

    .line 766
    .line 767
    invoke-static {v1, v2}, Lamq;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 768
    .line 769
    .line 770
    goto/16 :goto_a

    .line 771
    .line 772
    :cond_1a
    invoke-static {v10}, Landroidx/camera/core/ImageProcessingUtil;->c(I)Z

    .line 773
    .line 774
    .line 775
    move-result v4

    .line 776
    if-nez v4, :cond_1b

    .line 777
    .line 778
    const-string v1, "ImageProcessingUtil"

    .line 779
    .line 780
    const-string v2, "Unsupported rotation degrees for rotate YUV"

    .line 781
    .line 782
    invoke-static {v1, v2}, Lamq;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 783
    .line 784
    .line 785
    goto/16 :goto_a

    .line 786
    .line 787
    :cond_1b
    const/4 v4, -0x1

    .line 788
    if-nez v10, :cond_1d

    .line 789
    .line 790
    invoke-interface {v3}, Lamm;->f()Ljava/util/List;

    .line 791
    .line 792
    .line 793
    move-result-object v5

    .line 794
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 795
    .line 796
    .line 797
    move-result v6

    .line 798
    const/4 v7, 0x3

    .line 799
    if-ne v6, v7, :cond_1c

    .line 800
    .line 801
    const/4 v6, 0x1

    .line 802
    invoke-interface {v5, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 803
    .line 804
    .line 805
    move-result-object v7

    .line 806
    check-cast v7, Lajy;

    .line 807
    .line 808
    invoke-interface {v7}, Lajy;->a()I

    .line 809
    .line 810
    .line 811
    move-result v7

    .line 812
    if-ne v7, v1, :cond_1c

    .line 813
    .line 814
    invoke-interface {v5, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 815
    .line 816
    .line 817
    move-result-object v7

    .line 818
    check-cast v7, Lajy;

    .line 819
    .line 820
    invoke-interface {v7}, Lajy;->c()Ljava/nio/ByteBuffer;

    .line 821
    .line 822
    .line 823
    move-result-object v7

    .line 824
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 825
    .line 826
    .line 827
    move-result-object v7

    .line 828
    check-cast v7, Ljava/nio/ByteBuffer;

    .line 829
    .line 830
    invoke-interface {v5, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 831
    .line 832
    .line 833
    move-result-object v5

    .line 834
    check-cast v5, Lajy;

    .line 835
    .line 836
    invoke-interface {v5}, Lajy;->c()Ljava/nio/ByteBuffer;

    .line 837
    .line 838
    .line 839
    move-result-object v5

    .line 840
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 841
    .line 842
    .line 843
    move-result-object v5

    .line 844
    check-cast v5, Ljava/nio/ByteBuffer;

    .line 845
    .line 846
    invoke-static {v7, v5}, Landroidx/camera/core/ImageProcessingUtil;->nativeGetYUVImageVUOff(Ljava/nio/ByteBuffer;Ljava/nio/ByteBuffer;)I

    .line 847
    .line 848
    .line 849
    move-result v5

    .line 850
    if-eq v5, v4, :cond_21

    .line 851
    .line 852
    :cond_1c
    const/4 v5, 0x0

    .line 853
    goto :goto_7

    .line 854
    :cond_1d
    move v5, v10

    .line 855
    :goto_7
    rem-int/lit16 v6, v5, 0xb4

    .line 856
    .line 857
    if-nez v6, :cond_1e

    .line 858
    .line 859
    invoke-interface {v3}, Lamm;->c()I

    .line 860
    .line 861
    .line 862
    move-result v6

    .line 863
    invoke-interface {v3}, Lamm;->b()I

    .line 864
    .line 865
    .line 866
    move-result v7

    .line 867
    goto :goto_8

    .line 868
    :cond_1e
    invoke-interface {v3}, Lamm;->b()I

    .line 869
    .line 870
    .line 871
    move-result v6

    .line 872
    invoke-interface {v3}, Lamm;->c()I

    .line 873
    .line 874
    .line 875
    move-result v7

    .line 876
    :goto_8
    move/from16 v35, v6

    .line 877
    .line 878
    move v8, v7

    .line 879
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->limit()I

    .line 880
    .line 881
    .line 882
    move-result v6

    .line 883
    add-int/2addr v6, v4

    .line 884
    const/4 v4, 0x1

    .line 885
    invoke-static {v2, v4, v6}, Landroidx/camera/core/ImageProcessingUtil;->nativeNewDirectByteBuffer(Ljava/nio/ByteBuffer;II)Ljava/nio/ByteBuffer;

    .line 886
    .line 887
    .line 888
    move-result-object v37

    .line 889
    invoke-interface {v3}, Lamm;->h()[Laml;

    .line 890
    .line 891
    .line 892
    move-result-object v6

    .line 893
    const/16 v17, 0x0

    .line 894
    .line 895
    aget-object v6, v6, v17

    .line 896
    .line 897
    invoke-interface {v6}, Laml;->c()Ljava/nio/ByteBuffer;

    .line 898
    .line 899
    .line 900
    move-result-object v27

    .line 901
    invoke-interface {v3}, Lamm;->h()[Laml;

    .line 902
    .line 903
    .line 904
    move-result-object v6

    .line 905
    aget-object v6, v6, v17

    .line 906
    .line 907
    invoke-interface {v6}, Laml;->b()I

    .line 908
    .line 909
    .line 910
    move-result v28

    .line 911
    invoke-interface {v3}, Lamm;->h()[Laml;

    .line 912
    .line 913
    .line 914
    move-result-object v6

    .line 915
    aget-object v6, v6, v4

    .line 916
    .line 917
    invoke-interface {v6}, Laml;->c()Ljava/nio/ByteBuffer;

    .line 918
    .line 919
    .line 920
    move-result-object v29

    .line 921
    invoke-interface {v3}, Lamm;->h()[Laml;

    .line 922
    .line 923
    .line 924
    move-result-object v6

    .line 925
    aget-object v4, v6, v4

    .line 926
    .line 927
    invoke-interface {v4}, Laml;->b()I

    .line 928
    .line 929
    .line 930
    move-result v30

    .line 931
    invoke-interface {v3}, Lamm;->h()[Laml;

    .line 932
    .line 933
    .line 934
    move-result-object v4

    .line 935
    aget-object v4, v4, v1

    .line 936
    .line 937
    invoke-interface {v4}, Laml;->c()Ljava/nio/ByteBuffer;

    .line 938
    .line 939
    .line 940
    move-result-object v31

    .line 941
    invoke-interface {v3}, Lamm;->h()[Laml;

    .line 942
    .line 943
    .line 944
    move-result-object v4

    .line 945
    aget-object v4, v4, v1

    .line 946
    .line 947
    invoke-interface {v4}, Laml;->b()I

    .line 948
    .line 949
    .line 950
    move-result v32

    .line 951
    invoke-interface {v3}, Lamm;->h()[Laml;

    .line 952
    .line 953
    .line 954
    move-result-object v4

    .line 955
    aget-object v1, v4, v1

    .line 956
    .line 957
    invoke-interface {v1}, Laml;->a()I

    .line 958
    .line 959
    .line 960
    move-result v33

    .line 961
    invoke-interface {v3}, Lamm;->c()I

    .line 962
    .line 963
    .line 964
    move-result v46

    .line 965
    invoke-interface {v3}, Lamm;->b()I

    .line 966
    .line 967
    .line 968
    move-result v47

    .line 969
    const/16 v36, 0x1

    .line 970
    .line 971
    const/16 v39, 0x2

    .line 972
    .line 973
    const/16 v42, 0x2

    .line 974
    .line 975
    move/from16 v38, v35

    .line 976
    .line 977
    move/from16 v41, v35

    .line 978
    .line 979
    move-object/from16 v40, v2

    .line 980
    .line 981
    move/from16 v48, v5

    .line 982
    .line 983
    move-object/from16 v34, v9

    .line 984
    .line 985
    move-object/from16 v43, v20

    .line 986
    .line 987
    move-object/from16 v44, v21

    .line 988
    .line 989
    move-object/from16 v45, v22

    .line 990
    .line 991
    invoke-static/range {v27 .. v48}, Landroidx/camera/core/ImageProcessingUtil;->nativeRotateYUV(Ljava/nio/ByteBuffer;ILjava/nio/ByteBuffer;ILjava/nio/ByteBuffer;IILjava/nio/ByteBuffer;IILjava/nio/ByteBuffer;IILjava/nio/ByteBuffer;IILjava/nio/ByteBuffer;Ljava/nio/ByteBuffer;Ljava/nio/ByteBuffer;III)I

    .line 992
    .line 993
    .line 994
    move-result v1

    .line 995
    move-object/from16 v6, v40

    .line 996
    .line 997
    if-eqz v1, :cond_1f

    .line 998
    .line 999
    const-string v1, "ImageProcessingUtil"

    .line 1000
    .line 1001
    const-string v2, "rotate YUV failure"

    .line 1002
    .line 1003
    invoke-static {v1, v2}, Lamq;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 1004
    .line 1005
    .line 1006
    goto :goto_a

    .line 1007
    :cond_1f
    new-instance v1, Lanh;

    .line 1008
    .line 1009
    new-instance v2, Lamj;

    .line 1010
    .line 1011
    move-object/from16 v4, v34

    .line 1012
    .line 1013
    move/from16 v7, v35

    .line 1014
    .line 1015
    move-object/from16 v5, v37

    .line 1016
    .line 1017
    invoke-direct/range {v2 .. v8}, Lamj;-><init>(Lamm;Ljava/nio/ByteBuffer;Ljava/nio/ByteBuffer;Ljava/nio/ByteBuffer;II)V

    .line 1018
    .line 1019
    .line 1020
    invoke-direct {v1, v2}, Lanh;-><init>(Lamm;)V

    .line 1021
    .line 1022
    .line 1023
    move-object v3, v1

    .line 1024
    goto :goto_b

    .line 1025
    :cond_20
    :goto_9
    move-object/from16 v0, p0

    .line 1026
    .line 1027
    :cond_21
    :goto_a
    move-object/from16 v3, v49

    .line 1028
    .line 1029
    :goto_b
    if-nez v3, :cond_22

    .line 1030
    .line 1031
    move-object/from16 v5, p1

    .line 1032
    .line 1033
    goto :goto_c

    .line 1034
    :cond_22
    move-object v5, v3

    .line 1035
    :goto_c
    new-instance v6, Landroid/graphics/Rect;

    .line 1036
    .line 1037
    invoke-direct {v6}, Landroid/graphics/Rect;-><init>()V

    .line 1038
    .line 1039
    .line 1040
    new-instance v4, Landroid/graphics/Matrix;

    .line 1041
    .line 1042
    invoke-direct {v4}, Landroid/graphics/Matrix;-><init>()V

    .line 1043
    .line 1044
    .line 1045
    iget-object v1, v0, Lals;->l:Ljava/lang/Object;

    .line 1046
    .line 1047
    monitor-enter v1

    .line 1048
    if-eqz v26, :cond_25

    .line 1049
    .line 1050
    if-nez v3, :cond_23

    .line 1051
    .line 1052
    if-nez v10, :cond_25

    .line 1053
    .line 1054
    :cond_23
    :try_start_1
    invoke-interface/range {p1 .. p1}, Lamm;->c()I

    .line 1055
    .line 1056
    .line 1057
    move-result v2

    .line 1058
    invoke-interface/range {p1 .. p1}, Lamm;->b()I

    .line 1059
    .line 1060
    .line 1061
    move-result v3

    .line 1062
    invoke-interface {v5}, Lamm;->c()I

    .line 1063
    .line 1064
    .line 1065
    move-result v7

    .line 1066
    invoke-interface {v5}, Lamm;->b()I

    .line 1067
    .line 1068
    .line 1069
    move-result v8

    .line 1070
    iget v9, v0, Lals;->a:I

    .line 1071
    .line 1072
    new-instance v11, Landroid/graphics/Matrix;

    .line 1073
    .line 1074
    invoke-direct {v11}, Landroid/graphics/Matrix;-><init>()V

    .line 1075
    .line 1076
    .line 1077
    if-lez v9, :cond_24

    .line 1078
    .line 1079
    new-instance v12, Landroid/graphics/RectF;

    .line 1080
    .line 1081
    int-to-float v2, v2

    .line 1082
    int-to-float v3, v3

    .line 1083
    const/4 v13, 0x0

    .line 1084
    invoke-direct {v12, v13, v13, v2, v3}, Landroid/graphics/RectF;-><init>(FFFF)V

    .line 1085
    .line 1086
    .line 1087
    sget-object v2, Lauk;->a:Landroid/graphics/RectF;

    .line 1088
    .line 1089
    sget-object v3, Landroid/graphics/Matrix$ScaleToFit;->FILL:Landroid/graphics/Matrix$ScaleToFit;

    .line 1090
    .line 1091
    invoke-virtual {v11, v12, v2, v3}, Landroid/graphics/Matrix;->setRectToRect(Landroid/graphics/RectF;Landroid/graphics/RectF;Landroid/graphics/Matrix$ScaleToFit;)Z

    .line 1092
    .line 1093
    .line 1094
    int-to-float v2, v9

    .line 1095
    invoke-virtual {v11, v2}, Landroid/graphics/Matrix;->postRotate(F)Z

    .line 1096
    .line 1097
    .line 1098
    new-instance v2, Landroid/graphics/RectF;

    .line 1099
    .line 1100
    int-to-float v3, v7

    .line 1101
    int-to-float v7, v8

    .line 1102
    invoke-direct {v2, v13, v13, v3, v7}, Landroid/graphics/RectF;-><init>(FFFF)V

    .line 1103
    .line 1104
    .line 1105
    invoke-static {v2}, Lauk;->b(Landroid/graphics/RectF;)Landroid/graphics/Matrix;

    .line 1106
    .line 1107
    .line 1108
    move-result-object v2

    .line 1109
    invoke-virtual {v11, v2}, Landroid/graphics/Matrix;->postConcat(Landroid/graphics/Matrix;)Z

    .line 1110
    .line 1111
    .line 1112
    :cond_24
    iget-object v2, v0, Lals;->r:Landroid/graphics/Rect;

    .line 1113
    .line 1114
    new-instance v3, Landroid/graphics/RectF;

    .line 1115
    .line 1116
    invoke-direct {v3, v2}, Landroid/graphics/RectF;-><init>(Landroid/graphics/Rect;)V

    .line 1117
    .line 1118
    .line 1119
    invoke-virtual {v11, v3}, Landroid/graphics/Matrix;->mapRect(Landroid/graphics/RectF;)Z

    .line 1120
    .line 1121
    .line 1122
    new-instance v2, Landroid/graphics/Rect;

    .line 1123
    .line 1124
    invoke-direct {v2}, Landroid/graphics/Rect;-><init>()V

    .line 1125
    .line 1126
    .line 1127
    invoke-virtual {v3, v2}, Landroid/graphics/RectF;->round(Landroid/graphics/Rect;)V

    .line 1128
    .line 1129
    .line 1130
    iput-object v2, v0, Lals;->s:Landroid/graphics/Rect;

    .line 1131
    .line 1132
    iget-object v2, v0, Lals;->u:Landroid/graphics/Matrix;

    .line 1133
    .line 1134
    iget-object v3, v0, Lals;->t:Landroid/graphics/Matrix;

    .line 1135
    .line 1136
    invoke-virtual {v2, v3, v11}, Landroid/graphics/Matrix;->setConcat(Landroid/graphics/Matrix;Landroid/graphics/Matrix;)Z

    .line 1137
    .line 1138
    .line 1139
    :cond_25
    iput v10, v0, Lals;->o:I

    .line 1140
    .line 1141
    iget-object v2, v0, Lals;->s:Landroid/graphics/Rect;

    .line 1142
    .line 1143
    invoke-virtual {v6, v2}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V

    .line 1144
    .line 1145
    .line 1146
    iget-object v2, v0, Lals;->u:Landroid/graphics/Matrix;

    .line 1147
    .line 1148
    invoke-virtual {v4, v2}, Landroid/graphics/Matrix;->set(Landroid/graphics/Matrix;)V

    .line 1149
    .line 1150
    .line 1151
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 1152
    new-instance v0, Lalr;

    .line 1153
    .line 1154
    move-object/from16 v1, p0

    .line 1155
    .line 1156
    move-object/from16 v3, p1

    .line 1157
    .line 1158
    move-object/from16 v7, v50

    .line 1159
    .line 1160
    move-object/from16 v2, v51

    .line 1161
    .line 1162
    invoke-direct/range {v0 .. v7}, Lalr;-><init>(Lals;Ljava/util/concurrent/Executor;Lamm;Landroid/graphics/Matrix;Lamm;Landroid/graphics/Rect;Lall;)V

    .line 1163
    .line 1164
    .line 1165
    invoke-static {v0}, Lbou;->C(Lbdk;)Lycb;

    .line 1166
    .line 1167
    .line 1168
    move-result-object v0

    .line 1169
    goto :goto_e

    .line 1170
    :goto_d
    :try_start_2
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 1171
    throw v0

    .line 1172
    :catchall_0
    move-exception v0

    .line 1173
    goto :goto_d

    .line 1174
    :cond_26
    new-instance v0, Lblv;

    .line 1175
    .line 1176
    const-string v1, "No analyzer or executor currently set."

    .line 1177
    .line 1178
    invoke-direct {v0, v1}, Lblv;-><init>(Ljava/lang/String;)V

    .line 1179
    .line 1180
    .line 1181
    new-instance v1, Lava;

    .line 1182
    .line 1183
    invoke-direct {v1, v0}, Lava;-><init>(Ljava/lang/Throwable;)V

    .line 1184
    .line 1185
    .line 1186
    move-object v0, v1

    .line 1187
    :goto_e
    return-object v0

    .line 1188
    :goto_f
    :try_start_3
    monitor-exit v4
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 1189
    throw v0

    .line 1190
    :catchall_1
    move-exception v0

    .line 1191
    goto :goto_f
.end method

.method final synthetic c(Ljava/util/concurrent/Executor;Lamm;Landroid/graphics/Matrix;Lamm;Landroid/graphics/Rect;Lall;Lbdi;)Ljava/lang/Object;
    .locals 9

    .line 1
    :try_start_0
    new-instance v0, Lfet;

    .line 2
    .line 3
    const/4 v8, 0x1

    .line 4
    move-object v1, p0

    .line 5
    move-object v2, p2

    .line 6
    move-object v3, p3

    .line 7
    move-object v4, p4

    .line 8
    move-object v5, p5

    .line 9
    move-object v6, p6

    .line 10
    move-object/from16 v7, p7

    .line 11
    .line 12
    invoke-direct/range {v0 .. v8}, Lfet;-><init>(Lals;Lamm;Landroid/graphics/Matrix;Lamm;Landroid/graphics/Rect;Lall;Lbdi;I)V

    .line 13
    .line 14
    .line 15
    invoke-interface {p1, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V
    :try_end_0
    .catch Ljava/util/concurrent/RejectedExecutionException; {:try_start_0 .. :try_end_0} :catch_0

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :catch_0
    move-exception v0

    .line 20
    move-object p0, v0

    .line 21
    invoke-static {p4, p2}, Lals;->f(Lamm;Lamm;)V

    .line 22
    .line 23
    .line 24
    move-object/from16 v7, p7

    .line 25
    .line 26
    invoke-virtual {v7, p0}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 27
    .line 28
    .line 29
    :goto_0
    const-string p0, "analyzeImage"

    .line 30
    .line 31
    return-object p0
.end method

.method public abstract d()V
.end method

.method public final e()V
    .locals 2

    .line 1
    iget-object v0, p0, Lals;->e:Lane;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0}, Lane;->k()V

    .line 7
    .line 8
    .line 9
    iput-object v1, p0, Lals;->e:Lane;

    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Lals;->q:Landroid/media/ImageWriter;

    .line 12
    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    invoke-virtual {v0}, Landroid/media/ImageWriter;->close()V

    .line 16
    .line 17
    .line 18
    iput-object v1, p0, Lals;->q:Landroid/media/ImageWriter;

    .line 19
    .line 20
    :cond_1
    return-void
.end method

.method final g()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lals;->m:Z

    .line 3
    .line 4
    invoke-virtual {p0}, Lals;->d()V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Lals;->l:Ljava/lang/Object;

    .line 8
    .line 9
    monitor-enter v0

    .line 10
    :try_start_0
    invoke-virtual {p0}, Lals;->e()V

    .line 11
    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    iput-object v1, p0, Lals;->f:Ljava/nio/ByteBuffer;

    .line 15
    .line 16
    iput-object v1, p0, Lals;->g:Ljava/nio/ByteBuffer;

    .line 17
    .line 18
    iput-object v1, p0, Lals;->h:Ljava/nio/ByteBuffer;

    .line 19
    .line 20
    iput-object v1, p0, Lals;->i:Ljava/nio/ByteBuffer;

    .line 21
    .line 22
    iput-object v1, p0, Lals;->j:Ljava/nio/ByteBuffer;

    .line 23
    .line 24
    iput-object v1, p0, Lals;->k:Ljava/nio/ByteBuffer;

    .line 25
    .line 26
    monitor-exit v0

    .line 27
    return-void

    .line 28
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 29
    throw p0

    .line 30
    :catchall_0
    move-exception p0

    .line 31
    goto :goto_0
.end method

.method public final h(Lars;)V
    .locals 1

    .line 1
    :try_start_0
    invoke-virtual {p0, p1}, Lals;->a(Lars;)Lamm;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lals;->i(Lamm;)V
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_0

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :catch_0
    move-exception p0

    .line 12
    const-string p1, "ImageAnalysisAnalyzer"

    .line 13
    .line 14
    const-string v0, "Failed to acquire image."

    .line 15
    .line 16
    invoke-static {p1, v0, p0}, Lamq;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    :goto_0
    return-void
.end method

.method public abstract i(Lamm;)V
.end method

.method public final j(Ljava/util/concurrent/Executor;Lall;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lals;->l:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iput-object p2, p0, Lals;->n:Lall;

    .line 5
    .line 6
    iput-object p1, p0, Lals;->p:Ljava/util/concurrent/Executor;

    .line 7
    .line 8
    monitor-exit v0

    .line 9
    return-void

    .line 10
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    throw p0

    .line 12
    :catchall_0
    move-exception p0

    .line 13
    goto :goto_0
.end method

.method final k(Landroid/graphics/Matrix;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lals;->l:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iput-object p1, p0, Lals;->t:Landroid/graphics/Matrix;

    .line 5
    .line 6
    new-instance p1, Landroid/graphics/Matrix;

    .line 7
    .line 8
    iget-object v1, p0, Lals;->t:Landroid/graphics/Matrix;

    .line 9
    .line 10
    invoke-direct {p1, v1}, Landroid/graphics/Matrix;-><init>(Landroid/graphics/Matrix;)V

    .line 11
    .line 12
    .line 13
    iput-object p1, p0, Lals;->u:Landroid/graphics/Matrix;

    .line 14
    .line 15
    monitor-exit v0

    .line 16
    return-void

    .line 17
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    throw p0

    .line 19
    :catchall_0
    move-exception p0

    .line 20
    goto :goto_0
.end method

.method final l(Landroid/graphics/Rect;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lals;->l:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iput-object p1, p0, Lals;->r:Landroid/graphics/Rect;

    .line 5
    .line 6
    new-instance p1, Landroid/graphics/Rect;

    .line 7
    .line 8
    iget-object v1, p0, Lals;->r:Landroid/graphics/Rect;

    .line 9
    .line 10
    invoke-direct {p1, v1}, Landroid/graphics/Rect;-><init>(Landroid/graphics/Rect;)V

    .line 11
    .line 12
    .line 13
    iput-object p1, p0, Lals;->s:Landroid/graphics/Rect;

    .line 14
    .line 15
    monitor-exit v0

    .line 16
    return-void

    .line 17
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    throw p0

    .line 19
    :catchall_0
    move-exception p0

    .line 20
    goto :goto_0
.end method
