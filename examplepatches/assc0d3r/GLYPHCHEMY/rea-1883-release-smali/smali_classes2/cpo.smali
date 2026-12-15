.class final Lcpo;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Landroid/graphics/Matrix;


# instance fields
.field b:Landroid/graphics/Paint;

.field c:Landroid/graphics/Paint;

.field final d:Lcpm;

.field e:F

.field f:F

.field g:F

.field h:F

.field i:I

.field j:Ljava/lang/String;

.field k:Ljava/lang/Boolean;

.field final l:Lazo;

.field private final m:Landroid/graphics/Path;

.field private final n:Landroid/graphics/Path;

.field private final o:Landroid/graphics/Matrix;

.field private p:Landroid/graphics/PathMeasure;

.field private q:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Landroid/graphics/Matrix;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/graphics/Matrix;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lcpo;->a:Landroid/graphics/Matrix;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 104
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Landroid/graphics/Matrix;

    invoke-direct {v0}, Landroid/graphics/Matrix;-><init>()V

    iput-object v0, p0, Lcpo;->o:Landroid/graphics/Matrix;

    const/4 v0, 0x0

    iput v0, p0, Lcpo;->e:F

    iput v0, p0, Lcpo;->f:F

    iput v0, p0, Lcpo;->g:F

    iput v0, p0, Lcpo;->h:F

    const/16 v0, 0xff

    iput v0, p0, Lcpo;->i:I

    const/4 v0, 0x0

    iput-object v0, p0, Lcpo;->j:Ljava/lang/String;

    iput-object v0, p0, Lcpo;->k:Ljava/lang/Boolean;

    new-instance v0, Lazo;

    .line 105
    invoke-direct {v0}, Lazo;-><init>()V

    iput-object v0, p0, Lcpo;->l:Lazo;

    new-instance v0, Lcpm;

    .line 106
    invoke-direct {v0}, Lcpm;-><init>()V

    iput-object v0, p0, Lcpo;->d:Lcpm;

    new-instance v0, Landroid/graphics/Path;

    .line 107
    invoke-direct {v0}, Landroid/graphics/Path;-><init>()V

    iput-object v0, p0, Lcpo;->m:Landroid/graphics/Path;

    new-instance v0, Landroid/graphics/Path;

    .line 108
    invoke-direct {v0}, Landroid/graphics/Path;-><init>()V

    iput-object v0, p0, Lcpo;->n:Landroid/graphics/Path;

    return-void
.end method

