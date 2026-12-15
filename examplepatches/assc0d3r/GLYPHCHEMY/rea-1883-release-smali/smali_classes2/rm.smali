.class public final synthetic Lrm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxh;


# instance fields
.field public final synthetic a:Laxn;


# direct methods
.method public synthetic constructor <init>(Laxn;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrm;->a:Laxn;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 15

    .line 1
    sget-object v0, Lash;->b:Lash;

    .line 2
    .line 3
    :try_start_0
    iget-object v0, v0, Lash;->c:Lasy;

    .line 4
    .line 5
    iget-object v0, v0, Lasy;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 6
    .line 7
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    instance-of v1, v0, Lasw;

    .line 12
    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    check-cast v0, Lasw;

    .line 16
    .line 17
    invoke-virtual {v0}, Lasw;->a()Ljava/lang/Throwable;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    new-instance v1, Lava;

    .line 22
    .line 23
    invoke-direct {v1, v0}, Lava;-><init>(Ljava/lang/Throwable;)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    invoke-static {v0}, Laus;->o(Ljava/lang/Object;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    :goto_0
    invoke-interface {v1}, Lycb;->get()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    check-cast v0, Lasf;
    :try_end_0
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_0

    .line 36
    .line 37
    iget-object p0, p0, Lrm;->a:Laxn;

    .line 38
    .line 39
    const-string v1, "get(...)"

    .line 40
    .line 41
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    new-instance v1, Ljava/util/ArrayList;

    .line 45
    .line 46
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 47
    .line 48
    .line 49
    iget-object v2, p0, Laxn;->a:Ljava/lang/Object;

    .line 50
    .line 51
    if-nez v2, :cond_2

    .line 52
    .line 53
    const/4 p0, 0x6

    .line 54
    const-string v0, "CXCP"

    .line 55
    .line 56
    invoke-static {v0, p0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 57
    .line 58
    .line 59
    move-result p0

    .line 60
    if-eqz p0, :cond_1

    .line 61
    .line 62
    const-string p0, "Failed to enable quirks: camera metadata injection failed"

    .line 63
    .line 64
    invoke-static {v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 65
    .line 66
    .line 67
    :cond_1
    new-instance p0, Lya;

    .line 68
    .line 69
    invoke-direct {p0, v1}, Lya;-><init>(Ljava/util/List;)V

    .line 70
    .line 71
    .line 72
    return-object p0

    .line 73
    :cond_2
    sget-object v3, Lzk;->a:Lzj;

    .line 74
    .line 75
    invoke-virtual {v3, v2}, Lzj;->d(Lzk;)Z

    .line 76
    .line 77
    .line 78
    move-result v4

    .line 79
    const-class v5, Landroidx/camera/camera2/compat/quirk/AeFpsRangeLegacyQuirk;

    .line 80
    .line 81
    invoke-virtual {v0, v5, v4}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 82
    .line 83
    .line 84
    move-result v4

    .line 85
    if-eqz v4, :cond_3

    .line 86
    .line 87
    new-instance v4, Landroidx/camera/camera2/compat/quirk/AeFpsRangeLegacyQuirk;

    .line 88
    .line 89
    invoke-direct {v4, v2}, Landroidx/camera/camera2/compat/quirk/AeFpsRangeLegacyQuirk;-><init>(Lzk;)V

    .line 90
    .line 91
    .line 92
    invoke-interface {v1, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 93
    .line 94
    .line 95
    :cond_3
    const-string v4, "Samsung"

    .line 96
    .line 97
    invoke-static {v4}, Lkz;->T(Ljava/lang/String;)Z

    .line 98
    .line 99
    .line 100
    move-result v5

    .line 101
    const-string v6, "LENS_FACING"

    .line 102
    .line 103
    const/4 v7, 0x1

    .line 104
    const/4 v8, 0x0

    .line 105
    if-eqz v5, :cond_4

    .line 106
    .line 107
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 108
    .line 109
    const/16 v9, 0x21

    .line 110
    .line 111
    if-ge v5, v9, :cond_4

    .line 112
    .line 113
    sget-object v5, Landroid/hardware/camera2/CameraCharacteristics;->LENS_FACING:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 114
    .line 115
    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 116
    .line 117
    .line 118
    invoke-interface {v2, v5}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v5

    .line 122
    check-cast v5, Ljava/lang/Integer;

    .line 123
    .line 124
    if-eqz v5, :cond_4

    .line 125
    .line 126
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 127
    .line 128
    .line 129
    move-result v5

    .line 130
    if-nez v5, :cond_4

    .line 131
    .line 132
    move v5, v7

    .line 133
    goto :goto_1

    .line 134
    :cond_4
    move v5, v8

    .line 135
    :goto_1
    const-class v9, Landroidx/camera/camera2/compat/quirk/AfRegionFlipHorizontallyQuirk;

    .line 136
    .line 137
    invoke-virtual {v0, v9, v5}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 138
    .line 139
    .line 140
    move-result v5

    .line 141
    if-eqz v5, :cond_5

    .line 142
    .line 143
    new-instance v5, Landroidx/camera/camera2/compat/quirk/AfRegionFlipHorizontallyQuirk;

    .line 144
    .line 145
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 146
    .line 147
    .line 148
    invoke-interface {v1, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 149
    .line 150
    .line 151
    :cond_5
    invoke-virtual {v3, v2}, Lzj;->d(Lzk;)Z

    .line 152
    .line 153
    .line 154
    const-class v5, Landroidx/camera/camera2/compat/quirk/AspectRatioLegacyApi21Quirk;

    .line 155
    .line 156
    invoke-virtual {v0, v5, v8}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 157
    .line 158
    .line 159
    move-result v5

    .line 160
    if-eqz v5, :cond_6

    .line 161
    .line 162
    new-instance v5, Landroidx/camera/camera2/compat/quirk/AspectRatioLegacyApi21Quirk;

    .line 163
    .line 164
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 165
    .line 166
    .line 167
    invoke-interface {v1, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 168
    .line 169
    .line 170
    :cond_6
    invoke-virtual {v3, v2}, Lzj;->d(Lzk;)Z

    .line 171
    .line 172
    .line 173
    move-result v5

    .line 174
    const-class v9, Landroidx/camera/camera2/compat/quirk/CamcorderProfileResolutionQuirk;

    .line 175
    .line 176
    invoke-virtual {v0, v9, v5}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 177
    .line 178
    .line 179
    move-result v5

    .line 180
    if-eqz v5, :cond_7

    .line 181
    .line 182
    iget-object p0, p0, Laxn;->b:Ljava/lang/Object;

    .line 183
    .line 184
    new-instance v5, Landroidx/camera/camera2/compat/quirk/CamcorderProfileResolutionQuirk;

    .line 185
    .line 186
    check-cast p0, Lagb;

    .line 187
    .line 188
    invoke-direct {v5, p0}, Landroidx/camera/camera2/compat/quirk/CamcorderProfileResolutionQuirk;-><init>(Lagb;)V

    .line 189
    .line 190
    .line 191
    invoke-interface {v1, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 192
    .line 193
    .line 194
    :cond_7
    sget-object p0, Landroidx/camera/camera2/compat/quirk/CameraNoResponseWhenEnablingFlashQuirk;->a:Ljava/util/List;

    .line 195
    .line 196
    sget-object v5, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 197
    .line 198
    const-string v9, "MODEL"

    .line 199
    .line 200
    invoke-static {v5, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 201
    .line 202
    .line 203
    sget-object v10, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 204
    .line 205
    invoke-virtual {v5, v10}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 206
    .line 207
    .line 208
    move-result-object v5

    .line 209
    const-string v10, "toUpperCase(...)"

    .line 210
    .line 211
    invoke-static {v5, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 212
    .line 213
    .line 214
    invoke-interface {p0, v5}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 215
    .line 216
    .line 217
    move-result p0

    .line 218
    if-eqz p0, :cond_8

    .line 219
    .line 220
    sget-object p0, Landroid/hardware/camera2/CameraCharacteristics;->LENS_FACING:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 221
    .line 222
    invoke-static {p0, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 223
    .line 224
    .line 225
    invoke-interface {v2, p0}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 226
    .line 227
    .line 228
    move-result-object p0

    .line 229
    check-cast p0, Ljava/lang/Integer;

    .line 230
    .line 231
    if-eqz p0, :cond_8

    .line 232
    .line 233
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 234
    .line 235
    .line 236
    move-result p0

    .line 237
    if-ne p0, v7, :cond_8

    .line 238
    .line 239
    move p0, v7

    .line 240
    goto :goto_2

    .line 241
    :cond_8
    move p0, v8

    .line 242
    :goto_2
    const-class v5, Landroidx/camera/camera2/compat/quirk/CameraNoResponseWhenEnablingFlashQuirk;

    .line 243
    .line 244
    invoke-virtual {v0, v5, p0}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 245
    .line 246
    .line 247
    move-result p0

    .line 248
    if-eqz p0, :cond_9

    .line 249
    .line 250
    new-instance p0, Landroidx/camera/camera2/compat/quirk/CameraNoResponseWhenEnablingFlashQuirk;

    .line 251
    .line 252
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 253
    .line 254
    .line 255
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 256
    .line 257
    .line 258
    :cond_9
    const-class p0, Landroidx/camera/camera2/compat/quirk/CaptureSessionStuckQuirk;

    .line 259
    .line 260
    invoke-virtual {v0, p0, v8}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 261
    .line 262
    .line 263
    move-result p0

    .line 264
    if-eqz p0, :cond_a

    .line 265
    .line 266
    new-instance p0, Landroidx/camera/camera2/compat/quirk/CaptureSessionStuckQuirk;

    .line 267
    .line 268
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 269
    .line 270
    .line 271
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 272
    .line 273
    .line 274
    :cond_a
    const-class p0, Landroidx/camera/camera2/compat/quirk/CloseCaptureSessionOnVideoQuirk;

    .line 275
    .line 276
    invoke-virtual {v0, p0, v7}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 277
    .line 278
    .line 279
    move-result p0

    .line 280
    if-eqz p0, :cond_b

    .line 281
    .line 282
    new-instance p0, Landroidx/camera/camera2/compat/quirk/CloseCaptureSessionOnVideoQuirk;

    .line 283
    .line 284
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 285
    .line 286
    .line 287
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 288
    .line 289
    .line 290
    :cond_b
    invoke-virtual {v3, v2}, Lzj;->d(Lzk;)Z

    .line 291
    .line 292
    .line 293
    move-result p0

    .line 294
    const-class v5, Landroidx/camera/camera2/compat/quirk/ConfigureSurfaceToSecondarySessionFailQuirk;

    .line 295
    .line 296
    invoke-virtual {v0, v5, p0}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 297
    .line 298
    .line 299
    move-result p0

    .line 300
    if-eqz p0, :cond_c

    .line 301
    .line 302
    new-instance p0, Landroidx/camera/camera2/compat/quirk/ConfigureSurfaceToSecondarySessionFailQuirk;

    .line 303
    .line 304
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 305
    .line 306
    .line 307
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 308
    .line 309
    .line 310
    :cond_c
    const-class p0, Landroidx/camera/camera2/compat/quirk/FinalizeSessionOnCloseQuirk;

    .line 311
    .line 312
    invoke-virtual {v0, p0, v7}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 313
    .line 314
    .line 315
    move-result p0

    .line 316
    if-eqz p0, :cond_d

    .line 317
    .line 318
    new-instance p0, Landroidx/camera/camera2/compat/quirk/FinalizeSessionOnCloseQuirk;

    .line 319
    .line 320
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 321
    .line 322
    .line 323
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 324
    .line 325
    .line 326
    :cond_d
    sget-object p0, Landroidx/camera/camera2/compat/quirk/FlashTooSlowQuirk;->a:Ljava/util/List;

    .line 327
    .line 328
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 329
    .line 330
    .line 331
    move-result-object p0

    .line 332
    :goto_3
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 333
    .line 334
    .line 335
    move-result v5

    .line 336
    if-eqz v5, :cond_f

    .line 337
    .line 338
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 339
    .line 340
    .line 341
    move-result-object v5

    .line 342
    check-cast v5, Ljava/lang/String;

    .line 343
    .line 344
    sget-object v11, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 345
    .line 346
    invoke-static {v11, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 347
    .line 348
    .line 349
    sget-object v12, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 350
    .line 351
    invoke-virtual {v11, v12}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 352
    .line 353
    .line 354
    move-result-object v11

    .line 355
    invoke-static {v11, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 356
    .line 357
    .line 358
    invoke-static {v11, v5, v8}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 359
    .line 360
    .line 361
    move-result v5

    .line 362
    if-eqz v5, :cond_e

    .line 363
    .line 364
    sget-object p0, Landroid/hardware/camera2/CameraCharacteristics;->LENS_FACING:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 365
    .line 366
    invoke-static {p0, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 367
    .line 368
    .line 369
    invoke-interface {v2, p0}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 370
    .line 371
    .line 372
    move-result-object p0

    .line 373
    check-cast p0, Ljava/lang/Integer;

    .line 374
    .line 375
    if-eqz p0, :cond_f

    .line 376
    .line 377
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 378
    .line 379
    .line 380
    move-result p0

    .line 381
    if-ne p0, v7, :cond_f

    .line 382
    .line 383
    move p0, v7

    .line 384
    goto :goto_4

    .line 385
    :cond_e
    goto :goto_3

    .line 386
    :cond_f
    move p0, v8

    .line 387
    :goto_4
    const-class v5, Landroidx/camera/camera2/compat/quirk/FlashTooSlowQuirk;

    .line 388
    .line 389
    invoke-virtual {v0, v5, p0}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 390
    .line 391
    .line 392
    move-result p0

    .line 393
    if-eqz p0, :cond_10

    .line 394
    .line 395
    new-instance p0, Landroidx/camera/camera2/compat/quirk/FlashTooSlowQuirk;

    .line 396
    .line 397
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 398
    .line 399
    .line 400
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 401
    .line 402
    .line 403
    :cond_10
    sget-object p0, Landroidx/camera/camera2/compat/quirk/ImageCaptureFailWithAutoFlashQuirk;->a:Ljava/util/List;

    .line 404
    .line 405
    sget-object v5, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 406
    .line 407
    invoke-static {v5, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 408
    .line 409
    .line 410
    sget-object v11, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 411
    .line 412
    invoke-virtual {v5, v11}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 413
    .line 414
    .line 415
    move-result-object v5

    .line 416
    const-string v11, "toLowerCase(...)"

    .line 417
    .line 418
    invoke-static {v5, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 419
    .line 420
    .line 421
    invoke-interface {p0, v5}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 422
    .line 423
    .line 424
    move-result p0

    .line 425
    if-eqz p0, :cond_11

    .line 426
    .line 427
    sget-object p0, Landroid/hardware/camera2/CameraCharacteristics;->LENS_FACING:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 428
    .line 429
    invoke-static {p0, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 430
    .line 431
    .line 432
    invoke-interface {v2, p0}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 433
    .line 434
    .line 435
    move-result-object p0

    .line 436
    check-cast p0, Ljava/lang/Integer;

    .line 437
    .line 438
    if-eqz p0, :cond_11

    .line 439
    .line 440
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 441
    .line 442
    .line 443
    move-result p0

    .line 444
    if-nez p0, :cond_11

    .line 445
    .line 446
    move p0, v7

    .line 447
    goto :goto_5

    .line 448
    :cond_11
    move p0, v8

    .line 449
    :goto_5
    const-class v5, Landroidx/camera/camera2/compat/quirk/ImageCaptureFailWithAutoFlashQuirk;

    .line 450
    .line 451
    invoke-virtual {v0, v5, p0}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 452
    .line 453
    .line 454
    move-result p0

    .line 455
    if-eqz p0, :cond_12

    .line 456
    .line 457
    new-instance p0, Landroidx/camera/camera2/compat/quirk/ImageCaptureFailWithAutoFlashQuirk;

    .line 458
    .line 459
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 460
    .line 461
    .line 462
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 463
    .line 464
    .line 465
    :cond_12
    sget-object p0, Landroidx/camera/camera2/compat/quirk/ImageCaptureFlashNotFireQuirk;->b:Ljava/util/List;

    .line 466
    .line 467
    sget-object v5, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 468
    .line 469
    invoke-static {v5, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 470
    .line 471
    .line 472
    sget-object v12, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 473
    .line 474
    invoke-virtual {v5, v12}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 475
    .line 476
    .line 477
    move-result-object v5

    .line 478
    invoke-static {v5, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 479
    .line 480
    .line 481
    invoke-interface {p0, v5}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 482
    .line 483
    .line 484
    move-result p0

    .line 485
    if-eqz p0, :cond_13

    .line 486
    .line 487
    sget-object p0, Landroid/hardware/camera2/CameraCharacteristics;->LENS_FACING:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 488
    .line 489
    invoke-static {p0, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 490
    .line 491
    .line 492
    invoke-interface {v2, p0}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 493
    .line 494
    .line 495
    move-result-object p0

    .line 496
    check-cast p0, Ljava/lang/Integer;

    .line 497
    .line 498
    if-eqz p0, :cond_13

    .line 499
    .line 500
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 501
    .line 502
    .line 503
    move-result p0

    .line 504
    if-nez p0, :cond_13

    .line 505
    .line 506
    move p0, v7

    .line 507
    goto :goto_6

    .line 508
    :cond_13
    move p0, v8

    .line 509
    :goto_6
    sget-object v5, Landroidx/camera/camera2/compat/quirk/ImageCaptureFlashNotFireQuirk;->a:Ljava/util/List;

    .line 510
    .line 511
    sget-object v12, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 512
    .line 513
    invoke-static {v12, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 514
    .line 515
    .line 516
    sget-object v13, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 517
    .line 518
    invoke-virtual {v12, v13}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 519
    .line 520
    .line 521
    move-result-object v12

    .line 522
    invoke-static {v12, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 523
    .line 524
    .line 525
    invoke-interface {v5, v12}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 526
    .line 527
    .line 528
    move-result v5

    .line 529
    if-nez p0, :cond_14

    .line 530
    .line 531
    if-nez v5, :cond_14

    .line 532
    .line 533
    move p0, v8

    .line 534
    goto :goto_7

    .line 535
    :cond_14
    move p0, v7

    .line 536
    :goto_7
    const-class v5, Landroidx/camera/camera2/compat/quirk/ImageCaptureFlashNotFireQuirk;

    .line 537
    .line 538
    invoke-virtual {v0, v5, p0}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 539
    .line 540
    .line 541
    move-result p0

    .line 542
    if-eqz p0, :cond_15

    .line 543
    .line 544
    new-instance p0, Landroidx/camera/camera2/compat/quirk/ImageCaptureFlashNotFireQuirk;

    .line 545
    .line 546
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 547
    .line 548
    .line 549
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 550
    .line 551
    .line 552
    :cond_15
    sget-object p0, Landroidx/camera/camera2/compat/quirk/ImageCaptureWashedOutImageQuirk;->a:Ljava/util/List;

    .line 553
    .line 554
    sget-object v5, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 555
    .line 556
    invoke-static {v5, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 557
    .line 558
    .line 559
    sget-object v12, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 560
    .line 561
    invoke-virtual {v5, v12}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 562
    .line 563
    .line 564
    move-result-object v5

    .line 565
    invoke-static {v5, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 566
    .line 567
    .line 568
    invoke-interface {p0, v5}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 569
    .line 570
    .line 571
    move-result p0

    .line 572
    if-eqz p0, :cond_16

    .line 573
    .line 574
    sget-object p0, Landroid/hardware/camera2/CameraCharacteristics;->LENS_FACING:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 575
    .line 576
    invoke-static {p0, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 577
    .line 578
    .line 579
    invoke-interface {v2, p0}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 580
    .line 581
    .line 582
    move-result-object p0

    .line 583
    check-cast p0, Ljava/lang/Integer;

    .line 584
    .line 585
    if-eqz p0, :cond_16

    .line 586
    .line 587
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 588
    .line 589
    .line 590
    move-result p0

    .line 591
    if-ne p0, v7, :cond_16

    .line 592
    .line 593
    move p0, v7

    .line 594
    goto :goto_8

    .line 595
    :cond_16
    move p0, v8

    .line 596
    :goto_8
    const-class v5, Landroidx/camera/camera2/compat/quirk/ImageCaptureWashedOutImageQuirk;

    .line 597
    .line 598
    invoke-virtual {v0, v5, p0}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 599
    .line 600
    .line 601
    move-result p0

    .line 602
    if-eqz p0, :cond_17

    .line 603
    .line 604
    new-instance p0, Landroidx/camera/camera2/compat/quirk/ImageCaptureWashedOutImageQuirk;

    .line 605
    .line 606
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 607
    .line 608
    .line 609
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 610
    .line 611
    .line 612
    :cond_17
    sget-object p0, Landroidx/camera/camera2/compat/quirk/ImageCaptureWithFlashUnderexposureQuirk;->a:Ljava/util/List;

    .line 613
    .line 614
    sget-object v5, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 615
    .line 616
    invoke-static {v5, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 617
    .line 618
    .line 619
    sget-object v12, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 620
    .line 621
    invoke-virtual {v5, v12}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 622
    .line 623
    .line 624
    move-result-object v5

    .line 625
    invoke-static {v5, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 626
    .line 627
    .line 628
    invoke-interface {p0, v5}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 629
    .line 630
    .line 631
    move-result p0

    .line 632
    if-eqz p0, :cond_18

    .line 633
    .line 634
    sget-object p0, Landroid/hardware/camera2/CameraCharacteristics;->LENS_FACING:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 635
    .line 636
    invoke-static {p0, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 637
    .line 638
    .line 639
    invoke-interface {v2, p0}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 640
    .line 641
    .line 642
    move-result-object p0

    .line 643
    check-cast p0, Ljava/lang/Integer;

    .line 644
    .line 645
    if-eqz p0, :cond_18

    .line 646
    .line 647
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 648
    .line 649
    .line 650
    move-result p0

    .line 651
    if-ne p0, v7, :cond_18

    .line 652
    .line 653
    move p0, v7

    .line 654
    goto :goto_9

    .line 655
    :cond_18
    move p0, v8

    .line 656
    :goto_9
    const-class v5, Landroidx/camera/camera2/compat/quirk/ImageCaptureWithFlashUnderexposureQuirk;

    .line 657
    .line 658
    invoke-virtual {v0, v5, p0}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 659
    .line 660
    .line 661
    move-result p0

    .line 662
    if-eqz p0, :cond_19

    .line 663
    .line 664
    new-instance p0, Landroidx/camera/camera2/compat/quirk/ImageCaptureWithFlashUnderexposureQuirk;

    .line 665
    .line 666
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 667
    .line 668
    .line 669
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 670
    .line 671
    .line 672
    :cond_19
    sget-object p0, Landroidx/camera/camera2/compat/quirk/JpegHalCorruptImageQuirk;->a:Ljava/util/List;

    .line 673
    .line 674
    sget-object v5, Landroid/os/Build;->DEVICE:Ljava/lang/String;

    .line 675
    .line 676
    const-string v12, "DEVICE"

    .line 677
    .line 678
    invoke-static {v5, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 679
    .line 680
    .line 681
    sget-object v13, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 682
    .line 683
    invoke-virtual {v5, v13}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 684
    .line 685
    .line 686
    move-result-object v5

    .line 687
    invoke-static {v5, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 688
    .line 689
    .line 690
    invoke-interface {p0, v5}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 691
    .line 692
    .line 693
    move-result p0

    .line 694
    const-class v5, Landroidx/camera/camera2/compat/quirk/JpegHalCorruptImageQuirk;

    .line 695
    .line 696
    invoke-virtual {v0, v5, p0}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 697
    .line 698
    .line 699
    move-result p0

    .line 700
    if-eqz p0, :cond_1a

    .line 701
    .line 702
    new-instance p0, Landroidx/camera/camera2/compat/quirk/JpegHalCorruptImageQuirk;

    .line 703
    .line 704
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 705
    .line 706
    .line 707
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 708
    .line 709
    .line 710
    :cond_1a
    sget-object p0, Landroidx/camera/camera2/compat/quirk/JpegCaptureDownsizingQuirk;->a:Landroidx/camera/camera2/compat/quirk/JpegCaptureDownsizingQuirk;

    .line 711
    .line 712
    sget-object p0, Landroidx/camera/camera2/compat/quirk/JpegCaptureDownsizingQuirk;->b:Ljava/util/Set;

    .line 713
    .line 714
    sget-object v5, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 715
    .line 716
    invoke-static {v5, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 717
    .line 718
    .line 719
    sget-object v13, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 720
    .line 721
    invoke-virtual {v5, v13}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 722
    .line 723
    .line 724
    move-result-object v5

    .line 725
    invoke-static {v5, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 726
    .line 727
    .line 728
    invoke-interface {p0, v5}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 729
    .line 730
    .line 731
    move-result p0

    .line 732
    if-eqz p0, :cond_1b

    .line 733
    .line 734
    sget-object p0, Landroid/hardware/camera2/CameraCharacteristics;->LENS_FACING:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 735
    .line 736
    invoke-static {p0, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 737
    .line 738
    .line 739
    invoke-interface {v2, p0}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 740
    .line 741
    .line 742
    move-result-object p0

    .line 743
    check-cast p0, Ljava/lang/Integer;

    .line 744
    .line 745
    if-eqz p0, :cond_1b

    .line 746
    .line 747
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 748
    .line 749
    .line 750
    move-result p0

    .line 751
    if-nez p0, :cond_1b

    .line 752
    .line 753
    move p0, v7

    .line 754
    goto :goto_a

    .line 755
    :cond_1b
    move p0, v8

    .line 756
    :goto_a
    const-class v5, Landroidx/camera/camera2/compat/quirk/JpegCaptureDownsizingQuirk;

    .line 757
    .line 758
    invoke-virtual {v0, v5, p0}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 759
    .line 760
    .line 761
    move-result p0

    .line 762
    if-eqz p0, :cond_1c

    .line 763
    .line 764
    sget-object p0, Landroidx/camera/camera2/compat/quirk/JpegCaptureDownsizingQuirk;->a:Landroidx/camera/camera2/compat/quirk/JpegCaptureDownsizingQuirk;

    .line 765
    .line 766
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 767
    .line 768
    .line 769
    :cond_1c
    invoke-static {v4}, Lkz;->T(Ljava/lang/String;)Z

    .line 770
    .line 771
    .line 772
    move-result p0

    .line 773
    if-eqz p0, :cond_1d

    .line 774
    .line 775
    invoke-virtual {v3, v2}, Lzj;->b(Lzk;)Z

    .line 776
    .line 777
    .line 778
    move-result p0

    .line 779
    if-eqz p0, :cond_1d

    .line 780
    .line 781
    move p0, v7

    .line 782
    goto :goto_b

    .line 783
    :cond_1d
    move p0, v8

    .line 784
    :goto_b
    const-class v5, Landroidx/camera/camera2/compat/quirk/LowLightBoostStreamUseCaseQuirk;

    .line 785
    .line 786
    invoke-virtual {v0, v5, p0}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 787
    .line 788
    .line 789
    move-result p0

    .line 790
    if-eqz p0, :cond_1e

    .line 791
    .line 792
    new-instance p0, Landroidx/camera/camera2/compat/quirk/LowLightBoostStreamUseCaseQuirk;

    .line 793
    .line 794
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 795
    .line 796
    .line 797
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 798
    .line 799
    .line 800
    :cond_1e
    invoke-virtual {v3, v2}, Lzj;->d(Lzk;)Z

    .line 801
    .line 802
    .line 803
    move-result p0

    .line 804
    const-class v5, Landroidx/camera/camera2/compat/quirk/PreviewOrientationIncorrectQuirk;

    .line 805
    .line 806
    invoke-virtual {v0, v5, p0}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 807
    .line 808
    .line 809
    move-result p0

    .line 810
    if-eqz p0, :cond_1f

    .line 811
    .line 812
    new-instance p0, Landroidx/camera/camera2/compat/quirk/PreviewOrientationIncorrectQuirk;

    .line 813
    .line 814
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 815
    .line 816
    .line 817
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 818
    .line 819
    .line 820
    :cond_1f
    const-class p0, Landroidx/camera/camera2/compat/quirk/TextureViewIsClosedQuirk;

    .line 821
    .line 822
    invoke-virtual {v0, p0, v8}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 823
    .line 824
    .line 825
    move-result p0

    .line 826
    if-eqz p0, :cond_20

    .line 827
    .line 828
    new-instance p0, Landroidx/camera/camera2/compat/quirk/TextureViewIsClosedQuirk;

    .line 829
    .line 830
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 831
    .line 832
    .line 833
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 834
    .line 835
    .line 836
    :cond_20
    sget-object p0, Landroidx/camera/camera2/compat/quirk/TorchFlashRequiredFor3aUpdateQuirk;->a:Ljava/util/List;

    .line 837
    .line 838
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 839
    .line 840
    .line 841
    move-result-object p0

    .line 842
    :goto_c
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 843
    .line 844
    .line 845
    move-result v5

    .line 846
    if-eqz v5, :cond_22

    .line 847
    .line 848
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 849
    .line 850
    .line 851
    move-result-object v5

    .line 852
    check-cast v5, Ljava/lang/String;

    .line 853
    .line 854
    sget-object v13, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 855
    .line 856
    invoke-static {v13, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 857
    .line 858
    .line 859
    sget-object v14, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 860
    .line 861
    invoke-virtual {v13, v14}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 862
    .line 863
    .line 864
    move-result-object v13

    .line 865
    invoke-static {v13, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 866
    .line 867
    .line 868
    invoke-static {v13, v5}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 869
    .line 870
    .line 871
    move-result v5

    .line 872
    if-eqz v5, :cond_21

    .line 873
    .line 874
    sget-object p0, Landroid/hardware/camera2/CameraCharacteristics;->LENS_FACING:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 875
    .line 876
    invoke-static {p0, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 877
    .line 878
    .line 879
    invoke-interface {v2, p0}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 880
    .line 881
    .line 882
    move-result-object p0

    .line 883
    check-cast p0, Ljava/lang/Integer;

    .line 884
    .line 885
    if-eqz p0, :cond_22

    .line 886
    .line 887
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 888
    .line 889
    .line 890
    move-result p0

    .line 891
    if-nez p0, :cond_22

    .line 892
    .line 893
    move p0, v7

    .line 894
    goto :goto_d

    .line 895
    :cond_21
    goto :goto_c

    .line 896
    :cond_22
    move p0, v8

    .line 897
    :goto_d
    const-class v5, Landroidx/camera/camera2/compat/quirk/TorchFlashRequiredFor3aUpdateQuirk;

    .line 898
    .line 899
    invoke-virtual {v0, v5, p0}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 900
    .line 901
    .line 902
    move-result p0

    .line 903
    if-eqz p0, :cond_23

    .line 904
    .line 905
    new-instance p0, Landroidx/camera/camera2/compat/quirk/TorchFlashRequiredFor3aUpdateQuirk;

    .line 906
    .line 907
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 908
    .line 909
    .line 910
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 911
    .line 912
    .line 913
    :cond_23
    const-string p0, "Motorola"

    .line 914
    .line 915
    invoke-static {p0}, Lkz;->T(Ljava/lang/String;)Z

    .line 916
    .line 917
    .line 918
    move-result v5

    .line 919
    if-eqz v5, :cond_24

    .line 920
    .line 921
    const-string v5, "MotoG3"

    .line 922
    .line 923
    sget-object v10, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 924
    .line 925
    invoke-static {v5, v10}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 926
    .line 927
    .line 928
    move-result v5

    .line 929
    if-nez v5, :cond_29

    .line 930
    .line 931
    :cond_24
    invoke-static {v4}, Lkz;->T(Ljava/lang/String;)Z

    .line 932
    .line 933
    .line 934
    move-result v5

    .line 935
    if-eqz v5, :cond_25

    .line 936
    .line 937
    const-string v5, "SM-G532F"

    .line 938
    .line 939
    sget-object v10, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 940
    .line 941
    invoke-static {v5, v10}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 942
    .line 943
    .line 944
    move-result v5

    .line 945
    if-nez v5, :cond_29

    .line 946
    .line 947
    :cond_25
    invoke-static {v4}, Lkz;->T(Ljava/lang/String;)Z

    .line 948
    .line 949
    .line 950
    move-result v5

    .line 951
    if-eqz v5, :cond_26

    .line 952
    .line 953
    const-string v5, "SM-J700F"

    .line 954
    .line 955
    sget-object v10, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 956
    .line 957
    invoke-static {v5, v10}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 958
    .line 959
    .line 960
    move-result v5

    .line 961
    if-nez v5, :cond_29

    .line 962
    .line 963
    :cond_26
    invoke-static {v4}, Lkz;->T(Ljava/lang/String;)Z

    .line 964
    .line 965
    .line 966
    move-result v5

    .line 967
    if-eqz v5, :cond_27

    .line 968
    .line 969
    const-string v5, "SM-A920F"

    .line 970
    .line 971
    sget-object v10, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 972
    .line 973
    invoke-static {v5, v10}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 974
    .line 975
    .line 976
    move-result v5

    .line 977
    if-nez v5, :cond_29

    .line 978
    .line 979
    :cond_27
    invoke-static {v4}, Lkz;->T(Ljava/lang/String;)Z

    .line 980
    .line 981
    .line 982
    move-result v5

    .line 983
    if-eqz v5, :cond_28

    .line 984
    .line 985
    const-string v5, "SM-J415F"

    .line 986
    .line 987
    sget-object v10, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 988
    .line 989
    invoke-static {v5, v10}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 990
    .line 991
    .line 992
    move-result v5

    .line 993
    if-nez v5, :cond_29

    .line 994
    .line 995
    :cond_28
    const-string v5, "Xiaomi"

    .line 996
    .line 997
    invoke-static {v5}, Lkz;->T(Ljava/lang/String;)Z

    .line 998
    .line 999
    .line 1000
    move-result v5

    .line 1001
    if-eqz v5, :cond_2a

    .line 1002
    .line 1003
    const-string v5, "Mi A1"

    .line 1004
    .line 1005
    sget-object v10, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 1006
    .line 1007
    invoke-static {v5, v10}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 1008
    .line 1009
    .line 1010
    move-result v5

    .line 1011
    if-eqz v5, :cond_2a

    .line 1012
    .line 1013
    :cond_29
    move v5, v7

    .line 1014
    goto :goto_e

    .line 1015
    :cond_2a
    move v5, v8

    .line 1016
    :goto_e
    const-class v10, Landroidx/camera/camera2/compat/quirk/YuvImageOnePixelShiftQuirk;

    .line 1017
    .line 1018
    invoke-virtual {v0, v10, v5}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 1019
    .line 1020
    .line 1021
    move-result v5

    .line 1022
    if-eqz v5, :cond_2b

    .line 1023
    .line 1024
    new-instance v5, Landroidx/camera/camera2/compat/quirk/YuvImageOnePixelShiftQuirk;

    .line 1025
    .line 1026
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 1027
    .line 1028
    .line 1029
    invoke-interface {v1, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1030
    .line 1031
    .line 1032
    :cond_2b
    const-string v5, "Huawei"

    .line 1033
    .line 1034
    invoke-static {v5}, Lkz;->T(Ljava/lang/String;)Z

    .line 1035
    .line 1036
    .line 1037
    move-result v10

    .line 1038
    if-eqz v10, :cond_2c

    .line 1039
    .line 1040
    const-string v10, "HUAWEI ALE-L04"

    .line 1041
    .line 1042
    sget-object v13, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 1043
    .line 1044
    invoke-static {v10, v13}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 1045
    .line 1046
    .line 1047
    move-result v10

    .line 1048
    if-nez v10, :cond_31

    .line 1049
    .line 1050
    :cond_2c
    invoke-static {v4}, Lkz;->T(Ljava/lang/String;)Z

    .line 1051
    .line 1052
    .line 1053
    move-result v10

    .line 1054
    if-eqz v10, :cond_2d

    .line 1055
    .line 1056
    const-string v10, "sm-j320f"

    .line 1057
    .line 1058
    sget-object v13, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 1059
    .line 1060
    invoke-static {v10, v13}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 1061
    .line 1062
    .line 1063
    move-result v10

    .line 1064
    if-nez v10, :cond_31

    .line 1065
    .line 1066
    :cond_2d
    invoke-static {v4}, Lkz;->T(Ljava/lang/String;)Z

    .line 1067
    .line 1068
    .line 1069
    move-result v10

    .line 1070
    if-eqz v10, :cond_2e

    .line 1071
    .line 1072
    const-string v10, "sm-j700f"

    .line 1073
    .line 1074
    sget-object v13, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 1075
    .line 1076
    invoke-static {v10, v13}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 1077
    .line 1078
    .line 1079
    move-result v10

    .line 1080
    if-nez v10, :cond_31

    .line 1081
    .line 1082
    :cond_2e
    invoke-static {v4}, Lkz;->T(Ljava/lang/String;)Z

    .line 1083
    .line 1084
    .line 1085
    move-result v10

    .line 1086
    if-eqz v10, :cond_2f

    .line 1087
    .line 1088
    const-string v10, "sm-j111f"

    .line 1089
    .line 1090
    sget-object v13, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 1091
    .line 1092
    invoke-static {v10, v13}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 1093
    .line 1094
    .line 1095
    move-result v10

    .line 1096
    if-nez v10, :cond_31

    .line 1097
    .line 1098
    :cond_2f
    const-string v10, "Oppo"

    .line 1099
    .line 1100
    invoke-static {v10}, Lkz;->T(Ljava/lang/String;)Z

    .line 1101
    .line 1102
    .line 1103
    move-result v10

    .line 1104
    if-eqz v10, :cond_30

    .line 1105
    .line 1106
    const-string v10, "A37F"

    .line 1107
    .line 1108
    sget-object v13, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 1109
    .line 1110
    invoke-static {v10, v13}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 1111
    .line 1112
    .line 1113
    move-result v10

    .line 1114
    if-nez v10, :cond_31

    .line 1115
    .line 1116
    :cond_30
    invoke-static {v4}, Lkz;->T(Ljava/lang/String;)Z

    .line 1117
    .line 1118
    .line 1119
    move-result v10

    .line 1120
    if-eqz v10, :cond_32

    .line 1121
    .line 1122
    const-string v10, "sm-j510fn"

    .line 1123
    .line 1124
    sget-object v13, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 1125
    .line 1126
    invoke-static {v10, v13}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 1127
    .line 1128
    .line 1129
    move-result v10

    .line 1130
    if-eqz v10, :cond_32

    .line 1131
    .line 1132
    :cond_31
    move v10, v7

    .line 1133
    goto :goto_f

    .line 1134
    :cond_32
    move v10, v8

    .line 1135
    :goto_f
    const-class v13, Landroidx/camera/camera2/compat/quirk/PreviewStretchWhenVideoCaptureIsBoundQuirk;

    .line 1136
    .line 1137
    invoke-virtual {v0, v13, v10}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 1138
    .line 1139
    .line 1140
    move-result v10

    .line 1141
    if-eqz v10, :cond_33

    .line 1142
    .line 1143
    new-instance v10, Landroidx/camera/camera2/compat/quirk/PreviewStretchWhenVideoCaptureIsBoundQuirk;

    .line 1144
    .line 1145
    invoke-direct {v10}, Ljava/lang/Object;-><init>()V

    .line 1146
    .line 1147
    .line 1148
    invoke-interface {v1, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1149
    .line 1150
    .line 1151
    :cond_33
    const-class v10, Landroidx/camera/camera2/compat/quirk/PreviewDelayWhenVideoCaptureIsBoundQuirk;

    .line 1152
    .line 1153
    invoke-static {v5}, Lkz;->T(Ljava/lang/String;)Z

    .line 1154
    .line 1155
    .line 1156
    move-result v13

    .line 1157
    invoke-virtual {v0, v10, v13}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 1158
    .line 1159
    .line 1160
    move-result v10

    .line 1161
    if-eqz v10, :cond_34

    .line 1162
    .line 1163
    new-instance v10, Landroidx/camera/camera2/compat/quirk/PreviewDelayWhenVideoCaptureIsBoundQuirk;

    .line 1164
    .line 1165
    invoke-direct {v10}, Ljava/lang/Object;-><init>()V

    .line 1166
    .line 1167
    .line 1168
    invoke-interface {v1, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1169
    .line 1170
    .line 1171
    :cond_34
    invoke-static {v4}, Lkz;->T(Ljava/lang/String;)Z

    .line 1172
    .line 1173
    .line 1174
    move-result v10

    .line 1175
    if-eqz v10, :cond_35

    .line 1176
    .line 1177
    invoke-virtual {v3, v2}, Lzj;->d(Lzk;)Z

    .line 1178
    .line 1179
    .line 1180
    move-result v3

    .line 1181
    if-eqz v3, :cond_35

    .line 1182
    .line 1183
    move v3, v7

    .line 1184
    goto :goto_10

    .line 1185
    :cond_35
    move v3, v8

    .line 1186
    :goto_10
    const-class v10, Landroidx/camera/camera2/compat/quirk/QuickSuccessiveImageCaptureFailsRepeatingRequestQuirk;

    .line 1187
    .line 1188
    invoke-virtual {v0, v10, v3}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 1189
    .line 1190
    .line 1191
    move-result v3

    .line 1192
    if-eqz v3, :cond_36

    .line 1193
    .line 1194
    new-instance v3, Landroidx/camera/camera2/compat/quirk/QuickSuccessiveImageCaptureFailsRepeatingRequestQuirk;

    .line 1195
    .line 1196
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 1197
    .line 1198
    .line 1199
    invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1200
    .line 1201
    .line 1202
    :cond_36
    invoke-static {}, Lkz;->y()Z

    .line 1203
    .line 1204
    .line 1205
    move-result v3

    .line 1206
    if-nez v3, :cond_3b

    .line 1207
    .line 1208
    invoke-static {}, Lkz;->z()Z

    .line 1209
    .line 1210
    .line 1211
    move-result v3

    .line 1212
    if-nez v3, :cond_3b

    .line 1213
    .line 1214
    invoke-static {}, Lkz;->C()Z

    .line 1215
    .line 1216
    .line 1217
    move-result v3

    .line 1218
    if-nez v3, :cond_3b

    .line 1219
    .line 1220
    invoke-static {}, Lkz;->A()Z

    .line 1221
    .line 1222
    .line 1223
    move-result v3

    .line 1224
    if-nez v3, :cond_3b

    .line 1225
    .line 1226
    const-string v3, "pixel 4 xl"

    .line 1227
    .line 1228
    sget-object v10, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 1229
    .line 1230
    invoke-static {v3, v10}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 1231
    .line 1232
    .line 1233
    move-result v3

    .line 1234
    if-eqz v3, :cond_37

    .line 1235
    .line 1236
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 1237
    .line 1238
    const/16 v10, 0x1d

    .line 1239
    .line 1240
    if-eq v3, v10, :cond_3b

    .line 1241
    .line 1242
    :cond_37
    invoke-static {p0}, Lkz;->T(Ljava/lang/String;)Z

    .line 1243
    .line 1244
    .line 1245
    move-result p0

    .line 1246
    if-eqz p0, :cond_38

    .line 1247
    .line 1248
    const-string p0, "moto e13"

    .line 1249
    .line 1250
    sget-object v3, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 1251
    .line 1252
    invoke-static {p0, v3}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 1253
    .line 1254
    .line 1255
    move-result p0

    .line 1256
    if-nez p0, :cond_3b

    .line 1257
    .line 1258
    :cond_38
    invoke-static {v4}, Lkz;->T(Ljava/lang/String;)Z

    .line 1259
    .line 1260
    .line 1261
    move-result p0

    .line 1262
    if-eqz p0, :cond_39

    .line 1263
    .line 1264
    const-string p0, "gta8"

    .line 1265
    .line 1266
    sget-object v3, Landroid/os/Build;->DEVICE:Ljava/lang/String;

    .line 1267
    .line 1268
    invoke-static {p0, v3}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 1269
    .line 1270
    .line 1271
    move-result p0

    .line 1272
    if-nez p0, :cond_3b

    .line 1273
    .line 1274
    const-string p0, "gta8wifi"

    .line 1275
    .line 1276
    sget-object v3, Landroid/os/Build;->DEVICE:Ljava/lang/String;

    .line 1277
    .line 1278
    invoke-static {p0, v3}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 1279
    .line 1280
    .line 1281
    move-result p0

    .line 1282
    if-nez p0, :cond_3b

    .line 1283
    .line 1284
    :cond_39
    invoke-static {v4}, Lkz;->T(Ljava/lang/String;)Z

    .line 1285
    .line 1286
    .line 1287
    move-result p0

    .line 1288
    if-eqz p0, :cond_3a

    .line 1289
    .line 1290
    sget-object p0, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 1291
    .line 1292
    invoke-static {p0, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1293
    .line 1294
    .line 1295
    const-string v3, "SM-A536"

    .line 1296
    .line 1297
    invoke-static {p0, v3, v8}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 1298
    .line 1299
    .line 1300
    move-result p0

    .line 1301
    if-nez p0, :cond_3b

    .line 1302
    .line 1303
    :cond_3a
    invoke-static {}, Lkz;->B()Z

    .line 1304
    .line 1305
    .line 1306
    move-result p0

    .line 1307
    if-nez p0, :cond_3b

    .line 1308
    .line 1309
    invoke-static {}, Lkz;->V()Z

    .line 1310
    .line 1311
    .line 1312
    move-result p0

    .line 1313
    if-nez p0, :cond_3b

    .line 1314
    .line 1315
    move p0, v8

    .line 1316
    goto :goto_11

    .line 1317
    :cond_3b
    move p0, v7

    .line 1318
    :goto_11
    const-class v3, Landroidx/camera/camera2/compat/quirk/ImageCaptureFailedWhenVideoCaptureIsBoundQuirk;

    .line 1319
    .line 1320
    invoke-virtual {v0, v3, p0}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 1321
    .line 1322
    .line 1323
    move-result p0

    .line 1324
    if-eqz p0, :cond_3c

    .line 1325
    .line 1326
    new-instance p0, Landroidx/camera/camera2/compat/quirk/ImageCaptureFailedWhenVideoCaptureIsBoundQuirk;

    .line 1327
    .line 1328
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 1329
    .line 1330
    .line 1331
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1332
    .line 1333
    .line 1334
    :cond_3c
    const-string p0, "Pixel 8"

    .line 1335
    .line 1336
    sget-object v3, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 1337
    .line 1338
    invoke-static {p0, v3}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 1339
    .line 1340
    .line 1341
    move-result p0

    .line 1342
    if-eqz p0, :cond_3d

    .line 1343
    .line 1344
    sget-object p0, Landroid/hardware/camera2/CameraCharacteristics;->LENS_FACING:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 1345
    .line 1346
    invoke-static {p0, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1347
    .line 1348
    .line 1349
    invoke-interface {v2, p0}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 1350
    .line 1351
    .line 1352
    move-result-object p0

    .line 1353
    check-cast p0, Ljava/lang/Integer;

    .line 1354
    .line 1355
    if-eqz p0, :cond_3d

    .line 1356
    .line 1357
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 1358
    .line 1359
    .line 1360
    move-result p0

    .line 1361
    if-nez p0, :cond_3d

    .line 1362
    .line 1363
    move p0, v7

    .line 1364
    goto :goto_12

    .line 1365
    :cond_3d
    move p0, v8

    .line 1366
    :goto_12
    const-class v3, Landroidx/camera/camera2/compat/quirk/TemporalNoiseQuirk;

    .line 1367
    .line 1368
    invoke-virtual {v0, v3, p0}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 1369
    .line 1370
    .line 1371
    move-result p0

    .line 1372
    if-eqz p0, :cond_3e

    .line 1373
    .line 1374
    new-instance p0, Landroidx/camera/camera2/compat/quirk/TemporalNoiseQuirk;

    .line 1375
    .line 1376
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 1377
    .line 1378
    .line 1379
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1380
    .line 1381
    .line 1382
    :cond_3e
    sget-object p0, Landroidx/camera/camera2/compat/quirk/ImageCaptureFailedForVideoSnapshotQuirk;->a:Ljava/util/Set;

    .line 1383
    .line 1384
    sget-object v3, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 1385
    .line 1386
    invoke-static {v3, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1387
    .line 1388
    .line 1389
    sget-object v10, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 1390
    .line 1391
    invoke-virtual {v3, v10}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 1392
    .line 1393
    .line 1394
    move-result-object v3

    .line 1395
    invoke-static {v3, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1396
    .line 1397
    .line 1398
    invoke-interface {p0, v3}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 1399
    .line 1400
    .line 1401
    move-result p0

    .line 1402
    if-nez p0, :cond_40

    .line 1403
    .line 1404
    invoke-static {}, Lkz;->V()Z

    .line 1405
    .line 1406
    .line 1407
    move-result p0

    .line 1408
    if-nez p0, :cond_40

    .line 1409
    .line 1410
    invoke-static {v5}, Lkz;->T(Ljava/lang/String;)Z

    .line 1411
    .line 1412
    .line 1413
    move-result p0

    .line 1414
    if-eqz p0, :cond_3f

    .line 1415
    .line 1416
    const-string p0, "FIG-LX1"

    .line 1417
    .line 1418
    sget-object v3, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 1419
    .line 1420
    invoke-static {p0, v3}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 1421
    .line 1422
    .line 1423
    move-result p0

    .line 1424
    if-nez p0, :cond_40

    .line 1425
    .line 1426
    :cond_3f
    move p0, v8

    .line 1427
    goto :goto_13

    .line 1428
    :cond_40
    move p0, v7

    .line 1429
    :goto_13
    const-class v3, Landroidx/camera/camera2/compat/quirk/ImageCaptureFailedForVideoSnapshotQuirk;

    .line 1430
    .line 1431
    invoke-virtual {v0, v3, p0}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 1432
    .line 1433
    .line 1434
    move-result p0

    .line 1435
    if-eqz p0, :cond_41

    .line 1436
    .line 1437
    new-instance p0, Landroidx/camera/camera2/compat/quirk/ImageCaptureFailedForVideoSnapshotQuirk;

    .line 1438
    .line 1439
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 1440
    .line 1441
    .line 1442
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1443
    .line 1444
    .line 1445
    :cond_41
    const-class p0, Landroidx/camera/camera2/compat/quirk/AbnormalStreamWhenImageAnalysisBindWithTemplateRecordQuirk;

    .line 1446
    .line 1447
    invoke-static {}, Ljz;->x()Z

    .line 1448
    .line 1449
    .line 1450
    move-result v3

    .line 1451
    invoke-virtual {v0, p0, v3}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 1452
    .line 1453
    .line 1454
    move-result p0

    .line 1455
    if-eqz p0, :cond_42

    .line 1456
    .line 1457
    new-instance p0, Landroidx/camera/camera2/compat/quirk/AbnormalStreamWhenImageAnalysisBindWithTemplateRecordQuirk;

    .line 1458
    .line 1459
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 1460
    .line 1461
    .line 1462
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1463
    .line 1464
    .line 1465
    :cond_42
    sget-object p0, Landroidx/camera/camera2/compat/quirk/UltraWideFlashCaptureUnderexposureQuirk;->a:Ljava/util/List;

    .line 1466
    .line 1467
    instance-of v3, p0, Ljava/util/Collection;

    .line 1468
    .line 1469
    if-eqz v3, :cond_43

    .line 1470
    .line 1471
    invoke-interface {p0}, Ljava/util/Collection;->isEmpty()Z

    .line 1472
    .line 1473
    .line 1474
    move-result v3

    .line 1475
    if-nez v3, :cond_45

    .line 1476
    .line 1477
    :cond_43
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 1478
    .line 1479
    .line 1480
    move-result-object p0

    .line 1481
    :goto_14
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 1482
    .line 1483
    .line 1484
    move-result v3

    .line 1485
    if-eqz v3, :cond_45

    .line 1486
    .line 1487
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1488
    .line 1489
    .line 1490
    move-result-object v3

    .line 1491
    check-cast v3, Ljava/lang/String;

    .line 1492
    .line 1493
    sget-object v5, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 1494
    .line 1495
    invoke-static {v5, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1496
    .line 1497
    .line 1498
    sget-object v10, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 1499
    .line 1500
    invoke-virtual {v5, v10}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 1501
    .line 1502
    .line 1503
    move-result-object v5

    .line 1504
    invoke-static {v5, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1505
    .line 1506
    .line 1507
    invoke-static {v5, v3, v8}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 1508
    .line 1509
    .line 1510
    move-result v3

    .line 1511
    if-eqz v3, :cond_44

    .line 1512
    .line 1513
    sget-object p0, Landroid/hardware/camera2/CameraCharacteristics;->LENS_FACING:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 1514
    .line 1515
    invoke-static {p0, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1516
    .line 1517
    .line 1518
    invoke-interface {v2, p0}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 1519
    .line 1520
    .line 1521
    move-result-object p0

    .line 1522
    check-cast p0, Ljava/lang/Integer;

    .line 1523
    .line 1524
    if-eqz p0, :cond_45

    .line 1525
    .line 1526
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 1527
    .line 1528
    .line 1529
    move-result p0

    .line 1530
    if-ne p0, v7, :cond_45

    .line 1531
    .line 1532
    move p0, v7

    .line 1533
    goto :goto_15

    .line 1534
    :cond_44
    goto :goto_14

    .line 1535
    :cond_45
    move p0, v8

    .line 1536
    :goto_15
    const-class v2, Landroidx/camera/camera2/compat/quirk/UltraWideFlashCaptureUnderexposureQuirk;

    .line 1537
    .line 1538
    invoke-virtual {v0, v2, p0}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 1539
    .line 1540
    .line 1541
    move-result p0

    .line 1542
    if-eqz p0, :cond_46

    .line 1543
    .line 1544
    new-instance p0, Landroidx/camera/camera2/compat/quirk/UltraWideFlashCaptureUnderexposureQuirk;

    .line 1545
    .line 1546
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 1547
    .line 1548
    .line 1549
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1550
    .line 1551
    .line 1552
    :cond_46
    invoke-static {v4}, Lkz;->T(Ljava/lang/String;)Z

    .line 1553
    .line 1554
    .line 1555
    move-result p0

    .line 1556
    if-eqz p0, :cond_49

    .line 1557
    .line 1558
    sget-object p0, Landroid/os/Build;->DEVICE:Ljava/lang/String;

    .line 1559
    .line 1560
    invoke-static {p0, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1561
    .line 1562
    .line 1563
    sget-object v2, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 1564
    .line 1565
    invoke-virtual {p0, v2}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 1566
    .line 1567
    .line 1568
    move-result-object p0

    .line 1569
    invoke-static {p0, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1570
    .line 1571
    .line 1572
    invoke-virtual {p0}, Ljava/lang/String;->hashCode()I

    .line 1573
    .line 1574
    .line 1575
    move-result v2

    .line 1576
    const v3, 0x19f8d

    .line 1577
    .line 1578
    .line 1579
    if-eq v2, v3, :cond_48

    .line 1580
    .line 1581
    const v3, 0x19fac

    .line 1582
    .line 1583
    .line 1584
    if-eq v2, v3, :cond_47

    .line 1585
    .line 1586
    const v3, 0x19fcb

    .line 1587
    .line 1588
    .line 1589
    if-ne v2, v3, :cond_49

    .line 1590
    .line 1591
    const-string v2, "m3q"

    .line 1592
    .line 1593
    invoke-virtual {p0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1594
    .line 1595
    .line 1596
    move-result p0

    .line 1597
    if-eqz p0, :cond_49

    .line 1598
    .line 1599
    goto :goto_16

    .line 1600
    :cond_47
    const-string v2, "m2q"

    .line 1601
    .line 1602
    invoke-virtual {p0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1603
    .line 1604
    .line 1605
    move-result p0

    .line 1606
    if-eqz p0, :cond_49

    .line 1607
    .line 1608
    goto :goto_16

    .line 1609
    :cond_48
    const-string v2, "m1q"

    .line 1610
    .line 1611
    invoke-virtual {p0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1612
    .line 1613
    .line 1614
    move-result p0

    .line 1615
    if-nez p0, :cond_4a

    .line 1616
    .line 1617
    :cond_49
    move v7, v8

    .line 1618
    :cond_4a
    :goto_16
    const-class p0, Landroidx/camera/camera2/compat/quirk/CameraCrashWhenHlg10UhdWithVideoStabilizationQuirk;

    .line 1619
    .line 1620
    invoke-virtual {v0, p0, v7}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 1621
    .line 1622
    .line 1623
    move-result p0

    .line 1624
    if-eqz p0, :cond_4b

    .line 1625
    .line 1626
    new-instance p0, Landroidx/camera/camera2/compat/quirk/CameraCrashWhenHlg10UhdWithVideoStabilizationQuirk;

    .line 1627
    .line 1628
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 1629
    .line 1630
    .line 1631
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1632
    .line 1633
    .line 1634
    :cond_4b
    new-instance p0, Lya;

    .line 1635
    .line 1636
    invoke-direct {p0, v1}, Lya;-><init>(Ljava/util/List;)V

    .line 1637
    .line 1638
    .line 1639
    invoke-static {p0}, Lya;->n(Lya;)V

    .line 1640
    .line 1641
    .line 1642
    const-string v0, "CameraQuirks"

    .line 1643
    .line 1644
    const/4 v1, 0x3

    .line 1645
    invoke-static {v0, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 1646
    .line 1647
    .line 1648
    return-object p0

    .line 1649
    :catch_0
    move-exception p0

    .line 1650
    goto :goto_17

    .line 1651
    :catch_1
    move-exception p0

    .line 1652
    :goto_17
    new-instance v0, Ljava/lang/AssertionError;

    .line 1653
    .line 1654
    const-string v1, "Unexpected error in QuirkSettings StateObservable"

    .line 1655
    .line 1656
    invoke-direct {v0, v1, p0}, Ljava/lang/AssertionError;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 1657
    .line 1658
    .line 1659
    throw v0
.end method
