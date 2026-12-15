.class public final synthetic Limw;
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
    iput p1, p0, Limw;->$cid:I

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
    iget p0, p0, Limw;->$cid:I

    .line 2
    .line 3
    const/16 v0, 0xd

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    packed-switch p0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    move-object v3, p1

    .line 10
    move-object p1, v3

    .line 11
    check-cast p1, Lwyx;

    .line 12
    .line 13
    sget-object p0, Ljhl;->a:Lxhg;

    .line 14
    .line 15
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    new-instance p1, Ljhb;

    .line 20
    .line 21
    invoke-direct {p1, v0}, Ljhb;-><init>(I)V

    .line 22
    .line 23
    .line 24
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 29
    .line 30
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    move-object v1, p0

    .line 35
    check-cast v1, Lwyx;

    .line 36
    .line 37
    return-object v1

    .line 38
    :pswitch_0
    check-cast p1, Lzld;

    .line 39
    .line 40
    iget-object v1, p1, Lzld;->b:Ljava/lang/String;

    .line 41
    .line 42
    return-object v1

    .line 43
    :pswitch_1
    check-cast p1, Lnsv;

    .line 44
    .line 45
    iget-object p0, p1, Lnsv;->b:Lwyx;

    .line 46
    .line 47
    sget-object v0, Ljba;->a:Lomh;

    .line 48
    .line 49
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 50
    .line 51
    .line 52
    move-result p0

    .line 53
    if-eqz p0, :cond_0

    .line 54
    .line 55
    sget-object v1, Lwpr;->a:Lwpr;

    .line 56
    .line 57
    return-object v1

    .line 58
    :cond_0
    invoke-static {p1}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    return-object v1

    .line 63
    :pswitch_2
    check-cast p1, Lwyx;

    .line 64
    .line 65
    sget-object p0, Ljba;->a:Lomh;

    .line 66
    .line 67
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    new-instance p1, Ljae;

    .line 72
    .line 73
    const/16 v0, 0x8

    .line 74
    .line 75
    invoke-direct {p1, v0}, Ljae;-><init>(I)V

    .line 76
    .line 77
    .line 78
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 83
    .line 84
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    check-cast p0, Lwyx;

    .line 89
    .line 90
    sget-object v0, Ljba;->f:Lomh;

    .line 91
    .line 92
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    check-cast v0, Ljava/lang/Boolean;

    .line 97
    .line 98
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 99
    .line 100
    .line 101
    move-result v0

    .line 102
    if-eqz v0, :cond_1

    .line 103
    .line 104
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 105
    .line 106
    .line 107
    move-result-object p0

    .line 108
    invoke-static {}, Lnrp;->f()Lj$/util/stream/Collector;

    .line 109
    .line 110
    .line 111
    move-result-object v0

    .line 112
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    check-cast p0, Lwyx;

    .line 117
    .line 118
    :cond_1
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    sget-object v0, Ljba;->c:Lomh;

    .line 123
    .line 124
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    check-cast v0, Ljava/lang/Long;

    .line 129
    .line 130
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 131
    .line 132
    .line 133
    move-result-wide v0

    .line 134
    invoke-interface {p0, v0, v1}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 135
    .line 136
    .line 137
    move-result-object p0

    .line 138
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    move-result-object p0

    .line 142
    move-object v1, p0

    .line 143
    check-cast v1, Lwyx;

    .line 144
    .line 145
    return-object v1

    .line 146
    :pswitch_3
    check-cast p1, Lwyx;

    .line 147
    .line 148
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 149
    .line 150
    .line 151
    move-result-object p0

    .line 152
    new-instance p1, Liqs;

    .line 153
    .line 154
    const/16 v0, 0x13

    .line 155
    .line 156
    invoke-direct {p1, v0}, Liqs;-><init>(I)V

    .line 157
    .line 158
    .line 159
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 164
    .line 165
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    move-result-object p0

    .line 169
    move-object v1, p0

    .line 170
    check-cast v1, Lwyx;

    .line 171
    .line 172
    return-object v1

    .line 173
    :pswitch_4
    check-cast p1, Lwyx;

    .line 174
    .line 175
    sget p0, Lizp;->b:I

    .line 176
    .line 177
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 178
    .line 179
    .line 180
    move-result-object p0

    .line 181
    new-instance p1, Liqs;

    .line 182
    .line 183
    const/16 v0, 0x12

    .line 184
    .line 185
    invoke-direct {p1, v0}, Liqs;-><init>(I)V

    .line 186
    .line 187
    .line 188
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 189
    .line 190
    .line 191
    move-result-object p0

    .line 192
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 193
    .line 194
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object p0

    .line 198
    move-object v1, p0

    .line 199
    check-cast v1, Lwyx;

    .line 200
    .line 201
    return-object v1

    .line 202
    :pswitch_5
    check-cast p1, Ljava/lang/String;

    .line 203
    .line 204
    new-instance p0, Lozj;

    .line 205
    .line 206
    invoke-direct {p0}, Lozj;-><init>()V

    .line 207
    .line 208
    .line 209
    sget-object v0, Lozl;->g:Lozl;

    .line 210
    .line 211
    iput-object v0, p0, Lozj;->e:Lozl;

    .line 212
    .line 213
    const-string v0, "6"

    .line 214
    .line 215
    iput-object v0, p0, Lozj;->d:Ljava/lang/CharSequence;

    .line 216
    .line 217
    iput-object p1, p0, Lozj;->a:Ljava/lang/CharSequence;

    .line 218
    .line 219
    invoke-virtual {p0}, Lozj;->a()Lozm;

    .line 220
    .line 221
    .line 222
    move-result-object v1

    .line 223
    return-object v1

    .line 224
    :pswitch_6
    check-cast p1, Ljava/util/List;

    .line 225
    .line 226
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 227
    .line 228
    .line 229
    move-result-object p0

    .line 230
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 231
    .line 232
    .line 233
    move-result v0

    .line 234
    if-eqz v0, :cond_2

    .line 235
    .line 236
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 237
    .line 238
    .line 239
    move-result-object v0

    .line 240
    move-object v1, v0

    .line 241
    check-cast v1, Losd;

    .line 242
    .line 243
    invoke-virtual {v1}, Losd;->a()Z

    .line 244
    .line 245
    .line 246
    move-result v0

    .line 247
    if-eqz v0, :cond_6

    .line 248
    .line 249
    goto :goto_0

    .line 250
    :cond_2
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 251
    .line 252
    .line 253
    move-result-object p0

    .line 254
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 255
    .line 256
    .line 257
    move-result p1

    .line 258
    if-eqz p1, :cond_3

    .line 259
    .line 260
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 261
    .line 262
    .line 263
    move-result-object p1

    .line 264
    move-object v1, p1

    .line 265
    check-cast v1, Losd;

    .line 266
    .line 267
    invoke-virtual {v1}, Losd;->b()Z

    .line 268
    .line 269
    .line 270
    move-result p1

    .line 271
    if-eqz p1, :cond_6

    .line 272
    .line 273
    goto :goto_1

    .line 274
    :cond_3
    sget-object v1, Losd;->b:Losd;

    .line 275
    .line 276
    return-object v1

    .line 277
    :pswitch_7
    check-cast p1, Ljava/lang/Throwable;

    .line 278
    .line 279
    sget-object p0, Lacdg;->k:Lacdg;

    .line 280
    .line 281
    const-string v0, "Failed to set user emoji preference for concept."

    .line 282
    .line 283
    invoke-virtual {p0, v0}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 284
    .line 285
    .line 286
    move-result-object p0

    .line 287
    invoke-virtual {p0, p1}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 288
    .line 289
    .line 290
    move-result-object p0

    .line 291
    new-instance p1, Lacdj;

    .line 292
    .line 293
    invoke-direct {p1, p0, v1}, Lacdj;-><init>(Lacdg;Lacca;)V

    .line 294
    .line 295
    .line 296
    throw p1

    .line 297
    :pswitch_8
    check-cast p1, Ljava/lang/Void;

    .line 298
    .line 299
    sget-object v1, Laawr;->a:Laawr;

    .line 300
    .line 301
    return-object v1

    .line 302
    :pswitch_9
    check-cast p1, Ljava/lang/Throwable;

    .line 303
    .line 304
    sget-object p0, Lacdg;->k:Lacdg;

    .line 305
    .line 306
    const-string v0, "Failed to search emoji."

    .line 307
    .line 308
    invoke-virtual {p0, v0}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 309
    .line 310
    .line 311
    move-result-object p0

    .line 312
    invoke-virtual {p0, p1}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 313
    .line 314
    .line 315
    move-result-object p0

    .line 316
    new-instance p1, Lacdj;

    .line 317
    .line 318
    invoke-direct {p1, p0, v1}, Lacdj;-><init>(Lacdg;Lacca;)V

    .line 319
    .line 320
    .line 321
    throw p1

    .line 322
    :pswitch_a
    check-cast p1, Lzjg;

    .line 323
    .line 324
    sget-object p0, Lkzj;->a:Lkzj;

    .line 325
    .line 326
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 327
    .line 328
    .line 329
    move-result-object p0

    .line 330
    iget-object p1, p1, Lzjg;->b:Laaxu;

    .line 331
    .line 332
    invoke-virtual {p0, p1}, Laawz;->ao(Ljava/lang/Iterable;)V

    .line 333
    .line 334
    .line 335
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 336
    .line 337
    .line 338
    move-result-object p0

    .line 339
    move-object v1, p0

    .line 340
    check-cast v1, Lkzj;

    .line 341
    .line 342
    return-object v1

    .line 343
    :pswitch_b
    check-cast p1, Ljava/lang/Throwable;

    .line 344
    .line 345
    sget-object p0, Lacdg;->k:Lacdg;

    .line 346
    .line 347
    const-string v0, "Failed to get concept emojis."

    .line 348
    .line 349
    invoke-virtual {p0, v0}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 350
    .line 351
    .line 352
    move-result-object p0

    .line 353
    invoke-virtual {p0, p1}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 354
    .line 355
    .line 356
    move-result-object p0

    .line 357
    new-instance p1, Lacdj;

    .line 358
    .line 359
    invoke-direct {p1, p0, v1}, Lacdj;-><init>(Lacdg;Lacca;)V

    .line 360
    .line 361
    .line 362
    throw p1

    .line 363
    :pswitch_c
    check-cast p1, Lzjg;

    .line 364
    .line 365
    sget-object p0, Lkxu;->a:Lkxu;

    .line 366
    .line 367
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 368
    .line 369
    .line 370
    move-result-object p0

    .line 371
    iget-object p1, p1, Lzjg;->b:Laaxu;

    .line 372
    .line 373
    invoke-virtual {p0, p1}, Laawz;->ag(Ljava/lang/Iterable;)V

    .line 374
    .line 375
    .line 376
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 377
    .line 378
    .line 379
    move-result-object p0

    .line 380
    move-object v1, p0

    .line 381
    check-cast v1, Lkxu;

    .line 382
    .line 383
    return-object v1

    .line 384
    :pswitch_d
    check-cast p1, Ljava/lang/Throwable;

    .line 385
    .line 386
    sget-object p0, Lacdg;->k:Lacdg;

    .line 387
    .line 388
    const-string v0, "Failed to get emoji predictions."

    .line 389
    .line 390
    invoke-virtual {p0, v0}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 391
    .line 392
    .line 393
    move-result-object p0

    .line 394
    invoke-virtual {p0, p1}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 395
    .line 396
    .line 397
    move-result-object p0

    .line 398
    new-instance p1, Lacdj;

    .line 399
    .line 400
    invoke-direct {p1, p0, v1}, Lacdj;-><init>(Lacdg;Lacca;)V

    .line 401
    .line 402
    .line 403
    throw p1

    .line 404
    :pswitch_e
    check-cast p1, Lzji;

    .line 405
    .line 406
    sget-object p0, Lkze;->a:Lkze;

    .line 407
    .line 408
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 409
    .line 410
    .line 411
    move-result-object p0

    .line 412
    iget-object p1, p1, Lzji;->b:Laaxu;

    .line 413
    .line 414
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 415
    .line 416
    .line 417
    move-result-object p1

    .line 418
    new-instance v1, Liqs;

    .line 419
    .line 420
    invoke-direct {v1, v0}, Liqs;-><init>(I)V

    .line 421
    .line 422
    .line 423
    invoke-interface {p1, v1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 424
    .line 425
    .line 426
    move-result-object p1

    .line 427
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 428
    .line 429
    .line 430
    new-instance v0, Lirf;

    .line 431
    .line 432
    const/4 v1, 0x5

    .line 433
    invoke-direct {v0, p0, v1}, Lirf;-><init>(Ljava/lang/Object;I)V

    .line 434
    .line 435
    .line 436
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->forEach(Ljava/util/function/Consumer;)V

    .line 437
    .line 438
    .line 439
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 440
    .line 441
    .line 442
    move-result-object p0

    .line 443
    move-object v1, p0

    .line 444
    check-cast v1, Lkze;

    .line 445
    .line 446
    return-object v1

    .line 447
    :pswitch_f
    check-cast p1, Lskw;

    .line 448
    .line 449
    iget-object v1, p1, Lskw;->n:Ljava/lang/String;

    .line 450
    .line 451
    return-object v1

    .line 452
    :pswitch_10
    check-cast p1, Lwyx;

    .line 453
    .line 454
    sget-object p0, Liow;->a:Lxhg;

    .line 455
    .line 456
    const-string p0, "extractText"

    .line 457
    .line 458
    const-string v0, "com/google/android/apps/inputmethod/libs/news3/recognition/p13n/ContactPhoneP13nSkill"

    .line 459
    .line 460
    const-string v1, ""

    .line 461
    .line 462
    const-string v2, "ContactPhoneP13nSkill.java"

    .line 463
    .line 464
    if-eqz p1, :cond_5

    .line 465
    .line 466
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 467
    .line 468
    .line 469
    move-result v3

    .line 470
    if-nez v3, :cond_5

    .line 471
    .line 472
    const/4 v3, 0x0

    .line 473
    invoke-virtual {p1, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 474
    .line 475
    .line 476
    move-result-object p1

    .line 477
    check-cast p1, Lovv;

    .line 478
    .line 479
    iget-object v3, p1, Lovv;->h:Lovw;

    .line 480
    .line 481
    sget-object v4, Lovw;->a:Lovw;

    .line 482
    .line 483
    if-eq v3, v4, :cond_4

    .line 484
    .line 485
    sget-object p1, Liow;->a:Lxhg;

    .line 486
    .line 487
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 488
    .line 489
    .line 490
    move-result-object p1

    .line 491
    check-cast p1, Lxhd;

    .line 492
    .line 493
    const/16 v4, 0x9c

    .line 494
    .line 495
    invoke-interface {p1, v0, p0, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 496
    .line 497
    .line 498
    move-result-object p0

    .line 499
    check-cast p0, Lxhd;

    .line 500
    .line 501
    const-string p1, "Private Inference returned error code: %s [news3]"

    .line 502
    .line 503
    invoke-interface {p0, p1, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 504
    .line 505
    .line 506
    goto :goto_2

    .line 507
    :cond_4
    iget-object p0, p1, Lovv;->b:Ljava/lang/String;

    .line 508
    .line 509
    if-eqz p0, :cond_6

    .line 510
    .line 511
    move-object v1, p0

    .line 512
    goto :goto_2

    .line 513
    :cond_5
    sget-object p1, Liow;->a:Lxhg;

    .line 514
    .line 515
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 516
    .line 517
    .line 518
    move-result-object p1

    .line 519
    check-cast p1, Lxhd;

    .line 520
    .line 521
    const/16 v3, 0x97

    .line 522
    .line 523
    invoke-interface {p1, v0, p0, v3, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 524
    .line 525
    .line 526
    move-result-object p0

    .line 527
    check-cast p0, Lxhd;

    .line 528
    .line 529
    const-string p1, "Private Inference returned empty response list [news3]"

    .line 530
    .line 531
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 532
    .line 533
    .line 534
    goto :goto_2

    .line 535
    :pswitch_11
    sget-object p0, Liny;->a:Lxhg;

    .line 536
    .line 537
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 538
    .line 539
    .line 540
    move-result-object v2

    .line 541
    const/16 v7, 0x2f9

    .line 542
    .line 543
    const-string v8, "NetworkSpeechRecognizer.java"

    .line 544
    .line 545
    const-string v4, "Failed to get latest text, sending EOD only [news3]"

    .line 546
    .line 547
    const-string v5, "com/google/android/apps/inputmethod/libs/news3/recognition/NetworkSpeechRecognizer"

    .line 548
    .line 549
    const-string v6, "sendFinalS3Requests"

    .line 550
    .line 551
    move-object v3, p1

    .line 552
    invoke-static/range {v2 .. v8}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 553
    .line 554
    .line 555
    goto :goto_2

    .line 556
    :pswitch_12
    move-object v3, p1

    .line 557
    move-object p1, v3

    .line 558
    check-cast p1, Lmlg;

    .line 559
    .line 560
    iget-object v1, p1, Lmlg;->b:Lmlr;

    .line 561
    .line 562
    if-nez v1, :cond_6

    .line 563
    .line 564
    sget-object v1, Lmlr;->a:Lmlr;

    .line 565
    .line 566
    goto :goto_2

    .line 567
    :pswitch_13
    move-object v3, p1

    .line 568
    move-object p1, v3

    .line 569
    check-cast p1, Lmlr;

    .line 570
    .line 571
    iget p0, p1, Lmlr;->c:I

    .line 572
    .line 573
    invoke-static {p0}, Lmlp;->b(I)Lmlp;

    .line 574
    .line 575
    .line 576
    move-result-object v1

    .line 577
    if-nez v1, :cond_6

    .line 578
    .line 579
    sget-object v1, Lmlp;->a:Lmlp;

    .line 580
    .line 581
    :cond_6
    :goto_2
    return-object v1

    .line 582
    nop

    .line 583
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
