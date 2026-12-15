.class final Logc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field final synthetic a:Lycb;

.field final synthetic b:Lycb;

.field final synthetic c:Lofw;

.field final synthetic d:Ljava/lang/Object;

.field final synthetic e:Loge;


# direct methods
.method public constructor <init>(Loge;Lycb;Lycb;Lofw;Ljava/lang/Object;)V
    .locals 0

    .line 1
    iput-object p2, p0, Logc;->a:Lycb;

    .line 2
    .line 3
    iput-object p3, p0, Logc;->b:Lycb;

    .line 4
    .line 5
    iput-object p4, p0, Logc;->c:Lofw;

    .line 6
    .line 7
    iput-object p5, p0, Logc;->d:Ljava/lang/Object;

    .line 8
    .line 9
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    iput-object p1, p0, Logc;->e:Loge;

    .line 13
    .line 14
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 15
    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    iget-object p0, p0, Logc;->e:Loge;

    .line 2
    .line 3
    iget-boolean v0, p0, Loge;->v:Z

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Loge;->a:Lxhg;

    .line 8
    .line 9
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    const/16 v4, 0x39f

    .line 14
    .line 15
    const-string v5, "EmojiPickerController.java"

    .line 16
    .line 17
    const-string v1, "Emoji picker data loading failed"

    .line 18
    .line 19
    const-string v2, "com/google/android/libraries/inputmethod/emoji/picker/EmojiPickerController$5"

    .line 20
    .line 21
    const-string v3, "onFailure"

    .line 22
    .line 23
    move-object v6, p1

    .line 24
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 25
    .line 26
    .line 27
    iget-object p0, p0, Loge;->c:Logd;

    .line 28
    .line 29
    if-eqz p0, :cond_0

    .line 30
    .line 31
    const/4 p1, 0x3

    .line 32
    invoke-interface {p0, p1}, Logd;->o(I)V

    .line 33
    .line 34
    .line 35
    :cond_0
    return-void
.end method

