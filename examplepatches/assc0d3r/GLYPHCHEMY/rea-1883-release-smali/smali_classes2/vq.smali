.class public final synthetic Lvq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lvq;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lvq;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lvq;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lvq;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvq;->b:Ljava/lang/Object;

    iput-object p2, p0, Lvq;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lryf;Labf;I)V
    .locals 0

    .line 12
    iput p3, p0, Lvq;->$cid:I

    iput-object p1, p0, Lvq;->b:Ljava/lang/Object;

    iput-object p2, p0, Lvq;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 7

    .line 1
    iget v0, p0, Lvq;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Lvq;->b:Ljava/lang/Object;

    .line 8
    .line 9
    iget-object p0, p0, Lvq;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Lapa;

    .line 12
    .line 13
    iget-object p0, p0, Lapa;->d:Ljava/util/List;

    .line 14
    .line 15
    invoke-interface {p0, v0}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    return-void

    .line 19
    :pswitch_0
    iget-object v0, p0, Lvq;->b:Ljava/lang/Object;

    .line 20
    .line 21
    iget-object p0, p0, Lvq;->a:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p0, Laov;

    .line 24
    .line 25
    check-cast v0, Laou;

    .line 26
    .line 27
    invoke-virtual {p0, v0}, Laov;->a(Laou;)V

    .line 28
    .line 29
    .line 30
    return-void

    .line 31
    :pswitch_1
    iget-object v0, p0, Lvq;->b:Ljava/lang/Object;

    .line 32
    .line 33
    iget-object p0, p0, Lvq;->a:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast p0, Laov;

    .line 36
    .line 37
    check-cast v0, Laou;

    .line 38
    .line 39
    invoke-virtual {p0, v0}, Laov;->b(Laou;)V

    .line 40
    .line 41
    .line 42
    return-void

    .line 43
    :pswitch_2
    new-instance v0, Ljava/lang/StringBuilder;

    .line 44
    .line 45
    const-string v2, "onFinalResult(ImageProxy): request ID = "

    .line 46
    .line 47
    invoke-direct {v0, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    iget-object v2, p0, Lvq;->a:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast v2, Laow;

    .line 53
    .line 54
    iget v3, v2, Laow;->a:I

    .line 55
    .line 56
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 57
    .line 58
    .line 59
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    const-string v3, "ProcessingRequest"

    .line 64
    .line 65
    invoke-static {v3, v0}, Lamq;->c(Ljava/lang/String;Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    invoke-static {}, Laus;->h()V

    .line 69
    .line 70
    .line 71
    iget-object v0, v2, Laow;->l:Laox;

    .line 72
    .line 73
    iget-boolean v2, v0, Laox;->e:Z

    .line 74
    .line 75
    if-eqz v2, :cond_0

    .line 76
    .line 77
    iget-object p0, p0, Lvq;->b:Ljava/lang/Object;

    .line 78
    .line 79
    invoke-interface {p0}, Lamm;->close()V

    .line 80
    .line 81
    .line 82
    return-void

    .line 83
    :cond_0
    invoke-virtual {v0}, Laox;->c()V

    .line 84
    .line 85
    .line 86
    invoke-virtual {v0}, Laox;->d()V

    .line 87
    .line 88
    .line 89
    throw v1

    .line 90
    :pswitch_3
    new-instance v0, Ljava/lang/StringBuilder;

    .line 91
    .line 92
    const-string v1, "onProcessFailure: request ID = "

    .line 93
    .line 94
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    iget-object v1, p0, Lvq;->a:Ljava/lang/Object;

    .line 98
    .line 99
    check-cast v1, Laow;

    .line 100
    .line 101
    iget v2, v1, Laow;->a:I

    .line 102
    .line 103
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 104
    .line 105
    .line 106
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    iget-object p0, p0, Lvq;->b:Ljava/lang/Object;

    .line 111
    .line 112
    check-cast p0, Ljava/lang/Throwable;

    .line 113
    .line 114
    const-string v2, "ProcessingRequest"

    .line 115
    .line 116
    invoke-static {v2, v0, p0}, Lamq;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 117
    .line 118
    .line 119
    invoke-static {}, Laus;->h()V

    .line 120
    .line 121
    .line 122
    iget-object p0, v1, Laow;->l:Laox;

    .line 123
    .line 124
    iget-boolean v0, p0, Laox;->e:Z

    .line 125
    .line 126
    if-nez v0, :cond_8

    .line 127
    .line 128
    invoke-virtual {p0}, Laox;->c()V

    .line 129
    .line 130
    .line 131
    invoke-virtual {p0}, Laox;->d()V

    .line 132
    .line 133
    .line 134
    invoke-static {}, Laox;->f()V

    .line 135
    .line 136
    .line 137
    return-void

    .line 138
    :pswitch_4
    iget-object v0, p0, Lvq;->b:Ljava/lang/Object;

    .line 139
    .line 140
    new-instance v1, Lvq;

    .line 141
    .line 142
    iget-object p0, p0, Lvq;->a:Ljava/lang/Object;

    .line 143
    .line 144
    const/16 v2, 0x13

    .line 145
    .line 146
    invoke-direct {v1, p0, v0, v2}, Lvq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 147
    .line 148
    .line 149
    const-string p0, "CX:processInputPacket"

    .line 150
    .line 151
    invoke-static {p0}, Lcii;->v(Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    :try_start_0
    invoke-interface {v1}, Ljava/lang/Runnable;->run()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 155
    .line 156
    .line 157
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 158
    .line 159
    .line 160
    return-void

    .line 161
    :catchall_0
    move-exception p0

    .line 162
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 163
    .line 164
    .line 165
    throw p0

    .line 166
    :pswitch_5
    sget v0, Lanq;->k:I

    .line 167
    .line 168
    iget-object v0, p0, Lvq;->b:Ljava/lang/Object;

    .line 169
    .line 170
    new-instance v1, Lann;

    .line 171
    .line 172
    const/4 v2, 0x4

    .line 173
    check-cast v0, Landroid/view/Surface;

    .line 174
    .line 175
    invoke-direct {v1, v2, v0}, Lann;-><init>(ILandroid/view/Surface;)V

    .line 176
    .line 177
    .line 178
    iget-object p0, p0, Lvq;->a:Ljava/lang/Object;

    .line 179
    .line 180
    invoke-interface {p0, v1}, Lbmr;->accept(Ljava/lang/Object;)V

    .line 181
    .line 182
    .line 183
    return-void

    .line 184
    :pswitch_6
    sget v0, Lanq;->k:I

    .line 185
    .line 186
    iget-object v0, p0, Lvq;->b:Ljava/lang/Object;

    .line 187
    .line 188
    new-instance v1, Lann;

    .line 189
    .line 190
    const/4 v2, 0x3

    .line 191
    check-cast v0, Landroid/view/Surface;

    .line 192
    .line 193
    invoke-direct {v1, v2, v0}, Lann;-><init>(ILandroid/view/Surface;)V

    .line 194
    .line 195
    .line 196
    iget-object p0, p0, Lvq;->a:Ljava/lang/Object;

    .line 197
    .line 198
    invoke-interface {p0, v1}, Lbmr;->accept(Ljava/lang/Object;)V

    .line 199
    .line 200
    .line 201
    return-void

    .line 202
    :pswitch_7
    sget v0, Lanq;->k:I

    .line 203
    .line 204
    iget-object v0, p0, Lvq;->b:Ljava/lang/Object;

    .line 205
    .line 206
    new-instance v1, Lann;

    .line 207
    .line 208
    const/4 v2, 0x2

    .line 209
    check-cast v0, Landroid/view/Surface;

    .line 210
    .line 211
    invoke-direct {v1, v2, v0}, Lann;-><init>(ILandroid/view/Surface;)V

    .line 212
    .line 213
    .line 214
    iget-object p0, p0, Lvq;->a:Ljava/lang/Object;

    .line 215
    .line 216
    invoke-interface {p0, v1}, Lbmr;->accept(Ljava/lang/Object;)V

    .line 217
    .line 218
    .line 219
    return-void

    .line 220
    :pswitch_8
    sget v0, Lanq;->k:I

    .line 221
    .line 222
    iget-object v0, p0, Lvq;->b:Ljava/lang/Object;

    .line 223
    .line 224
    iget-object p0, p0, Lvq;->a:Ljava/lang/Object;

    .line 225
    .line 226
    check-cast v0, Lano;

    .line 227
    .line 228
    invoke-interface {p0, v0}, Lanp;->a(Lano;)V

    .line 229
    .line 230
    .line 231
    return-void

    .line 232
    :pswitch_9
    sget v0, Lanq;->k:I

    .line 233
    .line 234
    iget-object v0, p0, Lvq;->b:Ljava/lang/Object;

    .line 235
    .line 236
    iget-object p0, p0, Lvq;->a:Ljava/lang/Object;

    .line 237
    .line 238
    check-cast v0, Lano;

    .line 239
    .line 240
    invoke-interface {p0, v0}, Lanp;->a(Lano;)V

    .line 241
    .line 242
    .line 243
    return-void

    .line 244
    :pswitch_a
    sget v0, Lamx;->d:I

    .line 245
    .line 246
    iget-object v0, p0, Lvq;->a:Ljava/lang/Object;

    .line 247
    .line 248
    iget-object p0, p0, Lvq;->b:Ljava/lang/Object;

    .line 249
    .line 250
    check-cast v0, Lanq;

    .line 251
    .line 252
    invoke-interface {p0, v0}, Lamw;->a(Lanq;)V

    .line 253
    .line 254
    .line 255
    return-void

    .line 256
    :pswitch_b
    iget-object v0, p0, Lvq;->a:Ljava/lang/Object;

    .line 257
    .line 258
    iget-object p0, p0, Lvq;->b:Ljava/lang/Object;

    .line 259
    .line 260
    invoke-interface {v0, p0}, Larr;->h(Lars;)V

    .line 261
    .line 262
    .line 263
    return-void

    .line 264
    :pswitch_c
    sget v0, Lalq;->f:I

    .line 265
    .line 266
    iget-object v0, p0, Lvq;->b:Ljava/lang/Object;

    .line 267
    .line 268
    check-cast v0, Lane;

    .line 269
    .line 270
    invoke-virtual {v0}, Lane;->k()V

    .line 271
    .line 272
    .line 273
    iget-object p0, p0, Lvq;->a:Ljava/lang/Object;

    .line 274
    .line 275
    if-eqz p0, :cond_8

    .line 276
    .line 277
    check-cast p0, Lane;

    .line 278
    .line 279
    invoke-virtual {p0}, Lane;->k()V

    .line 280
    .line 281
    .line 282
    return-void

    .line 283
    :pswitch_d
    iget-object v0, p0, Lvq;->b:Ljava/lang/Object;

    .line 284
    .line 285
    check-cast v0, Lala;

    .line 286
    .line 287
    iget-object v2, v0, Lala;->r:Lpe;

    .line 288
    .line 289
    iget-object v3, v2, Lpe;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 290
    .line 291
    const/4 v4, 0x1

    .line 292
    invoke-virtual {v3, v4}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 293
    .line 294
    .line 295
    move-result v3

    .line 296
    if-nez v3, :cond_3

    .line 297
    .line 298
    iget-object v3, v2, Lpe;->f:Lpd;

    .line 299
    .line 300
    iget-object v5, v3, Lpd;->a:Ljava/lang/Object;

    .line 301
    .line 302
    monitor-enter v5

    .line 303
    :try_start_1
    iput-object v1, v3, Lpd;->b:Laqo;

    .line 304
    .line 305
    iget-object v3, v3, Lpd;->c:Ljava/util/List;

    .line 306
    .line 307
    invoke-interface {v3}, Ljava/util/List;->clear()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    .line 308
    .line 309
    .line 310
    monitor-exit v5

    .line 311
    iget-object v3, v2, Lpe;->h:Lapd;

    .line 312
    .line 313
    invoke-virtual {v3}, Lapd;->d()V

    .line 314
    .line 315
    .line 316
    iget-object v3, v2, Lpe;->i:Lagb;

    .line 317
    .line 318
    invoke-virtual {v3, v1}, Lagb;->c(Ljava/lang/String;)V

    .line 319
    .line 320
    .line 321
    iget-object v5, v2, Lpe;->a:Lacth;

    .line 322
    .line 323
    invoke-interface {v5}, Lacth;->b()Z

    .line 324
    .line 325
    .line 326
    move-result v6

    .line 327
    if-nez v6, :cond_1

    .line 328
    .line 329
    invoke-virtual {v3}, Lagb;->b()V

    .line 330
    .line 331
    .line 332
    goto :goto_0

    .line 333
    :cond_1
    invoke-interface {v5}, Lacth;->a()Ljava/lang/Object;

    .line 334
    .line 335
    .line 336
    move-result-object v3

    .line 337
    check-cast v3, Lzq;

    .line 338
    .line 339
    iget-boolean v5, v2, Lpe;->d:Z

    .line 340
    .line 341
    if-eqz v5, :cond_2

    .line 342
    .line 343
    new-instance v5, Lqm;

    .line 344
    .line 345
    invoke-direct {v5, v3, v2, v4, v1}, Lqm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 346
    .line 347
    .line 348
    new-instance v2, Lacvr;

    .line 349
    .line 350
    invoke-direct {v2, v5}, Lacvr;-><init>(Lacxh;)V

    .line 351
    .line 352
    .line 353
    const-string v3, "CXCP-Shutdown"

    .line 354
    .line 355
    invoke-virtual {v2, v3}, Lacvr;->setName(Ljava/lang/String;)V

    .line 356
    .line 357
    .line 358
    invoke-virtual {v2}, Lacvr;->start()V

    .line 359
    .line 360
    .line 361
    goto :goto_0

    .line 362
    :cond_2
    :try_start_2
    invoke-virtual {v3}, Lzq;->c()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 363
    .line 364
    .line 365
    invoke-virtual {v2}, Lpe;->d()V

    .line 366
    .line 367
    .line 368
    :cond_3
    :goto_0
    iget-object v2, v0, Lala;->f:Ljava/util/concurrent/Executor;

    .line 369
    .line 370
    instance-of v3, v2, Lako;

    .line 371
    .line 372
    if-eqz v3, :cond_5

    .line 373
    .line 374
    check-cast v2, Lako;

    .line 375
    .line 376
    iget-object v3, v2, Lako;->a:Ljava/lang/Object;

    .line 377
    .line 378
    monitor-enter v3

    .line 379
    :try_start_3
    iget-object v4, v2, Lako;->b:Ljava/util/concurrent/ScheduledThreadPoolExecutor;

    .line 380
    .line 381
    invoke-virtual {v4}, Ljava/util/concurrent/ScheduledThreadPoolExecutor;->isShutdown()Z

    .line 382
    .line 383
    .line 384
    move-result v4

    .line 385
    if-nez v4, :cond_4

    .line 386
    .line 387
    iget-object v2, v2, Lako;->b:Ljava/util/concurrent/ScheduledThreadPoolExecutor;

    .line 388
    .line 389
    invoke-virtual {v2}, Ljava/util/concurrent/ScheduledThreadPoolExecutor;->shutdown()V

    .line 390
    .line 391
    .line 392
    :cond_4
    monitor-exit v3

    .line 393
    goto :goto_2

    .line 394
    :goto_1
    monitor-exit v3
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 395
    throw p0

    .line 396
    :catchall_1
    move-exception p0

    .line 397
    goto :goto_1

    .line 398
    :cond_5
    :goto_2
    iget-object v0, v0, Lala;->h:Landroid/os/HandlerThread;

    .line 399
    .line 400
    if-eqz v0, :cond_6

    .line 401
    .line 402
    invoke-virtual {v0}, Landroid/os/HandlerThread;->quit()Z

    .line 403
    .line 404
    .line 405
    :cond_6
    iget-object p0, p0, Lvq;->a:Ljava/lang/Object;

    .line 406
    .line 407
    check-cast p0, Lbdi;

    .line 408
    .line 409
    invoke-virtual {p0, v1}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 410
    .line 411
    .line 412
    return-void

    .line 413
    :catchall_2
    move-exception p0

    .line 414
    invoke-virtual {v2}, Lpe;->d()V

    .line 415
    .line 416
    .line 417
    throw p0

    .line 418
    :catchall_3
    move-exception p0

    .line 419
    monitor-exit v5

    .line 420
    throw p0

    .line 421
    :pswitch_e
    iget-object v0, p0, Lvq;->a:Ljava/lang/Object;

    .line 422
    .line 423
    iget-object p0, p0, Lvq;->b:Ljava/lang/Object;

    .line 424
    .line 425
    invoke-interface {v0, p0}, Larr;->h(Lars;)V

    .line 426
    .line 427
    .line 428
    return-void

    .line 429
    :pswitch_f
    iget-object v0, p0, Lvq;->b:Ljava/lang/Object;

    .line 430
    .line 431
    invoke-static {v0, v1}, Ladcl;->i(Ladci;Ljava/util/concurrent/CancellationException;)V

    .line 432
    .line 433
    .line 434
    iget-object p0, p0, Lvq;->a:Ljava/lang/Object;

    .line 435
    .line 436
    invoke-static {p0, v1}, Ladcl;->i(Ladci;Ljava/util/concurrent/CancellationException;)V

    .line 437
    .line 438
    .line 439
    return-void

    .line 440
    :pswitch_10
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 441
    .line 442
    const/16 v1, 0x1d

    .line 443
    .line 444
    if-lt v0, v1, :cond_8

    .line 445
    .line 446
    iget-object v0, p0, Lvq;->a:Ljava/lang/Object;

    .line 447
    .line 448
    iget-object p0, p0, Lvq;->b:Ljava/lang/Object;

    .line 449
    .line 450
    check-cast p0, Lxv;

    .line 451
    .line 452
    iget-object v1, p0, Lxv;->e:Lacxs;

    .line 453
    .line 454
    invoke-interface {v1, v0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 455
    .line 456
    .line 457
    move-result-object v0

    .line 458
    if-eqz v0, :cond_8

    .line 459
    .line 460
    iget-object v1, p0, Lxv;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 461
    .line 462
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 463
    .line 464
    .line 465
    move-result-object v2

    .line 466
    invoke-static {v0, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 467
    .line 468
    .line 469
    move-result v2

    .line 470
    if-nez v2, :cond_8

    .line 471
    .line 472
    iget-object v2, p0, Lxv;->h:Lya;

    .line 473
    .line 474
    move-object v3, v0

    .line 475
    check-cast v3, Ljava/lang/String;

    .line 476
    .line 477
    invoke-static {v3}, Laju;->b(Ljava/lang/String;)V

    .line 478
    .line 479
    .line 480
    invoke-static {v2, v3}, Ljz;->aa(Lya;Ljava/lang/String;)Lzk;

    .line 481
    .line 482
    .line 483
    move-result-object v2

    .line 484
    iget-object v3, p0, Lxv;->f:Lya;

    .line 485
    .line 486
    invoke-virtual {v3, v2}, Lya;->a(Lzk;)Ljava/lang/Float;

    .line 487
    .line 488
    .line 489
    move-result-object v2

    .line 490
    if-eqz v2, :cond_7

    .line 491
    .line 492
    invoke-virtual {v2}, Ljava/lang/Float;->floatValue()F

    .line 493
    .line 494
    .line 495
    move-result v2

    .line 496
    goto :goto_3

    .line 497
    :cond_7
    const/high16 v2, 0x3f800000    # 1.0f

    .line 498
    .line 499
    :goto_3
    invoke-virtual {v1, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 500
    .line 501
    .line 502
    iget-object v0, p0, Lxv;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 503
    .line 504
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 505
    .line 506
    .line 507
    move-result-object v1

    .line 508
    check-cast v1, Lant;

    .line 509
    .line 510
    invoke-interface {v1}, Lant;->a()F

    .line 511
    .line 512
    .line 513
    move-result v1

    .line 514
    cmpg-float v1, v1, v2

    .line 515
    .line 516
    if-eqz v1, :cond_8

    .line 517
    .line 518
    new-instance v1, Lxt;

    .line 519
    .line 520
    invoke-direct {v1, v2}, Lxt;-><init>(F)V

    .line 521
    .line 522
    .line 523
    invoke-static {v0, v1}, Lj$/util/concurrent/atomic/DesugarAtomicReference;->updateAndGet(Ljava/util/concurrent/atomic/AtomicReference;Ljava/util/function/UnaryOperator;)Ljava/lang/Object;

    .line 524
    .line 525
    .line 526
    invoke-virtual {p0}, Lxv;->f()V

    .line 527
    .line 528
    .line 529
    goto :goto_4

    .line 530
    :pswitch_11
    iget-object v0, p0, Lvq;->b:Ljava/lang/Object;

    .line 531
    .line 532
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 533
    .line 534
    check-cast v0, Laalt;

    .line 535
    .line 536
    iget-object v2, v0, Laalt;->d:Ljava/lang/Object;

    .line 537
    .line 538
    check-cast v2, Ljava/lang/ThreadLocal;

    .line 539
    .line 540
    invoke-virtual {v2, v1}, Ljava/lang/ThreadLocal;->set(Ljava/lang/Object;)V

    .line 541
    .line 542
    .line 543
    iget-object p0, p0, Lvq;->a:Ljava/lang/Object;

    .line 544
    .line 545
    :try_start_4
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 546
    .line 547
    .line 548
    iget-object p0, v0, Laalt;->d:Ljava/lang/Object;

    .line 549
    .line 550
    check-cast p0, Ljava/lang/ThreadLocal;

    .line 551
    .line 552
    invoke-virtual {p0}, Ljava/lang/ThreadLocal;->remove()V

    .line 553
    .line 554
    .line 555
    goto :goto_4

    .line 556
    :catchall_4
    move-exception p0

    .line 557
    iget-object v0, v0, Laalt;->d:Ljava/lang/Object;

    .line 558
    .line 559
    check-cast v0, Ljava/lang/ThreadLocal;

    .line 560
    .line 561
    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->remove()V

    .line 562
    .line 563
    .line 564
    throw p0

    .line 565
    :pswitch_12
    iget-object v0, p0, Lvq;->b:Ljava/lang/Object;

    .line 566
    .line 567
    check-cast v0, Lryf;

    .line 568
    .line 569
    iget-object v0, v0, Lryf;->b:Ljava/lang/Object;

    .line 570
    .line 571
    iget-object p0, p0, Lvq;->a:Ljava/lang/Object;

    .line 572
    .line 573
    invoke-interface {v0, p0}, Labc;->k(Labf;)V

    .line 574
    .line 575
    .line 576
    goto :goto_4

    .line 577
    :pswitch_13
    iget-object v0, p0, Lvq;->a:Ljava/lang/Object;

    .line 578
    .line 579
    check-cast v0, Landroid/view/Surface;

    .line 580
    .line 581
    invoke-virtual {v0}, Landroid/view/Surface;->release()V

    .line 582
    .line 583
    .line 584
    iget-object p0, p0, Lvq;->b:Ljava/lang/Object;

    .line 585
    .line 586
    check-cast p0, Landroid/graphics/SurfaceTexture;

    .line 587
    .line 588
    invoke-virtual {p0}, Landroid/graphics/SurfaceTexture;->release()V

    .line 589
    .line 590
    .line 591
    :cond_8
    :goto_4
    return-void

    .line 592
    nop

    .line 593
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
