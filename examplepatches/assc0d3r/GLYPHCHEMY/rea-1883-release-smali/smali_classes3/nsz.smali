.class public final synthetic Lnsz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lnsz;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lnsz;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lnsz;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lnsz;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnsz;->b:Ljava/lang/Object;

    iput-object p2, p0, Lnsz;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 33

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lnsz;->$cid:I

    .line 4
    .line 5
    const/16 v2, 0x14

    .line 6
    .line 7
    const/4 v3, 0x2

    .line 8
    const/4 v4, 0x0

    .line 9
    const/4 v5, 0x3

    .line 10
    const/4 v6, 0x0

    .line 11
    const/4 v7, 0x1

    .line 12
    packed-switch v1, :pswitch_data_0

    .line 13
    .line 14
    .line 15
    iget-object v1, v0, Lnsz;->a:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast v1, Luzz;

    .line 18
    .line 19
    iget-object v2, v1, Luzz;->d:Labso;

    .line 20
    .line 21
    invoke-interface {v2}, Labso;->get()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    check-cast v2, Luzx;

    .line 26
    .line 27
    iget-object v0, v0, Lnsz;->b:Ljava/lang/Object;

    .line 28
    .line 29
    invoke-virtual {v2, v0}, Luzx;->c(Ljava/lang/Iterable;)Ladrf;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-virtual {v1, v0}, Luzz;->b(Ladrf;)Lycb;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    return-object v0

    .line 38
    :pswitch_0
    sget-object v1, Lujt;->a:Lxin;

    .line 39
    .line 40
    iget-object v1, v0, Lnsz;->a:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast v1, Luin;

    .line 43
    .line 44
    invoke-virtual {v1}, Luin;->i()V

    .line 45
    .line 46
    .line 47
    iget-object v0, v0, Lnsz;->b:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast v0, Ljava/lang/String;

    .line 50
    .line 51
    invoke-virtual {v1, v0, v6}, Luin;->d(Ljava/lang/String;Z)Lycb;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    return-object v0

    .line 56
    :pswitch_1
    const-string v1, "Future was expected to be done: %s"

    .line 57
    .line 58
    iget-object v2, v0, Lnsz;->a:Ljava/lang/Object;

    .line 59
    .line 60
    invoke-interface {v2}, Ljava/util/concurrent/Future;->isDone()Z

    .line 61
    .line 62
    .line 63
    move-result v3

    .line 64
    invoke-static {v3, v1, v2}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 65
    .line 66
    .line 67
    invoke-static {v2}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v1

    .line 71
    check-cast v1, Ltxq;

    .line 72
    .line 73
    const-string v2, "Future was expected to be done: %s"

    .line 74
    .line 75
    iget-object v0, v0, Lnsz;->b:Ljava/lang/Object;

    .line 76
    .line 77
    invoke-interface {v0}, Ljava/util/concurrent/Future;->isDone()Z

    .line 78
    .line 79
    .line 80
    move-result v3

    .line 81
    invoke-static {v3, v2, v0}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    invoke-static {v0}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    check-cast v0, Ltxq;

    .line 89
    .line 90
    new-instance v2, Lucf;

    .line 91
    .line 92
    invoke-direct {v2, v1, v0}, Lucf;-><init>(Ltxq;Ltxq;)V

    .line 93
    .line 94
    .line 95
    new-instance v0, Lybx;

    .line 96
    .line 97
    invoke-direct {v0, v2}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    return-object v0

    .line 101
    :pswitch_2
    iget-object v1, v0, Lnsz;->a:Ljava/lang/Object;

    .line 102
    .line 103
    iget-object v0, v0, Lnsz;->b:Ljava/lang/Object;

    .line 104
    .line 105
    check-cast v0, Lubv;

    .line 106
    .line 107
    check-cast v1, Ltxx;

    .line 108
    .line 109
    invoke-virtual {v0, v1, v6}, Lubv;->q(Ltxx;Z)Lycb;

    .line 110
    .line 111
    .line 112
    move-result-object v2

    .line 113
    invoke-virtual {v0, v1, v7}, Lubv;->q(Ltxx;Z)Lycb;

    .line 114
    .line 115
    .line 116
    move-result-object v1

    .line 117
    new-array v3, v3, [Lycb;

    .line 118
    .line 119
    aput-object v2, v3, v6

    .line 120
    .line 121
    aput-object v1, v3, v7

    .line 122
    .line 123
    new-instance v4, Lucg;

    .line 124
    .line 125
    new-instance v5, Laccp;

    .line 126
    .line 127
    invoke-static {v3}, Lwyx;->p([Ljava/lang/Object;)Lwyx;

    .line 128
    .line 129
    .line 130
    move-result-object v3

    .line 131
    invoke-direct {v5, v7, v3}, Laccp;-><init>(ZLwyx;)V

    .line 132
    .line 133
    .line 134
    invoke-direct {v4, v5}, Lucg;-><init>(Ljava/lang/Object;)V

    .line 135
    .line 136
    .line 137
    new-instance v3, Lnsz;

    .line 138
    .line 139
    const/16 v5, 0x12

    .line 140
    .line 141
    invoke-direct {v3, v2, v1, v5}, Lnsz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 142
    .line 143
    .line 144
    iget-object v0, v0, Lubv;->e:Ljava/lang/Object;

    .line 145
    .line 146
    invoke-virtual {v4, v3, v0}, Lucg;->y(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 147
    .line 148
    .line 149
    move-result-object v0

    .line 150
    return-object v0

    .line 151
    :pswitch_3
    sget-object v1, Ltxx;->a:Ltxx;

    .line 152
    .line 153
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 154
    .line 155
    .line 156
    move-result-object v1

    .line 157
    invoke-virtual {v1}, Laawz;->O()V

    .line 158
    .line 159
    .line 160
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 161
    .line 162
    check-cast v2, Ltxx;

    .line 163
    .line 164
    iget-object v4, v0, Lnsz;->a:Ljava/lang/Object;

    .line 165
    .line 166
    move-object v5, v4

    .line 167
    check-cast v5, Ltxi;

    .line 168
    .line 169
    iget-object v5, v5, Ltxi;->a:Ljava/lang/String;

    .line 170
    .line 171
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    iget v6, v2, Ltxx;->b:I

    .line 175
    .line 176
    or-int/2addr v6, v7

    .line 177
    iput v6, v2, Ltxx;->b:I

    .line 178
    .line 179
    iput-object v5, v2, Ltxx;->c:Ljava/lang/String;

    .line 180
    .line 181
    iget-object v0, v0, Lnsz;->b:Ljava/lang/Object;

    .line 182
    .line 183
    move-object v2, v0

    .line 184
    check-cast v2, Ltyt;

    .line 185
    .line 186
    iget-object v5, v2, Ltyt;->a:Landroid/content/Context;

    .line 187
    .line 188
    invoke-virtual {v5}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 189
    .line 190
    .line 191
    move-result-object v5

    .line 192
    invoke-virtual {v1}, Laawz;->O()V

    .line 193
    .line 194
    .line 195
    iget-object v6, v1, Laawz;->b:Laaxe;

    .line 196
    .line 197
    check-cast v6, Ltxx;

    .line 198
    .line 199
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 200
    .line 201
    .line 202
    iget v8, v6, Ltxx;->b:I

    .line 203
    .line 204
    or-int/2addr v8, v3

    .line 205
    iput v8, v6, Ltxx;->b:I

    .line 206
    .line 207
    iput-object v5, v6, Ltxx;->d:Ljava/lang/String;

    .line 208
    .line 209
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 210
    .line 211
    .line 212
    move-result-object v1

    .line 213
    check-cast v1, Ltxx;

    .line 214
    .line 215
    iget-object v3, v2, Ltyt;->c:Lubk;

    .line 216
    .line 217
    invoke-virtual {v3, v1, v7}, Lubk;->d(Ltxx;Z)Lycb;

    .line 218
    .line 219
    .line 220
    move-result-object v3

    .line 221
    new-instance v5, Lqbl;

    .line 222
    .line 223
    const/4 v6, 0x5

    .line 224
    invoke-direct {v5, v0, v4, v1, v6}, Lqbl;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ltxx;I)V

    .line 225
    .line 226
    .line 227
    sget v0, Lwnx;->a:I

    .line 228
    .line 229
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 230
    .line 231
    .line 232
    move-result-object v0

    .line 233
    new-instance v1, Lyaj;

    .line 234
    .line 235
    invoke-direct {v1, v0, v5, v7}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 236
    .line 237
    .line 238
    new-instance v0, Lxzz;

    .line 239
    .line 240
    invoke-direct {v0, v3, v1}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 241
    .line 242
    .line 243
    iget-object v1, v2, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 244
    .line 245
    invoke-static {v1, v0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 246
    .line 247
    .line 248
    move-result-object v1

    .line 249
    invoke-interface {v3, v0, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 250
    .line 251
    .line 252
    return-object v0

    .line 253
    :pswitch_4
    sget v1, Lucy;->a:I

    .line 254
    .line 255
    iget-object v1, v0, Lnsz;->b:Ljava/lang/Object;

    .line 256
    .line 257
    move-object v3, v1

    .line 258
    check-cast v3, Ltyt;

    .line 259
    .line 260
    iget-object v5, v3, Ltyt;->c:Lubk;

    .line 261
    .line 262
    invoke-virtual {v5}, Lubk;->e()Lycb;

    .line 263
    .line 264
    .line 265
    move-result-object v6

    .line 266
    new-instance v8, Luaq;

    .line 267
    .line 268
    invoke-direct {v8, v5, v2}, Luaq;-><init>(Ljava/lang/Object;I)V

    .line 269
    .line 270
    .line 271
    sget v2, Lwnx;->a:I

    .line 272
    .line 273
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 274
    .line 275
    .line 276
    move-result-object v2

    .line 277
    new-instance v9, Lyaj;

    .line 278
    .line 279
    invoke-direct {v9, v2, v8, v7}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 280
    .line 281
    .line 282
    sget v2, Lyab;->c:I

    .line 283
    .line 284
    iget-object v2, v5, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 285
    .line 286
    new-instance v5, Lxzz;

    .line 287
    .line 288
    invoke-direct {v5, v6, v9}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 289
    .line 290
    .line 291
    invoke-static {v2, v5}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 292
    .line 293
    .line 294
    move-result-object v2

    .line 295
    invoke-interface {v6, v5, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 296
    .line 297
    .line 298
    new-instance v2, Lqfv;

    .line 299
    .line 300
    iget-object v0, v0, Lnsz;->a:Ljava/lang/Object;

    .line 301
    .line 302
    const/4 v6, 0x7

    .line 303
    invoke-direct {v2, v0, v6}, Lqfv;-><init>(Ljava/lang/Object;I)V

    .line 304
    .line 305
    .line 306
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 307
    .line 308
    .line 309
    move-result-object v6

    .line 310
    new-instance v8, Lwnv;

    .line 311
    .line 312
    invoke-direct {v8, v6, v2}, Lwnv;-><init>(Lwnp;Lwqz;)V

    .line 313
    .line 314
    .line 315
    new-instance v2, Lyaa;

    .line 316
    .line 317
    invoke-direct {v2, v5, v8}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 318
    .line 319
    .line 320
    iget-object v3, v3, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 321
    .line 322
    invoke-static {v3, v2}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 323
    .line 324
    .line 325
    move-result-object v6

    .line 326
    invoke-interface {v5, v2, v6}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 327
    .line 328
    .line 329
    new-instance v5, Ltcc;

    .line 330
    .line 331
    const/4 v6, 0x6

    .line 332
    invoke-direct {v5, v1, v0, v6, v4}, Ltcc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 333
    .line 334
    .line 335
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 336
    .line 337
    .line 338
    move-result-object v0

    .line 339
    new-instance v1, Lyaj;

    .line 340
    .line 341
    invoke-direct {v1, v0, v5, v7}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 342
    .line 343
    .line 344
    new-instance v0, Lxzz;

    .line 345
    .line 346
    invoke-direct {v0, v2, v1}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 347
    .line 348
    .line 349
    invoke-static {v3, v0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 350
    .line 351
    .line 352
    move-result-object v1

    .line 353
    invoke-interface {v2, v0, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 354
    .line 355
    .line 356
    return-object v0

    .line 357
    :pswitch_5
    iget-object v1, v0, Lnsz;->a:Ljava/lang/Object;

    .line 358
    .line 359
    check-cast v1, Ltje;

    .line 360
    .line 361
    iget-object v1, v1, Ltje;->b:Lyah;

    .line 362
    .line 363
    iget-object v0, v0, Lnsz;->b:Ljava/lang/Object;

    .line 364
    .line 365
    invoke-interface {v1, v0}, Lyah;->a(Ljava/lang/Object;)Lycb;

    .line 366
    .line 367
    .line 368
    move-result-object v0

    .line 369
    return-object v0

    .line 370
    :pswitch_6
    iget-object v1, v0, Lnsz;->a:Ljava/lang/Object;

    .line 371
    .line 372
    iget-object v0, v0, Lnsz;->b:Ljava/lang/Object;

    .line 373
    .line 374
    move-object v2, v0

    .line 375
    check-cast v2, Ltip;

    .line 376
    .line 377
    invoke-virtual {v2, v1}, Ltip;->i(Ljava/lang/Object;)V

    .line 378
    .line 379
    .line 380
    iget-object v3, v2, Ltip;->f:Labso;

    .line 381
    .line 382
    check-cast v1, Ltic;

    .line 383
    .line 384
    iget-object v1, v1, Ltic;->a:Ljava/util/Locale;

    .line 385
    .line 386
    invoke-virtual {v1}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 387
    .line 388
    .line 389
    move-result-object v1

    .line 390
    invoke-interface {v3}, Labso;->get()Ljava/lang/Object;

    .line 391
    .line 392
    .line 393
    move-result-object v3

    .line 394
    check-cast v3, Lvkg;

    .line 395
    .line 396
    invoke-virtual {v2}, Ltip;->b()Lvko;

    .line 397
    .line 398
    .line 399
    move-result-object v4

    .line 400
    invoke-virtual {v3, v4}, Lvkg;->b(Lvko;)Lycb;

    .line 401
    .line 402
    .line 403
    move-result-object v3

    .line 404
    invoke-static {v3}, Lwoa;->c(Lycb;)Lwoa;

    .line 405
    .line 406
    .line 407
    move-result-object v3

    .line 408
    new-instance v4, Ltci;

    .line 409
    .line 410
    invoke-direct {v4, v0, v1, v5}, Ltci;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 411
    .line 412
    .line 413
    iget-object v0, v2, Ltip;->g:Lycf;

    .line 414
    .line 415
    invoke-virtual {v3, v4, v0}, Lwoa;->d(Lwqz;Ljava/util/concurrent/Executor;)Lwoa;

    .line 416
    .line 417
    .line 418
    move-result-object v0

    .line 419
    invoke-virtual {v2, v0}, Ltip;->g(Lycb;)Lycb;

    .line 420
    .line 421
    .line 422
    move-result-object v0

    .line 423
    return-object v0

    .line 424
    :pswitch_7
    sget-object v1, Lsnk;->ah:Lomh;

    .line 425
    .line 426
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 427
    .line 428
    .line 429
    move-result-object v1

    .line 430
    check-cast v1, Ljava/lang/Boolean;

    .line 431
    .line 432
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 433
    .line 434
    .line 435
    move-result v1

    .line 436
    iget-object v3, v0, Lnsz;->a:Ljava/lang/Object;

    .line 437
    .line 438
    iget-object v0, v0, Lnsz;->b:Ljava/lang/Object;

    .line 439
    .line 440
    if-nez v1, :cond_4

    .line 441
    .line 442
    check-cast v0, Ltip;

    .line 443
    .line 444
    iget-object v1, v0, Ltip;->j:Ljava/util/Map;

    .line 445
    .line 446
    invoke-interface {v1, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 447
    .line 448
    .line 449
    move-result-object v1

    .line 450
    check-cast v1, Lwmp;

    .line 451
    .line 452
    const-string v2, "SbgChecker.java"

    .line 453
    .line 454
    if-nez v1, :cond_0

    .line 455
    .line 456
    sget-object v1, Ltip;->a:Lxhg;

    .line 457
    .line 458
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 459
    .line 460
    .line 461
    move-result-object v1

    .line 462
    check-cast v1, Lxhd;

    .line 463
    .line 464
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgChecker"

    .line 465
    .line 466
    const-string v5, "checkAvailabilityWithLegacyCache"

    .line 467
    .line 468
    const/16 v6, 0xc4

    .line 469
    .line 470
    invoke-interface {v1, v4, v5, v6, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 471
    .line 472
    .line 473
    move-result-object v1

    .line 474
    check-cast v1, Lxhd;

    .line 475
    .line 476
    const-string v2, "SbG availability for \'%s\' not in cache yet. [SD]"

    .line 477
    .line 478
    invoke-interface {v1, v2, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 479
    .line 480
    .line 481
    check-cast v3, Ltic;

    .line 482
    .line 483
    invoke-virtual {v0, v3}, Ltip;->f(Ltic;)Lycb;

    .line 484
    .line 485
    .line 486
    move-result-object v0

    .line 487
    return-object v0

    .line 488
    :cond_0
    invoke-virtual {v1}, Lwmp;->c()Z

    .line 489
    .line 490
    .line 491
    move-result v4

    .line 492
    if-nez v4, :cond_1

    .line 493
    .line 494
    sget-object v4, Ltip;->a:Lxhg;

    .line 495
    .line 496
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 497
    .line 498
    .line 499
    move-result-object v4

    .line 500
    check-cast v4, Lxhd;

    .line 501
    .line 502
    const-string v5, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgChecker"

    .line 503
    .line 504
    const-string v6, "checkAvailabilityWithLegacyCache"

    .line 505
    .line 506
    const/16 v7, 0xc9

    .line 507
    .line 508
    invoke-interface {v4, v5, v6, v7, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 509
    .line 510
    .line 511
    move-result-object v2

    .line 512
    check-cast v2, Lxhd;

    .line 513
    .line 514
    const-string v4, "SbG availability check for \'%s\' is already running. Only rerun if that run fails. [SD]"

    .line 515
    .line 516
    invoke-interface {v2, v4, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 517
    .line 518
    .line 519
    invoke-virtual {v1}, Lwmp;->a()Lycb;

    .line 520
    .line 521
    .line 522
    move-result-object v1

    .line 523
    invoke-virtual {v0, v1}, Ltip;->g(Lycb;)Lycb;

    .line 524
    .line 525
    .line 526
    move-result-object v0

    .line 527
    return-object v0

    .line 528
    :cond_1
    :try_start_0
    invoke-virtual {v1}, Lwmp;->a()Lycb;

    .line 529
    .line 530
    .line 531
    move-result-object v1

    .line 532
    invoke-interface {v1}, Ljava/util/concurrent/Future;->isDone()Z

    .line 533
    .line 534
    .line 535
    move-result v4

    .line 536
    const-string v5, "Future was expected to be done: %s"

    .line 537
    .line 538
    invoke-static {v4, v5, v1}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 539
    .line 540
    .line 541
    invoke-static {v1}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 542
    .line 543
    .line 544
    move-result-object v1

    .line 545
    check-cast v1, Lkzh;
    :try_end_0
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_0

    .line 546
    .line 547
    sget-object v4, Lkzh;->b:Lkzh;

    .line 548
    .line 549
    invoke-virtual {v1, v4}, Lkzh;->equals(Ljava/lang/Object;)Z

    .line 550
    .line 551
    .line 552
    move-result v4

    .line 553
    if-eqz v4, :cond_3

    .line 554
    .line 555
    if-nez v1, :cond_2

    .line 556
    .line 557
    sget-object v0, Lybx;->a:Lycb;

    .line 558
    .line 559
    return-object v0

    .line 560
    :cond_2
    new-instance v0, Lybx;

    .line 561
    .line 562
    invoke-direct {v0, v1}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 563
    .line 564
    .line 565
    return-object v0

    .line 566
    :cond_3
    sget-object v4, Ltip;->a:Lxhg;

    .line 567
    .line 568
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 569
    .line 570
    .line 571
    move-result-object v4

    .line 572
    check-cast v4, Lxhd;

    .line 573
    .line 574
    const-string v5, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgChecker"

    .line 575
    .line 576
    const-string v6, "checkAvailabilityWithLegacyCache"

    .line 577
    .line 578
    const/16 v7, 0xe1

    .line 579
    .line 580
    invoke-interface {v4, v5, v6, v7, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 581
    .line 582
    .line 583
    move-result-object v2

    .line 584
    check-cast v2, Lxhd;

    .line 585
    .line 586
    new-instance v4, Luuk;

    .line 587
    .line 588
    invoke-direct {v4, v1}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 589
    .line 590
    .line 591
    const-string v1, "Previous SbG availability check for \'%s\' resulted in %s. Trying again. [SD]"

    .line 592
    .line 593
    invoke-interface {v2, v1, v3, v4}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 594
    .line 595
    .line 596
    check-cast v3, Ltic;

    .line 597
    .line 598
    invoke-virtual {v0, v3}, Ltip;->f(Ltic;)Lycb;

    .line 599
    .line 600
    .line 601
    move-result-object v0

    .line 602
    return-object v0

    .line 603
    :catch_0
    sget-object v1, Ltip;->a:Lxhg;

    .line 604
    .line 605
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 606
    .line 607
    .line 608
    move-result-object v1

    .line 609
    check-cast v1, Lxhd;

    .line 610
    .line 611
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgChecker"

    .line 612
    .line 613
    const-string v5, "checkAvailabilityWithLegacyCache"

    .line 614
    .line 615
    const/16 v6, 0xd4

    .line 616
    .line 617
    invoke-interface {v1, v4, v5, v6, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 618
    .line 619
    .line 620
    move-result-object v1

    .line 621
    check-cast v1, Lxhd;

    .line 622
    .line 623
    const-string v2, "Previous SbG availability check for \'%s\' failed or was cancelled. Trying again. [SD]"

    .line 624
    .line 625
    invoke-interface {v1, v2, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 626
    .line 627
    .line 628
    check-cast v3, Ltic;

    .line 629
    .line 630
    invoke-virtual {v0, v3}, Ltip;->f(Ltic;)Lycb;

    .line 631
    .line 632
    .line 633
    move-result-object v0

    .line 634
    return-object v0

    .line 635
    :cond_4
    move-object v1, v3

    .line 636
    check-cast v1, Ltic;

    .line 637
    .line 638
    iget-object v4, v1, Ltic;->a:Ljava/util/Locale;

    .line 639
    .line 640
    iget-object v1, v1, Ltic;->b:Ljava/util/List;

    .line 641
    .line 642
    invoke-virtual {v4}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 643
    .line 644
    .line 645
    move-result-object v5

    .line 646
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 647
    .line 648
    .line 649
    move-result v8

    .line 650
    if-eqz v8, :cond_5

    .line 651
    .line 652
    new-array v1, v7, [Ljava/lang/Object;

    .line 653
    .line 654
    aput-object v4, v1, v6

    .line 655
    .line 656
    invoke-static {v1, v7}, Lxku;->y([Ljava/lang/Object;I)V

    .line 657
    .line 658
    .line 659
    invoke-static {v1, v7}, Lwyx;->i([Ljava/lang/Object;I)Lwyx;

    .line 660
    .line 661
    .line 662
    move-result-object v1

    .line 663
    :cond_5
    new-instance v4, Lhsr;

    .line 664
    .line 665
    invoke-direct {v4, v0, v5, v2}, Lhsr;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 666
    .line 667
    .line 668
    move-object v2, v0

    .line 669
    check-cast v2, Ltip;

    .line 670
    .line 671
    invoke-virtual {v2, v3, v4}, Ltip;->c(Ljava/lang/Object;Ljava/util/function/Predicate;)Lwmp;

    .line 672
    .line 673
    .line 674
    move-result-object v3

    .line 675
    invoke-virtual {v3}, Lwmp;->a()Lycb;

    .line 676
    .line 677
    .line 678
    move-result-object v3

    .line 679
    invoke-static {v3}, Lwoa;->c(Lycb;)Lwoa;

    .line 680
    .line 681
    .line 682
    move-result-object v3

    .line 683
    new-instance v4, Lnis;

    .line 684
    .line 685
    const/4 v6, 0x4

    .line 686
    invoke-direct {v4, v0, v5, v1, v6}, Lnis;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 687
    .line 688
    .line 689
    iget-object v0, v2, Ltip;->h:Ljava/util/concurrent/Executor;

    .line 690
    .line 691
    invoke-virtual {v3, v4, v0}, Lwoa;->d(Lwqz;Ljava/util/concurrent/Executor;)Lwoa;

    .line 692
    .line 693
    .line 694
    move-result-object v0

    .line 695
    invoke-virtual {v2, v0}, Ltip;->g(Lycb;)Lycb;

    .line 696
    .line 697
    .line 698
    move-result-object v0

    .line 699
    return-object v0

    .line 700
    :pswitch_8
    sget-object v1, Ltil;->a:Lxhg;

    .line 701
    .line 702
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 703
    .line 704
    .line 705
    move-result-object v2

    .line 706
    check-cast v2, Lxhd;

    .line 707
    .line 708
    const-string v5, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 709
    .line 710
    const-string v7, "stopAsrSession"

    .line 711
    .line 712
    const-string v8, "SbgAsrRunner.java"

    .line 713
    .line 714
    const/16 v9, 0x260

    .line 715
    .line 716
    invoke-interface {v2, v5, v7, v9, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 717
    .line 718
    .line 719
    move-result-object v2

    .line 720
    check-cast v2, Lxhd;

    .line 721
    .line 722
    const-string v5, "Executing #stopAsrSession(), id = %s [SD]"

    .line 723
    .line 724
    iget-object v7, v0, Lnsz;->b:Ljava/lang/Object;

    .line 725
    .line 726
    invoke-interface {v2, v5, v7}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 727
    .line 728
    .line 729
    iget-object v0, v0, Lnsz;->a:Ljava/lang/Object;

    .line 730
    .line 731
    move-object v2, v0

    .line 732
    check-cast v2, Ltil;

    .line 733
    .line 734
    iget-object v0, v2, Ltil;->B:Ljava/util/concurrent/atomic/AtomicReference;

    .line 735
    .line 736
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 737
    .line 738
    .line 739
    move-result-object v5

    .line 740
    move-object v9, v7

    .line 741
    check-cast v9, Ljava/lang/String;

    .line 742
    .line 743
    invoke-virtual {v9, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 744
    .line 745
    .line 746
    move-result v5

    .line 747
    if-nez v5, :cond_6

    .line 748
    .line 749
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 750
    .line 751
    .line 752
    move-result-object v1

    .line 753
    check-cast v1, Lxhd;

    .line 754
    .line 755
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 756
    .line 757
    const-string v3, "stopAsrSession"

    .line 758
    .line 759
    const/16 v4, 0x262

    .line 760
    .line 761
    invoke-interface {v1, v2, v3, v4, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 762
    .line 763
    .line 764
    move-result-object v1

    .line 765
    check-cast v1, Lxhd;

    .line 766
    .line 767
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 768
    .line 769
    .line 770
    move-result-object v0

    .line 771
    const-string v2, "Ignoring stop() request from different session id = %s, current session id = %s [SD]"

    .line 772
    .line 773
    invoke-interface {v1, v2, v7, v0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 774
    .line 775
    .line 776
    sget-object v0, Lybx;->a:Lycb;

    .line 777
    .line 778
    return-object v0

    .line 779
    :cond_6
    iget-object v0, v2, Ltil;->M:Lwcx;

    .line 780
    .line 781
    invoke-virtual {v0, v9}, Lwcx;->d(Ljava/lang/String;)V

    .line 782
    .line 783
    .line 784
    iget-object v0, v2, Ltil;->C:Ljava/util/concurrent/atomic/AtomicReference;

    .line 785
    .line 786
    invoke-virtual {v0, v7}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 787
    .line 788
    .line 789
    iget-object v0, v2, Ltil;->y:Ltii;

    .line 790
    .line 791
    invoke-static {v0}, Ltil;->e(Ltii;)V

    .line 792
    .line 793
    .line 794
    invoke-static {}, Ltii;->a()Ltii;

    .line 795
    .line 796
    .line 797
    move-result-object v0

    .line 798
    iput-object v0, v2, Ltil;->y:Ltii;

    .line 799
    .line 800
    iget-object v0, v2, Ltil;->G:Ljava/util/concurrent/atomic/AtomicReference;

    .line 801
    .line 802
    invoke-virtual {v0, v4}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 803
    .line 804
    .line 805
    iget-object v0, v2, Ltil;->v:Ljava/util/Queue;

    .line 806
    .line 807
    invoke-interface {v0}, Ljava/util/Queue;->clear()V

    .line 808
    .line 809
    .line 810
    iget-object v0, v2, Ltil;->w:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 811
    .line 812
    invoke-virtual {v0, v6}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 813
    .line 814
    .line 815
    invoke-virtual {v2}, Ltil;->a()V

    .line 816
    .line 817
    .line 818
    iget-object v0, v2, Ltil;->z:Ljava/util/concurrent/atomic/AtomicReference;

    .line 819
    .line 820
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 821
    .line 822
    .line 823
    move-result-object v5

    .line 824
    sget-object v7, Ltij;->a:Ltij;

    .line 825
    .line 826
    if-eq v5, v7, :cond_a

    .line 827
    .line 828
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 829
    .line 830
    .line 831
    move-result-object v5

    .line 832
    sget-object v7, Ltij;->e:Ltij;

    .line 833
    .line 834
    if-eq v5, v7, :cond_a

    .line 835
    .line 836
    iget-object v5, v2, Ltil;->E:Ljava/util/concurrent/atomic/AtomicReference;

    .line 837
    .line 838
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 839
    .line 840
    .line 841
    move-result-object v9

    .line 842
    check-cast v9, Lacsc;

    .line 843
    .line 844
    if-nez v9, :cond_7

    .line 845
    .line 846
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 847
    .line 848
    .line 849
    move-result-object v0

    .line 850
    check-cast v0, Lxhd;

    .line 851
    .line 852
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 853
    .line 854
    const-string v2, "stopAsrSession"

    .line 855
    .line 856
    const/16 v3, 0x281

    .line 857
    .line 858
    invoke-interface {v0, v1, v2, v3, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 859
    .line 860
    .line 861
    move-result-object v0

    .line 862
    check-cast v0, Lxhd;

    .line 863
    .line 864
    const-string v1, "requestStreamObserver is null, ignoring stop() request [SD]"

    .line 865
    .line 866
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 867
    .line 868
    .line 869
    sget-object v0, Lybx;->a:Lycb;

    .line 870
    .line 871
    return-object v0

    .line 872
    :cond_7
    sget-object v1, Lvlc;->a:Lvlc;

    .line 873
    .line 874
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 875
    .line 876
    .line 877
    move-result-object v1

    .line 878
    sget-object v8, Lvla;->a:Lvla;

    .line 879
    .line 880
    invoke-virtual {v1}, Laawz;->O()V

    .line 881
    .line 882
    .line 883
    iget-object v10, v1, Laawz;->b:Laaxe;

    .line 884
    .line 885
    check-cast v10, Lvlc;

    .line 886
    .line 887
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 888
    .line 889
    .line 890
    iput-object v8, v10, Lvlc;->c:Ljava/lang/Object;

    .line 891
    .line 892
    iput v3, v10, Lvlc;->b:I

    .line 893
    .line 894
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 895
    .line 896
    .line 897
    move-result-object v1

    .line 898
    check-cast v1, Lvlc;

    .line 899
    .line 900
    invoke-interface {v9, v1}, Lacsc;->c(Ljava/lang/Object;)V

    .line 901
    .line 902
    .line 903
    invoke-virtual {v0, v7}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 904
    .line 905
    .line 906
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 907
    .line 908
    .line 909
    move-result-object v0

    .line 910
    check-cast v0, Lacsc;

    .line 911
    .line 912
    if-eqz v0, :cond_8

    .line 913
    .line 914
    invoke-interface {v0}, Lacsc;->a()V

    .line 915
    .line 916
    .line 917
    :cond_8
    iget-object v0, v2, Ltil;->D:Ljava/util/concurrent/atomic/AtomicReference;

    .line 918
    .line 919
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 920
    .line 921
    .line 922
    move-result-object v1

    .line 923
    check-cast v1, Lwrl;

    .line 924
    .line 925
    invoke-virtual {v0, v4}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 926
    .line 927
    .line 928
    if-eqz v1, :cond_9

    .line 929
    .line 930
    :try_start_1
    iget-object v0, v1, Lwrl;->a:Ljava/lang/Object;

    .line 931
    .line 932
    check-cast v0, Ljava/nio/channels/FileChannel;

    .line 933
    .line 934
    invoke-virtual {v0}, Ljava/nio/channels/FileChannel;->close()V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    .line 935
    .line 936
    .line 937
    goto :goto_0

    .line 938
    :catch_1
    move-exception v0

    .line 939
    move-object v13, v0

    .line 940
    sget-object v0, Ltil;->a:Lxhg;

    .line 941
    .line 942
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 943
    .line 944
    .line 945
    move-result-object v7

    .line 946
    const-string v8, "Failed to close audio pipe [SD]"

    .line 947
    .line 948
    const-string v9, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 949
    .line 950
    const-string v10, "closeRequestStreamObserver"

    .line 951
    .line 952
    const/16 v11, 0x3ff

    .line 953
    .line 954
    const-string v12, "SbgAsrRunner.java"

    .line 955
    .line 956
    invoke-static/range {v7 .. v13}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 957
    .line 958
    .line 959
    :cond_9
    :goto_0
    iput-boolean v6, v2, Ltil;->K:Z

    .line 960
    .line 961
    sget-object v0, Labkn;->a:Labkn;

    .line 962
    .line 963
    iput-object v0, v2, Ltil;->L:Labkn;

    .line 964
    .line 965
    sget-object v0, Lybx;->a:Lycb;

    .line 966
    .line 967
    return-object v0

    .line 968
    :cond_a
    sget-object v0, Ltil;->a:Lxhg;

    .line 969
    .line 970
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 971
    .line 972
    .line 973
    move-result-object v0

    .line 974
    check-cast v0, Lxhd;

    .line 975
    .line 976
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 977
    .line 978
    const-string v2, "stopAsrSession"

    .line 979
    .line 980
    const/16 v3, 0x27a

    .line 981
    .line 982
    invoke-interface {v0, v1, v2, v3, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 983
    .line 984
    .line 985
    move-result-object v0

    .line 986
    check-cast v0, Lxhd;

    .line 987
    .line 988
    const-string v1, "ASR is not running, ignoring stop() request [SD]"

    .line 989
    .line 990
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 991
    .line 992
    .line 993
    sget-object v0, Lybx;->a:Lycb;

    .line 994
    .line 995
    return-object v0

    .line 996
    :pswitch_9
    iget-object v1, v0, Lnsz;->a:Ljava/lang/Object;

    .line 997
    .line 998
    check-cast v1, Ltii;

    .line 999
    .line 1000
    iget-boolean v2, v1, Ltii;->d:Z

    .line 1001
    .line 1002
    const-string v13, "SbgAsrRunner.java"

    .line 1003
    .line 1004
    if-nez v2, :cond_f

    .line 1005
    .line 1006
    iget-boolean v2, v1, Ltii;->e:Z

    .line 1007
    .line 1008
    if-nez v2, :cond_f

    .line 1009
    .line 1010
    iget-object v0, v0, Lnsz;->b:Ljava/lang/Object;

    .line 1011
    .line 1012
    sget-object v2, Ltil;->a:Lxhg;

    .line 1013
    .line 1014
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 1015
    .line 1016
    .line 1017
    move-result-object v3

    .line 1018
    check-cast v3, Lxhd;

    .line 1019
    .line 1020
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 1021
    .line 1022
    const-string v5, "handleStatusUpdate"

    .line 1023
    .line 1024
    const/16 v8, 0x417

    .line 1025
    .line 1026
    invoke-interface {v3, v4, v5, v8, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1027
    .line 1028
    .line 1029
    move-result-object v3

    .line 1030
    check-cast v3, Lxhd;

    .line 1031
    .line 1032
    const-string v4, "Executing synchronized Ready transition [SD]"

    .line 1033
    .line 1034
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 1035
    .line 1036
    .line 1037
    sget-object v3, Lsni;->aI:Lsni;

    .line 1038
    .line 1039
    move-object v4, v0

    .line 1040
    check-cast v4, Ltil;

    .line 1041
    .line 1042
    iget-object v0, v4, Ltil;->w:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 1043
    .line 1044
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 1045
    .line 1046
    .line 1047
    move-result v0

    .line 1048
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1049
    .line 1050
    .line 1051
    move-result-object v0

    .line 1052
    new-array v5, v7, [Ljava/lang/Object;

    .line 1053
    .line 1054
    aput-object v0, v5, v6

    .line 1055
    .line 1056
    iget-object v0, v4, Ltil;->u:Lqhw;

    .line 1057
    .line 1058
    invoke-interface {v0, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1059
    .line 1060
    .line 1061
    sget-object v0, Ltij;->c:Ltij;

    .line 1062
    .line 1063
    iget-object v3, v4, Ltil;->z:Ljava/util/concurrent/atomic/AtomicReference;

    .line 1064
    .line 1065
    invoke-virtual {v3, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 1066
    .line 1067
    .line 1068
    iget-boolean v0, v1, Ltii;->b:Z

    .line 1069
    .line 1070
    if-nez v0, :cond_b

    .line 1071
    .line 1072
    const-string v0, "STATUS_READY"

    .line 1073
    .line 1074
    invoke-static {v1, v0}, Ltil;->c(Ltii;Ljava/lang/String;)V

    .line 1075
    .line 1076
    .line 1077
    :cond_b
    iget-object v0, v4, Ltil;->D:Ljava/util/concurrent/atomic/AtomicReference;

    .line 1078
    .line 1079
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 1080
    .line 1081
    .line 1082
    move-result-object v0

    .line 1083
    check-cast v0, Lwrl;

    .line 1084
    .line 1085
    if-nez v0, :cond_c

    .line 1086
    .line 1087
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 1088
    .line 1089
    .line 1090
    move-result-object v0

    .line 1091
    check-cast v0, Lxhd;

    .line 1092
    .line 1093
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 1094
    .line 1095
    const-string v2, "handleStatusUpdate"

    .line 1096
    .line 1097
    const/16 v3, 0x422

    .line 1098
    .line 1099
    invoke-interface {v0, v1, v2, v3, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1100
    .line 1101
    .line 1102
    move-result-object v0

    .line 1103
    check-cast v0, Lxhd;

    .line 1104
    .line 1105
    const-string v1, "Audio pipe not available, dropping buffered audio. [SD]"

    .line 1106
    .line 1107
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1108
    .line 1109
    .line 1110
    iget-object v0, v4, Ltil;->v:Ljava/util/Queue;

    .line 1111
    .line 1112
    invoke-interface {v0}, Ljava/util/Queue;->clear()V

    .line 1113
    .line 1114
    .line 1115
    sget-object v0, Lybx;->a:Lycb;

    .line 1116
    .line 1117
    return-object v0

    .line 1118
    :cond_c
    iget-object v1, v4, Ltil;->v:Ljava/util/Queue;

    .line 1119
    .line 1120
    invoke-interface {v1}, Ljava/util/Queue;->isEmpty()Z

    .line 1121
    .line 1122
    .line 1123
    move-result v3

    .line 1124
    if-nez v3, :cond_e

    .line 1125
    .line 1126
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 1127
    .line 1128
    .line 1129
    move-result-object v2

    .line 1130
    check-cast v2, Lxhd;

    .line 1131
    .line 1132
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 1133
    .line 1134
    const-string v5, "handleStatusUpdate"

    .line 1135
    .line 1136
    const/16 v6, 0x428

    .line 1137
    .line 1138
    invoke-interface {v2, v3, v5, v6, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1139
    .line 1140
    .line 1141
    move-result-object v2

    .line 1142
    check-cast v2, Lxhd;

    .line 1143
    .line 1144
    invoke-interface {v1}, Ljava/util/Queue;->size()I

    .line 1145
    .line 1146
    .line 1147
    move-result v3

    .line 1148
    const-string v5, "Flushing %d audio buffers. [SD]"

    .line 1149
    .line 1150
    invoke-interface {v2, v5, v3}, Lxhd;->u(Ljava/lang/String;I)V

    .line 1151
    .line 1152
    .line 1153
    invoke-interface {v1}, Ljava/util/Queue;->iterator()Ljava/util/Iterator;

    .line 1154
    .line 1155
    .line 1156
    move-result-object v1

    .line 1157
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 1158
    .line 1159
    .line 1160
    move-result v2

    .line 1161
    if-eqz v2, :cond_d

    .line 1162
    .line 1163
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1164
    .line 1165
    .line 1166
    move-result-object v2

    .line 1167
    check-cast v2, Lvgi;

    .line 1168
    .line 1169
    :try_start_2
    iget-object v3, v0, Lwrl;->a:Ljava/lang/Object;

    .line 1170
    .line 1171
    check-cast v3, Ljava/nio/channels/FileChannel;

    .line 1172
    .line 1173
    iget-object v2, v2, Lvgi;->c:Laawg;

    .line 1174
    .line 1175
    invoke-virtual {v2}, Laawg;->j()Ljava/nio/ByteBuffer;

    .line 1176
    .line 1177
    .line 1178
    move-result-object v2

    .line 1179
    invoke-virtual {v3, v2}, Ljava/nio/channels/FileChannel;->write(Ljava/nio/ByteBuffer;)I
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_2

    .line 1180
    .line 1181
    .line 1182
    goto :goto_1

    .line 1183
    :catch_2
    move-exception v0

    .line 1184
    move-object v14, v0

    .line 1185
    sget-object v0, Ltil;->a:Lxhg;

    .line 1186
    .line 1187
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 1188
    .line 1189
    .line 1190
    move-result-object v8

    .line 1191
    const-string v9, "Failed to write buffered audio to audio pipe [SD]"

    .line 1192
    .line 1193
    const-string v10, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 1194
    .line 1195
    const-string v11, "handleStatusUpdate"

    .line 1196
    .line 1197
    const/16 v12, 0x42e

    .line 1198
    .line 1199
    invoke-static/range {v8 .. v14}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 1200
    .line 1201
    .line 1202
    :cond_d
    iget-object v0, v4, Ltil;->v:Ljava/util/Queue;

    .line 1203
    .line 1204
    invoke-interface {v0}, Ljava/util/Queue;->clear()V

    .line 1205
    .line 1206
    .line 1207
    :cond_e
    sget-object v0, Lybx;->a:Lycb;

    .line 1208
    .line 1209
    return-object v0

    .line 1210
    :cond_f
    sget-object v0, Ltil;->a:Lxhg;

    .line 1211
    .line 1212
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 1213
    .line 1214
    .line 1215
    move-result-object v0

    .line 1216
    check-cast v0, Lxhd;

    .line 1217
    .line 1218
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 1219
    .line 1220
    const-string v2, "handleStatusUpdate"

    .line 1221
    .line 1222
    const/16 v3, 0x414

    .line 1223
    .line 1224
    invoke-interface {v0, v1, v2, v3, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1225
    .line 1226
    .line 1227
    move-result-object v0

    .line 1228
    check-cast v0, Lxhd;

    .line 1229
    .line 1230
    const-string v1, "Ignoring the Ready transition of a finished session [SD]"

    .line 1231
    .line 1232
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1233
    .line 1234
    .line 1235
    sget-object v0, Lybx;->a:Lycb;

    .line 1236
    .line 1237
    return-object v0

    .line 1238
    :pswitch_a
    iget-object v1, v0, Lnsz;->b:Ljava/lang/Object;

    .line 1239
    .line 1240
    invoke-interface {v1}, Ljava/lang/Runnable;->run()V

    .line 1241
    .line 1242
    .line 1243
    iget-object v0, v0, Lnsz;->a:Ljava/lang/Object;

    .line 1244
    .line 1245
    move-object v1, v0

    .line 1246
    check-cast v1, Ltgj;

    .line 1247
    .line 1248
    iget-object v2, v1, Ltgj;->m:Letd;

    .line 1249
    .line 1250
    if-eqz v2, :cond_14

    .line 1251
    .line 1252
    iget-object v2, v1, Ltgj;->l:Lacsc;

    .line 1253
    .line 1254
    if-eqz v2, :cond_14

    .line 1255
    .line 1256
    iget-object v2, v1, Ltgj;->r:Lya;

    .line 1257
    .line 1258
    if-eqz v2, :cond_14

    .line 1259
    .line 1260
    iget-object v2, v1, Ltgj;->n:Ljava/lang/String;

    .line 1261
    .line 1262
    if-eqz v2, :cond_14

    .line 1263
    .line 1264
    iget-object v2, v1, Ltgj;->o:Lwze;

    .line 1265
    .line 1266
    if-eqz v2, :cond_14

    .line 1267
    .line 1268
    iget-object v2, v1, Ltgj;->g:Ljava/lang/Object;

    .line 1269
    .line 1270
    monitor-enter v2

    .line 1271
    :try_start_3
    move-object v3, v0

    .line 1272
    check-cast v3, Ltgj;

    .line 1273
    .line 1274
    iget-object v3, v3, Ltgj;->i:Ltge;

    .line 1275
    .line 1276
    sget-object v4, Ltge;->d:Ltge;

    .line 1277
    .line 1278
    invoke-virtual {v3, v4}, Ltge;->equals(Ljava/lang/Object;)Z

    .line 1279
    .line 1280
    .line 1281
    move-result v3

    .line 1282
    if-eqz v3, :cond_10

    .line 1283
    .line 1284
    sget-object v0, Lybx;->a:Lycb;

    .line 1285
    .line 1286
    monitor-exit v2

    .line 1287
    return-object v0

    .line 1288
    :cond_10
    move-object v3, v0

    .line 1289
    check-cast v3, Ltgj;

    .line 1290
    .line 1291
    iget-object v3, v3, Ltgj;->k:Ltfz;

    .line 1292
    .line 1293
    if-nez v3, :cond_13

    .line 1294
    .line 1295
    move-object v3, v0

    .line 1296
    check-cast v3, Ltgj;

    .line 1297
    .line 1298
    iget-object v3, v3, Ltgj;->s:Lucg;

    .line 1299
    .line 1300
    move-object v4, v0

    .line 1301
    check-cast v4, Ltgj;

    .line 1302
    .line 1303
    iget-object v9, v4, Ltgj;->n:Ljava/lang/String;

    .line 1304
    .line 1305
    move-object v4, v0

    .line 1306
    check-cast v4, Ltgj;

    .line 1307
    .line 1308
    iget-object v10, v4, Ltgj;->t:Lacjv;

    .line 1309
    .line 1310
    move-object v4, v0

    .line 1311
    check-cast v4, Ltgj;

    .line 1312
    .line 1313
    iget-object v11, v4, Ltgj;->l:Lacsc;

    .line 1314
    .line 1315
    move-object v4, v0

    .line 1316
    check-cast v4, Ltgj;

    .line 1317
    .line 1318
    iget-object v12, v4, Ltgj;->r:Lya;

    .line 1319
    .line 1320
    move-object v4, v0

    .line 1321
    check-cast v4, Ltgj;

    .line 1322
    .line 1323
    iget-object v13, v4, Ltgj;->m:Letd;

    .line 1324
    .line 1325
    move-object v4, v0

    .line 1326
    check-cast v4, Ltgj;

    .line 1327
    .line 1328
    iget-object v14, v4, Ltgj;->c:Ltev;

    .line 1329
    .line 1330
    move-object v4, v0

    .line 1331
    check-cast v4, Ltgj;

    .line 1332
    .line 1333
    iget-object v15, v4, Ltgj;->u:Lacjv;

    .line 1334
    .line 1335
    move-object v4, v0

    .line 1336
    check-cast v4, Ltgj;

    .line 1337
    .line 1338
    iget-object v4, v4, Ltgj;->b:Ljava/util/Locale;

    .line 1339
    .line 1340
    move-object v8, v0

    .line 1341
    check-cast v8, Ltgj;

    .line 1342
    .line 1343
    iget-object v8, v8, Ltgj;->o:Lwze;

    .line 1344
    .line 1345
    move/from16 v31, v6

    .line 1346
    .line 1347
    move-object v6, v0

    .line 1348
    check-cast v6, Ltgj;

    .line 1349
    .line 1350
    iget-object v6, v6, Ltgj;->q:Lkyd;

    .line 1351
    .line 1352
    iget-object v3, v3, Lucg;->a:Ljava/lang/Object;

    .line 1353
    .line 1354
    move/from16 v32, v7

    .line 1355
    .line 1356
    move-object v7, v3

    .line 1357
    check-cast v7, Luck;

    .line 1358
    .line 1359
    iget-object v7, v7, Luck;->i:Ljava/lang/Object;

    .line 1360
    .line 1361
    invoke-interface {v7}, Labug;->get()Ljava/lang/Object;

    .line 1362
    .line 1363
    .line 1364
    move-result-object v7

    .line 1365
    move-object/from16 v19, v7

    .line 1366
    .line 1367
    check-cast v19, Ltad;

    .line 1368
    .line 1369
    move-object v7, v3

    .line 1370
    check-cast v7, Luck;

    .line 1371
    .line 1372
    iget-object v7, v7, Luck;->c:Ljava/lang/Object;

    .line 1373
    .line 1374
    check-cast v7, Labuc;

    .line 1375
    .line 1376
    iget-object v7, v7, Labuc;->a:Ljava/lang/Object;

    .line 1377
    .line 1378
    move-object/from16 v20, v7

    .line 1379
    .line 1380
    check-cast v20, Llhc;

    .line 1381
    .line 1382
    move-object v7, v3

    .line 1383
    check-cast v7, Luck;

    .line 1384
    .line 1385
    iget-object v7, v7, Luck;->f:Ljava/lang/Object;

    .line 1386
    .line 1387
    check-cast v7, Ltgl;

    .line 1388
    .line 1389
    invoke-virtual {v7}, Ltgl;->a()Ltgk;

    .line 1390
    .line 1391
    .line 1392
    move-result-object v21

    .line 1393
    move-object v7, v3

    .line 1394
    check-cast v7, Luck;

    .line 1395
    .line 1396
    iget-object v7, v7, Luck;->b:Ljava/lang/Object;

    .line 1397
    .line 1398
    check-cast v7, Labuc;

    .line 1399
    .line 1400
    iget-object v7, v7, Labuc;->a:Ljava/lang/Object;

    .line 1401
    .line 1402
    move-object/from16 v22, v7

    .line 1403
    .line 1404
    check-cast v22, Llhc;

    .line 1405
    .line 1406
    move-object v7, v3

    .line 1407
    check-cast v7, Luck;

    .line 1408
    .line 1409
    iget-object v7, v7, Luck;->a:Ljava/lang/Object;

    .line 1410
    .line 1411
    check-cast v7, Labuc;

    .line 1412
    .line 1413
    iget-object v7, v7, Labuc;->a:Ljava/lang/Object;

    .line 1414
    .line 1415
    move-object/from16 v23, v7

    .line 1416
    .line 1417
    check-cast v23, Lssz;

    .line 1418
    .line 1419
    move-object v7, v3

    .line 1420
    check-cast v7, Luck;

    .line 1421
    .line 1422
    iget-object v7, v7, Luck;->j:Ljava/lang/Object;

    .line 1423
    .line 1424
    check-cast v7, Labuc;

    .line 1425
    .line 1426
    iget-object v7, v7, Labuc;->a:Ljava/lang/Object;

    .line 1427
    .line 1428
    move-object/from16 v24, v7

    .line 1429
    .line 1430
    check-cast v24, Lstp;

    .line 1431
    .line 1432
    move-object v7, v3

    .line 1433
    check-cast v7, Luck;

    .line 1434
    .line 1435
    iget-object v7, v7, Luck;->k:Ljava/lang/Object;

    .line 1436
    .line 1437
    check-cast v7, Lsrb;

    .line 1438
    .line 1439
    invoke-virtual {v7}, Lsrb;->a()Lsra;

    .line 1440
    .line 1441
    .line 1442
    move-result-object v25

    .line 1443
    move-object v7, v3

    .line 1444
    check-cast v7, Luck;

    .line 1445
    .line 1446
    iget-object v7, v7, Luck;->h:Ljava/lang/Object;

    .line 1447
    .line 1448
    check-cast v7, Ltjj;

    .line 1449
    .line 1450
    invoke-virtual {v7}, Ltjj;->a()Lvon;

    .line 1451
    .line 1452
    .line 1453
    move-result-object v26

    .line 1454
    move-object v7, v3

    .line 1455
    check-cast v7, Luck;

    .line 1456
    .line 1457
    iget-object v7, v7, Luck;->g:Ljava/lang/Object;

    .line 1458
    .line 1459
    check-cast v7, Labuc;

    .line 1460
    .line 1461
    iget-object v7, v7, Labuc;->a:Ljava/lang/Object;

    .line 1462
    .line 1463
    move-object/from16 v27, v7

    .line 1464
    .line 1465
    check-cast v27, Ltej;

    .line 1466
    .line 1467
    move-object v7, v3

    .line 1468
    check-cast v7, Luck;

    .line 1469
    .line 1470
    iget-object v7, v7, Luck;->e:Ljava/lang/Object;

    .line 1471
    .line 1472
    check-cast v7, Labuc;

    .line 1473
    .line 1474
    iget-object v7, v7, Labuc;->a:Ljava/lang/Object;

    .line 1475
    .line 1476
    move-object/from16 v28, v7

    .line 1477
    .line 1478
    check-cast v28, Ltet;

    .line 1479
    .line 1480
    check-cast v3, Luck;

    .line 1481
    .line 1482
    iget-object v3, v3, Luck;->d:Ljava/lang/Object;

    .line 1483
    .line 1484
    check-cast v3, Ltkb;

    .line 1485
    .line 1486
    invoke-virtual {v3}, Ltkb;->a()Ltka;

    .line 1487
    .line 1488
    .line 1489
    move-result-object v29

    .line 1490
    invoke-static {}, Lnqj;->c()Lycf;

    .line 1491
    .line 1492
    .line 1493
    move-result-object v30

    .line 1494
    move-object/from16 v17, v8

    .line 1495
    .line 1496
    new-instance v8, Ltfz;

    .line 1497
    .line 1498
    move-object/from16 v16, v4

    .line 1499
    .line 1500
    move-object/from16 v18, v6

    .line 1501
    .line 1502
    invoke-direct/range {v8 .. v30}, Ltfz;-><init>(Ljava/lang/String;Lacjv;Lacsc;Lya;Letd;Ltev;Lacjv;Ljava/util/Locale;Lwze;Lkyd;Ltad;Llhc;Ltgk;Llhc;Lssz;Lstp;Lsra;Lvon;Ltej;Ltet;Ltka;Lycf;)V

    .line 1503
    .line 1504
    .line 1505
    move-object v3, v0

    .line 1506
    check-cast v3, Ltgj;

    .line 1507
    .line 1508
    iput-object v8, v3, Ltgj;->k:Ltfz;

    .line 1509
    .line 1510
    move-object v3, v0

    .line 1511
    check-cast v3, Ltgj;

    .line 1512
    .line 1513
    iget-object v3, v3, Ltgj;->i:Ltge;

    .line 1514
    .line 1515
    sget-object v4, Ltge;->b:Ltge;

    .line 1516
    .line 1517
    invoke-virtual {v3, v4}, Ltge;->equals(Ljava/lang/Object;)Z

    .line 1518
    .line 1519
    .line 1520
    move-result v3

    .line 1521
    if-eqz v3, :cond_12

    .line 1522
    .line 1523
    move-object v3, v0

    .line 1524
    check-cast v3, Ltgj;

    .line 1525
    .line 1526
    invoke-virtual {v3}, Ltgj;->c()V

    .line 1527
    .line 1528
    .line 1529
    sget-object v3, Ltge;->c:Ltge;

    .line 1530
    .line 1531
    move-object v4, v0

    .line 1532
    check-cast v4, Ltgj;

    .line 1533
    .line 1534
    iput-object v3, v4, Ltgj;->i:Ltge;

    .line 1535
    .line 1536
    monitor-exit v2
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 1537
    iget-object v2, v1, Ltgj;->k:Ltfz;

    .line 1538
    .line 1539
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1540
    .line 1541
    .line 1542
    sget-object v2, Lybx;->a:Lycb;

    .line 1543
    .line 1544
    :goto_2
    invoke-virtual {v1}, Ltgj;->f()Lya;

    .line 1545
    .line 1546
    .line 1547
    move-result-object v3

    .line 1548
    if-eqz v3, :cond_11

    .line 1549
    .line 1550
    iget-object v4, v1, Ltgj;->f:Ljava/util/Deque;

    .line 1551
    .line 1552
    invoke-interface {v4}, Ljava/util/Deque;->isEmpty()Z

    .line 1553
    .line 1554
    .line 1555
    move-result v4

    .line 1556
    xor-int/lit8 v4, v4, 0x1

    .line 1557
    .line 1558
    new-instance v6, Lsqd;

    .line 1559
    .line 1560
    invoke-direct {v6, v0, v3, v4, v5}, Lsqd;-><init>(Ljava/lang/Object;Ljava/lang/Object;ZI)V

    .line 1561
    .line 1562
    .line 1563
    iget-object v3, v1, Ltgj;->e:Lycf;

    .line 1564
    .line 1565
    invoke-static {v2, v6, v3}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 1566
    .line 1567
    .line 1568
    move-result-object v2

    .line 1569
    goto :goto_2

    .line 1570
    :cond_11
    move-object v0, v2

    .line 1571
    return-object v0

    .line 1572
    :cond_12
    :try_start_4
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 1573
    .line 1574
    const-string v3, "ProcessingQueue updated while: %s"

    .line 1575
    .line 1576
    check-cast v0, Ltgj;

    .line 1577
    .line 1578
    iget-object v0, v0, Ltgj;->i:Ltge;

    .line 1579
    .line 1580
    move/from16 v4, v32

    .line 1581
    .line 1582
    new-array v4, v4, [Ljava/lang/Object;

    .line 1583
    .line 1584
    aput-object v0, v4, v31

    .line 1585
    .line 1586
    invoke-static {v3, v4}, Lwcs;->bd(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 1587
    .line 1588
    .line 1589
    move-result-object v0

    .line 1590
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1591
    .line 1592
    .line 1593
    throw v1

    .line 1594
    :cond_13
    move/from16 v31, v6

    .line 1595
    .line 1596
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1597
    .line 1598
    const-string v1, "processor already initialized"

    .line 1599
    .line 1600
    move/from16 v3, v31

    .line 1601
    .line 1602
    new-array v3, v3, [Ljava/lang/Object;

    .line 1603
    .line 1604
    invoke-static {v1, v3}, Lwcs;->bd(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 1605
    .line 1606
    .line 1607
    move-result-object v1

    .line 1608
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1609
    .line 1610
    .line 1611
    throw v0

    .line 1612
    :goto_3
    monitor-exit v2
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 1613
    throw v0

    .line 1614
    :catchall_0
    move-exception v0

    .line 1615
    goto :goto_3

    .line 1616
    :cond_14
    sget-object v1, Ltgj;->a:Lxhg;

    .line 1617
    .line 1618
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 1619
    .line 1620
    .line 1621
    move-result-object v1

    .line 1622
    check-cast v1, Lxhd;

    .line 1623
    .line 1624
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/ProcessingQueue"

    .line 1625
    .line 1626
    const-string v3, "handleSetter"

    .line 1627
    .line 1628
    const/16 v4, 0x179

    .line 1629
    .line 1630
    const-string v6, "ProcessingQueue.java"

    .line 1631
    .line 1632
    invoke-interface {v1, v2, v3, v4, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1633
    .line 1634
    .line 1635
    move-result-object v1

    .line 1636
    check-cast v1, Lxhd;

    .line 1637
    .line 1638
    new-instance v2, Lkba;

    .line 1639
    .line 1640
    invoke-direct {v2, v0, v5}, Lkba;-><init>(Ljava/lang/Object;I)V

    .line 1641
    .line 1642
    .line 1643
    const-string v0, "still incomplete after a setter: %s [SD]"

    .line 1644
    .line 1645
    invoke-interface {v1, v0, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1646
    .line 1647
    .line 1648
    sget-object v0, Lybx;->a:Lycb;

    .line 1649
    .line 1650
    return-object v0

    .line 1651
    :pswitch_b
    iget-object v1, v0, Lnsz;->a:Ljava/lang/Object;

    .line 1652
    .line 1653
    check-cast v1, Ltgb;

    .line 1654
    .line 1655
    iget-object v1, v1, Ltgb;->e:Lyah;

    .line 1656
    .line 1657
    if-eqz v1, :cond_15

    .line 1658
    .line 1659
    iget-object v0, v0, Lnsz;->b:Ljava/lang/Object;

    .line 1660
    .line 1661
    invoke-interface {v1, v0}, Lyah;->a(Ljava/lang/Object;)Lycb;

    .line 1662
    .line 1663
    .line 1664
    move-result-object v0

    .line 1665
    return-object v0

    .line 1666
    :cond_15
    sget-object v0, Ltgb;->a:Lxhg;

    .line 1667
    .line 1668
    sget-object v1, Lood;->a:Lood;

    .line 1669
    .line 1670
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1671
    .line 1672
    .line 1673
    move-result-object v0

    .line 1674
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/OrationManager"

    .line 1675
    .line 1676
    const-string v2, "startNewOrationFromExternalTrace"

    .line 1677
    .line 1678
    const/16 v3, 0xf2

    .line 1679
    .line 1680
    const-string v4, "OrationManager.java"

    .line 1681
    .line 1682
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1683
    .line 1684
    .line 1685
    move-result-object v0

    .line 1686
    check-cast v0, Lxhd;

    .line 1687
    .line 1688
    const-string v1, "Failed to restart oration as startNewOrationRunnableWithOriginalTrace is null [SD]"

    .line 1689
    .line 1690
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1691
    .line 1692
    .line 1693
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1694
    .line 1695
    const-string v1, "Failed to restart oration as startNewOrationRunnableWithOriginalTrace is null."

    .line 1696
    .line 1697
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1698
    .line 1699
    .line 1700
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 1701
    .line 1702
    .line 1703
    move-result-object v0

    .line 1704
    return-object v0

    .line 1705
    :pswitch_c
    new-instance v1, Lsrt;

    .line 1706
    .line 1707
    iget-object v2, v0, Lnsz;->a:Ljava/lang/Object;

    .line 1708
    .line 1709
    const/16 v3, 0x10

    .line 1710
    .line 1711
    invoke-direct {v1, v2, v3}, Lsrt;-><init>(Ljava/lang/Object;I)V

    .line 1712
    .line 1713
    .line 1714
    check-cast v2, Ltgb;

    .line 1715
    .line 1716
    iput-object v1, v2, Ltgb;->e:Lyah;

    .line 1717
    .line 1718
    iget-object v1, v2, Ltgb;->e:Lyah;

    .line 1719
    .line 1720
    iget-object v0, v0, Lnsz;->b:Ljava/lang/Object;

    .line 1721
    .line 1722
    invoke-interface {v1, v0}, Lyah;->a(Ljava/lang/Object;)Lycb;

    .line 1723
    .line 1724
    .line 1725
    move-result-object v0

    .line 1726
    return-object v0

    .line 1727
    :pswitch_d
    iget-object v1, v0, Lnsz;->b:Ljava/lang/Object;

    .line 1728
    .line 1729
    iget-object v0, v0, Lnsz;->a:Ljava/lang/Object;

    .line 1730
    .line 1731
    check-cast v0, Ltfz;

    .line 1732
    .line 1733
    check-cast v1, Ljava/util/Locale;

    .line 1734
    .line 1735
    invoke-virtual {v0, v1}, Ltfz;->k(Ljava/util/Locale;)V

    .line 1736
    .line 1737
    .line 1738
    sget-object v0, Lybx;->a:Lycb;

    .line 1739
    .line 1740
    return-object v0

    .line 1741
    :pswitch_e
    iget-object v1, v0, Lnsz;->b:Ljava/lang/Object;

    .line 1742
    .line 1743
    move-object v2, v1

    .line 1744
    check-cast v2, Ltfk;

    .line 1745
    .line 1746
    iget-object v3, v2, Ltfk;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 1747
    .line 1748
    invoke-virtual {v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 1749
    .line 1750
    .line 1751
    move-result v3

    .line 1752
    if-eqz v3, :cond_16

    .line 1753
    .line 1754
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1755
    .line 1756
    const/4 v4, 0x1

    .line 1757
    new-array v2, v4, [Ljava/lang/Object;

    .line 1758
    .line 1759
    const/4 v3, 0x0

    .line 1760
    aput-object v1, v2, v3

    .line 1761
    .line 1762
    const-string v1, "Cannot restart %s, because it\'s already stopped"

    .line 1763
    .line 1764
    invoke-static {v1, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 1765
    .line 1766
    .line 1767
    move-result-object v1

    .line 1768
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1769
    .line 1770
    .line 1771
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 1772
    .line 1773
    .line 1774
    move-result-object v0

    .line 1775
    return-object v0

    .line 1776
    :cond_16
    const/4 v3, 0x0

    .line 1777
    const/4 v4, 0x1

    .line 1778
    iget-object v0, v0, Lnsz;->a:Ljava/lang/Object;

    .line 1779
    .line 1780
    iget-object v1, v2, Ltfk;->r:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 1781
    .line 1782
    invoke-virtual {v1, v4}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 1783
    .line 1784
    .line 1785
    iget-object v4, v2, Ltfk;->t:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 1786
    .line 1787
    invoke-virtual {v4, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 1788
    .line 1789
    .line 1790
    sget-object v3, Ltfk;->a:Lxhg;

    .line 1791
    .line 1792
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 1793
    .line 1794
    .line 1795
    move-result-object v4

    .line 1796
    check-cast v4, Lxhd;

    .line 1797
    .line 1798
    const-string v5, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSession"

    .line 1799
    .line 1800
    const-string v6, "restart"

    .line 1801
    .line 1802
    const-string v7, "AsrSession.java"

    .line 1803
    .line 1804
    const/16 v8, 0x10c

    .line 1805
    .line 1806
    invoke-interface {v4, v5, v6, v8, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1807
    .line 1808
    .line 1809
    move-result-object v4

    .line 1810
    check-cast v4, Lxhd;

    .line 1811
    .line 1812
    iget-object v5, v2, Ltfk;->q:Ljava/lang/String;

    .line 1813
    .line 1814
    iget-object v6, v2, Ltfk;->f:Ltff;

    .line 1815
    .line 1816
    invoke-interface {v6}, Ltff;->a()Ljava/lang/String;

    .line 1817
    .line 1818
    .line 1819
    move-result-object v6

    .line 1820
    invoke-interface {v0}, Lspw;->a()Ljava/lang/String;

    .line 1821
    .line 1822
    .line 1823
    move-result-object v8

    .line 1824
    const-string v9, "%s restarting %s and reattaching to %s [SD]"

    .line 1825
    .line 1826
    invoke-interface {v4, v9, v5, v6, v8}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1827
    .line 1828
    .line 1829
    iget-object v4, v2, Ltfk;->b:Lspw;

    .line 1830
    .line 1831
    check-cast v4, Lsqc;

    .line 1832
    .line 1833
    iget-object v5, v4, Lsqc;->a:Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 1834
    .line 1835
    invoke-virtual {v5}, Lj$/util/concurrent/ConcurrentLinkedQueue;->isEmpty()Z

    .line 1836
    .line 1837
    .line 1838
    move-result v6

    .line 1839
    if-nez v6, :cond_1a

    .line 1840
    .line 1841
    invoke-interface {v5}, Ljava/util/Collection;->isEmpty()Z

    .line 1842
    .line 1843
    .line 1844
    move-result v6

    .line 1845
    if-nez v6, :cond_17

    .line 1846
    .line 1847
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 1848
    .line 1849
    .line 1850
    move-result-object v6

    .line 1851
    :goto_4
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 1852
    .line 1853
    .line 1854
    move-result v8

    .line 1855
    if-eqz v8, :cond_17

    .line 1856
    .line 1857
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1858
    .line 1859
    .line 1860
    move-result-object v8

    .line 1861
    check-cast v8, Lspx;

    .line 1862
    .line 1863
    iget-object v8, v8, Lspx;->a:Lkxw;

    .line 1864
    .line 1865
    invoke-static {v8}, Lswf;->g(Lkxw;)Z

    .line 1866
    .line 1867
    .line 1868
    move-result v8

    .line 1869
    if-nez v8, :cond_18

    .line 1870
    .line 1871
    goto :goto_4

    .line 1872
    :cond_17
    invoke-interface {v5}, Ljava/util/Collection;->isEmpty()Z

    .line 1873
    .line 1874
    .line 1875
    move-result v6

    .line 1876
    if-nez v6, :cond_1a

    .line 1877
    .line 1878
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 1879
    .line 1880
    .line 1881
    move-result-object v5

    .line 1882
    :goto_5
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 1883
    .line 1884
    .line 1885
    move-result v6

    .line 1886
    if-eqz v6, :cond_1a

    .line 1887
    .line 1888
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1889
    .line 1890
    .line 1891
    move-result-object v6

    .line 1892
    check-cast v6, Lspx;

    .line 1893
    .line 1894
    iget-boolean v6, v6, Lspx;->e:Z

    .line 1895
    .line 1896
    if-eqz v6, :cond_19

    .line 1897
    .line 1898
    :cond_18
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 1899
    .line 1900
    .line 1901
    move-result-object v3

    .line 1902
    check-cast v3, Lxhd;

    .line 1903
    .line 1904
    const-string v5, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSession"

    .line 1905
    .line 1906
    const-string v6, "restart"

    .line 1907
    .line 1908
    const/16 v8, 0x11b

    .line 1909
    .line 1910
    invoke-interface {v3, v5, v6, v8, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1911
    .line 1912
    .line 1913
    move-result-object v3

    .line 1914
    check-cast v3, Lxhd;

    .line 1915
    .line 1916
    const-string v5, "Set skipResults to false as there are unprocessed finalized text or first partial text [SD]"

    .line 1917
    .line 1918
    invoke-interface {v3, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 1919
    .line 1920
    .line 1921
    const/4 v3, 0x0

    .line 1922
    invoke-virtual {v1, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 1923
    .line 1924
    .line 1925
    goto :goto_6

    .line 1926
    :cond_19
    goto :goto_5

    .line 1927
    :cond_1a
    :goto_6
    invoke-virtual {v4}, Lsqc;->i()V

    .line 1928
    .line 1929
    .line 1930
    invoke-virtual {v4, v0}, Lsqc;->k(Lspw;)V

    .line 1931
    .line 1932
    .line 1933
    sget-object v0, Lsnk;->ac:Lomh;

    .line 1934
    .line 1935
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 1936
    .line 1937
    .line 1938
    move-result-object v0

    .line 1939
    check-cast v0, Ljava/lang/Boolean;

    .line 1940
    .line 1941
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1942
    .line 1943
    .line 1944
    move-result v0

    .line 1945
    if-eqz v0, :cond_1b

    .line 1946
    .line 1947
    iget-object v0, v2, Ltfk;->c:Ltfo;

    .line 1948
    .line 1949
    invoke-interface {v0}, Ltfo;->b()V

    .line 1950
    .line 1951
    .line 1952
    invoke-interface {v0, v2}, Ltfo;->e(Ltfk;)V

    .line 1953
    .line 1954
    .line 1955
    :cond_1b
    sget-object v0, Lybx;->a:Lycb;

    .line 1956
    .line 1957
    goto :goto_7

    .line 1958
    :pswitch_f
    iget-object v1, v0, Lnsz;->b:Ljava/lang/Object;

    .line 1959
    .line 1960
    iget-object v0, v0, Lnsz;->a:Ljava/lang/Object;

    .line 1961
    .line 1962
    invoke-interface {v0, v1}, Lyah;->a(Ljava/lang/Object;)Lycb;

    .line 1963
    .line 1964
    .line 1965
    move-result-object v0

    .line 1966
    goto :goto_7

    .line 1967
    :pswitch_10
    iget-object v1, v0, Lnsz;->a:Ljava/lang/Object;

    .line 1968
    .line 1969
    check-cast v1, Lrif;

    .line 1970
    .line 1971
    iget-object v1, v1, Lrif;->c:Lzww;

    .line 1972
    .line 1973
    iget-object v1, v1, Lzww;->a:Ljava/lang/Object;

    .line 1974
    .line 1975
    check-cast v1, Lvpn;

    .line 1976
    .line 1977
    invoke-virtual {v1}, Lvpn;->c()Lyap;

    .line 1978
    .line 1979
    .line 1980
    move-result-object v1

    .line 1981
    new-instance v2, Lvpa;

    .line 1982
    .line 1983
    iget-object v0, v0, Lnsz;->b:Ljava/lang/Object;

    .line 1984
    .line 1985
    invoke-direct {v2, v0}, Lvpa;-><init>(Lvpx;)V

    .line 1986
    .line 1987
    .line 1988
    sget v0, Lwnx;->a:I

    .line 1989
    .line 1990
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 1991
    .line 1992
    .line 1993
    move-result-object v0

    .line 1994
    new-instance v3, Lwnt;

    .line 1995
    .line 1996
    invoke-direct {v3, v0, v2}, Lwnt;-><init>(Lwnp;Lyak;)V

    .line 1997
    .line 1998
    .line 1999
    sget-object v0, Lyav;->a:Lyav;

    .line 2000
    .line 2001
    invoke-virtual {v1, v3, v0}, Lyap;->a(Lyak;Ljava/util/concurrent/Executor;)Lyap;

    .line 2002
    .line 2003
    .line 2004
    move-result-object v0

    .line 2005
    invoke-virtual {v0}, Lyap;->d()Lybv;

    .line 2006
    .line 2007
    .line 2008
    move-result-object v0

    .line 2009
    goto :goto_7

    .line 2010
    :pswitch_11
    iget-object v1, v0, Lnsz;->b:Ljava/lang/Object;

    .line 2011
    .line 2012
    iget-object v0, v0, Lnsz;->a:Ljava/lang/Object;

    .line 2013
    .line 2014
    check-cast v0, Lorx;

    .line 2015
    .line 2016
    iget-object v0, v0, Lorx;->a:Lyah;

    .line 2017
    .line 2018
    invoke-interface {v0, v1}, Lyah;->a(Ljava/lang/Object;)Lycb;

    .line 2019
    .line 2020
    .line 2021
    move-result-object v0

    .line 2022
    goto :goto_7

    .line 2023
    :pswitch_12
    iget-object v1, v0, Lnsz;->a:Ljava/lang/Object;

    .line 2024
    .line 2025
    check-cast v1, Livr;

    .line 2026
    .line 2027
    iget-object v1, v1, Livr;->b:Landroid/content/Context;

    .line 2028
    .line 2029
    iget-object v0, v0, Lnsz;->b:Ljava/lang/Object;

    .line 2030
    .line 2031
    invoke-interface {v0, v1}, Lotf;->b(Landroid/content/Context;)Lycb;

    .line 2032
    .line 2033
    .line 2034
    move-result-object v0

    .line 2035
    goto :goto_7

    .line 2036
    :pswitch_13
    iget-object v1, v0, Lnsz;->a:Ljava/lang/Object;

    .line 2037
    .line 2038
    invoke-interface {v1}, Lntb;->f()Lorm;

    .line 2039
    .line 2040
    .line 2041
    move-result-object v1

    .line 2042
    new-instance v2, Lnta;

    .line 2043
    .line 2044
    const/4 v3, 0x0

    .line 2045
    invoke-direct {v2, v3}, Lnta;-><init>(I)V

    .line 2046
    .line 2047
    .line 2048
    iget-object v0, v0, Lnsz;->b:Ljava/lang/Object;

    .line 2049
    .line 2050
    invoke-virtual {v1, v2, v0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 2051
    .line 2052
    .line 2053
    move-result-object v0

    .line 2054
    const-class v1, Ljava/lang/Throwable;

    .line 2055
    .line 2056
    sget-object v2, Lwpr;->a:Lwpr;

    .line 2057
    .line 2058
    invoke-virtual {v0, v1, v2}, Lorm;->a(Ljava/lang/Class;Ljava/lang/Object;)Lorm;

    .line 2059
    .line 2060
    .line 2061
    move-result-object v0

    .line 2062
    :goto_7
    return-object v0

    .line 2063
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
