.class public final synthetic Lawn;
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
    iput p2, p0, Lawn;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lawn;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;I[B)V
    .locals 0

    .line 9
    iput p2, p0, Lawn;->$cid:I

    iput-object p1, p0, Lawn;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 15

    .line 1
    iget v0, p0, Lawn;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, 0x0

    .line 6
    const/4 v4, 0x0

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Lawn;->a:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast p0, Lbxq;

    .line 13
    .line 14
    invoke-virtual {p0}, Lbxq;->b()V

    .line 15
    .line 16
    .line 17
    return-void

    .line 18
    :pswitch_0
    iget-object p0, p0, Lawn;->a:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast p0, Lbxi;

    .line 21
    .line 22
    iget-object p0, p0, Lbxi;->a:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast p0, Lbor;

    .line 25
    .line 26
    invoke-virtual {p0}, Lbor;->b()V

    .line 27
    .line 28
    .line 29
    return-void

    .line 30
    :pswitch_1
    iget-object p0, p0, Lawn;->a:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast p0, Lbws;

    .line 33
    .line 34
    invoke-virtual {p0}, Lbws;->a()V

    .line 35
    .line 36
    .line 37
    return-void

    .line 38
    :pswitch_2
    iget-object p0, p0, Lawn;->a:Ljava/lang/Object;

    .line 39
    .line 40
    check-cast p0, Lbvi;

    .line 41
    .line 42
    iget-object p0, p0, Lbvi;->i:Lacjv;

    .line 43
    .line 44
    iget-object p0, p0, Lacjv;->a:Ljava/lang/Object;

    .line 45
    .line 46
    check-cast p0, Lbvi;

    .line 47
    .line 48
    iget-object v0, p0, Lbvi;->e:Lbwd;

    .line 49
    .line 50
    instance-of v1, v0, Lbvh;

    .line 51
    .line 52
    if-eqz v1, :cond_0

    .line 53
    .line 54
    move-object v1, v0

    .line 55
    check-cast v1, Lbvh;

    .line 56
    .line 57
    iget-boolean v2, v1, Lbvh;->a:Z

    .line 58
    .line 59
    if-eqz v2, :cond_0

    .line 60
    .line 61
    iget-wide v1, v1, Lbvh;->b:J

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_0
    invoke-static {}, Landroid/view/animation/AnimationUtils;->currentAnimationTimeMillis()J

    .line 65
    .line 66
    .line 67
    move-result-wide v1

    .line 68
    :goto_0
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 69
    .line 70
    .line 71
    move-result-wide v5

    .line 72
    move v7, v4

    .line 73
    :goto_1
    iget-object v8, p0, Lbvi;->c:Ljava/util/ArrayList;

    .line 74
    .line 75
    invoke-virtual {v8}, Ljava/util/ArrayList;->size()I

    .line 76
    .line 77
    .line 78
    move-result v9

    .line 79
    if-ge v7, v9, :cond_3

    .line 80
    .line 81
    invoke-virtual {v8, v7}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v8

    .line 85
    check-cast v8, Lbvd;

    .line 86
    .line 87
    if-eqz v8, :cond_2

    .line 88
    .line 89
    iget-object v9, p0, Lbvi;->b:Lbar;

    .line 90
    .line 91
    invoke-virtual {v9, v8}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object v10

    .line 95
    check-cast v10, Ljava/lang/Long;

    .line 96
    .line 97
    if-eqz v10, :cond_1

    .line 98
    .line 99
    invoke-virtual {v10}, Ljava/lang/Long;->longValue()J

    .line 100
    .line 101
    .line 102
    move-result-wide v10

    .line 103
    cmp-long v10, v10, v5

    .line 104
    .line 105
    if-gez v10, :cond_2

    .line 106
    .line 107
    invoke-virtual {v9, v8}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    :cond_1
    invoke-interface {v8, v1, v2}, Lbvd;->a(J)V

    .line 111
    .line 112
    .line 113
    :cond_2
    add-int/lit8 v7, v7, 0x1

    .line 114
    .line 115
    goto :goto_1

    .line 116
    :cond_3
    iget-boolean v1, p0, Lbvi;->f:Z

    .line 117
    .line 118
    if-eqz v1, :cond_7

    .line 119
    .line 120
    invoke-virtual {v8}, Ljava/util/ArrayList;->size()I

    .line 121
    .line 122
    .line 123
    move-result v1

    .line 124
    add-int/lit8 v1, v1, -0x1

    .line 125
    .line 126
    :goto_2
    if-ltz v1, :cond_5

    .line 127
    .line 128
    invoke-virtual {v8, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object v2

    .line 132
    if-nez v2, :cond_4

    .line 133
    .line 134
    invoke-virtual {v8, v1}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    :cond_4
    add-int/lit8 v1, v1, -0x1

    .line 138
    .line 139
    goto :goto_2

    .line 140
    :cond_5
    invoke-virtual {v8}, Ljava/util/ArrayList;->size()I

    .line 141
    .line 142
    .line 143
    move-result v1

    .line 144
    if-nez v1, :cond_6

    .line 145
    .line 146
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 147
    .line 148
    const/16 v2, 0x21

    .line 149
    .line 150
    if-lt v1, v2, :cond_6

    .line 151
    .line 152
    iget-object v1, p0, Lbvi;->h:Lbvf;

    .line 153
    .line 154
    iget-object v2, v1, Lbvf;->a:Ljava/lang/Object;

    .line 155
    .line 156
    invoke-static {v2}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/animation/ValueAnimator$DurationScaleChangeListener;)Z

    .line 157
    .line 158
    .line 159
    iput-object v3, v1, Lbvf;->a:Ljava/lang/Object;

    .line 160
    .line 161
    :cond_6
    iput-boolean v4, p0, Lbvi;->f:Z

    .line 162
    .line 163
    :cond_7
    invoke-virtual {v8}, Ljava/util/ArrayList;->size()I

    .line 164
    .line 165
    .line 166
    move-result v1

    .line 167
    if-lez v1, :cond_16

    .line 168
    .line 169
    iget-object p0, p0, Lbvi;->d:Ljava/lang/Runnable;

    .line 170
    .line 171
    invoke-interface {v0, p0}, Lbwd;->a(Ljava/lang/Runnable;)V

    .line 172
    .line 173
    .line 174
    return-void

    .line 175
    :pswitch_3
    iget-object p0, p0, Lawn;->a:Ljava/lang/Object;

    .line 176
    .line 177
    check-cast p0, Lbsd;

    .line 178
    .line 179
    invoke-virtual {p0, v4}, Lbsd;->f(I)V

    .line 180
    .line 181
    .line 182
    return-void

    .line 183
    :pswitch_4
    iget-object v0, p0, Lawn;->a:Ljava/lang/Object;

    .line 184
    .line 185
    check-cast v0, Lbrp;

    .line 186
    .line 187
    iget-boolean v1, v0, Lbrp;->e:Z

    .line 188
    .line 189
    if-eqz v1, :cond_16

    .line 190
    .line 191
    iget-boolean v1, v0, Lbrp;->c:Z

    .line 192
    .line 193
    if-eqz v1, :cond_8

    .line 194
    .line 195
    iput-boolean v4, v0, Lbrp;->c:Z

    .line 196
    .line 197
    iget-object v1, v0, Lbrp;->a:Lbro;

    .line 198
    .line 199
    invoke-static {}, Landroid/view/animation/AnimationUtils;->currentAnimationTimeMillis()J

    .line 200
    .line 201
    .line 202
    move-result-wide v2

    .line 203
    iput-wide v2, v1, Lbro;->e:J

    .line 204
    .line 205
    const-wide/16 v5, -0x1

    .line 206
    .line 207
    iput-wide v5, v1, Lbro;->g:J

    .line 208
    .line 209
    iput-wide v2, v1, Lbro;->f:J

    .line 210
    .line 211
    const/high16 v2, 0x3f000000    # 0.5f

    .line 212
    .line 213
    iput v2, v1, Lbro;->h:F

    .line 214
    .line 215
    :cond_8
    iget-object v1, v0, Lbrp;->a:Lbro;

    .line 216
    .line 217
    iget-wide v2, v1, Lbro;->g:J

    .line 218
    .line 219
    const-wide/16 v5, 0x0

    .line 220
    .line 221
    cmp-long v2, v2, v5

    .line 222
    .line 223
    if-lez v2, :cond_9

    .line 224
    .line 225
    invoke-static {}, Landroid/view/animation/AnimationUtils;->currentAnimationTimeMillis()J

    .line 226
    .line 227
    .line 228
    move-result-wide v2

    .line 229
    iget-wide v7, v1, Lbro;->g:J

    .line 230
    .line 231
    iget v9, v1, Lbro;->i:I

    .line 232
    .line 233
    int-to-long v9, v9

    .line 234
    add-long/2addr v7, v9

    .line 235
    cmp-long v2, v2, v7

    .line 236
    .line 237
    if-gtz v2, :cond_c

    .line 238
    .line 239
    :cond_9
    invoke-virtual {v0}, Lbrp;->b()Z

    .line 240
    .line 241
    .line 242
    move-result v2

    .line 243
    if-eqz v2, :cond_c

    .line 244
    .line 245
    iget-boolean v2, v0, Lbrp;->d:Z

    .line 246
    .line 247
    if-eqz v2, :cond_a

    .line 248
    .line 249
    iput-boolean v4, v0, Lbrp;->d:Z

    .line 250
    .line 251
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 252
    .line 253
    .line 254
    move-result-wide v7

    .line 255
    const/4 v13, 0x0

    .line 256
    const/4 v14, 0x0

    .line 257
    const/4 v11, 0x3

    .line 258
    const/4 v12, 0x0

    .line 259
    move-wide v9, v7

    .line 260
    invoke-static/range {v7 .. v14}, Landroid/view/MotionEvent;->obtain(JJIFFI)Landroid/view/MotionEvent;

    .line 261
    .line 262
    .line 263
    move-result-object v2

    .line 264
    iget-object v3, v0, Lbrp;->b:Landroid/view/View;

    .line 265
    .line 266
    invoke-virtual {v3, v2}, Landroid/view/View;->onTouchEvent(Landroid/view/MotionEvent;)Z

    .line 267
    .line 268
    .line 269
    invoke-virtual {v2}, Landroid/view/MotionEvent;->recycle()V

    .line 270
    .line 271
    .line 272
    :cond_a
    iget-wide v2, v1, Lbro;->f:J

    .line 273
    .line 274
    cmp-long v2, v2, v5

    .line 275
    .line 276
    if-eqz v2, :cond_b

    .line 277
    .line 278
    invoke-static {}, Landroid/view/animation/AnimationUtils;->currentAnimationTimeMillis()J

    .line 279
    .line 280
    .line 281
    move-result-wide v2

    .line 282
    invoke-virtual {v1, v2, v3}, Lbro;->a(J)F

    .line 283
    .line 284
    .line 285
    move-result v4

    .line 286
    const/high16 v5, -0x3f800000    # -4.0f

    .line 287
    .line 288
    mul-float/2addr v5, v4

    .line 289
    mul-float/2addr v5, v4

    .line 290
    const/high16 v6, 0x40800000    # 4.0f

    .line 291
    .line 292
    mul-float/2addr v4, v6

    .line 293
    iget-wide v6, v1, Lbro;->f:J

    .line 294
    .line 295
    sub-long v6, v2, v6

    .line 296
    .line 297
    iput-wide v2, v1, Lbro;->f:J

    .line 298
    .line 299
    iget v1, v1, Lbro;->d:F

    .line 300
    .line 301
    long-to-float v2, v6

    .line 302
    add-float/2addr v5, v4

    .line 303
    mul-float/2addr v2, v5

    .line 304
    mul-float/2addr v2, v1

    .line 305
    iget-object v1, v0, Lbrp;->f:Landroid/widget/ListView;

    .line 306
    .line 307
    float-to-int v2, v2

    .line 308
    invoke-virtual {v1, v2}, Landroid/widget/ListView;->scrollListBy(I)V

    .line 309
    .line 310
    .line 311
    iget-object v0, v0, Lbrp;->b:Landroid/view/View;

    .line 312
    .line 313
    sget-object v1, Lboz;->a:[I

    .line 314
    .line 315
    invoke-virtual {v0, p0}, Landroid/view/View;->postOnAnimation(Ljava/lang/Runnable;)V

    .line 316
    .line 317
    .line 318
    return-void

    .line 319
    :cond_b
    new-instance p0, Ljava/lang/RuntimeException;

    .line 320
    .line 321
    const-string v0, "Cannot compute scroll delta before calling start()"

    .line 322
    .line 323
    invoke-direct {p0, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 324
    .line 325
    .line 326
    throw p0

    .line 327
    :cond_c
    iput-boolean v4, v0, Lbrp;->e:Z

    .line 328
    .line 329
    return-void

    .line 330
    :pswitch_5
    iget-object p0, p0, Lawn;->a:Ljava/lang/Object;

    .line 331
    .line 332
    check-cast p0, Lbrn;

    .line 333
    .line 334
    iget-object p0, p0, Lbrn;->a:Landroid/view/View;

    .line 335
    .line 336
    invoke-virtual {p0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 337
    .line 338
    .line 339
    move-result-object v0

    .line 340
    instance-of v1, v0, Landroid/view/ViewGroup;

    .line 341
    .line 342
    if-eqz v1, :cond_16

    .line 343
    .line 344
    check-cast v0, Landroid/view/ViewGroup;

    .line 345
    .line 346
    invoke-virtual {v0, p0}, Landroid/view/ViewGroup;->removeView(Landroid/view/View;)V

    .line 347
    .line 348
    .line 349
    return-void

    .line 350
    :pswitch_6
    iget-object p0, p0, Lawn;->a:Ljava/lang/Object;

    .line 351
    .line 352
    move-object v5, p0

    .line 353
    check-cast v5, Landroid/app/Activity;

    .line 354
    .line 355
    invoke-virtual {v5}, Landroid/app/Activity;->isFinishing()Z

    .line 356
    .line 357
    .line 358
    move-result v0

    .line 359
    if-nez v0, :cond_16

    .line 360
    .line 361
    sget-object v0, Lbjt;->b:Ljava/lang/reflect/Field;

    .line 362
    .line 363
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 364
    .line 365
    const/16 v6, 0x1c

    .line 366
    .line 367
    if-lt v0, v6, :cond_d

    .line 368
    .line 369
    invoke-virtual {v5}, Landroid/app/Activity;->recreate()V

    .line 370
    .line 371
    .line 372
    return-void

    .line 373
    :cond_d
    invoke-static {}, Lbjt;->a()Z

    .line 374
    .line 375
    .line 376
    move-result v0

    .line 377
    if-eqz v0, :cond_e

    .line 378
    .line 379
    sget-object v0, Lbjt;->f:Ljava/lang/reflect/Method;

    .line 380
    .line 381
    if-eqz v0, :cond_11

    .line 382
    .line 383
    :cond_e
    sget-object v0, Lbjt;->e:Ljava/lang/reflect/Method;

    .line 384
    .line 385
    if-nez v0, :cond_f

    .line 386
    .line 387
    sget-object v0, Lbjt;->d:Ljava/lang/reflect/Method;

    .line 388
    .line 389
    if-eqz v0, :cond_11

    .line 390
    .line 391
    :cond_f
    :try_start_0
    sget-object v0, Lbjt;->c:Ljava/lang/reflect/Field;

    .line 392
    .line 393
    invoke-virtual {v0, p0}, Ljava/lang/reflect/Field;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 394
    .line 395
    .line 396
    move-result-object v0

    .line 397
    if-eqz v0, :cond_11

    .line 398
    .line 399
    sget-object v6, Lbjt;->b:Ljava/lang/reflect/Field;

    .line 400
    .line 401
    invoke-virtual {v6, p0}, Ljava/lang/reflect/Field;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 402
    .line 403
    .line 404
    move-result-object v6

    .line 405
    if-eqz v6, :cond_11

    .line 406
    .line 407
    move-object v7, p0

    .line 408
    check-cast v7, Landroid/app/Activity;

    .line 409
    .line 410
    invoke-virtual {v7}, Landroid/app/Activity;->getApplication()Landroid/app/Application;

    .line 411
    .line 412
    .line 413
    move-result-object v7

    .line 414
    new-instance v8, Lbjs;

    .line 415
    .line 416
    move-object v9, p0

    .line 417
    check-cast v9, Landroid/app/Activity;

    .line 418
    .line 419
    invoke-direct {v8, v9}, Lbjs;-><init>(Landroid/app/Activity;)V

    .line 420
    .line 421
    .line 422
    invoke-virtual {v7, v8}, Landroid/app/Application;->registerActivityLifecycleCallbacks(Landroid/app/Application$ActivityLifecycleCallbacks;)V

    .line 423
    .line 424
    .line 425
    sget-object v9, Lbjt;->g:Landroid/os/Handler;

    .line 426
    .line 427
    new-instance v10, Laqg;

    .line 428
    .line 429
    const/16 v11, 0x12

    .line 430
    .line 431
    invoke-direct {v10, v8, v0, v11, v3}, Laqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 432
    .line 433
    .line 434
    invoke-virtual {v9, v10}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 435
    .line 436
    .line 437
    const/16 v9, 0x13

    .line 438
    .line 439
    :try_start_1
    invoke-static {}, Lbjt;->a()Z

    .line 440
    .line 441
    .line 442
    move-result v10

    .line 443
    if-eqz v10, :cond_10

    .line 444
    .line 445
    sget-object p0, Lbjt;->f:Ljava/lang/reflect/Method;

    .line 446
    .line 447
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 448
    .line 449
    .line 450
    move-result-object v10

    .line 451
    const/16 v11, 0x9

    .line 452
    .line 453
    new-array v11, v11, [Ljava/lang/Object;

    .line 454
    .line 455
    aput-object v0, v11, v4

    .line 456
    .line 457
    aput-object v3, v11, v2

    .line 458
    .line 459
    const/4 v0, 0x2

    .line 460
    aput-object v3, v11, v0

    .line 461
    .line 462
    aput-object v10, v11, v1

    .line 463
    .line 464
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 465
    .line 466
    const/4 v1, 0x4

    .line 467
    aput-object v0, v11, v1

    .line 468
    .line 469
    const/4 v1, 0x5

    .line 470
    aput-object v3, v11, v1

    .line 471
    .line 472
    const/4 v1, 0x6

    .line 473
    aput-object v3, v11, v1

    .line 474
    .line 475
    const/4 v1, 0x7

    .line 476
    aput-object v0, v11, v1

    .line 477
    .line 478
    const/16 v1, 0x8

    .line 479
    .line 480
    aput-object v0, v11, v1

    .line 481
    .line 482
    invoke-virtual {p0, v6, v11}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 483
    .line 484
    .line 485
    goto :goto_3

    .line 486
    :cond_10
    check-cast p0, Landroid/app/Activity;

    .line 487
    .line 488
    invoke-virtual {p0}, Landroid/app/Activity;->recreate()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 489
    .line 490
    .line 491
    :goto_3
    :try_start_2
    sget-object p0, Lbjt;->g:Landroid/os/Handler;

    .line 492
    .line 493
    new-instance v0, Laqg;

    .line 494
    .line 495
    invoke-direct {v0, v7, v8, v9, v3}, Laqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 496
    .line 497
    .line 498
    invoke-virtual {p0, v0}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    .line 499
    .line 500
    .line 501
    return-void

    .line 502
    :catchall_0
    move-exception v0

    .line 503
    move-object p0, v0

    .line 504
    sget-object v0, Lbjt;->g:Landroid/os/Handler;

    .line 505
    .line 506
    new-instance v1, Laqg;

    .line 507
    .line 508
    invoke-direct {v1, v7, v8, v9, v3}, Laqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 509
    .line 510
    .line 511
    invoke-virtual {v0, v1}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    .line 512
    .line 513
    .line 514
    throw p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 515
    :catchall_1
    :cond_11
    invoke-virtual {v5}, Landroid/app/Activity;->recreate()V

    .line 516
    .line 517
    .line 518
    return-void

    .line 519
    :pswitch_7
    iget-object p0, p0, Lawn;->a:Ljava/lang/Object;

    .line 520
    .line 521
    check-cast p0, Landroid/view/View;

    .line 522
    .line 523
    invoke-virtual {p0, v2}, Landroid/view/View;->setNestedScrollingEnabled(Z)V

    .line 524
    .line 525
    .line 526
    return-void

    .line 527
    :pswitch_8
    iget-object p0, p0, Lawn;->a:Ljava/lang/Object;

    .line 528
    .line 529
    check-cast p0, Lvqp;

    .line 530
    .line 531
    invoke-virtual {p0}, Lvqp;->d()V

    .line 532
    .line 533
    .line 534
    return-void

    .line 535
    :pswitch_9
    iget-object p0, p0, Lawn;->a:Ljava/lang/Object;

    .line 536
    .line 537
    check-cast p0, Layg;

    .line 538
    .line 539
    iget-object v0, p0, Layg;->d:Lala;

    .line 540
    .line 541
    if-eqz v0, :cond_16

    .line 542
    .line 543
    invoke-virtual {p0}, Layg;->f()V

    .line 544
    .line 545
    .line 546
    iget-object v0, p0, Layg;->e:Layj;

    .line 547
    .line 548
    if-eqz v0, :cond_16

    .line 549
    .line 550
    iget-object p0, p0, Layg;->g:Ljava/util/HashSet;

    .line 551
    .line 552
    iget-object v1, v0, Layj;->a:Ljava/lang/Object;

    .line 553
    .line 554
    monitor-enter v1

    .line 555
    :try_start_3
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 556
    .line 557
    .line 558
    move-result-object p0

    .line 559
    :goto_4
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 560
    .line 561
    .line 562
    move-result v2

    .line 563
    if-eqz v2, :cond_13

    .line 564
    .line 565
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 566
    .line 567
    .line 568
    move-result-object v2

    .line 569
    check-cast v2, Layi;

    .line 570
    .line 571
    iget-object v3, v0, Layj;->b:Ljava/util/Map;

    .line 572
    .line 573
    invoke-interface {v3, v2}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 574
    .line 575
    .line 576
    move-result v4

    .line 577
    if-eqz v4, :cond_12

    .line 578
    .line 579
    invoke-interface {v3, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 580
    .line 581
    .line 582
    move-result-object v2

    .line 583
    check-cast v2, Landroidx/camera/lifecycle/LifecycleCamera;

    .line 584
    .line 585
    invoke-virtual {v0, v2}, Layj;->d(Landroidx/camera/lifecycle/LifecycleCamera;)V

    .line 586
    .line 587
    .line 588
    :cond_12
    goto :goto_4

    .line 589
    :cond_13
    monitor-exit v1

    .line 590
    return-void

    .line 591
    :goto_5
    monitor-exit v1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 592
    throw p0

    .line 593
    :catchall_2
    move-exception v0

    .line 594
    move-object p0, v0

    .line 595
    goto :goto_5

    .line 596
    :pswitch_a
    iget-object p0, p0, Lawn;->a:Ljava/lang/Object;

    .line 597
    .line 598
    check-cast p0, Laxx;

    .line 599
    .line 600
    iget-boolean v0, p0, Laxx;->l:Z

    .line 601
    .line 602
    if-eqz v0, :cond_16

    .line 603
    .line 604
    iput-boolean v4, p0, Laxx;->l:Z

    .line 605
    .line 606
    iget-object p0, p0, Laxx;->p:Lacjv;

    .line 607
    .line 608
    invoke-static {}, Laus;->h()V

    .line 609
    .line 610
    .line 611
    iget-object p0, p0, Lacjv;->a:Ljava/lang/Object;

    .line 612
    .line 613
    move-object v0, p0

    .line 614
    check-cast v0, Lans;

    .line 615
    .line 616
    invoke-virtual {v0}, Lans;->C()Laqf;

    .line 617
    .line 618
    .line 619
    move-result-object v2

    .line 620
    if-eqz v2, :cond_16

    .line 621
    .line 622
    const-string v2, "StreamSharing"

    .line 623
    .line 624
    invoke-static {v2, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 625
    .line 626
    .line 627
    invoke-virtual {v0}, Lans;->F()Ljava/lang/String;

    .line 628
    .line 629
    .line 630
    move-result-object v2

    .line 631
    invoke-virtual {v0}, Lans;->H()Ljava/lang/String;

    .line 632
    .line 633
    .line 634
    move-result-object v3

    .line 635
    iget-object v4, v0, Lans;->j:Latk;

    .line 636
    .line 637
    iget-object v1, v0, Lans;->k:Lasz;

    .line 638
    .line 639
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 640
    .line 641
    .line 642
    move-result-object v1

    .line 643
    move-object v5, v1

    .line 644
    check-cast v5, Lasz;

    .line 645
    .line 646
    iget-object v6, v0, Lans;->l:Lasz;

    .line 647
    .line 648
    move-object v1, p0

    .line 649
    check-cast v1, Laxs;

    .line 650
    .line 651
    invoke-virtual/range {v1 .. v6}, Laxs;->m(Ljava/lang/String;Ljava/lang/String;Latk;Lasz;Lasz;)V

    .line 652
    .line 653
    .line 654
    invoke-virtual {v0}, Lans;->K()V

    .line 655
    .line 656
    .line 657
    iget-object p0, v1, Laxs;->a:Laxx;

    .line 658
    .line 659
    invoke-virtual {p0}, Laxx;->f()V

    .line 660
    .line 661
    .line 662
    return-void

    .line 663
    :pswitch_b
    iget-object p0, p0, Lawn;->a:Ljava/lang/Object;

    .line 664
    .line 665
    check-cast p0, Laxc;

    .line 666
    .line 667
    iget-object p0, p0, Laxc;->d:Laxb;

    .line 668
    .line 669
    if-eqz p0, :cond_16

    .line 670
    .line 671
    invoke-virtual {p0}, Laxb;->values()Ljava/util/Collection;

    .line 672
    .line 673
    .line 674
    move-result-object p0

    .line 675
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 676
    .line 677
    .line 678
    move-result-object p0

    .line 679
    :goto_6
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 680
    .line 681
    .line 682
    move-result v0

    .line 683
    if-eqz v0, :cond_16

    .line 684
    .line 685
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 686
    .line 687
    .line 688
    move-result-object v0

    .line 689
    check-cast v0, Lawp;

    .line 690
    .line 691
    invoke-virtual {v0}, Lawp;->f()V

    .line 692
    .line 693
    .line 694
    goto :goto_6

    .line 695
    :pswitch_c
    iget-object p0, p0, Lawn;->a:Ljava/lang/Object;

    .line 696
    .line 697
    check-cast p0, Lawq;

    .line 698
    .line 699
    invoke-virtual {p0}, Lawq;->close()V

    .line 700
    .line 701
    .line 702
    goto :goto_8

    .line 703
    :pswitch_d
    iget-object p0, p0, Lawn;->a:Ljava/lang/Object;

    .line 704
    .line 705
    check-cast p0, Lanq;

    .line 706
    .line 707
    invoke-virtual {p0}, Lanq;->e()Z

    .line 708
    .line 709
    .line 710
    goto :goto_8

    .line 711
    :pswitch_e
    iget-object p0, p0, Lawn;->a:Ljava/lang/Object;

    .line 712
    .line 713
    check-cast p0, Lawz;

    .line 714
    .line 715
    iput-boolean v2, p0, Lawz;->f:Z

    .line 716
    .line 717
    invoke-virtual {p0}, Lawz;->a()V

    .line 718
    .line 719
    .line 720
    goto :goto_8

    .line 721
    :pswitch_f
    iget-object p0, p0, Lawn;->a:Ljava/lang/Object;

    .line 722
    .line 723
    check-cast p0, Lawt;

    .line 724
    .line 725
    iget-object p0, p0, Lawt;->d:Laxb;

    .line 726
    .line 727
    if-eqz p0, :cond_16

    .line 728
    .line 729
    invoke-virtual {p0}, Laxb;->values()Ljava/util/Collection;

    .line 730
    .line 731
    .line 732
    move-result-object p0

    .line 733
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 734
    .line 735
    .line 736
    move-result-object p0

    .line 737
    :goto_7
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 738
    .line 739
    .line 740
    move-result v0

    .line 741
    if-eqz v0, :cond_16

    .line 742
    .line 743
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 744
    .line 745
    .line 746
    move-result-object v0

    .line 747
    check-cast v0, Lawp;

    .line 748
    .line 749
    invoke-virtual {v0}, Lawp;->f()V

    .line 750
    .line 751
    .line 752
    goto :goto_7

    .line 753
    :pswitch_10
    iget-object p0, p0, Lawn;->a:Ljava/lang/Object;

    .line 754
    .line 755
    check-cast p0, Lard;

    .line 756
    .line 757
    invoke-virtual {p0}, Lard;->e()V

    .line 758
    .line 759
    .line 760
    goto :goto_8

    .line 761
    :pswitch_11
    iget-object p0, p0, Lawn;->a:Ljava/lang/Object;

    .line 762
    .line 763
    check-cast p0, Lawo;

    .line 764
    .line 765
    iget-object v0, p0, Lawo;->q:Lawq;

    .line 766
    .line 767
    if-eqz v0, :cond_14

    .line 768
    .line 769
    invoke-virtual {v0}, Lawq;->b()V

    .line 770
    .line 771
    .line 772
    :cond_14
    iget-object v0, p0, Lawo;->p:Lard;

    .line 773
    .line 774
    if-nez v0, :cond_15

    .line 775
    .line 776
    iget-object v0, p0, Lawo;->o:Lbdi;

    .line 777
    .line 778
    invoke-virtual {v0}, Lbdi;->c()Z

    .line 779
    .line 780
    .line 781
    :cond_15
    iput-object v3, p0, Lawo;->p:Lard;

    .line 782
    .line 783
    goto :goto_8

    .line 784
    :pswitch_12
    iget-object p0, p0, Lawn;->a:Ljava/lang/Object;

    .line 785
    .line 786
    check-cast p0, Lard;

    .line 787
    .line 788
    invoke-virtual {p0}, Lard;->e()V

    .line 789
    .line 790
    .line 791
    goto :goto_8

    .line 792
    :pswitch_13
    iget-object p0, p0, Lawn;->a:Ljava/lang/Object;

    .line 793
    .line 794
    check-cast p0, Lawp;

    .line 795
    .line 796
    iget-boolean v0, p0, Lawp;->k:Z

    .line 797
    .line 798
    if-nez v0, :cond_16

    .line 799
    .line 800
    invoke-virtual {p0}, Lawp;->h()V

    .line 801
    .line 802
    .line 803
    :cond_16
    :goto_8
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
.end method
