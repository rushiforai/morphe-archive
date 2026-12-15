.class public final Lrtb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrtc;


# virtual methods
.method public final a(Lrwu;Ljava/util/Set;)Lrwu;
    .locals 10

    .line 1
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Laawz;->O()V

    .line 6
    .line 7
    .line 8
    iget-object p2, p0, Laawz;->b:Laaxe;

    .line 9
    .line 10
    check-cast p2, Lrwu;

    .line 11
    .line 12
    sget-object v0, Laayr;->a:Laayr;

    .line 13
    .line 14
    iput-object v0, p2, Lrwu;->b:Laaxu;

    .line 15
    .line 16
    iget-object p1, p1, Lrwu;->b:Laaxu;

    .line 17
    .line 18
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 23
    .line 24
    .line 25
    move-result p2

    .line 26
    if-eqz p2, :cond_d

    .line 27
    .line 28
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p2

    .line 32
    check-cast p2, Lrwt;

    .line 33
    .line 34
    iget v0, p2, Lrwt;->e:I

    .line 35
    .line 36
    invoke-static {v0}, Lrws;->b(I)Lrws;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    if-nez v0, :cond_0

    .line 41
    .line 42
    sget-object v0, Lrws;->a:Lrws;

    .line 43
    .line 44
    :cond_0
    sget-object v1, Lrws;->f:Lrws;

    .line 45
    .line 46
    if-eq v0, v1, :cond_1

    .line 47
    .line 48
    invoke-virtual {p0, p2}, Laawz;->aG(Lrwt;)V

    .line 49
    .line 50
    .line 51
    goto/16 :goto_4

    .line 52
    .line 53
    :cond_1
    iget v0, p2, Lrwt;->c:I

    .line 54
    .line 55
    and-int/lit8 v0, v0, 0x2

    .line 56
    .line 57
    if-eqz v0, :cond_c

    .line 58
    .line 59
    iget-object v0, p2, Lrwt;->f:Lrwr;

    .line 60
    .line 61
    if-nez v0, :cond_2

    .line 62
    .line 63
    sget-object v0, Lrwr;->c:Lrwr;

    .line 64
    .line 65
    :cond_2
    iget-object v0, v0, Lrwr;->f:Ljava/lang/String;

    .line 66
    .line 67
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 68
    .line 69
    .line 70
    move-result v0

    .line 71
    if-nez v0, :cond_c

    .line 72
    .line 73
    iget-object v0, p2, Lrwt;->d:Laaxu;

    .line 74
    .line 75
    sget-object v1, Lrwt;->b:Lrwt;

    .line 76
    .line 77
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 78
    .line 79
    .line 80
    move-result-object v2

    .line 81
    sget-object v3, Lrws;->l:Lrws;

    .line 82
    .line 83
    invoke-virtual {v2}, Laawz;->O()V

    .line 84
    .line 85
    .line 86
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 87
    .line 88
    check-cast v4, Lrwt;

    .line 89
    .line 90
    iget v3, v3, Lrws;->aw:I

    .line 91
    .line 92
    iput v3, v4, Lrwt;->e:I

    .line 93
    .line 94
    iget v3, v4, Lrwt;->c:I

    .line 95
    .line 96
    const/4 v5, 0x1

    .line 97
    or-int/2addr v3, v5

    .line 98
    iput v3, v4, Lrwt;->c:I

    .line 99
    .line 100
    sget-object v3, Lrwr;->c:Lrwr;

    .line 101
    .line 102
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 103
    .line 104
    .line 105
    move-result-object v4

    .line 106
    iget-object v6, p2, Lrwt;->f:Lrwr;

    .line 107
    .line 108
    if-nez v6, :cond_3

    .line 109
    .line 110
    move-object v6, v3

    .line 111
    :cond_3
    iget-object v6, v6, Lrwr;->f:Ljava/lang/String;

    .line 112
    .line 113
    invoke-virtual {v4}, Laawz;->O()V

    .line 114
    .line 115
    .line 116
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 117
    .line 118
    check-cast v7, Lrwr;

    .line 119
    .line 120
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    iget v8, v7, Lrwr;->d:I

    .line 124
    .line 125
    or-int/lit8 v8, v8, 0x2

    .line 126
    .line 127
    iput v8, v7, Lrwr;->d:I

    .line 128
    .line 129
    iput-object v6, v7, Lrwr;->f:Ljava/lang/String;

    .line 130
    .line 131
    invoke-virtual {v2}, Laawz;->O()V

    .line 132
    .line 133
    .line 134
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 135
    .line 136
    check-cast v6, Lrwt;

    .line 137
    .line 138
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 139
    .line 140
    .line 141
    move-result-object v4

    .line 142
    check-cast v4, Lrwr;

    .line 143
    .line 144
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    iput-object v4, v6, Lrwt;->f:Lrwr;

    .line 148
    .line 149
    iget v4, v6, Lrwt;->c:I

    .line 150
    .line 151
    or-int/lit8 v4, v4, 0x2

    .line 152
    .line 153
    iput v4, v6, Lrwt;->c:I

    .line 154
    .line 155
    invoke-virtual {v2, v0}, Laawz;->aE(Ljava/lang/Iterable;)V

    .line 156
    .line 157
    .line 158
    invoke-virtual {p0, v2}, Laawz;->bU(Laawz;)V

    .line 159
    .line 160
    .line 161
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 162
    .line 163
    .line 164
    move-result-object v2

    .line 165
    sget-object v4, Lrws;->o:Lrws;

    .line 166
    .line 167
    invoke-virtual {v2}, Laawz;->O()V

    .line 168
    .line 169
    .line 170
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 171
    .line 172
    check-cast v6, Lrwt;

    .line 173
    .line 174
    iget v4, v4, Lrws;->aw:I

    .line 175
    .line 176
    iput v4, v6, Lrwt;->e:I

    .line 177
    .line 178
    iget v4, v6, Lrwt;->c:I

    .line 179
    .line 180
    or-int/2addr v4, v5

    .line 181
    iput v4, v6, Lrwt;->c:I

    .line 182
    .line 183
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 184
    .line 185
    .line 186
    move-result-object v4

    .line 187
    iget-object v6, p2, Lrwt;->f:Lrwr;

    .line 188
    .line 189
    if-nez v6, :cond_4

    .line 190
    .line 191
    move-object v6, v3

    .line 192
    :cond_4
    new-instance v7, Laaxn;

    .line 193
    .line 194
    iget-object v6, v6, Lrwr;->h:Laaxl;

    .line 195
    .line 196
    sget-object v8, Lrwr;->a:Laaxm;

    .line 197
    .line 198
    invoke-direct {v7, v6, v8}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 199
    .line 200
    .line 201
    invoke-virtual {v4}, Laawz;->O()V

    .line 202
    .line 203
    .line 204
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 205
    .line 206
    check-cast v6, Lrwr;

    .line 207
    .line 208
    iget-object v8, v6, Lrwr;->h:Laaxl;

    .line 209
    .line 210
    invoke-interface {v8}, Laaxl;->c()Z

    .line 211
    .line 212
    .line 213
    move-result v9

    .line 214
    if-nez v9, :cond_5

    .line 215
    .line 216
    invoke-static {v8}, Laaxe;->C(Laaxl;)Laaxl;

    .line 217
    .line 218
    .line 219
    move-result-object v8

    .line 220
    iput-object v8, v6, Lrwr;->h:Laaxl;

    .line 221
    .line 222
    :cond_5
    invoke-interface {v7}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 223
    .line 224
    .line 225
    move-result-object v7

    .line 226
    :goto_1
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 227
    .line 228
    .line 229
    move-result v8

    .line 230
    if-eqz v8, :cond_6

    .line 231
    .line 232
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    move-result-object v8

    .line 236
    check-cast v8, Lrwp;

    .line 237
    .line 238
    iget-object v9, v6, Lrwr;->h:Laaxl;

    .line 239
    .line 240
    iget v8, v8, Lrwp;->e:I

    .line 241
    .line 242
    invoke-interface {v9, v8}, Laaxl;->g(I)V

    .line 243
    .line 244
    .line 245
    goto :goto_1

    .line 246
    :cond_6
    invoke-virtual {v2}, Laawz;->O()V

    .line 247
    .line 248
    .line 249
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 250
    .line 251
    check-cast v6, Lrwt;

    .line 252
    .line 253
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 254
    .line 255
    .line 256
    move-result-object v4

    .line 257
    check-cast v4, Lrwr;

    .line 258
    .line 259
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 260
    .line 261
    .line 262
    iput-object v4, v6, Lrwt;->f:Lrwr;

    .line 263
    .line 264
    iget v4, v6, Lrwt;->c:I

    .line 265
    .line 266
    or-int/lit8 v4, v4, 0x2

    .line 267
    .line 268
    iput v4, v6, Lrwt;->c:I

    .line 269
    .line 270
    invoke-virtual {v2, v0}, Laawz;->aE(Ljava/lang/Iterable;)V

    .line 271
    .line 272
    .line 273
    invoke-virtual {p0, v2}, Laawz;->bU(Laawz;)V

    .line 274
    .line 275
    .line 276
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 277
    .line 278
    .line 279
    move-result-object v2

    .line 280
    sget-object v4, Lrws;->p:Lrws;

    .line 281
    .line 282
    invoke-virtual {v2}, Laawz;->O()V

    .line 283
    .line 284
    .line 285
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 286
    .line 287
    check-cast v6, Lrwt;

    .line 288
    .line 289
    iget v4, v4, Lrws;->aw:I

    .line 290
    .line 291
    iput v4, v6, Lrwt;->e:I

    .line 292
    .line 293
    iget v4, v6, Lrwt;->c:I

    .line 294
    .line 295
    or-int/2addr v4, v5

    .line 296
    iput v4, v6, Lrwt;->c:I

    .line 297
    .line 298
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 299
    .line 300
    .line 301
    move-result-object v4

    .line 302
    iget-object v6, p2, Lrwt;->f:Lrwr;

    .line 303
    .line 304
    if-nez v6, :cond_7

    .line 305
    .line 306
    move-object v6, v3

    .line 307
    :cond_7
    new-instance v7, Laaxn;

    .line 308
    .line 309
    iget-object v6, v6, Lrwr;->i:Laaxl;

    .line 310
    .line 311
    sget-object v8, Lrwr;->b:Laaxm;

    .line 312
    .line 313
    invoke-direct {v7, v6, v8}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 314
    .line 315
    .line 316
    invoke-virtual {v4}, Laawz;->O()V

    .line 317
    .line 318
    .line 319
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 320
    .line 321
    check-cast v6, Lrwr;

    .line 322
    .line 323
    iget-object v8, v6, Lrwr;->i:Laaxl;

    .line 324
    .line 325
    invoke-interface {v8}, Laaxl;->c()Z

    .line 326
    .line 327
    .line 328
    move-result v9

    .line 329
    if-nez v9, :cond_8

    .line 330
    .line 331
    invoke-static {v8}, Laaxe;->C(Laaxl;)Laaxl;

    .line 332
    .line 333
    .line 334
    move-result-object v8

    .line 335
    iput-object v8, v6, Lrwr;->i:Laaxl;

    .line 336
    .line 337
    :cond_8
    invoke-interface {v7}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 338
    .line 339
    .line 340
    move-result-object v7

    .line 341
    :goto_2
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 342
    .line 343
    .line 344
    move-result v8

    .line 345
    if-eqz v8, :cond_9

    .line 346
    .line 347
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 348
    .line 349
    .line 350
    move-result-object v8

    .line 351
    check-cast v8, Lrwq;

    .line 352
    .line 353
    iget-object v9, v6, Lrwr;->i:Laaxl;

    .line 354
    .line 355
    iget v8, v8, Lrwq;->c:I

    .line 356
    .line 357
    invoke-interface {v9, v8}, Laaxl;->g(I)V

    .line 358
    .line 359
    .line 360
    goto :goto_2

    .line 361
    :cond_9
    invoke-virtual {v2}, Laawz;->O()V

    .line 362
    .line 363
    .line 364
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 365
    .line 366
    check-cast v6, Lrwt;

    .line 367
    .line 368
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 369
    .line 370
    .line 371
    move-result-object v4

    .line 372
    check-cast v4, Lrwr;

    .line 373
    .line 374
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 375
    .line 376
    .line 377
    iput-object v4, v6, Lrwt;->f:Lrwr;

    .line 378
    .line 379
    iget v4, v6, Lrwt;->c:I

    .line 380
    .line 381
    or-int/lit8 v4, v4, 0x2

    .line 382
    .line 383
    iput v4, v6, Lrwt;->c:I

    .line 384
    .line 385
    invoke-virtual {v2, v0}, Laawz;->aE(Ljava/lang/Iterable;)V

    .line 386
    .line 387
    .line 388
    invoke-virtual {p0, v2}, Laawz;->bU(Laawz;)V

    .line 389
    .line 390
    .line 391
    iget-object v2, p2, Lrwt;->g:Ljava/lang/String;

    .line 392
    .line 393
    const-string v4, "background_image_size"

    .line 394
    .line 395
    invoke-virtual {v2, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 396
    .line 397
    .line 398
    move-result v2

    .line 399
    if-eq v5, v2, :cond_a

    .line 400
    .line 401
    const-string v2, ""

    .line 402
    .line 403
    goto :goto_3

    .line 404
    :cond_a
    const-string v2, "mirror"

    .line 405
    .line 406
    :goto_3
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 407
    .line 408
    .line 409
    move-result-object v6

    .line 410
    sget-object v7, Lrws;->q:Lrws;

    .line 411
    .line 412
    invoke-virtual {v6}, Laawz;->O()V

    .line 413
    .line 414
    .line 415
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 416
    .line 417
    check-cast v8, Lrwt;

    .line 418
    .line 419
    iget v7, v7, Lrws;->aw:I

    .line 420
    .line 421
    iput v7, v8, Lrwt;->e:I

    .line 422
    .line 423
    iget v7, v8, Lrwt;->c:I

    .line 424
    .line 425
    or-int/2addr v7, v5

    .line 426
    iput v7, v8, Lrwt;->c:I

    .line 427
    .line 428
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 429
    .line 430
    .line 431
    move-result-object v7

    .line 432
    invoke-virtual {v7}, Laawz;->O()V

    .line 433
    .line 434
    .line 435
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 436
    .line 437
    check-cast v8, Lrwr;

    .line 438
    .line 439
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 440
    .line 441
    .line 442
    iget v9, v8, Lrwr;->d:I

    .line 443
    .line 444
    or-int/lit8 v9, v9, 0x2

    .line 445
    .line 446
    iput v9, v8, Lrwr;->d:I

    .line 447
    .line 448
    iput-object v2, v8, Lrwr;->f:Ljava/lang/String;

    .line 449
    .line 450
    invoke-virtual {v6}, Laawz;->O()V

    .line 451
    .line 452
    .line 453
    iget-object v2, v6, Laawz;->b:Laaxe;

    .line 454
    .line 455
    check-cast v2, Lrwt;

    .line 456
    .line 457
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 458
    .line 459
    .line 460
    move-result-object v7

    .line 461
    check-cast v7, Lrwr;

    .line 462
    .line 463
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 464
    .line 465
    .line 466
    iput-object v7, v2, Lrwt;->f:Lrwr;

    .line 467
    .line 468
    iget v7, v2, Lrwt;->c:I

    .line 469
    .line 470
    or-int/lit8 v7, v7, 0x2

    .line 471
    .line 472
    iput v7, v2, Lrwt;->c:I

    .line 473
    .line 474
    invoke-virtual {v6, v0}, Laawz;->aE(Ljava/lang/Iterable;)V

    .line 475
    .line 476
    .line 477
    invoke-virtual {p0, v6}, Laawz;->bU(Laawz;)V

    .line 478
    .line 479
    .line 480
    iget-object p2, p2, Lrwt;->g:Ljava/lang/String;

    .line 481
    .line 482
    invoke-virtual {p2, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 483
    .line 484
    .line 485
    move-result p2

    .line 486
    if-eqz p2, :cond_b

    .line 487
    .line 488
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 489
    .line 490
    .line 491
    move-result-object p2

    .line 492
    sget-object v2, Lrws;->m:Lrws;

    .line 493
    .line 494
    invoke-virtual {p2}, Laawz;->O()V

    .line 495
    .line 496
    .line 497
    iget-object v3, p2, Laawz;->b:Laaxe;

    .line 498
    .line 499
    check-cast v3, Lrwt;

    .line 500
    .line 501
    iget v2, v2, Lrws;->aw:I

    .line 502
    .line 503
    iput v2, v3, Lrwt;->e:I

    .line 504
    .line 505
    iget v2, v3, Lrwt;->c:I

    .line 506
    .line 507
    or-int/2addr v2, v5

    .line 508
    iput v2, v3, Lrwt;->c:I

    .line 509
    .line 510
    invoke-virtual {p2}, Laawz;->O()V

    .line 511
    .line 512
    .line 513
    iget-object v2, p2, Laawz;->b:Laaxe;

    .line 514
    .line 515
    check-cast v2, Lrwt;

    .line 516
    .line 517
    const-string v3, "background_image_width"

    .line 518
    .line 519
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 520
    .line 521
    .line 522
    iget v4, v2, Lrwt;->c:I

    .line 523
    .line 524
    or-int/lit8 v4, v4, 0x4

    .line 525
    .line 526
    iput v4, v2, Lrwt;->c:I

    .line 527
    .line 528
    iput-object v3, v2, Lrwt;->g:Ljava/lang/String;

    .line 529
    .line 530
    invoke-virtual {p2, v0}, Laawz;->aE(Ljava/lang/Iterable;)V

    .line 531
    .line 532
    .line 533
    invoke-virtual {p0, p2}, Laawz;->bU(Laawz;)V

    .line 534
    .line 535
    .line 536
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 537
    .line 538
    .line 539
    move-result-object p2

    .line 540
    sget-object v1, Lrws;->n:Lrws;

    .line 541
    .line 542
    invoke-virtual {p2}, Laawz;->O()V

    .line 543
    .line 544
    .line 545
    iget-object v2, p2, Laawz;->b:Laaxe;

    .line 546
    .line 547
    check-cast v2, Lrwt;

    .line 548
    .line 549
    iget v1, v1, Lrws;->aw:I

    .line 550
    .line 551
    iput v1, v2, Lrwt;->e:I

    .line 552
    .line 553
    iget v1, v2, Lrwt;->c:I

    .line 554
    .line 555
    or-int/2addr v1, v5

    .line 556
    iput v1, v2, Lrwt;->c:I

    .line 557
    .line 558
    invoke-virtual {p2}, Laawz;->O()V

    .line 559
    .line 560
    .line 561
    iget-object v1, p2, Laawz;->b:Laaxe;

    .line 562
    .line 563
    check-cast v1, Lrwt;

    .line 564
    .line 565
    const-string v2, "background_image_height"

    .line 566
    .line 567
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 568
    .line 569
    .line 570
    iget v3, v1, Lrwt;->c:I

    .line 571
    .line 572
    or-int/lit8 v3, v3, 0x4

    .line 573
    .line 574
    iput v3, v1, Lrwt;->c:I

    .line 575
    .line 576
    iput-object v2, v1, Lrwt;->g:Ljava/lang/String;

    .line 577
    .line 578
    invoke-virtual {p2, v0}, Laawz;->aE(Ljava/lang/Iterable;)V

    .line 579
    .line 580
    .line 581
    invoke-virtual {p0, p2}, Laawz;->bU(Laawz;)V

    .line 582
    .line 583
    .line 584
    goto/16 :goto_4

    .line 585
    .line 586
    :cond_b
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 587
    .line 588
    .line 589
    move-result-object p2

    .line 590
    sget-object v2, Lrws;->m:Lrws;

    .line 591
    .line 592
    invoke-virtual {p2}, Laawz;->O()V

    .line 593
    .line 594
    .line 595
    iget-object v4, p2, Laawz;->b:Laaxe;

    .line 596
    .line 597
    check-cast v4, Lrwt;

    .line 598
    .line 599
    iget v2, v2, Lrws;->aw:I

    .line 600
    .line 601
    iput v2, v4, Lrwt;->e:I

    .line 602
    .line 603
    iget v2, v4, Lrwt;->c:I

    .line 604
    .line 605
    or-int/2addr v2, v5

    .line 606
    iput v2, v4, Lrwt;->c:I

    .line 607
    .line 608
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 609
    .line 610
    .line 611
    move-result-object v2

    .line 612
    invoke-virtual {v2}, Laawz;->O()V

    .line 613
    .line 614
    .line 615
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 616
    .line 617
    check-cast v4, Lrwr;

    .line 618
    .line 619
    iget v6, v4, Lrwr;->d:I

    .line 620
    .line 621
    or-int/lit8 v6, v6, 0x10

    .line 622
    .line 623
    iput v6, v4, Lrwr;->d:I

    .line 624
    .line 625
    const-wide/16 v6, 0x0

    .line 626
    .line 627
    iput-wide v6, v4, Lrwr;->j:D

    .line 628
    .line 629
    invoke-virtual {p2}, Laawz;->O()V

    .line 630
    .line 631
    .line 632
    iget-object v4, p2, Laawz;->b:Laaxe;

    .line 633
    .line 634
    check-cast v4, Lrwt;

    .line 635
    .line 636
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 637
    .line 638
    .line 639
    move-result-object v2

    .line 640
    check-cast v2, Lrwr;

    .line 641
    .line 642
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 643
    .line 644
    .line 645
    iput-object v2, v4, Lrwt;->f:Lrwr;

    .line 646
    .line 647
    iget v2, v4, Lrwt;->c:I

    .line 648
    .line 649
    or-int/lit8 v2, v2, 0x2

    .line 650
    .line 651
    iput v2, v4, Lrwt;->c:I

    .line 652
    .line 653
    invoke-virtual {p2, v0}, Laawz;->aE(Ljava/lang/Iterable;)V

    .line 654
    .line 655
    .line 656
    invoke-virtual {p0, p2}, Laawz;->bU(Laawz;)V

    .line 657
    .line 658
    .line 659
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 660
    .line 661
    .line 662
    move-result-object p2

    .line 663
    sget-object v1, Lrws;->n:Lrws;

    .line 664
    .line 665
    invoke-virtual {p2}, Laawz;->O()V

    .line 666
    .line 667
    .line 668
    iget-object v2, p2, Laawz;->b:Laaxe;

    .line 669
    .line 670
    check-cast v2, Lrwt;

    .line 671
    .line 672
    iget v1, v1, Lrws;->aw:I

    .line 673
    .line 674
    iput v1, v2, Lrwt;->e:I

    .line 675
    .line 676
    iget v1, v2, Lrwt;->c:I

    .line 677
    .line 678
    or-int/2addr v1, v5

    .line 679
    iput v1, v2, Lrwt;->c:I

    .line 680
    .line 681
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 682
    .line 683
    .line 684
    move-result-object v1

    .line 685
    invoke-virtual {v1}, Laawz;->O()V

    .line 686
    .line 687
    .line 688
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 689
    .line 690
    check-cast v2, Lrwr;

    .line 691
    .line 692
    iget v3, v2, Lrwr;->d:I

    .line 693
    .line 694
    or-int/lit8 v3, v3, 0x10

    .line 695
    .line 696
    iput v3, v2, Lrwr;->d:I

    .line 697
    .line 698
    iput-wide v6, v2, Lrwr;->j:D

    .line 699
    .line 700
    invoke-virtual {p2}, Laawz;->O()V

    .line 701
    .line 702
    .line 703
    iget-object v2, p2, Laawz;->b:Laaxe;

    .line 704
    .line 705
    check-cast v2, Lrwt;

    .line 706
    .line 707
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 708
    .line 709
    .line 710
    move-result-object v1

    .line 711
    check-cast v1, Lrwr;

    .line 712
    .line 713
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 714
    .line 715
    .line 716
    iput-object v1, v2, Lrwt;->f:Lrwr;

    .line 717
    .line 718
    iget v1, v2, Lrwt;->c:I

    .line 719
    .line 720
    or-int/lit8 v1, v1, 0x2

    .line 721
    .line 722
    iput v1, v2, Lrwt;->c:I

    .line 723
    .line 724
    invoke-virtual {p2, v0}, Laawz;->aE(Ljava/lang/Iterable;)V

    .line 725
    .line 726
    .line 727
    invoke-virtual {p0, p2}, Laawz;->bU(Laawz;)V

    .line 728
    .line 729
    .line 730
    :cond_c
    :goto_4
    goto/16 :goto_0

    .line 731
    .line 732
    :cond_d
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 733
    .line 734
    .line 735
    move-result-object p0

    .line 736
    check-cast p0, Lrwu;

    .line 737
    .line 738
    return-object p0
.end method
