.class public final Lyek;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    sget-object v0, Lyos;->a:Lyos;

    .line 2
    .line 3
    :try_start_0
    invoke-static {}, Lyek;->a()V
    :try_end_0
    .catch Ljava/security/GeneralSecurityException; {:try_start_0 .. :try_end_0} :catch_0

    .line 4
    .line 5
    .line 6
    return-void

    .line 7
    :catch_0
    move-exception v0

    .line 8
    new-instance v1, Ljava/lang/ExceptionInInitializerError;

    .line 9
    .line 10
    invoke-direct {v1, v0}, Ljava/lang/ExceptionInInitializerError;-><init>(Ljava/lang/Throwable;)V

    .line 11
    .line 12
    .line 13
    throw v1
.end method

.method public static a()V
    .locals 15

    .line 1
    sget-object v0, Lykq;->a:Lykq;

    .line 2
    .line 3
    sget-object v1, Lyem;->a:Lyem;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lykq;->b(Lylc;)V

    .line 6
    .line 7
    .line 8
    sget-object v1, Lyem;->b:Lykz;

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Lykq;->a(Lykz;)V

    .line 11
    .line 12
    .line 13
    invoke-static {}, Lymg;->a()V

    .line 14
    .line 15
    .line 16
    sget v1, Lyeo;->e:I

    .line 17
    .line 18
    invoke-static {v1}, Lsxc;->i(I)Z

    .line 19
    .line 20
    .line 21
    move-result v2

    .line 22
    if-eqz v2, :cond_8

    .line 23
    .line 24
    sget-object v2, Lykr;->a:Lykr;

    .line 25
    .line 26
    sget-object v3, Lygj;->a:Lykv;

    .line 27
    .line 28
    invoke-virtual {v2, v3}, Lykr;->a(Lykv;)V

    .line 29
    .line 30
    .line 31
    sget-object v3, Lygj;->b:Lykv;

    .line 32
    .line 33
    invoke-virtual {v2, v3}, Lykr;->b(Lykv;)V

    .line 34
    .line 35
    .line 36
    sget-object v3, Lygj;->c:Lykv;

    .line 37
    .line 38
    invoke-virtual {v2, v3}, Lykr;->c(Lykv;)V

    .line 39
    .line 40
    .line 41
    sget-object v3, Lygj;->d:Lykv;

    .line 42
    .line 43
    invoke-virtual {v2, v3}, Lykr;->d(Lykv;)V

    .line 44
    .line 45
    .line 46
    sget-object v3, Lyeo;->a:Lykz;

    .line 47
    .line 48
    invoke-virtual {v0, v3}, Lykq;->a(Lykz;)V

    .line 49
    .line 50
    .line 51
    sget-object v3, Lykp;->a:Lykp;

    .line 52
    .line 53
    new-instance v4, Ljava/util/HashMap;

    .line 54
    .line 55
    invoke-direct {v4}, Ljava/util/HashMap;-><init>()V

    .line 56
    .line 57
    .line 58
    const-string v5, "AES128_CTR_HMAC_SHA256"

    .line 59
    .line 60
    sget-object v6, Lyga;->e:Lyer;

    .line 61
    .line 62
    invoke-interface {v4, v5, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    new-instance v5, Laalg;

    .line 66
    .line 67
    const/4 v6, 0x0

    .line 68
    invoke-direct {v5, v6, v6}, Laalg;-><init>([B[B)V

    .line 69
    .line 70
    .line 71
    const/16 v7, 0x10

    .line 72
    .line 73
    invoke-virtual {v5, v7}, Laalg;->d(I)V

    .line 74
    .line 75
    .line 76
    const/16 v8, 0x20

    .line 77
    .line 78
    invoke-virtual {v5, v8}, Laalg;->e(I)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v5, v7}, Laalg;->g(I)V

    .line 82
    .line 83
    .line 84
    invoke-virtual {v5, v7}, Laalg;->f(I)V

    .line 85
    .line 86
    .line 87
    sget-object v9, Lyep;->c:Lyep;

    .line 88
    .line 89
    iput-object v9, v5, Laalg;->d:Ljava/lang/Object;

    .line 90
    .line 91
    sget-object v10, Lyeq;->c:Lyeq;

    .line 92
    .line 93
    iput-object v10, v5, Laalg;->c:Ljava/lang/Object;

    .line 94
    .line 95
    invoke-virtual {v5}, Laalg;->c()Lyer;

    .line 96
    .line 97
    .line 98
    move-result-object v5

    .line 99
    const-string v11, "AES128_CTR_HMAC_SHA256_RAW"

    .line 100
    .line 101
    invoke-interface {v4, v11, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    const-string v5, "AES256_CTR_HMAC_SHA256"

    .line 105
    .line 106
    sget-object v11, Lyga;->f:Lyer;

    .line 107
    .line 108
    invoke-interface {v4, v5, v11}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    new-instance v5, Laalg;

    .line 112
    .line 113
    invoke-direct {v5, v6, v6}, Laalg;-><init>([B[B)V

    .line 114
    .line 115
    .line 116
    invoke-virtual {v5, v8}, Laalg;->d(I)V

    .line 117
    .line 118
    .line 119
    invoke-virtual {v5, v8}, Laalg;->e(I)V

    .line 120
    .line 121
    .line 122
    invoke-virtual {v5, v8}, Laalg;->g(I)V

    .line 123
    .line 124
    .line 125
    invoke-virtual {v5, v7}, Laalg;->f(I)V

    .line 126
    .line 127
    .line 128
    iput-object v9, v5, Laalg;->d:Ljava/lang/Object;

    .line 129
    .line 130
    iput-object v10, v5, Laalg;->c:Ljava/lang/Object;

    .line 131
    .line 132
    invoke-virtual {v5}, Laalg;->c()Lyer;

    .line 133
    .line 134
    .line 135
    move-result-object v5

    .line 136
    const-string v9, "AES256_CTR_HMAC_SHA256_RAW"

    .line 137
    .line 138
    invoke-interface {v4, v9, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    invoke-static {v4}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 142
    .line 143
    .line 144
    move-result-object v4

    .line 145
    invoke-virtual {v3, v4}, Lykp;->b(Ljava/util/Map;)V

    .line 146
    .line 147
    .line 148
    sget-object v4, Lykn;->a:Lykn;

    .line 149
    .line 150
    sget-object v5, Lyeo;->c:Lykm;

    .line 151
    .line 152
    const-class v9, Lyer;

    .line 153
    .line 154
    invoke-virtual {v4, v5, v9}, Lykn;->a(Lykm;Ljava/lang/Class;)V

    .line 155
    .line 156
    .line 157
    sget-object v5, Lykl;->a:Lykl;

    .line 158
    .line 159
    sget-object v10, Lyeo;->d:Lykb;

    .line 160
    .line 161
    invoke-virtual {v5, v10, v9}, Lykl;->b(Lykb;Ljava/lang/Class;)V

    .line 162
    .line 163
    .line 164
    sget-object v9, Lykc;->a:Lykc;

    .line 165
    .line 166
    sget-object v10, Lyeo;->b:Lydg;

    .line 167
    .line 168
    const/4 v11, 0x1

    .line 169
    invoke-virtual {v9, v10, v1, v11}, Lykc;->d(Lydg;IZ)V

    .line 170
    .line 171
    .line 172
    sget v1, Lyey;->e:I

    .line 173
    .line 174
    invoke-static {v1}, Lsxc;->i(I)Z

    .line 175
    .line 176
    .line 177
    move-result v10

    .line 178
    if-eqz v10, :cond_7

    .line 179
    .line 180
    sget-object v10, Lygn;->a:Lykv;

    .line 181
    .line 182
    invoke-virtual {v2, v10}, Lykr;->a(Lykv;)V

    .line 183
    .line 184
    .line 185
    sget-object v10, Lygn;->b:Lykv;

    .line 186
    .line 187
    invoke-virtual {v2, v10}, Lykr;->b(Lykv;)V

    .line 188
    .line 189
    .line 190
    sget-object v10, Lygn;->c:Lykv;

    .line 191
    .line 192
    invoke-virtual {v2, v10}, Lykr;->c(Lykv;)V

    .line 193
    .line 194
    .line 195
    sget-object v10, Lygn;->d:Lykv;

    .line 196
    .line 197
    invoke-virtual {v2, v10}, Lykr;->d(Lykv;)V

    .line 198
    .line 199
    .line 200
    sget-object v10, Lyey;->a:Lykz;

    .line 201
    .line 202
    invoke-virtual {v0, v10}, Lykq;->a(Lykz;)V

    .line 203
    .line 204
    .line 205
    new-instance v10, Ljava/util/HashMap;

    .line 206
    .line 207
    invoke-direct {v10}, Ljava/util/HashMap;-><init>()V

    .line 208
    .line 209
    .line 210
    const-string v12, "AES128_GCM"

    .line 211
    .line 212
    sget-object v13, Lyga;->a:Lyfa;

    .line 213
    .line 214
    invoke-interface {v10, v12, v13}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 215
    .line 216
    .line 217
    new-instance v12, Lymc;

    .line 218
    .line 219
    invoke-direct {v12, v6}, Lymc;-><init>([B)V

    .line 220
    .line 221
    .line 222
    invoke-virtual {v12}, Lymc;->e()V

    .line 223
    .line 224
    .line 225
    invoke-virtual {v12, v7}, Lymc;->f(I)V

    .line 226
    .line 227
    .line 228
    invoke-virtual {v12}, Lymc;->g()V

    .line 229
    .line 230
    .line 231
    sget-object v13, Lyez;->c:Lyez;

    .line 232
    .line 233
    iput-object v13, v12, Lymc;->a:Ljava/lang/Object;

    .line 234
    .line 235
    invoke-virtual {v12}, Lymc;->d()Lyfa;

    .line 236
    .line 237
    .line 238
    move-result-object v12

    .line 239
    const-string v14, "AES128_GCM_RAW"

    .line 240
    .line 241
    invoke-interface {v10, v14, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 242
    .line 243
    .line 244
    const-string v12, "AES256_GCM"

    .line 245
    .line 246
    sget-object v14, Lyga;->b:Lyfa;

    .line 247
    .line 248
    invoke-interface {v10, v12, v14}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 249
    .line 250
    .line 251
    new-instance v12, Lymc;

    .line 252
    .line 253
    invoke-direct {v12, v6}, Lymc;-><init>([B)V

    .line 254
    .line 255
    .line 256
    invoke-virtual {v12}, Lymc;->e()V

    .line 257
    .line 258
    .line 259
    invoke-virtual {v12, v8}, Lymc;->f(I)V

    .line 260
    .line 261
    .line 262
    invoke-virtual {v12}, Lymc;->g()V

    .line 263
    .line 264
    .line 265
    iput-object v13, v12, Lymc;->a:Ljava/lang/Object;

    .line 266
    .line 267
    invoke-virtual {v12}, Lymc;->d()Lyfa;

    .line 268
    .line 269
    .line 270
    move-result-object v12

    .line 271
    const-string v13, "AES256_GCM_RAW"

    .line 272
    .line 273
    invoke-interface {v10, v13, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 274
    .line 275
    .line 276
    invoke-static {v10}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 277
    .line 278
    .line 279
    move-result-object v10

    .line 280
    invoke-virtual {v3, v10}, Lykp;->b(Ljava/util/Map;)V

    .line 281
    .line 282
    .line 283
    sget-object v10, Lyey;->c:Lykm;

    .line 284
    .line 285
    const-class v12, Lyfa;

    .line 286
    .line 287
    invoke-virtual {v4, v10, v12}, Lykn;->a(Lykm;Ljava/lang/Class;)V

    .line 288
    .line 289
    .line 290
    sget-object v10, Lyey;->d:Lykb;

    .line 291
    .line 292
    invoke-virtual {v5, v10, v12}, Lykl;->b(Lykb;Ljava/lang/Class;)V

    .line 293
    .line 294
    .line 295
    sget-object v10, Lyey;->b:Lydg;

    .line 296
    .line 297
    invoke-virtual {v9, v10, v1, v11}, Lykc;->d(Lydg;IZ)V

    .line 298
    .line 299
    .line 300
    invoke-static {}, Lyhf;->a()Z

    .line 301
    .line 302
    .line 303
    move-result v1

    .line 304
    if-nez v1, :cond_0

    .line 305
    .line 306
    sget-object v1, Lyet;->a:Lykz;

    .line 307
    .line 308
    invoke-static {v11}, Lsxc;->i(I)Z

    .line 309
    .line 310
    .line 311
    move-result v1

    .line 312
    if-eqz v1, :cond_6

    .line 313
    .line 314
    sget-object v1, Lygk;->a:Lykv;

    .line 315
    .line 316
    invoke-virtual {v2, v1}, Lykr;->a(Lykv;)V

    .line 317
    .line 318
    .line 319
    sget-object v1, Lygk;->b:Lykv;

    .line 320
    .line 321
    invoke-virtual {v2, v1}, Lykr;->b(Lykv;)V

    .line 322
    .line 323
    .line 324
    sget-object v1, Lygk;->c:Lykv;

    .line 325
    .line 326
    invoke-virtual {v2, v1}, Lykr;->c(Lykv;)V

    .line 327
    .line 328
    .line 329
    sget-object v1, Lygk;->d:Lykv;

    .line 330
    .line 331
    invoke-virtual {v2, v1}, Lykr;->d(Lykv;)V

    .line 332
    .line 333
    .line 334
    sget-object v1, Lyet;->a:Lykz;

    .line 335
    .line 336
    invoke-virtual {v0, v1}, Lykq;->a(Lykz;)V

    .line 337
    .line 338
    .line 339
    new-instance v1, Ljava/util/HashMap;

    .line 340
    .line 341
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 342
    .line 343
    .line 344
    const-string v10, "AES128_EAX"

    .line 345
    .line 346
    sget-object v12, Lyga;->c:Lyev;

    .line 347
    .line 348
    invoke-interface {v1, v10, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 349
    .line 350
    .line 351
    new-instance v10, Lymc;

    .line 352
    .line 353
    invoke-direct {v10, v6, v6}, Lymc;-><init>([B[B)V

    .line 354
    .line 355
    .line 356
    invoke-virtual {v10, v7}, Lymc;->i(I)V

    .line 357
    .line 358
    .line 359
    invoke-virtual {v10, v7}, Lymc;->j(I)V

    .line 360
    .line 361
    .line 362
    invoke-virtual {v10}, Lymc;->k()V

    .line 363
    .line 364
    .line 365
    sget-object v12, Lyeu;->c:Lyeu;

    .line 366
    .line 367
    iput-object v12, v10, Lymc;->a:Ljava/lang/Object;

    .line 368
    .line 369
    invoke-virtual {v10}, Lymc;->h()Lyev;

    .line 370
    .line 371
    .line 372
    move-result-object v10

    .line 373
    const-string v13, "AES128_EAX_RAW"

    .line 374
    .line 375
    invoke-interface {v1, v13, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 376
    .line 377
    .line 378
    const-string v10, "AES256_EAX"

    .line 379
    .line 380
    sget-object v13, Lyga;->d:Lyev;

    .line 381
    .line 382
    invoke-interface {v1, v10, v13}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 383
    .line 384
    .line 385
    new-instance v10, Lymc;

    .line 386
    .line 387
    invoke-direct {v10, v6, v6}, Lymc;-><init>([B[B)V

    .line 388
    .line 389
    .line 390
    invoke-virtual {v10, v7}, Lymc;->i(I)V

    .line 391
    .line 392
    .line 393
    invoke-virtual {v10, v8}, Lymc;->j(I)V

    .line 394
    .line 395
    .line 396
    invoke-virtual {v10}, Lymc;->k()V

    .line 397
    .line 398
    .line 399
    iput-object v12, v10, Lymc;->a:Ljava/lang/Object;

    .line 400
    .line 401
    invoke-virtual {v10}, Lymc;->h()Lyev;

    .line 402
    .line 403
    .line 404
    move-result-object v10

    .line 405
    const-string v12, "AES256_EAX_RAW"

    .line 406
    .line 407
    invoke-interface {v1, v12, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 408
    .line 409
    .line 410
    invoke-static {v1}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 411
    .line 412
    .line 413
    move-result-object v1

    .line 414
    invoke-virtual {v3, v1}, Lykp;->b(Ljava/util/Map;)V

    .line 415
    .line 416
    .line 417
    sget-object v1, Lyet;->c:Lykb;

    .line 418
    .line 419
    const-class v10, Lyev;

    .line 420
    .line 421
    invoke-virtual {v5, v1, v10}, Lykl;->b(Lykb;Ljava/lang/Class;)V

    .line 422
    .line 423
    .line 424
    sget-object v1, Lyet;->b:Lydg;

    .line 425
    .line 426
    invoke-virtual {v9, v1, v11}, Lykc;->c(Lydg;Z)V

    .line 427
    .line 428
    .line 429
    sget-object v1, Lyfc;->a:Lykz;

    .line 430
    .line 431
    invoke-static {v11}, Lsxc;->i(I)Z

    .line 432
    .line 433
    .line 434
    move-result v1

    .line 435
    if-eqz v1, :cond_5

    .line 436
    .line 437
    sget-object v1, Lygp;->a:Lykv;

    .line 438
    .line 439
    invoke-virtual {v2, v1}, Lykr;->a(Lykv;)V

    .line 440
    .line 441
    .line 442
    sget-object v1, Lygp;->b:Lykv;

    .line 443
    .line 444
    invoke-virtual {v2, v1}, Lykr;->b(Lykv;)V

    .line 445
    .line 446
    .line 447
    sget-object v1, Lygp;->c:Lykv;

    .line 448
    .line 449
    invoke-virtual {v2, v1}, Lykr;->c(Lykv;)V

    .line 450
    .line 451
    .line 452
    sget-object v1, Lygp;->d:Lykv;

    .line 453
    .line 454
    invoke-virtual {v2, v1}, Lykr;->d(Lykv;)V

    .line 455
    .line 456
    .line 457
    new-instance v1, Ljava/util/HashMap;

    .line 458
    .line 459
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 460
    .line 461
    .line 462
    new-instance v10, Laaqm;

    .line 463
    .line 464
    invoke-direct {v10, v6, v6, v6}, Laaqm;-><init>([B[B[B)V

    .line 465
    .line 466
    .line 467
    invoke-virtual {v10, v7}, Laaqm;->f(I)V

    .line 468
    .line 469
    .line 470
    sget-object v12, Lyfd;->a:Lyfd;

    .line 471
    .line 472
    iput-object v12, v10, Laaqm;->a:Ljava/lang/Object;

    .line 473
    .line 474
    invoke-virtual {v10}, Laaqm;->e()Lyfe;

    .line 475
    .line 476
    .line 477
    move-result-object v10

    .line 478
    const-string v13, "AES128_GCM_SIV"

    .line 479
    .line 480
    invoke-interface {v1, v13, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 481
    .line 482
    .line 483
    new-instance v10, Laaqm;

    .line 484
    .line 485
    invoke-direct {v10, v6, v6, v6}, Laaqm;-><init>([B[B[B)V

    .line 486
    .line 487
    .line 488
    invoke-virtual {v10, v7}, Laaqm;->f(I)V

    .line 489
    .line 490
    .line 491
    sget-object v7, Lyfd;->c:Lyfd;

    .line 492
    .line 493
    iput-object v7, v10, Laaqm;->a:Ljava/lang/Object;

    .line 494
    .line 495
    invoke-virtual {v10}, Laaqm;->e()Lyfe;

    .line 496
    .line 497
    .line 498
    move-result-object v10

    .line 499
    const-string v13, "AES128_GCM_SIV_RAW"

    .line 500
    .line 501
    invoke-interface {v1, v13, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 502
    .line 503
    .line 504
    new-instance v10, Laaqm;

    .line 505
    .line 506
    invoke-direct {v10, v6, v6, v6}, Laaqm;-><init>([B[B[B)V

    .line 507
    .line 508
    .line 509
    invoke-virtual {v10, v8}, Laaqm;->f(I)V

    .line 510
    .line 511
    .line 512
    iput-object v12, v10, Laaqm;->a:Ljava/lang/Object;

    .line 513
    .line 514
    invoke-virtual {v10}, Laaqm;->e()Lyfe;

    .line 515
    .line 516
    .line 517
    move-result-object v10

    .line 518
    const-string v12, "AES256_GCM_SIV"

    .line 519
    .line 520
    invoke-interface {v1, v12, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 521
    .line 522
    .line 523
    new-instance v10, Laaqm;

    .line 524
    .line 525
    invoke-direct {v10, v6, v6, v6}, Laaqm;-><init>([B[B[B)V

    .line 526
    .line 527
    .line 528
    invoke-virtual {v10, v8}, Laaqm;->f(I)V

    .line 529
    .line 530
    .line 531
    iput-object v7, v10, Laaqm;->a:Ljava/lang/Object;

    .line 532
    .line 533
    invoke-virtual {v10}, Laaqm;->e()Lyfe;

    .line 534
    .line 535
    .line 536
    move-result-object v6

    .line 537
    const-string v7, "AES256_GCM_SIV_RAW"

    .line 538
    .line 539
    invoke-interface {v1, v7, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 540
    .line 541
    .line 542
    invoke-static {v1}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 543
    .line 544
    .line 545
    move-result-object v1

    .line 546
    invoke-virtual {v3, v1}, Lykp;->b(Ljava/util/Map;)V

    .line 547
    .line 548
    .line 549
    sget-object v1, Lyfc;->c:Lykm;

    .line 550
    .line 551
    const-class v6, Lyfe;

    .line 552
    .line 553
    invoke-virtual {v4, v1, v6}, Lykn;->a(Lykm;Ljava/lang/Class;)V

    .line 554
    .line 555
    .line 556
    sget-object v1, Lyfc;->b:Lykb;

    .line 557
    .line 558
    invoke-virtual {v5, v1, v6}, Lykl;->b(Lykb;Ljava/lang/Class;)V

    .line 559
    .line 560
    .line 561
    sget-object v1, Lyfc;->a:Lykz;

    .line 562
    .line 563
    invoke-virtual {v0, v1}, Lykq;->a(Lykz;)V

    .line 564
    .line 565
    .line 566
    sget-object v1, Lyfc;->d:Lydg;

    .line 567
    .line 568
    invoke-virtual {v9, v1, v11}, Lykc;->c(Lydg;Z)V

    .line 569
    .line 570
    .line 571
    sget-object v1, Lyfg;->a:Lykz;

    .line 572
    .line 573
    invoke-static {v11}, Lsxc;->i(I)Z

    .line 574
    .line 575
    .line 576
    move-result v1

    .line 577
    if-eqz v1, :cond_4

    .line 578
    .line 579
    sget-object v1, Lygr;->a:Lykv;

    .line 580
    .line 581
    invoke-virtual {v2, v1}, Lykr;->a(Lykv;)V

    .line 582
    .line 583
    .line 584
    sget-object v1, Lygr;->b:Lykv;

    .line 585
    .line 586
    invoke-virtual {v2, v1}, Lykr;->b(Lykv;)V

    .line 587
    .line 588
    .line 589
    sget-object v1, Lygr;->c:Lykv;

    .line 590
    .line 591
    invoke-virtual {v2, v1}, Lykr;->c(Lykv;)V

    .line 592
    .line 593
    .line 594
    sget-object v1, Lygr;->d:Lykv;

    .line 595
    .line 596
    invoke-virtual {v2, v1}, Lykr;->d(Lykv;)V

    .line 597
    .line 598
    .line 599
    sget-object v1, Lyfg;->a:Lykz;

    .line 600
    .line 601
    invoke-virtual {v0, v1}, Lykq;->a(Lykz;)V

    .line 602
    .line 603
    .line 604
    sget-object v1, Lyfg;->b:Lykb;

    .line 605
    .line 606
    const-class v6, Lyfi;

    .line 607
    .line 608
    invoke-virtual {v5, v1, v6}, Lykl;->b(Lykb;Ljava/lang/Class;)V

    .line 609
    .line 610
    .line 611
    new-instance v1, Ljava/util/HashMap;

    .line 612
    .line 613
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 614
    .line 615
    .line 616
    sget-object v6, Lyfh;->a:Lyfh;

    .line 617
    .line 618
    new-instance v7, Lyfi;

    .line 619
    .line 620
    invoke-direct {v7, v6}, Lyfi;-><init>(Lyfh;)V

    .line 621
    .line 622
    .line 623
    const-string v6, "CHACHA20_POLY1305"

    .line 624
    .line 625
    invoke-interface {v1, v6, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 626
    .line 627
    .line 628
    sget-object v6, Lyfh;->c:Lyfh;

    .line 629
    .line 630
    new-instance v7, Lyfi;

    .line 631
    .line 632
    invoke-direct {v7, v6}, Lyfi;-><init>(Lyfh;)V

    .line 633
    .line 634
    .line 635
    const-string v6, "CHACHA20_POLY1305_RAW"

    .line 636
    .line 637
    invoke-interface {v1, v6, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 638
    .line 639
    .line 640
    invoke-static {v1}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 641
    .line 642
    .line 643
    move-result-object v1

    .line 644
    invoke-virtual {v3, v1}, Lykp;->b(Ljava/util/Map;)V

    .line 645
    .line 646
    .line 647
    sget-object v1, Lyfg;->c:Lydg;

    .line 648
    .line 649
    invoke-virtual {v9, v1, v11}, Lykc;->c(Lydg;Z)V

    .line 650
    .line 651
    .line 652
    sget-object v1, Lyfj;->a:Lykz;

    .line 653
    .line 654
    invoke-static {v11}, Lsxc;->i(I)Z

    .line 655
    .line 656
    .line 657
    move-result v1

    .line 658
    if-eqz v1, :cond_3

    .line 659
    .line 660
    sget-object v1, Lyfp;->a:Lykv;

    .line 661
    .line 662
    invoke-virtual {v2, v1}, Lykr;->a(Lykv;)V

    .line 663
    .line 664
    .line 665
    sget-object v1, Lyfp;->b:Lykv;

    .line 666
    .line 667
    invoke-virtual {v2, v1}, Lykr;->b(Lykv;)V

    .line 668
    .line 669
    .line 670
    sget-object v1, Lyfp;->c:Lykv;

    .line 671
    .line 672
    invoke-virtual {v2, v1}, Lykr;->c(Lykv;)V

    .line 673
    .line 674
    .line 675
    sget-object v1, Lyfp;->d:Lykv;

    .line 676
    .line 677
    invoke-virtual {v2, v1}, Lykr;->d(Lykv;)V

    .line 678
    .line 679
    .line 680
    sget-object v1, Lyfj;->a:Lykz;

    .line 681
    .line 682
    invoke-virtual {v0, v1}, Lykq;->a(Lykz;)V

    .line 683
    .line 684
    .line 685
    sget-object v1, Lyfj;->c:Lykb;

    .line 686
    .line 687
    const-class v6, Lyfo;

    .line 688
    .line 689
    invoke-virtual {v5, v1, v6}, Lykl;->b(Lykb;Ljava/lang/Class;)V

    .line 690
    .line 691
    .line 692
    sget-object v1, Lyfj;->b:Lydg;

    .line 693
    .line 694
    invoke-virtual {v9, v1, v11}, Lykc;->c(Lydg;Z)V

    .line 695
    .line 696
    .line 697
    sget-object v1, Lyfl;->a:Lydg;

    .line 698
    .line 699
    invoke-static {v11}, Lsxc;->i(I)Z

    .line 700
    .line 701
    .line 702
    move-result v1

    .line 703
    if-eqz v1, :cond_2

    .line 704
    .line 705
    sget-object v1, Lyfy;->a:Lykv;

    .line 706
    .line 707
    invoke-virtual {v2, v1}, Lykr;->a(Lykv;)V

    .line 708
    .line 709
    .line 710
    sget-object v1, Lyfy;->b:Lykv;

    .line 711
    .line 712
    invoke-virtual {v2, v1}, Lykr;->b(Lykv;)V

    .line 713
    .line 714
    .line 715
    sget-object v1, Lyfy;->c:Lykv;

    .line 716
    .line 717
    invoke-virtual {v2, v1}, Lykr;->c(Lykv;)V

    .line 718
    .line 719
    .line 720
    sget-object v1, Lyfy;->d:Lykv;

    .line 721
    .line 722
    invoke-virtual {v2, v1}, Lykr;->d(Lykv;)V

    .line 723
    .line 724
    .line 725
    sget-object v1, Lyfl;->b:Lykb;

    .line 726
    .line 727
    const-class v6, Lyft;

    .line 728
    .line 729
    invoke-virtual {v5, v1, v6}, Lykl;->b(Lykb;Ljava/lang/Class;)V

    .line 730
    .line 731
    .line 732
    sget-object v1, Lyfl;->c:Lykz;

    .line 733
    .line 734
    invoke-virtual {v0, v1}, Lykq;->a(Lykz;)V

    .line 735
    .line 736
    .line 737
    sget-object v1, Lyfl;->a:Lydg;

    .line 738
    .line 739
    invoke-virtual {v9, v1, v11}, Lykc;->c(Lydg;Z)V

    .line 740
    .line 741
    .line 742
    sget-object v1, Lygg;->a:Lykz;

    .line 743
    .line 744
    invoke-static {v11}, Lsxc;->i(I)Z

    .line 745
    .line 746
    .line 747
    move-result v1

    .line 748
    if-eqz v1, :cond_1

    .line 749
    .line 750
    sget-object v1, Lyhb;->a:Lykv;

    .line 751
    .line 752
    invoke-virtual {v2, v1}, Lykr;->a(Lykv;)V

    .line 753
    .line 754
    .line 755
    sget-object v1, Lyhb;->b:Lykv;

    .line 756
    .line 757
    invoke-virtual {v2, v1}, Lykr;->b(Lykv;)V

    .line 758
    .line 759
    .line 760
    sget-object v1, Lyhb;->c:Lykv;

    .line 761
    .line 762
    invoke-virtual {v2, v1}, Lykr;->c(Lykv;)V

    .line 763
    .line 764
    .line 765
    sget-object v1, Lyhb;->d:Lykv;

    .line 766
    .line 767
    invoke-virtual {v2, v1}, Lykr;->d(Lykv;)V

    .line 768
    .line 769
    .line 770
    sget-object v1, Lygg;->a:Lykz;

    .line 771
    .line 772
    invoke-virtual {v0, v1}, Lykq;->a(Lykz;)V

    .line 773
    .line 774
    .line 775
    new-instance v1, Ljava/util/HashMap;

    .line 776
    .line 777
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 778
    .line 779
    .line 780
    sget-object v6, Lygh;->a:Lygh;

    .line 781
    .line 782
    new-instance v7, Lygi;

    .line 783
    .line 784
    invoke-direct {v7, v6}, Lygi;-><init>(Lygh;)V

    .line 785
    .line 786
    .line 787
    const-string v6, "XCHACHA20_POLY1305"

    .line 788
    .line 789
    invoke-interface {v1, v6, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 790
    .line 791
    .line 792
    sget-object v6, Lygh;->c:Lygh;

    .line 793
    .line 794
    new-instance v7, Lygi;

    .line 795
    .line 796
    invoke-direct {v7, v6}, Lygi;-><init>(Lygh;)V

    .line 797
    .line 798
    .line 799
    const-string v6, "XCHACHA20_POLY1305_RAW"

    .line 800
    .line 801
    invoke-interface {v1, v6, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 802
    .line 803
    .line 804
    invoke-static {v1}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 805
    .line 806
    .line 807
    move-result-object v1

    .line 808
    invoke-virtual {v3, v1}, Lykp;->b(Ljava/util/Map;)V

    .line 809
    .line 810
    .line 811
    sget-object v1, Lygg;->d:Lykb;

    .line 812
    .line 813
    const-class v6, Lygi;

    .line 814
    .line 815
    invoke-virtual {v5, v1, v6}, Lykl;->b(Lykb;Ljava/lang/Class;)V

    .line 816
    .line 817
    .line 818
    sget-object v1, Lygg;->c:Lykm;

    .line 819
    .line 820
    invoke-virtual {v4, v1, v6}, Lykn;->a(Lykm;Ljava/lang/Class;)V

    .line 821
    .line 822
    .line 823
    sget-object v1, Lygg;->b:Lydg;

    .line 824
    .line 825
    invoke-virtual {v9, v1, v11}, Lykc;->c(Lydg;Z)V

    .line 826
    .line 827
    .line 828
    sget-object v1, Lyha;->a:Lykv;

    .line 829
    .line 830
    invoke-virtual {v2, v1}, Lykr;->a(Lykv;)V

    .line 831
    .line 832
    .line 833
    sget-object v1, Lyha;->b:Lykv;

    .line 834
    .line 835
    invoke-virtual {v2, v1}, Lykr;->b(Lykv;)V

    .line 836
    .line 837
    .line 838
    sget-object v1, Lyha;->c:Lykv;

    .line 839
    .line 840
    invoke-virtual {v2, v1}, Lykr;->c(Lykv;)V

    .line 841
    .line 842
    .line 843
    sget-object v1, Lyha;->d:Lykv;

    .line 844
    .line 845
    invoke-virtual {v2, v1}, Lykr;->d(Lykv;)V

    .line 846
    .line 847
    .line 848
    new-instance v1, Ljava/util/HashMap;

    .line 849
    .line 850
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 851
    .line 852
    .line 853
    const-string v2, "XAES_256_GCM_192_BIT_NONCE"

    .line 854
    .line 855
    sget-object v4, Lyga;->g:Lyge;

    .line 856
    .line 857
    invoke-interface {v1, v2, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 858
    .line 859
    .line 860
    const-string v2, "XAES_256_GCM_192_BIT_NONCE_NO_PREFIX"

    .line 861
    .line 862
    sget-object v4, Lyga;->h:Lyge;

    .line 863
    .line 864
    invoke-interface {v1, v2, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 865
    .line 866
    .line 867
    const-string v2, "XAES_256_GCM_160_BIT_NONCE_NO_PREFIX"

    .line 868
    .line 869
    sget-object v4, Lyga;->i:Lyge;

    .line 870
    .line 871
    invoke-interface {v1, v2, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 872
    .line 873
    .line 874
    const-string v2, "X_AES_GCM_8_BYTE_SALT_NO_PREFIX"

    .line 875
    .line 876
    sget-object v4, Lyga;->j:Lyge;

    .line 877
    .line 878
    invoke-interface {v1, v2, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 879
    .line 880
    .line 881
    invoke-static {v1}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 882
    .line 883
    .line 884
    move-result-object v1

    .line 885
    invoke-virtual {v3, v1}, Lykp;->b(Ljava/util/Map;)V

    .line 886
    .line 887
    .line 888
    sget-object v1, Lygc;->b:Lykz;

    .line 889
    .line 890
    invoke-virtual {v0, v1}, Lykq;->a(Lykz;)V

    .line 891
    .line 892
    .line 893
    sget-object v0, Lygc;->a:Lykb;

    .line 894
    .line 895
    const-class v1, Lyge;

    .line 896
    .line 897
    invoke-virtual {v5, v0, v1}, Lykl;->b(Lykb;Ljava/lang/Class;)V

    .line 898
    .line 899
    .line 900
    :cond_0
    return-void

    .line 901
    :cond_1
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 902
    .line 903
    const-string v1, "Registering XChaCha20Poly1305 is not supported in FIPS mode"

    .line 904
    .line 905
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 906
    .line 907
    .line 908
    throw v0

    .line 909
    :cond_2
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 910
    .line 911
    const-string v1, "Registering KMS Envelope AEAD is not supported in FIPS mode"

    .line 912
    .line 913
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 914
    .line 915
    .line 916
    throw v0

    .line 917
    :cond_3
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 918
    .line 919
    const-string v1, "Registering KMS AEAD is not supported in FIPS mode"

    .line 920
    .line 921
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 922
    .line 923
    .line 924
    throw v0

    .line 925
    :cond_4
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 926
    .line 927
    const-string v1, "Registering ChaCha20Poly1305 is not supported in FIPS mode"

    .line 928
    .line 929
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 930
    .line 931
    .line 932
    throw v0

    .line 933
    :cond_5
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 934
    .line 935
    const-string v1, "Registering AES GCM SIV is not supported in FIPS mode"

    .line 936
    .line 937
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 938
    .line 939
    .line 940
    throw v0

    .line 941
    :cond_6
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 942
    .line 943
    const-string v1, "Registering AES EAX is not supported in FIPS mode"

    .line 944
    .line 945
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 946
    .line 947
    .line 948
    throw v0

    .line 949
    :cond_7
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 950
    .line 951
    const-string v1, "Can not use AES-GCM in FIPS-mode, as BoringCrypto module is not available."

    .line 952
    .line 953
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 954
    .line 955
    .line 956
    throw v0

    .line 957
    :cond_8
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 958
    .line 959
    const-string v1, "Can not use AES-CTR-HMAC in FIPS-mode, as BoringCrypto module is not available."

    .line 960
    .line 961
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 962
    .line 963
    .line 964
    throw v0
.end method
