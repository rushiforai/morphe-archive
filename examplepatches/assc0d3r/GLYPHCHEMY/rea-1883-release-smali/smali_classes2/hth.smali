.class public final synthetic Lhth;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/animation/ValueAnimator$AnimatorUpdateListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Lhth;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhth;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lvxe;I)V
    .locals 0

    .line 1
    iput p2, p0, Lhth;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhth;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final onAnimationUpdate(Landroid/animation/ValueAnimator;)V
    .locals 14

    .line 1
    iget v0, p0, Lhth;->$cid:I

    .line 2
    .line 3
    const/high16 v1, 0x3f800000    # 1.0f

    .line 4
    .line 5
    const v2, 0x3ee66666    # 0.45f

    .line 6
    .line 7
    .line 8
    const v3, 0x3f19999a    # 0.6f

    .line 9
    .line 10
    .line 11
    const-string v4, "in_noiseMove"

    .line 12
    .line 13
    const/high16 v5, -0x40800000    # -1.0f

    .line 14
    .line 15
    const/high16 v6, 0x447a0000    # 1000.0f

    .line 16
    .line 17
    const/4 v7, 0x0

    .line 18
    packed-switch v0, :pswitch_data_0

    .line 19
    .line 20
    .line 21
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    instance-of v0, p1, Ljava/lang/Float;

    .line 26
    .line 27
    if-eqz v0, :cond_4

    .line 28
    .line 29
    iget-object p0, p0, Lhth;->a:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast p1, Ljava/lang/Float;

    .line 32
    .line 33
    check-cast p0, Lnmv;

    .line 34
    .line 35
    iget-object p0, p0, Lnmv;->a:Landroid/view/View;

    .line 36
    .line 37
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 38
    .line 39
    .line 40
    move-result p1

    .line 41
    invoke-static {p1}, Ljava/lang/Math;->round(F)I

    .line 42
    .line 43
    .line 44
    move-result p1

    .line 45
    int-to-float p1, p1

    .line 46
    invoke-virtual {p0, p1}, Landroid/view/View;->setTranslationY(F)V

    .line 47
    .line 48
    .line 49
    return-void

    .line 50
    :pswitch_0
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    check-cast p1, Ljava/lang/Float;

    .line 55
    .line 56
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 57
    .line 58
    .line 59
    move-result p1

    .line 60
    iget-object p0, p0, Lhth;->a:Ljava/lang/Object;

    .line 61
    .line 62
    check-cast p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointCustomizeHintView;

    .line 63
    .line 64
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointCustomizeHintView;->a(F)V

    .line 65
    .line 66
    .line 67
    return-void

    .line 68
    :pswitch_1
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    check-cast p1, Ljava/lang/Float;

    .line 73
    .line 74
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 75
    .line 76
    .line 77
    move-result p1

    .line 78
    iget-object p0, p0, Lhth;->a:Ljava/lang/Object;

    .line 79
    .line 80
    check-cast p0, Lnas;

    .line 81
    .line 82
    iget-object p0, p0, Lnas;->a:Loxc;

    .line 83
    .line 84
    invoke-virtual {p0, p1}, Loxc;->a(F)V

    .line 85
    .line 86
    .line 87
    return-void

    .line 88
    :pswitch_2
    iget-object p0, p0, Lhth;->a:Ljava/lang/Object;

    .line 89
    .line 90
    check-cast p0, Lnaj;

    .line 91
    .line 92
    iget-object p0, p0, Lnaj;->a:Landroid/view/View;

    .line 93
    .line 94
    if-eqz p0, :cond_4

    .line 95
    .line 96
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    check-cast p1, Ljava/lang/Float;

    .line 101
    .line 102
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 103
    .line 104
    .line 105
    move-result p1

    .line 106
    invoke-virtual {p0, p1}, Landroid/view/View;->setAlpha(F)V

    .line 107
    .line 108
    .line 109
    return-void

    .line 110
    :pswitch_3
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object p1

    .line 114
    check-cast p1, Ljava/lang/Float;

    .line 115
    .line 116
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 117
    .line 118
    .line 119
    move-result p1

    .line 120
    iget-object p0, p0, Lhth;->a:Ljava/lang/Object;

    .line 121
    .line 122
    check-cast p0, Lmzy;

    .line 123
    .line 124
    iget-object v0, p0, Lmzy;->b:Lbar;

    .line 125
    .line 126
    iget v2, v0, Lbar;->d:I

    .line 127
    .line 128
    const/4 v3, 0x0

    .line 129
    :goto_0
    if-ge v3, v2, :cond_0

    .line 130
    .line 131
    invoke-virtual {v0, v3}, Lbar;->d(I)Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object v4

    .line 135
    check-cast v4, Landroid/view/View;

    .line 136
    .line 137
    invoke-virtual {v0, v3}, Lbar;->g(I)Ljava/lang/Object;

    .line 138
    .line 139
    .line 140
    move-result-object v5

    .line 141
    check-cast v5, Landroid/graphics/Point;

    .line 142
    .line 143
    iget v6, v5, Landroid/graphics/Point;->x:I

    .line 144
    .line 145
    invoke-virtual {v4}, Landroid/view/View;->getLeft()I

    .line 146
    .line 147
    .line 148
    move-result v7

    .line 149
    sub-int/2addr v6, v7

    .line 150
    sub-float v7, v1, p1

    .line 151
    .line 152
    iget v5, v5, Landroid/graphics/Point;->y:I

    .line 153
    .line 154
    invoke-virtual {v4}, Landroid/view/View;->getTop()I

    .line 155
    .line 156
    .line 157
    move-result v8

    .line 158
    sub-int/2addr v5, v8

    .line 159
    int-to-float v6, v6

    .line 160
    mul-float/2addr v6, v7

    .line 161
    invoke-virtual {v4, v6}, Landroid/view/View;->setTranslationX(F)V

    .line 162
    .line 163
    .line 164
    int-to-float v5, v5

    .line 165
    mul-float/2addr v5, v7

    .line 166
    invoke-virtual {v4, v5}, Landroid/view/View;->setTranslationY(F)V

    .line 167
    .line 168
    .line 169
    add-int/lit8 v3, v3, 0x1

    .line 170
    .line 171
    goto :goto_0

    .line 172
    :cond_0
    iget-object p0, p0, Lmzy;->a:Lmus;

    .line 173
    .line 174
    invoke-interface {p0, p1}, Lmus;->z(F)V

    .line 175
    .line 176
    .line 177
    return-void

    .line 178
    :pswitch_4
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 179
    .line 180
    .line 181
    move-result-object p1

    .line 182
    check-cast p1, Ljava/lang/Float;

    .line 183
    .line 184
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 185
    .line 186
    .line 187
    move-result p1

    .line 188
    iget-object p0, p0, Lhth;->a:Ljava/lang/Object;

    .line 189
    .line 190
    invoke-static {p0, p1}, Lotv;->o(Ljava/util/List;F)V

    .line 191
    .line 192
    .line 193
    return-void

    .line 194
    :pswitch_5
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object p1

    .line 198
    check-cast p1, Ljava/lang/Float;

    .line 199
    .line 200
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 201
    .line 202
    .line 203
    iget-object p0, p0, Lhth;->a:Ljava/lang/Object;

    .line 204
    .line 205
    invoke-interface {p0, p1}, Lmnd;->a(Ljava/lang/Object;)V

    .line 206
    .line 207
    .line 208
    return-void

    .line 209
    :pswitch_6
    iget-object p0, p0, Lhth;->a:Ljava/lang/Object;

    .line 210
    .line 211
    check-cast p0, Lvxe;

    .line 212
    .line 213
    iget-object p0, p0, Lvxe;->e:Ljava/lang/Object;

    .line 214
    .line 215
    check-cast p0, Landroid/view/ViewGroup;

    .line 216
    .line 217
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 218
    .line 219
    .line 220
    move-result-object v0

    .line 221
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 222
    .line 223
    .line 224
    move-result-object p1

    .line 225
    check-cast p1, Ljava/lang/Integer;

    .line 226
    .line 227
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 228
    .line 229
    .line 230
    move-result p1

    .line 231
    iput p1, v0, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 232
    .line 233
    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 234
    .line 235
    .line 236
    return-void

    .line 237
    :pswitch_7
    sget v0, Ljkw;->n:I

    .line 238
    .line 239
    iget-object p0, p0, Lhth;->a:Ljava/lang/Object;

    .line 240
    .line 241
    check-cast p0, Landroid/view/View;

    .line 242
    .line 243
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 244
    .line 245
    .line 246
    move-result-object v0

    .line 247
    if-eqz v0, :cond_4

    .line 248
    .line 249
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 250
    .line 251
    .line 252
    move-result-object p1

    .line 253
    check-cast p1, Ljava/lang/Integer;

    .line 254
    .line 255
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 256
    .line 257
    .line 258
    move-result p1

    .line 259
    iput p1, v0, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 260
    .line 261
    invoke-virtual {p0, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 262
    .line 263
    .line 264
    return-void

    .line 265
    :pswitch_8
    sget v0, Ljkw;->n:I

    .line 266
    .line 267
    iget-object p0, p0, Lhth;->a:Ljava/lang/Object;

    .line 268
    .line 269
    check-cast p0, Landroid/view/View;

    .line 270
    .line 271
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 272
    .line 273
    .line 274
    move-result-object v0

    .line 275
    if-eqz v0, :cond_4

    .line 276
    .line 277
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 278
    .line 279
    .line 280
    move-result-object p1

    .line 281
    check-cast p1, Ljava/lang/Integer;

    .line 282
    .line 283
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 284
    .line 285
    .line 286
    move-result p1

    .line 287
    iput p1, v0, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 288
    .line 289
    invoke-virtual {p0, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 290
    .line 291
    .line 292
    return-void

    .line 293
    :pswitch_9
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 294
    .line 295
    .line 296
    move-result-object p1

    .line 297
    check-cast p1, Ljava/lang/Float;

    .line 298
    .line 299
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 300
    .line 301
    .line 302
    move-result p1

    .line 303
    iget-object p0, p0, Lhth;->a:Ljava/lang/Object;

    .line 304
    .line 305
    cmpg-float v0, p1, v1

    .line 306
    .line 307
    if-gtz v0, :cond_1

    .line 308
    .line 309
    move-object v0, p0

    .line 310
    check-cast v0, Libj;

    .line 311
    .line 312
    iget v1, v0, Libj;->a:I

    .line 313
    .line 314
    add-float/2addr p1, p1

    .line 315
    int-to-float v1, v1

    .line 316
    add-float/2addr p1, v5

    .line 317
    mul-float/2addr v1, p1

    .line 318
    iput v1, v0, Libj;->b:F

    .line 319
    .line 320
    goto :goto_1

    .line 321
    :cond_1
    move-object p1, p0

    .line 322
    check-cast p1, Libj;

    .line 323
    .line 324
    iget v0, p1, Libj;->a:I

    .line 325
    .line 326
    int-to-float v0, v0

    .line 327
    iput v0, p1, Libj;->b:F

    .line 328
    .line 329
    :goto_1
    check-cast p0, Libj;

    .line 330
    .line 331
    invoke-virtual {p0}, Libj;->invalidateSelf()V

    .line 332
    .line 333
    .line 334
    return-void

    .line 335
    :pswitch_a
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 336
    .line 337
    .line 338
    move-result-object p1

    .line 339
    check-cast p1, Ljava/lang/Float;

    .line 340
    .line 341
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 342
    .line 343
    .line 344
    move-result p1

    .line 345
    iget-object p0, p0, Lhth;->a:Ljava/lang/Object;

    .line 346
    .line 347
    check-cast p0, Lhyp;

    .line 348
    .line 349
    invoke-virtual {p0, p1}, Lhyp;->H(F)V

    .line 350
    .line 351
    .line 352
    return-void

    .line 353
    :pswitch_b
    iget-object p0, p0, Lhth;->a:Ljava/lang/Object;

    .line 354
    .line 355
    check-cast p0, Lhyh;

    .line 356
    .line 357
    iget-object p1, p0, Lhyh;->b:Landroid/widget/TextView;

    .line 358
    .line 359
    invoke-virtual {p1}, Landroid/widget/TextView;->invalidate()V

    .line 360
    .line 361
    .line 362
    invoke-virtual {p0}, Lhyh;->invalidateSelf()V

    .line 363
    .line 364
    .line 365
    return-void

    .line 366
    :pswitch_c
    iget-object p0, p0, Lhth;->a:Ljava/lang/Object;

    .line 367
    .line 368
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ExtendBackgroundView;

    .line 369
    .line 370
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ExtendBackgroundView;->invalidate()V

    .line 371
    .line 372
    .line 373
    return-void

    .line 374
    :pswitch_d
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getCurrentPlayTime()J

    .line 375
    .line 376
    .line 377
    move-result-wide v0

    .line 378
    iget-object p0, p0, Lhth;->a:Ljava/lang/Object;

    .line 379
    .line 380
    check-cast p0, Lhwv;

    .line 381
    .line 382
    iget-wide v8, p0, Lhwv;->f:J

    .line 383
    .line 384
    sub-long v8, v0, v8

    .line 385
    .line 386
    const-wide/16 v10, 0x0

    .line 387
    .line 388
    cmp-long p1, v8, v10

    .line 389
    .line 390
    if-ltz p1, :cond_2

    .line 391
    .line 392
    const-wide/16 v12, 0x1f4

    .line 393
    .line 394
    cmp-long p1, v8, v12

    .line 395
    .line 396
    if-lez p1, :cond_3

    .line 397
    .line 398
    :cond_2
    move-wide v8, v10

    .line 399
    :cond_3
    iput-wide v0, p0, Lhwv;->f:J

    .line 400
    .line 401
    iget p1, p0, Lhwv;->g:F

    .line 402
    .line 403
    long-to-float v0, v8

    .line 404
    div-float/2addr v0, v6

    .line 405
    iget v1, p0, Lhwv;->e:F

    .line 406
    .line 407
    mul-float/2addr v0, v1

    .line 408
    add-float/2addr p1, v0

    .line 409
    iput p1, p0, Lhwv;->g:F

    .line 410
    .line 411
    iget-object v0, p0, Lhwv;->a:Landroid/graphics/RuntimeShader;

    .line 412
    .line 413
    neg-float v1, p1

    .line 414
    mul-float/2addr v1, v3

    .line 415
    mul-float/2addr p1, v2

    .line 416
    invoke-static {v0, v4, v1, v7, p1}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/RuntimeShader;Ljava/lang/String;FFF)V

    .line 417
    .line 418
    .line 419
    invoke-virtual {p0}, Lhwv;->invalidateSelf()V

    .line 420
    .line 421
    .line 422
    return-void

    .line 423
    :pswitch_e
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getCurrentPlayTime()J

    .line 424
    .line 425
    .line 426
    move-result-wide v0

    .line 427
    long-to-float v0, v0

    .line 428
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getCurrentPlayTime()J

    .line 429
    .line 430
    .line 431
    move-result-wide v8

    .line 432
    neg-long v8, v8

    .line 433
    iget-object p0, p0, Lhth;->a:Ljava/lang/Object;

    .line 434
    .line 435
    check-cast p0, Lhwt;

    .line 436
    .line 437
    iget-object p1, p0, Lhwt;->a:Landroid/graphics/RuntimeShader;

    .line 438
    .line 439
    long-to-float v1, v8

    .line 440
    div-float/2addr v1, v6

    .line 441
    mul-float/2addr v1, v3

    .line 442
    div-float/2addr v0, v6

    .line 443
    mul-float/2addr v0, v2

    .line 444
    invoke-static {p1, v4, v1, v7, v0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/RuntimeShader;Ljava/lang/String;FFF)V

    .line 445
    .line 446
    .line 447
    invoke-virtual {p0}, Lhwt;->invalidateSelf()V

    .line 448
    .line 449
    .line 450
    goto :goto_2

    .line 451
    :pswitch_f
    iget-object p0, p0, Lhth;->a:Ljava/lang/Object;

    .line 452
    .line 453
    check-cast p0, Lhws;

    .line 454
    .line 455
    invoke-virtual {p0}, Lhws;->getBounds()Landroid/graphics/Rect;

    .line 456
    .line 457
    .line 458
    move-result-object v0

    .line 459
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 460
    .line 461
    .line 462
    move-result v0

    .line 463
    int-to-float v0, v0

    .line 464
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 465
    .line 466
    .line 467
    move-result-object p1

    .line 468
    check-cast p1, Ljava/lang/Float;

    .line 469
    .line 470
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 471
    .line 472
    .line 473
    move-result p1

    .line 474
    add-float/2addr p1, p1

    .line 475
    new-instance v1, Landroid/graphics/Matrix;

    .line 476
    .line 477
    invoke-direct {v1}, Landroid/graphics/Matrix;-><init>()V

    .line 478
    .line 479
    .line 480
    add-float/2addr p1, v5

    .line 481
    mul-float/2addr v0, p1

    .line 482
    invoke-virtual {v1, v0, v7}, Landroid/graphics/Matrix;->setTranslate(FF)V

    .line 483
    .line 484
    .line 485
    iget-object p1, p0, Lhws;->d:Landroid/graphics/LinearGradient;

    .line 486
    .line 487
    invoke-virtual {p1, v1}, Landroid/graphics/LinearGradient;->setLocalMatrix(Landroid/graphics/Matrix;)V

    .line 488
    .line 489
    .line 490
    invoke-virtual {p0}, Lhws;->invalidateSelf()V

    .line 491
    .line 492
    .line 493
    goto :goto_2

    .line 494
    :pswitch_10
    iget-object p0, p0, Lhth;->a:Ljava/lang/Object;

    .line 495
    .line 496
    check-cast p0, Lhub;

    .line 497
    .line 498
    invoke-virtual {p0}, Lhub;->invalidateSelf()V

    .line 499
    .line 500
    .line 501
    goto :goto_2

    .line 502
    :pswitch_11
    sget v0, Lhtt;->z:I

    .line 503
    .line 504
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 505
    .line 506
    .line 507
    move-result-object v0

    .line 508
    check-cast v0, Ljava/lang/Integer;

    .line 509
    .line 510
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 511
    .line 512
    .line 513
    move-result v0

    .line 514
    iget-object p0, p0, Lhth;->a:Ljava/lang/Object;

    .line 515
    .line 516
    check-cast p0, Lcom/google/android/material/button/MaterialButton;

    .line 517
    .line 518
    invoke-virtual {p0, v0}, Lcom/google/android/material/button/MaterialButton;->setTextColor(I)V

    .line 519
    .line 520
    .line 521
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 522
    .line 523
    .line 524
    move-result-object p1

    .line 525
    check-cast p1, Ljava/lang/Integer;

    .line 526
    .line 527
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 528
    .line 529
    .line 530
    move-result p1

    .line 531
    invoke-static {p1}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    .line 532
    .line 533
    .line 534
    move-result-object p1

    .line 535
    invoke-virtual {p0, p1}, Lcom/google/android/material/button/MaterialButton;->r(Landroid/content/res/ColorStateList;)V

    .line 536
    .line 537
    .line 538
    goto :goto_2

    .line 539
    :pswitch_12
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedFraction()F

    .line 540
    .line 541
    .line 542
    move-result p1

    .line 543
    iget-object p0, p0, Lhth;->a:Ljava/lang/Object;

    .line 544
    .line 545
    check-cast p0, Lhsn;

    .line 546
    .line 547
    invoke-virtual {p0, p1}, Lhsn;->x(F)V

    .line 548
    .line 549
    .line 550
    goto :goto_2

    .line 551
    :pswitch_13
    sget v0, Lhtt;->z:I

    .line 552
    .line 553
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 554
    .line 555
    .line 556
    move-result-object p1

    .line 557
    check-cast p1, Ljava/lang/Integer;

    .line 558
    .line 559
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 560
    .line 561
    .line 562
    move-result p1

    .line 563
    invoke-static {p1}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    .line 564
    .line 565
    .line 566
    move-result-object p1

    .line 567
    iget-object p0, p0, Lhth;->a:Ljava/lang/Object;

    .line 568
    .line 569
    check-cast p0, Lcom/google/android/material/button/MaterialButton;

    .line 570
    .line 571
    invoke-virtual {p0, p1}, Lcom/google/android/material/button/MaterialButton;->z(Landroid/content/res/ColorStateList;)V

    .line 572
    .line 573
    .line 574
    :cond_4
    :goto_2
    return-void

    .line 575
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
