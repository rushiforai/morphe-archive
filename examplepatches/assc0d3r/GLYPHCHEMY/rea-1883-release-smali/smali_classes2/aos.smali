.class public final synthetic Laos;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Laos;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Laos;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;I[B)V
    .locals 0

    .line 9
    iput p2, p0, Laos;->$cid:I

    iput-object p1, p0, Laos;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 10

    .line 1
    iget v0, p0, Laos;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x0

    .line 6
    const/4 v4, 0x1

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Laos;->a:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast p0, Lard;

    .line 13
    .line 14
    invoke-virtual {p0}, Lard;->d()V

    .line 15
    .line 16
    .line 17
    return-void

    .line 18
    :pswitch_0
    iget-object p0, p0, Laos;->a:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast p0, Lard;

    .line 21
    .line 22
    invoke-virtual {p0}, Lard;->d()V

    .line 23
    .line 24
    .line 25
    return-void

    .line 26
    :pswitch_1
    invoke-static {}, Laus;->a()Ljava/util/concurrent/ScheduledExecutorService;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    new-instance v1, Lawn;

    .line 31
    .line 32
    iget-object p0, p0, Laos;->a:Ljava/lang/Object;

    .line 33
    .line 34
    invoke-direct {v1, p0, v2}, Lawn;-><init>(Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    invoke-interface {v0, v1}, Ljava/util/concurrent/ScheduledExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 38
    .line 39
    .line 40
    return-void

    .line 41
    :pswitch_2
    iget-object p0, p0, Laos;->a:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast p0, Lawq;

    .line 44
    .line 45
    invoke-virtual {p0}, Lawq;->close()V

    .line 46
    .line 47
    .line 48
    return-void

    .line 49
    :pswitch_3
    sget-object v0, Lawg;->a:Ljava/lang/ThreadLocal;

    .line 50
    .line 51
    new-instance v0, Ljava/lang/Exception;

    .line 52
    .line 53
    const-string v1, "Failed to snapshot: OpenGLRenderer not ready."

    .line 54
    .line 55
    invoke-direct {v0, v1}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    iget-object p0, p0, Laos;->a:Ljava/lang/Object;

    .line 59
    .line 60
    check-cast p0, Lbdi;

    .line 61
    .line 62
    invoke-virtual {p0, v0}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 63
    .line 64
    .line 65
    return-void

    .line 66
    :pswitch_4
    iget-object p0, p0, Laos;->a:Ljava/lang/Object;

    .line 67
    .line 68
    check-cast p0, Lawg;

    .line 69
    .line 70
    iput-boolean v4, p0, Lawg;->h:Z

    .line 71
    .line 72
    invoke-virtual {p0}, Lawg;->a()V

    .line 73
    .line 74
    .line 75
    return-void

    .line 76
    :pswitch_5
    iget-object p0, p0, Laos;->a:Ljava/lang/Object;

    .line 77
    .line 78
    check-cast p0, Lanq;

    .line 79
    .line 80
    invoke-virtual {p0}, Lanq;->e()Z

    .line 81
    .line 82
    .line 83
    return-void

    .line 84
    :pswitch_6
    iget-object p0, p0, Laos;->a:Ljava/lang/Object;

    .line 85
    .line 86
    check-cast p0, Lave;

    .line 87
    .line 88
    iput-object v3, p0, Lave;->b:Ljava/util/List;

    .line 89
    .line 90
    iput-object v3, p0, Lave;->a:Ljava/util/List;

    .line 91
    .line 92
    return-void

    .line 93
    :pswitch_7
    iget-object p0, p0, Laos;->a:Ljava/lang/Object;

    .line 94
    .line 95
    invoke-interface {p0, v4}, Lycb;->cancel(Z)Z

    .line 96
    .line 97
    .line 98
    return-void

    .line 99
    :pswitch_8
    move v0, v2

    .line 100
    :goto_0
    :try_start_0
    iget-object v1, p0, Laos;->a:Ljava/lang/Object;

    .line 101
    .line 102
    move-object v3, v1

    .line 103
    check-cast v3, Laut;

    .line 104
    .line 105
    iget-object v3, v3, Laut;->a:Ljava/util/Deque;

    .line 106
    .line 107
    monitor-enter v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 108
    if-nez v2, :cond_1

    .line 109
    .line 110
    :try_start_1
    move-object v2, v1

    .line 111
    check-cast v2, Laut;

    .line 112
    .line 113
    iget v2, v2, Laut;->c:I

    .line 114
    .line 115
    const/4 v5, 0x4

    .line 116
    if-ne v2, v5, :cond_0

    .line 117
    .line 118
    monitor-exit v3

    .line 119
    if-eqz v0, :cond_6

    .line 120
    .line 121
    goto :goto_1

    .line 122
    :cond_0
    move-object v2, v1

    .line 123
    check-cast v2, Laut;

    .line 124
    .line 125
    iget-wide v6, v2, Laut;->b:J

    .line 126
    .line 127
    const-wide/16 v8, 0x1

    .line 128
    .line 129
    add-long/2addr v6, v8

    .line 130
    move-object v2, v1

    .line 131
    check-cast v2, Laut;

    .line 132
    .line 133
    iput-wide v6, v2, Laut;->b:J

    .line 134
    .line 135
    check-cast v1, Laut;

    .line 136
    .line 137
    iput v5, v1, Laut;->c:I

    .line 138
    .line 139
    :cond_1
    invoke-interface {v3}, Ljava/util/Deque;->poll()Ljava/lang/Object;

    .line 140
    .line 141
    .line 142
    move-result-object v1

    .line 143
    check-cast v1, Ljava/lang/Runnable;

    .line 144
    .line 145
    if-nez v1, :cond_2

    .line 146
    .line 147
    iget-object v1, p0, Laos;->a:Ljava/lang/Object;

    .line 148
    .line 149
    check-cast v1, Laut;

    .line 150
    .line 151
    iput v4, v1, Laut;->c:I

    .line 152
    .line 153
    monitor-exit v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 154
    if-eqz v0, :cond_6

    .line 155
    .line 156
    :goto_1
    :try_start_2
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 157
    .line 158
    .line 159
    move-result-object v0

    .line 160
    invoke-virtual {v0}, Ljava/lang/Thread;->interrupt()V
    :try_end_2
    .catch Ljava/lang/Error; {:try_start_2 .. :try_end_2} :catch_1

    .line 161
    .line 162
    .line 163
    return-void

    .line 164
    :cond_2
    :try_start_3
    monitor-exit v3
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 165
    :try_start_4
    invoke-static {}, Ljava/lang/Thread;->interrupted()Z

    .line 166
    .line 167
    .line 168
    move-result v2
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 169
    or-int/2addr v0, v2

    .line 170
    :try_start_5
    invoke-interface {v1}, Ljava/lang/Runnable;->run()V
    :try_end_5
    .catch Ljava/lang/RuntimeException; {:try_start_5 .. :try_end_5} :catch_0
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 171
    .line 172
    .line 173
    goto :goto_2

    .line 174
    :catch_0
    move-exception v2

    .line 175
    :try_start_6
    const-string v3, "SequentialExecutor"

    .line 176
    .line 177
    new-instance v5, Ljava/lang/StringBuilder;

    .line 178
    .line 179
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 180
    .line 181
    .line 182
    const-string v6, "Exception while executing runnable "

    .line 183
    .line 184
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 185
    .line 186
    .line 187
    invoke-virtual {v5, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 188
    .line 189
    .line 190
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 191
    .line 192
    .line 193
    move-result-object v1

    .line 194
    invoke-static {v3, v1, v2}, Lamq;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 195
    .line 196
    .line 197
    :goto_2
    move v2, v4

    .line 198
    goto :goto_0

    .line 199
    :goto_3
    :try_start_7
    monitor-exit v3
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 200
    :try_start_8
    throw v1
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_1

    .line 201
    :catchall_0
    move-exception v1

    .line 202
    goto :goto_3

    .line 203
    :catchall_1
    move-exception v1

    .line 204
    if-eqz v0, :cond_3

    .line 205
    .line 206
    :try_start_9
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 207
    .line 208
    .line 209
    move-result-object v0

    .line 210
    invoke-virtual {v0}, Ljava/lang/Thread;->interrupt()V

    .line 211
    .line 212
    .line 213
    :cond_3
    throw v1
    :try_end_9
    .catch Ljava/lang/Error; {:try_start_9 .. :try_end_9} :catch_1

    .line 214
    :catch_1
    move-exception v0

    .line 215
    iget-object p0, p0, Laos;->a:Ljava/lang/Object;

    .line 216
    .line 217
    move-object v1, p0

    .line 218
    check-cast v1, Laut;

    .line 219
    .line 220
    iget-object v1, v1, Laut;->a:Ljava/util/Deque;

    .line 221
    .line 222
    monitor-enter v1

    .line 223
    :try_start_a
    check-cast p0, Laut;

    .line 224
    .line 225
    iput v4, p0, Laut;->c:I

    .line 226
    .line 227
    monitor-exit v1
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_2

    .line 228
    throw v0

    .line 229
    :goto_4
    :try_start_b
    monitor-exit v1
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_2

    .line 230
    throw p0

    .line 231
    :catchall_2
    move-exception p0

    .line 232
    goto :goto_4

    .line 233
    :pswitch_9
    iget-object p0, p0, Laos;->a:Ljava/lang/Object;

    .line 234
    .line 235
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 236
    .line 237
    .line 238
    return-void

    .line 239
    :pswitch_a
    iget-object p0, p0, Laos;->a:Ljava/lang/Object;

    .line 240
    .line 241
    check-cast p0, Larx;

    .line 242
    .line 243
    iget-object v0, p0, Larx;->c:Lcds;

    .line 244
    .line 245
    if-eqz v0, :cond_6

    .line 246
    .line 247
    iget-object p0, p0, Larx;->a:Lcdr;

    .line 248
    .line 249
    invoke-virtual {p0, v0}, Lcdo;->h(Lcds;)V

    .line 250
    .line 251
    .line 252
    return-void

    .line 253
    :pswitch_b
    iget-object p0, p0, Laos;->a:Ljava/lang/Object;

    .line 254
    .line 255
    move-object v0, p0

    .line 256
    check-cast v0, Larx;

    .line 257
    .line 258
    iget-object v1, v0, Larx;->c:Lcds;

    .line 259
    .line 260
    if-nez v1, :cond_4

    .line 261
    .line 262
    new-instance v1, Laui;

    .line 263
    .line 264
    invoke-direct {v1, p0, v4}, Laui;-><init>(Ljava/lang/Object;I)V

    .line 265
    .line 266
    .line 267
    iput-object v1, v0, Larx;->c:Lcds;

    .line 268
    .line 269
    :cond_4
    iget-object p0, v0, Larx;->a:Lcdr;

    .line 270
    .line 271
    iget-object v0, v0, Larx;->c:Lcds;

    .line 272
    .line 273
    invoke-virtual {p0, v0}, Lcdo;->g(Lcds;)V

    .line 274
    .line 275
    .line 276
    return-void

    .line 277
    :pswitch_c
    iget-object p0, p0, Laos;->a:Ljava/lang/Object;

    .line 278
    .line 279
    check-cast p0, Laqk;

    .line 280
    .line 281
    iget-object p0, p0, Laqk;->g:Ljava/util/List;

    .line 282
    .line 283
    invoke-static {p0}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 284
    .line 285
    .line 286
    move-result-object p0

    .line 287
    invoke-interface {p0}, Ljava/util/Collection;->isEmpty()Z

    .line 288
    .line 289
    .line 290
    move-result v0

    .line 291
    if-nez v0, :cond_6

    .line 292
    .line 293
    const-string v0, "addedCameraIds"

    .line 294
    .line 295
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 296
    .line 297
    .line 298
    return-void

    .line 299
    :pswitch_d
    iget-object p0, p0, Laos;->a:Ljava/lang/Object;

    .line 300
    .line 301
    check-cast p0, Laqk;

    .line 302
    .line 303
    iget-object v0, p0, Laqk;->g:Ljava/util/List;

    .line 304
    .line 305
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 306
    .line 307
    .line 308
    move-result-object v0

    .line 309
    :goto_5
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 310
    .line 311
    .line 312
    move-result v1

    .line 313
    if-eqz v1, :cond_6

    .line 314
    .line 315
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 316
    .line 317
    .line 318
    move-result-object v1

    .line 319
    check-cast v1, Lakr;

    .line 320
    .line 321
    invoke-virtual {v1}, Lakr;->a()Ljava/lang/String;

    .line 322
    .line 323
    .line 324
    move-result-object v1

    .line 325
    invoke-virtual {p0, v1}, Laqk;->b(Ljava/lang/String;)V

    .line 326
    .line 327
    .line 328
    goto :goto_5

    .line 329
    :pswitch_e
    iget-object p0, p0, Laos;->a:Ljava/lang/Object;

    .line 330
    .line 331
    move-object v0, p0

    .line 332
    check-cast v0, Laqk;

    .line 333
    .line 334
    iget-object v0, v0, Laqk;->b:Ljava/lang/Object;

    .line 335
    .line 336
    monitor-enter v0

    .line 337
    :try_start_c
    move-object v3, p0

    .line 338
    check-cast v3, Laqk;

    .line 339
    .line 340
    iget-object v3, v3, Laqk;->c:Ljava/util/concurrent/ScheduledFuture;

    .line 341
    .line 342
    if-eqz v3, :cond_5

    .line 343
    .line 344
    invoke-interface {v3, v2}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 345
    .line 346
    .line 347
    :cond_5
    const-string v2, "CameraPresencePrvdr"

    .line 348
    .line 349
    invoke-static {v2, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 350
    .line 351
    .line 352
    move-object v2, p0

    .line 353
    check-cast v2, Laqk;

    .line 354
    .line 355
    iget-object v2, v2, Laqk;->g:Ljava/util/List;

    .line 356
    .line 357
    check-cast p0, Laqk;

    .line 358
    .line 359
    invoke-virtual {p0, v1, v2}, Laqk;->d(ILjava/util/List;)V
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_3

    .line 360
    .line 361
    .line 362
    monitor-exit v0

    .line 363
    goto :goto_6

    .line 364
    :catchall_3
    move-exception p0

    .line 365
    monitor-exit v0

    .line 366
    throw p0

    .line 367
    :pswitch_f
    iget-object p0, p0, Laos;->a:Ljava/lang/Object;

    .line 368
    .line 369
    check-cast p0, Lapa;

    .line 370
    .line 371
    iput-object v3, p0, Lapa;->c:Laox;

    .line 372
    .line 373
    invoke-virtual {p0}, Lapa;->b()V

    .line 374
    .line 375
    .line 376
    goto :goto_6

    .line 377
    :pswitch_10
    iget-object p0, p0, Laos;->a:Ljava/lang/Object;

    .line 378
    .line 379
    check-cast p0, Lapa;

    .line 380
    .line 381
    invoke-virtual {p0}, Lapa;->b()V

    .line 382
    .line 383
    .line 384
    goto :goto_6

    .line 385
    :pswitch_11
    new-instance v0, Ljava/lang/StringBuilder;

    .line 386
    .line 387
    const-string v1, "onPostviewBitmapAvailable: request ID = "

    .line 388
    .line 389
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 390
    .line 391
    .line 392
    iget-object p0, p0, Laos;->a:Ljava/lang/Object;

    .line 393
    .line 394
    check-cast p0, Laow;

    .line 395
    .line 396
    iget v1, p0, Laow;->a:I

    .line 397
    .line 398
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 399
    .line 400
    .line 401
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 402
    .line 403
    .line 404
    move-result-object v0

    .line 405
    const-string v1, "ProcessingRequest"

    .line 406
    .line 407
    invoke-static {v1, v0}, Lamq;->c(Ljava/lang/String;Ljava/lang/String;)V

    .line 408
    .line 409
    .line 410
    invoke-static {}, Laus;->h()V

    .line 411
    .line 412
    .line 413
    iget-object p0, p0, Laow;->l:Laox;

    .line 414
    .line 415
    iget-boolean p0, p0, Laox;->e:Z

    .line 416
    .line 417
    if-nez p0, :cond_6

    .line 418
    .line 419
    throw v3

    .line 420
    :pswitch_12
    iget-object p0, p0, Laos;->a:Ljava/lang/Object;

    .line 421
    .line 422
    check-cast p0, Laoh;

    .line 423
    .line 424
    iget-object p0, p0, Laoh;->a:Laaqb;

    .line 425
    .line 426
    iget-object p0, p0, Laaqb;->g:Ljava/lang/Object;

    .line 427
    .line 428
    if-eqz p0, :cond_6

    .line 429
    .line 430
    const-string v0, "ProcessingRequest"

    .line 431
    .line 432
    invoke-static {v0, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 433
    .line 434
    .line 435
    check-cast p0, Laow;

    .line 436
    .line 437
    iget-object p0, p0, Laow;->l:Laox;

    .line 438
    .line 439
    invoke-virtual {p0}, Laox;->e()V

    .line 440
    .line 441
    .line 442
    goto :goto_6

    .line 443
    :pswitch_13
    new-instance v0, Ljava/lang/StringBuilder;

    .line 444
    .line 445
    const-string v1, "onFinalResult(OutputFileResults): request ID = "

    .line 446
    .line 447
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 448
    .line 449
    .line 450
    iget-object p0, p0, Laos;->a:Ljava/lang/Object;

    .line 451
    .line 452
    check-cast p0, Laow;

    .line 453
    .line 454
    iget v1, p0, Laow;->a:I

    .line 455
    .line 456
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 457
    .line 458
    .line 459
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 460
    .line 461
    .line 462
    move-result-object v0

    .line 463
    const-string v1, "ProcessingRequest"

    .line 464
    .line 465
    invoke-static {v1, v0}, Lamq;->c(Ljava/lang/String;Ljava/lang/String;)V

    .line 466
    .line 467
    .line 468
    invoke-static {}, Laus;->h()V

    .line 469
    .line 470
    .line 471
    iget-object p0, p0, Laow;->l:Laox;

    .line 472
    .line 473
    iget-boolean v0, p0, Laox;->e:Z

    .line 474
    .line 475
    if-nez v0, :cond_6

    .line 476
    .line 477
    invoke-virtual {p0}, Laox;->c()V

    .line 478
    .line 479
    .line 480
    invoke-virtual {p0}, Laox;->d()V

    .line 481
    .line 482
    .line 483
    throw v3

    .line 484
    :cond_6
    :goto_6
    return-void

    .line 485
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
