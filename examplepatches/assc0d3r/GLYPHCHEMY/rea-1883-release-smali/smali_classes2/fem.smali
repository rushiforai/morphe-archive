.class public final Lfem;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmvw;


# static fields
.field private static final n:Lskw;


# instance fields
.field public final a:Lmvx;

.field public final b:Lmvx;

.field public final c:Lmvx;

.field public final d:Lmvx;

.field public final e:Lmvx;

.field public final f:Lmvx;

.field public final g:Lmvx;

.field public final h:Ljava/lang/Runnable;

.field public final i:Ljava/lang/Runnable;

.field public final j:Lffv;

.field public k:Z

.field public l:Z

.field public final m:Lmtp;

.field private final o:Ljava/lang/String;

.field private final p:Lmux;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    sget-object v0, Lskw;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 2
    .line 3
    new-instance v0, Lsku;

    .line 4
    .line 5
    invoke-direct {v0}, Lsku;-><init>()V

    .line 6
    .line 7
    .line 8
    sget-object v1, Lskw;->b:Lwyl;

    .line 9
    .line 10
    check-cast v1, Lxec;

    .line 11
    .line 12
    iget-object v1, v1, Lxec;->d:Lxec;

    .line 13
    .line 14
    const-string v2, "en"

    .line 15
    .line 16
    invoke-virtual {v1, v2, v2}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    check-cast v1, Ljava/lang/String;

    .line 21
    .line 22
    invoke-virtual {v0, v1}, Lsku;->f(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    const-string v1, "CA"

    .line 26
    .line 27
    invoke-virtual {v0, v1}, Lsku;->i(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v0}, Lsku;->a()Lskw;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    sput-object v0, Lfem;->n:Lskw;

    .line 35
    .line 36
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Loki;Ljava/lang/Runnable;Lmux;)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p3

    .line 6
    .line 7
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    new-instance v3, Lfej;

    .line 11
    .line 12
    invoke-direct {v3, v0}, Lfej;-><init>(Lfem;)V

    .line 13
    .line 14
    .line 15
    iput-object v3, v0, Lfem;->m:Lmtp;

    .line 16
    .line 17
    const v4, 0x7f1404b3

    .line 18
    .line 19
    .line 20
    invoke-virtual {v1, v4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object v4

    .line 24
    iput-object v4, v0, Lfem;->o:Ljava/lang/String;

    .line 25
    .line 26
    iput-object v2, v0, Lfem;->h:Ljava/lang/Runnable;

    .line 27
    .line 28
    new-instance v5, Lfcw;

    .line 29
    .line 30
    const/4 v6, 0x7

    .line 31
    invoke-direct {v5, v0, v6}, Lfcw;-><init>(Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    iput-object v5, v0, Lfem;->i:Ljava/lang/Runnable;

    .line 35
    .line 36
    move-object/from16 v5, p4

    .line 37
    .line 38
    iput-object v5, v0, Lfem;->p:Lmux;

    .line 39
    .line 40
    new-instance v5, Lffv;

    .line 41
    .line 42
    move-object/from16 v6, p2

    .line 43
    .line 44
    invoke-direct {v5, v6, v0}, Lffv;-><init>(Loki;Lfem;)V

    .line 45
    .line 46
    .line 47
    iput-object v5, v0, Lfem;->j:Lffv;

    .line 48
    .line 49
    new-instance v6, Lmvx;

    .line 50
    .line 51
    new-instance v7, Lmvh;

    .line 52
    .line 53
    const/4 v8, 0x0

    .line 54
    const v9, 0x7f0b2a6b

    .line 55
    .line 56
    .line 57
    filled-new-array {v8, v9}, [I

    .line 58
    .line 59
    .line 60
    move-result-object v10

    .line 61
    new-instance v11, Llhc;

    .line 62
    .line 63
    const/4 v12, 0x0

    .line 64
    invoke-direct {v11, v12}, Llhc;-><init>([B)V

    .line 65
    .line 66
    .line 67
    invoke-direct {v0}, Lfem;->f()Lmvd;

    .line 68
    .line 69
    .line 70
    move-result-object v13

    .line 71
    const/4 v14, 0x2

    .line 72
    invoke-virtual {v11, v14, v13}, Llhc;->i(ILmvd;)V

    .line 73
    .line 74
    .line 75
    const/4 v13, 0x1

    .line 76
    invoke-direct {v0, v4, v13}, Lfem;->g(Ljava/lang/String;Z)Lmvd;

    .line 77
    .line 78
    .line 79
    move-result-object v15

    .line 80
    move/from16 p2, v9

    .line 81
    .line 82
    const/4 v9, 0x3

    .line 83
    invoke-virtual {v11, v9, v15}, Llhc;->i(ILmvd;)V

    .line 84
    .line 85
    .line 86
    invoke-direct {v7, v10, v4, v11}, Lmvh;-><init>([ILjava/lang/String;Llhc;)V

    .line 87
    .line 88
    .line 89
    invoke-direct {v6, v7, v0, v13}, Lmvx;-><init>(Lmvh;Lmvw;Z)V

    .line 90
    .line 91
    .line 92
    iput-object v6, v0, Lfem;->a:Lmvx;

    .line 93
    .line 94
    new-instance v6, Lmvx;

    .line 95
    .line 96
    const v7, 0x7f1404b8

    .line 97
    .line 98
    .line 99
    invoke-virtual {v1, v7}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object v7

    .line 103
    new-instance v10, Lmvh;

    .line 104
    .line 105
    const v11, 0x7f0b04ff

    .line 106
    .line 107
    .line 108
    filled-new-array {v11}, [I

    .line 109
    .line 110
    .line 111
    move-result-object v11

    .line 112
    new-instance v15, Llhc;

    .line 113
    .line 114
    invoke-direct {v15, v12}, Llhc;-><init>([B)V

    .line 115
    .line 116
    .line 117
    invoke-virtual {v15, v14, v12}, Llhc;->i(ILmvd;)V

    .line 118
    .line 119
    .line 120
    invoke-direct {v0, v7, v8}, Lfem;->g(Ljava/lang/String;Z)Lmvd;

    .line 121
    .line 122
    .line 123
    move-result-object v14

    .line 124
    invoke-virtual {v15, v9, v14}, Llhc;->i(ILmvd;)V

    .line 125
    .line 126
    .line 127
    invoke-direct {v10, v11, v7, v15}, Lmvh;-><init>([ILjava/lang/String;Llhc;)V

    .line 128
    .line 129
    .line 130
    invoke-direct {v6, v10, v0, v13}, Lmvx;-><init>(Lmvh;Lmvw;Z)V

    .line 131
    .line 132
    .line 133
    iput-object v6, v0, Lfem;->b:Lmvx;

    .line 134
    .line 135
    new-instance v6, Lfek;

    .line 136
    .line 137
    invoke-direct {v6, v0, v13, v12}, Lfek;-><init>(Lfem;I[B)V

    .line 138
    .line 139
    .line 140
    new-instance v7, Lfek;

    .line 141
    .line 142
    invoke-direct {v7, v0, v8}, Lfek;-><init>(Lfem;I)V

    .line 143
    .line 144
    .line 145
    new-instance v10, Lmvx;

    .line 146
    .line 147
    const v11, 0x7f1404b6

    .line 148
    .line 149
    .line 150
    invoke-virtual {v1, v11}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 151
    .line 152
    .line 153
    move-result-object v11

    .line 154
    new-instance v14, Lmvh;

    .line 155
    .line 156
    const v15, 0x7f0b0502

    .line 157
    .line 158
    .line 159
    filled-new-array {v15}, [I

    .line 160
    .line 161
    .line 162
    move-result-object v15

    .line 163
    new-instance v8, Llhc;

    .line 164
    .line 165
    invoke-direct {v8, v12}, Llhc;-><init>([B)V

    .line 166
    .line 167
    .line 168
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 169
    .line 170
    .line 171
    move-result-object v13

    .line 172
    const v12, 0x7f140254

    .line 173
    .line 174
    .line 175
    invoke-virtual {v13, v12}, Lmuy;->h(I)V

    .line 176
    .line 177
    .line 178
    invoke-virtual {v13, v11}, Lmuy;->l(Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    const v9, 0x7f08045c

    .line 182
    .line 183
    .line 184
    invoke-virtual {v13, v9}, Lmuy;->i(I)V

    .line 185
    .line 186
    .line 187
    invoke-virtual {v13, v12}, Lmuy;->j(I)V

    .line 188
    .line 189
    .line 190
    new-instance v9, Lfcw;

    .line 191
    .line 192
    const/4 v12, 0x6

    .line 193
    invoke-direct {v9, v0, v12}, Lfcw;-><init>(Ljava/lang/Object;I)V

    .line 194
    .line 195
    .line 196
    invoke-virtual {v13, v9}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 197
    .line 198
    .line 199
    invoke-virtual {v13}, Lmuy;->a()Lmvd;

    .line 200
    .line 201
    .line 202
    move-result-object v9

    .line 203
    const/4 v12, 0x2

    .line 204
    invoke-virtual {v8, v12, v9}, Llhc;->i(ILmvd;)V

    .line 205
    .line 206
    .line 207
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 208
    .line 209
    .line 210
    move-result-object v9

    .line 211
    const v12, 0x7f140254

    .line 212
    .line 213
    .line 214
    invoke-virtual {v9, v12}, Lmuy;->h(I)V

    .line 215
    .line 216
    .line 217
    invoke-virtual {v9, v11}, Lmuy;->l(Ljava/lang/String;)V

    .line 218
    .line 219
    .line 220
    const v13, 0x7f08045c

    .line 221
    .line 222
    .line 223
    invoke-virtual {v9, v13}, Lmuy;->i(I)V

    .line 224
    .line 225
    .line 226
    invoke-virtual {v9, v12}, Lmuy;->j(I)V

    .line 227
    .line 228
    .line 229
    new-instance v12, Lfcw;

    .line 230
    .line 231
    const/16 v13, 0xa

    .line 232
    .line 233
    invoke-direct {v12, v0, v13}, Lfcw;-><init>(Ljava/lang/Object;I)V

    .line 234
    .line 235
    .line 236
    invoke-virtual {v9, v12}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 237
    .line 238
    .line 239
    sget-object v12, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 240
    .line 241
    const-string v13, "closeAction"

    .line 242
    .line 243
    invoke-virtual {v9, v13, v12}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 244
    .line 245
    .line 246
    const-string v13, "highlighted"

    .line 247
    .line 248
    invoke-virtual {v9, v13, v12}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 249
    .line 250
    .line 251
    invoke-virtual {v9}, Lmuy;->a()Lmvd;

    .line 252
    .line 253
    .line 254
    move-result-object v9

    .line 255
    const/4 v12, 0x3

    .line 256
    invoke-virtual {v8, v12, v9}, Llhc;->i(ILmvd;)V

    .line 257
    .line 258
    .line 259
    invoke-direct {v14, v15, v11, v8}, Lmvh;-><init>([ILjava/lang/String;Llhc;)V

    .line 260
    .line 261
    .line 262
    new-instance v8, Lfek;

    .line 263
    .line 264
    const/4 v9, 0x0

    .line 265
    const/4 v12, 0x2

    .line 266
    invoke-direct {v8, v0, v12, v9}, Lfek;-><init>(Lfem;I[C)V

    .line 267
    .line 268
    .line 269
    const/4 v11, 0x1

    .line 270
    invoke-direct {v10, v14, v8, v11}, Lmvx;-><init>(Lmvh;Lmvw;Z)V

    .line 271
    .line 272
    .line 273
    iput-object v10, v0, Lfem;->c:Lmvx;

    .line 274
    .line 275
    new-instance v8, Lmvx;

    .line 276
    .line 277
    const v10, 0x7f1404b7

    .line 278
    .line 279
    .line 280
    invoke-virtual {v1, v10}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 281
    .line 282
    .line 283
    move-result-object v10

    .line 284
    new-instance v11, Lmvh;

    .line 285
    .line 286
    const v12, 0x7f0b04fd

    .line 287
    .line 288
    .line 289
    filled-new-array {v12}, [I

    .line 290
    .line 291
    .line 292
    move-result-object v12

    .line 293
    new-instance v13, Llhc;

    .line 294
    .line 295
    invoke-direct {v13, v9}, Llhc;-><init>([B)V

    .line 296
    .line 297
    .line 298
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 299
    .line 300
    .line 301
    move-result-object v9

    .line 302
    const v14, 0x7f141699

    .line 303
    .line 304
    .line 305
    invoke-virtual {v9, v14}, Lmuy;->h(I)V

    .line 306
    .line 307
    .line 308
    invoke-virtual {v9, v10}, Lmuy;->l(Ljava/lang/String;)V

    .line 309
    .line 310
    .line 311
    const v15, 0x7f0804e4

    .line 312
    .line 313
    .line 314
    invoke-virtual {v9, v15}, Lmuy;->i(I)V

    .line 315
    .line 316
    .line 317
    invoke-virtual {v9, v14}, Lmuy;->j(I)V

    .line 318
    .line 319
    .line 320
    new-instance v14, Lfcw;

    .line 321
    .line 322
    const/4 v15, 0x5

    .line 323
    invoke-direct {v14, v0, v15}, Lfcw;-><init>(Ljava/lang/Object;I)V

    .line 324
    .line 325
    .line 326
    invoke-virtual {v9, v14}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 327
    .line 328
    .line 329
    invoke-virtual {v9}, Lmuy;->a()Lmvd;

    .line 330
    .line 331
    .line 332
    move-result-object v9

    .line 333
    const/4 v14, 0x2

    .line 334
    invoke-virtual {v13, v14, v9}, Llhc;->i(ILmvd;)V

    .line 335
    .line 336
    .line 337
    invoke-direct {v11, v12, v10, v13}, Lmvh;-><init>([ILjava/lang/String;Llhc;)V

    .line 338
    .line 339
    .line 340
    const/4 v9, 0x1

    .line 341
    invoke-direct {v8, v11, v7, v9}, Lmvx;-><init>(Lmvh;Lmvw;Z)V

    .line 342
    .line 343
    .line 344
    iput-object v8, v0, Lfem;->e:Lmvx;

    .line 345
    .line 346
    new-instance v7, Lmvx;

    .line 347
    .line 348
    const v8, 0x7f1404b4

    .line 349
    .line 350
    .line 351
    invoke-virtual {v1, v8}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 352
    .line 353
    .line 354
    move-result-object v8

    .line 355
    new-instance v9, Lmvh;

    .line 356
    .line 357
    const v10, 0x7f0b04f8

    .line 358
    .line 359
    .line 360
    filled-new-array {v10}, [I

    .line 361
    .line 362
    .line 363
    move-result-object v10

    .line 364
    new-instance v11, Llhc;

    .line 365
    .line 366
    const/4 v12, 0x0

    .line 367
    invoke-direct {v11, v12}, Llhc;-><init>([B)V

    .line 368
    .line 369
    .line 370
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 371
    .line 372
    .line 373
    move-result-object v12

    .line 374
    invoke-virtual {v12, v8}, Lmuy;->l(Ljava/lang/String;)V

    .line 375
    .line 376
    .line 377
    const v13, 0x7f0806aa

    .line 378
    .line 379
    .line 380
    invoke-virtual {v12, v13}, Lmuy;->i(I)V

    .line 381
    .line 382
    .line 383
    const v13, 0x7f140d22

    .line 384
    .line 385
    .line 386
    invoke-virtual {v12, v13}, Lmuy;->h(I)V

    .line 387
    .line 388
    .line 389
    invoke-virtual {v12, v2}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 390
    .line 391
    .line 392
    const v2, 0x7f0e06ff

    .line 393
    .line 394
    .line 395
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 396
    .line 397
    .line 398
    move-result-object v2

    .line 399
    const-string v13, "layout"

    .line 400
    .line 401
    invoke-virtual {v12, v13, v2}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 402
    .line 403
    .line 404
    invoke-virtual {v12}, Lmuy;->a()Lmvd;

    .line 405
    .line 406
    .line 407
    move-result-object v2

    .line 408
    const/4 v12, 0x2

    .line 409
    invoke-virtual {v11, v12, v2}, Llhc;->i(ILmvd;)V

    .line 410
    .line 411
    .line 412
    invoke-direct {v9, v10, v8, v11}, Lmvh;-><init>([ILjava/lang/String;Llhc;)V

    .line 413
    .line 414
    .line 415
    const/4 v11, 0x1

    .line 416
    invoke-direct {v7, v9, v6, v11}, Lmvx;-><init>(Lmvh;Lmvw;Z)V

    .line 417
    .line 418
    .line 419
    iput-object v7, v0, Lfem;->d:Lmvx;

    .line 420
    .line 421
    new-instance v2, Lfel;

    .line 422
    .line 423
    const/4 v12, 0x0

    .line 424
    invoke-direct {v2, v0, v11, v12}, Lfel;-><init>(Lfem;I[B)V

    .line 425
    .line 426
    .line 427
    new-instance v6, Lmvx;

    .line 428
    .line 429
    new-instance v7, Lmvh;

    .line 430
    .line 431
    const v8, 0x7f0b2a81

    .line 432
    .line 433
    .line 434
    filled-new-array {v8}, [I

    .line 435
    .line 436
    .line 437
    move-result-object v8

    .line 438
    new-instance v9, Llhc;

    .line 439
    .line 440
    invoke-direct {v9, v12}, Llhc;-><init>([B)V

    .line 441
    .line 442
    .line 443
    invoke-direct {v0}, Lfem;->f()Lmvd;

    .line 444
    .line 445
    .line 446
    move-result-object v10

    .line 447
    const/4 v12, 0x2

    .line 448
    invoke-virtual {v9, v12, v10}, Llhc;->i(ILmvd;)V

    .line 449
    .line 450
    .line 451
    const/4 v10, 0x0

    .line 452
    invoke-direct {v0, v4, v10}, Lfem;->g(Ljava/lang/String;Z)Lmvd;

    .line 453
    .line 454
    .line 455
    move-result-object v11

    .line 456
    const/4 v12, 0x3

    .line 457
    invoke-virtual {v9, v12, v11}, Llhc;->i(ILmvd;)V

    .line 458
    .line 459
    .line 460
    invoke-direct {v7, v8, v4, v9}, Lmvh;-><init>([ILjava/lang/String;Llhc;)V

    .line 461
    .line 462
    .line 463
    const/4 v11, 0x1

    .line 464
    invoke-direct {v6, v7, v2, v11}, Lmvx;-><init>(Lmvh;Lmvw;Z)V

    .line 465
    .line 466
    .line 467
    iput-object v6, v0, Lfem;->f:Lmvx;

    .line 468
    .line 469
    new-instance v2, Lmvx;

    .line 470
    .line 471
    const v4, 0x7f1404a2

    .line 472
    .line 473
    .line 474
    invoke-virtual {v1, v4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 475
    .line 476
    .line 477
    move-result-object v1

    .line 478
    new-instance v4, Lmvh;

    .line 479
    .line 480
    filled-new-array/range {p2 .. p2}, [I

    .line 481
    .line 482
    .line 483
    move-result-object v6

    .line 484
    new-instance v7, Llhc;

    .line 485
    .line 486
    const/4 v12, 0x0

    .line 487
    invoke-direct {v7, v12}, Llhc;-><init>([B)V

    .line 488
    .line 489
    .line 490
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 491
    .line 492
    .line 493
    move-result-object v8

    .line 494
    invoke-virtual {v8, v1}, Lmuy;->l(Ljava/lang/String;)V

    .line 495
    .line 496
    .line 497
    const v9, 0x7f080576

    .line 498
    .line 499
    .line 500
    invoke-virtual {v8, v9}, Lmuy;->i(I)V

    .line 501
    .line 502
    .line 503
    const v9, 0x7f14064e

    .line 504
    .line 505
    .line 506
    invoke-virtual {v8, v9}, Lmuy;->j(I)V

    .line 507
    .line 508
    .line 509
    invoke-virtual {v8}, Lmuy;->n()V

    .line 510
    .line 511
    .line 512
    sget-object v9, Lmsa;->e:Lmsa;

    .line 513
    .line 514
    new-instance v10, Lxev;

    .line 515
    .line 516
    invoke-direct {v10, v9}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 517
    .line 518
    .line 519
    const-string v9, "widget_modes"

    .line 520
    .line 521
    invoke-virtual {v8, v9, v10}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 522
    .line 523
    .line 524
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 525
    .line 526
    .line 527
    new-instance v9, Lfcw;

    .line 528
    .line 529
    const/16 v10, 0x9

    .line 530
    .line 531
    invoke-direct {v9, v5, v10}, Lfcw;-><init>(Ljava/lang/Object;I)V

    .line 532
    .line 533
    .line 534
    invoke-virtual {v8, v9}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 535
    .line 536
    .line 537
    invoke-virtual {v8}, Lmuy;->a()Lmvd;

    .line 538
    .line 539
    .line 540
    move-result-object v5

    .line 541
    const/4 v12, 0x2

    .line 542
    invoke-virtual {v7, v12, v5}, Llhc;->i(ILmvd;)V

    .line 543
    .line 544
    .line 545
    invoke-direct {v4, v6, v1, v7}, Lmvh;-><init>([ILjava/lang/String;Llhc;)V

    .line 546
    .line 547
    .line 548
    new-instance v1, Lfel;

    .line 549
    .line 550
    const/4 v10, 0x0

    .line 551
    invoke-direct {v1, v0, v10}, Lfel;-><init>(Lfem;I)V

    .line 552
    .line 553
    .line 554
    const/4 v11, 0x1

    .line 555
    invoke-direct {v2, v4, v1, v11}, Lmvx;-><init>(Lmvh;Lmvw;Z)V

    .line 556
    .line 557
    .line 558
    iput-object v2, v0, Lfem;->g:Lmvx;

    .line 559
    .line 560
    sget-object v0, Lnqi;->a:Lnqi;

    .line 561
    .line 562
    invoke-virtual {v3, v0}, Lmtp;->d(Ljava/util/concurrent/Executor;)V

    .line 563
    .line 564
    .line 565
    return-void
.end method

.method private final f()Lmvd;
    .locals 4

    .line 1
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const v1, 0x7f14068f

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0, v1}, Lmuy;->h(I)V

    .line 9
    .line 10
    .line 11
    iget-object v1, p0, Lfem;->o:Ljava/lang/String;

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Lmuy;->l(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const v1, 0x7f0804db

    .line 17
    .line 18
    .line 19
    invoke-virtual {v0, v1}, Lmuy;->i(I)V

    .line 20
    .line 21
    .line 22
    const v1, 0x7f14067b

    .line 23
    .line 24
    .line 25
    invoke-virtual {v0, v1}, Lmuy;->j(I)V

    .line 26
    .line 27
    .line 28
    iget-object v1, p0, Lfem;->h:Ljava/lang/Runnable;

    .line 29
    .line 30
    invoke-virtual {v0, v1}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 31
    .line 32
    .line 33
    iget-object p0, p0, Lfem;->p:Lmux;

    .line 34
    .line 35
    iput-object p0, v0, Lmuy;->k:Lmux;

    .line 36
    .line 37
    const/16 p0, 0x24

    .line 38
    .line 39
    const/4 v1, 0x0

    .line 40
    filled-new-array {p0, v1}, [I

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    const v2, 0x7f140cf9

    .line 45
    .line 46
    .line 47
    const/4 v3, 0x2

    .line 48
    invoke-virtual {v0, v2, v1, v3, p0}, Lmuy;->b(III[I)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v0}, Lmuy;->a()Lmvd;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    return-object p0
.end method

.method private final g(Ljava/lang/String;Z)Lmvd;
    .locals 5

    .line 1
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const v1, 0x7f140690

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0, v1}, Lmuy;->h(I)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0, p1}, Lmuy;->l(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    const p1, 0x7f0804db

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0, p1}, Lmuy;->i(I)V

    .line 18
    .line 19
    .line 20
    const p1, 0x7f14067b

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0, p1}, Lmuy;->j(I)V

    .line 24
    .line 25
    .line 26
    new-instance p1, Lfcw;

    .line 27
    .line 28
    const/16 v1, 0x8

    .line 29
    .line 30
    invoke-direct {p1, p0, v1}, Lfcw;-><init>(Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v0, p1}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 34
    .line 35
    .line 36
    sget-object p1, Lqdz;->i:Lqdz;

    .line 37
    .line 38
    new-instance v1, Lqey;

    .line 39
    .line 40
    iget-object p0, p0, Lfem;->i:Ljava/lang/Runnable;

    .line 41
    .line 42
    const v2, 0x7fffffff

    .line 43
    .line 44
    .line 45
    const v3, -0x9c47

    .line 46
    .line 47
    .line 48
    const/4 v4, 0x0

    .line 49
    invoke-direct {v1, v3, v4, p0, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {v0, p1, v1}, Lmuy;->e(Lqdz;Lqey;)V

    .line 53
    .line 54
    .line 55
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 56
    .line 57
    const-string p1, "closeAction"

    .line 58
    .line 59
    invoke-virtual {v0, p1, p0}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    const-string p1, "highlighted"

    .line 63
    .line 64
    invoke-virtual {v0, p1, p0}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 65
    .line 66
    .line 67
    const p0, 0x7f0e06eb

    .line 68
    .line 69
    .line 70
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    const-string p1, "layout"

    .line 75
    .line 76
    invoke-virtual {v0, p1, p0}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    if-eqz p2, :cond_0

    .line 80
    .line 81
    const/16 p0, 0x24

    .line 82
    .line 83
    const/4 p1, 0x0

    .line 84
    filled-new-array {p0, p1}, [I

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    const p2, 0x7f140cf9

    .line 89
    .line 90
    .line 91
    const/4 v1, 0x2

    .line 92
    invoke-virtual {v0, p2, p1, v1, p0}, Lmuy;->b(III[I)V

    .line 93
    .line 94
    .line 95
    sget-object p0, Lmsa;->b:Lmsa;

    .line 96
    .line 97
    new-instance p1, Lxev;

    .line 98
    .line 99
    invoke-direct {p1, p0}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 100
    .line 101
    .line 102
    const-string p0, "widget_modes"

    .line 103
    .line 104
    invoke-virtual {v0, p0, p1}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 105
    .line 106
    .line 107
    :cond_0
    invoke-virtual {v0}, Lmuy;->a()Lmvd;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    return-object p0
.end method


# virtual methods
.method public final synthetic a()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic d()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final e()V
    .locals 1

    .line 1
    iget-object v0, p0, Lfem;->a:Lmvx;

    .line 2
    .line 3
    invoke-virtual {v0}, Lmvx;->b()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lfem;->b:Lmvx;

    .line 7
    .line 8
    invoke-virtual {v0}, Lmvx;->b()V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lfem;->f:Lmvx;

    .line 12
    .line 13
    invoke-virtual {p0}, Lmvx;->b()V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final gi(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;)Z
    .locals 0

    .line 1
    invoke-static {p1}, Lodi;->L(Landroid/view/inputmethod/EditorInfo;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final gj()Z
    .locals 1

    .line 1
    invoke-static {}, Lphf;->d()Lskw;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    sget-object v0, Lskw;->e:Lskw;

    .line 6
    .line 7
    invoke-virtual {v0, p0}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    sget-object v0, Lfem;->n:Lskw;

    .line 14
    .line 15
    invoke-virtual {v0, p0}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-nez p0, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p0, 0x1

    .line 24
    :goto_0
    return p0
.end method
