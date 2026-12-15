.class public final synthetic Lmvn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lmvn;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lmvn;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 7

    .line 1
    iget v0, p0, Lmvn;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    const/4 v2, 0x2

    .line 5
    const/4 v3, 0x1

    .line 6
    const/4 v4, 0x0

    .line 7
    const/4 v5, 0x0

    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lmvn;->a:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p0, Lnas;

    .line 14
    .line 15
    iput-object v5, p0, Lnas;->c:Lbwe;

    .line 16
    .line 17
    return-void

    .line 18
    :pswitch_0
    iget-object p0, p0, Lmvn;->a:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast p0, Lnao;

    .line 21
    .line 22
    iput-object v5, p0, Lnao;->f:Ljava/lang/Runnable;

    .line 23
    .line 24
    iget-object v0, p0, Lnao;->j:Lnan;

    .line 25
    .line 26
    if-eqz v0, :cond_0

    .line 27
    .line 28
    iget v1, v0, Lnan;->a:I

    .line 29
    .line 30
    iget v2, v0, Lnan;->b:I

    .line 31
    .line 32
    invoke-virtual {p0, v2, v1}, Lnao;->j(II)V

    .line 33
    .line 34
    .line 35
    iget v0, v0, Lnan;->c:I

    .line 36
    .line 37
    invoke-virtual {p0, v0, v4, v4}, Lnao;->k(IIZ)V

    .line 38
    .line 39
    .line 40
    return-void

    .line 41
    :cond_0
    invoke-virtual {p0}, Lnao;->c()V

    .line 42
    .line 43
    .line 44
    return-void

    .line 45
    :pswitch_1
    iget-object p0, p0, Lmvn;->a:Ljava/lang/Object;

    .line 46
    .line 47
    check-cast p0, Lnao;

    .line 48
    .line 49
    iput-object v5, p0, Lnao;->e:Ljava/lang/Runnable;

    .line 50
    .line 51
    iget-object v0, p0, Lnao;->g:Lbwe;

    .line 52
    .line 53
    if-eqz v0, :cond_1

    .line 54
    .line 55
    invoke-virtual {v0}, Lbvz;->d()V

    .line 56
    .line 57
    .line 58
    iput-object v5, p0, Lnao;->g:Lbwe;

    .line 59
    .line 60
    :cond_1
    iget-object v0, p0, Lnao;->h:Lbwe;

    .line 61
    .line 62
    if-eqz v0, :cond_2

    .line 63
    .line 64
    invoke-virtual {v0}, Lbvz;->d()V

    .line 65
    .line 66
    .line 67
    iput-object v5, p0, Lnao;->h:Lbwe;

    .line 68
    .line 69
    :cond_2
    iget-object v0, p0, Lnao;->f:Ljava/lang/Runnable;

    .line 70
    .line 71
    if-eqz v0, :cond_3

    .line 72
    .line 73
    invoke-static {v0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 74
    .line 75
    .line 76
    iput-object v5, p0, Lnao;->f:Ljava/lang/Runnable;

    .line 77
    .line 78
    invoke-virtual {p0}, Lnao;->c()V

    .line 79
    .line 80
    .line 81
    :cond_3
    iget-object v0, p0, Lnao;->c:Landroid/view/View;

    .line 82
    .line 83
    if-eqz v0, :cond_4

    .line 84
    .line 85
    invoke-virtual {p0, v0}, Lnao;->e(Landroid/view/View;)V

    .line 86
    .line 87
    .line 88
    :cond_4
    invoke-virtual {p0}, Lnao;->a()V

    .line 89
    .line 90
    .line 91
    iput-object v5, p0, Lnao;->j:Lnan;

    .line 92
    .line 93
    iput-boolean v4, p0, Lnao;->l:Z

    .line 94
    .line 95
    return-void

    .line 96
    :pswitch_2
    iget-object p0, p0, Lmvn;->a:Ljava/lang/Object;

    .line 97
    .line 98
    check-cast p0, Lnao;

    .line 99
    .line 100
    invoke-virtual {p0}, Lnao;->c()V

    .line 101
    .line 102
    .line 103
    return-void

    .line 104
    :pswitch_3
    iget-object p0, p0, Lmvn;->a:Ljava/lang/Object;

    .line 105
    .line 106
    check-cast p0, Lnah;

    .line 107
    .line 108
    iput-object v5, p0, Lnah;->b:Loxa;

    .line 109
    .line 110
    iget-object p0, p0, Lnah;->a:Ljava/lang/Runnable;

    .line 111
    .line 112
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 113
    .line 114
    .line 115
    return-void

    .line 116
    :pswitch_4
    iget-object p0, p0, Lmvn;->a:Ljava/lang/Object;

    .line 117
    .line 118
    check-cast p0, Lmwu;

    .line 119
    .line 120
    invoke-virtual {p0}, Lmwu;->h()V

    .line 121
    .line 122
    .line 123
    return-void

    .line 124
    :pswitch_5
    iget-object p0, p0, Lmvn;->a:Ljava/lang/Object;

    .line 125
    .line 126
    check-cast p0, Lmyx;

    .line 127
    .line 128
    invoke-virtual {p0}, Lmyx;->v()V

    .line 129
    .line 130
    .line 131
    return-void

    .line 132
    :pswitch_6
    iget-object p0, p0, Lmvn;->a:Ljava/lang/Object;

    .line 133
    .line 134
    check-cast p0, Lmyl;

    .line 135
    .line 136
    iput-object v5, p0, Lmyl;->e:Lqpd;

    .line 137
    .line 138
    invoke-virtual {p0}, Lmyl;->D()V

    .line 139
    .line 140
    .line 141
    return-void

    .line 142
    :pswitch_7
    iget-object p0, p0, Lmvn;->a:Ljava/lang/Object;

    .line 143
    .line 144
    check-cast p0, Lmyl;

    .line 145
    .line 146
    iput-object v5, p0, Lmyl;->m:Ljava/lang/Runnable;

    .line 147
    .line 148
    invoke-virtual {p0, v3}, Lmyl;->N(Z)V

    .line 149
    .line 150
    .line 151
    return-void

    .line 152
    :pswitch_8
    iget-object p0, p0, Lmvn;->a:Ljava/lang/Object;

    .line 153
    .line 154
    check-cast p0, Lmyl;

    .line 155
    .line 156
    iput-object v5, p0, Lmyl;->k:Ljava/lang/Runnable;

    .line 157
    .line 158
    invoke-virtual {p0}, Lmyl;->w()V

    .line 159
    .line 160
    .line 161
    return-void

    .line 162
    :pswitch_9
    iget-object p0, p0, Lmvn;->a:Ljava/lang/Object;

    .line 163
    .line 164
    check-cast p0, Lmxx;

    .line 165
    .line 166
    iget-object v0, p0, Lmxx;->e:Landroid/view/View;

    .line 167
    .line 168
    if-eqz v0, :cond_5

    .line 169
    .line 170
    const v1, 0x7f0b0081

    .line 171
    .line 172
    .line 173
    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 174
    .line 175
    .line 176
    move-result-object v0

    .line 177
    goto :goto_0

    .line 178
    :cond_5
    move-object v0, v5

    .line 179
    :goto_0
    if-eqz v0, :cond_8

    .line 180
    .line 181
    iget-object v1, p0, Lmxx;->f:Landroid/animation/Animator;

    .line 182
    .line 183
    if-eqz v1, :cond_6

    .line 184
    .line 185
    invoke-virtual {v1}, Landroid/animation/Animator;->isRunning()Z

    .line 186
    .line 187
    .line 188
    move-result v1

    .line 189
    if-nez v1, :cond_8

    .line 190
    .line 191
    :cond_6
    invoke-static {}, Lskm;->h()Z

    .line 192
    .line 193
    .line 194
    move-result v1

    .line 195
    if-nez v1, :cond_7

    .line 196
    .line 197
    invoke-virtual {v0, v4}, Landroid/view/View;->setVisibility(I)V

    .line 198
    .line 199
    .line 200
    goto :goto_1

    .line 201
    :cond_7
    sget-object v1, Landroid/view/View;->TRANSLATION_Y:Landroid/util/Property;

    .line 202
    .line 203
    invoke-virtual {v0}, Landroid/view/View;->getMeasuredHeight()I

    .line 204
    .line 205
    .line 206
    move-result v6

    .line 207
    int-to-float v6, v6

    .line 208
    new-array v2, v2, [F

    .line 209
    .line 210
    aput v6, v2, v4

    .line 211
    .line 212
    const/4 v4, 0x0

    .line 213
    aput v4, v2, v3

    .line 214
    .line 215
    invoke-static {v0, v1, v2}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Landroid/util/Property;[F)Landroid/animation/ObjectAnimator;

    .line 216
    .line 217
    .line 218
    move-result-object v1

    .line 219
    iput-object v1, p0, Lmxx;->f:Landroid/animation/Animator;

    .line 220
    .line 221
    iget-object v1, p0, Lmxx;->f:Landroid/animation/Animator;

    .line 222
    .line 223
    new-instance v2, Lmxw;

    .line 224
    .line 225
    invoke-direct {v2, p0, v0}, Lmxw;-><init>(Lmxx;Landroid/view/View;)V

    .line 226
    .line 227
    .line 228
    invoke-virtual {v1, v2}, Landroid/animation/Animator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 229
    .line 230
    .line 231
    iget-object v0, p0, Lmxx;->f:Landroid/animation/Animator;

    .line 232
    .line 233
    invoke-virtual {v0}, Landroid/animation/Animator;->start()V

    .line 234
    .line 235
    .line 236
    :cond_8
    :goto_1
    iget-object p0, p0, Lmxx;->e:Landroid/view/View;

    .line 237
    .line 238
    if-eqz p0, :cond_9

    .line 239
    .line 240
    const v0, 0x7f0b0082

    .line 241
    .line 242
    .line 243
    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 244
    .line 245
    .line 246
    move-result-object p0

    .line 247
    move-object v5, p0

    .line 248
    check-cast v5, Lcom/airbnb/lottie/LottieAnimationView;

    .line 249
    .line 250
    :cond_9
    if-eqz v5, :cond_a

    .line 251
    .line 252
    invoke-virtual {v5}, Lcom/airbnb/lottie/LottieAnimationView;->f()V

    .line 253
    .line 254
    .line 255
    return-void

    .line 256
    :pswitch_a
    iget-object p0, p0, Lmvn;->a:Ljava/lang/Object;

    .line 257
    .line 258
    check-cast p0, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointKeyboard;

    .line 259
    .line 260
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointKeyboard;->k()V

    .line 261
    .line 262
    .line 263
    return-void

    .line 264
    :pswitch_b
    iget-object p0, p0, Lmvn;->a:Ljava/lang/Object;

    .line 265
    .line 266
    check-cast p0, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointKeyboard;

    .line 267
    .line 268
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointKeyboard;->o()V

    .line 269
    .line 270
    .line 271
    return-void

    .line 272
    :pswitch_c
    iget-object p0, p0, Lmvn;->a:Ljava/lang/Object;

    .line 273
    .line 274
    check-cast p0, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointKeyboard;

    .line 275
    .line 276
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointKeyboard;->l()V

    .line 277
    .line 278
    .line 279
    return-void

    .line 280
    :pswitch_d
    iget-object p0, p0, Lmvn;->a:Ljava/lang/Object;

    .line 281
    .line 282
    check-cast p0, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointKeyboard;

    .line 283
    .line 284
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointKeyboard;->E()V

    .line 285
    .line 286
    .line 287
    return-void

    .line 288
    :pswitch_e
    iget-object p0, p0, Lmvn;->a:Ljava/lang/Object;

    .line 289
    .line 290
    check-cast p0, Lmwu;

    .line 291
    .line 292
    iput-object v5, p0, Lmwu;->i:Ljava/lang/Runnable;

    .line 293
    .line 294
    sget-object v0, Lmwu;->a:Lxhg;

    .line 295
    .line 296
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 297
    .line 298
    .line 299
    move-result-object v0

    .line 300
    check-cast v0, Lxhd;

    .line 301
    .line 302
    const/16 v1, 0xb1

    .line 303
    .line 304
    const-string v2, "AbstractPersonalizeTopBarHandler.java"

    .line 305
    .line 306
    const-string v3, "com/google/android/libraries/inputmethod/accesspoint/impl/AbstractPersonalizeTopBarHandler"

    .line 307
    .line 308
    const-string v4, "postWaitForBannerShowTask"

    .line 309
    .line 310
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 311
    .line 312
    .line 313
    move-result-object v0

    .line 314
    check-cast v0, Lxhd;

    .line 315
    .line 316
    const-string v1, "The banner is not shown after a delay, give up current check"

    .line 317
    .line 318
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 319
    .line 320
    .line 321
    invoke-virtual {p0}, Lmwu;->f()V

    .line 322
    .line 323
    .line 324
    goto :goto_2

    .line 325
    :pswitch_f
    iget-object p0, p0, Lmvn;->a:Ljava/lang/Object;

    .line 326
    .line 327
    move-object v0, p0

    .line 328
    check-cast v0, Lmwu;

    .line 329
    .line 330
    iput-object v5, v0, Lmwu;->f:Lqpd;

    .line 331
    .line 332
    invoke-virtual {v0}, Lmwu;->m()V

    .line 333
    .line 334
    .line 335
    new-instance v2, Lfga;

    .line 336
    .line 337
    invoke-direct {v2, p0, v1}, Lfga;-><init>(Ljava/lang/Object;I)V

    .line 338
    .line 339
    .line 340
    iput-object v2, v0, Lmwu;->e:Lomf;

    .line 341
    .line 342
    iget-object p0, v0, Lmwu;->e:Lomf;

    .line 343
    .line 344
    iget-object v0, v0, Lmwu;->d:Lomh;

    .line 345
    .line 346
    invoke-interface {v0, p0}, Lomh;->i(Lomf;)V

    .line 347
    .line 348
    .line 349
    goto :goto_2

    .line 350
    :pswitch_10
    iget-object p0, p0, Lmvn;->a:Ljava/lang/Object;

    .line 351
    .line 352
    check-cast p0, Lmws;

    .line 353
    .line 354
    invoke-virtual {p0}, Lmws;->e()V

    .line 355
    .line 356
    .line 357
    goto :goto_2

    .line 358
    :pswitch_11
    iget-object p0, p0, Lmvn;->a:Ljava/lang/Object;

    .line 359
    .line 360
    move-object v0, p0

    .line 361
    check-cast v0, Lmws;

    .line 362
    .line 363
    iput-object v5, v0, Lmws;->b:Ljava/lang/Runnable;

    .line 364
    .line 365
    iput-boolean v3, v0, Lmws;->c:Z

    .line 366
    .line 367
    iget-object v0, v0, Lmws;->a:Ljava/lang/String;

    .line 368
    .line 369
    invoke-static {}, Lnrp;->I()Loyq;

    .line 370
    .line 371
    .line 372
    move-result-object v3

    .line 373
    invoke-virtual {v3, v0}, Loyq;->s(Ljava/lang/String;)V

    .line 374
    .line 375
    .line 376
    const-string v0, ""

    .line 377
    .line 378
    invoke-virtual {v3, v0}, Loyq;->h(Ljava/lang/CharSequence;)V

    .line 379
    .line 380
    .line 381
    new-instance v0, Lkrb;

    .line 382
    .line 383
    invoke-direct {v0, p0, v2}, Lkrb;-><init>(Ljava/lang/Object;I)V

    .line 384
    .line 385
    .line 386
    iput-object v0, v3, Loyq;->b:Loyy;

    .line 387
    .line 388
    new-instance v0, Lmvn;

    .line 389
    .line 390
    const/4 v4, 0x3

    .line 391
    invoke-direct {v0, p0, v4}, Lmvn;-><init>(Ljava/lang/Object;I)V

    .line 392
    .line 393
    .line 394
    iput-object v0, v3, Loyq;->k:Ljava/lang/Runnable;

    .line 395
    .line 396
    new-instance v0, Lmap;

    .line 397
    .line 398
    invoke-direct {v0, p0, v2}, Lmap;-><init>(Ljava/lang/Object;I)V

    .line 399
    .line 400
    .line 401
    iput-object v0, v3, Loyq;->j:Ljava/util/function/Consumer;

    .line 402
    .line 403
    new-instance v0, Lftp;

    .line 404
    .line 405
    invoke-direct {v0, p0, v1}, Lftp;-><init>(Ljava/lang/Object;I)V

    .line 406
    .line 407
    .line 408
    iput-object v0, v3, Loyq;->m:Loyt;

    .line 409
    .line 410
    invoke-virtual {v3}, Loyq;->a()Loyz;

    .line 411
    .line 412
    .line 413
    move-result-object p0

    .line 414
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 415
    .line 416
    .line 417
    goto :goto_2

    .line 418
    :pswitch_12
    iget-object p0, p0, Lmvn;->a:Ljava/lang/Object;

    .line 419
    .line 420
    check-cast p0, Lmtg;

    .line 421
    .line 422
    iget-object v0, p0, Lmtg;->h:Landroid/view/View;

    .line 423
    .line 424
    if-eqz v0, :cond_a

    .line 425
    .line 426
    iget-object v1, p0, Lmtg;->c:Landroid/graphics/Rect;

    .line 427
    .line 428
    invoke-virtual {v0, v1}, Landroid/view/View;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    .line 429
    .line 430
    .line 431
    iget-object v2, p0, Lmtg;->e:Landroid/graphics/Rect;

    .line 432
    .line 433
    invoke-virtual {v2, v1}, Landroid/graphics/Rect;->equals(Ljava/lang/Object;)Z

    .line 434
    .line 435
    .line 436
    move-result v1

    .line 437
    if-nez v1, :cond_a

    .line 438
    .line 439
    invoke-virtual {p0, v0}, Lmtg;->f(Landroid/view/View;)V

    .line 440
    .line 441
    .line 442
    goto :goto_2

    .line 443
    :pswitch_13
    iget-object p0, p0, Lmvn;->a:Ljava/lang/Object;

    .line 444
    .line 445
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 446
    .line 447
    .line 448
    :cond_a
    :goto_2
    return-void

    .line 449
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
