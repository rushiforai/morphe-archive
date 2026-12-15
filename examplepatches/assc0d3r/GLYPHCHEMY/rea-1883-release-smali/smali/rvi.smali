.class final Lrvi;
.super Landroid/graphics/drawable/DrawableWrapper;
.source "PG"


# static fields
.field public static final synthetic i:I

.field private static final j:Lxhg;


# instance fields
.field public final a:Landroid/graphics/drawable/GradientDrawable;

.field public b:Lrvh;

.field public c:I

.field public d:I

.field public e:Lruq;

.field public f:Ljava/lang/Float;

.field public g:Ljava/lang/Float;

.field public h:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/theme/inflater/property/TranslucentKeytopDrawable"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lrvi;->j:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 3

    .line 1
    new-instance v0, Landroid/graphics/drawable/GradientDrawable;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/graphics/drawable/GradientDrawable;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0, v0}, Landroid/graphics/drawable/DrawableWrapper;-><init>(Landroid/graphics/drawable/Drawable;)V

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x1

    .line 10
    iput v0, p0, Lrvi;->c:I

    .line 11
    .line 12
    new-instance v1, Lruq;

    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    invoke-direct {v1, v2}, Lruq;-><init>(F)V

    .line 16
    .line 17
    .line 18
    iput-object v1, p0, Lrvi;->e:Lruq;

    .line 19
    .line 20
    const/4 v1, 0x0

    .line 21
    iput-object v1, p0, Lrvi;->f:Ljava/lang/Float;

    .line 22
    .line 23
    iput-object v1, p0, Lrvi;->g:Ljava/lang/Float;

    .line 24
    .line 25
    iput-boolean v0, p0, Lrvi;->h:Z

    .line 26
    .line 27
    invoke-virtual {p0}, Lrvi;->getDrawable()Landroid/graphics/drawable/Drawable;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    check-cast v0, Landroid/graphics/drawable/GradientDrawable;

    .line 32
    .line 33
    iput-object v0, p0, Lrvi;->a:Landroid/graphics/drawable/GradientDrawable;

    .line 34
    .line 35
    const/high16 p0, -0x1000000

    .line 36
    .line 37
    invoke-virtual {v0, p0}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V

    .line 38
    .line 39
    .line 40
    return-void
.end method

.method private final b()F
    .locals 2

    .line 1
    invoke-virtual {p0}, Lrvi;->getBounds()Landroid/graphics/Rect;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    iget v1, p0, Lrvi;->d:I

    .line 10
    .line 11
    add-int/2addr v0, v1

    .line 12
    iget p0, p0, Lrvi;->c:I

    .line 13
    .line 14
    int-to-float p0, p0

    .line 15
    int-to-float v1, v1

    .line 16
    int-to-float v0, v0

    .line 17
    div-float/2addr v0, p0

    .line 18
    sub-float/2addr v0, v1

    .line 19
    return v0
.end method

