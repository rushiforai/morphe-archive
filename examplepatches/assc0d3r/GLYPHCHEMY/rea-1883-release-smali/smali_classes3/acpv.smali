.class public final Lacpv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field a:Z

.field final synthetic b:Lacpx;

.field final c:Lacrf;

.field private final d:Laaqh;


# direct methods
.method public constructor <init>(Lacpx;Lacrf;)V
    .locals 2

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lacpv;->b:Lacpx;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance p1, Laaqh;

    .line 10
    .line 11
    sget-object v0, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 12
    .line 13
    const-class v1, Lacpx;

    .line 14
    .line 15
    invoke-direct {p1, v0, v1}, Laaqh;-><init>(Ljava/util/logging/Level;Ljava/lang/Class;)V

    .line 16
    .line 17
    .line 18
    iput-object p1, p0, Lacpv;->d:Laaqh;

    .line 19
    .line 20
    const/4 p1, 0x1

    .line 21
    iput-boolean p1, p0, Lacpv;->a:Z

    .line 22
    .line 23
    iput-object p2, p0, Lacpv;->c:Lacrf;

    .line 24
    .line 25
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 23

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Ljava/lang/Thread;->getName()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    const-string v3, "OkHttpClientTransport"

    .line 16
    .line 17
    invoke-virtual {v0, v3}, Ljava/lang/Thread;->setName(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    :goto_0
    const/4 v3, 0x0

    .line 21
    :try_start_0
    iget-object v4, v1, Lacpv;->c:Lacrf;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_e

    .line 22
    .line 23
    :try_start_1
    iget-object v0, v4, Lacrf;->a:Ladzi;

    .line 24
    .line 25
    const-wide/16 v5, 0x9

    .line 26
    .line 27
    invoke-interface {v0, v5, v6}, Ladzi;->A(J)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_e

    .line 28
    .line 29
    .line 30
    :try_start_2
    invoke-static {v0}, Lacrh;->b(Ladzi;)I

    .line 31
    .line 32
    .line 33
    move-result v5

    .line 34
    const/16 v6, 0x4000

    .line 35
    .line 36
    const/4 v7, 0x1

    .line 37
    if-gt v5, v6, :cond_41

    .line 38
    .line 39
    invoke-interface {v0}, Ladzi;->d()B

    .line 40
    .line 41
    .line 42
    move-result v8

    .line 43
    and-int/lit16 v8, v8, 0xff

    .line 44
    .line 45
    invoke-interface {v0}, Ladzi;->d()B

    .line 46
    .line 47
    .line 48
    move-result v9

    .line 49
    and-int/lit16 v9, v9, 0xff

    .line 50
    .line 51
    invoke-interface {v0}, Ladzi;->f()I

    .line 52
    .line 53
    .line 54
    move-result v10

    .line 55
    const v11, 0x7fffffff

    .line 56
    .line 57
    .line 58
    and-int v13, v10, v11

    .line 59
    .line 60
    sget-object v10, Lacrh;->a:Ljava/util/logging/Logger;

    .line 61
    .line 62
    sget-object v12, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 63
    .line 64
    invoke-virtual {v10, v12}, Ljava/util/logging/Logger;->isLoggable(Ljava/util/logging/Level;)Z

    .line 65
    .line 66
    .line 67
    move-result v12

    .line 68
    int-to-byte v9, v9

    .line 69
    int-to-byte v8, v8

    .line 70
    if-eqz v12, :cond_0

    .line 71
    .line 72
    sget-object v12, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 73
    .line 74
    const-string v14, "io.grpc.okhttp.internal.framed.Http2$Reader"

    .line 75
    .line 76
    const-string v15, "nextFrame"

    .line 77
    .line 78
    move/from16 v16, v11

    .line 79
    .line 80
    invoke-static {v7, v13, v5, v8, v9}, Lacre;->a(ZIIBB)Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object v11

    .line 84
    invoke-virtual {v10, v12, v14, v15, v11}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    goto :goto_1

    .line 88
    :cond_0
    move/from16 v16, v11

    .line 89
    .line 90
    :goto_1
    const/4 v12, 0x2

    .line 91
    const/16 v17, 0x20

    .line 92
    .line 93
    const-wide/16 v18, 0x0

    .line 94
    .line 95
    const/16 v10, 0x8

    .line 96
    .line 97
    const/4 v11, 0x4

    .line 98
    const-wide/32 v20, 0x7fffffff

    .line 99
    .line 100
    .line 101
    const/4 v14, 0x0

    .line 102
    packed-switch v8, :pswitch_data_0

    .line 103
    .line 104
    .line 105
    int-to-long v3, v5

    .line 106
    invoke-interface {v0, v3, v4}, Ladzi;->B(J)V

    .line 107
    .line 108
    .line 109
    goto/16 :goto_24

    .line 110
    .line 111
    :pswitch_0
    if-ne v5, v11, :cond_5

    .line 112
    .line 113
    invoke-interface {v0}, Ladzi;->f()I

    .line 114
    .line 115
    .line 116
    move-result v0

    .line 117
    int-to-long v4, v0

    .line 118
    and-long v4, v4, v20

    .line 119
    .line 120
    cmp-long v0, v4, v18

    .line 121
    .line 122
    if-eqz v0, :cond_4

    .line 123
    .line 124
    iget-object v0, v1, Lacpv;->d:Laaqh;

    .line 125
    .line 126
    invoke-virtual {v0, v7, v13, v4, v5}, Laaqh;->f(IIJ)V

    .line 127
    .line 128
    .line 129
    iget-object v0, v1, Lacpv;->b:Lacpx;

    .line 130
    .line 131
    iget-object v6, v0, Lacpx;->m:Ljava/lang/Object;

    .line 132
    .line 133
    monitor-enter v6
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_e

    .line 134
    if-nez v13, :cond_1

    .line 135
    .line 136
    :try_start_3
    iget-object v0, v0, Lacpx;->l:Lacqi;

    .line 137
    .line 138
    long-to-int v4, v4

    .line 139
    invoke-virtual {v0, v14, v4}, Lacqi;->d(Lacqg;I)V

    .line 140
    .line 141
    .line 142
    monitor-exit v6

    .line 143
    goto/16 :goto_24

    .line 144
    .line 145
    :cond_1
    iget-object v8, v0, Lacpx;->n:Ljava/util/Map;

    .line 146
    .line 147
    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 148
    .line 149
    .line 150
    move-result-object v9

    .line 151
    invoke-interface {v8, v9}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 152
    .line 153
    .line 154
    move-result-object v8

    .line 155
    check-cast v8, Lacpr;

    .line 156
    .line 157
    if-eqz v8, :cond_2

    .line 158
    .line 159
    iget-object v7, v0, Lacpx;->l:Lacqi;

    .line 160
    .line 161
    iget-object v8, v8, Lacpr;->f:Lacpq;

    .line 162
    .line 163
    invoke-virtual {v8}, Lacpq;->f()Lacqg;

    .line 164
    .line 165
    .line 166
    move-result-object v8

    .line 167
    long-to-int v4, v4

    .line 168
    invoke-virtual {v7, v8, v4}, Lacqi;->d(Lacqg;I)V

    .line 169
    .line 170
    .line 171
    goto :goto_2

    .line 172
    :cond_2
    invoke-virtual {v0, v13}, Lacpx;->o(I)Z

    .line 173
    .line 174
    .line 175
    move-result v4

    .line 176
    if-eqz v4, :cond_3

    .line 177
    .line 178
    :goto_2
    move v7, v3

    .line 179
    :cond_3
    monitor-exit v6
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 180
    if-eqz v7, :cond_3f

    .line 181
    .line 182
    :try_start_4
    sget-object v4, Lacqx;->b:Lacqx;

    .line 183
    .line 184
    const-string v5, "Received window_update for unknown stream: "

    .line 185
    .line 186
    invoke-static {v13, v5}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 187
    .line 188
    .line 189
    move-result-object v5

    .line 190
    invoke-virtual {v0, v4, v5}, Lacpx;->k(Lacqx;Ljava/lang/String;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_e

    .line 191
    .line 192
    .line 193
    goto/16 :goto_24

    .line 194
    .line 195
    :goto_3
    :try_start_5
    monitor-exit v6
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 196
    :try_start_6
    throw v0

    .line 197
    :catchall_0
    move-exception v0

    .line 198
    goto :goto_3

    .line 199
    :cond_4
    const-string v0, "windowSizeIncrement was 0"

    .line 200
    .line 201
    new-array v4, v3, [Ljava/lang/Object;

    .line 202
    .line 203
    invoke-static {v0, v4}, Lacrh;->c(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/IOException;

    .line 204
    .line 205
    .line 206
    move-result-object v0

    .line 207
    throw v0

    .line 208
    :cond_5
    const-string v0, "TYPE_WINDOW_UPDATE length !=4: %s"

    .line 209
    .line 210
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 211
    .line 212
    .line 213
    move-result-object v4

    .line 214
    new-array v5, v7, [Ljava/lang/Object;

    .line 215
    .line 216
    aput-object v4, v5, v3

    .line 217
    .line 218
    invoke-static {v0, v5}, Lacrh;->c(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/IOException;

    .line 219
    .line 220
    .line 221
    move-result-object v0

    .line 222
    throw v0

    .line 223
    :pswitch_1
    if-lt v5, v10, :cond_c

    .line 224
    .line 225
    if-nez v13, :cond_b

    .line 226
    .line 227
    invoke-interface {v0}, Ladzi;->f()I

    .line 228
    .line 229
    .line 230
    move-result v4

    .line 231
    invoke-interface {v0}, Ladzi;->f()I

    .line 232
    .line 233
    .line 234
    move-result v6

    .line 235
    add-int/lit8 v5, v5, -0x8

    .line 236
    .line 237
    invoke-static {v6}, Lacqx;->a(I)Lacqx;

    .line 238
    .line 239
    .line 240
    move-result-object v8

    .line 241
    if-eqz v8, :cond_a

    .line 242
    .line 243
    sget-object v6, Ladzj;->a:Ladzj;

    .line 244
    .line 245
    if-lez v5, :cond_6

    .line 246
    .line 247
    int-to-long v5, v5

    .line 248
    invoke-interface {v0, v5, v6}, Ladzi;->t(J)Ladzj;

    .line 249
    .line 250
    .line 251
    move-result-object v6

    .line 252
    :cond_6
    iget-object v0, v1, Lacpv;->d:Laaqh;

    .line 253
    .line 254
    invoke-virtual {v0, v7, v4, v8, v6}, Laaqh;->c(IILacqx;Ladzj;)V

    .line 255
    .line 256
    .line 257
    sget-object v0, Lacqx;->o:Lacqx;

    .line 258
    .line 259
    if-ne v8, v0, :cond_7

    .line 260
    .line 261
    invoke-virtual {v6}, Ladzj;->i()Ljava/lang/String;

    .line 262
    .line 263
    .line 264
    move-result-object v0

    .line 265
    sget-object v5, Lacpx;->a:Ljava/util/logging/Logger;

    .line 266
    .line 267
    sget-object v9, Ljava/util/logging/Level;->WARNING:Ljava/util/logging/Level;

    .line 268
    .line 269
    const-string v10, "io.grpc.okhttp.OkHttpClientTransport$ClientFrameHandler"

    .line 270
    .line 271
    const-string v11, "goAway"

    .line 272
    .line 273
    const-string v13, "%s: Received GOAWAY with ENHANCE_YOUR_CALM. Debug data: %s"

    .line 274
    .line 275
    new-array v12, v12, [Ljava/lang/Object;

    .line 276
    .line 277
    aput-object v1, v12, v3

    .line 278
    .line 279
    aput-object v0, v12, v7

    .line 280
    .line 281
    invoke-static {v13, v12}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 282
    .line 283
    .line 284
    move-result-object v7

    .line 285
    invoke-virtual {v5, v9, v10, v11, v7}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 286
    .line 287
    .line 288
    const-string v5, "too_many_pings"

    .line 289
    .line 290
    invoke-virtual {v5, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 291
    .line 292
    .line 293
    move-result v0

    .line 294
    if-eqz v0, :cond_7

    .line 295
    .line 296
    iget-object v0, v1, Lacpv;->b:Lacpx;

    .line 297
    .line 298
    iget-object v0, v0, Lacpx;->G:Ljava/lang/Runnable;

    .line 299
    .line 300
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 301
    .line 302
    .line 303
    :cond_7
    iget v0, v8, Lacqx;->s:I

    .line 304
    .line 305
    int-to-long v7, v0

    .line 306
    invoke-static {v7, v8}, Lacja;->b(J)Lacja;

    .line 307
    .line 308
    .line 309
    move-result-object v0

    .line 310
    if-nez v0, :cond_8

    .line 311
    .line 312
    sget-object v0, Lacja;->c:Lacja;

    .line 313
    .line 314
    iget-object v0, v0, Lacja;->o:Lacdg;

    .line 315
    .line 316
    iget-object v0, v0, Lacdg;->o:Lacdd;

    .line 317
    .line 318
    iget v0, v0, Lacdd;->r:I

    .line 319
    .line 320
    invoke-static {v0}, Lacdg;->b(I)Lacdg;

    .line 321
    .line 322
    .line 323
    move-result-object v0

    .line 324
    new-instance v5, Ljava/lang/StringBuilder;

    .line 325
    .line 326
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 327
    .line 328
    .line 329
    const-string v9, "Unrecognized HTTP/2 error code: "

    .line 330
    .line 331
    invoke-virtual {v5, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 332
    .line 333
    .line 334
    invoke-virtual {v5, v7, v8}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 335
    .line 336
    .line 337
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 338
    .line 339
    .line 340
    move-result-object v5

    .line 341
    invoke-virtual {v0, v5}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 342
    .line 343
    .line 344
    move-result-object v0

    .line 345
    goto :goto_4

    .line 346
    :cond_8
    iget-object v0, v0, Lacja;->o:Lacdg;

    .line 347
    .line 348
    :goto_4
    const-string v5, "Received Goaway"

    .line 349
    .line 350
    invoke-virtual {v0, v5}, Lacdg;->a(Ljava/lang/String;)Lacdg;

    .line 351
    .line 352
    .line 353
    move-result-object v0

    .line 354
    invoke-virtual {v6}, Ladzj;->c()I

    .line 355
    .line 356
    .line 357
    move-result v5

    .line 358
    if-lez v5, :cond_9

    .line 359
    .line 360
    invoke-virtual {v6}, Ladzj;->i()Ljava/lang/String;

    .line 361
    .line 362
    .line 363
    move-result-object v5

    .line 364
    invoke-virtual {v0, v5}, Lacdg;->a(Ljava/lang/String;)Lacdg;

    .line 365
    .line 366
    .line 367
    move-result-object v0

    .line 368
    :cond_9
    iget-object v5, v1, Lacpv;->b:Lacpx;

    .line 369
    .line 370
    invoke-virtual {v5, v4, v14, v0}, Lacpx;->m(ILacqx;Lacdg;)V

    .line 371
    .line 372
    .line 373
    goto/16 :goto_24

    .line 374
    .line 375
    :cond_a
    const-string v0, "TYPE_GOAWAY unexpected error code: %d"

    .line 376
    .line 377
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 378
    .line 379
    .line 380
    move-result-object v4

    .line 381
    new-array v5, v7, [Ljava/lang/Object;

    .line 382
    .line 383
    aput-object v4, v5, v3

    .line 384
    .line 385
    invoke-static {v0, v5}, Lacrh;->c(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/IOException;

    .line 386
    .line 387
    .line 388
    move-result-object v0

    .line 389
    throw v0

    .line 390
    :cond_b
    const-string v0, "TYPE_GOAWAY streamId != 0"

    .line 391
    .line 392
    new-array v4, v3, [Ljava/lang/Object;

    .line 393
    .line 394
    invoke-static {v0, v4}, Lacrh;->c(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/IOException;

    .line 395
    .line 396
    .line 397
    move-result-object v0

    .line 398
    throw v0

    .line 399
    :cond_c
    const-string v0, "TYPE_GOAWAY length < 8: %s"

    .line 400
    .line 401
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 402
    .line 403
    .line 404
    move-result-object v4

    .line 405
    new-array v5, v7, [Ljava/lang/Object;

    .line 406
    .line 407
    aput-object v4, v5, v3

    .line 408
    .line 409
    invoke-static {v0, v5}, Lacrh;->c(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/IOException;

    .line 410
    .line 411
    .line 412
    move-result-object v0

    .line 413
    throw v0

    .line 414
    :pswitch_2
    if-ne v5, v10, :cond_12

    .line 415
    .line 416
    if-nez v13, :cond_11

    .line 417
    .line 418
    invoke-interface {v0}, Ladzi;->f()I

    .line 419
    .line 420
    .line 421
    move-result v4

    .line 422
    invoke-interface {v0}, Ladzi;->f()I

    .line 423
    .line 424
    .line 425
    move-result v0

    .line 426
    and-int/lit8 v9, v9, 0x1

    .line 427
    .line 428
    int-to-long v5, v4

    .line 429
    int-to-long v10, v0

    .line 430
    iget-object v8, v1, Lacpv;->d:Laaqh;

    .line 431
    .line 432
    const-wide v15, 0xffffffffL

    .line 433
    .line 434
    .line 435
    .line 436
    .line 437
    and-long/2addr v10, v15

    .line 438
    shl-long v5, v5, v17

    .line 439
    .line 440
    or-long/2addr v5, v10

    .line 441
    invoke-virtual {v8, v7, v5, v6}, Laaqh;->d(IJ)V

    .line 442
    .line 443
    .line 444
    iget-object v8, v1, Lacpv;->b:Lacpx;

    .line 445
    .line 446
    if-nez v9, :cond_d

    .line 447
    .line 448
    iget-object v5, v8, Lacpx;->m:Ljava/lang/Object;

    .line 449
    .line 450
    monitor-enter v5
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_e

    .line 451
    :try_start_7
    iget-object v6, v8, Lacpx;->k:Lacpg;

    .line 452
    .line 453
    invoke-virtual {v6, v7, v4, v0}, Lacpg;->d(ZII)V

    .line 454
    .line 455
    .line 456
    monitor-exit v5

    .line 457
    goto/16 :goto_24

    .line 458
    .line 459
    :goto_5
    monitor-exit v5
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 460
    :try_start_8
    throw v0

    .line 461
    :catchall_1
    move-exception v0

    .line 462
    goto :goto_5

    .line 463
    :cond_d
    iget-object v4, v8, Lacpx;->m:Ljava/lang/Object;

    .line 464
    .line 465
    monitor-enter v4
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_e

    .line 466
    :try_start_9
    iget-object v0, v8, Lacpx;->t:Lacjh;

    .line 467
    .line 468
    if-eqz v0, :cond_f

    .line 469
    .line 470
    iget-wide v9, v0, Lacjh;->a:J

    .line 471
    .line 472
    cmp-long v9, v9, v5

    .line 473
    .line 474
    if-nez v9, :cond_e

    .line 475
    .line 476
    iput-object v14, v8, Lacpx;->t:Lacjh;

    .line 477
    .line 478
    move/from16 v22, v3

    .line 479
    .line 480
    move-object/from16 v16, v4

    .line 481
    .line 482
    move-object v3, v0

    .line 483
    goto :goto_7

    .line 484
    :cond_e
    sget-object v0, Lacpx;->a:Ljava/util/logging/Logger;

    .line 485
    .line 486
    sget-object v9, Ljava/util/logging/Level;->WARNING:Ljava/util/logging/Level;

    .line 487
    .line 488
    const-string v10, "io.grpc.okhttp.OkHttpClientTransport$ClientFrameHandler"

    .line 489
    .line 490
    const-string v11, "ping"

    .line 491
    .line 492
    sget-object v13, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 493
    .line 494
    const-string v15, "Received unexpected ping ack. Expecting %d, got %d"

    .line 495
    .line 496
    iget-object v8, v8, Lacpx;->t:Lacjh;
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 497
    .line 498
    move/from16 v22, v3

    .line 499
    .line 500
    move-object/from16 v16, v4

    .line 501
    .line 502
    :try_start_a
    iget-wide v3, v8, Lacjh;->a:J

    .line 503
    .line 504
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 505
    .line 506
    .line 507
    move-result-object v3

    .line 508
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 509
    .line 510
    .line 511
    move-result-object v4

    .line 512
    new-array v5, v12, [Ljava/lang/Object;

    .line 513
    .line 514
    aput-object v3, v5, v22

    .line 515
    .line 516
    aput-object v4, v5, v7

    .line 517
    .line 518
    invoke-static {v13, v15, v5}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 519
    .line 520
    .line 521
    move-result-object v3

    .line 522
    invoke-virtual {v0, v9, v10, v11, v3}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 523
    .line 524
    .line 525
    goto :goto_6

    .line 526
    :cond_f
    move/from16 v22, v3

    .line 527
    .line 528
    move-object/from16 v16, v4

    .line 529
    .line 530
    sget-object v0, Lacpx;->a:Ljava/util/logging/Logger;

    .line 531
    .line 532
    sget-object v3, Ljava/util/logging/Level;->WARNING:Ljava/util/logging/Level;

    .line 533
    .line 534
    const-string v4, "io.grpc.okhttp.OkHttpClientTransport$ClientFrameHandler"

    .line 535
    .line 536
    const-string v5, "ping"

    .line 537
    .line 538
    const-string v6, "Received unexpected ping ack. No ping outstanding"

    .line 539
    .line 540
    invoke-virtual {v0, v3, v4, v5, v6}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 541
    .line 542
    .line 543
    :goto_6
    move-object v3, v14

    .line 544
    :goto_7
    monitor-exit v16
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_4

    .line 545
    if-eqz v3, :cond_3f

    .line 546
    .line 547
    :try_start_b
    monitor-enter v3
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_e

    .line 548
    :try_start_c
    iget-boolean v0, v3, Lacjh;->d:Z

    .line 549
    .line 550
    if-eqz v0, :cond_10

    .line 551
    .line 552
    monitor-exit v3

    .line 553
    goto/16 :goto_24

    .line 554
    .line 555
    :cond_10
    iput-boolean v7, v3, Lacjh;->d:Z

    .line 556
    .line 557
    iget-object v0, v3, Lacjh;->b:Lwsi;

    .line 558
    .line 559
    sget-object v4, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 560
    .line 561
    invoke-virtual {v0, v4}, Lwsi;->a(Ljava/util/concurrent/TimeUnit;)J

    .line 562
    .line 563
    .line 564
    iget-object v0, v3, Lacjh;->c:Ljava/util/Map;

    .line 565
    .line 566
    iput-object v14, v3, Lacjh;->c:Ljava/util/Map;

    .line 567
    .line 568
    monitor-exit v3
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_2

    .line 569
    :try_start_d
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 570
    .line 571
    .line 572
    move-result-object v0

    .line 573
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 574
    .line 575
    .line 576
    move-result-object v0

    .line 577
    :goto_8
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 578
    .line 579
    .line 580
    move-result v3

    .line 581
    if-eqz v3, :cond_3f

    .line 582
    .line 583
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 584
    .line 585
    .line 586
    move-result-object v3

    .line 587
    check-cast v3, Ljava/util/Map$Entry;

    .line 588
    .line 589
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 590
    .line 591
    .line 592
    move-result-object v4

    .line 593
    check-cast v4, Ljava/util/concurrent/Executor;

    .line 594
    .line 595
    invoke-interface {v3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 596
    .line 597
    .line 598
    move-result-object v3

    .line 599
    check-cast v3, Lacjv;

    .line 600
    .line 601
    new-instance v3, Lacjg;

    .line 602
    .line 603
    move/from16 v5, v22

    .line 604
    .line 605
    invoke-direct {v3, v5}, Lacjg;-><init>(I)V

    .line 606
    .line 607
    .line 608
    invoke-static {v4, v3}, Lacjh;->a(Ljava/util/concurrent/Executor;Ljava/lang/Runnable;)V
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_e

    .line 609
    .line 610
    .line 611
    const/16 v22, 0x0

    .line 612
    .line 613
    goto :goto_8

    .line 614
    :goto_9
    :try_start_e
    monitor-exit v3
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_2

    .line 615
    :try_start_f
    throw v0
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_e

    .line 616
    :catchall_2
    move-exception v0

    .line 617
    goto :goto_9

    .line 618
    :catchall_3
    move-exception v0

    .line 619
    move-object/from16 v16, v4

    .line 620
    .line 621
    :goto_a
    :try_start_10
    monitor-exit v16
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_4

    .line 622
    :try_start_11
    throw v0

    .line 623
    :catchall_4
    move-exception v0

    .line 624
    goto :goto_a

    .line 625
    :cond_11
    const-string v0, "TYPE_PING streamId != 0"

    .line 626
    .line 627
    const/4 v5, 0x0

    .line 628
    new-array v3, v5, [Ljava/lang/Object;

    .line 629
    .line 630
    invoke-static {v0, v3}, Lacrh;->c(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/IOException;

    .line 631
    .line 632
    .line 633
    move-result-object v0

    .line 634
    throw v0

    .line 635
    :cond_12
    const-string v0, "TYPE_PING length != 8: %s"

    .line 636
    .line 637
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 638
    .line 639
    .line 640
    move-result-object v3

    .line 641
    new-array v4, v7, [Ljava/lang/Object;

    .line 642
    .line 643
    const/16 v22, 0x0

    .line 644
    .line 645
    aput-object v3, v4, v22

    .line 646
    .line 647
    invoke-static {v0, v4}, Lacrh;->c(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/IOException;

    .line 648
    .line 649
    .line 650
    move-result-object v0

    .line 651
    throw v0

    .line 652
    :pswitch_3
    if-eqz v13, :cond_15

    .line 653
    .line 654
    and-int/lit8 v3, v9, 0x8

    .line 655
    .line 656
    if-eqz v3, :cond_13

    .line 657
    .line 658
    invoke-interface {v0}, Ladzi;->d()B

    .line 659
    .line 660
    .line 661
    move-result v3

    .line 662
    and-int/lit16 v3, v3, 0xff

    .line 663
    .line 664
    goto :goto_b

    .line 665
    :cond_13
    const/4 v3, 0x0

    .line 666
    :goto_b
    invoke-interface {v0}, Ladzi;->f()I

    .line 667
    .line 668
    .line 669
    move-result v0

    .line 670
    and-int v0, v0, v16

    .line 671
    .line 672
    add-int/lit8 v5, v5, -0x4

    .line 673
    .line 674
    int-to-short v3, v3

    .line 675
    invoke-static {v5, v9, v3}, Lacrh;->a(IBS)I

    .line 676
    .line 677
    .line 678
    move-result v5

    .line 679
    invoke-virtual {v4, v5, v3, v9, v13}, Lacrf;->a(ISBI)Ljava/util/List;

    .line 680
    .line 681
    .line 682
    move-result-object v3

    .line 683
    iget-object v4, v1, Lacpv;->d:Laaqh;

    .line 684
    .line 685
    invoke-virtual {v4}, Laaqh;->a()Z

    .line 686
    .line 687
    .line 688
    move-result v5

    .line 689
    if-eqz v5, :cond_14

    .line 690
    .line 691
    iget-object v5, v4, Laaqh;->b:Ljava/lang/Object;

    .line 692
    .line 693
    iget-object v4, v4, Laaqh;->a:Ljava/lang/Object;

    .line 694
    .line 695
    const-string v6, "io.grpc.okhttp.OkHttpFrameLogger"

    .line 696
    .line 697
    const-string v7, "logPushPromise"

    .line 698
    .line 699
    const-string v8, "INBOUND"

    .line 700
    .line 701
    invoke-virtual {v3}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 702
    .line 703
    .line 704
    move-result-object v3

    .line 705
    new-instance v9, Ljava/lang/StringBuilder;

    .line 706
    .line 707
    invoke-direct {v9}, Ljava/lang/StringBuilder;-><init>()V

    .line 708
    .line 709
    .line 710
    invoke-virtual {v9, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 711
    .line 712
    .line 713
    const-string v8, " PUSH_PROMISE: streamId="

    .line 714
    .line 715
    invoke-virtual {v9, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 716
    .line 717
    .line 718
    invoke-virtual {v9, v13}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 719
    .line 720
    .line 721
    const-string v8, " promisedStreamId="

    .line 722
    .line 723
    invoke-virtual {v9, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 724
    .line 725
    .line 726
    invoke-virtual {v9, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 727
    .line 728
    .line 729
    const-string v0, " headers="

    .line 730
    .line 731
    invoke-virtual {v9, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 732
    .line 733
    .line 734
    invoke-virtual {v9, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 735
    .line 736
    .line 737
    invoke-virtual {v9}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 738
    .line 739
    .line 740
    move-result-object v0

    .line 741
    check-cast v4, Ljava/util/logging/Level;

    .line 742
    .line 743
    check-cast v5, Ljava/util/logging/Logger;

    .line 744
    .line 745
    invoke-virtual {v5, v4, v6, v7, v0}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 746
    .line 747
    .line 748
    :cond_14
    iget-object v0, v1, Lacpv;->b:Lacpx;

    .line 749
    .line 750
    iget-object v3, v0, Lacpx;->m:Ljava/lang/Object;

    .line 751
    .line 752
    monitor-enter v3
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_e

    .line 753
    :try_start_12
    iget-object v0, v0, Lacpx;->k:Lacpg;

    .line 754
    .line 755
    sget-object v4, Lacqx;->b:Lacqx;

    .line 756
    .line 757
    invoke-virtual {v0, v13, v4}, Lacpg;->e(ILacqx;)V

    .line 758
    .line 759
    .line 760
    monitor-exit v3

    .line 761
    goto/16 :goto_24

    .line 762
    .line 763
    :goto_c
    monitor-exit v3
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_5

    .line 764
    :try_start_13
    throw v0

    .line 765
    :catchall_5
    move-exception v0

    .line 766
    goto :goto_c

    .line 767
    :cond_15
    const-string v0, "PROTOCOL_ERROR: TYPE_PUSH_PROMISE streamId == 0"

    .line 768
    .line 769
    const/4 v5, 0x0

    .line 770
    new-array v3, v5, [Ljava/lang/Object;

    .line 771
    .line 772
    invoke-static {v0, v3}, Lacrh;->c(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/IOException;

    .line 773
    .line 774
    .line 775
    move-result-object v0

    .line 776
    throw v0

    .line 777
    :pswitch_4
    if-nez v13, :cond_23

    .line 778
    .line 779
    and-int/lit8 v9, v9, 0x1

    .line 780
    .line 781
    if-eqz v9, :cond_16

    .line 782
    .line 783
    if-eqz v5, :cond_3f

    .line 784
    .line 785
    const-string v0, "FRAME_SIZE_ERROR ack frame should be empty!"

    .line 786
    .line 787
    const/4 v5, 0x0

    .line 788
    new-array v3, v5, [Ljava/lang/Object;

    .line 789
    .line 790
    invoke-static {v0, v3}, Lacrh;->c(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/IOException;

    .line 791
    .line 792
    .line 793
    move-result-object v0

    .line 794
    throw v0

    .line 795
    :cond_16
    rem-int/lit8 v3, v5, 0x6

    .line 796
    .line 797
    if-nez v3, :cond_22

    .line 798
    .line 799
    new-instance v3, Laejl;

    .line 800
    .line 801
    invoke-direct {v3, v14}, Laejl;-><init>([B)V

    .line 802
    .line 803
    .line 804
    const/4 v8, 0x0

    .line 805
    :goto_d
    const/4 v9, 0x7

    .line 806
    if-ge v8, v5, :cond_1a

    .line 807
    .line 808
    invoke-interface {v0}, Ladzi;->x()S

    .line 809
    .line 810
    .line 811
    move-result v10

    .line 812
    invoke-interface {v0}, Ladzi;->f()I

    .line 813
    .line 814
    .line 815
    move-result v13

    .line 816
    packed-switch v10, :pswitch_data_1

    .line 817
    .line 818
    .line 819
    goto :goto_f

    .line 820
    :pswitch_5
    if-lt v13, v6, :cond_17

    .line 821
    .line 822
    const v9, 0xffffff

    .line 823
    .line 824
    .line 825
    if-le v13, v9, :cond_18

    .line 826
    .line 827
    :cond_17
    const-string v0, "PROTOCOL_ERROR SETTINGS_MAX_FRAME_SIZE: %s"

    .line 828
    .line 829
    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 830
    .line 831
    .line 832
    move-result-object v3

    .line 833
    new-array v4, v7, [Ljava/lang/Object;

    .line 834
    .line 835
    const/16 v22, 0x0

    .line 836
    .line 837
    aput-object v3, v4, v22

    .line 838
    .line 839
    invoke-static {v0, v4}, Lacrh;->c(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/IOException;

    .line 840
    .line 841
    .line 842
    move-result-object v0

    .line 843
    throw v0

    .line 844
    :pswitch_6
    if-gez v13, :cond_19

    .line 845
    .line 846
    const-string v0, "PROTOCOL_ERROR SETTINGS_INITIAL_WINDOW_SIZE > 2^31 - 1"

    .line 847
    .line 848
    const/4 v5, 0x0

    .line 849
    new-array v3, v5, [Ljava/lang/Object;

    .line 850
    .line 851
    invoke-static {v0, v3}, Lacrh;->c(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/IOException;

    .line 852
    .line 853
    .line 854
    move-result-object v0

    .line 855
    throw v0

    .line 856
    :pswitch_7
    move v9, v11

    .line 857
    goto :goto_e

    .line 858
    :pswitch_8
    if-eqz v13, :cond_18

    .line 859
    .line 860
    if-eq v13, v7, :cond_18

    .line 861
    .line 862
    const-string v0, "PROTOCOL_ERROR SETTINGS_ENABLE_PUSH != 0 or 1"

    .line 863
    .line 864
    const/4 v5, 0x0

    .line 865
    new-array v3, v5, [Ljava/lang/Object;

    .line 866
    .line 867
    invoke-static {v0, v3}, Lacrh;->c(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/IOException;

    .line 868
    .line 869
    .line 870
    move-result-object v0

    .line 871
    throw v0

    .line 872
    :cond_18
    :pswitch_9
    move v9, v10

    .line 873
    :cond_19
    :goto_e
    invoke-virtual {v3, v9, v13}, Laejl;->f(II)V

    .line 874
    .line 875
    .line 876
    :goto_f
    add-int/lit8 v8, v8, 0x6

    .line 877
    .line 878
    goto :goto_d

    .line 879
    :cond_1a
    iget-object v0, v1, Lacpv;->d:Laaqh;

    .line 880
    .line 881
    invoke-virtual {v0, v7, v3}, Laaqh;->h(ILaejl;)V

    .line 882
    .line 883
    .line 884
    iget-object v5, v1, Lacpv;->b:Lacpx;

    .line 885
    .line 886
    iget-object v6, v5, Lacpx;->m:Ljava/lang/Object;

    .line 887
    .line 888
    monitor-enter v6
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_e

    .line 889
    :try_start_14
    invoke-virtual {v3, v11}, Laejl;->e(I)Z

    .line 890
    .line 891
    .line 892
    move-result v0

    .line 893
    if-eqz v0, :cond_1b

    .line 894
    .line 895
    invoke-virtual {v3, v11}, Laejl;->c(I)I

    .line 896
    .line 897
    .line 898
    move-result v0

    .line 899
    iput v0, v5, Lacpx;->z:I

    .line 900
    .line 901
    :cond_1b
    invoke-virtual {v3, v9}, Laejl;->e(I)Z

    .line 902
    .line 903
    .line 904
    move-result v0

    .line 905
    if-eqz v0, :cond_1e

    .line 906
    .line 907
    invoke-virtual {v3, v9}, Laejl;->c(I)I

    .line 908
    .line 909
    .line 910
    move-result v0

    .line 911
    iget-object v8, v5, Lacpx;->l:Lacqi;

    .line 912
    .line 913
    if-ltz v0, :cond_1d

    .line 914
    .line 915
    iget v9, v8, Lacqi;->c:I

    .line 916
    .line 917
    sub-int v9, v0, v9

    .line 918
    .line 919
    iput v0, v8, Lacqi;->c:I

    .line 920
    .line 921
    iget-object v0, v8, Lacqi;->a:Lacqh;

    .line 922
    .line 923
    invoke-interface {v0}, Lacqh;->s()[Lacqg;

    .line 924
    .line 925
    .line 926
    move-result-object v0

    .line 927
    array-length v8, v0

    .line 928
    const/4 v10, 0x0

    .line 929
    :goto_10
    if-ge v10, v8, :cond_1c

    .line 930
    .line 931
    aget-object v11, v0, v10

    .line 932
    .line 933
    invoke-virtual {v11, v9}, Lacqg;->e(I)V

    .line 934
    .line 935
    .line 936
    add-int/lit8 v10, v10, 0x1

    .line 937
    .line 938
    goto :goto_10

    .line 939
    :cond_1c
    if-lez v9, :cond_1e

    .line 940
    .line 941
    move v8, v7

    .line 942
    goto :goto_11

    .line 943
    :cond_1d
    new-instance v3, Ljava/lang/IllegalArgumentException;

    .line 944
    .line 945
    const-string v4, "Invalid initial window size: "

    .line 946
    .line 947
    invoke-static {v0, v4}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 948
    .line 949
    .line 950
    move-result-object v0

    .line 951
    invoke-direct {v3, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 952
    .line 953
    .line 954
    throw v3

    .line 955
    :cond_1e
    const/4 v8, 0x0

    .line 956
    :goto_11
    iget-boolean v0, v1, Lacpv;->a:Z

    .line 957
    .line 958
    if-eqz v0, :cond_1f

    .line 959
    .line 960
    iget-object v0, v5, Lacpx;->j:Laclf;

    .line 961
    .line 962
    iget-object v9, v5, Lacpx;->r:Labyv;

    .line 963
    .line 964
    invoke-interface {v0}, Laclf;->g()V

    .line 965
    .line 966
    .line 967
    iput-object v9, v5, Lacpx;->r:Labyv;

    .line 968
    .line 969
    iget-object v0, v5, Lacpx;->j:Laclf;

    .line 970
    .line 971
    invoke-interface {v0}, Laclf;->b()V

    .line 972
    .line 973
    .line 974
    const/4 v9, 0x0

    .line 975
    iput-boolean v9, v1, Lacpv;->a:Z

    .line 976
    .line 977
    :cond_1f
    iget-object v9, v5, Lacpx;->k:Lacpg;

    .line 978
    .line 979
    iget-object v0, v9, Lacpg;->c:Laaqh;

    .line 980
    .line 981
    invoke-virtual {v0}, Laaqh;->a()Z

    .line 982
    .line 983
    .line 984
    move-result v10

    .line 985
    if-eqz v10, :cond_20

    .line 986
    .line 987
    iget-object v10, v0, Laaqh;->b:Ljava/lang/Object;

    .line 988
    .line 989
    iget-object v0, v0, Laaqh;->a:Ljava/lang/Object;

    .line 990
    .line 991
    invoke-static {v12}, Lzvx;->f(I)Ljava/lang/String;

    .line 992
    .line 993
    .line 994
    move-result-object v11

    .line 995
    const-string v12, " SETTINGS: ack=true"

    .line 996
    .line 997
    invoke-virtual {v11, v12}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 998
    .line 999
    .line 1000
    move-result-object v11

    .line 1001
    const-string v12, "logSettingsAck"

    .line 1002
    .line 1003
    const-string v13, "io.grpc.okhttp.OkHttpFrameLogger"

    .line 1004
    .line 1005
    check-cast v0, Ljava/util/logging/Level;

    .line 1006
    .line 1007
    check-cast v10, Ljava/util/logging/Logger;

    .line 1008
    .line 1009
    invoke-virtual {v10, v0, v13, v12, v11}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
    :try_end_14
    .catchall {:try_start_14 .. :try_end_14} :catchall_6

    .line 1010
    .line 1011
    .line 1012
    :cond_20
    :try_start_15
    iget-object v0, v9, Lacpg;->b:Lacqy;

    .line 1013
    .line 1014
    move-object v10, v0

    .line 1015
    check-cast v10, Lacph;

    .line 1016
    .line 1017
    iget-object v10, v10, Lacph;->b:Lacpe;

    .line 1018
    .line 1019
    iget v11, v10, Lacpe;->h:I

    .line 1020
    .line 1021
    add-int/2addr v11, v7

    .line 1022
    iput v11, v10, Lacpe;->h:I

    .line 1023
    .line 1024
    check-cast v0, Lacph;

    .line 1025
    .line 1026
    iget-object v0, v0, Lacph;->a:Lacqy;

    .line 1027
    .line 1028
    invoke-interface {v0, v3}, Lacqy;->i(Laejl;)V
    :try_end_15
    .catch Ljava/io/IOException; {:try_start_15 .. :try_end_15} :catch_0
    .catchall {:try_start_15 .. :try_end_15} :catchall_6

    .line 1029
    .line 1030
    .line 1031
    goto :goto_12

    .line 1032
    :catch_0
    move-exception v0

    .line 1033
    :try_start_16
    iget-object v7, v9, Lacpg;->a:Lacpf;

    .line 1034
    .line 1035
    invoke-interface {v7, v0}, Lacpf;->e(Ljava/lang/Throwable;)V

    .line 1036
    .line 1037
    .line 1038
    :goto_12
    if-eqz v8, :cond_21

    .line 1039
    .line 1040
    iget-object v0, v5, Lacpx;->l:Lacqi;

    .line 1041
    .line 1042
    invoke-virtual {v0}, Lacqi;->c()V

    .line 1043
    .line 1044
    .line 1045
    :cond_21
    invoke-virtual {v5}, Lacpx;->p()Z

    .line 1046
    .line 1047
    .line 1048
    monitor-exit v6
    :try_end_16
    .catchall {:try_start_16 .. :try_end_16} :catchall_6

    .line 1049
    :try_start_17
    invoke-virtual {v3}, Laejl;->d()I

    .line 1050
    .line 1051
    .line 1052
    move-result v0

    .line 1053
    if-ltz v0, :cond_3f

    .line 1054
    .line 1055
    iget-object v0, v4, Lacrf;->b:Lacra;

    .line 1056
    .line 1057
    invoke-virtual {v3}, Laejl;->d()I

    .line 1058
    .line 1059
    .line 1060
    move-result v3

    .line 1061
    iput v3, v0, Lacra;->c:I

    .line 1062
    .line 1063
    iput v3, v0, Lacra;->d:I

    .line 1064
    .line 1065
    invoke-virtual {v0}, Lacra;->e()V
    :try_end_17
    .catchall {:try_start_17 .. :try_end_17} :catchall_e

    .line 1066
    .line 1067
    .line 1068
    goto/16 :goto_24

    .line 1069
    .line 1070
    :goto_13
    :try_start_18
    monitor-exit v6
    :try_end_18
    .catchall {:try_start_18 .. :try_end_18} :catchall_6

    .line 1071
    :try_start_19
    throw v0

    .line 1072
    :catchall_6
    move-exception v0

    .line 1073
    goto :goto_13

    .line 1074
    :cond_22
    const-string v0, "TYPE_SETTINGS length %% 6 != 0: %s"

    .line 1075
    .line 1076
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1077
    .line 1078
    .line 1079
    move-result-object v3

    .line 1080
    new-array v4, v7, [Ljava/lang/Object;

    .line 1081
    .line 1082
    const/16 v22, 0x0

    .line 1083
    .line 1084
    aput-object v3, v4, v22

    .line 1085
    .line 1086
    invoke-static {v0, v4}, Lacrh;->c(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/IOException;

    .line 1087
    .line 1088
    .line 1089
    move-result-object v0

    .line 1090
    throw v0

    .line 1091
    :cond_23
    const-string v0, "TYPE_SETTINGS streamId != 0"

    .line 1092
    .line 1093
    const/4 v5, 0x0

    .line 1094
    new-array v3, v5, [Ljava/lang/Object;

    .line 1095
    .line 1096
    invoke-static {v0, v3}, Lacrh;->c(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/IOException;

    .line 1097
    .line 1098
    .line 1099
    move-result-object v0

    .line 1100
    throw v0

    .line 1101
    :pswitch_a
    if-ne v5, v11, :cond_29

    .line 1102
    .line 1103
    if-eqz v13, :cond_28

    .line 1104
    .line 1105
    invoke-interface {v0}, Ladzi;->f()I

    .line 1106
    .line 1107
    .line 1108
    move-result v0

    .line 1109
    invoke-static {v0}, Lacqx;->a(I)Lacqx;

    .line 1110
    .line 1111
    .line 1112
    move-result-object v3

    .line 1113
    if-eqz v3, :cond_27

    .line 1114
    .line 1115
    iget-object v0, v1, Lacpv;->d:Laaqh;

    .line 1116
    .line 1117
    invoke-virtual {v0, v7, v13, v3}, Laaqh;->e(IILacqx;)V

    .line 1118
    .line 1119
    .line 1120
    invoke-static {v3}, Lacpx;->g(Lacqx;)Lacdg;

    .line 1121
    .line 1122
    .line 1123
    move-result-object v0

    .line 1124
    const-string v4, "Rst Stream"

    .line 1125
    .line 1126
    invoke-virtual {v0, v4}, Lacdg;->a(Ljava/lang/String;)Lacdg;

    .line 1127
    .line 1128
    .line 1129
    move-result-object v14

    .line 1130
    iget-object v0, v14, Lacdg;->o:Lacdd;

    .line 1131
    .line 1132
    sget-object v4, Lacdd;->b:Lacdd;

    .line 1133
    .line 1134
    if-eq v0, v4, :cond_24

    .line 1135
    .line 1136
    sget-object v4, Lacdd;->e:Lacdd;

    .line 1137
    .line 1138
    if-eq v0, v4, :cond_24

    .line 1139
    .line 1140
    const/16 v16, 0x0

    .line 1141
    .line 1142
    goto :goto_14

    .line 1143
    :cond_24
    move/from16 v16, v7

    .line 1144
    .line 1145
    :goto_14
    iget-object v12, v1, Lacpv;->b:Lacpx;

    .line 1146
    .line 1147
    iget-object v4, v12, Lacpx;->m:Ljava/lang/Object;

    .line 1148
    .line 1149
    monitor-enter v4
    :try_end_19
    .catchall {:try_start_19 .. :try_end_19} :catchall_e

    .line 1150
    :try_start_1a
    iget-object v0, v12, Lacpx;->n:Ljava/util/Map;

    .line 1151
    .line 1152
    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1153
    .line 1154
    .line 1155
    move-result-object v5

    .line 1156
    invoke-interface {v0, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1157
    .line 1158
    .line 1159
    move-result-object v0

    .line 1160
    check-cast v0, Lacpr;

    .line 1161
    .line 1162
    if-eqz v0, :cond_26

    .line 1163
    .line 1164
    iget-object v0, v0, Lacpr;->f:Lacpq;

    .line 1165
    .line 1166
    iget-object v0, v0, Lacpq;->v:Lacsp;

    .line 1167
    .line 1168
    sget v0, Lacso;->a:I

    .line 1169
    .line 1170
    sget-object v0, Lacqx;->k:Lacqx;

    .line 1171
    .line 1172
    if-ne v3, v0, :cond_25

    .line 1173
    .line 1174
    sget-object v0, Lachc;->b:Lachc;

    .line 1175
    .line 1176
    goto :goto_15

    .line 1177
    :cond_25
    sget-object v0, Lachc;->a:Lachc;

    .line 1178
    .line 1179
    :goto_15
    move-object v15, v0

    .line 1180
    const/16 v17, 0x0

    .line 1181
    .line 1182
    const/16 v18, 0x0

    .line 1183
    .line 1184
    invoke-virtual/range {v12 .. v18}, Lacpx;->i(ILacdg;Lachc;ZLacqx;Lacca;)V

    .line 1185
    .line 1186
    .line 1187
    :cond_26
    monitor-exit v4

    .line 1188
    goto/16 :goto_24

    .line 1189
    .line 1190
    :goto_16
    monitor-exit v4
    :try_end_1a
    .catchall {:try_start_1a .. :try_end_1a} :catchall_7

    .line 1191
    :try_start_1b
    throw v0

    .line 1192
    :catchall_7
    move-exception v0

    .line 1193
    goto :goto_16

    .line 1194
    :cond_27
    const-string v3, "TYPE_RST_STREAM unexpected error code: %d"

    .line 1195
    .line 1196
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1197
    .line 1198
    .line 1199
    move-result-object v0

    .line 1200
    new-array v4, v7, [Ljava/lang/Object;

    .line 1201
    .line 1202
    const/16 v22, 0x0

    .line 1203
    .line 1204
    aput-object v0, v4, v22

    .line 1205
    .line 1206
    invoke-static {v3, v4}, Lacrh;->c(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/IOException;

    .line 1207
    .line 1208
    .line 1209
    move-result-object v0

    .line 1210
    throw v0

    .line 1211
    :cond_28
    const-string v0, "TYPE_RST_STREAM streamId == 0"

    .line 1212
    .line 1213
    const/4 v5, 0x0

    .line 1214
    new-array v3, v5, [Ljava/lang/Object;

    .line 1215
    .line 1216
    invoke-static {v0, v3}, Lacrh;->c(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/IOException;

    .line 1217
    .line 1218
    .line 1219
    move-result-object v0

    .line 1220
    throw v0

    .line 1221
    :cond_29
    const-string v0, "TYPE_RST_STREAM length: %d != 4"

    .line 1222
    .line 1223
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1224
    .line 1225
    .line 1226
    move-result-object v3

    .line 1227
    new-array v4, v7, [Ljava/lang/Object;

    .line 1228
    .line 1229
    const/16 v22, 0x0

    .line 1230
    .line 1231
    aput-object v3, v4, v22

    .line 1232
    .line 1233
    invoke-static {v0, v4}, Lacrh;->c(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/IOException;

    .line 1234
    .line 1235
    .line 1236
    move-result-object v0

    .line 1237
    throw v0

    .line 1238
    :pswitch_b
    const/4 v0, 0x5

    .line 1239
    if-ne v5, v0, :cond_2b

    .line 1240
    .line 1241
    if-eqz v13, :cond_2a

    .line 1242
    .line 1243
    invoke-virtual {v4}, Lacrf;->b()V

    .line 1244
    .line 1245
    .line 1246
    goto/16 :goto_24

    .line 1247
    .line 1248
    :cond_2a
    const-string v0, "TYPE_PRIORITY streamId == 0"

    .line 1249
    .line 1250
    const/4 v5, 0x0

    .line 1251
    new-array v3, v5, [Ljava/lang/Object;

    .line 1252
    .line 1253
    invoke-static {v0, v3}, Lacrh;->c(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/IOException;

    .line 1254
    .line 1255
    .line 1256
    move-result-object v0

    .line 1257
    throw v0

    .line 1258
    :cond_2b
    const-string v0, "TYPE_PRIORITY length: %d != 5"

    .line 1259
    .line 1260
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1261
    .line 1262
    .line 1263
    move-result-object v3

    .line 1264
    new-array v4, v7, [Ljava/lang/Object;

    .line 1265
    .line 1266
    const/16 v22, 0x0

    .line 1267
    .line 1268
    aput-object v3, v4, v22

    .line 1269
    .line 1270
    invoke-static {v0, v4}, Lacrh;->c(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/IOException;

    .line 1271
    .line 1272
    .line 1273
    move-result-object v0

    .line 1274
    throw v0

    .line 1275
    :pswitch_c
    if-eqz v13, :cond_38

    .line 1276
    .line 1277
    and-int/lit8 v3, v9, 0x1

    .line 1278
    .line 1279
    and-int/lit8 v6, v9, 0x8

    .line 1280
    .line 1281
    if-eqz v6, :cond_2c

    .line 1282
    .line 1283
    invoke-interface {v0}, Ladzi;->d()B

    .line 1284
    .line 1285
    .line 1286
    move-result v0

    .line 1287
    and-int/lit16 v0, v0, 0xff

    .line 1288
    .line 1289
    goto :goto_17

    .line 1290
    :cond_2c
    const/4 v0, 0x0

    .line 1291
    :goto_17
    and-int/lit8 v6, v9, 0x20

    .line 1292
    .line 1293
    if-eqz v6, :cond_2d

    .line 1294
    .line 1295
    invoke-virtual {v4}, Lacrf;->b()V

    .line 1296
    .line 1297
    .line 1298
    add-int/lit8 v5, v5, -0x5

    .line 1299
    .line 1300
    :cond_2d
    int-to-short v0, v0

    .line 1301
    invoke-static {v5, v9, v0}, Lacrh;->a(IBS)I

    .line 1302
    .line 1303
    .line 1304
    move-result v5

    .line 1305
    invoke-virtual {v4, v5, v0, v9, v13}, Lacrf;->a(ISBI)Ljava/util/List;

    .line 1306
    .line 1307
    .line 1308
    move-result-object v0

    .line 1309
    iget-object v4, v1, Lacpv;->d:Laaqh;

    .line 1310
    .line 1311
    invoke-virtual {v4}, Laaqh;->a()Z

    .line 1312
    .line 1313
    .line 1314
    move-result v5

    .line 1315
    if-eqz v5, :cond_2f

    .line 1316
    .line 1317
    iget-object v5, v4, Laaqh;->b:Ljava/lang/Object;

    .line 1318
    .line 1319
    iget-object v4, v4, Laaqh;->a:Ljava/lang/Object;

    .line 1320
    .line 1321
    const-string v6, "io.grpc.okhttp.OkHttpFrameLogger"

    .line 1322
    .line 1323
    const-string v8, "logHeaders"

    .line 1324
    .line 1325
    const-string v9, "INBOUND"

    .line 1326
    .line 1327
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 1328
    .line 1329
    .line 1330
    move-result-object v10

    .line 1331
    new-instance v11, Ljava/lang/StringBuilder;

    .line 1332
    .line 1333
    invoke-direct {v11}, Ljava/lang/StringBuilder;-><init>()V

    .line 1334
    .line 1335
    .line 1336
    invoke-virtual {v11, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1337
    .line 1338
    .line 1339
    const-string v9, " HEADERS: streamId="

    .line 1340
    .line 1341
    invoke-virtual {v11, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1342
    .line 1343
    .line 1344
    invoke-virtual {v11, v13}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 1345
    .line 1346
    .line 1347
    const-string v9, " headers="

    .line 1348
    .line 1349
    invoke-virtual {v11, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1350
    .line 1351
    .line 1352
    invoke-virtual {v11, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1353
    .line 1354
    .line 1355
    const-string v9, " endStream="

    .line 1356
    .line 1357
    invoke-virtual {v11, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1358
    .line 1359
    .line 1360
    if-eq v7, v3, :cond_2e

    .line 1361
    .line 1362
    const/4 v9, 0x0

    .line 1363
    goto :goto_18

    .line 1364
    :cond_2e
    move v9, v7

    .line 1365
    :goto_18
    invoke-virtual {v11, v9}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 1366
    .line 1367
    .line 1368
    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1369
    .line 1370
    .line 1371
    move-result-object v9

    .line 1372
    check-cast v4, Ljava/util/logging/Level;

    .line 1373
    .line 1374
    check-cast v5, Ljava/util/logging/Logger;

    .line 1375
    .line 1376
    invoke-virtual {v5, v4, v6, v8, v9}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 1377
    .line 1378
    .line 1379
    :cond_2f
    iget-object v4, v1, Lacpv;->b:Lacpx;

    .line 1380
    .line 1381
    iget v5, v4, Lacpx;->H:I

    .line 1382
    .line 1383
    move/from16 v6, v16

    .line 1384
    .line 1385
    if-eq v5, v6, :cond_32

    .line 1386
    .line 1387
    move-wide/from16 v10, v18

    .line 1388
    .line 1389
    const/4 v6, 0x0

    .line 1390
    :goto_19
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 1391
    .line 1392
    .line 1393
    move-result v8

    .line 1394
    if-ge v6, v8, :cond_30

    .line 1395
    .line 1396
    invoke-interface {v0, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1397
    .line 1398
    .line 1399
    move-result-object v8

    .line 1400
    check-cast v8, Lacqz;

    .line 1401
    .line 1402
    iget-object v9, v8, Lacqz;->f:Ladzj;

    .line 1403
    .line 1404
    invoke-virtual {v9}, Ladzj;->c()I

    .line 1405
    .line 1406
    .line 1407
    move-result v9

    .line 1408
    add-int/lit8 v9, v9, 0x20

    .line 1409
    .line 1410
    iget-object v8, v8, Lacqz;->g:Ladzj;

    .line 1411
    .line 1412
    invoke-virtual {v8}, Ladzj;->c()I

    .line 1413
    .line 1414
    .line 1415
    move-result v8

    .line 1416
    add-int/2addr v9, v8

    .line 1417
    int-to-long v8, v9

    .line 1418
    add-long/2addr v10, v8

    .line 1419
    add-int/lit8 v6, v6, 0x1

    .line 1420
    .line 1421
    goto :goto_19

    .line 1422
    :cond_30
    move-wide/from16 v8, v20

    .line 1423
    .line 1424
    invoke-static {v10, v11, v8, v9}, Ljava/lang/Math;->min(JJ)J

    .line 1425
    .line 1426
    .line 1427
    move-result-wide v8

    .line 1428
    long-to-int v6, v8

    .line 1429
    if-le v6, v5, :cond_32

    .line 1430
    .line 1431
    sget-object v8, Lacdg;->h:Lacdg;

    .line 1432
    .line 1433
    sget-object v9, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 1434
    .line 1435
    const-string v10, "Response %s metadata larger than %d: %d"

    .line 1436
    .line 1437
    const-string v11, "trailer"

    .line 1438
    .line 1439
    const-string v14, "header"

    .line 1440
    .line 1441
    if-eq v7, v3, :cond_31

    .line 1442
    .line 1443
    move-object v11, v14

    .line 1444
    :cond_31
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1445
    .line 1446
    .line 1447
    move-result-object v5

    .line 1448
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1449
    .line 1450
    .line 1451
    move-result-object v6

    .line 1452
    const/4 v14, 0x3

    .line 1453
    new-array v14, v14, [Ljava/lang/Object;

    .line 1454
    .line 1455
    const/16 v22, 0x0

    .line 1456
    .line 1457
    aput-object v11, v14, v22

    .line 1458
    .line 1459
    aput-object v5, v14, v7

    .line 1460
    .line 1461
    aput-object v6, v14, v12

    .line 1462
    .line 1463
    invoke-static {v9, v10, v14}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 1464
    .line 1465
    .line 1466
    move-result-object v5

    .line 1467
    invoke-virtual {v8, v5}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 1468
    .line 1469
    .line 1470
    move-result-object v14

    .line 1471
    :cond_32
    iget-object v5, v4, Lacpx;->m:Ljava/lang/Object;

    .line 1472
    .line 1473
    monitor-enter v5
    :try_end_1b
    .catchall {:try_start_1b .. :try_end_1b} :catchall_e

    .line 1474
    :try_start_1c
    iget-object v6, v4, Lacpx;->n:Ljava/util/Map;

    .line 1475
    .line 1476
    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1477
    .line 1478
    .line 1479
    move-result-object v8

    .line 1480
    invoke-interface {v6, v8}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1481
    .line 1482
    .line 1483
    move-result-object v6

    .line 1484
    check-cast v6, Lacpr;

    .line 1485
    .line 1486
    if-nez v6, :cond_33

    .line 1487
    .line 1488
    invoke-virtual {v4, v13}, Lacpx;->o(I)Z

    .line 1489
    .line 1490
    .line 1491
    move-result v0

    .line 1492
    if-eqz v0, :cond_37

    .line 1493
    .line 1494
    iget-object v0, v4, Lacpx;->k:Lacpg;

    .line 1495
    .line 1496
    sget-object v3, Lacqx;->i:Lacqx;

    .line 1497
    .line 1498
    invoke-virtual {v0, v13, v3}, Lacpg;->e(ILacqx;)V

    .line 1499
    .line 1500
    .line 1501
    goto :goto_1a

    .line 1502
    :cond_33
    if-nez v14, :cond_35

    .line 1503
    .line 1504
    iget-object v6, v6, Lacpr;->f:Lacpq;

    .line 1505
    .line 1506
    iget-object v7, v6, Lacpq;->v:Lacsp;

    .line 1507
    .line 1508
    sget v7, Lacso;->a:I

    .line 1509
    .line 1510
    if-eqz v3, :cond_34

    .line 1511
    .line 1512
    invoke-static {v0}, Lacqj;->a(Ljava/util/List;)[[B

    .line 1513
    .line 1514
    .line 1515
    move-result-object v0

    .line 1516
    sget-object v3, Lacam;->a:Ljava/nio/charset/Charset;

    .line 1517
    .line 1518
    new-instance v3, Lacca;

    .line 1519
    .line 1520
    invoke-direct {v3, v0}, Lacca;-><init>([[B)V

    .line 1521
    .line 1522
    .line 1523
    invoke-virtual {v6, v3}, Lacjf;->p(Lacca;)V

    .line 1524
    .line 1525
    .line 1526
    goto :goto_1a

    .line 1527
    :cond_34
    invoke-static {v0}, Lacqj;->a(Ljava/util/List;)[[B

    .line 1528
    .line 1529
    .line 1530
    move-result-object v0

    .line 1531
    sget-object v3, Lacam;->a:Ljava/nio/charset/Charset;

    .line 1532
    .line 1533
    new-instance v3, Lacca;

    .line 1534
    .line 1535
    invoke-direct {v3, v0}, Lacca;-><init>([[B)V

    .line 1536
    .line 1537
    .line 1538
    invoke-virtual {v6, v3}, Lacjf;->o(Lacca;)V

    .line 1539
    .line 1540
    .line 1541
    goto :goto_1a

    .line 1542
    :cond_35
    if-nez v3, :cond_36

    .line 1543
    .line 1544
    iget-object v0, v4, Lacpx;->k:Lacpg;

    .line 1545
    .line 1546
    sget-object v3, Lacqx;->l:Lacqx;

    .line 1547
    .line 1548
    invoke-virtual {v0, v13, v3}, Lacpg;->e(ILacqx;)V

    .line 1549
    .line 1550
    .line 1551
    :cond_36
    iget-object v0, v6, Lacpr;->f:Lacpq;

    .line 1552
    .line 1553
    new-instance v3, Lacca;

    .line 1554
    .line 1555
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 1556
    .line 1557
    .line 1558
    const/4 v9, 0x0

    .line 1559
    invoke-virtual {v0, v14, v9, v3}, Lacgf;->l(Lacdg;ZLacca;)V

    .line 1560
    .line 1561
    .line 1562
    :goto_1a
    const/4 v7, 0x0

    .line 1563
    :cond_37
    monitor-exit v5
    :try_end_1c
    .catchall {:try_start_1c .. :try_end_1c} :catchall_8

    .line 1564
    if-eqz v7, :cond_3f

    .line 1565
    .line 1566
    :try_start_1d
    sget-object v0, Lacqx;->b:Lacqx;

    .line 1567
    .line 1568
    const-string v3, "Received header for unknown stream: "

    .line 1569
    .line 1570
    invoke-static {v13, v3}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 1571
    .line 1572
    .line 1573
    move-result-object v3

    .line 1574
    invoke-virtual {v4, v0, v3}, Lacpx;->k(Lacqx;Ljava/lang/String;)V
    :try_end_1d
    .catchall {:try_start_1d .. :try_end_1d} :catchall_e

    .line 1575
    .line 1576
    .line 1577
    goto/16 :goto_24

    .line 1578
    .line 1579
    :goto_1b
    :try_start_1e
    monitor-exit v5
    :try_end_1e
    .catchall {:try_start_1e .. :try_end_1e} :catchall_8

    .line 1580
    :try_start_1f
    throw v0

    .line 1581
    :catchall_8
    move-exception v0

    .line 1582
    goto :goto_1b

    .line 1583
    :cond_38
    const-string v0, "PROTOCOL_ERROR: TYPE_HEADERS streamId == 0"

    .line 1584
    .line 1585
    const/4 v5, 0x0

    .line 1586
    new-array v3, v5, [Ljava/lang/Object;

    .line 1587
    .line 1588
    invoke-static {v0, v3}, Lacrh;->c(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/IOException;

    .line 1589
    .line 1590
    .line 1591
    move-result-object v0

    .line 1592
    throw v0

    .line 1593
    :pswitch_d
    and-int/lit8 v3, v9, 0x1

    .line 1594
    .line 1595
    and-int/lit8 v4, v9, 0x20

    .line 1596
    .line 1597
    if-nez v4, :cond_3e

    .line 1598
    .line 1599
    and-int/lit8 v4, v9, 0x8

    .line 1600
    .line 1601
    if-eqz v4, :cond_39

    .line 1602
    .line 1603
    invoke-interface {v0}, Ladzi;->d()B

    .line 1604
    .line 1605
    .line 1606
    move-result v4

    .line 1607
    and-int/lit16 v4, v4, 0xff

    .line 1608
    .line 1609
    goto :goto_1c

    .line 1610
    :cond_39
    const/4 v4, 0x0

    .line 1611
    :goto_1c
    int-to-short v6, v4

    .line 1612
    invoke-static {v5, v9, v6}, Lacrh;->a(IBS)I

    .line 1613
    .line 1614
    .line 1615
    move-result v16

    .line 1616
    iget-object v12, v1, Lacpv;->d:Laaqh;

    .line 1617
    .line 1618
    move-object v6, v0

    .line 1619
    check-cast v6, Laeai;

    .line 1620
    .line 1621
    iget-object v15, v6, Laeai;->b:Ladzg;

    .line 1622
    .line 1623
    if-eq v7, v3, :cond_3a

    .line 1624
    .line 1625
    const/16 v17, 0x0

    .line 1626
    .line 1627
    goto :goto_1d

    .line 1628
    :cond_3a
    move/from16 v17, v7

    .line 1629
    .line 1630
    :goto_1d
    move v14, v13

    .line 1631
    const/4 v13, 0x1

    .line 1632
    invoke-virtual/range {v12 .. v17}, Laaqh;->b(IILadzg;IZ)V

    .line 1633
    .line 1634
    .line 1635
    move v13, v14

    .line 1636
    move/from16 v3, v16

    .line 1637
    .line 1638
    move/from16 v7, v17

    .line 1639
    .line 1640
    iget-object v6, v1, Lacpv;->b:Lacpx;

    .line 1641
    .line 1642
    iget-object v8, v6, Lacpx;->m:Ljava/lang/Object;

    .line 1643
    .line 1644
    monitor-enter v8
    :try_end_1f
    .catchall {:try_start_1f .. :try_end_1f} :catchall_e

    .line 1645
    :try_start_20
    iget-object v9, v6, Lacpx;->n:Ljava/util/Map;

    .line 1646
    .line 1647
    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1648
    .line 1649
    .line 1650
    move-result-object v10

    .line 1651
    invoke-interface {v9, v10}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1652
    .line 1653
    .line 1654
    move-result-object v9

    .line 1655
    check-cast v9, Lacpr;

    .line 1656
    .line 1657
    monitor-exit v8
    :try_end_20
    .catchall {:try_start_20 .. :try_end_20} :catchall_c

    .line 1658
    if-nez v9, :cond_3c

    .line 1659
    .line 1660
    :try_start_21
    invoke-virtual {v6, v13}, Lacpx;->o(I)Z

    .line 1661
    .line 1662
    .line 1663
    move-result v7

    .line 1664
    if-eqz v7, :cond_3b

    .line 1665
    .line 1666
    monitor-enter v8
    :try_end_21
    .catchall {:try_start_21 .. :try_end_21} :catchall_e

    .line 1667
    :try_start_22
    iget-object v7, v6, Lacpx;->k:Lacpg;

    .line 1668
    .line 1669
    sget-object v9, Lacqx;->i:Lacqx;

    .line 1670
    .line 1671
    invoke-virtual {v7, v13, v9}, Lacpg;->e(ILacqx;)V

    .line 1672
    .line 1673
    .line 1674
    monitor-exit v8
    :try_end_22
    .catchall {:try_start_22 .. :try_end_22} :catchall_9

    .line 1675
    int-to-long v9, v3

    .line 1676
    :try_start_23
    invoke-interface {v0, v9, v10}, Ladzi;->B(J)V
    :try_end_23
    .catchall {:try_start_23 .. :try_end_23} :catchall_e

    .line 1677
    .line 1678
    .line 1679
    goto :goto_1f

    .line 1680
    :goto_1e
    :try_start_24
    monitor-exit v8
    :try_end_24
    .catchall {:try_start_24 .. :try_end_24} :catchall_9

    .line 1681
    :try_start_25
    throw v0

    .line 1682
    :catchall_9
    move-exception v0

    .line 1683
    goto :goto_1e

    .line 1684
    :cond_3b
    sget-object v3, Lacqx;->b:Lacqx;

    .line 1685
    .line 1686
    const-string v5, "Received data for unknown stream: "

    .line 1687
    .line 1688
    invoke-static {v13, v5}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 1689
    .line 1690
    .line 1691
    move-result-object v5

    .line 1692
    invoke-virtual {v6, v3, v5}, Lacpx;->k(Lacqx;Ljava/lang/String;)V

    .line 1693
    .line 1694
    .line 1695
    goto :goto_21

    .line 1696
    :cond_3c
    int-to-long v10, v3

    .line 1697
    invoke-interface {v0, v10, v11}, Ladzi;->A(J)V

    .line 1698
    .line 1699
    .line 1700
    new-instance v12, Ladzg;

    .line 1701
    .line 1702
    invoke-direct {v12}, Ljava/lang/Object;-><init>()V

    .line 1703
    .line 1704
    .line 1705
    invoke-virtual {v12, v15, v10, v11}, Ladzg;->jW(Ladzg;J)V

    .line 1706
    .line 1707
    .line 1708
    iget-object v9, v9, Lacpr;->f:Lacpq;

    .line 1709
    .line 1710
    iget-object v10, v9, Lacpq;->v:Lacsp;

    .line 1711
    .line 1712
    sget v10, Lacso;->a:I

    .line 1713
    .line 1714
    monitor-enter v8
    :try_end_25
    .catchall {:try_start_25 .. :try_end_25} :catchall_e

    .line 1715
    sub-int v3, v5, v3

    .line 1716
    .line 1717
    :try_start_26
    invoke-virtual {v9, v12, v7, v3}, Lacpq;->r(Ladzg;ZI)V

    .line 1718
    .line 1719
    .line 1720
    monitor-exit v8
    :try_end_26
    .catchall {:try_start_26 .. :try_end_26} :catchall_b

    .line 1721
    :goto_1f
    :try_start_27
    iget v3, v6, Lacpx;->p:I

    .line 1722
    .line 1723
    add-int/2addr v3, v5

    .line 1724
    iput v3, v6, Lacpx;->p:I

    .line 1725
    .line 1726
    int-to-float v3, v3

    .line 1727
    iget v5, v6, Lacpx;->i:I

    .line 1728
    .line 1729
    int-to-float v5, v5

    .line 1730
    const/high16 v7, 0x3f000000    # 0.5f

    .line 1731
    .line 1732
    mul-float/2addr v5, v7

    .line 1733
    cmpl-float v3, v3, v5

    .line 1734
    .line 1735
    if-ltz v3, :cond_3d

    .line 1736
    .line 1737
    monitor-enter v8
    :try_end_27
    .catchall {:try_start_27 .. :try_end_27} :catchall_e

    .line 1738
    :try_start_28
    iget-object v3, v6, Lacpx;->k:Lacpg;

    .line 1739
    .line 1740
    iget v5, v6, Lacpx;->p:I

    .line 1741
    .line 1742
    int-to-long v9, v5

    .line 1743
    const/4 v5, 0x0

    .line 1744
    invoke-virtual {v3, v5, v9, v10}, Lacpg;->f(IJ)V

    .line 1745
    .line 1746
    .line 1747
    monitor-exit v8
    :try_end_28
    .catchall {:try_start_28 .. :try_end_28} :catchall_a

    .line 1748
    :try_start_29
    iput v5, v6, Lacpx;->p:I
    :try_end_29
    .catchall {:try_start_29 .. :try_end_29} :catchall_e

    .line 1749
    .line 1750
    goto :goto_21

    .line 1751
    :goto_20
    :try_start_2a
    monitor-exit v8
    :try_end_2a
    .catchall {:try_start_2a .. :try_end_2a} :catchall_a

    .line 1752
    :try_start_2b
    throw v0

    .line 1753
    :catchall_a
    move-exception v0

    .line 1754
    goto :goto_20

    .line 1755
    :cond_3d
    :goto_21
    int-to-long v3, v4

    .line 1756
    invoke-interface {v0, v3, v4}, Ladzi;->B(J)V
    :try_end_2b
    .catchall {:try_start_2b .. :try_end_2b} :catchall_e

    .line 1757
    .line 1758
    .line 1759
    goto :goto_24

    .line 1760
    :goto_22
    :try_start_2c
    monitor-exit v8
    :try_end_2c
    .catchall {:try_start_2c .. :try_end_2c} :catchall_b

    .line 1761
    :try_start_2d
    throw v0
    :try_end_2d
    .catchall {:try_start_2d .. :try_end_2d} :catchall_e

    .line 1762
    :catchall_b
    move-exception v0

    .line 1763
    goto :goto_22

    .line 1764
    :goto_23
    :try_start_2e
    monitor-exit v8
    :try_end_2e
    .catchall {:try_start_2e .. :try_end_2e} :catchall_c

    .line 1765
    :try_start_2f
    throw v0

    .line 1766
    :catchall_c
    move-exception v0

    .line 1767
    goto :goto_23

    .line 1768
    :cond_3e
    const-string v0, "PROTOCOL_ERROR: FLAG_COMPRESSED without SETTINGS_COMPRESS_DATA"

    .line 1769
    .line 1770
    const/4 v5, 0x0

    .line 1771
    new-array v3, v5, [Ljava/lang/Object;

    .line 1772
    .line 1773
    invoke-static {v0, v3}, Lacrh;->c(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/IOException;

    .line 1774
    .line 1775
    .line 1776
    move-result-object v0

    .line 1777
    throw v0

    .line 1778
    :cond_3f
    :goto_24
    iget-object v0, v1, Lacpv;->b:Lacpx;

    .line 1779
    .line 1780
    iget-object v0, v0, Lacpx;->C:Lacjx;

    .line 1781
    .line 1782
    if-eqz v0, :cond_40

    .line 1783
    .line 1784
    invoke-virtual {v0}, Lacjx;->a()V

    .line 1785
    .line 1786
    .line 1787
    :cond_40
    goto/16 :goto_0

    .line 1788
    .line 1789
    :cond_41
    const-string v0, "FRAME_SIZE_ERROR: %s"

    .line 1790
    .line 1791
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1792
    .line 1793
    .line 1794
    move-result-object v3

    .line 1795
    new-array v4, v7, [Ljava/lang/Object;

    .line 1796
    .line 1797
    const/16 v22, 0x0

    .line 1798
    .line 1799
    aput-object v3, v4, v22

    .line 1800
    .line 1801
    invoke-static {v0, v4}, Lacrh;->c(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/IOException;

    .line 1802
    .line 1803
    .line 1804
    move-result-object v0

    .line 1805
    throw v0

    .line 1806
    :catch_1
    iget-object v0, v1, Lacpv;->b:Lacpx;

    .line 1807
    .line 1808
    iget-object v3, v0, Lacpx;->m:Ljava/lang/Object;

    .line 1809
    .line 1810
    monitor-enter v3
    :try_end_2f
    .catchall {:try_start_2f .. :try_end_2f} :catchall_e

    .line 1811
    :try_start_30
    iget-object v0, v0, Lacpx;->s:Lacdg;

    .line 1812
    .line 1813
    monitor-exit v3
    :try_end_30
    .catchall {:try_start_30 .. :try_end_30} :catchall_d

    .line 1814
    if-nez v0, :cond_42

    .line 1815
    .line 1816
    :try_start_31
    sget-object v0, Lacdg;->l:Lacdg;

    .line 1817
    .line 1818
    const-string v3, "End of stream or IOException"

    .line 1819
    .line 1820
    invoke-virtual {v0, v3}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 1821
    .line 1822
    .line 1823
    move-result-object v0

    .line 1824
    :cond_42
    iget-object v3, v1, Lacpv;->b:Lacpx;

    .line 1825
    .line 1826
    sget-object v4, Lacqx;->g:Lacqx;

    .line 1827
    .line 1828
    const/4 v5, 0x0

    .line 1829
    invoke-virtual {v3, v5, v4, v0}, Lacpx;->m(ILacqx;Lacdg;)V
    :try_end_31
    .catchall {:try_start_31 .. :try_end_31} :catchall_e

    .line 1830
    .line 1831
    .line 1832
    goto :goto_26

    .line 1833
    :goto_25
    :try_start_32
    monitor-exit v3
    :try_end_32
    .catchall {:try_start_32 .. :try_end_32} :catchall_d

    .line 1834
    :try_start_33
    throw v0
    :try_end_33
    .catchall {:try_start_33 .. :try_end_33} :catchall_e

    .line 1835
    :catchall_d
    move-exception v0

    .line 1836
    goto :goto_25

    .line 1837
    :catchall_e
    move-exception v0

    .line 1838
    :try_start_34
    iget-object v3, v1, Lacpv;->b:Lacpx;

    .line 1839
    .line 1840
    sget-object v4, Lacqx;->b:Lacqx;

    .line 1841
    .line 1842
    sget-object v5, Lacdg;->k:Lacdg;

    .line 1843
    .line 1844
    const-string v6, "error in frame handler"

    .line 1845
    .line 1846
    invoke-virtual {v5, v6}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 1847
    .line 1848
    .line 1849
    move-result-object v5

    .line 1850
    invoke-virtual {v5, v0}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 1851
    .line 1852
    .line 1853
    move-result-object v0

    .line 1854
    const/4 v5, 0x0

    .line 1855
    invoke-virtual {v3, v5, v4, v0}, Lacpx;->m(ILacqx;Lacdg;)V
    :try_end_34
    .catchall {:try_start_34 .. :try_end_34} :catchall_f

    .line 1856
    .line 1857
    .line 1858
    :goto_26
    :try_start_35
    iget-object v0, v1, Lacpv;->c:Lacrf;

    .line 1859
    .line 1860
    invoke-virtual {v0}, Lacrf;->close()V
    :try_end_35
    .catch Ljava/io/IOException; {:try_start_35 .. :try_end_35} :catch_3
    .catch Ljava/lang/RuntimeException; {:try_start_35 .. :try_end_35} :catch_2

    .line 1861
    .line 1862
    .line 1863
    goto :goto_27

    .line 1864
    :catch_2
    move-exception v0

    .line 1865
    const-string v3, "bio == null"

    .line 1866
    .line 1867
    invoke-virtual {v0}, Ljava/lang/RuntimeException;->getMessage()Ljava/lang/String;

    .line 1868
    .line 1869
    .line 1870
    move-result-object v4

    .line 1871
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1872
    .line 1873
    .line 1874
    move-result v3

    .line 1875
    if-nez v3, :cond_43

    .line 1876
    .line 1877
    throw v0

    .line 1878
    :catch_3
    move-exception v0

    .line 1879
    move-object v8, v0

    .line 1880
    sget-object v3, Lacpx;->a:Ljava/util/logging/Logger;

    .line 1881
    .line 1882
    sget-object v4, Ljava/util/logging/Level;->INFO:Ljava/util/logging/Level;

    .line 1883
    .line 1884
    const-string v5, "io.grpc.okhttp.OkHttpClientTransport$ClientFrameHandler"

    .line 1885
    .line 1886
    const-string v6, "run"

    .line 1887
    .line 1888
    const-string v7, "Exception closing frame reader"

    .line 1889
    .line 1890
    invoke-virtual/range {v3 .. v8}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 1891
    .line 1892
    .line 1893
    :cond_43
    :goto_27
    iget-object v0, v1, Lacpv;->b:Lacpx;

    .line 1894
    .line 1895
    iget-object v0, v0, Lacpx;->j:Laclf;

    .line 1896
    .line 1897
    invoke-interface {v0}, Laclf;->d()V

    .line 1898
    .line 1899
    .line 1900
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 1901
    .line 1902
    .line 1903
    move-result-object v0

    .line 1904
    invoke-virtual {v0, v2}, Ljava/lang/Thread;->setName(Ljava/lang/String;)V

    .line 1905
    .line 1906
    .line 1907
    return-void

    .line 1908
    :catchall_f
    move-exception v0

    .line 1909
    move-object v3, v0

    .line 1910
    :try_start_36
    iget-object v0, v1, Lacpv;->c:Lacrf;

    .line 1911
    .line 1912
    invoke-virtual {v0}, Lacrf;->close()V
    :try_end_36
    .catch Ljava/io/IOException; {:try_start_36 .. :try_end_36} :catch_5
    .catch Ljava/lang/RuntimeException; {:try_start_36 .. :try_end_36} :catch_4

    .line 1913
    .line 1914
    .line 1915
    goto :goto_28

    .line 1916
    :catch_4
    move-exception v0

    .line 1917
    const-string v4, "bio == null"

    .line 1918
    .line 1919
    invoke-virtual {v0}, Ljava/lang/RuntimeException;->getMessage()Ljava/lang/String;

    .line 1920
    .line 1921
    .line 1922
    move-result-object v5

    .line 1923
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1924
    .line 1925
    .line 1926
    move-result v4

    .line 1927
    if-nez v4, :cond_44

    .line 1928
    .line 1929
    throw v0

    .line 1930
    :catch_5
    move-exception v0

    .line 1931
    move-object v9, v0

    .line 1932
    sget-object v4, Lacpx;->a:Ljava/util/logging/Logger;

    .line 1933
    .line 1934
    sget-object v5, Ljava/util/logging/Level;->INFO:Ljava/util/logging/Level;

    .line 1935
    .line 1936
    const-string v6, "io.grpc.okhttp.OkHttpClientTransport$ClientFrameHandler"

    .line 1937
    .line 1938
    const-string v7, "run"

    .line 1939
    .line 1940
    const-string v8, "Exception closing frame reader"

    .line 1941
    .line 1942
    invoke-virtual/range {v4 .. v9}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 1943
    .line 1944
    .line 1945
    :cond_44
    :goto_28
    iget-object v0, v1, Lacpv;->b:Lacpx;

    .line 1946
    .line 1947
    iget-object v0, v0, Lacpx;->j:Laclf;

    .line 1948
    .line 1949
    invoke-interface {v0}, Laclf;->d()V

    .line 1950
    .line 1951
    .line 1952
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 1953
    .line 1954
    .line 1955
    move-result-object v0

    .line 1956
    invoke-virtual {v0, v2}, Ljava/lang/Thread;->setName(Ljava/lang/String;)V

    .line 1957
    .line 1958
    .line 1959
    throw v3

    .line 1960
    nop

    .line 1961
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch

    .line 1962
    .line 1963
    .line 1964
    .line 1965
    .line 1966
    .line 1967
    .line 1968
    .line 1969
    .line 1970
    .line 1971
    .line 1972
    .line 1973
    .line 1974
    .line 1975
    .line 1976
    .line 1977
    .line 1978
    .line 1979
    .line 1980
    .line 1981
    .line 1982
    .line 1983
    :pswitch_data_1
    .packed-switch 0x1
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_9
    .end packed-switch
.end method
