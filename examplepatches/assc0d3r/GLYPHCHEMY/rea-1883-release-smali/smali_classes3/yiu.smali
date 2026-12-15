.class final Lyiu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyiv;


# instance fields
.field private final synthetic $cid:I

.field private final a:I

.field private final b:Lyds;


# direct methods
.method public constructor <init>(Lyer;I)V
    .locals 0

    .line 1
    iput p2, p0, Lyiu;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lyiu;->b:Lyds;

    .line 7
    .line 8
    iget p2, p1, Lyer;->a:I

    .line 9
    .line 10
    iget p1, p1, Lyer;->b:I

    .line 11
    .line 12
    add-int/2addr p2, p1

    .line 13
    iput p2, p0, Lyiu;->a:I

    .line 14
    .line 15
    return-void
.end method

.method public constructor <init>(Lyhj;I)V
    .locals 0

    .line 16
    iput p2, p0, Lyiu;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lyiu;->b:Lyds;

    iget p1, p1, Lyhj;->a:I

    iput p1, p0, Lyiu;->a:I

    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lyiu;->a:I

    .line 2
    .line 3
    return p0
.end method

.method public final b([B[BI)[B
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    move/from16 v3, p3

    .line 8
    .line 9
    iget v4, v0, Lyiu;->$cid:I

    .line 10
    .line 11
    const-string v5, "Decryption failed (OutputPrefix mismatch)."

    .line 12
    .line 13
    const/4 v6, 0x0

    .line 14
    const/16 v7, 0x8

    .line 15
    .line 16
    const-string v8, "ciphertext too short"

    .line 17
    .line 18
    const/4 v9, 0x2

    .line 19
    const/4 v10, 0x1

    .line 20
    const/4 v11, 0x0

    .line 21
    if-eqz v4, :cond_7

    .line 22
    .line 23
    array-length v4, v2

    .line 24
    if-lt v4, v3, :cond_6

    .line 25
    .line 26
    invoke-static {v2, v3, v4}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    iget-object v0, v0, Lyiu;->b:Lyds;

    .line 31
    .line 32
    check-cast v0, Lyer;

    .line 33
    .line 34
    iget v3, v0, Lyer;->a:I

    .line 35
    .line 36
    invoke-static {v1, v3}, Ljava/util/Arrays;->copyOf([BI)[B

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    iget v12, v0, Lyer;->b:I

    .line 41
    .line 42
    add-int/2addr v12, v3

    .line 43
    invoke-static {v1, v3, v12}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    invoke-static {v4}, Lwin;->w([B)Lwin;

    .line 48
    .line 49
    .line 50
    move-result-object v3

    .line 51
    invoke-static {v1}, Lwin;->w([B)Lwin;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    invoke-static {v0, v3, v1, v6}, Lswy;->p(Lyer;Lwin;Lwin;Ljava/lang/Integer;)Lyen;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    invoke-static {v0}, Lypi;->c(Lyen;)Lycz;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    check-cast v0, Lypi;

    .line 64
    .line 65
    iget-object v1, v0, Lypi;->d:[B

    .line 66
    .line 67
    iget v3, v0, Lypi;->c:I

    .line 68
    .line 69
    array-length v4, v2

    .line 70
    array-length v6, v1

    .line 71
    add-int v12, v3, v6

    .line 72
    .line 73
    if-lt v4, v12, :cond_5

    .line 74
    .line 75
    invoke-static {v1, v2}, Lyls;->a([B[B)Z

    .line 76
    .line 77
    .line 78
    move-result v1

    .line 79
    if-eqz v1, :cond_4

    .line 80
    .line 81
    sub-int v1, v4, v3

    .line 82
    .line 83
    invoke-static {v2, v6, v1}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 84
    .line 85
    .line 86
    move-result-object v13

    .line 87
    invoke-static {v2, v1, v4}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 88
    .line 89
    .line 90
    move-result-object v1

    .line 91
    invoke-static {v7}, Ljava/nio/ByteBuffer;->allocate(I)Ljava/nio/ByteBuffer;

    .line 92
    .line 93
    .line 94
    move-result-object v2

    .line 95
    const-wide/16 v3, 0x0

    .line 96
    .line 97
    invoke-virtual {v2, v3, v4}, Ljava/nio/ByteBuffer;->putLong(J)Ljava/nio/ByteBuffer;

    .line 98
    .line 99
    .line 100
    move-result-object v2

    .line 101
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->array()[B

    .line 102
    .line 103
    .line 104
    move-result-object v2

    .line 105
    invoke-static {v2, v7}, Ljava/util/Arrays;->copyOf([BI)[B

    .line 106
    .line 107
    .line 108
    move-result-object v2

    .line 109
    const/4 v3, 0x3

    .line 110
    new-array v3, v3, [[B

    .line 111
    .line 112
    aput-object v2, v3, v9

    .line 113
    .line 114
    iget-object v2, v0, Lypi;->b:Lydr;

    .line 115
    .line 116
    sget-object v4, Lyiw;->a:[B

    .line 117
    .line 118
    aput-object v4, v3, v11

    .line 119
    .line 120
    aput-object v13, v3, v10

    .line 121
    .line 122
    invoke-static {v3}, Ltri;->t([[B)[B

    .line 123
    .line 124
    .line 125
    move-result-object v3

    .line 126
    check-cast v2, Lypr;

    .line 127
    .line 128
    iget-object v4, v2, Lypr;->d:[B

    .line 129
    .line 130
    array-length v5, v4

    .line 131
    if-lez v5, :cond_0

    .line 132
    .line 133
    iget-object v5, v2, Lypr;->c:[B

    .line 134
    .line 135
    iget-object v6, v2, Lypr;->a:Lymq;

    .line 136
    .line 137
    new-array v7, v9, [[B

    .line 138
    .line 139
    aput-object v3, v7, v11

    .line 140
    .line 141
    aput-object v4, v7, v10

    .line 142
    .line 143
    invoke-static {v7}, Ltri;->t([[B)[B

    .line 144
    .line 145
    .line 146
    move-result-object v3

    .line 147
    iget v2, v2, Lypr;->b:I

    .line 148
    .line 149
    invoke-interface {v6, v3, v2}, Lymq;->a([BI)[B

    .line 150
    .line 151
    .line 152
    move-result-object v2

    .line 153
    new-array v3, v9, [[B

    .line 154
    .line 155
    aput-object v5, v3, v11

    .line 156
    .line 157
    aput-object v2, v3, v10

    .line 158
    .line 159
    invoke-static {v3}, Ltri;->t([[B)[B

    .line 160
    .line 161
    .line 162
    move-result-object v2

    .line 163
    goto :goto_0

    .line 164
    :cond_0
    iget-object v4, v2, Lypr;->c:[B

    .line 165
    .line 166
    iget-object v5, v2, Lypr;->a:Lymq;

    .line 167
    .line 168
    iget v2, v2, Lypr;->b:I

    .line 169
    .line 170
    invoke-interface {v5, v3, v2}, Lymq;->a([BI)[B

    .line 171
    .line 172
    .line 173
    move-result-object v2

    .line 174
    new-array v3, v9, [[B

    .line 175
    .line 176
    aput-object v4, v3, v11

    .line 177
    .line 178
    aput-object v2, v3, v10

    .line 179
    .line 180
    invoke-static {v3}, Ltri;->t([[B)[B

    .line 181
    .line 182
    .line 183
    move-result-object v2

    .line 184
    :goto_0
    invoke-static {v2, v1}, Ljava/security/MessageDigest;->isEqual([B[B)Z

    .line 185
    .line 186
    .line 187
    move-result v1

    .line 188
    if-eqz v1, :cond_3

    .line 189
    .line 190
    iget-object v0, v0, Lypi;->a:Lypm;

    .line 191
    .line 192
    array-length v1, v13

    .line 193
    check-cast v0, Lyoz;

    .line 194
    .line 195
    iget v14, v0, Lyoz;->c:I

    .line 196
    .line 197
    if-lt v1, v14, :cond_2

    .line 198
    .line 199
    new-array v2, v14, [B

    .line 200
    .line 201
    invoke-static {v13, v11, v2, v11, v14}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 202
    .line 203
    .line 204
    sub-int v15, v1, v14

    .line 205
    .line 206
    new-array v1, v15, [B

    .line 207
    .line 208
    sget-object v3, Lyoz;->a:Ljava/lang/ThreadLocal;

    .line 209
    .line 210
    invoke-virtual {v3}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 211
    .line 212
    .line 213
    move-result-object v3

    .line 214
    move-object v12, v3

    .line 215
    check-cast v12, Ljavax/crypto/Cipher;

    .line 216
    .line 217
    iget v3, v0, Lyoz;->d:I

    .line 218
    .line 219
    new-array v3, v3, [B

    .line 220
    .line 221
    invoke-static {v2, v11, v3, v11, v14}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 222
    .line 223
    .line 224
    new-instance v2, Ljavax/crypto/spec/IvParameterSpec;

    .line 225
    .line 226
    invoke-direct {v2, v3}, Ljavax/crypto/spec/IvParameterSpec;-><init>([B)V

    .line 227
    .line 228
    .line 229
    iget-object v0, v0, Lyoz;->b:Ljavax/crypto/spec/SecretKeySpec;

    .line 230
    .line 231
    invoke-virtual {v12, v9, v0, v2}, Ljavax/crypto/Cipher;->init(ILjava/security/Key;Ljava/security/spec/AlgorithmParameterSpec;)V

    .line 232
    .line 233
    .line 234
    const/16 v17, 0x0

    .line 235
    .line 236
    move-object/from16 v16, v1

    .line 237
    .line 238
    invoke-virtual/range {v12 .. v17}, Ljavax/crypto/Cipher;->doFinal([BII[BI)I

    .line 239
    .line 240
    .line 241
    move-result v0

    .line 242
    if-ne v0, v15, :cond_1

    .line 243
    .line 244
    return-object v16

    .line 245
    :cond_1
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 246
    .line 247
    const-string v1, "stored output\'s length does not match input\'s length"

    .line 248
    .line 249
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 250
    .line 251
    .line 252
    throw v0

    .line 253
    :cond_2
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 254
    .line 255
    invoke-direct {v0, v8}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 256
    .line 257
    .line 258
    throw v0

    .line 259
    :cond_3
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 260
    .line 261
    const-string v1, "invalid MAC"

    .line 262
    .line 263
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 264
    .line 265
    .line 266
    throw v0

    .line 267
    :cond_4
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 268
    .line 269
    invoke-direct {v0, v5}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 270
    .line 271
    .line 272
    throw v0

    .line 273
    :cond_5
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 274
    .line 275
    const-string v1, "Decryption failed (ciphertext too short)."

    .line 276
    .line 277
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 278
    .line 279
    .line 280
    throw v0

    .line 281
    :cond_6
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 282
    .line 283
    invoke-direct {v0, v8}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 284
    .line 285
    .line 286
    throw v0

    .line 287
    :cond_7
    array-length v4, v2

    .line 288
    if-lt v4, v3, :cond_12

    .line 289
    .line 290
    invoke-static {v2, v3, v4}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 291
    .line 292
    .line 293
    move-result-object v2

    .line 294
    iget-object v0, v0, Lyiu;->b:Lyds;

    .line 295
    .line 296
    invoke-static {v1}, Lwin;->w([B)Lwin;

    .line 297
    .line 298
    .line 299
    move-result-object v1

    .line 300
    check-cast v0, Lyhj;

    .line 301
    .line 302
    invoke-static {v0, v1, v6}, Lsxc;->k(Lyhj;Lwin;Ljava/lang/Integer;)Lyhg;

    .line 303
    .line 304
    .line 305
    move-result-object v0

    .line 306
    invoke-static {v0}, Lypd;->a(Lyhg;)Lyhq;

    .line 307
    .line 308
    .line 309
    move-result-object v0

    .line 310
    new-array v1, v10, [[B

    .line 311
    .line 312
    sget-object v3, Lyiw;->a:[B

    .line 313
    .line 314
    aput-object v3, v1, v11

    .line 315
    .line 316
    array-length v3, v2

    .line 317
    check-cast v0, Lypd;

    .line 318
    .line 319
    iget-object v4, v0, Lypd;->f:[B

    .line 320
    .line 321
    array-length v6, v4

    .line 322
    add-int/lit8 v8, v6, 0x10

    .line 323
    .line 324
    if-lt v3, v8, :cond_11

    .line 325
    .line 326
    invoke-static {v4, v2}, Lyls;->a([B[B)Z

    .line 327
    .line 328
    .line 329
    move-result v4

    .line 330
    if-eqz v4, :cond_10

    .line 331
    .line 332
    sget-object v4, Lypd;->c:Ljava/lang/ThreadLocal;

    .line 333
    .line 334
    invoke-virtual {v4}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 335
    .line 336
    .line 337
    move-result-object v4

    .line 338
    check-cast v4, Ljavax/crypto/Cipher;

    .line 339
    .line 340
    invoke-static {v2, v6, v8}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 341
    .line 342
    .line 343
    move-result-object v5

    .line 344
    invoke-virtual {v5}, [B->clone()Ljava/lang/Object;

    .line 345
    .line 346
    .line 347
    move-result-object v6

    .line 348
    check-cast v6, [B

    .line 349
    .line 350
    aget-byte v12, v6, v7

    .line 351
    .line 352
    and-int/lit8 v12, v12, 0x7f

    .line 353
    .line 354
    int-to-byte v12, v12

    .line 355
    aput-byte v12, v6, v7

    .line 356
    .line 357
    const/16 v7, 0xc

    .line 358
    .line 359
    aget-byte v12, v6, v7

    .line 360
    .line 361
    and-int/lit8 v12, v12, 0x7f

    .line 362
    .line 363
    int-to-byte v12, v12

    .line 364
    aput-byte v12, v6, v7

    .line 365
    .line 366
    iget-object v7, v0, Lypd;->e:[B

    .line 367
    .line 368
    new-instance v12, Ljavax/crypto/spec/SecretKeySpec;

    .line 369
    .line 370
    const-string v13, "AES"

    .line 371
    .line 372
    invoke-direct {v12, v7, v13}, Ljavax/crypto/spec/SecretKeySpec;-><init>([BLjava/lang/String;)V

    .line 373
    .line 374
    .line 375
    new-instance v7, Ljavax/crypto/spec/IvParameterSpec;

    .line 376
    .line 377
    invoke-direct {v7, v6}, Ljavax/crypto/spec/IvParameterSpec;-><init>([B)V

    .line 378
    .line 379
    .line 380
    invoke-virtual {v4, v9, v12, v7}, Ljavax/crypto/Cipher;->init(ILjava/security/Key;Ljava/security/spec/AlgorithmParameterSpec;)V

    .line 381
    .line 382
    .line 383
    sub-int/2addr v3, v8

    .line 384
    invoke-virtual {v4, v2, v8, v3}, Ljavax/crypto/Cipher;->doFinal([BII)[B

    .line 385
    .line 386
    .line 387
    move-result-object v2

    .line 388
    if-nez v3, :cond_8

    .line 389
    .line 390
    if-nez v2, :cond_8

    .line 391
    .line 392
    invoke-static {}, Ltri;->i()Z

    .line 393
    .line 394
    .line 395
    move-result v3

    .line 396
    if-eqz v3, :cond_8

    .line 397
    .line 398
    new-array v2, v11, [B

    .line 399
    .line 400
    :cond_8
    invoke-static {v1, v9}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 401
    .line 402
    .line 403
    move-result-object v1

    .line 404
    check-cast v1, [[B

    .line 405
    .line 406
    aput-object v2, v1, v10

    .line 407
    .line 408
    array-length v3, v1

    .line 409
    const/16 v4, 0x10

    .line 410
    .line 411
    iget-object v0, v0, Lypd;->d:Lymq;

    .line 412
    .line 413
    if-nez v3, :cond_9

    .line 414
    .line 415
    sget-object v1, Lypd;->b:[B

    .line 416
    .line 417
    invoke-interface {v0, v1, v4}, Lymq;->a([BI)[B

    .line 418
    .line 419
    .line 420
    move-result-object v0

    .line 421
    goto :goto_3

    .line 422
    :cond_9
    sget-object v6, Lypd;->a:[B

    .line 423
    .line 424
    invoke-interface {v0, v6, v4}, Lymq;->a([BI)[B

    .line 425
    .line 426
    .line 427
    move-result-object v6

    .line 428
    move v7, v11

    .line 429
    :goto_1
    add-int/lit8 v8, v3, -0x1

    .line 430
    .line 431
    if-ge v7, v8, :cond_b

    .line 432
    .line 433
    aget-object v8, v1, v7

    .line 434
    .line 435
    if-nez v8, :cond_a

    .line 436
    .line 437
    new-array v8, v11, [B

    .line 438
    .line 439
    :cond_a
    invoke-static {v6}, Ltri;->z([B)[B

    .line 440
    .line 441
    .line 442
    move-result-object v6

    .line 443
    invoke-interface {v0, v8, v4}, Lymq;->a([BI)[B

    .line 444
    .line 445
    .line 446
    move-result-object v8

    .line 447
    invoke-static {v6, v8}, Ltri;->u([B[B)[B

    .line 448
    .line 449
    .line 450
    move-result-object v6

    .line 451
    add-int/lit8 v7, v7, 0x1

    .line 452
    .line 453
    goto :goto_1

    .line 454
    :cond_b
    aget-object v1, v1, v8

    .line 455
    .line 456
    array-length v3, v1

    .line 457
    if-lt v3, v4, :cond_d

    .line 458
    .line 459
    array-length v7, v6

    .line 460
    if-lt v3, v7, :cond_c

    .line 461
    .line 462
    invoke-static {v1, v3}, Ljava/util/Arrays;->copyOf([BI)[B

    .line 463
    .line 464
    .line 465
    move-result-object v1

    .line 466
    :goto_2
    if-ge v11, v7, :cond_e

    .line 467
    .line 468
    sub-int v8, v3, v7

    .line 469
    .line 470
    add-int/2addr v8, v11

    .line 471
    aget-byte v9, v1, v8

    .line 472
    .line 473
    aget-byte v10, v6, v11

    .line 474
    .line 475
    xor-int/2addr v9, v10

    .line 476
    int-to-byte v9, v9

    .line 477
    aput-byte v9, v1, v8

    .line 478
    .line 479
    add-int/lit8 v11, v11, 0x1

    .line 480
    .line 481
    goto :goto_2

    .line 482
    :cond_c
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 483
    .line 484
    const-string v1, "xorEnd requires a.length >= b.length"

    .line 485
    .line 486
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 487
    .line 488
    .line 489
    throw v0

    .line 490
    :cond_d
    invoke-static {v1}, Ltri;->y([B)[B

    .line 491
    .line 492
    .line 493
    move-result-object v1

    .line 494
    invoke-static {v6}, Ltri;->z([B)[B

    .line 495
    .line 496
    .line 497
    move-result-object v3

    .line 498
    invoke-static {v1, v3}, Ltri;->u([B[B)[B

    .line 499
    .line 500
    .line 501
    move-result-object v1

    .line 502
    :cond_e
    invoke-interface {v0, v1, v4}, Lymq;->a([BI)[B

    .line 503
    .line 504
    .line 505
    move-result-object v0

    .line 506
    :goto_3
    invoke-static {v5, v0}, Ljava/security/MessageDigest;->isEqual([B[B)Z

    .line 507
    .line 508
    .line 509
    move-result v0

    .line 510
    if-eqz v0, :cond_f

    .line 511
    .line 512
    return-object v2

    .line 513
    :cond_f
    new-instance v0, Ljavax/crypto/AEADBadTagException;

    .line 514
    .line 515
    const-string v1, "Integrity check failed."

    .line 516
    .line 517
    invoke-direct {v0, v1}, Ljavax/crypto/AEADBadTagException;-><init>(Ljava/lang/String;)V

    .line 518
    .line 519
    .line 520
    throw v0

    .line 521
    :cond_10
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 522
    .line 523
    invoke-direct {v0, v5}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 524
    .line 525
    .line 526
    throw v0

    .line 527
    :cond_11
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 528
    .line 529
    const-string v1, "Ciphertext too short."

    .line 530
    .line 531
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 532
    .line 533
    .line 534
    throw v0

    .line 535
    :cond_12
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 536
    .line 537
    invoke-direct {v0, v8}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 538
    .line 539
    .line 540
    throw v0
.end method
