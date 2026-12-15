.class public final synthetic Lmsx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Function;


# instance fields
.field public final synthetic a:Lmtg;

.field public final synthetic b:Landroid/view/View;

.field public final synthetic c:I

.field public final synthetic d:Landroid/graphics/Rect;


# direct methods
.method public synthetic constructor <init>(Lmtg;Landroid/view/View;ILandroid/graphics/Rect;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmsx;->a:Lmtg;

    .line 5
    .line 6
    iput-object p2, p0, Lmsx;->b:Landroid/view/View;

    .line 7
    .line 8
    iput p3, p0, Lmsx;->c:I

    .line 9
    .line 10
    iput-object p4, p0, Lmsx;->d:Landroid/graphics/Rect;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final synthetic andThen(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lmsx;->a:Lmtg;

    .line 4
    .line 5
    iget-object v6, v1, Lmtg;->a:Landroid/view/ViewGroup;

    .line 6
    .line 7
    move-object/from16 v7, p1

    .line 8
    .line 9
    check-cast v7, Ljava/util/Set;

    .line 10
    .line 11
    invoke-virtual {v1, v6, v7}, Lmtg;->p(Landroid/view/View;Ljava/util/Set;)V

    .line 12
    .line 13
    .line 14
    iget-object v8, v0, Lmsx;->b:Landroid/view/View;

    .line 15
    .line 16
    invoke-virtual {v1, v8}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    const/4 v9, 0x0

    .line 21
    if-eqz v2, :cond_0

    .line 22
    .line 23
    invoke-virtual {v8}, Landroid/view/View;->isFocusable()Z

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    if-eqz v2, :cond_0

    .line 28
    .line 29
    invoke-virtual {v1, v8, v9}, Lmtg;->u(Landroid/view/View;Z)V

    .line 30
    .line 31
    .line 32
    :cond_0
    iget-object v10, v0, Lmsx;->d:Landroid/graphics/Rect;

    .line 33
    .line 34
    iget v3, v0, Lmsx;->c:I

    .line 35
    .line 36
    const-class v0, Lcom/google/android/libraries/inputmethod/keyboard/widget/PageableCandidatesHolderView;

    .line 37
    .line 38
    invoke-static {v8, v0}, Ltrw;->p(Landroid/view/View;Ljava/lang/Class;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    check-cast v0, Lcom/google/android/libraries/inputmethod/keyboard/widget/PageableCandidatesHolderView;

    .line 43
    .line 44
    const/16 v11, 0x21

    .line 45
    .line 46
    if-eqz v0, :cond_4

    .line 47
    .line 48
    iget-object v2, v1, Lmtg;->b:Landroid/view/FocusFinder;

    .line 49
    .line 50
    iget-object v4, v1, Lmtg;->h:Landroid/view/View;

    .line 51
    .line 52
    invoke-virtual {v2, v0, v4, v3}, Landroid/view/FocusFinder;->findNextFocus(Landroid/view/ViewGroup;Landroid/view/View;I)Landroid/view/View;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    if-eqz v2, :cond_1

    .line 57
    .line 58
    move-object v12, v2

    .line 59
    goto :goto_0

    .line 60
    :cond_1
    const/16 v2, 0x82

    .line 61
    .line 62
    if-ne v3, v2, :cond_2

    .line 63
    .line 64
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/keyboard/widget/PageableCandidatesHolderView;->F()Z

    .line 65
    .line 66
    .line 67
    move-result v2

    .line 68
    if-nez v2, :cond_3

    .line 69
    .line 70
    iget-boolean v2, v0, Lcom/google/android/libraries/inputmethod/keyboard/widget/PageableCandidatesHolderView;->k:Z

    .line 71
    .line 72
    if-eqz v2, :cond_3

    .line 73
    .line 74
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/keyboard/widget/PageableCandidatesHolderView;->G()V

    .line 75
    .line 76
    .line 77
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/keyboard/widget/PageableCandidatesHolderView;->A()Landroid/view/View;

    .line 78
    .line 79
    .line 80
    move-result-object v12

    .line 81
    goto :goto_0

    .line 82
    :cond_2
    if-ne v3, v11, :cond_3

    .line 83
    .line 84
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/keyboard/widget/PageableCandidatesHolderView;->E()Z

    .line 85
    .line 86
    .line 87
    move-result v2

    .line 88
    if-nez v2, :cond_3

    .line 89
    .line 90
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/keyboard/widget/PageableCandidatesHolderView;->H()V

    .line 91
    .line 92
    .line 93
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/keyboard/widget/PageableCandidatesHolderView;->A()Landroid/view/View;

    .line 94
    .line 95
    .line 96
    move-result-object v12

    .line 97
    :goto_0
    move-object v5, v10

    .line 98
    goto/16 :goto_14

    .line 99
    .line 100
    :cond_3
    move-object v5, v10

    .line 101
    const/4 v12, 0x0

    .line 102
    goto/16 :goto_14

    .line 103
    .line 104
    :cond_4
    new-instance v0, Lkam;

    .line 105
    .line 106
    const/16 v13, 0x8

    .line 107
    .line 108
    invoke-direct {v0, v13}, Lkam;-><init>(I)V

    .line 109
    .line 110
    .line 111
    invoke-static {v8, v0}, Ltrw;->n(Landroid/view/View;Ljava/util/function/Predicate;)Landroid/view/ViewGroup;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    move-object v14, v0

    .line 116
    const/4 v0, 0x0

    .line 117
    :goto_1
    if-nez v0, :cond_28

    .line 118
    .line 119
    if-eqz v14, :cond_28

    .line 120
    .line 121
    if-eq v14, v6, :cond_5

    .line 122
    .line 123
    invoke-static {v6, v14}, Ltrw;->K(Landroid/view/View;Landroid/view/View;)Z

    .line 124
    .line 125
    .line 126
    move-result v2

    .line 127
    if-eqz v2, :cond_28

    .line 128
    .line 129
    :cond_5
    invoke-static {v14, v8}, Ltrw;->K(Landroid/view/View;Landroid/view/View;)Z

    .line 130
    .line 131
    .line 132
    move-result v2

    .line 133
    if-eqz v2, :cond_28

    .line 134
    .line 135
    instance-of v0, v14, Lcql;

    .line 136
    .line 137
    const/16 v15, 0x42

    .line 138
    .line 139
    const/16 v2, 0x11

    .line 140
    .line 141
    const/4 v4, 0x1

    .line 142
    if-eqz v0, :cond_1b

    .line 143
    .line 144
    move-object v0, v14

    .line 145
    check-cast v0, Lcql;

    .line 146
    .line 147
    move v5, v2

    .line 148
    iget-object v2, v1, Lmtg;->h:Landroid/view/View;

    .line 149
    .line 150
    if-eqz v2, :cond_19

    .line 151
    .line 152
    move/from16 v16, v4

    .line 153
    .line 154
    const/4 v4, 0x0

    .line 155
    move/from16 v17, v5

    .line 156
    .line 157
    const/4 v5, 0x0

    .line 158
    move-object v11, v1

    .line 159
    move-object v1, v0

    .line 160
    move-object v0, v11

    .line 161
    move/from16 v12, v16

    .line 162
    .line 163
    move/from16 v11, v17

    .line 164
    .line 165
    invoke-virtual/range {v0 .. v5}, Lmtg;->b(Landroid/view/ViewGroup;Landroid/view/View;IZLandroid/graphics/Rect;)Landroid/view/View;

    .line 166
    .line 167
    .line 168
    move-result-object v4

    .line 169
    if-nez v4, :cond_1a

    .line 170
    .line 171
    if-eq v3, v11, :cond_6

    .line 172
    .line 173
    if-eq v3, v15, :cond_7

    .line 174
    .line 175
    goto/16 :goto_a

    .line 176
    .line 177
    :cond_6
    if-eq v3, v15, :cond_7

    .line 178
    .line 179
    move v4, v9

    .line 180
    goto :goto_2

    .line 181
    :cond_7
    move v4, v12

    .line 182
    :goto_2
    invoke-virtual {v0}, Lmtg;->B()Z

    .line 183
    .line 184
    .line 185
    move-result v5

    .line 186
    if-eq v4, v5, :cond_8

    .line 187
    .line 188
    move v4, v12

    .line 189
    goto :goto_3

    .line 190
    :cond_8
    move v4, v9

    .line 191
    :goto_3
    invoke-virtual {v1}, Lcql;->a()I

    .line 192
    .line 193
    .line 194
    move-result v5

    .line 195
    iget-object v11, v1, Lcql;->b:Lcqb;

    .line 196
    .line 197
    if-eqz v11, :cond_9

    .line 198
    .line 199
    invoke-virtual {v11}, Lcqb;->i()I

    .line 200
    .line 201
    .line 202
    move-result v11

    .line 203
    goto :goto_4

    .line 204
    :cond_9
    move v11, v9

    .line 205
    :goto_4
    if-eqz v4, :cond_a

    .line 206
    .line 207
    add-int/lit8 v5, v5, 0x1

    .line 208
    .line 209
    goto :goto_5

    .line 210
    :cond_a
    add-int/lit8 v5, v5, -0x1

    .line 211
    .line 212
    :goto_5
    if-ltz v5, :cond_18

    .line 213
    .line 214
    if-ge v5, v11, :cond_18

    .line 215
    .line 216
    invoke-virtual {v1, v5, v9}, Lcql;->m(IZ)V

    .line 217
    .line 218
    .line 219
    move v5, v9

    .line 220
    :goto_6
    invoke-virtual {v1}, Lcql;->getChildCount()I

    .line 221
    .line 222
    .line 223
    move-result v11

    .line 224
    if-ge v5, v11, :cond_c

    .line 225
    .line 226
    invoke-virtual {v1, v5}, Lcql;->getChildAt(I)Landroid/view/View;

    .line 227
    .line 228
    .line 229
    move-result-object v11

    .line 230
    invoke-virtual {v11}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 231
    .line 232
    .line 233
    move-result-object v15

    .line 234
    instance-of v9, v15, Lcqf;

    .line 235
    .line 236
    if-eqz v9, :cond_b

    .line 237
    .line 238
    check-cast v15, Lcqf;

    .line 239
    .line 240
    iget-boolean v9, v15, Lcqf;->a:Z

    .line 241
    .line 242
    if-nez v9, :cond_b

    .line 243
    .line 244
    invoke-virtual {v11}, Landroid/view/View;->getLeft()I

    .line 245
    .line 246
    .line 247
    move-result v9

    .line 248
    invoke-virtual {v1}, Lcql;->getScrollX()I

    .line 249
    .line 250
    .line 251
    move-result v15

    .line 252
    invoke-virtual {v1}, Lcql;->getPaddingLeft()I

    .line 253
    .line 254
    .line 255
    move-result v17

    .line 256
    add-int v15, v15, v17

    .line 257
    .line 258
    if-eq v9, v15, :cond_d

    .line 259
    .line 260
    :cond_b
    add-int/lit8 v5, v5, 0x1

    .line 261
    .line 262
    goto :goto_6

    .line 263
    :cond_c
    const/4 v11, 0x0

    .line 264
    :cond_d
    instance-of v1, v11, Landroid/view/ViewGroup;

    .line 265
    .line 266
    if-eqz v1, :cond_17

    .line 267
    .line 268
    check-cast v11, Landroid/view/ViewGroup;

    .line 269
    .line 270
    invoke-virtual {v0, v11}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 271
    .line 272
    .line 273
    move-result-object v1

    .line 274
    if-eqz v1, :cond_f

    .line 275
    .line 276
    if-eqz v7, :cond_e

    .line 277
    .line 278
    invoke-interface {v7, v11}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 279
    .line 280
    .line 281
    move-result v1

    .line 282
    if-nez v1, :cond_17

    .line 283
    .line 284
    :cond_e
    invoke-virtual {v0, v11, v12}, Lmtg;->D(Landroid/view/View;Z)Z

    .line 285
    .line 286
    .line 287
    move-result v1

    .line 288
    if-eqz v1, :cond_17

    .line 289
    .line 290
    move-object v1, v0

    .line 291
    move-object v5, v10

    .line 292
    move-object v4, v11

    .line 293
    move-object v0, v14

    .line 294
    goto/16 :goto_d

    .line 295
    .line 296
    :cond_f
    iget-object v1, v0, Lmtg;->f:Ljava/util/Map;

    .line 297
    .line 298
    invoke-virtual {v0, v11, v1}, Lmtg;->s(Landroid/view/View;Ljava/util/Map;)V

    .line 299
    .line 300
    .line 301
    invoke-virtual {v0, v11, v7}, Lmtg;->p(Landroid/view/View;Ljava/util/Set;)V

    .line 302
    .line 303
    .line 304
    invoke-virtual {v2}, Landroid/view/View;->getTop()I

    .line 305
    .line 306
    .line 307
    move-result v1

    .line 308
    invoke-virtual {v0}, Lmtg;->B()Z

    .line 309
    .line 310
    .line 311
    move-result v2

    .line 312
    const v5, 0x7fffffff

    .line 313
    .line 314
    .line 315
    const/4 v9, 0x0

    .line 316
    const/4 v12, 0x0

    .line 317
    const/4 v15, 0x0

    .line 318
    const/16 v18, 0x0

    .line 319
    .line 320
    :goto_7
    invoke-virtual {v11}, Landroid/view/ViewGroup;->getChildCount()I

    .line 321
    .line 322
    .line 323
    move-result v13

    .line 324
    if-ge v9, v13, :cond_15

    .line 325
    .line 326
    invoke-virtual {v11, v9}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 327
    .line 328
    .line 329
    move-result-object v13

    .line 330
    move/from16 v19, v1

    .line 331
    .line 332
    invoke-virtual {v13}, Landroid/view/View;->getVisibility()I

    .line 333
    .line 334
    .line 335
    move-result v1

    .line 336
    move/from16 v20, v3

    .line 337
    .line 338
    const/16 v3, 0x8

    .line 339
    .line 340
    if-eq v1, v3, :cond_12

    .line 341
    .line 342
    invoke-virtual {v13}, Landroid/view/View;->isFocusable()Z

    .line 343
    .line 344
    .line 345
    move-result v1

    .line 346
    if-eqz v1, :cond_12

    .line 347
    .line 348
    invoke-virtual {v13}, Landroid/view/View;->getTop()I

    .line 349
    .line 350
    .line 351
    move-result v1

    .line 352
    sub-int v3, v1, v19

    .line 353
    .line 354
    invoke-static {v3}, Ljava/lang/Math;->abs(I)I

    .line 355
    .line 356
    .line 357
    move-result v3

    .line 358
    move/from16 v21, v9

    .line 359
    .line 360
    invoke-virtual {v13}, Landroid/view/View;->getLeft()I

    .line 361
    .line 362
    .line 363
    move-result v9

    .line 364
    if-ge v3, v5, :cond_10

    .line 365
    .line 366
    move v15, v1

    .line 367
    move v5, v3

    .line 368
    goto :goto_8

    .line 369
    :cond_10
    if-eqz v12, :cond_13

    .line 370
    .line 371
    if-ne v1, v15, :cond_13

    .line 372
    .line 373
    move/from16 v1, v18

    .line 374
    .line 375
    if-eq v4, v2, :cond_11

    .line 376
    .line 377
    if-ge v9, v1, :cond_14

    .line 378
    .line 379
    goto :goto_8

    .line 380
    :cond_11
    if-le v9, v1, :cond_14

    .line 381
    .line 382
    :goto_8
    move/from16 v18, v9

    .line 383
    .line 384
    move-object v12, v13

    .line 385
    goto :goto_9

    .line 386
    :cond_12
    move/from16 v21, v9

    .line 387
    .line 388
    :cond_13
    move/from16 v1, v18

    .line 389
    .line 390
    :cond_14
    move/from16 v18, v1

    .line 391
    .line 392
    :goto_9
    add-int/lit8 v9, v21, 0x1

    .line 393
    .line 394
    move/from16 v1, v19

    .line 395
    .line 396
    move/from16 v3, v20

    .line 397
    .line 398
    goto :goto_7

    .line 399
    :cond_15
    move/from16 v20, v3

    .line 400
    .line 401
    if-nez v12, :cond_16

    .line 402
    .line 403
    xor-int/lit8 v4, v4, 0x1

    .line 404
    .line 405
    invoke-virtual {v0, v11, v4}, Lmtg;->c(Landroid/view/ViewGroup;Z)Landroid/view/View;

    .line 406
    .line 407
    .line 408
    move-result-object v1

    .line 409
    move-object v4, v1

    .line 410
    move-object v5, v10

    .line 411
    move/from16 v3, v20

    .line 412
    .line 413
    const/4 v13, 0x0

    .line 414
    move-object v1, v0

    .line 415
    goto :goto_b

    .line 416
    :cond_16
    move-object v1, v0

    .line 417
    move-object v5, v10

    .line 418
    move-object v4, v12

    .line 419
    move-object v0, v14

    .line 420
    move/from16 v3, v20

    .line 421
    .line 422
    goto :goto_d

    .line 423
    :cond_17
    move-object v1, v0

    .line 424
    move-object v5, v10

    .line 425
    move-object v0, v14

    .line 426
    goto :goto_c

    .line 427
    :cond_18
    :goto_a
    move-object v1, v0

    .line 428
    :cond_19
    move v13, v9

    .line 429
    move-object v5, v10

    .line 430
    move-object v0, v14

    .line 431
    const/4 v4, 0x0

    .line 432
    goto/16 :goto_13

    .line 433
    .line 434
    :cond_1a
    move-object v1, v0

    .line 435
    move v13, v9

    .line 436
    move-object v5, v10

    .line 437
    :goto_b
    move-object v0, v14

    .line 438
    goto/16 :goto_13

    .line 439
    .line 440
    :cond_1b
    move-object v0, v1

    .line 441
    move v11, v2

    .line 442
    move/from16 v20, v3

    .line 443
    .line 444
    move v12, v4

    .line 445
    iget-object v2, v0, Lmtg;->h:Landroid/view/View;

    .line 446
    .line 447
    if-nez v2, :cond_1c

    .line 448
    .line 449
    move-object v1, v0

    .line 450
    move-object v5, v10

    .line 451
    move-object v0, v14

    .line 452
    move/from16 v3, v20

    .line 453
    .line 454
    :goto_c
    const/4 v4, 0x0

    .line 455
    :goto_d
    const/4 v13, 0x0

    .line 456
    goto/16 :goto_13

    .line 457
    .line 458
    :cond_1c
    new-instance v1, Lkam;

    .line 459
    .line 460
    const/16 v3, 0xd

    .line 461
    .line 462
    invoke-direct {v1, v3}, Lkam;-><init>(I)V

    .line 463
    .line 464
    .line 465
    invoke-static {v14, v1}, Ltrw;->n(Landroid/view/View;Ljava/util/function/Predicate;)Landroid/view/ViewGroup;

    .line 466
    .line 467
    .line 468
    move-result-object v9

    .line 469
    const/4 v4, 0x0

    .line 470
    move-object v5, v10

    .line 471
    move-object v1, v14

    .line 472
    move/from16 v3, v20

    .line 473
    .line 474
    invoke-virtual/range {v0 .. v5}, Lmtg;->b(Landroid/view/ViewGroup;Landroid/view/View;IZLandroid/graphics/Rect;)Landroid/view/View;

    .line 475
    .line 476
    .line 477
    move-result-object v4

    .line 478
    if-nez v4, :cond_23

    .line 479
    .line 480
    iget-object v10, v0, Lmtg;->o:Landroid/view/View$OnAttachStateChangeListener;

    .line 481
    .line 482
    invoke-virtual {v2, v10}, Landroid/view/View;->removeOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 483
    .line 484
    .line 485
    invoke-virtual {v0, v3, v1, v9, v2}, Lmtg;->k(ILandroid/view/ViewGroup;Landroid/view/ViewGroup;Landroid/view/View;)V

    .line 486
    .line 487
    .line 488
    invoke-virtual {v0}, Lmtg;->t()V

    .line 489
    .line 490
    .line 491
    invoke-virtual {v0, v6, v7}, Lmtg;->p(Landroid/view/View;Ljava/util/Set;)V

    .line 492
    .line 493
    .line 494
    invoke-virtual {v0, v2}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 495
    .line 496
    .line 497
    move-result-object v4

    .line 498
    if-eqz v4, :cond_1d

    .line 499
    .line 500
    invoke-virtual {v2}, Landroid/view/View;->isFocusable()Z

    .line 501
    .line 502
    .line 503
    move-result v4

    .line 504
    if-eqz v4, :cond_1d

    .line 505
    .line 506
    const/4 v13, 0x0

    .line 507
    invoke-virtual {v0, v2, v13}, Lmtg;->u(Landroid/view/View;Z)V

    .line 508
    .line 509
    .line 510
    goto :goto_e

    .line 511
    :cond_1d
    const/4 v13, 0x0

    .line 512
    :goto_e
    invoke-static {v1, v2}, Ltrw;->K(Landroid/view/View;Landroid/view/View;)Z

    .line 513
    .line 514
    .line 515
    move-result v4

    .line 516
    if-eqz v4, :cond_1e

    .line 517
    .line 518
    const/4 v4, 0x0

    .line 519
    invoke-virtual/range {v0 .. v5}, Lmtg;->b(Landroid/view/ViewGroup;Landroid/view/View;IZLandroid/graphics/Rect;)Landroid/view/View;

    .line 520
    .line 521
    .line 522
    move-result-object v4

    .line 523
    move-object/from16 v22, v1

    .line 524
    .line 525
    move-object v1, v0

    .line 526
    move-object/from16 v0, v22

    .line 527
    .line 528
    move v11, v3

    .line 529
    goto :goto_11

    .line 530
    :cond_1e
    move-object v14, v1

    .line 531
    move-object v1, v0

    .line 532
    move-object v0, v14

    .line 533
    const/16 v14, 0x21

    .line 534
    .line 535
    if-eq v3, v14, :cond_21

    .line 536
    .line 537
    if-ne v3, v11, :cond_1f

    .line 538
    .line 539
    invoke-virtual {v1}, Lmtg;->B()Z

    .line 540
    .line 541
    .line 542
    move-result v4

    .line 543
    if-eqz v4, :cond_22

    .line 544
    .line 545
    goto :goto_f

    .line 546
    :cond_1f
    move v11, v3

    .line 547
    :goto_f
    if-ne v11, v15, :cond_20

    .line 548
    .line 549
    invoke-virtual {v1}, Lmtg;->B()Z

    .line 550
    .line 551
    .line 552
    move-result v4

    .line 553
    if-nez v4, :cond_22

    .line 554
    .line 555
    :cond_20
    move v4, v13

    .line 556
    goto :goto_10

    .line 557
    :cond_21
    move v11, v3

    .line 558
    :cond_22
    move v4, v12

    .line 559
    :goto_10
    invoke-virtual {v1, v0, v4}, Lmtg;->c(Landroid/view/ViewGroup;Z)Landroid/view/View;

    .line 560
    .line 561
    .line 562
    move-result-object v4

    .line 563
    :goto_11
    if-nez v4, :cond_24

    .line 564
    .line 565
    invoke-static {v0, v2}, Ltrw;->K(Landroid/view/View;Landroid/view/View;)Z

    .line 566
    .line 567
    .line 568
    move-result v15

    .line 569
    if-eqz v15, :cond_24

    .line 570
    .line 571
    invoke-virtual {v2, v10}, Landroid/view/View;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 572
    .line 573
    .line 574
    goto :goto_12

    .line 575
    :cond_23
    move-object v13, v1

    .line 576
    move-object v1, v0

    .line 577
    move-object v0, v13

    .line 578
    const/4 v13, 0x0

    .line 579
    move v11, v3

    .line 580
    :cond_24
    :goto_12
    if-eqz v4, :cond_26

    .line 581
    .line 582
    iget-object v10, v1, Lmtg;->o:Landroid/view/View$OnAttachStateChangeListener;

    .line 583
    .line 584
    invoke-virtual {v2, v10}, Landroid/view/View;->removeOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 585
    .line 586
    .line 587
    if-nez v9, :cond_25

    .line 588
    .line 589
    move v12, v13

    .line 590
    :cond_25
    invoke-virtual {v1, v4, v0, v12, v11}, Lmtg;->l(Landroid/view/View;Landroid/view/ViewGroup;ZI)V

    .line 591
    .line 592
    .line 593
    :cond_26
    :goto_13
    if-nez v4, :cond_27

    .line 594
    .line 595
    new-instance v2, Lkam;

    .line 596
    .line 597
    const/16 v9, 0x8

    .line 598
    .line 599
    invoke-direct {v2, v9}, Lkam;-><init>(I)V

    .line 600
    .line 601
    .line 602
    invoke-static {v0, v2}, Ltrw;->n(Landroid/view/View;Ljava/util/function/Predicate;)Landroid/view/ViewGroup;

    .line 603
    .line 604
    .line 605
    move-result-object v0

    .line 606
    :cond_27
    move v10, v13

    .line 607
    move v9, v10

    .line 608
    move-object v10, v5

    .line 609
    move-object v14, v0

    .line 610
    move-object v0, v4

    .line 611
    goto/16 :goto_1

    .line 612
    .line 613
    :cond_28
    move-object v5, v10

    .line 614
    move-object v12, v0

    .line 615
    :goto_14
    if-nez v12, :cond_2a

    .line 616
    .line 617
    if-eq v8, v6, :cond_29

    .line 618
    .line 619
    invoke-static {v6, v8}, Ltrw;->K(Landroid/view/View;Landroid/view/View;)Z

    .line 620
    .line 621
    .line 622
    move-result v0

    .line 623
    if-eqz v0, :cond_2a

    .line 624
    .line 625
    :cond_29
    const/4 v4, 0x0

    .line 626
    move-object v0, v1

    .line 627
    move-object v1, v6

    .line 628
    move-object v2, v8

    .line 629
    invoke-virtual/range {v0 .. v5}, Lmtg;->b(Landroid/view/ViewGroup;Landroid/view/View;IZLandroid/graphics/Rect;)Landroid/view/View;

    .line 630
    .line 631
    .line 632
    move-result-object v12

    .line 633
    goto :goto_15

    .line 634
    :cond_2a
    move-object v0, v1

    .line 635
    :goto_15
    invoke-virtual {v0}, Lmtg;->t()V

    .line 636
    .line 637
    .line 638
    return-object v12
.end method

.method public final synthetic compose(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
