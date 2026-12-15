.class final Lkep;
.super Lolw;
.source "PG"


# instance fields
.field final synthetic a:Lket;

.field private b:J

.field private c:J


# direct methods
.method public constructor <init>(Lket;)V
    .locals 2

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkep;->a:Lket;

    .line 5
    .line 6
    invoke-direct {p0}, Lolw;-><init>()V

    .line 7
    .line 8
    .line 9
    const-wide/16 v0, -0x1

    .line 10
    .line 11
    iput-wide v0, p0, Lkep;->b:J

    .line 12
    .line 13
    iput-wide v0, p0, Lkep;->c:J

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final c(Loby;Ljava/util/List;)V
    .locals 28

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    const-string v3, "fillFeedbackPsbd"

    .line 8
    .line 9
    const-string v4, "com/google/android/apps/inputmethod/libs/swissarmyknife/reportfiller/DecoderStateReportFiller$1"

    .line 10
    .line 11
    const-string v5, "fillDumpData"

    .line 12
    .line 13
    const-string v6, "com/google/android/apps/inputmethod/libs/swissarmyknife/reportfiller/DecoderStateReportFiller"

    .line 14
    .line 15
    const-string v7, "DecoderStateReportFiller.java"

    .line 16
    .line 17
    sget-object v8, Loby;->c:Loby;

    .line 18
    .line 19
    if-ne v0, v8, :cond_6

    .line 20
    .line 21
    :try_start_0
    sget-object v10, Lket;->b:Lxhg;

    .line 22
    .line 23
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v11

    .line 27
    check-cast v11, Lxhd;

    .line 28
    .line 29
    const/16 v12, 0x74

    .line 30
    .line 31
    invoke-interface {v11, v4, v3, v12, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v11

    .line 35
    check-cast v11, Lxhd;

    .line 36
    .line 37
    const-string v12, "Filling decoder state report for source: %s"

    .line 38
    .line 39
    invoke-interface {v11, v12, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    iget-object v0, v1, Lkep;->a:Lket;

    .line 43
    .line 44
    iget-wide v11, v1, Lkep;->b:J

    .line 45
    .line 46
    iget-wide v13, v1, Lkep;->c:J

    .line 47
    .line 48
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 49
    .line 50
    .line 51
    move-result-wide v15
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_7
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_6
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_0 .. :try_end_0} :catch_5
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_4
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 52
    const-wide/16 v17, -0x1

    .line 53
    .line 54
    :try_start_1
    iget-object v8, v0, Lket;->g:Lzbl;

    .line 55
    .line 56
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 57
    .line 58
    .line 59
    move-result-object v8

    .line 60
    check-cast v8, Lxhd;

    .line 61
    .line 62
    const/16 v9, 0xa2

    .line 63
    .line 64
    invoke-interface {v8, v6, v5, v9, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object v8

    .line 68
    check-cast v8, Lxhd;

    .line 69
    .line 70
    const-string v9, "DecoderStateReportFiller: Using on-the-fly decoder state report."

    .line 71
    .line 72
    invoke-interface {v8, v9}, Lxhd;->t(Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    invoke-static {}, La;->ak()Z

    .line 76
    .line 77
    .line 78
    move-result v8

    .line 79
    if-eqz v8, :cond_0

    .line 80
    .line 81
    iget-object v8, v0, Lket;->f:Landroid/content/Context;

    .line 82
    .line 83
    invoke-static {v8}, Lket;->a(Landroid/content/Context;)Lzbl;

    .line 84
    .line 85
    .line 86
    move-result-object v8

    .line 87
    move-object/from16 v19, v10

    .line 88
    .line 89
    move-wide/from16 v20, v11

    .line 90
    .line 91
    goto :goto_0

    .line 92
    :cond_0
    sget-object v8, Lnqi;->a:Lnqi;

    .line 93
    .line 94
    new-instance v9, Liuo;

    .line 95
    .line 96
    move-object/from16 v19, v10

    .line 97
    .line 98
    const/4 v10, 0x7

    .line 99
    invoke-direct {v9, v0, v10}, Liuo;-><init>(Ljava/lang/Object;I)V

    .line 100
    .line 101
    .line 102
    invoke-interface {v8, v9}, Lycf;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 103
    .line 104
    .line 105
    move-result-object v8

    .line 106
    sget-object v9, Lket;->c:Lj$/time/Duration;

    .line 107
    .line 108
    invoke-virtual {v9}, Lj$/time/Duration;->toSeconds()J

    .line 109
    .line 110
    .line 111
    move-result-wide v9

    .line 112
    move-wide/from16 v20, v11

    .line 113
    .line 114
    sget-object v11, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 115
    .line 116
    invoke-interface {v8, v9, v10, v11}, Lycb;->get(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object v8

    .line 120
    check-cast v8, Lzbl;

    .line 121
    .line 122
    :goto_0
    if-nez v8, :cond_1

    .line 123
    .line 124
    invoke-virtual/range {v19 .. v19}, Lxgw;->b()Lxhu;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    check-cast v0, Lxhd;

    .line 129
    .line 130
    const/16 v2, 0xae

    .line 131
    .line 132
    invoke-interface {v0, v6, v5, v2, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 133
    .line 134
    .line 135
    move-result-object v0

    .line 136
    check-cast v0, Lxhd;

    .line 137
    .line 138
    const-string v2, "DecoderBugReportModule: get null decoder state report."

    .line 139
    .line 140
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 141
    .line 142
    .line 143
    invoke-static {}, Lket;->b()V

    .line 144
    .line 145
    .line 146
    goto/16 :goto_6

    .line 147
    .line 148
    :cond_1
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 149
    .line 150
    .line 151
    move-result-object v9

    .line 152
    :goto_1
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 153
    .line 154
    .line 155
    move-result v10

    .line 156
    if-eqz v10, :cond_2

    .line 157
    .line 158
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 159
    .line 160
    .line 161
    move-result-object v10

    .line 162
    check-cast v10, Llso;

    .line 163
    .line 164
    invoke-virtual {v10}, Llso;->a()Landroid/util/Pair;

    .line 165
    .line 166
    .line 167
    move-result-object v10

    .line 168
    invoke-virtual/range {v19 .. v19}, Lxgw;->b()Lxhu;

    .line 169
    .line 170
    .line 171
    move-result-object v11

    .line 172
    check-cast v11, Lxhd;

    .line 173
    .line 174
    const/16 v12, 0xb5

    .line 175
    .line 176
    invoke-interface {v11, v6, v5, v12, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 177
    .line 178
    .line 179
    move-result-object v11

    .line 180
    check-cast v11, Lxhd;

    .line 181
    .line 182
    const-string v12, "DecoderBugReportModule: psbd: %s"

    .line 183
    .line 184
    iget-object v10, v10, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 185
    .line 186
    invoke-interface {v11, v12, v10}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 187
    .line 188
    .line 189
    goto :goto_1

    .line 190
    :cond_2
    iget-object v0, v0, Lket;->f:Landroid/content/Context;

    .line 191
    .line 192
    if-eqz v0, :cond_5

    .line 193
    .line 194
    sget-object v9, Lrit;->a:Lomh;

    .line 195
    .line 196
    invoke-interface {v9}, Lomh;->g()Ljava/lang/Object;

    .line 197
    .line 198
    .line 199
    move-result-object v9

    .line 200
    check-cast v9, Ljava/lang/Boolean;

    .line 201
    .line 202
    invoke-virtual {v9}, Ljava/lang/Boolean;->booleanValue()Z

    .line 203
    .line 204
    .line 205
    move-result v9

    .line 206
    if-eqz v9, :cond_5

    .line 207
    .line 208
    invoke-static {v0}, Lrye;->f(Landroid/content/Context;)Lrxv;

    .line 209
    .line 210
    .line 211
    move-result-object v5

    .line 212
    invoke-interface {v5}, Lrxv;->a()V

    .line 213
    .line 214
    .line 215
    new-instance v6, Lkei;

    .line 216
    .line 217
    invoke-direct {v6}, Lkei;-><init>()V

    .line 218
    .line 219
    .line 220
    sget-object v9, Lket;->e:Ljava/util/Set;

    .line 221
    .line 222
    invoke-interface {v9, v6}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 223
    .line 224
    .line 225
    new-instance v9, Ljle;

    .line 226
    .line 227
    const/16 v10, 0x11

    .line 228
    .line 229
    const/4 v11, 0x0

    .line 230
    invoke-direct {v9, v5, v6, v10, v11}, Ljle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 231
    .line 232
    .line 233
    iput-object v9, v6, Lkei;->a:Ljava/util/function/Consumer;

    .line 234
    .line 235
    sget-object v9, Lnqi;->a:Lnqi;

    .line 236
    .line 237
    invoke-virtual {v6, v9}, Lkei;->c(Ljava/util/concurrent/Executor;)V

    .line 238
    .line 239
    .line 240
    cmp-long v6, v20, v17

    .line 241
    .line 242
    if-nez v6, :cond_4

    .line 243
    .line 244
    invoke-static {}, Lqht;->b()Lqhw;

    .line 245
    .line 246
    .line 247
    move-result-object v6

    .line 248
    invoke-interface {v6}, Lqhw;->g()Lqii;

    .line 249
    .line 250
    .line 251
    move-result-object v6

    .line 252
    sget-object v10, Lsbp;->a:Lsbp;

    .line 253
    .line 254
    invoke-virtual {v6, v10}, Lqii;->a(Lqid;)Lqih;

    .line 255
    .line 256
    .line 257
    move-result-object v6

    .line 258
    invoke-virtual {v6}, Lqih;->a()J

    .line 259
    .line 260
    .line 261
    move-result-wide v11

    .line 262
    invoke-static {}, Lqht;->b()Lqhw;

    .line 263
    .line 264
    .line 265
    move-result-object v6

    .line 266
    invoke-interface {v6, v10}, Lqhw;->f(Lqid;)Lqih;

    .line 267
    .line 268
    .line 269
    move-result-object v6

    .line 270
    if-eqz v6, :cond_3

    .line 271
    .line 272
    invoke-virtual {v6}, Lqih;->t()Z

    .line 273
    .line 274
    .line 275
    move-result v10

    .line 276
    if-eqz v10, :cond_3

    .line 277
    .line 278
    invoke-virtual {v6}, Lqih;->a()J

    .line 279
    .line 280
    .line 281
    move-result-wide v13

    .line 282
    :cond_3
    move-wide/from16 v23, v11

    .line 283
    .line 284
    move-wide/from16 v26, v13

    .line 285
    .line 286
    goto :goto_2

    .line 287
    :cond_4
    move-wide/from16 v26, v13

    .line 288
    .line 289
    move-wide/from16 v23, v20

    .line 290
    .line 291
    :goto_2
    new-instance v6, Lyco;

    .line 292
    .line 293
    invoke-direct {v6}, Lyco;-><init>()V

    .line 294
    .line 295
    .line 296
    sget-object v10, Lsbn;->a:Lj$/time/Duration;

    .line 297
    .line 298
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 299
    .line 300
    .line 301
    move-result-object v11

    .line 302
    iget-object v11, v11, Lnqa;->b:Lycf;

    .line 303
    .line 304
    new-instance v12, Lsbm;

    .line 305
    .line 306
    const/4 v13, 0x0

    .line 307
    invoke-direct {v12, v13}, Lsbm;-><init>(I)V

    .line 308
    .line 309
    .line 310
    invoke-static {v12}, Lbou;->C(Lbdk;)Lycb;

    .line 311
    .line 312
    .line 313
    move-result-object v12

    .line 314
    invoke-static {v12, v10, v11}, Lxku;->aq(Lycb;Lj$/time/Duration;Ljava/util/concurrent/ScheduledExecutorService;)Lycb;

    .line 315
    .line 316
    .line 317
    move-result-object v10

    .line 318
    const-class v11, Ljava/lang/Throwable;

    .line 319
    .line 320
    new-instance v12, Ljtz;

    .line 321
    .line 322
    const/16 v13, 0x14

    .line 323
    .line 324
    invoke-direct {v12, v13}, Ljtz;-><init>(I)V

    .line 325
    .line 326
    .line 327
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 328
    .line 329
    .line 330
    move-result-object v13

    .line 331
    iget-object v13, v13, Lnqa;->c:Lycf;

    .line 332
    .line 333
    invoke-static {v10, v11, v12, v13}, Lxzi;->f(Lycb;Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 334
    .line 335
    .line 336
    move-result-object v10

    .line 337
    invoke-static {v10}, Lybv;->v(Lycb;)Lybv;

    .line 338
    .line 339
    .line 340
    move-result-object v10

    .line 341
    new-instance v22, Lkeo;

    .line 342
    .line 343
    move-object/from16 v25, v5

    .line 344
    .line 345
    invoke-direct/range {v22 .. v27}, Lkeo;-><init>(JLrxv;J)V

    .line 346
    .line 347
    .line 348
    move-object/from16 v5, v22

    .line 349
    .line 350
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 351
    .line 352
    .line 353
    move-result-object v11

    .line 354
    iget-object v11, v11, Lnqa;->c:Lycf;

    .line 355
    .line 356
    invoke-virtual {v10, v5, v11}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 357
    .line 358
    .line 359
    move-result-object v5

    .line 360
    new-instance v10, Lkes;

    .line 361
    .line 362
    invoke-direct {v10, v0, v8, v2, v6}, Lkes;-><init>(Landroid/content/Context;Lzbl;Ljava/util/List;Lyco;)V

    .line 363
    .line 364
    .line 365
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 366
    .line 367
    .line 368
    move-result-object v0

    .line 369
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 370
    .line 371
    invoke-static {v5, v10, v0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 372
    .line 373
    .line 374
    sget-object v0, Lket;->d:Lj$/time/Duration;

    .line 375
    .line 376
    invoke-virtual {v0}, Lj$/time/Duration;->toSeconds()J

    .line 377
    .line 378
    .line 379
    move-result-wide v10

    .line 380
    sget-object v0, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 381
    .line 382
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 383
    .line 384
    .line 385
    move-result-object v2

    .line 386
    iget-object v2, v2, Lnqa;->c:Lycf;

    .line 387
    .line 388
    invoke-static {v6, v10, v11, v0, v2}, Lxku;->ar(Lycb;JLjava/util/concurrent/TimeUnit;Ljava/util/concurrent/ScheduledExecutorService;)Lycb;

    .line 389
    .line 390
    .line 391
    move-result-object v0

    .line 392
    new-instance v2, Lfli;

    .line 393
    .line 394
    const/16 v5, 0xd

    .line 395
    .line 396
    invoke-direct {v2, v5}, Lfli;-><init>(I)V

    .line 397
    .line 398
    .line 399
    invoke-static {v0, v2, v9}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 400
    .line 401
    .line 402
    goto :goto_6

    .line 403
    :cond_5
    new-instance v0, Llso;

    .line 404
    .line 405
    invoke-virtual {v8}, Laavp;->j()[B

    .line 406
    .line 407
    .line 408
    move-result-object v8

    .line 409
    const-string v9, "decoder_report"

    .line 410
    .line 411
    invoke-direct {v0, v8, v9}, Llso;-><init>([BLjava/lang/String;)V

    .line 412
    .line 413
    .line 414
    invoke-interface {v2, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 415
    .line 416
    .line 417
    invoke-virtual/range {v19 .. v19}, Lxgw;->b()Lxhu;

    .line 418
    .line 419
    .line 420
    move-result-object v2

    .line 421
    check-cast v2, Lxhd;

    .line 422
    .line 423
    const/16 v8, 0xe3

    .line 424
    .line 425
    invoke-interface {v2, v6, v5, v8, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 426
    .line 427
    .line 428
    move-result-object v2

    .line 429
    check-cast v2, Lxhd;

    .line 430
    .line 431
    const-string v5, "DecoderBugReportModule: get dump %s in %s millis."

    .line 432
    .line 433
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 434
    .line 435
    .line 436
    move-result-wide v8

    .line 437
    sub-long/2addr v8, v15

    .line 438
    invoke-interface {v2, v5, v0, v8, v9}, Lxhd;->H(Ljava/lang/String;Ljava/lang/Object;J)V
    :try_end_1
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_3
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 439
    .line 440
    .line 441
    goto :goto_6

    .line 442
    :catchall_0
    move-exception v0

    .line 443
    goto :goto_3

    .line 444
    :catch_0
    move-exception v0

    .line 445
    goto :goto_5

    .line 446
    :catch_1
    move-exception v0

    .line 447
    goto :goto_5

    .line 448
    :catch_2
    move-exception v0

    .line 449
    goto :goto_5

    .line 450
    :catch_3
    move-exception v0

    .line 451
    goto :goto_5

    .line 452
    :catchall_1
    move-exception v0

    .line 453
    const-wide/16 v17, -0x1

    .line 454
    .line 455
    :goto_3
    move-wide/from16 v2, v17

    .line 456
    .line 457
    goto :goto_7

    .line 458
    :catch_4
    move-exception v0

    .line 459
    goto :goto_4

    .line 460
    :catch_5
    move-exception v0

    .line 461
    goto :goto_4

    .line 462
    :catch_6
    move-exception v0

    .line 463
    goto :goto_4

    .line 464
    :catch_7
    move-exception v0

    .line 465
    :goto_4
    const-wide/16 v17, -0x1

    .line 466
    .line 467
    :goto_5
    :try_start_2
    sget-object v2, Lket;->b:Lxhg;

    .line 468
    .line 469
    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    .line 470
    .line 471
    .line 472
    move-result-object v2

    .line 473
    check-cast v2, Lxhd;

    .line 474
    .line 475
    invoke-interface {v2, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 476
    .line 477
    .line 478
    move-result-object v0

    .line 479
    check-cast v0, Lxhd;

    .line 480
    .line 481
    const/16 v2, 0x7a

    .line 482
    .line 483
    invoke-interface {v0, v4, v3, v2, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 484
    .line 485
    .line 486
    move-result-object v0

    .line 487
    check-cast v0, Lxhd;

    .line 488
    .line 489
    const-string v2, "Failed to fill feedback PSBD."

    .line 490
    .line 491
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 492
    .line 493
    .line 494
    invoke-static {}, Lket;->b()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 495
    .line 496
    .line 497
    :goto_6
    move-wide/from16 v2, v17

    .line 498
    .line 499
    iput-wide v2, v1, Lkep;->b:J

    .line 500
    .line 501
    iput-wide v2, v1, Lkep;->c:J

    .line 502
    .line 503
    goto :goto_8

    .line 504
    :catchall_2
    move-exception v0

    .line 505
    const-wide/16 v2, -0x1

    .line 506
    .line 507
    :goto_7
    iput-wide v2, v1, Lkep;->b:J

    .line 508
    .line 509
    iput-wide v2, v1, Lkep;->c:J

    .line 510
    .line 511
    throw v0

    .line 512
    :cond_6
    :goto_8
    return-void
.end method

.method public final d(Loby;Ljava/util/List;)V
    .locals 8

    .line 1
    sget-object v0, Loby;->c:Loby;

    .line 2
    .line 3
    if-ne p1, v0, :cond_2

    .line 4
    .line 5
    invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result p2

    .line 13
    if-eqz p2, :cond_2

    .line 14
    .line 15
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p2

    .line 19
    check-cast p2, Landroid/util/Pair;

    .line 20
    .line 21
    iget-object v0, p2, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 22
    .line 23
    const-string v1, "target_session_id"

    .line 24
    .line 25
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    const-string v6, "DecoderStateReportFiller.java"

    .line 30
    .line 31
    if-eqz v0, :cond_0

    .line 32
    .line 33
    :try_start_0
    iget-object p2, p2, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast p2, Ljava/lang/String;

    .line 36
    .line 37
    invoke-static {p2}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 38
    .line 39
    .line 40
    move-result-wide v0

    .line 41
    iput-wide v0, p0, Lkep;->b:J
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 42
    .line 43
    goto :goto_1

    .line 44
    :catch_0
    move-exception v0

    .line 45
    move-object p2, v0

    .line 46
    move-object v7, p2

    .line 47
    sget-object p2, Lket;->b:Lxhg;

    .line 48
    .line 49
    invoke-virtual {p2}, Lxgw;->d()Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object v1

    .line 53
    const-string v4, "fillFeedbackPsd"

    .line 54
    .line 55
    const/16 v5, 0x61

    .line 56
    .line 57
    const-string v2, "Failed to parse target_session_id"

    .line 58
    .line 59
    const-string v3, "com/google/android/apps/inputmethod/libs/swissarmyknife/reportfiller/DecoderStateReportFiller$1"

    .line 60
    .line 61
    invoke-static/range {v1 .. v7}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 62
    .line 63
    .line 64
    goto :goto_1

    .line 65
    :cond_0
    iget-object v0, p2, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 66
    .line 67
    const-string v1, "last_session_id"

    .line 68
    .line 69
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 70
    .line 71
    .line 72
    move-result v0

    .line 73
    if-eqz v0, :cond_1

    .line 74
    .line 75
    :try_start_1
    iget-object p2, p2, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 76
    .line 77
    check-cast p2, Ljava/lang/String;

    .line 78
    .line 79
    invoke-static {p2}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 80
    .line 81
    .line 82
    move-result-wide v0

    .line 83
    iput-wide v0, p0, Lkep;->c:J
    :try_end_1
    .catch Ljava/lang/NumberFormatException; {:try_start_1 .. :try_end_1} :catch_1

    .line 84
    .line 85
    goto :goto_1

    .line 86
    :catch_1
    move-exception v0

    .line 87
    move-object p2, v0

    .line 88
    move-object v7, p2

    .line 89
    sget-object p2, Lket;->b:Lxhg;

    .line 90
    .line 91
    invoke-virtual {p2}, Lxgw;->d()Lxhu;

    .line 92
    .line 93
    .line 94
    move-result-object v1

    .line 95
    const-string v4, "fillFeedbackPsd"

    .line 96
    .line 97
    const/16 v5, 0x67

    .line 98
    .line 99
    const-string v2, "Failed to parse last_session_id"

    .line 100
    .line 101
    const-string v3, "com/google/android/apps/inputmethod/libs/swissarmyknife/reportfiller/DecoderStateReportFiller$1"

    .line 102
    .line 103
    invoke-static/range {v1 .. v7}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 104
    .line 105
    .line 106
    :cond_1
    :goto_1
    goto :goto_0

    .line 107
    :cond_2
    return-void
.end method
