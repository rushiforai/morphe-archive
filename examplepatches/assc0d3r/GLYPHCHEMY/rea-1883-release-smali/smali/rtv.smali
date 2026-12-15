.class public final Lrtv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrux;


# instance fields
.field private final synthetic $cid:I

.field private final a:Ljava/lang/Object;

.field private final b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Landroid/content/Context;I)V
    .locals 0

    .line 1
    iput p2, p0, Lrtv;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lrtv;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    iput-object p1, p0, Lrtv;->b:Ljava/lang/Object;

    .line 13
    .line 14
    return-void
.end method

.method public constructor <init>(Landroid/content/res/Resources;Lrri;I)V
    .locals 0

    .line 15
    iput p3, p0, Lrtv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lrtv;->a:Ljava/lang/Object;

    iput-object p2, p0, Lrtv;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final synthetic a(Landroid/util/SparseArray;)Lruw;
    .locals 25

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lrtv;->$cid:I

    .line 4
    .line 5
    const/4 v11, 0x0

    .line 6
    const/4 v12, 0x1

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    iget-object v2, v0, Lrtv;->b:Ljava/lang/Object;

    .line 10
    .line 11
    if-eq v1, v12, :cond_0

    .line 12
    .line 13
    iget-object v0, v0, Lrtv;->a:Ljava/lang/Object;

    .line 14
    .line 15
    move-object v1, v2

    .line 16
    sget-object v2, Lrws;->R:Lrws;

    .line 17
    .line 18
    sget-object v3, Lrws;->U:Lrws;

    .line 19
    .line 20
    sget-object v4, Lrws;->V:Lrws;

    .line 21
    .line 22
    sget-object v5, Lrws;->W:Lrws;

    .line 23
    .line 24
    sget-object v6, Lrws;->X:Lrws;

    .line 25
    .line 26
    sget-object v7, Lrws;->Y:Lrws;

    .line 27
    .line 28
    sget-object v8, Lrws;->S:Lrws;

    .line 29
    .line 30
    sget-object v9, Lrws;->T:Lrws;

    .line 31
    .line 32
    check-cast v0, Landroid/content/res/Resources;

    .line 33
    .line 34
    move-object/from16 v10, p1

    .line 35
    .line 36
    invoke-static/range {v0 .. v10}, Lruv;->b(Landroid/content/res/Resources;Lrri;Lrws;Lrws;Lrws;Lrws;Lrws;Lrws;Lrws;Lrws;Landroid/util/SparseArray;)Lruv;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    if-eqz v0, :cond_13

    .line 41
    .line 42
    new-instance v11, Lrud;

    .line 43
    .line 44
    invoke-direct {v11, v0}, Lrud;-><init>(Lruv;)V

    .line 45
    .line 46
    .line 47
    return-object v11

    .line 48
    :cond_0
    move-object v1, v2

    .line 49
    iget-object v0, v0, Lrtv;->a:Ljava/lang/Object;

    .line 50
    .line 51
    sget-object v2, Lrws;->l:Lrws;

    .line 52
    .line 53
    sget-object v3, Lrws;->o:Lrws;

    .line 54
    .line 55
    sget-object v4, Lrws;->p:Lrws;

    .line 56
    .line 57
    sget-object v5, Lrws;->q:Lrws;

    .line 58
    .line 59
    sget-object v6, Lrws;->v:Lrws;

    .line 60
    .line 61
    sget-object v7, Lrws;->w:Lrws;

    .line 62
    .line 63
    sget-object v8, Lrws;->m:Lrws;

    .line 64
    .line 65
    sget-object v9, Lrws;->n:Lrws;

    .line 66
    .line 67
    check-cast v0, Landroid/content/res/Resources;

    .line 68
    .line 69
    move-object/from16 v10, p1

    .line 70
    .line 71
    invoke-static/range {v0 .. v10}, Lruv;->b(Landroid/content/res/Resources;Lrri;Lrws;Lrws;Lrws;Lrws;Lrws;Lrws;Lrws;Lrws;Landroid/util/SparseArray;)Lruv;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    if-eqz v0, :cond_13

    .line 76
    .line 77
    new-instance v11, Lrtx;

    .line 78
    .line 79
    invoke-direct {v11, v0, v12}, Lrtx;-><init>(Ljava/lang/Object;I)V

    .line 80
    .line 81
    .line 82
    return-object v11

    .line 83
    :cond_1
    move-object/from16 v10, p1

    .line 84
    .line 85
    sget-object v1, Lrws;->s:Lrws;

    .line 86
    .line 87
    invoke-static {v10, v1}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 88
    .line 89
    .line 90
    move-result-object v1

    .line 91
    const/4 v2, 0x0

    .line 92
    if-eqz v1, :cond_2

    .line 93
    .line 94
    iget-object v1, v1, Lrwr;->f:Ljava/lang/String;

    .line 95
    .line 96
    const-string v3, "rectangle"

    .line 97
    .line 98
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 99
    .line 100
    .line 101
    move-result v1

    .line 102
    if-eqz v1, :cond_2

    .line 103
    .line 104
    move v14, v12

    .line 105
    goto :goto_0

    .line 106
    :cond_2
    move v14, v2

    .line 107
    :goto_0
    iget-object v1, v0, Lrtv;->b:Ljava/lang/Object;

    .line 108
    .line 109
    sget-object v3, Lrws;->ab:Lrws;

    .line 110
    .line 111
    invoke-static {v10, v3}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 112
    .line 113
    .line 114
    move-result-object v3

    .line 115
    const/high16 v4, -0x40800000    # -1.0f

    .line 116
    .line 117
    if-nez v3, :cond_3

    .line 118
    .line 119
    move v3, v4

    .line 120
    goto :goto_1

    .line 121
    :cond_3
    iget-wide v5, v3, Lrwr;->j:D

    .line 122
    .line 123
    double-to-float v3, v5

    .line 124
    :goto_1
    check-cast v1, Landroid/content/res/Resources;

    .line 125
    .line 126
    invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 127
    .line 128
    .line 129
    move-result-object v5

    .line 130
    invoke-static {v12, v3, v5}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 131
    .line 132
    .line 133
    move-result v20

    .line 134
    sget-object v3, Lrws;->ac:Lrws;

    .line 135
    .line 136
    invoke-static {v10, v3}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 137
    .line 138
    .line 139
    move-result-object v3

    .line 140
    if-eqz v3, :cond_4

    .line 141
    .line 142
    iget-wide v3, v3, Lrwr;->j:D

    .line 143
    .line 144
    double-to-float v4, v3

    .line 145
    :cond_4
    invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 146
    .line 147
    .line 148
    move-result-object v3

    .line 149
    invoke-static {v12, v4, v3}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 150
    .line 151
    .line 152
    move-result v21

    .line 153
    const/4 v3, 0x0

    .line 154
    if-nez v14, :cond_5

    .line 155
    .line 156
    cmpg-float v4, v20, v3

    .line 157
    .line 158
    if-gez v4, :cond_5

    .line 159
    .line 160
    cmpg-float v4, v21, v3

    .line 161
    .line 162
    if-ltz v4, :cond_13

    .line 163
    .line 164
    :cond_5
    const/16 v4, 0x24

    .line 165
    .line 166
    invoke-virtual {v10, v4}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object v4

    .line 170
    check-cast v4, Lruk;

    .line 171
    .line 172
    sget-object v5, Lrws;->as:Lrws;

    .line 173
    .line 174
    invoke-static {v10, v5}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 175
    .line 176
    .line 177
    move-result-object v5

    .line 178
    const/high16 v6, 0x3f800000    # 1.0f

    .line 179
    .line 180
    if-nez v5, :cond_6

    .line 181
    .line 182
    move v5, v6

    .line 183
    goto :goto_2

    .line 184
    :cond_6
    iget-wide v7, v5, Lrwr;->j:D

    .line 185
    .line 186
    double-to-float v5, v7

    .line 187
    :goto_2
    invoke-static {v5}, Ljava/lang/Math;->round(F)I

    .line 188
    .line 189
    .line 190
    move-result v22

    .line 191
    new-instance v5, Landroid/graphics/Rect;

    .line 192
    .line 193
    invoke-direct {v5}, Landroid/graphics/Rect;-><init>()V

    .line 194
    .line 195
    .line 196
    sget-object v7, Lrws;->K:Lrws;

    .line 197
    .line 198
    invoke-static {v10, v7}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 199
    .line 200
    .line 201
    move-result-object v7

    .line 202
    if-nez v7, :cond_7

    .line 203
    .line 204
    move v7, v3

    .line 205
    goto :goto_3

    .line 206
    :cond_7
    iget-wide v7, v7, Lrwr;->j:D

    .line 207
    .line 208
    double-to-float v7, v7

    .line 209
    :goto_3
    invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 210
    .line 211
    .line 212
    move-result-object v8

    .line 213
    invoke-static {v12, v7, v8}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 214
    .line 215
    .line 216
    move-result v7

    .line 217
    float-to-int v7, v7

    .line 218
    iput v7, v5, Landroid/graphics/Rect;->left:I

    .line 219
    .line 220
    sget-object v7, Lrws;->L:Lrws;

    .line 221
    .line 222
    invoke-static {v10, v7}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 223
    .line 224
    .line 225
    move-result-object v7

    .line 226
    if-nez v7, :cond_8

    .line 227
    .line 228
    move v7, v3

    .line 229
    goto :goto_4

    .line 230
    :cond_8
    iget-wide v7, v7, Lrwr;->j:D

    .line 231
    .line 232
    double-to-float v7, v7

    .line 233
    :goto_4
    invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 234
    .line 235
    .line 236
    move-result-object v8

    .line 237
    invoke-static {v12, v7, v8}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 238
    .line 239
    .line 240
    move-result v7

    .line 241
    float-to-int v7, v7

    .line 242
    iput v7, v5, Landroid/graphics/Rect;->top:I

    .line 243
    .line 244
    sget-object v7, Lrws;->M:Lrws;

    .line 245
    .line 246
    invoke-static {v10, v7}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 247
    .line 248
    .line 249
    move-result-object v7

    .line 250
    if-nez v7, :cond_9

    .line 251
    .line 252
    move v7, v3

    .line 253
    goto :goto_5

    .line 254
    :cond_9
    iget-wide v7, v7, Lrwr;->j:D

    .line 255
    .line 256
    double-to-float v7, v7

    .line 257
    :goto_5
    invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 258
    .line 259
    .line 260
    move-result-object v8

    .line 261
    invoke-static {v12, v7, v8}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 262
    .line 263
    .line 264
    move-result v7

    .line 265
    float-to-int v7, v7

    .line 266
    iput v7, v5, Landroid/graphics/Rect;->right:I

    .line 267
    .line 268
    sget-object v7, Lrws;->N:Lrws;

    .line 269
    .line 270
    invoke-static {v10, v7}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 271
    .line 272
    .line 273
    move-result-object v7

    .line 274
    if-nez v7, :cond_a

    .line 275
    .line 276
    move v7, v3

    .line 277
    goto :goto_6

    .line 278
    :cond_a
    iget-wide v7, v7, Lrwr;->j:D

    .line 279
    .line 280
    double-to-float v7, v7

    .line 281
    :goto_6
    invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 282
    .line 283
    .line 284
    move-result-object v8

    .line 285
    invoke-static {v12, v7, v8}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 286
    .line 287
    .line 288
    move-result v7

    .line 289
    float-to-int v7, v7

    .line 290
    iput v7, v5, Landroid/graphics/Rect;->bottom:I

    .line 291
    .line 292
    new-instance v7, Landroid/graphics/RectF;

    .line 293
    .line 294
    invoke-direct {v7}, Landroid/graphics/RectF;-><init>()V

    .line 295
    .line 296
    .line 297
    sget-object v8, Lrws;->G:Lrws;

    .line 298
    .line 299
    invoke-static {v10, v8}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 300
    .line 301
    .line 302
    move-result-object v8

    .line 303
    if-nez v8, :cond_b

    .line 304
    .line 305
    move v8, v6

    .line 306
    goto :goto_7

    .line 307
    :cond_b
    iget-wide v8, v8, Lrwr;->j:D

    .line 308
    .line 309
    double-to-float v8, v8

    .line 310
    :goto_7
    iput v8, v7, Landroid/graphics/RectF;->left:F

    .line 311
    .line 312
    sget-object v8, Lrws;->H:Lrws;

    .line 313
    .line 314
    invoke-static {v10, v8}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 315
    .line 316
    .line 317
    move-result-object v8

    .line 318
    if-nez v8, :cond_c

    .line 319
    .line 320
    move v8, v6

    .line 321
    goto :goto_8

    .line 322
    :cond_c
    iget-wide v8, v8, Lrwr;->j:D

    .line 323
    .line 324
    double-to-float v8, v8

    .line 325
    :goto_8
    iput v8, v7, Landroid/graphics/RectF;->top:F

    .line 326
    .line 327
    sget-object v8, Lrws;->I:Lrws;

    .line 328
    .line 329
    invoke-static {v10, v8}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 330
    .line 331
    .line 332
    move-result-object v8

    .line 333
    if-nez v8, :cond_d

    .line 334
    .line 335
    move v8, v6

    .line 336
    goto :goto_9

    .line 337
    :cond_d
    iget-wide v8, v8, Lrwr;->j:D

    .line 338
    .line 339
    double-to-float v8, v8

    .line 340
    :goto_9
    iput v8, v7, Landroid/graphics/RectF;->right:F

    .line 341
    .line 342
    sget-object v8, Lrws;->J:Lrws;

    .line 343
    .line 344
    invoke-static {v10, v8}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 345
    .line 346
    .line 347
    move-result-object v8

    .line 348
    if-eqz v8, :cond_e

    .line 349
    .line 350
    iget-wide v8, v8, Lrwr;->j:D

    .line 351
    .line 352
    double-to-float v6, v8

    .line 353
    :cond_e
    iput v6, v7, Landroid/graphics/RectF;->bottom:F

    .line 354
    .line 355
    sget-object v6, Lrws;->O:Lrws;

    .line 356
    .line 357
    invoke-static {v10, v6}, Lrun;->d(Landroid/util/SparseArray;Lrws;)Z

    .line 358
    .line 359
    .line 360
    move-result v18

    .line 361
    sget-object v6, Lrws;->r:Lrws;

    .line 362
    .line 363
    invoke-static {v10, v6}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 364
    .line 365
    .line 366
    move-result-object v6

    .line 367
    if-nez v6, :cond_f

    .line 368
    .line 369
    move v6, v3

    .line 370
    goto :goto_a

    .line 371
    :cond_f
    iget-wide v8, v6, Lrwr;->j:D

    .line 372
    .line 373
    double-to-float v6, v8

    .line 374
    :goto_a
    invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 375
    .line 376
    .line 377
    move-result-object v1

    .line 378
    invoke-static {v12, v6, v1}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 379
    .line 380
    .line 381
    move-result v1

    .line 382
    cmpg-float v3, v1, v3

    .line 383
    .line 384
    if-gtz v3, :cond_10

    .line 385
    .line 386
    move/from16 v19, v2

    .line 387
    .line 388
    goto :goto_b

    .line 389
    :cond_10
    float-to-int v1, v1

    .line 390
    invoke-static {v12, v1}, Ljava/lang/Math;->max(II)I

    .line 391
    .line 392
    .line 393
    move-result v1

    .line 394
    move/from16 v19, v1

    .line 395
    .line 396
    :goto_b
    iget-object v0, v0, Lrtv;->a:Ljava/lang/Object;

    .line 397
    .line 398
    check-cast v0, Landroid/content/Context;

    .line 399
    .line 400
    invoke-static {v0}, Lrrh;->c(Landroid/content/Context;)Z

    .line 401
    .line 402
    .line 403
    move-result v0

    .line 404
    if-eqz v0, :cond_11

    .line 405
    .line 406
    sget-object v0, Lrws;->aq:Lrws;

    .line 407
    .line 408
    invoke-static {v10, v0}, Lrun;->d(Landroid/util/SparseArray;Lrws;)Z

    .line 409
    .line 410
    .line 411
    move-result v0

    .line 412
    if-eqz v0, :cond_11

    .line 413
    .line 414
    move/from16 v23, v12

    .line 415
    .line 416
    goto :goto_c

    .line 417
    :cond_11
    move/from16 v23, v2

    .line 418
    .line 419
    :goto_c
    sget-object v0, Lrws;->ar:Lrws;

    .line 420
    .line 421
    invoke-static {v10, v0}, Lrun;->d(Landroid/util/SparseArray;Lrws;)Z

    .line 422
    .line 423
    .line 424
    move-result v24

    .line 425
    if-lez v19, :cond_12

    .line 426
    .line 427
    if-eqz v4, :cond_12

    .line 428
    .line 429
    invoke-virtual {v4}, Lruk;->d()Lrwr;

    .line 430
    .line 431
    .line 432
    move-result-object v0

    .line 433
    if-nez v0, :cond_12

    .line 434
    .line 435
    new-array v0, v2, [Ljava/lang/Object;

    .line 436
    .line 437
    const-string v1, "No default color found"

    .line 438
    .line 439
    invoke-static {v1, v0}, Lrvl;->l(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 440
    .line 441
    .line 442
    :cond_12
    new-instance v13, Lrtw;

    .line 443
    .line 444
    sget-object v0, Lrtw;->a:Landroid/content/res/ColorStateList;

    .line 445
    .line 446
    invoke-static {v4, v0}, Lruk;->a(Lruk;Landroid/content/res/ColorStateList;)Landroid/content/res/ColorStateList;

    .line 447
    .line 448
    .line 449
    move-result-object v15

    .line 450
    move-object/from16 v16, v5

    .line 451
    .line 452
    move-object/from16 v17, v7

    .line 453
    .line 454
    invoke-direct/range {v13 .. v24}, Lrtw;-><init>(ILandroid/content/res/ColorStateList;Landroid/graphics/Rect;Landroid/graphics/RectF;ZIFFIZZ)V

    .line 455
    .line 456
    .line 457
    move-object v11, v13

    .line 458
    :cond_13
    return-object v11
.end method
