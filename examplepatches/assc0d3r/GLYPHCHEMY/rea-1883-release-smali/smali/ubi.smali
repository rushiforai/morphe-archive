.class public final synthetic Lubi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lubi;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lubi;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 10

    .line 1
    iget v0, p0, Lubi;->$cid:I

    .line 2
    .line 3
    const-string v1, "SharedFileManager"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    check-cast p1, Ljava/lang/Void;

    .line 10
    .line 11
    iget-object p0, p0, Lubi;->a:Ljava/lang/Object;

    .line 12
    .line 13
    goto/16 :goto_5

    .line 14
    .line 15
    :pswitch_0
    check-cast p1, Ljava/lang/Void;

    .line 16
    .line 17
    iget-object p0, p0, Lubi;->a:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p0, Lvfx;

    .line 20
    .line 21
    iget-object p0, p0, Lvfx;->f:Lwsj;

    .line 22
    .line 23
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lycb;

    .line 28
    .line 29
    invoke-static {p0}, Lxku;->aj(Lycb;)Lycb;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    return-object p0

    .line 34
    :pswitch_1
    check-cast p1, Lvdj;

    .line 35
    .line 36
    invoke-static {p1}, Lvfu;->b(Lvdj;)Lvfv;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    iget-object p0, p0, Lubi;->a:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast p0, Lvfu;

    .line 43
    .line 44
    invoke-virtual {p0, p1}, Lvfu;->d(Lvfv;)Lycb;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    return-object p0

    .line 49
    :pswitch_2
    check-cast p1, Lvfv;

    .line 50
    .line 51
    iget-object p0, p0, Lubi;->a:Ljava/lang/Object;

    .line 52
    .line 53
    check-cast p0, Lvfu;

    .line 54
    .line 55
    invoke-virtual {p0, p1}, Lvfu;->d(Lvfv;)Lycb;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    return-object p0

    .line 60
    :pswitch_3
    check-cast p1, Lvfv;

    .line 61
    .line 62
    iget-object p0, p0, Lubi;->a:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast p0, Lvfu;

    .line 65
    .line 66
    invoke-virtual {p0, p1}, Lvfu;->d(Lvfv;)Lycb;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    return-object p0

    .line 71
    :pswitch_4
    check-cast p1, Lwyx;

    .line 72
    .line 73
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 74
    .line 75
    .line 76
    move-result v0

    .line 77
    if-eqz v0, :cond_0

    .line 78
    .line 79
    sget-object p0, Lybx;->a:Lycb;

    .line 80
    .line 81
    return-object p0

    .line 82
    :cond_0
    iget-object p0, p0, Lubi;->a:Ljava/lang/Object;

    .line 83
    .line 84
    move-object v0, p0

    .line 85
    check-cast v0, Luxt;

    .line 86
    .line 87
    iget-object v1, v0, Luxt;->g:Lactd;

    .line 88
    .line 89
    invoke-interface {v1}, Lactd;->get()Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    check-cast v1, Ladpb;

    .line 94
    .line 95
    sget-object v3, Ladpa;->a:Ladpa;

    .line 96
    .line 97
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 98
    .line 99
    .line 100
    move-result-object v3

    .line 101
    invoke-virtual {p1}, Lwyx;->size()I

    .line 102
    .line 103
    .line 104
    move-result v4

    .line 105
    invoke-virtual {v3}, Laawz;->O()V

    .line 106
    .line 107
    .line 108
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 109
    .line 110
    check-cast v5, Ladpa;

    .line 111
    .line 112
    iget v6, v5, Ladpa;->b:I

    .line 113
    .line 114
    or-int/lit8 v6, v6, 0x2

    .line 115
    .line 116
    iput v6, v5, Ladpa;->b:I

    .line 117
    .line 118
    iput v4, v5, Ladpa;->e:I

    .line 119
    .line 120
    invoke-virtual {v3}, Laawz;->O()V

    .line 121
    .line 122
    .line 123
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 124
    .line 125
    check-cast v4, Ladpa;

    .line 126
    .line 127
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    iput-object v1, v4, Ladpa;->d:Ladpb;

    .line 131
    .line 132
    iget v5, v4, Ladpa;->b:I

    .line 133
    .line 134
    const/4 v6, 0x1

    .line 135
    or-int/2addr v5, v6

    .line 136
    iput v5, v4, Ladpa;->b:I

    .line 137
    .line 138
    new-instance v4, Ljava/util/HashSet;

    .line 139
    .line 140
    invoke-direct {v4}, Ljava/util/HashSet;-><init>()V

    .line 141
    .line 142
    .line 143
    move v5, v2

    .line 144
    :goto_0
    iget-object v7, v1, Ladpb;->b:Laaxl;

    .line 145
    .line 146
    invoke-interface {v7}, Laaxl;->size()I

    .line 147
    .line 148
    .line 149
    move-result v7

    .line 150
    if-ge v5, v7, :cond_2

    .line 151
    .line 152
    iget-object v7, v1, Ladpb;->b:Laaxl;

    .line 153
    .line 154
    invoke-interface {v7, v5}, Laaxl;->d(I)I

    .line 155
    .line 156
    .line 157
    move-result v7

    .line 158
    invoke-static {v7}, Lzzh;->c(I)I

    .line 159
    .line 160
    .line 161
    move-result v7

    .line 162
    if-nez v7, :cond_1

    .line 163
    .line 164
    move v7, v6

    .line 165
    :cond_1
    add-int/lit8 v7, v7, -0x1

    .line 166
    .line 167
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 168
    .line 169
    .line 170
    move-result-object v7

    .line 171
    invoke-interface {v4, v7}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 172
    .line 173
    .line 174
    add-int/lit8 v5, v5, 0x1

    .line 175
    .line 176
    goto :goto_0

    .line 177
    :cond_2
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 178
    .line 179
    .line 180
    move-result v1

    .line 181
    :goto_1
    if-ge v2, v1, :cond_6

    .line 182
    .line 183
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    move-result-object v5

    .line 187
    check-cast v5, Ladoz;

    .line 188
    .line 189
    iget v7, v5, Ladoz;->d:I

    .line 190
    .line 191
    invoke-static {v7}, Lzzh;->c(I)I

    .line 192
    .line 193
    .line 194
    move-result v7

    .line 195
    if-nez v7, :cond_3

    .line 196
    .line 197
    move v7, v6

    .line 198
    :cond_3
    add-int/lit8 v7, v7, -0x1

    .line 199
    .line 200
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 201
    .line 202
    .line 203
    move-result-object v7

    .line 204
    invoke-interface {v4, v7}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 205
    .line 206
    .line 207
    move-result v7

    .line 208
    if-eqz v7, :cond_5

    .line 209
    .line 210
    invoke-virtual {v3}, Laawz;->O()V

    .line 211
    .line 212
    .line 213
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 214
    .line 215
    check-cast v7, Ladpa;

    .line 216
    .line 217
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 218
    .line 219
    .line 220
    iget-object v8, v7, Ladpa;->c:Laaxu;

    .line 221
    .line 222
    invoke-interface {v8}, Laaxu;->c()Z

    .line 223
    .line 224
    .line 225
    move-result v9

    .line 226
    if-nez v9, :cond_4

    .line 227
    .line 228
    invoke-static {v8}, Laaxe;->E(Laaxu;)Laaxu;

    .line 229
    .line 230
    .line 231
    move-result-object v8

    .line 232
    iput-object v8, v7, Ladpa;->c:Laaxu;

    .line 233
    .line 234
    :cond_4
    iget-object v7, v7, Ladpa;->c:Laaxu;

    .line 235
    .line 236
    invoke-interface {v7, v5}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 237
    .line 238
    .line 239
    :cond_5
    add-int/lit8 v2, v2, 0x1

    .line 240
    .line 241
    goto :goto_1

    .line 242
    :cond_6
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 243
    .line 244
    .line 245
    move-result-object v1

    .line 246
    check-cast v1, Ladpa;

    .line 247
    .line 248
    iget-object v2, v0, Luxt;->a:Luwg;

    .line 249
    .line 250
    invoke-static {}, Luwd;->a()Luwc;

    .line 251
    .line 252
    .line 253
    move-result-object v3

    .line 254
    sget-object v4, Ladrf;->a:Ladrf;

    .line 255
    .line 256
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 257
    .line 258
    .line 259
    move-result-object v4

    .line 260
    invoke-virtual {v4}, Laawz;->O()V

    .line 261
    .line 262
    .line 263
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 264
    .line 265
    check-cast v5, Ladrf;

    .line 266
    .line 267
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 268
    .line 269
    .line 270
    iput-object v1, v5, Ladrf;->m:Ladpa;

    .line 271
    .line 272
    iget v1, v5, Ladrf;->b:I

    .line 273
    .line 274
    const/high16 v6, 0x10000

    .line 275
    .line 276
    or-int/2addr v1, v6

    .line 277
    iput v1, v5, Ladrf;->b:I

    .line 278
    .line 279
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 280
    .line 281
    .line 282
    move-result-object v1

    .line 283
    check-cast v1, Ladrf;

    .line 284
    .line 285
    invoke-virtual {v3, v1}, Luwc;->g(Ladrf;)V

    .line 286
    .line 287
    .line 288
    invoke-virtual {v3}, Luwc;->a()Luwd;

    .line 289
    .line 290
    .line 291
    move-result-object v1

    .line 292
    invoke-virtual {v2, v1}, Luwg;->a(Luwd;)Lycb;

    .line 293
    .line 294
    .line 295
    move-result-object v1

    .line 296
    new-instance v2, Ltci;

    .line 297
    .line 298
    const/16 v3, 0xf

    .line 299
    .line 300
    invoke-direct {v2, p0, p1, v3}, Ltci;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 301
    .line 302
    .line 303
    iget-object p0, v0, Luxt;->c:Ljava/util/concurrent/Executor;

    .line 304
    .line 305
    invoke-static {v1, v2, p0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 306
    .line 307
    .line 308
    move-result-object p0

    .line 309
    return-object p0

    .line 310
    :pswitch_5
    check-cast p1, Luti;

    .line 311
    .line 312
    iget-object p0, p0, Lubi;->a:Ljava/lang/Object;

    .line 313
    .line 314
    check-cast p0, Lutk;

    .line 315
    .line 316
    invoke-virtual {p0, p1}, Lutk;->a(Luti;)Lycb;

    .line 317
    .line 318
    .line 319
    move-result-object p0

    .line 320
    return-object p0

    .line 321
    :pswitch_6
    check-cast p1, Ljava/util/Map;

    .line 322
    .line 323
    iget-object p0, p0, Lubi;->a:Ljava/lang/Object;

    .line 324
    .line 325
    invoke-interface {p0, p1}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 326
    .line 327
    .line 328
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 329
    .line 330
    .line 331
    move-result-object p0

    .line 332
    return-object p0

    .line 333
    :pswitch_7
    check-cast p1, Ljava/lang/Boolean;

    .line 334
    .line 335
    iget-object p0, p0, Lubi;->a:Ljava/lang/Object;

    .line 336
    .line 337
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 338
    .line 339
    .line 340
    move-result-object p0

    .line 341
    return-object p0

    .line 342
    :pswitch_8
    check-cast p1, Ljava/util/List;

    .line 343
    .line 344
    new-instance v0, Ljava/util/ArrayList;

    .line 345
    .line 346
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 347
    .line 348
    .line 349
    sget-object v1, Lwpr;->a:Lwpr;

    .line 350
    .line 351
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 352
    .line 353
    .line 354
    move-result-object p1

    .line 355
    :goto_2
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 356
    .line 357
    .line 358
    move-result v2

    .line 359
    if-eqz v2, :cond_8

    .line 360
    .line 361
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 362
    .line 363
    .line 364
    move-result-object v2

    .line 365
    check-cast v2, Ltwu;

    .line 366
    .line 367
    if-eqz v2, :cond_7

    .line 368
    .line 369
    iget-object v3, v2, Ltwu;->c:Ljava/lang/String;

    .line 370
    .line 371
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 372
    .line 373
    .line 374
    move-result v3

    .line 375
    if-nez v3, :cond_7

    .line 376
    .line 377
    iget-object v3, p0, Lubi;->a:Ljava/lang/Object;

    .line 378
    .line 379
    new-instance v4, Ltwm;

    .line 380
    .line 381
    invoke-direct {v4}, Ltwm;-><init>()V

    .line 382
    .line 383
    .line 384
    invoke-virtual {v4, v2}, Ltwm;->b(Ltwu;)V

    .line 385
    .line 386
    .line 387
    iput-object v1, v4, Ltwm;->b:Lwrk;

    .line 388
    .line 389
    invoke-virtual {v4}, Ltwm;->a()Ltwn;

    .line 390
    .line 391
    .line 392
    move-result-object v4

    .line 393
    check-cast v3, Lya;

    .line 394
    .line 395
    iget-object v5, v3, Lya;->a:Ljava/lang/Object;

    .line 396
    .line 397
    check-cast v5, Ltyt;

    .line 398
    .line 399
    invoke-virtual {v5, v4}, Ltyt;->c(Ltwn;)Lycb;

    .line 400
    .line 401
    .line 402
    move-result-object v4

    .line 403
    iget-object v2, v2, Ltwu;->c:Ljava/lang/String;

    .line 404
    .line 405
    invoke-virtual {v3, v4, v2, v1, v1}, Lya;->o(Lycb;Ljava/lang/String;Lwrk;Lwrk;)V

    .line 406
    .line 407
    .line 408
    invoke-interface {v0, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 409
    .line 410
    .line 411
    :cond_7
    goto :goto_2

    .line 412
    :cond_8
    invoke-static {v0}, Lvki;->J(Ljava/lang/Iterable;)Lucg;

    .line 413
    .line 414
    .line 415
    move-result-object p0

    .line 416
    new-instance p1, Lryv;

    .line 417
    .line 418
    const/4 v1, 0x7

    .line 419
    invoke-direct {p1, v0, v1}, Lryv;-><init>(Ljava/lang/Object;I)V

    .line 420
    .line 421
    .line 422
    sget-object v0, Lyav;->a:Lyav;

    .line 423
    .line 424
    invoke-virtual {p0, p1, v0}, Lucg;->x(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 425
    .line 426
    .line 427
    move-result-object p0

    .line 428
    return-object p0

    .line 429
    :pswitch_9
    check-cast p1, Ljava/lang/Void;

    .line 430
    .line 431
    iget-object p0, p0, Lubi;->a:Ljava/lang/Object;

    .line 432
    .line 433
    check-cast p0, Ljava/lang/Throwable;

    .line 434
    .line 435
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 436
    .line 437
    .line 438
    move-result-object p0

    .line 439
    return-object p0

    .line 440
    :pswitch_a
    check-cast p1, Ljava/io/IOException;

    .line 441
    .line 442
    iget-object p0, p0, Lubi;->a:Ljava/lang/Object;

    .line 443
    .line 444
    check-cast p0, Ltxe;

    .line 445
    .line 446
    invoke-virtual {p0, p1}, Ltxe;->addSuppressed(Ljava/lang/Throwable;)V

    .line 447
    .line 448
    .line 449
    sget-object p0, Lybx;->a:Lycb;

    .line 450
    .line 451
    return-object p0

    .line 452
    :pswitch_b
    check-cast p1, Ljava/lang/Void;

    .line 453
    .line 454
    iget-object p0, p0, Lubi;->a:Ljava/lang/Object;

    .line 455
    .line 456
    check-cast p0, Ljava/lang/Throwable;

    .line 457
    .line 458
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 459
    .line 460
    .line 461
    move-result-object p0

    .line 462
    return-object p0

    .line 463
    :pswitch_c
    check-cast p1, Ljava/io/IOException;

    .line 464
    .line 465
    iget-object p0, p0, Lubi;->a:Ljava/lang/Object;

    .line 466
    .line 467
    check-cast p0, Ltxe;

    .line 468
    .line 469
    invoke-virtual {p0, p1}, Ltxe;->addSuppressed(Ljava/lang/Throwable;)V

    .line 470
    .line 471
    .line 472
    sget-object p0, Lybx;->a:Lycb;

    .line 473
    .line 474
    return-object p0

    .line 475
    :pswitch_d
    check-cast p1, Ljava/lang/Boolean;

    .line 476
    .line 477
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 478
    .line 479
    .line 480
    move-result p1

    .line 481
    if-nez p1, :cond_9

    .line 482
    .line 483
    iget-object p0, p0, Lubi;->a:Ljava/lang/Object;

    .line 484
    .line 485
    const-string p1, "%s: Unable to write back subscription for file entry with %s"

    .line 486
    .line 487
    invoke-static {p1, v1, p0}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 488
    .line 489
    .line 490
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 491
    .line 492
    new-instance p1, Lybx;

    .line 493
    .line 494
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 495
    .line 496
    .line 497
    goto :goto_4

    .line 498
    :cond_9
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 499
    .line 500
    new-instance p1, Lybx;

    .line 501
    .line 502
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 503
    .line 504
    .line 505
    goto :goto_4

    .line 506
    :pswitch_e
    check-cast p1, Lubw;

    .line 507
    .line 508
    iget-object p0, p0, Lubi;->a:Ljava/lang/Object;

    .line 509
    .line 510
    const-string v0, "%s: Start download called on file that doesn\'t exist. Key = %s!"

    .line 511
    .line 512
    invoke-static {v0, v1, p0}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 513
    .line 514
    .line 515
    invoke-static {}, Ltxe;->a()Ltxc;

    .line 516
    .line 517
    .line 518
    move-result-object p0

    .line 519
    sget-object v0, Ltxd;->w:Ltxd;

    .line 520
    .line 521
    iput-object v0, p0, Ltxc;->a:Ltxd;

    .line 522
    .line 523
    iput-object p1, p0, Ltxc;->c:Ljava/lang/Throwable;

    .line 524
    .line 525
    invoke-virtual {p0}, Ltxc;->a()Ltxe;

    .line 526
    .line 527
    .line 528
    move-result-object p0

    .line 529
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 530
    .line 531
    .line 532
    move-result-object p0

    .line 533
    return-object p0

    .line 534
    :pswitch_f
    check-cast p1, Ljava/util/List;

    .line 535
    .line 536
    new-instance v0, Ljava/util/ArrayList;

    .line 537
    .line 538
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 539
    .line 540
    .line 541
    iget-object p0, p0, Lubi;->a:Ljava/lang/Object;

    .line 542
    .line 543
    :try_start_0
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 544
    .line 545
    .line 546
    move-result-object p1

    .line 547
    :goto_3
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 548
    .line 549
    .line 550
    move-result v1

    .line 551
    if-eqz v1, :cond_a

    .line 552
    .line 553
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 554
    .line 555
    .line 556
    move-result-object v1

    .line 557
    check-cast v1, Ltya;

    .line 558
    .line 559
    move-object v2, p0

    .line 560
    check-cast v2, Lubv;

    .line 561
    .line 562
    invoke-virtual {v2, v1}, Lubv;->a(Ltya;)Lycb;

    .line 563
    .line 564
    .line 565
    move-result-object v1

    .line 566
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 567
    .line 568
    .line 569
    goto :goto_3

    .line 570
    :catch_0
    :cond_a
    invoke-static {v0}, Lvki;->J(Ljava/lang/Iterable;)Lucg;

    .line 571
    .line 572
    .line 573
    move-result-object p1

    .line 574
    new-instance v0, Lgqq;

    .line 575
    .line 576
    const/16 v1, 0x12

    .line 577
    .line 578
    invoke-direct {v0, p0, v1}, Lgqq;-><init>(Ljava/lang/Object;I)V

    .line 579
    .line 580
    .line 581
    check-cast p0, Lubv;

    .line 582
    .line 583
    iget-object p0, p0, Lubv;->i:Ljava/lang/Object;

    .line 584
    .line 585
    invoke-virtual {p1, v0, p0}, Lucg;->y(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 586
    .line 587
    .line 588
    move-result-object p0

    .line 589
    return-object p0

    .line 590
    :pswitch_10
    check-cast p1, Ltyb;

    .line 591
    .line 592
    if-nez p1, :cond_b

    .line 593
    .line 594
    iget-object p0, p0, Lubi;->a:Ljava/lang/Object;

    .line 595
    .line 596
    const-string p1, "%s: getSharedFile called on file that doesn\'t exist! Key = %s"

    .line 597
    .line 598
    invoke-static {p1, v1, p0}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 599
    .line 600
    .line 601
    new-instance p0, Lubw;

    .line 602
    .line 603
    invoke-direct {p0}, Lubw;-><init>()V

    .line 604
    .line 605
    .line 606
    new-instance p1, Lyco;

    .line 607
    .line 608
    invoke-direct {p1, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 609
    .line 610
    .line 611
    :goto_4
    move-object p0, p1

    .line 612
    return-object p0

    .line 613
    :cond_b
    new-instance p0, Lybx;

    .line 614
    .line 615
    invoke-direct {p0, p1}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 616
    .line 617
    .line 618
    return-object p0

    .line 619
    :pswitch_11
    check-cast p1, Ljava/lang/Void;

    .line 620
    .line 621
    new-instance p1, Ltyp;

    .line 622
    .line 623
    const/16 v0, 0x11

    .line 624
    .line 625
    invoke-direct {p1, v0}, Ltyp;-><init>(I)V

    .line 626
    .line 627
    .line 628
    iget-object p0, p0, Lubi;->a:Ljava/lang/Object;

    .line 629
    .line 630
    check-cast p0, Lubm;

    .line 631
    .line 632
    iget-object v0, p0, Lubm;->a:Ljava/util/concurrent/Executor;

    .line 633
    .line 634
    iget-object p0, p0, Lubm;->b:Lvow;

    .line 635
    .line 636
    invoke-virtual {p0, p1, v0}, Lvow;->a(Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 637
    .line 638
    .line 639
    move-result-object p0

    .line 640
    goto :goto_6

    .line 641
    :pswitch_12
    check-cast p1, Ljava/lang/Void;

    .line 642
    .line 643
    iget-object p0, p0, Lubi;->a:Ljava/lang/Object;

    .line 644
    .line 645
    check-cast p0, Lubk;

    .line 646
    .line 647
    iget-object p1, p0, Lubk;->f:Lwrk;

    .line 648
    .line 649
    iget-object v0, p0, Lubk;->b:Landroid/content/Context;

    .line 650
    .line 651
    const-string v1, "gms_icing_mdd_manager_metadata"

    .line 652
    .line 653
    invoke-static {v0, v1, p1}, Lvki;->K(Landroid/content/Context;Ljava/lang/String;Lwrk;)Landroid/content/SharedPreferences;

    .line 654
    .line 655
    .line 656
    move-result-object p1

    .line 657
    const-string v0, "gms_icing_mdd_reset_trigger"

    .line 658
    .line 659
    invoke-interface {p1, v0}, Landroid/content/SharedPreferences;->contains(Ljava/lang/String;)Z

    .line 660
    .line 661
    .line 662
    move-result v1

    .line 663
    if-nez v1, :cond_c

    .line 664
    .line 665
    invoke-interface {p1}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 666
    .line 667
    .line 668
    move-result-object v1

    .line 669
    iget-object v3, p0, Lubk;->i:Ltxg;

    .line 670
    .line 671
    invoke-interface {v3}, Ltxg;->G()V

    .line 672
    .line 673
    .line 674
    invoke-interface {v1, v0, v2}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    .line 675
    .line 676
    .line 677
    move-result-object v1

    .line 678
    invoke-interface {v1}, Landroid/content/SharedPreferences$Editor;->commit()Z

    .line 679
    .line 680
    .line 681
    :cond_c
    invoke-interface {p1, v0, v2}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    .line 682
    .line 683
    .line 684
    move-result v1

    .line 685
    iget-object v3, p0, Lubk;->i:Ltxg;

    .line 686
    .line 687
    invoke-interface {v3}, Ltxg;->G()V

    .line 688
    .line 689
    .line 690
    if-gez v1, :cond_d

    .line 691
    .line 692
    invoke-interface {p1}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 693
    .line 694
    .line 695
    move-result-object p1

    .line 696
    invoke-interface {p1, v0, v2}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    .line 697
    .line 698
    .line 699
    move-result-object p1

    .line 700
    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->commit()Z

    .line 701
    .line 702
    .line 703
    sget p1, Lucy;->a:I

    .line 704
    .line 705
    invoke-virtual {p0}, Lubk;->a()Lycb;

    .line 706
    .line 707
    .line 708
    move-result-object p0

    .line 709
    goto :goto_6

    .line 710
    :cond_d
    sget-object p0, Lybx;->a:Lycb;

    .line 711
    .line 712
    goto :goto_6

    .line 713
    :pswitch_13
    check-cast p1, Ljava/lang/Void;

    .line 714
    .line 715
    iget-object p0, p0, Lubi;->a:Ljava/lang/Object;

    .line 716
    .line 717
    move-object p1, p0

    .line 718
    check-cast p1, Lubk;

    .line 719
    .line 720
    iget-object v0, p1, Lubk;->e:Lubx;

    .line 721
    .line 722
    invoke-interface {v0}, Lubx;->a()Lycb;

    .line 723
    .line 724
    .line 725
    move-result-object v0

    .line 726
    new-instance v1, Lsnv;

    .line 727
    .line 728
    const/16 v2, 0x10

    .line 729
    .line 730
    invoke-direct {v1, p0, v2}, Lsnv;-><init>(Ljava/lang/Object;I)V

    .line 731
    .line 732
    .line 733
    iget-object p0, p1, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 734
    .line 735
    invoke-static {v0, v1, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 736
    .line 737
    .line 738
    move-result-object p0

    .line 739
    goto :goto_6

    .line 740
    :goto_5
    :try_start_1
    move-object p1, p0

    .line 741
    check-cast p1, Lvnn;

    .line 742
    .line 743
    iget-object p1, p1, Lvnn;->e:Lysr;

    .line 744
    .line 745
    check-cast p0, Lvnn;

    .line 746
    .line 747
    iget-object p0, p0, Lvnn;->a:Landroid/net/Uri;

    .line 748
    .line 749
    invoke-virtual {p1, p0}, Lysr;->l(Landroid/net/Uri;)V

    .line 750
    .line 751
    .line 752
    sget-object p0, Lybx;->a:Lycb;
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1

    .line 753
    .line 754
    goto :goto_6

    .line 755
    :catch_1
    move-exception p0

    .line 756
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 757
    .line 758
    .line 759
    move-result-object p0

    .line 760
    :goto_6
    return-object p0

    .line 761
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
