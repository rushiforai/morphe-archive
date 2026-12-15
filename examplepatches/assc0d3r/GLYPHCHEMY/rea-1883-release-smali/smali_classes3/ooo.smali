.class public final synthetic Looo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Looo;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 9

    .line 1
    iget p0, p0, Looo;->$cid:I

    .line 2
    .line 3
    const/16 v0, 0x12

    .line 4
    .line 5
    const/4 v1, 0x3

    .line 6
    const/16 v2, 0x8

    .line 7
    .line 8
    const/16 v3, 0xf

    .line 9
    .line 10
    const/4 v4, 0x4

    .line 11
    const/16 v5, 0xa

    .line 12
    .line 13
    const-string v6, "it"

    .line 14
    .line 15
    packed-switch p0, :pswitch_data_0

    .line 16
    .line 17
    .line 18
    check-cast p1, Ljava/lang/Integer;

    .line 19
    .line 20
    sget-object p0, Lrnh;->a:Lxhg;

    .line 21
    .line 22
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    new-instance p0, Ladno;

    .line 26
    .line 27
    invoke-direct {p0}, Ladno;-><init>()V

    .line 28
    .line 29
    .line 30
    return-object p0

    .line 31
    :pswitch_0
    check-cast p1, Labpf;

    .line 32
    .line 33
    sget-object p0, Loop;->a:Ljava/util/Map;

    .line 34
    .line 35
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {p1}, Labpf;->d()I

    .line 39
    .line 40
    .line 41
    move-result p0

    .line 42
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    return-object p0

    .line 47
    :pswitch_1
    check-cast p1, Labpf;

    .line 48
    .line 49
    sget-object p0, Loop;->a:Ljava/util/Map;

    .line 50
    .line 51
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    sget-object p0, Labpg;->a:Lzzv;

    .line 55
    .line 56
    new-instance v6, Labpd;

    .line 57
    .line 58
    invoke-direct {v6}, Ljava/lang/Object;-><init>()V

    .line 59
    .line 60
    .line 61
    const-string v7, "on_tertiary_container"

    .line 62
    .line 63
    iput-object v7, v6, Labpd;->a:Ljava/lang/String;

    .line 64
    .line 65
    new-instance v8, Labot;

    .line 66
    .line 67
    invoke-direct {v8, v1}, Labot;-><init>(I)V

    .line 68
    .line 69
    .line 70
    iput-object v8, v6, Labpd;->b:Ljava/util/function/Function;

    .line 71
    .line 72
    new-instance v1, Labos;

    .line 73
    .line 74
    move-object v8, p0

    .line 75
    check-cast v8, Laboz;

    .line 76
    .line 77
    invoke-direct {v1, v8, v5}, Labos;-><init>(Laboz;I)V

    .line 78
    .line 79
    .line 80
    iput-object v1, v6, Labpd;->f:Ljava/util/function/Function;

    .line 81
    .line 82
    new-instance v1, Labot;

    .line 83
    .line 84
    invoke-direct {v1, v4}, Labot;-><init>(I)V

    .line 85
    .line 86
    .line 87
    iput-object v1, v6, Labpd;->h:Ljava/util/function/Function;

    .line 88
    .line 89
    invoke-virtual {v6}, Labpd;->b()Labpe;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    new-instance v4, Labpd;

    .line 94
    .line 95
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 96
    .line 97
    .line 98
    iput-object v7, v4, Labpd;->a:Ljava/lang/String;

    .line 99
    .line 100
    new-instance v6, Labom;

    .line 101
    .line 102
    invoke-direct {v6, v0}, Labom;-><init>(I)V

    .line 103
    .line 104
    .line 105
    iput-object v6, v4, Labpd;->b:Ljava/util/function/Function;

    .line 106
    .line 107
    new-instance v0, Labok;

    .line 108
    .line 109
    move-object v6, p0

    .line 110
    check-cast v6, Laboq;

    .line 111
    .line 112
    const/16 v8, 0x14

    .line 113
    .line 114
    invoke-direct {v0, v6, v8}, Labok;-><init>(Laboq;I)V

    .line 115
    .line 116
    .line 117
    iput-object v0, v4, Labpd;->f:Ljava/util/function/Function;

    .line 118
    .line 119
    new-instance v0, Labom;

    .line 120
    .line 121
    invoke-direct {v0, v8}, Labom;-><init>(I)V

    .line 122
    .line 123
    .line 124
    iput-object v0, v4, Labpd;->h:Ljava/util/function/Function;

    .line 125
    .line 126
    invoke-virtual {v4}, Labpd;->b()Labpe;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    new-instance v4, Labpd;

    .line 131
    .line 132
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 133
    .line 134
    .line 135
    iput-object v7, v4, Labpd;->a:Ljava/lang/String;

    .line 136
    .line 137
    new-instance v6, Labod;

    .line 138
    .line 139
    invoke-direct {v6, v2}, Labod;-><init>(I)V

    .line 140
    .line 141
    .line 142
    iput-object v6, v4, Labpd;->b:Ljava/util/function/Function;

    .line 143
    .line 144
    new-instance v2, Labod;

    .line 145
    .line 146
    const/16 v6, 0x9

    .line 147
    .line 148
    invoke-direct {v2, v6}, Labod;-><init>(I)V

    .line 149
    .line 150
    .line 151
    iput-object v2, v4, Labpd;->c:Ljava/util/function/Function;

    .line 152
    .line 153
    new-instance v2, Laboa;

    .line 154
    .line 155
    invoke-direct {v2, p0, v3}, Laboa;-><init>(Lzzv;I)V

    .line 156
    .line 157
    .line 158
    iput-object v2, v4, Labpd;->f:Ljava/util/function/Function;

    .line 159
    .line 160
    new-instance p0, Labod;

    .line 161
    .line 162
    invoke-direct {p0, v5}, Labod;-><init>(I)V

    .line 163
    .line 164
    .line 165
    iput-object p0, v4, Labpd;->h:Ljava/util/function/Function;

    .line 166
    .line 167
    invoke-virtual {v4}, Labpd;->b()Labpe;

    .line 168
    .line 169
    .line 170
    move-result-object p0

    .line 171
    invoke-virtual {p0}, Labpe;->d()Labpd;

    .line 172
    .line 173
    .line 174
    move-result-object p0

    .line 175
    sget-object v2, Labny;->b:Labny;

    .line 176
    .line 177
    invoke-virtual {p0, v2, v0}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 178
    .line 179
    .line 180
    move-result-object p0

    .line 181
    invoke-virtual {p0}, Labpd;->b()Labpe;

    .line 182
    .line 183
    .line 184
    move-result-object p0

    .line 185
    invoke-virtual {p0}, Labpe;->d()Labpd;

    .line 186
    .line 187
    .line 188
    move-result-object p0

    .line 189
    sget-object v0, Labny;->c:Labny;

    .line 190
    .line 191
    invoke-virtual {p0, v0, v1}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    invoke-virtual {p0}, Labpd;->b()Labpe;

    .line 196
    .line 197
    .line 198
    move-result-object p0

    .line 199
    invoke-virtual {p0, p1}, Labpe;->c(Labpf;)I

    .line 200
    .line 201
    .line 202
    move-result p0

    .line 203
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 204
    .line 205
    .line 206
    move-result-object p0

    .line 207
    return-object p0

    .line 208
    :pswitch_2
    check-cast p1, Labpf;

    .line 209
    .line 210
    sget-object p0, Loop;->a:Ljava/util/Map;

    .line 211
    .line 212
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 213
    .line 214
    .line 215
    invoke-virtual {p1}, Labpf;->z()I

    .line 216
    .line 217
    .line 218
    move-result p0

    .line 219
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 220
    .line 221
    .line 222
    move-result-object p0

    .line 223
    return-object p0

    .line 224
    :pswitch_3
    check-cast p1, Labpf;

    .line 225
    .line 226
    sget-object p0, Loop;->a:Ljava/util/Map;

    .line 227
    .line 228
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 229
    .line 230
    .line 231
    invoke-virtual {p1}, Labpf;->o()I

    .line 232
    .line 233
    .line 234
    move-result p0

    .line 235
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 236
    .line 237
    .line 238
    move-result-object p0

    .line 239
    return-object p0

    .line 240
    :pswitch_4
    check-cast p1, Labpf;

    .line 241
    .line 242
    sget-object p0, Loop;->a:Ljava/util/Map;

    .line 243
    .line 244
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 245
    .line 246
    .line 247
    invoke-virtual {p1}, Labpf;->y()I

    .line 248
    .line 249
    .line 250
    move-result p0

    .line 251
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 252
    .line 253
    .line 254
    move-result-object p0

    .line 255
    return-object p0

    .line 256
    :pswitch_5
    check-cast p1, Labpf;

    .line 257
    .line 258
    sget-object p0, Loop;->a:Ljava/util/Map;

    .line 259
    .line 260
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 261
    .line 262
    .line 263
    sget-object p0, Labpg;->a:Lzzv;

    .line 264
    .line 265
    new-instance v2, Labpd;

    .line 266
    .line 267
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 268
    .line 269
    .line 270
    const-string v6, "on_secondary_container"

    .line 271
    .line 272
    iput-object v6, v2, Labpd;->a:Ljava/lang/String;

    .line 273
    .line 274
    new-instance v7, Labox;

    .line 275
    .line 276
    invoke-direct {v7, v1}, Labox;-><init>(I)V

    .line 277
    .line 278
    .line 279
    iput-object v7, v2, Labpd;->b:Ljava/util/function/Function;

    .line 280
    .line 281
    new-instance v1, Labov;

    .line 282
    .line 283
    move-object v7, p0

    .line 284
    check-cast v7, Laboz;

    .line 285
    .line 286
    invoke-direct {v1, v7, v0}, Labov;-><init>(Laboz;I)V

    .line 287
    .line 288
    .line 289
    iput-object v1, v2, Labpd;->f:Ljava/util/function/Function;

    .line 290
    .line 291
    new-instance v0, Labox;

    .line 292
    .line 293
    invoke-direct {v0, v4}, Labox;-><init>(I)V

    .line 294
    .line 295
    .line 296
    iput-object v0, v2, Labpd;->h:Ljava/util/function/Function;

    .line 297
    .line 298
    invoke-virtual {v2}, Labpd;->b()Labpe;

    .line 299
    .line 300
    .line 301
    move-result-object v0

    .line 302
    new-instance v1, Labpd;

    .line 303
    .line 304
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 305
    .line 306
    .line 307
    iput-object v6, v1, Labpd;->a:Ljava/lang/String;

    .line 308
    .line 309
    new-instance v2, Laboj;

    .line 310
    .line 311
    invoke-direct {v2, v4}, Laboj;-><init>(I)V

    .line 312
    .line 313
    .line 314
    iput-object v2, v1, Labpd;->b:Ljava/util/function/Function;

    .line 315
    .line 316
    new-instance v2, Laboh;

    .line 317
    .line 318
    const/16 v4, 0x10

    .line 319
    .line 320
    invoke-direct {v2, p0, v4}, Laboh;-><init>(Lzzv;I)V

    .line 321
    .line 322
    .line 323
    iput-object v2, v1, Labpd;->f:Ljava/util/function/Function;

    .line 324
    .line 325
    new-instance v2, Laboj;

    .line 326
    .line 327
    const/4 v7, 0x5

    .line 328
    invoke-direct {v2, v7}, Laboj;-><init>(I)V

    .line 329
    .line 330
    .line 331
    iput-object v2, v1, Labpd;->h:Ljava/util/function/Function;

    .line 332
    .line 333
    invoke-virtual {v1}, Labpd;->b()Labpe;

    .line 334
    .line 335
    .line 336
    move-result-object v1

    .line 337
    new-instance v2, Labpd;

    .line 338
    .line 339
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 340
    .line 341
    .line 342
    iput-object v6, v2, Labpd;->a:Ljava/lang/String;

    .line 343
    .line 344
    new-instance v6, Laboc;

    .line 345
    .line 346
    invoke-direct {v6, v3}, Laboc;-><init>(I)V

    .line 347
    .line 348
    .line 349
    iput-object v6, v2, Labpd;->b:Ljava/util/function/Function;

    .line 350
    .line 351
    new-instance v3, Laboc;

    .line 352
    .line 353
    invoke-direct {v3, v4}, Laboc;-><init>(I)V

    .line 354
    .line 355
    .line 356
    iput-object v3, v2, Labpd;->c:Ljava/util/function/Function;

    .line 357
    .line 358
    new-instance v3, Laboa;

    .line 359
    .line 360
    invoke-direct {v3, p0, v5}, Laboa;-><init>(Lzzv;I)V

    .line 361
    .line 362
    .line 363
    iput-object v3, v2, Labpd;->f:Ljava/util/function/Function;

    .line 364
    .line 365
    new-instance p0, Laboc;

    .line 366
    .line 367
    const/16 v3, 0x11

    .line 368
    .line 369
    invoke-direct {p0, v3}, Laboc;-><init>(I)V

    .line 370
    .line 371
    .line 372
    iput-object p0, v2, Labpd;->h:Ljava/util/function/Function;

    .line 373
    .line 374
    invoke-virtual {v2}, Labpd;->b()Labpe;

    .line 375
    .line 376
    .line 377
    move-result-object p0

    .line 378
    invoke-virtual {p0}, Labpe;->d()Labpd;

    .line 379
    .line 380
    .line 381
    move-result-object p0

    .line 382
    sget-object v2, Labny;->b:Labny;

    .line 383
    .line 384
    invoke-virtual {p0, v2, v1}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 385
    .line 386
    .line 387
    move-result-object p0

    .line 388
    invoke-virtual {p0}, Labpd;->b()Labpe;

    .line 389
    .line 390
    .line 391
    move-result-object p0

    .line 392
    invoke-virtual {p0}, Labpe;->d()Labpd;

    .line 393
    .line 394
    .line 395
    move-result-object p0

    .line 396
    sget-object v1, Labny;->c:Labny;

    .line 397
    .line 398
    invoke-virtual {p0, v1, v0}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 399
    .line 400
    .line 401
    move-result-object p0

    .line 402
    invoke-virtual {p0}, Labpd;->b()Labpe;

    .line 403
    .line 404
    .line 405
    move-result-object p0

    .line 406
    invoke-virtual {p0, p1}, Labpe;->c(Labpf;)I

    .line 407
    .line 408
    .line 409
    move-result p0

    .line 410
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 411
    .line 412
    .line 413
    move-result-object p0

    .line 414
    return-object p0

    .line 415
    :pswitch_6
    check-cast p1, Labpf;

    .line 416
    .line 417
    sget-object p0, Loop;->a:Ljava/util/Map;

    .line 418
    .line 419
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 420
    .line 421
    .line 422
    invoke-virtual {p1}, Labpf;->u()I

    .line 423
    .line 424
    .line 425
    move-result p0

    .line 426
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 427
    .line 428
    .line 429
    move-result-object p0

    .line 430
    return-object p0

    .line 431
    :pswitch_7
    check-cast p1, Labpf;

    .line 432
    .line 433
    sget-object p0, Loop;->a:Ljava/util/Map;

    .line 434
    .line 435
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 436
    .line 437
    .line 438
    sget-object p0, Labpg;->a:Lzzv;

    .line 439
    .line 440
    new-instance v0, Labpd;

    .line 441
    .line 442
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 443
    .line 444
    .line 445
    const-string v1, "on_primary_container"

    .line 446
    .line 447
    iput-object v1, v0, Labpd;->a:Ljava/lang/String;

    .line 448
    .line 449
    new-instance v3, Labow;

    .line 450
    .line 451
    invoke-direct {v3, v5}, Labow;-><init>(I)V

    .line 452
    .line 453
    .line 454
    iput-object v3, v0, Labpd;->b:Ljava/util/function/Function;

    .line 455
    .line 456
    new-instance v3, Labov;

    .line 457
    .line 458
    move-object v5, p0

    .line 459
    check-cast v5, Laboz;

    .line 460
    .line 461
    const/16 v6, 0xe

    .line 462
    .line 463
    invoke-direct {v3, v5, v6}, Labov;-><init>(Laboz;I)V

    .line 464
    .line 465
    .line 466
    iput-object v3, v0, Labpd;->f:Ljava/util/function/Function;

    .line 467
    .line 468
    new-instance v3, Labow;

    .line 469
    .line 470
    const/16 v5, 0xb

    .line 471
    .line 472
    invoke-direct {v3, v5}, Labow;-><init>(I)V

    .line 473
    .line 474
    .line 475
    iput-object v3, v0, Labpd;->h:Ljava/util/function/Function;

    .line 476
    .line 477
    invoke-virtual {v0}, Labpd;->b()Labpe;

    .line 478
    .line 479
    .line 480
    move-result-object v0

    .line 481
    new-instance v3, Labpd;

    .line 482
    .line 483
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 484
    .line 485
    .line 486
    iput-object v1, v3, Labpd;->a:Ljava/lang/String;

    .line 487
    .line 488
    new-instance v6, Labol;

    .line 489
    .line 490
    const/16 v7, 0xc

    .line 491
    .line 492
    invoke-direct {v6, v7}, Labol;-><init>(I)V

    .line 493
    .line 494
    .line 495
    iput-object v6, v3, Labpd;->b:Ljava/util/function/Function;

    .line 496
    .line 497
    new-instance v6, Labok;

    .line 498
    .line 499
    move-object v8, p0

    .line 500
    check-cast v8, Laboq;

    .line 501
    .line 502
    invoke-direct {v6, v8, v2}, Labok;-><init>(Laboq;I)V

    .line 503
    .line 504
    .line 505
    iput-object v6, v3, Labpd;->f:Ljava/util/function/Function;

    .line 506
    .line 507
    new-instance v2, Labol;

    .line 508
    .line 509
    const/16 v6, 0xd

    .line 510
    .line 511
    invoke-direct {v2, v6}, Labol;-><init>(I)V

    .line 512
    .line 513
    .line 514
    iput-object v2, v3, Labpd;->h:Ljava/util/function/Function;

    .line 515
    .line 516
    invoke-virtual {v3}, Labpd;->b()Labpe;

    .line 517
    .line 518
    .line 519
    move-result-object v2

    .line 520
    new-instance v3, Labpd;

    .line 521
    .line 522
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 523
    .line 524
    .line 525
    iput-object v1, v3, Labpd;->a:Ljava/lang/String;

    .line 526
    .line 527
    new-instance v1, Labob;

    .line 528
    .line 529
    invoke-direct {v1, v5}, Labob;-><init>(I)V

    .line 530
    .line 531
    .line 532
    iput-object v1, v3, Labpd;->b:Ljava/util/function/Function;

    .line 533
    .line 534
    new-instance v1, Labob;

    .line 535
    .line 536
    invoke-direct {v1, v7}, Labob;-><init>(I)V

    .line 537
    .line 538
    .line 539
    iput-object v1, v3, Labpd;->c:Ljava/util/function/Function;

    .line 540
    .line 541
    new-instance v1, Laboa;

    .line 542
    .line 543
    invoke-direct {v1, p0, v4}, Laboa;-><init>(Lzzv;I)V

    .line 544
    .line 545
    .line 546
    iput-object v1, v3, Labpd;->f:Ljava/util/function/Function;

    .line 547
    .line 548
    new-instance p0, Labob;

    .line 549
    .line 550
    invoke-direct {p0, v6}, Labob;-><init>(I)V

    .line 551
    .line 552
    .line 553
    iput-object p0, v3, Labpd;->h:Ljava/util/function/Function;

    .line 554
    .line 555
    invoke-virtual {v3}, Labpd;->b()Labpe;

    .line 556
    .line 557
    .line 558
    move-result-object p0

    .line 559
    invoke-virtual {p0}, Labpe;->d()Labpd;

    .line 560
    .line 561
    .line 562
    move-result-object p0

    .line 563
    sget-object v1, Labny;->b:Labny;

    .line 564
    .line 565
    invoke-virtual {p0, v1, v2}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 566
    .line 567
    .line 568
    move-result-object p0

    .line 569
    invoke-virtual {p0}, Labpd;->b()Labpe;

    .line 570
    .line 571
    .line 572
    move-result-object p0

    .line 573
    invoke-virtual {p0}, Labpe;->d()Labpd;

    .line 574
    .line 575
    .line 576
    move-result-object p0

    .line 577
    sget-object v1, Labny;->c:Labny;

    .line 578
    .line 579
    invoke-virtual {p0, v1, v0}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 580
    .line 581
    .line 582
    move-result-object p0

    .line 583
    invoke-virtual {p0}, Labpd;->b()Labpe;

    .line 584
    .line 585
    .line 586
    move-result-object p0

    .line 587
    invoke-virtual {p0, p1}, Labpe;->c(Labpf;)I

    .line 588
    .line 589
    .line 590
    move-result p0

    .line 591
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 592
    .line 593
    .line 594
    move-result-object p0

    .line 595
    return-object p0

    .line 596
    :pswitch_8
    check-cast p1, Labpf;

    .line 597
    .line 598
    sget-object p0, Loop;->a:Ljava/util/Map;

    .line 599
    .line 600
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 601
    .line 602
    .line 603
    invoke-virtual {p1}, Labpf;->s()I

    .line 604
    .line 605
    .line 606
    move-result p0

    .line 607
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 608
    .line 609
    .line 610
    move-result-object p0

    .line 611
    return-object p0

    .line 612
    :pswitch_9
    check-cast p1, Labpf;

    .line 613
    .line 614
    sget-object p0, Loop;->a:Ljava/util/Map;

    .line 615
    .line 616
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 617
    .line 618
    .line 619
    invoke-virtual {p1}, Labpf;->k()I

    .line 620
    .line 621
    .line 622
    move-result p0

    .line 623
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 624
    .line 625
    .line 626
    move-result-object p0

    .line 627
    return-object p0

    .line 628
    :pswitch_a
    check-cast p1, Labpf;

    .line 629
    .line 630
    sget-object p0, Loop;->a:Ljava/util/Map;

    .line 631
    .line 632
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 633
    .line 634
    .line 635
    invoke-virtual {p1}, Labpf;->r()I

    .line 636
    .line 637
    .line 638
    move-result p0

    .line 639
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 640
    .line 641
    .line 642
    move-result-object p0

    .line 643
    return-object p0

    .line 644
    :pswitch_b
    check-cast p1, Labpf;

    .line 645
    .line 646
    sget-object p0, Loop;->a:Ljava/util/Map;

    .line 647
    .line 648
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 649
    .line 650
    .line 651
    invoke-virtual {p1}, Labpf;->w()I

    .line 652
    .line 653
    .line 654
    move-result p0

    .line 655
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 656
    .line 657
    .line 658
    move-result-object p0

    .line 659
    return-object p0

    .line 660
    :pswitch_c
    check-cast p1, Labpf;

    .line 661
    .line 662
    sget-object p0, Loop;->a:Ljava/util/Map;

    .line 663
    .line 664
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 665
    .line 666
    .line 667
    invoke-virtual {p1}, Labpf;->l()I

    .line 668
    .line 669
    .line 670
    move-result p0

    .line 671
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 672
    .line 673
    .line 674
    move-result-object p0

    .line 675
    return-object p0

    .line 676
    :pswitch_d
    check-cast p1, Labpf;

    .line 677
    .line 678
    sget-object p0, Loop;->a:Ljava/util/Map;

    .line 679
    .line 680
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 681
    .line 682
    .line 683
    invoke-virtual {p1}, Labpf;->v()I

    .line 684
    .line 685
    .line 686
    move-result p0

    .line 687
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 688
    .line 689
    .line 690
    move-result-object p0

    .line 691
    return-object p0

    .line 692
    :pswitch_e
    check-cast p1, Labpf;

    .line 693
    .line 694
    sget-object p0, Loop;->a:Ljava/util/Map;

    .line 695
    .line 696
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 697
    .line 698
    .line 699
    invoke-virtual {p1}, Labpf;->g()I

    .line 700
    .line 701
    .line 702
    move-result p0

    .line 703
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 704
    .line 705
    .line 706
    move-result-object p0

    .line 707
    return-object p0

    .line 708
    :pswitch_f
    check-cast p1, Labpf;

    .line 709
    .line 710
    sget-object p0, Loop;->a:Ljava/util/Map;

    .line 711
    .line 712
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 713
    .line 714
    .line 715
    invoke-virtual {p1}, Labpf;->g()I

    .line 716
    .line 717
    .line 718
    move-result p0

    .line 719
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 720
    .line 721
    .line 722
    move-result-object p0

    .line 723
    goto :goto_0

    .line 724
    :pswitch_10
    check-cast p1, Labpf;

    .line 725
    .line 726
    sget-object p0, Loop;->a:Ljava/util/Map;

    .line 727
    .line 728
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 729
    .line 730
    .line 731
    invoke-virtual {p1}, Labpf;->f()I

    .line 732
    .line 733
    .line 734
    move-result p0

    .line 735
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 736
    .line 737
    .line 738
    move-result-object p0

    .line 739
    goto :goto_0

    .line 740
    :pswitch_11
    check-cast p1, Labpf;

    .line 741
    .line 742
    sget-object p0, Loop;->a:Ljava/util/Map;

    .line 743
    .line 744
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 745
    .line 746
    .line 747
    invoke-virtual {p1}, Labpf;->h()I

    .line 748
    .line 749
    .line 750
    move-result p0

    .line 751
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 752
    .line 753
    .line 754
    move-result-object p0

    .line 755
    goto :goto_0

    .line 756
    :pswitch_12
    check-cast p1, Labpf;

    .line 757
    .line 758
    sget-object p0, Loop;->a:Ljava/util/Map;

    .line 759
    .line 760
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 761
    .line 762
    .line 763
    new-instance p0, Labpd;

    .line 764
    .line 765
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 766
    .line 767
    .line 768
    const-string v0, "shadow"

    .line 769
    .line 770
    iput-object v0, p0, Labpd;->a:Ljava/lang/String;

    .line 771
    .line 772
    new-instance v0, Lutv;

    .line 773
    .line 774
    const/16 v1, 0x13

    .line 775
    .line 776
    invoke-direct {v0, v1}, Lutv;-><init>(I)V

    .line 777
    .line 778
    .line 779
    iput-object v0, p0, Labpd;->b:Ljava/util/function/Function;

    .line 780
    .line 781
    new-instance v0, Labod;

    .line 782
    .line 783
    invoke-direct {v0, v3}, Labod;-><init>(I)V

    .line 784
    .line 785
    .line 786
    iput-object v0, p0, Labpd;->c:Ljava/util/function/Function;

    .line 787
    .line 788
    invoke-virtual {p0}, Labpd;->b()Labpe;

    .line 789
    .line 790
    .line 791
    move-result-object p0

    .line 792
    invoke-virtual {p0, p1}, Labpe;->c(Labpf;)I

    .line 793
    .line 794
    .line 795
    move-result p0

    .line 796
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 797
    .line 798
    .line 799
    move-result-object p0

    .line 800
    goto :goto_0

    .line 801
    :pswitch_13
    check-cast p1, Labpf;

    .line 802
    .line 803
    sget-object p0, Loop;->a:Ljava/util/Map;

    .line 804
    .line 805
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 806
    .line 807
    .line 808
    new-instance p0, Labpd;

    .line 809
    .line 810
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 811
    .line 812
    .line 813
    const-string v0, "scrim"

    .line 814
    .line 815
    iput-object v0, p0, Labpd;->a:Ljava/lang/String;

    .line 816
    .line 817
    new-instance v0, Laboe;

    .line 818
    .line 819
    const/4 v1, 0x1

    .line 820
    invoke-direct {v0, v1}, Laboe;-><init>(I)V

    .line 821
    .line 822
    .line 823
    iput-object v0, p0, Labpd;->b:Ljava/util/function/Function;

    .line 824
    .line 825
    new-instance v0, Laboe;

    .line 826
    .line 827
    const/4 v1, 0x0

    .line 828
    invoke-direct {v0, v1}, Laboe;-><init>(I)V

    .line 829
    .line 830
    .line 831
    iput-object v0, p0, Labpd;->c:Ljava/util/function/Function;

    .line 832
    .line 833
    invoke-virtual {p0}, Labpd;->b()Labpe;

    .line 834
    .line 835
    .line 836
    move-result-object p0

    .line 837
    invoke-virtual {p0, p1}, Labpe;->c(Labpf;)I

    .line 838
    .line 839
    .line 840
    move-result p0

    .line 841
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 842
    .line 843
    .line 844
    move-result-object p0

    .line 845
    :goto_0
    return-object p0

    .line 846
    nop

    .line 847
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
