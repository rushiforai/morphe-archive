.class public final Loop;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/util/Map;

.field public static final b:Ljava/util/Map;

.field public static final i:Lkwf;


# instance fields
.field public final c:I

.field public final d:Landroid/graphics/Typeface;

.field public final e:I

.field public final f:I

.field public final g:Ljava/lang/Integer;

.field public final h:I


# direct methods
.method static constructor <clinit>()V
    .locals 21

    .line 1
    new-instance v0, Lkwf;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Loop;->i:Lkwf;

    .line 7
    .line 8
    const/4 v0, 0x6

    .line 9
    new-array v1, v0, [Lactk;

    .line 10
    .line 11
    new-instance v2, Lmot;

    .line 12
    .line 13
    invoke-direct {v2, v0}, Lmot;-><init>(I)V

    .line 14
    .line 15
    .line 16
    new-instance v3, Lactk;

    .line 17
    .line 18
    const-string v4, "background"

    .line 19
    .line 20
    invoke-direct {v3, v4, v2}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    const/4 v2, 0x0

    .line 24
    aput-object v3, v1, v2

    .line 25
    .line 26
    new-instance v3, Lmot;

    .line 27
    .line 28
    const/16 v5, 0x8

    .line 29
    .line 30
    invoke-direct {v3, v5}, Lmot;-><init>(I)V

    .line 31
    .line 32
    .line 33
    new-instance v6, Lactk;

    .line 34
    .line 35
    const-string v7, "onBackground"

    .line 36
    .line 37
    invoke-direct {v6, v7, v3}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    const/4 v3, 0x1

    .line 41
    aput-object v6, v1, v3

    .line 42
    .line 43
    new-instance v6, Lmot;

    .line 44
    .line 45
    const/16 v8, 0x14

    .line 46
    .line 47
    invoke-direct {v6, v8}, Lmot;-><init>(I)V

    .line 48
    .line 49
    .line 50
    new-instance v8, Lactk;

    .line 51
    .line 52
    const-string v9, "textPrimaryInverse"

    .line 53
    .line 54
    invoke-direct {v8, v9, v6}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    const/4 v6, 0x2

    .line 58
    aput-object v8, v1, v6

    .line 59
    .line 60
    new-instance v8, Looo;

    .line 61
    .line 62
    const/4 v9, 0x5

    .line 63
    invoke-direct {v8, v9}, Looo;-><init>(I)V

    .line 64
    .line 65
    .line 66
    new-instance v10, Lactk;

    .line 67
    .line 68
    const-string v11, "inversePrimary"

    .line 69
    .line 70
    invoke-direct {v10, v11, v8}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 71
    .line 72
    .line 73
    const/4 v8, 0x3

    .line 74
    aput-object v10, v1, v8

    .line 75
    .line 76
    new-instance v10, Looo;

    .line 77
    .line 78
    invoke-direct {v10, v0}, Looo;-><init>(I)V

    .line 79
    .line 80
    .line 81
    new-instance v11, Lactk;

    .line 82
    .line 83
    const-string v12, "surface"

    .line 84
    .line 85
    invoke-direct {v11, v12, v10}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    const/4 v10, 0x4

    .line 89
    aput-object v11, v1, v10

    .line 90
    .line 91
    new-instance v11, Looo;

    .line 92
    .line 93
    invoke-direct {v11, v5}, Looo;-><init>(I)V

    .line 94
    .line 95
    .line 96
    new-instance v12, Lactk;

    .line 97
    .line 98
    const-string v13, "surfaceContainer"

    .line 99
    .line 100
    invoke-direct {v12, v13, v11}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 101
    .line 102
    .line 103
    aput-object v12, v1, v9

    .line 104
    .line 105
    invoke-static {v1}, Lzws;->aa([Lactk;)Ljava/util/Map;

    .line 106
    .line 107
    .line 108
    move-result-object v1

    .line 109
    sput-object v1, Loop;->a:Ljava/util/Map;

    .line 110
    .line 111
    const/16 v1, 0x1d

    .line 112
    .line 113
    new-array v1, v1, [Lactk;

    .line 114
    .line 115
    new-instance v11, Looo;

    .line 116
    .line 117
    const/16 v12, 0x9

    .line 118
    .line 119
    invoke-direct {v11, v12}, Looo;-><init>(I)V

    .line 120
    .line 121
    .line 122
    new-instance v13, Lactk;

    .line 123
    .line 124
    const-string v14, "primary"

    .line 125
    .line 126
    invoke-direct {v13, v14, v11}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 127
    .line 128
    .line 129
    aput-object v13, v1, v2

    .line 130
    .line 131
    new-instance v11, Looo;

    .line 132
    .line 133
    const/16 v13, 0xa

    .line 134
    .line 135
    invoke-direct {v11, v13}, Looo;-><init>(I)V

    .line 136
    .line 137
    .line 138
    new-instance v14, Lactk;

    .line 139
    .line 140
    const-string v15, "onPrimary"

    .line 141
    .line 142
    invoke-direct {v14, v15, v11}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 143
    .line 144
    .line 145
    aput-object v14, v1, v3

    .line 146
    .line 147
    new-instance v11, Looo;

    .line 148
    .line 149
    const/16 v14, 0xb

    .line 150
    .line 151
    invoke-direct {v11, v14}, Looo;-><init>(I)V

    .line 152
    .line 153
    .line 154
    new-instance v15, Lactk;

    .line 155
    .line 156
    move/from16 v16, v0

    .line 157
    .line 158
    const-string v0, "primaryContainer"

    .line 159
    .line 160
    invoke-direct {v15, v0, v11}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 161
    .line 162
    .line 163
    aput-object v15, v1, v6

    .line 164
    .line 165
    new-instance v0, Looo;

    .line 166
    .line 167
    const/16 v11, 0xc

    .line 168
    .line 169
    invoke-direct {v0, v11}, Looo;-><init>(I)V

    .line 170
    .line 171
    .line 172
    new-instance v15, Lactk;

    .line 173
    .line 174
    move/from16 v17, v5

    .line 175
    .line 176
    const-string v5, "onPrimaryContainer"

    .line 177
    .line 178
    invoke-direct {v15, v5, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 179
    .line 180
    .line 181
    aput-object v15, v1, v8

    .line 182
    .line 183
    new-instance v0, Lmot;

    .line 184
    .line 185
    const/16 v5, 0x11

    .line 186
    .line 187
    invoke-direct {v0, v5}, Lmot;-><init>(I)V

    .line 188
    .line 189
    .line 190
    new-instance v15, Lactk;

    .line 191
    .line 192
    move/from16 v18, v9

    .line 193
    .line 194
    const-string v9, "secondary"

    .line 195
    .line 196
    invoke-direct {v15, v9, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 197
    .line 198
    .line 199
    aput-object v15, v1, v10

    .line 200
    .line 201
    new-instance v0, Looo;

    .line 202
    .line 203
    const/4 v9, 0x7

    .line 204
    invoke-direct {v0, v9}, Looo;-><init>(I)V

    .line 205
    .line 206
    .line 207
    new-instance v15, Lactk;

    .line 208
    .line 209
    const-string v10, "onSecondary"

    .line 210
    .line 211
    invoke-direct {v15, v10, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 212
    .line 213
    .line 214
    aput-object v15, v1, v18

    .line 215
    .line 216
    new-instance v0, Looo;

    .line 217
    .line 218
    const/16 v10, 0xd

    .line 219
    .line 220
    invoke-direct {v0, v10}, Looo;-><init>(I)V

    .line 221
    .line 222
    .line 223
    new-instance v15, Lactk;

    .line 224
    .line 225
    const-string v8, "secondaryContainer"

    .line 226
    .line 227
    invoke-direct {v15, v8, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 228
    .line 229
    .line 230
    aput-object v15, v1, v16

    .line 231
    .line 232
    new-instance v0, Looo;

    .line 233
    .line 234
    const/16 v8, 0xe

    .line 235
    .line 236
    invoke-direct {v0, v8}, Looo;-><init>(I)V

    .line 237
    .line 238
    .line 239
    new-instance v15, Lactk;

    .line 240
    .line 241
    const-string v6, "onSecondaryContainer"

    .line 242
    .line 243
    invoke-direct {v15, v6, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 244
    .line 245
    .line 246
    aput-object v15, v1, v9

    .line 247
    .line 248
    new-instance v0, Looo;

    .line 249
    .line 250
    const/16 v6, 0xf

    .line 251
    .line 252
    invoke-direct {v0, v6}, Looo;-><init>(I)V

    .line 253
    .line 254
    .line 255
    new-instance v15, Lactk;

    .line 256
    .line 257
    const-string v2, "tertiary"

    .line 258
    .line 259
    invoke-direct {v15, v2, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 260
    .line 261
    .line 262
    aput-object v15, v1, v17

    .line 263
    .line 264
    new-instance v0, Looo;

    .line 265
    .line 266
    const/16 v2, 0x10

    .line 267
    .line 268
    invoke-direct {v0, v2}, Looo;-><init>(I)V

    .line 269
    .line 270
    .line 271
    new-instance v15, Lactk;

    .line 272
    .line 273
    const-string v3, "onTertiary"

    .line 274
    .line 275
    invoke-direct {v15, v3, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 276
    .line 277
    .line 278
    aput-object v15, v1, v12

    .line 279
    .line 280
    new-instance v0, Looo;

    .line 281
    .line 282
    invoke-direct {v0, v5}, Looo;-><init>(I)V

    .line 283
    .line 284
    .line 285
    new-instance v3, Lactk;

    .line 286
    .line 287
    const-string v15, "tertiaryContainer"

    .line 288
    .line 289
    invoke-direct {v3, v15, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 290
    .line 291
    .line 292
    aput-object v3, v1, v13

    .line 293
    .line 294
    new-instance v0, Looo;

    .line 295
    .line 296
    const/16 v3, 0x12

    .line 297
    .line 298
    invoke-direct {v0, v3}, Looo;-><init>(I)V

    .line 299
    .line 300
    .line 301
    new-instance v15, Lactk;

    .line 302
    .line 303
    move/from16 v19, v5

    .line 304
    .line 305
    const-string v5, "onTertiaryContainer"

    .line 306
    .line 307
    invoke-direct {v15, v5, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 308
    .line 309
    .line 310
    aput-object v15, v1, v14

    .line 311
    .line 312
    new-instance v0, Looo;

    .line 313
    .line 314
    const/16 v5, 0x13

    .line 315
    .line 316
    invoke-direct {v0, v5}, Looo;-><init>(I)V

    .line 317
    .line 318
    .line 319
    new-instance v15, Lactk;

    .line 320
    .line 321
    move/from16 v20, v5

    .line 322
    .line 323
    const-string v5, "error"

    .line 324
    .line 325
    invoke-direct {v15, v5, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 326
    .line 327
    .line 328
    aput-object v15, v1, v11

    .line 329
    .line 330
    new-instance v0, Lmot;

    .line 331
    .line 332
    invoke-direct {v0, v9}, Lmot;-><init>(I)V

    .line 333
    .line 334
    .line 335
    new-instance v5, Lactk;

    .line 336
    .line 337
    const-string v9, "onError"

    .line 338
    .line 339
    invoke-direct {v5, v9, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 340
    .line 341
    .line 342
    aput-object v5, v1, v10

    .line 343
    .line 344
    new-instance v0, Lmot;

    .line 345
    .line 346
    invoke-direct {v0, v12}, Lmot;-><init>(I)V

    .line 347
    .line 348
    .line 349
    new-instance v5, Lactk;

    .line 350
    .line 351
    const-string v9, "errorContainer"

    .line 352
    .line 353
    invoke-direct {v5, v9, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 354
    .line 355
    .line 356
    aput-object v5, v1, v8

    .line 357
    .line 358
    new-instance v0, Lmot;

    .line 359
    .line 360
    invoke-direct {v0, v13}, Lmot;-><init>(I)V

    .line 361
    .line 362
    .line 363
    new-instance v5, Lactk;

    .line 364
    .line 365
    const-string v9, "onErrorContainer"

    .line 366
    .line 367
    invoke-direct {v5, v9, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 368
    .line 369
    .line 370
    aput-object v5, v1, v6

    .line 371
    .line 372
    new-instance v0, Lmot;

    .line 373
    .line 374
    invoke-direct {v0, v14}, Lmot;-><init>(I)V

    .line 375
    .line 376
    .line 377
    new-instance v5, Lactk;

    .line 378
    .line 379
    invoke-direct {v5, v4, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 380
    .line 381
    .line 382
    aput-object v5, v1, v2

    .line 383
    .line 384
    new-instance v0, Lmot;

    .line 385
    .line 386
    invoke-direct {v0, v11}, Lmot;-><init>(I)V

    .line 387
    .line 388
    .line 389
    new-instance v4, Lactk;

    .line 390
    .line 391
    invoke-direct {v4, v7, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 392
    .line 393
    .line 394
    aput-object v4, v1, v19

    .line 395
    .line 396
    new-instance v0, Lmot;

    .line 397
    .line 398
    invoke-direct {v0, v10}, Lmot;-><init>(I)V

    .line 399
    .line 400
    .line 401
    new-instance v4, Lactk;

    .line 402
    .line 403
    const-string v5, "surface"

    .line 404
    .line 405
    invoke-direct {v4, v5, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 406
    .line 407
    .line 408
    aput-object v4, v1, v3

    .line 409
    .line 410
    new-instance v0, Lmot;

    .line 411
    .line 412
    invoke-direct {v0, v8}, Lmot;-><init>(I)V

    .line 413
    .line 414
    .line 415
    new-instance v4, Lactk;

    .line 416
    .line 417
    const-string v5, "onSurface"

    .line 418
    .line 419
    invoke-direct {v4, v5, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 420
    .line 421
    .line 422
    aput-object v4, v1, v20

    .line 423
    .line 424
    new-instance v0, Lmot;

    .line 425
    .line 426
    invoke-direct {v0, v6}, Lmot;-><init>(I)V

    .line 427
    .line 428
    .line 429
    new-instance v4, Lactk;

    .line 430
    .line 431
    const-string v5, "surfaceVariant"

    .line 432
    .line 433
    invoke-direct {v4, v5, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 434
    .line 435
    .line 436
    const/16 v0, 0x14

    .line 437
    .line 438
    aput-object v4, v1, v0

    .line 439
    .line 440
    new-instance v0, Lmot;

    .line 441
    .line 442
    invoke-direct {v0, v2}, Lmot;-><init>(I)V

    .line 443
    .line 444
    .line 445
    new-instance v2, Lactk;

    .line 446
    .line 447
    const-string v4, "onSurfaceVariant"

    .line 448
    .line 449
    invoke-direct {v2, v4, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 450
    .line 451
    .line 452
    const/16 v0, 0x15

    .line 453
    .line 454
    aput-object v2, v1, v0

    .line 455
    .line 456
    new-instance v0, Lmot;

    .line 457
    .line 458
    invoke-direct {v0, v3}, Lmot;-><init>(I)V

    .line 459
    .line 460
    .line 461
    new-instance v2, Lactk;

    .line 462
    .line 463
    const-string v3, "outline"

    .line 464
    .line 465
    invoke-direct {v2, v3, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 466
    .line 467
    .line 468
    const/16 v0, 0x16

    .line 469
    .line 470
    aput-object v2, v1, v0

    .line 471
    .line 472
    new-instance v0, Lmot;

    .line 473
    .line 474
    move/from16 v2, v20

    .line 475
    .line 476
    invoke-direct {v0, v2}, Lmot;-><init>(I)V

    .line 477
    .line 478
    .line 479
    new-instance v2, Lactk;

    .line 480
    .line 481
    const-string v3, "outlineVariant"

    .line 482
    .line 483
    invoke-direct {v2, v3, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 484
    .line 485
    .line 486
    const/16 v0, 0x17

    .line 487
    .line 488
    aput-object v2, v1, v0

    .line 489
    .line 490
    new-instance v0, Looo;

    .line 491
    .line 492
    const/4 v2, 0x1

    .line 493
    invoke-direct {v0, v2}, Looo;-><init>(I)V

    .line 494
    .line 495
    .line 496
    new-instance v2, Lactk;

    .line 497
    .line 498
    const-string v3, "shadow"

    .line 499
    .line 500
    invoke-direct {v2, v3, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 501
    .line 502
    .line 503
    const/16 v0, 0x18

    .line 504
    .line 505
    aput-object v2, v1, v0

    .line 506
    .line 507
    new-instance v0, Looo;

    .line 508
    .line 509
    const/4 v2, 0x0

    .line 510
    invoke-direct {v0, v2}, Looo;-><init>(I)V

    .line 511
    .line 512
    .line 513
    new-instance v2, Lactk;

    .line 514
    .line 515
    const-string v3, "scrim"

    .line 516
    .line 517
    invoke-direct {v2, v3, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 518
    .line 519
    .line 520
    const/16 v0, 0x19

    .line 521
    .line 522
    aput-object v2, v1, v0

    .line 523
    .line 524
    new-instance v0, Looo;

    .line 525
    .line 526
    const/4 v2, 0x2

    .line 527
    invoke-direct {v0, v2}, Looo;-><init>(I)V

    .line 528
    .line 529
    .line 530
    new-instance v2, Lactk;

    .line 531
    .line 532
    const-string v3, "inverseSurface"

    .line 533
    .line 534
    invoke-direct {v2, v3, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 535
    .line 536
    .line 537
    const/16 v0, 0x1a

    .line 538
    .line 539
    aput-object v2, v1, v0

    .line 540
    .line 541
    new-instance v0, Looo;

    .line 542
    .line 543
    const/4 v2, 0x3

    .line 544
    invoke-direct {v0, v2}, Looo;-><init>(I)V

    .line 545
    .line 546
    .line 547
    new-instance v2, Lactk;

    .line 548
    .line 549
    const-string v3, "inverseOnSurface"

    .line 550
    .line 551
    invoke-direct {v2, v3, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 552
    .line 553
    .line 554
    const/16 v0, 0x1b

    .line 555
    .line 556
    aput-object v2, v1, v0

    .line 557
    .line 558
    new-instance v0, Looo;

    .line 559
    .line 560
    const/4 v2, 0x4

    .line 561
    invoke-direct {v0, v2}, Looo;-><init>(I)V

    .line 562
    .line 563
    .line 564
    new-instance v2, Lactk;

    .line 565
    .line 566
    const-string v3, "inversePrimary"

    .line 567
    .line 568
    invoke-direct {v2, v3, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 569
    .line 570
    .line 571
    const/16 v0, 0x1c

    .line 572
    .line 573
    aput-object v2, v1, v0

    .line 574
    .line 575
    invoke-static {v1}, Lzws;->aa([Lactk;)Ljava/util/Map;

    .line 576
    .line 577
    .line 578
    move-result-object v0

    .line 579
    sput-object v0, Loop;->b:Ljava/util/Map;

    .line 580
    .line 581
    return-void
.end method

.method public constructor <init>(ILandroid/graphics/Typeface;IILjava/lang/Integer;I)V
    .locals 1

    .line 1
    const-string v0, "typeFace"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput p1, p0, Loop;->c:I

    .line 10
    .line 11
    iput-object p2, p0, Loop;->d:Landroid/graphics/Typeface;

    .line 12
    .line 13
    iput p3, p0, Loop;->e:I

    .line 14
    .line 15
    iput p4, p0, Loop;->f:I

    .line 16
    .line 17
    iput-object p5, p0, Loop;->g:Ljava/lang/Integer;

    .line 18
    .line 19
    iput p6, p0, Loop;->h:I

    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method public final a()Labpj;
    .locals 1

    .line 1
    new-instance v0, Labpj;

    .line 2
    .line 3
    iget p0, p0, Loop;->e:I

    .line 4
    .line 5
    invoke-direct {v0, p0}, Labpj;-><init>(I)V

    .line 6
    .line 7
    .line 8
    return-object v0
.end method

.method public final b()Labpj;
    .locals 1

    .line 1
    new-instance v0, Labpj;

    .line 2
    .line 3
    iget p0, p0, Loop;->c:I

    .line 4
    .line 5
    invoke-direct {v0, p0}, Labpj;-><init>(I)V

    .line 6
    .line 7
    .line 8
    return-object v0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Loop;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Loop;

    .line 10
    .line 11
    iget v1, p0, Loop;->c:I

    .line 12
    .line 13
    iget v3, p1, Loop;->c:I

    .line 14
    .line 15
    if-ne v1, v3, :cond_0

    .line 16
    .line 17
    iget-object v1, p0, Loop;->d:Landroid/graphics/Typeface;

    .line 18
    .line 19
    iget-object v3, p1, Loop;->d:Landroid/graphics/Typeface;

    .line 20
    .line 21
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-eqz v1, :cond_0

    .line 26
    .line 27
    iget v1, p0, Loop;->e:I

    .line 28
    .line 29
    iget v3, p1, Loop;->e:I

    .line 30
    .line 31
    if-ne v1, v3, :cond_0

    .line 32
    .line 33
    iget v1, p0, Loop;->f:I

    .line 34
    .line 35
    iget v3, p1, Loop;->f:I

    .line 36
    .line 37
    if-ne v1, v3, :cond_0

    .line 38
    .line 39
    iget-object v1, p0, Loop;->g:Ljava/lang/Integer;

    .line 40
    .line 41
    iget-object v3, p1, Loop;->g:Ljava/lang/Integer;

    .line 42
    .line 43
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    move-result v1

    .line 47
    if-eqz v1, :cond_0

    .line 48
    .line 49
    iget p0, p0, Loop;->h:I

    .line 50
    .line 51
    iget p1, p1, Loop;->h:I

    .line 52
    .line 53
    if-eq p0, p1, :cond_1

    .line 54
    .line 55
    :cond_0
    move v0, v2

    .line 56
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 4

    .line 1
    iget v0, p0, Loop;->c:I

    .line 2
    .line 3
    iget-object v1, p0, Loop;->d:Landroid/graphics/Typeface;

    .line 4
    .line 5
    mul-int/lit8 v0, v0, 0x1f

    .line 6
    .line 7
    invoke-virtual {v1}, Landroid/graphics/Typeface;->hashCode()I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    add-int/2addr v0, v1

    .line 12
    iget-object v1, p0, Loop;->g:Ljava/lang/Integer;

    .line 13
    .line 14
    if-nez v1, :cond_0

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    invoke-virtual {v1}, Ljava/lang/Object;->hashCode()I

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    :goto_0
    iget v2, p0, Loop;->e:I

    .line 23
    .line 24
    mul-int/lit8 v0, v0, 0x1f

    .line 25
    .line 26
    iget v3, p0, Loop;->f:I

    .line 27
    .line 28
    add-int/2addr v0, v2

    .line 29
    mul-int/lit8 v0, v0, 0x1f

    .line 30
    .line 31
    add-int/2addr v0, v3

    .line 32
    mul-int/lit8 v0, v0, 0x1f

    .line 33
    .line 34
    add-int/2addr v0, v1

    .line 35
    mul-int/lit8 v0, v0, 0x1f

    .line 36
    .line 37
    iget p0, p0, Loop;->h:I

    .line 38
    .line 39
    add-int/2addr v0, p0

    .line 40
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 7

    .line 1
    iget v0, p0, Loop;->c:I

    .line 2
    .line 3
    invoke-static {p0}, Lwcs;->bI(Ljava/lang/Object;)Lwrj;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-static {v0}, Lkwf;->p(I)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {p0}, Loop;->b()Labpj;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    new-instance v3, Ljava/lang/StringBuilder;

    .line 16
    .line 17
    const-string v4, "RGB("

    .line 18
    .line 19
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 23
    .line 24
    .line 25
    const-string v0, "), "

    .line 26
    .line 27
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 28
    .line 29
    .line 30
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    const/16 v2, 0x29

    .line 34
    .line 35
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    const-string v5, "text"

    .line 43
    .line 44
    invoke-virtual {v1, v5, v3}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    iget v3, p0, Loop;->e:I

    .line 48
    .line 49
    invoke-static {v3}, Lkwf;->p(I)Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object v3

    .line 53
    invoke-virtual {p0}, Loop;->a()Labpj;

    .line 54
    .line 55
    .line 56
    move-result-object v5

    .line 57
    new-instance v6, Ljava/lang/StringBuilder;

    .line 58
    .line 59
    invoke-direct {v6, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v6, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 63
    .line 64
    .line 65
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 69
    .line 70
    .line 71
    invoke-virtual {v6, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 72
    .line 73
    .line 74
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v3

    .line 78
    const-string v5, "background"

    .line 79
    .line 80
    invoke-virtual {v1, v5, v3}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 81
    .line 82
    .line 83
    iget v3, p0, Loop;->f:I

    .line 84
    .line 85
    invoke-static {v3}, Lkwf;->p(I)Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v5

    .line 89
    new-instance v6, Labpj;

    .line 90
    .line 91
    invoke-direct {v6, v3}, Labpj;-><init>(I)V

    .line 92
    .line 93
    .line 94
    new-instance v3, Ljava/lang/StringBuilder;

    .line 95
    .line 96
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 100
    .line 101
    .line 102
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 103
    .line 104
    .line 105
    invoke-virtual {v3, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 106
    .line 107
    .line 108
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 109
    .line 110
    .line 111
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    const-string v2, "cursor"

    .line 116
    .line 117
    invoke-virtual {v1, v2, v0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 118
    .line 119
    .line 120
    iget-object v0, p0, Loop;->g:Ljava/lang/Integer;

    .line 121
    .line 122
    if-eqz v0, :cond_0

    .line 123
    .line 124
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 125
    .line 126
    .line 127
    move-result v0

    .line 128
    invoke-static {v0}, Lkwf;->p(I)Ljava/lang/String;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    goto :goto_0

    .line 133
    :cond_0
    const/4 v0, 0x0

    .line 134
    :goto_0
    const-string v2, "outlineColor"

    .line 135
    .line 136
    invoke-virtual {v1, v2, v0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 137
    .line 138
    .line 139
    iget v0, p0, Loop;->h:I

    .line 140
    .line 141
    const-string v2, "outlineWidthPx"

    .line 142
    .line 143
    invoke-virtual {v1, v2, v0}, Lwrj;->f(Ljava/lang/String;I)V

    .line 144
    .line 145
    .line 146
    iget-object p0, p0, Loop;->d:Landroid/graphics/Typeface;

    .line 147
    .line 148
    const-string v0, "typeFace"

    .line 149
    .line 150
    invoke-virtual {v1, v0, p0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 151
    .line 152
    .line 153
    invoke-virtual {v1}, Lwrj;->toString()Ljava/lang/String;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    return-object p0
.end method
