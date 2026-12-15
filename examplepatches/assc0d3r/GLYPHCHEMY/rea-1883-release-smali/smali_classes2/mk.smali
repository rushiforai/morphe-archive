.class public final synthetic Lmk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxh;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lmk;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lmk;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 14

    .line 1
    iget v0, p0, Lmk;->$cid:I

    .line 2
    .line 3
    const-string v1, "Check failed."

    .line 4
    .line 5
    const/4 v2, 0x3

    .line 6
    const-string v3, "CXCP"

    .line 7
    .line 8
    const/4 v4, 0x0

    .line 9
    const/4 v5, 0x0

    .line 10
    const/4 v6, 0x1

    .line 11
    packed-switch v0, :pswitch_data_0

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lmk;->a:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast p0, Lsj;

    .line 17
    .line 18
    iget-object p0, p0, Lsj;->a:Laxn;

    .line 19
    .line 20
    invoke-virtual {p0}, Laxn;->t()Lya;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    const-class v0, Landroidx/camera/camera2/compat/quirk/UltraWideFlashCaptureUnderexposureQuirk;

    .line 25
    .line 26
    invoke-virtual {p0, v0}, Lya;->m(Ljava/lang/Class;)Z

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    return-object v4

    .line 35
    :pswitch_0
    iget-object p0, p0, Lmk;->a:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast p0, Lrr;

    .line 38
    .line 39
    iget-object p0, p0, Lrr;->b:Lactd;

    .line 40
    .line 41
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    move-object v4, p0

    .line 46
    check-cast v4, Luj;

    .line 47
    .line 48
    return-object v4

    .line 49
    :pswitch_1
    sget-boolean v0, Lrr;->a:Z

    .line 50
    .line 51
    iget-object p0, p0, Lmk;->a:Ljava/lang/Object;

    .line 52
    .line 53
    sget-object v0, Lzk;->a:Lzj;

    .line 54
    .line 55
    invoke-interface {p0}, Lth;->a()Lzk;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    invoke-virtual {v0, p0}, Lzj;->d(Lzk;)Z

    .line 60
    .line 61
    .line 62
    move-result p0

    .line 63
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 64
    .line 65
    .line 66
    move-result-object v4

    .line 67
    return-object v4

    .line 68
    :pswitch_2
    iget-object p0, p0, Lmk;->a:Ljava/lang/Object;

    .line 69
    .line 70
    check-cast p0, Landroidx/camera/camera2/compat/quirk/CamcorderProfileResolutionQuirk;

    .line 71
    .line 72
    iget-object p0, p0, Landroidx/camera/camera2/compat/quirk/CamcorderProfileResolutionQuirk;->b:Lagb;

    .line 73
    .line 74
    const/16 v0, 0x22

    .line 75
    .line 76
    invoke-virtual {p0, v0}, Lagb;->f(I)[Landroid/util/Size;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    if-eqz p0, :cond_0

    .line 81
    .line 82
    invoke-static {p0}, Lacsp;->g([Ljava/lang/Object;)Ljava/util/List;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    if-nez p0, :cond_1

    .line 87
    .line 88
    :cond_0
    sget-object p0, Lacuo;->a:Lacuo;

    .line 89
    .line 90
    :cond_1
    move-object v4, p0

    .line 91
    invoke-static {v3, v2}, Lamq;->f(Ljava/lang/String;I)Z

    .line 92
    .line 93
    .line 94
    move-result p0

    .line 95
    if-eqz p0, :cond_f

    .line 96
    .line 97
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 98
    .line 99
    .line 100
    return-object v4

    .line 101
    :pswitch_3
    sget-object v0, Landroid/hardware/camera2/CameraCharacteristics;->CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 102
    .line 103
    const-string v1, "CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES"

    .line 104
    .line 105
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    iget-object p0, p0, Lmk;->a:Ljava/lang/Object;

    .line 109
    .line 110
    invoke-interface {p0, v0}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    check-cast p0, [Landroid/util/Range;

    .line 115
    .line 116
    if-eqz p0, :cond_f

    .line 117
    .line 118
    array-length v0, p0

    .line 119
    if-eqz v0, :cond_f

    .line 120
    .line 121
    :goto_0
    if-ge v5, v0, :cond_f

    .line 122
    .line 123
    aget-object v1, p0, v5

    .line 124
    .line 125
    invoke-virtual {v1}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 126
    .line 127
    .line 128
    move-result-object v2

    .line 129
    check-cast v2, Ljava/lang/Integer;

    .line 130
    .line 131
    invoke-virtual {v1}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 132
    .line 133
    .line 134
    move-result-object v3

    .line 135
    check-cast v3, Ljava/lang/Integer;

    .line 136
    .line 137
    invoke-virtual {v1}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 138
    .line 139
    .line 140
    move-result-object v6

    .line 141
    check-cast v6, Ljava/lang/Number;

    .line 142
    .line 143
    invoke-virtual {v6}, Ljava/lang/Number;->intValue()I

    .line 144
    .line 145
    .line 146
    move-result v6

    .line 147
    const/16 v7, 0x3e8

    .line 148
    .line 149
    if-lt v6, v7, :cond_2

    .line 150
    .line 151
    invoke-virtual {v1}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 152
    .line 153
    .line 154
    move-result-object v2

    .line 155
    check-cast v2, Ljava/lang/Number;

    .line 156
    .line 157
    invoke-virtual {v2}, Ljava/lang/Number;->intValue()I

    .line 158
    .line 159
    .line 160
    move-result v2

    .line 161
    div-int/2addr v2, v7

    .line 162
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 163
    .line 164
    .line 165
    move-result-object v2

    .line 166
    :cond_2
    invoke-virtual {v1}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 167
    .line 168
    .line 169
    move-result-object v6

    .line 170
    check-cast v6, Ljava/lang/Number;

    .line 171
    .line 172
    invoke-virtual {v6}, Ljava/lang/Number;->intValue()I

    .line 173
    .line 174
    .line 175
    move-result v6

    .line 176
    if-lt v6, v7, :cond_3

    .line 177
    .line 178
    invoke-virtual {v1}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 179
    .line 180
    .line 181
    move-result-object v1

    .line 182
    check-cast v1, Ljava/lang/Number;

    .line 183
    .line 184
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 185
    .line 186
    .line 187
    move-result v1

    .line 188
    div-int/2addr v1, v7

    .line 189
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 190
    .line 191
    .line 192
    move-result-object v3

    .line 193
    :cond_3
    new-instance v1, Landroid/util/Range;

    .line 194
    .line 195
    invoke-direct {v1, v3, v2}, Landroid/util/Range;-><init>(Ljava/lang/Comparable;Ljava/lang/Comparable;)V

    .line 196
    .line 197
    .line 198
    invoke-virtual {v1}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 199
    .line 200
    .line 201
    move-result-object v2

    .line 202
    check-cast v2, Ljava/lang/Integer;

    .line 203
    .line 204
    if-eqz v2, :cond_5

    .line 205
    .line 206
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 207
    .line 208
    .line 209
    move-result v2

    .line 210
    const/16 v3, 0x1e

    .line 211
    .line 212
    if-ne v2, v3, :cond_5

    .line 213
    .line 214
    if-eqz v4, :cond_4

    .line 215
    .line 216
    invoke-virtual {v1}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 217
    .line 218
    .line 219
    move-result-object v2

    .line 220
    check-cast v2, Ljava/lang/Number;

    .line 221
    .line 222
    invoke-virtual {v2}, Ljava/lang/Number;->intValue()I

    .line 223
    .line 224
    .line 225
    move-result v2

    .line 226
    invoke-virtual {v4}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 227
    .line 228
    .line 229
    move-result-object v3

    .line 230
    check-cast v3, Ljava/lang/Number;

    .line 231
    .line 232
    invoke-virtual {v3}, Ljava/lang/Number;->intValue()I

    .line 233
    .line 234
    .line 235
    move-result v3

    .line 236
    if-ge v2, v3, :cond_5

    .line 237
    .line 238
    :cond_4
    move-object v4, v1

    .line 239
    :cond_5
    add-int/lit8 v5, v5, 0x1

    .line 240
    .line 241
    goto :goto_0

    .line 242
    :pswitch_4
    sget-object v0, Lro;->a:Lya;

    .line 243
    .line 244
    const-class v0, Landroidx/camera/camera2/compat/quirk/UnsupportedFormatsQuirk;

    .line 245
    .line 246
    invoke-static {v0}, Lro;->a(Ljava/lang/Class;)Lase;

    .line 247
    .line 248
    .line 249
    move-result-object v0

    .line 250
    check-cast v0, Landroidx/camera/camera2/compat/quirk/UnsupportedFormatsQuirk;

    .line 251
    .line 252
    if-eqz v0, :cond_8

    .line 253
    .line 254
    iget-object p0, p0, Lmk;->a:Ljava/lang/Object;

    .line 255
    .line 256
    check-cast p0, Lagb;

    .line 257
    .line 258
    iget-object p0, p0, Lagb;->b:Ljava/lang/Object;

    .line 259
    .line 260
    if-nez p0, :cond_6

    .line 261
    .line 262
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 263
    .line 264
    .line 265
    move-result-object p0

    .line 266
    goto :goto_1

    .line 267
    :cond_6
    sget-object v0, Landroid/hardware/camera2/CameraCharacteristics;->LENS_FACING:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 268
    .line 269
    const-string v1, "LENS_FACING"

    .line 270
    .line 271
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 272
    .line 273
    .line 274
    invoke-interface {p0, v0}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 275
    .line 276
    .line 277
    move-result-object p0

    .line 278
    check-cast p0, Ljava/lang/Integer;

    .line 279
    .line 280
    :goto_1
    new-instance v0, Ljava/util/ArrayList;

    .line 281
    .line 282
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 283
    .line 284
    .line 285
    invoke-static {}, La;->bV()Z

    .line 286
    .line 287
    .line 288
    move-result v1

    .line 289
    if-eqz v1, :cond_7

    .line 290
    .line 291
    if-eqz p0, :cond_7

    .line 292
    .line 293
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 294
    .line 295
    .line 296
    move-result p0

    .line 297
    if-ne p0, v6, :cond_7

    .line 298
    .line 299
    const/16 p0, 0x20

    .line 300
    .line 301
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 302
    .line 303
    .line 304
    move-result-object p0

    .line 305
    invoke-interface {v0, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 306
    .line 307
    .line 308
    :cond_7
    invoke-static {v0}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 309
    .line 310
    .line 311
    move-result-object v4

    .line 312
    if-nez v4, :cond_f

    .line 313
    .line 314
    :cond_8
    sget-object v4, Lacuq;->a:Lacuq;

    .line 315
    .line 316
    return-object v4

    .line 317
    :pswitch_5
    sget-object v0, Landroid/hardware/camera2/CameraCharacteristics;->SCALER_STREAM_CONFIGURATION_MAP:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 318
    .line 319
    const-string v1, "SCALER_STREAM_CONFIGURATION_MAP"

    .line 320
    .line 321
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 322
    .line 323
    .line 324
    iget-object p0, p0, Lmk;->a:Ljava/lang/Object;

    .line 325
    .line 326
    check-cast p0, Lqv;

    .line 327
    .line 328
    iget-object p0, p0, Lqv;->a:Lzk;

    .line 329
    .line 330
    invoke-interface {p0, v0}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 331
    .line 332
    .line 333
    move-result-object p0

    .line 334
    if-eqz p0, :cond_9

    .line 335
    .line 336
    move-object v4, p0

    .line 337
    check-cast v4, Landroid/hardware/camera2/params/StreamConfigurationMap;

    .line 338
    .line 339
    return-object v4

    .line 340
    :cond_9
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 341
    .line 342
    const-string v0, "Required value was null."

    .line 343
    .line 344
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 345
    .line 346
    .line 347
    throw p0

    .line 348
    :pswitch_6
    iget-object p0, p0, Lmk;->a:Ljava/lang/Object;

    .line 349
    .line 350
    check-cast p0, Lql;

    .line 351
    .line 352
    invoke-virtual {p0}, Lql;->a()Last;

    .line 353
    .line 354
    .line 355
    move-result-object v0

    .line 356
    invoke-virtual {v0}, Last;->r()Z

    .line 357
    .line 358
    .line 359
    move-result v0

    .line 360
    if-eqz v0, :cond_b

    .line 361
    .line 362
    invoke-virtual {p0}, Lql;->b()Lasu;

    .line 363
    .line 364
    .line 365
    move-result-object v0

    .line 366
    iget-object v0, v0, Lasu;->b:Lass;

    .line 367
    .line 368
    if-eqz v0, :cond_a

    .line 369
    .line 370
    new-instance v1, Ljava/util/ArrayList;

    .line 371
    .line 372
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 373
    .line 374
    .line 375
    invoke-virtual {p0}, Lql;->b()Lasu;

    .line 376
    .line 377
    .line 378
    move-result-object v2

    .line 379
    invoke-virtual {v2}, Lasu;->g()Ljava/util/List;

    .line 380
    .line 381
    .line 382
    move-result-object v2

    .line 383
    const-string v3, "getSurfaces(...)"

    .line 384
    .line 385
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 386
    .line 387
    .line 388
    invoke-interface {v1, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 389
    .line 390
    .line 391
    iget-object v0, v0, Lass;->a:Lard;

    .line 392
    .line 393
    const-string v2, "getSurface(...)"

    .line 394
    .line 395
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 396
    .line 397
    .line 398
    invoke-interface {v1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 399
    .line 400
    .line 401
    invoke-static {v1}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 402
    .line 403
    .line 404
    move-result-object v4

    .line 405
    if-nez v4, :cond_f

    .line 406
    .line 407
    :cond_a
    invoke-virtual {p0}, Lql;->b()Lasu;

    .line 408
    .line 409
    .line 410
    move-result-object p0

    .line 411
    invoke-virtual {p0}, Lasu;->g()Ljava/util/List;

    .line 412
    .line 413
    .line 414
    move-result-object v4

    .line 415
    return-object v4

    .line 416
    :cond_b
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 417
    .line 418
    invoke-direct {p0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 419
    .line 420
    .line 421
    throw p0

    .line 422
    :pswitch_7
    iget-object p0, p0, Lmk;->a:Ljava/lang/Object;

    .line 423
    .line 424
    check-cast p0, Lql;

    .line 425
    .line 426
    invoke-virtual {p0}, Lql;->a()Last;

    .line 427
    .line 428
    .line 429
    move-result-object v0

    .line 430
    invoke-virtual {v0}, Last;->r()Z

    .line 431
    .line 432
    .line 433
    move-result v0

    .line 434
    if-eqz v0, :cond_c

    .line 435
    .line 436
    invoke-virtual {p0}, Lql;->a()Last;

    .line 437
    .line 438
    .line 439
    move-result-object p0

    .line 440
    invoke-virtual {p0}, Lasn;->a()Lasu;

    .line 441
    .line 442
    .line 443
    move-result-object v4

    .line 444
    return-object v4

    .line 445
    :cond_c
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 446
    .line 447
    invoke-direct {p0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 448
    .line 449
    .line 450
    throw p0

    .line 451
    :pswitch_8
    new-instance v4, Last;

    .line 452
    .line 453
    invoke-direct {v4}, Last;-><init>()V

    .line 454
    .line 455
    .line 456
    iget-object p0, p0, Lmk;->a:Ljava/lang/Object;

    .line 457
    .line 458
    check-cast p0, Lql;

    .line 459
    .line 460
    iget-object v0, p0, Lql;->a:Ljava/util/Collection;

    .line 461
    .line 462
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 463
    .line 464
    .line 465
    move-result-object v0

    .line 466
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 467
    .line 468
    .line 469
    move-result v1

    .line 470
    if-eqz v1, :cond_d

    .line 471
    .line 472
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 473
    .line 474
    .line 475
    move-result-object v1

    .line 476
    check-cast v1, Lans;

    .line 477
    .line 478
    iget-boolean v2, p0, Lql;->b:Z

    .line 479
    .line 480
    invoke-static {v1, v2}, Ljz;->B(Lans;Z)Lasu;

    .line 481
    .line 482
    .line 483
    move-result-object v1

    .line 484
    invoke-virtual {v4, v1}, Last;->q(Lasu;)V

    .line 485
    .line 486
    .line 487
    goto :goto_2

    .line 488
    :cond_d
    iget-object p0, p0, Lql;->c:Laqz;

    .line 489
    .line 490
    if-eqz p0, :cond_f

    .line 491
    .line 492
    invoke-virtual {v4}, Last;->r()Z

    .line 493
    .line 494
    .line 495
    move-result v0

    .line 496
    if-eqz v0, :cond_f

    .line 497
    .line 498
    invoke-static {v4, p0}, Ljz;->A(Last;Laqz;)V

    .line 499
    .line 500
    .line 501
    return-object v4

    .line 502
    :pswitch_9
    iget-object p0, p0, Lmk;->a:Ljava/lang/Object;

    .line 503
    .line 504
    check-cast p0, Lqf;

    .line 505
    .line 506
    iget-object p0, p0, Lqf;->a:Lth;

    .line 507
    .line 508
    invoke-static {p0}, Ljz;->Y(Lth;)Lya;

    .line 509
    .line 510
    .line 511
    move-result-object v4

    .line 512
    return-object v4

    .line 513
    :pswitch_a
    iget-object p0, p0, Lmk;->a:Ljava/lang/Object;

    .line 514
    .line 515
    check-cast p0, Lph;

    .line 516
    .line 517
    iget-object p0, p0, Lph;->a:Lth;

    .line 518
    .line 519
    invoke-static {p0}, Ljz;->Y(Lth;)Lya;

    .line 520
    .line 521
    .line 522
    move-result-object v4

    .line 523
    return-object v4

    .line 524
    :pswitch_b
    iget-object p0, p0, Lmk;->a:Ljava/lang/Object;

    .line 525
    .line 526
    check-cast p0, Lph;

    .line 527
    .line 528
    iget-object p0, p0, Lph;->a:Lth;

    .line 529
    .line 530
    sget-object v0, Lzk;->a:Lzj;

    .line 531
    .line 532
    invoke-interface {p0}, Lth;->a()Lzk;

    .line 533
    .line 534
    .line 535
    move-result-object p0

    .line 536
    invoke-virtual {v0, p0}, Lzj;->d(Lzk;)Z

    .line 537
    .line 538
    .line 539
    move-result p0

    .line 540
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 541
    .line 542
    .line 543
    move-result-object v4

    .line 544
    return-object v4

    .line 545
    :pswitch_c
    iget-object p0, p0, Lmk;->a:Ljava/lang/Object;

    .line 546
    .line 547
    check-cast p0, Lph;

    .line 548
    .line 549
    iget-object v0, p0, Lph;->b:Lva;

    .line 550
    .line 551
    iget-object p0, p0, Lph;->a:Lth;

    .line 552
    .line 553
    new-instance v1, Lvs;

    .line 554
    .line 555
    invoke-direct {v1, p0, v0}, Lvs;-><init>(Lth;Lva;)V

    .line 556
    .line 557
    .line 558
    invoke-virtual {v1}, Lvs;->a()Lvu;

    .line 559
    .line 560
    .line 561
    move-result-object v4

    .line 562
    return-object v4

    .line 563
    :pswitch_d
    const-string v0, "CameraFactoryAdapter#appComponent"

    .line 564
    .line 565
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 566
    .line 567
    .line 568
    iget-object p0, p0, Lmk;->a:Ljava/lang/Object;

    .line 569
    .line 570
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 571
    .line 572
    .line 573
    move-result-wide v0

    .line 574
    new-instance v7, Lagb;

    .line 575
    .line 576
    check-cast p0, Lpe;

    .line 577
    .line 578
    iget-object v8, p0, Lpe;->a:Lacth;

    .line 579
    .line 580
    invoke-interface {v8}, Lacth;->a()Ljava/lang/Object;

    .line 581
    .line 582
    .line 583
    move-result-object v8

    .line 584
    move-object v10, v8

    .line 585
    check-cast v10, Lzq;

    .line 586
    .line 587
    iget-object v8, p0, Lpe;->e:Landroid/content/Context;

    .line 588
    .line 589
    iget-object v9, p0, Lpe;->b:Laqp;

    .line 590
    .line 591
    iget-object v11, p0, Lpe;->i:Lagb;

    .line 592
    .line 593
    iget-object v12, p0, Lpe;->f:Lpd;

    .line 594
    .line 595
    iget-object v13, p0, Lpe;->c:Lalb;

    .line 596
    .line 597
    invoke-direct/range {v7 .. v13}, Lagb;-><init>(Landroid/content/Context;Laqp;Lzq;Lagb;Lpd;Lalb;)V

    .line 598
    .line 599
    .line 600
    new-instance p0, Laxn;

    .line 601
    .line 602
    invoke-direct {p0, v7}, Laxn;-><init>(Lagb;)V

    .line 603
    .line 604
    .line 605
    invoke-static {v3, v2}, Lamq;->f(Ljava/lang/String;I)Z

    .line 606
    .line 607
    .line 608
    move-result v2

    .line 609
    if-eqz v2, :cond_e

    .line 610
    .line 611
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 612
    .line 613
    .line 614
    move-result-wide v2

    .line 615
    sget v7, Ladba;->b:I

    .line 616
    .line 617
    sub-long/2addr v2, v0

    .line 618
    sget-object v0, Ladbc;->a:Ladbc;

    .line 619
    .line 620
    invoke-static {v2, v3, v0}, Lacyo;->N(JLadbc;)J

    .line 621
    .line 622
    .line 623
    move-result-wide v0

    .line 624
    sget-object v2, Ladbc;->c:Ladbc;

    .line 625
    .line 626
    invoke-static {v0, v1, v2}, Ladba;->a(JLadbc;)D

    .line 627
    .line 628
    .line 629
    move-result-wide v0

    .line 630
    invoke-static {v0, v1}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 631
    .line 632
    .line 633
    move-result-object v0

    .line 634
    new-array v1, v6, [Ljava/lang/Object;

    .line 635
    .line 636
    aput-object v0, v1, v5

    .line 637
    .line 638
    invoke-static {v1, v6}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 639
    .line 640
    .line 641
    move-result-object v0

    .line 642
    const-string v1, "%.3f ms"

    .line 643
    .line 644
    invoke-static {v4, v1, v0}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 645
    .line 646
    .line 647
    move-result-object v0

    .line 648
    const-string v1, "format(...)"

    .line 649
    .line 650
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 651
    .line 652
    .line 653
    :cond_e
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 654
    .line 655
    .line 656
    move-object v4, p0

    .line 657
    goto :goto_3

    .line 658
    :pswitch_e
    iget-object p0, p0, Lmk;->a:Ljava/lang/Object;

    .line 659
    .line 660
    new-instance v4, Lnf;

    .line 661
    .line 662
    check-cast p0, Lapc;

    .line 663
    .line 664
    invoke-direct {v4, p0}, Lnf;-><init>(Lapc;)V

    .line 665
    .line 666
    .line 667
    goto :goto_3

    .line 668
    :pswitch_f
    new-instance v4, Lapc;

    .line 669
    .line 670
    new-instance v0, Lms;

    .line 671
    .line 672
    iget-object p0, p0, Lmk;->a:Ljava/lang/Object;

    .line 673
    .line 674
    invoke-direct {v0, p0, v5}, Lms;-><init>(Ljava/lang/Object;I)V

    .line 675
    .line 676
    .line 677
    invoke-direct {v4, v0}, Lapc;-><init>(Ljava/lang/Runnable;)V

    .line 678
    .line 679
    .line 680
    goto :goto_3

    .line 681
    :pswitch_10
    new-instance v4, Lcfp;

    .line 682
    .line 683
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 684
    .line 685
    .line 686
    iget-object p0, p0, Lmk;->a:Ljava/lang/Object;

    .line 687
    .line 688
    check-cast p0, Lmt;

    .line 689
    .line 690
    invoke-virtual {p0}, Lmt;->j()Lapc;

    .line 691
    .line 692
    .line 693
    move-result-object p0

    .line 694
    invoke-virtual {p0}, Lapc;->r()Lcsv;

    .line 695
    .line 696
    .line 697
    move-result-object p0

    .line 698
    invoke-virtual {p0, v4}, Lcsv;->q(Lcfp;)V

    .line 699
    .line 700
    .line 701
    goto :goto_3

    .line 702
    :pswitch_11
    iget-object p0, p0, Lmk;->a:Ljava/lang/Object;

    .line 703
    .line 704
    :try_start_0
    move-object v0, p0

    .line 705
    check-cast v0, Lmr;

    .line 706
    .line 707
    invoke-virtual {v0}, Lmr;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 708
    .line 709
    .line 710
    move-result-object v0

    .line 711
    check-cast p0, Lmr;

    .line 712
    .line 713
    invoke-virtual {p0}, Lmr;->getComponentName()Landroid/content/ComponentName;

    .line 714
    .line 715
    .line 716
    move-result-object p0

    .line 717
    const/high16 v1, 0xc0000

    .line 718
    .line 719
    invoke-virtual {v0, p0, v1}, Landroid/content/pm/PackageManager;->getActivityInfo(Landroid/content/ComponentName;I)Landroid/content/pm/ActivityInfo;

    .line 720
    .line 721
    .line 722
    move-result-object p0

    .line 723
    const-string v0, "getActivityInfo(...)"

    .line 724
    .line 725
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 726
    .line 727
    .line 728
    iget-boolean v5, p0, Landroid/content/pm/ActivityInfo;->exported:Z
    :try_end_0
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 729
    .line 730
    :catch_0
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 731
    .line 732
    .line 733
    move-result-object v4

    .line 734
    goto :goto_3

    .line 735
    :pswitch_12
    iget-object p0, p0, Lmk;->a:Ljava/lang/Object;

    .line 736
    .line 737
    new-instance v4, Lefl;

    .line 738
    .line 739
    check-cast p0, Lmr;

    .line 740
    .line 741
    iget-object p0, p0, Lmr;->l:Lmo;

    .line 742
    .line 743
    invoke-direct {v4, p0}, Lefl;-><init>(Ljava/util/concurrent/Executor;)V

    .line 744
    .line 745
    .line 746
    goto :goto_3

    .line 747
    :pswitch_13
    new-instance v4, Lcfp;

    .line 748
    .line 749
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 750
    .line 751
    .line 752
    iget-object p0, p0, Lmk;->a:Ljava/lang/Object;

    .line 753
    .line 754
    check-cast p0, Lmr;

    .line 755
    .line 756
    invoke-virtual {p0}, Lmr;->r()Lapc;

    .line 757
    .line 758
    .line 759
    move-result-object p0

    .line 760
    invoke-virtual {p0}, Lapc;->r()Lcsv;

    .line 761
    .line 762
    .line 763
    move-result-object p0

    .line 764
    invoke-virtual {p0, v4}, Lcsv;->q(Lcfp;)V

    .line 765
    .line 766
    .line 767
    :cond_f
    :goto_3
    return-object v4

    .line 768
    nop

    .line 769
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
