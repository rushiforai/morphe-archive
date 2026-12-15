.class public final Lccj;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field private final a:Lcci;

.field private final b:Lcck;

.field private c:J

.field private d:D

.field private e:J

.field private final f:Ljava/util/List;

.field private g:D

.field private final h:Lcck;

.field private final i:Lcck;

.field private final j:Lcck;

.field private final k:Lcck;

.field private final l:I

.field private final m:I

.field private n:D

.field private o:D

.field private p:D

.field private q:D

.field private final r:Z

.field private final s:I


# direct methods
.method public constructor <init>(III)V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lcci;

    .line 5
    .line 6
    invoke-direct {v0}, Lcci;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lccj;->a:Lcci;

    .line 10
    .line 11
    new-instance v1, Lcck;

    .line 12
    .line 13
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v1, p0, Lccj;->b:Lcck;

    .line 17
    .line 18
    new-instance v1, Ljava/util/LinkedList;

    .line 19
    .line 20
    invoke-direct {v1}, Ljava/util/LinkedList;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v1, p0, Lccj;->f:Ljava/util/List;

    .line 24
    .line 25
    const-wide/16 v1, 0x0

    .line 26
    .line 27
    iput-wide v1, p0, Lccj;->g:D

    .line 28
    .line 29
    new-instance v3, Lcck;

    .line 30
    .line 31
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 32
    .line 33
    .line 34
    iput-object v3, p0, Lccj;->h:Lcck;

    .line 35
    .line 36
    new-instance v3, Lcck;

    .line 37
    .line 38
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 39
    .line 40
    .line 41
    iput-object v3, p0, Lccj;->i:Lcck;

    .line 42
    .line 43
    new-instance v3, Lcck;

    .line 44
    .line 45
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 46
    .line 47
    .line 48
    iput-object v3, p0, Lccj;->j:Lcck;

    .line 49
    .line 50
    new-instance v3, Lcck;

    .line 51
    .line 52
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 53
    .line 54
    .line 55
    iput-object v3, p0, Lccj;->k:Lcck;

    .line 56
    .line 57
    iput-wide v1, p0, Lccj;->n:D

    .line 58
    .line 59
    iput-wide v1, p0, Lccj;->o:D

    .line 60
    .line 61
    iput-wide v1, p0, Lccj;->p:D

    .line 62
    .line 63
    iput-wide v1, p0, Lccj;->q:D

    .line 64
    .line 65
    iput p1, p0, Lccj;->s:I

    .line 66
    .line 67
    invoke-virtual {v0}, Lcci;->a()V

    .line 68
    .line 69
    .line 70
    const-wide/16 v3, 0x0

    .line 71
    .line 72
    iput-wide v3, p0, Lccj;->c:J

    .line 73
    .line 74
    iput-wide v1, p0, Lccj;->d:D

    .line 75
    .line 76
    iput-wide v3, p0, Lccj;->e:J

    .line 77
    .line 78
    iput p2, p0, Lccj;->l:I

    .line 79
    .line 80
    iput p3, p0, Lccj;->m:I

    .line 81
    .line 82
    invoke-static {}, Lccd;->a()Lccd;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    iget-boolean p1, p1, Lccd;->a:Z

    .line 87
    .line 88
    iput-boolean p1, p0, Lccj;->r:Z

    .line 89
    .line 90
    return-void
.end method

.method private static final c(DDD)D
    .locals 0

    .line 1
    sub-double/2addr p0, p2

    .line 2
    sub-double/2addr p4, p2

    .line 3
    div-double/2addr p0, p4

    .line 4
    const-wide/16 p2, 0x0

    .line 5
    .line 6
    invoke-static {p0, p1, p2, p3}, Ljava/lang/Math;->max(DD)D

    .line 7
    .line 8
    .line 9
    move-result-wide p0

    .line 10
    const-wide/high16 p2, 0x3ff0000000000000L    # 1.0

    .line 11
    .line 12
    invoke-static {p2, p3, p0, p1}, Ljava/lang/Math;->min(DD)D

    .line 13
    .line 14
    .line 15
    move-result-wide p0

    .line 16
    return-wide p0
.end method


