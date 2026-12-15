.class final Lagf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labug;


# instance fields
.field private final a:Lagg;

.field private final b:I


# direct methods
.method public constructor <init>(Lagg;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lagf;->a:Lagg;

    .line 5
    .line 6
    iput p2, p0, Lagf;->b:I

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lagf;->b:I

    .line 4
    .line 5
    const-string v2, "cameraPipeLifetime"

    .line 6
    .line 7
    const-string v3, "threads"

    .line 8
    .line 9
    const/4 v4, 0x0

    .line 10
    packed-switch v1, :pswitch_data_0

    .line 11
    .line 12
    .line 13
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 14
    .line 15
    new-instance v1, Laalt;

    .line 16
    .line 17
    iget-object v2, v0, Lagg;->B:Labug;

    .line 18
    .line 19
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    check-cast v2, Lya;

    .line 24
    .line 25
    iget-object v3, v0, Lagg;->d:Labug;

    .line 26
    .line 27
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    check-cast v3, Lzpm;

    .line 32
    .line 33
    iget-object v4, v0, Lagg;->c:Labug;

    .line 34
    .line 35
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v4

    .line 39
    check-cast v4, Laik;

    .line 40
    .line 41
    iget-object v0, v0, Lagg;->b:Labug;

    .line 42
    .line 43
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    check-cast v0, Ladds;

    .line 48
    .line 49
    invoke-direct {v1, v2, v3, v4, v0}, Laalt;-><init>(Lya;Lzpm;Laik;Ladds;)V

    .line 50
    .line 51
    .line 52
    goto/16 :goto_0

    .line 53
    .line 54
    :pswitch_0
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 55
    .line 56
    iget-object v0, v0, Lagg;->D:Lsl;

    .line 57
    .line 58
    iget-object v0, v0, Lsl;->a:Ljava/lang/Object;

    .line 59
    .line 60
    check-cast v0, Lzn;

    .line 61
    .line 62
    iget-object v0, v0, Lzn;->e:Lya;

    .line 63
    .line 64
    return-object v0

    .line 65
    :pswitch_1
    new-instance v0, Lagq;

    .line 66
    .line 67
    invoke-direct {v0, v4, v4}, Lagq;-><init>([B[B)V

    .line 68
    .line 69
    .line 70
    return-object v0

    .line 71
    :pswitch_2
    new-instance v0, Lzw;

    .line 72
    .line 73
    invoke-direct {v0}, Lzw;-><init>()V

    .line 74
    .line 75
    .line 76
    return-object v0

    .line 77
    :pswitch_3
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 78
    .line 79
    invoke-virtual {v0}, Lagg;->a()Landroid/content/Context;

    .line 80
    .line 81
    .line 82
    iget-object v1, v0, Lagg;->d:Labug;

    .line 83
    .line 84
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v1

    .line 88
    check-cast v1, Lzpm;

    .line 89
    .line 90
    iget-object v0, v0, Lagg;->w:Labug;

    .line 91
    .line 92
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    check-cast v0, Lmbk;

    .line 97
    .line 98
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    const-string v1, "cameraBackends"

    .line 102
    .line 103
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    new-instance v0, Laij;

    .line 107
    .line 108
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 109
    .line 110
    .line 111
    return-object v0

    .line 112
    :pswitch_4
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 113
    .line 114
    new-instance v1, Lbfo;

    .line 115
    .line 116
    invoke-direct {v1, v0}, Lbfo;-><init>(Lagg;)V

    .line 117
    .line 118
    .line 119
    goto/16 :goto_0

    .line 120
    .line 121
    :pswitch_5
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 122
    .line 123
    new-instance v1, Lado;

    .line 124
    .line 125
    iget-object v2, v0, Lagg;->d:Labug;

    .line 126
    .line 127
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v2

    .line 131
    check-cast v2, Lzpm;

    .line 132
    .line 133
    iget-object v0, v0, Lagg;->r:Labug;

    .line 134
    .line 135
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    check-cast v0, Lafu;

    .line 140
    .line 141
    invoke-direct {v1, v2, v0}, Lado;-><init>(Lzpm;Lafu;)V

    .line 142
    .line 143
    .line 144
    goto/16 :goto_0

    .line 145
    .line 146
    :pswitch_6
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 147
    .line 148
    new-instance v1, Lmbk;

    .line 149
    .line 150
    iget-object v2, v0, Lagg;->d:Labug;

    .line 151
    .line 152
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 153
    .line 154
    .line 155
    move-result-object v2

    .line 156
    check-cast v2, Lzpm;

    .line 157
    .line 158
    iget-object v3, v0, Lagg;->c:Labug;

    .line 159
    .line 160
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    move-result-object v3

    .line 164
    check-cast v3, Laik;

    .line 165
    .line 166
    iget-object v0, v0, Lagg;->b:Labug;

    .line 167
    .line 168
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object v0

    .line 172
    check-cast v0, Ladds;

    .line 173
    .line 174
    invoke-direct {v1, v2, v3, v0}, Lmbk;-><init>(Lzpm;Laik;Ladds;)V

    .line 175
    .line 176
    .line 177
    goto/16 :goto_0

    .line 178
    .line 179
    :pswitch_7
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 180
    .line 181
    invoke-virtual {v0}, Lagg;->a()Landroid/content/Context;

    .line 182
    .line 183
    .line 184
    move-result-object v0

    .line 185
    const-string v1, "device_policy"

    .line 186
    .line 187
    invoke-virtual {v0, v1}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 188
    .line 189
    .line 190
    move-result-object v0

    .line 191
    new-instance v1, Lsl;

    .line 192
    .line 193
    const-string v2, "null cannot be cast to non-null type android.app.admin.DevicePolicyManager"

    .line 194
    .line 195
    invoke-static {v0, v2}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 196
    .line 197
    .line 198
    check-cast v0, Landroid/app/admin/DevicePolicyManager;

    .line 199
    .line 200
    invoke-direct {v1, v0}, Lsl;-><init>(Landroid/app/admin/DevicePolicyManager;)V

    .line 201
    .line 202
    .line 203
    goto/16 :goto_0

    .line 204
    .line 205
    :pswitch_8
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 206
    .line 207
    new-instance v1, Laeh;

    .line 208
    .line 209
    invoke-virtual {v0}, Lagg;->b()Lzm;

    .line 210
    .line 211
    .line 212
    move-result-object v2

    .line 213
    iget-object v0, v0, Lagg;->d:Labug;

    .line 214
    .line 215
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 216
    .line 217
    .line 218
    move-result-object v0

    .line 219
    check-cast v0, Lzpm;

    .line 220
    .line 221
    invoke-direct {v1, v2, v0}, Laeh;-><init>(Lzm;Lzpm;)V

    .line 222
    .line 223
    .line 224
    goto/16 :goto_0

    .line 225
    .line 226
    :pswitch_9
    new-instance v0, Ljz;

    .line 227
    .line 228
    invoke-direct {v0, v4}, Ljz;-><init>([S)V

    .line 229
    .line 230
    .line 231
    return-object v0

    .line 232
    :pswitch_a
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 233
    .line 234
    new-instance v1, Laef;

    .line 235
    .line 236
    iget-object v2, v0, Lagg;->h:Labug;

    .line 237
    .line 238
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 239
    .line 240
    .line 241
    move-result-object v2

    .line 242
    check-cast v2, Lzpm;

    .line 243
    .line 244
    iget-object v0, v0, Lagg;->m:Labug;

    .line 245
    .line 246
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 247
    .line 248
    .line 249
    move-result-object v0

    .line 250
    check-cast v0, Ljz;

    .line 251
    .line 252
    invoke-direct {v1, v2, v0}, Laef;-><init>(Lzpm;Ljz;)V

    .line 253
    .line 254
    .line 255
    goto/16 :goto_0

    .line 256
    .line 257
    :pswitch_b
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 258
    .line 259
    new-instance v1, Lafu;

    .line 260
    .line 261
    new-instance v2, Laeu;

    .line 262
    .line 263
    new-instance v3, Lapc;

    .line 264
    .line 265
    iget-object v11, v0, Lagg;->d:Labug;

    .line 266
    .line 267
    invoke-interface {v11}, Labug;->get()Ljava/lang/Object;

    .line 268
    .line 269
    .line 270
    move-result-object v4

    .line 271
    check-cast v4, Lzpm;

    .line 272
    .line 273
    iget-object v12, v0, Lagg;->e:Labug;

    .line 274
    .line 275
    invoke-direct {v3, v12, v4}, Lapc;-><init>(Lactd;Lzpm;)V

    .line 276
    .line 277
    .line 278
    iget-object v4, v0, Lagg;->h:Labug;

    .line 279
    .line 280
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 281
    .line 282
    .line 283
    move-result-object v4

    .line 284
    check-cast v4, Lzpm;

    .line 285
    .line 286
    iget-object v13, v0, Lagg;->k:Labug;

    .line 287
    .line 288
    invoke-interface {v13}, Labug;->get()Ljava/lang/Object;

    .line 289
    .line 290
    .line 291
    move-result-object v5

    .line 292
    check-cast v5, Laxn;

    .line 293
    .line 294
    iget-object v6, v0, Lagg;->n:Labug;

    .line 295
    .line 296
    invoke-interface {v6}, Labug;->get()Ljava/lang/Object;

    .line 297
    .line 298
    .line 299
    move-result-object v6

    .line 300
    check-cast v6, Laef;

    .line 301
    .line 302
    iget-object v7, v0, Lagg;->o:Labug;

    .line 303
    .line 304
    invoke-interface {v7}, Labug;->get()Ljava/lang/Object;

    .line 305
    .line 306
    .line 307
    move-result-object v7

    .line 308
    check-cast v7, Laeh;

    .line 309
    .line 310
    iget-object v14, v0, Lagg;->g:Labug;

    .line 311
    .line 312
    invoke-interface {v14}, Labug;->get()Ljava/lang/Object;

    .line 313
    .line 314
    .line 315
    move-result-object v8

    .line 316
    check-cast v8, Lagq;

    .line 317
    .line 318
    invoke-virtual {v0}, Lagg;->b()Lzm;

    .line 319
    .line 320
    .line 321
    move-result-object v9

    .line 322
    invoke-interface {v11}, Labug;->get()Ljava/lang/Object;

    .line 323
    .line 324
    .line 325
    move-result-object v10

    .line 326
    check-cast v10, Lzpm;

    .line 327
    .line 328
    invoke-direct/range {v2 .. v10}, Laeu;-><init>(Lapc;Lzpm;Laxn;Laef;Laeh;Lagq;Lzm;Lzpm;)V

    .line 329
    .line 330
    .line 331
    invoke-interface {v13}, Labug;->get()Ljava/lang/Object;

    .line 332
    .line 333
    .line 334
    move-result-object v3

    .line 335
    check-cast v3, Laxn;

    .line 336
    .line 337
    new-instance v4, Lcsv;

    .line 338
    .line 339
    invoke-interface {v11}, Labug;->get()Ljava/lang/Object;

    .line 340
    .line 341
    .line 342
    move-result-object v5

    .line 343
    check-cast v5, Lzpm;

    .line 344
    .line 345
    iget-object v6, v0, Lagg;->b:Labug;

    .line 346
    .line 347
    invoke-interface {v6}, Labug;->get()Ljava/lang/Object;

    .line 348
    .line 349
    .line 350
    move-result-object v6

    .line 351
    check-cast v6, Ladds;

    .line 352
    .line 353
    invoke-direct {v4, v12, v5, v6}, Lcsv;-><init>(Lactd;Lzpm;Ladds;)V

    .line 354
    .line 355
    .line 356
    invoke-interface {v14}, Labug;->get()Ljava/lang/Object;

    .line 357
    .line 358
    .line 359
    move-result-object v5

    .line 360
    check-cast v5, Lagq;

    .line 361
    .line 362
    iget-object v6, v0, Lagg;->p:Labug;

    .line 363
    .line 364
    invoke-interface {v6}, Labug;->get()Ljava/lang/Object;

    .line 365
    .line 366
    .line 367
    move-result-object v6

    .line 368
    check-cast v6, Lsl;

    .line 369
    .line 370
    iget-object v7, v0, Lagg;->q:Labug;

    .line 371
    .line 372
    invoke-interface {v7}, Labug;->get()Ljava/lang/Object;

    .line 373
    .line 374
    .line 375
    move-result-object v7

    .line 376
    check-cast v7, Lmbk;

    .line 377
    .line 378
    invoke-virtual {v0}, Lagg;->b()Lzm;

    .line 379
    .line 380
    .line 381
    move-result-object v8

    .line 382
    invoke-interface {v11}, Labug;->get()Ljava/lang/Object;

    .line 383
    .line 384
    .line 385
    move-result-object v0

    .line 386
    move-object v9, v0

    .line 387
    check-cast v9, Lzpm;

    .line 388
    .line 389
    invoke-direct/range {v1 .. v9}, Lafu;-><init>(Laeu;Laxn;Lcsv;Lagq;Lsl;Lmbk;Lzm;Lzpm;)V

    .line 390
    .line 391
    .line 392
    goto/16 :goto_0

    .line 393
    .line 394
    :pswitch_c
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 395
    .line 396
    new-instance v1, Laee;

    .line 397
    .line 398
    iget-object v2, v0, Lagg;->f:Labug;

    .line 399
    .line 400
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 401
    .line 402
    .line 403
    move-result-object v2

    .line 404
    check-cast v2, Lagr;

    .line 405
    .line 406
    iget-object v3, v0, Lagg;->r:Labug;

    .line 407
    .line 408
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 409
    .line 410
    .line 411
    move-result-object v3

    .line 412
    check-cast v3, Lafu;

    .line 413
    .line 414
    iget-object v4, v0, Lagg;->s:Labug;

    .line 415
    .line 416
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 417
    .line 418
    .line 419
    move-result-object v4

    .line 420
    check-cast v4, Ladm;

    .line 421
    .line 422
    iget-object v5, v0, Lagg;->k:Labug;

    .line 423
    .line 424
    invoke-interface {v5}, Labug;->get()Ljava/lang/Object;

    .line 425
    .line 426
    .line 427
    move-result-object v5

    .line 428
    check-cast v5, Laxn;

    .line 429
    .line 430
    iget-object v6, v0, Lagg;->o:Labug;

    .line 431
    .line 432
    invoke-interface {v6}, Labug;->get()Ljava/lang/Object;

    .line 433
    .line 434
    .line 435
    move-result-object v6

    .line 436
    check-cast v6, Laeh;

    .line 437
    .line 438
    iget-object v0, v0, Lagg;->d:Labug;

    .line 439
    .line 440
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 441
    .line 442
    .line 443
    move-result-object v0

    .line 444
    move-object v7, v0

    .line 445
    check-cast v7, Lzpm;

    .line 446
    .line 447
    invoke-direct/range {v1 .. v7}, Laee;-><init>(Lagr;Lafu;Ladm;Laxn;Laeh;Lzpm;)V

    .line 448
    .line 449
    .line 450
    goto/16 :goto_0

    .line 451
    .line 452
    :pswitch_d
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 453
    .line 454
    invoke-virtual {v0}, Lagg;->a()Landroid/content/Context;

    .line 455
    .line 456
    .line 457
    move-result-object v0

    .line 458
    new-instance v1, Lpqu;

    .line 459
    .line 460
    invoke-direct {v1, v0, v4}, Lpqu;-><init>(Landroid/content/Context;[C)V

    .line 461
    .line 462
    .line 463
    goto/16 :goto_0

    .line 464
    .line 465
    :pswitch_e
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 466
    .line 467
    new-instance v1, Laxn;

    .line 468
    .line 469
    iget-object v0, v0, Lagg;->j:Labug;

    .line 470
    .line 471
    invoke-direct {v1, v0}, Laxn;-><init>(Lactd;)V

    .line 472
    .line 473
    .line 474
    goto/16 :goto_0

    .line 475
    .line 476
    :pswitch_f
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 477
    .line 478
    invoke-virtual {v0}, Lagg;->a()Landroid/content/Context;

    .line 479
    .line 480
    .line 481
    move-result-object v0

    .line 482
    invoke-virtual {v0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 483
    .line 484
    .line 485
    move-result-object v0

    .line 486
    const-string v1, "getPackageManager(...)"

    .line 487
    .line 488
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 489
    .line 490
    .line 491
    invoke-static {v0}, Lzws;->l(Ljava/lang/Object;)V

    .line 492
    .line 493
    .line 494
    return-object v0

    .line 495
    :pswitch_10
    new-instance v0, Lagq;

    .line 496
    .line 497
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 498
    .line 499
    .line 500
    return-object v0

    .line 501
    :pswitch_11
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 502
    .line 503
    new-instance v1, Lagr;

    .line 504
    .line 505
    invoke-virtual {v0}, Lagg;->a()Landroid/content/Context;

    .line 506
    .line 507
    .line 508
    move-result-object v0

    .line 509
    invoke-direct {v1, v0}, Lagr;-><init>(Landroid/content/Context;)V

    .line 510
    .line 511
    .line 512
    goto/16 :goto_0

    .line 513
    .line 514
    :pswitch_12
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 515
    .line 516
    new-instance v1, Lzpm;

    .line 517
    .line 518
    invoke-virtual {v0}, Lagg;->a()Landroid/content/Context;

    .line 519
    .line 520
    .line 521
    move-result-object v2

    .line 522
    iget-object v3, v0, Lagg;->d:Labug;

    .line 523
    .line 524
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 525
    .line 526
    .line 527
    move-result-object v3

    .line 528
    check-cast v3, Lzpm;

    .line 529
    .line 530
    iget-object v4, v0, Lagg;->f:Labug;

    .line 531
    .line 532
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 533
    .line 534
    .line 535
    move-result-object v4

    .line 536
    check-cast v4, Lagr;

    .line 537
    .line 538
    iget-object v0, v0, Lagg;->g:Labug;

    .line 539
    .line 540
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 541
    .line 542
    .line 543
    move-result-object v0

    .line 544
    check-cast v0, Lagq;

    .line 545
    .line 546
    invoke-direct {v1, v2, v3, v4, v0}, Lzpm;-><init>(Landroid/content/Context;Lzpm;Lagr;Lagq;)V

    .line 547
    .line 548
    .line 549
    goto/16 :goto_0

    .line 550
    .line 551
    :pswitch_13
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 552
    .line 553
    invoke-virtual {v0}, Lagg;->a()Landroid/content/Context;

    .line 554
    .line 555
    .line 556
    move-result-object v0

    .line 557
    const-string v1, "camera"

    .line 558
    .line 559
    invoke-virtual {v0, v1}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 560
    .line 561
    .line 562
    move-result-object v0

    .line 563
    const-string v1, "null cannot be cast to non-null type android.hardware.camera2.CameraManager"

    .line 564
    .line 565
    invoke-static {v0, v1}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 566
    .line 567
    .line 568
    check-cast v0, Landroid/hardware/camera2/CameraManager;

    .line 569
    .line 570
    invoke-static {v0}, Lzws;->l(Ljava/lang/Object;)V

    .line 571
    .line 572
    .line 573
    return-object v0

    .line 574
    :pswitch_14
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 575
    .line 576
    new-instance v1, Ladl;

    .line 577
    .line 578
    iget-object v2, v0, Lagg;->h:Labug;

    .line 579
    .line 580
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 581
    .line 582
    .line 583
    move-result-object v2

    .line 584
    move-object v3, v2

    .line 585
    check-cast v3, Lzpm;

    .line 586
    .line 587
    iget-object v2, v0, Lagg;->d:Labug;

    .line 588
    .line 589
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 590
    .line 591
    .line 592
    move-result-object v2

    .line 593
    move-object v4, v2

    .line 594
    check-cast v4, Lzpm;

    .line 595
    .line 596
    invoke-virtual {v0}, Lagg;->a()Landroid/content/Context;

    .line 597
    .line 598
    .line 599
    iget-object v2, v0, Lagg;->i:Labug;

    .line 600
    .line 601
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 602
    .line 603
    .line 604
    move-result-object v2

    .line 605
    move-object v5, v2

    .line 606
    check-cast v5, Landroid/content/pm/PackageManager;

    .line 607
    .line 608
    iget-object v2, v0, Lagg;->k:Labug;

    .line 609
    .line 610
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 611
    .line 612
    .line 613
    move-result-object v2

    .line 614
    move-object v6, v2

    .line 615
    check-cast v6, Laxn;

    .line 616
    .line 617
    iget-object v2, v0, Lagg;->c:Labug;

    .line 618
    .line 619
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 620
    .line 621
    .line 622
    move-result-object v2

    .line 623
    move-object v8, v2

    .line 624
    check-cast v8, Laik;

    .line 625
    .line 626
    iget-object v2, v0, Lagg;->b:Labug;

    .line 627
    .line 628
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 629
    .line 630
    .line 631
    move-result-object v2

    .line 632
    move-object v9, v2

    .line 633
    check-cast v9, Ladds;

    .line 634
    .line 635
    iget-object v2, v0, Lagg;->e:Labug;

    .line 636
    .line 637
    iget-object v7, v0, Lagg;->l:Labug;

    .line 638
    .line 639
    invoke-direct/range {v1 .. v9}, Ladl;-><init>(Lactd;Lzpm;Lzpm;Landroid/content/pm/PackageManager;Laxn;Lactd;Laik;Ladds;)V

    .line 640
    .line 641
    .line 642
    goto/16 :goto_0

    .line 643
    .line 644
    :pswitch_15
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 645
    .line 646
    iget-object v1, v0, Lagg;->c:Labug;

    .line 647
    .line 648
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 649
    .line 650
    .line 651
    move-result-object v1

    .line 652
    check-cast v1, Laik;

    .line 653
    .line 654
    iget-object v3, v0, Lagg;->b:Labug;

    .line 655
    .line 656
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 657
    .line 658
    .line 659
    move-result-object v3

    .line 660
    check-cast v3, Ladds;

    .line 661
    .line 662
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 663
    .line 664
    .line 665
    const-string v2, "cameraPipeJob"

    .line 666
    .line 667
    invoke-static {v3, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 668
    .line 669
    .line 670
    new-instance v2, Ljava/util/ArrayList;

    .line 671
    .line 672
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 673
    .line 674
    .line 675
    sget-object v5, Lagl;->a:[I

    .line 676
    .line 677
    sget-object v5, Lagl;->b:Ljava/util/concurrent/ThreadFactory;

    .line 678
    .line 679
    const-string v6, "CXCP-IO-"

    .line 680
    .line 681
    invoke-static {v5, v6}, Lagl;->b(Ljava/util/concurrent/ThreadFactory;Ljava/lang/String;)Ljava/util/concurrent/ThreadFactory;

    .line 682
    .line 683
    .line 684
    move-result-object v6

    .line 685
    new-instance v7, Lagj;

    .line 686
    .line 687
    const/4 v8, -0x1

    .line 688
    invoke-direct {v7, v8, v6}, Lagj;-><init>(ILjava/util/concurrent/ThreadFactory;)V

    .line 689
    .line 690
    .line 691
    const/16 v6, 0x8

    .line 692
    .line 693
    invoke-static {v7, v6}, Lagl;->a(Ljava/util/concurrent/ThreadFactory;I)Ljava/util/concurrent/ScheduledExecutorService;

    .line 694
    .line 695
    .line 696
    move-result-object v12

    .line 697
    invoke-interface {v2, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 698
    .line 699
    .line 700
    invoke-static {v12}, Lacyo;->aN(Ljava/util/concurrent/Executor;)Ladcf;

    .line 701
    .line 702
    .line 703
    move-result-object v13

    .line 704
    const-string v6, "CXCP-BG-"

    .line 705
    .line 706
    invoke-static {v5, v6}, Lagl;->b(Ljava/util/concurrent/ThreadFactory;Ljava/lang/String;)Ljava/util/concurrent/ThreadFactory;

    .line 707
    .line 708
    .line 709
    move-result-object v6

    .line 710
    new-instance v7, Lagj;

    .line 711
    .line 712
    invoke-direct {v7, v8, v6}, Lagj;-><init>(ILjava/util/concurrent/ThreadFactory;)V

    .line 713
    .line 714
    .line 715
    const/4 v6, 0x4

    .line 716
    invoke-static {v7, v6}, Lagl;->a(Ljava/util/concurrent/ThreadFactory;I)Ljava/util/concurrent/ScheduledExecutorService;

    .line 717
    .line 718
    .line 719
    move-result-object v14

    .line 720
    invoke-interface {v2, v14}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 721
    .line 722
    .line 723
    invoke-static {v14}, Lacyo;->aN(Ljava/util/concurrent/Executor;)Ladcf;

    .line 724
    .line 725
    .line 726
    move-result-object v15

    .line 727
    const-string v7, "CXCP-"

    .line 728
    .line 729
    invoke-static {v5, v7}, Lagl;->b(Ljava/util/concurrent/ThreadFactory;Ljava/lang/String;)Ljava/util/concurrent/ThreadFactory;

    .line 730
    .line 731
    .line 732
    move-result-object v5

    .line 733
    new-instance v7, Lagj;

    .line 734
    .line 735
    const/4 v8, -0x3

    .line 736
    invoke-direct {v7, v8, v5}, Lagj;-><init>(ILjava/util/concurrent/ThreadFactory;)V

    .line 737
    .line 738
    .line 739
    iget-object v0, v0, Lagg;->E:Laekn;

    .line 740
    .line 741
    iget v5, v0, Laekn;->a:I

    .line 742
    .line 743
    invoke-static {v7, v5}, Lagl;->a(Ljava/util/concurrent/ThreadFactory;I)Ljava/util/concurrent/ScheduledExecutorService;

    .line 744
    .line 745
    .line 746
    move-result-object v5

    .line 747
    invoke-interface {v2, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 748
    .line 749
    .line 750
    invoke-static {v5}, Lacyo;->aN(Ljava/util/concurrent/Executor;)Ladcf;

    .line 751
    .line 752
    .line 753
    move-result-object v7

    .line 754
    new-instance v8, Lms;

    .line 755
    .line 756
    const/16 v9, 0xa

    .line 757
    .line 758
    invoke-direct {v8, v2, v9}, Lms;-><init>(Ljava/lang/Object;I)V

    .line 759
    .line 760
    .line 761
    const/4 v2, 0x3

    .line 762
    invoke-virtual {v1, v2, v8}, Laik;->a(ILjava/lang/Runnable;)V

    .line 763
    .line 764
    .line 765
    new-instance v2, Lacy;

    .line 766
    .line 767
    const/4 v8, 0x6

    .line 768
    invoke-direct {v2, v1, v8}, Lacy;-><init>(Ljava/lang/Object;I)V

    .line 769
    .line 770
    .line 771
    new-instance v9, Lqm;

    .line 772
    .line 773
    invoke-direct {v9, v0, v1, v8}, Lqm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 774
    .line 775
    .line 776
    new-instance v0, Ladfb;

    .line 777
    .line 778
    invoke-direct {v0, v3}, Laddu;-><init>(Ladds;)V

    .line 779
    .line 780
    .line 781
    invoke-static {v0, v7}, Lzws;->G(Lacwa;Lacwc;)Lacwc;

    .line 782
    .line 783
    .line 784
    move-result-object v0

    .line 785
    new-instance v8, Ladch;

    .line 786
    .line 787
    const-string v10, "CXCP"

    .line 788
    .line 789
    invoke-direct {v8, v10}, Ladch;-><init>(Ljava/lang/String;)V

    .line 790
    .line 791
    .line 792
    invoke-interface {v0, v8}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 793
    .line 794
    .line 795
    move-result-object v0

    .line 796
    invoke-static {v0}, Ladcl;->g(Lacwc;)Ladci;

    .line 797
    .line 798
    .line 799
    move-result-object v10

    .line 800
    new-instance v0, Ladfb;

    .line 801
    .line 802
    invoke-direct {v0, v3}, Laddu;-><init>(Ladds;)V

    .line 803
    .line 804
    .line 805
    new-instance v3, Ladch;

    .line 806
    .line 807
    const-string v8, "CXCP-Dispatch"

    .line 808
    .line 809
    invoke-direct {v3, v8}, Ladch;-><init>(Ljava/lang/String;)V

    .line 810
    .line 811
    .line 812
    invoke-static {v0, v3}, Lzws;->G(Lacwa;Lacwc;)Lacwc;

    .line 813
    .line 814
    .line 815
    move-result-object v0

    .line 816
    invoke-static {v0}, Ladcl;->g(Lacwc;)Ladci;

    .line 817
    .line 818
    .line 819
    move-result-object v11

    .line 820
    new-instance v0, Lvq;

    .line 821
    .line 822
    invoke-direct {v0, v10, v11, v6, v4}, Lvq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 823
    .line 824
    .line 825
    const/4 v3, 0x2

    .line 826
    invoke-virtual {v1, v3, v0}, Laik;->a(ILjava/lang/Runnable;)V

    .line 827
    .line 828
    .line 829
    move-object/from16 v19, v9

    .line 830
    .line 831
    new-instance v9, Lzpm;

    .line 832
    .line 833
    move-object/from16 v18, v2

    .line 834
    .line 835
    move-object/from16 v16, v5

    .line 836
    .line 837
    move-object/from16 v17, v7

    .line 838
    .line 839
    invoke-direct/range {v9 .. v19}, Lzpm;-><init>(Ladci;Ladci;Ljava/util/concurrent/Executor;Ladcf;Ljava/util/concurrent/Executor;Ladcf;Ljava/util/concurrent/Executor;Ladcf;Lacxh;Lacxh;)V

    .line 840
    .line 841
    .line 842
    move-object v0, v9

    .line 843
    return-object v0

    .line 844
    :pswitch_16
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 845
    .line 846
    new-instance v1, Laalt;

    .line 847
    .line 848
    iget-object v2, v0, Lagg;->d:Labug;

    .line 849
    .line 850
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 851
    .line 852
    .line 853
    move-result-object v2

    .line 854
    check-cast v2, Lzpm;

    .line 855
    .line 856
    iget-object v3, v0, Lagg;->j:Labug;

    .line 857
    .line 858
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 859
    .line 860
    .line 861
    move-result-object v3

    .line 862
    check-cast v3, Ladl;

    .line 863
    .line 864
    iget-object v4, v0, Lagg;->h:Labug;

    .line 865
    .line 866
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 867
    .line 868
    .line 869
    move-result-object v4

    .line 870
    check-cast v4, Lzpm;

    .line 871
    .line 872
    iget-object v5, v0, Lagg;->t:Labug;

    .line 873
    .line 874
    invoke-interface {v5}, Labug;->get()Ljava/lang/Object;

    .line 875
    .line 876
    .line 877
    move-result-object v5

    .line 878
    check-cast v5, Laee;

    .line 879
    .line 880
    invoke-virtual {v0}, Lagg;->a()Landroid/content/Context;

    .line 881
    .line 882
    .line 883
    iget-object v6, v0, Lagg;->u:Labug;

    .line 884
    .line 885
    invoke-direct/range {v1 .. v6}, Laalt;-><init>(Lzpm;Ladl;Lzpm;Laee;Lactd;)V

    .line 886
    .line 887
    .line 888
    goto/16 :goto_0

    .line 889
    .line 890
    :pswitch_17
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 891
    .line 892
    invoke-virtual {v0}, Lagg;->a()Landroid/content/Context;

    .line 893
    .line 894
    .line 895
    iget-object v1, v0, Lagg;->d:Labug;

    .line 896
    .line 897
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 898
    .line 899
    .line 900
    move-result-object v1

    .line 901
    check-cast v1, Lzpm;

    .line 902
    .line 903
    iget-object v4, v0, Lagg;->c:Labug;

    .line 904
    .line 905
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 906
    .line 907
    .line 908
    move-result-object v4

    .line 909
    check-cast v4, Laik;

    .line 910
    .line 911
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 912
    .line 913
    .line 914
    invoke-static {v4, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 915
    .line 916
    .line 917
    iget-object v2, v0, Lagg;->v:Labug;

    .line 918
    .line 919
    const-string v3, "Initialize defaultCameraBackend"

    .line 920
    .line 921
    :try_start_0
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 922
    .line 923
    .line 924
    invoke-interface {v2}, Lactd;->get()Ljava/lang/Object;

    .line 925
    .line 926
    .line 927
    move-result-object v2

    .line 928
    check-cast v2, Laalt;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 929
    .line 930
    iget-object v0, v0, Lagg;->D:Lsl;

    .line 931
    .line 932
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 933
    .line 934
    .line 935
    new-instance v3, Lyk;

    .line 936
    .line 937
    invoke-direct {v3}, Lyk;-><init>()V

    .line 938
    .line 939
    .line 940
    new-instance v5, Lacjv;

    .line 941
    .line 942
    invoke-direct {v5, v2}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 943
    .line 944
    .line 945
    new-instance v2, Lactk;

    .line 946
    .line 947
    invoke-direct {v2, v3, v5}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 948
    .line 949
    .line 950
    iget-object v0, v0, Lsl;->a:Ljava/lang/Object;

    .line 951
    .line 952
    check-cast v0, Lzn;

    .line 953
    .line 954
    iget-object v0, v0, Lzn;->f:Lya;

    .line 955
    .line 956
    iget-object v0, v0, Lya;->a:Ljava/lang/Object;

    .line 957
    .line 958
    invoke-static {v0, v2}, Lzws;->ad(Ljava/util/Map;Lactk;)Ljava/util/Map;

    .line 959
    .line 960
    .line 961
    move-result-object v0

    .line 962
    new-instance v2, Lyk;

    .line 963
    .line 964
    invoke-direct {v2}, Lyk;-><init>()V

    .line 965
    .line 966
    .line 967
    invoke-interface {v0, v2}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 968
    .line 969
    .line 970
    move-result v2

    .line 971
    if-eqz v2, :cond_0

    .line 972
    .line 973
    new-instance v2, Lmbk;

    .line 974
    .line 975
    invoke-direct {v2, v0, v1, v4}, Lmbk;-><init>(Ljava/util/Map;Lzpm;Laik;)V

    .line 976
    .line 977
    .line 978
    move-object v0, v2

    .line 979
    goto :goto_1

    .line 980
    :cond_0
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 981
    .line 982
    .line 983
    move-result-object v0

    .line 984
    new-instance v1, Ljava/lang/StringBuilder;

    .line 985
    .line 986
    const-string v2, "Failed to find CameraBackendId(value=CXCP-Camera2) in the list of available CameraPipe backends! Available values are "

    .line 987
    .line 988
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 989
    .line 990
    .line 991
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 992
    .line 993
    .line 994
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 995
    .line 996
    .line 997
    move-result-object v0

    .line 998
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 999
    .line 1000
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1001
    .line 1002
    .line 1003
    throw v1

    .line 1004
    :catchall_0
    move-exception v0

    .line 1005
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1006
    .line 1007
    .line 1008
    throw v0

    .line 1009
    :pswitch_18
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 1010
    .line 1011
    new-instance v1, Lya;

    .line 1012
    .line 1013
    iget-object v0, v0, Lagg;->w:Labug;

    .line 1014
    .line 1015
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 1016
    .line 1017
    .line 1018
    move-result-object v0

    .line 1019
    check-cast v0, Lmbk;

    .line 1020
    .line 1021
    invoke-direct {v1, v0}, Lya;-><init>(Lmbk;)V

    .line 1022
    .line 1023
    .line 1024
    goto :goto_0

    .line 1025
    :pswitch_19
    new-instance v0, Laddu;

    .line 1026
    .line 1027
    invoke-direct {v0, v4}, Laddu;-><init>(Ladds;)V

    .line 1028
    .line 1029
    .line 1030
    goto :goto_1

    .line 1031
    :pswitch_1a
    iget-object v0, v0, Lagf;->a:Lagg;

    .line 1032
    .line 1033
    new-instance v1, Laik;

    .line 1034
    .line 1035
    iget-object v0, v0, Lagg;->b:Labug;

    .line 1036
    .line 1037
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 1038
    .line 1039
    .line 1040
    move-result-object v0

    .line 1041
    check-cast v0, Ladds;

    .line 1042
    .line 1043
    invoke-direct {v1, v0}, Laik;-><init>(Ladds;)V

    .line 1044
    .line 1045
    .line 1046
    :goto_0
    move-object v0, v1

    .line 1047
    :goto_1
    return-object v0

    .line 1048
    nop

    .line 1049
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_1a
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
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
