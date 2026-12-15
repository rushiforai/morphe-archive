.class final Lpug;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnTouchListener;


# instance fields
.field public a:I

.field public b:I

.field final synthetic c:Lpuh;

.field private d:F

.field private e:F

.field private final f:Landroid/graphics/Rect;

.field private g:I

.field private h:I

.field private i:I

.field private j:I

.field private k:F

.field private l:F


# direct methods
.method public constructor <init>(Lpuh;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpug;->c:Lpuh;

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
    iput-object p1, p0, Lpug;->f:Landroid/graphics/Rect;

    .line 15
    .line 16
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
    const/4 v4, 0x0

    .line 18
    const/4 v6, 0x1

    .line 19
    if-eqz v1, :cond_16

    .line 20
    .line 21
    const/4 v7, 0x0

    .line 22
    if-eq v1, v6, :cond_13

    .line 23
    .line 24
    const/4 v8, 0x2

    .line 25
    if-eq v1, v8, :cond_0

    .line 26
    .line 27
    const/4 v8, 0x5

    .line 28
    if-eq v1, v8, :cond_16

    .line 29
    .line 30
    const/4 v3, 0x6

    .line 31
    if-eq v1, v3, :cond_13

    .line 32
    .line 33
    goto/16 :goto_7

    .line 34
    .line 35
    :cond_0
    iget-object v1, v0, Lpug;->c:Lpuh;

    .line 36
    .line 37
    iget v8, v1, Lpuh;->Z:I

    .line 38
    .line 39
    if-ne v8, v2, :cond_12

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
    cmpg-float v4, v2, v4

    .line 50
    .line 51
    if-ltz v4, :cond_12

    .line 52
    .line 53
    iget v4, v0, Lpug;->i:I

    .line 54
    .line 55
    iget v8, v0, Lpug;->j:I

    .line 56
    .line 57
    iget v9, v0, Lpug;->d:F

    .line 58
    .line 59
    sub-float/2addr v2, v9

    .line 60
    iget-object v9, v1, Lpuh;->v:Landroid/graphics/Rect;

    .line 61
    .line 62
    iget v10, v9, Landroid/graphics/Rect;->left:I

    .line 63
    .line 64
    iget v11, v0, Lpug;->g:I

    .line 65
    .line 66
    sub-int/2addr v10, v11

    .line 67
    iget v11, v9, Landroid/graphics/Rect;->right:I

    .line 68
    .line 69
    iget v12, v0, Lpug;->g:I

    .line 70
    .line 71
    sub-int/2addr v11, v12

    .line 72
    int-to-float v10, v10

    .line 73
    int-to-float v11, v11

    .line 74
    invoke-static {v2, v10, v11}, Lslw;->a(FFF)F

    .line 75
    .line 76
    .line 77
    move-result v2

    .line 78
    iget v10, v0, Lpug;->e:F

    .line 79
    .line 80
    sub-float/2addr v3, v10

    .line 81
    iget v10, v9, Landroid/graphics/Rect;->top:I

    .line 82
    .line 83
    iget v11, v0, Lpug;->h:I

    .line 84
    .line 85
    sub-int/2addr v10, v11

    .line 86
    invoke-virtual {v1}, Lpta;->x()I

    .line 87
    .line 88
    .line 89
    move-result v11

    .line 90
    iget v12, v0, Lpug;->h:I

    .line 91
    .line 92
    sub-int/2addr v11, v12

    .line 93
    int-to-float v4, v4

    .line 94
    int-to-float v10, v10

    .line 95
    int-to-float v11, v11

    .line 96
    invoke-static {v3, v10, v11}, Lslw;->a(FFF)F

    .line 97
    .line 98
    .line 99
    move-result v3

    .line 100
    iput v4, v0, Lpug;->k:F

    .line 101
    .line 102
    iget v10, v0, Lpug;->a:I

    .line 103
    .line 104
    if-ne v10, v6, :cond_1

    .line 105
    .line 106
    sub-float/2addr v4, v2

    .line 107
    iput v4, v0, Lpug;->k:F

    .line 108
    .line 109
    goto :goto_0

    .line 110
    :cond_1
    if-nez v10, :cond_2

    .line 111
    .line 112
    add-float/2addr v4, v2

    .line 113
    iput v4, v0, Lpug;->k:F

    .line 114
    .line 115
    :cond_2
    :goto_0
    int-to-float v2, v8

    .line 116
    iput v2, v0, Lpug;->l:F

    .line 117
    .line 118
    iget v8, v0, Lpug;->b:I

    .line 119
    .line 120
    if-nez v8, :cond_3

    .line 121
    .line 122
    sub-float/2addr v2, v3

    .line 123
    iput v2, v0, Lpug;->l:F

    .line 124
    .line 125
    goto :goto_1

    .line 126
    :cond_3
    if-ne v8, v6, :cond_4

    .line 127
    .line 128
    add-float/2addr v2, v3

    .line 129
    iput v2, v0, Lpug;->l:F

    .line 130
    .line 131
    :cond_4
    :goto_1
    iget v2, v1, Lpuh;->q:I

    .line 132
    .line 133
    iget v3, v1, Lpuh;->r:I

    .line 134
    .line 135
    int-to-float v8, v3

    .line 136
    int-to-float v10, v2

    .line 137
    invoke-static {v4, v8, v10}, Lslw;->a(FFF)F

    .line 138
    .line 139
    .line 140
    move-result v4

    .line 141
    iput v4, v0, Lpug;->k:F

    .line 142
    .line 143
    iget v4, v0, Lpug;->l:F

    .line 144
    .line 145
    iget v8, v1, Lpuh;->s:I

    .line 146
    .line 147
    iget v10, v1, Lpuh;->t:I

    .line 148
    .line 149
    int-to-float v11, v10

    .line 150
    int-to-float v12, v8

    .line 151
    invoke-static {v4, v11, v12}, Lslw;->a(FFF)F

    .line 152
    .line 153
    .line 154
    move-result v4

    .line 155
    iput v4, v0, Lpug;->l:F

    .line 156
    .line 157
    iget v4, v0, Lpug;->k:F

    .line 158
    .line 159
    invoke-static {v4}, Ljava/lang/Math;->round(F)I

    .line 160
    .line 161
    .line 162
    move-result v4

    .line 163
    iget v11, v0, Lpug;->l:F

    .line 164
    .line 165
    invoke-static {v11}, Ljava/lang/Math;->round(F)I

    .line 166
    .line 167
    .line 168
    move-result v11

    .line 169
    iget v12, v0, Lpug;->b:I

    .line 170
    .line 171
    if-nez v12, :cond_5

    .line 172
    .line 173
    iget-object v12, v1, Lpuh;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 174
    .line 175
    if-eqz v12, :cond_5

    .line 176
    .line 177
    iget v13, v1, Lpuh;->L:I

    .line 178
    .line 179
    iget v14, v0, Lpug;->j:I

    .line 180
    .line 181
    sub-int v14, v11, v14

    .line 182
    .line 183
    invoke-static {v14, v7}, Ljava/lang/Math;->max(II)I

    .line 184
    .line 185
    .line 186
    move-result v14

    .line 187
    sub-int/2addr v13, v14

    .line 188
    int-to-float v13, v13

    .line 189
    invoke-virtual {v12, v13}, Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;->setY(F)V

    .line 190
    .line 191
    .line 192
    :cond_5
    iget-object v12, v0, Lpug;->f:Landroid/graphics/Rect;

    .line 193
    .line 194
    iget v13, v12, Landroid/graphics/Rect;->left:I

    .line 195
    .line 196
    iget v12, v12, Landroid/graphics/Rect;->top:I

    .line 197
    .line 198
    iget v14, v0, Lpug;->a:I

    .line 199
    .line 200
    if-ne v14, v6, :cond_6

    .line 201
    .line 202
    iget v14, v0, Lpug;->i:I

    .line 203
    .line 204
    add-int/2addr v13, v14

    .line 205
    sub-int/2addr v13, v4

    .line 206
    :cond_6
    iget v14, v0, Lpug;->b:I

    .line 207
    .line 208
    if-nez v14, :cond_7

    .line 209
    .line 210
    iget v14, v0, Lpug;->j:I

    .line 211
    .line 212
    add-int/2addr v12, v14

    .line 213
    sub-int/2addr v12, v11

    .line 214
    :cond_7
    iget-object v14, v1, Lpuh;->M:Landroid/view/View;

    .line 215
    .line 216
    invoke-virtual {v1, v13}, Lpta;->y(I)I

    .line 217
    .line 218
    .line 219
    move-result v15

    .line 220
    int-to-float v15, v15

    .line 221
    invoke-virtual {v14, v15}, Landroid/view/View;->setX(F)V

    .line 222
    .line 223
    .line 224
    iget-object v14, v1, Lpuh;->M:Landroid/view/View;

    .line 225
    .line 226
    invoke-virtual {v1, v12}, Lpta;->z(I)I

    .line 227
    .line 228
    .line 229
    move-result v15

    .line 230
    int-to-float v15, v15

    .line 231
    invoke-virtual {v14, v15}, Landroid/view/View;->setY(F)V

    .line 232
    .line 233
    .line 234
    iget-object v14, v1, Lpuh;->M:Landroid/view/View;

    .line 235
    .line 236
    invoke-virtual {v14}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 237
    .line 238
    .line 239
    move-result-object v14

    .line 240
    check-cast v14, Landroid/widget/FrameLayout$LayoutParams;

    .line 241
    .line 242
    if-nez v14, :cond_8

    .line 243
    .line 244
    sget-object v14, Lpuh;->a:Lxhg;

    .line 245
    .line 246
    invoke-virtual {v14}, Lxgw;->d()Lxhu;

    .line 247
    .line 248
    .line 249
    move-result-object v14

    .line 250
    check-cast v14, Lxhd;

    .line 251
    .line 252
    const/16 v15, 0x113

    .line 253
    .line 254
    const-string v7, "NormalKeyboardEditingViewHelper.java"

    .line 255
    .line 256
    const-string v6, "com/google/android/libraries/inputmethod/keyboardmode/NormalKeyboardEditingViewHelper$KeyboardEditingViewExpandListener"

    .line 257
    .line 258
    const-string v5, "setNewSizeToKeyboardEditingView"

    .line 259
    .line 260
    invoke-interface {v14, v6, v5, v15, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 261
    .line 262
    .line 263
    move-result-object v5

    .line 264
    check-cast v5, Lxhd;

    .line 265
    .line 266
    const-string v6, "Cannot retrieve layout parameters from keyboardEditingView"

    .line 267
    .line 268
    invoke-interface {v5, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 269
    .line 270
    .line 271
    new-instance v14, Landroid/widget/FrameLayout$LayoutParams;

    .line 272
    .line 273
    iget v5, v0, Lpug;->i:I

    .line 274
    .line 275
    iget v6, v0, Lpug;->j:I

    .line 276
    .line 277
    invoke-direct {v14, v5, v6}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V

    .line 278
    .line 279
    .line 280
    :cond_8
    iput v4, v14, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 281
    .line 282
    iput v11, v14, Landroid/widget/FrameLayout$LayoutParams;->height:I

    .line 283
    .line 284
    iget-object v5, v1, Lpuh;->M:Landroid/view/View;

    .line 285
    .line 286
    invoke-virtual {v5, v14}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 287
    .line 288
    .line 289
    if-le v4, v3, :cond_9

    .line 290
    .line 291
    if-ge v4, v2, :cond_9

    .line 292
    .line 293
    const/4 v2, 0x1

    .line 294
    goto :goto_2

    .line 295
    :cond_9
    const/4 v2, 0x0

    .line 296
    :goto_2
    if-le v11, v10, :cond_a

    .line 297
    .line 298
    if-ge v11, v8, :cond_a

    .line 299
    .line 300
    const/4 v3, 0x1

    .line 301
    goto :goto_3

    .line 302
    :cond_a
    const/4 v3, 0x0

    .line 303
    :goto_3
    if-nez v2, :cond_b

    .line 304
    .line 305
    if-nez v3, :cond_b

    .line 306
    .line 307
    const/4 v4, 0x0

    .line 308
    goto :goto_4

    .line 309
    :cond_b
    const/4 v4, 0x1

    .line 310
    :goto_4
    iget-object v5, v1, Lpuh;->P:Landroid/view/View;

    .line 311
    .line 312
    if-eqz v5, :cond_c

    .line 313
    .line 314
    iget v5, v0, Lpug;->a:I

    .line 315
    .line 316
    const/4 v6, -0x1

    .line 317
    if-eq v5, v6, :cond_c

    .line 318
    .line 319
    iget v3, v0, Lpug;->b:I

    .line 320
    .line 321
    if-eq v3, v6, :cond_d

    .line 322
    .line 323
    move v2, v4

    .line 324
    goto :goto_5

    .line 325
    :cond_c
    move v2, v3

    .line 326
    :cond_d
    :goto_5
    invoke-virtual {v1, v2}, Lpta;->q(Z)V

    .line 327
    .line 328
    .line 329
    iget v2, v9, Landroid/graphics/Rect;->left:I

    .line 330
    .line 331
    if-gt v13, v2, :cond_e

    .line 332
    .line 333
    iget v2, v0, Lpug;->a:I

    .line 334
    .line 335
    const/4 v3, 0x1

    .line 336
    if-ne v2, v3, :cond_e

    .line 337
    .line 338
    iget-object v2, v1, Lpuh;->N:Landroid/view/View;

    .line 339
    .line 340
    const/4 v3, 0x0

    .line 341
    invoke-static {v2, v3}, Lpta;->G(Landroid/view/View;Z)V

    .line 342
    .line 343
    .line 344
    :cond_e
    iget v2, v0, Lpug;->k:F

    .line 345
    .line 346
    int-to-float v3, v13

    .line 347
    add-float/2addr v3, v2

    .line 348
    iget v2, v9, Landroid/graphics/Rect;->right:I

    .line 349
    .line 350
    int-to-float v2, v2

    .line 351
    cmpl-float v2, v3, v2

    .line 352
    .line 353
    if-ltz v2, :cond_f

    .line 354
    .line 355
    iget v2, v0, Lpug;->a:I

    .line 356
    .line 357
    if-nez v2, :cond_f

    .line 358
    .line 359
    iget-object v2, v1, Lpuh;->P:Landroid/view/View;

    .line 360
    .line 361
    const/4 v3, 0x0

    .line 362
    invoke-static {v2, v3}, Lpta;->G(Landroid/view/View;Z)V

    .line 363
    .line 364
    .line 365
    goto :goto_6

    .line 366
    :cond_f
    const/4 v3, 0x0

    .line 367
    :goto_6
    iget v2, v9, Landroid/graphics/Rect;->top:I

    .line 368
    .line 369
    if-gt v12, v2, :cond_10

    .line 370
    .line 371
    iget v2, v0, Lpug;->b:I

    .line 372
    .line 373
    if-nez v2, :cond_10

    .line 374
    .line 375
    iget-object v2, v1, Lpuh;->O:Landroid/view/View;

    .line 376
    .line 377
    invoke-static {v2, v3}, Lpta;->G(Landroid/view/View;Z)V

    .line 378
    .line 379
    .line 380
    :cond_10
    iget v2, v0, Lpug;->l:F

    .line 381
    .line 382
    int-to-float v3, v12

    .line 383
    add-float/2addr v3, v2

    .line 384
    iget v2, v9, Landroid/graphics/Rect;->bottom:I

    .line 385
    .line 386
    int-to-float v2, v2

    .line 387
    cmpl-float v2, v3, v2

    .line 388
    .line 389
    if-ltz v2, :cond_1a

    .line 390
    .line 391
    iget v0, v0, Lpug;->b:I

    .line 392
    .line 393
    const/4 v3, 0x1

    .line 394
    if-ne v0, v3, :cond_11

    .line 395
    .line 396
    iget-object v0, v1, Lpuh;->Q:Landroid/view/View;

    .line 397
    .line 398
    const/4 v3, 0x0

    .line 399
    invoke-static {v0, v3}, Lpta;->G(Landroid/view/View;Z)V

    .line 400
    .line 401
    .line 402
    goto/16 :goto_b

    .line 403
    .line 404
    :cond_11
    move/from16 v16, v3

    .line 405
    .line 406
    return v16

    .line 407
    :cond_12
    :goto_7
    move/from16 v16, v6

    .line 408
    .line 409
    return v16

    .line 410
    :cond_13
    move v3, v7

    .line 411
    iget-object v4, v0, Lpug;->c:Lpuh;

    .line 412
    .line 413
    iget v1, v4, Lpuh;->Z:I

    .line 414
    .line 415
    if-ne v1, v2, :cond_1a

    .line 416
    .line 417
    iget v1, v0, Lpug;->a:I

    .line 418
    .line 419
    const/4 v6, -0x1

    .line 420
    if-ne v1, v6, :cond_14

    .line 421
    .line 422
    move v8, v3

    .line 423
    goto :goto_8

    .line 424
    :cond_14
    iget v1, v0, Lpug;->i:I

    .line 425
    .line 426
    int-to-float v1, v1

    .line 427
    iget v2, v0, Lpug;->k:F

    .line 428
    .line 429
    sub-float/2addr v1, v2

    .line 430
    invoke-static {v1}, Ljava/lang/Math;->round(F)I

    .line 431
    .line 432
    .line 433
    move-result v1

    .line 434
    iget v2, v0, Lpug;->a:I

    .line 435
    .line 436
    mul-int/2addr v1, v2

    .line 437
    move v8, v1

    .line 438
    :goto_8
    iget v1, v0, Lpug;->b:I

    .line 439
    .line 440
    if-ne v1, v6, :cond_15

    .line 441
    .line 442
    move v9, v3

    .line 443
    goto :goto_9

    .line 444
    :cond_15
    iget v1, v0, Lpug;->l:F

    .line 445
    .line 446
    iget v2, v0, Lpug;->j:I

    .line 447
    .line 448
    int-to-float v2, v2

    .line 449
    sub-float/2addr v1, v2

    .line 450
    invoke-static {v1}, Ljava/lang/Math;->round(F)I

    .line 451
    .line 452
    .line 453
    move-result v1

    .line 454
    iget v2, v0, Lpug;->b:I

    .line 455
    .line 456
    mul-int v7, v1, v2

    .line 457
    .line 458
    move v9, v7

    .line 459
    :goto_9
    iget v1, v0, Lpug;->k:F

    .line 460
    .line 461
    float-to-int v5, v1

    .line 462
    iget v0, v0, Lpug;->l:F

    .line 463
    .line 464
    float-to-int v6, v0

    .line 465
    const/4 v7, -0x1

    .line 466
    const/4 v10, 0x0

    .line 467
    invoke-virtual/range {v4 .. v10}, Lpta;->B(IIIIIZ)V

    .line 468
    .line 469
    .line 470
    const/4 v3, 0x1

    .line 471
    invoke-virtual {v4, v3}, Lpta;->q(Z)V

    .line 472
    .line 473
    .line 474
    const/4 v6, -0x1

    .line 475
    iput v6, v4, Lpuh;->Z:I

    .line 476
    .line 477
    goto :goto_b

    .line 478
    :cond_16
    const/4 v6, -0x1

    .line 479
    iget-object v1, v0, Lpug;->c:Lpuh;

    .line 480
    .line 481
    iget v5, v1, Lpuh;->Z:I

    .line 482
    .line 483
    if-ne v5, v6, :cond_1a

    .line 484
    .line 485
    iput v2, v1, Lpuh;->Z:I

    .line 486
    .line 487
    invoke-virtual {v3}, Landroid/view/MotionEvent;->getRawX()F

    .line 488
    .line 489
    .line 490
    move-result v2

    .line 491
    invoke-virtual {v3}, Landroid/view/MotionEvent;->getRawY()F

    .line 492
    .line 493
    .line 494
    move-result v3

    .line 495
    iput v2, v0, Lpug;->d:F

    .line 496
    .line 497
    iput v3, v0, Lpug;->e:F

    .line 498
    .line 499
    iget-object v2, v0, Lpug;->f:Landroid/graphics/Rect;

    .line 500
    .line 501
    iget-object v3, v1, Lpuh;->M:Landroid/view/View;

    .line 502
    .line 503
    invoke-static {v3, v2}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 504
    .line 505
    .line 506
    iget-object v3, v1, Lpuh;->M:Landroid/view/View;

    .line 507
    .line 508
    invoke-virtual {v3}, Landroid/view/View;->getWidth()I

    .line 509
    .line 510
    .line 511
    move-result v3

    .line 512
    iput v3, v0, Lpug;->i:I

    .line 513
    .line 514
    iget-object v3, v1, Lpuh;->M:Landroid/view/View;

    .line 515
    .line 516
    invoke-virtual {v3}, Landroid/view/View;->getHeight()I

    .line 517
    .line 518
    .line 519
    move-result v3

    .line 520
    iput v3, v0, Lpug;->j:I

    .line 521
    .line 522
    iget v5, v0, Lpug;->i:I

    .line 523
    .line 524
    int-to-float v5, v5

    .line 525
    iput v5, v0, Lpug;->k:F

    .line 526
    .line 527
    int-to-float v3, v3

    .line 528
    iput v3, v0, Lpug;->l:F

    .line 529
    .line 530
    iget v3, v0, Lpug;->a:I

    .line 531
    .line 532
    const/4 v6, 0x1

    .line 533
    if-ne v3, v6, :cond_17

    .line 534
    .line 535
    iget-object v3, v1, Lpuh;->M:Landroid/view/View;

    .line 536
    .line 537
    invoke-virtual {v3, v5}, Landroid/view/View;->setPivotX(F)V

    .line 538
    .line 539
    .line 540
    iget v3, v2, Landroid/graphics/Rect;->left:I

    .line 541
    .line 542
    iput v3, v0, Lpug;->g:I

    .line 543
    .line 544
    goto :goto_a

    .line 545
    :cond_17
    if-nez v3, :cond_18

    .line 546
    .line 547
    iget-object v3, v1, Lpuh;->M:Landroid/view/View;

    .line 548
    .line 549
    invoke-virtual {v3, v4}, Landroid/view/View;->setPivotX(F)V

    .line 550
    .line 551
    .line 552
    iget v3, v2, Landroid/graphics/Rect;->right:I

    .line 553
    .line 554
    iput v3, v0, Lpug;->g:I

    .line 555
    .line 556
    :cond_18
    :goto_a
    iget v3, v0, Lpug;->b:I

    .line 557
    .line 558
    const/4 v6, 0x1

    .line 559
    if-ne v3, v6, :cond_19

    .line 560
    .line 561
    iget-object v1, v1, Lpuh;->M:Landroid/view/View;

    .line 562
    .line 563
    invoke-virtual {v1, v4}, Landroid/view/View;->setPivotY(F)V

    .line 564
    .line 565
    .line 566
    iget v1, v2, Landroid/graphics/Rect;->bottom:I

    .line 567
    .line 568
    iput v1, v0, Lpug;->h:I

    .line 569
    .line 570
    goto :goto_b

    .line 571
    :cond_19
    if-nez v3, :cond_1a

    .line 572
    .line 573
    iget-object v1, v1, Lpuh;->M:Landroid/view/View;

    .line 574
    .line 575
    iget v3, v0, Lpug;->j:I

    .line 576
    .line 577
    int-to-float v3, v3

    .line 578
    invoke-virtual {v1, v3}, Landroid/view/View;->setPivotY(F)V

    .line 579
    .line 580
    .line 581
    iget v1, v2, Landroid/graphics/Rect;->top:I

    .line 582
    .line 583
    iput v1, v0, Lpug;->h:I

    .line 584
    .line 585
    :cond_1a
    :goto_b
    const/16 v16, 0x1

    .line 586
    .line 587
    return v16
.end method
