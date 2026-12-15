.class public final Lmd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/animation/ValueAnimator$AnimatorUpdateListener;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lmd;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lmd;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I[B)V
    .locals 0

    .line 9
    iput p2, p0, Lmd;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmd;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onAnimationUpdate(Landroid/animation/ValueAnimator;)V
    .locals 4

    .line 1
    iget v0, p0, Lmd;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0x21

    .line 4
    .line 5
    const/high16 v2, 0x437f0000    # 255.0f

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lmd;->a:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p0, Lhqs;

    .line 14
    .line 15
    iget-object p0, p0, Lhqs;->h:Landroid/view/View;

    .line 16
    .line 17
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    if-eqz v0, :cond_4

    .line 22
    .line 23
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    check-cast p1, Ljava/lang/Integer;

    .line 28
    .line 29
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 30
    .line 31
    .line 32
    move-result p1

    .line 33
    iput p1, v0, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 34
    .line 35
    invoke-virtual {p0, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    if-eqz p0, :cond_4

    .line 43
    .line 44
    iget p1, v0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 45
    .line 46
    iget v0, v0, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 47
    .line 48
    invoke-virtual {p0, v3, v3, p1, v0}, Landroid/graphics/drawable/Drawable;->setBounds(IIII)V

    .line 49
    .line 50
    .line 51
    return-void

    .line 52
    :pswitch_0
    iget-object p0, p0, Lmd;->a:Ljava/lang/Object;

    .line 53
    .line 54
    check-cast p0, Lhqs;

    .line 55
    .line 56
    iget-object p0, p0, Lhqs;->h:Landroid/view/View;

    .line 57
    .line 58
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    if-eqz v0, :cond_4

    .line 63
    .line 64
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object p1

    .line 68
    check-cast p1, Ljava/lang/Integer;

    .line 69
    .line 70
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 71
    .line 72
    .line 73
    move-result p1

    .line 74
    iput p1, v0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 75
    .line 76
    invoke-virtual {p0, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    if-eqz p0, :cond_4

    .line 84
    .line 85
    iget p1, v0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 86
    .line 87
    iget v0, v0, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 88
    .line 89
    invoke-virtual {p0, v3, v3, p1, v0}, Landroid/graphics/drawable/Drawable;->setBounds(IIII)V

    .line 90
    .line 91
    .line 92
    return-void

    .line 93
    :pswitch_1
    iget-object p0, p0, Lmd;->a:Ljava/lang/Object;

    .line 94
    .line 95
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;

    .line 96
    .line 97
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->b:Landroid/view/ViewGroup;

    .line 98
    .line 99
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object p1

    .line 103
    check-cast p1, Ljava/lang/Integer;

    .line 104
    .line 105
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 106
    .line 107
    .line 108
    move-result p1

    .line 109
    invoke-static {p0, p1}, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->k(Landroid/view/View;I)V

    .line 110
    .line 111
    .line 112
    return-void

    .line 113
    :pswitch_2
    iget-object p0, p0, Lmd;->a:Ljava/lang/Object;

    .line 114
    .line 115
    check-cast p0, Lgqk;

    .line 116
    .line 117
    iget-object p0, p0, Lgqk;->e:Landroid/view/View;

    .line 118
    .line 119
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object p1

    .line 127
    check-cast p1, Ljava/lang/Integer;

    .line 128
    .line 129
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 130
    .line 131
    .line 132
    move-result p1

    .line 133
    iput p1, v0, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 134
    .line 135
    invoke-virtual {p0, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 136
    .line 137
    .line 138
    return-void

    .line 139
    :pswitch_3
    iget-object p0, p0, Lmd;->a:Ljava/lang/Object;

    .line 140
    .line 141
    check-cast p0, Lgqk;

    .line 142
    .line 143
    iget-object p0, p0, Lgqk;->e:Landroid/view/View;

    .line 144
    .line 145
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object p1

    .line 153
    check-cast p1, Ljava/lang/Integer;

    .line 154
    .line 155
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 156
    .line 157
    .line 158
    move-result p1

    .line 159
    iput p1, v0, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 160
    .line 161
    invoke-virtual {p0, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 162
    .line 163
    .line 164
    return-void

    .line 165
    :pswitch_4
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    move-result-object p1

    .line 169
    check-cast p1, Ljava/lang/Float;

    .line 170
    .line 171
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 172
    .line 173
    .line 174
    move-result p1

    .line 175
    iget-object p0, p0, Lmd;->a:Ljava/lang/Object;

    .line 176
    .line 177
    check-cast p0, Loxc;

    .line 178
    .line 179
    invoke-virtual {p0, p1}, Loxc;->a(F)V

    .line 180
    .line 181
    .line 182
    return-void

    .line 183
    :pswitch_5
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    move-result-object p1

    .line 187
    check-cast p1, Ljava/lang/Integer;

    .line 188
    .line 189
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 190
    .line 191
    .line 192
    move-result p1

    .line 193
    iget-object p0, p0, Lmd;->a:Ljava/lang/Object;

    .line 194
    .line 195
    check-cast p0, Lggp;

    .line 196
    .line 197
    iget-object p0, p0, Lggp;->b:Landroid/graphics/drawable/GradientDrawable;

    .line 198
    .line 199
    invoke-virtual {p0, p1}, Landroid/graphics/drawable/GradientDrawable;->setAlpha(I)V

    .line 200
    .line 201
    .line 202
    return-void

    .line 203
    :pswitch_6
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 204
    .line 205
    .line 206
    move-result-object p1

    .line 207
    check-cast p1, Ljava/lang/Float;

    .line 208
    .line 209
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 210
    .line 211
    .line 212
    move-result p1

    .line 213
    iget-object p0, p0, Lmd;->a:Ljava/lang/Object;

    .line 214
    .line 215
    check-cast p0, Lfmb;

    .line 216
    .line 217
    iput p1, p0, Lfmb;->m:F

    .line 218
    .line 219
    const-string v0, "in_gradient_alpha"

    .line 220
    .line 221
    invoke-virtual {p0, v0, p1}, Lfmb;->setFloatUniform(Ljava/lang/String;F)V

    .line 222
    .line 223
    .line 224
    return-void

    .line 225
    :pswitch_7
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 226
    .line 227
    .line 228
    move-result-object p1

    .line 229
    check-cast p1, Ljava/lang/Float;

    .line 230
    .line 231
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 232
    .line 233
    .line 234
    move-result p1

    .line 235
    iget-object p0, p0, Lmd;->a:Ljava/lang/Object;

    .line 236
    .line 237
    check-cast p0, Lfgp;

    .line 238
    .line 239
    iget-object p0, p0, Lfgp;->G:Lfgn;

    .line 240
    .line 241
    if-eqz p0, :cond_4

    .line 242
    .line 243
    invoke-virtual {p0, p1}, Lfgn;->a(F)V

    .line 244
    .line 245
    .line 246
    return-void

    .line 247
    :pswitch_8
    sget-object v0, Lfgp;->a:Lxhg;

    .line 248
    .line 249
    iget-object p0, p0, Lmd;->a:Ljava/lang/Object;

    .line 250
    .line 251
    if-eqz p0, :cond_4

    .line 252
    .line 253
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    move-result-object p1

    .line 257
    check-cast p1, Ljava/lang/Float;

    .line 258
    .line 259
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 260
    .line 261
    .line 262
    move-result p1

    .line 263
    check-cast p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 264
    .line 265
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->c(F)V

    .line 266
    .line 267
    .line 268
    return-void

    .line 269
    :pswitch_9
    sget-object v0, Lfgp;->a:Lxhg;

    .line 270
    .line 271
    iget-object p0, p0, Lmd;->a:Ljava/lang/Object;

    .line 272
    .line 273
    if-eqz p0, :cond_4

    .line 274
    .line 275
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 276
    .line 277
    .line 278
    move-result-object p1

    .line 279
    check-cast p1, Ljava/lang/Float;

    .line 280
    .line 281
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 282
    .line 283
    .line 284
    move-result p1

    .line 285
    check-cast p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 286
    .line 287
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->c(F)V

    .line 288
    .line 289
    .line 290
    return-void

    .line 291
    :pswitch_a
    sget-object v0, Lfgp;->a:Lxhg;

    .line 292
    .line 293
    iget-object p0, p0, Lmd;->a:Ljava/lang/Object;

    .line 294
    .line 295
    if-eqz p0, :cond_4

    .line 296
    .line 297
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 298
    .line 299
    .line 300
    move-result-object p1

    .line 301
    check-cast p1, Ljava/lang/Float;

    .line 302
    .line 303
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 304
    .line 305
    .line 306
    move-result p1

    .line 307
    check-cast p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 308
    .line 309
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->c(F)V

    .line 310
    .line 311
    .line 312
    return-void

    .line 313
    :pswitch_b
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 314
    .line 315
    .line 316
    move-result-object p1

    .line 317
    check-cast p1, Ljava/lang/Float;

    .line 318
    .line 319
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 320
    .line 321
    .line 322
    move-result p1

    .line 323
    mul-float/2addr p1, v2

    .line 324
    iget-object p0, p0, Lmd;->a:Ljava/lang/Object;

    .line 325
    .line 326
    invoke-static {p1}, Ljava/lang/Math;->round(F)I

    .line 327
    .line 328
    .line 329
    move-result p1

    .line 330
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 331
    .line 332
    if-lt v0, v1, :cond_0

    .line 333
    .line 334
    move-object v0, p0

    .line 335
    check-cast v0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 336
    .line 337
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->d:Lhwv;

    .line 338
    .line 339
    if-eqz v0, :cond_0

    .line 340
    .line 341
    invoke-virtual {v0, p1}, Lhwv;->setAlpha(I)V

    .line 342
    .line 343
    .line 344
    :cond_0
    check-cast p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 345
    .line 346
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->invalidate()V

    .line 347
    .line 348
    .line 349
    return-void

    .line 350
    :pswitch_c
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 351
    .line 352
    .line 353
    move-result-object p1

    .line 354
    check-cast p1, Ljava/lang/Float;

    .line 355
    .line 356
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 357
    .line 358
    .line 359
    move-result p1

    .line 360
    iget-object p0, p0, Lmd;->a:Ljava/lang/Object;

    .line 361
    .line 362
    check-cast p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 363
    .line 364
    iget v0, p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->i:F

    .line 365
    .line 366
    iget v2, p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->j:F

    .line 367
    .line 368
    sub-float/2addr v2, v0

    .line 369
    mul-float/2addr v2, p1

    .line 370
    add-float/2addr v0, v2

    .line 371
    iput v0, p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->g:F

    .line 372
    .line 373
    invoke-static {v0}, Ljava/lang/Math;->round(F)I

    .line 374
    .line 375
    .line 376
    move-result v0

    .line 377
    iput v0, p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->h:I

    .line 378
    .line 379
    iget v0, p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->l:F

    .line 380
    .line 381
    iget v2, p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->m:F

    .line 382
    .line 383
    sub-float/2addr v2, v0

    .line 384
    mul-float/2addr p1, v2

    .line 385
    add-float/2addr v0, p1

    .line 386
    iput v0, p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->k:F

    .line 387
    .line 388
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 389
    .line 390
    if-lt p1, v1, :cond_1

    .line 391
    .line 392
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->e:Lhwv;

    .line 393
    .line 394
    if-eqz p1, :cond_1

    .line 395
    .line 396
    iget v0, p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->h:I

    .line 397
    .line 398
    invoke-virtual {p1, v0}, Lhwv;->g(I)V

    .line 399
    .line 400
    .line 401
    iget v0, p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->k:F

    .line 402
    .line 403
    invoke-virtual {p1, v0}, Lhwv;->f(F)V

    .line 404
    .line 405
    .line 406
    :cond_1
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->invalidate()V

    .line 407
    .line 408
    .line 409
    return-void

    .line 410
    :pswitch_d
    iget-object p0, p0, Lmd;->a:Ljava/lang/Object;

    .line 411
    .line 412
    check-cast p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 413
    .line 414
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->invalidate()V

    .line 415
    .line 416
    .line 417
    goto :goto_0

    .line 418
    :pswitch_e
    iget-object p0, p0, Lmd;->a:Ljava/lang/Object;

    .line 419
    .line 420
    check-cast p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 421
    .line 422
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->invalidate()V

    .line 423
    .line 424
    .line 425
    goto :goto_0

    .line 426
    :pswitch_f
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 427
    .line 428
    .line 429
    move-result-object p1

    .line 430
    check-cast p1, Ljava/lang/Float;

    .line 431
    .line 432
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 433
    .line 434
    .line 435
    move-result p1

    .line 436
    iget-object p0, p0, Lmd;->a:Ljava/lang/Object;

    .line 437
    .line 438
    check-cast p0, Leyu;

    .line 439
    .line 440
    iget-boolean v0, p0, Leyu;->a:Z

    .line 441
    .line 442
    if-nez v0, :cond_2

    .line 443
    .line 444
    const/high16 v0, 0x3f800000    # 1.0f

    .line 445
    .line 446
    sub-float p1, v0, p1

    .line 447
    .line 448
    :cond_2
    invoke-virtual {p0, p1}, Leyu;->a(F)V

    .line 449
    .line 450
    .line 451
    goto :goto_0

    .line 452
    :pswitch_10
    iget-object p0, p0, Lmd;->a:Ljava/lang/Object;

    .line 453
    .line 454
    check-cast p0, Lden;

    .line 455
    .line 456
    invoke-virtual {p0}, Lden;->r()Z

    .line 457
    .line 458
    .line 459
    move-result p1

    .line 460
    if-eqz p1, :cond_3

    .line 461
    .line 462
    invoke-virtual {p0}, Lden;->invalidateSelf()V

    .line 463
    .line 464
    .line 465
    goto :goto_0

    .line 466
    :cond_3
    iget-object p1, p0, Lden;->l:Ldig;

    .line 467
    .line 468
    if-eqz p1, :cond_4

    .line 469
    .line 470
    iget-object p0, p0, Lden;->b:Ldkh;

    .line 471
    .line 472
    invoke-virtual {p0}, Ldkh;->c()F

    .line 473
    .line 474
    .line 475
    move-result p0

    .line 476
    invoke-virtual {p1, p0}, Ldif;->m(F)V

    .line 477
    .line 478
    .line 479
    goto :goto_0

    .line 480
    :pswitch_11
    iget-object p0, p0, Lmd;->a:Ljava/lang/Object;

    .line 481
    .line 482
    check-cast p0, Lacjv;

    .line 483
    .line 484
    iget-object p0, p0, Lacjv;->a:Ljava/lang/Object;

    .line 485
    .line 486
    check-cast p0, Ldn;

    .line 487
    .line 488
    iget-object p0, p0, Ldn;->c:Landroid/support/v7/widget/ActionBarContainer;

    .line 489
    .line 490
    invoke-virtual {p0}, Landroid/support/v7/widget/ActionBarContainer;->getParent()Landroid/view/ViewParent;

    .line 491
    .line 492
    .line 493
    move-result-object p0

    .line 494
    check-cast p0, Landroid/view/View;

    .line 495
    .line 496
    invoke-virtual {p0}, Landroid/view/View;->invalidate()V

    .line 497
    .line 498
    .line 499
    goto :goto_0

    .line 500
    :pswitch_12
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 501
    .line 502
    .line 503
    move-result-object p1

    .line 504
    check-cast p1, Ljava/lang/Float;

    .line 505
    .line 506
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 507
    .line 508
    .line 509
    move-result p1

    .line 510
    mul-float/2addr p1, v2

    .line 511
    iget-object p0, p0, Lmd;->a:Ljava/lang/Object;

    .line 512
    .line 513
    check-cast p0, Liv;

    .line 514
    .line 515
    iget-object v0, p0, Liv;->b:Landroid/graphics/drawable/StateListDrawable;

    .line 516
    .line 517
    float-to-int p1, p1

    .line 518
    invoke-virtual {v0, p1}, Landroid/graphics/drawable/StateListDrawable;->setAlpha(I)V

    .line 519
    .line 520
    .line 521
    iget-object v0, p0, Liv;->c:Landroid/graphics/drawable/Drawable;

    .line 522
    .line 523
    invoke-virtual {v0, p1}, Landroid/graphics/drawable/Drawable;->setAlpha(I)V

    .line 524
    .line 525
    .line 526
    invoke-virtual {p0}, Liv;->e()V

    .line 527
    .line 528
    .line 529
    goto :goto_0

    .line 530
    :pswitch_13
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedFraction()F

    .line 531
    .line 532
    .line 533
    move-result p1

    .line 534
    iget-object p0, p0, Lmd;->a:Ljava/lang/Object;

    .line 535
    .line 536
    check-cast p0, Lme;

    .line 537
    .line 538
    iput p1, p0, Lme;->p:F

    .line 539
    .line 540
    :cond_4
    :goto_0
    return-void

    .line 541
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
