.class public final Lhws;
.super Landroid/graphics/drawable/Drawable;
.source "PG"


# instance fields
.field protected final a:Landroid/content/res/Resources;

.field protected final b:[I

.field public final c:F

.field public d:Landroid/graphics/LinearGradient;

.field public e:Landroid/animation/ValueAnimator;

.field private final f:Landroid/graphics/Paint;

.field private final g:F

.field private final h:F

.field private final i:F

.field private final j:Landroid/view/View;


# direct methods
.method public constructor <init>(Landroid/view/View;)V
    .locals 10

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-static {v1}, Lfhf;->bz(Landroid/content/Context;)[I

    .line 14
    .line 15
    .line 16
    move-result-object v6

    .line 17
    invoke-direct {p0}, Landroid/graphics/drawable/Drawable;-><init>()V

    .line 18
    .line 19
    .line 20
    new-instance v9, Landroid/graphics/Paint;

    .line 21
    .line 22
    invoke-direct {v9}, Landroid/graphics/Paint;-><init>()V

    .line 23
    .line 24
    .line 25
    iput-object v9, p0, Lhws;->f:Landroid/graphics/Paint;

    .line 26
    .line 27
    iput-object v0, p0, Lhws;->a:Landroid/content/res/Resources;

    .line 28
    .line 29
    iput-object v6, p0, Lhws;->b:[I

    .line 30
    .line 31
    const/high16 v1, 0x40000000    # 2.0f

    .line 32
    .line 33
    iput v1, p0, Lhws;->c:F

    .line 34
    .line 35
    new-instance v1, Landroid/graphics/LinearGradient;

    .line 36
    .line 37
    const/4 v7, 0x0

    .line 38
    sget-object v8, Landroid/graphics/Shader$TileMode;->REPEAT:Landroid/graphics/Shader$TileMode;

    .line 39
    .line 40
    const/4 v2, 0x0

    .line 41
    const/4 v3, 0x0

    .line 42
    const v4, 0x3f3504f3

    .line 43
    .line 44
    .line 45
    const v5, 0x3f3504f3

    .line 46
    .line 47
    .line 48
    invoke-direct/range {v1 .. v8}, Landroid/graphics/LinearGradient;-><init>(FFFF[I[FLandroid/graphics/Shader$TileMode;)V

    .line 49
    .line 50
    .line 51
    iput-object v1, p0, Lhws;->d:Landroid/graphics/LinearGradient;

    .line 52
    .line 53
    invoke-virtual {v9, v1}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 54
    .line 55
    .line 56
    iput-object p1, p0, Lhws;->j:Landroid/view/View;

    .line 57
    .line 58
    const p1, 0x7f070084

    .line 59
    .line 60
    .line 61
    invoke-virtual {v0, p1}, Landroid/content/res/Resources;->getDimension(I)F

    .line 62
    .line 63
    .line 64
    move-result p1

    .line 65
    iput p1, p0, Lhws;->g:F

    .line 66
    .line 67
    const p1, 0x7f070085

    .line 68
    .line 69
    .line 70
    invoke-virtual {v0, p1}, Landroid/content/res/Resources;->getDimension(I)F

    .line 71
    .line 72
    .line 73
    move-result p1

    .line 74
    iput p1, p0, Lhws;->h:F

    .line 75
    .line 76
    const p1, 0x7f070086

    .line 77
    .line 78
    .line 79
    invoke-virtual {v0, p1}, Landroid/content/res/Resources;->getDimension(I)F

    .line 80
    .line 81
    .line 82
    move-result p1

    .line 83
    iput p1, p0, Lhws;->i:F

    .line 84
    .line 85
    return-void
.end method


# virtual methods
.method public final draw(Landroid/graphics/Canvas;)V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    new-instance v2, Ljava/util/ArrayList;

    .line 6
    .line 7
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 8
    .line 9
    .line 10
    iget-object v3, v0, Lhws;->j:Landroid/view/View;

    .line 11
    .line 12
    invoke-virtual {v3}, Landroid/view/View;->getMeasuredWidth()I

    .line 13
    .line 14
    .line 15
    move-result v4

    .line 16
    int-to-float v4, v4

    .line 17
    invoke-virtual {v3}, Landroid/view/View;->getMeasuredWidth()I

    .line 18
    .line 19
    .line 20
    move-result v5

    .line 21
    int-to-float v5, v5

    .line 22
    new-instance v6, Lhwx;

    .line 23
    .line 24
    const v7, 0x3f62d0e5    # 0.886f

    .line 25
    .line 26
    .line 27
    mul-float/2addr v4, v7

    .line 28
    const/4 v7, 0x0

    .line 29
    invoke-direct {v6, v7, v4}, Lhwx;-><init>(FF)V

    .line 30
    .line 31
    .line 32
    invoke-interface {v2, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 33
    .line 34
    .line 35
    new-instance v6, Lhwx;

    .line 36
    .line 37
    iget v8, v0, Lhws;->i:F

    .line 38
    .line 39
    invoke-direct {v6, v8, v4}, Lhwx;-><init>(FF)V

    .line 40
    .line 41
    .line 42
    invoke-interface {v2, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    new-instance v4, Lhwx;

    .line 46
    .line 47
    const v6, 0x3f1f3b64    # 0.622f

    .line 48
    .line 49
    .line 50
    mul-float/2addr v5, v6

    .line 51
    invoke-direct {v4, v8, v5}, Lhwx;-><init>(FF)V

    .line 52
    .line 53
    .line 54
    invoke-interface {v2, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    new-instance v4, Ljava/util/ArrayList;

    .line 58
    .line 59
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v3}, Landroid/view/View;->getMeasuredHeight()I

    .line 63
    .line 64
    .line 65
    move-result v3

    .line 66
    int-to-float v3, v3

    .line 67
    iget v5, v0, Lhws;->h:F

    .line 68
    .line 69
    const/high16 v6, 0x40400000    # 3.0f

    .line 70
    .line 71
    mul-float/2addr v6, v5

    .line 72
    add-float v9, v8, v8

    .line 73
    .line 74
    add-float/2addr v6, v9

    .line 75
    cmpl-float v6, v3, v6

    .line 76
    .line 77
    const/4 v9, 0x0

    .line 78
    if-lez v6, :cond_0

    .line 79
    .line 80
    invoke-interface {v4, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 81
    .line 82
    .line 83
    goto :goto_0

    .line 84
    :cond_0
    add-float v6, v5, v5

    .line 85
    .line 86
    add-float/2addr v6, v8

    .line 87
    cmpl-float v3, v3, v6

    .line 88
    .line 89
    if-lez v3, :cond_1

    .line 90
    .line 91
    invoke-interface {v2, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object v3

    .line 95
    check-cast v3, Lhwx;

    .line 96
    .line 97
    invoke-interface {v4, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 98
    .line 99
    .line 100
    const/4 v3, 0x2

    .line 101
    invoke-interface {v2, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object v2

    .line 105
    check-cast v2, Lhwx;

    .line 106
    .line 107
    invoke-interface {v4, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 108
    .line 109
    .line 110
    goto :goto_0

    .line 111
    :cond_1
    invoke-interface {v2, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    move-result-object v2

    .line 115
    check-cast v2, Lhwx;

    .line 116
    .line 117
    invoke-interface {v4, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 118
    .line 119
    .line 120
    :goto_0
    invoke-interface {v4, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object v2

    .line 124
    check-cast v2, Lhwx;

    .line 125
    .line 126
    iget v2, v2, Lhwx;->b:F

    .line 127
    .line 128
    move v3, v9

    .line 129
    :goto_1
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 130
    .line 131
    .line 132
    move-result v6

    .line 133
    if-ge v3, v6, :cond_6

    .line 134
    .line 135
    add-float v12, v5, v5

    .line 136
    .line 137
    invoke-interface {v4, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 138
    .line 139
    .line 140
    move-result-object v6

    .line 141
    check-cast v6, Lhwx;

    .line 142
    .line 143
    int-to-float v8, v3

    .line 144
    iget-object v10, v0, Lhws;->e:Landroid/animation/ValueAnimator;

    .line 145
    .line 146
    if-nez v10, :cond_2

    .line 147
    .line 148
    move v10, v7

    .line 149
    goto :goto_2

    .line 150
    :cond_2
    invoke-virtual {v10}, Landroid/animation/ValueAnimator;->getAnimatedFraction()F

    .line 151
    .line 152
    .line 153
    move-result v10

    .line 154
    :goto_2
    const v11, 0x3f666666    # 0.9f

    .line 155
    .line 156
    .line 157
    mul-float/2addr v8, v11

    .line 158
    iget-object v11, v0, Lhws;->b:[I

    .line 159
    .line 160
    array-length v13, v11

    .line 161
    add-float/2addr v8, v10

    .line 162
    const/4 v10, 0x6

    .line 163
    new-array v13, v10, [Lwdu;

    .line 164
    .line 165
    move v14, v9

    .line 166
    :goto_3
    if-ge v14, v10, :cond_4

    .line 167
    .line 168
    const/high16 v15, 0x3f800000    # 1.0f

    .line 169
    .line 170
    rem-float v16, v8, v15

    .line 171
    .line 172
    int-to-float v10, v14

    .line 173
    const/high16 v18, 0x40c00000    # 6.0f

    .line 174
    .line 175
    div-float v10, v10, v18

    .line 176
    .line 177
    add-float v16, v16, v10

    .line 178
    .line 179
    cmpl-float v10, v16, v15

    .line 180
    .line 181
    if-lez v10, :cond_3

    .line 182
    .line 183
    const/high16 v10, -0x40800000    # -1.0f

    .line 184
    .line 185
    add-float v16, v16, v10

    .line 186
    .line 187
    :cond_3
    move/from16 v10, v16

    .line 188
    .line 189
    new-instance v15, Lwdu;

    .line 190
    .line 191
    rem-int/lit8 v16, v14, 0x3

    .line 192
    .line 193
    aget v7, v11, v16

    .line 194
    .line 195
    invoke-direct {v15, v7, v10}, Lwdu;-><init>(IF)V

    .line 196
    .line 197
    .line 198
    aput-object v15, v13, v14

    .line 199
    .line 200
    add-int/lit8 v14, v14, 0x1

    .line 201
    .line 202
    const/4 v10, 0x6

    .line 203
    goto :goto_3

    .line 204
    :cond_4
    new-instance v7, Lhro;

    .line 205
    .line 206
    const/16 v8, 0x11

    .line 207
    .line 208
    invoke-direct {v7, v8}, Lhro;-><init>(I)V

    .line 209
    .line 210
    .line 211
    invoke-static {v7}, Lj$/util/Comparator$-CC;->comparing(Ljava/util/function/Function;)Ljava/util/Comparator;

    .line 212
    .line 213
    .line 214
    move-result-object v7

    .line 215
    invoke-static {v13, v7}, Ljava/util/Arrays;->sort([Ljava/lang/Object;Ljava/util/Comparator;)V

    .line 216
    .line 217
    .line 218
    invoke-static {v13}, Lj$/util/DesugarArrays;->stream([Ljava/lang/Object;)Lj$/util/stream/Stream;

    .line 219
    .line 220
    .line 221
    move-result-object v7

    .line 222
    new-instance v8, Lgbz;

    .line 223
    .line 224
    const/4 v10, 0x3

    .line 225
    invoke-direct {v8, v10}, Lgbz;-><init>(I)V

    .line 226
    .line 227
    .line 228
    invoke-interface {v7, v8}, Lj$/util/stream/Stream;->mapToInt(Ljava/util/function/ToIntFunction;)Lj$/util/stream/IntStream;

    .line 229
    .line 230
    .line 231
    move-result-object v7

    .line 232
    invoke-interface {v7}, Lj$/util/stream/IntStream;->toArray()[I

    .line 233
    .line 234
    .line 235
    move-result-object v15

    .line 236
    invoke-static {v13}, Lj$/util/DesugarArrays;->stream([Ljava/lang/Object;)Lj$/util/stream/Stream;

    .line 237
    .line 238
    .line 239
    move-result-object v7

    .line 240
    new-instance v8, Lhro;

    .line 241
    .line 242
    const/16 v10, 0x12

    .line 243
    .line 244
    invoke-direct {v8, v10}, Lhro;-><init>(I)V

    .line 245
    .line 246
    .line 247
    invoke-interface {v7, v8}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 248
    .line 249
    .line 250
    move-result-object v7

    .line 251
    new-instance v8, Lhww;

    .line 252
    .line 253
    invoke-direct {v8, v9}, Lhww;-><init>(I)V

    .line 254
    .line 255
    .line 256
    invoke-interface {v7, v8}, Lj$/util/stream/Stream;->toArray(Ljava/util/function/IntFunction;)[Ljava/lang/Object;

    .line 257
    .line 258
    .line 259
    move-result-object v7

    .line 260
    check-cast v7, [Ljava/lang/Float;

    .line 261
    .line 262
    array-length v8, v7

    .line 263
    new-array v10, v8, [F

    .line 264
    .line 265
    move v11, v9

    .line 266
    :goto_4
    if-ge v11, v8, :cond_5

    .line 267
    .line 268
    aget-object v13, v7, v11

    .line 269
    .line 270
    invoke-virtual {v13}, Ljava/lang/Float;->floatValue()F

    .line 271
    .line 272
    .line 273
    move-result v13

    .line 274
    aput v13, v10, v11

    .line 275
    .line 276
    add-int/lit8 v11, v11, 0x1

    .line 277
    .line 278
    goto :goto_4

    .line 279
    :cond_5
    iget-object v7, v0, Lhws;->f:Landroid/graphics/Paint;

    .line 280
    .line 281
    const/high16 v8, -0x41000000    # -0.5f

    .line 282
    .line 283
    mul-float v11, v2, v8

    .line 284
    .line 285
    const/high16 v8, 0x3fc00000    # 1.5f

    .line 286
    .line 287
    mul-float v13, v2, v8

    .line 288
    .line 289
    move-object/from16 v16, v10

    .line 290
    .line 291
    new-instance v10, Landroid/graphics/LinearGradient;

    .line 292
    .line 293
    sget-object v17, Landroid/graphics/Shader$TileMode;->REPEAT:Landroid/graphics/Shader$TileMode;

    .line 294
    .line 295
    move v14, v12

    .line 296
    invoke-direct/range {v10 .. v17}, Landroid/graphics/LinearGradient;-><init>(FFFF[I[FLandroid/graphics/Shader$TileMode;)V

    .line 297
    .line 298
    .line 299
    invoke-virtual {v7, v10}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 300
    .line 301
    .line 302
    iget v8, v6, Lhwx;->a:F

    .line 303
    .line 304
    const/4 v10, 0x0

    .line 305
    invoke-virtual {v1, v10, v8}, Landroid/graphics/Canvas;->translate(FF)V

    .line 306
    .line 307
    .line 308
    new-instance v8, Landroid/graphics/RectF;

    .line 309
    .line 310
    iget v6, v6, Lhwx;->b:F

    .line 311
    .line 312
    invoke-direct {v8, v10, v10, v6, v5}, Landroid/graphics/RectF;-><init>(FFFF)V

    .line 313
    .line 314
    .line 315
    iget v6, v0, Lhws;->g:F

    .line 316
    .line 317
    invoke-virtual {v1, v8, v6, v6, v7}, Landroid/graphics/Canvas;->drawRoundRect(Landroid/graphics/RectF;FFLandroid/graphics/Paint;)V

    .line 318
    .line 319
    .line 320
    invoke-virtual {v1, v10, v5}, Landroid/graphics/Canvas;->translate(FF)V

    .line 321
    .line 322
    .line 323
    add-int/lit8 v3, v3, 0x1

    .line 324
    .line 325
    move v7, v10

    .line 326
    goto/16 :goto_1

    .line 327
    .line 328
    :cond_6
    return-void
.end method

.method public final getOpacity()I
    .locals 0

    .line 1
    const/4 p0, -0x1

    .line 2
    return p0
.end method

.method protected final onBoundsChange(Landroid/graphics/Rect;)V
    .locals 8

    .line 1
    invoke-virtual {p0}, Lhws;->getBounds()Landroid/graphics/Rect;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-virtual {p1}, Landroid/graphics/Rect;->width()I

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    int-to-float p1, p1

    .line 10
    new-instance v0, Landroid/graphics/LinearGradient;

    .line 11
    .line 12
    sget-object v7, Landroid/graphics/Shader$TileMode;->REPEAT:Landroid/graphics/Shader$TileMode;

    .line 13
    .line 14
    iget-object v5, p0, Lhws;->b:[I

    .line 15
    .line 16
    iget v1, p0, Lhws;->c:F

    .line 17
    .line 18
    mul-float v3, p1, v1

    .line 19
    .line 20
    const/4 v6, 0x0

    .line 21
    const/4 v1, 0x0

    .line 22
    const/4 v2, 0x0

    .line 23
    move v4, v3

    .line 24
    invoke-direct/range {v0 .. v7}, Landroid/graphics/LinearGradient;-><init>(FFFF[I[FLandroid/graphics/Shader$TileMode;)V

    .line 25
    .line 26
    .line 27
    iput-object v0, p0, Lhws;->d:Landroid/graphics/LinearGradient;

    .line 28
    .line 29
    iget-object p0, p0, Lhws;->f:Landroid/graphics/Paint;

    .line 30
    .line 31
    invoke-virtual {p0, v0}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 32
    .line 33
    .line 34
    return-void
.end method

.method public final setAlpha(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhws;->f:Landroid/graphics/Paint;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final setColorFilter(Landroid/graphics/ColorFilter;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lhws;->f:Landroid/graphics/Paint;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Landroid/graphics/Paint;->setColorFilter(Landroid/graphics/ColorFilter;)Landroid/graphics/ColorFilter;

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method
