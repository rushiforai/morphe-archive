.class public final synthetic Lfhm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqzl;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Levi;I)V
    .locals 0

    .line 1
    iput p2, p0, Lfhm;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfhm;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Lfhm;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfhm;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final gp(Lqzm;Ljava/lang/String;)V
    .locals 5

    .line 1
    iget v0, p0, Lfhm;->$cid:I

    .line 2
    .line 3
    const-string v1, "<init>"

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Lfhm;->a:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast p0, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;

    .line 13
    .line 14
    invoke-static {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;->$r8$lambda$xzgHRF90rNpVxPmhT1pVS081p9s(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;Lqzm;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    return-void

    .line 18
    :pswitch_0
    iget-object p0, p0, Lfhm;->a:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast p0, Lqjs;

    .line 21
    .line 22
    invoke-virtual {p0, p1}, Lqjs;->a(Lqzm;)Z

    .line 23
    .line 24
    .line 25
    move-result p1

    .line 26
    iput-boolean p1, p0, Lqjs;->b:Z

    .line 27
    .line 28
    sget-object p1, Lqjs;->a:Lxhg;

    .line 29
    .line 30
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    check-cast p1, Lxhd;

    .line 35
    .line 36
    const/16 p2, 0x1e

    .line 37
    .line 38
    const-string v0, "UserMetricsPreferencesCollectionBasisResolver.java"

    .line 39
    .line 40
    const-string v2, "com/google/android/libraries/inputmethod/metricsgk/UserMetricsPreferencesCollectionBasisResolver"

    .line 41
    .line 42
    invoke-interface {p1, v2, v1, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    check-cast p1, Lxhd;

    .line 47
    .line 48
    iget-boolean p0, p0, Lqjs;->b:Z

    .line 49
    .line 50
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    const-string p2, "hasUserPermission: %s"

    .line 55
    .line 56
    invoke-interface {p1, p2, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    return-void

    .line 60
    :pswitch_1
    iget-object p0, p0, Lfhm;->a:Ljava/lang/Object;

    .line 61
    .line 62
    check-cast p0, Lpxo;

    .line 63
    .line 64
    invoke-virtual {p0}, Lpxo;->i()V

    .line 65
    .line 66
    .line 67
    return-void

    .line 68
    :pswitch_2
    const p2, 0x7f140a8b

    .line 69
    .line 70
    .line 71
    invoke-virtual {p1, p2}, Lcgm;->y(I)F

    .line 72
    .line 73
    .line 74
    move-result p1

    .line 75
    iget-object p0, p0, Lfhm;->a:Ljava/lang/Object;

    .line 76
    .line 77
    check-cast p0, Lpxo;

    .line 78
    .line 79
    iput p1, p0, Lpxo;->f:F

    .line 80
    .line 81
    return-void

    .line 82
    :pswitch_3
    invoke-virtual {p1, p2, v3, v3}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 83
    .line 84
    .line 85
    move-result p1

    .line 86
    iget-object p0, p0, Lfhm;->a:Ljava/lang/Object;

    .line 87
    .line 88
    check-cast p0, Lpxo;

    .line 89
    .line 90
    iput-boolean p1, p0, Lpxo;->d:Z

    .line 91
    .line 92
    sget-object p1, Lpxo;->c:Lxhg;

    .line 93
    .line 94
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 95
    .line 96
    .line 97
    move-result-object p1

    .line 98
    check-cast p1, Lxhd;

    .line 99
    .line 100
    const/16 p2, 0x5f

    .line 101
    .line 102
    const-string v0, "PressEffectPlayerImpl.java"

    .line 103
    .line 104
    const-string v2, "com/google/android/libraries/inputmethod/keypresseffect/module/PressEffectPlayerImpl"

    .line 105
    .line 106
    invoke-interface {p1, v2, v1, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    check-cast p1, Lxhd;

    .line 111
    .line 112
    iget-boolean p0, p0, Lpxo;->d:Z

    .line 113
    .line 114
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    const-string p2, "vibrateOnPressEnabled is changed to %s"

    .line 119
    .line 120
    invoke-interface {p1, p2, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 121
    .line 122
    .line 123
    return-void

    .line 124
    :pswitch_4
    invoke-virtual {p1, p2, v3, v3}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 125
    .line 126
    .line 127
    move-result p1

    .line 128
    iget-object p0, p0, Lfhm;->a:Ljava/lang/Object;

    .line 129
    .line 130
    check-cast p0, Lpxo;

    .line 131
    .line 132
    iput-boolean p1, p0, Lpxo;->e:Z

    .line 133
    .line 134
    return-void

    .line 135
    :pswitch_5
    iget-object p0, p0, Lfhm;->a:Ljava/lang/Object;

    .line 136
    .line 137
    check-cast p0, Lptv;

    .line 138
    .line 139
    iget-object v0, p0, Lptv;->i:Loam;

    .line 140
    .line 141
    invoke-static {v0}, Lpvq;->b(Loam;)I

    .line 142
    .line 143
    .line 144
    move-result v0

    .line 145
    if-eqz v0, :cond_6

    .line 146
    .line 147
    iget-object v1, p0, Lptv;->v:Loki;

    .line 148
    .line 149
    if-eqz v1, :cond_6

    .line 150
    .line 151
    invoke-virtual {v1}, Loki;->aq()Z

    .line 152
    .line 153
    .line 154
    move-result v1

    .line 155
    if-eqz v1, :cond_6

    .line 156
    .line 157
    invoke-virtual {p1, p2, v0}, Lqzm;->ar(Ljava/lang/String;I)Z

    .line 158
    .line 159
    .line 160
    move-result p1

    .line 161
    if-eqz p1, :cond_6

    .line 162
    .line 163
    invoke-virtual {p0}, Lptv;->al()Z

    .line 164
    .line 165
    .line 166
    return-void

    .line 167
    :goto_0
    :pswitch_6
    iget-object v0, p0, Lfhm;->a:Ljava/lang/Object;

    .line 168
    .line 169
    check-cast v0, Lppe;

    .line 170
    .line 171
    iget-object v1, v0, Lppe;->h:[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;

    .line 172
    .line 173
    array-length v4, v1

    .line 174
    if-ge v3, v4, :cond_6

    .line 175
    .line 176
    aget-object v1, v1, v3

    .line 177
    .line 178
    iget-object v1, v1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;->b:Ljava/lang/String;

    .line 179
    .line 180
    invoke-virtual {p2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 181
    .line 182
    .line 183
    move-result v1

    .line 184
    if-eqz v1, :cond_0

    .line 185
    .line 186
    invoke-virtual {v0, p1, v3, v2}, Lppe;->l(Lqzm;IZ)V

    .line 187
    .line 188
    .line 189
    :cond_0
    add-int/lit8 v3, v3, 0x1

    .line 190
    .line 191
    goto :goto_0

    .line 192
    :pswitch_7
    iget-object p0, p0, Lfhm;->a:Ljava/lang/Object;

    .line 193
    .line 194
    check-cast p0, Lpio;

    .line 195
    .line 196
    iput-boolean v2, p0, Lpio;->d:Z

    .line 197
    .line 198
    return-void

    .line 199
    :pswitch_8
    iget-object p0, p0, Lfhm;->a:Ljava/lang/Object;

    .line 200
    .line 201
    check-cast p0, Lnqt;

    .line 202
    .line 203
    invoke-virtual {p0}, Lnqt;->c()I

    .line 204
    .line 205
    .line 206
    move-result v0

    .line 207
    invoke-virtual {p1, p2, v0}, Lqzm;->ar(Ljava/lang/String;I)Z

    .line 208
    .line 209
    .line 210
    move-result p2

    .line 211
    if-eqz p2, :cond_6

    .line 212
    .line 213
    invoke-virtual {p1, v0, v3}, Lcgm;->x(IZ)Z

    .line 214
    .line 215
    .line 216
    move-result p1

    .line 217
    invoke-virtual {p0, p1}, Lnqt;->t(Z)V

    .line 218
    .line 219
    .line 220
    return-void

    .line 221
    :pswitch_9
    const v0, 0x7f140a85

    .line 222
    .line 223
    .line 224
    invoke-virtual {p1, p2, v0}, Lqzm;->ar(Ljava/lang/String;I)Z

    .line 225
    .line 226
    .line 227
    move-result p2

    .line 228
    if-eqz p2, :cond_6

    .line 229
    .line 230
    iget-object p0, p0, Lfhm;->a:Ljava/lang/Object;

    .line 231
    .line 232
    invoke-virtual {p1, v0, v3}, Lcgm;->x(IZ)Z

    .line 233
    .line 234
    .line 235
    move-result p1

    .line 236
    if-eq v2, p1, :cond_1

    .line 237
    .line 238
    const/4 p1, 0x3

    .line 239
    goto :goto_1

    .line 240
    :cond_1
    const/4 p1, 0x4

    .line 241
    :goto_1
    sget-object p2, Lmsa;->b:Lmsa;

    .line 242
    .line 243
    check-cast p0, Lnnt;

    .line 244
    .line 245
    invoke-virtual {p0, p2, p1}, Lnnt;->k(Lmsa;I)V

    .line 246
    .line 247
    .line 248
    return-void

    .line 249
    :pswitch_a
    iget-object p0, p0, Lfhm;->a:Ljava/lang/Object;

    .line 250
    .line 251
    check-cast p0, Lnkr;

    .line 252
    .line 253
    invoke-virtual {p0}, Lnkr;->u()V

    .line 254
    .line 255
    .line 256
    return-void

    .line 257
    :pswitch_b
    invoke-virtual {p1, p2, v3, v3}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 258
    .line 259
    .line 260
    invoke-virtual {p1, p2, v3, v3}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 261
    .line 262
    .line 263
    move-result p1

    .line 264
    iget-object p0, p0, Lfhm;->a:Ljava/lang/Object;

    .line 265
    .line 266
    if-nez p1, :cond_3

    .line 267
    .line 268
    move-object p1, p0

    .line 269
    check-cast p1, Ljkw;

    .line 270
    .line 271
    iput-boolean v3, p1, Ljkw;->m:Z

    .line 272
    .line 273
    check-cast p0, Lhec;

    .line 274
    .line 275
    invoke-virtual {p0}, Lhec;->X()Z

    .line 276
    .line 277
    .line 278
    move-result p2

    .line 279
    if-eqz p2, :cond_6

    .line 280
    .line 281
    invoke-virtual {p1}, Ljkw;->A()Landroid/view/View;

    .line 282
    .line 283
    .line 284
    move-result-object p2

    .line 285
    if-eqz p2, :cond_2

    .line 286
    .line 287
    invoke-virtual {p2}, Landroid/view/View;->isAttachedToWindow()Z

    .line 288
    .line 289
    .line 290
    move-result v0

    .line 291
    if-eqz v0, :cond_2

    .line 292
    .line 293
    invoke-virtual {p2}, Landroid/view/View;->getHeight()I

    .line 294
    .line 295
    .line 296
    move-result v0

    .line 297
    if-lez v0, :cond_2

    .line 298
    .line 299
    invoke-virtual {p2}, Landroid/view/View;->getHeight()I

    .line 300
    .line 301
    .line 302
    move-result v0

    .line 303
    invoke-virtual {p1}, Ljkw;->H()V

    .line 304
    .line 305
    .line 306
    invoke-virtual {p0}, Lhec;->B()Landroid/content/Context;

    .line 307
    .line 308
    .line 309
    move-result-object p0

    .line 310
    const v1, 0x7f020012

    .line 311
    .line 312
    .line 313
    invoke-static {p0, v1}, Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;

    .line 314
    .line 315
    .line 316
    move-result-object p0

    .line 317
    check-cast p0, Landroid/animation/ValueAnimator;

    .line 318
    .line 319
    filled-new-array {v0, v3}, [I

    .line 320
    .line 321
    .line 322
    move-result-object v0

    .line 323
    invoke-virtual {p0, v0}, Landroid/animation/ValueAnimator;->setIntValues([I)V

    .line 324
    .line 325
    .line 326
    new-instance v0, Lhth;

    .line 327
    .line 328
    const/16 v1, 0xc

    .line 329
    .line 330
    invoke-direct {v0, p2, v1}, Lhth;-><init>(Ljava/lang/Object;I)V

    .line 331
    .line 332
    .line 333
    invoke-virtual {p0, v0}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 334
    .line 335
    .line 336
    new-instance v0, Ljkv;

    .line 337
    .line 338
    invoke-direct {v0, p1, p2}, Ljkv;-><init>(Ljkw;Landroid/view/View;)V

    .line 339
    .line 340
    .line 341
    invoke-virtual {p0, v0}, Landroid/animation/ValueAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 342
    .line 343
    .line 344
    iput-object p0, p1, Ljkw;->l:Landroid/animation/ValueAnimator;

    .line 345
    .line 346
    invoke-virtual {p0}, Landroid/animation/ValueAnimator;->start()V

    .line 347
    .line 348
    .line 349
    return-void

    .line 350
    :cond_2
    invoke-virtual {p1}, Ljkw;->H()V

    .line 351
    .line 352
    .line 353
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 354
    .line 355
    .line 356
    move-result-object p0

    .line 357
    invoke-virtual {p0}, Loki;->M()V

    .line 358
    .line 359
    .line 360
    return-void

    .line 361
    :cond_3
    move-object p1, p0

    .line 362
    check-cast p1, Lhec;

    .line 363
    .line 364
    invoke-virtual {p1}, Lhec;->X()Z

    .line 365
    .line 366
    .line 367
    move-result p2

    .line 368
    if-eqz p2, :cond_4

    .line 369
    .line 370
    check-cast p0, Ljkw;

    .line 371
    .line 372
    invoke-virtual {p0}, Ljkw;->A()Landroid/view/View;

    .line 373
    .line 374
    .line 375
    move-result-object p1

    .line 376
    if-eqz p1, :cond_6

    .line 377
    .line 378
    invoke-virtual {p0, p1}, Ljkw;->G(Landroid/view/View;)V

    .line 379
    .line 380
    .line 381
    return-void

    .line 382
    :cond_4
    invoke-static {}, Lpmj;->g()Z

    .line 383
    .line 384
    .line 385
    move-result p2

    .line 386
    if-eqz p2, :cond_6

    .line 387
    .line 388
    check-cast p0, Ljkw;

    .line 389
    .line 390
    iput-boolean v2, p0, Ljkw;->m:Z

    .line 391
    .line 392
    invoke-virtual {p1}, Lhec;->ab()Loki;

    .line 393
    .line 394
    .line 395
    move-result-object p0

    .line 396
    invoke-virtual {p0}, Loki;->aA()V

    .line 397
    .line 398
    .line 399
    return-void

    .line 400
    :pswitch_c
    iget-object p0, p0, Lfhm;->a:Ljava/lang/Object;

    .line 401
    .line 402
    check-cast p0, Lizw;

    .line 403
    .line 404
    iget-object v0, p0, Lizw;->a:Landroid/content/Context;

    .line 405
    .line 406
    const v1, 0x7f14093a

    .line 407
    .line 408
    .line 409
    invoke-virtual {v0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 410
    .line 411
    .line 412
    move-result-object v0

    .line 413
    invoke-virtual {p2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 414
    .line 415
    .line 416
    move-result p2

    .line 417
    if-eqz p2, :cond_6

    .line 418
    .line 419
    iget-object p2, p0, Lizw;->a:Landroid/content/Context;

    .line 420
    .line 421
    invoke-virtual {p2, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 422
    .line 423
    .line 424
    move-result-object p2

    .line 425
    invoke-virtual {p1, p2, v2, v2}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 426
    .line 427
    .line 428
    move-result p1

    .line 429
    if-nez p1, :cond_6

    .line 430
    .line 431
    iget-object p0, p0, Lizw;->a:Landroid/content/Context;

    .line 432
    .line 433
    const-string p1, "recent_content_suggestion_shared"

    .line 434
    .line 435
    invoke-static {p0, p1}, Lgtt;->a(Landroid/content/Context;Ljava/lang/String;)Lgtt;

    .line 436
    .line 437
    .line 438
    move-result-object p0

    .line 439
    invoke-virtual {p0}, Lgtt;->g()V

    .line 440
    .line 441
    .line 442
    goto :goto_2

    .line 443
    :pswitch_d
    iget-object p0, p0, Lfhm;->a:Ljava/lang/Object;

    .line 444
    .line 445
    check-cast p0, Lhgu;

    .line 446
    .line 447
    invoke-virtual {p0, p1}, Lhgu;->a(Lqzm;)V

    .line 448
    .line 449
    .line 450
    goto :goto_2

    .line 451
    :pswitch_e
    const p2, 0x7f140976

    .line 452
    .line 453
    .line 454
    invoke-virtual {p1, p2, v3}, Lcgm;->x(IZ)Z

    .line 455
    .line 456
    .line 457
    move-result p1

    .line 458
    iget-object p0, p0, Lfhm;->a:Ljava/lang/Object;

    .line 459
    .line 460
    check-cast p0, Lgyt;

    .line 461
    .line 462
    iget-object p0, p0, Lgyt;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 463
    .line 464
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 465
    .line 466
    .line 467
    goto :goto_2

    .line 468
    :pswitch_f
    const v0, 0x7f140939

    .line 469
    .line 470
    .line 471
    invoke-virtual {p1, p2, v0}, Lqzm;->ar(Ljava/lang/String;I)Z

    .line 472
    .line 473
    .line 474
    move-result p1

    .line 475
    if-eqz p1, :cond_6

    .line 476
    .line 477
    iget-object p0, p0, Lfhm;->a:Ljava/lang/Object;

    .line 478
    .line 479
    check-cast p0, Lfxi;

    .line 480
    .line 481
    iget-object p1, p0, Lfxi;->e:Landroid/content/Context;

    .line 482
    .line 483
    invoke-static {p1}, Lpjh;->J(Landroid/content/Context;)Z

    .line 484
    .line 485
    .line 486
    move-result p1

    .line 487
    if-eqz p1, :cond_5

    .line 488
    .line 489
    iget-object p0, p0, Lfxi;->f:Lfxg;

    .line 490
    .line 491
    invoke-virtual {p0}, Lfxg;->d()V

    .line 492
    .line 493
    .line 494
    goto :goto_2

    .line 495
    :cond_5
    invoke-virtual {p0}, Lfxi;->a()V

    .line 496
    .line 497
    .line 498
    goto :goto_2

    .line 499
    :pswitch_10
    iget-object p0, p0, Lfhm;->a:Ljava/lang/Object;

    .line 500
    .line 501
    check-cast p0, Lfsl;

    .line 502
    .line 503
    invoke-virtual {p0}, Lfsl;->x()Z

    .line 504
    .line 505
    .line 506
    move-result p1

    .line 507
    if-eqz p1, :cond_6

    .line 508
    .line 509
    invoke-virtual {p0}, Lfsl;->n()V

    .line 510
    .line 511
    .line 512
    goto :goto_2

    .line 513
    :pswitch_11
    invoke-static {p1, p2}, Levi;->c(Lqzm;Ljava/lang/String;)V

    .line 514
    .line 515
    .line 516
    iget-object p0, p0, Lfhm;->a:Ljava/lang/Object;

    .line 517
    .line 518
    check-cast p0, Levi;

    .line 519
    .line 520
    invoke-virtual {p0}, Levi;->e()V

    .line 521
    .line 522
    .line 523
    goto :goto_2

    .line 524
    :pswitch_12
    iget-object p0, p0, Lfhm;->a:Ljava/lang/Object;

    .line 525
    .line 526
    check-cast p0, Lfhq;

    .line 527
    .line 528
    invoke-virtual {p0}, Lfhq;->b()V

    .line 529
    .line 530
    .line 531
    :cond_6
    :goto_2
    return-void

    .line 532
    nop

    .line 533
    :pswitch_data_0
    .packed-switch 0x0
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
