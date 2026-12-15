.class public final synthetic Luie;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field public final synthetic a:Luin;

.field public final synthetic b:Luld;

.field public final synthetic c:Ljava/lang/String;

.field public final synthetic d:I

.field public final synthetic e:I

.field public final synthetic f:I

.field public final synthetic g:I

.field public final synthetic h:I

.field public final synthetic i:Lukh;

.field public final synthetic j:Ljava/lang/String;


# direct methods
.method public synthetic constructor <init>(Luin;Luld;Ljava/lang/String;IIIIILukh;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luie;->a:Luin;

    .line 5
    .line 6
    iput-object p2, p0, Luie;->b:Luld;

    .line 7
    .line 8
    iput-object p3, p0, Luie;->c:Ljava/lang/String;

    .line 9
    .line 10
    iput p4, p0, Luie;->d:I

    .line 11
    .line 12
    iput p5, p0, Luie;->e:I

    .line 13
    .line 14
    iput p6, p0, Luie;->f:I

    .line 15
    .line 16
    iput p7, p0, Luie;->g:I

    .line 17
    .line 18
    iput p8, p0, Luie;->h:I

    .line 19
    .line 20
    iput-object p9, p0, Luie;->i:Lukh;

    .line 21
    .line 22
    iput-object p10, p0, Luie;->j:Ljava/lang/String;

    .line 23
    .line 24
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 22

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget-object v2, v1, Luie;->a:Luin;

    .line 4
    .line 5
    invoke-virtual {v2}, Luin;->i()V

    .line 6
    .line 7
    .line 8
    iget-object v5, v1, Luie;->b:Luld;

    .line 9
    .line 10
    move-object v0, v5

    .line 11
    check-cast v0, Lujd;

    .line 12
    .line 13
    iget-object v3, v2, Luin;->i:Lume;

    .line 14
    .line 15
    iget-object v11, v0, Lujd;->a:Ljava/lang/String;

    .line 16
    .line 17
    invoke-interface {v3, v11}, Lume;->a(Ljava/lang/String;)I

    .line 18
    .line 19
    .line 20
    move-result v12

    .line 21
    sget-object v3, Lujt;->a:Lxin;

    .line 22
    .line 23
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    check-cast v3, Lxij;

    .line 28
    .line 29
    const-string v4, "com/google/android/libraries/micore/superpacks/Superpacks"

    .line 30
    .line 31
    const-string v6, "registerManifest"

    .line 32
    .line 33
    const-string v13, "Superpacks.java"

    .line 34
    .line 35
    const/16 v7, 0x202

    .line 36
    .line 37
    invoke-interface {v3, v4, v6, v7, v13}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    check-cast v3, Lxij;

    .line 42
    .line 43
    iget v14, v1, Luie;->d:I

    .line 44
    .line 45
    iget v15, v1, Luie;->e:I

    .line 46
    .line 47
    iget v4, v1, Luie;->f:I

    .line 48
    .line 49
    iget v6, v1, Luie;->g:I

    .line 50
    .line 51
    invoke-static {v14, v15, v4, v6}, Lulc;->b(IIII)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v7

    .line 55
    iget v8, v0, Lujd;->b:I

    .line 56
    .line 57
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 58
    .line 59
    .line 60
    move-result-object v9

    .line 61
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 62
    .line 63
    .line 64
    move-result-object v10

    .line 65
    move/from16 v16, v6

    .line 66
    .line 67
    iget-object v6, v1, Luie;->c:Ljava/lang/String;

    .line 68
    .line 69
    move/from16 v17, v15

    .line 70
    .line 71
    iget v15, v1, Luie;->h:I

    .line 72
    .line 73
    move/from16 v18, v8

    .line 74
    .line 75
    invoke-static {v15}, Lulc;->j(I)Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object v8

    .line 79
    move/from16 v19, v4

    .line 80
    .line 81
    const-string v4, "Registering %s, url: %s, constraints: %s, flags: %s, requested: %d, current: %d"

    .line 82
    .line 83
    move/from16 v20, v15

    .line 84
    .line 85
    move/from16 v21, v16

    .line 86
    .line 87
    move/from16 v15, v18

    .line 88
    .line 89
    invoke-interface/range {v3 .. v10}, Lxij;->R(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 90
    .line 91
    .line 92
    if-ne v12, v15, :cond_1

    .line 93
    .line 94
    :try_start_0
    const-string v0, "registerManifest"

    .line 95
    .line 96
    invoke-virtual {v2, v11, v15, v0}, Luin;->a(Ljava/lang/String;ILjava/lang/String;)Luhz;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    if-eqz v0, :cond_0

    .line 101
    .line 102
    iget-object v3, v2, Luin;->e:Lupa;

    .line 103
    .line 104
    const-string v4, "-manifest"

    .line 105
    .line 106
    invoke-virtual {v11, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object v4

    .line 110
    sget-object v7, Ljava/util/Collections;->EMPTY_SET:Ljava/util/Set;

    .line 111
    .line 112
    invoke-virtual {v3, v4, v7}, Lupa;->a(Ljava/lang/String;Ljava/util/Set;)Lycb;

    .line 113
    .line 114
    .line 115
    move-result-object v3

    .line 116
    new-instance v4, Lubi;

    .line 117
    .line 118
    const/16 v7, 0xc

    .line 119
    .line 120
    invoke-direct {v4, v0, v7}, Lubi;-><init>(Ljava/lang/Object;I)V

    .line 121
    .line 122
    .line 123
    iget-object v0, v2, Luin;->g:Lyce;

    .line 124
    .line 125
    sget v7, Lyab;->c:I

    .line 126
    .line 127
    new-instance v7, Lxzz;

    .line 128
    .line 129
    invoke-direct {v7, v3, v4}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 130
    .line 131
    .line 132
    invoke-static {v0, v7}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 133
    .line 134
    .line 135
    move-result-object v0

    .line 136
    invoke-interface {v3, v7, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 137
    .line 138
    .line 139
    return-object v7

    .line 140
    :catch_0
    move-exception v0

    .line 141
    sget-object v3, Lujt;->a:Lxin;

    .line 142
    .line 143
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 144
    .line 145
    .line 146
    move-result-object v3

    .line 147
    check-cast v3, Lxij;

    .line 148
    .line 149
    invoke-interface {v3, v0}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    check-cast v0, Lxij;

    .line 154
    .line 155
    const-string v3, "com/google/android/libraries/micore/superpacks/Superpacks"

    .line 156
    .line 157
    const-string v4, "registerManifest"

    .line 158
    .line 159
    const/16 v7, 0x225

    .line 160
    .line 161
    invoke-interface {v0, v3, v4, v7, v13}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 162
    .line 163
    .line 164
    move-result-object v0

    .line 165
    check-cast v0, Lxij;

    .line 166
    .line 167
    const-string v3, "Manifest is corrupted, will delete and re-fetch"

    .line 168
    .line 169
    invoke-interface {v0, v3}, Lxij;->t(Ljava/lang/String;)V

    .line 170
    .line 171
    .line 172
    :cond_0
    sget-object v0, Lujt;->a:Lxin;

    .line 173
    .line 174
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 175
    .line 176
    .line 177
    move-result-object v0

    .line 178
    check-cast v0, Lxij;

    .line 179
    .line 180
    const-string v3, "com/google/android/libraries/micore/superpacks/Superpacks"

    .line 181
    .line 182
    const-string v4, "registerManifest"

    .line 183
    .line 184
    const/16 v7, 0x22b

    .line 185
    .line 186
    invoke-interface {v0, v3, v4, v7, v13}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    check-cast v0, Lxij;

    .line 191
    .line 192
    const-string v3, "Deleting and re-fetching the manifest"

    .line 193
    .line 194
    invoke-interface {v0, v3}, Lxij;->t(Ljava/lang/String;)V

    .line 195
    .line 196
    .line 197
    iget-object v0, v2, Luin;->f:Lunb;

    .line 198
    .line 199
    invoke-static {v11, v15}, Luju;->d(Ljava/lang/String;I)Ljava/lang/String;

    .line 200
    .line 201
    .line 202
    move-result-object v3

    .line 203
    sget v4, Lukd;->c:I

    .line 204
    .line 205
    new-instance v4, Luix;

    .line 206
    .line 207
    const-string v7, "manifests"

    .line 208
    .line 209
    invoke-direct {v4, v7, v3}, Luix;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 210
    .line 211
    .line 212
    sget-object v3, Lupn;->f:Lupn;

    .line 213
    .line 214
    const/4 v7, 0x1

    .line 215
    invoke-virtual {v0, v4, v3, v7}, Lunb;->r(Lukd;Lupn;Z)Z

    .line 216
    .line 217
    .line 218
    :cond_1
    iget-object v0, v1, Luie;->i:Lukh;

    .line 219
    .line 220
    invoke-static {}, Lulo;->p()Luln;

    .line 221
    .line 222
    .line 223
    move-result-object v3

    .line 224
    invoke-static {v11, v15}, Luju;->d(Ljava/lang/String;I)Ljava/lang/String;

    .line 225
    .line 226
    .line 227
    move-result-object v4

    .line 228
    invoke-virtual {v3, v4}, Luln;->l(Ljava/lang/String;)V

    .line 229
    .line 230
    .line 231
    iput-object v5, v3, Luln;->a:Luld;

    .line 232
    .line 233
    const-string v4, "manifests"

    .line 234
    .line 235
    invoke-virtual {v3, v4}, Luln;->m(Ljava/lang/String;)V

    .line 236
    .line 237
    .line 238
    check-cast v0, Luiz;

    .line 239
    .line 240
    iget-object v4, v0, Luiz;->h:Lwyx;

    .line 241
    .line 242
    invoke-virtual {v3, v4}, Luln;->g(Ljava/util/List;)V

    .line 243
    .line 244
    .line 245
    invoke-virtual {v3}, Luln;->c()Lwza;

    .line 246
    .line 247
    .line 248
    move-result-object v4

    .line 249
    iget-object v0, v0, Luiz;->i:Lukc;

    .line 250
    .line 251
    iget-object v0, v0, Lukc;->b:Lwze;

    .line 252
    .line 253
    invoke-virtual {v4, v0}, Lwza;->j(Ljava/util/Map;)V

    .line 254
    .line 255
    .line 256
    iget-object v0, v2, Luin;->e:Lupa;

    .line 257
    .line 258
    iget-object v4, v0, Lupa;->l:Ladxy;

    .line 259
    .line 260
    invoke-virtual {v4, v11}, Ladxy;->f(Ljava/lang/String;)Lujf;

    .line 261
    .line 262
    .line 263
    move-result-object v4

    .line 264
    invoke-virtual {v4}, Lujf;->b()I

    .line 265
    .line 266
    .line 267
    move-result v4

    .line 268
    invoke-virtual {v3, v4}, Luln;->i(I)V

    .line 269
    .line 270
    .line 271
    const/4 v4, 0x0

    .line 272
    invoke-virtual {v3, v4}, Luln;->o(Z)V

    .line 273
    .line 274
    .line 275
    if-eqz v6, :cond_2

    .line 276
    .line 277
    invoke-virtual {v3, v6}, Luln;->d(Ljava/lang/String;)V

    .line 278
    .line 279
    .line 280
    :cond_2
    iget-object v1, v1, Luie;->j:Ljava/lang/String;

    .line 281
    .line 282
    if-eqz v1, :cond_3

    .line 283
    .line 284
    iput-object v1, v3, Luln;->c:Ljava/lang/String;

    .line 285
    .line 286
    :cond_3
    invoke-virtual {v3}, Luln;->a()Lulo;

    .line 287
    .line 288
    .line 289
    move-result-object v1

    .line 290
    sget-object v3, Lujt;->a:Lxin;

    .line 291
    .line 292
    move-object v3, v1

    .line 293
    check-cast v3, Lulf;

    .line 294
    .line 295
    iget-object v4, v3, Lulf;->n:Ljava/lang/String;

    .line 296
    .line 297
    if-nez v4, :cond_6

    .line 298
    .line 299
    monitor-enter v1

    .line 300
    :try_start_1
    move-object v4, v1

    .line 301
    check-cast v4, Lulf;

    .line 302
    .line 303
    iget-object v4, v4, Lulf;->n:Ljava/lang/String;

    .line 304
    .line 305
    if-nez v4, :cond_5

    .line 306
    .line 307
    new-instance v4, Lwrj;

    .line 308
    .line 309
    const-string v6, ""

    .line 310
    .line 311
    invoke-direct {v4, v6}, Lwrj;-><init>(Ljava/lang/String;)V

    .line 312
    .line 313
    .line 314
    invoke-virtual {v1}, Lulo;->o()Lukd;

    .line 315
    .line 316
    .line 317
    move-result-object v6

    .line 318
    const-string v7, "name"

    .line 319
    .line 320
    invoke-virtual {v4, v7, v6}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 321
    .line 322
    .line 323
    move-object v6, v1

    .line 324
    check-cast v6, Lulf;

    .line 325
    .line 326
    iget-wide v6, v6, Lulf;->d:J

    .line 327
    .line 328
    const-string v8, "size"

    .line 329
    .line 330
    invoke-virtual {v4, v8, v6, v7}, Lwrj;->g(Ljava/lang/String;J)V

    .line 331
    .line 332
    .line 333
    move-object v6, v1

    .line 334
    check-cast v6, Lulf;

    .line 335
    .line 336
    iget-wide v6, v6, Lulf;->e:J

    .line 337
    .line 338
    const-string v8, "compressed"

    .line 339
    .line 340
    invoke-virtual {v4, v8, v6, v7}, Lwrj;->g(Ljava/lang/String;J)V

    .line 341
    .line 342
    .line 343
    move-object v6, v1

    .line 344
    check-cast v6, Lulf;

    .line 345
    .line 346
    iget v6, v6, Lulf;->f:I

    .line 347
    .line 348
    const-string v7, "gc priority"

    .line 349
    .line 350
    invoke-virtual {v4, v7, v6}, Lwrj;->f(Ljava/lang/String;I)V

    .line 351
    .line 352
    .line 353
    move-object v6, v1

    .line 354
    check-cast v6, Lulf;

    .line 355
    .line 356
    iget v6, v6, Lulf;->g:I

    .line 357
    .line 358
    const-string v7, "down. priority"

    .line 359
    .line 360
    invoke-virtual {v4, v7, v6}, Lwrj;->f(Ljava/lang/String;I)V

    .line 361
    .line 362
    .line 363
    move-object v6, v1

    .line 364
    check-cast v6, Lulf;

    .line 365
    .line 366
    iget-object v6, v6, Lulf;->h:Lwyx;

    .line 367
    .line 368
    invoke-virtual {v6}, Lwyx;->isEmpty()Z

    .line 369
    .line 370
    .line 371
    move-result v7

    .line 372
    if-nez v7, :cond_4

    .line 373
    .line 374
    const-string v7, "urls"

    .line 375
    .line 376
    invoke-virtual {v4, v7, v6}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 377
    .line 378
    .line 379
    :cond_4
    invoke-virtual {v4}, Lwrj;->toString()Ljava/lang/String;

    .line 380
    .line 381
    .line 382
    move-result-object v4

    .line 383
    move-object v6, v1

    .line 384
    check-cast v6, Lulf;

    .line 385
    .line 386
    iput-object v4, v6, Lulf;->n:Ljava/lang/String;

    .line 387
    .line 388
    move-object v4, v1

    .line 389
    check-cast v4, Lulf;

    .line 390
    .line 391
    iget-object v4, v4, Lulf;->n:Ljava/lang/String;

    .line 392
    .line 393
    if-nez v4, :cond_5

    .line 394
    .line 395
    new-instance v0, Ljava/lang/NullPointerException;

    .line 396
    .line 397
    const-string v2, "toDetailedString() cannot return null"

    .line 398
    .line 399
    invoke-direct {v0, v2}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 400
    .line 401
    .line 402
    throw v0

    .line 403
    :cond_5
    monitor-exit v1

    .line 404
    goto :goto_1

    .line 405
    :goto_0
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 406
    throw v0

    .line 407
    :catchall_0
    move-exception v0

    .line 408
    goto :goto_0

    .line 409
    :cond_6
    :goto_1
    iget-object v3, v3, Lulf;->n:Ljava/lang/String;

    .line 410
    .line 411
    invoke-static {}, Luls;->g()Lulr;

    .line 412
    .line 413
    .line 414
    move-result-object v3

    .line 415
    invoke-virtual {v3, v1}, Lulr;->f(Lulo;)V

    .line 416
    .line 417
    .line 418
    invoke-virtual {v3, v14}, Lulr;->d(I)V

    .line 419
    .line 420
    .line 421
    move/from16 v4, v17

    .line 422
    .line 423
    invoke-virtual {v3, v4}, Lulr;->c(I)V

    .line 424
    .line 425
    .line 426
    move/from16 v4, v19

    .line 427
    .line 428
    invoke-virtual {v3, v4}, Lulr;->e(I)V

    .line 429
    .line 430
    .line 431
    move/from16 v4, v21

    .line 432
    .line 433
    invoke-virtual {v3, v4}, Lulr;->b(I)V

    .line 434
    .line 435
    .line 436
    move/from16 v4, v20

    .line 437
    .line 438
    invoke-virtual {v3, v4}, Lulr;->g(I)V

    .line 439
    .line 440
    .line 441
    invoke-virtual {v3}, Lulr;->a()Luls;

    .line 442
    .line 443
    .line 444
    move-result-object v3

    .line 445
    invoke-static {v3}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    .line 446
    .line 447
    .line 448
    move-result-object v3

    .line 449
    const-string v4, "-manifest"

    .line 450
    .line 451
    invoke-virtual {v11, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 452
    .line 453
    .line 454
    move-result-object v4

    .line 455
    sget-object v6, Ljava/util/Collections;->EMPTY_SET:Ljava/util/Set;

    .line 456
    .line 457
    invoke-virtual {v0, v4, v3, v6}, Lupa;->c(Ljava/lang/String;Ljava/util/Collection;Ljava/util/Set;)Lycb;

    .line 458
    .line 459
    .line 460
    move-result-object v8

    .line 461
    new-instance v0, Luif;

    .line 462
    .line 463
    move-object v3, v2

    .line 464
    move-object v2, v1

    .line 465
    move-object v1, v3

    .line 466
    move-object v3, v4

    .line 467
    move-object v6, v5

    .line 468
    move-object v4, v11

    .line 469
    move v7, v12

    .line 470
    move v5, v15

    .line 471
    invoke-direct/range {v0 .. v7}, Luif;-><init>(Luin;Lulo;Ljava/lang/String;Ljava/lang/String;ILuld;I)V

    .line 472
    .line 473
    .line 474
    iget-object v1, v1, Luin;->g:Lyce;

    .line 475
    .line 476
    sget v2, Lyab;->c:I

    .line 477
    .line 478
    new-instance v7, Lxzz;

    .line 479
    .line 480
    invoke-direct {v7, v8, v0}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 481
    .line 482
    .line 483
    invoke-static {v1, v7}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 484
    .line 485
    .line 486
    move-result-object v0

    .line 487
    invoke-interface {v8, v7, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 488
    .line 489
    .line 490
    return-object v7
.end method
