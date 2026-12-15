.class public final synthetic Lnvh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lnvh;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lnvh;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lnvh;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lnvh;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnvh;->b:Ljava/lang/Object;

    iput-object p2, p0, Lnvh;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 14

    .line 1
    iget v0, p0, Lnvh;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0xd

    .line 4
    .line 5
    const/16 v2, 0xb

    .line 6
    .line 7
    const/16 v3, 0x8

    .line 8
    .line 9
    const/4 v4, 0x3

    .line 10
    const/4 v5, 0x0

    .line 11
    const/4 v6, 0x4

    .line 12
    const/4 v7, 0x0

    .line 13
    const/4 v8, 0x1

    .line 14
    packed-switch v0, :pswitch_data_0

    .line 15
    .line 16
    .line 17
    check-cast p1, Ljava/lang/Boolean;

    .line 18
    .line 19
    new-instance v0, Lwys;

    .line 20
    .line 21
    invoke-direct {v0, v6}, Lwym;-><init>(I)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    if-eqz p1, :cond_1f

    .line 29
    .line 30
    iget-object p1, p0, Lnvh;->b:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast p1, Lszy;

    .line 33
    .line 34
    iget-object v1, p1, Lszy;->c:Labso;

    .line 35
    .line 36
    invoke-interface {v1}, Labso;->get()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    check-cast v1, Limy;

    .line 41
    .line 42
    iget-object p1, p1, Lszy;->k:Luci;

    .line 43
    .line 44
    invoke-virtual {p1}, Luci;->q()Ltjz;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    invoke-virtual {p1}, Ltjz;->e()Ljava/util/Locale;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    sget-object v2, Lkxr;->b:Lkxr;

    .line 53
    .line 54
    invoke-virtual {v1, p1, v2}, Limy;->k(Ljava/util/Locale;Lkxr;)Ltbu;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    invoke-virtual {v0, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    goto/16 :goto_a

    .line 62
    .line 63
    :pswitch_0
    check-cast p1, Ljava/lang/Boolean;

    .line 64
    .line 65
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 66
    .line 67
    .line 68
    move-result p1

    .line 69
    if-eqz p1, :cond_0

    .line 70
    .line 71
    iget-object p1, p0, Lnvh;->b:Ljava/lang/Object;

    .line 72
    .line 73
    iget-object p0, p0, Lnvh;->a:Ljava/lang/Object;

    .line 74
    .line 75
    sget-object v0, Lxed;->a:Lwyx;

    .line 76
    .line 77
    check-cast p0, Lszy;

    .line 78
    .line 79
    iget-object v1, p0, Lszy;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 80
    .line 81
    invoke-virtual {v1, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    iget-object v0, p0, Lszy;->c:Labso;

    .line 85
    .line 86
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    check-cast v0, Limy;

    .line 91
    .line 92
    check-cast p1, Ltjz;

    .line 93
    .line 94
    invoke-virtual {p1}, Ltjz;->e()Ljava/util/Locale;

    .line 95
    .line 96
    .line 97
    move-result-object p1

    .line 98
    sget-object v1, Lkxr;->o:Lkxr;

    .line 99
    .line 100
    invoke-virtual {v0, p1, v1}, Limy;->k(Ljava/util/Locale;Lkxr;)Ltbu;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    iget-object v0, p0, Lszy;->b:Labso;

    .line 105
    .line 106
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object v1

    .line 110
    check-cast v1, Ltaa;

    .line 111
    .line 112
    invoke-static {p1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 113
    .line 114
    .line 115
    move-result-object v2

    .line 116
    invoke-interface {v1, v2}, Ltaa;->l(Lwyx;)Lwyx;

    .line 117
    .line 118
    .line 119
    move-result-object v1

    .line 120
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    check-cast v0, Ltaa;

    .line 125
    .line 126
    invoke-static {p1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 127
    .line 128
    .line 129
    move-result-object p1

    .line 130
    iget-object p0, p0, Lszy;->e:Labso;

    .line 131
    .line 132
    invoke-interface {p0}, Labso;->get()Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    check-cast p0, Ltbm;

    .line 137
    .line 138
    invoke-interface {p0}, Ltbm;->c()V

    .line 139
    .line 140
    .line 141
    const p0, 0x7f140093

    .line 142
    .line 143
    .line 144
    invoke-interface {v0, v1, p1, p0}, Ltaa;->m(Lwyx;Lwyx;I)Lwyx;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 149
    .line 150
    .line 151
    move-result-object v5

    .line 152
    return-object v5

    .line 153
    :cond_0
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 154
    .line 155
    .line 156
    move-result-object v5

    .line 157
    return-object v5

    .line 158
    :pswitch_1
    check-cast p1, Lwyx;

    .line 159
    .line 160
    iget-object v0, p0, Lnvh;->a:Ljava/lang/Object;

    .line 161
    .line 162
    new-instance v5, Ltbq;

    .line 163
    .line 164
    check-cast v0, Ltaq;

    .line 165
    .line 166
    invoke-virtual {v0}, Ltaq;->a()Lkxd;

    .line 167
    .line 168
    .line 169
    move-result-object v11

    .line 170
    invoke-virtual {v0}, Ltaq;->c()Ljava/util/Locale;

    .line 171
    .line 172
    .line 173
    move-result-object v12

    .line 174
    invoke-static {p1}, Lswn;->a(Lwyx;)Lwyx;

    .line 175
    .line 176
    .line 177
    move-result-object v0

    .line 178
    const-string v1, "suggestions"

    .line 179
    .line 180
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 181
    .line 182
    .line 183
    invoke-static {v0}, Lszz;->a(Lwyx;)Lj$/util/Optional;

    .line 184
    .line 185
    .line 186
    move-result-object v1

    .line 187
    invoke-static {v1}, Lacyo;->E(Lj$/util/Optional;)Ljava/lang/Object;

    .line 188
    .line 189
    .line 190
    move-result-object v1

    .line 191
    check-cast v1, Ltbu;

    .line 192
    .line 193
    if-eqz v1, :cond_1

    .line 194
    .line 195
    iget-object v1, v1, Ltbu;->a:Ljava/lang/String;

    .line 196
    .line 197
    if-nez v1, :cond_2

    .line 198
    .line 199
    :cond_1
    const-string v1, ""

    .line 200
    .line 201
    :cond_2
    move-object v9, v1

    .line 202
    iget-object p0, p0, Lnvh;->b:Ljava/lang/Object;

    .line 203
    .line 204
    check-cast p0, Laalr;

    .line 205
    .line 206
    iget-object p0, p0, Laalr;->c:Ljava/lang/Object;

    .line 207
    .line 208
    move-object v8, p0

    .line 209
    check-cast v8, Lszp;

    .line 210
    .line 211
    invoke-virtual {v8, v0}, Lszp;->l(Lwyx;)Lwyx;

    .line 212
    .line 213
    .line 214
    move-result-object v10

    .line 215
    const/4 v13, 0x1

    .line 216
    invoke-virtual/range {v8 .. v13}, Lszp;->p(Ljava/lang/String;Lwyx;Lkxd;Ljava/util/Locale;Z)Letb;

    .line 217
    .line 218
    .line 219
    move-result-object p0

    .line 220
    invoke-virtual {p0}, Laaxe;->q()Laawz;

    .line 221
    .line 222
    .line 223
    move-result-object p0

    .line 224
    sget-object v0, Lesw;->a:Lesw;

    .line 225
    .line 226
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 227
    .line 228
    .line 229
    move-result-object v0

    .line 230
    new-array v1, v7, [Ljava/lang/Object;

    .line 231
    .line 232
    const v2, 0x7f1400a3

    .line 233
    .line 234
    .line 235
    invoke-virtual {v8, v2, v1}, Lszp;->q(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 236
    .line 237
    .line 238
    move-result-object v1

    .line 239
    invoke-virtual {v0}, Laawz;->O()V

    .line 240
    .line 241
    .line 242
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 243
    .line 244
    check-cast v2, Lesw;

    .line 245
    .line 246
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 247
    .line 248
    .line 249
    iput-object v1, v2, Lesw;->b:Ljava/lang/String;

    .line 250
    .line 251
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 252
    .line 253
    .line 254
    move-result-object v0

    .line 255
    check-cast v0, Lesw;

    .line 256
    .line 257
    invoke-virtual {p0}, Laawz;->O()V

    .line 258
    .line 259
    .line 260
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 261
    .line 262
    check-cast v1, Letb;

    .line 263
    .line 264
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 265
    .line 266
    .line 267
    iput-object v0, v1, Letb;->d:Lesw;

    .line 268
    .line 269
    iget v0, v1, Letb;->b:I

    .line 270
    .line 271
    or-int/2addr v0, v3

    .line 272
    iput v0, v1, Letb;->b:I

    .line 273
    .line 274
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 275
    .line 276
    .line 277
    move-result-object p0

    .line 278
    const-string v0, "build(...)"

    .line 279
    .line 280
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 281
    .line 282
    .line 283
    check-cast p0, Letb;

    .line 284
    .line 285
    invoke-direct {v5, p0, p1}, Ltbq;-><init>(Letb;Ljava/util/List;)V

    .line 286
    .line 287
    .line 288
    return-object v5

    .line 289
    :pswitch_2
    iget-object v0, p0, Lnvh;->a:Ljava/lang/Object;

    .line 290
    .line 291
    check-cast p1, Landroid/net/Uri;

    .line 292
    .line 293
    :try_start_0
    check-cast v0, Lstz;

    .line 294
    .line 295
    iget-object v0, v0, Lstz;->e:Lysr;

    .line 296
    .line 297
    new-instance v1, Lvnv;

    .line 298
    .line 299
    invoke-direct {v1, v4}, Lvnv;-><init>(I)V

    .line 300
    .line 301
    .line 302
    invoke-virtual {v0, p1, v1}, Lysr;->i(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;

    .line 303
    .line 304
    .line 305
    move-result-object p1

    .line 306
    check-cast p1, [B

    .line 307
    .line 308
    invoke-static {p1}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 309
    .line 310
    .line 311
    move-result-object p1

    .line 312
    invoke-virtual {p1}, Lj$/util/Optional;->isPresent()Z

    .line 313
    .line 314
    .line 315
    move-result v0

    .line 316
    if-ne v8, v0, :cond_3

    .line 317
    .line 318
    invoke-virtual {p1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 319
    .line 320
    .line 321
    move-result-object p1

    .line 322
    check-cast p1, [B

    .line 323
    .line 324
    invoke-static {p1}, Laawg;->s([B)Laawg;

    .line 325
    .line 326
    .line 327
    move-result-object p1

    .line 328
    invoke-static {p1}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 329
    .line 330
    .line 331
    move-result-object p1

    .line 332
    :cond_3
    sget-object v0, Laawg;->d:Laawg;

    .line 333
    .line 334
    invoke-virtual {p1, v0}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 335
    .line 336
    .line 337
    move-result-object p1

    .line 338
    move-object v5, p1

    .line 339
    check-cast v5, Laawg;
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 340
    .line 341
    return-object v5

    .line 342
    :catch_0
    move-exception v0

    .line 343
    move-object p1, v0

    .line 344
    iget-object p0, p0, Lnvh;->b:Ljava/lang/Object;

    .line 345
    .line 346
    sget-object v0, Lstz;->a:Lxhg;

    .line 347
    .line 348
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 349
    .line 350
    .line 351
    move-result-object v0

    .line 352
    check-cast v0, Lxhd;

    .line 353
    .line 354
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 355
    .line 356
    .line 357
    move-result-object p1

    .line 358
    check-cast p1, Lxhd;

    .line 359
    .line 360
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/fulfillment/emoji/nlu/NativeEmojiNluLoader"

    .line 361
    .line 362
    const-string v1, "loadSpokenEmojiPatterns"

    .line 363
    .line 364
    const/16 v2, 0x67

    .line 365
    .line 366
    const-string v3, "NativeEmojiNluLoader.java"

    .line 367
    .line 368
    invoke-interface {p1, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 369
    .line 370
    .line 371
    move-result-object p1

    .line 372
    check-cast p1, Lxhd;

    .line 373
    .line 374
    check-cast p0, Lsty;

    .line 375
    .line 376
    iget-object p0, p0, Lsty;->a:Ljava/util/Locale;

    .line 377
    .line 378
    const-string v0, "Failed loading emoji nlu handler because the spoken emoji patterns file could not be opened, locale %s. [SD]"

    .line 379
    .line 380
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 381
    .line 382
    .line 383
    sget-object v5, Laawg;->d:Laawg;

    .line 384
    .line 385
    return-object v5

    .line 386
    :pswitch_3
    check-cast p1, Ljava/lang/Exception;

    .line 387
    .line 388
    sget-object v0, Lstw;->a:Lxhg;

    .line 389
    .line 390
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 391
    .line 392
    .line 393
    move-result-object v0

    .line 394
    check-cast v0, Lxhd;

    .line 395
    .line 396
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 397
    .line 398
    .line 399
    move-result-object p1

    .line 400
    check-cast p1, Lxhd;

    .line 401
    .line 402
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MINUTES:Ljava/util/concurrent/TimeUnit;

    .line 403
    .line 404
    invoke-interface {p1, v8, v0}, Lxhd;->g(ILjava/util/concurrent/TimeUnit;)Lxhu;

    .line 405
    .line 406
    .line 407
    move-result-object p1

    .line 408
    check-cast p1, Lxhd;

    .line 409
    .line 410
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/fulfillment/emoji/nlu/NativeEmojiNluCache"

    .line 411
    .line 412
    const-string v1, "loadEmojiNluHandler"

    .line 413
    .line 414
    const/16 v2, 0x4d

    .line 415
    .line 416
    const-string v4, "NativeEmojiNluCache.java"

    .line 417
    .line 418
    invoke-interface {p1, v0, v1, v2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 419
    .line 420
    .line 421
    move-result-object p1

    .line 422
    check-cast p1, Lxhd;

    .line 423
    .line 424
    iget-object v0, p0, Lnvh;->a:Ljava/lang/Object;

    .line 425
    .line 426
    check-cast v0, Lsty;

    .line 427
    .line 428
    const-string v1, "Loading emoji nlu handler for %s failed. [SD]"

    .line 429
    .line 430
    iget-object v0, v0, Lsty;->a:Ljava/util/Locale;

    .line 431
    .line 432
    invoke-interface {p1, v1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 433
    .line 434
    .line 435
    iget-object p0, p0, Lnvh;->b:Ljava/lang/Object;

    .line 436
    .line 437
    check-cast p0, Lstw;

    .line 438
    .line 439
    iget-object p0, p0, Lstw;->d:Ltea;

    .line 440
    .line 441
    invoke-interface {p0, v3}, Ltea;->I(I)V

    .line 442
    .line 443
    .line 444
    new-instance v5, Lsub;

    .line 445
    .line 446
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 447
    .line 448
    .line 449
    return-object v5

    .line 450
    :pswitch_4
    check-cast p1, Ljava/util/concurrent/TimeoutException;

    .line 451
    .line 452
    sget-object v0, Lstw;->a:Lxhg;

    .line 453
    .line 454
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 455
    .line 456
    .line 457
    move-result-object v0

    .line 458
    check-cast v0, Lxhd;

    .line 459
    .line 460
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 461
    .line 462
    .line 463
    move-result-object p1

    .line 464
    check-cast p1, Lxhd;

    .line 465
    .line 466
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MINUTES:Ljava/util/concurrent/TimeUnit;

    .line 467
    .line 468
    invoke-interface {p1, v8, v0}, Lxhd;->g(ILjava/util/concurrent/TimeUnit;)Lxhu;

    .line 469
    .line 470
    .line 471
    move-result-object p1

    .line 472
    check-cast p1, Lxhd;

    .line 473
    .line 474
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/fulfillment/emoji/nlu/NativeEmojiNluCache"

    .line 475
    .line 476
    const-string v1, "loadEmojiNluHandler"

    .line 477
    .line 478
    const/16 v2, 0x43

    .line 479
    .line 480
    const-string v3, "NativeEmojiNluCache.java"

    .line 481
    .line 482
    invoke-interface {p1, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 483
    .line 484
    .line 485
    move-result-object p1

    .line 486
    check-cast p1, Lxhd;

    .line 487
    .line 488
    iget-object v0, p0, Lnvh;->a:Ljava/lang/Object;

    .line 489
    .line 490
    check-cast v0, Lsty;

    .line 491
    .line 492
    const-string v1, "Loading emoji nlu handler for %s timed out. [SD]"

    .line 493
    .line 494
    iget-object v0, v0, Lsty;->a:Ljava/util/Locale;

    .line 495
    .line 496
    invoke-interface {p1, v1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 497
    .line 498
    .line 499
    iget-object p0, p0, Lnvh;->b:Ljava/lang/Object;

    .line 500
    .line 501
    check-cast p0, Lstw;

    .line 502
    .line 503
    iget-object p0, p0, Lstw;->d:Ltea;

    .line 504
    .line 505
    const/4 p1, 0x7

    .line 506
    invoke-interface {p0, p1}, Ltea;->I(I)V

    .line 507
    .line 508
    .line 509
    new-instance v5, Lsub;

    .line 510
    .line 511
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 512
    .line 513
    .line 514
    return-object v5

    .line 515
    :pswitch_5
    check-cast p1, Ljava/lang/Exception;

    .line 516
    .line 517
    sget-object v0, Lssr;->a:Lxhg;

    .line 518
    .line 519
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 520
    .line 521
    .line 522
    move-result-object v0

    .line 523
    check-cast v0, Lxhd;

    .line 524
    .line 525
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 526
    .line 527
    .line 528
    move-result-object p1

    .line 529
    check-cast p1, Lxhd;

    .line 530
    .line 531
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/formatter/NativeFormatterLoader"

    .line 532
    .line 533
    const-string v1, "failuresAsEmpty"

    .line 534
    .line 535
    const/16 v2, 0x79

    .line 536
    .line 537
    const-string v3, "NativeFormatterLoader.java"

    .line 538
    .line 539
    invoke-interface {p1, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 540
    .line 541
    .line 542
    move-result-object p1

    .line 543
    check-cast p1, Lxhd;

    .line 544
    .line 545
    iget-object v0, p0, Lnvh;->a:Ljava/lang/Object;

    .line 546
    .line 547
    const-string v1, "Failed loading formatter data [%s] for [%s] [SD]"

    .line 548
    .line 549
    iget-object p0, p0, Lnvh;->b:Ljava/lang/Object;

    .line 550
    .line 551
    invoke-interface {p1, v1, p0, v0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 552
    .line 553
    .line 554
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 555
    .line 556
    .line 557
    move-result-object v5

    .line 558
    return-object v5

    .line 559
    :pswitch_6
    move-object v5, p1

    .line 560
    check-cast v5, Laayi;

    .line 561
    .line 562
    invoke-interface {v5}, Laayi;->j()[B

    .line 563
    .line 564
    .line 565
    move-result-object p1

    .line 566
    iget-object v0, p0, Lnvh;->a:Ljava/lang/Object;

    .line 567
    .line 568
    invoke-interface {v0, p1}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 569
    .line 570
    .line 571
    move-result-object p1

    .line 572
    check-cast p1, [B

    .line 573
    .line 574
    iget-object v1, p0, Lnvh;->b:Ljava/lang/Object;

    .line 575
    .line 576
    const-string p0, "ProtoStoreWrapper.java"

    .line 577
    .line 578
    if-nez p1, :cond_4

    .line 579
    .line 580
    sget-object p1, Lsij;->a:Lxhg;

    .line 581
    .line 582
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 583
    .line 584
    .line 585
    move-result-object p1

    .line 586
    check-cast p1, Lxhd;

    .line 587
    .line 588
    const-string v0, "com/google/android/libraries/inputmethod/userfeaturecache/ProtoStoreWrapper"

    .line 589
    .line 590
    const-string v1, "updateSerializedProtoAsync"

    .line 591
    .line 592
    const/16 v2, 0x7d

    .line 593
    .line 594
    invoke-interface {p1, v0, v1, v2, p0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 595
    .line 596
    .line 597
    move-result-object p0

    .line 598
    check-cast p0, Lxhd;

    .line 599
    .line 600
    const-string p1, "Update method returns null."

    .line 601
    .line 602
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 603
    .line 604
    .line 605
    return-object v5

    .line 606
    :cond_4
    monitor-enter v1

    .line 607
    :try_start_1
    move-object v0, v1

    .line 608
    check-cast v0, Lsij;

    .line 609
    .line 610
    iget-object v0, v0, Lsij;->b:Laayi;

    .line 611
    .line 612
    invoke-interface {v0}, Laayi;->I()Laayo;

    .line 613
    .line 614
    .line 615
    move-result-object v0

    .line 616
    invoke-interface {v0, p1}, Laayo;->f([B)Ljava/lang/Object;

    .line 617
    .line 618
    .line 619
    move-result-object v5
    :try_end_1
    .catch Laaya; {:try_start_1 .. :try_end_1} :catch_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 620
    :try_start_2
    monitor-exit v1

    .line 621
    return-object v5

    .line 622
    :catch_1
    move-exception v0

    .line 623
    move-object p1, v0

    .line 624
    sget-object v0, Lsij;->a:Lxhg;

    .line 625
    .line 626
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 627
    .line 628
    .line 629
    move-result-object v0

    .line 630
    check-cast v0, Lxhd;

    .line 631
    .line 632
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 633
    .line 634
    .line 635
    move-result-object p1

    .line 636
    check-cast p1, Lxhd;

    .line 637
    .line 638
    const-string v0, "com/google/android/libraries/inputmethod/userfeaturecache/ProtoStoreWrapper"

    .line 639
    .line 640
    const-string v2, "updateSerializedProtoAsync"

    .line 641
    .line 642
    const/16 v3, 0x84

    .line 643
    .line 644
    invoke-interface {p1, v0, v2, v3, p0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 645
    .line 646
    .line 647
    move-result-object p0

    .line 648
    check-cast p0, Lxhd;

    .line 649
    .line 650
    const-string p1, "Fail to parse protobuf: %s."

    .line 651
    .line 652
    move-object v0, v1

    .line 653
    check-cast v0, Lsij;

    .line 654
    .line 655
    iget-object v0, v0, Lsij;->b:Laayi;

    .line 656
    .line 657
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 658
    .line 659
    .line 660
    move-result-object v0

    .line 661
    invoke-virtual {v0}, Ljava/lang/Class;->getCanonicalName()Ljava/lang/String;

    .line 662
    .line 663
    .line 664
    move-result-object v0

    .line 665
    invoke-interface {p0, p1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 666
    .line 667
    .line 668
    monitor-exit v1

    .line 669
    return-object v5

    .line 670
    :goto_0
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 671
    throw p0

    .line 672
    :catchall_0
    move-exception v0

    .line 673
    move-object p0, v0

    .line 674
    goto :goto_0

    .line 675
    :pswitch_7
    check-cast p1, Labpu;

    .line 676
    .line 677
    iget-object p0, p0, Lnvh;->a:Ljava/lang/Object;

    .line 678
    .line 679
    if-nez p1, :cond_5

    .line 680
    .line 681
    sget-object p1, Lxed;->a:Lwyx;

    .line 682
    .line 683
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 684
    .line 685
    .line 686
    move-result-object v0

    .line 687
    invoke-static {p0, p1, v0}, Lshf;->c(Lsjz;Lwyx;Lj$/time/Instant;)V

    .line 688
    .line 689
    .line 690
    goto :goto_2

    .line 691
    :cond_5
    new-instance v0, Lwys;

    .line 692
    .line 693
    invoke-direct {v0, v6}, Lwym;-><init>(I)V

    .line 694
    .line 695
    .line 696
    iget-object v1, p1, Labpu;->b:Laaxu;

    .line 697
    .line 698
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 699
    .line 700
    .line 701
    move-result-object v1

    .line 702
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 703
    .line 704
    .line 705
    move-result v2

    .line 706
    if-eqz v2, :cond_6

    .line 707
    .line 708
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 709
    .line 710
    .line 711
    move-result-object v2

    .line 712
    check-cast v2, Labpo;

    .line 713
    .line 714
    iget-object v2, v2, Labpo;->b:Laaxu;

    .line 715
    .line 716
    invoke-virtual {v0, v2}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 717
    .line 718
    .line 719
    goto :goto_1

    .line 720
    :cond_6
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 721
    .line 722
    .line 723
    move-result-object v0

    .line 724
    sget-object v1, Lshf;->a:Lxhg;

    .line 725
    .line 726
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 727
    .line 728
    .line 729
    move-result-object v1

    .line 730
    check-cast v1, Lxhd;

    .line 731
    .line 732
    const-string v2, "com/google/android/libraries/inputmethod/userfeaturecache/DeviceContextMuseStatsUpdater"

    .line 733
    .line 734
    const-string v3, "handleQueryResponse"

    .line 735
    .line 736
    const/16 v4, 0x1d0

    .line 737
    .line 738
    const-string v5, "DeviceContextMuseStatsUpdater.java"

    .line 739
    .line 740
    invoke-interface {v1, v2, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 741
    .line 742
    .line 743
    move-result-object v1

    .line 744
    check-cast v1, Lxhd;

    .line 745
    .line 746
    iget-object p1, p1, Labpu;->b:Laaxu;

    .line 747
    .line 748
    invoke-interface {p1}, Laaxu;->size()I

    .line 749
    .line 750
    .line 751
    move-result p1

    .line 752
    move-object v2, v0

    .line 753
    check-cast v2, Lxed;

    .line 754
    .line 755
    iget v2, v2, Lxed;->d:I

    .line 756
    .line 757
    const-string v3, "DeviceContextService returned %d sessions, %d entities"

    .line 758
    .line 759
    invoke-interface {v1, v3, p1, v2}, Lxhd;->z(Ljava/lang/String;II)V

    .line 760
    .line 761
    .line 762
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 763
    .line 764
    .line 765
    move-result-object p1

    .line 766
    invoke-static {p0, v0, p1}, Lshf;->c(Lsjz;Lwyx;Lj$/time/Instant;)V

    .line 767
    .line 768
    .line 769
    move v7, v8

    .line 770
    :goto_2
    invoke-static {v7}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 771
    .line 772
    .line 773
    move-result-object v5

    .line 774
    return-object v5

    .line 775
    :pswitch_8
    check-cast p1, Ljava/lang/String;

    .line 776
    .line 777
    sget v0, Lrxo;->a:I

    .line 778
    .line 779
    iget-object v0, p0, Lnvh;->a:Ljava/lang/Object;

    .line 780
    .line 781
    check-cast v0, Lzne;

    .line 782
    .line 783
    iget-object v2, v0, Lzne;->c:Ljava/lang/String;

    .line 784
    .line 785
    iget v0, v0, Lzne;->d:I

    .line 786
    .line 787
    invoke-static {v0}, Lznd;->b(I)Lznd;

    .line 788
    .line 789
    .line 790
    move-result-object v0

    .line 791
    if-nez v0, :cond_7

    .line 792
    .line 793
    sget-object v0, Lznd;->a:Lznd;

    .line 794
    .line 795
    :cond_7
    iget-object p0, p0, Lnvh;->b:Ljava/lang/Object;

    .line 796
    .line 797
    check-cast p0, Lscc;

    .line 798
    .line 799
    iget-object v3, p0, Lscc;->a:Lrxn;

    .line 800
    .line 801
    if-eqz v3, :cond_9

    .line 802
    .line 803
    sget-object v4, Lsda;->a:Lznc;

    .line 804
    .line 805
    iget-object v5, v4, Lznc;->b:Ljava/lang/String;

    .line 806
    .line 807
    invoke-virtual {v5, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 808
    .line 809
    .line 810
    move-result v5

    .line 811
    if-eqz v5, :cond_8

    .line 812
    .line 813
    sget-object v5, Lsda;->b:Lxaf;

    .line 814
    .line 815
    invoke-virtual {v5, v0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 816
    .line 817
    .line 818
    move-result v5

    .line 819
    if-nez v5, :cond_8

    .line 820
    .line 821
    sget-object v0, Lsda;->d:Lwrg;

    .line 822
    .line 823
    sget-object v1, Lsda;->c:Lwsg;

    .line 824
    .line 825
    invoke-virtual {v1, p1}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 826
    .line 827
    .line 828
    move-result-object p1

    .line 829
    new-instance v1, Lreg;

    .line 830
    .line 831
    check-cast v3, Lscz;

    .line 832
    .line 833
    iget-object v3, v3, Lscz;->a:Lwze;

    .line 834
    .line 835
    const/16 v4, 0x9

    .line 836
    .line 837
    invoke-direct {v1, v3, v4}, Lreg;-><init>(Ljava/lang/Object;I)V

    .line 838
    .line 839
    .line 840
    invoke-static {p1, v1}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 841
    .line 842
    .line 843
    move-result-object p1

    .line 844
    invoke-virtual {v0, p1}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 845
    .line 846
    .line 847
    move-result-object p1

    .line 848
    goto :goto_3

    .line 849
    :cond_8
    iget-object v3, v4, Lznc;->c:Ljava/lang/String;

    .line 850
    .line 851
    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 852
    .line 853
    .line 854
    move-result v3

    .line 855
    if-eqz v3, :cond_9

    .line 856
    .line 857
    sget-object v3, Lsda;->b:Lxaf;

    .line 858
    .line 859
    invoke-virtual {v3, v0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 860
    .line 861
    .line 862
    move-result v0

    .line 863
    if-nez v0, :cond_9

    .line 864
    .line 865
    sget-object v0, Lsda;->d:Lwrg;

    .line 866
    .line 867
    sget-object v3, Lsda;->c:Lwsg;

    .line 868
    .line 869
    invoke-virtual {v3, p1}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 870
    .line 871
    .line 872
    move-result-object p1

    .line 873
    new-instance v3, Lrzm;

    .line 874
    .line 875
    invoke-direct {v3, v1}, Lrzm;-><init>(I)V

    .line 876
    .line 877
    .line 878
    invoke-static {p1, v3}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 879
    .line 880
    .line 881
    move-result-object p1

    .line 882
    invoke-virtual {v0, p1}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 883
    .line 884
    .line 885
    move-result-object p1

    .line 886
    :cond_9
    :goto_3
    move-object v5, p1

    .line 887
    iget-object p0, p0, Lscc;->b:Lwze;

    .line 888
    .line 889
    invoke-virtual {p0, v2}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 890
    .line 891
    .line 892
    move-result-object p0

    .line 893
    sget-object p1, Laayc;->f:Laayc;

    .line 894
    .line 895
    if-ne p0, p1, :cond_20

    .line 896
    .line 897
    if-eqz v5, :cond_20

    .line 898
    .line 899
    const-string p0, "true"

    .line 900
    .line 901
    invoke-static {v5, p0}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 902
    .line 903
    .line 904
    move-result p0

    .line 905
    if-eqz p0, :cond_a

    .line 906
    .line 907
    const-string v5, "1"

    .line 908
    .line 909
    return-object v5

    .line 910
    :cond_a
    const-string p0, "false"

    .line 911
    .line 912
    invoke-static {v5, p0}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 913
    .line 914
    .line 915
    move-result p0

    .line 916
    if-eqz p0, :cond_20

    .line 917
    .line 918
    const-string v5, "0"

    .line 919
    .line 920
    return-object v5

    .line 921
    :pswitch_9
    check-cast p1, Lzni;

    .line 922
    .line 923
    iget-object v0, p0, Lnvh;->a:Ljava/lang/Object;

    .line 924
    .line 925
    iget-object p0, p0, Lnvh;->b:Ljava/lang/Object;

    .line 926
    .line 927
    check-cast v0, Lacjv;

    .line 928
    .line 929
    invoke-static {p1, p0, v0}, Lrxo;->b(Lzni;Lrxn;Lacjv;)Lrea;

    .line 930
    .line 931
    .line 932
    move-result-object v5

    .line 933
    return-object v5

    .line 934
    :pswitch_a
    check-cast p1, Lzni;

    .line 935
    .line 936
    iget-object v0, p0, Lnvh;->a:Ljava/lang/Object;

    .line 937
    .line 938
    iget-object p0, p0, Lnvh;->b:Ljava/lang/Object;

    .line 939
    .line 940
    check-cast v0, Lacjv;

    .line 941
    .line 942
    invoke-static {p1, p0, v0}, Lrxo;->b(Lzni;Lrxn;Lacjv;)Lrea;

    .line 943
    .line 944
    .line 945
    move-result-object v5

    .line 946
    return-object v5

    .line 947
    :pswitch_b
    check-cast p1, Lwyx;

    .line 948
    .line 949
    iget-object v0, p0, Lnvh;->a:Ljava/lang/Object;

    .line 950
    .line 951
    check-cast v0, Labza;

    .line 952
    .line 953
    invoke-static {v0, p1}, Lzwz;->u(Labza;Ljava/util/List;)Labza;

    .line 954
    .line 955
    .line 956
    move-result-object p1

    .line 957
    iget-object p0, p0, Lnvh;->b:Ljava/lang/Object;

    .line 958
    .line 959
    check-cast p0, Lqnc;

    .line 960
    .line 961
    iget-object p0, p0, Lqnc;->b:Lwqz;

    .line 962
    .line 963
    invoke-interface {p0, p1}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 964
    .line 965
    .line 966
    move-result-object v5

    .line 967
    return-object v5

    .line 968
    :pswitch_c
    check-cast p1, Lwyx;

    .line 969
    .line 970
    sget-object v0, Lpiq;->a:Lxhg;

    .line 971
    .line 972
    if-eqz p1, :cond_c

    .line 973
    .line 974
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 975
    .line 976
    .line 977
    move-result v0

    .line 978
    if-nez v0, :cond_c

    .line 979
    .line 980
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 981
    .line 982
    .line 983
    move-result v0

    .line 984
    move v1, v7

    .line 985
    :goto_4
    if-ge v1, v0, :cond_b

    .line 986
    .line 987
    iget-object v2, p0, Lnvh;->a:Ljava/lang/Object;

    .line 988
    .line 989
    invoke-interface {p1, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 990
    .line 991
    .line 992
    move-result-object v3

    .line 993
    move-object v5, v3

    .line 994
    check-cast v5, Lpho;

    .line 995
    .line 996
    invoke-interface {v5}, Lpho;->q()Ljava/lang/String;

    .line 997
    .line 998
    .line 999
    move-result-object v3

    .line 1000
    invoke-static {v2, v3}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 1001
    .line 1002
    .line 1003
    move-result v2

    .line 1004
    add-int/lit8 v1, v1, 0x1

    .line 1005
    .line 1006
    if-nez v2, :cond_20

    .line 1007
    .line 1008
    goto :goto_4

    .line 1009
    :cond_b
    invoke-virtual {p1, v7}, Lwyx;->get(I)Ljava/lang/Object;

    .line 1010
    .line 1011
    .line 1012
    move-result-object p0

    .line 1013
    move-object v5, p0

    .line 1014
    check-cast v5, Lpho;

    .line 1015
    .line 1016
    return-object v5

    .line 1017
    :cond_c
    iget-object p0, p0, Lnvh;->b:Ljava/lang/Object;

    .line 1018
    .line 1019
    sget-object p1, Lpiq;->a:Lxhg;

    .line 1020
    .line 1021
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 1022
    .line 1023
    .line 1024
    move-result-object p1

    .line 1025
    check-cast p1, Lxhd;

    .line 1026
    .line 1027
    const-string v0, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 1028
    .line 1029
    const-string v1, "getDefaultInputMethodEntry"

    .line 1030
    .line 1031
    const/16 v2, 0x644

    .line 1032
    .line 1033
    const-string v3, "InputMethodEntryManager.java"

    .line 1034
    .line 1035
    invoke-interface {p1, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1036
    .line 1037
    .line 1038
    move-result-object p1

    .line 1039
    check-cast p1, Lxhd;

    .line 1040
    .line 1041
    const-string v0, "No input method entry supports %s."

    .line 1042
    .line 1043
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1044
    .line 1045
    .line 1046
    return-object v5

    .line 1047
    :pswitch_d
    check-cast p1, Lj$/util/Optional;

    .line 1048
    .line 1049
    invoke-virtual {p1}, Lj$/util/Optional;->isEmpty()Z

    .line 1050
    .line 1051
    .line 1052
    move-result v0

    .line 1053
    iget-object v1, p0, Lnvh;->a:Ljava/lang/Object;

    .line 1054
    .line 1055
    iget-object p0, p0, Lnvh;->b:Ljava/lang/Object;

    .line 1056
    .line 1057
    if-eqz v0, :cond_d

    .line 1058
    .line 1059
    sget-object v0, Lotn;->a:Lxhg;

    .line 1060
    .line 1061
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1062
    .line 1063
    .line 1064
    move-result-object v0

    .line 1065
    check-cast v0, Lxhd;

    .line 1066
    .line 1067
    const-string v2, "com/google/android/libraries/inputmethod/genai/PromptTemplateManager"

    .line 1068
    .line 1069
    const-string v3, "reloadTemplates"

    .line 1070
    .line 1071
    const/16 v4, 0xca

    .line 1072
    .line 1073
    const-string v5, "PromptTemplateManager.java"

    .line 1074
    .line 1075
    invoke-interface {v0, v2, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1076
    .line 1077
    .line 1078
    move-result-object v0

    .line 1079
    check-cast v0, Lxhd;

    .line 1080
    .line 1081
    const-string v2, "Failed to download templates or template not found for version %s"

    .line 1082
    .line 1083
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1084
    .line 1085
    .line 1086
    check-cast p0, Lotn;

    .line 1087
    .line 1088
    invoke-virtual {p0}, Lotn;->d()V

    .line 1089
    .line 1090
    .line 1091
    const-string v0, ""

    .line 1092
    .line 1093
    iput-object v0, p0, Lotn;->d:Ljava/lang/String;

    .line 1094
    .line 1095
    goto/16 :goto_8

    .line 1096
    .line 1097
    :cond_d
    invoke-virtual {p1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 1098
    .line 1099
    .line 1100
    move-result-object v0

    .line 1101
    check-cast v0, Loto;

    .line 1102
    .line 1103
    iget-object v0, v0, Loto;->b:Laaxu;

    .line 1104
    .line 1105
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1106
    .line 1107
    .line 1108
    move-result-object v0

    .line 1109
    :goto_5
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 1110
    .line 1111
    .line 1112
    move-result v3

    .line 1113
    if-eqz v3, :cond_11

    .line 1114
    .line 1115
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1116
    .line 1117
    .line 1118
    move-result-object v3

    .line 1119
    check-cast v3, Lotj;

    .line 1120
    .line 1121
    iget v4, v3, Lotj;->b:I

    .line 1122
    .line 1123
    and-int/lit8 v6, v4, 0x1

    .line 1124
    .line 1125
    if-eqz v6, :cond_10

    .line 1126
    .line 1127
    and-int/lit8 v6, v4, 0x2

    .line 1128
    .line 1129
    if-eqz v6, :cond_10

    .line 1130
    .line 1131
    and-int/lit8 v4, v4, 0x4

    .line 1132
    .line 1133
    if-eqz v4, :cond_10

    .line 1134
    .line 1135
    move-object v4, p0

    .line 1136
    check-cast v4, Lotn;

    .line 1137
    .line 1138
    iget-object v4, v4, Lotn;->e:Ljava/util/Map;

    .line 1139
    .line 1140
    iget v6, v3, Lotj;->c:I

    .line 1141
    .line 1142
    if-eq v6, v2, :cond_e

    .line 1143
    .line 1144
    packed-switch v6, :pswitch_data_1

    .line 1145
    .line 1146
    .line 1147
    move-object v6, v5

    .line 1148
    goto :goto_6

    .line 1149
    :pswitch_e
    sget-object v6, Loti;->i:Loti;

    .line 1150
    .line 1151
    goto :goto_6

    .line 1152
    :pswitch_f
    sget-object v6, Loti;->h:Loti;

    .line 1153
    .line 1154
    goto :goto_6

    .line 1155
    :pswitch_10
    sget-object v6, Loti;->g:Loti;

    .line 1156
    .line 1157
    goto :goto_6

    .line 1158
    :pswitch_11
    sget-object v6, Loti;->f:Loti;

    .line 1159
    .line 1160
    goto :goto_6

    .line 1161
    :pswitch_12
    sget-object v6, Loti;->e:Loti;

    .line 1162
    .line 1163
    goto :goto_6

    .line 1164
    :pswitch_13
    sget-object v6, Loti;->d:Loti;

    .line 1165
    .line 1166
    goto :goto_6

    .line 1167
    :pswitch_14
    sget-object v6, Loti;->c:Loti;

    .line 1168
    .line 1169
    goto :goto_6

    .line 1170
    :pswitch_15
    sget-object v6, Loti;->b:Loti;

    .line 1171
    .line 1172
    goto :goto_6

    .line 1173
    :pswitch_16
    sget-object v6, Loti;->a:Loti;

    .line 1174
    .line 1175
    goto :goto_6

    .line 1176
    :cond_e
    sget-object v6, Loti;->j:Loti;

    .line 1177
    .line 1178
    :goto_6
    if-nez v6, :cond_f

    .line 1179
    .line 1180
    sget-object v6, Loti;->k:Loti;

    .line 1181
    .line 1182
    :cond_f
    new-instance v7, Lotm;

    .line 1183
    .line 1184
    iget-object v8, v3, Lotj;->d:Ljava/lang/String;

    .line 1185
    .line 1186
    iget-object v3, v3, Lotj;->e:Ljava/lang/String;

    .line 1187
    .line 1188
    invoke-direct {v7, v8, v3}, Lotm;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 1189
    .line 1190
    .line 1191
    invoke-interface {v4, v6, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1192
    .line 1193
    .line 1194
    :cond_10
    goto :goto_5

    .line 1195
    :cond_11
    check-cast p0, Lotn;

    .line 1196
    .line 1197
    check-cast v1, Ljava/lang/String;

    .line 1198
    .line 1199
    iput-object v1, p0, Lotn;->d:Ljava/lang/String;

    .line 1200
    .line 1201
    goto/16 :goto_8

    .line 1202
    .line 1203
    :pswitch_17
    move-object v5, p1

    .line 1204
    check-cast v5, Lwyx;

    .line 1205
    .line 1206
    sget-object p1, Losz;->a:Lxhg;

    .line 1207
    .line 1208
    invoke-virtual {v5}, Lwyx;->isEmpty()Z

    .line 1209
    .line 1210
    .line 1211
    move-result p1

    .line 1212
    if-eqz p1, :cond_12

    .line 1213
    .line 1214
    sget-object p0, Lovw;->b:Lovw;

    .line 1215
    .line 1216
    invoke-static {p0}, Losz;->i(Lovw;)Lwyx;

    .line 1217
    .line 1218
    .line 1219
    move-result-object v5

    .line 1220
    return-object v5

    .line 1221
    :cond_12
    invoke-virtual {v5, v7}, Lwyx;->get(I)Ljava/lang/Object;

    .line 1222
    .line 1223
    .line 1224
    move-result-object p1

    .line 1225
    check-cast p1, Lovv;

    .line 1226
    .line 1227
    iget-object p1, p1, Lovv;->h:Lovw;

    .line 1228
    .line 1229
    sget-object v0, Lovw;->a:Lovw;

    .line 1230
    .line 1231
    if-ne p1, v0, :cond_20

    .line 1232
    .line 1233
    new-instance p1, Lwys;

    .line 1234
    .line 1235
    invoke-direct {p1, v6}, Lwym;-><init>(I)V

    .line 1236
    .line 1237
    .line 1238
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1239
    .line 1240
    .line 1241
    move-result v0

    .line 1242
    move v3, v7

    .line 1243
    move v4, v8

    .line 1244
    :goto_7
    if-ge v3, v0, :cond_15

    .line 1245
    .line 1246
    invoke-interface {v5, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1247
    .line 1248
    .line 1249
    move-result-object v6

    .line 1250
    check-cast v6, Lovv;

    .line 1251
    .line 1252
    iget-object v6, v6, Lovv;->b:Ljava/lang/String;

    .line 1253
    .line 1254
    invoke-static {v6}, Loth;->c(Ljava/lang/String;)Lj$/util/Optional;

    .line 1255
    .line 1256
    .line 1257
    move-result-object v9

    .line 1258
    invoke-virtual {v9}, Lj$/util/Optional;->isPresent()Z

    .line 1259
    .line 1260
    .line 1261
    move-result v10

    .line 1262
    if-eqz v10, :cond_13

    .line 1263
    .line 1264
    invoke-virtual {v9}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 1265
    .line 1266
    .line 1267
    move-result-object v9

    .line 1268
    check-cast v9, Ljava/lang/Boolean;

    .line 1269
    .line 1270
    invoke-virtual {v9}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1271
    .line 1272
    .line 1273
    move-result v9

    .line 1274
    if-eqz v9, :cond_14

    .line 1275
    .line 1276
    :cond_13
    const-string v4, "<answer>"

    .line 1277
    .line 1278
    const-string v9, "</answer>"

    .line 1279
    .line 1280
    invoke-static {v6, v4, v9}, Loth;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lwyx;

    .line 1281
    .line 1282
    .line 1283
    move-result-object v4

    .line 1284
    invoke-static {v4}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 1285
    .line 1286
    .line 1287
    move-result-object v4

    .line 1288
    new-instance v6, Lnuz;

    .line 1289
    .line 1290
    invoke-direct {v6, v1}, Lnuz;-><init>(I)V

    .line 1291
    .line 1292
    .line 1293
    invoke-interface {v4, v6}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 1294
    .line 1295
    .line 1296
    move-result-object v4

    .line 1297
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1298
    .line 1299
    .line 1300
    new-instance v6, Louh;

    .line 1301
    .line 1302
    invoke-direct {v6, p1, v8}, Louh;-><init>(Ljava/lang/Object;I)V

    .line 1303
    .line 1304
    .line 1305
    invoke-interface {v4, v6}, Lj$/util/stream/Stream;->forEach(Ljava/util/function/Consumer;)V

    .line 1306
    .line 1307
    .line 1308
    move v4, v7

    .line 1309
    :cond_14
    add-int/lit8 v3, v3, 0x1

    .line 1310
    .line 1311
    goto :goto_7

    .line 1312
    :cond_15
    invoke-virtual {p1}, Lwys;->g()Lwyx;

    .line 1313
    .line 1314
    .line 1315
    move-result-object p1

    .line 1316
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 1317
    .line 1318
    .line 1319
    move-result-object p1

    .line 1320
    invoke-interface {p1}, Lj$/util/stream/Stream;->distinct()Lj$/util/stream/Stream;

    .line 1321
    .line 1322
    .line 1323
    move-result-object p1

    .line 1324
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 1325
    .line 1326
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 1327
    .line 1328
    .line 1329
    move-result-object p1

    .line 1330
    check-cast p1, Lwyx;

    .line 1331
    .line 1332
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 1333
    .line 1334
    .line 1335
    move-result v1

    .line 1336
    if-eqz v1, :cond_17

    .line 1337
    .line 1338
    if-eqz v4, :cond_16

    .line 1339
    .line 1340
    sget-object p0, Lovw;->s:Lovw;

    .line 1341
    .line 1342
    invoke-static {p0}, Losz;->i(Lovw;)Lwyx;

    .line 1343
    .line 1344
    .line 1345
    move-result-object v5

    .line 1346
    return-object v5

    .line 1347
    :cond_16
    sget-object p0, Lovw;->b:Lovw;

    .line 1348
    .line 1349
    invoke-static {p0}, Losz;->i(Lovw;)Lwyx;

    .line 1350
    .line 1351
    .line 1352
    move-result-object v5

    .line 1353
    return-object v5

    .line 1354
    :cond_17
    iget-object v1, p0, Lnvh;->a:Ljava/lang/Object;

    .line 1355
    .line 1356
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 1357
    .line 1358
    .line 1359
    move-result-object p1

    .line 1360
    new-instance v3, Lndx;

    .line 1361
    .line 1362
    invoke-direct {v3, v1, v2}, Lndx;-><init>(Ljava/lang/Object;I)V

    .line 1363
    .line 1364
    .line 1365
    invoke-interface {p1, v3}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 1366
    .line 1367
    .line 1368
    move-result-object p1

    .line 1369
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 1370
    .line 1371
    .line 1372
    move-result-object p1

    .line 1373
    check-cast p1, Lwyx;

    .line 1374
    .line 1375
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 1376
    .line 1377
    .line 1378
    move-result v1

    .line 1379
    if-eqz v1, :cond_18

    .line 1380
    .line 1381
    sget-object p0, Lovw;->c:Lovw;

    .line 1382
    .line 1383
    invoke-static {p0}, Losz;->i(Lovw;)Lwyx;

    .line 1384
    .line 1385
    .line 1386
    move-result-object v5

    .line 1387
    return-object v5

    .line 1388
    :cond_18
    iget-object p0, p0, Lnvh;->b:Ljava/lang/Object;

    .line 1389
    .line 1390
    new-instance v1, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 1391
    .line 1392
    invoke-direct {v1, v7}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 1393
    .line 1394
    .line 1395
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 1396
    .line 1397
    .line 1398
    move-result-object p1

    .line 1399
    new-instance v2, Ljam;

    .line 1400
    .line 1401
    const/4 v3, 0x5

    .line 1402
    invoke-direct {v2, p0, v1, v3}, Ljam;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 1403
    .line 1404
    .line 1405
    invoke-interface {p1, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 1406
    .line 1407
    .line 1408
    move-result-object p0

    .line 1409
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 1410
    .line 1411
    .line 1412
    move-result-object p0

    .line 1413
    move-object v5, p0

    .line 1414
    check-cast v5, Lwyx;

    .line 1415
    .line 1416
    return-object v5

    .line 1417
    :pswitch_18
    check-cast p1, Lorm;

    .line 1418
    .line 1419
    iget-object v0, p0, Lnvh;->a:Ljava/lang/Object;

    .line 1420
    .line 1421
    iget-object p0, p0, Lnvh;->b:Ljava/lang/Object;

    .line 1422
    .line 1423
    invoke-virtual {p1, p0, v0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 1424
    .line 1425
    .line 1426
    move-result-object v5

    .line 1427
    return-object v5

    .line 1428
    :pswitch_19
    check-cast p1, Lodd;

    .line 1429
    .line 1430
    iget-object v0, p0, Lnvh;->b:Ljava/lang/Object;

    .line 1431
    .line 1432
    check-cast v0, Locz;

    .line 1433
    .line 1434
    invoke-static {v0}, Locn;->c(Locz;)Ljava/lang/String;

    .line 1435
    .line 1436
    .line 1437
    move-result-object v0

    .line 1438
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1439
    .line 1440
    .line 1441
    iget-object v1, p1, Lodd;->b:Laayf;

    .line 1442
    .line 1443
    invoke-interface {v1, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1444
    .line 1445
    .line 1446
    move-result-object v1

    .line 1447
    check-cast v1, Lodc;

    .line 1448
    .line 1449
    if-eqz v1, :cond_19

    .line 1450
    .line 1451
    move-object v5, v1

    .line 1452
    :cond_19
    if-nez v5, :cond_1a

    .line 1453
    .line 1454
    :goto_8
    move-object v5, p1

    .line 1455
    return-object v5

    .line 1456
    :cond_1a
    iget-object p0, p0, Lnvh;->a:Ljava/lang/Object;

    .line 1457
    .line 1458
    sget-object v1, Lodd;->a:Lodd;

    .line 1459
    .line 1460
    invoke-virtual {v1, p1}, Laaxe;->o(Laaxe;)Laawz;

    .line 1461
    .line 1462
    .line 1463
    move-result-object p1

    .line 1464
    sget-object v1, Lodc;->a:Lodc;

    .line 1465
    .line 1466
    invoke-virtual {v1, v5}, Laaxe;->o(Laaxe;)Laawz;

    .line 1467
    .line 1468
    .line 1469
    move-result-object v1

    .line 1470
    invoke-virtual {v1}, Laawz;->O()V

    .line 1471
    .line 1472
    .line 1473
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 1474
    .line 1475
    check-cast v2, Lodc;

    .line 1476
    .line 1477
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1478
    .line 1479
    .line 1480
    check-cast p0, Laazg;

    .line 1481
    .line 1482
    iput-object p0, v2, Lodc;->e:Laazg;

    .line 1483
    .line 1484
    iget p0, v2, Lodc;->b:I

    .line 1485
    .line 1486
    or-int/2addr p0, v6

    .line 1487
    iput p0, v2, Lodc;->b:I

    .line 1488
    .line 1489
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 1490
    .line 1491
    .line 1492
    move-result-object p0

    .line 1493
    check-cast p0, Lodc;

    .line 1494
    .line 1495
    invoke-virtual {p1, v0, p0}, Laawz;->at(Ljava/lang/String;Lodc;)V

    .line 1496
    .line 1497
    .line 1498
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 1499
    .line 1500
    .line 1501
    move-result-object p0

    .line 1502
    move-object v5, p0

    .line 1503
    check-cast v5, Lodd;

    .line 1504
    .line 1505
    return-object v5

    .line 1506
    :pswitch_1a
    move-object v7, p1

    .line 1507
    check-cast v7, Landroid/view/View;

    .line 1508
    .line 1509
    new-instance v5, Lnxn;

    .line 1510
    .line 1511
    new-instance v8, Ljzj;

    .line 1512
    .line 1513
    iget-object p1, p0, Lnvh;->b:Ljava/lang/Object;

    .line 1514
    .line 1515
    const/16 v0, 0x13

    .line 1516
    .line 1517
    invoke-direct {v8, p1, v0}, Ljzj;-><init>(Ljava/lang/Object;I)V

    .line 1518
    .line 1519
    .line 1520
    new-instance v9, Ljmi;

    .line 1521
    .line 1522
    iget-object p0, p0, Lnvh;->a:Ljava/lang/Object;

    .line 1523
    .line 1524
    check-cast p1, Landroid/content/Context;

    .line 1525
    .line 1526
    invoke-direct {v9, p0, p1, v4}, Ljmi;-><init>(Ljava/lang/Object;Landroid/content/Context;I)V

    .line 1527
    .line 1528
    .line 1529
    check-cast p0, Lnwi;

    .line 1530
    .line 1531
    iget-object v10, p0, Lnwi;->r:Lnyp;

    .line 1532
    .line 1533
    iget-object v6, p0, Lnwi;->q:Ltjz;

    .line 1534
    .line 1535
    invoke-direct/range {v5 .. v10}, Lnxn;-><init>(Ltjz;Landroid/view/View;Lwqz;Ljava/util/function/BiConsumer;Lnyp;)V

    .line 1536
    .line 1537
    .line 1538
    return-object v5

    .line 1539
    :pswitch_1b
    check-cast p1, Lozf;

    .line 1540
    .line 1541
    iget-object v0, p0, Lnvh;->b:Ljava/lang/Object;

    .line 1542
    .line 1543
    check-cast v0, Lnvj;

    .line 1544
    .line 1545
    iget-object v1, v0, Lnvj;->h:Lnoi;

    .line 1546
    .line 1547
    iget-object v1, v1, Lnoi;->b:Ljava/lang/Object;

    .line 1548
    .line 1549
    if-eqz v1, :cond_1b

    .line 1550
    .line 1551
    sget-object v2, Lgyr;->L:Lgyr;

    .line 1552
    .line 1553
    invoke-interface {v1, v2}, Lqib;->c(Lqif;)V

    .line 1554
    .line 1555
    .line 1556
    :cond_1b
    iget-object p0, p0, Lnvh;->a:Ljava/lang/Object;

    .line 1557
    .line 1558
    invoke-static {}, Lnst;->A()Lymc;

    .line 1559
    .line 1560
    .line 1561
    move-result-object v1

    .line 1562
    invoke-virtual {v1, p1}, Lymc;->n(Lozf;)V

    .line 1563
    .line 1564
    .line 1565
    sget-object p1, Lnss;->b:Lnss;

    .line 1566
    .line 1567
    iput-object p1, v1, Lymc;->b:Ljava/lang/Object;

    .line 1568
    .line 1569
    sget-object p1, Lntn;->a:Lntn;

    .line 1570
    .line 1571
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 1572
    .line 1573
    .line 1574
    move-result-object p1

    .line 1575
    invoke-virtual {p1}, Laawz;->O()V

    .line 1576
    .line 1577
    .line 1578
    iget-object v2, p1, Laawz;->b:Laaxe;

    .line 1579
    .line 1580
    check-cast v2, Lntn;

    .line 1581
    .line 1582
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1583
    .line 1584
    .line 1585
    check-cast p0, Ljava/lang/String;

    .line 1586
    .line 1587
    iput-object p0, v2, Lntn;->b:Ljava/lang/String;

    .line 1588
    .line 1589
    sget-object p0, Lntm;->e:Lntm;

    .line 1590
    .line 1591
    invoke-virtual {p1}, Laawz;->O()V

    .line 1592
    .line 1593
    .line 1594
    iget-object v2, p1, Laawz;->b:Laaxe;

    .line 1595
    .line 1596
    check-cast v2, Lntn;

    .line 1597
    .line 1598
    invoke-virtual {p0}, Lntm;->a()I

    .line 1599
    .line 1600
    .line 1601
    move-result p0

    .line 1602
    iput p0, v2, Lntn;->c:I

    .line 1603
    .line 1604
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 1605
    .line 1606
    .line 1607
    move-result-object p0

    .line 1608
    check-cast p0, Lntn;

    .line 1609
    .line 1610
    invoke-static {p0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 1611
    .line 1612
    .line 1613
    move-result-object p0

    .line 1614
    iput-object p0, v1, Lymc;->a:Ljava/lang/Object;

    .line 1615
    .line 1616
    iget-boolean p0, v0, Lnvj;->c:Z

    .line 1617
    .line 1618
    if-eqz p0, :cond_1c

    .line 1619
    .line 1620
    sget-object p0, Lnsr;->b:Lnsr;

    .line 1621
    .line 1622
    goto :goto_9

    .line 1623
    :cond_1c
    sget-object p0, Lnsr;->a:Lnsr;

    .line 1624
    .line 1625
    :goto_9
    iput-object p0, v1, Lymc;->c:Ljava/lang/Object;

    .line 1626
    .line 1627
    invoke-virtual {v1}, Lymc;->m()Lnst;

    .line 1628
    .line 1629
    .line 1630
    move-result-object v5

    .line 1631
    goto :goto_b

    .line 1632
    :pswitch_1c
    iget-object v0, p0, Lnvh;->a:Ljava/lang/Object;

    .line 1633
    .line 1634
    check-cast v0, Lnvj;

    .line 1635
    .line 1636
    iget-object v1, v0, Lnvj;->h:Lnoi;

    .line 1637
    .line 1638
    check-cast p1, Lwyx;

    .line 1639
    .line 1640
    iget-object v1, v1, Lnoi;->b:Ljava/lang/Object;

    .line 1641
    .line 1642
    if-eqz v1, :cond_1d

    .line 1643
    .line 1644
    sget-object v2, Lgyr;->K:Lgyr;

    .line 1645
    .line 1646
    invoke-interface {v1, v2}, Lqib;->c(Lqif;)V

    .line 1647
    .line 1648
    .line 1649
    :cond_1d
    iget v0, v0, Lnvj;->b:I

    .line 1650
    .line 1651
    if-ltz v0, :cond_1e

    .line 1652
    .line 1653
    invoke-virtual {p1}, Lwyx;->size()I

    .line 1654
    .line 1655
    .line 1656
    move-result v1

    .line 1657
    invoke-static {v1, v0}, Ljava/lang/Math;->min(II)I

    .line 1658
    .line 1659
    .line 1660
    move-result v0

    .line 1661
    invoke-virtual {p1, v7, v0}, Lwyx;->c(II)Lwyx;

    .line 1662
    .line 1663
    .line 1664
    move-result-object p1

    .line 1665
    :cond_1e
    iget-object p0, p0, Lnvh;->b:Ljava/lang/Object;

    .line 1666
    .line 1667
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 1668
    .line 1669
    .line 1670
    move-result-object p1

    .line 1671
    invoke-static {}, Lnrp;->f()Lj$/util/stream/Collector;

    .line 1672
    .line 1673
    .line 1674
    move-result-object v0

    .line 1675
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 1676
    .line 1677
    .line 1678
    move-result-object p1

    .line 1679
    check-cast p1, Lwyx;

    .line 1680
    .line 1681
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 1682
    .line 1683
    .line 1684
    move-result-object p1

    .line 1685
    new-instance v0, Lmon;

    .line 1686
    .line 1687
    const/16 v1, 0xe

    .line 1688
    .line 1689
    invoke-direct {v0, p0, v1}, Lmon;-><init>(Ljava/lang/Object;I)V

    .line 1690
    .line 1691
    .line 1692
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 1693
    .line 1694
    .line 1695
    move-result-object p0

    .line 1696
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 1697
    .line 1698
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 1699
    .line 1700
    .line 1701
    move-result-object p0

    .line 1702
    move-object v5, p0

    .line 1703
    check-cast v5, Lwyx;

    .line 1704
    .line 1705
    goto :goto_b

    .line 1706
    :cond_1f
    :goto_a
    iget-object p0, p0, Lnvh;->a:Ljava/lang/Object;

    .line 1707
    .line 1708
    invoke-virtual {v0, p0}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 1709
    .line 1710
    .line 1711
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 1712
    .line 1713
    .line 1714
    move-result-object p0

    .line 1715
    invoke-static {p0}, Lswn;->a(Lwyx;)Lwyx;

    .line 1716
    .line 1717
    .line 1718
    move-result-object v5

    .line 1719
    :cond_20
    :goto_b
    return-object v5

    .line 1720
    nop

    .line 1721
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_1c
        :pswitch_1b
        :pswitch_1a
        :pswitch_19
        :pswitch_18
        :pswitch_17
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

    .line 1722
    .line 1723
    .line 1724
    .line 1725
    .line 1726
    .line 1727
    .line 1728
    .line 1729
    .line 1730
    .line 1731
    .line 1732
    .line 1733
    .line 1734
    .line 1735
    .line 1736
    .line 1737
    .line 1738
    .line 1739
    .line 1740
    .line 1741
    .line 1742
    .line 1743
    .line 1744
    .line 1745
    .line 1746
    .line 1747
    .line 1748
    .line 1749
    .line 1750
    .line 1751
    .line 1752
    .line 1753
    .line 1754
    .line 1755
    .line 1756
    .line 1757
    .line 1758
    .line 1759
    .line 1760
    .line 1761
    .line 1762
    .line 1763
    .line 1764
    .line 1765
    :pswitch_data_1
    .packed-switch 0x0
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
    .end packed-switch
.end method
