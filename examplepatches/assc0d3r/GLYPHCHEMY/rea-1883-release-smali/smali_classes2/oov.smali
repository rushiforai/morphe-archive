.class public final synthetic Loov;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnzf;


# instance fields
.field public final synthetic a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;


# direct methods
.method public synthetic constructor <init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Loov;->a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final z(Landroid/view/inputmethod/CursorAnchorInfo;)V
    .locals 14

    .line 1
    const-string v0, "cursorAnchorInfo"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loov;->a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 7
    .line 8
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->h:Lope;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    iget-object v1, v1, Lope;->d:Loow;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    move-object v1, v2

    .line 17
    :goto_0
    sget-object v3, Lnze;->a:Lnze;

    .line 18
    .line 19
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getMatrix()Landroid/graphics/Matrix;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 24
    .line 25
    .line 26
    move-result-object v4

    .line 27
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 28
    .line 29
    .line 30
    move-result-object v5

    .line 31
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 32
    .line 33
    .line 34
    move-result-object v6

    .line 35
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getInsertionMarkerHorizontal()F

    .line 36
    .line 37
    .line 38
    move-result v7

    .line 39
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getInsertionMarkerTop()F

    .line 40
    .line 41
    .line 42
    move-result v8

    .line 43
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getInsertionMarkerBottom()F

    .line 44
    .line 45
    .line 46
    move-result v9

    .line 47
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getInsertionMarkerBaseline()F

    .line 48
    .line 49
    .line 50
    move-result v10

    .line 51
    invoke-static {v7}, Ljava/lang/Float;->isNaN(F)Z

    .line 52
    .line 53
    .line 54
    move-result v7

    .line 55
    if-nez v7, :cond_1

    .line 56
    .line 57
    invoke-static {v8}, Ljava/lang/Float;->isNaN(F)Z

    .line 58
    .line 59
    .line 60
    move-result v7

    .line 61
    if-nez v7, :cond_1

    .line 62
    .line 63
    invoke-static {v9}, Ljava/lang/Float;->isNaN(F)Z

    .line 64
    .line 65
    .line 66
    move-result v7

    .line 67
    if-nez v7, :cond_1

    .line 68
    .line 69
    invoke-static {v10}, Ljava/lang/Float;->isNaN(F)Z

    .line 70
    .line 71
    .line 72
    move-result v7

    .line 73
    if-nez v7, :cond_1

    .line 74
    .line 75
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getMatrix()Landroid/graphics/Matrix;

    .line 76
    .line 77
    .line 78
    move-result-object v4

    .line 79
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getInsertionMarkerHorizontal()F

    .line 80
    .line 81
    .line 82
    move-result v5

    .line 83
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getInsertionMarkerTop()F

    .line 84
    .line 85
    .line 86
    move-result v6

    .line 87
    invoke-static {v4, v5, v6}, Lnze;->a(Landroid/graphics/Matrix;FF)Landroid/graphics/PointF;

    .line 88
    .line 89
    .line 90
    move-result-object v4

    .line 91
    invoke-static {v4}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 92
    .line 93
    .line 94
    move-result-object v4

    .line 95
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getMatrix()Landroid/graphics/Matrix;

    .line 96
    .line 97
    .line 98
    move-result-object v5

    .line 99
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getInsertionMarkerHorizontal()F

    .line 100
    .line 101
    .line 102
    move-result v6

    .line 103
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getInsertionMarkerBottom()F

    .line 104
    .line 105
    .line 106
    move-result v7

    .line 107
    invoke-static {v5, v6, v7}, Lnze;->a(Landroid/graphics/Matrix;FF)Landroid/graphics/PointF;

    .line 108
    .line 109
    .line 110
    move-result-object v5

    .line 111
    invoke-static {v5}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 112
    .line 113
    .line 114
    move-result-object v5

    .line 115
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getMatrix()Landroid/graphics/Matrix;

    .line 116
    .line 117
    .line 118
    move-result-object v6

    .line 119
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getInsertionMarkerHorizontal()F

    .line 120
    .line 121
    .line 122
    move-result v7

    .line 123
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getInsertionMarkerBaseline()F

    .line 124
    .line 125
    .line 126
    move-result v8

    .line 127
    invoke-static {v6, v7, v8}, Lnze;->a(Landroid/graphics/Matrix;FF)Landroid/graphics/PointF;

    .line 128
    .line 129
    .line 130
    move-result-object v6

    .line 131
    invoke-static {v6}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 132
    .line 133
    .line 134
    move-result-object v6

    .line 135
    :cond_1
    move-object v7, v6

    .line 136
    move-object v6, v5

    .line 137
    move-object v5, v4

    .line 138
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getComposingTextStart()I

    .line 139
    .line 140
    .line 141
    move-result v4

    .line 142
    const/4 v8, 0x4

    .line 143
    if-gez v4, :cond_2

    .line 144
    .line 145
    sget-object v4, Lxed;->a:Lwyx;

    .line 146
    .line 147
    goto :goto_2

    .line 148
    :cond_2
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getComposingText()Ljava/lang/CharSequence;

    .line 149
    .line 150
    .line 151
    move-result-object v9

    .line 152
    if-eqz v9, :cond_5

    .line 153
    .line 154
    invoke-interface {v9}, Ljava/lang/CharSequence;->length()I

    .line 155
    .line 156
    .line 157
    move-result v10

    .line 158
    if-lez v10, :cond_5

    .line 159
    .line 160
    new-instance v10, Lwys;

    .line 161
    .line 162
    invoke-direct {v10, v8}, Lwym;-><init>(I)V

    .line 163
    .line 164
    .line 165
    move v11, v4

    .line 166
    :goto_1
    invoke-interface {v9}, Ljava/lang/CharSequence;->length()I

    .line 167
    .line 168
    .line 169
    move-result v12

    .line 170
    add-int/2addr v12, v4

    .line 171
    if-ge v11, v12, :cond_4

    .line 172
    .line 173
    invoke-virtual {p1, v11}, Landroid/view/inputmethod/CursorAnchorInfo;->getCharacterBounds(I)Landroid/graphics/RectF;

    .line 174
    .line 175
    .line 176
    move-result-object v12

    .line 177
    if-eqz v12, :cond_3

    .line 178
    .line 179
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getMatrix()Landroid/graphics/Matrix;

    .line 180
    .line 181
    .line 182
    move-result-object v13

    .line 183
    invoke-static {v13, v12}, Lnze;->b(Landroid/graphics/Matrix;Landroid/graphics/RectF;)Landroid/graphics/RectF;

    .line 184
    .line 185
    .line 186
    move-result-object v12

    .line 187
    invoke-virtual {v10, v12}, Lwys;->h(Ljava/lang/Object;)V

    .line 188
    .line 189
    .line 190
    :cond_3
    add-int/lit8 v11, v11, 0x1

    .line 191
    .line 192
    goto :goto_1

    .line 193
    :cond_4
    invoke-virtual {v10}, Lwys;->g()Lwyx;

    .line 194
    .line 195
    .line 196
    move-result-object v4

    .line 197
    goto :goto_2

    .line 198
    :cond_5
    sget-object v4, Lxed;->a:Lwyx;

    .line 199
    .line 200
    :goto_2
    move-object v9, v4

    .line 201
    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 202
    .line 203
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 204
    .line 205
    .line 206
    move-result-object v10

    .line 207
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 208
    .line 209
    .line 210
    move-result-object v11

    .line 211
    const/16 v12, 0x21

    .line 212
    .line 213
    const/4 v13, 0x1

    .line 214
    if-lt v4, v12, :cond_7

    .line 215
    .line 216
    invoke-static {p1}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/CursorAnchorInfo;)Landroid/view/inputmethod/EditorBoundsInfo;

    .line 217
    .line 218
    .line 219
    move-result-object v4

    .line 220
    if-eqz v4, :cond_7

    .line 221
    .line 222
    invoke-static {v4}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/EditorBoundsInfo;)Landroid/graphics/RectF;

    .line 223
    .line 224
    .line 225
    move-result-object v10

    .line 226
    invoke-static {v10}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 227
    .line 228
    .line 229
    move-result-object v10

    .line 230
    new-instance v11, Lici;

    .line 231
    .line 232
    const/4 v12, 0x5

    .line 233
    invoke-direct {v11, v3, v12}, Lici;-><init>(Ljava/lang/Object;I)V

    .line 234
    .line 235
    .line 236
    invoke-virtual {v10}, Lj$/util/Optional;->isPresent()Z

    .line 237
    .line 238
    .line 239
    move-result v12

    .line 240
    if-ne v13, v12, :cond_6

    .line 241
    .line 242
    invoke-virtual {v10}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 243
    .line 244
    .line 245
    move-result-object v10

    .line 246
    iget-object v11, v11, Lici;->a:Ljava/lang/Object;

    .line 247
    .line 248
    check-cast v10, Landroid/graphics/RectF;

    .line 249
    .line 250
    check-cast v11, Landroid/graphics/Matrix;

    .line 251
    .line 252
    invoke-static {v11, v10}, Lnze;->b(Landroid/graphics/Matrix;Landroid/graphics/RectF;)Landroid/graphics/RectF;

    .line 253
    .line 254
    .line 255
    move-result-object v10

    .line 256
    invoke-static {v10}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 257
    .line 258
    .line 259
    move-result-object v10

    .line 260
    :cond_6
    invoke-static {v4}, Lan$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/view/inputmethod/EditorBoundsInfo;)Landroid/graphics/RectF;

    .line 261
    .line 262
    .line 263
    move-result-object v4

    .line 264
    invoke-static {v4}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 265
    .line 266
    .line 267
    move-result-object v11

    .line 268
    new-instance v4, Lici;

    .line 269
    .line 270
    invoke-direct {v4, v3, v8}, Lici;-><init>(Ljava/lang/Object;I)V

    .line 271
    .line 272
    .line 273
    invoke-virtual {v11}, Lj$/util/Optional;->isPresent()Z

    .line 274
    .line 275
    .line 276
    move-result v3

    .line 277
    if-ne v13, v3, :cond_7

    .line 278
    .line 279
    invoke-virtual {v11}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 280
    .line 281
    .line 282
    move-result-object v3

    .line 283
    iget-object v4, v4, Lici;->a:Ljava/lang/Object;

    .line 284
    .line 285
    check-cast v3, Landroid/graphics/RectF;

    .line 286
    .line 287
    check-cast v4, Landroid/graphics/Matrix;

    .line 288
    .line 289
    invoke-static {v4, v3}, Lnze;->b(Landroid/graphics/Matrix;Landroid/graphics/RectF;)Landroid/graphics/RectF;

    .line 290
    .line 291
    .line 292
    move-result-object v3

    .line 293
    invoke-static {v3}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 294
    .line 295
    .line 296
    move-result-object v11

    .line 297
    :cond_7
    move-object v8, v10

    .line 298
    move-object v10, v11

    .line 299
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 300
    .line 301
    sget-object v4, Lxed;->a:Lwyx;

    .line 302
    .line 303
    const/16 v12, 0x22

    .line 304
    .line 305
    if-lt v3, v12, :cond_8

    .line 306
    .line 307
    invoke-static {p1}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/CursorAnchorInfo;)Ljava/util/List;

    .line 308
    .line 309
    .line 310
    move-result-object v3

    .line 311
    if-eqz v3, :cond_8

    .line 312
    .line 313
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 314
    .line 315
    .line 316
    move-result v11

    .line 317
    if-nez v11, :cond_8

    .line 318
    .line 319
    invoke-static {v3}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 320
    .line 321
    .line 322
    move-result-object v3

    .line 323
    new-instance v4, Lmon;

    .line 324
    .line 325
    const/16 v11, 0xf

    .line 326
    .line 327
    invoke-direct {v4, p1, v11}, Lmon;-><init>(Ljava/lang/Object;I)V

    .line 328
    .line 329
    .line 330
    invoke-interface {v3, v4}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 331
    .line 332
    .line 333
    move-result-object v3

    .line 334
    sget-object v4, Lwwd;->a:Lj$/util/stream/Collector;

    .line 335
    .line 336
    invoke-interface {v3, v4}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 337
    .line 338
    .line 339
    move-result-object v3

    .line 340
    move-object v4, v3

    .line 341
    check-cast v4, Lwyx;

    .line 342
    .line 343
    :cond_8
    move-object v11, v4

    .line 344
    new-instance v4, Lnze;

    .line 345
    .line 346
    invoke-direct/range {v4 .. v11}, Lnze;-><init>(Lj$/util/Optional;Lj$/util/Optional;Lj$/util/Optional;Lj$/util/Optional;Lwyx;Lj$/util/Optional;Lwyx;)V

    .line 347
    .line 348
    .line 349
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->h:Lope;

    .line 350
    .line 351
    if-eqz v3, :cond_9

    .line 352
    .line 353
    iput-object v4, v3, Lope;->e:Lnze;

    .line 354
    .line 355
    :cond_9
    iget-object v3, v4, Lnze;->b:Lj$/util/Optional;

    .line 356
    .line 357
    new-instance v5, Loow;

    .line 358
    .line 359
    invoke-static {v3}, Lacyo;->E(Lj$/util/Optional;)Ljava/lang/Object;

    .line 360
    .line 361
    .line 362
    move-result-object v3

    .line 363
    check-cast v3, Landroid/graphics/PointF;

    .line 364
    .line 365
    iget-object v6, v4, Lnze;->c:Lj$/util/Optional;

    .line 366
    .line 367
    invoke-static {v6}, Lacyo;->E(Lj$/util/Optional;)Ljava/lang/Object;

    .line 368
    .line 369
    .line 370
    move-result-object v6

    .line 371
    check-cast v6, Landroid/graphics/PointF;

    .line 372
    .line 373
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getSelectionStart()I

    .line 374
    .line 375
    .line 376
    move-result v7

    .line 377
    if-ltz v7, :cond_a

    .line 378
    .line 379
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getSelectionStart()I

    .line 380
    .line 381
    .line 382
    move-result v7

    .line 383
    new-instance v8, Lactr;

    .line 384
    .line 385
    invoke-direct {v8, v7}, Lactr;-><init>(I)V

    .line 386
    .line 387
    .line 388
    goto :goto_3

    .line 389
    :cond_a
    move-object v8, v2

    .line 390
    :goto_3
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getSelectionEnd()I

    .line 391
    .line 392
    .line 393
    move-result v7

    .line 394
    if-ltz v7, :cond_b

    .line 395
    .line 396
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getSelectionEnd()I

    .line 397
    .line 398
    .line 399
    move-result v7

    .line 400
    new-instance v9, Lactr;

    .line 401
    .line 402
    invoke-direct {v9, v7}, Lactr;-><init>(I)V

    .line 403
    .line 404
    .line 405
    goto :goto_4

    .line 406
    :cond_b
    move-object v9, v2

    .line 407
    :goto_4
    invoke-direct {v5, v3, v6, v8, v9}, Loow;-><init>(Landroid/graphics/PointF;Landroid/graphics/PointF;Lactr;Lactr;)V

    .line 408
    .line 409
    .line 410
    invoke-static {v1, v5}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 411
    .line 412
    .line 413
    move-result v1

    .line 414
    if-nez v1, :cond_1e

    .line 415
    .line 416
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->h:Lope;

    .line 417
    .line 418
    if-eqz v1, :cond_c

    .line 419
    .line 420
    iput-object v5, v1, Lope;->d:Loow;

    .line 421
    .line 422
    :cond_c
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->Q()V

    .line 423
    .line 424
    .line 425
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->g:Look;

    .line 426
    .line 427
    iget-boolean v3, v1, Look;->n:Z

    .line 428
    .line 429
    if-nez v3, :cond_10

    .line 430
    .line 431
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->h:Lope;

    .line 432
    .line 433
    if-eqz v3, :cond_d

    .line 434
    .line 435
    iget-object v3, v3, Lope;->a:Landroid/view/inputmethod/EditorInfo;

    .line 436
    .line 437
    goto :goto_5

    .line 438
    :cond_d
    move-object v3, v2

    .line 439
    :goto_5
    iget-object v5, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->p:Lpfg;

    .line 440
    .line 441
    iput-boolean v13, v1, Look;->n:Z

    .line 442
    .line 443
    iget-object v6, v1, Look;->k:Loqm;

    .line 444
    .line 445
    invoke-virtual {v6}, Loqm;->d()V

    .line 446
    .line 447
    .line 448
    iget-object v6, v1, Look;->r:Loqc;

    .line 449
    .line 450
    iput-object v3, v6, Loqc;->a:Landroid/view/inputmethod/EditorInfo;

    .line 451
    .line 452
    iput-object v5, v6, Loqc;->b:Lpfg;

    .line 453
    .line 454
    iget-object v3, v1, Look;->i:Looi;

    .line 455
    .line 456
    iget-object v1, v1, Look;->c:Ljava/util/concurrent/Executor;

    .line 457
    .line 458
    invoke-virtual {v3, v1}, Lpgl;->i(Ljava/util/concurrent/Executor;)V

    .line 459
    .line 460
    .line 461
    invoke-virtual {v6}, Loqc;->b()Z

    .line 462
    .line 463
    .line 464
    move-result v1

    .line 465
    if-eqz v1, :cond_e

    .line 466
    .line 467
    sget-object v1, Lpls;->b:Lpls;

    .line 468
    .line 469
    invoke-static {v1}, Lplt;->a(Lpls;)V

    .line 470
    .line 471
    .line 472
    invoke-static {v1}, Lplt;->r(Lpls;)V

    .line 473
    .line 474
    .line 475
    goto :goto_6

    .line 476
    :cond_e
    sget-object v1, Lpls;->b:Lpls;

    .line 477
    .line 478
    invoke-static {v1}, Lplt;->s(Lpls;)V

    .line 479
    .line 480
    .line 481
    sget-object v3, Lpls;->a:Lpls;

    .line 482
    .line 483
    if-ne v1, v3, :cond_f

    .line 484
    .line 485
    sget-object v1, Lplt;->a:Lxhg;

    .line 486
    .line 487
    sget-object v3, Lood;->a:Lood;

    .line 488
    .line 489
    invoke-virtual {v1, v3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 490
    .line 491
    .line 492
    move-result-object v1

    .line 493
    const/16 v3, 0x8f

    .line 494
    .line 495
    const-string v5, "HideCursorRequestNotification.java"

    .line 496
    .line 497
    const-string v6, "com/google/android/libraries/inputmethod/inputservice/notifications/HideCursorRequestNotification"

    .line 498
    .line 499
    const-string v7, "requestImeHide"

    .line 500
    .line 501
    invoke-interface {v1, v6, v7, v3, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 502
    .line 503
    .line 504
    move-result-object v1

    .line 505
    check-cast v1, Lxhd;

    .line 506
    .line 507
    const-string v3, "IME cursor cannot be hidden by IME_INTERNAL_FIELD"

    .line 508
    .line 509
    invoke-interface {v1, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 510
    .line 511
    .line 512
    goto :goto_6

    .line 513
    :cond_f
    sget-object v3, Lplt;->c:Ljava/util/EnumSet;

    .line 514
    .line 515
    invoke-virtual {v3, v1}, Ljava/util/EnumSet;->add(Ljava/lang/Object;)Z

    .line 516
    .line 517
    .line 518
    move-result v1

    .line 519
    if-eqz v1, :cond_10

    .line 520
    .line 521
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 522
    .line 523
    .line 524
    move-result-object v1

    .line 525
    new-instance v5, Lplt;

    .line 526
    .line 527
    sget-object v6, Lplt;->b:Ljava/util/EnumSet;

    .line 528
    .line 529
    invoke-virtual {v6}, Ljava/util/EnumSet;->isEmpty()Z

    .line 530
    .line 531
    .line 532
    move-result v6

    .line 533
    xor-int/2addr v6, v13

    .line 534
    invoke-virtual {v3}, Ljava/util/EnumSet;->isEmpty()Z

    .line 535
    .line 536
    .line 537
    move-result v3

    .line 538
    xor-int/2addr v3, v13

    .line 539
    invoke-direct {v5, v6, v3}, Lplt;-><init>(ZZ)V

    .line 540
    .line 541
    .line 542
    const-string v3, "HideCursorRequestNotification.requestImeHide->NotificationCenter.notify"

    .line 543
    .line 544
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 545
    .line 546
    .line 547
    :try_start_0
    invoke-virtual {v1, v5}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 548
    .line 549
    .line 550
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 551
    .line 552
    .line 553
    goto :goto_6

    .line 554
    :catchall_0
    move-exception v0

    .line 555
    move-object p0, v0

    .line 556
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 557
    .line 558
    .line 559
    throw p0

    .line 560
    :cond_10
    :goto_6
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->h:Lope;

    .line 561
    .line 562
    const/4 v3, 0x0

    .line 563
    if-eqz v1, :cond_11

    .line 564
    .line 565
    invoke-virtual {v1}, Lope;->c()Z

    .line 566
    .line 567
    .line 568
    move-result v1

    .line 569
    if-ne v1, v13, :cond_11

    .line 570
    .line 571
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->G()Lqhw;

    .line 572
    .line 573
    .line 574
    move-result-object v1

    .line 575
    sget-object v5, Lopq;->b:Lopq;

    .line 576
    .line 577
    new-array v6, v13, [Ljava/lang/Object;

    .line 578
    .line 579
    aput-object p1, v6, v3

    .line 580
    .line 581
    invoke-interface {v1, v5, v6}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 582
    .line 583
    .line 584
    :cond_11
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->h:Lope;

    .line 585
    .line 586
    if-eqz v1, :cond_1e

    .line 587
    .line 588
    invoke-virtual {v1}, Lope;->c()Z

    .line 589
    .line 590
    .line 591
    move-result v1

    .line 592
    if-ne v1, v13, :cond_1e

    .line 593
    .line 594
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->g:Look;

    .line 595
    .line 596
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 597
    .line 598
    .line 599
    iget-boolean v0, p0, Look;->n:Z

    .line 600
    .line 601
    if-eqz v0, :cond_1e

    .line 602
    .line 603
    iput-object p1, p0, Look;->p:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 604
    .line 605
    iput-object v4, p0, Look;->o:Lnze;

    .line 606
    .line 607
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 608
    .line 609
    if-lt v0, v12, :cond_13

    .line 610
    .line 611
    iget-object v0, p0, Look;->u:Loop;

    .line 612
    .line 613
    if-eqz v0, :cond_12

    .line 614
    .line 615
    iget-object v0, p0, Look;->s:Landroid/view/inputmethod/TextAppearanceInfo;

    .line 616
    .line 617
    invoke-static {p1}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/CursorAnchorInfo;)Landroid/view/inputmethod/TextAppearanceInfo;

    .line 618
    .line 619
    .line 620
    move-result-object v1

    .line 621
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 622
    .line 623
    .line 624
    move-result v0

    .line 625
    if-nez v0, :cond_14

    .line 626
    .line 627
    :cond_12
    invoke-static {p1}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/CursorAnchorInfo;)Landroid/view/inputmethod/TextAppearanceInfo;

    .line 628
    .line 629
    .line 630
    move-result-object v0

    .line 631
    iput-object v0, p0, Look;->s:Landroid/view/inputmethod/TextAppearanceInfo;

    .line 632
    .line 633
    sget-object v0, Loop;->a:Ljava/util/Map;

    .line 634
    .line 635
    iget-object v0, p0, Look;->a:Landroid/content/Context;

    .line 636
    .line 637
    invoke-static {v0}, Lpjh;->aU(Landroid/content/Context;)Z

    .line 638
    .line 639
    .line 640
    move-result v1

    .line 641
    invoke-static {p1}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/CursorAnchorInfo;)Landroid/view/inputmethod/TextAppearanceInfo;

    .line 642
    .line 643
    .line 644
    move-result-object v5

    .line 645
    invoke-static {v0, v1, v5}, Lkwf;->q(Landroid/content/Context;ZLandroid/view/inputmethod/TextAppearanceInfo;)Loop;

    .line 646
    .line 647
    .line 648
    move-result-object v0

    .line 649
    iput-object v0, p0, Look;->u:Loop;

    .line 650
    .line 651
    iget-object v1, p0, Look;->j:Loon;

    .line 652
    .line 653
    invoke-virtual {v1, v0}, Loon;->d(Loop;)V

    .line 654
    .line 655
    .line 656
    iget-object v1, p0, Look;->k:Loqm;

    .line 657
    .line 658
    invoke-virtual {v1, v0}, Loqm;->b(Loop;)V

    .line 659
    .line 660
    .line 661
    goto :goto_7

    .line 662
    :cond_13
    iget-object v0, p0, Look;->u:Loop;

    .line 663
    .line 664
    if-nez v0, :cond_14

    .line 665
    .line 666
    sget-object v0, Loop;->a:Ljava/util/Map;

    .line 667
    .line 668
    iget-object v0, p0, Look;->a:Landroid/content/Context;

    .line 669
    .line 670
    invoke-static {v0}, Lpjh;->aU(Landroid/content/Context;)Z

    .line 671
    .line 672
    .line 673
    move-result v1

    .line 674
    invoke-static {v0, v1, v2}, Lkwf;->q(Landroid/content/Context;ZLandroid/view/inputmethod/TextAppearanceInfo;)Loop;

    .line 675
    .line 676
    .line 677
    move-result-object v0

    .line 678
    iput-object v0, p0, Look;->u:Loop;

    .line 679
    .line 680
    iget-object v1, p0, Look;->j:Loon;

    .line 681
    .line 682
    invoke-virtual {v1, v0}, Loon;->d(Loop;)V

    .line 683
    .line 684
    .line 685
    iget-object v1, p0, Look;->k:Loqm;

    .line 686
    .line 687
    invoke-virtual {v1, v0}, Loqm;->b(Loop;)V

    .line 688
    .line 689
    .line 690
    :cond_14
    :goto_7
    iget-object v0, p0, Look;->r:Loqc;

    .line 691
    .line 692
    iget-boolean v0, v0, Loqc;->c:Z

    .line 693
    .line 694
    if-eqz v0, :cond_15

    .line 695
    .line 696
    invoke-virtual {p0}, Look;->f()V

    .line 697
    .line 698
    .line 699
    :cond_15
    iget-object v0, p0, Look;->b:Lqxf;

    .line 700
    .line 701
    iget-object v1, p0, Look;->k:Loqm;

    .line 702
    .line 703
    invoke-interface {v0, v1}, Lqxf;->A(Landroid/view/View;)Z

    .line 704
    .line 705
    .line 706
    move-result v5

    .line 707
    if-eqz v5, :cond_16

    .line 708
    .line 709
    invoke-virtual {p0}, Look;->a()Landroid/graphics/Point;

    .line 710
    .line 711
    .line 712
    move-result-object v5

    .line 713
    if-eqz v5, :cond_16

    .line 714
    .line 715
    iget v6, v5, Landroid/graphics/Point;->x:I

    .line 716
    .line 717
    iget v5, v5, Landroid/graphics/Point;->y:I

    .line 718
    .line 719
    invoke-interface {v0, v1, v3, v6, v5}, Lqxf;->m(Landroid/view/View;III)V

    .line 720
    .line 721
    .line 722
    :cond_16
    iget-object v0, v4, Lnze;->b:Lj$/util/Optional;

    .line 723
    .line 724
    invoke-static {v0}, Lacyo;->E(Lj$/util/Optional;)Ljava/lang/Object;

    .line 725
    .line 726
    .line 727
    move-result-object v0

    .line 728
    check-cast v0, Landroid/graphics/PointF;

    .line 729
    .line 730
    iget-object v1, v4, Lnze;->c:Lj$/util/Optional;

    .line 731
    .line 732
    invoke-static {v1}, Lacyo;->E(Lj$/util/Optional;)Ljava/lang/Object;

    .line 733
    .line 734
    .line 735
    move-result-object v1

    .line 736
    check-cast v1, Landroid/graphics/PointF;

    .line 737
    .line 738
    if-eqz v0, :cond_17

    .line 739
    .line 740
    if-eqz v1, :cond_17

    .line 741
    .line 742
    new-instance v2, Landroid/graphics/PointF;

    .line 743
    .line 744
    iget v4, v0, Landroid/graphics/PointF;->x:F

    .line 745
    .line 746
    iget v5, v1, Landroid/graphics/PointF;->x:F

    .line 747
    .line 748
    add-float/2addr v4, v5

    .line 749
    iget v0, v0, Landroid/graphics/PointF;->y:F

    .line 750
    .line 751
    iget v1, v1, Landroid/graphics/PointF;->y:F

    .line 752
    .line 753
    add-float/2addr v0, v1

    .line 754
    const/high16 v1, 0x40000000    # 2.0f

    .line 755
    .line 756
    div-float/2addr v4, v1

    .line 757
    div-float/2addr v0, v1

    .line 758
    invoke-direct {v2, v4, v0}, Landroid/graphics/PointF;-><init>(FF)V

    .line 759
    .line 760
    .line 761
    :cond_17
    iget-object v0, p0, Look;->e:Ljava/lang/Integer;

    .line 762
    .line 763
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getSelectionEnd()I

    .line 764
    .line 765
    .line 766
    move-result v1

    .line 767
    if-eqz v0, :cond_18

    .line 768
    .line 769
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 770
    .line 771
    .line 772
    move-result v0

    .line 773
    if-ne v0, v1, :cond_18

    .line 774
    .line 775
    move v0, v13

    .line 776
    goto :goto_8

    .line 777
    :cond_18
    move v0, v3

    .line 778
    :goto_8
    iget-object v1, p0, Look;->f:Landroid/graphics/PointF;

    .line 779
    .line 780
    if-eqz v1, :cond_19

    .line 781
    .line 782
    if-eqz v2, :cond_19

    .line 783
    .line 784
    invoke-static {v1, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 785
    .line 786
    .line 787
    move-result v1

    .line 788
    if-nez v1, :cond_19

    .line 789
    .line 790
    move v1, v13

    .line 791
    goto :goto_9

    .line 792
    :cond_19
    move v1, v3

    .line 793
    :goto_9
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getSelectionEnd()I

    .line 794
    .line 795
    .line 796
    move-result p1

    .line 797
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 798
    .line 799
    .line 800
    move-result-object p1

    .line 801
    iput-object p1, p0, Look;->e:Ljava/lang/Integer;

    .line 802
    .line 803
    if-eqz v2, :cond_1a

    .line 804
    .line 805
    iput-object v2, p0, Look;->f:Landroid/graphics/PointF;

    .line 806
    .line 807
    :cond_1a
    if-eqz v0, :cond_1b

    .line 808
    .line 809
    if-eqz v1, :cond_1c

    .line 810
    .line 811
    iget-object p1, p0, Look;->q:Landroid/graphics/PointF;

    .line 812
    .line 813
    if-nez p1, :cond_1c

    .line 814
    .line 815
    iget-object p1, p0, Look;->j:Loon;

    .line 816
    .line 817
    invoke-virtual {p1}, Loon;->b()V

    .line 818
    .line 819
    .line 820
    goto :goto_a

    .line 821
    :cond_1b
    iget-object p1, p0, Look;->q:Landroid/graphics/PointF;

    .line 822
    .line 823
    if-eqz p1, :cond_1d

    .line 824
    .line 825
    :cond_1c
    :goto_a
    move v13, v3

    .line 826
    :cond_1d
    invoke-virtual {p0, v13}, Look;->e(Z)V

    .line 827
    .line 828
    .line 829
    :cond_1e
    return-void
.end method
