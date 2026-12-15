.class public final synthetic Lrn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbmr;


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 16

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    check-cast v0, Lasf;

    .line 4
    .line 5
    sget-object v1, Lro;->a:Lya;

    .line 6
    .line 7
    new-instance v1, Lya;

    .line 8
    .line 9
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    const-string v2, "quirkSettings"

    .line 13
    .line 14
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    new-instance v2, Ljava/util/ArrayList;

    .line 18
    .line 19
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 20
    .line 21
    .line 22
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 23
    .line 24
    const/4 v6, 0x1

    .line 25
    const/16 v7, 0x22

    .line 26
    .line 27
    if-lt v3, v7, :cond_2

    .line 28
    .line 29
    sget-object v3, Landroidx/camera/core/internal/compat/quirk/BackportedFixQuirk;->a:Lacth;

    .line 30
    .line 31
    invoke-interface {v3}, Lacth;->a()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    check-cast v3, Lsl;

    .line 36
    .line 37
    sget-object v8, Lbw;->a:Lbu;

    .line 38
    .line 39
    const-string v9, "ki"

    .line 40
    .line 41
    invoke-static {v8, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    invoke-static {v8, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    iget-object v10, v8, Lbu;->c:Lacxh;

    .line 48
    .line 49
    invoke-interface {v10}, Lacxh;->a()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v10

    .line 53
    check-cast v10, Ljava/lang/Boolean;

    .line 54
    .line 55
    invoke-virtual {v10}, Ljava/lang/Boolean;->booleanValue()Z

    .line 56
    .line 57
    .line 58
    move-result v10

    .line 59
    const/4 v11, 0x2

    .line 60
    if-eqz v10, :cond_1

    .line 61
    .line 62
    iget-object v10, v8, Lbu;->b:Ljava/util/Set;

    .line 63
    .line 64
    sget-object v12, Landroid/os/Build;->FINGERPRINT:Ljava/lang/String;

    .line 65
    .line 66
    invoke-interface {v10, v12}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 67
    .line 68
    .line 69
    move-result v10

    .line 70
    if-nez v10, :cond_0

    .line 71
    .line 72
    iget-object v3, v3, Lsl;->a:Ljava/lang/Object;

    .line 73
    .line 74
    invoke-static {v8, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    iget-object v8, v8, Lbu;->a:Ljava/lang/Integer;

    .line 78
    .line 79
    check-cast v3, Lsl;

    .line 80
    .line 81
    iget-object v3, v3, Lsl;->a:Ljava/lang/Object;

    .line 82
    .line 83
    invoke-interface {v3}, Lacth;->a()Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v3

    .line 87
    check-cast v3, Ljava/util/Set;

    .line 88
    .line 89
    invoke-interface {v3, v8}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    move-result v3

    .line 93
    if-eq v6, v3, :cond_0

    .line 94
    .line 95
    const/4 v3, 0x4

    .line 96
    goto :goto_0

    .line 97
    :cond_0
    move v3, v11

    .line 98
    goto :goto_0

    .line 99
    :cond_1
    const/4 v3, 0x3

    .line 100
    :goto_0
    add-int/lit8 v3, v3, -0x1

    .line 101
    .line 102
    if-eq v3, v6, :cond_2

    .line 103
    .line 104
    if-eq v3, v11, :cond_2

    .line 105
    .line 106
    move v3, v6

    .line 107
    goto :goto_1

    .line 108
    :cond_2
    const/4 v3, 0x0

    .line 109
    :goto_1
    const-class v8, Landroidx/camera/camera2/compat/quirk/PixelJpegRSupportedQuirk;

    .line 110
    .line 111
    invoke-virtual {v0, v8, v3}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 112
    .line 113
    .line 114
    move-result v3

    .line 115
    if-eqz v3, :cond_3

    .line 116
    .line 117
    new-instance v3, Landroidx/camera/camera2/compat/quirk/PixelJpegRSupportedQuirk;

    .line 118
    .line 119
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 120
    .line 121
    .line 122
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 123
    .line 124
    .line 125
    :cond_3
    invoke-static {}, Ljz;->v()Z

    .line 126
    .line 127
    .line 128
    move-result v3

    .line 129
    const-string v8, "DEVICE"

    .line 130
    .line 131
    const-string v9, "Vivo"

    .line 132
    .line 133
    if-nez v3, :cond_6

    .line 134
    .line 135
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 136
    .line 137
    const/16 v10, 0x1e

    .line 138
    .line 139
    if-lt v3, v10, :cond_4

    .line 140
    .line 141
    if-ge v3, v7, :cond_4

    .line 142
    .line 143
    const-string v3, "Oppo"

    .line 144
    .line 145
    invoke-static {v3}, Lkz;->T(Ljava/lang/String;)Z

    .line 146
    .line 147
    .line 148
    move-result v3

    .line 149
    if-nez v3, :cond_6

    .line 150
    .line 151
    const-string v3, "OnePlus"

    .line 152
    .line 153
    invoke-static {v3}, Lkz;->T(Ljava/lang/String;)Z

    .line 154
    .line 155
    .line 156
    move-result v3

    .line 157
    if-nez v3, :cond_6

    .line 158
    .line 159
    const-string v3, "Realme"

    .line 160
    .line 161
    invoke-static {v3}, Lkz;->T(Ljava/lang/String;)Z

    .line 162
    .line 163
    .line 164
    move-result v3

    .line 165
    if-nez v3, :cond_6

    .line 166
    .line 167
    :cond_4
    invoke-static {v9}, Lkz;->T(Ljava/lang/String;)Z

    .line 168
    .line 169
    .line 170
    move-result v3

    .line 171
    if-nez v3, :cond_6

    .line 172
    .line 173
    invoke-static {}, Ljz;->w()Z

    .line 174
    .line 175
    .line 176
    move-result v3

    .line 177
    if-nez v3, :cond_6

    .line 178
    .line 179
    invoke-static {}, Ljz;->u()Z

    .line 180
    .line 181
    .line 182
    move-result v3

    .line 183
    if-nez v3, :cond_6

    .line 184
    .line 185
    const-string v3, "Sony"

    .line 186
    .line 187
    invoke-static {v3}, Lkz;->T(Ljava/lang/String;)Z

    .line 188
    .line 189
    .line 190
    move-result v3

    .line 191
    if-eqz v3, :cond_8

    .line 192
    .line 193
    const-string v3, "SO"

    .line 194
    .line 195
    const-string v7, "A301SO"

    .line 196
    .line 197
    const-string v10, "XQ-DQ"

    .line 198
    .line 199
    filled-new-array {v10, v3, v7}, [Ljava/lang/String;

    .line 200
    .line 201
    .line 202
    move-result-object v3

    .line 203
    invoke-static {v3}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 204
    .line 205
    .line 206
    move-result-object v3

    .line 207
    instance-of v7, v3, Ljava/util/Collection;

    .line 208
    .line 209
    if-eqz v7, :cond_5

    .line 210
    .line 211
    invoke-interface {v3}, Ljava/util/Collection;->isEmpty()Z

    .line 212
    .line 213
    .line 214
    move-result v7

    .line 215
    if-nez v7, :cond_8

    .line 216
    .line 217
    :cond_5
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 218
    .line 219
    .line 220
    move-result-object v3

    .line 221
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 222
    .line 223
    .line 224
    move-result v7

    .line 225
    if-eqz v7, :cond_8

    .line 226
    .line 227
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 228
    .line 229
    .line 230
    move-result-object v7

    .line 231
    check-cast v7, Ljava/lang/String;

    .line 232
    .line 233
    sget-object v10, Landroid/os/Build;->DEVICE:Ljava/lang/String;

    .line 234
    .line 235
    invoke-static {v10, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 236
    .line 237
    .line 238
    invoke-static {v10, v7, v6}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 239
    .line 240
    .line 241
    move-result v7

    .line 242
    if-eqz v7, :cond_7

    .line 243
    .line 244
    :cond_6
    move v3, v6

    .line 245
    goto :goto_3

    .line 246
    :cond_7
    goto :goto_2

    .line 247
    :cond_8
    const/4 v3, 0x0

    .line 248
    :goto_3
    const-class v7, Landroidx/camera/camera2/compat/quirk/CloseCameraDeviceOnCameraGraphCloseQuirk;

    .line 249
    .line 250
    invoke-virtual {v0, v7, v3}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 251
    .line 252
    .line 253
    move-result v3

    .line 254
    if-eqz v3, :cond_9

    .line 255
    .line 256
    new-instance v3, Landroidx/camera/camera2/compat/quirk/CloseCameraDeviceOnCameraGraphCloseQuirk;

    .line 257
    .line 258
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 259
    .line 260
    .line 261
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 262
    .line 263
    .line 264
    :cond_9
    sget-object v3, Landroidx/camera/camera2/compat/quirk/CrashWhenTakingPhotoWithAutoFlashAEModeQuirk;->a:Ljava/util/List;

    .line 265
    .line 266
    sget-object v7, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 267
    .line 268
    const-string v10, "MODEL"

    .line 269
    .line 270
    invoke-static {v7, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 271
    .line 272
    .line 273
    sget-object v11, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 274
    .line 275
    invoke-virtual {v7, v11}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 276
    .line 277
    .line 278
    move-result-object v7

    .line 279
    const-string v11, "toUpperCase(...)"

    .line 280
    .line 281
    invoke-static {v7, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 282
    .line 283
    .line 284
    invoke-interface {v3, v7}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 285
    .line 286
    .line 287
    move-result v3

    .line 288
    const-class v7, Landroidx/camera/camera2/compat/quirk/CrashWhenTakingPhotoWithAutoFlashAEModeQuirk;

    .line 289
    .line 290
    invoke-virtual {v0, v7, v3}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 291
    .line 292
    .line 293
    move-result v3

    .line 294
    if-eqz v3, :cond_a

    .line 295
    .line 296
    new-instance v3, Landroidx/camera/camera2/compat/quirk/CrashWhenTakingPhotoWithAutoFlashAEModeQuirk;

    .line 297
    .line 298
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 299
    .line 300
    .line 301
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 302
    .line 303
    .line 304
    :cond_a
    const-string v3, "Jio"

    .line 305
    .line 306
    invoke-static {v3}, Lkz;->T(Ljava/lang/String;)Z

    .line 307
    .line 308
    .line 309
    move-result v3

    .line 310
    const-string v7, "Samsung"

    .line 311
    .line 312
    if-eqz v3, :cond_b

    .line 313
    .line 314
    sget-object v3, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 315
    .line 316
    invoke-static {v3, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 317
    .line 318
    .line 319
    const-string v12, "LS1542QW"

    .line 320
    .line 321
    invoke-static {v3, v12, v6}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 322
    .line 323
    .line 324
    move-result v3

    .line 325
    if-nez v3, :cond_d

    .line 326
    .line 327
    :cond_b
    invoke-static {v7}, Lkz;->T(Ljava/lang/String;)Z

    .line 328
    .line 329
    .line 330
    move-result v3

    .line 331
    if-eqz v3, :cond_c

    .line 332
    .line 333
    sget-object v3, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 334
    .line 335
    invoke-static {v3, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 336
    .line 337
    .line 338
    const-string v12, "SM-A025"

    .line 339
    .line 340
    invoke-static {v3, v12, v6}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 341
    .line 342
    .line 343
    move-result v3

    .line 344
    if-nez v3, :cond_d

    .line 345
    .line 346
    sget-object v3, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 347
    .line 348
    const-string v12, "SM-S124DL"

    .line 349
    .line 350
    invoke-static {v3, v12}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 351
    .line 352
    .line 353
    move-result v3

    .line 354
    if-nez v3, :cond_d

    .line 355
    .line 356
    :cond_c
    invoke-static {v9}, Lkz;->T(Ljava/lang/String;)Z

    .line 357
    .line 358
    .line 359
    move-result v3

    .line 360
    if-eqz v3, :cond_e

    .line 361
    .line 362
    sget-object v3, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 363
    .line 364
    const-string v9, "VIVO 2039"

    .line 365
    .line 366
    invoke-static {v3, v9}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 367
    .line 368
    .line 369
    move-result v3

    .line 370
    if-eqz v3, :cond_e

    .line 371
    .line 372
    :cond_d
    move v3, v6

    .line 373
    goto :goto_4

    .line 374
    :cond_e
    const/4 v3, 0x0

    .line 375
    :goto_4
    const-class v9, Landroidx/camera/camera2/compat/quirk/ControlZoomRatioRangeAssertionErrorQuirk;

    .line 376
    .line 377
    invoke-virtual {v0, v9, v3}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 378
    .line 379
    .line 380
    move-result v3

    .line 381
    if-eqz v3, :cond_f

    .line 382
    .line 383
    new-instance v3, Landroidx/camera/camera2/compat/quirk/ControlZoomRatioRangeAssertionErrorQuirk;

    .line 384
    .line 385
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 386
    .line 387
    .line 388
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 389
    .line 390
    .line 391
    :cond_f
    invoke-static {}, Lkz;->U()Z

    .line 392
    .line 393
    .line 394
    move-result v3

    .line 395
    const-string v9, "Poco"

    .line 396
    .line 397
    if-nez v3, :cond_13

    .line 398
    .line 399
    invoke-static {v7}, Lkz;->T(Ljava/lang/String;)Z

    .line 400
    .line 401
    .line 402
    move-result v3

    .line 403
    if-eqz v3, :cond_10

    .line 404
    .line 405
    const-string v3, "d2q"

    .line 406
    .line 407
    sget-object v12, Landroid/os/Build;->DEVICE:Ljava/lang/String;

    .line 408
    .line 409
    invoke-static {v3, v12}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 410
    .line 411
    .line 412
    move-result v3

    .line 413
    if-nez v3, :cond_13

    .line 414
    .line 415
    :cond_10
    invoke-static {v7}, Lkz;->T(Ljava/lang/String;)Z

    .line 416
    .line 417
    .line 418
    move-result v3

    .line 419
    if-eqz v3, :cond_11

    .line 420
    .line 421
    const-string v3, "a54x"

    .line 422
    .line 423
    sget-object v12, Landroid/os/Build;->DEVICE:Ljava/lang/String;

    .line 424
    .line 425
    invoke-static {v3, v12}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 426
    .line 427
    .line 428
    move-result v3

    .line 429
    if-nez v3, :cond_13

    .line 430
    .line 431
    sget-object v3, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 432
    .line 433
    invoke-static {v3, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 434
    .line 435
    .line 436
    const-string v12, "SM-A546"

    .line 437
    .line 438
    invoke-static {v3, v12, v6}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 439
    .line 440
    .line 441
    move-result v3

    .line 442
    if-nez v3, :cond_13

    .line 443
    .line 444
    :cond_11
    invoke-static {v9}, Lkz;->T(Ljava/lang/String;)Z

    .line 445
    .line 446
    .line 447
    move-result v3

    .line 448
    if-eqz v3, :cond_12

    .line 449
    .line 450
    const-string v3, "M2102J20SG"

    .line 451
    .line 452
    sget-object v12, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 453
    .line 454
    invoke-static {v3, v12}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 455
    .line 456
    .line 457
    move-result v3

    .line 458
    if-nez v3, :cond_13

    .line 459
    .line 460
    :cond_12
    const/4 v3, 0x0

    .line 461
    goto :goto_5

    .line 462
    :cond_13
    move v3, v6

    .line 463
    :goto_5
    const-class v12, Landroidx/camera/camera2/compat/quirk/DisableAbortCapturesOnStopQuirk;

    .line 464
    .line 465
    invoke-virtual {v0, v12, v3}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 466
    .line 467
    .line 468
    move-result v3

    .line 469
    if-eqz v3, :cond_14

    .line 470
    .line 471
    new-instance v3, Landroidx/camera/camera2/compat/quirk/DisableAbortCapturesOnStopQuirk;

    .line 472
    .line 473
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 474
    .line 475
    .line 476
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 477
    .line 478
    .line 479
    :cond_14
    invoke-static {v7}, Lkz;->T(Ljava/lang/String;)Z

    .line 480
    .line 481
    .line 482
    move-result v3

    .line 483
    const-string v12, "Xiaomi"

    .line 484
    .line 485
    if-nez v3, :cond_15

    .line 486
    .line 487
    invoke-static {v12}, Lkz;->T(Ljava/lang/String;)Z

    .line 488
    .line 489
    .line 490
    move-result v3

    .line 491
    if-nez v3, :cond_15

    .line 492
    .line 493
    const/4 v3, 0x0

    .line 494
    goto :goto_6

    .line 495
    :cond_15
    move v3, v6

    .line 496
    :goto_6
    const-class v13, Landroidx/camera/camera2/compat/quirk/DisableAbortCapturesOnStopWithSessionProcessorQuirk;

    .line 497
    .line 498
    invoke-virtual {v0, v13, v3}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 499
    .line 500
    .line 501
    move-result v3

    .line 502
    if-eqz v3, :cond_16

    .line 503
    .line 504
    new-instance v3, Landroidx/camera/camera2/compat/quirk/DisableAbortCapturesOnStopWithSessionProcessorQuirk;

    .line 505
    .line 506
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 507
    .line 508
    .line 509
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 510
    .line 511
    .line 512
    :cond_16
    const-string v3, "olivelite"

    .line 513
    .line 514
    sget-object v13, Landroid/os/Build;->DEVICE:Ljava/lang/String;

    .line 515
    .line 516
    invoke-static {v3, v13}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 517
    .line 518
    .line 519
    move-result v3

    .line 520
    if-nez v3, :cond_17

    .line 521
    .line 522
    const-string v3, "olive"

    .line 523
    .line 524
    sget-object v13, Landroid/os/Build;->DEVICE:Ljava/lang/String;

    .line 525
    .line 526
    invoke-static {v3, v13}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 527
    .line 528
    .line 529
    move-result v3

    .line 530
    if-nez v3, :cond_17

    .line 531
    .line 532
    const/4 v3, 0x0

    .line 533
    goto :goto_7

    .line 534
    :cond_17
    move v3, v6

    .line 535
    :goto_7
    const-class v13, Landroidx/camera/camera2/compat/quirk/DngCreatorSizeMismatchQuirk;

    .line 536
    .line 537
    invoke-virtual {v0, v13, v3}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 538
    .line 539
    .line 540
    move-result v3

    .line 541
    if-eqz v3, :cond_18

    .line 542
    .line 543
    new-instance v3, Landroidx/camera/camera2/compat/quirk/DngCreatorSizeMismatchQuirk;

    .line 544
    .line 545
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 546
    .line 547
    .line 548
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 549
    .line 550
    .line 551
    :cond_18
    sget-object v3, Landroidx/camera/camera2/compat/quirk/FlashAvailabilityBufferUnderflowQuirk;->a:Ljava/util/Set;

    .line 552
    .line 553
    sget-object v13, Landroid/os/Build;->MANUFACTURER:Ljava/lang/String;

    .line 554
    .line 555
    const-string v14, "MANUFACTURER"

    .line 556
    .line 557
    invoke-static {v13, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 558
    .line 559
    .line 560
    sget-object v14, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 561
    .line 562
    invoke-static {v14, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 563
    .line 564
    .line 565
    invoke-static {v13, v14}, Lkz;->D(Ljava/lang/String;Ljava/lang/String;)Lrp;

    .line 566
    .line 567
    .line 568
    move-result-object v13

    .line 569
    invoke-interface {v3, v13}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 570
    .line 571
    .line 572
    move-result v3

    .line 573
    const-class v13, Landroidx/camera/camera2/compat/quirk/FlashAvailabilityBufferUnderflowQuirk;

    .line 574
    .line 575
    invoke-virtual {v0, v13, v3}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 576
    .line 577
    .line 578
    move-result v3

    .line 579
    if-eqz v3, :cond_19

    .line 580
    .line 581
    new-instance v3, Landroidx/camera/camera2/compat/quirk/FlashAvailabilityBufferUnderflowQuirk;

    .line 582
    .line 583
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 584
    .line 585
    .line 586
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 587
    .line 588
    .line 589
    :cond_19
    sget-object v3, Landroidx/camera/camera2/compat/quirk/ImageCapturePixelHDRPlusQuirk;->a:Ljava/util/List;

    .line 590
    .line 591
    sget-object v13, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 592
    .line 593
    invoke-interface {v3, v13}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 594
    .line 595
    .line 596
    move-result v3

    .line 597
    const-string v13, "Google"

    .line 598
    .line 599
    if-eqz v3, :cond_1a

    .line 600
    .line 601
    invoke-static {v13}, Lkz;->T(Ljava/lang/String;)Z

    .line 602
    .line 603
    .line 604
    move-result v3

    .line 605
    if-eqz v3, :cond_1a

    .line 606
    .line 607
    move v3, v6

    .line 608
    goto :goto_8

    .line 609
    :cond_1a
    const/4 v3, 0x0

    .line 610
    :goto_8
    const-class v14, Landroidx/camera/camera2/compat/quirk/ImageCapturePixelHDRPlusQuirk;

    .line 611
    .line 612
    invoke-virtual {v0, v14, v3}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 613
    .line 614
    .line 615
    move-result v3

    .line 616
    if-eqz v3, :cond_1b

    .line 617
    .line 618
    new-instance v3, Landroidx/camera/camera2/compat/quirk/ImageCapturePixelHDRPlusQuirk;

    .line 619
    .line 620
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 621
    .line 622
    .line 623
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 624
    .line 625
    .line 626
    :cond_1b
    sget-object v3, Landroidx/camera/camera2/compat/quirk/InvalidVideoProfilesQuirk;->a:Ljava/util/List;

    .line 627
    .line 628
    invoke-static {v7}, Lkz;->T(Ljava/lang/String;)Z

    .line 629
    .line 630
    .line 631
    move-result v3

    .line 632
    const-string v14, "Redmi"

    .line 633
    .line 634
    const-string v15, "toLowerCase(...)"

    .line 635
    .line 636
    if-eqz v3, :cond_1c

    .line 637
    .line 638
    invoke-static {}, La;->bZ()Z

    .line 639
    .line 640
    .line 641
    move-result v3

    .line 642
    if-nez v3, :cond_20

    .line 643
    .line 644
    :cond_1c
    sget-object v3, Landroidx/camera/camera2/compat/quirk/InvalidVideoProfilesQuirk;->a:Ljava/util/List;

    .line 645
    .line 646
    sget-object v4, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 647
    .line 648
    invoke-static {v4, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 649
    .line 650
    .line 651
    sget-object v5, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 652
    .line 653
    invoke-virtual {v4, v5}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 654
    .line 655
    .line 656
    move-result-object v4

    .line 657
    invoke-static {v4, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 658
    .line 659
    .line 660
    invoke-interface {v3, v4}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 661
    .line 662
    .line 663
    move-result v3

    .line 664
    const-string v4, "ID"

    .line 665
    .line 666
    if-eqz v3, :cond_1d

    .line 667
    .line 668
    invoke-static {}, La;->bZ()Z

    .line 669
    .line 670
    .line 671
    move-result v3

    .line 672
    if-nez v3, :cond_20

    .line 673
    .line 674
    sget-object v3, Landroid/os/Build;->ID:Ljava/lang/String;

    .line 675
    .line 676
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 677
    .line 678
    .line 679
    const-string v5, "TD1A"

    .line 680
    .line 681
    invoke-static {v3, v5, v6}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 682
    .line 683
    .line 684
    move-result v3

    .line 685
    if-nez v3, :cond_20

    .line 686
    .line 687
    :cond_1d
    invoke-static {v14}, Lkz;->T(Ljava/lang/String;)Z

    .line 688
    .line 689
    .line 690
    move-result v3

    .line 691
    invoke-static {v12}, Lkz;->T(Ljava/lang/String;)Z

    .line 692
    .line 693
    .line 694
    move-result v5

    .line 695
    or-int/2addr v3, v5

    .line 696
    if-eqz v3, :cond_1e

    .line 697
    .line 698
    sget-object v3, Landroid/os/Build;->ID:Ljava/lang/String;

    .line 699
    .line 700
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 701
    .line 702
    .line 703
    const-string v4, "TKQ1"

    .line 704
    .line 705
    invoke-static {v3, v4, v6}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 706
    .line 707
    .line 708
    move-result v3

    .line 709
    if-nez v3, :cond_20

    .line 710
    .line 711
    invoke-static {}, La;->bZ()Z

    .line 712
    .line 713
    .line 714
    move-result v3

    .line 715
    if-nez v3, :cond_20

    .line 716
    .line 717
    :cond_1e
    sget-object v3, Landroidx/camera/camera2/compat/quirk/InvalidVideoProfilesQuirk;->c:Ljava/util/List;

    .line 718
    .line 719
    sget-object v4, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 720
    .line 721
    invoke-static {v4, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 722
    .line 723
    .line 724
    sget-object v5, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 725
    .line 726
    invoke-virtual {v4, v5}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 727
    .line 728
    .line 729
    move-result-object v4

    .line 730
    invoke-static {v4, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 731
    .line 732
    .line 733
    invoke-interface {v3, v4}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 734
    .line 735
    .line 736
    move-result v3

    .line 737
    if-eqz v3, :cond_1f

    .line 738
    .line 739
    invoke-static {}, La;->bY()Z

    .line 740
    .line 741
    .line 742
    move-result v3

    .line 743
    if-nez v3, :cond_20

    .line 744
    .line 745
    :cond_1f
    sget-object v3, Landroidx/camera/camera2/compat/quirk/InvalidVideoProfilesQuirk;->b:Ljava/util/List;

    .line 746
    .line 747
    sget-object v4, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 748
    .line 749
    invoke-static {v4, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 750
    .line 751
    .line 752
    sget-object v5, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 753
    .line 754
    invoke-virtual {v4, v5}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 755
    .line 756
    .line 757
    move-result-object v4

    .line 758
    invoke-static {v4, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 759
    .line 760
    .line 761
    invoke-interface {v3, v4}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 762
    .line 763
    .line 764
    move-result v3

    .line 765
    if-eqz v3, :cond_21

    .line 766
    .line 767
    invoke-static {}, La;->bY()Z

    .line 768
    .line 769
    .line 770
    move-result v3

    .line 771
    if-eqz v3, :cond_21

    .line 772
    .line 773
    :cond_20
    move v3, v6

    .line 774
    goto :goto_9

    .line 775
    :cond_21
    const/4 v3, 0x0

    .line 776
    :goto_9
    const-class v4, Landroidx/camera/camera2/compat/quirk/InvalidVideoProfilesQuirk;

    .line 777
    .line 778
    invoke-virtual {v0, v4, v3}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 779
    .line 780
    .line 781
    move-result v3

    .line 782
    if-eqz v3, :cond_22

    .line 783
    .line 784
    new-instance v3, Landroidx/camera/camera2/compat/quirk/InvalidVideoProfilesQuirk;

    .line 785
    .line 786
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 787
    .line 788
    .line 789
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 790
    .line 791
    .line 792
    :cond_22
    sget-object v3, Landroidx/camera/camera2/compat/quirk/ExcludePhysicalCameraIdQuirk;->a:Ljava/util/Map;

    .line 793
    .line 794
    invoke-static {}, Lkz;->S()Ljava/util/Set;

    .line 795
    .line 796
    .line 797
    move-result-object v3

    .line 798
    invoke-interface {v3}, Ljava/util/Collection;->isEmpty()Z

    .line 799
    .line 800
    .line 801
    move-result v3

    .line 802
    xor-int/2addr v3, v6

    .line 803
    const-class v4, Landroidx/camera/camera2/compat/quirk/ExcludePhysicalCameraIdQuirk;

    .line 804
    .line 805
    invoke-virtual {v0, v4, v3}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 806
    .line 807
    .line 808
    move-result v3

    .line 809
    if-eqz v3, :cond_23

    .line 810
    .line 811
    new-instance v3, Landroidx/camera/camera2/compat/quirk/ExcludePhysicalCameraIdQuirk;

    .line 812
    .line 813
    invoke-direct {v3}, Landroidx/camera/camera2/compat/quirk/ExcludePhysicalCameraIdQuirk;-><init>()V

    .line 814
    .line 815
    .line 816
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 817
    .line 818
    .line 819
    :cond_23
    invoke-static {}, Lkz;->L()Z

    .line 820
    .line 821
    .line 822
    move-result v3

    .line 823
    if-nez v3, :cond_24

    .line 824
    .line 825
    invoke-static {}, Lkz;->M()Z

    .line 826
    .line 827
    .line 828
    move-result v3

    .line 829
    if-nez v3, :cond_24

    .line 830
    .line 831
    invoke-static {}, Lkz;->J()Z

    .line 832
    .line 833
    .line 834
    move-result v3

    .line 835
    if-nez v3, :cond_24

    .line 836
    .line 837
    invoke-static {}, Lkz;->Q()Z

    .line 838
    .line 839
    .line 840
    move-result v3

    .line 841
    if-nez v3, :cond_24

    .line 842
    .line 843
    invoke-static {}, Lkz;->P()Z

    .line 844
    .line 845
    .line 846
    move-result v3

    .line 847
    if-nez v3, :cond_24

    .line 848
    .line 849
    invoke-static {}, Lkz;->N()Z

    .line 850
    .line 851
    .line 852
    move-result v3

    .line 853
    if-nez v3, :cond_24

    .line 854
    .line 855
    invoke-static {}, Lkz;->O()Z

    .line 856
    .line 857
    .line 858
    move-result v3

    .line 859
    if-nez v3, :cond_24

    .line 860
    .line 861
    invoke-static {}, Lkz;->K()Z

    .line 862
    .line 863
    .line 864
    move-result v3

    .line 865
    if-nez v3, :cond_24

    .line 866
    .line 867
    invoke-static {}, Lkz;->R()Z

    .line 868
    .line 869
    .line 870
    move-result v3

    .line 871
    if-nez v3, :cond_24

    .line 872
    .line 873
    const/4 v3, 0x0

    .line 874
    goto :goto_a

    .line 875
    :cond_24
    move v3, v6

    .line 876
    :goto_a
    const-class v4, Landroidx/camera/camera2/compat/quirk/ExcludedSupportedSizesQuirk;

    .line 877
    .line 878
    invoke-virtual {v0, v4, v3}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 879
    .line 880
    .line 881
    move-result v3

    .line 882
    if-eqz v3, :cond_25

    .line 883
    .line 884
    new-instance v3, Landroidx/camera/camera2/compat/quirk/ExcludedSupportedSizesQuirk;

    .line 885
    .line 886
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 887
    .line 888
    .line 889
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 890
    .line 891
    .line 892
    :cond_25
    sget-object v3, Landroidx/camera/camera2/compat/quirk/ExtraCroppingQuirk;->a:Ljava/util/Map;

    .line 893
    .line 894
    const-class v3, Landroidx/camera/camera2/compat/quirk/ExtraCroppingQuirk;

    .line 895
    .line 896
    invoke-static {}, Lkz;->I()Z

    .line 897
    .line 898
    .line 899
    move-result v4

    .line 900
    invoke-virtual {v0, v3, v4}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 901
    .line 902
    .line 903
    move-result v3

    .line 904
    if-eqz v3, :cond_26

    .line 905
    .line 906
    new-instance v3, Landroidx/camera/camera2/compat/quirk/ExtraCroppingQuirk;

    .line 907
    .line 908
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 909
    .line 910
    .line 911
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 912
    .line 913
    .line 914
    :cond_26
    const-class v3, Landroidx/camera/camera2/compat/quirk/ExtraSupportedOutputSizeQuirk;

    .line 915
    .line 916
    invoke-static {}, Lkz;->H()Z

    .line 917
    .line 918
    .line 919
    move-result v4

    .line 920
    invoke-virtual {v0, v3, v4}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 921
    .line 922
    .line 923
    move-result v3

    .line 924
    if-eqz v3, :cond_27

    .line 925
    .line 926
    new-instance v3, Landroidx/camera/camera2/compat/quirk/ExtraSupportedOutputSizeQuirk;

    .line 927
    .line 928
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 929
    .line 930
    .line 931
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 932
    .line 933
    .line 934
    :cond_27
    sget-object v3, Landroidx/camera/camera2/compat/quirk/ExtraSupportedSurfaceCombinationsQuirk;->a:Ljava/util/Set;

    .line 935
    .line 936
    invoke-static {}, Lkz;->E()Z

    .line 937
    .line 938
    .line 939
    move-result v3

    .line 940
    if-nez v3, :cond_28

    .line 941
    .line 942
    invoke-static {}, Lkz;->F()Z

    .line 943
    .line 944
    .line 945
    move-result v3

    .line 946
    if-nez v3, :cond_28

    .line 947
    .line 948
    invoke-static {}, Lkz;->G()Z

    .line 949
    .line 950
    .line 951
    move-result v3

    .line 952
    if-nez v3, :cond_28

    .line 953
    .line 954
    const/4 v3, 0x0

    .line 955
    goto :goto_b

    .line 956
    :cond_28
    move v3, v6

    .line 957
    :goto_b
    const-class v4, Landroidx/camera/camera2/compat/quirk/ExtraSupportedSurfaceCombinationsQuirk;

    .line 958
    .line 959
    invoke-virtual {v0, v4, v3}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 960
    .line 961
    .line 962
    move-result v3

    .line 963
    if-eqz v3, :cond_29

    .line 964
    .line 965
    new-instance v3, Landroidx/camera/camera2/compat/quirk/ExtraSupportedSurfaceCombinationsQuirk;

    .line 966
    .line 967
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 968
    .line 969
    .line 970
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 971
    .line 972
    .line 973
    :cond_29
    sget v3, Landroidx/camera/camera2/compat/quirk/Nexus4AndroidLTargetAspectRatioQuirk;->a:I

    .line 974
    .line 975
    invoke-static {v13}, Lkz;->T(Ljava/lang/String;)Z

    .line 976
    .line 977
    .line 978
    const-class v3, Landroidx/camera/camera2/compat/quirk/Nexus4AndroidLTargetAspectRatioQuirk;

    .line 979
    .line 980
    const/4 v4, 0x0

    .line 981
    invoke-virtual {v0, v3, v4}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 982
    .line 983
    .line 984
    move-result v3

    .line 985
    if-eqz v3, :cond_2a

    .line 986
    .line 987
    new-instance v3, Landroidx/camera/camera2/compat/quirk/Nexus4AndroidLTargetAspectRatioQuirk;

    .line 988
    .line 989
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 990
    .line 991
    .line 992
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 993
    .line 994
    .line 995
    :cond_2a
    sget-object v3, Landroidx/camera/camera2/compat/quirk/PreviewPixelHDRnetQuirk;->a:Ljava/util/List;

    .line 996
    .line 997
    invoke-static {v13}, Lkz;->T(Ljava/lang/String;)Z

    .line 998
    .line 999
    .line 1000
    move-result v3

    .line 1001
    const-string v4, "getDefault(...)"

    .line 1002
    .line 1003
    if-eqz v3, :cond_2b

    .line 1004
    .line 1005
    sget-object v3, Landroidx/camera/camera2/compat/quirk/PreviewPixelHDRnetQuirk;->a:Ljava/util/List;

    .line 1006
    .line 1007
    sget-object v5, Landroid/os/Build;->DEVICE:Ljava/lang/String;

    .line 1008
    .line 1009
    invoke-static {v5, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1010
    .line 1011
    .line 1012
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 1013
    .line 1014
    .line 1015
    move-result-object v8

    .line 1016
    invoke-static {v8, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1017
    .line 1018
    .line 1019
    invoke-virtual {v5, v8}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 1020
    .line 1021
    .line 1022
    move-result-object v5

    .line 1023
    invoke-static {v5, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1024
    .line 1025
    .line 1026
    invoke-interface {v3, v5}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 1027
    .line 1028
    .line 1029
    move-result v3

    .line 1030
    if-eqz v3, :cond_2b

    .line 1031
    .line 1032
    move v3, v6

    .line 1033
    goto :goto_c

    .line 1034
    :cond_2b
    const/4 v3, 0x0

    .line 1035
    :goto_c
    const-class v5, Landroidx/camera/camera2/compat/quirk/PreviewPixelHDRnetQuirk;

    .line 1036
    .line 1037
    invoke-virtual {v0, v5, v3}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 1038
    .line 1039
    .line 1040
    move-result v3

    .line 1041
    if-eqz v3, :cond_2c

    .line 1042
    .line 1043
    new-instance v3, Landroidx/camera/camera2/compat/quirk/PreviewPixelHDRnetQuirk;

    .line 1044
    .line 1045
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 1046
    .line 1047
    .line 1048
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1049
    .line 1050
    .line 1051
    :cond_2c
    const-string v3, "Huawei"

    .line 1052
    .line 1053
    invoke-static {v3}, Lkz;->T(Ljava/lang/String;)Z

    .line 1054
    .line 1055
    .line 1056
    move-result v3

    .line 1057
    if-eqz v3, :cond_2d

    .line 1058
    .line 1059
    const-string v3, "mha-l29"

    .line 1060
    .line 1061
    sget-object v5, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 1062
    .line 1063
    invoke-static {v3, v5}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 1064
    .line 1065
    .line 1066
    move-result v3

    .line 1067
    if-eqz v3, :cond_2d

    .line 1068
    .line 1069
    move v3, v6

    .line 1070
    goto :goto_d

    .line 1071
    :cond_2d
    const/4 v3, 0x0

    .line 1072
    :goto_d
    const-class v5, Landroidx/camera/camera2/compat/quirk/RepeatingStreamConstraintForVideoRecordingQuirk;

    .line 1073
    .line 1074
    invoke-virtual {v0, v5, v3}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 1075
    .line 1076
    .line 1077
    move-result v3

    .line 1078
    if-eqz v3, :cond_2e

    .line 1079
    .line 1080
    new-instance v3, Landroidx/camera/camera2/compat/quirk/RepeatingStreamConstraintForVideoRecordingQuirk;

    .line 1081
    .line 1082
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 1083
    .line 1084
    .line 1085
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1086
    .line 1087
    .line 1088
    :cond_2e
    invoke-static {}, La;->bX()Z

    .line 1089
    .line 1090
    .line 1091
    move-result v3

    .line 1092
    if-nez v3, :cond_2f

    .line 1093
    .line 1094
    invoke-static {}, La;->bW()Z

    .line 1095
    .line 1096
    .line 1097
    move-result v3

    .line 1098
    if-nez v3, :cond_2f

    .line 1099
    .line 1100
    const/4 v3, 0x0

    .line 1101
    goto :goto_e

    .line 1102
    :cond_2f
    move v3, v6

    .line 1103
    :goto_e
    const-class v5, Landroidx/camera/camera2/compat/quirk/StillCaptureFlashStopRepeatingQuirk;

    .line 1104
    .line 1105
    invoke-virtual {v0, v5, v3}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 1106
    .line 1107
    .line 1108
    move-result v3

    .line 1109
    if-eqz v3, :cond_30

    .line 1110
    .line 1111
    new-instance v3, Landroidx/camera/camera2/compat/quirk/StillCaptureFlashStopRepeatingQuirk;

    .line 1112
    .line 1113
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 1114
    .line 1115
    .line 1116
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1117
    .line 1118
    .line 1119
    :cond_30
    sget-object v3, Landroidx/camera/camera2/compat/quirk/TorchIsClosedAfterImageCapturingQuirk;->a:Ljava/util/List;

    .line 1120
    .line 1121
    sget-object v5, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 1122
    .line 1123
    invoke-static {v5, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1124
    .line 1125
    .line 1126
    sget-object v8, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 1127
    .line 1128
    invoke-virtual {v5, v8}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 1129
    .line 1130
    .line 1131
    move-result-object v5

    .line 1132
    invoke-static {v5, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1133
    .line 1134
    .line 1135
    invoke-interface {v3, v5}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 1136
    .line 1137
    .line 1138
    move-result v3

    .line 1139
    const-class v5, Landroidx/camera/camera2/compat/quirk/TorchIsClosedAfterImageCapturingQuirk;

    .line 1140
    .line 1141
    invoke-virtual {v0, v5, v3}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 1142
    .line 1143
    .line 1144
    move-result v3

    .line 1145
    if-eqz v3, :cond_31

    .line 1146
    .line 1147
    new-instance v3, Landroidx/camera/camera2/compat/quirk/TorchIsClosedAfterImageCapturingQuirk;

    .line 1148
    .line 1149
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 1150
    .line 1151
    .line 1152
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1153
    .line 1154
    .line 1155
    :cond_31
    sget-object v3, Landroidx/camera/camera2/compat/quirk/SurfaceOrderQuirk;->a:Ljava/util/List;

    .line 1156
    .line 1157
    invoke-static {v7}, Lkz;->T(Ljava/lang/String;)Z

    .line 1158
    .line 1159
    .line 1160
    move-result v3

    .line 1161
    if-eqz v3, :cond_32

    .line 1162
    .line 1163
    sget-object v3, Landroidx/camera/camera2/compat/quirk/SurfaceOrderQuirk;->a:Ljava/util/List;

    .line 1164
    .line 1165
    sget-object v5, Landroid/os/Build;->HARDWARE:Ljava/lang/String;

    .line 1166
    .line 1167
    const-string v8, "HARDWARE"

    .line 1168
    .line 1169
    invoke-static {v5, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1170
    .line 1171
    .line 1172
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 1173
    .line 1174
    .line 1175
    move-result-object v8

    .line 1176
    invoke-static {v8, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1177
    .line 1178
    .line 1179
    invoke-virtual {v5, v8}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 1180
    .line 1181
    .line 1182
    move-result-object v4

    .line 1183
    invoke-static {v4, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1184
    .line 1185
    .line 1186
    invoke-interface {v3, v4}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 1187
    .line 1188
    .line 1189
    move-result v3

    .line 1190
    if-eqz v3, :cond_32

    .line 1191
    .line 1192
    move v4, v6

    .line 1193
    goto :goto_f

    .line 1194
    :cond_32
    const/4 v4, 0x0

    .line 1195
    :goto_f
    const-class v3, Landroidx/camera/camera2/compat/quirk/SurfaceOrderQuirk;

    .line 1196
    .line 1197
    invoke-virtual {v0, v3, v4}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 1198
    .line 1199
    .line 1200
    move-result v3

    .line 1201
    if-eqz v3, :cond_33

    .line 1202
    .line 1203
    new-instance v3, Landroidx/camera/camera2/compat/quirk/SurfaceOrderQuirk;

    .line 1204
    .line 1205
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 1206
    .line 1207
    .line 1208
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1209
    .line 1210
    .line 1211
    :cond_33
    const-class v3, Landroidx/camera/camera2/compat/quirk/CaptureSessionOnClosedNotCalledQuirk;

    .line 1212
    .line 1213
    const/4 v4, 0x0

    .line 1214
    invoke-virtual {v0, v3, v4}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 1215
    .line 1216
    .line 1217
    move-result v3

    .line 1218
    if-eqz v3, :cond_34

    .line 1219
    .line 1220
    new-instance v3, Landroidx/camera/camera2/compat/quirk/CaptureSessionOnClosedNotCalledQuirk;

    .line 1221
    .line 1222
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 1223
    .line 1224
    .line 1225
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1226
    .line 1227
    .line 1228
    :cond_34
    const-class v3, Landroidx/camera/camera2/compat/quirk/UnsupportedFormatsQuirk;

    .line 1229
    .line 1230
    invoke-static {}, La;->bV()Z

    .line 1231
    .line 1232
    .line 1233
    move-result v5

    .line 1234
    invoke-virtual {v0, v3, v5}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 1235
    .line 1236
    .line 1237
    move-result v3

    .line 1238
    if-eqz v3, :cond_35

    .line 1239
    .line 1240
    new-instance v3, Landroidx/camera/camera2/compat/quirk/UnsupportedFormatsQuirk;

    .line 1241
    .line 1242
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 1243
    .line 1244
    .line 1245
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1246
    .line 1247
    .line 1248
    :cond_35
    sget-object v3, Landroidx/camera/camera2/compat/quirk/ZslDisablerQuirk;->a:Ljava/util/List;

    .line 1249
    .line 1250
    invoke-static {v7}, Lkz;->T(Ljava/lang/String;)Z

    .line 1251
    .line 1252
    .line 1253
    move-result v3

    .line 1254
    if-eqz v3, :cond_36

    .line 1255
    .line 1256
    sget-object v3, Landroidx/camera/camera2/compat/quirk/ZslDisablerQuirk;->a:Ljava/util/List;

    .line 1257
    .line 1258
    invoke-static {v3}, La;->bU(Ljava/util/List;)Z

    .line 1259
    .line 1260
    .line 1261
    move-result v3

    .line 1262
    if-nez v3, :cond_3a

    .line 1263
    .line 1264
    :cond_36
    invoke-static {v12}, Lkz;->T(Ljava/lang/String;)Z

    .line 1265
    .line 1266
    .line 1267
    move-result v3

    .line 1268
    if-nez v3, :cond_37

    .line 1269
    .line 1270
    invoke-static {v14}, Lkz;->T(Ljava/lang/String;)Z

    .line 1271
    .line 1272
    .line 1273
    move-result v3

    .line 1274
    if-nez v3, :cond_37

    .line 1275
    .line 1276
    invoke-static {v9}, Lkz;->T(Ljava/lang/String;)Z

    .line 1277
    .line 1278
    .line 1279
    move-result v3

    .line 1280
    if-eqz v3, :cond_38

    .line 1281
    .line 1282
    :cond_37
    sget-object v3, Landroidx/camera/camera2/compat/quirk/ZslDisablerQuirk;->b:Ljava/util/List;

    .line 1283
    .line 1284
    invoke-static {v3}, La;->bU(Ljava/util/List;)Z

    .line 1285
    .line 1286
    .line 1287
    move-result v3

    .line 1288
    if-nez v3, :cond_3a

    .line 1289
    .line 1290
    :cond_38
    const-string v3, "Motorola"

    .line 1291
    .line 1292
    invoke-static {v3}, Lkz;->T(Ljava/lang/String;)Z

    .line 1293
    .line 1294
    .line 1295
    move-result v3

    .line 1296
    if-eqz v3, :cond_39

    .line 1297
    .line 1298
    sget-object v3, Landroidx/camera/camera2/compat/quirk/ZslDisablerQuirk;->c:Ljava/util/List;

    .line 1299
    .line 1300
    invoke-static {v3}, La;->bU(Ljava/util/List;)Z

    .line 1301
    .line 1302
    .line 1303
    move-result v3

    .line 1304
    if-nez v3, :cond_3a

    .line 1305
    .line 1306
    :cond_39
    sget-object v3, Landroidx/camera/camera2/compat/quirk/ZslDisablerQuirk;->d:Ljava/util/List;

    .line 1307
    .line 1308
    invoke-static {v3}, La;->bU(Ljava/util/List;)Z

    .line 1309
    .line 1310
    .line 1311
    move-result v3

    .line 1312
    if-eqz v3, :cond_3b

    .line 1313
    .line 1314
    :cond_3a
    move v5, v6

    .line 1315
    goto :goto_10

    .line 1316
    :cond_3b
    move v5, v4

    .line 1317
    :goto_10
    const-class v3, Landroidx/camera/camera2/compat/quirk/ZslDisablerQuirk;

    .line 1318
    .line 1319
    invoke-virtual {v0, v3, v5}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 1320
    .line 1321
    .line 1322
    move-result v3

    .line 1323
    if-eqz v3, :cond_3c

    .line 1324
    .line 1325
    new-instance v3, Landroidx/camera/camera2/compat/quirk/ZslDisablerQuirk;

    .line 1326
    .line 1327
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 1328
    .line 1329
    .line 1330
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1331
    .line 1332
    .line 1333
    :cond_3c
    sget-object v3, Landroidx/camera/camera2/compat/quirk/SmallDisplaySizeQuirk;->a:Ljava/util/Map;

    .line 1334
    .line 1335
    sget-object v4, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 1336
    .line 1337
    invoke-static {v4, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1338
    .line 1339
    .line 1340
    sget-object v5, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 1341
    .line 1342
    invoke-virtual {v4, v5}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 1343
    .line 1344
    .line 1345
    move-result-object v4

    .line 1346
    invoke-static {v4, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1347
    .line 1348
    .line 1349
    invoke-interface {v3, v4}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 1350
    .line 1351
    .line 1352
    move-result v3

    .line 1353
    const-class v4, Landroidx/camera/camera2/compat/quirk/SmallDisplaySizeQuirk;

    .line 1354
    .line 1355
    invoke-virtual {v0, v4, v3}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 1356
    .line 1357
    .line 1358
    move-result v3

    .line 1359
    if-eqz v3, :cond_3d

    .line 1360
    .line 1361
    new-instance v3, Landroidx/camera/camera2/compat/quirk/SmallDisplaySizeQuirk;

    .line 1362
    .line 1363
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 1364
    .line 1365
    .line 1366
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1367
    .line 1368
    .line 1369
    :cond_3d
    const-class v3, Landroidx/camera/camera2/compat/quirk/PreviewUnderExposureQuirk;

    .line 1370
    .line 1371
    sget-boolean v4, Landroidx/camera/camera2/compat/quirk/PreviewUnderExposureQuirk;->b:Z

    .line 1372
    .line 1373
    invoke-virtual {v0, v3, v4}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 1374
    .line 1375
    .line 1376
    move-result v0

    .line 1377
    if-eqz v0, :cond_3e

    .line 1378
    .line 1379
    sget-object v0, Landroidx/camera/camera2/compat/quirk/PreviewUnderExposureQuirk;->a:Landroidx/camera/camera2/compat/quirk/PreviewUnderExposureQuirk;

    .line 1380
    .line 1381
    invoke-interface {v2, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1382
    .line 1383
    .line 1384
    :cond_3e
    invoke-direct {v1, v2}, Lya;-><init>(Ljava/util/List;)V

    .line 1385
    .line 1386
    .line 1387
    sput-object v1, Lro;->a:Lya;

    .line 1388
    .line 1389
    invoke-static {}, Lro;->b()Lya;

    .line 1390
    .line 1391
    .line 1392
    move-result-object v0

    .line 1393
    invoke-static {v0}, Lya;->n(Lya;)V

    .line 1394
    .line 1395
    .line 1396
    const-string v0, "DeviceQuirks"

    .line 1397
    .line 1398
    const/4 v1, 0x3

    .line 1399
    invoke-static {v0, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 1400
    .line 1401
    .line 1402
    return-void
.end method
