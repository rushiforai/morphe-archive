.class public final synthetic Lkaw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lkay;

.field public final synthetic b:I

.field public final synthetic c:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionResult;

.field public final synthetic d:Lmqo;

.field public final synthetic e:Z


# direct methods
.method public synthetic constructor <init>(Lkay;ILcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionResult;Lmqo;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkaw;->a:Lkay;

    .line 5
    .line 6
    iput p2, p0, Lkaw;->b:I

    .line 7
    .line 8
    iput-object p3, p0, Lkaw;->c:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionResult;

    .line 9
    .line 10
    iput-object p4, p0, Lkaw;->d:Lmqo;

    .line 11
    .line 12
    iput-boolean p5, p0, Lkaw;->e:Z

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lkaw;->a:Lkay;

    .line 4
    .line 5
    iget-object v2, v0, Lkaw;->c:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionResult;

    .line 6
    .line 7
    iget-object v3, v0, Lkaw;->d:Lmqo;

    .line 8
    .line 9
    iget-boolean v4, v0, Lkaw;->e:Z

    .line 10
    .line 11
    monitor-enter v1

    .line 12
    :try_start_0
    iget v5, v1, Lkay;->e:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 13
    .line 14
    iget v0, v0, Lkaw;->b:I

    .line 15
    .line 16
    if-ne v0, v5, :cond_17

    .line 17
    .line 18
    :try_start_1
    iget-object v0, v1, Lkay;->l:Lacjv;

    .line 19
    .line 20
    iget-object v0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 21
    .line 22
    const/4 v7, 0x3

    .line 23
    const/4 v8, 0x1

    .line 24
    const/4 v9, 0x0

    .line 25
    if-nez v4, :cond_13

    .line 26
    .line 27
    iget-object v4, v2, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionResult;->candidates:Ljava/util/ArrayList;

    .line 28
    .line 29
    move-object v10, v0

    .line 30
    check-cast v10, Lkao;

    .line 31
    .line 32
    iput-object v4, v10, Lkao;->e:Ljava/util/ArrayList;

    .line 33
    .line 34
    invoke-virtual {v4}, Ljava/util/ArrayList;->isEmpty()Z

    .line 35
    .line 36
    .line 37
    move-result v4

    .line 38
    const/4 v10, 0x0

    .line 39
    if-eqz v4, :cond_0

    .line 40
    .line 41
    move-object v2, v0

    .line 42
    check-cast v2, Lkao;

    .line 43
    .line 44
    iput-object v10, v2, Lkao;->f:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 45
    .line 46
    move-object v2, v0

    .line 47
    check-cast v2, Lkao;

    .line 48
    .line 49
    iput-object v10, v2, Lkao;->g:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 50
    .line 51
    check-cast v0, Lkao;

    .line 52
    .line 53
    iput-object v10, v0, Lkao;->h:Lmqo;

    .line 54
    .line 55
    goto/16 :goto_9

    .line 56
    .line 57
    :cond_0
    iget-object v4, v2, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionResult;->candidates:Ljava/util/ArrayList;

    .line 58
    .line 59
    invoke-virtual {v4, v9}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v4

    .line 63
    check-cast v4, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 64
    .line 65
    move-object v11, v0

    .line 66
    check-cast v11, Lkao;

    .line 67
    .line 68
    iput-object v4, v11, Lkao;->f:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 69
    .line 70
    move-object v4, v0

    .line 71
    check-cast v4, Lkao;

    .line 72
    .line 73
    iput-object v3, v4, Lkao;->h:Lmqo;

    .line 74
    .line 75
    iget-object v4, v2, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionResult;->candidates:Ljava/util/ArrayList;

    .line 76
    .line 77
    invoke-static {v4}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 78
    .line 79
    .line 80
    move-result-object v4

    .line 81
    new-instance v11, Lkam;

    .line 82
    .line 83
    invoke-direct {v11, v8}, Lkam;-><init>(I)V

    .line 84
    .line 85
    .line 86
    invoke-interface {v4, v11}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 87
    .line 88
    .line 89
    move-result-object v4

    .line 90
    invoke-interface {v4}, Lj$/util/stream/Stream;->findFirst()Lj$/util/Optional;

    .line 91
    .line 92
    .line 93
    move-result-object v4

    .line 94
    invoke-virtual {v4, v10}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v4

    .line 98
    check-cast v4, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 99
    .line 100
    move-object v11, v0

    .line 101
    check-cast v11, Lkao;

    .line 102
    .line 103
    iput-object v4, v11, Lkao;->g:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 104
    .line 105
    invoke-virtual {v3}, Lmqo;->size()I

    .line 106
    .line 107
    .line 108
    move-result v4

    .line 109
    const/4 v11, 0x7

    .line 110
    const/4 v12, 0x6

    .line 111
    if-ne v4, v8, :cond_4

    .line 112
    .line 113
    sget-object v4, Lrjt;->e:Lomh;

    .line 114
    .line 115
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object v4

    .line 119
    check-cast v4, Ljava/lang/Boolean;

    .line 120
    .line 121
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 122
    .line 123
    .line 124
    move-result v4

    .line 125
    if-eqz v4, :cond_4

    .line 126
    .line 127
    move-object v4, v0

    .line 128
    check-cast v4, Lkao;

    .line 129
    .line 130
    iget-boolean v4, v4, Lkao;->u:Z

    .line 131
    .line 132
    if-nez v4, :cond_4

    .line 133
    .line 134
    iget-object v2, v2, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionResult;->candidates:Ljava/util/ArrayList;

    .line 135
    .line 136
    invoke-static {v2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 137
    .line 138
    .line 139
    move-result-object v2

    .line 140
    new-instance v4, Lkam;

    .line 141
    .line 142
    invoke-direct {v4, v9}, Lkam;-><init>(I)V

    .line 143
    .line 144
    .line 145
    invoke-interface {v2, v4}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 146
    .line 147
    .line 148
    move-result-object v2

    .line 149
    invoke-interface {v2}, Lj$/util/stream/Stream;->findFirst()Lj$/util/Optional;

    .line 150
    .line 151
    .line 152
    move-result-object v2

    .line 153
    invoke-virtual {v2, v10}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 154
    .line 155
    .line 156
    move-result-object v2

    .line 157
    check-cast v2, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 158
    .line 159
    if-eqz v2, :cond_2

    .line 160
    .line 161
    iget v4, v2, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;->gesture:I

    .line 162
    .line 163
    const/16 v13, 0x8

    .line 164
    .line 165
    if-eq v4, v13, :cond_1

    .line 166
    .line 167
    const/16 v13, 0xa

    .line 168
    .line 169
    if-eq v4, v13, :cond_1

    .line 170
    .line 171
    const/16 v13, 0xb

    .line 172
    .line 173
    if-ne v4, v13, :cond_2

    .line 174
    .line 175
    :cond_1
    move-object v4, v0

    .line 176
    check-cast v4, Lkao;

    .line 177
    .line 178
    iput-object v2, v4, Lkao;->f:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 179
    .line 180
    :cond_2
    move-object v2, v0

    .line 181
    check-cast v2, Lkao;

    .line 182
    .line 183
    iget-object v2, v2, Lkao;->f:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 184
    .line 185
    if-eqz v2, :cond_6

    .line 186
    .line 187
    iget v2, v2, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;->gesture:I

    .line 188
    .line 189
    if-eq v2, v12, :cond_3

    .line 190
    .line 191
    if-ne v2, v11, :cond_6

    .line 192
    .line 193
    :cond_3
    move v2, v8

    .line 194
    goto :goto_0

    .line 195
    :cond_4
    invoke-virtual {v3}, Lmqo;->size()I

    .line 196
    .line 197
    .line 198
    move-result v2

    .line 199
    if-gt v2, v8, :cond_5

    .line 200
    .line 201
    move-object v2, v0

    .line 202
    check-cast v2, Lkao;

    .line 203
    .line 204
    iget-boolean v2, v2, Lkao;->u:Z

    .line 205
    .line 206
    if-eqz v2, :cond_6

    .line 207
    .line 208
    :cond_5
    move-object v2, v0

    .line 209
    check-cast v2, Lkao;

    .line 210
    .line 211
    iget-object v2, v2, Lkao;->g:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 212
    .line 213
    move-object v4, v0

    .line 214
    check-cast v4, Lkao;

    .line 215
    .line 216
    iput-object v2, v4, Lkao;->f:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 217
    .line 218
    :cond_6
    move v2, v9

    .line 219
    :goto_0
    move-object v4, v0

    .line 220
    check-cast v4, Lkao;

    .line 221
    .line 222
    iget-object v4, v4, Lkao;->g:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 223
    .line 224
    move-object v13, v0

    .line 225
    check-cast v13, Lkao;

    .line 226
    .line 227
    iget-object v13, v13, Lkao;->f:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 228
    .line 229
    if-ne v4, v13, :cond_7

    .line 230
    .line 231
    if-eqz v4, :cond_7

    .line 232
    .line 233
    move v4, v8

    .line 234
    goto :goto_1

    .line 235
    :cond_7
    move v4, v9

    .line 236
    :goto_1
    move-object v13, v0

    .line 237
    check-cast v13, Lkao;

    .line 238
    .line 239
    iget-object v13, v13, Lkao;->B:Lacjv;

    .line 240
    .line 241
    xor-int/lit8 v14, v4, 0x1

    .line 242
    .line 243
    new-instance v15, Lqey;

    .line 244
    .line 245
    invoke-static {v14}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 246
    .line 247
    .line 248
    move-result-object v14

    .line 249
    move/from16 p0, v12

    .line 250
    .line 251
    const v12, 0x7fffffff

    .line 252
    .line 253
    .line 254
    const/16 v16, 0x4

    .line 255
    .line 256
    const/16 v5, -0x27a1

    .line 257
    .line 258
    invoke-direct {v15, v5, v10, v14, v12}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 259
    .line 260
    .line 261
    invoke-static {v15}, Lojj;->d(Lqey;)Lojj;

    .line 262
    .line 263
    .line 264
    move-result-object v5

    .line 265
    invoke-virtual {v13, v5}, Lacjv;->X(Lojj;)V

    .line 266
    .line 267
    .line 268
    if-eqz v4, :cond_8

    .line 269
    .line 270
    invoke-static {}, Lpmj;->g()Z

    .line 271
    .line 272
    .line 273
    move-result v5

    .line 274
    if-nez v5, :cond_8

    .line 275
    .line 276
    move-object v5, v0

    .line 277
    check-cast v5, Lkao;

    .line 278
    .line 279
    iget-boolean v5, v5, Lkao;->u:Z

    .line 280
    .line 281
    if-nez v5, :cond_8

    .line 282
    .line 283
    invoke-virtual {v13}, Lacjv;->V()V

    .line 284
    .line 285
    .line 286
    :cond_8
    if-eqz v4, :cond_c

    .line 287
    .line 288
    move-object v5, v0

    .line 289
    check-cast v5, Lkao;

    .line 290
    .line 291
    iget-object v5, v5, Lkao;->r:Lmqn;

    .line 292
    .line 293
    if-nez v5, :cond_c

    .line 294
    .line 295
    invoke-virtual {v3}, Lmqo;->a()Lmqn;

    .line 296
    .line 297
    .line 298
    move-result-object v5

    .line 299
    move-object v14, v0

    .line 300
    check-cast v14, Lkao;

    .line 301
    .line 302
    iput-object v5, v14, Lkao;->r:Lmqn;

    .line 303
    .line 304
    move-object v5, v0

    .line 305
    check-cast v5, Lkao;

    .line 306
    .line 307
    iget-object v5, v5, Lkao;->r:Lmqn;

    .line 308
    .line 309
    new-instance v14, Landroid/graphics/RectF;

    .line 310
    .line 311
    const/high16 v15, -0x31000000

    .line 312
    .line 313
    const/16 v17, 0x2

    .line 314
    .line 315
    const/4 v6, 0x0

    .line 316
    invoke-direct {v14, v15, v6, v6, v6}, Landroid/graphics/RectF;-><init>(FFFF)V

    .line 317
    .line 318
    .line 319
    invoke-virtual {v5}, Lmqn;->iterator()Ljava/util/Iterator;

    .line 320
    .line 321
    .line 322
    move-result-object v5

    .line 323
    :goto_2
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 324
    .line 325
    .line 326
    move-result v18

    .line 327
    if-eqz v18, :cond_a

    .line 328
    .line 329
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 330
    .line 331
    .line 332
    move-result-object v18

    .line 333
    move/from16 v19, v6

    .line 334
    .line 335
    move-object/from16 v6, v18

    .line 336
    .line 337
    check-cast v6, Lmqm;

    .line 338
    .line 339
    move/from16 v18, v15

    .line 340
    .line 341
    iget v15, v14, Landroid/graphics/RectF;->left:F

    .line 342
    .line 343
    cmpl-float v15, v15, v18

    .line 344
    .line 345
    if-nez v15, :cond_9

    .line 346
    .line 347
    iget v15, v6, Lmqm;->a:F

    .line 348
    .line 349
    iget v6, v6, Lmqm;->b:F

    .line 350
    .line 351
    invoke-virtual {v14, v15, v6, v15, v6}, Landroid/graphics/RectF;->set(FFFF)V

    .line 352
    .line 353
    .line 354
    goto :goto_3

    .line 355
    :cond_9
    iget v15, v6, Lmqm;->a:F

    .line 356
    .line 357
    iget v6, v6, Lmqm;->b:F

    .line 358
    .line 359
    invoke-virtual {v14, v15, v6}, Landroid/graphics/RectF;->union(FF)V

    .line 360
    .line 361
    .line 362
    :goto_3
    move/from16 v15, v18

    .line 363
    .line 364
    move/from16 v6, v19

    .line 365
    .line 366
    goto :goto_2

    .line 367
    :cond_a
    move/from16 v19, v6

    .line 368
    .line 369
    move-object v5, v0

    .line 370
    check-cast v5, Lkao;

    .line 371
    .line 372
    iget-object v5, v5, Lkao;->q:Ljava/util/ArrayList;

    .line 373
    .line 374
    invoke-virtual {v5}, Ljava/util/ArrayList;->isEmpty()Z

    .line 375
    .line 376
    .line 377
    move-result v5

    .line 378
    if-nez v5, :cond_b

    .line 379
    .line 380
    move-object v5, v0

    .line 381
    check-cast v5, Lkao;

    .line 382
    .line 383
    invoke-virtual {v5, v14}, Lkao;->a(Landroid/graphics/RectF;)F

    .line 384
    .line 385
    .line 386
    move-result v5

    .line 387
    cmpl-float v5, v5, v19

    .line 388
    .line 389
    if-lez v5, :cond_b

    .line 390
    .line 391
    move v5, v8

    .line 392
    goto :goto_4

    .line 393
    :cond_b
    move v5, v9

    .line 394
    :goto_4
    move-object v6, v0

    .line 395
    check-cast v6, Lkao;

    .line 396
    .line 397
    iget-object v6, v6, Lkao;->A:Lqhw;

    .line 398
    .line 399
    sget-object v14, Lrlj;->g:Lrlj;

    .line 400
    .line 401
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 402
    .line 403
    .line 404
    move-result-object v5

    .line 405
    new-array v15, v8, [Ljava/lang/Object;

    .line 406
    .line 407
    aput-object v5, v15, v9

    .line 408
    .line 409
    invoke-interface {v6, v14, v15}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 410
    .line 411
    .line 412
    goto :goto_5

    .line 413
    :cond_c
    const/16 v17, 0x2

    .line 414
    .line 415
    :goto_5
    if-eqz v4, :cond_d

    .line 416
    .line 417
    move-object v5, v0

    .line 418
    check-cast v5, Lkao;

    .line 419
    .line 420
    iget-object v5, v5, Lkao;->g:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 421
    .line 422
    iget-object v5, v5, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;->text:Lcom/google/android/libraries/handwriting/base/RecognitionResult;

    .line 423
    .line 424
    invoke-static {v5, v3}, Lhim;->a(Lcom/google/android/libraries/handwriting/base/RecognitionResult;Lmqo;)[I

    .line 425
    .line 426
    .line 427
    move-result-object v5

    .line 428
    goto :goto_6

    .line 429
    :cond_d
    invoke-virtual {v3}, Lmqo;->size()I

    .line 430
    .line 431
    .line 432
    move-result v5

    .line 433
    filled-new-array {v5}, [I

    .line 434
    .line 435
    .line 436
    move-result-object v5

    .line 437
    :goto_6
    new-instance v6, Lqey;

    .line 438
    .line 439
    const/16 v14, -0x2737

    .line 440
    .line 441
    invoke-direct {v6, v14, v10, v5, v12}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 442
    .line 443
    .line 444
    invoke-static {v6}, Lojj;->d(Lqey;)Lojj;

    .line 445
    .line 446
    .line 447
    move-result-object v6

    .line 448
    invoke-virtual {v13, v6}, Lacjv;->X(Lojj;)V

    .line 449
    .line 450
    .line 451
    if-eqz v2, :cond_e

    .line 452
    .line 453
    new-instance v2, Lqey;

    .line 454
    .line 455
    const v6, -0xaae63

    .line 456
    .line 457
    .line 458
    invoke-direct {v2, v6, v10, v10, v12}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 459
    .line 460
    .line 461
    invoke-static {v2}, Lojj;->d(Lqey;)Lojj;

    .line 462
    .line 463
    .line 464
    move-result-object v2

    .line 465
    invoke-virtual {v13, v2}, Lacjv;->X(Lojj;)V

    .line 466
    .line 467
    .line 468
    :cond_e
    if-eqz v4, :cond_17

    .line 469
    .line 470
    move-object v2, v0

    .line 471
    check-cast v2, Lkao;

    .line 472
    .line 473
    iget-object v2, v2, Lkao;->g:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 474
    .line 475
    if-eqz v2, :cond_17

    .line 476
    .line 477
    move-object v2, v0

    .line 478
    check-cast v2, Lkao;

    .line 479
    .line 480
    iget-boolean v2, v2, Lkao;->u:Z

    .line 481
    .line 482
    if-nez v2, :cond_17

    .line 483
    .line 484
    move-object v2, v0

    .line 485
    check-cast v2, Lkao;

    .line 486
    .line 487
    iget-object v2, v2, Lkao;->p:Lqzm;

    .line 488
    .line 489
    const v4, 0x7f140968

    .line 490
    .line 491
    .line 492
    invoke-virtual {v2, v4, v9}, Lcgm;->x(IZ)Z

    .line 493
    .line 494
    .line 495
    move-result v4

    .line 496
    if-eqz v4, :cond_17

    .line 497
    .line 498
    move-object v4, v0

    .line 499
    check-cast v4, Lkao;

    .line 500
    .line 501
    iget-object v4, v4, Lkao;->g:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 502
    .line 503
    iget-object v4, v4, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;->text:Lcom/google/android/libraries/handwriting/base/RecognitionResult;

    .line 504
    .line 505
    invoke-virtual {v4, v9}, Lcom/google/android/libraries/handwriting/base/RecognitionResult;->b(I)Lmql;

    .line 506
    .line 507
    .line 508
    move-result-object v4

    .line 509
    iget-object v4, v4, Lmql;->a:Ljava/lang/String;

    .line 510
    .line 511
    const v6, 0x7f140a5e

    .line 512
    .line 513
    .line 514
    invoke-virtual {v2, v6, v9}, Lqzm;->B(II)I

    .line 515
    .line 516
    .line 517
    move-result v2

    .line 518
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 519
    .line 520
    .line 521
    move-result v6

    .line 522
    const/4 v14, -0x1

    .line 523
    if-ge v6, v7, :cond_f

    .line 524
    .line 525
    move/from16 v18, v7

    .line 526
    .line 527
    goto :goto_8

    .line 528
    :cond_f
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m$1()Landroid/icu/text/BreakIterator;

    .line 529
    .line 530
    .line 531
    move-result-object v15

    .line 532
    invoke-static {v15, v4}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 533
    .line 534
    .line 535
    move/from16 v18, v7

    .line 536
    .line 537
    move v7, v8

    .line 538
    move v11, v9

    .line 539
    :goto_7
    invoke-static {v15, v7}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;I)I

    .line 540
    .line 541
    .line 542
    move-result v7

    .line 543
    if-eq v7, v14, :cond_11

    .line 544
    .line 545
    if-ge v11, v2, :cond_11

    .line 546
    .line 547
    add-int/lit8 v12, v6, -0x3

    .line 548
    .line 549
    if-gt v7, v12, :cond_10

    .line 550
    .line 551
    invoke-virtual {v4, v7}, Ljava/lang/String;->charAt(I)C

    .line 552
    .line 553
    .line 554
    move-result v12

    .line 555
    invoke-static {v12}, Ljava/lang/Character;->getType(C)I

    .line 556
    .line 557
    .line 558
    move-result v12

    .line 559
    invoke-virtual {v4, v7}, Ljava/lang/String;->charAt(I)C

    .line 560
    .line 561
    .line 562
    move-result v20

    .line 563
    invoke-static/range {v20 .. v20}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 564
    .line 565
    .line 566
    move-result v20

    .line 567
    if-nez v20, :cond_10

    .line 568
    .line 569
    const/16 v10, 0x17

    .line 570
    .line 571
    if-eq v12, v10, :cond_10

    .line 572
    .line 573
    const/16 v10, 0x14

    .line 574
    .line 575
    if-eq v12, v10, :cond_10

    .line 576
    .line 577
    const/16 v10, 0x16

    .line 578
    .line 579
    if-eq v12, v10, :cond_10

    .line 580
    .line 581
    const/16 v10, 0x1e

    .line 582
    .line 583
    if-eq v12, v10, :cond_10

    .line 584
    .line 585
    const/16 v10, 0x1d

    .line 586
    .line 587
    if-eq v12, v10, :cond_10

    .line 588
    .line 589
    const/16 v10, 0x15

    .line 590
    .line 591
    if-eq v12, v10, :cond_10

    .line 592
    .line 593
    const/16 v10, 0x18

    .line 594
    .line 595
    if-eq v12, v10, :cond_10

    .line 596
    .line 597
    add-int/lit8 v11, v11, 0x1

    .line 598
    .line 599
    if-eq v11, v2, :cond_12

    .line 600
    .line 601
    :cond_10
    goto :goto_7

    .line 602
    :cond_11
    :goto_8
    move v7, v9

    .line 603
    :cond_12
    if-lez v7, :cond_17

    .line 604
    .line 605
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 606
    .line 607
    .line 608
    move-result v2

    .line 609
    if-ge v7, v2, :cond_17

    .line 610
    .line 611
    array-length v2, v5

    .line 612
    if-lez v2, :cond_17

    .line 613
    .line 614
    aget v2, v5, v9

    .line 615
    .line 616
    invoke-virtual {v3}, Lmqo;->size()I

    .line 617
    .line 618
    .line 619
    move-result v6

    .line 620
    if-eq v2, v6, :cond_17

    .line 621
    .line 622
    invoke-virtual {v4, v9, v7}, Ljava/lang/String;->codePointCount(II)I

    .line 623
    .line 624
    .line 625
    move-result v2

    .line 626
    add-int/2addr v2, v14

    .line 627
    aget v2, v5, v2

    .line 628
    .line 629
    if-eq v2, v14, :cond_17

    .line 630
    .line 631
    invoke-virtual {v4, v9, v7}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 632
    .line 633
    .line 634
    move-result-object v4

    .line 635
    move-object v5, v0

    .line 636
    check-cast v5, Lkao;

    .line 637
    .line 638
    invoke-virtual {v5, v4, v8}, Lkao;->f(Ljava/lang/String;Z)V

    .line 639
    .line 640
    .line 641
    move-object v5, v0

    .line 642
    check-cast v5, Lkao;

    .line 643
    .line 644
    const/4 v6, 0x0

    .line 645
    iput-object v6, v5, Lkao;->g:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 646
    .line 647
    move-object v5, v0

    .line 648
    check-cast v5, Lkao;

    .line 649
    .line 650
    iput-object v6, v5, Lkao;->f:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 651
    .line 652
    move-object v5, v0

    .line 653
    check-cast v5, Lkao;

    .line 654
    .line 655
    iget-object v5, v5, Lkao;->d:Lkay;

    .line 656
    .line 657
    invoke-virtual {v5, v2, v4}, Lkay;->b(ILjava/lang/String;)V

    .line 658
    .line 659
    .line 660
    new-instance v5, Lqey;

    .line 661
    .line 662
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 663
    .line 664
    .line 665
    move-result-object v2

    .line 666
    const v6, -0xaae60

    .line 667
    .line 668
    .line 669
    const v7, 0x7fffffff

    .line 670
    .line 671
    .line 672
    const/4 v10, 0x0

    .line 673
    invoke-direct {v5, v6, v10, v2, v7}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 674
    .line 675
    .line 676
    invoke-static {v5}, Lojj;->d(Lqey;)Lojj;

    .line 677
    .line 678
    .line 679
    move-result-object v5

    .line 680
    invoke-virtual {v13, v5}, Lacjv;->X(Lojj;)V

    .line 681
    .line 682
    .line 683
    move-object v5, v0

    .line 684
    check-cast v5, Lkao;

    .line 685
    .line 686
    iget-object v5, v5, Lkao;->A:Lqhw;

    .line 687
    .line 688
    sget-object v6, Lrlj;->c:Lrlj;

    .line 689
    .line 690
    move-object v7, v0

    .line 691
    check-cast v7, Lkao;

    .line 692
    .line 693
    iget-object v7, v7, Lkao;->q:Ljava/util/ArrayList;

    .line 694
    .line 695
    move-object v10, v0

    .line 696
    check-cast v10, Lkao;

    .line 697
    .line 698
    invoke-virtual {v10}, Lkao;->d()Lpgo;

    .line 699
    .line 700
    .line 701
    move-result-object v10

    .line 702
    check-cast v0, Lkao;

    .line 703
    .line 704
    iget-object v0, v0, Lkao;->e:Ljava/util/ArrayList;

    .line 705
    .line 706
    const/4 v11, 0x7

    .line 707
    new-array v11, v11, [Ljava/lang/Object;

    .line 708
    .line 709
    aput-object v4, v11, v9

    .line 710
    .line 711
    aput-object v3, v11, v8

    .line 712
    .line 713
    aput-object v2, v11, v17

    .line 714
    .line 715
    aput-object v7, v11, v18

    .line 716
    .line 717
    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 718
    .line 719
    aput-object v2, v11, v16

    .line 720
    .line 721
    const/4 v2, 0x5

    .line 722
    aput-object v10, v11, v2

    .line 723
    .line 724
    aput-object v0, v11, p0

    .line 725
    .line 726
    invoke-interface {v5, v6, v11}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 727
    .line 728
    .line 729
    goto/16 :goto_9

    .line 730
    .line 731
    :cond_13
    move/from16 v18, v7

    .line 732
    .line 733
    const/16 v16, 0x4

    .line 734
    .line 735
    const/16 v17, 0x2

    .line 736
    .line 737
    iget-object v4, v2, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionResult;->candidates:Ljava/util/ArrayList;

    .line 738
    .line 739
    invoke-virtual {v4}, Ljava/util/ArrayList;->isEmpty()Z

    .line 740
    .line 741
    .line 742
    move-result v4

    .line 743
    if-nez v4, :cond_17

    .line 744
    .line 745
    move-object v4, v0

    .line 746
    check-cast v4, Lkao;

    .line 747
    .line 748
    iget-object v4, v4, Lkao;->i:Lpfg;

    .line 749
    .line 750
    if-eqz v4, :cond_17

    .line 751
    .line 752
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 753
    .line 754
    const/16 v6, 0x22

    .line 755
    .line 756
    if-lt v5, v6, :cond_17

    .line 757
    .line 758
    iget-object v2, v2, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionResult;->candidates:Ljava/util/ArrayList;

    .line 759
    .line 760
    invoke-virtual {v2, v9}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 761
    .line 762
    .line 763
    move-result-object v2

    .line 764
    check-cast v2, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 765
    .line 766
    iget v5, v2, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;->gesture:I

    .line 767
    .line 768
    move/from16 v7, v18

    .line 769
    .line 770
    if-eq v5, v7, :cond_14

    .line 771
    .line 772
    if-eq v5, v8, :cond_14

    .line 773
    .line 774
    move/from16 v7, v17

    .line 775
    .line 776
    if-eq v5, v7, :cond_14

    .line 777
    .line 778
    check-cast v0, Lkao;

    .line 779
    .line 780
    invoke-virtual {v0}, Lkao;->e()V

    .line 781
    .line 782
    .line 783
    goto/16 :goto_9

    .line 784
    .line 785
    :cond_14
    move-object v5, v0

    .line 786
    check-cast v5, Lkao;

    .line 787
    .line 788
    invoke-virtual {v5, v3}, Lkao;->b(Lmqo;)Landroid/graphics/RectF;

    .line 789
    .line 790
    .line 791
    move-result-object v5

    .line 792
    invoke-virtual {v5}, Landroid/graphics/RectF;->isEmpty()Z

    .line 793
    .line 794
    .line 795
    move-result v5
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 796
    if-nez v5, :cond_17

    .line 797
    .line 798
    :try_start_2
    new-instance v5, Landroid/os/CancellationSignal;

    .line 799
    .line 800
    invoke-direct {v5}, Landroid/os/CancellationSignal;-><init>()V

    .line 801
    .line 802
    .line 803
    move-object v7, v0

    .line 804
    check-cast v7, Lkao;

    .line 805
    .line 806
    iput-object v5, v7, Lkao;->j:Landroid/os/CancellationSignal;

    .line 807
    .line 808
    const-string v5, ""

    .line 809
    .line 810
    move-object v7, v0

    .line 811
    check-cast v7, Lkao;

    .line 812
    .line 813
    invoke-virtual {v7, v3}, Lkao;->b(Lmqo;)Landroid/graphics/RectF;

    .line 814
    .line 815
    .line 816
    move-result-object v7

    .line 817
    move-object v8, v0

    .line 818
    check-cast v8, Lkao;

    .line 819
    .line 820
    invoke-virtual {v8, v2, v5, v7, v3}, Lkao;->c(Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;Ljava/lang/String;Landroid/graphics/RectF;Lmqo;)Landroid/view/inputmethod/HandwritingGesture;

    .line 821
    .line 822
    .line 823
    move-result-object v2

    .line 824
    invoke-static {v2}, Low$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Z

    .line 825
    .line 826
    .line 827
    move-result v3

    .line 828
    if-eqz v3, :cond_17

    .line 829
    .line 830
    invoke-static {v2}, Low$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/view/inputmethod/PreviewableHandwritingGesture;

    .line 831
    .line 832
    .line 833
    move-result-object v2

    .line 834
    move-object v3, v0

    .line 835
    check-cast v3, Lkao;

    .line 836
    .line 837
    iget-object v3, v3, Lkao;->z:Ljava/util/Set;

    .line 838
    .line 839
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 840
    .line 841
    .line 842
    move-result-object v5

    .line 843
    invoke-interface {v3, v5}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 844
    .line 845
    .line 846
    move-result v3

    .line 847
    if-nez v3, :cond_15

    .line 848
    .line 849
    sget-object v3, Lrjt;->d:Lomh;

    .line 850
    .line 851
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 852
    .line 853
    .line 854
    move-result-object v3

    .line 855
    check-cast v3, Ljava/lang/Boolean;

    .line 856
    .line 857
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 858
    .line 859
    .line 860
    move-result v3

    .line 861
    if-eqz v3, :cond_17

    .line 862
    .line 863
    :cond_15
    check-cast v0, Lkao;

    .line 864
    .line 865
    iget-object v0, v0, Lkao;->j:Landroid/os/CancellationSignal;

    .line 866
    .line 867
    const-string v3, "InputConnectionWrapper.previewHandwritingGesture"

    .line 868
    .line 869
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 870
    .line 871
    .line 872
    check-cast v4, Lpez;

    .line 873
    .line 874
    iget-object v3, v4, Lpez;->b:Lpfw;
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 875
    .line 876
    :try_start_3
    iget-object v3, v3, Lpfw;->j:Lpfe;

    .line 877
    .line 878
    move-object v4, v3

    .line 879
    check-cast v4, Lpfp;

    .line 880
    .line 881
    invoke-virtual {v4}, Lpfp;->n()Landroid/view/inputmethod/InputConnection;

    .line 882
    .line 883
    .line 884
    move-result-object v4

    .line 885
    if-eqz v4, :cond_16

    .line 886
    .line 887
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 888
    .line 889
    if-lt v5, v6, :cond_16

    .line 890
    .line 891
    new-instance v5, Lnwf;

    .line 892
    .line 893
    move/from16 v6, v16

    .line 894
    .line 895
    invoke-direct {v5, v4, v2, v0, v6}, Lnwf;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 896
    .line 897
    .line 898
    check-cast v3, Lpfp;

    .line 899
    .line 900
    invoke-virtual {v3, v5}, Lpfp;->p(Ljava/lang/Runnable;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 901
    .line 902
    .line 903
    :cond_16
    :try_start_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 904
    .line 905
    .line 906
    goto :goto_9

    .line 907
    :catchall_0
    move-exception v0

    .line 908
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 909
    .line 910
    .line 911
    throw v0
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 912
    :catch_0
    move-exception v0

    .line 913
    move-object v7, v0

    .line 914
    :try_start_5
    sget-object v0, Lkao;->a:Lxhg;

    .line 915
    .line 916
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 917
    .line 918
    .line 919
    move-result-object v2

    .line 920
    const-string v4, "previewGestureResult"

    .line 921
    .line 922
    const-string v3, "com/google/android/apps/inputmethod/libs/stylus/HandwritingEventHandler"

    .line 923
    .line 924
    const-string v6, "HandwritingEventHandler.java"

    .line 925
    .line 926
    const/16 v5, 0x319

    .line 927
    .line 928
    invoke-static/range {v2 .. v7}, Ldkc;->g(Lxhu;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 929
    .line 930
    .line 931
    :cond_17
    :goto_9
    monitor-exit v1

    .line 932
    return-void

    .line 933
    :goto_a
    monitor-exit v1
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 934
    throw v0

    .line 935
    :catchall_1
    move-exception v0

    .line 936
    goto :goto_a
.end method
