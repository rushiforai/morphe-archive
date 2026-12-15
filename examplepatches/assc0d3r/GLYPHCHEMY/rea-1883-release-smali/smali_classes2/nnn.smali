.class public final Lnnn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnmi;


# instance fields
.field public final a:F

.field public b:Lbwe;

.field private final c:Landroid/content/Context;

.field private d:Landroid/animation/Animator;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnnn;->c:Landroid/content/Context;

    .line 5
    .line 6
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    const v0, 0x7f0c00d7

    .line 11
    .line 12
    .line 13
    invoke-virtual {p1, v0}, Landroid/content/res/Resources;->getInteger(I)I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    const v1, 0x7f0c0017

    .line 18
    .line 19
    .line 20
    invoke-virtual {p1, v1}, Landroid/content/res/Resources;->getInteger(I)I

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    int-to-float v1, v0

    .line 25
    add-int/2addr v0, p1

    .line 26
    int-to-float p1, v0

    .line 27
    div-float/2addr v1, p1

    .line 28
    iput v1, p0, Lnnn;->a:F

    .line 29
    .line 30
    return-void
.end method

.method public static c(Landroid/view/View;FF)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Landroid/view/View;->setTranslationX(F)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, p2}, Landroid/view/View;->setTranslationY(F)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method static bridge synthetic d(Lnnn;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lnnn;->d:Landroid/animation/Animator;

    .line 3
    .line 4
    return-void
.end method

.method private static e(Landroid/content/res/Resources;I)Ltpj;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, v0, :cond_1

    .line 3
    .line 4
    const/4 v0, 0x3

    .line 5
    if-eq p1, v0, :cond_0

    .line 6
    .line 7
    invoke-static {p0}, Ltpj;->b(Landroid/content/res/Resources;)Ltpj;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-static {p0}, Ltpj;->d(Landroid/content/res/Resources;)Ltpj;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    goto :goto_0

    .line 17
    :cond_1
    invoke-static {p0}, Ltpj;->e(Landroid/content/res/Resources;)Ltpj;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    iget-object v0, p0, Lnnn;->d:Landroid/animation/Animator;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0}, Landroid/animation/Animator;->cancel()V

    .line 7
    .line 8
    .line 9
    iput-object v1, p0, Lnnn;->d:Landroid/animation/Animator;

    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Lnnn;->b:Lbwe;

    .line 12
    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    invoke-virtual {v0}, Lbvz;->d()V

    .line 16
    .line 17
    .line 18
    iput-object v1, p0, Lnnn;->b:Lbwe;

    .line 19
    .line 20
    :cond_1
    return-void
.end method

