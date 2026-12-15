.class public final synthetic Lgjt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lgdt;I)V
    .locals 0

    .line 1
    iput p2, p0, Lgjt;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgjt;->a:Ljava/lang/Object;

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
    iput p2, p0, Lgjt;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgjt;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 14

    .line 1
    iget v0, p0, Lgjt;->$cid:I

    .line 2
    .line 3
    const v1, 0x7fffffff

    .line 4
    .line 5
    .line 6
    const/4 v2, 0x2

    .line 7
    const/4 v3, 0x4

    .line 8
    const/4 v4, 0x0

    .line 9
    const/4 v5, 0x1

    .line 10
    const/4 v6, 0x0

    .line 11
    packed-switch v0, :pswitch_data_0

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lgjt;->a:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast p0, Lmrr;

    .line 17
    .line 18
    invoke-virtual {p0}, Lmrr;->e()V

    .line 19
    .line 20
    .line 21
    return-void

    .line 22
    :pswitch_0
    iget-object p0, p0, Lgjt;->a:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast p0, Lmrr;

    .line 25
    .line 26
    iget-object p0, p0, Lmrr;->e:Lmrz;

    .line 27
    .line 28
    invoke-virtual {p0}, Lmrz;->h()Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-eqz v0, :cond_20

    .line 33
    .line 34
    iget-boolean v0, p0, Lmrz;->e:Z

    .line 35
    .line 36
    if-eqz v0, :cond_20

    .line 37
    .line 38
    invoke-virtual {p0}, Lmrz;->i()Z

    .line 39
    .line 40
    .line 41
    move-result p0

    .line 42
    invoke-static {}, Lmtq;->d()Lmtq;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    if-eqz v0, :cond_20

    .line 47
    .line 48
    if-eqz p0, :cond_0

    .line 49
    .line 50
    sget-object v1, Lmsa;->g:Lmsa;

    .line 51
    .line 52
    invoke-virtual {v0, v1}, Lmtq;->q(Lmsa;)Z

    .line 53
    .line 54
    .line 55
    move-result v1

    .line 56
    if-eqz v1, :cond_20

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_0
    sget-object v1, Lmsa;->b:Lmsa;

    .line 60
    .line 61
    invoke-virtual {v0, v1}, Lmtq;->q(Lmsa;)Z

    .line 62
    .line 63
    .line 64
    move-result v1

    .line 65
    if-eqz v1, :cond_20

    .line 66
    .line 67
    :goto_0
    new-instance v1, Lwys;

    .line 68
    .line 69
    invoke-direct {v1, v3}, Lwym;-><init>(I)V

    .line 70
    .line 71
    .line 72
    iget-object v2, v0, Lmtq;->a:Lwyx;

    .line 73
    .line 74
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 75
    .line 76
    .line 77
    move-result v3

    .line 78
    :goto_1
    if-ge v6, v3, :cond_3

    .line 79
    .line 80
    invoke-interface {v2, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v4

    .line 84
    check-cast v4, Lmsa;

    .line 85
    .line 86
    sget-object v5, Lmsa;->b:Lmsa;

    .line 87
    .line 88
    if-ne v4, v5, :cond_1

    .line 89
    .line 90
    if-nez p0, :cond_1

    .line 91
    .line 92
    sget-object v4, Lmsa;->g:Lmsa;

    .line 93
    .line 94
    invoke-virtual {v1, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 95
    .line 96
    .line 97
    goto :goto_2

    .line 98
    :cond_1
    sget-object v7, Lmsa;->g:Lmsa;

    .line 99
    .line 100
    if-ne v4, v7, :cond_2

    .line 101
    .line 102
    if-eqz p0, :cond_2

    .line 103
    .line 104
    invoke-virtual {v1, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 105
    .line 106
    .line 107
    goto :goto_2

    .line 108
    :cond_2
    invoke-virtual {v1, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 109
    .line 110
    .line 111
    :goto_2
    add-int/lit8 v6, v6, 0x1

    .line 112
    .line 113
    goto :goto_1

    .line 114
    :cond_3
    new-instance p0, Lmtq;

    .line 115
    .line 116
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 117
    .line 118
    .line 119
    move-result-object v1

    .line 120
    invoke-direct {p0, v1}, Lmtq;-><init>(Lwyx;)V

    .line 121
    .line 122
    .line 123
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 124
    .line 125
    .line 126
    move-result-object v1

    .line 127
    const-string v2, "AccessoryInputModeNotification.updatePkMode->NotificationCenter.notify"

    .line 128
    .line 129
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 130
    .line 131
    .line 132
    :try_start_0
    invoke-virtual {v1, p0}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 133
    .line 134
    .line 135
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 136
    .line 137
    .line 138
    invoke-virtual {v0}, Lmtq;->c()Lmsa;

    .line 139
    .line 140
    .line 141
    invoke-virtual {p0}, Lmtq;->c()Lmsa;

    .line 142
    .line 143
    .line 144
    return-void

    .line 145
    :catchall_0
    move-exception v0

    .line 146
    move-object p0, v0

    .line 147
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 148
    .line 149
    .line 150
    throw p0

    .line 151
    :pswitch_1
    sget-object v0, Lmsb;->e:Lomh;

    .line 152
    .line 153
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 154
    .line 155
    .line 156
    move-result-object v0

    .line 157
    check-cast v0, Ljava/lang/Boolean;

    .line 158
    .line 159
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 160
    .line 161
    .line 162
    move-result v0

    .line 163
    if-eqz v0, :cond_20

    .line 164
    .line 165
    iget-object p0, p0, Lgjt;->a:Ljava/lang/Object;

    .line 166
    .line 167
    move-object v0, p0

    .line 168
    check-cast v0, Lojv;

    .line 169
    .line 170
    invoke-virtual {v0}, Lojv;->ah()Z

    .line 171
    .line 172
    .line 173
    move-result v1

    .line 174
    if-nez v1, :cond_20

    .line 175
    .line 176
    invoke-virtual {v0}, Lojv;->ai()Z

    .line 177
    .line 178
    .line 179
    move-result v1

    .line 180
    if-nez v1, :cond_20

    .line 181
    .line 182
    check-cast p0, Lmrr;

    .line 183
    .line 184
    iget-object v1, p0, Lmrr;->e:Lmrz;

    .line 185
    .line 186
    invoke-virtual {v1}, Lmrz;->f()Z

    .line 187
    .line 188
    .line 189
    move-result v2

    .line 190
    if-eqz v2, :cond_20

    .line 191
    .line 192
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 193
    .line 194
    .line 195
    move-result-object v2

    .line 196
    const-class v3, Lphf;

    .line 197
    .line 198
    invoke-virtual {v2, v3}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 199
    .line 200
    .line 201
    move-result-object v2

    .line 202
    check-cast v2, Lphf;

    .line 203
    .line 204
    if-eqz v2, :cond_4

    .line 205
    .line 206
    iget-object v4, v2, Lphf;->a:Lpho;

    .line 207
    .line 208
    :cond_4
    if-eqz v4, :cond_20

    .line 209
    .line 210
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 211
    .line 212
    .line 213
    move-result-object v2

    .line 214
    invoke-virtual {v2}, Loki;->n()Landroid/view/inputmethod/EditorInfo;

    .line 215
    .line 216
    .line 217
    move-result-object v2

    .line 218
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 219
    .line 220
    .line 221
    move-result-object v0

    .line 222
    invoke-virtual {v0}, Loki;->o()Landroid/view/inputmethod/EditorInfo;

    .line 223
    .line 224
    .line 225
    move-result-object v0

    .line 226
    invoke-interface {v4}, Lpho;->a()Landroid/content/Context;

    .line 227
    .line 228
    .line 229
    move-result-object v3

    .line 230
    invoke-virtual {v1, v4, v2, v0, v3}, Lmrz;->a(Lpho;Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;Landroid/content/Context;)V

    .line 231
    .line 232
    .line 233
    iput-boolean v5, p0, Lmrr;->k:Z

    .line 234
    .line 235
    return-void

    .line 236
    :pswitch_2
    sget v0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->a:I

    .line 237
    .line 238
    iget-object p0, p0, Lgjt;->a:Ljava/lang/Object;

    .line 239
    .line 240
    if-eqz p0, :cond_20

    .line 241
    .line 242
    check-cast p0, Luer;

    .line 243
    .line 244
    invoke-virtual {p0}, Luer;->close()V

    .line 245
    .line 246
    .line 247
    return-void

    .line 248
    :pswitch_3
    iget-object p0, p0, Lgjt;->a:Ljava/lang/Object;

    .line 249
    .line 250
    check-cast p0, Lkrl;

    .line 251
    .line 252
    invoke-virtual {p0}, Lkrl;->p()Z

    .line 253
    .line 254
    .line 255
    move-result v0

    .line 256
    if-eqz v0, :cond_5

    .line 257
    .line 258
    invoke-virtual {p0, v6}, Lkrl;->l(Z)V

    .line 259
    .line 260
    .line 261
    :cond_5
    invoke-virtual {p0}, Lkrl;->q()Z

    .line 262
    .line 263
    .line 264
    move-result p0

    .line 265
    sput-boolean p0, Lvki;->p:Z

    .line 266
    .line 267
    return-void

    .line 268
    :pswitch_4
    iget-object p0, p0, Lgjt;->a:Ljava/lang/Object;

    .line 269
    .line 270
    check-cast p0, Lkuc;

    .line 271
    .line 272
    iget-object p0, p0, Lkuc;->b:Landroid/content/Context;

    .line 273
    .line 274
    invoke-static {p0}, Lkrd;->i(Landroid/content/Context;)V

    .line 275
    .line 276
    .line 277
    return-void

    .line 278
    :pswitch_5
    iget-object p0, p0, Lgjt;->a:Ljava/lang/Object;

    .line 279
    .line 280
    check-cast p0, Lksf;

    .line 281
    .line 282
    invoke-virtual {p0}, Lksf;->b()V

    .line 283
    .line 284
    .line 285
    return-void

    .line 286
    :pswitch_6
    sget-object v0, Lkrz;->a:Lxhg;

    .line 287
    .line 288
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 289
    .line 290
    .line 291
    move-result-object v0

    .line 292
    check-cast v0, Lxhd;

    .line 293
    .line 294
    const-string v1, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManagerWrapper"

    .line 295
    .line 296
    const-string v2, "shutdownVoiceInternal"

    .line 297
    .line 298
    const/16 v3, 0x9c

    .line 299
    .line 300
    const-string v7, "VoiceInputManagerWrapper.java"

    .line 301
    .line 302
    invoke-interface {v0, v1, v2, v3, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 303
    .line 304
    .line 305
    move-result-object v0

    .line 306
    check-cast v0, Lxhd;

    .line 307
    .line 308
    const-string v1, "shutdownVoiceInternal() [RD]"

    .line 309
    .line 310
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 311
    .line 312
    .line 313
    iget-object p0, p0, Lgjt;->a:Ljava/lang/Object;

    .line 314
    .line 315
    move-object v0, p0

    .line 316
    check-cast v0, Lkrz;

    .line 317
    .line 318
    iget-object v1, v0, Lkrz;->e:Ljava/lang/Object;

    .line 319
    .line 320
    monitor-enter v1

    .line 321
    :try_start_1
    move-object v2, p0

    .line 322
    check-cast v2, Lkrz;

    .line 323
    .line 324
    iget-object v2, v2, Lkrz;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 325
    .line 326
    invoke-virtual {v2, v4}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 327
    .line 328
    .line 329
    move-result-object v2

    .line 330
    check-cast v2, Ljava/util/concurrent/ScheduledFuture;

    .line 331
    .line 332
    if-eqz v2, :cond_8

    .line 333
    .line 334
    invoke-interface {v2}, Ljava/util/concurrent/ScheduledFuture;->isCancelled()Z

    .line 335
    .line 336
    .line 337
    move-result v2

    .line 338
    if-nez v2, :cond_8

    .line 339
    .line 340
    check-cast p0, Lkrz;

    .line 341
    .line 342
    iget-object p0, p0, Lkrz;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 343
    .line 344
    invoke-virtual {p0, v4}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 345
    .line 346
    .line 347
    move-result-object p0

    .line 348
    check-cast p0, Lkrx;

    .line 349
    .line 350
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 351
    iget-object v0, v0, Lkrz;->f:Lrjg;

    .line 352
    .line 353
    invoke-virtual {v0}, Lrjg;->h()V

    .line 354
    .line 355
    .line 356
    if-eqz p0, :cond_20

    .line 357
    .line 358
    sget-object v0, Lsna;->A:Lsna;

    .line 359
    .line 360
    invoke-virtual {p0}, Lkrx;->u()Z

    .line 361
    .line 362
    .line 363
    move-result v1

    .line 364
    if-eqz v1, :cond_6

    .line 365
    .line 366
    iput-boolean v5, p0, Lkrx;->A:Z

    .line 367
    .line 368
    invoke-virtual {p0, v0}, Lkrx;->r(Lsna;)V

    .line 369
    .line 370
    .line 371
    iput-boolean v6, p0, Lkrx;->A:Z

    .line 372
    .line 373
    :cond_6
    iget-object v0, p0, Lkrx;->b:Lkrl;

    .line 374
    .line 375
    invoke-virtual {v0}, Lkrl;->k()V

    .line 376
    .line 377
    .line 378
    iget-object p0, p0, Lkrx;->h:Lkqt;

    .line 379
    .line 380
    iget-object v0, p0, Lkqt;->g:Lkth;

    .line 381
    .line 382
    if-nez v0, :cond_7

    .line 383
    .line 384
    sget-object v0, Lsms;->g:Lomh;

    .line 385
    .line 386
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 387
    .line 388
    .line 389
    move-result-object v0

    .line 390
    check-cast v0, Ljava/lang/Boolean;

    .line 391
    .line 392
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 393
    .line 394
    .line 395
    move-result v0

    .line 396
    if-eqz v0, :cond_20

    .line 397
    .line 398
    :cond_7
    iget-object v0, p0, Lkqt;->b:Ljava/util/concurrent/ExecutorService;

    .line 399
    .line 400
    new-instance v1, Lkpi;

    .line 401
    .line 402
    const/4 v2, 0x6

    .line 403
    invoke-direct {v1, p0, v2}, Lkpi;-><init>(Ljava/lang/Object;I)V

    .line 404
    .line 405
    .line 406
    invoke-interface {v0, v1}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 407
    .line 408
    .line 409
    return-void

    .line 410
    :cond_8
    :try_start_2
    monitor-exit v1

    .line 411
    return-void

    .line 412
    :goto_3
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 413
    throw p0

    .line 414
    :catchall_1
    move-exception v0

    .line 415
    move-object p0, v0

    .line 416
    goto :goto_3

    .line 417
    :pswitch_7
    iget-object p0, p0, Lgjt;->a:Ljava/lang/Object;

    .line 418
    .line 419
    sget-object v0, Lsna;->b:Lsna;

    .line 420
    .line 421
    check-cast p0, Lkrx;

    .line 422
    .line 423
    invoke-virtual {p0, v0}, Lkrx;->q(Lsna;)V

    .line 424
    .line 425
    .line 426
    return-void

    .line 427
    :pswitch_8
    iget-object p0, p0, Lgjt;->a:Ljava/lang/Object;

    .line 428
    .line 429
    check-cast p0, Ljzh;

    .line 430
    .line 431
    iget-object v0, p0, Ljzh;->f:Lrrg;

    .line 432
    .line 433
    invoke-virtual {v0}, Lrrg;->n()Z

    .line 434
    .line 435
    .line 436
    move-result v3

    .line 437
    if-nez v3, :cond_9

    .line 438
    .line 439
    invoke-virtual {p0, v5, v5}, Ljzh;->b(ZZ)V

    .line 440
    .line 441
    .line 442
    return-void

    .line 443
    :cond_9
    invoke-virtual {v0}, Lrrg;->k()Ljava/lang/CharSequence;

    .line 444
    .line 445
    .line 446
    move-result-object v3

    .line 447
    if-eqz v3, :cond_b

    .line 448
    .line 449
    invoke-interface {v3}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 450
    .line 451
    .line 452
    move-result-object v9

    .line 453
    invoke-virtual {v0}, Lrrg;->o()[Ljava/lang/String;

    .line 454
    .line 455
    .line 456
    move-result-object v10

    .line 457
    invoke-virtual {v0}, Lrrg;->p()I

    .line 458
    .line 459
    .line 460
    move-result v0

    .line 461
    if-ne v0, v2, :cond_a

    .line 462
    .line 463
    move v12, v5

    .line 464
    goto :goto_4

    .line 465
    :cond_a
    move v12, v6

    .line 466
    :goto_4
    sget-object v0, Lrie;->a:Ljava/lang/Boolean;

    .line 467
    .line 468
    const-string v11, "zz"

    .line 469
    .line 470
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 471
    .line 472
    .line 473
    move-result-object v0

    .line 474
    new-instance v7, Lrie;

    .line 475
    .line 476
    sget-object v8, Lrid;->b:Lrid;

    .line 477
    .line 478
    const/4 v13, 0x0

    .line 479
    invoke-direct/range {v7 .. v13}, Lrie;-><init>(Lrid;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;ZI)V

    .line 480
    .line 481
    .line 482
    const-string v3, "SpellCheckerSuggestionNotification.notifyShowSuggestion->NotificationCenter.notify"

    .line 483
    .line 484
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 485
    .line 486
    .line 487
    :try_start_3
    invoke-virtual {v0, v7}, Lqpm;->k(Lqph;)Z
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 488
    .line 489
    .line 490
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 491
    .line 492
    .line 493
    goto :goto_5

    .line 494
    :catchall_2
    move-exception v0

    .line 495
    move-object p0, v0

    .line 496
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 497
    .line 498
    .line 499
    throw p0

    .line 500
    :cond_b
    :goto_5
    iget-object v0, p0, Ljzh;->f:Lrrg;

    .line 501
    .line 502
    invoke-virtual {v0}, Lrrg;->k()Ljava/lang/CharSequence;

    .line 503
    .line 504
    .line 505
    move-result-object v3

    .line 506
    instance-of v7, v3, Landroid/text/Spanned;

    .line 507
    .line 508
    if-eqz v7, :cond_d

    .line 509
    .line 510
    move-object v7, v3

    .line 511
    check-cast v7, Landroid/text/Spanned;

    .line 512
    .line 513
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    .line 514
    .line 515
    .line 516
    move-result v8

    .line 517
    const-class v9, Landroid/text/style/BackgroundColorSpan;

    .line 518
    .line 519
    invoke-interface {v7, v6, v8, v9}, Landroid/text/Spanned;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 520
    .line 521
    .line 522
    move-result-object v8

    .line 523
    check-cast v8, [Landroid/text/style/BackgroundColorSpan;

    .line 524
    .line 525
    array-length v9, v8

    .line 526
    move v10, v6

    .line 527
    :goto_6
    if-ge v10, v9, :cond_d

    .line 528
    .line 529
    aget-object v11, v8, v10

    .line 530
    .line 531
    invoke-interface {v7, v11}, Landroid/text/Spanned;->getSpanStart(Ljava/lang/Object;)I

    .line 532
    .line 533
    .line 534
    move-result v12

    .line 535
    if-nez v12, :cond_c

    .line 536
    .line 537
    invoke-interface {v7, v11}, Landroid/text/Spanned;->getSpanEnd(Ljava/lang/Object;)I

    .line 538
    .line 539
    .line 540
    move-result v12

    .line 541
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    .line 542
    .line 543
    .line 544
    move-result v13

    .line 545
    if-ne v12, v13, :cond_c

    .line 546
    .line 547
    invoke-virtual {v11}, Landroid/text/style/BackgroundColorSpan;->getBackgroundColor()I

    .line 548
    .line 549
    .line 550
    move-result v11

    .line 551
    iget v12, p0, Ljzh;->e:I

    .line 552
    .line 553
    if-eq v11, v12, :cond_11

    .line 554
    .line 555
    :cond_c
    add-int/lit8 v10, v10, 0x1

    .line 556
    .line 557
    goto :goto_6

    .line 558
    :cond_d
    invoke-virtual {p0}, Ljzh;->g()Z

    .line 559
    .line 560
    .line 561
    move-result v7

    .line 562
    if-eqz v7, :cond_f

    .line 563
    .line 564
    iget-object v7, p0, Ljzh;->a:Lpac;

    .line 565
    .line 566
    invoke-interface {v7}, Lpac;->b()V

    .line 567
    .line 568
    .line 569
    invoke-virtual {v0}, Lrrg;->j()I

    .line 570
    .line 571
    .line 572
    move-result v8

    .line 573
    invoke-virtual {v0}, Lrrg;->i()I

    .line 574
    .line 575
    .line 576
    move-result v9

    .line 577
    invoke-interface {v7, v8, v9, v3}, Lpac;->t(IILjava/lang/CharSequence;)V

    .line 578
    .line 579
    .line 580
    invoke-virtual {v0}, Lrrg;->p()I

    .line 581
    .line 582
    .line 583
    move-result v8

    .line 584
    if-eq v8, v5, :cond_e

    .line 585
    .line 586
    new-instance v8, Landroid/text/SpannableString;

    .line 587
    .line 588
    invoke-direct {v8, v3}, Landroid/text/SpannableString;-><init>(Ljava/lang/CharSequence;)V

    .line 589
    .line 590
    .line 591
    new-instance v9, Landroid/text/style/BackgroundColorSpan;

    .line 592
    .line 593
    iget v10, p0, Ljzh;->e:I

    .line 594
    .line 595
    invoke-direct {v9, v10}, Landroid/text/style/BackgroundColorSpan;-><init>(I)V

    .line 596
    .line 597
    .line 598
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    .line 599
    .line 600
    .line 601
    move-result v3

    .line 602
    const/16 v10, 0x111

    .line 603
    .line 604
    invoke-virtual {v8, v9, v6, v3, v10}, Landroid/text/SpannableString;->setSpan(Ljava/lang/Object;III)V

    .line 605
    .line 606
    .line 607
    move-object v3, v8

    .line 608
    :cond_e
    invoke-interface {v7, v3, v6}, Lpac;->u(Ljava/lang/CharSequence;I)V

    .line 609
    .line 610
    .line 611
    invoke-virtual {v0}, Lrrg;->j()I

    .line 612
    .line 613
    .line 614
    move-result v3

    .line 615
    invoke-virtual {v0}, Lrrg;->j()I

    .line 616
    .line 617
    .line 618
    move-result v8

    .line 619
    invoke-interface {v7, v3, v8}, Lpac;->n(II)V

    .line 620
    .line 621
    .line 622
    invoke-interface {v7}, Lpac;->i()V

    .line 623
    .line 624
    .line 625
    goto :goto_7

    .line 626
    :cond_f
    iget-boolean v7, p0, Ljzh;->d:Z

    .line 627
    .line 628
    if-nez v7, :cond_10

    .line 629
    .line 630
    iget-object v7, p0, Ljzh;->a:Lpac;

    .line 631
    .line 632
    invoke-virtual {v0}, Lrrg;->j()I

    .line 633
    .line 634
    .line 635
    move-result v8

    .line 636
    invoke-virtual {v0}, Lrrg;->i()I

    .line 637
    .line 638
    .line 639
    move-result v9

    .line 640
    invoke-interface {v7, v8, v9, v3}, Lpac;->t(IILjava/lang/CharSequence;)V

    .line 641
    .line 642
    .line 643
    goto :goto_7

    .line 644
    :cond_10
    iget-object v3, p0, Ljzh;->a:Lpac;

    .line 645
    .line 646
    invoke-interface {v3}, Lpac;->j()V

    .line 647
    .line 648
    .line 649
    :cond_11
    :goto_7
    invoke-static {}, Lrbv;->a()Z

    .line 650
    .line 651
    .line 652
    move-result v3

    .line 653
    if-eqz v3, :cond_12

    .line 654
    .line 655
    sget-object v3, Lrcj;->i:Lqpc;

    .line 656
    .line 657
    invoke-static {v3}, Lqpg;->f(Lqpc;)Z

    .line 658
    .line 659
    .line 660
    move-result v3

    .line 661
    if-eqz v3, :cond_12

    .line 662
    .line 663
    sget-object v3, Lrhy;->g:Lomh;

    .line 664
    .line 665
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 666
    .line 667
    .line 668
    move-result-object v3

    .line 669
    check-cast v3, Ljava/lang/Boolean;

    .line 670
    .line 671
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 672
    .line 673
    .line 674
    move-result v3

    .line 675
    if-eqz v3, :cond_12

    .line 676
    .line 677
    iget-object v3, p0, Ljzh;->a:Lpac;

    .line 678
    .line 679
    const/16 v7, 0x258

    .line 680
    .line 681
    invoke-interface {v3, v7, v7, v5}, Lpac;->gq(III)Lpgo;

    .line 682
    .line 683
    .line 684
    move-result-object v3

    .line 685
    iget-object v3, v3, Lpgo;->b:Ljava/lang/CharSequence;

    .line 686
    .line 687
    invoke-static {v3}, Lnrp;->as(Ljava/lang/CharSequence;)Lrqj;

    .line 688
    .line 689
    .line 690
    move-result-object v3

    .line 691
    invoke-virtual {v3}, Lrqj;->a()I

    .line 692
    .line 693
    .line 694
    move-result v3

    .line 695
    goto :goto_8

    .line 696
    :cond_12
    move v3, v6

    .line 697
    :goto_8
    new-instance v7, Lria;

    .line 698
    .line 699
    invoke-virtual {v0}, Lrrg;->p()I

    .line 700
    .line 701
    .line 702
    move-result v8

    .line 703
    if-ne v8, v2, :cond_13

    .line 704
    .line 705
    move v2, v5

    .line 706
    goto :goto_9

    .line 707
    :cond_13
    move v2, v6

    .line 708
    :goto_9
    invoke-virtual {v0}, Lrrg;->o()[Ljava/lang/String;

    .line 709
    .line 710
    .line 711
    move-result-object v0

    .line 712
    invoke-static {v0}, Lwyx;->p([Ljava/lang/Object;)Lwyx;

    .line 713
    .line 714
    .line 715
    move-result-object v0

    .line 716
    invoke-static {}, Lojy;->a()Ljava/lang/Class;

    .line 717
    .line 718
    .line 719
    move-result-object v8

    .line 720
    if-eqz v8, :cond_14

    .line 721
    .line 722
    const-class v9, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/IJarvisPromptExtension;

    .line 723
    .line 724
    invoke-virtual {v8, v9}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 725
    .line 726
    .line 727
    move-result v8

    .line 728
    if-eqz v8, :cond_14

    .line 729
    .line 730
    move v5, v6

    .line 731
    :cond_14
    invoke-direct {v7, v2, v0, v3, v5}, Lria;-><init>(ZLwyx;IZ)V

    .line 732
    .line 733
    .line 734
    iget-object v0, p0, Ljzh;->a:Lpac;

    .line 735
    .line 736
    invoke-interface {v0, v6}, Lpac;->x(Z)V

    .line 737
    .line 738
    .line 739
    new-instance v2, Lqey;

    .line 740
    .line 741
    const v3, -0x61a80

    .line 742
    .line 743
    .line 744
    invoke-direct {v2, v3, v4, v7, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 745
    .line 746
    .line 747
    new-instance v1, Lojj;

    .line 748
    .line 749
    invoke-direct {v1}, Lojj;-><init>()V

    .line 750
    .line 751
    .line 752
    sget-object v3, Lqdz;->a:Lqdz;

    .line 753
    .line 754
    iput-object v3, v1, Lojj;->a:Lqdz;

    .line 755
    .line 756
    invoke-virtual {v1}, Lojj;->r()V

    .line 757
    .line 758
    .line 759
    invoke-virtual {v1, v2}, Lojj;->o(Lqey;)V

    .line 760
    .line 761
    .line 762
    invoke-interface {v0, v1}, Lpac;->h(Lojj;)V

    .line 763
    .line 764
    .line 765
    iput-object v4, p0, Ljzh;->b:Ljava/lang/Runnable;

    .line 766
    .line 767
    return-void

    .line 768
    :pswitch_9
    iget-object p0, p0, Lgjt;->a:Ljava/lang/Object;

    .line 769
    .line 770
    check-cast p0, Ljjq;

    .line 771
    .line 772
    iget-object v0, p0, Ljjq;->c:Ljjv;

    .line 773
    .line 774
    iget-object v1, v0, Ljjv;->g:Ljava/util/concurrent/atomic/AtomicReference;

    .line 775
    .line 776
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 777
    .line 778
    .line 779
    move-result-object v1

    .line 780
    check-cast v1, Lfyv;

    .line 781
    .line 782
    invoke-virtual {v1}, Lfyv;->i()Z

    .line 783
    .line 784
    .line 785
    move-result v7

    .line 786
    if-eqz v7, :cond_15

    .line 787
    .line 788
    invoke-virtual {v0}, Ljjv;->b()V

    .line 789
    .line 790
    .line 791
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 792
    .line 793
    .line 794
    move-result-object v0

    .line 795
    goto :goto_b

    .line 796
    :cond_15
    invoke-virtual {v1}, Lfyv;->g()Ljava/util/Collection;

    .line 797
    .line 798
    .line 799
    move-result-object v0

    .line 800
    new-instance v7, Lwys;

    .line 801
    .line 802
    invoke-direct {v7, v3}, Lwym;-><init>(I)V

    .line 803
    .line 804
    .line 805
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 806
    .line 807
    .line 808
    move-result-object v8

    .line 809
    const-class v9, Lphf;

    .line 810
    .line 811
    invoke-virtual {v8, v9}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 812
    .line 813
    .line 814
    move-result-object v8

    .line 815
    check-cast v8, Lphf;

    .line 816
    .line 817
    if-eqz v8, :cond_16

    .line 818
    .line 819
    iget-object v8, v8, Lphf;->a:Lpho;

    .line 820
    .line 821
    goto :goto_a

    .line 822
    :cond_16
    move-object v8, v4

    .line 823
    :goto_a
    if-eqz v8, :cond_17

    .line 824
    .line 825
    invoke-interface {v8}, Lpho;->i()Lskw;

    .line 826
    .line 827
    .line 828
    move-result-object v4

    .line 829
    :cond_17
    if-eqz v4, :cond_18

    .line 830
    .line 831
    invoke-virtual {v7, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 832
    .line 833
    .line 834
    :cond_18
    new-array v2, v2, [Lskw;

    .line 835
    .line 836
    invoke-static {}, Lskw;->J()[Lskw;

    .line 837
    .line 838
    .line 839
    move-result-object v4

    .line 840
    aget-object v4, v4, v6

    .line 841
    .line 842
    aput-object v4, v2, v6

    .line 843
    .line 844
    sget-object v4, Ljjj;->a:Lskw;

    .line 845
    .line 846
    aput-object v4, v2, v5

    .line 847
    .line 848
    invoke-virtual {v7, v2}, Lwys;->i([Ljava/lang/Object;)V

    .line 849
    .line 850
    .line 851
    invoke-virtual {v7}, Lwys;->g()Lwyx;

    .line 852
    .line 853
    .line 854
    move-result-object v2

    .line 855
    invoke-static {v0, v2}, Lkii;->d(Ljava/util/Collection;Lwyx;)Lj$/util/stream/Stream;

    .line 856
    .line 857
    .line 858
    move-result-object v0

    .line 859
    invoke-interface {v0}, Lj$/util/stream/Stream;->findFirst()Lj$/util/Optional;

    .line 860
    .line 861
    .line 862
    move-result-object v0

    .line 863
    new-instance v2, Ljjt;

    .line 864
    .line 865
    invoke-direct {v2, v1}, Ljjt;-><init>(Lfyv;)V

    .line 866
    .line 867
    .line 868
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 869
    .line 870
    .line 871
    move-result v1

    .line 872
    if-ne v5, v1, :cond_19

    .line 873
    .line 874
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 875
    .line 876
    .line 877
    move-result-object v0

    .line 878
    iget-object v1, v2, Ljjt;->a:Lfyv;

    .line 879
    .line 880
    check-cast v0, Lulo;

    .line 881
    .line 882
    invoke-virtual {v0}, Lulo;->i()Ljava/lang/String;

    .line 883
    .line 884
    .line 885
    move-result-object v0

    .line 886
    invoke-virtual {v1, v0}, Lfyv;->f(Ljava/lang/String;)Ljava/io/File;

    .line 887
    .line 888
    .line 889
    move-result-object v0

    .line 890
    invoke-static {v0}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 891
    .line 892
    .line 893
    move-result-object v0

    .line 894
    :cond_19
    :goto_b
    move-object v1, v0

    .line 895
    invoke-virtual {v1}, Lj$/util/Optional;->isEmpty()Z

    .line 896
    .line 897
    .line 898
    move-result v0

    .line 899
    if-nez v0, :cond_20

    .line 900
    .line 901
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 902
    .line 903
    .line 904
    move-result-object v0

    .line 905
    check-cast v0, Ljava/io/File;

    .line 906
    .line 907
    const-string v11, "EmoticonDescriptionProviderModule.java"

    .line 908
    .line 909
    :try_start_4
    new-instance v2, Ljava/io/FileInputStream;

    .line 910
    .line 911
    invoke-direct {v2, v0}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V
    :try_end_4
    .catch Ljava/io/FileNotFoundException; {:try_start_4 .. :try_end_4} :catch_1
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0

    .line 912
    .line 913
    .line 914
    :try_start_5
    invoke-static {}, Laawt;->a()Laawt;

    .line 915
    .line 916
    .line 917
    move-result-object v0

    .line 918
    sget-object v4, Ljjl;->a:Ljjl;

    .line 919
    .line 920
    sget v6, Laawj;->l:I

    .line 921
    .line 922
    new-instance v6, Laawi;

    .line 923
    .line 924
    const/16 v7, 0x1000

    .line 925
    .line 926
    invoke-direct {v6, v2, v7}, Laawi;-><init>(Ljava/io/InputStream;I)V

    .line 927
    .line 928
    .line 929
    invoke-static {v4, v6, v0}, Laaxe;->z(Laaxe;Laawj;Laawt;)Laaxe;

    .line 930
    .line 931
    .line 932
    move-result-object v0

    .line 933
    invoke-static {v0}, Laaxe;->S(Laaxe;)V

    .line 934
    .line 935
    .line 936
    check-cast v0, Ljjl;
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 937
    .line 938
    :try_start_6
    invoke-virtual {v2}, Ljava/io/FileInputStream;->close()V
    :try_end_6
    .catch Ljava/io/FileNotFoundException; {:try_start_6 .. :try_end_6} :catch_1
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_0

    .line 939
    .line 940
    .line 941
    goto :goto_e

    .line 942
    :catchall_3
    move-exception v0

    .line 943
    move-object v4, v0

    .line 944
    :try_start_7
    invoke-virtual {v2}, Ljava/io/FileInputStream;->close()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_4

    .line 945
    .line 946
    .line 947
    goto :goto_c

    .line 948
    :catchall_4
    move-exception v0

    .line 949
    :try_start_8
    invoke-virtual {v4, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 950
    .line 951
    .line 952
    :goto_c
    throw v4
    :try_end_8
    .catch Ljava/io/FileNotFoundException; {:try_start_8 .. :try_end_8} :catch_1
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_0

    .line 953
    :catch_0
    move-exception v0

    .line 954
    move-object v12, v0

    .line 955
    sget-object v0, Ljjq;->a:Lxhg;

    .line 956
    .line 957
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 958
    .line 959
    .line 960
    move-result-object v6

    .line 961
    const-string v7, "Couldn\'t load emoticon content descriptions from disk"

    .line 962
    .line 963
    const-string v8, "com/google/android/apps/inputmethod/libs/search/emoticon/accessibility/EmoticonDescriptionProviderModule"

    .line 964
    .line 965
    const-string v9, "parseDescriptionFile"

    .line 966
    .line 967
    const/16 v10, 0xa5

    .line 968
    .line 969
    invoke-static/range {v6 .. v12}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 970
    .line 971
    .line 972
    goto :goto_d

    .line 973
    :catch_1
    move-exception v0

    .line 974
    move-object v12, v0

    .line 975
    sget-object v0, Ljjq;->a:Lxhg;

    .line 976
    .line 977
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 978
    .line 979
    .line 980
    move-result-object v6

    .line 981
    const-string v7, "Couldn\'t find emoticon content description file on disk"

    .line 982
    .line 983
    const-string v8, "com/google/android/apps/inputmethod/libs/search/emoticon/accessibility/EmoticonDescriptionProviderModule"

    .line 984
    .line 985
    const-string v9, "parseDescriptionFile"

    .line 986
    .line 987
    const/16 v10, 0xa3

    .line 988
    .line 989
    invoke-static/range {v6 .. v12}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 990
    .line 991
    .line 992
    :goto_d
    sget-object v0, Ljjl;->a:Ljjl;

    .line 993
    .line 994
    :goto_e
    new-instance v2, Lwza;

    .line 995
    .line 996
    invoke-direct {v2, v3}, Lwza;-><init>(I)V

    .line 997
    .line 998
    .line 999
    iget-object v0, v0, Ljjl;->b:Laaxu;

    .line 1000
    .line 1001
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1002
    .line 1003
    .line 1004
    move-result-object v0

    .line 1005
    :goto_f
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 1006
    .line 1007
    .line 1008
    move-result v3

    .line 1009
    if-eqz v3, :cond_1b

    .line 1010
    .line 1011
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1012
    .line 1013
    .line 1014
    move-result-object v3

    .line 1015
    check-cast v3, Ljjk;

    .line 1016
    .line 1017
    iget-object v4, v3, Ljjk;->c:Laaxu;

    .line 1018
    .line 1019
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1020
    .line 1021
    .line 1022
    move-result-object v4

    .line 1023
    :goto_10
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 1024
    .line 1025
    .line 1026
    move-result v6

    .line 1027
    if-eqz v6, :cond_1a

    .line 1028
    .line 1029
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1030
    .line 1031
    .line 1032
    move-result-object v6

    .line 1033
    check-cast v6, Ljava/lang/String;

    .line 1034
    .line 1035
    iget-object v7, v3, Ljjk;->b:Ljava/lang/String;

    .line 1036
    .line 1037
    invoke-virtual {v2, v6, v7}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1038
    .line 1039
    .line 1040
    goto :goto_10

    .line 1041
    :cond_1a
    goto :goto_f

    .line 1042
    :cond_1b
    iget-object p0, p0, Ljjq;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 1043
    .line 1044
    invoke-virtual {v2, v5}, Lwza;->f(Z)Lwze;

    .line 1045
    .line 1046
    .line 1047
    move-result-object v0

    .line 1048
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 1049
    .line 1050
    .line 1051
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 1052
    .line 1053
    .line 1054
    move-result-object p0

    .line 1055
    check-cast p0, Lwze;

    .line 1056
    .line 1057
    invoke-virtual {p0}, Lwze;->size()I

    .line 1058
    .line 1059
    .line 1060
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 1061
    .line 1062
    .line 1063
    move-result-object p0

    .line 1064
    check-cast p0, Ljava/io/File;

    .line 1065
    .line 1066
    invoke-virtual {p0}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 1067
    .line 1068
    .line 1069
    return-void

    .line 1070
    :pswitch_a
    iget-object p0, p0, Lgjt;->a:Ljava/lang/Object;

    .line 1071
    .line 1072
    check-cast p0, Lhec;

    .line 1073
    .line 1074
    iget-boolean v0, p0, Lhec;->k:Z

    .line 1075
    .line 1076
    if-eqz v0, :cond_1c

    .line 1077
    .line 1078
    invoke-virtual {p0}, Lhec;->y()V

    .line 1079
    .line 1080
    .line 1081
    :cond_1c
    invoke-virtual {p0}, Lhec;->Q()V

    .line 1082
    .line 1083
    .line 1084
    return-void

    .line 1085
    :pswitch_b
    iget-object p0, p0, Lgjt;->a:Ljava/lang/Object;

    .line 1086
    .line 1087
    check-cast p0, Lity;

    .line 1088
    .line 1089
    invoke-virtual {p0}, Lity;->d()V

    .line 1090
    .line 1091
    .line 1092
    return-void

    .line 1093
    :pswitch_c
    sget-object v0, Lsnk;->Q:Lomh;

    .line 1094
    .line 1095
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 1096
    .line 1097
    .line 1098
    move-result-object v0

    .line 1099
    check-cast v0, Ljava/lang/Boolean;

    .line 1100
    .line 1101
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1102
    .line 1103
    .line 1104
    move-result v0

    .line 1105
    iget-object p0, p0, Lgjt;->a:Ljava/lang/Object;

    .line 1106
    .line 1107
    const-string v2, "NgaExtension.java"

    .line 1108
    .line 1109
    if-eqz v0, :cond_1e

    .line 1110
    .line 1111
    check-cast p0, Liqf;

    .line 1112
    .line 1113
    iget-object v0, p0, Liqf;->h:Litc;

    .line 1114
    .line 1115
    move-object v1, v0

    .line 1116
    check-cast v1, Lisv;

    .line 1117
    .line 1118
    iget-boolean v1, v1, Lisv;->f:Z

    .line 1119
    .line 1120
    if-eqz v1, :cond_1d

    .line 1121
    .line 1122
    invoke-interface {v0}, Litc;->g()V

    .line 1123
    .line 1124
    .line 1125
    iget-object v0, p0, Liqf;->d:Liqo;

    .line 1126
    .line 1127
    invoke-virtual {v0}, Liqo;->e()Z

    .line 1128
    .line 1129
    .line 1130
    move-result v0

    .line 1131
    if-eqz v0, :cond_1d

    .line 1132
    .line 1133
    sget-object v0, Liqf;->a:Lxhg;

    .line 1134
    .line 1135
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 1136
    .line 1137
    .line 1138
    move-result-object v0

    .line 1139
    check-cast v0, Lxhd;

    .line 1140
    .line 1141
    const-string v1, "com/google/android/apps/inputmethod/libs/nga/impl/NgaExtension"

    .line 1142
    .line 1143
    const-string v3, "onNgaMicTapHandshakeTimeout"

    .line 1144
    .line 1145
    const/16 v4, 0x343

    .line 1146
    .line 1147
    invoke-interface {v0, v1, v3, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1148
    .line 1149
    .line 1150
    move-result-object v0

    .line 1151
    check-cast v0, Lxhd;

    .line 1152
    .line 1153
    const-string v1, "Requesting NGA stop to switch to fallback. [SDG]"

    .line 1154
    .line 1155
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1156
    .line 1157
    .line 1158
    iget-object p0, p0, Liqf;->e:Liqm;

    .line 1159
    .line 1160
    iput-boolean v5, p0, Liqm;->d:Z

    .line 1161
    .line 1162
    return-void

    .line 1163
    :cond_1d
    const-string v0, "Fallback not eligible. Showing toast."

    .line 1164
    .line 1165
    invoke-virtual {p0, v0}, Liqf;->c(Ljava/lang/String;)V

    .line 1166
    .line 1167
    .line 1168
    return-void

    .line 1169
    :cond_1e
    check-cast p0, Liqf;

    .line 1170
    .line 1171
    iget-object v0, p0, Liqf;->k:Liql;

    .line 1172
    .line 1173
    if-eqz v0, :cond_1f

    .line 1174
    .line 1175
    invoke-virtual {v0}, Liql;->b()V

    .line 1176
    .line 1177
    .line 1178
    :cond_1f
    iget-object v0, p0, Liqf;->D:Loki;

    .line 1179
    .line 1180
    new-instance v3, Lqey;

    .line 1181
    .line 1182
    const/16 v5, -0x273a

    .line 1183
    .line 1184
    invoke-direct {v3, v5, v4, v4, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 1185
    .line 1186
    .line 1187
    invoke-static {v3}, Lojj;->d(Lqey;)Lojj;

    .line 1188
    .line 1189
    .line 1190
    move-result-object v1

    .line 1191
    invoke-virtual {v0, v1}, Loki;->O(Lojj;)V

    .line 1192
    .line 1193
    .line 1194
    iget-object v0, p0, Liqf;->h:Litc;

    .line 1195
    .line 1196
    invoke-interface {v0}, Litc;->g()V

    .line 1197
    .line 1198
    .line 1199
    invoke-interface {v0}, Litc;->a()V

    .line 1200
    .line 1201
    .line 1202
    sget-object v0, Liqf;->a:Lxhg;

    .line 1203
    .line 1204
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1205
    .line 1206
    .line 1207
    move-result-object v0

    .line 1208
    check-cast v0, Lxhd;

    .line 1209
    .line 1210
    const-string v1, "com/google/android/apps/inputmethod/libs/nga/impl/NgaExtension"

    .line 1211
    .line 1212
    const-string v3, "onNgaMicTapHandshakeTimeout"

    .line 1213
    .line 1214
    const/16 v4, 0x35b

    .line 1215
    .line 1216
    invoke-interface {v0, v1, v3, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1217
    .line 1218
    .line 1219
    move-result-object v0

    .line 1220
    check-cast v0, Lxhd;

    .line 1221
    .line 1222
    const-string v1, "Failed to handle mic tap. [SDG]"

    .line 1223
    .line 1224
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1225
    .line 1226
    .line 1227
    iget-object p0, p0, Liqf;->z:Lqhw;

    .line 1228
    .line 1229
    sget-object v0, Lsni;->h:Lsni;

    .line 1230
    .line 1231
    new-array v1, v6, [Ljava/lang/Object;

    .line 1232
    .line 1233
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1234
    .line 1235
    .line 1236
    goto :goto_11

    .line 1237
    :pswitch_d
    iget-object p0, p0, Lgjt;->a:Ljava/lang/Object;

    .line 1238
    .line 1239
    check-cast p0, Lhjo;

    .line 1240
    .line 1241
    iput-boolean v6, p0, Lhjo;->e:Z

    .line 1242
    .line 1243
    invoke-virtual {p0}, Lhjo;->v()V

    .line 1244
    .line 1245
    .line 1246
    goto :goto_11

    .line 1247
    :pswitch_e
    iget-object p0, p0, Lgjt;->a:Ljava/lang/Object;

    .line 1248
    .line 1249
    check-cast p0, Lhjo;

    .line 1250
    .line 1251
    iput-boolean v5, p0, Lhjo;->e:Z

    .line 1252
    .line 1253
    invoke-virtual {p0}, Lhjo;->v()V

    .line 1254
    .line 1255
    .line 1256
    goto :goto_11

    .line 1257
    :pswitch_f
    iget-object p0, p0, Lgjt;->a:Ljava/lang/Object;

    .line 1258
    .line 1259
    invoke-interface {p0}, Lqib;->b()V

    .line 1260
    .line 1261
    .line 1262
    goto :goto_11

    .line 1263
    :pswitch_10
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;->d:Lxhg;

    .line 1264
    .line 1265
    iget-object p0, p0, Lgjt;->a:Ljava/lang/Object;

    .line 1266
    .line 1267
    sget-object v0, Lgya;->b:Lgya;

    .line 1268
    .line 1269
    new-array v1, v6, [Ljava/lang/Object;

    .line 1270
    .line 1271
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1272
    .line 1273
    .line 1274
    goto :goto_11

    .line 1275
    :pswitch_11
    sget v0, Lgdt;->c:I

    .line 1276
    .line 1277
    iget-object p0, p0, Lgjt;->a:Ljava/lang/Object;

    .line 1278
    .line 1279
    move-object v0, p0

    .line 1280
    check-cast v0, Lgdt;

    .line 1281
    .line 1282
    iget-object v0, v0, Lgdt;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 1283
    .line 1284
    invoke-virtual {v0, v6}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 1285
    .line 1286
    .line 1287
    check-cast p0, Lnqt;

    .line 1288
    .line 1289
    invoke-virtual {p0}, Lnqt;->q()V

    .line 1290
    .line 1291
    .line 1292
    goto :goto_11

    .line 1293
    :pswitch_12
    sget-object v0, Lhcd;->c:Lomh;

    .line 1294
    .line 1295
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 1296
    .line 1297
    .line 1298
    move-result-object v0

    .line 1299
    check-cast v0, Ljava/lang/Boolean;

    .line 1300
    .line 1301
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1302
    .line 1303
    .line 1304
    move-result v0

    .line 1305
    if-nez v0, :cond_20

    .line 1306
    .line 1307
    iget-object p0, p0, Lgjt;->a:Ljava/lang/Object;

    .line 1308
    .line 1309
    check-cast p0, Lgju;

    .line 1310
    .line 1311
    iget-object p0, p0, Lgju;->b:Landroid/content/Context;

    .line 1312
    .line 1313
    invoke-static {p0}, Lhcc;->b(Landroid/content/Context;)Lhcc;

    .line 1314
    .line 1315
    .line 1316
    move-result-object p0

    .line 1317
    invoke-virtual {p0, v5}, Lhcc;->c(Z)V

    .line 1318
    .line 1319
    .line 1320
    :cond_20
    :goto_11
    :pswitch_13
    return-void

    .line 1321
    :pswitch_data_0
    .packed-switch 0x0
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
        :pswitch_13
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
