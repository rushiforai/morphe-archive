.class public final Lcpr;
.super Lcpj;
.source "PG"


# static fields
.field static final a:Landroid/graphics/PorterDuff$Mode;


# instance fields
.field public b:Lcpp;

.field public c:Z

.field private d:Landroid/graphics/PorterDuffColorFilter;

.field private f:Landroid/graphics/ColorFilter;

.field private g:Z

.field private final h:[F

.field private final i:Landroid/graphics/Matrix;

.field private final j:Landroid/graphics/Rect;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Landroid/graphics/PorterDuff$Mode;->SRC_IN:Landroid/graphics/PorterDuff$Mode;

    .line 2
    .line 3
    sput-object v0, Lcpr;->a:Landroid/graphics/PorterDuff$Mode;

    .line 4
    .line 5
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 40
    invoke-direct {p0}, Lcpj;-><init>()V

    const/4 v0, 0x1

    iput-boolean v0, p0, Lcpr;->c:Z

    const/16 v0, 0x9

    new-array v0, v0, [F

    iput-object v0, p0, Lcpr;->h:[F

    new-instance v0, Landroid/graphics/Matrix;

    .line 41
    invoke-direct {v0}, Landroid/graphics/Matrix;-><init>()V

    iput-object v0, p0, Lcpr;->i:Landroid/graphics/Matrix;

    new-instance v0, Landroid/graphics/Rect;

    .line 42
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    iput-object v0, p0, Lcpr;->j:Landroid/graphics/Rect;

    new-instance v0, Lcpp;

    .line 43
    invoke-direct {v0}, Lcpp;-><init>()V

    iput-object v0, p0, Lcpr;->b:Lcpp;

    return-void
.end method

.method public constructor <init>(Lcpp;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lcpj;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput-boolean v0, p0, Lcpr;->c:Z

    .line 6
    .line 7
    const/16 v0, 0x9

    .line 8
    .line 9
    new-array v0, v0, [F

    .line 10
    .line 11
    iput-object v0, p0, Lcpr;->h:[F

    .line 12
    .line 13
    new-instance v0, Landroid/graphics/Matrix;

    .line 14
    .line 15
    invoke-direct {v0}, Landroid/graphics/Matrix;-><init>()V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Lcpr;->i:Landroid/graphics/Matrix;

    .line 19
    .line 20
    new-instance v0, Landroid/graphics/Rect;

    .line 21
    .line 22
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 23
    .line 24
    .line 25
    iput-object v0, p0, Lcpr;->j:Landroid/graphics/Rect;

    .line 26
    .line 27
    iput-object p1, p0, Lcpr;->b:Lcpp;

    .line 28
    .line 29
    iget-object v0, p1, Lcpp;->c:Landroid/content/res/ColorStateList;

    .line 30
    .line 31
    iget-object p1, p1, Lcpp;->d:Landroid/graphics/PorterDuff$Mode;

    .line 32
    .line 33
    invoke-virtual {p0, v0, p1}, Lcpr;->c(Landroid/content/res/ColorStateList;Landroid/graphics/PorterDuff$Mode;)Landroid/graphics/PorterDuffColorFilter;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    iput-object p1, p0, Lcpr;->d:Landroid/graphics/PorterDuffColorFilter;

    .line 38
    .line 39
    return-void
.end method

.method static a(IF)I
    .locals 1

    .line 1
    invoke-static {p0}, Landroid/graphics/Color;->alpha(I)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    int-to-float v0, v0

    .line 6
    mul-float/2addr v0, p1

    .line 7
    float-to-int p1, v0

    .line 8
    const v0, 0xffffff

    .line 9
    .line 10
    .line 11
    and-int/2addr p0, v0

    .line 12
    shl-int/lit8 p1, p1, 0x18

    .line 13
    .line 14
    or-int/2addr p0, p1

    .line 15
    return p0
.end method

.method public static b(Landroid/content/res/Resources;ILandroid/content/res/Resources$Theme;)Lcpr;
    .locals 2

    .line 1
    new-instance v0, Lcpr;

    .line 2
    .line 3
    invoke-direct {v0}, Lcpr;-><init>()V

    .line 4
    .line 5
    .line 6
    sget-object v1, Lbkw;->a:Ljava/util/WeakHashMap;

    .line 7
    .line 8
    invoke-virtual {p0, p1, p2}, Landroid/content/res/Resources;->getDrawable(ILandroid/content/res/Resources$Theme;)Landroid/graphics/drawable/Drawable;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    iput-object p0, v0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 13
    .line 14
    return-object v0
.end method


# virtual methods
.method final c(Landroid/content/res/ColorStateList;Landroid/graphics/PorterDuff$Mode;)Landroid/graphics/PorterDuffColorFilter;
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    if-eqz p2, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lcpj;->getState()[I

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const/4 v0, 0x0

    .line 10
    invoke-virtual {p1, p0, v0}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    new-instance p1, Landroid/graphics/PorterDuffColorFilter;

    .line 15
    .line 16
    invoke-direct {p1, p0, p2}, Landroid/graphics/PorterDuffColorFilter;-><init>(ILandroid/graphics/PorterDuff$Mode;)V

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 p1, 0x0

    .line 21
    :goto_0
    return-object p1
.end method

.method public final canApplyTheme()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/graphics/drawable/Drawable;->canApplyTheme()Z

    .line 6
    .line 7
    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    return p0
.end method

.method public final draw(Landroid/graphics/Canvas;)V
    .locals 11

    .line 1
    iget-object v0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Landroid/graphics/drawable/Drawable;->draw(Landroid/graphics/Canvas;)V

    .line 6
    .line 7
    .line 8
    return-void

    .line 9
    :cond_0
    iget-object v0, p0, Lcpr;->j:Landroid/graphics/Rect;

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Lcpr;->copyBounds(Landroid/graphics/Rect;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    if-lez v1, :cond_c

    .line 19
    .line 20
    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    if-lez v1, :cond_c

    .line 25
    .line 26
    iget-object v1, p0, Lcpr;->f:Landroid/graphics/ColorFilter;

    .line 27
    .line 28
    if-nez v1, :cond_1

    .line 29
    .line 30
    iget-object v1, p0, Lcpr;->d:Landroid/graphics/PorterDuffColorFilter;

    .line 31
    .line 32
    :cond_1
    iget-object v2, p0, Lcpr;->i:Landroid/graphics/Matrix;

    .line 33
    .line 34
    invoke-virtual {p1, v2}, Landroid/graphics/Canvas;->getMatrix(Landroid/graphics/Matrix;)V

    .line 35
    .line 36
    .line 37
    iget-object v3, p0, Lcpr;->h:[F

    .line 38
    .line 39
    invoke-virtual {v2, v3}, Landroid/graphics/Matrix;->getValues([F)V

    .line 40
    .line 41
    .line 42
    const/4 v2, 0x0

    .line 43
    aget v4, v3, v2

    .line 44
    .line 45
    invoke-static {v4}, Ljava/lang/Math;->abs(F)F

    .line 46
    .line 47
    .line 48
    move-result v4

    .line 49
    const/4 v5, 0x4

    .line 50
    aget v5, v3, v5

    .line 51
    .line 52
    invoke-static {v5}, Ljava/lang/Math;->abs(F)F

    .line 53
    .line 54
    .line 55
    move-result v5

    .line 56
    const/4 v6, 0x1

    .line 57
    aget v7, v3, v6

    .line 58
    .line 59
    invoke-static {v7}, Ljava/lang/Math;->abs(F)F

    .line 60
    .line 61
    .line 62
    move-result v7

    .line 63
    const/4 v8, 0x3

    .line 64
    aget v3, v3, v8

    .line 65
    .line 66
    invoke-static {v3}, Ljava/lang/Math;->abs(F)F

    .line 67
    .line 68
    .line 69
    move-result v3

    .line 70
    const/4 v8, 0x0

    .line 71
    cmpl-float v7, v7, v8

    .line 72
    .line 73
    const/high16 v9, 0x3f800000    # 1.0f

    .line 74
    .line 75
    if-nez v7, :cond_2

    .line 76
    .line 77
    cmpl-float v3, v3, v8

    .line 78
    .line 79
    if-eqz v3, :cond_3

    .line 80
    .line 81
    :cond_2
    move v4, v9

    .line 82
    move v5, v4

    .line 83
    :cond_3
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 84
    .line 85
    .line 86
    move-result v3

    .line 87
    int-to-float v3, v3

    .line 88
    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    .line 89
    .line 90
    .line 91
    move-result v7

    .line 92
    int-to-float v7, v7

    .line 93
    mul-float/2addr v7, v5

    .line 94
    float-to-int v5, v7

    .line 95
    mul-float/2addr v3, v4

    .line 96
    float-to-int v3, v3

    .line 97
    const/16 v4, 0x800

    .line 98
    .line 99
    invoke-static {v4, v3}, Ljava/lang/Math;->min(II)I

    .line 100
    .line 101
    .line 102
    move-result v3

    .line 103
    invoke-static {v4, v5}, Ljava/lang/Math;->min(II)I

    .line 104
    .line 105
    .line 106
    move-result v4

    .line 107
    if-lez v3, :cond_c

    .line 108
    .line 109
    if-lez v4, :cond_c

    .line 110
    .line 111
    invoke-virtual {p1}, Landroid/graphics/Canvas;->save()I

    .line 112
    .line 113
    .line 114
    move-result v5

    .line 115
    iget v7, v0, Landroid/graphics/Rect;->left:I

    .line 116
    .line 117
    int-to-float v7, v7

    .line 118
    iget v10, v0, Landroid/graphics/Rect;->top:I

    .line 119
    .line 120
    int-to-float v10, v10

    .line 121
    invoke-virtual {p1, v7, v10}, Landroid/graphics/Canvas;->translate(FF)V

    .line 122
    .line 123
    .line 124
    invoke-virtual {p0}, Lcpr;->isAutoMirrored()Z

    .line 125
    .line 126
    .line 127
    move-result v7

    .line 128
    if-eqz v7, :cond_4

    .line 129
    .line 130
    invoke-virtual {p0}, Landroid/graphics/drawable/Drawable;->getLayoutDirection()I

    .line 131
    .line 132
    .line 133
    move-result v7

    .line 134
    if-ne v7, v6, :cond_4

    .line 135
    .line 136
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 137
    .line 138
    .line 139
    move-result v7

    .line 140
    int-to-float v7, v7

    .line 141
    invoke-virtual {p1, v7, v8}, Landroid/graphics/Canvas;->translate(FF)V

    .line 142
    .line 143
    .line 144
    const/high16 v7, -0x40800000    # -1.0f

    .line 145
    .line 146
    invoke-virtual {p1, v7, v9}, Landroid/graphics/Canvas;->scale(FF)V

    .line 147
    .line 148
    .line 149
    :cond_4
    invoke-virtual {v0, v2, v2}, Landroid/graphics/Rect;->offsetTo(II)V

    .line 150
    .line 151
    .line 152
    iget-object v7, p0, Lcpr;->b:Lcpp;

    .line 153
    .line 154
    iget-object v8, v7, Lcpp;->f:Landroid/graphics/Bitmap;

    .line 155
    .line 156
    if-eqz v8, :cond_5

    .line 157
    .line 158
    invoke-virtual {v8}, Landroid/graphics/Bitmap;->getWidth()I

    .line 159
    .line 160
    .line 161
    move-result v8

    .line 162
    if-ne v3, v8, :cond_5

    .line 163
    .line 164
    iget-object v8, v7, Lcpp;->f:Landroid/graphics/Bitmap;

    .line 165
    .line 166
    invoke-virtual {v8}, Landroid/graphics/Bitmap;->getHeight()I

    .line 167
    .line 168
    .line 169
    move-result v8

    .line 170
    if-eq v4, v8, :cond_6

    .line 171
    .line 172
    :cond_5
    sget-object v8, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    .line 173
    .line 174
    invoke-static {v3, v4, v8}, Landroid/graphics/Bitmap;->createBitmap(IILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;

    .line 175
    .line 176
    .line 177
    move-result-object v8

    .line 178
    iput-object v8, v7, Lcpp;->f:Landroid/graphics/Bitmap;

    .line 179
    .line 180
    iput-boolean v6, v7, Lcpp;->k:Z

    .line 181
    .line 182
    :cond_6
    iget-boolean v7, p0, Lcpr;->c:Z

    .line 183
    .line 184
    iget-object v8, p0, Lcpr;->b:Lcpp;

    .line 185
    .line 186
    if-nez v7, :cond_7

    .line 187
    .line 188
    invoke-virtual {v8, v3, v4}, Lcpp;->a(II)V

    .line 189
    .line 190
    .line 191
    goto :goto_0

    .line 192
    :cond_7
    iget-boolean v7, v8, Lcpp;->k:Z

    .line 193
    .line 194
    if-nez v7, :cond_8

    .line 195
    .line 196
    iget-object v7, v8, Lcpp;->g:Landroid/content/res/ColorStateList;

    .line 197
    .line 198
    iget-object v9, v8, Lcpp;->c:Landroid/content/res/ColorStateList;

    .line 199
    .line 200
    if-ne v7, v9, :cond_8

    .line 201
    .line 202
    iget-object v7, v8, Lcpp;->h:Landroid/graphics/PorterDuff$Mode;

    .line 203
    .line 204
    iget-object v9, v8, Lcpp;->d:Landroid/graphics/PorterDuff$Mode;

    .line 205
    .line 206
    if-ne v7, v9, :cond_8

    .line 207
    .line 208
    iget-boolean v7, v8, Lcpp;->j:Z

    .line 209
    .line 210
    iget-boolean v9, v8, Lcpp;->e:Z

    .line 211
    .line 212
    if-ne v7, v9, :cond_8

    .line 213
    .line 214
    iget v7, v8, Lcpp;->i:I

    .line 215
    .line 216
    iget-object v8, v8, Lcpp;->b:Lcpo;

    .line 217
    .line 218
    invoke-virtual {v8}, Lcpo;->getRootAlpha()I

    .line 219
    .line 220
    .line 221
    move-result v8

    .line 222
    if-eq v7, v8, :cond_9

    .line 223
    .line 224
    :cond_8
    iget-object v7, p0, Lcpr;->b:Lcpp;

    .line 225
    .line 226
    invoke-virtual {v7, v3, v4}, Lcpp;->a(II)V

    .line 227
    .line 228
    .line 229
    iget-object v3, p0, Lcpr;->b:Lcpp;

    .line 230
    .line 231
    iget-object v4, v3, Lcpp;->c:Landroid/content/res/ColorStateList;

    .line 232
    .line 233
    iput-object v4, v3, Lcpp;->g:Landroid/content/res/ColorStateList;

    .line 234
    .line 235
    iget-object v4, v3, Lcpp;->d:Landroid/graphics/PorterDuff$Mode;

    .line 236
    .line 237
    iput-object v4, v3, Lcpp;->h:Landroid/graphics/PorterDuff$Mode;

    .line 238
    .line 239
    iget-object v4, v3, Lcpp;->b:Lcpo;

    .line 240
    .line 241
    invoke-virtual {v4}, Lcpo;->getRootAlpha()I

    .line 242
    .line 243
    .line 244
    move-result v4

    .line 245
    iput v4, v3, Lcpp;->i:I

    .line 246
    .line 247
    iget-boolean v4, v3, Lcpp;->e:Z

    .line 248
    .line 249
    iput-boolean v4, v3, Lcpp;->j:Z

    .line 250
    .line 251
    iput-boolean v2, v3, Lcpp;->k:Z

    .line 252
    .line 253
    :cond_9
    :goto_0
    iget-object p0, p0, Lcpr;->b:Lcpp;

    .line 254
    .line 255
    iget-object v2, p0, Lcpp;->b:Lcpo;

    .line 256
    .line 257
    invoke-virtual {v2}, Lcpo;->getRootAlpha()I

    .line 258
    .line 259
    .line 260
    move-result v2

    .line 261
    const/16 v3, 0xff

    .line 262
    .line 263
    const/4 v4, 0x0

    .line 264
    if-lt v2, v3, :cond_a

    .line 265
    .line 266
    if-nez v1, :cond_a

    .line 267
    .line 268
    move-object v1, v4

    .line 269
    goto :goto_1

    .line 270
    :cond_a
    iget-object v2, p0, Lcpp;->l:Landroid/graphics/Paint;

    .line 271
    .line 272
    if-nez v2, :cond_b

    .line 273
    .line 274
    new-instance v2, Landroid/graphics/Paint;

    .line 275
    .line 276
    invoke-direct {v2}, Landroid/graphics/Paint;-><init>()V

    .line 277
    .line 278
    .line 279
    iput-object v2, p0, Lcpp;->l:Landroid/graphics/Paint;

    .line 280
    .line 281
    iget-object v2, p0, Lcpp;->l:Landroid/graphics/Paint;

    .line 282
    .line 283
    invoke-virtual {v2, v6}, Landroid/graphics/Paint;->setFilterBitmap(Z)V

    .line 284
    .line 285
    .line 286
    :cond_b
    iget-object v2, p0, Lcpp;->l:Landroid/graphics/Paint;

    .line 287
    .line 288
    iget-object v3, p0, Lcpp;->b:Lcpo;

    .line 289
    .line 290
    invoke-virtual {v3}, Lcpo;->getRootAlpha()I

    .line 291
    .line 292
    .line 293
    move-result v3

    .line 294
    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 295
    .line 296
    .line 297
    iget-object v2, p0, Lcpp;->l:Landroid/graphics/Paint;

    .line 298
    .line 299
    invoke-virtual {v2, v1}, Landroid/graphics/Paint;->setColorFilter(Landroid/graphics/ColorFilter;)Landroid/graphics/ColorFilter;

    .line 300
    .line 301
    .line 302
    iget-object v1, p0, Lcpp;->l:Landroid/graphics/Paint;

    .line 303
    .line 304
    :goto_1
    iget-object p0, p0, Lcpp;->f:Landroid/graphics/Bitmap;

    .line 305
    .line 306
    invoke-virtual {p1, p0, v4, v0, v1}, Landroid/graphics/Canvas;->drawBitmap(Landroid/graphics/Bitmap;Landroid/graphics/Rect;Landroid/graphics/Rect;Landroid/graphics/Paint;)V

    .line 307
    .line 308
    .line 309
    invoke-virtual {p1, v5}, Landroid/graphics/Canvas;->restoreToCount(I)V

    .line 310
    .line 311
    .line 312
    :cond_c
    return-void
.end method

.method public final getAlpha()I
    .locals 1

    .line 1
    iget-object v0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->getAlpha()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object p0, p0, Lcpr;->b:Lcpp;

    .line 11
    .line 12
    iget-object p0, p0, Lcpp;->b:Lcpo;

    .line 13
    .line 14
    invoke-virtual {p0}, Lcpo;->getRootAlpha()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    :goto_0
    return p0
.end method

.method public final getChangingConfigurations()I
    .locals 1

    .line 1
    iget-object v0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->getChangingConfigurations()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-super {p0}, Lcpj;->getChangingConfigurations()I

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    iget-object p0, p0, Lcpr;->b:Lcpp;

    .line 15
    .line 16
    invoke-virtual {p0}, Lcpp;->getChangingConfigurations()I

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    or-int/2addr p0, v0

    .line 21
    :goto_0
    return p0
.end method

.method public final getColorFilter()Landroid/graphics/ColorFilter;
    .locals 1

    .line 1
    iget-object v0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->getColorFilter()Landroid/graphics/ColorFilter;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object p0, p0, Lcpr;->f:Landroid/graphics/ColorFilter;

    .line 11
    .line 12
    :goto_0
    return-object p0
.end method

.method public final getConstantState()Landroid/graphics/drawable/Drawable$ConstantState;
    .locals 2

    .line 1
    iget-object v0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    new-instance p0, Lcpq;

    .line 6
    .line 7
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->getConstantState()Landroid/graphics/drawable/Drawable$ConstantState;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-direct {p0, v0}, Lcpq;-><init>(Landroid/graphics/drawable/Drawable$ConstantState;)V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    iget-object v0, p0, Lcpr;->b:Lcpp;

    .line 16
    .line 17
    invoke-virtual {p0}, Lcpr;->getChangingConfigurations()I

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    iput v1, v0, Lcpp;->a:I

    .line 22
    .line 23
    iget-object p0, p0, Lcpr;->b:Lcpp;

    .line 24
    .line 25
    :goto_0
    return-object p0
.end method

.method public final getIntrinsicHeight()I
    .locals 1

    .line 1
    iget-object v0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->getIntrinsicHeight()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object p0, p0, Lcpr;->b:Lcpp;

    .line 11
    .line 12
    iget-object p0, p0, Lcpp;->b:Lcpo;

    .line 13
    .line 14
    iget p0, p0, Lcpo;->f:F

    .line 15
    .line 16
    float-to-int p0, p0

    .line 17
    :goto_0
    return p0
.end method

.method public final getIntrinsicWidth()I
    .locals 1

    .line 1
    iget-object v0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->getIntrinsicWidth()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object p0, p0, Lcpr;->b:Lcpp;

    .line 11
    .line 12
    iget-object p0, p0, Lcpp;->b:Lcpo;

    .line 13
    .line 14
    iget p0, p0, Lcpo;->e:F

    .line 15
    .line 16
    float-to-int p0, p0

    .line 17
    :goto_0
    return p0
.end method

.method public final getOpacity()I
    .locals 0

    .line 1
    iget-object p0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/graphics/drawable/Drawable;->getOpacity()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, -0x3

    .line 11
    :goto_0
    return p0
.end method

.method public final inflate(Landroid/content/res/Resources;Lorg/xmlpull/v1/XmlPullParser;Landroid/util/AttributeSet;)V
    .locals 1

    .line 924
    iget-object v0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    if-eqz v0, :cond_0

    invoke-virtual {v0, p1, p2, p3}, Landroid/graphics/drawable/Drawable;->inflate(Landroid/content/res/Resources;Lorg/xmlpull/v1/XmlPullParser;Landroid/util/AttributeSet;)V

    goto :goto_0

    :cond_0
    const/4 v0, 0x0

    .line 925
    invoke-virtual {p0, p1, p2, p3, v0}, Lcpr;->inflate(Landroid/content/res/Resources;Lorg/xmlpull/v1/XmlPullParser;Landroid/util/AttributeSet;Landroid/content/res/Resources$Theme;)V

    :goto_0
    return-void
.end method

.method public final inflate(Landroid/content/res/Resources;Lorg/xmlpull/v1/XmlPullParser;Landroid/util/AttributeSet;Landroid/content/res/Resources$Theme;)V
    .locals 22

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    move-object/from16 v3, p2

    .line 6
    .line 7
    move-object/from16 v4, p3

    .line 8
    .line 9
    move-object/from16 v5, p4

    .line 10
    .line 11
    iget-object v0, v1, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {v0, v2, v3, v4, v5}, Landroid/graphics/drawable/Drawable;->inflate(Landroid/content/res/Resources;Lorg/xmlpull/v1/XmlPullParser;Landroid/util/AttributeSet;Landroid/content/res/Resources$Theme;)V

    .line 16
    .line 17
    .line 18
    return-void

    .line 19
    :cond_0
    iget-object v6, v1, Lcpr;->b:Lcpp;

    .line 20
    .line 21
    new-instance v0, Lcpo;

    .line 22
    .line 23
    invoke-direct {v0}, Lcpo;-><init>()V

    .line 24
    .line 25
    .line 26
    iput-object v0, v6, Lcpp;->b:Lcpo;

    .line 27
    .line 28
    sget-object v0, Lcpb;->a:[I

    .line 29
    .line 30
    invoke-static {v2, v5, v4, v0}, Lbon;->D(Landroid/content/res/Resources;Landroid/content/res/Resources$Theme;Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    .line 31
    .line 32
    .line 33
    move-result-object v7

    .line 34
    iget-object v8, v1, Lcpr;->b:Lcpp;

    .line 35
    .line 36
    iget-object v9, v8, Lcpp;->b:Lcpo;

    .line 37
    .line 38
    const-string v0, "tintMode"

    .line 39
    .line 40
    const/4 v10, 0x6

    .line 41
    const/4 v11, -0x1

    .line 42
    invoke-static {v7, v3, v0, v10, v11}, Lbon;->B(Landroid/content/res/TypedArray;Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;II)I

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    sget-object v12, Landroid/graphics/PorterDuff$Mode;->SRC_IN:Landroid/graphics/PorterDuff$Mode;

    .line 47
    .line 48
    invoke-static {v0, v12}, La;->H(ILandroid/graphics/PorterDuff$Mode;)Landroid/graphics/PorterDuff$Mode;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    iput-object v0, v8, Lcpp;->d:Landroid/graphics/PorterDuff$Mode;

    .line 53
    .line 54
    const-string v0, "tint"

    .line 55
    .line 56
    invoke-static {v3, v0}, Lbon;->H(Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;)Z

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    const/4 v13, 0x0

    .line 61
    const/4 v14, 0x2

    .line 62
    const/4 v15, 0x1

    .line 63
    if-eqz v0, :cond_3

    .line 64
    .line 65
    new-instance v0, Landroid/util/TypedValue;

    .line 66
    .line 67
    invoke-direct {v0}, Landroid/util/TypedValue;-><init>()V

    .line 68
    .line 69
    .line 70
    invoke-virtual {v7, v15, v0}, Landroid/content/res/TypedArray;->getValue(ILandroid/util/TypedValue;)Z

    .line 71
    .line 72
    .line 73
    iget v10, v0, Landroid/util/TypedValue;->type:I

    .line 74
    .line 75
    if-eq v10, v14, :cond_2

    .line 76
    .line 77
    iget v10, v0, Landroid/util/TypedValue;->type:I

    .line 78
    .line 79
    const/16 v11, 0x1c

    .line 80
    .line 81
    if-lt v10, v11, :cond_1

    .line 82
    .line 83
    iget v10, v0, Landroid/util/TypedValue;->type:I

    .line 84
    .line 85
    const/16 v11, 0x1f

    .line 86
    .line 87
    if-gt v10, v11, :cond_1

    .line 88
    .line 89
    iget v0, v0, Landroid/util/TypedValue;->data:I

    .line 90
    .line 91
    invoke-static {v0}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    goto :goto_1

    .line 96
    :cond_1
    invoke-virtual {v7}, Landroid/content/res/TypedArray;->getResources()Landroid/content/res/Resources;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    invoke-virtual {v7, v15, v13}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 101
    .line 102
    .line 103
    move-result v10

    .line 104
    sget v11, Lbkp;->a:I

    .line 105
    .line 106
    :try_start_0
    invoke-virtual {v0, v10}, Landroid/content/res/Resources;->getXml(I)Landroid/content/res/XmlResourceParser;

    .line 107
    .line 108
    .line 109
    move-result-object v10

    .line 110
    invoke-static {v0, v10, v5}, Lbkp;->a(Landroid/content/res/Resources;Lorg/xmlpull/v1/XmlPullParser;Landroid/content/res/Resources$Theme;)Landroid/content/res/ColorStateList;

    .line 111
    .line 112
    .line 113
    move-result-object v0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 114
    goto :goto_1

    .line 115
    :catch_0
    move-exception v0

    .line 116
    const-string v10, "CSLCompat"

    .line 117
    .line 118
    const-string v11, "Failed to inflate ColorStateList."

    .line 119
    .line 120
    invoke-static {v10, v11, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 121
    .line 122
    .line 123
    goto :goto_0

    .line 124
    :cond_2
    new-instance v1, Ljava/lang/UnsupportedOperationException;

    .line 125
    .line 126
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 127
    .line 128
    .line 129
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object v0

    .line 133
    const-string v2, "Failed to resolve attribute at index 1: "

    .line 134
    .line 135
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    invoke-direct {v1, v0}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 140
    .line 141
    .line 142
    throw v1

    .line 143
    :cond_3
    :goto_0
    const/4 v0, 0x0

    .line 144
    :goto_1
    if-eqz v0, :cond_4

    .line 145
    .line 146
    iput-object v0, v8, Lcpp;->c:Landroid/content/res/ColorStateList;

    .line 147
    .line 148
    :cond_4
    iget-boolean v0, v8, Lcpp;->e:Z

    .line 149
    .line 150
    const-string v10, "autoMirrored"

    .line 151
    .line 152
    invoke-static {v3, v10}, Lbon;->H(Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;)Z

    .line 153
    .line 154
    .line 155
    move-result v10

    .line 156
    const/4 v11, 0x5

    .line 157
    if-eqz v10, :cond_5

    .line 158
    .line 159
    invoke-virtual {v7, v11, v0}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 160
    .line 161
    .line 162
    move-result v0

    .line 163
    :cond_5
    iput-boolean v0, v8, Lcpp;->e:Z

    .line 164
    .line 165
    iget v0, v9, Lcpo;->g:F

    .line 166
    .line 167
    const-string v8, "viewportWidth"

    .line 168
    .line 169
    const/4 v10, 0x7

    .line 170
    invoke-static {v7, v3, v8, v10, v0}, Lbon;->z(Landroid/content/res/TypedArray;Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;IF)F

    .line 171
    .line 172
    .line 173
    move-result v0

    .line 174
    iput v0, v9, Lcpo;->g:F

    .line 175
    .line 176
    iget v0, v9, Lcpo;->h:F

    .line 177
    .line 178
    const-string v8, "viewportHeight"

    .line 179
    .line 180
    const/16 v11, 0x8

    .line 181
    .line 182
    invoke-static {v7, v3, v8, v11, v0}, Lbon;->z(Landroid/content/res/TypedArray;Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;IF)F

    .line 183
    .line 184
    .line 185
    move-result v0

    .line 186
    iput v0, v9, Lcpo;->h:F

    .line 187
    .line 188
    iget v8, v9, Lcpo;->g:F

    .line 189
    .line 190
    const/16 v18, 0x0

    .line 191
    .line 192
    cmpg-float v8, v8, v18

    .line 193
    .line 194
    if-lez v8, :cond_23

    .line 195
    .line 196
    cmpg-float v0, v0, v18

    .line 197
    .line 198
    if-lez v0, :cond_22

    .line 199
    .line 200
    iget v0, v9, Lcpo;->e:F

    .line 201
    .line 202
    const/4 v8, 0x3

    .line 203
    invoke-virtual {v7, v8, v0}, Landroid/content/res/TypedArray;->getDimension(IF)F

    .line 204
    .line 205
    .line 206
    move-result v0

    .line 207
    iput v0, v9, Lcpo;->e:F

    .line 208
    .line 209
    iget v0, v9, Lcpo;->f:F

    .line 210
    .line 211
    invoke-virtual {v7, v14, v0}, Landroid/content/res/TypedArray;->getDimension(IF)F

    .line 212
    .line 213
    .line 214
    move-result v0

    .line 215
    iput v0, v9, Lcpo;->f:F

    .line 216
    .line 217
    iget v10, v9, Lcpo;->e:F

    .line 218
    .line 219
    cmpg-float v10, v10, v18

    .line 220
    .line 221
    if-lez v10, :cond_21

    .line 222
    .line 223
    cmpg-float v0, v0, v18

    .line 224
    .line 225
    if-lez v0, :cond_20

    .line 226
    .line 227
    invoke-virtual {v9}, Lcpo;->getAlpha()F

    .line 228
    .line 229
    .line 230
    move-result v0

    .line 231
    const-string v10, "alpha"

    .line 232
    .line 233
    const/4 v11, 0x4

    .line 234
    invoke-static {v7, v3, v10, v11, v0}, Lbon;->z(Landroid/content/res/TypedArray;Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;IF)F

    .line 235
    .line 236
    .line 237
    move-result v0

    .line 238
    invoke-virtual {v9, v0}, Lcpo;->setAlpha(F)V

    .line 239
    .line 240
    .line 241
    invoke-virtual {v7, v13}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 242
    .line 243
    .line 244
    move-result-object v0

    .line 245
    if-eqz v0, :cond_6

    .line 246
    .line 247
    iput-object v0, v9, Lcpo;->j:Ljava/lang/String;

    .line 248
    .line 249
    iget-object v10, v9, Lcpo;->l:Lazo;

    .line 250
    .line 251
    invoke-virtual {v10, v0, v9}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 252
    .line 253
    .line 254
    :cond_6
    invoke-virtual {v7}, Landroid/content/res/TypedArray;->recycle()V

    .line 255
    .line 256
    .line 257
    invoke-virtual {v1}, Lcpr;->getChangingConfigurations()I

    .line 258
    .line 259
    .line 260
    move-result v0

    .line 261
    iput v0, v6, Lcpp;->a:I

    .line 262
    .line 263
    iput-boolean v15, v6, Lcpp;->k:Z

    .line 264
    .line 265
    iget-object v0, v1, Lcpr;->b:Lcpp;

    .line 266
    .line 267
    iget-object v7, v0, Lcpp;->b:Lcpo;

    .line 268
    .line 269
    new-instance v9, Ljava/util/ArrayDeque;

    .line 270
    .line 271
    invoke-direct {v9}, Ljava/util/ArrayDeque;-><init>()V

    .line 272
    .line 273
    .line 274
    iget-object v10, v7, Lcpo;->d:Lcpm;

    .line 275
    .line 276
    invoke-virtual {v9, v10}, Ljava/util/ArrayDeque;->push(Ljava/lang/Object;)V

    .line 277
    .line 278
    .line 279
    invoke-interface {v3}, Lorg/xmlpull/v1/XmlPullParser;->getEventType()I

    .line 280
    .line 281
    .line 282
    move-result v10

    .line 283
    invoke-interface {v3}, Lorg/xmlpull/v1/XmlPullParser;->getDepth()I

    .line 284
    .line 285
    .line 286
    move-result v19

    .line 287
    add-int/lit8 v11, v19, 0x1

    .line 288
    .line 289
    move/from16 v19, v15

    .line 290
    .line 291
    :goto_2
    if-eq v10, v15, :cond_1e

    .line 292
    .line 293
    invoke-interface {v3}, Lorg/xmlpull/v1/XmlPullParser;->getDepth()I

    .line 294
    .line 295
    .line 296
    move-result v15

    .line 297
    if-ge v15, v11, :cond_7

    .line 298
    .line 299
    if-eq v10, v8, :cond_1e

    .line 300
    .line 301
    :cond_7
    const-string v15, "group"

    .line 302
    .line 303
    if-ne v10, v14, :cond_1c

    .line 304
    .line 305
    invoke-interface {v3}, Lorg/xmlpull/v1/XmlPullParser;->getName()Ljava/lang/String;

    .line 306
    .line 307
    .line 308
    move-result-object v10

    .line 309
    invoke-virtual {v9}, Ljava/util/ArrayDeque;->peek()Ljava/lang/Object;

    .line 310
    .line 311
    .line 312
    move-result-object v20

    .line 313
    move-object/from16 v8, v20

    .line 314
    .line 315
    check-cast v8, Lcpm;

    .line 316
    .line 317
    if-eqz v8, :cond_1a

    .line 318
    .line 319
    const-string v14, "path"

    .line 320
    .line 321
    invoke-virtual {v14, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 322
    .line 323
    .line 324
    move-result v14

    .line 325
    const-string v13, "fillType"

    .line 326
    .line 327
    const-string v12, "pathData"

    .line 328
    .line 329
    if-eqz v14, :cond_12

    .line 330
    .line 331
    new-instance v10, Lcpl;

    .line 332
    .line 333
    invoke-direct {v10}, Lcpl;-><init>()V

    .line 334
    .line 335
    .line 336
    sget-object v14, Lcpb;->c:[I

    .line 337
    .line 338
    invoke-static {v2, v5, v4, v14}, Lbon;->D(Landroid/content/res/Resources;Landroid/content/res/Resources$Theme;Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    .line 339
    .line 340
    .line 341
    move-result-object v14

    .line 342
    const/4 v15, 0x0

    .line 343
    iput-object v15, v10, Lcpl;->a:[I

    .line 344
    .line 345
    invoke-static {v3, v12}, Lbon;->H(Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;)Z

    .line 346
    .line 347
    .line 348
    move-result v12

    .line 349
    if-nez v12, :cond_8

    .line 350
    .line 351
    move/from16 v21, v11

    .line 352
    .line 353
    goto/16 :goto_5

    .line 354
    .line 355
    :cond_8
    const/4 v12, 0x0

    .line 356
    invoke-virtual {v14, v12}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 357
    .line 358
    .line 359
    move-result-object v15

    .line 360
    if-eqz v15, :cond_9

    .line 361
    .line 362
    iput-object v15, v10, Lcpl;->n:Ljava/lang/String;

    .line 363
    .line 364
    :cond_9
    const/4 v12, 0x2

    .line 365
    invoke-virtual {v14, v12}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 366
    .line 367
    .line 368
    move-result-object v15

    .line 369
    if-eqz v15, :cond_a

    .line 370
    .line 371
    invoke-static {v15}, Lbon;->w(Ljava/lang/String;)[Lbla;

    .line 372
    .line 373
    .line 374
    move-result-object v12

    .line 375
    iput-object v12, v10, Lcpl;->m:[Lbla;

    .line 376
    .line 377
    :cond_a
    const-string v12, "fillColor"

    .line 378
    .line 379
    const/4 v15, 0x1

    .line 380
    invoke-static {v14, v3, v5, v12, v15}, Lbon;->L(Landroid/content/res/TypedArray;Lorg/xmlpull/v1/XmlPullParser;Landroid/content/res/Resources$Theme;Ljava/lang/String;I)Lywd;

    .line 381
    .line 382
    .line 383
    move-result-object v12

    .line 384
    iput-object v12, v10, Lcpl;->l:Lywd;

    .line 385
    .line 386
    iget v12, v10, Lcpl;->d:F

    .line 387
    .line 388
    const-string v15, "fillAlpha"

    .line 389
    .line 390
    move/from16 v21, v11

    .line 391
    .line 392
    const/16 v11, 0xc

    .line 393
    .line 394
    invoke-static {v14, v3, v15, v11, v12}, Lbon;->z(Landroid/content/res/TypedArray;Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;IF)F

    .line 395
    .line 396
    .line 397
    move-result v11

    .line 398
    iput v11, v10, Lcpl;->d:F

    .line 399
    .line 400
    const-string v11, "strokeLineCap"

    .line 401
    .line 402
    const/16 v12, 0x8

    .line 403
    .line 404
    const/4 v15, -0x1

    .line 405
    invoke-static {v14, v3, v11, v12, v15}, Lbon;->B(Landroid/content/res/TypedArray;Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;II)I

    .line 406
    .line 407
    .line 408
    move-result v11

    .line 409
    iget-object v15, v10, Lcpl;->h:Landroid/graphics/Paint$Cap;

    .line 410
    .line 411
    if-eqz v11, :cond_c

    .line 412
    .line 413
    const/4 v12, 0x1

    .line 414
    if-eq v11, v12, :cond_b

    .line 415
    .line 416
    const/4 v12, 0x2

    .line 417
    if-ne v11, v12, :cond_d

    .line 418
    .line 419
    sget-object v15, Landroid/graphics/Paint$Cap;->SQUARE:Landroid/graphics/Paint$Cap;

    .line 420
    .line 421
    goto :goto_3

    .line 422
    :cond_b
    sget-object v15, Landroid/graphics/Paint$Cap;->ROUND:Landroid/graphics/Paint$Cap;

    .line 423
    .line 424
    goto :goto_3

    .line 425
    :cond_c
    sget-object v15, Landroid/graphics/Paint$Cap;->BUTT:Landroid/graphics/Paint$Cap;

    .line 426
    .line 427
    :cond_d
    :goto_3
    iput-object v15, v10, Lcpl;->h:Landroid/graphics/Paint$Cap;

    .line 428
    .line 429
    const-string v11, "strokeLineJoin"

    .line 430
    .line 431
    const/16 v12, 0x9

    .line 432
    .line 433
    const/4 v15, -0x1

    .line 434
    invoke-static {v14, v3, v11, v12, v15}, Lbon;->B(Landroid/content/res/TypedArray;Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;II)I

    .line 435
    .line 436
    .line 437
    move-result v11

    .line 438
    iget-object v12, v10, Lcpl;->i:Landroid/graphics/Paint$Join;

    .line 439
    .line 440
    if-eqz v11, :cond_f

    .line 441
    .line 442
    const/4 v15, 0x1

    .line 443
    if-eq v11, v15, :cond_e

    .line 444
    .line 445
    const/4 v15, 0x2

    .line 446
    if-ne v11, v15, :cond_10

    .line 447
    .line 448
    sget-object v12, Landroid/graphics/Paint$Join;->BEVEL:Landroid/graphics/Paint$Join;

    .line 449
    .line 450
    goto :goto_4

    .line 451
    :cond_e
    sget-object v12, Landroid/graphics/Paint$Join;->ROUND:Landroid/graphics/Paint$Join;

    .line 452
    .line 453
    goto :goto_4

    .line 454
    :cond_f
    sget-object v12, Landroid/graphics/Paint$Join;->MITER:Landroid/graphics/Paint$Join;

    .line 455
    .line 456
    :cond_10
    :goto_4
    iput-object v12, v10, Lcpl;->i:Landroid/graphics/Paint$Join;

    .line 457
    .line 458
    iget v11, v10, Lcpl;->j:F

    .line 459
    .line 460
    const-string v12, "strokeMiterLimit"

    .line 461
    .line 462
    const/16 v15, 0xa

    .line 463
    .line 464
    invoke-static {v14, v3, v12, v15, v11}, Lbon;->z(Landroid/content/res/TypedArray;Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;IF)F

    .line 465
    .line 466
    .line 467
    move-result v11

    .line 468
    iput v11, v10, Lcpl;->j:F

    .line 469
    .line 470
    const-string v11, "strokeColor"

    .line 471
    .line 472
    const/4 v12, 0x3

    .line 473
    invoke-static {v14, v3, v5, v11, v12}, Lbon;->L(Landroid/content/res/TypedArray;Lorg/xmlpull/v1/XmlPullParser;Landroid/content/res/Resources$Theme;Ljava/lang/String;I)Lywd;

    .line 474
    .line 475
    .line 476
    move-result-object v11

    .line 477
    iput-object v11, v10, Lcpl;->k:Lywd;

    .line 478
    .line 479
    iget v11, v10, Lcpl;->c:F

    .line 480
    .line 481
    const-string v12, "strokeAlpha"

    .line 482
    .line 483
    const/16 v15, 0xb

    .line 484
    .line 485
    invoke-static {v14, v3, v12, v15, v11}, Lbon;->z(Landroid/content/res/TypedArray;Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;IF)F

    .line 486
    .line 487
    .line 488
    move-result v11

    .line 489
    iput v11, v10, Lcpl;->c:F

    .line 490
    .line 491
    iget v11, v10, Lcpl;->b:F

    .line 492
    .line 493
    const-string v12, "strokeWidth"

    .line 494
    .line 495
    const/4 v15, 0x4

    .line 496
    invoke-static {v14, v3, v12, v15, v11}, Lbon;->z(Landroid/content/res/TypedArray;Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;IF)F

    .line 497
    .line 498
    .line 499
    move-result v11

    .line 500
    iput v11, v10, Lcpl;->b:F

    .line 501
    .line 502
    iget v11, v10, Lcpl;->f:F

    .line 503
    .line 504
    const-string v12, "trimPathEnd"

    .line 505
    .line 506
    const/4 v15, 0x6

    .line 507
    invoke-static {v14, v3, v12, v15, v11}, Lbon;->z(Landroid/content/res/TypedArray;Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;IF)F

    .line 508
    .line 509
    .line 510
    move-result v11

    .line 511
    iput v11, v10, Lcpl;->f:F

    .line 512
    .line 513
    iget v11, v10, Lcpl;->g:F

    .line 514
    .line 515
    const-string v12, "trimPathOffset"

    .line 516
    .line 517
    const/4 v15, 0x7

    .line 518
    invoke-static {v14, v3, v12, v15, v11}, Lbon;->z(Landroid/content/res/TypedArray;Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;IF)F

    .line 519
    .line 520
    .line 521
    move-result v11

    .line 522
    iput v11, v10, Lcpl;->g:F

    .line 523
    .line 524
    iget v11, v10, Lcpl;->e:F

    .line 525
    .line 526
    const-string v12, "trimPathStart"

    .line 527
    .line 528
    const/4 v15, 0x5

    .line 529
    invoke-static {v14, v3, v12, v15, v11}, Lbon;->z(Landroid/content/res/TypedArray;Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;IF)F

    .line 530
    .line 531
    .line 532
    move-result v11

    .line 533
    iput v11, v10, Lcpl;->e:F

    .line 534
    .line 535
    iget v11, v10, Lcpl;->o:I

    .line 536
    .line 537
    const/16 v12, 0xd

    .line 538
    .line 539
    invoke-static {v14, v3, v13, v12, v11}, Lbon;->B(Landroid/content/res/TypedArray;Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;II)I

    .line 540
    .line 541
    .line 542
    move-result v11

    .line 543
    iput v11, v10, Lcpl;->o:I

    .line 544
    .line 545
    :goto_5
    invoke-virtual {v14}, Landroid/content/res/TypedArray;->recycle()V

    .line 546
    .line 547
    .line 548
    iget-object v8, v8, Lcpm;->b:Ljava/util/ArrayList;

    .line 549
    .line 550
    invoke-virtual {v8, v10}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 551
    .line 552
    .line 553
    invoke-virtual {v10}, Lcpn;->getPathName()Ljava/lang/String;

    .line 554
    .line 555
    .line 556
    move-result-object v8

    .line 557
    if-eqz v8, :cond_11

    .line 558
    .line 559
    iget-object v8, v7, Lcpo;->l:Lazo;

    .line 560
    .line 561
    invoke-virtual {v10}, Lcpn;->getPathName()Ljava/lang/String;

    .line 562
    .line 563
    .line 564
    move-result-object v11

    .line 565
    invoke-virtual {v8, v11, v10}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 566
    .line 567
    .line 568
    :cond_11
    iget v8, v0, Lcpp;->a:I

    .line 569
    .line 570
    const/4 v8, 0x3

    .line 571
    const/16 v19, 0x0

    .line 572
    .line 573
    goto/16 :goto_7

    .line 574
    .line 575
    :cond_12
    move/from16 v21, v11

    .line 576
    .line 577
    const-string v11, "clip-path"

    .line 578
    .line 579
    invoke-virtual {v11, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 580
    .line 581
    .line 582
    move-result v11

    .line 583
    if-eqz v11, :cond_17

    .line 584
    .line 585
    new-instance v10, Lcpk;

    .line 586
    .line 587
    invoke-direct {v10}, Lcpn;-><init>()V

    .line 588
    .line 589
    .line 590
    invoke-static {v3, v12}, Lbon;->H(Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;)Z

    .line 591
    .line 592
    .line 593
    move-result v11

    .line 594
    if-eqz v11, :cond_15

    .line 595
    .line 596
    sget-object v11, Lcpb;->d:[I

    .line 597
    .line 598
    invoke-static {v2, v5, v4, v11}, Lbon;->D(Landroid/content/res/Resources;Landroid/content/res/Resources$Theme;Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    .line 599
    .line 600
    .line 601
    move-result-object v11

    .line 602
    const/4 v12, 0x0

    .line 603
    invoke-virtual {v11, v12}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 604
    .line 605
    .line 606
    move-result-object v14

    .line 607
    if-eqz v14, :cond_13

    .line 608
    .line 609
    iput-object v14, v10, Lcpk;->n:Ljava/lang/String;

    .line 610
    .line 611
    :cond_13
    const/4 v15, 0x1

    .line 612
    invoke-virtual {v11, v15}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 613
    .line 614
    .line 615
    move-result-object v14

    .line 616
    if-eqz v14, :cond_14

    .line 617
    .line 618
    invoke-static {v14}, Lbon;->w(Ljava/lang/String;)[Lbla;

    .line 619
    .line 620
    .line 621
    move-result-object v14

    .line 622
    iput-object v14, v10, Lcpk;->m:[Lbla;

    .line 623
    .line 624
    :cond_14
    const/4 v15, 0x2

    .line 625
    invoke-static {v11, v3, v13, v15, v12}, Lbon;->B(Landroid/content/res/TypedArray;Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;II)I

    .line 626
    .line 627
    .line 628
    move-result v13

    .line 629
    iput v13, v10, Lcpk;->o:I

    .line 630
    .line 631
    invoke-virtual {v11}, Landroid/content/res/TypedArray;->recycle()V

    .line 632
    .line 633
    .line 634
    :cond_15
    iget-object v8, v8, Lcpm;->b:Ljava/util/ArrayList;

    .line 635
    .line 636
    invoke-virtual {v8, v10}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 637
    .line 638
    .line 639
    invoke-virtual {v10}, Lcpn;->getPathName()Ljava/lang/String;

    .line 640
    .line 641
    .line 642
    move-result-object v8

    .line 643
    if-eqz v8, :cond_16

    .line 644
    .line 645
    iget-object v8, v7, Lcpo;->l:Lazo;

    .line 646
    .line 647
    invoke-virtual {v10}, Lcpn;->getPathName()Ljava/lang/String;

    .line 648
    .line 649
    .line 650
    move-result-object v11

    .line 651
    invoke-virtual {v8, v11, v10}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 652
    .line 653
    .line 654
    :cond_16
    iget v8, v0, Lcpp;->a:I

    .line 655
    .line 656
    goto/16 :goto_6

    .line 657
    .line 658
    :cond_17
    invoke-virtual {v15, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 659
    .line 660
    .line 661
    move-result v10

    .line 662
    if-eqz v10, :cond_1b

    .line 663
    .line 664
    new-instance v10, Lcpm;

    .line 665
    .line 666
    invoke-direct {v10}, Lcpm;-><init>()V

    .line 667
    .line 668
    .line 669
    sget-object v11, Lcpb;->b:[I

    .line 670
    .line 671
    invoke-static {v2, v5, v4, v11}, Lbon;->D(Landroid/content/res/Resources;Landroid/content/res/Resources$Theme;Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    .line 672
    .line 673
    .line 674
    move-result-object v11

    .line 675
    const/4 v12, 0x0

    .line 676
    iput-object v12, v10, Lcpm;->l:[I

    .line 677
    .line 678
    iget v13, v10, Lcpm;->c:F

    .line 679
    .line 680
    const-string v14, "rotation"

    .line 681
    .line 682
    const/4 v15, 0x5

    .line 683
    invoke-static {v11, v3, v14, v15, v13}, Lbon;->z(Landroid/content/res/TypedArray;Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;IF)F

    .line 684
    .line 685
    .line 686
    move-result v13

    .line 687
    iput v13, v10, Lcpm;->c:F

    .line 688
    .line 689
    iget v13, v10, Lcpm;->d:F

    .line 690
    .line 691
    const/4 v14, 0x1

    .line 692
    invoke-virtual {v11, v14, v13}, Landroid/content/res/TypedArray;->getFloat(IF)F

    .line 693
    .line 694
    .line 695
    move-result v13

    .line 696
    iput v13, v10, Lcpm;->d:F

    .line 697
    .line 698
    iget v13, v10, Lcpm;->e:F

    .line 699
    .line 700
    const/4 v12, 0x2

    .line 701
    invoke-virtual {v11, v12, v13}, Landroid/content/res/TypedArray;->getFloat(IF)F

    .line 702
    .line 703
    .line 704
    move-result v13

    .line 705
    iput v13, v10, Lcpm;->e:F

    .line 706
    .line 707
    iget v13, v10, Lcpm;->f:F

    .line 708
    .line 709
    const-string v12, "scaleX"

    .line 710
    .line 711
    const/4 v14, 0x3

    .line 712
    invoke-static {v11, v3, v12, v14, v13}, Lbon;->z(Landroid/content/res/TypedArray;Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;IF)F

    .line 713
    .line 714
    .line 715
    move-result v12

    .line 716
    iput v12, v10, Lcpm;->f:F

    .line 717
    .line 718
    iget v12, v10, Lcpm;->g:F

    .line 719
    .line 720
    const-string v13, "scaleY"

    .line 721
    .line 722
    const/4 v14, 0x4

    .line 723
    invoke-static {v11, v3, v13, v14, v12}, Lbon;->z(Landroid/content/res/TypedArray;Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;IF)F

    .line 724
    .line 725
    .line 726
    move-result v12

    .line 727
    iput v12, v10, Lcpm;->g:F

    .line 728
    .line 729
    iget v12, v10, Lcpm;->h:F

    .line 730
    .line 731
    const-string v13, "translateX"

    .line 732
    .line 733
    const/4 v14, 0x6

    .line 734
    invoke-static {v11, v3, v13, v14, v12}, Lbon;->z(Landroid/content/res/TypedArray;Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;IF)F

    .line 735
    .line 736
    .line 737
    move-result v12

    .line 738
    iput v12, v10, Lcpm;->h:F

    .line 739
    .line 740
    iget v12, v10, Lcpm;->i:F

    .line 741
    .line 742
    const-string v13, "translateY"

    .line 743
    .line 744
    const/4 v14, 0x7

    .line 745
    invoke-static {v11, v3, v13, v14, v12}, Lbon;->z(Landroid/content/res/TypedArray;Lorg/xmlpull/v1/XmlPullParser;Ljava/lang/String;IF)F

    .line 746
    .line 747
    .line 748
    move-result v12

    .line 749
    iput v12, v10, Lcpm;->i:F

    .line 750
    .line 751
    const/4 v12, 0x0

    .line 752
    invoke-virtual {v11, v12}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 753
    .line 754
    .line 755
    move-result-object v13

    .line 756
    if-eqz v13, :cond_18

    .line 757
    .line 758
    iput-object v13, v10, Lcpm;->m:Ljava/lang/String;

    .line 759
    .line 760
    :cond_18
    invoke-virtual {v10}, Lcpm;->s()V

    .line 761
    .line 762
    .line 763
    invoke-virtual {v11}, Landroid/content/res/TypedArray;->recycle()V

    .line 764
    .line 765
    .line 766
    iget-object v8, v8, Lcpm;->b:Ljava/util/ArrayList;

    .line 767
    .line 768
    invoke-virtual {v8, v10}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 769
    .line 770
    .line 771
    invoke-virtual {v9, v10}, Ljava/util/ArrayDeque;->push(Ljava/lang/Object;)V

    .line 772
    .line 773
    .line 774
    invoke-virtual {v10}, Lcpm;->getGroupName()Ljava/lang/String;

    .line 775
    .line 776
    .line 777
    move-result-object v8

    .line 778
    if-eqz v8, :cond_19

    .line 779
    .line 780
    iget-object v8, v7, Lcpo;->l:Lazo;

    .line 781
    .line 782
    invoke-virtual {v10}, Lcpm;->getGroupName()Ljava/lang/String;

    .line 783
    .line 784
    .line 785
    move-result-object v11

    .line 786
    invoke-virtual {v8, v11, v10}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 787
    .line 788
    .line 789
    :cond_19
    iget v8, v0, Lcpp;->a:I

    .line 790
    .line 791
    goto :goto_6

    .line 792
    :cond_1a
    move/from16 v21, v11

    .line 793
    .line 794
    :cond_1b
    :goto_6
    const/4 v8, 0x3

    .line 795
    goto :goto_7

    .line 796
    :cond_1c
    move/from16 v21, v11

    .line 797
    .line 798
    if-ne v10, v8, :cond_1d

    .line 799
    .line 800
    invoke-interface {v3}, Lorg/xmlpull/v1/XmlPullParser;->getName()Ljava/lang/String;

    .line 801
    .line 802
    .line 803
    move-result-object v10

    .line 804
    invoke-virtual {v15, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 805
    .line 806
    .line 807
    move-result v10

    .line 808
    if-eqz v10, :cond_1d

    .line 809
    .line 810
    invoke-virtual {v9}, Ljava/util/ArrayDeque;->pop()Ljava/lang/Object;

    .line 811
    .line 812
    .line 813
    :cond_1d
    :goto_7
    invoke-interface {v3}, Lorg/xmlpull/v1/XmlPullParser;->next()I

    .line 814
    .line 815
    .line 816
    move-result v10

    .line 817
    move/from16 v11, v21

    .line 818
    .line 819
    const/4 v14, 0x2

    .line 820
    const/4 v15, 0x1

    .line 821
    goto/16 :goto_2

    .line 822
    .line 823
    :cond_1e
    if-nez v19, :cond_1f

    .line 824
    .line 825
    iget-object v0, v6, Lcpp;->c:Landroid/content/res/ColorStateList;

    .line 826
    .line 827
    iget-object v2, v6, Lcpp;->d:Landroid/graphics/PorterDuff$Mode;

    .line 828
    .line 829
    invoke-virtual {v1, v0, v2}, Lcpr;->c(Landroid/content/res/ColorStateList;Landroid/graphics/PorterDuff$Mode;)Landroid/graphics/PorterDuffColorFilter;

    .line 830
    .line 831
    .line 832
    move-result-object v0

    .line 833
    iput-object v0, v1, Lcpr;->d:Landroid/graphics/PorterDuffColorFilter;

    .line 834
    .line 835
    return-void

    .line 836
    :cond_1f
    new-instance v0, Lorg/xmlpull/v1/XmlPullParserException;

    .line 837
    .line 838
    const-string v1, "no path defined"

    .line 839
    .line 840
    invoke-direct {v0, v1}, Lorg/xmlpull/v1/XmlPullParserException;-><init>(Ljava/lang/String;)V

    .line 841
    .line 842
    .line 843
    throw v0

    .line 844
    :cond_20
    new-instance v0, Lorg/xmlpull/v1/XmlPullParserException;

    .line 845
    .line 846
    invoke-virtual {v7}, Landroid/content/res/TypedArray;->getPositionDescription()Ljava/lang/String;

    .line 847
    .line 848
    .line 849
    move-result-object v1

    .line 850
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 851
    .line 852
    .line 853
    move-result-object v1

    .line 854
    const-string v2, "<vector> tag requires height > 0"

    .line 855
    .line 856
    invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 857
    .line 858
    .line 859
    move-result-object v1

    .line 860
    invoke-direct {v0, v1}, Lorg/xmlpull/v1/XmlPullParserException;-><init>(Ljava/lang/String;)V

    .line 861
    .line 862
    .line 863
    throw v0

    .line 864
    :cond_21
    new-instance v0, Lorg/xmlpull/v1/XmlPullParserException;

    .line 865
    .line 866
    invoke-virtual {v7}, Landroid/content/res/TypedArray;->getPositionDescription()Ljava/lang/String;

    .line 867
    .line 868
    .line 869
    move-result-object v1

    .line 870
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 871
    .line 872
    .line 873
    move-result-object v1

    .line 874
    const-string v2, "<vector> tag requires width > 0"

    .line 875
    .line 876
    invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 877
    .line 878
    .line 879
    move-result-object v1

    .line 880
    invoke-direct {v0, v1}, Lorg/xmlpull/v1/XmlPullParserException;-><init>(Ljava/lang/String;)V

    .line 881
    .line 882
    .line 883
    throw v0

    .line 884
    :cond_22
    new-instance v0, Lorg/xmlpull/v1/XmlPullParserException;

    .line 885
    .line 886
    invoke-virtual {v7}, Landroid/content/res/TypedArray;->getPositionDescription()Ljava/lang/String;

    .line 887
    .line 888
    .line 889
    move-result-object v1

    .line 890
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 891
    .line 892
    .line 893
    move-result-object v1

    .line 894
    const-string v2, "<vector> tag requires viewportHeight > 0"

    .line 895
    .line 896
    invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 897
    .line 898
    .line 899
    move-result-object v1

    .line 900
    invoke-direct {v0, v1}, Lorg/xmlpull/v1/XmlPullParserException;-><init>(Ljava/lang/String;)V

    .line 901
    .line 902
    .line 903
    throw v0

    .line 904
    :cond_23
    new-instance v0, Lorg/xmlpull/v1/XmlPullParserException;

    .line 905
    .line 906
    invoke-virtual {v7}, Landroid/content/res/TypedArray;->getPositionDescription()Ljava/lang/String;

    .line 907
    .line 908
    .line 909
    move-result-object v1

    .line 910
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 911
    .line 912
    .line 913
    move-result-object v1

    .line 914
    const-string v2, "<vector> tag requires viewportWidth > 0"

    .line 915
    .line 916
    invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 917
    .line 918
    .line 919
    move-result-object v1

    .line 920
    invoke-direct {v0, v1}, Lorg/xmlpull/v1/XmlPullParserException;-><init>(Ljava/lang/String;)V

    .line 921
    .line 922
    .line 923
    throw v0
.end method

.method public final invalidateSelf()V
    .locals 1

    .line 1
    iget-object v0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->invalidateSelf()V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    invoke-super {p0}, Lcpj;->invalidateSelf()V

    .line 10
    .line 11
    .line 12
    :goto_0
    return-void
.end method

.method public final isAutoMirrored()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->isAutoMirrored()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object p0, p0, Lcpr;->b:Lcpp;

    .line 11
    .line 12
    iget-boolean p0, p0, Lcpp;->e:Z

    .line 13
    .line 14
    :goto_0
    return p0
.end method

.method public final isStateful()Z
    .locals 3

    .line 1
    iget-object v0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->isStateful()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-super {p0}, Lcpj;->isStateful()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    const/4 v1, 0x1

    .line 15
    if-nez v0, :cond_2

    .line 16
    .line 17
    iget-object v0, p0, Lcpr;->b:Lcpp;

    .line 18
    .line 19
    const/4 v2, 0x0

    .line 20
    if-eqz v0, :cond_1

    .line 21
    .line 22
    invoke-virtual {v0}, Lcpp;->b()Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-nez v0, :cond_2

    .line 27
    .line 28
    iget-object p0, p0, Lcpr;->b:Lcpp;

    .line 29
    .line 30
    iget-object p0, p0, Lcpp;->c:Landroid/content/res/ColorStateList;

    .line 31
    .line 32
    if-eqz p0, :cond_1

    .line 33
    .line 34
    invoke-virtual {p0}, Landroid/content/res/ColorStateList;->isStateful()Z

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    if-nez p0, :cond_2

    .line 39
    .line 40
    :cond_1
    move p0, v2

    .line 41
    goto :goto_0

    .line 42
    :cond_2
    move p0, v1

    .line 43
    :goto_0
    return p0
.end method

.method public final mutate()Landroid/graphics/drawable/Drawable;
    .locals 2

    .line 1
    iget-object v0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-boolean v0, p0, Lcpr;->g:Z

    .line 10
    .line 11
    if-nez v0, :cond_1

    .line 12
    .line 13
    invoke-super {p0}, Lcpj;->mutate()Landroid/graphics/drawable/Drawable;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    if-ne v0, p0, :cond_1

    .line 18
    .line 19
    new-instance v0, Lcpp;

    .line 20
    .line 21
    iget-object v1, p0, Lcpr;->b:Lcpp;

    .line 22
    .line 23
    invoke-direct {v0, v1}, Lcpp;-><init>(Lcpp;)V

    .line 24
    .line 25
    .line 26
    iput-object v0, p0, Lcpr;->b:Lcpp;

    .line 27
    .line 28
    const/4 v0, 0x1

    .line 29
    iput-boolean v0, p0, Lcpr;->g:Z

    .line 30
    .line 31
    :cond_1
    :goto_0
    return-object p0
.end method

.method protected final onBoundsChange(Landroid/graphics/Rect;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Landroid/graphics/drawable/Drawable;->setBounds(Landroid/graphics/Rect;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method protected final onStateChange([I)Z
    .locals 5

    .line 1
    iget-object v0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Landroid/graphics/drawable/Drawable;->setState([I)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object v0, p0, Lcpr;->b:Lcpp;

    .line 11
    .line 12
    iget-object v1, v0, Lcpp;->c:Landroid/content/res/ColorStateList;

    .line 13
    .line 14
    const/4 v2, 0x1

    .line 15
    const/4 v3, 0x0

    .line 16
    if-eqz v1, :cond_1

    .line 17
    .line 18
    iget-object v4, v0, Lcpp;->d:Landroid/graphics/PorterDuff$Mode;

    .line 19
    .line 20
    if-eqz v4, :cond_1

    .line 21
    .line 22
    invoke-virtual {p0, v1, v4}, Lcpr;->c(Landroid/content/res/ColorStateList;Landroid/graphics/PorterDuff$Mode;)Landroid/graphics/PorterDuffColorFilter;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    iput-object v1, p0, Lcpr;->d:Landroid/graphics/PorterDuffColorFilter;

    .line 27
    .line 28
    invoke-virtual {p0}, Lcpr;->invalidateSelf()V

    .line 29
    .line 30
    .line 31
    move v3, v2

    .line 32
    :cond_1
    invoke-virtual {v0}, Lcpp;->b()Z

    .line 33
    .line 34
    .line 35
    move-result v1

    .line 36
    if-eqz v1, :cond_2

    .line 37
    .line 38
    iget-object v1, v0, Lcpp;->b:Lcpo;

    .line 39
    .line 40
    iget-object v1, v1, Lcpo;->d:Lcpm;

    .line 41
    .line 42
    invoke-virtual {v1, p1}, Lbrq;->q([I)Z

    .line 43
    .line 44
    .line 45
    move-result p1

    .line 46
    iget-boolean v1, v0, Lcpp;->k:Z

    .line 47
    .line 48
    or-int/2addr v1, p1

    .line 49
    iput-boolean v1, v0, Lcpp;->k:Z

    .line 50
    .line 51
    if-eqz p1, :cond_2

    .line 52
    .line 53
    invoke-virtual {p0}, Lcpr;->invalidateSelf()V

    .line 54
    .line 55
    .line 56
    move p0, v2

    .line 57
    goto :goto_0

    .line 58
    :cond_2
    move p0, v3

    .line 59
    :goto_0
    return p0
.end method

.method public final scheduleSelf(Ljava/lang/Runnable;J)V
    .locals 1

    .line 1
    iget-object v0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p1, p2, p3}, Landroid/graphics/drawable/Drawable;->scheduleSelf(Ljava/lang/Runnable;J)V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    invoke-super {p0, p1, p2, p3}, Lcpj;->scheduleSelf(Ljava/lang/Runnable;J)V

    .line 10
    .line 11
    .line 12
    :goto_0
    return-void
.end method

.method public final setAlpha(I)V
    .locals 1

    .line 1
    iget-object v0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Landroid/graphics/drawable/Drawable;->setAlpha(I)V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object v0, p0, Lcpr;->b:Lcpp;

    .line 10
    .line 11
    iget-object v0, v0, Lcpp;->b:Lcpo;

    .line 12
    .line 13
    invoke-virtual {v0}, Lcpo;->getRootAlpha()I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eq v0, p1, :cond_1

    .line 18
    .line 19
    iget-object v0, p0, Lcpr;->b:Lcpp;

    .line 20
    .line 21
    iget-object v0, v0, Lcpp;->b:Lcpo;

    .line 22
    .line 23
    invoke-virtual {v0, p1}, Lcpo;->setRootAlpha(I)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p0}, Lcpr;->invalidateSelf()V

    .line 27
    .line 28
    .line 29
    :cond_1
    :goto_0
    return-void
.end method

.method public final setAutoMirrored(Z)V
    .locals 1

    .line 1
    iget-object v0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Landroid/graphics/drawable/Drawable;->setAutoMirrored(Z)V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object p0, p0, Lcpr;->b:Lcpp;

    .line 10
    .line 11
    iput-boolean p1, p0, Lcpp;->e:Z

    .line 12
    .line 13
    :goto_0
    return-void
.end method

.method public final setColorFilter(Landroid/graphics/ColorFilter;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Landroid/graphics/drawable/Drawable;->setColorFilter(Landroid/graphics/ColorFilter;)V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iput-object p1, p0, Lcpr;->f:Landroid/graphics/ColorFilter;

    .line 10
    .line 11
    invoke-virtual {p0}, Lcpr;->invalidateSelf()V

    .line 12
    .line 13
    .line 14
    :goto_0
    return-void
.end method

.method public final setTint(I)V
    .locals 1

    .line 1
    iget-object v0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Landroid/graphics/drawable/Drawable;->setTint(I)V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    invoke-static {p1}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    invoke-virtual {p0, p1}, Lcpr;->setTintList(Landroid/content/res/ColorStateList;)V

    .line 14
    .line 15
    .line 16
    :goto_0
    return-void
.end method

.method public final setTintList(Landroid/content/res/ColorStateList;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Landroid/graphics/drawable/Drawable;->setTintList(Landroid/content/res/ColorStateList;)V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object v0, p0, Lcpr;->b:Lcpp;

    .line 10
    .line 11
    iget-object v1, v0, Lcpp;->c:Landroid/content/res/ColorStateList;

    .line 12
    .line 13
    if-eq v1, p1, :cond_1

    .line 14
    .line 15
    iput-object p1, v0, Lcpp;->c:Landroid/content/res/ColorStateList;

    .line 16
    .line 17
    iget-object v0, v0, Lcpp;->d:Landroid/graphics/PorterDuff$Mode;

    .line 18
    .line 19
    invoke-virtual {p0, p1, v0}, Lcpr;->c(Landroid/content/res/ColorStateList;Landroid/graphics/PorterDuff$Mode;)Landroid/graphics/PorterDuffColorFilter;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    iput-object p1, p0, Lcpr;->d:Landroid/graphics/PorterDuffColorFilter;

    .line 24
    .line 25
    invoke-virtual {p0}, Lcpr;->invalidateSelf()V

    .line 26
    .line 27
    .line 28
    :cond_1
    :goto_0
    return-void
.end method

.method public final setTintMode(Landroid/graphics/PorterDuff$Mode;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Landroid/graphics/drawable/Drawable;->setTintMode(Landroid/graphics/PorterDuff$Mode;)V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object v0, p0, Lcpr;->b:Lcpp;

    .line 10
    .line 11
    iget-object v1, v0, Lcpp;->d:Landroid/graphics/PorterDuff$Mode;

    .line 12
    .line 13
    if-eq v1, p1, :cond_1

    .line 14
    .line 15
    iput-object p1, v0, Lcpp;->d:Landroid/graphics/PorterDuff$Mode;

    .line 16
    .line 17
    iget-object v0, v0, Lcpp;->c:Landroid/content/res/ColorStateList;

    .line 18
    .line 19
    invoke-virtual {p0, v0, p1}, Lcpr;->c(Landroid/content/res/ColorStateList;Landroid/graphics/PorterDuff$Mode;)Landroid/graphics/PorterDuffColorFilter;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    iput-object p1, p0, Lcpr;->d:Landroid/graphics/PorterDuffColorFilter;

    .line 24
    .line 25
    invoke-virtual {p0}, Lcpr;->invalidateSelf()V

    .line 26
    .line 27
    .line 28
    :cond_1
    :goto_0
    return-void
.end method

.method public final setVisible(ZZ)Z
    .locals 1

    .line 1
    iget-object v0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p1, p2}, Landroid/graphics/drawable/Drawable;->setVisible(ZZ)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-super {p0, p1, p2}, Lcpj;->setVisible(ZZ)Z

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    :goto_0
    return p0
.end method

.method public final unscheduleSelf(Ljava/lang/Runnable;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lcpr;->e:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Landroid/graphics/drawable/Drawable;->unscheduleSelf(Ljava/lang/Runnable;)V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    invoke-super {p0, p1}, Lcpj;->unscheduleSelf(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    :goto_0
    return-void
.end method
