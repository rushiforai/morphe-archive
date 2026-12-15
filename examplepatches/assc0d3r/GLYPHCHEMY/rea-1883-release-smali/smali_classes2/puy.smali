.class final Lpuy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnTouchListener;


# instance fields
.field public a:I

.field public b:I

.field final synthetic c:Lpva;

.field private d:F

.field private e:F

.field private final f:Landroid/graphics/Rect;

.field private g:I

.field private h:I

.field private i:I

.field private j:I

.field private k:F

.field private l:F

.field private m:F

.field private n:Z


# direct methods
.method public constructor <init>(Lpva;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpuy;->c:Lpva;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance p1, Landroid/graphics/Rect;

    .line 10
    .line 11
    invoke-direct {p1}, Landroid/graphics/Rect;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Lpuy;->f:Landroid/graphics/Rect;

    .line 15
    .line 16
    const/4 p1, 0x0

    .line 17
    iput p1, p0, Lpuy;->j:I

    .line 18
    .line 19
    iput-boolean p1, p0, Lpuy;->n:Z

    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method public final onTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-virtual/range {p2 .. p2}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-virtual/range {p2 .. p2}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    move-object/from16 v3, p2

    .line 12
    .line 13
    invoke-virtual {v3, v2}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    const/4 v5, 0x0

    .line 18
    const/4 v6, 0x1

    .line 19
    if-eqz v1, :cond_20

    .line 20
    .line 21
    const/4 v7, 0x0

    .line 22
    if-eq v1, v6, :cond_1d

    .line 23
    .line 24
    const/4 v8, 0x2

    .line 25
    if-eq v1, v8, :cond_0

    .line 26
    .line 27
    const/4 v8, 0x5

    .line 28
    if-eq v1, v8, :cond_20

    .line 29
    .line 30
    const/4 v3, 0x6

    .line 31
    if-eq v1, v3, :cond_1d

    .line 32
    .line 33
    goto/16 :goto_d

    .line 34
    .line 35
    :cond_0
    iget-object v1, v0, Lpuy;->c:Lpva;

    .line 36
    .line 37
    iget v8, v1, Lpva;->Z:I

    .line 38
    .line 39
    if-ne v2, v8, :cond_1c

    .line 40
    .line 41
    invoke-virtual {v3}, Landroid/view/MotionEvent;->getRawX()F

    .line 42
    .line 43
    .line 44
    move-result v2

    .line 45
    invoke-virtual {v3}, Landroid/view/MotionEvent;->getRawY()F

    .line 46
    .line 47
    .line 48
    move-result v3

    .line 49
    iget v8, v0, Lpuy;->d:F

    .line 50
    .line 51
    sub-float v8, v2, v8

    .line 52
    .line 53
    iget v9, v0, Lpuy;->e:F

    .line 54
    .line 55
    sub-float v9, v3, v9

    .line 56
    .line 57
    iget-object v10, v1, Lpva;->v:Landroid/graphics/Rect;

    .line 58
    .line 59
    iget v11, v10, Landroid/graphics/Rect;->top:I

    .line 60
    .line 61
    iget v12, v0, Lpuy;->j:I

    .line 62
    .line 63
    sub-int/2addr v11, v12

    .line 64
    invoke-virtual {v1}, Lpta;->x()I

    .line 65
    .line 66
    .line 67
    move-result v12

    .line 68
    iget v13, v0, Lpuy;->j:I

    .line 69
    .line 70
    sub-int/2addr v12, v13

    .line 71
    int-to-float v11, v11

    .line 72
    int-to-float v12, v12

    .line 73
    invoke-static {v9, v11, v12}, Lslw;->a(FFF)F

    .line 74
    .line 75
    .line 76
    move-result v9

    .line 77
    iput-boolean v7, v0, Lpuy;->n:Z

    .line 78
    .line 79
    cmpl-float v2, v2, v5

    .line 80
    .line 81
    if-ltz v2, :cond_3

    .line 82
    .line 83
    iget v2, v0, Lpuy;->i:I

    .line 84
    .line 85
    int-to-float v11, v2

    .line 86
    iput v11, v0, Lpuy;->m:F

    .line 87
    .line 88
    iget v12, v0, Lpuy;->g:I

    .line 89
    .line 90
    int-to-float v13, v12

    .line 91
    iput v13, v0, Lpuy;->k:F

    .line 92
    .line 93
    iget v14, v0, Lpuy;->a:I

    .line 94
    .line 95
    const/high16 v15, 0x40000000    # 2.0f

    .line 96
    .line 97
    if-ne v14, v6, :cond_1

    .line 98
    .line 99
    sub-float v8, v11, v8

    .line 100
    .line 101
    iput v8, v0, Lpuy;->m:F

    .line 102
    .line 103
    iget v14, v1, Lpva;->d:I

    .line 104
    .line 105
    add-float/2addr v8, v8

    .line 106
    sub-float/2addr v13, v8

    .line 107
    int-to-float v8, v14

    .line 108
    cmpg-float v8, v13, v8

    .line 109
    .line 110
    if-gez v8, :cond_3

    .line 111
    .line 112
    shl-int/2addr v2, v6

    .line 113
    sub-int/2addr v12, v2

    .line 114
    sub-int/2addr v12, v14

    .line 115
    neg-int v2, v12

    .line 116
    int-to-float v2, v2

    .line 117
    div-float/2addr v2, v15

    .line 118
    sub-float/2addr v11, v2

    .line 119
    iput v11, v0, Lpuy;->m:F

    .line 120
    .line 121
    iput-boolean v6, v0, Lpuy;->n:Z

    .line 122
    .line 123
    goto :goto_0

    .line 124
    :cond_1
    if-nez v14, :cond_3

    .line 125
    .line 126
    add-float/2addr v8, v8

    .line 127
    add-float/2addr v13, v8

    .line 128
    iput v13, v0, Lpuy;->k:F

    .line 129
    .line 130
    invoke-virtual {v10}, Landroid/graphics/Rect;->width()I

    .line 131
    .line 132
    .line 133
    move-result v2

    .line 134
    int-to-float v2, v2

    .line 135
    cmpl-float v2, v13, v2

    .line 136
    .line 137
    if-lez v2, :cond_2

    .line 138
    .line 139
    invoke-virtual {v10}, Landroid/graphics/Rect;->width()I

    .line 140
    .line 141
    .line 142
    move-result v2

    .line 143
    int-to-float v2, v2

    .line 144
    iput v2, v0, Lpuy;->k:F

    .line 145
    .line 146
    :cond_2
    iget v2, v0, Lpuy;->k:F

    .line 147
    .line 148
    iget v8, v0, Lpuy;->g:I

    .line 149
    .line 150
    int-to-float v8, v8

    .line 151
    sub-float/2addr v2, v8

    .line 152
    div-float/2addr v2, v15

    .line 153
    float-to-double v11, v2

    .line 154
    invoke-static {v11, v12}, Ljava/lang/Math;->floor(D)D

    .line 155
    .line 156
    .line 157
    move-result-wide v11

    .line 158
    double-to-float v2, v11

    .line 159
    iget v8, v0, Lpuy;->i:I

    .line 160
    .line 161
    int-to-float v8, v8

    .line 162
    add-float/2addr v8, v2

    .line 163
    iput v8, v0, Lpuy;->m:F

    .line 164
    .line 165
    :cond_3
    :goto_0
    iget v2, v0, Lpuy;->m:F

    .line 166
    .line 167
    iget v8, v1, Lpva;->r:I

    .line 168
    .line 169
    iget v11, v1, Lpva;->q:I

    .line 170
    .line 171
    int-to-float v12, v8

    .line 172
    int-to-float v13, v11

    .line 173
    invoke-static {v2, v12, v13}, Lslw;->a(FFF)F

    .line 174
    .line 175
    .line 176
    move-result v2

    .line 177
    iput v2, v0, Lpuy;->m:F

    .line 178
    .line 179
    iget v12, v0, Lpuy;->a:I

    .line 180
    .line 181
    if-nez v12, :cond_4

    .line 182
    .line 183
    iget v12, v0, Lpuy;->g:I

    .line 184
    .line 185
    iget v13, v0, Lpuy;->i:I

    .line 186
    .line 187
    shl-int/2addr v13, v6

    .line 188
    sub-int/2addr v12, v13

    .line 189
    add-float/2addr v2, v2

    .line 190
    int-to-float v12, v12

    .line 191
    add-float/2addr v12, v2

    .line 192
    iput v12, v0, Lpuy;->k:F

    .line 193
    .line 194
    :cond_4
    cmpl-float v2, v3, v5

    .line 195
    .line 196
    if-ltz v2, :cond_6

    .line 197
    .line 198
    iget v2, v0, Lpuy;->h:I

    .line 199
    .line 200
    int-to-float v2, v2

    .line 201
    iput v2, v0, Lpuy;->l:F

    .line 202
    .line 203
    iget v3, v0, Lpuy;->b:I

    .line 204
    .line 205
    if-nez v3, :cond_5

    .line 206
    .line 207
    sub-float/2addr v2, v9

    .line 208
    iput v2, v0, Lpuy;->l:F

    .line 209
    .line 210
    goto :goto_1

    .line 211
    :cond_5
    if-ne v3, v6, :cond_6

    .line 212
    .line 213
    add-float/2addr v2, v9

    .line 214
    iput v2, v0, Lpuy;->l:F

    .line 215
    .line 216
    :cond_6
    :goto_1
    iget v2, v0, Lpuy;->l:F

    .line 217
    .line 218
    iget v3, v1, Lpva;->t:I

    .line 219
    .line 220
    iget v9, v1, Lpva;->s:I

    .line 221
    .line 222
    int-to-float v12, v3

    .line 223
    int-to-float v13, v9

    .line 224
    invoke-static {v2, v12, v13}, Lslw;->a(FFF)F

    .line 225
    .line 226
    .line 227
    move-result v2

    .line 228
    iput v2, v0, Lpuy;->l:F

    .line 229
    .line 230
    iget v12, v0, Lpuy;->m:F

    .line 231
    .line 232
    iget v13, v0, Lpuy;->b:I

    .line 233
    .line 234
    if-nez v13, :cond_7

    .line 235
    .line 236
    iget v13, v0, Lpuy;->h:I

    .line 237
    .line 238
    int-to-float v13, v13

    .line 239
    sub-float/2addr v13, v2

    .line 240
    invoke-static {v13}, Ljava/lang/Math;->round(F)I

    .line 241
    .line 242
    .line 243
    move-result v13

    .line 244
    goto :goto_2

    .line 245
    :cond_7
    if-ne v13, v6, :cond_8

    .line 246
    .line 247
    iget v13, v0, Lpuy;->h:I

    .line 248
    .line 249
    int-to-float v13, v13

    .line 250
    sub-float v13, v2, v13

    .line 251
    .line 252
    invoke-static {v13}, Ljava/lang/Math;->round(F)I

    .line 253
    .line 254
    .line 255
    move-result v13

    .line 256
    :goto_2
    int-to-float v13, v13

    .line 257
    goto :goto_3

    .line 258
    :cond_8
    move v13, v5

    .line 259
    :goto_3
    iget v14, v0, Lpuy;->a:I

    .line 260
    .line 261
    if-ne v14, v6, :cond_9

    .line 262
    .line 263
    iget v14, v0, Lpuy;->i:I

    .line 264
    .line 265
    int-to-float v14, v14

    .line 266
    sub-float/2addr v14, v12

    .line 267
    invoke-static {v14}, Ljava/lang/Math;->round(F)I

    .line 268
    .line 269
    .line 270
    move-result v14

    .line 271
    goto :goto_4

    .line 272
    :cond_9
    if-nez v14, :cond_a

    .line 273
    .line 274
    iget v14, v0, Lpuy;->i:I

    .line 275
    .line 276
    int-to-float v14, v14

    .line 277
    sub-float v14, v12, v14

    .line 278
    .line 279
    invoke-static {v14}, Ljava/lang/Math;->round(F)I

    .line 280
    .line 281
    .line 282
    move-result v14

    .line 283
    :goto_4
    int-to-float v14, v14

    .line 284
    goto :goto_5

    .line 285
    :cond_a
    move v14, v5

    .line 286
    :goto_5
    iget-object v15, v0, Lpuy;->f:Landroid/graphics/Rect;

    .line 287
    .line 288
    iget v7, v15, Landroid/graphics/Rect;->left:I

    .line 289
    .line 290
    iget v15, v15, Landroid/graphics/Rect;->top:I

    .line 291
    .line 292
    iget v6, v0, Lpuy;->a:I

    .line 293
    .line 294
    if-nez v6, :cond_b

    .line 295
    .line 296
    int-to-float v6, v7

    .line 297
    sub-float/2addr v6, v14

    .line 298
    invoke-static {v6}, Ljava/lang/Math;->round(F)I

    .line 299
    .line 300
    .line 301
    move-result v6

    .line 302
    iget v7, v10, Landroid/graphics/Rect;->left:I

    .line 303
    .line 304
    invoke-static {v7, v6}, Ljava/lang/Math;->max(II)I

    .line 305
    .line 306
    .line 307
    move-result v7

    .line 308
    :cond_b
    iget v6, v0, Lpuy;->b:I

    .line 309
    .line 310
    if-nez v6, :cond_c

    .line 311
    .line 312
    int-to-float v6, v15

    .line 313
    add-float/2addr v6, v13

    .line 314
    invoke-static {v6}, Ljava/lang/Math;->round(F)I

    .line 315
    .line 316
    .line 317
    move-result v15

    .line 318
    :cond_c
    iget v6, v0, Lpuy;->b:I

    .line 319
    .line 320
    if-nez v6, :cond_d

    .line 321
    .line 322
    iget-object v6, v1, Lpva;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 323
    .line 324
    if-eqz v6, :cond_d

    .line 325
    .line 326
    iget v13, v1, Lpva;->L:I

    .line 327
    .line 328
    int-to-float v13, v13

    .line 329
    iget v4, v0, Lpuy;->h:I

    .line 330
    .line 331
    int-to-float v4, v4

    .line 332
    sub-float v4, v2, v4

    .line 333
    .line 334
    invoke-static {v4, v5}, Ljava/lang/Math;->max(FF)F

    .line 335
    .line 336
    .line 337
    move-result v4

    .line 338
    sub-float/2addr v13, v4

    .line 339
    invoke-static {v13}, Ljava/lang/Math;->round(F)I

    .line 340
    .line 341
    .line 342
    move-result v4

    .line 343
    int-to-float v4, v4

    .line 344
    invoke-virtual {v6, v4}, Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;->setY(F)V

    .line 345
    .line 346
    .line 347
    :cond_d
    iget-object v4, v1, Lpva;->M:Landroid/view/View;

    .line 348
    .line 349
    if-eqz v4, :cond_10

    .line 350
    .line 351
    invoke-virtual {v1, v7}, Lpta;->y(I)I

    .line 352
    .line 353
    .line 354
    move-result v5

    .line 355
    int-to-float v5, v5

    .line 356
    invoke-virtual {v4, v5}, Landroid/view/View;->setX(F)V

    .line 357
    .line 358
    .line 359
    iget-object v4, v1, Lpva;->M:Landroid/view/View;

    .line 360
    .line 361
    invoke-virtual {v1, v15}, Lpta;->z(I)I

    .line 362
    .line 363
    .line 364
    move-result v5

    .line 365
    int-to-float v5, v5

    .line 366
    invoke-virtual {v4, v5}, Landroid/view/View;->setY(F)V

    .line 367
    .line 368
    .line 369
    iget-object v4, v1, Lpva;->M:Landroid/view/View;

    .line 370
    .line 371
    invoke-virtual {v4}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 372
    .line 373
    .line 374
    move-result-object v4

    .line 375
    if-nez v4, :cond_e

    .line 376
    .line 377
    sget-object v4, Lpva;->a:Lxhg;

    .line 378
    .line 379
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 380
    .line 381
    .line 382
    move-result-object v4

    .line 383
    check-cast v4, Lxhd;

    .line 384
    .line 385
    const/16 v5, 0x19f

    .line 386
    .line 387
    const-string v6, "SplitKeyboardEditingViewHelper.java"

    .line 388
    .line 389
    const-string v13, "com/google/android/libraries/inputmethod/keyboardmode/SplitKeyboardEditingViewHelper$KeyboardEditingViewExpandListener"

    .line 390
    .line 391
    move/from16 p2, v2

    .line 392
    .line 393
    const-string v2, "setNewSizeToKeyboardEditingView"

    .line 394
    .line 395
    invoke-interface {v4, v13, v2, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 396
    .line 397
    .line 398
    move-result-object v2

    .line 399
    check-cast v2, Lxhd;

    .line 400
    .line 401
    const-string v4, "Cannot retrieve layout parameters from keyboardEditingView"

    .line 402
    .line 403
    invoke-interface {v2, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 404
    .line 405
    .line 406
    new-instance v4, Landroid/widget/FrameLayout$LayoutParams;

    .line 407
    .line 408
    iget v2, v0, Lpuy;->g:I

    .line 409
    .line 410
    iget v5, v0, Lpuy;->h:I

    .line 411
    .line 412
    invoke-direct {v4, v2, v5}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V

    .line 413
    .line 414
    .line 415
    goto :goto_6

    .line 416
    :cond_e
    move/from16 p2, v2

    .line 417
    .line 418
    :goto_6
    iget v2, v0, Lpuy;->a:I

    .line 419
    .line 420
    if-nez v2, :cond_f

    .line 421
    .line 422
    iget v2, v0, Lpuy;->g:I

    .line 423
    .line 424
    int-to-float v2, v2

    .line 425
    add-float/2addr v14, v14

    .line 426
    add-float/2addr v2, v14

    .line 427
    invoke-static {v2}, Ljava/lang/Math;->round(F)I

    .line 428
    .line 429
    .line 430
    move-result v2

    .line 431
    iput v2, v4, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 432
    .line 433
    :cond_f
    invoke-static/range {p2 .. p2}, Ljava/lang/Math;->round(F)I

    .line 434
    .line 435
    .line 436
    move-result v2

    .line 437
    iput v2, v4, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 438
    .line 439
    iget-object v2, v1, Lpva;->M:Landroid/view/View;

    .line 440
    .line 441
    invoke-virtual {v2, v4}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 442
    .line 443
    .line 444
    goto :goto_7

    .line 445
    :cond_10
    move/from16 p2, v2

    .line 446
    .line 447
    :goto_7
    iget-object v2, v1, Lpva;->c:Landroid/view/View;

    .line 448
    .line 449
    if-eqz v2, :cond_26

    .line 450
    .line 451
    iget-object v4, v1, Lpva;->b:Landroid/view/View;

    .line 452
    .line 453
    if-eqz v4, :cond_26

    .line 454
    .line 455
    invoke-virtual {v2}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 456
    .line 457
    .line 458
    move-result-object v2

    .line 459
    if-nez v2, :cond_11

    .line 460
    .line 461
    new-instance v2, Landroid/view/ViewGroup$LayoutParams;

    .line 462
    .line 463
    iget v4, v0, Lpuy;->i:I

    .line 464
    .line 465
    iget v5, v0, Lpuy;->h:I

    .line 466
    .line 467
    invoke-direct {v2, v4, v5}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V

    .line 468
    .line 469
    .line 470
    :cond_11
    invoke-static {v12}, Ljava/lang/Math;->round(F)I

    .line 471
    .line 472
    .line 473
    move-result v4

    .line 474
    iput v4, v2, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 475
    .line 476
    iget-object v4, v1, Lpva;->c:Landroid/view/View;

    .line 477
    .line 478
    invoke-virtual {v4, v2}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 479
    .line 480
    .line 481
    iget-object v2, v1, Lpva;->b:Landroid/view/View;

    .line 482
    .line 483
    invoke-virtual {v2}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 484
    .line 485
    .line 486
    move-result-object v2

    .line 487
    if-nez v2, :cond_12

    .line 488
    .line 489
    new-instance v2, Landroid/view/ViewGroup$LayoutParams;

    .line 490
    .line 491
    iget v4, v0, Lpuy;->i:I

    .line 492
    .line 493
    iget v5, v0, Lpuy;->h:I

    .line 494
    .line 495
    invoke-direct {v2, v4, v5}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V

    .line 496
    .line 497
    .line 498
    :cond_12
    invoke-static {v12}, Ljava/lang/Math;->round(F)I

    .line 499
    .line 500
    .line 501
    move-result v4

    .line 502
    iput v4, v2, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 503
    .line 504
    iget-object v4, v1, Lpva;->b:Landroid/view/View;

    .line 505
    .line 506
    invoke-virtual {v4, v2}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 507
    .line 508
    .line 509
    invoke-static {v12}, Ljava/lang/Math;->round(F)I

    .line 510
    .line 511
    .line 512
    move-result v2

    .line 513
    invoke-static/range {p2 .. p2}, Ljava/lang/Math;->round(F)I

    .line 514
    .line 515
    .line 516
    move-result v4

    .line 517
    if-le v2, v8, :cond_13

    .line 518
    .line 519
    if-ge v2, v11, :cond_13

    .line 520
    .line 521
    const/4 v5, 0x1

    .line 522
    goto :goto_8

    .line 523
    :cond_13
    const/4 v5, 0x0

    .line 524
    :goto_8
    if-le v4, v3, :cond_14

    .line 525
    .line 526
    if-ge v4, v9, :cond_14

    .line 527
    .line 528
    const/4 v3, 0x1

    .line 529
    goto :goto_9

    .line 530
    :cond_14
    const/4 v3, 0x0

    .line 531
    :goto_9
    if-nez v5, :cond_15

    .line 532
    .line 533
    if-nez v3, :cond_15

    .line 534
    .line 535
    const/4 v4, 0x0

    .line 536
    goto :goto_a

    .line 537
    :cond_15
    const/4 v4, 0x1

    .line 538
    :goto_a
    iget v6, v0, Lpuy;->a:I

    .line 539
    .line 540
    const/4 v8, -0x1

    .line 541
    if-ne v6, v8, :cond_16

    .line 542
    .line 543
    move v5, v3

    .line 544
    goto :goto_b

    .line 545
    :cond_16
    iget v3, v0, Lpuy;->b:I

    .line 546
    .line 547
    if-eq v3, v8, :cond_17

    .line 548
    .line 549
    move v5, v4

    .line 550
    :cond_17
    :goto_b
    invoke-virtual {v1, v5}, Lpta;->q(Z)V

    .line 551
    .line 552
    .line 553
    iget-boolean v3, v0, Lpuy;->n:Z

    .line 554
    .line 555
    if-eqz v3, :cond_18

    .line 556
    .line 557
    iget v3, v0, Lpuy;->a:I

    .line 558
    .line 559
    const/4 v4, 0x1

    .line 560
    if-ne v3, v4, :cond_18

    .line 561
    .line 562
    iget-object v3, v1, Lpva;->N:Landroid/view/View;

    .line 563
    .line 564
    const/4 v4, 0x0

    .line 565
    invoke-static {v3, v4}, Lpta;->G(Landroid/view/View;Z)V

    .line 566
    .line 567
    .line 568
    goto :goto_c

    .line 569
    :cond_18
    const/4 v4, 0x0

    .line 570
    :goto_c
    add-int/2addr v7, v2

    .line 571
    iget v2, v10, Landroid/graphics/Rect;->right:I

    .line 572
    .line 573
    if-lt v7, v2, :cond_19

    .line 574
    .line 575
    iget v2, v0, Lpuy;->a:I

    .line 576
    .line 577
    if-nez v2, :cond_19

    .line 578
    .line 579
    iget-object v2, v1, Lpva;->P:Landroid/view/View;

    .line 580
    .line 581
    invoke-static {v2, v4}, Lpta;->G(Landroid/view/View;Z)V

    .line 582
    .line 583
    .line 584
    :cond_19
    iget v2, v10, Landroid/graphics/Rect;->top:I

    .line 585
    .line 586
    if-gt v15, v2, :cond_1a

    .line 587
    .line 588
    iget v2, v0, Lpuy;->b:I

    .line 589
    .line 590
    if-nez v2, :cond_1a

    .line 591
    .line 592
    iget-object v2, v1, Lpva;->O:Landroid/view/View;

    .line 593
    .line 594
    invoke-static {v2, v4}, Lpta;->G(Landroid/view/View;Z)V

    .line 595
    .line 596
    .line 597
    :cond_1a
    iget v2, v0, Lpuy;->l:F

    .line 598
    .line 599
    int-to-float v3, v15

    .line 600
    add-float/2addr v3, v2

    .line 601
    iget v2, v10, Landroid/graphics/Rect;->bottom:I

    .line 602
    .line 603
    int-to-float v2, v2

    .line 604
    cmpl-float v2, v3, v2

    .line 605
    .line 606
    if-ltz v2, :cond_26

    .line 607
    .line 608
    iget v0, v0, Lpuy;->b:I

    .line 609
    .line 610
    const/4 v4, 0x1

    .line 611
    if-ne v0, v4, :cond_1b

    .line 612
    .line 613
    iget-object v0, v1, Lpva;->Q:Landroid/view/View;

    .line 614
    .line 615
    const/4 v4, 0x0

    .line 616
    invoke-static {v0, v4}, Lpta;->G(Landroid/view/View;Z)V

    .line 617
    .line 618
    .line 619
    goto/16 :goto_11

    .line 620
    .line 621
    :cond_1b
    move/from16 v16, v4

    .line 622
    .line 623
    return v16

    .line 624
    :cond_1c
    :goto_d
    move/from16 v16, v6

    .line 625
    .line 626
    return v16

    .line 627
    :cond_1d
    move v4, v7

    .line 628
    iget-object v5, v0, Lpuy;->c:Lpva;

    .line 629
    .line 630
    iget v1, v5, Lpva;->Z:I

    .line 631
    .line 632
    if-ne v2, v1, :cond_26

    .line 633
    .line 634
    iget v1, v0, Lpuy;->a:I

    .line 635
    .line 636
    if-nez v1, :cond_1e

    .line 637
    .line 638
    iget v1, v0, Lpuy;->i:I

    .line 639
    .line 640
    int-to-float v1, v1

    .line 641
    iget v2, v0, Lpuy;->m:F

    .line 642
    .line 643
    sub-float/2addr v1, v2

    .line 644
    invoke-static {v1}, Ljava/lang/Math;->round(F)I

    .line 645
    .line 646
    .line 647
    move-result v1

    .line 648
    move v9, v1

    .line 649
    goto :goto_e

    .line 650
    :cond_1e
    move v9, v4

    .line 651
    :goto_e
    iget v1, v0, Lpuy;->b:I

    .line 652
    .line 653
    const/4 v8, -0x1

    .line 654
    if-ne v1, v8, :cond_1f

    .line 655
    .line 656
    move v10, v4

    .line 657
    goto :goto_f

    .line 658
    :cond_1f
    iget v1, v0, Lpuy;->l:F

    .line 659
    .line 660
    iget v2, v0, Lpuy;->h:I

    .line 661
    .line 662
    int-to-float v2, v2

    .line 663
    sub-float/2addr v1, v2

    .line 664
    invoke-static {v1}, Ljava/lang/Math;->round(F)I

    .line 665
    .line 666
    .line 667
    move-result v1

    .line 668
    iget v2, v0, Lpuy;->b:I

    .line 669
    .line 670
    mul-int v7, v1, v2

    .line 671
    .line 672
    move v10, v7

    .line 673
    :goto_f
    iget-object v1, v5, Lpva;->D:Lptd;

    .line 674
    .line 675
    iget v2, v0, Lpuy;->m:F

    .line 676
    .line 677
    add-float/2addr v2, v2

    .line 678
    invoke-static {v2}, Ljava/lang/Math;->round(F)I

    .line 679
    .line 680
    .line 681
    move-result v2

    .line 682
    invoke-interface {v1, v2}, Lptd;->iC(I)V

    .line 683
    .line 684
    .line 685
    iget v1, v0, Lpuy;->k:F

    .line 686
    .line 687
    float-to-int v6, v1

    .line 688
    iget v0, v0, Lpuy;->l:F

    .line 689
    .line 690
    float-to-int v7, v0

    .line 691
    const/4 v8, -0x1

    .line 692
    const/4 v11, 0x0

    .line 693
    invoke-virtual/range {v5 .. v11}, Lpta;->B(IIIIIZ)V

    .line 694
    .line 695
    .line 696
    const/4 v4, 0x1

    .line 697
    invoke-virtual {v5, v4}, Lpta;->q(Z)V

    .line 698
    .line 699
    .line 700
    const/4 v8, -0x1

    .line 701
    iput v8, v5, Lpva;->Z:I

    .line 702
    .line 703
    goto/16 :goto_11

    .line 704
    .line 705
    :cond_20
    const/4 v8, -0x1

    .line 706
    iget-object v1, v0, Lpuy;->c:Lpva;

    .line 707
    .line 708
    iget v4, v1, Lpva;->Z:I

    .line 709
    .line 710
    if-ne v4, v8, :cond_26

    .line 711
    .line 712
    iget-object v4, v1, Lpva;->M:Landroid/view/View;

    .line 713
    .line 714
    if-eqz v4, :cond_26

    .line 715
    .line 716
    iput v2, v1, Lpva;->Z:I

    .line 717
    .line 718
    invoke-virtual {v3}, Landroid/view/MotionEvent;->getRawX()F

    .line 719
    .line 720
    .line 721
    move-result v2

    .line 722
    invoke-virtual {v3}, Landroid/view/MotionEvent;->getRawY()F

    .line 723
    .line 724
    .line 725
    move-result v3

    .line 726
    iput v2, v0, Lpuy;->d:F

    .line 727
    .line 728
    iput v3, v0, Lpuy;->e:F

    .line 729
    .line 730
    iget-object v2, v1, Lpva;->M:Landroid/view/View;

    .line 731
    .line 732
    if-eqz v2, :cond_26

    .line 733
    .line 734
    iget-object v3, v1, Lpva;->c:Landroid/view/View;

    .line 735
    .line 736
    if-eqz v3, :cond_26

    .line 737
    .line 738
    iget-object v3, v0, Lpuy;->f:Landroid/graphics/Rect;

    .line 739
    .line 740
    invoke-static {v2, v3}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 741
    .line 742
    .line 743
    iget-object v2, v1, Lpva;->M:Landroid/view/View;

    .line 744
    .line 745
    if-eqz v2, :cond_21

    .line 746
    .line 747
    invoke-virtual {v2}, Landroid/view/View;->getWidth()I

    .line 748
    .line 749
    .line 750
    move-result v2

    .line 751
    iput v2, v0, Lpuy;->g:I

    .line 752
    .line 753
    iget-object v2, v1, Lpva;->M:Landroid/view/View;

    .line 754
    .line 755
    invoke-virtual {v2}, Landroid/view/View;->getHeight()I

    .line 756
    .line 757
    .line 758
    move-result v2

    .line 759
    iput v2, v0, Lpuy;->h:I

    .line 760
    .line 761
    iget v4, v0, Lpuy;->g:I

    .line 762
    .line 763
    int-to-float v4, v4

    .line 764
    iput v4, v0, Lpuy;->k:F

    .line 765
    .line 766
    int-to-float v2, v2

    .line 767
    iput v2, v0, Lpuy;->l:F

    .line 768
    .line 769
    :cond_21
    iget-object v2, v1, Lpva;->c:Landroid/view/View;

    .line 770
    .line 771
    if-eqz v2, :cond_22

    .line 772
    .line 773
    invoke-virtual {v2}, Landroid/view/View;->getWidth()I

    .line 774
    .line 775
    .line 776
    move-result v2

    .line 777
    iput v2, v0, Lpuy;->i:I

    .line 778
    .line 779
    int-to-float v2, v2

    .line 780
    iput v2, v0, Lpuy;->m:F

    .line 781
    .line 782
    :cond_22
    iget v2, v0, Lpuy;->a:I

    .line 783
    .line 784
    const/4 v4, 0x1

    .line 785
    if-ne v2, v4, :cond_23

    .line 786
    .line 787
    iget-object v2, v1, Lpva;->M:Landroid/view/View;

    .line 788
    .line 789
    iget v4, v0, Lpuy;->g:I

    .line 790
    .line 791
    int-to-float v4, v4

    .line 792
    invoke-virtual {v2, v4}, Landroid/view/View;->setPivotX(F)V

    .line 793
    .line 794
    .line 795
    iget-object v2, v1, Lpva;->c:Landroid/view/View;

    .line 796
    .line 797
    iget v4, v0, Lpuy;->g:I

    .line 798
    .line 799
    int-to-float v4, v4

    .line 800
    invoke-virtual {v2, v4}, Landroid/view/View;->setPivotX(F)V

    .line 801
    .line 802
    .line 803
    goto :goto_10

    .line 804
    :cond_23
    if-nez v2, :cond_24

    .line 805
    .line 806
    iget-object v2, v1, Lpva;->M:Landroid/view/View;

    .line 807
    .line 808
    invoke-virtual {v2, v5}, Landroid/view/View;->setPivotX(F)V

    .line 809
    .line 810
    .line 811
    iget-object v2, v1, Lpva;->c:Landroid/view/View;

    .line 812
    .line 813
    iget v4, v0, Lpuy;->g:I

    .line 814
    .line 815
    iget v6, v0, Lpuy;->i:I

    .line 816
    .line 817
    sub-int/2addr v4, v6

    .line 818
    int-to-float v4, v4

    .line 819
    invoke-virtual {v2, v4}, Landroid/view/View;->setPivotX(F)V

    .line 820
    .line 821
    .line 822
    :cond_24
    :goto_10
    iget-object v1, v1, Lpva;->M:Landroid/view/View;

    .line 823
    .line 824
    if-eqz v1, :cond_26

    .line 825
    .line 826
    iget v2, v0, Lpuy;->b:I

    .line 827
    .line 828
    const/4 v4, 0x1

    .line 829
    if-ne v2, v4, :cond_25

    .line 830
    .line 831
    invoke-virtual {v1, v5}, Landroid/view/View;->setPivotY(F)V

    .line 832
    .line 833
    .line 834
    iget v1, v3, Landroid/graphics/Rect;->bottom:I

    .line 835
    .line 836
    iput v1, v0, Lpuy;->j:I

    .line 837
    .line 838
    goto :goto_11

    .line 839
    :cond_25
    if-nez v2, :cond_26

    .line 840
    .line 841
    iget v2, v0, Lpuy;->h:I

    .line 842
    .line 843
    int-to-float v2, v2

    .line 844
    invoke-virtual {v1, v2}, Landroid/view/View;->setPivotY(F)V

    .line 845
    .line 846
    .line 847
    iget v1, v3, Landroid/graphics/Rect;->top:I

    .line 848
    .line 849
    iput v1, v0, Lpuy;->j:I

    .line 850
    .line 851
    :cond_26
    :goto_11
    const/16 v16, 0x1

    .line 852
    .line 853
    return v16
.end method
