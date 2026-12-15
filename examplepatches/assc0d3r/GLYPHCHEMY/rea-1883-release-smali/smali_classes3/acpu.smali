.class final Lacpu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field final synthetic a:Ljava/util/concurrent/CountDownLatch;

.field final synthetic b:Ljava/util/concurrent/CyclicBarrier;

.field final synthetic c:Lacpe;

.field final synthetic d:Ljava/util/concurrent/CountDownLatch;

.field final synthetic e:Lacpx;


# direct methods
.method public constructor <init>(Lacpx;Ljava/util/concurrent/CountDownLatch;Ljava/util/concurrent/CyclicBarrier;Lacpe;Ljava/util/concurrent/CountDownLatch;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lacpu;->a:Ljava/util/concurrent/CountDownLatch;

    .line 2
    .line 3
    iput-object p3, p0, Lacpu;->b:Ljava/util/concurrent/CyclicBarrier;

    .line 4
    .line 5
    iput-object p4, p0, Lacpu;->c:Lacpe;

    .line 6
    .line 7
    iput-object p5, p0, Lacpu;->d:Ljava/util/concurrent/CountDownLatch;

    .line 8
    .line 9
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    iput-object p1, p0, Lacpu;->e:Lacpx;

    .line 13
    .line 14
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 15
    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 24

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    const-string v0, "Unsupported SocketAddress implementation "

    .line 4
    .line 5
    new-instance v2, Lacpt;

    .line 6
    .line 7
    invoke-direct {v2, v1}, Lacpt;-><init>(Lacpu;)V

    .line 8
    .line 9
    .line 10
    invoke-static {v2}, Laegz;->o(Laeao;)Ladzi;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    const/4 v3, 0x0

    .line 15
    :try_start_0
    iget-object v4, v1, Lacpu;->a:Ljava/util/concurrent/CountDownLatch;

    .line 16
    .line 17
    invoke-virtual {v4}, Ljava/util/concurrent/CountDownLatch;->await()V

    .line 18
    .line 19
    .line 20
    iget-object v4, v1, Lacpu;->b:Ljava/util/concurrent/CyclicBarrier;

    .line 21
    .line 22
    sget-object v5, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 23
    .line 24
    const-wide/16 v6, 0x3e8

    .line 25
    .line 26
    invoke-virtual {v4, v6, v7, v5}, Ljava/util/concurrent/CyclicBarrier;->await(JLjava/util/concurrent/TimeUnit;)I
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_0 .. :try_end_0} :catch_0
    .catch Ljava/util/concurrent/BrokenBarrierException; {:try_start_0 .. :try_end_0} :catch_0
    .catch Lacdh; {:try_start_0 .. :try_end_0} :catch_10
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_f
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :catch_0
    :try_start_1
    iget-object v0, v1, Lacpu;->e:Lacpx;

    .line 31
    .line 32
    sget-object v4, Lacqx;->g:Lacqx;

    .line 33
    .line 34
    sget-object v5, Lacdg;->l:Lacdg;

    .line 35
    .line 36
    const-string v6, "Timed out waiting for second handshake thread. The transport executor pool may have run out of threads"

    .line 37
    .line 38
    invoke-virtual {v5, v6}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 39
    .line 40
    .line 41
    move-result-object v5

    .line 42
    invoke-virtual {v0, v3, v4, v5}, Lacpx;->m(ILacqx;Lacdg;)V

    .line 43
    .line 44
    .line 45
    goto/16 :goto_24

    .line 46
    .line 47
    :catch_1
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 48
    .line 49
    .line 50
    move-result-object v4

    .line 51
    invoke-virtual {v4}, Ljava/lang/Thread;->interrupt()V

    .line 52
    .line 53
    .line 54
    :goto_0
    iget-object v4, v1, Lacpu;->e:Lacpx;

    .line 55
    .line 56
    iget-object v5, v4, Lacpx;->K:Lacac;

    .line 57
    .line 58
    const/4 v8, 0x1

    .line 59
    if-nez v5, :cond_0

    .line 60
    .line 61
    iget-object v0, v4, Lacpx;->v:Ljavax/net/SocketFactory;

    .line 62
    .line 63
    iget-object v5, v4, Lacpx;->e:Ljava/net/InetSocketAddress;

    .line 64
    .line 65
    invoke-virtual {v5}, Ljava/net/InetSocketAddress;->getAddress()Ljava/net/InetAddress;

    .line 66
    .line 67
    .line 68
    move-result-object v9

    .line 69
    invoke-virtual {v5}, Ljava/net/InetSocketAddress;->getPort()I

    .line 70
    .line 71
    .line 72
    move-result v5

    .line 73
    invoke-virtual {v0, v9, v5}, Ljavax/net/SocketFactory;->createSocket(Ljava/net/InetAddress;I)Ljava/net/Socket;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    iput-object v0, v4, Lacpx;->c:Ljava/net/Socket;

    .line 78
    .line 79
    move-object/from16 v21, v2

    .line 80
    .line 81
    goto/16 :goto_11

    .line 82
    .line 83
    :cond_0
    iget-object v9, v5, Lacac;->a:Ljava/net/SocketAddress;

    .line 84
    .line 85
    instance-of v10, v9, Ljava/net/InetSocketAddress;

    .line 86
    .line 87
    if-eqz v10, :cond_35

    .line 88
    .line 89
    iget-object v0, v5, Lacac;->b:Ljava/net/InetSocketAddress;

    .line 90
    .line 91
    iget-object v10, v5, Lacac;->c:Ljava/lang/String;

    .line 92
    .line 93
    iget-object v5, v5, Lacac;->d:Ljava/lang/String;
    :try_end_1
    .catch Lacdh; {:try_start_1 .. :try_end_1} :catch_10
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_f
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 94
    .line 95
    :try_start_2
    move-object v11, v9

    .line 96
    check-cast v11, Ljava/net/InetSocketAddress;

    .line 97
    .line 98
    invoke-virtual {v11}, Ljava/net/InetSocketAddress;->getAddress()Ljava/net/InetAddress;

    .line 99
    .line 100
    .line 101
    move-result-object v11

    .line 102
    if-eqz v11, :cond_1

    .line 103
    .line 104
    iget-object v11, v4, Lacpx;->v:Ljavax/net/SocketFactory;

    .line 105
    .line 106
    move-object v12, v9

    .line 107
    check-cast v12, Ljava/net/InetSocketAddress;

    .line 108
    .line 109
    invoke-virtual {v12}, Ljava/net/InetSocketAddress;->getAddress()Ljava/net/InetAddress;

    .line 110
    .line 111
    .line 112
    move-result-object v12

    .line 113
    check-cast v9, Ljava/net/InetSocketAddress;

    .line 114
    .line 115
    invoke-virtual {v9}, Ljava/net/InetSocketAddress;->getPort()I

    .line 116
    .line 117
    .line 118
    move-result v9

    .line 119
    invoke-virtual {v11, v12, v9}, Ljavax/net/SocketFactory;->createSocket(Ljava/net/InetAddress;I)Ljava/net/Socket;

    .line 120
    .line 121
    .line 122
    move-result-object v9

    .line 123
    goto :goto_1

    .line 124
    :cond_1
    iget-object v11, v4, Lacpx;->v:Ljavax/net/SocketFactory;

    .line 125
    .line 126
    move-object v12, v9

    .line 127
    check-cast v12, Ljava/net/InetSocketAddress;

    .line 128
    .line 129
    invoke-virtual {v12}, Ljava/net/InetSocketAddress;->getHostName()Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object v12

    .line 133
    check-cast v9, Ljava/net/InetSocketAddress;

    .line 134
    .line 135
    invoke-virtual {v9}, Ljava/net/InetSocketAddress;->getPort()I

    .line 136
    .line 137
    .line 138
    move-result v9

    .line 139
    invoke-virtual {v11, v12, v9}, Ljavax/net/SocketFactory;->createSocket(Ljava/lang/String;I)Ljava/net/Socket;

    .line 140
    .line 141
    .line 142
    move-result-object v9
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_c
    .catch Lacdh; {:try_start_2 .. :try_end_2} :catch_10
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_f
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 143
    :goto_1
    :try_start_3
    invoke-virtual {v9, v8}, Ljava/net/Socket;->setTcpNoDelay(Z)V

    .line 144
    .line 145
    .line 146
    iget v11, v4, Lacpx;->L:I

    .line 147
    .line 148
    invoke-virtual {v9, v11}, Ljava/net/Socket;->setSoTimeout(I)V

    .line 149
    .line 150
    .line 151
    invoke-static {v9}, Ladzx;->d(Ljava/net/Socket;)Laeao;

    .line 152
    .line 153
    .line 154
    move-result-object v11

    .line 155
    invoke-static {v9}, Ladzx;->a(Ljava/net/Socket;)Laeam;

    .line 156
    .line 157
    .line 158
    move-result-object v12

    .line 159
    invoke-static {v12}, Laegz;->n(Laeam;)Ladzh;

    .line 160
    .line 161
    .line 162
    move-result-object v12

    .line 163
    new-instance v13, Lacrj;

    .line 164
    .line 165
    invoke-direct {v13}, Lacrj;-><init>()V

    .line 166
    .line 167
    .line 168
    const-string v14, "https"

    .line 169
    .line 170
    iput-object v14, v13, Lacrj;->a:Ljava/lang/String;

    .line 171
    .line 172
    invoke-virtual {v0}, Ljava/net/InetSocketAddress;->getHostName()Ljava/lang/String;

    .line 173
    .line 174
    .line 175
    move-result-object v14

    .line 176
    if-eqz v14, :cond_33

    .line 177
    .line 178
    invoke-virtual {v14}, Ljava/lang/String;->length()I

    .line 179
    .line 180
    .line 181
    move-result v15

    .line 182
    move v7, v3

    .line 183
    :goto_2
    if-ge v7, v15, :cond_7

    .line 184
    .line 185
    move/from16 v16, v8

    .line 186
    .line 187
    invoke-virtual {v14, v7}, Ljava/lang/String;->charAt(I)C

    .line 188
    .line 189
    .line 190
    move-result v8

    .line 191
    const/16 v6, 0x25

    .line 192
    .line 193
    if-eq v8, v6, :cond_2

    .line 194
    .line 195
    add-int/lit8 v7, v7, 0x1

    .line 196
    .line 197
    move/from16 v8, v16

    .line 198
    .line 199
    goto :goto_2

    .line 200
    :cond_2
    new-instance v8, Ladzg;

    .line 201
    .line 202
    invoke-direct {v8}, Ljava/lang/Object;-><init>()V

    .line 203
    .line 204
    .line 205
    invoke-virtual {v8, v14, v3, v7}, Ladzg;->S(Ljava/lang/String;II)V

    .line 206
    .line 207
    .line 208
    :goto_3
    if-ge v7, v15, :cond_6

    .line 209
    .line 210
    invoke-virtual {v14, v7}, Ljava/lang/String;->codePointAt(I)I

    .line 211
    .line 212
    .line 213
    move-result v3

    .line 214
    if-ne v3, v6, :cond_5

    .line 215
    .line 216
    add-int/lit8 v3, v7, 0x2

    .line 217
    .line 218
    if-ge v3, v15, :cond_4

    .line 219
    .line 220
    add-int/lit8 v6, v7, 0x1

    .line 221
    .line 222
    invoke-virtual {v14, v6}, Ljava/lang/String;->charAt(I)C

    .line 223
    .line 224
    .line 225
    move-result v6

    .line 226
    invoke-static {v6}, Lacrk;->a(C)I

    .line 227
    .line 228
    .line 229
    move-result v6

    .line 230
    invoke-virtual {v14, v3}, Ljava/lang/String;->charAt(I)C

    .line 231
    .line 232
    .line 233
    move-result v20
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_b
    .catch Lacdh; {:try_start_3 .. :try_end_3} :catch_10
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_f
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 234
    move-object/from16 v21, v2

    .line 235
    .line 236
    :try_start_4
    invoke-static/range {v20 .. v20}, Lacrk;->a(C)I

    .line 237
    .line 238
    .line 239
    move-result v2

    .line 240
    move/from16 v20, v3

    .line 241
    .line 242
    const/4 v3, -0x1

    .line 243
    if-eq v6, v3, :cond_3

    .line 244
    .line 245
    if-eq v2, v3, :cond_3

    .line 246
    .line 247
    shl-int/lit8 v6, v6, 0x4

    .line 248
    .line 249
    add-int/2addr v6, v2

    .line 250
    invoke-virtual {v8, v6}, Ladzg;->N(I)V

    .line 251
    .line 252
    .line 253
    move/from16 v7, v20

    .line 254
    .line 255
    const/16 v3, 0x25

    .line 256
    .line 257
    goto :goto_5

    .line 258
    :cond_3
    const/16 v3, 0x25

    .line 259
    .line 260
    goto :goto_4

    .line 261
    :cond_4
    const/16 v3, 0x25

    .line 262
    .line 263
    :cond_5
    move-object/from16 v21, v2

    .line 264
    .line 265
    :goto_4
    invoke-virtual {v8, v3}, Ladzg;->T(I)V

    .line 266
    .line 267
    .line 268
    :goto_5
    invoke-static {v3}, Ljava/lang/Character;->charCount(I)I

    .line 269
    .line 270
    .line 271
    move-result v2

    .line 272
    add-int/2addr v7, v2

    .line 273
    move-object/from16 v2, v21

    .line 274
    .line 275
    const/16 v6, 0x25

    .line 276
    .line 277
    goto :goto_3

    .line 278
    :cond_6
    move-object/from16 v21, v2

    .line 279
    .line 280
    invoke-virtual {v8}, Ladzg;->p()Ljava/lang/String;

    .line 281
    .line 282
    .line 283
    move-result-object v2

    .line 284
    goto :goto_6

    .line 285
    :cond_7
    move-object/from16 v21, v2

    .line 286
    .line 287
    move v2, v3

    .line 288
    move/from16 v16, v8

    .line 289
    .line 290
    invoke-virtual {v14, v2, v15}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 291
    .line 292
    .line 293
    move-result-object v3

    .line 294
    move-object v2, v3

    .line 295
    :goto_6
    const-string v3, "["

    .line 296
    .line 297
    invoke-virtual {v2, v3}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 298
    .line 299
    .line 300
    move-result v3

    .line 301
    if-eqz v3, :cond_11

    .line 302
    .line 303
    const-string v3, "]"

    .line 304
    .line 305
    invoke-virtual {v2, v3}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 306
    .line 307
    .line 308
    move-result v3

    .line 309
    if-eqz v3, :cond_11

    .line 310
    .line 311
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 312
    .line 313
    .line 314
    move-result v3

    .line 315
    const/16 v17, -0x1

    .line 316
    .line 317
    add-int/lit8 v3, v3, -0x1

    .line 318
    .line 319
    invoke-static {v2, v3}, Lacrj;->b(Ljava/lang/String;I)Ljava/net/InetAddress;

    .line 320
    .line 321
    .line 322
    move-result-object v2

    .line 323
    if-nez v2, :cond_8

    .line 324
    .line 325
    const/4 v2, 0x0

    .line 326
    const/16 v19, 0x8

    .line 327
    .line 328
    goto/16 :goto_c

    .line 329
    .line 330
    :cond_8
    invoke-virtual {v2}, Ljava/net/InetAddress;->getAddress()[B

    .line 331
    .line 332
    .line 333
    move-result-object v2

    .line 334
    array-length v3, v2

    .line 335
    const/16 v8, 0x10

    .line 336
    .line 337
    if-ne v3, v8, :cond_10

    .line 338
    .line 339
    const/4 v3, -0x1

    .line 340
    const/4 v6, 0x0

    .line 341
    const/4 v15, 0x0

    .line 342
    const/16 v19, 0x8

    .line 343
    .line 344
    :goto_7
    array-length v7, v2

    .line 345
    if-ge v15, v7, :cond_b

    .line 346
    .line 347
    move v7, v15

    .line 348
    :goto_8
    if-ge v7, v8, :cond_9

    .line 349
    .line 350
    aget-byte v22, v2, v7

    .line 351
    .line 352
    if-nez v22, :cond_9

    .line 353
    .line 354
    add-int/lit8 v22, v7, 0x1

    .line 355
    .line 356
    aget-byte v22, v2, v22

    .line 357
    .line 358
    if-nez v22, :cond_9

    .line 359
    .line 360
    add-int/lit8 v7, v7, 0x2

    .line 361
    .line 362
    goto :goto_8

    .line 363
    :cond_9
    sub-int v8, v7, v15

    .line 364
    .line 365
    if-le v8, v6, :cond_a

    .line 366
    .line 367
    move v6, v8

    .line 368
    move v3, v15

    .line 369
    :cond_a
    add-int/lit8 v15, v7, 0x2

    .line 370
    .line 371
    const/16 v8, 0x10

    .line 372
    .line 373
    goto :goto_7

    .line 374
    :cond_b
    new-instance v7, Ladzg;

    .line 375
    .line 376
    invoke-direct {v7}, Ljava/lang/Object;-><init>()V

    .line 377
    .line 378
    .line 379
    const/4 v8, 0x0

    .line 380
    :goto_9
    array-length v15, v2

    .line 381
    if-ge v8, v15, :cond_f

    .line 382
    .line 383
    if-ne v8, v3, :cond_d

    .line 384
    .line 385
    const/16 v15, 0x3a

    .line 386
    .line 387
    invoke-virtual {v7, v15}, Ladzg;->N(I)V

    .line 388
    .line 389
    .line 390
    add-int/2addr v8, v6

    .line 391
    move-object/from16 v23, v2

    .line 392
    .line 393
    const/16 v2, 0x10

    .line 394
    .line 395
    if-ne v8, v2, :cond_c

    .line 396
    .line 397
    invoke-virtual {v7, v15}, Ladzg;->N(I)V

    .line 398
    .line 399
    .line 400
    :cond_c
    move/from16 v22, v3

    .line 401
    .line 402
    goto :goto_a

    .line 403
    :cond_d
    move-object/from16 v23, v2

    .line 404
    .line 405
    if-lez v8, :cond_e

    .line 406
    .line 407
    const/16 v15, 0x3a

    .line 408
    .line 409
    invoke-virtual {v7, v15}, Ladzg;->N(I)V

    .line 410
    .line 411
    .line 412
    :cond_e
    aget-byte v15, v23, v8

    .line 413
    .line 414
    and-int/lit16 v15, v15, 0xff

    .line 415
    .line 416
    add-int/lit8 v22, v8, 0x1

    .line 417
    .line 418
    aget-byte v2, v23, v22

    .line 419
    .line 420
    shl-int/lit8 v15, v15, 0x8

    .line 421
    .line 422
    and-int/lit16 v2, v2, 0xff

    .line 423
    .line 424
    or-int/2addr v15, v2

    .line 425
    move/from16 v22, v3

    .line 426
    .line 427
    int-to-long v2, v15

    .line 428
    invoke-virtual {v7, v2, v3}, Ladzg;->V(J)V

    .line 429
    .line 430
    .line 431
    add-int/lit8 v8, v8, 0x2

    .line 432
    .line 433
    :goto_a
    move/from16 v3, v22

    .line 434
    .line 435
    move-object/from16 v2, v23

    .line 436
    .line 437
    goto :goto_9

    .line 438
    :cond_f
    invoke-virtual {v7}, Ladzg;->p()Ljava/lang/String;

    .line 439
    .line 440
    .line 441
    move-result-object v2

    .line 442
    goto :goto_c

    .line 443
    :cond_10
    new-instance v0, Ljava/lang/AssertionError;

    .line 444
    .line 445
    invoke-direct {v0}, Ljava/lang/AssertionError;-><init>()V

    .line 446
    .line 447
    .line 448
    throw v0
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_a
    .catch Lacdh; {:try_start_4 .. :try_end_4} :catch_e
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_d
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 449
    :cond_11
    const/16 v19, 0x8

    .line 450
    .line 451
    :try_start_5
    invoke-static {v2}, Ljava/net/IDN;->toASCII(Ljava/lang/String;)Ljava/lang/String;

    .line 452
    .line 453
    .line 454
    move-result-object v2

    .line 455
    sget-object v3, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 456
    .line 457
    invoke-virtual {v2, v3}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 458
    .line 459
    .line 460
    move-result-object v2

    .line 461
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 462
    .line 463
    .line 464
    move-result v3

    .line 465
    if-nez v3, :cond_12

    .line 466
    .line 467
    const/4 v3, 0x0

    .line 468
    :goto_b
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 469
    .line 470
    .line 471
    move-result v6

    .line 472
    if-ge v3, v6, :cond_13

    .line 473
    .line 474
    invoke-virtual {v2, v3}, Ljava/lang/String;->charAt(I)C

    .line 475
    .line 476
    .line 477
    move-result v6

    .line 478
    const/16 v7, 0x1f

    .line 479
    .line 480
    if-le v6, v7, :cond_12

    .line 481
    .line 482
    const/16 v7, 0x7f

    .line 483
    .line 484
    if-ge v6, v7, :cond_12

    .line 485
    .line 486
    const-string v7, " #%/:?@[\\]"

    .line 487
    .line 488
    invoke-virtual {v7, v6}, Ljava/lang/String;->indexOf(I)I

    .line 489
    .line 490
    .line 491
    move-result v6
    :try_end_5
    .catch Ljava/lang/IllegalArgumentException; {:try_start_5 .. :try_end_5} :catch_2
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_a
    .catch Lacdh; {:try_start_5 .. :try_end_5} :catch_e
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_d
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 492
    const/4 v7, -0x1

    .line 493
    if-ne v6, v7, :cond_12

    .line 494
    .line 495
    add-int/lit8 v3, v3, 0x1

    .line 496
    .line 497
    goto :goto_b

    .line 498
    :catch_2
    :cond_12
    const/4 v2, 0x0

    .line 499
    :cond_13
    :goto_c
    if-eqz v2, :cond_32

    .line 500
    .line 501
    :try_start_6
    iput-object v2, v13, Lacrj;->b:Ljava/lang/String;

    .line 502
    .line 503
    invoke-virtual {v0}, Ljava/net/InetSocketAddress;->getPort()I

    .line 504
    .line 505
    .line 506
    move-result v0

    .line 507
    if-lez v0, :cond_31

    .line 508
    .line 509
    const v2, 0xffff

    .line 510
    .line 511
    .line 512
    if-gt v0, v2, :cond_31

    .line 513
    .line 514
    iput v0, v13, Lacrj;->c:I

    .line 515
    .line 516
    iget-object v0, v13, Lacrj;->a:Ljava/lang/String;

    .line 517
    .line 518
    if-eqz v0, :cond_30

    .line 519
    .line 520
    iget-object v0, v13, Lacrj;->b:Ljava/lang/String;

    .line 521
    .line 522
    if-eqz v0, :cond_2f

    .line 523
    .line 524
    new-instance v0, Lacrk;

    .line 525
    .line 526
    invoke-direct {v0, v13}, Lacrk;-><init>(Lacrj;)V

    .line 527
    .line 528
    .line 529
    new-instance v2, Laaqf;

    .line 530
    .line 531
    invoke-direct {v2}, Laaqf;-><init>()V

    .line 532
    .line 533
    .line 534
    const-string v3, "Host"

    .line 535
    .line 536
    iget-object v6, v0, Lacrk;->a:Ljava/lang/String;

    .line 537
    .line 538
    iget v7, v0, Lacrk;->b:I

    .line 539
    .line 540
    new-instance v8, Ljava/lang/StringBuilder;

    .line 541
    .line 542
    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    .line 543
    .line 544
    .line 545
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 546
    .line 547
    .line 548
    const/16 v15, 0x3a

    .line 549
    .line 550
    invoke-virtual {v8, v15}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 551
    .line 552
    .line 553
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 554
    .line 555
    .line 556
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 557
    .line 558
    .line 559
    move-result-object v6

    .line 560
    invoke-static {v3, v6, v2}, Lzyl;->c(Ljava/lang/String;Ljava/lang/String;Laaqf;)V

    .line 561
    .line 562
    .line 563
    const-string v3, "User-Agent"

    .line 564
    .line 565
    iget-object v6, v4, Lacpx;->g:Ljava/lang/String;

    .line 566
    .line 567
    invoke-static {v3, v6, v2}, Lzyl;->c(Ljava/lang/String;Ljava/lang/String;Laaqf;)V

    .line 568
    .line 569
    .line 570
    if-eqz v10, :cond_14

    .line 571
    .line 572
    if-eqz v5, :cond_14

    .line 573
    .line 574
    const-string v3, "Proxy-Authorization"
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_a
    .catch Lacdh; {:try_start_6 .. :try_end_6} :catch_e
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_d
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 575
    .line 576
    :try_start_7
    new-instance v6, Ljava/lang/StringBuilder;

    .line 577
    .line 578
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 579
    .line 580
    .line 581
    invoke-virtual {v6, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 582
    .line 583
    .line 584
    const/16 v15, 0x3a

    .line 585
    .line 586
    invoke-virtual {v6, v15}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 587
    .line 588
    .line 589
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 590
    .line 591
    .line 592
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 593
    .line 594
    .line 595
    move-result-object v5

    .line 596
    const-string v6, "ISO-8859-1"

    .line 597
    .line 598
    invoke-virtual {v5, v6}, Ljava/lang/String;->getBytes(Ljava/lang/String;)[B

    .line 599
    .line 600
    .line 601
    move-result-object v5

    .line 602
    sget-object v6, Ladzj;->a:Ladzj;

    .line 603
    .line 604
    invoke-static {v5}, Ladzx;->g([B)Ladzj;

    .line 605
    .line 606
    .line 607
    move-result-object v5

    .line 608
    invoke-virtual {v5}, Ladzj;->q()Ljava/lang/String;

    .line 609
    .line 610
    .line 611
    move-result-object v5

    .line 612
    const-string v6, "Basic "

    .line 613
    .line 614
    invoke-static {v5, v6}, La;->cn(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 615
    .line 616
    .line 617
    move-result-object v5
    :try_end_7
    .catch Ljava/io/UnsupportedEncodingException; {:try_start_7 .. :try_end_7} :catch_3
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_a
    .catch Lacdh; {:try_start_7 .. :try_end_7} :catch_e
    .catch Ljava/lang/Exception; {:try_start_7 .. :try_end_7} :catch_d
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 618
    :try_start_8
    invoke-static {v3, v5, v2}, Lzyl;->c(Ljava/lang/String;Ljava/lang/String;Laaqf;)V

    .line 619
    .line 620
    .line 621
    goto :goto_d

    .line 622
    :catch_3
    new-instance v0, Ljava/lang/AssertionError;

    .line 623
    .line 624
    invoke-direct {v0}, Ljava/lang/AssertionError;-><init>()V

    .line 625
    .line 626
    .line 627
    throw v0

    .line 628
    :cond_14
    :goto_d
    iget-object v2, v2, Laaqf;->a:Ljava/lang/Object;

    .line 629
    .line 630
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 631
    .line 632
    .line 633
    move-result v3

    .line 634
    new-array v3, v3, [Ljava/lang/String;

    .line 635
    .line 636
    invoke-interface {v2, v3}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 637
    .line 638
    .line 639
    move-result-object v2

    .line 640
    check-cast v2, [Ljava/lang/String;

    .line 641
    .line 642
    sget-object v3, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 643
    .line 644
    const-string v5, "CONNECT %s:%d HTTP/1.1"

    .line 645
    .line 646
    iget-object v6, v0, Lacrk;->a:Ljava/lang/String;

    .line 647
    .line 648
    iget v0, v0, Lacrk;->b:I

    .line 649
    .line 650
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 651
    .line 652
    .line 653
    move-result-object v0

    .line 654
    const/4 v7, 0x2

    .line 655
    new-array v8, v7, [Ljava/lang/Object;

    .line 656
    .line 657
    const/16 v18, 0x0

    .line 658
    .line 659
    aput-object v6, v8, v18

    .line 660
    .line 661
    aput-object v0, v8, v16

    .line 662
    .line 663
    invoke-static {v3, v5, v8}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 664
    .line 665
    .line 666
    move-result-object v0

    .line 667
    invoke-interface {v12, v0}, Ladzh;->aa(Ljava/lang/String;)V

    .line 668
    .line 669
    .line 670
    const-string v0, "\r\n"

    .line 671
    .line 672
    invoke-interface {v12, v0}, Ladzh;->aa(Ljava/lang/String;)V

    .line 673
    .line 674
    .line 675
    invoke-static {v2}, Lzvx;->c([Ljava/lang/String;)I

    .line 676
    .line 677
    .line 678
    move-result v0

    .line 679
    const/4 v3, 0x0

    .line 680
    :goto_e
    if-ge v3, v0, :cond_15

    .line 681
    .line 682
    invoke-static {v3, v2}, Lzvx;->d(I[Ljava/lang/String;)Ljava/lang/String;

    .line 683
    .line 684
    .line 685
    move-result-object v5

    .line 686
    invoke-interface {v12, v5}, Ladzh;->aa(Ljava/lang/String;)V

    .line 687
    .line 688
    .line 689
    const-string v5, ": "

    .line 690
    .line 691
    invoke-interface {v12, v5}, Ladzh;->aa(Ljava/lang/String;)V

    .line 692
    .line 693
    .line 694
    invoke-static {v3, v2}, Lzvx;->e(I[Ljava/lang/String;)Ljava/lang/String;

    .line 695
    .line 696
    .line 697
    move-result-object v5

    .line 698
    invoke-interface {v12, v5}, Ladzh;->aa(Ljava/lang/String;)V

    .line 699
    .line 700
    .line 701
    const-string v5, "\r\n"

    .line 702
    .line 703
    invoke-interface {v12, v5}, Ladzh;->aa(Ljava/lang/String;)V

    .line 704
    .line 705
    .line 706
    add-int/lit8 v3, v3, 0x1

    .line 707
    .line 708
    goto :goto_e

    .line 709
    :cond_15
    const-string v0, "\r\n"

    .line 710
    .line 711
    invoke-interface {v12, v0}, Ladzh;->aa(Ljava/lang/String;)V

    .line 712
    .line 713
    .line 714
    invoke-interface {v12}, Ladzh;->flush()V

    .line 715
    .line 716
    .line 717
    invoke-static {v11}, Lacpx;->h(Laeao;)Ljava/lang/String;

    .line 718
    .line 719
    .line 720
    move-result-object v0

    .line 721
    const-string v2, "HTTP/1."

    .line 722
    .line 723
    invoke-virtual {v0, v2}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 724
    .line 725
    .line 726
    move-result v2

    .line 727
    const/16 v3, 0x20

    .line 728
    .line 729
    const/4 v5, 0x4

    .line 730
    if-eqz v2, :cond_19

    .line 731
    .line 732
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 733
    .line 734
    .line 735
    move-result v2

    .line 736
    const/16 v6, 0x9

    .line 737
    .line 738
    if-lt v2, v6, :cond_18

    .line 739
    .line 740
    move/from16 v2, v19

    .line 741
    .line 742
    invoke-virtual {v0, v2}, Ljava/lang/String;->charAt(I)C

    .line 743
    .line 744
    .line 745
    move-result v2

    .line 746
    if-ne v2, v3, :cond_18

    .line 747
    .line 748
    const/4 v2, 0x7

    .line 749
    invoke-virtual {v0, v2}, Ljava/lang/String;->charAt(I)C

    .line 750
    .line 751
    .line 752
    move-result v2

    .line 753
    add-int/lit8 v2, v2, -0x30

    .line 754
    .line 755
    if-nez v2, :cond_16

    .line 756
    .line 757
    sget-object v2, Lacqu;->a:Lacqu;

    .line 758
    .line 759
    goto :goto_f

    .line 760
    :cond_16
    move/from16 v8, v16

    .line 761
    .line 762
    if-ne v2, v8, :cond_17

    .line 763
    .line 764
    sget-object v2, Lacqu;->a:Lacqu;

    .line 765
    .line 766
    goto :goto_f

    .line 767
    :cond_17
    new-instance v2, Ljava/net/ProtocolException;

    .line 768
    .line 769
    const-string v3, "Unexpected status line: "

    .line 770
    .line 771
    invoke-virtual {v3, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 772
    .line 773
    .line 774
    move-result-object v0

    .line 775
    invoke-direct {v2, v0}, Ljava/net/ProtocolException;-><init>(Ljava/lang/String;)V

    .line 776
    .line 777
    .line 778
    throw v2

    .line 779
    :cond_18
    new-instance v2, Ljava/net/ProtocolException;

    .line 780
    .line 781
    const-string v3, "Unexpected status line: "

    .line 782
    .line 783
    invoke-virtual {v3, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 784
    .line 785
    .line 786
    move-result-object v0

    .line 787
    invoke-direct {v2, v0}, Ljava/net/ProtocolException;-><init>(Ljava/lang/String;)V

    .line 788
    .line 789
    .line 790
    throw v2

    .line 791
    :cond_19
    const-string v2, "ICY "

    .line 792
    .line 793
    invoke-virtual {v0, v2}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 794
    .line 795
    .line 796
    move-result v2

    .line 797
    if-eqz v2, :cond_2e

    .line 798
    .line 799
    sget-object v2, Lacqu;->a:Lacqu;

    .line 800
    .line 801
    move v6, v5

    .line 802
    :goto_f
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 803
    .line 804
    .line 805
    move-result v2
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_a
    .catch Lacdh; {:try_start_8 .. :try_end_8} :catch_e
    .catch Ljava/lang/Exception; {:try_start_8 .. :try_end_8} :catch_d
    .catchall {:try_start_8 .. :try_end_8} :catchall_1

    .line 806
    add-int/lit8 v8, v6, 0x3

    .line 807
    .line 808
    if-lt v2, v8, :cond_2d

    .line 809
    .line 810
    :try_start_9
    invoke-virtual {v0, v6, v8}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 811
    .line 812
    .line 813
    move-result-object v2

    .line 814
    invoke-static {v2}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 815
    .line 816
    .line 817
    move-result v2
    :try_end_9
    .catch Ljava/lang/NumberFormatException; {:try_start_9 .. :try_end_9} :catch_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_a
    .catch Lacdh; {:try_start_9 .. :try_end_9} :catch_e
    .catch Ljava/lang/Exception; {:try_start_9 .. :try_end_9} :catch_d
    .catchall {:try_start_9 .. :try_end_9} :catchall_1

    .line 818
    :try_start_a
    const-string v10, ""

    .line 819
    .line 820
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 821
    .line 822
    .line 823
    move-result v12

    .line 824
    if-le v12, v8, :cond_1b

    .line 825
    .line 826
    invoke-virtual {v0, v8}, Ljava/lang/String;->charAt(I)C

    .line 827
    .line 828
    .line 829
    move-result v8

    .line 830
    if-ne v8, v3, :cond_1a

    .line 831
    .line 832
    add-int/2addr v6, v5

    .line 833
    invoke-virtual {v0, v6}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 834
    .line 835
    .line 836
    move-result-object v10

    .line 837
    goto :goto_10

    .line 838
    :cond_1a
    new-instance v2, Ljava/net/ProtocolException;

    .line 839
    .line 840
    const-string v3, "Unexpected status line: "

    .line 841
    .line 842
    invoke-virtual {v3, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 843
    .line 844
    .line 845
    move-result-object v0

    .line 846
    invoke-direct {v2, v0}, Ljava/net/ProtocolException;-><init>(Ljava/lang/String;)V

    .line 847
    .line 848
    .line 849
    throw v2

    .line 850
    :cond_1b
    :goto_10
    invoke-static {v11}, Lacpx;->h(Laeao;)Ljava/lang/String;

    .line 851
    .line 852
    .line 853
    move-result-object v0

    .line 854
    const-string v3, ""

    .line 855
    .line 856
    invoke-virtual {v0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 857
    .line 858
    .line 859
    move-result v0

    .line 860
    if-eqz v0, :cond_2c

    .line 861
    .line 862
    const/16 v0, 0xc8

    .line 863
    .line 864
    if-lt v2, v0, :cond_2b

    .line 865
    .line 866
    const/16 v0, 0x12c

    .line 867
    .line 868
    if-ge v2, v0, :cond_2b

    .line 869
    .line 870
    const/4 v3, 0x0

    .line 871
    invoke-virtual {v9, v3}, Ljava/net/Socket;->setSoTimeout(I)V
    :try_end_a
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_a
    .catch Lacdh; {:try_start_a .. :try_end_a} :catch_e
    .catch Ljava/lang/Exception; {:try_start_a .. :try_end_a} :catch_d
    .catchall {:try_start_a .. :try_end_a} :catchall_1

    .line 872
    .line 873
    .line 874
    :try_start_b
    iput-object v9, v4, Lacpx;->c:Ljava/net/Socket;

    .line 875
    .line 876
    :goto_11
    iget-object v0, v1, Lacpu;->e:Lacpx;

    .line 877
    .line 878
    iget-object v2, v0, Lacpx;->w:Ljavax/net/ssl/SSLSocketFactory;

    .line 879
    .line 880
    if-eqz v2, :cond_26

    .line 881
    .line 882
    iget-object v2, v0, Lacpx;->c:Ljava/net/Socket;

    .line 883
    .line 884
    iget v3, v0, Lacpx;->L:I

    .line 885
    .line 886
    invoke-virtual {v2, v3}, Ljava/net/Socket;->setSoTimeout(I)V

    .line 887
    .line 888
    .line 889
    iget-object v2, v0, Lacpx;->w:Ljavax/net/ssl/SSLSocketFactory;

    .line 890
    .line 891
    iget-object v3, v0, Lacpx;->x:Ljavax/net/ssl/HostnameVerifier;

    .line 892
    .line 893
    iget-object v4, v0, Lacpx;->c:Ljava/net/Socket;

    .line 894
    .line 895
    iget-object v5, v0, Lacpx;->f:Ljava/lang/String;

    .line 896
    .line 897
    invoke-static {v5}, Lacjc;->f(Ljava/lang/String;)Ljava/net/URI;

    .line 898
    .line 899
    .line 900
    move-result-object v6

    .line 901
    invoke-virtual {v6}, Ljava/net/URI;->getHost()Ljava/lang/String;

    .line 902
    .line 903
    .line 904
    move-result-object v7

    .line 905
    if-eqz v7, :cond_1c

    .line 906
    .line 907
    invoke-virtual {v6}, Ljava/net/URI;->getHost()Ljava/lang/String;

    .line 908
    .line 909
    .line 910
    move-result-object v6

    .line 911
    goto :goto_12

    .line 912
    :cond_1c
    move-object v6, v5

    .line 913
    :goto_12
    invoke-static {v5}, Lacjc;->f(Ljava/lang/String;)Ljava/net/URI;

    .line 914
    .line 915
    .line 916
    move-result-object v5

    .line 917
    invoke-virtual {v5}, Ljava/net/URI;->getPort()I

    .line 918
    .line 919
    .line 920
    move-result v7

    .line 921
    const/4 v8, -0x1

    .line 922
    if-eq v7, v8, :cond_1d

    .line 923
    .line 924
    invoke-virtual {v5}, Ljava/net/URI;->getPort()I

    .line 925
    .line 926
    .line 927
    move-result v5

    .line 928
    goto :goto_13

    .line 929
    :cond_1d
    iget-object v5, v0, Lacpx;->e:Ljava/net/InetSocketAddress;

    .line 930
    .line 931
    invoke-virtual {v5}, Ljava/net/InetSocketAddress;->getPort()I

    .line 932
    .line 933
    .line 934
    move-result v5

    .line 935
    :goto_13
    iget-object v7, v0, Lacpx;->B:Lacqm;

    .line 936
    .line 937
    sget v8, Lacqc;->b:I

    .line 938
    .line 939
    const-string v8, "sslSocketFactory"

    .line 940
    .line 941
    invoke-static {v2, v8}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 942
    .line 943
    .line 944
    const-string v8, "socket"

    .line 945
    .line 946
    invoke-static {v4, v8}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 947
    .line 948
    .line 949
    const-string v8, "spec"

    .line 950
    .line 951
    invoke-static {v7, v8}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 952
    .line 953
    .line 954
    const/4 v8, 0x1

    .line 955
    invoke-virtual {v2, v4, v6, v5, v8}, Ljavax/net/ssl/SSLSocketFactory;->createSocket(Ljava/net/Socket;Ljava/lang/String;IZ)Ljava/net/Socket;

    .line 956
    .line 957
    .line 958
    move-result-object v2

    .line 959
    check-cast v2, Ljavax/net/ssl/SSLSocket;

    .line 960
    .line 961
    iget-object v4, v7, Lacqm;->c:[Ljava/lang/String;

    .line 962
    .line 963
    if-eqz v4, :cond_1e

    .line 964
    .line 965
    invoke-virtual {v2}, Ljavax/net/ssl/SSLSocket;->getEnabledCipherSuites()[Ljava/lang/String;

    .line 966
    .line 967
    .line 968
    move-result-object v5

    .line 969
    const-class v8, Ljava/lang/String;

    .line 970
    .line 971
    invoke-static {v8, v4, v5}, Lacqw;->b(Ljava/lang/Class;[Ljava/lang/Object;[Ljava/lang/Object;)[Ljava/lang/Object;

    .line 972
    .line 973
    .line 974
    move-result-object v4

    .line 975
    check-cast v4, [Ljava/lang/String;

    .line 976
    .line 977
    goto :goto_14

    .line 978
    :cond_1e
    const/4 v4, 0x0

    .line 979
    :goto_14
    invoke-virtual {v2}, Ljavax/net/ssl/SSLSocket;->getEnabledProtocols()[Ljava/lang/String;

    .line 980
    .line 981
    .line 982
    move-result-object v5

    .line 983
    const-class v8, Ljava/lang/String;

    .line 984
    .line 985
    iget-object v9, v7, Lacqm;->d:[Ljava/lang/String;

    .line 986
    .line 987
    invoke-static {v8, v9, v5}, Lacqw;->b(Ljava/lang/Class;[Ljava/lang/Object;[Ljava/lang/Object;)[Ljava/lang/Object;

    .line 988
    .line 989
    .line 990
    move-result-object v5

    .line 991
    check-cast v5, [Ljava/lang/String;

    .line 992
    .line 993
    new-instance v8, Lacql;

    .line 994
    .line 995
    invoke-direct {v8, v7}, Lacql;-><init>(Lacqm;)V

    .line 996
    .line 997
    .line 998
    if-nez v4, :cond_1f

    .line 999
    .line 1000
    const/4 v9, 0x0

    .line 1001
    iput-object v9, v8, Lacql;->a:[Ljava/lang/String;

    .line 1002
    .line 1003
    goto :goto_15

    .line 1004
    :cond_1f
    invoke-virtual {v4}, [Ljava/lang/String;->clone()Ljava/lang/Object;

    .line 1005
    .line 1006
    .line 1007
    move-result-object v4

    .line 1008
    check-cast v4, [Ljava/lang/String;

    .line 1009
    .line 1010
    iput-object v4, v8, Lacql;->a:[Ljava/lang/String;

    .line 1011
    .line 1012
    :goto_15
    if-nez v5, :cond_20

    .line 1013
    .line 1014
    const/4 v9, 0x0

    .line 1015
    iput-object v9, v8, Lacql;->b:[Ljava/lang/String;

    .line 1016
    .line 1017
    goto :goto_16

    .line 1018
    :cond_20
    invoke-virtual {v5}, [Ljava/lang/String;->clone()Ljava/lang/Object;

    .line 1019
    .line 1020
    .line 1021
    move-result-object v4

    .line 1022
    check-cast v4, [Ljava/lang/String;

    .line 1023
    .line 1024
    iput-object v4, v8, Lacql;->b:[Ljava/lang/String;

    .line 1025
    .line 1026
    :goto_16
    new-instance v4, Lacqm;

    .line 1027
    .line 1028
    invoke-direct {v4, v8}, Lacqm;-><init>(Lacql;)V

    .line 1029
    .line 1030
    .line 1031
    iget-object v5, v4, Lacqm;->d:[Ljava/lang/String;

    .line 1032
    .line 1033
    invoke-virtual {v2, v5}, Ljavax/net/ssl/SSLSocket;->setEnabledProtocols([Ljava/lang/String;)V

    .line 1034
    .line 1035
    .line 1036
    iget-object v4, v4, Lacqm;->c:[Ljava/lang/String;

    .line 1037
    .line 1038
    if-eqz v4, :cond_21

    .line 1039
    .line 1040
    invoke-virtual {v2, v4}, Ljavax/net/ssl/SSLSocket;->setEnabledCipherSuites([Ljava/lang/String;)V

    .line 1041
    .line 1042
    .line 1043
    :cond_21
    sget-object v4, Lacqa;->b:Lacqa;

    .line 1044
    .line 1045
    iget-boolean v5, v7, Lacqm;->e:Z

    .line 1046
    .line 1047
    if-eqz v5, :cond_22

    .line 1048
    .line 1049
    sget-object v7, Lacqc;->a:Ljava/util/List;

    .line 1050
    .line 1051
    goto :goto_17

    .line 1052
    :cond_22
    const/4 v7, 0x0

    .line 1053
    :goto_17
    invoke-virtual {v4, v2, v6, v7}, Lacqa;->b(Ljavax/net/ssl/SSLSocket;Ljava/lang/String;Ljava/util/List;)Ljava/lang/String;

    .line 1054
    .line 1055
    .line 1056
    move-result-object v4

    .line 1057
    sget-object v5, Lacqc;->a:Ljava/util/List;

    .line 1058
    .line 1059
    sget-object v7, Lacqu;->a:Lacqu;

    .line 1060
    .line 1061
    iget-object v8, v7, Lacqu;->e:Ljava/lang/String;

    .line 1062
    .line 1063
    invoke-virtual {v4, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1064
    .line 1065
    .line 1066
    move-result v8

    .line 1067
    if-nez v8, :cond_23

    .line 1068
    .line 1069
    sget-object v7, Lacqu;->b:Lacqu;

    .line 1070
    .line 1071
    iget-object v8, v7, Lacqu;->e:Ljava/lang/String;

    .line 1072
    .line 1073
    invoke-virtual {v4, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1074
    .line 1075
    .line 1076
    move-result v8

    .line 1077
    if-nez v8, :cond_23

    .line 1078
    .line 1079
    sget-object v7, Lacqu;->d:Lacqu;

    .line 1080
    .line 1081
    iget-object v8, v7, Lacqu;->e:Ljava/lang/String;

    .line 1082
    .line 1083
    invoke-virtual {v4, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1084
    .line 1085
    .line 1086
    move-result v8

    .line 1087
    if-nez v8, :cond_23

    .line 1088
    .line 1089
    sget-object v7, Lacqu;->c:Lacqu;

    .line 1090
    .line 1091
    iget-object v8, v7, Lacqu;->e:Ljava/lang/String;

    .line 1092
    .line 1093
    invoke-virtual {v4, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1094
    .line 1095
    .line 1096
    move-result v8

    .line 1097
    if-nez v8, :cond_23

    .line 1098
    .line 1099
    new-instance v0, Ljava/io/IOException;

    .line 1100
    .line 1101
    const-string v2, "Unexpected protocol: "

    .line 1102
    .line 1103
    invoke-virtual {v2, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1104
    .line 1105
    .line 1106
    move-result-object v2

    .line 1107
    invoke-direct {v0, v2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 1108
    .line 1109
    .line 1110
    throw v0

    .line 1111
    :cond_23
    invoke-interface {v5, v7}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 1112
    .line 1113
    .line 1114
    move-result v7

    .line 1115
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1116
    .line 1117
    .line 1118
    move-result-object v5

    .line 1119
    new-instance v8, Ljava/lang/StringBuilder;

    .line 1120
    .line 1121
    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    .line 1122
    .line 1123
    .line 1124
    const-string v9, "Only "

    .line 1125
    .line 1126
    invoke-virtual {v8, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1127
    .line 1128
    .line 1129
    invoke-virtual {v8, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1130
    .line 1131
    .line 1132
    const-string v5, " are supported, but negotiated protocol is %s"

    .line 1133
    .line 1134
    invoke-virtual {v8, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1135
    .line 1136
    .line 1137
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1138
    .line 1139
    .line 1140
    move-result-object v5

    .line 1141
    invoke-static {v7, v5, v4}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 1142
    .line 1143
    .line 1144
    const-string v4, "["

    .line 1145
    .line 1146
    invoke-virtual {v6, v4}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 1147
    .line 1148
    .line 1149
    move-result v4

    .line 1150
    if-eqz v4, :cond_24

    .line 1151
    .line 1152
    const-string v4, "]"

    .line 1153
    .line 1154
    invoke-virtual {v6, v4}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 1155
    .line 1156
    .line 1157
    move-result v4

    .line 1158
    if-eqz v4, :cond_24

    .line 1159
    .line 1160
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 1161
    .line 1162
    .line 1163
    move-result v4

    .line 1164
    const/16 v17, -0x1

    .line 1165
    .line 1166
    add-int/lit8 v4, v4, -0x1

    .line 1167
    .line 1168
    const/4 v8, 0x1

    .line 1169
    invoke-virtual {v6, v8, v4}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 1170
    .line 1171
    .line 1172
    move-result-object v4

    .line 1173
    goto :goto_18

    .line 1174
    :cond_24
    move-object v4, v6

    .line 1175
    :goto_18
    invoke-virtual {v2}, Ljavax/net/ssl/SSLSocket;->getSession()Ljavax/net/ssl/SSLSession;

    .line 1176
    .line 1177
    .line 1178
    move-result-object v5

    .line 1179
    invoke-interface {v3, v4, v5}, Ljavax/net/ssl/HostnameVerifier;->verify(Ljava/lang/String;Ljavax/net/ssl/SSLSession;)Z

    .line 1180
    .line 1181
    .line 1182
    move-result v3

    .line 1183
    if-eqz v3, :cond_25

    .line 1184
    .line 1185
    iget-object v3, v0, Lacpx;->c:Ljava/net/Socket;

    .line 1186
    .line 1187
    const/4 v4, 0x0

    .line 1188
    invoke-virtual {v3, v4}, Ljava/net/Socket;->setSoTimeout(I)V

    .line 1189
    .line 1190
    .line 1191
    invoke-virtual {v2}, Ljavax/net/ssl/SSLSocket;->getSession()Ljavax/net/ssl/SSLSession;

    .line 1192
    .line 1193
    .line 1194
    move-result-object v3

    .line 1195
    iput-object v3, v0, Lacpx;->d:Ljavax/net/ssl/SSLSession;

    .line 1196
    .line 1197
    iput-object v2, v0, Lacpx;->c:Ljava/net/Socket;

    .line 1198
    .line 1199
    goto :goto_19

    .line 1200
    :cond_25
    new-instance v0, Ljavax/net/ssl/SSLPeerUnverifiedException;

    .line 1201
    .line 1202
    const-string v2, "Cannot verify hostname: "

    .line 1203
    .line 1204
    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1205
    .line 1206
    .line 1207
    move-result-object v3

    .line 1208
    invoke-virtual {v2, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1209
    .line 1210
    .line 1211
    move-result-object v2

    .line 1212
    invoke-direct {v0, v2}, Ljavax/net/ssl/SSLPeerUnverifiedException;-><init>(Ljava/lang/String;)V

    .line 1213
    .line 1214
    .line 1215
    throw v0

    .line 1216
    :cond_26
    :goto_19
    iget-object v2, v0, Lacpx;->c:Ljava/net/Socket;

    .line 1217
    .line 1218
    const/4 v8, 0x1

    .line 1219
    invoke-virtual {v2, v8}, Ljava/net/Socket;->setTcpNoDelay(Z)V

    .line 1220
    .line 1221
    .line 1222
    iget-object v2, v0, Lacpx;->c:Ljava/net/Socket;

    .line 1223
    .line 1224
    invoke-static {v2}, Ladzx;->d(Ljava/net/Socket;)Laeao;

    .line 1225
    .line 1226
    .line 1227
    move-result-object v2

    .line 1228
    invoke-static {v2}, Laegz;->o(Laeao;)Ladzi;

    .line 1229
    .line 1230
    .line 1231
    move-result-object v2
    :try_end_b
    .catch Lacdh; {:try_start_b .. :try_end_b} :catch_e
    .catch Ljava/lang/Exception; {:try_start_b .. :try_end_b} :catch_d
    .catchall {:try_start_b .. :try_end_b} :catchall_1

    .line 1232
    :try_start_c
    iget-object v3, v1, Lacpu;->c:Lacpe;

    .line 1233
    .line 1234
    iget-object v4, v0, Lacpx;->c:Ljava/net/Socket;

    .line 1235
    .line 1236
    invoke-static {v4}, Ladzx;->a(Ljava/net/Socket;)Laeam;

    .line 1237
    .line 1238
    .line 1239
    move-result-object v4

    .line 1240
    iget-object v5, v0, Lacpx;->c:Ljava/net/Socket;

    .line 1241
    .line 1242
    iget-object v6, v3, Lacpe;->f:Laeam;

    .line 1243
    .line 1244
    if-nez v6, :cond_27

    .line 1245
    .line 1246
    const/4 v6, 0x1

    .line 1247
    goto :goto_1a

    .line 1248
    :cond_27
    const/4 v6, 0x0

    .line 1249
    :goto_1a
    const-string v7, "AsyncSink\'s becomeConnected should only be called once."

    .line 1250
    .line 1251
    invoke-static {v6, v7}, Lwcs;->bu(ZLjava/lang/Object;)V

    .line 1252
    .line 1253
    .line 1254
    iput-object v4, v3, Lacpe;->f:Laeam;

    .line 1255
    .line 1256
    const-string v4, "socket"

    .line 1257
    .line 1258
    invoke-static {v5, v4}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1259
    .line 1260
    .line 1261
    iput-object v5, v3, Lacpe;->g:Ljava/net/Socket;

    .line 1262
    .line 1263
    iget-object v3, v0, Lacpx;->r:Labyv;

    .line 1264
    .line 1265
    new-instance v4, Labyt;

    .line 1266
    .line 1267
    invoke-direct {v4, v3}, Labyt;-><init>(Labyv;)V

    .line 1268
    .line 1269
    .line 1270
    sget-object v3, Lacab;->a:Labyu;

    .line 1271
    .line 1272
    iget-object v5, v0, Lacpx;->c:Ljava/net/Socket;

    .line 1273
    .line 1274
    invoke-virtual {v5}, Ljava/net/Socket;->getRemoteSocketAddress()Ljava/net/SocketAddress;

    .line 1275
    .line 1276
    .line 1277
    move-result-object v5

    .line 1278
    invoke-virtual {v4, v3, v5}, Labyt;->c(Labyu;Ljava/lang/Object;)V

    .line 1279
    .line 1280
    .line 1281
    sget-object v3, Lacab;->b:Labyu;

    .line 1282
    .line 1283
    iget-object v5, v0, Lacpx;->c:Ljava/net/Socket;

    .line 1284
    .line 1285
    invoke-virtual {v5}, Ljava/net/Socket;->getLocalSocketAddress()Ljava/net/SocketAddress;

    .line 1286
    .line 1287
    .line 1288
    move-result-object v5

    .line 1289
    invoke-virtual {v4, v3, v5}, Labyt;->c(Labyu;Ljava/lang/Object;)V

    .line 1290
    .line 1291
    .line 1292
    sget-object v3, Lacab;->c:Labyu;

    .line 1293
    .line 1294
    iget-object v5, v0, Lacpx;->d:Ljavax/net/ssl/SSLSession;

    .line 1295
    .line 1296
    invoke-virtual {v4, v3, v5}, Labyt;->c(Labyu;Ljava/lang/Object;)V

    .line 1297
    .line 1298
    .line 1299
    sget-object v3, Laciv;->a:Labyu;

    .line 1300
    .line 1301
    iget-object v5, v0, Lacpx;->d:Ljavax/net/ssl/SSLSession;

    .line 1302
    .line 1303
    if-nez v5, :cond_28

    .line 1304
    .line 1305
    sget-object v5, Lacda;->a:Lacda;

    .line 1306
    .line 1307
    goto :goto_1b

    .line 1308
    :cond_28
    sget-object v5, Lacda;->c:Lacda;

    .line 1309
    .line 1310
    :goto_1b
    invoke-virtual {v4, v3, v5}, Labyt;->c(Labyu;Ljava/lang/Object;)V

    .line 1311
    .line 1312
    .line 1313
    invoke-virtual {v4}, Labyt;->a()Labyv;

    .line 1314
    .line 1315
    .line 1316
    move-result-object v3

    .line 1317
    iput-object v3, v0, Lacpx;->r:Labyv;
    :try_end_c
    .catch Lacdh; {:try_start_c .. :try_end_c} :catch_6
    .catch Ljava/lang/Exception; {:try_start_c .. :try_end_c} :catch_5
    .catchall {:try_start_c .. :try_end_c} :catchall_3

    .line 1318
    .line 1319
    new-instance v3, Lacpv;

    .line 1320
    .line 1321
    new-instance v4, Lacrf;

    .line 1322
    .line 1323
    invoke-direct {v4, v2}, Lacrf;-><init>(Ladzi;)V

    .line 1324
    .line 1325
    .line 1326
    invoke-direct {v3, v0, v4}, Lacpv;-><init>(Lacpx;Lacrf;)V

    .line 1327
    .line 1328
    .line 1329
    iput-object v3, v0, Lacpx;->q:Lacpv;

    .line 1330
    .line 1331
    iget-object v1, v1, Lacpu;->d:Ljava/util/concurrent/CountDownLatch;

    .line 1332
    .line 1333
    invoke-virtual {v1}, Ljava/util/concurrent/CountDownLatch;->countDown()V

    .line 1334
    .line 1335
    .line 1336
    iget-object v3, v0, Lacpx;->m:Ljava/lang/Object;

    .line 1337
    .line 1338
    monitor-enter v3

    .line 1339
    :try_start_d
    iget-object v1, v0, Lacpx;->c:Ljava/net/Socket;

    .line 1340
    .line 1341
    const-string v2, "socket"

    .line 1342
    .line 1343
    invoke-static {v1, v2}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1344
    .line 1345
    .line 1346
    iput-object v1, v0, Lacpx;->y:Ljava/net/Socket;

    .line 1347
    .line 1348
    iget-object v1, v0, Lacpx;->d:Ljavax/net/ssl/SSLSession;

    .line 1349
    .line 1350
    if-eqz v1, :cond_2a

    .line 1351
    .line 1352
    invoke-interface {v1}, Ljavax/net/ssl/SSLSession;->getCipherSuite()Ljava/lang/String;

    .line 1353
    .line 1354
    .line 1355
    invoke-interface {v1}, Ljavax/net/ssl/SSLSession;->getLocalCertificates()[Ljava/security/cert/Certificate;

    .line 1356
    .line 1357
    .line 1358
    move-result-object v0

    .line 1359
    if-eqz v0, :cond_29

    .line 1360
    .line 1361
    const/16 v18, 0x0

    .line 1362
    .line 1363
    aget-object v0, v0, v18
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_0

    .line 1364
    .line 1365
    goto :goto_1c

    .line 1366
    :cond_29
    const/16 v18, 0x0

    .line 1367
    .line 1368
    :goto_1c
    :try_start_e
    invoke-interface {v1}, Ljavax/net/ssl/SSLSession;->getPeerCertificates()[Ljava/security/cert/Certificate;

    .line 1369
    .line 1370
    .line 1371
    move-result-object v0

    .line 1372
    if-eqz v0, :cond_2a

    .line 1373
    .line 1374
    aget-object v0, v0, v18
    :try_end_e
    .catch Ljavax/net/ssl/SSLPeerUnverifiedException; {:try_start_e .. :try_end_e} :catch_4
    .catchall {:try_start_e .. :try_end_e} :catchall_0

    .line 1375
    .line 1376
    goto :goto_1d

    .line 1377
    :catch_4
    move-exception v0

    .line 1378
    move-object v9, v0

    .line 1379
    :try_start_f
    sget-object v4, Lacag;->a:Ljava/util/logging/Logger;

    .line 1380
    .line 1381
    sget-object v5, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 1382
    .line 1383
    invoke-interface {v1}, Ljavax/net/ssl/SSLSession;->getPeerHost()Ljava/lang/String;

    .line 1384
    .line 1385
    .line 1386
    move-result-object v0

    .line 1387
    const/4 v8, 0x1

    .line 1388
    new-array v1, v8, [Ljava/lang/Object;

    .line 1389
    .line 1390
    const/16 v18, 0x0

    .line 1391
    .line 1392
    aput-object v0, v1, v18

    .line 1393
    .line 1394
    const-string v0, "Peer cert not available for peerHost=%s"

    .line 1395
    .line 1396
    invoke-static {v0, v1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 1397
    .line 1398
    .line 1399
    move-result-object v8

    .line 1400
    const-string v6, "io.grpc.InternalChannelz$Tls"

    .line 1401
    .line 1402
    const-string v7, "<init>"

    .line 1403
    .line 1404
    invoke-virtual/range {v4 .. v9}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 1405
    .line 1406
    .line 1407
    :cond_2a
    :goto_1d
    monitor-exit v3

    .line 1408
    return-void

    .line 1409
    :goto_1e
    monitor-exit v3
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_0

    .line 1410
    throw v0

    .line 1411
    :catchall_0
    move-exception v0

    .line 1412
    goto :goto_1e

    .line 1413
    :catch_5
    move-exception v0

    .line 1414
    goto/16 :goto_23

    .line 1415
    .line 1416
    :catch_6
    move-exception v0

    .line 1417
    goto/16 :goto_26

    .line 1418
    .line 1419
    :cond_2b
    :try_start_10
    new-instance v3, Ladzg;

    .line 1420
    .line 1421
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V
    :try_end_10
    .catch Ljava/io/IOException; {:try_start_10 .. :try_end_10} :catch_a
    .catch Lacdh; {:try_start_10 .. :try_end_10} :catch_e
    .catch Ljava/lang/Exception; {:try_start_10 .. :try_end_10} :catch_d
    .catchall {:try_start_10 .. :try_end_10} :catchall_1

    .line 1422
    .line 1423
    .line 1424
    :try_start_11
    invoke-virtual {v9}, Ljava/net/Socket;->shutdownOutput()V

    .line 1425
    .line 1426
    .line 1427
    const-wide/16 v4, 0x400

    .line 1428
    .line 1429
    invoke-interface {v11, v3, v4, v5}, Laeao;->b(Ladzg;J)J
    :try_end_11
    .catch Ljava/io/IOException; {:try_start_11 .. :try_end_11} :catch_7
    .catch Lacdh; {:try_start_11 .. :try_end_11} :catch_e
    .catch Ljava/lang/Exception; {:try_start_11 .. :try_end_11} :catch_d
    .catchall {:try_start_11 .. :try_end_11} :catchall_1

    .line 1430
    .line 1431
    .line 1432
    goto :goto_1f

    .line 1433
    :catch_7
    move-exception v0

    .line 1434
    :try_start_12
    invoke-virtual {v0}, Ljava/io/IOException;->toString()Ljava/lang/String;

    .line 1435
    .line 1436
    .line 1437
    move-result-object v0

    .line 1438
    new-instance v4, Ljava/lang/StringBuilder;

    .line 1439
    .line 1440
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 1441
    .line 1442
    .line 1443
    const-string v5, "Unable to read body: "

    .line 1444
    .line 1445
    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1446
    .line 1447
    .line 1448
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1449
    .line 1450
    .line 1451
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1452
    .line 1453
    .line 1454
    move-result-object v0

    .line 1455
    invoke-virtual {v3, v0}, Ladzg;->W(Ljava/lang/String;)V
    :try_end_12
    .catch Ljava/io/IOException; {:try_start_12 .. :try_end_12} :catch_a
    .catch Lacdh; {:try_start_12 .. :try_end_12} :catch_e
    .catch Ljava/lang/Exception; {:try_start_12 .. :try_end_12} :catch_d
    .catchall {:try_start_12 .. :try_end_12} :catchall_1

    .line 1456
    .line 1457
    .line 1458
    :goto_1f
    :try_start_13
    invoke-virtual {v9}, Ljava/net/Socket;->close()V
    :try_end_13
    .catch Ljava/io/IOException; {:try_start_13 .. :try_end_13} :catch_8
    .catch Lacdh; {:try_start_13 .. :try_end_13} :catch_e
    .catch Ljava/lang/Exception; {:try_start_13 .. :try_end_13} :catch_d
    .catchall {:try_start_13 .. :try_end_13} :catchall_1

    .line 1459
    .line 1460
    .line 1461
    :catch_8
    :try_start_14
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 1462
    .line 1463
    const-string v4, "Response returned from proxy was not successful (expected 2xx, got %d %s). Response body:\n%s"

    .line 1464
    .line 1465
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1466
    .line 1467
    .line 1468
    move-result-object v2

    .line 1469
    invoke-virtual {v3}, Ladzg;->p()Ljava/lang/String;

    .line 1470
    .line 1471
    .line 1472
    move-result-object v3

    .line 1473
    const/4 v5, 0x3

    .line 1474
    new-array v5, v5, [Ljava/lang/Object;

    .line 1475
    .line 1476
    const/16 v18, 0x0

    .line 1477
    .line 1478
    aput-object v2, v5, v18

    .line 1479
    .line 1480
    const/16 v16, 0x1

    .line 1481
    .line 1482
    aput-object v10, v5, v16

    .line 1483
    .line 1484
    aput-object v3, v5, v7

    .line 1485
    .line 1486
    invoke-static {v0, v4, v5}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 1487
    .line 1488
    .line 1489
    move-result-object v0

    .line 1490
    sget-object v2, Lacdg;->l:Lacdg;

    .line 1491
    .line 1492
    invoke-virtual {v2, v0}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 1493
    .line 1494
    .line 1495
    move-result-object v0

    .line 1496
    new-instance v2, Lacdh;

    .line 1497
    .line 1498
    const/4 v3, 0x0

    .line 1499
    invoke-direct {v2, v0, v3}, Lacdh;-><init>(Lacdg;Lacca;)V

    .line 1500
    .line 1501
    .line 1502
    throw v2

    .line 1503
    :cond_2c
    goto/16 :goto_10

    .line 1504
    .line 1505
    :catch_9
    new-instance v2, Ljava/net/ProtocolException;

    .line 1506
    .line 1507
    const-string v3, "Unexpected status line: "

    .line 1508
    .line 1509
    invoke-virtual {v3, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1510
    .line 1511
    .line 1512
    move-result-object v0

    .line 1513
    invoke-direct {v2, v0}, Ljava/net/ProtocolException;-><init>(Ljava/lang/String;)V

    .line 1514
    .line 1515
    .line 1516
    throw v2

    .line 1517
    :cond_2d
    new-instance v2, Ljava/net/ProtocolException;

    .line 1518
    .line 1519
    const-string v3, "Unexpected status line: "

    .line 1520
    .line 1521
    invoke-virtual {v3, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1522
    .line 1523
    .line 1524
    move-result-object v0

    .line 1525
    invoke-direct {v2, v0}, Ljava/net/ProtocolException;-><init>(Ljava/lang/String;)V

    .line 1526
    .line 1527
    .line 1528
    throw v2

    .line 1529
    :cond_2e
    new-instance v2, Ljava/net/ProtocolException;

    .line 1530
    .line 1531
    const-string v3, "Unexpected status line: "

    .line 1532
    .line 1533
    invoke-virtual {v3, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1534
    .line 1535
    .line 1536
    move-result-object v0

    .line 1537
    invoke-direct {v2, v0}, Ljava/net/ProtocolException;-><init>(Ljava/lang/String;)V

    .line 1538
    .line 1539
    .line 1540
    throw v2

    .line 1541
    :cond_2f
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1542
    .line 1543
    const-string v2, "host == null"

    .line 1544
    .line 1545
    invoke-direct {v0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1546
    .line 1547
    .line 1548
    throw v0

    .line 1549
    :cond_30
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1550
    .line 1551
    const-string v2, "scheme == null"

    .line 1552
    .line 1553
    invoke-direct {v0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1554
    .line 1555
    .line 1556
    throw v0

    .line 1557
    :cond_31
    new-instance v2, Ljava/lang/IllegalArgumentException;

    .line 1558
    .line 1559
    const-string v3, "unexpected port: "

    .line 1560
    .line 1561
    invoke-static {v0, v3}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 1562
    .line 1563
    .line 1564
    move-result-object v0

    .line 1565
    invoke-direct {v2, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 1566
    .line 1567
    .line 1568
    throw v2

    .line 1569
    :cond_32
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 1570
    .line 1571
    const-string v2, "unexpected host: "

    .line 1572
    .line 1573
    invoke-virtual {v2, v14}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1574
    .line 1575
    .line 1576
    move-result-object v2

    .line 1577
    invoke-direct {v0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 1578
    .line 1579
    .line 1580
    throw v0

    .line 1581
    :cond_33
    move-object/from16 v21, v2

    .line 1582
    .line 1583
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 1584
    .line 1585
    const-string v2, "host == null"

    .line 1586
    .line 1587
    invoke-direct {v0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 1588
    .line 1589
    .line 1590
    throw v0
    :try_end_14
    .catch Ljava/io/IOException; {:try_start_14 .. :try_end_14} :catch_a
    .catch Lacdh; {:try_start_14 .. :try_end_14} :catch_e
    .catch Ljava/lang/Exception; {:try_start_14 .. :try_end_14} :catch_d
    .catchall {:try_start_14 .. :try_end_14} :catchall_1

    .line 1591
    :catch_a
    move-exception v0

    .line 1592
    goto :goto_20

    .line 1593
    :catch_b
    move-exception v0

    .line 1594
    move-object/from16 v21, v2

    .line 1595
    .line 1596
    goto :goto_20

    .line 1597
    :catch_c
    move-exception v0

    .line 1598
    move-object/from16 v21, v2

    .line 1599
    .line 1600
    const/4 v9, 0x0

    .line 1601
    :goto_20
    if-eqz v9, :cond_34

    .line 1602
    .line 1603
    :try_start_15
    invoke-static {v9}, Lacjc;->h(Ljava/io/Closeable;)V

    .line 1604
    .line 1605
    .line 1606
    :cond_34
    sget-object v2, Lacdg;->l:Lacdg;

    .line 1607
    .line 1608
    const-string v3, "Failed trying to connect with proxy"

    .line 1609
    .line 1610
    invoke-virtual {v2, v3}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 1611
    .line 1612
    .line 1613
    move-result-object v2

    .line 1614
    invoke-virtual {v2, v0}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 1615
    .line 1616
    .line 1617
    move-result-object v0

    .line 1618
    new-instance v2, Lacdh;

    .line 1619
    .line 1620
    const/4 v9, 0x0

    .line 1621
    invoke-direct {v2, v0, v9}, Lacdh;-><init>(Lacdg;Lacca;)V

    .line 1622
    .line 1623
    .line 1624
    throw v2

    .line 1625
    :cond_35
    move-object/from16 v21, v2

    .line 1626
    .line 1627
    sget-object v2, Lacdg;->k:Lacdg;

    .line 1628
    .line 1629
    iget-object v3, v1, Lacpu;->e:Lacpx;

    .line 1630
    .line 1631
    iget-object v3, v3, Lacpx;->K:Lacac;

    .line 1632
    .line 1633
    iget-object v3, v3, Lacac;->a:Ljava/net/SocketAddress;

    .line 1634
    .line 1635
    invoke-virtual {v3}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 1636
    .line 1637
    .line 1638
    move-result-object v3

    .line 1639
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1640
    .line 1641
    .line 1642
    move-result-object v3

    .line 1643
    new-instance v4, Ljava/lang/StringBuilder;

    .line 1644
    .line 1645
    invoke-direct {v4, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 1646
    .line 1647
    .line 1648
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1649
    .line 1650
    .line 1651
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1652
    .line 1653
    .line 1654
    move-result-object v0

    .line 1655
    invoke-virtual {v2, v0}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 1656
    .line 1657
    .line 1658
    move-result-object v0

    .line 1659
    new-instance v2, Lacdh;

    .line 1660
    .line 1661
    const/4 v9, 0x0

    .line 1662
    invoke-direct {v2, v0, v9}, Lacdh;-><init>(Lacdg;Lacca;)V

    .line 1663
    .line 1664
    .line 1665
    throw v2
    :try_end_15
    .catch Lacdh; {:try_start_15 .. :try_end_15} :catch_e
    .catch Ljava/lang/Exception; {:try_start_15 .. :try_end_15} :catch_d
    .catchall {:try_start_15 .. :try_end_15} :catchall_1

    .line 1666
    :catchall_1
    move-exception v0

    .line 1667
    goto :goto_21

    .line 1668
    :catch_d
    move-exception v0

    .line 1669
    goto :goto_22

    .line 1670
    :catch_e
    move-exception v0

    .line 1671
    goto :goto_25

    .line 1672
    :catchall_2
    move-exception v0

    .line 1673
    move-object/from16 v21, v2

    .line 1674
    .line 1675
    :goto_21
    move-object/from16 v2, v21

    .line 1676
    .line 1677
    goto :goto_28

    .line 1678
    :catch_f
    move-exception v0

    .line 1679
    move-object/from16 v21, v2

    .line 1680
    .line 1681
    :goto_22
    move-object/from16 v2, v21

    .line 1682
    .line 1683
    :goto_23
    :try_start_16
    iget-object v3, v1, Lacpu;->e:Lacpx;

    .line 1684
    .line 1685
    iget-object v4, v3, Lacpx;->c:Ljava/net/Socket;

    .line 1686
    .line 1687
    invoke-static {v4}, Lacjc;->h(Ljava/io/Closeable;)V

    .line 1688
    .line 1689
    .line 1690
    invoke-virtual {v3, v0}, Lacpx;->e(Ljava/lang/Throwable;)V
    :try_end_16
    .catchall {:try_start_16 .. :try_end_16} :catchall_3

    .line 1691
    .line 1692
    .line 1693
    move-object v0, v3

    .line 1694
    :goto_24
    new-instance v3, Lacpv;

    .line 1695
    .line 1696
    new-instance v4, Lacrf;

    .line 1697
    .line 1698
    invoke-direct {v4, v2}, Lacrf;-><init>(Ladzi;)V

    .line 1699
    .line 1700
    .line 1701
    invoke-direct {v3, v0, v4}, Lacpv;-><init>(Lacpx;Lacrf;)V

    .line 1702
    .line 1703
    .line 1704
    goto :goto_27

    .line 1705
    :catch_10
    move-exception v0

    .line 1706
    move-object/from16 v21, v2

    .line 1707
    .line 1708
    :goto_25
    move-object/from16 v2, v21

    .line 1709
    .line 1710
    :goto_26
    :try_start_17
    iget-object v3, v1, Lacpu;->e:Lacpx;

    .line 1711
    .line 1712
    sget-object v4, Lacqx;->g:Lacqx;

    .line 1713
    .line 1714
    iget-object v0, v0, Lacdh;->a:Lacdg;

    .line 1715
    .line 1716
    const/4 v5, 0x0

    .line 1717
    invoke-virtual {v3, v5, v4, v0}, Lacpx;->m(ILacqx;Lacdg;)V
    :try_end_17
    .catchall {:try_start_17 .. :try_end_17} :catchall_3

    .line 1718
    .line 1719
    .line 1720
    iget-object v0, v1, Lacpu;->e:Lacpx;

    .line 1721
    .line 1722
    new-instance v3, Lacpv;

    .line 1723
    .line 1724
    new-instance v4, Lacrf;

    .line 1725
    .line 1726
    invoke-direct {v4, v2}, Lacrf;-><init>(Ladzi;)V

    .line 1727
    .line 1728
    .line 1729
    invoke-direct {v3, v0, v4}, Lacpv;-><init>(Lacpx;Lacrf;)V

    .line 1730
    .line 1731
    .line 1732
    :goto_27
    iput-object v3, v0, Lacpx;->q:Lacpv;

    .line 1733
    .line 1734
    iget-object v0, v1, Lacpu;->d:Ljava/util/concurrent/CountDownLatch;

    .line 1735
    .line 1736
    invoke-virtual {v0}, Ljava/util/concurrent/CountDownLatch;->countDown()V

    .line 1737
    .line 1738
    .line 1739
    return-void

    .line 1740
    :catchall_3
    move-exception v0

    .line 1741
    :goto_28
    iget-object v3, v1, Lacpu;->e:Lacpx;

    .line 1742
    .line 1743
    new-instance v4, Lacpv;

    .line 1744
    .line 1745
    new-instance v5, Lacrf;

    .line 1746
    .line 1747
    invoke-direct {v5, v2}, Lacrf;-><init>(Ladzi;)V

    .line 1748
    .line 1749
    .line 1750
    invoke-direct {v4, v3, v5}, Lacpv;-><init>(Lacpx;Lacrf;)V

    .line 1751
    .line 1752
    .line 1753
    iput-object v4, v3, Lacpx;->q:Lacpv;

    .line 1754
    .line 1755
    iget-object v1, v1, Lacpu;->d:Ljava/util/concurrent/CountDownLatch;

    .line 1756
    .line 1757
    invoke-virtual {v1}, Ljava/util/concurrent/CountDownLatch;->countDown()V

    .line 1758
    .line 1759
    .line 1760
    throw v0
.end method
