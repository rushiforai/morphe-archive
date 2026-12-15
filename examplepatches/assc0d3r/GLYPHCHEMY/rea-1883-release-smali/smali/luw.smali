.class public final synthetic Lluw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lluw;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 13

    .line 1
    iget p0, p0, Lluw;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    const/4 v1, 0x0

    .line 5
    packed-switch p0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    sget-object p0, Lorm;->a:Lxhg;

    .line 9
    .line 10
    return-object v1

    .line 11
    :pswitch_0
    check-cast p1, Lodd;

    .line 12
    .line 13
    sget p0, Lcom/google/android/libraries/inputmethod/dynamiclanguagesetter/DynamicLanguageSetterModule$CleanupDynamicLanguagesPeriodicWorker;->e:I

    .line 14
    .line 15
    new-instance v1, Lcvw;

    .line 16
    .line 17
    invoke-direct {v1}, Lcvw;-><init>()V

    .line 18
    .line 19
    .line 20
    return-object v1

    .line 21
    :pswitch_1
    check-cast p1, Lodd;

    .line 22
    .line 23
    sget-object p0, Locn;->a:Lxhg;

    .line 24
    .line 25
    sget-object p0, Lodd;->a:Lodd;

    .line 26
    .line 27
    invoke-virtual {p0, p1}, Laaxe;->o(Laaxe;)Laawz;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    iget-object p1, p1, Lodd;->b:Laayf;

    .line 32
    .line 33
    invoke-static {p1}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    if-eqz v1, :cond_1

    .line 50
    .line 51
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    check-cast v1, Ljava/util/Map$Entry;

    .line 56
    .line 57
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v2

    .line 61
    check-cast v2, Ljava/lang/String;

    .line 62
    .line 63
    const-string v3, "\\."

    .line 64
    .line 65
    invoke-virtual {v2, v3}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object v2

    .line 69
    array-length v2, v2

    .line 70
    if-gt v2, v0, :cond_0

    .line 71
    .line 72
    sget-object v2, Locn;->a:Lxhg;

    .line 73
    .line 74
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    check-cast v2, Lxhd;

    .line 79
    .line 80
    const-string v3, "com/google/android/libraries/inputmethod/dynamiclanguagesetter/DynamicLanguageDataStore"

    .line 81
    .line 82
    const-string v4, "cleanUpDynamicLanguagesForNormalPackage"

    .line 83
    .line 84
    const/16 v5, 0x92

    .line 85
    .line 86
    const-string v6, "DynamicLanguageDataStore.java"

    .line 87
    .line 88
    invoke-interface {v2, v3, v4, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 89
    .line 90
    .line 91
    move-result-object v2

    .line 92
    check-cast v2, Lxhd;

    .line 93
    .line 94
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v3

    .line 98
    const-string v4, "Remove dynamic language for: %s"

    .line 99
    .line 100
    invoke-interface {v2, v4, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 101
    .line 102
    .line 103
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object v1

    .line 107
    check-cast v1, Ljava/lang/String;

    .line 108
    .line 109
    invoke-virtual {p0, v1}, Laawz;->au(Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    :cond_0
    goto :goto_0

    .line 113
    :cond_1
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    move-object v1, p0

    .line 118
    check-cast v1, Lodd;

    .line 119
    .line 120
    return-object v1

    .line 121
    :pswitch_2
    check-cast p1, Ljava/lang/Void;

    .line 122
    .line 123
    sget-object p0, Lnzo;->a:Lxhg;

    .line 124
    .line 125
    new-instance v1, Ljava/util/ArrayList;

    .line 126
    .line 127
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 128
    .line 129
    .line 130
    return-object v1

    .line 131
    :pswitch_3
    check-cast p1, Ljava/lang/Void;

    .line 132
    .line 133
    sget-object p0, Lnzo;->a:Lxhg;

    .line 134
    .line 135
    new-instance v1, Lrig;

    .line 136
    .line 137
    new-instance p0, Ljava/util/ArrayList;

    .line 138
    .line 139
    invoke-direct {p0}, Ljava/util/ArrayList;-><init>()V

    .line 140
    .line 141
    .line 142
    new-instance p1, Ljava/util/ArrayList;

    .line 143
    .line 144
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 145
    .line 146
    .line 147
    invoke-direct {v1, p0, p1}, Lrig;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 148
    .line 149
    .line 150
    return-object v1

    .line 151
    :pswitch_4
    check-cast p1, Ljava/lang/Void;

    .line 152
    .line 153
    sget-object p0, Lnzo;->a:Lxhg;

    .line 154
    .line 155
    new-instance v1, Ljava/util/HashMap;

    .line 156
    .line 157
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 158
    .line 159
    .line 160
    return-object v1

    .line 161
    :pswitch_5
    check-cast p1, Ljava/lang/Void;

    .line 162
    .line 163
    sget-object p0, Lnzo;->a:Lxhg;

    .line 164
    .line 165
    new-instance v1, Ljava/util/ArrayList;

    .line 166
    .line 167
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 168
    .line 169
    .line 170
    return-object v1

    .line 171
    :pswitch_6
    check-cast p1, Ljava/lang/Void;

    .line 172
    .line 173
    sget-object p0, Lnzo;->a:Lxhg;

    .line 174
    .line 175
    new-instance v1, Ljava/util/ArrayList;

    .line 176
    .line 177
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 178
    .line 179
    .line 180
    return-object v1

    .line 181
    :pswitch_7
    check-cast p1, Lqnl;

    .line 182
    .line 183
    sget-object p0, Lntj;->b:Lj$/time/Duration;

    .line 184
    .line 185
    iget-object p0, p1, Lqnl;->a:Lqnk;

    .line 186
    .line 187
    invoke-interface {p0}, Lqnk;->a()Lqnx;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    iget p0, p0, Lqnx;->b:I

    .line 192
    .line 193
    const/16 v0, 0x194

    .line 194
    .line 195
    if-ne p0, v0, :cond_2

    .line 196
    .line 197
    sget-object v1, Lxed;->a:Lwyx;

    .line 198
    .line 199
    return-object v1

    .line 200
    :cond_2
    throw p1

    .line 201
    :pswitch_8
    check-cast p1, Lrph;

    .line 202
    .line 203
    sget-object p0, Lntj;->b:Lj$/time/Duration;

    .line 204
    .line 205
    invoke-virtual {p1}, Lrph;->r()Lwyx;

    .line 206
    .line 207
    .line 208
    move-result-object v1

    .line 209
    invoke-virtual {v1}, Lwyx;->size()I

    .line 210
    .line 211
    .line 212
    return-object v1

    .line 213
    :pswitch_9
    check-cast p1, Lmzu;

    .line 214
    .line 215
    iget-object v1, p1, Lmzu;->a:Lmvd;

    .line 216
    .line 217
    return-object v1

    .line 218
    :pswitch_a
    check-cast p1, Lmvd;

    .line 219
    .line 220
    iget-object v1, p1, Lmvd;->b:Ljava/lang/String;

    .line 221
    .line 222
    return-object v1

    .line 223
    :pswitch_b
    check-cast p1, Ljava/io/IOException;

    .line 224
    .line 225
    return-object v1

    .line 226
    :pswitch_c
    check-cast p1, Ljava/io/IOException;

    .line 227
    .line 228
    return-object v1

    .line 229
    :pswitch_d
    check-cast p1, Luer;

    .line 230
    .line 231
    new-instance v1, Llyk;

    .line 232
    .line 233
    invoke-virtual {p1}, Luer;->a()Landroid/content/Context;

    .line 234
    .line 235
    .line 236
    move-result-object p0

    .line 237
    invoke-direct {v1, p0}, Llyk;-><init>(Landroid/content/Context;)V

    .line 238
    .line 239
    .line 240
    return-object v1

    .line 241
    :pswitch_e
    check-cast p1, Luer;

    .line 242
    .line 243
    new-instance v1, Llux;

    .line 244
    .line 245
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 246
    .line 247
    .line 248
    return-object v1

    .line 249
    :pswitch_f
    check-cast p1, Luer;

    .line 250
    .line 251
    const-class p0, Llty;

    .line 252
    .line 253
    invoke-virtual {p1, p0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    move-result-object p0

    .line 257
    check-cast p0, Llty;

    .line 258
    .line 259
    invoke-interface {p0}, Llty;->ab()Z

    .line 260
    .line 261
    .line 262
    move-result p0

    .line 263
    if-eqz p0, :cond_4

    .line 264
    .line 265
    sget-object p0, Lltw;->a:Ljava/lang/Object;

    .line 266
    .line 267
    monitor-enter p0

    .line 268
    :try_start_0
    monitor-exit p0

    .line 269
    return-object v1

    .line 270
    :goto_1
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 271
    throw p1

    .line 272
    :catchall_0
    move-exception v0

    .line 273
    move-object p1, v0

    .line 274
    goto :goto_1

    .line 275
    :pswitch_10
    check-cast p1, Luer;

    .line 276
    .line 277
    new-instance p0, Llut;

    .line 278
    .line 279
    invoke-virtual {p1}, Luer;->a()Landroid/content/Context;

    .line 280
    .line 281
    .line 282
    move-result-object p1

    .line 283
    invoke-direct {p0, p1, v1}, Llut;-><init>(Ljava/lang/Object;[B)V

    .line 284
    .line 285
    .line 286
    move-object v1, p0

    .line 287
    return-object v1

    .line 288
    :pswitch_11
    check-cast p1, Luer;

    .line 289
    .line 290
    sget-object p0, Lltw;->a:Ljava/lang/Object;

    .line 291
    .line 292
    monitor-enter p0

    .line 293
    :try_start_1
    sget-object v0, Lltw;->c:Lfpl;

    .line 294
    .line 295
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 296
    new-instance v1, Lluk;

    .line 297
    .line 298
    invoke-virtual {p1}, Luer;->a()Landroid/content/Context;

    .line 299
    .line 300
    .line 301
    move-result-object p0

    .line 302
    const-class v2, Llug;

    .line 303
    .line 304
    invoke-virtual {p1, v2}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 305
    .line 306
    .line 307
    move-result-object p1

    .line 308
    check-cast p1, Llug;

    .line 309
    .line 310
    invoke-direct {v1, p0, p1, v0}, Lluk;-><init>(Landroid/content/Context;Llug;Lfpl;)V

    .line 311
    .line 312
    .line 313
    return-object v1

    .line 314
    :goto_2
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 315
    throw p1

    .line 316
    :catchall_1
    move-exception v0

    .line 317
    move-object p1, v0

    .line 318
    goto :goto_2

    .line 319
    :pswitch_12
    check-cast p1, Luer;

    .line 320
    .line 321
    invoke-static {}, Lvom;->a()Lvol;

    .line 322
    .line 323
    .line 324
    move-result-object p0

    .line 325
    invoke-virtual {p1}, Luer;->a()Landroid/content/Context;

    .line 326
    .line 327
    .line 328
    move-result-object v0

    .line 329
    sget-object v1, Lvmn;->a:Ljava/util/regex/Pattern;

    .line 330
    .line 331
    new-instance v1, Lvmm;

    .line 332
    .line 333
    invoke-direct {v1, v0}, Lvmm;-><init>(Landroid/content/Context;)V

    .line 334
    .line 335
    .line 336
    const-string v0, "files"

    .line 337
    .line 338
    invoke-virtual {v1, v0}, Lvmm;->c(Ljava/lang/String;)V

    .line 339
    .line 340
    .line 341
    const-string v0, "brella"

    .line 342
    .line 343
    invoke-virtual {v1, v0}, Lvmm;->d(Ljava/lang/String;)V

    .line 344
    .line 345
    .line 346
    const-string v0, "training_task_store.pb"

    .line 347
    .line 348
    invoke-virtual {v1, v0}, Lvmm;->e(Ljava/lang/String;)V

    .line 349
    .line 350
    .line 351
    invoke-virtual {v1}, Lvmm;->a()Landroid/net/Uri;

    .line 352
    .line 353
    .line 354
    move-result-object v0

    .line 355
    invoke-virtual {p0, v0}, Lvol;->e(Landroid/net/Uri;)V

    .line 356
    .line 357
    .line 358
    sget-object v0, Lufn;->a:Lufn;

    .line 359
    .line 360
    invoke-virtual {p0, v0}, Lvol;->d(Laayi;)V

    .line 361
    .line 362
    .line 363
    const-class v1, Llty;

    .line 364
    .line 365
    invoke-virtual {p1, v1}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 366
    .line 367
    .line 368
    move-result-object v2

    .line 369
    check-cast v2, Llty;

    .line 370
    .line 371
    invoke-interface {v2}, Llty;->ao()Z

    .line 372
    .line 373
    .line 374
    move-result v2

    .line 375
    if-eqz v2, :cond_3

    .line 376
    .line 377
    new-instance v2, Lzww;

    .line 378
    .line 379
    invoke-direct {v2, v0}, Lzww;-><init>(Ljava/lang/Object;)V

    .line 380
    .line 381
    .line 382
    invoke-virtual {p0, v2}, Lvol;->g(Lzww;)V

    .line 383
    .line 384
    .line 385
    :cond_3
    new-instance v2, Lmaw;

    .line 386
    .line 387
    invoke-virtual {p1}, Luer;->a()Landroid/content/Context;

    .line 388
    .line 389
    .line 390
    move-result-object v3

    .line 391
    invoke-virtual {p1, v1}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 392
    .line 393
    .line 394
    move-result-object v0

    .line 395
    move-object v4, v0

    .line 396
    check-cast v4, Llty;

    .line 397
    .line 398
    const-class v0, Llug;

    .line 399
    .line 400
    invoke-virtual {p1, v0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 401
    .line 402
    .line 403
    move-result-object v5

    .line 404
    check-cast v5, Llug;

    .line 405
    .line 406
    const-class v6, Lvon;

    .line 407
    .line 408
    invoke-virtual {p1, v6}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 409
    .line 410
    .line 411
    move-result-object v6

    .line 412
    check-cast v6, Lvon;

    .line 413
    .line 414
    invoke-virtual {p0}, Lvol;->a()Lvom;

    .line 415
    .line 416
    .line 417
    move-result-object p0

    .line 418
    invoke-virtual {v6, p0}, Lvon;->a(Lvom;)Lvow;

    .line 419
    .line 420
    .line 421
    move-result-object v6

    .line 422
    const-class p0, Luev;

    .line 423
    .line 424
    invoke-virtual {p1, p0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 425
    .line 426
    .line 427
    move-result-object v7

    .line 428
    check-cast v7, Luev;

    .line 429
    .line 430
    new-instance v8, Lmax;

    .line 431
    .line 432
    invoke-virtual {p1}, Luer;->a()Landroid/content/Context;

    .line 433
    .line 434
    .line 435
    move-result-object v9

    .line 436
    const-string v10, "jobscheduler"

    .line 437
    .line 438
    invoke-virtual {v9, v10}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 439
    .line 440
    .line 441
    move-result-object v9

    .line 442
    check-cast v9, Landroid/app/job/JobScheduler;

    .line 443
    .line 444
    new-instance v10, Lmay;

    .line 445
    .line 446
    invoke-virtual {p1}, Luer;->a()Landroid/content/Context;

    .line 447
    .line 448
    .line 449
    move-result-object v11

    .line 450
    invoke-virtual {p1, v1}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 451
    .line 452
    .line 453
    move-result-object v1

    .line 454
    check-cast v1, Llty;

    .line 455
    .line 456
    invoke-virtual {p1, v0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 457
    .line 458
    .line 459
    move-result-object v12

    .line 460
    check-cast v12, Llug;

    .line 461
    .line 462
    invoke-virtual {p1, p0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 463
    .line 464
    .line 465
    move-result-object p0

    .line 466
    check-cast p0, Luev;

    .line 467
    .line 468
    invoke-direct {v10, v11, v1, v12, p0}, Lmay;-><init>(Landroid/content/Context;Llty;Llug;Luev;)V

    .line 469
    .line 470
    .line 471
    invoke-virtual {p1, v0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 472
    .line 473
    .line 474
    move-result-object p0

    .line 475
    check-cast p0, Llug;

    .line 476
    .line 477
    invoke-direct {v8, v9, v10, p0}, Lmax;-><init>(Landroid/app/job/JobScheduler;Lmay;Llug;)V

    .line 478
    .line 479
    .line 480
    invoke-direct/range {v2 .. v8}, Lmaw;-><init>(Landroid/content/Context;Llty;Llug;Lvow;Luev;Lmax;)V

    .line 481
    .line 482
    .line 483
    move-object v1, v2

    .line 484
    goto :goto_3

    .line 485
    :pswitch_13
    check-cast p1, Luer;

    .line 486
    .line 487
    sget-object p0, Lvoy;->a:Lvoy;

    .line 488
    .line 489
    new-instance v2, Ljava/util/HashMap;

    .line 490
    .line 491
    invoke-direct {v2}, Ljava/util/HashMap;-><init>()V

    .line 492
    .line 493
    .line 494
    sget-object v3, Lvot;->a:Lvox;

    .line 495
    .line 496
    invoke-static {v3, v2}, Lvki;->q(Lvox;Ljava/util/HashMap;)V

    .line 497
    .line 498
    .line 499
    sget-object v3, Lluy;->a:Ljava/util/concurrent/Executor;

    .line 500
    .line 501
    new-instance v4, Lysr;

    .line 502
    .line 503
    invoke-virtual {p1}, Luer;->a()Landroid/content/Context;

    .line 504
    .line 505
    .line 506
    move-result-object p1

    .line 507
    new-instance v5, Lzww;

    .line 508
    .line 509
    invoke-direct {v5, p1, v1}, Lzww;-><init>(Landroid/content/Context;[B)V

    .line 510
    .line 511
    .line 512
    new-instance p1, Lvml;

    .line 513
    .line 514
    invoke-direct {p1, v5}, Lvml;-><init>(Lzww;)V

    .line 515
    .line 516
    .line 517
    new-array v1, v0, [Ljava/lang/Object;

    .line 518
    .line 519
    const/4 v5, 0x0

    .line 520
    aput-object p1, v1, v5

    .line 521
    .line 522
    invoke-static {v1, v0}, Lxku;->y([Ljava/lang/Object;I)V

    .line 523
    .line 524
    .line 525
    invoke-static {v1, v0}, Lwyx;->i([Ljava/lang/Object;I)Lwyx;

    .line 526
    .line 527
    .line 528
    move-result-object p1

    .line 529
    invoke-direct {v4, p1}, Lysr;-><init>(Ljava/util/List;)V

    .line 530
    .line 531
    .line 532
    new-instance v1, Lvon;

    .line 533
    .line 534
    invoke-direct {v1, v3, v4, p0, v2}, Lvon;-><init>(Ljava/util/concurrent/Executor;Lysr;Lvoy;Ljava/util/Map;)V

    .line 535
    .line 536
    .line 537
    :cond_4
    :goto_3
    return-object v1

    .line 538
    nop

    .line 539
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
