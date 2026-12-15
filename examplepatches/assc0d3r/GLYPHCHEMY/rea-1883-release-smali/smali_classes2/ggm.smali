.class public final synthetic Lggm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/animation/ValueAnimator$AnimatorUpdateListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcmg;Lcmf;I)V
    .locals 0

    .line 1
    iput p3, p0, Lggm;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lggm;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p1, p0, Lggm;->a:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 11
    iput p3, p0, Lggm;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lggm;->a:Ljava/lang/Object;

    iput-object p2, p0, Lggm;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 12
    iput p3, p0, Lggm;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lggm;->b:Ljava/lang/Object;

    iput-object p2, p0, Lggm;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onAnimationUpdate(Landroid/animation/ValueAnimator;)V
    .locals 4

    .line 1
    iget v0, p0, Lggm;->$cid:I

    .line 2
    .line 3
    const-string v1, "null cannot be cast to non-null type kotlin.Float"

    .line 4
    .line 5
    const-string v2, "it"

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    iget-object p1, p0, Lggm;->b:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p1, Lwau;

    .line 14
    .line 15
    const/4 v0, 0x1

    .line 16
    invoke-virtual {p1, v0}, Lwau;->c(Z)Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-eqz v0, :cond_4

    .line 21
    .line 22
    iget p1, p1, Lwau;->m:I

    .line 23
    .line 24
    if-eqz p1, :cond_4

    .line 25
    .line 26
    iget-object p0, p0, Lggm;->a:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast p0, Lwbi;

    .line 29
    .line 30
    invoke-virtual {p0}, Lwbi;->isVisible()Z

    .line 31
    .line 32
    .line 33
    move-result p1

    .line 34
    if-eqz p1, :cond_4

    .line 35
    .line 36
    invoke-virtual {p0}, Lwbi;->invalidateSelf()V

    .line 37
    .line 38
    .line 39
    return-void

    .line 40
    :pswitch_0
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    check-cast p1, Ljava/lang/Float;

    .line 45
    .line 46
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 47
    .line 48
    .line 49
    move-result p1

    .line 50
    iget-object v0, p0, Lggm;->a:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast v0, Lwcw;

    .line 53
    .line 54
    invoke-virtual {v0, p1}, Lwcw;->J(F)V

    .line 55
    .line 56
    .line 57
    iget-object p0, p0, Lggm;->b:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast p0, Lcom/google/android/material/appbar/AppBarLayout;

    .line 60
    .line 61
    iget-object v0, p0, Lcom/google/android/material/appbar/AppBarLayout;->i:Landroid/graphics/drawable/Drawable;

    .line 62
    .line 63
    instance-of v1, v0, Lwcw;

    .line 64
    .line 65
    if-eqz v1, :cond_0

    .line 66
    .line 67
    check-cast v0, Lwcw;

    .line 68
    .line 69
    invoke-virtual {v0, p1}, Lwcw;->J(F)V

    .line 70
    .line 71
    .line 72
    :cond_0
    iget-object p1, p0, Lcom/google/android/material/appbar/AppBarLayout;->f:Ljava/util/List;

    .line 73
    .line 74
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 79
    .line 80
    .line 81
    move-result v0

    .line 82
    if-eqz v0, :cond_1

    .line 83
    .line 84
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    check-cast v0, Lvul;

    .line 89
    .line 90
    invoke-interface {v0}, Lvul;->a()V

    .line 91
    .line 92
    .line 93
    goto :goto_0

    .line 94
    :cond_1
    iget-object p0, p0, Lcom/google/android/material/appbar/AppBarLayout;->g:Ljava/util/LinkedHashSet;

    .line 95
    .line 96
    invoke-virtual {p0}, Ljava/util/LinkedHashSet;->iterator()Ljava/util/Iterator;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 101
    .line 102
    .line 103
    move-result p1

    .line 104
    if-eqz p1, :cond_4

    .line 105
    .line 106
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    check-cast p1, Lvum;

    .line 111
    .line 112
    invoke-virtual {p1}, Lvum;->a()V

    .line 113
    .line 114
    .line 115
    goto :goto_1

    .line 116
    :pswitch_1
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object p1

    .line 120
    check-cast p1, Ljava/lang/Integer;

    .line 121
    .line 122
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 123
    .line 124
    .line 125
    move-result p1

    .line 126
    iget-object v0, p0, Lggm;->b:Ljava/lang/Object;

    .line 127
    .line 128
    iget-object p0, p0, Lggm;->a:Ljava/lang/Object;

    .line 129
    .line 130
    check-cast p0, Ltpw;

    .line 131
    .line 132
    check-cast v0, Landroid/view/View;

    .line 133
    .line 134
    invoke-virtual {p0, v0, p1}, Ltpw;->f(Landroid/view/View;I)V

    .line 135
    .line 136
    .line 137
    return-void

    .line 138
    :pswitch_2
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    move-result-object p1

    .line 142
    check-cast p1, Ljava/lang/Integer;

    .line 143
    .line 144
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 145
    .line 146
    .line 147
    move-result p1

    .line 148
    iget-object v0, p0, Lggm;->b:Ljava/lang/Object;

    .line 149
    .line 150
    iget-object p0, p0, Lggm;->a:Ljava/lang/Object;

    .line 151
    .line 152
    check-cast p0, Ltpw;

    .line 153
    .line 154
    check-cast v0, Landroid/view/View;

    .line 155
    .line 156
    invoke-virtual {p0, v0, p1}, Ltpw;->f(Landroid/view/View;I)V

    .line 157
    .line 158
    .line 159
    return-void

    .line 160
    :pswitch_3
    iget-object v0, p0, Lggm;->a:Ljava/lang/Object;

    .line 161
    .line 162
    check-cast v0, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 163
    .line 164
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->l:Lnog;

    .line 165
    .line 166
    iget-object p0, p0, Lggm;->b:Ljava/lang/Object;

    .line 167
    .line 168
    if-ne v1, p0, :cond_4

    .line 169
    .line 170
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 171
    .line 172
    .line 173
    move-result-object p1

    .line 174
    check-cast p1, Ljava/lang/Float;

    .line 175
    .line 176
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 177
    .line 178
    .line 179
    move-result p1

    .line 180
    check-cast p0, Lnog;

    .line 181
    .line 182
    invoke-virtual {p0, p1}, Lnog;->b(F)V

    .line 183
    .line 184
    .line 185
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->invalidate()V

    .line 186
    .line 187
    .line 188
    return-void

    .line 189
    :pswitch_4
    sget p1, Lnoo;->a:I

    .line 190
    .line 191
    iget-object p1, p0, Lggm;->b:Ljava/lang/Object;

    .line 192
    .line 193
    check-cast p1, Landroid/animation/ValueAnimator;

    .line 194
    .line 195
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 196
    .line 197
    .line 198
    move-result-object p1

    .line 199
    check-cast p1, Ljava/lang/Float;

    .line 200
    .line 201
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 202
    .line 203
    .line 204
    move-result p1

    .line 205
    iget-object p0, p0, Lggm;->a:Ljava/lang/Object;

    .line 206
    .line 207
    move-object v0, p0

    .line 208
    check-cast v0, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 209
    .line 210
    iget v0, v0, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->p:F

    .line 211
    .line 212
    const/high16 v1, 0x3f000000    # 0.5f

    .line 213
    .line 214
    cmpl-float v0, v0, v1

    .line 215
    .line 216
    if-lez v0, :cond_2

    .line 217
    .line 218
    neg-float p1, p1

    .line 219
    :cond_2
    check-cast p0, Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;

    .line 220
    .line 221
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;->setTranslationY(F)V

    .line 222
    .line 223
    .line 224
    return-void

    .line 225
    :pswitch_5
    new-instance v0, Lmap;

    .line 226
    .line 227
    const/16 v1, 0x8

    .line 228
    .line 229
    invoke-direct {v0, p1, v1}, Lmap;-><init>(Ljava/lang/Object;I)V

    .line 230
    .line 231
    .line 232
    iget-object p1, p0, Lggm;->b:Ljava/lang/Object;

    .line 233
    .line 234
    iget-object p0, p0, Lggm;->a:Ljava/lang/Object;

    .line 235
    .line 236
    check-cast p1, Landroid/view/View;

    .line 237
    .line 238
    invoke-interface {p0, p1, v0, v3}, Lqxf;->x(Landroid/view/View;Ljava/util/function/Consumer;Z)V

    .line 239
    .line 240
    .line 241
    return-void

    .line 242
    :pswitch_6
    iget-object p1, p0, Lggm;->b:Ljava/lang/Object;

    .line 243
    .line 244
    check-cast p1, Landroid/animation/ValueAnimator;

    .line 245
    .line 246
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 247
    .line 248
    .line 249
    move-result-object p1

    .line 250
    check-cast p1, Ljava/lang/Integer;

    .line 251
    .line 252
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 253
    .line 254
    .line 255
    move-result p1

    .line 256
    iget-object p0, p0, Lggm;->a:Ljava/lang/Object;

    .line 257
    .line 258
    move-object v0, p0

    .line 259
    check-cast v0, Lnas;

    .line 260
    .line 261
    iget-object v1, v0, Lnas;->a:Loxc;

    .line 262
    .line 263
    invoke-virtual {v1, p1}, Loxc;->setAlpha(I)V

    .line 264
    .line 265
    .line 266
    const/16 v1, 0x80

    .line 267
    .line 268
    if-ge p1, v1, :cond_4

    .line 269
    .line 270
    iget p1, v0, Lnas;->e:I

    .line 271
    .line 272
    const/16 v1, 0xff

    .line 273
    .line 274
    if-ge p1, v1, :cond_4

    .line 275
    .line 276
    iget-object p1, v0, Lnas;->c:Lbwe;

    .line 277
    .line 278
    if-eqz p1, :cond_3

    .line 279
    .line 280
    iget-boolean p1, p1, Lbvz;->q:Z

    .line 281
    .line 282
    if-nez p1, :cond_4

    .line 283
    .line 284
    :cond_3
    new-instance p1, Lmvn;

    .line 285
    .line 286
    const/16 v2, 0x14

    .line 287
    .line 288
    invoke-direct {p1, p0, v2}, Lmvn;-><init>(Ljava/lang/Object;I)V

    .line 289
    .line 290
    .line 291
    invoke-virtual {v0, v3, v1, p1}, Lnas;->a(IILjava/lang/Runnable;)Lbwe;

    .line 292
    .line 293
    .line 294
    move-result-object p0

    .line 295
    iput-object p0, v0, Lnas;->c:Lbwe;

    .line 296
    .line 297
    iget-object p0, v0, Lnas;->c:Lbwe;

    .line 298
    .line 299
    invoke-virtual {p0}, Lbvz;->j()V

    .line 300
    .line 301
    .line 302
    return-void

    .line 303
    :pswitch_7
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 304
    .line 305
    .line 306
    iget-object p1, p0, Lggm;->b:Ljava/lang/Object;

    .line 307
    .line 308
    check-cast p1, Landroid/animation/ValueAnimator;

    .line 309
    .line 310
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 311
    .line 312
    .line 313
    move-result-object p1

    .line 314
    invoke-static {p1, v1}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 315
    .line 316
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
    iget-object p0, p0, Lggm;->a:Ljava/lang/Object;

    .line 324
    .line 325
    check-cast p0, Lkzy;

    .line 326
    .line 327
    iput p1, p0, Lkzy;->f:F

    .line 328
    .line 329
    return-void

    .line 330
    :pswitch_8
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 331
    .line 332
    .line 333
    iget-object p1, p0, Lggm;->b:Ljava/lang/Object;

    .line 334
    .line 335
    check-cast p1, Landroid/animation/ValueAnimator;

    .line 336
    .line 337
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 338
    .line 339
    .line 340
    move-result-object p1

    .line 341
    invoke-static {p1, v1}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 342
    .line 343
    .line 344
    check-cast p1, Ljava/lang/Float;

    .line 345
    .line 346
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 347
    .line 348
    .line 349
    move-result p1

    .line 350
    iget-object p0, p0, Lggm;->a:Ljava/lang/Object;

    .line 351
    .line 352
    check-cast p0, Lkzy;

    .line 353
    .line 354
    iput p1, p0, Lkzy;->g:F

    .line 355
    .line 356
    goto :goto_2

    .line 357
    :pswitch_9
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 358
    .line 359
    .line 360
    iget-object p1, p0, Lggm;->b:Ljava/lang/Object;

    .line 361
    .line 362
    check-cast p1, Landroid/animation/ValueAnimator;

    .line 363
    .line 364
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 365
    .line 366
    .line 367
    move-result-object p1

    .line 368
    invoke-static {p1, v1}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 369
    .line 370
    .line 371
    check-cast p1, Ljava/lang/Float;

    .line 372
    .line 373
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 374
    .line 375
    .line 376
    move-result p1

    .line 377
    iget-object p0, p0, Lggm;->a:Ljava/lang/Object;

    .line 378
    .line 379
    check-cast p0, Lcom/google/android/apps/search/assistant/surfaces/voice/ui/speakables/Wiggle;

    .line 380
    .line 381
    invoke-virtual {p0, p1}, Lcom/google/android/apps/search/assistant/surfaces/voice/ui/speakables/Wiggle;->b(F)V

    .line 382
    .line 383
    .line 384
    goto :goto_2

    .line 385
    :pswitch_a
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 386
    .line 387
    .line 388
    move-result-object p1

    .line 389
    check-cast p1, Ljava/lang/Integer;

    .line 390
    .line 391
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 392
    .line 393
    .line 394
    move-result p1

    .line 395
    iget-object v0, p0, Lggm;->b:Ljava/lang/Object;

    .line 396
    .line 397
    check-cast v0, Landroid/view/ViewGroup$LayoutParams;

    .line 398
    .line 399
    iput p1, v0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 400
    .line 401
    iget-object p0, p0, Lggm;->a:Ljava/lang/Object;

    .line 402
    .line 403
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/expression/header/StartElementScrollBehavior;

    .line 404
    .line 405
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/expression/header/StartElementScrollBehavior;->d:Landroid/view/View;

    .line 406
    .line 407
    if-eqz p0, :cond_4

    .line 408
    .line 409
    invoke-virtual {p0, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 410
    .line 411
    .line 412
    goto :goto_2

    .line 413
    :pswitch_b
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 414
    .line 415
    .line 416
    move-result-object p1

    .line 417
    check-cast p1, Ljava/lang/Float;

    .line 418
    .line 419
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 420
    .line 421
    .line 422
    move-result p1

    .line 423
    iget-object v0, p0, Lggm;->b:Ljava/lang/Object;

    .line 424
    .line 425
    check-cast v0, Lcmf;

    .line 426
    .line 427
    invoke-static {p1, v0}, Lcmg;->g(FLcmf;)V

    .line 428
    .line 429
    .line 430
    iget-object p0, p0, Lggm;->a:Ljava/lang/Object;

    .line 431
    .line 432
    check-cast p0, Lcmg;

    .line 433
    .line 434
    invoke-virtual {p0, p1, v0, v3}, Lcmg;->a(FLcmf;Z)V

    .line 435
    .line 436
    .line 437
    invoke-virtual {p0}, Lcmg;->invalidateSelf()V

    .line 438
    .line 439
    .line 440
    goto :goto_2

    .line 441
    :pswitch_c
    iget-object p1, p0, Lggm;->b:Ljava/lang/Object;

    .line 442
    .line 443
    check-cast p1, Landroid/animation/ValueAnimator;

    .line 444
    .line 445
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 446
    .line 447
    .line 448
    move-result-object p1

    .line 449
    check-cast p1, Ljava/lang/Integer;

    .line 450
    .line 451
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 452
    .line 453
    .line 454
    move-result p1

    .line 455
    iget-object p0, p0, Lggm;->a:Ljava/lang/Object;

    .line 456
    .line 457
    check-cast p0, Lggp;

    .line 458
    .line 459
    iget-object p0, p0, Lggp;->a:Loxc;

    .line 460
    .line 461
    invoke-virtual {p0, p1}, Loxc;->setAlpha(I)V

    .line 462
    .line 463
    .line 464
    :cond_4
    :goto_2
    return-void

    .line 465
    :pswitch_data_0
    .packed-switch 0x0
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
