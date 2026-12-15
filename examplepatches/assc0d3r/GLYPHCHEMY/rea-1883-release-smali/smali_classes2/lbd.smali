.class public final synthetic Llbd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Llbd;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Llbd;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Llbd;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Llbd;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Llbd;->b:Ljava/lang/Object;

    iput-object p2, p0, Llbd;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 29

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Llbd;->$cid:I

    .line 4
    .line 5
    const/4 v3, 0x2

    .line 6
    const/4 v5, 0x7

    .line 7
    const/4 v6, 0x5

    .line 8
    const/16 v7, 0x8

    .line 9
    .line 10
    const/4 v8, 0x0

    .line 11
    const/4 v9, 0x3

    .line 12
    const/4 v10, 0x0

    .line 13
    const/4 v11, 0x1

    .line 14
    packed-switch v1, :pswitch_data_0

    .line 15
    .line 16
    .line 17
    move-object/from16 v1, p1

    .line 18
    .line 19
    check-cast v1, Lwyx;

    .line 20
    .line 21
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    if-eqz v2, :cond_24

    .line 26
    .line 27
    iget-object v1, v0, Llbd;->b:Ljava/lang/Object;

    .line 28
    .line 29
    iget-object v0, v0, Llbd;->a:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast v0, Limy;

    .line 32
    .line 33
    iget-object v0, v0, Limy;->a:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast v0, Limy;

    .line 36
    .line 37
    iget-object v0, v0, Limy;->a:Ljava/lang/Object;

    .line 38
    .line 39
    check-cast v0, Ltcg;

    .line 40
    .line 41
    check-cast v1, Ltbx;

    .line 42
    .line 43
    invoke-virtual {v0, v1}, Ltcg;->a(Ltbx;)Lycb;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    return-object v0

    .line 48
    :pswitch_0
    move-object/from16 v1, p1

    .line 49
    .line 50
    check-cast v1, Lwyx;

    .line 51
    .line 52
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 53
    .line 54
    .line 55
    move-result v2

    .line 56
    if-eqz v2, :cond_1

    .line 57
    .line 58
    iget-object v1, v0, Llbd;->b:Ljava/lang/Object;

    .line 59
    .line 60
    iget-object v0, v0, Llbd;->a:Ljava/lang/Object;

    .line 61
    .line 62
    check-cast v0, Limy;

    .line 63
    .line 64
    iget-object v0, v0, Limy;->a:Ljava/lang/Object;

    .line 65
    .line 66
    move-object v2, v1

    .line 67
    check-cast v2, Ltbx;

    .line 68
    .line 69
    iget-object v2, v2, Ltbx;->a:Ljava/lang/String;

    .line 70
    .line 71
    check-cast v0, Limy;

    .line 72
    .line 73
    invoke-virtual {v0, v2}, Limy;->h(Ljava/lang/String;)Lj$/util/Optional;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    new-instance v2, Lici;

    .line 78
    .line 79
    invoke-direct {v2, v1, v7}, Lici;-><init>(Ljava/lang/Object;I)V

    .line 80
    .line 81
    .line 82
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 83
    .line 84
    .line 85
    move-result v1

    .line 86
    if-ne v11, v1, :cond_0

    .line 87
    .line 88
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    iget-object v1, v2, Lici;->a:Ljava/lang/Object;

    .line 93
    .line 94
    check-cast v0, Ltce;

    .line 95
    .line 96
    check-cast v1, Ltbx;

    .line 97
    .line 98
    invoke-interface {v0, v1}, Ltce;->a(Ltbx;)Lycb;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    invoke-static {v0}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    :cond_0
    sget-object v1, Lxed;->a:Lwyx;

    .line 107
    .line 108
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 109
    .line 110
    .line 111
    move-result-object v1

    .line 112
    invoke-virtual {v0, v1}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object v0

    .line 116
    check-cast v0, Lycb;

    .line 117
    .line 118
    return-object v0

    .line 119
    :cond_1
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    return-object v0

    .line 124
    :pswitch_1
    move-object/from16 v1, p1

    .line 125
    .line 126
    check-cast v1, Lwyx;

    .line 127
    .line 128
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 129
    .line 130
    .line 131
    move-result v2

    .line 132
    if-eqz v2, :cond_2

    .line 133
    .line 134
    iget-object v1, v0, Llbd;->b:Ljava/lang/Object;

    .line 135
    .line 136
    iget-object v0, v0, Llbd;->a:Ljava/lang/Object;

    .line 137
    .line 138
    check-cast v0, Limy;

    .line 139
    .line 140
    iget-object v0, v0, Limy;->a:Ljava/lang/Object;

    .line 141
    .line 142
    check-cast v0, Limy;

    .line 143
    .line 144
    iget-object v0, v0, Limy;->a:Ljava/lang/Object;

    .line 145
    .line 146
    check-cast v0, Ltcg;

    .line 147
    .line 148
    check-cast v1, Ltbx;

    .line 149
    .line 150
    invoke-virtual {v0, v1}, Ltcg;->c(Ltbx;)Lycb;

    .line 151
    .line 152
    .line 153
    move-result-object v0

    .line 154
    return-object v0

    .line 155
    :cond_2
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    return-object v0

    .line 160
    :pswitch_2
    move-object/from16 v1, p1

    .line 161
    .line 162
    check-cast v1, Lwyx;

    .line 163
    .line 164
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 165
    .line 166
    .line 167
    move-result v2

    .line 168
    if-eqz v2, :cond_3

    .line 169
    .line 170
    iget-object v1, v0, Llbd;->b:Ljava/lang/Object;

    .line 171
    .line 172
    iget-object v0, v0, Llbd;->a:Ljava/lang/Object;

    .line 173
    .line 174
    sget-object v2, Ltau;->b:Ltau;

    .line 175
    .line 176
    invoke-static {v2}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 177
    .line 178
    .line 179
    move-result-object v2

    .line 180
    check-cast v0, Limy;

    .line 181
    .line 182
    iget-object v0, v0, Limy;->a:Ljava/lang/Object;

    .line 183
    .line 184
    check-cast v0, Limy;

    .line 185
    .line 186
    iget-object v0, v0, Limy;->a:Ljava/lang/Object;

    .line 187
    .line 188
    check-cast v0, Ltcg;

    .line 189
    .line 190
    iget-object v0, v0, Ltcg;->a:Lylb;

    .line 191
    .line 192
    check-cast v1, Ltbx;

    .line 193
    .line 194
    invoke-virtual {v0, v1, v2}, Lylb;->l(Ltbx;Ljava/util/List;)Lwyx;

    .line 195
    .line 196
    .line 197
    move-result-object v0

    .line 198
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 199
    .line 200
    .line 201
    move-result-object v0

    .line 202
    return-object v0

    .line 203
    :cond_3
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 204
    .line 205
    .line 206
    move-result-object v0

    .line 207
    return-object v0

    .line 208
    :pswitch_3
    move-object/from16 v1, p1

    .line 209
    .line 210
    check-cast v1, Lwoo;

    .line 211
    .line 212
    iget-object v2, v0, Llbd;->a:Ljava/lang/Object;

    .line 213
    .line 214
    iget-object v0, v0, Llbd;->b:Ljava/lang/Object;

    .line 215
    .line 216
    check-cast v0, Laalr;

    .line 217
    .line 218
    iget-object v3, v0, Laalr;->a:Ljava/lang/Object;

    .line 219
    .line 220
    check-cast v3, Lylb;

    .line 221
    .line 222
    check-cast v2, Ltaq;

    .line 223
    .line 224
    invoke-virtual {v3, v2, v1}, Lylb;->q(Ltaq;Lwoo;)Ltbx;

    .line 225
    .line 226
    .line 227
    move-result-object v1

    .line 228
    invoke-static {v1}, Limy;->i(Ltbx;)Lkyd;

    .line 229
    .line 230
    .line 231
    move-result-object v2

    .line 232
    invoke-static {v2}, Lvki;->bf(Lkyd;)Z

    .line 233
    .line 234
    .line 235
    move-result v2

    .line 236
    iget-object v0, v0, Laalr;->b:Ljava/lang/Object;

    .line 237
    .line 238
    if-nez v2, :cond_4

    .line 239
    .line 240
    sget-object v2, Ltau;->c:Ltau;

    .line 241
    .line 242
    check-cast v0, Limy;

    .line 243
    .line 244
    invoke-virtual {v0, v1, v2}, Limy;->j(Ltbx;Ltau;)Lycb;

    .line 245
    .line 246
    .line 247
    move-result-object v0

    .line 248
    return-object v0

    .line 249
    :cond_4
    move-object v2, v0

    .line 250
    check-cast v2, Limy;

    .line 251
    .line 252
    iget-object v2, v2, Limy;->a:Ljava/lang/Object;

    .line 253
    .line 254
    iget-object v3, v1, Ltbx;->a:Ljava/lang/String;

    .line 255
    .line 256
    check-cast v2, Limy;

    .line 257
    .line 258
    invoke-virtual {v2, v3}, Limy;->h(Ljava/lang/String;)Lj$/util/Optional;

    .line 259
    .line 260
    .line 261
    move-result-object v2

    .line 262
    new-instance v3, Lici;

    .line 263
    .line 264
    invoke-direct {v3, v1, v5}, Lici;-><init>(Ljava/lang/Object;I)V

    .line 265
    .line 266
    .line 267
    invoke-virtual {v2}, Lj$/util/Optional;->isPresent()Z

    .line 268
    .line 269
    .line 270
    move-result v4

    .line 271
    if-ne v11, v4, :cond_5

    .line 272
    .line 273
    invoke-virtual {v2}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 274
    .line 275
    .line 276
    move-result-object v2

    .line 277
    iget-object v3, v3, Lici;->a:Ljava/lang/Object;

    .line 278
    .line 279
    check-cast v2, Ltce;

    .line 280
    .line 281
    check-cast v3, Ltbx;

    .line 282
    .line 283
    invoke-interface {v2, v3}, Ltce;->c(Ltbx;)Lycb;

    .line 284
    .line 285
    .line 286
    move-result-object v2

    .line 287
    invoke-static {v2}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 288
    .line 289
    .line 290
    move-result-object v2

    .line 291
    :cond_5
    sget-object v3, Lxed;->a:Lwyx;

    .line 292
    .line 293
    invoke-static {v3}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 294
    .line 295
    .line 296
    move-result-object v3

    .line 297
    invoke-virtual {v2, v3}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 298
    .line 299
    .line 300
    move-result-object v2

    .line 301
    check-cast v2, Lycb;

    .line 302
    .line 303
    new-instance v3, Llbd;

    .line 304
    .line 305
    const/16 v4, 0x12

    .line 306
    .line 307
    invoke-direct {v3, v0, v1, v4}, Llbd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 308
    .line 309
    .line 310
    sget-object v0, Lyav;->a:Lyav;

    .line 311
    .line 312
    invoke-static {v2, v3, v0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 313
    .line 314
    .line 315
    move-result-object v0

    .line 316
    return-object v0

    .line 317
    :pswitch_4
    move-object/from16 v1, p1

    .line 318
    .line 319
    check-cast v1, Lwoo;

    .line 320
    .line 321
    iget-object v2, v0, Llbd;->a:Ljava/lang/Object;

    .line 322
    .line 323
    iget-object v0, v0, Llbd;->b:Ljava/lang/Object;

    .line 324
    .line 325
    check-cast v0, Laalr;

    .line 326
    .line 327
    iget-object v3, v0, Laalr;->a:Ljava/lang/Object;

    .line 328
    .line 329
    check-cast v3, Lylb;

    .line 330
    .line 331
    check-cast v2, Ltaq;

    .line 332
    .line 333
    invoke-virtual {v3, v2, v1}, Lylb;->q(Ltaq;Lwoo;)Ltbx;

    .line 334
    .line 335
    .line 336
    move-result-object v1

    .line 337
    invoke-static {v1}, Limy;->i(Ltbx;)Lkyd;

    .line 338
    .line 339
    .line 340
    move-result-object v2

    .line 341
    invoke-static {v2}, Lvki;->bf(Lkyd;)Z

    .line 342
    .line 343
    .line 344
    move-result v2

    .line 345
    iget-object v0, v0, Laalr;->b:Ljava/lang/Object;

    .line 346
    .line 347
    if-nez v2, :cond_6

    .line 348
    .line 349
    sget-object v2, Ltau;->c:Ltau;

    .line 350
    .line 351
    check-cast v0, Limy;

    .line 352
    .line 353
    invoke-virtual {v0, v1, v2}, Limy;->j(Ltbx;Ltau;)Lycb;

    .line 354
    .line 355
    .line 356
    move-result-object v0

    .line 357
    return-object v0

    .line 358
    :cond_6
    move-object v2, v0

    .line 359
    check-cast v2, Limy;

    .line 360
    .line 361
    iget-object v3, v2, Limy;->a:Ljava/lang/Object;

    .line 362
    .line 363
    check-cast v3, Limy;

    .line 364
    .line 365
    iget-object v3, v3, Limy;->c:Ljava/lang/Object;

    .line 366
    .line 367
    check-cast v3, Ltcr;

    .line 368
    .line 369
    invoke-virtual {v3, v1}, Ltcr;->b(Ltbx;)Lycb;

    .line 370
    .line 371
    .line 372
    move-result-object v3

    .line 373
    new-instance v4, Ltcc;

    .line 374
    .line 375
    invoke-direct {v4, v0, v1, v11, v8}, Ltcc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 376
    .line 377
    .line 378
    iget-object v2, v2, Limy;->c:Ljava/lang/Object;

    .line 379
    .line 380
    invoke-static {v3, v4, v2}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 381
    .line 382
    .line 383
    move-result-object v2

    .line 384
    new-instance v3, Ltcc;

    .line 385
    .line 386
    invoke-direct {v3, v0, v1, v10, v8}, Ltcc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 387
    .line 388
    .line 389
    sget-object v0, Lyav;->a:Lyav;

    .line 390
    .line 391
    invoke-static {v2, v3, v0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 392
    .line 393
    .line 394
    move-result-object v0

    .line 395
    return-object v0

    .line 396
    :pswitch_5
    move-object/from16 v1, p1

    .line 397
    .line 398
    check-cast v1, Lj$/util/Optional;

    .line 399
    .line 400
    invoke-virtual {v1}, Lj$/util/Optional;->isPresent()Z

    .line 401
    .line 402
    .line 403
    move-result v2

    .line 404
    iget-object v3, v0, Llbd;->a:Ljava/lang/Object;

    .line 405
    .line 406
    if-eqz v2, :cond_12

    .line 407
    .line 408
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 409
    .line 410
    .line 411
    move-result-object v1

    .line 412
    check-cast v1, Lacjv;

    .line 413
    .line 414
    sget-object v2, Lsxy;->a:Lxhg;

    .line 415
    .line 416
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 417
    .line 418
    .line 419
    move-result-object v7

    .line 420
    check-cast v7, Lxhd;

    .line 421
    .line 422
    const/16 v8, 0x221

    .line 423
    .line 424
    const-string v9, "com/google/android/libraries/inputmethod/voice/smartdictation/service/interaction/KeyboardEventHandler"

    .line 425
    .line 426
    const-string v12, "handleLanguageChangedDuringDictation"

    .line 427
    .line 428
    const-string v13, "KeyboardEventHandler.java"

    .line 429
    .line 430
    invoke-interface {v7, v9, v12, v8, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 431
    .line 432
    .line 433
    move-result-object v7

    .line 434
    check-cast v7, Lxhd;

    .line 435
    .line 436
    move-object v8, v3

    .line 437
    check-cast v8, Lsxy;

    .line 438
    .line 439
    iget-object v14, v8, Lsxy;->j:Lkyq;

    .line 440
    .line 441
    const-string v15, "keepDictatingOnLanguageChangeDuringDictation: %s [SD]"

    .line 442
    .line 443
    invoke-interface {v7, v15, v14}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 444
    .line 445
    .line 446
    invoke-virtual {v14}, Lkyq;->ordinal()I

    .line 447
    .line 448
    .line 449
    move-result v7

    .line 450
    if-eqz v7, :cond_11

    .line 451
    .line 452
    if-eq v7, v11, :cond_11

    .line 453
    .line 454
    if-eq v7, v6, :cond_11

    .line 455
    .line 456
    iget-object v0, v0, Llbd;->b:Ljava/lang/Object;

    .line 457
    .line 458
    iget-object v6, v8, Lsxy;->r:Lucg;

    .line 459
    .line 460
    sget-object v7, Lkxh;->a:Lkxh;

    .line 461
    .line 462
    check-cast v0, Lkyg;

    .line 463
    .line 464
    iget-object v15, v0, Lkyg;->c:Lesx;

    .line 465
    .line 466
    if-nez v15, :cond_7

    .line 467
    .line 468
    sget-object v15, Lesx;->a:Lesx;

    .line 469
    .line 470
    :cond_7
    invoke-virtual {v6, v15}, Lucg;->i(Lesx;)Ljava/util/Locale;

    .line 471
    .line 472
    .line 473
    move-result-object v15

    .line 474
    iget-object v4, v8, Lsxy;->u:Llhc;

    .line 475
    .line 476
    invoke-virtual {v4}, Llhc;->R()Ljava/util/Map;

    .line 477
    .line 478
    .line 479
    move-result-object v4

    .line 480
    if-eqz v4, :cond_8

    .line 481
    .line 482
    invoke-static {v4, v15, v7}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 483
    .line 484
    .line 485
    move-result-object v4

    .line 486
    move-object v7, v4

    .line 487
    check-cast v7, Lkxh;

    .line 488
    .line 489
    :cond_8
    sget-object v4, Lkxh;->b:Lkxh;

    .line 490
    .line 491
    if-ne v7, v4, :cond_e

    .line 492
    .line 493
    iget v4, v0, Lkyg;->d:I

    .line 494
    .line 495
    invoke-static {v4}, Lkyp;->b(I)Lkyp;

    .line 496
    .line 497
    .line 498
    move-result-object v4

    .line 499
    if-nez v4, :cond_9

    .line 500
    .line 501
    sget-object v4, Lkyp;->t:Lkyp;

    .line 502
    .line 503
    :cond_9
    invoke-virtual {v4}, Lkyp;->ordinal()I

    .line 504
    .line 505
    .line 506
    move-result v4

    .line 507
    if-eq v4, v5, :cond_c

    .line 508
    .line 509
    const/16 v1, 0xd

    .line 510
    .line 511
    if-eq v4, v1, :cond_b

    .line 512
    .line 513
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 514
    .line 515
    .line 516
    move-result-object v1

    .line 517
    check-cast v1, Lxhd;

    .line 518
    .line 519
    const/16 v2, 0x23e

    .line 520
    .line 521
    invoke-interface {v1, v9, v12, v2, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 522
    .line 523
    .line 524
    move-result-object v1

    .line 525
    check-cast v1, Lxhd;

    .line 526
    .line 527
    iget v0, v0, Lkyg;->d:I

    .line 528
    .line 529
    invoke-static {v0}, Lkyp;->b(I)Lkyp;

    .line 530
    .line 531
    .line 532
    move-result-object v0

    .line 533
    if-nez v0, :cond_a

    .line 534
    .line 535
    sget-object v0, Lkyp;->t:Lkyp;

    .line 536
    .line 537
    :cond_a
    const-string v2, "Failed while handling language change, unexpected interaction type %s [SD]"

    .line 538
    .line 539
    invoke-virtual {v0}, Lkyp;->a()I

    .line 540
    .line 541
    .line 542
    move-result v0

    .line 543
    invoke-interface {v1, v2, v0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 544
    .line 545
    .line 546
    sget-object v0, Lybx;->a:Lycb;

    .line 547
    .line 548
    return-object v0

    .line 549
    :cond_b
    iget-object v0, v8, Lsxy;->g:Ltea;

    .line 550
    .line 551
    invoke-interface {v0}, Ltea;->h()V

    .line 552
    .line 553
    .line 554
    iget-object v0, v8, Lsxy;->e:Lsxt;

    .line 555
    .line 556
    invoke-virtual {v0}, Lsxt;->b()Lycb;

    .line 557
    .line 558
    .line 559
    move-result-object v0

    .line 560
    return-object v0

    .line 561
    :cond_c
    iget-object v0, v0, Lkyg;->c:Lesx;

    .line 562
    .line 563
    if-nez v0, :cond_d

    .line 564
    .line 565
    sget-object v0, Lesx;->a:Lesx;

    .line 566
    .line 567
    :cond_d
    invoke-virtual {v6, v0}, Lucg;->i(Lesx;)Ljava/util/Locale;

    .line 568
    .line 569
    .line 570
    move-result-object v0

    .line 571
    iget-object v2, v1, Lacjv;->a:Ljava/lang/Object;

    .line 572
    .line 573
    check-cast v2, Lsqf;

    .line 574
    .line 575
    iget-object v4, v2, Lsqf;->p:Ltfc;

    .line 576
    .line 577
    sget-object v5, Ltfc;->a:Lxhg;

    .line 578
    .line 579
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 580
    .line 581
    .line 582
    move-result-object v5

    .line 583
    const/16 v6, 0x7c

    .line 584
    .line 585
    const-string v7, "MultilangConditionManagerImpl.kt"

    .line 586
    .line 587
    const-string v9, "com/google/android/libraries/inputmethod/voice/smartdictation/service/multilang/MultilangConditionManagerImpl"

    .line 588
    .line 589
    const-string v12, "onManualLanguageSwitch"

    .line 590
    .line 591
    invoke-interface {v5, v9, v12, v6, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 592
    .line 593
    .line 594
    move-result-object v5

    .line 595
    check-cast v5, Lxhd;

    .line 596
    .line 597
    const-string v6, "Manual language switch, disabling lang-id for the remaining session [SD]"

    .line 598
    .line 599
    invoke-interface {v5, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 600
    .line 601
    .line 602
    iget-object v4, v4, Ltfc;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 603
    .line 604
    invoke-virtual {v4, v11}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 605
    .line 606
    .line 607
    iget-object v4, v2, Lsqf;->d:Ltad;

    .line 608
    .line 609
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 610
    .line 611
    .line 612
    move-result-object v5

    .line 613
    invoke-interface {v4, v10, v5}, Ltad;->v(ZLj$/util/Optional;)V

    .line 614
    .line 615
    .line 616
    iget-object v4, v2, Lsqf;->i:Ltea;

    .line 617
    .line 618
    iget-object v2, v2, Lsqf;->m:Ltjn;

    .line 619
    .line 620
    iget-object v2, v2, Ltjn;->b:Ljava/util/Locale;

    .line 621
    .line 622
    invoke-interface {v4, v2, v0}, Ltea;->t(Ljava/util/Locale;Ljava/util/Locale;)V

    .line 623
    .line 624
    .line 625
    invoke-virtual {v1, v0, v10}, Lacjv;->D(Ljava/util/Locale;Z)Lycb;

    .line 626
    .line 627
    .line 628
    move-result-object v0

    .line 629
    new-instance v1, Lsrt;

    .line 630
    .line 631
    const/16 v2, 0x9

    .line 632
    .line 633
    invoke-direct {v1, v3, v2}, Lsrt;-><init>(Ljava/lang/Object;I)V

    .line 634
    .line 635
    .line 636
    iget-object v2, v8, Lsxy;->k:Lycf;

    .line 637
    .line 638
    invoke-static {v0, v1, v2}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 639
    .line 640
    .line 641
    move-result-object v0

    .line 642
    return-object v0

    .line 643
    :cond_e
    sget-object v0, Lkyq;->c:Lkyq;

    .line 644
    .line 645
    sget-object v2, Lkyq;->e:Lkyq;

    .line 646
    .line 647
    sget-object v4, Lkxh;->D:Lkxh;

    .line 648
    .line 649
    if-eq v14, v0, :cond_10

    .line 650
    .line 651
    if-ne v14, v2, :cond_f

    .line 652
    .line 653
    if-ne v7, v4, :cond_10

    .line 654
    .line 655
    :cond_f
    sget-object v0, Labat;->i:Labat;

    .line 656
    .line 657
    invoke-virtual {v8, v1, v0}, Lsxy;->g(Lacjv;Labat;)Lycb;

    .line 658
    .line 659
    .line 660
    move-result-object v0

    .line 661
    new-instance v1, Lszs;

    .line 662
    .line 663
    invoke-direct {v1, v3, v11}, Lszs;-><init>(Ljava/lang/Object;I)V

    .line 664
    .line 665
    .line 666
    iget-object v2, v8, Lsxy;->k:Lycf;

    .line 667
    .line 668
    invoke-static {v0, v1, v2}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 669
    .line 670
    .line 671
    move-result-object v0

    .line 672
    return-object v0

    .line 673
    :cond_10
    sget-object v0, Labat;->h:Labat;

    .line 674
    .line 675
    invoke-virtual {v8, v1, v0}, Lsxy;->g(Lacjv;Labat;)Lycb;

    .line 676
    .line 677
    .line 678
    move-result-object v0

    .line 679
    return-object v0

    .line 680
    :cond_11
    sget-object v0, Labat;->h:Labat;

    .line 681
    .line 682
    invoke-virtual {v8, v1, v0}, Lsxy;->g(Lacjv;Labat;)Lycb;

    .line 683
    .line 684
    .line 685
    move-result-object v0

    .line 686
    return-object v0

    .line 687
    :cond_12
    check-cast v3, Lsxy;

    .line 688
    .line 689
    iget-object v0, v3, Lsxy;->e:Lsxt;

    .line 690
    .line 691
    invoke-virtual {v0}, Lsxt;->b()Lycb;

    .line 692
    .line 693
    .line 694
    move-result-object v0

    .line 695
    return-object v0

    .line 696
    :pswitch_6
    move-object/from16 v1, p1

    .line 697
    .line 698
    check-cast v1, Lj$/util/Optional;

    .line 699
    .line 700
    sget-object v2, Lsxy;->a:Lxhg;

    .line 701
    .line 702
    invoke-virtual {v1}, Lj$/util/Optional;->isPresent()Z

    .line 703
    .line 704
    .line 705
    move-result v2

    .line 706
    if-eqz v2, :cond_13

    .line 707
    .line 708
    iget-object v0, v0, Llbd;->b:Ljava/lang/Object;

    .line 709
    .line 710
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 711
    .line 712
    .line 713
    move-result-object v1

    .line 714
    check-cast v1, Lacjv;

    .line 715
    .line 716
    invoke-interface {v0, v1}, Lyah;->a(Ljava/lang/Object;)Lycb;

    .line 717
    .line 718
    .line 719
    move-result-object v0

    .line 720
    return-object v0

    .line 721
    :cond_13
    iget-object v0, v0, Llbd;->a:Ljava/lang/Object;

    .line 722
    .line 723
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 724
    .line 725
    .line 726
    sget-object v0, Lybx;->a:Lycb;

    .line 727
    .line 728
    return-object v0

    .line 729
    :pswitch_7
    move-object/from16 v1, p1

    .line 730
    .line 731
    check-cast v1, Lj$/util/Optional;

    .line 732
    .line 733
    invoke-virtual {v1}, Lj$/util/Optional;->isPresent()Z

    .line 734
    .line 735
    .line 736
    move-result v2

    .line 737
    if-eqz v2, :cond_14

    .line 738
    .line 739
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 740
    .line 741
    .line 742
    move-result-object v2

    .line 743
    check-cast v2, Lstd;

    .line 744
    .line 745
    iget-object v2, v2, Lstd;->a:Ljava/util/List;

    .line 746
    .line 747
    invoke-static {v2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 748
    .line 749
    .line 750
    move-result-object v2

    .line 751
    new-instance v3, Lssl;

    .line 752
    .line 753
    invoke-direct {v3, v6}, Lssl;-><init>(I)V

    .line 754
    .line 755
    .line 756
    invoke-interface {v2, v3}, Lj$/util/stream/Stream;->noneMatch(Ljava/util/function/Predicate;)Z

    .line 757
    .line 758
    .line 759
    move-result v2

    .line 760
    if-eqz v2, :cond_14

    .line 761
    .line 762
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 763
    .line 764
    .line 765
    move-result-object v0

    .line 766
    return-object v0

    .line 767
    :cond_14
    iget-object v1, v0, Llbd;->b:Ljava/lang/Object;

    .line 768
    .line 769
    iget-object v0, v0, Llbd;->a:Ljava/lang/Object;

    .line 770
    .line 771
    check-cast v0, Lstc;

    .line 772
    .line 773
    iget-object v2, v0, Lstc;->f:Lylb;

    .line 774
    .line 775
    new-instance v3, Lsxh;

    .line 776
    .line 777
    check-cast v1, Lssy;

    .line 778
    .line 779
    invoke-direct {v3, v2, v1, v8}, Lsxh;-><init>(Lylb;Lssy;Lacvx;)V

    .line 780
    .line 781
    .line 782
    iget-object v1, v2, Lylb;->b:Ljava/lang/Object;

    .line 783
    .line 784
    invoke-static {v1, v10, v3, v9}, Lacyz;->t(Ladci;ILacxw;I)Lycb;

    .line 785
    .line 786
    .line 787
    move-result-object v1

    .line 788
    new-instance v2, Llax;

    .line 789
    .line 790
    const/16 v3, 0x11

    .line 791
    .line 792
    invoke-direct {v2, v3}, Llax;-><init>(I)V

    .line 793
    .line 794
    .line 795
    iget-object v0, v0, Lstc;->b:Ljava/util/concurrent/Executor;

    .line 796
    .line 797
    invoke-static {v1, v2, v0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 798
    .line 799
    .line 800
    move-result-object v0

    .line 801
    return-object v0

    .line 802
    :pswitch_8
    move-object/from16 v1, p1

    .line 803
    .line 804
    check-cast v1, Ljava/util/Locale;

    .line 805
    .line 806
    iget-object v4, v0, Llbd;->b:Ljava/lang/Object;

    .line 807
    .line 808
    check-cast v4, Lssp;

    .line 809
    .line 810
    iget-boolean v4, v4, Lssp;->c:Z

    .line 811
    .line 812
    const-string v12, "locale"

    .line 813
    .line 814
    invoke-static {v1, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 815
    .line 816
    .line 817
    iget-object v0, v0, Llbd;->a:Ljava/lang/Object;

    .line 818
    .line 819
    new-instance v17, Lrkp;

    .line 820
    .line 821
    check-cast v0, Lssr;

    .line 822
    .line 823
    iget-object v13, v0, Lssr;->c:Lspq;

    .line 824
    .line 825
    const/16 v21, 0xb

    .line 826
    .line 827
    const/16 v22, 0x0

    .line 828
    .line 829
    const/16 v20, 0x0

    .line 830
    .line 831
    move-object/from16 v19, v1

    .line 832
    .line 833
    move-object/from16 v18, v13

    .line 834
    .line 835
    invoke-direct/range {v17 .. v22}, Lrkp;-><init>(Lspq;Ljava/util/Locale;Lacvx;I[C)V

    .line 836
    .line 837
    .line 838
    move-object/from16 v13, v17

    .line 839
    .line 840
    move-object/from16 v14, v18

    .line 841
    .line 842
    iget-object v15, v14, Lspq;->d:Ladci;

    .line 843
    .line 844
    invoke-static {v15, v10, v13, v9}, Lacyz;->t(Ladci;ILacxw;I)Lycb;

    .line 845
    .line 846
    .line 847
    move-result-object v13

    .line 848
    invoke-static {v1, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 849
    .line 850
    .line 851
    move/from16 v23, v5

    .line 852
    .line 853
    new-instance v5, Lrkp;

    .line 854
    .line 855
    move/from16 v24, v6

    .line 856
    .line 857
    const/16 v6, 0x9

    .line 858
    .line 859
    invoke-direct {v5, v14, v1, v8, v6}, Lrkp;-><init>(Lspq;Ljava/util/Locale;Lacvx;I)V

    .line 860
    .line 861
    .line 862
    invoke-static {v15, v10, v5, v9}, Lacyz;->t(Ladci;ILacxw;I)Lycb;

    .line 863
    .line 864
    .line 865
    move-result-object v5

    .line 866
    const-string v6, "capitalization model"

    .line 867
    .line 868
    invoke-static {v5, v6, v1}, Lssr;->a(Lycb;Ljava/lang/String;Ljava/util/Locale;)Lorm;

    .line 869
    .line 870
    .line 871
    move-result-object v5

    .line 872
    invoke-static {v1, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 873
    .line 874
    .line 875
    new-instance v17, Lrkp;

    .line 876
    .line 877
    const/16 v21, 0xa

    .line 878
    .line 879
    invoke-direct/range {v17 .. v22}, Lrkp;-><init>(Lspq;Ljava/util/Locale;Lacvx;I[B)V

    .line 880
    .line 881
    .line 882
    move-object/from16 v6, v17

    .line 883
    .line 884
    invoke-static {v15, v10, v6, v9}, Lacyz;->t(Ladci;ILacxw;I)Lycb;

    .line 885
    .line 886
    .line 887
    move-result-object v6

    .line 888
    const-string v8, "capitalization vocab"

    .line 889
    .line 890
    invoke-static {v6, v8, v1}, Lssr;->a(Lycb;Ljava/lang/String;Ljava/util/Locale;)Lorm;

    .line 891
    .line 892
    .line 893
    move-result-object v6

    .line 894
    invoke-static {v1, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 895
    .line 896
    .line 897
    new-instance v17, Lrkp;

    .line 898
    .line 899
    const/16 v21, 0xf

    .line 900
    .line 901
    invoke-direct/range {v17 .. v22}, Lrkp;-><init>(Lspq;Ljava/util/Locale;Lacvx;I[F)V

    .line 902
    .line 903
    .line 904
    move-object/from16 v8, v17

    .line 905
    .line 906
    invoke-static {v15, v10, v8, v9}, Lacyz;->t(Ladci;ILacxw;I)Lycb;

    .line 907
    .line 908
    .line 909
    move-result-object v8

    .line 910
    const-string v14, "spoken punctuation model"

    .line 911
    .line 912
    invoke-static {v8, v14, v1}, Lssr;->a(Lycb;Ljava/lang/String;Ljava/util/Locale;)Lorm;

    .line 913
    .line 914
    .line 915
    move-result-object v8

    .line 916
    invoke-static {v1, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 917
    .line 918
    .line 919
    new-instance v17, Lrkp;

    .line 920
    .line 921
    const/16 v21, 0xe

    .line 922
    .line 923
    invoke-direct/range {v17 .. v22}, Lrkp;-><init>(Lspq;Ljava/util/Locale;Lacvx;I[Z)V

    .line 924
    .line 925
    .line 926
    move-object/from16 v2, v17

    .line 927
    .line 928
    move-object/from16 v14, v18

    .line 929
    .line 930
    const/16 v16, 0x6

    .line 931
    .line 932
    invoke-static {v15, v10, v2, v9}, Lacyz;->t(Ladci;ILacxw;I)Lycb;

    .line 933
    .line 934
    .line 935
    move-result-object v2

    .line 936
    const-string v15, "spoken punctuation config"

    .line 937
    .line 938
    invoke-static {v2, v15, v1}, Lssr;->a(Lycb;Ljava/lang/String;Ljava/util/Locale;)Lorm;

    .line 939
    .line 940
    .line 941
    move-result-object v25

    .line 942
    invoke-virtual {v14, v1}, Lspq;->a(Ljava/util/Locale;)Lycb;

    .line 943
    .line 944
    .line 945
    move-result-object v2

    .line 946
    const-string v14, "spoken emoji patterns"

    .line 947
    .line 948
    invoke-static {v2, v14, v1}, Lssr;->a(Lycb;Ljava/lang/String;Ljava/util/Locale;)Lorm;

    .line 949
    .line 950
    .line 951
    move-result-object v26

    .line 952
    invoke-static {v1, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 953
    .line 954
    .line 955
    new-instance v2, Ljava/lang/UnsupportedOperationException;

    .line 956
    .line 957
    const-string v14, "Suffix commands not supported"

    .line 958
    .line 959
    invoke-direct {v2, v14}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 960
    .line 961
    .line 962
    invoke-static {v2}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 963
    .line 964
    .line 965
    move-result-object v2

    .line 966
    const-string v15, "suffix command model"

    .line 967
    .line 968
    invoke-static {v2, v15, v1}, Lssr;->a(Lycb;Ljava/lang/String;Ljava/util/Locale;)Lorm;

    .line 969
    .line 970
    .line 971
    move-result-object v27

    .line 972
    invoke-static {v1, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 973
    .line 974
    .line 975
    new-instance v2, Ljava/lang/UnsupportedOperationException;

    .line 976
    .line 977
    invoke-direct {v2, v14}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 978
    .line 979
    .line 980
    invoke-static {v2}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 981
    .line 982
    .line 983
    move-result-object v2

    .line 984
    const-string v12, "suffix command config"

    .line 985
    .line 986
    invoke-static {v2, v12, v1}, Lssr;->a(Lycb;Ljava/lang/String;Ljava/util/Locale;)Lorm;

    .line 987
    .line 988
    .line 989
    move-result-object v28

    .line 990
    invoke-static {}, Lsye;->a()Z

    .line 991
    .line 992
    .line 993
    move-result v2

    .line 994
    if-eqz v2, :cond_15

    .line 995
    .line 996
    new-array v2, v7, [Lycb;

    .line 997
    .line 998
    aput-object v13, v2, v10

    .line 999
    .line 1000
    aput-object v5, v2, v11

    .line 1001
    .line 1002
    aput-object v6, v2, v3

    .line 1003
    .line 1004
    aput-object v8, v2, v9

    .line 1005
    .line 1006
    const/4 v3, 0x4

    .line 1007
    aput-object v25, v2, v3

    .line 1008
    .line 1009
    aput-object v26, v2, v24

    .line 1010
    .line 1011
    aput-object v27, v2, v16

    .line 1012
    .line 1013
    aput-object v28, v2, v23

    .line 1014
    .line 1015
    invoke-static {v2}, Lxku;->aL([Lycb;)Laccp;

    .line 1016
    .line 1017
    .line 1018
    move-result-object v2

    .line 1019
    new-instance v17, Lssq;

    .line 1020
    .line 1021
    move-object/from16 v18, v0

    .line 1022
    .line 1023
    move-object/from16 v19, v1

    .line 1024
    .line 1025
    move/from16 v20, v4

    .line 1026
    .line 1027
    move-object/from16 v22, v5

    .line 1028
    .line 1029
    move-object/from16 v23, v6

    .line 1030
    .line 1031
    move-object/from16 v24, v8

    .line 1032
    .line 1033
    move-object/from16 v21, v13

    .line 1034
    .line 1035
    invoke-direct/range {v17 .. v28}, Lssq;-><init>(Lssr;Ljava/util/Locale;ZLycb;Lycb;Lycb;Lycb;Lycb;Lycb;Lycb;Lycb;)V

    .line 1036
    .line 1037
    .line 1038
    move-object/from16 v3, v17

    .line 1039
    .line 1040
    iget-object v0, v0, Lssr;->b:Lycf;

    .line 1041
    .line 1042
    invoke-virtual {v2, v3, v0}, Laccp;->b(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 1043
    .line 1044
    .line 1045
    move-result-object v0

    .line 1046
    new-instance v2, Lrvg;

    .line 1047
    .line 1048
    invoke-direct {v2, v1, v7}, Lrvg;-><init>(Ljava/lang/Object;I)V

    .line 1049
    .line 1050
    .line 1051
    invoke-static {v2}, Ltjs;->a(Ljava/util/function/Consumer;)Lybn;

    .line 1052
    .line 1053
    .line 1054
    move-result-object v1

    .line 1055
    sget-object v2, Lyav;->a:Lyav;

    .line 1056
    .line 1057
    invoke-static {v0, v1, v2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 1058
    .line 1059
    .line 1060
    return-object v0

    .line 1061
    :cond_15
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1062
    .line 1063
    const-string v1, "Dictation JNI is not loaded or failed to load."

    .line 1064
    .line 1065
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1066
    .line 1067
    .line 1068
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 1069
    .line 1070
    .line 1071
    move-result-object v0

    .line 1072
    return-object v0

    .line 1073
    :pswitch_9
    move-object/from16 v1, p1

    .line 1074
    .line 1075
    check-cast v1, Ljava/lang/Void;

    .line 1076
    .line 1077
    iget-object v1, v0, Llbd;->a:Ljava/lang/Object;

    .line 1078
    .line 1079
    check-cast v1, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;

    .line 1080
    .line 1081
    iget-object v2, v1, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;->g:Ljava/util/function/Supplier;

    .line 1082
    .line 1083
    invoke-static {v2}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 1084
    .line 1085
    .line 1086
    move-result-object v2

    .line 1087
    check-cast v2, Ljava/lang/Boolean;

    .line 1088
    .line 1089
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1090
    .line 1091
    .line 1092
    move-result v2

    .line 1093
    if-eqz v2, :cond_16

    .line 1094
    .line 1095
    iget-object v15, v0, Llbd;->b:Ljava/lang/Object;

    .line 1096
    .line 1097
    iget-object v13, v1, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;->i:Lylb;

    .line 1098
    .line 1099
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 1100
    .line 1101
    .line 1102
    move-result-object v0

    .line 1103
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 1104
    .line 1105
    .line 1106
    move-result-wide v16

    .line 1107
    iget-object v0, v13, Lylb;->a:Ljava/lang/Object;

    .line 1108
    .line 1109
    check-cast v0, Landroid/content/Context;

    .line 1110
    .line 1111
    invoke-static {v0}, Lscp;->b(Landroid/content/Context;)Lscp;

    .line 1112
    .line 1113
    .line 1114
    move-result-object v0

    .line 1115
    invoke-virtual {v0}, Lscp;->d()Lycb;

    .line 1116
    .line 1117
    .line 1118
    move-result-object v14

    .line 1119
    new-instance v0, Lkpu;

    .line 1120
    .line 1121
    const/16 v1, 0x13

    .line 1122
    .line 1123
    invoke-direct {v0, v13, v1}, Lkpu;-><init>(Ljava/lang/Object;I)V

    .line 1124
    .line 1125
    .line 1126
    iget-object v1, v13, Lylb;->b:Ljava/lang/Object;

    .line 1127
    .line 1128
    invoke-static {v14, v0, v1}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 1129
    .line 1130
    .line 1131
    move-result-object v0

    .line 1132
    new-array v2, v3, [Lycb;

    .line 1133
    .line 1134
    aput-object v14, v2, v10

    .line 1135
    .line 1136
    aput-object v0, v2, v11

    .line 1137
    .line 1138
    invoke-static {v2}, Lxku;->aK([Lycb;)Laccp;

    .line 1139
    .line 1140
    .line 1141
    move-result-object v0

    .line 1142
    new-instance v12, Lsbj;

    .line 1143
    .line 1144
    const/16 v18, 0x0

    .line 1145
    .line 1146
    invoke-direct/range {v12 .. v18}, Lsbj;-><init>(Lylb;Lycb;Lqhw;JI)V

    .line 1147
    .line 1148
    .line 1149
    invoke-virtual {v0, v12, v1}, Laccp;->b(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 1150
    .line 1151
    .line 1152
    move-result-object v0

    .line 1153
    return-object v0

    .line 1154
    :cond_16
    sget-object v0, Lybx;->a:Lycb;

    .line 1155
    .line 1156
    return-object v0

    .line 1157
    :pswitch_a
    move-object/from16 v1, p1

    .line 1158
    .line 1159
    check-cast v1, Ljava/lang/Void;

    .line 1160
    .line 1161
    iget-object v1, v0, Llbd;->b:Ljava/lang/Object;

    .line 1162
    .line 1163
    check-cast v1, Lqro;

    .line 1164
    .line 1165
    iget-object v2, v1, Lqro;->f:Lqrz;

    .line 1166
    .line 1167
    iget-object v0, v0, Llbd;->a:Ljava/lang/Object;

    .line 1168
    .line 1169
    iget-boolean v2, v2, Lqrz;->e:Z

    .line 1170
    .line 1171
    if-eqz v2, :cond_17

    .line 1172
    .line 1173
    check-cast v0, Lxaf;

    .line 1174
    .line 1175
    invoke-virtual {v1, v0}, Lqro;->a(Lxaf;)Lorm;

    .line 1176
    .line 1177
    .line 1178
    move-result-object v0

    .line 1179
    return-object v0

    .line 1180
    :cond_17
    check-cast v0, Lxaf;

    .line 1181
    .line 1182
    invoke-virtual {v1, v0}, Lqro;->b(Lxaf;)Lorm;

    .line 1183
    .line 1184
    .line 1185
    move-result-object v0

    .line 1186
    return-object v0

    .line 1187
    :pswitch_b
    move-object/from16 v1, p1

    .line 1188
    .line 1189
    check-cast v1, Ljava/lang/Boolean;

    .line 1190
    .line 1191
    iget-object v1, v0, Llbd;->a:Ljava/lang/Object;

    .line 1192
    .line 1193
    invoke-static {}, Ltxi;->a()Ltxh;

    .line 1194
    .line 1195
    .line 1196
    move-result-object v2

    .line 1197
    check-cast v1, Ltwu;

    .line 1198
    .line 1199
    iget-object v1, v1, Ltwu;->c:Ljava/lang/String;

    .line 1200
    .line 1201
    invoke-virtual {v2, v1}, Ltxh;->b(Ljava/lang/String;)V

    .line 1202
    .line 1203
    .line 1204
    invoke-virtual {v2, v11}, Ltxh;->c(Z)V

    .line 1205
    .line 1206
    .line 1207
    invoke-virtual {v2}, Ltxh;->a()Ltxi;

    .line 1208
    .line 1209
    .line 1210
    move-result-object v1

    .line 1211
    iget-object v0, v0, Llbd;->b:Ljava/lang/Object;

    .line 1212
    .line 1213
    move-object v2, v0

    .line 1214
    check-cast v2, Lqbo;

    .line 1215
    .line 1216
    iget-object v2, v2, Lqbo;->i:Ltyt;

    .line 1217
    .line 1218
    invoke-virtual {v2, v1}, Ltyt;->e(Ltxi;)Lycb;

    .line 1219
    .line 1220
    .line 1221
    move-result-object v1

    .line 1222
    invoke-static {v1}, Lybv;->v(Lycb;)Lybv;

    .line 1223
    .line 1224
    .line 1225
    move-result-object v1

    .line 1226
    new-instance v2, Lfxv;

    .line 1227
    .line 1228
    const/16 v3, 0x14

    .line 1229
    .line 1230
    invoke-direct {v2, v0, v3}, Lfxv;-><init>(Ljava/lang/Object;I)V

    .line 1231
    .line 1232
    .line 1233
    sget-object v0, Lyav;->a:Lyav;

    .line 1234
    .line 1235
    invoke-virtual {v1, v2, v0}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 1236
    .line 1237
    .line 1238
    move-result-object v0

    .line 1239
    return-object v0

    .line 1240
    :pswitch_c
    move-object/from16 v1, p1

    .line 1241
    .line 1242
    check-cast v1, Ljava/lang/Void;

    .line 1243
    .line 1244
    iget-object v1, v0, Llbd;->b:Ljava/lang/Object;

    .line 1245
    .line 1246
    check-cast v1, Lovp;

    .line 1247
    .line 1248
    iget-object v1, v1, Lovp;->c:Lqbo;

    .line 1249
    .line 1250
    iget-object v0, v0, Llbd;->a:Ljava/lang/Object;

    .line 1251
    .line 1252
    check-cast v0, Ljava/lang/String;

    .line 1253
    .line 1254
    invoke-virtual {v1, v0}, Lqbo;->g(Ljava/lang/String;)Lycb;

    .line 1255
    .line 1256
    .line 1257
    move-result-object v0

    .line 1258
    return-object v0

    .line 1259
    :pswitch_d
    move-object/from16 v1, p1

    .line 1260
    .line 1261
    check-cast v1, Ljava/lang/Void;

    .line 1262
    .line 1263
    sget-object v1, Ltwu;->a:Ltwu;

    .line 1264
    .line 1265
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 1266
    .line 1267
    .line 1268
    move-result-object v1

    .line 1269
    invoke-virtual {v1}, Laawz;->O()V

    .line 1270
    .line 1271
    .line 1272
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 1273
    .line 1274
    check-cast v2, Ltwu;

    .line 1275
    .line 1276
    iget-object v3, v0, Llbd;->a:Ljava/lang/Object;

    .line 1277
    .line 1278
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1279
    .line 1280
    .line 1281
    iget v4, v2, Ltwu;->b:I

    .line 1282
    .line 1283
    or-int/2addr v4, v11

    .line 1284
    iput v4, v2, Ltwu;->b:I

    .line 1285
    .line 1286
    check-cast v3, Ljava/lang/String;

    .line 1287
    .line 1288
    iput-object v3, v2, Ltwu;->c:Ljava/lang/String;

    .line 1289
    .line 1290
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 1291
    .line 1292
    .line 1293
    move-result-object v1

    .line 1294
    check-cast v1, Ltwu;

    .line 1295
    .line 1296
    invoke-static {}, Lqbp;->r()Lqbd;

    .line 1297
    .line 1298
    .line 1299
    move-result-object v2

    .line 1300
    invoke-virtual {v2, v11}, Lqbd;->d(Z)V

    .line 1301
    .line 1302
    .line 1303
    invoke-virtual {v2, v11}, Lqbd;->b(Z)V

    .line 1304
    .line 1305
    .line 1306
    invoke-virtual {v2, v10}, Lqbd;->c(Z)V

    .line 1307
    .line 1308
    .line 1309
    invoke-virtual {v2}, Lqbd;->a()Lqbp;

    .line 1310
    .line 1311
    .line 1312
    move-result-object v2

    .line 1313
    iget-object v0, v0, Llbd;->b:Ljava/lang/Object;

    .line 1314
    .line 1315
    const-string v3, "en"

    .line 1316
    .line 1317
    invoke-static {v3}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 1318
    .line 1319
    .line 1320
    move-result-object v3

    .line 1321
    check-cast v0, Lovp;

    .line 1322
    .line 1323
    iget-object v0, v0, Lovp;->c:Lqbo;

    .line 1324
    .line 1325
    invoke-virtual {v0, v1, v2, v3}, Lqbo;->e(Ltwu;Lqbp;Lwrk;)Lycb;

    .line 1326
    .line 1327
    .line 1328
    move-result-object v0

    .line 1329
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 1330
    .line 1331
    .line 1332
    move-result-object v0

    .line 1333
    return-object v0

    .line 1334
    :pswitch_e
    const/16 v16, 0x6

    .line 1335
    .line 1336
    move-object/from16 v1, p1

    .line 1337
    .line 1338
    check-cast v1, Lepi;

    .line 1339
    .line 1340
    const-string v2, "prepareModel"

    .line 1341
    .line 1342
    const-string v3, "com/google/android/libraries/inputmethod/genai/GenAiPrivateInferenceAiCoreHandler"

    .line 1343
    .line 1344
    const-string v4, "GenAiPrivateInferenceAiCoreHandler.java"

    .line 1345
    .line 1346
    if-nez v1, :cond_18

    .line 1347
    .line 1348
    sget-object v0, Losv;->a:Lxhg;

    .line 1349
    .line 1350
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 1351
    .line 1352
    .line 1353
    move-result-object v0

    .line 1354
    check-cast v0, Lxhd;

    .line 1355
    .line 1356
    const/16 v1, 0xa5

    .line 1357
    .line 1358
    invoke-interface {v0, v3, v2, v1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1359
    .line 1360
    .line 1361
    move-result-object v0

    .line 1362
    check-cast v0, Lxhd;

    .line 1363
    .line 1364
    const-string v1, "Failed to get Gboard PI feature"

    .line 1365
    .line 1366
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1367
    .line 1368
    .line 1369
    sget-object v0, Losv;->b:Locc;

    .line 1370
    .line 1371
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 1372
    .line 1373
    .line 1374
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1375
    .line 1376
    const-string v1, "No suitable AI feature is found for Gboard PI"

    .line 1377
    .line 1378
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1379
    .line 1380
    .line 1381
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 1382
    .line 1383
    .line 1384
    move-result-object v0

    .line 1385
    return-object v0

    .line 1386
    :cond_18
    iget-object v5, v0, Llbd;->a:Ljava/lang/Object;

    .line 1387
    .line 1388
    iget-object v0, v0, Llbd;->b:Ljava/lang/Object;

    .line 1389
    .line 1390
    new-instance v6, Leqk;

    .line 1391
    .line 1392
    invoke-direct {v6}, Leqk;-><init>()V

    .line 1393
    .line 1394
    .line 1395
    check-cast v0, Losv;

    .line 1396
    .line 1397
    iget-object v7, v0, Losv;->e:Lepa;

    .line 1398
    .line 1399
    iput-object v7, v6, Leqk;->a:Lepa;

    .line 1400
    .line 1401
    const-string v7, ""

    .line 1402
    .line 1403
    invoke-virtual {v6, v7}, Leqk;->a(Ljava/lang/String;)V

    .line 1404
    .line 1405
    .line 1406
    new-instance v7, Leqi;

    .line 1407
    .line 1408
    const-wide/16 v8, 0x1e

    .line 1409
    .line 1410
    invoke-direct {v7, v8, v9}, Leqi;-><init>(J)V

    .line 1411
    .line 1412
    .line 1413
    iput-object v7, v6, Leqk;->e:Leqi;

    .line 1414
    .line 1415
    iput-object v1, v6, Leqk;->b:Lepi;

    .line 1416
    .line 1417
    const-string v1, "AIzaSyAhYNhZoDknRxX5yNN7qswJQPWYoONigc4"

    .line 1418
    .line 1419
    iput-object v1, v6, Leqk;->c:Ljava/lang/String;

    .line 1420
    .line 1421
    iput-byte v11, v6, Leqk;->g:B

    .line 1422
    .line 1423
    check-cast v5, Ljava/lang/String;

    .line 1424
    .line 1425
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 1426
    .line 1427
    .line 1428
    move-result v1

    .line 1429
    if-nez v1, :cond_19

    .line 1430
    .line 1431
    invoke-virtual {v6, v5}, Leqk;->a(Ljava/lang/String;)V

    .line 1432
    .line 1433
    .line 1434
    :cond_19
    sget-object v1, Losl;->q:Lomh;

    .line 1435
    .line 1436
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 1437
    .line 1438
    .line 1439
    move-result-object v1

    .line 1440
    check-cast v1, Ljava/lang/Long;

    .line 1441
    .line 1442
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 1443
    .line 1444
    .line 1445
    move-result-wide v12

    .line 1446
    const-wide/16 v14, 0x0

    .line 1447
    .line 1448
    cmp-long v1, v12, v14

    .line 1449
    .line 1450
    if-ltz v1, :cond_1b

    .line 1451
    .line 1452
    sget-object v1, Losv;->a:Lxhg;

    .line 1453
    .line 1454
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 1455
    .line 1456
    .line 1457
    move-result-object v1

    .line 1458
    check-cast v1, Lxhd;

    .line 1459
    .line 1460
    const/16 v5, 0xb6

    .line 1461
    .line 1462
    invoke-interface {v1, v3, v2, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1463
    .line 1464
    .line 1465
    move-result-object v1

    .line 1466
    check-cast v1, Lxhd;

    .line 1467
    .line 1468
    const-string v2, "Setting connection strategy to close on idle after %d seconds"

    .line 1469
    .line 1470
    invoke-interface {v1, v2, v12, v13}, Lxhd;->v(Ljava/lang/String;J)V

    .line 1471
    .line 1472
    .line 1473
    invoke-static {v12, v13}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 1474
    .line 1475
    .line 1476
    move-result-object v1

    .line 1477
    invoke-static {v1}, La;->S(Lj$/time/Duration;)Z

    .line 1478
    .line 1479
    .line 1480
    move-result v2

    .line 1481
    if-nez v2, :cond_1a

    .line 1482
    .line 1483
    new-instance v1, Leqi;

    .line 1484
    .line 1485
    invoke-direct {v1, v8, v9}, Leqi;-><init>(J)V

    .line 1486
    .line 1487
    .line 1488
    goto :goto_0

    .line 1489
    :cond_1a
    new-instance v2, Leqi;

    .line 1490
    .line 1491
    invoke-virtual {v1}, Lj$/time/Duration;->toSeconds()J

    .line 1492
    .line 1493
    .line 1494
    move-result-wide v3

    .line 1495
    invoke-direct {v2, v3, v4}, Leqi;-><init>(J)V

    .line 1496
    .line 1497
    .line 1498
    move-object v1, v2

    .line 1499
    :goto_0
    iput-object v1, v6, Leqk;->e:Leqi;

    .line 1500
    .line 1501
    :cond_1b
    iget-byte v1, v6, Leqk;->g:B

    .line 1502
    .line 1503
    if-ne v1, v11, :cond_1c

    .line 1504
    .line 1505
    iget-object v1, v6, Leqk;->a:Lepa;

    .line 1506
    .line 1507
    if-eqz v1, :cond_1c

    .line 1508
    .line 1509
    iget-object v2, v6, Leqk;->b:Lepi;

    .line 1510
    .line 1511
    if-eqz v2, :cond_1c

    .line 1512
    .line 1513
    iget-object v3, v6, Leqk;->c:Ljava/lang/String;

    .line 1514
    .line 1515
    if-eqz v3, :cond_1c

    .line 1516
    .line 1517
    iget-object v4, v6, Leqk;->d:Ljava/lang/String;

    .line 1518
    .line 1519
    if-eqz v4, :cond_1c

    .line 1520
    .line 1521
    iget-object v5, v6, Leqk;->e:Leqi;

    .line 1522
    .line 1523
    if-eqz v5, :cond_1c

    .line 1524
    .line 1525
    iget-object v6, v6, Leqk;->f:Lj$/util/Optional;

    .line 1526
    .line 1527
    new-instance v17, Leql;

    .line 1528
    .line 1529
    move-object/from16 v18, v1

    .line 1530
    .line 1531
    move-object/from16 v19, v2

    .line 1532
    .line 1533
    move-object/from16 v20, v3

    .line 1534
    .line 1535
    move-object/from16 v21, v4

    .line 1536
    .line 1537
    move-object/from16 v22, v5

    .line 1538
    .line 1539
    move-object/from16 v23, v6

    .line 1540
    .line 1541
    invoke-direct/range {v17 .. v23}, Leql;-><init>(Lepa;Lepi;Ljava/lang/String;Ljava/lang/String;Leqi;Lj$/util/Optional;)V

    .line 1542
    .line 1543
    .line 1544
    move-object/from16 v1, v17

    .line 1545
    .line 1546
    iget-object v2, v1, Leql;->f:Lj$/util/Optional;

    .line 1547
    .line 1548
    sget v3, Leqv;->h:I

    .line 1549
    .line 1550
    invoke-virtual {v2}, Lj$/util/Optional;->isPresent()Z

    .line 1551
    .line 1552
    .line 1553
    iget-object v2, v1, Leql;->a:Lepa;

    .line 1554
    .line 1555
    iget-object v3, v1, Leql;->b:Lepi;

    .line 1556
    .line 1557
    new-instance v4, Leqv;

    .line 1558
    .line 1559
    new-instance v5, Leqw;

    .line 1560
    .line 1561
    invoke-direct {v5, v11}, Leqw;-><init>(I)V

    .line 1562
    .line 1563
    .line 1564
    invoke-direct {v4, v2, v3, v5, v1}, Leqv;-><init>(Lepa;Lepi;Lepj;Leql;)V

    .line 1565
    .line 1566
    .line 1567
    invoke-virtual {v4}, Leps;->a()Lycb;

    .line 1568
    .line 1569
    .line 1570
    move-result-object v1

    .line 1571
    new-instance v2, Locl;

    .line 1572
    .line 1573
    move/from16 v3, v16

    .line 1574
    .line 1575
    invoke-direct {v2, v4, v3}, Locl;-><init>(Ljava/lang/Object;I)V

    .line 1576
    .line 1577
    .line 1578
    iget-object v0, v0, Losv;->f:Ljava/util/concurrent/Executor;

    .line 1579
    .line 1580
    invoke-static {v1, v2, v0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 1581
    .line 1582
    .line 1583
    move-result-object v0

    .line 1584
    return-object v0

    .line 1585
    :cond_1c
    new-instance v0, Ljava/lang/StringBuilder;

    .line 1586
    .line 1587
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 1588
    .line 1589
    .line 1590
    iget-object v1, v6, Leqk;->a:Lepa;

    .line 1591
    .line 1592
    if-nez v1, :cond_1d

    .line 1593
    .line 1594
    const-string v1, " aiCoreClient"

    .line 1595
    .line 1596
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1597
    .line 1598
    .line 1599
    :cond_1d
    iget-object v1, v6, Leqk;->b:Lepi;

    .line 1600
    .line 1601
    if-nez v1, :cond_1e

    .line 1602
    .line 1603
    const-string v1, " feature"

    .line 1604
    .line 1605
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1606
    .line 1607
    .line 1608
    :cond_1e
    iget-object v1, v6, Leqk;->c:Ljava/lang/String;

    .line 1609
    .line 1610
    if-nez v1, :cond_1f

    .line 1611
    .line 1612
    const-string v1, " authKey"

    .line 1613
    .line 1614
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1615
    .line 1616
    .line 1617
    :cond_1f
    iget-byte v1, v6, Leqk;->g:B

    .line 1618
    .line 1619
    if-nez v1, :cond_20

    .line 1620
    .line 1621
    const-string v1, " authKeyType"

    .line 1622
    .line 1623
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1624
    .line 1625
    .line 1626
    :cond_20
    iget-object v1, v6, Leqk;->d:Ljava/lang/String;

    .line 1627
    .line 1628
    if-nez v1, :cond_21

    .line 1629
    .line 1630
    const-string v1, " modelId"

    .line 1631
    .line 1632
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1633
    .line 1634
    .line 1635
    :cond_21
    iget-object v1, v6, Leqk;->e:Leqi;

    .line 1636
    .line 1637
    if-nez v1, :cond_22

    .line 1638
    .line 1639
    const-string v1, " connectionStrategy"

    .line 1640
    .line 1641
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1642
    .line 1643
    .line 1644
    :cond_22
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 1645
    .line 1646
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 1647
    .line 1648
    .line 1649
    move-result-object v0

    .line 1650
    const-string v2, "Missing required properties:"

    .line 1651
    .line 1652
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1653
    .line 1654
    .line 1655
    move-result-object v0

    .line 1656
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1657
    .line 1658
    .line 1659
    throw v1

    .line 1660
    :pswitch_f
    move-object/from16 v6, p1

    .line 1661
    .line 1662
    check-cast v6, Ljava/lang/Throwable;

    .line 1663
    .line 1664
    invoke-static {v6}, Losk;->i(Ljava/lang/Throwable;)Z

    .line 1665
    .line 1666
    .line 1667
    move-result v1

    .line 1668
    if-eqz v1, :cond_23

    .line 1669
    .line 1670
    iget-object v7, v0, Llbd;->b:Ljava/lang/Object;

    .line 1671
    .line 1672
    iget-object v8, v0, Llbd;->a:Ljava/lang/Object;

    .line 1673
    .line 1674
    sget-object v0, Losk;->a:Lxhg;

    .line 1675
    .line 1676
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1677
    .line 1678
    .line 1679
    move-result-object v0

    .line 1680
    const/16 v4, 0x124

    .line 1681
    .line 1682
    const-string v5, "FallbackPrivateInferenceHandler.java"

    .line 1683
    .line 1684
    const-string v1, "Astrea checkDependencyStatus threw connection exception, falling back to AiCore."

    .line 1685
    .line 1686
    const-string v2, "com/google/android/libraries/inputmethod/genai/FallbackPrivateInferenceHandler"

    .line 1687
    .line 1688
    const-string v3, "checkDependencyStatus"

    .line 1689
    .line 1690
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 1691
    .line 1692
    .line 1693
    check-cast v8, Losk;

    .line 1694
    .line 1695
    iget-object v0, v8, Losk;->c:Lotg;

    .line 1696
    .line 1697
    check-cast v7, Landroid/content/Context;

    .line 1698
    .line 1699
    invoke-interface {v0, v7}, Lotg;->b(Landroid/content/Context;)Lycb;

    .line 1700
    .line 1701
    .line 1702
    move-result-object v0

    .line 1703
    goto :goto_1

    .line 1704
    :cond_23
    sget-object v0, Losd;->a:Losd;

    .line 1705
    .line 1706
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1707
    .line 1708
    .line 1709
    move-result-object v0

    .line 1710
    goto :goto_1

    .line 1711
    :pswitch_10
    move-object/from16 v1, p1

    .line 1712
    .line 1713
    check-cast v1, Ljava/lang/Void;

    .line 1714
    .line 1715
    iget-object v1, v0, Llbd;->b:Ljava/lang/Object;

    .line 1716
    .line 1717
    check-cast v1, Lmwu;

    .line 1718
    .line 1719
    iget-object v1, v1, Lmwu;->c:Ljava/lang/String;

    .line 1720
    .line 1721
    iget-object v0, v0, Llbd;->a:Ljava/lang/Object;

    .line 1722
    .line 1723
    check-cast v0, Lsgf;

    .line 1724
    .line 1725
    invoke-virtual {v0, v1}, Lsgf;->b(Ljava/lang/String;)Lycb;

    .line 1726
    .line 1727
    .line 1728
    move-result-object v0

    .line 1729
    goto :goto_1

    .line 1730
    :pswitch_11
    move-object/from16 v1, p1

    .line 1731
    .line 1732
    check-cast v1, Ljava/lang/Void;

    .line 1733
    .line 1734
    iget-object v1, v0, Llbd;->b:Ljava/lang/Object;

    .line 1735
    .line 1736
    iget-object v0, v0, Llbd;->a:Ljava/lang/Object;

    .line 1737
    .line 1738
    check-cast v0, Llbi;

    .line 1739
    .line 1740
    check-cast v1, Llaw;

    .line 1741
    .line 1742
    invoke-virtual {v0, v1}, Llbi;->a(Llaw;)Lycb;

    .line 1743
    .line 1744
    .line 1745
    move-result-object v0

    .line 1746
    goto :goto_1

    .line 1747
    :pswitch_12
    move-object/from16 v1, p1

    .line 1748
    .line 1749
    check-cast v1, Llbs;

    .line 1750
    .line 1751
    iget-object v2, v0, Llbd;->a:Ljava/lang/Object;

    .line 1752
    .line 1753
    new-array v3, v11, [Ljava/lang/Object;

    .line 1754
    .line 1755
    aput-object v2, v3, v10

    .line 1756
    .line 1757
    iget-object v0, v0, Llbd;->b:Ljava/lang/Object;

    .line 1758
    .line 1759
    check-cast v0, Llba;

    .line 1760
    .line 1761
    iget-object v0, v0, Llba;->j:Llbk;

    .line 1762
    .line 1763
    const-string v2, "Sending URL request: uri=%s"

    .line 1764
    .line 1765
    invoke-virtual {v0, v2, v3}, Llbk;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 1766
    .line 1767
    .line 1768
    invoke-static {v1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 1769
    .line 1770
    .line 1771
    invoke-interface {v1}, Llbs;->a()Lycb;

    .line 1772
    .line 1773
    .line 1774
    move-result-object v0

    .line 1775
    goto :goto_1

    .line 1776
    :pswitch_13
    move-object/from16 v1, p1

    .line 1777
    .line 1778
    check-cast v1, Ljava/lang/Void;

    .line 1779
    .line 1780
    iget-object v1, v0, Llbd;->b:Ljava/lang/Object;

    .line 1781
    .line 1782
    iget-object v0, v0, Llbd;->a:Ljava/lang/Object;

    .line 1783
    .line 1784
    check-cast v0, Llbi;

    .line 1785
    .line 1786
    check-cast v1, Llaw;

    .line 1787
    .line 1788
    invoke-virtual {v0, v1}, Llbi;->a(Llaw;)Lycb;

    .line 1789
    .line 1790
    .line 1791
    move-result-object v0

    .line 1792
    goto :goto_1

    .line 1793
    :cond_24
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1794
    .line 1795
    .line 1796
    move-result-object v0

    .line 1797
    :goto_1
    return-object v0

    .line 1798
    nop

    .line 1799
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
