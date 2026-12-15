.class public final synthetic Lgaz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lgaz;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 9

    .line 1
    iget p0, p0, Lgaz;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x4

    .line 4
    const/4 v1, 0x0

    .line 5
    packed-switch p0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    check-cast p1, Lwyx;

    .line 9
    .line 10
    sget-object p0, Lgqt;->b:Lomh;

    .line 11
    .line 12
    new-instance p0, Lgaz;

    .line 13
    .line 14
    const/16 v0, 0x11

    .line 15
    .line 16
    invoke-direct {p0, v0}, Lgaz;-><init>(I)V

    .line 17
    .line 18
    .line 19
    invoke-static {p1, p0}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    return-object p0

    .line 28
    :pswitch_0
    check-cast p1, Lwyx;

    .line 29
    .line 30
    sget-object p0, Lgqt;->b:Lomh;

    .line 31
    .line 32
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    sget-object p1, Lgqt;->b:Lomh;

    .line 37
    .line 38
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    check-cast p1, Ljava/lang/Long;

    .line 43
    .line 44
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 45
    .line 46
    .line 47
    move-result-wide v0

    .line 48
    invoke-interface {p0, v0, v1}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    new-instance p1, Lgja;

    .line 53
    .line 54
    const/16 v0, 0xa

    .line 55
    .line 56
    invoke-direct {p1, v0}, Lgja;-><init>(I)V

    .line 57
    .line 58
    .line 59
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 64
    .line 65
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    check-cast p0, Lwyx;

    .line 70
    .line 71
    return-object p0

    .line 72
    :pswitch_1
    check-cast p1, Lrpa;

    .line 73
    .line 74
    iget-object p0, p1, Lrpa;->a:Lwyx;

    .line 75
    .line 76
    sget-object p1, Lgqt;->b:Lomh;

    .line 77
    .line 78
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    new-instance p1, Lgja;

    .line 83
    .line 84
    const/16 v0, 0xb

    .line 85
    .line 86
    invoke-direct {p1, v0}, Lgja;-><init>(I)V

    .line 87
    .line 88
    .line 89
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 94
    .line 95
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    check-cast p0, Lwyx;

    .line 100
    .line 101
    return-object p0

    .line 102
    :pswitch_2
    check-cast p1, Ljava/lang/String;

    .line 103
    .line 104
    sget-object p0, Lgqt;->b:Lomh;

    .line 105
    .line 106
    invoke-static {}, Lgqs;->r()Laavh;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    invoke-virtual {p0, p1}, Laavh;->C(Ljava/lang/String;)V

    .line 111
    .line 112
    .line 113
    sget-object p1, Lxqk;->c:Lxqk;

    .line 114
    .line 115
    iput-object p1, p0, Laavh;->c:Ljava/lang/Object;

    .line 116
    .line 117
    invoke-virtual {p0}, Laavh;->B()Lgqs;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    return-object p0

    .line 122
    :pswitch_3
    check-cast p1, Lkwh;

    .line 123
    .line 124
    sget-object p0, Lgqr;->a:Lomh;

    .line 125
    .line 126
    new-instance p0, Lwys;

    .line 127
    .line 128
    invoke-direct {p0, v0}, Lwym;-><init>(I)V

    .line 129
    .line 130
    .line 131
    iget-object p1, p1, Lkwh;->b:Laaxu;

    .line 132
    .line 133
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 134
    .line 135
    .line 136
    move-result-object p1

    .line 137
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 138
    .line 139
    .line 140
    move-result v0

    .line 141
    if-eqz v0, :cond_0

    .line 142
    .line 143
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object v0

    .line 147
    check-cast v0, Lkwj;

    .line 148
    .line 149
    invoke-static {}, Lgqs;->r()Laavh;

    .line 150
    .line 151
    .line 152
    move-result-object v1

    .line 153
    iget-object v2, v0, Lkwj;->b:Ljava/lang/String;

    .line 154
    .line 155
    invoke-virtual {v1, v2}, Laavh;->C(Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    iget-object v0, v0, Lkwj;->c:Ljava/lang/String;

    .line 159
    .line 160
    invoke-static {v0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 161
    .line 162
    .line 163
    move-result-object v0

    .line 164
    iput-object v0, v1, Laavh;->b:Ljava/lang/Object;

    .line 165
    .line 166
    sget-object v0, Lxqk;->l:Lxqk;

    .line 167
    .line 168
    iput-object v0, v1, Laavh;->c:Ljava/lang/Object;

    .line 169
    .line 170
    invoke-virtual {v1}, Laavh;->B()Lgqs;

    .line 171
    .line 172
    .line 173
    move-result-object v0

    .line 174
    invoke-virtual {p0, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 175
    .line 176
    .line 177
    goto :goto_0

    .line 178
    :cond_0
    invoke-virtual {p0}, Lwys;->g()Lwyx;

    .line 179
    .line 180
    .line 181
    move-result-object p0

    .line 182
    return-object p0

    .line 183
    :pswitch_4
    check-cast p1, Lgkc;

    .line 184
    .line 185
    invoke-virtual {p1}, Lgkc;->h()Lozf;

    .line 186
    .line 187
    .line 188
    move-result-object p0

    .line 189
    return-object p0

    .line 190
    :pswitch_5
    check-cast p1, Lgov;

    .line 191
    .line 192
    invoke-interface {p1}, Lgov;->a()Lgoy;

    .line 193
    .line 194
    .line 195
    move-result-object p0

    .line 196
    return-object p0

    .line 197
    :pswitch_6
    check-cast p1, Lrph;

    .line 198
    .line 199
    invoke-virtual {p1}, Lrph;->r()Lwyx;

    .line 200
    .line 201
    .line 202
    move-result-object p0

    .line 203
    return-object p0

    .line 204
    :pswitch_7
    check-cast p1, Lgjl;

    .line 205
    .line 206
    instance-of p0, p1, Lgkc;

    .line 207
    .line 208
    if-eqz p0, :cond_1

    .line 209
    .line 210
    check-cast p1, Lgkc;

    .line 211
    .line 212
    invoke-virtual {p1}, Lgkc;->h()Lozf;

    .line 213
    .line 214
    .line 215
    move-result-object p0

    .line 216
    iget-object p0, p0, Lozf;->j:Landroid/net/Uri;

    .line 217
    .line 218
    invoke-static {p0}, Lhca;->t(Landroid/net/Uri;)Z

    .line 219
    .line 220
    .line 221
    move-result v1

    .line 222
    :cond_1
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 223
    .line 224
    .line 225
    move-result-object p0

    .line 226
    return-object p0

    .line 227
    :pswitch_8
    check-cast p1, Lzeg;

    .line 228
    .line 229
    invoke-static {p1}, Lgqi;->T(Lzeg;)Ljava/lang/String;

    .line 230
    .line 231
    .line 232
    move-result-object p0

    .line 233
    return-object p0

    .line 234
    :pswitch_9
    check-cast p1, Lzeg;

    .line 235
    .line 236
    iget p0, p1, Lzeg;->c:I

    .line 237
    .line 238
    and-int/lit16 p0, p0, 0x4000

    .line 239
    .line 240
    if-eqz p0, :cond_2

    .line 241
    .line 242
    iget-object p0, p1, Lzeg;->r:Ljava/lang/String;

    .line 243
    .line 244
    goto :goto_1

    .line 245
    :cond_2
    iget-object p0, p1, Lzeg;->e:Ljava/lang/String;

    .line 246
    .line 247
    :goto_1
    invoke-static {p0}, Lkwf;->D(Ljava/lang/String;)Ljava/lang/String;

    .line 248
    .line 249
    .line 250
    move-result-object p0

    .line 251
    return-object p0

    .line 252
    :pswitch_a
    check-cast p1, Lzeg;

    .line 253
    .line 254
    iget-object p0, p1, Lzeg;->e:Ljava/lang/String;

    .line 255
    .line 256
    return-object p0

    .line 257
    :pswitch_b
    check-cast p1, Lzeg;

    .line 258
    .line 259
    iget p0, p1, Lzeg;->c:I

    .line 260
    .line 261
    and-int/lit16 p0, p0, 0x4000

    .line 262
    .line 263
    if-eqz p0, :cond_3

    .line 264
    .line 265
    iget-object p0, p1, Lzeg;->r:Ljava/lang/String;

    .line 266
    .line 267
    goto :goto_2

    .line 268
    :cond_3
    iget-object p0, p1, Lzeg;->e:Ljava/lang/String;

    .line 269
    .line 270
    :goto_2
    invoke-static {p0}, Lkwf;->E(Ljava/lang/String;)Ljava/lang/String;

    .line 271
    .line 272
    .line 273
    move-result-object p0

    .line 274
    return-object p0

    .line 275
    :pswitch_c
    check-cast p1, Lzeg;

    .line 276
    .line 277
    invoke-static {p1}, Lgqi;->T(Lzeg;)Ljava/lang/String;

    .line 278
    .line 279
    .line 280
    move-result-object p0

    .line 281
    return-object p0

    .line 282
    :pswitch_d
    check-cast p1, Lzeg;

    .line 283
    .line 284
    invoke-static {p1}, Lgqi;->T(Lzeg;)Ljava/lang/String;

    .line 285
    .line 286
    .line 287
    move-result-object p0

    .line 288
    return-object p0

    .line 289
    :pswitch_e
    check-cast p1, Lwyx;

    .line 290
    .line 291
    sget-object p0, Lgim;->a:Lgim;

    .line 292
    .line 293
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 294
    .line 295
    .line 296
    move-result-object p0

    .line 297
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 298
    .line 299
    .line 300
    move-result v0

    .line 301
    :goto_3
    if-ge v1, v0, :cond_5

    .line 302
    .line 303
    invoke-interface {p1, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 304
    .line 305
    .line 306
    move-result-object v2

    .line 307
    check-cast v2, Lhbk;

    .line 308
    .line 309
    iget-object v2, v2, Lhbk;->b:Ljava/lang/String;

    .line 310
    .line 311
    invoke-virtual {p0}, Laawz;->O()V

    .line 312
    .line 313
    .line 314
    iget-object v3, p0, Laawz;->b:Laaxe;

    .line 315
    .line 316
    check-cast v3, Lgim;

    .line 317
    .line 318
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 319
    .line 320
    .line 321
    iget-object v4, v3, Lgim;->b:Laaxu;

    .line 322
    .line 323
    invoke-interface {v4}, Laaxu;->c()Z

    .line 324
    .line 325
    .line 326
    move-result v5

    .line 327
    if-nez v5, :cond_4

    .line 328
    .line 329
    invoke-static {v4}, Laaxe;->E(Laaxu;)Laaxu;

    .line 330
    .line 331
    .line 332
    move-result-object v4

    .line 333
    iput-object v4, v3, Lgim;->b:Laaxu;

    .line 334
    .line 335
    :cond_4
    iget-object v3, v3, Lgim;->b:Laaxu;

    .line 336
    .line 337
    invoke-interface {v3, v2}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 338
    .line 339
    .line 340
    add-int/lit8 v1, v1, 0x1

    .line 341
    .line 342
    goto :goto_3

    .line 343
    :cond_5
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 344
    .line 345
    .line 346
    move-result-object p0

    .line 347
    check-cast p0, Lgim;

    .line 348
    .line 349
    return-object p0

    .line 350
    :pswitch_f
    check-cast p1, Lwyx;

    .line 351
    .line 352
    sget-object p0, Lgii;->a:Lgii;

    .line 353
    .line 354
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 355
    .line 356
    .line 357
    move-result-object p0

    .line 358
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 359
    .line 360
    .line 361
    move-result v2

    .line 362
    :goto_4
    if-ge v1, v2, :cond_7

    .line 363
    .line 364
    invoke-interface {p1, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 365
    .line 366
    .line 367
    move-result-object v3

    .line 368
    check-cast v3, Lgss;

    .line 369
    .line 370
    sget-object v4, Lgih;->a:Lgih;

    .line 371
    .line 372
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 373
    .line 374
    .line 375
    move-result-object v4

    .line 376
    iget-object v5, v3, Lgss;->a:Ljava/lang/String;

    .line 377
    .line 378
    invoke-virtual {v4}, Laawz;->O()V

    .line 379
    .line 380
    .line 381
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 382
    .line 383
    check-cast v6, Lgih;

    .line 384
    .line 385
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 386
    .line 387
    .line 388
    iget v7, v6, Lgih;->b:I

    .line 389
    .line 390
    or-int/lit8 v7, v7, 0x1

    .line 391
    .line 392
    iput v7, v6, Lgih;->b:I

    .line 393
    .line 394
    iput-object v5, v6, Lgih;->c:Ljava/lang/String;

    .line 395
    .line 396
    iget-object v5, v3, Lgss;->b:Ljava/lang/String;

    .line 397
    .line 398
    invoke-virtual {v4}, Laawz;->O()V

    .line 399
    .line 400
    .line 401
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 402
    .line 403
    check-cast v6, Lgih;

    .line 404
    .line 405
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 406
    .line 407
    .line 408
    iget v7, v6, Lgih;->b:I

    .line 409
    .line 410
    or-int/lit8 v7, v7, 0x2

    .line 411
    .line 412
    iput v7, v6, Lgih;->b:I

    .line 413
    .line 414
    iput-object v5, v6, Lgih;->d:Ljava/lang/String;

    .line 415
    .line 416
    iget-wide v5, v3, Lgss;->c:J

    .line 417
    .line 418
    invoke-virtual {v4}, Laawz;->O()V

    .line 419
    .line 420
    .line 421
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 422
    .line 423
    check-cast v7, Lgih;

    .line 424
    .line 425
    iget v8, v7, Lgih;->b:I

    .line 426
    .line 427
    or-int/2addr v8, v0

    .line 428
    iput v8, v7, Lgih;->b:I

    .line 429
    .line 430
    iput-wide v5, v7, Lgih;->e:J

    .line 431
    .line 432
    iget-wide v5, v3, Lgss;->d:J

    .line 433
    .line 434
    invoke-virtual {v4}, Laawz;->O()V

    .line 435
    .line 436
    .line 437
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 438
    .line 439
    check-cast v7, Lgih;

    .line 440
    .line 441
    iget v8, v7, Lgih;->b:I

    .line 442
    .line 443
    or-int/lit8 v8, v8, 0x8

    .line 444
    .line 445
    iput v8, v7, Lgih;->b:I

    .line 446
    .line 447
    iput-wide v5, v7, Lgih;->f:J

    .line 448
    .line 449
    iget v3, v3, Lgss;->e:I

    .line 450
    .line 451
    invoke-virtual {v4}, Laawz;->O()V

    .line 452
    .line 453
    .line 454
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 455
    .line 456
    check-cast v5, Lgih;

    .line 457
    .line 458
    iget v6, v5, Lgih;->b:I

    .line 459
    .line 460
    or-int/lit8 v6, v6, 0x10

    .line 461
    .line 462
    iput v6, v5, Lgih;->b:I

    .line 463
    .line 464
    iput v3, v5, Lgih;->g:I

    .line 465
    .line 466
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 467
    .line 468
    .line 469
    move-result-object v3

    .line 470
    check-cast v3, Lgih;

    .line 471
    .line 472
    invoke-virtual {p0}, Laawz;->O()V

    .line 473
    .line 474
    .line 475
    iget-object v4, p0, Laawz;->b:Laaxe;

    .line 476
    .line 477
    check-cast v4, Lgii;

    .line 478
    .line 479
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 480
    .line 481
    .line 482
    iget-object v5, v4, Lgii;->b:Laaxu;

    .line 483
    .line 484
    invoke-interface {v5}, Laaxu;->c()Z

    .line 485
    .line 486
    .line 487
    move-result v6

    .line 488
    if-nez v6, :cond_6

    .line 489
    .line 490
    invoke-static {v5}, Laaxe;->E(Laaxu;)Laaxu;

    .line 491
    .line 492
    .line 493
    move-result-object v5

    .line 494
    iput-object v5, v4, Lgii;->b:Laaxu;

    .line 495
    .line 496
    :cond_6
    iget-object v4, v4, Lgii;->b:Laaxu;

    .line 497
    .line 498
    invoke-interface {v4, v3}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 499
    .line 500
    .line 501
    add-int/lit8 v1, v1, 0x1

    .line 502
    .line 503
    goto/16 :goto_4

    .line 504
    .line 505
    :cond_7
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 506
    .line 507
    .line 508
    move-result-object p0

    .line 509
    check-cast p0, Lgii;

    .line 510
    .line 511
    return-object p0

    .line 512
    :pswitch_10
    check-cast p1, Lwyx;

    .line 513
    .line 514
    sget-object p0, Lgik;->a:Lgik;

    .line 515
    .line 516
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 517
    .line 518
    .line 519
    move-result-object p0

    .line 520
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 521
    .line 522
    .line 523
    move-result v2

    .line 524
    :goto_5
    if-ge v1, v2, :cond_9

    .line 525
    .line 526
    invoke-interface {p1, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 527
    .line 528
    .line 529
    move-result-object v3

    .line 530
    check-cast v3, Lgsw;

    .line 531
    .line 532
    sget-object v4, Lgij;->a:Lgij;

    .line 533
    .line 534
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 535
    .line 536
    .line 537
    move-result-object v4

    .line 538
    iget-object v5, v3, Lgsw;->a:Ljava/lang/String;

    .line 539
    .line 540
    invoke-virtual {v4}, Laawz;->O()V

    .line 541
    .line 542
    .line 543
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 544
    .line 545
    check-cast v6, Lgij;

    .line 546
    .line 547
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 548
    .line 549
    .line 550
    iget v7, v6, Lgij;->b:I

    .line 551
    .line 552
    or-int/lit8 v7, v7, 0x1

    .line 553
    .line 554
    iput v7, v6, Lgij;->b:I

    .line 555
    .line 556
    iput-object v5, v6, Lgij;->c:Ljava/lang/String;

    .line 557
    .line 558
    iget-wide v5, v3, Lgsw;->b:J

    .line 559
    .line 560
    invoke-virtual {v4}, Laawz;->O()V

    .line 561
    .line 562
    .line 563
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 564
    .line 565
    check-cast v7, Lgij;

    .line 566
    .line 567
    iget v8, v7, Lgij;->b:I

    .line 568
    .line 569
    or-int/lit8 v8, v8, 0x2

    .line 570
    .line 571
    iput v8, v7, Lgij;->b:I

    .line 572
    .line 573
    iput-wide v5, v7, Lgij;->d:J

    .line 574
    .line 575
    iget-wide v5, v3, Lgsw;->c:J

    .line 576
    .line 577
    invoke-virtual {v4}, Laawz;->O()V

    .line 578
    .line 579
    .line 580
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 581
    .line 582
    check-cast v7, Lgij;

    .line 583
    .line 584
    iget v8, v7, Lgij;->b:I

    .line 585
    .line 586
    or-int/2addr v8, v0

    .line 587
    iput v8, v7, Lgij;->b:I

    .line 588
    .line 589
    iput-wide v5, v7, Lgij;->e:J

    .line 590
    .line 591
    iget v3, v3, Lgsw;->d:I

    .line 592
    .line 593
    invoke-virtual {v4}, Laawz;->O()V

    .line 594
    .line 595
    .line 596
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 597
    .line 598
    check-cast v5, Lgij;

    .line 599
    .line 600
    iget v6, v5, Lgij;->b:I

    .line 601
    .line 602
    or-int/lit8 v6, v6, 0x8

    .line 603
    .line 604
    iput v6, v5, Lgij;->b:I

    .line 605
    .line 606
    iput v3, v5, Lgij;->f:I

    .line 607
    .line 608
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 609
    .line 610
    .line 611
    move-result-object v3

    .line 612
    check-cast v3, Lgij;

    .line 613
    .line 614
    invoke-virtual {p0}, Laawz;->O()V

    .line 615
    .line 616
    .line 617
    iget-object v4, p0, Laawz;->b:Laaxe;

    .line 618
    .line 619
    check-cast v4, Lgik;

    .line 620
    .line 621
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 622
    .line 623
    .line 624
    iget-object v5, v4, Lgik;->b:Laaxu;

    .line 625
    .line 626
    invoke-interface {v5}, Laaxu;->c()Z

    .line 627
    .line 628
    .line 629
    move-result v6

    .line 630
    if-nez v6, :cond_8

    .line 631
    .line 632
    invoke-static {v5}, Laaxe;->E(Laaxu;)Laaxu;

    .line 633
    .line 634
    .line 635
    move-result-object v5

    .line 636
    iput-object v5, v4, Lgik;->b:Laaxu;

    .line 637
    .line 638
    :cond_8
    iget-object v4, v4, Lgik;->b:Laaxu;

    .line 639
    .line 640
    invoke-interface {v4, v3}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 641
    .line 642
    .line 643
    add-int/lit8 v1, v1, 0x1

    .line 644
    .line 645
    goto :goto_5

    .line 646
    :cond_9
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 647
    .line 648
    .line 649
    move-result-object p0

    .line 650
    check-cast p0, Lgik;

    .line 651
    .line 652
    goto :goto_6

    .line 653
    :pswitch_11
    check-cast p1, Lbmt;

    .line 654
    .line 655
    sget-object p0, Lgba;->a:Lxin;

    .line 656
    .line 657
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 658
    .line 659
    goto :goto_6

    .line 660
    :pswitch_12
    check-cast p1, Lulj;

    .line 661
    .line 662
    const/4 p0, 0x0

    .line 663
    goto :goto_6

    .line 664
    :pswitch_13
    check-cast p1, Lbmt;

    .line 665
    .line 666
    sget-object p0, Lgba;->a:Lxin;

    .line 667
    .line 668
    sget-object p0, Lzdw;->a:Lzdw;

    .line 669
    .line 670
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 671
    .line 672
    .line 673
    move-result-object p0

    .line 674
    iget-object v0, p1, Lbmt;->a:Ljava/lang/Object;

    .line 675
    .line 676
    check-cast v0, Ljava/lang/String;

    .line 677
    .line 678
    invoke-static {v0}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 679
    .line 680
    .line 681
    move-result-object v0

    .line 682
    invoke-virtual {p0}, Laawz;->O()V

    .line 683
    .line 684
    .line 685
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 686
    .line 687
    check-cast v1, Lzdw;

    .line 688
    .line 689
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 690
    .line 691
    .line 692
    iget v2, v1, Lzdw;->b:I

    .line 693
    .line 694
    or-int/lit8 v2, v2, 0x1

    .line 695
    .line 696
    iput v2, v1, Lzdw;->b:I

    .line 697
    .line 698
    iput-object v0, v1, Lzdw;->c:Ljava/lang/String;

    .line 699
    .line 700
    iget-object p1, p1, Lbmt;->b:Ljava/lang/Object;

    .line 701
    .line 702
    check-cast p1, Ljava/lang/String;

    .line 703
    .line 704
    invoke-virtual {p0}, Laawz;->O()V

    .line 705
    .line 706
    .line 707
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 708
    .line 709
    check-cast v0, Lzdw;

    .line 710
    .line 711
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 712
    .line 713
    .line 714
    iget v1, v0, Lzdw;->b:I

    .line 715
    .line 716
    or-int/lit8 v1, v1, 0x2

    .line 717
    .line 718
    iput v1, v0, Lzdw;->b:I

    .line 719
    .line 720
    iput-object p1, v0, Lzdw;->d:Ljava/lang/String;

    .line 721
    .line 722
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 723
    .line 724
    .line 725
    move-result-object p0

    .line 726
    check-cast p0, Lzdw;

    .line 727
    .line 728
    :goto_6
    return-object p0

    .line 729
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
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
