.class public final synthetic Lgbb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lgbb;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgbb;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lgbb;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x3

    .line 6
    const/16 v3, 0xb

    .line 7
    .line 8
    const/4 v4, 0x1

    .line 9
    packed-switch v1, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    move-object/from16 v1, p1

    .line 13
    .line 14
    check-cast v1, Lomm;

    .line 15
    .line 16
    iget-object v2, v1, Lomm;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 17
    .line 18
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 19
    .line 20
    .line 21
    move-result v2

    .line 22
    if-nez v2, :cond_c

    .line 23
    .line 24
    iget-object v0, v0, Lgbb;->a:Ljava/lang/Object;

    .line 25
    .line 26
    iget-object v1, v1, Lomm;->a:Lomf;

    .line 27
    .line 28
    invoke-interface {v1, v0}, Lomf;->flagUpdated(Lomh;)V

    .line 29
    .line 30
    .line 31
    return-void

    .line 32
    :pswitch_0
    move-object/from16 v1, p1

    .line 33
    .line 34
    check-cast v1, Ljava/lang/Boolean;

    .line 35
    .line 36
    sget-object v2, Lnul;->a:Lxhg;

    .line 37
    .line 38
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    check-cast v2, Lxhd;

    .line 43
    .line 44
    const-string v3, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataMddDownloader"

    .line 45
    .line 46
    const-string v5, "initInBackgroundAndAddCallback"

    .line 47
    .line 48
    const/16 v6, 0x11f

    .line 49
    .line 50
    const-string v7, "EmojiKitchenDataMddDownloader.java"

    .line 51
    .line 52
    invoke-interface {v2, v3, v5, v6, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    check-cast v2, Lxhd;

    .line 57
    .line 58
    const-string v3, "Successfully initialized emoji kitchen database: %s"

    .line 59
    .line 60
    invoke-interface {v2, v3, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    sget-object v1, Lntv;->c:Lntv;

    .line 64
    .line 65
    new-array v2, v4, [Ljava/lang/Object;

    .line 66
    .line 67
    sget-object v3, Lntw;->b:Lntw;

    .line 68
    .line 69
    const/4 v4, 0x0

    .line 70
    aput-object v3, v2, v4

    .line 71
    .line 72
    iget-object v0, v0, Lgbb;->a:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast v0, Lnul;

    .line 75
    .line 76
    iget-object v0, v0, Lnul;->j:Lqhw;

    .line 77
    .line 78
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    return-void

    .line 82
    :pswitch_1
    iget-object v0, v0, Lgbb;->a:Ljava/lang/Object;

    .line 83
    .line 84
    move-object v1, v0

    .line 85
    check-cast v1, Lnul;

    .line 86
    .line 87
    iget-object v3, v1, Lnul;->d:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 88
    .line 89
    move-object/from16 v5, p1

    .line 90
    .line 91
    check-cast v5, Ltwi;

    .line 92
    .line 93
    invoke-virtual {v3, v4}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 94
    .line 95
    .line 96
    if-nez v5, :cond_0

    .line 97
    .line 98
    sget-object v0, Lnul;->a:Lxhg;

    .line 99
    .line 100
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 101
    .line 102
    .line 103
    move-result-object v0

    .line 104
    check-cast v0, Lxhd;

    .line 105
    .line 106
    const-string v1, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataMddDownloader"

    .line 107
    .line 108
    const-string v2, "onDataDownloaded"

    .line 109
    .line 110
    const/16 v3, 0xb0

    .line 111
    .line 112
    const-string v4, "EmojiKitchenDataMddDownloader.java"

    .line 113
    .line 114
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    check-cast v0, Lxhd;

    .line 119
    .line 120
    const-string v1, "Client file group is null."

    .line 121
    .line 122
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    sget-object v0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 126
    .line 127
    const-string v1, "onDataDownloaded: clientFileGroup is null."

    .line 128
    .line 129
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 130
    .line 131
    .line 132
    return-void

    .line 133
    :cond_0
    iget-object v3, v1, Lnul;->k:Ltwi;

    .line 134
    .line 135
    if-eqz v3, :cond_1

    .line 136
    .line 137
    iget v3, v3, Ltwi;->f:I

    .line 138
    .line 139
    iget v6, v5, Ltwi;->f:I

    .line 140
    .line 141
    if-ne v3, v6, :cond_1

    .line 142
    .line 143
    sget-object v0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 144
    .line 145
    iget v1, v5, Ltwi;->f:I

    .line 146
    .line 147
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 148
    .line 149
    .line 150
    move-result-object v1

    .line 151
    const-string v2, "onDataDownloaded: skipped same dataVersion=%d."

    .line 152
    .line 153
    invoke-virtual {v0, v2, v1}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 154
    .line 155
    .line 156
    return-void

    .line 157
    :cond_1
    iput-object v5, v1, Lnul;->k:Ltwi;

    .line 158
    .line 159
    sget-object v3, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 160
    .line 161
    iget v6, v5, Ltwi;->f:I

    .line 162
    .line 163
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 164
    .line 165
    .line 166
    move-result-object v6

    .line 167
    iget-object v7, v5, Ltwi;->h:Laaxu;

    .line 168
    .line 169
    invoke-interface {v7}, Laaxu;->size()I

    .line 170
    .line 171
    .line 172
    move-result v7

    .line 173
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 174
    .line 175
    .line 176
    move-result-object v7

    .line 177
    const-string v8, "onDataDownloaded: scheduling init (dataVersion=%d, fileCount=%d)."

    .line 178
    .line 179
    invoke-virtual {v3, v8, v6, v7}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 180
    .line 181
    .line 182
    iget v3, v5, Ltwi;->f:I

    .line 183
    .line 184
    new-instance v6, Lnuj;

    .line 185
    .line 186
    invoke-direct {v6, v1, v5}, Lnuj;-><init>(Lnul;Ltwi;)V

    .line 187
    .line 188
    .line 189
    iget-object v5, v1, Lnul;->f:Ljava/util/concurrent/Executor;

    .line 190
    .line 191
    sget-object v7, Lorm;->a:Lxhg;

    .line 192
    .line 193
    new-instance v7, Lycw;

    .line 194
    .line 195
    invoke-direct {v7, v6}, Lycw;-><init>(Lyag;)V

    .line 196
    .line 197
    .line 198
    invoke-interface {v5, v7}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 199
    .line 200
    .line 201
    invoke-static {v7}, Lorm;->i(Lycb;)Lorm;

    .line 202
    .line 203
    .line 204
    move-result-object v6

    .line 205
    new-instance v7, Lorv;

    .line 206
    .line 207
    invoke-direct {v7}, Lorv;-><init>()V

    .line 208
    .line 209
    .line 210
    new-instance v8, Lgbb;

    .line 211
    .line 212
    const/16 v9, 0x13

    .line 213
    .line 214
    invoke-direct {v8, v0, v9}, Lgbb;-><init>(Ljava/lang/Object;I)V

    .line 215
    .line 216
    .line 217
    invoke-virtual {v7, v8}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 218
    .line 219
    .line 220
    new-instance v8, Lgms;

    .line 221
    .line 222
    const/4 v9, 0x2

    .line 223
    invoke-direct {v8, v0, v3, v9}, Lgms;-><init>(Ljava/lang/Object;II)V

    .line 224
    .line 225
    .line 226
    invoke-virtual {v7, v8}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 227
    .line 228
    .line 229
    new-instance v8, Lgms;

    .line 230
    .line 231
    invoke-direct {v8, v0, v3, v2}, Lgms;-><init>(Ljava/lang/Object;II)V

    .line 232
    .line 233
    .line 234
    invoke-virtual {v7, v8}, Lorv;->b(Ljava/util/function/Consumer;)V

    .line 235
    .line 236
    .line 237
    iput-object v5, v7, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 238
    .line 239
    invoke-virtual {v7}, Lorv;->a()Lorh;

    .line 240
    .line 241
    .line 242
    move-result-object v0

    .line 243
    invoke-virtual {v6, v0}, Lorm;->E(Lorh;)V

    .line 244
    .line 245
    .line 246
    invoke-virtual {v6}, Lorm;->m()Lorm;

    .line 247
    .line 248
    .line 249
    move-result-object v0

    .line 250
    iput-object v0, v1, Lnul;->l:Lorm;

    .line 251
    .line 252
    iget-object v0, v1, Lnul;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 253
    .line 254
    invoke-virtual {v0, v4}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 255
    .line 256
    .line 257
    return-void

    .line 258
    :pswitch_2
    move-object/from16 v1, p1

    .line 259
    .line 260
    check-cast v1, Ljava/lang/Boolean;

    .line 261
    .line 262
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 263
    .line 264
    .line 265
    move-result v1

    .line 266
    iget-object v0, v0, Lgbb;->a:Ljava/lang/Object;

    .line 267
    .line 268
    check-cast v0, Lkuc;

    .line 269
    .line 270
    iget-object v0, v0, Lkuc;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 271
    .line 272
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 273
    .line 274
    .line 275
    return-void

    .line 276
    :pswitch_3
    move-object/from16 v1, p1

    .line 277
    .line 278
    check-cast v1, Lojj;

    .line 279
    .line 280
    iget-object v0, v0, Lgbb;->a:Ljava/lang/Object;

    .line 281
    .line 282
    invoke-interface {v0, v1}, Lsmi;->f(Lojj;)V

    .line 283
    .line 284
    .line 285
    return-void

    .line 286
    :pswitch_4
    move-object/from16 v1, p1

    .line 287
    .line 288
    check-cast v1, Lfyv;

    .line 289
    .line 290
    invoke-virtual {v1}, Lfyv;->i()Z

    .line 291
    .line 292
    .line 293
    move-result v2

    .line 294
    if-nez v2, :cond_c

    .line 295
    .line 296
    iget-object v0, v0, Lgbb;->a:Ljava/lang/Object;

    .line 297
    .line 298
    check-cast v0, Ljjv;

    .line 299
    .line 300
    iget-object v2, v0, Ljjv;->g:Ljava/util/concurrent/atomic/AtomicReference;

    .line 301
    .line 302
    invoke-virtual {v2, v1}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 303
    .line 304
    .line 305
    move-result-object v2

    .line 306
    check-cast v2, Lfyv;

    .line 307
    .line 308
    invoke-virtual {v1, v2}, Lfyv;->equals(Ljava/lang/Object;)Z

    .line 309
    .line 310
    .line 311
    move-result v3

    .line 312
    if-nez v3, :cond_2

    .line 313
    .line 314
    iget-object v0, v0, Ljjv;->h:Ljava/util/Set;

    .line 315
    .line 316
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 317
    .line 318
    .line 319
    move-result-object v0

    .line 320
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 321
    .line 322
    .line 323
    move-result v3

    .line 324
    if-eqz v3, :cond_2

    .line 325
    .line 326
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 327
    .line 328
    .line 329
    move-result-object v3

    .line 330
    check-cast v3, Ladxy;

    .line 331
    .line 332
    iget-object v3, v3, Ladxy;->a:Ljava/lang/Object;

    .line 333
    .line 334
    check-cast v3, Ljjq;

    .line 335
    .line 336
    invoke-virtual {v3}, Ljjq;->b()V

    .line 337
    .line 338
    .line 339
    goto :goto_0

    .line 340
    :cond_2
    if-eqz v2, :cond_c

    .line 341
    .line 342
    if-eq v2, v1, :cond_c

    .line 343
    .line 344
    invoke-virtual {v2}, Lfyv;->close()V

    .line 345
    .line 346
    .line 347
    return-void

    .line 348
    :pswitch_5
    move-object/from16 v1, p1

    .line 349
    .line 350
    check-cast v1, Ltwi;

    .line 351
    .line 352
    const-string v3, "EmojiKitchenRankerDownloader.java"

    .line 353
    .line 354
    if-nez v1, :cond_3

    .line 355
    .line 356
    sget-object v0, Ljib;->a:Lxhg;

    .line 357
    .line 358
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 359
    .line 360
    .line 361
    move-result-object v0

    .line 362
    check-cast v0, Lxhd;

    .line 363
    .line 364
    const-string v1, "com/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerDownloader"

    .line 365
    .line 366
    const-string v2, "onDataDownloaded"

    .line 367
    .line 368
    const/16 v4, 0x5c

    .line 369
    .line 370
    invoke-interface {v0, v1, v2, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 371
    .line 372
    .line 373
    move-result-object v0

    .line 374
    check-cast v0, Lxhd;

    .line 375
    .line 376
    const-string v1, "Client file group is null."

    .line 377
    .line 378
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 379
    .line 380
    .line 381
    return-void

    .line 382
    :cond_3
    iget-object v0, v0, Lgbb;->a:Ljava/lang/Object;

    .line 383
    .line 384
    sget-object v4, Ljib;->a:Lxhg;

    .line 385
    .line 386
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 387
    .line 388
    .line 389
    move-result-object v4

    .line 390
    check-cast v4, Lxhd;

    .line 391
    .line 392
    const-string v5, "com/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerDownloader"

    .line 393
    .line 394
    const-string v6, "onDataDownloaded"

    .line 395
    .line 396
    const/16 v7, 0x61

    .line 397
    .line 398
    invoke-interface {v4, v5, v6, v7, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 399
    .line 400
    .line 401
    move-result-object v3

    .line 402
    check-cast v3, Lxhd;

    .line 403
    .line 404
    const-string v4, "Client file group is ready"

    .line 405
    .line 406
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 407
    .line 408
    .line 409
    check-cast v0, Ljib;

    .line 410
    .line 411
    iget-object v0, v0, Ljib;->c:Ljid;

    .line 412
    .line 413
    iget-object v3, v0, Ljid;->e:Lorm;

    .line 414
    .line 415
    if-eqz v3, :cond_4

    .line 416
    .line 417
    invoke-virtual {v3}, Lorm;->C()Z

    .line 418
    .line 419
    .line 420
    move-result v3

    .line 421
    if-nez v3, :cond_c

    .line 422
    .line 423
    :cond_4
    iget-object v3, v0, Ljid;->b:Lycf;

    .line 424
    .line 425
    new-instance v4, Lgbc;

    .line 426
    .line 427
    invoke-direct {v4, v0, v1, v2}, Lgbc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 428
    .line 429
    .line 430
    invoke-interface {v3, v4}, Lycf;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 431
    .line 432
    .line 433
    move-result-object v1

    .line 434
    invoke-static {v1}, Lorm;->i(Lycb;)Lorm;

    .line 435
    .line 436
    .line 437
    move-result-object v1

    .line 438
    iput-object v1, v0, Ljid;->e:Lorm;

    .line 439
    .line 440
    return-void

    .line 441
    :pswitch_6
    move-object/from16 v1, p1

    .line 442
    .line 443
    check-cast v1, Ljava/lang/String;

    .line 444
    .line 445
    invoke-static {}, Lphn;->a()Lwyx;

    .line 446
    .line 447
    .line 448
    move-result-object v1

    .line 449
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 450
    .line 451
    .line 452
    move-result v2

    .line 453
    if-nez v2, :cond_c

    .line 454
    .line 455
    iget-object v0, v0, Lgbb;->a:Ljava/lang/Object;

    .line 456
    .line 457
    new-instance v2, Lbwq;

    .line 458
    .line 459
    invoke-direct {v2, v0, v1, v3}, Lbwq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 460
    .line 461
    .line 462
    check-cast v0, Ljek;

    .line 463
    .line 464
    iget-object v0, v0, Ljek;->c:Lycf;

    .line 465
    .line 466
    invoke-interface {v0, v2}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 467
    .line 468
    .line 469
    return-void

    .line 470
    :pswitch_7
    move-object/from16 v1, p1

    .line 471
    .line 472
    check-cast v1, Lwyx;

    .line 473
    .line 474
    iget-object v0, v0, Lgbb;->a:Ljava/lang/Object;

    .line 475
    .line 476
    check-cast v0, Linf;

    .line 477
    .line 478
    iput-object v1, v0, Linf;->e:Lwyx;

    .line 479
    .line 480
    return-void

    .line 481
    :pswitch_8
    move-object/from16 v1, p1

    .line 482
    .line 483
    check-cast v1, Ljava/lang/String;

    .line 484
    .line 485
    iget-object v0, v0, Lgbb;->a:Ljava/lang/Object;

    .line 486
    .line 487
    check-cast v0, Laawz;

    .line 488
    .line 489
    invoke-virtual {v0}, Laawz;->O()V

    .line 490
    .line 491
    .line 492
    iget-object v0, v0, Laawz;->b:Laaxe;

    .line 493
    .line 494
    check-cast v0, Lxsm;

    .line 495
    .line 496
    sget-object v2, Lxsm;->a:Lxsm;

    .line 497
    .line 498
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 499
    .line 500
    .line 501
    iget-object v2, v0, Lxsm;->d:Laaxu;

    .line 502
    .line 503
    invoke-interface {v2}, Laaxu;->c()Z

    .line 504
    .line 505
    .line 506
    move-result v3

    .line 507
    if-nez v3, :cond_5

    .line 508
    .line 509
    invoke-static {v2}, Laaxe;->E(Laaxu;)Laaxu;

    .line 510
    .line 511
    .line 512
    move-result-object v2

    .line 513
    iput-object v2, v0, Lxsm;->d:Laaxu;

    .line 514
    .line 515
    :cond_5
    iget-object v0, v0, Lxsm;->d:Laaxu;

    .line 516
    .line 517
    invoke-interface {v0, v1}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 518
    .line 519
    .line 520
    return-void

    .line 521
    :pswitch_9
    move-object/from16 v1, p1

    .line 522
    .line 523
    check-cast v1, Lojj;

    .line 524
    .line 525
    iget-object v0, v0, Lgbb;->a:Ljava/lang/Object;

    .line 526
    .line 527
    invoke-interface {v0, v1}, Lozz;->h(Lojj;)V

    .line 528
    .line 529
    .line 530
    return-void

    .line 531
    :pswitch_a
    move-object/from16 v1, p1

    .line 532
    .line 533
    check-cast v1, Ljava/lang/String;

    .line 534
    .line 535
    iget-object v0, v0, Lgbb;->a:Ljava/lang/Object;

    .line 536
    .line 537
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 538
    .line 539
    .line 540
    return-void

    .line 541
    :pswitch_b
    move-object/from16 v1, p1

    .line 542
    .line 543
    check-cast v1, Ljava/lang/String;

    .line 544
    .line 545
    iget-object v0, v0, Lgbb;->a:Ljava/lang/Object;

    .line 546
    .line 547
    check-cast v0, Ljava/util/ArrayList;

    .line 548
    .line 549
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 550
    .line 551
    .line 552
    return-void

    .line 553
    :pswitch_c
    move-object/from16 v1, p1

    .line 554
    .line 555
    check-cast v1, Lxaf;

    .line 556
    .line 557
    iget-object v0, v0, Lgbb;->a:Ljava/lang/Object;

    .line 558
    .line 559
    check-cast v0, Lhmj;

    .line 560
    .line 561
    invoke-virtual {v0}, Lhmj;->f()V

    .line 562
    .line 563
    .line 564
    return-void

    .line 565
    :pswitch_d
    move-object/from16 v1, p1

    .line 566
    .line 567
    check-cast v1, Ljava/lang/String;

    .line 568
    .line 569
    iget-object v0, v0, Lgbb;->a:Ljava/lang/Object;

    .line 570
    .line 571
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/hint/CentralizedHintManager;

    .line 572
    .line 573
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/hint/CentralizedHintManager;->a:Loxu;

    .line 574
    .line 575
    if-eqz v0, :cond_c

    .line 576
    .line 577
    iget-object v2, v0, Loxu;->c:Ljava/util/Map;

    .line 578
    .line 579
    invoke-interface {v2, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 580
    .line 581
    .line 582
    move-result-object v3

    .line 583
    check-cast v3, Loxt;

    .line 584
    .line 585
    if-eqz v3, :cond_c

    .line 586
    .line 587
    iget-boolean v4, v3, Loxt;->d:Z

    .line 588
    .line 589
    if-nez v4, :cond_c

    .line 590
    .line 591
    iget-object v4, v0, Loxu;->d:Lhka;

    .line 592
    .line 593
    invoke-virtual {v4, v1}, Lhka;->b(Ljava/lang/String;)Loyz;

    .line 594
    .line 595
    .line 596
    move-result-object v4

    .line 597
    if-eqz v4, :cond_c

    .line 598
    .line 599
    iget-boolean v5, v4, Loyz;->G:Z

    .line 600
    .line 601
    if-eqz v5, :cond_c

    .line 602
    .line 603
    iget-object v4, v4, Loyz;->o:Lj$/time/Duration;

    .line 604
    .line 605
    invoke-virtual {v4}, Lj$/time/Duration;->isZero()Z

    .line 606
    .line 607
    .line 608
    move-result v5

    .line 609
    if-nez v5, :cond_c

    .line 610
    .line 611
    iget-object v5, v0, Loxu;->a:Lmph;

    .line 612
    .line 613
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 614
    .line 615
    .line 616
    move-result-object v6

    .line 617
    invoke-virtual {v6}, Lj$/time/Instant;->toEpochMilli()J

    .line 618
    .line 619
    .line 620
    move-result-wide v6

    .line 621
    invoke-interface {v5}, Lmph;->d()Lj$/time/Duration;

    .line 622
    .line 623
    .line 624
    move-result-object v5

    .line 625
    invoke-virtual {v5}, Lj$/time/Duration;->toMillis()J

    .line 626
    .line 627
    .line 628
    move-result-wide v8

    .line 629
    invoke-virtual {v4}, Lj$/time/Duration;->toMillis()J

    .line 630
    .line 631
    .line 632
    move-result-wide v10

    .line 633
    add-long/2addr v8, v10

    .line 634
    iget-wide v10, v3, Loxt;->c:J

    .line 635
    .line 636
    cmp-long v5, v8, v10

    .line 637
    .line 638
    if-lez v5, :cond_c

    .line 639
    .line 640
    new-instance v5, Loxs;

    .line 641
    .line 642
    invoke-direct {v5, v3}, Loxs;-><init>(Loxt;)V

    .line 643
    .line 644
    .line 645
    invoke-virtual {v5, v6, v7}, Loxs;->g(J)V

    .line 646
    .line 647
    .line 648
    invoke-virtual {v5, v8, v9}, Loxs;->b(J)V

    .line 649
    .line 650
    .line 651
    invoke-virtual {v5}, Loxs;->e()V

    .line 652
    .line 653
    .line 654
    invoke-virtual {v5}, Loxs;->f()V

    .line 655
    .line 656
    .line 657
    invoke-virtual {v5}, Loxs;->h()V

    .line 658
    .line 659
    .line 660
    invoke-virtual {v5}, Loxs;->a()Loxt;

    .line 661
    .line 662
    .line 663
    move-result-object v3

    .line 664
    invoke-interface {v2, v1, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 665
    .line 666
    .line 667
    invoke-virtual {v4}, Lj$/time/Duration;->toMillis()J

    .line 668
    .line 669
    .line 670
    move-result-wide v1

    .line 671
    invoke-virtual {v0, v1, v2}, Loxu;->a(J)V

    .line 672
    .line 673
    .line 674
    return-void

    .line 675
    :pswitch_e
    move-object/from16 v1, p1

    .line 676
    .line 677
    check-cast v1, Lfyv;

    .line 678
    .line 679
    iget-object v0, v0, Lgbb;->a:Ljava/lang/Object;

    .line 680
    .line 681
    if-eqz v1, :cond_c

    .line 682
    .line 683
    move-object v2, v0

    .line 684
    check-cast v2, Lglr;

    .line 685
    .line 686
    iget-object v3, v2, Lglr;->e:Ljava/lang/Object;

    .line 687
    .line 688
    monitor-enter v3

    .line 689
    :try_start_0
    move-object v4, v0

    .line 690
    check-cast v4, Lglr;

    .line 691
    .line 692
    iget-object v4, v4, Lglr;->f:Lfyv;

    .line 693
    .line 694
    check-cast v0, Lglr;

    .line 695
    .line 696
    iput-object v1, v0, Lglr;->f:Lfyv;

    .line 697
    .line 698
    monitor-exit v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 699
    invoke-virtual {v1, v4}, Lfyv;->equals(Ljava/lang/Object;)Z

    .line 700
    .line 701
    .line 702
    move-result v0

    .line 703
    if-nez v0, :cond_b

    .line 704
    .line 705
    iget-object v2, v2, Lglr;->g:Ljava/util/Set;

    .line 706
    .line 707
    monitor-enter v2

    .line 708
    :try_start_1
    invoke-static {v2}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 709
    .line 710
    .line 711
    move-result-object v0

    .line 712
    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 713
    invoke-virtual {v0}, Lxaf;->k()Lxfo;

    .line 714
    .line 715
    .line 716
    move-result-object v2

    .line 717
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 718
    .line 719
    .line 720
    move-result v0

    .line 721
    if-eqz v0, :cond_b

    .line 722
    .line 723
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 724
    .line 725
    .line 726
    move-result-object v0

    .line 727
    check-cast v0, Ladxy;

    .line 728
    .line 729
    iget-object v0, v0, Ladxy;->a:Ljava/lang/Object;

    .line 730
    .line 731
    move-object v3, v0

    .line 732
    check-cast v3, Lglf;

    .line 733
    .line 734
    iget-object v0, v3, Lglf;->h:Lglr;

    .line 735
    .line 736
    invoke-virtual {v0}, Lglr;->d()Lwrk;

    .line 737
    .line 738
    .line 739
    move-result-object v0

    .line 740
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 741
    .line 742
    .line 743
    move-result v5

    .line 744
    if-nez v5, :cond_6

    .line 745
    .line 746
    sget-object v0, Lglf;->a:Lxhg;

    .line 747
    .line 748
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 749
    .line 750
    .line 751
    move-result-object v0

    .line 752
    check-cast v0, Lxhd;

    .line 753
    .line 754
    const-string v3, "com/google/android/apps/inputmethod/libs/expression/contentcache/ContentCacheModule"

    .line 755
    .line 756
    const-string v5, "updateKeywordSetAndMaybeScheduleContentDownload"

    .line 757
    .line 758
    const/16 v6, 0x17f

    .line 759
    .line 760
    const-string v7, "ContentCacheModule.java"

    .line 761
    .line 762
    invoke-interface {v0, v3, v5, v6, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 763
    .line 764
    .line 765
    move-result-object v0

    .line 766
    check-cast v0, Lxhd;

    .line 767
    .line 768
    const-string v3, "Failed to obtain metadata file"

    .line 769
    .line 770
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 771
    .line 772
    .line 773
    goto/16 :goto_5

    .line 774
    .line 775
    :cond_6
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 776
    .line 777
    .line 778
    move-result-object v5

    .line 779
    iget-object v6, v3, Lglf;->d:Lqhw;

    .line 780
    .line 781
    check-cast v5, Lglq;

    .line 782
    .line 783
    invoke-static {v5, v6}, Lgmb;->a(Lglq;Lqhw;)Lgmb;

    .line 784
    .line 785
    .line 786
    move-result-object v5

    .line 787
    iget-object v7, v3, Lglf;->k:Llut;

    .line 788
    .line 789
    iget-object v8, v5, Lgmb;->b:Lxaf;

    .line 790
    .line 791
    invoke-virtual {v7, v8}, Llut;->L(Lxaf;)V

    .line 792
    .line 793
    .line 794
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 795
    .line 796
    .line 797
    move-result-object v0

    .line 798
    check-cast v0, Lglq;

    .line 799
    .line 800
    iget v0, v0, Lglq;->b:I

    .line 801
    .line 802
    iget-object v7, v3, Lglf;->c:Landroid/content/Context;

    .line 803
    .line 804
    new-instance v9, Ljava/io/File;

    .line 805
    .line 806
    new-instance v10, Ljava/io/File;

    .line 807
    .line 808
    invoke-virtual {v7}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 809
    .line 810
    .line 811
    move-result-object v11

    .line 812
    const-string v12, "contentsuggestion"

    .line 813
    .line 814
    invoke-direct {v10, v11, v12}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 815
    .line 816
    .line 817
    const-string v11, "keyword_images_mapping"

    .line 818
    .line 819
    invoke-direct {v9, v10, v11}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 820
    .line 821
    .line 822
    const-string v15, "ContentCacheModule.java"

    .line 823
    .line 824
    :try_start_2
    new-instance v10, Ljava/io/FileInputStream;

    .line 825
    .line 826
    invoke-direct {v10, v9}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V
    :try_end_2
    .catch Ljava/io/FileNotFoundException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 827
    .line 828
    .line 829
    :try_start_3
    invoke-static {}, Laawt;->a()Laawt;

    .line 830
    .line 831
    .line 832
    move-result-object v9

    .line 833
    sget-object v11, Lglj;->a:Lglj;

    .line 834
    .line 835
    sget v12, Laawj;->l:I

    .line 836
    .line 837
    new-instance v12, Laawi;

    .line 838
    .line 839
    const/16 v13, 0x1000

    .line 840
    .line 841
    invoke-direct {v12, v10, v13}, Laawi;-><init>(Ljava/io/InputStream;I)V

    .line 842
    .line 843
    .line 844
    invoke-static {v11, v12, v9}, Laaxe;->z(Laaxe;Laawj;Laawt;)Laaxe;

    .line 845
    .line 846
    .line 847
    move-result-object v9

    .line 848
    invoke-static {v9}, Laaxe;->S(Laaxe;)V

    .line 849
    .line 850
    .line 851
    check-cast v9, Lglj;

    .line 852
    .line 853
    iget-object v11, v5, Lgmb;->a:Lxaf;

    .line 854
    .line 855
    invoke-virtual {v11}, Lxaf;->isEmpty()Z

    .line 856
    .line 857
    .line 858
    move-result v12

    .line 859
    if-nez v12, :cond_7

    .line 860
    .line 861
    iget v12, v9, Lglj;->d:I

    .line 862
    .line 863
    if-eq v12, v0, :cond_7

    .line 864
    .line 865
    invoke-static {v7, v6, v11}, Lgmc;->b(Landroid/content/Context;Lqhw;Lxaf;)V

    .line 866
    .line 867
    .line 868
    goto :goto_2

    .line 869
    :cond_7
    iget-object v0, v9, Lglj;->c:Laayf;

    .line 870
    .line 871
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 872
    .line 873
    .line 874
    move-result-object v0

    .line 875
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 876
    .line 877
    .line 878
    move-result-object v0

    .line 879
    invoke-interface {v0, v11}, Ljava/util/Set;->containsAll(Ljava/util/Collection;)Z

    .line 880
    .line 881
    .line 882
    move-result v9

    .line 883
    if-nez v9, :cond_8

    .line 884
    .line 885
    invoke-static {v11, v0}, Lxku;->l(Ljava/util/Set;Ljava/util/Set;)Lxeu;

    .line 886
    .line 887
    .line 888
    move-result-object v0

    .line 889
    invoke-virtual {v0}, Lxeu;->f()Lxaf;

    .line 890
    .line 891
    .line 892
    move-result-object v0

    .line 893
    invoke-static {v7, v6, v0}, Lgmc;->b(Landroid/content/Context;Lqhw;Lxaf;)V

    .line 894
    .line 895
    .line 896
    goto :goto_2

    .line 897
    :cond_8
    invoke-virtual {v8, v0}, Lxaf;->containsAll(Ljava/util/Collection;)Z

    .line 898
    .line 899
    .line 900
    move-result v0

    .line 901
    if-eqz v0, :cond_9

    .line 902
    .line 903
    new-instance v0, Ljava/io/File;

    .line 904
    .line 905
    new-instance v8, Ljava/io/File;

    .line 906
    .line 907
    invoke-virtual {v7}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 908
    .line 909
    .line 910
    move-result-object v7

    .line 911
    const-string v9, "contentsuggestion"

    .line 912
    .line 913
    invoke-direct {v8, v7, v9}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 914
    .line 915
    .line 916
    const-string v7, "keywords_requiring_update"

    .line 917
    .line 918
    invoke-direct {v0, v8, v7}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 919
    .line 920
    .line 921
    invoke-static {v0, v6}, Lgmc;->a(Ljava/io/File;Lqhw;)Lxaf;

    .line 922
    .line 923
    .line 924
    move-result-object v0

    .line 925
    invoke-virtual {v0}, Lxaf;->isEmpty()Z

    .line 926
    .line 927
    .line 928
    move-result v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 929
    if-nez v0, :cond_a

    .line 930
    .line 931
    :cond_9
    :goto_2
    :try_start_4
    invoke-virtual {v10}, Ljava/io/FileInputStream;->close()V
    :try_end_4
    .catch Ljava/io/FileNotFoundException; {:try_start_4 .. :try_end_4} :catch_1
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0

    .line 932
    .line 933
    .line 934
    goto :goto_4

    .line 935
    :cond_a
    :try_start_5
    sget-object v0, Lglf;->a:Lxhg;

    .line 936
    .line 937
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 938
    .line 939
    .line 940
    move-result-object v0

    .line 941
    check-cast v0, Lxhd;

    .line 942
    .line 943
    const-string v6, "com/google/android/apps/inputmethod/libs/expression/contentcache/ContentCacheModule"

    .line 944
    .line 945
    const-string v7, "maybePrepareContentDownload"

    .line 946
    .line 947
    const/16 v8, 0xb4

    .line 948
    .line 949
    invoke-interface {v0, v6, v7, v8, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 950
    .line 951
    .line 952
    move-result-object v0

    .line 953
    check-cast v0, Lxhd;

    .line 954
    .line 955
    const-string v6, "Cached content is up-to-date"

    .line 956
    .line 957
    invoke-interface {v0, v6}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 958
    .line 959
    .line 960
    :try_start_6
    invoke-virtual {v10}, Ljava/io/FileInputStream;->close()V
    :try_end_6
    .catch Ljava/io/FileNotFoundException; {:try_start_6 .. :try_end_6} :catch_1
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_0

    .line 961
    .line 962
    .line 963
    goto :goto_5

    .line 964
    :catchall_0
    move-exception v0

    .line 965
    move-object v6, v0

    .line 966
    :try_start_7
    invoke-virtual {v10}, Ljava/io/FileInputStream;->close()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 967
    .line 968
    .line 969
    goto :goto_3

    .line 970
    :catchall_1
    move-exception v0

    .line 971
    :try_start_8
    invoke-virtual {v6, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 972
    .line 973
    .line 974
    :goto_3
    throw v6
    :try_end_8
    .catch Ljava/io/FileNotFoundException; {:try_start_8 .. :try_end_8} :catch_1
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_0

    .line 975
    :catch_0
    move-exception v0

    .line 976
    move-object/from16 v16, v0

    .line 977
    .line 978
    sget-object v0, Lglf;->a:Lxhg;

    .line 979
    .line 980
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 981
    .line 982
    .line 983
    move-result-object v10

    .line 984
    const-string v11, "Failed to load keyword --> cached images mapping from disk"

    .line 985
    .line 986
    const-string v12, "com/google/android/apps/inputmethod/libs/expression/contentcache/ContentCacheModule"

    .line 987
    .line 988
    const-string v13, "maybePrepareContentDownload"

    .line 989
    .line 990
    const/16 v14, 0xb9

    .line 991
    .line 992
    invoke-static/range {v10 .. v16}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 993
    .line 994
    .line 995
    :catch_1
    iget-object v0, v3, Lglf;->c:Landroid/content/Context;

    .line 996
    .line 997
    iget-object v6, v3, Lglf;->d:Lqhw;

    .line 998
    .line 999
    iget-object v5, v5, Lgmb;->a:Lxaf;

    .line 1000
    .line 1001
    invoke-static {v0, v6, v5}, Lgmc;->b(Landroid/content/Context;Lqhw;Lxaf;)V

    .line 1002
    .line 1003
    .line 1004
    :goto_4
    iget-object v0, v3, Lglf;->c:Landroid/content/Context;

    .line 1005
    .line 1006
    iget-object v3, v3, Lglf;->d:Lqhw;

    .line 1007
    .line 1008
    invoke-static {v0, v3}, Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;->m(Landroid/content/Context;Lqhw;)V

    .line 1009
    .line 1010
    .line 1011
    :goto_5
    goto/16 :goto_1

    .line 1012
    .line 1013
    :goto_6
    :try_start_9
    monitor-exit v2
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_2

    .line 1014
    throw v0

    .line 1015
    :catchall_2
    move-exception v0

    .line 1016
    goto :goto_6

    .line 1017
    :cond_b
    if-eqz v4, :cond_c

    .line 1018
    .line 1019
    if-eq v4, v1, :cond_c

    .line 1020
    .line 1021
    invoke-virtual {v4}, Lfyv;->close()V

    .line 1022
    .line 1023
    .line 1024
    goto :goto_8

    .line 1025
    :goto_7
    :try_start_a
    monitor-exit v3
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_3

    .line 1026
    throw v0

    .line 1027
    :catchall_3
    move-exception v0

    .line 1028
    goto :goto_7

    .line 1029
    :pswitch_f
    move-object/from16 v1, p1

    .line 1030
    .line 1031
    check-cast v1, Ljava/lang/String;

    .line 1032
    .line 1033
    iget-object v0, v0, Lgbb;->a:Ljava/lang/Object;

    .line 1034
    .line 1035
    invoke-static {}, Lphn;->a()Lwyx;

    .line 1036
    .line 1037
    .line 1038
    move-result-object v1

    .line 1039
    check-cast v0, Lgfh;

    .line 1040
    .line 1041
    invoke-virtual {v0, v1}, Lgfh;->c(Ljava/util/List;)V

    .line 1042
    .line 1043
    .line 1044
    goto :goto_8

    .line 1045
    :pswitch_10
    move-object/from16 v1, p1

    .line 1046
    .line 1047
    check-cast v1, Lxaf;

    .line 1048
    .line 1049
    iget-object v0, v0, Lgbb;->a:Ljava/lang/Object;

    .line 1050
    .line 1051
    check-cast v0, Lgfh;

    .line 1052
    .line 1053
    invoke-virtual {v0, v1}, Lgfh;->b(Lxaf;)V

    .line 1054
    .line 1055
    .line 1056
    goto :goto_8

    .line 1057
    :pswitch_11
    move-object/from16 v1, p1

    .line 1058
    .line 1059
    check-cast v1, Ljava/lang/Throwable;

    .line 1060
    .line 1061
    sget-object v2, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->a:Lxhg;

    .line 1062
    .line 1063
    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    .line 1064
    .line 1065
    .line 1066
    move-result-object v2

    .line 1067
    check-cast v2, Lxhd;

    .line 1068
    .line 1069
    invoke-interface {v2, v1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 1070
    .line 1071
    .line 1072
    move-result-object v1

    .line 1073
    check-cast v1, Lxhd;

    .line 1074
    .line 1075
    const-string v2, "com/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator"

    .line 1076
    .line 1077
    const-string v3, "logResult"

    .line 1078
    .line 1079
    const/16 v4, 0x209

    .line 1080
    .line 1081
    const-string v5, "Delight5Facilitator.java"

    .line 1082
    .line 1083
    invoke-interface {v1, v2, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1084
    .line 1085
    .line 1086
    move-result-object v1

    .line 1087
    check-cast v1, Lxhd;

    .line 1088
    .line 1089
    const-string v2, "Exception from %s"

    .line 1090
    .line 1091
    iget-object v0, v0, Lgbb;->a:Ljava/lang/Object;

    .line 1092
    .line 1093
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1094
    .line 1095
    .line 1096
    goto :goto_8

    .line 1097
    :pswitch_12
    move-object/from16 v1, p1

    .line 1098
    .line 1099
    check-cast v1, Lfzz;

    .line 1100
    .line 1101
    iget-object v0, v0, Lgbb;->a:Ljava/lang/Object;

    .line 1102
    .line 1103
    check-cast v0, Lgam;

    .line 1104
    .line 1105
    iget-object v0, v0, Lgam;->c:Lbdi;

    .line 1106
    .line 1107
    if-eqz v0, :cond_c

    .line 1108
    .line 1109
    if-eqz v1, :cond_c

    .line 1110
    .line 1111
    new-instance v2, Lfdr;

    .line 1112
    .line 1113
    invoke-direct {v2, v1, v3}, Lfdr;-><init>(Ljava/lang/Object;I)V

    .line 1114
    .line 1115
    .line 1116
    iget-object v1, v1, Lfzz;->b:Lnik;

    .line 1117
    .line 1118
    invoke-virtual {v1, v2}, Lnik;->a(Lwsj;)Ljava/lang/Object;

    .line 1119
    .line 1120
    .line 1121
    move-result-object v1

    .line 1122
    check-cast v1, Lfza;

    .line 1123
    .line 1124
    invoke-virtual {v0, v1}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 1125
    .line 1126
    .line 1127
    goto :goto_8

    .line 1128
    :pswitch_13
    move-object/from16 v1, p1

    .line 1129
    .line 1130
    check-cast v1, Ljava/lang/Boolean;

    .line 1131
    .line 1132
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1133
    .line 1134
    .line 1135
    move-result v1

    .line 1136
    if-eqz v1, :cond_c

    .line 1137
    .line 1138
    iget-object v0, v0, Lgbb;->a:Ljava/lang/Object;

    .line 1139
    .line 1140
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 1141
    .line 1142
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->o:Lfxi;

    .line 1143
    .line 1144
    iget-object v0, v0, Lfxi;->f:Lfxg;

    .line 1145
    .line 1146
    invoke-virtual {v0}, Lfxg;->d()V

    .line 1147
    .line 1148
    .line 1149
    :cond_c
    :goto_8
    return-void

    .line 1150
    nop

    .line 1151
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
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

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 1

    .line 1
    iget v0, p0, Lgbb;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :pswitch_8
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :pswitch_9
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :pswitch_a
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    goto :goto_0

    .line 66
    :pswitch_b
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    goto :goto_0

    .line 71
    :pswitch_c
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    goto :goto_0

    .line 76
    :pswitch_d
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    goto :goto_0

    .line 81
    :pswitch_e
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    goto :goto_0

    .line 86
    :pswitch_f
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    goto :goto_0

    .line 91
    :pswitch_10
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    goto :goto_0

    .line 96
    :pswitch_11
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    goto :goto_0

    .line 101
    :pswitch_12
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    goto :goto_0

    .line 106
    :pswitch_13
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    :goto_0
    return-object p0

    .line 111
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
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