.method public final b(Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;ZILcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;ZILjava/lang/Runnable;)V
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v3, p1

    .line 4
    .line 5
    move/from16 v0, p2

    .line 6
    .line 7
    move-object/from16 v9, p4

    .line 8
    .line 9
    move/from16 v2, p5

    .line 10
    .line 11
    invoke-virtual {v1}, Lnnn;->a()V

    .line 12
    .line 13
    .line 14
    invoke-static {}, Lskm;->h()Z

    .line 15
    .line 16
    .line 17
    move-result v4

    .line 18
    const/4 v5, 0x0

    .line 19
    if-eqz v4, :cond_e

    .line 20
    .line 21
    const/4 v4, 0x0

    .line 22
    if-eq v0, v2, :cond_1

    .line 23
    .line 24
    invoke-static/range {p3 .. p3}, Lpjh;->aq(I)Z

    .line 25
    .line 26
    .line 27
    move-result v6

    .line 28
    const v7, 0x7f070a20

    .line 29
    .line 30
    .line 31
    if-nez v6, :cond_0

    .line 32
    .line 33
    invoke-static/range {p6 .. p6}, Lpjh;->ap(I)Z

    .line 34
    .line 35
    .line 36
    move-result v6

    .line 37
    if-nez v6, :cond_0

    .line 38
    .line 39
    iget-object v6, v1, Lnnn;->c:Landroid/content/Context;

    .line 40
    .line 41
    invoke-virtual {v6}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 42
    .line 43
    .line 44
    move-result-object v6

    .line 45
    invoke-virtual {v6, v7}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 46
    .line 47
    .line 48
    move-result v6

    .line 49
    goto :goto_0

    .line 50
    :cond_0
    iget-object v6, v1, Lnnn;->c:Landroid/content/Context;

    .line 51
    .line 52
    invoke-virtual {v6}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 53
    .line 54
    .line 55
    move-result-object v6

    .line 56
    invoke-virtual {v6, v7}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 57
    .line 58
    .line 59
    move-result v6

    .line 60
    neg-int v6, v6

    .line 61
    :goto_0
    move v11, v4

    .line 62
    move-object v7, v5

    .line 63
    move v12, v6

    .line 64
    move v5, v11

    .line 65
    move v6, v5

    .line 66
    goto :goto_2

    .line 67
    :cond_1
    new-instance v6, Landroid/graphics/Rect;

    .line 68
    .line 69
    invoke-direct {v6}, Landroid/graphics/Rect;-><init>()V

    .line 70
    .line 71
    .line 72
    invoke-static {v6}, Ltsh;->B(Landroid/graphics/Rect;)V

    .line 73
    .line 74
    .line 75
    if-eqz v0, :cond_2

    .line 76
    .line 77
    invoke-static {v3, v6}, Ltrw;->e(Landroid/view/View;Landroid/graphics/Rect;)Landroid/util/Size;

    .line 78
    .line 79
    .line 80
    move-result-object v7

    .line 81
    invoke-virtual {v7}, Landroid/util/Size;->getHeight()I

    .line 82
    .line 83
    .line 84
    move-result v7

    .line 85
    invoke-static {v9, v6}, Ltrw;->e(Landroid/view/View;Landroid/graphics/Rect;)Landroid/util/Size;

    .line 86
    .line 87
    .line 88
    move-result-object v6

    .line 89
    invoke-virtual {v6}, Landroid/util/Size;->getHeight()I

    .line 90
    .line 91
    .line 92
    move-result v6

    .line 93
    goto :goto_1

    .line 94
    :cond_2
    invoke-static {v3, v6}, Ltrw;->e(Landroid/view/View;Landroid/graphics/Rect;)Landroid/util/Size;

    .line 95
    .line 96
    .line 97
    move-result-object v7

    .line 98
    invoke-virtual {v7}, Landroid/util/Size;->getWidth()I

    .line 99
    .line 100
    .line 101
    move-result v7

    .line 102
    invoke-static {v9, v6}, Ltrw;->e(Landroid/view/View;Landroid/graphics/Rect;)Landroid/util/Size;

    .line 103
    .line 104
    .line 105
    move-result-object v6

    .line 106
    invoke-virtual {v6}, Landroid/util/Size;->getWidth()I

    .line 107
    .line 108
    .line 109
    move-result v6

    .line 110
    :goto_1
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->getTranslationX()F

    .line 111
    .line 112
    .line 113
    move-result v8

    .line 114
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->getTranslationY()F

    .line 115
    .line 116
    .line 117
    move-result v11

    .line 118
    if-ne v7, v6, :cond_3

    .line 119
    .line 120
    cmpl-float v12, v8, v4

    .line 121
    .line 122
    if-nez v12, :cond_3

    .line 123
    .line 124
    cmpl-float v4, v11, v4

    .line 125
    .line 126
    if-eqz v4, :cond_e

    .line 127
    .line 128
    :cond_3
    iget v4, v1, Lnnn;->a:F

    .line 129
    .line 130
    const/high16 v12, 0x3f800000    # 1.0f

    .line 131
    .line 132
    sub-float/2addr v12, v4

    .line 133
    mul-float/2addr v8, v12

    .line 134
    mul-float/2addr v11, v12

    .line 135
    sub-int v12, v6, v7

    .line 136
    .line 137
    int-to-float v7, v7

    .line 138
    int-to-float v12, v12

    .line 139
    mul-float/2addr v12, v4

    .line 140
    add-float/2addr v12, v7

    .line 141
    int-to-float v4, v6

    .line 142
    div-float v4, v12, v4

    .line 143
    .line 144
    div-float v6, v12, v7

    .line 145
    .line 146
    move v7, v11

    .line 147
    move v11, v4

    .line 148
    move v4, v6

    .line 149
    move v6, v7

    .line 150
    move-object v7, v5

    .line 151
    move v5, v8

    .line 152
    const/4 v12, 0x0

    .line 153
    :goto_2
    sget v8, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 154
    .line 155
    const/16 v13, 0x1c

    .line 156
    .line 157
    const/4 v14, 0x2

    .line 158
    const/4 v15, 0x1

    .line 159
    if-lt v8, v13, :cond_c

    .line 160
    .line 161
    iget-object v8, v1, Lnnn;->c:Landroid/content/Context;

    .line 162
    .line 163
    invoke-virtual {v8}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 164
    .line 165
    .line 166
    move-result-object v8

    .line 167
    if-eqz v0, :cond_5

    .line 168
    .line 169
    if-eqz v2, :cond_4

    .line 170
    .line 171
    move v0, v15

    .line 172
    move v13, v0

    .line 173
    goto :goto_4

    .line 174
    :cond_4
    const/4 v2, 0x0

    .line 175
    :cond_5
    const/4 v13, 0x3

    .line 176
    if-eqz v0, :cond_7

    .line 177
    .line 178
    invoke-static/range {p6 .. p6}, Lpjh;->ao(I)Z

    .line 179
    .line 180
    .line 181
    move-result v0

    .line 182
    if-ne v15, v0, :cond_6

    .line 183
    .line 184
    move v13, v14

    .line 185
    :cond_6
    move v0, v15

    .line 186
    goto :goto_4

    .line 187
    :cond_7
    invoke-static/range {p3 .. p3}, Lpjh;->ao(I)Z

    .line 188
    .line 189
    .line 190
    move-result v0

    .line 191
    if-nez v2, :cond_9

    .line 192
    .line 193
    if-eq v15, v0, :cond_8

    .line 194
    .line 195
    move v0, v13

    .line 196
    goto :goto_3

    .line 197
    :cond_8
    move v0, v14

    .line 198
    :goto_3
    invoke-static/range {p6 .. p6}, Lpjh;->ao(I)Z

    .line 199
    .line 200
    .line 201
    move-result v2

    .line 202
    if-ne v15, v2, :cond_b

    .line 203
    .line 204
    move v13, v14

    .line 205
    goto :goto_4

    .line 206
    :cond_9
    if-ne v15, v0, :cond_a

    .line 207
    .line 208
    move v13, v14

    .line 209
    :cond_a
    move v0, v13

    .line 210
    move v13, v15

    .line 211
    :cond_b
    :goto_4
    if-ne v0, v13, :cond_d

    .line 212
    .line 213
    :cond_c
    move-object v8, v7

    .line 214
    goto :goto_5

    .line 215
    :cond_d
    new-instance v2, Lnog;

    .line 216
    .line 217
    invoke-static {v8, v0}, Lnnn;->e(Landroid/content/res/Resources;I)Ltpj;

    .line 218
    .line 219
    .line 220
    move-result-object v0

    .line 221
    invoke-static {v8, v13}, Lnnn;->e(Landroid/content/res/Resources;I)Ltpj;

    .line 222
    .line 223
    .line 224
    move-result-object v7

    .line 225
    invoke-direct {v2, v0, v7}, Lnog;-><init>(Ltpj;Ltpj;)V

    .line 226
    .line 227
    .line 228
    move-object v8, v2

    .line 229
    :goto_5
    new-array v0, v14, [F

    .line 230
    .line 231
    fill-array-data v0, :array_0

    .line 232
    .line 233
    .line 234
    invoke-static {v0}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 235
    .line 236
    .line 237
    move-result-object v13

    .line 238
    move v2, v4

    .line 239
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->getTranslationX()F

    .line 240
    .line 241
    .line 242
    move-result v4

    .line 243
    move v7, v6

    .line 244
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->getTranslationY()F

    .line 245
    .line 246
    .line 247
    move-result v6

    .line 248
    iget-object v0, v1, Lnnn;->c:Landroid/content/Context;

    .line 249
    .line 250
    const/16 v16, 0x0

    .line 251
    .line 252
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 253
    .line 254
    .line 255
    move-result-object v10

    .line 256
    move/from16 v17, v15

    .line 257
    .line 258
    const v15, 0x7f0c00d7

    .line 259
    .line 260
    .line 261
    invoke-virtual {v10, v15}, Landroid/content/res/Resources;->getInteger(I)I

    .line 262
    .line 263
    .line 264
    move-result v10

    .line 265
    int-to-long v14, v10

    .line 266
    invoke-virtual {v13, v14, v15}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 267
    .line 268
    .line 269
    move-object v10, v0

    .line 270
    new-instance v0, Lnnh;

    .line 271
    .line 272
    invoke-direct/range {v0 .. v8}, Lnnh;-><init>(Lnnn;FLcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;FFFFLnog;)V

    .line 273
    .line 274
    .line 275
    move-object v6, v8

    .line 276
    move-object v8, v3

    .line 277
    move v3, v5

    .line 278
    invoke-virtual {v13, v0}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 279
    .line 280
    .line 281
    new-instance v0, Lnnl;

    .line 282
    .line 283
    invoke-direct {v0, v1, v6, v8}, Lnnl;-><init>(Lnnn;Lnog;Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;)V

    .line 284
    .line 285
    .line 286
    invoke-virtual {v13, v0}, Landroid/animation/ValueAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 287
    .line 288
    .line 289
    new-instance v0, Lcco;

    .line 290
    .line 291
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 292
    .line 293
    .line 294
    const v2, 0x7f04083e

    .line 295
    .line 296
    .line 297
    invoke-static {v10, v2, v0}, Lvzc;->c(Landroid/content/Context;ILandroid/animation/TimeInterpolator;)Landroid/animation/TimeInterpolator;

    .line 298
    .line 299
    .line 300
    move-result-object v0

    .line 301
    invoke-virtual {v13, v0}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 302
    .line 303
    .line 304
    const/4 v0, 0x2

    .line 305
    new-array v2, v0, [F

    .line 306
    .line 307
    fill-array-data v2, :array_1

    .line 308
    .line 309
    .line 310
    invoke-static {v2}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 311
    .line 312
    .line 313
    move-result-object v14

    .line 314
    invoke-virtual {v10}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 315
    .line 316
    .line 317
    move-result-object v0

    .line 318
    const v2, 0x7f0c0017

    .line 319
    .line 320
    .line 321
    invoke-virtual {v0, v2}, Landroid/content/res/Resources;->getInteger(I)I

    .line 322
    .line 323
    .line 324
    move-result v0

    .line 325
    int-to-long v4, v0

    .line 326
    invoke-virtual {v14, v4, v5}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 327
    .line 328
    .line 329
    int-to-float v5, v12

    .line 330
    new-instance v0, Lnni;

    .line 331
    .line 332
    move v2, v7

    .line 333
    move-object v7, v6

    .line 334
    move v6, v2

    .line 335
    move v4, v3

    .line 336
    move-object v3, v9

    .line 337
    move v2, v11

    .line 338
    invoke-direct/range {v0 .. v7}, Lnni;-><init>(Lnnn;FLcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;FFFLnog;)V

    .line 339
    .line 340
    .line 341
    move-object v3, v7

    .line 342
    move v7, v6

    .line 343
    move-object v6, v3

    .line 344
    move v3, v4

    .line 345
    invoke-virtual {v14, v0}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 346
    .line 347
    .line 348
    new-instance v0, Lnnm;

    .line 349
    .line 350
    move-object/from16 v1, p0

    .line 351
    .line 352
    move v5, v2

    .line 353
    move v4, v7

    .line 354
    move-object/from16 v2, p4

    .line 355
    .line 356
    invoke-direct/range {v0 .. v6}, Lnnm;-><init>(Lnnn;Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;FFFLnog;)V

    .line 357
    .line 358
    .line 359
    move-object v9, v2

    .line 360
    invoke-virtual {v14, v0}, Landroid/animation/ValueAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 361
    .line 362
    .line 363
    new-instance v0, Lcco;

    .line 364
    .line 365
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 366
    .line 367
    .line 368
    const v2, 0x7f04083f

    .line 369
    .line 370
    .line 371
    invoke-static {v10, v2, v0}, Lvzc;->c(Landroid/content/Context;ILandroid/animation/TimeInterpolator;)Landroid/animation/TimeInterpolator;

    .line 372
    .line 373
    .line 374
    move-result-object v0

    .line 375
    invoke-virtual {v14, v0}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 376
    .line 377
    .line 378
    new-instance v5, Landroid/animation/AnimatorSet;

    .line 379
    .line 380
    invoke-direct {v5}, Landroid/animation/AnimatorSet;-><init>()V

    .line 381
    .line 382
    .line 383
    const/4 v0, 0x2

    .line 384
    new-array v0, v0, [Landroid/animation/Animator;

    .line 385
    .line 386
    aput-object v13, v0, v16

    .line 387
    .line 388
    aput-object v14, v0, v17

    .line 389
    .line 390
    invoke-virtual {v5, v0}, Landroid/animation/AnimatorSet;->playSequentially([Landroid/animation/Animator;)V

    .line 391
    .line 392
    .line 393
    new-instance v0, Lnnk;

    .line 394
    .line 395
    move-object/from16 v2, p7

    .line 396
    .line 397
    invoke-direct {v0, v1, v8, v9, v2}, Lnnk;-><init>(Lnnn;Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;Ljava/lang/Runnable;)V

    .line 398
    .line 399
    .line 400
    invoke-virtual {v5, v0}, Landroid/animation/AnimatorSet;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 401
    .line 402
    .line 403
    goto :goto_6

    .line 404
    :cond_e
    move-object/from16 v2, p7

    .line 405
    .line 406
    :goto_6
    iput-object v5, v1, Lnnn;->d:Landroid/animation/Animator;

    .line 407
    .line 408
    if-eqz v5, :cond_f

    .line 409
    .line 410
    invoke-virtual {v5}, Landroid/animation/Animator;->start()V

    .line 411
    .line 412
    .line 413
    goto :goto_7

    .line 414
    :cond_f
    invoke-interface {v2}, Ljava/lang/Runnable;->run()V

    .line 415
    .line 416
    .line 417
    :goto_7
    return-void

    .line 418
    nop

    :array_0
    .array-data 4
        0x3f800000    # 1.0f
        0x0
    .end array-data

    :array_1
    .array-data 4
        0x0
        0x3f800000    # 1.0f
    .end array-data
.end method