.method public constructor <init>(Lcpo;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/graphics/Matrix;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/graphics/Matrix;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lcpo;->o:Landroid/graphics/Matrix;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput v0, p0, Lcpo;->e:F

    .line 13
    .line 14
    iput v0, p0, Lcpo;->f:F

    .line 15
    .line 16
    iput v0, p0, Lcpo;->g:F

    .line 17
    .line 18
    iput v0, p0, Lcpo;->h:F

    .line 19
    .line 20
    const/16 v0, 0xff

    .line 21
    .line 22
    iput v0, p0, Lcpo;->i:I

    .line 23
    .line 24
    const/4 v0, 0x0

    .line 25
    iput-object v0, p0, Lcpo;->j:Ljava/lang/String;

    .line 26
    .line 27
    iput-object v0, p0, Lcpo;->k:Ljava/lang/Boolean;

    .line 28
    .line 29
    new-instance v0, Lazo;

    .line 30
    .line 31
    invoke-direct {v0}, Lazo;-><init>()V

    .line 32
    .line 33
    .line 34
    iput-object v0, p0, Lcpo;->l:Lazo;

    .line 35
    .line 36
    new-instance v1, Lcpm;

    .line 37
    .line 38
    iget-object v2, p1, Lcpo;->d:Lcpm;

    .line 39
    .line 40
    invoke-direct {v1, v2, v0}, Lcpm;-><init>(Lcpm;Lazo;)V

    .line 41
    .line 42
    .line 43
    iput-object v1, p0, Lcpo;->d:Lcpm;

    .line 44
    .line 45
    new-instance v1, Landroid/graphics/Path;

    .line 46
    .line 47
    iget-object v2, p1, Lcpo;->m:Landroid/graphics/Path;

    .line 48
    .line 49
    invoke-direct {v1, v2}, Landroid/graphics/Path;-><init>(Landroid/graphics/Path;)V

    .line 50
    .line 51
    .line 52
    iput-object v1, p0, Lcpo;->m:Landroid/graphics/Path;

    .line 53
    .line 54
    new-instance v1, Landroid/graphics/Path;

    .line 55
    .line 56
    iget-object v2, p1, Lcpo;->n:Landroid/graphics/Path;

    .line 57
    .line 58
    invoke-direct {v1, v2}, Landroid/graphics/Path;-><init>(Landroid/graphics/Path;)V

    .line 59
    .line 60
    .line 61
    iput-object v1, p0, Lcpo;->n:Landroid/graphics/Path;

    .line 62
    .line 63
    iget v1, p1, Lcpo;->e:F

    .line 64
    .line 65
    iput v1, p0, Lcpo;->e:F

    .line 66
    .line 67
    iget v1, p1, Lcpo;->f:F

    .line 68
    .line 69
    iput v1, p0, Lcpo;->f:F

    .line 70
    .line 71
    iget v1, p1, Lcpo;->g:F

    .line 72
    .line 73
    iput v1, p0, Lcpo;->g:F

    .line 74
    .line 75
    iget v1, p1, Lcpo;->h:F

    .line 76
    .line 77
    iput v1, p0, Lcpo;->h:F

    .line 78
    .line 79
    iget v1, p1, Lcpo;->q:I

    .line 80
    .line 81
    const/4 v1, 0x0

    .line 82
    iput v1, p0, Lcpo;->q:I

    .line 83
    .line 84
    iget v1, p1, Lcpo;->i:I

    .line 85
    .line 86
    iput v1, p0, Lcpo;->i:I

    .line 87
    .line 88
    iget-object v1, p1, Lcpo;->j:Ljava/lang/String;

    .line 89
    .line 90
    iput-object v1, p0, Lcpo;->j:Ljava/lang/String;

    .line 91
    .line 92
    iget-object v1, p1, Lcpo;->j:Ljava/lang/String;

    .line 93
    .line 94
    if-eqz v1, :cond_0

    .line 95
    .line 96
    invoke-virtual {v0, v1, p0}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    :cond_0
    iget-object p1, p1, Lcpo;->k:Ljava/lang/Boolean;

    .line 100
    .line 101
    iput-object p1, p0, Lcpo;->k:Ljava/lang/Boolean;

    .line 102
    .line 103
    return-void
.end method


# virtual methods
.method public final a(Lcpm;Landroid/graphics/Matrix;Landroid/graphics/Canvas;II)V
    .locals 20

    .line 1
    move-object/from16 v6, p1

    .line 2
    .line 3
    iget-object v2, v6, Lcpm;->a:Landroid/graphics/Matrix;

    .line 4
    .line 5
    move-object/from16 v0, p2

    .line 6
    .line 7
    invoke-virtual {v2, v0}, Landroid/graphics/Matrix;->set(Landroid/graphics/Matrix;)V

    .line 8
    .line 9
    .line 10
    iget-object v0, v6, Lcpm;->j:Landroid/graphics/Matrix;

    .line 11
    .line 12
    invoke-virtual {v2, v0}, Landroid/graphics/Matrix;->preConcat(Landroid/graphics/Matrix;)Z

    .line 13
    .line 14
    .line 15
    invoke-virtual/range {p3 .. p3}, Landroid/graphics/Canvas;->save()I

    .line 16
    .line 17
    .line 18
    const/4 v7, 0x0

    .line 19
    move v8, v7

    .line 20
    :goto_0
    iget-object v0, v6, Lcpm;->b:Ljava/util/ArrayList;

    .line 21
    .line 22
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-ge v8, v1, :cond_13

    .line 27
    .line 28
    invoke-virtual {v0, v8}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    check-cast v0, Lbrq;

    .line 33
    .line 34
    instance-of v1, v0, Lcpm;

    .line 35
    .line 36
    if-eqz v1, :cond_0

    .line 37
    .line 38
    move-object v1, v0

    .line 39
    check-cast v1, Lcpm;

    .line 40
    .line 41
    move-object/from16 v0, p0

    .line 42
    .line 43
    move-object/from16 v3, p3

    .line 44
    .line 45
    move/from16 v4, p4

    .line 46
    .line 47
    move/from16 v5, p5

    .line 48
    .line 49
    invoke-virtual/range {v0 .. v5}, Lcpo;->a(Lcpm;Landroid/graphics/Matrix;Landroid/graphics/Canvas;II)V

    .line 50
    .line 51
    .line 52
    goto/16 :goto_9

    .line 53
    .line 54
    :cond_0
    move-object/from16 v1, p0

    .line 55
    .line 56
    move-object/from16 v3, p3

    .line 57
    .line 58
    instance-of v4, v0, Lcpn;

    .line 59
    .line 60
    if-eqz v4, :cond_11

    .line 61
    .line 62
    check-cast v0, Lcpn;

    .line 63
    .line 64
    move/from16 v4, p4

    .line 65
    .line 66
    int-to-float v5, v4

    .line 67
    iget v9, v1, Lcpo;->g:F

    .line 68
    .line 69
    div-float/2addr v5, v9

    .line 70
    move/from16 v9, p5

    .line 71
    .line 72
    int-to-float v10, v9

    .line 73
    iget v11, v1, Lcpo;->h:F

    .line 74
    .line 75
    div-float/2addr v10, v11

    .line 76
    iget-object v11, v1, Lcpo;->o:Landroid/graphics/Matrix;

    .line 77
    .line 78
    invoke-static {v5, v10}, Ljava/lang/Math;->min(FF)F

    .line 79
    .line 80
    .line 81
    move-result v12

    .line 82
    invoke-virtual {v11, v2}, Landroid/graphics/Matrix;->set(Landroid/graphics/Matrix;)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {v11, v5, v10}, Landroid/graphics/Matrix;->postScale(FF)Z

    .line 86
    .line 87
    .line 88
    const/4 v5, 0x4

    .line 89
    new-array v5, v5, [F

    .line 90
    .line 91
    fill-array-data v5, :array_0

    .line 92
    .line 93
    .line 94
    invoke-virtual {v2, v5}, Landroid/graphics/Matrix;->mapVectors([F)V

    .line 95
    .line 96
    .line 97
    aget v10, v5, v7

    .line 98
    .line 99
    float-to-double v13, v10

    .line 100
    const/4 v10, 0x1

    .line 101
    aget v15, v5, v10

    .line 102
    .line 103
    move/from16 p2, v7

    .line 104
    .line 105
    move/from16 v16, v8

    .line 106
    .line 107
    float-to-double v7, v15

    .line 108
    invoke-static {v13, v14, v7, v8}, Ljava/lang/Math;->hypot(DD)D

    .line 109
    .line 110
    .line 111
    move-result-wide v7

    .line 112
    double-to-float v7, v7

    .line 113
    const/4 v8, 0x2

    .line 114
    aget v13, v5, v8

    .line 115
    .line 116
    float-to-double v13, v13

    .line 117
    const/4 v15, 0x3

    .line 118
    move/from16 v17, v8

    .line 119
    .line 120
    aget v8, v5, v15

    .line 121
    .line 122
    move/from16 v19, v10

    .line 123
    .line 124
    move-object/from16 v18, v11

    .line 125
    .line 126
    float-to-double v10, v8

    .line 127
    invoke-static {v13, v14, v10, v11}, Ljava/lang/Math;->hypot(DD)D

    .line 128
    .line 129
    .line 130
    move-result-wide v10

    .line 131
    double-to-float v8, v10

    .line 132
    aget v10, v5, p2

    .line 133
    .line 134
    aget v11, v5, v19

    .line 135
    .line 136
    aget v13, v5, v17

    .line 137
    .line 138
    aget v5, v5, v15

    .line 139
    .line 140
    mul-float/2addr v10, v5

    .line 141
    mul-float/2addr v11, v13

    .line 142
    invoke-static {v7, v8}, Ljava/lang/Math;->max(FF)F

    .line 143
    .line 144
    .line 145
    move-result v5

    .line 146
    const/4 v7, 0x0

    .line 147
    cmpl-float v8, v5, v7

    .line 148
    .line 149
    if-lez v8, :cond_1

    .line 150
    .line 151
    sub-float/2addr v10, v11

    .line 152
    invoke-static {v10}, Ljava/lang/Math;->abs(F)F

    .line 153
    .line 154
    .line 155
    move-result v8

    .line 156
    div-float/2addr v8, v5

    .line 157
    goto :goto_1

    .line 158
    :cond_1
    move v8, v7

    .line 159
    :goto_1
    cmpl-float v5, v8, v7

    .line 160
    .line 161
    if-eqz v5, :cond_10

    .line 162
    .line 163
    iget-object v5, v1, Lcpo;->m:Landroid/graphics/Path;

    .line 164
    .line 165
    invoke-virtual {v5}, Landroid/graphics/Path;->reset()V

    .line 166
    .line 167
    .line 168
    iget-object v10, v0, Lcpn;->m:[Lbla;

    .line 169
    .line 170
    if-eqz v10, :cond_2

    .line 171
    .line 172
    invoke-static {v10, v5}, Lbon;->v([Lbla;Landroid/graphics/Path;)V

    .line 173
    .line 174
    .line 175
    :cond_2
    iget-object v10, v1, Lcpo;->n:Landroid/graphics/Path;

    .line 176
    .line 177
    invoke-virtual {v10}, Landroid/graphics/Path;->reset()V

    .line 178
    .line 179
    .line 180
    invoke-virtual {v0}, Lcpn;->s()Z

    .line 181
    .line 182
    .line 183
    move-result v11

    .line 184
    if-eqz v11, :cond_4

    .line 185
    .line 186
    iget v0, v0, Lcpn;->o:I

    .line 187
    .line 188
    if-nez v0, :cond_3

    .line 189
    .line 190
    sget-object v0, Landroid/graphics/Path$FillType;->WINDING:Landroid/graphics/Path$FillType;

    .line 191
    .line 192
    goto :goto_2

    .line 193
    :cond_3
    sget-object v0, Landroid/graphics/Path$FillType;->EVEN_ODD:Landroid/graphics/Path$FillType;

    .line 194
    .line 195
    :goto_2
    invoke-virtual {v10, v0}, Landroid/graphics/Path;->setFillType(Landroid/graphics/Path$FillType;)V

    .line 196
    .line 197
    .line 198
    move-object/from16 v11, v18

    .line 199
    .line 200
    invoke-virtual {v10, v5, v11}, Landroid/graphics/Path;->addPath(Landroid/graphics/Path;Landroid/graphics/Matrix;)V

    .line 201
    .line 202
    .line 203
    invoke-virtual {v3, v10}, Landroid/graphics/Canvas;->clipPath(Landroid/graphics/Path;)Z

    .line 204
    .line 205
    .line 206
    goto/16 :goto_8

    .line 207
    .line 208
    :cond_4
    move-object/from16 v11, v18

    .line 209
    .line 210
    check-cast v0, Lcpl;

    .line 211
    .line 212
    iget v13, v0, Lcpl;->e:F

    .line 213
    .line 214
    cmpl-float v14, v13, v7

    .line 215
    .line 216
    const/high16 v15, 0x3f800000    # 1.0f

    .line 217
    .line 218
    if-nez v14, :cond_5

    .line 219
    .line 220
    iget v14, v0, Lcpl;->f:F

    .line 221
    .line 222
    cmpl-float v14, v14, v15

    .line 223
    .line 224
    if-nez v14, :cond_5

    .line 225
    .line 226
    move-object/from16 v17, v2

    .line 227
    .line 228
    goto :goto_4

    .line 229
    :cond_5
    iget v14, v0, Lcpl;->g:F

    .line 230
    .line 231
    add-float/2addr v13, v14

    .line 232
    rem-float/2addr v13, v15

    .line 233
    move/from16 v17, v15

    .line 234
    .line 235
    iget v15, v0, Lcpl;->f:F

    .line 236
    .line 237
    add-float/2addr v15, v14

    .line 238
    rem-float v15, v15, v17

    .line 239
    .line 240
    iget-object v14, v1, Lcpo;->p:Landroid/graphics/PathMeasure;

    .line 241
    .line 242
    if-nez v14, :cond_6

    .line 243
    .line 244
    new-instance v14, Landroid/graphics/PathMeasure;

    .line 245
    .line 246
    invoke-direct {v14}, Landroid/graphics/PathMeasure;-><init>()V

    .line 247
    .line 248
    .line 249
    iput-object v14, v1, Lcpo;->p:Landroid/graphics/PathMeasure;

    .line 250
    .line 251
    :cond_6
    move/from16 v7, p2

    .line 252
    .line 253
    invoke-virtual {v14, v5, v7}, Landroid/graphics/PathMeasure;->setPath(Landroid/graphics/Path;Z)V

    .line 254
    .line 255
    .line 256
    iget-object v14, v1, Lcpo;->p:Landroid/graphics/PathMeasure;

    .line 257
    .line 258
    invoke-virtual {v14}, Landroid/graphics/PathMeasure;->getLength()F

    .line 259
    .line 260
    .line 261
    move-result v14

    .line 262
    mul-float/2addr v13, v14

    .line 263
    mul-float/2addr v15, v14

    .line 264
    invoke-virtual {v5}, Landroid/graphics/Path;->reset()V

    .line 265
    .line 266
    .line 267
    cmpl-float v17, v13, v15

    .line 268
    .line 269
    iget-object v7, v1, Lcpo;->p:Landroid/graphics/PathMeasure;

    .line 270
    .line 271
    if-lez v17, :cond_7

    .line 272
    .line 273
    move-object/from16 v17, v2

    .line 274
    .line 275
    move/from16 v2, v19

    .line 276
    .line 277
    invoke-virtual {v7, v13, v14, v5, v2}, Landroid/graphics/PathMeasure;->getSegment(FFLandroid/graphics/Path;Z)Z

    .line 278
    .line 279
    .line 280
    iget-object v7, v1, Lcpo;->p:Landroid/graphics/PathMeasure;

    .line 281
    .line 282
    const/4 v14, 0x0

    .line 283
    invoke-virtual {v7, v14, v15, v5, v2}, Landroid/graphics/PathMeasure;->getSegment(FFLandroid/graphics/Path;Z)Z

    .line 284
    .line 285
    .line 286
    goto :goto_3

    .line 287
    :cond_7
    move-object/from16 v17, v2

    .line 288
    .line 289
    move/from16 v2, v19

    .line 290
    .line 291
    const/4 v14, 0x0

    .line 292
    invoke-virtual {v7, v13, v15, v5, v2}, Landroid/graphics/PathMeasure;->getSegment(FFLandroid/graphics/Path;Z)Z

    .line 293
    .line 294
    .line 295
    :goto_3
    invoke-virtual {v5, v14, v14}, Landroid/graphics/Path;->rLineTo(FF)V

    .line 296
    .line 297
    .line 298
    :goto_4
    invoke-virtual {v10, v5, v11}, Landroid/graphics/Path;->addPath(Landroid/graphics/Path;Landroid/graphics/Matrix;)V

    .line 299
    .line 300
    .line 301
    iget-object v2, v0, Lcpl;->l:Lywd;

    .line 302
    .line 303
    invoke-virtual {v2}, Lywd;->i()Z

    .line 304
    .line 305
    .line 306
    move-result v2

    .line 307
    const/high16 v5, 0x437f0000    # 255.0f

    .line 308
    .line 309
    const/16 v7, 0xff

    .line 310
    .line 311
    const/4 v13, 0x0

    .line 312
    if-eqz v2, :cond_b

    .line 313
    .line 314
    iget-object v2, v0, Lcpl;->l:Lywd;

    .line 315
    .line 316
    iget-object v14, v1, Lcpo;->c:Landroid/graphics/Paint;

    .line 317
    .line 318
    if-nez v14, :cond_8

    .line 319
    .line 320
    new-instance v14, Landroid/graphics/Paint;

    .line 321
    .line 322
    const/4 v15, 0x1

    .line 323
    invoke-direct {v14, v15}, Landroid/graphics/Paint;-><init>(I)V

    .line 324
    .line 325
    .line 326
    iput-object v14, v1, Lcpo;->c:Landroid/graphics/Paint;

    .line 327
    .line 328
    sget-object v15, Landroid/graphics/Paint$Style;->FILL:Landroid/graphics/Paint$Style;

    .line 329
    .line 330
    invoke-virtual {v14, v15}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 331
    .line 332
    .line 333
    :cond_8
    iget-object v14, v1, Lcpo;->c:Landroid/graphics/Paint;

    .line 334
    .line 335
    invoke-virtual {v2}, Lywd;->f()Z

    .line 336
    .line 337
    .line 338
    move-result v15

    .line 339
    if-eqz v15, :cond_9

    .line 340
    .line 341
    iget-object v2, v2, Lywd;->c:Ljava/lang/Object;

    .line 342
    .line 343
    check-cast v2, Landroid/graphics/Shader;

    .line 344
    .line 345
    invoke-virtual {v2, v11}, Landroid/graphics/Shader;->setLocalMatrix(Landroid/graphics/Matrix;)V

    .line 346
    .line 347
    .line 348
    invoke-virtual {v14, v2}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 349
    .line 350
    .line 351
    iget v2, v0, Lcpl;->d:F

    .line 352
    .line 353
    mul-float/2addr v2, v5

    .line 354
    invoke-static {v2}, Ljava/lang/Math;->round(F)I

    .line 355
    .line 356
    .line 357
    move-result v2

    .line 358
    invoke-virtual {v14, v2}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 359
    .line 360
    .line 361
    goto :goto_5

    .line 362
    :cond_9
    invoke-virtual {v14, v13}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 363
    .line 364
    .line 365
    invoke-virtual {v14, v7}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 366
    .line 367
    .line 368
    iget v2, v2, Lywd;->b:I

    .line 369
    .line 370
    iget v15, v0, Lcpl;->d:F

    .line 371
    .line 372
    invoke-static {v2, v15}, Lcpr;->a(IF)I

    .line 373
    .line 374
    .line 375
    move-result v2

    .line 376
    invoke-virtual {v14, v2}, Landroid/graphics/Paint;->setColor(I)V

    .line 377
    .line 378
    .line 379
    :goto_5
    invoke-virtual {v14, v13}, Landroid/graphics/Paint;->setColorFilter(Landroid/graphics/ColorFilter;)Landroid/graphics/ColorFilter;

    .line 380
    .line 381
    .line 382
    iget v2, v0, Lcpl;->o:I

    .line 383
    .line 384
    if-nez v2, :cond_a

    .line 385
    .line 386
    sget-object v2, Landroid/graphics/Path$FillType;->WINDING:Landroid/graphics/Path$FillType;

    .line 387
    .line 388
    goto :goto_6

    .line 389
    :cond_a
    sget-object v2, Landroid/graphics/Path$FillType;->EVEN_ODD:Landroid/graphics/Path$FillType;

    .line 390
    .line 391
    :goto_6
    invoke-virtual {v10, v2}, Landroid/graphics/Path;->setFillType(Landroid/graphics/Path$FillType;)V

    .line 392
    .line 393
    .line 394
    invoke-virtual {v3, v10, v14}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 395
    .line 396
    .line 397
    :cond_b
    iget-object v2, v0, Lcpl;->k:Lywd;

    .line 398
    .line 399
    invoke-virtual {v2}, Lywd;->i()Z

    .line 400
    .line 401
    .line 402
    move-result v2

    .line 403
    if-eqz v2, :cond_12

    .line 404
    .line 405
    iget-object v2, v0, Lcpl;->k:Lywd;

    .line 406
    .line 407
    iget-object v14, v1, Lcpo;->b:Landroid/graphics/Paint;

    .line 408
    .line 409
    if-nez v14, :cond_c

    .line 410
    .line 411
    new-instance v14, Landroid/graphics/Paint;

    .line 412
    .line 413
    const/4 v15, 0x1

    .line 414
    invoke-direct {v14, v15}, Landroid/graphics/Paint;-><init>(I)V

    .line 415
    .line 416
    .line 417
    iput-object v14, v1, Lcpo;->b:Landroid/graphics/Paint;

    .line 418
    .line 419
    sget-object v15, Landroid/graphics/Paint$Style;->STROKE:Landroid/graphics/Paint$Style;

    .line 420
    .line 421
    invoke-virtual {v14, v15}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 422
    .line 423
    .line 424
    :cond_c
    iget-object v14, v1, Lcpo;->b:Landroid/graphics/Paint;

    .line 425
    .line 426
    iget-object v15, v0, Lcpl;->i:Landroid/graphics/Paint$Join;

    .line 427
    .line 428
    if-eqz v15, :cond_d

    .line 429
    .line 430
    invoke-virtual {v14, v15}, Landroid/graphics/Paint;->setStrokeJoin(Landroid/graphics/Paint$Join;)V

    .line 431
    .line 432
    .line 433
    :cond_d
    iget-object v15, v0, Lcpl;->h:Landroid/graphics/Paint$Cap;

    .line 434
    .line 435
    if-eqz v15, :cond_e

    .line 436
    .line 437
    invoke-virtual {v14, v15}, Landroid/graphics/Paint;->setStrokeCap(Landroid/graphics/Paint$Cap;)V

    .line 438
    .line 439
    .line 440
    :cond_e
    iget v15, v0, Lcpl;->j:F

    .line 441
    .line 442
    invoke-virtual {v14, v15}, Landroid/graphics/Paint;->setStrokeMiter(F)V

    .line 443
    .line 444
    .line 445
    invoke-virtual {v2}, Lywd;->f()Z

    .line 446
    .line 447
    .line 448
    move-result v15

    .line 449
    if-eqz v15, :cond_f

    .line 450
    .line 451
    iget-object v2, v2, Lywd;->c:Ljava/lang/Object;

    .line 452
    .line 453
    check-cast v2, Landroid/graphics/Shader;

    .line 454
    .line 455
    invoke-virtual {v2, v11}, Landroid/graphics/Shader;->setLocalMatrix(Landroid/graphics/Matrix;)V

    .line 456
    .line 457
    .line 458
    invoke-virtual {v14, v2}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 459
    .line 460
    .line 461
    iget v2, v0, Lcpl;->c:F

    .line 462
    .line 463
    mul-float/2addr v2, v5

    .line 464
    invoke-static {v2}, Ljava/lang/Math;->round(F)I

    .line 465
    .line 466
    .line 467
    move-result v2

    .line 468
    invoke-virtual {v14, v2}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 469
    .line 470
    .line 471
    goto :goto_7

    .line 472
    :cond_f
    invoke-virtual {v14, v13}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 473
    .line 474
    .line 475
    invoke-virtual {v14, v7}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 476
    .line 477
    .line 478
    iget v2, v2, Lywd;->b:I

    .line 479
    .line 480
    iget v5, v0, Lcpl;->c:F

    .line 481
    .line 482
    invoke-static {v2, v5}, Lcpr;->a(IF)I

    .line 483
    .line 484
    .line 485
    move-result v2

    .line 486
    invoke-virtual {v14, v2}, Landroid/graphics/Paint;->setColor(I)V

    .line 487
    .line 488
    .line 489
    :goto_7
    invoke-virtual {v14, v13}, Landroid/graphics/Paint;->setColorFilter(Landroid/graphics/ColorFilter;)Landroid/graphics/ColorFilter;

    .line 490
    .line 491
    .line 492
    mul-float/2addr v12, v8

    .line 493
    iget v0, v0, Lcpl;->b:F

    .line 494
    .line 495
    mul-float/2addr v0, v12

    .line 496
    invoke-virtual {v14, v0}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 497
    .line 498
    .line 499
    invoke-virtual {v3, v10, v14}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 500
    .line 501
    .line 502
    goto :goto_a

    .line 503
    :cond_10
    :goto_8
    move-object/from16 v17, v2

    .line 504
    .line 505
    goto :goto_a

    .line 506
    :cond_11
    :goto_9
    move-object/from16 v17, v2

    .line 507
    .line 508
    move/from16 v16, v8

    .line 509
    .line 510
    :cond_12
    :goto_a
    add-int/lit8 v8, v16, 0x1

    .line 511
    .line 512
    move-object/from16 v2, v17

    .line 513
    .line 514
    const/4 v7, 0x0

    .line 515
    goto/16 :goto_0

    .line 516
    .line 517
    :cond_13
    move-object/from16 v3, p3

    .line 518
    .line 519
    invoke-virtual {v3}, Landroid/graphics/Canvas;->restore()V

    .line 520
    .line 521
    .line 522
    return-void

    .line 523
    :array_0
    .array-data 4
        0x0
        0x3f800000    # 1.0f
        0x3f800000    # 1.0f
        0x0
    .end array-data
.end method

.method public getAlpha()F
    .locals 1

    .line 1
    invoke-virtual {p0}, Lcpo;->getRootAlpha()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    int-to-float p0, p0

    .line 6
    const/high16 v0, 0x437f0000    # 255.0f

    .line 7
    .line 8
    div-float/2addr p0, v0

    .line 9
    return p0
.end method

.method public getRootAlpha()I
    .locals 0

    .line 1
    iget p0, p0, Lcpo;->i:I

    .line 2
    .line 3
    return p0
.end method

.method public setAlpha(F)V
    .locals 1

    .line 1
    const/high16 v0, 0x437f0000    # 255.0f

    .line 2
    .line 3
    mul-float/2addr p1, v0

    .line 4
    float-to-int p1, p1

    .line 5
    invoke-virtual {p0, p1}, Lcpo;->setRootAlpha(I)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public setRootAlpha(I)V
    .locals 0

    .line 1
    iput p1, p0, Lcpo;->i:I

    .line 2
    .line 3
    return-void
.end method
