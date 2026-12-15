.class public final synthetic Llvb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyqk;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Llvb;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Llvb;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 9

    .line 1
    iget v0, p0, Llvb;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    if-eqz v0, :cond_14

    .line 5
    .line 6
    const/4 v2, 0x5

    .line 7
    const/4 v3, 0x0

    .line 8
    const/4 v4, 0x1

    .line 9
    if-eq v0, v4, :cond_11

    .line 10
    .line 11
    const/4 v5, 0x2

    .line 12
    const/4 v6, 0x3

    .line 13
    const/4 v7, 0x0

    .line 14
    if-eq v0, v5, :cond_9

    .line 15
    .line 16
    if-eq v0, v6, :cond_4

    .line 17
    .line 18
    if-eq v0, v1, :cond_3

    .line 19
    .line 20
    iget-object p0, p0, Llvb;->a:Ljava/lang/Object;

    .line 21
    .line 22
    if-eq v0, v2, :cond_2

    .line 23
    .line 24
    new-instance v0, Ljava/util/ArrayList;

    .line 25
    .line 26
    check-cast p0, [Ljava/lang/Object;

    .line 27
    .line 28
    array-length v1, p0

    .line 29
    invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(I)V

    .line 30
    .line 31
    .line 32
    move v2, v3

    .line 33
    :goto_0
    if-ge v2, v1, :cond_0

    .line 34
    .line 35
    aget-object v4, p0, v2

    .line 36
    .line 37
    check-cast v4, Lyqs;

    .line 38
    .line 39
    invoke-virtual {v0, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 40
    .line 41
    .line 42
    invoke-virtual {v4}, Lyqs;->o()V

    .line 43
    .line 44
    .line 45
    add-int/lit8 v2, v2, 0x1

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 49
    .line 50
    .line 51
    move-result p0

    .line 52
    move v1, v3

    .line 53
    :goto_1
    if-ge v1, p0, :cond_1

    .line 54
    .line 55
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    check-cast v2, Lyqs;

    .line 60
    .line 61
    invoke-virtual {v2}, Lyqs;->p()V

    .line 62
    .line 63
    .line 64
    add-int/lit8 v1, v1, 0x1

    .line 65
    .line 66
    goto :goto_1

    .line 67
    :cond_1
    sget-object p0, Labeh;->a:Labeh;

    .line 68
    .line 69
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    invoke-virtual {p0}, Laawz;->O()V

    .line 74
    .line 75
    .line 76
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 77
    .line 78
    check-cast v0, Labeh;

    .line 79
    .line 80
    iput v3, v0, Labeh;->b:I

    .line 81
    .line 82
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    check-cast p0, Labeh;

    .line 87
    .line 88
    invoke-virtual {p0}, Laavp;->j()[B

    .line 89
    .line 90
    .line 91
    move-result-object v7

    .line 92
    return-object v7

    .line 93
    :cond_2
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 94
    .line 95
    .line 96
    return-object v7

    .line 97
    :cond_3
    iget-object p0, p0, Llvb;->a:Ljava/lang/Object;

    .line 98
    .line 99
    check-cast p0, Ljava/io/File;

    .line 100
    .line 101
    invoke-virtual {p0}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 102
    .line 103
    .line 104
    move-result-object v7

    .line 105
    return-object v7

    .line 106
    :cond_4
    invoke-static {}, Ljava/lang/Thread;->interrupted()Z

    .line 107
    .line 108
    .line 109
    move-result v0

    .line 110
    if-nez v0, :cond_8

    .line 111
    .line 112
    iget-object p0, p0, Llvb;->a:Ljava/lang/Object;

    .line 113
    .line 114
    check-cast p0, Lugi;

    .line 115
    .line 116
    iget-object v0, p0, Lugi;->b:Lugl;

    .line 117
    .line 118
    invoke-virtual {v0}, Lugl;->get()Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v0

    .line 122
    check-cast v0, Ljava/lang/Boolean;

    .line 123
    .line 124
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 125
    .line 126
    .line 127
    move-result v0

    .line 128
    iget-object v1, p0, Lugi;->f:Llug;

    .line 129
    .line 130
    iget-object v2, p0, Lugi;->c:Ljava/lang/String;

    .line 131
    .line 132
    if-eqz v0, :cond_5

    .line 133
    .line 134
    sget-object p0, Lufj;->j:Lufj;

    .line 135
    .line 136
    invoke-interface {v1, p0, v2}, Llug;->g(Lufj;Ljava/lang/String;)V

    .line 137
    .line 138
    .line 139
    goto :goto_3

    .line 140
    :cond_5
    iget-object v0, p0, Lugi;->e:Lufk;

    .line 141
    .line 142
    iget-object v5, p0, Lugi;->d:Ljava/lang/String;

    .line 143
    .line 144
    iget-object v6, p0, Lugi;->g:Lugo;

    .line 145
    .line 146
    iget-boolean v7, p0, Lugi;->j:Z

    .line 147
    .line 148
    if-eqz v7, :cond_6

    .line 149
    .line 150
    invoke-interface {v6, v0, v5}, Lugo;->a(Lufk;Ljava/lang/String;)Ljava/util/Set;

    .line 151
    .line 152
    .line 153
    move-result-object v0

    .line 154
    goto :goto_2

    .line 155
    :cond_6
    invoke-interface {v6, v0, v5}, Lugo;->b(Lufk;Ljava/lang/String;)Ljava/util/Set;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    :goto_2
    invoke-interface {v0}, Ljava/util/Set;->isEmpty()Z

    .line 160
    .line 161
    .line 162
    move-result v5

    .line 163
    if-nez v5, :cond_7

    .line 164
    .line 165
    iget-object p0, p0, Lugi;->a:Luey;

    .line 166
    .line 167
    new-array v4, v4, [Ljava/lang/Object;

    .line 168
    .line 169
    aput-object v0, v4, v3

    .line 170
    .line 171
    const-string v5, "Interrupting training due to %s"

    .line 172
    .line 173
    invoke-virtual {p0, v5, v4}, Luey;->g(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 174
    .line 175
    .line 176
    invoke-static {v0, v2, v1}, Lswv;->b(Ljava/util/Set;Ljava/lang/String;Llug;)V

    .line 177
    .line 178
    .line 179
    goto :goto_3

    .line 180
    :cond_7
    move v3, v4

    .line 181
    :cond_8
    :goto_3
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 182
    .line 183
    .line 184
    move-result-object v7

    .line 185
    return-object v7

    .line 186
    :cond_9
    iget-object p0, p0, Llvb;->a:Ljava/lang/Object;

    .line 187
    .line 188
    move-object v0, p0

    .line 189
    check-cast v0, Lufr;

    .line 190
    .line 191
    iget-object v0, v0, Lufr;->a:Lufs;

    .line 192
    .line 193
    iget-object v0, v0, Lufs;->b:Ljava/lang/Object;

    .line 194
    .line 195
    monitor-enter v0

    .line 196
    :try_start_0
    check-cast p0, Lufr;

    .line 197
    .line 198
    iget-object p0, p0, Lufr;->b:Lmbf;

    .line 199
    .line 200
    iget-boolean v1, p0, Lmbf;->j:Z

    .line 201
    .line 202
    xor-int/2addr v1, v4

    .line 203
    const-string v2, "hasNext() called after close()"

    .line 204
    .line 205
    invoke-static {v1, v2}, Lwcs;->bu(ZLjava/lang/Object;)V

    .line 206
    .line 207
    .line 208
    iget-boolean v1, p0, Lmbf;->k:Z

    .line 209
    .line 210
    xor-int/2addr v1, v4

    .line 211
    const-string v2, "hasNext() called after exception was thrown"

    .line 212
    .line 213
    invoke-static {v1, v2}, Lwcs;->bu(ZLjava/lang/Object;)V

    .line 214
    .line 215
    .line 216
    const-string v1, "Must not be called on the main application thread"

    .line 217
    .line 218
    invoke-static {v1}, Llqe;->ap(Ljava/lang/String;)V

    .line 219
    .line 220
    .line 221
    iget v1, p0, Lmbf;->n:I

    .line 222
    .line 223
    if-eq v1, v4, :cond_a

    .line 224
    .line 225
    if-eq v1, v6, :cond_b

    .line 226
    .line 227
    goto :goto_5

    .line 228
    :cond_a
    invoke-virtual {p0}, Lmbf;->a()V

    .line 229
    .line 230
    .line 231
    iget v1, p0, Lmbf;->n:I

    .line 232
    .line 233
    if-ne v1, v6, :cond_10

    .line 234
    .line 235
    :cond_b
    iget-boolean v1, p0, Lmbf;->j:Z

    .line 236
    .line 237
    xor-int/2addr v1, v4

    .line 238
    const-string v2, "next() called after close()"

    .line 239
    .line 240
    invoke-static {v1, v2}, Lwcs;->bu(ZLjava/lang/Object;)V

    .line 241
    .line 242
    .line 243
    iget-boolean v1, p0, Lmbf;->k:Z

    .line 244
    .line 245
    xor-int/2addr v1, v4

    .line 246
    const-string v2, "next() called after exception was thrown"

    .line 247
    .line 248
    invoke-static {v1, v2}, Lwcs;->bu(ZLjava/lang/Object;)V

    .line 249
    .line 250
    .line 251
    const-string v1, "Must not be called on the main application thread"

    .line 252
    .line 253
    invoke-static {v1}, Llqe;->ap(Ljava/lang/String;)V

    .line 254
    .line 255
    .line 256
    iget v1, p0, Lmbf;->n:I

    .line 257
    .line 258
    if-eq v1, v4, :cond_d

    .line 259
    .line 260
    if-eq v1, v5, :cond_c

    .line 261
    .line 262
    if-ne v1, v4, :cond_e

    .line 263
    .line 264
    goto :goto_4

    .line 265
    :cond_c
    const-string p0, "next() called but end of iterator reached"

    .line 266
    .line 267
    new-instance v1, Ljava/util/NoSuchElementException;

    .line 268
    .line 269
    invoke-direct {v1, p0}, Ljava/util/NoSuchElementException;-><init>(Ljava/lang/String;)V

    .line 270
    .line 271
    .line 272
    throw v1

    .line 273
    :cond_d
    :goto_4
    invoke-virtual {p0}, Lmbf;->a()V

    .line 274
    .line 275
    .line 276
    :cond_e
    iget v1, p0, Lmbf;->n:I

    .line 277
    .line 278
    if-eq v1, v5, :cond_f

    .line 279
    .line 280
    iget-object v1, p0, Lmbf;->p:Lnyp;

    .line 281
    .line 282
    iget-object v2, v1, Lnyp;->a:Ljava/lang/Object;

    .line 283
    .line 284
    iget-object v1, v1, Lnyp;->b:Ljava/lang/Object;

    .line 285
    .line 286
    check-cast v1, [B

    .line 287
    .line 288
    invoke-static {v1}, Laawg;->s([B)Laawg;

    .line 289
    .line 290
    .line 291
    move-result-object v1

    .line 292
    iput-object v1, p0, Lmbf;->l:Laawg;

    .line 293
    .line 294
    iget-object v1, p0, Lmbf;->h:Lmba;

    .line 295
    .line 296
    iget-object v3, p0, Lmbf;->p:Lnyp;

    .line 297
    .line 298
    iget-object v3, v3, Lnyp;->b:Ljava/lang/Object;

    .line 299
    .line 300
    check-cast v3, [B

    .line 301
    .line 302
    invoke-virtual {v1, v3}, Lmba;->b([B)V

    .line 303
    .line 304
    .line 305
    iput-object v7, p0, Lmbf;->p:Lnyp;

    .line 306
    .line 307
    iput v4, p0, Lmbf;->n:I

    .line 308
    .line 309
    check-cast v2, Laawg;

    .line 310
    .line 311
    invoke-virtual {v2}, Laawg;->A()[B

    .line 312
    .line 313
    .line 314
    move-result-object p0

    .line 315
    new-instance v1, Lcom/google/android/libraries/micore/learning/training/util/StatusOr;

    .line 316
    .line 317
    invoke-direct {v1, p0, v7}, Lcom/google/android/libraries/micore/learning/training/util/StatusOr;-><init>(Ljava/lang/Object;Luex;)V
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Lcom/google/android/libraries/micore/learning/base/ErrorStatusException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 318
    .line 319
    .line 320
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 321
    goto :goto_6

    .line 322
    :cond_f
    :try_start_2
    const-string p0, "next() called but end of iterator reached"

    .line 323
    .line 324
    new-instance v1, Ljava/util/NoSuchElementException;

    .line 325
    .line 326
    invoke-direct {v1, p0}, Ljava/util/NoSuchElementException;-><init>(Ljava/lang/String;)V

    .line 327
    .line 328
    .line 329
    throw v1

    .line 330
    :cond_10
    :goto_5
    new-instance p0, Luex;

    .line 331
    .line 332
    const/16 v1, 0xb

    .line 333
    .line 334
    invoke-direct {p0, v1, v7}, Luex;-><init>(ILjava/lang/String;)V

    .line 335
    .line 336
    .line 337
    new-instance v1, Lcom/google/android/libraries/micore/learning/training/util/StatusOr;

    .line 338
    .line 339
    invoke-direct {v1, v7, p0}, Lcom/google/android/libraries/micore/learning/training/util/StatusOr;-><init>(Ljava/lang/Object;Luex;)V
    :try_end_2
    .catch Ljava/lang/InterruptedException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Lcom/google/android/libraries/micore/learning/base/ErrorStatusException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 340
    .line 341
    .line 342
    :try_start_3
    monitor-exit v0

    .line 343
    :goto_6
    move-object v7, v1

    .line 344
    return-object v7

    .line 345
    :catch_0
    move-exception p0

    .line 346
    invoke-virtual {p0}, Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;->getMessage()Ljava/lang/String;

    .line 347
    .line 348
    .line 349
    move-result-object p0

    .line 350
    new-instance v1, Luex;

    .line 351
    .line 352
    invoke-direct {v1, v6, p0}, Luex;-><init>(ILjava/lang/String;)V

    .line 353
    .line 354
    .line 355
    new-instance p0, Lcom/google/android/libraries/micore/learning/training/util/StatusOr;

    .line 356
    .line 357
    invoke-direct {p0, v7, v1}, Lcom/google/android/libraries/micore/learning/training/util/StatusOr;-><init>(Ljava/lang/Object;Luex;)V

    .line 358
    .line 359
    .line 360
    monitor-exit v0

    .line 361
    goto :goto_7

    .line 362
    :catch_1
    move-exception p0

    .line 363
    invoke-virtual {p0}, Ljava/lang/InterruptedException;->getMessage()Ljava/lang/String;

    .line 364
    .line 365
    .line 366
    move-result-object p0

    .line 367
    new-instance v1, Luex;

    .line 368
    .line 369
    invoke-direct {v1, v4, p0}, Luex;-><init>(ILjava/lang/String;)V

    .line 370
    .line 371
    .line 372
    new-instance p0, Lcom/google/android/libraries/micore/learning/training/util/StatusOr;

    .line 373
    .line 374
    invoke-direct {p0, v7, v1}, Lcom/google/android/libraries/micore/learning/training/util/StatusOr;-><init>(Ljava/lang/Object;Luex;)V

    .line 375
    .line 376
    .line 377
    monitor-exit v0

    .line 378
    :goto_7
    move-object v7, p0

    .line 379
    goto :goto_b

    .line 380
    :goto_8
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 381
    throw p0

    .line 382
    :catchall_0
    move-exception p0

    .line 383
    goto :goto_8

    .line 384
    :cond_11
    iget-object p0, p0, Llvb;->a:Ljava/lang/Object;

    .line 385
    .line 386
    new-instance v0, Ljava/util/ArrayList;

    .line 387
    .line 388
    check-cast p0, [Ljava/lang/Object;

    .line 389
    .line 390
    array-length v4, p0

    .line 391
    invoke-direct {v0, v4}, Ljava/util/ArrayList;-><init>(I)V

    .line 392
    .line 393
    .line 394
    move v5, v3

    .line 395
    :goto_9
    if-ge v5, v4, :cond_12

    .line 396
    .line 397
    aget-object v6, p0, v5

    .line 398
    .line 399
    check-cast v6, Llvc;

    .line 400
    .line 401
    invoke-virtual {v0, v6}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 402
    .line 403
    .line 404
    iget-object v7, v6, Llvc;->b:Lyum;

    .line 405
    .line 406
    new-instance v8, Llkx;

    .line 407
    .line 408
    invoke-direct {v8, v6, v2}, Llkx;-><init>(Ljava/lang/Object;I)V

    .line 409
    .line 410
    .line 411
    invoke-virtual {v7, v8}, Lyum;->e(Ljava/lang/Runnable;)V

    .line 412
    .line 413
    .line 414
    add-int/lit8 v5, v5, 0x1

    .line 415
    .line 416
    goto :goto_9

    .line 417
    :cond_12
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 418
    .line 419
    .line 420
    move-result p0

    .line 421
    move v2, v3

    .line 422
    :goto_a
    if-ge v2, p0, :cond_13

    .line 423
    .line 424
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 425
    .line 426
    .line 427
    move-result-object v4

    .line 428
    check-cast v4, Llvc;

    .line 429
    .line 430
    iget-object v5, v4, Llvc;->b:Lyum;

    .line 431
    .line 432
    new-instance v6, Llkx;

    .line 433
    .line 434
    invoke-direct {v6, v4, v1}, Llkx;-><init>(Ljava/lang/Object;I)V

    .line 435
    .line 436
    .line 437
    invoke-virtual {v5, v6}, Lyum;->e(Ljava/lang/Runnable;)V

    .line 438
    .line 439
    .line 440
    add-int/lit8 v2, v2, 0x1

    .line 441
    .line 442
    goto :goto_a

    .line 443
    :cond_13
    sget-object p0, Labeh;->a:Labeh;

    .line 444
    .line 445
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 446
    .line 447
    .line 448
    move-result-object p0

    .line 449
    invoke-virtual {p0}, Laawz;->O()V

    .line 450
    .line 451
    .line 452
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 453
    .line 454
    check-cast v0, Labeh;

    .line 455
    .line 456
    iput v3, v0, Labeh;->b:I

    .line 457
    .line 458
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 459
    .line 460
    .line 461
    move-result-object p0

    .line 462
    check-cast p0, Labeh;

    .line 463
    .line 464
    invoke-virtual {p0}, Laavp;->j()[B

    .line 465
    .line 466
    .line 467
    move-result-object v7

    .line 468
    goto :goto_b

    .line 469
    :cond_14
    iget-object p0, p0, Llvb;->a:Ljava/lang/Object;

    .line 470
    .line 471
    :try_start_4
    check-cast p0, Llvc;

    .line 472
    .line 473
    iget-object p0, p0, Llvc;->a:Llys;

    .line 474
    .line 475
    invoke-virtual {p0}, Lemk;->a()Landroid/os/Parcel;

    .line 476
    .line 477
    .line 478
    move-result-object v0

    .line 479
    invoke-virtual {p0, v1, v0}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 480
    .line 481
    .line 482
    move-result-object p0

    .line 483
    invoke-virtual {p0}, Landroid/os/Parcel;->createByteArray()[B

    .line 484
    .line 485
    .line 486
    move-result-object v7

    .line 487
    invoke-virtual {p0}, Landroid/os/Parcel;->recycle()V
    :try_end_4
    .catch Landroid/os/RemoteException; {:try_start_4 .. :try_end_4} :catch_2

    .line 488
    .line 489
    .line 490
    :goto_b
    return-object v7

    .line 491
    :catch_2
    move-exception p0

    .line 492
    new-instance v0, Llvd;

    .line 493
    .line 494
    invoke-direct {v0, p0}, Llvd;-><init>(Ljava/lang/Throwable;)V

    .line 495
    .line 496
    .line 497
    throw v0
.end method
