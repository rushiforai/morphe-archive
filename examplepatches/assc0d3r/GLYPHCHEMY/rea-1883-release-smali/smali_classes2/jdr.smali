.class public final Ljdr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladhe;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ladhe;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Ljdr;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Ljdr;->a:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p2, p0, Ljdr;->b:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 11
    iput p3, p0, Ljdr;->$cid:I

    iput-object p1, p0, Ljdr;->b:Ljava/lang/Object;

    iput-object p2, p0, Ljdr;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;
    .locals 10

    .line 1
    iget v0, p0, Ljdr;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const-string v2, "call to \'resume\' before \'invoke\' with coroutine"

    .line 5
    .line 6
    const/4 v3, 0x2

    .line 7
    const/high16 v4, -0x80000000

    .line 8
    .line 9
    const/4 v5, 0x1

    .line 10
    packed-switch v0, :pswitch_data_0

    .line 11
    .line 12
    .line 13
    instance-of v0, p2, Ladie;

    .line 14
    .line 15
    if-eqz v0, :cond_19

    .line 16
    .line 17
    move-object v0, p2

    .line 18
    check-cast v0, Ladie;

    .line 19
    .line 20
    iget v1, v0, Ladie;->b:I

    .line 21
    .line 22
    and-int v3, v1, v4

    .line 23
    .line 24
    if-eqz v3, :cond_19

    .line 25
    .line 26
    sub-int/2addr v1, v4

    .line 27
    iput v1, v0, Ladie;->b:I

    .line 28
    .line 29
    goto/16 :goto_b

    .line 30
    .line 31
    :pswitch_0
    instance-of v0, p2, Ladib;

    .line 32
    .line 33
    if-eqz v0, :cond_0

    .line 34
    .line 35
    move-object v0, p2

    .line 36
    check-cast v0, Ladib;

    .line 37
    .line 38
    iget v1, v0, Ladib;->b:I

    .line 39
    .line 40
    and-int v3, v1, v4

    .line 41
    .line 42
    if-eqz v3, :cond_0

    .line 43
    .line 44
    sub-int/2addr v1, v4

    .line 45
    iput v1, v0, Ladib;->b:I

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    new-instance v0, Ladib;

    .line 49
    .line 50
    invoke-direct {v0, p0, p2}, Ladib;-><init>(Ljdr;Lacvx;)V

    .line 51
    .line 52
    .line 53
    :goto_0
    iget-object p2, v0, Ladib;->a:Ljava/lang/Object;

    .line 54
    .line 55
    sget-object v1, Lacwf;->a:Lacwf;

    .line 56
    .line 57
    iget v3, v0, Ladib;->b:I

    .line 58
    .line 59
    if-eqz v3, :cond_2

    .line 60
    .line 61
    if-ne v3, v5, :cond_1

    .line 62
    .line 63
    iget-object p1, v0, Ladib;->c:Ljava/lang/Object;

    .line 64
    .line 65
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 66
    .line 67
    .line 68
    goto :goto_1

    .line 69
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 70
    .line 71
    invoke-direct {p0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    throw p0

    .line 75
    :cond_2
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    iget-object p2, p0, Ljdr;->b:Ljava/lang/Object;

    .line 79
    .line 80
    iput-object p1, v0, Ladib;->c:Ljava/lang/Object;

    .line 81
    .line 82
    iput v5, v0, Ladib;->b:I

    .line 83
    .line 84
    invoke-interface {p2, p1, v0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object p2

    .line 88
    if-eq p2, v1, :cond_1c

    .line 89
    .line 90
    :goto_1
    check-cast p2, Ljava/lang/Boolean;

    .line 91
    .line 92
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 93
    .line 94
    .line 95
    move-result p2

    .line 96
    if-nez p2, :cond_3

    .line 97
    .line 98
    sget-object v1, Lactx;->a:Lactx;

    .line 99
    .line 100
    return-object v1

    .line 101
    :cond_3
    iget-object p2, p0, Ljdr;->a:Ljava/lang/Object;

    .line 102
    .line 103
    check-cast p2, Lacyx;

    .line 104
    .line 105
    iput-object p1, p2, Lacyx;->a:Ljava/lang/Object;

    .line 106
    .line 107
    new-instance p1, Ladji;

    .line 108
    .line 109
    invoke-direct {p1, p0}, Ladji;-><init>(Ljava/lang/Object;)V

    .line 110
    .line 111
    .line 112
    throw p1

    .line 113
    :pswitch_1
    instance-of v0, p2, Ladhx;

    .line 114
    .line 115
    if-eqz v0, :cond_4

    .line 116
    .line 117
    move-object v0, p2

    .line 118
    check-cast v0, Ladhx;

    .line 119
    .line 120
    iget v6, v0, Ladhx;->b:I

    .line 121
    .line 122
    and-int v7, v6, v4

    .line 123
    .line 124
    if-eqz v7, :cond_4

    .line 125
    .line 126
    sub-int/2addr v6, v4

    .line 127
    iput v6, v0, Ladhx;->b:I

    .line 128
    .line 129
    goto :goto_2

    .line 130
    :cond_4
    new-instance v0, Ladhx;

    .line 131
    .line 132
    invoke-direct {v0, p0, p2}, Ladhx;-><init>(Ljdr;Lacvx;)V

    .line 133
    .line 134
    .line 135
    :goto_2
    iget-object p2, v0, Ladhx;->a:Ljava/lang/Object;

    .line 136
    .line 137
    sget-object v4, Lacwf;->a:Lacwf;

    .line 138
    .line 139
    iget v6, v0, Ladhx;->b:I

    .line 140
    .line 141
    if-eqz v6, :cond_7

    .line 142
    .line 143
    if-eq v6, v5, :cond_6

    .line 144
    .line 145
    if-ne v6, v3, :cond_5

    .line 146
    .line 147
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 148
    .line 149
    .line 150
    goto :goto_4

    .line 151
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 152
    .line 153
    invoke-direct {p0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 154
    .line 155
    .line 156
    throw p0

    .line 157
    :cond_6
    iget-object p1, v0, Ladhx;->c:Ljava/lang/Object;

    .line 158
    .line 159
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 160
    .line 161
    .line 162
    goto :goto_3

    .line 163
    :cond_7
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 164
    .line 165
    .line 166
    iget-object p2, p0, Ljdr;->b:Ljava/lang/Object;

    .line 167
    .line 168
    iput-object p1, v0, Ladhx;->c:Ljava/lang/Object;

    .line 169
    .line 170
    iput v5, v0, Ladhx;->b:I

    .line 171
    .line 172
    invoke-interface {p2, p1, v0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object p2

    .line 176
    if-eq p2, v4, :cond_9

    .line 177
    .line 178
    :goto_3
    check-cast p2, Ljava/lang/Boolean;

    .line 179
    .line 180
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 181
    .line 182
    .line 183
    move-result p2

    .line 184
    if-eqz p2, :cond_8

    .line 185
    .line 186
    iget-object p0, p0, Ljdr;->a:Ljava/lang/Object;

    .line 187
    .line 188
    iput-object v1, v0, Ladhx;->c:Ljava/lang/Object;

    .line 189
    .line 190
    iput v3, v0, Ladhx;->b:I

    .line 191
    .line 192
    invoke-interface {p0, p1, v0}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    move-result-object p0

    .line 196
    if-eq p0, v4, :cond_9

    .line 197
    .line 198
    :goto_4
    sget-object v1, Lactx;->a:Lactx;

    .line 199
    .line 200
    return-object v1

    .line 201
    :cond_8
    new-instance p1, Ladji;

    .line 202
    .line 203
    invoke-direct {p1, p0}, Ladji;-><init>(Ljava/lang/Object;)V

    .line 204
    .line 205
    .line 206
    throw p1

    .line 207
    :cond_9
    move-object v1, v4

    .line 208
    return-object v1

    .line 209
    :pswitch_2
    iget-object v0, p0, Ljdr;->b:Ljava/lang/Object;

    .line 210
    .line 211
    check-cast v0, Lacyv;

    .line 212
    .line 213
    iget v1, v0, Lacyv;->a:I

    .line 214
    .line 215
    if-lez v1, :cond_a

    .line 216
    .line 217
    iget-object p0, p0, Ljdr;->a:Ljava/lang/Object;

    .line 218
    .line 219
    invoke-interface {p0, p1, p2}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    move-result-object v1

    .line 223
    sget-object p0, Lacwf;->a:Lacwf;

    .line 224
    .line 225
    if-ne v1, p0, :cond_b

    .line 226
    .line 227
    return-object v1

    .line 228
    :cond_a
    add-int/2addr v1, v5

    .line 229
    iput v1, v0, Lacyv;->a:I

    .line 230
    .line 231
    :cond_b
    sget-object v1, Lactx;->a:Lactx;

    .line 232
    .line 233
    return-object v1

    .line 234
    :pswitch_3
    iget-object v0, p0, Ljdr;->b:Ljava/lang/Object;

    .line 235
    .line 236
    check-cast v0, Lzwz;

    .line 237
    .line 238
    invoke-virtual {v0, p1}, Lzwz;->g(Ljava/lang/Object;)V

    .line 239
    .line 240
    .line 241
    iget-object p0, p0, Ljdr;->a:Ljava/lang/Object;

    .line 242
    .line 243
    check-cast p0, Laaqh;

    .line 244
    .line 245
    invoke-virtual {p0, p2}, Laaqh;->g(Lacvx;)Ljava/lang/Object;

    .line 246
    .line 247
    .line 248
    move-result-object v1

    .line 249
    sget-object p0, Lacwf;->a:Lacwf;

    .line 250
    .line 251
    if-eq v1, p0, :cond_1c

    .line 252
    .line 253
    sget-object v1, Lactx;->a:Lactx;

    .line 254
    .line 255
    return-object v1

    .line 256
    :pswitch_4
    check-cast p1, Ljava/lang/Number;

    .line 257
    .line 258
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 259
    .line 260
    .line 261
    move-result p1

    .line 262
    iget-object v0, p0, Ljdr;->b:Ljava/lang/Object;

    .line 263
    .line 264
    const-string v2, "<this>"

    .line 265
    .line 266
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 267
    .line 268
    .line 269
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 270
    .line 271
    .line 272
    if-lez p1, :cond_11

    .line 273
    .line 274
    instance-of v2, v0, Ljava/util/RandomAccess;

    .line 275
    .line 276
    if-eqz v2, :cond_e

    .line 277
    .line 278
    instance-of v2, v0, Ljava/util/List;

    .line 279
    .line 280
    if-eqz v2, :cond_e

    .line 281
    .line 282
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 283
    .line 284
    .line 285
    move-result v1

    .line 286
    div-int v2, v1, p1

    .line 287
    .line 288
    rem-int v4, v1, p1

    .line 289
    .line 290
    const/4 v6, 0x0

    .line 291
    if-nez v4, :cond_c

    .line 292
    .line 293
    move v5, v6

    .line 294
    :cond_c
    new-instance v4, Ljava/util/ArrayList;

    .line 295
    .line 296
    add-int/2addr v2, v5

    .line 297
    invoke-direct {v4, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 298
    .line 299
    .line 300
    move v2, v6

    .line 301
    :goto_5
    if-ltz v2, :cond_10

    .line 302
    .line 303
    if-ge v2, v1, :cond_10

    .line 304
    .line 305
    sub-int v5, v1, v2

    .line 306
    .line 307
    invoke-static {p1, v5}, Lacyo;->s(II)I

    .line 308
    .line 309
    .line 310
    move-result v5

    .line 311
    new-instance v7, Ljava/util/ArrayList;

    .line 312
    .line 313
    invoke-direct {v7, v5}, Ljava/util/ArrayList;-><init>(I)V

    .line 314
    .line 315
    .line 316
    move v8, v6

    .line 317
    :goto_6
    if-ge v8, v5, :cond_d

    .line 318
    .line 319
    add-int v9, v8, v2

    .line 320
    .line 321
    invoke-interface {v0, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 322
    .line 323
    .line 324
    move-result-object v9

    .line 325
    invoke-virtual {v7, v9}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 326
    .line 327
    .line 328
    add-int/lit8 v8, v8, 0x1

    .line 329
    .line 330
    goto :goto_6

    .line 331
    :cond_d
    invoke-virtual {v4, v7}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 332
    .line 333
    .line 334
    add-int/2addr v2, p1

    .line 335
    goto :goto_5

    .line 336
    :cond_e
    new-instance v4, Ljava/util/ArrayList;

    .line 337
    .line 338
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 339
    .line 340
    .line 341
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 342
    .line 343
    .line 344
    move-result-object v0

    .line 345
    const-string v2, "iterator"

    .line 346
    .line 347
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 348
    .line 349
    .line 350
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 351
    .line 352
    .line 353
    move-result v2

    .line 354
    if-nez v2, :cond_f

    .line 355
    .line 356
    sget-object p1, Lacun;->a:Lacun;

    .line 357
    .line 358
    goto :goto_7

    .line 359
    :cond_f
    new-instance v2, Lacuy;

    .line 360
    .line 361
    invoke-direct {v2, p1, p1, v0, v1}, Lacuy;-><init>(IILjava/util/Iterator;Lacvx;)V

    .line 362
    .line 363
    .line 364
    invoke-static {v2}, Lzyr;->a(Lacxw;)Ljava/util/Iterator;

    .line 365
    .line 366
    .line 367
    move-result-object p1

    .line 368
    :goto_7
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 369
    .line 370
    .line 371
    move-result v0

    .line 372
    if-eqz v0, :cond_10

    .line 373
    .line 374
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 375
    .line 376
    .line 377
    move-result-object v0

    .line 378
    check-cast v0, Ljava/util/List;

    .line 379
    .line 380
    invoke-virtual {v4, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 381
    .line 382
    .line 383
    goto :goto_7

    .line 384
    :cond_10
    iget-object p0, p0, Ljdr;->a:Ljava/lang/Object;

    .line 385
    .line 386
    invoke-static {v4, v3}, Lzws;->bb(Ljava/lang/Iterable;I)Ljava/util/List;

    .line 387
    .line 388
    .line 389
    move-result-object p1

    .line 390
    invoke-interface {p0, p1, p2}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 391
    .line 392
    .line 393
    move-result-object v1

    .line 394
    sget-object p0, Lacwf;->a:Lacwf;

    .line 395
    .line 396
    if-eq v1, p0, :cond_1c

    .line 397
    .line 398
    sget-object v1, Lactx;->a:Lactx;

    .line 399
    .line 400
    return-object v1

    .line 401
    :cond_11
    const-string p0, "size "

    .line 402
    .line 403
    const-string p2, " must be greater than zero."

    .line 404
    .line 405
    invoke-static {p1, p0, p2}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 406
    .line 407
    .line 408
    move-result-object p0

    .line 409
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 410
    .line 411
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 412
    .line 413
    .line 414
    throw p1

    .line 415
    :pswitch_5
    check-cast p1, Ljava/util/List;

    .line 416
    .line 417
    new-instance v0, Ljava/util/ArrayList;

    .line 418
    .line 419
    const/16 v1, 0xa

    .line 420
    .line 421
    invoke-static {p1, v1}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 422
    .line 423
    .line 424
    move-result v1

    .line 425
    invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(I)V

    .line 426
    .line 427
    .line 428
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 429
    .line 430
    .line 431
    move-result-object p1

    .line 432
    :goto_8
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 433
    .line 434
    .line 435
    move-result v1

    .line 436
    if-eqz v1, :cond_14

    .line 437
    .line 438
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 439
    .line 440
    .line 441
    move-result-object v1

    .line 442
    check-cast v1, Lguv;

    .line 443
    .line 444
    iget-object v2, v1, Lguv;->a:Lguu;

    .line 445
    .line 446
    iget-object v1, v1, Lguv;->b:Ljava/util/List;

    .line 447
    .line 448
    iget-object v3, p0, Ljdr;->b:Ljava/lang/Object;

    .line 449
    .line 450
    iget-object v4, v2, Lguu;->f:Lgut;

    .line 451
    .line 452
    new-instance v5, Ljbu;

    .line 453
    .line 454
    instance-of v6, v4, Lgur;

    .line 455
    .line 456
    if-eqz v6, :cond_12

    .line 457
    .line 458
    const v4, 0x7f14026d

    .line 459
    .line 460
    .line 461
    goto :goto_9

    .line 462
    :cond_12
    instance-of v4, v4, Lgus;

    .line 463
    .line 464
    if-eqz v4, :cond_13

    .line 465
    .line 466
    const v4, 0x7f140270

    .line 467
    .line 468
    .line 469
    :goto_9
    check-cast v3, Ljce;

    .line 470
    .line 471
    iget-object v3, v3, Ljce;->a:Landroid/content/Context;

    .line 472
    .line 473
    invoke-virtual {v3, v4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 474
    .line 475
    .line 476
    move-result-object v3

    .line 477
    const-string v4, "getString(...)"

    .line 478
    .line 479
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 480
    .line 481
    .line 482
    invoke-direct {v5, v2, v1, v3}, Ljbu;-><init>(Lguu;Ljava/util/List;Ljava/lang/String;)V

    .line 483
    .line 484
    .line 485
    invoke-interface {v0, v5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 486
    .line 487
    .line 488
    goto :goto_8

    .line 489
    :cond_13
    new-instance p0, Lacti;

    .line 490
    .line 491
    invoke-direct {p0}, Lacti;-><init>()V

    .line 492
    .line 493
    .line 494
    throw p0

    .line 495
    :cond_14
    iget-object p0, p0, Ljdr;->a:Ljava/lang/Object;

    .line 496
    .line 497
    invoke-interface {p0, v0, p2}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 498
    .line 499
    .line 500
    move-result-object v1

    .line 501
    sget-object p0, Lacwf;->a:Lacwf;

    .line 502
    .line 503
    if-eq v1, p0, :cond_1c

    .line 504
    .line 505
    sget-object v1, Lactx;->a:Lactx;

    .line 506
    .line 507
    goto :goto_d

    .line 508
    :pswitch_6
    check-cast p1, Ljdf;

    .line 509
    .line 510
    iget-object v0, p1, Ljdf;->e:Ljava/util/Set;

    .line 511
    .line 512
    iget-object v1, p0, Ljdr;->b:Ljava/lang/Object;

    .line 513
    .line 514
    invoke-interface {v0, v1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 515
    .line 516
    .line 517
    move-result v0

    .line 518
    if-eqz v0, :cond_15

    .line 519
    .line 520
    sget-object p1, Ljdg;->d:Ljdg;

    .line 521
    .line 522
    goto :goto_a

    .line 523
    :cond_15
    iget-object v0, p1, Ljdf;->b:Ljde;

    .line 524
    .line 525
    sget-object v2, Ljde;->a:Ljde;

    .line 526
    .line 527
    if-ne v0, v2, :cond_16

    .line 528
    .line 529
    sget-object p1, Ljdg;->a:Ljdg;

    .line 530
    .line 531
    goto :goto_a

    .line 532
    :cond_16
    iget-object p1, p1, Ljdf;->d:Ljava/util/Set;

    .line 533
    .line 534
    invoke-static {p1, v1}, Lzws;->bl(Ljava/lang/Iterable;Ljava/lang/Object;)Z

    .line 535
    .line 536
    .line 537
    move-result p1

    .line 538
    if-eqz p1, :cond_17

    .line 539
    .line 540
    sget-object p1, Ljdg;->c:Ljdg;

    .line 541
    .line 542
    goto :goto_a

    .line 543
    :cond_17
    instance-of p1, v1, Ljbv;

    .line 544
    .line 545
    if-eqz p1, :cond_18

    .line 546
    .line 547
    sget-object p1, Ljdg;->e:Ljdg;

    .line 548
    .line 549
    goto :goto_a

    .line 550
    :cond_18
    sget-object p1, Ljdg;->b:Ljdg;

    .line 551
    .line 552
    :goto_a
    iget-object p0, p0, Ljdr;->a:Ljava/lang/Object;

    .line 553
    .line 554
    invoke-interface {p0, p1, p2}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 555
    .line 556
    .line 557
    move-result-object v1

    .line 558
    sget-object p0, Lacwf;->a:Lacwf;

    .line 559
    .line 560
    if-eq v1, p0, :cond_1c

    .line 561
    .line 562
    sget-object v1, Lactx;->a:Lactx;

    .line 563
    .line 564
    goto :goto_d

    .line 565
    :cond_19
    new-instance v0, Ladie;

    .line 566
    .line 567
    invoke-direct {v0, p0, p2}, Ladie;-><init>(Ljdr;Lacvx;)V

    .line 568
    .line 569
    .line 570
    :goto_b
    iget-object p2, v0, Ladie;->a:Ljava/lang/Object;

    .line 571
    .line 572
    sget-object v1, Lacwf;->a:Lacwf;

    .line 573
    .line 574
    iget v3, v0, Ladie;->b:I

    .line 575
    .line 576
    if-eqz v3, :cond_1b

    .line 577
    .line 578
    if-ne v3, v5, :cond_1a

    .line 579
    .line 580
    iget-object p1, v0, Ladie;->c:Ljava/lang/Object;

    .line 581
    .line 582
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 583
    .line 584
    .line 585
    goto :goto_c

    .line 586
    :cond_1a
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 587
    .line 588
    invoke-direct {p0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 589
    .line 590
    .line 591
    throw p0

    .line 592
    :cond_1b
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 593
    .line 594
    .line 595
    iget-object p2, p0, Ljdr;->b:Ljava/lang/Object;

    .line 596
    .line 597
    iput-object p1, v0, Ladie;->c:Ljava/lang/Object;

    .line 598
    .line 599
    iput v5, v0, Ladie;->b:I

    .line 600
    .line 601
    invoke-interface {p2, p1, v0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 602
    .line 603
    .line 604
    move-result-object p2

    .line 605
    if-eq p2, v1, :cond_1c

    .line 606
    .line 607
    :goto_c
    check-cast p2, Ljava/lang/Boolean;

    .line 608
    .line 609
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 610
    .line 611
    .line 612
    move-result p2

    .line 613
    if-nez p2, :cond_1d

    .line 614
    .line 615
    sget-object v1, Lactx;->a:Lactx;

    .line 616
    .line 617
    :cond_1c
    :goto_d
    return-object v1

    .line 618
    :cond_1d
    iget-object p2, p0, Ljdr;->a:Ljava/lang/Object;

    .line 619
    .line 620
    check-cast p2, Lacyx;

    .line 621
    .line 622
    iput-object p1, p2, Lacyx;->a:Ljava/lang/Object;

    .line 623
    .line 624
    new-instance p1, Ladji;

    .line 625
    .line 626
    invoke-direct {p1, p0}, Ladji;-><init>(Ljava/lang/Object;)V

    .line 627
    .line 628
    .line 629
    throw p1

    .line 630
    nop

    .line 631
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
