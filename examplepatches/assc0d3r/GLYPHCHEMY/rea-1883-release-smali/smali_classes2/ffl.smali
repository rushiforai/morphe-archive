.class public final synthetic Lffl;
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
    iput p2, p0, Lffl;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lffl;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 8

    .line 1
    iget v0, p0, Lffl;->$cid:I

    .line 2
    .line 3
    const-string v1, "SignboardExtension.java"

    .line 4
    .line 5
    const-string v2, "com/google/android/apps/inputmethod/latin/signboard/SignboardExtension"

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    const/4 v4, 0x0

    .line 9
    const/4 v5, 0x1

    .line 10
    packed-switch v0, :pswitch_data_0

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lffl;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p0, Lslz;

    .line 16
    .line 17
    invoke-virtual {p0}, Lslz;->c()V

    .line 18
    .line 19
    .line 20
    return-void

    .line 21
    :pswitch_0
    iget-object p0, p0, Lffl;->a:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p0, Lfkd;

    .line 24
    .line 25
    invoke-virtual {p0}, Lfkd;->close()V

    .line 26
    .line 27
    .line 28
    return-void

    .line 29
    :pswitch_1
    iget-object p0, p0, Lffl;->a:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast p0, Landroid/content/Context;

    .line 32
    .line 33
    invoke-static {p0}, Lfkd;->d(Landroid/content/Context;)V

    .line 34
    .line 35
    .line 36
    return-void

    .line 37
    :pswitch_2
    iget-object p0, p0, Lffl;->a:Ljava/lang/Object;

    .line 38
    .line 39
    check-cast p0, Lfkd;

    .line 40
    .line 41
    iget-object v0, p0, Lfkd;->d:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 42
    .line 43
    invoke-virtual {v0, v5}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 44
    .line 45
    .line 46
    iget-object p0, p0, Lfkd;->c:Lfkq;

    .line 47
    .line 48
    invoke-virtual {p0}, Lfkq;->a()V

    .line 49
    .line 50
    .line 51
    return-void

    .line 52
    :pswitch_3
    iget-object p0, p0, Lffl;->a:Ljava/lang/Object;

    .line 53
    .line 54
    check-cast p0, Lfjh;

    .line 55
    .line 56
    invoke-virtual {p0}, Lfjh;->b()V

    .line 57
    .line 58
    .line 59
    return-void

    .line 60
    :pswitch_4
    iget-object p0, p0, Lffl;->a:Ljava/lang/Object;

    .line 61
    .line 62
    sget-object v0, Lfkv;->F:Lfkv;

    .line 63
    .line 64
    new-array v1, v4, [Ljava/lang/Object;

    .line 65
    .line 66
    check-cast p0, Lfjc;

    .line 67
    .line 68
    iget-object v2, p0, Lfjc;->c:Lqhw;

    .line 69
    .line 70
    invoke-interface {v2, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 71
    .line 72
    .line 73
    invoke-static {}, Labak;->d()Laazg;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    new-instance v1, Lfld;

    .line 78
    .line 79
    invoke-direct {v1, v0, v5}, Lfld;-><init>(Ljava/lang/Object;I)V

    .line 80
    .line 81
    .line 82
    iget-object v0, p0, Lfjc;->i:Lfhx;

    .line 83
    .line 84
    iget-object v2, v0, Lfhx;->c:Lluk;

    .line 85
    .line 86
    invoke-virtual {v2, v1}, Lluk;->i(Lbms;)Lycb;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    new-instance v2, Lfch;

    .line 91
    .line 92
    const/16 v3, 0x9

    .line 93
    .line 94
    invoke-direct {v2, v3}, Lfch;-><init>(I)V

    .line 95
    .line 96
    .line 97
    iget-object v0, v0, Lfhx;->b:Ljava/util/concurrent/Executor;

    .line 98
    .line 99
    invoke-static {v1, v2, v0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 100
    .line 101
    .line 102
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 103
    .line 104
    iget-object p0, p0, Lfjc;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 105
    .line 106
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 107
    .line 108
    .line 109
    return-void

    .line 110
    :pswitch_5
    iget-object p0, p0, Lffl;->a:Ljava/lang/Object;

    .line 111
    .line 112
    check-cast p0, Lfiu;

    .line 113
    .line 114
    invoke-virtual {p0}, Lfiu;->y()V

    .line 115
    .line 116
    .line 117
    return-void

    .line 118
    :pswitch_6
    iget-object p0, p0, Lffl;->a:Ljava/lang/Object;

    .line 119
    .line 120
    check-cast p0, Lfiu;

    .line 121
    .line 122
    iput-object v3, p0, Lfiu;->r:Ljava/util/concurrent/ScheduledFuture;

    .line 123
    .line 124
    invoke-virtual {p0, v5}, Lfiu;->z(Z)V

    .line 125
    .line 126
    .line 127
    return-void

    .line 128
    :pswitch_7
    iget-object p0, p0, Lffl;->a:Ljava/lang/Object;

    .line 129
    .line 130
    check-cast p0, Lfiu;

    .line 131
    .line 132
    invoke-virtual {p0}, Lfiu;->C()Z

    .line 133
    .line 134
    .line 135
    return-void

    .line 136
    :pswitch_8
    iget-object p0, p0, Lffl;->a:Ljava/lang/Object;

    .line 137
    .line 138
    sget-object v0, Lfiu;->a:Lxhg;

    .line 139
    .line 140
    check-cast p0, Loyz;

    .line 141
    .line 142
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 143
    .line 144
    .line 145
    return-void

    .line 146
    :pswitch_9
    iget-object p0, p0, Lffl;->a:Ljava/lang/Object;

    .line 147
    .line 148
    check-cast p0, Lfgp;

    .line 149
    .line 150
    invoke-virtual {p0}, Lfgp;->B()Z

    .line 151
    .line 152
    .line 153
    move-result v0

    .line 154
    if-nez v0, :cond_9

    .line 155
    .line 156
    iget-object v0, p0, Lfgp;->f:Landroid/view/View;

    .line 157
    .line 158
    const/4 v1, 0x4

    .line 159
    if-eqz v0, :cond_0

    .line 160
    .line 161
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 162
    .line 163
    .line 164
    :cond_0
    iget-object v0, p0, Lfgp;->g:Landroid/view/View;

    .line 165
    .line 166
    if-eqz v0, :cond_1

    .line 167
    .line 168
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 169
    .line 170
    .line 171
    :cond_1
    iget-object v0, p0, Lfgp;->h:Landroid/view/View;

    .line 172
    .line 173
    if-eqz v0, :cond_9

    .line 174
    .line 175
    iget-boolean p0, p0, Lfgp;->j:Z

    .line 176
    .line 177
    if-eqz p0, :cond_9

    .line 178
    .line 179
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 180
    .line 181
    .line 182
    return-void

    .line 183
    :pswitch_a
    iget-object p0, p0, Lffl;->a:Ljava/lang/Object;

    .line 184
    .line 185
    check-cast p0, Lfgp;

    .line 186
    .line 187
    invoke-virtual {p0, v4}, Lfgp;->i(Z)V

    .line 188
    .line 189
    .line 190
    return-void

    .line 191
    :pswitch_b
    iget-object p0, p0, Lffl;->a:Ljava/lang/Object;

    .line 192
    .line 193
    move-object v0, p0

    .line 194
    check-cast v0, Lfgp;

    .line 195
    .line 196
    iget-object v1, v0, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 197
    .line 198
    iget-object v2, v0, Lfgp;->G:Lfgn;

    .line 199
    .line 200
    if-eqz v2, :cond_9

    .line 201
    .line 202
    if-eqz v1, :cond_9

    .line 203
    .line 204
    iget-object v2, v0, Lfgp;->F:Landroid/animation/ValueAnimator;

    .line 205
    .line 206
    if-eqz v2, :cond_2

    .line 207
    .line 208
    invoke-virtual {v2}, Landroid/animation/ValueAnimator;->cancel()V

    .line 209
    .line 210
    .line 211
    :cond_2
    const/4 v2, 0x2

    .line 212
    new-array v2, v2, [F

    .line 213
    .line 214
    fill-array-data v2, :array_0

    .line 215
    .line 216
    .line 217
    invoke-static {v2}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 218
    .line 219
    .line 220
    move-result-object v2

    .line 221
    iput-object v2, v0, Lfgp;->F:Landroid/animation/ValueAnimator;

    .line 222
    .line 223
    iget-object v2, v0, Lfgp;->F:Landroid/animation/ValueAnimator;

    .line 224
    .line 225
    const-wide/16 v4, 0x2710

    .line 226
    .line 227
    invoke-virtual {v2, v4, v5}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 228
    .line 229
    .line 230
    iget-object v2, v0, Lfgp;->F:Landroid/animation/ValueAnimator;

    .line 231
    .line 232
    new-instance v4, Lmd;

    .line 233
    .line 234
    const/16 v5, 0xc

    .line 235
    .line 236
    invoke-direct {v4, p0, v5, v3}, Lmd;-><init>(Ljava/lang/Object;I[B)V

    .line 237
    .line 238
    .line 239
    invoke-virtual {v2, v4}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 240
    .line 241
    .line 242
    iget-object p0, v0, Lfgp;->F:Landroid/animation/ValueAnimator;

    .line 243
    .line 244
    new-instance v2, Lfgm;

    .line 245
    .line 246
    invoke-direct {v2, v0, v1}, Lfgm;-><init>(Lfgp;Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;)V

    .line 247
    .line 248
    .line 249
    invoke-virtual {p0, v2}, Landroid/animation/ValueAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 250
    .line 251
    .line 252
    iget-object p0, v0, Lfgp;->F:Landroid/animation/ValueAnimator;

    .line 253
    .line 254
    invoke-virtual {p0}, Landroid/animation/ValueAnimator;->start()V

    .line 255
    .line 256
    .line 257
    return-void

    .line 258
    :pswitch_c
    iget-object p0, p0, Lffl;->a:Ljava/lang/Object;

    .line 259
    .line 260
    check-cast p0, Lfgp;

    .line 261
    .line 262
    iget-boolean v0, p0, Lfgp;->I:Z

    .line 263
    .line 264
    if-eq v5, v0, :cond_3

    .line 265
    .line 266
    const v0, 0x7f140d42

    .line 267
    .line 268
    .line 269
    goto :goto_0

    .line 270
    :cond_3
    const v0, 0x7f140d41

    .line 271
    .line 272
    .line 273
    :goto_0
    iget-object v1, p0, Lfgp;->n:Landroid/content/Context;

    .line 274
    .line 275
    invoke-virtual {v1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 276
    .line 277
    .line 278
    move-result-object v0

    .line 279
    iget-object p0, p0, Lfgp;->m:Lffr;

    .line 280
    .line 281
    iget-object p0, p0, Lffr;->p:Lfgu;

    .line 282
    .line 283
    if-eqz p0, :cond_9

    .line 284
    .line 285
    iput-object v0, p0, Lfgu;->f:Ljava/lang/String;

    .line 286
    .line 287
    iget-object v1, p0, Lfgu;->e:Lpvy;

    .line 288
    .line 289
    iget-object v2, p0, Lfgu;->c:Lkab;

    .line 290
    .line 291
    invoke-virtual {v2, v0, v1}, Lkab;->e(Ljava/lang/CharSequence;Lpvy;)V

    .line 292
    .line 293
    .line 294
    iget-object v1, p0, Lfgu;->e:Lpvy;

    .line 295
    .line 296
    iget-object p0, p0, Lfgu;->d:Lkab;

    .line 297
    .line 298
    invoke-virtual {p0, v0, v1}, Lkab;->e(Ljava/lang/CharSequence;Lpvy;)V

    .line 299
    .line 300
    .line 301
    return-void

    .line 302
    :pswitch_d
    invoke-static {}, Lfgp;->d()Lpfx;

    .line 303
    .line 304
    .line 305
    move-result-object v0

    .line 306
    if-eqz v0, :cond_9

    .line 307
    .line 308
    invoke-virtual {v0}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 309
    .line 310
    .line 311
    move-result-object v1

    .line 312
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 313
    .line 314
    .line 315
    move-result v1

    .line 316
    if-nez v1, :cond_9

    .line 317
    .line 318
    invoke-virtual {v0}, Lpfx;->k()Ljava/lang/CharSequence;

    .line 319
    .line 320
    .line 321
    move-result-object v1

    .line 322
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 323
    .line 324
    .line 325
    move-result-object v1

    .line 326
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m$1()Landroid/icu/text/BreakIterator;

    .line 327
    .line 328
    .line 329
    move-result-object v2

    .line 330
    invoke-virtual {v0}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 331
    .line 332
    .line 333
    move-result-object v6

    .line 334
    invoke-interface {v6}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 335
    .line 336
    .line 337
    move-result-object v6

    .line 338
    invoke-static {v2, v6}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 339
    .line 340
    .line 341
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 342
    .line 343
    .line 344
    move-result v6

    .line 345
    invoke-static {v2, v6}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;I)Z

    .line 346
    .line 347
    .line 348
    move-result v6

    .line 349
    if-nez v6, :cond_9

    .line 350
    .line 351
    iget-object p0, p0, Lffl;->a:Ljava/lang/Object;

    .line 352
    .line 353
    invoke-static {v2, v1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 354
    .line 355
    .line 356
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 357
    .line 358
    .line 359
    move-result v6

    .line 360
    invoke-static {v2, v6}, La$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/icu/text/BreakIterator;I)I

    .line 361
    .line 362
    .line 363
    move-result v6

    .line 364
    invoke-virtual {v0}, Lpfx;->j()Ljava/lang/CharSequence;

    .line 365
    .line 366
    .line 367
    move-result-object v0

    .line 368
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 369
    .line 370
    .line 371
    move-result-object v0

    .line 372
    invoke-static {v2, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 373
    .line 374
    .line 375
    invoke-static {v2}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 376
    .line 377
    .line 378
    move-result v0

    .line 379
    check-cast p0, Lfgp;

    .line 380
    .line 381
    iput-boolean v4, p0, Lfgp;->H:Z

    .line 382
    .line 383
    iget-object v2, p0, Lfgp;->m:Lffr;

    .line 384
    .line 385
    iget-boolean v2, v2, Lffr;->u:Z

    .line 386
    .line 387
    if-eqz v2, :cond_4

    .line 388
    .line 389
    iget-object v2, p0, Lfgp;->X:Loki;

    .line 390
    .line 391
    const v4, -0xc3501

    .line 392
    .line 393
    .line 394
    invoke-static {v4, v3}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 395
    .line 396
    .line 397
    move-result-object v3

    .line 398
    invoke-virtual {v2, v3}, Loki;->O(Lojj;)V

    .line 399
    .line 400
    .line 401
    invoke-static {v2}, Lpjh;->H(Loki;)Lpfg;

    .line 402
    .line 403
    .line 404
    move-result-object v2

    .line 405
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 406
    .line 407
    .line 408
    move-result v1

    .line 409
    sub-int/2addr v1, v6

    .line 410
    invoke-interface {v2, v1, v0}, Lpfg;->G(II)Z

    .line 411
    .line 412
    .line 413
    :cond_4
    iput-boolean v5, p0, Lfgp;->J:Z

    .line 414
    .line 415
    return-void

    .line 416
    :pswitch_e
    iget-object p0, p0, Lffl;->a:Ljava/lang/Object;

    .line 417
    .line 418
    check-cast p0, Lfgp;

    .line 419
    .line 420
    iget-object v0, p0, Lfgp;->D:Lfeg;

    .line 421
    .line 422
    iget-object v1, v0, Lfeg;->b:Lbwc;

    .line 423
    .line 424
    iget v1, v1, Lbwc;->a:F

    .line 425
    .line 426
    float-to-int v1, v1

    .line 427
    iput v1, p0, Lfgp;->r:I

    .line 428
    .line 429
    iget-object v0, v0, Lfeg;->c:Lbwc;

    .line 430
    .line 431
    iget v0, v0, Lbwc;->a:F

    .line 432
    .line 433
    float-to-int v0, v0

    .line 434
    iput v0, p0, Lfgp;->s:I

    .line 435
    .line 436
    invoke-virtual {p0, v4}, Lfgp;->t(Z)V

    .line 437
    .line 438
    .line 439
    return-void

    .line 440
    :pswitch_f
    iget-object p0, p0, Lffl;->a:Ljava/lang/Object;

    .line 441
    .line 442
    check-cast p0, Lfgp;

    .line 443
    .line 444
    iget-object v0, p0, Lfgp;->F:Landroid/animation/ValueAnimator;

    .line 445
    .line 446
    if-eqz v0, :cond_5

    .line 447
    .line 448
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->cancel()V

    .line 449
    .line 450
    .line 451
    :cond_5
    iget-object p0, p0, Lfgp;->G:Lfgn;

    .line 452
    .line 453
    if-eqz p0, :cond_9

    .line 454
    .line 455
    const/4 v0, 0x0

    .line 456
    invoke-virtual {p0, v0}, Lfgn;->a(F)V

    .line 457
    .line 458
    .line 459
    return-void

    .line 460
    :pswitch_10
    iget-object p0, p0, Lffl;->a:Ljava/lang/Object;

    .line 461
    .line 462
    check-cast p0, Lfgp;

    .line 463
    .line 464
    invoke-virtual {p0, v5}, Lfgp;->i(Z)V

    .line 465
    .line 466
    .line 467
    return-void

    .line 468
    :pswitch_11
    sget-object v0, Lfgp;->a:Lxhg;

    .line 469
    .line 470
    iget-object p0, p0, Lffl;->a:Ljava/lang/Object;

    .line 471
    .line 472
    if-eqz p0, :cond_9

    .line 473
    .line 474
    sget-object v0, Lfhh;->g:Lfhh;

    .line 475
    .line 476
    new-array v1, v4, [Ljava/lang/Object;

    .line 477
    .line 478
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 479
    .line 480
    .line 481
    return-void

    .line 482
    :pswitch_12
    iget-object p0, p0, Lffl;->a:Ljava/lang/Object;

    .line 483
    .line 484
    move-object v0, p0

    .line 485
    check-cast v0, Lffr;

    .line 486
    .line 487
    iput-boolean v5, v0, Lffr;->D:Z

    .line 488
    .line 489
    move-object v3, p0

    .line 490
    check-cast v3, Lojv;

    .line 491
    .line 492
    invoke-virtual {v3}, Lojv;->ah()Z

    .line 493
    .line 494
    .line 495
    move-result v4

    .line 496
    if-nez v4, :cond_9

    .line 497
    .line 498
    invoke-virtual {v3}, Lojv;->ai()Z

    .line 499
    .line 500
    .line 501
    move-result v4

    .line 502
    if-eqz v4, :cond_6

    .line 503
    .line 504
    iget-boolean v4, v0, Lffr;->C:Z

    .line 505
    .line 506
    if-eqz v4, :cond_6

    .line 507
    .line 508
    invoke-virtual {v3}, Lojv;->aj()Loki;

    .line 509
    .line 510
    .line 511
    move-result-object v4

    .line 512
    invoke-virtual {v4, p0}, Loki;->b(Lnzf;)V

    .line 513
    .line 514
    .line 515
    :cond_6
    sget-object v4, Lffr;->a:Lxhg;

    .line 516
    .line 517
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 518
    .line 519
    .line 520
    move-result-object v4

    .line 521
    check-cast v4, Lxhd;

    .line 522
    .line 523
    const-string v5, "onSuccessfulDownload"

    .line 524
    .line 525
    const/16 v6, 0x231

    .line 526
    .line 527
    invoke-interface {v4, v2, v5, v6, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 528
    .line 529
    .line 530
    move-result-object v1

    .line 531
    check-cast v1, Lxhd;

    .line 532
    .line 533
    const-string v2, "feature %s is downloaded. start prewarm."

    .line 534
    .line 535
    sget-object v4, Lcom/google/android/libraries/inputmethod/staticflag/AllFlags;->SIGNBOARDMODULENAME:Ljava/lang/String;

    .line 536
    .line 537
    invoke-interface {v1, v2, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 538
    .line 539
    .line 540
    invoke-virtual {v3}, Lojv;->aj()Loki;

    .line 541
    .line 542
    .line 543
    move-result-object v1

    .line 544
    invoke-virtual {v1}, Loki;->j()Landroid/content/Context;

    .line 545
    .line 546
    .line 547
    move-result-object v1

    .line 548
    invoke-virtual {v0, v1}, Lffr;->u(Landroid/content/Context;)V

    .line 549
    .line 550
    .line 551
    iget-object v1, v3, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 552
    .line 553
    invoke-virtual {v3}, Lojv;->ai()Z

    .line 554
    .line 555
    .line 556
    move-result v2

    .line 557
    if-eqz v2, :cond_7

    .line 558
    .line 559
    if-eqz v1, :cond_7

    .line 560
    .line 561
    iget-object v2, v0, Lffr;->f:Lfgp;

    .line 562
    .line 563
    iget-boolean v3, v0, Lffr;->C:Z

    .line 564
    .line 565
    invoke-virtual {v2, v1, v3}, Lfgp;->k(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 566
    .line 567
    .line 568
    :cond_7
    iget-object v0, v0, Lffr;->f:Lfgp;

    .line 569
    .line 570
    new-instance v1, Lfcw;

    .line 571
    .line 572
    const/16 v2, 0xd

    .line 573
    .line 574
    invoke-direct {v1, p0, v2}, Lfcw;-><init>(Ljava/lang/Object;I)V

    .line 575
    .line 576
    .line 577
    invoke-virtual {v0, v1}, Lfgp;->m(Ljava/lang/Runnable;)V

    .line 578
    .line 579
    .line 580
    goto :goto_1

    .line 581
    :pswitch_13
    iget-object p0, p0, Lffl;->a:Ljava/lang/Object;

    .line 582
    .line 583
    move-object v0, p0

    .line 584
    check-cast v0, Lojv;

    .line 585
    .line 586
    invoke-virtual {v0}, Lojv;->ah()Z

    .line 587
    .line 588
    .line 589
    move-result v3

    .line 590
    if-nez v3, :cond_9

    .line 591
    .line 592
    sget-object v3, Lffr;->a:Lxhg;

    .line 593
    .line 594
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 595
    .line 596
    .line 597
    move-result-object v3

    .line 598
    check-cast v3, Lxhd;

    .line 599
    .line 600
    const-string v6, "onDownloadFailed"

    .line 601
    .line 602
    const/16 v7, 0x24f

    .line 603
    .line 604
    invoke-interface {v3, v2, v6, v7, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 605
    .line 606
    .line 607
    move-result-object v1

    .line 608
    check-cast v1, Lxhd;

    .line 609
    .line 610
    const-string v2, "feature %s download failed"

    .line 611
    .line 612
    sget-object v3, Lcom/google/android/libraries/inputmethod/staticflag/AllFlags;->SIGNBOARDMODULENAME:Ljava/lang/String;

    .line 613
    .line 614
    invoke-interface {v1, v2, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 615
    .line 616
    .line 617
    check-cast p0, Lffr;

    .line 618
    .line 619
    iget-object v1, p0, Lffr;->K:Lfeo;

    .line 620
    .line 621
    invoke-virtual {v1}, Lfeo;->a()V

    .line 622
    .line 623
    .line 624
    invoke-virtual {v0}, Lojv;->ai()Z

    .line 625
    .line 626
    .line 627
    move-result v1

    .line 628
    if-eqz v1, :cond_8

    .line 629
    .line 630
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 631
    .line 632
    .line 633
    move-result-object v0

    .line 634
    invoke-virtual {v0}, Loki;->j()Landroid/content/Context;

    .line 635
    .line 636
    .line 637
    move-result-object v0

    .line 638
    const v1, 0x7f140d2c

    .line 639
    .line 640
    .line 641
    new-array v2, v4, [Ljava/lang/Object;

    .line 642
    .line 643
    invoke-static {v0, v5, v1, v2}, Lnrp;->ai(Landroid/content/Context;II[Ljava/lang/Object;)V

    .line 644
    .line 645
    .line 646
    :cond_8
    iput-boolean v4, p0, Lffr;->m:Z

    .line 647
    .line 648
    :cond_9
    :goto_1
    return-void

    .line 649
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

    .line 650
    .line 651
    .line 652
    .line 653
    .line 654
    .line 655
    .line 656
    .line 657
    .line 658
    .line 659
    .line 660
    .line 661
    .line 662
    .line 663
    .line 664
    .line 665
    .line 666
    .line 667
    .line 668
    .line 669
    .line 670
    .line 671
    .line 672
    .line 673
    .line 674
    .line 675
    .line 676
    .line 677
    .line 678
    .line 679
    .line 680
    .line 681
    .line 682
    .line 683
    .line 684
    .line 685
    .line 686
    .line 687
    .line 688
    .line 689
    .line 690
    .line 691
    .line 692
    .line 693
    :array_0
    .array-data 4
        0x0
        0x3f800000    # 1.0f
    .end array-data
.end method
