.class public final Lruu;
.super Landroid/graphics/drawable/Drawable;
.source "PG"


# static fields
.field private static final a:Lxhg;


# instance fields
.field private b:Lrut;

.field private c:Z

.field private d:Z

.field private final e:Landroid/graphics/Matrix;

.field private f:Landroid/graphics/Paint;

.field private g:Landroid/graphics/Bitmap;

.field private h:Landroid/graphics/Paint;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/theme/inflater/property/ScaleBitmapDrawable"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lruu;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lrut;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Landroid/graphics/drawable/Drawable;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lruu;->c:Z

    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    iput-boolean v0, p0, Lruu;->d:Z

    .line 9
    .line 10
    new-instance v0, Landroid/graphics/Matrix;

    .line 11
    .line 12
    invoke-direct {v0}, Landroid/graphics/Matrix;-><init>()V

    .line 13
    .line 14
    .line 15
    iput-object v0, p0, Lruu;->e:Landroid/graphics/Matrix;

    .line 16
    .line 17
    iput-object p1, p0, Lruu;->b:Lrut;

    .line 18
    .line 19
    return-void
.end method

.method static a(IIIII)F
    .locals 2

    .line 1
    if-nez p4, :cond_0

    .line 2
    .line 3
    const/high16 p0, 0x3f800000    # 1.0f

    .line 4
    .line 5
    goto :goto_1

    .line 6
    :cond_0
    and-int/lit8 v0, p4, 0x1

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    int-to-float p2, p2

    .line 12
    int-to-float p0, p0

    .line 13
    div-float/2addr p2, p0

    .line 14
    invoke-static {v1, p2}, Ljava/lang/Math;->max(FF)F

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    goto :goto_0

    .line 19
    :cond_1
    move p0, v1

    .line 20
    :goto_0
    and-int/lit8 p4, p4, 0x2

    .line 21
    .line 22
    if-eqz p4, :cond_2

    .line 23
    .line 24
    int-to-float p2, p3

    .line 25
    int-to-float p1, p1

    .line 26
    div-float/2addr p2, p1

    .line 27
    invoke-static {p0, p2}, Ljava/lang/Math;->max(FF)F

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    :cond_2
    :goto_1
    return p0
.end method

.method static b(IIFIIIILandroid/graphics/Rect;)Landroid/graphics/Matrix;
    .locals 2

    .line 1
    if-gtz p5, :cond_0

    .line 2
    .line 3
    invoke-virtual {p7}, Landroid/graphics/Rect;->width()I

    .line 4
    .line 5
    .line 6
    move-result p5

    .line 7
    :cond_0
    if-gtz p6, :cond_1

    .line 8
    .line 9
    invoke-virtual {p7}, Landroid/graphics/Rect;->height()I

    .line 10
    .line 11
    .line 12
    move-result p6

    .line 13
    :cond_1
    int-to-float p1, p1

    .line 14
    int-to-float p0, p0

    .line 15
    mul-float v0, p1, p2

    .line 16
    .line 17
    mul-float v1, p0, p2

    .line 18
    .line 19
    float-to-int v1, v1

    .line 20
    float-to-int v0, v0

    .line 21
    invoke-static {v1, v0, p5, p6, p4}, Lruu;->a(IIIII)F

    .line 22
    .line 23
    .line 24
    move-result p4

    .line 25
    mul-float/2addr p2, p4

    .line 26
    new-instance p4, Landroid/graphics/Rect;

    .line 27
    .line 28
    invoke-direct {p4}, Landroid/graphics/Rect;-><init>()V

    .line 29
    .line 30
    .line 31
    mul-float/2addr p1, p2

    .line 32
    mul-float/2addr p0, p2

    .line 33
    float-to-int p0, p0

    .line 34
    float-to-int p1, p1

    .line 35
    invoke-static {p3, p0, p1, p7, p4}, Landroid/view/Gravity;->apply(IIILandroid/graphics/Rect;Landroid/graphics/Rect;)V

    .line 36
    .line 37
    .line 38
    new-instance p0, Landroid/graphics/Matrix;

    .line 39
    .line 40
    invoke-direct {p0}, Landroid/graphics/Matrix;-><init>()V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p0, p2, p2}, Landroid/graphics/Matrix;->postScale(FF)Z

    .line 44
    .line 45
    .line 46
    iget p1, p4, Landroid/graphics/Rect;->left:I

    .line 47
    .line 48
    int-to-float p1, p1

    .line 49
    iget p2, p4, Landroid/graphics/Rect;->top:I

    .line 50
    .line 51
    int-to-float p2, p2

    .line 52
    invoke-virtual {p0, p1, p2}, Landroid/graphics/Matrix;->postTranslate(FF)Z

    .line 53
    .line 54
    .line 55
    return-object p0
.end method

