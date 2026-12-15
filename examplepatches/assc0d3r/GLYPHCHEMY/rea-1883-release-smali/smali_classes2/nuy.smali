.class public final synthetic Lnuy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field public final synthetic a:Lnva;

.field public final synthetic b:Ljava/lang/String;


# direct methods
.method public synthetic constructor <init>(Lnva;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnuy;->a:Lnva;

    .line 5
    .line 6
    iput-object p2, p0, Lnuy;->b:Ljava/lang/String;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 10

    .line 1
    check-cast p1, Lnue;

    .line 2
    .line 3
    iget-object v0, p0, Lnuy;->b:Ljava/lang/String;

    .line 4
    .line 5
    const-string v1, "ae:"

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    sget-object v1, Lxri;->l:Lxri;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    sget-object v1, Lxri;->h:Lxri;

    .line 17
    .line 18
    :goto_0
    iget-object p0, p0, Lnuy;->a:Lnva;

    .line 19
    .line 20
    sget-object v2, Lxri;->l:Lxri;

    .line 21
    .line 22
    invoke-virtual {v1, v2}, Lxri;->equals(Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    const-string v3, "Invalid input: %s"

    .line 27
    .line 28
    const/4 v4, 0x0

    .line 29
    const/4 v5, 0x1

    .line 30
    if-eqz v2, :cond_3

    .line 31
    .line 32
    const/4 v2, 0x3

    .line 33
    invoke-virtual {v0, v2}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    iget-object v2, p1, Lnue;->e:Lxaf;

    .line 38
    .line 39
    invoke-virtual {v2, v0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    if-nez v2, :cond_1

    .line 44
    .line 45
    sget-object p1, Lxed;->a:Lwyx;

    .line 46
    .line 47
    invoke-static {p1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    goto :goto_1

    .line 52
    :cond_1
    iget-object p1, p1, Lnue;->b:Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;

    .line 53
    .line 54
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->z()Lnty;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    invoke-static {v0}, La;->Y(Ljava/lang/String;)Z

    .line 59
    .line 60
    .line 61
    move-result v2

    .line 62
    if-eqz v2, :cond_2

    .line 63
    .line 64
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 65
    .line 66
    new-array v2, v5, [Ljava/lang/Object;

    .line 67
    .line 68
    aput-object v0, v2, v4

    .line 69
    .line 70
    invoke-static {v3, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    invoke-direct {p1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 78
    .line 79
    .line 80
    move-result-object p1

    .line 81
    goto :goto_1

    .line 82
    :cond_2
    check-cast p1, Lnua;

    .line 83
    .line 84
    iget-object p1, p1, Lnua;->a:Lcig;

    .line 85
    .line 86
    new-instance v2, Lhqt;

    .line 87
    .line 88
    const/16 v3, 0xf

    .line 89
    .line 90
    invoke-direct {v2, v0, v3}, Lhqt;-><init>(Ljava/lang/Object;I)V

    .line 91
    .line 92
    .line 93
    invoke-static {p1, v2}, Lcii;->n(Lcig;Lacxs;)Lycb;

    .line 94
    .line 95
    .line 96
    move-result-object p1

    .line 97
    :goto_1
    invoke-static {p1}, Lorm;->i(Lycb;)Lorm;

    .line 98
    .line 99
    .line 100
    move-result-object p1

    .line 101
    new-instance v0, Lgeg;

    .line 102
    .line 103
    const/16 v2, 0xe

    .line 104
    .line 105
    invoke-direct {v0, v1, v2}, Lgeg;-><init>(Ljava/lang/Object;I)V

    .line 106
    .line 107
    .line 108
    iget-object p0, p0, Lnva;->c:Lyce;

    .line 109
    .line 110
    invoke-virtual {p1, v0, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    return-object p0

    .line 115
    :cond_3
    iget-object v1, p1, Lnue;->b:Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;

    .line 116
    .line 117
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->A()Lnus;

    .line 118
    .line 119
    .line 120
    move-result-object v2

    .line 121
    const-string v6, "cek:"

    .line 122
    .line 123
    invoke-virtual {v0, v6}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 124
    .line 125
    .line 126
    move-result v6

    .line 127
    const/4 v7, 0x5

    .line 128
    const/4 v8, 0x4

    .line 129
    if-eqz v6, :cond_6

    .line 130
    .line 131
    invoke-virtual {v0, v8}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 132
    .line 133
    .line 134
    move-result-object v0

    .line 135
    iget-object p1, p1, Lnue;->f:Lxaf;

    .line 136
    .line 137
    invoke-virtual {p1, v0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 138
    .line 139
    .line 140
    move-result p1

    .line 141
    if-eqz p1, :cond_5

    .line 142
    .line 143
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->A()Lnus;

    .line 144
    .line 145
    .line 146
    move-result-object p1

    .line 147
    invoke-static {v0}, La;->Y(Ljava/lang/String;)Z

    .line 148
    .line 149
    .line 150
    move-result v1

    .line 151
    if-eqz v1, :cond_4

    .line 152
    .line 153
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 154
    .line 155
    new-array v1, v5, [Ljava/lang/Object;

    .line 156
    .line 157
    aput-object v0, v1, v4

    .line 158
    .line 159
    invoke-static {v3, v1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 160
    .line 161
    .line 162
    move-result-object v0

    .line 163
    invoke-direct {p1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    new-instance v0, Lyco;

    .line 167
    .line 168
    invoke-direct {v0, p1}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 169
    .line 170
    .line 171
    goto/16 :goto_2

    .line 172
    .line 173
    :cond_4
    check-cast p1, Lnuv;

    .line 174
    .line 175
    iget-object p1, p1, Lnuv;->a:Lcig;

    .line 176
    .line 177
    new-instance v1, Lexu;

    .line 178
    .line 179
    const/16 v2, 0xa

    .line 180
    .line 181
    invoke-direct {v1, v0, v2}, Lexu;-><init>(Ljava/lang/Object;I)V

    .line 182
    .line 183
    .line 184
    invoke-static {p1, v1}, Lcii;->n(Lcig;Lacxs;)Lycb;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    goto/16 :goto_2

    .line 189
    .line 190
    :cond_5
    invoke-static {}, Lnva;->n()Lycb;

    .line 191
    .line 192
    .line 193
    move-result-object v0

    .line 194
    goto/16 :goto_2

    .line 195
    .line 196
    :cond_6
    const-string v6, "all:"

    .line 197
    .line 198
    invoke-virtual {v0, v6}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 199
    .line 200
    .line 201
    move-result v6

    .line 202
    const/4 v9, 0x2

    .line 203
    if-eqz v6, :cond_9

    .line 204
    .line 205
    iget-object v2, p1, Lnue;->c:Lwze;

    .line 206
    .line 207
    invoke-virtual {v0, v8}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 208
    .line 209
    .line 210
    move-result-object v0

    .line 211
    invoke-virtual {v2, v0, v0}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 212
    .line 213
    .line 214
    move-result-object v0

    .line 215
    check-cast v0, Ljava/lang/String;

    .line 216
    .line 217
    iget-object p1, p1, Lnue;->d:Lxaf;

    .line 218
    .line 219
    invoke-virtual {p1, v0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 220
    .line 221
    .line 222
    move-result p1

    .line 223
    if-eqz p1, :cond_8

    .line 224
    .line 225
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->A()Lnus;

    .line 226
    .line 227
    .line 228
    move-result-object p1

    .line 229
    invoke-static {v0}, La;->Y(Ljava/lang/String;)Z

    .line 230
    .line 231
    .line 232
    move-result v1

    .line 233
    if-eqz v1, :cond_7

    .line 234
    .line 235
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 236
    .line 237
    new-array v1, v5, [Ljava/lang/Object;

    .line 238
    .line 239
    aput-object v0, v1, v4

    .line 240
    .line 241
    invoke-static {v3, v1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 242
    .line 243
    .line 244
    move-result-object v0

    .line 245
    invoke-direct {p1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 246
    .line 247
    .line 248
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 249
    .line 250
    .line 251
    move-result-object v0

    .line 252
    goto/16 :goto_2

    .line 253
    .line 254
    :cond_7
    check-cast p1, Lnuv;

    .line 255
    .line 256
    iget-object p1, p1, Lnuv;->a:Lcig;

    .line 257
    .line 258
    new-instance v1, Lhqt;

    .line 259
    .line 260
    const/16 v2, 0x10

    .line 261
    .line 262
    invoke-direct {v1, v0, v2}, Lhqt;-><init>(Ljava/lang/Object;I)V

    .line 263
    .line 264
    .line 265
    invoke-static {p1, v1}, Lcii;->n(Lcig;Lacxs;)Lycb;

    .line 266
    .line 267
    .line 268
    move-result-object p1

    .line 269
    invoke-static {p1}, Lorm;->i(Lycb;)Lorm;

    .line 270
    .line 271
    .line 272
    move-result-object p1

    .line 273
    new-instance v0, Lnta;

    .line 274
    .line 275
    invoke-direct {v0, v9}, Lnta;-><init>(I)V

    .line 276
    .line 277
    .line 278
    sget-object v1, Lyav;->a:Lyav;

    .line 279
    .line 280
    invoke-virtual {p1, v0, v1}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 281
    .line 282
    .line 283
    move-result-object v0

    .line 284
    goto/16 :goto_2

    .line 285
    .line 286
    :cond_8
    invoke-static {}, Lnva;->n()Lycb;

    .line 287
    .line 288
    .line 289
    move-result-object v0

    .line 290
    goto/16 :goto_2

    .line 291
    .line 292
    :cond_9
    const-string v6, "curated_ek"

    .line 293
    .line 294
    invoke-virtual {v0, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 295
    .line 296
    .line 297
    move-result v6

    .line 298
    if-eqz v6, :cond_a

    .line 299
    .line 300
    new-instance p1, Lexv;

    .line 301
    .line 302
    invoke-direct {p1, v7}, Lexv;-><init>(I)V

    .line 303
    .line 304
    .line 305
    check-cast v2, Lnuv;

    .line 306
    .line 307
    iget-object v0, v2, Lnuv;->a:Lcig;

    .line 308
    .line 309
    invoke-static {v0, p1}, Lcii;->n(Lcig;Lacxs;)Lycb;

    .line 310
    .line 311
    .line 312
    move-result-object v0

    .line 313
    goto/16 :goto_2

    .line 314
    .line 315
    :cond_a
    const-string v2, "_"

    .line 316
    .line 317
    invoke-virtual {v0, v2}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 318
    .line 319
    .line 320
    move-result v2

    .line 321
    if-eqz v2, :cond_d

    .line 322
    .line 323
    invoke-static {p1, v0}, Lnva;->a(Lnue;Ljava/lang/String;)Lwrk;

    .line 324
    .line 325
    .line 326
    move-result-object p1

    .line 327
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 328
    .line 329
    .line 330
    move-result v0

    .line 331
    if-eqz v0, :cond_c

    .line 332
    .line 333
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->A()Lnus;

    .line 334
    .line 335
    .line 336
    move-result-object v0

    .line 337
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 338
    .line 339
    .line 340
    move-result-object v1

    .line 341
    check-cast v1, Landroid/util/Pair;

    .line 342
    .line 343
    iget-object v1, v1, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 344
    .line 345
    check-cast v1, Ljava/lang/String;

    .line 346
    .line 347
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 348
    .line 349
    .line 350
    move-result-object p1

    .line 351
    check-cast p1, Landroid/util/Pair;

    .line 352
    .line 353
    iget-object p1, p1, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 354
    .line 355
    check-cast p1, Ljava/lang/String;

    .line 356
    .line 357
    invoke-static {v1}, La;->Y(Ljava/lang/String;)Z

    .line 358
    .line 359
    .line 360
    move-result v2

    .line 361
    if-nez v2, :cond_b

    .line 362
    .line 363
    invoke-static {p1}, La;->Y(Ljava/lang/String;)Z

    .line 364
    .line 365
    .line 366
    move-result v2

    .line 367
    if-nez v2, :cond_b

    .line 368
    .line 369
    check-cast v0, Lnuv;

    .line 370
    .line 371
    iget-object v0, v0, Lnuv;->a:Lcig;

    .line 372
    .line 373
    new-instance v2, Ldan;

    .line 374
    .line 375
    const/16 v3, 0x12

    .line 376
    .line 377
    invoke-direct {v2, v1, p1, v3}, Ldan;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 378
    .line 379
    .line 380
    invoke-static {v0, v2}, Lcii;->n(Lcig;Lacxs;)Lycb;

    .line 381
    .line 382
    .line 383
    move-result-object v0

    .line 384
    goto :goto_2

    .line 385
    :cond_b
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 386
    .line 387
    new-array v2, v9, [Ljava/lang/Object;

    .line 388
    .line 389
    aput-object v1, v2, v4

    .line 390
    .line 391
    aput-object p1, v2, v5

    .line 392
    .line 393
    const-string p1, "Invalid input emoji1: %s, emoji2: %s"

    .line 394
    .line 395
    invoke-static {p1, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 396
    .line 397
    .line 398
    move-result-object p1

    .line 399
    invoke-direct {v0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 400
    .line 401
    .line 402
    new-instance p1, Lyco;

    .line 403
    .line 404
    invoke-direct {p1, v0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 405
    .line 406
    .line 407
    move-object v0, p1

    .line 408
    goto :goto_2

    .line 409
    :cond_c
    invoke-static {}, Lnva;->n()Lycb;

    .line 410
    .line 411
    .line 412
    move-result-object v0

    .line 413
    goto :goto_2

    .line 414
    :cond_d
    iget-object v2, p1, Lnue;->c:Lwze;

    .line 415
    .line 416
    invoke-virtual {v2, v0, v0}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 417
    .line 418
    .line 419
    move-result-object v0

    .line 420
    check-cast v0, Ljava/lang/String;

    .line 421
    .line 422
    iget-object p1, p1, Lnue;->d:Lxaf;

    .line 423
    .line 424
    invoke-virtual {p1, v0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 425
    .line 426
    .line 427
    move-result p1

    .line 428
    if-eqz p1, :cond_f

    .line 429
    .line 430
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->A()Lnus;

    .line 431
    .line 432
    .line 433
    move-result-object p1

    .line 434
    invoke-static {v0}, La;->Y(Ljava/lang/String;)Z

    .line 435
    .line 436
    .line 437
    move-result v1

    .line 438
    if-eqz v1, :cond_e

    .line 439
    .line 440
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 441
    .line 442
    new-array v1, v5, [Ljava/lang/Object;

    .line 443
    .line 444
    aput-object v0, v1, v4

    .line 445
    .line 446
    invoke-static {v3, v1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 447
    .line 448
    .line 449
    move-result-object v0

    .line 450
    invoke-direct {p1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 451
    .line 452
    .line 453
    new-instance v0, Lyco;

    .line 454
    .line 455
    invoke-direct {v0, p1}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 456
    .line 457
    .line 458
    goto :goto_2

    .line 459
    :cond_e
    check-cast p1, Lnuv;

    .line 460
    .line 461
    iget-object p1, p1, Lnuv;->a:Lcig;

    .line 462
    .line 463
    new-instance v1, Lexu;

    .line 464
    .line 465
    const/16 v2, 0xb

    .line 466
    .line 467
    invoke-direct {v1, v0, v2}, Lexu;-><init>(Ljava/lang/Object;I)V

    .line 468
    .line 469
    .line 470
    invoke-static {p1, v1}, Lcii;->n(Lcig;Lacxs;)Lycb;

    .line 471
    .line 472
    .line 473
    move-result-object v0

    .line 474
    goto :goto_2

    .line 475
    :cond_f
    invoke-static {}, Lnva;->n()Lycb;

    .line 476
    .line 477
    .line 478
    move-result-object v0

    .line 479
    :goto_2
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 480
    .line 481
    .line 482
    move-result-object p1

    .line 483
    new-instance v0, Lnta;

    .line 484
    .line 485
    invoke-direct {v0, v7}, Lnta;-><init>(I)V

    .line 486
    .line 487
    .line 488
    iget-object p0, p0, Lnva;->c:Lyce;

    .line 489
    .line 490
    invoke-virtual {p1, v0, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 491
    .line 492
    .line 493
    move-result-object p0

    .line 494
    return-object p0
.end method
