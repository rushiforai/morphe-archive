.class public final Logs;
.super Landroid/widget/FrameLayout;
.source "PG"


# static fields
.field private static final i:Lxhg;

.field private static final j:Lxyw;

.field private static final k:Lwze;

.field private static final l:Lwze;

.field private static final m:Lxaf;

.field private static final n:[[I

.field private static final o:Lxyw;

.field private static final p:[[Ljava/lang/String;


# instance fields
.field public final a:Ljava/util/concurrent/atomic/AtomicReference;

.field public b:Landroid/widget/LinearLayout;

.field public c:Landroid/widget/LinearLayout;

.field public d:I

.field public e:I

.field public f:I

.field public g:I

.field public h:Z

.field private final q:Loip;

.field private r:Landroid/widget/FrameLayout;

.field private s:Landroid/view/View$OnClickListener;

.field private t:Lwyx;

.field private u:I

.field private v:I

.field private w:F

.field private final x:Ljava/lang/String;

.field private y:Ljava/lang/CharSequence;

.field private z:I


# direct methods
.method static constructor <clinit>()V
    .locals 22

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/emoji/picker/EmojiPickerPopupView"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Logs;->i:Lxhg;

    .line 8
    .line 9
    const v0, 0x7f1502a4

    .line 10
    .line 11
    .line 12
    const v1, 0x7f1502a1

    .line 13
    .line 14
    .line 15
    const v2, 0x7f1502a2

    .line 16
    .line 17
    .line 18
    const v3, 0x7f1502a5

    .line 19
    .line 20
    .line 21
    const v4, 0x7f1502a3

    .line 22
    .line 23
    .line 24
    invoke-static {v2, v3, v4, v0, v1}, Lxyw;->c(IIIII)Lxyw;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    sput-object v0, Logs;->j:Lxyw;

    .line 29
    .line 30
    new-instance v0, Lwza;

    .line 31
    .line 32
    const/4 v1, 0x4

    .line 33
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 34
    .line 35
    .line 36
    const v2, 0x7f08050e

    .line 37
    .line 38
    .line 39
    const v3, 0x7f08050d

    .line 40
    .line 41
    .line 42
    invoke-static {v2, v3}, Lxyw;->b(II)Lxyw;

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    const-string v3, "\ud83e\udd1d"

    .line 47
    .line 48
    invoke-virtual {v0, v3, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    const v2, 0x7f08051e

    .line 52
    .line 53
    .line 54
    const v4, 0x7f08051d

    .line 55
    .line 56
    .line 57
    invoke-static {v2, v4}, Lxyw;->b(II)Lxyw;

    .line 58
    .line 59
    .line 60
    move-result-object v2

    .line 61
    const-string v4, "\ud83d\udc6d"

    .line 62
    .line 63
    invoke-virtual {v0, v4, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    const v2, 0x7f08051a

    .line 67
    .line 68
    .line 69
    const v5, 0x7f080519

    .line 70
    .line 71
    .line 72
    invoke-static {v2, v5}, Lxyw;->b(II)Lxyw;

    .line 73
    .line 74
    .line 75
    move-result-object v2

    .line 76
    const-string v5, "\ud83d\udc6b"

    .line 77
    .line 78
    invoke-virtual {v0, v5, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    const v2, 0x7f080512

    .line 82
    .line 83
    .line 84
    const v6, 0x7f080511

    .line 85
    .line 86
    .line 87
    invoke-static {v2, v6}, Lxyw;->b(II)Lxyw;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    const-string v6, "\ud83d\udc6c"

    .line 92
    .line 93
    invoke-virtual {v0, v6, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 94
    .line 95
    .line 96
    const v2, 0x7f080516

    .line 97
    .line 98
    .line 99
    const v7, 0x7f080515

    .line 100
    .line 101
    .line 102
    invoke-static {v2, v7}, Lxyw;->b(II)Lxyw;

    .line 103
    .line 104
    .line 105
    move-result-object v2

    .line 106
    const-string v7, "\ud83e\uddd1\u200d\ud83e\udd1d\u200d\ud83e\uddd1"

    .line 107
    .line 108
    invoke-virtual {v0, v7, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 109
    .line 110
    .line 111
    const v2, 0x7f08061e

    .line 112
    .line 113
    .line 114
    const v8, 0x7f08061d

    .line 115
    .line 116
    .line 117
    invoke-static {v2, v8}, Lxyw;->b(II)Lxyw;

    .line 118
    .line 119
    .line 120
    move-result-object v2

    .line 121
    const-string v8, "\ud83d\udc8f"

    .line 122
    .line 123
    invoke-virtual {v0, v8, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 124
    .line 125
    .line 126
    const v2, 0x7f080622

    .line 127
    .line 128
    .line 129
    const v9, 0x7f080621

    .line 130
    .line 131
    .line 132
    invoke-static {v2, v9}, Lxyw;->b(II)Lxyw;

    .line 133
    .line 134
    .line 135
    move-result-object v2

    .line 136
    const-string v9, "\ud83d\udc69\u200d\u2764\ufe0f\u200d\ud83d\udc8b\u200d\ud83d\udc68"

    .line 137
    .line 138
    invoke-virtual {v0, v9, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 139
    .line 140
    .line 141
    const v2, 0x7f08061a

    .line 142
    .line 143
    .line 144
    const v10, 0x7f080619

    .line 145
    .line 146
    .line 147
    invoke-static {v2, v10}, Lxyw;->b(II)Lxyw;

    .line 148
    .line 149
    .line 150
    move-result-object v2

    .line 151
    const-string v10, "\ud83d\udc68\u200d\u2764\ufe0f\u200d\ud83d\udc8b\u200d\ud83d\udc68"

    .line 152
    .line 153
    invoke-virtual {v0, v10, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 154
    .line 155
    .line 156
    const v2, 0x7f080626

    .line 157
    .line 158
    .line 159
    const v11, 0x7f080625

    .line 160
    .line 161
    .line 162
    invoke-static {v2, v11}, Lxyw;->b(II)Lxyw;

    .line 163
    .line 164
    .line 165
    move-result-object v2

    .line 166
    const-string v11, "\ud83d\udc69\u200d\u2764\ufe0f\u200d\ud83d\udc8b\u200d\ud83d\udc69"

    .line 167
    .line 168
    invoke-virtual {v0, v11, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 169
    .line 170
    .line 171
    const v2, 0x7f0803a4

    .line 172
    .line 173
    .line 174
    const v12, 0x7f0803a3

    .line 175
    .line 176
    .line 177
    invoke-static {v2, v12}, Lxyw;->b(II)Lxyw;

    .line 178
    .line 179
    .line 180
    move-result-object v2

    .line 181
    const-string v12, "\ud83d\udc91"

    .line 182
    .line 183
    invoke-virtual {v0, v12, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 184
    .line 185
    .line 186
    const v2, 0x7f0803a8

    .line 187
    .line 188
    .line 189
    const v13, 0x7f0803a7

    .line 190
    .line 191
    .line 192
    invoke-static {v2, v13}, Lxyw;->b(II)Lxyw;

    .line 193
    .line 194
    .line 195
    move-result-object v2

    .line 196
    const-string v13, "\ud83d\udc69\u200d\u2764\ufe0f\u200d\ud83d\udc68"

    .line 197
    .line 198
    invoke-virtual {v0, v13, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 199
    .line 200
    .line 201
    const v2, 0x7f0803a0

    .line 202
    .line 203
    .line 204
    const v14, 0x7f08039f

    .line 205
    .line 206
    .line 207
    invoke-static {v2, v14}, Lxyw;->b(II)Lxyw;

    .line 208
    .line 209
    .line 210
    move-result-object v2

    .line 211
    const-string v14, "\ud83d\udc68\u200d\u2764\ufe0f\u200d\ud83d\udc68"

    .line 212
    .line 213
    invoke-virtual {v0, v14, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 214
    .line 215
    .line 216
    const v2, 0x7f0803ac

    .line 217
    .line 218
    .line 219
    const v15, 0x7f0803ab

    .line 220
    .line 221
    .line 222
    invoke-static {v2, v15}, Lxyw;->b(II)Lxyw;

    .line 223
    .line 224
    .line 225
    move-result-object v2

    .line 226
    const-string v15, "\ud83d\udc69\u200d\u2764\ufe0f\u200d\ud83d\udc69"

    .line 227
    .line 228
    invoke-virtual {v0, v15, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 229
    .line 230
    .line 231
    const v2, 0x7f080375

    .line 232
    .line 233
    .line 234
    move/from16 v16, v1

    .line 235
    .line 236
    const v1, 0x7f080374

    .line 237
    .line 238
    .line 239
    invoke-static {v2, v1}, Lxyw;->b(II)Lxyw;

    .line 240
    .line 241
    .line 242
    move-result-object v1

    .line 243
    const-string v2, "\ud83d\udc6f"

    .line 244
    .line 245
    invoke-virtual {v0, v2, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 246
    .line 247
    .line 248
    const v1, 0x7f080379

    .line 249
    .line 250
    .line 251
    move-object/from16 v17, v2

    .line 252
    .line 253
    const v2, 0x7f080378

    .line 254
    .line 255
    .line 256
    invoke-static {v1, v2}, Lxyw;->b(II)Lxyw;

    .line 257
    .line 258
    .line 259
    move-result-object v1

    .line 260
    const-string v2, "\ud83d\udc6f\u200d\u2640\ufe0f"

    .line 261
    .line 262
    invoke-virtual {v0, v2, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 263
    .line 264
    .line 265
    const v1, 0x7f080371

    .line 266
    .line 267
    .line 268
    move-object/from16 v18, v2

    .line 269
    .line 270
    const v2, 0x7f080370

    .line 271
    .line 272
    .line 273
    invoke-static {v1, v2}, Lxyw;->b(II)Lxyw;

    .line 274
    .line 275
    .line 276
    move-result-object v1

    .line 277
    const-string v2, "\ud83d\udc6f\u200d\u2642\ufe0f"

    .line 278
    .line 279
    invoke-virtual {v0, v2, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 280
    .line 281
    .line 282
    const v1, 0x7f080793

    .line 283
    .line 284
    .line 285
    move-object/from16 v19, v2

    .line 286
    .line 287
    const v2, 0x7f080792

    .line 288
    .line 289
    .line 290
    invoke-static {v1, v2}, Lxyw;->b(II)Lxyw;

    .line 291
    .line 292
    .line 293
    move-result-object v1

    .line 294
    const-string v2, "\ud83e\udd3c"

    .line 295
    .line 296
    invoke-virtual {v0, v2, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 297
    .line 298
    .line 299
    const v1, 0x7f080799

    .line 300
    .line 301
    .line 302
    move-object/from16 v20, v2

    .line 303
    .line 304
    const v2, 0x7f080798

    .line 305
    .line 306
    .line 307
    invoke-static {v1, v2}, Lxyw;->b(II)Lxyw;

    .line 308
    .line 309
    .line 310
    move-result-object v1

    .line 311
    const-string v2, "\ud83e\udd3c\u200d\u2640\ufe0f"

    .line 312
    .line 313
    invoke-virtual {v0, v2, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 314
    .line 315
    .line 316
    const v1, 0x7f08078d

    .line 317
    .line 318
    .line 319
    const v2, 0x7f08078c

    .line 320
    .line 321
    .line 322
    invoke-static {v1, v2}, Lxyw;->b(II)Lxyw;

    .line 323
    .line 324
    .line 325
    move-result-object v1

    .line 326
    const-string v2, "\ud83e\udd3c\u200d\u2642\ufe0f"

    .line 327
    .line 328
    invoke-virtual {v0, v2, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 329
    .line 330
    .line 331
    const/4 v1, 0x1

    .line 332
    invoke-virtual {v0, v1}, Lwza;->f(Z)Lwze;

    .line 333
    .line 334
    .line 335
    move-result-object v0

    .line 336
    sput-object v0, Logs;->k:Lwze;

    .line 337
    .line 338
    const/16 v0, 0x13

    .line 339
    .line 340
    invoke-static {v0}, Lwze;->g(I)Lwza;

    .line 341
    .line 342
    .line 343
    move-result-object v0

    .line 344
    const v2, 0x7f08050c

    .line 345
    .line 346
    .line 347
    const v1, 0x7f08050b

    .line 348
    .line 349
    .line 350
    invoke-static {v2, v1, v2, v1}, Logr;->a(IIII)Logr;

    .line 351
    .line 352
    .line 353
    move-result-object v1

    .line 354
    invoke-virtual {v0, v3, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 355
    .line 356
    .line 357
    const v1, 0x7f08051c

    .line 358
    .line 359
    .line 360
    const v2, 0x7f08051b

    .line 361
    .line 362
    .line 363
    invoke-static {v1, v2, v1, v2}, Logr;->a(IIII)Logr;

    .line 364
    .line 365
    .line 366
    move-result-object v1

    .line 367
    invoke-virtual {v0, v4, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 368
    .line 369
    .line 370
    const v1, 0x7f080518

    .line 371
    .line 372
    .line 373
    const v2, 0x7f080517

    .line 374
    .line 375
    .line 376
    invoke-static {v1, v2, v1, v2}, Logr;->a(IIII)Logr;

    .line 377
    .line 378
    .line 379
    move-result-object v1

    .line 380
    invoke-virtual {v0, v5, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 381
    .line 382
    .line 383
    const v1, 0x7f080510

    .line 384
    .line 385
    .line 386
    const v2, 0x7f08050f

    .line 387
    .line 388
    .line 389
    invoke-static {v1, v2, v1, v2}, Logr;->a(IIII)Logr;

    .line 390
    .line 391
    .line 392
    move-result-object v1

    .line 393
    invoke-virtual {v0, v6, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 394
    .line 395
    .line 396
    const v1, 0x7f080514

    .line 397
    .line 398
    .line 399
    const v2, 0x7f080513

    .line 400
    .line 401
    .line 402
    invoke-static {v1, v2, v1, v2}, Logr;->a(IIII)Logr;

    .line 403
    .line 404
    .line 405
    move-result-object v1

    .line 406
    invoke-virtual {v0, v7, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 407
    .line 408
    .line 409
    const v1, 0x7f08061c

    .line 410
    .line 411
    .line 412
    const v2, 0x7f08061b

    .line 413
    .line 414
    .line 415
    invoke-static {v1, v2, v1, v2}, Logr;->a(IIII)Logr;

    .line 416
    .line 417
    .line 418
    move-result-object v1

    .line 419
    invoke-virtual {v0, v8, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 420
    .line 421
    .line 422
    const v1, 0x7f080620

    .line 423
    .line 424
    .line 425
    const v2, 0x7f08061f

    .line 426
    .line 427
    .line 428
    invoke-static {v1, v2, v1, v2}, Logr;->a(IIII)Logr;

    .line 429
    .line 430
    .line 431
    move-result-object v1

    .line 432
    invoke-virtual {v0, v9, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 433
    .line 434
    .line 435
    const v1, 0x7f080618

    .line 436
    .line 437
    .line 438
    const v2, 0x7f080617

    .line 439
    .line 440
    .line 441
    invoke-static {v1, v2, v1, v2}, Logr;->a(IIII)Logr;

    .line 442
    .line 443
    .line 444
    move-result-object v1

    .line 445
    invoke-virtual {v0, v10, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 446
    .line 447
    .line 448
    const v1, 0x7f080624

    .line 449
    .line 450
    .line 451
    const v2, 0x7f080623

    .line 452
    .line 453
    .line 454
    invoke-static {v1, v2, v1, v2}, Logr;->a(IIII)Logr;

    .line 455
    .line 456
    .line 457
    move-result-object v1

    .line 458
    invoke-virtual {v0, v11, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 459
    .line 460
    .line 461
    const v1, 0x7f0803a2

    .line 462
    .line 463
    .line 464
    const v2, 0x7f0803a1

    .line 465
    .line 466
    .line 467
    invoke-static {v1, v2, v1, v2}, Logr;->a(IIII)Logr;

    .line 468
    .line 469
    .line 470
    move-result-object v1

    .line 471
    invoke-virtual {v0, v12, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 472
    .line 473
    .line 474
    const v1, 0x7f0803a6

    .line 475
    .line 476
    .line 477
    const v2, 0x7f0803a5

    .line 478
    .line 479
    .line 480
    invoke-static {v1, v2, v1, v2}, Logr;->a(IIII)Logr;

    .line 481
    .line 482
    .line 483
    move-result-object v1

    .line 484
    invoke-virtual {v0, v13, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 485
    .line 486
    .line 487
    const v1, 0x7f08039e

    .line 488
    .line 489
    .line 490
    const v2, 0x7f08039d

    .line 491
    .line 492
    .line 493
    invoke-static {v1, v2, v1, v2}, Logr;->a(IIII)Logr;

    .line 494
    .line 495
    .line 496
    move-result-object v1

    .line 497
    invoke-virtual {v0, v14, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 498
    .line 499
    .line 500
    const v1, 0x7f0803aa

    .line 501
    .line 502
    .line 503
    const v2, 0x7f0803a9

    .line 504
    .line 505
    .line 506
    invoke-static {v1, v2, v1, v2}, Logr;->a(IIII)Logr;

    .line 507
    .line 508
    .line 509
    move-result-object v1

    .line 510
    invoke-virtual {v0, v15, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 511
    .line 512
    .line 513
    const v1, 0x7f080373

    .line 514
    .line 515
    .line 516
    const v2, 0x7f080372

    .line 517
    .line 518
    .line 519
    invoke-static {v1, v2, v1, v2}, Logr;->a(IIII)Logr;

    .line 520
    .line 521
    .line 522
    move-result-object v1

    .line 523
    move-object/from16 v2, v17

    .line 524
    .line 525
    invoke-virtual {v0, v2, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 526
    .line 527
    .line 528
    const v1, 0x7f080377

    .line 529
    .line 530
    .line 531
    const v2, 0x7f080376

    .line 532
    .line 533
    .line 534
    invoke-static {v1, v2, v1, v2}, Logr;->a(IIII)Logr;

    .line 535
    .line 536
    .line 537
    move-result-object v1

    .line 538
    move-object/from16 v2, v18

    .line 539
    .line 540
    invoke-virtual {v0, v2, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 541
    .line 542
    .line 543
    const v1, 0x7f08036f

    .line 544
    .line 545
    .line 546
    const v2, 0x7f08036e

    .line 547
    .line 548
    .line 549
    invoke-static {v1, v2, v1, v2}, Logr;->a(IIII)Logr;

    .line 550
    .line 551
    .line 552
    move-result-object v1

    .line 553
    move-object/from16 v2, v19

    .line 554
    .line 555
    invoke-virtual {v0, v2, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 556
    .line 557
    .line 558
    const v1, 0x7f080791

    .line 559
    .line 560
    .line 561
    const v2, 0x7f08078f

    .line 562
    .line 563
    .line 564
    const v3, 0x7f080790

    .line 565
    .line 566
    .line 567
    const v4, 0x7f08078e

    .line 568
    .line 569
    .line 570
    invoke-static {v3, v4, v1, v2}, Logr;->a(IIII)Logr;

    .line 571
    .line 572
    .line 573
    move-result-object v1

    .line 574
    move-object/from16 v2, v20

    .line 575
    .line 576
    invoke-virtual {v0, v2, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 577
    .line 578
    .line 579
    const v1, 0x7f080797

    .line 580
    .line 581
    .line 582
    const v2, 0x7f080795

    .line 583
    .line 584
    .line 585
    const v3, 0x7f080796

    .line 586
    .line 587
    .line 588
    const v4, 0x7f080794

    .line 589
    .line 590
    .line 591
    invoke-static {v3, v4, v1, v2}, Logr;->a(IIII)Logr;

    .line 592
    .line 593
    .line 594
    move-result-object v1

    .line 595
    const-string v2, "\ud83e\udd3c\u200d\u2640\ufe0f"

    .line 596
    .line 597
    invoke-virtual {v0, v2, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 598
    .line 599
    .line 600
    const v1, 0x7f08078b

    .line 601
    .line 602
    .line 603
    const v2, 0x7f080789

    .line 604
    .line 605
    .line 606
    const v3, 0x7f08078a

    .line 607
    .line 608
    .line 609
    const v4, 0x7f080788

    .line 610
    .line 611
    .line 612
    invoke-static {v3, v4, v1, v2}, Logr;->a(IIII)Logr;

    .line 613
    .line 614
    .line 615
    move-result-object v1

    .line 616
    const-string v2, "\ud83e\udd3c\u200d\u2642\ufe0f"

    .line 617
    .line 618
    invoke-virtual {v0, v2, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 619
    .line 620
    .line 621
    const/4 v1, 0x1

    .line 622
    invoke-virtual {v0, v1}, Lwza;->f(Z)Lwze;

    .line 623
    .line 624
    .line 625
    move-result-object v0

    .line 626
    sput-object v0, Logs;->l:Lwze;

    .line 627
    .line 628
    new-instance v0, Lxev;

    .line 629
    .line 630
    const-string v1, "\ud83d\udc6a"

    .line 631
    .line 632
    invoke-direct {v0, v1}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 633
    .line 634
    .line 635
    sput-object v0, Logs;->m:Lxaf;

    .line 636
    .line 637
    const/4 v0, 0x5

    .line 638
    new-array v0, v0, [[I

    .line 639
    .line 640
    const/4 v1, 0x6

    .line 641
    new-array v2, v1, [I

    .line 642
    .line 643
    fill-array-data v2, :array_0

    .line 644
    .line 645
    .line 646
    const/4 v3, 0x0

    .line 647
    aput-object v2, v0, v3

    .line 648
    .line 649
    new-array v2, v1, [I

    .line 650
    .line 651
    fill-array-data v2, :array_1

    .line 652
    .line 653
    .line 654
    const/16 v21, 0x1

    .line 655
    .line 656
    aput-object v2, v0, v21

    .line 657
    .line 658
    new-array v2, v1, [I

    .line 659
    .line 660
    fill-array-data v2, :array_2

    .line 661
    .line 662
    .line 663
    const/4 v4, 0x2

    .line 664
    aput-object v2, v0, v4

    .line 665
    .line 666
    new-array v2, v1, [I

    .line 667
    .line 668
    fill-array-data v2, :array_3

    .line 669
    .line 670
    .line 671
    const/4 v5, 0x3

    .line 672
    aput-object v2, v0, v5

    .line 673
    .line 674
    new-array v1, v1, [I

    .line 675
    .line 676
    fill-array-data v1, :array_4

    .line 677
    .line 678
    .line 679
    aput-object v1, v0, v16

    .line 680
    .line 681
    sput-object v0, Logs;->n:[[I

    .line 682
    .line 683
    const v0, 0x7f140320

    .line 684
    .line 685
    .line 686
    const v1, 0x7f14031d

    .line 687
    .line 688
    .line 689
    const v2, 0x7f14031e

    .line 690
    .line 691
    .line 692
    const v5, 0x7f140321

    .line 693
    .line 694
    .line 695
    const v6, 0x7f14031f

    .line 696
    .line 697
    .line 698
    invoke-static {v2, v5, v6, v0, v1}, Lxyw;->c(IIIII)Lxyw;

    .line 699
    .line 700
    .line 701
    move-result-object v0

    .line 702
    sput-object v0, Logs;->o:Lxyw;

    .line 703
    .line 704
    new-array v0, v4, [[Ljava/lang/String;

    .line 705
    .line 706
    const-string v1, "medium_dark_shadow"

    .line 707
    .line 708
    const-string v2, "dark_shadow"

    .line 709
    .line 710
    const-string v4, "light_shadow"

    .line 711
    .line 712
    const-string v5, "medium_light_shadow"

    .line 713
    .line 714
    const-string v6, "medium_shadow"

    .line 715
    .line 716
    filled-new-array {v4, v5, v6, v1, v2}, [Ljava/lang/String;

    .line 717
    .line 718
    .line 719
    move-result-object v1

    .line 720
    aput-object v1, v0, v3

    .line 721
    .line 722
    const-string v1, "shadow_medium_dark"

    .line 723
    .line 724
    const-string v2, "shadow_dark"

    .line 725
    .line 726
    const-string v3, "shadow_light"

    .line 727
    .line 728
    const-string v4, "shadow_medium_light"

    .line 729
    .line 730
    const-string v5, "shadow_medium"

    .line 731
    .line 732
    filled-new-array {v3, v4, v5, v1, v2}, [Ljava/lang/String;

    .line 733
    .line 734
    .line 735
    move-result-object v1

    .line 736
    const/16 v21, 0x1

    .line 737
    .line 738
    aput-object v1, v0, v21

    .line 739
    .line 740
    sput-object v0, Logs;->p:[[Ljava/lang/String;

    .line 741
    .line 742
    return-void

    .line 743
    :array_0
    .array-data 4
        0x0
        0x2
        0x3
        0x4
        0x5
        0x6
    .end array-data

    .line 744
    .line 745
    .line 746
    .line 747
    .line 748
    .line 749
    .line 750
    .line 751
    .line 752
    .line 753
    .line 754
    .line 755
    .line 756
    .line 757
    .line 758
    .line 759
    :array_1
    .array-data 4
        0x0
        0x7
        0x8
        0x9
        0xa
        0xb
    .end array-data

    .line 760
    .line 761
    .line 762
    .line 763
    .line 764
    .line 765
    .line 766
    .line 767
    .line 768
    .line 769
    .line 770
    .line 771
    .line 772
    .line 773
    .line 774
    .line 775
    :array_2
    .array-data 4
        0x0
        0xc
        0xd
        0xe
        0xf
        0x10
    .end array-data

    .line 776
    .line 777
    .line 778
    .line 779
    .line 780
    .line 781
    .line 782
    .line 783
    .line 784
    .line 785
    .line 786
    .line 787
    .line 788
    .line 789
    .line 790
    .line 791
    :array_3
    .array-data 4
        0x0
        0x11
        0x12
        0x13
        0x14
        0x15
    .end array-data

    .line 792
    .line 793
    .line 794
    .line 795
    .line 796
    .line 797
    .line 798
    .line 799
    .line 800
    .line 801
    .line 802
    .line 803
    .line 804
    .line 805
    .line 806
    .line 807
    :array_4
    .array-data 4
        0x1
        0x16
        0x17
        0x18
        0x19
        0x1a
    .end array-data
.end method

.method public constructor <init>(Landroid/content/Context;Lwyx;Landroid/view/View$OnClickListener;IIFZFLoip;Ljava/lang/CharSequence;)V
    .locals 18

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move-object/from16 v2, p2

    move/from16 v3, p8

    move-object/from16 v4, p9

    .line 1
    invoke-direct/range {p0 .. p1}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    new-instance v5, Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    invoke-direct {v5}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    iput-object v5, v0, Logs;->a:Ljava/util/concurrent/atomic/AtomicReference;

    const/4 v5, 0x0

    iput v5, v0, Logs;->w:F

    const/4 v5, -0x1

    iput v5, v0, Logs;->f:I

    iput v5, v0, Logs;->g:I

    const/4 v6, 0x0

    iput-object v6, v0, Logs;->y:Ljava/lang/CharSequence;

    const v7, 0x7f0e00e0

    .line 3
    invoke-static {v1, v7, v6}, Logs;->inflate(Landroid/content/Context;ILandroid/view/ViewGroup;)Landroid/view/View;

    move-result-object v7

    check-cast v7, Landroid/widget/FrameLayout;

    iput-object v7, v0, Logs;->r:Landroid/widget/FrameLayout;

    const v7, 0x7f0e00e1

    .line 4
    invoke-static {v1, v7, v6}, Logs;->inflate(Landroid/content/Context;ILandroid/view/ViewGroup;)Landroid/view/View;

    move-result-object v7

    check-cast v7, Landroid/widget/LinearLayout;

    iput-object v7, v0, Logs;->b:Landroid/widget/LinearLayout;

    move/from16 v7, p4

    iput v7, v0, Logs;->u:I

    move/from16 v7, p5

    iput v7, v0, Logs;->v:I

    move/from16 v7, p6

    iput v7, v0, Logs;->w:F

    move-object/from16 v7, p3

    iput-object v7, v0, Logs;->s:Landroid/view/View$OnClickListener;

    iput-object v2, v0, Logs;->t:Lwyx;

    iput-object v4, v0, Logs;->q:Loip;

    iget-object v4, v4, Loip;->b:Ljava/lang/String;

    iput-object v4, v0, Logs;->x:Ljava/lang/String;

    move-object/from16 v7, p10

    iput-object v7, v0, Logs;->y:Ljava/lang/CharSequence;

    .line 5
    invoke-virtual {v2}, Lwyx;->size()I

    move-result v7

    const/4 v8, 0x2

    const/4 v9, 0x4

    const/4 v10, 0x3

    const/4 v11, 0x1

    const/4 v12, 0x0

    const/16 v13, 0x1a

    if-ne v7, v13, :cond_1

    sget-object v7, Logs;->k:Lwze;

    .line 6
    invoke-virtual {v2, v12}, Lwyx;->get(I)Ljava/lang/Object;

    move-result-object v14

    invoke-virtual {v7, v14}, Lwze;->containsKey(Ljava/lang/Object;)Z

    move-result v7

    if-eqz v7, :cond_0

    sget-object v7, Logs;->p:[[Ljava/lang/String;

    .line 7
    array-length v13, v7

    iput v8, v0, Logs;->e:I

    .line 8
    aget-object v7, v7, v12

    array-length v7, v7

    iput v7, v0, Logs;->d:I

    iput v10, v0, Logs;->z:I

    goto :goto_1

    :cond_0
    move v7, v13

    :cond_1
    if-ne v7, v13, :cond_2

    .line 9
    sget-object v7, Logs;->m:Lxaf;

    .line 10
    invoke-virtual {v2, v12}, Lwyx;->get(I)Ljava/lang/Object;

    move-result-object v14

    invoke-virtual {v7, v14}, Lxaf;->contains(Ljava/lang/Object;)Z

    move-result v7

    if-eqz v7, :cond_3

    sget-object v7, Logs;->n:[[I

    .line 11
    array-length v13, v7

    const/4 v13, 0x5

    iput v13, v0, Logs;->e:I

    .line 12
    aget-object v7, v7, v12

    array-length v7, v7

    iput v7, v0, Logs;->d:I

    iput v8, v0, Logs;->z:I

    goto :goto_1

    :cond_2
    move v13, v7

    :cond_3
    const/16 v7, 0x24

    const/4 v14, 0x6

    if-ne v13, v7, :cond_4

    iput v10, v0, Logs;->e:I

    iput v14, v0, Logs;->d:I

    iput v9, v0, Logs;->z:I

    goto :goto_1

    :cond_4
    rem-int/lit8 v7, v13, 0x6

    if-nez v7, :cond_5

    div-int/lit8 v7, v13, 0x6

    goto :goto_0

    :cond_5
    div-int/lit8 v7, v13, 0x6

    add-int/2addr v7, v11

    :goto_0
    iput v7, v0, Logs;->e:I

    if-eq v7, v11, :cond_6

    move v13, v14

    :cond_6
    iput v13, v0, Logs;->d:I

    iput v11, v0, Logs;->z:I

    .line 13
    :goto_1
    invoke-virtual {v2, v4}, Lwyx;->indexOf(Ljava/lang/Object;)I

    move-result v2

    if-lez v2, :cond_7

    add-int/lit8 v4, v2, -0x1

    iget v7, v0, Logs;->d:I

    .line 14
    div-int/2addr v4, v7

    iput v4, v0, Logs;->f:I

    mul-int/2addr v4, v7

    sub-int/2addr v2, v4

    add-int/2addr v2, v5

    iput v2, v0, Logs;->g:I

    :cond_7
    iget v2, v0, Logs;->z:I

    const/4 v4, -0x2

    if-ne v2, v9, :cond_8

    iput-boolean v11, v0, Logs;->h:Z

    new-instance v2, Landroid/widget/LinearLayout;

    .line 15
    invoke-direct {v2, v1}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 16
    invoke-virtual {v2, v12}, Landroid/widget/LinearLayout;->setOrientation(I)V

    const/16 v7, 0x11

    .line 17
    invoke-virtual {v2, v7}, Landroid/widget/LinearLayout;->setGravity(I)V

    new-instance v7, Landroid/widget/LinearLayout$LayoutParams;

    .line 18
    invoke-direct {v7, v5, v4}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    .line 19
    invoke-virtual {v2, v7}, Landroid/widget/LinearLayout;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 20
    invoke-virtual {v0}, Logs;->getContext()Landroid/content/Context;

    move-result-object v7

    const v13, 0x7f0e00dd

    invoke-static {v7, v13, v2}, Logs;->inflate(Landroid/content/Context;ILandroid/view/ViewGroup;)Landroid/view/View;

    iget-object v7, v0, Logs;->b:Landroid/widget/LinearLayout;

    .line 21
    invoke-virtual {v7, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const v7, 0x7f0b027f

    .line 22
    invoke-virtual {v2, v7}, Landroid/widget/LinearLayout;->findViewById(I)Landroid/view/View;

    move-result-object v2

    check-cast v2, Landroid/widget/ImageView;

    .line 23
    invoke-direct {v0, v2}, Logs;->k(Landroid/view/View;)V

    new-instance v7, Ljxq;

    const/16 v13, 0x14

    .line 24
    invoke-direct {v7, v0, v1, v13}, Ljxq;-><init>(Logs;Landroid/content/Context;I)V

    invoke-virtual {v2, v7}, Landroid/widget/ImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    :cond_8
    iget-object v2, v0, Logs;->b:Landroid/widget/LinearLayout;

    .line 25
    invoke-static {v2, v3}, Logs;->n(Landroid/view/View;F)V

    iget-object v2, v0, Logs;->r:Landroid/widget/FrameLayout;

    .line 26
    invoke-static {v2, v3}, Logs;->n(Landroid/view/View;F)V

    if-eqz p7, :cond_d

    .line 27
    invoke-virtual {v0}, Logs;->b()I

    move-result v2

    invoke-virtual {v0}, Logs;->a()I

    move-result v3

    const/high16 v7, 0x3f800000    # 1.0f

    if-eqz v2, :cond_c

    if-eqz v3, :cond_c

    .line 28
    const-string v13, "window"

    .line 29
    invoke-virtual {v1, v13}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v13

    check-cast v13, Landroid/view/WindowManager;

    sget v14, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v15, 0x1e

    if-lt v14, v15, :cond_9

    if-eqz v13, :cond_9

    .line 30
    invoke-static {v13}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/WindowManager;)Landroid/view/WindowMetrics;

    move-result-object v13

    .line 31
    invoke-static {v13}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/WindowMetrics;)Landroid/graphics/Rect;

    move-result-object v14

    .line 32
    invoke-static {v13}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/WindowMetrics;)Landroid/view/WindowInsets;

    move-result-object v13

    .line 33
    invoke-static {}, La$$ExternalSyntheticApiModelOutline0;->m$8()I

    move-result v15

    invoke-static {}, La$$ExternalSyntheticApiModelOutline0;->m$1()I

    move-result v16

    or-int v15, v15, v16

    .line 34
    invoke-static {v13, v15}, La$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/view/WindowInsets;I)Landroid/graphics/Insets;

    move-result-object v13

    .line 35
    invoke-virtual {v14}, Landroid/graphics/Rect;->width()I

    move-result v15

    invoke-static {v13}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Insets;)I

    move-result v16

    sub-int v15, v15, v16

    invoke-static {v13}, Lck$$ExternalSyntheticApiModelOutline0;->m$2(Landroid/graphics/Insets;)I

    move-result v16

    sub-int v15, v15, v16

    .line 36
    invoke-virtual {v14}, Landroid/graphics/Rect;->height()I

    move-result v14

    invoke-static {v13}, Lck$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/graphics/Insets;)I

    move-result v16

    sub-int v14, v14, v16

    invoke-static {v13}, Lck$$ExternalSyntheticApiModelOutline0;->m$3(Landroid/graphics/Insets;)I

    move-result v13

    sub-int/2addr v14, v13

    goto :goto_2

    .line 37
    :cond_9
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v13

    invoke-virtual {v13}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v13

    .line 38
    iget v15, v13, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 39
    iget v14, v13, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 40
    :goto_2
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v13

    move/from16 v16, v5

    const v5, 0x7f07015b

    invoke-virtual {v13, v5}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    move-result v5

    shl-int/2addr v5, v11

    sub-int/2addr v15, v5

    if-le v2, v15, :cond_a

    int-to-float v13, v15

    int-to-float v2, v2

    div-float/2addr v13, v2

    goto :goto_3

    :cond_a
    move v13, v7

    :goto_3
    sub-int/2addr v14, v5

    if-le v3, v14, :cond_b

    int-to-float v2, v14

    int-to-float v3, v3

    div-float/2addr v2, v3

    goto :goto_4

    :cond_b
    move v2, v7

    .line 41
    :goto_4
    invoke-static {v13, v2}, Ljava/lang/Math;->min(FF)F

    move-result v2

    goto :goto_5

    :cond_c
    move/from16 v16, v5

    move v2, v7

    :goto_5
    cmpg-float v3, v2, v7

    if-gez v3, :cond_e

    .line 42
    iget-object v3, v0, Logs;->b:Landroid/widget/LinearLayout;

    .line 43
    invoke-static {v3, v2}, Logs;->n(Landroid/view/View;F)V

    iget-object v3, v0, Logs;->r:Landroid/widget/FrameLayout;

    .line 44
    invoke-static {v3, v2}, Logs;->n(Landroid/view/View;F)V

    iget v3, v0, Logs;->u:I

    int-to-float v3, v3

    mul-float/2addr v3, v2

    float-to-int v3, v3

    iput v3, v0, Logs;->u:I

    iget v3, v0, Logs;->v:I

    int-to-float v3, v3

    mul-float/2addr v3, v2

    float-to-int v2, v3

    iput v2, v0, Logs;->v:I

    goto :goto_6

    :cond_d
    move/from16 v16, v5

    :cond_e
    :goto_6
    move v2, v12

    :goto_7
    iget v3, v0, Logs;->e:I

    const v5, 0x7f0e00df

    if-ge v2, v3, :cond_1a

    new-instance v3, Landroid/widget/LinearLayout;

    .line 45
    invoke-direct {v3, v1}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 46
    invoke-virtual {v3, v12}, Landroid/widget/LinearLayout;->setOrientation(I)V

    new-instance v7, Landroid/widget/LinearLayout$LayoutParams;

    .line 47
    invoke-direct {v7, v4, v4}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v3, v7}, Landroid/widget/LinearLayout;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    move v7, v12

    :goto_8
    iget v13, v0, Logs;->d:I

    if-ge v7, v13, :cond_19

    iget v13, v0, Logs;->z:I

    add-int/lit8 v14, v13, -0x1

    if-eqz v13, :cond_18

    if-eq v14, v11, :cond_15

    if-eq v14, v8, :cond_11

    if-eq v14, v10, :cond_10

    .line 48
    invoke-virtual {v0}, Logs;->getContext()Landroid/content/Context;

    move-result-object v13

    invoke-static {v13, v5, v3}, Logs;->inflate(Landroid/content/Context;ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 49
    invoke-virtual {v3, v7}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;

    move-result-object v13

    check-cast v13, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    iget v14, v0, Logs;->d:I

    mul-int/2addr v14, v2

    add-int/2addr v14, v7

    iget-object v15, v0, Logs;->t:Lwyx;

    .line 50
    invoke-virtual {v15}, Lwyx;->size()I

    move-result v15

    if-lt v14, v15, :cond_f

    .line 51
    invoke-virtual {v13, v9}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->setVisibility(I)V

    goto :goto_9

    .line 52
    :cond_f
    iget-object v15, v0, Logs;->t:Lwyx;

    .line 53
    invoke-virtual {v15, v14}, Lwyx;->get(I)Ljava/lang/Object;

    move-result-object v14

    check-cast v14, Ljava/lang/String;

    invoke-direct {v0, v13, v14}, Logs;->l(Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;Ljava/lang/String;)V

    .line 54
    :goto_9
    invoke-direct {v0, v13}, Logs;->k(Landroid/view/View;)V

    goto/16 :goto_c

    .line 55
    :cond_10
    iget-boolean v13, v0, Logs;->h:Z

    .line 56
    invoke-virtual {v0, v2, v7, v13, v3}, Logs;->c(IIZLandroid/widget/LinearLayout;)V

    goto/16 :goto_c

    .line 57
    :cond_11
    invoke-virtual {v0}, Logs;->getContext()Landroid/content/Context;

    move-result-object v13

    const v14, 0x7f0e00de

    .line 58
    invoke-static {v13, v14, v3}, Logs;->inflate(Landroid/content/Context;ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 59
    invoke-virtual {v3, v7}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;

    move-result-object v14

    check-cast v14, Landroid/widget/ImageView;

    .line 60
    invoke-direct {v0, v14}, Logs;->k(Landroid/view/View;)V

    .line 61
    invoke-direct {v0, v13, v2, v7}, Logs;->f(Landroid/content/Context;II)Landroid/graphics/drawable/Drawable;

    move-result-object v15

    invoke-virtual {v14, v15}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 62
    invoke-virtual {v14, v11}, Landroid/widget/ImageView;->setClickable(Z)V

    .line 63
    invoke-static {v13, v2, v7}, Logs;->h(Landroid/content/Context;II)Ljava/lang/String;

    move-result-object v13

    invoke-virtual {v14, v13}, Landroid/widget/ImageView;->setContentDescription(Ljava/lang/CharSequence;)V

    invoke-direct {v0}, Logs;->o()Z

    move-result v13

    if-eqz v13, :cond_13

    if-nez v2, :cond_13

    iget v13, v0, Logs;->f:I

    if-eq v13, v7, :cond_12

    move v13, v12

    goto :goto_a

    :cond_12
    move v13, v12

    goto :goto_b

    :cond_13
    move v13, v2

    :goto_a
    invoke-direct {v0}, Logs;->p()Z

    move-result v15

    if-eqz v15, :cond_14

    if-ne v13, v11, :cond_14

    iget v15, v0, Logs;->g:I

    if-ne v15, v7, :cond_14

    .line 64
    :goto_b
    invoke-virtual {v14, v11}, Landroid/widget/ImageView;->setSelected(Z)V

    .line 65
    invoke-virtual {v14, v12}, Landroid/widget/ImageView;->setClickable(Z)V

    .line 66
    :cond_14
    new-instance v15, Logp;

    invoke-direct {v15, v0, v13, v3, v7}, Logp;-><init>(Logs;ILandroid/widget/LinearLayout;I)V

    .line 67
    invoke-virtual {v14, v15}, Landroid/widget/ImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    goto :goto_c

    .line 68
    :cond_15
    sget-object v13, Logs;->n:[[I

    .line 69
    invoke-virtual {v0}, Logs;->getContext()Landroid/content/Context;

    move-result-object v14

    .line 70
    aget-object v15, v13, v2

    aget v15, v15, v7

    if-nez v15, :cond_16

    .line 71
    invoke-static {v14, v5, v3}, Logs;->inflate(Landroid/content/Context;ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 72
    invoke-virtual {v3, v7}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;

    move-result-object v13

    check-cast v13, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 73
    invoke-direct {v0, v13}, Logs;->k(Landroid/view/View;)V

    .line 74
    invoke-virtual {v13, v9}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->setVisibility(I)V

    goto :goto_c

    :cond_16
    if-lez v15, :cond_17

    .line 75
    invoke-static {v14, v5, v3}, Logs;->inflate(Landroid/content/Context;ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 76
    invoke-virtual {v3, v7}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;

    move-result-object v14

    check-cast v14, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 77
    invoke-direct {v0, v14}, Logs;->k(Landroid/view/View;)V

    iget-object v15, v0, Logs;->t:Lwyx;

    .line 78
    aget-object v13, v13, v2

    aget v13, v13, v7

    add-int/lit8 v13, v13, -0x1

    invoke-virtual {v15, v13}, Lwyx;->get(I)Ljava/lang/Object;

    move-result-object v13

    check-cast v13, Ljava/lang/String;

    invoke-direct {v0, v14, v13}, Logs;->l(Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;Ljava/lang/String;)V

    :goto_c
    move-object/from16 v17, v6

    goto :goto_d

    :cond_17
    sget-object v13, Logs;->i:Lxhg;

    .line 79
    sget-object v14, Lood;->a:Lood;

    invoke-virtual {v13, v14}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v13

    const/16 v14, 0x377

    const-string v15, "EmojiPickerPopupView.java"

    move-object/from16 v17, v6

    const-string v6, "com/google/android/libraries/inputmethod/emoji/picker/EmojiPickerPopupView"

    const-string v8, "processSquareLayoutStrategy"

    invoke-interface {v13, v6, v8, v14, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v6

    check-cast v6, Lxhd;

    const-string v8, "No negative value should be assigned in square layout strategy"

    invoke-interface {v6, v8}, Lxhd;->t(Ljava/lang/String;)V

    :goto_d
    add-int/lit8 v7, v7, 0x1

    move-object/from16 v6, v17

    const/4 v8, 0x2

    goto/16 :goto_8

    :cond_18
    move-object/from16 v17, v6

    .line 80
    throw v17

    .line 81
    :cond_19
    iget-object v5, v0, Logs;->b:Landroid/widget/LinearLayout;

    .line 82
    invoke-virtual {v5, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    add-int/lit8 v2, v2, 0x1

    const/4 v8, 0x2

    goto/16 :goto_7

    :cond_1a
    iget v2, v0, Logs;->z:I

    if-ne v2, v10, :cond_1b

    new-instance v2, Landroid/widget/LinearLayout;

    .line 83
    invoke-direct {v2, v1}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    iput-object v2, v0, Logs;->c:Landroid/widget/LinearLayout;

    .line 84
    invoke-virtual {v2, v12}, Landroid/widget/LinearLayout;->setOrientation(I)V

    iget-object v1, v0, Logs;->c:Landroid/widget/LinearLayout;

    new-instance v2, Landroid/widget/LinearLayout$LayoutParams;

    .line 85
    invoke-direct {v2, v4, v4}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    iget-object v1, v0, Logs;->c:Landroid/widget/LinearLayout;

    .line 86
    invoke-virtual {v0}, Logs;->getContext()Landroid/content/Context;

    move-result-object v2

    .line 87
    invoke-static {v2, v5, v1}, Logs;->inflate(Landroid/content/Context;ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 88
    invoke-virtual {v1, v12}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;

    move-result-object v2

    check-cast v2, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 89
    invoke-direct {v0, v2}, Logs;->i(Landroid/view/View;)V

    iget-object v3, v0, Logs;->t:Lwyx;

    .line 90
    invoke-virtual {v3, v12}, Lwyx;->get(I)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Ljava/lang/String;

    invoke-direct {v0, v2, v3}, Logs;->l(Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;Ljava/lang/String;)V

    .line 91
    invoke-direct {v0, v2}, Logs;->j(Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;)V

    .line 92
    invoke-virtual {v0, v1}, Logs;->d(Landroid/widget/LinearLayout;)V

    iget-object v1, v0, Logs;->b:Landroid/widget/LinearLayout;

    iget-object v2, v0, Logs;->c:Landroid/widget/LinearLayout;

    .line 93
    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    :cond_1b
    iget-object v1, v0, Logs;->r:Landroid/widget/FrameLayout;

    iget-object v2, v0, Logs;->b:Landroid/widget/LinearLayout;

    .line 94
    invoke-virtual {v1, v2}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;)V

    iget-object v1, v0, Logs;->r:Landroid/widget/FrameLayout;

    .line 95
    invoke-super {v0, v1}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;)V

    return-void
.end method

.method private static e(ZII)I
    .locals 1

    .line 1
    const/4 v0, -0x1

    .line 2
    if-eq p2, v0, :cond_1

    .line 3
    .line 4
    if-eqz p0, :cond_0

    .line 5
    .line 6
    if-nez p1, :cond_1

    .line 7
    .line 8
    sget-object p0, Logs;->o:Lxyw;

    .line 9
    .line 10
    invoke-virtual {p0, p2}, Lxyw;->a(I)I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    if-eqz p1, :cond_1

    .line 16
    .line 17
    sget-object p0, Logs;->o:Lxyw;

    .line 18
    .line 19
    invoke-virtual {p0, p2}, Lxyw;->a(I)I

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    const p0, 0x7f140322

    .line 25
    .line 26
    .line 27
    :goto_0
    return p0
.end method

.method private final f(Landroid/content/Context;II)Landroid/graphics/drawable/Drawable;
    .locals 8

    .line 1
    invoke-static {}, Lofn;->b()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v0, :cond_4

    .line 8
    .line 9
    invoke-direct {p0}, Logs;->g()Lxyw;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    if-eqz v0, :cond_2

    .line 14
    .line 15
    if-ltz p2, :cond_2

    .line 16
    .line 17
    iget v3, v0, Lxyw;->d:I

    .line 18
    .line 19
    if-ge p2, v3, :cond_2

    .line 20
    .line 21
    iget v3, p0, Logs;->d:I

    .line 22
    .line 23
    mul-int/2addr v3, p3

    .line 24
    add-int/2addr v3, p3

    .line 25
    iget-object v4, p0, Logs;->t:Lwyx;

    .line 26
    .line 27
    const/4 v5, 0x1

    .line 28
    add-int/2addr v3, v5

    .line 29
    invoke-virtual {v4}, Lwyx;->size()I

    .line 30
    .line 31
    .line 32
    move-result v4

    .line 33
    if-ge v3, v4, :cond_2

    .line 34
    .line 35
    iget-object v4, p0, Logs;->t:Lwyx;

    .line 36
    .line 37
    invoke-virtual {v4, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    check-cast v3, Ljava/lang/String;

    .line 42
    .line 43
    invoke-virtual {p0}, Logs;->getResources()Landroid/content/res/Resources;

    .line 44
    .line 45
    .line 46
    move-result-object v4

    .line 47
    invoke-virtual {v0, p2}, Lxyw;->a(I)I

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 52
    .line 53
    .line 54
    move-result-object v6

    .line 55
    sget-object v7, Lbkw;->a:Ljava/util/WeakHashMap;

    .line 56
    .line 57
    invoke-virtual {v4, v0, v6}, Landroid/content/res/Resources;->getDrawable(ILandroid/content/res/Resources$Theme;)Landroid/graphics/drawable/Drawable;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    const/16 v4, 0xc0

    .line 62
    .line 63
    if-eqz v0, :cond_0

    .line 64
    .line 65
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->getIntrinsicWidth()I

    .line 66
    .line 67
    .line 68
    move-result v6

    .line 69
    if-lez v6, :cond_0

    .line 70
    .line 71
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->getIntrinsicWidth()I

    .line 72
    .line 73
    .line 74
    move-result v6

    .line 75
    goto :goto_0

    .line 76
    :cond_0
    move v6, v4

    .line 77
    :goto_0
    if-eqz v0, :cond_1

    .line 78
    .line 79
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->getIntrinsicHeight()I

    .line 80
    .line 81
    .line 82
    move-result v7

    .line 83
    if-lez v7, :cond_1

    .line 84
    .line 85
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->getIntrinsicHeight()I

    .line 86
    .line 87
    .line 88
    move-result v4

    .line 89
    :cond_1
    new-instance v7, Logq;

    .line 90
    .line 91
    invoke-direct {v7, v3, v6, v4}, Logq;-><init>(Ljava/lang/String;II)V

    .line 92
    .line 93
    .line 94
    if-eqz v0, :cond_3

    .line 95
    .line 96
    new-instance v3, Landroid/graphics/drawable/LayerDrawable;

    .line 97
    .line 98
    const/4 v4, 0x2

    .line 99
    new-array v4, v4, [Landroid/graphics/drawable/Drawable;

    .line 100
    .line 101
    aput-object v7, v4, v1

    .line 102
    .line 103
    aput-object v0, v4, v5

    .line 104
    .line 105
    invoke-direct {v3, v4}, Landroid/graphics/drawable/LayerDrawable;-><init>([Landroid/graphics/drawable/Drawable;)V

    .line 106
    .line 107
    .line 108
    move-object v7, v3

    .line 109
    goto :goto_1

    .line 110
    :cond_2
    move-object v7, v2

    .line 111
    :cond_3
    :goto_1
    if-eqz v7, :cond_4

    .line 112
    .line 113
    move-object v2, v7

    .line 114
    goto :goto_2

    .line 115
    :cond_4
    sget-object v0, Logs;->k:Lwze;

    .line 116
    .line 117
    iget-object v3, p0, Logs;->t:Lwyx;

    .line 118
    .line 119
    invoke-virtual {v3, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    move-result-object v1

    .line 123
    invoke-virtual {v0, v1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object v0

    .line 127
    check-cast v0, Lxyw;

    .line 128
    .line 129
    if-eqz v0, :cond_5

    .line 130
    .line 131
    new-instance v1, Landroid/view/ContextThemeWrapper;

    .line 132
    .line 133
    sget-object v2, Logs;->j:Lxyw;

    .line 134
    .line 135
    invoke-virtual {v2, p3}, Lxyw;->a(I)I

    .line 136
    .line 137
    .line 138
    move-result p3

    .line 139
    invoke-direct {v1, p1, p3}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 140
    .line 141
    .line 142
    invoke-virtual {p0}, Logs;->getResources()Landroid/content/res/Resources;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    invoke-virtual {v0, p2}, Lxyw;->a(I)I

    .line 147
    .line 148
    .line 149
    move-result p1

    .line 150
    invoke-virtual {v1}, Landroid/view/ContextThemeWrapper;->getTheme()Landroid/content/res/Resources$Theme;

    .line 151
    .line 152
    .line 153
    move-result-object p2

    .line 154
    sget-object p3, Lbkw;->a:Ljava/util/WeakHashMap;

    .line 155
    .line 156
    invoke-virtual {p0, p1, p2}, Landroid/content/res/Resources;->getDrawable(ILandroid/content/res/Resources$Theme;)Landroid/graphics/drawable/Drawable;

    .line 157
    .line 158
    .line 159
    move-result-object v2

    .line 160
    :cond_5
    :goto_2
    return-object v2
.end method

.method private final g()Lxyw;
    .locals 2

    .line 1
    sget-object v0, Logs;->l:Lwze;

    .line 2
    .line 3
    iget-object p0, p0, Logs;->t:Lwyx;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-virtual {p0, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-virtual {v0, p0}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    check-cast p0, Logr;

    .line 15
    .line 16
    if-nez p0, :cond_0

    .line 17
    .line 18
    const/4 p0, 0x0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    invoke-static {}, Lofn;->a()Lofl;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    sget-object v1, Lofl;->c:Lofl;

    .line 25
    .line 26
    if-ne v0, v1, :cond_1

    .line 27
    .line 28
    iget-object p0, p0, Logr;->b:Lxyw;

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_1
    iget-object p0, p0, Logr;->a:Lxyw;

    .line 32
    .line 33
    :goto_0
    return-object p0
.end method

.method private static h(Landroid/content/Context;II)Ljava/lang/String;
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-static {v0, p1, p2}, Logs;->e(ZII)I

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    invoke-virtual {p0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    const/4 v2, 0x2

    .line 11
    new-array v2, v2, [Ljava/lang/Object;

    .line 12
    .line 13
    const/4 v3, 0x0

    .line 14
    aput-object v1, v2, v3

    .line 15
    .line 16
    invoke-static {v3, p1, p2}, Logs;->e(ZII)I

    .line 17
    .line 18
    .line 19
    move-result p1

    .line 20
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    aput-object p1, v2, v0

    .line 25
    .line 26
    const p1, 0x7f140323

    .line 27
    .line 28
    .line 29
    invoke-virtual {p0, p1, v2}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    return-object p0
.end method

.method private final i(Landroid/view/View;)V
    .locals 3

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Landroid/widget/LinearLayout$LayoutParams;

    .line 6
    .line 7
    iget v1, p0, Logs;->u:I

    .line 8
    .line 9
    iget v2, p0, Logs;->d:I

    .line 10
    .line 11
    mul-int/2addr v1, v2

    .line 12
    div-int/lit8 v1, v1, 0x2

    .line 13
    .line 14
    iput v1, v0, Landroid/widget/LinearLayout$LayoutParams;->width:I

    .line 15
    .line 16
    iget p0, p0, Logs;->v:I

    .line 17
    .line 18
    iput p0, v0, Landroid/widget/LinearLayout$LayoutParams;->height:I

    .line 19
    .line 20
    invoke-virtual {p1, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method private final j(Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;)V
    .locals 2

    .line 1
    invoke-static {}, Lofn;->b()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->getPaddingTop()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->getPaddingBottom()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    add-int/2addr v0, v1

    .line 16
    iget p0, p0, Logs;->v:I

    .line 17
    .line 18
    sub-int/2addr p0, v0

    .line 19
    int-to-float p0, p0

    .line 20
    const v0, 0x3f5aaaab

    .line 21
    .line 22
    .line 23
    mul-float/2addr p0, v0

    .line 24
    invoke-virtual {p1, p0}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->d(F)V

    .line 25
    .line 26
    .line 27
    :cond_0
    return-void
.end method

.method private final k(Landroid/view/View;)V
    .locals 2

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Landroid/widget/LinearLayout$LayoutParams;

    .line 6
    .line 7
    iget v1, p0, Logs;->u:I

    .line 8
    .line 9
    iput v1, v0, Landroid/widget/LinearLayout$LayoutParams;->width:I

    .line 10
    .line 11
    iget p0, p0, Logs;->v:I

    .line 12
    .line 13
    iput p0, v0, Landroid/widget/LinearLayout$LayoutParams;->height:I

    .line 14
    .line 15
    invoke-virtual {p1, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method private final l(Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;Ljava/lang/String;)V
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->setClickable(Z)V

    .line 3
    .line 4
    .line 5
    invoke-static {}, Loip;->a()Loio;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-virtual {v1, p2}, Loio;->d(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    iget-object v2, p0, Logs;->q:Loip;

    .line 13
    .line 14
    iget v3, v2, Loip;->d:I

    .line 15
    .line 16
    invoke-virtual {v1, v3}, Loio;->b(I)V

    .line 17
    .line 18
    .line 19
    iget v3, v2, Loip;->c:I

    .line 20
    .line 21
    invoke-virtual {v1, v3}, Loio;->h(I)V

    .line 22
    .line 23
    .line 24
    iget v2, v2, Loip;->e:I

    .line 25
    .line 26
    invoke-virtual {v1, v2}, Loio;->c(I)V

    .line 27
    .line 28
    .line 29
    sget-object v2, Lxed;->a:Lwyx;

    .line 30
    .line 31
    invoke-virtual {v1, v2}, Loio;->i(Lwyx;)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v1, v0}, Loio;->e(Z)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v1}, Loio;->a()Loip;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    new-instance v2, Loio;

    .line 42
    .line 43
    invoke-direct {v2, v1}, Loio;-><init>(Loip;)V

    .line 44
    .line 45
    .line 46
    iget-object v1, p0, Logs;->y:Ljava/lang/CharSequence;

    .line 47
    .line 48
    const/4 v3, 0x0

    .line 49
    if-eqz v1, :cond_0

    .line 50
    .line 51
    invoke-virtual {p2, v1}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    .line 52
    .line 53
    .line 54
    move-result p2

    .line 55
    if-nez p2, :cond_1

    .line 56
    .line 57
    :cond_0
    move v0, v3

    .line 58
    :cond_1
    invoke-virtual {v2, v0}, Loio;->g(Z)V

    .line 59
    .line 60
    .line 61
    invoke-virtual {v2}, Loio;->a()Loip;

    .line 62
    .line 63
    .line 64
    move-result-object p2

    .line 65
    invoke-virtual {p1, p2}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->e(Loip;)V

    .line 66
    .line 67
    .line 68
    iget p2, p0, Logs;->w:F

    .line 69
    .line 70
    const/4 v0, 0x0

    .line 71
    cmpl-float v0, p2, v0

    .line 72
    .line 73
    if-lez v0, :cond_2

    .line 74
    .line 75
    invoke-virtual {p1, p2}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->d(F)V

    .line 76
    .line 77
    .line 78
    :cond_2
    iget-object p2, p0, Logs;->s:Landroid/view/View$OnClickListener;

    .line 79
    .line 80
    invoke-virtual {p1, p2}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 81
    .line 82
    .line 83
    iget-object p0, p0, Logs;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 84
    .line 85
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object p2

    .line 89
    if-nez p2, :cond_3

    .line 90
    .line 91
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 92
    .line 93
    .line 94
    :cond_3
    return-void
.end method

.method private final m(Landroid/content/Context;Landroid/widget/LinearLayout;Landroid/graphics/drawable/Drawable;Ljava/lang/String;Landroid/content/res/ColorStateList;)V
    .locals 1

    .line 1
    const v0, 0x7f0e00de

    .line 2
    .line 3
    .line 4
    invoke-static {p1, v0, p2}, Logs;->inflate(Landroid/content/Context;ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    const/4 p1, 0x1

    .line 8
    invoke-virtual {p2, p1}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    check-cast p1, Landroid/widget/ImageView;

    .line 13
    .line 14
    invoke-direct {p0, p1}, Logs;->i(Landroid/view/View;)V

    .line 15
    .line 16
    .line 17
    invoke-static {}, Lofn;->b()Z

    .line 18
    .line 19
    .line 20
    move-result p2

    .line 21
    if-nez p2, :cond_0

    .line 22
    .line 23
    invoke-virtual {p0}, Logs;->getResources()Landroid/content/res/Resources;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    const p2, 0x7f07015e

    .line 28
    .line 29
    .line 30
    invoke-virtual {p0, p2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 31
    .line 32
    .line 33
    move-result p0

    .line 34
    const/4 p2, 0x0

    .line 35
    invoke-virtual {p1, p2, p0, p2, p0}, Landroid/widget/ImageView;->setPadding(IIII)V

    .line 36
    .line 37
    .line 38
    :cond_0
    invoke-virtual {p1, p3}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {p1, p4}, Landroid/widget/ImageView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {p1, p5}, Landroid/widget/ImageView;->setImageTintList(Landroid/content/res/ColorStateList;)V

    .line 45
    .line 46
    .line 47
    return-void
.end method

.method private static n(Landroid/view/View;F)V
    .locals 4

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getPaddingStart()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    int-to-float v0, v0

    .line 6
    invoke-virtual {p0}, Landroid/view/View;->getPaddingTop()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    int-to-float v1, v1

    .line 11
    invoke-virtual {p0}, Landroid/view/View;->getPaddingEnd()I

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    int-to-float v2, v2

    .line 16
    invoke-virtual {p0}, Landroid/view/View;->getPaddingBottom()I

    .line 17
    .line 18
    .line 19
    move-result v3

    .line 20
    int-to-float v3, v3

    .line 21
    mul-float/2addr v3, p1

    .line 22
    mul-float/2addr v2, p1

    .line 23
    mul-float/2addr v1, p1

    .line 24
    mul-float/2addr v0, p1

    .line 25
    float-to-int p1, v0

    .line 26
    float-to-int v0, v1

    .line 27
    float-to-int v1, v2

    .line 28
    float-to-int v2, v3

    .line 29
    invoke-virtual {p0, p1, v0, v1, v2}, Landroid/view/View;->setPaddingRelative(IIII)V

    .line 30
    .line 31
    .line 32
    return-void
.end method

.method private final o()Z
    .locals 1

    .line 1
    iget p0, p0, Logs;->f:I

    .line 2
    .line 3
    const/4 v0, -0x1

    .line 4
    if-eq p0, v0, :cond_0

    .line 5
    .line 6
    const/4 p0, 0x1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return p0
.end method

.method private final p()Z
    .locals 1

    .line 1
    iget p0, p0, Logs;->g:I

    .line 2
    .line 3
    const/4 v0, -0x1

    .line 4
    if-eq p0, v0, :cond_0

    .line 5
    .line 6
    const/4 p0, 0x1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return p0
.end method


# virtual methods
.method public final a()I
    .locals 2

    .line 1
    iget v0, p0, Logs;->z:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    const/4 v1, 0x4

    .line 7
    if-eq v0, v1, :cond_0

    .line 8
    .line 9
    iget v0, p0, Logs;->e:I

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget v0, p0, Logs;->e:I

    .line 13
    .line 14
    add-int/lit8 v0, v0, 0x1

    .line 15
    .line 16
    :goto_0
    iget v1, p0, Logs;->v:I

    .line 17
    .line 18
    mul-int/2addr v0, v1

    .line 19
    iget-object v1, p0, Logs;->b:Landroid/widget/LinearLayout;

    .line 20
    .line 21
    invoke-virtual {v1}, Landroid/widget/LinearLayout;->getPaddingTop()I

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    add-int/2addr v0, v1

    .line 26
    iget-object v1, p0, Logs;->b:Landroid/widget/LinearLayout;

    .line 27
    .line 28
    invoke-virtual {v1}, Landroid/widget/LinearLayout;->getPaddingBottom()I

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    add-int/2addr v0, v1

    .line 33
    iget-object v1, p0, Logs;->r:Landroid/widget/FrameLayout;

    .line 34
    .line 35
    invoke-virtual {v1}, Landroid/widget/FrameLayout;->getPaddingTop()I

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    add-int/2addr v0, v1

    .line 40
    iget-object p0, p0, Logs;->r:Landroid/widget/FrameLayout;

    .line 41
    .line 42
    invoke-virtual {p0}, Landroid/widget/FrameLayout;->getPaddingBottom()I

    .line 43
    .line 44
    .line 45
    move-result p0

    .line 46
    add-int/2addr v0, p0

    .line 47
    return v0
.end method

.method public final b()I
    .locals 2

    .line 1
    iget v0, p0, Logs;->d:I

    .line 2
    .line 3
    iget v1, p0, Logs;->u:I

    .line 4
    .line 5
    mul-int/2addr v0, v1

    .line 6
    iget-object v1, p0, Logs;->b:Landroid/widget/LinearLayout;

    .line 7
    .line 8
    invoke-virtual {v1}, Landroid/widget/LinearLayout;->getPaddingStart()I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    add-int/2addr v0, v1

    .line 13
    iget-object v1, p0, Logs;->b:Landroid/widget/LinearLayout;

    .line 14
    .line 15
    invoke-virtual {v1}, Landroid/widget/LinearLayout;->getPaddingEnd()I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    add-int/2addr v0, v1

    .line 20
    iget-object v1, p0, Logs;->r:Landroid/widget/FrameLayout;

    .line 21
    .line 22
    invoke-virtual {v1}, Landroid/widget/FrameLayout;->getPaddingStart()I

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    add-int/2addr v0, v1

    .line 27
    iget-object p0, p0, Logs;->r:Landroid/widget/FrameLayout;

    .line 28
    .line 29
    invoke-virtual {p0}, Landroid/widget/FrameLayout;->getPaddingEnd()I

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    add-int/2addr v0, p0

    .line 34
    return v0
.end method

.method public final c(IIZLandroid/widget/LinearLayout;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Logs;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const v1, 0x7f0e00df

    .line 6
    .line 7
    .line 8
    invoke-static {v0, v1, p4}, Logs;->inflate(Landroid/content/Context;ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 9
    .line 10
    .line 11
    invoke-virtual {p4, p2}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;

    .line 12
    .line 13
    .line 14
    move-result-object p4

    .line 15
    check-cast p4, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 16
    .line 17
    shl-int/lit8 p1, p1, 0x1

    .line 18
    .line 19
    iget v0, p0, Logs;->d:I

    .line 20
    .line 21
    if-nez p3, :cond_0

    .line 22
    .line 23
    add-int/lit8 p1, p1, 0x1

    .line 24
    .line 25
    :cond_0
    mul-int/2addr p1, v0

    .line 26
    add-int/2addr p1, p2

    .line 27
    iget-object p2, p0, Logs;->t:Lwyx;

    .line 28
    .line 29
    invoke-virtual {p2}, Lwyx;->size()I

    .line 30
    .line 31
    .line 32
    move-result p2

    .line 33
    if-lt p1, p2, :cond_1

    .line 34
    .line 35
    const/4 p1, 0x4

    .line 36
    invoke-virtual {p4, p1}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->setVisibility(I)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_1
    iget-object p2, p0, Logs;->t:Lwyx;

    .line 41
    .line 42
    invoke-virtual {p2, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    check-cast p1, Ljava/lang/String;

    .line 47
    .line 48
    invoke-direct {p0, p4, p1}, Logs;->l(Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    :goto_0
    invoke-direct {p0, p4}, Logs;->k(Landroid/view/View;)V

    .line 52
    .line 53
    .line 54
    return-void
.end method

.method public final d(Landroid/widget/LinearLayout;)V
    .locals 10

    .line 1
    if-eqz p1, :cond_a

    .line 2
    .line 3
    invoke-virtual {p1}, Landroid/widget/LinearLayout;->getChildCount()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x2

    .line 8
    if-lez v0, :cond_0

    .line 9
    .line 10
    if-le v0, v1, :cond_1

    .line 11
    .line 12
    :cond_0
    sget-object v2, Logs;->i:Lxhg;

    .line 13
    .line 14
    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    check-cast v2, Lxhd;

    .line 19
    .line 20
    const/16 v3, 0x27e

    .line 21
    .line 22
    const-string v4, "EmojiPickerPopupView.java"

    .line 23
    .line 24
    const-string v5, "com/google/android/libraries/inputmethod/emoji/picker/EmojiPickerPopupView"

    .line 25
    .line 26
    const-string v6, "processResultEmojiForRectangleLayout"

    .line 27
    .line 28
    invoke-interface {v2, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    check-cast v2, Lxhd;

    .line 33
    .line 34
    const-string v3, "processResultEmojiForRectangleLayout(): unexpected emoji result row size"

    .line 35
    .line 36
    invoke-interface {v2, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    :cond_1
    const/4 v2, 0x1

    .line 40
    if-ne v0, v1, :cond_2

    .line 41
    .line 42
    invoke-virtual {p1, v2}, Landroid/widget/LinearLayout;->removeViewAt(I)V

    .line 43
    .line 44
    .line 45
    :cond_2
    invoke-virtual {p0}, Logs;->getContext()Landroid/content/Context;

    .line 46
    .line 47
    .line 48
    move-result-object v4

    .line 49
    invoke-direct {p0}, Logs;->o()Z

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    if-eqz v0, :cond_3

    .line 54
    .line 55
    invoke-direct {p0}, Logs;->p()Z

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    if-eqz v0, :cond_3

    .line 60
    .line 61
    const v0, 0x7f0e00df

    .line 62
    .line 63
    .line 64
    invoke-static {v4, v0, p1}, Logs;->inflate(Landroid/content/Context;ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 65
    .line 66
    .line 67
    invoke-virtual {p1, v2}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    check-cast p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 72
    .line 73
    invoke-direct {p0, p1}, Logs;->i(Landroid/view/View;)V

    .line 74
    .line 75
    .line 76
    iget-object v0, p0, Logs;->t:Lwyx;

    .line 77
    .line 78
    iget v1, p0, Logs;->f:I

    .line 79
    .line 80
    iget v3, p0, Logs;->d:I

    .line 81
    .line 82
    mul-int/2addr v1, v3

    .line 83
    iget v3, p0, Logs;->g:I

    .line 84
    .line 85
    add-int/2addr v1, v3

    .line 86
    add-int/2addr v1, v2

    .line 87
    invoke-virtual {v0, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    check-cast v0, Ljava/lang/String;

    .line 92
    .line 93
    invoke-direct {p0, p1, v0}, Logs;->l(Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    invoke-direct {p0, p1}, Logs;->j(Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;)V

    .line 97
    .line 98
    .line 99
    return-void

    .line 100
    :cond_3
    invoke-direct {p0}, Logs;->o()Z

    .line 101
    .line 102
    .line 103
    move-result v0

    .line 104
    const/4 v3, 0x0

    .line 105
    if-eqz v0, :cond_4

    .line 106
    .line 107
    iget v0, p0, Logs;->f:I

    .line 108
    .line 109
    invoke-direct {p0, v4, v3, v0}, Logs;->f(Landroid/content/Context;II)Landroid/graphics/drawable/Drawable;

    .line 110
    .line 111
    .line 112
    move-result-object v6

    .line 113
    iget v0, p0, Logs;->f:I

    .line 114
    .line 115
    invoke-static {v4, v3, v0}, Logs;->h(Landroid/content/Context;II)Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object v7

    .line 119
    const/4 v8, 0x0

    .line 120
    move-object v3, p0

    .line 121
    move-object v5, p1

    .line 122
    invoke-direct/range {v3 .. v8}, Logs;->m(Landroid/content/Context;Landroid/widget/LinearLayout;Landroid/graphics/drawable/Drawable;Ljava/lang/String;Landroid/content/res/ColorStateList;)V

    .line 123
    .line 124
    .line 125
    goto :goto_1

    .line 126
    :cond_4
    move v5, v3

    .line 127
    move-object v3, p0

    .line 128
    move p0, v5

    .line 129
    move-object v5, p1

    .line 130
    invoke-direct {v3}, Logs;->p()Z

    .line 131
    .line 132
    .line 133
    move-result p1

    .line 134
    if-eqz p1, :cond_5

    .line 135
    .line 136
    iget p0, v3, Logs;->g:I

    .line 137
    .line 138
    invoke-direct {v3, v4, v2, p0}, Logs;->f(Landroid/content/Context;II)Landroid/graphics/drawable/Drawable;

    .line 139
    .line 140
    .line 141
    move-result-object v6

    .line 142
    iget p0, v3, Logs;->g:I

    .line 143
    .line 144
    invoke-static {v4, v2, p0}, Logs;->h(Landroid/content/Context;II)Ljava/lang/String;

    .line 145
    .line 146
    .line 147
    move-result-object v7

    .line 148
    const/4 v8, 0x0

    .line 149
    invoke-direct/range {v3 .. v8}, Logs;->m(Landroid/content/Context;Landroid/widget/LinearLayout;Landroid/graphics/drawable/Drawable;Ljava/lang/String;Landroid/content/res/ColorStateList;)V

    .line 150
    .line 151
    .line 152
    goto :goto_1

    .line 153
    :cond_5
    invoke-static {}, Lofn;->b()Z

    .line 154
    .line 155
    .line 156
    move-result p1

    .line 157
    const/4 v0, 0x0

    .line 158
    if-eqz p1, :cond_7

    .line 159
    .line 160
    invoke-direct {v3}, Logs;->g()Lxyw;

    .line 161
    .line 162
    .line 163
    move-result-object p1

    .line 164
    if-eqz p1, :cond_7

    .line 165
    .line 166
    iget v6, p1, Lxyw;->d:I

    .line 167
    .line 168
    if-lt v6, v1, :cond_7

    .line 169
    .line 170
    invoke-virtual {v3}, Logs;->getResources()Landroid/content/res/Resources;

    .line 171
    .line 172
    .line 173
    move-result-object v6

    .line 174
    invoke-virtual {p1, p0}, Lxyw;->a(I)I

    .line 175
    .line 176
    .line 177
    move-result v7

    .line 178
    invoke-virtual {v4}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 179
    .line 180
    .line 181
    move-result-object v8

    .line 182
    sget-object v9, Lbkw;->a:Ljava/util/WeakHashMap;

    .line 183
    .line 184
    invoke-virtual {v6, v7, v8}, Landroid/content/res/Resources;->getDrawable(ILandroid/content/res/Resources$Theme;)Landroid/graphics/drawable/Drawable;

    .line 185
    .line 186
    .line 187
    move-result-object v6

    .line 188
    invoke-virtual {v3}, Logs;->getResources()Landroid/content/res/Resources;

    .line 189
    .line 190
    .line 191
    move-result-object v7

    .line 192
    invoke-virtual {p1, v2}, Lxyw;->a(I)I

    .line 193
    .line 194
    .line 195
    move-result p1

    .line 196
    invoke-virtual {v4}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 197
    .line 198
    .line 199
    move-result-object v8

    .line 200
    invoke-virtual {v7, p1, v8}, Landroid/content/res/Resources;->getDrawable(ILandroid/content/res/Resources$Theme;)Landroid/graphics/drawable/Drawable;

    .line 201
    .line 202
    .line 203
    move-result-object p1

    .line 204
    if-eqz p1, :cond_8

    .line 205
    .line 206
    if-eqz v6, :cond_6

    .line 207
    .line 208
    new-instance v7, Landroid/graphics/drawable/LayerDrawable;

    .line 209
    .line 210
    new-array v1, v1, [Landroid/graphics/drawable/Drawable;

    .line 211
    .line 212
    aput-object p1, v1, p0

    .line 213
    .line 214
    aput-object v6, v1, v2

    .line 215
    .line 216
    invoke-direct {v7, v1}, Landroid/graphics/drawable/LayerDrawable;-><init>([Landroid/graphics/drawable/Drawable;)V

    .line 217
    .line 218
    .line 219
    move-object v6, v7

    .line 220
    goto :goto_0

    .line 221
    :cond_6
    move-object v6, p1

    .line 222
    goto :goto_0

    .line 223
    :cond_7
    move-object v6, v0

    .line 224
    :cond_8
    :goto_0
    if-nez v6, :cond_9

    .line 225
    .line 226
    invoke-direct {v3, v4, p0, p0}, Logs;->f(Landroid/content/Context;II)Landroid/graphics/drawable/Drawable;

    .line 227
    .line 228
    .line 229
    move-result-object v6

    .line 230
    const p0, -0x777778

    .line 231
    .line 232
    .line 233
    invoke-static {p0}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    .line 234
    .line 235
    .line 236
    move-result-object v0

    .line 237
    :cond_9
    move-object v8, v0

    .line 238
    iget p0, v3, Logs;->f:I

    .line 239
    .line 240
    invoke-static {v4, p0, p0}, Logs;->h(Landroid/content/Context;II)Ljava/lang/String;

    .line 241
    .line 242
    .line 243
    move-result-object v7

    .line 244
    invoke-direct/range {v3 .. v8}, Logs;->m(Landroid/content/Context;Landroid/widget/LinearLayout;Landroid/graphics/drawable/Drawable;Ljava/lang/String;Landroid/content/res/ColorStateList;)V

    .line 245
    .line 246
    .line 247
    :cond_a
    :goto_1
    return-void
.end method
