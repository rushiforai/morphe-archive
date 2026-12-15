.class public final synthetic Lpcy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnzf;


# instance fields
.field public final synthetic a:Lpdb;


# direct methods
.method public synthetic constructor <init>(Lpdb;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpcy;->a:Lpdb;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final z(Landroid/view/inputmethod/CursorAnchorInfo;)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v0, v0, Lpcy;->a:Lpdb;

    .line 6
    .line 7
    const/4 v2, 0x3

    .line 8
    invoke-static {v1, v2}, Lrfl;->E(Landroid/view/inputmethod/CursorAnchorInfo;I)Landroid/graphics/Rect;

    .line 9
    .line 10
    .line 11
    move-result-object v2

    .line 12
    iget-object v3, v0, Lpdb;->d:Landroid/content/Context;

    .line 13
    .line 14
    invoke-static {v3, v1}, Lrfl;->D(Landroid/content/Context;Landroid/view/inputmethod/CursorAnchorInfo;)Z

    .line 15
    .line 16
    .line 17
    move-result v3

    .line 18
    const/4 v4, 0x0

    .line 19
    if-nez v3, :cond_0

    .line 20
    .line 21
    iput-object v4, v0, Lpdb;->k:Landroid/graphics/Rect;

    .line 22
    .line 23
    return-void

    .line 24
    :cond_0
    iput-object v2, v0, Lpdb;->k:Landroid/graphics/Rect;

    .line 25
    .line 26
    invoke-virtual {v1}, Landroid/view/inputmethod/CursorAnchorInfo;->getMatrix()Landroid/graphics/Matrix;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    iput-object v2, v0, Lpdb;->l:Landroid/graphics/Matrix;

    .line 31
    .line 32
    new-instance v2, Landroid/graphics/RectF;

    .line 33
    .line 34
    invoke-virtual {v1}, Landroid/view/inputmethod/CursorAnchorInfo;->getInsertionMarkerBaseline()F

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    const/4 v5, 0x0

    .line 39
    invoke-direct {v2, v5, v5, v5, v3}, Landroid/graphics/RectF;-><init>(FFFF)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v1}, Landroid/view/inputmethod/CursorAnchorInfo;->getMatrix()Landroid/graphics/Matrix;

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    invoke-virtual {v3, v2}, Landroid/graphics/Matrix;->mapRect(Landroid/graphics/RectF;)Z

    .line 47
    .line 48
    .line 49
    iget v2, v2, Landroid/graphics/RectF;->bottom:F

    .line 50
    .line 51
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 52
    .line 53
    const/16 v6, 0x21

    .line 54
    .line 55
    const/4 v7, 0x1

    .line 56
    if-lt v3, v6, :cond_18

    .line 57
    .line 58
    invoke-static {v1}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/CursorAnchorInfo;)Landroid/view/inputmethod/EditorBoundsInfo;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    invoke-virtual {v1}, Landroid/view/inputmethod/CursorAnchorInfo;->getMatrix()Landroid/graphics/Matrix;

    .line 63
    .line 64
    .line 65
    move-result-object v6

    .line 66
    if-nez v3, :cond_1

    .line 67
    .line 68
    iget v3, v0, Lpdb;->p:I

    .line 69
    .line 70
    goto :goto_0

    .line 71
    :cond_1
    invoke-static {v3}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/EditorBoundsInfo;)Landroid/graphics/RectF;

    .line 72
    .line 73
    .line 74
    move-result-object v3

    .line 75
    if-nez v3, :cond_2

    .line 76
    .line 77
    iget v3, v0, Lpdb;->p:I

    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_2
    new-instance v8, Landroid/graphics/RectF;

    .line 81
    .line 82
    invoke-direct {v8}, Landroid/graphics/RectF;-><init>()V

    .line 83
    .line 84
    .line 85
    invoke-virtual {v6, v8, v3}, Landroid/graphics/Matrix;->mapRect(Landroid/graphics/RectF;Landroid/graphics/RectF;)Z

    .line 86
    .line 87
    .line 88
    iget v3, v8, Landroid/graphics/RectF;->right:F

    .line 89
    .line 90
    invoke-static {v3}, Ljava/lang/Math;->round(F)I

    .line 91
    .line 92
    .line 93
    move-result v3

    .line 94
    :goto_0
    iget v6, v0, Lpdb;->o:I

    .line 95
    .line 96
    if-eq v3, v6, :cond_3

    .line 97
    .line 98
    iput v3, v0, Lpdb;->o:I

    .line 99
    .line 100
    :cond_3
    invoke-virtual {v0}, Lpdb;->q()Z

    .line 101
    .line 102
    .line 103
    move-result v3

    .line 104
    if-eqz v3, :cond_17

    .line 105
    .line 106
    iget v3, v0, Lpdb;->o:I

    .line 107
    .line 108
    if-eqz v3, :cond_17

    .line 109
    .line 110
    iget-boolean v3, v0, Lpdb;->C:Z

    .line 111
    .line 112
    if-eqz v3, :cond_10

    .line 113
    .line 114
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/CursorAnchorInfo;)Landroid/view/inputmethod/TextAppearanceInfo;

    .line 115
    .line 116
    .line 117
    move-result-object v1

    .line 118
    if-eqz v1, :cond_10

    .line 119
    .line 120
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/view/inputmethod/TextAppearanceInfo;)F

    .line 121
    .line 122
    .line 123
    move-result v3

    .line 124
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/TextAppearanceInfo;)Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object v8

    .line 128
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/view/inputmethod/TextAppearanceInfo;)F

    .line 129
    .line 130
    .line 131
    move-result v9

    .line 132
    const/high16 v10, -0x40800000    # -1.0f

    .line 133
    .line 134
    cmpl-float v9, v9, v10

    .line 135
    .line 136
    if-eqz v9, :cond_10

    .line 137
    .line 138
    if-eqz v8, :cond_10

    .line 139
    .line 140
    invoke-static {v1, v4}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 141
    .line 142
    .line 143
    move-result v9

    .line 144
    if-eqz v9, :cond_4

    .line 145
    .line 146
    move-object v3, v4

    .line 147
    move/from16 p0, v5

    .line 148
    .line 149
    goto/16 :goto_4

    .line 150
    .line 151
    :cond_4
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/view/inputmethod/TextAppearanceInfo;)I

    .line 152
    .line 153
    .line 154
    move-result v9

    .line 155
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/view/inputmethod/TextAppearanceInfo;)I

    .line 156
    .line 157
    .line 158
    move-result v10

    .line 159
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/view/inputmethod/TextAppearanceInfo;)F

    .line 160
    .line 161
    .line 162
    move-result v11

    .line 163
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m$3(Landroid/view/inputmethod/TextAppearanceInfo;)F

    .line 164
    .line 165
    .line 166
    move-result v12

    .line 167
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m$4(Landroid/view/inputmethod/TextAppearanceInfo;)F

    .line 168
    .line 169
    .line 170
    move-result v13

    .line 171
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/view/inputmethod/TextAppearanceInfo;)Z

    .line 172
    .line 173
    .line 174
    move-result v14

    .line 175
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/TextAppearanceInfo;)Landroid/os/LocaleList;

    .line 176
    .line 177
    .line 178
    move-result-object v15

    .line 179
    move/from16 p0, v5

    .line 180
    .line 181
    iget-object v5, v0, Lpdb;->j:Landroid/widget/TextView;

    .line 182
    .line 183
    if-eqz v5, :cond_11

    .line 184
    .line 185
    invoke-virtual {v5}, Landroid/widget/TextView;->getPaint()Landroid/text/TextPaint;

    .line 186
    .line 187
    .line 188
    move-result-object v6

    .line 189
    invoke-virtual {v6}, Landroid/text/TextPaint;->getTextSize()F

    .line 190
    .line 191
    .line 192
    move-result v4

    .line 193
    invoke-static {v3, v4}, Ljava/lang/Float;->compare(FF)I

    .line 194
    .line 195
    .line 196
    move-result v4

    .line 197
    if-eqz v4, :cond_5

    .line 198
    .line 199
    invoke-virtual {v5}, Landroid/widget/TextView;->getPaint()Landroid/text/TextPaint;

    .line 200
    .line 201
    .line 202
    move-result-object v4

    .line 203
    invoke-virtual {v4, v3}, Landroid/text/TextPaint;->setTextSize(F)V

    .line 204
    .line 205
    .line 206
    :cond_5
    invoke-virtual {v6}, Landroid/text/TextPaint;->getTypeface()Landroid/graphics/Typeface;

    .line 207
    .line 208
    .line 209
    move-result-object v3

    .line 210
    if-eqz v3, :cond_b

    .line 211
    .line 212
    invoke-static {v3}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Typeface;)Ljava/lang/String;

    .line 213
    .line 214
    .line 215
    move-result-object v4

    .line 216
    invoke-virtual {v8, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 217
    .line 218
    .line 219
    move-result v4

    .line 220
    if-eqz v4, :cond_6

    .line 221
    .line 222
    invoke-virtual {v3}, Landroid/graphics/Typeface;->getStyle()I

    .line 223
    .line 224
    .line 225
    move-result v4

    .line 226
    if-ne v9, v4, :cond_6

    .line 227
    .line 228
    invoke-static {v3}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Typeface;)I

    .line 229
    .line 230
    .line 231
    move-result v3

    .line 232
    if-eq v10, v3, :cond_b

    .line 233
    .line 234
    :cond_6
    invoke-static {v8, v9}, Landroid/graphics/Typeface;->create(Ljava/lang/String;I)Landroid/graphics/Typeface;

    .line 235
    .line 236
    .line 237
    move-result-object v3

    .line 238
    if-ltz v10, :cond_8

    .line 239
    .line 240
    const/16 v4, 0x3e8

    .line 241
    .line 242
    invoke-static {v4, v10}, Ljava/lang/Math;->min(II)I

    .line 243
    .line 244
    .line 245
    move-result v4

    .line 246
    and-int/lit8 v8, v9, 0x2

    .line 247
    .line 248
    if-eqz v8, :cond_7

    .line 249
    .line 250
    move v8, v7

    .line 251
    goto :goto_1

    .line 252
    :cond_7
    const/4 v8, 0x0

    .line 253
    :goto_1
    invoke-static {v3, v4, v8}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Typeface;IZ)Landroid/graphics/Typeface;

    .line 254
    .line 255
    .line 256
    move-result-object v3

    .line 257
    invoke-virtual {v6, v3}, Landroid/text/TextPaint;->setTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;

    .line 258
    .line 259
    .line 260
    move-result-object v3

    .line 261
    :cond_8
    invoke-virtual {v3}, Landroid/graphics/Typeface;->getStyle()I

    .line 262
    .line 263
    .line 264
    move-result v4

    .line 265
    not-int v4, v4

    .line 266
    and-int/2addr v9, v4

    .line 267
    and-int/lit8 v4, v9, 0x1

    .line 268
    .line 269
    if-eqz v4, :cond_9

    .line 270
    .line 271
    invoke-virtual {v6, v7}, Landroid/text/TextPaint;->setFakeBoldText(Z)V

    .line 272
    .line 273
    .line 274
    :cond_9
    and-int/lit8 v9, v9, 0x2

    .line 275
    .line 276
    if-eqz v9, :cond_a

    .line 277
    .line 278
    const/high16 v4, -0x41800000    # -0.25f

    .line 279
    .line 280
    invoke-virtual {v6, v4}, Landroid/text/TextPaint;->setTextSkewX(F)V

    .line 281
    .line 282
    .line 283
    :cond_a
    invoke-virtual {v6, v3}, Landroid/text/TextPaint;->setTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;

    .line 284
    .line 285
    .line 286
    :cond_b
    invoke-virtual {v5}, Landroid/widget/TextView;->getShadowDx()F

    .line 287
    .line 288
    .line 289
    move-result v3

    .line 290
    invoke-static {v3, v11}, Ljava/lang/Float;->compare(FF)I

    .line 291
    .line 292
    .line 293
    move-result v3

    .line 294
    if-nez v3, :cond_c

    .line 295
    .line 296
    invoke-virtual {v5}, Landroid/widget/TextView;->getShadowDy()F

    .line 297
    .line 298
    .line 299
    move-result v3

    .line 300
    invoke-static {v3, v12}, Ljava/lang/Float;->compare(FF)I

    .line 301
    .line 302
    .line 303
    move-result v3

    .line 304
    if-nez v3, :cond_c

    .line 305
    .line 306
    invoke-virtual {v5}, Landroid/widget/TextView;->getShadowRadius()F

    .line 307
    .line 308
    .line 309
    move-result v3

    .line 310
    invoke-static {v3, v13}, Ljava/lang/Float;->compare(FF)I

    .line 311
    .line 312
    .line 313
    move-result v3

    .line 314
    if-eqz v3, :cond_d

    .line 315
    .line 316
    :cond_c
    const v3, -0x777778

    .line 317
    .line 318
    .line 319
    invoke-virtual {v5, v13, v11, v12, v3}, Landroid/widget/TextView;->setShadowLayer(FFFI)V

    .line 320
    .line 321
    .line 322
    :cond_d
    invoke-static {v5}, Lojg$$ExternalSyntheticApiModelOutline6;->m(Landroid/widget/TextView;)Z

    .line 323
    .line 324
    .line 325
    move-result v3

    .line 326
    if-eq v3, v14, :cond_e

    .line 327
    .line 328
    invoke-virtual {v5, v14}, Landroid/widget/TextView;->setAllCaps(Z)V

    .line 329
    .line 330
    .line 331
    :cond_e
    invoke-static {v5}, Lk$$ExternalSyntheticApiModelOutline0;->m(Landroid/widget/TextView;)Landroid/os/LocaleList;

    .line 332
    .line 333
    .line 334
    move-result-object v3

    .line 335
    invoke-static {v3, v15}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 336
    .line 337
    .line 338
    move-result v3

    .line 339
    if-nez v3, :cond_f

    .line 340
    .line 341
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/TextAppearanceInfo;)Landroid/os/LocaleList;

    .line 342
    .line 343
    .line 344
    move-result-object v3

    .line 345
    invoke-static {v5, v3}, Lk$$ExternalSyntheticApiModelOutline0;->m(Landroid/widget/TextView;Landroid/os/LocaleList;)V

    .line 346
    .line 347
    .line 348
    :cond_f
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/TextAppearanceInfo;)Z

    .line 349
    .line 350
    .line 351
    move-result v3

    .line 352
    invoke-virtual {v5, v3}, Landroid/widget/TextView;->setElegantTextHeight(Z)V

    .line 353
    .line 354
    .line 355
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/TextAppearanceInfo;)F

    .line 356
    .line 357
    .line 358
    move-result v3

    .line 359
    invoke-virtual {v5, v3}, Landroid/widget/TextView;->setLetterSpacing(F)V

    .line 360
    .line 361
    .line 362
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/view/inputmethod/TextAppearanceInfo;)Ljava/lang/String;

    .line 363
    .line 364
    .line 365
    move-result-object v3

    .line 366
    invoke-virtual {v5, v3}, Landroid/widget/TextView;->setFontFeatureSettings(Ljava/lang/String;)V

    .line 367
    .line 368
    .line 369
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m$5(Landroid/view/inputmethod/TextAppearanceInfo;)F

    .line 370
    .line 371
    .line 372
    move-result v3

    .line 373
    invoke-virtual {v5, v3}, Landroid/widget/TextView;->setTextScaleX(F)V

    .line 374
    .line 375
    .line 376
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/view/inputmethod/TextAppearanceInfo;)Ljava/lang/String;

    .line 377
    .line 378
    .line 379
    move-result-object v3

    .line 380
    invoke-static {v5, v3}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/widget/TextView;Ljava/lang/String;)Z

    .line 381
    .line 382
    .line 383
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/view/inputmethod/TextAppearanceInfo;)Z

    .line 384
    .line 385
    .line 386
    move-result v3

    .line 387
    invoke-static {v5, v3}, Lojg$$ExternalSyntheticApiModelOutline6;->m(Landroid/widget/TextView;Z)V

    .line 388
    .line 389
    .line 390
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m$4(Landroid/view/inputmethod/TextAppearanceInfo;)I

    .line 391
    .line 392
    .line 393
    move-result v3

    .line 394
    invoke-static {v5, v3}, Lan$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/widget/TextView;I)V

    .line 395
    .line 396
    .line 397
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m$5(Landroid/view/inputmethod/TextAppearanceInfo;)I

    .line 398
    .line 399
    .line 400
    move-result v1

    .line 401
    invoke-static {v5, v1}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/widget/TextView;I)V

    .line 402
    .line 403
    .line 404
    invoke-virtual {v0}, Lpdb;->f()V

    .line 405
    .line 406
    .line 407
    goto :goto_2

    .line 408
    :cond_10
    move/from16 p0, v5

    .line 409
    .line 410
    :cond_11
    iget v1, v0, Lpdb;->p:I

    .line 411
    .line 412
    if-eqz v1, :cond_16

    .line 413
    .line 414
    iget-object v1, v0, Lpdb;->j:Landroid/widget/TextView;

    .line 415
    .line 416
    if-nez v1, :cond_12

    .line 417
    .line 418
    :goto_2
    move v1, v7

    .line 419
    const/4 v3, 0x0

    .line 420
    goto :goto_6

    .line 421
    :cond_12
    invoke-virtual {v1}, Landroid/widget/TextView;->getTypeface()Landroid/graphics/Typeface;

    .line 422
    .line 423
    .line 424
    move-result-object v1

    .line 425
    iget-object v3, v0, Lpdb;->t:Landroid/graphics/Typeface;

    .line 426
    .line 427
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 428
    .line 429
    .line 430
    move-result v1

    .line 431
    if-nez v1, :cond_13

    .line 432
    .line 433
    iget-object v1, v0, Lpdb;->j:Landroid/widget/TextView;

    .line 434
    .line 435
    iget-object v3, v0, Lpdb;->t:Landroid/graphics/Typeface;

    .line 436
    .line 437
    invoke-virtual {v1, v3}, Landroid/widget/TextView;->setTypeface(Landroid/graphics/Typeface;)V

    .line 438
    .line 439
    .line 440
    move v1, v7

    .line 441
    goto :goto_3

    .line 442
    :cond_13
    const/4 v1, 0x0

    .line 443
    :goto_3
    iget v3, v0, Lpdb;->s:F

    .line 444
    .line 445
    cmpl-float v3, v3, p0

    .line 446
    .line 447
    if-lez v3, :cond_14

    .line 448
    .line 449
    iget-object v3, v0, Lpdb;->j:Landroid/widget/TextView;

    .line 450
    .line 451
    invoke-virtual {v3}, Landroid/widget/TextView;->getTextSize()F

    .line 452
    .line 453
    .line 454
    move-result v3

    .line 455
    iget v4, v0, Lpdb;->s:F

    .line 456
    .line 457
    invoke-static {v3, v4}, Ljava/lang/Float;->compare(FF)I

    .line 458
    .line 459
    .line 460
    move-result v3

    .line 461
    if-eqz v3, :cond_14

    .line 462
    .line 463
    iget-object v1, v0, Lpdb;->j:Landroid/widget/TextView;

    .line 464
    .line 465
    invoke-virtual {v1}, Landroid/widget/TextView;->getPaint()Landroid/text/TextPaint;

    .line 466
    .line 467
    .line 468
    move-result-object v1

    .line 469
    iget v3, v0, Lpdb;->s:F

    .line 470
    .line 471
    invoke-virtual {v1, v3}, Landroid/text/TextPaint;->setTextSize(F)V

    .line 472
    .line 473
    .line 474
    move v1, v7

    .line 475
    :cond_14
    const/4 v3, 0x0

    .line 476
    iput-object v3, v0, Lpdb;->D:Landroid/view/inputmethod/TextAppearanceInfo;

    .line 477
    .line 478
    if-eqz v1, :cond_15

    .line 479
    .line 480
    invoke-virtual {v0}, Lpdb;->f()V

    .line 481
    .line 482
    .line 483
    :cond_15
    :goto_4
    move v1, v7

    .line 484
    goto :goto_6

    .line 485
    :cond_16
    const/4 v3, 0x0

    .line 486
    goto :goto_5

    .line 487
    :cond_17
    move-object v3, v4

    .line 488
    move/from16 p0, v5

    .line 489
    .line 490
    :goto_5
    const/4 v1, 0x0

    .line 491
    :goto_6
    iput-boolean v1, v0, Lpdb;->f:Z

    .line 492
    .line 493
    if-nez v1, :cond_19

    .line 494
    .line 495
    const/4 v1, 0x0

    .line 496
    invoke-virtual {v0, v3, v1}, Lpdb;->r(Lozm;Z)Z

    .line 497
    .line 498
    .line 499
    goto :goto_7

    .line 500
    :cond_18
    move-object v3, v4

    .line 501
    move/from16 p0, v5

    .line 502
    .line 503
    :cond_19
    iput-boolean v7, v0, Lpdb;->m:Z

    .line 504
    .line 505
    iget-object v1, v0, Lpdb;->j:Landroid/widget/TextView;

    .line 506
    .line 507
    if-eqz v1, :cond_1e

    .line 508
    .line 509
    iget-object v1, v0, Lpdb;->n:Ljava/lang/CharSequence;

    .line 510
    .line 511
    if-eqz v1, :cond_1a

    .line 512
    .line 513
    invoke-virtual {v0, v1}, Lpdb;->k(Ljava/lang/CharSequence;)V

    .line 514
    .line 515
    .line 516
    iput-object v3, v0, Lpdb;->n:Ljava/lang/CharSequence;

    .line 517
    .line 518
    :cond_1a
    iget-object v1, v0, Lpdb;->k:Landroid/graphics/Rect;

    .line 519
    .line 520
    if-eqz v1, :cond_1c

    .line 521
    .line 522
    iget v1, v1, Landroid/graphics/Rect;->top:I

    .line 523
    .line 524
    iget-object v3, v0, Lpdb;->j:Landroid/widget/TextView;

    .line 525
    .line 526
    if-eqz v3, :cond_1b

    .line 527
    .line 528
    invoke-virtual {v3}, Landroid/widget/TextView;->getPaint()Landroid/text/TextPaint;

    .line 529
    .line 530
    .line 531
    move-result-object v3

    .line 532
    invoke-virtual {v3}, Landroid/text/TextPaint;->getFontMetrics()Landroid/graphics/Paint$FontMetrics;

    .line 533
    .line 534
    .line 535
    move-result-object v3

    .line 536
    cmpl-float v4, v2, p0

    .line 537
    .line 538
    if-lez v4, :cond_1b

    .line 539
    .line 540
    iget v1, v3, Landroid/graphics/Paint$FontMetrics;->top:F

    .line 541
    .line 542
    add-float/2addr v2, v1

    .line 543
    float-to-double v1, v2

    .line 544
    invoke-static {v1, v2}, Ljava/lang/Math;->floor(D)D

    .line 545
    .line 546
    .line 547
    move-result-wide v1

    .line 548
    double-to-int v1, v1

    .line 549
    :cond_1b
    iput v1, v0, Lpdb;->i:I

    .line 550
    .line 551
    :cond_1c
    iget-object v1, v0, Lpdb;->k:Landroid/graphics/Rect;

    .line 552
    .line 553
    if-eqz v1, :cond_1d

    .line 554
    .line 555
    iget-object v1, v0, Lpdb;->h:Landroid/view/View;

    .line 556
    .line 557
    if-eqz v1, :cond_1d

    .line 558
    .line 559
    iget-object v2, v0, Lpdb;->y:Lqxf;

    .line 560
    .line 561
    if-eqz v2, :cond_1d

    .line 562
    .line 563
    iget-object v3, v0, Lpdb;->x:Landroid/view/View;

    .line 564
    .line 565
    if-eqz v3, :cond_1d

    .line 566
    .line 567
    invoke-interface {v2, v1}, Lqxf;->A(Landroid/view/View;)Z

    .line 568
    .line 569
    .line 570
    move-result v1

    .line 571
    if-eqz v1, :cond_1d

    .line 572
    .line 573
    iget-object v3, v0, Lpdb;->h:Landroid/view/View;

    .line 574
    .line 575
    iget-object v4, v0, Lpdb;->x:Landroid/view/View;

    .line 576
    .line 577
    iget-object v1, v0, Lpdb;->k:Landroid/graphics/Rect;

    .line 578
    .line 579
    iget v6, v1, Landroid/graphics/Rect;->left:I

    .line 580
    .line 581
    iget v7, v0, Lpdb;->i:I

    .line 582
    .line 583
    const/16 v5, 0x400

    .line 584
    .line 585
    invoke-interface/range {v2 .. v7}, Lqxf;->E(Landroid/view/View;Landroid/view/View;III)V

    .line 586
    .line 587
    .line 588
    :cond_1d
    invoke-virtual {v0}, Lpdb;->p()V

    .line 589
    .line 590
    .line 591
    invoke-virtual {v0}, Lpdb;->o()V

    .line 592
    .line 593
    .line 594
    invoke-virtual {v0}, Lpdb;->e()V

    .line 595
    .line 596
    .line 597
    :cond_1e
    :goto_7
    return-void
.end method
