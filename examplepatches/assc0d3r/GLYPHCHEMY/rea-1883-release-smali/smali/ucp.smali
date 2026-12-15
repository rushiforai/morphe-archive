.class public final Lucp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final synthetic $cid:I

.field private final a:Labug;

.field private final b:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;I)V
    .locals 0

    .line 1
    iput p3, p0, Lucp;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lucp;->a:Labug;

    .line 7
    .line 8
    iput-object p2, p0, Lucp;->b:Labug;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Labug;Labug;I[I)V
    .locals 0

    .line 11
    iput p3, p0, Lucp;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lucp;->b:Labug;

    iput-object p2, p0, Lucp;->a:Labug;

    return-void
.end method


# virtual methods
.method public final synthetic get()Ljava/lang/Object;
    .locals 6

    .line 1
    iget v0, p0, Lucp;->$cid:I

    .line 2
    .line 3
    const-string v1, "mdd_pds_config"

    .line 4
    .line 5
    const-string v2, "Cannot return null from a non-@Nullable @Provides method"

    .line 6
    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lucp;->b:Labug;

    .line 11
    .line 12
    check-cast v0, Labuc;

    .line 13
    .line 14
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast v0, Lwrk;

    .line 17
    .line 18
    iget-object p0, p0, Lucp;->a:Labug;

    .line 19
    .line 20
    invoke-static {v0, p0}, La;->R(Lwrk;Lactd;)Ljava/util/Set;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    if-eqz p0, :cond_5

    .line 25
    .line 26
    return-object p0

    .line 27
    :pswitch_0
    iget-object v0, p0, Lucp;->b:Labug;

    .line 28
    .line 29
    check-cast v0, Labuc;

    .line 30
    .line 31
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast v0, Lwrk;

    .line 34
    .line 35
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    if-eqz v0, :cond_0

    .line 40
    .line 41
    iget-object p0, p0, Lucp;->a:Labug;

    .line 42
    .line 43
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    check-cast p0, Luyg;

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    new-instance p0, Luyg;

    .line 51
    .line 52
    const/4 v0, 0x0

    .line 53
    invoke-direct {p0, v0, v0}, Luyg;-><init>([B[B)V

    .line 54
    .line 55
    .line 56
    :goto_0
    invoke-static {p0}, Lzws;->l(Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    return-object p0

    .line 60
    :pswitch_1
    iget-object v0, p0, Lucp;->a:Labug;

    .line 61
    .line 62
    iget-object p0, p0, Lucp;->b:Labug;

    .line 63
    .line 64
    check-cast p0, Leud;

    .line 65
    .line 66
    invoke-virtual {p0}, Leud;->a()Lwrk;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    invoke-static {p0, v0}, La;->R(Lwrk;Lactd;)Ljava/util/Set;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    if-nez p0, :cond_4

    .line 75
    .line 76
    new-instance p0, Ljava/lang/NullPointerException;

    .line 77
    .line 78
    invoke-direct {p0, v2}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    throw p0

    .line 82
    :pswitch_2
    iget-object v0, p0, Lucp;->b:Labug;

    .line 83
    .line 84
    check-cast v0, Leud;

    .line 85
    .line 86
    invoke-virtual {v0}, Leud;->a()Lwrk;

    .line 87
    .line 88
    .line 89
    iget-object p0, p0, Lucp;->a:Labug;

    .line 90
    .line 91
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    check-cast p0, Lvar;

    .line 96
    .line 97
    invoke-static {p0}, Lzws;->l(Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    return-object p0

    .line 101
    :pswitch_3
    iget-object v0, p0, Lucp;->a:Labug;

    .line 102
    .line 103
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    check-cast v0, Luur;

    .line 108
    .line 109
    iget-object p0, p0, Lucp;->b:Labug;

    .line 110
    .line 111
    invoke-static {p0}, Labua;->a(Labug;)Labso;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    new-instance v1, Lvag;

    .line 116
    .line 117
    invoke-direct {v1, v0, p0}, Lvag;-><init>(Luur;Labso;)V

    .line 118
    .line 119
    .line 120
    goto/16 :goto_2

    .line 121
    .line 122
    :pswitch_4
    iget-object v0, p0, Lucp;->b:Labug;

    .line 123
    .line 124
    check-cast v0, Labuc;

    .line 125
    .line 126
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 127
    .line 128
    check-cast v0, Lwrk;

    .line 129
    .line 130
    iget-object p0, p0, Lucp;->a:Labug;

    .line 131
    .line 132
    invoke-static {v0, p0}, La;->R(Lwrk;Lactd;)Ljava/util/Set;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    if-nez p0, :cond_4

    .line 137
    .line 138
    new-instance p0, Ljava/lang/NullPointerException;

    .line 139
    .line 140
    invoke-direct {p0, v2}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 141
    .line 142
    .line 143
    throw p0

    .line 144
    :pswitch_5
    iget-object v0, p0, Lucp;->b:Labug;

    .line 145
    .line 146
    check-cast v0, Leud;

    .line 147
    .line 148
    invoke-virtual {v0}, Leud;->a()Lwrk;

    .line 149
    .line 150
    .line 151
    iget-object p0, p0, Lucp;->a:Labug;

    .line 152
    .line 153
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    check-cast p0, Luwi;

    .line 158
    .line 159
    new-instance v0, Lxev;

    .line 160
    .line 161
    invoke-direct {v0, p0}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 162
    .line 163
    .line 164
    goto/16 :goto_4

    .line 165
    .line 166
    :pswitch_6
    iget-object v0, p0, Lucp;->a:Labug;

    .line 167
    .line 168
    check-cast v0, Leud;

    .line 169
    .line 170
    invoke-virtual {v0}, Leud;->a()Lwrk;

    .line 171
    .line 172
    .line 173
    iget-object p0, p0, Lucp;->b:Labug;

    .line 174
    .line 175
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 176
    .line 177
    .line 178
    move-result-object p0

    .line 179
    check-cast p0, Luyb;

    .line 180
    .line 181
    new-instance v0, Lxev;

    .line 182
    .line 183
    invoke-direct {v0, p0}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 184
    .line 185
    .line 186
    goto/16 :goto_4

    .line 187
    .line 188
    :pswitch_7
    iget-object v0, p0, Lucp;->b:Labug;

    .line 189
    .line 190
    check-cast v0, Labuc;

    .line 191
    .line 192
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 193
    .line 194
    check-cast v0, Lwrk;

    .line 195
    .line 196
    iget-object p0, p0, Lucp;->a:Labug;

    .line 197
    .line 198
    invoke-static {v0, p0}, La;->R(Lwrk;Lactd;)Ljava/util/Set;

    .line 199
    .line 200
    .line 201
    move-result-object p0

    .line 202
    if-nez p0, :cond_4

    .line 203
    .line 204
    new-instance p0, Ljava/lang/NullPointerException;

    .line 205
    .line 206
    invoke-direct {p0, v2}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 207
    .line 208
    .line 209
    throw p0

    .line 210
    :pswitch_8
    iget-object v0, p0, Lucp;->a:Labug;

    .line 211
    .line 212
    iget-object p0, p0, Lucp;->b:Labug;

    .line 213
    .line 214
    check-cast p0, Leud;

    .line 215
    .line 216
    invoke-virtual {p0}, Leud;->a()Lwrk;

    .line 217
    .line 218
    .line 219
    move-result-object p0

    .line 220
    invoke-static {p0, v0}, La;->R(Lwrk;Lactd;)Ljava/util/Set;

    .line 221
    .line 222
    .line 223
    move-result-object p0

    .line 224
    if-nez p0, :cond_4

    .line 225
    .line 226
    new-instance p0, Ljava/lang/NullPointerException;

    .line 227
    .line 228
    invoke-direct {p0, v2}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 229
    .line 230
    .line 231
    throw p0

    .line 232
    :pswitch_9
    iget-object v0, p0, Lucp;->b:Labug;

    .line 233
    .line 234
    check-cast v0, Labuc;

    .line 235
    .line 236
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 237
    .line 238
    check-cast v0, Lwrk;

    .line 239
    .line 240
    iget-object p0, p0, Lucp;->a:Labug;

    .line 241
    .line 242
    new-instance v1, Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;

    .line 243
    .line 244
    invoke-direct {v1, v0, p0}, Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;-><init>(Lwrk;Lactd;)V

    .line 245
    .line 246
    .line 247
    goto :goto_2

    .line 248
    :pswitch_a
    iget-object v0, p0, Lucp;->b:Labug;

    .line 249
    .line 250
    check-cast v0, Labuc;

    .line 251
    .line 252
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 253
    .line 254
    check-cast v0, Lwrk;

    .line 255
    .line 256
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 257
    .line 258
    .line 259
    move-result v0

    .line 260
    if-nez v0, :cond_1

    .line 261
    .line 262
    sget-object p0, Lxej;->a:Lxej;

    .line 263
    .line 264
    goto :goto_1

    .line 265
    :cond_1
    iget-object p0, p0, Lucp;->a:Labug;

    .line 266
    .line 267
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 268
    .line 269
    .line 270
    move-result-object p0

    .line 271
    check-cast p0, Luwi;

    .line 272
    .line 273
    new-instance v0, Lxev;

    .line 274
    .line 275
    invoke-direct {v0, p0}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 276
    .line 277
    .line 278
    move-object p0, v0

    .line 279
    :goto_1
    if-nez p0, :cond_4

    .line 280
    .line 281
    new-instance p0, Ljava/lang/NullPointerException;

    .line 282
    .line 283
    invoke-direct {p0, v2}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 284
    .line 285
    .line 286
    throw p0

    .line 287
    :pswitch_b
    iget-object v0, p0, Lucp;->b:Labug;

    .line 288
    .line 289
    check-cast v0, Leud;

    .line 290
    .line 291
    invoke-virtual {v0}, Leud;->a()Lwrk;

    .line 292
    .line 293
    .line 294
    iget-object p0, p0, Lucp;->a:Labug;

    .line 295
    .line 296
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 297
    .line 298
    .line 299
    move-result-object p0

    .line 300
    check-cast p0, Luwi;

    .line 301
    .line 302
    new-instance v0, Lxev;

    .line 303
    .line 304
    invoke-direct {v0, p0}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 305
    .line 306
    .line 307
    goto/16 :goto_4

    .line 308
    .line 309
    :pswitch_c
    iget-object v0, p0, Lucp;->a:Labug;

    .line 310
    .line 311
    iget-object p0, p0, Lucp;->b:Labug;

    .line 312
    .line 313
    check-cast p0, Luuo;

    .line 314
    .line 315
    invoke-virtual {p0}, Luuo;->a()Lysr;

    .line 316
    .line 317
    .line 318
    move-result-object p0

    .line 319
    check-cast v0, Luch;

    .line 320
    .line 321
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 322
    .line 323
    .line 324
    move-result-object v0

    .line 325
    new-instance v1, Lucn;

    .line 326
    .line 327
    invoke-direct {v1, p0, v0}, Lucn;-><init>(Lysr;Landroid/content/Context;)V

    .line 328
    .line 329
    .line 330
    goto :goto_2

    .line 331
    :pswitch_d
    iget-object v0, p0, Lucp;->b:Labug;

    .line 332
    .line 333
    iget-object p0, p0, Lucp;->a:Labug;

    .line 334
    .line 335
    check-cast p0, Luch;

    .line 336
    .line 337
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 338
    .line 339
    .line 340
    move-result-object p0

    .line 341
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 342
    .line 343
    .line 344
    move-result-object v0

    .line 345
    check-cast v0, Luva;

    .line 346
    .line 347
    new-instance v1, Lucg;

    .line 348
    .line 349
    invoke-direct {v1, p0, v0}, Lucg;-><init>(Landroid/content/Context;Luva;)V

    .line 350
    .line 351
    .line 352
    :goto_2
    move-object p0, v1

    .line 353
    return-object p0

    .line 354
    :pswitch_e
    iget-object v0, p0, Lucp;->b:Labug;

    .line 355
    .line 356
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 357
    .line 358
    .line 359
    move-result-object v0

    .line 360
    check-cast v0, Lusq;

    .line 361
    .line 362
    iget v1, v0, Lusq;->b:I

    .line 363
    .line 364
    iget v0, v0, Lusq;->a:I

    .line 365
    .line 366
    iget-object p0, p0, Lucp;->a:Labug;

    .line 367
    .line 368
    check-cast p0, Lmpn;

    .line 369
    .line 370
    invoke-virtual {p0}, Lmpn;->a()Llhc;

    .line 371
    .line 372
    .line 373
    move-result-object p0

    .line 374
    new-instance v3, Ljava/util/concurrent/ScheduledThreadPoolExecutor;

    .line 375
    .line 376
    new-instance v4, Luso;

    .line 377
    .line 378
    invoke-direct {v4, v0}, Luso;-><init>(I)V

    .line 379
    .line 380
    .line 381
    new-instance v0, Lusn;

    .line 382
    .line 383
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 384
    .line 385
    .line 386
    invoke-direct {v3, v1, v4, v0}, Ljava/util/concurrent/ScheduledThreadPoolExecutor;-><init>(ILjava/util/concurrent/ThreadFactory;Ljava/util/concurrent/RejectedExecutionHandler;)V

    .line 387
    .line 388
    .line 389
    invoke-virtual {v3, v1}, Ljava/util/concurrent/ScheduledThreadPoolExecutor;->setMaximumPoolSize(I)V

    .line 390
    .line 391
    .line 392
    invoke-static {v3}, Lxku;->aa(Ljava/util/concurrent/ScheduledExecutorService;)Lycf;

    .line 393
    .line 394
    .line 395
    move-result-object v0

    .line 396
    iget-object p0, p0, Llhc;->a:Ljava/lang/Object;

    .line 397
    .line 398
    if-eqz p0, :cond_2

    .line 399
    .line 400
    invoke-interface {p0}, Lmpo;->a()Lycf;

    .line 401
    .line 402
    .line 403
    move-result-object p0

    .line 404
    goto :goto_3

    .line 405
    :cond_2
    move-object p0, v0

    .line 406
    :goto_3
    if-nez p0, :cond_4

    .line 407
    .line 408
    new-instance p0, Ljava/lang/NullPointerException;

    .line 409
    .line 410
    invoke-direct {p0, v2}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 411
    .line 412
    .line 413
    throw p0

    .line 414
    :pswitch_f
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 415
    .line 416
    .line 417
    move-result-object v0

    .line 418
    invoke-static {v0}, Lvmf;->h(Ljava/lang/Thread;)Z

    .line 419
    .line 420
    .line 421
    move-result v0

    .line 422
    if-nez v0, :cond_3

    .line 423
    .line 424
    iget-object v0, p0, Lucp;->a:Labug;

    .line 425
    .line 426
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 427
    .line 428
    .line 429
    move-result-object v0

    .line 430
    check-cast v0, Luwe;

    .line 431
    .line 432
    invoke-static {}, Luwe;->b()Z

    .line 433
    .line 434
    .line 435
    move-result v1

    .line 436
    if-nez v1, :cond_3

    .line 437
    .line 438
    sget-object v1, Lusp;->a:Lxhg;

    .line 439
    .line 440
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 441
    .line 442
    .line 443
    move-result-object v1

    .line 444
    check-cast v1, Lxhd;

    .line 445
    .line 446
    const/16 v2, 0x1d

    .line 447
    .line 448
    const-string v3, "CrashOnBadPrimesConfiguration.java"

    .line 449
    .line 450
    const-string v4, "com/google/android/libraries/performance/primes/CrashOnBadPrimesConfiguration"

    .line 451
    .line 452
    const-string v5, "observedBackgroundInitialization"

    .line 453
    .line 454
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 455
    .line 456
    .line 457
    move-result-object v1

    .line 458
    check-cast v1, Lxhd;

    .line 459
    .line 460
    iget-object v2, v0, Luwe;->a:Ljava/lang/Object;

    .line 461
    .line 462
    const-string v3, "Primes init triggered from background in package: %s"

    .line 463
    .line 464
    invoke-interface {v1, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 465
    .line 466
    .line 467
    invoke-virtual {v0}, Luwe;->a()Z

    .line 468
    .line 469
    .line 470
    move-result v0

    .line 471
    if-nez v0, :cond_3

    .line 472
    .line 473
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 474
    .line 475
    const/4 v0, 0x1

    .line 476
    new-array v0, v0, [Ljava/lang/Object;

    .line 477
    .line 478
    const/4 v1, 0x0

    .line 479
    aput-object v2, v0, v1

    .line 480
    .line 481
    invoke-static {v3, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 482
    .line 483
    .line 484
    move-result-object v0

    .line 485
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 486
    .line 487
    .line 488
    throw p0

    .line 489
    :cond_3
    iget-object p0, p0, Lucp;->b:Labug;

    .line 490
    .line 491
    new-instance v0, Lusi;

    .line 492
    .line 493
    check-cast p0, Lusl;

    .line 494
    .line 495
    invoke-virtual {p0}, Lusl;->a()Lusk;

    .line 496
    .line 497
    .line 498
    move-result-object p0

    .line 499
    invoke-direct {v0, p0}, Lusi;-><init>(Lusj;)V

    .line 500
    .line 501
    .line 502
    :goto_4
    move-object p0, v0

    .line 503
    return-object p0

    .line 504
    :pswitch_10
    iget-object v0, p0, Lucp;->b:Labug;

    .line 505
    .line 506
    iget-object p0, p0, Lucp;->a:Labug;

    .line 507
    .line 508
    check-cast p0, Luch;

    .line 509
    .line 510
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 511
    .line 512
    .line 513
    move-result-object p0

    .line 514
    check-cast v0, Lvax;

    .line 515
    .line 516
    invoke-virtual {v0}, Lvax;->a()Lwrk;

    .line 517
    .line 518
    .line 519
    move-result-object v0

    .line 520
    new-instance v1, Lpvb;

    .line 521
    .line 522
    const/16 v2, 0x10

    .line 523
    .line 524
    invoke-direct {v1, p0, v2}, Lpvb;-><init>(Ljava/lang/Object;I)V

    .line 525
    .line 526
    .line 527
    invoke-virtual {v0, v1}, Lwrk;->d(Ljava/lang/Object;)Ljava/lang/Object;

    .line 528
    .line 529
    .line 530
    move-result-object p0

    .line 531
    check-cast p0, Lwsj;

    .line 532
    .line 533
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 534
    .line 535
    .line 536
    move-result-object p0

    .line 537
    check-cast p0, Landroid/content/SharedPreferences;

    .line 538
    .line 539
    invoke-static {p0}, Lzws;->l(Ljava/lang/Object;)V

    .line 540
    .line 541
    .line 542
    return-object p0

    .line 543
    :pswitch_11
    iget-object v0, p0, Lucp;->b:Labug;

    .line 544
    .line 545
    iget-object p0, p0, Lucp;->a:Labug;

    .line 546
    .line 547
    check-cast p0, Luch;

    .line 548
    .line 549
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 550
    .line 551
    .line 552
    move-result-object p0

    .line 553
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 554
    .line 555
    .line 556
    move-result-object v0

    .line 557
    check-cast v0, Lwrk;

    .line 558
    .line 559
    sget-object v3, Lvmn;->a:Ljava/util/regex/Pattern;

    .line 560
    .line 561
    new-instance v3, Lvmm;

    .line 562
    .line 563
    invoke-direct {v3, p0}, Lvmm;-><init>(Landroid/content/Context;)V

    .line 564
    .line 565
    .line 566
    invoke-virtual {v3, v1}, Lvmm;->d(Ljava/lang/String;)V

    .line 567
    .line 568
    .line 569
    const-string p0, "DiagSharedFiles"

    .line 570
    .line 571
    invoke-static {p0, v0}, Lvki;->ag(Ljava/lang/String;Lwrk;)Ljava/lang/String;

    .line 572
    .line 573
    .line 574
    move-result-object p0

    .line 575
    invoke-virtual {v3, p0}, Lvmm;->e(Ljava/lang/String;)V

    .line 576
    .line 577
    .line 578
    invoke-virtual {v3}, Lvmm;->a()Landroid/net/Uri;

    .line 579
    .line 580
    .line 581
    move-result-object p0

    .line 582
    if-nez p0, :cond_4

    .line 583
    .line 584
    new-instance p0, Ljava/lang/NullPointerException;

    .line 585
    .line 586
    invoke-direct {p0, v2}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 587
    .line 588
    .line 589
    throw p0

    .line 590
    :pswitch_12
    iget-object v0, p0, Lucp;->b:Labug;

    .line 591
    .line 592
    iget-object p0, p0, Lucp;->a:Labug;

    .line 593
    .line 594
    check-cast p0, Luch;

    .line 595
    .line 596
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 597
    .line 598
    .line 599
    move-result-object p0

    .line 600
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 601
    .line 602
    .line 603
    move-result-object v0

    .line 604
    check-cast v0, Lwrk;

    .line 605
    .line 606
    sget-object v3, Lvmn;->a:Ljava/util/regex/Pattern;

    .line 607
    .line 608
    new-instance v3, Lvmm;

    .line 609
    .line 610
    invoke-direct {v3, p0}, Lvmm;-><init>(Landroid/content/Context;)V

    .line 611
    .line 612
    .line 613
    invoke-virtual {v3, v1}, Lvmm;->d(Ljava/lang/String;)V

    .line 614
    .line 615
    .line 616
    const-string p0, "DiagFileGroups"

    .line 617
    .line 618
    invoke-static {p0, v0}, Lvki;->ag(Ljava/lang/String;Lwrk;)Ljava/lang/String;

    .line 619
    .line 620
    .line 621
    move-result-object p0

    .line 622
    invoke-virtual {v3, p0}, Lvmm;->e(Ljava/lang/String;)V

    .line 623
    .line 624
    .line 625
    invoke-virtual {v3}, Lvmm;->a()Landroid/net/Uri;

    .line 626
    .line 627
    .line 628
    move-result-object p0

    .line 629
    if-nez p0, :cond_4

    .line 630
    .line 631
    new-instance p0, Ljava/lang/NullPointerException;

    .line 632
    .line 633
    invoke-direct {p0, v2}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 634
    .line 635
    .line 636
    throw p0

    .line 637
    :pswitch_13
    iget-object v0, p0, Lucp;->b:Labug;

    .line 638
    .line 639
    iget-object p0, p0, Lucp;->a:Labug;

    .line 640
    .line 641
    check-cast p0, Luch;

    .line 642
    .line 643
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 644
    .line 645
    .line 646
    move-result-object p0

    .line 647
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 648
    .line 649
    .line 650
    move-result-object v0

    .line 651
    check-cast v0, Lwrk;

    .line 652
    .line 653
    sget-object v3, Lvmn;->a:Ljava/util/regex/Pattern;

    .line 654
    .line 655
    new-instance v3, Lvmm;

    .line 656
    .line 657
    invoke-direct {v3, p0}, Lvmm;-><init>(Landroid/content/Context;)V

    .line 658
    .line 659
    .line 660
    invoke-virtual {v3, v1}, Lvmm;->d(Ljava/lang/String;)V

    .line 661
    .line 662
    .line 663
    const-string p0, "DestSharedFiles"

    .line 664
    .line 665
    invoke-static {p0, v0}, Lvki;->ag(Ljava/lang/String;Lwrk;)Ljava/lang/String;

    .line 666
    .line 667
    .line 668
    move-result-object p0

    .line 669
    invoke-virtual {v3, p0}, Lvmm;->e(Ljava/lang/String;)V

    .line 670
    .line 671
    .line 672
    invoke-virtual {v3}, Lvmm;->a()Landroid/net/Uri;

    .line 673
    .line 674
    .line 675
    move-result-object p0

    .line 676
    if-nez p0, :cond_4

    .line 677
    .line 678
    new-instance p0, Ljava/lang/NullPointerException;

    .line 679
    .line 680
    invoke-direct {p0, v2}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 681
    .line 682
    .line 683
    throw p0

    .line 684
    :cond_4
    return-object p0

    .line 685
    :cond_5
    new-instance p0, Ljava/lang/NullPointerException;

    .line 686
    .line 687
    invoke-direct {p0, v2}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 688
    .line 689
    .line 690
    throw p0

    .line 691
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
