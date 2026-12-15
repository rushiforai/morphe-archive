.class public final synthetic Ltgh;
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
    iput p2, p0, Ltgh;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ltgh;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 13

    .line 1
    iget v0, p0, Ltgh;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x2

    .line 5
    const-string v3, "FileGroupManager"

    .line 6
    .line 7
    const/4 v4, 0x3

    .line 8
    const/4 v5, 0x1

    .line 9
    const/4 v6, 0x0

    .line 10
    packed-switch v0, :pswitch_data_0

    .line 11
    .line 12
    .line 13
    check-cast p1, Luat;

    .line 14
    .line 15
    sget-object v0, Lybx;->a:Lycb;

    .line 16
    .line 17
    new-instance v1, Lqfv;

    .line 18
    .line 19
    const/16 v2, 0xa

    .line 20
    .line 21
    invoke-direct {v1, p1, v2}, Lqfv;-><init>(Ljava/lang/Object;I)V

    .line 22
    .line 23
    .line 24
    iget-object p0, p0, Ltgh;->a:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast p0, Lubv;

    .line 27
    .line 28
    invoke-virtual {p0, v0, v1}, Lubv;->y(Lycb;Lwqz;)Lycb;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    return-object p0

    .line 33
    :pswitch_0
    check-cast p1, Ljava/util/List;

    .line 34
    .line 35
    new-instance v0, Ljava/util/ArrayList;

    .line 36
    .line 37
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 38
    .line 39
    .line 40
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    :goto_0
    iget-object v2, p0, Ltgh;->a:Ljava/lang/Object;

    .line 45
    .line 46
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 47
    .line 48
    .line 49
    move-result v3

    .line 50
    if-eqz v3, :cond_1

    .line 51
    .line 52
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v3

    .line 56
    check-cast v3, Ltxx;

    .line 57
    .line 58
    iget-object v5, v3, Ltxx;->d:Ljava/lang/String;

    .line 59
    .line 60
    move-object v6, v2

    .line 61
    check-cast v6, Lubv;

    .line 62
    .line 63
    invoke-virtual {v6, v5}, Lubv;->B(Ljava/lang/String;)Z

    .line 64
    .line 65
    .line 66
    move-result v5

    .line 67
    if-nez v5, :cond_0

    .line 68
    .line 69
    iget-object v5, v6, Lubv;->j:Ljava/lang/Object;

    .line 70
    .line 71
    invoke-interface {v5, v3}, Luau;->g(Ltxx;)Lycb;

    .line 72
    .line 73
    .line 74
    move-result-object v5

    .line 75
    new-instance v7, Ltcc;

    .line 76
    .line 77
    const/16 v8, 0x11

    .line 78
    .line 79
    invoke-direct {v7, v2, v3, v8, v1}, Ltcc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 80
    .line 81
    .line 82
    invoke-virtual {v6, v5, v7}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 83
    .line 84
    .line 85
    move-result-object v2

    .line 86
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 87
    .line 88
    .line 89
    :cond_0
    goto :goto_0

    .line 90
    :cond_1
    invoke-static {v0}, Lvki;->J(Ljava/lang/Iterable;)Lucg;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    new-instance p1, Lrhf;

    .line 95
    .line 96
    invoke-direct {p1, v4}, Lrhf;-><init>(I)V

    .line 97
    .line 98
    .line 99
    check-cast v2, Lubv;

    .line 100
    .line 101
    iget-object v0, v2, Lubv;->e:Ljava/lang/Object;

    .line 102
    .line 103
    invoke-virtual {p0, p1, v0}, Lucg;->x(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 104
    .line 105
    .line 106
    move-result-object p0

    .line 107
    return-object p0

    .line 108
    :pswitch_1
    check-cast p1, Ljava/lang/Boolean;

    .line 109
    .line 110
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 111
    .line 112
    .line 113
    move-result p1

    .line 114
    if-nez p1, :cond_2

    .line 115
    .line 116
    iget-object p0, p0, Ltgh;->a:Ljava/lang/Object;

    .line 117
    .line 118
    check-cast p0, Ltxx;

    .line 119
    .line 120
    iget-object p1, p0, Ltxx;->c:Ljava/lang/String;

    .line 121
    .line 122
    iget-object v0, p0, Ltxx;->e:Ljava/lang/String;

    .line 123
    .line 124
    new-array v1, v4, [Ljava/lang/Object;

    .line 125
    .line 126
    aput-object v3, v1, v6

    .line 127
    .line 128
    aput-object p1, v1, v5

    .line 129
    .line 130
    aput-object v0, v1, v2

    .line 131
    .line 132
    const-string p1, "%s: Failed to remove pending version for group: \'%s\'; account: \'%s\'"

    .line 133
    .line 134
    invoke-static {p1, v1}, Lucy;->d(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 135
    .line 136
    .line 137
    new-instance p1, Ljava/io/IOException;

    .line 138
    .line 139
    iget-object p0, p0, Ltxx;->c:Ljava/lang/String;

    .line 140
    .line 141
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    const-string v0, "Failed to remove pending group: "

    .line 146
    .line 147
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 148
    .line 149
    .line 150
    move-result-object p0

    .line 151
    invoke-direct {p1, p0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 155
    .line 156
    .line 157
    move-result-object p0

    .line 158
    return-object p0

    .line 159
    :cond_2
    invoke-static {}, Ltxe;->a()Ltxc;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    sget-object p1, Ltxd;->C:Ltxd;

    .line 164
    .line 165
    iput-object p1, p0, Ltxc;->a:Ltxd;

    .line 166
    .line 167
    invoke-virtual {p1}, Ltxd;->name()Ljava/lang/String;

    .line 168
    .line 169
    .line 170
    move-result-object p1

    .line 171
    iput-object p1, p0, Ltxc;->b:Ljava/lang/String;

    .line 172
    .line 173
    invoke-virtual {p0}, Ltxc;->a()Ltxe;

    .line 174
    .line 175
    .line 176
    move-result-object p0

    .line 177
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 178
    .line 179
    .line 180
    move-result-object p0

    .line 181
    return-object p0

    .line 182
    :pswitch_2
    check-cast p1, Ljava/lang/Void;

    .line 183
    .line 184
    iget-object p0, p0, Ltgh;->a:Ljava/lang/Object;

    .line 185
    .line 186
    check-cast p0, Ljava/lang/Throwable;

    .line 187
    .line 188
    throw p0

    .line 189
    :pswitch_3
    check-cast p1, Ljava/lang/Void;

    .line 190
    .line 191
    iget-object p0, p0, Ltgh;->a:Ljava/lang/Object;

    .line 192
    .line 193
    invoke-interface {p0}, Ljava/util/concurrent/Future;->isDone()Z

    .line 194
    .line 195
    .line 196
    move-result p1

    .line 197
    const-string v0, "Future was expected to be done: %s"

    .line 198
    .line 199
    invoke-static {p1, v0, p0}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 200
    .line 201
    .line 202
    invoke-static {p0}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 203
    .line 204
    .line 205
    move-result-object p0

    .line 206
    check-cast p0, Ltxq;

    .line 207
    .line 208
    if-eqz p0, :cond_4

    .line 209
    .line 210
    invoke-static {p0}, Lubv;->H(Ltxq;)V

    .line 211
    .line 212
    .line 213
    iget-object p1, p0, Ltxq;->c:Ltxo;

    .line 214
    .line 215
    if-nez p1, :cond_3

    .line 216
    .line 217
    sget-object p1, Ltxo;->a:Ltxo;

    .line 218
    .line 219
    :cond_3
    iget p1, p1, Ltxo;->g:I

    .line 220
    .line 221
    new-array p1, v5, [Ljava/lang/Object;

    .line 222
    .line 223
    aput-object p0, p1, v6

    .line 224
    .line 225
    invoke-static {p1, v5}, Lxku;->y([Ljava/lang/Object;I)V

    .line 226
    .line 227
    .line 228
    invoke-static {p1, v5}, Lwyx;->i([Ljava/lang/Object;I)Lwyx;

    .line 229
    .line 230
    .line 231
    sget-object p0, Lybx;->a:Lycb;

    .line 232
    .line 233
    return-object p0

    .line 234
    :cond_4
    sget-object p0, Lybx;->a:Lycb;

    .line 235
    .line 236
    return-object p0

    .line 237
    :pswitch_4
    check-cast p1, Ltxq;

    .line 238
    .line 239
    if-nez p1, :cond_5

    .line 240
    .line 241
    sget-object p0, Lxyo;->b:Lxyo;

    .line 242
    .line 243
    new-instance p1, Lwrt;

    .line 244
    .line 245
    invoke-direct {p1, p0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 246
    .line 247
    .line 248
    goto :goto_1

    .line 249
    :cond_5
    iget-object p0, p0, Ltgh;->a:Ljava/lang/Object;

    .line 250
    .line 251
    check-cast p0, Ltxq;

    .line 252
    .line 253
    invoke-static {p0, p1}, Lubv;->k(Ltxq;Ltxq;)Lwrk;

    .line 254
    .line 255
    .line 256
    move-result-object p1

    .line 257
    :goto_1
    new-instance p0, Lybx;

    .line 258
    .line 259
    invoke-direct {p0, p1}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 260
    .line 261
    .line 262
    return-object p0

    .line 263
    :pswitch_5
    check-cast p1, Ltxe;

    .line 264
    .line 265
    iget-object p0, p0, Ltgh;->a:Ljava/lang/Object;

    .line 266
    .line 267
    check-cast p0, Ltxq;

    .line 268
    .line 269
    iget-object v0, p0, Ltxq;->d:Ljava/lang/String;

    .line 270
    .line 271
    new-array v1, v2, [Ljava/lang/Object;

    .line 272
    .line 273
    aput-object v3, v1, v6

    .line 274
    .line 275
    aput-object v0, v1, v5

    .line 276
    .line 277
    const-string v0, "%s: Unable to correct isolated structure, returning null instead of group %s"

    .line 278
    .line 279
    invoke-static {p1, v0, v1}, Lucy;->h(Ljava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 280
    .line 281
    .line 282
    invoke-static {p0}, Lubv;->H(Ltxq;)V

    .line 283
    .line 284
    .line 285
    sget-object p0, Lybx;->a:Lycb;

    .line 286
    .line 287
    return-object p0

    .line 288
    :pswitch_6
    check-cast p1, Ljava/util/List;

    .line 289
    .line 290
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 291
    .line 292
    .line 293
    move-result-object p1

    .line 294
    :goto_2
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 295
    .line 296
    .line 297
    move-result v0

    .line 298
    if-eqz v0, :cond_6

    .line 299
    .line 300
    iget-object v0, p0, Ltgh;->a:Ljava/lang/Object;

    .line 301
    .line 302
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 303
    .line 304
    .line 305
    move-result-object v1

    .line 306
    check-cast v1, Ltxq;

    .line 307
    .line 308
    iget-object v3, v1, Ltxq;->d:Ljava/lang/String;

    .line 309
    .line 310
    invoke-virtual {v1}, Laaxe;->toString()Ljava/lang/String;

    .line 311
    .line 312
    .line 313
    move-result-object v1

    .line 314
    new-array v4, v2, [Ljava/lang/Object;

    .line 315
    .line 316
    aput-object v3, v4, v6

    .line 317
    .line 318
    aput-object v1, v4, v5

    .line 319
    .line 320
    check-cast v0, Ljava/io/PrintWriter;

    .line 321
    .line 322
    const-string v1, "GroupName: %s\nDataFileGroup:\n%s\n"

    .line 323
    .line 324
    invoke-virtual {v0, v1, v4}, Ljava/io/PrintWriter;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 325
    .line 326
    .line 327
    goto :goto_2

    .line 328
    :cond_6
    sget-object p0, Lybx;->a:Lycb;

    .line 329
    .line 330
    return-object p0

    .line 331
    :pswitch_7
    check-cast p1, Lubw;

    .line 332
    .line 333
    iget-object p0, p0, Ltgh;->a:Ljava/lang/Object;

    .line 334
    .line 335
    check-cast p0, Ltxq;

    .line 336
    .line 337
    const-string p1, "%s: Encountered SharedFileMissingException for group: %s"

    .line 338
    .line 339
    iget-object p0, p0, Ltxq;->d:Ljava/lang/String;

    .line 340
    .line 341
    invoke-static {p1, v3, p0}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 342
    .line 343
    .line 344
    sget-object p0, Ltxw;->a:Ltxw;

    .line 345
    .line 346
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 347
    .line 348
    .line 349
    move-result-object p0

    .line 350
    return-object p0

    .line 351
    :pswitch_8
    check-cast p1, Ljava/lang/Void;

    .line 352
    .line 353
    iget-object p0, p0, Ltgh;->a:Ljava/lang/Object;

    .line 354
    .line 355
    move-object p1, p0

    .line 356
    check-cast p1, Lucv;

    .line 357
    .line 358
    iget-object v0, p1, Lucv;->c:Ljava/lang/Object;

    .line 359
    .line 360
    invoke-interface {v0}, Luau;->c()Lycb;

    .line 361
    .line 362
    .line 363
    move-result-object v0

    .line 364
    new-instance v1, Ltgh;

    .line 365
    .line 366
    const/4 v2, 0x6

    .line 367
    invoke-direct {v1, p0, v2}, Ltgh;-><init>(Ljava/lang/Object;I)V

    .line 368
    .line 369
    .line 370
    iget-object p1, p1, Lucv;->h:Ljava/lang/Object;

    .line 371
    .line 372
    invoke-static {v0, v1, p1}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 373
    .line 374
    .line 375
    move-result-object v0

    .line 376
    new-instance v1, Ltgh;

    .line 377
    .line 378
    const/16 v2, 0x9

    .line 379
    .line 380
    invoke-direct {v1, p0, v2}, Ltgh;-><init>(Ljava/lang/Object;I)V

    .line 381
    .line 382
    .line 383
    invoke-static {v0, v1, p1}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 384
    .line 385
    .line 386
    move-result-object p0

    .line 387
    return-object p0

    .line 388
    :pswitch_9
    check-cast p1, Ljava/util/List;

    .line 389
    .line 390
    new-instance v0, Ljava/util/ArrayList;

    .line 391
    .line 392
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 393
    .line 394
    .line 395
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 396
    .line 397
    .line 398
    move-result-object p1

    .line 399
    :goto_3
    iget-object v1, p0, Ltgh;->a:Ljava/lang/Object;

    .line 400
    .line 401
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 402
    .line 403
    .line 404
    move-result v2

    .line 405
    if-eqz v2, :cond_a

    .line 406
    .line 407
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 408
    .line 409
    .line 410
    move-result-object v2

    .line 411
    check-cast v2, Ltxq;

    .line 412
    .line 413
    sget-object v3, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 414
    .line 415
    iget-object v4, v2, Ltxq;->c:Ltxo;

    .line 416
    .line 417
    if-nez v4, :cond_7

    .line 418
    .line 419
    sget-object v4, Ltxo;->a:Ltxo;

    .line 420
    .line 421
    :cond_7
    iget-wide v4, v4, Ltxo;->c:J

    .line 422
    .line 423
    invoke-virtual {v3, v4, v5}, Ljava/util/concurrent/TimeUnit;->toMillis(J)J

    .line 424
    .line 425
    .line 426
    move-result-wide v3

    .line 427
    invoke-static {v2}, Lvki;->W(Ltxq;)J

    .line 428
    .line 429
    .line 430
    move-result-wide v5

    .line 431
    invoke-static {v3, v4, v5, v6}, Ljava/lang/Math;->min(JJ)J

    .line 432
    .line 433
    .line 434
    move-result-wide v3

    .line 435
    move-object v5, v1

    .line 436
    check-cast v5, Lucv;

    .line 437
    .line 438
    iget-object v6, v5, Lucv;->e:Ljava/lang/Object;

    .line 439
    .line 440
    check-cast v6, Lucg;

    .line 441
    .line 442
    invoke-static {v3, v4, v6}, Lvki;->aj(JLucg;)Z

    .line 443
    .line 444
    .line 445
    move-result v3

    .line 446
    if-eqz v3, :cond_8

    .line 447
    .line 448
    iget-object v3, v2, Ltxq;->d:Ljava/lang/String;

    .line 449
    .line 450
    iget v3, v2, Ltxq;->f:I

    .line 451
    .line 452
    iget-wide v3, v2, Ltxq;->s:J

    .line 453
    .line 454
    iget-object v3, v2, Ltxq;->t:Ljava/lang/String;

    .line 455
    .line 456
    invoke-static {v2}, Lvki;->ab(Ltxq;)Z

    .line 457
    .line 458
    .line 459
    move-result v3

    .line 460
    if-eqz v3, :cond_9

    .line 461
    .line 462
    :try_start_0
    move-object v3, v1

    .line 463
    check-cast v3, Lucv;

    .line 464
    .line 465
    iget-object v3, v3, Lucv;->g:Ljava/lang/Object;

    .line 466
    .line 467
    move-object v4, v1

    .line 468
    check-cast v4, Lucv;

    .line 469
    .line 470
    iget-object v4, v4, Lucv;->f:Ljava/lang/Object;

    .line 471
    .line 472
    move-object v6, v1

    .line 473
    check-cast v6, Lucv;

    .line 474
    .line 475
    iget-object v6, v6, Lucv;->a:Ljava/lang/Object;

    .line 476
    .line 477
    check-cast v1, Lucv;

    .line 478
    .line 479
    iget-object v1, v1, Lucv;->i:Ljava/lang/Object;

    .line 480
    .line 481
    invoke-interface {v1}, Ltxg;->x()V

    .line 482
    .line 483
    .line 484
    check-cast v6, Lysr;

    .line 485
    .line 486
    check-cast v4, Lwrk;

    .line 487
    .line 488
    check-cast v3, Landroid/content/Context;

    .line 489
    .line 490
    invoke-static {v3, v4, v2, v6}, Lvki;->au(Landroid/content/Context;Lwrk;Ltxq;Lysr;)V
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 491
    .line 492
    .line 493
    goto :goto_4

    .line 494
    :catch_0
    move-exception v0

    .line 495
    move-object p0, v0

    .line 496
    iget-object p1, v5, Lucv;->i:Ljava/lang/Object;

    .line 497
    .line 498
    invoke-interface {p1}, Ltxg;->x()V

    .line 499
    .line 500
    .line 501
    throw p0

    .line 502
    :cond_8
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 503
    .line 504
    .line 505
    :cond_9
    :goto_4
    goto :goto_3

    .line 506
    :cond_a
    move-object p0, v1

    .line 507
    check-cast p0, Lucv;

    .line 508
    .line 509
    iget-object p1, p0, Lucv;->c:Ljava/lang/Object;

    .line 510
    .line 511
    invoke-interface {p1}, Luau;->k()Lycb;

    .line 512
    .line 513
    .line 514
    move-result-object p1

    .line 515
    new-instance v2, Ltcc;

    .line 516
    .line 517
    const/16 v3, 0xe

    .line 518
    .line 519
    invoke-direct {v2, v1, v0, v3}, Ltcc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 520
    .line 521
    .line 522
    iget-object p0, p0, Lucv;->h:Ljava/lang/Object;

    .line 523
    .line 524
    invoke-static {p1, v2, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 525
    .line 526
    .line 527
    move-result-object p0

    .line 528
    return-object p0

    .line 529
    :pswitch_a
    iget-object p0, p0, Ltgh;->a:Ljava/lang/Object;

    .line 530
    .line 531
    move-object v0, p0

    .line 532
    check-cast v0, Lucv;

    .line 533
    .line 534
    iget-object v1, v0, Lucv;->d:Ljava/lang/Object;

    .line 535
    .line 536
    check-cast p1, Ljava/util/Set;

    .line 537
    .line 538
    invoke-interface {v1}, Lubx;->c()Lycb;

    .line 539
    .line 540
    .line 541
    move-result-object v1

    .line 542
    new-instance v2, Ltcc;

    .line 543
    .line 544
    const/16 v3, 0xd

    .line 545
    .line 546
    invoke-direct {v2, p0, p1, v3}, Ltcc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 547
    .line 548
    .line 549
    iget-object p0, v0, Lucv;->h:Ljava/lang/Object;

    .line 550
    .line 551
    invoke-static {v1, v2, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 552
    .line 553
    .line 554
    move-result-object p0

    .line 555
    return-object p0

    .line 556
    :pswitch_b
    check-cast p1, Ljava/lang/Void;

    .line 557
    .line 558
    iget-object p0, p0, Ltgh;->a:Ljava/lang/Object;

    .line 559
    .line 560
    move-object p1, p0

    .line 561
    check-cast p1, Lucv;

    .line 562
    .line 563
    iget-object v0, p1, Lucv;->c:Ljava/lang/Object;

    .line 564
    .line 565
    invoke-interface {v0}, Luau;->c()Lycb;

    .line 566
    .line 567
    .line 568
    move-result-object v0

    .line 569
    new-instance v1, Ltgh;

    .line 570
    .line 571
    const/4 v2, 0x7

    .line 572
    invoke-direct {v1, p0, v2}, Ltgh;-><init>(Ljava/lang/Object;I)V

    .line 573
    .line 574
    .line 575
    iget-object p1, p1, Lucv;->h:Ljava/lang/Object;

    .line 576
    .line 577
    invoke-static {v0, v1, p1}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 578
    .line 579
    .line 580
    move-result-object v0

    .line 581
    new-instance v1, Ltgh;

    .line 582
    .line 583
    const/16 v2, 0xb

    .line 584
    .line 585
    invoke-direct {v1, p0, v2}, Ltgh;-><init>(Ljava/lang/Object;I)V

    .line 586
    .line 587
    .line 588
    invoke-static {v0, v1, p1}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 589
    .line 590
    .line 591
    move-result-object p0

    .line 592
    return-object p0

    .line 593
    :pswitch_c
    check-cast p1, Ljava/util/List;

    .line 594
    .line 595
    new-instance v0, Ljava/util/ArrayList;

    .line 596
    .line 597
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 598
    .line 599
    .line 600
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 601
    .line 602
    .line 603
    move-result-object p1

    .line 604
    :goto_5
    iget-object v1, p0, Ltgh;->a:Ljava/lang/Object;

    .line 605
    .line 606
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 607
    .line 608
    .line 609
    move-result v2

    .line 610
    if-eqz v2, :cond_c

    .line 611
    .line 612
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 613
    .line 614
    .line 615
    move-result-object v2

    .line 616
    check-cast v2, Luce;

    .line 617
    .line 618
    iget-object v3, v2, Luce;->a:Ltxx;

    .line 619
    .line 620
    iget-object v2, v2, Luce;->b:Ltxq;

    .line 621
    .line 622
    invoke-static {v2}, Lvki;->W(Ltxq;)J

    .line 623
    .line 624
    .line 625
    move-result-wide v5

    .line 626
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 627
    .line 628
    .line 629
    move-result-object v7

    .line 630
    sget v8, Lucy;->a:I

    .line 631
    .line 632
    invoke-virtual {v7}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 633
    .line 634
    .line 635
    move-object v7, v1

    .line 636
    check-cast v7, Lucv;

    .line 637
    .line 638
    iget-object v8, v7, Lucv;->e:Ljava/lang/Object;

    .line 639
    .line 640
    check-cast v8, Lucg;

    .line 641
    .line 642
    invoke-static {v5, v6, v8}, Lvki;->aj(JLucg;)Z

    .line 643
    .line 644
    .line 645
    move-result v5

    .line 646
    if-eqz v5, :cond_b

    .line 647
    .line 648
    invoke-interface {v0, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 649
    .line 650
    .line 651
    invoke-static {v2}, Lvki;->ab(Ltxq;)Z

    .line 652
    .line 653
    .line 654
    move-result v3

    .line 655
    if-eqz v3, :cond_b

    .line 656
    .line 657
    :try_start_1
    move-object v3, v1

    .line 658
    check-cast v3, Lucv;

    .line 659
    .line 660
    iget-object v3, v3, Lucv;->g:Ljava/lang/Object;

    .line 661
    .line 662
    move-object v5, v1

    .line 663
    check-cast v5, Lucv;

    .line 664
    .line 665
    iget-object v5, v5, Lucv;->f:Ljava/lang/Object;

    .line 666
    .line 667
    move-object v6, v1

    .line 668
    check-cast v6, Lucv;

    .line 669
    .line 670
    iget-object v6, v6, Lucv;->a:Ljava/lang/Object;

    .line 671
    .line 672
    check-cast v1, Lucv;

    .line 673
    .line 674
    iget-object v1, v1, Lucv;->i:Ljava/lang/Object;

    .line 675
    .line 676
    invoke-interface {v1}, Ltxg;->x()V

    .line 677
    .line 678
    .line 679
    check-cast v6, Lysr;

    .line 680
    .line 681
    check-cast v5, Lwrk;

    .line 682
    .line 683
    check-cast v3, Landroid/content/Context;

    .line 684
    .line 685
    invoke-static {v3, v5, v2, v6}, Lvki;->au(Landroid/content/Context;Lwrk;Ltxq;Lysr;)V
    :try_end_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_1

    .line 686
    .line 687
    .line 688
    goto :goto_6

    .line 689
    :catch_1
    move-exception v0

    .line 690
    move-object p0, v0

    .line 691
    iget-object p1, v7, Lucv;->i:Ljava/lang/Object;

    .line 692
    .line 693
    invoke-interface {p1}, Ltxg;->x()V

    .line 694
    .line 695
    .line 696
    throw p0

    .line 697
    :cond_b
    :goto_6
    goto :goto_5

    .line 698
    :cond_c
    check-cast v1, Lucv;

    .line 699
    .line 700
    iget-object p0, v1, Lucv;->c:Ljava/lang/Object;

    .line 701
    .line 702
    invoke-interface {p0, v0}, Luau;->j(Ljava/util/List;)Lycb;

    .line 703
    .line 704
    .line 705
    move-result-object p0

    .line 706
    new-instance p1, Ltyp;

    .line 707
    .line 708
    invoke-direct {p1, v4}, Ltyp;-><init>(I)V

    .line 709
    .line 710
    .line 711
    iget-object v0, v1, Lucv;->h:Ljava/lang/Object;

    .line 712
    .line 713
    invoke-static {p0, p1, v0}, Lwcs;->H(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 714
    .line 715
    .line 716
    move-result-object p0

    .line 717
    return-object p0

    .line 718
    :pswitch_d
    check-cast p1, Ljava/util/List;

    .line 719
    .line 720
    new-instance v0, Ljava/util/HashSet;

    .line 721
    .line 722
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 723
    .line 724
    .line 725
    new-instance v1, Ljava/util/ArrayList;

    .line 726
    .line 727
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 728
    .line 729
    .line 730
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 731
    .line 732
    .line 733
    move-result-object p1

    .line 734
    :goto_7
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 735
    .line 736
    .line 737
    move-result v2

    .line 738
    if-eqz v2, :cond_d

    .line 739
    .line 740
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 741
    .line 742
    .line 743
    move-result-object v2

    .line 744
    check-cast v2, Luce;

    .line 745
    .line 746
    iget-object v2, v2, Luce;->b:Ltxq;

    .line 747
    .line 748
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 749
    .line 750
    .line 751
    goto :goto_7

    .line 752
    :cond_d
    iget-object p0, p0, Ltgh;->a:Ljava/lang/Object;

    .line 753
    .line 754
    move-object p1, p0

    .line 755
    check-cast p1, Lucv;

    .line 756
    .line 757
    iget-object v2, p1, Lucv;->c:Ljava/lang/Object;

    .line 758
    .line 759
    invoke-interface {v2}, Luau;->e()Lycb;

    .line 760
    .line 761
    .line 762
    move-result-object v2

    .line 763
    new-instance v3, Luac;

    .line 764
    .line 765
    invoke-direct {v3, p0, v1, v0, v6}, Luac;-><init>(Ljava/lang/Object;Ljava/util/List;Ljava/lang/Object;I)V

    .line 766
    .line 767
    .line 768
    iget-object p0, p1, Lucv;->h:Ljava/lang/Object;

    .line 769
    .line 770
    invoke-static {v2, v3, p0}, Lwcs;->H(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 771
    .line 772
    .line 773
    move-result-object p0

    .line 774
    return-object p0

    .line 775
    :pswitch_e
    check-cast p1, Ljava/lang/Exception;

    .line 776
    .line 777
    invoke-virtual {p1}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    .line 778
    .line 779
    .line 780
    sget v0, Lucy;->a:I

    .line 781
    .line 782
    instance-of v0, p1, Ltxe;

    .line 783
    .line 784
    if-eqz v0, :cond_e

    .line 785
    .line 786
    check-cast p1, Ltxe;

    .line 787
    .line 788
    goto :goto_8

    .line 789
    :cond_e
    iget-object p0, p0, Ltgh;->a:Ljava/lang/Object;

    .line 790
    .line 791
    check-cast p0, Ltzn;

    .line 792
    .line 793
    iget-object p0, p0, Ltzn;->c:Lya;

    .line 794
    .line 795
    invoke-virtual {p0, p1, v6}, Lya;->p(Ljava/lang/Throwable;I)Ltxd;

    .line 796
    .line 797
    .line 798
    move-result-object p0

    .line 799
    invoke-static {}, Ltxe;->a()Ltxc;

    .line 800
    .line 801
    .line 802
    move-result-object v0

    .line 803
    const-string v1, "failure in download!"

    .line 804
    .line 805
    iput-object v1, v0, Ltxc;->b:Ljava/lang/String;

    .line 806
    .line 807
    iput-object p0, v0, Ltxc;->a:Ltxd;

    .line 808
    .line 809
    iput-object p1, v0, Ltxc;->c:Ljava/lang/Throwable;

    .line 810
    .line 811
    invoke-virtual {v0}, Ltxc;->a()Ltxe;

    .line 812
    .line 813
    .line 814
    move-result-object p1

    .line 815
    :goto_8
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 816
    .line 817
    .line 818
    move-result-object p0

    .line 819
    return-object p0

    .line 820
    :pswitch_f
    check-cast p1, Ljava/lang/Throwable;

    .line 821
    .line 822
    iget-object p0, p0, Ltgh;->a:Ljava/lang/Object;

    .line 823
    .line 824
    check-cast p0, Ltsx;

    .line 825
    .line 826
    invoke-virtual {p0, v6, p1}, Ltsx;->g(ZLjava/lang/Throwable;)V

    .line 827
    .line 828
    .line 829
    invoke-static {p1}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 830
    .line 831
    .line 832
    move-result-object p0

    .line 833
    return-object p0

    .line 834
    :pswitch_10
    move-object v2, p1

    .line 835
    check-cast v2, Landroid/net/Uri;

    .line 836
    .line 837
    sget-object p1, Lety;->a:Lety;

    .line 838
    .line 839
    const-class p1, Lety;

    .line 840
    .line 841
    invoke-static {p1}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 842
    .line 843
    .line 844
    move-result-object p1

    .line 845
    new-instance v3, Lvnx;

    .line 846
    .line 847
    invoke-direct {v3, p1}, Lvnx;-><init>(Laayo;)V

    .line 848
    .line 849
    .line 850
    iget-object p0, p0, Ltgh;->a:Ljava/lang/Object;

    .line 851
    .line 852
    new-instance v0, Lftq;

    .line 853
    .line 854
    check-cast p0, Ltkp;

    .line 855
    .line 856
    iget-object v1, p0, Ltkp;->d:Lylb;

    .line 857
    .line 858
    const/16 v4, 0xf

    .line 859
    .line 860
    const/4 v5, 0x0

    .line 861
    invoke-direct/range {v0 .. v5}, Lftq;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 862
    .line 863
    .line 864
    iget-object p0, v1, Lylb;->a:Ljava/lang/Object;

    .line 865
    .line 866
    invoke-interface {p0, v0}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 867
    .line 868
    .line 869
    move-result-object p0

    .line 870
    return-object p0

    .line 871
    :pswitch_11
    move-object v9, p1

    .line 872
    check-cast v9, Ljava/util/Locale;

    .line 873
    .line 874
    const-string p1, "locale"

    .line 875
    .line 876
    invoke-static {v9, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 877
    .line 878
    .line 879
    iget-object p0, p0, Ltgh;->a:Ljava/lang/Object;

    .line 880
    .line 881
    new-instance v7, Lrkp;

    .line 882
    .line 883
    move-object p1, p0

    .line 884
    check-cast p1, Ltkp;

    .line 885
    .line 886
    iget-object v8, p1, Ltkp;->c:Lspq;

    .line 887
    .line 888
    const/16 v11, 0xc

    .line 889
    .line 890
    const/4 v12, 0x0

    .line 891
    const/4 v10, 0x0

    .line 892
    invoke-direct/range {v7 .. v12}, Lrkp;-><init>(Lspq;Ljava/util/Locale;Lacvx;I[S)V

    .line 893
    .line 894
    .line 895
    iget-object v0, v8, Lspq;->d:Ladci;

    .line 896
    .line 897
    invoke-static {v0, v6, v7, v4}, Lacyz;->t(Ladci;ILacxw;I)Lycb;

    .line 898
    .line 899
    .line 900
    move-result-object v0

    .line 901
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 902
    .line 903
    .line 904
    move-result-object v0

    .line 905
    new-instance v1, Ltgh;

    .line 906
    .line 907
    invoke-direct {v1, p0, v4}, Ltgh;-><init>(Ljava/lang/Object;I)V

    .line 908
    .line 909
    .line 910
    sget-object p0, Lyav;->a:Lyav;

    .line 911
    .line 912
    invoke-virtual {v0, v1, p0}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 913
    .line 914
    .line 915
    move-result-object p0

    .line 916
    new-instance v0, Ltko;

    .line 917
    .line 918
    invoke-direct {v0, v9}, Ltko;-><init>(Ljava/util/Locale;)V

    .line 919
    .line 920
    .line 921
    iget-object p1, p1, Ltkp;->b:Ljava/util/concurrent/Executor;

    .line 922
    .line 923
    invoke-virtual {p0, v0, p1}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 924
    .line 925
    .line 926
    move-result-object p0

    .line 927
    new-instance v0, Lmta;

    .line 928
    .line 929
    const/16 v1, 0x13

    .line 930
    .line 931
    invoke-direct {v0, v1}, Lmta;-><init>(I)V

    .line 932
    .line 933
    .line 934
    invoke-static {v0}, Ltjs;->a(Ljava/util/function/Consumer;)Lybn;

    .line 935
    .line 936
    .line 937
    move-result-object v0

    .line 938
    invoke-static {p0, v0, p1}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 939
    .line 940
    .line 941
    return-object p0

    .line 942
    :pswitch_12
    check-cast p1, Ltgi;

    .line 943
    .line 944
    iget-object p1, p1, Ltgi;->a:Ltfz;

    .line 945
    .line 946
    iget-object p0, p0, Ltgh;->a:Ljava/lang/Object;

    .line 947
    .line 948
    check-cast p0, Lkyb;

    .line 949
    .line 950
    iget-object v0, p0, Lkyb;->c:Laavs;

    .line 951
    .line 952
    if-nez v0, :cond_f

    .line 953
    .line 954
    sget-object v0, Laavs;->a:Laavs;

    .line 955
    .line 956
    :cond_f
    invoke-static {v0}, Ltjk;->a(Laavs;)Lkxr;

    .line 957
    .line 958
    .line 959
    move-result-object v0

    .line 960
    iget-boolean v2, p1, Ltfz;->r:Z

    .line 961
    .line 962
    if-eqz v2, :cond_10

    .line 963
    .line 964
    sget-object p0, Lybx;->a:Lycb;

    .line 965
    .line 966
    return-object p0

    .line 967
    :cond_10
    iget-object v2, p1, Ltfz;->m:Ljava/util/concurrent/atomic/AtomicReference;

    .line 968
    .line 969
    sget-object v3, Ltfy;->e:Ltfy;

    .line 970
    .line 971
    invoke-virtual {v2, v3}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 972
    .line 973
    .line 974
    iget-object v2, p1, Ltfz;->j:Lsta;

    .line 975
    .line 976
    iget-object p0, p0, Lkyb;->c:Laavs;

    .line 977
    .line 978
    if-nez p0, :cond_11

    .line 979
    .line 980
    sget-object p0, Laavs;->a:Laavs;

    .line 981
    .line 982
    :cond_11
    invoke-virtual {p1}, Ltfz;->c()Lssy;

    .line 983
    .line 984
    .line 985
    move-result-object v3

    .line 986
    invoke-interface {v2, p0, v3}, Lsta;->a(Laavs;Lssy;)Lycb;

    .line 987
    .line 988
    .line 989
    move-result-object p0

    .line 990
    invoke-static {p0}, Lybv;->v(Lycb;)Lybv;

    .line 991
    .line 992
    .line 993
    move-result-object p0

    .line 994
    new-instance v2, Ltcc;

    .line 995
    .line 996
    invoke-direct {v2, p1, v0, v4, v1}, Ltcc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 997
    .line 998
    .line 999
    iget-object v0, p1, Ltfz;->i:Lycf;

    .line 1000
    .line 1001
    invoke-virtual {p0, v2, v0}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 1002
    .line 1003
    .line 1004
    move-result-object p0

    .line 1005
    new-instance v1, Lszs;

    .line 1006
    .line 1007
    const/16 v2, 0xc

    .line 1008
    .line 1009
    invoke-direct {v1, p1, v2}, Lszs;-><init>(Ljava/lang/Object;I)V

    .line 1010
    .line 1011
    .line 1012
    invoke-virtual {p0, v1, v0}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 1013
    .line 1014
    .line 1015
    move-result-object p0

    .line 1016
    goto :goto_a

    .line 1017
    :pswitch_13
    check-cast p1, Ljava/lang/Void;

    .line 1018
    .line 1019
    iget-object p0, p0, Ltgh;->a:Ljava/lang/Object;

    .line 1020
    .line 1021
    check-cast p0, Lsqb;

    .line 1022
    .line 1023
    iget-object p1, p0, Lsqb;->e:Lspx;

    .line 1024
    .line 1025
    iget-boolean v0, p0, Lsqb;->d:Z

    .line 1026
    .line 1027
    const-string v1, "onEventProcessed"

    .line 1028
    .line 1029
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/BasicAsrEventProcessorSupplier"

    .line 1030
    .line 1031
    const-string v3, "BasicAsrEventProcessorSupplier.kt"

    .line 1032
    .line 1033
    if-nez v0, :cond_12

    .line 1034
    .line 1035
    sget-object p0, Lsqb;->b:Lxhg;

    .line 1036
    .line 1037
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 1038
    .line 1039
    .line 1040
    move-result-object p0

    .line 1041
    const/16 v0, 0x20

    .line 1042
    .line 1043
    invoke-interface {p0, v2, v1, v0, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1044
    .line 1045
    .line 1046
    move-result-object p0

    .line 1047
    check-cast p0, Lxhd;

    .line 1048
    .line 1049
    const-string v0, "Transcription event process request when not supplied %s [SD]"

    .line 1050
    .line 1051
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1052
    .line 1053
    .line 1054
    goto :goto_9

    .line 1055
    :cond_12
    iget-boolean v0, p0, Lsqb;->c:Z

    .line 1056
    .line 1057
    if-eqz v0, :cond_13

    .line 1058
    .line 1059
    sget-object p0, Lsqb;->b:Lxhg;

    .line 1060
    .line 1061
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 1062
    .line 1063
    .line 1064
    move-result-object p0

    .line 1065
    const/16 v0, 0x24

    .line 1066
    .line 1067
    invoke-interface {p0, v2, v1, v0, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1068
    .line 1069
    .line 1070
    move-result-object p0

    .line 1071
    check-cast p0, Lxhd;

    .line 1072
    .line 1073
    const-string v0, "Transcription event already processed %s [SD]"

    .line 1074
    .line 1075
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1076
    .line 1077
    .line 1078
    goto :goto_9

    .line 1079
    :cond_13
    iput-boolean v5, p0, Lsqb;->c:Z

    .line 1080
    .line 1081
    if-eqz p1, :cond_14

    .line 1082
    .line 1083
    iget-object p0, p1, Lspx;->f:Lsqv;

    .line 1084
    .line 1085
    iput-boolean v6, p0, Lsqv;->d:Z

    .line 1086
    .line 1087
    iget-object v0, p0, Lsqv;->c:Ljava/lang/String;

    .line 1088
    .line 1089
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1090
    .line 1091
    .line 1092
    move-result-object v0

    .line 1093
    iget-object p1, p1, Lspx;->d:Ljava/lang/String;

    .line 1094
    .line 1095
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1096
    .line 1097
    .line 1098
    move-result-object p1

    .line 1099
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1100
    .line 1101
    .line 1102
    move-result-object p1

    .line 1103
    iput-object p1, p0, Lsqv;->c:Ljava/lang/String;

    .line 1104
    .line 1105
    :cond_14
    :goto_9
    sget-object p0, Lybx;->a:Lycb;

    .line 1106
    .line 1107
    :goto_a
    return-object p0

    .line 1108
    nop

    .line 1109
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
