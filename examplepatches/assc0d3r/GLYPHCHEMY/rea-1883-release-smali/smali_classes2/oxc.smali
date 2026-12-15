.class public final Loxc;
.super Landroid/graphics/drawable/Drawable;
.source "PG"


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Landroid/graphics/Paint;

.field private final c:F

.field private final d:I

.field private e:Loxb;

.field private f:F

.field private final g:Landroid/graphics/Path;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/gradientanimation/TaperedGradientStrokeDrawable"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Loxc;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>([I[FI)V
    .locals 9

    .line 1
    invoke-direct {p0}, Landroid/graphics/drawable/Drawable;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/graphics/Paint;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/graphics/Paint;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Loxc;->b:Landroid/graphics/Paint;

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    iput v1, p0, Loxc;->f:F

    .line 13
    .line 14
    new-instance v1, Landroid/graphics/Path;

    .line 15
    .line 16
    invoke-direct {v1}, Landroid/graphics/Path;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object v1, p0, Loxc;->g:Landroid/graphics/Path;

    .line 20
    .line 21
    const/high16 v1, -0x3dcc0000    # -45.0f

    .line 22
    .line 23
    iput v1, p0, Loxc;->c:F

    .line 24
    .line 25
    iput p3, p0, Loxc;->d:I

    .line 26
    .line 27
    sget-object p0, Landroid/graphics/Paint$Style;->FILL:Landroid/graphics/Paint$Style;

    .line 28
    .line 29
    invoke-virtual {v0, p0}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 30
    .line 31
    .line 32
    new-instance v1, Landroid/graphics/LinearGradient;

    .line 33
    .line 34
    const/4 v5, 0x0

    .line 35
    sget-object v8, Landroid/graphics/Shader$TileMode;->CLAMP:Landroid/graphics/Shader$TileMode;

    .line 36
    .line 37
    const/4 v2, 0x0

    .line 38
    const/4 v3, 0x0

    .line 39
    const/high16 v4, 0x3f800000    # 1.0f

    .line 40
    .line 41
    move-object v6, p1

    .line 42
    move-object v7, p2

    .line 43
    invoke-direct/range {v1 .. v8}, Landroid/graphics/LinearGradient;-><init>(FFFF[I[FLandroid/graphics/Shader$TileMode;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0, v1}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 47
    .line 48
    .line 49
    return-void
.end method


# virtual methods
.method public final a(F)V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    cmpg-float v0, p1, v0

    .line 3
    .line 4
    if-ltz v0, :cond_0

    .line 5
    .line 6
    const/high16 v0, 0x3f800000    # 1.0f

    .line 7
    .line 8
    cmpl-float v0, p1, v0

    .line 9
    .line 10
    if-gtz v0, :cond_0

    .line 11
    .line 12
    iget v0, p0, Loxc;->f:F

    .line 13
    .line 14
    cmpl-float v0, v0, p1

    .line 15
    .line 16
    if-eqz v0, :cond_1

    .line 17
    .line 18
    iput p1, p0, Loxc;->f:F

    .line 19
    .line 20
    iget-object p1, p0, Loxc;->g:Landroid/graphics/Path;

    .line 21
    .line 22
    invoke-virtual {p1}, Landroid/graphics/Path;->reset()V

    .line 23
    .line 24
    .line 25
    invoke-virtual {p0}, Loxc;->invalidateSelf()V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    sget-object p0, Loxc;->a:Lxhg;

    .line 30
    .line 31
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Lxhd;

    .line 36
    .line 37
    const/16 v0, 0x48

    .line 38
    .line 39
    const-string v1, "TaperedGradientStrokeDrawable.java"

    .line 40
    .line 41
    const-string v2, "com/google/android/libraries/inputmethod/gradientanimation/TaperedGradientStrokeDrawable"

    .line 42
    .line 43
    const-string v3, "setGradientAnimatedValue"

    .line 44
    .line 45
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    check-cast p0, Lxhd;

    .line 50
    .line 51
    invoke-static {p1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    const-string v0, "Invalid animated value %f"

    .line 56
    .line 57
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    :cond_1
    :goto_0
    return-void
.end method

.method public final draw(Landroid/graphics/Canvas;)V
    .locals 26

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Loxc;->b:Landroid/graphics/Paint;

    .line 4
    .line 5
    invoke-virtual {v1}, Landroid/graphics/Paint;->getAlpha()I

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    if-lez v2, :cond_13

    .line 10
    .line 11
    invoke-virtual {v0}, Loxc;->getBounds()Landroid/graphics/Rect;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    iget-object v3, v0, Loxc;->g:Landroid/graphics/Path;

    .line 16
    .line 17
    invoke-virtual {v3}, Landroid/graphics/Path;->isEmpty()Z

    .line 18
    .line 19
    .line 20
    move-result v4

    .line 21
    if-eqz v4, :cond_12

    .line 22
    .line 23
    new-instance v4, Landroid/graphics/Path;

    .line 24
    .line 25
    invoke-direct {v4}, Landroid/graphics/Path;-><init>()V

    .line 26
    .line 27
    .line 28
    invoke-virtual {v2}, Landroid/graphics/Rect;->width()I

    .line 29
    .line 30
    .line 31
    move-result v5

    .line 32
    invoke-virtual {v2}, Landroid/graphics/Rect;->height()I

    .line 33
    .line 34
    .line 35
    move-result v6

    .line 36
    const/high16 v11, 0x40000000    # 2.0f

    .line 37
    .line 38
    if-ge v5, v6, :cond_0

    .line 39
    .line 40
    sget-object v5, Loxc;->a:Lxhg;

    .line 41
    .line 42
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object v5

    .line 46
    check-cast v5, Lxhd;

    .line 47
    .line 48
    const/16 v6, 0x73

    .line 49
    .line 50
    const-string v7, "TaperedGradientStrokeDrawable.java"

    .line 51
    .line 52
    const-string v8, "com/google/android/libraries/inputmethod/gradientanimation/TaperedGradientStrokeDrawable"

    .line 53
    .line 54
    const-string v9, "draw"

    .line 55
    .line 56
    invoke-interface {v5, v8, v9, v6, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 57
    .line 58
    .line 59
    move-result-object v5

    .line 60
    check-cast v5, Lxhd;

    .line 61
    .line 62
    const-string v6, "Doesn\'t support width < height rectangle."

    .line 63
    .line 64
    invoke-interface {v5, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    new-instance v5, Landroid/graphics/RectF;

    .line 68
    .line 69
    invoke-direct {v5, v2}, Landroid/graphics/RectF;-><init>(Landroid/graphics/Rect;)V

    .line 70
    .line 71
    .line 72
    iget v0, v0, Loxc;->d:I

    .line 73
    .line 74
    int-to-float v0, v0

    .line 75
    invoke-virtual {v5, v0, v0}, Landroid/graphics/RectF;->inset(FF)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {v5}, Landroid/graphics/RectF;->width()F

    .line 79
    .line 80
    .line 81
    move-result v0

    .line 82
    div-float/2addr v0, v11

    .line 83
    invoke-virtual {v5}, Landroid/graphics/RectF;->height()F

    .line 84
    .line 85
    .line 86
    move-result v6

    .line 87
    div-float/2addr v6, v11

    .line 88
    invoke-static {v0, v6}, Ljava/lang/Math;->min(FF)F

    .line 89
    .line 90
    .line 91
    move-result v0

    .line 92
    sget-object v6, Landroid/graphics/Path$Direction;->CW:Landroid/graphics/Path$Direction;

    .line 93
    .line 94
    invoke-virtual {v4, v5, v0, v0, v6}, Landroid/graphics/Path;->addRoundRect(Landroid/graphics/RectF;FFLandroid/graphics/Path$Direction;)V

    .line 95
    .line 96
    .line 97
    move/from16 v19, v11

    .line 98
    .line 99
    goto/16 :goto_9

    .line 100
    .line 101
    :cond_0
    iget-object v5, v0, Loxc;->e:Loxb;

    .line 102
    .line 103
    if-nez v5, :cond_1

    .line 104
    .line 105
    iget v5, v0, Loxc;->d:I

    .line 106
    .line 107
    new-instance v6, Loxb;

    .line 108
    .line 109
    invoke-direct {v6, v2, v5}, Loxb;-><init>(Landroid/graphics/Rect;I)V

    .line 110
    .line 111
    .line 112
    iput-object v6, v0, Loxc;->e:Loxb;

    .line 113
    .line 114
    move-object v12, v6

    .line 115
    goto :goto_0

    .line 116
    :cond_1
    move-object v12, v5

    .line 117
    :goto_0
    iget v0, v0, Loxc;->f:F

    .line 118
    .line 119
    invoke-virtual {v4}, Landroid/graphics/Path;->reset()V

    .line 120
    .line 121
    .line 122
    iget v13, v12, Loxb;->c:F

    .line 123
    .line 124
    iget v14, v12, Loxb;->d:F

    .line 125
    .line 126
    add-float v5, v13, v14

    .line 127
    .line 128
    add-float/2addr v0, v0

    .line 129
    mul-float/2addr v0, v5

    .line 130
    const/4 v6, 0x0

    .line 131
    move v15, v6

    .line 132
    :goto_1
    cmpl-float v6, v0, v5

    .line 133
    .line 134
    if-ltz v6, :cond_2

    .line 135
    .line 136
    sub-float/2addr v0, v5

    .line 137
    xor-int/lit8 v15, v15, 0x1

    .line 138
    .line 139
    goto :goto_1

    .line 140
    :cond_2
    iget-object v5, v12, Loxb;->a:Landroid/graphics/RectF;

    .line 141
    .line 142
    iget v6, v5, Landroid/graphics/RectF;->left:F

    .line 143
    .line 144
    iget v7, v12, Loxb;->e:F

    .line 145
    .line 146
    add-float/2addr v6, v7

    .line 147
    move-object v8, v5

    .line 148
    move v5, v6

    .line 149
    invoke-virtual {v8}, Landroid/graphics/RectF;->centerY()F

    .line 150
    .line 151
    .line 152
    move-result v6

    .line 153
    sub-float v9, v0, v13

    .line 154
    .line 155
    const/4 v10, 0x0

    .line 156
    invoke-static {v9, v10}, Ljava/lang/Math;->max(FF)F

    .line 157
    .line 158
    .line 159
    move-result v16

    .line 160
    cmpl-float v17, v16, v10

    .line 161
    .line 162
    const/high16 v18, 0x42b40000    # 90.0f

    .line 163
    .line 164
    move/from16 v19, v11

    .line 165
    .line 166
    const/high16 v11, 0x43340000    # 180.0f

    .line 167
    .line 168
    if-lez v17, :cond_3

    .line 169
    .line 170
    mul-float v17, v16, v11

    .line 171
    .line 172
    div-float v17, v17, v14

    .line 173
    .line 174
    iget v10, v12, Loxb;->b:I

    .line 175
    .line 176
    int-to-float v10, v10

    .line 177
    mul-float v20, v17, v10

    .line 178
    .line 179
    div-float v20, v20, v11

    .line 180
    .line 181
    sub-float v20, v7, v20

    .line 182
    .line 183
    div-float/2addr v10, v11

    .line 184
    move/from16 v21, v7

    .line 185
    .line 186
    const/high16 v7, 0x42b40000    # 90.0f

    .line 187
    .line 188
    move-object/from16 v23, v8

    .line 189
    .line 190
    move/from16 v24, v9

    .line 191
    .line 192
    move/from16 v22, v11

    .line 193
    .line 194
    move/from16 v8, v17

    .line 195
    .line 196
    move/from16 v9, v20

    .line 197
    .line 198
    const/4 v11, 0x0

    .line 199
    invoke-static/range {v4 .. v10}, Loxb;->a(Landroid/graphics/Path;FFFFFF)V

    .line 200
    .line 201
    .line 202
    add-float v18, v8, v18

    .line 203
    .line 204
    goto :goto_2

    .line 205
    :cond_3
    move/from16 v21, v7

    .line 206
    .line 207
    move-object/from16 v23, v8

    .line 208
    .line 209
    move/from16 v24, v9

    .line 210
    .line 211
    move/from16 v22, v11

    .line 212
    .line 213
    move v11, v10

    .line 214
    :goto_2
    move/from16 v7, v18

    .line 215
    .line 216
    invoke-static {v0, v14}, Ljava/lang/Math;->min(FF)F

    .line 217
    .line 218
    .line 219
    move-result v8

    .line 220
    sub-float v8, v8, v16

    .line 221
    .line 222
    cmpl-float v9, v8, v11

    .line 223
    .line 224
    if-lez v9, :cond_4

    .line 225
    .line 226
    mul-float v8, v8, v22

    .line 227
    .line 228
    div-float/2addr v8, v14

    .line 229
    const/4 v10, 0x0

    .line 230
    move/from16 v9, v21

    .line 231
    .line 232
    invoke-static/range {v4 .. v10}, Loxb;->a(Landroid/graphics/Path;FFFFFF)V

    .line 233
    .line 234
    .line 235
    add-float/2addr v7, v8

    .line 236
    :cond_4
    sub-float v8, v14, v0

    .line 237
    .line 238
    invoke-static {v8, v11}, Ljava/lang/Math;->max(FF)F

    .line 239
    .line 240
    .line 241
    move-result v9

    .line 242
    cmpl-float v10, v9, v11

    .line 243
    .line 244
    if-lez v10, :cond_5

    .line 245
    .line 246
    mul-float v9, v9, v22

    .line 247
    .line 248
    div-float/2addr v9, v14

    .line 249
    iget v10, v12, Loxb;->b:I

    .line 250
    .line 251
    neg-int v10, v10

    .line 252
    int-to-float v10, v10

    .line 253
    div-float v10, v10, v22

    .line 254
    .line 255
    move/from16 v25, v8

    .line 256
    .line 257
    move v8, v9

    .line 258
    move/from16 v9, v21

    .line 259
    .line 260
    invoke-static/range {v4 .. v10}, Loxb;->a(Landroid/graphics/Path;FFFFFF)V

    .line 261
    .line 262
    .line 263
    goto :goto_3

    .line 264
    :cond_5
    move/from16 v25, v8

    .line 265
    .line 266
    :goto_3
    move-object/from16 v5, v23

    .line 267
    .line 268
    iget v6, v5, Landroid/graphics/RectF;->left:F

    .line 269
    .line 270
    add-float v6, v6, v21

    .line 271
    .line 272
    add-float/2addr v13, v6

    .line 273
    sub-float v7, v0, v14

    .line 274
    .line 275
    invoke-static {v7, v11}, Ljava/lang/Math;->max(FF)F

    .line 276
    .line 277
    .line 278
    move-result v8

    .line 279
    cmpl-float v9, v8, v11

    .line 280
    .line 281
    const/high16 v10, 0x3f800000    # 1.0f

    .line 282
    .line 283
    if-lez v9, :cond_6

    .line 284
    .line 285
    add-float/2addr v6, v8

    .line 286
    iget v8, v5, Landroid/graphics/RectF;->top:F

    .line 287
    .line 288
    invoke-virtual {v4, v6, v8}, Landroid/graphics/Path;->lineTo(FF)V

    .line 289
    .line 290
    .line 291
    move v8, v11

    .line 292
    goto :goto_4

    .line 293
    :cond_6
    div-float v8, v0, v14

    .line 294
    .line 295
    sub-float v8, v10, v8

    .line 296
    .line 297
    iget v9, v12, Loxb;->b:I

    .line 298
    .line 299
    int-to-float v9, v9

    .line 300
    mul-float/2addr v8, v9

    .line 301
    :goto_4
    invoke-static {v0, v14}, Ljava/lang/Math;->min(FF)F

    .line 302
    .line 303
    .line 304
    move-result v9

    .line 305
    cmpl-float v16, v9, v11

    .line 306
    .line 307
    if-lez v16, :cond_8

    .line 308
    .line 309
    sub-float v16, v13, v6

    .line 310
    .line 311
    cmpg-float v17, v9, v16

    .line 312
    .line 313
    if-gtz v17, :cond_7

    .line 314
    .line 315
    iget v8, v12, Loxb;->b:I

    .line 316
    .line 317
    int-to-float v8, v8

    .line 318
    add-float/2addr v6, v9

    .line 319
    goto :goto_5

    .line 320
    :cond_7
    iget v6, v12, Loxb;->b:I

    .line 321
    .line 322
    int-to-float v6, v6

    .line 323
    sub-float/2addr v6, v8

    .line 324
    mul-float v16, v16, v6

    .line 325
    .line 326
    div-float v16, v16, v9

    .line 327
    .line 328
    add-float v8, v8, v16

    .line 329
    .line 330
    move v6, v13

    .line 331
    :goto_5
    iget v9, v5, Landroid/graphics/RectF;->top:F

    .line 332
    .line 333
    add-float/2addr v9, v8

    .line 334
    invoke-virtual {v4, v6, v9}, Landroid/graphics/Path;->lineTo(FF)V

    .line 335
    .line 336
    .line 337
    :cond_8
    sub-float v6, v13, v6

    .line 338
    .line 339
    invoke-static {v6, v11}, Ljava/lang/Math;->max(FF)F

    .line 340
    .line 341
    .line 342
    move-result v6

    .line 343
    cmpl-float v6, v6, v11

    .line 344
    .line 345
    if-lez v6, :cond_9

    .line 346
    .line 347
    iget v6, v5, Landroid/graphics/RectF;->top:F

    .line 348
    .line 349
    iget v8, v12, Loxb;->b:I

    .line 350
    .line 351
    int-to-float v8, v8

    .line 352
    add-float/2addr v6, v8

    .line 353
    invoke-virtual {v4, v13, v6}, Landroid/graphics/Path;->lineTo(FF)V

    .line 354
    .line 355
    .line 356
    :cond_9
    iget v6, v5, Landroid/graphics/RectF;->right:F

    .line 357
    .line 358
    sub-float v6, v6, v21

    .line 359
    .line 360
    move-object/from16 v23, v5

    .line 361
    .line 362
    move v5, v6

    .line 363
    invoke-virtual/range {v23 .. v23}, Landroid/graphics/RectF;->centerY()F

    .line 364
    .line 365
    .line 366
    move-result v6

    .line 367
    move/from16 v8, v24

    .line 368
    .line 369
    invoke-static {v8, v11}, Ljava/lang/Math;->max(FF)F

    .line 370
    .line 371
    .line 372
    move-result v13

    .line 373
    cmpl-float v8, v13, v11

    .line 374
    .line 375
    const/high16 v16, -0x3d4c0000    # -90.0f

    .line 376
    .line 377
    if-lez v8, :cond_a

    .line 378
    .line 379
    mul-float v8, v13, v22

    .line 380
    .line 381
    div-float/2addr v8, v14

    .line 382
    div-float v9, v8, v22

    .line 383
    .line 384
    sub-float/2addr v10, v9

    .line 385
    iget v9, v12, Loxb;->b:I

    .line 386
    .line 387
    move/from16 p0, v11

    .line 388
    .line 389
    int-to-float v11, v9

    .line 390
    mul-float/2addr v10, v11

    .line 391
    sub-float v10, v21, v10

    .line 392
    .line 393
    neg-int v9, v9

    .line 394
    int-to-float v9, v9

    .line 395
    div-float v9, v9, v22

    .line 396
    .line 397
    move v11, v7

    .line 398
    const/high16 v7, -0x3d4c0000    # -90.0f

    .line 399
    .line 400
    move/from16 v17, v10

    .line 401
    .line 402
    move v10, v9

    .line 403
    move/from16 v9, v17

    .line 404
    .line 405
    move/from16 v17, v13

    .line 406
    .line 407
    move v13, v11

    .line 408
    move-object/from16 v11, v23

    .line 409
    .line 410
    invoke-static/range {v4 .. v10}, Loxb;->a(Landroid/graphics/Path;FFFFFF)V

    .line 411
    .line 412
    .line 413
    add-float v16, v8, v16

    .line 414
    .line 415
    goto :goto_6

    .line 416
    :cond_a
    move/from16 p0, v11

    .line 417
    .line 418
    move/from16 v17, v13

    .line 419
    .line 420
    move-object/from16 v11, v23

    .line 421
    .line 422
    move v13, v7

    .line 423
    :goto_6
    move/from16 v7, v16

    .line 424
    .line 425
    invoke-static {v0, v14}, Ljava/lang/Math;->min(FF)F

    .line 426
    .line 427
    .line 428
    move-result v8

    .line 429
    sub-float v8, v8, v17

    .line 430
    .line 431
    cmpl-float v9, v8, p0

    .line 432
    .line 433
    if-lez v9, :cond_b

    .line 434
    .line 435
    mul-float v8, v8, v22

    .line 436
    .line 437
    div-float/2addr v8, v14

    .line 438
    iget v9, v12, Loxb;->b:I

    .line 439
    .line 440
    int-to-float v9, v9

    .line 441
    sub-float v9, v21, v9

    .line 442
    .line 443
    const/4 v10, 0x0

    .line 444
    invoke-static/range {v4 .. v10}, Loxb;->a(Landroid/graphics/Path;FFFFFF)V

    .line 445
    .line 446
    .line 447
    add-float/2addr v7, v8

    .line 448
    :cond_b
    move/from16 v9, p0

    .line 449
    .line 450
    move/from16 v8, v25

    .line 451
    .line 452
    invoke-static {v8, v9}, Ljava/lang/Math;->max(FF)F

    .line 453
    .line 454
    .line 455
    move-result v8

    .line 456
    cmpl-float v10, v8, v9

    .line 457
    .line 458
    if-lez v10, :cond_c

    .line 459
    .line 460
    mul-float v8, v8, v22

    .line 461
    .line 462
    div-float/2addr v8, v14

    .line 463
    iget v9, v12, Loxb;->b:I

    .line 464
    .line 465
    int-to-float v9, v9

    .line 466
    move v10, v9

    .line 467
    sub-float v9, v21, v10

    .line 468
    .line 469
    div-float v10, v10, v22

    .line 470
    .line 471
    invoke-static/range {v4 .. v10}, Loxb;->a(Landroid/graphics/Path;FFFFFF)V

    .line 472
    .line 473
    .line 474
    :cond_c
    iget v5, v11, Landroid/graphics/RectF;->right:F

    .line 475
    .line 476
    sub-float v5, v5, v21

    .line 477
    .line 478
    iget v6, v11, Landroid/graphics/RectF;->left:F

    .line 479
    .line 480
    add-float v6, v6, v21

    .line 481
    .line 482
    const/4 v9, 0x0

    .line 483
    invoke-static {v13, v9}, Ljava/lang/Math;->max(FF)F

    .line 484
    .line 485
    .line 486
    move-result v7

    .line 487
    cmpl-float v8, v7, v9

    .line 488
    .line 489
    if-lez v8, :cond_d

    .line 490
    .line 491
    sub-float/2addr v5, v7

    .line 492
    iget v7, v11, Landroid/graphics/RectF;->bottom:F

    .line 493
    .line 494
    iget v8, v12, Loxb;->b:I

    .line 495
    .line 496
    int-to-float v8, v8

    .line 497
    sub-float/2addr v7, v8

    .line 498
    invoke-virtual {v4, v5, v7}, Landroid/graphics/Path;->lineTo(FF)V

    .line 499
    .line 500
    .line 501
    goto :goto_7

    .line 502
    :cond_d
    div-float v7, v0, v14

    .line 503
    .line 504
    iget v8, v12, Loxb;->b:I

    .line 505
    .line 506
    int-to-float v8, v8

    .line 507
    mul-float/2addr v8, v7

    .line 508
    :goto_7
    invoke-static {v0, v14}, Ljava/lang/Math;->min(FF)F

    .line 509
    .line 510
    .line 511
    move-result v0

    .line 512
    const/4 v9, 0x0

    .line 513
    cmpl-float v7, v0, v9

    .line 514
    .line 515
    if-lez v7, :cond_f

    .line 516
    .line 517
    sub-float v7, v5, v6

    .line 518
    .line 519
    cmpg-float v9, v0, v7

    .line 520
    .line 521
    if-gtz v9, :cond_e

    .line 522
    .line 523
    sub-float/2addr v5, v0

    .line 524
    const/4 v10, 0x0

    .line 525
    goto :goto_8

    .line 526
    :cond_e
    mul-float/2addr v7, v8

    .line 527
    div-float/2addr v7, v0

    .line 528
    sub-float v10, v8, v7

    .line 529
    .line 530
    move v5, v6

    .line 531
    :goto_8
    iget v0, v11, Landroid/graphics/RectF;->bottom:F

    .line 532
    .line 533
    sub-float/2addr v0, v10

    .line 534
    invoke-virtual {v4, v5, v0}, Landroid/graphics/Path;->lineTo(FF)V

    .line 535
    .line 536
    .line 537
    :cond_f
    sub-float/2addr v5, v6

    .line 538
    const/4 v9, 0x0

    .line 539
    invoke-static {v5, v9}, Ljava/lang/Math;->max(FF)F

    .line 540
    .line 541
    .line 542
    move-result v0

    .line 543
    cmpl-float v0, v0, v9

    .line 544
    .line 545
    if-lez v0, :cond_10

    .line 546
    .line 547
    iget v0, v11, Landroid/graphics/RectF;->bottom:F

    .line 548
    .line 549
    invoke-virtual {v4, v6, v0}, Landroid/graphics/Path;->lineTo(FF)V

    .line 550
    .line 551
    .line 552
    :cond_10
    if-eqz v15, :cond_11

    .line 553
    .line 554
    new-instance v0, Landroid/graphics/Matrix;

    .line 555
    .line 556
    invoke-direct {v0}, Landroid/graphics/Matrix;-><init>()V

    .line 557
    .line 558
    .line 559
    invoke-virtual {v11}, Landroid/graphics/RectF;->centerX()F

    .line 560
    .line 561
    .line 562
    move-result v5

    .line 563
    invoke-virtual {v11}, Landroid/graphics/RectF;->centerY()F

    .line 564
    .line 565
    .line 566
    move-result v6

    .line 567
    move/from16 v7, v22

    .line 568
    .line 569
    invoke-virtual {v0, v7, v5, v6}, Landroid/graphics/Matrix;->setRotate(FFF)V

    .line 570
    .line 571
    .line 572
    invoke-virtual {v4, v0}, Landroid/graphics/Path;->transform(Landroid/graphics/Matrix;)V

    .line 573
    .line 574
    .line 575
    :cond_11
    :goto_9
    invoke-virtual {v2}, Landroid/graphics/Rect;->width()I

    .line 576
    .line 577
    .line 578
    move-result v0

    .line 579
    int-to-float v0, v0

    .line 580
    div-float v0, v0, v19

    .line 581
    .line 582
    invoke-virtual {v2}, Landroid/graphics/Rect;->height()I

    .line 583
    .line 584
    .line 585
    move-result v5

    .line 586
    int-to-float v5, v5

    .line 587
    div-float v5, v5, v19

    .line 588
    .line 589
    invoke-static {v0, v5}, Ljava/lang/Math;->min(FF)F

    .line 590
    .line 591
    .line 592
    move-result v0

    .line 593
    new-instance v5, Landroid/graphics/RectF;

    .line 594
    .line 595
    invoke-direct {v5, v2}, Landroid/graphics/RectF;-><init>(Landroid/graphics/Rect;)V

    .line 596
    .line 597
    .line 598
    sget-object v2, Landroid/graphics/Path$Direction;->CW:Landroid/graphics/Path$Direction;

    .line 599
    .line 600
    invoke-virtual {v3, v5, v0, v0, v2}, Landroid/graphics/Path;->addRoundRect(Landroid/graphics/RectF;FFLandroid/graphics/Path$Direction;)V

    .line 601
    .line 602
    .line 603
    sget-object v0, Landroid/graphics/Path$Op;->DIFFERENCE:Landroid/graphics/Path$Op;

    .line 604
    .line 605
    invoke-virtual {v3, v4, v0}, Landroid/graphics/Path;->op(Landroid/graphics/Path;Landroid/graphics/Path$Op;)Z

    .line 606
    .line 607
    .line 608
    :cond_12
    move-object/from16 v0, p1

    .line 609
    .line 610
    invoke-virtual {v0, v3, v1}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 611
    .line 612
    .line 613
    :cond_13
    return-void
.end method

.method public final getOpacity()I
    .locals 0

    .line 1
    const/4 p0, -0x3

    .line 2
    return p0
.end method

.method protected final onBoundsChange(Landroid/graphics/Rect;)V
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Loxc;->e:Loxb;

    .line 3
    .line 4
    iget-object v0, p0, Loxc;->b:Landroid/graphics/Paint;

    .line 5
    .line 6
    invoke-virtual {v0}, Landroid/graphics/Paint;->getShader()Landroid/graphics/Shader;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    new-instance v1, Landroid/graphics/Matrix;

    .line 13
    .line 14
    invoke-direct {v1}, Landroid/graphics/Matrix;-><init>()V

    .line 15
    .line 16
    .line 17
    invoke-virtual {p1}, Landroid/graphics/Rect;->width()I

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    int-to-float v2, v2

    .line 22
    invoke-virtual {p1}, Landroid/graphics/Rect;->height()I

    .line 23
    .line 24
    .line 25
    move-result v3

    .line 26
    int-to-float v3, v3

    .line 27
    const/4 v4, 0x0

    .line 28
    invoke-virtual {v1, v2, v3, v4, v4}, Landroid/graphics/Matrix;->setScale(FFFF)V

    .line 29
    .line 30
    .line 31
    iget v2, p1, Landroid/graphics/Rect;->left:I

    .line 32
    .line 33
    int-to-float v2, v2

    .line 34
    iget v3, p1, Landroid/graphics/Rect;->top:I

    .line 35
    .line 36
    int-to-float v3, v3

    .line 37
    invoke-virtual {v1, v2, v3}, Landroid/graphics/Matrix;->postTranslate(FF)Z

    .line 38
    .line 39
    .line 40
    iget v2, p0, Loxc;->c:F

    .line 41
    .line 42
    cmpl-float v3, v2, v4

    .line 43
    .line 44
    if-eqz v3, :cond_0

    .line 45
    .line 46
    invoke-virtual {p1}, Landroid/graphics/Rect;->centerX()I

    .line 47
    .line 48
    .line 49
    move-result v3

    .line 50
    int-to-float v3, v3

    .line 51
    invoke-virtual {p1}, Landroid/graphics/Rect;->centerY()I

    .line 52
    .line 53
    .line 54
    move-result p1

    .line 55
    int-to-float p1, p1

    .line 56
    invoke-virtual {v1, v2, v3, p1}, Landroid/graphics/Matrix;->postRotate(FFF)Z

    .line 57
    .line 58
    .line 59
    :cond_0
    invoke-virtual {v0, v1}, Landroid/graphics/Shader;->setLocalMatrix(Landroid/graphics/Matrix;)V

    .line 60
    .line 61
    .line 62
    :cond_1
    iget-object p1, p0, Loxc;->g:Landroid/graphics/Path;

    .line 63
    .line 64
    invoke-virtual {p1}, Landroid/graphics/Path;->reset()V

    .line 65
    .line 66
    .line 67
    invoke-virtual {p0}, Loxc;->invalidateSelf()V

    .line 68
    .line 69
    .line 70
    return-void
.end method

.method public final setAlpha(I)V
    .locals 2

    .line 1
    iget-object v0, p0, Loxc;->b:Landroid/graphics/Paint;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/graphics/Paint;->getAlpha()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eq p1, v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0, p1}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0}, Loxc;->invalidateSelf()V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final setColorFilter(Landroid/graphics/ColorFilter;)V
    .locals 0

    .line 1
    iget-object p0, p0, Loxc;->b:Landroid/graphics/Paint;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Landroid/graphics/Paint;->setColorFilter(Landroid/graphics/ColorFilter;)Landroid/graphics/ColorFilter;

    .line 4
    .line 5
    .line 6
    return-void
.end method
