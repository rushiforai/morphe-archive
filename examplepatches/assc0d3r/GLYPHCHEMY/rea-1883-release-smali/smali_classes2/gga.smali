.class public final synthetic Lgga;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxh;


# instance fields
.field public final synthetic a:Lgge;

.field public final synthetic b:Z

.field public final synthetic c:Landroid/content/Context;

.field public final synthetic d:Z

.field public final synthetic e:Z

.field public final synthetic f:Lrbl;

.field public final synthetic g:Landroid/content/Context;


# direct methods
.method public synthetic constructor <init>(Lgge;ZLandroid/content/Context;ZZLrbl;Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgga;->a:Lgge;

    .line 5
    .line 6
    iput-boolean p2, p0, Lgga;->b:Z

    .line 7
    .line 8
    iput-object p3, p0, Lgga;->c:Landroid/content/Context;

    .line 9
    .line 10
    iput-boolean p4, p0, Lgga;->d:Z

    .line 11
    .line 12
    iput-boolean p5, p0, Lgga;->e:Z

    .line 13
    .line 14
    iput-object p6, p0, Lgga;->f:Lrbl;

    .line 15
    .line 16
    iput-object p7, p0, Lgga;->g:Landroid/content/Context;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lgga;->a:Lgge;

    .line 4
    .line 5
    iget-boolean v2, v0, Lgga;->d:Z

    .line 6
    .line 7
    iget-object v3, v0, Lgga;->f:Lrbl;

    .line 8
    .line 9
    iget-object v4, v0, Lgga;->g:Landroid/content/Context;

    .line 10
    .line 11
    const/4 v8, 0x1

    .line 12
    :try_start_0
    const-string v10, "DI.onSuggestionsShown"

    .line 13
    .line 14
    new-instance v11, Lrxm;

    .line 15
    .line 16
    invoke-direct {v11, v10}, Lrxm;-><init>(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_9

    .line 17
    .line 18
    .line 19
    iget-boolean v10, v0, Lgga;->b:Z

    .line 20
    .line 21
    if-eqz v10, :cond_6

    .line 22
    .line 23
    :try_start_1
    iget-object v10, v1, Lgge;->e:Lgfu;

    .line 24
    .line 25
    if-eqz v10, :cond_6

    .line 26
    .line 27
    iget-boolean v12, v10, Lgfu;->h:Z

    .line 28
    .line 29
    if-nez v12, :cond_6

    .line 30
    .line 31
    iget-object v12, v10, Lgfu;->c:Lwyx;

    .line 32
    .line 33
    invoke-virtual {v12}, Lwyx;->isEmpty()Z

    .line 34
    .line 35
    .line 36
    move-result v13

    .line 37
    if-eqz v13, :cond_0

    .line 38
    .line 39
    move/from16 v22, v2

    .line 40
    .line 41
    move-object v9, v3

    .line 42
    move-object/from16 v20, v4

    .line 43
    .line 44
    move/from16 v19, v8

    .line 45
    .line 46
    const/16 v16, 0x2

    .line 47
    .line 48
    const/16 v17, 0x0

    .line 49
    .line 50
    goto/16 :goto_3

    .line 51
    .line 52
    :cond_0
    iput-boolean v8, v10, Lgfu;->h:Z

    .line 53
    .line 54
    sget-object v13, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 55
    .line 56
    new-instance v14, Lwys;

    .line 57
    .line 58
    const/4 v15, 0x4

    .line 59
    invoke-direct {v14, v15}, Lwym;-><init>(I)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_6

    .line 60
    .line 61
    .line 62
    const/16 v16, 0x2

    .line 63
    .line 64
    :try_start_2
    new-instance v5, Lwys;

    .line 65
    .line 66
    invoke-direct {v5, v15}, Lwym;-><init>(I)V

    .line 67
    .line 68
    .line 69
    invoke-interface {v12}, Ljava/util/List;->size()I

    .line 70
    .line 71
    .line 72
    move-result v15
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_5

    .line 73
    const/4 v7, 0x0

    .line 74
    const/16 v17, 0x0

    .line 75
    .line 76
    :goto_0
    if-ge v7, v15, :cond_4

    .line 77
    .line 78
    :try_start_3
    invoke-interface {v12, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object v18
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 82
    move/from16 v19, v8

    .line 83
    .line 84
    :try_start_4
    move-object/from16 v8, v18

    .line 85
    .line 86
    check-cast v8, Landroid/view/View;

    .line 87
    .line 88
    const/high16 v9, 0x3f000000    # 0.5f

    .line 89
    .line 90
    invoke-virtual {v8, v9}, Landroid/view/View;->setScaleX(F)V

    .line 91
    .line 92
    .line 93
    const v9, 0x3dcccccd    # 0.1f

    .line 94
    .line 95
    .line 96
    invoke-virtual {v8, v9}, Landroid/view/View;->setScaleY(F)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v8}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;

    .line 100
    .line 101
    .line 102
    move-result-object v9

    .line 103
    sget-object v20, Lgfu;->a:Lj$/time/Duration;

    .line 104
    .line 105
    move/from16 v21, v7

    .line 106
    .line 107
    invoke-virtual/range {v20 .. v20}, Lj$/time/Duration;->toMillis()J

    .line 108
    .line 109
    .line 110
    move-result-wide v6

    .line 111
    invoke-virtual {v9, v6, v7}, Landroid/view/ViewPropertyAnimator;->setDuration(J)Landroid/view/ViewPropertyAnimator;

    .line 112
    .line 113
    .line 114
    move-result-object v6

    .line 115
    new-instance v7, Landroid/view/animation/DecelerateInterpolator;

    .line 116
    .line 117
    invoke-direct {v7}, Landroid/view/animation/DecelerateInterpolator;-><init>()V

    .line 118
    .line 119
    .line 120
    invoke-virtual {v6, v7}, Landroid/view/ViewPropertyAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)Landroid/view/ViewPropertyAnimator;

    .line 121
    .line 122
    .line 123
    move-result-object v6

    .line 124
    const/high16 v7, 0x3f800000    # 1.0f

    .line 125
    .line 126
    invoke-virtual {v6, v7}, Landroid/view/ViewPropertyAnimator;->scaleX(F)Landroid/view/ViewPropertyAnimator;

    .line 127
    .line 128
    .line 129
    move-result-object v6

    .line 130
    invoke-virtual {v6, v7}, Landroid/view/ViewPropertyAnimator;->scaleY(F)Landroid/view/ViewPropertyAnimator;

    .line 131
    .line 132
    .line 133
    move-result-object v6
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 134
    move v7, v2

    .line 135
    move-object v9, v3

    .line 136
    :try_start_5
    invoke-virtual {v13}, Lj$/time/Duration;->toMillis()J

    .line 137
    .line 138
    .line 139
    move-result-wide v2

    .line 140
    invoke-virtual {v6, v2, v3}, Landroid/view/ViewPropertyAnimator;->setStartDelay(J)Landroid/view/ViewPropertyAnimator;

    .line 141
    .line 142
    .line 143
    move-result-object v2

    .line 144
    new-instance v3, Lgft;

    .line 145
    .line 146
    invoke-direct {v3, v8}, Lgft;-><init>(Landroid/view/View;)V

    .line 147
    .line 148
    .line 149
    invoke-virtual {v2, v3}, Landroid/view/ViewPropertyAnimator;->setListener(Landroid/animation/Animator$AnimatorListener;)Landroid/view/ViewPropertyAnimator;

    .line 150
    .line 151
    .line 152
    move-result-object v2

    .line 153
    invoke-virtual {v14, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 154
    .line 155
    .line 156
    const-class v2, Landroid/view/SurfaceView;

    .line 157
    .line 158
    invoke-static {v8, v2}, Ltrw;->q(Landroid/view/View;Ljava/lang/Class;)Ljava/lang/Object;

    .line 159
    .line 160
    .line 161
    move-result-object v2

    .line 162
    check-cast v2, Landroid/view/SurfaceView;

    .line 163
    .line 164
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 165
    .line 166
    iget-object v6, v0, Lgga;->c:Landroid/content/Context;

    .line 167
    .line 168
    move-object/from16 v20, v4

    .line 169
    .line 170
    const/16 v4, 0x21

    .line 171
    .line 172
    if-lt v3, v4, :cond_1

    .line 173
    .line 174
    const v3, 0x7f0b2a20

    .line 175
    .line 176
    .line 177
    :try_start_6
    invoke-virtual {v8, v3}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    .line 178
    .line 179
    .line 180
    move-result-object v3

    .line 181
    sget-object v4, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 182
    .line 183
    if-ne v3, v4, :cond_1

    .line 184
    .line 185
    if-eqz v2, :cond_1

    .line 186
    .line 187
    sget-object v3, Lggs;->a:Lomh;

    .line 188
    .line 189
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    move-result-object v3

    .line 193
    check-cast v3, Ljava/lang/Boolean;

    .line 194
    .line 195
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 196
    .line 197
    .line 198
    move-result v3

    .line 199
    if-eqz v3, :cond_1

    .line 200
    .line 201
    new-instance v3, Lrnu;

    .line 202
    .line 203
    new-instance v4, Lggs;

    .line 204
    .line 205
    iget-object v8, v10, Lgfu;->d:Landroid/content/res/ColorStateList;
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 206
    .line 207
    move/from16 v22, v7

    .line 208
    .line 209
    :try_start_7
    iget-object v7, v10, Lgfu;->e:Landroid/graphics/Rect;

    .line 210
    .line 211
    invoke-direct {v4, v6, v8, v7, v13}, Lggs;-><init>(Landroid/content/Context;Landroid/content/res/ColorStateList;Landroid/graphics/Rect;Lj$/time/Duration;)V

    .line 212
    .line 213
    .line 214
    invoke-direct {v3, v2, v4}, Lrnu;-><init>(Landroid/view/SurfaceView;Lrnt;)V

    .line 215
    .line 216
    .line 217
    goto :goto_1

    .line 218
    :catchall_0
    move-exception v0

    .line 219
    goto :goto_2

    .line 220
    :cond_1
    move/from16 v22, v7

    .line 221
    .line 222
    iget-object v3, v10, Lgfu;->f:Lrbl;

    .line 223
    .line 224
    invoke-static {v3}, Lrbk;->c(Lrbl;)Z

    .line 225
    .line 226
    .line 227
    move-result v3

    .line 228
    if-eqz v3, :cond_2

    .line 229
    .line 230
    if-eqz v2, :cond_2

    .line 231
    .line 232
    new-instance v3, Lrnu;

    .line 233
    .line 234
    new-instance v4, Lggp;

    .line 235
    .line 236
    iget-object v7, v10, Lgfu;->d:Landroid/content/res/ColorStateList;

    .line 237
    .line 238
    iget-object v8, v10, Lgfu;->e:Landroid/graphics/Rect;

    .line 239
    .line 240
    invoke-direct {v4, v6, v7, v8, v13}, Lggp;-><init>(Landroid/content/Context;Landroid/content/res/ColorStateList;Landroid/graphics/Rect;Lj$/time/Duration;)V

    .line 241
    .line 242
    .line 243
    invoke-direct {v3, v2, v4}, Lrnu;-><init>(Landroid/view/SurfaceView;Lrnt;)V

    .line 244
    .line 245
    .line 246
    goto :goto_1

    .line 247
    :cond_2
    const/4 v3, 0x0

    .line 248
    :goto_1
    if-eqz v3, :cond_3

    .line 249
    .line 250
    invoke-virtual {v5, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 251
    .line 252
    .line 253
    :cond_3
    sget-object v2, Lgfu;->b:Lj$/time/Duration;

    .line 254
    .line 255
    invoke-virtual {v13, v2}, Lj$/time/Duration;->plus(Lj$/time/Duration;)Lj$/time/Duration;

    .line 256
    .line 257
    .line 258
    move-result-object v13

    .line 259
    add-int/lit8 v7, v21, 0x1

    .line 260
    .line 261
    move-object v3, v9

    .line 262
    move/from16 v8, v19

    .line 263
    .line 264
    move-object/from16 v4, v20

    .line 265
    .line 266
    move/from16 v2, v22

    .line 267
    .line 268
    goto/16 :goto_0

    .line 269
    .line 270
    :catchall_1
    move-exception v0

    .line 271
    move-object/from16 v20, v4

    .line 272
    .line 273
    :goto_2
    move/from16 v22, v7

    .line 274
    .line 275
    goto/16 :goto_5

    .line 276
    .line 277
    :catchall_2
    move-exception v0

    .line 278
    move/from16 v22, v2

    .line 279
    .line 280
    move-object v9, v3

    .line 281
    move-object/from16 v20, v4

    .line 282
    .line 283
    goto/16 :goto_5

    .line 284
    .line 285
    :catchall_3
    move-exception v0

    .line 286
    move/from16 v22, v2

    .line 287
    .line 288
    move-object v9, v3

    .line 289
    move-object/from16 v20, v4

    .line 290
    .line 291
    move/from16 v19, v8

    .line 292
    .line 293
    goto/16 :goto_5

    .line 294
    .line 295
    :cond_4
    move/from16 v22, v2

    .line 296
    .line 297
    move-object v9, v3

    .line 298
    move-object/from16 v20, v4

    .line 299
    .line 300
    move/from16 v19, v8

    .line 301
    .line 302
    invoke-virtual {v14}, Lwys;->g()Lwyx;

    .line 303
    .line 304
    .line 305
    move-result-object v2

    .line 306
    iput-object v2, v10, Lgfu;->i:Lwyx;

    .line 307
    .line 308
    invoke-virtual {v5}, Lwys;->g()Lwyx;

    .line 309
    .line 310
    .line 311
    move-result-object v2

    .line 312
    iput-object v2, v10, Lgfu;->j:Lwyx;

    .line 313
    .line 314
    iget-object v2, v10, Lgfu;->i:Lwyx;

    .line 315
    .line 316
    invoke-static {v2}, Lwcs;->az(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 317
    .line 318
    .line 319
    move-result-object v2

    .line 320
    check-cast v2, Landroid/view/ViewPropertyAnimator;

    .line 321
    .line 322
    new-instance v3, Lgfs;

    .line 323
    .line 324
    invoke-direct {v3, v10}, Lgfs;-><init>(Lgfu;)V

    .line 325
    .line 326
    .line 327
    invoke-virtual {v2, v3}, Landroid/view/ViewPropertyAnimator;->setListener(Landroid/animation/Animator$AnimatorListener;)Landroid/view/ViewPropertyAnimator;

    .line 328
    .line 329
    .line 330
    iget-object v2, v10, Lgfu;->i:Lwyx;

    .line 331
    .line 332
    new-instance v3, Lffk;

    .line 333
    .line 334
    const/16 v4, 0x9

    .line 335
    .line 336
    invoke-direct {v3, v4}, Lffk;-><init>(I)V

    .line 337
    .line 338
    .line 339
    invoke-static {v2, v3}, Lj$/lang/Iterable$-EL;->forEach(Ljava/lang/Iterable;Ljava/util/function/Consumer;)V

    .line 340
    .line 341
    .line 342
    iget-object v2, v10, Lgfu;->j:Lwyx;

    .line 343
    .line 344
    new-instance v3, Lffk;

    .line 345
    .line 346
    const/16 v4, 0xa

    .line 347
    .line 348
    invoke-direct {v3, v4}, Lffk;-><init>(I)V

    .line 349
    .line 350
    .line 351
    invoke-static {v2, v3}, Lj$/lang/Iterable$-EL;->forEach(Ljava/lang/Iterable;Ljava/util/function/Consumer;)V

    .line 352
    .line 353
    .line 354
    :goto_3
    if-eqz v22, :cond_5

    .line 355
    .line 356
    iget-object v0, v1, Lgge;->e:Lgfu;

    .line 357
    .line 358
    new-instance v2, Lfss;

    .line 359
    .line 360
    const/16 v3, 0x10

    .line 361
    .line 362
    invoke-direct {v2, v1, v3}, Lfss;-><init>(Ljava/lang/Object;I)V

    .line 363
    .line 364
    .line 365
    iput-object v2, v0, Lgfu;->g:Ljava/lang/Runnable;
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_4

    .line 366
    .line 367
    goto :goto_7

    .line 368
    :cond_5
    iget-boolean v0, v0, Lgga;->e:Z

    .line 369
    .line 370
    if-eqz v0, :cond_7

    .line 371
    .line 372
    :try_start_8
    iget-object v0, v1, Lgge;->e:Lgfu;

    .line 373
    .line 374
    new-instance v2, Lfss;

    .line 375
    .line 376
    const/16 v3, 0x11

    .line 377
    .line 378
    invoke-direct {v2, v1, v3}, Lfss;-><init>(Ljava/lang/Object;I)V

    .line 379
    .line 380
    .line 381
    iput-object v2, v0, Lgfu;->g:Ljava/lang/Runnable;
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 382
    .line 383
    goto :goto_7

    .line 384
    :catchall_4
    move-exception v0

    .line 385
    goto :goto_5

    .line 386
    :catchall_5
    move-exception v0

    .line 387
    move/from16 v22, v2

    .line 388
    .line 389
    move-object v9, v3

    .line 390
    move-object/from16 v20, v4

    .line 391
    .line 392
    move/from16 v19, v8

    .line 393
    .line 394
    goto :goto_4

    .line 395
    :catchall_6
    move-exception v0

    .line 396
    move/from16 v22, v2

    .line 397
    .line 398
    move-object v9, v3

    .line 399
    move-object/from16 v20, v4

    .line 400
    .line 401
    move/from16 v19, v8

    .line 402
    .line 403
    const/16 v16, 0x2

    .line 404
    .line 405
    :goto_4
    const/16 v17, 0x0

    .line 406
    .line 407
    :goto_5
    move-object v2, v0

    .line 408
    :try_start_9
    invoke-virtual {v11}, Lrxm;->close()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_7

    .line 409
    .line 410
    .line 411
    goto :goto_6

    .line 412
    :catchall_7
    move-exception v0

    .line 413
    :try_start_a
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 414
    .line 415
    .line 416
    :goto_6
    throw v2

    .line 417
    :cond_6
    move/from16 v22, v2

    .line 418
    .line 419
    move-object v9, v3

    .line 420
    move-object/from16 v20, v4

    .line 421
    .line 422
    move/from16 v19, v8

    .line 423
    .line 424
    const/16 v16, 0x2

    .line 425
    .line 426
    const/16 v17, 0x0

    .line 427
    .line 428
    :cond_7
    :goto_7
    invoke-virtual {v11}, Lrxm;->close()V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_8

    .line 429
    .line 430
    .line 431
    iget-object v0, v1, Lgge;->b:Lqhw;

    .line 432
    .line 433
    sget-object v1, Lggk;->b:Lggk;

    .line 434
    .line 435
    if-eqz v22, :cond_8

    .line 436
    .line 437
    invoke-static/range {v20 .. v20}, Lgge;->t(Landroid/content/Context;)Ljava/lang/String;

    .line 438
    .line 439
    .line 440
    move-result-object v2

    .line 441
    move-object/from16 v18, v2

    .line 442
    .line 443
    goto :goto_8

    .line 444
    :cond_8
    const/16 v18, 0x0

    .line 445
    .line 446
    :goto_8
    invoke-static {}, Lgge;->u()Ljava/lang/String;

    .line 447
    .line 448
    .line 449
    move-result-object v2

    .line 450
    const/4 v3, 0x3

    .line 451
    new-array v3, v3, [Ljava/lang/Object;

    .line 452
    .line 453
    aput-object v9, v3, v17

    .line 454
    .line 455
    aput-object v18, v3, v19

    .line 456
    .line 457
    aput-object v2, v3, v16

    .line 458
    .line 459
    invoke-interface {v0, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 460
    .line 461
    .line 462
    sget-object v0, Lactx;->a:Lactx;

    .line 463
    .line 464
    return-object v0

    .line 465
    :catchall_8
    move-exception v0

    .line 466
    goto :goto_9

    .line 467
    :catchall_9
    move-exception v0

    .line 468
    move/from16 v22, v2

    .line 469
    .line 470
    move-object v9, v3

    .line 471
    move-object/from16 v20, v4

    .line 472
    .line 473
    move/from16 v19, v8

    .line 474
    .line 475
    const/16 v16, 0x2

    .line 476
    .line 477
    const/16 v17, 0x0

    .line 478
    .line 479
    :goto_9
    iget-object v1, v1, Lgge;->b:Lqhw;

    .line 480
    .line 481
    sget-object v2, Lggk;->b:Lggk;

    .line 482
    .line 483
    if-eqz v22, :cond_9

    .line 484
    .line 485
    invoke-static/range {v20 .. v20}, Lgge;->t(Landroid/content/Context;)Ljava/lang/String;

    .line 486
    .line 487
    .line 488
    move-result-object v3

    .line 489
    move-object/from16 v18, v3

    .line 490
    .line 491
    goto :goto_a

    .line 492
    :cond_9
    const/16 v18, 0x0

    .line 493
    .line 494
    :goto_a
    invoke-static {}, Lgge;->u()Ljava/lang/String;

    .line 495
    .line 496
    .line 497
    move-result-object v3

    .line 498
    const/4 v4, 0x3

    .line 499
    new-array v4, v4, [Ljava/lang/Object;

    .line 500
    .line 501
    aput-object v9, v4, v17

    .line 502
    .line 503
    aput-object v18, v4, v19

    .line 504
    .line 505
    aput-object v3, v4, v16

    .line 506
    .line 507
    invoke-interface {v1, v2, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 508
    .line 509
    .line 510
    throw v0
.end method
