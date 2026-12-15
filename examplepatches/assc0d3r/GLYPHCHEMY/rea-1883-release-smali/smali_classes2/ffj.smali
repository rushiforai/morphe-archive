.class public final synthetic Lffj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loyy;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lffj;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lffj;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/View;)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget v2, v0, Lffj;->$cid:I

    .line 6
    .line 7
    const/4 v3, 0x5

    .line 8
    const/16 v4, 0xc

    .line 9
    .line 10
    const v5, 0x7f0b03c6

    .line 11
    .line 12
    .line 13
    const/4 v6, 0x3

    .line 14
    const/16 v8, 0x12

    .line 15
    .line 16
    const v9, 0x7f0b05e9

    .line 17
    .line 18
    .line 19
    const/16 v10, 0x10

    .line 20
    .line 21
    const/4 v11, 0x2

    .line 22
    const v12, 0x7f14050b

    .line 23
    .line 24
    .line 25
    const/16 v13, 0x13

    .line 26
    .line 27
    const/16 v14, 0xf

    .line 28
    .line 29
    const/4 v7, 0x1

    .line 30
    const/4 v15, 0x0

    .line 31
    packed-switch v2, :pswitch_data_0

    .line 32
    .line 33
    .line 34
    iget-object v0, v0, Lffj;->a:Ljava/lang/Object;

    .line 35
    .line 36
    move-object v2, v0

    .line 37
    check-cast v2, Lkpj;

    .line 38
    .line 39
    iget-object v3, v2, Lkpj;->b:Lkpk;

    .line 40
    .line 41
    if-nez v3, :cond_e

    .line 42
    .line 43
    return-void

    .line 44
    :pswitch_0
    const v2, 0x7f0b2a08

    .line 45
    .line 46
    .line 47
    invoke-virtual {v1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 48
    .line 49
    .line 50
    move-result-object v1

    .line 51
    check-cast v1, Landroid/widget/TextView;

    .line 52
    .line 53
    iget-object v0, v0, Lffj;->a:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast v0, Letf;

    .line 56
    .line 57
    iget-object v0, v0, Letf;->c:Ljava/lang/String;

    .line 58
    .line 59
    invoke-virtual {v1, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 60
    .line 61
    .line 62
    return-void

    .line 63
    :pswitch_1
    const-string v2, "it"

    .line 64
    .line 65
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    new-instance v2, Loza;

    .line 69
    .line 70
    invoke-direct {v2}, Loza;-><init>()V

    .line 71
    .line 72
    .line 73
    const v4, 0x7f0804fe

    .line 74
    .line 75
    .line 76
    iput v4, v2, Loza;->a:I

    .line 77
    .line 78
    const v4, 0x7f141216

    .line 79
    .line 80
    .line 81
    iput v4, v2, Loza;->b:I

    .line 82
    .line 83
    new-instance v4, Lkhb;

    .line 84
    .line 85
    iget-object v0, v0, Lffj;->a:Ljava/lang/Object;

    .line 86
    .line 87
    invoke-direct {v4, v0, v3}, Lkhb;-><init>(Ljava/lang/Object;I)V

    .line 88
    .line 89
    .line 90
    iput-object v4, v2, Loza;->g:Landroid/view/View$OnClickListener;

    .line 91
    .line 92
    check-cast v0, Lkmh;

    .line 93
    .line 94
    iget-object v0, v0, Lkmh;->a:Landroid/content/Context;

    .line 95
    .line 96
    const v3, 0x7f1401b3

    .line 97
    .line 98
    .line 99
    invoke-virtual {v0, v3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    iput-object v0, v2, Loza;->h:Ljava/lang/CharSequence;

    .line 104
    .line 105
    invoke-virtual {v2, v1}, Loza;->a(Landroid/view/View;)V

    .line 106
    .line 107
    .line 108
    return-void

    .line 109
    :pswitch_2
    new-instance v2, Ljxe;

    .line 110
    .line 111
    iget-object v0, v0, Lffj;->a:Ljava/lang/Object;

    .line 112
    .line 113
    invoke-direct {v2, v0, v8}, Ljxe;-><init>(Ljava/lang/Object;I)V

    .line 114
    .line 115
    .line 116
    new-instance v3, Ljxe;

    .line 117
    .line 118
    invoke-direct {v3, v0, v13}, Ljxe;-><init>(Ljava/lang/Object;I)V

    .line 119
    .line 120
    .line 121
    new-instance v4, Loza;

    .line 122
    .line 123
    invoke-direct {v4}, Loza;-><init>()V

    .line 124
    .line 125
    .line 126
    check-cast v0, Lkfb;

    .line 127
    .line 128
    iget-object v5, v0, Lkfb;->a:Landroid/content/Context;

    .line 129
    .line 130
    iget-object v0, v0, Lkfb;->h:Loki;

    .line 131
    .line 132
    invoke-virtual {v0}, Loki;->j()Landroid/content/Context;

    .line 133
    .line 134
    .line 135
    move-result-object v0

    .line 136
    invoke-static {v5}, Lrom;->j(Landroid/content/Context;)Lrom;

    .line 137
    .line 138
    .line 139
    move-result-object v6

    .line 140
    invoke-virtual {v6}, Lrom;->n()Z

    .line 141
    .line 142
    .line 143
    move-result v6

    .line 144
    if-eq v7, v6, :cond_0

    .line 145
    .line 146
    const v6, 0x7f141113

    .line 147
    .line 148
    .line 149
    goto :goto_0

    .line 150
    :cond_0
    const v6, 0x7f141112

    .line 151
    .line 152
    .line 153
    :goto_0
    invoke-virtual {v0, v6}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 154
    .line 155
    .line 156
    move-result-object v0

    .line 157
    iput-object v0, v4, Loza;->c:Ljava/lang/CharSequence;

    .line 158
    .line 159
    const v0, 0x7f1404fb

    .line 160
    .line 161
    .line 162
    invoke-virtual {v4, v0, v2}, Loza;->b(ILandroid/view/View$OnClickListener;)V

    .line 163
    .line 164
    .line 165
    iput-object v3, v4, Loza;->e:Landroid/view/View$OnClickListener;

    .line 166
    .line 167
    invoke-static {v5}, Lrom;->j(Landroid/content/Context;)Lrom;

    .line 168
    .line 169
    .line 170
    move-result-object v0

    .line 171
    invoke-virtual {v0}, Lrom;->n()Z

    .line 172
    .line 173
    .line 174
    move-result v0

    .line 175
    if-eqz v0, :cond_1

    .line 176
    .line 177
    const v0, 0x7f08048d

    .line 178
    .line 179
    .line 180
    iput v0, v4, Loza;->a:I

    .line 181
    .line 182
    :cond_1
    invoke-virtual {v4, v1}, Loza;->a(Landroid/view/View;)V

    .line 183
    .line 184
    .line 185
    return-void

    .line 186
    :pswitch_3
    new-instance v2, Ljxe;

    .line 187
    .line 188
    iget-object v0, v0, Lffj;->a:Ljava/lang/Object;

    .line 189
    .line 190
    const/16 v3, 0xb

    .line 191
    .line 192
    invoke-direct {v2, v0, v3}, Ljxe;-><init>(Ljava/lang/Object;I)V

    .line 193
    .line 194
    .line 195
    new-instance v3, Ljxe;

    .line 196
    .line 197
    invoke-direct {v3, v0, v4}, Ljxe;-><init>(Ljava/lang/Object;I)V

    .line 198
    .line 199
    .line 200
    new-instance v4, Loza;

    .line 201
    .line 202
    invoke-direct {v4}, Loza;-><init>()V

    .line 203
    .line 204
    .line 205
    move v9, v15

    .line 206
    const/4 v5, 0x0

    .line 207
    const/4 v8, 0x0

    .line 208
    const/16 v16, 0x0

    .line 209
    .line 210
    :goto_1
    move-object v10, v0

    .line 211
    check-cast v10, Lkaa;

    .line 212
    .line 213
    iget-object v12, v10, Lkaa;->c:Ljzr;

    .line 214
    .line 215
    iget-object v12, v12, Ljzr;->b:Ljava/util/List;

    .line 216
    .line 217
    invoke-interface {v12}, Ljava/util/List;->size()I

    .line 218
    .line 219
    .line 220
    move-result v13

    .line 221
    if-ge v9, v13, :cond_4

    .line 222
    .line 223
    if-nez v9, :cond_2

    .line 224
    .line 225
    invoke-interface {v12, v15}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 226
    .line 227
    .line 228
    move-result-object v8

    .line 229
    check-cast v8, Ljava/lang/CharSequence;

    .line 230
    .line 231
    goto :goto_2

    .line 232
    :cond_2
    if-ne v9, v7, :cond_3

    .line 233
    .line 234
    invoke-interface {v12, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 235
    .line 236
    .line 237
    move-result-object v5

    .line 238
    check-cast v5, Ljava/lang/CharSequence;

    .line 239
    .line 240
    goto :goto_2

    .line 241
    :cond_3
    invoke-interface {v12, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 242
    .line 243
    .line 244
    move-result-object v10

    .line 245
    check-cast v10, Ljava/lang/CharSequence;

    .line 246
    .line 247
    move-object/from16 v16, v10

    .line 248
    .line 249
    :goto_2
    add-int/lit8 v9, v9, 0x1

    .line 250
    .line 251
    goto :goto_1

    .line 252
    :cond_4
    if-eqz v16, :cond_5

    .line 253
    .line 254
    iget-object v0, v10, Lkaa;->b:Landroid/content/Context;

    .line 255
    .line 256
    new-array v6, v6, [Ljava/lang/Object;

    .line 257
    .line 258
    aput-object v8, v6, v15

    .line 259
    .line 260
    aput-object v5, v6, v7

    .line 261
    .line 262
    aput-object v16, v6, v11

    .line 263
    .line 264
    const v5, 0x7f1411dc

    .line 265
    .line 266
    .line 267
    invoke-virtual {v0, v5, v6}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 268
    .line 269
    .line 270
    move-result-object v0

    .line 271
    goto :goto_3

    .line 272
    :cond_5
    if-eqz v5, :cond_6

    .line 273
    .line 274
    iget-object v0, v10, Lkaa;->b:Landroid/content/Context;

    .line 275
    .line 276
    new-array v6, v11, [Ljava/lang/Object;

    .line 277
    .line 278
    aput-object v8, v6, v15

    .line 279
    .line 280
    aput-object v5, v6, v7

    .line 281
    .line 282
    const v5, 0x7f141212

    .line 283
    .line 284
    .line 285
    invoke-virtual {v0, v5, v6}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 286
    .line 287
    .line 288
    move-result-object v0

    .line 289
    goto :goto_3

    .line 290
    :cond_6
    if-eqz v8, :cond_7

    .line 291
    .line 292
    iget-object v0, v10, Lkaa;->b:Landroid/content/Context;

    .line 293
    .line 294
    new-array v5, v7, [Ljava/lang/Object;

    .line 295
    .line 296
    aput-object v8, v5, v15

    .line 297
    .line 298
    const v6, 0x7f14084f

    .line 299
    .line 300
    .line 301
    invoke-virtual {v0, v6, v5}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 302
    .line 303
    .line 304
    move-result-object v0

    .line 305
    goto :goto_3

    .line 306
    :cond_7
    const-string v0, ""

    .line 307
    .line 308
    :goto_3
    iput-object v0, v4, Loza;->c:Ljava/lang/CharSequence;

    .line 309
    .line 310
    const v0, 0x7f140b0a

    .line 311
    .line 312
    .line 313
    invoke-virtual {v4, v0, v2}, Loza;->b(ILandroid/view/View$OnClickListener;)V

    .line 314
    .line 315
    .line 316
    iput-object v3, v4, Loza;->g:Landroid/view/View$OnClickListener;

    .line 317
    .line 318
    invoke-virtual {v4, v1}, Loza;->a(Landroid/view/View;)V

    .line 319
    .line 320
    .line 321
    return-void

    .line 322
    :pswitch_4
    iget-object v0, v0, Lffj;->a:Ljava/lang/Object;

    .line 323
    .line 324
    check-cast v0, Lify;

    .line 325
    .line 326
    invoke-virtual {v0, v1}, Lify;->b(Landroid/view/View;)V

    .line 327
    .line 328
    .line 329
    return-void

    .line 330
    :pswitch_5
    iget-object v0, v0, Lffj;->a:Ljava/lang/Object;

    .line 331
    .line 332
    new-instance v2, Lfep;

    .line 333
    .line 334
    check-cast v0, Lhzu;

    .line 335
    .line 336
    invoke-direct {v2, v0, v10}, Lfep;-><init>(Lhzu;I)V

    .line 337
    .line 338
    .line 339
    new-instance v3, Loza;

    .line 340
    .line 341
    invoke-direct {v3}, Loza;-><init>()V

    .line 342
    .line 343
    .line 344
    iget v4, v0, Lhzu;->d:I

    .line 345
    .line 346
    iget-object v0, v0, Lhzu;->b:Landroid/content/Context;

    .line 347
    .line 348
    invoke-static {v0, v4}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptNotice;->a(Landroid/content/Context;I)Ljava/lang/CharSequence;

    .line 349
    .line 350
    .line 351
    move-result-object v0

    .line 352
    iput-object v0, v3, Loza;->c:Ljava/lang/CharSequence;

    .line 353
    .line 354
    iput-object v2, v3, Loza;->g:Landroid/view/View$OnClickListener;

    .line 355
    .line 356
    invoke-virtual {v3, v1}, Loza;->a(Landroid/view/View;)V

    .line 357
    .line 358
    .line 359
    invoke-virtual {v1, v9}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 360
    .line 361
    .line 362
    move-result-object v0

    .line 363
    check-cast v0, Landroid/widget/TextView;

    .line 364
    .line 365
    if-eqz v0, :cond_f

    .line 366
    .line 367
    invoke-static {}, Landroid/text/method/LinkMovementMethod;->getInstance()Landroid/text/method/MovementMethod;

    .line 368
    .line 369
    .line 370
    move-result-object v1

    .line 371
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setMovementMethod(Landroid/text/method/MovementMethod;)V

    .line 372
    .line 373
    .line 374
    invoke-virtual {v0}, Landroid/widget/TextView;->getTextColors()Landroid/content/res/ColorStateList;

    .line 375
    .line 376
    .line 377
    move-result-object v1

    .line 378
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setLinkTextColor(Landroid/content/res/ColorStateList;)V

    .line 379
    .line 380
    .line 381
    return-void

    .line 382
    :pswitch_6
    invoke-virtual {v1}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 383
    .line 384
    .line 385
    move-result-object v2

    .line 386
    instance-of v3, v2, Ltpt;

    .line 387
    .line 388
    if-eqz v3, :cond_f

    .line 389
    .line 390
    iget-object v0, v0, Lffj;->a:Ljava/lang/Object;

    .line 391
    .line 392
    check-cast v2, Ltpt;

    .line 393
    .line 394
    invoke-virtual {v1, v15, v15}, Landroid/view/View;->measure(II)V

    .line 395
    .line 396
    .line 397
    check-cast v0, Landroid/view/View;

    .line 398
    .line 399
    invoke-virtual {v0, v15, v15}, Landroid/view/View;->measure(II)V

    .line 400
    .line 401
    .line 402
    invoke-virtual {v1}, Landroid/view/View;->getMeasuredWidth()I

    .line 403
    .line 404
    .line 405
    move-result v1

    .line 406
    int-to-float v1, v1

    .line 407
    invoke-virtual {v0}, Landroid/view/View;->getMeasuredWidth()I

    .line 408
    .line 409
    .line 410
    move-result v0

    .line 411
    int-to-float v0, v0

    .line 412
    const/high16 v3, 0x40000000    # 2.0f

    .line 413
    .line 414
    div-float/2addr v0, v3

    .line 415
    sub-float/2addr v1, v0

    .line 416
    invoke-virtual {v2, v1}, Ltpt;->e(F)V

    .line 417
    .line 418
    .line 419
    return-void

    .line 420
    :pswitch_7
    sget-object v2, Lhvc;->a:Lj$/time/Duration;

    .line 421
    .line 422
    new-instance v2, Landroid/graphics/Rect;

    .line 423
    .line 424
    invoke-direct {v2}, Landroid/graphics/Rect;-><init>()V

    .line 425
    .line 426
    .line 427
    invoke-static {v2}, Ltsh;->A(Landroid/graphics/Rect;)V

    .line 428
    .line 429
    .line 430
    move-object v3, v1

    .line 431
    check-cast v3, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;

    .line 432
    .line 433
    iget-object v0, v0, Lffj;->a:Ljava/lang/Object;

    .line 434
    .line 435
    check-cast v0, Landroid/view/View;

    .line 436
    .line 437
    invoke-virtual {v3, v0, v2}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->b(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 438
    .line 439
    .line 440
    const v0, 0x7f0b0462

    .line 441
    .line 442
    .line 443
    invoke-virtual {v1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 444
    .line 445
    .line 446
    move-result-object v0

    .line 447
    if-eqz v0, :cond_f

    .line 448
    .line 449
    new-instance v1, Lfep;

    .line 450
    .line 451
    invoke-direct {v1, v14}, Lfep;-><init>(I)V

    .line 452
    .line 453
    .line 454
    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 455
    .line 456
    .line 457
    return-void

    .line 458
    :pswitch_8
    new-instance v2, Lfnf;

    .line 459
    .line 460
    iget-object v0, v0, Lffj;->a:Ljava/lang/Object;

    .line 461
    .line 462
    const/16 v3, 0x14

    .line 463
    .line 464
    invoke-direct {v2, v0, v3}, Lfnf;-><init>(Ljava/lang/Object;I)V

    .line 465
    .line 466
    .line 467
    new-instance v3, Lghs;

    .line 468
    .line 469
    invoke-direct {v3, v0, v7}, Lghs;-><init>(Ljava/lang/Object;I)V

    .line 470
    .line 471
    .line 472
    new-instance v0, Loza;

    .line 473
    .line 474
    invoke-direct {v0}, Loza;-><init>()V

    .line 475
    .line 476
    .line 477
    const v4, 0x7f080574

    .line 478
    .line 479
    .line 480
    iput v4, v0, Loza;->a:I

    .line 481
    .line 482
    const v4, 0x7f140312

    .line 483
    .line 484
    .line 485
    iput v4, v0, Loza;->b:I

    .line 486
    .line 487
    const v4, 0x7f140311

    .line 488
    .line 489
    .line 490
    invoke-virtual {v0, v4, v2}, Loza;->b(ILandroid/view/View$OnClickListener;)V

    .line 491
    .line 492
    .line 493
    iput-object v3, v0, Loza;->g:Landroid/view/View$OnClickListener;

    .line 494
    .line 495
    invoke-virtual {v0, v1}, Loza;->a(Landroid/view/View;)V

    .line 496
    .line 497
    .line 498
    return-void

    .line 499
    :pswitch_9
    sget-object v2, Lgha;->a:Lomh;

    .line 500
    .line 501
    invoke-virtual {v1, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 502
    .line 503
    .line 504
    move-result-object v2

    .line 505
    instance-of v3, v2, Landroid/widget/ImageView;

    .line 506
    .line 507
    if-eqz v3, :cond_8

    .line 508
    .line 509
    check-cast v2, Landroid/widget/ImageView;

    .line 510
    .line 511
    const v3, 0x7f08043d

    .line 512
    .line 513
    .line 514
    invoke-virtual {v2, v3}, Landroid/widget/ImageView;->setImageResource(I)V

    .line 515
    .line 516
    .line 517
    :cond_8
    const v2, 0x7f0b29cd

    .line 518
    .line 519
    .line 520
    invoke-virtual {v1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 521
    .line 522
    .line 523
    move-result-object v2

    .line 524
    instance-of v3, v2, Landroid/widget/TextView;

    .line 525
    .line 526
    if-eqz v3, :cond_9

    .line 527
    .line 528
    check-cast v2, Landroid/widget/TextView;

    .line 529
    .line 530
    const v3, 0x7f1402cc

    .line 531
    .line 532
    .line 533
    invoke-virtual {v2, v3}, Landroid/widget/TextView;->setText(I)V

    .line 534
    .line 535
    .line 536
    :cond_9
    const v2, 0x7f0b2981

    .line 537
    .line 538
    .line 539
    invoke-virtual {v1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 540
    .line 541
    .line 542
    move-result-object v2

    .line 543
    instance-of v3, v2, Landroid/widget/TextView;

    .line 544
    .line 545
    if-eqz v3, :cond_a

    .line 546
    .line 547
    check-cast v2, Landroid/widget/TextView;

    .line 548
    .line 549
    const v3, 0x7f1402cb

    .line 550
    .line 551
    .line 552
    invoke-virtual {v2, v3}, Landroid/widget/TextView;->setText(I)V

    .line 553
    .line 554
    .line 555
    :cond_a
    const v2, 0x7f0b01bc

    .line 556
    .line 557
    .line 558
    invoke-virtual {v1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 559
    .line 560
    .line 561
    move-result-object v2

    .line 562
    instance-of v3, v2, Landroid/widget/Button;

    .line 563
    .line 564
    if-eqz v3, :cond_b

    .line 565
    .line 566
    check-cast v2, Landroid/widget/Button;

    .line 567
    .line 568
    new-instance v3, Lfep;

    .line 569
    .line 570
    const/4 v4, 0x6

    .line 571
    invoke-direct {v3, v4}, Lfep;-><init>(I)V

    .line 572
    .line 573
    .line 574
    invoke-virtual {v2, v3}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 575
    .line 576
    .line 577
    :cond_b
    new-instance v2, Landroid/graphics/Rect;

    .line 578
    .line 579
    invoke-direct {v2}, Landroid/graphics/Rect;-><init>()V

    .line 580
    .line 581
    .line 582
    invoke-static {v2}, Ltsh;->A(Landroid/graphics/Rect;)V

    .line 583
    .line 584
    .line 585
    instance-of v3, v1, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;

    .line 586
    .line 587
    if-eqz v3, :cond_f

    .line 588
    .line 589
    iget-object v0, v0, Lffj;->a:Ljava/lang/Object;

    .line 590
    .line 591
    check-cast v1, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;

    .line 592
    .line 593
    check-cast v0, Landroid/view/View;

    .line 594
    .line 595
    invoke-virtual {v1, v0, v2}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->b(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 596
    .line 597
    .line 598
    iget-boolean v0, v1, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->a:Z

    .line 599
    .line 600
    if-eqz v0, :cond_f

    .line 601
    .line 602
    const-string v0, "SUGGESTION_VIEW_EDU_MINI_DIALOG"

    .line 603
    .line 604
    invoke-static {v0, v15, v7}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 605
    .line 606
    .line 607
    return-void

    .line 608
    :pswitch_a
    const v2, 0x7f0b0230

    .line 609
    .line 610
    .line 611
    invoke-virtual {v1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 612
    .line 613
    .line 614
    move-result-object v1

    .line 615
    new-instance v2, Lfnf;

    .line 616
    .line 617
    iget-object v0, v0, Lffj;->a:Ljava/lang/Object;

    .line 618
    .line 619
    invoke-direct {v2, v0, v13}, Lfnf;-><init>(Ljava/lang/Object;I)V

    .line 620
    .line 621
    .line 622
    invoke-virtual {v1, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 623
    .line 624
    .line 625
    return-void

    .line 626
    :pswitch_b
    new-instance v2, Lfnf;

    .line 627
    .line 628
    iget-object v0, v0, Lffj;->a:Ljava/lang/Object;

    .line 629
    .line 630
    const/16 v3, 0xe

    .line 631
    .line 632
    invoke-direct {v2, v0, v3}, Lfnf;-><init>(Ljava/lang/Object;I)V

    .line 633
    .line 634
    .line 635
    new-instance v3, Lfnf;

    .line 636
    .line 637
    invoke-direct {v3, v0, v14}, Lfnf;-><init>(Ljava/lang/Object;I)V

    .line 638
    .line 639
    .line 640
    new-instance v0, Loza;

    .line 641
    .line 642
    invoke-direct {v0}, Loza;-><init>()V

    .line 643
    .line 644
    .line 645
    const v4, 0x7f080433

    .line 646
    .line 647
    .line 648
    iput v4, v0, Loza;->a:I

    .line 649
    .line 650
    const v4, 0x7f14024d

    .line 651
    .line 652
    .line 653
    iput v4, v0, Loza;->b:I

    .line 654
    .line 655
    invoke-virtual {v0, v12, v2}, Loza;->b(ILandroid/view/View$OnClickListener;)V

    .line 656
    .line 657
    .line 658
    iput-object v3, v0, Loza;->g:Landroid/view/View$OnClickListener;

    .line 659
    .line 660
    invoke-virtual {v0, v1}, Loza;->a(Landroid/view/View;)V

    .line 661
    .line 662
    .line 663
    return-void

    .line 664
    :pswitch_c
    new-instance v2, Loza;

    .line 665
    .line 666
    invoke-direct {v2}, Loza;-><init>()V

    .line 667
    .line 668
    .line 669
    const v3, 0x7f080411

    .line 670
    .line 671
    .line 672
    iput v3, v2, Loza;->a:I

    .line 673
    .line 674
    const v3, 0x7f140897

    .line 675
    .line 676
    .line 677
    iput v3, v2, Loza;->b:I

    .line 678
    .line 679
    new-instance v3, Lfnf;

    .line 680
    .line 681
    iget-object v0, v0, Lffj;->a:Ljava/lang/Object;

    .line 682
    .line 683
    invoke-direct {v3, v0, v4}, Lfnf;-><init>(Ljava/lang/Object;I)V

    .line 684
    .line 685
    .line 686
    const v0, 0x7f1404f3

    .line 687
    .line 688
    .line 689
    invoke-virtual {v2, v0, v3}, Loza;->b(ILandroid/view/View$OnClickListener;)V

    .line 690
    .line 691
    .line 692
    invoke-virtual {v2, v1}, Loza;->a(Landroid/view/View;)V

    .line 693
    .line 694
    .line 695
    return-void

    .line 696
    :pswitch_d
    iget-object v0, v0, Lffj;->a:Ljava/lang/Object;

    .line 697
    .line 698
    check-cast v0, Landroid/view/View;

    .line 699
    .line 700
    const v2, 0x7f1410b9

    .line 701
    .line 702
    .line 703
    invoke-static {v1, v15, v2, v0}, Lppj;->k(Landroid/view/View;IILandroid/view/View;)V

    .line 704
    .line 705
    .line 706
    return-void

    .line 707
    :pswitch_e
    iget-object v0, v0, Lffj;->a:Ljava/lang/Object;

    .line 708
    .line 709
    move-object v2, v0

    .line 710
    check-cast v2, Lfox;

    .line 711
    .line 712
    iget-object v3, v2, Lfox;->c:Ljava/lang/String;

    .line 713
    .line 714
    if-eqz v3, :cond_f

    .line 715
    .line 716
    invoke-virtual {v1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 717
    .line 718
    .line 719
    move-result-object v4

    .line 720
    iget-object v2, v2, Lfox;->c:Ljava/lang/String;

    .line 721
    .line 722
    invoke-static {v2}, Lskw;->f(Ljava/lang/String;)Lskw;

    .line 723
    .line 724
    .line 725
    move-result-object v2

    .line 726
    const/4 v5, 0x0

    .line 727
    invoke-virtual {v2, v4, v5}, Lskw;->l(Landroid/content/Context;Ljava/util/Locale;)Ljava/lang/CharSequence;

    .line 728
    .line 729
    .line 730
    move-result-object v6

    .line 731
    if-nez v6, :cond_c

    .line 732
    .line 733
    invoke-virtual {v2}, Lskw;->t()Ljava/util/Locale;

    .line 734
    .line 735
    .line 736
    move-result-object v2

    .line 737
    invoke-static {v2, v5, v15}, Lskw;->p(Ljava/util/Locale;Ljava/util/Locale;Z)Ljava/lang/CharSequence;

    .line 738
    .line 739
    .line 740
    move-result-object v6

    .line 741
    :cond_c
    new-array v2, v7, [Ljava/lang/Object;

    .line 742
    .line 743
    aput-object v6, v2, v15

    .line 744
    .line 745
    const v5, 0x7f140122

    .line 746
    .line 747
    .line 748
    invoke-virtual {v4, v5, v2}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 749
    .line 750
    .line 751
    move-result-object v2

    .line 752
    new-instance v4, Loza;

    .line 753
    .line 754
    invoke-direct {v4}, Loza;-><init>()V

    .line 755
    .line 756
    .line 757
    iput-object v2, v4, Loza;->c:Ljava/lang/CharSequence;

    .line 758
    .line 759
    const-string v2, "showcount_"

    .line 760
    .line 761
    invoke-virtual {v2, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 762
    .line 763
    .line 764
    move-result-object v2

    .line 765
    new-instance v3, Lfbp;

    .line 766
    .line 767
    const/4 v5, 0x7

    .line 768
    const/4 v6, 0x0

    .line 769
    invoke-direct {v3, v0, v2, v5, v6}, Lfbp;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 770
    .line 771
    .line 772
    const v5, 0x7f140146

    .line 773
    .line 774
    .line 775
    invoke-virtual {v4, v5, v3}, Loza;->b(ILandroid/view/View$OnClickListener;)V

    .line 776
    .line 777
    .line 778
    new-instance v3, Lfbp;

    .line 779
    .line 780
    const/16 v5, 0x8

    .line 781
    .line 782
    invoke-direct {v3, v0, v2, v5, v6}, Lfbp;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 783
    .line 784
    .line 785
    const v0, 0x7f140147

    .line 786
    .line 787
    .line 788
    invoke-virtual {v4, v0, v3}, Loza;->c(ILandroid/view/View$OnClickListener;)V

    .line 789
    .line 790
    .line 791
    invoke-virtual {v4, v1}, Loza;->a(Landroid/view/View;)V

    .line 792
    .line 793
    .line 794
    return-void

    .line 795
    :pswitch_f
    new-instance v2, Loza;

    .line 796
    .line 797
    invoke-direct {v2}, Loza;-><init>()V

    .line 798
    .line 799
    .line 800
    const v3, 0x7f080606

    .line 801
    .line 802
    .line 803
    iput v3, v2, Loza;->a:I

    .line 804
    .line 805
    const v3, 0x7f140083

    .line 806
    .line 807
    .line 808
    iput v3, v2, Loza;->b:I

    .line 809
    .line 810
    new-instance v3, Lfnf;

    .line 811
    .line 812
    iget-object v0, v0, Lffj;->a:Ljava/lang/Object;

    .line 813
    .line 814
    invoke-direct {v3, v0, v11}, Lfnf;-><init>(Ljava/lang/Object;I)V

    .line 815
    .line 816
    .line 817
    invoke-virtual {v2, v12, v3}, Loza;->b(ILandroid/view/View$OnClickListener;)V

    .line 818
    .line 819
    .line 820
    new-instance v3, Lfnf;

    .line 821
    .line 822
    invoke-direct {v3, v0, v6}, Lfnf;-><init>(Ljava/lang/Object;I)V

    .line 823
    .line 824
    .line 825
    const v0, 0x7f1404f6

    .line 826
    .line 827
    .line 828
    invoke-virtual {v2, v0, v3}, Loza;->c(ILandroid/view/View$OnClickListener;)V

    .line 829
    .line 830
    .line 831
    invoke-virtual {v2, v1}, Loza;->a(Landroid/view/View;)V

    .line 832
    .line 833
    .line 834
    invoke-virtual {v1, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 835
    .line 836
    .line 837
    move-result-object v0

    .line 838
    check-cast v0, Landroid/widget/ImageView;

    .line 839
    .line 840
    if-eqz v0, :cond_f

    .line 841
    .line 842
    invoke-virtual {v1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 843
    .line 844
    .line 845
    move-result-object v1

    .line 846
    const/high16 v2, 0x42200000    # 40.0f

    .line 847
    .line 848
    invoke-static {v1, v2, v7}, Lpjh;->aH(Landroid/content/Context;FI)F

    .line 849
    .line 850
    .line 851
    move-result v1

    .line 852
    float-to-int v1, v1

    .line 853
    invoke-virtual {v0}, Landroid/widget/ImageView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 854
    .line 855
    .line 856
    move-result-object v2

    .line 857
    if-eqz v2, :cond_f

    .line 858
    .line 859
    iput v1, v2, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 860
    .line 861
    iput v1, v2, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 862
    .line 863
    invoke-virtual {v0, v2}, Landroid/widget/ImageView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 864
    .line 865
    .line 866
    return-void

    .line 867
    :pswitch_10
    sget-object v0, Lfnm;->m:Landroid/view/View$OnLayoutChangeListener;

    .line 868
    .line 869
    invoke-virtual {v1, v0}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 870
    .line 871
    .line 872
    invoke-virtual {v1, v0}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 873
    .line 874
    .line 875
    sget-object v0, Lfnm;->n:Landroid/view/View$AccessibilityDelegate;

    .line 876
    .line 877
    invoke-virtual {v1, v0}, Landroid/view/View;->setAccessibilityDelegate(Landroid/view/View$AccessibilityDelegate;)V

    .line 878
    .line 879
    .line 880
    const v2, 0x7f0b00f5

    .line 881
    .line 882
    .line 883
    const v4, 0x7f0b00f6

    .line 884
    .line 885
    .line 886
    const v5, 0x7f0b00f8

    .line 887
    .line 888
    .line 889
    const v6, 0x7f0b00f3

    .line 890
    .line 891
    .line 892
    const v7, 0x7f0b00f4

    .line 893
    .line 894
    .line 895
    filled-new-array {v5, v6, v7, v2, v4}, [I

    .line 896
    .line 897
    .line 898
    move-result-object v2

    .line 899
    :goto_4
    if-ge v15, v3, :cond_f

    .line 900
    .line 901
    aget v4, v2, v15

    .line 902
    .line 903
    invoke-virtual {v1, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 904
    .line 905
    .line 906
    move-result-object v4

    .line 907
    if-eqz v4, :cond_d

    .line 908
    .line 909
    invoke-virtual {v4, v0}, Landroid/view/View;->setAccessibilityDelegate(Landroid/view/View$AccessibilityDelegate;)V

    .line 910
    .line 911
    .line 912
    :cond_d
    add-int/lit8 v15, v15, 0x1

    .line 913
    .line 914
    goto :goto_4

    .line 915
    :pswitch_11
    new-instance v2, Lga;

    .line 916
    .line 917
    iget-object v0, v0, Lffj;->a:Ljava/lang/Object;

    .line 918
    .line 919
    const/4 v5, 0x0

    .line 920
    invoke-direct {v2, v0, v8, v5}, Lga;-><init>(Ljava/lang/Object;I[B)V

    .line 921
    .line 922
    .line 923
    new-instance v3, Lga;

    .line 924
    .line 925
    invoke-direct {v3, v0, v13, v5}, Lga;-><init>(Ljava/lang/Object;I[B)V

    .line 926
    .line 927
    .line 928
    new-instance v0, Loza;

    .line 929
    .line 930
    invoke-direct {v0}, Loza;-><init>()V

    .line 931
    .line 932
    .line 933
    const v4, 0x7f140d21

    .line 934
    .line 935
    .line 936
    iput v4, v0, Loza;->b:I

    .line 937
    .line 938
    invoke-virtual {v0, v12, v2}, Loza;->b(ILandroid/view/View$OnClickListener;)V

    .line 939
    .line 940
    .line 941
    const v2, 0x7f1404f6

    .line 942
    .line 943
    .line 944
    invoke-virtual {v0, v2, v3}, Loza;->c(ILandroid/view/View$OnClickListener;)V

    .line 945
    .line 946
    .line 947
    invoke-virtual {v0, v1}, Loza;->a(Landroid/view/View;)V

    .line 948
    .line 949
    .line 950
    goto :goto_5

    .line 951
    :pswitch_12
    invoke-virtual {v1, v9}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 952
    .line 953
    .line 954
    move-result-object v2

    .line 955
    check-cast v2, Landroid/widget/TextView;

    .line 956
    .line 957
    iget-object v0, v0, Lffj;->a:Ljava/lang/Object;

    .line 958
    .line 959
    move-object v3, v0

    .line 960
    check-cast v3, Lfeo;

    .line 961
    .line 962
    iput-object v2, v3, Lfeo;->a:Landroid/widget/TextView;

    .line 963
    .line 964
    new-instance v2, Loza;

    .line 965
    .line 966
    invoke-direct {v2}, Loza;-><init>()V

    .line 967
    .line 968
    .line 969
    invoke-virtual {v1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 970
    .line 971
    .line 972
    move-result-object v4

    .line 973
    iget v3, v3, Lfeo;->c:I

    .line 974
    .line 975
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 976
    .line 977
    .line 978
    move-result-object v3

    .line 979
    new-array v5, v7, [Ljava/lang/Object;

    .line 980
    .line 981
    aput-object v3, v5, v15

    .line 982
    .line 983
    const v3, 0x7f140d2e

    .line 984
    .line 985
    .line 986
    invoke-virtual {v4, v3, v5}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 987
    .line 988
    .line 989
    move-result-object v3

    .line 990
    iput-object v3, v2, Loza;->c:Ljava/lang/CharSequence;

    .line 991
    .line 992
    new-instance v3, Lga;

    .line 993
    .line 994
    const/4 v5, 0x0

    .line 995
    invoke-direct {v3, v0, v14, v5}, Lga;-><init>(Ljava/lang/Object;I[B)V

    .line 996
    .line 997
    .line 998
    const v0, 0x7f1404eb

    .line 999
    .line 1000
    .line 1001
    invoke-virtual {v2, v0, v3}, Loza;->b(ILandroid/view/View$OnClickListener;)V

    .line 1002
    .line 1003
    .line 1004
    invoke-virtual {v2, v1}, Loza;->a(Landroid/view/View;)V

    .line 1005
    .line 1006
    .line 1007
    goto :goto_5

    .line 1008
    :pswitch_13
    const/4 v5, 0x0

    .line 1009
    new-instance v2, Lga;

    .line 1010
    .line 1011
    iget-object v0, v0, Lffj;->a:Ljava/lang/Object;

    .line 1012
    .line 1013
    invoke-direct {v2, v0, v10, v5}, Lga;-><init>(Ljava/lang/Object;I[B)V

    .line 1014
    .line 1015
    .line 1016
    new-instance v3, Lga;

    .line 1017
    .line 1018
    const/16 v4, 0x11

    .line 1019
    .line 1020
    invoke-direct {v3, v0, v4, v5}, Lga;-><init>(Ljava/lang/Object;I[B)V

    .line 1021
    .line 1022
    .line 1023
    new-instance v0, Loza;

    .line 1024
    .line 1025
    invoke-direct {v0}, Loza;-><init>()V

    .line 1026
    .line 1027
    .line 1028
    const v4, 0x7f140d40

    .line 1029
    .line 1030
    .line 1031
    iput v4, v0, Loza;->b:I

    .line 1032
    .line 1033
    const v4, 0x7f14050a

    .line 1034
    .line 1035
    .line 1036
    invoke-virtual {v0, v4, v3}, Loza;->b(ILandroid/view/View$OnClickListener;)V

    .line 1037
    .line 1038
    .line 1039
    iput-object v2, v0, Loza;->g:Landroid/view/View$OnClickListener;

    .line 1040
    .line 1041
    invoke-virtual {v0, v1}, Loza;->a(Landroid/view/View;)V

    .line 1042
    .line 1043
    .line 1044
    goto :goto_5

    .line 1045
    :cond_e
    iput-object v1, v2, Lkpj;->c:Landroid/view/View;

    .line 1046
    .line 1047
    iget-object v2, v2, Lkpj;->a:Landroid/content/Context;

    .line 1048
    .line 1049
    invoke-interface {v3, v0, v1, v2}, Lkpk;->c(Lkpl;Landroid/view/View;Landroid/content/Context;)V

    .line 1050
    .line 1051
    .line 1052
    :cond_f
    :goto_5
    return-void

    .line 1053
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
