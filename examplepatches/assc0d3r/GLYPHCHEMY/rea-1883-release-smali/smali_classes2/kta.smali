.class public final synthetic Lkta;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field public final synthetic a:Lktb;

.field public final synthetic b:Lktt;

.field public final synthetic c:Lktf;

.field public final synthetic d:Lksl;


# direct methods
.method public synthetic constructor <init>(Lktb;Lktt;Lksl;Lktf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkta;->a:Lktb;

    .line 5
    .line 6
    iput-object p2, p0, Lkta;->b:Lktt;

    .line 7
    .line 8
    iput-object p3, p0, Lkta;->d:Lksl;

    .line 9
    .line 10
    iput-object p4, p0, Lkta;->c:Lktf;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lkta;->a:Lktb;

    .line 4
    .line 5
    iget-object v1, v1, Lktb;->b:Lksy;

    .line 6
    .line 7
    iget-object v2, v0, Lkta;->b:Lktt;

    .line 8
    .line 9
    iput-object v2, v1, Lksy;->k:Lktt;

    .line 10
    .line 11
    iget-object v3, v0, Lkta;->c:Lktf;

    .line 12
    .line 13
    const-string v4, "SodaRecognizer.java"

    .line 14
    .line 15
    iget-object v0, v0, Lkta;->d:Lksl;

    .line 16
    .line 17
    invoke-virtual {v0}, Lksl;->e()Z

    .line 18
    .line 19
    .line 20
    move-result v5

    .line 21
    const/4 v6, 0x0

    .line 22
    if-eqz v5, :cond_1b

    .line 23
    .line 24
    invoke-virtual {v0}, Lksl;->f()Z

    .line 25
    .line 26
    .line 27
    move-result v5

    .line 28
    if-eqz v5, :cond_1b

    .line 29
    .line 30
    iget-object v0, v1, Lksy;->f:Lksu;

    .line 31
    .line 32
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 33
    .line 34
    .line 35
    move-result-wide v7

    .line 36
    iput-wide v7, v0, Lksu;->a:J

    .line 37
    .line 38
    const-wide/16 v7, -0x1

    .line 39
    .line 40
    iput-wide v7, v0, Lksu;->l:J

    .line 41
    .line 42
    iput-wide v7, v0, Lksu;->k:J

    .line 43
    .line 44
    iput-wide v7, v0, Lksu;->j:J

    .line 45
    .line 46
    iput-wide v7, v0, Lksu;->c:J

    .line 47
    .line 48
    iput-wide v7, v0, Lksu;->i:J

    .line 49
    .line 50
    iput-wide v7, v0, Lksu;->h:J

    .line 51
    .line 52
    iput-wide v7, v0, Lksu;->g:J

    .line 53
    .line 54
    iput-wide v7, v0, Lksu;->f:J

    .line 55
    .line 56
    iput-wide v7, v0, Lksu;->e:J

    .line 57
    .line 58
    iput-wide v7, v0, Lksu;->b:J

    .line 59
    .line 60
    iput-wide v7, v0, Lksu;->d:J

    .line 61
    .line 62
    const-string v0, "SodaRecognizer.java"

    .line 63
    .line 64
    const-class v5, Lksy;

    .line 65
    .line 66
    monitor-enter v5

    .line 67
    :try_start_0
    sget-object v7, Lksy;->b:Ljava/lang/Boolean;

    .line 68
    .line 69
    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    .line 70
    .line 71
    .line 72
    move-result v7

    .line 73
    const/4 v8, 0x1

    .line 74
    if-eqz v7, :cond_0

    .line 75
    .line 76
    monitor-exit v5

    .line 77
    goto :goto_0

    .line 78
    :cond_0
    sget-object v7, Lksy;->a:Lxhg;

    .line 79
    .line 80
    invoke-virtual {v7}, Lxgw;->b()Lxhu;

    .line 81
    .line 82
    .line 83
    move-result-object v7

    .line 84
    check-cast v7, Lxhd;

    .line 85
    .line 86
    const-string v9, "com/google/android/apps/inputmethod/libs/voiceime/backend/ondevice/SodaRecognizer"

    .line 87
    .line 88
    const-string v10, "initJni"

    .line 89
    .line 90
    const/16 v11, 0x62

    .line 91
    .line 92
    invoke-interface {v7, v9, v10, v11, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    check-cast v0, Lxhd;

    .line 97
    .line 98
    const-string v7, "Loading the SODA ASR-only jni library."

    .line 99
    .line 100
    invoke-interface {v0, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    const-string v0, "gboard_soda_jni"

    .line 104
    .line 105
    invoke-static {v0, v8}, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->c(Ljava/lang/String;Z)Z

    .line 106
    .line 107
    .line 108
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 109
    .line 110
    sput-object v0, Lksy;->b:Ljava/lang/Boolean;

    .line 111
    .line 112
    monitor-exit v5
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_4

    .line 113
    :goto_0
    :try_start_1
    monitor-enter v1
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_3
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    .line 114
    :try_start_2
    iget v0, v1, Lksy;->l:I

    .line 115
    .line 116
    if-eqz v0, :cond_1

    .line 117
    .line 118
    sget-object v0, Lksy;->a:Lxhg;

    .line 119
    .line 120
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    check-cast v0, Lxhd;

    .line 125
    .line 126
    const-string v2, "com/google/android/apps/inputmethod/libs/voiceime/backend/ondevice/SodaRecognizer"

    .line 127
    .line 128
    const-string v5, "startRecognition"

    .line 129
    .line 130
    const/16 v7, 0x81

    .line 131
    .line 132
    invoke-interface {v0, v2, v5, v7, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 133
    .line 134
    .line 135
    move-result-object v0

    .line 136
    check-cast v0, Lxhd;

    .line 137
    .line 138
    const-string v2, "mic is already open/closed. ignoring the start."

    .line 139
    .line 140
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 141
    .line 142
    .line 143
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 144
    invoke-virtual {v1}, Lksy;->a()V

    .line 145
    .line 146
    .line 147
    iget-object v0, v1, Lksy;->m:Lmmr;

    .line 148
    .line 149
    if-eqz v0, :cond_1c

    .line 150
    .line 151
    goto/16 :goto_d

    .line 152
    .line 153
    :cond_1
    :try_start_3
    iget-object v0, v1, Lksy;->i:Lkst;

    .line 154
    .line 155
    iget-object v5, v1, Lksy;->c:Landroid/content/Context;

    .line 156
    .line 157
    iget-object v7, v2, Lktt;->a:Ljava/io/InputStream;

    .line 158
    .line 159
    invoke-virtual {v0}, Lkst;->d()Ljava/io/InputStream;

    .line 160
    .line 161
    .line 162
    move-result-object v11

    .line 163
    iput v8, v1, Lksy;->l:I

    .line 164
    .line 165
    if-eqz v2, :cond_2

    .line 166
    .line 167
    iget-object v0, v2, Lktt;->k:Lkts;

    .line 168
    .line 169
    sget-object v2, Lkts;->a:Lkts;

    .line 170
    .line 171
    if-ne v0, v2, :cond_2

    .line 172
    .line 173
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 174
    .line 175
    .line 176
    move-result-object v0

    .line 177
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 178
    .line 179
    new-instance v2, Lksa;

    .line 180
    .line 181
    const/4 v7, 0x6

    .line 182
    invoke-direct {v2, v1, v7}, Lksa;-><init>(Ljava/lang/Object;I)V

    .line 183
    .line 184
    .line 185
    invoke-interface {v0, v2}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 186
    .line 187
    .line 188
    :cond_2
    iget-object v0, v1, Lksy;->f:Lksu;

    .line 189
    .line 190
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 191
    .line 192
    .line 193
    move-result-wide v9

    .line 194
    iput-wide v9, v0, Lksu;->c:J

    .line 195
    .line 196
    iget-object v2, v0, Lksu;->o:Lktg;

    .line 197
    .line 198
    sget-object v7, Lktg;->b:Lktg;

    .line 199
    .line 200
    if-ne v2, v7, :cond_3

    .line 201
    .line 202
    sget-object v2, Lkrh;->t:Lkrh;

    .line 203
    .line 204
    goto :goto_1

    .line 205
    :cond_3
    sget-object v2, Lkrh;->j:Lkrh;

    .line 206
    .line 207
    :goto_1
    iget-object v7, v0, Lksu;->n:Lkrs;

    .line 208
    .line 209
    invoke-virtual {v7, v9, v10, v2}, Lkrs;->b(JLkrh;)V

    .line 210
    .line 211
    .line 212
    invoke-interface {v3}, Lktf;->g()V

    .line 213
    .line 214
    .line 215
    invoke-interface {v3}, Lktf;->a()V

    .line 216
    .line 217
    .line 218
    new-instance v2, Lksz;

    .line 219
    .line 220
    iget-object v7, v1, Lksy;->d:Lqhw;

    .line 221
    .line 222
    invoke-direct {v2, v3, v0, v7}, Lksz;-><init>(Lktf;Lksu;Lqhw;)V

    .line 223
    .line 224
    .line 225
    iput-object v2, v1, Lksy;->j:Lksz;

    .line 226
    .line 227
    new-instance v12, Lmmr;

    .line 228
    .line 229
    iget-object v2, v1, Lksy;->e:Ljava/io/File;

    .line 230
    .line 231
    invoke-virtual {v2}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 232
    .line 233
    .line 234
    move-result-object v2

    .line 235
    sget-object v7, Ljava/io/File;->separator:Ljava/lang/String;

    .line 236
    .line 237
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 238
    .line 239
    .line 240
    move-result-object v2

    .line 241
    invoke-static {v7}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 242
    .line 243
    .line 244
    move-result-object v7

    .line 245
    invoke-virtual {v2, v7}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 246
    .line 247
    .line 248
    move-result-object v13

    .line 249
    iget-object v14, v1, Lksy;->h:Ljava/lang/String;

    .line 250
    .line 251
    iget-object v15, v1, Lksy;->j:Lksz;

    .line 252
    .line 253
    invoke-static {v5}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 254
    .line 255
    .line 256
    move-result-object v2

    .line 257
    const v5, 0x7f1408fc

    .line 258
    .line 259
    .line 260
    const/4 v7, 0x0

    .line 261
    invoke-virtual {v2, v5, v7}, Lcgm;->x(IZ)Z

    .line 262
    .line 263
    .line 264
    move-result v16

    .line 265
    new-instance v17, Ljava/util/HashMap;

    .line 266
    .line 267
    invoke-direct/range {v17 .. v17}, Ljava/util/HashMap;-><init>()V

    .line 268
    .line 269
    .line 270
    invoke-direct/range {v12 .. v17}, Lmmr;-><init>(Ljava/lang/String;Ljava/lang/String;Lksz;ZLjava/util/Map;)V

    .line 271
    .line 272
    .line 273
    iput-object v12, v1, Lksy;->m:Lmmr;

    .line 274
    .line 275
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 276
    .line 277
    .line 278
    move-result-wide v9

    .line 279
    iget-wide v12, v0, Lksu;->a:J

    .line 280
    .line 281
    const-wide/16 v14, 0x0

    .line 282
    .line 283
    cmp-long v2, v12, v14

    .line 284
    .line 285
    if-lez v2, :cond_4

    .line 286
    .line 287
    iget-wide v12, v0, Lksu;->d:J

    .line 288
    .line 289
    cmp-long v2, v12, v14

    .line 290
    .line 291
    if-gez v2, :cond_4

    .line 292
    .line 293
    iget-wide v12, v0, Lksu;->a:J

    .line 294
    .line 295
    sub-long/2addr v9, v12

    .line 296
    iput-wide v9, v0, Lksu;->d:J

    .line 297
    .line 298
    sget-object v2, Lkrh;->m:Lkrh;

    .line 299
    .line 300
    sget-object v5, Lkrh;->a:Lkrh;

    .line 301
    .line 302
    iget-wide v9, v0, Lksu;->d:J

    .line 303
    .line 304
    invoke-virtual {v0, v2, v5, v9, v10}, Lksu;->a(Lkrh;Lkrh;J)V

    .line 305
    .line 306
    .line 307
    :cond_4
    monitor-exit v1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 308
    if-nez v11, :cond_5

    .line 309
    .line 310
    :try_start_4
    invoke-interface {v3}, Lktf;->f()V
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_3
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 311
    .line 312
    .line 313
    invoke-virtual {v1}, Lksy;->a()V

    .line 314
    .line 315
    .line 316
    iget-object v0, v1, Lksy;->m:Lmmr;

    .line 317
    .line 318
    if-eqz v0, :cond_1c

    .line 319
    .line 320
    goto/16 :goto_d

    .line 321
    .line 322
    :cond_5
    :try_start_5
    iget-object v0, v1, Lksy;->m:Lmmr;

    .line 323
    .line 324
    iget-object v2, v0, Lmmr;->c:Ljava/lang/Object;

    .line 325
    .line 326
    check-cast v2, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 327
    .line 328
    invoke-virtual {v2, v8}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 329
    .line 330
    .line 331
    iget-object v2, v0, Lmmr;->d:Ljava/lang/Object;

    .line 332
    .line 333
    iget-object v0, v0, Lmmr;->b:Ljava/lang/Object;

    .line 334
    .line 335
    sget-object v12, Lwpr;->a:Lwpr;

    .line 336
    .line 337
    move-object v5, v2

    .line 338
    check-cast v5, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 339
    .line 340
    iget-object v5, v5, Lcom/google/android/libraries/assistant/soda/Soda;->f:Lyco;

    .line 341
    .line 342
    const-string v9, "Soda.java"

    .line 343
    .line 344
    if-eqz v5, :cond_6

    .line 345
    .line 346
    invoke-virtual {v5}, Lyco;->isDone()Z

    .line 347
    .line 348
    .line 349
    move-result v5

    .line 350
    if-nez v5, :cond_6

    .line 351
    .line 352
    move-object v5, v2

    .line 353
    check-cast v5, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 354
    .line 355
    iget-object v5, v5, Lcom/google/android/libraries/assistant/soda/Soda;->f:Lyco;

    .line 356
    .line 357
    invoke-virtual {v5}, Lyco;->isCancelled()Z

    .line 358
    .line 359
    .line 360
    move-result v5

    .line 361
    if-nez v5, :cond_6

    .line 362
    .line 363
    sget-object v0, Lcom/google/android/libraries/assistant/soda/Soda;->a:Lxhg;

    .line 364
    .line 365
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 366
    .line 367
    .line 368
    move-result-object v0

    .line 369
    check-cast v0, Lxhd;

    .line 370
    .line 371
    const-string v2, "startCapture"

    .line 372
    .line 373
    const-string v5, "com/google/android/libraries/assistant/soda/Soda"

    .line 374
    .line 375
    const/16 v7, 0x25e

    .line 376
    .line 377
    invoke-interface {v0, v5, v2, v7, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 378
    .line 379
    .line 380
    move-result-object v0

    .line 381
    check-cast v0, Lxhd;

    .line 382
    .line 383
    const-string v2, "Another SODA capture session is active. Ignoring startCapture request."

    .line 384
    .line 385
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 386
    .line 387
    .line 388
    new-instance v0, Lmpb;

    .line 389
    .line 390
    invoke-direct {v0}, Lmpb;-><init>()V

    .line 391
    .line 392
    .line 393
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 394
    .line 395
    .line 396
    goto/16 :goto_a

    .line 397
    .line 398
    :cond_6
    move-object v5, v0

    .line 399
    check-cast v5, Lablr;

    .line 400
    .line 401
    iget-boolean v5, v5, Lablr;->c:Z

    .line 402
    .line 403
    if-nez v5, :cond_7

    .line 404
    .line 405
    sget-object v5, Lcom/google/android/libraries/assistant/soda/Soda;->a:Lxhg;

    .line 406
    .line 407
    invoke-virtual {v5}, Lxgw;->c()Lxhu;

    .line 408
    .line 409
    .line 410
    move-result-object v5

    .line 411
    check-cast v5, Lxhd;

    .line 412
    .line 413
    const-string v10, "startCapture"

    .line 414
    .line 415
    const-string v13, "com/google/android/libraries/assistant/soda/Soda"

    .line 416
    .line 417
    const/16 v14, 0x265

    .line 418
    .line 419
    invoke-interface {v5, v13, v10, v14, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 420
    .line 421
    .line 422
    move-result-object v5

    .line 423
    check-cast v5, Lxhd;

    .line 424
    .line 425
    const-string v10, "Blocking calls to Soda.startCapture with InputStream are deprecated."

    .line 426
    .line 427
    invoke-interface {v5, v10}, Lxhd;->t(Ljava/lang/String;)V

    .line 428
    .line 429
    .line 430
    check-cast v0, Laaxe;

    .line 431
    .line 432
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 433
    .line 434
    .line 435
    move-result-object v0

    .line 436
    check-cast v0, Laaxb;

    .line 437
    .line 438
    invoke-virtual {v0}, Laawz;->O()V

    .line 439
    .line 440
    .line 441
    iget-object v5, v0, Laaxb;->b:Laaxe;

    .line 442
    .line 443
    check-cast v5, Lablr;

    .line 444
    .line 445
    iget v10, v5, Lablr;->b:I

    .line 446
    .line 447
    or-int/2addr v10, v8

    .line 448
    iput v10, v5, Lablr;->b:I

    .line 449
    .line 450
    iput-boolean v8, v5, Lablr;->c:Z

    .line 451
    .line 452
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 453
    .line 454
    .line 455
    move-result-object v0

    .line 456
    check-cast v0, Lablr;

    .line 457
    .line 458
    new-instance v5, Lyco;

    .line 459
    .line 460
    invoke-direct {v5}, Lyco;-><init>()V

    .line 461
    .line 462
    .line 463
    move-object v10, v2

    .line 464
    check-cast v10, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 465
    .line 466
    iput-object v5, v10, Lcom/google/android/libraries/assistant/soda/Soda;->f:Lyco;

    .line 467
    .line 468
    goto :goto_2

    .line 469
    :cond_7
    move-object v5, v2

    .line 470
    check-cast v5, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 471
    .line 472
    iput-object v6, v5, Lcom/google/android/libraries/assistant/soda/Soda;->f:Lyco;

    .line 473
    .line 474
    :goto_2
    move-object v5, v2

    .line 475
    check-cast v5, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 476
    .line 477
    iget-object v5, v5, Lcom/google/android/libraries/assistant/soda/Soda;->e:Lmox;

    .line 478
    .line 479
    if-nez v5, :cond_e

    .line 480
    .line 481
    const-string v5, "soda-background-%d"

    .line 482
    .line 483
    new-instance v10, Lmox;

    .line 484
    .line 485
    invoke-static {v5, v8}, Lcom/google/android/libraries/assistant/soda/Soda;->c(Ljava/lang/String;I)Lycf;

    .line 486
    .line 487
    .line 488
    move-result-object v5

    .line 489
    move-object v13, v0

    .line 490
    check-cast v13, Lablr;

    .line 491
    .line 492
    iget-object v13, v13, Lablr;->d:Lablo;

    .line 493
    .line 494
    if-nez v13, :cond_8

    .line 495
    .line 496
    sget-object v13, Lablo;->a:Lablo;

    .line 497
    .line 498
    :cond_8
    iget v14, v13, Lablo;->b:I

    .line 499
    .line 500
    if-ne v14, v8, :cond_9

    .line 501
    .line 502
    iget-object v13, v13, Lablo;->c:Ljava/lang/Object;

    .line 503
    .line 504
    check-cast v13, Lablq;

    .line 505
    .line 506
    goto :goto_3

    .line 507
    :cond_9
    sget-object v13, Lablq;->a:Lablq;

    .line 508
    .line 509
    :goto_3
    iget-object v13, v13, Lablq;->e:Labjx;

    .line 510
    .line 511
    if-nez v13, :cond_a

    .line 512
    .line 513
    sget-object v13, Labjx;->a:Labjx;

    .line 514
    .line 515
    :cond_a
    iget v13, v13, Labjx;->d:I

    .line 516
    .line 517
    move-object v14, v0

    .line 518
    check-cast v14, Lablr;

    .line 519
    .line 520
    iget-object v14, v14, Lablr;->d:Lablo;

    .line 521
    .line 522
    if-nez v14, :cond_b

    .line 523
    .line 524
    sget-object v14, Lablo;->a:Lablo;

    .line 525
    .line 526
    :cond_b
    iget v15, v14, Lablo;->b:I

    .line 527
    .line 528
    if-ne v15, v8, :cond_c

    .line 529
    .line 530
    iget-object v14, v14, Lablo;->c:Ljava/lang/Object;

    .line 531
    .line 532
    check-cast v14, Lablq;

    .line 533
    .line 534
    goto :goto_4

    .line 535
    :cond_c
    sget-object v14, Lablq;->a:Lablq;

    .line 536
    .line 537
    :goto_4
    iget-object v14, v14, Lablq;->e:Labjx;

    .line 538
    .line 539
    if-nez v14, :cond_d

    .line 540
    .line 541
    sget-object v14, Labjx;->a:Labjx;

    .line 542
    .line 543
    :cond_d
    iget v14, v14, Labjx;->e:I

    .line 544
    .line 545
    move-object v15, v2

    .line 546
    check-cast v15, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 547
    .line 548
    invoke-direct {v10, v5, v15, v13, v14}, Lmox;-><init>(Lyce;Lcom/google/android/libraries/assistant/soda/Soda;II)V

    .line 549
    .line 550
    .line 551
    move-object v5, v2

    .line 552
    check-cast v5, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 553
    .line 554
    iput-object v10, v5, Lcom/google/android/libraries/assistant/soda/Soda;->e:Lmox;

    .line 555
    .line 556
    :cond_e
    sget-object v5, Labeh;->a:Labeh;

    .line 557
    .line 558
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 559
    .line 560
    .line 561
    move-result-object v5

    .line 562
    invoke-virtual {v5}, Laawz;->O()V

    .line 563
    .line 564
    .line 565
    iget-object v10, v5, Laawz;->b:Laaxe;

    .line 566
    .line 567
    check-cast v10, Labeh;

    .line 568
    .line 569
    iput v7, v10, Labeh;->b:I

    .line 570
    .line 571
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 572
    .line 573
    .line 574
    move-result-object v5

    .line 575
    check-cast v5, Labeh;

    .line 576
    .line 577
    move-object v5, v2

    .line 578
    check-cast v5, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 579
    .line 580
    iget-object v5, v5, Lcom/google/android/libraries/assistant/soda/Soda;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 581
    .line 582
    invoke-virtual {v5, v7, v8}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 583
    .line 584
    .line 585
    move-result v5

    .line 586
    const-string v10, "Soda.java"

    .line 587
    .line 588
    if-eqz v5, :cond_16

    .line 589
    .line 590
    move-object v5, v2

    .line 591
    check-cast v5, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 592
    .line 593
    iput v7, v5, Lcom/google/android/libraries/assistant/soda/Soda;->k:I

    .line 594
    .line 595
    move-object v5, v2

    .line 596
    check-cast v5, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 597
    .line 598
    iput v7, v5, Lcom/google/android/libraries/assistant/soda/Soda;->j:I

    .line 599
    .line 600
    move-object v5, v0

    .line 601
    check-cast v5, Lablr;

    .line 602
    .line 603
    iget-object v5, v5, Lablr;->d:Lablo;

    .line 604
    .line 605
    if-nez v5, :cond_f

    .line 606
    .line 607
    sget-object v5, Lablo;->a:Lablo;

    .line 608
    .line 609
    :cond_f
    iget v13, v5, Lablo;->b:I

    .line 610
    .line 611
    if-ne v13, v8, :cond_10

    .line 612
    .line 613
    iget-object v5, v5, Lablo;->c:Ljava/lang/Object;

    .line 614
    .line 615
    check-cast v5, Lablq;

    .line 616
    .line 617
    goto :goto_5

    .line 618
    :cond_10
    sget-object v5, Lablq;->a:Lablq;

    .line 619
    .line 620
    :goto_5
    iget v13, v5, Lablq;->c:I

    .line 621
    .line 622
    invoke-static {v13}, La;->at(I)I

    .line 623
    .line 624
    .line 625
    move-result v13

    .line 626
    const/4 v14, 0x3

    .line 627
    if-eqz v13, :cond_11

    .line 628
    .line 629
    if-ne v13, v14, :cond_11

    .line 630
    .line 631
    move v13, v8

    .line 632
    goto :goto_6

    .line 633
    :cond_11
    move v13, v7

    .line 634
    :goto_6
    move-object v15, v2

    .line 635
    check-cast v15, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 636
    .line 637
    iput-boolean v13, v15, Lcom/google/android/libraries/assistant/soda/Soda;->g:Z

    .line 638
    .line 639
    iget-object v5, v5, Lablq;->e:Labjx;

    .line 640
    .line 641
    if-nez v5, :cond_12

    .line 642
    .line 643
    sget-object v5, Labjx;->a:Labjx;

    .line 644
    .line 645
    :cond_12
    iget v13, v5, Labjx;->e:I

    .line 646
    .line 647
    iget v5, v5, Labjx;->c:I

    .line 648
    .line 649
    invoke-static {v5}, La;->av(I)I

    .line 650
    .line 651
    .line 652
    move-result v5

    .line 653
    const/4 v15, 0x2

    .line 654
    if-nez v5, :cond_13

    .line 655
    .line 656
    move v5, v15

    .line 657
    :cond_13
    add-int/lit8 v5, v5, -0x1

    .line 658
    .line 659
    if-eq v5, v8, :cond_15

    .line 660
    .line 661
    if-eq v5, v15, :cond_14

    .line 662
    .line 663
    if-eq v5, v14, :cond_14

    .line 664
    .line 665
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 666
    .line 667
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 668
    .line 669
    .line 670
    move-result-object v2

    .line 671
    new-array v5, v8, [Ljava/lang/Object;

    .line 672
    .line 673
    aput-object v2, v5, v7

    .line 674
    .line 675
    const-string v2, "Unexpected SampleFormat: %d"

    .line 676
    .line 677
    invoke-static {v2, v5}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 678
    .line 679
    .line 680
    move-result-object v2

    .line 681
    invoke-direct {v0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 682
    .line 683
    .line 684
    throw v0

    .line 685
    :cond_14
    const/4 v15, 0x4

    .line 686
    :cond_15
    mul-int/2addr v13, v15

    .line 687
    move-object v5, v2

    .line 688
    check-cast v5, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 689
    .line 690
    iput v13, v5, Lcom/google/android/libraries/assistant/soda/Soda;->i:I

    .line 691
    .line 692
    move-object v5, v2

    .line 693
    check-cast v5, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 694
    .line 695
    const-wide/16 v13, 0x0

    .line 696
    .line 697
    iput-wide v13, v5, Lcom/google/android/libraries/assistant/soda/Soda;->h:J

    .line 698
    .line 699
    move-object v5, v2

    .line 700
    check-cast v5, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 701
    .line 702
    iget-object v5, v5, Lcom/google/android/libraries/assistant/soda/Soda;->c:Ljava/util/concurrent/locks/Lock;

    .line 703
    .line 704
    invoke-interface {v5}, Ljava/util/concurrent/locks/Lock;->lock()V
    :try_end_5
    .catch Ljava/lang/RuntimeException; {:try_start_5 .. :try_end_5} :catch_3
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 705
    .line 706
    .line 707
    :try_start_6
    move-object v5, v2

    .line 708
    check-cast v5, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 709
    .line 710
    invoke-virtual {v5}, Lcom/google/android/libraries/assistant/soda/Soda;->k()V

    .line 711
    .line 712
    .line 713
    move-object v5, v2

    .line 714
    check-cast v5, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 715
    .line 716
    iget-wide v13, v5, Lcom/google/android/libraries/assistant/soda/Soda;->d:J

    .line 717
    .line 718
    check-cast v0, Laavp;

    .line 719
    .line 720
    invoke-virtual {v0}, Laavp;->j()[B

    .line 721
    .line 722
    .line 723
    move-result-object v0

    .line 724
    move-object v5, v2

    .line 725
    check-cast v5, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 726
    .line 727
    invoke-virtual {v5, v13, v14, v0}, Lcom/google/android/libraries/assistant/soda/Soda;->nativeStartCapture(J[B)[B

    .line 728
    .line 729
    .line 730
    move-result-object v0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 731
    :try_start_7
    move-object v5, v2

    .line 732
    check-cast v5, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 733
    .line 734
    iget-object v5, v5, Lcom/google/android/libraries/assistant/soda/Soda;->c:Ljava/util/concurrent/locks/Lock;

    .line 735
    .line 736
    invoke-interface {v5}, Ljava/util/concurrent/locks/Lock;->unlock()V
    :try_end_7
    .catch Ljava/lang/RuntimeException; {:try_start_7 .. :try_end_7} :catch_3
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 737
    .line 738
    .line 739
    :try_start_8
    sget-object v5, Labeh;->a:Labeh;

    .line 740
    .line 741
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 742
    .line 743
    .line 744
    move-result-object v5

    .line 745
    invoke-static {}, Laawt;->a()Laawt;

    .line 746
    .line 747
    .line 748
    move-result-object v8

    .line 749
    invoke-virtual {v5, v0, v8}, Laavo;->z([BLaawt;)Laavo;

    .line 750
    .line 751
    .line 752
    move-result-object v0

    .line 753
    check-cast v0, Laawz;

    .line 754
    .line 755
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 756
    .line 757
    .line 758
    move-result-object v0

    .line 759
    check-cast v0, Labeh;
    :try_end_8
    .catch Laaya; {:try_start_8 .. :try_end_8} :catch_0
    .catch Ljava/lang/RuntimeException; {:try_start_8 .. :try_end_8} :catch_3
    .catchall {:try_start_8 .. :try_end_8} :catchall_3

    .line 760
    .line 761
    goto :goto_7

    .line 762
    :catch_0
    :try_start_9
    sget-object v0, Lcom/google/android/libraries/assistant/soda/Soda;->a:Lxhg;

    .line 763
    .line 764
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 765
    .line 766
    .line 767
    move-result-object v0

    .line 768
    check-cast v0, Lxhd;

    .line 769
    .line 770
    const-string v5, "convertToStatus"

    .line 771
    .line 772
    const-string v8, "com/google/android/libraries/assistant/soda/Soda"

    .line 773
    .line 774
    const-string v13, "Soda.java"

    .line 775
    .line 776
    const/16 v14, 0x5b4

    .line 777
    .line 778
    invoke-interface {v0, v8, v5, v14, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 779
    .line 780
    .line 781
    move-result-object v0

    .line 782
    check-cast v0, Lxhd;

    .line 783
    .line 784
    const-string v5, "Failed to deserialize received bytes to com.google.rpc.Status proto"

    .line 785
    .line 786
    invoke-interface {v0, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 787
    .line 788
    .line 789
    sget-object v0, Labeh;->a:Labeh;

    .line 790
    .line 791
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 792
    .line 793
    .line 794
    move-result-object v0

    .line 795
    invoke-virtual {v0}, Laawz;->O()V

    .line 796
    .line 797
    .line 798
    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 799
    .line 800
    check-cast v5, Labeh;

    .line 801
    .line 802
    const/16 v8, 0xd

    .line 803
    .line 804
    iput v8, v5, Labeh;->b:I

    .line 805
    .line 806
    invoke-virtual {v0}, Laawz;->O()V

    .line 807
    .line 808
    .line 809
    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 810
    .line 811
    check-cast v5, Labeh;

    .line 812
    .line 813
    const-string v8, "failed to deserialize received bytes to com.google.rpc.Status proto"

    .line 814
    .line 815
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 816
    .line 817
    .line 818
    iput-object v8, v5, Labeh;->c:Ljava/lang/String;

    .line 819
    .line 820
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 821
    .line 822
    .line 823
    move-result-object v0

    .line 824
    check-cast v0, Labeh;

    .line 825
    .line 826
    :goto_7
    iget v5, v0, Labeh;->b:I

    .line 827
    .line 828
    if-eqz v5, :cond_17

    .line 829
    .line 830
    sget-object v5, Lcom/google/android/libraries/assistant/soda/Soda;->a:Lxhg;

    .line 831
    .line 832
    invoke-virtual {v5}, Lxgw;->c()Lxhu;

    .line 833
    .line 834
    .line 835
    move-result-object v5

    .line 836
    check-cast v5, Lxhd;

    .line 837
    .line 838
    const-string v8, "startCaptureInternal"

    .line 839
    .line 840
    const-string v13, "com/google/android/libraries/assistant/soda/Soda"

    .line 841
    .line 842
    const/16 v14, 0x59b

    .line 843
    .line 844
    invoke-interface {v5, v13, v8, v14, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 845
    .line 846
    .line 847
    move-result-object v5

    .line 848
    check-cast v5, Lxhd;

    .line 849
    .line 850
    const-string v8, "Failed to start a SODA capture session"

    .line 851
    .line 852
    invoke-interface {v5, v8}, Lxhd;->t(Ljava/lang/String;)V

    .line 853
    .line 854
    .line 855
    move-object v5, v2

    .line 856
    check-cast v5, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 857
    .line 858
    invoke-virtual {v5}, Lcom/google/android/libraries/assistant/soda/Soda;->i()V

    .line 859
    .line 860
    .line 861
    move-object v5, v2

    .line 862
    check-cast v5, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 863
    .line 864
    iget-object v5, v5, Lcom/google/android/libraries/assistant/soda/Soda;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 865
    .line 866
    invoke-virtual {v5, v7}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 867
    .line 868
    .line 869
    goto :goto_8

    .line 870
    :catchall_0
    move-exception v0

    .line 871
    check-cast v2, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 872
    .line 873
    iget-object v2, v2, Lcom/google/android/libraries/assistant/soda/Soda;->c:Ljava/util/concurrent/locks/Lock;

    .line 874
    .line 875
    invoke-interface {v2}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 876
    .line 877
    .line 878
    throw v0

    .line 879
    :cond_16
    sget-object v0, Lcom/google/android/libraries/assistant/soda/Soda;->a:Lxhg;

    .line 880
    .line 881
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 882
    .line 883
    .line 884
    move-result-object v0

    .line 885
    check-cast v0, Lxhd;

    .line 886
    .line 887
    const-string v5, "startCaptureInternal"

    .line 888
    .line 889
    const-string v7, "com/google/android/libraries/assistant/soda/Soda"

    .line 890
    .line 891
    const/16 v8, 0x5a3

    .line 892
    .line 893
    invoke-interface {v0, v7, v5, v8, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 894
    .line 895
    .line 896
    move-result-object v0

    .line 897
    check-cast v0, Lxhd;

    .line 898
    .line 899
    const-string v5, "Another SODA capture session is active. Ignoring startCapture request."

    .line 900
    .line 901
    invoke-interface {v0, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 902
    .line 903
    .line 904
    sget-object v0, Labeh;->a:Labeh;

    .line 905
    .line 906
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 907
    .line 908
    .line 909
    move-result-object v0

    .line 910
    invoke-virtual {v0}, Laawz;->O()V

    .line 911
    .line 912
    .line 913
    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 914
    .line 915
    check-cast v5, Labeh;

    .line 916
    .line 917
    const/16 v7, 0xa

    .line 918
    .line 919
    iput v7, v5, Labeh;->b:I

    .line 920
    .line 921
    invoke-virtual {v0}, Laawz;->O()V

    .line 922
    .line 923
    .line 924
    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 925
    .line 926
    check-cast v5, Labeh;

    .line 927
    .line 928
    const-string v7, "another SODA capture session is active, ignoring startCapture request"

    .line 929
    .line 930
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 931
    .line 932
    .line 933
    iput-object v7, v5, Labeh;->c:Ljava/lang/String;

    .line 934
    .line 935
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 936
    .line 937
    .line 938
    move-result-object v0

    .line 939
    check-cast v0, Labeh;

    .line 940
    .line 941
    :cond_17
    :goto_8
    iget v5, v0, Labeh;->b:I

    .line 942
    .line 943
    if-eqz v5, :cond_18

    .line 944
    .line 945
    new-instance v2, Lmpc;

    .line 946
    .line 947
    iget-object v0, v0, Labeh;->c:Ljava/lang/String;

    .line 948
    .line 949
    invoke-direct {v2, v0}, Lmpc;-><init>(Ljava/lang/String;)V

    .line 950
    .line 951
    .line 952
    invoke-static {v2}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 953
    .line 954
    .line 955
    goto/16 :goto_a

    .line 956
    .line 957
    :cond_18
    move-object v0, v2

    .line 958
    check-cast v0, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 959
    .line 960
    iget-object v10, v0, Lcom/google/android/libraries/assistant/soda/Soda;->e:Lmox;

    .line 961
    .line 962
    new-instance v0, Lyco;

    .line 963
    .line 964
    invoke-direct {v0}, Lyco;-><init>()V

    .line 965
    .line 966
    .line 967
    iput-object v0, v10, Lmox;->f:Lyco;

    .line 968
    .line 969
    iget-object v5, v10, Lmox;->g:Ljava/lang/Object;

    .line 970
    .line 971
    monitor-enter v5
    :try_end_9
    .catch Ljava/lang/RuntimeException; {:try_start_9 .. :try_end_9} :catch_3
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 972
    :try_start_a
    iget-object v0, v10, Lmox;->b:Lyce;

    .line 973
    .line 974
    move-object/from16 v21, v9

    .line 975
    .line 976
    new-instance v9, Lftq;

    .line 977
    .line 978
    const/16 v13, 0xc

    .line 979
    .line 980
    const/4 v14, 0x0

    .line 981
    move-object/from16 v7, v21

    .line 982
    .line 983
    invoke-direct/range {v9 .. v14}, Lftq;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 984
    .line 985
    .line 986
    invoke-interface {v0, v9}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 987
    .line 988
    .line 989
    move-result-object v0

    .line 990
    iput-object v0, v10, Lmox;->h:Lycb;

    .line 991
    .line 992
    iget-object v0, v10, Lmox;->h:Lycb;

    .line 993
    .line 994
    new-instance v8, Ljap;

    .line 995
    .line 996
    const/16 v9, 0x11

    .line 997
    .line 998
    invoke-direct {v8, v10, v9}, Ljap;-><init>(Lmox;I)V

    .line 999
    .line 1000
    .line 1001
    sget-object v9, Lyav;->a:Lyav;

    .line 1002
    .line 1003
    invoke-static {v0, v8, v9}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 1004
    .line 1005
    .line 1006
    monitor-exit v5
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_1

    .line 1007
    :try_start_b
    iget-object v0, v10, Lmox;->f:Lyco;

    .line 1008
    .line 1009
    move-object v0, v2

    .line 1010
    check-cast v0, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 1011
    .line 1012
    iget-object v0, v0, Lcom/google/android/libraries/assistant/soda/Soda;->f:Lyco;
    :try_end_b
    .catch Ljava/lang/RuntimeException; {:try_start_b .. :try_end_b} :catch_3
    .catchall {:try_start_b .. :try_end_b} :catchall_3

    .line 1013
    .line 1014
    if-eqz v0, :cond_19

    .line 1015
    .line 1016
    :try_start_c
    sget-object v0, Lcom/google/android/libraries/assistant/soda/Soda;->a:Lxhg;

    .line 1017
    .line 1018
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1019
    .line 1020
    .line 1021
    move-result-object v0

    .line 1022
    check-cast v0, Lxhd;

    .line 1023
    .line 1024
    const-string v5, "com/google/android/libraries/assistant/soda/Soda"

    .line 1025
    .line 1026
    const-string v8, "startCapture"

    .line 1027
    .line 1028
    const/16 v9, 0x289

    .line 1029
    .line 1030
    invoke-interface {v0, v5, v8, v9, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1031
    .line 1032
    .line 1033
    move-result-object v0

    .line 1034
    check-cast v0, Lxhd;

    .line 1035
    .line 1036
    const-string v5, "Blocking until capture is stopped."

    .line 1037
    .line 1038
    invoke-interface {v0, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 1039
    .line 1040
    .line 1041
    check-cast v2, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 1042
    .line 1043
    iget-object v0, v2, Lcom/google/android/libraries/assistant/soda/Soda;->f:Lyco;

    .line 1044
    .line 1045
    invoke-virtual {v0}, Lxzq;->r()Ljava/lang/Object;

    .line 1046
    .line 1047
    .line 1048
    move-result-object v0

    .line 1049
    check-cast v0, Ljava/lang/Void;
    :try_end_c
    .catch Ljava/lang/InterruptedException; {:try_start_c .. :try_end_c} :catch_2
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_c .. :try_end_c} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_c .. :try_end_c} :catch_3
    .catchall {:try_start_c .. :try_end_c} :catchall_3

    .line 1050
    .line 1051
    goto :goto_a

    .line 1052
    :catch_1
    move-exception v0

    .line 1053
    goto :goto_9

    .line 1054
    :catch_2
    move-exception v0

    .line 1055
    :goto_9
    move-object/from16 v22, v0

    .line 1056
    .line 1057
    :try_start_d
    sget-object v0, Lcom/google/android/libraries/assistant/soda/Soda;->a:Lxhg;

    .line 1058
    .line 1059
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 1060
    .line 1061
    .line 1062
    move-result-object v16

    .line 1063
    const-string v19, "startCapture"

    .line 1064
    .line 1065
    const-string v18, "com/google/android/libraries/assistant/soda/Soda"

    .line 1066
    .line 1067
    const-string v17, "Exception while waiting for stop capture."

    .line 1068
    .line 1069
    const/16 v20, 0x28c

    .line 1070
    .line 1071
    move-object/from16 v21, v7

    .line 1072
    .line 1073
    invoke-static/range {v16 .. v22}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 1074
    .line 1075
    .line 1076
    :cond_19
    :goto_a
    invoke-interface {v3}, Lktf;->j()V
    :try_end_d
    .catch Ljava/lang/RuntimeException; {:try_start_d .. :try_end_d} :catch_3
    .catchall {:try_start_d .. :try_end_d} :catchall_3

    .line 1077
    .line 1078
    .line 1079
    invoke-virtual {v1}, Lksy;->a()V

    .line 1080
    .line 1081
    .line 1082
    iget-object v0, v1, Lksy;->m:Lmmr;

    .line 1083
    .line 1084
    if-eqz v0, :cond_1c

    .line 1085
    .line 1086
    goto :goto_d

    .line 1087
    :goto_b
    :try_start_e
    monitor-exit v5
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_1

    .line 1088
    :try_start_f
    throw v0
    :try_end_f
    .catch Ljava/lang/RuntimeException; {:try_start_f .. :try_end_f} :catch_3
    .catchall {:try_start_f .. :try_end_f} :catchall_3

    .line 1089
    :catchall_1
    move-exception v0

    .line 1090
    goto :goto_b

    .line 1091
    :goto_c
    :try_start_10
    monitor-exit v1
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_2

    .line 1092
    :try_start_11
    throw v0
    :try_end_11
    .catch Ljava/lang/RuntimeException; {:try_start_11 .. :try_end_11} :catch_3
    .catchall {:try_start_11 .. :try_end_11} :catchall_3

    .line 1093
    :catchall_2
    move-exception v0

    .line 1094
    goto :goto_c

    .line 1095
    :catch_3
    move-exception v0

    .line 1096
    :try_start_12
    sget-object v2, Lksy;->a:Lxhg;

    .line 1097
    .line 1098
    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    .line 1099
    .line 1100
    .line 1101
    move-result-object v2

    .line 1102
    check-cast v2, Lxhd;

    .line 1103
    .line 1104
    invoke-interface {v2, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 1105
    .line 1106
    .line 1107
    move-result-object v0

    .line 1108
    check-cast v0, Lxhd;

    .line 1109
    .line 1110
    const-string v2, "com/google/android/apps/inputmethod/libs/voiceime/backend/ondevice/SodaRecognizer"

    .line 1111
    .line 1112
    const-string v5, "startRecognition"

    .line 1113
    .line 1114
    const/16 v7, 0xab

    .line 1115
    .line 1116
    invoke-interface {v0, v2, v5, v7, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1117
    .line 1118
    .line 1119
    move-result-object v0

    .line 1120
    check-cast v0, Lxhd;

    .line 1121
    .line 1122
    const-string v2, "Error during recognition."

    .line 1123
    .line 1124
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 1125
    .line 1126
    .line 1127
    sget-object v0, Lkte;->a:Lkte;

    .line 1128
    .line 1129
    invoke-interface {v3, v0}, Lktf;->b(Lkte;)V
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_3

    .line 1130
    .line 1131
    .line 1132
    invoke-virtual {v1}, Lksy;->a()V

    .line 1133
    .line 1134
    .line 1135
    iget-object v0, v1, Lksy;->m:Lmmr;

    .line 1136
    .line 1137
    if-eqz v0, :cond_1c

    .line 1138
    .line 1139
    :goto_d
    iget-object v0, v1, Lksy;->m:Lmmr;

    .line 1140
    .line 1141
    invoke-virtual {v0}, Lmmr;->c()V

    .line 1142
    .line 1143
    .line 1144
    iput-object v6, v1, Lksy;->m:Lmmr;

    .line 1145
    .line 1146
    goto :goto_f

    .line 1147
    :catchall_3
    move-exception v0

    .line 1148
    invoke-virtual {v1}, Lksy;->a()V

    .line 1149
    .line 1150
    .line 1151
    iget-object v2, v1, Lksy;->m:Lmmr;

    .line 1152
    .line 1153
    if-eqz v2, :cond_1a

    .line 1154
    .line 1155
    iget-object v2, v1, Lksy;->m:Lmmr;

    .line 1156
    .line 1157
    invoke-virtual {v2}, Lmmr;->c()V

    .line 1158
    .line 1159
    .line 1160
    iput-object v6, v1, Lksy;->m:Lmmr;

    .line 1161
    .line 1162
    :cond_1a
    throw v0

    .line 1163
    :goto_e
    :try_start_13
    monitor-exit v5
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_4

    .line 1164
    throw v0

    .line 1165
    :catchall_4
    move-exception v0

    .line 1166
    goto :goto_e

    .line 1167
    :cond_1b
    sget-object v1, Lksy;->a:Lxhg;

    .line 1168
    .line 1169
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 1170
    .line 1171
    .line 1172
    move-result-object v1

    .line 1173
    check-cast v1, Lxhd;

    .line 1174
    .line 1175
    const-string v2, "com/google/android/apps/inputmethod/libs/voiceime/backend/ondevice/SodaRecognizer"

    .line 1176
    .line 1177
    const-string v3, "startRecognition"

    .line 1178
    .line 1179
    const/16 v5, 0x76

    .line 1180
    .line 1181
    invoke-interface {v1, v2, v3, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1182
    .line 1183
    .line 1184
    move-result-object v1

    .line 1185
    check-cast v1, Lxhd;

    .line 1186
    .line 1187
    const-string v2, "startRecognition(): Cannot run with %s"

    .line 1188
    .line 1189
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1190
    .line 1191
    .line 1192
    :cond_1c
    :goto_f
    invoke-static {v6}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1193
    .line 1194
    .line 1195
    move-result-object v0

    .line 1196
    return-object v0
.end method
