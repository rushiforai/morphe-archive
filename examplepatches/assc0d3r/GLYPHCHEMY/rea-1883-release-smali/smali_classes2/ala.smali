.class public final Lala;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/lang/Object;

.field public static final b:Landroid/util/SparseArray;


# instance fields
.field public final c:Laqo;

.field public final d:Ljava/lang/Object;

.field public final e:Lalb;

.field public final f:Ljava/util/concurrent/Executor;

.field public final g:Landroid/os/Handler;

.field public final h:Landroid/os/HandlerThread;

.field public i:Lato;

.field public j:Lavp;

.field public final k:Lanb;

.field public final l:Lycb;

.field public final m:Laqk;

.field public final n:Lacth;

.field public o:Lycb;

.field public final p:Ljava/lang/Integer;

.field public q:I

.field public r:Lpe;

.field public s:Lpo;

.field public t:Laxn;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Ljava/lang/Object;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lala;->a:Ljava/lang/Object;

    .line 7
    .line 8
    new-instance v0, Landroid/util/SparseArray;

    .line 9
    .line 10
    invoke-direct {v0}, Landroid/util/SparseArray;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v0, Lala;->b:Landroid/util/SparseArray;

    .line 14
    .line 15
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 10

    .line 1
    new-instance v0, Lasj;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance v1, Laqo;

    .line 10
    .line 11
    invoke-direct {v1}, Laqo;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object v1, p0, Lala;->c:Laqo;

    .line 15
    .line 16
    new-instance v1, Ljava/lang/Object;

    .line 17
    .line 18
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 19
    .line 20
    .line 21
    iput-object v1, p0, Lala;->d:Ljava/lang/Object;

    .line 22
    .line 23
    const/4 v1, 0x1

    .line 24
    iput v1, p0, Lala;->q:I

    .line 25
    .line 26
    const/4 v2, 0x0

    .line 27
    invoke-static {v2}, Laus;->o(Ljava/lang/Object;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    iput-object v3, p0, Lala;->o:Lycb;

    .line 32
    .line 33
    invoke-static {p1}, Latu;->b(Landroid/content/Context;)Landroid/content/Context;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    invoke-static {p1}, Lala;->f(Landroid/content/Context;)Landroidx/camera/camera2/Camera2Config$DefaultProvider;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    if-eqz p1, :cond_c

    .line 42
    .line 43
    invoke-virtual {p1}, Landroidx/camera/camera2/Camera2Config$DefaultProvider;->getCameraXConfig()Lalb;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    iput-object p1, p0, Lala;->e:Lalb;

    .line 48
    .line 49
    iget-object p1, p1, Lalb;->n:Lasc;

    .line 50
    .line 51
    sget-object v4, Lalb;->j:Laqw;

    .line 52
    .line 53
    invoke-virtual {p1, v4, v2}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    check-cast p1, Lasf;

    .line 58
    .line 59
    const/4 v4, 0x3

    .line 60
    if-eqz p1, :cond_0

    .line 61
    .line 62
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    const-string v0, "CameraX"

    .line 69
    .line 70
    invoke-static {v0, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 71
    .line 72
    .line 73
    goto :goto_0

    .line 74
    :cond_0
    invoke-interface {v0, v3}, Loo;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    const-string v0, "CameraX"

    .line 82
    .line 83
    invoke-static {v0, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 84
    .line 85
    .line 86
    :goto_0
    if-nez p1, :cond_1

    .line 87
    .line 88
    sget-object p1, Lash;->a:Lasf;

    .line 89
    .line 90
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    const-string v0, "CameraX"

    .line 94
    .line 95
    invoke-static {v0, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 96
    .line 97
    .line 98
    :cond_1
    sget-object v0, Lash;->b:Lash;

    .line 99
    .line 100
    iget-object v0, v0, Lash;->c:Lasy;

    .line 101
    .line 102
    iget-object v5, v0, Lasy;->a:Ljava/lang/Object;

    .line 103
    .line 104
    monitor-enter v5

    .line 105
    :try_start_0
    iget-object v6, v0, Lasy;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 106
    .line 107
    invoke-virtual {v6, p1}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v6

    .line 111
    invoke-static {v6, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 112
    .line 113
    .line 114
    move-result p1

    .line 115
    const/4 v6, 0x0

    .line 116
    if-eqz p1, :cond_2

    .line 117
    .line 118
    monitor-exit v5

    .line 119
    goto :goto_2

    .line 120
    :cond_2
    iget p1, v0, Lasy;->c:I

    .line 121
    .line 122
    add-int/2addr p1, v1

    .line 123
    iput p1, v0, Lasy;->c:I

    .line 124
    .line 125
    iget-boolean v7, v0, Lasy;->d:Z

    .line 126
    .line 127
    if-eqz v7, :cond_3

    .line 128
    .line 129
    monitor-exit v5

    .line 130
    goto :goto_2

    .line 131
    :cond_3
    iput-boolean v1, v0, Lasy;->d:Z

    .line 132
    .line 133
    iget-object v7, v0, Lasy;->f:Ljava/util/concurrent/CopyOnWriteArraySet;

    .line 134
    .line 135
    invoke-virtual {v7}, Ljava/util/concurrent/CopyOnWriteArraySet;->iterator()Ljava/util/Iterator;

    .line 136
    .line 137
    .line 138
    move-result-object v7

    .line 139
    monitor-exit v5
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 140
    :goto_1
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 141
    .line 142
    .line 143
    move-result v5

    .line 144
    if-eqz v5, :cond_4

    .line 145
    .line 146
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    move-result-object v5

    .line 150
    check-cast v5, Lasx;

    .line 151
    .line 152
    invoke-virtual {v5, p1}, Lasx;->a(I)V

    .line 153
    .line 154
    .line 155
    goto/16 :goto_9

    .line 156
    .line 157
    :cond_4
    iget-object v7, v0, Lasy;->a:Ljava/lang/Object;

    .line 158
    .line 159
    monitor-enter v7

    .line 160
    :try_start_1
    iget v5, v0, Lasy;->c:I

    .line 161
    .line 162
    if-ne v5, p1, :cond_b

    .line 163
    .line 164
    iput-boolean v6, v0, Lasy;->d:Z

    .line 165
    .line 166
    monitor-exit v7
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 167
    :goto_2
    iget-object p1, p0, Lala;->e:Lalb;

    .line 168
    .line 169
    iget-object p1, p1, Lalb;->n:Lasc;

    .line 170
    .line 171
    sget-object v0, Lalb;->d:Laqw;

    .line 172
    .line 173
    invoke-virtual {p1, v0, v2}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    move-result-object p1

    .line 177
    check-cast p1, Ljava/util/concurrent/Executor;

    .line 178
    .line 179
    iget-object v0, p0, Lala;->e:Lalb;

    .line 180
    .line 181
    iget-object v0, v0, Lalb;->n:Lasc;

    .line 182
    .line 183
    sget-object v5, Lalb;->e:Laqw;

    .line 184
    .line 185
    invoke-virtual {v0, v5, v2}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    move-result-object v0

    .line 189
    check-cast v0, Landroid/os/Handler;

    .line 190
    .line 191
    if-nez p1, :cond_5

    .line 192
    .line 193
    new-instance p1, Lako;

    .line 194
    .line 195
    invoke-direct {p1}, Lako;-><init>()V

    .line 196
    .line 197
    .line 198
    :cond_5
    iput-object p1, p0, Lala;->f:Ljava/util/concurrent/Executor;

    .line 199
    .line 200
    if-nez v0, :cond_6

    .line 201
    .line 202
    new-instance v0, Landroid/os/HandlerThread;

    .line 203
    .line 204
    const-string v5, "CameraX-scheduler"

    .line 205
    .line 206
    const/16 v7, 0xa

    .line 207
    .line 208
    invoke-direct {v0, v5, v7}, Landroid/os/HandlerThread;-><init>(Ljava/lang/String;I)V

    .line 209
    .line 210
    .line 211
    iput-object v0, p0, Lala;->h:Landroid/os/HandlerThread;

    .line 212
    .line 213
    invoke-virtual {v0}, Landroid/os/HandlerThread;->start()V

    .line 214
    .line 215
    .line 216
    invoke-virtual {v0}, Landroid/os/HandlerThread;->getLooper()Landroid/os/Looper;

    .line 217
    .line 218
    .line 219
    move-result-object v0

    .line 220
    invoke-static {v0}, Lbou;->p(Landroid/os/Looper;)Landroid/os/Handler;

    .line 221
    .line 222
    .line 223
    move-result-object v0

    .line 224
    iput-object v0, p0, Lala;->g:Landroid/os/Handler;

    .line 225
    .line 226
    goto :goto_3

    .line 227
    :cond_6
    iput-object v2, p0, Lala;->h:Landroid/os/HandlerThread;

    .line 228
    .line 229
    iput-object v0, p0, Lala;->g:Landroid/os/Handler;

    .line 230
    .line 231
    :goto_3
    iget-object v5, p0, Lala;->e:Lalb;

    .line 232
    .line 233
    sget-object v7, Lalb;->f:Laqw;

    .line 234
    .line 235
    invoke-static {v5, v7, v2}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 236
    .line 237
    .line 238
    move-result-object v2

    .line 239
    check-cast v2, Ljava/lang/Integer;

    .line 240
    .line 241
    iput-object v2, p0, Lala;->p:Ljava/lang/Integer;

    .line 242
    .line 243
    sget-object v5, Lala;->a:Ljava/lang/Object;

    .line 244
    .line 245
    monitor-enter v5

    .line 246
    if-nez v2, :cond_7

    .line 247
    .line 248
    :try_start_2
    monitor-exit v5

    .line 249
    goto :goto_5

    .line 250
    :cond_7
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 251
    .line 252
    .line 253
    move-result v7

    .line 254
    const-string v8, "minLogLevel"

    .line 255
    .line 256
    const/4 v9, 0x6

    .line 257
    invoke-static {v7, v4, v9, v8}, Lbou;->j(IIILjava/lang/String;)V

    .line 258
    .line 259
    .line 260
    sget-object v4, Lala;->b:Landroid/util/SparseArray;

    .line 261
    .line 262
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 263
    .line 264
    .line 265
    move-result v7

    .line 266
    invoke-virtual {v4, v7}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 267
    .line 268
    .line 269
    move-result-object v7

    .line 270
    if-eqz v7, :cond_8

    .line 271
    .line 272
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 273
    .line 274
    .line 275
    move-result v7

    .line 276
    invoke-virtual {v4, v7}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 277
    .line 278
    .line 279
    move-result-object v7

    .line 280
    check-cast v7, Ljava/lang/Integer;

    .line 281
    .line 282
    invoke-virtual {v7}, Ljava/lang/Integer;->intValue()I

    .line 283
    .line 284
    .line 285
    move-result v7

    .line 286
    add-int/2addr v7, v1

    .line 287
    goto :goto_4

    .line 288
    :cond_8
    move v7, v1

    .line 289
    :goto_4
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 290
    .line 291
    .line 292
    move-result v2

    .line 293
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 294
    .line 295
    .line 296
    move-result-object v7

    .line 297
    invoke-virtual {v4, v2, v7}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 298
    .line 299
    .line 300
    invoke-static {}, Lala;->c()V

    .line 301
    .line 302
    .line 303
    monitor-exit v5
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 304
    :goto_5
    iget-object v2, p0, Lala;->e:Lalb;

    .line 305
    .line 306
    iget-object v2, v2, Lalb;->n:Lasc;

    .line 307
    .line 308
    sget-object v4, Lalb;->i:Laqw;

    .line 309
    .line 310
    sget-object v5, Lanb;->a:Lanb;

    .line 311
    .line 312
    invoke-virtual {v2, v4, v5}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 313
    .line 314
    .line 315
    move-result-object v2

    .line 316
    check-cast v2, Lanb;

    .line 317
    .line 318
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 319
    .line 320
    .line 321
    move-result-object v2

    .line 322
    check-cast v2, Lanb;

    .line 323
    .line 324
    invoke-interface {v2}, Lanb;->b()V

    .line 325
    .line 326
    .line 327
    instance-of v4, v2, Lasm;

    .line 328
    .line 329
    if-eqz v4, :cond_9

    .line 330
    .line 331
    check-cast v2, Lasm;

    .line 332
    .line 333
    invoke-interface {v2}, Lasm;->c()Lanb;

    .line 334
    .line 335
    .line 336
    move-result-object v2

    .line 337
    goto :goto_6

    .line 338
    :cond_9
    new-instance v4, Lath;

    .line 339
    .line 340
    invoke-direct {v4, v2}, Lath;-><init>(Lanb;)V

    .line 341
    .line 342
    .line 343
    move-object v2, v4

    .line 344
    :goto_6
    iput-object v2, p0, Lala;->k:Lanb;

    .line 345
    .line 346
    new-instance v2, Laqk;

    .line 347
    .line 348
    new-instance v4, Lauo;

    .line 349
    .line 350
    invoke-direct {v4, v0}, Lauo;-><init>(Landroid/os/Handler;)V

    .line 351
    .line 352
    .line 353
    invoke-direct {v2, p1, v4}, Laqk;-><init>(Ljava/util/concurrent/Executor;Ljava/util/concurrent/ScheduledExecutorService;)V

    .line 354
    .line 355
    .line 356
    iput-object v2, p0, Lala;->m:Laqk;

    .line 357
    .line 358
    new-instance p1, Lacy;

    .line 359
    .line 360
    const/16 v0, 0x9

    .line 361
    .line 362
    invoke-direct {p1, v3, v0}, Lacy;-><init>(Ljava/lang/Object;I)V

    .line 363
    .line 364
    .line 365
    new-instance v0, Lacto;

    .line 366
    .line 367
    invoke-direct {v0, p1}, Lacto;-><init>(Lacxh;)V

    .line 368
    .line 369
    .line 370
    iput-object v0, p0, Lala;->n:Lacth;

    .line 371
    .line 372
    iget-object p1, p0, Lala;->d:Ljava/lang/Object;

    .line 373
    .line 374
    monitor-enter p1

    .line 375
    :try_start_3
    iget v0, p0, Lala;->q:I

    .line 376
    .line 377
    if-eq v0, v1, :cond_a

    .line 378
    .line 379
    move v1, v6

    .line 380
    :cond_a
    const-string v0, "CameraX.initInternal() should only be called once per instance"

    .line 381
    .line 382
    invoke-static {v1, v0}, Lbou;->i(ZLjava/lang/String;)V

    .line 383
    .line 384
    .line 385
    const/4 v0, 0x2

    .line 386
    iput v0, p0, Lala;->q:I

    .line 387
    .line 388
    new-instance v1, Lpx;

    .line 389
    .line 390
    invoke-direct {v1, p0, v3, v0}, Lpx;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 391
    .line 392
    .line 393
    invoke-static {v1}, Lbou;->C(Lbdk;)Lycb;

    .line 394
    .line 395
    .line 396
    move-result-object v0

    .line 397
    monitor-exit p1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 398
    iput-object v0, p0, Lala;->l:Lycb;

    .line 399
    .line 400
    return-void

    .line 401
    :goto_7
    :try_start_4
    monitor-exit p1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 402
    throw p0

    .line 403
    :catchall_0
    move-exception p0

    .line 404
    goto :goto_7

    .line 405
    :goto_8
    :try_start_5
    monitor-exit v5
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 406
    throw p0

    .line 407
    :catchall_1
    move-exception p0

    .line 408
    goto :goto_8

    .line 409
    :cond_b
    :try_start_6
    iget-object p1, v0, Lasy;->f:Ljava/util/concurrent/CopyOnWriteArraySet;

    .line 410
    .line 411
    invoke-virtual {p1}, Ljava/util/concurrent/CopyOnWriteArraySet;->iterator()Ljava/util/Iterator;

    .line 412
    .line 413
    .line 414
    move-result-object p1

    .line 415
    iget v5, v0, Lasy;->c:I

    .line 416
    .line 417
    monitor-exit v7

    .line 418
    move-object v7, p1

    .line 419
    move p1, v5

    .line 420
    :goto_9
    goto/16 :goto_1

    .line 421
    .line 422
    :goto_a
    monitor-exit v7
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 423
    throw p0

    .line 424
    :catchall_2
    move-exception p0

    .line 425
    goto :goto_a

    .line 426
    :goto_b
    :try_start_7
    monitor-exit v5
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 427
    throw p0

    .line 428
    :catchall_3
    move-exception p0

    .line 429
    goto :goto_b

    .line 430
    :cond_c
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 431
    .line 432
    const-string p1, "CameraX is not configured properly. The most likely cause is you did not include a default implementation in your build such as \'camera-camera2\'."

    .line 433
    .line 434
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 435
    .line 436
    .line 437
    throw p0
.end method

.method public static c()V
    .locals 3

    .line 1
    sget-object v0, Lala;->b:Landroid/util/SparseArray;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/util/SparseArray;->size()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x3

    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    sput v2, Lamq;->a:I

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-virtual {v0, v2}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    if-eqz v1, :cond_1

    .line 18
    .line 19
    sput v2, Lamq;->a:I

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_1
    const/4 v1, 0x4

    .line 23
    invoke-virtual {v0, v1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    if-eqz v2, :cond_2

    .line 28
    .line 29
    sput v1, Lamq;->a:I

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_2
    const/4 v1, 0x5

    .line 33
    invoke-virtual {v0, v1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    if-eqz v2, :cond_3

    .line 38
    .line 39
    sput v1, Lamq;->a:I

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_3
    const/4 v1, 0x6

    .line 43
    invoke-virtual {v0, v1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    if-eqz v0, :cond_4

    .line 48
    .line 49
    sput v1, Lamq;->a:I

    .line 50
    .line 51
    :cond_4
    :goto_0
    return-void
.end method

.method public static final e(Laql;)V
    .locals 1

    .line 1
    invoke-static {}, Lcii;->y()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    iget p0, p0, Laql;->a:I

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, -0x1

    .line 13
    :goto_0
    const-string v0, "CX:CameraProvider-RetryStatus"

    .line 14
    .line 15
    invoke-static {v0, p0}, Lcii;->x(Ljava/lang/String;I)V

    .line 16
    .line 17
    .line 18
    :cond_1
    return-void
.end method

.method private static f(Landroid/content/Context;)Landroidx/camera/camera2/Camera2Config$DefaultProvider;
    .locals 5

    .line 1
    const-string v0, "CameraX"

    .line 2
    .line 3
    sget v1, Latu;->a:I

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    :goto_0
    instance-of v2, v1, Landroid/content/ContextWrapper;

    .line 10
    .line 11
    if-eqz v2, :cond_1

    .line 12
    .line 13
    instance-of v2, v1, Landroid/app/Application;

    .line 14
    .line 15
    if-eqz v2, :cond_0

    .line 16
    .line 17
    check-cast v1, Landroid/app/Application;

    .line 18
    .line 19
    goto :goto_1

    .line 20
    :cond_0
    check-cast v1, Landroid/content/ContextWrapper;

    .line 21
    .line 22
    invoke-virtual {v1}, Landroid/content/ContextWrapper;->getBaseContext()Landroid/content/Context;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    goto :goto_0

    .line 27
    :cond_1
    :goto_1
    const/4 v1, 0x0

    .line 28
    :try_start_0
    invoke-static {p0}, Latu;->b(Landroid/content/Context;)Landroid/content/Context;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    new-instance v3, Landroid/content/ComponentName;

    .line 37
    .line 38
    const-class v4, Landroidx/camera/core/impl/MetadataHolderService;

    .line 39
    .line 40
    invoke-direct {v3, p0, v4}, Landroid/content/ComponentName;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 41
    .line 42
    .line 43
    const/16 p0, 0x280

    .line 44
    .line 45
    invoke-virtual {v2, v3, p0}, Landroid/content/pm/PackageManager;->getServiceInfo(Landroid/content/ComponentName;I)Landroid/content/pm/ServiceInfo;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    iget-object v2, p0, Landroid/content/pm/ServiceInfo;->metaData:Landroid/os/Bundle;

    .line 50
    .line 51
    if-eqz v2, :cond_2

    .line 52
    .line 53
    iget-object p0, p0, Landroid/content/pm/ServiceInfo;->metaData:Landroid/os/Bundle;

    .line 54
    .line 55
    const-string v2, "androidx.camera.core.impl.MetadataHolderService.DEFAULT_CONFIG_PROVIDER"

    .line 56
    .line 57
    invoke-virtual {p0, v2}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    goto :goto_2

    .line 62
    :cond_2
    move-object p0, v1

    .line 63
    :goto_2
    if-nez p0, :cond_3

    .line 64
    .line 65
    const-string p0, "No default CameraXConfig.Provider specified in meta-data. The most likely cause is you did not include a default implementation in your build such as \'camera-camera2\'."

    .line 66
    .line 67
    invoke-static {v0, p0}, Lamq;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    goto :goto_4

    .line 71
    :cond_3
    invoke-static {p0}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    invoke-virtual {p0, v1}, Ljava/lang/Class;->getDeclaredConstructor([Ljava/lang/Class;)Ljava/lang/reflect/Constructor;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    invoke-virtual {p0, v1}, Ljava/lang/reflect/Constructor;->newInstance([Ljava/lang/Object;)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    check-cast p0, Landroidx/camera/camera2/Camera2Config$DefaultProvider;
    :try_end_0
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_0 .. :try_end_0} :catch_6
    .catch Ljava/lang/ClassNotFoundException; {:try_start_0 .. :try_end_0} :catch_5
    .catch Ljava/lang/InstantiationException; {:try_start_0 .. :try_end_0} :catch_4
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/lang/NoSuchMethodException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/IllegalAccessException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/NullPointerException; {:try_start_0 .. :try_end_0} :catch_0

    .line 84
    .line 85
    move-object v1, p0

    .line 86
    goto :goto_4

    .line 87
    :catch_0
    move-exception p0

    .line 88
    goto :goto_3

    .line 89
    :catch_1
    move-exception p0

    .line 90
    goto :goto_3

    .line 91
    :catch_2
    move-exception p0

    .line 92
    goto :goto_3

    .line 93
    :catch_3
    move-exception p0

    .line 94
    goto :goto_3

    .line 95
    :catch_4
    move-exception p0

    .line 96
    goto :goto_3

    .line 97
    :catch_5
    move-exception p0

    .line 98
    goto :goto_3

    .line 99
    :catch_6
    move-exception p0

    .line 100
    :goto_3
    const-string v2, "Failed to retrieve default CameraXConfig.Provider from meta-data"

    .line 101
    .line 102
    invoke-static {v0, v2, p0}, Lamq;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 103
    .line 104
    .line 105
    :goto_4
    return-object v1
.end method


# virtual methods
.method public final a(Ljava/util/concurrent/Executor;JILandroid/content/Context;Lbdi;)V
    .locals 8

    .line 1
    new-instance v0, Laky;

    .line 2
    .line 3
    move-object v1, p0

    .line 4
    move-object v3, p1

    .line 5
    move-wide v6, p2

    .line 6
    move v4, p4

    .line 7
    move-object v2, p5

    .line 8
    move-object v5, p6

    .line 9
    invoke-direct/range {v0 .. v7}, Laky;-><init>(Lala;Landroid/content/Context;Ljava/util/concurrent/Executor;ILbdi;J)V

    .line 10
    .line 11
    .line 12
    invoke-interface {v3, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Lala;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    const/4 v1, 0x4

    .line 5
    :try_start_0
    iput v1, p0, Lala;->q:I

    .line 6
    .line 7
    monitor-exit v0

    .line 8
    return-void

    .line 9
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 10
    throw p0

    .line 11
    :catchall_0
    move-exception p0

    .line 12
    goto :goto_0
.end method

.method public final d()Lpe;
    .locals 1

    .line 1
    iget-object p0, p0, Lala;->r:Lpe;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    return-object p0

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 7
    .line 8
    const-string v0, "CameraX not initialized yet."

    .line 9
    .line 10
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method
