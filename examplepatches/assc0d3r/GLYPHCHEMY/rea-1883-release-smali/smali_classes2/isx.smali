.class public final synthetic Lisx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lisx;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lisx;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 10

    .line 1
    iget v0, p0, Lisx;->$cid:I

    .line 2
    .line 3
    const-string v1, "Rewriter.checkFeatureStatus %s,%s respond %d"

    .line 4
    .line 5
    const-string v2, "Proofreader.checkFeatureStatus %s respond %d"

    .line 6
    .line 7
    const/4 v3, 0x2

    .line 8
    const/4 v4, 0x0

    .line 9
    const/4 v5, 0x3

    .line 10
    const/4 v6, 0x1

    .line 11
    packed-switch v0, :pswitch_data_0

    .line 12
    .line 13
    .line 14
    check-cast p1, Ljif;

    .line 15
    .line 16
    new-instance v0, Lxad;

    .line 17
    .line 18
    invoke-direct {v0}, Lxad;-><init>()V

    .line 19
    .line 20
    .line 21
    iget-object p1, p1, Ljif;->b:Laaxu;

    .line 22
    .line 23
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    new-instance v1, Ljae;

    .line 28
    .line 29
    invoke-direct {v1, v3}, Ljae;-><init>(I)V

    .line 30
    .line 31
    .line 32
    invoke-interface {p1, v1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    sget-object v1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 37
    .line 38
    invoke-interface {p1, v1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    check-cast p1, Ljava/lang/Iterable;

    .line 43
    .line 44
    invoke-virtual {v0, p1}, Lxad;->j(Ljava/lang/Iterable;)V

    .line 45
    .line 46
    .line 47
    iget-object p0, p0, Lisx;->a:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast p0, Lwze;

    .line 50
    .line 51
    invoke-virtual {p0}, Lwze;->f()Lxaf;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    invoke-virtual {v0, p1}, Lxad;->j(Ljava/lang/Iterable;)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    new-instance v0, Lwys;

    .line 63
    .line 64
    const/4 v1, 0x4

    .line 65
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {p1}, Lxaf;->k()Lxfo;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    goto/16 :goto_1

    .line 73
    .line 74
    :pswitch_0
    check-cast p1, Lxaf;

    .line 75
    .line 76
    sget v0, Lizp;->b:I

    .line 77
    .line 78
    iget-object p0, p0, Lisx;->a:Ljava/lang/Object;

    .line 79
    .line 80
    invoke-virtual {p1, p0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 81
    .line 82
    .line 83
    move-result p1

    .line 84
    if-nez p1, :cond_10

    .line 85
    .line 86
    const-string p0, ""

    .line 87
    .line 88
    return-object p0

    .line 89
    :pswitch_1
    iget-object p0, p0, Lisx;->a:Ljava/lang/Object;

    .line 90
    .line 91
    check-cast p0, Liwe;

    .line 92
    .line 93
    iget-object p0, p0, Liwe;->b:Ljava/lang/Object;

    .line 94
    .line 95
    check-cast p1, Ljava/lang/Integer;

    .line 96
    .line 97
    sget-object v0, Liwf;->a:Locc;

    .line 98
    .line 99
    check-cast p0, Liwf;

    .line 100
    .line 101
    iget-object v2, p0, Liwf;->g:Lovu;

    .line 102
    .line 103
    iget-object p0, p0, Liwf;->f:Lskw;

    .line 104
    .line 105
    new-array v3, v6, [Ljava/lang/Object;

    .line 106
    .line 107
    aput-object p1, v3, v4

    .line 108
    .line 109
    invoke-virtual {v0, v1, v2, p0, v3}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 110
    .line 111
    .line 112
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 113
    .line 114
    .line 115
    move-result p0

    .line 116
    if-ne p0, v5, :cond_0

    .line 117
    .line 118
    move v4, v6

    .line 119
    :cond_0
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    return-object p0

    .line 124
    :pswitch_2
    check-cast p1, Ljava/lang/Integer;

    .line 125
    .line 126
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 127
    .line 128
    .line 129
    move-result v0

    .line 130
    if-ne v0, v5, :cond_c

    .line 131
    .line 132
    iget-object p0, p0, Lisx;->a:Ljava/lang/Object;

    .line 133
    .line 134
    check-cast p0, Liwf;

    .line 135
    .line 136
    iget-object v0, p0, Liwf;->h:Ljava/lang/String;

    .line 137
    .line 138
    iget v1, p0, Liwf;->j:I

    .line 139
    .line 140
    iget-object p0, p0, Liwf;->c:Livu;

    .line 141
    .line 142
    iput-object v0, p0, Livu;->g:Ljava/lang/String;

    .line 143
    .line 144
    iput v1, p0, Livu;->i:I

    .line 145
    .line 146
    iget-object p0, p0, Livu;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 147
    .line 148
    invoke-virtual {p0, v6}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 149
    .line 150
    .line 151
    goto/16 :goto_0

    .line 152
    .line 153
    :pswitch_3
    check-cast p1, Ljava/lang/Integer;

    .line 154
    .line 155
    iget-object p0, p0, Lisx;->a:Ljava/lang/Object;

    .line 156
    .line 157
    sget-object v0, Liwf;->a:Locc;

    .line 158
    .line 159
    move-object v2, p0

    .line 160
    check-cast v2, Liwf;

    .line 161
    .line 162
    iget-object v7, v2, Liwf;->g:Lovu;

    .line 163
    .line 164
    iget-object v8, v2, Liwf;->f:Lskw;

    .line 165
    .line 166
    new-array v9, v6, [Ljava/lang/Object;

    .line 167
    .line 168
    aput-object p1, v9, v4

    .line 169
    .line 170
    invoke-virtual {v0, v1, v7, v8, v9}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 171
    .line 172
    .line 173
    iget-object v0, v2, Liwf;->i:Lwyx;

    .line 174
    .line 175
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 176
    .line 177
    .line 178
    move-result v1

    .line 179
    if-nez v1, :cond_1

    .line 180
    .line 181
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 182
    .line 183
    .line 184
    move-result-object v0

    .line 185
    new-instance v1, Lima;

    .line 186
    .line 187
    const/4 v2, 0x7

    .line 188
    invoke-direct {v1, p0, v2}, Lima;-><init>(Ljava/lang/Object;I)V

    .line 189
    .line 190
    .line 191
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->noneMatch(Ljava/util/function/Predicate;)Z

    .line 192
    .line 193
    .line 194
    move-result p0

    .line 195
    if-eqz p0, :cond_1

    .line 196
    .line 197
    sget-object p0, Losd;->d:Losd;

    .line 198
    .line 199
    return-object p0

    .line 200
    :cond_1
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 201
    .line 202
    .line 203
    move-result p0

    .line 204
    if-eq p0, v6, :cond_4

    .line 205
    .line 206
    if-eq p0, v3, :cond_3

    .line 207
    .line 208
    if-eq p0, v5, :cond_2

    .line 209
    .line 210
    sget-object p0, Losd;->d:Losd;

    .line 211
    .line 212
    return-object p0

    .line 213
    :cond_2
    sget-object p0, Losd;->b:Losd;

    .line 214
    .line 215
    return-object p0

    .line 216
    :cond_3
    sget-object p0, Losd;->f:Losd;

    .line 217
    .line 218
    return-object p0

    .line 219
    :cond_4
    sget-object p0, Losd;->e:Losd;

    .line 220
    .line 221
    return-object p0

    .line 222
    :pswitch_4
    check-cast p1, Ljava/lang/Void;

    .line 223
    .line 224
    sget-object p1, Liwf;->a:Locc;

    .line 225
    .line 226
    iget-object p0, p0, Lisx;->a:Ljava/lang/Object;

    .line 227
    .line 228
    sget-object p1, Liut;->d:Liut;

    .line 229
    .line 230
    check-cast p0, Livv;

    .line 231
    .line 232
    invoke-virtual {p0, p1}, Livv;->b(Liut;)V

    .line 233
    .line 234
    .line 235
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 236
    .line 237
    return-object p0

    .line 238
    :pswitch_5
    check-cast p1, Ljava/lang/Throwable;

    .line 239
    .line 240
    iget-object p0, p0, Lisx;->a:Ljava/lang/Object;

    .line 241
    .line 242
    sget-object v0, Liwf;->a:Locc;

    .line 243
    .line 244
    check-cast p0, Liwf;

    .line 245
    .line 246
    iget-object v1, p0, Liwf;->g:Lovu;

    .line 247
    .line 248
    iget-object p0, p0, Liwf;->f:Lskw;

    .line 249
    .line 250
    new-array v2, v6, [Ljava/lang/Object;

    .line 251
    .line 252
    aput-object p1, v2, v4

    .line 253
    .line 254
    const-string p1, "Rewriter.downloadFeature %s,%s failed due to %s"

    .line 255
    .line 256
    invoke-virtual {v0, p1, v1, p0, v2}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 257
    .line 258
    .line 259
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 260
    .line 261
    return-object p0

    .line 262
    :pswitch_6
    iget-object p0, p0, Lisx;->a:Ljava/lang/Object;

    .line 263
    .line 264
    check-cast p1, Lzyi;

    .line 265
    .line 266
    sget-object v0, Liwf;->a:Locc;

    .line 267
    .line 268
    check-cast p0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 269
    .line 270
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 271
    .line 272
    .line 273
    move-result-object p0

    .line 274
    check-cast p0, Lqib;

    .line 275
    .line 276
    if-eqz p0, :cond_5

    .line 277
    .line 278
    invoke-interface {p0}, Lqib;->b()V

    .line 279
    .line 280
    .line 281
    :cond_5
    iget-object p0, p1, Lzyi;->a:Lwyx;

    .line 282
    .line 283
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 284
    .line 285
    .line 286
    move-result-object p0

    .line 287
    new-instance p1, Lipi;

    .line 288
    .line 289
    invoke-direct {p1, v5}, Lipi;-><init>(I)V

    .line 290
    .line 291
    .line 292
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 293
    .line 294
    .line 295
    move-result-object p0

    .line 296
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 297
    .line 298
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 299
    .line 300
    .line 301
    move-result-object p0

    .line 302
    check-cast p0, Lwyx;

    .line 303
    .line 304
    return-object p0

    .line 305
    :pswitch_7
    iget-object p0, p0, Lisx;->a:Ljava/lang/Object;

    .line 306
    .line 307
    check-cast p0, Lfkj;

    .line 308
    .line 309
    iget-object p0, p0, Lfkj;->b:Ljava/lang/Object;

    .line 310
    .line 311
    check-cast p1, Ljava/lang/Integer;

    .line 312
    .line 313
    sget-object v0, Liwa;->a:Locc;

    .line 314
    .line 315
    check-cast p0, Liwa;

    .line 316
    .line 317
    iget-object p0, p0, Liwa;->f:Lskw;

    .line 318
    .line 319
    invoke-virtual {v0, v2, p0, p1}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 320
    .line 321
    .line 322
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 323
    .line 324
    .line 325
    move-result p0

    .line 326
    if-ne p0, v5, :cond_6

    .line 327
    .line 328
    move v4, v6

    .line 329
    :cond_6
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 330
    .line 331
    .line 332
    move-result-object p0

    .line 333
    return-object p0

    .line 334
    :pswitch_8
    check-cast p1, Ljava/lang/Void;

    .line 335
    .line 336
    sget-object p1, Liwa;->a:Locc;

    .line 337
    .line 338
    iget-object p0, p0, Lisx;->a:Ljava/lang/Object;

    .line 339
    .line 340
    sget-object p1, Liut;->d:Liut;

    .line 341
    .line 342
    check-cast p0, Livv;

    .line 343
    .line 344
    invoke-virtual {p0, p1}, Livv;->b(Liut;)V

    .line 345
    .line 346
    .line 347
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 348
    .line 349
    return-object p0

    .line 350
    :pswitch_9
    check-cast p1, Ljava/lang/Integer;

    .line 351
    .line 352
    iget-object p0, p0, Lisx;->a:Ljava/lang/Object;

    .line 353
    .line 354
    sget-object v0, Liwa;->a:Locc;

    .line 355
    .line 356
    move-object v1, p0

    .line 357
    check-cast v1, Liwa;

    .line 358
    .line 359
    iget-object v4, v1, Liwa;->f:Lskw;

    .line 360
    .line 361
    invoke-virtual {v0, v2, v4, p1}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 362
    .line 363
    .line 364
    iget-object v0, v1, Liwa;->i:Lwyx;

    .line 365
    .line 366
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 367
    .line 368
    .line 369
    move-result v1

    .line 370
    if-nez v1, :cond_7

    .line 371
    .line 372
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 373
    .line 374
    .line 375
    move-result-object v0

    .line 376
    new-instance v1, Lima;

    .line 377
    .line 378
    const/4 v2, 0x6

    .line 379
    invoke-direct {v1, p0, v2}, Lima;-><init>(Ljava/lang/Object;I)V

    .line 380
    .line 381
    .line 382
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->noneMatch(Ljava/util/function/Predicate;)Z

    .line 383
    .line 384
    .line 385
    move-result p0

    .line 386
    if-eqz p0, :cond_7

    .line 387
    .line 388
    sget-object p0, Losd;->d:Losd;

    .line 389
    .line 390
    return-object p0

    .line 391
    :cond_7
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 392
    .line 393
    .line 394
    move-result p0

    .line 395
    if-eq p0, v6, :cond_a

    .line 396
    .line 397
    if-eq p0, v3, :cond_9

    .line 398
    .line 399
    if-eq p0, v5, :cond_8

    .line 400
    .line 401
    sget-object p0, Losd;->d:Losd;

    .line 402
    .line 403
    return-object p0

    .line 404
    :cond_8
    sget-object p0, Losd;->b:Losd;

    .line 405
    .line 406
    return-object p0

    .line 407
    :cond_9
    sget-object p0, Losd;->f:Losd;

    .line 408
    .line 409
    return-object p0

    .line 410
    :cond_a
    sget-object p0, Losd;->e:Losd;

    .line 411
    .line 412
    return-object p0

    .line 413
    :pswitch_a
    check-cast p1, Ljava/lang/Throwable;

    .line 414
    .line 415
    iget-object p0, p0, Lisx;->a:Ljava/lang/Object;

    .line 416
    .line 417
    sget-object v0, Liwa;->a:Locc;

    .line 418
    .line 419
    check-cast p0, Liwa;

    .line 420
    .line 421
    const-string v1, "Proofreader.downloadFeature %s failed due to %s"

    .line 422
    .line 423
    iget-object p0, p0, Liwa;->f:Lskw;

    .line 424
    .line 425
    invoke-virtual {v0, v1, p0, p1}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 426
    .line 427
    .line 428
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 429
    .line 430
    return-object p0

    .line 431
    :pswitch_b
    iget-object p0, p0, Lisx;->a:Ljava/lang/Object;

    .line 432
    .line 433
    check-cast p1, Lzya;

    .line 434
    .line 435
    sget-object v0, Liwa;->a:Locc;

    .line 436
    .line 437
    check-cast p0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 438
    .line 439
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 440
    .line 441
    .line 442
    move-result-object p0

    .line 443
    check-cast p0, Lqib;

    .line 444
    .line 445
    if-eqz p0, :cond_b

    .line 446
    .line 447
    invoke-interface {p0}, Lqib;->b()V

    .line 448
    .line 449
    .line 450
    :cond_b
    iget-object p0, p1, Lzya;->a:Lwyx;

    .line 451
    .line 452
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 453
    .line 454
    .line 455
    move-result-object p0

    .line 456
    new-instance p1, Lipi;

    .line 457
    .line 458
    invoke-direct {p1, v3}, Lipi;-><init>(I)V

    .line 459
    .line 460
    .line 461
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 462
    .line 463
    .line 464
    move-result-object p0

    .line 465
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 466
    .line 467
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 468
    .line 469
    .line 470
    move-result-object p0

    .line 471
    check-cast p0, Lwyx;

    .line 472
    .line 473
    return-object p0

    .line 474
    :pswitch_c
    check-cast p1, Ljava/lang/Integer;

    .line 475
    .line 476
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 477
    .line 478
    .line 479
    move-result v0

    .line 480
    if-ne v0, v5, :cond_c

    .line 481
    .line 482
    iget-object p0, p0, Lisx;->a:Ljava/lang/Object;

    .line 483
    .line 484
    check-cast p0, Liwa;

    .line 485
    .line 486
    iget-object v0, p0, Liwa;->h:Ljava/lang/String;

    .line 487
    .line 488
    iget v1, p0, Liwa;->j:I

    .line 489
    .line 490
    iget-object p0, p0, Liwa;->c:Livu;

    .line 491
    .line 492
    iput-object v0, p0, Livu;->f:Ljava/lang/String;

    .line 493
    .line 494
    iput v1, p0, Livu;->h:I

    .line 495
    .line 496
    iget-object p0, p0, Livu;->d:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 497
    .line 498
    invoke-virtual {p0, v6}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 499
    .line 500
    .line 501
    goto/16 :goto_0

    .line 502
    .line 503
    :pswitch_d
    check-cast p1, Ljava/lang/Throwable;

    .line 504
    .line 505
    sget p1, Livr;->d:I

    .line 506
    .line 507
    iget-object p0, p0, Lisx;->a:Ljava/lang/Object;

    .line 508
    .line 509
    invoke-static {p0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 510
    .line 511
    .line 512
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 513
    .line 514
    return-object p0

    .line 515
    :pswitch_e
    check-cast p1, Leqs;

    .line 516
    .line 517
    iget-object p1, p1, Leqs;->a:Lwyx;

    .line 518
    .line 519
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 520
    .line 521
    .line 522
    move-result-object p1

    .line 523
    iget-object p0, p0, Lisx;->a:Ljava/lang/Object;

    .line 524
    .line 525
    new-instance v0, Livj;

    .line 526
    .line 527
    invoke-direct {v0, p0, v4}, Livj;-><init>(Ljava/lang/Object;I)V

    .line 528
    .line 529
    .line 530
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 531
    .line 532
    .line 533
    move-result-object p0

    .line 534
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 535
    .line 536
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 537
    .line 538
    .line 539
    move-result-object p0

    .line 540
    check-cast p0, Lwyx;

    .line 541
    .line 542
    return-object p0

    .line 543
    :pswitch_f
    check-cast p1, Lacdj;

    .line 544
    .line 545
    sget-object p1, Litj;->a:Lxhg;

    .line 546
    .line 547
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 548
    .line 549
    .line 550
    move-result-object p1

    .line 551
    check-cast p1, Lxhd;

    .line 552
    .line 553
    const/16 v0, 0x108

    .line 554
    .line 555
    const-string v1, "NgaDataShareClient.java"

    .line 556
    .line 557
    const-string v2, "com/google/android/apps/inputmethod/libs/nga/impl/service/NgaDataShareClient"

    .line 558
    .line 559
    const-string v3, "handleDataShareHelperTask"

    .line 560
    .line 561
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 562
    .line 563
    .line 564
    move-result-object p1

    .line 565
    check-cast p1, Lxhd;

    .line 566
    .line 567
    const-string v0, "No %s handler. [SDG]"

    .line 568
    .line 569
    iget-object p0, p0, Lisx;->a:Ljava/lang/Object;

    .line 570
    .line 571
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 572
    .line 573
    .line 574
    sget-object p0, Labhn;->a:Labhn;

    .line 575
    .line 576
    return-object p0

    .line 577
    :pswitch_10
    check-cast p1, Ljava/lang/Throwable;

    .line 578
    .line 579
    sget-object v0, Lite;->a:Lxhg;

    .line 580
    .line 581
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 582
    .line 583
    .line 584
    move-result-object v0

    .line 585
    check-cast v0, Lxhd;

    .line 586
    .line 587
    const/16 v1, 0x98

    .line 588
    .line 589
    const-string v2, "NgaContextHelper.java"

    .line 590
    .line 591
    const-string v3, "com/google/android/apps/inputmethod/libs/nga/impl/service/NgaContextHelper"

    .line 592
    .line 593
    const-string v4, "buildOrationContext"

    .line 594
    .line 595
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 596
    .line 597
    .line 598
    move-result-object v0

    .line 599
    check-cast v0, Lxhd;

    .line 600
    .line 601
    invoke-virtual {p1}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 602
    .line 603
    .line 604
    move-result-object p1

    .line 605
    const-string v1, "Failed to get supported emoji concepts due to error: %s. [SDG]"

    .line 606
    .line 607
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 608
    .line 609
    .line 610
    iget-object p0, p0, Lisx;->a:Ljava/lang/Object;

    .line 611
    .line 612
    check-cast p0, Laawz;

    .line 613
    .line 614
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 615
    .line 616
    .line 617
    move-result-object p0

    .line 618
    check-cast p0, Letd;

    .line 619
    .line 620
    goto :goto_3

    .line 621
    :pswitch_11
    iget-object p0, p0, Lisx;->a:Ljava/lang/Object;

    .line 622
    .line 623
    check-cast p0, Lite;

    .line 624
    .line 625
    iget-object p0, p0, Lite;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 626
    .line 627
    check-cast p1, Lzzx;

    .line 628
    .line 629
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 630
    .line 631
    .line 632
    goto :goto_0

    .line 633
    :pswitch_12
    iget-object p0, p0, Lisx;->a:Ljava/lang/Object;

    .line 634
    .line 635
    check-cast p0, Lmbk;

    .line 636
    .line 637
    iget-object p0, p0, Lmbk;->b:Ljava/lang/Object;

    .line 638
    .line 639
    check-cast p1, Lzzx;

    .line 640
    .line 641
    check-cast p0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 642
    .line 643
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 644
    .line 645
    .line 646
    :cond_c
    :goto_0
    move-object p0, p1

    .line 647
    goto :goto_3

    .line 648
    :pswitch_13
    check-cast p1, Lzzx;

    .line 649
    .line 650
    iget-object p0, p0, Lisx;->a:Ljava/lang/Object;

    .line 651
    .line 652
    check-cast p0, Lkxs;

    .line 653
    .line 654
    iget-object v0, p0, Lkxs;->b:Ljava/lang/String;

    .line 655
    .line 656
    iget-object p0, p0, Lkxs;->c:Ljava/lang/String;

    .line 657
    .line 658
    invoke-virtual {p1}, Lzzx;->q()Z

    .line 659
    .line 660
    .line 661
    move-result v1

    .line 662
    if-eqz v1, :cond_d

    .line 663
    .line 664
    iget-object p1, p1, Lzzx;->b:Ljava/lang/Object;

    .line 665
    .line 666
    check-cast p1, Lcom/google/android/keyboard/client/delight5/ConceptPredictionApi;

    .line 667
    .line 668
    invoke-virtual {p1, v0, p0}, Lcom/google/android/keyboard/client/delight5/ConceptPredictionApi;->conceptPredictionSetUserPreferenceForConcept(Ljava/lang/String;Ljava/lang/String;)V

    .line 669
    .line 670
    .line 671
    :cond_d
    const/4 p0, 0x0

    .line 672
    goto :goto_3

    .line 673
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 674
    .line 675
    .line 676
    move-result v1

    .line 677
    if-eqz v1, :cond_f

    .line 678
    .line 679
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 680
    .line 681
    .line 682
    move-result-object v1

    .line 683
    check-cast v1, Ljava/lang/String;

    .line 684
    .line 685
    invoke-virtual {p0, v1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 686
    .line 687
    .line 688
    move-result-object v2

    .line 689
    check-cast v2, Lozf;

    .line 690
    .line 691
    if-eqz v2, :cond_e

    .line 692
    .line 693
    invoke-virtual {v0, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 694
    .line 695
    .line 696
    goto :goto_2

    .line 697
    :cond_e
    sget-object v2, Ljaf;->a:Lxhg;

    .line 698
    .line 699
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 700
    .line 701
    .line 702
    move-result-object v2

    .line 703
    check-cast v2, Lxhd;

    .line 704
    .line 705
    const/16 v3, 0xd8

    .line 706
    .line 707
    const-string v4, "EmojiKitchenGemmaSearchResultRanker.java"

    .line 708
    .line 709
    const-string v5, "com/google/android/apps/inputmethod/libs/search/contentsuggestion/EmojiKitchenGemmaSearchResultRanker"

    .line 710
    .line 711
    const-string v6, "convertRankerResponseToImages"

    .line 712
    .line 713
    invoke-interface {v2, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 714
    .line 715
    .line 716
    move-result-object v2

    .line 717
    check-cast v2, Lxhd;

    .line 718
    .line 719
    const-string v3, "No image found for candidate id: %s"

    .line 720
    .line 721
    invoke-interface {v2, v3, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 722
    .line 723
    .line 724
    :goto_2
    goto :goto_1

    .line 725
    :cond_f
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 726
    .line 727
    .line 728
    move-result-object p0

    .line 729
    :cond_10
    :goto_3
    return-object p0

    .line 730
    nop

    .line 731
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
