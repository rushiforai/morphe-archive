.class public final Lhqx;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Lowa;

.field public b:Lowb;

.field public final c:Landroid/view/View;

.field public d:Z

.field public e:F

.field public f:Landroid/view/View$OnAttachStateChangeListener;

.field private final g:F


# direct methods
.method public constructor <init>(Landroid/view/View;)V
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual/range {p1 .. p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-static {v1}, Lpjh;->aD(Landroid/content/Context;)Lnin;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    const-string v2, ".label.writing-tools-style-item-v2.item-ripple.on-surface"

    .line 15
    .line 16
    const/4 v3, 0x0

    .line 17
    invoke-interface {v1, v2, v3}, Lnin;->b(Ljava/lang/String;I)Landroid/content/res/ColorStateList;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-virtual {v1}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    invoke-virtual/range {p1 .. p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    move-object/from16 v4, p1

    .line 30
    .line 31
    iput-object v4, v0, Lhqx;->c:Landroid/view/View;

    .line 32
    .line 33
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 34
    .line 35
    .line 36
    move-result-object v4

    .line 37
    invoke-virtual {v4}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 38
    .line 39
    .line 40
    move-result-object v4

    .line 41
    iget v4, v4, Landroid/util/DisplayMetrics;->density:F

    .line 42
    .line 43
    iput v4, v0, Lhqx;->g:F

    .line 44
    .line 45
    const/high16 v5, 0x41e00000    # 28.0f

    .line 46
    .line 47
    mul-float/2addr v5, v4

    .line 48
    iput v5, v0, Lhqx;->e:F

    .line 49
    .line 50
    invoke-static {v1}, Landroid/graphics/Color;->alpha(I)I

    .line 51
    .line 52
    .line 53
    move-result v5

    .line 54
    int-to-float v5, v5

    .line 55
    sget v6, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 56
    .line 57
    const/16 v7, 0x21

    .line 58
    .line 59
    if-lt v6, v7, :cond_0

    .line 60
    .line 61
    sget-object v6, Lhwk;->am:Lomh;

    .line 62
    .line 63
    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v6

    .line 67
    check-cast v6, Ljava/lang/Boolean;

    .line 68
    .line 69
    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    .line 70
    .line 71
    .line 72
    move-result v6

    .line 73
    if-eqz v6, :cond_0

    .line 74
    .line 75
    const/high16 v6, 0x437f0000    # 255.0f

    .line 76
    .line 77
    div-float/2addr v5, v6

    .line 78
    sget-object v6, Lwly;->a:Lwlp;

    .line 79
    .line 80
    new-instance v6, Lowb;

    .line 81
    .line 82
    const/4 v11, 0x0

    .line 83
    const/4 v12, 0x0

    .line 84
    const/4 v7, 0x1

    .line 85
    const/4 v8, 0x1

    .line 86
    const/4 v9, 0x0

    .line 87
    const/4 v10, 0x1

    .line 88
    invoke-direct/range {v6 .. v12}, Lowb;-><init>(ZZZZZZ)V

    .line 89
    .line 90
    .line 91
    iput-object v6, v0, Lhqx;->b:Lowb;

    .line 92
    .line 93
    new-instance v7, Lowa;

    .line 94
    .line 95
    invoke-direct {v7, v6}, Lowa;-><init>(Lowb;)V

    .line 96
    .line 97
    .line 98
    iput-object v7, v0, Lhqx;->a:Lowa;

    .line 99
    .line 100
    const/4 v0, 0x4

    .line 101
    invoke-static {v1, v2, v0}, Lowe;->a(ILandroid/content/Context;I)[I

    .line 102
    .line 103
    .line 104
    move-result-object v2

    .line 105
    const/4 v7, 0x1

    .line 106
    aget v2, v2, v7

    .line 107
    .line 108
    int-to-long v8, v2

    .line 109
    int-to-long v1, v1

    .line 110
    sget-object v10, Lwly;->l:Lwlk;

    .line 111
    .line 112
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 113
    .line 114
    .line 115
    move-result-object v11

    .line 116
    sget-object v12, Lwly;->q:Lwlk;

    .line 117
    .line 118
    invoke-static {v8, v9}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 119
    .line 120
    .line 121
    move-result-object v13

    .line 122
    sget-object v14, Lwly;->r:Lwlk;

    .line 123
    .line 124
    sget-object v16, Lwly;->K:Lwlk;

    .line 125
    .line 126
    move-object v15, v13

    .line 127
    move-object/from16 v17, v13

    .line 128
    .line 129
    invoke-static/range {v10 .. v17}, Lwze;->n(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 130
    .line 131
    .line 132
    move-result-object v1

    .line 133
    invoke-virtual {v6, v1}, Lowb;->b(Ljava/util/Map;)V

    .line 134
    .line 135
    .line 136
    new-instance v8, Lylb;

    .line 137
    .line 138
    sget-object v1, Lowb;->b:Lwlp;

    .line 139
    .line 140
    const/high16 v2, 0x3f800000    # 1.0f

    .line 141
    .line 142
    invoke-static {v2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 143
    .line 144
    .line 145
    move-result-object v2

    .line 146
    invoke-direct {v8, v1, v2}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 147
    .line 148
    .line 149
    new-instance v9, Lylb;

    .line 150
    .line 151
    sget-object v1, Lowb;->c:Lwlp;

    .line 152
    .line 153
    const/4 v10, 0x0

    .line 154
    invoke-static {v10}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 155
    .line 156
    .line 157
    move-result-object v10

    .line 158
    invoke-direct {v9, v1, v10}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 159
    .line 160
    .line 161
    new-instance v1, Lylb;

    .line 162
    .line 163
    sget-object v11, Lowb;->d:Lwlp;

    .line 164
    .line 165
    const/high16 v12, 0x3f000000    # 0.5f

    .line 166
    .line 167
    invoke-static {v12}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 168
    .line 169
    .line 170
    move-result-object v12

    .line 171
    invoke-direct {v1, v11, v12}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 172
    .line 173
    .line 174
    new-instance v11, Lylb;

    .line 175
    .line 176
    sget-object v13, Lowb;->e:Lwlp;

    .line 177
    .line 178
    invoke-direct {v11, v13, v10}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 179
    .line 180
    .line 181
    new-instance v13, Lylb;

    .line 182
    .line 183
    sget-object v14, Lwly;->g:Lwll;

    .line 184
    .line 185
    new-array v15, v0, [F

    .line 186
    .line 187
    fill-array-data v15, :array_0

    .line 188
    .line 189
    .line 190
    invoke-direct {v13, v14, v15}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 191
    .line 192
    .line 193
    move-object v14, v13

    .line 194
    new-instance v13, Lylb;

    .line 195
    .line 196
    sget-object v15, Lwly;->h:Lwlm;

    .line 197
    .line 198
    const/high16 v16, 0x42200000    # 40.0f

    .line 199
    .line 200
    mul-float v16, v16, v4

    .line 201
    .line 202
    move/from16 p0, v0

    .line 203
    .line 204
    invoke-static/range {v16 .. v16}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 205
    .line 206
    .line 207
    move-result-object v0

    .line 208
    invoke-direct {v13, v15, v0}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 209
    .line 210
    .line 211
    move-object v0, v14

    .line 212
    new-instance v14, Lylb;

    .line 213
    .line 214
    sget-object v15, Lwly;->i:Lwlp;

    .line 215
    .line 216
    invoke-static {v5}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 217
    .line 218
    .line 219
    move-result-object v5

    .line 220
    invoke-direct {v14, v15, v5}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 221
    .line 222
    .line 223
    new-instance v15, Lylb;

    .line 224
    .line 225
    sget-object v5, Lwly;->j:Lwlm;

    .line 226
    .line 227
    const/high16 v16, 0x41f00000    # 30.0f

    .line 228
    .line 229
    mul-float v4, v4, v16

    .line 230
    .line 231
    invoke-static {v4}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 232
    .line 233
    .line 234
    move-result-object v4

    .line 235
    invoke-direct {v15, v5, v4}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 236
    .line 237
    .line 238
    new-instance v4, Lylb;

    .line 239
    .line 240
    sget-object v5, Lwly;->t:Lwlm;

    .line 241
    .line 242
    const v16, 0x412ccccd    # 10.8f

    .line 243
    .line 244
    .line 245
    move/from16 v17, v3

    .line 246
    .line 247
    invoke-static/range {v16 .. v16}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 248
    .line 249
    .line 250
    move-result-object v3

    .line 251
    invoke-direct {v4, v5, v3}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 252
    .line 253
    .line 254
    new-instance v3, Lylb;

    .line 255
    .line 256
    sget-object v5, Lwly;->u:Lwlm;

    .line 257
    .line 258
    const v16, 0x41ad999a    # 21.7f

    .line 259
    .line 260
    .line 261
    move/from16 p1, v7

    .line 262
    .line 263
    invoke-static/range {v16 .. v16}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 264
    .line 265
    .line 266
    move-result-object v7

    .line 267
    invoke-direct {v3, v5, v7}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 268
    .line 269
    .line 270
    new-instance v5, Lylb;

    .line 271
    .line 272
    sget-object v7, Lwly;->s:Lwlp;

    .line 273
    .line 274
    invoke-direct {v5, v7, v10}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 275
    .line 276
    .line 277
    new-instance v7, Lylb;

    .line 278
    .line 279
    move-object/from16 v16, v0

    .line 280
    .line 281
    sget-object v0, Lwly;->y:Lwlm;

    .line 282
    .line 283
    const/high16 v18, 0x41200000    # 10.0f

    .line 284
    .line 285
    move-object/from16 v19, v1

    .line 286
    .line 287
    invoke-static/range {v18 .. v18}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 288
    .line 289
    .line 290
    move-result-object v1

    .line 291
    invoke-direct {v7, v0, v1}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 292
    .line 293
    .line 294
    const/4 v0, 0x6

    .line 295
    new-array v0, v0, [Lylb;

    .line 296
    .line 297
    new-instance v1, Lylb;

    .line 298
    .line 299
    move-object/from16 v20, v0

    .line 300
    .line 301
    sget-object v0, Lwly;->F:Lwlm;

    .line 302
    .line 303
    invoke-direct {v1, v0, v10}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 304
    .line 305
    .line 306
    aput-object v1, v20, v17

    .line 307
    .line 308
    new-instance v0, Lylb;

    .line 309
    .line 310
    sget-object v1, Lwly;->G:Lwlm;

    .line 311
    .line 312
    invoke-direct {v0, v1, v10}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 313
    .line 314
    .line 315
    aput-object v0, v20, p1

    .line 316
    .line 317
    new-instance v0, Lylb;

    .line 318
    .line 319
    sget-object v1, Lwly;->H:Lwlp;

    .line 320
    .line 321
    const v10, 0x3dcccccd    # 0.1f

    .line 322
    .line 323
    .line 324
    invoke-static {v10}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 325
    .line 326
    .line 327
    move-result-object v10

    .line 328
    invoke-direct {v0, v1, v10}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 329
    .line 330
    .line 331
    const/4 v1, 0x2

    .line 332
    aput-object v0, v20, v1

    .line 333
    .line 334
    new-instance v0, Lylb;

    .line 335
    .line 336
    sget-object v1, Lwly;->I:Lwlp;

    .line 337
    .line 338
    invoke-direct {v0, v1, v12}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 339
    .line 340
    .line 341
    const/4 v1, 0x3

    .line 342
    aput-object v0, v20, v1

    .line 343
    .line 344
    new-instance v0, Lylb;

    .line 345
    .line 346
    sget-object v1, Lwly;->J:Lwlm;

    .line 347
    .line 348
    const/high16 v10, 0x40400000    # 3.0f

    .line 349
    .line 350
    invoke-static {v10}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 351
    .line 352
    .line 353
    move-result-object v10

    .line 354
    invoke-direct {v0, v1, v10}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 355
    .line 356
    .line 357
    aput-object v0, v20, p0

    .line 358
    .line 359
    new-instance v0, Lylb;

    .line 360
    .line 361
    sget-object v1, Lwly;->E:Lwlp;

    .line 362
    .line 363
    invoke-direct {v0, v1, v2}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 364
    .line 365
    .line 366
    const/4 v1, 0x5

    .line 367
    aput-object v0, v20, v1

    .line 368
    .line 369
    move-object/from16 v17, v3

    .line 370
    .line 371
    move-object/from16 v18, v5

    .line 372
    .line 373
    move-object/from16 v12, v16

    .line 374
    .line 375
    move-object/from16 v10, v19

    .line 376
    .line 377
    move-object/from16 v16, v4

    .line 378
    .line 379
    move-object/from16 v19, v7

    .line 380
    .line 381
    invoke-static/range {v8 .. v20}, Lwyx;->B(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Lwyx;

    .line 382
    .line 383
    .line 384
    move-result-object v0

    .line 385
    invoke-virtual {v6, v0}, Lowb;->c(Ljava/util/List;)V

    .line 386
    .line 387
    .line 388
    :cond_0
    return-void

    .line 389
    :array_0
    .array-data 4
        0x0
        0x0
        0x0
        0x0
    .end array-data
.end method

.method static b(Lcom/google/android/material/button/MaterialButton;I)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lcom/google/android/material/button/MaterialButton;->getTextColors()Landroid/content/res/ColorStateList;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {v0, p1}, Landroid/content/res/ColorStateList;->withAlpha(I)Landroid/content/res/ColorStateList;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-virtual {p0, v1}, Lcom/google/android/material/button/MaterialButton;->setTextColor(Landroid/content/res/ColorStateList;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    iget-object v1, p0, Lcom/google/android/material/button/MaterialButton;->c:Landroid/content/res/ColorStateList;

    .line 15
    .line 16
    if-eqz v1, :cond_1

    .line 17
    .line 18
    invoke-virtual {v1, p1}, Landroid/content/res/ColorStateList;->withAlpha(I)Landroid/content/res/ColorStateList;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    invoke-virtual {p0, p1}, Lcom/google/android/material/button/MaterialButton;->r(Landroid/content/res/ColorStateList;)V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_1
    if-eqz v0, :cond_2

    .line 27
    .line 28
    invoke-virtual {v0, p1}, Landroid/content/res/ColorStateList;->withAlpha(I)Landroid/content/res/ColorStateList;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    invoke-virtual {p0, p1}, Lcom/google/android/material/button/MaterialButton;->r(Landroid/content/res/ColorStateList;)V

    .line 33
    .line 34
    .line 35
    :cond_2
    :goto_0
    return-void
.end method


# virtual methods
.method public final a(Z)V
    .locals 22

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v2, v0, Lhqx;->b:Lowb;

    .line 4
    .line 5
    iget-object v3, v0, Lhqx;->a:Lowa;

    .line 6
    .line 7
    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 8
    .line 9
    const/16 v5, 0x21

    .line 10
    .line 11
    if-lt v4, v5, :cond_5

    .line 12
    .line 13
    if-eqz v2, :cond_5

    .line 14
    .line 15
    if-eqz v3, :cond_5

    .line 16
    .line 17
    const/4 v4, 0x1

    .line 18
    iput-boolean v4, v0, Lhqx;->d:Z

    .line 19
    .line 20
    iget-object v5, v0, Lhqx;->f:Landroid/view/View$OnAttachStateChangeListener;

    .line 21
    .line 22
    if-nez v5, :cond_0

    .line 23
    .line 24
    new-instance v5, Lbrm;

    .line 25
    .line 26
    const/4 v6, 0x5

    .line 27
    invoke-direct {v5, v0, v3, v6}, Lbrm;-><init>(Lhqx;Lowa;I)V

    .line 28
    .line 29
    .line 30
    iput-object v5, v0, Lhqx;->f:Landroid/view/View$OnAttachStateChangeListener;

    .line 31
    .line 32
    iget-object v6, v0, Lhqx;->c:Landroid/view/View;

    .line 33
    .line 34
    invoke-virtual {v6, v5}, Landroid/view/View;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 35
    .line 36
    .line 37
    :cond_0
    sget-object v5, Lwly;->a:Lwlp;

    .line 38
    .line 39
    iget-object v5, v0, Lhqx;->c:Landroid/view/View;

    .line 40
    .line 41
    invoke-virtual {v5}, Landroid/view/View;->getBackgroundTintList()Landroid/content/res/ColorStateList;

    .line 42
    .line 43
    .line 44
    move-result-object v6

    .line 45
    const/4 v7, 0x0

    .line 46
    if-eqz p1, :cond_1

    .line 47
    .line 48
    invoke-static {v7}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    .line 49
    .line 50
    .line 51
    move-result-object v8

    .line 52
    invoke-virtual {v5, v8}, Landroid/view/View;->setBackgroundTintList(Landroid/content/res/ColorStateList;)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {v5, v3}, Landroid/view/View;->setForeground(Landroid/graphics/drawable/Drawable;)V

    .line 56
    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_1
    const v8, 0x7f0b2a21

    .line 60
    .line 61
    .line 62
    invoke-virtual {v5, v8}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v9

    .line 66
    if-nez v9, :cond_2

    .line 67
    .line 68
    invoke-virtual {v5}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 69
    .line 70
    .line 71
    move-result-object v9

    .line 72
    invoke-virtual {v5, v8, v9}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    :cond_2
    invoke-virtual {v5, v3}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 76
    .line 77
    .line 78
    instance-of v8, v5, Lcom/google/android/material/button/MaterialButton;

    .line 79
    .line 80
    if-eqz v8, :cond_3

    .line 81
    .line 82
    check-cast v5, Lcom/google/android/material/button/MaterialButton;

    .line 83
    .line 84
    invoke-static {v5, v7}, Lhqx;->b(Lcom/google/android/material/button/MaterialButton;I)V

    .line 85
    .line 86
    .line 87
    :cond_3
    :goto_0
    new-instance v5, Lylb;

    .line 88
    .line 89
    sget-object v8, Lowb;->b:Lwlp;

    .line 90
    .line 91
    const/high16 v9, 0x3f800000    # 1.0f

    .line 92
    .line 93
    invoke-static {v9}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 94
    .line 95
    .line 96
    move-result-object v9

    .line 97
    invoke-direct {v5, v8, v9}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    new-instance v8, Lylb;

    .line 101
    .line 102
    sget-object v10, Lowb;->c:Lwlp;

    .line 103
    .line 104
    const/4 v11, 0x0

    .line 105
    invoke-static {v11}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 106
    .line 107
    .line 108
    move-result-object v11

    .line 109
    invoke-direct {v8, v10, v11}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 110
    .line 111
    .line 112
    new-instance v12, Lylb;

    .line 113
    .line 114
    sget-object v13, Lowb;->d:Lwlp;

    .line 115
    .line 116
    const/high16 v14, 0x3f000000    # 0.5f

    .line 117
    .line 118
    invoke-static {v14}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 119
    .line 120
    .line 121
    move-result-object v14

    .line 122
    invoke-direct {v12, v13, v14}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 123
    .line 124
    .line 125
    new-instance v13, Lylb;

    .line 126
    .line 127
    sget-object v15, Lowb;->e:Lwlp;

    .line 128
    .line 129
    invoke-direct {v13, v15, v11}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 130
    .line 131
    .line 132
    invoke-static {v5, v8, v12, v13}, Lwyx;->t(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 133
    .line 134
    .line 135
    move-result-object v5

    .line 136
    invoke-virtual {v2, v5}, Lowb;->c(Ljava/util/List;)V

    .line 137
    .line 138
    .line 139
    iget v5, v0, Lhqx;->e:F

    .line 140
    .line 141
    const/4 v8, 0x4

    .line 142
    new-array v8, v8, [F

    .line 143
    .line 144
    aput v5, v8, v7

    .line 145
    .line 146
    aput v5, v8, v4

    .line 147
    .line 148
    const/4 v7, 0x2

    .line 149
    aput v5, v8, v7

    .line 150
    .line 151
    const/4 v7, 0x3

    .line 152
    aput v5, v8, v7

    .line 153
    .line 154
    new-instance v5, Lylb;

    .line 155
    .line 156
    new-instance v7, Lowg;

    .line 157
    .line 158
    const-wide/16 v12, 0x46a

    .line 159
    .line 160
    const/4 v4, 0x0

    .line 161
    invoke-direct {v7, v9, v12, v13, v4}, Lowg;-><init>(Ljava/lang/Object;JLbax;)V

    .line 162
    .line 163
    .line 164
    invoke-static {v7}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 165
    .line 166
    .line 167
    move-result-object v7

    .line 168
    invoke-direct {v5, v10, v7}, Lylb;-><init>(Lwma;Ljava/util/List;)V

    .line 169
    .line 170
    .line 171
    new-instance v7, Lylb;

    .line 172
    .line 173
    new-instance v10, Lowg;

    .line 174
    .line 175
    invoke-direct {v10, v14, v12, v13, v4}, Lowg;-><init>(Ljava/lang/Object;JLbax;)V

    .line 176
    .line 177
    .line 178
    invoke-static {v10}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 179
    .line 180
    .line 181
    move-result-object v10

    .line 182
    invoke-direct {v7, v15, v10}, Lylb;-><init>(Lwma;Ljava/util/List;)V

    .line 183
    .line 184
    .line 185
    new-instance v10, Lylb;

    .line 186
    .line 187
    sget-object v14, Lwly;->g:Lwll;

    .line 188
    .line 189
    new-instance v15, Lowg;

    .line 190
    .line 191
    invoke-direct {v15, v8, v12, v13, v4}, Lowg;-><init>(Ljava/lang/Object;JLbax;)V

    .line 192
    .line 193
    .line 194
    invoke-static {v15}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 195
    .line 196
    .line 197
    move-result-object v8

    .line 198
    invoke-direct {v10, v14, v8}, Lylb;-><init>(Lwma;Ljava/util/List;)V

    .line 199
    .line 200
    .line 201
    iget v8, v0, Lhqx;->g:F

    .line 202
    .line 203
    new-instance v12, Lylb;

    .line 204
    .line 205
    sget-object v13, Lwly;->j:Lwlm;

    .line 206
    .line 207
    new-instance v14, Lowg;

    .line 208
    .line 209
    const/high16 v15, 0x41f00000    # 30.0f

    .line 210
    .line 211
    mul-float/2addr v15, v8

    .line 212
    invoke-static {v15}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 213
    .line 214
    .line 215
    move-result-object v15

    .line 216
    move-object/from16 v17, v7

    .line 217
    .line 218
    move/from16 v16, v8

    .line 219
    .line 220
    const-wide/16 v7, 0x320

    .line 221
    .line 222
    invoke-direct {v14, v15, v7, v8, v4}, Lowg;-><init>(Ljava/lang/Object;JLbax;)V

    .line 223
    .line 224
    .line 225
    new-instance v15, Lowg;

    .line 226
    .line 227
    const-wide/16 v7, 0x5dc

    .line 228
    .line 229
    invoke-direct {v15, v11, v7, v8, v4}, Lowg;-><init>(Ljava/lang/Object;JLbax;)V

    .line 230
    .line 231
    .line 232
    invoke-static {v14, v15}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 233
    .line 234
    .line 235
    move-result-object v14

    .line 236
    invoke-direct {v12, v13, v14}, Lylb;-><init>(Lwma;Ljava/util/List;)V

    .line 237
    .line 238
    .line 239
    new-instance v13, Lylb;

    .line 240
    .line 241
    sget-object v14, Lwly;->G:Lwlm;

    .line 242
    .line 243
    new-instance v15, Lowg;

    .line 244
    .line 245
    const/high16 v20, 0x41a00000    # 20.0f

    .line 246
    .line 247
    mul-float v16, v16, v20

    .line 248
    .line 249
    invoke-static/range {v16 .. v16}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 250
    .line 251
    .line 252
    move-result-object v7

    .line 253
    move-object/from16 v16, v5

    .line 254
    .line 255
    const-wide/16 v4, 0xc8

    .line 256
    .line 257
    sget-object v8, Lowb;->a:Lbbb;

    .line 258
    .line 259
    invoke-direct {v15, v7, v4, v5, v8}, Lowg;-><init>(Ljava/lang/Object;JLbax;)V

    .line 260
    .line 261
    .line 262
    new-instance v4, Lowg;

    .line 263
    .line 264
    const-wide/16 v0, 0x320

    .line 265
    .line 266
    const/4 v8, 0x0

    .line 267
    invoke-direct {v4, v7, v0, v1, v8}, Lowg;-><init>(Ljava/lang/Object;JLbax;)V

    .line 268
    .line 269
    .line 270
    new-instance v5, Lowg;

    .line 271
    .line 272
    const-wide/16 v0, 0x5dc

    .line 273
    .line 274
    invoke-direct {v5, v11, v0, v1, v8}, Lowg;-><init>(Ljava/lang/Object;JLbax;)V

    .line 275
    .line 276
    .line 277
    invoke-static {v15, v4, v5}, Lwyx;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 278
    .line 279
    .line 280
    move-result-object v0

    .line 281
    invoke-direct {v13, v14, v0}, Lylb;-><init>(Lwma;Ljava/util/List;)V

    .line 282
    .line 283
    .line 284
    new-instance v0, Lylb;

    .line 285
    .line 286
    sget-object v1, Lwly;->E:Lwlp;

    .line 287
    .line 288
    new-instance v4, Lowg;

    .line 289
    .line 290
    const-wide/16 v14, 0x190

    .line 291
    .line 292
    invoke-direct {v4, v9, v14, v15, v8}, Lowg;-><init>(Ljava/lang/Object;JLbax;)V

    .line 293
    .line 294
    .line 295
    new-instance v5, Lowg;

    .line 296
    .line 297
    const-wide/16 v14, 0x320

    .line 298
    .line 299
    invoke-direct {v5, v11, v14, v15, v8}, Lowg;-><init>(Ljava/lang/Object;JLbax;)V

    .line 300
    .line 301
    .line 302
    invoke-static {v4, v5}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 303
    .line 304
    .line 305
    move-result-object v4

    .line 306
    invoke-direct {v0, v1, v4}, Lylb;-><init>(Lwma;Ljava/util/List;)V

    .line 307
    .line 308
    .line 309
    move-object/from16 v21, v0

    .line 310
    .line 311
    move-object/from16 v18, v10

    .line 312
    .line 313
    move-object/from16 v19, v12

    .line 314
    .line 315
    move-object/from16 v20, v13

    .line 316
    .line 317
    invoke-static/range {v16 .. v21}, Lwyx;->v(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 318
    .line 319
    .line 320
    move-result-object v0

    .line 321
    invoke-virtual {v2, v0}, Lowb;->a(Ljava/util/List;)V

    .line 322
    .line 323
    .line 324
    iget-boolean v0, v3, Lowa;->b:Z

    .line 325
    .line 326
    if-nez v0, :cond_4

    .line 327
    .line 328
    const/4 v0, 0x1

    .line 329
    iput-boolean v0, v3, Lowa;->b:Z

    .line 330
    .line 331
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 332
    .line 333
    .line 334
    move-result-object v0

    .line 335
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 336
    .line 337
    .line 338
    move-result-wide v0

    .line 339
    iget-object v4, v3, Lowa;->a:Lowb;

    .line 340
    .line 341
    iput-wide v0, v4, Lowb;->g:J

    .line 342
    .line 343
    invoke-virtual {v3}, Lowa;->a()V

    .line 344
    .line 345
    .line 346
    :cond_4
    new-instance v0, Lhqw;

    .line 347
    .line 348
    move-object/from16 v1, p0

    .line 349
    .line 350
    move/from16 v4, p1

    .line 351
    .line 352
    invoke-direct {v0, v1, v4, v6, v3}, Lhqw;-><init>(Lhqx;ZLandroid/content/res/ColorStateList;Lowa;)V

    .line 353
    .line 354
    .line 355
    iput-object v0, v2, Lowb;->j:Lacxh;

    .line 356
    .line 357
    :cond_5
    return-void
.end method
