.class public final Lacs;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladhe;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lacs;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lacs;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;
    .locals 11

    .line 1
    iget v0, p0, Lacs;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    check-cast p1, Ljca;

    .line 9
    .line 10
    goto/16 :goto_d

    .line 11
    .line 12
    :pswitch_0
    check-cast p1, Ljdf;

    .line 13
    .line 14
    iget-boolean p2, p1, Ljdf;->a:Z

    .line 15
    .line 16
    const v0, 0x3dcccccd    # 0.1f

    .line 17
    .line 18
    .line 19
    if-nez p2, :cond_0

    .line 20
    .line 21
    iget-object p1, p1, Ljdf;->b:Ljde;

    .line 22
    .line 23
    sget-object p2, Ljde;->a:Ljde;

    .line 24
    .line 25
    if-ne p1, p2, :cond_0

    .line 26
    .line 27
    const/high16 v0, 0x3f800000    # 1.0f

    .line 28
    .line 29
    :cond_0
    iget-object p0, p0, Lacs;->a:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast p0, Ljdh;

    .line 32
    .line 33
    iget-object p0, p0, Ljdh;->s:Landroid/widget/TextView;

    .line 34
    .line 35
    invoke-virtual {p0, v0}, Landroid/widget/TextView;->setAlpha(F)V

    .line 36
    .line 37
    .line 38
    sget-object p0, Lactx;->a:Lactx;

    .line 39
    .line 40
    return-object p0

    .line 41
    :pswitch_1
    check-cast p1, Ljava/lang/Boolean;

    .line 42
    .line 43
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 44
    .line 45
    .line 46
    move-result p1

    .line 47
    iget-object p0, p0, Lacs;->a:Ljava/lang/Object;

    .line 48
    .line 49
    if-eqz p1, :cond_1

    .line 50
    .line 51
    check-cast p0, Lixe;

    .line 52
    .line 53
    iget-object p0, p0, Lixe;->a:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast p0, Lqao;

    .line 56
    .line 57
    invoke-virtual {p0}, Lqao;->b()V

    .line 58
    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_1
    check-cast p0, Lixe;

    .line 62
    .line 63
    iget-object p0, p0, Lixe;->a:Ljava/lang/Object;

    .line 64
    .line 65
    check-cast p0, Lqao;

    .line 66
    .line 67
    invoke-virtual {p0}, Lqao;->d()V

    .line 68
    .line 69
    .line 70
    :goto_0
    sget-object p0, Lactx;->a:Lactx;

    .line 71
    .line 72
    return-object p0

    .line 73
    :pswitch_2
    iget-object p0, p0, Lacs;->a:Ljava/lang/Object;

    .line 74
    .line 75
    invoke-static {p1}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/service/personalcontext/insight/ContextInsight;

    .line 76
    .line 77
    .line 78
    move-result-object p1

    .line 79
    check-cast p0, Ldmy;

    .line 80
    .line 81
    iget-object p0, p0, Ldmy;->h:Ldmv;

    .line 82
    .line 83
    if-eqz p0, :cond_2

    .line 84
    .line 85
    invoke-interface {p0, p1}, Ldmv;->a(Landroid/service/personalcontext/insight/ContextInsight;)V

    .line 86
    .line 87
    .line 88
    :cond_2
    sget-object p0, Lactx;->a:Lactx;

    .line 89
    .line 90
    return-object p0

    .line 91
    :pswitch_3
    iget-object p0, p0, Lacs;->a:Ljava/lang/Object;

    .line 92
    .line 93
    check-cast p1, Ldnl;

    .line 94
    .line 95
    check-cast p0, Ldmy;

    .line 96
    .line 97
    iget-object p0, p0, Ldmy;->h:Ldmv;

    .line 98
    .line 99
    if-eqz p0, :cond_3

    .line 100
    .line 101
    invoke-interface {p0, p1}, Ldmv;->b(Ldnl;)V

    .line 102
    .line 103
    .line 104
    :cond_3
    sget-object p0, Lactx;->a:Lactx;

    .line 105
    .line 106
    return-object p0

    .line 107
    :pswitch_4
    check-cast p1, Ldqg;

    .line 108
    .line 109
    const-string p2, "event"

    .line 110
    .line 111
    invoke-static {p1, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 112
    .line 113
    .line 114
    iget-object p2, p1, Ldqg;->d:Ldry;

    .line 115
    .line 116
    invoke-virtual {p2}, Ldry;->ordinal()I

    .line 117
    .line 118
    .line 119
    move-result p2

    .line 120
    iget-object p0, p0, Lacs;->a:Ljava/lang/Object;

    .line 121
    .line 122
    check-cast p0, Ldmy;

    .line 123
    .line 124
    iget-object p0, p0, Ldmy;->m:Ldmr;

    .line 125
    .line 126
    if-eqz p2, :cond_9

    .line 127
    .line 128
    if-eq p2, v1, :cond_7

    .line 129
    .line 130
    const/4 v0, 0x2

    .line 131
    if-ne p2, v0, :cond_6

    .line 132
    .line 133
    new-array p2, v1, [Ljava/lang/Object;

    .line 134
    .line 135
    aput-object p1, p2, v2

    .line 136
    .line 137
    invoke-static {p2, v1}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 138
    .line 139
    .line 140
    move-result-object p2

    .line 141
    const-string v0, "NestedScrollDispatchEffect NestedScrollStopEvent: %s"

    .line 142
    .line 143
    invoke-static {v0, p2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 144
    .line 145
    .line 146
    move-result-object p2

    .line 147
    const-string v0, "format(...)"

    .line 148
    .line 149
    invoke-static {p2, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    iget p2, p1, Ldqg;->f:F

    .line 153
    .line 154
    neg-float p2, p2

    .line 155
    iget p1, p1, Ldqg;->g:F

    .line 156
    .line 157
    neg-float p1, p1

    .line 158
    const/4 v0, 0x0

    .line 159
    cmpg-float v2, p2, v0

    .line 160
    .line 161
    if-nez v2, :cond_4

    .line 162
    .line 163
    cmpg-float v0, p1, v0

    .line 164
    .line 165
    if-eqz v0, :cond_5

    .line 166
    .line 167
    :cond_4
    invoke-virtual {p0, p2, p1}, Ldmr;->c(FF)Z

    .line 168
    .line 169
    .line 170
    invoke-virtual {p0, p2, p1, v1}, Ldmr;->b(FFZ)Z

    .line 171
    .line 172
    .line 173
    :cond_5
    invoke-virtual {p0}, Ldmr;->a()V

    .line 174
    .line 175
    .line 176
    goto/16 :goto_3

    .line 177
    .line 178
    :cond_6
    new-instance p0, Lacti;

    .line 179
    .line 180
    invoke-direct {p0}, Lacti;-><init>()V

    .line 181
    .line 182
    .line 183
    throw p0

    .line 184
    :cond_7
    new-array p2, v1, [Ljava/lang/Object;

    .line 185
    .line 186
    aput-object p1, p2, v2

    .line 187
    .line 188
    invoke-static {p2, v1}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 189
    .line 190
    .line 191
    move-result-object p2

    .line 192
    const-string v0, "NestedScrollDispatchEffect NestedScrollDelta: %s"

    .line 193
    .line 194
    invoke-static {v0, p2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 195
    .line 196
    .line 197
    move-result-object p2

    .line 198
    const-string v0, "format(...)"

    .line 199
    .line 200
    invoke-static {p2, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 201
    .line 202
    .line 203
    iget p2, p1, Ldqg;->f:F

    .line 204
    .line 205
    float-to-int p2, p2

    .line 206
    iget p1, p1, Ldqg;->g:F

    .line 207
    .line 208
    float-to-int p1, p1

    .line 209
    neg-int p1, p1

    .line 210
    neg-int p2, p2

    .line 211
    if-nez p2, :cond_8

    .line 212
    .line 213
    if-eqz p1, :cond_f

    .line 214
    .line 215
    move p2, v2

    .line 216
    :cond_8
    iget-object v0, p0, Ldmr;->c:[I

    .line 217
    .line 218
    aput v2, v0, v2

    .line 219
    .line 220
    aput v2, v0, v1

    .line 221
    .line 222
    iget-object v8, p0, Ldmr;->d:[I

    .line 223
    .line 224
    aput v2, v8, v2

    .line 225
    .line 226
    aput v2, v8, v1

    .line 227
    .line 228
    invoke-virtual {p0, p2, p1, v0, v8}, Ldmr;->d(II[I[I)Z

    .line 229
    .line 230
    .line 231
    aget v2, v0, v2

    .line 232
    .line 233
    sub-int v6, p2, v2

    .line 234
    .line 235
    aget p2, v0, v1

    .line 236
    .line 237
    sub-int v7, p1, p2

    .line 238
    .line 239
    iget-object v3, p0, Ldmr;->b:Lbns;

    .line 240
    .line 241
    const/4 v9, 0x0

    .line 242
    const/4 v10, 0x0

    .line 243
    const/4 v4, 0x0

    .line 244
    const/4 v5, 0x0

    .line 245
    invoke-virtual/range {v3 .. v10}, Lbns;->f(IIII[II[I)Z

    .line 246
    .line 247
    .line 248
    goto :goto_3

    .line 249
    :cond_9
    new-array p2, v1, [Ljava/lang/Object;

    .line 250
    .line 251
    aput-object p1, p2, v2

    .line 252
    .line 253
    invoke-static {p2, v1}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    move-result-object p2

    .line 257
    const-string v0, "NestedScrollDispatchEffect NestedScrollStartEvent: %s"

    .line 258
    .line 259
    invoke-static {v0, p2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 260
    .line 261
    .line 262
    move-result-object p2

    .line 263
    const-string v0, "format(...)"

    .line 264
    .line 265
    invoke-static {p2, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 266
    .line 267
    .line 268
    iget-object p2, p0, Ldmr;->a:Ldmy;

    .line 269
    .line 270
    invoke-virtual {p2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 271
    .line 272
    .line 273
    move-result-object p2

    .line 274
    :goto_1
    if-eqz p2, :cond_e

    .line 275
    .line 276
    instance-of v0, p2, Landroidx/core/widget/NestedScrollView;

    .line 277
    .line 278
    if-eqz v0, :cond_a

    .line 279
    .line 280
    move-object v0, p2

    .line 281
    check-cast v0, Landroidx/core/widget/NestedScrollView;

    .line 282
    .line 283
    invoke-virtual {v0, v2}, Landroidx/core/widget/NestedScrollView;->j(I)V

    .line 284
    .line 285
    .line 286
    goto :goto_2

    .line 287
    :cond_a
    instance-of v0, p2, Landroid/widget/ScrollView;

    .line 288
    .line 289
    if-eqz v0, :cond_b

    .line 290
    .line 291
    move-object v0, p2

    .line 292
    check-cast v0, Landroid/widget/ScrollView;

    .line 293
    .line 294
    invoke-virtual {v0, v2}, Landroid/widget/ScrollView;->fling(I)V

    .line 295
    .line 296
    .line 297
    goto :goto_2

    .line 298
    :cond_b
    instance-of v0, p2, Landroid/widget/HorizontalScrollView;

    .line 299
    .line 300
    if-eqz v0, :cond_c

    .line 301
    .line 302
    move-object v0, p2

    .line 303
    check-cast v0, Landroid/widget/HorizontalScrollView;

    .line 304
    .line 305
    invoke-virtual {v0, v2}, Landroid/widget/HorizontalScrollView;->fling(I)V

    .line 306
    .line 307
    .line 308
    goto :goto_2

    .line 309
    :cond_c
    instance-of v0, p2, Landroid/support/v7/widget/RecyclerView;

    .line 310
    .line 311
    if-eqz v0, :cond_d

    .line 312
    .line 313
    move-object v0, p2

    .line 314
    check-cast v0, Landroid/support/v7/widget/RecyclerView;

    .line 315
    .line 316
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->ao()V

    .line 317
    .line 318
    .line 319
    :cond_d
    :goto_2
    invoke-interface {p2}, Landroid/view/ViewParent;->getParent()Landroid/view/ViewParent;

    .line 320
    .line 321
    .line 322
    move-result-object p2

    .line 323
    goto :goto_1

    .line 324
    :cond_e
    iget p1, p1, Ldqg;->e:I

    .line 325
    .line 326
    if-eqz p1, :cond_f

    .line 327
    .line 328
    invoke-virtual {p0, p1}, Ldmr;->e(I)Z

    .line 329
    .line 330
    .line 331
    :cond_f
    :goto_3
    sget-object p0, Lactx;->a:Lactx;

    .line 332
    .line 333
    return-object p0

    .line 334
    :pswitch_5
    check-cast p1, Ldmg;

    .line 335
    .line 336
    iget-object p0, p0, Lacs;->a:Ljava/lang/Object;

    .line 337
    .line 338
    if-eqz p1, :cond_10

    .line 339
    .line 340
    iget p2, p1, Ldmg;->a:I

    .line 341
    .line 342
    iget p1, p1, Ldmg;->b:I

    .line 343
    .line 344
    goto :goto_4

    .line 345
    :cond_10
    move-object p1, p0

    .line 346
    check-cast p1, Ldmy;

    .line 347
    .line 348
    iget-object p1, p1, Ldmy;->p:Landroid/util/Size;

    .line 349
    .line 350
    invoke-virtual {p1}, Landroid/util/Size;->getWidth()I

    .line 351
    .line 352
    .line 353
    move-result p2

    .line 354
    move-object p1, p0

    .line 355
    check-cast p1, Ldmy;

    .line 356
    .line 357
    iget-object p1, p1, Ldmy;->p:Landroid/util/Size;

    .line 358
    .line 359
    invoke-virtual {p1}, Landroid/util/Size;->getHeight()I

    .line 360
    .line 361
    .line 362
    move-result p1

    .line 363
    :goto_4
    check-cast p0, Ldmy;

    .line 364
    .line 365
    iget-object v0, p0, Ldmy;->g:Ldmw;

    .line 366
    .line 367
    invoke-static {p2, v1}, Lacyo;->r(II)I

    .line 368
    .line 369
    .line 370
    move-result v2

    .line 371
    invoke-virtual {v0}, Ldmw;->getHolder()Landroid/view/SurfaceHolder;

    .line 372
    .line 373
    .line 374
    move-result-object v0

    .line 375
    invoke-static {p1, v1}, Lacyo;->r(II)I

    .line 376
    .line 377
    .line 378
    move-result v1

    .line 379
    invoke-interface {v0, v2, v1}, Landroid/view/SurfaceHolder;->setFixedSize(II)V

    .line 380
    .line 381
    .line 382
    iget-object v0, p0, Ldmy;->e:Landroid/view/View;

    .line 383
    .line 384
    if-eqz v0, :cond_11

    .line 385
    .line 386
    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 387
    .line 388
    .line 389
    move-result-object v0

    .line 390
    if-eqz v0, :cond_11

    .line 391
    .line 392
    iput p2, v0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 393
    .line 394
    iput p1, v0, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 395
    .line 396
    :cond_11
    invoke-virtual {p0}, Ldmy;->requestLayout()V

    .line 397
    .line 398
    .line 399
    sget-object p0, Lactx;->a:Lactx;

    .line 400
    .line 401
    return-object p0

    .line 402
    :pswitch_6
    check-cast p1, Ldoe;

    .line 403
    .line 404
    new-array p2, v1, [Ljava/lang/Object;

    .line 405
    .line 406
    aput-object p1, p2, v2

    .line 407
    .line 408
    invoke-static {p2, v1}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 409
    .line 410
    .line 411
    move-result-object p2

    .line 412
    const-string v0, "ACE embedded visibility: %s"

    .line 413
    .line 414
    invoke-static {v0, p2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 415
    .line 416
    .line 417
    move-result-object p2

    .line 418
    const-string v0, "format(...)"

    .line 419
    .line 420
    invoke-static {p2, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 421
    .line 422
    .line 423
    const-string p2, "<set-?>"

    .line 424
    .line 425
    invoke-static {p1, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 426
    .line 427
    .line 428
    sget-object p2, Ldmy;->a:[Laczx;

    .line 429
    .line 430
    aget-object v0, p2, v1

    .line 431
    .line 432
    iget-object p0, p0, Lacs;->a:Ljava/lang/Object;

    .line 433
    .line 434
    check-cast p0, Ldmy;

    .line 435
    .line 436
    iget-object v3, p0, Ldmy;->j:Lacze;

    .line 437
    .line 438
    invoke-interface {v3, v0, p1}, Lacze;->b(Laczx;Ljava/lang/Object;)V

    .line 439
    .line 440
    .line 441
    iget-object v0, p0, Ldmy;->c:Landroid/view/View;

    .line 442
    .line 443
    const/16 v3, 0x8

    .line 444
    .line 445
    if-eqz v0, :cond_13

    .line 446
    .line 447
    instance-of v4, p1, Ldnt;

    .line 448
    .line 449
    if-eq v1, v4, :cond_12

    .line 450
    .line 451
    move v4, v3

    .line 452
    goto :goto_5

    .line 453
    :cond_12
    move v4, v2

    .line 454
    :goto_5
    invoke-virtual {v0, v4}, Landroid/view/View;->setVisibility(I)V

    .line 455
    .line 456
    .line 457
    :cond_13
    iget-object v0, p0, Ldmy;->d:Landroid/view/View;

    .line 458
    .line 459
    if-eqz v0, :cond_15

    .line 460
    .line 461
    instance-of v4, p1, Ldnw;

    .line 462
    .line 463
    if-eq v1, v4, :cond_14

    .line 464
    .line 465
    move v4, v3

    .line 466
    goto :goto_6

    .line 467
    :cond_14
    move v4, v2

    .line 468
    :goto_6
    invoke-virtual {v0, v4}, Landroid/view/View;->setVisibility(I)V

    .line 469
    .line 470
    .line 471
    :cond_15
    iget-object v0, p0, Ldmy;->e:Landroid/view/View;

    .line 472
    .line 473
    if-eqz v0, :cond_17

    .line 474
    .line 475
    instance-of v4, p1, Ldnw;

    .line 476
    .line 477
    if-eq v1, v4, :cond_16

    .line 478
    .line 479
    move v4, v3

    .line 480
    goto :goto_7

    .line 481
    :cond_16
    move v4, v2

    .line 482
    :goto_7
    invoke-virtual {v0, v4}, Landroid/view/View;->setVisibility(I)V

    .line 483
    .line 484
    .line 485
    :cond_17
    iget-object v0, p0, Ldmy;->f:Landroid/view/View;

    .line 486
    .line 487
    if-eqz v0, :cond_19

    .line 488
    .line 489
    instance-of v4, p1, Ldnp;

    .line 490
    .line 491
    if-ne v1, v4, :cond_18

    .line 492
    .line 493
    move v3, v2

    .line 494
    :cond_18
    invoke-virtual {v0, v3}, Landroid/view/View;->setVisibility(I)V

    .line 495
    .line 496
    .line 497
    :cond_19
    iget-object v0, p0, Ldmy;->g:Ldmw;

    .line 498
    .line 499
    instance-of v1, p1, Ldob;

    .line 500
    .line 501
    if-eqz v1, :cond_1a

    .line 502
    .line 503
    invoke-virtual {v0}, Ldmw;->getParent()Landroid/view/ViewParent;

    .line 504
    .line 505
    .line 506
    move-result-object v1

    .line 507
    if-nez v1, :cond_1b

    .line 508
    .line 509
    invoke-virtual {p0, v0, v2}, Ldmy;->addView(Landroid/view/View;I)V

    .line 510
    .line 511
    .line 512
    goto :goto_8

    .line 513
    :cond_1a
    invoke-virtual {p0, v0}, Ldmy;->removeView(Landroid/view/View;)V

    .line 514
    .line 515
    .line 516
    :cond_1b
    :goto_8
    if-eqz p1, :cond_1e

    .line 517
    .line 518
    instance-of v0, p1, Ldnz;

    .line 519
    .line 520
    if-eqz v0, :cond_1d

    .line 521
    .line 522
    iget-object p1, p0, Ldmy;->i:Lacze;

    .line 523
    .line 524
    aget-object p2, p2, v2

    .line 525
    .line 526
    invoke-interface {p1, p2}, Lacze;->a(Laczx;)Ljava/lang/Object;

    .line 527
    .line 528
    .line 529
    move-result-object p1

    .line 530
    check-cast p1, Ldmx;

    .line 531
    .line 532
    if-eqz p1, :cond_1c

    .line 533
    .line 534
    invoke-interface {p1}, Ldmx;->a()V

    .line 535
    .line 536
    .line 537
    goto :goto_9

    .line 538
    :cond_1c
    iget-object p0, p0, Ldmy;->q:Ldnk;

    .line 539
    .line 540
    const/4 p1, 0x0

    .line 541
    invoke-virtual {p0, p1}, Ldnk;->a(Ljava/util/concurrent/CancellationException;)V

    .line 542
    .line 543
    .line 544
    goto :goto_9

    .line 545
    :cond_1d
    instance-of p1, p1, Ldnx;

    .line 546
    .line 547
    if-eqz p1, :cond_1e

    .line 548
    .line 549
    iget-object p0, p0, Ldmy;->q:Ldnk;

    .line 550
    .line 551
    invoke-virtual {p0}, Ldnk;->f()V

    .line 552
    .line 553
    .line 554
    :cond_1e
    :goto_9
    sget-object p0, Lactx;->a:Lactx;

    .line 555
    .line 556
    return-object p0

    .line 557
    :pswitch_7
    iget-object p0, p0, Lacs;->a:Ljava/lang/Object;

    .line 558
    .line 559
    move-object p2, p0

    .line 560
    check-cast p2, Laga;

    .line 561
    .line 562
    iget-object p2, p2, Laga;->c:Ljava/lang/Object;

    .line 563
    .line 564
    check-cast p1, Lagq;

    .line 565
    .line 566
    monitor-enter p2

    .line 567
    :try_start_0
    instance-of v0, p1, Laeo;

    .line 568
    .line 569
    if-eqz v0, :cond_1f

    .line 570
    .line 571
    new-instance v0, Lafy;

    .line 572
    .line 573
    check-cast p1, Laeo;

    .line 574
    .line 575
    iget-object p1, p1, Laeo;->a:Laek;

    .line 576
    .line 577
    check-cast p1, Labq;

    .line 578
    .line 579
    invoke-direct {v0, p1}, Lafy;-><init>(Labq;)V

    .line 580
    .line 581
    .line 582
    move-object p1, p0

    .line 583
    check-cast p1, Laga;

    .line 584
    .line 585
    iput-object v0, p1, Laga;->e:Lafy;

    .line 586
    .line 587
    new-instance p1, Laeo;

    .line 588
    .line 589
    invoke-direct {p1, v0}, Laeo;-><init>(Laek;)V

    .line 590
    .line 591
    .line 592
    check-cast p0, Laga;

    .line 593
    .line 594
    invoke-virtual {p0, p1}, Laga;->b(Lagq;)V

    .line 595
    .line 596
    .line 597
    goto :goto_a

    .line 598
    :cond_1f
    check-cast p0, Laga;

    .line 599
    .line 600
    invoke-virtual {p0, p1}, Laga;->b(Lagq;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 601
    .line 602
    .line 603
    :goto_a
    monitor-exit p2

    .line 604
    sget-object p0, Lactx;->a:Lactx;

    .line 605
    .line 606
    return-object p0

    .line 607
    :catchall_0
    move-exception v0

    .line 608
    move-object p0, v0

    .line 609
    monitor-exit p2

    .line 610
    throw p0

    .line 611
    :pswitch_8
    check-cast p1, Lagq;

    .line 612
    .line 613
    instance-of v0, p1, Laim;

    .line 614
    .line 615
    if-eqz v0, :cond_20

    .line 616
    .line 617
    iget-object p0, p0, Lacs;->a:Ljava/lang/Object;

    .line 618
    .line 619
    check-cast p0, Ladb;

    .line 620
    .line 621
    iget-object p0, p0, Ladb;->g:Ladjd;

    .line 622
    .line 623
    invoke-virtual {p0, p1, p2}, Ladjd;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 624
    .line 625
    .line 626
    move-result-object p0

    .line 627
    sget-object p1, Lacwf;->a:Lacwf;

    .line 628
    .line 629
    if-eq p0, p1, :cond_28

    .line 630
    .line 631
    goto :goto_b

    .line 632
    :cond_20
    instance-of v0, p1, Laio;

    .line 633
    .line 634
    if-eqz v0, :cond_21

    .line 635
    .line 636
    iget-object p0, p0, Lacs;->a:Ljava/lang/Object;

    .line 637
    .line 638
    check-cast p0, Ladb;

    .line 639
    .line 640
    iget-object p0, p0, Ladb;->g:Ladjd;

    .line 641
    .line 642
    invoke-virtual {p0, p1, p2}, Ladjd;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 643
    .line 644
    .line 645
    move-result-object p0

    .line 646
    sget-object p1, Lacwf;->a:Lacwf;

    .line 647
    .line 648
    if-eq p0, p1, :cond_28

    .line 649
    .line 650
    :goto_b
    sget-object p0, Lactx;->a:Lactx;

    .line 651
    .line 652
    return-object p0

    .line 653
    :cond_21
    instance-of p1, p1, Lain;

    .line 654
    .line 655
    if-eqz p1, :cond_22

    .line 656
    .line 657
    iget-object p0, p0, Lacs;->a:Ljava/lang/Object;

    .line 658
    .line 659
    sget-object p1, Lactx;->a:Lactx;

    .line 660
    .line 661
    check-cast p0, Ladb;

    .line 662
    .line 663
    iget-object p0, p0, Ladb;->d:Ladil;

    .line 664
    .line 665
    invoke-interface {p0, p1, p2}, Ladil;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 666
    .line 667
    .line 668
    move-result-object p0

    .line 669
    sget-object p2, Lacwf;->a:Lacwf;

    .line 670
    .line 671
    if-eq p0, p2, :cond_28

    .line 672
    .line 673
    move-object p0, p1

    .line 674
    return-object p0

    .line 675
    :cond_22
    sget-object p0, Lactx;->a:Lactx;

    .line 676
    .line 677
    return-object p0

    .line 678
    :pswitch_9
    check-cast p1, Lagq;

    .line 679
    .line 680
    instance-of p2, p1, Laim;

    .line 681
    .line 682
    if-eqz p2, :cond_24

    .line 683
    .line 684
    move-object p2, p1

    .line 685
    check-cast p2, Laim;

    .line 686
    .line 687
    iget-object p2, p2, Laim;->a:Ljava/lang/String;

    .line 688
    .line 689
    iget-object p0, p0, Lacs;->a:Ljava/lang/Object;

    .line 690
    .line 691
    check-cast p0, Lacv;

    .line 692
    .line 693
    invoke-virtual {p0}, Lacv;->f()Ljava/lang/String;

    .line 694
    .line 695
    .line 696
    move-result-object v0

    .line 697
    invoke-static {p2, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 698
    .line 699
    .line 700
    move-result p2

    .line 701
    if-eqz p2, :cond_23

    .line 702
    .line 703
    invoke-virtual {p0, p1}, Lacv;->k(Lagq;)V

    .line 704
    .line 705
    .line 706
    goto :goto_c

    .line 707
    :cond_23
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 708
    .line 709
    const-string p1, "Check failed."

    .line 710
    .line 711
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 712
    .line 713
    .line 714
    throw p0

    .line 715
    :cond_24
    instance-of p2, p1, Laio;

    .line 716
    .line 717
    if-eqz p2, :cond_26

    .line 718
    .line 719
    move-object p2, p1

    .line 720
    check-cast p2, Laio;

    .line 721
    .line 722
    iget-object p2, p2, Laio;->a:Ljava/lang/String;

    .line 723
    .line 724
    iget-object p0, p0, Lacs;->a:Ljava/lang/Object;

    .line 725
    .line 726
    check-cast p0, Lacv;

    .line 727
    .line 728
    invoke-virtual {p0}, Lacv;->f()Ljava/lang/String;

    .line 729
    .line 730
    .line 731
    move-result-object v0

    .line 732
    invoke-static {p2, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 733
    .line 734
    .line 735
    move-result p2

    .line 736
    if-eqz p2, :cond_25

    .line 737
    .line 738
    invoke-virtual {p0, p1}, Lacv;->k(Lagq;)V

    .line 739
    .line 740
    .line 741
    goto :goto_c

    .line 742
    :cond_25
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 743
    .line 744
    const-string p1, "Check failed."

    .line 745
    .line 746
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 747
    .line 748
    .line 749
    throw p0

    .line 750
    :cond_26
    :goto_c
    sget-object p0, Lactx;->a:Lactx;

    .line 751
    .line 752
    goto :goto_f

    .line 753
    :pswitch_a
    check-cast p1, Lactx;

    .line 754
    .line 755
    iget-object p0, p0, Lacs;->a:Ljava/lang/Object;

    .line 756
    .line 757
    sget-object p1, Lain;->a:Lain;

    .line 758
    .line 759
    check-cast p0, Lacv;

    .line 760
    .line 761
    invoke-virtual {p0, p1}, Lacv;->k(Lagq;)V

    .line 762
    .line 763
    .line 764
    sget-object p0, Lactx;->a:Lactx;

    .line 765
    .line 766
    goto :goto_f

    .line 767
    :goto_d
    iget-object p2, p0, Lacs;->a:Ljava/lang/Object;

    .line 768
    .line 769
    check-cast p2, Ljdt;

    .line 770
    .line 771
    iget-object p2, p2, Ljdt;->i:Ladjd;

    .line 772
    .line 773
    invoke-virtual {p2}, Ladjd;->c()Ljava/lang/Object;

    .line 774
    .line 775
    .line 776
    move-result-object v0

    .line 777
    move-object v1, v0

    .line 778
    check-cast v1, Ljdf;

    .line 779
    .line 780
    instance-of v2, p1, Ljby;

    .line 781
    .line 782
    instance-of v3, p1, Ljbz;

    .line 783
    .line 784
    move v4, v3

    .line 785
    sget-object v3, Ljde;->a:Ljde;

    .line 786
    .line 787
    if-eqz v4, :cond_27

    .line 788
    .line 789
    move-object v4, p1

    .line 790
    check-cast v4, Ljbz;

    .line 791
    .line 792
    iget-object v4, v4, Ljbz;->a:Ljava/util/List;

    .line 793
    .line 794
    goto :goto_e

    .line 795
    :cond_27
    sget-object v4, Lacuo;->a:Lacuo;

    .line 796
    .line 797
    :goto_e
    const/4 v6, 0x0

    .line 798
    const/16 v7, 0x18

    .line 799
    .line 800
    const/4 v5, 0x0

    .line 801
    invoke-static/range {v1 .. v7}, Ljdf;->b(Ljdf;ZLjde;Ljava/util/List;Ljava/util/Set;Ljava/util/Set;I)Ljdf;

    .line 802
    .line 803
    .line 804
    move-result-object v1

    .line 805
    invoke-virtual {p2, v0, v1}, Ladjd;->f(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 806
    .line 807
    .line 808
    move-result p2

    .line 809
    if-eqz p2, :cond_29

    .line 810
    .line 811
    sget-object p0, Lactx;->a:Lactx;

    .line 812
    .line 813
    :cond_28
    :goto_f
    return-object p0

    .line 814
    :cond_29
    goto :goto_d

    .line 815
    :pswitch_data_0
    .packed-switch 0x0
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
