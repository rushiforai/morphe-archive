.class public final Llkx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacjv;I)V
    .locals 0

    .line 1
    iput p2, p0, Llkx;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Llkx;->a:Ljava/lang/Object;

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
    iput p2, p0, Llkx;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Llkx;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lllw;I)V
    .locals 0

    .line 13
    iput p2, p0, Llkx;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Llkx;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lmgk;I)V
    .locals 0

    .line 14
    iput p2, p0, Llkx;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Llkx;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 13

    .line 1
    iget v0, p0, Llkx;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const/4 v2, 0x5

    .line 5
    const/4 v3, 0x2

    .line 6
    const/4 v4, 0x1

    .line 7
    const/4 v5, 0x0

    .line 8
    const/4 v6, 0x0

    .line 9
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Llkx;->a:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast p0, Lmsv;

    .line 15
    .line 16
    iput-boolean v6, p0, Lmsv;->j:Z

    .line 17
    .line 18
    iput-object v5, p0, Lmsv;->k:Ljava/util/concurrent/Future;

    .line 19
    .line 20
    return-void

    .line 21
    :pswitch_0
    iget-object p0, p0, Llkx;->a:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p0, Lmsk;

    .line 24
    .line 25
    iget-object v0, p0, Lmsk;->k:Ljava/lang/Runnable;

    .line 26
    .line 27
    invoke-static {v0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 28
    .line 29
    .line 30
    invoke-static {}, Lmtq;->y()Z

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    if-nez v0, :cond_9

    .line 35
    .line 36
    invoke-virtual {p0}, Lmsk;->o()Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    iget-object v1, p0, Lmsk;->f:Lmse;

    .line 41
    .line 42
    invoke-virtual {p0, v1}, Lmsk;->n(Lmse;)Z

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    if-nez v0, :cond_0

    .line 47
    .line 48
    if-eqz v1, :cond_9

    .line 49
    .line 50
    :cond_0
    invoke-virtual {p0}, Lmsk;->f()V

    .line 51
    .line 52
    .line 53
    xor-int/lit8 v1, v0, 0x1

    .line 54
    .line 55
    invoke-static {}, Laakf;->l()Lpho;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    if-eqz v2, :cond_2

    .line 60
    .line 61
    invoke-interface {v2}, Lpho;->a()Landroid/content/Context;

    .line 62
    .line 63
    .line 64
    move-result-object v2

    .line 65
    new-instance v7, Landroid/view/ContextThemeWrapper;

    .line 66
    .line 67
    const v8, 0x7f150be7

    .line 68
    .line 69
    .line 70
    invoke-direct {v7, v2, v8}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 71
    .line 72
    .line 73
    const-string v8, "layout_inflater"

    .line 74
    .line 75
    invoke-virtual {v7, v8}, Landroid/view/ContextThemeWrapper;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v7

    .line 79
    check-cast v7, Landroid/view/LayoutInflater;

    .line 80
    .line 81
    if-eqz v7, :cond_2

    .line 82
    .line 83
    if-nez v0, :cond_1

    .line 84
    .line 85
    const v5, 0x7f0e0608

    .line 86
    .line 87
    .line 88
    goto :goto_0

    .line 89
    :cond_1
    const v5, 0x7f0e0607

    .line 90
    .line 91
    .line 92
    :goto_0
    new-instance v8, Landroid/widget/FrameLayout;

    .line 93
    .line 94
    invoke-direct {v8, v2}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 95
    .line 96
    .line 97
    invoke-virtual {v7, v5, v8, v6}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 98
    .line 99
    .line 100
    move-result-object v5

    .line 101
    iget-object v2, p0, Lmsk;->f:Lmse;

    .line 102
    .line 103
    invoke-static {v5, v2, v1, v6}, Lmsk;->k(Landroid/view/View;Lmse;ZZ)V

    .line 104
    .line 105
    .line 106
    :cond_2
    if-eqz v5, :cond_9

    .line 107
    .line 108
    iget-object v2, p0, Lmsk;->a:Lpjq;

    .line 109
    .line 110
    invoke-virtual {v2}, Lpjq;->a()Landroid/os/IBinder;

    .line 111
    .line 112
    .line 113
    move-result-object v7

    .line 114
    if-eqz v7, :cond_9

    .line 115
    .line 116
    new-instance v8, Landroid/view/WindowManager$LayoutParams;

    .line 117
    .line 118
    invoke-direct {v8}, Landroid/view/WindowManager$LayoutParams;-><init>()V

    .line 119
    .line 120
    .line 121
    const/16 v9, 0x118

    .line 122
    .line 123
    iput v9, v8, Landroid/view/WindowManager$LayoutParams;->flags:I

    .line 124
    .line 125
    const/16 v9, 0x7db

    .line 126
    .line 127
    iput v9, v8, Landroid/view/WindowManager$LayoutParams;->type:I

    .line 128
    .line 129
    iput-object v7, v8, Landroid/view/WindowManager$LayoutParams;->token:Landroid/os/IBinder;

    .line 130
    .line 131
    const/4 v7, -0x2

    .line 132
    iput v7, v8, Landroid/view/WindowManager$LayoutParams;->width:I

    .line 133
    .line 134
    iput v7, v8, Landroid/view/WindowManager$LayoutParams;->height:I

    .line 135
    .line 136
    const v7, 0x800033

    .line 137
    .line 138
    .line 139
    iput v7, v8, Landroid/view/WindowManager$LayoutParams;->gravity:I

    .line 140
    .line 141
    iget-object v7, p0, Lmsk;->d:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 142
    .line 143
    if-eqz v0, :cond_3

    .line 144
    .line 145
    invoke-virtual {v2}, Lpjq;->ad()Landroid/content/Context;

    .line 146
    .line 147
    .line 148
    move-result-object v2

    .line 149
    invoke-static {v2, v7}, Lrfl;->D(Landroid/content/Context;Landroid/view/inputmethod/CursorAnchorInfo;)Z

    .line 150
    .line 151
    .line 152
    move-result v2

    .line 153
    if-eqz v2, :cond_9

    .line 154
    .line 155
    :cond_3
    iget-object v2, p0, Lmsk;->f:Lmse;

    .line 156
    .line 157
    if-eqz v2, :cond_5

    .line 158
    .line 159
    if-nez v0, :cond_4

    .line 160
    .line 161
    new-instance v0, Landroid/graphics/Rect;

    .line 162
    .line 163
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 164
    .line 165
    .line 166
    invoke-static {v0}, Ltsh;->A(Landroid/graphics/Rect;)V

    .line 167
    .line 168
    .line 169
    invoke-static {v5, v0}, Ltrw;->e(Landroid/view/View;Landroid/graphics/Rect;)Landroid/util/Size;

    .line 170
    .line 171
    .line 172
    move-result-object v7

    .line 173
    invoke-virtual {v5}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 174
    .line 175
    .line 176
    move-result-object v9

    .line 177
    invoke-virtual {v9}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 178
    .line 179
    .line 180
    move-result-object v9

    .line 181
    const v10, 0x7f070845

    .line 182
    .line 183
    .line 184
    invoke-virtual {v9, v10}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 185
    .line 186
    .line 187
    move-result v9

    .line 188
    invoke-virtual {v0}, Landroid/graphics/Rect;->centerX()I

    .line 189
    .line 190
    .line 191
    move-result v10

    .line 192
    invoke-virtual {v7}, Landroid/util/Size;->getWidth()I

    .line 193
    .line 194
    .line 195
    move-result v11

    .line 196
    div-int/2addr v11, v3

    .line 197
    sub-int/2addr v10, v11

    .line 198
    iput v10, v8, Landroid/view/WindowManager$LayoutParams;->x:I

    .line 199
    .line 200
    iget v0, v0, Landroid/graphics/Rect;->bottom:I

    .line 201
    .line 202
    sub-int/2addr v0, v9

    .line 203
    invoke-virtual {v7}, Landroid/util/Size;->getHeight()I

    .line 204
    .line 205
    .line 206
    move-result v3

    .line 207
    sub-int/2addr v0, v3

    .line 208
    iput v0, v8, Landroid/view/WindowManager$LayoutParams;->y:I

    .line 209
    .line 210
    iget-object v0, p0, Lmsk;->b:Lqhw;

    .line 211
    .line 212
    sget-object v3, Lmsf;->b:Lmsf;

    .line 213
    .line 214
    iget-object v2, v2, Lmse;->d:Lmsd;

    .line 215
    .line 216
    new-array v4, v4, [Ljava/lang/Object;

    .line 217
    .line 218
    aput-object v2, v4, v6

    .line 219
    .line 220
    invoke-interface {v0, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 221
    .line 222
    .line 223
    goto :goto_1

    .line 224
    :cond_4
    if-eqz v7, :cond_5

    .line 225
    .line 226
    invoke-static {v5, v8, v7}, Lmsk;->l(Landroid/view/View;Landroid/view/WindowManager$LayoutParams;Landroid/view/inputmethod/CursorAnchorInfo;)V

    .line 227
    .line 228
    .line 229
    iget-object v0, p0, Lmsk;->b:Lqhw;

    .line 230
    .line 231
    sget-object v3, Lmsf;->a:Lmsf;

    .line 232
    .line 233
    iget-object v2, v2, Lmse;->d:Lmsd;

    .line 234
    .line 235
    new-array v4, v4, [Ljava/lang/Object;

    .line 236
    .line 237
    aput-object v2, v4, v6

    .line 238
    .line 239
    invoke-interface {v0, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 240
    .line 241
    .line 242
    :cond_5
    :goto_1
    iget-object v0, p0, Lmsk;->e:Landroid/view/View;

    .line 243
    .line 244
    invoke-virtual {p0, v0}, Lmsk;->e(Landroid/view/View;)V

    .line 245
    .line 246
    .line 247
    invoke-virtual {p0, v5, v8}, Lmsk;->m(Landroid/view/View;Landroid/view/WindowManager$LayoutParams;)Z

    .line 248
    .line 249
    .line 250
    move-result v0

    .line 251
    if-eqz v0, :cond_9

    .line 252
    .line 253
    iput-object v5, p0, Lmsk;->e:Landroid/view/View;

    .line 254
    .line 255
    new-instance v0, Lmsi;

    .line 256
    .line 257
    invoke-direct {v0, p0, v1}, Lmsi;-><init>(Lmsk;Z)V

    .line 258
    .line 259
    .line 260
    invoke-virtual {v5, v0}, Landroid/view/View;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 261
    .line 262
    .line 263
    return-void

    .line 264
    :pswitch_1
    iget-object p0, p0, Llkx;->a:Ljava/lang/Object;

    .line 265
    .line 266
    check-cast p0, Lmsk;

    .line 267
    .line 268
    iget-object v0, p0, Lmsk;->k:Ljava/lang/Runnable;

    .line 269
    .line 270
    invoke-static {v0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 271
    .line 272
    .line 273
    invoke-virtual {p0}, Lmsk;->b()Landroid/view/WindowManager;

    .line 274
    .line 275
    .line 276
    move-result-object v0

    .line 277
    iput-object v0, p0, Lmsk;->c:Landroid/view/WindowManager;

    .line 278
    .line 279
    iget-object v0, p0, Lmsk;->e:Landroid/view/View;

    .line 280
    .line 281
    if-eqz v0, :cond_9

    .line 282
    .line 283
    iget-object v1, p0, Lmsk;->c:Landroid/view/WindowManager;

    .line 284
    .line 285
    if-eqz v1, :cond_9

    .line 286
    .line 287
    invoke-virtual {v0}, Landroid/view/View;->isAttachedToWindow()Z

    .line 288
    .line 289
    .line 290
    move-result v0

    .line 291
    if-eqz v0, :cond_9

    .line 292
    .line 293
    iget-object v0, p0, Lmsk;->e:Landroid/view/View;

    .line 294
    .line 295
    iget-object v1, p0, Lmsk;->h:Landroid/view/animation/Animation;

    .line 296
    .line 297
    if-eqz v1, :cond_6

    .line 298
    .line 299
    invoke-virtual {v1}, Landroid/view/animation/Animation;->hasStarted()Z

    .line 300
    .line 301
    .line 302
    move-result v1

    .line 303
    if-nez v1, :cond_9

    .line 304
    .line 305
    :cond_6
    const v1, 0x7f0b03e9

    .line 306
    .line 307
    .line 308
    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 309
    .line 310
    .line 311
    move-result-object v1

    .line 312
    check-cast v1, Landroid/view/ViewGroup;

    .line 313
    .line 314
    invoke-static {v1}, Lmsk;->a(Landroid/view/View;)Landroid/view/View;

    .line 315
    .line 316
    .line 317
    move-result-object v2

    .line 318
    new-array v3, v3, [F

    .line 319
    .line 320
    fill-array-data v3, :array_0

    .line 321
    .line 322
    .line 323
    const-string v4, "alpha"

    .line 324
    .line 325
    invoke-static {v2, v4, v3}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    .line 326
    .line 327
    .line 328
    move-result-object v2

    .line 329
    iget v3, p0, Lmsk;->i:I

    .line 330
    .line 331
    int-to-long v3, v3

    .line 332
    invoke-virtual {v2, v3, v4}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    .line 333
    .line 334
    .line 335
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 336
    .line 337
    .line 338
    move-result-object v0

    .line 339
    const v3, 0x7f01003a

    .line 340
    .line 341
    .line 342
    invoke-static {v0, v3}, Landroid/view/animation/AnimationUtils;->loadAnimation(Landroid/content/Context;I)Landroid/view/animation/Animation;

    .line 343
    .line 344
    .line 345
    move-result-object v0

    .line 346
    new-instance v3, Lmsj;

    .line 347
    .line 348
    invoke-direct {v3, p0, v1}, Lmsj;-><init>(Lmsk;Landroid/view/ViewGroup;)V

    .line 349
    .line 350
    .line 351
    invoke-virtual {v0, v3}, Landroid/view/animation/Animation;->setAnimationListener(Landroid/view/animation/Animation$AnimationListener;)V

    .line 352
    .line 353
    .line 354
    iput-object v0, p0, Lmsk;->h:Landroid/view/animation/Animation;

    .line 355
    .line 356
    invoke-virtual {v1, v0}, Landroid/view/ViewGroup;->startAnimation(Landroid/view/animation/Animation;)V

    .line 357
    .line 358
    .line 359
    invoke-virtual {v2}, Landroid/animation/ObjectAnimator;->start()V

    .line 360
    .line 361
    .line 362
    return-void

    .line 363
    :pswitch_2
    iget-object p0, p0, Llkx;->a:Ljava/lang/Object;

    .line 364
    .line 365
    invoke-static {p0}, Lmts;->a(Lpjl;)V

    .line 366
    .line 367
    .line 368
    return-void

    .line 369
    :pswitch_3
    iget-object p0, p0, Llkx;->a:Ljava/lang/Object;

    .line 370
    .line 371
    check-cast p0, Lmrr;

    .line 372
    .line 373
    iput-object v5, p0, Lmrr;->m:Ljava/lang/Runnable;

    .line 374
    .line 375
    invoke-virtual {p0}, Lmrr;->t()V

    .line 376
    .line 377
    .line 378
    return-void

    .line 379
    :pswitch_4
    sget v0, Lqht;->a:I

    .line 380
    .line 381
    sget-object v0, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 382
    .line 383
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 384
    .line 385
    .line 386
    move-result-object v0

    .line 387
    check-cast v0, Lqhw;

    .line 388
    .line 389
    iget-object p0, p0, Llkx;->a:Ljava/lang/Object;

    .line 390
    .line 391
    sget-object v5, Lmqw;->b:Lmqw;

    .line 392
    .line 393
    check-cast p0, Lmrb;

    .line 394
    .line 395
    iget-boolean v7, p0, Lmrb;->g:Z

    .line 396
    .line 397
    invoke-static {v7}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 398
    .line 399
    .line 400
    move-result-object v7

    .line 401
    new-array v2, v2, [Ljava/lang/Object;

    .line 402
    .line 403
    aput-object v7, v2, v6

    .line 404
    .line 405
    iget-boolean v6, p0, Lmrb;->e:Z

    .line 406
    .line 407
    invoke-static {v6}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 408
    .line 409
    .line 410
    move-result-object v6

    .line 411
    aput-object v6, v2, v4

    .line 412
    .line 413
    invoke-virtual {p0}, Lmrb;->a()F

    .line 414
    .line 415
    .line 416
    move-result v4

    .line 417
    invoke-static {v4}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 418
    .line 419
    .line 420
    move-result-object v4

    .line 421
    aput-object v4, v2, v3

    .line 422
    .line 423
    invoke-virtual {p0}, Lmrb;->o()Z

    .line 424
    .line 425
    .line 426
    move-result v3

    .line 427
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 428
    .line 429
    .line 430
    move-result-object v3

    .line 431
    aput-object v3, v2, v1

    .line 432
    .line 433
    invoke-virtual {p0}, Lmrb;->p()Z

    .line 434
    .line 435
    .line 436
    move-result p0

    .line 437
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 438
    .line 439
    .line 440
    move-result-object p0

    .line 441
    const/4 v1, 0x4

    .line 442
    aput-object p0, v2, v1

    .line 443
    .line 444
    invoke-interface {v0, v5, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 445
    .line 446
    .line 447
    return-void

    .line 448
    :pswitch_5
    iget-object p0, p0, Llkx;->a:Ljava/lang/Object;

    .line 449
    .line 450
    check-cast p0, Landroid/view/View;

    .line 451
    .line 452
    const/16 v0, 0x80

    .line 453
    .line 454
    invoke-virtual {p0, v0}, Landroid/view/View;->sendAccessibilityEvent(I)V

    .line 455
    .line 456
    .line 457
    return-void

    .line 458
    :pswitch_6
    iget-object p0, p0, Llkx;->a:Ljava/lang/Object;

    .line 459
    .line 460
    move-object v0, p0

    .line 461
    check-cast v0, Lmou;

    .line 462
    .line 463
    iget-boolean v1, v0, Lmou;->c:Z

    .line 464
    .line 465
    const-string v11, "ThreadSafeStreamObserverImpl.java"

    .line 466
    .line 467
    if-nez v1, :cond_7

    .line 468
    .line 469
    iput-boolean v4, v0, Lmou;->c:Z

    .line 470
    .line 471
    :try_start_0
    move-object v0, p0

    .line 472
    check-cast v0, Lmou;

    .line 473
    .line 474
    iget-object v0, v0, Lmou;->b:Lacsc;

    .line 475
    .line 476
    invoke-interface {v0}, Lacsc;->a()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 477
    .line 478
    .line 479
    return-void

    .line 480
    :catchall_0
    move-exception v0

    .line 481
    move-object v12, v0

    .line 482
    :try_start_1
    check-cast p0, Lmou;

    .line 483
    .line 484
    iget-object p0, p0, Lmou;->b:Lacsc;

    .line 485
    .line 486
    invoke-interface {p0, v12}, Lacsc;->b(Ljava/lang/Throwable;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 487
    .line 488
    .line 489
    goto :goto_2

    .line 490
    :catchall_1
    move-exception v0

    .line 491
    move-object p0, v0

    .line 492
    invoke-virtual {v12, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 493
    .line 494
    .line 495
    :goto_2
    sget-object p0, Lmou;->a:Lxhg;

    .line 496
    .line 497
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 498
    .line 499
    .line 500
    move-result-object v5

    .line 501
    invoke-virtual {v12}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 502
    .line 503
    .line 504
    move-result-object v7

    .line 505
    const-string v8, "com/google/android/libraries/assistant/apa/utils/grpc/stream/ThreadSafeStreamObserverImpl"

    .line 506
    .line 507
    const-string v9, "onCompleted"

    .line 508
    .line 509
    const-string v6, "%s"

    .line 510
    .line 511
    const/16 v10, 0x64

    .line 512
    .line 513
    invoke-static/range {v5 .. v12}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 514
    .line 515
    .line 516
    return-void

    .line 517
    :cond_7
    sget-object p0, Lmou;->a:Lxhg;

    .line 518
    .line 519
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 520
    .line 521
    .line 522
    move-result-object p0

    .line 523
    check-cast p0, Lxhd;

    .line 524
    .line 525
    const-string v0, "com/google/android/libraries/assistant/apa/utils/grpc/stream/ThreadSafeStreamObserverImpl"

    .line 526
    .line 527
    const-string v1, "onCompleted"

    .line 528
    .line 529
    const/16 v2, 0x67

    .line 530
    .line 531
    invoke-interface {p0, v0, v1, v2, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 532
    .line 533
    .line 534
    move-result-object p0

    .line 535
    check-cast p0, Lxhd;

    .line 536
    .line 537
    const-string v0, "Received onCompleted after the stream has ended."

    .line 538
    .line 539
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 540
    .line 541
    .line 542
    return-void

    .line 543
    :pswitch_7
    const-wide/32 v0, 0x927c0

    .line 544
    .line 545
    .line 546
    :try_start_2
    invoke-static {v0, v1}, Ljava/lang/Thread;->sleep(J)V
    :try_end_2
    .catch Ljava/lang/InterruptedException; {:try_start_2 .. :try_end_2} :catch_0

    .line 547
    .line 548
    .line 549
    goto :goto_3

    .line 550
    :catch_0
    move-exception v0

    .line 551
    const-string v1, "AppDoctorRestartUtil"

    .line 552
    .line 553
    const-string v2, "Interrupted. Killing processes now."

    .line 554
    .line 555
    invoke-static {v1, v2, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 556
    .line 557
    .line 558
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 559
    .line 560
    .line 561
    move-result-object v0

    .line 562
    invoke-virtual {v0}, Ljava/lang/Thread;->interrupt()V

    .line 563
    .line 564
    .line 565
    :goto_3
    iget-object p0, p0, Llkx;->a:Ljava/lang/Object;

    .line 566
    .line 567
    check-cast p0, Landroid/content/Context;

    .line 568
    .line 569
    invoke-static {p0}, Lmof;->a(Landroid/content/Context;)V

    .line 570
    .line 571
    .line 572
    invoke-static {}, Lmof;->b()V

    .line 573
    .line 574
    .line 575
    return-void

    .line 576
    :pswitch_8
    new-instance v0, Ljava/util/concurrent/TimeoutException;

    .line 577
    .line 578
    invoke-direct {v0}, Ljava/util/concurrent/TimeoutException;-><init>()V

    .line 579
    .line 580
    .line 581
    iget-object p0, p0, Llkx;->a:Ljava/lang/Object;

    .line 582
    .line 583
    check-cast p0, Llhc;

    .line 584
    .line 585
    invoke-virtual {p0, v0}, Llhc;->k(Ljava/lang/Exception;)V

    .line 586
    .line 587
    .line 588
    return-void

    .line 589
    :pswitch_9
    iget-object p0, p0, Llkx;->a:Ljava/lang/Object;

    .line 590
    .line 591
    move-object v0, p0

    .line 592
    check-cast v0, Lmgk;

    .line 593
    .line 594
    iget-object v1, v0, Lmgk;->a:Ljava/lang/Object;

    .line 595
    .line 596
    monitor-enter v1

    .line 597
    :try_start_3
    check-cast p0, Lmgk;

    .line 598
    .line 599
    iget-object p0, p0, Lmgk;->b:Lmgl;

    .line 600
    .line 601
    if-eqz p0, :cond_8

    .line 602
    .line 603
    invoke-interface {p0}, Lmgl;->c()V

    .line 604
    .line 605
    .line 606
    :cond_8
    monitor-exit v1

    .line 607
    return-void

    .line 608
    :goto_4
    monitor-exit v1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 609
    throw p0

    .line 610
    :catchall_2
    move-exception v0

    .line 611
    move-object p0, v0

    .line 612
    goto :goto_4

    .line 613
    :pswitch_a
    iget-object p0, p0, Llkx;->a:Ljava/lang/Object;

    .line 614
    .line 615
    check-cast p0, Lcom/google/android/gms/learning/internal/training/InAppJobService;

    .line 616
    .line 617
    invoke-static {p0}, Lcom/google/android/gms/learning/internal/training/InAppJobService;->$r8$lambda$TMu87mPSY2GHMy4kocmAHvwt6JY(Lcom/google/android/gms/learning/internal/training/InAppJobService;)V

    .line 618
    .line 619
    .line 620
    return-void

    .line 621
    :pswitch_b
    sget v0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->a:I

    .line 622
    .line 623
    iget-object p0, p0, Llkx;->a:Ljava/lang/Object;

    .line 624
    .line 625
    if-eqz p0, :cond_9

    .line 626
    .line 627
    check-cast p0, Luer;

    .line 628
    .line 629
    invoke-virtual {p0}, Luer;->close()V

    .line 630
    .line 631
    .line 632
    return-void

    .line 633
    :pswitch_c
    iget-object p0, p0, Llkx;->a:Ljava/lang/Object;

    .line 634
    .line 635
    if-eqz p0, :cond_9

    .line 636
    .line 637
    check-cast p0, Luer;

    .line 638
    .line 639
    invoke-virtual {p0}, Luer;->close()V

    .line 640
    .line 641
    .line 642
    return-void

    .line 643
    :pswitch_d
    iget-object p0, p0, Llkx;->a:Ljava/lang/Object;

    .line 644
    .line 645
    :try_start_4
    new-instance v0, Lcom/google/android/gms/common/api/Status;

    .line 646
    .line 647
    invoke-direct {v0, v6, v5, v5, v5}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 648
    .line 649
    .line 650
    invoke-interface {p0, v0}, Llli;->b(Lcom/google/android/gms/common/api/Status;)V
    :try_end_4
    .catch Landroid/os/RemoteException; {:try_start_4 .. :try_end_4} :catch_1

    .line 651
    .line 652
    .line 653
    return-void

    .line 654
    :catch_1
    move-exception v0

    .line 655
    move-object p0, v0

    .line 656
    const-string v0, "ExmplStrChkngIterator"

    .line 657
    .line 658
    const-string v1, "Failed to call close IStatusCallback"

    .line 659
    .line 660
    invoke-static {v0, v1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 661
    .line 662
    .line 663
    return-void

    .line 664
    :pswitch_e
    iget-object p0, p0, Llkx;->a:Ljava/lang/Object;

    .line 665
    .line 666
    :try_start_5
    move-object v0, p0

    .line 667
    check-cast v0, Llvc;

    .line 668
    .line 669
    iget-object v0, v0, Llvc;->a:Llys;

    .line 670
    .line 671
    new-instance v1, Llyr;

    .line 672
    .line 673
    check-cast p0, Llvc;

    .line 674
    .line 675
    invoke-direct {v1, p0, v6}, Llyr;-><init>(Llvc;I)V

    .line 676
    .line 677
    .line 678
    invoke-virtual {v0}, Lemk;->a()Landroid/os/Parcel;

    .line 679
    .line 680
    .line 681
    move-result-object p0

    .line 682
    invoke-static {p0, v1}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 683
    .line 684
    .line 685
    invoke-virtual {v0, v3, p0}, Lemk;->C(ILandroid/os/Parcel;)V
    :try_end_5
    .catch Landroid/os/RemoteException; {:try_start_5 .. :try_end_5} :catch_2

    .line 686
    .line 687
    .line 688
    goto :goto_5

    .line 689
    :catch_2
    move-exception v0

    .line 690
    move-object p0, v0

    .line 691
    new-instance v0, Llvd;

    .line 692
    .line 693
    invoke-direct {v0, p0}, Llvd;-><init>(Ljava/lang/Throwable;)V

    .line 694
    .line 695
    .line 696
    throw v0

    .line 697
    :pswitch_f
    iget-object p0, p0, Llkx;->a:Ljava/lang/Object;

    .line 698
    .line 699
    :try_start_6
    check-cast p0, Llvc;

    .line 700
    .line 701
    iget-object p0, p0, Llvc;->a:Llys;

    .line 702
    .line 703
    invoke-virtual {p0}, Lemk;->a()Landroid/os/Parcel;

    .line 704
    .line 705
    .line 706
    move-result-object v0

    .line 707
    invoke-virtual {p0, v1, v0}, Lemk;->C(ILandroid/os/Parcel;)V
    :try_end_6
    .catch Landroid/os/RemoteException; {:try_start_6 .. :try_end_6} :catch_3

    .line 708
    .line 709
    .line 710
    goto :goto_5

    .line 711
    :catch_3
    move-exception v0

    .line 712
    move-object p0, v0

    .line 713
    new-instance v0, Llvd;

    .line 714
    .line 715
    invoke-direct {v0, p0}, Llvd;-><init>(Ljava/lang/Throwable;)V

    .line 716
    .line 717
    .line 718
    throw v0

    .line 719
    :pswitch_10
    iget-object p0, p0, Llkx;->a:Ljava/lang/Object;

    .line 720
    .line 721
    :try_start_7
    check-cast p0, Llvc;

    .line 722
    .line 723
    iget-object p0, p0, Llvc;->a:Llys;

    .line 724
    .line 725
    invoke-virtual {p0}, Lemk;->a()Landroid/os/Parcel;

    .line 726
    .line 727
    .line 728
    move-result-object v0

    .line 729
    invoke-virtual {p0, v2, v0}, Lemk;->C(ILandroid/os/Parcel;)V
    :try_end_7
    .catch Landroid/os/RemoteException; {:try_start_7 .. :try_end_7} :catch_4

    .line 730
    .line 731
    .line 732
    goto :goto_5

    .line 733
    :catch_4
    move-exception v0

    .line 734
    move-object p0, v0

    .line 735
    new-instance v0, Llvd;

    .line 736
    .line 737
    invoke-direct {v0, p0}, Llvd;-><init>(Ljava/lang/Throwable;)V

    .line 738
    .line 739
    .line 740
    throw v0

    .line 741
    :pswitch_11
    iget-object p0, p0, Llkx;->a:Ljava/lang/Object;

    .line 742
    .line 743
    check-cast p0, Lllw;

    .line 744
    .line 745
    iget-object p0, p0, Lllw;->f:Llla;

    .line 746
    .line 747
    new-instance v0, Llhx;

    .line 748
    .line 749
    const/4 v5, 0x0

    .line 750
    const/4 v6, 0x0

    .line 751
    const/4 v1, 0x1

    .line 752
    const/4 v2, 0x4

    .line 753
    const/4 v3, 0x0

    .line 754
    const/4 v4, 0x0

    .line 755
    invoke-direct/range {v0 .. v6}, Llhx;-><init>(IILandroid/app/PendingIntent;Ljava/lang/String;Ljava/lang/Integer;Landroid/os/Bundle;)V

    .line 756
    .line 757
    .line 758
    invoke-virtual {p0, v0}, Llla;->b(Llhx;)V

    .line 759
    .line 760
    .line 761
    goto :goto_5

    .line 762
    :pswitch_12
    sget-object v0, Llcd;->a:Ljava/util/Set;

    .line 763
    .line 764
    iget-object p0, p0, Llkx;->a:Ljava/lang/Object;

    .line 765
    .line 766
    check-cast p0, Llcd;

    .line 767
    .line 768
    invoke-virtual {p0}, Llcd;->e()V

    .line 769
    .line 770
    .line 771
    goto :goto_5

    .line 772
    :pswitch_13
    iget-object p0, p0, Llkx;->a:Ljava/lang/Object;

    .line 773
    .line 774
    check-cast p0, Lacjv;

    .line 775
    .line 776
    iget-object p0, p0, Lacjv;->a:Ljava/lang/Object;

    .line 777
    .line 778
    check-cast p0, Llky;

    .line 779
    .line 780
    iget-object p0, p0, Llky;->b:Llje;

    .line 781
    .line 782
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 783
    .line 784
    .line 785
    move-result-object v0

    .line 786
    invoke-virtual {v0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 787
    .line 788
    .line 789
    move-result-object v0

    .line 790
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 791
    .line 792
    .line 793
    move-result-object v0

    .line 794
    const-string v1, " disconnecting because it was signed out."

    .line 795
    .line 796
    invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 797
    .line 798
    .line 799
    move-result-object v0

    .line 800
    invoke-interface {p0, v0}, Llje;->l(Ljava/lang/String;)V

    .line 801
    .line 802
    .line 803
    :cond_9
    :goto_5
    return-void

    .line 804
    nop

    .line 805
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

    .line 806
    .line 807
    .line 808
    .line 809
    .line 810
    .line 811
    .line 812
    .line 813
    .line 814
    .line 815
    .line 816
    .line 817
    .line 818
    .line 819
    .line 820
    .line 821
    .line 822
    .line 823
    .line 824
    .line 825
    .line 826
    .line 827
    .line 828
    .line 829
    .line 830
    .line 831
    .line 832
    .line 833
    .line 834
    .line 835
    .line 836
    .line 837
    .line 838
    .line 839
    .line 840
    .line 841
    .line 842
    .line 843
    .line 844
    .line 845
    .line 846
    .line 847
    .line 848
    .line 849
    :array_0
    .array-data 4
        0x3f800000    # 1.0f
        0x0
    .end array-data
.end method