.method public final synthetic b(Ljava/lang/Object;)V
    .locals 22

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    check-cast v1, Ljava/lang/Void;

    .line 6
    .line 7
    iget-object v1, v0, Logc;->e:Loge;

    .line 8
    .line 9
    iget-boolean v2, v1, Loge;->v:Z

    .line 10
    .line 11
    if-nez v2, :cond_e

    .line 12
    .line 13
    iget-object v2, v1, Loge;->c:Logd;

    .line 14
    .line 15
    const/4 v3, 0x2

    .line 16
    if-eqz v2, :cond_0

    .line 17
    .line 18
    invoke-interface {v2, v3}, Logd;->o(I)V

    .line 19
    .line 20
    .line 21
    :cond_0
    iget-object v2, v0, Logc;->a:Lycb;

    .line 22
    .line 23
    sget-object v4, Lxed;->a:Lwyx;

    .line 24
    .line 25
    invoke-static {v2, v4}, Lpjh;->M(Lycb;Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    check-cast v2, Ljava/util/List;

    .line 30
    .line 31
    iget-object v5, v0, Logc;->b:Lycb;

    .line 32
    .line 33
    invoke-static {v5, v4}, Lpjh;->M(Lycb;Ljava/lang/Object;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v5

    .line 37
    check-cast v5, Lwyx;

    .line 38
    .line 39
    iget-object v6, v1, Loge;->o:Lj$/util/Optional;

    .line 40
    .line 41
    invoke-virtual {v6}, Lj$/util/Optional;->isPresent()Z

    .line 42
    .line 43
    .line 44
    move-result v7

    .line 45
    const/4 v8, 0x4

    .line 46
    const/4 v9, 0x1

    .line 47
    const/4 v10, 0x0

    .line 48
    if-eqz v7, :cond_5

    .line 49
    .line 50
    invoke-virtual {v6}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v6

    .line 54
    invoke-static {v5}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 55
    .line 56
    .line 57
    move-result-object v5

    .line 58
    new-instance v7, Lhsr;

    .line 59
    .line 60
    const/16 v11, 0xb

    .line 61
    .line 62
    invoke-direct {v7, v1, v6, v11}, Lhsr;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 63
    .line 64
    .line 65
    invoke-interface {v5, v7}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 66
    .line 67
    .line 68
    move-result-object v5

    .line 69
    sget-object v7, Lwwd;->a:Lj$/util/stream/Collector;

    .line 70
    .line 71
    invoke-interface {v5, v7}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v5

    .line 75
    check-cast v5, Lwyx;

    .line 76
    .line 77
    new-instance v11, Ljava/util/HashMap;

    .line 78
    .line 79
    invoke-direct {v11}, Ljava/util/HashMap;-><init>()V

    .line 80
    .line 81
    .line 82
    move v12, v10

    .line 83
    :goto_0
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 84
    .line 85
    .line 86
    move-result v13

    .line 87
    if-ge v12, v13, :cond_1

    .line 88
    .line 89
    invoke-interface {v2, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v13

    .line 93
    check-cast v13, Lwyx;

    .line 94
    .line 95
    invoke-static {v13}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 96
    .line 97
    .line 98
    move-result-object v13

    .line 99
    new-instance v14, Lhsr;

    .line 100
    .line 101
    const/16 v15, 0xc

    .line 102
    .line 103
    invoke-direct {v14, v1, v6, v15}, Lhsr;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 104
    .line 105
    .line 106
    invoke-interface {v13, v14}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 107
    .line 108
    .line 109
    move-result-object v13

    .line 110
    invoke-interface {v13, v7}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object v13

    .line 114
    check-cast v13, Lwyx;

    .line 115
    .line 116
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 117
    .line 118
    .line 119
    move-result-object v14

    .line 120
    invoke-virtual {v11, v14, v13}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    add-int/lit8 v12, v12, 0x1

    .line 124
    .line 125
    goto :goto_0

    .line 126
    :cond_1
    new-instance v2, Lwys;

    .line 127
    .line 128
    invoke-direct {v2, v8}, Lwym;-><init>(I)V

    .line 129
    .line 130
    .line 131
    new-instance v6, Lwys;

    .line 132
    .line 133
    invoke-direct {v6, v8}, Lwym;-><init>(I)V

    .line 134
    .line 135
    .line 136
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 137
    .line 138
    .line 139
    move-result-object v7

    .line 140
    invoke-virtual {v11, v7}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    move-result-object v12

    .line 144
    check-cast v12, Lwyx;

    .line 145
    .line 146
    if-nez v12, :cond_2

    .line 147
    .line 148
    sget-object v2, Loge;->a:Lxhg;

    .line 149
    .line 150
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 151
    .line 152
    .line 153
    move-result-object v2

    .line 154
    check-cast v2, Lxhd;

    .line 155
    .line 156
    const/16 v5, 0x3c9

    .line 157
    .line 158
    const-string v6, "EmojiPickerController.java"

    .line 159
    .line 160
    const-string v7, "com/google/android/libraries/inputmethod/emoji/picker/EmojiPickerController"

    .line 161
    .line 162
    const-string v11, "getAvailableEmojiListData"

    .line 163
    .line 164
    invoke-interface {v2, v7, v11, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 165
    .line 166
    .line 167
    move-result-object v2

    .line 168
    check-cast v2, Lxhd;

    .line 169
    .line 170
    const-string v5, "Doesn\'t have recent emojis placeholder"

    .line 171
    .line 172
    invoke-interface {v2, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 173
    .line 174
    .line 175
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 176
    .line 177
    .line 178
    move-result-object v2

    .line 179
    goto :goto_2

    .line 180
    :cond_2
    invoke-virtual {v6, v12}, Lwys;->h(Ljava/lang/Object;)V

    .line 181
    .line 182
    .line 183
    invoke-virtual {v2, v7}, Lwys;->h(Ljava/lang/Object;)V

    .line 184
    .line 185
    .line 186
    move v7, v9

    .line 187
    :goto_1
    invoke-virtual {v11}, Ljava/util/HashMap;->size()I

    .line 188
    .line 189
    .line 190
    move-result v12

    .line 191
    if-ge v7, v12, :cond_4

    .line 192
    .line 193
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 194
    .line 195
    .line 196
    move-result-object v12

    .line 197
    invoke-virtual {v11, v12}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    move-result-object v13

    .line 201
    check-cast v13, Lwyx;

    .line 202
    .line 203
    if-eqz v13, :cond_3

    .line 204
    .line 205
    invoke-virtual {v13}, Lwyx;->isEmpty()Z

    .line 206
    .line 207
    .line 208
    move-result v14

    .line 209
    if-nez v14, :cond_3

    .line 210
    .line 211
    invoke-virtual {v2, v12}, Lwys;->h(Ljava/lang/Object;)V

    .line 212
    .line 213
    .line 214
    invoke-virtual {v6, v13}, Lwys;->h(Ljava/lang/Object;)V

    .line 215
    .line 216
    .line 217
    :cond_3
    add-int/lit8 v7, v7, 0x1

    .line 218
    .line 219
    goto :goto_1

    .line 220
    :cond_4
    new-instance v7, Lzzx;

    .line 221
    .line 222
    invoke-virtual {v6}, Lwys;->g()Lwyx;

    .line 223
    .line 224
    .line 225
    move-result-object v6

    .line 226
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 227
    .line 228
    .line 229
    move-result-object v2

    .line 230
    invoke-direct {v7, v6, v5, v2}, Lzzx;-><init>(Ljava/lang/Object;Lwyn;Ljava/lang/Object;)V

    .line 231
    .line 232
    .line 233
    invoke-static {v7}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 234
    .line 235
    .line 236
    move-result-object v2

    .line 237
    :goto_2
    invoke-virtual {v2}, Lj$/util/Optional;->isEmpty()Z

    .line 238
    .line 239
    .line 240
    move-result v5

    .line 241
    if-nez v5, :cond_e

    .line 242
    .line 243
    iget-object v11, v1, Loge;->A:Loff;

    .line 244
    .line 245
    iget-object v12, v1, Loge;->b:Landroid/content/Context;

    .line 246
    .line 247
    new-instance v5, Loni;

    .line 248
    .line 249
    invoke-direct {v5, v2, v9}, Loni;-><init>(Ljava/lang/Object;I)V

    .line 250
    .line 251
    .line 252
    invoke-virtual {v1, v5}, Loge;->f(Lwrm;)Lwyx;

    .line 253
    .line 254
    .line 255
    move-result-object v13

    .line 256
    iget-object v14, v1, Loge;->d:Logx;

    .line 257
    .line 258
    iget-object v15, v1, Loge;->z:Logv;

    .line 259
    .line 260
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 261
    .line 262
    .line 263
    new-instance v5, Logb;

    .line 264
    .line 265
    invoke-direct {v5, v1, v10}, Logb;-><init>(Loge;I)V

    .line 266
    .line 267
    .line 268
    move-object/from16 v16, v5

    .line 269
    .line 270
    invoke-virtual/range {v11 .. v16}, Loff;->a(Landroid/content/Context;Lwyx;Logx;Logv;Logj;)V

    .line 271
    .line 272
    .line 273
    invoke-virtual {v2}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 274
    .line 275
    .line 276
    move-result-object v5

    .line 277
    check-cast v5, Lzzx;

    .line 278
    .line 279
    iget-object v5, v5, Lzzx;->c:Ljava/lang/Object;

    .line 280
    .line 281
    invoke-virtual {v2}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 282
    .line 283
    .line 284
    move-result-object v2

    .line 285
    check-cast v2, Lzzx;

    .line 286
    .line 287
    iget-object v2, v2, Lzzx;->a:Ljava/lang/Object;

    .line 288
    .line 289
    move-object/from16 v21, v5

    .line 290
    .line 291
    move-object v5, v2

    .line 292
    move-object/from16 v2, v21

    .line 293
    .line 294
    :cond_5
    iget-object v6, v1, Loge;->p:Lj$/util/Optional;

    .line 295
    .line 296
    invoke-virtual {v6}, Lj$/util/Optional;->isPresent()Z

    .line 297
    .line 298
    .line 299
    new-instance v6, Lwys;

    .line 300
    .line 301
    invoke-direct {v6, v8}, Lwym;-><init>(I)V

    .line 302
    .line 303
    .line 304
    iget-boolean v7, v1, Loge;->g:Z

    .line 305
    .line 306
    iget-boolean v1, v1, Loge;->f:Z

    .line 307
    .line 308
    const-string v11, "ItemViewDataUtils.createEmojiViewData"

    .line 309
    .line 310
    invoke-static {v11}, Lcii;->v(Ljava/lang/String;)V

    .line 311
    .line 312
    .line 313
    :try_start_0
    new-instance v11, Lwys;

    .line 314
    .line 315
    invoke-direct {v11, v8}, Lwym;-><init>(I)V

    .line 316
    .line 317
    .line 318
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 319
    .line 320
    .line 321
    move-result-object v17

    .line 322
    move v12, v10

    .line 323
    :goto_3
    invoke-interface/range {v17 .. v17}, Ljava/util/Iterator;->hasNext()Z

    .line 324
    .line 325
    .line 326
    move-result v13

    .line 327
    if-eqz v13, :cond_8

    .line 328
    .line 329
    invoke-interface/range {v17 .. v17}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 330
    .line 331
    .line 332
    move-result-object v13

    .line 333
    check-cast v13, Ljava/util/List;

    .line 334
    .line 335
    new-instance v14, Lwys;

    .line 336
    .line 337
    invoke-direct {v14, v8}, Lwym;-><init>(I)V

    .line 338
    .line 339
    .line 340
    invoke-interface {v13}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 341
    .line 342
    .line 343
    move-result-object v18

    .line 344
    move v13, v10

    .line 345
    :goto_4
    invoke-interface/range {v18 .. v18}, Ljava/util/Iterator;->hasNext()Z

    .line 346
    .line 347
    .line 348
    move-result v15

    .line 349
    if-eqz v15, :cond_7

    .line 350
    .line 351
    invoke-interface/range {v18 .. v18}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 352
    .line 353
    .line 354
    move-result-object v15

    .line 355
    check-cast v15, Loea;

    .line 356
    .line 357
    move-object/from16 v16, v11

    .line 358
    .line 359
    new-instance v11, Logy;

    .line 360
    .line 361
    add-int/lit8 v19, v13, 0x1

    .line 362
    .line 363
    move-object/from16 v20, v14

    .line 364
    .line 365
    iget-object v14, v15, Loea;->a:Ljava/lang/String;

    .line 366
    .line 367
    if-eqz v1, :cond_6

    .line 368
    .line 369
    iget-object v15, v15, Loea;->b:Lwyx;

    .line 370
    .line 371
    goto :goto_5

    .line 372
    :cond_6
    move-object v15, v4

    .line 373
    :goto_5
    move-object/from16 v8, v16

    .line 374
    .line 375
    move/from16 v16, v7

    .line 376
    .line 377
    move-object v7, v8

    .line 378
    move-object/from16 v8, v20

    .line 379
    .line 380
    invoke-direct/range {v11 .. v16}, Logy;-><init>(IILjava/lang/String;Lwyx;Z)V

    .line 381
    .line 382
    .line 383
    invoke-virtual {v8, v11}, Lwys;->h(Ljava/lang/Object;)V

    .line 384
    .line 385
    .line 386
    move-object v11, v7

    .line 387
    move-object v14, v8

    .line 388
    move/from16 v7, v16

    .line 389
    .line 390
    move/from16 v13, v19

    .line 391
    .line 392
    goto :goto_4

    .line 393
    :cond_7
    move/from16 v16, v7

    .line 394
    .line 395
    move-object v7, v11

    .line 396
    move-object v8, v14

    .line 397
    invoke-virtual {v8}, Lwys;->g()Lwyx;

    .line 398
    .line 399
    .line 400
    move-result-object v8

    .line 401
    invoke-virtual {v7, v8}, Lwys;->h(Ljava/lang/Object;)V

    .line 402
    .line 403
    .line 404
    add-int/lit8 v12, v12, 0x1

    .line 405
    .line 406
    move-object v11, v7

    .line 407
    move/from16 v7, v16

    .line 408
    .line 409
    const/4 v8, 0x4

    .line 410
    goto :goto_3

    .line 411
    :cond_8
    move-object v7, v11

    .line 412
    invoke-virtual {v7}, Lwys;->g()Lwyx;

    .line 413
    .line 414
    .line 415
    move-result-object v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 416
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 417
    .line 418
    .line 419
    invoke-virtual {v6, v1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 420
    .line 421
    .line 422
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 423
    .line 424
    .line 425
    iget-object v1, v0, Logc;->e:Loge;

    .line 426
    .line 427
    iget-object v2, v1, Loge;->j:Lj$/util/Optional;

    .line 428
    .line 429
    invoke-virtual {v2}, Lj$/util/Optional;->isPresent()Z

    .line 430
    .line 431
    .line 432
    iget-object v2, v0, Logc;->c:Lofw;

    .line 433
    .line 434
    invoke-virtual {v6}, Lwys;->g()Lwyx;

    .line 435
    .line 436
    .line 437
    move-result-object v4

    .line 438
    sget-object v6, Logg;->f:Lxhg;

    .line 439
    .line 440
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 441
    .line 442
    .line 443
    move-result-object v6

    .line 444
    check-cast v6, Lxhd;

    .line 445
    .line 446
    const/16 v7, 0x1ca

    .line 447
    .line 448
    const-string v8, "EmojiPickerCoreBodyAdapter.java"

    .line 449
    .line 450
    const-string v11, "com/google/android/libraries/inputmethod/emoji/picker/EmojiPickerCoreBodyAdapter"

    .line 451
    .line 452
    const-string v12, "updateEmojis"

    .line 453
    .line 454
    invoke-interface {v6, v11, v12, v7, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 455
    .line 456
    .line 457
    move-result-object v6

    .line 458
    check-cast v6, Lxhd;

    .line 459
    .line 460
    invoke-interface {v6}, Lxhd;->r()V

    .line 461
    .line 462
    .line 463
    iget v6, v2, Logg;->k:I

    .line 464
    .line 465
    iget v7, v2, Logg;->h:I

    .line 466
    .line 467
    new-instance v8, Lohh;

    .line 468
    .line 469
    invoke-direct {v8, v4, v6, v7}, Lohh;-><init>(Lwyx;II)V

    .line 470
    .line 471
    .line 472
    iput-object v8, v2, Logg;->s:Lohh;

    .line 473
    .line 474
    iget-object v4, v2, Logg;->s:Lohh;

    .line 475
    .line 476
    check-cast v5, Lwyx;

    .line 477
    .line 478
    invoke-virtual {v4, v5}, Lohh;->d(Lwyx;)V

    .line 479
    .line 480
    .line 481
    invoke-virtual {v2}, Logg;->gO()V

    .line 482
    .line 483
    .line 484
    iget-object v4, v1, Loge;->d:Logx;

    .line 485
    .line 486
    iget-object v6, v4, Logx;->j:Ljava/lang/CharSequence;

    .line 487
    .line 488
    if-eqz v6, :cond_b

    .line 489
    .line 490
    iget v4, v4, Logx;->s:I

    .line 491
    .line 492
    if-eq v4, v9, :cond_b

    .line 493
    .line 494
    invoke-interface {v6}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 495
    .line 496
    .line 497
    move-result-object v6

    .line 498
    iget-object v7, v1, Loge;->u:Lofw;

    .line 499
    .line 500
    const/4 v8, -0x1

    .line 501
    if-nez v7, :cond_9

    .line 502
    .line 503
    move v4, v8

    .line 504
    goto :goto_6

    .line 505
    :cond_9
    if-eq v4, v3, :cond_a

    .line 506
    .line 507
    move v9, v10

    .line 508
    :cond_a
    invoke-virtual {v7, v6, v9}, Logg;->B(Ljava/lang/String;Z)I

    .line 509
    .line 510
    .line 511
    move-result v4

    .line 512
    :goto_6
    if-eq v4, v8, :cond_b

    .line 513
    .line 514
    invoke-virtual {v2, v4}, Logg;->y(I)I

    .line 515
    .line 516
    .line 517
    move-result v0

    .line 518
    invoke-virtual {v1, v0, v3}, Loge;->q(II)V

    .line 519
    .line 520
    .line 521
    iget-object v0, v1, Loge;->t:Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;

    .line 522
    .line 523
    invoke-virtual {v0, v4, v10}, Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;->aL(II)V

    .line 524
    .line 525
    .line 526
    goto :goto_7

    .line 527
    :cond_b
    iget-boolean v4, v1, Loge;->r:Z

    .line 528
    .line 529
    if-eqz v4, :cond_e

    .line 530
    .line 531
    iget-boolean v4, v1, Loge;->s:Z

    .line 532
    .line 533
    if-eqz v4, :cond_e

    .line 534
    .line 535
    iput-boolean v10, v1, Loge;->r:Z

    .line 536
    .line 537
    iput-boolean v10, v1, Loge;->s:Z

    .line 538
    .line 539
    iget-object v0, v0, Logc;->d:Ljava/lang/Object;

    .line 540
    .line 541
    instance-of v4, v0, Ljava/util/Map;

    .line 542
    .line 543
    const/4 v6, 0x0

    .line 544
    if-eqz v4, :cond_c

    .line 545
    .line 546
    const-string v4, "initial_data"

    .line 547
    .line 548
    invoke-interface {v0, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 549
    .line 550
    .line 551
    move-result-object v0

    .line 552
    instance-of v4, v0, Lody;

    .line 553
    .line 554
    if-eqz v4, :cond_c

    .line 555
    .line 556
    move-object v6, v0

    .line 557
    check-cast v6, Lody;

    .line 558
    .line 559
    :cond_c
    if-eqz v6, :cond_d

    .line 560
    .line 561
    iget-object v0, v1, Loge;->t:Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;

    .line 562
    .line 563
    if-eqz v0, :cond_d

    .line 564
    .line 565
    iget v4, v6, Lody;->a:I

    .line 566
    .line 567
    invoke-virtual {v2, v4}, Logg;->y(I)I

    .line 568
    .line 569
    .line 570
    move-result v2

    .line 571
    invoke-virtual {v1, v2, v3}, Loge;->q(II)V

    .line 572
    .line 573
    .line 574
    iget v1, v6, Lody;->b:I

    .line 575
    .line 576
    invoke-virtual {v0, v4, v1}, Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;->aL(II)V

    .line 577
    .line 578
    .line 579
    goto :goto_7

    .line 580
    :cond_d
    invoke-virtual {v5}, Lwyx;->isEmpty()Z

    .line 581
    .line 582
    .line 583
    move-result v0

    .line 584
    invoke-virtual {v1, v0, v3}, Loge;->q(II)V

    .line 585
    .line 586
    .line 587
    :cond_e
    :goto_7
    return-void

    .line 588
    :catchall_0
    move-exception v0

    .line 589
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 590
    .line 591
    .line 592
    throw v0
.end method
