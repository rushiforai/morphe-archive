.class public final synthetic Lflv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/Choreographer$FrameCallback;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lflx;I)V
    .locals 0

    .line 1
    iput p2, p0, Lflv;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lflv;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Lflv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lflv;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ltrb;I)V
    .locals 0

    .line 13
    iput p2, p0, Lflv;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lflv;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final doFrame(J)V
    .locals 28

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-wide/from16 v1, p1

    .line 4
    .line 5
    iget v3, v0, Lflv;->$cid:I

    .line 6
    .line 7
    const-wide/32 v4, 0xf4240

    .line 8
    .line 9
    .line 10
    const/4 v6, 0x0

    .line 11
    const/4 v7, -0x1

    .line 12
    const/4 v10, 0x1

    .line 13
    const/4 v11, 0x0

    .line 14
    packed-switch v3, :pswitch_data_0

    .line 15
    .line 16
    .line 17
    iget-object v0, v0, Lflv;->a:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast v0, Ltvk;

    .line 20
    .line 21
    invoke-virtual {v0, v1, v2}, Ltvk;->a(J)V

    .line 22
    .line 23
    .line 24
    return-void

    .line 25
    :pswitch_0
    iget-object v0, v0, Lflv;->a:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast v0, Ltrb;

    .line 28
    .line 29
    iput-boolean v11, v0, Ltrb;->l:Z

    .line 30
    .line 31
    invoke-virtual {v0}, Ltrb;->g()V

    .line 32
    .line 33
    .line 34
    iget-object v1, v0, Ltrb;->k:Ljava/util/ArrayDeque;

    .line 35
    .line 36
    new-instance v2, Ljava/util/ArrayDeque;

    .line 37
    .line 38
    invoke-direct {v2, v1}, Ljava/util/ArrayDeque;-><init>(Ljava/util/Collection;)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v1}, Ljava/util/ArrayDeque;->clear()V

    .line 42
    .line 43
    .line 44
    new-instance v1, Lmta;

    .line 45
    .line 46
    const/16 v3, 0x14

    .line 47
    .line 48
    invoke-direct {v1, v3}, Lmta;-><init>(I)V

    .line 49
    .line 50
    .line 51
    invoke-static {v2, v1}, Lj$/lang/Iterable$-EL;->forEach(Ljava/lang/Iterable;Ljava/util/function/Consumer;)V

    .line 52
    .line 53
    .line 54
    iget-object v1, v0, Ltrb;->h:Lokq;

    .line 55
    .line 56
    if-eqz v1, :cond_23

    .line 57
    .line 58
    invoke-interface {v1}, Lokq;->c()I

    .line 59
    .line 60
    .line 61
    move-result v1

    .line 62
    if-lez v1, :cond_23

    .line 63
    .line 64
    iget-object v1, v0, Ltrb;->h:Lokq;

    .line 65
    .line 66
    iget-object v2, v0, Ltrb;->i:Landroid/view/View;

    .line 67
    .line 68
    if-eqz v2, :cond_0

    .line 69
    .line 70
    invoke-virtual {v0}, Ltrb;->h()Z

    .line 71
    .line 72
    .line 73
    move-result v2

    .line 74
    if-nez v2, :cond_0

    .line 75
    .line 76
    iget-object v2, v0, Ltrb;->i:Landroid/view/View;

    .line 77
    .line 78
    invoke-virtual {v2}, Landroid/view/View;->getMeasuredHeight()I

    .line 79
    .line 80
    .line 81
    move-result v11

    .line 82
    :cond_0
    invoke-interface {v1}, Lokq;->c()I

    .line 83
    .line 84
    .line 85
    move-result v2

    .line 86
    invoke-interface {v1}, Lokq;->b()I

    .line 87
    .line 88
    .line 89
    move-result v1

    .line 90
    sub-int/2addr v2, v1

    .line 91
    invoke-static {}, Ltsh;->u()I

    .line 92
    .line 93
    .line 94
    move-result v1

    .line 95
    iget v3, v0, Ltrb;->d:I

    .line 96
    .line 97
    sub-int/2addr v1, v3

    .line 98
    add-int/2addr v2, v11

    .line 99
    sub-int/2addr v1, v2

    .line 100
    if-lez v1, :cond_23

    .line 101
    .line 102
    invoke-virtual {v0}, Ltrb;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 103
    .line 104
    .line 105
    move-result-object v2

    .line 106
    if-nez v2, :cond_1

    .line 107
    .line 108
    new-instance v2, Landroid/view/ViewGroup$LayoutParams;

    .line 109
    .line 110
    iget v3, v0, Ltrb;->c:I

    .line 111
    .line 112
    invoke-direct {v2, v7, v3}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V

    .line 113
    .line 114
    .line 115
    invoke-virtual {v0, v2}, Ltrb;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 116
    .line 117
    .line 118
    :cond_1
    iput v1, v2, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 119
    .line 120
    iput-boolean v10, v0, Ltrb;->e:Z

    .line 121
    .line 122
    invoke-virtual {v0, v6}, Ltrb;->setTranslationY(F)V

    .line 123
    .line 124
    .line 125
    return-void

    .line 126
    :pswitch_1
    iget-object v0, v0, Lflv;->a:Ljava/lang/Object;

    .line 127
    .line 128
    check-cast v0, Lowa;

    .line 129
    .line 130
    iget-boolean v1, v0, Lowa;->b:Z

    .line 131
    .line 132
    if-eqz v1, :cond_2

    .line 133
    .line 134
    invoke-virtual {v0}, Lowa;->a()V

    .line 135
    .line 136
    .line 137
    :cond_2
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 138
    .line 139
    .line 140
    move-result-object v1

    .line 141
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 142
    .line 143
    .line 144
    move-result-wide v1

    .line 145
    iget-object v3, v0, Lowa;->a:Lowb;

    .line 146
    .line 147
    invoke-virtual {v3, v1, v2}, Lowb;->d(J)V

    .line 148
    .line 149
    .line 150
    invoke-virtual {v0}, Lowa;->invalidateSelf()V

    .line 151
    .line 152
    .line 153
    return-void

    .line 154
    :pswitch_2
    iget-object v0, v0, Lflv;->a:Ljava/lang/Object;

    .line 155
    .line 156
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;

    .line 157
    .line 158
    iget-boolean v1, v0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->o:Z

    .line 159
    .line 160
    if-eqz v1, :cond_23

    .line 161
    .line 162
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->d:Landroid/view/SurfaceView;

    .line 163
    .line 164
    if-eqz v1, :cond_23

    .line 165
    .line 166
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->i()V

    .line 167
    .line 168
    .line 169
    return-void

    .line 170
    :pswitch_3
    iget-object v0, v0, Lflv;->a:Ljava/lang/Object;

    .line 171
    .line 172
    check-cast v0, Lhxw;

    .line 173
    .line 174
    iget-boolean v3, v0, Lhxw;->f:Z

    .line 175
    .line 176
    if-eqz v3, :cond_23

    .line 177
    .line 178
    div-long/2addr v1, v4

    .line 179
    iput-wide v1, v0, Lhxw;->a:J

    .line 180
    .line 181
    iget v1, v0, Lhxw;->c:I

    .line 182
    .line 183
    if-gtz v1, :cond_3

    .line 184
    .line 185
    invoke-virtual {v0}, Lhxw;->a()V

    .line 186
    .line 187
    .line 188
    iget-wide v1, v0, Lhxw;->a:J

    .line 189
    .line 190
    iput-wide v1, v0, Lhxw;->d:J

    .line 191
    .line 192
    :cond_3
    invoke-virtual {v0}, Lhxw;->invalidateSelf()V

    .line 193
    .line 194
    .line 195
    iget-wide v1, v0, Lhxw;->a:J

    .line 196
    .line 197
    iget-object v3, v0, Lhxw;->e:Lhxv;

    .line 198
    .line 199
    iget v4, v0, Lhxw;->c:I

    .line 200
    .line 201
    add-int/2addr v4, v7

    .line 202
    invoke-interface {v3, v4}, Lhxv;->c(I)I

    .line 203
    .line 204
    .line 205
    move-result v3

    .line 206
    int-to-long v3, v3

    .line 207
    sub-long/2addr v1, v3

    .line 208
    iget-wide v3, v0, Lhxw;->b:J

    .line 209
    .line 210
    cmp-long v1, v1, v3

    .line 211
    .line 212
    if-ltz v1, :cond_4

    .line 213
    .line 214
    const-wide v1, 0x7fffffffffffffffL

    .line 215
    .line 216
    .line 217
    .line 218
    .line 219
    iput-wide v1, v0, Lhxw;->a:J

    .line 220
    .line 221
    invoke-virtual {v0}, Lhxw;->e()V

    .line 222
    .line 223
    .line 224
    return-void

    .line 225
    :cond_4
    invoke-virtual {v0}, Lhxw;->b()V

    .line 226
    .line 227
    .line 228
    return-void

    .line 229
    :pswitch_4
    iget-object v0, v0, Lflv;->a:Ljava/lang/Object;

    .line 230
    .line 231
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;

    .line 232
    .line 233
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->getWidth()I

    .line 234
    .line 235
    .line 236
    move-result v3

    .line 237
    if-eqz v3, :cond_10

    .line 238
    .line 239
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->getHeight()I

    .line 240
    .line 241
    .line 242
    move-result v3

    .line 243
    if-eqz v3, :cond_10

    .line 244
    .line 245
    div-long/2addr v1, v4

    .line 246
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->invalidate()V

    .line 247
    .line 248
    .line 249
    iget-object v3, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->b:Lnij;

    .line 250
    .line 251
    invoke-virtual {v3}, Lnij;->f()Z

    .line 252
    .line 253
    .line 254
    move-result v4

    .line 255
    if-eqz v4, :cond_8

    .line 256
    .line 257
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->getLayout()Landroid/text/Layout;

    .line 258
    .line 259
    .line 260
    move-result-object v4

    .line 261
    if-eqz v4, :cond_f

    .line 262
    .line 263
    invoke-virtual {v3}, Lnij;->d()V

    .line 264
    .line 265
    .line 266
    iget-object v5, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->a:Lnij;

    .line 267
    .line 268
    invoke-virtual {v5}, Lnij;->f()Z

    .line 269
    .line 270
    .line 271
    move-result v6

    .line 272
    if-nez v6, :cond_8

    .line 273
    .line 274
    iget v6, v5, Lnij;->b:I

    .line 275
    .line 276
    add-int/2addr v6, v7

    .line 277
    invoke-virtual {v5, v6}, Lnij;->a(I)I

    .line 278
    .line 279
    .line 280
    move-result v6

    .line 281
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->getExtendedPaddingTop()I

    .line 282
    .line 283
    .line 284
    move-result v12

    .line 285
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->getScrollY()I

    .line 286
    .line 287
    .line 288
    move-result v13

    .line 289
    sub-int/2addr v12, v13

    .line 290
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->getGravity()I

    .line 291
    .line 292
    .line 293
    move-result v13

    .line 294
    and-int/lit8 v14, v13, 0x70

    .line 295
    .line 296
    const/16 v15, 0x30

    .line 297
    .line 298
    if-eq v14, v15, :cond_6

    .line 299
    .line 300
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->getLayout()Landroid/text/Layout;

    .line 301
    .line 302
    .line 303
    move-result-object v14

    .line 304
    invoke-virtual {v14}, Landroid/text/Layout;->getHeight()I

    .line 305
    .line 306
    .line 307
    move-result v14

    .line 308
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->getHeight()I

    .line 309
    .line 310
    .line 311
    move-result v15

    .line 312
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->getExtendedPaddingTop()I

    .line 313
    .line 314
    .line 315
    move-result v16

    .line 316
    sub-int v15, v15, v16

    .line 317
    .line 318
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->getExtendedPaddingBottom()I

    .line 319
    .line 320
    .line 321
    move-result v16

    .line 322
    sub-int v15, v15, v16

    .line 323
    .line 324
    sub-int/2addr v15, v14

    .line 325
    const/16 v14, 0x10

    .line 326
    .line 327
    and-int/2addr v13, v14

    .line 328
    if-ne v13, v14, :cond_5

    .line 329
    .line 330
    div-int/lit8 v15, v15, 0x2

    .line 331
    .line 332
    :cond_5
    add-int/2addr v12, v15

    .line 333
    :cond_6
    invoke-virtual {v4}, Landroid/text/Layout;->getLineCount()I

    .line 334
    .line 335
    .line 336
    move-result v13

    .line 337
    iget v5, v5, Lnij;->b:I

    .line 338
    .line 339
    invoke-static {v4, v10, v6}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->e(Landroid/text/Layout;II)I

    .line 340
    .line 341
    .line 342
    move-result v14

    .line 343
    invoke-virtual {v0, v11}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->f(I)I

    .line 344
    .line 345
    .line 346
    move-result v15

    .line 347
    move/from16 v16, v7

    .line 348
    .line 349
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->getHeight()I

    .line 350
    .line 351
    .line 352
    move-result v7

    .line 353
    invoke-virtual {v3, v11}, Lnij;->b(I)V

    .line 354
    .line 355
    .line 356
    move v8, v11

    .line 357
    move v9, v8

    .line 358
    const-wide/16 v17, 0x0

    .line 359
    .line 360
    :goto_0
    if-ge v8, v13, :cond_9

    .line 361
    .line 362
    if-ge v9, v5, :cond_9

    .line 363
    .line 364
    if-ge v15, v14, :cond_7

    .line 365
    .line 366
    add-int/lit8 v9, v9, 0x1

    .line 367
    .line 368
    invoke-virtual {v0, v9}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->f(I)I

    .line 369
    .line 370
    .line 371
    move-result v15

    .line 372
    goto :goto_1

    .line 373
    :cond_7
    add-int/lit8 v14, v8, 0x1

    .line 374
    .line 375
    invoke-virtual {v4, v14}, Landroid/text/Layout;->getLineTop(I)I

    .line 376
    .line 377
    .line 378
    move-result v19

    .line 379
    add-int v10, v12, v19

    .line 380
    .line 381
    if-ge v10, v7, :cond_9

    .line 382
    .line 383
    invoke-virtual {v3, v9}, Lnij;->b(I)V

    .line 384
    .line 385
    .line 386
    add-int/lit8 v8, v8, 0x2

    .line 387
    .line 388
    invoke-static {v4, v8, v6}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->e(Landroid/text/Layout;II)I

    .line 389
    .line 390
    .line 391
    move-result v8

    .line 392
    move/from16 v27, v14

    .line 393
    .line 394
    move v14, v8

    .line 395
    move/from16 v8, v27

    .line 396
    .line 397
    :goto_1
    goto :goto_0

    .line 398
    :cond_8
    move/from16 v16, v7

    .line 399
    .line 400
    const-wide/16 v17, 0x0

    .line 401
    .line 402
    :cond_9
    iget-object v3, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->d:Ljava/util/ArrayList;

    .line 403
    .line 404
    invoke-virtual {v3}, Ljava/util/ArrayList;->isEmpty()Z

    .line 405
    .line 406
    .line 407
    move-result v3

    .line 408
    if-nez v3, :cond_f

    .line 409
    .line 410
    iget-object v3, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->d:Ljava/util/ArrayList;

    .line 411
    .line 412
    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    .line 413
    .line 414
    .line 415
    move-result v3

    .line 416
    iget-object v4, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->d:Ljava/util/ArrayList;

    .line 417
    .line 418
    add-int/lit8 v5, v3, -0x1

    .line 419
    .line 420
    invoke-virtual {v4, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 421
    .line 422
    .line 423
    move-result-object v4

    .line 424
    check-cast v4, Lhxl;

    .line 425
    .line 426
    iget-object v5, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->e:Landroid/util/SparseArray;

    .line 427
    .line 428
    invoke-virtual {v5}, Landroid/util/SparseArray;->size()I

    .line 429
    .line 430
    .line 431
    move-result v6

    .line 432
    if-nez v6, :cond_a

    .line 433
    .line 434
    move-wide/from16 v8, v17

    .line 435
    .line 436
    goto :goto_2

    .line 437
    :cond_a
    invoke-virtual {v5}, Landroid/util/SparseArray;->size()I

    .line 438
    .line 439
    .line 440
    move-result v6

    .line 441
    add-int/lit8 v6, v6, -0x1

    .line 442
    .line 443
    invoke-virtual {v5, v6}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 444
    .line 445
    .line 446
    move-result-object v6

    .line 447
    check-cast v6, Lhxl;

    .line 448
    .line 449
    invoke-virtual {v6, v11}, Lhxl;->a(I)J

    .line 450
    .line 451
    .line 452
    move-result-wide v8

    .line 453
    :goto_2
    iget v6, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->g:I

    .line 454
    .line 455
    :goto_3
    if-ge v6, v3, :cond_c

    .line 456
    .line 457
    add-int/lit8 v7, v6, 0x1

    .line 458
    .line 459
    iget-object v10, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->d:Ljava/util/ArrayList;

    .line 460
    .line 461
    invoke-virtual {v10, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 462
    .line 463
    .line 464
    move-result-object v6

    .line 465
    check-cast v6, Lhxl;

    .line 466
    .line 467
    invoke-virtual {v6, v1, v2}, Lhxl;->d(J)Z

    .line 468
    .line 469
    .line 470
    move-result v6

    .line 471
    if-eqz v6, :cond_b

    .line 472
    .line 473
    iput v7, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->g:I

    .line 474
    .line 475
    :cond_b
    move v6, v7

    .line 476
    goto :goto_3

    .line 477
    :cond_c
    move v3, v11

    .line 478
    :goto_4
    invoke-virtual {v5}, Landroid/util/SparseArray;->size()I

    .line 479
    .line 480
    .line 481
    move-result v6

    .line 482
    if-ge v3, v6, :cond_d

    .line 483
    .line 484
    invoke-virtual {v5, v3}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 485
    .line 486
    .line 487
    move-result-object v6

    .line 488
    check-cast v6, Lhxl;

    .line 489
    .line 490
    invoke-virtual {v6, v1, v2}, Lhxl;->d(J)Z

    .line 491
    .line 492
    .line 493
    add-int/lit8 v3, v3, 0x1

    .line 494
    .line 495
    goto :goto_4

    .line 496
    :cond_d
    iget-boolean v3, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->i:Z

    .line 497
    .line 498
    if-nez v3, :cond_e

    .line 499
    .line 500
    invoke-virtual {v4, v11}, Lhxl;->a(I)J

    .line 501
    .line 502
    .line 503
    move-result-wide v5

    .line 504
    cmp-long v3, v1, v5

    .line 505
    .line 506
    if-lez v3, :cond_e

    .line 507
    .line 508
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->q()V

    .line 509
    .line 510
    .line 511
    :cond_e
    iget-boolean v3, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->i:Z

    .line 512
    .line 513
    if-nez v3, :cond_f

    .line 514
    .line 515
    const/4 v3, 0x1

    .line 516
    invoke-virtual {v4, v3}, Lhxl;->a(I)J

    .line 517
    .line 518
    .line 519
    move-result-wide v3

    .line 520
    cmp-long v3, v1, v3

    .line 521
    .line 522
    if-lez v3, :cond_f

    .line 523
    .line 524
    cmp-long v1, v1, v8

    .line 525
    .line 526
    if-lez v1, :cond_f

    .line 527
    .line 528
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->p()V

    .line 529
    .line 530
    .line 531
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->p()V

    .line 532
    .line 533
    .line 534
    return-void

    .line 535
    :cond_f
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->o()V

    .line 536
    .line 537
    .line 538
    return-void

    .line 539
    :cond_10
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/FadeInTextView;->o()V

    .line 540
    .line 541
    .line 542
    return-void

    .line 543
    :pswitch_5
    iget-object v0, v0, Lflv;->a:Ljava/lang/Object;

    .line 544
    .line 545
    invoke-static {}, Landroid/view/animation/AnimationUtils;->currentAnimationTimeMillis()J

    .line 546
    .line 547
    .line 548
    move-result-wide v1

    .line 549
    check-cast v0, Lhpb;

    .line 550
    .line 551
    invoke-virtual {v0, v1, v2}, Lhpb;->a(J)Landroid/graphics/LinearGradient;

    .line 552
    .line 553
    .line 554
    move-result-object v3

    .line 555
    iget-object v4, v0, Lhpb;->a:Landroid/graphics/Paint;

    .line 556
    .line 557
    invoke-virtual {v4, v3}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 558
    .line 559
    .line 560
    invoke-virtual {v0}, Lhpb;->invalidateSelf()V

    .line 561
    .line 562
    .line 563
    iget-wide v3, v0, Lhpb;->d:J

    .line 564
    .line 565
    cmp-long v5, v1, v3

    .line 566
    .line 567
    if-lez v5, :cond_11

    .line 568
    .line 569
    const-wide/16 v5, 0x190

    .line 570
    .line 571
    add-long/2addr v3, v5

    .line 572
    cmp-long v3, v1, v3

    .line 573
    .line 574
    if-ltz v3, :cond_12

    .line 575
    .line 576
    :cond_11
    iget-wide v3, v0, Lhpb;->e:J

    .line 577
    .line 578
    const-wide/16 v5, 0x50

    .line 579
    .line 580
    add-long/2addr v5, v3

    .line 581
    cmp-long v3, v1, v3

    .line 582
    .line 583
    if-lez v3, :cond_13

    .line 584
    .line 585
    cmp-long v3, v1, v5

    .line 586
    .line 587
    if-gez v3, :cond_13

    .line 588
    .line 589
    :cond_12
    invoke-virtual {v0}, Lhpb;->isVisible()Z

    .line 590
    .line 591
    .line 592
    move-result v1

    .line 593
    if-eqz v1, :cond_23

    .line 594
    .line 595
    invoke-virtual {v0}, Lhpb;->b()V

    .line 596
    .line 597
    .line 598
    return-void

    .line 599
    :cond_13
    cmp-long v1, v1, v5

    .line 600
    .line 601
    if-ltz v1, :cond_23

    .line 602
    .line 603
    iget-object v0, v0, Lhpb;->f:Ljava/lang/Runnable;

    .line 604
    .line 605
    if-eqz v0, :cond_23

    .line 606
    .line 607
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 608
    .line 609
    .line 610
    return-void

    .line 611
    :pswitch_6
    iget-object v0, v0, Lflv;->a:Ljava/lang/Object;

    .line 612
    .line 613
    move-object v1, v0

    .line 614
    check-cast v1, Lggw;

    .line 615
    .line 616
    iget-object v1, v1, Lggw;->f:Landroid/view/SurfaceView;

    .line 617
    .line 618
    if-eqz v1, :cond_23

    .line 619
    .line 620
    invoke-static {v1}, Lrns;->s(Landroid/view/SurfaceView;)Lrns;

    .line 621
    .line 622
    .line 623
    move-result-object v1

    .line 624
    if-eqz v1, :cond_14

    .line 625
    .line 626
    :try_start_0
    check-cast v0, Lggw;

    .line 627
    .line 628
    iget-object v0, v0, Lggw;->g:Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;

    .line 629
    .line 630
    if-eqz v0, :cond_14

    .line 631
    .line 632
    iget-object v2, v1, Lrns;->a:Landroid/graphics/Canvas;

    .line 633
    .line 634
    invoke-virtual {v0, v2}, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->a(Landroid/graphics/Canvas;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 635
    .line 636
    .line 637
    goto :goto_6

    .line 638
    :catchall_0
    move-exception v0

    .line 639
    move-object v2, v0

    .line 640
    :try_start_1
    invoke-virtual {v1}, Lrns;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 641
    .line 642
    .line 643
    goto :goto_5

    .line 644
    :catchall_1
    move-exception v0

    .line 645
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 646
    .line 647
    .line 648
    :goto_5
    throw v2

    .line 649
    :cond_14
    :goto_6
    if-eqz v1, :cond_23

    .line 650
    .line 651
    invoke-virtual {v1}, Lrns;->close()V

    .line 652
    .line 653
    .line 654
    return-void

    .line 655
    :pswitch_7
    iget-object v0, v0, Lflv;->a:Ljava/lang/Object;

    .line 656
    .line 657
    check-cast v0, Lfly;

    .line 658
    .line 659
    iget-boolean v1, v0, Lfly;->b:Z

    .line 660
    .line 661
    if-eqz v1, :cond_15

    .line 662
    .line 663
    invoke-virtual {v0}, Lfly;->a()V

    .line 664
    .line 665
    .line 666
    :cond_15
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 667
    .line 668
    .line 669
    move-result-object v1

    .line 670
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 671
    .line 672
    .line 673
    move-result-wide v1

    .line 674
    iget-object v3, v0, Lfly;->a:Lowb;

    .line 675
    .line 676
    invoke-virtual {v3, v1, v2}, Lowb;->d(J)V

    .line 677
    .line 678
    .line 679
    invoke-virtual {v0}, Lfly;->invalidateSelf()V

    .line 680
    .line 681
    .line 682
    return-void

    .line 683
    :pswitch_8
    const-wide/16 v17, 0x0

    .line 684
    .line 685
    iget-object v0, v0, Lflv;->a:Ljava/lang/Object;

    .line 686
    .line 687
    check-cast v0, Lflx;

    .line 688
    .line 689
    iget-wide v1, v0, Lflx;->f:J

    .line 690
    .line 691
    cmp-long v1, v1, v17

    .line 692
    .line 693
    if-lez v1, :cond_16

    .line 694
    .line 695
    iget-object v1, v0, Lflx;->q:Landroid/view/Choreographer$FrameCallback;

    .line 696
    .line 697
    invoke-static {}, Landroid/view/Choreographer;->getInstance()Landroid/view/Choreographer;

    .line 698
    .line 699
    .line 700
    move-result-object v2

    .line 701
    invoke-virtual {v2, v1}, Landroid/view/Choreographer;->postFrameCallback(Landroid/view/Choreographer$FrameCallback;)V

    .line 702
    .line 703
    .line 704
    :cond_16
    invoke-static {}, Landroid/view/animation/AnimationUtils;->currentAnimationTimeMillis()J

    .line 705
    .line 706
    .line 707
    move-result-wide v1

    .line 708
    iget-wide v3, v0, Lflx;->f:J

    .line 709
    .line 710
    sub-long v20, v1, v3

    .line 711
    .line 712
    iget-boolean v5, v0, Lflx;->h:Z

    .line 713
    .line 714
    const-wide/16 v7, 0x14d

    .line 715
    .line 716
    const-wide/16 v9, -0x1

    .line 717
    .line 718
    const/high16 v12, 0x3f000000    # 0.5f

    .line 719
    .line 720
    if-eqz v5, :cond_17

    .line 721
    .line 722
    iget v1, v0, Lflx;->e:I

    .line 723
    .line 724
    int-to-float v1, v1

    .line 725
    mul-float v24, v1, v12

    .line 726
    .line 727
    const/16 v25, 0x0

    .line 728
    .line 729
    const/16 v26, 0x0

    .line 730
    .line 731
    const-wide/16 v22, 0x14d

    .line 732
    .line 733
    invoke-static/range {v20 .. v26}, Lflx;->b(JJFFLbax;)F

    .line 734
    .line 735
    .line 736
    move-result v1

    .line 737
    iput v1, v0, Lflx;->m:F

    .line 738
    .line 739
    iget v1, v0, Lflx;->e:I

    .line 740
    .line 741
    int-to-float v1, v1

    .line 742
    mul-float v24, v1, v12

    .line 743
    .line 744
    move/from16 v25, v1

    .line 745
    .line 746
    invoke-static/range {v20 .. v26}, Lflx;->b(JJFFLbax;)F

    .line 747
    .line 748
    .line 749
    move-result v1

    .line 750
    iput v1, v0, Lflx;->n:F

    .line 751
    .line 752
    cmp-long v1, v20, v7

    .line 753
    .line 754
    if-lez v1, :cond_1c

    .line 755
    .line 756
    iput-boolean v11, v0, Lflx;->h:Z

    .line 757
    .line 758
    iput-wide v9, v0, Lflx;->f:J

    .line 759
    .line 760
    goto/16 :goto_7

    .line 761
    .line 762
    :cond_17
    iget-boolean v5, v0, Lflx;->i:Z

    .line 763
    .line 764
    if-eqz v5, :cond_18

    .line 765
    .line 766
    const/high16 v25, 0x3f000000    # 0.5f

    .line 767
    .line 768
    const/16 v26, 0x0

    .line 769
    .line 770
    const-wide/16 v22, 0x14d

    .line 771
    .line 772
    const/high16 v24, 0x3e800000    # 0.25f

    .line 773
    .line 774
    invoke-static/range {v20 .. v26}, Lflx;->b(JJFFLbax;)F

    .line 775
    .line 776
    .line 777
    move-result v1

    .line 778
    iget v2, v0, Lflx;->e:I

    .line 779
    .line 780
    int-to-float v2, v2

    .line 781
    mul-float/2addr v1, v2

    .line 782
    iput v1, v0, Lflx;->m:F

    .line 783
    .line 784
    const/high16 v24, 0x3f400000    # 0.75f

    .line 785
    .line 786
    invoke-static/range {v20 .. v26}, Lflx;->b(JJFFLbax;)F

    .line 787
    .line 788
    .line 789
    move-result v1

    .line 790
    iget v2, v0, Lflx;->e:I

    .line 791
    .line 792
    int-to-float v2, v2

    .line 793
    mul-float/2addr v1, v2

    .line 794
    iput v1, v0, Lflx;->n:F

    .line 795
    .line 796
    cmp-long v1, v20, v7

    .line 797
    .line 798
    if-lez v1, :cond_1c

    .line 799
    .line 800
    iput-wide v9, v0, Lflx;->f:J

    .line 801
    .line 802
    iget-object v1, v0, Lflx;->p:Ljava/lang/Runnable;

    .line 803
    .line 804
    if-eqz v1, :cond_1c

    .line 805
    .line 806
    invoke-interface {v1}, Ljava/lang/Runnable;->run()V

    .line 807
    .line 808
    .line 809
    invoke-static {v0}, Lflx;->c(Lflx;)V

    .line 810
    .line 811
    .line 812
    goto/16 :goto_7

    .line 813
    .line 814
    :cond_18
    iget-boolean v5, v0, Lflx;->j:Z

    .line 815
    .line 816
    if-eqz v5, :cond_19

    .line 817
    .line 818
    const/16 v25, 0x0

    .line 819
    .line 820
    const/16 v26, 0x0

    .line 821
    .line 822
    const-wide/16 v22, 0xa6

    .line 823
    .line 824
    const/high16 v24, 0x3f800000    # 1.0f

    .line 825
    .line 826
    invoke-static/range {v20 .. v26}, Lflx;->b(JJFFLbax;)F

    .line 827
    .line 828
    .line 829
    move-result v1

    .line 830
    iput v1, v0, Lflx;->o:F

    .line 831
    .line 832
    const-wide/16 v1, 0xa6

    .line 833
    .line 834
    cmp-long v1, v20, v1

    .line 835
    .line 836
    if-lez v1, :cond_1c

    .line 837
    .line 838
    iput-wide v9, v0, Lflx;->f:J

    .line 839
    .line 840
    iget-object v1, v0, Lflx;->p:Ljava/lang/Runnable;

    .line 841
    .line 842
    if-eqz v1, :cond_1c

    .line 843
    .line 844
    invoke-interface {v1}, Ljava/lang/Runnable;->run()V

    .line 845
    .line 846
    .line 847
    invoke-static {v0}, Lflx;->c(Lflx;)V

    .line 848
    .line 849
    .line 850
    goto :goto_7

    .line 851
    :cond_19
    cmp-long v5, v3, v17

    .line 852
    .line 853
    if-lez v5, :cond_1c

    .line 854
    .line 855
    const-wide/16 v7, 0x1046

    .line 856
    .line 857
    cmp-long v5, v20, v7

    .line 858
    .line 859
    if-ltz v5, :cond_1a

    .line 860
    .line 861
    const-wide/16 v7, 0xbb8

    .line 862
    .line 863
    add-long/2addr v3, v7

    .line 864
    iput-wide v3, v0, Lflx;->f:J

    .line 865
    .line 866
    sub-long v20, v1, v3

    .line 867
    .line 868
    :cond_1a
    move-wide/from16 v1, v20

    .line 869
    .line 870
    iget v3, v0, Lflx;->m:F

    .line 871
    .line 872
    iget v4, v0, Lflx;->n:F

    .line 873
    .line 874
    add-float/2addr v3, v4

    .line 875
    sget-object v4, Lflx;->a:[J

    .line 876
    .line 877
    sget-object v5, Lflx;->b:[F

    .line 878
    .line 879
    sget-object v7, Lflx;->d:[Lbax;

    .line 880
    .line 881
    invoke-static {v1, v2, v4, v5, v7}, Lflx;->a(J[J[F[Lbax;)F

    .line 882
    .line 883
    .line 884
    move-result v5

    .line 885
    iget v8, v0, Lflx;->e:I

    .line 886
    .line 887
    int-to-float v8, v8

    .line 888
    mul-float/2addr v5, v8

    .line 889
    iput v5, v0, Lflx;->m:F

    .line 890
    .line 891
    sget-object v5, Lflx;->c:[F

    .line 892
    .line 893
    invoke-static {v1, v2, v4, v5, v7}, Lflx;->a(J[J[F[Lbax;)F

    .line 894
    .line 895
    .line 896
    move-result v1

    .line 897
    iget v2, v0, Lflx;->e:I

    .line 898
    .line 899
    int-to-float v2, v2

    .line 900
    mul-float/2addr v1, v2

    .line 901
    iput v1, v0, Lflx;->n:F

    .line 902
    .line 903
    iget v4, v0, Lflx;->m:F

    .line 904
    .line 905
    add-float/2addr v4, v1

    .line 906
    mul-float/2addr v2, v12

    .line 907
    iget-boolean v1, v0, Lflx;->k:Z

    .line 908
    .line 909
    if-eqz v1, :cond_1c

    .line 910
    .line 911
    const/high16 v1, 0x40000000    # 2.0f

    .line 912
    .line 913
    div-float/2addr v4, v1

    .line 914
    cmpl-float v5, v4, v2

    .line 915
    .line 916
    if-eqz v5, :cond_1b

    .line 917
    .line 918
    div-float/2addr v3, v1

    .line 919
    sub-float/2addr v3, v2

    .line 920
    sub-float/2addr v4, v2

    .line 921
    mul-float/2addr v3, v4

    .line 922
    cmpg-float v1, v3, v6

    .line 923
    .line 924
    if-gez v1, :cond_1c

    .line 925
    .line 926
    :cond_1b
    const/4 v3, 0x1

    .line 927
    iput-boolean v3, v0, Lflx;->i:Z

    .line 928
    .line 929
    invoke-static {}, Landroid/view/animation/AnimationUtils;->currentAnimationTimeMillis()J

    .line 930
    .line 931
    .line 932
    move-result-wide v1

    .line 933
    iput-wide v1, v0, Lflx;->f:J

    .line 934
    .line 935
    iput-boolean v11, v0, Lflx;->k:Z

    .line 936
    .line 937
    :cond_1c
    :goto_7
    iget v1, v0, Lflx;->m:F

    .line 938
    .line 939
    const-string v2, "x1"

    .line 940
    .line 941
    invoke-static {v0, v2, v1}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lflx;Ljava/lang/String;F)V

    .line 942
    .line 943
    .line 944
    iget v1, v0, Lflx;->n:F

    .line 945
    .line 946
    const-string v2, "x2"

    .line 947
    .line 948
    invoke-static {v0, v2, v1}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lflx;Ljava/lang/String;F)V

    .line 949
    .line 950
    .line 951
    iget v1, v0, Lflx;->o:F

    .line 952
    .line 953
    const-string v2, "globalAlpha"

    .line 954
    .line 955
    invoke-static {v0, v2, v1}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lflx;Ljava/lang/String;F)V

    .line 956
    .line 957
    .line 958
    iget-object v1, v0, Lflx;->g:Ljava/lang/Runnable;

    .line 959
    .line 960
    if-eqz v1, :cond_23

    .line 961
    .line 962
    invoke-interface {v1}, Ljava/lang/Runnable;->run()V

    .line 963
    .line 964
    .line 965
    iget-wide v1, v0, Lflx;->f:J

    .line 966
    .line 967
    cmp-long v1, v1, v17

    .line 968
    .line 969
    if-gtz v1, :cond_23

    .line 970
    .line 971
    const/4 v1, 0x0

    .line 972
    iput-object v1, v0, Lflx;->g:Ljava/lang/Runnable;

    .line 973
    .line 974
    return-void

    .line 975
    :pswitch_9
    iget-object v0, v0, Lflv;->a:Ljava/lang/Object;

    .line 976
    .line 977
    check-cast v0, Lfef;

    .line 978
    .line 979
    iget-object v1, v0, Lfef;->a:Ljava/util/ArrayList;

    .line 980
    .line 981
    new-instance v2, Ljava/util/ArrayList;

    .line 982
    .line 983
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 984
    .line 985
    .line 986
    iput-object v2, v0, Lfef;->a:Ljava/util/ArrayList;

    .line 987
    .line 988
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 989
    .line 990
    .line 991
    move-result v2

    .line 992
    :goto_8
    if-ge v11, v2, :cond_1d

    .line 993
    .line 994
    invoke-interface {v1, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 995
    .line 996
    .line 997
    move-result-object v3

    .line 998
    check-cast v3, Ljava/lang/Runnable;

    .line 999
    .line 1000
    invoke-interface {v3}, Ljava/lang/Runnable;->run()V

    .line 1001
    .line 1002
    .line 1003
    add-int/lit8 v11, v11, 0x1

    .line 1004
    .line 1005
    goto :goto_8

    .line 1006
    :cond_1d
    iget-object v0, v0, Lfef;->b:Lfeg;

    .line 1007
    .line 1008
    iget-object v0, v0, Lfeg;->a:Ljava/lang/Runnable;

    .line 1009
    .line 1010
    if-eqz v0, :cond_23

    .line 1011
    .line 1012
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 1013
    .line 1014
    .line 1015
    return-void

    .line 1016
    :pswitch_a
    const-wide/16 v17, 0x0

    .line 1017
    .line 1018
    iget-object v0, v0, Lflv;->a:Ljava/lang/Object;

    .line 1019
    .line 1020
    check-cast v0, Lflw;

    .line 1021
    .line 1022
    iget-boolean v1, v0, Lflw;->g:Z

    .line 1023
    .line 1024
    if-eqz v1, :cond_1e

    .line 1025
    .line 1026
    invoke-virtual {v0}, Lflw;->b()V

    .line 1027
    .line 1028
    .line 1029
    :cond_1e
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 1030
    .line 1031
    .line 1032
    move-result-object v1

    .line 1033
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 1034
    .line 1035
    .line 1036
    move-result-wide v1

    .line 1037
    iget-object v3, v0, Lflw;->a:Lowb;

    .line 1038
    .line 1039
    if-eqz v3, :cond_1f

    .line 1040
    .line 1041
    iget-boolean v4, v0, Lflw;->j:Z

    .line 1042
    .line 1043
    if-nez v4, :cond_1f

    .line 1044
    .line 1045
    invoke-virtual {v3, v1, v2}, Lowb;->d(J)V

    .line 1046
    .line 1047
    .line 1048
    :cond_1f
    iget-object v3, v0, Lflw;->b:Lowb;

    .line 1049
    .line 1050
    invoke-virtual {v3, v1, v2}, Lowb;->d(J)V

    .line 1051
    .line 1052
    .line 1053
    iget-object v3, v0, Lflw;->c:Lowb;

    .line 1054
    .line 1055
    if-eqz v3, :cond_20

    .line 1056
    .line 1057
    sget-object v4, Lndf;->ak:Lomh;

    .line 1058
    .line 1059
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 1060
    .line 1061
    .line 1062
    move-result-object v4

    .line 1063
    check-cast v4, Ljava/lang/Boolean;

    .line 1064
    .line 1065
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1066
    .line 1067
    .line 1068
    move-result v4

    .line 1069
    if-eqz v4, :cond_20

    .line 1070
    .line 1071
    invoke-virtual {v3, v1, v2}, Lowb;->d(J)V

    .line 1072
    .line 1073
    .line 1074
    :cond_20
    iget-object v3, v0, Lflw;->d:Lowb;

    .line 1075
    .line 1076
    if-eqz v3, :cond_21

    .line 1077
    .line 1078
    invoke-virtual {v3, v1, v2}, Lowb;->d(J)V

    .line 1079
    .line 1080
    .line 1081
    :cond_21
    iget-object v1, v0, Lflw;->f:Lfmb;

    .line 1082
    .line 1083
    invoke-static {}, Landroid/view/animation/AnimationUtils;->currentAnimationTimeMillis()J

    .line 1084
    .line 1085
    .line 1086
    move-result-wide v2

    .line 1087
    iget-wide v4, v1, Lfmb;->c:J

    .line 1088
    .line 1089
    cmp-long v7, v4, v17

    .line 1090
    .line 1091
    if-nez v7, :cond_22

    .line 1092
    .line 1093
    iput-wide v2, v1, Lfmb;->c:J

    .line 1094
    .line 1095
    iput v6, v1, Lfmb;->l:F

    .line 1096
    .line 1097
    move-wide v4, v2

    .line 1098
    :cond_22
    sub-long v4, v2, v4

    .line 1099
    .line 1100
    long-to-float v4, v4

    .line 1101
    const/high16 v5, 0x447a0000    # 1000.0f

    .line 1102
    .line 1103
    div-float/2addr v4, v5

    .line 1104
    iget v5, v1, Lfmb;->l:F

    .line 1105
    .line 1106
    sub-float v5, v4, v5

    .line 1107
    .line 1108
    iput v4, v1, Lfmb;->l:F

    .line 1109
    .line 1110
    iget v4, v1, Lfmb;->j:F

    .line 1111
    .line 1112
    iget v7, v1, Lfmb;->h:F

    .line 1113
    .line 1114
    mul-float/2addr v7, v5

    .line 1115
    add-float/2addr v4, v7

    .line 1116
    iput v4, v1, Lfmb;->j:F

    .line 1117
    .line 1118
    iget v7, v1, Lfmb;->k:F

    .line 1119
    .line 1120
    iget v8, v1, Lfmb;->i:F

    .line 1121
    .line 1122
    mul-float/2addr v5, v8

    .line 1123
    iget v8, v1, Lfmb;->b:F

    .line 1124
    .line 1125
    mul-float/2addr v5, v8

    .line 1126
    add-float/2addr v7, v5

    .line 1127
    iput v7, v1, Lfmb;->k:F

    .line 1128
    .line 1129
    const-string v5, "in_noiseMove"

    .line 1130
    .line 1131
    invoke-static {v1, v5, v4, v6, v7}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfmb;Ljava/lang/String;FFF)V

    .line 1132
    .line 1133
    .line 1134
    iget v4, v1, Lfmb;->f:F

    .line 1135
    .line 1136
    iget v5, v1, Lfmb;->e:F

    .line 1137
    .line 1138
    sub-float/2addr v5, v4

    .line 1139
    invoke-static {v5}, Ljava/lang/Math;->signum(F)F

    .line 1140
    .line 1141
    .line 1142
    move-result v5

    .line 1143
    const v6, 0x3ba3d70a    # 0.005f

    .line 1144
    .line 1145
    .line 1146
    mul-float/2addr v5, v6

    .line 1147
    iget-wide v6, v1, Lfmb;->g:J

    .line 1148
    .line 1149
    sub-long/2addr v2, v6

    .line 1150
    long-to-float v2, v2

    .line 1151
    mul-float/2addr v5, v2

    .line 1152
    add-float/2addr v4, v5

    .line 1153
    iget v2, v1, Lfmb;->f:F

    .line 1154
    .line 1155
    iget v3, v1, Lfmb;->e:F

    .line 1156
    .line 1157
    invoke-static {v2, v3}, Ljava/lang/Math;->min(FF)F

    .line 1158
    .line 1159
    .line 1160
    move-result v2

    .line 1161
    iget v3, v1, Lfmb;->f:F

    .line 1162
    .line 1163
    iget v5, v1, Lfmb;->e:F

    .line 1164
    .line 1165
    invoke-static {v3, v5}, Ljava/lang/Math;->max(FF)F

    .line 1166
    .line 1167
    .line 1168
    move-result v3

    .line 1169
    invoke-static {v4, v2, v3}, Lbou;->q(FFF)F

    .line 1170
    .line 1171
    .line 1172
    move-result v2

    .line 1173
    invoke-virtual {v1, v2}, Lfmb;->e(F)V

    .line 1174
    .line 1175
    .line 1176
    invoke-virtual {v0}, Lflw;->invalidateSelf()V

    .line 1177
    .line 1178
    .line 1179
    :cond_23
    return-void

    .line 1180
    nop

    .line 1181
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