.method private static c(Landroid/content/res/ColorStateList;[I)I
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const/high16 p0, -0x1000000

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    invoke-virtual {p0}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    invoke-virtual {p0, p1, v0}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    :goto_0
    return p0
.end method


# virtual methods
.method final a()V
    .locals 9

    .line 1
    iget-boolean v0, p0, Lrvi;->h:Z

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    iput-boolean v0, p0, Lrvi;->h:Z

    .line 7
    .line 8
    iget-object v1, p0, Lrvi;->f:Ljava/lang/Float;

    .line 9
    .line 10
    const/high16 v2, 0x40000000    # 2.0f

    .line 11
    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    iget-object v1, p0, Lrvi;->g:Ljava/lang/Float;

    .line 15
    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    invoke-virtual {p0}, Lrvi;->getBounds()Landroid/graphics/Rect;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    invoke-virtual {v1}, Landroid/graphics/Rect;->width()I

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    int-to-float v1, v1

    .line 27
    invoke-direct {p0}, Lrvi;->b()F

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    iget-object v4, p0, Lrvi;->f:Ljava/lang/Float;

    .line 32
    .line 33
    invoke-virtual {v4}, Ljava/lang/Float;->floatValue()F

    .line 34
    .line 35
    .line 36
    move-result v4

    .line 37
    const/high16 v5, 0x3f000000    # 0.5f

    .line 38
    .line 39
    invoke-static {v5, v4}, Ljava/lang/Math;->min(FF)F

    .line 40
    .line 41
    .line 42
    move-result v4

    .line 43
    mul-float/2addr v4, v1

    .line 44
    iget-object v6, p0, Lrvi;->g:Ljava/lang/Float;

    .line 45
    .line 46
    invoke-virtual {v6}, Ljava/lang/Float;->floatValue()F

    .line 47
    .line 48
    .line 49
    move-result v6

    .line 50
    invoke-static {v5, v6}, Ljava/lang/Math;->min(FF)F

    .line 51
    .line 52
    .line 53
    move-result v5

    .line 54
    mul-float/2addr v5, v3

    .line 55
    invoke-static {v4, v5}, Ljava/lang/Math;->max(FF)F

    .line 56
    .line 57
    .line 58
    move-result v4

    .line 59
    invoke-static {v1, v3}, Ljava/lang/Math;->min(FF)F

    .line 60
    .line 61
    .line 62
    move-result v1

    .line 63
    div-float/2addr v1, v2

    .line 64
    iget-object v2, p0, Lrvi;->e:Lruq;

    .line 65
    .line 66
    invoke-static {v4, v1}, Ljava/lang/Math;->min(FF)F

    .line 67
    .line 68
    .line 69
    move-result v1

    .line 70
    invoke-virtual {v2, v1}, Lruq;->b(F)Lruq;

    .line 71
    .line 72
    .line 73
    move-result-object v1

    .line 74
    goto :goto_0

    .line 75
    :cond_0
    iget v1, p0, Lrvi;->c:I

    .line 76
    .line 77
    iget-object v3, p0, Lrvi;->e:Lruq;

    .line 78
    .line 79
    const/4 v4, 0x1

    .line 80
    if-gt v1, v4, :cond_1

    .line 81
    .line 82
    move-object v1, v3

    .line 83
    goto :goto_0

    .line 84
    :cond_1
    invoke-direct {p0}, Lrvi;->b()F

    .line 85
    .line 86
    .line 87
    move-result v1

    .line 88
    div-float/2addr v1, v2

    .line 89
    invoke-virtual {v3, v1}, Lruq;->b(F)Lruq;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    :goto_0
    iget-object v2, p0, Lrvi;->a:Landroid/graphics/drawable/GradientDrawable;

    .line 94
    .line 95
    invoke-virtual {v1, v2}, Lruq;->d(Landroid/graphics/drawable/GradientDrawable;)V

    .line 96
    .line 97
    .line 98
    iget-object v7, p0, Lrvi;->b:Lrvh;

    .line 99
    .line 100
    if-eqz v7, :cond_4

    .line 101
    .line 102
    invoke-virtual {p0}, Lrvi;->getState()[I

    .line 103
    .line 104
    .line 105
    move-result-object v3

    .line 106
    iget-object v4, v7, Lrvh;->b:Landroid/content/res/ColorStateList;

    .line 107
    .line 108
    invoke-static {v4, v3}, Lrvi;->c(Landroid/content/res/ColorStateList;[I)I

    .line 109
    .line 110
    .line 111
    move-result v4

    .line 112
    iget-object v5, v7, Lrvh;->c:Landroid/graphics/Paint;

    .line 113
    .line 114
    invoke-virtual {v5, v4}, Landroid/graphics/Paint;->setColor(I)V

    .line 115
    .line 116
    .line 117
    invoke-static {v2}, Lk$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/drawable/GradientDrawable;)Landroid/content/res/ColorStateList;

    .line 118
    .line 119
    .line 120
    move-result-object v2

    .line 121
    invoke-static {v2, v3}, Lrvi;->c(Landroid/content/res/ColorStateList;[I)I

    .line 122
    .line 123
    .line 124
    move-result v2

    .line 125
    invoke-static {v2}, Landroid/graphics/Color;->alpha(I)I

    .line 126
    .line 127
    .line 128
    move-result v2

    .line 129
    const/16 v3, 0xff

    .line 130
    .line 131
    if-ne v2, v3, :cond_2

    .line 132
    .line 133
    invoke-virtual {v1}, Lruq;->e()Z

    .line 134
    .line 135
    .line 136
    move-result v2

    .line 137
    if-eqz v2, :cond_2

    .line 138
    .line 139
    invoke-virtual {v1}, Lruq;->a()F

    .line 140
    .line 141
    .line 142
    move-result v2

    .line 143
    new-instance v3, Landroid/graphics/RectF;

    .line 144
    .line 145
    invoke-virtual {p0}, Lrvi;->getBounds()Landroid/graphics/Rect;

    .line 146
    .line 147
    .line 148
    move-result-object v4

    .line 149
    invoke-direct {v3, v4}, Landroid/graphics/RectF;-><init>(Landroid/graphics/Rect;)V

    .line 150
    .line 151
    .line 152
    iget v4, v3, Landroid/graphics/RectF;->bottom:F

    .line 153
    .line 154
    iget v5, v7, Lrvh;->a:I

    .line 155
    .line 156
    int-to-float v5, v5

    .line 157
    add-float/2addr v4, v5

    .line 158
    iput v4, v3, Landroid/graphics/RectF;->bottom:F

    .line 159
    .line 160
    new-instance v4, Lrvd;

    .line 161
    .line 162
    invoke-direct {v4, v3, v2, v7}, Lrvd;-><init>(Landroid/graphics/RectF;FLrvh;)V

    .line 163
    .line 164
    .line 165
    iput-object v4, v7, Lrvh;->d:Ljava/util/function/Consumer;

    .line 166
    .line 167
    goto :goto_1

    .line 168
    :cond_2
    new-instance v2, Landroid/graphics/Path;

    .line 169
    .line 170
    invoke-direct {v2}, Landroid/graphics/Path;-><init>()V

    .line 171
    .line 172
    .line 173
    invoke-virtual {p0}, Lrvi;->getBounds()Landroid/graphics/Rect;

    .line 174
    .line 175
    .line 176
    move-result-object v3

    .line 177
    iget v4, v3, Landroid/graphics/Rect;->left:I

    .line 178
    .line 179
    int-to-float v4, v4

    .line 180
    iget v5, v3, Landroid/graphics/Rect;->top:I

    .line 181
    .line 182
    int-to-float v5, v5

    .line 183
    iget v6, v3, Landroid/graphics/Rect;->right:I

    .line 184
    .line 185
    int-to-float v6, v6

    .line 186
    iget v3, v3, Landroid/graphics/Rect;->bottom:I

    .line 187
    .line 188
    int-to-float v3, v3

    .line 189
    move v8, v6

    .line 190
    move v6, v3

    .line 191
    move v3, v4

    .line 192
    move v4, v5

    .line 193
    move v5, v8

    .line 194
    invoke-virtual/range {v1 .. v6}, Lruq;->c(Landroid/graphics/Path;FFFF)V

    .line 195
    .line 196
    .line 197
    new-instance v3, Landroid/graphics/Path;

    .line 198
    .line 199
    invoke-direct {v3, v2}, Landroid/graphics/Path;-><init>(Landroid/graphics/Path;)V

    .line 200
    .line 201
    .line 202
    iget v4, v7, Lrvh;->a:I

    .line 203
    .line 204
    int-to-float v4, v4

    .line 205
    const/4 v5, 0x0

    .line 206
    invoke-virtual {v3, v5, v4}, Landroid/graphics/Path;->offset(FF)V

    .line 207
    .line 208
    .line 209
    sget-object v4, Landroid/graphics/Path$Op;->DIFFERENCE:Landroid/graphics/Path$Op;

    .line 210
    .line 211
    invoke-virtual {v3, v2, v4}, Landroid/graphics/Path;->op(Landroid/graphics/Path;Landroid/graphics/Path$Op;)Z

    .line 212
    .line 213
    .line 214
    new-instance v2, Lrve;

    .line 215
    .line 216
    invoke-direct {v2, v3, v7, v0}, Lrve;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 217
    .line 218
    .line 219
    iput-object v2, v7, Lrvh;->d:Ljava/util/function/Consumer;

    .line 220
    .line 221
    :goto_1
    invoke-virtual {v1}, Lruq;->e()Z

    .line 222
    .line 223
    .line 224
    move-result v2

    .line 225
    if-eqz v2, :cond_3

    .line 226
    .line 227
    invoke-virtual {v1}, Lruq;->a()F

    .line 228
    .line 229
    .line 230
    move-result v0

    .line 231
    new-instance v1, Landroid/graphics/Rect;

    .line 232
    .line 233
    invoke-virtual {p0}, Lrvi;->getBounds()Landroid/graphics/Rect;

    .line 234
    .line 235
    .line 236
    move-result-object p0

    .line 237
    invoke-direct {v1, p0}, Landroid/graphics/Rect;-><init>(Landroid/graphics/Rect;)V

    .line 238
    .line 239
    .line 240
    iget p0, v1, Landroid/graphics/Rect;->bottom:I

    .line 241
    .line 242
    iget v2, v7, Lrvh;->a:I

    .line 243
    .line 244
    add-int/2addr p0, v2

    .line 245
    iput p0, v1, Landroid/graphics/Rect;->bottom:I

    .line 246
    .line 247
    new-instance p0, Lrvf;

    .line 248
    .line 249
    invoke-direct {p0, v1, v0}, Lrvf;-><init>(Landroid/graphics/Rect;F)V

    .line 250
    .line 251
    .line 252
    iput-object p0, v7, Lrvh;->e:Ljava/util/function/Consumer;

    .line 253
    .line 254
    goto :goto_2

    .line 255
    :cond_3
    new-instance v2, Landroid/graphics/Path;

    .line 256
    .line 257
    invoke-direct {v2}, Landroid/graphics/Path;-><init>()V

    .line 258
    .line 259
    .line 260
    invoke-virtual {p0}, Lrvi;->getBounds()Landroid/graphics/Rect;

    .line 261
    .line 262
    .line 263
    move-result-object p0

    .line 264
    iget v3, p0, Landroid/graphics/Rect;->left:I

    .line 265
    .line 266
    int-to-float v3, v3

    .line 267
    iget v4, p0, Landroid/graphics/Rect;->top:I

    .line 268
    .line 269
    int-to-float v4, v4

    .line 270
    iget v5, p0, Landroid/graphics/Rect;->right:I

    .line 271
    .line 272
    int-to-float v5, v5

    .line 273
    iget p0, p0, Landroid/graphics/Rect;->bottom:I

    .line 274
    .line 275
    iget v6, v7, Lrvh;->a:I

    .line 276
    .line 277
    add-int/2addr p0, v6

    .line 278
    int-to-float v6, p0

    .line 279
    invoke-virtual/range {v1 .. v6}, Lruq;->c(Landroid/graphics/Path;FFFF)V

    .line 280
    .line 281
    .line 282
    new-instance p0, Lrvg;

    .line 283
    .line 284
    invoke-direct {p0, v2, v0}, Lrvg;-><init>(Ljava/lang/Object;I)V

    .line 285
    .line 286
    .line 287
    iput-object p0, v7, Lrvh;->e:Ljava/util/function/Consumer;

    .line 288
    .line 289
    :cond_4
    :goto_2
    return-void
.end method

.method public final draw(Landroid/graphics/Canvas;)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lrvi;->a()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lrvi;->b:Lrvh;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object v0, v0, Lrvh;->d:Ljava/util/function/Consumer;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    invoke-static {v0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    invoke-super {p0, p1}, Landroid/graphics/drawable/DrawableWrapper;->draw(Landroid/graphics/Canvas;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final getOpacity()I
    .locals 0

    .line 1
    const/4 p0, -0x3

    .line 2
    return p0
.end method

.method public final getOutline(Landroid/graphics/Outline;)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lrvi;->a()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lrvi;->b:Lrvh;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object v0, v0, Lrvh;->e:Ljava/util/function/Consumer;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    invoke-static {v0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-super {p0, p1}, Landroid/graphics/drawable/DrawableWrapper;->getOutline(Landroid/graphics/Outline;)V

    .line 17
    .line 18
    .line 19
    :goto_0
    return-void
.end method

.method public final isStateful()Z
    .locals 2

    .line 1
    iget-object v0, p0, Lrvi;->b:Lrvh;

    .line 2
    .line 3
    invoke-super {p0}, Landroid/graphics/drawable/DrawableWrapper;->isStateful()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    const/4 v1, 0x1

    .line 8
    if-nez p0, :cond_1

    .line 9
    .line 10
    const/4 p0, 0x0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iget-object v0, v0, Lrvh;->b:Landroid/content/res/ColorStateList;

    .line 14
    .line 15
    invoke-virtual {v0}, Landroid/content/res/ColorStateList;->isStateful()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-nez v0, :cond_1

    .line 20
    .line 21
    :cond_0
    move v1, p0

    .line 22
    :cond_1
    return v1
.end method

.method protected final onBoundsChange(Landroid/graphics/Rect;)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Landroid/graphics/drawable/DrawableWrapper;->onBoundsChange(Landroid/graphics/Rect;)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x1

    .line 5
    iput-boolean p1, p0, Lrvi;->h:Z

    .line 6
    .line 7
    iget-object p0, p0, Lrvi;->b:Lrvh;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p1, 0x0

    .line 12
    iput-object p1, p0, Lrvh;->e:Ljava/util/function/Consumer;

    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method protected final onStateChange([I)Z
    .locals 3

    .line 1
    iget-object v0, p0, Lrvi;->a:Landroid/graphics/drawable/GradientDrawable;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Landroid/graphics/drawable/GradientDrawable;->setState([I)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-object v1, p0, Lrvi;->b:Lrvh;

    .line 8
    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    iget-object v2, v1, Lrvh;->b:Landroid/content/res/ColorStateList;

    .line 12
    .line 13
    invoke-static {v2, p1}, Lrvi;->c(Landroid/content/res/ColorStateList;[I)I

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    iget-object v1, v1, Lrvh;->c:Landroid/graphics/Paint;

    .line 18
    .line 19
    invoke-virtual {v1}, Landroid/graphics/Paint;->getColor()I

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    if-eq v2, p1, :cond_0

    .line 24
    .line 25
    invoke-virtual {v1, p1}, Landroid/graphics/Paint;->setColor(I)V

    .line 26
    .line 27
    .line 28
    const/4 v0, 0x1

    .line 29
    :cond_0
    iget-boolean p1, p0, Lrvi;->h:Z

    .line 30
    .line 31
    or-int/2addr p1, v0

    .line 32
    iput-boolean p1, p0, Lrvi;->h:Z

    .line 33
    .line 34
    return v0
.end method

.method public final setAlpha(I)V
    .locals 3

    .line 1
    sget-object p0, Lrvi;->j:Lxhg;

    .line 2
    .line 3
    sget-object p1, Lood;->a:Lood;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const/16 p1, 0xfe

    .line 10
    .line 11
    const-string v0, "TranslucentKeytopDrawable.java"

    .line 12
    .line 13
    const-string v1, "com/google/android/libraries/inputmethod/theme/inflater/property/TranslucentKeytopDrawable"

    .line 14
    .line 15
    const-string v2, "setAlpha"

    .line 16
    .line 17
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Lxhd;

    .line 22
    .line 23
    const-string p1, "setAlpha() is not supported."

    .line 24
    .line 25
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method public final setColorFilter(Landroid/graphics/ColorFilter;)V
    .locals 3

    .line 1
    sget-object p0, Lrvi;->j:Lxhg;

    .line 2
    .line 3
    sget-object p1, Lood;->a:Lood;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const/16 p1, 0x103

    .line 10
    .line 11
    const-string v0, "TranslucentKeytopDrawable.java"

    .line 12
    .line 13
    const-string v1, "com/google/android/libraries/inputmethod/theme/inflater/property/TranslucentKeytopDrawable"

    .line 14
    .line 15
    const-string v2, "setColorFilter"

    .line 16
    .line 17
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Lxhd;

    .line 22
    .line 23
    const-string p1, "setColorFilter() is not supported."

    .line 24
    .line 25
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method public final setTintList(Landroid/content/res/ColorStateList;)V
    .locals 3

    .line 1
    sget-object p0, Lrvi;->j:Lxhg;

    .line 2
    .line 3
    sget-object p1, Lood;->a:Lood;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const/16 p1, 0x108

    .line 10
    .line 11
    const-string v0, "TranslucentKeytopDrawable.java"

    .line 12
    .line 13
    const-string v1, "com/google/android/libraries/inputmethod/theme/inflater/property/TranslucentKeytopDrawable"

    .line 14
    .line 15
    const-string v2, "setTintList"

    .line 16
    .line 17
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Lxhd;

    .line 22
    .line 23
    const-string p1, "setTintList() is not supported."

    .line 24
    .line 25
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    return-void
.end method
