.class public final Lymg;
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
    invoke-static {}, Lymg;->a()V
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
    .locals 13

    .line 1
    sget-object v0, Lykq;->a:Lykq;

    .line 2
    .line 3
    sget-object v1, Lymi;->a:Lymi;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lykq;->b(Lylc;)V

    .line 6
    .line 7
    .line 8
    sget-object v1, Lymi;->b:Lykz;

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Lykq;->a(Lykz;)V

    .line 11
    .line 12
    .line 13
    sget-object v1, Lylz;->a:Lylz;

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Lykq;->b(Lylc;)V

    .line 16
    .line 17
    .line 18
    sget v1, Lymb;->f:I

    .line 19
    .line 20
    invoke-static {v1}, Lsxc;->i(I)Z

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-eqz v2, :cond_2

    .line 25
    .line 26
    sget-object v2, Lymm;->a:Lykv;

    .line 27
    .line 28
    sget-object v2, Lykr;->a:Lykr;

    .line 29
    .line 30
    sget-object v3, Lymm;->a:Lykv;

    .line 31
    .line 32
    invoke-virtual {v2, v3}, Lykr;->a(Lykv;)V

    .line 33
    .line 34
    .line 35
    sget-object v3, Lymm;->b:Lykv;

    .line 36
    .line 37
    invoke-virtual {v2, v3}, Lykr;->b(Lykv;)V

    .line 38
    .line 39
    .line 40
    sget-object v3, Lymm;->d:Lykv;

    .line 41
    .line 42
    invoke-virtual {v2, v3}, Lykr;->c(Lykv;)V

    .line 43
    .line 44
    .line 45
    sget-object v3, Lymm;->e:Lykv;

    .line 46
    .line 47
    invoke-virtual {v2, v3}, Lykr;->d(Lykv;)V

    .line 48
    .line 49
    .line 50
    sget-object v3, Lymb;->a:Lykz;

    .line 51
    .line 52
    invoke-virtual {v0, v3}, Lykq;->a(Lykz;)V

    .line 53
    .line 54
    .line 55
    sget-object v3, Lymb;->b:Lykz;

    .line 56
    .line 57
    invoke-virtual {v0, v3}, Lykq;->a(Lykz;)V

    .line 58
    .line 59
    .line 60
    sget-object v3, Lykp;->a:Lykp;

    .line 61
    .line 62
    new-instance v4, Ljava/util/HashMap;

    .line 63
    .line 64
    invoke-direct {v4}, Ljava/util/HashMap;-><init>()V

    .line 65
    .line 66
    .line 67
    const-string v5, "HMAC_SHA256_128BITTAG"

    .line 68
    .line 69
    sget-object v6, Lymj;->a:Lymf;

    .line 70
    .line 71
    invoke-interface {v4, v5, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    new-instance v5, Lymc;

    .line 75
    .line 76
    invoke-direct {v5}, Lymc;-><init>()V

    .line 77
    .line 78
    .line 79
    const/16 v6, 0x20

    .line 80
    .line 81
    invoke-virtual {v5, v6}, Lymc;->b(I)V

    .line 82
    .line 83
    .line 84
    const/16 v7, 0x10

    .line 85
    .line 86
    invoke-virtual {v5, v7}, Lymc;->c(I)V

    .line 87
    .line 88
    .line 89
    sget-object v8, Lyme;->d:Lyme;

    .line 90
    .line 91
    iput-object v8, v5, Lymc;->c:Ljava/lang/Object;

    .line 92
    .line 93
    sget-object v9, Lymd;->c:Lymd;

    .line 94
    .line 95
    iput-object v9, v5, Lymc;->b:Ljava/lang/Object;

    .line 96
    .line 97
    invoke-virtual {v5}, Lymc;->a()Lymf;

    .line 98
    .line 99
    .line 100
    move-result-object v5

    .line 101
    const-string v10, "HMAC_SHA256_128BITTAG_RAW"

    .line 102
    .line 103
    invoke-interface {v4, v10, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    new-instance v5, Lymc;

    .line 107
    .line 108
    invoke-direct {v5}, Lymc;-><init>()V

    .line 109
    .line 110
    .line 111
    invoke-virtual {v5, v6}, Lymc;->b(I)V

    .line 112
    .line 113
    .line 114
    invoke-virtual {v5, v6}, Lymc;->c(I)V

    .line 115
    .line 116
    .line 117
    sget-object v10, Lyme;->a:Lyme;

    .line 118
    .line 119
    iput-object v10, v5, Lymc;->c:Ljava/lang/Object;

    .line 120
    .line 121
    iput-object v9, v5, Lymc;->b:Ljava/lang/Object;

    .line 122
    .line 123
    invoke-virtual {v5}, Lymc;->a()Lymf;

    .line 124
    .line 125
    .line 126
    move-result-object v5

    .line 127
    const-string v11, "HMAC_SHA256_256BITTAG"

    .line 128
    .line 129
    invoke-interface {v4, v11, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 130
    .line 131
    .line 132
    new-instance v5, Lymc;

    .line 133
    .line 134
    invoke-direct {v5}, Lymc;-><init>()V

    .line 135
    .line 136
    .line 137
    invoke-virtual {v5, v6}, Lymc;->b(I)V

    .line 138
    .line 139
    .line 140
    invoke-virtual {v5, v6}, Lymc;->c(I)V

    .line 141
    .line 142
    .line 143
    iput-object v8, v5, Lymc;->c:Ljava/lang/Object;

    .line 144
    .line 145
    iput-object v9, v5, Lymc;->b:Ljava/lang/Object;

    .line 146
    .line 147
    invoke-virtual {v5}, Lymc;->a()Lymf;

    .line 148
    .line 149
    .line 150
    move-result-object v5

    .line 151
    const-string v9, "HMAC_SHA256_256BITTAG_RAW"

    .line 152
    .line 153
    invoke-interface {v4, v9, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 154
    .line 155
    .line 156
    new-instance v5, Lymc;

    .line 157
    .line 158
    invoke-direct {v5}, Lymc;-><init>()V

    .line 159
    .line 160
    .line 161
    const/16 v9, 0x40

    .line 162
    .line 163
    invoke-virtual {v5, v9}, Lymc;->b(I)V

    .line 164
    .line 165
    .line 166
    invoke-virtual {v5, v7}, Lymc;->c(I)V

    .line 167
    .line 168
    .line 169
    iput-object v10, v5, Lymc;->c:Ljava/lang/Object;

    .line 170
    .line 171
    sget-object v11, Lymd;->e:Lymd;

    .line 172
    .line 173
    iput-object v11, v5, Lymc;->b:Ljava/lang/Object;

    .line 174
    .line 175
    invoke-virtual {v5}, Lymc;->a()Lymf;

    .line 176
    .line 177
    .line 178
    move-result-object v5

    .line 179
    const-string v12, "HMAC_SHA512_128BITTAG"

    .line 180
    .line 181
    invoke-interface {v4, v12, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 182
    .line 183
    .line 184
    new-instance v5, Lymc;

    .line 185
    .line 186
    invoke-direct {v5}, Lymc;-><init>()V

    .line 187
    .line 188
    .line 189
    invoke-virtual {v5, v9}, Lymc;->b(I)V

    .line 190
    .line 191
    .line 192
    invoke-virtual {v5, v7}, Lymc;->c(I)V

    .line 193
    .line 194
    .line 195
    iput-object v8, v5, Lymc;->c:Ljava/lang/Object;

    .line 196
    .line 197
    iput-object v11, v5, Lymc;->b:Ljava/lang/Object;

    .line 198
    .line 199
    invoke-virtual {v5}, Lymc;->a()Lymf;

    .line 200
    .line 201
    .line 202
    move-result-object v5

    .line 203
    const-string v12, "HMAC_SHA512_128BITTAG_RAW"

    .line 204
    .line 205
    invoke-interface {v4, v12, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 206
    .line 207
    .line 208
    new-instance v5, Lymc;

    .line 209
    .line 210
    invoke-direct {v5}, Lymc;-><init>()V

    .line 211
    .line 212
    .line 213
    invoke-virtual {v5, v9}, Lymc;->b(I)V

    .line 214
    .line 215
    .line 216
    invoke-virtual {v5, v6}, Lymc;->c(I)V

    .line 217
    .line 218
    .line 219
    iput-object v10, v5, Lymc;->c:Ljava/lang/Object;

    .line 220
    .line 221
    iput-object v11, v5, Lymc;->b:Ljava/lang/Object;

    .line 222
    .line 223
    invoke-virtual {v5}, Lymc;->a()Lymf;

    .line 224
    .line 225
    .line 226
    move-result-object v5

    .line 227
    const-string v10, "HMAC_SHA512_256BITTAG"

    .line 228
    .line 229
    invoke-interface {v4, v10, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 230
    .line 231
    .line 232
    new-instance v5, Lymc;

    .line 233
    .line 234
    invoke-direct {v5}, Lymc;-><init>()V

    .line 235
    .line 236
    .line 237
    invoke-virtual {v5, v9}, Lymc;->b(I)V

    .line 238
    .line 239
    .line 240
    invoke-virtual {v5, v6}, Lymc;->c(I)V

    .line 241
    .line 242
    .line 243
    iput-object v8, v5, Lymc;->c:Ljava/lang/Object;

    .line 244
    .line 245
    iput-object v11, v5, Lymc;->b:Ljava/lang/Object;

    .line 246
    .line 247
    invoke-virtual {v5}, Lymc;->a()Lymf;

    .line 248
    .line 249
    .line 250
    move-result-object v5

    .line 251
    const-string v10, "HMAC_SHA512_256BITTAG_RAW"

    .line 252
    .line 253
    invoke-interface {v4, v10, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    const-string v5, "HMAC_SHA512_512BITTAG"

    .line 257
    .line 258
    sget-object v10, Lymj;->b:Lymf;

    .line 259
    .line 260
    invoke-interface {v4, v5, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 261
    .line 262
    .line 263
    new-instance v5, Lymc;

    .line 264
    .line 265
    invoke-direct {v5}, Lymc;-><init>()V

    .line 266
    .line 267
    .line 268
    invoke-virtual {v5, v9}, Lymc;->b(I)V

    .line 269
    .line 270
    .line 271
    invoke-virtual {v5, v9}, Lymc;->c(I)V

    .line 272
    .line 273
    .line 274
    iput-object v8, v5, Lymc;->c:Ljava/lang/Object;

    .line 275
    .line 276
    iput-object v11, v5, Lymc;->b:Ljava/lang/Object;

    .line 277
    .line 278
    invoke-virtual {v5}, Lymc;->a()Lymf;

    .line 279
    .line 280
    .line 281
    move-result-object v5

    .line 282
    const-string v8, "HMAC_SHA512_512BITTAG_RAW"

    .line 283
    .line 284
    invoke-interface {v4, v8, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 285
    .line 286
    .line 287
    invoke-static {v4}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 288
    .line 289
    .line 290
    move-result-object v4

    .line 291
    invoke-virtual {v3, v4}, Lykp;->b(Ljava/util/Map;)V

    .line 292
    .line 293
    .line 294
    sget-object v4, Lykl;->a:Lykl;

    .line 295
    .line 296
    sget-object v5, Lymb;->e:Lykb;

    .line 297
    .line 298
    const-class v8, Lymf;

    .line 299
    .line 300
    invoke-virtual {v4, v5, v8}, Lykl;->b(Lykb;Ljava/lang/Class;)V

    .line 301
    .line 302
    .line 303
    sget-object v5, Lykn;->a:Lykn;

    .line 304
    .line 305
    sget-object v9, Lymb;->d:Lykm;

    .line 306
    .line 307
    invoke-virtual {v5, v9, v8}, Lykn;->a(Lykm;Ljava/lang/Class;)V

    .line 308
    .line 309
    .line 310
    sget-object v5, Lykc;->a:Lykc;

    .line 311
    .line 312
    sget-object v8, Lymb;->c:Lydg;

    .line 313
    .line 314
    const/4 v9, 0x1

    .line 315
    invoke-virtual {v5, v8, v1, v9}, Lykc;->d(Lydg;IZ)V

    .line 316
    .line 317
    .line 318
    invoke-static {}, Lyhf;->a()Z

    .line 319
    .line 320
    .line 321
    move-result v1

    .line 322
    if-nez v1, :cond_0

    .line 323
    .line 324
    sget-object v1, Lylv;->a:Lykb;

    .line 325
    .line 326
    invoke-static {v9}, Lsxc;->i(I)Z

    .line 327
    .line 328
    .line 329
    move-result v1

    .line 330
    if-eqz v1, :cond_1

    .line 331
    .line 332
    sget-object v1, Lymk;->a:Lykv;

    .line 333
    .line 334
    invoke-virtual {v2, v1}, Lykr;->a(Lykv;)V

    .line 335
    .line 336
    .line 337
    sget-object v1, Lymk;->b:Lykv;

    .line 338
    .line 339
    invoke-virtual {v2, v1}, Lykr;->b(Lykv;)V

    .line 340
    .line 341
    .line 342
    sget-object v1, Lymk;->c:Lykv;

    .line 343
    .line 344
    invoke-virtual {v2, v1}, Lykr;->c(Lykv;)V

    .line 345
    .line 346
    .line 347
    sget-object v1, Lymk;->d:Lykv;

    .line 348
    .line 349
    invoke-virtual {v2, v1}, Lykr;->d(Lykv;)V

    .line 350
    .line 351
    .line 352
    sget-object v1, Lylv;->a:Lykb;

    .line 353
    .line 354
    const-class v2, Lylx;

    .line 355
    .line 356
    invoke-virtual {v4, v1, v2}, Lykl;->b(Lykb;Ljava/lang/Class;)V

    .line 357
    .line 358
    .line 359
    sget-object v1, Lylv;->b:Lykz;

    .line 360
    .line 361
    invoke-virtual {v0, v1}, Lykq;->a(Lykz;)V

    .line 362
    .line 363
    .line 364
    sget-object v1, Lylv;->c:Lykz;

    .line 365
    .line 366
    invoke-virtual {v0, v1}, Lykq;->a(Lykz;)V

    .line 367
    .line 368
    .line 369
    new-instance v0, Ljava/util/HashMap;

    .line 370
    .line 371
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 372
    .line 373
    .line 374
    sget-object v1, Lymj;->c:Lylx;

    .line 375
    .line 376
    const-string v2, "AES_CMAC"

    .line 377
    .line 378
    invoke-interface {v0, v2, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 379
    .line 380
    .line 381
    const-string v2, "AES256_CMAC"

    .line 382
    .line 383
    invoke-interface {v0, v2, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 384
    .line 385
    .line 386
    new-instance v1, Laavh;

    .line 387
    .line 388
    const/4 v2, 0x0

    .line 389
    invoke-direct {v1, v2, v2, v2}, Laavh;-><init>([B[B[B)V

    .line 390
    .line 391
    .line 392
    invoke-virtual {v1, v6}, Laavh;->d(I)V

    .line 393
    .line 394
    .line 395
    invoke-virtual {v1, v7}, Laavh;->e(I)V

    .line 396
    .line 397
    .line 398
    sget-object v2, Lylw;->d:Lylw;

    .line 399
    .line 400
    iput-object v2, v1, Laavh;->c:Ljava/lang/Object;

    .line 401
    .line 402
    invoke-virtual {v1}, Laavh;->c()Lylx;

    .line 403
    .line 404
    .line 405
    move-result-object v1

    .line 406
    const-string v2, "AES256_CMAC_RAW"

    .line 407
    .line 408
    invoke-interface {v0, v2, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 409
    .line 410
    .line 411
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 412
    .line 413
    .line 414
    move-result-object v0

    .line 415
    invoke-virtual {v3, v0}, Lykp;->b(Ljava/util/Map;)V

    .line 416
    .line 417
    .line 418
    sget-object v0, Lylv;->d:Lydg;

    .line 419
    .line 420
    invoke-virtual {v5, v0, v9}, Lykc;->c(Lydg;Z)V

    .line 421
    .line 422
    .line 423
    :cond_0
    return-void

    .line 424
    :cond_1
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 425
    .line 426
    const-string v1, "Registering AES CMAC is not supported in FIPS mode"

    .line 427
    .line 428
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 429
    .line 430
    .line 431
    throw v0

    .line 432
    :cond_2
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 433
    .line 434
    const-string v1, "Can not use HMAC in FIPS-mode, as BoringCrypto module is not available."

    .line 435
    .line 436
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 437
    .line 438
    .line 439
    throw v0
.end method
