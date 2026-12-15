.class public final synthetic Lsqh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p4, p0, Lsqh;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lsqh;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lsqh;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lsqh;->c:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 13
    iput p4, p0, Lsqh;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lsqh;->b:Ljava/lang/Object;

    iput-object p2, p0, Lsqh;->c:Ljava/lang/Object;

    iput-object p3, p0, Lsqh;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;I)V
    .locals 0

    .line 14
    iput p4, p0, Lsqh;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lsqh;->a:Ljava/lang/Object;

    iput-object p2, p0, Lsqh;->c:Ljava/lang/Object;

    iput-object p3, p0, Lsqh;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Luzz;Luzw;Lvbs;I)V
    .locals 0

    .line 15
    iput p4, p0, Lsqh;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lsqh;->b:Ljava/lang/Object;

    iput-object p2, p0, Lsqh;->a:Ljava/lang/Object;

    iput-object p3, p0, Lsqh;->c:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 25

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget v0, v1, Lsqh;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x5

    .line 6
    const/4 v3, 0x0

    .line 7
    const/4 v4, 0x0

    .line 8
    const/4 v5, 0x1

    .line 9
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    iget-object v6, v1, Lsqh;->b:Ljava/lang/Object;

    .line 13
    .line 14
    iget-object v0, v1, Lsqh;->c:Ljava/lang/Object;

    .line 15
    .line 16
    goto/16 :goto_3

    .line 17
    .line 18
    :pswitch_0
    iget-object v2, v1, Lsqh;->b:Ljava/lang/Object;

    .line 19
    .line 20
    iget-object v3, v1, Lsqh;->a:Ljava/lang/Object;

    .line 21
    .line 22
    :try_start_0
    invoke-static {v2}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Luiu;

    .line 27
    .line 28
    invoke-virtual {v0}, Luiu;->e()Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-eqz v0, :cond_13

    .line 33
    .line 34
    move-object v0, v3

    .line 35
    check-cast v0, Luin;

    .line 36
    .line 37
    iget-object v0, v0, Luin;->n:Lucg;

    .line 38
    .line 39
    new-instance v6, Luij;

    .line 40
    .line 41
    invoke-direct {v6, v5}, Luij;-><init>(I)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {v0, v6}, Lucg;->r(Luen;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 45
    .line 46
    .line 47
    return-object v2

    .line 48
    :catchall_0
    move-exception v0

    .line 49
    invoke-static {v0}, Lswy;->f(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    instance-of v6, v0, Ljava/util/concurrent/CancellationException;

    .line 54
    .line 55
    if-nez v6, :cond_13

    .line 56
    .line 57
    iget-object v1, v1, Lsqh;->c:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast v3, Luin;

    .line 60
    .line 61
    iget-object v3, v3, Luin;->n:Lucg;

    .line 62
    .line 63
    new-instance v6, Luij;

    .line 64
    .line 65
    invoke-direct {v6, v4}, Luij;-><init>(I)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v3, v6}, Lucg;->r(Luen;)V

    .line 69
    .line 70
    .line 71
    invoke-virtual {v0}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    check-cast v1, Ljava/lang/String;

    .line 76
    .line 77
    invoke-static {v1}, Lujr;->a(Ljava/lang/String;)Lujm;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    const/4 v3, 0x2

    .line 82
    invoke-interface {v1, v3}, Lujm;->f(I)V

    .line 83
    .line 84
    .line 85
    if-nez v0, :cond_0

    .line 86
    .line 87
    const-string v0, ""

    .line 88
    .line 89
    :cond_0
    new-array v3, v5, [Ljava/lang/Object;

    .line 90
    .line 91
    aput-object v0, v3, v4

    .line 92
    .line 93
    const-string v0, "api"

    .line 94
    .line 95
    const-string v4, "sync_failed"

    .line 96
    .line 97
    invoke-interface {v1, v0, v4, v3}, Lujm;->c(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    return-object v2

    .line 101
    :pswitch_1
    iget-object v2, v1, Lsqh;->b:Ljava/lang/Object;

    .line 102
    .line 103
    iget-object v3, v1, Lsqh;->c:Ljava/lang/Object;

    .line 104
    .line 105
    iget-object v0, v1, Lsqh;->a:Ljava/lang/Object;

    .line 106
    .line 107
    :try_start_1
    check-cast v0, Luin;

    .line 108
    .line 109
    iget-object v0, v0, Luin;->f:Lunb;

    .line 110
    .line 111
    sget-object v9, Lupn;->k:Lupn;

    .line 112
    .line 113
    iget-object v1, v0, Lunb;->f:Lukq;

    .line 114
    .line 115
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 116
    .line 117
    .line 118
    move-result-wide v6

    .line 119
    iget-object v1, v0, Lunb;->b:Ljava/lang/Object;

    .line 120
    .line 121
    monitor-enter v1
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0

    .line 122
    :try_start_2
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 123
    .line 124
    .line 125
    move-result-wide v10

    .line 126
    move-object v4, v3

    .line 127
    check-cast v4, Ljava/lang/String;

    .line 128
    .line 129
    const-wide/16 v12, 0x0

    .line 130
    .line 131
    invoke-virtual {v0, v4, v12, v13, v5}, Lunb;->l(Ljava/lang/String;JZ)Ljava/util/List;

    .line 132
    .line 133
    .line 134
    move-result-object v4

    .line 135
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 136
    .line 137
    .line 138
    move-result-wide v12

    .line 139
    invoke-virtual {v0, v4, v9}, Lunb;->t(Ljava/util/List;Lupn;)I

    .line 140
    .line 141
    .line 142
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 143
    .line 144
    .line 145
    move-result-wide v4

    .line 146
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 147
    sub-long v0, v4, v6

    .line 148
    .line 149
    sub-long v6, v10, v6

    .line 150
    .line 151
    sub-long v14, v12, v10

    .line 152
    .line 153
    sub-long v16, v4, v12

    .line 154
    .line 155
    move-wide v12, v6

    .line 156
    :try_start_3
    move-object v6, v3

    .line 157
    check-cast v6, Ljava/lang/String;

    .line 158
    .line 159
    const-wide/16 v7, 0x0

    .line 160
    .line 161
    move-wide v10, v0

    .line 162
    invoke-static/range {v6 .. v17}, Lvki;->D(Ljava/lang/String;JLupn;JJJJ)V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_0

    .line 163
    .line 164
    .line 165
    return-object v2

    .line 166
    :goto_0
    :try_start_4
    monitor-exit v1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 167
    :try_start_5
    throw v0
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_0

    .line 168
    :catchall_1
    move-exception v0

    .line 169
    goto :goto_0

    .line 170
    :catch_0
    move-exception v0

    .line 171
    sget-object v1, Lujt;->a:Lxin;

    .line 172
    .line 173
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 174
    .line 175
    .line 176
    move-result-object v1

    .line 177
    check-cast v1, Lxij;

    .line 178
    .line 179
    invoke-interface {v1, v0}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 180
    .line 181
    .line 182
    move-result-object v0

    .line 183
    check-cast v0, Lxij;

    .line 184
    .line 185
    const-string v1, "com/google/android/libraries/micore/superpacks/Superpacks"

    .line 186
    .line 187
    const-string v4, "applyPostSyncGcBehavior"

    .line 188
    .line 189
    const/16 v5, 0x650

    .line 190
    .line 191
    const-string v6, "Superpacks.java"

    .line 192
    .line 193
    invoke-interface {v0, v1, v4, v5, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 194
    .line 195
    .line 196
    move-result-object v0

    .line 197
    check-cast v0, Lxij;

    .line 198
    .line 199
    const-string v1, "Error occurred during post-sync garbage collection on superpack: %s"

    .line 200
    .line 201
    invoke-interface {v0, v1, v3}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 202
    .line 203
    .line 204
    return-object v2

    .line 205
    :pswitch_2
    iget-object v0, v1, Lsqh;->b:Ljava/lang/Object;

    .line 206
    .line 207
    new-instance v2, Lhsr;

    .line 208
    .line 209
    iget-object v3, v1, Lsqh;->a:Ljava/lang/Object;

    .line 210
    .line 211
    const/16 v4, 0x13

    .line 212
    .line 213
    invoke-direct {v2, v3, v0, v4}, Lhsr;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 214
    .line 215
    .line 216
    move-object v4, v3

    .line 217
    check-cast v4, Ltip;

    .line 218
    .line 219
    invoke-virtual {v4, v0, v2}, Ltip;->c(Ljava/lang/Object;Ljava/util/function/Predicate;)Lwmp;

    .line 220
    .line 221
    .line 222
    move-result-object v2

    .line 223
    invoke-virtual {v2}, Lwmp;->a()Lycb;

    .line 224
    .line 225
    .line 226
    move-result-object v2

    .line 227
    invoke-static {v2}, Lwoa;->c(Lycb;)Lwoa;

    .line 228
    .line 229
    .line 230
    move-result-object v2

    .line 231
    iget-object v1, v1, Lsqh;->c:Ljava/lang/Object;

    .line 232
    .line 233
    new-instance v6, Luac;

    .line 234
    .line 235
    invoke-direct {v6, v3, v0, v1, v5}, Luac;-><init>(Ljava/lang/Object;Ljava/util/List;Ljava/lang/Object;I)V

    .line 236
    .line 237
    .line 238
    iget-object v1, v4, Ltip;->h:Ljava/util/concurrent/Executor;

    .line 239
    .line 240
    invoke-virtual {v2, v6, v1}, Lwoa;->d(Lwqz;Ljava/util/concurrent/Executor;)Lwoa;

    .line 241
    .line 242
    .line 243
    move-result-object v1

    .line 244
    invoke-static {v1}, Lxku;->aj(Lycb;)Lycb;

    .line 245
    .line 246
    .line 247
    move-result-object v1

    .line 248
    sget-object v2, Ltip;->b:Lj$/time/Duration;

    .line 249
    .line 250
    iget-object v3, v4, Ltip;->g:Lycf;

    .line 251
    .line 252
    invoke-static {v1, v2, v3}, Ltjs;->h(Lycb;Lj$/time/Duration;Lycf;)Lycb;

    .line 253
    .line 254
    .line 255
    move-result-object v1

    .line 256
    new-instance v2, Lqfv;

    .line 257
    .line 258
    const/4 v4, 0x6

    .line 259
    invoke-direct {v2, v0, v4}, Lqfv;-><init>(Ljava/lang/Object;I)V

    .line 260
    .line 261
    .line 262
    const-class v0, Ljava/lang/Throwable;

    .line 263
    .line 264
    invoke-static {v1, v0, v2, v3}, Lwcs;->E(Lycb;Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 265
    .line 266
    .line 267
    move-result-object v2

    .line 268
    return-object v2

    .line 269
    :pswitch_3
    iget-object v0, v1, Lsqh;->a:Ljava/lang/Object;

    .line 270
    .line 271
    check-cast v0, Ltil;

    .line 272
    .line 273
    iget-object v2, v0, Ltil;->B:Ljava/util/concurrent/atomic/AtomicReference;

    .line 274
    .line 275
    iget-object v3, v1, Lsqh;->c:Ljava/lang/Object;

    .line 276
    .line 277
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 278
    .line 279
    .line 280
    move-result-object v2

    .line 281
    move-object v6, v3

    .line 282
    check-cast v6, Ljava/lang/String;

    .line 283
    .line 284
    invoke-virtual {v6, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 285
    .line 286
    .line 287
    move-result v2

    .line 288
    const-string v6, "SbgAsrRunner.java"

    .line 289
    .line 290
    const/16 v7, 0x12c

    .line 291
    .line 292
    if-nez v2, :cond_1

    .line 293
    .line 294
    sget-object v0, Ltil;->a:Lxhg;

    .line 295
    .line 296
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 297
    .line 298
    .line 299
    move-result-object v0

    .line 300
    check-cast v0, Lxhd;

    .line 301
    .line 302
    sget-object v1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 303
    .line 304
    invoke-interface {v0, v7, v1}, Lxhd;->g(ILjava/util/concurrent/TimeUnit;)Lxhu;

    .line 305
    .line 306
    .line 307
    move-result-object v0

    .line 308
    check-cast v0, Lxhd;

    .line 309
    .line 310
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 311
    .line 312
    const-string v2, "processAudio"

    .line 313
    .line 314
    const/16 v4, 0x22e

    .line 315
    .line 316
    invoke-interface {v0, v1, v2, v4, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 317
    .line 318
    .line 319
    move-result-object v0

    .line 320
    check-cast v0, Lxhd;

    .line 321
    .line 322
    const-string v1, "Ignoring audio from different session, id = %s  [SD]"

    .line 323
    .line 324
    invoke-interface {v0, v1, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 325
    .line 326
    .line 327
    sget-object v2, Lybx;->a:Lycb;

    .line 328
    .line 329
    return-object v2

    .line 330
    :cond_1
    iget-object v1, v1, Lsqh;->b:Ljava/lang/Object;

    .line 331
    .line 332
    move-object v2, v1

    .line 333
    check-cast v2, Lvgi;

    .line 334
    .line 335
    iget-object v2, v2, Lvgi;->c:Laawg;

    .line 336
    .line 337
    invoke-virtual {v2}, Laawg;->A()[B

    .line 338
    .line 339
    .line 340
    move-result-object v2

    .line 341
    iget-object v8, v0, Ltil;->x:Lsnd;

    .line 342
    .line 343
    array-length v9, v2

    .line 344
    invoke-virtual {v8, v2, v9}, Lsnd;->a([BI)V

    .line 345
    .line 346
    .line 347
    invoke-virtual {v0}, Ltil;->a()V

    .line 348
    .line 349
    .line 350
    iget-object v2, v0, Ltil;->z:Ljava/util/concurrent/atomic/AtomicReference;

    .line 351
    .line 352
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 353
    .line 354
    .line 355
    move-result-object v8

    .line 356
    sget-object v9, Ltij;->b:Ltij;

    .line 357
    .line 358
    if-ne v8, v9, :cond_3

    .line 359
    .line 360
    sget-object v8, Ltil;->a:Lxhg;

    .line 361
    .line 362
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 363
    .line 364
    .line 365
    move-result-object v9

    .line 366
    check-cast v9, Lxhd;

    .line 367
    .line 368
    sget-object v10, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 369
    .line 370
    invoke-interface {v9, v7, v10}, Lxhd;->g(ILjava/util/concurrent/TimeUnit;)Lxhu;

    .line 371
    .line 372
    .line 373
    move-result-object v9

    .line 374
    check-cast v9, Lxhd;

    .line 375
    .line 376
    const-string v10, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 377
    .line 378
    const-string v11, "processAudio"

    .line 379
    .line 380
    const/16 v12, 0x237

    .line 381
    .line 382
    invoke-interface {v9, v10, v11, v12, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 383
    .line 384
    .line 385
    move-result-object v9

    .line 386
    check-cast v9, Lxhd;

    .line 387
    .line 388
    const-string v10, "ASR not ready, buffering audio, id = %s [SD]"

    .line 389
    .line 390
    invoke-interface {v9, v10, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 391
    .line 392
    .line 393
    iget-object v9, v0, Ltil;->v:Ljava/util/Queue;

    .line 394
    .line 395
    invoke-interface {v9}, Ljava/util/Queue;->size()I

    .line 396
    .line 397
    .line 398
    move-result v10

    .line 399
    add-int/2addr v10, v5

    .line 400
    const/16 v11, 0xc8

    .line 401
    .line 402
    if-le v10, v11, :cond_2

    .line 403
    .line 404
    iget-object v10, v0, Ltil;->w:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 405
    .line 406
    invoke-virtual {v10, v4, v5}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 407
    .line 408
    .line 409
    move-result v4

    .line 410
    if-eqz v4, :cond_2

    .line 411
    .line 412
    invoke-virtual {v8}, Lxgw;->d()Lxhu;

    .line 413
    .line 414
    .line 415
    move-result-object v4

    .line 416
    check-cast v4, Lxhd;

    .line 417
    .line 418
    const-string v5, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 419
    .line 420
    const-string v8, "processAudio"

    .line 421
    .line 422
    const/16 v10, 0x23b

    .line 423
    .line 424
    invoke-interface {v4, v5, v8, v10, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 425
    .line 426
    .line 427
    move-result-object v4

    .line 428
    check-cast v4, Lxhd;

    .line 429
    .line 430
    const-string v5, "Audio buffer overflowed before SBG was ready; evicting oldest audio. [SD]"

    .line 431
    .line 432
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 433
    .line 434
    .line 435
    :cond_2
    invoke-interface {v9, v1}, Ljava/util/Queue;->add(Ljava/lang/Object;)Z

    .line 436
    .line 437
    .line 438
    :cond_3
    iget-object v0, v0, Ltil;->D:Ljava/util/concurrent/atomic/AtomicReference;

    .line 439
    .line 440
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 441
    .line 442
    .line 443
    move-result-object v0

    .line 444
    check-cast v0, Lwrl;

    .line 445
    .line 446
    if-nez v0, :cond_4

    .line 447
    .line 448
    sget-object v0, Ltil;->a:Lxhg;

    .line 449
    .line 450
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 451
    .line 452
    .line 453
    move-result-object v0

    .line 454
    check-cast v0, Lxhd;

    .line 455
    .line 456
    sget-object v1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 457
    .line 458
    invoke-interface {v0, v7, v1}, Lxhd;->g(ILjava/util/concurrent/TimeUnit;)Lxhu;

    .line 459
    .line 460
    .line 461
    move-result-object v0

    .line 462
    check-cast v0, Lxhd;

    .line 463
    .line 464
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 465
    .line 466
    const-string v2, "processAudio"

    .line 467
    .line 468
    const/16 v3, 0x244

    .line 469
    .line 470
    invoke-interface {v0, v1, v2, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 471
    .line 472
    .line 473
    move-result-object v0

    .line 474
    check-cast v0, Lxhd;

    .line 475
    .line 476
    const-string v1, "Audio pipe not created, skipping [SD]"

    .line 477
    .line 478
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 479
    .line 480
    .line 481
    sget-object v2, Lybx;->a:Lycb;

    .line 482
    .line 483
    return-object v2

    .line 484
    :cond_4
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 485
    .line 486
    .line 487
    move-result-object v4

    .line 488
    sget-object v5, Ltij;->c:Ltij;

    .line 489
    .line 490
    if-eq v4, v5, :cond_5

    .line 491
    .line 492
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 493
    .line 494
    .line 495
    move-result-object v2

    .line 496
    sget-object v4, Ltij;->d:Ltij;

    .line 497
    .line 498
    if-ne v2, v4, :cond_6

    .line 499
    .line 500
    :cond_5
    :try_start_6
    iget-object v0, v0, Lwrl;->a:Ljava/lang/Object;

    .line 501
    .line 502
    check-cast v0, Ljava/nio/channels/FileChannel;

    .line 503
    .line 504
    check-cast v1, Lvgi;

    .line 505
    .line 506
    iget-object v1, v1, Lvgi;->c:Laawg;

    .line 507
    .line 508
    invoke-virtual {v1}, Laawg;->j()Ljava/nio/ByteBuffer;

    .line 509
    .line 510
    .line 511
    move-result-object v1

    .line 512
    invoke-virtual {v0, v1}, Ljava/nio/channels/FileChannel;->write(Ljava/nio/ByteBuffer;)I

    .line 513
    .line 514
    .line 515
    sget-object v0, Ltil;->a:Lxhg;

    .line 516
    .line 517
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 518
    .line 519
    .line 520
    move-result-object v0

    .line 521
    check-cast v0, Lxhd;

    .line 522
    .line 523
    sget-object v1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 524
    .line 525
    invoke-interface {v0, v7, v1}, Lxhd;->g(ILjava/util/concurrent/TimeUnit;)Lxhu;

    .line 526
    .line 527
    .line 528
    move-result-object v0

    .line 529
    check-cast v0, Lxhd;

    .line 530
    .line 531
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 532
    .line 533
    const-string v2, "processAudio"

    .line 534
    .line 535
    const/16 v4, 0x24d

    .line 536
    .line 537
    invoke-interface {v0, v1, v2, v4, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 538
    .line 539
    .line 540
    move-result-object v0

    .line 541
    check-cast v0, Lxhd;

    .line 542
    .line 543
    const-string v1, "Processing audio, id = %s [SD]"

    .line 544
    .line 545
    invoke-interface {v0, v1, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_6
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_1

    .line 546
    .line 547
    .line 548
    goto :goto_1

    .line 549
    :catch_1
    move-exception v0

    .line 550
    sget-object v1, Ltil;->a:Lxhg;

    .line 551
    .line 552
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 553
    .line 554
    .line 555
    move-result-object v1

    .line 556
    check-cast v1, Lxhd;

    .line 557
    .line 558
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 559
    .line 560
    invoke-interface {v1, v7, v2}, Lxhd;->g(ILjava/util/concurrent/TimeUnit;)Lxhu;

    .line 561
    .line 562
    .line 563
    move-result-object v1

    .line 564
    check-cast v1, Lxhd;

    .line 565
    .line 566
    invoke-interface {v1, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 567
    .line 568
    .line 569
    move-result-object v0

    .line 570
    check-cast v0, Lxhd;

    .line 571
    .line 572
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 573
    .line 574
    const-string v2, "processAudio"

    .line 575
    .line 576
    const/16 v3, 0x250

    .line 577
    .line 578
    invoke-interface {v0, v1, v2, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 579
    .line 580
    .line 581
    move-result-object v0

    .line 582
    check-cast v0, Lxhd;

    .line 583
    .line 584
    const-string v1, "Failed to write audio to audio pipe [SD]"

    .line 585
    .line 586
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 587
    .line 588
    .line 589
    :cond_6
    :goto_1
    sget-object v2, Lybx;->a:Lycb;

    .line 590
    .line 591
    return-object v2

    .line 592
    :pswitch_4
    sget-object v0, Lstu;->a:Lxhg;

    .line 593
    .line 594
    iget-object v0, v1, Lsqh;->a:Ljava/lang/Object;

    .line 595
    .line 596
    new-instance v2, Lsty;

    .line 597
    .line 598
    check-cast v0, Letd;

    .line 599
    .line 600
    iget-object v4, v0, Letd;->l:Laaxu;

    .line 601
    .line 602
    invoke-static {v4}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 603
    .line 604
    .line 605
    move-result-object v4

    .line 606
    iget-object v0, v0, Letd;->k:Laaxu;

    .line 607
    .line 608
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 609
    .line 610
    .line 611
    move-result-object v0

    .line 612
    iget-object v5, v1, Lsqh;->c:Ljava/lang/Object;

    .line 613
    .line 614
    check-cast v5, Ljava/util/Locale;

    .line 615
    .line 616
    invoke-direct {v2, v5, v4, v0}, Lsty;-><init>(Ljava/util/Locale;Lwyx;Lwyx;)V

    .line 617
    .line 618
    .line 619
    iget-object v0, v1, Lsqh;->b:Ljava/lang/Object;

    .line 620
    .line 621
    move-object v1, v0

    .line 622
    check-cast v1, Lstw;

    .line 623
    .line 624
    iget-object v4, v1, Lstw;->c:Ltje;

    .line 625
    .line 626
    invoke-virtual {v4, v2}, Ltje;->a(Ljava/lang/Object;)Lycb;

    .line 627
    .line 628
    .line 629
    move-result-object v4

    .line 630
    invoke-static {v4}, Ltjs;->l(Ljava/util/concurrent/Future;)Z

    .line 631
    .line 632
    .line 633
    move-result v5

    .line 634
    if-eqz v5, :cond_7

    .line 635
    .line 636
    move-object v2, v4

    .line 637
    return-object v2

    .line 638
    :cond_7
    invoke-static {v4}, Lxku;->aj(Lycb;)Lycb;

    .line 639
    .line 640
    .line 641
    move-result-object v4

    .line 642
    sget-object v5, Lstw;->b:Lj$/time/Duration;

    .line 643
    .line 644
    iget-object v1, v1, Lstw;->e:Lycf;

    .line 645
    .line 646
    invoke-static {v4, v5, v1}, Ltjs;->h(Lycb;Lj$/time/Duration;Lycf;)Lycb;

    .line 647
    .line 648
    .line 649
    move-result-object v4

    .line 650
    invoke-static {v4}, Lwoa;->c(Lycb;)Lwoa;

    .line 651
    .line 652
    .line 653
    move-result-object v4

    .line 654
    new-instance v5, Lnvh;

    .line 655
    .line 656
    const/16 v6, 0xf

    .line 657
    .line 658
    invoke-direct {v5, v0, v2, v6, v3}, Lnvh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 659
    .line 660
    .line 661
    const-class v6, Ljava/util/concurrent/TimeoutException;

    .line 662
    .line 663
    invoke-virtual {v4, v6, v5, v1}, Lwoa;->a(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lwoa;

    .line 664
    .line 665
    .line 666
    move-result-object v4

    .line 667
    new-instance v5, Lnvh;

    .line 668
    .line 669
    const/16 v6, 0x10

    .line 670
    .line 671
    invoke-direct {v5, v0, v2, v6, v3}, Lnvh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 672
    .line 673
    .line 674
    const-class v0, Ljava/lang/Exception;

    .line 675
    .line 676
    invoke-virtual {v4, v0, v5, v1}, Lwoa;->a(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lwoa;

    .line 677
    .line 678
    .line 679
    move-result-object v2

    .line 680
    return-object v2

    .line 681
    :pswitch_5
    iget-object v0, v1, Lsqh;->c:Ljava/lang/Object;

    .line 682
    .line 683
    const-string v2, "text"

    .line 684
    .line 685
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 686
    .line 687
    .line 688
    invoke-static {v0}, Lacyo;->am(Ljava/lang/CharSequence;)Z

    .line 689
    .line 690
    .line 691
    move-result v2

    .line 692
    if-eqz v2, :cond_8

    .line 693
    .line 694
    new-instance v0, Lste;

    .line 695
    .line 696
    invoke-direct {v0, v3}, Lste;-><init>([B)V

    .line 697
    .line 698
    .line 699
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 700
    .line 701
    .line 702
    move-result-object v2

    .line 703
    return-object v2

    .line 704
    :cond_8
    iget-object v2, v1, Lsqh;->b:Ljava/lang/Object;

    .line 705
    .line 706
    iget-object v1, v1, Lsqh;->a:Ljava/lang/Object;

    .line 707
    .line 708
    check-cast v2, Lstc;

    .line 709
    .line 710
    iget-object v6, v2, Lstc;->e:Lstl;

    .line 711
    .line 712
    new-instance v5, Laeq;

    .line 713
    .line 714
    move-object v8, v1

    .line 715
    check-cast v8, Lssy;

    .line 716
    .line 717
    move-object v7, v0

    .line 718
    check-cast v7, Ljava/lang/String;

    .line 719
    .line 720
    const/4 v9, 0x0

    .line 721
    const/16 v10, 0xa

    .line 722
    .line 723
    invoke-direct/range {v5 .. v10}, Laeq;-><init>(Lstl;Ljava/lang/String;Lssy;Lacvx;I)V

    .line 724
    .line 725
    .line 726
    iget-object v0, v6, Lstl;->b:Ladci;

    .line 727
    .line 728
    const/4 v1, 0x3

    .line 729
    invoke-static {v0, v4, v5, v1}, Lacyz;->t(Ladci;ILacxw;I)Lycb;

    .line 730
    .line 731
    .line 732
    move-result-object v2

    .line 733
    return-object v2

    .line 734
    :pswitch_6
    iget-object v0, v1, Lsqh;->a:Ljava/lang/Object;

    .line 735
    .line 736
    check-cast v0, Lkkk;

    .line 737
    .line 738
    iget-object v2, v0, Lkkk;->c:Lorm;

    .line 739
    .line 740
    invoke-virtual {v2}, Lorm;->y()Ljava/lang/Object;

    .line 741
    .line 742
    .line 743
    move-result-object v2

    .line 744
    check-cast v2, Lqno;

    .line 745
    .line 746
    iget-object v3, v1, Lsqh;->c:Ljava/lang/Object;

    .line 747
    .line 748
    check-cast v3, Lorm;

    .line 749
    .line 750
    invoke-virtual {v3}, Lorm;->y()Ljava/lang/Object;

    .line 751
    .line 752
    .line 753
    move-result-object v3

    .line 754
    check-cast v3, Lwze;

    .line 755
    .line 756
    new-instance v4, Landroid/net/Uri$Builder;

    .line 757
    .line 758
    invoke-direct {v4}, Landroid/net/Uri$Builder;-><init>()V

    .line 759
    .line 760
    .line 761
    const-string v5, "https"

    .line 762
    .line 763
    invoke-virtual {v4, v5}, Landroid/net/Uri$Builder;->scheme(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 764
    .line 765
    .line 766
    move-result-object v4

    .line 767
    const-string v5, "translation.googleapis.com"

    .line 768
    .line 769
    invoke-virtual {v4, v5}, Landroid/net/Uri$Builder;->authority(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 770
    .line 771
    .line 772
    move-result-object v4

    .line 773
    const-string v5, "language/translate/v2"

    .line 774
    .line 775
    invoke-virtual {v4, v5}, Landroid/net/Uri$Builder;->path(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 776
    .line 777
    .line 778
    move-result-object v4

    .line 779
    invoke-virtual {v3}, Lwze;->isEmpty()Z

    .line 780
    .line 781
    .line 782
    move-result v5

    .line 783
    if-eqz v5, :cond_9

    .line 784
    .line 785
    const-string v5, "key"

    .line 786
    .line 787
    const-string v6, "AIzaSyAYSi-Rp4qDuz4VYNXk1DDMnLxQUCoMhPU"

    .line 788
    .line 789
    invoke-virtual {v4, v5, v6}, Landroid/net/Uri$Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 790
    .line 791
    .line 792
    :cond_9
    iget-object v1, v1, Lsqh;->b:Ljava/lang/Object;

    .line 793
    .line 794
    check-cast v1, Lklt;

    .line 795
    .line 796
    iget-object v5, v1, Lklt;->c:Ljava/lang/String;

    .line 797
    .line 798
    const-string v6, "target"

    .line 799
    .line 800
    invoke-virtual {v4, v6, v5}, Landroid/net/Uri$Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 801
    .line 802
    .line 803
    move-result-object v5

    .line 804
    const-string v6, "format"

    .line 805
    .line 806
    const-string v7, "text"

    .line 807
    .line 808
    invoke-virtual {v5, v6, v7}, Landroid/net/Uri$Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 809
    .line 810
    .line 811
    move-result-object v5

    .line 812
    iget-object v6, v1, Lklt;->a:Ljava/lang/String;

    .line 813
    .line 814
    const-string v7, "q"

    .line 815
    .line 816
    invoke-virtual {v5, v7, v6}, Landroid/net/Uri$Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 817
    .line 818
    .line 819
    iget-object v5, v1, Lklt;->b:Ljava/lang/String;

    .line 820
    .line 821
    const-string v6, "auto"

    .line 822
    .line 823
    invoke-virtual {v6, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 824
    .line 825
    .line 826
    move-result v6

    .line 827
    if-nez v6, :cond_a

    .line 828
    .line 829
    const-string v6, "source"

    .line 830
    .line 831
    invoke-virtual {v4, v6, v5}, Landroid/net/Uri$Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 832
    .line 833
    .line 834
    :cond_a
    new-instance v5, Ljava/util/HashMap;

    .line 835
    .line 836
    invoke-direct {v5}, Ljava/util/HashMap;-><init>()V

    .line 837
    .line 838
    .line 839
    invoke-virtual {v3}, Lwze;->isEmpty()Z

    .line 840
    .line 841
    .line 842
    move-result v6

    .line 843
    if-nez v6, :cond_b

    .line 844
    .line 845
    invoke-virtual {v5, v3}, Ljava/util/HashMap;->putAll(Ljava/util/Map;)V

    .line 846
    .line 847
    .line 848
    sget-object v3, Lklj;->e:Lomh;

    .line 849
    .line 850
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 851
    .line 852
    .line 853
    move-result-object v3

    .line 854
    check-cast v3, Ljava/lang/String;

    .line 855
    .line 856
    const-string v6, "X-Goog-Api-Key"

    .line 857
    .line 858
    invoke-virtual {v5, v6, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 859
    .line 860
    .line 861
    :cond_b
    iget-boolean v1, v1, Lklt;->d:Z

    .line 862
    .line 863
    if-eqz v1, :cond_c

    .line 864
    .line 865
    sget-object v1, Lkkk;->b:Ljava/lang/String;

    .line 866
    .line 867
    goto :goto_2

    .line 868
    :cond_c
    const-string v1, "no-cache, no-store"

    .line 869
    .line 870
    :goto_2
    iget-object v3, v0, Lkkk;->e:Ljava/lang/String;

    .line 871
    .line 872
    const-string v6, "CacheControl"

    .line 873
    .line 874
    invoke-virtual {v5, v6, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 875
    .line 876
    .line 877
    const-string v1, "Accept-Charset"

    .line 878
    .line 879
    const-string v6, "Utf-8"

    .line 880
    .line 881
    invoke-virtual {v5, v1, v6}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 882
    .line 883
    .line 884
    const-string v1, "User-Agent"

    .line 885
    .line 886
    invoke-virtual {v5, v1, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 887
    .line 888
    .line 889
    iget-object v0, v0, Lkkk;->d:Landroid/content/Context;

    .line 890
    .line 891
    invoke-static {v0}, Lqnu;->a(Landroid/content/Context;)Lqnr;

    .line 892
    .line 893
    .line 894
    move-result-object v0

    .line 895
    sget-object v1, Lqns;->a:Lqns;

    .line 896
    .line 897
    iput-object v1, v0, Lqnr;->a:Lqns;

    .line 898
    .line 899
    invoke-virtual {v4}, Landroid/net/Uri$Builder;->build()Landroid/net/Uri;

    .line 900
    .line 901
    .line 902
    move-result-object v1

    .line 903
    invoke-virtual {v0, v1}, Lqnr;->g(Landroid/net/Uri;)V

    .line 904
    .line 905
    .line 906
    invoke-virtual {v0, v5}, Lqnr;->h(Ljava/util/Map;)V

    .line 907
    .line 908
    .line 909
    invoke-virtual {v0}, Lqnr;->a()Lqnu;

    .line 910
    .line 911
    .line 912
    move-result-object v0

    .line 913
    invoke-interface {v2, v0}, Lqno;->c(Lqnu;)Lycb;

    .line 914
    .line 915
    .line 916
    move-result-object v0

    .line 917
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 918
    .line 919
    .line 920
    move-result-object v2

    .line 921
    return-object v2

    .line 922
    :pswitch_7
    iget-object v0, v1, Lsqh;->a:Ljava/lang/Object;

    .line 923
    .line 924
    move-object v3, v0

    .line 925
    check-cast v3, Lsqi;

    .line 926
    .line 927
    iget-object v6, v3, Lsqi;->c:Lsqf;

    .line 928
    .line 929
    iget-object v7, v1, Lsqh;->b:Ljava/lang/Object;

    .line 930
    .line 931
    if-eqz v6, :cond_d

    .line 932
    .line 933
    iget-object v8, v6, Lsqf;->r:Lacjv;

    .line 934
    .line 935
    invoke-virtual {v8}, Lacjv;->F()Z

    .line 936
    .line 937
    .line 938
    move-result v8

    .line 939
    if-eqz v8, :cond_d

    .line 940
    .line 941
    sget-object v0, Lsqf;->a:Lxhg;

    .line 942
    .line 943
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 944
    .line 945
    .line 946
    move-result-object v0

    .line 947
    check-cast v0, Lxhd;

    .line 948
    .line 949
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/Dictation"

    .line 950
    .line 951
    const-string v3, "adoptStartDictationRequestSpan"

    .line 952
    .line 953
    const/16 v8, 0x111

    .line 954
    .line 955
    const-string v9, "Dictation.java"

    .line 956
    .line 957
    invoke-interface {v0, v1, v3, v8, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 958
    .line 959
    .line 960
    move-result-object v0

    .line 961
    check-cast v0, Lxhd;

    .line 962
    .line 963
    iget-object v1, v6, Lsqf;->o:Ljava/lang/String;

    .line 964
    .line 965
    const-string v3, "Updating %s with possibly changed params [SD]"

    .line 966
    .line 967
    invoke-interface {v0, v3, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 968
    .line 969
    .line 970
    iget-object v0, v6, Lsqf;->m:Ltjn;

    .line 971
    .line 972
    iget-object v0, v0, Ltjn;->a:Ljava/util/Locale;

    .line 973
    .line 974
    check-cast v7, Ltjn;

    .line 975
    .line 976
    iget-object v1, v7, Ltjn;->a:Ljava/util/Locale;

    .line 977
    .line 978
    invoke-virtual {v0, v1}, Ljava/util/Locale;->equals(Ljava/lang/Object;)Z

    .line 979
    .line 980
    .line 981
    move-result v0

    .line 982
    xor-int/2addr v0, v5

    .line 983
    new-instance v1, Lyjr;

    .line 984
    .line 985
    invoke-direct {v1, v7}, Lyjr;-><init>(Ltjn;)V

    .line 986
    .line 987
    .line 988
    iget-object v3, v6, Lsqf;->m:Ltjn;

    .line 989
    .line 990
    iget-object v3, v3, Ltjn;->g:Ljava/lang/String;

    .line 991
    .line 992
    invoke-virtual {v1, v3}, Lyjr;->c(Ljava/lang/String;)V

    .line 993
    .line 994
    .line 995
    invoke-virtual {v1}, Lyjr;->b()Ltjn;

    .line 996
    .line 997
    .line 998
    move-result-object v1

    .line 999
    iput-object v1, v6, Lsqf;->m:Ltjn;

    .line 1000
    .line 1001
    iget-object v1, v6, Lsqf;->f:Ltjz;

    .line 1002
    .line 1003
    iget-object v3, v6, Lsqf;->m:Ltjn;

    .line 1004
    .line 1005
    iget-object v3, v3, Ltjn;->e:Lj$/time/Duration;

    .line 1006
    .line 1007
    iget-object v1, v1, Ltjz;->c:Ljava/lang/Object;

    .line 1008
    .line 1009
    check-cast v1, Ljava/util/concurrent/atomic/AtomicReference;

    .line 1010
    .line 1011
    invoke-virtual {v1, v3}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 1012
    .line 1013
    .line 1014
    invoke-virtual {v6}, Lsqf;->c()V

    .line 1015
    .line 1016
    .line 1017
    iget-object v1, v6, Lsqf;->c:Ltgb;

    .line 1018
    .line 1019
    new-instance v3, Lryv;

    .line 1020
    .line 1021
    invoke-direct {v3, v1, v2}, Lryv;-><init>(Ljava/lang/Object;I)V

    .line 1022
    .line 1023
    .line 1024
    iget-object v1, v1, Ltgb;->b:Ljava/util/concurrent/Executor;

    .line 1025
    .line 1026
    invoke-static {v3, v1}, Lxku;->am(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 1027
    .line 1028
    .line 1029
    move-result-object v1

    .line 1030
    new-instance v2, Lsqd;

    .line 1031
    .line 1032
    invoke-direct {v2, v6, v7, v0, v4}, Lsqd;-><init>(Lsqf;Ltjn;ZI)V

    .line 1033
    .line 1034
    .line 1035
    iget-object v0, v6, Lsqf;->h:Ljava/util/concurrent/Executor;

    .line 1036
    .line 1037
    invoke-static {v1, v2, v0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 1038
    .line 1039
    .line 1040
    move-result-object v2

    .line 1041
    return-object v2

    .line 1042
    :cond_d
    iget-object v1, v1, Lsqh;->c:Ljava/lang/Object;

    .line 1043
    .line 1044
    iget-object v2, v3, Lsqi;->e:Llhc;

    .line 1045
    .line 1046
    new-instance v10, Lacjv;

    .line 1047
    .line 1048
    invoke-direct {v10, v0}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 1049
    .line 1050
    .line 1051
    iget-object v0, v2, Llhc;->a:Ljava/lang/Object;

    .line 1052
    .line 1053
    check-cast v0, Lubv;

    .line 1054
    .line 1055
    iget-object v2, v0, Lubv;->d:Ljava/lang/Object;

    .line 1056
    .line 1057
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 1058
    .line 1059
    .line 1060
    move-result-object v2

    .line 1061
    move-object v12, v2

    .line 1062
    check-cast v12, Ltad;

    .line 1063
    .line 1064
    iget-object v2, v0, Lubv;->b:Ljava/lang/Object;

    .line 1065
    .line 1066
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 1067
    .line 1068
    .line 1069
    move-result-object v2

    .line 1070
    move-object v13, v2

    .line 1071
    check-cast v13, Luci;

    .line 1072
    .line 1073
    iget-object v2, v0, Lubv;->f:Ljava/lang/Object;

    .line 1074
    .line 1075
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 1076
    .line 1077
    .line 1078
    move-result-object v2

    .line 1079
    move-object v14, v2

    .line 1080
    check-cast v14, Llhc;

    .line 1081
    .line 1082
    iget-object v2, v0, Lubv;->l:Ljava/lang/Object;

    .line 1083
    .line 1084
    iget-object v4, v0, Lubv;->j:Ljava/lang/Object;

    .line 1085
    .line 1086
    check-cast v2, Lsqa;

    .line 1087
    .line 1088
    invoke-virtual {v2}, Lsqa;->a()Lspy;

    .line 1089
    .line 1090
    .line 1091
    move-result-object v15

    .line 1092
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 1093
    .line 1094
    .line 1095
    move-result-object v2

    .line 1096
    move-object/from16 v16, v2

    .line 1097
    .line 1098
    check-cast v16, Ltea;

    .line 1099
    .line 1100
    iget-object v2, v0, Lubv;->c:Ljava/lang/Object;

    .line 1101
    .line 1102
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 1103
    .line 1104
    .line 1105
    move-result-object v2

    .line 1106
    move-object/from16 v17, v2

    .line 1107
    .line 1108
    check-cast v17, Ltfc;

    .line 1109
    .line 1110
    iget-object v2, v0, Lubv;->a:Ljava/lang/Object;

    .line 1111
    .line 1112
    iget-object v4, v0, Lubv;->e:Ljava/lang/Object;

    .line 1113
    .line 1114
    check-cast v2, Labuc;

    .line 1115
    .line 1116
    iget-object v2, v2, Labuc;->a:Ljava/lang/Object;

    .line 1117
    .line 1118
    move-object/from16 v18, v2

    .line 1119
    .line 1120
    check-cast v18, Lucg;

    .line 1121
    .line 1122
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 1123
    .line 1124
    .line 1125
    move-result-object v2

    .line 1126
    move-object/from16 v19, v2

    .line 1127
    .line 1128
    check-cast v19, Ltkn;

    .line 1129
    .line 1130
    iget-object v2, v0, Lubv;->h:Ljava/lang/Object;

    .line 1131
    .line 1132
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 1133
    .line 1134
    .line 1135
    move-result-object v2

    .line 1136
    move-object/from16 v20, v2

    .line 1137
    .line 1138
    check-cast v20, Lssp;

    .line 1139
    .line 1140
    iget-object v2, v0, Lubv;->g:Ljava/lang/Object;

    .line 1141
    .line 1142
    iget-object v4, v0, Lubv;->i:Ljava/lang/Object;

    .line 1143
    .line 1144
    check-cast v2, Labuc;

    .line 1145
    .line 1146
    iget-object v2, v2, Labuc;->a:Ljava/lang/Object;

    .line 1147
    .line 1148
    move-object/from16 v21, v2

    .line 1149
    .line 1150
    check-cast v21, Lucg;

    .line 1151
    .line 1152
    invoke-static {}, Lnqj;->c()Lycf;

    .line 1153
    .line 1154
    .line 1155
    move-result-object v22

    .line 1156
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 1157
    .line 1158
    .line 1159
    move-result-object v2

    .line 1160
    move-object/from16 v23, v2

    .line 1161
    .line 1162
    check-cast v23, Lmph;

    .line 1163
    .line 1164
    iget-object v0, v0, Lubv;->k:Ljava/lang/Object;

    .line 1165
    .line 1166
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 1167
    .line 1168
    .line 1169
    move-result-object v0

    .line 1170
    move-object/from16 v24, v0

    .line 1171
    .line 1172
    check-cast v24, Ltkw;

    .line 1173
    .line 1174
    new-instance v8, Lsqf;

    .line 1175
    .line 1176
    move-object v11, v1

    .line 1177
    check-cast v11, Lswf;

    .line 1178
    .line 1179
    move-object v9, v7

    .line 1180
    check-cast v9, Ltjn;

    .line 1181
    .line 1182
    invoke-direct/range {v8 .. v24}, Lsqf;-><init>(Ltjn;Lacjv;Lswf;Ltad;Luci;Llhc;Lspy;Ltea;Ltfc;Lucg;Ltkn;Lssp;Lucg;Lycf;Lmph;Ltkw;)V

    .line 1183
    .line 1184
    .line 1185
    iput-object v8, v3, Lsqi;->c:Lsqf;

    .line 1186
    .line 1187
    invoke-virtual {v8}, Lsqf;->a()Lycb;

    .line 1188
    .line 1189
    .line 1190
    move-result-object v2

    .line 1191
    return-object v2

    .line 1192
    :goto_3
    :try_start_7
    move-object v7, v6

    .line 1193
    check-cast v7, Luzz;

    .line 1194
    .line 1195
    iget-object v7, v7, Luzz;->e:Lactd;

    .line 1196
    .line 1197
    invoke-interface {v7}, Lactd;->get()Ljava/lang/Object;

    .line 1198
    .line 1199
    .line 1200
    move-result-object v7

    .line 1201
    check-cast v7, Ladql;

    .line 1202
    .line 1203
    iget v7, v7, Ladql;->e:I

    .line 1204
    .line 1205
    invoke-static {v7}, La;->az(I)I

    .line 1206
    .line 1207
    .line 1208
    move-result v7
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 1209
    iget-object v1, v1, Lsqh;->a:Ljava/lang/Object;

    .line 1210
    .line 1211
    if-eqz v7, :cond_e

    .line 1212
    .line 1213
    if-ne v7, v2, :cond_e

    .line 1214
    .line 1215
    :try_start_8
    move-object v2, v1

    .line 1216
    check-cast v2, Luzw;

    .line 1217
    .line 1218
    check-cast v0, Lvbs;

    .line 1219
    .line 1220
    iput-object v0, v2, Luzw;->p:Lvbs;

    .line 1221
    .line 1222
    :cond_e
    move-object v0, v6

    .line 1223
    check-cast v0, Luzz;

    .line 1224
    .line 1225
    iget-object v0, v0, Luzz;->a:Landroid/content/Context;

    .line 1226
    .line 1227
    move-object v2, v6

    .line 1228
    check-cast v2, Luzz;

    .line 1229
    .line 1230
    iget-object v2, v2, Luzz;->h:Lucn;

    .line 1231
    .line 1232
    invoke-virtual {v2}, Lucn;->b()Ladqh;

    .line 1233
    .line 1234
    .line 1235
    move-result-object v2

    .line 1236
    move-object v7, v1

    .line 1237
    check-cast v7, Luzw;

    .line 1238
    .line 1239
    iput-object v2, v7, Luzw;->l:Ladqh;

    .line 1240
    .line 1241
    const-string v12, "NetworkCapture.java"
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_3

    .line 1242
    .line 1243
    const/4 v2, -0x1

    .line 1244
    :try_start_9
    const-string v7, "connectivity"

    .line 1245
    .line 1246
    invoke-virtual {v0, v7}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 1247
    .line 1248
    .line 1249
    move-result-object v0

    .line 1250
    check-cast v0, Landroid/net/ConnectivityManager;

    .line 1251
    .line 1252
    if-eqz v0, :cond_f

    .line 1253
    .line 1254
    invoke-virtual {v0}, Landroid/net/ConnectivityManager;->getActiveNetworkInfo()Landroid/net/NetworkInfo;

    .line 1255
    .line 1256
    .line 1257
    move-result-object v0

    .line 1258
    if-eqz v0, :cond_f

    .line 1259
    .line 1260
    invoke-virtual {v0}, Landroid/net/NetworkInfo;->getType()I

    .line 1261
    .line 1262
    .line 1263
    move-result v2
    :try_end_9
    .catch Ljava/lang/SecurityException; {:try_start_9 .. :try_end_9} :catch_2
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 1264
    goto :goto_4

    .line 1265
    :catch_2
    move-exception v0

    .line 1266
    move-object v13, v0

    .line 1267
    :try_start_a
    sget-object v0, Lusp;->a:Lxhg;

    .line 1268
    .line 1269
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1270
    .line 1271
    .line 1272
    move-result-object v7

    .line 1273
    const-string v9, "com/google/android/libraries/performance/primes/metrics/network/NetworkCapture"

    .line 1274
    .line 1275
    const-string v10, "getNetworkType"

    .line 1276
    .line 1277
    const-string v8, "Failed to get network type, Please add: android.permission.ACCESS_NETWORK_STATE to AndroidManifest.xml"

    .line 1278
    .line 1279
    const/16 v11, 0x24

    .line 1280
    .line 1281
    invoke-static/range {v7 .. v13}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 1282
    .line 1283
    .line 1284
    :cond_f
    :goto_4
    invoke-static {v2}, Lzzh;->b(I)I

    .line 1285
    .line 1286
    .line 1287
    move-result v0

    .line 1288
    if-eqz v0, :cond_10

    .line 1289
    .line 1290
    move v5, v0

    .line 1291
    :cond_10
    move-object v0, v1

    .line 1292
    check-cast v0, Luzw;

    .line 1293
    .line 1294
    iput v5, v0, Luzw;->q:I

    .line 1295
    .line 1296
    move-object v0, v6

    .line 1297
    check-cast v0, Luzz;

    .line 1298
    .line 1299
    iget-object v0, v0, Luzz;->b:Labso;

    .line 1300
    .line 1301
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 1302
    .line 1303
    .line 1304
    move-result-object v0

    .line 1305
    check-cast v0, Luzv;

    .line 1306
    .line 1307
    iget v0, v0, Luzv;->a:I

    .line 1308
    .line 1309
    move-object v2, v6

    .line 1310
    check-cast v2, Luzz;

    .line 1311
    .line 1312
    iget-object v2, v2, Luzz;->c:Ljava/lang/Object;

    .line 1313
    .line 1314
    monitor-enter v2
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_3

    .line 1315
    :try_start_b
    move-object v5, v6

    .line 1316
    check-cast v5, Luzz;

    .line 1317
    .line 1318
    iget-object v5, v5, Luzz;->f:Ljava/util/ArrayList;

    .line 1319
    .line 1320
    invoke-virtual {v5, v0}, Ljava/util/ArrayList;->ensureCapacity(I)V

    .line 1321
    .line 1322
    .line 1323
    move-object v5, v6

    .line 1324
    check-cast v5, Luzz;

    .line 1325
    .line 1326
    iget-object v5, v5, Luzz;->f:Ljava/util/ArrayList;

    .line 1327
    .line 1328
    invoke-virtual {v5, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 1329
    .line 1330
    .line 1331
    move-object v1, v6

    .line 1332
    check-cast v1, Luzz;

    .line 1333
    .line 1334
    iget-object v1, v1, Luzz;->f:Ljava/util/ArrayList;

    .line 1335
    .line 1336
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 1337
    .line 1338
    .line 1339
    move-result v1

    .line 1340
    if-lt v1, v0, :cond_11

    .line 1341
    .line 1342
    move-object v0, v6

    .line 1343
    check-cast v0, Luzz;

    .line 1344
    .line 1345
    iget-object v3, v0, Luzz;->f:Ljava/util/ArrayList;

    .line 1346
    .line 1347
    new-instance v0, Ljava/util/ArrayList;

    .line 1348
    .line 1349
    invoke-direct {v0, v4}, Ljava/util/ArrayList;-><init>(I)V

    .line 1350
    .line 1351
    .line 1352
    move-object v1, v6

    .line 1353
    check-cast v1, Luzz;

    .line 1354
    .line 1355
    iput-object v0, v1, Luzz;->f:Ljava/util/ArrayList;

    .line 1356
    .line 1357
    :cond_11
    monitor-exit v2
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_2

    .line 1358
    if-nez v3, :cond_12

    .line 1359
    .line 1360
    :try_start_c
    sget-object v0, Lybx;->a:Lycb;

    .line 1361
    .line 1362
    goto :goto_5

    .line 1363
    :cond_12
    move-object v0, v6

    .line 1364
    check-cast v0, Luzz;

    .line 1365
    .line 1366
    iget-object v0, v0, Luzz;->d:Labso;

    .line 1367
    .line 1368
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 1369
    .line 1370
    .line 1371
    move-result-object v0

    .line 1372
    check-cast v0, Luzx;

    .line 1373
    .line 1374
    invoke-virtual {v0, v3}, Luzx;->c(Ljava/lang/Iterable;)Ladrf;

    .line 1375
    .line 1376
    .line 1377
    move-result-object v0

    .line 1378
    move-object v1, v6

    .line 1379
    check-cast v1, Luzz;

    .line 1380
    .line 1381
    invoke-virtual {v1, v0}, Luzz;->b(Ladrf;)Lycb;

    .line 1382
    .line 1383
    .line 1384
    move-result-object v0
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_3

    .line 1385
    :goto_5
    move-object v2, v0

    .line 1386
    check-cast v6, Luzz;

    .line 1387
    .line 1388
    iget-object v0, v6, Luzz;->g:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 1389
    .line 1390
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->decrementAndGet()I

    .line 1391
    .line 1392
    .line 1393
    :cond_13
    return-object v2

    .line 1394
    :goto_6
    :try_start_d
    monitor-exit v2
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_2

    .line 1395
    :try_start_e
    throw v0
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_3

    .line 1396
    :catchall_2
    move-exception v0

    .line 1397
    goto :goto_6

    .line 1398
    :catchall_3
    move-exception v0

    .line 1399
    check-cast v6, Luzz;

    .line 1400
    .line 1401
    iget-object v1, v6, Luzz;->g:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 1402
    .line 1403
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicInteger;->decrementAndGet()I

    .line 1404
    .line 1405
    .line 1406
    throw v0

    .line 1407
    :pswitch_data_0
    .packed-switch 0x0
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
