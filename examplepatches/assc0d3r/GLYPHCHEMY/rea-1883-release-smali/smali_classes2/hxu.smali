.class public final Lhxu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/text/method/TransformationMethod;


# instance fields
.field final synthetic a:Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;

.field private b:Z


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhxu;->a:Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final getTransformation(Ljava/lang/CharSequence;Landroid/view/View;)Ljava/lang/CharSequence;
    .locals 46

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Lhxu;->a:Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;

    .line 6
    .line 7
    iget-object v3, v2, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->d:Ljava/util/ArrayList;

    .line 8
    .line 9
    new-instance v4, Ljava/util/ArrayList;

    .line 10
    .line 11
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object v4, v2, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->d:Ljava/util/ArrayList;

    .line 15
    .line 16
    const/4 v4, 0x0

    .line 17
    iput v4, v2, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->g:I

    .line 18
    .line 19
    new-instance v5, Landroid/text/SpannableStringBuilder;

    .line 20
    .line 21
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v6

    .line 25
    invoke-direct {v5, v6}, Landroid/text/SpannableStringBuilder;-><init>(Ljava/lang/CharSequence;)V

    .line 26
    .line 27
    .line 28
    iget-object v6, v2, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->a:Lnij;

    .line 29
    .line 30
    invoke-virtual {v6}, Lnij;->d()V

    .line 31
    .line 32
    .line 33
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m$1()Landroid/icu/text/BreakIterator;

    .line 34
    .line 35
    .line 36
    move-result-object v7

    .line 37
    invoke-virtual {v2}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->getText()Ljava/lang/CharSequence;

    .line 38
    .line 39
    .line 40
    move-result-object v8

    .line 41
    invoke-interface {v8}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v8

    .line 45
    invoke-static {v7, v8}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    const/16 v8, -0xa

    .line 49
    .line 50
    :goto_0
    invoke-static {v7}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 51
    .line 52
    .line 53
    move-result v9

    .line 54
    const/4 v10, -0x1

    .line 55
    const/4 v11, 0x1

    .line 56
    if-eq v9, v10, :cond_1

    .line 57
    .line 58
    sub-int v8, v9, v8

    .line 59
    .line 60
    if-ne v8, v11, :cond_0

    .line 61
    .line 62
    invoke-static {v7, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;I)Z

    .line 63
    .line 64
    .line 65
    move-result v8

    .line 66
    if-eqz v8, :cond_0

    .line 67
    .line 68
    iget v8, v6, Lnij;->b:I

    .line 69
    .line 70
    add-int/lit8 v10, v8, -0x1

    .line 71
    .line 72
    invoke-virtual {v6, v8}, Lnij;->e(I)V

    .line 73
    .line 74
    .line 75
    iget-object v8, v6, Lnij;->a:[I

    .line 76
    .line 77
    aput v9, v8, v10

    .line 78
    .line 79
    goto :goto_1

    .line 80
    :cond_0
    invoke-virtual {v6, v9}, Lnij;->b(I)V

    .line 81
    .line 82
    .line 83
    :goto_1
    move v8, v9

    .line 84
    goto :goto_0

    .line 85
    :cond_1
    iget v7, v6, Lnij;->b:I

    .line 86
    .line 87
    move v8, v4

    .line 88
    move v9, v8

    .line 89
    :goto_2
    const/16 v10, 0x11

    .line 90
    .line 91
    if-ge v8, v7, :cond_3

    .line 92
    .line 93
    invoke-virtual {v6, v8}, Lnij;->a(I)I

    .line 94
    .line 95
    .line 96
    move-result v12

    .line 97
    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    .line 98
    .line 99
    .line 100
    move-result v13

    .line 101
    if-ge v8, v13, :cond_2

    .line 102
    .line 103
    invoke-virtual {v3, v8}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object v13

    .line 107
    check-cast v13, Lhxl;

    .line 108
    .line 109
    goto :goto_3

    .line 110
    :cond_2
    new-instance v13, Lhxl;

    .line 111
    .line 112
    invoke-direct {v13, v11}, Lhxl;-><init>(Z)V

    .line 113
    .line 114
    .line 115
    :goto_3
    invoke-virtual {v5, v13, v9, v12, v10}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 116
    .line 117
    .line 118
    iget-object v9, v2, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->d:Ljava/util/ArrayList;

    .line 119
    .line 120
    invoke-virtual {v9, v13}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 121
    .line 122
    .line 123
    add-int/lit8 v8, v8, 0x1

    .line 124
    .line 125
    move v9, v12

    .line 126
    goto :goto_2

    .line 127
    :cond_3
    iget-boolean v3, v0, Lhxu;->b:Z

    .line 128
    .line 129
    if-nez v3, :cond_5

    .line 130
    .line 131
    iput-boolean v11, v0, Lhxu;->b:Z

    .line 132
    .line 133
    sget-object v0, Lhwk;->an:Lomh;

    .line 134
    .line 135
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    check-cast v0, Ljava/lang/Boolean;

    .line 140
    .line 141
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 142
    .line 143
    .line 144
    move-result v0

    .line 145
    if-eqz v0, :cond_4

    .line 146
    .line 147
    iget-object v0, v2, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->d:Ljava/util/ArrayList;

    .line 148
    .line 149
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 150
    .line 151
    .line 152
    move-result v0

    .line 153
    goto :goto_4

    .line 154
    :cond_4
    move v0, v4

    .line 155
    :goto_4
    iput v0, v2, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->j:I

    .line 156
    .line 157
    :cond_5
    instance-of v0, v1, Landroid/text/Spanned;

    .line 158
    .line 159
    if-eqz v0, :cond_8

    .line 160
    .line 161
    move-object v0, v1

    .line 162
    check-cast v0, Landroid/text/Spanned;

    .line 163
    .line 164
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 165
    .line 166
    .line 167
    move-result v1

    .line 168
    const-class v3, Landroid/text/style/BackgroundColorSpan;

    .line 169
    .line 170
    invoke-interface {v0, v4, v1, v3}, Landroid/text/Spanned;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 171
    .line 172
    .line 173
    move-result-object v1

    .line 174
    check-cast v1, [Landroid/text/style/BackgroundColorSpan;

    .line 175
    .line 176
    array-length v3, v1

    .line 177
    move v8, v4

    .line 178
    :goto_5
    if-ge v8, v3, :cond_8

    .line 179
    .line 180
    aget-object v9, v1, v8

    .line 181
    .line 182
    invoke-interface {v0, v9}, Landroid/text/Spanned;->getSpanStart(Ljava/lang/Object;)I

    .line 183
    .line 184
    .line 185
    move-result v12

    .line 186
    invoke-interface {v0, v9}, Landroid/text/Spanned;->getSpanEnd(Ljava/lang/Object;)I

    .line 187
    .line 188
    .line 189
    move-result v13

    .line 190
    new-instance v14, Lhxl;

    .line 191
    .line 192
    invoke-direct {v14, v4}, Lhxl;-><init>(Z)V

    .line 193
    .line 194
    .line 195
    invoke-virtual {v5, v14, v12, v13, v10}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 196
    .line 197
    .line 198
    invoke-virtual {v9}, Landroid/text/style/BackgroundColorSpan;->getBackgroundColor()I

    .line 199
    .line 200
    .line 201
    move-result v9

    .line 202
    iput v9, v2, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->c:I

    .line 203
    .line 204
    move v9, v4

    .line 205
    :goto_6
    if-ge v9, v7, :cond_7

    .line 206
    .line 207
    invoke-virtual {v6, v9}, Lnij;->a(I)I

    .line 208
    .line 209
    .line 210
    move-result v12

    .line 211
    if-gt v13, v12, :cond_6

    .line 212
    .line 213
    iget-object v12, v2, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->e:Landroid/util/SparseArray;

    .line 214
    .line 215
    invoke-virtual {v12, v9, v14}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 216
    .line 217
    .line 218
    goto :goto_7

    .line 219
    :cond_6
    add-int/lit8 v9, v9, 0x1

    .line 220
    .line 221
    goto :goto_6

    .line 222
    :cond_7
    :goto_7
    add-int/lit8 v8, v8, 0x1

    .line 223
    .line 224
    goto :goto_5

    .line 225
    :cond_8
    iget-object v0, v2, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->f:Lhxw;

    .line 226
    .line 227
    if-eqz v0, :cond_a

    .line 228
    .line 229
    iget-boolean v0, v2, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->h:Z

    .line 230
    .line 231
    if-nez v0, :cond_a

    .line 232
    .line 233
    iget-boolean v0, v2, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->i:Z

    .line 234
    .line 235
    if-eqz v0, :cond_9

    .line 236
    .line 237
    const/16 v0, 0xf

    .line 238
    .line 239
    if-lt v7, v0, :cond_a

    .line 240
    .line 241
    :cond_9
    invoke-virtual {v2}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->u()V

    .line 242
    .line 243
    .line 244
    iget-object v0, v2, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->f:Lhxw;

    .line 245
    .line 246
    invoke-virtual {v0}, Lhxw;->d()V

    .line 247
    .line 248
    .line 249
    :cond_a
    iget-boolean v0, v2, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->h:Z

    .line 250
    .line 251
    if-eqz v0, :cond_21

    .line 252
    .line 253
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 254
    .line 255
    .line 256
    move-result-wide v0

    .line 257
    invoke-virtual {v2}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->getCurrentTextColor()I

    .line 258
    .line 259
    .line 260
    move-result v14

    .line 261
    invoke-virtual {v2}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->getHighlightColor()I

    .line 262
    .line 263
    .line 264
    move-result v13

    .line 265
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m()Z

    .line 266
    .line 267
    .line 268
    move-result v3

    .line 269
    if-eqz v3, :cond_c

    .line 270
    .line 271
    invoke-static {}, Lhmy;->a()Z

    .line 272
    .line 273
    .line 274
    move-result v3

    .line 275
    if-eqz v3, :cond_b

    .line 276
    .line 277
    sget-object v3, Lhmz;->g:Lomh;

    .line 278
    .line 279
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 280
    .line 281
    .line 282
    move-result-object v3

    .line 283
    check-cast v3, Ljava/lang/Double;

    .line 284
    .line 285
    invoke-virtual {v3}, Ljava/lang/Double;->doubleValue()D

    .line 286
    .line 287
    .line 288
    move-result-wide v15

    .line 289
    move-wide/from16 v23, v15

    .line 290
    .line 291
    goto :goto_8

    .line 292
    :cond_b
    const-wide/high16 v23, 0x3ff0000000000000L    # 1.0

    .line 293
    .line 294
    goto :goto_8

    .line 295
    :cond_c
    const-wide/16 v23, 0x0

    .line 296
    .line 297
    :goto_8
    const-wide/16 v15, 0x0

    .line 298
    .line 299
    move v3, v4

    .line 300
    move-wide v6, v15

    .line 301
    move-wide v8, v6

    .line 302
    const-wide/high16 p0, 0x3ff0000000000000L    # 1.0

    .line 303
    .line 304
    const-wide/16 v25, 0x0

    .line 305
    .line 306
    :goto_9
    iget-object v10, v2, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->d:Ljava/util/ArrayList;

    .line 307
    .line 308
    invoke-virtual {v10}, Ljava/util/ArrayList;->size()I

    .line 309
    .line 310
    .line 311
    move-result v10

    .line 312
    if-ge v3, v10, :cond_f

    .line 313
    .line 314
    iget-object v10, v2, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->d:Ljava/util/ArrayList;

    .line 315
    .line 316
    invoke-virtual {v10, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 317
    .line 318
    .line 319
    move-result-object v10

    .line 320
    check-cast v10, Lhxl;

    .line 321
    .line 322
    invoke-virtual {v10}, Lhxl;->c()Z

    .line 323
    .line 324
    .line 325
    move-result v12

    .line 326
    if-nez v12, :cond_d

    .line 327
    .line 328
    invoke-static {v6, v7, v0, v1}, Ljava/lang/Math;->max(JJ)J

    .line 329
    .line 330
    .line 331
    move-result-wide v18

    .line 332
    const-wide/high16 v6, 0x4079000000000000L    # 400.0

    .line 333
    .line 334
    mul-double v6, v6, v23

    .line 335
    .line 336
    double-to-int v6, v6

    .line 337
    int-to-long v6, v6

    .line 338
    add-long/2addr v6, v0

    .line 339
    invoke-static {v8, v9, v6, v7}, Ljava/lang/Math;->max(JJ)J

    .line 340
    .line 341
    .line 342
    move-result-wide v6

    .line 343
    const-wide v8, 0x4066800000000000L    # 180.0

    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    mul-double v8, v8, v23

    .line 349
    .line 350
    const/4 v12, 0x2

    .line 351
    new-array v12, v12, [Lhxr;

    .line 352
    .line 353
    new-instance v15, Lhxr;

    .line 354
    .line 355
    invoke-static {v13, v4}, Lbky;->d(II)I

    .line 356
    .line 357
    .line 358
    move-result v16

    .line 359
    double-to-int v8, v8

    .line 360
    int-to-long v8, v8

    .line 361
    sget-object v22, Lhxq;->a:Lhxq;

    .line 362
    .line 363
    move-wide/from16 v20, v8

    .line 364
    .line 365
    move/from16 v17, v13

    .line 366
    .line 367
    invoke-direct/range {v15 .. v22}, Lhxr;-><init>(IIJJLhxq;)V

    .line 368
    .line 369
    .line 370
    move-wide/from16 v8, v18

    .line 371
    .line 372
    move-object/from16 v19, v22

    .line 373
    .line 374
    aput-object v15, v12, v4

    .line 375
    .line 376
    const-wide v15, 0x4065600000000000L    # 171.0

    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    move/from16 p2, v11

    .line 382
    .line 383
    move-object/from16 v17, v12

    .line 384
    .line 385
    mul-double v11, v23, v15

    .line 386
    .line 387
    new-instance v15, Lhxr;

    .line 388
    .line 389
    double-to-int v11, v11

    .line 390
    int-to-long v11, v11

    .line 391
    move-wide/from16 v44, v11

    .line 392
    .line 393
    move-object v12, v15

    .line 394
    move-wide v15, v6

    .line 395
    move-object/from16 v6, v17

    .line 396
    .line 397
    move-wide/from16 v17, v44

    .line 398
    .line 399
    invoke-direct/range {v12 .. v19}, Lhxr;-><init>(IIJJLhxq;)V

    .line 400
    .line 401
    .line 402
    aput-object v12, v6, p2

    .line 403
    .line 404
    iput-object v6, v10, Lhxl;->a:[Lhxr;

    .line 405
    .line 406
    move-wide/from16 v18, v8

    .line 407
    .line 408
    move-wide v6, v15

    .line 409
    goto :goto_a

    .line 410
    :cond_d
    move/from16 p2, v11

    .line 411
    .line 412
    invoke-virtual {v10, v4}, Lhxl;->b(I)J

    .line 413
    .line 414
    .line 415
    move-result-wide v18

    .line 416
    move/from16 v6, p2

    .line 417
    .line 418
    invoke-virtual {v10, v6}, Lhxl;->b(I)J

    .line 419
    .line 420
    .line 421
    move-result-wide v7

    .line 422
    move-wide v6, v7

    .line 423
    :goto_a
    iget v8, v2, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->j:I

    .line 424
    .line 425
    if-lt v3, v8, :cond_e

    .line 426
    .line 427
    const-wide/high16 v8, 0x404e000000000000L    # 60.0

    .line 428
    .line 429
    mul-double v8, v8, v23

    .line 430
    .line 431
    double-to-long v8, v8

    .line 432
    add-long v18, v18, v8

    .line 433
    .line 434
    const-wide v8, 0x404c800000000000L    # 57.0

    .line 435
    .line 436
    .line 437
    .line 438
    .line 439
    mul-double v8, v8, v23

    .line 440
    .line 441
    double-to-long v8, v8

    .line 442
    add-long/2addr v6, v8

    .line 443
    :cond_e
    move-wide v8, v6

    .line 444
    move-wide/from16 v6, v18

    .line 445
    .line 446
    add-int/lit8 v3, v3, 0x1

    .line 447
    .line 448
    const/4 v11, 0x1

    .line 449
    goto/16 :goto_9

    .line 450
    .line 451
    :cond_f
    move v3, v4

    .line 452
    :goto_b
    iget-object v6, v2, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->e:Landroid/util/SparseArray;

    .line 453
    .line 454
    invoke-virtual {v6}, Landroid/util/SparseArray;->size()I

    .line 455
    .line 456
    .line 457
    move-result v7

    .line 458
    if-ge v3, v7, :cond_21

    .line 459
    .line 460
    invoke-virtual {v6, v3}, Landroid/util/SparseArray;->keyAt(I)I

    .line 461
    .line 462
    .line 463
    move-result v7

    .line 464
    invoke-virtual {v6, v3}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 465
    .line 466
    .line 467
    move-result-object v6

    .line 468
    check-cast v6, Lhxl;

    .line 469
    .line 470
    invoke-virtual {v6}, Lhxl;->c()Z

    .line 471
    .line 472
    .line 473
    move-result v8

    .line 474
    if-nez v8, :cond_20

    .line 475
    .line 476
    iget-object v8, v2, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->d:Ljava/util/ArrayList;

    .line 477
    .line 478
    invoke-virtual {v8, v7}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 479
    .line 480
    .line 481
    move-result-object v7

    .line 482
    check-cast v7, Lhxl;

    .line 483
    .line 484
    invoke-virtual {v7, v4}, Lhxl;->a(I)J

    .line 485
    .line 486
    .line 487
    move-result-wide v7

    .line 488
    const/4 v9, 0x1

    .line 489
    new-array v10, v9, [Lhxr;

    .line 490
    .line 491
    iget v13, v2, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->c:I

    .line 492
    .line 493
    invoke-static {v0, v1, v7, v8}, Ljava/lang/Math;->max(JJ)J

    .line 494
    .line 495
    .line 496
    move-result-wide v14

    .line 497
    new-instance v11, Lhxr;

    .line 498
    .line 499
    invoke-static {v13, v4}, Lbky;->d(II)I

    .line 500
    .line 501
    .line 502
    move-result v12

    .line 503
    sget-object v7, Lhxy;->a:Lvbh;

    .line 504
    .line 505
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m()Z

    .line 506
    .line 507
    .line 508
    move-result v7

    .line 509
    if-nez v7, :cond_10

    .line 510
    .line 511
    move-wide/from16 v29, v0

    .line 512
    .line 513
    move-object/from16 v24, v2

    .line 514
    .line 515
    move/from16 v41, v3

    .line 516
    .line 517
    move/from16 p2, v4

    .line 518
    .line 519
    move/from16 v0, p2

    .line 520
    .line 521
    move-object/from16 v19, v5

    .line 522
    .line 523
    move-object/from16 v23, v10

    .line 524
    .line 525
    goto/16 :goto_17

    .line 526
    .line 527
    :cond_10
    sget-object v7, Lhxy;->a:Lvbh;

    .line 528
    .line 529
    iget-object v7, v7, Lvbh;->b:Ljava/lang/Object;

    .line 530
    .line 531
    check-cast v7, Lbbd;

    .line 532
    .line 533
    invoke-virtual {v7}, Lbbd;->a()F

    .line 534
    .line 535
    .line 536
    move-result v8

    .line 537
    iget v7, v7, Lbbd;->c:F

    .line 538
    .line 539
    const/16 v16, 0x0

    .line 540
    .line 541
    cmpg-float v16, v7, v16

    .line 542
    .line 543
    if-nez v16, :cond_11

    .line 544
    .line 545
    const-wide v7, 0x8637bd05af6L

    .line 546
    .line 547
    .line 548
    .line 549
    .line 550
    move-wide/from16 v29, v0

    .line 551
    .line 552
    move-object/from16 v24, v2

    .line 553
    .line 554
    move/from16 v41, v3

    .line 555
    .line 556
    move/from16 p2, v4

    .line 557
    .line 558
    move-object/from16 v19, v5

    .line 559
    .line 560
    move-object/from16 v23, v10

    .line 561
    .line 562
    goto/16 :goto_16

    .line 563
    .line 564
    :cond_11
    move/from16 p2, v4

    .line 565
    .line 566
    move-object/from16 v19, v5

    .line 567
    .line 568
    float-to-double v4, v8

    .line 569
    float-to-double v7, v7

    .line 570
    add-double v16, v7, v7

    .line 571
    .line 572
    invoke-static {v4, v5}, Ljava/lang/Math;->sqrt(D)D

    .line 573
    .line 574
    .line 575
    move-result-wide v20

    .line 576
    move-object/from16 v23, v10

    .line 577
    .line 578
    mul-double v9, v16, v20

    .line 579
    .line 580
    mul-double v16, v9, v9

    .line 581
    .line 582
    const-wide/high16 v20, 0x4010000000000000L    # 4.0

    .line 583
    .line 584
    mul-double v4, v4, v20

    .line 585
    .line 586
    sub-double v16, v16, v4

    .line 587
    .line 588
    cmpg-double v4, v16, v25

    .line 589
    .line 590
    if-gez v4, :cond_12

    .line 591
    .line 592
    move-wide/from16 v20, v25

    .line 593
    .line 594
    goto :goto_c

    .line 595
    :cond_12
    invoke-static/range {v16 .. v17}, Ljava/lang/Math;->sqrt(D)D

    .line 596
    .line 597
    .line 598
    move-result-wide v20

    .line 599
    :goto_c
    if-gez v4, :cond_13

    .line 600
    .line 601
    invoke-static/range {v16 .. v17}, Ljava/lang/Math;->abs(D)D

    .line 602
    .line 603
    .line 604
    move-result-wide v4

    .line 605
    invoke-static {v4, v5}, Ljava/lang/Math;->sqrt(D)D

    .line 606
    .line 607
    .line 608
    move-result-wide v4

    .line 609
    goto :goto_d

    .line 610
    :cond_13
    move-wide/from16 v4, v25

    .line 611
    .line 612
    :goto_d
    neg-double v9, v9

    .line 613
    add-double v16, v9, v20

    .line 614
    .line 615
    sub-double v9, v9, v20

    .line 616
    .line 617
    const-wide/high16 v20, 0x3fe0000000000000L    # 0.5

    .line 618
    .line 619
    mul-double v16, v16, v20

    .line 620
    .line 621
    const-wide/high16 v27, 0x4059000000000000L    # 100.0

    .line 622
    .line 623
    move-wide/from16 v29, v0

    .line 624
    .line 625
    mul-double v0, v16, v27

    .line 626
    .line 627
    cmpl-double v18, v7, p0

    .line 628
    .line 629
    move-object/from16 v24, v2

    .line 630
    .line 631
    const-wide v31, 0x3f50624dd2f1a9fcL    # 0.001

    .line 632
    .line 633
    .line 634
    .line 635
    .line 636
    const-wide v33, 0x7fefffffffffffffL    # Double.MAX_VALUE

    .line 637
    .line 638
    .line 639
    .line 640
    .line 641
    const-wide/high16 v35, 0x7ff0000000000000L    # Double.POSITIVE_INFINITY

    .line 642
    .line 643
    const-wide v37, 0x7fffffffffffffffL

    .line 644
    .line 645
    .line 646
    .line 647
    .line 648
    const-wide/high16 v39, -0x4010000000000000L    # -1.0

    .line 649
    .line 650
    if-lez v18, :cond_18

    .line 651
    .line 652
    mul-double v9, v9, v20

    .line 653
    .line 654
    sub-double v4, v16, v9

    .line 655
    .line 656
    add-double v0, v0, v25

    .line 657
    .line 658
    div-double/2addr v0, v4

    .line 659
    sub-double v27, v27, v0

    .line 660
    .line 661
    div-double v7, p0, v27

    .line 662
    .line 663
    invoke-static {v7, v8}, Ljava/lang/Math;->abs(D)D

    .line 664
    .line 665
    .line 666
    move-result-wide v7

    .line 667
    invoke-static {v7, v8}, Ljava/lang/Math;->log(D)D

    .line 668
    .line 669
    .line 670
    move-result-wide v7

    .line 671
    div-double v7, v7, v16

    .line 672
    .line 673
    div-double v20, p0, v0

    .line 674
    .line 675
    invoke-static/range {v20 .. v21}, Ljava/lang/Math;->abs(D)D

    .line 676
    .line 677
    .line 678
    move-result-wide v20

    .line 679
    invoke-static/range {v20 .. v21}, Ljava/lang/Math;->log(D)D

    .line 680
    .line 681
    .line 682
    move-result-wide v20

    .line 683
    move/from16 v41, v3

    .line 684
    .line 685
    div-double v2, v20, v9

    .line 686
    .line 687
    invoke-static {v7, v8}, Ljava/lang/Double;->doubleToRawLongBits(D)J

    .line 688
    .line 689
    .line 690
    move-result-wide v20

    .line 691
    and-long v20, v20, v37

    .line 692
    .line 693
    cmp-long v20, v20, v35

    .line 694
    .line 695
    if-gez v20, :cond_14

    .line 696
    .line 697
    invoke-static {v2, v3}, Ljava/lang/Double;->doubleToRawLongBits(D)J

    .line 698
    .line 699
    .line 700
    move-result-wide v20

    .line 701
    and-long v20, v20, v37

    .line 702
    .line 703
    cmp-long v20, v20, v35

    .line 704
    .line 705
    if-gez v20, :cond_15

    .line 706
    .line 707
    invoke-static {v7, v8, v2, v3}, Ljava/lang/Math;->max(DD)D

    .line 708
    .line 709
    .line 710
    move-result-wide v7

    .line 711
    goto :goto_e

    .line 712
    :cond_14
    move-wide v7, v2

    .line 713
    :cond_15
    :goto_e
    mul-double v2, v0, v9

    .line 714
    .line 715
    mul-double v20, v27, v16

    .line 716
    .line 717
    move-wide/from16 v35, v2

    .line 718
    .line 719
    neg-double v2, v0

    .line 720
    mul-double/2addr v2, v9

    .line 721
    sub-double v37, v9, v16

    .line 722
    .line 723
    div-double v2, v20, v2

    .line 724
    .line 725
    invoke-static {v2, v3}, Ljava/lang/Math;->log(D)D

    .line 726
    .line 727
    .line 728
    move-result-wide v2

    .line 729
    div-double v2, v2, v37

    .line 730
    .line 731
    invoke-static {v2, v3}, Ljava/lang/Double;->isNaN(D)Z

    .line 732
    .line 733
    .line 734
    move-result v37

    .line 735
    if-nez v37, :cond_17

    .line 736
    .line 737
    cmpg-double v37, v2, v25

    .line 738
    .line 739
    if-lez v37, :cond_17

    .line 740
    .line 741
    cmpl-double v37, v2, v25

    .line 742
    .line 743
    if-lez v37, :cond_16

    .line 744
    .line 745
    mul-double v37, v16, v2

    .line 746
    .line 747
    invoke-static/range {v37 .. v38}, Ljava/lang/Math;->exp(D)D

    .line 748
    .line 749
    .line 750
    move-result-wide v37

    .line 751
    mul-double v37, v37, v27

    .line 752
    .line 753
    mul-double/2addr v2, v9

    .line 754
    invoke-static {v2, v3}, Ljava/lang/Math;->exp(D)D

    .line 755
    .line 756
    .line 757
    move-result-wide v2

    .line 758
    mul-double/2addr v2, v0

    .line 759
    add-double v2, v37, v2

    .line 760
    .line 761
    neg-double v2, v2

    .line 762
    cmpg-double v2, v2, p0

    .line 763
    .line 764
    if-gez v2, :cond_16

    .line 765
    .line 766
    cmpl-double v2, v0, v25

    .line 767
    .line 768
    if-lez v2, :cond_17

    .line 769
    .line 770
    cmpg-double v2, v27, v25

    .line 771
    .line 772
    if-gez v2, :cond_17

    .line 773
    .line 774
    move-wide/from16 v7, v25

    .line 775
    .line 776
    goto :goto_f

    .line 777
    :cond_16
    mul-double v2, v35, v9

    .line 778
    .line 779
    neg-double v2, v2

    .line 780
    mul-double v7, v20, v16

    .line 781
    .line 782
    div-double/2addr v2, v7

    .line 783
    invoke-static {v2, v3}, Ljava/lang/Math;->log(D)D

    .line 784
    .line 785
    .line 786
    move-result-wide v2

    .line 787
    div-double v7, v2, v4

    .line 788
    .line 789
    move-wide/from16 v39, p0

    .line 790
    .line 791
    :cond_17
    :goto_f
    mul-double v2, v16, v7

    .line 792
    .line 793
    invoke-static {v2, v3}, Ljava/lang/Math;->exp(D)D

    .line 794
    .line 795
    .line 796
    move-result-wide v2

    .line 797
    mul-double v2, v2, v20

    .line 798
    .line 799
    mul-double v4, v9, v7

    .line 800
    .line 801
    invoke-static {v4, v5}, Ljava/lang/Math;->exp(D)D

    .line 802
    .line 803
    .line 804
    move-result-wide v4

    .line 805
    mul-double v4, v4, v35

    .line 806
    .line 807
    add-double/2addr v2, v4

    .line 808
    invoke-static {v2, v3}, Ljava/lang/Math;->abs(D)D

    .line 809
    .line 810
    .line 811
    move-result-wide v2

    .line 812
    const-wide v4, 0x3f1a36e2eb1c432dL    # 1.0E-4

    .line 813
    .line 814
    .line 815
    .line 816
    .line 817
    cmpg-double v2, v2, v4

    .line 818
    .line 819
    if-ltz v2, :cond_1f

    .line 820
    .line 821
    move/from16 v2, p2

    .line 822
    .line 823
    :goto_10
    cmpl-double v3, v33, v31

    .line 824
    .line 825
    if-lez v3, :cond_1f

    .line 826
    .line 827
    const/16 v3, 0x64

    .line 828
    .line 829
    if-ge v2, v3, :cond_1f

    .line 830
    .line 831
    mul-double v3, v16, v7

    .line 832
    .line 833
    invoke-static {v3, v4}, Ljava/lang/Math;->exp(D)D

    .line 834
    .line 835
    .line 836
    move-result-wide v33

    .line 837
    mul-double v33, v33, v27

    .line 838
    .line 839
    mul-double v37, v9, v7

    .line 840
    .line 841
    invoke-static/range {v37 .. v38}, Ljava/lang/Math;->exp(D)D

    .line 842
    .line 843
    .line 844
    move-result-wide v42

    .line 845
    mul-double v42, v42, v0

    .line 846
    .line 847
    add-double v33, v33, v42

    .line 848
    .line 849
    add-double v33, v33, v39

    .line 850
    .line 851
    invoke-static {v3, v4}, Ljava/lang/Math;->exp(D)D

    .line 852
    .line 853
    .line 854
    move-result-wide v3

    .line 855
    mul-double v3, v3, v20

    .line 856
    .line 857
    invoke-static/range {v37 .. v38}, Ljava/lang/Math;->exp(D)D

    .line 858
    .line 859
    .line 860
    move-result-wide v37

    .line 861
    mul-double v37, v37, v35

    .line 862
    .line 863
    add-double v3, v3, v37

    .line 864
    .line 865
    div-double v33, v33, v3

    .line 866
    .line 867
    sub-double v3, v7, v33

    .line 868
    .line 869
    sub-double/2addr v7, v3

    .line 870
    invoke-static {v7, v8}, Ljava/lang/Math;->abs(D)D

    .line 871
    .line 872
    .line 873
    move-result-wide v33

    .line 874
    add-int/lit8 v2, v2, 0x1

    .line 875
    .line 876
    move-wide v7, v3

    .line 877
    goto :goto_10

    .line 878
    :cond_18
    move/from16 v41, v3

    .line 879
    .line 880
    neg-double v2, v0

    .line 881
    cmpg-double v7, v7, p0

    .line 882
    .line 883
    if-gez v7, :cond_19

    .line 884
    .line 885
    mul-double v4, v4, v20

    .line 886
    .line 887
    div-double/2addr v2, v4

    .line 888
    const-wide v0, 0x40c3880000000000L    # 10000.0

    .line 889
    .line 890
    .line 891
    .line 892
    .line 893
    mul-double/2addr v2, v2

    .line 894
    add-double/2addr v0, v2

    .line 895
    invoke-static {v0, v1}, Ljava/lang/Math;->sqrt(D)D

    .line 896
    .line 897
    .line 898
    move-result-wide v0

    .line 899
    div-double v0, p0, v0

    .line 900
    .line 901
    invoke-static {v0, v1}, Ljava/lang/Math;->log(D)D

    .line 902
    .line 903
    .line 904
    move-result-wide v0

    .line 905
    div-double v7, v0, v16

    .line 906
    .line 907
    goto/16 :goto_15

    .line 908
    .line 909
    :cond_19
    const-wide v4, -0x3fed944e444aaaebL    # -4.605170185988091

    .line 910
    .line 911
    .line 912
    .line 913
    .line 914
    div-double v4, v4, v16

    .line 915
    .line 916
    div-double v7, p0, v2

    .line 917
    .line 918
    invoke-static {v7, v8}, Ljava/lang/Math;->abs(D)D

    .line 919
    .line 920
    .line 921
    move-result-wide v7

    .line 922
    invoke-static {v7, v8}, Ljava/lang/Math;->log(D)D

    .line 923
    .line 924
    .line 925
    move-result-wide v7

    .line 926
    move/from16 v9, p2

    .line 927
    .line 928
    move-wide/from16 v20, v7

    .line 929
    .line 930
    :goto_11
    const/4 v10, 0x6

    .line 931
    if-ge v9, v10, :cond_1a

    .line 932
    .line 933
    div-double v20, v20, v16

    .line 934
    .line 935
    invoke-static/range {v20 .. v21}, Ljava/lang/Math;->abs(D)D

    .line 936
    .line 937
    .line 938
    move-result-wide v20

    .line 939
    invoke-static/range {v20 .. v21}, Ljava/lang/Math;->log(D)D

    .line 940
    .line 941
    .line 942
    move-result-wide v20

    .line 943
    sub-double v20, v7, v20

    .line 944
    .line 945
    add-int/lit8 v9, v9, 0x1

    .line 946
    .line 947
    goto :goto_11

    .line 948
    :cond_1a
    div-double v7, v20, v16

    .line 949
    .line 950
    invoke-static {v4, v5}, Ljava/lang/Double;->doubleToRawLongBits(D)J

    .line 951
    .line 952
    .line 953
    move-result-wide v9

    .line 954
    and-long v9, v9, v37

    .line 955
    .line 956
    cmp-long v9, v9, v35

    .line 957
    .line 958
    if-gez v9, :cond_1b

    .line 959
    .line 960
    invoke-static {v7, v8}, Ljava/lang/Double;->doubleToRawLongBits(D)J

    .line 961
    .line 962
    .line 963
    move-result-wide v9

    .line 964
    and-long v9, v9, v37

    .line 965
    .line 966
    cmp-long v9, v9, v35

    .line 967
    .line 968
    if-gez v9, :cond_1c

    .line 969
    .line 970
    invoke-static {v4, v5, v7, v8}, Ljava/lang/Math;->max(DD)D

    .line 971
    .line 972
    .line 973
    move-result-wide v4

    .line 974
    goto :goto_12

    .line 975
    :cond_1b
    move-wide v4, v7

    .line 976
    :cond_1c
    :goto_12
    add-double v7, v0, v2

    .line 977
    .line 978
    neg-double v7, v7

    .line 979
    mul-double v9, v16, v2

    .line 980
    .line 981
    div-double/2addr v7, v9

    .line 982
    mul-double v9, v16, v7

    .line 983
    .line 984
    invoke-static {v9, v10}, Ljava/lang/Math;->exp(D)D

    .line 985
    .line 986
    .line 987
    move-result-wide v20

    .line 988
    mul-double v20, v20, v27

    .line 989
    .line 990
    mul-double v35, v2, v7

    .line 991
    .line 992
    invoke-static {v9, v10}, Ljava/lang/Math;->exp(D)D

    .line 993
    .line 994
    .line 995
    move-result-wide v9

    .line 996
    mul-double v35, v35, v9

    .line 997
    .line 998
    invoke-static {v7, v8}, Ljava/lang/Double;->isNaN(D)Z

    .line 999
    .line 1000
    .line 1001
    move-result v9

    .line 1002
    if-nez v9, :cond_1e

    .line 1003
    .line 1004
    cmpg-double v9, v7, v25

    .line 1005
    .line 1006
    if-lez v9, :cond_1e

    .line 1007
    .line 1008
    cmpl-double v7, v7, v25

    .line 1009
    .line 1010
    if-lez v7, :cond_1d

    .line 1011
    .line 1012
    add-double v7, v20, v35

    .line 1013
    .line 1014
    neg-double v7, v7

    .line 1015
    cmpg-double v7, v7, p0

    .line 1016
    .line 1017
    if-gez v7, :cond_1d

    .line 1018
    .line 1019
    cmpg-double v7, v2, v25

    .line 1020
    .line 1021
    if-gez v7, :cond_1e

    .line 1022
    .line 1023
    move-wide/from16 v4, v25

    .line 1024
    .line 1025
    goto :goto_13

    .line 1026
    :cond_1d
    const-wide/high16 v4, 0x4000000000000000L    # 2.0

    .line 1027
    .line 1028
    div-double v4, v4, v16

    .line 1029
    .line 1030
    neg-double v4, v4

    .line 1031
    div-double v7, v27, v2

    .line 1032
    .line 1033
    sub-double/2addr v4, v7

    .line 1034
    move-wide/from16 v39, p0

    .line 1035
    .line 1036
    :cond_1e
    :goto_13
    move-wide v7, v4

    .line 1037
    move/from16 v4, p2

    .line 1038
    .line 1039
    :goto_14
    cmpl-double v5, v33, v31

    .line 1040
    .line 1041
    if-lez v5, :cond_1f

    .line 1042
    .line 1043
    const/16 v5, 0x64

    .line 1044
    .line 1045
    if-ge v4, v5, :cond_1f

    .line 1046
    .line 1047
    mul-double v9, v2, v7

    .line 1048
    .line 1049
    add-double v9, v27, v9

    .line 1050
    .line 1051
    mul-double v20, v16, v7

    .line 1052
    .line 1053
    invoke-static/range {v20 .. v21}, Ljava/lang/Math;->exp(D)D

    .line 1054
    .line 1055
    .line 1056
    move-result-wide v33

    .line 1057
    mul-double v9, v9, v33

    .line 1058
    .line 1059
    add-double v9, v9, v39

    .line 1060
    .line 1061
    add-double v33, v20, p0

    .line 1062
    .line 1063
    mul-double v33, v33, v2

    .line 1064
    .line 1065
    add-double v33, v33, v0

    .line 1066
    .line 1067
    invoke-static/range {v20 .. v21}, Ljava/lang/Math;->exp(D)D

    .line 1068
    .line 1069
    .line 1070
    move-result-wide v20

    .line 1071
    mul-double v33, v33, v20

    .line 1072
    .line 1073
    div-double v9, v9, v33

    .line 1074
    .line 1075
    sub-double v9, v7, v9

    .line 1076
    .line 1077
    sub-double/2addr v7, v9

    .line 1078
    invoke-static {v7, v8}, Ljava/lang/Math;->abs(D)D

    .line 1079
    .line 1080
    .line 1081
    move-result-wide v33

    .line 1082
    add-int/lit8 v4, v4, 0x1

    .line 1083
    .line 1084
    move-wide v7, v9

    .line 1085
    goto :goto_14

    .line 1086
    :cond_1f
    :goto_15
    const-wide v0, 0x408f400000000000L    # 1000.0

    .line 1087
    .line 1088
    .line 1089
    .line 1090
    .line 1091
    mul-double/2addr v7, v0

    .line 1092
    double-to-long v7, v7

    .line 1093
    :goto_16
    const-wide/32 v0, 0xf4240

    .line 1094
    .line 1095
    .line 1096
    mul-long/2addr v7, v0

    .line 1097
    div-long/2addr v7, v0

    .line 1098
    long-to-int v0, v7

    .line 1099
    :goto_17
    int-to-long v0, v0

    .line 1100
    sget-object v18, Lhxq;->b:Lhxq;

    .line 1101
    .line 1102
    move-wide/from16 v16, v0

    .line 1103
    .line 1104
    invoke-direct/range {v11 .. v18}, Lhxr;-><init>(IIJJLhxq;)V

    .line 1105
    .line 1106
    .line 1107
    aput-object v11, v23, p2

    .line 1108
    .line 1109
    move-object/from16 v0, v23

    .line 1110
    .line 1111
    iput-object v0, v6, Lhxl;->a:[Lhxr;

    .line 1112
    .line 1113
    goto :goto_18

    .line 1114
    :cond_20
    move-wide/from16 v29, v0

    .line 1115
    .line 1116
    move-object/from16 v24, v2

    .line 1117
    .line 1118
    move/from16 v41, v3

    .line 1119
    .line 1120
    move/from16 p2, v4

    .line 1121
    .line 1122
    move-object/from16 v19, v5

    .line 1123
    .line 1124
    :goto_18
    add-int/lit8 v3, v41, 0x1

    .line 1125
    .line 1126
    move/from16 v4, p2

    .line 1127
    .line 1128
    move-object/from16 v5, v19

    .line 1129
    .line 1130
    move-object/from16 v2, v24

    .line 1131
    .line 1132
    move-wide/from16 v0, v29

    .line 1133
    .line 1134
    goto/16 :goto_b

    .line 1135
    .line 1136
    :cond_21
    move-object/from16 v19, v5

    .line 1137
    .line 1138
    return-object v19
.end method

.method public final onFocusChanged(Landroid/view/View;Ljava/lang/CharSequence;ZILandroid/graphics/Rect;)V
    .locals 0

    .line 1
    return-void
.end method
