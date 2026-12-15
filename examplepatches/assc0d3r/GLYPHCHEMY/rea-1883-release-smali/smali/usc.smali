.class public final Lusc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final synthetic $cid:I

.field private final a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lusc;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lusc;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic get()Ljava/lang/Object;
    .locals 5

    .line 1
    iget v0, p0, Lusc;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, 0x0

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lusc;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Luch;

    .line 12
    .line 13
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    sget-object v0, Labxe;->a:Labxe;

    .line 18
    .line 19
    iget-object v0, v0, Labxe;->b:Labxf;

    .line 20
    .line 21
    sget-object v0, Labxf;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 22
    .line 23
    invoke-virtual {v0, v3}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    if-nez v0, :cond_4

    .line 28
    .line 29
    const-string v0, "45684409"

    .line 30
    .line 31
    sget-object v1, Labxf;->a:Lvfc;

    .line 32
    .line 33
    invoke-virtual {v1, v3, v0, v2}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    goto/16 :goto_1

    .line 38
    .line 39
    :pswitch_0
    iget-object p0, p0, Lusc;->a:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast p0, Luch;

    .line 42
    .line 43
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    sget-object v0, Labwe;->a:Labwe;

    .line 48
    .line 49
    iget-object v0, v0, Labwe;->b:Labwf;

    .line 50
    .line 51
    sget-object v0, Labwf;->a:Lveu;

    .line 52
    .line 53
    invoke-interface {v0, p0}, Lveu;->je(Landroid/content/Context;)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    check-cast p0, Ladql;

    .line 58
    .line 59
    return-object p0

    .line 60
    :pswitch_1
    iget-object p0, p0, Lusc;->a:Ljava/lang/Object;

    .line 61
    .line 62
    check-cast p0, Luch;

    .line 63
    .line 64
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    sget-object v0, Labws;->a:Labws;

    .line 69
    .line 70
    iget-object v0, v0, Labws;->b:Labwt;

    .line 71
    .line 72
    sget-object v0, Labwt;->a:Lveg;

    .line 73
    .line 74
    invoke-virtual {v0, p0}, Lveg;->k(Landroid/content/Context;)Z

    .line 75
    .line 76
    .line 77
    move-result p0

    .line 78
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    return-object p0

    .line 83
    :pswitch_2
    iget-object p0, p0, Lusc;->a:Ljava/lang/Object;

    .line 84
    .line 85
    check-cast p0, Luch;

    .line 86
    .line 87
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    sget-object v0, Labwc;->a:Labwc;

    .line 92
    .line 93
    iget-object v0, v0, Labwc;->b:Labwd;

    .line 94
    .line 95
    sget-object v0, Labwd;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 96
    .line 97
    invoke-virtual {v0, v2}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    if-nez v0, :cond_0

    .line 102
    .line 103
    sget-object v0, Labwd;->a:Lvfc;

    .line 104
    .line 105
    new-instance v3, Labvk;

    .line 106
    .line 107
    invoke-direct {v3, v1}, Labvk;-><init>(I)V

    .line 108
    .line 109
    .line 110
    const-string v1, "CAYIBAgFCAMIEQ"

    .line 111
    .line 112
    const-string v4, "45352241"

    .line 113
    .line 114
    invoke-virtual {v0, v2, v4, v3, v1}, Lvfc;->e(ILjava/lang/String;Lvef;Ljava/lang/String;)Lveu;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    :cond_0
    check-cast v0, Lveu;

    .line 119
    .line 120
    invoke-interface {v0, p0}, Lveu;->je(Landroid/content/Context;)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    check-cast p0, Ladpb;

    .line 125
    .line 126
    return-object p0

    .line 127
    :pswitch_3
    iget-object p0, p0, Lusc;->a:Ljava/lang/Object;

    .line 128
    .line 129
    check-cast p0, Luch;

    .line 130
    .line 131
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 132
    .line 133
    .line 134
    move-result-object p0

    .line 135
    sget-object v0, Labwc;->a:Labwc;

    .line 136
    .line 137
    iget-object v0, v0, Labwc;->b:Labwd;

    .line 138
    .line 139
    sget-object v0, Labwd;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 140
    .line 141
    invoke-virtual {v0, v3}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    if-nez v0, :cond_1

    .line 146
    .line 147
    const-string v0, "45352228"

    .line 148
    .line 149
    sget-object v1, Labwd;->a:Lvfc;

    .line 150
    .line 151
    invoke-virtual {v1, v3, v0, v2}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 152
    .line 153
    .line 154
    move-result-object v0

    .line 155
    :cond_1
    check-cast v0, Lveg;

    .line 156
    .line 157
    invoke-virtual {v0, p0}, Lveg;->k(Landroid/content/Context;)Z

    .line 158
    .line 159
    .line 160
    move-result p0

    .line 161
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    return-object p0

    .line 166
    :pswitch_4
    iget-object p0, p0, Lusc;->a:Ljava/lang/Object;

    .line 167
    .line 168
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object p0

    .line 172
    check-cast p0, Lmph;

    .line 173
    .line 174
    new-instance v0, Lusm;

    .line 175
    .line 176
    invoke-direct {v0, p0}, Lusm;-><init>(Lmph;)V

    .line 177
    .line 178
    .line 179
    goto :goto_0

    .line 180
    :pswitch_5
    iget-object p0, p0, Lusc;->a:Ljava/lang/Object;

    .line 181
    .line 182
    check-cast p0, Leud;

    .line 183
    .line 184
    invoke-virtual {p0}, Leud;->a()Lwrk;

    .line 185
    .line 186
    .line 187
    move-result-object p0

    .line 188
    new-instance v0, Lmpm;

    .line 189
    .line 190
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 191
    .line 192
    .line 193
    invoke-virtual {p0, v0}, Lwrk;->d(Ljava/lang/Object;)Ljava/lang/Object;

    .line 194
    .line 195
    .line 196
    move-result-object p0

    .line 197
    check-cast p0, Lmph;

    .line 198
    .line 199
    return-object p0

    .line 200
    :pswitch_6
    iget-object p0, p0, Lusc;->a:Ljava/lang/Object;

    .line 201
    .line 202
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 203
    .line 204
    .line 205
    move-result-object p0

    .line 206
    check-cast p0, Lusi;

    .line 207
    .line 208
    invoke-static {p0}, Lusi;->b(Lusi;)V

    .line 209
    .line 210
    .line 211
    if-nez p0, :cond_5

    .line 212
    .line 213
    new-instance p0, Ljava/lang/NullPointerException;

    .line 214
    .line 215
    const-string v0, "Cannot return null from a non-@Nullable @Provides method"

    .line 216
    .line 217
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 218
    .line 219
    .line 220
    throw p0

    .line 221
    :pswitch_7
    iget-object p0, p0, Lusc;->a:Ljava/lang/Object;

    .line 222
    .line 223
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 224
    .line 225
    .line 226
    move-result-object p0

    .line 227
    check-cast p0, Lmph;

    .line 228
    .line 229
    new-instance v0, Ljava/util/Random;

    .line 230
    .line 231
    invoke-interface {p0}, Lmph;->a()J

    .line 232
    .line 233
    .line 234
    move-result-wide v1

    .line 235
    invoke-direct {v0, v1, v2}, Ljava/util/Random;-><init>(J)V

    .line 236
    .line 237
    .line 238
    goto :goto_0

    .line 239
    :pswitch_8
    iget-object p0, p0, Lusc;->a:Ljava/lang/Object;

    .line 240
    .line 241
    check-cast p0, Luch;

    .line 242
    .line 243
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 244
    .line 245
    .line 246
    move-result-object p0

    .line 247
    new-instance v0, Luwe;

    .line 248
    .line 249
    invoke-direct {v0, p0}, Luwe;-><init>(Landroid/content/Context;)V

    .line 250
    .line 251
    .line 252
    :goto_0
    move-object p0, v0

    .line 253
    return-object p0

    .line 254
    :pswitch_9
    iget-object p0, p0, Lusc;->a:Ljava/lang/Object;

    .line 255
    .line 256
    check-cast p0, Labuc;

    .line 257
    .line 258
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 259
    .line 260
    check-cast p0, Lwrk;

    .line 261
    .line 262
    new-instance v0, Lusb;

    .line 263
    .line 264
    const/4 v1, 0x7

    .line 265
    invoke-direct {v0, v1}, Lusb;-><init>(I)V

    .line 266
    .line 267
    .line 268
    invoke-static {p0, v0}, Lvki;->x(Lwrk;Lactd;)Luvh;

    .line 269
    .line 270
    .line 271
    move-result-object p0

    .line 272
    check-cast p0, Lvau;

    .line 273
    .line 274
    invoke-static {p0}, Lzws;->l(Ljava/lang/Object;)V

    .line 275
    .line 276
    .line 277
    return-object p0

    .line 278
    :pswitch_a
    iget-object p0, p0, Lusc;->a:Ljava/lang/Object;

    .line 279
    .line 280
    check-cast p0, Leud;

    .line 281
    .line 282
    invoke-virtual {p0}, Leud;->a()Lwrk;

    .line 283
    .line 284
    .line 285
    move-result-object p0

    .line 286
    new-instance v0, Lusb;

    .line 287
    .line 288
    const/4 v1, 0x5

    .line 289
    invoke-direct {v0, v1}, Lusb;-><init>(I)V

    .line 290
    .line 291
    .line 292
    invoke-static {p0, v0}, Lvki;->x(Lwrk;Lactd;)Luvh;

    .line 293
    .line 294
    .line 295
    move-result-object p0

    .line 296
    check-cast p0, Lvaq;

    .line 297
    .line 298
    invoke-static {p0}, Lzws;->l(Ljava/lang/Object;)V

    .line 299
    .line 300
    .line 301
    return-object p0

    .line 302
    :pswitch_b
    iget-object p0, p0, Lusc;->a:Ljava/lang/Object;

    .line 303
    .line 304
    check-cast p0, Labuc;

    .line 305
    .line 306
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 307
    .line 308
    check-cast p0, Lwrk;

    .line 309
    .line 310
    new-instance v0, Lusq;

    .line 311
    .line 312
    const/4 v4, 0x0

    .line 313
    invoke-direct {v0, v4}, Lusq;-><init>([B)V

    .line 314
    .line 315
    .line 316
    iget v4, v0, Lusq;->b:I

    .line 317
    .line 318
    if-gtz v4, :cond_2

    .line 319
    .line 320
    move v2, v3

    .line 321
    :cond_2
    const-string v3, "Thread pool size must be less than or equal to %s"

    .line 322
    .line 323
    invoke-static {v2, v3, v1}, Lwcs;->bv(ZLjava/lang/String;I)V

    .line 324
    .line 325
    .line 326
    invoke-virtual {p0, v0}, Lwrk;->d(Ljava/lang/Object;)Ljava/lang/Object;

    .line 327
    .line 328
    .line 329
    move-result-object p0

    .line 330
    check-cast p0, Lusq;

    .line 331
    .line 332
    return-object p0

    .line 333
    :pswitch_c
    iget-object p0, p0, Lusc;->a:Ljava/lang/Object;

    .line 334
    .line 335
    check-cast p0, Leud;

    .line 336
    .line 337
    invoke-virtual {p0}, Leud;->a()Lwrk;

    .line 338
    .line 339
    .line 340
    move-result-object p0

    .line 341
    new-instance v0, Lusb;

    .line 342
    .line 343
    const/4 v1, 0x3

    .line 344
    invoke-direct {v0, v1}, Lusb;-><init>(I)V

    .line 345
    .line 346
    .line 347
    invoke-static {p0, v0}, Lvki;->x(Lwrk;Lactd;)Luvh;

    .line 348
    .line 349
    .line 350
    move-result-object p0

    .line 351
    check-cast p0, Lvam;

    .line 352
    .line 353
    invoke-static {p0}, Lzws;->l(Ljava/lang/Object;)V

    .line 354
    .line 355
    .line 356
    return-object p0

    .line 357
    :pswitch_d
    iget-object p0, p0, Lusc;->a:Ljava/lang/Object;

    .line 358
    .line 359
    check-cast p0, Leud;

    .line 360
    .line 361
    invoke-virtual {p0}, Leud;->a()Lwrk;

    .line 362
    .line 363
    .line 364
    move-result-object p0

    .line 365
    new-instance v0, Lusb;

    .line 366
    .line 367
    invoke-direct {v0, v1}, Lusb;-><init>(I)V

    .line 368
    .line 369
    .line 370
    invoke-static {p0, v0}, Lvki;->x(Lwrk;Lactd;)Luvh;

    .line 371
    .line 372
    .line 373
    move-result-object p0

    .line 374
    check-cast p0, Luyo;

    .line 375
    .line 376
    invoke-static {p0}, Lzws;->l(Ljava/lang/Object;)V

    .line 377
    .line 378
    .line 379
    return-object p0

    .line 380
    :pswitch_e
    iget-object p0, p0, Lusc;->a:Ljava/lang/Object;

    .line 381
    .line 382
    check-cast p0, Labuc;

    .line 383
    .line 384
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 385
    .line 386
    check-cast p0, Lwrk;

    .line 387
    .line 388
    invoke-virtual {p0}, Lwrk;->f()Z

    .line 389
    .line 390
    .line 391
    move-result v0

    .line 392
    if-eqz v0, :cond_3

    .line 393
    .line 394
    invoke-virtual {p0}, Lwrk;->b()Ljava/lang/Object;

    .line 395
    .line 396
    .line 397
    move-result-object p0

    .line 398
    check-cast p0, Lactd;

    .line 399
    .line 400
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 401
    .line 402
    .line 403
    move-result-object p0

    .line 404
    check-cast p0, Luvy;

    .line 405
    .line 406
    invoke-static {p0}, Lwrk;->h(Ljava/lang/Object;)Lwrk;

    .line 407
    .line 408
    .line 409
    move-result-object p0

    .line 410
    goto :goto_2

    .line 411
    :cond_3
    sget-object p0, Lwpr;->a:Lwpr;

    .line 412
    .line 413
    goto :goto_2

    .line 414
    :pswitch_f
    iget-object p0, p0, Lusc;->a:Ljava/lang/Object;

    .line 415
    .line 416
    check-cast p0, Labuc;

    .line 417
    .line 418
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 419
    .line 420
    check-cast p0, Lwrk;

    .line 421
    .line 422
    new-instance v0, Lusb;

    .line 423
    .line 424
    invoke-direct {v0, v2}, Lusb;-><init>(I)V

    .line 425
    .line 426
    .line 427
    invoke-static {p0, v0}, Lvki;->x(Lwrk;Lactd;)Luvh;

    .line 428
    .line 429
    .line 430
    move-result-object p0

    .line 431
    check-cast p0, Luxw;

    .line 432
    .line 433
    invoke-static {p0}, Lzws;->l(Ljava/lang/Object;)V

    .line 434
    .line 435
    .line 436
    goto :goto_2

    .line 437
    :pswitch_10
    iget-object p0, p0, Lusc;->a:Ljava/lang/Object;

    .line 438
    .line 439
    check-cast p0, Leud;

    .line 440
    .line 441
    invoke-virtual {p0}, Leud;->a()Lwrk;

    .line 442
    .line 443
    .line 444
    move-result-object p0

    .line 445
    new-instance v0, Lusb;

    .line 446
    .line 447
    const/16 v1, 0x8

    .line 448
    .line 449
    invoke-direct {v0, v1}, Lusb;-><init>(I)V

    .line 450
    .line 451
    .line 452
    invoke-static {p0, v0}, Lvki;->x(Lwrk;Lactd;)Luvh;

    .line 453
    .line 454
    .line 455
    move-result-object p0

    .line 456
    check-cast p0, Luwu;

    .line 457
    .line 458
    invoke-static {p0}, Lzws;->l(Ljava/lang/Object;)V

    .line 459
    .line 460
    .line 461
    goto :goto_2

    .line 462
    :pswitch_11
    iget-object p0, p0, Lusc;->a:Ljava/lang/Object;

    .line 463
    .line 464
    check-cast p0, Labuc;

    .line 465
    .line 466
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 467
    .line 468
    check-cast p0, Lwrk;

    .line 469
    .line 470
    new-instance v0, Lusb;

    .line 471
    .line 472
    const/16 v1, 0x9

    .line 473
    .line 474
    invoke-direct {v0, v1}, Lusb;-><init>(I)V

    .line 475
    .line 476
    .line 477
    invoke-static {p0, v0}, Lvki;->x(Lwrk;Lactd;)Luvh;

    .line 478
    .line 479
    .line 480
    move-result-object p0

    .line 481
    check-cast p0, Luwo;

    .line 482
    .line 483
    invoke-static {p0}, Lzws;->l(Ljava/lang/Object;)V

    .line 484
    .line 485
    .line 486
    goto :goto_2

    .line 487
    :pswitch_12
    iget-object p0, p0, Lusc;->a:Ljava/lang/Object;

    .line 488
    .line 489
    check-cast p0, Luck;

    .line 490
    .line 491
    iget-object p0, p0, Luck;->d:Ljava/lang/Object;

    .line 492
    .line 493
    new-instance p0, Lvki;

    .line 494
    .line 495
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 496
    .line 497
    .line 498
    goto :goto_2

    .line 499
    :pswitch_13
    iget-object p0, p0, Lusc;->a:Ljava/lang/Object;

    .line 500
    .line 501
    check-cast p0, Labuc;

    .line 502
    .line 503
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 504
    .line 505
    check-cast p0, Lwrk;

    .line 506
    .line 507
    new-instance v0, Lusb;

    .line 508
    .line 509
    invoke-direct {v0, v3}, Lusb;-><init>(I)V

    .line 510
    .line 511
    .line 512
    invoke-static {p0, v0}, Lvki;->x(Lwrk;Lactd;)Luvh;

    .line 513
    .line 514
    .line 515
    move-result-object p0

    .line 516
    check-cast p0, Luxp;

    .line 517
    .line 518
    invoke-static {p0}, Lzws;->l(Ljava/lang/Object;)V

    .line 519
    .line 520
    .line 521
    goto :goto_2

    .line 522
    :cond_4
    :goto_1
    check-cast v0, Lveg;

    .line 523
    .line 524
    invoke-virtual {v0, p0}, Lveg;->k(Landroid/content/Context;)Z

    .line 525
    .line 526
    .line 527
    move-result p0

    .line 528
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 529
    .line 530
    .line 531
    move-result-object p0

    .line 532
    :cond_5
    :goto_2
    return-object p0

    .line 533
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
