.class public final Lagm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/Comparator;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lagm;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final compare(Ljava/lang/Object;Ljava/lang/Object;)I
    .locals 4

    .line 1
    iget p0, p0, Lagm;->$cid:I

    .line 2
    .line 3
    packed-switch p0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    check-cast p1, Ljava/util/Map$Entry;

    .line 7
    .line 8
    check-cast p2, Ljava/util/Map$Entry;

    .line 9
    .line 10
    sget-object p0, Lhaa;->a:Lhaa;

    .line 11
    .line 12
    invoke-interface {p1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    check-cast p0, Ljava/lang/String;

    .line 17
    .line 18
    invoke-interface {p2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    check-cast p1, Ljava/lang/String;

    .line 23
    .line 24
    invoke-virtual {p0, p1}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    return p0

    .line 29
    :pswitch_0
    check-cast p1, Ljava/util/Locale;

    .line 30
    .line 31
    check-cast p2, Ljava/util/Locale;

    .line 32
    .line 33
    sget-object p0, Lgfg;->a:Lgcg;

    .line 34
    .line 35
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    invoke-virtual {p0, p1}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    .line 44
    .line 45
    .line 46
    move-result p0

    .line 47
    return p0

    .line 48
    :pswitch_1
    check-cast p1, Lulo;

    .line 49
    .line 50
    check-cast p2, Lulo;

    .line 51
    .line 52
    sget-object p0, Lgaf;->a:Lxhg;

    .line 53
    .line 54
    invoke-virtual {p1}, Lulo;->o()Lukd;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    invoke-virtual {p2}, Lulo;->o()Lukd;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    invoke-virtual {p0, p1}, Lukd;->c(Lukd;)I

    .line 63
    .line 64
    .line 65
    move-result p0

    .line 66
    return p0

    .line 67
    :pswitch_2
    check-cast p1, Lfqz;

    .line 68
    .line 69
    check-cast p2, Lfqz;

    .line 70
    .line 71
    iget-object p0, p2, Lfqz;->e:Lj$/time/Instant;

    .line 72
    .line 73
    iget-object p1, p1, Lfqz;->e:Lj$/time/Instant;

    .line 74
    .line 75
    invoke-virtual {p0, p1}, Lj$/time/Instant;->compareTo(Lj$/time/Instant;)I

    .line 76
    .line 77
    .line 78
    move-result p0

    .line 79
    return p0

    .line 80
    :pswitch_3
    check-cast p1, Loje;

    .line 81
    .line 82
    check-cast p2, Loje;

    .line 83
    .line 84
    sget p0, Lfrk;->c:I

    .line 85
    .line 86
    iget p0, p1, Loje;->c:I

    .line 87
    .line 88
    iget v0, p2, Loje;->c:I

    .line 89
    .line 90
    sget-object v1, Lwwy;->b:Lwwy;

    .line 91
    .line 92
    invoke-virtual {v1, p0, v0}, Lwwy;->b(II)Lwwy;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    iget-object v0, p2, Loje;->a:Ljava/lang/String;

    .line 97
    .line 98
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 99
    .line 100
    .line 101
    move-result v0

    .line 102
    iget-object v1, p1, Loje;->a:Ljava/lang/String;

    .line 103
    .line 104
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 105
    .line 106
    .line 107
    move-result v1

    .line 108
    invoke-virtual {p0, v0, v1}, Lwwy;->b(II)Lwwy;

    .line 109
    .line 110
    .line 111
    move-result-object p0

    .line 112
    iget p1, p1, Loje;->b:I

    .line 113
    .line 114
    iget p2, p2, Loje;->b:I

    .line 115
    .line 116
    invoke-virtual {p0, p1, p2}, Lwwy;->b(II)Lwwy;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    invoke-virtual {p0}, Lwwy;->a()I

    .line 121
    .line 122
    .line 123
    move-result p0

    .line 124
    return p0

    .line 125
    :pswitch_4
    check-cast p1, Ljava/lang/Integer;

    .line 126
    .line 127
    check-cast p2, Ljava/lang/Integer;

    .line 128
    .line 129
    invoke-virtual {p1, p2}, Ljava/lang/Integer;->compareTo(Ljava/lang/Integer;)I

    .line 130
    .line 131
    .line 132
    move-result p0

    .line 133
    return p0

    .line 134
    :pswitch_5
    check-cast p1, Lfhe;

    .line 135
    .line 136
    check-cast p2, Lfhe;

    .line 137
    .line 138
    sget-object p0, Lfhg;->a:Landroid/icu/text/BreakIterator;

    .line 139
    .line 140
    iget p0, p1, Lfhe;->a:I

    .line 141
    .line 142
    iget p1, p2, Lfhe;->a:I

    .line 143
    .line 144
    invoke-static {p0, p1}, Ljava/lang/Integer;->compare(II)I

    .line 145
    .line 146
    .line 147
    move-result p0

    .line 148
    return p0

    .line 149
    :pswitch_6
    check-cast p1, Lcki;

    .line 150
    .line 151
    iget-object p0, p1, Lcki;->a:Ljava/lang/String;

    .line 152
    .line 153
    check-cast p2, Lcki;

    .line 154
    .line 155
    iget-object p1, p2, Lcki;->a:Ljava/lang/String;

    .line 156
    .line 157
    invoke-static {p0, p1}, Lzws;->K(Ljava/lang/Comparable;Ljava/lang/Comparable;)I

    .line 158
    .line 159
    .line 160
    move-result p0

    .line 161
    return p0

    .line 162
    :pswitch_7
    check-cast p1, Lckg;

    .line 163
    .line 164
    iget-object p0, p1, Lckg;->a:Ljava/lang/String;

    .line 165
    .line 166
    check-cast p2, Lckg;

    .line 167
    .line 168
    iget-object p1, p2, Lckg;->a:Ljava/lang/String;

    .line 169
    .line 170
    invoke-static {p0, p1}, Lzws;->K(Ljava/lang/Comparable;Ljava/lang/Comparable;)I

    .line 171
    .line 172
    .line 173
    move-result p0

    .line 174
    return p0

    .line 175
    :pswitch_8
    check-cast p1, Ljava/util/Map$Entry;

    .line 176
    .line 177
    invoke-interface {p1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 178
    .line 179
    .line 180
    move-result-object p0

    .line 181
    check-cast p0, Ljava/lang/Integer;

    .line 182
    .line 183
    check-cast p2, Ljava/util/Map$Entry;

    .line 184
    .line 185
    invoke-interface {p2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    move-result-object p1

    .line 189
    check-cast p1, Ljava/lang/Integer;

    .line 190
    .line 191
    invoke-static {p0, p1}, Lzws;->K(Ljava/lang/Comparable;Ljava/lang/Comparable;)I

    .line 192
    .line 193
    .line 194
    move-result p0

    .line 195
    return p0

    .line 196
    :pswitch_9
    check-cast p1, Ljava/util/Map$Entry;

    .line 197
    .line 198
    invoke-interface {p1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    move-result-object p0

    .line 202
    check-cast p0, Ljava/lang/Integer;

    .line 203
    .line 204
    check-cast p2, Ljava/util/Map$Entry;

    .line 205
    .line 206
    invoke-interface {p2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 207
    .line 208
    .line 209
    move-result-object p1

    .line 210
    check-cast p1, Ljava/lang/Integer;

    .line 211
    .line 212
    invoke-static {p0, p1}, Lzws;->K(Ljava/lang/Comparable;Ljava/lang/Comparable;)I

    .line 213
    .line 214
    .line 215
    move-result p0

    .line 216
    return p0

    .line 217
    :pswitch_a
    check-cast p1, Lcat;

    .line 218
    .line 219
    iget p0, p1, Lcat;->a:F

    .line 220
    .line 221
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 222
    .line 223
    .line 224
    move-result-object p0

    .line 225
    check-cast p2, Lcat;

    .line 226
    .line 227
    iget p1, p2, Lcat;->a:F

    .line 228
    .line 229
    invoke-static {p1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 230
    .line 231
    .line 232
    move-result-object p1

    .line 233
    invoke-static {p0, p1}, Lzws;->K(Ljava/lang/Comparable;Ljava/lang/Comparable;)I

    .line 234
    .line 235
    .line 236
    move-result p0

    .line 237
    return p0

    .line 238
    :pswitch_b
    check-cast p1, Lbmp;

    .line 239
    .line 240
    check-cast p2, Lbmp;

    .line 241
    .line 242
    iget p0, p1, Lbmp;->a:I

    .line 243
    .line 244
    iget v0, p2, Lbmp;->a:I

    .line 245
    .line 246
    if-ge p0, v0, :cond_0

    .line 247
    .line 248
    const/4 p0, -0x1

    .line 249
    return p0

    .line 250
    :cond_0
    if-le p0, v0, :cond_1

    .line 251
    .line 252
    const/4 p0, 0x1

    .line 253
    return p0

    .line 254
    :cond_1
    iget p0, p2, Lbmp;->b:I

    .line 255
    .line 256
    iget p1, p1, Lbmp;->b:I

    .line 257
    .line 258
    invoke-static {p0, p1}, Ljava/lang/Integer;->compare(II)I

    .line 259
    .line 260
    .line 261
    move-result p0

    .line 262
    return p0

    .line 263
    :pswitch_c
    check-cast p1, [B

    .line 264
    .line 265
    check-cast p2, [B

    .line 266
    .line 267
    sget p0, Lblz;->a:I

    .line 268
    .line 269
    array-length p0, p1

    .line 270
    array-length v0, p2

    .line 271
    if-eq p0, v0, :cond_2

    .line 272
    .line 273
    sub-int/2addr p0, v0

    .line 274
    return p0

    .line 275
    :cond_2
    const/4 v0, 0x0

    .line 276
    move v1, v0

    .line 277
    :goto_0
    if-ge v1, p0, :cond_4

    .line 278
    .line 279
    aget-byte v2, p1, v1

    .line 280
    .line 281
    aget-byte v3, p2, v1

    .line 282
    .line 283
    if-eq v2, v3, :cond_3

    .line 284
    .line 285
    sub-int p0, v2, v3

    .line 286
    .line 287
    return p0

    .line 288
    :cond_3
    add-int/lit8 v1, v1, 0x1

    .line 289
    .line 290
    goto :goto_0

    .line 291
    :cond_4
    move p0, v0

    .line 292
    return p0

    .line 293
    :pswitch_d
    check-cast p1, Layf;

    .line 294
    .line 295
    iget-object p0, p1, Layf;->a:Laks;

    .line 296
    .line 297
    invoke-interface {p0}, Laks;->a()F

    .line 298
    .line 299
    .line 300
    move-result p0

    .line 301
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 302
    .line 303
    .line 304
    move-result-object p0

    .line 305
    check-cast p2, Layf;

    .line 306
    .line 307
    iget-object p1, p2, Layf;->a:Laks;

    .line 308
    .line 309
    invoke-interface {p1}, Laks;->a()F

    .line 310
    .line 311
    .line 312
    move-result p1

    .line 313
    invoke-static {p1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 314
    .line 315
    .line 316
    move-result-object p1

    .line 317
    invoke-static {p0, p1}, Lzws;->K(Ljava/lang/Comparable;Ljava/lang/Comparable;)I

    .line 318
    .line 319
    .line 320
    move-result p0

    .line 321
    return p0

    .line 322
    :pswitch_e
    check-cast p1, Lass;

    .line 323
    .line 324
    iget-object p0, p1, Lass;->a:Lard;

    .line 325
    .line 326
    check-cast p2, Lass;

    .line 327
    .line 328
    invoke-static {p0}, Lmqe;->a(Lard;)I

    .line 329
    .line 330
    .line 331
    move-result p0

    .line 332
    iget-object p1, p2, Lass;->a:Lard;

    .line 333
    .line 334
    invoke-static {p1}, Lmqe;->a(Lard;)I

    .line 335
    .line 336
    .line 337
    move-result p1

    .line 338
    sub-int/2addr p0, p1

    .line 339
    return p0

    .line 340
    :pswitch_f
    check-cast p1, Laqw;

    .line 341
    .line 342
    check-cast p2, Laqw;

    .line 343
    .line 344
    sget-object p0, Lasc;->b:Lasc;

    .line 345
    .line 346
    iget-object p0, p1, Laqw;->a:Ljava/lang/String;

    .line 347
    .line 348
    iget-object p1, p2, Laqw;->a:Ljava/lang/String;

    .line 349
    .line 350
    invoke-virtual {p0, p1}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    .line 351
    .line 352
    .line 353
    move-result p0

    .line 354
    return p0

    .line 355
    :pswitch_10
    check-cast p1, Lzt;

    .line 356
    .line 357
    iget-object p0, p1, Lzt;->b:Ljava/util/List;

    .line 358
    .line 359
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 360
    .line 361
    .line 362
    move-result-object p0

    .line 363
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 364
    .line 365
    .line 366
    move-result p1

    .line 367
    if-eqz p1, :cond_9

    .line 368
    .line 369
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 370
    .line 371
    .line 372
    move-result-object p1

    .line 373
    check-cast p1, Laig;

    .line 374
    .line 375
    iget p1, p1, Laig;->c:I

    .line 376
    .line 377
    sget-object v0, Laih;->g:Ljava/util/List;

    .line 378
    .line 379
    new-instance v1, Labk;

    .line 380
    .line 381
    invoke-direct {v1, p1}, Labk;-><init>(I)V

    .line 382
    .line 383
    .line 384
    invoke-interface {v0, v1}, Ljava/util/List;->indexOf(Ljava/lang/Object;)I

    .line 385
    .line 386
    .line 387
    move-result p1

    .line 388
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 389
    .line 390
    .line 391
    move-result-object p1

    .line 392
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 393
    .line 394
    .line 395
    move-result v1

    .line 396
    if-eqz v1, :cond_6

    .line 397
    .line 398
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 399
    .line 400
    .line 401
    move-result-object v1

    .line 402
    check-cast v1, Laig;

    .line 403
    .line 404
    iget v1, v1, Laig;->c:I

    .line 405
    .line 406
    new-instance v2, Labk;

    .line 407
    .line 408
    invoke-direct {v2, v1}, Labk;-><init>(I)V

    .line 409
    .line 410
    .line 411
    invoke-interface {v0, v2}, Ljava/util/List;->indexOf(Ljava/lang/Object;)I

    .line 412
    .line 413
    .line 414
    move-result v1

    .line 415
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 416
    .line 417
    .line 418
    move-result-object v1

    .line 419
    invoke-interface {p1, v1}, Ljava/lang/Comparable;->compareTo(Ljava/lang/Object;)I

    .line 420
    .line 421
    .line 422
    move-result v2

    .line 423
    if-gez v2, :cond_5

    .line 424
    .line 425
    move-object p1, v1

    .line 426
    :cond_5
    goto :goto_1

    .line 427
    :cond_6
    check-cast p2, Lzt;

    .line 428
    .line 429
    iget-object p0, p2, Lzt;->b:Ljava/util/List;

    .line 430
    .line 431
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 432
    .line 433
    .line 434
    move-result-object p0

    .line 435
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 436
    .line 437
    .line 438
    move-result p2

    .line 439
    if-eqz p2, :cond_9

    .line 440
    .line 441
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 442
    .line 443
    .line 444
    move-result-object p2

    .line 445
    check-cast p2, Laig;

    .line 446
    .line 447
    iget p2, p2, Laig;->c:I

    .line 448
    .line 449
    new-instance v1, Labk;

    .line 450
    .line 451
    invoke-direct {v1, p2}, Labk;-><init>(I)V

    .line 452
    .line 453
    .line 454
    invoke-interface {v0, v1}, Ljava/util/List;->indexOf(Ljava/lang/Object;)I

    .line 455
    .line 456
    .line 457
    move-result p2

    .line 458
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 459
    .line 460
    .line 461
    move-result-object p2

    .line 462
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 463
    .line 464
    .line 465
    move-result v1

    .line 466
    if-eqz v1, :cond_8

    .line 467
    .line 468
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 469
    .line 470
    .line 471
    move-result-object v1

    .line 472
    check-cast v1, Laig;

    .line 473
    .line 474
    iget v1, v1, Laig;->c:I

    .line 475
    .line 476
    new-instance v2, Labk;

    .line 477
    .line 478
    invoke-direct {v2, v1}, Labk;-><init>(I)V

    .line 479
    .line 480
    .line 481
    invoke-interface {v0, v2}, Ljava/util/List;->indexOf(Ljava/lang/Object;)I

    .line 482
    .line 483
    .line 484
    move-result v1

    .line 485
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 486
    .line 487
    .line 488
    move-result-object v1

    .line 489
    invoke-interface {p2, v1}, Ljava/lang/Comparable;->compareTo(Ljava/lang/Object;)I

    .line 490
    .line 491
    .line 492
    move-result v2

    .line 493
    if-gez v2, :cond_7

    .line 494
    .line 495
    move-object p2, v1

    .line 496
    :cond_7
    goto :goto_2

    .line 497
    :cond_8
    invoke-static {p1, p2}, Lzws;->K(Ljava/lang/Comparable;Ljava/lang/Comparable;)I

    .line 498
    .line 499
    .line 500
    move-result p0

    .line 501
    return p0

    .line 502
    :cond_9
    new-instance p0, Ljava/util/NoSuchElementException;

    .line 503
    .line 504
    invoke-direct {p0}, Ljava/util/NoSuchElementException;-><init>()V

    .line 505
    .line 506
    .line 507
    throw p0

    .line 508
    :pswitch_11
    check-cast p1, Lzt;

    .line 509
    .line 510
    iget-object p0, p1, Lzt;->b:Ljava/util/List;

    .line 511
    .line 512
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 513
    .line 514
    .line 515
    move-result-object p0

    .line 516
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 517
    .line 518
    .line 519
    move-result p1

    .line 520
    if-eqz p1, :cond_e

    .line 521
    .line 522
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 523
    .line 524
    .line 525
    move-result-object p1

    .line 526
    check-cast p1, Laig;

    .line 527
    .line 528
    iget-object p1, p1, Laig;->i:Laaw;

    .line 529
    .line 530
    sget-object v0, Laih;->f:Ljava/util/List;

    .line 531
    .line 532
    invoke-static {v0, p1}, Lzws;->aI(Ljava/util/List;Ljava/lang/Object;)I

    .line 533
    .line 534
    .line 535
    move-result p1

    .line 536
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 537
    .line 538
    .line 539
    move-result-object p1

    .line 540
    :goto_3
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 541
    .line 542
    .line 543
    move-result v1

    .line 544
    if-eqz v1, :cond_b

    .line 545
    .line 546
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 547
    .line 548
    .line 549
    move-result-object v1

    .line 550
    check-cast v1, Laig;

    .line 551
    .line 552
    iget-object v1, v1, Laig;->i:Laaw;

    .line 553
    .line 554
    invoke-static {v0, v1}, Lzws;->aI(Ljava/util/List;Ljava/lang/Object;)I

    .line 555
    .line 556
    .line 557
    move-result v1

    .line 558
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 559
    .line 560
    .line 561
    move-result-object v1

    .line 562
    invoke-interface {p1, v1}, Ljava/lang/Comparable;->compareTo(Ljava/lang/Object;)I

    .line 563
    .line 564
    .line 565
    move-result v2

    .line 566
    if-gez v2, :cond_a

    .line 567
    .line 568
    move-object p1, v1

    .line 569
    :cond_a
    goto :goto_3

    .line 570
    :cond_b
    check-cast p2, Lzt;

    .line 571
    .line 572
    iget-object p0, p2, Lzt;->b:Ljava/util/List;

    .line 573
    .line 574
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 575
    .line 576
    .line 577
    move-result-object p0

    .line 578
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 579
    .line 580
    .line 581
    move-result p2

    .line 582
    if-eqz p2, :cond_e

    .line 583
    .line 584
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 585
    .line 586
    .line 587
    move-result-object p2

    .line 588
    check-cast p2, Laig;

    .line 589
    .line 590
    iget-object p2, p2, Laig;->i:Laaw;

    .line 591
    .line 592
    invoke-static {v0, p2}, Lzws;->aI(Ljava/util/List;Ljava/lang/Object;)I

    .line 593
    .line 594
    .line 595
    move-result p2

    .line 596
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 597
    .line 598
    .line 599
    move-result-object p2

    .line 600
    :goto_4
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 601
    .line 602
    .line 603
    move-result v1

    .line 604
    if-eqz v1, :cond_d

    .line 605
    .line 606
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 607
    .line 608
    .line 609
    move-result-object v1

    .line 610
    check-cast v1, Laig;

    .line 611
    .line 612
    iget-object v1, v1, Laig;->i:Laaw;

    .line 613
    .line 614
    invoke-static {v0, v1}, Lzws;->aI(Ljava/util/List;Ljava/lang/Object;)I

    .line 615
    .line 616
    .line 617
    move-result v1

    .line 618
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 619
    .line 620
    .line 621
    move-result-object v1

    .line 622
    invoke-interface {p2, v1}, Ljava/lang/Comparable;->compareTo(Ljava/lang/Object;)I

    .line 623
    .line 624
    .line 625
    move-result v2

    .line 626
    if-gez v2, :cond_c

    .line 627
    .line 628
    move-object p2, v1

    .line 629
    :cond_c
    goto :goto_4

    .line 630
    :cond_d
    invoke-static {p1, p2}, Lzws;->K(Ljava/lang/Comparable;Ljava/lang/Comparable;)I

    .line 631
    .line 632
    .line 633
    move-result p0

    .line 634
    goto :goto_5

    .line 635
    :cond_e
    new-instance p0, Ljava/util/NoSuchElementException;

    .line 636
    .line 637
    invoke-direct {p0}, Ljava/util/NoSuchElementException;-><init>()V

    .line 638
    .line 639
    .line 640
    throw p0

    .line 641
    :pswitch_12
    check-cast p1, Landroid/util/Size;

    .line 642
    .line 643
    invoke-virtual {p1}, Landroid/util/Size;->getWidth()I

    .line 644
    .line 645
    .line 646
    move-result p0

    .line 647
    int-to-long v0, p0

    .line 648
    invoke-virtual {p1}, Landroid/util/Size;->getHeight()I

    .line 649
    .line 650
    .line 651
    move-result p0

    .line 652
    int-to-long p0, p0

    .line 653
    mul-long/2addr v0, p0

    .line 654
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 655
    .line 656
    .line 657
    move-result-object p0

    .line 658
    check-cast p2, Landroid/util/Size;

    .line 659
    .line 660
    invoke-virtual {p2}, Landroid/util/Size;->getWidth()I

    .line 661
    .line 662
    .line 663
    move-result p1

    .line 664
    int-to-long v0, p1

    .line 665
    invoke-virtual {p2}, Landroid/util/Size;->getHeight()I

    .line 666
    .line 667
    .line 668
    move-result p1

    .line 669
    int-to-long p1, p1

    .line 670
    mul-long/2addr v0, p1

    .line 671
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 672
    .line 673
    .line 674
    move-result-object p1

    .line 675
    invoke-static {p0, p1}, Lzws;->K(Ljava/lang/Comparable;Ljava/lang/Comparable;)I

    .line 676
    .line 677
    .line 678
    move-result p0

    .line 679
    goto :goto_5

    .line 680
    :pswitch_13
    check-cast p1, Lactk;

    .line 681
    .line 682
    iget-object p0, p1, Lactk;->a:Ljava/lang/Object;

    .line 683
    .line 684
    check-cast p0, Ljava/lang/String;

    .line 685
    .line 686
    check-cast p2, Lactk;

    .line 687
    .line 688
    iget-object p1, p2, Lactk;->a:Ljava/lang/Object;

    .line 689
    .line 690
    check-cast p1, Ljava/lang/String;

    .line 691
    .line 692
    invoke-static {p0, p1}, Lzws;->K(Ljava/lang/Comparable;Ljava/lang/Comparable;)I

    .line 693
    .line 694
    .line 695
    move-result p0

    .line 696
    :goto_5
    return p0

    .line 697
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
