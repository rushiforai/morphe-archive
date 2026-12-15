.class public final synthetic Lvit;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lvix;

.field public final synthetic b:I

.field public final synthetic c:Lwos;

.field public final synthetic d:Z

.field public final synthetic e:Z

.field public final synthetic f:Ljava/lang/String;

.field public final synthetic g:Labmc;

.field public final synthetic h:Labmd;

.field public final synthetic i:Z


# direct methods
.method public synthetic constructor <init>(Lvix;ILwos;ZZLjava/lang/String;Labmc;Labmd;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvit;->a:Lvix;

    .line 5
    .line 6
    iput p2, p0, Lvit;->b:I

    .line 7
    .line 8
    iput-object p3, p0, Lvit;->c:Lwos;

    .line 9
    .line 10
    iput-boolean p4, p0, Lvit;->d:Z

    .line 11
    .line 12
    iput-boolean p5, p0, Lvit;->e:Z

    .line 13
    .line 14
    iput-object p6, p0, Lvit;->f:Ljava/lang/String;

    .line 15
    .line 16
    iput-object p7, p0, Lvit;->g:Labmc;

    .line 17
    .line 18
    iput-object p8, p0, Lvit;->h:Labmd;

    .line 19
    .line 20
    iput-boolean p9, p0, Lvit;->i:Z

    .line 21
    .line 22
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v6, v0, Lvit;->h:Labmd;

    .line 4
    .line 5
    iget-object v1, v0, Lvit;->g:Labmc;

    .line 6
    .line 7
    iget-object v7, v0, Lvit;->a:Lvix;

    .line 8
    .line 9
    const-string v13, "S3Handler.java"

    .line 10
    .line 11
    :try_start_0
    monitor-enter v7
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_5

    .line 12
    :try_start_1
    iget-object v2, v7, Lvix;->q:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 13
    .line 14
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 15
    .line 16
    .line 17
    move-result v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 18
    iget v3, v0, Lvit;->b:I

    .line 19
    .line 20
    if-eq v3, v2, :cond_0

    .line 21
    .line 22
    :try_start_2
    sget-object v0, Lvix;->a:Lxhg;

    .line 23
    .line 24
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    check-cast v0, Lxhd;

    .line 29
    .line 30
    const-string v1, "com/google/android/libraries/signlanguage/S3Handler"

    .line 31
    .line 32
    const-string v2, "triggerSignLanguageRequest"

    .line 33
    .line 34
    const/16 v3, 0x12b

    .line 35
    .line 36
    invoke-interface {v0, v1, v2, v3, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    check-cast v0, Lxhd;

    .line 41
    .line 42
    const-string v1, "Ignoring trigger for aborted session"

    .line 43
    .line 44
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    monitor-exit v7

    .line 48
    return-void

    .line 49
    :cond_0
    iget-object v2, v7, Lvix;->g:Ljava/lang/String;

    .line 50
    .line 51
    iget-object v3, v7, Lvix;->h:Ljava/lang/String;

    .line 52
    .line 53
    iget-object v4, v7, Lvix;->i:Ljava/lang/String;

    .line 54
    .line 55
    iget-object v5, v7, Lvix;->j:Ljava/lang/String;

    .line 56
    .line 57
    iget-object v9, v7, Lvix;->k:Ljava/lang/String;

    .line 58
    .line 59
    iget-object v10, v7, Lvix;->f:Lviv;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 60
    .line 61
    const/4 v11, 0x1

    .line 62
    if-nez v10, :cond_9

    .line 63
    .line 64
    :try_start_3
    sget-object v10, Lvix;->a:Lxhg;

    .line 65
    .line 66
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 67
    .line 68
    .line 69
    move-result-object v10

    .line 70
    check-cast v10, Lxhd;

    .line 71
    .line 72
    const-string v12, "com/google/android/libraries/signlanguage/S3Handler"

    .line 73
    .line 74
    const-string v14, "triggerSignLanguageRequest"
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 75
    .line 76
    const/16 v16, 0x0

    .line 77
    .line 78
    const/16 v8, 0x135

    .line 79
    .line 80
    :try_start_4
    invoke-interface {v10, v12, v14, v8, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 81
    .line 82
    .line 83
    move-result-object v8

    .line 84
    check-cast v8, Lxhd;

    .line 85
    .line 86
    const-string v10, "Creating new s3StreamingRequestObserver"

    .line 87
    .line 88
    invoke-interface {v8, v10}, Lxhd;->t(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    new-instance v8, Lviw;

    .line 92
    .line 93
    invoke-direct {v8, v7}, Lviw;-><init>(Lvix;)V

    .line 94
    .line 95
    .line 96
    iput-object v8, v7, Lvix;->c:Lviw;

    .line 97
    .line 98
    new-instance v8, Lviv;

    .line 99
    .line 100
    iget-object v10, v7, Lvix;->d:Labjo;

    .line 101
    .line 102
    iget-object v12, v7, Lvix;->c:Lviw;

    .line 103
    .line 104
    invoke-virtual {v10, v12}, Labjo;->b(Lacsc;)Lacsc;

    .line 105
    .line 106
    .line 107
    move-result-object v10

    .line 108
    iget-object v12, v7, Lvix;->b:Lvin;

    .line 109
    .line 110
    invoke-direct {v8, v10, v12}, Lviv;-><init>(Lacsc;Lvin;)V

    .line 111
    .line 112
    .line 113
    iput-object v8, v7, Lvix;->f:Lviv;

    .line 114
    .line 115
    iget-object v8, v7, Lvix;->c:Lviw;

    .line 116
    .line 117
    iget-object v10, v7, Lvix;->f:Lviv;

    .line 118
    .line 119
    iput-object v10, v8, Lviw;->a:Lviv;

    .line 120
    .line 121
    sget-object v8, Labjf;->a:Labjf;

    .line 122
    .line 123
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 124
    .line 125
    .line 126
    move-result-object v8

    .line 127
    check-cast v8, Laaxb;

    .line 128
    .line 129
    const-string v10, "translate-sign"

    .line 130
    .line 131
    invoke-virtual {v8}, Laawz;->O()V

    .line 132
    .line 133
    .line 134
    iget-object v12, v8, Laaxb;->b:Laaxe;

    .line 135
    .line 136
    check-cast v12, Labjf;

    .line 137
    .line 138
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    iget v14, v12, Labjf;->b:I

    .line 142
    .line 143
    or-int/2addr v14, v11

    .line 144
    iput v14, v12, Labjf;->b:I

    .line 145
    .line 146
    iput-object v10, v12, Labjf;->c:Ljava/lang/String;

    .line 147
    .line 148
    if-eqz v2, :cond_1

    .line 149
    .line 150
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 151
    .line 152
    .line 153
    move-result v10

    .line 154
    if-nez v10, :cond_1

    .line 155
    .line 156
    sget-object v10, Labjh;->g:Laegx;

    .line 157
    .line 158
    sget-object v12, Labjh;->a:Labjh;

    .line 159
    .line 160
    invoke-virtual {v12}, Laaxe;->n()Laawz;

    .line 161
    .line 162
    .line 163
    move-result-object v12

    .line 164
    sget-object v14, Labja;->a:Labja;

    .line 165
    .line 166
    invoke-virtual {v14}, Laaxe;->n()Laawz;

    .line 167
    .line 168
    .line 169
    move-result-object v14

    .line 170
    check-cast v14, Laaxb;

    .line 171
    .line 172
    invoke-virtual {v14}, Laawz;->O()V

    .line 173
    .line 174
    .line 175
    iget-object v15, v14, Laaxb;->b:Laaxe;

    .line 176
    .line 177
    check-cast v15, Labja;

    .line 178
    .line 179
    move/from16 v17, v11

    .line 180
    .line 181
    const-string v11, "https://www.googleapis.com/auth/assistant-sdk-prototype"

    .line 182
    .line 183
    invoke-static {v11}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    move-object/from16 v18, v3

    .line 187
    .line 188
    iget v3, v15, Labja;->b:I

    .line 189
    .line 190
    or-int/lit8 v3, v3, 0x4

    .line 191
    .line 192
    iput v3, v15, Labja;->b:I

    .line 193
    .line 194
    iput-object v11, v15, Labja;->e:Ljava/lang/String;

    .line 195
    .line 196
    invoke-virtual {v14}, Laawz;->O()V

    .line 197
    .line 198
    .line 199
    iget-object v3, v14, Laaxb;->b:Laaxe;

    .line 200
    .line 201
    check-cast v3, Labja;

    .line 202
    .line 203
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 204
    .line 205
    .line 206
    iget v11, v3, Labja;->b:I

    .line 207
    .line 208
    or-int/lit8 v11, v11, 0x8

    .line 209
    .line 210
    iput v11, v3, Labja;->b:I

    .line 211
    .line 212
    iput-object v2, v3, Labja;->f:Ljava/lang/String;

    .line 213
    .line 214
    invoke-virtual {v14}, Laawz;->O()V

    .line 215
    .line 216
    .line 217
    iget-object v2, v14, Laaxb;->b:Laaxe;

    .line 218
    .line 219
    check-cast v2, Labja;

    .line 220
    .line 221
    iget v3, v2, Labja;->b:I

    .line 222
    .line 223
    or-int/lit8 v3, v3, 0x1

    .line 224
    .line 225
    iput v3, v2, Labja;->b:I

    .line 226
    .line 227
    move/from16 v3, v17

    .line 228
    .line 229
    iput v3, v2, Labja;->c:I

    .line 230
    .line 231
    invoke-virtual {v14}, Laawz;->O()V

    .line 232
    .line 233
    .line 234
    iget-object v2, v14, Laaxb;->b:Laaxe;

    .line 235
    .line 236
    check-cast v2, Labja;

    .line 237
    .line 238
    iget v3, v2, Labja;->b:I

    .line 239
    .line 240
    or-int/lit8 v3, v3, 0x2

    .line 241
    .line 242
    iput v3, v2, Labja;->b:I

    .line 243
    .line 244
    const/4 v3, 0x1

    .line 245
    iput-boolean v3, v2, Labja;->d:Z

    .line 246
    .line 247
    invoke-virtual {v14}, Laawz;->J()Laaxe;

    .line 248
    .line 249
    .line 250
    move-result-object v2

    .line 251
    check-cast v2, Labja;

    .line 252
    .line 253
    invoke-virtual {v12, v2}, Laawz;->cO(Labja;)V

    .line 254
    .line 255
    .line 256
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    .line 257
    .line 258
    .line 259
    move-result-object v2

    .line 260
    check-cast v2, Labjh;

    .line 261
    .line 262
    invoke-virtual {v8, v10, v2}, Laaxb;->h(Laegx;Ljava/lang/Object;)V

    .line 263
    .line 264
    .line 265
    goto :goto_0

    .line 266
    :cond_1
    move-object/from16 v18, v3

    .line 267
    .line 268
    :goto_0
    if-eqz v4, :cond_2

    .line 269
    .line 270
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    .line 271
    .line 272
    .line 273
    move-result v2

    .line 274
    if-nez v2, :cond_2

    .line 275
    .line 276
    const/4 v2, 0x1

    .line 277
    goto :goto_1

    .line 278
    :cond_2
    move/from16 v2, v16

    .line 279
    .line 280
    :goto_1
    if-eqz v18, :cond_3

    .line 281
    .line 282
    invoke-virtual/range {v18 .. v18}, Ljava/lang/String;->isEmpty()Z

    .line 283
    .line 284
    .line 285
    move-result v3

    .line 286
    if-nez v3, :cond_3

    .line 287
    .line 288
    const/4 v3, 0x1

    .line 289
    goto :goto_2

    .line 290
    :cond_3
    move/from16 v3, v16

    .line 291
    .line 292
    :goto_2
    if-nez v3, :cond_4

    .line 293
    .line 294
    if-eqz v2, :cond_8

    .line 295
    .line 296
    const/4 v2, 0x1

    .line 297
    :cond_4
    sget-object v10, Labjd;->l:Laegx;

    .line 298
    .line 299
    sget-object v11, Labjd;->a:Labjd;

    .line 300
    .line 301
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    .line 302
    .line 303
    .line 304
    move-result-object v11

    .line 305
    invoke-virtual {v11}, Laawz;->O()V

    .line 306
    .line 307
    .line 308
    iget-object v12, v11, Laawz;->b:Laaxe;

    .line 309
    .line 310
    check-cast v12, Labjd;

    .line 311
    .line 312
    const-string v14, "translate-sign"

    .line 313
    .line 314
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 315
    .line 316
    .line 317
    iget v15, v12, Labjd;->b:I

    .line 318
    .line 319
    or-int/lit16 v15, v15, 0x1000

    .line 320
    .line 321
    iput v15, v12, Labjd;->b:I

    .line 322
    .line 323
    iput-object v14, v12, Labjd;->i:Ljava/lang/String;

    .line 324
    .line 325
    if-eqz v3, :cond_5

    .line 326
    .line 327
    move-object/from16 v3, v18

    .line 328
    .line 329
    goto :goto_3

    .line 330
    :cond_5
    const-string v3, ""

    .line 331
    .line 332
    :goto_3
    invoke-virtual {v11}, Laawz;->O()V

    .line 333
    .line 334
    .line 335
    iget-object v12, v11, Laawz;->b:Laaxe;

    .line 336
    .line 337
    check-cast v12, Labjd;

    .line 338
    .line 339
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 340
    .line 341
    .line 342
    iget v14, v12, Labjd;->b:I

    .line 343
    .line 344
    or-int/lit8 v14, v14, 0x10

    .line 345
    .line 346
    iput v14, v12, Labjd;->b:I

    .line 347
    .line 348
    iput-object v3, v12, Labjd;->e:Ljava/lang/String;

    .line 349
    .line 350
    if-nez v2, :cond_6

    .line 351
    .line 352
    const-string v4, ""

    .line 353
    .line 354
    :cond_6
    invoke-virtual {v11}, Laawz;->O()V

    .line 355
    .line 356
    .line 357
    iget-object v2, v11, Laawz;->b:Laaxe;

    .line 358
    .line 359
    check-cast v2, Labjd;

    .line 360
    .line 361
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 362
    .line 363
    .line 364
    iget v3, v2, Labjd;->b:I

    .line 365
    .line 366
    or-int/lit16 v3, v3, 0x800

    .line 367
    .line 368
    iput v3, v2, Labjd;->b:I

    .line 369
    .line 370
    iput-object v4, v2, Labjd;->h:Ljava/lang/String;

    .line 371
    .line 372
    sget-object v2, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 373
    .line 374
    if-eqz v2, :cond_7

    .line 375
    .line 376
    sget-object v2, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 377
    .line 378
    goto :goto_4

    .line 379
    :cond_7
    const-string v2, ""

    .line 380
    .line 381
    :goto_4
    invoke-virtual {v11}, Laawz;->O()V

    .line 382
    .line 383
    .line 384
    iget-object v3, v11, Laawz;->b:Laaxe;

    .line 385
    .line 386
    check-cast v3, Labjd;

    .line 387
    .line 388
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 389
    .line 390
    .line 391
    iget v4, v3, Labjd;->b:I

    .line 392
    .line 393
    or-int/lit8 v4, v4, 0x40

    .line 394
    .line 395
    iput v4, v3, Labjd;->b:I

    .line 396
    .line 397
    iput-object v2, v3, Labjd;->g:Ljava/lang/String;

    .line 398
    .line 399
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    .line 400
    .line 401
    .line 402
    move-result-object v2

    .line 403
    check-cast v2, Labjd;

    .line 404
    .line 405
    invoke-virtual {v8, v10, v2}, Laaxb;->h(Laegx;Ljava/lang/Object;)V

    .line 406
    .line 407
    .line 408
    :cond_8
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 409
    .line 410
    .line 411
    move-result-object v2

    .line 412
    check-cast v2, Labjf;

    .line 413
    .line 414
    iget-object v3, v7, Lvix;->f:Lviv;

    .line 415
    .line 416
    invoke-virtual {v3, v2}, Lviv;->d(Labjf;)V

    .line 417
    .line 418
    .line 419
    goto :goto_5

    .line 420
    :catchall_0
    move-exception v0

    .line 421
    const/16 v16, 0x0

    .line 422
    .line 423
    goto/16 :goto_b

    .line 424
    .line 425
    :cond_9
    const/16 v16, 0x0

    .line 426
    .line 427
    :goto_5
    sget-object v8, Labjf;->a:Labjf;

    .line 428
    .line 429
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 430
    .line 431
    .line 432
    move-result-object v2

    .line 433
    move-object v10, v2

    .line 434
    check-cast v10, Laaxb;

    .line 435
    .line 436
    const-string v2, "translate-sign"

    .line 437
    .line 438
    invoke-virtual {v10}, Laawz;->O()V

    .line 439
    .line 440
    .line 441
    iget-object v3, v10, Laaxb;->b:Laaxe;

    .line 442
    .line 443
    check-cast v3, Labjf;

    .line 444
    .line 445
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 446
    .line 447
    .line 448
    iget v4, v3, Labjf;->b:I

    .line 449
    .line 450
    const/16 v17, 0x1

    .line 451
    .line 452
    or-int/lit8 v4, v4, 0x1

    .line 453
    .line 454
    iput v4, v3, Labjf;->b:I

    .line 455
    .line 456
    iput-object v2, v3, Labjf;->c:Ljava/lang/String;

    .line 457
    .line 458
    sget-object v11, Labmq;->a:Labmq;

    .line 459
    .line 460
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    .line 461
    .line 462
    .line 463
    move-result-object v12

    .line 464
    iget-boolean v2, v7, Lvix;->l:Z
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 465
    .line 466
    iget-object v3, v0, Lvit;->c:Lwos;

    .line 467
    .line 468
    if-nez v2, :cond_e

    .line 469
    .line 470
    :try_start_5
    sget-object v2, Lvix;->a:Lxhg;

    .line 471
    .line 472
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 473
    .line 474
    .line 475
    move-result-object v4

    .line 476
    check-cast v4, Lxhd;

    .line 477
    .line 478
    const-string v14, "com/google/android/libraries/signlanguage/S3Handler"

    .line 479
    .line 480
    const-string v15, "triggerSignLanguageRequest"

    .line 481
    .line 482
    move-object/from16 v18, v2

    .line 483
    .line 484
    const/16 v2, 0x165

    .line 485
    .line 486
    invoke-interface {v4, v14, v15, v2, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 487
    .line 488
    .line 489
    move-result-object v2

    .line 490
    check-cast v2, Lxhd;

    .line 491
    .line 492
    const-string v4, "Setting start session"

    .line 493
    .line 494
    invoke-interface {v2, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 495
    .line 496
    .line 497
    iget v2, v7, Lvix;->r:I

    .line 498
    .line 499
    const/16 v17, 0x1

    .line 500
    .line 501
    add-int/lit8 v2, v2, 0x1

    .line 502
    .line 503
    iput v2, v7, Lvix;->r:I

    .line 504
    .line 505
    sget-object v2, Labms;->a:Labms;

    .line 506
    .line 507
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 508
    .line 509
    .line 510
    move-result-object v2

    .line 511
    iget v4, v3, Lwos;->c:I

    .line 512
    .line 513
    invoke-static {v4}, La;->aI(I)I

    .line 514
    .line 515
    .line 516
    move-result v4

    .line 517
    if-nez v4, :cond_a

    .line 518
    .line 519
    const/4 v4, 0x1

    .line 520
    :cond_a
    invoke-virtual {v2}, Laawz;->O()V

    .line 521
    .line 522
    .line 523
    iget-object v14, v2, Laawz;->b:Laaxe;

    .line 524
    .line 525
    check-cast v14, Labms;

    .line 526
    .line 527
    invoke-static {v4}, La;->ar(I)I

    .line 528
    .line 529
    .line 530
    move-result v4

    .line 531
    iput v4, v14, Labms;->h:I

    .line 532
    .line 533
    iget v4, v14, Labms;->b:I

    .line 534
    .line 535
    or-int/lit8 v4, v4, 0x20

    .line 536
    .line 537
    iput v4, v14, Labms;->b:I

    .line 538
    .line 539
    iget v4, v3, Lwos;->e:F

    .line 540
    .line 541
    invoke-virtual {v2}, Laawz;->O()V

    .line 542
    .line 543
    .line 544
    iget-object v14, v2, Laawz;->b:Laaxe;

    .line 545
    .line 546
    check-cast v14, Labms;

    .line 547
    .line 548
    iget v15, v14, Labms;->b:I

    .line 549
    .line 550
    or-int/lit8 v15, v15, 0x8

    .line 551
    .line 552
    iput v15, v14, Labms;->b:I

    .line 553
    .line 554
    iput v4, v14, Labms;->f:F

    .line 555
    .line 556
    iget v4, v3, Lwos;->f:F

    .line 557
    .line 558
    invoke-virtual {v2}, Laawz;->O()V

    .line 559
    .line 560
    .line 561
    iget-object v14, v2, Laawz;->b:Laaxe;

    .line 562
    .line 563
    check-cast v14, Labms;

    .line 564
    .line 565
    iget v15, v14, Labms;->b:I

    .line 566
    .line 567
    or-int/lit8 v15, v15, 0x10

    .line 568
    .line 569
    iput v15, v14, Labms;->b:I

    .line 570
    .line 571
    iput v4, v14, Labms;->g:F
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 572
    .line 573
    iget-boolean v4, v0, Lvit;->d:Z

    .line 574
    .line 575
    const/16 v17, 0x1

    .line 576
    .line 577
    xor-int/lit8 v4, v4, 0x1

    .line 578
    .line 579
    :try_start_6
    invoke-virtual {v2}, Laawz;->O()V

    .line 580
    .line 581
    .line 582
    iget-object v14, v2, Laawz;->b:Laaxe;

    .line 583
    .line 584
    check-cast v14, Labms;

    .line 585
    .line 586
    iget v15, v14, Labms;->b:I

    .line 587
    .line 588
    or-int/lit8 v15, v15, 0x40

    .line 589
    .line 590
    iput v15, v14, Labms;->b:I

    .line 591
    .line 592
    iput-boolean v4, v14, Labms;->i:Z
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 593
    .line 594
    iget-boolean v4, v0, Lvit;->e:Z

    .line 595
    .line 596
    const/16 v17, 0x1

    .line 597
    .line 598
    xor-int/lit8 v4, v4, 0x1

    .line 599
    .line 600
    :try_start_7
    invoke-virtual {v2}, Laawz;->O()V

    .line 601
    .line 602
    .line 603
    iget-object v14, v2, Laawz;->b:Laaxe;

    .line 604
    .line 605
    check-cast v14, Labms;

    .line 606
    .line 607
    iget v15, v14, Labms;->b:I

    .line 608
    .line 609
    or-int/lit16 v15, v15, 0x80

    .line 610
    .line 611
    iput v15, v14, Labms;->b:I

    .line 612
    .line 613
    iput-boolean v4, v14, Labms;->j:Z
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 614
    .line 615
    iget-object v4, v0, Lvit;->f:Ljava/lang/String;

    .line 616
    .line 617
    if-eqz v4, :cond_b

    .line 618
    .line 619
    :try_start_8
    invoke-virtual/range {v18 .. v18}, Lxgw;->b()Lxhu;

    .line 620
    .line 621
    .line 622
    move-result-object v14

    .line 623
    check-cast v14, Lxhd;

    .line 624
    .line 625
    const-string v15, "com/google/android/libraries/signlanguage/S3Handler"

    .line 626
    .line 627
    move-object/from16 v18, v6

    .line 628
    .line 629
    const-string v6, "triggerSignLanguageRequest"

    .line 630
    .line 631
    move-object/from16 v19, v8

    .line 632
    .line 633
    const/16 v8, 0x170

    .line 634
    .line 635
    invoke-interface {v14, v15, v6, v8, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 636
    .line 637
    .line 638
    move-result-object v6

    .line 639
    check-cast v6, Lxhd;

    .line 640
    .line 641
    const-string v8, "Setting previous text in start session"

    .line 642
    .line 643
    invoke-interface {v6, v8}, Lxhd;->t(Ljava/lang/String;)V

    .line 644
    .line 645
    .line 646
    invoke-virtual {v2}, Laawz;->O()V

    .line 647
    .line 648
    .line 649
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 650
    .line 651
    check-cast v6, Labms;

    .line 652
    .line 653
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 654
    .line 655
    .line 656
    iget v8, v6, Labms;->b:I

    .line 657
    .line 658
    or-int/lit8 v8, v8, 0x4

    .line 659
    .line 660
    iput v8, v6, Labms;->b:I

    .line 661
    .line 662
    iput-object v4, v6, Labms;->e:Ljava/lang/String;

    .line 663
    .line 664
    goto :goto_6

    .line 665
    :cond_b
    move-object/from16 v18, v6

    .line 666
    .line 667
    move-object/from16 v19, v8

    .line 668
    .line 669
    :goto_6
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 670
    .line 671
    .line 672
    move-result v4

    .line 673
    if-nez v4, :cond_c

    .line 674
    .line 675
    invoke-virtual {v2}, Laawz;->O()V

    .line 676
    .line 677
    .line 678
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 679
    .line 680
    check-cast v4, Labms;

    .line 681
    .line 682
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 683
    .line 684
    .line 685
    iget v6, v4, Labms;->b:I

    .line 686
    .line 687
    const/16 v17, 0x1

    .line 688
    .line 689
    or-int/lit8 v6, v6, 0x1

    .line 690
    .line 691
    iput v6, v4, Labms;->b:I

    .line 692
    .line 693
    iput-object v5, v4, Labms;->c:Ljava/lang/String;

    .line 694
    .line 695
    :cond_c
    invoke-virtual {v9}, Ljava/lang/String;->isEmpty()Z

    .line 696
    .line 697
    .line 698
    move-result v4

    .line 699
    if-nez v4, :cond_d

    .line 700
    .line 701
    invoke-virtual {v2}, Laawz;->O()V

    .line 702
    .line 703
    .line 704
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 705
    .line 706
    check-cast v4, Labms;

    .line 707
    .line 708
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 709
    .line 710
    .line 711
    iget v5, v4, Labms;->b:I

    .line 712
    .line 713
    or-int/lit8 v5, v5, 0x2

    .line 714
    .line 715
    iput v5, v4, Labms;->b:I

    .line 716
    .line 717
    iput-object v9, v4, Labms;->d:Ljava/lang/String;

    .line 718
    .line 719
    :cond_d
    invoke-virtual {v12}, Laawz;->O()V

    .line 720
    .line 721
    .line 722
    iget-object v4, v12, Laawz;->b:Laaxe;

    .line 723
    .line 724
    check-cast v4, Labmq;

    .line 725
    .line 726
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 727
    .line 728
    .line 729
    move-result-object v2

    .line 730
    check-cast v2, Labms;

    .line 731
    .line 732
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 733
    .line 734
    .line 735
    iput-object v2, v4, Labmq;->c:Labms;

    .line 736
    .line 737
    iget v2, v4, Labmq;->b:I

    .line 738
    .line 739
    const/4 v5, 0x1

    .line 740
    or-int/2addr v2, v5

    .line 741
    iput v2, v4, Labmq;->b:I

    .line 742
    .line 743
    iput-boolean v5, v7, Lvix;->l:Z

    .line 744
    .line 745
    goto :goto_7

    .line 746
    :cond_e
    move-object/from16 v18, v6

    .line 747
    .line 748
    move-object/from16 v19, v8

    .line 749
    .line 750
    :goto_7
    invoke-virtual {v12}, Laawz;->O()V

    .line 751
    .line 752
    .line 753
    iget-object v2, v12, Laawz;->b:Laaxe;

    .line 754
    .line 755
    check-cast v2, Labmq;

    .line 756
    .line 757
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 758
    .line 759
    .line 760
    iput-object v1, v2, Labmq;->d:Labmc;

    .line 761
    .line 762
    iget v1, v2, Labmq;->b:I

    .line 763
    .line 764
    or-int/lit8 v1, v1, 0x2

    .line 765
    .line 766
    iput v1, v2, Labmq;->b:I

    .line 767
    .line 768
    sget-object v8, Lvix;->a:Lxhg;

    .line 769
    .line 770
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 771
    .line 772
    .line 773
    move-result-object v1

    .line 774
    check-cast v1, Lxhd;

    .line 775
    .line 776
    const-string v2, "com/google/android/libraries/signlanguage/S3Handler"

    .line 777
    .line 778
    const-string v4, "triggerSignLanguageRequest"

    .line 779
    .line 780
    const/16 v5, 0x180

    .line 781
    .line 782
    invoke-interface {v1, v2, v4, v5, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 783
    .line 784
    .line 785
    move-result-object v1

    .line 786
    check-cast v1, Lxhd;

    .line 787
    .line 788
    const-string v2, "Sending S3Request. start: %s, advance: %s, frameCount: %s, end: false, endReason: %s"

    .line 789
    .line 790
    iget-object v4, v12, Laawz;->b:Laaxe;

    .line 791
    .line 792
    check-cast v4, Labmq;

    .line 793
    .line 794
    iget v4, v4, Labmq;->b:I

    .line 795
    .line 796
    const/4 v5, 0x1

    .line 797
    and-int/2addr v4, v5

    .line 798
    if-eq v5, v4, :cond_f

    .line 799
    .line 800
    move/from16 v4, v16

    .line 801
    .line 802
    goto :goto_8

    .line 803
    :cond_f
    const/4 v4, 0x1

    .line 804
    :goto_8
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 805
    .line 806
    .line 807
    move-result-object v4

    .line 808
    iget-object v5, v12, Laawz;->b:Laaxe;

    .line 809
    .line 810
    check-cast v5, Labmq;

    .line 811
    .line 812
    iget v5, v5, Labmq;->b:I

    .line 813
    .line 814
    and-int/lit8 v5, v5, 0x2

    .line 815
    .line 816
    if-eqz v5, :cond_10

    .line 817
    .line 818
    const/4 v5, 0x1

    .line 819
    goto :goto_9

    .line 820
    :cond_10
    move/from16 v5, v16

    .line 821
    .line 822
    :goto_9
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 823
    .line 824
    .line 825
    move-result-object v5

    .line 826
    iget-object v3, v3, Lwos;->d:Laaxu;

    .line 827
    .line 828
    invoke-interface {v3}, Laaxu;->size()I

    .line 829
    .line 830
    .line 831
    move-result v3

    .line 832
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 833
    .line 834
    .line 835
    move-result-object v3

    .line 836
    move-object v6, v5

    .line 837
    move-object v5, v3

    .line 838
    move-object v3, v4

    .line 839
    move-object v4, v6

    .line 840
    move-object/from16 v6, v18

    .line 841
    .line 842
    invoke-interface/range {v1 .. v6}, Lxhd;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 843
    .line 844
    .line 845
    sget-object v1, Labmn;->a:Laegx;

    .line 846
    .line 847
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    .line 848
    .line 849
    .line 850
    move-result-object v2

    .line 851
    check-cast v2, Labmq;

    .line 852
    .line 853
    invoke-virtual {v10, v1, v2}, Laaxb;->h(Laegx;Ljava/lang/Object;)V

    .line 854
    .line 855
    .line 856
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 857
    .line 858
    .line 859
    move-result-object v2

    .line 860
    check-cast v2, Labjf;

    .line 861
    .line 862
    iget-object v3, v7, Lvix;->f:Lviv;

    .line 863
    .line 864
    invoke-virtual {v3, v2}, Lviv;->d(Labjf;)V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_1

    .line 865
    .line 866
    .line 867
    iget-boolean v0, v0, Lvit;->i:Z

    .line 868
    .line 869
    if-eqz v0, :cond_11

    .line 870
    .line 871
    :try_start_9
    iget-object v0, v7, Lvix;->s:Ljava/util/Map;

    .line 872
    .line 873
    invoke-static/range {v16 .. v16}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 874
    .line 875
    .line 876
    move-result-object v2

    .line 877
    invoke-static {v0, v6, v2}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 878
    .line 879
    .line 880
    move-result-object v2

    .line 881
    check-cast v2, Ljava/lang/Integer;

    .line 882
    .line 883
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 884
    .line 885
    .line 886
    move-result v2

    .line 887
    const/16 v17, 0x1

    .line 888
    .line 889
    add-int/lit8 v2, v2, 0x1

    .line 890
    .line 891
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 892
    .line 893
    .line 894
    move-result-object v2

    .line 895
    invoke-interface {v0, v6, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 896
    .line 897
    .line 898
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 899
    .line 900
    .line 901
    move-result-object v0

    .line 902
    check-cast v0, Lxhd;

    .line 903
    .line 904
    const-string v2, "com/google/android/libraries/signlanguage/S3Handler"

    .line 905
    .line 906
    const-string v3, "triggerSignLanguageRequest"

    .line 907
    .line 908
    const/16 v4, 0x192

    .line 909
    .line 910
    invoke-interface {v0, v2, v3, v4, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 911
    .line 912
    .line 913
    move-result-object v0

    .line 914
    check-cast v0, Lxhd;

    .line 915
    .line 916
    const-string v2, "Sending S3Request. start: false, advance: false, frameCount: 0, end: true, endReason: %s"

    .line 917
    .line 918
    invoke-interface {v0, v2, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 919
    .line 920
    .line 921
    invoke-virtual/range {v19 .. v19}, Laaxe;->n()Laawz;

    .line 922
    .line 923
    .line 924
    move-result-object v0

    .line 925
    check-cast v0, Laaxb;

    .line 926
    .line 927
    const-string v2, "translate-sign"

    .line 928
    .line 929
    invoke-virtual {v0}, Laawz;->O()V

    .line 930
    .line 931
    .line 932
    iget-object v3, v0, Laaxb;->b:Laaxe;

    .line 933
    .line 934
    check-cast v3, Labjf;

    .line 935
    .line 936
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 937
    .line 938
    .line 939
    iget v4, v3, Labjf;->b:I

    .line 940
    .line 941
    const/16 v17, 0x1

    .line 942
    .line 943
    or-int/lit8 v4, v4, 0x1

    .line 944
    .line 945
    iput v4, v3, Labjf;->b:I

    .line 946
    .line 947
    iput-object v2, v3, Labjf;->c:Ljava/lang/String;

    .line 948
    .line 949
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    .line 950
    .line 951
    .line 952
    move-result-object v2

    .line 953
    sget-object v3, Labme;->a:Labme;

    .line 954
    .line 955
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 956
    .line 957
    .line 958
    move-result-object v3

    .line 959
    invoke-virtual {v3}, Laawz;->O()V

    .line 960
    .line 961
    .line 962
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 963
    .line 964
    check-cast v4, Labme;

    .line 965
    .line 966
    invoke-virtual {v6}, Labmd;->a()I

    .line 967
    .line 968
    .line 969
    move-result v5

    .line 970
    iput v5, v4, Labme;->c:I

    .line 971
    .line 972
    iget v5, v4, Labme;->b:I

    .line 973
    .line 974
    const/16 v17, 0x1

    .line 975
    .line 976
    or-int/lit8 v5, v5, 0x1

    .line 977
    .line 978
    iput v5, v4, Labme;->b:I

    .line 979
    .line 980
    invoke-virtual {v2}, Laawz;->O()V

    .line 981
    .line 982
    .line 983
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 984
    .line 985
    check-cast v4, Labmq;

    .line 986
    .line 987
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 988
    .line 989
    .line 990
    move-result-object v3

    .line 991
    check-cast v3, Labme;

    .line 992
    .line 993
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 994
    .line 995
    .line 996
    iput-object v3, v4, Labmq;->e:Labme;

    .line 997
    .line 998
    iget v3, v4, Labmq;->b:I

    .line 999
    .line 1000
    or-int/lit8 v3, v3, 0x4

    .line 1001
    .line 1002
    iput v3, v4, Labmq;->b:I

    .line 1003
    .line 1004
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 1005
    .line 1006
    .line 1007
    move-result-object v2

    .line 1008
    check-cast v2, Labmq;

    .line 1009
    .line 1010
    invoke-virtual {v0, v1, v2}, Laaxb;->h(Laegx;Ljava/lang/Object;)V

    .line 1011
    .line 1012
    .line 1013
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 1014
    .line 1015
    .line 1016
    move-result-object v0

    .line 1017
    check-cast v0, Labjf;

    .line 1018
    .line 1019
    iget-object v1, v7, Lvix;->f:Lviv;

    .line 1020
    .line 1021
    invoke-virtual {v1, v0}, Lviv;->d(Labjf;)V

    .line 1022
    .line 1023
    .line 1024
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 1025
    .line 1026
    .line 1027
    move-result-object v0

    .line 1028
    check-cast v0, Lxhd;

    .line 1029
    .line 1030
    const-string v1, "com/google/android/libraries/signlanguage/S3Handler"

    .line 1031
    .line 1032
    const-string v2, "triggerSignLanguageRequest"

    .line 1033
    .line 1034
    const/16 v3, 0x1a3

    .line 1035
    .line 1036
    invoke-interface {v0, v1, v2, v3, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1037
    .line 1038
    .line 1039
    move-result-object v0

    .line 1040
    check-cast v0, Lxhd;

    .line 1041
    .line 1042
    const-string v1, "Sending end of data."

    .line 1043
    .line 1044
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1045
    .line 1046
    .line 1047
    iget-object v0, v7, Lvix;->f:Lviv;

    .line 1048
    .line 1049
    invoke-virtual/range {v19 .. v19}, Laaxe;->n()Laawz;

    .line 1050
    .line 1051
    .line 1052
    move-result-object v1

    .line 1053
    check-cast v1, Laaxb;

    .line 1054
    .line 1055
    const-string v2, "translate-sign"

    .line 1056
    .line 1057
    invoke-virtual {v1}, Laawz;->O()V

    .line 1058
    .line 1059
    .line 1060
    iget-object v3, v1, Laaxb;->b:Laaxe;

    .line 1061
    .line 1062
    check-cast v3, Labjf;

    .line 1063
    .line 1064
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1065
    .line 1066
    .line 1067
    iget v4, v3, Labjf;->b:I

    .line 1068
    .line 1069
    const/16 v17, 0x1

    .line 1070
    .line 1071
    or-int/lit8 v4, v4, 0x1

    .line 1072
    .line 1073
    iput v4, v3, Labjf;->b:I

    .line 1074
    .line 1075
    iput-object v2, v3, Labjf;->c:Ljava/lang/String;

    .line 1076
    .line 1077
    invoke-virtual {v1}, Laawz;->O()V

    .line 1078
    .line 1079
    .line 1080
    iget-object v2, v1, Laaxb;->b:Laaxe;

    .line 1081
    .line 1082
    check-cast v2, Labjf;

    .line 1083
    .line 1084
    iget v3, v2, Labjf;->b:I

    .line 1085
    .line 1086
    or-int/lit8 v3, v3, 0x8

    .line 1087
    .line 1088
    iput v3, v2, Labjf;->b:I

    .line 1089
    .line 1090
    const/4 v3, 0x1

    .line 1091
    iput-boolean v3, v2, Labjf;->e:Z

    .line 1092
    .line 1093
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 1094
    .line 1095
    .line 1096
    move-result-object v1

    .line 1097
    check-cast v1, Labjf;

    .line 1098
    .line 1099
    invoke-virtual {v0, v1}, Lviv;->d(Labjf;)V

    .line 1100
    .line 1101
    .line 1102
    const/4 v1, 0x0

    .line 1103
    iput-object v1, v7, Lvix;->f:Lviv;
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_1

    .line 1104
    .line 1105
    move/from16 v1, v16

    .line 1106
    .line 1107
    :try_start_a
    iput-boolean v1, v7, Lvix;->l:Z

    .line 1108
    .line 1109
    goto :goto_a

    .line 1110
    :cond_11
    move/from16 v1, v16

    .line 1111
    .line 1112
    :goto_a
    monitor-exit v7

    .line 1113
    goto :goto_e

    .line 1114
    :catchall_1
    move-exception v0

    .line 1115
    :goto_b
    move/from16 v1, v16

    .line 1116
    .line 1117
    goto :goto_c

    .line 1118
    :catchall_2
    move-exception v0

    .line 1119
    const/4 v1, 0x0

    .line 1120
    :goto_c
    monitor-exit v7
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_4

    .line 1121
    :try_start_b
    throw v0
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_3

    .line 1122
    :catchall_3
    move-exception v0

    .line 1123
    goto :goto_d

    .line 1124
    :catchall_4
    move-exception v0

    .line 1125
    goto :goto_c

    .line 1126
    :catchall_5
    move-exception v0

    .line 1127
    const/4 v1, 0x0

    .line 1128
    :goto_d
    move-object v14, v0

    .line 1129
    sget-object v0, Lvix;->a:Lxhg;

    .line 1130
    .line 1131
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 1132
    .line 1133
    .line 1134
    move-result-object v8

    .line 1135
    const-string v9, "Failed to initialize or write to S3 stream"

    .line 1136
    .line 1137
    const-string v10, "com/google/android/libraries/signlanguage/S3Handler"

    .line 1138
    .line 1139
    const-string v11, "triggerSignLanguageRequest"

    .line 1140
    .line 1141
    const/16 v12, 0x1ab

    .line 1142
    .line 1143
    invoke-static/range {v8 .. v14}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 1144
    .line 1145
    .line 1146
    monitor-enter v7

    .line 1147
    :try_start_c
    iget-object v0, v7, Lvix;->p:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 1148
    .line 1149
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 1150
    .line 1151
    .line 1152
    const/4 v2, 0x0

    .line 1153
    iput-object v2, v7, Lvix;->f:Lviv;

    .line 1154
    .line 1155
    iput-boolean v1, v7, Lvix;->l:Z

    .line 1156
    .line 1157
    monitor-exit v7
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_6

    .line 1158
    invoke-virtual {v7, v14}, Lvix;->d(Ljava/lang/Throwable;)V

    .line 1159
    .line 1160
    .line 1161
    :goto_e
    return-void

    .line 1162
    :goto_f
    :try_start_d
    monitor-exit v7
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_6

    .line 1163
    throw v0

    .line 1164
    :catchall_6
    move-exception v0

    .line 1165
    goto :goto_f
.end method
