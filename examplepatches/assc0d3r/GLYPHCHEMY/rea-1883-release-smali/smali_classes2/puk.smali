.class final Lpuk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnTouchListener;


# instance fields
.field public a:I

.field public b:I

.field final synthetic c:Lpum;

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
.method public constructor <init>(Lpum;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpuk;->c:Lpum;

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
    iput-object p1, p0, Lpuk;->f:Landroid/graphics/Rect;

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
    const/4 v5, 0x1

    .line 18
    if-eqz v1, :cond_17

    .line 19
    .line 20
    const/4 v6, 0x0

    .line 21
    if-eq v1, v5, :cond_14

    .line 22
    .line 23
    const/4 v7, 0x2

    .line 24
    if-eq v1, v7, :cond_0

    .line 25
    .line 26
    const/4 v7, 0x5

    .line 27
    if-eq v1, v7, :cond_17

    .line 28
    .line 29
    const/4 v3, 0x6

    .line 30
    if-eq v1, v3, :cond_14

    .line 31
    .line 32
    goto/16 :goto_7

    .line 33
    .line 34
    :cond_0
    iget-object v1, v0, Lpuk;->c:Lpum;

    .line 35
    .line 36
    iget v7, v1, Lpum;->Z:I

    .line 37
    .line 38
    if-ne v2, v7, :cond_13

    .line 39
    .line 40
    invoke-virtual {v3}, Landroid/view/MotionEvent;->getRawX()F

    .line 41
    .line 42
    .line 43
    move-result v2

    .line 44
    invoke-virtual {v3}, Landroid/view/MotionEvent;->getRawY()F

    .line 45
    .line 46
    .line 47
    move-result v3

    .line 48
    iget v7, v0, Lpuk;->i:I

    .line 49
    .line 50
    iget v8, v0, Lpuk;->j:I

    .line 51
    .line 52
    iget v9, v0, Lpuk;->d:F

    .line 53
    .line 54
    sub-float/2addr v2, v9

    .line 55
    iget-object v9, v1, Lpum;->v:Landroid/graphics/Rect;

    .line 56
    .line 57
    iget v10, v9, Landroid/graphics/Rect;->left:I

    .line 58
    .line 59
    iget v11, v0, Lpuk;->g:I

    .line 60
    .line 61
    sub-int/2addr v10, v11

    .line 62
    iget v11, v9, Landroid/graphics/Rect;->right:I

    .line 63
    .line 64
    iget v12, v0, Lpuk;->g:I

    .line 65
    .line 66
    sub-int/2addr v11, v12

    .line 67
    int-to-float v10, v10

    .line 68
    int-to-float v11, v11

    .line 69
    invoke-static {v2, v10, v11}, Lslw;->a(FFF)F

    .line 70
    .line 71
    .line 72
    move-result v2

    .line 73
    iget v10, v0, Lpuk;->e:F

    .line 74
    .line 75
    sub-float/2addr v3, v10

    .line 76
    iget v10, v9, Landroid/graphics/Rect;->top:I

    .line 77
    .line 78
    iget v11, v0, Lpuk;->h:I

    .line 79
    .line 80
    sub-int/2addr v10, v11

    .line 81
    invoke-virtual {v1}, Lpta;->x()I

    .line 82
    .line 83
    .line 84
    move-result v11

    .line 85
    iget v12, v0, Lpuk;->h:I

    .line 86
    .line 87
    sub-int/2addr v11, v12

    .line 88
    int-to-float v7, v7

    .line 89
    int-to-float v10, v10

    .line 90
    int-to-float v11, v11

    .line 91
    invoke-static {v3, v10, v11}, Lslw;->a(FFF)F

    .line 92
    .line 93
    .line 94
    move-result v3

    .line 95
    iput v7, v0, Lpuk;->k:F

    .line 96
    .line 97
    iget v10, v0, Lpuk;->a:I

    .line 98
    .line 99
    if-ne v10, v5, :cond_1

    .line 100
    .line 101
    sub-float/2addr v7, v2

    .line 102
    iput v7, v0, Lpuk;->k:F

    .line 103
    .line 104
    goto :goto_0

    .line 105
    :cond_1
    if-nez v10, :cond_2

    .line 106
    .line 107
    add-float/2addr v7, v2

    .line 108
    iput v7, v0, Lpuk;->k:F

    .line 109
    .line 110
    :cond_2
    :goto_0
    int-to-float v2, v8

    .line 111
    iput v2, v0, Lpuk;->l:F

    .line 112
    .line 113
    iget v8, v0, Lpuk;->b:I

    .line 114
    .line 115
    if-nez v8, :cond_3

    .line 116
    .line 117
    sub-float/2addr v2, v3

    .line 118
    iput v2, v0, Lpuk;->l:F

    .line 119
    .line 120
    goto :goto_1

    .line 121
    :cond_3
    if-ne v8, v5, :cond_4

    .line 122
    .line 123
    add-float/2addr v2, v3

    .line 124
    iput v2, v0, Lpuk;->l:F

    .line 125
    .line 126
    :cond_4
    :goto_1
    iget v2, v1, Lpum;->q:I

    .line 127
    .line 128
    iget v3, v1, Lpum;->r:I

    .line 129
    .line 130
    int-to-float v8, v3

    .line 131
    int-to-float v10, v2

    .line 132
    invoke-static {v7, v8, v10}, Lslw;->a(FFF)F

    .line 133
    .line 134
    .line 135
    move-result v7

    .line 136
    iput v7, v0, Lpuk;->k:F

    .line 137
    .line 138
    iget v7, v0, Lpuk;->l:F

    .line 139
    .line 140
    iget v8, v1, Lpum;->s:I

    .line 141
    .line 142
    iget v10, v1, Lpum;->t:I

    .line 143
    .line 144
    int-to-float v11, v10

    .line 145
    int-to-float v12, v8

    .line 146
    invoke-static {v7, v11, v12}, Lslw;->a(FFF)F

    .line 147
    .line 148
    .line 149
    move-result v7

    .line 150
    iput v7, v0, Lpuk;->l:F

    .line 151
    .line 152
    iget v7, v0, Lpuk;->k:F

    .line 153
    .line 154
    invoke-static {v7}, Ljava/lang/Math;->round(F)I

    .line 155
    .line 156
    .line 157
    move-result v7

    .line 158
    iget v11, v0, Lpuk;->l:F

    .line 159
    .line 160
    invoke-static {v11}, Ljava/lang/Math;->round(F)I

    .line 161
    .line 162
    .line 163
    move-result v11

    .line 164
    iget v12, v0, Lpuk;->b:I

    .line 165
    .line 166
    if-nez v12, :cond_5

    .line 167
    .line 168
    iget-object v12, v1, Lpum;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 169
    .line 170
    if-eqz v12, :cond_5

    .line 171
    .line 172
    iget v13, v1, Lpum;->L:I

    .line 173
    .line 174
    iget v14, v0, Lpuk;->j:I

    .line 175
    .line 176
    sub-int v14, v11, v14

    .line 177
    .line 178
    invoke-static {v14, v6}, Ljava/lang/Math;->max(II)I

    .line 179
    .line 180
    .line 181
    move-result v14

    .line 182
    sub-int/2addr v13, v14

    .line 183
    int-to-float v13, v13

    .line 184
    invoke-virtual {v12, v13}, Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;->setY(F)V

    .line 185
    .line 186
    .line 187
    :cond_5
    iget-object v12, v0, Lpuk;->f:Landroid/graphics/Rect;

    .line 188
    .line 189
    iget v13, v12, Landroid/graphics/Rect;->left:I

    .line 190
    .line 191
    iget v12, v12, Landroid/graphics/Rect;->top:I

    .line 192
    .line 193
    iget v14, v0, Lpuk;->a:I

    .line 194
    .line 195
    if-ne v14, v5, :cond_6

    .line 196
    .line 197
    iget v14, v0, Lpuk;->i:I

    .line 198
    .line 199
    add-int/2addr v13, v14

    .line 200
    sub-int/2addr v13, v7

    .line 201
    :cond_6
    iget v14, v0, Lpuk;->b:I

    .line 202
    .line 203
    if-nez v14, :cond_7

    .line 204
    .line 205
    iget v14, v0, Lpuk;->j:I

    .line 206
    .line 207
    add-int/2addr v12, v14

    .line 208
    sub-int/2addr v12, v11

    .line 209
    :cond_7
    iget-object v14, v1, Lpum;->M:Landroid/view/View;

    .line 210
    .line 211
    if-eqz v14, :cond_9

    .line 212
    .line 213
    invoke-virtual {v1, v13}, Lpta;->y(I)I

    .line 214
    .line 215
    .line 216
    move-result v15

    .line 217
    int-to-float v15, v15

    .line 218
    invoke-virtual {v14, v15}, Landroid/view/View;->setX(F)V

    .line 219
    .line 220
    .line 221
    iget-object v14, v1, Lpum;->M:Landroid/view/View;

    .line 222
    .line 223
    invoke-virtual {v1, v12}, Lpta;->z(I)I

    .line 224
    .line 225
    .line 226
    move-result v15

    .line 227
    int-to-float v15, v15

    .line 228
    invoke-virtual {v14, v15}, Landroid/view/View;->setY(F)V

    .line 229
    .line 230
    .line 231
    iget-object v14, v1, Lpum;->M:Landroid/view/View;

    .line 232
    .line 233
    invoke-virtual {v14}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 234
    .line 235
    .line 236
    move-result-object v14

    .line 237
    check-cast v14, Landroid/widget/FrameLayout$LayoutParams;

    .line 238
    .line 239
    if-nez v14, :cond_8

    .line 240
    .line 241
    sget-object v14, Lpum;->a:Lxhg;

    .line 242
    .line 243
    invoke-virtual {v14}, Lxgw;->d()Lxhu;

    .line 244
    .line 245
    .line 246
    move-result-object v14

    .line 247
    check-cast v14, Lxhd;

    .line 248
    .line 249
    const/16 v15, 0x110

    .line 250
    .line 251
    const-string v6, "OneHandedKeyboardEditingViewHelper.java"

    .line 252
    .line 253
    const-string v5, "com/google/android/libraries/inputmethod/keyboardmode/OneHandedKeyboardEditingViewHelper$KeyboardEditingViewExpandListener"

    .line 254
    .line 255
    const-string v4, "setNewSizeToKeyboardEditingView"

    .line 256
    .line 257
    invoke-interface {v14, v5, v4, v15, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 258
    .line 259
    .line 260
    move-result-object v4

    .line 261
    check-cast v4, Lxhd;

    .line 262
    .line 263
    const-string v5, "Cannot retrieve layout parameters from keyboardEditingView"

    .line 264
    .line 265
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 266
    .line 267
    .line 268
    new-instance v14, Landroid/widget/FrameLayout$LayoutParams;

    .line 269
    .line 270
    iget v4, v0, Lpuk;->i:I

    .line 271
    .line 272
    iget v5, v0, Lpuk;->j:I

    .line 273
    .line 274
    invoke-direct {v14, v4, v5}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V

    .line 275
    .line 276
    .line 277
    :cond_8
    iput v7, v14, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 278
    .line 279
    iput v11, v14, Landroid/widget/FrameLayout$LayoutParams;->height:I

    .line 280
    .line 281
    iget-object v4, v1, Lpum;->M:Landroid/view/View;

    .line 282
    .line 283
    invoke-virtual {v4, v14}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 284
    .line 285
    .line 286
    :cond_9
    if-le v7, v3, :cond_a

    .line 287
    .line 288
    if-ge v7, v2, :cond_a

    .line 289
    .line 290
    const/4 v2, 0x1

    .line 291
    goto :goto_2

    .line 292
    :cond_a
    const/4 v2, 0x0

    .line 293
    :goto_2
    if-le v11, v10, :cond_b

    .line 294
    .line 295
    if-ge v11, v8, :cond_b

    .line 296
    .line 297
    const/4 v3, 0x1

    .line 298
    goto :goto_3

    .line 299
    :cond_b
    const/4 v3, 0x0

    .line 300
    :goto_3
    if-nez v2, :cond_c

    .line 301
    .line 302
    if-nez v3, :cond_c

    .line 303
    .line 304
    const/4 v4, 0x0

    .line 305
    goto :goto_4

    .line 306
    :cond_c
    const/4 v4, 0x1

    .line 307
    :goto_4
    iget v5, v0, Lpuk;->a:I

    .line 308
    .line 309
    const/4 v6, -0x1

    .line 310
    if-ne v5, v6, :cond_d

    .line 311
    .line 312
    move v2, v3

    .line 313
    goto :goto_5

    .line 314
    :cond_d
    iget v3, v0, Lpuk;->b:I

    .line 315
    .line 316
    if-eq v3, v6, :cond_e

    .line 317
    .line 318
    move v2, v4

    .line 319
    :cond_e
    :goto_5
    invoke-virtual {v1, v2}, Lpta;->q(Z)V

    .line 320
    .line 321
    .line 322
    iget v2, v9, Landroid/graphics/Rect;->left:I

    .line 323
    .line 324
    if-gt v13, v2, :cond_f

    .line 325
    .line 326
    iget v2, v0, Lpuk;->a:I

    .line 327
    .line 328
    const/4 v3, 0x1

    .line 329
    if-ne v2, v3, :cond_f

    .line 330
    .line 331
    iget-object v2, v1, Lpum;->N:Landroid/view/View;

    .line 332
    .line 333
    const/4 v3, 0x0

    .line 334
    invoke-static {v2, v3}, Lpta;->G(Landroid/view/View;Z)V

    .line 335
    .line 336
    .line 337
    :cond_f
    iget v2, v0, Lpuk;->k:F

    .line 338
    .line 339
    int-to-float v3, v13

    .line 340
    add-float/2addr v3, v2

    .line 341
    iget v2, v9, Landroid/graphics/Rect;->right:I

    .line 342
    .line 343
    int-to-float v2, v2

    .line 344
    cmpl-float v2, v3, v2

    .line 345
    .line 346
    if-ltz v2, :cond_10

    .line 347
    .line 348
    iget v2, v0, Lpuk;->a:I

    .line 349
    .line 350
    if-nez v2, :cond_10

    .line 351
    .line 352
    iget-object v2, v1, Lpum;->P:Landroid/view/View;

    .line 353
    .line 354
    const/4 v3, 0x0

    .line 355
    invoke-static {v2, v3}, Lpta;->G(Landroid/view/View;Z)V

    .line 356
    .line 357
    .line 358
    goto :goto_6

    .line 359
    :cond_10
    const/4 v3, 0x0

    .line 360
    :goto_6
    iget v2, v9, Landroid/graphics/Rect;->top:I

    .line 361
    .line 362
    if-gt v12, v2, :cond_11

    .line 363
    .line 364
    iget v2, v0, Lpuk;->b:I

    .line 365
    .line 366
    if-nez v2, :cond_11

    .line 367
    .line 368
    iget-object v2, v1, Lpum;->O:Landroid/view/View;

    .line 369
    .line 370
    invoke-static {v2, v3}, Lpta;->G(Landroid/view/View;Z)V

    .line 371
    .line 372
    .line 373
    :cond_11
    iget v2, v0, Lpuk;->l:F

    .line 374
    .line 375
    int-to-float v3, v12

    .line 376
    add-float/2addr v3, v2

    .line 377
    iget v2, v9, Landroid/graphics/Rect;->bottom:I

    .line 378
    .line 379
    int-to-float v2, v2

    .line 380
    cmpl-float v2, v3, v2

    .line 381
    .line 382
    if-ltz v2, :cond_1b

    .line 383
    .line 384
    iget v0, v0, Lpuk;->b:I

    .line 385
    .line 386
    const/4 v3, 0x1

    .line 387
    if-ne v0, v3, :cond_12

    .line 388
    .line 389
    iget-object v0, v1, Lpum;->Q:Landroid/view/View;

    .line 390
    .line 391
    const/4 v3, 0x0

    .line 392
    invoke-static {v0, v3}, Lpta;->G(Landroid/view/View;Z)V

    .line 393
    .line 394
    .line 395
    goto/16 :goto_b

    .line 396
    .line 397
    :cond_12
    move/from16 v16, v3

    .line 398
    .line 399
    return v16

    .line 400
    :cond_13
    :goto_7
    move/from16 v16, v5

    .line 401
    .line 402
    return v16

    .line 403
    :cond_14
    move v3, v6

    .line 404
    iget-object v4, v0, Lpuk;->c:Lpum;

    .line 405
    .line 406
    iget v1, v4, Lpum;->Z:I

    .line 407
    .line 408
    if-ne v2, v1, :cond_1b

    .line 409
    .line 410
    iget v1, v0, Lpuk;->a:I

    .line 411
    .line 412
    const/4 v6, -0x1

    .line 413
    if-ne v1, v6, :cond_15

    .line 414
    .line 415
    move v8, v3

    .line 416
    goto :goto_8

    .line 417
    :cond_15
    iget v1, v0, Lpuk;->i:I

    .line 418
    .line 419
    int-to-float v1, v1

    .line 420
    iget v2, v0, Lpuk;->k:F

    .line 421
    .line 422
    sub-float/2addr v1, v2

    .line 423
    invoke-static {v1}, Ljava/lang/Math;->round(F)I

    .line 424
    .line 425
    .line 426
    move-result v1

    .line 427
    iget v2, v0, Lpuk;->a:I

    .line 428
    .line 429
    mul-int/2addr v1, v2

    .line 430
    move v8, v1

    .line 431
    :goto_8
    iget v1, v0, Lpuk;->b:I

    .line 432
    .line 433
    if-ne v1, v6, :cond_16

    .line 434
    .line 435
    move v9, v3

    .line 436
    goto :goto_9

    .line 437
    :cond_16
    iget v1, v0, Lpuk;->l:F

    .line 438
    .line 439
    iget v2, v0, Lpuk;->j:I

    .line 440
    .line 441
    int-to-float v2, v2

    .line 442
    sub-float/2addr v1, v2

    .line 443
    invoke-static {v1}, Ljava/lang/Math;->round(F)I

    .line 444
    .line 445
    .line 446
    move-result v1

    .line 447
    iget v2, v0, Lpuk;->b:I

    .line 448
    .line 449
    mul-int v6, v1, v2

    .line 450
    .line 451
    move v9, v6

    .line 452
    :goto_9
    iget v1, v0, Lpuk;->k:F

    .line 453
    .line 454
    float-to-int v5, v1

    .line 455
    iget v0, v0, Lpuk;->l:F

    .line 456
    .line 457
    float-to-int v6, v0

    .line 458
    iget v7, v4, Lpum;->u:I

    .line 459
    .line 460
    const/4 v10, 0x1

    .line 461
    invoke-virtual/range {v4 .. v10}, Lpta;->B(IIIIIZ)V

    .line 462
    .line 463
    .line 464
    const/4 v3, 0x1

    .line 465
    invoke-virtual {v4, v3}, Lpta;->q(Z)V

    .line 466
    .line 467
    .line 468
    const/4 v6, -0x1

    .line 469
    iput v6, v4, Lpum;->Z:I

    .line 470
    .line 471
    goto/16 :goto_b

    .line 472
    .line 473
    :cond_17
    const/4 v6, -0x1

    .line 474
    iget-object v1, v0, Lpuk;->c:Lpum;

    .line 475
    .line 476
    iget v4, v1, Lpum;->Z:I

    .line 477
    .line 478
    if-ne v4, v6, :cond_1b

    .line 479
    .line 480
    iget-object v4, v1, Lpum;->M:Landroid/view/View;

    .line 481
    .line 482
    if-eqz v4, :cond_1b

    .line 483
    .line 484
    iput v2, v1, Lpum;->Z:I

    .line 485
    .line 486
    invoke-virtual {v3}, Landroid/view/MotionEvent;->getRawX()F

    .line 487
    .line 488
    .line 489
    move-result v2

    .line 490
    invoke-virtual {v3}, Landroid/view/MotionEvent;->getRawY()F

    .line 491
    .line 492
    .line 493
    move-result v3

    .line 494
    iput v2, v0, Lpuk;->d:F

    .line 495
    .line 496
    iput v3, v0, Lpuk;->e:F

    .line 497
    .line 498
    iget-object v2, v1, Lpum;->M:Landroid/view/View;

    .line 499
    .line 500
    if-eqz v2, :cond_1b

    .line 501
    .line 502
    iget-object v3, v0, Lpuk;->f:Landroid/graphics/Rect;

    .line 503
    .line 504
    invoke-static {v2, v3}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 505
    .line 506
    .line 507
    iget-object v2, v1, Lpum;->M:Landroid/view/View;

    .line 508
    .line 509
    invoke-virtual {v2}, Landroid/view/View;->getWidth()I

    .line 510
    .line 511
    .line 512
    move-result v2

    .line 513
    iput v2, v0, Lpuk;->i:I

    .line 514
    .line 515
    iget-object v2, v1, Lpum;->M:Landroid/view/View;

    .line 516
    .line 517
    invoke-virtual {v2}, Landroid/view/View;->getHeight()I

    .line 518
    .line 519
    .line 520
    move-result v2

    .line 521
    iput v2, v0, Lpuk;->j:I

    .line 522
    .line 523
    iget v4, v0, Lpuk;->i:I

    .line 524
    .line 525
    int-to-float v4, v4

    .line 526
    iput v4, v0, Lpuk;->k:F

    .line 527
    .line 528
    int-to-float v2, v2

    .line 529
    iput v2, v0, Lpuk;->l:F

    .line 530
    .line 531
    iget v2, v0, Lpuk;->a:I

    .line 532
    .line 533
    const/4 v5, 0x0

    .line 534
    const/4 v6, 0x1

    .line 535
    if-ne v2, v6, :cond_18

    .line 536
    .line 537
    iget-object v2, v1, Lpum;->M:Landroid/view/View;

    .line 538
    .line 539
    invoke-virtual {v2, v4}, Landroid/view/View;->setPivotX(F)V

    .line 540
    .line 541
    .line 542
    iget v2, v3, Landroid/graphics/Rect;->left:I

    .line 543
    .line 544
    iput v2, v0, Lpuk;->g:I

    .line 545
    .line 546
    goto :goto_a

    .line 547
    :cond_18
    if-nez v2, :cond_19

    .line 548
    .line 549
    iget-object v2, v1, Lpum;->M:Landroid/view/View;

    .line 550
    .line 551
    invoke-virtual {v2, v5}, Landroid/view/View;->setPivotX(F)V

    .line 552
    .line 553
    .line 554
    iget v2, v3, Landroid/graphics/Rect;->right:I

    .line 555
    .line 556
    iput v2, v0, Lpuk;->g:I

    .line 557
    .line 558
    :cond_19
    :goto_a
    iget v2, v0, Lpuk;->b:I

    .line 559
    .line 560
    const/4 v6, 0x1

    .line 561
    if-ne v2, v6, :cond_1a

    .line 562
    .line 563
    iget-object v1, v1, Lpum;->M:Landroid/view/View;

    .line 564
    .line 565
    invoke-virtual {v1, v5}, Landroid/view/View;->setPivotY(F)V

    .line 566
    .line 567
    .line 568
    iget v1, v3, Landroid/graphics/Rect;->bottom:I

    .line 569
    .line 570
    iput v1, v0, Lpuk;->h:I

    .line 571
    .line 572
    goto :goto_b

    .line 573
    :cond_1a
    if-nez v2, :cond_1b

    .line 574
    .line 575
    iget-object v1, v1, Lpum;->M:Landroid/view/View;

    .line 576
    .line 577
    iget v2, v0, Lpuk;->j:I

    .line 578
    .line 579
    int-to-float v2, v2

    .line 580
    invoke-virtual {v1, v2}, Landroid/view/View;->setPivotY(F)V

    .line 581
    .line 582
    .line 583
    iget v1, v3, Landroid/graphics/Rect;->top:I

    .line 584
    .line 585
    iput v1, v0, Lpuk;->h:I

    .line 586
    .line 587
    :cond_1b
    :goto_b
    const/16 v16, 0x1

    .line 588
    .line 589
    return v16
.end method
