.class public abstract Ldif;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldfd;
.implements Ldft;
.implements Ldgx;


# instance fields
.field final a:Landroid/graphics/Matrix;

.field final b:Lden;

.field public final c:Ldii;

.field public d:Ldgc;

.field public e:Ldif;

.field public f:Ldif;

.field final g:Ldgo;

.field h:F

.field i:Landroid/graphics/BlurMaskFilter;

.field private final j:Landroid/graphics/Path;

.field private final k:Landroid/graphics/Matrix;

.field private final l:Landroid/graphics/Matrix;

.field private final m:Landroid/graphics/Paint;

.field private final n:Landroid/graphics/Paint;

.field private final o:Landroid/graphics/Paint;

.field private final p:Landroid/graphics/Paint;

.field private final q:Landroid/graphics/Paint;

.field private final r:Landroid/graphics/RectF;

.field private final s:Landroid/graphics/RectF;

.field private final t:Landroid/graphics/RectF;

.field private final u:Landroid/graphics/RectF;

.field private final v:Landroid/graphics/RectF;

.field private w:Ljava/util/List;

.field private final x:Ljava/util/List;

.field private y:Z

.field private z:Laxn;


# direct methods
.method public constructor <init>(Lden;Ldii;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/graphics/Path;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/graphics/Path;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Ldif;->j:Landroid/graphics/Path;

    .line 10
    .line 11
    new-instance v0, Landroid/graphics/Matrix;

    .line 12
    .line 13
    invoke-direct {v0}, Landroid/graphics/Matrix;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Ldif;->k:Landroid/graphics/Matrix;

    .line 17
    .line 18
    new-instance v0, Landroid/graphics/Matrix;

    .line 19
    .line 20
    invoke-direct {v0}, Landroid/graphics/Matrix;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Ldif;->l:Landroid/graphics/Matrix;

    .line 24
    .line 25
    new-instance v0, Ldez;

    .line 26
    .line 27
    const/4 v1, 0x1

    .line 28
    invoke-direct {v0, v1}, Landroid/graphics/Paint;-><init>(I)V

    .line 29
    .line 30
    .line 31
    iput-object v0, p0, Ldif;->m:Landroid/graphics/Paint;

    .line 32
    .line 33
    new-instance v0, Ldez;

    .line 34
    .line 35
    sget-object v2, Landroid/graphics/PorterDuff$Mode;->DST_IN:Landroid/graphics/PorterDuff$Mode;

    .line 36
    .line 37
    const/4 v3, 0x0

    .line 38
    invoke-direct {v0, v2, v3}, Ldez;-><init>(Landroid/graphics/PorterDuff$Mode;[B)V

    .line 39
    .line 40
    .line 41
    iput-object v0, p0, Ldif;->n:Landroid/graphics/Paint;

    .line 42
    .line 43
    new-instance v0, Ldez;

    .line 44
    .line 45
    sget-object v2, Landroid/graphics/PorterDuff$Mode;->DST_OUT:Landroid/graphics/PorterDuff$Mode;

    .line 46
    .line 47
    invoke-direct {v0, v2, v3}, Ldez;-><init>(Landroid/graphics/PorterDuff$Mode;[B)V

    .line 48
    .line 49
    .line 50
    iput-object v0, p0, Ldif;->o:Landroid/graphics/Paint;

    .line 51
    .line 52
    new-instance v0, Ldez;

    .line 53
    .line 54
    invoke-direct {v0, v1}, Landroid/graphics/Paint;-><init>(I)V

    .line 55
    .line 56
    .line 57
    iput-object v0, p0, Ldif;->p:Landroid/graphics/Paint;

    .line 58
    .line 59
    new-instance v2, Ldez;

    .line 60
    .line 61
    sget-object v3, Landroid/graphics/PorterDuff$Mode;->CLEAR:Landroid/graphics/PorterDuff$Mode;

    .line 62
    .line 63
    invoke-direct {v2, v3}, Ldez;-><init>(Landroid/graphics/PorterDuff$Mode;)V

    .line 64
    .line 65
    .line 66
    iput-object v2, p0, Ldif;->q:Landroid/graphics/Paint;

    .line 67
    .line 68
    new-instance v2, Landroid/graphics/RectF;

    .line 69
    .line 70
    invoke-direct {v2}, Landroid/graphics/RectF;-><init>()V

    .line 71
    .line 72
    .line 73
    iput-object v2, p0, Ldif;->r:Landroid/graphics/RectF;

    .line 74
    .line 75
    new-instance v2, Landroid/graphics/RectF;

    .line 76
    .line 77
    invoke-direct {v2}, Landroid/graphics/RectF;-><init>()V

    .line 78
    .line 79
    .line 80
    iput-object v2, p0, Ldif;->s:Landroid/graphics/RectF;

    .line 81
    .line 82
    new-instance v2, Landroid/graphics/RectF;

    .line 83
    .line 84
    invoke-direct {v2}, Landroid/graphics/RectF;-><init>()V

    .line 85
    .line 86
    .line 87
    iput-object v2, p0, Ldif;->t:Landroid/graphics/RectF;

    .line 88
    .line 89
    new-instance v2, Landroid/graphics/RectF;

    .line 90
    .line 91
    invoke-direct {v2}, Landroid/graphics/RectF;-><init>()V

    .line 92
    .line 93
    .line 94
    iput-object v2, p0, Ldif;->u:Landroid/graphics/RectF;

    .line 95
    .line 96
    new-instance v2, Landroid/graphics/RectF;

    .line 97
    .line 98
    invoke-direct {v2}, Landroid/graphics/RectF;-><init>()V

    .line 99
    .line 100
    .line 101
    iput-object v2, p0, Ldif;->v:Landroid/graphics/RectF;

    .line 102
    .line 103
    new-instance v2, Landroid/graphics/Matrix;

    .line 104
    .line 105
    invoke-direct {v2}, Landroid/graphics/Matrix;-><init>()V

    .line 106
    .line 107
    .line 108
    iput-object v2, p0, Ldif;->a:Landroid/graphics/Matrix;

    .line 109
    .line 110
    new-instance v2, Ljava/util/ArrayList;

    .line 111
    .line 112
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 113
    .line 114
    .line 115
    iput-object v2, p0, Ldif;->x:Ljava/util/List;

    .line 116
    .line 117
    iput-boolean v1, p0, Ldif;->y:Z

    .line 118
    .line 119
    const/4 v2, 0x0

    .line 120
    iput v2, p0, Ldif;->h:F

    .line 121
    .line 122
    iput-object p1, p0, Ldif;->b:Lden;

    .line 123
    .line 124
    iput-object p2, p0, Ldif;->c:Ldii;

    .line 125
    .line 126
    iget-object p1, p2, Ldii;->c:Ljava/lang/String;

    .line 127
    .line 128
    iget p1, p2, Ldii;->u:I

    .line 129
    .line 130
    const/4 v2, 0x3

    .line 131
    if-ne p1, v2, :cond_0

    .line 132
    .line 133
    new-instance p1, Landroid/graphics/PorterDuffXfermode;

    .line 134
    .line 135
    sget-object v2, Landroid/graphics/PorterDuff$Mode;->DST_OUT:Landroid/graphics/PorterDuff$Mode;

    .line 136
    .line 137
    invoke-direct {p1, v2}, Landroid/graphics/PorterDuffXfermode;-><init>(Landroid/graphics/PorterDuff$Mode;)V

    .line 138
    .line 139
    .line 140
    invoke-virtual {v0, p1}, Landroid/graphics/Paint;->setXfermode(Landroid/graphics/Xfermode;)Landroid/graphics/Xfermode;

    .line 141
    .line 142
    .line 143
    goto :goto_0

    .line 144
    :cond_0
    new-instance p1, Landroid/graphics/PorterDuffXfermode;

    .line 145
    .line 146
    sget-object v2, Landroid/graphics/PorterDuff$Mode;->DST_IN:Landroid/graphics/PorterDuff$Mode;

    .line 147
    .line 148
    invoke-direct {p1, v2}, Landroid/graphics/PorterDuffXfermode;-><init>(Landroid/graphics/PorterDuff$Mode;)V

    .line 149
    .line 150
    .line 151
    invoke-virtual {v0, p1}, Landroid/graphics/Paint;->setXfermode(Landroid/graphics/Xfermode;)Landroid/graphics/Xfermode;

    .line 152
    .line 153
    .line 154
    :goto_0
    iget-object p1, p2, Ldii;->h:Ldhk;

    .line 155
    .line 156
    new-instance v0, Ldgo;

    .line 157
    .line 158
    invoke-direct {v0, p1}, Ldgo;-><init>(Ldhk;)V

    .line 159
    .line 160
    .line 161
    iput-object v0, p0, Ldif;->g:Ldgo;

    .line 162
    .line 163
    invoke-virtual {v0, p0}, Ldgo;->d(Ldft;)V

    .line 164
    .line 165
    .line 166
    iget-object p1, p2, Ldii;->g:Ljava/util/List;

    .line 167
    .line 168
    if-eqz p1, :cond_2

    .line 169
    .line 170
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 171
    .line 172
    .line 173
    move-result p1

    .line 174
    if-nez p1, :cond_2

    .line 175
    .line 176
    new-instance p1, Laxn;

    .line 177
    .line 178
    iget-object p2, p2, Ldii;->g:Ljava/util/List;

    .line 179
    .line 180
    invoke-direct {p1, p2}, Laxn;-><init>(Ljava/util/List;)V

    .line 181
    .line 182
    .line 183
    iput-object p1, p0, Ldif;->z:Laxn;

    .line 184
    .line 185
    iget-object p1, p1, Laxn;->a:Ljava/lang/Object;

    .line 186
    .line 187
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 188
    .line 189
    .line 190
    move-result-object p1

    .line 191
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 192
    .line 193
    .line 194
    move-result p2

    .line 195
    if-eqz p2, :cond_1

    .line 196
    .line 197
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    move-result-object p2

    .line 201
    check-cast p2, Ldfy;

    .line 202
    .line 203
    invoke-virtual {p2, p0}, Ldfy;->h(Ldft;)V

    .line 204
    .line 205
    .line 206
    goto :goto_1

    .line 207
    :cond_1
    iget-object p1, p0, Ldif;->z:Laxn;

    .line 208
    .line 209
    iget-object p1, p1, Laxn;->b:Ljava/lang/Object;

    .line 210
    .line 211
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 212
    .line 213
    .line 214
    move-result-object p1

    .line 215
    :goto_2
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 216
    .line 217
    .line 218
    move-result p2

    .line 219
    if-eqz p2, :cond_2

    .line 220
    .line 221
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 222
    .line 223
    .line 224
    move-result-object p2

    .line 225
    check-cast p2, Ldfy;

    .line 226
    .line 227
    invoke-virtual {p0, p2}, Ldif;->i(Ldfy;)V

    .line 228
    .line 229
    .line 230
    invoke-virtual {p2, p0}, Ldfy;->h(Ldft;)V

    .line 231
    .line 232
    .line 233
    goto :goto_2

    .line 234
    :cond_2
    iget-object p1, p0, Ldif;->c:Ldii;

    .line 235
    .line 236
    iget-object p1, p1, Ldii;->r:Ljava/util/List;

    .line 237
    .line 238
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 239
    .line 240
    .line 241
    move-result p1

    .line 242
    if-nez p1, :cond_4

    .line 243
    .line 244
    new-instance p1, Ldgc;

    .line 245
    .line 246
    iget-object p2, p0, Ldif;->c:Ldii;

    .line 247
    .line 248
    iget-object p2, p2, Ldii;->r:Ljava/util/List;

    .line 249
    .line 250
    invoke-direct {p1, p2}, Ldgc;-><init>(Ljava/util/List;)V

    .line 251
    .line 252
    .line 253
    iput-object p1, p0, Ldif;->d:Ldgc;

    .line 254
    .line 255
    iput-boolean v1, p1, Ldfy;->b:Z

    .line 256
    .line 257
    new-instance p2, Ldie;

    .line 258
    .line 259
    invoke-direct {p2, p0}, Ldie;-><init>(Ldif;)V

    .line 260
    .line 261
    .line 262
    invoke-virtual {p1, p2}, Ldgc;->h(Ldft;)V

    .line 263
    .line 264
    .line 265
    iget-object p1, p0, Ldif;->d:Ldgc;

    .line 266
    .line 267
    invoke-virtual {p1}, Ldgc;->e()Ljava/lang/Object;

    .line 268
    .line 269
    .line 270
    move-result-object p1

    .line 271
    check-cast p1, Ljava/lang/Float;

    .line 272
    .line 273
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 274
    .line 275
    .line 276
    move-result p1

    .line 277
    const/high16 p2, 0x3f800000    # 1.0f

    .line 278
    .line 279
    cmpl-float p1, p1, p2

    .line 280
    .line 281
    if-eqz p1, :cond_3

    .line 282
    .line 283
    const/4 v1, 0x0

    .line 284
    :cond_3
    invoke-virtual {p0, v1}, Ldif;->n(Z)V

    .line 285
    .line 286
    .line 287
    iget-object p1, p0, Ldif;->d:Ldgc;

    .line 288
    .line 289
    invoke-virtual {p0, p1}, Ldif;->i(Ldfy;)V

    .line 290
    .line 291
    .line 292
    goto :goto_3

    .line 293
    :cond_4
    invoke-virtual {p0, v1}, Ldif;->n(Z)V

    .line 294
    .line 295
    .line 296
    :goto_3
    return-void
.end method

.method private final s()V
    .locals 2

    .line 1
    iget-object v0, p0, Ldif;->w:Ljava/util/List;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Ldif;->f:Ldif;

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 10
    .line 11
    iput-object v0, p0, Ldif;->w:Ljava/util/List;

    .line 12
    .line 13
    goto :goto_1

    .line 14
    :cond_0
    new-instance v0, Ljava/util/ArrayList;

    .line 15
    .line 16
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object v0, p0, Ldif;->w:Ljava/util/List;

    .line 20
    .line 21
    iget-object v0, p0, Ldif;->f:Ldif;

    .line 22
    .line 23
    :goto_0
    if-eqz v0, :cond_1

    .line 24
    .line 25
    iget-object v1, p0, Ldif;->w:Ljava/util/List;

    .line 26
    .line 27
    invoke-interface {v1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 28
    .line 29
    .line 30
    iget-object v0, v0, Ldif;->f:Ldif;

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_1
    :goto_1
    return-void
.end method

.method private final t(Landroid/graphics/Canvas;)V
    .locals 9

    .line 1
    iget-object v0, p0, Ldif;->r:Landroid/graphics/RectF;

    .line 2
    .line 3
    iget v1, v0, Landroid/graphics/RectF;->left:F

    .line 4
    .line 5
    const/high16 v2, -0x40800000    # -1.0f

    .line 6
    .line 7
    add-float v4, v1, v2

    .line 8
    .line 9
    iget v1, v0, Landroid/graphics/RectF;->top:F

    .line 10
    .line 11
    add-float v5, v1, v2

    .line 12
    .line 13
    iget v1, v0, Landroid/graphics/RectF;->right:F

    .line 14
    .line 15
    const/high16 v2, 0x3f800000    # 1.0f

    .line 16
    .line 17
    add-float v6, v1, v2

    .line 18
    .line 19
    iget v0, v0, Landroid/graphics/RectF;->bottom:F

    .line 20
    .line 21
    add-float v7, v0, v2

    .line 22
    .line 23
    iget-object v8, p0, Ldif;->q:Landroid/graphics/Paint;

    .line 24
    .line 25
    move-object v3, p1

    .line 26
    invoke-virtual/range {v3 .. v8}, Landroid/graphics/Canvas;->drawRect(FFFFLandroid/graphics/Paint;)V

    .line 27
    .line 28
    .line 29
    return-void
.end method

.method private final u()V
    .locals 0

    .line 1
    iget-object p0, p0, Ldif;->b:Lden;

    .line 2
    .line 3
    invoke-virtual {p0}, Lden;->invalidateSelf()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method private final v()V
    .locals 1

    .line 1
    iget-object v0, p0, Ldif;->b:Lden;

    .line 2
    .line 3
    iget-object v0, v0, Lden;->a:Ldec;

    .line 4
    .line 5
    iget-object v0, v0, Ldec;->o:Lfhf;

    .line 6
    .line 7
    iget-object p0, p0, Ldif;->c:Ldii;

    .line 8
    .line 9
    iget-object p0, p0, Ldii;->c:Ljava/lang/String;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public a(Ljava/lang/Object;Ldkq;)V
    .locals 0

    .line 1
    iget-object p0, p0, Ldif;->g:Ldgo;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Ldgo;->e(Ljava/lang/Object;Ldkq;)Z

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final b(Landroid/graphics/Canvas;Landroid/graphics/Matrix;I)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    iget-boolean v3, v0, Ldif;->y:Z

    .line 8
    .line 9
    if-eqz v3, :cond_1c

    .line 10
    .line 11
    iget-object v3, v0, Ldif;->c:Ldii;

    .line 12
    .line 13
    iget-boolean v4, v3, Ldii;->s:Z

    .line 14
    .line 15
    if-nez v4, :cond_1c

    .line 16
    .line 17
    invoke-direct {v0}, Ldif;->s()V

    .line 18
    .line 19
    .line 20
    iget-object v4, v0, Ldif;->k:Landroid/graphics/Matrix;

    .line 21
    .line 22
    invoke-virtual {v4}, Landroid/graphics/Matrix;->reset()V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v4, v2}, Landroid/graphics/Matrix;->set(Landroid/graphics/Matrix;)V

    .line 26
    .line 27
    .line 28
    iget-object v5, v0, Ldif;->w:Ljava/util/List;

    .line 29
    .line 30
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 31
    .line 32
    .line 33
    move-result v5

    .line 34
    add-int/lit8 v5, v5, -0x1

    .line 35
    .line 36
    :goto_0
    if-ltz v5, :cond_0

    .line 37
    .line 38
    iget-object v6, v0, Ldif;->w:Ljava/util/List;

    .line 39
    .line 40
    invoke-interface {v6, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v6

    .line 44
    check-cast v6, Ldif;

    .line 45
    .line 46
    iget-object v6, v6, Ldif;->g:Ldgo;

    .line 47
    .line 48
    invoke-virtual {v6}, Ldgo;->a()Landroid/graphics/Matrix;

    .line 49
    .line 50
    .line 51
    move-result-object v6

    .line 52
    invoke-virtual {v4, v6}, Landroid/graphics/Matrix;->preConcat(Landroid/graphics/Matrix;)Z

    .line 53
    .line 54
    .line 55
    add-int/lit8 v5, v5, -0x1

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_0
    iget-object v5, v0, Ldif;->g:Ldgo;

    .line 59
    .line 60
    iget-object v6, v5, Ldgo;->e:Ldfy;

    .line 61
    .line 62
    const/16 v7, 0x64

    .line 63
    .line 64
    if-eqz v6, :cond_1

    .line 65
    .line 66
    invoke-virtual {v6}, Ldfy;->e()Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v6

    .line 70
    check-cast v6, Ljava/lang/Integer;

    .line 71
    .line 72
    if-eqz v6, :cond_1

    .line 73
    .line 74
    invoke-virtual {v6}, Ljava/lang/Integer;->intValue()I

    .line 75
    .line 76
    .line 77
    move-result v7

    .line 78
    :cond_1
    move/from16 v6, p3

    .line 79
    .line 80
    int-to-float v6, v6

    .line 81
    invoke-virtual {v0}, Ldif;->p()Z

    .line 82
    .line 83
    .line 84
    move-result v8

    .line 85
    const/high16 v9, 0x437f0000    # 255.0f

    .line 86
    .line 87
    div-float/2addr v6, v9

    .line 88
    int-to-float v7, v7

    .line 89
    mul-float/2addr v6, v7

    .line 90
    const/high16 v7, 0x42c80000    # 100.0f

    .line 91
    .line 92
    div-float/2addr v6, v7

    .line 93
    mul-float/2addr v6, v9

    .line 94
    float-to-int v6, v6

    .line 95
    if-nez v8, :cond_2

    .line 96
    .line 97
    invoke-virtual {v0}, Ldif;->o()Z

    .line 98
    .line 99
    .line 100
    move-result v7

    .line 101
    if-nez v7, :cond_2

    .line 102
    .line 103
    invoke-virtual {v5}, Ldgo;->a()Landroid/graphics/Matrix;

    .line 104
    .line 105
    .line 106
    move-result-object v2

    .line 107
    invoke-virtual {v4, v2}, Landroid/graphics/Matrix;->preConcat(Landroid/graphics/Matrix;)Z

    .line 108
    .line 109
    .line 110
    invoke-virtual {v0, v1, v4, v6}, Ldif;->j(Landroid/graphics/Canvas;Landroid/graphics/Matrix;I)V

    .line 111
    .line 112
    .line 113
    invoke-direct {v0}, Ldif;->v()V

    .line 114
    .line 115
    .line 116
    return-void

    .line 117
    :cond_2
    iget-object v7, v0, Ldif;->r:Landroid/graphics/RectF;

    .line 118
    .line 119
    const/4 v8, 0x0

    .line 120
    invoke-virtual {v0, v7, v4, v8}, Ldif;->c(Landroid/graphics/RectF;Landroid/graphics/Matrix;Z)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {v0}, Ldif;->p()Z

    .line 124
    .line 125
    .line 126
    move-result v9

    .line 127
    const/4 v10, 0x3

    .line 128
    const/4 v11, 0x1

    .line 129
    const/4 v12, 0x0

    .line 130
    if-eqz v9, :cond_3

    .line 131
    .line 132
    iget v3, v3, Ldii;->u:I

    .line 133
    .line 134
    if-eq v3, v10, :cond_3

    .line 135
    .line 136
    iget-object v3, v0, Ldif;->u:Landroid/graphics/RectF;

    .line 137
    .line 138
    invoke-virtual {v3, v12, v12, v12, v12}, Landroid/graphics/RectF;->set(FFFF)V

    .line 139
    .line 140
    .line 141
    iget-object v9, v0, Ldif;->e:Ldif;

    .line 142
    .line 143
    invoke-virtual {v9, v3, v2, v11}, Ldif;->c(Landroid/graphics/RectF;Landroid/graphics/Matrix;Z)V

    .line 144
    .line 145
    .line 146
    invoke-virtual {v7, v3}, Landroid/graphics/RectF;->intersect(Landroid/graphics/RectF;)Z

    .line 147
    .line 148
    .line 149
    move-result v3

    .line 150
    if-nez v3, :cond_3

    .line 151
    .line 152
    invoke-virtual {v7, v12, v12, v12, v12}, Landroid/graphics/RectF;->set(FFFF)V

    .line 153
    .line 154
    .line 155
    :cond_3
    invoke-virtual {v5}, Ldgo;->a()Landroid/graphics/Matrix;

    .line 156
    .line 157
    .line 158
    move-result-object v3

    .line 159
    invoke-virtual {v4, v3}, Landroid/graphics/Matrix;->preConcat(Landroid/graphics/Matrix;)Z

    .line 160
    .line 161
    .line 162
    iget-object v3, v0, Ldif;->t:Landroid/graphics/RectF;

    .line 163
    .line 164
    invoke-virtual {v3, v12, v12, v12, v12}, Landroid/graphics/RectF;->set(FFFF)V

    .line 165
    .line 166
    .line 167
    invoke-virtual {v0}, Ldif;->o()Z

    .line 168
    .line 169
    .line 170
    move-result v5

    .line 171
    const/4 v9, 0x2

    .line 172
    if-nez v5, :cond_4

    .line 173
    .line 174
    move v3, v12

    .line 175
    const/16 p3, 0x0

    .line 176
    .line 177
    goto/16 :goto_4

    .line 178
    .line 179
    :cond_4
    iget-object v5, v0, Ldif;->z:Laxn;

    .line 180
    .line 181
    iget-object v5, v5, Laxn;->c:Ljava/lang/Object;

    .line 182
    .line 183
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 184
    .line 185
    .line 186
    move-result v5

    .line 187
    move v14, v8

    .line 188
    :goto_1
    if-ge v14, v5, :cond_9

    .line 189
    .line 190
    iget-object v15, v0, Ldif;->z:Laxn;

    .line 191
    .line 192
    iget-object v15, v15, Laxn;->c:Ljava/lang/Object;

    .line 193
    .line 194
    invoke-interface {v15, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object v15

    .line 198
    check-cast v15, Ldhs;

    .line 199
    .line 200
    const/16 p3, 0x0

    .line 201
    .line 202
    iget-object v13, v0, Ldif;->z:Laxn;

    .line 203
    .line 204
    iget-object v13, v13, Laxn;->a:Ljava/lang/Object;

    .line 205
    .line 206
    invoke-interface {v13, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 207
    .line 208
    .line 209
    move-result-object v13

    .line 210
    check-cast v13, Ldfy;

    .line 211
    .line 212
    invoke-virtual {v13}, Ldfy;->e()Ljava/lang/Object;

    .line 213
    .line 214
    .line 215
    move-result-object v13

    .line 216
    check-cast v13, Landroid/graphics/Path;

    .line 217
    .line 218
    if-eqz v13, :cond_7

    .line 219
    .line 220
    iget-object v12, v0, Ldif;->j:Landroid/graphics/Path;

    .line 221
    .line 222
    invoke-virtual {v12, v13}, Landroid/graphics/Path;->set(Landroid/graphics/Path;)V

    .line 223
    .line 224
    .line 225
    invoke-virtual {v12, v4}, Landroid/graphics/Path;->transform(Landroid/graphics/Matrix;)V

    .line 226
    .line 227
    .line 228
    iget v13, v15, Ldhs;->d:I

    .line 229
    .line 230
    add-int/lit8 v8, v13, -0x1

    .line 231
    .line 232
    if-eqz v13, :cond_8

    .line 233
    .line 234
    if-eqz v8, :cond_5

    .line 235
    .line 236
    if-eq v8, v11, :cond_a

    .line 237
    .line 238
    if-eq v8, v9, :cond_5

    .line 239
    .line 240
    if-eq v8, v10, :cond_a

    .line 241
    .line 242
    goto :goto_2

    .line 243
    :cond_5
    iget-boolean v8, v15, Ldhs;->c:Z

    .line 244
    .line 245
    if-nez v8, :cond_a

    .line 246
    .line 247
    :goto_2
    iget-object v8, v0, Ldif;->v:Landroid/graphics/RectF;

    .line 248
    .line 249
    const/4 v13, 0x0

    .line 250
    invoke-virtual {v12, v8, v13}, Landroid/graphics/Path;->computeBounds(Landroid/graphics/RectF;Z)V

    .line 251
    .line 252
    .line 253
    if-nez v14, :cond_6

    .line 254
    .line 255
    invoke-virtual {v3, v8}, Landroid/graphics/RectF;->set(Landroid/graphics/RectF;)V

    .line 256
    .line 257
    .line 258
    goto :goto_3

    .line 259
    :cond_6
    iget v12, v3, Landroid/graphics/RectF;->left:F

    .line 260
    .line 261
    iget v15, v8, Landroid/graphics/RectF;->left:F

    .line 262
    .line 263
    invoke-static {v12, v15}, Ljava/lang/Math;->min(FF)F

    .line 264
    .line 265
    .line 266
    move-result v12

    .line 267
    iget v15, v3, Landroid/graphics/RectF;->top:F

    .line 268
    .line 269
    iget v13, v8, Landroid/graphics/RectF;->top:F

    .line 270
    .line 271
    invoke-static {v15, v13}, Ljava/lang/Math;->min(FF)F

    .line 272
    .line 273
    .line 274
    move-result v13

    .line 275
    iget v15, v3, Landroid/graphics/RectF;->right:F

    .line 276
    .line 277
    iget v10, v8, Landroid/graphics/RectF;->right:F

    .line 278
    .line 279
    invoke-static {v15, v10}, Ljava/lang/Math;->max(FF)F

    .line 280
    .line 281
    .line 282
    move-result v10

    .line 283
    iget v15, v3, Landroid/graphics/RectF;->bottom:F

    .line 284
    .line 285
    iget v8, v8, Landroid/graphics/RectF;->bottom:F

    .line 286
    .line 287
    invoke-static {v15, v8}, Ljava/lang/Math;->max(FF)F

    .line 288
    .line 289
    .line 290
    move-result v8

    .line 291
    invoke-virtual {v3, v12, v13, v10, v8}, Landroid/graphics/RectF;->set(FFFF)V

    .line 292
    .line 293
    .line 294
    :cond_7
    :goto_3
    add-int/lit8 v14, v14, 0x1

    .line 295
    .line 296
    const/4 v10, 0x3

    .line 297
    goto :goto_1

    .line 298
    :cond_8
    throw p3

    .line 299
    :cond_9
    const/16 p3, 0x0

    .line 300
    .line 301
    invoke-virtual {v7, v3}, Landroid/graphics/RectF;->intersect(Landroid/graphics/RectF;)Z

    .line 302
    .line 303
    .line 304
    move-result v3

    .line 305
    if-nez v3, :cond_a

    .line 306
    .line 307
    const/4 v3, 0x0

    .line 308
    invoke-virtual {v7, v3, v3, v3, v3}, Landroid/graphics/RectF;->set(FFFF)V

    .line 309
    .line 310
    .line 311
    goto :goto_4

    .line 312
    :cond_a
    const/4 v3, 0x0

    .line 313
    :goto_4
    iget-object v5, v0, Ldif;->s:Landroid/graphics/RectF;

    .line 314
    .line 315
    invoke-virtual {v1}, Landroid/graphics/Canvas;->getWidth()I

    .line 316
    .line 317
    .line 318
    move-result v8

    .line 319
    int-to-float v8, v8

    .line 320
    invoke-virtual {v1}, Landroid/graphics/Canvas;->getHeight()I

    .line 321
    .line 322
    .line 323
    move-result v10

    .line 324
    int-to-float v10, v10

    .line 325
    invoke-virtual {v5, v3, v3, v8, v10}, Landroid/graphics/RectF;->set(FFFF)V

    .line 326
    .line 327
    .line 328
    iget-object v8, v0, Ldif;->l:Landroid/graphics/Matrix;

    .line 329
    .line 330
    invoke-virtual {v1, v8}, Landroid/graphics/Canvas;->getMatrix(Landroid/graphics/Matrix;)V

    .line 331
    .line 332
    .line 333
    invoke-virtual {v8}, Landroid/graphics/Matrix;->isIdentity()Z

    .line 334
    .line 335
    .line 336
    move-result v10

    .line 337
    if-nez v10, :cond_b

    .line 338
    .line 339
    invoke-virtual {v8, v8}, Landroid/graphics/Matrix;->invert(Landroid/graphics/Matrix;)Z

    .line 340
    .line 341
    .line 342
    invoke-virtual {v8, v5}, Landroid/graphics/Matrix;->mapRect(Landroid/graphics/RectF;)Z

    .line 343
    .line 344
    .line 345
    :cond_b
    invoke-virtual {v7, v5}, Landroid/graphics/RectF;->intersect(Landroid/graphics/RectF;)Z

    .line 346
    .line 347
    .line 348
    move-result v5

    .line 349
    if-nez v5, :cond_c

    .line 350
    .line 351
    invoke-virtual {v7, v3, v3, v3, v3}, Landroid/graphics/RectF;->set(FFFF)V

    .line 352
    .line 353
    .line 354
    :cond_c
    invoke-virtual {v7}, Landroid/graphics/RectF;->width()F

    .line 355
    .line 356
    .line 357
    move-result v3

    .line 358
    const/high16 v5, 0x3f800000    # 1.0f

    .line 359
    .line 360
    cmpl-float v3, v3, v5

    .line 361
    .line 362
    if-ltz v3, :cond_1b

    .line 363
    .line 364
    invoke-virtual {v7}, Landroid/graphics/RectF;->height()F

    .line 365
    .line 366
    .line 367
    move-result v3

    .line 368
    cmpl-float v3, v3, v5

    .line 369
    .line 370
    if-ltz v3, :cond_1b

    .line 371
    .line 372
    iget-object v3, v0, Ldif;->m:Landroid/graphics/Paint;

    .line 373
    .line 374
    const/16 v5, 0xff

    .line 375
    .line 376
    invoke-virtual {v3, v5}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 377
    .line 378
    .line 379
    sget-object v8, Ldkn;->a:Ljava/lang/ThreadLocal;

    .line 380
    .line 381
    invoke-virtual {v1, v7, v3}, Landroid/graphics/Canvas;->saveLayer(Landroid/graphics/RectF;Landroid/graphics/Paint;)I

    .line 382
    .line 383
    .line 384
    invoke-direct/range {p0 .. p1}, Ldif;->t(Landroid/graphics/Canvas;)V

    .line 385
    .line 386
    .line 387
    invoke-virtual {v0, v1, v4, v6}, Ldif;->j(Landroid/graphics/Canvas;Landroid/graphics/Matrix;I)V

    .line 388
    .line 389
    .line 390
    invoke-virtual {v0}, Ldif;->o()Z

    .line 391
    .line 392
    .line 393
    move-result v8

    .line 394
    if-eqz v8, :cond_19

    .line 395
    .line 396
    iget-object v8, v0, Ldif;->n:Landroid/graphics/Paint;

    .line 397
    .line 398
    invoke-virtual {v1, v7, v8}, Landroid/graphics/Canvas;->saveLayer(Landroid/graphics/RectF;Landroid/graphics/Paint;)I

    .line 399
    .line 400
    .line 401
    sget v10, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 402
    .line 403
    const/16 v12, 0x1c

    .line 404
    .line 405
    if-ge v10, v12, :cond_d

    .line 406
    .line 407
    invoke-direct/range {p0 .. p1}, Ldif;->t(Landroid/graphics/Canvas;)V

    .line 408
    .line 409
    .line 410
    :cond_d
    const/4 v10, 0x0

    .line 411
    :goto_5
    iget-object v12, v0, Ldif;->z:Laxn;

    .line 412
    .line 413
    iget-object v12, v12, Laxn;->c:Ljava/lang/Object;

    .line 414
    .line 415
    invoke-interface {v12}, Ljava/util/List;->size()I

    .line 416
    .line 417
    .line 418
    move-result v12

    .line 419
    if-ge v10, v12, :cond_18

    .line 420
    .line 421
    iget-object v12, v0, Ldif;->z:Laxn;

    .line 422
    .line 423
    iget-object v12, v12, Laxn;->c:Ljava/lang/Object;

    .line 424
    .line 425
    invoke-interface {v12, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 426
    .line 427
    .line 428
    move-result-object v12

    .line 429
    check-cast v12, Ldhs;

    .line 430
    .line 431
    iget-object v13, v0, Ldif;->z:Laxn;

    .line 432
    .line 433
    iget-object v13, v13, Laxn;->a:Ljava/lang/Object;

    .line 434
    .line 435
    invoke-interface {v13, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 436
    .line 437
    .line 438
    move-result-object v13

    .line 439
    check-cast v13, Ldfy;

    .line 440
    .line 441
    iget-object v14, v0, Ldif;->z:Laxn;

    .line 442
    .line 443
    iget-object v14, v14, Laxn;->b:Ljava/lang/Object;

    .line 444
    .line 445
    invoke-interface {v14, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 446
    .line 447
    .line 448
    move-result-object v14

    .line 449
    check-cast v14, Ldfy;

    .line 450
    .line 451
    iget v15, v12, Ldhs;->d:I

    .line 452
    .line 453
    add-int/lit8 v5, v15, -0x1

    .line 454
    .line 455
    if-eqz v15, :cond_17

    .line 456
    .line 457
    const v15, 0x40233333    # 2.55f

    .line 458
    .line 459
    .line 460
    if-eqz v5, :cond_14

    .line 461
    .line 462
    if-eq v5, v11, :cond_11

    .line 463
    .line 464
    if-eq v5, v9, :cond_f

    .line 465
    .line 466
    const/4 v9, 0x3

    .line 467
    if-ne v5, v9, :cond_16

    .line 468
    .line 469
    iget-object v5, v0, Ldif;->z:Laxn;

    .line 470
    .line 471
    iget-object v5, v5, Laxn;->a:Ljava/lang/Object;

    .line 472
    .line 473
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 474
    .line 475
    .line 476
    move-result v5

    .line 477
    if-nez v5, :cond_16

    .line 478
    .line 479
    const/4 v5, 0x0

    .line 480
    :goto_6
    iget-object v12, v0, Ldif;->z:Laxn;

    .line 481
    .line 482
    iget-object v12, v12, Laxn;->c:Ljava/lang/Object;

    .line 483
    .line 484
    invoke-interface {v12}, Ljava/util/List;->size()I

    .line 485
    .line 486
    .line 487
    move-result v12

    .line 488
    if-ge v5, v12, :cond_e

    .line 489
    .line 490
    iget-object v12, v0, Ldif;->z:Laxn;

    .line 491
    .line 492
    iget-object v12, v12, Laxn;->c:Ljava/lang/Object;

    .line 493
    .line 494
    invoke-interface {v12, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 495
    .line 496
    .line 497
    move-result-object v12

    .line 498
    check-cast v12, Ldhs;

    .line 499
    .line 500
    iget v12, v12, Ldhs;->d:I

    .line 501
    .line 502
    const/4 v13, 0x4

    .line 503
    if-ne v12, v13, :cond_16

    .line 504
    .line 505
    add-int/lit8 v5, v5, 0x1

    .line 506
    .line 507
    goto :goto_6

    .line 508
    :cond_e
    const/16 v5, 0xff

    .line 509
    .line 510
    invoke-virtual {v3, v5}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 511
    .line 512
    .line 513
    invoke-virtual {v1, v7, v3}, Landroid/graphics/Canvas;->drawRect(Landroid/graphics/RectF;Landroid/graphics/Paint;)V

    .line 514
    .line 515
    .line 516
    goto/16 :goto_7

    .line 517
    .line 518
    :cond_f
    iget-boolean v5, v12, Ldhs;->c:Z

    .line 519
    .line 520
    if-eqz v5, :cond_10

    .line 521
    .line 522
    invoke-virtual {v1, v7, v8}, Landroid/graphics/Canvas;->saveLayer(Landroid/graphics/RectF;Landroid/graphics/Paint;)I

    .line 523
    .line 524
    .line 525
    invoke-virtual {v1, v7, v3}, Landroid/graphics/Canvas;->drawRect(Landroid/graphics/RectF;Landroid/graphics/Paint;)V

    .line 526
    .line 527
    .line 528
    iget-object v5, v0, Ldif;->o:Landroid/graphics/Paint;

    .line 529
    .line 530
    invoke-virtual {v14}, Ldfy;->e()Ljava/lang/Object;

    .line 531
    .line 532
    .line 533
    move-result-object v12

    .line 534
    check-cast v12, Ljava/lang/Integer;

    .line 535
    .line 536
    invoke-virtual {v12}, Ljava/lang/Integer;->intValue()I

    .line 537
    .line 538
    .line 539
    move-result v12

    .line 540
    int-to-float v12, v12

    .line 541
    mul-float/2addr v12, v15

    .line 542
    float-to-int v12, v12

    .line 543
    invoke-virtual {v5, v12}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 544
    .line 545
    .line 546
    invoke-virtual {v13}, Ldfy;->e()Ljava/lang/Object;

    .line 547
    .line 548
    .line 549
    move-result-object v12

    .line 550
    check-cast v12, Landroid/graphics/Path;

    .line 551
    .line 552
    iget-object v13, v0, Ldif;->j:Landroid/graphics/Path;

    .line 553
    .line 554
    invoke-virtual {v13, v12}, Landroid/graphics/Path;->set(Landroid/graphics/Path;)V

    .line 555
    .line 556
    .line 557
    invoke-virtual {v13, v4}, Landroid/graphics/Path;->transform(Landroid/graphics/Matrix;)V

    .line 558
    .line 559
    .line 560
    invoke-virtual {v1, v13, v5}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 561
    .line 562
    .line 563
    invoke-virtual {v1}, Landroid/graphics/Canvas;->restore()V

    .line 564
    .line 565
    .line 566
    goto/16 :goto_7

    .line 567
    .line 568
    :cond_10
    invoke-virtual {v1, v7, v8}, Landroid/graphics/Canvas;->saveLayer(Landroid/graphics/RectF;Landroid/graphics/Paint;)I

    .line 569
    .line 570
    .line 571
    invoke-virtual {v13}, Ldfy;->e()Ljava/lang/Object;

    .line 572
    .line 573
    .line 574
    move-result-object v5

    .line 575
    check-cast v5, Landroid/graphics/Path;

    .line 576
    .line 577
    iget-object v12, v0, Ldif;->j:Landroid/graphics/Path;

    .line 578
    .line 579
    invoke-virtual {v12, v5}, Landroid/graphics/Path;->set(Landroid/graphics/Path;)V

    .line 580
    .line 581
    .line 582
    invoke-virtual {v12, v4}, Landroid/graphics/Path;->transform(Landroid/graphics/Matrix;)V

    .line 583
    .line 584
    .line 585
    invoke-virtual {v14}, Ldfy;->e()Ljava/lang/Object;

    .line 586
    .line 587
    .line 588
    move-result-object v5

    .line 589
    check-cast v5, Ljava/lang/Integer;

    .line 590
    .line 591
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 592
    .line 593
    .line 594
    move-result v5

    .line 595
    int-to-float v5, v5

    .line 596
    mul-float/2addr v5, v15

    .line 597
    float-to-int v5, v5

    .line 598
    invoke-virtual {v3, v5}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 599
    .line 600
    .line 601
    invoke-virtual {v1, v12, v3}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 602
    .line 603
    .line 604
    invoke-virtual {v1}, Landroid/graphics/Canvas;->restore()V

    .line 605
    .line 606
    .line 607
    goto/16 :goto_7

    .line 608
    .line 609
    :cond_11
    if-nez v10, :cond_12

    .line 610
    .line 611
    const/high16 v5, -0x1000000

    .line 612
    .line 613
    invoke-virtual {v3, v5}, Landroid/graphics/Paint;->setColor(I)V

    .line 614
    .line 615
    .line 616
    const/16 v5, 0xff

    .line 617
    .line 618
    invoke-virtual {v3, v5}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 619
    .line 620
    .line 621
    invoke-virtual {v1, v7, v3}, Landroid/graphics/Canvas;->drawRect(Landroid/graphics/RectF;Landroid/graphics/Paint;)V

    .line 622
    .line 623
    .line 624
    const/4 v10, 0x0

    .line 625
    :cond_12
    iget-boolean v12, v12, Ldhs;->c:Z

    .line 626
    .line 627
    if-eqz v12, :cond_13

    .line 628
    .line 629
    iget-object v12, v0, Ldif;->o:Landroid/graphics/Paint;

    .line 630
    .line 631
    invoke-virtual {v1, v7, v12}, Landroid/graphics/Canvas;->saveLayer(Landroid/graphics/RectF;Landroid/graphics/Paint;)I

    .line 632
    .line 633
    .line 634
    invoke-virtual {v1, v7, v3}, Landroid/graphics/Canvas;->drawRect(Landroid/graphics/RectF;Landroid/graphics/Paint;)V

    .line 635
    .line 636
    .line 637
    invoke-virtual {v14}, Ldfy;->e()Ljava/lang/Object;

    .line 638
    .line 639
    .line 640
    move-result-object v14

    .line 641
    check-cast v14, Ljava/lang/Integer;

    .line 642
    .line 643
    invoke-virtual {v14}, Ljava/lang/Integer;->intValue()I

    .line 644
    .line 645
    .line 646
    move-result v14

    .line 647
    int-to-float v14, v14

    .line 648
    mul-float/2addr v14, v15

    .line 649
    float-to-int v14, v14

    .line 650
    invoke-virtual {v12, v14}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 651
    .line 652
    .line 653
    invoke-virtual {v13}, Ldfy;->e()Ljava/lang/Object;

    .line 654
    .line 655
    .line 656
    move-result-object v13

    .line 657
    check-cast v13, Landroid/graphics/Path;

    .line 658
    .line 659
    iget-object v14, v0, Ldif;->j:Landroid/graphics/Path;

    .line 660
    .line 661
    invoke-virtual {v14, v13}, Landroid/graphics/Path;->set(Landroid/graphics/Path;)V

    .line 662
    .line 663
    .line 664
    invoke-virtual {v14, v4}, Landroid/graphics/Path;->transform(Landroid/graphics/Matrix;)V

    .line 665
    .line 666
    .line 667
    invoke-virtual {v1, v14, v12}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 668
    .line 669
    .line 670
    invoke-virtual {v1}, Landroid/graphics/Canvas;->restore()V

    .line 671
    .line 672
    .line 673
    goto :goto_7

    .line 674
    :cond_13
    invoke-virtual {v13}, Ldfy;->e()Ljava/lang/Object;

    .line 675
    .line 676
    .line 677
    move-result-object v12

    .line 678
    check-cast v12, Landroid/graphics/Path;

    .line 679
    .line 680
    iget-object v13, v0, Ldif;->j:Landroid/graphics/Path;

    .line 681
    .line 682
    invoke-virtual {v13, v12}, Landroid/graphics/Path;->set(Landroid/graphics/Path;)V

    .line 683
    .line 684
    .line 685
    invoke-virtual {v13, v4}, Landroid/graphics/Path;->transform(Landroid/graphics/Matrix;)V

    .line 686
    .line 687
    .line 688
    iget-object v12, v0, Ldif;->o:Landroid/graphics/Paint;

    .line 689
    .line 690
    invoke-virtual {v1, v13, v12}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 691
    .line 692
    .line 693
    goto :goto_7

    .line 694
    :cond_14
    iget-boolean v12, v12, Ldhs;->c:Z

    .line 695
    .line 696
    if-eqz v12, :cond_15

    .line 697
    .line 698
    invoke-virtual {v1, v7, v3}, Landroid/graphics/Canvas;->saveLayer(Landroid/graphics/RectF;Landroid/graphics/Paint;)I

    .line 699
    .line 700
    .line 701
    invoke-virtual {v1, v7, v3}, Landroid/graphics/Canvas;->drawRect(Landroid/graphics/RectF;Landroid/graphics/Paint;)V

    .line 702
    .line 703
    .line 704
    invoke-virtual {v13}, Ldfy;->e()Ljava/lang/Object;

    .line 705
    .line 706
    .line 707
    move-result-object v12

    .line 708
    check-cast v12, Landroid/graphics/Path;

    .line 709
    .line 710
    iget-object v13, v0, Ldif;->j:Landroid/graphics/Path;

    .line 711
    .line 712
    invoke-virtual {v13, v12}, Landroid/graphics/Path;->set(Landroid/graphics/Path;)V

    .line 713
    .line 714
    .line 715
    invoke-virtual {v13, v4}, Landroid/graphics/Path;->transform(Landroid/graphics/Matrix;)V

    .line 716
    .line 717
    .line 718
    invoke-virtual {v14}, Ldfy;->e()Ljava/lang/Object;

    .line 719
    .line 720
    .line 721
    move-result-object v12

    .line 722
    check-cast v12, Ljava/lang/Integer;

    .line 723
    .line 724
    invoke-virtual {v12}, Ljava/lang/Integer;->intValue()I

    .line 725
    .line 726
    .line 727
    move-result v12

    .line 728
    int-to-float v12, v12

    .line 729
    mul-float/2addr v12, v15

    .line 730
    float-to-int v12, v12

    .line 731
    invoke-virtual {v3, v12}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 732
    .line 733
    .line 734
    iget-object v12, v0, Ldif;->o:Landroid/graphics/Paint;

    .line 735
    .line 736
    invoke-virtual {v1, v13, v12}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 737
    .line 738
    .line 739
    invoke-virtual {v1}, Landroid/graphics/Canvas;->restore()V

    .line 740
    .line 741
    .line 742
    goto :goto_7

    .line 743
    :cond_15
    invoke-virtual {v13}, Ldfy;->e()Ljava/lang/Object;

    .line 744
    .line 745
    .line 746
    move-result-object v12

    .line 747
    check-cast v12, Landroid/graphics/Path;

    .line 748
    .line 749
    iget-object v13, v0, Ldif;->j:Landroid/graphics/Path;

    .line 750
    .line 751
    invoke-virtual {v13, v12}, Landroid/graphics/Path;->set(Landroid/graphics/Path;)V

    .line 752
    .line 753
    .line 754
    invoke-virtual {v13, v4}, Landroid/graphics/Path;->transform(Landroid/graphics/Matrix;)V

    .line 755
    .line 756
    .line 757
    invoke-virtual {v14}, Ldfy;->e()Ljava/lang/Object;

    .line 758
    .line 759
    .line 760
    move-result-object v12

    .line 761
    check-cast v12, Ljava/lang/Integer;

    .line 762
    .line 763
    invoke-virtual {v12}, Ljava/lang/Integer;->intValue()I

    .line 764
    .line 765
    .line 766
    move-result v12

    .line 767
    int-to-float v12, v12

    .line 768
    mul-float/2addr v12, v15

    .line 769
    float-to-int v12, v12

    .line 770
    invoke-virtual {v3, v12}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 771
    .line 772
    .line 773
    invoke-virtual {v1, v13, v3}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 774
    .line 775
    .line 776
    :cond_16
    :goto_7
    add-int/2addr v10, v11

    .line 777
    const/4 v9, 0x2

    .line 778
    goto/16 :goto_5

    .line 779
    .line 780
    :cond_17
    throw p3

    .line 781
    :cond_18
    invoke-virtual {v1}, Landroid/graphics/Canvas;->restore()V

    .line 782
    .line 783
    .line 784
    :cond_19
    invoke-virtual {v0}, Ldif;->p()Z

    .line 785
    .line 786
    .line 787
    move-result v3

    .line 788
    if-eqz v3, :cond_1a

    .line 789
    .line 790
    iget-object v3, v0, Ldif;->p:Landroid/graphics/Paint;

    .line 791
    .line 792
    invoke-virtual {v1, v7, v3}, Landroid/graphics/Canvas;->saveLayer(Landroid/graphics/RectF;Landroid/graphics/Paint;)I

    .line 793
    .line 794
    .line 795
    invoke-direct/range {p0 .. p1}, Ldif;->t(Landroid/graphics/Canvas;)V

    .line 796
    .line 797
    .line 798
    iget-object v3, v0, Ldif;->e:Ldif;

    .line 799
    .line 800
    invoke-virtual {v3, v1, v2, v6}, Ldif;->b(Landroid/graphics/Canvas;Landroid/graphics/Matrix;I)V

    .line 801
    .line 802
    .line 803
    invoke-virtual {v1}, Landroid/graphics/Canvas;->restore()V

    .line 804
    .line 805
    .line 806
    :cond_1a
    invoke-virtual {v1}, Landroid/graphics/Canvas;->restore()V

    .line 807
    .line 808
    .line 809
    :cond_1b
    invoke-direct {v0}, Ldif;->v()V

    .line 810
    .line 811
    .line 812
    :cond_1c
    return-void
.end method

.method public c(Landroid/graphics/RectF;Landroid/graphics/Matrix;Z)V
    .locals 1

    .line 1
    iget-object p1, p0, Ldif;->r:Landroid/graphics/RectF;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p1, v0, v0, v0, v0}, Landroid/graphics/RectF;->set(FFFF)V

    .line 5
    .line 6
    .line 7
    invoke-direct {p0}, Ldif;->s()V

    .line 8
    .line 9
    .line 10
    iget-object p1, p0, Ldif;->a:Landroid/graphics/Matrix;

    .line 11
    .line 12
    invoke-virtual {p1, p2}, Landroid/graphics/Matrix;->set(Landroid/graphics/Matrix;)V

    .line 13
    .line 14
    .line 15
    if-eqz p3, :cond_1

    .line 16
    .line 17
    iget-object p2, p0, Ldif;->w:Ljava/util/List;

    .line 18
    .line 19
    if-eqz p2, :cond_0

    .line 20
    .line 21
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 22
    .line 23
    .line 24
    move-result p2

    .line 25
    add-int/lit8 p2, p2, -0x1

    .line 26
    .line 27
    :goto_0
    if-ltz p2, :cond_1

    .line 28
    .line 29
    iget-object p3, p0, Ldif;->w:Ljava/util/List;

    .line 30
    .line 31
    invoke-interface {p3, p2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object p3

    .line 35
    check-cast p3, Ldif;

    .line 36
    .line 37
    iget-object p3, p3, Ldif;->g:Ldgo;

    .line 38
    .line 39
    invoke-virtual {p3}, Ldgo;->a()Landroid/graphics/Matrix;

    .line 40
    .line 41
    .line 42
    move-result-object p3

    .line 43
    invoke-virtual {p1, p3}, Landroid/graphics/Matrix;->preConcat(Landroid/graphics/Matrix;)Z

    .line 44
    .line 45
    .line 46
    add-int/lit8 p2, p2, -0x1

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_0
    iget-object p2, p0, Ldif;->f:Ldif;

    .line 50
    .line 51
    if-eqz p2, :cond_1

    .line 52
    .line 53
    iget-object p2, p2, Ldif;->g:Ldgo;

    .line 54
    .line 55
    invoke-virtual {p2}, Ldgo;->a()Landroid/graphics/Matrix;

    .line 56
    .line 57
    .line 58
    move-result-object p2

    .line 59
    invoke-virtual {p1, p2}, Landroid/graphics/Matrix;->preConcat(Landroid/graphics/Matrix;)Z

    .line 60
    .line 61
    .line 62
    :cond_1
    iget-object p0, p0, Ldif;->g:Ldgo;

    .line 63
    .line 64
    invoke-virtual {p0}, Ldgo;->a()Landroid/graphics/Matrix;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    invoke-virtual {p1, p0}, Landroid/graphics/Matrix;->preConcat(Landroid/graphics/Matrix;)Z

    .line 69
    .line 70
    .line 71
    return-void
.end method

.method public final d()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ldif;->u()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final e(Ldgw;ILjava/util/List;Ldgw;)V
    .locals 3

    .line 1
    iget-object v0, p0, Ldif;->e:Ldif;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-virtual {v0}, Ldif;->g()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {p4, v0}, Ldgw;->b(Ljava/lang/String;)Ldgw;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget-object v1, p0, Ldif;->e:Ldif;

    .line 14
    .line 15
    invoke-virtual {v1}, Ldif;->g()Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    invoke-virtual {p1, v1, p2}, Ldgw;->d(Ljava/lang/String;I)Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-eqz v1, :cond_0

    .line 24
    .line 25
    iget-object v1, p0, Ldif;->e:Ldif;

    .line 26
    .line 27
    invoke-virtual {v0, v1}, Ldgw;->c(Ldgx;)Ldgw;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    invoke-interface {p3, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    :cond_0
    invoke-virtual {p0}, Ldif;->g()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    invoke-virtual {p1, v1, p2}, Ldgw;->f(Ljava/lang/String;I)Z

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    if-eqz v1, :cond_1

    .line 43
    .line 44
    iget-object v1, p0, Ldif;->e:Ldif;

    .line 45
    .line 46
    invoke-virtual {v1}, Ldif;->g()Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    invoke-virtual {p1, v1, p2}, Ldgw;->a(Ljava/lang/String;I)I

    .line 51
    .line 52
    .line 53
    move-result v1

    .line 54
    add-int/2addr v1, p2

    .line 55
    iget-object v2, p0, Ldif;->e:Ldif;

    .line 56
    .line 57
    invoke-virtual {v2, p1, v1, p3, v0}, Ldif;->l(Ldgw;ILjava/util/List;Ldgw;)V

    .line 58
    .line 59
    .line 60
    :cond_1
    invoke-virtual {p0}, Ldif;->g()Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    invoke-virtual {p1, v0, p2}, Ldgw;->e(Ljava/lang/String;I)Z

    .line 65
    .line 66
    .line 67
    move-result v0

    .line 68
    if-eqz v0, :cond_3

    .line 69
    .line 70
    invoke-virtual {p0}, Ldif;->g()Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    const-string v1, "__container"

    .line 75
    .line 76
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 77
    .line 78
    .line 79
    move-result v0

    .line 80
    if-nez v0, :cond_2

    .line 81
    .line 82
    invoke-virtual {p0}, Ldif;->g()Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    invoke-virtual {p4, v0}, Ldgw;->b(Ljava/lang/String;)Ldgw;

    .line 87
    .line 88
    .line 89
    move-result-object p4

    .line 90
    invoke-virtual {p0}, Ldif;->g()Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    invoke-virtual {p1, v0, p2}, Ldgw;->d(Ljava/lang/String;I)Z

    .line 95
    .line 96
    .line 97
    move-result v0

    .line 98
    if-eqz v0, :cond_2

    .line 99
    .line 100
    invoke-virtual {p4, p0}, Ldgw;->c(Ldgx;)Ldgw;

    .line 101
    .line 102
    .line 103
    move-result-object v0

    .line 104
    invoke-interface {p3, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 105
    .line 106
    .line 107
    :cond_2
    invoke-virtual {p0}, Ldif;->g()Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    invoke-virtual {p1, v0, p2}, Ldgw;->f(Ljava/lang/String;I)Z

    .line 112
    .line 113
    .line 114
    move-result v0

    .line 115
    if-eqz v0, :cond_3

    .line 116
    .line 117
    invoke-virtual {p0}, Ldif;->g()Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object v0

    .line 121
    invoke-virtual {p1, v0, p2}, Ldgw;->a(Ljava/lang/String;I)I

    .line 122
    .line 123
    .line 124
    move-result v0

    .line 125
    add-int/2addr p2, v0

    .line 126
    invoke-virtual {p0, p1, p2, p3, p4}, Ldif;->l(Ldgw;ILjava/util/List;Ldgw;)V

    .line 127
    .line 128
    .line 129
    :cond_3
    return-void
.end method

.method public final f(Ljava/util/List;Ljava/util/List;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final g()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Ldif;->c:Ldii;

    .line 2
    .line 3
    iget-object p0, p0, Ldii;->c:Ljava/lang/String;

    .line 4
    .line 5
    return-object p0
.end method

.method public final h(F)Landroid/graphics/BlurMaskFilter;
    .locals 3

    .line 1
    iget v0, p0, Ldif;->h:F

    .line 2
    .line 3
    cmpl-float v0, v0, p1

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Ldif;->i:Landroid/graphics/BlurMaskFilter;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/high16 v0, 0x40000000    # 2.0f

    .line 11
    .line 12
    div-float v0, p1, v0

    .line 13
    .line 14
    new-instance v1, Landroid/graphics/BlurMaskFilter;

    .line 15
    .line 16
    sget-object v2, Landroid/graphics/BlurMaskFilter$Blur;->NORMAL:Landroid/graphics/BlurMaskFilter$Blur;

    .line 17
    .line 18
    invoke-direct {v1, v0, v2}, Landroid/graphics/BlurMaskFilter;-><init>(FLandroid/graphics/BlurMaskFilter$Blur;)V

    .line 19
    .line 20
    .line 21
    iput-object v1, p0, Ldif;->i:Landroid/graphics/BlurMaskFilter;

    .line 22
    .line 23
    iput p1, p0, Ldif;->h:F

    .line 24
    .line 25
    move-object p0, v1

    .line 26
    :goto_0
    return-object p0
.end method

.method public final i(Ldfy;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Ldif;->x:Ljava/util/List;

    .line 4
    .line 5
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public abstract j(Landroid/graphics/Canvas;Landroid/graphics/Matrix;I)V
.end method

.method public final k(Ldfy;)V
    .locals 0

    .line 1
    iget-object p0, p0, Ldif;->x:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public l(Ldgw;ILjava/util/List;Ldgw;)V
    .locals 0

    .line 1
    return-void
.end method

.method public m(F)V
    .locals 3

    .line 1
    iget-object v0, p0, Ldif;->g:Ldgo;

    .line 2
    .line 3
    iget-object v1, v0, Ldgo;->e:Ldfy;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    invoke-virtual {v1, p1}, Ldfy;->j(F)V

    .line 8
    .line 9
    .line 10
    :cond_0
    iget-object v1, v0, Ldgo;->h:Ldfy;

    .line 11
    .line 12
    if-eqz v1, :cond_1

    .line 13
    .line 14
    invoke-virtual {v1, p1}, Ldfy;->j(F)V

    .line 15
    .line 16
    .line 17
    :cond_1
    iget-object v1, v0, Ldgo;->i:Ldfy;

    .line 18
    .line 19
    if-eqz v1, :cond_2

    .line 20
    .line 21
    invoke-virtual {v1, p1}, Ldfy;->j(F)V

    .line 22
    .line 23
    .line 24
    :cond_2
    iget-object v1, v0, Ldgo;->a:Ldfy;

    .line 25
    .line 26
    if-eqz v1, :cond_3

    .line 27
    .line 28
    invoke-virtual {v1, p1}, Ldfy;->j(F)V

    .line 29
    .line 30
    .line 31
    :cond_3
    iget-object v1, v0, Ldgo;->b:Ldfy;

    .line 32
    .line 33
    if-eqz v1, :cond_4

    .line 34
    .line 35
    invoke-virtual {v1, p1}, Ldfy;->j(F)V

    .line 36
    .line 37
    .line 38
    :cond_4
    iget-object v1, v0, Ldgo;->c:Ldfy;

    .line 39
    .line 40
    if-eqz v1, :cond_5

    .line 41
    .line 42
    invoke-virtual {v1, p1}, Ldfy;->j(F)V

    .line 43
    .line 44
    .line 45
    :cond_5
    iget-object v1, v0, Ldgo;->d:Ldfy;

    .line 46
    .line 47
    if-eqz v1, :cond_6

    .line 48
    .line 49
    invoke-virtual {v1, p1}, Ldfy;->j(F)V

    .line 50
    .line 51
    .line 52
    :cond_6
    iget-object v1, v0, Ldgo;->f:Ldgc;

    .line 53
    .line 54
    if-eqz v1, :cond_7

    .line 55
    .line 56
    invoke-virtual {v1, p1}, Ldgc;->j(F)V

    .line 57
    .line 58
    .line 59
    :cond_7
    iget-object v0, v0, Ldgo;->g:Ldgc;

    .line 60
    .line 61
    if-eqz v0, :cond_8

    .line 62
    .line 63
    invoke-virtual {v0, p1}, Ldgc;->j(F)V

    .line 64
    .line 65
    .line 66
    :cond_8
    iget-object v0, p0, Ldif;->z:Laxn;

    .line 67
    .line 68
    const/4 v1, 0x0

    .line 69
    if-eqz v0, :cond_9

    .line 70
    .line 71
    move v0, v1

    .line 72
    :goto_0
    iget-object v2, p0, Ldif;->z:Laxn;

    .line 73
    .line 74
    iget-object v2, v2, Laxn;->a:Ljava/lang/Object;

    .line 75
    .line 76
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 77
    .line 78
    .line 79
    move-result v2

    .line 80
    if-ge v0, v2, :cond_9

    .line 81
    .line 82
    iget-object v2, p0, Ldif;->z:Laxn;

    .line 83
    .line 84
    iget-object v2, v2, Laxn;->a:Ljava/lang/Object;

    .line 85
    .line 86
    invoke-interface {v2, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object v2

    .line 90
    check-cast v2, Ldfy;

    .line 91
    .line 92
    invoke-virtual {v2, p1}, Ldfy;->j(F)V

    .line 93
    .line 94
    .line 95
    add-int/lit8 v0, v0, 0x1

    .line 96
    .line 97
    goto :goto_0

    .line 98
    :cond_9
    iget-object v0, p0, Ldif;->d:Ldgc;

    .line 99
    .line 100
    if-eqz v0, :cond_a

    .line 101
    .line 102
    invoke-virtual {v0, p1}, Ldgc;->j(F)V

    .line 103
    .line 104
    .line 105
    :cond_a
    iget-object v0, p0, Ldif;->e:Ldif;

    .line 106
    .line 107
    if-eqz v0, :cond_b

    .line 108
    .line 109
    invoke-virtual {v0, p1}, Ldif;->m(F)V

    .line 110
    .line 111
    .line 112
    :cond_b
    :goto_1
    iget-object v0, p0, Ldif;->x:Ljava/util/List;

    .line 113
    .line 114
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 115
    .line 116
    .line 117
    move-result v2

    .line 118
    if-ge v1, v2, :cond_c

    .line 119
    .line 120
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    check-cast v0, Ldfy;

    .line 125
    .line 126
    invoke-virtual {v0, p1}, Ldfy;->j(F)V

    .line 127
    .line 128
    .line 129
    add-int/lit8 v1, v1, 0x1

    .line 130
    .line 131
    goto :goto_1

    .line 132
    :cond_c
    return-void
.end method

.method public final n(Z)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Ldif;->y:Z

    .line 2
    .line 3
    if-eq p1, v0, :cond_0

    .line 4
    .line 5
    iput-boolean p1, p0, Ldif;->y:Z

    .line 6
    .line 7
    invoke-direct {p0}, Ldif;->u()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method final o()Z
    .locals 0

    .line 1
    iget-object p0, p0, Ldif;->z:Laxn;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Laxn;->a:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-nez p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method

.method final p()Z
    .locals 0

    .line 1
    iget-object p0, p0, Ldif;->e:Ldif;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public q()Ldir;
    .locals 0

    .line 1
    iget-object p0, p0, Ldif;->c:Ldii;

    .line 2
    .line 3
    iget-object p0, p0, Ldii;->x:Ldir;

    .line 4
    .line 5
    return-object p0
.end method

.method public r()Lmbk;
    .locals 0

    .line 1
    iget-object p0, p0, Ldif;->c:Ldii;

    .line 2
    .line 3
    iget-object p0, p0, Ldii;->y:Lmbk;

    .line 4
    .line 5
    return-object p0
.end method