# virtual methods
.method public final a(I)Landroid/view/MotionEvent;
    .locals 41

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lccj;->a:Lcci;

    .line 4
    .line 5
    iget v2, v1, Lcci;->j:I

    .line 6
    .line 7
    const/4 v3, 0x4

    .line 8
    if-ge v2, v3, :cond_0

    .line 9
    .line 10
    const/4 v4, 0x0

    .line 11
    return-object v4

    .line 12
    :cond_0
    move/from16 v2, p1

    .line 13
    .line 14
    int-to-double v2, v2

    .line 15
    iget-object v5, v0, Lccj;->h:Lcck;

    .line 16
    .line 17
    iget-object v6, v0, Lccj;->b:Lcck;

    .line 18
    .line 19
    invoke-virtual {v5, v6}, Lcck;->b(Lcck;)V

    .line 20
    .line 21
    .line 22
    iget-object v6, v0, Lccj;->i:Lcck;

    .line 23
    .line 24
    iget-object v7, v1, Lcci;->e:Lcck;

    .line 25
    .line 26
    invoke-virtual {v6, v7}, Lcck;->b(Lcck;)V

    .line 27
    .line 28
    .line 29
    iget-object v7, v0, Lccj;->j:Lcck;

    .line 30
    .line 31
    iget-object v8, v1, Lcci;->f:Lcck;

    .line 32
    .line 33
    invoke-virtual {v7, v8}, Lcck;->b(Lcck;)V

    .line 34
    .line 35
    .line 36
    iget-object v8, v0, Lccj;->k:Lcck;

    .line 37
    .line 38
    iget-object v9, v1, Lcci;->g:Lcck;

    .line 39
    .line 40
    invoke-virtual {v8, v9}, Lcck;->b(Lcck;)V

    .line 41
    .line 42
    .line 43
    iget-wide v9, v1, Lcci;->h:D

    .line 44
    .line 45
    iput-wide v9, v0, Lccj;->n:D

    .line 46
    .line 47
    iget-wide v9, v1, Lcci;->i:D

    .line 48
    .line 49
    invoke-virtual {v6}, Lcck;->a()D

    .line 50
    .line 51
    .line 52
    move-result-wide v11

    .line 53
    iget-wide v13, v0, Lccj;->g:D

    .line 54
    .line 55
    div-double/2addr v11, v13

    .line 56
    iget v1, v0, Lccj;->m:I

    .line 57
    .line 58
    const/4 v13, 0x1

    .line 59
    if-ne v1, v13, :cond_1

    .line 60
    .line 61
    const v14, 0x3ca3d70a    # 0.02f

    .line 62
    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_1
    const v14, 0x3dcccccd    # 0.1f

    .line 66
    .line 67
    .line 68
    :goto_0
    if-ne v1, v13, :cond_2

    .line 69
    .line 70
    const/high16 v15, 0x40000000    # 2.0f

    .line 71
    .line 72
    goto :goto_1

    .line 73
    :cond_2
    const/4 v15, 0x0

    .line 74
    :goto_1
    move/from16 v17, v13

    .line 75
    .line 76
    move/from16 v16, v14

    .line 77
    .line 78
    float-to-double v13, v15

    .line 79
    move-wide/from16 v39, v2

    .line 80
    .line 81
    move/from16 v2, v17

    .line 82
    .line 83
    move-wide/from16 v17, v39

    .line 84
    .line 85
    move/from16 v4, v16

    .line 86
    .line 87
    move-wide v15, v13

    .line 88
    const-wide/16 v13, 0x0

    .line 89
    .line 90
    invoke-static/range {v11 .. v16}, Lccj;->c(DDD)D

    .line 91
    .line 92
    .line 93
    move-result-wide v11

    .line 94
    float-to-double v3, v4

    .line 95
    invoke-virtual {v8}, Lcck;->a()D

    .line 96
    .line 97
    .line 98
    move-result-wide v21

    .line 99
    const-wide v25, 0x3fc99999a0000000L    # 0.20000000298023224

    .line 100
    .line 101
    .line 102
    .line 103
    .line 104
    move-wide/from16 v23, v3

    .line 105
    .line 106
    invoke-static/range {v21 .. v26}, Lccj;->c(DDD)D

    .line 107
    .line 108
    .line 109
    move-result-wide v3

    .line 110
    const-wide/high16 v13, 0x3ff0000000000000L    # 1.0

    .line 111
    .line 112
    sub-double v3, v13, v3

    .line 113
    .line 114
    mul-double/2addr v11, v3

    .line 115
    iget v3, v0, Lccj;->s:I

    .line 116
    .line 117
    const/4 v4, 0x2

    .line 118
    if-ne v3, v4, :cond_3

    .line 119
    .line 120
    move-wide v11, v13

    .line 121
    :cond_3
    new-instance v4, Landroid/view/MotionEvent$PointerProperties;

    .line 122
    .line 123
    invoke-direct {v4}, Landroid/view/MotionEvent$PointerProperties;-><init>()V

    .line 124
    .line 125
    .line 126
    new-array v15, v2, [Landroid/view/MotionEvent$PointerProperties;

    .line 127
    .line 128
    move-wide/from16 v37, v13

    .line 129
    .line 130
    const/4 v13, 0x0

    .line 131
    aput-object v4, v15, v13

    .line 132
    .line 133
    iget v14, v0, Lccj;->l:I

    .line 134
    .line 135
    iput v14, v4, Landroid/view/MotionEvent$PointerProperties;->id:I

    .line 136
    .line 137
    aget-object v4, v15, v13

    .line 138
    .line 139
    iput v1, v4, Landroid/view/MotionEvent$PointerProperties;->toolType:I

    .line 140
    .line 141
    move/from16 p1, v13

    .line 142
    .line 143
    iget-wide v13, v0, Lccj;->g:D

    .line 144
    .line 145
    div-double v13, v17, v13

    .line 146
    .line 147
    mul-double/2addr v13, v11

    .line 148
    invoke-static {v13, v14}, Ljava/lang/Math;->ceil(D)D

    .line 149
    .line 150
    .line 151
    move-result-wide v11

    .line 152
    double-to-int v1, v11

    .line 153
    if-ne v3, v2, :cond_4

    .line 154
    .line 155
    invoke-static {v1, v2}, Ljava/lang/Math;->max(II)I

    .line 156
    .line 157
    .line 158
    move-result v1

    .line 159
    :cond_4
    iget-wide v3, v0, Lccj;->c:J

    .line 160
    .line 161
    long-to-double v3, v3

    .line 162
    iget-wide v11, v0, Lccj;->g:D

    .line 163
    .line 164
    add-double/2addr v11, v3

    .line 165
    move-wide v13, v11

    .line 166
    move-wide v11, v3

    .line 167
    move-wide v3, v13

    .line 168
    move/from16 v14, p1

    .line 169
    .line 170
    const/4 v13, 0x0

    .line 171
    :goto_2
    move-wide/from16 v18, v3

    .line 172
    .line 173
    if-lt v14, v1, :cond_5

    .line 174
    .line 175
    iget-wide v2, v0, Lccj;->d:D

    .line 176
    .line 177
    cmpg-double v2, v18, v2

    .line 178
    .line 179
    if-gtz v2, :cond_8

    .line 180
    .line 181
    :cond_5
    iget-wide v2, v7, Lcck;->a:D

    .line 182
    .line 183
    move v4, v1

    .line 184
    move-wide/from16 v20, v2

    .line 185
    .line 186
    iget-wide v1, v8, Lcck;->a:D

    .line 187
    .line 188
    const-wide v22, 0x3fb99999a0000000L    # 0.10000000149011612

    .line 189
    .line 190
    .line 191
    .line 192
    .line 193
    mul-double v1, v1, v22

    .line 194
    .line 195
    add-double v2, v20, v1

    .line 196
    .line 197
    iput-wide v2, v7, Lcck;->a:D

    .line 198
    .line 199
    move-wide/from16 v20, v2

    .line 200
    .line 201
    iget-wide v1, v7, Lcck;->b:D

    .line 202
    .line 203
    move-wide/from16 v24, v1

    .line 204
    .line 205
    iget-wide v1, v8, Lcck;->b:D

    .line 206
    .line 207
    mul-double v1, v1, v22

    .line 208
    .line 209
    add-double v1, v24, v1

    .line 210
    .line 211
    iput-wide v1, v7, Lcck;->b:D

    .line 212
    .line 213
    move-wide/from16 v22, v1

    .line 214
    .line 215
    iget-wide v1, v6, Lcck;->a:D

    .line 216
    .line 217
    const-wide/high16 v24, 0x3fe0000000000000L    # 0.5

    .line 218
    .line 219
    mul-double v20, v20, v24

    .line 220
    .line 221
    add-double v1, v1, v20

    .line 222
    .line 223
    iput-wide v1, v6, Lcck;->a:D

    .line 224
    .line 225
    move-wide/from16 v20, v1

    .line 226
    .line 227
    iget-wide v1, v6, Lcck;->b:D

    .line 228
    .line 229
    mul-double v22, v22, v24

    .line 230
    .line 231
    add-double v1, v1, v22

    .line 232
    .line 233
    iput-wide v1, v6, Lcck;->b:D

    .line 234
    .line 235
    move-wide/from16 v22, v1

    .line 236
    .line 237
    iget-wide v1, v5, Lcck;->a:D

    .line 238
    .line 239
    add-double v1, v1, v20

    .line 240
    .line 241
    iput-wide v1, v5, Lcck;->a:D

    .line 242
    .line 243
    iget-wide v1, v5, Lcck;->b:D

    .line 244
    .line 245
    add-double v1, v1, v22

    .line 246
    .line 247
    iput-wide v1, v5, Lcck;->b:D

    .line 248
    .line 249
    iget-wide v1, v0, Lccj;->n:D

    .line 250
    .line 251
    add-double/2addr v1, v9

    .line 252
    iput-wide v1, v0, Lccj;->n:D

    .line 253
    .line 254
    move-wide/from16 v20, v1

    .line 255
    .line 256
    const-wide/16 v1, 0x0

    .line 257
    .line 258
    cmpg-double v3, v20, v1

    .line 259
    .line 260
    if-gez v3, :cond_6

    .line 261
    .line 262
    iput-wide v1, v0, Lccj;->n:D

    .line 263
    .line 264
    goto :goto_3

    .line 265
    :cond_6
    cmpl-double v1, v20, v37

    .line 266
    .line 267
    if-lez v1, :cond_7

    .line 268
    .line 269
    move-wide/from16 v1, v37

    .line 270
    .line 271
    iput-wide v1, v0, Lccj;->n:D

    .line 272
    .line 273
    :goto_3
    move-wide/from16 v20, v1

    .line 274
    .line 275
    :cond_7
    iget-boolean v3, v0, Lccj;->r:Z

    .line 276
    .line 277
    if-eqz v3, :cond_9

    .line 278
    .line 279
    const-wide v22, 0x3fb999999999999aL    # 0.1

    .line 280
    .line 281
    .line 282
    .line 283
    .line 284
    cmpg-double v3, v20, v22

    .line 285
    .line 286
    if-gez v3, :cond_9

    .line 287
    .line 288
    iget-wide v1, v0, Lccj;->d:D

    .line 289
    .line 290
    cmpl-double v1, v18, v1

    .line 291
    .line 292
    if-lez v1, :cond_9

    .line 293
    .line 294
    :cond_8
    iput-wide v11, v0, Lccj;->d:D

    .line 295
    .line 296
    move-object v4, v13

    .line 297
    return-object v4

    .line 298
    :cond_9
    move-wide/from16 v11, v18

    .line 299
    .line 300
    double-to-long v1, v11

    .line 301
    new-instance v3, Landroid/view/MotionEvent$PointerCoords;

    .line 302
    .line 303
    invoke-direct {v3}, Landroid/view/MotionEvent$PointerCoords;-><init>()V

    .line 304
    .line 305
    .line 306
    move-wide/from16 v23, v1

    .line 307
    .line 308
    const/4 v1, 0x1

    .line 309
    new-array v2, v1, [Landroid/view/MotionEvent$PointerCoords;

    .line 310
    .line 311
    aput-object v3, v2, p1

    .line 312
    .line 313
    move-object/from16 v28, v2

    .line 314
    .line 315
    iget-wide v1, v5, Lcck;->a:D

    .line 316
    .line 317
    double-to-float v1, v1

    .line 318
    iput v1, v3, Landroid/view/MotionEvent$PointerCoords;->x:F

    .line 319
    .line 320
    aget-object v1, v28, p1

    .line 321
    .line 322
    iget-wide v2, v5, Lcck;->b:D

    .line 323
    .line 324
    double-to-float v2, v2

    .line 325
    iput v2, v1, Landroid/view/MotionEvent$PointerCoords;->y:F

    .line 326
    .line 327
    aget-object v1, v28, p1

    .line 328
    .line 329
    iget-wide v2, v0, Lccj;->n:D

    .line 330
    .line 331
    double-to-float v2, v2

    .line 332
    iput v2, v1, Landroid/view/MotionEvent$PointerCoords;->pressure:F

    .line 333
    .line 334
    aget-object v1, v28, p1

    .line 335
    .line 336
    iget-wide v2, v0, Lccj;->o:D

    .line 337
    .line 338
    double-to-float v2, v2

    .line 339
    iput v2, v1, Landroid/view/MotionEvent$PointerCoords;->orientation:F

    .line 340
    .line 341
    aget-object v1, v28, p1

    .line 342
    .line 343
    iget-wide v2, v0, Lccj;->p:D

    .line 344
    .line 345
    double-to-float v2, v2

    .line 346
    const/16 v3, 0x19

    .line 347
    .line 348
    invoke-virtual {v1, v3, v2}, Landroid/view/MotionEvent$PointerCoords;->setAxisValue(IF)V

    .line 349
    .line 350
    .line 351
    aget-object v1, v28, p1

    .line 352
    .line 353
    iget-wide v2, v0, Lccj;->q:D

    .line 354
    .line 355
    double-to-float v2, v2

    .line 356
    const/16 v3, 0xe

    .line 357
    .line 358
    invoke-virtual {v1, v3, v2}, Landroid/view/MotionEvent$PointerCoords;->setAxisValue(IF)V

    .line 359
    .line 360
    .line 361
    if-nez v13, :cond_a

    .line 362
    .line 363
    iget-wide v1, v0, Lccj;->e:J

    .line 364
    .line 365
    const/16 v35, 0x0

    .line 366
    .line 367
    const/16 v36, 0x0

    .line 368
    .line 369
    const/16 v25, 0x2

    .line 370
    .line 371
    const/16 v26, 0x1

    .line 372
    .line 373
    const/16 v29, 0x0

    .line 374
    .line 375
    const/16 v30, 0x0

    .line 376
    .line 377
    const/high16 v31, 0x3f800000    # 1.0f

    .line 378
    .line 379
    const/high16 v32, 0x3f800000    # 1.0f

    .line 380
    .line 381
    const/16 v33, 0x0

    .line 382
    .line 383
    const/16 v34, 0x0

    .line 384
    .line 385
    move-wide/from16 v21, v1

    .line 386
    .line 387
    move-object/from16 v27, v15

    .line 388
    .line 389
    invoke-static/range {v21 .. v36}, Landroid/view/MotionEvent;->obtain(JJII[Landroid/view/MotionEvent$PointerProperties;[Landroid/view/MotionEvent$PointerCoords;IIFFIIII)Landroid/view/MotionEvent;

    .line 390
    .line 391
    .line 392
    move-result-object v1

    .line 393
    move/from16 v15, p1

    .line 394
    .line 395
    move-object v13, v1

    .line 396
    goto :goto_4

    .line 397
    :cond_a
    move-object/from16 v27, v15

    .line 398
    .line 399
    move-wide/from16 v1, v23

    .line 400
    .line 401
    move-object/from16 v3, v28

    .line 402
    .line 403
    move/from16 v15, p1

    .line 404
    .line 405
    invoke-virtual {v13, v1, v2, v3, v15}, Landroid/view/MotionEvent;->addBatch(J[Landroid/view/MotionEvent$PointerCoords;I)V

    .line 406
    .line 407
    .line 408
    :goto_4
    iget-wide v1, v0, Lccj;->g:D

    .line 409
    .line 410
    add-double/2addr v1, v11

    .line 411
    add-int/lit8 v14, v14, 0x1

    .line 412
    .line 413
    move-wide/from16 v37, v1

    .line 414
    .line 415
    move v1, v4

    .line 416
    move-wide/from16 v3, v37

    .line 417
    .line 418
    move/from16 p1, v15

    .line 419
    .line 420
    move-object/from16 v15, v27

    .line 421
    .line 422
    const-wide/high16 v37, 0x3ff0000000000000L    # 1.0

    .line 423
    .line 424
    goto/16 :goto_2
.end method

.method public final b(Landroid/view/MotionEvent;)V
    .locals 27

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    const-wide/16 v3, 0x0

    .line 10
    .line 11
    const-wide/16 v5, 0x0

    .line 12
    .line 13
    const/4 v7, 0x3

    .line 14
    if-ne v2, v7, :cond_0

    .line 15
    .line 16
    iget-object v1, v0, Lccj;->a:Lcci;

    .line 17
    .line 18
    invoke-virtual {v1}, Lcci;->a()V

    .line 19
    .line 20
    .line 21
    iput-wide v5, v0, Lccj;->c:J

    .line 22
    .line 23
    iput-wide v3, v0, Lccj;->d:D

    .line 24
    .line 25
    return-void

    .line 26
    :cond_0
    iget v2, v0, Lccj;->l:I

    .line 27
    .line 28
    invoke-virtual {v1, v2}, Landroid/view/MotionEvent;->findPointerIndex(I)I

    .line 29
    .line 30
    .line 31
    move-result v8

    .line 32
    const/4 v9, -0x1

    .line 33
    const/4 v10, 0x2

    .line 34
    const/4 v11, 0x1

    .line 35
    const/4 v12, 0x0

    .line 36
    if-ne v8, v9, :cond_1

    .line 37
    .line 38
    sget-object v0, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 39
    .line 40
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    new-array v3, v10, [Ljava/lang/Object;

    .line 45
    .line 46
    aput-object v2, v3, v12

    .line 47
    .line 48
    aput-object v1, v3, v11

    .line 49
    .line 50
    const-string v1, "onTouchEvent: Cannot find pointerId=%d in motionEvent=%s"

    .line 51
    .line 52
    invoke-static {v0, v1, v3}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    const-string v1, "SinglePointerPredictor"

    .line 57
    .line 58
    invoke-static {v1, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 59
    .line 60
    .line 61
    return-void

    .line 62
    :cond_1
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getDownTime()J

    .line 63
    .line 64
    .line 65
    move-result-wide v13

    .line 66
    iput-wide v13, v0, Lccj;->e:J

    .line 67
    .line 68
    new-instance v2, Lccf;

    .line 69
    .line 70
    invoke-direct {v2, v1}, Lccf;-><init>(Landroid/view/MotionEvent;)V

    .line 71
    .line 72
    .line 73
    new-instance v1, Laeho;

    .line 74
    .line 75
    invoke-direct {v1, v2, v11}, Laeho;-><init>(Lccf;I)V

    .line 76
    .line 77
    .line 78
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 79
    .line 80
    .line 81
    move-result v2

    .line 82
    if-eqz v2, :cond_6

    .line 83
    .line 84
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    check-cast v2, Ladvy;

    .line 89
    .line 90
    iget-object v9, v2, Ladvy;->b:Ljava/lang/Object;

    .line 91
    .line 92
    check-cast v9, [Landroid/view/MotionEvent$PointerCoords;

    .line 93
    .line 94
    aget-object v9, v9, v8

    .line 95
    .line 96
    iget v13, v9, Landroid/view/MotionEvent$PointerCoords;->x:F

    .line 97
    .line 98
    iget v14, v9, Landroid/view/MotionEvent$PointerCoords;->y:F

    .line 99
    .line 100
    float-to-double v14, v14

    .line 101
    iget v3, v9, Landroid/view/MotionEvent$PointerCoords;->pressure:F

    .line 102
    .line 103
    iget v4, v9, Landroid/view/MotionEvent$PointerCoords;->orientation:F

    .line 104
    .line 105
    move-wide/from16 v16, v5

    .line 106
    .line 107
    const/16 v5, 0x19

    .line 108
    .line 109
    invoke-virtual {v9, v5}, Landroid/view/MotionEvent$PointerCoords;->getAxisValue(I)F

    .line 110
    .line 111
    .line 112
    move-result v5

    .line 113
    const/16 v6, 0xe

    .line 114
    .line 115
    invoke-virtual {v9, v6}, Landroid/view/MotionEvent$PointerCoords;->getAxisValue(I)F

    .line 116
    .line 117
    .line 118
    move-result v6

    .line 119
    move/from16 v18, v8

    .line 120
    .line 121
    iget-wide v7, v2, Ladvy;->a:J

    .line 122
    .line 123
    float-to-double v9, v13

    .line 124
    iget-object v13, v0, Lccj;->b:Lcck;

    .line 125
    .line 126
    move/from16 v19, v11

    .line 127
    .line 128
    iget-wide v11, v13, Lcck;->a:D

    .line 129
    .line 130
    cmpl-double v11, v9, v11

    .line 131
    .line 132
    if-nez v11, :cond_2

    .line 133
    .line 134
    iget-wide v11, v13, Lcck;->b:D

    .line 135
    .line 136
    cmpl-double v11, v14, v11

    .line 137
    .line 138
    if-nez v11, :cond_2

    .line 139
    .line 140
    iget-wide v11, v0, Lccj;->c:J

    .line 141
    .line 142
    const-wide/16 v21, 0x14

    .line 143
    .line 144
    add-long v11, v11, v21

    .line 145
    .line 146
    cmp-long v11, v7, v11

    .line 147
    .line 148
    if-gtz v11, :cond_2

    .line 149
    .line 150
    move-object/from16 v22, v1

    .line 151
    .line 152
    move/from16 v4, v19

    .line 153
    .line 154
    goto/16 :goto_3

    .line 155
    .line 156
    :cond_2
    float-to-double v11, v3

    .line 157
    iget-object v3, v0, Lccj;->a:Lcci;

    .line 158
    .line 159
    iget v2, v3, Lcci;->j:I

    .line 160
    .line 161
    if-nez v2, :cond_3

    .line 162
    .line 163
    iget-object v2, v3, Lcci;->a:Lccg;

    .line 164
    .line 165
    iget-object v2, v2, Lccg;->a:Lccl;

    .line 166
    .line 167
    move-object/from16 v22, v1

    .line 168
    .line 169
    const/4 v1, 0x0

    .line 170
    invoke-virtual {v2, v1, v1, v9, v10}, Lccl;->d(IID)V

    .line 171
    .line 172
    .line 173
    iget-object v2, v3, Lcci;->b:Lccg;

    .line 174
    .line 175
    iget-object v2, v2, Lccg;->a:Lccl;

    .line 176
    .line 177
    invoke-virtual {v2, v1, v1, v14, v15}, Lccl;->d(IID)V

    .line 178
    .line 179
    .line 180
    iget-object v2, v3, Lcci;->c:Lccg;

    .line 181
    .line 182
    iget-object v2, v2, Lccg;->a:Lccl;

    .line 183
    .line 184
    invoke-virtual {v2, v1, v1, v11, v12}, Lccl;->d(IID)V

    .line 185
    .line 186
    .line 187
    move v2, v1

    .line 188
    goto :goto_1

    .line 189
    :cond_3
    move-object/from16 v22, v1

    .line 190
    .line 191
    const/4 v1, 0x0

    .line 192
    iget-object v2, v3, Lcci;->k:Lccl;

    .line 193
    .line 194
    invoke-virtual {v2, v1, v1, v9, v10}, Lccl;->d(IID)V

    .line 195
    .line 196
    .line 197
    iget-object v1, v3, Lcci;->a:Lccg;

    .line 198
    .line 199
    invoke-virtual {v1}, Lccg;->a()V

    .line 200
    .line 201
    .line 202
    invoke-virtual {v1, v2}, Lccg;->c(Lccl;)V

    .line 203
    .line 204
    .line 205
    iget-object v1, v3, Lcci;->l:Lccl;

    .line 206
    .line 207
    const/4 v2, 0x0

    .line 208
    invoke-virtual {v1, v2, v2, v14, v15}, Lccl;->d(IID)V

    .line 209
    .line 210
    .line 211
    iget-object v2, v3, Lcci;->b:Lccg;

    .line 212
    .line 213
    invoke-virtual {v2}, Lccg;->a()V

    .line 214
    .line 215
    .line 216
    invoke-virtual {v2, v1}, Lccg;->c(Lccl;)V

    .line 217
    .line 218
    .line 219
    iget-object v1, v3, Lcci;->m:Lccl;

    .line 220
    .line 221
    const/4 v2, 0x0

    .line 222
    invoke-virtual {v1, v2, v2, v11, v12}, Lccl;->d(IID)V

    .line 223
    .line 224
    .line 225
    iget-object v11, v3, Lcci;->c:Lccg;

    .line 226
    .line 227
    invoke-virtual {v11}, Lccg;->a()V

    .line 228
    .line 229
    .line 230
    invoke-virtual {v11, v1}, Lccg;->c(Lccl;)V

    .line 231
    .line 232
    .line 233
    :goto_1
    iget v1, v3, Lcci;->j:I

    .line 234
    .line 235
    add-int/lit8 v1, v1, 0x1

    .line 236
    .line 237
    iput v1, v3, Lcci;->j:I

    .line 238
    .line 239
    iget-object v1, v3, Lcci;->d:Lcck;

    .line 240
    .line 241
    iget-object v11, v3, Lcci;->a:Lccg;

    .line 242
    .line 243
    iget-object v12, v11, Lccg;->a:Lccl;

    .line 244
    .line 245
    move-wide/from16 v23, v7

    .line 246
    .line 247
    invoke-virtual {v12, v2, v2}, Lccl;->a(II)D

    .line 248
    .line 249
    .line 250
    move-result-wide v7

    .line 251
    iput-wide v7, v1, Lcck;->a:D

    .line 252
    .line 253
    iget-object v7, v3, Lcci;->b:Lccg;

    .line 254
    .line 255
    iget-object v8, v7, Lccg;->a:Lccl;

    .line 256
    .line 257
    move v12, v5

    .line 258
    move/from16 v20, v6

    .line 259
    .line 260
    invoke-virtual {v8, v2, v2}, Lccl;->a(II)D

    .line 261
    .line 262
    .line 263
    move-result-wide v5

    .line 264
    iput-wide v5, v1, Lcck;->b:D

    .line 265
    .line 266
    iget-object v1, v3, Lcci;->e:Lcck;

    .line 267
    .line 268
    iget-object v5, v11, Lccg;->a:Lccl;

    .line 269
    .line 270
    move v8, v4

    .line 271
    move/from16 v6, v19

    .line 272
    .line 273
    invoke-virtual {v5, v6, v2}, Lccl;->a(II)D

    .line 274
    .line 275
    .line 276
    move-result-wide v4

    .line 277
    iput-wide v4, v1, Lcck;->a:D

    .line 278
    .line 279
    iget-object v4, v7, Lccg;->a:Lccl;

    .line 280
    .line 281
    invoke-virtual {v4, v6, v2}, Lccl;->a(II)D

    .line 282
    .line 283
    .line 284
    move-result-wide v4

    .line 285
    iput-wide v4, v1, Lcck;->b:D

    .line 286
    .line 287
    iget-object v1, v3, Lcci;->f:Lcck;

    .line 288
    .line 289
    iget-object v4, v11, Lccg;->a:Lccl;

    .line 290
    .line 291
    move-wide/from16 v25, v14

    .line 292
    .line 293
    const/4 v5, 0x2

    .line 294
    invoke-virtual {v4, v5, v2}, Lccl;->a(II)D

    .line 295
    .line 296
    .line 297
    move-result-wide v14

    .line 298
    iput-wide v14, v1, Lcck;->a:D

    .line 299
    .line 300
    iget-object v4, v7, Lccg;->a:Lccl;

    .line 301
    .line 302
    invoke-virtual {v4, v5, v2}, Lccl;->a(II)D

    .line 303
    .line 304
    .line 305
    move-result-wide v14

    .line 306
    iput-wide v14, v1, Lcck;->b:D

    .line 307
    .line 308
    iget-object v1, v3, Lcci;->g:Lcck;

    .line 309
    .line 310
    iget-object v4, v11, Lccg;->a:Lccl;

    .line 311
    .line 312
    const/4 v6, 0x3

    .line 313
    invoke-virtual {v4, v6, v2}, Lccl;->a(II)D

    .line 314
    .line 315
    .line 316
    move-result-wide v14

    .line 317
    iput-wide v14, v1, Lcck;->a:D

    .line 318
    .line 319
    iget-object v4, v7, Lccg;->a:Lccl;

    .line 320
    .line 321
    invoke-virtual {v4, v6, v2}, Lccl;->a(II)D

    .line 322
    .line 323
    .line 324
    move-result-wide v14

    .line 325
    iput-wide v14, v1, Lcck;->b:D

    .line 326
    .line 327
    iget-object v1, v3, Lcci;->c:Lccg;

    .line 328
    .line 329
    iget-object v4, v1, Lccg;->a:Lccl;

    .line 330
    .line 331
    invoke-virtual {v4, v2, v2}, Lccl;->a(II)D

    .line 332
    .line 333
    .line 334
    move-result-wide v14

    .line 335
    iput-wide v14, v3, Lcci;->h:D

    .line 336
    .line 337
    iget-object v1, v1, Lccg;->a:Lccl;

    .line 338
    .line 339
    const/4 v4, 0x1

    .line 340
    invoke-virtual {v1, v4, v2}, Lccl;->a(II)D

    .line 341
    .line 342
    .line 343
    move-result-wide v14

    .line 344
    iput-wide v14, v3, Lcci;->i:D

    .line 345
    .line 346
    iput-wide v9, v13, Lcck;->a:D

    .line 347
    .line 348
    move-wide/from16 v9, v25

    .line 349
    .line 350
    iput-wide v9, v13, Lcck;->b:D

    .line 351
    .line 352
    float-to-double v7, v8

    .line 353
    iput-wide v7, v0, Lccj;->o:D

    .line 354
    .line 355
    float-to-double v7, v12

    .line 356
    iput-wide v7, v0, Lccj;->p:D

    .line 357
    .line 358
    move/from16 v1, v20

    .line 359
    .line 360
    float-to-double v7, v1

    .line 361
    iput-wide v7, v0, Lccj;->q:D

    .line 362
    .line 363
    iget-object v1, v0, Lccj;->f:Ljava/util/List;

    .line 364
    .line 365
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 366
    .line 367
    .line 368
    move-result v3

    .line 369
    const/16 v7, 0x14

    .line 370
    .line 371
    if-ge v3, v7, :cond_5

    .line 372
    .line 373
    iget-wide v7, v0, Lccj;->c:J

    .line 374
    .line 375
    cmp-long v3, v7, v16

    .line 376
    .line 377
    if-lez v3, :cond_5

    .line 378
    .line 379
    sub-long v7, v23, v7

    .line 380
    .line 381
    long-to-double v7, v7

    .line 382
    invoke-static {v7, v8}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 383
    .line 384
    .line 385
    move-result-object v3

    .line 386
    invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 387
    .line 388
    .line 389
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 390
    .line 391
    .line 392
    move-result-object v3

    .line 393
    const-wide/16 v7, 0x0

    .line 394
    .line 395
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 396
    .line 397
    .line 398
    move-result v9

    .line 399
    if-eqz v9, :cond_4

    .line 400
    .line 401
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 402
    .line 403
    .line 404
    move-result-object v9

    .line 405
    check-cast v9, Ljava/lang/Double;

    .line 406
    .line 407
    invoke-virtual {v9}, Ljava/lang/Double;->doubleValue()D

    .line 408
    .line 409
    .line 410
    move-result-wide v9

    .line 411
    add-double/2addr v7, v9

    .line 412
    goto :goto_2

    .line 413
    :cond_4
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 414
    .line 415
    .line 416
    move-result v1

    .line 417
    int-to-double v9, v1

    .line 418
    div-double/2addr v7, v9

    .line 419
    iput-wide v7, v0, Lccj;->g:D

    .line 420
    .line 421
    :cond_5
    move-wide/from16 v7, v23

    .line 422
    .line 423
    iput-wide v7, v0, Lccj;->c:J

    .line 424
    .line 425
    :goto_3
    move v11, v4

    .line 426
    move-wide/from16 v5, v16

    .line 427
    .line 428
    move/from16 v8, v18

    .line 429
    .line 430
    move-object/from16 v1, v22

    .line 431
    .line 432
    goto/16 :goto_0

    .line 433
    .line 434
    :cond_6
    return-void
.end method
