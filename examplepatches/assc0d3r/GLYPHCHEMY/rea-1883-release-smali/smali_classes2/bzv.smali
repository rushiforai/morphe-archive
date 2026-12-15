.class public final Lbzv;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:I

.field public final b:J

.field public final c:I

.field public final d:Lcae;

.field public e:Lbzn;

.field public f:Lbzx;

.field public final g:Lbzy;

.field public h:Lbzm;

.field public i:Lcdy;

.field private final j:Z

.field private k:Z

.field private final l:Lbzu;

.field private final m:Lbzr;


# direct methods
.method public constructor <init>(Lbzr;Lbzq;IJILcae;Lbzy;)V
    .locals 26

    .line 1
    move-object/from16 v2, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    move-object/from16 v4, p2

    .line 6
    .line 7
    move/from16 v11, p6

    .line 8
    .line 9
    move-object/from16 v12, p7

    .line 10
    .line 11
    const-string v1, "callback"

    .line 12
    .line 13
    invoke-static {v4, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string v3, "mSyncStrategy"

    .line 17
    .line 18
    invoke-static {v12, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object v0, v2, Lbzv;->m:Lbzr;

    .line 25
    .line 26
    move/from16 v8, p3

    .line 27
    .line 28
    iput v8, v2, Lbzv;->a:I

    .line 29
    .line 30
    move-wide/from16 v9, p4

    .line 31
    .line 32
    iput-wide v9, v2, Lbzv;->b:J

    .line 33
    .line 34
    iput v11, v2, Lbzv;->c:I

    .line 35
    .line 36
    iput-object v12, v2, Lbzv;->d:Lcae;

    .line 37
    .line 38
    new-instance v3, Lbzu;

    .line 39
    .line 40
    invoke-direct {v3, v2}, Lbzu;-><init>(Lbzv;)V

    .line 41
    .line 42
    .line 43
    iput-object v3, v2, Lbzv;->l:Lbzu;

    .line 44
    .line 45
    if-lez v11, :cond_d

    .line 46
    .line 47
    const/4 v5, 0x0

    .line 48
    if-nez p8, :cond_0

    .line 49
    .line 50
    const/4 v6, 0x1

    .line 51
    iput-boolean v6, v2, Lbzv;->j:Z

    .line 52
    .line 53
    new-instance v6, Lbzy;

    .line 54
    .line 55
    invoke-direct {v6}, Lbzy;-><init>()V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v6}, Lbzy;->e()V

    .line 59
    .line 60
    .line 61
    move-object v13, v6

    .line 62
    goto :goto_0

    .line 63
    :cond_0
    iput-boolean v5, v2, Lbzv;->j:Z

    .line 64
    .line 65
    invoke-virtual/range {p8 .. p8}, Lbzy;->d()Z

    .line 66
    .line 67
    .line 68
    move-result v6

    .line 69
    if-eqz v6, :cond_c

    .line 70
    .line 71
    move-object/from16 v13, p8

    .line 72
    .line 73
    :goto_0
    invoke-virtual {v13, v3}, Lbzy;->b(Lbzw;)V

    .line 74
    .line 75
    .line 76
    iput-object v13, v2, Lbzv;->g:Lbzy;

    .line 77
    .line 78
    iget v3, v0, Lbzr;->c:I

    .line 79
    .line 80
    const/4 v6, 0x4

    .line 81
    const/4 v7, 0x3

    .line 82
    const/4 v14, 0x7

    .line 83
    if-eqz v3, :cond_4

    .line 84
    .line 85
    if-eq v3, v14, :cond_3

    .line 86
    .line 87
    if-eq v3, v7, :cond_2

    .line 88
    .line 89
    if-eq v3, v6, :cond_1

    .line 90
    .line 91
    const/4 v3, -0x1

    .line 92
    goto :goto_1

    .line 93
    :cond_1
    move v3, v14

    .line 94
    goto :goto_1

    .line 95
    :cond_2
    move v3, v7

    .line 96
    goto :goto_1

    .line 97
    :cond_3
    move v3, v6

    .line 98
    goto :goto_1

    .line 99
    :cond_4
    move v3, v5

    .line 100
    :goto_1
    iget-object v15, v0, Lbzr;->d:Lfjk;

    .line 101
    .line 102
    iget v5, v0, Lbzr;->a:I

    .line 103
    .line 104
    iget v6, v0, Lbzr;->b:I

    .line 105
    .line 106
    int-to-float v7, v5

    .line 107
    int-to-float v14, v6

    .line 108
    iput v5, v15, Lfjk;->d:I

    .line 109
    .line 110
    iput v6, v15, Lfjk;->c:I

    .line 111
    .line 112
    iput v5, v15, Lfjk;->a:I

    .line 113
    .line 114
    iput v6, v15, Lfjk;->b:I

    .line 115
    .line 116
    if-eqz v3, :cond_8

    .line 117
    .line 118
    const/4 v2, 0x7

    .line 119
    if-eq v3, v2, :cond_7

    .line 120
    .line 121
    const/4 v2, 0x3

    .line 122
    if-eq v3, v2, :cond_6

    .line 123
    .line 124
    const/4 v2, 0x4

    .line 125
    if-eq v3, v2, :cond_5

    .line 126
    .line 127
    iget-object v2, v15, Lfjk;->e:Ljava/lang/Object;

    .line 128
    .line 129
    check-cast v2, [F

    .line 130
    .line 131
    const/4 v14, 0x0

    .line 132
    invoke-static {v2, v14}, Landroid/opengl/Matrix;->setIdentityM([FI)V

    .line 133
    .line 134
    .line 135
    move/from16 p8, v3

    .line 136
    .line 137
    goto :goto_2

    .line 138
    :cond_5
    const/4 v14, 0x0

    .line 139
    neg-float v2, v7

    .line 140
    iget-object v7, v15, Lfjk;->e:Ljava/lang/Object;

    .line 141
    .line 142
    move-object/from16 v20, v7

    .line 143
    .line 144
    check-cast v20, [F

    .line 145
    .line 146
    const/16 v24, 0x0

    .line 147
    .line 148
    const/high16 v25, 0x3f800000    # 1.0f

    .line 149
    .line 150
    const/16 v21, 0x0

    .line 151
    .line 152
    const/high16 v22, -0x3d4c0000    # -90.0f

    .line 153
    .line 154
    const/16 v23, 0x0

    .line 155
    .line 156
    invoke-static/range {v20 .. v25}, Landroid/opengl/Matrix;->setRotateM([FIFFFF)V

    .line 157
    .line 158
    .line 159
    move/from16 p8, v3

    .line 160
    .line 161
    move-object/from16 v7, v20

    .line 162
    .line 163
    const/4 v3, 0x0

    .line 164
    invoke-static {v7, v14, v2, v3, v3}, Landroid/opengl/Matrix;->translateM([FIFFF)V

    .line 165
    .line 166
    .line 167
    iput v6, v15, Lfjk;->a:I

    .line 168
    .line 169
    iput v5, v15, Lfjk;->b:I

    .line 170
    .line 171
    goto :goto_2

    .line 172
    :cond_6
    move/from16 p8, v3

    .line 173
    .line 174
    neg-float v2, v7

    .line 175
    neg-float v3, v14

    .line 176
    iget-object v7, v15, Lfjk;->e:Ljava/lang/Object;

    .line 177
    .line 178
    move-object/from16 v20, v7

    .line 179
    .line 180
    check-cast v20, [F

    .line 181
    .line 182
    const/16 v24, 0x0

    .line 183
    .line 184
    const/high16 v25, 0x3f800000    # 1.0f

    .line 185
    .line 186
    const/16 v21, 0x0

    .line 187
    .line 188
    const/high16 v22, 0x43340000    # 180.0f

    .line 189
    .line 190
    const/16 v23, 0x0

    .line 191
    .line 192
    invoke-static/range {v20 .. v25}, Landroid/opengl/Matrix;->setRotateM([FIFFFF)V

    .line 193
    .line 194
    .line 195
    move-object/from16 v7, v20

    .line 196
    .line 197
    const/4 v8, 0x0

    .line 198
    const/4 v14, 0x0

    .line 199
    invoke-static {v7, v8, v2, v3, v14}, Landroid/opengl/Matrix;->translateM([FIFFF)V

    .line 200
    .line 201
    .line 202
    goto :goto_2

    .line 203
    :cond_7
    move/from16 p8, v3

    .line 204
    .line 205
    const/4 v3, 0x0

    .line 206
    const/4 v8, 0x0

    .line 207
    neg-float v2, v14

    .line 208
    iget-object v7, v15, Lfjk;->e:Ljava/lang/Object;

    .line 209
    .line 210
    move-object/from16 v16, v7

    .line 211
    .line 212
    check-cast v16, [F

    .line 213
    .line 214
    const/16 v20, 0x0

    .line 215
    .line 216
    const/high16 v21, 0x3f800000    # 1.0f

    .line 217
    .line 218
    const/16 v17, 0x0

    .line 219
    .line 220
    const/high16 v18, 0x42b40000    # 90.0f

    .line 221
    .line 222
    const/16 v19, 0x0

    .line 223
    .line 224
    invoke-static/range {v16 .. v21}, Landroid/opengl/Matrix;->setRotateM([FIFFFF)V

    .line 225
    .line 226
    .line 227
    move-object/from16 v7, v16

    .line 228
    .line 229
    invoke-static {v7, v8, v3, v2, v3}, Landroid/opengl/Matrix;->translateM([FIFFF)V

    .line 230
    .line 231
    .line 232
    iput v6, v15, Lfjk;->a:I

    .line 233
    .line 234
    iput v5, v15, Lfjk;->b:I

    .line 235
    .line 236
    goto :goto_2

    .line 237
    :cond_8
    move/from16 p8, v3

    .line 238
    .line 239
    const/4 v8, 0x0

    .line 240
    iget-object v2, v15, Lfjk;->e:Ljava/lang/Object;

    .line 241
    .line 242
    check-cast v2, [F

    .line 243
    .line 244
    invoke-static {v2, v8}, Landroid/opengl/Matrix;->setIdentityM([FI)V

    .line 245
    .line 246
    .line 247
    :goto_2
    iget-object v0, v0, Lbzr;->e:Lcdy;

    .line 248
    .line 249
    new-instance v3, Lbzn;

    .line 250
    .line 251
    move v2, v6

    .line 252
    iget v6, v15, Lfjk;->a:I

    .line 253
    .line 254
    iget v7, v15, Lfjk;->b:I

    .line 255
    .line 256
    move/from16 v8, p3

    .line 257
    .line 258
    move/from16 v16, v2

    .line 259
    .line 260
    move v14, v5

    .line 261
    move-object v5, v3

    .line 262
    invoke-direct/range {v5 .. v11}, Lbzn;-><init>(IIIJI)V

    .line 263
    .line 264
    .line 265
    invoke-static {v4, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 266
    .line 267
    .line 268
    new-instance v7, Lbzo;

    .line 269
    .line 270
    move-object v5, v0

    .line 271
    new-instance v0, Lbzt;

    .line 272
    .line 273
    move-object/from16 v2, p0

    .line 274
    .line 275
    move/from16 v6, p8

    .line 276
    .line 277
    move-object v1, v15

    .line 278
    invoke-direct/range {v0 .. v6}, Lbzt;-><init>(Lfjk;Lbzv;Lbzn;Lbzq;Lcdy;I)V

    .line 279
    .line 280
    .line 281
    invoke-direct {v7, v0, v12}, Lbzo;-><init>(Lbzt;Lcae;)V

    .line 282
    .line 283
    .line 284
    iput-object v3, v2, Lbzv;->e:Lbzn;

    .line 285
    .line 286
    iput-object v5, v2, Lbzv;->i:Lcdy;

    .line 287
    .line 288
    iget-object v0, v13, Lbzy;->b:Lcac;

    .line 289
    .line 290
    if-eqz v0, :cond_b

    .line 291
    .line 292
    sget-object v1, Lbzy;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 293
    .line 294
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndIncrement()I

    .line 295
    .line 296
    .line 297
    move-result v1

    .line 298
    iget-object v3, v0, Lcac;->d:Landroid/os/Handler;

    .line 299
    .line 300
    if-eqz v3, :cond_a

    .line 301
    .line 302
    iget-object v4, v0, Lcac;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 303
    .line 304
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 305
    .line 306
    .line 307
    move-result v4

    .line 308
    if-nez v4, :cond_9

    .line 309
    .line 310
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 311
    .line 312
    .line 313
    move-result-object v4

    .line 314
    new-instance v5, Lcaa;

    .line 315
    .line 316
    move-object/from16 p2, v0

    .line 317
    .line 318
    move/from16 p3, v1

    .line 319
    .line 320
    move-object/from16 p1, v5

    .line 321
    .line 322
    move-object/from16 p4, v7

    .line 323
    .line 324
    move/from16 p5, v14

    .line 325
    .line 326
    move/from16 p6, v16

    .line 327
    .line 328
    invoke-direct/range {p1 .. p6}, Lcaa;-><init>(Lcac;ILbzo;II)V

    .line 329
    .line 330
    .line 331
    move-object/from16 v1, p1

    .line 332
    .line 333
    move/from16 v0, p3

    .line 334
    .line 335
    invoke-static {v3, v4, v1}, Lbor;->g(Landroid/os/Handler;Ljava/lang/Object;Ljava/lang/Runnable;)V

    .line 336
    .line 337
    .line 338
    goto :goto_3

    .line 339
    :cond_9
    move v0, v1

    .line 340
    :goto_3
    new-instance v1, Lbzx;

    .line 341
    .line 342
    new-instance v3, Lbv;

    .line 343
    .line 344
    const/16 v4, 0xa

    .line 345
    .line 346
    invoke-direct {v3, v4}, Lbv;-><init>(I)V

    .line 347
    .line 348
    .line 349
    invoke-direct {v1, v0, v13, v3}, Lbzx;-><init>(ILbzy;Lacxh;)V

    .line 350
    .line 351
    .line 352
    iget-object v0, v13, Lbzy;->c:Ljava/util/ArrayList;

    .line 353
    .line 354
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 355
    .line 356
    .line 357
    iput-object v1, v2, Lbzv;->f:Lbzx;

    .line 358
    .line 359
    return-void

    .line 360
    :cond_a
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 361
    .line 362
    const-string v1, "Did you forget to call GLThread.start()?"

    .line 363
    .line 364
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 365
    .line 366
    .line 367
    throw v0

    .line 368
    :cond_b
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 369
    .line 370
    const-string v1, "GLThread not started, did you forget to call start?"

    .line 371
    .line 372
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 373
    .line 374
    .line 375
    throw v0

    .line 376
    :cond_c
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 377
    .line 378
    const-string v1, "The provided GLRenderer must be running prior to creation of GLFrameBufferRenderer, did you forget to call GLRenderer#start()?"

    .line 379
    .line 380
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 381
    .line 382
    .line 383
    throw v0

    .line 384
    :cond_d
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 385
    .line 386
    const-string v1, "FrameBufferRenderer must have at least 1 buffer"

    .line 387
    .line 388
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 389
    .line 390
    .line 391
    throw v0
.end method


# virtual methods
.method public final a()V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lbzv;->k:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object p0, p0, Lbzv;->f:Lbzx;

    .line 6
    .line 7
    if-eqz p0, :cond_2

    .line 8
    .line 9
    iget-object v0, p0, Lbzx;->c:Lbzy;

    .line 10
    .line 11
    if-eqz v0, :cond_2

    .line 12
    .line 13
    iget p0, p0, Lbzx;->a:I

    .line 14
    .line 15
    iget-object v0, v0, Lbzy;->b:Lcac;

    .line 16
    .line 17
    if-eqz v0, :cond_2

    .line 18
    .line 19
    iget-object v1, v0, Lcac;->d:Landroid/os/Handler;

    .line 20
    .line 21
    if-eqz v1, :cond_0

    .line 22
    .line 23
    iget-object v2, v0, Lcac;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 24
    .line 25
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    if-nez v2, :cond_2

    .line 30
    .line 31
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    new-instance v3, Lbzz;

    .line 36
    .line 37
    invoke-direct {v3, v0, p0}, Lbzz;-><init>(Lcac;I)V

    .line 38
    .line 39
    .line 40
    invoke-static {v1, v2, v3}, Lbor;->g(Landroid/os/Handler;Ljava/lang/Object;Ljava/lang/Runnable;)V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 45
    .line 46
    const-string v0, "Did you forget to call GLThread.start()?"

    .line 47
    .line 48
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    throw p0

    .line 52
    :cond_1
    const-string p0, "GLFrameBufferRenderer"

    .line 53
    .line 54
    const-string v0, "renderer is released, ignoring request"

    .line 55
    .line 56
    invoke-static {p0, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 57
    .line 58
    .line 59
    :cond_2
    :goto_0
    return-void
.end method

.method public final b()V
    .locals 12

    .line 1
    iget-boolean v0, p0, Lbzv;->k:Z

    .line 2
    .line 3
    if-nez v0, :cond_4

    .line 4
    .line 5
    iget-object v0, p0, Lbzv;->e:Lbzn;

    .line 6
    .line 7
    iget-object v1, p0, Lbzv;->f:Lbzx;

    .line 8
    .line 9
    iget-object v2, p0, Lbzv;->i:Lcdy;

    .line 10
    .line 11
    if-eqz v1, :cond_2

    .line 12
    .line 13
    iget-object v3, v1, Lbzx;->c:Lbzy;

    .line 14
    .line 15
    if-eqz v3, :cond_2

    .line 16
    .line 17
    iget-object v4, v3, Lbzy;->c:Ljava/util/ArrayList;

    .line 18
    .line 19
    invoke-virtual {v4, v1}, Ljava/util/ArrayList;->contains(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result v5

    .line 23
    if-eqz v5, :cond_2

    .line 24
    .line 25
    new-instance v5, Ladp;

    .line 26
    .line 27
    const/16 v6, 0xa

    .line 28
    .line 29
    invoke-direct {v5, v1, v6}, Ladp;-><init>(Ljava/lang/Object;I)V

    .line 30
    .line 31
    .line 32
    new-instance v9, Lblx;

    .line 33
    .line 34
    const/4 v6, 0x5

    .line 35
    invoke-direct {v9, v5, v1, v6}, Lblx;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 36
    .line 37
    .line 38
    iget-object v7, v3, Lbzy;->b:Lcac;

    .line 39
    .line 40
    if-eqz v7, :cond_1

    .line 41
    .line 42
    iget v8, v1, Lbzx;->a:I

    .line 43
    .line 44
    iget-object v3, v7, Lcac;->d:Landroid/os/Handler;

    .line 45
    .line 46
    if-eqz v3, :cond_0

    .line 47
    .line 48
    iget-object v5, v7, Lcac;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 49
    .line 50
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 51
    .line 52
    .line 53
    move-result v5

    .line 54
    if-nez v5, :cond_1

    .line 55
    .line 56
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 57
    .line 58
    .line 59
    move-result-object v5

    .line 60
    invoke-virtual {v3, v5}, Landroid/os/Handler;->removeCallbacksAndMessages(Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    new-instance v6, Lmp;

    .line 64
    .line 65
    const/16 v10, 0x8

    .line 66
    .line 67
    const/4 v11, 0x0

    .line 68
    invoke-direct/range {v6 .. v11}, Lmp;-><init>(Ljava/lang/Object;ILjava/lang/Object;I[B)V

    .line 69
    .line 70
    .line 71
    invoke-static {v3, v5, v6}, Lbor;->g(Landroid/os/Handler;Ljava/lang/Object;Ljava/lang/Runnable;)V

    .line 72
    .line 73
    .line 74
    goto :goto_0

    .line 75
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 76
    .line 77
    const-string v0, "Did you forget to call GLThread.start()?"

    .line 78
    .line 79
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    throw p0

    .line 83
    :cond_1
    :goto_0
    invoke-virtual {v4, v1}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 84
    .line 85
    .line 86
    :cond_2
    iget-object v1, p0, Lbzv;->g:Lbzy;

    .line 87
    .line 88
    new-instance v3, Lpf;

    .line 89
    .line 90
    const/16 v4, 0xf

    .line 91
    .line 92
    invoke-direct {v3, p0, v2, v0, v4}, Lpf;-><init>(Lbzv;Lcdy;Lbzn;I)V

    .line 93
    .line 94
    .line 95
    invoke-virtual {v1, v3}, Lbzy;->a(Ljava/lang/Runnable;)V

    .line 96
    .line 97
    .line 98
    const/4 v0, 0x0

    .line 99
    iput-object v0, p0, Lbzv;->e:Lbzn;

    .line 100
    .line 101
    iput-object v0, p0, Lbzv;->i:Lcdy;

    .line 102
    .line 103
    iput-object v0, p0, Lbzv;->f:Lbzx;

    .line 104
    .line 105
    iget-object v0, p0, Lbzv;->l:Lbzu;

    .line 106
    .line 107
    invoke-virtual {v1, v0}, Lbzy;->c(Lbzw;)V

    .line 108
    .line 109
    .line 110
    iget-boolean v0, p0, Lbzv;->j:Z

    .line 111
    .line 112
    if-eqz v0, :cond_3

    .line 113
    .line 114
    invoke-virtual {v1}, Lbzy;->f()V

    .line 115
    .line 116
    .line 117
    :cond_3
    const/4 v0, 0x1

    .line 118
    iput-boolean v0, p0, Lbzv;->k:Z

    .line 119
    .line 120
    goto :goto_1

    .line 121
    :cond_4
    const-string p0, "GLFrameBufferRenderer"

    .line 122
    .line 123
    const-string v0, "Attempt to release already released GLFrameBufferRenderer"

    .line 124
    .line 125
    invoke-static {p0, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 126
    .line 127
    .line 128
    :goto_1
    return-void
.end method
