.class public final synthetic Ljof;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmgp;


# instance fields
.field public final synthetic a:Ljok;


# direct methods
.method public synthetic constructor <init>(Ljok;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljof;->a:Ljok;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final e(Ljava/lang/Object;)V
    .locals 12

    .line 1
    iget-object p0, p0, Ljof;->a:Ljok;

    .line 2
    .line 3
    check-cast p1, Laaqf;

    .line 4
    .line 5
    const/4 v0, 0x4

    .line 6
    iput v0, p0, Ljok;->w:I

    .line 7
    .line 8
    const-string v1, "processBitmap"

    .line 9
    .line 10
    const-string v2, "com/google/android/apps/inputmethod/libs/search/ocr/OcrCaptureKeyboardPeer"

    .line 11
    .line 12
    const/4 v3, 0x0

    .line 13
    const/4 v4, 0x1

    .line 14
    const-string v5, "OcrCaptureKeyboardPeer.java"

    .line 15
    .line 16
    if-eqz p1, :cond_8

    .line 17
    .line 18
    invoke-virtual {p1}, Laaqf;->a()Ljava/util/List;

    .line 19
    .line 20
    .line 21
    move-result-object v6

    .line 22
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    .line 23
    .line 24
    .line 25
    move-result v6

    .line 26
    if-nez v6, :cond_8

    .line 27
    .line 28
    sget-object v6, Ljok;->a:Lxhg;

    .line 29
    .line 30
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object v6

    .line 34
    check-cast v6, Lxhd;

    .line 35
    .line 36
    const/16 v7, 0x20e

    .line 37
    .line 38
    invoke-interface {v6, v2, v1, v7, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    check-cast v1, Lxhd;

    .line 43
    .line 44
    const-string v2, "Text recognizer results available."

    .line 45
    .line 46
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    new-instance v1, Ljov;

    .line 50
    .line 51
    invoke-direct {v1, p1}, Ljov;-><init>(Laaqf;)V

    .line 52
    .line 53
    .line 54
    iput-object v1, p0, Ljok;->r:Ljov;

    .line 55
    .line 56
    iget-object p1, p0, Ljok;->m:Lqhw;

    .line 57
    .line 58
    sget-object v1, Ljow;->f:Ljow;

    .line 59
    .line 60
    iget-object v2, p0, Ljok;->n:Lwsi;

    .line 61
    .line 62
    sget-object v5, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 63
    .line 64
    invoke-virtual {v2, v5}, Lwsi;->a(Ljava/util/concurrent/TimeUnit;)J

    .line 65
    .line 66
    .line 67
    move-result-wide v5

    .line 68
    iget-object v2, p0, Ljok;->r:Ljov;

    .line 69
    .line 70
    iget-object v2, v2, Ljov;->c:Lwyx;

    .line 71
    .line 72
    invoke-static {v2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 73
    .line 74
    .line 75
    move-result-object v2

    .line 76
    invoke-interface {v2}, Lj$/util/stream/Stream;->findFirst()Lj$/util/Optional;

    .line 77
    .line 78
    .line 79
    move-result-object v2

    .line 80
    iget-object v7, p0, Ljok;->r:Ljov;

    .line 81
    .line 82
    iget-object v7, v7, Ljov;->c:Lwyx;

    .line 83
    .line 84
    invoke-virtual {v7}, Lwyx;->isEmpty()Z

    .line 85
    .line 86
    .line 87
    move-result v8

    .line 88
    if-eqz v8, :cond_0

    .line 89
    .line 90
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 91
    .line 92
    .line 93
    move-result-object v7

    .line 94
    goto :goto_0

    .line 95
    :cond_0
    invoke-virtual {v7}, Lwyx;->size()I

    .line 96
    .line 97
    .line 98
    move-result v8

    .line 99
    invoke-virtual {v7, v4, v8}, Lwyx;->c(II)Lwyx;

    .line 100
    .line 101
    .line 102
    move-result-object v7

    .line 103
    invoke-static {v7}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 104
    .line 105
    .line 106
    move-result-object v7

    .line 107
    :goto_0
    invoke-virtual {p0, v5, v6}, Ljok;->a(J)Lxtj;

    .line 108
    .line 109
    .line 110
    move-result-object v5

    .line 111
    sget-object v6, Lxti;->a:Lxti;

    .line 112
    .line 113
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 114
    .line 115
    .line 116
    move-result-object v6

    .line 117
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    new-instance v8, Liqz;

    .line 121
    .line 122
    invoke-direct {v8, v6, v0}, Liqz;-><init>(Ljava/lang/Object;I)V

    .line 123
    .line 124
    .line 125
    invoke-virtual {v2}, Lj$/util/Optional;->isPresent()Z

    .line 126
    .line 127
    .line 128
    move-result v0

    .line 129
    if-ne v4, v0, :cond_1

    .line 130
    .line 131
    invoke-virtual {v2}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object v0

    .line 135
    iget-object v2, v8, Liqz;->a:Ljava/lang/Object;

    .line 136
    .line 137
    check-cast v0, Ljava/lang/String;

    .line 138
    .line 139
    check-cast v2, Laawz;

    .line 140
    .line 141
    invoke-virtual {v2}, Laawz;->O()V

    .line 142
    .line 143
    .line 144
    iget-object v2, v2, Laawz;->b:Laaxe;

    .line 145
    .line 146
    check-cast v2, Lxti;

    .line 147
    .line 148
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    iget v8, v2, Lxti;->b:I

    .line 152
    .line 153
    or-int/2addr v8, v4

    .line 154
    iput v8, v2, Lxti;->b:I

    .line 155
    .line 156
    iput-object v0, v2, Lxti;->c:Ljava/lang/String;

    .line 157
    .line 158
    :cond_1
    invoke-virtual {v7}, Lj$/util/Optional;->isPresent()Z

    .line 159
    .line 160
    .line 161
    move-result v0

    .line 162
    if-eqz v0, :cond_3

    .line 163
    .line 164
    invoke-virtual {v7}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 165
    .line 166
    .line 167
    move-result-object v0

    .line 168
    check-cast v0, Lwyx;

    .line 169
    .line 170
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 171
    .line 172
    .line 173
    move-result v2

    .line 174
    move v7, v3

    .line 175
    :goto_1
    if-ge v7, v2, :cond_3

    .line 176
    .line 177
    invoke-interface {v0, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 178
    .line 179
    .line 180
    move-result-object v8

    .line 181
    check-cast v8, Ljava/lang/String;

    .line 182
    .line 183
    invoke-virtual {v6}, Laawz;->O()V

    .line 184
    .line 185
    .line 186
    iget-object v9, v6, Laawz;->b:Laaxe;

    .line 187
    .line 188
    check-cast v9, Lxti;

    .line 189
    .line 190
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 191
    .line 192
    .line 193
    iget-object v10, v9, Lxti;->d:Laaxu;

    .line 194
    .line 195
    invoke-interface {v10}, Laaxu;->c()Z

    .line 196
    .line 197
    .line 198
    move-result v11

    .line 199
    if-nez v11, :cond_2

    .line 200
    .line 201
    invoke-static {v10}, Laaxe;->E(Laaxu;)Laaxu;

    .line 202
    .line 203
    .line 204
    move-result-object v10

    .line 205
    iput-object v10, v9, Lxti;->d:Laaxu;

    .line 206
    .line 207
    :cond_2
    iget-object v9, v9, Lxti;->d:Laaxu;

    .line 208
    .line 209
    invoke-interface {v9, v8}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 210
    .line 211
    .line 212
    add-int/lit8 v7, v7, 0x1

    .line 213
    .line 214
    goto :goto_1

    .line 215
    :cond_3
    invoke-virtual {v5}, Laaxe;->q()Laawz;

    .line 216
    .line 217
    .line 218
    move-result-object v0

    .line 219
    invoke-virtual {v0}, Laawz;->O()V

    .line 220
    .line 221
    .line 222
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 223
    .line 224
    check-cast v2, Lxtj;

    .line 225
    .line 226
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 227
    .line 228
    .line 229
    move-result-object v5

    .line 230
    check-cast v5, Lxti;

    .line 231
    .line 232
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    iput-object v5, v2, Lxtj;->h:Lxti;

    .line 236
    .line 237
    iget v5, v2, Lxtj;->b:I

    .line 238
    .line 239
    or-int/lit8 v5, v5, 0x40

    .line 240
    .line 241
    iput v5, v2, Lxtj;->b:I

    .line 242
    .line 243
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 244
    .line 245
    .line 246
    move-result-object v0

    .line 247
    check-cast v0, Lxtj;

    .line 248
    .line 249
    new-array v2, v4, [Ljava/lang/Object;

    .line 250
    .line 251
    aput-object v0, v2, v3

    .line 252
    .line 253
    invoke-interface {p1, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 254
    .line 255
    .line 256
    iget-object p1, p0, Ljok;->x:Lnyp;

    .line 257
    .line 258
    iget-object v0, p0, Ljok;->r:Ljov;

    .line 259
    .line 260
    iget-object v1, p1, Lnyp;->b:Ljava/lang/Object;

    .line 261
    .line 262
    check-cast v1, Labql;

    .line 263
    .line 264
    iput-object v0, v1, Labql;->a:Ljava/lang/Object;

    .line 265
    .line 266
    new-instance v0, Ljpy;

    .line 267
    .line 268
    invoke-direct {v0, p0, v4}, Ljpy;-><init>(Ljava/lang/Object;I)V

    .line 269
    .line 270
    .line 271
    iget-object p1, p1, Lnyp;->a:Ljava/lang/Object;

    .line 272
    .line 273
    check-cast p1, Ljot;

    .line 274
    .line 275
    iput-object v0, p1, Ljot;->a:Ljava/util/function/Consumer;

    .line 276
    .line 277
    iget-object p1, p0, Ljok;->j:Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;

    .line 278
    .line 279
    invoke-virtual {p1}, Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;->b()V

    .line 280
    .line 281
    .line 282
    iget-object v0, p0, Ljok;->b:Landroid/content/Context;

    .line 283
    .line 284
    new-instance v1, Ljop;

    .line 285
    .line 286
    iget-object v2, p0, Ljok;->r:Ljov;

    .line 287
    .line 288
    invoke-direct {v1, v0, p1, v2}, Ljop;-><init>(Landroid/content/Context;Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;Ljov;)V

    .line 289
    .line 290
    .line 291
    invoke-virtual {p1, v1}, Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;->a(Ljnp;)V

    .line 292
    .line 293
    .line 294
    invoke-virtual {p1}, Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;->postInvalidate()V

    .line 295
    .line 296
    .line 297
    sget-boolean p1, Lmqs;->a:Z

    .line 298
    .line 299
    if-nez p1, :cond_4

    .line 300
    .line 301
    const p1, 0x7f140ae7

    .line 302
    .line 303
    .line 304
    invoke-virtual {v0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 305
    .line 306
    .line 307
    move-result-object p1

    .line 308
    iget-object v1, p0, Ljok;->e:Lpnq;

    .line 309
    .line 310
    invoke-interface {v1}, Lpnq;->dB()Lmrd;

    .line 311
    .line 312
    .line 313
    move-result-object v1

    .line 314
    invoke-interface {v1, p1}, Lmrd;->d(Ljava/lang/CharSequence;)V

    .line 315
    .line 316
    .line 317
    :cond_4
    iget-object p1, p0, Ljok;->g:Landroid/widget/TextView;

    .line 318
    .line 319
    invoke-virtual {p1, v3}, Landroid/widget/TextView;->setVisibility(I)V

    .line 320
    .line 321
    .line 322
    new-instance v1, Ljoe;

    .line 323
    .line 324
    const/4 v2, 0x2

    .line 325
    invoke-direct {v1, p0, v2}, Ljoe;-><init>(Ljava/lang/Object;I)V

    .line 326
    .line 327
    .line 328
    invoke-virtual {p1, v1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 329
    .line 330
    .line 331
    iget-object p1, p0, Ljok;->e:Lpnq;

    .line 332
    .line 333
    invoke-interface {p1}, Lpnq;->dB()Lmrd;

    .line 334
    .line 335
    .line 336
    move-result-object p1

    .line 337
    invoke-interface {p1}, Lmrd;->v()Z

    .line 338
    .line 339
    .line 340
    move-result p1

    .line 341
    if-eqz p1, :cond_7

    .line 342
    .line 343
    iget-object p1, p0, Ljok;->l:Landroid/widget/FrameLayout;

    .line 344
    .line 345
    iget-object v1, p0, Ljok;->r:Ljov;

    .line 346
    .line 347
    if-eqz v1, :cond_6

    .line 348
    .line 349
    invoke-virtual {p1, v3}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 350
    .line 351
    .line 352
    iget-object v1, p0, Ljok;->r:Ljov;

    .line 353
    .line 354
    iget-object v1, v1, Ljov;->b:Ljava/util/List;

    .line 355
    .line 356
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 357
    .line 358
    .line 359
    move-result-object v1

    .line 360
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 361
    .line 362
    .line 363
    move-result v2

    .line 364
    if-eqz v2, :cond_5

    .line 365
    .line 366
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 367
    .line 368
    .line 369
    move-result-object v2

    .line 370
    check-cast v2, Ljos;

    .line 371
    .line 372
    new-instance v5, Landroid/view/View;

    .line 373
    .line 374
    invoke-direct {v5, v0}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    .line 375
    .line 376
    .line 377
    iget v6, v2, Ljos;->a:I

    .line 378
    .line 379
    invoke-virtual {v5, v6}, Landroid/view/View;->setId(I)V

    .line 380
    .line 381
    .line 382
    const v6, 0x7f0605cf

    .line 383
    .line 384
    .line 385
    invoke-virtual {v0, v6}, Landroid/content/Context;->getColor(I)I

    .line 386
    .line 387
    .line 388
    move-result v6

    .line 389
    invoke-virtual {v5, v6}, Landroid/view/View;->setBackgroundColor(I)V

    .line 390
    .line 391
    .line 392
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 393
    .line 394
    .line 395
    move-result-object v6

    .line 396
    const v7, 0x7f07097d

    .line 397
    .line 398
    .line 399
    invoke-virtual {v6, v7}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 400
    .line 401
    .line 402
    move-result v7

    .line 403
    const v8, 0x7f07097e

    .line 404
    .line 405
    .line 406
    invoke-virtual {v6, v8}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 407
    .line 408
    .line 409
    move-result v6

    .line 410
    iget-object v8, v2, Ljos;->b:Landroid/graphics/Rect;

    .line 411
    .line 412
    neg-int v7, v7

    .line 413
    neg-int v6, v6

    .line 414
    invoke-virtual {v8, v7, v6}, Landroid/graphics/Rect;->inset(II)V

    .line 415
    .line 416
    .line 417
    new-instance v6, Landroid/view/ViewGroup$LayoutParams;

    .line 418
    .line 419
    invoke-virtual {v8}, Landroid/graphics/Rect;->width()I

    .line 420
    .line 421
    .line 422
    move-result v7

    .line 423
    invoke-virtual {v8}, Landroid/graphics/Rect;->height()I

    .line 424
    .line 425
    .line 426
    move-result v9

    .line 427
    invoke-direct {v6, v7, v9}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V

    .line 428
    .line 429
    .line 430
    invoke-virtual {v5, v6}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 431
    .line 432
    .line 433
    iget v6, v8, Landroid/graphics/Rect;->left:I

    .line 434
    .line 435
    int-to-float v6, v6

    .line 436
    invoke-virtual {v5, v6}, Landroid/view/View;->setX(F)V

    .line 437
    .line 438
    .line 439
    iget v6, v8, Landroid/graphics/Rect;->top:I

    .line 440
    .line 441
    int-to-float v6, v6

    .line 442
    invoke-virtual {v5, v6}, Landroid/view/View;->setY(F)V

    .line 443
    .line 444
    .line 445
    iget-object v2, v2, Ljos;->c:Ljava/lang/String;

    .line 446
    .line 447
    invoke-virtual {v5, v2}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 448
    .line 449
    .line 450
    invoke-virtual {v5, v4}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 451
    .line 452
    .line 453
    new-instance v2, Lfep;

    .line 454
    .line 455
    const/16 v6, 0x11

    .line 456
    .line 457
    invoke-direct {v2, v6}, Lfep;-><init>(I)V

    .line 458
    .line 459
    .line 460
    invoke-virtual {v5, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 461
    .line 462
    .line 463
    new-instance v2, Ljoj;

    .line 464
    .line 465
    invoke-direct {v2, p0}, Ljoj;-><init>(Ljok;)V

    .line 466
    .line 467
    .line 468
    invoke-static {v5, v2}, Lboz;->q(Landroid/view/View;Lbnb;)V

    .line 469
    .line 470
    .line 471
    invoke-virtual {p1, v5}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V

    .line 472
    .line 473
    .line 474
    goto :goto_2

    .line 475
    :cond_5
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getChildCount()I

    .line 476
    .line 477
    .line 478
    move-result v0

    .line 479
    if-lez v0, :cond_6

    .line 480
    .line 481
    invoke-virtual {p1, v3}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 482
    .line 483
    .line 484
    move-result-object p1

    .line 485
    const/16 v0, 0x8

    .line 486
    .line 487
    invoke-virtual {p1, v0}, Landroid/view/View;->sendAccessibilityEvent(I)V

    .line 488
    .line 489
    .line 490
    :cond_6
    iget-object p0, p0, Ljok;->k:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 491
    .line 492
    const/4 p1, 0x0

    .line 493
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 494
    .line 495
    .line 496
    goto :goto_3

    .line 497
    :cond_7
    iget-object p1, p0, Ljok;->k:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 498
    .line 499
    iget-object p0, p0, Ljok;->v:Landroid/view/View$OnTouchListener;

    .line 500
    .line 501
    invoke-virtual {p1, p0}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 502
    .line 503
    .line 504
    goto :goto_3

    .line 505
    :cond_8
    sget-object p1, Ljok;->a:Lxhg;

    .line 506
    .line 507
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 508
    .line 509
    .line 510
    move-result-object p1

    .line 511
    check-cast p1, Lxhd;

    .line 512
    .line 513
    const/16 v0, 0x207

    .line 514
    .line 515
    invoke-interface {p1, v2, v1, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 516
    .line 517
    .line 518
    move-result-object p1

    .line 519
    check-cast p1, Lxhd;

    .line 520
    .line 521
    const-string v0, "No text detected."

    .line 522
    .line 523
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 524
    .line 525
    .line 526
    iget-object p1, p0, Ljok;->m:Lqhw;

    .line 527
    .line 528
    sget-object v0, Ljow;->e:Ljow;

    .line 529
    .line 530
    iget-object v1, p0, Ljok;->n:Lwsi;

    .line 531
    .line 532
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 533
    .line 534
    invoke-virtual {v1, v2}, Lwsi;->a(Ljava/util/concurrent/TimeUnit;)J

    .line 535
    .line 536
    .line 537
    move-result-wide v1

    .line 538
    invoke-virtual {p0, v1, v2}, Ljok;->a(J)Lxtj;

    .line 539
    .line 540
    .line 541
    move-result-object v1

    .line 542
    new-array v2, v4, [Ljava/lang/Object;

    .line 543
    .line 544
    aput-object v1, v2, v3

    .line 545
    .line 546
    invoke-interface {p1, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 547
    .line 548
    .line 549
    iget-object p0, p0, Ljok;->b:Landroid/content/Context;

    .line 550
    .line 551
    const p1, 0x7f140834

    .line 552
    .line 553
    .line 554
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 555
    .line 556
    .line 557
    move-result-object p1

    .line 558
    invoke-static {p0, p1}, Lkvl;->af(Landroid/content/Context;Ljava/lang/CharSequence;)V

    .line 559
    .line 560
    .line 561
    :goto_3
    return-void
.end method
