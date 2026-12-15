.class public final synthetic Lakz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbdk;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lakz;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lakz;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;I[B)V
    .locals 0

    .line 9
    iput p2, p0, Lakz;->$cid:I

    iput-object p1, p0, Lakz;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final a(Lbdi;)Ljava/lang/Object;
    .locals 12

    .line 1
    iget v0, p0, Lakz;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0x29

    .line 4
    .line 5
    const/16 v2, 0x5d

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    const/4 v4, 0x1

    .line 9
    const/4 v5, 0x0

    .line 10
    packed-switch v0, :pswitch_data_0

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lakz;->a:Ljava/lang/Object;

    .line 14
    .line 15
    move-object v0, p0

    .line 16
    check-cast v0, Ltfk;

    .line 17
    .line 18
    iget-object v0, v0, Ltfk;->o:Ljava/util/concurrent/atomic/AtomicReference;

    .line 19
    .line 20
    invoke-static {v0, p1}, La;->x(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    if-eqz p1, :cond_a

    .line 25
    .line 26
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    const-string p1, " ASR started"

    .line 31
    .line 32
    invoke-virtual {p0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    return-object p0

    .line 37
    :pswitch_0
    iget-object p0, p0, Lakz;->a:Ljava/lang/Object;

    .line 38
    .line 39
    check-cast p0, Lirl;

    .line 40
    .line 41
    iput-object p1, p0, Lirl;->a:Lbdi;

    .line 42
    .line 43
    const-string p0, "create initializationFuture"

    .line 44
    .line 45
    return-object p0

    .line 46
    :pswitch_1
    iget-object p0, p0, Lakz;->a:Ljava/lang/Object;

    .line 47
    .line 48
    move-object v0, p0

    .line 49
    check-cast v0, Lhzh;

    .line 50
    .line 51
    iget-object v1, v0, Lhzh;->h:Ljava/lang/Object;

    .line 52
    .line 53
    monitor-enter v1

    .line 54
    :try_start_0
    check-cast p0, Lhzh;

    .line 55
    .line 56
    iput-object p1, p0, Lhzh;->k:Lbdi;

    .line 57
    .line 58
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 59
    const-string p0, "genAiRequestHandlerFuture"

    .line 60
    .line 61
    return-object p0

    .line 62
    :goto_0
    :try_start_1
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 63
    throw p0

    .line 64
    :catchall_0
    move-exception v0

    .line 65
    move-object p0, v0

    .line 66
    goto :goto_0

    .line 67
    :pswitch_2
    iget-object p0, p0, Lakz;->a:Ljava/lang/Object;

    .line 68
    .line 69
    move-object v0, p0

    .line 70
    check-cast v0, Lgvf;

    .line 71
    .line 72
    iget-object v1, v0, Lgvf;->a:Ljava/lang/Object;

    .line 73
    .line 74
    monitor-enter v1

    .line 75
    :try_start_2
    move-object v0, p0

    .line 76
    check-cast v0, Lgvf;

    .line 77
    .line 78
    iget-object v0, v0, Lgvf;->c:Ljava/lang/Object;

    .line 79
    .line 80
    if-eqz v0, :cond_0

    .line 81
    .line 82
    invoke-virtual {p1, v0}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 83
    .line 84
    .line 85
    goto :goto_1

    .line 86
    :cond_0
    move-object v0, p0

    .line 87
    check-cast v0, Lgvf;

    .line 88
    .line 89
    iget-object v0, v0, Lgvf;->b:Ljava/lang/Object;

    .line 90
    .line 91
    invoke-interface {v0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 92
    .line 93
    .line 94
    new-instance v0, Lhyj;

    .line 95
    .line 96
    invoke-direct {v0, p0, p1, v3}, Lhyj;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 97
    .line 98
    .line 99
    sget-object p0, Lyav;->a:Lyav;

    .line 100
    .line 101
    invoke-virtual {p1, v0, p0}, Lbdi;->a(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 102
    .line 103
    .line 104
    :goto_1
    monitor-exit v1

    .line 105
    const-string p0, "AsyncValueHolder.awaitAsync"

    .line 106
    .line 107
    return-object p0

    .line 108
    :catchall_1
    move-exception v0

    .line 109
    move-object p0, v0

    .line 110
    monitor-exit v1

    .line 111
    throw p0

    .line 112
    :pswitch_3
    iget-object p0, p0, Lakz;->a:Ljava/lang/Object;

    .line 113
    .line 114
    check-cast p0, Lgam;

    .line 115
    .line 116
    iput-object p1, p0, Lgam;->c:Lbdi;

    .line 117
    .line 118
    const-string p0, "SuperpacksManagerWrapper"

    .line 119
    .line 120
    return-object p0

    .line 121
    :pswitch_4
    sget-object v0, Lfkq;->a:Lxhg;

    .line 122
    .line 123
    iget-object p0, p0, Lakz;->a:Ljava/lang/Object;

    .line 124
    .line 125
    check-cast p0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 126
    .line 127
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 128
    .line 129
    .line 130
    const-string p0, "JetsonLite ASR completion future"

    .line 131
    .line 132
    return-object p0

    .line 133
    :pswitch_5
    iget-object p0, p0, Lakz;->a:Ljava/lang/Object;

    .line 134
    .line 135
    move-object v0, p0

    .line 136
    check-cast v0, Lffr;

    .line 137
    .line 138
    invoke-virtual {v0}, Lffr;->D()V

    .line 139
    .line 140
    .line 141
    new-instance v1, Lffq;

    .line 142
    .line 143
    invoke-direct {v1, v0, p1}, Lffq;-><init>(Lffr;Lbdi;)V

    .line 144
    .line 145
    .line 146
    iput-object v1, v0, Lffr;->j:Landroid/content/ServiceConnection;

    .line 147
    .line 148
    new-instance v0, Landroid/content/Intent;

    .line 149
    .line 150
    invoke-direct {v0}, Landroid/content/Intent;-><init>()V

    .line 151
    .line 152
    .line 153
    const-string v1, "com.google.audio.hearing.visualization.accessibility.scribe"

    .line 154
    .line 155
    const-string v2, "com.google.audio.hearing.visualization.accessibility.scribe.service.RecentAccessCheckService"

    .line 156
    .line 157
    invoke-virtual {v0, v1, v2}, Landroid/content/Intent;->setClassName(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 158
    .line 159
    .line 160
    const-string v10, "SignboardExtension.java"

    .line 161
    .line 162
    :try_start_3
    move-object v1, p0

    .line 163
    check-cast v1, Lffr;

    .line 164
    .line 165
    iget-object v1, v1, Lffr;->g:Landroid/content/Context;

    .line 166
    .line 167
    check-cast p0, Lffr;

    .line 168
    .line 169
    iget-object p0, p0, Lffr;->j:Landroid/content/ServiceConnection;

    .line 170
    .line 171
    invoke-virtual {v1, v0, p0, v4}, Landroid/content/Context;->bindService(Landroid/content/Intent;Landroid/content/ServiceConnection;I)Z

    .line 172
    .line 173
    .line 174
    move-result p0

    .line 175
    if-nez p0, :cond_1

    .line 176
    .line 177
    sget-object p0, Lffr;->a:Lxhg;

    .line 178
    .line 179
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 180
    .line 181
    .line 182
    move-result-object p0

    .line 183
    check-cast p0, Lxhd;

    .line 184
    .line 185
    const-string v0, "com/google/android/apps/inputmethod/latin/signboard/SignboardExtension"

    .line 186
    .line 187
    const-string v1, "checkLiveTranscribeUsage"

    .line 188
    .line 189
    const/16 v2, 0x408

    .line 190
    .line 191
    invoke-interface {p0, v0, v1, v2, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    check-cast p0, Lxhd;

    .line 196
    .line 197
    const-string v0, "failed to bind to live transcribe"

    .line 198
    .line 199
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 200
    .line 201
    .line 202
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 203
    .line 204
    invoke-virtual {p1, p0}, Lbdi;->b(Ljava/lang/Object;)Z
    :try_end_3
    .catch Ljava/lang/SecurityException; {:try_start_3 .. :try_end_3} :catch_0

    .line 205
    .line 206
    .line 207
    goto :goto_2

    .line 208
    :catch_0
    move-exception v0

    .line 209
    move-object p0, v0

    .line 210
    move-object v11, p0

    .line 211
    sget-object p0, Lffr;->a:Lxhg;

    .line 212
    .line 213
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 214
    .line 215
    .line 216
    move-result-object v5

    .line 217
    const-string v6, "failed to bind to live transcribe"

    .line 218
    .line 219
    const-string v7, "com/google/android/apps/inputmethod/latin/signboard/SignboardExtension"

    .line 220
    .line 221
    const-string v8, "checkLiveTranscribeUsage"

    .line 222
    .line 223
    const/16 v9, 0x40d

    .line 224
    .line 225
    invoke-static/range {v5 .. v11}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 226
    .line 227
    .line 228
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 229
    .line 230
    invoke-virtual {p1, p0}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 231
    .line 232
    .line 233
    :cond_1
    :goto_2
    const-string p0, "CHECK_LT"

    .line 234
    .line 235
    return-object p0

    .line 236
    :pswitch_6
    iget-object p0, p0, Lakz;->a:Ljava/lang/Object;

    .line 237
    .line 238
    check-cast p0, Lazc;

    .line 239
    .line 240
    iget-object p0, p0, Lazc;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 241
    .line 242
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 243
    .line 244
    .line 245
    const-string p0, "textureViewImpl_waitForNextFrame"

    .line 246
    .line 247
    return-object p0

    .line 248
    :pswitch_7
    iget-object p0, p0, Lakz;->a:Ljava/lang/Object;

    .line 249
    .line 250
    check-cast p0, Lawq;

    .line 251
    .line 252
    iput-object p1, p0, Lawq;->d:Lbdi;

    .line 253
    .line 254
    const-string p0, "SurfaceOutputImpl close future complete"

    .line 255
    .line 256
    return-object p0

    .line 257
    :pswitch_8
    iget-object p0, p0, Lakz;->a:Ljava/lang/Object;

    .line 258
    .line 259
    move-object v0, p0

    .line 260
    check-cast v0, Lawo;

    .line 261
    .line 262
    iput-object p1, v0, Lawo;->o:Lbdi;

    .line 263
    .line 264
    new-instance p1, Ljava/lang/StringBuilder;

    .line 265
    .line 266
    const-string v0, "SettableFuture hashCode: "

    .line 267
    .line 268
    invoke-direct {p1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 269
    .line 270
    .line 271
    invoke-virtual {p0}, Ljava/lang/Object;->hashCode()I

    .line 272
    .line 273
    .line 274
    move-result p0

    .line 275
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 276
    .line 277
    .line 278
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 279
    .line 280
    .line 281
    move-result-object p0

    .line 282
    return-object p0

    .line 283
    :pswitch_9
    iget-object v0, p0, Lakz;->a:Ljava/lang/Object;

    .line 284
    .line 285
    check-cast v0, Lave;

    .line 286
    .line 287
    iget-object v1, v0, Lave;->c:Lbdi;

    .line 288
    .line 289
    if-nez v1, :cond_2

    .line 290
    .line 291
    move v3, v4

    .line 292
    :cond_2
    const-string v1, "The result can only set once!"

    .line 293
    .line 294
    invoke-static {v3, v1}, Lbou;->i(ZLjava/lang/String;)V

    .line 295
    .line 296
    .line 297
    iput-object p1, v0, Lave;->c:Lbdi;

    .line 298
    .line 299
    new-instance p1, Ljava/lang/StringBuilder;

    .line 300
    .line 301
    const-string v0, "ListFuture["

    .line 302
    .line 303
    invoke-direct {p1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 304
    .line 305
    .line 306
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 307
    .line 308
    .line 309
    invoke-virtual {p1, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 310
    .line 311
    .line 312
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 313
    .line 314
    .line 315
    move-result-object p0

    .line 316
    return-object p0

    .line 317
    :pswitch_a
    iget-object p0, p0, Lakz;->a:Ljava/lang/Object;

    .line 318
    .line 319
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 320
    .line 321
    .line 322
    move-result-object v0

    .line 323
    invoke-static {v3, p0, p1, v0}, Laus;->v(ZLycb;Lbdi;Ljava/util/concurrent/Executor;)V

    .line 324
    .line 325
    .line 326
    new-instance p1, Ljava/lang/StringBuilder;

    .line 327
    .line 328
    const-string v0, "nonCancellationPropagating["

    .line 329
    .line 330
    invoke-direct {p1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 331
    .line 332
    .line 333
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 334
    .line 335
    .line 336
    invoke-virtual {p1, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 337
    .line 338
    .line 339
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 340
    .line 341
    .line 342
    move-result-object p0

    .line 343
    return-object p0

    .line 344
    :pswitch_b
    iget-object p0, p0, Lakz;->a:Ljava/lang/Object;

    .line 345
    .line 346
    move-object v0, p0

    .line 347
    check-cast v0, Laux;

    .line 348
    .line 349
    iget-object v1, v0, Laux;->b:Lbdi;

    .line 350
    .line 351
    if-nez v1, :cond_3

    .line 352
    .line 353
    move v3, v4

    .line 354
    :cond_3
    const-string v1, "The result can only set once!"

    .line 355
    .line 356
    invoke-static {v3, v1}, Lbou;->i(ZLjava/lang/String;)V

    .line 357
    .line 358
    .line 359
    iput-object p1, v0, Laux;->b:Lbdi;

    .line 360
    .line 361
    new-instance p1, Ljava/lang/StringBuilder;

    .line 362
    .line 363
    const-string v0, "FutureChain["

    .line 364
    .line 365
    invoke-direct {p1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 366
    .line 367
    .line 368
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 369
    .line 370
    .line 371
    invoke-virtual {p1, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 372
    .line 373
    .line 374
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 375
    .line 376
    .line 377
    move-result-object p0

    .line 378
    return-object p0

    .line 379
    :pswitch_c
    iget-object p0, p0, Lakz;->a:Ljava/lang/Object;

    .line 380
    .line 381
    move-object v0, p0

    .line 382
    check-cast v0, Lard;

    .line 383
    .line 384
    iget-object v2, v0, Lard;->e:Ljava/lang/Object;

    .line 385
    .line 386
    monitor-enter v2

    .line 387
    :try_start_4
    move-object v0, p0

    .line 388
    check-cast v0, Lard;

    .line 389
    .line 390
    iput-object p1, v0, Lard;->j:Lbdi;

    .line 391
    .line 392
    monitor-exit v2
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 393
    const-string p1, "DeferrableSurface-close("

    .line 394
    .line 395
    invoke-static {v1, p0, p1}, La;->ck(BLjava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 396
    .line 397
    .line 398
    move-result-object p0

    .line 399
    return-object p0

    .line 400
    :goto_3
    :try_start_5
    monitor-exit v2
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 401
    throw p0

    .line 402
    :catchall_2
    move-exception v0

    .line 403
    move-object p0, v0

    .line 404
    goto :goto_3

    .line 405
    :pswitch_d
    iget-object p0, p0, Lakz;->a:Ljava/lang/Object;

    .line 406
    .line 407
    move-object v0, p0

    .line 408
    check-cast v0, Lard;

    .line 409
    .line 410
    iget-object v2, v0, Lard;->e:Ljava/lang/Object;

    .line 411
    .line 412
    monitor-enter v2

    .line 413
    :try_start_6
    move-object v0, p0

    .line 414
    check-cast v0, Lard;

    .line 415
    .line 416
    iput-object p1, v0, Lard;->h:Lbdi;

    .line 417
    .line 418
    monitor-exit v2
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 419
    const-string p1, "DeferrableSurface-termination("

    .line 420
    .line 421
    invoke-static {v1, p0, p1}, La;->ck(BLjava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 422
    .line 423
    .line 424
    move-result-object p0

    .line 425
    return-object p0

    .line 426
    :goto_4
    :try_start_7
    monitor-exit v2
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 427
    throw p0

    .line 428
    :catchall_3
    move-exception v0

    .line 429
    move-object p0, v0

    .line 430
    goto :goto_4

    .line 431
    :pswitch_e
    iget-object p0, p0, Lakz;->a:Ljava/lang/Object;

    .line 432
    .line 433
    move-object v0, p0

    .line 434
    check-cast v0, Laqo;

    .line 435
    .line 436
    iget-object v1, v0, Laqo;->a:Ljava/lang/Object;

    .line 437
    .line 438
    monitor-enter v1

    .line 439
    :try_start_8
    check-cast p0, Laqo;

    .line 440
    .line 441
    iput-object p1, p0, Laqo;->e:Lbdi;

    .line 442
    .line 443
    monitor-exit v1
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 444
    const-string p0, "CameraRepository-deinit"

    .line 445
    .line 446
    return-object p0

    .line 447
    :goto_5
    :try_start_9
    monitor-exit v1
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_4

    .line 448
    throw p0

    .line 449
    :catchall_4
    move-exception v0

    .line 450
    move-object p0, v0

    .line 451
    goto :goto_5

    .line 452
    :pswitch_f
    iget-object p0, p0, Lakz;->a:Ljava/lang/Object;

    .line 453
    .line 454
    check-cast p0, Laox;

    .line 455
    .line 456
    iput-object p1, p0, Laox;->d:Lbdi;

    .line 457
    .line 458
    const-string p0, "RequestCompleteFuture"

    .line 459
    .line 460
    return-object p0

    .line 461
    :pswitch_10
    iget-object p0, p0, Lakz;->a:Ljava/lang/Object;

    .line 462
    .line 463
    check-cast p0, Laox;

    .line 464
    .line 465
    iput-object p1, p0, Laox;->c:Lbdi;

    .line 466
    .line 467
    const-string p0, "CaptureCompleteFuture"

    .line 468
    .line 469
    return-object p0

    .line 470
    :pswitch_11
    iget-object p0, p0, Lakz;->a:Ljava/lang/Object;

    .line 471
    .line 472
    new-instance v0, Lqk;

    .line 473
    .line 474
    check-cast p0, Lapd;

    .line 475
    .line 476
    invoke-direct {v0, p0, p1, v5, v4}, Lqk;-><init>(Lapd;Lbdi;Lacvx;I)V

    .line 477
    .line 478
    .line 479
    iget-object p0, p0, Lapd;->g:Ladci;

    .line 480
    .line 481
    const/4 p1, 0x3

    .line 482
    invoke-static {p0, v5, v3, v0, p1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 483
    .line 484
    .line 485
    const-string p0, "FetchData for PipeCameraPresence0"

    .line 486
    .line 487
    return-object p0

    .line 488
    :pswitch_12
    iget-object p0, p0, Lakz;->a:Ljava/lang/Object;

    .line 489
    .line 490
    move-object v0, p0

    .line 491
    check-cast v0, Lala;

    .line 492
    .line 493
    iget-object v1, v0, Lala;->m:Laqk;

    .line 494
    .line 495
    invoke-virtual {v1}, Laqk;->e()V

    .line 496
    .line 497
    .line 498
    iget-object v1, v0, Lala;->n:Lacth;

    .line 499
    .line 500
    invoke-interface {v1}, Lacth;->b()Z

    .line 501
    .line 502
    .line 503
    move-result v2

    .line 504
    if-eqz v2, :cond_5

    .line 505
    .line 506
    invoke-interface {v1}, Lacth;->a()Ljava/lang/Object;

    .line 507
    .line 508
    .line 509
    move-result-object v1

    .line 510
    check-cast v1, Lanc;

    .line 511
    .line 512
    iget-object v2, v1, Lanc;->a:Ljava/lang/Object;

    .line 513
    .line 514
    monitor-enter v2

    .line 515
    :try_start_a
    iput-boolean v4, v1, Lanc;->e:Z

    .line 516
    .line 517
    iget-object v3, v1, Lanc;->c:Ljava/util/Map;

    .line 518
    .line 519
    invoke-interface {v3}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 520
    .line 521
    .line 522
    move-result-object v4

    .line 523
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 524
    .line 525
    .line 526
    move-result-object v4

    .line 527
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 528
    .line 529
    .line 530
    move-result v6

    .line 531
    if-nez v6, :cond_4

    .line 532
    .line 533
    invoke-interface {v3}, Ljava/util/Map;->clear()V

    .line 534
    .line 535
    .line 536
    iget-object v3, v1, Lanc;->f:Landroid/os/HandlerThread;

    .line 537
    .line 538
    iget-object v3, v1, Lanc;->b:Landroid/view/OrientationEventListener;

    .line 539
    .line 540
    iget-object v3, v1, Lanc;->g:Landroid/os/Handler;

    .line 541
    .line 542
    iput-object v5, v1, Lanc;->f:Landroid/os/HandlerThread;

    .line 543
    .line 544
    iput-object v5, v1, Lanc;->g:Landroid/os/Handler;

    .line 545
    .line 546
    iput-object v5, v1, Lanc;->b:Landroid/view/OrientationEventListener;

    .line 547
    .line 548
    const/4 v3, -0x1

    .line 549
    iput v3, v1, Lanc;->d:I
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_5

    .line 550
    .line 551
    monitor-exit v2

    .line 552
    goto :goto_6

    .line 553
    :cond_4
    :try_start_b
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 554
    .line 555
    .line 556
    move-result-object p0

    .line 557
    check-cast p0, Laki;

    .line 558
    .line 559
    throw v5
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_5

    .line 560
    :catchall_5
    move-exception v0

    .line 561
    move-object p0, v0

    .line 562
    monitor-exit v2

    .line 563
    throw p0

    .line 564
    :cond_5
    :goto_6
    iget-object v1, v0, Lala;->c:Laqo;

    .line 565
    .line 566
    iget-object v2, v1, Laqo;->a:Ljava/lang/Object;

    .line 567
    .line 568
    monitor-enter v2

    .line 569
    :try_start_c
    iget-object v3, v1, Laqo;->b:Ljava/util/Map;

    .line 570
    .line 571
    invoke-interface {v3}, Ljava/util/Map;->isEmpty()Z

    .line 572
    .line 573
    .line 574
    move-result v4

    .line 575
    if-eqz v4, :cond_7

    .line 576
    .line 577
    iget-object v1, v1, Laqo;->d:Lycb;

    .line 578
    .line 579
    if-nez v1, :cond_6

    .line 580
    .line 581
    invoke-static {v5}, Laus;->o(Ljava/lang/Object;)Lycb;

    .line 582
    .line 583
    .line 584
    move-result-object v1

    .line 585
    :cond_6
    monitor-exit v2

    .line 586
    goto :goto_8

    .line 587
    :cond_7
    iget-object v4, v1, Laqo;->d:Lycb;

    .line 588
    .line 589
    if-nez v4, :cond_8

    .line 590
    .line 591
    new-instance v4, Lakz;

    .line 592
    .line 593
    const/4 v6, 0x4

    .line 594
    invoke-direct {v4, v1, v6}, Lakz;-><init>(Ljava/lang/Object;I)V

    .line 595
    .line 596
    .line 597
    invoke-static {v4}, Lbou;->C(Lbdk;)Lycb;

    .line 598
    .line 599
    .line 600
    move-result-object v4

    .line 601
    iput-object v4, v1, Laqo;->d:Lycb;

    .line 602
    .line 603
    :cond_8
    iget-object v6, v1, Laqo;->c:Ljava/util/Set;

    .line 604
    .line 605
    invoke-interface {v3}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 606
    .line 607
    .line 608
    move-result-object v7

    .line 609
    invoke-interface {v6, v7}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 610
    .line 611
    .line 612
    invoke-interface {v3}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 613
    .line 614
    .line 615
    move-result-object v6

    .line 616
    invoke-interface {v6}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 617
    .line 618
    .line 619
    move-result-object v6

    .line 620
    :goto_7
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 621
    .line 622
    .line 623
    move-result v7

    .line 624
    if-eqz v7, :cond_9

    .line 625
    .line 626
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 627
    .line 628
    .line 629
    move-result-object v7

    .line 630
    check-cast v7, Laqf;

    .line 631
    .line 632
    invoke-interface {v7}, Laqf;->f()Lycb;

    .line 633
    .line 634
    .line 635
    move-result-object v8

    .line 636
    new-instance v9, Laqg;

    .line 637
    .line 638
    const/4 v10, 0x2

    .line 639
    invoke-direct {v9, v1, v7, v10, v5}, Laqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 640
    .line 641
    .line 642
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 643
    .line 644
    .line 645
    move-result-object v7

    .line 646
    invoke-interface {v8, v9, v7}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 647
    .line 648
    .line 649
    goto :goto_7

    .line 650
    :cond_9
    invoke-interface {v3}, Ljava/util/Map;->clear()V

    .line 651
    .line 652
    .line 653
    monitor-exit v2
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_6

    .line 654
    move-object v1, v4

    .line 655
    :goto_8
    new-instance v2, Lvq;

    .line 656
    .line 657
    const/4 v3, 0x6

    .line 658
    invoke-direct {v2, p0, p1, v3, v5}, Lvq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 659
    .line 660
    .line 661
    iget-object p0, v0, Lala;->f:Ljava/util/concurrent/Executor;

    .line 662
    .line 663
    invoke-interface {v1, v2, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 664
    .line 665
    .line 666
    const-string p0, "CameraX shutdownInternal"

    .line 667
    .line 668
    goto :goto_a

    .line 669
    :goto_9
    :try_start_d
    monitor-exit v2
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_6

    .line 670
    throw p0

    .line 671
    :catchall_6
    move-exception v0

    .line 672
    move-object p0, v0

    .line 673
    goto :goto_9

    .line 674
    :goto_a
    return-object p0

    .line 675
    :cond_a
    sget-object p1, Ltfk;->a:Lxhg;

    .line 676
    .line 677
    sget-object v0, Lood;->a:Lood;

    .line 678
    .line 679
    invoke-virtual {p1, v0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 680
    .line 681
    .line 682
    move-result-object p1

    .line 683
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSession"

    .line 684
    .line 685
    const-string v1, "start"

    .line 686
    .line 687
    const/16 v2, 0xc3

    .line 688
    .line 689
    const-string v5, "AsrSession.java"

    .line 690
    .line 691
    invoke-interface {p1, v0, v1, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 692
    .line 693
    .line 694
    move-result-object p1

    .line 695
    check-cast p1, Lxhd;

    .line 696
    .line 697
    const-string v0, "AsrSession.start called after asrStartedCompleter was set. [SD]"

    .line 698
    .line 699
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 700
    .line 701
    .line 702
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 703
    .line 704
    new-array v0, v4, [Ljava/lang/Object;

    .line 705
    .line 706
    aput-object p0, v0, v3

    .line 707
    .line 708
    const-string p0, "%s already started"

    .line 709
    .line 710
    invoke-static {p0, v0}, Lwcs;->bd(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 711
    .line 712
    .line 713
    move-result-object p0

    .line 714
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 715
    .line 716
    .line 717
    throw p1

    .line 718
    nop

    .line 719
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
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
