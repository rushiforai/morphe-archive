.class public final Lpzi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/Iterator;


# instance fields
.field final synthetic a:Ljava/util/List;

.field private b:I


# direct methods
.method public constructor <init>(Ljava/util/List;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lpzi;->a:Ljava/util/List;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method private static final a(Landroid/graphics/RectF;)[F
    .locals 9

    .line 1
    iget v0, p0, Landroid/graphics/RectF;->left:F

    .line 2
    .line 3
    iget v1, p0, Landroid/graphics/RectF;->bottom:F

    .line 4
    .line 5
    iget v2, p0, Landroid/graphics/RectF;->left:F

    .line 6
    .line 7
    iget v3, p0, Landroid/graphics/RectF;->top:F

    .line 8
    .line 9
    iget v4, p0, Landroid/graphics/RectF;->right:F

    .line 10
    .line 11
    iget v5, p0, Landroid/graphics/RectF;->top:F

    .line 12
    .line 13
    iget v6, p0, Landroid/graphics/RectF;->right:F

    .line 14
    .line 15
    iget p0, p0, Landroid/graphics/RectF;->bottom:F

    .line 16
    .line 17
    const/16 v7, 0x8

    .line 18
    .line 19
    new-array v7, v7, [F

    .line 20
    .line 21
    const/4 v8, 0x0

    .line 22
    aput v0, v7, v8

    .line 23
    .line 24
    const/4 v0, 0x1

    .line 25
    aput v1, v7, v0

    .line 26
    .line 27
    const/4 v0, 0x2

    .line 28
    aput v2, v7, v0

    .line 29
    .line 30
    const/4 v0, 0x3

    .line 31
    aput v3, v7, v0

    .line 32
    .line 33
    const/4 v0, 0x4

    .line 34
    aput v4, v7, v0

    .line 35
    .line 36
    const/4 v0, 0x5

    .line 37
    aput v5, v7, v0

    .line 38
    .line 39
    const/4 v0, 0x6

    .line 40
    aput v6, v7, v0

    .line 41
    .line 42
    const/4 v0, 0x7

    .line 43
    aput p0, v7, v0

    .line 44
    .line 45
    return-object v7
.end method

.method private static final b([FLandroid/graphics/RectF;)V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    aget v0, p0, v0

    .line 3
    .line 4
    const/4 v1, 0x3

    .line 5
    aget v1, p0, v1

    .line 6
    .line 7
    const/4 v2, 0x4

    .line 8
    aget v2, p0, v2

    .line 9
    .line 10
    const/4 v3, 0x7

    .line 11
    aget p0, p0, v3

    .line 12
    .line 13
    invoke-virtual {p1, v0, v1, v2, p0}, Landroid/graphics/RectF;->set(FFFF)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method private static final c(Lpzh;Lpzh;FFFFFFFF)Z
    .locals 5

    .line 1
    iget v0, p0, Lpzh;->h:I

    .line 2
    .line 3
    iget v1, p1, Lpzh;->h:I

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-ne v0, v1, :cond_0

    .line 7
    .line 8
    iget v0, p0, Lpzh;->g:I

    .line 9
    .line 10
    iget v1, p1, Lpzh;->g:I

    .line 11
    .line 12
    if-ne v0, v1, :cond_0

    .line 13
    .line 14
    iget p0, p0, Lpzh;->i:I

    .line 15
    .line 16
    iget p0, p1, Lpzh;->i:I

    .line 17
    .line 18
    sub-float/2addr p7, p3

    .line 19
    invoke-static {p7}, Ljava/lang/Math;->abs(F)F

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    invoke-static {p5, p9}, Ljava/lang/Math;->max(FF)F

    .line 24
    .line 25
    .line 26
    move-result p1

    .line 27
    float-to-double v0, p1

    .line 28
    float-to-double p0, p0

    .line 29
    const-wide v3, 0x3fc999999999999aL    # 0.2

    .line 30
    .line 31
    .line 32
    .line 33
    .line 34
    mul-double/2addr v0, v3

    .line 35
    cmpg-double p0, p0, v0

    .line 36
    .line 37
    if-gez p0, :cond_0

    .line 38
    .line 39
    add-float p0, p6, p8

    .line 40
    .line 41
    add-float p1, p2, p4

    .line 42
    .line 43
    invoke-static {p2, p6}, Ljava/lang/Math;->min(FF)F

    .line 44
    .line 45
    .line 46
    move-result p2

    .line 47
    invoke-static {p1, p0}, Ljava/lang/Math;->max(FF)F

    .line 48
    .line 49
    .line 50
    move-result p0

    .line 51
    sub-float/2addr p0, p2

    .line 52
    add-float/2addr p4, p8

    .line 53
    div-float/2addr p4, p0

    .line 54
    float-to-double p0, p4

    .line 55
    const-wide/high16 p2, 0x3fe8000000000000L    # 0.75

    .line 56
    .line 57
    cmpl-double p0, p0, p2

    .line 58
    .line 59
    if-ltz p0, :cond_0

    .line 60
    .line 61
    const/4 v2, 0x1

    .line 62
    :cond_0
    return v2
.end method


# virtual methods
.method public final hasNext()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lpzi;->a:Ljava/util/List;

    .line 2
    .line 3
    check-cast v0, Lxed;

    .line 4
    .line 5
    iget v0, v0, Lxed;->d:I

    .line 6
    .line 7
    iget p0, p0, Lpzi;->b:I

    .line 8
    .line 9
    if-ge p0, v0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public final synthetic next()Ljava/lang/Object;
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lpzi;->a:Ljava/util/List;

    .line 4
    .line 5
    iget v2, v0, Lpzi;->b:I

    .line 6
    .line 7
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    check-cast v2, Lpzh;

    .line 12
    .line 13
    move-object v3, v1

    .line 14
    check-cast v3, Lxed;

    .line 15
    .line 16
    iget v12, v3, Lxed;->d:I

    .line 17
    .line 18
    iget v3, v0, Lpzi;->b:I

    .line 19
    .line 20
    const/4 v13, 0x1

    .line 21
    add-int/2addr v3, v13

    .line 22
    if-gt v12, v13, :cond_0

    .line 23
    .line 24
    iput v3, v0, Lpzi;->b:I

    .line 25
    .line 26
    iget-object v0, v2, Lpzh;->d:Landroid/graphics/Rect;

    .line 27
    .line 28
    iget v1, v2, Lpzh;->e:F

    .line 29
    .line 30
    iget v2, v2, Lpzh;->i:I

    .line 31
    .line 32
    new-instance v2, Laekn;

    .line 33
    .line 34
    invoke-direct {v2, v0, v1}, Laekn;-><init>(Landroid/graphics/Rect;F)V

    .line 35
    .line 36
    .line 37
    return-object v2

    .line 38
    :cond_0
    iget v14, v2, Lpzh;->e:F

    .line 39
    .line 40
    invoke-static {v14}, Lpzt;->a(F)F

    .line 41
    .line 42
    .line 43
    move-result v15

    .line 44
    const/4 v4, 0x0

    .line 45
    invoke-static {v15, v4}, Lpzt;->b(FF)Z

    .line 46
    .line 47
    .line 48
    move-result v4

    .line 49
    if-nez v4, :cond_3

    .line 50
    .line 51
    iget-object v4, v2, Lpzh;->d:Landroid/graphics/Rect;

    .line 52
    .line 53
    new-instance v5, Landroid/graphics/RectF;

    .line 54
    .line 55
    invoke-direct {v5, v4}, Landroid/graphics/RectF;-><init>(Landroid/graphics/Rect;)V

    .line 56
    .line 57
    .line 58
    new-instance v4, Landroid/graphics/Matrix;

    .line 59
    .line 60
    invoke-direct {v4}, Landroid/graphics/Matrix;-><init>()V

    .line 61
    .line 62
    .line 63
    invoke-static {v5}, Lpzi;->a(Landroid/graphics/RectF;)[F

    .line 64
    .line 65
    .line 66
    move-result-object v6

    .line 67
    invoke-virtual {v5}, Landroid/graphics/RectF;->centerX()F

    .line 68
    .line 69
    .line 70
    move-result v7

    .line 71
    invoke-virtual {v5}, Landroid/graphics/RectF;->centerY()F

    .line 72
    .line 73
    .line 74
    move-result v8

    .line 75
    invoke-virtual {v4, v15, v7, v8}, Landroid/graphics/Matrix;->setRotate(FFF)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {v4, v6}, Landroid/graphics/Matrix;->mapPoints([F)V

    .line 79
    .line 80
    .line 81
    new-instance v7, Landroid/graphics/Matrix;

    .line 82
    .line 83
    invoke-direct {v7}, Landroid/graphics/Matrix;-><init>()V

    .line 84
    .line 85
    .line 86
    new-instance v8, Landroid/graphics/Matrix;

    .line 87
    .line 88
    invoke-direct {v8}, Landroid/graphics/Matrix;-><init>()V

    .line 89
    .line 90
    .line 91
    invoke-virtual {v7, v15}, Landroid/graphics/Matrix;->setRotate(F)V

    .line 92
    .line 93
    .line 94
    const/16 v16, 0x0

    .line 95
    .line 96
    aget v9, v6, v16

    .line 97
    .line 98
    aget v10, v6, v13

    .line 99
    .line 100
    invoke-virtual {v7, v9, v10}, Landroid/graphics/Matrix;->postTranslate(FF)Z

    .line 101
    .line 102
    .line 103
    invoke-virtual {v7, v8}, Landroid/graphics/Matrix;->invert(Landroid/graphics/Matrix;)Z

    .line 104
    .line 105
    .line 106
    invoke-virtual {v8, v6}, Landroid/graphics/Matrix;->mapPoints([F)V

    .line 107
    .line 108
    .line 109
    new-instance v9, Landroid/graphics/RectF;

    .line 110
    .line 111
    invoke-direct {v9}, Landroid/graphics/RectF;-><init>()V

    .line 112
    .line 113
    .line 114
    invoke-static {v6, v9}, Lpzi;->b([FLandroid/graphics/RectF;)V

    .line 115
    .line 116
    .line 117
    :goto_0
    if-ge v3, v12, :cond_1

    .line 118
    .line 119
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    move-result-object v6

    .line 123
    check-cast v6, Lpzh;

    .line 124
    .line 125
    iget v10, v6, Lpzh;->e:F

    .line 126
    .line 127
    invoke-static {v10}, Lpzt;->a(F)F

    .line 128
    .line 129
    .line 130
    move-result v10

    .line 131
    sub-float/2addr v10, v15

    .line 132
    invoke-static {v10}, Ljava/lang/Math;->abs(F)F

    .line 133
    .line 134
    .line 135
    move-result v10

    .line 136
    float-to-double v10, v10

    .line 137
    const-wide/high16 v17, 0x4010000000000000L    # 4.0

    .line 138
    .line 139
    cmpl-double v10, v10, v17

    .line 140
    .line 141
    if-gtz v10, :cond_1

    .line 142
    .line 143
    iget-object v10, v6, Lpzh;->d:Landroid/graphics/Rect;

    .line 144
    .line 145
    new-instance v11, Landroid/graphics/RectF;

    .line 146
    .line 147
    invoke-direct {v11, v10}, Landroid/graphics/RectF;-><init>(Landroid/graphics/Rect;)V

    .line 148
    .line 149
    .line 150
    invoke-static {v11}, Lpzi;->a(Landroid/graphics/RectF;)[F

    .line 151
    .line 152
    .line 153
    move-result-object v10

    .line 154
    move/from16 v17, v13

    .line 155
    .line 156
    invoke-virtual {v11}, Landroid/graphics/RectF;->centerX()F

    .line 157
    .line 158
    .line 159
    move-result v13

    .line 160
    move-object/from16 v18, v2

    .line 161
    .line 162
    invoke-virtual {v11}, Landroid/graphics/RectF;->centerY()F

    .line 163
    .line 164
    .line 165
    move-result v2

    .line 166
    invoke-virtual {v4, v15, v13, v2}, Landroid/graphics/Matrix;->setRotate(FFF)V

    .line 167
    .line 168
    .line 169
    invoke-virtual {v4, v10}, Landroid/graphics/Matrix;->mapPoints([F)V

    .line 170
    .line 171
    .line 172
    invoke-virtual {v8, v10}, Landroid/graphics/Matrix;->mapPoints([F)V

    .line 173
    .line 174
    .line 175
    invoke-static {v10, v11}, Lpzi;->b([FLandroid/graphics/RectF;)V

    .line 176
    .line 177
    .line 178
    move-object v2, v4

    .line 179
    iget v4, v9, Landroid/graphics/RectF;->left:F

    .line 180
    .line 181
    move-object v10, v5

    .line 182
    iget v5, v9, Landroid/graphics/RectF;->top:F

    .line 183
    .line 184
    move v13, v3

    .line 185
    move-object v3, v6

    .line 186
    invoke-virtual {v9}, Landroid/graphics/RectF;->width()F

    .line 187
    .line 188
    .line 189
    move-result v6

    .line 190
    move-object/from16 v19, v7

    .line 191
    .line 192
    invoke-virtual {v9}, Landroid/graphics/RectF;->height()F

    .line 193
    .line 194
    .line 195
    move-result v7

    .line 196
    move-object/from16 v20, v8

    .line 197
    .line 198
    iget v8, v11, Landroid/graphics/RectF;->left:F

    .line 199
    .line 200
    move-object/from16 v21, v9

    .line 201
    .line 202
    iget v9, v11, Landroid/graphics/RectF;->top:F

    .line 203
    .line 204
    move-object/from16 v22, v10

    .line 205
    .line 206
    invoke-virtual {v11}, Landroid/graphics/RectF;->width()F

    .line 207
    .line 208
    .line 209
    move-result v10

    .line 210
    move-object/from16 v23, v11

    .line 211
    .line 212
    invoke-virtual/range {v23 .. v23}, Landroid/graphics/RectF;->height()F

    .line 213
    .line 214
    .line 215
    move-result v11

    .line 216
    move-object/from16 v0, v18

    .line 217
    .line 218
    move-object/from16 v18, v1

    .line 219
    .line 220
    move-object v1, v2

    .line 221
    move-object v2, v0

    .line 222
    move-object/from16 v0, v19

    .line 223
    .line 224
    move/from16 v19, v12

    .line 225
    .line 226
    move-object v12, v0

    .line 227
    move-object/from16 v0, v22

    .line 228
    .line 229
    move/from16 v22, v13

    .line 230
    .line 231
    move-object v13, v0

    .line 232
    move-object/from16 v0, v21

    .line 233
    .line 234
    move/from16 v21, v14

    .line 235
    .line 236
    move-object v14, v0

    .line 237
    move-object/from16 v0, v23

    .line 238
    .line 239
    invoke-static/range {v2 .. v11}, Lpzi;->c(Lpzh;Lpzh;FFFFFFFF)Z

    .line 240
    .line 241
    .line 242
    move-result v3

    .line 243
    if-eqz v3, :cond_2

    .line 244
    .line 245
    invoke-virtual {v14, v0}, Landroid/graphics/RectF;->union(Landroid/graphics/RectF;)V

    .line 246
    .line 247
    .line 248
    add-int/lit8 v3, v22, 0x1

    .line 249
    .line 250
    move-object v4, v1

    .line 251
    move-object v7, v12

    .line 252
    move-object v5, v13

    .line 253
    move-object v9, v14

    .line 254
    move/from16 v13, v17

    .line 255
    .line 256
    move-object/from16 v1, v18

    .line 257
    .line 258
    move/from16 v12, v19

    .line 259
    .line 260
    move-object/from16 v8, v20

    .line 261
    .line 262
    move/from16 v14, v21

    .line 263
    .line 264
    goto/16 :goto_0

    .line 265
    .line 266
    :cond_1
    move/from16 v22, v3

    .line 267
    .line 268
    move-object v1, v4

    .line 269
    move-object v12, v7

    .line 270
    move/from16 v17, v13

    .line 271
    .line 272
    move/from16 v21, v14

    .line 273
    .line 274
    move-object v13, v5

    .line 275
    move-object v14, v9

    .line 276
    :cond_2
    invoke-static {v14}, Lpzi;->a(Landroid/graphics/RectF;)[F

    .line 277
    .line 278
    .line 279
    move-result-object v0

    .line 280
    invoke-virtual {v12, v0}, Landroid/graphics/Matrix;->mapPoints([F)V

    .line 281
    .line 282
    .line 283
    aget v3, v0, v16

    .line 284
    .line 285
    aget v4, v0, v17

    .line 286
    .line 287
    const/4 v5, 0x4

    .line 288
    aget v5, v0, v5

    .line 289
    .line 290
    const/4 v6, 0x5

    .line 291
    aget v6, v0, v6

    .line 292
    .line 293
    sub-float/2addr v5, v3

    .line 294
    const/high16 v7, 0x40000000    # 2.0f

    .line 295
    .line 296
    div-float/2addr v5, v7

    .line 297
    add-float/2addr v5, v3

    .line 298
    sub-float/2addr v6, v4

    .line 299
    div-float/2addr v6, v7

    .line 300
    add-float/2addr v6, v4

    .line 301
    neg-float v3, v15

    .line 302
    invoke-virtual {v1, v3, v5, v6}, Landroid/graphics/Matrix;->setRotate(FFF)V

    .line 303
    .line 304
    .line 305
    invoke-virtual {v1, v0}, Landroid/graphics/Matrix;->mapPoints([F)V

    .line 306
    .line 307
    .line 308
    invoke-static {v0, v13}, Lpzi;->b([FLandroid/graphics/RectF;)V

    .line 309
    .line 310
    .line 311
    move-object/from16 v0, p0

    .line 312
    .line 313
    move/from16 v3, v22

    .line 314
    .line 315
    iput v3, v0, Lpzi;->b:I

    .line 316
    .line 317
    new-instance v0, Landroid/graphics/Rect;

    .line 318
    .line 319
    iget v1, v13, Landroid/graphics/RectF;->left:F

    .line 320
    .line 321
    float-to-double v3, v1

    .line 322
    invoke-static {v3, v4}, Ljava/lang/Math;->rint(D)D

    .line 323
    .line 324
    .line 325
    move-result-wide v3

    .line 326
    double-to-int v1, v3

    .line 327
    iget v3, v13, Landroid/graphics/RectF;->top:F

    .line 328
    .line 329
    float-to-double v3, v3

    .line 330
    invoke-static {v3, v4}, Ljava/lang/Math;->rint(D)D

    .line 331
    .line 332
    .line 333
    move-result-wide v3

    .line 334
    double-to-int v3, v3

    .line 335
    iget v4, v13, Landroid/graphics/RectF;->right:F

    .line 336
    .line 337
    float-to-double v4, v4

    .line 338
    invoke-static {v4, v5}, Ljava/lang/Math;->rint(D)D

    .line 339
    .line 340
    .line 341
    move-result-wide v4

    .line 342
    double-to-int v4, v4

    .line 343
    iget v5, v13, Landroid/graphics/RectF;->bottom:F

    .line 344
    .line 345
    float-to-double v5, v5

    .line 346
    invoke-static {v5, v6}, Ljava/lang/Math;->rint(D)D

    .line 347
    .line 348
    .line 349
    move-result-wide v5

    .line 350
    double-to-int v5, v5

    .line 351
    invoke-direct {v0, v1, v3, v4, v5}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 352
    .line 353
    .line 354
    iget v1, v2, Lpzh;->i:I

    .line 355
    .line 356
    new-instance v2, Laekn;

    .line 357
    .line 358
    move/from16 v1, v21

    .line 359
    .line 360
    invoke-direct {v2, v0, v1}, Laekn;-><init>(Landroid/graphics/Rect;F)V

    .line 361
    .line 362
    .line 363
    goto :goto_2

    .line 364
    :cond_3
    move-object/from16 v18, v1

    .line 365
    .line 366
    move/from16 v19, v12

    .line 367
    .line 368
    move v1, v14

    .line 369
    iget-object v4, v2, Lpzh;->d:Landroid/graphics/Rect;

    .line 370
    .line 371
    new-instance v12, Landroid/graphics/Rect;

    .line 372
    .line 373
    invoke-direct {v12, v4}, Landroid/graphics/Rect;-><init>(Landroid/graphics/Rect;)V

    .line 374
    .line 375
    .line 376
    move v13, v3

    .line 377
    move/from16 v14, v19

    .line 378
    .line 379
    :goto_1
    if-ge v13, v14, :cond_4

    .line 380
    .line 381
    move-object/from16 v15, v18

    .line 382
    .line 383
    invoke-interface {v15, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 384
    .line 385
    .line 386
    move-result-object v3

    .line 387
    check-cast v3, Lpzh;

    .line 388
    .line 389
    iget-object v4, v3, Lpzh;->d:Landroid/graphics/Rect;

    .line 390
    .line 391
    iget v5, v12, Landroid/graphics/Rect;->left:I

    .line 392
    .line 393
    int-to-float v5, v5

    .line 394
    iget v6, v12, Landroid/graphics/Rect;->top:I

    .line 395
    .line 396
    int-to-float v6, v6

    .line 397
    invoke-virtual {v12}, Landroid/graphics/Rect;->width()I

    .line 398
    .line 399
    .line 400
    move-result v7

    .line 401
    int-to-float v7, v7

    .line 402
    invoke-virtual {v12}, Landroid/graphics/Rect;->height()I

    .line 403
    .line 404
    .line 405
    move-result v8

    .line 406
    int-to-float v8, v8

    .line 407
    iget v9, v4, Landroid/graphics/Rect;->left:I

    .line 408
    .line 409
    int-to-float v9, v9

    .line 410
    iget v10, v4, Landroid/graphics/Rect;->top:I

    .line 411
    .line 412
    int-to-float v10, v10

    .line 413
    invoke-virtual {v4}, Landroid/graphics/Rect;->width()I

    .line 414
    .line 415
    .line 416
    move-result v11

    .line 417
    int-to-float v11, v11

    .line 418
    move-object/from16 v18, v2

    .line 419
    .line 420
    invoke-virtual {v4}, Landroid/graphics/Rect;->height()I

    .line 421
    .line 422
    .line 423
    move-result v2

    .line 424
    int-to-float v2, v2

    .line 425
    move/from16 v19, v14

    .line 426
    .line 427
    move-object v14, v4

    .line 428
    move v4, v5

    .line 429
    move v5, v6

    .line 430
    move v6, v7

    .line 431
    move v7, v8

    .line 432
    move v8, v9

    .line 433
    move v9, v10

    .line 434
    move v10, v11

    .line 435
    move v11, v2

    .line 436
    move-object/from16 v2, v18

    .line 437
    .line 438
    invoke-static/range {v2 .. v11}, Lpzi;->c(Lpzh;Lpzh;FFFFFFFF)Z

    .line 439
    .line 440
    .line 441
    move-result v3

    .line 442
    if-eqz v3, :cond_4

    .line 443
    .line 444
    invoke-virtual {v12, v14}, Landroid/graphics/Rect;->union(Landroid/graphics/Rect;)V

    .line 445
    .line 446
    .line 447
    add-int/lit8 v13, v13, 0x1

    .line 448
    .line 449
    move-object/from16 v18, v15

    .line 450
    .line 451
    move/from16 v14, v19

    .line 452
    .line 453
    goto :goto_1

    .line 454
    :cond_4
    iput v13, v0, Lpzi;->b:I

    .line 455
    .line 456
    iget v0, v2, Lpzh;->i:I

    .line 457
    .line 458
    new-instance v2, Laekn;

    .line 459
    .line 460
    invoke-direct {v2, v12, v1}, Laekn;-><init>(Landroid/graphics/Rect;F)V

    .line 461
    .line 462
    .line 463
    :goto_2
    return-object v2
.end method

.method public final remove()V
    .locals 0

    .line 1
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/UnsupportedOperationException;-><init>()V

    .line 4
    .line 5
    .line 6
    throw p0
.end method
