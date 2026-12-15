.class public final synthetic Lkuj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Z

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;ZI)V
    .locals 0

    .line 1
    iput p3, p0, Lkuj;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkuj;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-boolean p2, p0, Lkuj;->a:Z

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lkuj;->$cid:I

    .line 4
    .line 5
    if-eqz v1, :cond_7

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    if-eq v1, v2, :cond_6

    .line 9
    .line 10
    iget-object v1, v0, Lkuj;->b:Ljava/lang/Object;

    .line 11
    .line 12
    move-object v3, v1

    .line 13
    check-cast v3, Ltfx;

    .line 14
    .line 15
    iget-boolean v4, v3, Ltfx;->p:Z

    .line 16
    .line 17
    const-string v5, "Oration.java"

    .line 18
    .line 19
    if-eqz v4, :cond_0

    .line 20
    .line 21
    sget-object v0, Ltfx;->a:Lxhg;

    .line 22
    .line 23
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/Oration"

    .line 30
    .line 31
    const-string v3, "startSequenced"

    .line 32
    .line 33
    const/16 v4, 0xd4

    .line 34
    .line 35
    invoke-interface {v0, v2, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    check-cast v0, Lxhd;

    .line 40
    .line 41
    const-string v2, "%s already stopped, cannot start again [SD]"

    .line 42
    .line 43
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    sget-object v0, Lybx;->a:Lycb;

    .line 47
    .line 48
    return-object v0

    .line 49
    :cond_0
    sget-object v4, Ltfx;->a:Lxhg;

    .line 50
    .line 51
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 52
    .line 53
    .line 54
    move-result-object v4

    .line 55
    check-cast v4, Lxhd;

    .line 56
    .line 57
    const-string v6, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/Oration"

    .line 58
    .line 59
    const-string v7, "startSequenced"

    .line 60
    .line 61
    const/16 v8, 0xd8

    .line 62
    .line 63
    invoke-interface {v4, v6, v7, v8, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object v4

    .line 67
    check-cast v4, Lxhd;

    .line 68
    .line 69
    iget-object v5, v3, Ltfx;->q:Ljava/lang/String;

    .line 70
    .line 71
    const-string v6, "Starting %s [SD]"

    .line 72
    .line 73
    invoke-interface {v4, v6, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    iget-object v4, v3, Ltfx;->h:Ltjy;

    .line 77
    .line 78
    iget-object v5, v3, Ltfx;->e:Ltgj;

    .line 79
    .line 80
    iget-object v6, v5, Ltgj;->g:Ljava/lang/Object;

    .line 81
    .line 82
    monitor-enter v6

    .line 83
    :try_start_0
    iget-object v7, v5, Ltgj;->i:Ltge;

    .line 84
    .line 85
    sget-object v8, Ltge;->a:Ltge;

    .line 86
    .line 87
    invoke-virtual {v7, v8}, Ltge;->equals(Ljava/lang/Object;)Z

    .line 88
    .line 89
    .line 90
    move-result v7

    .line 91
    if-eqz v7, :cond_5

    .line 92
    .line 93
    sget-object v2, Ltge;->b:Ltge;

    .line 94
    .line 95
    iput-object v2, v5, Ltgj;->i:Ltge;

    .line 96
    .line 97
    monitor-exit v6
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 98
    new-instance v2, Lgqq;

    .line 99
    .line 100
    const/16 v6, 0xb

    .line 101
    .line 102
    invoke-direct {v2, v5, v6}, Lgqq;-><init>(Ljava/lang/Object;I)V

    .line 103
    .line 104
    .line 105
    iget-object v7, v5, Ltgj;->d:Lj$/time/Duration;

    .line 106
    .line 107
    iget-object v8, v5, Ltgj;->e:Lycf;

    .line 108
    .line 109
    invoke-static {v2, v7, v8}, Ltjs;->d(Lyag;Lj$/time/Duration;Lycf;)Lycb;

    .line 110
    .line 111
    .line 112
    move-result-object v2

    .line 113
    iget-object v7, v5, Ltgj;->p:Ljava/util/concurrent/atomic/AtomicReference;

    .line 114
    .line 115
    invoke-virtual {v7, v2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 116
    .line 117
    .line 118
    invoke-virtual {v5, v2}, Ltgj;->d(Lycb;)V

    .line 119
    .line 120
    .line 121
    iget-object v2, v3, Ltfx;->d:Ltev;

    .line 122
    .line 123
    iget-object v7, v3, Ltfx;->l:Ltgq;

    .line 124
    .line 125
    iget-object v8, v3, Ltfx;->f:Ltfu;

    .line 126
    .line 127
    const-string v9, "orationResponses"

    .line 128
    .line 129
    invoke-static {v8, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 130
    .line 131
    .line 132
    new-instance v9, Ltgm;

    .line 133
    .line 134
    invoke-direct {v9, v7, v8}, Ltgm;-><init>(Ltgq;Lacsc;)V

    .line 135
    .line 136
    .line 137
    invoke-interface {v2, v9}, Ltev;->b(Lacsc;)Lacsc;

    .line 138
    .line 139
    .line 140
    move-result-object v10

    .line 141
    iget-object v15, v3, Ltfx;->b:Lycf;

    .line 142
    .line 143
    iget-object v7, v3, Ltfx;->u:Limy;

    .line 144
    .line 145
    iget-object v8, v7, Limy;->b:Ljava/lang/Object;

    .line 146
    .line 147
    check-cast v8, Lskr;

    .line 148
    .line 149
    invoke-virtual {v8}, Lskr;->q()Z

    .line 150
    .line 151
    .line 152
    move-result v8

    .line 153
    const/4 v9, 0x0

    .line 154
    if-nez v8, :cond_1

    .line 155
    .line 156
    sget-object v0, Lacdg;->l:Lacdg;

    .line 157
    .line 158
    const-string v7, "Not the default keyboard."

    .line 159
    .line 160
    invoke-virtual {v0, v7}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 161
    .line 162
    .line 163
    move-result-object v0

    .line 164
    new-instance v7, Lacdh;

    .line 165
    .line 166
    invoke-direct {v7, v0, v9}, Lacdh;-><init>(Lacdg;Lacca;)V

    .line 167
    .line 168
    .line 169
    invoke-interface {v10, v7}, Lacsc;->b(Ljava/lang/Throwable;)V

    .line 170
    .line 171
    .line 172
    new-instance v0, Litl;

    .line 173
    .line 174
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 175
    .line 176
    .line 177
    goto :goto_0

    .line 178
    :cond_1
    sget-object v8, Litd;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 179
    .line 180
    invoke-virtual {v8}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 181
    .line 182
    .line 183
    move-result-object v8

    .line 184
    check-cast v8, Liqf;

    .line 185
    .line 186
    if-nez v8, :cond_2

    .line 187
    .line 188
    sget-object v0, Lacdg;->l:Lacdg;

    .line 189
    .line 190
    const-string v7, "Client callback not set."

    .line 191
    .line 192
    invoke-virtual {v0, v7}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 193
    .line 194
    .line 195
    move-result-object v0

    .line 196
    new-instance v7, Lacdh;

    .line 197
    .line 198
    invoke-direct {v7, v0, v9}, Lacdh;-><init>(Lacdg;Lacca;)V

    .line 199
    .line 200
    .line 201
    invoke-interface {v10, v7}, Lacsc;->b(Ljava/lang/Throwable;)V

    .line 202
    .line 203
    .line 204
    new-instance v0, Litl;

    .line 205
    .line 206
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 207
    .line 208
    .line 209
    goto :goto_0

    .line 210
    :cond_2
    iget-object v11, v7, Limy;->c:Ljava/lang/Object;

    .line 211
    .line 212
    iget-object v14, v7, Limy;->a:Ljava/lang/Object;

    .line 213
    .line 214
    sget-object v7, Litq;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 215
    .line 216
    invoke-static {}, Lqht;->b()Lqhw;

    .line 217
    .line 218
    .line 219
    move-result-object v13

    .line 220
    new-instance v7, Litq;

    .line 221
    .line 222
    move-object v12, v11

    .line 223
    sget-object v11, Lipk;->a:Lipk;

    .line 224
    .line 225
    move-object/from16 v16, v12

    .line 226
    .line 227
    new-instance v12, Ldis;

    .line 228
    .line 229
    invoke-direct {v12, v13, v9}, Ldis;-><init>(Ljava/lang/Object;[B)V

    .line 230
    .line 231
    .line 232
    move-object/from16 v9, v16

    .line 233
    .line 234
    check-cast v9, Lite;

    .line 235
    .line 236
    move-object/from16 v17, v9

    .line 237
    .line 238
    move-object v9, v8

    .line 239
    move-object/from16 v8, v17

    .line 240
    .line 241
    invoke-direct/range {v7 .. v14}, Litq;-><init>(Lite;Liqf;Lacsc;Lipk;Ldis;Lqhw;Ljava/util/concurrent/Executor;)V

    .line 242
    .line 243
    .line 244
    sget-object v8, Litq;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 245
    .line 246
    invoke-virtual {v8, v7}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 247
    .line 248
    .line 249
    move-result-object v8

    .line 250
    check-cast v8, Litq;

    .line 251
    .line 252
    if-eqz v8, :cond_3

    .line 253
    .line 254
    sget-object v9, Lkyp;->f:Lkyp;

    .line 255
    .line 256
    invoke-virtual {v8, v9}, Litq;->e(Lkyp;)V

    .line 257
    .line 258
    .line 259
    :cond_3
    iget-object v8, v7, Litq;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 260
    .line 261
    invoke-virtual {v8}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 262
    .line 263
    .line 264
    move-result v8

    .line 265
    if-nez v8, :cond_4

    .line 266
    .line 267
    iget-boolean v0, v0, Lkuj;->a:Z

    .line 268
    .line 269
    new-instance v8, Lefj;

    .line 270
    .line 271
    const/4 v9, 0x7

    .line 272
    invoke-direct {v8, v7, v0, v9}, Lefj;-><init>(Ljava/lang/Object;ZI)V

    .line 273
    .line 274
    .line 275
    invoke-static {v8}, Lvmf;->e(Ljava/lang/Runnable;)V

    .line 276
    .line 277
    .line 278
    :cond_4
    move-object v0, v7

    .line 279
    :goto_0
    invoke-interface {v2, v0}, Ltev;->a(Lacsc;)Lacsc;

    .line 280
    .line 281
    .line 282
    move-result-object v0

    .line 283
    new-instance v2, Lmou;

    .line 284
    .line 285
    invoke-direct {v2, v15, v0}, Lmou;-><init>(Ljava/util/concurrent/Executor;Lacsc;)V

    .line 286
    .line 287
    .line 288
    iput-object v2, v3, Ltfx;->t:Lmou;

    .line 289
    .line 290
    iget-object v0, v3, Ltfx;->t:Lmou;

    .line 291
    .line 292
    new-instance v2, Ltft;

    .line 293
    .line 294
    const/16 v7, 0x9

    .line 295
    .line 296
    invoke-direct {v2, v5, v0, v7}, Ltft;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 297
    .line 298
    .line 299
    invoke-virtual {v5, v2}, Ltgj;->e(Ljava/lang/Runnable;)V

    .line 300
    .line 301
    .line 302
    iget-object v0, v4, Ltjy;->b:Ljava/lang/String;

    .line 303
    .line 304
    iget-object v7, v3, Ltfx;->m:Ltfm;

    .line 305
    .line 306
    iget-boolean v8, v4, Ltjy;->c:Z

    .line 307
    .line 308
    iget-boolean v9, v4, Ltjy;->d:Z

    .line 309
    .line 310
    iget-object v10, v4, Ltjy;->a:Ljava/util/Locale;

    .line 311
    .line 312
    iget-object v11, v3, Ltfx;->n:Lspw;

    .line 313
    .line 314
    iget-object v12, v3, Ltfx;->t:Lmou;

    .line 315
    .line 316
    iget-object v13, v4, Ltjy;->g:Lkyd;

    .line 317
    .line 318
    invoke-virtual/range {v7 .. v13}, Ltfm;->a(ZZLjava/util/Locale;Lspw;Lacsc;Lkyd;)Lycb;

    .line 319
    .line 320
    .line 321
    move-result-object v0

    .line 322
    new-instance v2, Lrvg;

    .line 323
    .line 324
    invoke-direct {v2, v1, v6}, Lrvg;-><init>(Ljava/lang/Object;I)V

    .line 325
    .line 326
    .line 327
    new-instance v1, Lmta;

    .line 328
    .line 329
    const/16 v3, 0xe

    .line 330
    .line 331
    invoke-direct {v1, v3}, Lmta;-><init>(I)V

    .line 332
    .line 333
    .line 334
    new-instance v3, Ltjr;

    .line 335
    .line 336
    invoke-direct {v3, v2, v1}, Ltjr;-><init>(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)V

    .line 337
    .line 338
    .line 339
    invoke-static {v0, v3, v15}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 340
    .line 341
    .line 342
    return-object v0

    .line 343
    :cond_5
    :try_start_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 344
    .line 345
    const-string v1, "ProcessingQueue initialized while %s"

    .line 346
    .line 347
    iget-object v3, v5, Ltgj;->i:Ltge;

    .line 348
    .line 349
    new-array v2, v2, [Ljava/lang/Object;

    .line 350
    .line 351
    const/4 v4, 0x0

    .line 352
    aput-object v3, v2, v4

    .line 353
    .line 354
    invoke-static {v1, v2}, Lwcs;->bd(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 355
    .line 356
    .line 357
    move-result-object v1

    .line 358
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 359
    .line 360
    .line 361
    throw v0

    .line 362
    :goto_1
    monitor-exit v6
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 363
    throw v0

    .line 364
    :catchall_0
    move-exception v0

    .line 365
    goto :goto_1

    .line 366
    :cond_6
    sget-object v1, Lfzq;->d:Lxhg;

    .line 367
    .line 368
    new-instance v1, Lxnu;

    .line 369
    .line 370
    invoke-direct {v1}, Lxnu;-><init>()V

    .line 371
    .line 372
    .line 373
    iget-boolean v2, v0, Lkuj;->a:Z

    .line 374
    .line 375
    iget-object v0, v0, Lkuj;->b:Ljava/lang/Object;

    .line 376
    .line 377
    :try_start_2
    new-instance v3, Ljava/io/StringWriter;

    .line 378
    .line 379
    invoke-direct {v3}, Ljava/io/StringWriter;-><init>()V

    .line 380
    .line 381
    .line 382
    invoke-virtual {v1, v3}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 383
    .line 384
    .line 385
    new-instance v4, Ljava/io/PrintWriter;

    .line 386
    .line 387
    invoke-direct {v4, v3}, Ljava/io/PrintWriter;-><init>(Ljava/io/Writer;)V

    .line 388
    .line 389
    .line 390
    invoke-virtual {v1, v4}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 391
    .line 392
    .line 393
    move-object v5, v0

    .line 394
    check-cast v5, Luin;

    .line 395
    .line 396
    iget-object v5, v5, Luin;->g:Lyce;

    .line 397
    .line 398
    new-instance v6, Luii;

    .line 399
    .line 400
    check-cast v0, Luin;

    .line 401
    .line 402
    invoke-direct {v6, v0, v4, v2}, Luii;-><init>(Luin;Ljava/io/PrintWriter;Z)V

    .line 403
    .line 404
    .line 405
    invoke-interface {v5, v6}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 406
    .line 407
    .line 408
    move-result-object v0

    .line 409
    invoke-interface {v0}, Lycb;->get()Ljava/lang/Object;

    .line 410
    .line 411
    .line 412
    invoke-virtual {v3}, Ljava/io/StringWriter;->toString()Ljava/lang/String;

    .line 413
    .line 414
    .line 415
    move-result-object v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 416
    :try_start_3
    invoke-virtual {v1}, Lxnu;->close()V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_0

    .line 417
    .line 418
    .line 419
    goto :goto_2

    .line 420
    :catchall_1
    move-exception v0

    .line 421
    :try_start_4
    invoke-virtual {v1, v0}, Lxnu;->a(Ljava/lang/Throwable;)Ljava/lang/RuntimeException;

    .line 422
    .line 423
    .line 424
    move-result-object v0

    .line 425
    throw v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 426
    :catchall_2
    move-exception v0

    .line 427
    :try_start_5
    invoke-virtual {v1}, Lxnu;->close()V

    .line 428
    .line 429
    .line 430
    throw v0
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_0

    .line 431
    :catch_0
    move-exception v0

    .line 432
    sget-object v1, Lujt;->a:Lxin;

    .line 433
    .line 434
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 435
    .line 436
    .line 437
    move-result-object v1

    .line 438
    check-cast v1, Lxij;

    .line 439
    .line 440
    invoke-interface {v1, v0}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 441
    .line 442
    .line 443
    move-result-object v0

    .line 444
    check-cast v0, Lxij;

    .line 445
    .line 446
    const-string v1, "com/google/android/libraries/micore/superpacks/Superpacks"

    .line 447
    .line 448
    const-string v2, "getStatusReport"

    .line 449
    .line 450
    const/16 v3, 0x580

    .line 451
    .line 452
    const-string v4, "Superpacks.java"

    .line 453
    .line 454
    invoke-interface {v0, v1, v2, v3, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 455
    .line 456
    .line 457
    move-result-object v0

    .line 458
    check-cast v0, Lxij;

    .line 459
    .line 460
    const-string v1, "%s"

    .line 461
    .line 462
    const-string v2, "IOException triggered when printing the status report."

    .line 463
    .line 464
    invoke-interface {v0, v1, v2}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 465
    .line 466
    .line 467
    move-object v0, v2

    .line 468
    goto :goto_2

    .line 469
    :cond_7
    iget-object v1, v0, Lkuj;->b:Ljava/lang/Object;

    .line 470
    .line 471
    check-cast v1, Lkun;

    .line 472
    .line 473
    iget-object v1, v1, Lkun;->f:Lsmi;

    .line 474
    .line 475
    invoke-interface {v1}, Lsmi;->c()Lpfg;

    .line 476
    .line 477
    .line 478
    move-result-object v1

    .line 479
    sget-object v2, Lkrx;->a:Lxhg;

    .line 480
    .line 481
    iget-boolean v0, v0, Lkuj;->a:Z

    .line 482
    .line 483
    invoke-static {v1, v0}, Lfhz;->a(Lpfg;Z)Lpgo;

    .line 484
    .line 485
    .line 486
    move-result-object v0

    .line 487
    :goto_2
    return-object v0
.end method
