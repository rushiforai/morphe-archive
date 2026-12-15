.class public final synthetic Llxi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Llxi;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string p1, "expression-history.db"

    .line 7
    .line 8
    iput-object p1, p0, Llxi;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 11
    iput p2, p0, Llxi;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Llxi;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 7

    .line 1
    iget v0, p0, Llxi;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    const/4 v2, 0x1

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    new-instance v0, Lybx;

    .line 9
    .line 10
    iget-object p0, p0, Llxi;->a:Ljava/lang/Object;

    .line 11
    .line 12
    invoke-direct {v0, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    goto/16 :goto_2

    .line 16
    .line 17
    :pswitch_0
    iget-object p0, p0, Llxi;->a:Ljava/lang/Object;

    .line 18
    .line 19
    return-object p0

    .line 20
    :pswitch_1
    iget-object p0, p0, Llxi;->a:Ljava/lang/Object;

    .line 21
    .line 22
    move-object v0, p0

    .line 23
    check-cast v0, Lvou;

    .line 24
    .line 25
    iget-object v1, v0, Lvou;->b:Lycb;

    .line 26
    .line 27
    invoke-interface {v1}, Ljava/util/concurrent/Future;->isDone()Z

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    const-string v4, "Future was expected to be done: %s"

    .line 32
    .line 33
    invoke-static {v3, v4, v1}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    invoke-static {v1}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    check-cast v1, Landroid/net/Uri;

    .line 41
    .line 42
    :try_start_0
    move-object v3, p0

    .line 43
    check-cast v3, Lvou;

    .line 44
    .line 45
    invoke-virtual {v3, v1}, Lvou;->b(Landroid/net/Uri;)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    if-nez v1, :cond_0

    .line 50
    .line 51
    sget-object p0, Lybx;->a:Lycb;

    .line 52
    .line 53
    return-object p0

    .line 54
    :cond_0
    new-instance v3, Lybx;

    .line 55
    .line 56
    invoke-direct {v3, v1}, Lybx;-><init>(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 57
    .line 58
    .line 59
    move-object p0, v3

    .line 60
    return-object p0

    .line 61
    :catch_0
    move-exception v1

    .line 62
    iget-object v3, v0, Lvou;->d:Lwrk;

    .line 63
    .line 64
    invoke-virtual {v3}, Lwrk;->f()Z

    .line 65
    .line 66
    .line 67
    move-result v4

    .line 68
    if-nez v4, :cond_1

    .line 69
    .line 70
    new-instance p0, Lyco;

    .line 71
    .line 72
    invoke-direct {p0, v1}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 73
    .line 74
    .line 75
    return-object p0

    .line 76
    :cond_1
    instance-of v4, v1, Lvmv;

    .line 77
    .line 78
    if-nez v4, :cond_4

    .line 79
    .line 80
    invoke-virtual {v1}, Ljava/io/IOException;->getCause()Ljava/lang/Throwable;

    .line 81
    .line 82
    .line 83
    move-result-object v4

    .line 84
    instance-of v4, v4, Lvmv;

    .line 85
    .line 86
    if-nez v4, :cond_4

    .line 87
    .line 88
    invoke-virtual {v3}, Lwrk;->b()Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v3

    .line 92
    invoke-virtual {v1}, Ljava/io/IOException;->getCause()Ljava/lang/Throwable;

    .line 93
    .line 94
    .line 95
    move-result-object v4

    .line 96
    instance-of v4, v4, Laaya;

    .line 97
    .line 98
    if-nez v4, :cond_2

    .line 99
    .line 100
    new-instance v3, Lyco;

    .line 101
    .line 102
    invoke-direct {v3, v1}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 103
    .line 104
    .line 105
    goto :goto_1

    .line 106
    :cond_2
    check-cast v3, Lzww;

    .line 107
    .line 108
    iget-object v3, v3, Lzww;->a:Ljava/lang/Object;

    .line 109
    .line 110
    if-nez v3, :cond_3

    .line 111
    .line 112
    sget-object v3, Lybx;->a:Lycb;

    .line 113
    .line 114
    goto :goto_0

    .line 115
    :cond_3
    new-instance v4, Lybx;

    .line 116
    .line 117
    invoke-direct {v4, v3}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 118
    .line 119
    .line 120
    move-object v3, v4

    .line 121
    :goto_0
    new-instance v4, Lvos;

    .line 122
    .line 123
    const/4 v5, 0x0

    .line 124
    invoke-direct {v4, p0, v5}, Lvos;-><init>(Ljava/lang/Object;I)V

    .line 125
    .line 126
    .line 127
    sget v5, Lwnx;->a:I

    .line 128
    .line 129
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 130
    .line 131
    .line 132
    move-result-object v5

    .line 133
    new-instance v6, Lyaj;

    .line 134
    .line 135
    invoke-direct {v6, v5, v4, v2}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 136
    .line 137
    .line 138
    iget-object v4, v0, Lvou;->c:Ljava/util/concurrent/Executor;

    .line 139
    .line 140
    sget v5, Lyab;->c:I

    .line 141
    .line 142
    new-instance v5, Lxzz;

    .line 143
    .line 144
    invoke-direct {v5, v3, v6}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 145
    .line 146
    .line 147
    invoke-static {v4, v5}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 148
    .line 149
    .line 150
    move-result-object v4

    .line 151
    invoke-interface {v3, v5, v4}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 152
    .line 153
    .line 154
    new-instance v3, Lvos;

    .line 155
    .line 156
    const/4 v4, 0x4

    .line 157
    invoke-direct {v3, v1, v4}, Lvos;-><init>(Ljava/lang/Object;I)V

    .line 158
    .line 159
    .line 160
    sget-object v1, Lyav;->a:Lyav;

    .line 161
    .line 162
    sget v4, Lxzi;->d:I

    .line 163
    .line 164
    new-instance v4, Lxzg;

    .line 165
    .line 166
    const-class v6, Ljava/io/IOException;

    .line 167
    .line 168
    invoke-direct {v4, v5, v6, v3}, Lxzg;-><init>(Lycb;Ljava/lang/Class;Lyah;)V

    .line 169
    .line 170
    .line 171
    invoke-static {v1, v4}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 172
    .line 173
    .line 174
    move-result-object v1

    .line 175
    invoke-interface {v5, v4, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 176
    .line 177
    .line 178
    move-object v3, v4

    .line 179
    :goto_1
    new-instance v1, Lvos;

    .line 180
    .line 181
    const/4 v4, 0x2

    .line 182
    invoke-direct {v1, p0, v4}, Lvos;-><init>(Ljava/lang/Object;I)V

    .line 183
    .line 184
    .line 185
    sget p0, Lwnx;->a:I

    .line 186
    .line 187
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    new-instance v4, Lyaj;

    .line 192
    .line 193
    invoke-direct {v4, p0, v1, v2}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 194
    .line 195
    .line 196
    iget-object p0, v0, Lvou;->c:Ljava/util/concurrent/Executor;

    .line 197
    .line 198
    sget v0, Lyab;->c:I

    .line 199
    .line 200
    new-instance v0, Lxzz;

    .line 201
    .line 202
    invoke-direct {v0, v3, v4}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 203
    .line 204
    .line 205
    invoke-static {p0, v0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 206
    .line 207
    .line 208
    move-result-object p0

    .line 209
    invoke-interface {v3, v0, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 210
    .line 211
    .line 212
    :goto_2
    move-object p0, v0

    .line 213
    return-object p0

    .line 214
    :cond_4
    new-instance p0, Lyco;

    .line 215
    .line 216
    invoke-direct {p0, v1}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 217
    .line 218
    .line 219
    return-object p0

    .line 220
    :pswitch_2
    new-instance v0, Luby;

    .line 221
    .line 222
    iget-object p0, p0, Llxi;->a:Ljava/lang/Object;

    .line 223
    .line 224
    invoke-direct {v0, p0, v1}, Luby;-><init>(Ljava/lang/Object;I)V

    .line 225
    .line 226
    .line 227
    sget v1, Lwnx;->a:I

    .line 228
    .line 229
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 230
    .line 231
    .line 232
    move-result-object v1

    .line 233
    new-instance v3, Lyaj;

    .line 234
    .line 235
    invoke-direct {v3, v1, v0, v2}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 236
    .line 237
    .line 238
    check-cast p0, Lvou;

    .line 239
    .line 240
    iget-object v0, p0, Lvou;->c:Ljava/util/concurrent/Executor;

    .line 241
    .line 242
    sget v1, Lyab;->c:I

    .line 243
    .line 244
    new-instance v1, Lxzz;

    .line 245
    .line 246
    iget-object p0, p0, Lvou;->b:Lycb;

    .line 247
    .line 248
    invoke-direct {v1, p0, v3}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 249
    .line 250
    .line 251
    invoke-static {v0, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 252
    .line 253
    .line 254
    move-result-object v0

    .line 255
    invoke-interface {p0, v1, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 256
    .line 257
    .line 258
    invoke-static {v1}, Lxku;->aj(Lycb;)Lycb;

    .line 259
    .line 260
    .line 261
    move-result-object p0

    .line 262
    return-object p0

    .line 263
    :pswitch_3
    iget-object p0, p0, Llxi;->a:Ljava/lang/Object;

    .line 264
    .line 265
    check-cast p0, Luzl;

    .line 266
    .line 267
    iget-object p0, p0, Luzl;->a:Labso;

    .line 268
    .line 269
    invoke-interface {p0}, Labso;->get()Ljava/lang/Object;

    .line 270
    .line 271
    .line 272
    move-result-object p0

    .line 273
    check-cast p0, Luzf;

    .line 274
    .line 275
    sget-object p0, Lybx;->a:Lycb;

    .line 276
    .line 277
    return-object p0

    .line 278
    :pswitch_4
    new-instance v0, Lutr;

    .line 279
    .line 280
    iget-object p0, p0, Llxi;->a:Ljava/lang/Object;

    .line 281
    .line 282
    const/4 v1, 0x3

    .line 283
    invoke-direct {v0, p0, v1}, Lutr;-><init>(Ljava/lang/Object;I)V

    .line 284
    .line 285
    .line 286
    check-cast p0, Luxt;

    .line 287
    .line 288
    iget-object p0, p0, Luxt;->b:Landroid/content/Context;

    .line 289
    .line 290
    invoke-static {p0, v0}, Lmpr;->b(Landroid/content/Context;Ljava/lang/Runnable;)Lycb;

    .line 291
    .line 292
    .line 293
    move-result-object p0

    .line 294
    return-object p0

    .line 295
    :pswitch_5
    iget-object p0, p0, Llxi;->a:Ljava/lang/Object;

    .line 296
    .line 297
    check-cast p0, Luxh;

    .line 298
    .line 299
    invoke-virtual {p0}, Luxh;->n()Z

    .line 300
    .line 301
    .line 302
    move-result v0

    .line 303
    if-eqz v0, :cond_5

    .line 304
    .line 305
    iget-object v0, p0, Luxh;->c:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 306
    .line 307
    invoke-virtual {v0, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 308
    .line 309
    .line 310
    move-result v0

    .line 311
    if-nez v0, :cond_5

    .line 312
    .line 313
    iget-object v0, p0, Luxh;->b:Labso;

    .line 314
    .line 315
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 316
    .line 317
    .line 318
    move-result-object v0

    .line 319
    check-cast v0, Luwu;

    .line 320
    .line 321
    iget-object v2, p0, Luxh;->e:Lactd;

    .line 322
    .line 323
    invoke-interface {v2}, Lactd;->get()Ljava/lang/Object;

    .line 324
    .line 325
    .line 326
    move-result-object v2

    .line 327
    check-cast v2, Luwx;

    .line 328
    .line 329
    iget v2, v2, Luwx;->f:F

    .line 330
    .line 331
    invoke-virtual {p0, v1, v0, v2}, Luxh;->p(ILuwu;F)Lycb;

    .line 332
    .line 333
    .line 334
    move-result-object p0

    .line 335
    return-object p0

    .line 336
    :cond_5
    sget-object p0, Lybx;->a:Lycb;

    .line 337
    .line 338
    return-object p0

    .line 339
    :pswitch_6
    sget v0, Lucy;->a:I

    .line 340
    .line 341
    sget-object v0, Lybx;->a:Lycb;

    .line 342
    .line 343
    invoke-static {v0}, Luds;->d(Lycb;)Luds;

    .line 344
    .line 345
    .line 346
    move-result-object v0

    .line 347
    iget-object p0, p0, Llxi;->a:Ljava/lang/Object;

    .line 348
    .line 349
    new-instance v1, Luaq;

    .line 350
    .line 351
    const/16 v2, 0x8

    .line 352
    .line 353
    invoke-direct {v1, p0, v2}, Luaq;-><init>(Ljava/lang/Object;I)V

    .line 354
    .line 355
    .line 356
    move-object v2, p0

    .line 357
    check-cast v2, Lubk;

    .line 358
    .line 359
    iget-object v2, v2, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 360
    .line 361
    invoke-virtual {v0, v1, v2}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 362
    .line 363
    .line 364
    move-result-object v0

    .line 365
    new-instance v1, Luaq;

    .line 366
    .line 367
    const/16 v3, 0x9

    .line 368
    .line 369
    invoke-direct {v1, p0, v3}, Luaq;-><init>(Ljava/lang/Object;I)V

    .line 370
    .line 371
    .line 372
    invoke-virtual {v0, v1, v2}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 373
    .line 374
    .line 375
    move-result-object v0

    .line 376
    new-instance v1, Lsnv;

    .line 377
    .line 378
    const/16 v3, 0xf

    .line 379
    .line 380
    invoke-direct {v1, p0, v3}, Lsnv;-><init>(Ljava/lang/Object;I)V

    .line 381
    .line 382
    .line 383
    invoke-virtual {v0, v1, v2}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 384
    .line 385
    .line 386
    move-result-object p0

    .line 387
    goto :goto_4

    .line 388
    :pswitch_7
    sget v0, Lucy;->a:I

    .line 389
    .line 390
    iget-object p0, p0, Llxi;->a:Ljava/lang/Object;

    .line 391
    .line 392
    move-object v0, p0

    .line 393
    check-cast v0, Lubk;

    .line 394
    .line 395
    invoke-virtual {v0}, Lubk;->e()Lycb;

    .line 396
    .line 397
    .line 398
    move-result-object v1

    .line 399
    invoke-static {v1}, Luds;->d(Lycb;)Luds;

    .line 400
    .line 401
    .line 402
    move-result-object v1

    .line 403
    new-instance v2, Luaq;

    .line 404
    .line 405
    const/16 v3, 0x11

    .line 406
    .line 407
    invoke-direct {v2, p0, v3}, Luaq;-><init>(Ljava/lang/Object;I)V

    .line 408
    .line 409
    .line 410
    iget-object v0, v0, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 411
    .line 412
    invoke-virtual {v1, v2, v0}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 413
    .line 414
    .line 415
    move-result-object v1

    .line 416
    new-instance v2, Luaq;

    .line 417
    .line 418
    const/16 v3, 0x12

    .line 419
    .line 420
    invoke-direct {v2, p0, v3}, Luaq;-><init>(Ljava/lang/Object;I)V

    .line 421
    .line 422
    .line 423
    sget-object v3, Lyav;->a:Lyav;

    .line 424
    .line 425
    invoke-virtual {v1, v2, v3}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 426
    .line 427
    .line 428
    move-result-object v1

    .line 429
    new-instance v2, Lsnv;

    .line 430
    .line 431
    const/16 v3, 0x14

    .line 432
    .line 433
    invoke-direct {v2, p0, v3}, Lsnv;-><init>(Ljava/lang/Object;I)V

    .line 434
    .line 435
    .line 436
    invoke-virtual {v1, v2, v0}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 437
    .line 438
    .line 439
    move-result-object p0

    .line 440
    goto :goto_4

    .line 441
    :pswitch_8
    invoke-static {}, Lpmj;->g()Z

    .line 442
    .line 443
    .line 444
    move-result v0

    .line 445
    if-nez v0, :cond_6

    .line 446
    .line 447
    iget-object p0, p0, Llxi;->a:Ljava/lang/Object;

    .line 448
    .line 449
    check-cast p0, Lsce;

    .line 450
    .line 451
    iget-object p0, p0, Lsce;->a:Lscg;

    .line 452
    .line 453
    iget-object p0, p0, Lscg;->b:Lsci;

    .line 454
    .line 455
    invoke-interface {p0}, Lsci;->f()V

    .line 456
    .line 457
    .line 458
    goto :goto_3

    .line 459
    :cond_6
    sget-object p0, Lscg;->a:Lxhg;

    .line 460
    .line 461
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 462
    .line 463
    .line 464
    move-result-object p0

    .line 465
    check-cast p0, Lxhd;

    .line 466
    .line 467
    const/16 v0, 0x5c

    .line 468
    .line 469
    const-string v1, "DeferredProtoxDbBufferFlushPolicy.java"

    .line 470
    .line 471
    const-string v2, "com/google/android/libraries/inputmethod/trainingcache/storage/DeferredProtoxDbBufferFlushPolicy$1"

    .line 472
    .line 473
    const-string v3, "onFinishInputView"

    .line 474
    .line 475
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 476
    .line 477
    .line 478
    move-result-object p0

    .line 479
    check-cast p0, Lxhd;

    .line 480
    .line 481
    const-string v0, "Try to run scheduled writing task, but input view is started, skip."

    .line 482
    .line 483
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 484
    .line 485
    .line 486
    :goto_3
    sget-object p0, Lybx;->a:Lycb;

    .line 487
    .line 488
    goto :goto_4

    .line 489
    :pswitch_9
    iget-object p0, p0, Llxi;->a:Ljava/lang/Object;

    .line 490
    .line 491
    check-cast p0, Litb;

    .line 492
    .line 493
    invoke-virtual {p0}, Litb;->a()V

    .line 494
    .line 495
    .line 496
    sget-object p0, Lybx;->a:Lycb;

    .line 497
    .line 498
    goto :goto_4

    .line 499
    :pswitch_a
    iget-object p0, p0, Llxi;->a:Ljava/lang/Object;

    .line 500
    .line 501
    invoke-interface {p0}, Llxh;->a()Lycb;

    .line 502
    .line 503
    .line 504
    move-result-object p0

    .line 505
    :goto_4
    return-object p0

    .line 506
    nop

    .line 507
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