.method public static c(Landroid/content/res/Resources;Landroid/graphics/Bitmap;IILandroid/graphics/Shader$TileMode;Landroid/content/Context;FII)Lruu;
    .locals 10

    .line 1
    new-instance v0, Lrut;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const/16 v2, 0xa0

    .line 8
    .line 9
    if-eqz v1, :cond_1

    .line 10
    .line 11
    invoke-virtual {p0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    iget p0, p0, Landroid/content/res/Configuration;->densityDpi:I

    .line 16
    .line 17
    if-nez p0, :cond_0

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    move v2, p0

    .line 21
    :cond_1
    :goto_0
    move-object v1, p1

    .line 22
    move v3, p2

    .line 23
    move v4, p3

    .line 24
    move-object v7, p4

    .line 25
    move-object v8, p5

    .line 26
    move/from16 v9, p6

    .line 27
    .line 28
    move/from16 v5, p7

    .line 29
    .line 30
    move/from16 v6, p8

    .line 31
    .line 32
    invoke-direct/range {v0 .. v9}, Lrut;-><init>(Landroid/graphics/Bitmap;IIIIILandroid/graphics/Shader$TileMode;Landroid/content/Context;F)V

    .line 33
    .line 34
    .line 35
    new-instance p0, Lruu;

    .line 36
    .line 37
    invoke-direct {p0, v0}, Lruu;-><init>(Lrut;)V

    .line 38
    .line 39
    .line 40
    return-object p0
.end method

.method private static d(IFII)I
    .locals 0

    .line 1
    int-to-float p0, p0

    .line 2
    mul-float/2addr p0, p1

    .line 3
    if-eqz p2, :cond_0

    .line 4
    .line 5
    if-eqz p3, :cond_0

    .line 6
    .line 7
    if-eq p2, p3, :cond_0

    .line 8
    .line 9
    int-to-float p1, p3

    .line 10
    mul-float/2addr p0, p1

    .line 11
    int-to-float p1, p2

    .line 12
    div-float/2addr p0, p1

    .line 13
    float-to-double p0, p0

    .line 14
    invoke-static {p0, p1}, Ljava/lang/Math;->ceil(D)D

    .line 15
    .line 16
    .line 17
    move-result-wide p0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    float-to-double p0, p0

    .line 20
    invoke-static {p0, p1}, Ljava/lang/Math;->ceil(D)D

    .line 21
    .line 22
    .line 23
    move-result-wide p0

    .line 24
    :goto_0
    double-to-int p0, p0

    .line 25
    return p0
.end method

.method private final e()V
    .locals 4

    .line 1
    iget-object v0, p0, Lruu;->b:Lrut;

    .line 2
    .line 3
    iget-object v1, v0, Lrut;->m:Landroid/content/res/ColorStateList;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    iget-object v0, v0, Lrut;->n:Landroid/graphics/PorterDuff$Mode;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0}, Lruu;->getState()[I

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    const/4 v3, 0x0

    .line 17
    invoke-virtual {v1, v2, v3}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    new-instance v2, Landroid/graphics/PorterDuffColorFilter;

    .line 22
    .line 23
    invoke-direct {v2, v1, v0}, Landroid/graphics/PorterDuffColorFilter;-><init>(ILandroid/graphics/PorterDuff$Mode;)V

    .line 24
    .line 25
    .line 26
    :cond_0
    iget-object v0, p0, Lruu;->b:Lrut;

    .line 27
    .line 28
    iget-object v0, v0, Lrut;->c:Landroid/graphics/Paint;

    .line 29
    .line 30
    invoke-virtual {v0, v2}, Landroid/graphics/Paint;->setColorFilter(Landroid/graphics/ColorFilter;)Landroid/graphics/ColorFilter;

    .line 31
    .line 32
    .line 33
    iget-object v0, p0, Lruu;->f:Landroid/graphics/Paint;

    .line 34
    .line 35
    if-eqz v0, :cond_1

    .line 36
    .line 37
    invoke-virtual {v0, v2}, Landroid/graphics/Paint;->setColorFilter(Landroid/graphics/ColorFilter;)Landroid/graphics/ColorFilter;

    .line 38
    .line 39
    .line 40
    :cond_1
    iget-object p0, p0, Lruu;->h:Landroid/graphics/Paint;

    .line 41
    .line 42
    if-eqz p0, :cond_2

    .line 43
    .line 44
    invoke-virtual {p0, v2}, Landroid/graphics/Paint;->setColorFilter(Landroid/graphics/ColorFilter;)Landroid/graphics/ColorFilter;

    .line 45
    .line 46
    .line 47
    :cond_2
    return-void
.end method


# virtual methods
.method public final draw(Landroid/graphics/Canvas;)V
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Lruu;->b:Lrut;

    .line 6
    .line 7
    iget-object v2, v2, Lrut;->a:Landroid/graphics/Bitmap;

    .line 8
    .line 9
    invoke-virtual {v1}, Landroid/graphics/Canvas;->isHardwareAccelerated()Z

    .line 10
    .line 11
    .line 12
    move-result v3

    .line 13
    const-string v4, "ScaleBitmapDrawable.java"

    .line 14
    .line 15
    const-string v5, "com/google/android/libraries/inputmethod/theme/inflater/property/ScaleBitmapDrawable"

    .line 16
    .line 17
    if-nez v3, :cond_0

    .line 18
    .line 19
    invoke-virtual {v2}, Landroid/graphics/Bitmap;->getConfig()Landroid/graphics/Bitmap$Config;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m()Landroid/graphics/Bitmap$Config;

    .line 24
    .line 25
    .line 26
    move-result-object v6

    .line 27
    if-ne v3, v6, :cond_0

    .line 28
    .line 29
    sget-object v0, Lruu;->a:Lxhg;

    .line 30
    .line 31
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    check-cast v0, Lxhd;

    .line 36
    .line 37
    const-string v1, "draw"

    .line 38
    .line 39
    const/16 v2, 0xdf

    .line 40
    .line 41
    invoke-interface {v0, v5, v1, v2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    check-cast v0, Lxhd;

    .line 46
    .line 47
    const-string v1, "S/W bitmap is not supported."

    .line 48
    .line 49
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    return-void

    .line 53
    :cond_0
    invoke-virtual {v0}, Lruu;->getBounds()Landroid/graphics/Rect;

    .line 54
    .line 55
    .line 56
    move-result-object v13

    .line 57
    iget-boolean v3, v0, Lruu;->d:Z

    .line 58
    .line 59
    const/4 v15, 0x0

    .line 60
    if-eqz v3, :cond_c

    .line 61
    .line 62
    iget-object v3, v0, Lruu;->e:Landroid/graphics/Matrix;

    .line 63
    .line 64
    invoke-virtual {v2}, Landroid/graphics/Bitmap;->getWidth()I

    .line 65
    .line 66
    .line 67
    move-result v6

    .line 68
    invoke-virtual {v2}, Landroid/graphics/Bitmap;->getHeight()I

    .line 69
    .line 70
    .line 71
    move-result v7

    .line 72
    iget-object v8, v0, Lruu;->b:Lrut;

    .line 73
    .line 74
    iget v9, v8, Lrut;->b:F

    .line 75
    .line 76
    move v10, v9

    .line 77
    iget v9, v8, Lrut;->e:I

    .line 78
    .line 79
    move v11, v10

    .line 80
    iget v10, v8, Lrut;->f:I

    .line 81
    .line 82
    move v12, v11

    .line 83
    iget v11, v8, Lrut;->g:I

    .line 84
    .line 85
    iget v8, v8, Lrut;->h:I

    .line 86
    .line 87
    move/from16 v20, v12

    .line 88
    .line 89
    move v12, v8

    .line 90
    move/from16 v8, v20

    .line 91
    .line 92
    invoke-static/range {v6 .. v13}, Lruu;->b(IIFIIIILandroid/graphics/Rect;)Landroid/graphics/Matrix;

    .line 93
    .line 94
    .line 95
    move-result-object v6

    .line 96
    invoke-virtual {v3, v6}, Landroid/graphics/Matrix;->set(Landroid/graphics/Matrix;)V

    .line 97
    .line 98
    .line 99
    iget-object v6, v0, Lruu;->b:Lrut;

    .line 100
    .line 101
    iget-object v7, v6, Lrut;->j:Landroid/content/Context;

    .line 102
    .line 103
    if-eqz v7, :cond_a

    .line 104
    .line 105
    iget-object v3, v6, Lrut;->c:Landroid/graphics/Paint;

    .line 106
    .line 107
    invoke-virtual {v3, v15}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 108
    .line 109
    .line 110
    iput-object v15, v0, Lruu;->f:Landroid/graphics/Paint;

    .line 111
    .line 112
    iput-object v15, v0, Lruu;->g:Landroid/graphics/Bitmap;

    .line 113
    .line 114
    iput-object v15, v0, Lruu;->h:Landroid/graphics/Paint;

    .line 115
    .line 116
    iget-object v3, v0, Lruu;->b:Lrut;

    .line 117
    .line 118
    iget-object v6, v3, Lrut;->j:Landroid/content/Context;

    .line 119
    .line 120
    iget-object v7, v3, Lrut;->i:Landroid/graphics/Shader$TileMode;

    .line 121
    .line 122
    if-eqz v6, :cond_9

    .line 123
    .line 124
    if-eqz v7, :cond_9

    .line 125
    .line 126
    invoke-virtual {v13}, Landroid/graphics/Rect;->isEmpty()Z

    .line 127
    .line 128
    .line 129
    move-result v8

    .line 130
    if-nez v8, :cond_9

    .line 131
    .line 132
    iget-object v8, v3, Lrut;->a:Landroid/graphics/Bitmap;

    .line 133
    .line 134
    invoke-virtual {v8}, Landroid/graphics/Bitmap;->hasAlpha()Z

    .line 135
    .line 136
    .line 137
    move-result v9

    .line 138
    if-nez v9, :cond_3

    .line 139
    .line 140
    invoke-virtual {v8}, Landroid/graphics/Bitmap;->getWidth()I

    .line 141
    .line 142
    .line 143
    move-result v9

    .line 144
    invoke-virtual {v8}, Landroid/graphics/Bitmap;->getHeight()I

    .line 145
    .line 146
    .line 147
    move-result v10

    .line 148
    iget v11, v3, Lrut;->b:F

    .line 149
    .line 150
    iget v12, v3, Lrut;->e:I

    .line 151
    .line 152
    iget v15, v3, Lrut;->f:I

    .line 153
    .line 154
    iget v14, v3, Lrut;->g:I

    .line 155
    .line 156
    move-object/from16 v16, v7

    .line 157
    .line 158
    iget v7, v3, Lrut;->h:I

    .line 159
    .line 160
    invoke-virtual {v13}, Landroid/graphics/Rect;->isEmpty()Z

    .line 161
    .line 162
    .line 163
    move-result v17

    .line 164
    if-nez v17, :cond_8

    .line 165
    .line 166
    int-to-float v9, v9

    .line 167
    move/from16 v17, v7

    .line 168
    .line 169
    mul-float v7, v9, v11

    .line 170
    .line 171
    int-to-float v10, v10

    .line 172
    move/from16 v18, v9

    .line 173
    .line 174
    mul-float v9, v10, v11

    .line 175
    .line 176
    if-gtz v14, :cond_1

    .line 177
    .line 178
    invoke-virtual {v13}, Landroid/graphics/Rect;->width()I

    .line 179
    .line 180
    .line 181
    move-result v14

    .line 182
    :cond_1
    if-gtz v17, :cond_2

    .line 183
    .line 184
    invoke-virtual {v13}, Landroid/graphics/Rect;->height()I

    .line 185
    .line 186
    .line 187
    move-result v17

    .line 188
    :cond_2
    move/from16 v19, v10

    .line 189
    .line 190
    move/from16 v10, v17

    .line 191
    .line 192
    float-to-int v9, v9

    .line 193
    float-to-int v7, v7

    .line 194
    invoke-static {v7, v9, v14, v10, v15}, Lruu;->a(IIIII)F

    .line 195
    .line 196
    .line 197
    move-result v7

    .line 198
    mul-float/2addr v11, v7

    .line 199
    new-instance v7, Landroid/graphics/Rect;

    .line 200
    .line 201
    invoke-direct {v7}, Landroid/graphics/Rect;-><init>()V

    .line 202
    .line 203
    .line 204
    mul-float v10, v19, v11

    .line 205
    .line 206
    mul-float v9, v18, v11

    .line 207
    .line 208
    float-to-int v9, v9

    .line 209
    float-to-int v10, v10

    .line 210
    invoke-static {v12, v9, v10, v13, v7}, Landroid/view/Gravity;->apply(IIILandroid/graphics/Rect;Landroid/graphics/Rect;)V

    .line 211
    .line 212
    .line 213
    iget v11, v7, Landroid/graphics/Rect;->left:I

    .line 214
    .line 215
    iget v12, v13, Landroid/graphics/Rect;->left:I

    .line 216
    .line 217
    if-gt v11, v12, :cond_4

    .line 218
    .line 219
    iget v11, v7, Landroid/graphics/Rect;->top:I

    .line 220
    .line 221
    iget v12, v13, Landroid/graphics/Rect;->top:I

    .line 222
    .line 223
    if-gt v11, v12, :cond_4

    .line 224
    .line 225
    iget v11, v7, Landroid/graphics/Rect;->left:I

    .line 226
    .line 227
    add-int/2addr v11, v9

    .line 228
    iget v9, v13, Landroid/graphics/Rect;->right:I

    .line 229
    .line 230
    if-lt v11, v9, :cond_4

    .line 231
    .line 232
    iget v7, v7, Landroid/graphics/Rect;->top:I

    .line 233
    .line 234
    add-int/2addr v7, v10

    .line 235
    iget v9, v13, Landroid/graphics/Rect;->bottom:I

    .line 236
    .line 237
    if-ge v7, v9, :cond_8

    .line 238
    .line 239
    goto :goto_0

    .line 240
    :cond_3
    move-object/from16 v16, v7

    .line 241
    .line 242
    :cond_4
    :goto_0
    iget v7, v3, Lrut;->k:F

    .line 243
    .line 244
    invoke-virtual {v8}, Landroid/graphics/Bitmap;->getWidth()I

    .line 245
    .line 246
    .line 247
    move-result v9

    .line 248
    const/high16 v10, 0x3f800000    # 1.0f

    .line 249
    .line 250
    const/16 v11, 0x64

    .line 251
    .line 252
    if-ge v9, v11, :cond_6

    .line 253
    .line 254
    invoke-virtual {v8}, Landroid/graphics/Bitmap;->getHeight()I

    .line 255
    .line 256
    .line 257
    move-result v9

    .line 258
    if-ge v9, v11, :cond_6

    .line 259
    .line 260
    new-instance v9, Lrur;

    .line 261
    .line 262
    const/4 v11, 0x1

    .line 263
    invoke-direct {v9, v6, v7, v11}, Lrur;-><init>(Landroid/content/Context;FI)V

    .line 264
    .line 265
    .line 266
    invoke-static {v8, v7, v9}, Lrvc;->a(Landroid/graphics/Bitmap;FLrva;)Landroid/graphics/Bitmap;

    .line 267
    .line 268
    .line 269
    move-result-object v6

    .line 270
    if-eqz v6, :cond_5

    .line 271
    .line 272
    move-object v8, v6

    .line 273
    :cond_5
    new-instance v6, Lrus;

    .line 274
    .line 275
    invoke-direct {v6, v8, v10}, Lrus;-><init>(Landroid/graphics/Bitmap;F)V

    .line 276
    .line 277
    .line 278
    goto :goto_1

    .line 279
    :cond_6
    new-instance v9, Lrur;

    .line 280
    .line 281
    const/4 v11, 0x0

    .line 282
    invoke-direct {v9, v6, v7, v11}, Lrur;-><init>(Landroid/content/Context;FI)V

    .line 283
    .line 284
    .line 285
    invoke-static {v8, v7, v9}, Lrvc;->a(Landroid/graphics/Bitmap;FLrva;)Landroid/graphics/Bitmap;

    .line 286
    .line 287
    .line 288
    move-result-object v6

    .line 289
    if-eqz v6, :cond_7

    .line 290
    .line 291
    new-instance v7, Lrus;

    .line 292
    .line 293
    const/high16 v8, 0x40000000    # 2.0f

    .line 294
    .line 295
    invoke-direct {v7, v6, v8}, Lrus;-><init>(Landroid/graphics/Bitmap;F)V

    .line 296
    .line 297
    .line 298
    move-object v6, v7

    .line 299
    goto :goto_1

    .line 300
    :cond_7
    new-instance v6, Lrus;

    .line 301
    .line 302
    invoke-direct {v6, v8, v10}, Lrus;-><init>(Landroid/graphics/Bitmap;F)V

    .line 303
    .line 304
    .line 305
    :goto_1
    iget-object v14, v6, Lrus;->a:Landroid/graphics/Bitmap;

    .line 306
    .line 307
    invoke-virtual {v14}, Landroid/graphics/Bitmap;->getWidth()I

    .line 308
    .line 309
    .line 310
    move-result v7

    .line 311
    move v8, v7

    .line 312
    invoke-virtual {v14}, Landroid/graphics/Bitmap;->getHeight()I

    .line 313
    .line 314
    .line 315
    move-result v7

    .line 316
    iget v9, v3, Lrut;->e:I

    .line 317
    .line 318
    iget v10, v3, Lrut;->f:I

    .line 319
    .line 320
    iget v11, v3, Lrut;->g:I

    .line 321
    .line 322
    iget v12, v3, Lrut;->h:I

    .line 323
    .line 324
    iget v6, v6, Lrus;->b:F

    .line 325
    .line 326
    move v15, v8

    .line 327
    move v8, v6

    .line 328
    move v6, v15

    .line 329
    move-object/from16 v15, v16

    .line 330
    .line 331
    invoke-static/range {v6 .. v13}, Lruu;->b(IIFIIIILandroid/graphics/Rect;)Landroid/graphics/Matrix;

    .line 332
    .line 333
    .line 334
    move-result-object v6

    .line 335
    new-instance v7, Landroid/graphics/BitmapShader;

    .line 336
    .line 337
    invoke-direct {v7, v14, v15, v15}, Landroid/graphics/BitmapShader;-><init>(Landroid/graphics/Bitmap;Landroid/graphics/Shader$TileMode;Landroid/graphics/Shader$TileMode;)V

    .line 338
    .line 339
    .line 340
    invoke-virtual {v7, v6}, Landroid/graphics/Shader;->setLocalMatrix(Landroid/graphics/Matrix;)V

    .line 341
    .line 342
    .line 343
    new-instance v6, Landroid/graphics/Paint;

    .line 344
    .line 345
    iget-object v3, v3, Lrut;->c:Landroid/graphics/Paint;

    .line 346
    .line 347
    invoke-direct {v6, v3}, Landroid/graphics/Paint;-><init>(Landroid/graphics/Paint;)V

    .line 348
    .line 349
    .line 350
    invoke-virtual {v6, v7}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 351
    .line 352
    .line 353
    iput-object v6, v0, Lruu;->f:Landroid/graphics/Paint;

    .line 354
    .line 355
    iput-object v14, v0, Lruu;->g:Landroid/graphics/Bitmap;

    .line 356
    .line 357
    :cond_8
    const/4 v3, 0x0

    .line 358
    goto :goto_2

    .line 359
    :cond_9
    move-object v3, v15

    .line 360
    goto :goto_2

    .line 361
    :cond_a
    iget-object v7, v6, Lrut;->i:Landroid/graphics/Shader$TileMode;

    .line 362
    .line 363
    if-eqz v7, :cond_b

    .line 364
    .line 365
    new-instance v6, Landroid/graphics/BitmapShader;

    .line 366
    .line 367
    invoke-direct {v6, v2, v7, v7}, Landroid/graphics/BitmapShader;-><init>(Landroid/graphics/Bitmap;Landroid/graphics/Shader$TileMode;Landroid/graphics/Shader$TileMode;)V

    .line 368
    .line 369
    .line 370
    invoke-virtual {v6, v3}, Landroid/graphics/Shader;->setLocalMatrix(Landroid/graphics/Matrix;)V

    .line 371
    .line 372
    .line 373
    iget-object v3, v0, Lruu;->b:Lrut;

    .line 374
    .line 375
    iget-object v3, v3, Lrut;->c:Landroid/graphics/Paint;

    .line 376
    .line 377
    invoke-virtual {v3, v6}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 378
    .line 379
    .line 380
    const/4 v3, 0x0

    .line 381
    iput-object v3, v0, Lruu;->f:Landroid/graphics/Paint;

    .line 382
    .line 383
    iput-object v3, v0, Lruu;->g:Landroid/graphics/Bitmap;

    .line 384
    .line 385
    iput-object v3, v0, Lruu;->h:Landroid/graphics/Paint;

    .line 386
    .line 387
    goto :goto_2

    .line 388
    :cond_b
    const/4 v3, 0x0

    .line 389
    iget-object v6, v6, Lrut;->c:Landroid/graphics/Paint;

    .line 390
    .line 391
    invoke-virtual {v6, v3}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 392
    .line 393
    .line 394
    iput-object v3, v0, Lruu;->f:Landroid/graphics/Paint;

    .line 395
    .line 396
    iput-object v3, v0, Lruu;->g:Landroid/graphics/Bitmap;

    .line 397
    .line 398
    iput-object v3, v0, Lruu;->h:Landroid/graphics/Paint;

    .line 399
    .line 400
    :goto_2
    const/4 v11, 0x0

    .line 401
    iput-boolean v11, v0, Lruu;->d:Z

    .line 402
    .line 403
    goto :goto_3

    .line 404
    :cond_c
    move-object v3, v15

    .line 405
    :goto_3
    iget-object v6, v0, Lruu;->f:Landroid/graphics/Paint;

    .line 406
    .line 407
    if-eqz v6, :cond_11

    .line 408
    .line 409
    iget-object v7, v0, Lruu;->g:Landroid/graphics/Bitmap;

    .line 410
    .line 411
    invoke-virtual {v1}, Landroid/graphics/Canvas;->isHardwareAccelerated()Z

    .line 412
    .line 413
    .line 414
    move-result v8

    .line 415
    if-nez v8, :cond_10

    .line 416
    .line 417
    if-eqz v7, :cond_10

    .line 418
    .line 419
    invoke-virtual {v7}, Landroid/graphics/Bitmap;->getConfig()Landroid/graphics/Bitmap$Config;

    .line 420
    .line 421
    .line 422
    move-result-object v8

    .line 423
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m()Landroid/graphics/Bitmap$Config;

    .line 424
    .line 425
    .line 426
    move-result-object v9

    .line 427
    if-ne v8, v9, :cond_10

    .line 428
    .line 429
    iget-object v8, v0, Lruu;->h:Landroid/graphics/Paint;

    .line 430
    .line 431
    if-nez v8, :cond_f

    .line 432
    .line 433
    iget-object v8, v0, Lruu;->b:Lrut;

    .line 434
    .line 435
    iget-object v8, v8, Lrut;->i:Landroid/graphics/Shader$TileMode;

    .line 436
    .line 437
    invoke-virtual {v6}, Landroid/graphics/Paint;->getShader()Landroid/graphics/Shader;

    .line 438
    .line 439
    .line 440
    move-result-object v9

    .line 441
    if-eqz v8, :cond_e

    .line 442
    .line 443
    if-eqz v9, :cond_e

    .line 444
    .line 445
    sget-object v10, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    .line 446
    .line 447
    const/4 v11, 0x0

    .line 448
    invoke-virtual {v7, v10, v11}, Landroid/graphics/Bitmap;->copy(Landroid/graphics/Bitmap$Config;Z)Landroid/graphics/Bitmap;

    .line 449
    .line 450
    .line 451
    move-result-object v7

    .line 452
    if-nez v7, :cond_d

    .line 453
    .line 454
    sget-object v6, Lruu;->a:Lxhg;

    .line 455
    .line 456
    invoke-virtual {v6}, Lxgw;->d()Lxhu;

    .line 457
    .line 458
    .line 459
    move-result-object v6

    .line 460
    check-cast v6, Lxhd;

    .line 461
    .line 462
    const-string v7, "createSoftwareOutsidePaint"

    .line 463
    .line 464
    const/16 v8, 0x152

    .line 465
    .line 466
    invoke-interface {v6, v5, v7, v8, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 467
    .line 468
    .line 469
    move-result-object v4

    .line 470
    check-cast v4, Lxhd;

    .line 471
    .line 472
    const-string v5, "Failed to copy hardware outside bitmap to software bitmap."

    .line 473
    .line 474
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 475
    .line 476
    .line 477
    goto :goto_4

    .line 478
    :cond_d
    new-instance v3, Landroid/graphics/Matrix;

    .line 479
    .line 480
    invoke-direct {v3}, Landroid/graphics/Matrix;-><init>()V

    .line 481
    .line 482
    .line 483
    invoke-virtual {v9, v3}, Landroid/graphics/Shader;->getLocalMatrix(Landroid/graphics/Matrix;)Z

    .line 484
    .line 485
    .line 486
    new-instance v4, Landroid/graphics/BitmapShader;

    .line 487
    .line 488
    invoke-direct {v4, v7, v8, v8}, Landroid/graphics/BitmapShader;-><init>(Landroid/graphics/Bitmap;Landroid/graphics/Shader$TileMode;Landroid/graphics/Shader$TileMode;)V

    .line 489
    .line 490
    .line 491
    invoke-virtual {v4, v3}, Landroid/graphics/Shader;->setLocalMatrix(Landroid/graphics/Matrix;)V

    .line 492
    .line 493
    .line 494
    new-instance v15, Landroid/graphics/Paint;

    .line 495
    .line 496
    invoke-direct {v15, v6}, Landroid/graphics/Paint;-><init>(Landroid/graphics/Paint;)V

    .line 497
    .line 498
    .line 499
    invoke-virtual {v15, v4}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 500
    .line 501
    .line 502
    goto :goto_5

    .line 503
    :cond_e
    :goto_4
    move-object v15, v3

    .line 504
    :goto_5
    iput-object v15, v0, Lruu;->h:Landroid/graphics/Paint;

    .line 505
    .line 506
    move-object v6, v15

    .line 507
    goto :goto_6

    .line 508
    :cond_f
    move-object v6, v8

    .line 509
    :cond_10
    :goto_6
    if-eqz v6, :cond_11

    .line 510
    .line 511
    invoke-virtual {v1, v13, v6}, Landroid/graphics/Canvas;->drawRect(Landroid/graphics/Rect;Landroid/graphics/Paint;)V

    .line 512
    .line 513
    .line 514
    :cond_11
    iget-object v3, v0, Lruu;->b:Lrut;

    .line 515
    .line 516
    iget-object v3, v3, Lrut;->c:Landroid/graphics/Paint;

    .line 517
    .line 518
    invoke-virtual {v3}, Landroid/graphics/Paint;->getShader()Landroid/graphics/Shader;

    .line 519
    .line 520
    .line 521
    move-result-object v3

    .line 522
    if-eqz v3, :cond_12

    .line 523
    .line 524
    iget-object v0, v0, Lruu;->b:Lrut;

    .line 525
    .line 526
    iget-object v0, v0, Lrut;->c:Landroid/graphics/Paint;

    .line 527
    .line 528
    invoke-virtual {v1, v13, v0}, Landroid/graphics/Canvas;->drawRect(Landroid/graphics/Rect;Landroid/graphics/Paint;)V

    .line 529
    .line 530
    .line 531
    goto :goto_7

    .line 532
    :cond_12
    iget-object v3, v0, Lruu;->e:Landroid/graphics/Matrix;

    .line 533
    .line 534
    iget-object v0, v0, Lruu;->b:Lrut;

    .line 535
    .line 536
    iget-object v0, v0, Lrut;->c:Landroid/graphics/Paint;

    .line 537
    .line 538
    invoke-virtual {v1, v2, v3, v0}, Landroid/graphics/Canvas;->drawBitmap(Landroid/graphics/Bitmap;Landroid/graphics/Matrix;Landroid/graphics/Paint;)V

    .line 539
    .line 540
    .line 541
    :goto_7
    return-void
.end method

.method public final getAlpha()I
    .locals 0

    .line 1
    iget-object p0, p0, Lruu;->b:Lrut;

    .line 2
    .line 3
    iget-object p0, p0, Lrut;->c:Landroid/graphics/Paint;

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/graphics/Paint;->getAlpha()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final getColorFilter()Landroid/graphics/ColorFilter;
    .locals 0

    .line 1
    iget-object p0, p0, Lruu;->b:Lrut;

    .line 2
    .line 3
    iget-object p0, p0, Lrut;->c:Landroid/graphics/Paint;

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/graphics/Paint;->getColorFilter()Landroid/graphics/ColorFilter;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final getConstantState()Landroid/graphics/drawable/Drawable$ConstantState;
    .locals 0

    .line 1
    iget-object p0, p0, Lruu;->b:Lrut;

    .line 2
    .line 3
    return-object p0
.end method

.method public final getIntrinsicHeight()I
    .locals 3

    .line 1
    iget-object v0, p0, Lruu;->b:Lrut;

    .line 2
    .line 3
    iget-object v0, v0, Lrut;->a:Landroid/graphics/Bitmap;

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/graphics/Bitmap;->getHeight()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    iget-object v1, p0, Lruu;->b:Lrut;

    .line 10
    .line 11
    iget v2, v1, Lrut;->l:F

    .line 12
    .line 13
    iget-object v1, v1, Lrut;->a:Landroid/graphics/Bitmap;

    .line 14
    .line 15
    invoke-virtual {v1}, Landroid/graphics/Bitmap;->getDensity()I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    iget-object p0, p0, Lruu;->b:Lrut;

    .line 20
    .line 21
    iget p0, p0, Lrut;->d:I

    .line 22
    .line 23
    invoke-static {v0, v2, v1, p0}, Lruu;->d(IFII)I

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    return p0
.end method

.method public final getIntrinsicWidth()I
    .locals 3

    .line 1
    iget-object v0, p0, Lruu;->b:Lrut;

    .line 2
    .line 3
    iget-object v0, v0, Lrut;->a:Landroid/graphics/Bitmap;

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/graphics/Bitmap;->getWidth()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    iget-object v1, p0, Lruu;->b:Lrut;

    .line 10
    .line 11
    iget v2, v1, Lrut;->l:F

    .line 12
    .line 13
    iget-object v1, v1, Lrut;->a:Landroid/graphics/Bitmap;

    .line 14
    .line 15
    invoke-virtual {v1}, Landroid/graphics/Bitmap;->getDensity()I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    iget-object p0, p0, Lruu;->b:Lrut;

    .line 20
    .line 21
    iget p0, p0, Lrut;->d:I

    .line 22
    .line 23
    invoke-static {v0, v2, v1, p0}, Lruu;->d(IFII)I

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    return p0
.end method

.method public final getOpacity()I
    .locals 0

    .line 1
    const/4 p0, -0x3

    .line 2
    return p0
.end method

.method public final isStateful()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lruu;->b:Lrut;

    .line 2
    .line 3
    iget-object v0, v0, Lrut;->m:Landroid/content/res/ColorStateList;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {v0}, Landroid/content/res/ColorStateList;->isStateful()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    invoke-super {p0}, Landroid/graphics/drawable/Drawable;->isStateful()Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    :goto_0
    return p0
.end method

.method public final mutate()Landroid/graphics/drawable/Drawable;
    .locals 2

    .line 1
    iget-boolean v0, p0, Lruu;->c:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-super {p0}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    if-ne v0, p0, :cond_0

    .line 10
    .line 11
    new-instance v0, Lrut;

    .line 12
    .line 13
    iget-object v1, p0, Lruu;->b:Lrut;

    .line 14
    .line 15
    invoke-direct {v0, v1}, Lrut;-><init>(Lrut;)V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Lruu;->b:Lrut;

    .line 19
    .line 20
    const/4 v0, 0x1

    .line 21
    iput-boolean v0, p0, Lruu;->c:Z

    .line 22
    .line 23
    :cond_0
    return-object p0
.end method

.method protected final onBoundsChange(Landroid/graphics/Rect;)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Landroid/graphics/drawable/Drawable;->onBoundsChange(Landroid/graphics/Rect;)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x1

    .line 5
    iput-boolean p1, p0, Lruu;->d:Z

    .line 6
    .line 7
    return-void
.end method

.method protected final onStateChange([I)Z
    .locals 1

    .line 1
    iget-object v0, p0, Lruu;->b:Lrut;

    .line 2
    .line 3
    iget-object v0, v0, Lrut;->m:Landroid/content/res/ColorStateList;

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-super {p0, p1}, Landroid/graphics/drawable/Drawable;->onStateChange([I)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p1, 0x1

    .line 13
    iput-boolean p1, p0, Lruu;->d:Z

    .line 14
    .line 15
    invoke-direct {p0}, Lruu;->e()V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0}, Lruu;->invalidateSelf()V

    .line 19
    .line 20
    .line 21
    move p0, p1

    .line 22
    :goto_0
    return p0
.end method

.method public final setAlpha(I)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lruu;->getAlpha()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eq v0, p1, :cond_2

    .line 6
    .line 7
    iget-object v0, p0, Lruu;->b:Lrut;

    .line 8
    .line 9
    iget-object v0, v0, Lrut;->c:Landroid/graphics/Paint;

    .line 10
    .line 11
    invoke-virtual {v0, p1}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 12
    .line 13
    .line 14
    iget-object v0, p0, Lruu;->f:Landroid/graphics/Paint;

    .line 15
    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    invoke-virtual {v0, p1}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 19
    .line 20
    .line 21
    :cond_0
    iget-object v0, p0, Lruu;->h:Landroid/graphics/Paint;

    .line 22
    .line 23
    if-eqz v0, :cond_1

    .line 24
    .line 25
    invoke-virtual {v0, p1}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 26
    .line 27
    .line 28
    :cond_1
    invoke-virtual {p0}, Lruu;->invalidateSelf()V

    .line 29
    .line 30
    .line 31
    :cond_2
    return-void
.end method

.method public final setColorFilter(Landroid/graphics/ColorFilter;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lruu;->b:Lrut;

    .line 2
    .line 3
    iget-object v0, v0, Lrut;->c:Landroid/graphics/Paint;

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Landroid/graphics/Paint;->setColorFilter(Landroid/graphics/ColorFilter;)Landroid/graphics/ColorFilter;

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lruu;->f:Landroid/graphics/Paint;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    invoke-virtual {v0, p1}, Landroid/graphics/Paint;->setColorFilter(Landroid/graphics/ColorFilter;)Landroid/graphics/ColorFilter;

    .line 13
    .line 14
    .line 15
    :cond_0
    iget-object v0, p0, Lruu;->h:Landroid/graphics/Paint;

    .line 16
    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    invoke-virtual {v0, p1}, Landroid/graphics/Paint;->setColorFilter(Landroid/graphics/ColorFilter;)Landroid/graphics/ColorFilter;

    .line 20
    .line 21
    .line 22
    :cond_1
    invoke-virtual {p0}, Lruu;->invalidateSelf()V

    .line 23
    .line 24
    .line 25
    return-void
.end method

.method public final setTintList(Landroid/content/res/ColorStateList;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lruu;->b:Lrut;

    .line 2
    .line 3
    iput-object p1, v0, Lrut;->m:Landroid/content/res/ColorStateList;

    .line 4
    .line 5
    invoke-direct {p0}, Lruu;->e()V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0}, Lruu;->invalidateSelf()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final setTintMode(Landroid/graphics/PorterDuff$Mode;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lruu;->b:Lrut;

    .line 2
    .line 3
    iput-object p1, v0, Lrut;->n:Landroid/graphics/PorterDuff$Mode;

    .line 4
    .line 5
    invoke-direct {p0}, Lruu;->e()V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0}, Lruu;->invalidateSelf()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final setVisible(ZZ)Z
    .locals 0

    .line 1
    invoke-super {p0, p1, p2}, Landroid/graphics/drawable/Drawable;->setVisible(ZZ)Z

    .line 2
    .line 3
    .line 4
    move-result p2

    .line 5
    if-nez p1, :cond_0

    .line 6
    .line 7
    const/4 p1, 0x0

    .line 8
    iput-object p1, p0, Lruu;->h:Landroid/graphics/Paint;

    .line 9
    .line 10
    :cond_0
    return p2
.end method
