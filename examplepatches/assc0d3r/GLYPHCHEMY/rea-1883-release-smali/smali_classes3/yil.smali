.class public final Lyil;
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
    invoke-static {}, Lyil;->a()V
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
    .locals 16

    .line 1
    sget-object v0, Lykq;->a:Lykq;

    .line 2
    .line 3
    sget-object v1, Lyin;->a:Lyin;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lykq;->b(Lylc;)V

    .line 6
    .line 7
    .line 8
    sget-object v1, Lyin;->b:Lykz;

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Lykq;->a(Lykz;)V

    .line 11
    .line 12
    .line 13
    sget-object v1, Lyio;->a:Lyio;

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Lykq;->b(Lylc;)V

    .line 16
    .line 17
    .line 18
    sget-object v1, Lyio;->b:Lykz;

    .line 19
    .line 20
    invoke-virtual {v0, v1}, Lykq;->a(Lykz;)V

    .line 21
    .line 22
    .line 23
    invoke-static {}, Lyek;->a()V

    .line 24
    .line 25
    .line 26
    invoke-static {}, Lyhk;->a()V

    .line 27
    .line 28
    .line 29
    invoke-static {}, Lyhf;->a()Z

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    if-nez v1, :cond_0

    .line 34
    .line 35
    sget-object v1, Lyhr;->a:Lykz;

    .line 36
    .line 37
    const/4 v1, 0x1

    .line 38
    invoke-static {v1}, Lsxc;->i(I)Z

    .line 39
    .line 40
    .line 41
    move-result v2

    .line 42
    if-eqz v2, :cond_2

    .line 43
    .line 44
    sget-object v2, Lyix;->a:Lykv;

    .line 45
    .line 46
    sget-object v2, Lykr;->a:Lykr;

    .line 47
    .line 48
    sget-object v3, Lyix;->a:Lykv;

    .line 49
    .line 50
    invoke-virtual {v2, v3}, Lykr;->a(Lykv;)V

    .line 51
    .line 52
    .line 53
    sget-object v3, Lyix;->b:Lykv;

    .line 54
    .line 55
    invoke-virtual {v2, v3}, Lykr;->b(Lykv;)V

    .line 56
    .line 57
    .line 58
    sget-object v3, Lyix;->c:Lykv;

    .line 59
    .line 60
    invoke-virtual {v2, v3}, Lykr;->c(Lykv;)V

    .line 61
    .line 62
    .line 63
    sget-object v3, Lyix;->e:Lykv;

    .line 64
    .line 65
    invoke-virtual {v2, v3}, Lykr;->d(Lykv;)V

    .line 66
    .line 67
    .line 68
    sget-object v3, Lyix;->d:Lykv;

    .line 69
    .line 70
    invoke-virtual {v2, v3}, Lykr;->c(Lykv;)V

    .line 71
    .line 72
    .line 73
    sget-object v3, Lyix;->f:Lykv;

    .line 74
    .line 75
    invoke-virtual {v2, v3}, Lykr;->d(Lykv;)V

    .line 76
    .line 77
    .line 78
    sget-object v3, Lykp;->a:Lykp;

    .line 79
    .line 80
    new-instance v4, Ljava/util/HashMap;

    .line 81
    .line 82
    invoke-direct {v4}, Ljava/util/HashMap;-><init>()V

    .line 83
    .line 84
    .line 85
    sget-object v5, Lyhw;->a:Ljava/util/Set;

    .line 86
    .line 87
    new-instance v5, Laalg;

    .line 88
    .line 89
    const/4 v6, 0x0

    .line 90
    invoke-direct {v5, v6}, Laalg;-><init>([B)V

    .line 91
    .line 92
    .line 93
    sget-object v7, Lyhs;->a:Lyhs;

    .line 94
    .line 95
    iput-object v7, v5, Laalg;->c:Ljava/lang/Object;

    .line 96
    .line 97
    sget-object v8, Lyht;->c:Lyht;

    .line 98
    .line 99
    iput-object v8, v5, Laalg;->a:Ljava/lang/Object;

    .line 100
    .line 101
    sget-object v9, Lyhu;->b:Lyhu;

    .line 102
    .line 103
    iput-object v9, v5, Laalg;->e:Ljava/lang/Object;

    .line 104
    .line 105
    sget-object v10, Lyhv;->a:Lyhv;

    .line 106
    .line 107
    iput-object v10, v5, Laalg;->f:Ljava/lang/Object;

    .line 108
    .line 109
    new-instance v11, Lymc;

    .line 110
    .line 111
    invoke-direct {v11, v6}, Lymc;-><init>([B)V

    .line 112
    .line 113
    .line 114
    invoke-virtual {v11}, Lymc;->e()V

    .line 115
    .line 116
    .line 117
    const/16 v12, 0x10

    .line 118
    .line 119
    invoke-virtual {v11, v12}, Lymc;->f(I)V

    .line 120
    .line 121
    .line 122
    invoke-virtual {v11}, Lymc;->g()V

    .line 123
    .line 124
    .line 125
    sget-object v13, Lyez;->c:Lyez;

    .line 126
    .line 127
    iput-object v13, v11, Lymc;->a:Ljava/lang/Object;

    .line 128
    .line 129
    invoke-virtual {v11}, Lymc;->d()Lyfa;

    .line 130
    .line 131
    .line 132
    move-result-object v11

    .line 133
    invoke-virtual {v5, v11}, Laalg;->b(Lyds;)V

    .line 134
    .line 135
    .line 136
    invoke-virtual {v5}, Laalg;->a()Lyhw;

    .line 137
    .line 138
    .line 139
    move-result-object v5

    .line 140
    const-string v11, "ECIES_P256_HKDF_HMAC_SHA256_AES128_GCM"

    .line 141
    .line 142
    invoke-interface {v4, v11, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 143
    .line 144
    .line 145
    new-instance v5, Laalg;

    .line 146
    .line 147
    invoke-direct {v5, v6}, Laalg;-><init>([B)V

    .line 148
    .line 149
    .line 150
    iput-object v7, v5, Laalg;->c:Ljava/lang/Object;

    .line 151
    .line 152
    iput-object v8, v5, Laalg;->a:Ljava/lang/Object;

    .line 153
    .line 154
    iput-object v9, v5, Laalg;->e:Ljava/lang/Object;

    .line 155
    .line 156
    sget-object v11, Lyhv;->c:Lyhv;

    .line 157
    .line 158
    iput-object v11, v5, Laalg;->f:Ljava/lang/Object;

    .line 159
    .line 160
    new-instance v14, Lymc;

    .line 161
    .line 162
    invoke-direct {v14, v6}, Lymc;-><init>([B)V

    .line 163
    .line 164
    .line 165
    invoke-virtual {v14}, Lymc;->e()V

    .line 166
    .line 167
    .line 168
    invoke-virtual {v14, v12}, Lymc;->f(I)V

    .line 169
    .line 170
    .line 171
    invoke-virtual {v14}, Lymc;->g()V

    .line 172
    .line 173
    .line 174
    iput-object v13, v14, Lymc;->a:Ljava/lang/Object;

    .line 175
    .line 176
    invoke-virtual {v14}, Lymc;->d()Lyfa;

    .line 177
    .line 178
    .line 179
    move-result-object v14

    .line 180
    invoke-virtual {v5, v14}, Laalg;->b(Lyds;)V

    .line 181
    .line 182
    .line 183
    invoke-virtual {v5}, Laalg;->a()Lyhw;

    .line 184
    .line 185
    .line 186
    move-result-object v5

    .line 187
    const-string v14, "ECIES_P256_HKDF_HMAC_SHA256_AES128_GCM_RAW"

    .line 188
    .line 189
    invoke-interface {v4, v14, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    new-instance v5, Laalg;

    .line 193
    .line 194
    invoke-direct {v5, v6}, Laalg;-><init>([B)V

    .line 195
    .line 196
    .line 197
    iput-object v7, v5, Laalg;->c:Ljava/lang/Object;

    .line 198
    .line 199
    iput-object v8, v5, Laalg;->a:Ljava/lang/Object;

    .line 200
    .line 201
    sget-object v14, Lyhu;->a:Lyhu;

    .line 202
    .line 203
    iput-object v14, v5, Laalg;->e:Ljava/lang/Object;

    .line 204
    .line 205
    iput-object v10, v5, Laalg;->f:Ljava/lang/Object;

    .line 206
    .line 207
    new-instance v15, Lymc;

    .line 208
    .line 209
    invoke-direct {v15, v6}, Lymc;-><init>([B)V

    .line 210
    .line 211
    .line 212
    invoke-virtual {v15}, Lymc;->e()V

    .line 213
    .line 214
    .line 215
    invoke-virtual {v15, v12}, Lymc;->f(I)V

    .line 216
    .line 217
    .line 218
    invoke-virtual {v15}, Lymc;->g()V

    .line 219
    .line 220
    .line 221
    iput-object v13, v15, Lymc;->a:Ljava/lang/Object;

    .line 222
    .line 223
    invoke-virtual {v15}, Lymc;->d()Lyfa;

    .line 224
    .line 225
    .line 226
    move-result-object v15

    .line 227
    invoke-virtual {v5, v15}, Laalg;->b(Lyds;)V

    .line 228
    .line 229
    .line 230
    invoke-virtual {v5}, Laalg;->a()Lyhw;

    .line 231
    .line 232
    .line 233
    move-result-object v5

    .line 234
    const-string v15, "ECIES_P256_COMPRESSED_HKDF_HMAC_SHA256_AES128_GCM"

    .line 235
    .line 236
    invoke-interface {v4, v15, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 237
    .line 238
    .line 239
    new-instance v5, Laalg;

    .line 240
    .line 241
    invoke-direct {v5, v6}, Laalg;-><init>([B)V

    .line 242
    .line 243
    .line 244
    iput-object v7, v5, Laalg;->c:Ljava/lang/Object;

    .line 245
    .line 246
    iput-object v8, v5, Laalg;->a:Ljava/lang/Object;

    .line 247
    .line 248
    iput-object v14, v5, Laalg;->e:Ljava/lang/Object;

    .line 249
    .line 250
    iput-object v11, v5, Laalg;->f:Ljava/lang/Object;

    .line 251
    .line 252
    new-instance v15, Lymc;

    .line 253
    .line 254
    invoke-direct {v15, v6}, Lymc;-><init>([B)V

    .line 255
    .line 256
    .line 257
    invoke-virtual {v15}, Lymc;->e()V

    .line 258
    .line 259
    .line 260
    invoke-virtual {v15, v12}, Lymc;->f(I)V

    .line 261
    .line 262
    .line 263
    invoke-virtual {v15}, Lymc;->g()V

    .line 264
    .line 265
    .line 266
    iput-object v13, v15, Lymc;->a:Ljava/lang/Object;

    .line 267
    .line 268
    invoke-virtual {v15}, Lymc;->d()Lyfa;

    .line 269
    .line 270
    .line 271
    move-result-object v15

    .line 272
    invoke-virtual {v5, v15}, Laalg;->b(Lyds;)V

    .line 273
    .line 274
    .line 275
    invoke-virtual {v5}, Laalg;->a()Lyhw;

    .line 276
    .line 277
    .line 278
    move-result-object v5

    .line 279
    const-string v15, "ECIES_P256_COMPRESSED_HKDF_HMAC_SHA256_AES128_GCM_RAW"

    .line 280
    .line 281
    invoke-interface {v4, v15, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 282
    .line 283
    .line 284
    new-instance v5, Laalg;

    .line 285
    .line 286
    invoke-direct {v5, v6}, Laalg;-><init>([B)V

    .line 287
    .line 288
    .line 289
    iput-object v7, v5, Laalg;->c:Ljava/lang/Object;

    .line 290
    .line 291
    iput-object v8, v5, Laalg;->a:Ljava/lang/Object;

    .line 292
    .line 293
    iput-object v14, v5, Laalg;->e:Ljava/lang/Object;

    .line 294
    .line 295
    iput-object v11, v5, Laalg;->f:Ljava/lang/Object;

    .line 296
    .line 297
    new-instance v15, Lymc;

    .line 298
    .line 299
    invoke-direct {v15, v6}, Lymc;-><init>([B)V

    .line 300
    .line 301
    .line 302
    invoke-virtual {v15}, Lymc;->e()V

    .line 303
    .line 304
    .line 305
    invoke-virtual {v15, v12}, Lymc;->f(I)V

    .line 306
    .line 307
    .line 308
    invoke-virtual {v15}, Lymc;->g()V

    .line 309
    .line 310
    .line 311
    iput-object v13, v15, Lymc;->a:Ljava/lang/Object;

    .line 312
    .line 313
    invoke-virtual {v15}, Lymc;->d()Lyfa;

    .line 314
    .line 315
    .line 316
    move-result-object v13

    .line 317
    invoke-virtual {v5, v13}, Laalg;->b(Lyds;)V

    .line 318
    .line 319
    .line 320
    invoke-virtual {v5}, Laalg;->a()Lyhw;

    .line 321
    .line 322
    .line 323
    move-result-object v5

    .line 324
    const-string v13, "ECIES_P256_HKDF_HMAC_SHA256_AES128_GCM_COMPRESSED_WITHOUT_PREFIX"

    .line 325
    .line 326
    invoke-interface {v4, v13, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 327
    .line 328
    .line 329
    new-instance v5, Laalg;

    .line 330
    .line 331
    invoke-direct {v5, v6}, Laalg;-><init>([B)V

    .line 332
    .line 333
    .line 334
    iput-object v7, v5, Laalg;->c:Ljava/lang/Object;

    .line 335
    .line 336
    iput-object v8, v5, Laalg;->a:Ljava/lang/Object;

    .line 337
    .line 338
    iput-object v9, v5, Laalg;->e:Ljava/lang/Object;

    .line 339
    .line 340
    iput-object v10, v5, Laalg;->f:Ljava/lang/Object;

    .line 341
    .line 342
    new-instance v13, Laalg;

    .line 343
    .line 344
    invoke-direct {v13, v6, v6}, Laalg;-><init>([B[B)V

    .line 345
    .line 346
    .line 347
    invoke-virtual {v13, v12}, Laalg;->d(I)V

    .line 348
    .line 349
    .line 350
    const/16 v15, 0x20

    .line 351
    .line 352
    invoke-virtual {v13, v15}, Laalg;->e(I)V

    .line 353
    .line 354
    .line 355
    invoke-virtual {v13, v12}, Laalg;->g(I)V

    .line 356
    .line 357
    .line 358
    invoke-virtual {v13, v12}, Laalg;->f(I)V

    .line 359
    .line 360
    .line 361
    sget-object v1, Lyep;->c:Lyep;

    .line 362
    .line 363
    iput-object v1, v13, Laalg;->d:Ljava/lang/Object;

    .line 364
    .line 365
    sget-object v15, Lyeq;->c:Lyeq;

    .line 366
    .line 367
    iput-object v15, v13, Laalg;->c:Ljava/lang/Object;

    .line 368
    .line 369
    invoke-virtual {v13}, Laalg;->c()Lyer;

    .line 370
    .line 371
    .line 372
    move-result-object v13

    .line 373
    invoke-virtual {v5, v13}, Laalg;->b(Lyds;)V

    .line 374
    .line 375
    .line 376
    invoke-virtual {v5}, Laalg;->a()Lyhw;

    .line 377
    .line 378
    .line 379
    move-result-object v5

    .line 380
    const-string v13, "ECIES_P256_HKDF_HMAC_SHA256_AES128_CTR_HMAC_SHA256"

    .line 381
    .line 382
    invoke-interface {v4, v13, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 383
    .line 384
    .line 385
    new-instance v5, Laalg;

    .line 386
    .line 387
    invoke-direct {v5, v6}, Laalg;-><init>([B)V

    .line 388
    .line 389
    .line 390
    iput-object v7, v5, Laalg;->c:Ljava/lang/Object;

    .line 391
    .line 392
    iput-object v8, v5, Laalg;->a:Ljava/lang/Object;

    .line 393
    .line 394
    iput-object v9, v5, Laalg;->e:Ljava/lang/Object;

    .line 395
    .line 396
    iput-object v11, v5, Laalg;->f:Ljava/lang/Object;

    .line 397
    .line 398
    new-instance v9, Laalg;

    .line 399
    .line 400
    invoke-direct {v9, v6, v6}, Laalg;-><init>([B[B)V

    .line 401
    .line 402
    .line 403
    invoke-virtual {v9, v12}, Laalg;->d(I)V

    .line 404
    .line 405
    .line 406
    const/16 v13, 0x20

    .line 407
    .line 408
    invoke-virtual {v9, v13}, Laalg;->e(I)V

    .line 409
    .line 410
    .line 411
    invoke-virtual {v9, v12}, Laalg;->g(I)V

    .line 412
    .line 413
    .line 414
    invoke-virtual {v9, v12}, Laalg;->f(I)V

    .line 415
    .line 416
    .line 417
    iput-object v1, v9, Laalg;->d:Ljava/lang/Object;

    .line 418
    .line 419
    iput-object v15, v9, Laalg;->c:Ljava/lang/Object;

    .line 420
    .line 421
    invoke-virtual {v9}, Laalg;->c()Lyer;

    .line 422
    .line 423
    .line 424
    move-result-object v9

    .line 425
    invoke-virtual {v5, v9}, Laalg;->b(Lyds;)V

    .line 426
    .line 427
    .line 428
    invoke-virtual {v5}, Laalg;->a()Lyhw;

    .line 429
    .line 430
    .line 431
    move-result-object v5

    .line 432
    const-string v9, "ECIES_P256_HKDF_HMAC_SHA256_AES128_CTR_HMAC_SHA256_RAW"

    .line 433
    .line 434
    invoke-interface {v4, v9, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 435
    .line 436
    .line 437
    new-instance v5, Laalg;

    .line 438
    .line 439
    invoke-direct {v5, v6}, Laalg;-><init>([B)V

    .line 440
    .line 441
    .line 442
    iput-object v7, v5, Laalg;->c:Ljava/lang/Object;

    .line 443
    .line 444
    iput-object v8, v5, Laalg;->a:Ljava/lang/Object;

    .line 445
    .line 446
    iput-object v14, v5, Laalg;->e:Ljava/lang/Object;

    .line 447
    .line 448
    iput-object v10, v5, Laalg;->f:Ljava/lang/Object;

    .line 449
    .line 450
    new-instance v9, Laalg;

    .line 451
    .line 452
    invoke-direct {v9, v6, v6}, Laalg;-><init>([B[B)V

    .line 453
    .line 454
    .line 455
    invoke-virtual {v9, v12}, Laalg;->d(I)V

    .line 456
    .line 457
    .line 458
    const/16 v13, 0x20

    .line 459
    .line 460
    invoke-virtual {v9, v13}, Laalg;->e(I)V

    .line 461
    .line 462
    .line 463
    invoke-virtual {v9, v12}, Laalg;->g(I)V

    .line 464
    .line 465
    .line 466
    invoke-virtual {v9, v12}, Laalg;->f(I)V

    .line 467
    .line 468
    .line 469
    iput-object v1, v9, Laalg;->d:Ljava/lang/Object;

    .line 470
    .line 471
    iput-object v15, v9, Laalg;->c:Ljava/lang/Object;

    .line 472
    .line 473
    invoke-virtual {v9}, Laalg;->c()Lyer;

    .line 474
    .line 475
    .line 476
    move-result-object v9

    .line 477
    invoke-virtual {v5, v9}, Laalg;->b(Lyds;)V

    .line 478
    .line 479
    .line 480
    invoke-virtual {v5}, Laalg;->a()Lyhw;

    .line 481
    .line 482
    .line 483
    move-result-object v5

    .line 484
    const-string v9, "ECIES_P256_COMPRESSED_HKDF_HMAC_SHA256_AES128_CTR_HMAC_SHA256"

    .line 485
    .line 486
    invoke-interface {v4, v9, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 487
    .line 488
    .line 489
    new-instance v5, Laalg;

    .line 490
    .line 491
    invoke-direct {v5, v6}, Laalg;-><init>([B)V

    .line 492
    .line 493
    .line 494
    iput-object v7, v5, Laalg;->c:Ljava/lang/Object;

    .line 495
    .line 496
    iput-object v8, v5, Laalg;->a:Ljava/lang/Object;

    .line 497
    .line 498
    iput-object v14, v5, Laalg;->e:Ljava/lang/Object;

    .line 499
    .line 500
    iput-object v11, v5, Laalg;->f:Ljava/lang/Object;

    .line 501
    .line 502
    new-instance v7, Laalg;

    .line 503
    .line 504
    invoke-direct {v7, v6, v6}, Laalg;-><init>([B[B)V

    .line 505
    .line 506
    .line 507
    invoke-virtual {v7, v12}, Laalg;->d(I)V

    .line 508
    .line 509
    .line 510
    const/16 v13, 0x20

    .line 511
    .line 512
    invoke-virtual {v7, v13}, Laalg;->e(I)V

    .line 513
    .line 514
    .line 515
    invoke-virtual {v7, v12}, Laalg;->g(I)V

    .line 516
    .line 517
    .line 518
    invoke-virtual {v7, v12}, Laalg;->f(I)V

    .line 519
    .line 520
    .line 521
    iput-object v1, v7, Laalg;->d:Ljava/lang/Object;

    .line 522
    .line 523
    iput-object v15, v7, Laalg;->c:Ljava/lang/Object;

    .line 524
    .line 525
    invoke-virtual {v7}, Laalg;->c()Lyer;

    .line 526
    .line 527
    .line 528
    move-result-object v1

    .line 529
    invoke-virtual {v5, v1}, Laalg;->b(Lyds;)V

    .line 530
    .line 531
    .line 532
    invoke-virtual {v5}, Laalg;->a()Lyhw;

    .line 533
    .line 534
    .line 535
    move-result-object v1

    .line 536
    const-string v5, "ECIES_P256_COMPRESSED_HKDF_HMAC_SHA256_AES128_CTR_HMAC_SHA256_RAW"

    .line 537
    .line 538
    invoke-interface {v4, v5, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 539
    .line 540
    .line 541
    invoke-static {v4}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 542
    .line 543
    .line 544
    move-result-object v1

    .line 545
    invoke-virtual {v3, v1}, Lykp;->b(Ljava/util/Map;)V

    .line 546
    .line 547
    .line 548
    sget-object v1, Lyhr;->a:Lykz;

    .line 549
    .line 550
    invoke-virtual {v0, v1}, Lykq;->a(Lykz;)V

    .line 551
    .line 552
    .line 553
    sget-object v1, Lyhr;->b:Lykz;

    .line 554
    .line 555
    invoke-virtual {v0, v1}, Lykq;->a(Lykz;)V

    .line 556
    .line 557
    .line 558
    sget-object v1, Lykl;->a:Lykl;

    .line 559
    .line 560
    sget-object v4, Lyhr;->d:Lykb;

    .line 561
    .line 562
    const-class v5, Lyhw;

    .line 563
    .line 564
    invoke-virtual {v1, v4, v5}, Lykl;->b(Lykb;Ljava/lang/Class;)V

    .line 565
    .line 566
    .line 567
    sget-object v4, Lykc;->a:Lykc;

    .line 568
    .line 569
    sget-object v5, Lyhr;->e:Lykf;

    .line 570
    .line 571
    const/4 v6, 0x1

    .line 572
    invoke-virtual {v4, v5, v6}, Lykc;->c(Lydg;Z)V

    .line 573
    .line 574
    .line 575
    sget-object v5, Lyhr;->c:Lydg;

    .line 576
    .line 577
    const/4 v7, 0x0

    .line 578
    invoke-virtual {v4, v5, v7}, Lykc;->c(Lydg;Z)V

    .line 579
    .line 580
    .line 581
    sget-object v5, Lyjd;->a:Lykz;

    .line 582
    .line 583
    invoke-static {v6}, Lsxc;->i(I)Z

    .line 584
    .line 585
    .line 586
    move-result v5

    .line 587
    if-eqz v5, :cond_1

    .line 588
    .line 589
    sget-object v5, Lyig;->a:Lykv;

    .line 590
    .line 591
    invoke-virtual {v2, v5}, Lykr;->a(Lykv;)V

    .line 592
    .line 593
    .line 594
    sget-object v5, Lyig;->b:Lykv;

    .line 595
    .line 596
    invoke-virtual {v2, v5}, Lykr;->b(Lykv;)V

    .line 597
    .line 598
    .line 599
    sget-object v5, Lyig;->c:Lykv;

    .line 600
    .line 601
    invoke-virtual {v2, v5}, Lykr;->c(Lykv;)V

    .line 602
    .line 603
    .line 604
    sget-object v5, Lyig;->e:Lykv;

    .line 605
    .line 606
    invoke-virtual {v2, v5}, Lykr;->d(Lykv;)V

    .line 607
    .line 608
    .line 609
    sget-object v5, Lyig;->d:Lykv;

    .line 610
    .line 611
    invoke-virtual {v2, v5}, Lykr;->c(Lykv;)V

    .line 612
    .line 613
    .line 614
    sget-object v5, Lyig;->f:Lykv;

    .line 615
    .line 616
    invoke-virtual {v2, v5}, Lykr;->d(Lykv;)V

    .line 617
    .line 618
    .line 619
    new-instance v2, Ljava/util/HashMap;

    .line 620
    .line 621
    invoke-direct {v2}, Ljava/util/HashMap;-><init>()V

    .line 622
    .line 623
    .line 624
    sget-object v5, Lyid;->a:Lyid;

    .line 625
    .line 626
    sget-object v6, Lyic;->f:Lyic;

    .line 627
    .line 628
    sget-object v8, Lyib;->a:Lyib;

    .line 629
    .line 630
    sget-object v9, Lyhz;->a:Lyhz;

    .line 631
    .line 632
    invoke-static {v6, v8, v9, v5}, Lsxc;->h(Lyic;Lyib;Lyhz;Lyid;)Lyie;

    .line 633
    .line 634
    .line 635
    move-result-object v10

    .line 636
    const-string v11, "DHKEM_X25519_HKDF_SHA256_HKDF_SHA256_AES_128_GCM"

    .line 637
    .line 638
    invoke-interface {v2, v11, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 639
    .line 640
    .line 641
    sget-object v10, Lyid;->c:Lyid;

    .line 642
    .line 643
    invoke-static {v6, v8, v9, v10}, Lsxc;->h(Lyic;Lyib;Lyhz;Lyid;)Lyie;

    .line 644
    .line 645
    .line 646
    move-result-object v11

    .line 647
    const-string v12, "DHKEM_X25519_HKDF_SHA256_HKDF_SHA256_AES_128_GCM_RAW"

    .line 648
    .line 649
    invoke-interface {v2, v12, v11}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 650
    .line 651
    .line 652
    sget-object v11, Lyhz;->b:Lyhz;

    .line 653
    .line 654
    invoke-static {v6, v8, v11, v5}, Lsxc;->h(Lyic;Lyib;Lyhz;Lyid;)Lyie;

    .line 655
    .line 656
    .line 657
    move-result-object v12

    .line 658
    const-string v13, "DHKEM_X25519_HKDF_SHA256_HKDF_SHA256_AES_256_GCM"

    .line 659
    .line 660
    invoke-interface {v2, v13, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 661
    .line 662
    .line 663
    invoke-static {v6, v8, v11, v10}, Lsxc;->h(Lyic;Lyib;Lyhz;Lyid;)Lyie;

    .line 664
    .line 665
    .line 666
    move-result-object v12

    .line 667
    const-string v13, "DHKEM_X25519_HKDF_SHA256_HKDF_SHA256_AES_256_GCM_RAW"

    .line 668
    .line 669
    invoke-interface {v2, v13, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 670
    .line 671
    .line 672
    sget-object v12, Lyhz;->c:Lyhz;

    .line 673
    .line 674
    invoke-static {v6, v8, v12, v5}, Lsxc;->h(Lyic;Lyib;Lyhz;Lyid;)Lyie;

    .line 675
    .line 676
    .line 677
    move-result-object v13

    .line 678
    const-string v14, "DHKEM_X25519_HKDF_SHA256_HKDF_SHA256_CHACHA20_POLY1305"

    .line 679
    .line 680
    invoke-interface {v2, v14, v13}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 681
    .line 682
    .line 683
    invoke-static {v6, v8, v12, v10}, Lsxc;->h(Lyic;Lyib;Lyhz;Lyid;)Lyie;

    .line 684
    .line 685
    .line 686
    move-result-object v6

    .line 687
    const-string v12, "DHKEM_X25519_HKDF_SHA256_HKDF_SHA256_CHACHA20_POLY1305_RAW"

    .line 688
    .line 689
    invoke-interface {v2, v12, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 690
    .line 691
    .line 692
    sget-object v6, Lyic;->a:Lyic;

    .line 693
    .line 694
    invoke-static {v6, v8, v9, v5}, Lsxc;->h(Lyic;Lyib;Lyhz;Lyid;)Lyie;

    .line 695
    .line 696
    .line 697
    move-result-object v12

    .line 698
    const-string v13, "DHKEM_P256_HKDF_SHA256_HKDF_SHA256_AES_128_GCM"

    .line 699
    .line 700
    invoke-interface {v2, v13, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 701
    .line 702
    .line 703
    invoke-static {v6, v8, v9, v10}, Lsxc;->h(Lyic;Lyib;Lyhz;Lyid;)Lyie;

    .line 704
    .line 705
    .line 706
    move-result-object v12

    .line 707
    const-string v13, "DHKEM_P256_HKDF_SHA256_HKDF_SHA256_AES_128_GCM_RAW"

    .line 708
    .line 709
    invoke-interface {v2, v13, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 710
    .line 711
    .line 712
    invoke-static {v6, v8, v11, v5}, Lsxc;->h(Lyic;Lyib;Lyhz;Lyid;)Lyie;

    .line 713
    .line 714
    .line 715
    move-result-object v12

    .line 716
    const-string v13, "DHKEM_P256_HKDF_SHA256_HKDF_SHA256_AES_256_GCM"

    .line 717
    .line 718
    invoke-interface {v2, v13, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 719
    .line 720
    .line 721
    invoke-static {v6, v8, v11, v10}, Lsxc;->h(Lyic;Lyib;Lyhz;Lyid;)Lyie;

    .line 722
    .line 723
    .line 724
    move-result-object v6

    .line 725
    const-string v8, "DHKEM_P256_HKDF_SHA256_HKDF_SHA256_AES_256_GCM_RAW"

    .line 726
    .line 727
    invoke-interface {v2, v8, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 728
    .line 729
    .line 730
    sget-object v6, Lyic;->b:Lyic;

    .line 731
    .line 732
    sget-object v8, Lyib;->b:Lyib;

    .line 733
    .line 734
    invoke-static {v6, v8, v9, v5}, Lsxc;->h(Lyic;Lyib;Lyhz;Lyid;)Lyie;

    .line 735
    .line 736
    .line 737
    move-result-object v12

    .line 738
    const-string v13, "DHKEM_P384_HKDF_SHA384_HKDF_SHA384_AES_128_GCM"

    .line 739
    .line 740
    invoke-interface {v2, v13, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 741
    .line 742
    .line 743
    invoke-static {v6, v8, v9, v10}, Lsxc;->h(Lyic;Lyib;Lyhz;Lyid;)Lyie;

    .line 744
    .line 745
    .line 746
    move-result-object v12

    .line 747
    const-string v13, "DHKEM_P384_HKDF_SHA384_HKDF_SHA384_AES_128_GCM_RAW"

    .line 748
    .line 749
    invoke-interface {v2, v13, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 750
    .line 751
    .line 752
    invoke-static {v6, v8, v11, v5}, Lsxc;->h(Lyic;Lyib;Lyhz;Lyid;)Lyie;

    .line 753
    .line 754
    .line 755
    move-result-object v12

    .line 756
    const-string v13, "DHKEM_P384_HKDF_SHA384_HKDF_SHA384_AES_256_GCM"

    .line 757
    .line 758
    invoke-interface {v2, v13, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 759
    .line 760
    .line 761
    invoke-static {v6, v8, v11, v10}, Lsxc;->h(Lyic;Lyib;Lyhz;Lyid;)Lyie;

    .line 762
    .line 763
    .line 764
    move-result-object v6

    .line 765
    const-string v8, "DHKEM_P384_HKDF_SHA384_HKDF_SHA384_AES_256_GCM_RAW"

    .line 766
    .line 767
    invoke-interface {v2, v8, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 768
    .line 769
    .line 770
    sget-object v6, Lyic;->c:Lyic;

    .line 771
    .line 772
    sget-object v8, Lyib;->c:Lyib;

    .line 773
    .line 774
    invoke-static {v6, v8, v9, v5}, Lsxc;->h(Lyic;Lyib;Lyhz;Lyid;)Lyie;

    .line 775
    .line 776
    .line 777
    move-result-object v12

    .line 778
    const-string v13, "DHKEM_P521_HKDF_SHA512_HKDF_SHA512_AES_128_GCM"

    .line 779
    .line 780
    invoke-interface {v2, v13, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 781
    .line 782
    .line 783
    invoke-static {v6, v8, v9, v10}, Lsxc;->h(Lyic;Lyib;Lyhz;Lyid;)Lyie;

    .line 784
    .line 785
    .line 786
    move-result-object v9

    .line 787
    const-string v12, "DHKEM_P521_HKDF_SHA512_HKDF_SHA512_AES_128_GCM_RAW"

    .line 788
    .line 789
    invoke-interface {v2, v12, v9}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 790
    .line 791
    .line 792
    invoke-static {v6, v8, v11, v5}, Lsxc;->h(Lyic;Lyib;Lyhz;Lyid;)Lyie;

    .line 793
    .line 794
    .line 795
    move-result-object v5

    .line 796
    const-string v9, "DHKEM_P521_HKDF_SHA512_HKDF_SHA512_AES_256_GCM"

    .line 797
    .line 798
    invoke-interface {v2, v9, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 799
    .line 800
    .line 801
    invoke-static {v6, v8, v11, v10}, Lsxc;->h(Lyic;Lyib;Lyhz;Lyid;)Lyie;

    .line 802
    .line 803
    .line 804
    move-result-object v5

    .line 805
    const-string v6, "DHKEM_P521_HKDF_SHA512_HKDF_SHA512_AES_256_GCM_RAW"

    .line 806
    .line 807
    invoke-interface {v2, v6, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 808
    .line 809
    .line 810
    invoke-static {v2}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 811
    .line 812
    .line 813
    move-result-object v2

    .line 814
    invoke-virtual {v3, v2}, Lykp;->b(Ljava/util/Map;)V

    .line 815
    .line 816
    .line 817
    sget-object v2, Lyjd;->a:Lykz;

    .line 818
    .line 819
    invoke-virtual {v0, v2}, Lykq;->a(Lykz;)V

    .line 820
    .line 821
    .line 822
    sget-object v2, Lyjd;->b:Lykz;

    .line 823
    .line 824
    invoke-virtual {v0, v2}, Lykq;->a(Lykz;)V

    .line 825
    .line 826
    .line 827
    sget-object v0, Lyjd;->d:Lykb;

    .line 828
    .line 829
    const-class v2, Lyie;

    .line 830
    .line 831
    invoke-virtual {v1, v0, v2}, Lykl;->b(Lykb;Ljava/lang/Class;)V

    .line 832
    .line 833
    .line 834
    sget-object v0, Lyjd;->e:Lykf;

    .line 835
    .line 836
    const/4 v6, 0x1

    .line 837
    invoke-virtual {v4, v0, v6}, Lykc;->c(Lydg;Z)V

    .line 838
    .line 839
    .line 840
    sget-object v0, Lyjd;->c:Lydg;

    .line 841
    .line 842
    invoke-virtual {v4, v0, v7}, Lykc;->c(Lydg;Z)V

    .line 843
    .line 844
    .line 845
    :cond_0
    return-void

    .line 846
    :cond_1
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 847
    .line 848
    const-string v1, "Registering HPKE Hybrid Encryption is not supported in FIPS mode"

    .line 849
    .line 850
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 851
    .line 852
    .line 853
    throw v0

    .line 854
    :cond_2
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 855
    .line 856
    const-string v1, "Registering ECIES Hybrid Encryption is not supported in FIPS mode"

    .line 857
    .line 858
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 859
    .line 860
    .line 861
    throw v0
.end method
