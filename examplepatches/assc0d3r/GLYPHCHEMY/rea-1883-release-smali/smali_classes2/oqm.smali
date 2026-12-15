.class public final Loqm;
.super Landroid/view/View;
.source "PG"


# static fields
.field public static final d:Lotv;


# instance fields
.field public final a:I

.field public b:Loop;

.field public c:F

.field private final e:Landroid/graphics/drawable/GradientDrawable;

.field private final f:F

.field private final g:F

.field private final h:F

.field private final i:F

.field private final j:F

.field private final k:F

.field private final l:Landroid/graphics/Paint;

.field private final m:Landroid/graphics/Paint;

.field private final n:Landroid/graphics/RectF;

.field private final o:Landroid/graphics/RectF;

.field private final p:Landroid/graphics/RectF;

.field private final q:Landroid/graphics/Path;

.field private r:F

.field private final s:Landroid/text/TextPaint;

.field private final t:Lool;

.field private u:Loql;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lotv;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Loqm;->d:Lotv;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 8

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0, p1}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    .line 7
    .line 8
    .line 9
    new-instance v0, Landroid/graphics/drawable/GradientDrawable;

    .line 10
    .line 11
    invoke-direct {v0}, Landroid/graphics/drawable/GradientDrawable;-><init>()V

    .line 12
    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    invoke-virtual {v0, v1}, Landroid/graphics/drawable/GradientDrawable;->setShape(I)V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Loqm;->e:Landroid/graphics/drawable/GradientDrawable;

    .line 19
    .line 20
    const-wide/high16 v0, 0x402c000000000000L    # 14.0

    .line 21
    .line 22
    const/4 v2, 0x1

    .line 23
    invoke-static {v0, v1, p1, v2}, Loqe;->d(DLandroid/content/Context;I)D

    .line 24
    .line 25
    .line 26
    move-result-wide v3

    .line 27
    invoke-static {v3, v4}, Ljava/lang/Math;->ceil(D)D

    .line 28
    .line 29
    .line 30
    move-result-wide v3

    .line 31
    double-to-int v3, v3

    .line 32
    iput v3, p0, Loqm;->a:I

    .line 33
    .line 34
    const-wide/16 v3, 0x0

    .line 35
    .line 36
    invoke-static {v3, v4, p1, v2}, Loqe;->d(DLandroid/content/Context;I)D

    .line 37
    .line 38
    .line 39
    move-result-wide v5

    .line 40
    double-to-float v5, v5

    .line 41
    iput v5, p0, Loqm;->f:F

    .line 42
    .line 43
    invoke-static {v3, v4, p1, v2}, Loqe;->d(DLandroid/content/Context;I)D

    .line 44
    .line 45
    .line 46
    move-result-wide v5

    .line 47
    double-to-float v5, v5

    .line 48
    iput v5, p0, Loqm;->g:F

    .line 49
    .line 50
    invoke-static {v0, v1, p1, v2}, Loqe;->d(DLandroid/content/Context;I)D

    .line 51
    .line 52
    .line 53
    move-result-wide v0

    .line 54
    double-to-float v0, v0

    .line 55
    iput v0, p0, Loqm;->h:F

    .line 56
    .line 57
    invoke-static {v3, v4, p1, v2}, Loqe;->d(DLandroid/content/Context;I)D

    .line 58
    .line 59
    .line 60
    move-result-wide v3

    .line 61
    double-to-float v1, v3

    .line 62
    iput v1, p0, Loqm;->i:F

    .line 63
    .line 64
    const-wide/high16 v3, 0x4000000000000000L    # 2.0

    .line 65
    .line 66
    invoke-static {v3, v4, p1, v2}, Loqe;->d(DLandroid/content/Context;I)D

    .line 67
    .line 68
    .line 69
    move-result-wide v3

    .line 70
    double-to-float v1, v3

    .line 71
    iput v1, p0, Loqm;->j:F

    .line 72
    .line 73
    const-wide/high16 v3, 0x4020000000000000L    # 8.0

    .line 74
    .line 75
    invoke-static {v3, v4, p1, v2}, Loqe;->d(DLandroid/content/Context;I)D

    .line 76
    .line 77
    .line 78
    move-result-wide v3

    .line 79
    double-to-float v1, v3

    .line 80
    iput v1, p0, Loqm;->k:F

    .line 81
    .line 82
    new-instance v3, Landroid/graphics/Paint;

    .line 83
    .line 84
    invoke-direct {v3, v2}, Landroid/graphics/Paint;-><init>(I)V

    .line 85
    .line 86
    .line 87
    sget-object v4, Landroid/graphics/Paint$Style;->FILL:Landroid/graphics/Paint$Style;

    .line 88
    .line 89
    invoke-virtual {v3, v4}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 90
    .line 91
    .line 92
    const/high16 v4, -0x1000000

    .line 93
    .line 94
    invoke-virtual {v3, v4}, Landroid/graphics/Paint;->setColor(I)V

    .line 95
    .line 96
    .line 97
    const/16 v5, 0x33

    .line 98
    .line 99
    invoke-virtual {v3, v5}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 100
    .line 101
    .line 102
    new-instance v6, Landroid/graphics/BlurMaskFilter;

    .line 103
    .line 104
    sget-object v7, Landroid/graphics/BlurMaskFilter$Blur;->NORMAL:Landroid/graphics/BlurMaskFilter$Blur;

    .line 105
    .line 106
    invoke-direct {v6, v0, v7}, Landroid/graphics/BlurMaskFilter;-><init>(FLandroid/graphics/BlurMaskFilter$Blur;)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {v3, v6}, Landroid/graphics/Paint;->setMaskFilter(Landroid/graphics/MaskFilter;)Landroid/graphics/MaskFilter;

    .line 110
    .line 111
    .line 112
    iput-object v3, p0, Loqm;->l:Landroid/graphics/Paint;

    .line 113
    .line 114
    new-instance v0, Landroid/graphics/Paint;

    .line 115
    .line 116
    invoke-direct {v0, v2}, Landroid/graphics/Paint;-><init>(I)V

    .line 117
    .line 118
    .line 119
    sget-object v3, Landroid/graphics/Paint$Style;->FILL:Landroid/graphics/Paint$Style;

    .line 120
    .line 121
    invoke-virtual {v0, v3}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 122
    .line 123
    .line 124
    invoke-virtual {v0, v4}, Landroid/graphics/Paint;->setColor(I)V

    .line 125
    .line 126
    .line 127
    invoke-virtual {v0, v5}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 128
    .line 129
    .line 130
    new-instance v3, Landroid/graphics/BlurMaskFilter;

    .line 131
    .line 132
    sget-object v5, Landroid/graphics/BlurMaskFilter$Blur;->NORMAL:Landroid/graphics/BlurMaskFilter$Blur;

    .line 133
    .line 134
    invoke-direct {v3, v1, v5}, Landroid/graphics/BlurMaskFilter;-><init>(FLandroid/graphics/BlurMaskFilter$Blur;)V

    .line 135
    .line 136
    .line 137
    invoke-virtual {v0, v3}, Landroid/graphics/Paint;->setMaskFilter(Landroid/graphics/MaskFilter;)Landroid/graphics/MaskFilter;

    .line 138
    .line 139
    .line 140
    iput-object v0, p0, Loqm;->m:Landroid/graphics/Paint;

    .line 141
    .line 142
    new-instance v0, Landroid/graphics/RectF;

    .line 143
    .line 144
    invoke-direct {v0}, Landroid/graphics/RectF;-><init>()V

    .line 145
    .line 146
    .line 147
    iput-object v0, p0, Loqm;->n:Landroid/graphics/RectF;

    .line 148
    .line 149
    new-instance v0, Landroid/graphics/RectF;

    .line 150
    .line 151
    invoke-direct {v0}, Landroid/graphics/RectF;-><init>()V

    .line 152
    .line 153
    .line 154
    iput-object v0, p0, Loqm;->o:Landroid/graphics/RectF;

    .line 155
    .line 156
    new-instance v0, Landroid/graphics/RectF;

    .line 157
    .line 158
    invoke-direct {v0}, Landroid/graphics/RectF;-><init>()V

    .line 159
    .line 160
    .line 161
    iput-object v0, p0, Loqm;->p:Landroid/graphics/RectF;

    .line 162
    .line 163
    new-instance v0, Landroid/graphics/Path;

    .line 164
    .line 165
    invoke-direct {v0}, Landroid/graphics/Path;-><init>()V

    .line 166
    .line 167
    .line 168
    iput-object v0, p0, Loqm;->q:Landroid/graphics/Path;

    .line 169
    .line 170
    new-instance v0, Landroid/text/TextPaint;

    .line 171
    .line 172
    invoke-direct {v0}, Landroid/text/TextPaint;-><init>()V

    .line 173
    .line 174
    .line 175
    invoke-virtual {v0, v4}, Landroid/text/TextPaint;->setColor(I)V

    .line 176
    .line 177
    .line 178
    invoke-direct {p0}, Loqm;->e()F

    .line 179
    .line 180
    .line 181
    move-result v1

    .line 182
    invoke-virtual {v0, v1}, Landroid/text/TextPaint;->setTextSize(F)V

    .line 183
    .line 184
    .line 185
    invoke-virtual {v0, v2}, Landroid/text/TextPaint;->setAntiAlias(Z)V

    .line 186
    .line 187
    .line 188
    iput-object v0, p0, Loqm;->s:Landroid/text/TextPaint;

    .line 189
    .line 190
    new-instance v0, Lool;

    .line 191
    .line 192
    sget-object v1, Loou;->E:Lomh;

    .line 193
    .line 194
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object v1

    .line 198
    const-string v3, "getValue(...)"

    .line 199
    .line 200
    invoke-static {v1, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 201
    .line 202
    .line 203
    check-cast v1, Ljava/lang/Number;

    .line 204
    .line 205
    invoke-virtual {v1}, Ljava/lang/Number;->doubleValue()D

    .line 206
    .line 207
    .line 208
    move-result-wide v4

    .line 209
    invoke-static {v4, v5, p1, v2}, Loqe;->d(DLandroid/content/Context;I)D

    .line 210
    .line 211
    .line 212
    move-result-wide v4

    .line 213
    double-to-float v1, v4

    .line 214
    sget-object v4, Loou;->F:Lomh;

    .line 215
    .line 216
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 217
    .line 218
    .line 219
    move-result-object v4

    .line 220
    invoke-static {v4, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 221
    .line 222
    .line 223
    check-cast v4, Ljava/lang/Number;

    .line 224
    .line 225
    invoke-virtual {v4}, Ljava/lang/Number;->doubleValue()D

    .line 226
    .line 227
    .line 228
    move-result-wide v4

    .line 229
    invoke-static {v4, v5, p1, v2}, Loqe;->d(DLandroid/content/Context;I)D

    .line 230
    .line 231
    .line 232
    move-result-wide v4

    .line 233
    double-to-float v4, v4

    .line 234
    sget-object v5, Loou;->G:Lomh;

    .line 235
    .line 236
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 237
    .line 238
    .line 239
    move-result-object v5

    .line 240
    invoke-static {v5, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 241
    .line 242
    .line 243
    check-cast v5, Ljava/lang/Number;

    .line 244
    .line 245
    invoke-virtual {v5}, Ljava/lang/Number;->doubleValue()D

    .line 246
    .line 247
    .line 248
    move-result-wide v5

    .line 249
    invoke-static {v5, v6, p1, v2}, Loqe;->d(DLandroid/content/Context;I)D

    .line 250
    .line 251
    .line 252
    move-result-wide v5

    .line 253
    double-to-float v5, v5

    .line 254
    sget-object v6, Loou;->H:Lomh;

    .line 255
    .line 256
    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    .line 257
    .line 258
    .line 259
    move-result-object v6

    .line 260
    invoke-static {v6, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 261
    .line 262
    .line 263
    check-cast v6, Ljava/lang/Number;

    .line 264
    .line 265
    invoke-virtual {v6}, Ljava/lang/Number;->doubleValue()D

    .line 266
    .line 267
    .line 268
    move-result-wide v6

    .line 269
    invoke-static {v6, v7, p1, v2}, Loqe;->d(DLandroid/content/Context;I)D

    .line 270
    .line 271
    .line 272
    move-result-wide v2

    .line 273
    double-to-float p1, v2

    .line 274
    invoke-direct {v0, v1, v4, v5, p1}, Lool;-><init>(FFFF)V

    .line 275
    .line 276
    .line 277
    invoke-virtual {v0, p0}, Lool;->setCallback(Landroid/graphics/drawable/Drawable$Callback;)V

    .line 278
    .line 279
    .line 280
    iput-object v0, p0, Loqm;->t:Lool;

    .line 281
    .line 282
    const/high16 p1, 0x3f800000    # 1.0f

    .line 283
    .line 284
    iput p1, p0, Loqm;->c:F

    .line 285
    .line 286
    return-void
.end method

.method private final e()F
    .locals 3

    .line 1
    sget-object v0, Loou;->ak:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const-string v1, "getValue(...)"

    .line 8
    .line 9
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    check-cast v0, Ljava/lang/Number;

    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/lang/Number;->doubleValue()D

    .line 15
    .line 16
    .line 17
    move-result-wide v0

    .line 18
    invoke-virtual {p0}, Loqm;->getContext()Landroid/content/Context;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    const-string v2, "getContext(...)"

    .line 23
    .line 24
    invoke-static {p0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    const/4 v2, 0x1

    .line 28
    invoke-static {v0, v1, p0, v2}, Loqe;->d(DLandroid/content/Context;I)D

    .line 29
    .line 30
    .line 31
    move-result-wide v0

    .line 32
    double-to-float p0, v0

    .line 33
    return p0
.end method

.method private final f()I
    .locals 3

    .line 1
    sget-object v0, Loou;->ai:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const-string v1, "getValue(...)"

    .line 8
    .line 9
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    check-cast v0, Ljava/lang/Number;

    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/lang/Number;->doubleValue()D

    .line 15
    .line 16
    .line 17
    move-result-wide v0

    .line 18
    invoke-virtual {p0}, Loqm;->getContext()Landroid/content/Context;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    const-string v2, "getContext(...)"

    .line 23
    .line 24
    invoke-static {p0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    const/4 v2, 0x1

    .line 28
    invoke-static {v0, v1, p0, v2}, Loqe;->d(DLandroid/content/Context;I)D

    .line 29
    .line 30
    .line 31
    move-result-wide v0

    .line 32
    double-to-int p0, v0

    .line 33
    return p0
.end method

.method private final g()I
    .locals 3

    .line 1
    sget-object v0, Loou;->aj:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const-string v1, "getValue(...)"

    .line 8
    .line 9
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    check-cast v0, Ljava/lang/Number;

    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/lang/Number;->doubleValue()D

    .line 15
    .line 16
    .line 17
    move-result-wide v0

    .line 18
    invoke-virtual {p0}, Loqm;->getContext()Landroid/content/Context;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    const-string v2, "getContext(...)"

    .line 23
    .line 24
    invoke-static {p0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    const/4 v2, 0x1

    .line 28
    invoke-static {v0, v1, p0, v2}, Loqe;->d(DLandroid/content/Context;I)D

    .line 29
    .line 30
    .line 31
    move-result-wide v0

    .line 32
    double-to-int p0, v0

    .line 33
    return p0
.end method


# virtual methods
.method public final a(F)V
    .locals 1

    .line 1
    iget v0, p0, Loqm;->c:F

    .line 2
    .line 3
    cmpg-float v0, v0, p1

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iput p1, p0, Loqm;->c:F

    .line 8
    .line 9
    invoke-virtual {p0}, Loqm;->invalidate()V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final b(Loop;)V
    .locals 4

    .line 1
    iget-object v0, p0, Loqm;->s:Landroid/text/TextPaint;

    .line 2
    .line 3
    invoke-direct {p0}, Loqm;->e()F

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-virtual {v0}, Landroid/text/TextPaint;->getTextSize()F

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    iget-object v3, p0, Loqm;->b:Loop;

    .line 12
    .line 13
    invoke-static {v3, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    if-eqz v3, :cond_0

    .line 18
    .line 19
    cmpg-float v2, v2, v1

    .line 20
    .line 21
    if-eqz v2, :cond_3

    .line 22
    .line 23
    :cond_0
    iput-object p1, p0, Loqm;->b:Loop;

    .line 24
    .line 25
    invoke-virtual {v0, v1}, Landroid/text/TextPaint;->setTextSize(F)V

    .line 26
    .line 27
    .line 28
    iget v1, p1, Loop;->c:I

    .line 29
    .line 30
    invoke-virtual {v0, v1}, Landroid/text/TextPaint;->setColor(I)V

    .line 31
    .line 32
    .line 33
    iget-object v1, p1, Loop;->d:Landroid/graphics/Typeface;

    .line 34
    .line 35
    invoke-virtual {v0, v1}, Landroid/text/TextPaint;->setTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;

    .line 36
    .line 37
    .line 38
    iget-object v0, p0, Loqm;->t:Lool;

    .line 39
    .line 40
    iget v1, p1, Loop;->f:I

    .line 41
    .line 42
    invoke-virtual {v0, v1}, Lool;->a(I)V

    .line 43
    .line 44
    .line 45
    iget-object v0, p0, Loqm;->e:Landroid/graphics/drawable/GradientDrawable;

    .line 46
    .line 47
    iget v1, p1, Loop;->e:I

    .line 48
    .line 49
    invoke-virtual {v0, v1}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V

    .line 50
    .line 51
    .line 52
    iget-object v1, p1, Loop;->g:Ljava/lang/Integer;

    .line 53
    .line 54
    iget p1, p1, Loop;->h:I

    .line 55
    .line 56
    if-eqz v1, :cond_1

    .line 57
    .line 58
    if-lez p1, :cond_1

    .line 59
    .line 60
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 61
    .line 62
    .line 63
    move-result v1

    .line 64
    invoke-virtual {v0, p1, v1}, Landroid/graphics/drawable/GradientDrawable;->setStroke(II)V

    .line 65
    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_1
    const/4 p1, 0x0

    .line 69
    invoke-virtual {v0, p1, p1}, Landroid/graphics/drawable/GradientDrawable;->setStroke(II)V

    .line 70
    .line 71
    .line 72
    :goto_0
    iget-object p1, p0, Loqm;->u:Loql;

    .line 73
    .line 74
    if-eqz p1, :cond_2

    .line 75
    .line 76
    iget-object v0, p1, Loql;->a:Landroid/text/StaticLayout;

    .line 77
    .line 78
    invoke-virtual {v0}, Landroid/text/StaticLayout;->getText()Ljava/lang/CharSequence;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    iget v1, p1, Loql;->b:I

    .line 87
    .line 88
    iget-object p1, p1, Loql;->d:Landroid/text/TextDirectionHeuristic;

    .line 89
    .line 90
    invoke-virtual {p0, v0, v1, p1}, Loqm;->c(Ljava/lang/String;ILandroid/text/TextDirectionHeuristic;)V

    .line 91
    .line 92
    .line 93
    :cond_2
    invoke-virtual {p0}, Loqm;->invalidate()V

    .line 94
    .line 95
    .line 96
    :cond_3
    return-void
.end method

.method public final c(Ljava/lang/String;ILandroid/text/TextDirectionHeuristic;)V
    .locals 5

    .line 1
    const-string v0, "textAroundCursor"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "textDirection"

    .line 7
    .line 8
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Loqm;->s:Landroid/text/TextPaint;

    .line 12
    .line 13
    invoke-direct {p0}, Loqm;->e()F

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    invoke-virtual {v0, v1}, Landroid/text/TextPaint;->setTextSize(F)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    const v2, 0x186a0

    .line 25
    .line 26
    .line 27
    const/4 v3, 0x0

    .line 28
    invoke-static {p1, v3, v1, v0, v2}, Landroid/text/StaticLayout$Builder;->obtain(Ljava/lang/CharSequence;IILandroid/text/TextPaint;I)Landroid/text/StaticLayout$Builder;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    sget-object v0, Landroid/text/Layout$Alignment;->ALIGN_NORMAL:Landroid/text/Layout$Alignment;

    .line 33
    .line 34
    invoke-virtual {p1, v0}, Landroid/text/StaticLayout$Builder;->setAlignment(Landroid/text/Layout$Alignment;)Landroid/text/StaticLayout$Builder;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    invoke-virtual {p1, p3}, Landroid/text/StaticLayout$Builder;->setTextDirection(Landroid/text/TextDirectionHeuristic;)Landroid/text/StaticLayout$Builder;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    const/4 v0, 0x1

    .line 43
    invoke-virtual {p1, v0}, Landroid/text/StaticLayout$Builder;->setMaxLines(I)Landroid/text/StaticLayout$Builder;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    invoke-virtual {p1}, Landroid/text/StaticLayout$Builder;->build()Landroid/text/StaticLayout;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    const-string v1, "build(...)"

    .line 52
    .line 53
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {p1, p2}, Landroid/text/StaticLayout;->getPrimaryHorizontal(I)F

    .line 57
    .line 58
    .line 59
    move-result v1

    .line 60
    invoke-virtual {p1, v3}, Landroid/text/StaticLayout;->getLineTop(I)I

    .line 61
    .line 62
    .line 63
    move-result v2

    .line 64
    invoke-virtual {p1, v3}, Landroid/text/StaticLayout;->getLineBottom(I)I

    .line 65
    .line 66
    .line 67
    move-result v3

    .line 68
    new-instance v4, Loql;

    .line 69
    .line 70
    invoke-direct {v4, p1, p2, v1, p3}, Loql;-><init>(Landroid/text/StaticLayout;IFLandroid/text/TextDirectionHeuristic;)V

    .line 71
    .line 72
    .line 73
    iput-object v4, p0, Loqm;->u:Loql;

    .line 74
    .line 75
    sget-object p1, Loou;->I:Lomh;

    .line 76
    .line 77
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object p1

    .line 81
    const-string p2, "getValue(...)"

    .line 82
    .line 83
    invoke-static {p1, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    check-cast p1, Ljava/lang/Number;

    .line 87
    .line 88
    invoke-virtual {p1}, Ljava/lang/Number;->doubleValue()D

    .line 89
    .line 90
    .line 91
    move-result-wide p1

    .line 92
    invoke-virtual {p0}, Loqm;->getContext()Landroid/content/Context;

    .line 93
    .line 94
    .line 95
    move-result-object p3

    .line 96
    const-string v4, "getContext(...)"

    .line 97
    .line 98
    invoke-static {p3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    invoke-static {p1, p2, p3, v0}, Loqe;->d(DLandroid/content/Context;I)D

    .line 102
    .line 103
    .line 104
    move-result-wide p1

    .line 105
    invoke-static {p1, p2}, Ljava/lang/Math;->ceil(D)D

    .line 106
    .line 107
    .line 108
    move-result-wide p1

    .line 109
    double-to-float p1, p1

    .line 110
    const/high16 p2, 0x40000000    # 2.0f

    .line 111
    .line 112
    div-float/2addr p1, p2

    .line 113
    sub-float p2, v1, p1

    .line 114
    .line 115
    add-float/2addr v1, p1

    .line 116
    float-to-int p1, v1

    .line 117
    iget-object p3, p0, Loqm;->t:Lool;

    .line 118
    .line 119
    float-to-int p2, p2

    .line 120
    invoke-virtual {p3, p2, v2, p1, v3}, Lool;->setBounds(IIII)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {p0}, Loqm;->invalidate()V

    .line 124
    .line 125
    .line 126
    return-void
.end method

.method public final d()V
    .locals 5

    .line 1
    invoke-direct {p0}, Loqm;->f()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-direct {p0}, Loqm;->g()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    add-int/2addr v1, v0

    .line 10
    iget v2, p0, Loqm;->a:I

    .line 11
    .line 12
    shl-int/lit8 v2, v2, 0x1

    .line 13
    .line 14
    add-int/2addr v0, v2

    .line 15
    invoke-virtual {p0}, Loqm;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    instance-of v4, v3, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 20
    .line 21
    if-eqz v4, :cond_0

    .line 22
    .line 23
    check-cast v3, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    const/4 v3, 0x0

    .line 27
    :goto_0
    add-int/2addr v1, v2

    .line 28
    if-eqz v3, :cond_1

    .line 29
    .line 30
    iget v2, v3, Landroid/view/ViewGroup$MarginLayoutParams;->width:I

    .line 31
    .line 32
    if-ne v2, v1, :cond_1

    .line 33
    .line 34
    iget v2, v3, Landroid/view/ViewGroup$MarginLayoutParams;->height:I

    .line 35
    .line 36
    if-eq v2, v0, :cond_2

    .line 37
    .line 38
    :cond_1
    new-instance v2, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 39
    .line 40
    invoke-direct {v2, v1, v0}, Landroid/view/ViewGroup$MarginLayoutParams;-><init>(II)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p0, v2}, Loqm;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 44
    .line 45
    .line 46
    :cond_2
    invoke-virtual {p0}, Loqm;->getMeasuredWidth()I

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    if-ne v2, v1, :cond_3

    .line 51
    .line 52
    invoke-virtual {p0}, Loqm;->getMeasuredHeight()I

    .line 53
    .line 54
    .line 55
    move-result v2

    .line 56
    if-eq v2, v0, :cond_4

    .line 57
    .line 58
    :cond_3
    const/high16 v2, 0x40000000    # 2.0f

    .line 59
    .line 60
    invoke-static {v1, v2}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 61
    .line 62
    .line 63
    move-result v1

    .line 64
    invoke-static {v0, v2}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 65
    .line 66
    .line 67
    move-result v0

    .line 68
    invoke-virtual {p0, v1, v0}, Loqm;->measure(II)V

    .line 69
    .line 70
    .line 71
    :cond_4
    return-void
.end method

.method protected final onDraw(Landroid/graphics/Canvas;)V
    .locals 6

    .line 1
    const-string v0, "canvas"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-super {p0, p1}, Landroid/view/View;->onDraw(Landroid/graphics/Canvas;)V

    .line 7
    .line 8
    .line 9
    iget v0, p0, Loqm;->c:F

    .line 10
    .line 11
    invoke-virtual {p0}, Loqm;->getWidth()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    int-to-float v1, v1

    .line 16
    invoke-virtual {p0}, Loqm;->getHeight()I

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    int-to-float v2, v2

    .line 21
    invoke-virtual {p1}, Landroid/graphics/Canvas;->save()I

    .line 22
    .line 23
    .line 24
    move-result v3

    .line 25
    const/high16 v4, 0x40000000    # 2.0f

    .line 26
    .line 27
    div-float/2addr v1, v4

    .line 28
    div-float/2addr v2, v4

    .line 29
    invoke-virtual {p1, v0, v0, v1, v2}, Landroid/graphics/Canvas;->scale(FFFF)V

    .line 30
    .line 31
    .line 32
    :try_start_0
    iget-object v0, p0, Loqm;->o:Landroid/graphics/RectF;

    .line 33
    .line 34
    iget v1, p0, Loqm;->r:F

    .line 35
    .line 36
    iget-object v2, p0, Loqm;->l:Landroid/graphics/Paint;

    .line 37
    .line 38
    invoke-virtual {p1, v0, v1, v1, v2}, Landroid/graphics/Canvas;->drawRoundRect(Landroid/graphics/RectF;FFLandroid/graphics/Paint;)V

    .line 39
    .line 40
    .line 41
    iget-object v0, p0, Loqm;->p:Landroid/graphics/RectF;

    .line 42
    .line 43
    iget v1, p0, Loqm;->r:F

    .line 44
    .line 45
    iget-object v2, p0, Loqm;->m:Landroid/graphics/Paint;

    .line 46
    .line 47
    invoke-virtual {p1, v0, v1, v1, v2}, Landroid/graphics/Canvas;->drawRoundRect(Landroid/graphics/RectF;FFLandroid/graphics/Paint;)V

    .line 48
    .line 49
    .line 50
    iget-object v0, p0, Loqm;->e:Landroid/graphics/drawable/GradientDrawable;

    .line 51
    .line 52
    invoke-virtual {v0, p1}, Landroid/graphics/drawable/GradientDrawable;->draw(Landroid/graphics/Canvas;)V

    .line 53
    .line 54
    .line 55
    iget-object v0, p0, Loqm;->u:Loql;

    .line 56
    .line 57
    if-eqz v0, :cond_0

    .line 58
    .line 59
    invoke-virtual {p1}, Landroid/graphics/Canvas;->getHeight()I

    .line 60
    .line 61
    .line 62
    move-result v1

    .line 63
    iget-object v2, v0, Loql;->a:Landroid/text/StaticLayout;

    .line 64
    .line 65
    invoke-virtual {v2}, Landroid/text/StaticLayout;->getHeight()I

    .line 66
    .line 67
    .line 68
    move-result v5

    .line 69
    sub-int/2addr v1, v5

    .line 70
    int-to-float v1, v1

    .line 71
    div-float/2addr v1, v4

    .line 72
    invoke-virtual {p1}, Landroid/graphics/Canvas;->getWidth()I

    .line 73
    .line 74
    .line 75
    move-result v5

    .line 76
    int-to-float v5, v5

    .line 77
    div-float/2addr v5, v4

    .line 78
    iget v0, v0, Loql;->c:F

    .line 79
    .line 80
    sub-float/2addr v5, v0

    .line 81
    iget-object v0, p0, Loqm;->q:Landroid/graphics/Path;

    .line 82
    .line 83
    invoke-virtual {p1}, Landroid/graphics/Canvas;->save()I

    .line 84
    .line 85
    .line 86
    move-result v4

    .line 87
    invoke-virtual {p1, v0}, Landroid/graphics/Canvas;->clipPath(Landroid/graphics/Path;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 88
    .line 89
    .line 90
    :try_start_1
    invoke-virtual {p1}, Landroid/graphics/Canvas;->save()I

    .line 91
    .line 92
    .line 93
    move-result v0

    .line 94
    invoke-virtual {p1, v5, v1}, Landroid/graphics/Canvas;->translate(FF)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 95
    .line 96
    .line 97
    :try_start_2
    invoke-virtual {v2, p1}, Landroid/text/StaticLayout;->draw(Landroid/graphics/Canvas;)V

    .line 98
    .line 99
    .line 100
    iget-object p0, p0, Loqm;->t:Lool;

    .line 101
    .line 102
    invoke-virtual {p0, p1}, Lool;->draw(Landroid/graphics/Canvas;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 103
    .line 104
    .line 105
    :try_start_3
    invoke-virtual {p1, v0}, Landroid/graphics/Canvas;->restoreToCount(I)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 106
    .line 107
    .line 108
    :try_start_4
    invoke-virtual {p1, v4}, Landroid/graphics/Canvas;->restoreToCount(I)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 109
    .line 110
    .line 111
    goto :goto_0

    .line 112
    :catchall_0
    move-exception p0

    .line 113
    :try_start_5
    invoke-virtual {p1, v0}, Landroid/graphics/Canvas;->restoreToCount(I)V

    .line 114
    .line 115
    .line 116
    throw p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 117
    :catchall_1
    move-exception p0

    .line 118
    :try_start_6
    invoke-virtual {p1, v4}, Landroid/graphics/Canvas;->restoreToCount(I)V

    .line 119
    .line 120
    .line 121
    throw p0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 122
    :cond_0
    :goto_0
    invoke-virtual {p1, v3}, Landroid/graphics/Canvas;->restoreToCount(I)V

    .line 123
    .line 124
    .line 125
    return-void

    .line 126
    :catchall_2
    move-exception p0

    .line 127
    invoke-virtual {p1, v3}, Landroid/graphics/Canvas;->restoreToCount(I)V

    .line 128
    .line 129
    .line 130
    throw p0
.end method

.method protected final onMeasure(II)V
    .locals 3

    .line 1
    invoke-direct {p0}, Loqm;->f()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-direct {p0}, Loqm;->g()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    add-int/2addr v1, v0

    .line 10
    iget v2, p0, Loqm;->a:I

    .line 11
    .line 12
    shl-int/lit8 v2, v2, 0x1

    .line 13
    .line 14
    add-int/2addr v0, v2

    .line 15
    add-int/2addr v1, v2

    .line 16
    invoke-static {v1, p1}, Landroid/view/View;->resolveSize(II)I

    .line 17
    .line 18
    .line 19
    move-result p1

    .line 20
    invoke-static {v0, p2}, Landroid/view/View;->resolveSize(II)I

    .line 21
    .line 22
    .line 23
    move-result p2

    .line 24
    invoke-virtual {p0, p1, p2}, Loqm;->setMeasuredDimension(II)V

    .line 25
    .line 26
    .line 27
    return-void
.end method

.method protected final onSizeChanged(IIII)V
    .locals 2

    .line 1
    invoke-super {p0, p1, p2, p3, p4}, Landroid/view/View;->onSizeChanged(IIII)V

    .line 2
    .line 3
    .line 4
    int-to-float p2, p2

    .line 5
    iget p3, p0, Loqm;->a:I

    .line 6
    .line 7
    int-to-float p1, p1

    .line 8
    iget-object p4, p0, Loqm;->n:Landroid/graphics/RectF;

    .line 9
    .line 10
    int-to-float p3, p3

    .line 11
    sub-float/2addr p2, p3

    .line 12
    sub-float/2addr p1, p3

    .line 13
    invoke-static {p1, p3}, Lacyo;->p(FF)F

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    invoke-static {p2, p3}, Lacyo;->p(FF)F

    .line 18
    .line 19
    .line 20
    move-result p2

    .line 21
    invoke-virtual {p4, p3, p3, p1, p2}, Landroid/graphics/RectF;->set(FFFF)V

    .line 22
    .line 23
    .line 24
    iget-object p1, p0, Loqm;->o:Landroid/graphics/RectF;

    .line 25
    .line 26
    invoke-virtual {p1, p4}, Landroid/graphics/RectF;->set(Landroid/graphics/RectF;)V

    .line 27
    .line 28
    .line 29
    iget p2, p0, Loqm;->f:F

    .line 30
    .line 31
    iget p3, p0, Loqm;->g:F

    .line 32
    .line 33
    invoke-virtual {p1, p2, p3}, Landroid/graphics/RectF;->offset(FF)V

    .line 34
    .line 35
    .line 36
    iget-object p1, p0, Loqm;->p:Landroid/graphics/RectF;

    .line 37
    .line 38
    invoke-virtual {p1, p4}, Landroid/graphics/RectF;->set(Landroid/graphics/RectF;)V

    .line 39
    .line 40
    .line 41
    iget p2, p0, Loqm;->i:F

    .line 42
    .line 43
    iget p3, p0, Loqm;->j:F

    .line 44
    .line 45
    invoke-virtual {p1, p2, p3}, Landroid/graphics/RectF;->offset(FF)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {p4}, Landroid/graphics/RectF;->height()F

    .line 49
    .line 50
    .line 51
    move-result p1

    .line 52
    const/high16 p2, 0x40000000    # 2.0f

    .line 53
    .line 54
    div-float/2addr p1, p2

    .line 55
    iput p1, p0, Loqm;->r:F

    .line 56
    .line 57
    iget p1, p4, Landroid/graphics/RectF;->left:F

    .line 58
    .line 59
    float-to-int p1, p1

    .line 60
    iget p2, p4, Landroid/graphics/RectF;->top:F

    .line 61
    .line 62
    float-to-int p2, p2

    .line 63
    iget p3, p4, Landroid/graphics/RectF;->right:F

    .line 64
    .line 65
    float-to-int p3, p3

    .line 66
    iget v0, p4, Landroid/graphics/RectF;->bottom:F

    .line 67
    .line 68
    float-to-int v0, v0

    .line 69
    iget-object v1, p0, Loqm;->e:Landroid/graphics/drawable/GradientDrawable;

    .line 70
    .line 71
    invoke-virtual {v1, p1, p2, p3, v0}, Landroid/graphics/drawable/GradientDrawable;->setBounds(IIII)V

    .line 72
    .line 73
    .line 74
    iget p1, p0, Loqm;->r:F

    .line 75
    .line 76
    invoke-virtual {v1, p1}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V

    .line 77
    .line 78
    .line 79
    iget-object p1, p0, Loqm;->q:Landroid/graphics/Path;

    .line 80
    .line 81
    invoke-virtual {p1}, Landroid/graphics/Path;->reset()V

    .line 82
    .line 83
    .line 84
    iget p0, p0, Loqm;->r:F

    .line 85
    .line 86
    sget-object p2, Landroid/graphics/Path$Direction;->CW:Landroid/graphics/Path$Direction;

    .line 87
    .line 88
    invoke-virtual {p1, p4, p0, p0, p2}, Landroid/graphics/Path;->addRoundRect(Landroid/graphics/RectF;FFLandroid/graphics/Path$Direction;)V

    .line 89
    .line 90
    .line 91
    return-void
.end method

.method protected final verifyDrawable(Landroid/graphics/drawable/Drawable;)Z
    .locals 1

    .line 1
    const-string v0, "who"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-super {p0, p1}, Landroid/view/View;->verifyDrawable(Landroid/graphics/drawable/Drawable;)Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    iget-object p0, p0, Loqm;->t:Lool;

    .line 13
    .line 14
    if-eq p1, p0, :cond_0

    .line 15
    .line 16
    const/4 p0, 0x0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 p0, 0x1

    .line 19
    :goto_0
    return p0
.end method
