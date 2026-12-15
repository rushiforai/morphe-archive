.class public final Lbsx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladhd;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lbsx;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lbsx;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final jS(Ladhe;Lacvx;)Ljava/lang/Object;
    .locals 7

    .line 1
    iget v0, p0, Lbsx;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    const-string v2, "call to \'resume\' before \'invoke\' with coroutine"

    .line 5
    .line 6
    const/4 v3, 0x0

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
    new-instance v0, Lacyv;

    .line 14
    .line 15
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    new-instance v2, Ljdr;

    .line 19
    .line 20
    invoke-direct {v2, v0, p1, v1}, Ljdr;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 21
    .line 22
    .line 23
    iget-object p0, p0, Lbsx;->a:Ljava/lang/Object;

    .line 24
    .line 25
    invoke-interface {p0, v2, p2}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    sget-object p1, Lacwf;->a:Lacwf;

    .line 30
    .line 31
    if-ne p0, p1, :cond_13

    .line 32
    .line 33
    return-object p0

    .line 34
    :pswitch_0
    iget-object p0, p0, Lbsx;->a:Ljava/lang/Object;

    .line 35
    .line 36
    invoke-interface {p1, p0, p2}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    sget-object p1, Lacwf;->a:Lacwf;

    .line 41
    .line 42
    if-eq p0, p1, :cond_14

    .line 43
    .line 44
    sget-object p0, Lactx;->a:Lactx;

    .line 45
    .line 46
    return-object p0

    .line 47
    :pswitch_1
    instance-of v0, p2, Ladhg;

    .line 48
    .line 49
    if-eqz v0, :cond_0

    .line 50
    .line 51
    move-object v0, p2

    .line 52
    check-cast v0, Ladhg;

    .line 53
    .line 54
    iget v1, v0, Ladhg;->b:I

    .line 55
    .line 56
    and-int v3, v1, v4

    .line 57
    .line 58
    if-eqz v3, :cond_0

    .line 59
    .line 60
    sub-int/2addr v1, v4

    .line 61
    iput v1, v0, Ladhg;->b:I

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_0
    new-instance v0, Ladhg;

    .line 65
    .line 66
    invoke-direct {v0, p0, p2}, Ladhg;-><init>(Lbsx;Lacvx;)V

    .line 67
    .line 68
    .line 69
    :goto_0
    iget-object p2, v0, Ladhg;->a:Ljava/lang/Object;

    .line 70
    .line 71
    sget-object v1, Lacwf;->a:Lacwf;

    .line 72
    .line 73
    iget v3, v0, Ladhg;->b:I

    .line 74
    .line 75
    if-eqz v3, :cond_2

    .line 76
    .line 77
    if-ne v3, v5, :cond_1

    .line 78
    .line 79
    iget-object p0, v0, Ladhg;->d:Laczo;

    .line 80
    .line 81
    iget-object p1, v0, Ladhg;->c:Ljava/lang/Object;

    .line 82
    .line 83
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    goto :goto_1

    .line 87
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 88
    .line 89
    invoke-direct {p0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    throw p0

    .line 93
    :cond_2
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 94
    .line 95
    .line 96
    iget-object p0, p0, Lbsx;->a:Ljava/lang/Object;

    .line 97
    .line 98
    check-cast p0, Laczn;

    .line 99
    .line 100
    invoke-virtual {p0}, Laczn;->b()Lacuu;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    :goto_1
    move-object p2, p0

    .line 105
    check-cast p2, Laczo;

    .line 106
    .line 107
    iget-boolean v2, p2, Laczo;->a:Z

    .line 108
    .line 109
    if-eqz v2, :cond_3

    .line 110
    .line 111
    invoke-virtual {p0}, Lacuu;->a()I

    .line 112
    .line 113
    .line 114
    move-result v2

    .line 115
    new-instance v3, Ljava/lang/Integer;

    .line 116
    .line 117
    invoke-direct {v3, v2}, Ljava/lang/Integer;-><init>(I)V

    .line 118
    .line 119
    .line 120
    iput-object p1, v0, Ladhg;->c:Ljava/lang/Object;

    .line 121
    .line 122
    iput-object p2, v0, Ladhg;->d:Laczo;

    .line 123
    .line 124
    iput v5, v0, Ladhg;->b:I

    .line 125
    .line 126
    invoke-interface {p1, v3, v0}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object p2

    .line 130
    if-eq p2, v1, :cond_11

    .line 131
    .line 132
    goto :goto_1

    .line 133
    :cond_3
    sget-object p0, Lactx;->a:Lactx;

    .line 134
    .line 135
    return-object p0

    .line 136
    :pswitch_2
    instance-of v0, p2, Ladhf;

    .line 137
    .line 138
    if-eqz v0, :cond_4

    .line 139
    .line 140
    move-object v0, p2

    .line 141
    check-cast v0, Ladhf;

    .line 142
    .line 143
    iget v1, v0, Ladhf;->b:I

    .line 144
    .line 145
    and-int v3, v1, v4

    .line 146
    .line 147
    if-eqz v3, :cond_4

    .line 148
    .line 149
    sub-int/2addr v1, v4

    .line 150
    iput v1, v0, Ladhf;->b:I

    .line 151
    .line 152
    goto :goto_2

    .line 153
    :cond_4
    new-instance v0, Ladhf;

    .line 154
    .line 155
    invoke-direct {v0, p0, p2}, Ladhf;-><init>(Lbsx;Lacvx;)V

    .line 156
    .line 157
    .line 158
    :goto_2
    iget-object p2, v0, Ladhf;->a:Ljava/lang/Object;

    .line 159
    .line 160
    sget-object v1, Lacwf;->a:Lacwf;

    .line 161
    .line 162
    iget v3, v0, Ladhf;->b:I

    .line 163
    .line 164
    if-eqz v3, :cond_6

    .line 165
    .line 166
    if-ne v3, v5, :cond_5

    .line 167
    .line 168
    iget-object p0, v0, Ladhf;->d:Ljava/lang/Object;

    .line 169
    .line 170
    iget-object p1, v0, Ladhf;->c:Ljava/lang/Object;

    .line 171
    .line 172
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 173
    .line 174
    .line 175
    goto :goto_3

    .line 176
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 177
    .line 178
    invoke-direct {p0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    throw p0

    .line 182
    :cond_6
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 183
    .line 184
    .line 185
    iget-object p0, p0, Lbsx;->a:Ljava/lang/Object;

    .line 186
    .line 187
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    :goto_3
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 192
    .line 193
    .line 194
    move-result p2

    .line 195
    if-eqz p2, :cond_7

    .line 196
    .line 197
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    move-result-object p2

    .line 201
    iput-object p1, v0, Ladhf;->c:Ljava/lang/Object;

    .line 202
    .line 203
    iput-object p0, v0, Ladhf;->d:Ljava/lang/Object;

    .line 204
    .line 205
    iput v5, v0, Ladhf;->b:I

    .line 206
    .line 207
    invoke-interface {p1, p2, v0}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 208
    .line 209
    .line 210
    move-result-object p2

    .line 211
    if-eq p2, v1, :cond_11

    .line 212
    .line 213
    goto :goto_3

    .line 214
    :cond_7
    sget-object p0, Lactx;->a:Lactx;

    .line 215
    .line 216
    return-object p0

    .line 217
    :pswitch_3
    new-instance v0, Lbsw;

    .line 218
    .line 219
    const/16 v1, 0xc

    .line 220
    .line 221
    invoke-direct {v0, p1, v1}, Lbsw;-><init>(Ljava/lang/Object;I)V

    .line 222
    .line 223
    .line 224
    iget-object p0, p0, Lbsx;->a:Ljava/lang/Object;

    .line 225
    .line 226
    invoke-interface {p0, v0, p2}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 227
    .line 228
    .line 229
    move-result-object p0

    .line 230
    sget-object p1, Lacwf;->a:Lacwf;

    .line 231
    .line 232
    if-eq p0, p1, :cond_14

    .line 233
    .line 234
    sget-object p0, Lactx;->a:Lactx;

    .line 235
    .line 236
    return-object p0

    .line 237
    :pswitch_4
    new-instance v0, Lbsw;

    .line 238
    .line 239
    const/16 v1, 0xb

    .line 240
    .line 241
    invoke-direct {v0, p1, v1}, Lbsw;-><init>(Ljava/lang/Object;I)V

    .line 242
    .line 243
    .line 244
    iget-object p0, p0, Lbsx;->a:Ljava/lang/Object;

    .line 245
    .line 246
    invoke-interface {p0, v0, p2}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 247
    .line 248
    .line 249
    move-result-object p0

    .line 250
    sget-object p1, Lacwf;->a:Lacwf;

    .line 251
    .line 252
    if-eq p0, p1, :cond_14

    .line 253
    .line 254
    sget-object p0, Lactx;->a:Lactx;

    .line 255
    .line 256
    return-object p0

    .line 257
    :pswitch_5
    new-instance v0, Lbsw;

    .line 258
    .line 259
    const/16 v1, 0xa

    .line 260
    .line 261
    invoke-direct {v0, p1, v1}, Lbsw;-><init>(Ljava/lang/Object;I)V

    .line 262
    .line 263
    .line 264
    iget-object p0, p0, Lbsx;->a:Ljava/lang/Object;

    .line 265
    .line 266
    invoke-interface {p0, v0, p2}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 267
    .line 268
    .line 269
    move-result-object p0

    .line 270
    sget-object p1, Lacwf;->a:Lacwf;

    .line 271
    .line 272
    if-eq p0, p1, :cond_14

    .line 273
    .line 274
    sget-object p0, Lactx;->a:Lactx;

    .line 275
    .line 276
    return-object p0

    .line 277
    :pswitch_6
    new-instance v0, Lbsw;

    .line 278
    .line 279
    const/16 v1, 0x9

    .line 280
    .line 281
    invoke-direct {v0, p1, v1}, Lbsw;-><init>(Ljava/lang/Object;I)V

    .line 282
    .line 283
    .line 284
    iget-object p0, p0, Lbsx;->a:Ljava/lang/Object;

    .line 285
    .line 286
    invoke-interface {p0, v0, p2}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 287
    .line 288
    .line 289
    move-result-object p0

    .line 290
    sget-object p1, Lacwf;->a:Lacwf;

    .line 291
    .line 292
    if-eq p0, p1, :cond_14

    .line 293
    .line 294
    sget-object p0, Lactx;->a:Lactx;

    .line 295
    .line 296
    return-object p0

    .line 297
    :pswitch_7
    new-instance v0, Lbsw;

    .line 298
    .line 299
    const/4 v1, 0x7

    .line 300
    invoke-direct {v0, p1, v1}, Lbsw;-><init>(Ljava/lang/Object;I)V

    .line 301
    .line 302
    .line 303
    iget-object p0, p0, Lbsx;->a:Ljava/lang/Object;

    .line 304
    .line 305
    check-cast p0, Ladir;

    .line 306
    .line 307
    invoke-static {p0, v0, p2}, Ladir;->g(Ladir;Ladhe;Lacvx;)Ljava/lang/Object;

    .line 308
    .line 309
    .line 310
    move-result-object p0

    .line 311
    sget-object p1, Lacwf;->a:Lacwf;

    .line 312
    .line 313
    if-eq p0, p1, :cond_14

    .line 314
    .line 315
    sget-object p0, Lactx;->a:Lactx;

    .line 316
    .line 317
    return-object p0

    .line 318
    :pswitch_8
    new-instance v0, Lbsw;

    .line 319
    .line 320
    const/4 v1, 0x6

    .line 321
    invoke-direct {v0, p1, v1}, Lbsw;-><init>(Ljava/lang/Object;I)V

    .line 322
    .line 323
    .line 324
    iget-object p0, p0, Lbsx;->a:Ljava/lang/Object;

    .line 325
    .line 326
    invoke-interface {p0, v0, p2}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 327
    .line 328
    .line 329
    move-result-object p0

    .line 330
    sget-object p1, Lacwf;->a:Lacwf;

    .line 331
    .line 332
    if-eq p0, p1, :cond_14

    .line 333
    .line 334
    sget-object p0, Lactx;->a:Lactx;

    .line 335
    .line 336
    return-object p0

    .line 337
    :pswitch_9
    new-instance v0, Lbsw;

    .line 338
    .line 339
    const/4 v1, 0x5

    .line 340
    invoke-direct {v0, p1, v1}, Lbsw;-><init>(Ljava/lang/Object;I)V

    .line 341
    .line 342
    .line 343
    iget-object p0, p0, Lbsx;->a:Ljava/lang/Object;

    .line 344
    .line 345
    invoke-interface {p0, v0, p2}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 346
    .line 347
    .line 348
    move-result-object p0

    .line 349
    sget-object p1, Lacwf;->a:Lacwf;

    .line 350
    .line 351
    if-eq p0, p1, :cond_14

    .line 352
    .line 353
    sget-object p0, Lactx;->a:Lactx;

    .line 354
    .line 355
    return-object p0

    .line 356
    :pswitch_a
    new-instance v0, Lbsw;

    .line 357
    .line 358
    invoke-direct {v0, p1, v1}, Lbsw;-><init>(Ljava/lang/Object;I)V

    .line 359
    .line 360
    .line 361
    iget-object p0, p0, Lbsx;->a:Ljava/lang/Object;

    .line 362
    .line 363
    invoke-interface {p0, v0, p2}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 364
    .line 365
    .line 366
    move-result-object p0

    .line 367
    sget-object p1, Lacwf;->a:Lacwf;

    .line 368
    .line 369
    if-eq p0, p1, :cond_14

    .line 370
    .line 371
    sget-object p0, Lactx;->a:Lactx;

    .line 372
    .line 373
    return-object p0

    .line 374
    :pswitch_b
    instance-of v0, p2, Ldcv;

    .line 375
    .line 376
    if-eqz v0, :cond_8

    .line 377
    .line 378
    move-object v0, p2

    .line 379
    check-cast v0, Ldcv;

    .line 380
    .line 381
    iget v1, v0, Ldcv;->b:I

    .line 382
    .line 383
    and-int v6, v1, v4

    .line 384
    .line 385
    if-eqz v6, :cond_8

    .line 386
    .line 387
    sub-int/2addr v1, v4

    .line 388
    iput v1, v0, Ldcv;->b:I

    .line 389
    .line 390
    goto :goto_4

    .line 391
    :cond_8
    new-instance v0, Ldcv;

    .line 392
    .line 393
    invoke-direct {v0, p0, p2}, Ldcv;-><init>(Lbsx;Lacvx;)V

    .line 394
    .line 395
    .line 396
    :goto_4
    iget-object p2, v0, Ldcv;->a:Ljava/lang/Object;

    .line 397
    .line 398
    sget-object v1, Lacwf;->a:Lacwf;

    .line 399
    .line 400
    iget v4, v0, Ldcv;->b:I

    .line 401
    .line 402
    if-eqz v4, :cond_a

    .line 403
    .line 404
    if-ne v4, v5, :cond_9

    .line 405
    .line 406
    iget-object p0, v0, Ldcv;->e:Ljava/lang/Object;

    .line 407
    .line 408
    iget-object p0, v0, Ldcv;->d:Ljava/lang/Object;

    .line 409
    .line 410
    iget-object p0, v0, Ldcv;->c:Ljava/lang/Object;

    .line 411
    .line 412
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 413
    .line 414
    .line 415
    goto :goto_5

    .line 416
    :cond_9
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 417
    .line 418
    invoke-direct {p0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 419
    .line 420
    .line 421
    throw p0

    .line 422
    :cond_a
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 423
    .line 424
    .line 425
    iget-object p0, p0, Lbsx;->a:Ljava/lang/Object;

    .line 426
    .line 427
    new-instance p2, Lbsw;

    .line 428
    .line 429
    const/4 v2, 0x3

    .line 430
    invoke-direct {p2, p1, v2}, Lbsw;-><init>(Ljava/lang/Object;I)V

    .line 431
    .line 432
    .line 433
    iput-object v3, v0, Ldcv;->c:Ljava/lang/Object;

    .line 434
    .line 435
    iput-object v3, v0, Ldcv;->d:Ljava/lang/Object;

    .line 436
    .line 437
    iput-object v3, v0, Ldcv;->e:Ljava/lang/Object;

    .line 438
    .line 439
    iput v5, v0, Ldcv;->b:I

    .line 440
    .line 441
    invoke-interface {p0, p2, v0}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 442
    .line 443
    .line 444
    move-result-object p0

    .line 445
    if-eq p0, v1, :cond_11

    .line 446
    .line 447
    :goto_5
    sget-object p0, Lactx;->a:Lactx;

    .line 448
    .line 449
    return-object p0

    .line 450
    :pswitch_c
    instance-of v0, p2, Lqg;

    .line 451
    .line 452
    if-eqz v0, :cond_b

    .line 453
    .line 454
    move-object v0, p2

    .line 455
    check-cast v0, Lqg;

    .line 456
    .line 457
    iget v1, v0, Lqg;->b:I

    .line 458
    .line 459
    and-int v6, v1, v4

    .line 460
    .line 461
    if-eqz v6, :cond_b

    .line 462
    .line 463
    sub-int/2addr v1, v4

    .line 464
    iput v1, v0, Lqg;->b:I

    .line 465
    .line 466
    goto :goto_6

    .line 467
    :cond_b
    new-instance v0, Lqg;

    .line 468
    .line 469
    invoke-direct {v0, p0, p2}, Lqg;-><init>(Lbsx;Lacvx;)V

    .line 470
    .line 471
    .line 472
    :goto_6
    iget-object p2, v0, Lqg;->a:Ljava/lang/Object;

    .line 473
    .line 474
    sget-object v1, Lacwf;->a:Lacwf;

    .line 475
    .line 476
    iget v4, v0, Lqg;->b:I

    .line 477
    .line 478
    if-eqz v4, :cond_d

    .line 479
    .line 480
    if-ne v4, v5, :cond_c

    .line 481
    .line 482
    iget-object p0, v0, Lqg;->e:Ljava/lang/Object;

    .line 483
    .line 484
    iget-object p0, v0, Lqg;->d:Ljava/lang/Object;

    .line 485
    .line 486
    iget-object p0, v0, Lqg;->c:Ljava/lang/Object;

    .line 487
    .line 488
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 489
    .line 490
    .line 491
    goto :goto_7

    .line 492
    :cond_c
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 493
    .line 494
    invoke-direct {p0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 495
    .line 496
    .line 497
    throw p0

    .line 498
    :cond_d
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 499
    .line 500
    .line 501
    iget-object p0, p0, Lbsx;->a:Ljava/lang/Object;

    .line 502
    .line 503
    new-instance p2, Lbsw;

    .line 504
    .line 505
    invoke-direct {p2, p1, v5}, Lbsw;-><init>(Ljava/lang/Object;I)V

    .line 506
    .line 507
    .line 508
    iput-object v3, v0, Lqg;->c:Ljava/lang/Object;

    .line 509
    .line 510
    iput-object v3, v0, Lqg;->d:Ljava/lang/Object;

    .line 511
    .line 512
    iput-object v3, v0, Lqg;->e:Ljava/lang/Object;

    .line 513
    .line 514
    iput v5, v0, Lqg;->b:I

    .line 515
    .line 516
    invoke-interface {p0, p2, v0}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 517
    .line 518
    .line 519
    move-result-object p0

    .line 520
    if-eq p0, v1, :cond_11

    .line 521
    .line 522
    :goto_7
    sget-object p0, Lactx;->a:Lactx;

    .line 523
    .line 524
    goto :goto_a

    .line 525
    :pswitch_d
    instance-of v0, p2, Lbsu;

    .line 526
    .line 527
    if-eqz v0, :cond_e

    .line 528
    .line 529
    move-object v0, p2

    .line 530
    check-cast v0, Lbsu;

    .line 531
    .line 532
    iget v1, v0, Lbsu;->b:I

    .line 533
    .line 534
    and-int v6, v1, v4

    .line 535
    .line 536
    if-eqz v6, :cond_e

    .line 537
    .line 538
    sub-int/2addr v1, v4

    .line 539
    iput v1, v0, Lbsu;->b:I

    .line 540
    .line 541
    goto :goto_8

    .line 542
    :cond_e
    new-instance v0, Lbsu;

    .line 543
    .line 544
    invoke-direct {v0, p0, p2}, Lbsu;-><init>(Lbsx;Lacvx;)V

    .line 545
    .line 546
    .line 547
    :goto_8
    iget-object p2, v0, Lbsu;->a:Ljava/lang/Object;

    .line 548
    .line 549
    sget-object v1, Lacwf;->a:Lacwf;

    .line 550
    .line 551
    iget v4, v0, Lbsu;->b:I

    .line 552
    .line 553
    if-eqz v4, :cond_10

    .line 554
    .line 555
    if-ne v4, v5, :cond_f

    .line 556
    .line 557
    iget-object p0, v0, Lbsu;->f:Ljava/lang/Object;

    .line 558
    .line 559
    iget-object p0, v0, Lbsu;->e:Ljava/lang/Object;

    .line 560
    .line 561
    iget-object p0, v0, Lbsu;->d:Ljava/lang/Object;

    .line 562
    .line 563
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 564
    .line 565
    .line 566
    goto :goto_9

    .line 567
    :cond_f
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 568
    .line 569
    invoke-direct {p0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 570
    .line 571
    .line 572
    throw p0

    .line 573
    :cond_10
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 574
    .line 575
    .line 576
    iget-object p0, p0, Lbsx;->a:Ljava/lang/Object;

    .line 577
    .line 578
    new-instance p2, Lbsw;

    .line 579
    .line 580
    const/4 v2, 0x0

    .line 581
    invoke-direct {p2, p1, v2}, Lbsw;-><init>(Ljava/lang/Object;I)V

    .line 582
    .line 583
    .line 584
    iput-object v3, v0, Lbsu;->d:Ljava/lang/Object;

    .line 585
    .line 586
    iput-object v3, v0, Lbsu;->e:Ljava/lang/Object;

    .line 587
    .line 588
    iput-object v3, v0, Lbsu;->f:Ljava/lang/Object;

    .line 589
    .line 590
    iput v5, v0, Lbsu;->b:I

    .line 591
    .line 592
    invoke-interface {p0, p2, v0}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 593
    .line 594
    .line 595
    move-result-object p0

    .line 596
    if-ne p0, v1, :cond_12

    .line 597
    .line 598
    :cond_11
    move-object p0, v1

    .line 599
    goto :goto_a

    .line 600
    :cond_12
    :goto_9
    sget-object p0, Lactx;->a:Lactx;

    .line 601
    .line 602
    goto :goto_a

    .line 603
    :cond_13
    sget-object p0, Lactx;->a:Lactx;

    .line 604
    .line 605
    :cond_14
    :goto_a
    return-object p0

    .line 606
    nop

    .line 607
    :pswitch_data_0
    .packed-switch 0x0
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
