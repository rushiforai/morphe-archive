.class public final Lhyh;
.super Landroid/graphics/drawable/Drawable;
.source "PG"


# static fields
.field public static final a:Lj$/time/Duration;


# instance fields
.field public final b:Landroid/widget/TextView;

.field public c:Landroid/animation/ValueAnimator;

.field private final d:Landroid/graphics/Paint;

.field private final e:[I

.field private final f:F

.field private final g:F

.field private h:F

.field private final i:Ljava/util/ArrayList;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-wide/16 v0, 0x5

    .line 2
    .line 3
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhyh;->a:Lj$/time/Duration;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/widget/TextView;I)V
    .locals 10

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
    iput-object v0, p0, Lhyh;->d:Landroid/graphics/Paint;

    .line 10
    .line 11
    new-instance v0, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lhyh;->i:Ljava/util/ArrayList;

    .line 17
    .line 18
    const/16 v0, 0xff

    .line 19
    .line 20
    invoke-static {p2, v0}, Lbky;->d(II)I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    const/16 p2, 0xaa

    .line 25
    .line 26
    invoke-static {v0, p2}, Lbky;->d(II)I

    .line 27
    .line 28
    .line 29
    move-result v4

    .line 30
    const/16 p2, 0x56

    .line 31
    .line 32
    invoke-static {v0, p2}, Lbky;->d(II)I

    .line 33
    .line 34
    .line 35
    move-result v5

    .line 36
    const/4 v8, 0x0

    .line 37
    const/4 v9, 0x0

    .line 38
    const/4 v6, 0x0

    .line 39
    const/4 v7, 0x0

    .line 40
    move v1, v0

    .line 41
    move v2, v0

    .line 42
    move v3, v0

    .line 43
    filled-new-array/range {v0 .. v9}, [I

    .line 44
    .line 45
    .line 46
    move-result-object p2

    .line 47
    iput-object p2, p0, Lhyh;->e:[I

    .line 48
    .line 49
    iput-object p1, p0, Lhyh;->b:Landroid/widget/TextView;

    .line 50
    .line 51
    invoke-virtual {p1}, Landroid/widget/TextView;->getLineHeight()I

    .line 52
    .line 53
    .line 54
    move-result p2

    .line 55
    int-to-float p2, p2

    .line 56
    iput p2, p0, Lhyh;->f:F

    .line 57
    .line 58
    invoke-virtual {p1}, Landroid/widget/TextView;->getWidth()I

    .line 59
    .line 60
    .line 61
    move-result p2

    .line 62
    int-to-float p2, p2

    .line 63
    iput p2, p0, Lhyh;->h:F

    .line 64
    .line 65
    invoke-virtual {p1}, Landroid/widget/TextView;->getPaddingBottom()I

    .line 66
    .line 67
    .line 68
    move-result p1

    .line 69
    int-to-float p1, p1

    .line 70
    iput p1, p0, Lhyh;->g:F

    .line 71
    .line 72
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    iget-object v0, p0, Lhyh;->c:Landroid/animation/ValueAnimator;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->cancel()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p0, p0, Lhyh;->i:Ljava/util/ArrayList;

    .line 9
    .line 10
    invoke-virtual {p0}, Ljava/util/ArrayList;->clear()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final draw(Landroid/graphics/Canvas;)V
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    invoke-virtual {v1}, Landroid/graphics/Canvas;->save()I

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    iget-object v3, v0, Lhyh;->b:Landroid/widget/TextView;

    .line 10
    .line 11
    invoke-virtual {v3}, Landroid/widget/TextView;->getMeasuredHeight()I

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    int-to-float v3, v3

    .line 16
    iget v4, v0, Lhyh;->g:F

    .line 17
    .line 18
    sub-float/2addr v3, v4

    .line 19
    const/4 v4, 0x0

    .line 20
    invoke-virtual {v1, v4, v3}, Landroid/graphics/Canvas;->translate(FF)V

    .line 21
    .line 22
    .line 23
    iget-object v3, v0, Lhyh;->c:Landroid/animation/ValueAnimator;

    .line 24
    .line 25
    if-nez v3, :cond_0

    .line 26
    .line 27
    move v3, v4

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    invoke-virtual {v3}, Landroid/animation/ValueAnimator;->getAnimatedFraction()F

    .line 30
    .line 31
    .line 32
    move-result v3

    .line 33
    :goto_0
    iget-object v5, v0, Lhyh;->i:Ljava/util/ArrayList;

    .line 34
    .line 35
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    .line 36
    .line 37
    .line 38
    move-result v6

    .line 39
    add-int/lit8 v6, v6, -0x1

    .line 40
    .line 41
    :goto_1
    if-ltz v6, :cond_8

    .line 42
    .line 43
    invoke-virtual {v5, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v7

    .line 47
    check-cast v7, Lhyg;

    .line 48
    .line 49
    iget-boolean v8, v7, Lhyg;->b:Z

    .line 50
    .line 51
    if-nez v8, :cond_1

    .line 52
    .line 53
    move/from16 v19, v3

    .line 54
    .line 55
    move v8, v4

    .line 56
    goto/16 :goto_5

    .line 57
    .line 58
    :cond_1
    iget v8, v7, Lhyg;->a:F

    .line 59
    .line 60
    cmpg-float v9, v8, v4

    .line 61
    .line 62
    const-wide/16 v10, 0x0

    .line 63
    .line 64
    if-gez v9, :cond_2

    .line 65
    .line 66
    iput v3, v7, Lhyg;->a:F

    .line 67
    .line 68
    move-wide v8, v10

    .line 69
    goto :goto_2

    .line 70
    :cond_2
    sub-float v8, v3, v8

    .line 71
    .line 72
    float-to-double v8, v8

    .line 73
    :goto_2
    iget v12, v7, Lhyg;->c:I

    .line 74
    .line 75
    int-to-float v12, v12

    .line 76
    const v13, 0x3e19999a    # 0.15f

    .line 77
    .line 78
    .line 79
    mul-float/2addr v12, v13

    .line 80
    float-to-double v12, v12

    .line 81
    add-double/2addr v8, v12

    .line 82
    const-wide/high16 v12, 0x3ff0000000000000L    # 1.0

    .line 83
    .line 84
    rem-double/2addr v8, v12

    .line 85
    cmpg-double v10, v8, v10

    .line 86
    .line 87
    if-gez v10, :cond_3

    .line 88
    .line 89
    add-double/2addr v8, v12

    .line 90
    :cond_3
    iget v14, v0, Lhyh;->f:F

    .line 91
    .line 92
    neg-float v10, v14

    .line 93
    invoke-virtual {v1, v4, v10}, Landroid/graphics/Canvas;->translate(FF)V

    .line 94
    .line 95
    .line 96
    iget-object v10, v0, Lhyh;->d:Landroid/graphics/Paint;

    .line 97
    .line 98
    new-instance v11, Landroid/graphics/PorterDuffXfermode;

    .line 99
    .line 100
    sget-object v12, Landroid/graphics/PorterDuff$Mode;->DST_IN:Landroid/graphics/PorterDuff$Mode;

    .line 101
    .line 102
    invoke-direct {v11, v12}, Landroid/graphics/PorterDuffXfermode;-><init>(Landroid/graphics/PorterDuff$Mode;)V

    .line 103
    .line 104
    .line 105
    invoke-virtual {v10, v11}, Landroid/graphics/Paint;->setXfermode(Landroid/graphics/Xfermode;)Landroid/graphics/Xfermode;

    .line 106
    .line 107
    .line 108
    iget-object v11, v0, Lhyh;->e:[I

    .line 109
    .line 110
    array-length v12, v11

    .line 111
    const/16 v12, 0xa

    .line 112
    .line 113
    new-array v13, v12, [Lhyf;

    .line 114
    .line 115
    const/4 v4, 0x0

    .line 116
    :goto_3
    const/high16 v16, -0x40800000    # -1.0f

    .line 117
    .line 118
    if-ge v4, v12, :cond_5

    .line 119
    .line 120
    int-to-float v15, v4

    .line 121
    const/high16 v18, 0x41200000    # 10.0f

    .line 122
    .line 123
    div-float v15, v15, v18

    .line 124
    .line 125
    move-object/from16 v19, v13

    .line 126
    .line 127
    float-to-double v12, v15

    .line 128
    add-double/2addr v12, v8

    .line 129
    double-to-float v12, v12

    .line 130
    const/high16 v13, 0x3f800000    # 1.0f

    .line 131
    .line 132
    cmpl-float v13, v12, v13

    .line 133
    .line 134
    if-lez v13, :cond_4

    .line 135
    .line 136
    add-float v12, v12, v16

    .line 137
    .line 138
    :cond_4
    new-instance v13, Lhyf;

    .line 139
    .line 140
    aget v15, v11, v4

    .line 141
    .line 142
    invoke-direct {v13, v15, v12}, Lhyf;-><init>(IF)V

    .line 143
    .line 144
    .line 145
    aput-object v13, v19, v4

    .line 146
    .line 147
    add-int/lit8 v4, v4, 0x1

    .line 148
    .line 149
    move-object/from16 v13, v19

    .line 150
    .line 151
    const/16 v12, 0xa

    .line 152
    .line 153
    goto :goto_3

    .line 154
    :cond_5
    move-object/from16 v19, v13

    .line 155
    .line 156
    const/16 v17, 0x0

    .line 157
    .line 158
    new-instance v4, Lhro;

    .line 159
    .line 160
    const/16 v8, 0x13

    .line 161
    .line 162
    invoke-direct {v4, v8}, Lhro;-><init>(I)V

    .line 163
    .line 164
    .line 165
    invoke-static {v4}, Lj$/util/Comparator$-CC;->comparing(Ljava/util/function/Function;)Ljava/util/Comparator;

    .line 166
    .line 167
    .line 168
    move-result-object v4

    .line 169
    move-object/from16 v8, v19

    .line 170
    .line 171
    invoke-static {v8, v4}, Ljava/util/Arrays;->sort([Ljava/lang/Object;Ljava/util/Comparator;)V

    .line 172
    .line 173
    .line 174
    const/4 v4, 0x4

    .line 175
    new-array v15, v4, [I

    .line 176
    .line 177
    new-array v4, v4, [F

    .line 178
    .line 179
    const/4 v9, 0x6

    .line 180
    move/from16 v12, v17

    .line 181
    .line 182
    const/16 v13, 0xa

    .line 183
    .line 184
    :goto_4
    if-ge v9, v13, :cond_6

    .line 185
    .line 186
    aget-object v13, v8, v9

    .line 187
    .line 188
    move/from16 v19, v3

    .line 189
    .line 190
    iget v3, v13, Lhyf;->a:I

    .line 191
    .line 192
    aput v3, v15, v12

    .line 193
    .line 194
    iget v3, v13, Lhyf;->b:F

    .line 195
    .line 196
    add-float/2addr v3, v3

    .line 197
    add-float v3, v3, v16

    .line 198
    .line 199
    aput v3, v4, v12

    .line 200
    .line 201
    add-int/lit8 v12, v12, 0x1

    .line 202
    .line 203
    add-int/lit8 v9, v9, 0x1

    .line 204
    .line 205
    move/from16 v3, v19

    .line 206
    .line 207
    const/16 v13, 0xa

    .line 208
    .line 209
    goto :goto_4

    .line 210
    :cond_6
    move/from16 v19, v3

    .line 211
    .line 212
    const/4 v3, 0x3

    .line 213
    aget v3, v15, v3

    .line 214
    .line 215
    aget v8, v11, v17

    .line 216
    .line 217
    if-ne v3, v8, :cond_7

    .line 218
    .line 219
    move/from16 v3, v17

    .line 220
    .line 221
    iput-boolean v3, v7, Lhyg;->b:Z

    .line 222
    .line 223
    :cond_7
    move-object v3, v10

    .line 224
    new-instance v10, Landroid/graphics/LinearGradient;

    .line 225
    .line 226
    iget v7, v0, Lhyh;->h:F

    .line 227
    .line 228
    const/high16 v8, -0x41000000    # -0.5f

    .line 229
    .line 230
    mul-float v11, v7, v8

    .line 231
    .line 232
    const/high16 v8, 0x3fc00000    # 1.5f

    .line 233
    .line 234
    mul-float v13, v7, v8

    .line 235
    .line 236
    sget-object v17, Landroid/graphics/Shader$TileMode;->REPEAT:Landroid/graphics/Shader$TileMode;

    .line 237
    .line 238
    const/4 v12, 0x0

    .line 239
    move-object/from16 v16, v4

    .line 240
    .line 241
    invoke-direct/range {v10 .. v17}, Landroid/graphics/LinearGradient;-><init>(FFFF[I[FLandroid/graphics/Shader$TileMode;)V

    .line 242
    .line 243
    .line 244
    invoke-virtual {v3, v10}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 245
    .line 246
    .line 247
    new-instance v4, Landroid/graphics/RectF;

    .line 248
    .line 249
    iget v7, v0, Lhyh;->h:F

    .line 250
    .line 251
    const/4 v8, 0x0

    .line 252
    invoke-direct {v4, v8, v8, v7, v14}, Landroid/graphics/RectF;-><init>(FFFF)V

    .line 253
    .line 254
    .line 255
    invoke-virtual {v1, v4, v8, v8, v3}, Landroid/graphics/Canvas;->drawRoundRect(Landroid/graphics/RectF;FFLandroid/graphics/Paint;)V

    .line 256
    .line 257
    .line 258
    :goto_5
    add-int/lit8 v6, v6, -0x1

    .line 259
    .line 260
    move v4, v8

    .line 261
    move/from16 v3, v19

    .line 262
    .line 263
    goto/16 :goto_1

    .line 264
    .line 265
    :cond_8
    invoke-virtual {v1, v2}, Landroid/graphics/Canvas;->restoreToCount(I)V

    .line 266
    .line 267
    .line 268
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
    .locals 5

    .line 1
    invoke-virtual {p1}, Landroid/graphics/Rect;->height()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    int-to-float v0, v0

    .line 6
    iget-object v1, p0, Lhyh;->i:Ljava/util/ArrayList;

    .line 7
    .line 8
    iget v2, p0, Lhyh;->g:F

    .line 9
    .line 10
    sub-float/2addr v0, v2

    .line 11
    iget v2, p0, Lhyh;->f:F

    .line 12
    .line 13
    div-float/2addr v0, v2

    .line 14
    float-to-int v0, v0

    .line 15
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-le v0, v2, :cond_0

    .line 20
    .line 21
    add-int/lit8 v0, v0, -0x1

    .line 22
    .line 23
    :goto_0
    if-lt v0, v2, :cond_0

    .line 24
    .line 25
    new-instance v3, Lhyg;

    .line 26
    .line 27
    sub-int v4, v0, v2

    .line 28
    .line 29
    invoke-direct {v3, v4}, Lhyg;-><init>(I)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {v1, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 33
    .line 34
    .line 35
    add-int/lit8 v0, v0, -0x1

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    invoke-virtual {p1}, Landroid/graphics/Rect;->width()I

    .line 39
    .line 40
    .line 41
    move-result p1

    .line 42
    int-to-float p1, p1

    .line 43
    iput p1, p0, Lhyh;->h:F

    .line 44
    .line 45
    invoke-virtual {p0}, Lhyh;->invalidateSelf()V

    .line 46
    .line 47
    .line 48
    return-void
.end method

.method public final setAlpha(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhyh;->d:Landroid/graphics/Paint;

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
    iget-object p0, p0, Lhyh;->d:Landroid/graphics/Paint;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Landroid/graphics/Paint;->setColorFilter(Landroid/graphics/ColorFilter;)Landroid/graphics/ColorFilter;

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method
