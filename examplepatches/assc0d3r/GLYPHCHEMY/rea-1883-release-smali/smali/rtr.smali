.class public final Lrtr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrux;


# instance fields
.field private final synthetic $cid:I

.field private final a:Landroid/content/res/Resources;


# direct methods
.method public constructor <init>(Landroid/content/res/Resources;I)V
    .locals 0

    .line 1
    iput p2, p0, Lrtr;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lrtr;->a:Landroid/content/res/Resources;

    .line 7
    .line 8
    return-void
.end method

.method private final b(Landroid/util/SparseArray;Lrws;F)F
    .locals 0

    .line 1
    invoke-static {p1, p2}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    iget-wide p1, p1, Lrwr;->j:D

    .line 8
    .line 9
    double-to-float p3, p1

    .line 10
    :cond_0
    iget-object p0, p0, Lrtr;->a:Landroid/content/res/Resources;

    .line 11
    .line 12
    invoke-virtual {p0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    const/4 p1, 0x1

    .line 17
    invoke-static {p1, p3, p0}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    return p0
.end method


# virtual methods
.method public final synthetic a(Landroid/util/SparseArray;)Lruw;
    .locals 14

    .line 1
    iget v0, p0, Lrtr;->$cid:I

    .line 2
    .line 3
    const/high16 v1, -0x40800000    # -1.0f

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    const/4 v4, 0x0

    .line 8
    if-eqz v0, :cond_11

    .line 9
    .line 10
    if-eq v0, v3, :cond_d

    .line 11
    .line 12
    const/4 v5, 0x2

    .line 13
    if-eq v0, v5, :cond_b

    .line 14
    .line 15
    const/4 v5, 0x3

    .line 16
    if-eq v0, v5, :cond_9

    .line 17
    .line 18
    sget-object v0, Lrws;->af:Lrws;

    .line 19
    .line 20
    invoke-static {p1, v0}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    if-nez v0, :cond_0

    .line 25
    .line 26
    move v0, v4

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    iget-wide v0, v0, Lrwr;->j:D

    .line 29
    .line 30
    double-to-float v0, v0

    .line 31
    :goto_0
    iget-object p0, p0, Lrtr;->a:Landroid/content/res/Resources;

    .line 32
    .line 33
    invoke-virtual {p0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    invoke-static {v3, v0, v1}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 38
    .line 39
    .line 40
    move-result v6

    .line 41
    sget-object v0, Lrws;->ag:Lrws;

    .line 42
    .line 43
    invoke-static {p1, v0}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    if-nez v0, :cond_1

    .line 48
    .line 49
    move v0, v4

    .line 50
    goto :goto_1

    .line 51
    :cond_1
    iget-wide v0, v0, Lrwr;->j:D

    .line 52
    .line 53
    double-to-float v0, v0

    .line 54
    :goto_1
    invoke-virtual {p0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    invoke-static {v3, v0, v1}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 59
    .line 60
    .line 61
    move-result v7

    .line 62
    sget-object v0, Lrws;->ah:Lrws;

    .line 63
    .line 64
    invoke-static {p1, v0}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    if-nez v0, :cond_2

    .line 69
    .line 70
    move v0, v4

    .line 71
    goto :goto_2

    .line 72
    :cond_2
    iget-wide v0, v0, Lrwr;->j:D

    .line 73
    .line 74
    double-to-float v0, v0

    .line 75
    :goto_2
    invoke-virtual {p0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 76
    .line 77
    .line 78
    move-result-object v1

    .line 79
    invoke-static {v3, v0, v1}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 80
    .line 81
    .line 82
    move-result v8

    .line 83
    sget-object v0, Lrws;->ai:Lrws;

    .line 84
    .line 85
    invoke-static {p1, v0}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    if-nez v0, :cond_3

    .line 90
    .line 91
    move v0, v4

    .line 92
    goto :goto_3

    .line 93
    :cond_3
    iget-wide v0, v0, Lrwr;->j:D

    .line 94
    .line 95
    double-to-float v0, v0

    .line 96
    :goto_3
    invoke-virtual {p0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    invoke-static {v3, v0, p0}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 101
    .line 102
    .line 103
    move-result v9

    .line 104
    sget-object p0, Lrws;->aj:Lrws;

    .line 105
    .line 106
    invoke-static {p1, p0}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    const/high16 v0, 0x3f800000    # 1.0f

    .line 111
    .line 112
    if-nez p0, :cond_4

    .line 113
    .line 114
    move v10, v0

    .line 115
    goto :goto_4

    .line 116
    :cond_4
    iget-wide v10, p0, Lrwr;->j:D

    .line 117
    .line 118
    double-to-float p0, v10

    .line 119
    move v10, p0

    .line 120
    :goto_4
    sget-object p0, Lrws;->ak:Lrws;

    .line 121
    .line 122
    invoke-static {p1, p0}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    if-nez p0, :cond_5

    .line 127
    .line 128
    move v11, v0

    .line 129
    goto :goto_5

    .line 130
    :cond_5
    iget-wide v11, p0, Lrwr;->j:D

    .line 131
    .line 132
    double-to-float p0, v11

    .line 133
    move v11, p0

    .line 134
    :goto_5
    sget-object p0, Lrws;->al:Lrws;

    .line 135
    .line 136
    invoke-static {p1, p0}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    if-nez p0, :cond_6

    .line 141
    .line 142
    move v12, v0

    .line 143
    goto :goto_6

    .line 144
    :cond_6
    iget-wide v12, p0, Lrwr;->j:D

    .line 145
    .line 146
    double-to-float p0, v12

    .line 147
    move v12, p0

    .line 148
    :goto_6
    sget-object p0, Lrws;->am:Lrws;

    .line 149
    .line 150
    invoke-static {p1, p0}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 151
    .line 152
    .line 153
    move-result-object p0

    .line 154
    if-nez p0, :cond_7

    .line 155
    .line 156
    move v13, v0

    .line 157
    goto :goto_7

    .line 158
    :cond_7
    iget-wide p0, p0, Lrwr;->j:D

    .line 159
    .line 160
    double-to-float p0, p0

    .line 161
    move v13, p0

    .line 162
    :goto_7
    cmpl-float p0, v6, v4

    .line 163
    .line 164
    if-nez p0, :cond_8

    .line 165
    .line 166
    cmpl-float p0, v7, v4

    .line 167
    .line 168
    if-nez p0, :cond_8

    .line 169
    .line 170
    cmpl-float p0, v8, v4

    .line 171
    .line 172
    if-nez p0, :cond_8

    .line 173
    .line 174
    cmpl-float p0, v9, v4

    .line 175
    .line 176
    if-nez p0, :cond_8

    .line 177
    .line 178
    cmpl-float p0, v10, v0

    .line 179
    .line 180
    if-nez p0, :cond_8

    .line 181
    .line 182
    cmpl-float p0, v11, v0

    .line 183
    .line 184
    if-nez p0, :cond_8

    .line 185
    .line 186
    cmpl-float p0, v12, v0

    .line 187
    .line 188
    if-nez p0, :cond_8

    .line 189
    .line 190
    cmpl-float p0, v13, v0

    .line 191
    .line 192
    if-eqz p0, :cond_17

    .line 193
    .line 194
    :cond_8
    new-instance v5, Lruo;

    .line 195
    .line 196
    invoke-direct/range {v5 .. v13}, Lruo;-><init>(FFFFFFFF)V

    .line 197
    .line 198
    .line 199
    move-object v2, v5

    .line 200
    return-object v2

    .line 201
    :cond_9
    sget-object v0, Lrws;->u:Lrws;

    .line 202
    .line 203
    invoke-static {p1, v0}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 204
    .line 205
    .line 206
    move-result-object p1

    .line 207
    if-eqz p1, :cond_a

    .line 208
    .line 209
    iget-wide v0, p1, Lrwr;->j:D

    .line 210
    .line 211
    double-to-float v1, v0

    .line 212
    :cond_a
    iget-object p0, p0, Lrtr;->a:Landroid/content/res/Resources;

    .line 213
    .line 214
    invoke-virtual {p0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 215
    .line 216
    .line 217
    move-result-object p0

    .line 218
    invoke-static {v3, v1, p0}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 219
    .line 220
    .line 221
    move-result p0

    .line 222
    cmpg-float p1, p0, v4

    .line 223
    .line 224
    if-ltz p1, :cond_17

    .line 225
    .line 226
    new-instance v2, Lrul;

    .line 227
    .line 228
    invoke-direct {v2, p0}, Lrul;-><init>(F)V

    .line 229
    .line 230
    .line 231
    return-object v2

    .line 232
    :cond_b
    sget-object v0, Lrws;->Z:Lrws;

    .line 233
    .line 234
    invoke-static {p1, v0}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 235
    .line 236
    .line 237
    move-result-object p1

    .line 238
    if-eqz p1, :cond_c

    .line 239
    .line 240
    iget-wide v0, p1, Lrwr;->j:D

    .line 241
    .line 242
    double-to-float v1, v0

    .line 243
    :cond_c
    iget-object p0, p0, Lrtr;->a:Landroid/content/res/Resources;

    .line 244
    .line 245
    invoke-virtual {p0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 246
    .line 247
    .line 248
    move-result-object p0

    .line 249
    invoke-static {v3, v1, p0}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 250
    .line 251
    .line 252
    move-result p0

    .line 253
    cmpg-float p1, p0, v4

    .line 254
    .line 255
    if-ltz p1, :cond_17

    .line 256
    .line 257
    new-instance v2, Lruc;

    .line 258
    .line 259
    invoke-direct {v2, p0}, Lruc;-><init>(F)V

    .line 260
    .line 261
    .line 262
    return-object v2

    .line 263
    :cond_d
    sget-object v0, Lrws;->t:Lrws;

    .line 264
    .line 265
    invoke-static {p1, v0}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 266
    .line 267
    .line 268
    move-result-object v0

    .line 269
    if-eqz v0, :cond_e

    .line 270
    .line 271
    iget-wide v0, v0, Lrwr;->j:D

    .line 272
    .line 273
    double-to-float v1, v0

    .line 274
    :cond_e
    sget-object v0, Lrws;->x:Lrws;

    .line 275
    .line 276
    invoke-direct {p0, p1, v0, v1}, Lrtr;->b(Landroid/util/SparseArray;Lrws;F)F

    .line 277
    .line 278
    .line 279
    move-result v0

    .line 280
    sget-object v5, Lrws;->y:Lrws;

    .line 281
    .line 282
    invoke-direct {p0, p1, v5, v1}, Lrtr;->b(Landroid/util/SparseArray;Lrws;F)F

    .line 283
    .line 284
    .line 285
    move-result v5

    .line 286
    sget-object v6, Lrws;->z:Lrws;

    .line 287
    .line 288
    invoke-direct {p0, p1, v6, v1}, Lrtr;->b(Landroid/util/SparseArray;Lrws;F)F

    .line 289
    .line 290
    .line 291
    move-result v6

    .line 292
    sget-object v7, Lrws;->A:Lrws;

    .line 293
    .line 294
    invoke-direct {p0, p1, v7, v1}, Lrtr;->b(Landroid/util/SparseArray;Lrws;F)F

    .line 295
    .line 296
    .line 297
    move-result v1

    .line 298
    cmpg-float v7, v0, v4

    .line 299
    .line 300
    if-gez v7, :cond_f

    .line 301
    .line 302
    cmpg-float v7, v5, v4

    .line 303
    .line 304
    if-gez v7, :cond_f

    .line 305
    .line 306
    cmpg-float v7, v6, v4

    .line 307
    .line 308
    if-gez v7, :cond_f

    .line 309
    .line 310
    cmpg-float v7, v1, v4

    .line 311
    .line 312
    if-ltz v7, :cond_17

    .line 313
    .line 314
    :cond_f
    new-instance v2, Lruq;

    .line 315
    .line 316
    invoke-static {v4, v0}, Ljava/lang/Math;->max(FF)F

    .line 317
    .line 318
    .line 319
    move-result v0

    .line 320
    invoke-static {v4, v5}, Ljava/lang/Math;->max(FF)F

    .line 321
    .line 322
    .line 323
    move-result v5

    .line 324
    invoke-static {v4, v1}, Ljava/lang/Math;->max(FF)F

    .line 325
    .line 326
    .line 327
    move-result v1

    .line 328
    invoke-static {v4, v6}, Ljava/lang/Math;->max(FF)F

    .line 329
    .line 330
    .line 331
    move-result v4

    .line 332
    invoke-direct {v2, v0, v5, v1, v4}, Lruq;-><init>(FFFF)V

    .line 333
    .line 334
    .line 335
    sget-object v0, Lrws;->au:Lrws;

    .line 336
    .line 337
    invoke-static {p1, v0}, Lrun;->d(Landroid/util/SparseArray;Lrws;)Z

    .line 338
    .line 339
    .line 340
    move-result p1

    .line 341
    if-eqz p1, :cond_10

    .line 342
    .line 343
    sget-object p1, Lrrh;->q:Lomh;

    .line 344
    .line 345
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 346
    .line 347
    .line 348
    move-result-object p1

    .line 349
    check-cast p1, Ljava/lang/Double;

    .line 350
    .line 351
    invoke-virtual {p1}, Ljava/lang/Double;->floatValue()F

    .line 352
    .line 353
    .line 354
    move-result p1

    .line 355
    iget-object p0, p0, Lrtr;->a:Landroid/content/res/Resources;

    .line 356
    .line 357
    new-instance v0, Lrtq;

    .line 358
    .line 359
    invoke-virtual {p0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 360
    .line 361
    .line 362
    move-result-object p0

    .line 363
    invoke-static {v3, p1, p0}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 364
    .line 365
    .line 366
    move-result p0

    .line 367
    invoke-virtual {v2, p0}, Lruq;->b(F)Lruq;

    .line 368
    .line 369
    .line 370
    move-result-object p0

    .line 371
    sget-object p1, Lrrh;->r:Lomh;

    .line 372
    .line 373
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 374
    .line 375
    .line 376
    move-result-object p1

    .line 377
    check-cast p1, Ljava/lang/Double;

    .line 378
    .line 379
    invoke-virtual {p1}, Ljava/lang/Double;->floatValue()F

    .line 380
    .line 381
    .line 382
    move-result p1

    .line 383
    sget-object v1, Lrrh;->s:Lomh;

    .line 384
    .line 385
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 386
    .line 387
    .line 388
    move-result-object v1

    .line 389
    check-cast v1, Ljava/lang/Double;

    .line 390
    .line 391
    invoke-virtual {v1}, Ljava/lang/Double;->floatValue()F

    .line 392
    .line 393
    .line 394
    move-result v1

    .line 395
    invoke-direct {v0, p0, p1, v1}, Lrtq;-><init>(Lruq;FF)V

    .line 396
    .line 397
    .line 398
    move-object v2, v0

    .line 399
    goto :goto_8

    .line 400
    :cond_10
    new-instance p0, Lrtq;

    .line 401
    .line 402
    invoke-direct {p0, v2}, Lrtq;-><init>(Lruq;)V

    .line 403
    .line 404
    .line 405
    move-object v2, p0

    .line 406
    goto :goto_8

    .line 407
    :cond_11
    const/16 v0, 0x1e

    .line 408
    .line 409
    invoke-virtual {p1, v0}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 410
    .line 411
    .line 412
    move-result-object v0

    .line 413
    check-cast v0, Lruk;

    .line 414
    .line 415
    sget-object v5, Lrws;->F:Lrws;

    .line 416
    .line 417
    invoke-static {p1, v5}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 418
    .line 419
    .line 420
    move-result-object p1

    .line 421
    if-eqz p1, :cond_12

    .line 422
    .line 423
    iget-wide v5, p1, Lrwr;->j:D

    .line 424
    .line 425
    double-to-float v1, v5

    .line 426
    :cond_12
    iget-object p0, p0, Lrtr;->a:Landroid/content/res/Resources;

    .line 427
    .line 428
    invoke-virtual {p0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 429
    .line 430
    .line 431
    move-result-object p0

    .line 432
    invoke-static {v3, v1, p0}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 433
    .line 434
    .line 435
    move-result p0

    .line 436
    cmpg-float p1, p0, v4

    .line 437
    .line 438
    if-gez p1, :cond_13

    .line 439
    .line 440
    if-eqz v0, :cond_17

    .line 441
    .line 442
    :cond_13
    cmpl-float v1, p0, v4

    .line 443
    .line 444
    const/4 v2, 0x0

    .line 445
    if-lez v1, :cond_15

    .line 446
    .line 447
    if-eqz v0, :cond_14

    .line 448
    .line 449
    invoke-virtual {v0}, Lruk;->d()Lrwr;

    .line 450
    .line 451
    .line 452
    move-result-object v1

    .line 453
    if-nez v1, :cond_15

    .line 454
    .line 455
    :cond_14
    new-array v1, v2, [Ljava/lang/Object;

    .line 456
    .line 457
    const-string v4, "No default color found"

    .line 458
    .line 459
    invoke-static {v4, v1}, Lrvl;->l(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 460
    .line 461
    .line 462
    :cond_15
    new-instance v1, Lrts;

    .line 463
    .line 464
    sget-object v4, Lruk;->g:Landroid/content/res/ColorStateList;

    .line 465
    .line 466
    invoke-static {v0, v4}, Lruk;->a(Lruk;Landroid/content/res/ColorStateList;)Landroid/content/res/ColorStateList;

    .line 467
    .line 468
    .line 469
    move-result-object v0

    .line 470
    if-lez p1, :cond_16

    .line 471
    .line 472
    float-to-int p0, p0

    .line 473
    invoke-static {v3, p0}, Ljava/lang/Math;->max(II)I

    .line 474
    .line 475
    .line 476
    move-result v2

    .line 477
    :cond_16
    invoke-direct {v1, v0, v2}, Lrts;-><init>(Landroid/content/res/ColorStateList;I)V

    .line 478
    .line 479
    .line 480
    move-object v2, v1

    .line 481
    :cond_17
    :goto_8
    return-object v2
.end method
