.class public final synthetic Lied;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lied;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lied;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 9

    .line 1
    iget v0, p0, Lied;->$cid:I

    .line 2
    .line 3
    const-string v1, "Results are filtered."

    .line 4
    .line 5
    const-string v2, "Rewriter.checkFeatureStatus %s,%s failed due to %s"

    .line 6
    .line 7
    const-string v3, "Proofreader.checkFeatureStatus %s failed due to %s"

    .line 8
    .line 9
    const-string v4, "kc_tflite_model"

    .line 10
    .line 11
    const/4 v5, 0x0

    .line 12
    const/16 v6, 0xf

    .line 13
    .line 14
    const/4 v7, 0x0

    .line 15
    const/4 v8, 0x1

    .line 16
    packed-switch v0, :pswitch_data_0

    .line 17
    .line 18
    .line 19
    check-cast p1, Luiu;

    .line 20
    .line 21
    iget-object p0, p0, Lied;->a:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p0, Lkgo;

    .line 24
    .line 25
    invoke-virtual {p0}, Lkgo;->d()Lycb;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    return-object p0

    .line 30
    :pswitch_0
    check-cast p1, Luiu;

    .line 31
    .line 32
    iget-object p0, p0, Lied;->a:Ljava/lang/Object;

    .line 33
    .line 34
    check-cast p0, Lkgo;

    .line 35
    .line 36
    invoke-virtual {p0}, Lkgo;->d()Lycb;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    return-object p0

    .line 41
    :pswitch_1
    check-cast p1, Luhz;

    .line 42
    .line 43
    iget-object p0, p0, Lied;->a:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast p0, Lkgo;

    .line 46
    .line 47
    invoke-virtual {p0}, Lkgo;->e()Lycb;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    return-object p0

    .line 52
    :pswitch_2
    check-cast p1, Luiu;

    .line 53
    .line 54
    iget-object p0, p0, Lied;->a:Ljava/lang/Object;

    .line 55
    .line 56
    check-cast p0, Ljzq;

    .line 57
    .line 58
    iget-object p1, p0, Ljzq;->c:Ljava/lang/String;

    .line 59
    .line 60
    iget-object p0, p0, Ljzq;->d:Lfza;

    .line 61
    .line 62
    invoke-interface {p0, p1}, Lfza;->f(Ljava/lang/String;)Lycb;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    return-object p0

    .line 67
    :pswitch_3
    check-cast p1, Lfyv;

    .line 68
    .line 69
    sget-object v0, Ljzq;->a:Lxhg;

    .line 70
    .line 71
    iget-object p0, p0, Lied;->a:Ljava/lang/Object;

    .line 72
    .line 73
    check-cast p0, Ljava/lang/String;

    .line 74
    .line 75
    invoke-virtual {p1, p0}, Lfyv;->c(Ljava/lang/String;)Lfyw;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    return-object p0

    .line 84
    :pswitch_4
    iget-object p0, p0, Lied;->a:Ljava/lang/Object;

    .line 85
    .line 86
    check-cast p0, Ljhl;

    .line 87
    .line 88
    iget-object v0, p0, Ljhl;->g:Ljava/util/concurrent/Executor;

    .line 89
    .line 90
    iget-object p0, p0, Ljhl;->f:Landroid/content/Context;

    .line 91
    .line 92
    check-cast p1, Lwyx;

    .line 93
    .line 94
    invoke-static {p0, p1, v0}, Lnsx;->b(Landroid/content/Context;Lwyx;Ljava/util/concurrent/Executor;)Lorm;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    return-object p0

    .line 99
    :pswitch_5
    check-cast p1, Ljava/util/concurrent/TimeoutException;

    .line 100
    .line 101
    sget-object v0, Lgyq;->o:Lgyq;

    .line 102
    .line 103
    new-array v1, v8, [Ljava/lang/Object;

    .line 104
    .line 105
    sget-object v2, Lgyj;->h:Lgyj;

    .line 106
    .line 107
    aput-object v2, v1, v7

    .line 108
    .line 109
    iget-object p0, p0, Lied;->a:Ljava/lang/Object;

    .line 110
    .line 111
    check-cast p0, Ljfs;

    .line 112
    .line 113
    iget-object p0, p0, Ljfs;->f:Lqhw;

    .line 114
    .line 115
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 116
    .line 117
    .line 118
    new-instance p0, Ljey;

    .line 119
    .line 120
    sget-object v0, Ljez;->c:Ljez;

    .line 121
    .line 122
    invoke-direct {p0, v0, p1}, Ljey;-><init>(Ljez;Ljava/lang/Throwable;)V

    .line 123
    .line 124
    .line 125
    invoke-static {p0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    return-object p0

    .line 130
    :pswitch_6
    check-cast p1, Ljava/util/List;

    .line 131
    .line 132
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 133
    .line 134
    .line 135
    move-result v0

    .line 136
    if-eqz v0, :cond_0

    .line 137
    .line 138
    sget-object p0, Lybx;->a:Lycb;

    .line 139
    .line 140
    return-object p0

    .line 141
    :cond_0
    iget-object p0, p0, Lied;->a:Ljava/lang/Object;

    .line 142
    .line 143
    new-instance v0, Lyaw;

    .line 144
    .line 145
    invoke-direct {v0}, Lyaw;-><init>()V

    .line 146
    .line 147
    .line 148
    check-cast p0, Ljfk;

    .line 149
    .line 150
    iget-object p0, p0, Ljfk;->c:Loib;

    .line 151
    .line 152
    if-eqz p1, :cond_1

    .line 153
    .line 154
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 155
    .line 156
    .line 157
    move-result v1

    .line 158
    if-nez v1, :cond_1

    .line 159
    .line 160
    sget-object v1, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->c:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 161
    .line 162
    invoke-virtual {v1}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 163
    .line 164
    .line 165
    move-result-object v1

    .line 166
    invoke-virtual {v1}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->lock()V

    .line 167
    .line 168
    .line 169
    :try_start_0
    move-object v1, p0

    .line 170
    check-cast v1, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;

    .line 171
    .line 172
    iget v1, v1, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->g:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 173
    .line 174
    sget-object v2, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->c:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 175
    .line 176
    invoke-virtual {v2}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 177
    .line 178
    .line 179
    move-result-object v2

    .line 180
    invoke-virtual {v2}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->unlock()V

    .line 181
    .line 182
    .line 183
    new-instance v2, Loic;

    .line 184
    .line 185
    invoke-direct {v2, p0, p1, v1, v7}, Loic;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 186
    .line 187
    .line 188
    invoke-interface {v0, v2}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 189
    .line 190
    .line 191
    move-result-object p0

    .line 192
    return-object p0

    .line 193
    :catchall_0
    move-exception p0

    .line 194
    sget-object p1, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->c:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 195
    .line 196
    invoke-virtual {p1}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 197
    .line 198
    .line 199
    move-result-object p1

    .line 200
    invoke-virtual {p1}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->unlock()V

    .line 201
    .line 202
    .line 203
    throw p0

    .line 204
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 205
    .line 206
    const-string p1, "filePaths should not be empty."

    .line 207
    .line 208
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    return-object p0

    .line 216
    :pswitch_7
    check-cast p1, Lxaf;

    .line 217
    .line 218
    invoke-virtual {p1}, Lxaf;->size()I

    .line 219
    .line 220
    .line 221
    iget-object p0, p0, Lied;->a:Ljava/lang/Object;

    .line 222
    .line 223
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 224
    .line 225
    .line 226
    move-result-object p0

    .line 227
    new-instance v0, Lima;

    .line 228
    .line 229
    invoke-direct {v0, p1, v6}, Lima;-><init>(Ljava/lang/Object;I)V

    .line 230
    .line 231
    .line 232
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 233
    .line 234
    .line 235
    move-result-object p0

    .line 236
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 237
    .line 238
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 239
    .line 240
    .line 241
    move-result-object p0

    .line 242
    check-cast p0, Lwyx;

    .line 243
    .line 244
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 245
    .line 246
    .line 247
    move-result p1

    .line 248
    if-eqz p1, :cond_2

    .line 249
    .line 250
    new-instance p0, Ljey;

    .line 251
    .line 252
    sget-object p1, Ljez;->a:Ljez;

    .line 253
    .line 254
    invoke-direct {p0, p1, v5}, Ljey;-><init>(Ljez;Ljava/lang/Throwable;)V

    .line 255
    .line 256
    .line 257
    invoke-static {p0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 258
    .line 259
    .line 260
    move-result-object p0

    .line 261
    return-object p0

    .line 262
    :cond_2
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 263
    .line 264
    .line 265
    move-result-object p0

    .line 266
    return-object p0

    .line 267
    :pswitch_8
    check-cast p1, Lwrk;

    .line 268
    .line 269
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 270
    .line 271
    .line 272
    move-result v0

    .line 273
    if-nez v0, :cond_3

    .line 274
    .line 275
    sget-object p0, Lwpr;->a:Lwpr;

    .line 276
    .line 277
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 278
    .line 279
    .line 280
    move-result-object p0

    .line 281
    return-object p0

    .line 282
    :cond_3
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 283
    .line 284
    .line 285
    move-result-object p1

    .line 286
    check-cast p1, Lnsu;

    .line 287
    .line 288
    sget-object v0, Lnsu;->a:Lnsu;

    .line 289
    .line 290
    if-ne p1, v0, :cond_4

    .line 291
    .line 292
    sget-object p0, Lwpr;->a:Lwpr;

    .line 293
    .line 294
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 295
    .line 296
    .line 297
    move-result-object p0

    .line 298
    return-object p0

    .line 299
    :cond_4
    iget-object p0, p0, Lied;->a:Ljava/lang/Object;

    .line 300
    .line 301
    sget-object v0, Lgyr;->N:Lgyr;

    .line 302
    .line 303
    check-cast p0, Ljba;

    .line 304
    .line 305
    iget-object v1, p0, Ljba;->p:Lqhw;

    .line 306
    .line 307
    invoke-interface {v1, v0}, Lqhw;->e(Lqif;)Lqib;

    .line 308
    .line 309
    .line 310
    move-result-object v0

    .line 311
    new-instance v1, Laww;

    .line 312
    .line 313
    const/16 v2, 0x13

    .line 314
    .line 315
    invoke-direct {v1, v2}, Laww;-><init>(I)V

    .line 316
    .line 317
    .line 318
    iget-object v2, p0, Ljba;->l:Lnvj;

    .line 319
    .line 320
    invoke-virtual {v2, p1, v1}, Lnvj;->a(Lnsu;Ljava/lang/Runnable;)Lorm;

    .line 321
    .line 322
    .line 323
    move-result-object p1

    .line 324
    new-instance v1, Limw;

    .line 325
    .line 326
    const/16 v2, 0x12

    .line 327
    .line 328
    invoke-direct {v1, v2}, Limw;-><init>(I)V

    .line 329
    .line 330
    .line 331
    iget-object v2, p0, Ljba;->i:Ljava/util/concurrent/Executor;

    .line 332
    .line 333
    invoke-virtual {p1, v1, v2}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 334
    .line 335
    .line 336
    move-result-object p1

    .line 337
    iget-object p0, p0, Ljba;->o:Ljava/util/concurrent/ScheduledExecutorService;

    .line 338
    .line 339
    sget-object v1, Ljba;->e:Lomh;

    .line 340
    .line 341
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 342
    .line 343
    invoke-virtual {p1, v1, v2, p0}, Lorm;->v(Lomh;Ljava/util/concurrent/TimeUnit;Ljava/util/concurrent/ScheduledExecutorService;)Lorm;

    .line 344
    .line 345
    .line 346
    move-result-object p0

    .line 347
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 348
    .line 349
    .line 350
    new-instance p1, Liup;

    .line 351
    .line 352
    const/16 v1, 0x9

    .line 353
    .line 354
    invoke-direct {p1, v0, v1}, Liup;-><init>(Ljava/lang/Object;I)V

    .line 355
    .line 356
    .line 357
    sget-object v0, Lyav;->a:Lyav;

    .line 358
    .line 359
    invoke-virtual {p0, p1, v0}, Lybk;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 360
    .line 361
    .line 362
    return-object p0

    .line 363
    :pswitch_9
    check-cast p1, Ljava/lang/Boolean;

    .line 364
    .line 365
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 366
    .line 367
    .line 368
    move-result p1

    .line 369
    if-eqz p1, :cond_5

    .line 370
    .line 371
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 372
    .line 373
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 374
    .line 375
    .line 376
    move-result-object p0

    .line 377
    return-object p0

    .line 378
    :cond_5
    iget-object p0, p0, Lied;->a:Ljava/lang/Object;

    .line 379
    .line 380
    check-cast p0, Ljai;

    .line 381
    .line 382
    iget-object p0, p0, Ljai;->b:Lwrk;

    .line 383
    .line 384
    invoke-virtual {p0}, Lwrk;->f()Z

    .line 385
    .line 386
    .line 387
    move-result p1

    .line 388
    if-eqz p1, :cond_6

    .line 389
    .line 390
    invoke-virtual {p0}, Lwrk;->b()Ljava/lang/Object;

    .line 391
    .line 392
    .line 393
    move-result-object p0

    .line 394
    check-cast p0, Lnvt;

    .line 395
    .line 396
    invoke-interface {p0}, Lnvt;->a()Lorm;

    .line 397
    .line 398
    .line 399
    move-result-object p0

    .line 400
    return-object p0

    .line 401
    :cond_6
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 402
    .line 403
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 404
    .line 405
    .line 406
    move-result-object p0

    .line 407
    return-object p0

    .line 408
    :pswitch_a
    iget-object p0, p0, Lied;->a:Ljava/lang/Object;

    .line 409
    .line 410
    check-cast p0, Liwe;

    .line 411
    .line 412
    iget-object p0, p0, Liwe;->b:Ljava/lang/Object;

    .line 413
    .line 414
    check-cast p1, Ljava/lang/Throwable;

    .line 415
    .line 416
    sget-object v0, Liwf;->a:Locc;

    .line 417
    .line 418
    check-cast p0, Liwf;

    .line 419
    .line 420
    iget-object v1, p0, Liwf;->g:Lovu;

    .line 421
    .line 422
    iget-object p0, p0, Liwf;->f:Lskw;

    .line 423
    .line 424
    new-array v3, v8, [Ljava/lang/Object;

    .line 425
    .line 426
    aput-object p1, v3, v7

    .line 427
    .line 428
    invoke-virtual {v0, v2, v1, p0, v3}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 429
    .line 430
    .line 431
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 432
    .line 433
    .line 434
    move-result-object p0

    .line 435
    return-object p0

    .line 436
    :pswitch_b
    check-cast p1, Ljava/util/concurrent/TimeoutException;

    .line 437
    .line 438
    iget-object p0, p0, Lied;->a:Ljava/lang/Object;

    .line 439
    .line 440
    sget-object p1, Liwf;->a:Locc;

    .line 441
    .line 442
    check-cast p0, Liwf;

    .line 443
    .line 444
    iget-object v0, p0, Liwf;->g:Lovu;

    .line 445
    .line 446
    iget-object p0, p0, Liwf;->f:Lskw;

    .line 447
    .line 448
    const-string v1, "Rewriter.prepareInferenceEngine %s,%s timed out."

    .line 449
    .line 450
    invoke-virtual {p1, v1, v0, p0}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 451
    .line 452
    .line 453
    new-instance p0, Lfoa;

    .line 454
    .line 455
    invoke-direct {p0}, Lfoa;-><init>()V

    .line 456
    .line 457
    .line 458
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 459
    .line 460
    .line 461
    move-result-object p0

    .line 462
    return-object p0

    .line 463
    :pswitch_c
    check-cast p1, Lwyx;

    .line 464
    .line 465
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 466
    .line 467
    .line 468
    move-result v0

    .line 469
    if-eqz v0, :cond_7

    .line 470
    .line 471
    new-instance p0, Lzxv;

    .line 472
    .line 473
    invoke-direct {p0, v1, v5, v6}, Lzxv;-><init>(Ljava/lang/String;Ljava/lang/Throwable;I)V

    .line 474
    .line 475
    .line 476
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 477
    .line 478
    .line 479
    move-result-object p0

    .line 480
    return-object p0

    .line 481
    :cond_7
    iget-object p0, p0, Lied;->a:Ljava/lang/Object;

    .line 482
    .line 483
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 484
    .line 485
    .line 486
    move-result-object p1

    .line 487
    new-instance v0, Livj;

    .line 488
    .line 489
    const/4 v1, 0x3

    .line 490
    invoke-direct {v0, p0, v1}, Livj;-><init>(Ljava/lang/Object;I)V

    .line 491
    .line 492
    .line 493
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 494
    .line 495
    .line 496
    move-result-object p0

    .line 497
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 498
    .line 499
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 500
    .line 501
    .line 502
    move-result-object p0

    .line 503
    check-cast p0, Lwyx;

    .line 504
    .line 505
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 506
    .line 507
    .line 508
    move-result-object p0

    .line 509
    return-object p0

    .line 510
    :pswitch_d
    check-cast p1, Ljava/lang/Throwable;

    .line 511
    .line 512
    iget-object p0, p0, Lied;->a:Ljava/lang/Object;

    .line 513
    .line 514
    sget-object v0, Liwf;->a:Locc;

    .line 515
    .line 516
    check-cast p0, Liwf;

    .line 517
    .line 518
    iget-object v1, p0, Liwf;->g:Lovu;

    .line 519
    .line 520
    iget-object p0, p0, Liwf;->f:Lskw;

    .line 521
    .line 522
    new-array v3, v8, [Ljava/lang/Object;

    .line 523
    .line 524
    aput-object p1, v3, v7

    .line 525
    .line 526
    invoke-virtual {v0, v2, v1, p0, v3}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 527
    .line 528
    .line 529
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 530
    .line 531
    .line 532
    move-result-object p0

    .line 533
    return-object p0

    .line 534
    :pswitch_e
    iget-object p0, p0, Lied;->a:Ljava/lang/Object;

    .line 535
    .line 536
    check-cast p0, Lfkj;

    .line 537
    .line 538
    iget-object p0, p0, Lfkj;->b:Ljava/lang/Object;

    .line 539
    .line 540
    check-cast p1, Ljava/lang/Throwable;

    .line 541
    .line 542
    sget-object v0, Liwa;->a:Locc;

    .line 543
    .line 544
    check-cast p0, Liwa;

    .line 545
    .line 546
    iget-object p0, p0, Liwa;->f:Lskw;

    .line 547
    .line 548
    invoke-virtual {v0, v3, p0, p1}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 549
    .line 550
    .line 551
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 552
    .line 553
    .line 554
    move-result-object p0

    .line 555
    return-object p0

    .line 556
    :pswitch_f
    check-cast p1, Ljava/lang/Throwable;

    .line 557
    .line 558
    iget-object p0, p0, Lied;->a:Ljava/lang/Object;

    .line 559
    .line 560
    sget-object v0, Liwa;->a:Locc;

    .line 561
    .line 562
    check-cast p0, Liwa;

    .line 563
    .line 564
    iget-object p0, p0, Liwa;->f:Lskw;

    .line 565
    .line 566
    invoke-virtual {v0, v3, p0, p1}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 567
    .line 568
    .line 569
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 570
    .line 571
    .line 572
    move-result-object p0

    .line 573
    return-object p0

    .line 574
    :pswitch_10
    check-cast p1, Ljava/util/concurrent/TimeoutException;

    .line 575
    .line 576
    iget-object p0, p0, Lied;->a:Ljava/lang/Object;

    .line 577
    .line 578
    sget-object p1, Liwa;->a:Locc;

    .line 579
    .line 580
    check-cast p0, Liwa;

    .line 581
    .line 582
    const-string v0, "Proofreader.prepareInferenceEngine %s timed out."

    .line 583
    .line 584
    iget-object p0, p0, Liwa;->f:Lskw;

    .line 585
    .line 586
    invoke-virtual {p1, v0, p0}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 587
    .line 588
    .line 589
    new-instance p0, Lfoa;

    .line 590
    .line 591
    invoke-direct {p0}, Lfoa;-><init>()V

    .line 592
    .line 593
    .line 594
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 595
    .line 596
    .line 597
    move-result-object p0

    .line 598
    goto :goto_0

    .line 599
    :pswitch_11
    check-cast p1, Lwyx;

    .line 600
    .line 601
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 602
    .line 603
    .line 604
    move-result v0

    .line 605
    if-eqz v0, :cond_8

    .line 606
    .line 607
    new-instance p0, Lzxv;

    .line 608
    .line 609
    invoke-direct {p0, v1, v5, v6}, Lzxv;-><init>(Ljava/lang/String;Ljava/lang/Throwable;I)V

    .line 610
    .line 611
    .line 612
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 613
    .line 614
    .line 615
    move-result-object p0

    .line 616
    goto :goto_0

    .line 617
    :cond_8
    iget-object p0, p0, Lied;->a:Ljava/lang/Object;

    .line 618
    .line 619
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 620
    .line 621
    .line 622
    move-result-object p1

    .line 623
    new-instance v0, Livj;

    .line 624
    .line 625
    const/4 v1, 0x2

    .line 626
    invoke-direct {v0, p0, v1}, Livj;-><init>(Ljava/lang/Object;I)V

    .line 627
    .line 628
    .line 629
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 630
    .line 631
    .line 632
    move-result-object p0

    .line 633
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 634
    .line 635
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 636
    .line 637
    .line 638
    move-result-object p0

    .line 639
    check-cast p0, Lwyx;

    .line 640
    .line 641
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 642
    .line 643
    .line 644
    move-result-object p0

    .line 645
    goto :goto_0

    .line 646
    :pswitch_12
    check-cast p1, Luhz;

    .line 647
    .line 648
    iget-object p0, p0, Lied;->a:Ljava/lang/Object;

    .line 649
    .line 650
    new-instance p1, Lkpt;

    .line 651
    .line 652
    check-cast p0, Liee;

    .line 653
    .line 654
    iget-object p0, p0, Liee;->e:Lfza;

    .line 655
    .line 656
    invoke-interface {p0}, Lfza;->a()Lfyq;

    .line 657
    .line 658
    .line 659
    move-result-object v0

    .line 660
    invoke-direct {p1, v0, v8}, Lkpt;-><init>(Lfyq;I)V

    .line 661
    .line 662
    .line 663
    sget-object v0, Lukc;->a:Lukc;

    .line 664
    .line 665
    invoke-interface {p0, v4, p1, v0}, Lfza;->l(Ljava/lang/String;Luhx;Lukc;)Lycb;

    .line 666
    .line 667
    .line 668
    move-result-object p0

    .line 669
    goto :goto_0

    .line 670
    :pswitch_13
    check-cast p1, Luiu;

    .line 671
    .line 672
    invoke-virtual {p1}, Luiu;->e()Z

    .line 673
    .line 674
    .line 675
    move-result p1

    .line 676
    iget-object p0, p0, Lied;->a:Ljava/lang/Object;

    .line 677
    .line 678
    if-nez p1, :cond_9

    .line 679
    .line 680
    move-object p1, p0

    .line 681
    check-cast p1, Liee;

    .line 682
    .line 683
    iget-object p1, p1, Liee;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 684
    .line 685
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 686
    .line 687
    .line 688
    move-result-object p1

    .line 689
    check-cast p1, Lfyv;

    .line 690
    .line 691
    invoke-virtual {p1}, Lfyv;->i()Z

    .line 692
    .line 693
    .line 694
    move-result p1

    .line 695
    if-nez p1, :cond_9

    .line 696
    .line 697
    sget-object p0, Lfza;->a:Lfyv;

    .line 698
    .line 699
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 700
    .line 701
    .line 702
    move-result-object p0

    .line 703
    goto :goto_0

    .line 704
    :cond_9
    check-cast p0, Liee;

    .line 705
    .line 706
    iget-object p0, p0, Liee;->e:Lfza;

    .line 707
    .line 708
    invoke-interface {p0, v4}, Lfza;->f(Ljava/lang/String;)Lycb;

    .line 709
    .line 710
    .line 711
    move-result-object p0

    .line 712
    :goto_0
    return-object p0

    .line 713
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
