.class public final synthetic Lhge;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbms;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lhge;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhge;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lhge;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    iget v0, p0, Lhge;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    if-eqz v0, :cond_f

    .line 7
    .line 8
    if-eq v0, v3, :cond_b

    .line 9
    .line 10
    if-eq v0, v1, :cond_7

    .line 11
    .line 12
    const/4 v1, 0x3

    .line 13
    if-eq v0, v1, :cond_3

    .line 14
    .line 15
    const/4 v1, 0x4

    .line 16
    if-eq v0, v1, :cond_1

    .line 17
    .line 18
    iget-object v0, p0, Lhge;->b:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast p1, Lsql;

    .line 21
    .line 22
    check-cast v0, Lxei;

    .line 23
    .line 24
    invoke-virtual {v0}, Lxei;->js()Lxaf;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    iget-object p0, p0, Lhge;->a:Ljava/lang/Object;

    .line 33
    .line 34
    new-instance v1, Lsqn;

    .line 35
    .line 36
    check-cast p0, Lsqo;

    .line 37
    .line 38
    invoke-direct {v1, p0, p1, v2}, Lsqn;-><init>(Lsqo;Lsql;I)V

    .line 39
    .line 40
    .line 41
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    new-instance v0, Lonv;

    .line 46
    .line 47
    const/4 v1, 0x7

    .line 48
    invoke-direct {v0, v1}, Lonv;-><init>(I)V

    .line 49
    .line 50
    .line 51
    invoke-static {v0}, Lj$/util/stream/Collectors;->toCollection(Ljava/util/function/Supplier;)Lj$/util/stream/Collector;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    check-cast p0, Ljava/util/List;

    .line 60
    .line 61
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    sget-object v0, Lsqk;->a:Lsqk;

    .line 66
    .line 67
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 72
    .line 73
    .line 74
    move-result-object v1

    .line 75
    invoke-virtual {v1}, Lj$/time/Instant;->getEpochSecond()J

    .line 76
    .line 77
    .line 78
    move-result-wide v4

    .line 79
    invoke-virtual {v1}, Lj$/time/Instant;->getNano()I

    .line 80
    .line 81
    .line 82
    move-result v1

    .line 83
    invoke-static {v4, v5, v1}, Labak;->c(JI)Laazg;

    .line 84
    .line 85
    .line 86
    move-result-object v1

    .line 87
    invoke-virtual {v0}, Laawz;->O()V

    .line 88
    .line 89
    .line 90
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 91
    .line 92
    check-cast v2, Lsqk;

    .line 93
    .line 94
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    iput-object v1, v2, Lsqk;->d:Laazg;

    .line 98
    .line 99
    iget v1, v2, Lsqk;->b:I

    .line 100
    .line 101
    or-int/2addr v1, v3

    .line 102
    iput v1, v2, Lsqk;->b:I

    .line 103
    .line 104
    invoke-virtual {v0}, Laawz;->O()V

    .line 105
    .line 106
    .line 107
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 108
    .line 109
    check-cast v1, Lsqk;

    .line 110
    .line 111
    iget-object v2, v1, Lsqk;->c:Laaxu;

    .line 112
    .line 113
    invoke-interface {v2}, Laaxu;->c()Z

    .line 114
    .line 115
    .line 116
    move-result v4

    .line 117
    if-nez v4, :cond_0

    .line 118
    .line 119
    invoke-interface {v2}, Laaxu;->size()I

    .line 120
    .line 121
    .line 122
    move-result v4

    .line 123
    shl-int/2addr v4, v3

    .line 124
    invoke-interface {v2, v4}, Laaxu;->e(I)Laaxu;

    .line 125
    .line 126
    .line 127
    move-result-object v2

    .line 128
    iput-object v2, v1, Lsqk;->c:Laaxu;

    .line 129
    .line 130
    :cond_0
    iget-object v1, v1, Lsqk;->c:Laaxu;

    .line 131
    .line 132
    invoke-static {p0, v1}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 133
    .line 134
    .line 135
    invoke-virtual {p1}, Laawz;->O()V

    .line 136
    .line 137
    .line 138
    iget-object p0, p1, Laawz;->b:Laaxe;

    .line 139
    .line 140
    check-cast p0, Lsql;

    .line 141
    .line 142
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 143
    .line 144
    .line 145
    move-result-object v0

    .line 146
    check-cast v0, Lsqk;

    .line 147
    .line 148
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    iput-object v0, p0, Lsql;->e:Lsqk;

    .line 152
    .line 153
    iget v0, p0, Lsql;->b:I

    .line 154
    .line 155
    or-int/2addr v0, v3

    .line 156
    iput v0, p0, Lsql;->b:I

    .line 157
    .line 158
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 159
    .line 160
    .line 161
    move-result-object p0

    .line 162
    check-cast p0, Lsql;

    .line 163
    .line 164
    return-object p0

    .line 165
    :cond_1
    iget-object v0, p0, Lhge;->a:Ljava/lang/Object;

    .line 166
    .line 167
    check-cast v0, Lspd;

    .line 168
    .line 169
    iget-object v0, v0, Lspd;->b:Lj$/util/Optional;

    .line 170
    .line 171
    check-cast p1, Labmw;

    .line 172
    .line 173
    invoke-static {v0, p1}, Lsoz;->a(Lj$/util/Optional;Labmw;)Labmw;

    .line 174
    .line 175
    .line 176
    move-result-object p1

    .line 177
    sget-object v0, Labmy;->a:Labmy;

    .line 178
    .line 179
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 180
    .line 181
    .line 182
    move-result-object v0

    .line 183
    invoke-virtual {v0}, Laawz;->O()V

    .line 184
    .line 185
    .line 186
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 187
    .line 188
    check-cast v1, Labmy;

    .line 189
    .line 190
    iget-object v2, v1, Labmy;->c:Laaxu;

    .line 191
    .line 192
    invoke-interface {v2}, Laaxu;->c()Z

    .line 193
    .line 194
    .line 195
    move-result v4

    .line 196
    if-nez v4, :cond_2

    .line 197
    .line 198
    invoke-static {v2}, Laaxe;->E(Laaxu;)Laaxu;

    .line 199
    .line 200
    .line 201
    move-result-object v2

    .line 202
    iput-object v2, v1, Labmy;->c:Laaxu;

    .line 203
    .line 204
    :cond_2
    iget-object p0, p0, Lhge;->b:Ljava/lang/Object;

    .line 205
    .line 206
    iget-object v1, v1, Labmy;->c:Laaxu;

    .line 207
    .line 208
    invoke-static {p0, v1}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 209
    .line 210
    .line 211
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    invoke-static {p0}, Laatr;->g(Lj$/time/Instant;)Laazg;

    .line 216
    .line 217
    .line 218
    move-result-object p0

    .line 219
    invoke-virtual {v0}, Laawz;->O()V

    .line 220
    .line 221
    .line 222
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 223
    .line 224
    check-cast v1, Labmy;

    .line 225
    .line 226
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 227
    .line 228
    .line 229
    iput-object p0, v1, Labmy;->d:Laazg;

    .line 230
    .line 231
    iget p0, v1, Labmy;->b:I

    .line 232
    .line 233
    or-int/2addr p0, v3

    .line 234
    iput p0, v1, Labmy;->b:I

    .line 235
    .line 236
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 237
    .line 238
    .line 239
    move-result-object p0

    .line 240
    check-cast p0, Labmy;

    .line 241
    .line 242
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 243
    .line 244
    .line 245
    move-result-object p1

    .line 246
    invoke-virtual {p1}, Laawz;->O()V

    .line 247
    .line 248
    .line 249
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 250
    .line 251
    check-cast v0, Labmw;

    .line 252
    .line 253
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    invoke-virtual {v0}, Labmw;->b()V

    .line 257
    .line 258
    .line 259
    iget-object v0, v0, Labmw;->b:Laaxu;

    .line 260
    .line 261
    invoke-interface {v0, p0}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 262
    .line 263
    .line 264
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 265
    .line 266
    .line 267
    move-result-object p0

    .line 268
    check-cast p0, Labmw;

    .line 269
    .line 270
    return-object p0

    .line 271
    :cond_3
    check-cast p1, Lhgb;

    .line 272
    .line 273
    :goto_0
    iget-object v0, p0, Lhge;->b:Ljava/lang/Object;

    .line 274
    .line 275
    iget-object v1, p0, Lhge;->a:Ljava/lang/Object;

    .line 276
    .line 277
    iget-object v4, p1, Lhgb;->b:Laaxu;

    .line 278
    .line 279
    invoke-interface {v4}, Laaxu;->size()I

    .line 280
    .line 281
    .line 282
    move-result v4

    .line 283
    if-ge v2, v4, :cond_6

    .line 284
    .line 285
    iget-object v4, p1, Lhgb;->b:Laaxu;

    .line 286
    .line 287
    invoke-interface {v4, v2}, Laaxu;->get(I)Ljava/lang/Object;

    .line 288
    .line 289
    .line 290
    move-result-object v4

    .line 291
    check-cast v4, Lhga;

    .line 292
    .line 293
    iget v5, v4, Lhga;->c:I

    .line 294
    .line 295
    invoke-static {v5}, Lhfz;->b(I)Lhfz;

    .line 296
    .line 297
    .line 298
    move-result-object v5

    .line 299
    if-nez v5, :cond_4

    .line 300
    .line 301
    sget-object v5, Lhfz;->a:Lhfz;

    .line 302
    .line 303
    :cond_4
    invoke-virtual {v5, v1}, Lhfz;->equals(Ljava/lang/Object;)Z

    .line 304
    .line 305
    .line 306
    move-result v1

    .line 307
    if-eqz v1, :cond_5

    .line 308
    .line 309
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 310
    .line 311
    .line 312
    move-result-object p0

    .line 313
    invoke-virtual {p0, v2}, Laawz;->ac(I)V

    .line 314
    .line 315
    .line 316
    invoke-virtual {v4}, Laaxe;->q()Laawz;

    .line 317
    .line 318
    .line 319
    move-result-object p1

    .line 320
    check-cast v0, Laazg;

    .line 321
    .line 322
    invoke-virtual {p1, v0}, Laawz;->Z(Laazg;)V

    .line 323
    .line 324
    .line 325
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 326
    .line 327
    .line 328
    move-result-object p1

    .line 329
    check-cast p1, Lhga;

    .line 330
    .line 331
    invoke-virtual {p0, p1}, Laawz;->aa(Lhga;)V

    .line 332
    .line 333
    .line 334
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 335
    .line 336
    .line 337
    move-result-object p0

    .line 338
    check-cast p0, Lhgb;

    .line 339
    .line 340
    return-object p0

    .line 341
    :cond_5
    add-int/lit8 v2, v2, 0x1

    .line 342
    .line 343
    goto :goto_0

    .line 344
    :cond_6
    sget-object p0, Lhga;->a:Lhga;

    .line 345
    .line 346
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 347
    .line 348
    .line 349
    move-result-object p0

    .line 350
    invoke-virtual {p0}, Laawz;->O()V

    .line 351
    .line 352
    .line 353
    iget-object v2, p0, Laawz;->b:Laaxe;

    .line 354
    .line 355
    check-cast v2, Lhga;

    .line 356
    .line 357
    check-cast v1, Lhfz;

    .line 358
    .line 359
    iget v1, v1, Lhfz;->m:I

    .line 360
    .line 361
    iput v1, v2, Lhga;->c:I

    .line 362
    .line 363
    iget v1, v2, Lhga;->b:I

    .line 364
    .line 365
    or-int/2addr v1, v3

    .line 366
    iput v1, v2, Lhga;->b:I

    .line 367
    .line 368
    check-cast v0, Laazg;

    .line 369
    .line 370
    invoke-virtual {p0, v0}, Laawz;->Z(Laazg;)V

    .line 371
    .line 372
    .line 373
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 374
    .line 375
    .line 376
    move-result-object p0

    .line 377
    check-cast p0, Lhga;

    .line 378
    .line 379
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 380
    .line 381
    .line 382
    move-result-object p1

    .line 383
    invoke-virtual {p1, p0}, Laawz;->aa(Lhga;)V

    .line 384
    .line 385
    .line 386
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 387
    .line 388
    .line 389
    move-result-object p0

    .line 390
    check-cast p0, Lhgb;

    .line 391
    .line 392
    return-object p0

    .line 393
    :cond_7
    check-cast p1, Lhgb;

    .line 394
    .line 395
    move v0, v2

    .line 396
    :goto_1
    iget-object v1, p0, Lhge;->b:Ljava/lang/Object;

    .line 397
    .line 398
    iget-object v4, p0, Lhge;->a:Ljava/lang/Object;

    .line 399
    .line 400
    iget-object v5, p1, Lhgb;->b:Laaxu;

    .line 401
    .line 402
    invoke-interface {v5}, Laaxu;->size()I

    .line 403
    .line 404
    .line 405
    move-result v5

    .line 406
    if-ge v0, v5, :cond_a

    .line 407
    .line 408
    iget-object v5, p1, Lhgb;->b:Laaxu;

    .line 409
    .line 410
    invoke-interface {v5, v0}, Laaxu;->get(I)Ljava/lang/Object;

    .line 411
    .line 412
    .line 413
    move-result-object v5

    .line 414
    check-cast v5, Lhga;

    .line 415
    .line 416
    iget v6, v5, Lhga;->c:I

    .line 417
    .line 418
    invoke-static {v6}, Lhfz;->b(I)Lhfz;

    .line 419
    .line 420
    .line 421
    move-result-object v6

    .line 422
    if-nez v6, :cond_8

    .line 423
    .line 424
    sget-object v6, Lhfz;->a:Lhfz;

    .line 425
    .line 426
    :cond_8
    invoke-virtual {v6, v4}, Lhfz;->equals(Ljava/lang/Object;)Z

    .line 427
    .line 428
    .line 429
    move-result v4

    .line 430
    if-eqz v4, :cond_9

    .line 431
    .line 432
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 433
    .line 434
    .line 435
    move-result-object p0

    .line 436
    invoke-virtual {p0, v0}, Laawz;->ac(I)V

    .line 437
    .line 438
    .line 439
    invoke-virtual {v5}, Laaxe;->q()Laawz;

    .line 440
    .line 441
    .line 442
    move-result-object p1

    .line 443
    invoke-virtual {p1}, Laawz;->O()V

    .line 444
    .line 445
    .line 446
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 447
    .line 448
    check-cast v0, Lhga;

    .line 449
    .line 450
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 451
    .line 452
    .line 453
    check-cast v1, Laazg;

    .line 454
    .line 455
    iput-object v1, v0, Lhga;->d:Laazg;

    .line 456
    .line 457
    iget v1, v0, Lhga;->b:I

    .line 458
    .line 459
    or-int/lit8 v1, v1, 0x8

    .line 460
    .line 461
    iput v1, v0, Lhga;->b:I

    .line 462
    .line 463
    iget v0, v5, Lhga;->f:I

    .line 464
    .line 465
    add-int/2addr v0, v3

    .line 466
    invoke-virtual {p1}, Laawz;->O()V

    .line 467
    .line 468
    .line 469
    iget-object v1, p1, Laawz;->b:Laaxe;

    .line 470
    .line 471
    check-cast v1, Lhga;

    .line 472
    .line 473
    iget v3, v1, Lhga;->b:I

    .line 474
    .line 475
    or-int/lit8 v3, v3, 0x10

    .line 476
    .line 477
    iput v3, v1, Lhga;->b:I

    .line 478
    .line 479
    iput v0, v1, Lhga;->f:I

    .line 480
    .line 481
    invoke-virtual {p1}, Laawz;->O()V

    .line 482
    .line 483
    .line 484
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 485
    .line 486
    check-cast v0, Lhga;

    .line 487
    .line 488
    iget v1, v0, Lhga;->b:I

    .line 489
    .line 490
    or-int/lit8 v1, v1, 0x20

    .line 491
    .line 492
    iput v1, v0, Lhga;->b:I

    .line 493
    .line 494
    iput v2, v0, Lhga;->g:I

    .line 495
    .line 496
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 497
    .line 498
    .line 499
    move-result-object p1

    .line 500
    check-cast p1, Lhga;

    .line 501
    .line 502
    invoke-virtual {p0, p1}, Laawz;->aa(Lhga;)V

    .line 503
    .line 504
    .line 505
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 506
    .line 507
    .line 508
    move-result-object p0

    .line 509
    check-cast p0, Lhgb;

    .line 510
    .line 511
    return-object p0

    .line 512
    :cond_9
    add-int/lit8 v0, v0, 0x1

    .line 513
    .line 514
    goto :goto_1

    .line 515
    :cond_a
    sget-object p0, Lhga;->a:Lhga;

    .line 516
    .line 517
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 518
    .line 519
    .line 520
    move-result-object p0

    .line 521
    invoke-virtual {p0}, Laawz;->O()V

    .line 522
    .line 523
    .line 524
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 525
    .line 526
    check-cast v0, Lhga;

    .line 527
    .line 528
    check-cast v4, Lhfz;

    .line 529
    .line 530
    iget v2, v4, Lhfz;->m:I

    .line 531
    .line 532
    iput v2, v0, Lhga;->c:I

    .line 533
    .line 534
    iget v2, v0, Lhga;->b:I

    .line 535
    .line 536
    or-int/2addr v2, v3

    .line 537
    iput v2, v0, Lhga;->b:I

    .line 538
    .line 539
    invoke-virtual {p0}, Laawz;->O()V

    .line 540
    .line 541
    .line 542
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 543
    .line 544
    check-cast v0, Lhga;

    .line 545
    .line 546
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 547
    .line 548
    .line 549
    check-cast v1, Laazg;

    .line 550
    .line 551
    iput-object v1, v0, Lhga;->d:Laazg;

    .line 552
    .line 553
    iget v1, v0, Lhga;->b:I

    .line 554
    .line 555
    or-int/lit8 v1, v1, 0x8

    .line 556
    .line 557
    iput v1, v0, Lhga;->b:I

    .line 558
    .line 559
    invoke-virtual {p0}, Laawz;->O()V

    .line 560
    .line 561
    .line 562
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 563
    .line 564
    check-cast v0, Lhga;

    .line 565
    .line 566
    iget v1, v0, Lhga;->b:I

    .line 567
    .line 568
    or-int/lit8 v1, v1, 0x10

    .line 569
    .line 570
    iput v1, v0, Lhga;->b:I

    .line 571
    .line 572
    iput v3, v0, Lhga;->f:I

    .line 573
    .line 574
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 575
    .line 576
    .line 577
    move-result-object p0

    .line 578
    check-cast p0, Lhga;

    .line 579
    .line 580
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 581
    .line 582
    .line 583
    move-result-object p1

    .line 584
    invoke-virtual {p1, p0}, Laawz;->aa(Lhga;)V

    .line 585
    .line 586
    .line 587
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 588
    .line 589
    .line 590
    move-result-object p0

    .line 591
    check-cast p0, Lhgb;

    .line 592
    .line 593
    return-object p0

    .line 594
    :cond_b
    check-cast p1, Lhgb;

    .line 595
    .line 596
    :goto_2
    iget-object v0, p0, Lhge;->b:Ljava/lang/Object;

    .line 597
    .line 598
    iget-object v1, p0, Lhge;->a:Ljava/lang/Object;

    .line 599
    .line 600
    iget-object v4, p1, Lhgb;->c:Laaxu;

    .line 601
    .line 602
    invoke-interface {v4}, Laaxu;->size()I

    .line 603
    .line 604
    .line 605
    move-result v4

    .line 606
    if-ge v2, v4, :cond_e

    .line 607
    .line 608
    iget-object v4, p1, Lhgb;->c:Laaxu;

    .line 609
    .line 610
    invoke-interface {v4, v2}, Laaxu;->get(I)Ljava/lang/Object;

    .line 611
    .line 612
    .line 613
    move-result-object v4

    .line 614
    check-cast v4, Lhgd;

    .line 615
    .line 616
    iget v5, v4, Lhgd;->c:I

    .line 617
    .line 618
    invoke-static {v5}, Lkxr;->b(I)Lkxr;

    .line 619
    .line 620
    .line 621
    move-result-object v5

    .line 622
    if-nez v5, :cond_c

    .line 623
    .line 624
    sget-object v5, Lkxr;->I:Lkxr;

    .line 625
    .line 626
    :cond_c
    invoke-virtual {v5, v1}, Lkxr;->equals(Ljava/lang/Object;)Z

    .line 627
    .line 628
    .line 629
    move-result v1

    .line 630
    if-eqz v1, :cond_d

    .line 631
    .line 632
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 633
    .line 634
    .line 635
    move-result-object p0

    .line 636
    invoke-virtual {p0, v2}, Laawz;->ad(I)V

    .line 637
    .line 638
    .line 639
    invoke-virtual {v4}, Laaxe;->q()Laawz;

    .line 640
    .line 641
    .line 642
    move-result-object p1

    .line 643
    check-cast v0, Laazg;

    .line 644
    .line 645
    invoke-virtual {p1, v0}, Laawz;->ae(Laazg;)V

    .line 646
    .line 647
    .line 648
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 649
    .line 650
    .line 651
    move-result-object p1

    .line 652
    check-cast p1, Lhgd;

    .line 653
    .line 654
    invoke-virtual {p0, p1}, Laawz;->ab(Lhgd;)V

    .line 655
    .line 656
    .line 657
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 658
    .line 659
    .line 660
    move-result-object p0

    .line 661
    check-cast p0, Lhgb;

    .line 662
    .line 663
    return-object p0

    .line 664
    :cond_d
    add-int/lit8 v2, v2, 0x1

    .line 665
    .line 666
    goto :goto_2

    .line 667
    :cond_e
    sget-object p0, Lhgd;->a:Lhgd;

    .line 668
    .line 669
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 670
    .line 671
    .line 672
    move-result-object p0

    .line 673
    invoke-virtual {p0}, Laawz;->O()V

    .line 674
    .line 675
    .line 676
    iget-object v2, p0, Laawz;->b:Laaxe;

    .line 677
    .line 678
    check-cast v2, Lhgd;

    .line 679
    .line 680
    check-cast v1, Lkxr;

    .line 681
    .line 682
    invoke-virtual {v1}, Lkxr;->a()I

    .line 683
    .line 684
    .line 685
    move-result v1

    .line 686
    iput v1, v2, Lhgd;->c:I

    .line 687
    .line 688
    iget v1, v2, Lhgd;->b:I

    .line 689
    .line 690
    or-int/2addr v1, v3

    .line 691
    iput v1, v2, Lhgd;->b:I

    .line 692
    .line 693
    check-cast v0, Laazg;

    .line 694
    .line 695
    invoke-virtual {p0, v0}, Laawz;->ae(Laazg;)V

    .line 696
    .line 697
    .line 698
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 699
    .line 700
    .line 701
    move-result-object p0

    .line 702
    check-cast p0, Lhgd;

    .line 703
    .line 704
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 705
    .line 706
    .line 707
    move-result-object p1

    .line 708
    invoke-virtual {p1, p0}, Laawz;->ab(Lhgd;)V

    .line 709
    .line 710
    .line 711
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 712
    .line 713
    .line 714
    move-result-object p0

    .line 715
    check-cast p0, Lhgb;

    .line 716
    .line 717
    return-object p0

    .line 718
    :cond_f
    check-cast p1, Lhgb;

    .line 719
    .line 720
    :goto_3
    iget-object v0, p0, Lhge;->b:Ljava/lang/Object;

    .line 721
    .line 722
    iget-object v4, p0, Lhge;->a:Ljava/lang/Object;

    .line 723
    .line 724
    iget-object v5, p1, Lhgb;->c:Laaxu;

    .line 725
    .line 726
    invoke-interface {v5}, Laaxu;->size()I

    .line 727
    .line 728
    .line 729
    move-result v5

    .line 730
    if-ge v2, v5, :cond_12

    .line 731
    .line 732
    iget-object v5, p1, Lhgb;->c:Laaxu;

    .line 733
    .line 734
    invoke-interface {v5, v2}, Laaxu;->get(I)Ljava/lang/Object;

    .line 735
    .line 736
    .line 737
    move-result-object v5

    .line 738
    check-cast v5, Lhgd;

    .line 739
    .line 740
    iget v6, v5, Lhgd;->c:I

    .line 741
    .line 742
    invoke-static {v6}, Lkxr;->b(I)Lkxr;

    .line 743
    .line 744
    .line 745
    move-result-object v6

    .line 746
    if-nez v6, :cond_10

    .line 747
    .line 748
    sget-object v6, Lkxr;->I:Lkxr;

    .line 749
    .line 750
    :cond_10
    invoke-virtual {v6, v4}, Lkxr;->equals(Ljava/lang/Object;)Z

    .line 751
    .line 752
    .line 753
    move-result v4

    .line 754
    if-eqz v4, :cond_11

    .line 755
    .line 756
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 757
    .line 758
    .line 759
    move-result-object p0

    .line 760
    invoke-virtual {p0, v2}, Laawz;->ad(I)V

    .line 761
    .line 762
    .line 763
    invoke-virtual {v5}, Laaxe;->q()Laawz;

    .line 764
    .line 765
    .line 766
    move-result-object p1

    .line 767
    invoke-virtual {p1}, Laawz;->O()V

    .line 768
    .line 769
    .line 770
    iget-object v2, p1, Laawz;->b:Laaxe;

    .line 771
    .line 772
    check-cast v2, Lhgd;

    .line 773
    .line 774
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 775
    .line 776
    .line 777
    check-cast v0, Laazg;

    .line 778
    .line 779
    iput-object v0, v2, Lhgd;->d:Laazg;

    .line 780
    .line 781
    iget v0, v2, Lhgd;->b:I

    .line 782
    .line 783
    or-int/2addr v0, v1

    .line 784
    iput v0, v2, Lhgd;->b:I

    .line 785
    .line 786
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 787
    .line 788
    .line 789
    move-result-object p1

    .line 790
    check-cast p1, Lhgd;

    .line 791
    .line 792
    invoke-virtual {p0, p1}, Laawz;->ab(Lhgd;)V

    .line 793
    .line 794
    .line 795
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 796
    .line 797
    .line 798
    move-result-object p0

    .line 799
    check-cast p0, Lhgb;

    .line 800
    .line 801
    goto :goto_4

    .line 802
    :cond_11
    add-int/lit8 v2, v2, 0x1

    .line 803
    .line 804
    goto :goto_3

    .line 805
    :cond_12
    sget-object p0, Lhgd;->a:Lhgd;

    .line 806
    .line 807
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 808
    .line 809
    .line 810
    move-result-object p0

    .line 811
    invoke-virtual {p0}, Laawz;->O()V

    .line 812
    .line 813
    .line 814
    iget-object v2, p0, Laawz;->b:Laaxe;

    .line 815
    .line 816
    check-cast v2, Lhgd;

    .line 817
    .line 818
    check-cast v4, Lkxr;

    .line 819
    .line 820
    invoke-virtual {v4}, Lkxr;->a()I

    .line 821
    .line 822
    .line 823
    move-result v4

    .line 824
    iput v4, v2, Lhgd;->c:I

    .line 825
    .line 826
    iget v4, v2, Lhgd;->b:I

    .line 827
    .line 828
    or-int/2addr v4, v3

    .line 829
    iput v4, v2, Lhgd;->b:I

    .line 830
    .line 831
    invoke-virtual {p0}, Laawz;->O()V

    .line 832
    .line 833
    .line 834
    iget-object v2, p0, Laawz;->b:Laaxe;

    .line 835
    .line 836
    check-cast v2, Lhgd;

    .line 837
    .line 838
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 839
    .line 840
    .line 841
    check-cast v0, Laazg;

    .line 842
    .line 843
    iput-object v0, v2, Lhgd;->d:Laazg;

    .line 844
    .line 845
    iget v0, v2, Lhgd;->b:I

    .line 846
    .line 847
    or-int/2addr v0, v1

    .line 848
    iput v0, v2, Lhgd;->b:I

    .line 849
    .line 850
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 851
    .line 852
    .line 853
    move-result-object p0

    .line 854
    check-cast p0, Lhgd;

    .line 855
    .line 856
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 857
    .line 858
    .line 859
    move-result-object p1

    .line 860
    invoke-virtual {p1, p0}, Laawz;->ab(Lhgd;)V

    .line 861
    .line 862
    .line 863
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 864
    .line 865
    .line 866
    move-result-object p0

    .line 867
    check-cast p0, Lhgb;

    .line 868
    .line 869
    :goto_4
    return-object p0
.end method
