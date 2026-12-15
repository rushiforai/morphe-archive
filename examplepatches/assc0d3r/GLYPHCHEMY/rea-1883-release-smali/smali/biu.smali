.class public final Lbiu;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Landroidx/constraintlayout/widget/ConstraintLayout;

.field public b:I

.field public c:I

.field public d:I

.field public e:I

.field public f:I

.field public g:I

.field final synthetic h:Landroidx/constraintlayout/widget/ConstraintLayout;


# direct methods
.method public constructor <init>(Landroidx/constraintlayout/widget/ConstraintLayout;Landroidx/constraintlayout/widget/ConstraintLayout;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lbiu;->h:Landroidx/constraintlayout/widget/ConstraintLayout;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p2, p0, Lbiu;->a:Landroidx/constraintlayout/widget/ConstraintLayout;

    .line 7
    .line 8
    return-void
.end method

.method private static final b(III)Z
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_2

    .line 3
    .line 4
    invoke-static {p0}, Landroid/view/View$MeasureSpec;->getMode(I)I

    .line 5
    .line 6
    .line 7
    move-result p0

    .line 8
    invoke-static {p1}, Landroid/view/View$MeasureSpec;->getMode(I)I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    invoke-static {p1}, Landroid/view/View$MeasureSpec;->getSize(I)I

    .line 13
    .line 14
    .line 15
    move-result p1

    .line 16
    const/high16 v2, 0x40000000    # 2.0f

    .line 17
    .line 18
    if-ne v1, v2, :cond_1

    .line 19
    .line 20
    const/high16 v1, -0x80000000

    .line 21
    .line 22
    if-eq p0, v1, :cond_0

    .line 23
    .line 24
    if-nez p0, :cond_1

    .line 25
    .line 26
    :cond_0
    if-eq p2, p1, :cond_2

    .line 27
    .line 28
    :cond_1
    const/4 v0, 0x0

    .line 29
    :cond_2
    return v0
.end method


# virtual methods
.method public final a(Lbev;Lbfe;)V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    if-eqz v1, :cond_29

    .line 8
    .line 9
    iget v3, v1, Lbev;->ap:I

    .line 10
    .line 11
    const/16 v4, 0x8

    .line 12
    .line 13
    if-eq v3, v4, :cond_28

    .line 14
    .line 15
    iget-object v3, v1, Lbev;->Y:Lbev;

    .line 16
    .line 17
    if-eqz v3, :cond_29

    .line 18
    .line 19
    iget-object v3, v2, Lbfe;->a:Lbeu;

    .line 20
    .line 21
    iget-object v4, v2, Lbfe;->b:Lbeu;

    .line 22
    .line 23
    iget v6, v2, Lbfe;->c:I

    .line 24
    .line 25
    iget v7, v2, Lbfe;->d:I

    .line 26
    .line 27
    iget v8, v0, Lbiu;->b:I

    .line 28
    .line 29
    iget v9, v0, Lbiu;->c:I

    .line 30
    .line 31
    add-int/2addr v8, v9

    .line 32
    iget v9, v0, Lbiu;->d:I

    .line 33
    .line 34
    iget-object v10, v1, Lbev;->ao:Ljava/lang/Object;

    .line 35
    .line 36
    invoke-virtual {v3}, Lbeu;->ordinal()I

    .line 37
    .line 38
    .line 39
    move-result v11

    .line 40
    const/4 v12, 0x3

    .line 41
    const/4 v13, -0x2

    .line 42
    const/4 v14, -0x1

    .line 43
    const/4 v5, 0x2

    .line 44
    const/4 v15, 0x1

    .line 45
    if-eqz v11, :cond_7

    .line 46
    .line 47
    if-eq v11, v15, :cond_6

    .line 48
    .line 49
    if-eq v11, v5, :cond_3

    .line 50
    .line 51
    if-eq v11, v12, :cond_0

    .line 52
    .line 53
    const/4 v6, 0x0

    .line 54
    goto :goto_1

    .line 55
    :cond_0
    iget v6, v0, Lbiu;->f:I

    .line 56
    .line 57
    iget-object v11, v1, Lbev;->M:Lbet;

    .line 58
    .line 59
    if-eqz v11, :cond_1

    .line 60
    .line 61
    iget v11, v11, Lbet;->f:I

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_1
    const/4 v11, 0x0

    .line 65
    :goto_0
    iget-object v12, v1, Lbev;->O:Lbet;

    .line 66
    .line 67
    if-eqz v12, :cond_2

    .line 68
    .line 69
    iget v12, v12, Lbet;->f:I

    .line 70
    .line 71
    add-int/2addr v11, v12

    .line 72
    :cond_2
    add-int/2addr v9, v11

    .line 73
    invoke-static {v6, v9, v14}, Landroid/view/ViewGroup;->getChildMeasureSpec(III)I

    .line 74
    .line 75
    .line 76
    move-result v6

    .line 77
    goto :goto_1

    .line 78
    :cond_3
    iget v6, v0, Lbiu;->f:I

    .line 79
    .line 80
    invoke-static {v6, v9, v13}, Landroid/view/ViewGroup;->getChildMeasureSpec(III)I

    .line 81
    .line 82
    .line 83
    move-result v6

    .line 84
    iget v9, v1, Lbev;->s:I

    .line 85
    .line 86
    iget v11, v2, Lbfe;->j:I

    .line 87
    .line 88
    if-eq v11, v15, :cond_4

    .line 89
    .line 90
    if-ne v11, v5, :cond_8

    .line 91
    .line 92
    :cond_4
    move-object v11, v10

    .line 93
    check-cast v11, Landroid/view/View;

    .line 94
    .line 95
    invoke-virtual {v11}, Landroid/view/View;->getMeasuredHeight()I

    .line 96
    .line 97
    .line 98
    move-result v11

    .line 99
    invoke-virtual {v1}, Lbev;->i()I

    .line 100
    .line 101
    .line 102
    move-result v12

    .line 103
    iget v14, v2, Lbfe;->j:I

    .line 104
    .line 105
    if-eq v14, v5, :cond_5

    .line 106
    .line 107
    if-ne v9, v15, :cond_5

    .line 108
    .line 109
    if-eq v11, v12, :cond_5

    .line 110
    .line 111
    instance-of v9, v10, Lbjf;

    .line 112
    .line 113
    if-nez v9, :cond_5

    .line 114
    .line 115
    invoke-virtual {v1}, Lbev;->f()Z

    .line 116
    .line 117
    .line 118
    move-result v9

    .line 119
    if-eqz v9, :cond_8

    .line 120
    .line 121
    :cond_5
    invoke-virtual {v1}, Lbev;->k()I

    .line 122
    .line 123
    .line 124
    move-result v6

    .line 125
    const/high16 v11, 0x40000000    # 2.0f

    .line 126
    .line 127
    invoke-static {v6, v11}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 128
    .line 129
    .line 130
    move-result v6

    .line 131
    goto :goto_1

    .line 132
    :cond_6
    iget v6, v0, Lbiu;->f:I

    .line 133
    .line 134
    invoke-static {v6, v9, v13}, Landroid/view/ViewGroup;->getChildMeasureSpec(III)I

    .line 135
    .line 136
    .line 137
    move-result v6

    .line 138
    goto :goto_1

    .line 139
    :cond_7
    const/high16 v11, 0x40000000    # 2.0f

    .line 140
    .line 141
    invoke-static {v6, v11}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 142
    .line 143
    .line 144
    move-result v6

    .line 145
    :cond_8
    :goto_1
    invoke-virtual {v4}, Lbeu;->ordinal()I

    .line 146
    .line 147
    .line 148
    move-result v9

    .line 149
    if-eqz v9, :cond_10

    .line 150
    .line 151
    if-eq v9, v15, :cond_f

    .line 152
    .line 153
    if-eq v9, v5, :cond_c

    .line 154
    .line 155
    const/4 v7, 0x3

    .line 156
    if-eq v9, v7, :cond_9

    .line 157
    .line 158
    const/4 v7, 0x0

    .line 159
    goto :goto_3

    .line 160
    :cond_9
    iget v7, v0, Lbiu;->g:I

    .line 161
    .line 162
    iget-object v9, v1, Lbev;->M:Lbet;

    .line 163
    .line 164
    if-eqz v9, :cond_a

    .line 165
    .line 166
    iget-object v9, v1, Lbev;->N:Lbet;

    .line 167
    .line 168
    iget v9, v9, Lbet;->f:I

    .line 169
    .line 170
    goto :goto_2

    .line 171
    :cond_a
    const/4 v9, 0x0

    .line 172
    :goto_2
    iget-object v11, v1, Lbev;->O:Lbet;

    .line 173
    .line 174
    if-eqz v11, :cond_b

    .line 175
    .line 176
    iget-object v11, v1, Lbev;->P:Lbet;

    .line 177
    .line 178
    iget v11, v11, Lbet;->f:I

    .line 179
    .line 180
    add-int/2addr v9, v11

    .line 181
    :cond_b
    add-int/2addr v8, v9

    .line 182
    const/4 v9, -0x1

    .line 183
    invoke-static {v7, v8, v9}, Landroid/view/ViewGroup;->getChildMeasureSpec(III)I

    .line 184
    .line 185
    .line 186
    move-result v7

    .line 187
    goto :goto_3

    .line 188
    :cond_c
    iget v7, v0, Lbiu;->g:I

    .line 189
    .line 190
    invoke-static {v7, v8, v13}, Landroid/view/ViewGroup;->getChildMeasureSpec(III)I

    .line 191
    .line 192
    .line 193
    move-result v7

    .line 194
    iget v8, v1, Lbev;->t:I

    .line 195
    .line 196
    iget v9, v2, Lbfe;->j:I

    .line 197
    .line 198
    if-eq v9, v15, :cond_d

    .line 199
    .line 200
    if-ne v9, v5, :cond_11

    .line 201
    .line 202
    :cond_d
    move-object v9, v10

    .line 203
    check-cast v9, Landroid/view/View;

    .line 204
    .line 205
    invoke-virtual {v9}, Landroid/view/View;->getMeasuredWidth()I

    .line 206
    .line 207
    .line 208
    move-result v9

    .line 209
    invoke-virtual {v1}, Lbev;->k()I

    .line 210
    .line 211
    .line 212
    move-result v11

    .line 213
    iget v12, v2, Lbfe;->j:I

    .line 214
    .line 215
    if-eq v12, v5, :cond_e

    .line 216
    .line 217
    if-ne v8, v15, :cond_e

    .line 218
    .line 219
    if-eq v9, v11, :cond_e

    .line 220
    .line 221
    instance-of v8, v10, Lbjf;

    .line 222
    .line 223
    if-nez v8, :cond_e

    .line 224
    .line 225
    invoke-virtual {v1}, Lbev;->g()Z

    .line 226
    .line 227
    .line 228
    move-result v8

    .line 229
    if-eqz v8, :cond_11

    .line 230
    .line 231
    :cond_e
    invoke-virtual {v1}, Lbev;->i()I

    .line 232
    .line 233
    .line 234
    move-result v7

    .line 235
    const/high16 v11, 0x40000000    # 2.0f

    .line 236
    .line 237
    invoke-static {v7, v11}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 238
    .line 239
    .line 240
    move-result v7

    .line 241
    goto :goto_3

    .line 242
    :cond_f
    iget v7, v0, Lbiu;->g:I

    .line 243
    .line 244
    invoke-static {v7, v8, v13}, Landroid/view/ViewGroup;->getChildMeasureSpec(III)I

    .line 245
    .line 246
    .line 247
    move-result v7

    .line 248
    goto :goto_3

    .line 249
    :cond_10
    const/high16 v11, 0x40000000    # 2.0f

    .line 250
    .line 251
    invoke-static {v7, v11}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 252
    .line 253
    .line 254
    move-result v7

    .line 255
    :cond_11
    :goto_3
    iget-object v8, v1, Lbev;->Y:Lbev;

    .line 256
    .line 257
    check-cast v8, Lbew;

    .line 258
    .line 259
    if-eqz v8, :cond_12

    .line 260
    .line 261
    iget-object v9, v0, Lbiu;->h:Landroidx/constraintlayout/widget/ConstraintLayout;

    .line 262
    .line 263
    iget v9, v9, Landroidx/constraintlayout/widget/ConstraintLayout;->S:I

    .line 264
    .line 265
    const/16 v11, 0x100

    .line 266
    .line 267
    and-int/2addr v9, v11

    .line 268
    if-ne v9, v11, :cond_12

    .line 269
    .line 270
    move-object v9, v10

    .line 271
    check-cast v9, Landroid/view/View;

    .line 272
    .line 273
    invoke-virtual {v9}, Landroid/view/View;->getMeasuredWidth()I

    .line 274
    .line 275
    .line 276
    move-result v11

    .line 277
    invoke-virtual {v1}, Lbev;->k()I

    .line 278
    .line 279
    .line 280
    move-result v12

    .line 281
    if-ne v11, v12, :cond_12

    .line 282
    .line 283
    invoke-virtual {v9}, Landroid/view/View;->getMeasuredWidth()I

    .line 284
    .line 285
    .line 286
    move-result v11

    .line 287
    invoke-virtual {v8}, Lbev;->k()I

    .line 288
    .line 289
    .line 290
    move-result v12

    .line 291
    if-ge v11, v12, :cond_12

    .line 292
    .line 293
    invoke-virtual {v9}, Landroid/view/View;->getMeasuredHeight()I

    .line 294
    .line 295
    .line 296
    move-result v11

    .line 297
    invoke-virtual {v1}, Lbev;->i()I

    .line 298
    .line 299
    .line 300
    move-result v12

    .line 301
    if-ne v11, v12, :cond_12

    .line 302
    .line 303
    invoke-virtual {v9}, Landroid/view/View;->getMeasuredHeight()I

    .line 304
    .line 305
    .line 306
    move-result v11

    .line 307
    invoke-virtual {v8}, Lbev;->i()I

    .line 308
    .line 309
    .line 310
    move-result v8

    .line 311
    if-ge v11, v8, :cond_12

    .line 312
    .line 313
    invoke-virtual {v9}, Landroid/view/View;->getBaseline()I

    .line 314
    .line 315
    .line 316
    move-result v8

    .line 317
    iget v9, v1, Lbev;->aj:I

    .line 318
    .line 319
    if-ne v8, v9, :cond_12

    .line 320
    .line 321
    invoke-virtual {v1}, Lbev;->P()Z

    .line 322
    .line 323
    .line 324
    move-result v8

    .line 325
    if-nez v8, :cond_12

    .line 326
    .line 327
    iget v8, v1, Lbev;->K:I

    .line 328
    .line 329
    invoke-virtual {v1}, Lbev;->k()I

    .line 330
    .line 331
    .line 332
    move-result v9

    .line 333
    invoke-static {v8, v6, v9}, Lbiu;->b(III)Z

    .line 334
    .line 335
    .line 336
    move-result v8

    .line 337
    if-eqz v8, :cond_12

    .line 338
    .line 339
    iget v8, v1, Lbev;->L:I

    .line 340
    .line 341
    invoke-virtual {v1}, Lbev;->i()I

    .line 342
    .line 343
    .line 344
    move-result v9

    .line 345
    invoke-static {v8, v7, v9}, Lbiu;->b(III)Z

    .line 346
    .line 347
    .line 348
    move-result v8

    .line 349
    if-eqz v8, :cond_12

    .line 350
    .line 351
    invoke-virtual {v1}, Lbev;->k()I

    .line 352
    .line 353
    .line 354
    move-result v0

    .line 355
    iput v0, v2, Lbfe;->e:I

    .line 356
    .line 357
    invoke-virtual {v1}, Lbev;->i()I

    .line 358
    .line 359
    .line 360
    move-result v0

    .line 361
    iput v0, v2, Lbfe;->f:I

    .line 362
    .line 363
    iget v0, v1, Lbev;->aj:I

    .line 364
    .line 365
    iput v0, v2, Lbfe;->g:I

    .line 366
    .line 367
    return-void

    .line 368
    :cond_12
    sget-object v8, Lbeu;->c:Lbeu;

    .line 369
    .line 370
    if-ne v3, v8, :cond_13

    .line 371
    .line 372
    move v9, v15

    .line 373
    goto :goto_4

    .line 374
    :cond_13
    const/4 v9, 0x0

    .line 375
    :goto_4
    if-ne v4, v8, :cond_14

    .line 376
    .line 377
    move v8, v15

    .line 378
    goto :goto_5

    .line 379
    :cond_14
    const/4 v8, 0x0

    .line 380
    :goto_5
    sget-object v11, Lbeu;->d:Lbeu;

    .line 381
    .line 382
    if-eq v4, v11, :cond_15

    .line 383
    .line 384
    sget-object v12, Lbeu;->a:Lbeu;

    .line 385
    .line 386
    if-eq v4, v12, :cond_15

    .line 387
    .line 388
    const/4 v4, 0x0

    .line 389
    goto :goto_6

    .line 390
    :cond_15
    move v4, v15

    .line 391
    :goto_6
    if-eq v3, v11, :cond_16

    .line 392
    .line 393
    sget-object v11, Lbeu;->a:Lbeu;

    .line 394
    .line 395
    if-eq v3, v11, :cond_16

    .line 396
    .line 397
    const/4 v3, 0x0

    .line 398
    goto :goto_7

    .line 399
    :cond_16
    move v3, v15

    .line 400
    :goto_7
    const/4 v11, 0x0

    .line 401
    if-eqz v9, :cond_17

    .line 402
    .line 403
    iget v12, v1, Lbev;->ab:F

    .line 404
    .line 405
    cmpl-float v12, v12, v11

    .line 406
    .line 407
    if-lez v12, :cond_17

    .line 408
    .line 409
    move v12, v15

    .line 410
    goto :goto_8

    .line 411
    :cond_17
    const/4 v12, 0x0

    .line 412
    :goto_8
    if-eqz v8, :cond_18

    .line 413
    .line 414
    iget v13, v1, Lbev;->ab:F

    .line 415
    .line 416
    cmpl-float v11, v13, v11

    .line 417
    .line 418
    if-lez v11, :cond_18

    .line 419
    .line 420
    move v11, v15

    .line 421
    goto :goto_9

    .line 422
    :cond_18
    const/4 v11, 0x0

    .line 423
    :goto_9
    if-eqz v10, :cond_29

    .line 424
    .line 425
    move-object v13, v10

    .line 426
    check-cast v13, Landroid/view/View;

    .line 427
    .line 428
    invoke-virtual {v13}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 429
    .line 430
    .line 431
    move-result-object v14

    .line 432
    check-cast v14, Lbit;

    .line 433
    .line 434
    move/from16 v16, v3

    .line 435
    .line 436
    iget v3, v2, Lbfe;->j:I

    .line 437
    .line 438
    if-eq v3, v15, :cond_19

    .line 439
    .line 440
    if-eq v3, v5, :cond_19

    .line 441
    .line 442
    if-eqz v9, :cond_19

    .line 443
    .line 444
    iget v3, v1, Lbev;->s:I

    .line 445
    .line 446
    if-nez v3, :cond_19

    .line 447
    .line 448
    if-eqz v8, :cond_19

    .line 449
    .line 450
    iget v3, v1, Lbev;->t:I

    .line 451
    .line 452
    if-nez v3, :cond_19

    .line 453
    .line 454
    const/4 v0, -0x1

    .line 455
    const/4 v8, 0x0

    .line 456
    const/4 v9, 0x0

    .line 457
    const/4 v10, 0x0

    .line 458
    goto/16 :goto_e

    .line 459
    .line 460
    :cond_19
    instance-of v3, v10, Lbji;

    .line 461
    .line 462
    if-eqz v3, :cond_1a

    .line 463
    .line 464
    instance-of v3, v1, Lbfc;

    .line 465
    .line 466
    if-eqz v3, :cond_1a

    .line 467
    .line 468
    move-object v0, v1

    .line 469
    check-cast v0, Lbfc;

    .line 470
    .line 471
    check-cast v10, Lbji;

    .line 472
    .line 473
    const/4 v0, 0x0

    .line 474
    throw v0

    .line 475
    :cond_1a
    invoke-virtual {v13, v6, v7}, Landroid/view/View;->measure(II)V

    .line 476
    .line 477
    .line 478
    invoke-virtual {v1, v6, v7}, Lbev;->E(II)V

    .line 479
    .line 480
    .line 481
    invoke-virtual {v13}, Landroid/view/View;->getMeasuredWidth()I

    .line 482
    .line 483
    .line 484
    move-result v3

    .line 485
    invoke-virtual {v13}, Landroid/view/View;->getMeasuredHeight()I

    .line 486
    .line 487
    .line 488
    move-result v5

    .line 489
    invoke-virtual {v13}, Landroid/view/View;->getBaseline()I

    .line 490
    .line 491
    .line 492
    move-result v8

    .line 493
    iget v9, v1, Lbev;->v:I

    .line 494
    .line 495
    if-lez v9, :cond_1b

    .line 496
    .line 497
    invoke-static {v9, v3}, Ljava/lang/Math;->max(II)I

    .line 498
    .line 499
    .line 500
    move-result v9

    .line 501
    goto :goto_a

    .line 502
    :cond_1b
    move v9, v3

    .line 503
    :goto_a
    iget v10, v1, Lbev;->w:I

    .line 504
    .line 505
    if-lez v10, :cond_1c

    .line 506
    .line 507
    invoke-static {v10, v9}, Ljava/lang/Math;->min(II)I

    .line 508
    .line 509
    .line 510
    move-result v9

    .line 511
    :cond_1c
    iget v10, v1, Lbev;->y:I

    .line 512
    .line 513
    if-lez v10, :cond_1d

    .line 514
    .line 515
    invoke-static {v10, v5}, Ljava/lang/Math;->max(II)I

    .line 516
    .line 517
    .line 518
    move-result v10

    .line 519
    goto :goto_b

    .line 520
    :cond_1d
    move v10, v5

    .line 521
    :goto_b
    move/from16 v17, v15

    .line 522
    .line 523
    iget v15, v1, Lbev;->z:I

    .line 524
    .line 525
    if-lez v15, :cond_1e

    .line 526
    .line 527
    invoke-static {v15, v10}, Ljava/lang/Math;->min(II)I

    .line 528
    .line 529
    .line 530
    move-result v10

    .line 531
    :cond_1e
    iget-object v0, v0, Lbiu;->h:Landroidx/constraintlayout/widget/ConstraintLayout;

    .line 532
    .line 533
    iget v0, v0, Landroidx/constraintlayout/widget/ConstraintLayout;->S:I

    .line 534
    .line 535
    and-int/lit8 v0, v0, 0x1

    .line 536
    .line 537
    move/from16 v15, v17

    .line 538
    .line 539
    if-eq v0, v15, :cond_20

    .line 540
    .line 541
    const/high16 v0, 0x3f000000    # 0.5f

    .line 542
    .line 543
    if-eqz v12, :cond_1f

    .line 544
    .line 545
    if-eqz v4, :cond_1f

    .line 546
    .line 547
    iget v4, v1, Lbev;->ab:F

    .line 548
    .line 549
    int-to-float v9, v10

    .line 550
    mul-float/2addr v9, v4

    .line 551
    add-float/2addr v9, v0

    .line 552
    float-to-int v9, v9

    .line 553
    goto :goto_c

    .line 554
    :cond_1f
    if-eqz v11, :cond_20

    .line 555
    .line 556
    if-eqz v16, :cond_20

    .line 557
    .line 558
    iget v4, v1, Lbev;->ab:F

    .line 559
    .line 560
    int-to-float v10, v9

    .line 561
    div-float/2addr v10, v4

    .line 562
    add-float/2addr v10, v0

    .line 563
    float-to-int v10, v10

    .line 564
    :cond_20
    :goto_c
    if-ne v3, v9, :cond_21

    .line 565
    .line 566
    if-eq v5, v10, :cond_23

    .line 567
    .line 568
    const/high16 v11, 0x40000000    # 2.0f

    .line 569
    .line 570
    goto :goto_d

    .line 571
    :cond_21
    const/high16 v11, 0x40000000    # 2.0f

    .line 572
    .line 573
    invoke-static {v9, v11}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 574
    .line 575
    .line 576
    move-result v6

    .line 577
    :goto_d
    if-eq v5, v10, :cond_22

    .line 578
    .line 579
    invoke-static {v10, v11}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 580
    .line 581
    .line 582
    move-result v7

    .line 583
    :cond_22
    invoke-virtual {v13, v6, v7}, Landroid/view/View;->measure(II)V

    .line 584
    .line 585
    .line 586
    invoke-virtual {v1, v6, v7}, Lbev;->E(II)V

    .line 587
    .line 588
    .line 589
    invoke-virtual {v13}, Landroid/view/View;->getMeasuredWidth()I

    .line 590
    .line 591
    .line 592
    move-result v9

    .line 593
    invoke-virtual {v13}, Landroid/view/View;->getMeasuredHeight()I

    .line 594
    .line 595
    .line 596
    move-result v10

    .line 597
    invoke-virtual {v13}, Landroid/view/View;->getBaseline()I

    .line 598
    .line 599
    .line 600
    move-result v8

    .line 601
    :cond_23
    const/4 v0, -0x1

    .line 602
    :goto_e
    if-ne v8, v0, :cond_24

    .line 603
    .line 604
    const/4 v15, 0x0

    .line 605
    goto :goto_f

    .line 606
    :cond_24
    const/4 v15, 0x1

    .line 607
    :goto_f
    iget v0, v2, Lbfe;->c:I

    .line 608
    .line 609
    if-ne v9, v0, :cond_25

    .line 610
    .line 611
    iget v0, v2, Lbfe;->d:I

    .line 612
    .line 613
    if-ne v10, v0, :cond_25

    .line 614
    .line 615
    const/4 v5, 0x0

    .line 616
    goto :goto_10

    .line 617
    :cond_25
    const/4 v5, 0x1

    .line 618
    :goto_10
    iput-boolean v5, v2, Lbfe;->i:Z

    .line 619
    .line 620
    iget-boolean v0, v14, Lbit;->ag:Z

    .line 621
    .line 622
    or-int/2addr v0, v15

    .line 623
    if-eqz v0, :cond_27

    .line 624
    .line 625
    const/4 v3, -0x1

    .line 626
    if-eq v8, v3, :cond_26

    .line 627
    .line 628
    iget v1, v1, Lbev;->aj:I

    .line 629
    .line 630
    if-eq v1, v8, :cond_27

    .line 631
    .line 632
    const/4 v15, 0x1

    .line 633
    iput-boolean v15, v2, Lbfe;->i:Z

    .line 634
    .line 635
    goto :goto_11

    .line 636
    :cond_26
    move v14, v3

    .line 637
    goto :goto_12

    .line 638
    :cond_27
    :goto_11
    move v14, v8

    .line 639
    :goto_12
    iput v9, v2, Lbfe;->e:I

    .line 640
    .line 641
    iput v10, v2, Lbfe;->f:I

    .line 642
    .line 643
    iput-boolean v0, v2, Lbfe;->h:Z

    .line 644
    .line 645
    iput v14, v2, Lbfe;->g:I

    .line 646
    .line 647
    goto :goto_13

    .line 648
    :cond_28
    const/4 v0, 0x0

    .line 649
    iput v0, v2, Lbfe;->e:I

    .line 650
    .line 651
    iput v0, v2, Lbfe;->f:I

    .line 652
    .line 653
    iput v0, v2, Lbfe;->g:I

    .line 654
    .line 655
    :cond_29
    :goto_13
    return-void
.end method
