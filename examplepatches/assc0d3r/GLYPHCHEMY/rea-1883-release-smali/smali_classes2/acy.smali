.class public final synthetic Lacy;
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
    iput p2, p0, Lacy;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lacy;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 7

    .line 1
    iget v0, p0, Lacy;->$cid:I

    .line 2
    .line 3
    const-string v1, "loadClass(...)"

    .line 4
    .line 5
    const-string v2, "androidx.window.extensions.WindowExtensionsProvider"

    .line 6
    .line 7
    const/4 v3, 0x2

    .line 8
    const/4 v4, 0x0

    .line 9
    const/4 v5, 0x1

    .line 10
    const/4 v6, 0x0

    .line 11
    packed-switch v0, :pswitch_data_0

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lacy;->a:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast p0, Lcsv;

    .line 17
    .line 18
    invoke-virtual {p0}, Lcsv;->c()Ljava/lang/Class;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    const-string v0, "invalidateTopVisibleSplitAttributes"

    .line 23
    .line 24
    invoke-virtual {p0, v0, v4}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    invoke-static {p0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    return-object p0

    .line 40
    :pswitch_0
    iget-object p0, p0, Lacy;->a:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast p0, Lcsv;

    .line 43
    .line 44
    invoke-virtual {p0}, Lcsv;->c()Ljava/lang/Class;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    invoke-static {}, Lbv$$ExternalSyntheticApiModelOutline0;->m$1()Ljava/lang/Class;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    new-array v1, v3, [Ljava/lang/Class;

    .line 53
    .line 54
    const-class v2, Landroid/os/IBinder;

    .line 55
    .line 56
    aput-object v2, v1, v6

    .line 57
    .line 58
    aput-object v0, v1, v5

    .line 59
    .line 60
    const-string v0, "updateSplitAttributes"

    .line 61
    .line 62
    invoke-virtual {p0, v0, v1}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    invoke-static {p0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 70
    .line 71
    .line 72
    move-result p0

    .line 73
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    return-object p0

    .line 78
    :pswitch_1
    iget-object p0, p0, Lacy;->a:Ljava/lang/Object;

    .line 79
    .line 80
    check-cast p0, Lcsv;

    .line 81
    .line 82
    invoke-virtual {p0}, Lcsv;->c()Ljava/lang/Class;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    const-string v0, "clearSplitInfoCallback"

    .line 87
    .line 88
    invoke-virtual {p0, v0, v4}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    invoke-static {p0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 96
    .line 97
    .line 98
    move-result p0

    .line 99
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    return-object p0

    .line 104
    :pswitch_2
    iget-object p0, p0, Lacy;->a:Ljava/lang/Object;

    .line 105
    .line 106
    check-cast p0, Lcsv;

    .line 107
    .line 108
    invoke-virtual {p0}, Lcsv;->c()Ljava/lang/Class;

    .line 109
    .line 110
    .line 111
    move-result-object p0

    .line 112
    new-array v0, v5, [Ljava/lang/Class;

    .line 113
    .line 114
    const-class v1, Landroid/app/Activity;

    .line 115
    .line 116
    aput-object v1, v0, v6

    .line 117
    .line 118
    const-string v1, "getEmbeddedActivityWindowInfo"

    .line 119
    .line 120
    invoke-virtual {p0, v1, v0}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 125
    .line 126
    .line 127
    invoke-static {p0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 128
    .line 129
    .line 130
    move-result v0

    .line 131
    if-eqz v0, :cond_0

    .line 132
    .line 133
    invoke-static {}, Lbv$$ExternalSyntheticApiModelOutline0;->m$2()Ljava/lang/Class;

    .line 134
    .line 135
    .line 136
    move-result-object v0

    .line 137
    invoke-static {p0, v0}, Lfhf;->aO(Ljava/lang/reflect/Method;Ljava/lang/Class;)Z

    .line 138
    .line 139
    .line 140
    move-result p0

    .line 141
    if-nez p0, :cond_1

    .line 142
    .line 143
    :cond_0
    move v5, v6

    .line 144
    :cond_1
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    return-object p0

    .line 149
    :pswitch_3
    iget-object p0, p0, Lacy;->a:Ljava/lang/Object;

    .line 150
    .line 151
    check-cast p0, Lcsv;

    .line 152
    .line 153
    invoke-virtual {p0}, Lcsv;->c()Ljava/lang/Class;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    const-string v0, "clearEmbeddedActivityWindowInfoCallback"

    .line 158
    .line 159
    invoke-virtual {p0, v0, v4}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 164
    .line 165
    .line 166
    invoke-static {p0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 167
    .line 168
    .line 169
    move-result p0

    .line 170
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 171
    .line 172
    .line 173
    move-result-object p0

    .line 174
    return-object p0

    .line 175
    :pswitch_4
    invoke-static {}, Lbv$$ExternalSyntheticApiModelOutline0;->m()Ljava/lang/Class;

    .line 176
    .line 177
    .line 178
    move-result-object v0

    .line 179
    const-string v1, "isSticky"

    .line 180
    .line 181
    invoke-virtual {v0, v1, v4}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 182
    .line 183
    .line 184
    move-result-object v0

    .line 185
    iget-object p0, p0, Lacy;->a:Ljava/lang/Object;

    .line 186
    .line 187
    check-cast p0, Lcsv;

    .line 188
    .line 189
    invoke-virtual {p0}, Lcsv;->c()Ljava/lang/Class;

    .line 190
    .line 191
    .line 192
    move-result-object v1

    .line 193
    invoke-static {}, Lbv$$ExternalSyntheticApiModelOutline0;->m()Ljava/lang/Class;

    .line 194
    .line 195
    .line 196
    move-result-object v2

    .line 197
    new-array v3, v3, [Ljava/lang/Class;

    .line 198
    .line 199
    sget-object v4, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 200
    .line 201
    aput-object v4, v3, v6

    .line 202
    .line 203
    aput-object v2, v3, v5

    .line 204
    .line 205
    const-string v2, "pinTopActivityStack"

    .line 206
    .line 207
    invoke-virtual {v1, v2, v3}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 208
    .line 209
    .line 210
    move-result-object v1

    .line 211
    invoke-virtual {p0}, Lcsv;->c()Ljava/lang/Class;

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    new-array v2, v5, [Ljava/lang/Class;

    .line 216
    .line 217
    sget-object v3, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 218
    .line 219
    aput-object v3, v2, v6

    .line 220
    .line 221
    const-string v3, "unpinTopActivityStack"

    .line 222
    .line 223
    invoke-virtual {p0, v3, v2}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 224
    .line 225
    .line 226
    move-result-object p0

    .line 227
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 228
    .line 229
    .line 230
    invoke-static {v0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 231
    .line 232
    .line 233
    move-result v2

    .line 234
    if-eqz v2, :cond_2

    .line 235
    .line 236
    sget-object v2, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 237
    .line 238
    invoke-static {v0, v2}, Lfhf;->aO(Ljava/lang/reflect/Method;Ljava/lang/Class;)Z

    .line 239
    .line 240
    .line 241
    move-result v0

    .line 242
    if-eqz v0, :cond_2

    .line 243
    .line 244
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 245
    .line 246
    .line 247
    invoke-static {v1}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 248
    .line 249
    .line 250
    move-result v0

    .line 251
    if-eqz v0, :cond_2

    .line 252
    .line 253
    sget-object v0, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 254
    .line 255
    invoke-static {v1, v0}, Lfhf;->aO(Ljava/lang/reflect/Method;Ljava/lang/Class;)Z

    .line 256
    .line 257
    .line 258
    move-result v0

    .line 259
    if-eqz v0, :cond_2

    .line 260
    .line 261
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 262
    .line 263
    .line 264
    invoke-static {p0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 265
    .line 266
    .line 267
    move-result p0

    .line 268
    if-nez p0, :cond_3

    .line 269
    .line 270
    :cond_2
    move v5, v6

    .line 271
    :cond_3
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 272
    .line 273
    .line 274
    move-result-object p0

    .line 275
    return-object p0

    .line 276
    :pswitch_5
    iget-object p0, p0, Lacy;->a:Ljava/lang/Object;

    .line 277
    .line 278
    check-cast p0, Lcsv;

    .line 279
    .line 280
    invoke-virtual {p0}, Lcsv;->c()Ljava/lang/Class;

    .line 281
    .line 282
    .line 283
    move-result-object p0

    .line 284
    invoke-static {}, Lbv$$ExternalSyntheticApiModelOutline0;->m$3()Ljava/lang/Class;

    .line 285
    .line 286
    .line 287
    move-result-object v0

    .line 288
    new-array v1, v3, [Ljava/lang/Class;

    .line 289
    .line 290
    const-class v2, Ljava/util/concurrent/Executor;

    .line 291
    .line 292
    aput-object v2, v1, v6

    .line 293
    .line 294
    aput-object v0, v1, v5

    .line 295
    .line 296
    const-string v0, "setEmbeddedActivityWindowInfoCallback"

    .line 297
    .line 298
    invoke-virtual {p0, v0, v1}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 299
    .line 300
    .line 301
    move-result-object p0

    .line 302
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 303
    .line 304
    .line 305
    invoke-static {p0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 306
    .line 307
    .line 308
    move-result p0

    .line 309
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 310
    .line 311
    .line 312
    move-result-object p0

    .line 313
    return-object p0

    .line 314
    :pswitch_6
    iget-object p0, p0, Lacy;->a:Ljava/lang/Object;

    .line 315
    .line 316
    check-cast p0, Lcrs;

    .line 317
    .line 318
    iget v0, p0, Lcrs;->b:I

    .line 319
    .line 320
    int-to-long v0, v0

    .line 321
    invoke-static {v0, v1}, Ljava/math/BigInteger;->valueOf(J)Ljava/math/BigInteger;

    .line 322
    .line 323
    .line 324
    move-result-object v0

    .line 325
    const/16 v1, 0x20

    .line 326
    .line 327
    invoke-virtual {v0, v1}, Ljava/math/BigInteger;->shiftLeft(I)Ljava/math/BigInteger;

    .line 328
    .line 329
    .line 330
    move-result-object v0

    .line 331
    iget v2, p0, Lcrs;->c:I

    .line 332
    .line 333
    int-to-long v2, v2

    .line 334
    invoke-static {v2, v3}, Ljava/math/BigInteger;->valueOf(J)Ljava/math/BigInteger;

    .line 335
    .line 336
    .line 337
    move-result-object v2

    .line 338
    invoke-virtual {v0, v2}, Ljava/math/BigInteger;->or(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 339
    .line 340
    .line 341
    move-result-object v0

    .line 342
    invoke-virtual {v0, v1}, Ljava/math/BigInteger;->shiftLeft(I)Ljava/math/BigInteger;

    .line 343
    .line 344
    .line 345
    move-result-object v0

    .line 346
    iget p0, p0, Lcrs;->d:I

    .line 347
    .line 348
    int-to-long v1, p0

    .line 349
    invoke-static {v1, v2}, Ljava/math/BigInteger;->valueOf(J)Ljava/math/BigInteger;

    .line 350
    .line 351
    .line 352
    move-result-object p0

    .line 353
    invoke-virtual {v0, p0}, Ljava/math/BigInteger;->or(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 354
    .line 355
    .line 356
    move-result-object p0

    .line 357
    return-object p0

    .line 358
    :pswitch_7
    iget-object p0, p0, Lacy;->a:Ljava/lang/Object;

    .line 359
    .line 360
    check-cast p0, Lcdy;

    .line 361
    .line 362
    iget-object v0, p0, Lcdy;->a:Ljava/lang/Object;

    .line 363
    .line 364
    check-cast v0, Ljava/lang/ClassLoader;

    .line 365
    .line 366
    invoke-virtual {v0, v2}, Ljava/lang/ClassLoader;->loadClass(Ljava/lang/String;)Ljava/lang/Class;

    .line 367
    .line 368
    .line 369
    move-result-object v0

    .line 370
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 371
    .line 372
    .line 373
    const-string v1, "getWindowExtensions"

    .line 374
    .line 375
    invoke-virtual {v0, v1, v4}, Ljava/lang/Class;->getDeclaredMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 376
    .line 377
    .line 378
    move-result-object v0

    .line 379
    invoke-virtual {p0}, Lcdy;->a()Ljava/lang/Class;

    .line 380
    .line 381
    .line 382
    move-result-object p0

    .line 383
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 384
    .line 385
    .line 386
    invoke-static {v0, p0}, Lfhf;->aO(Ljava/lang/reflect/Method;Ljava/lang/Class;)Z

    .line 387
    .line 388
    .line 389
    move-result p0

    .line 390
    if-eqz p0, :cond_4

    .line 391
    .line 392
    invoke-static {v0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 393
    .line 394
    .line 395
    move-result p0

    .line 396
    if-nez p0, :cond_5

    .line 397
    .line 398
    :cond_4
    move v5, v6

    .line 399
    :cond_5
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 400
    .line 401
    .line 402
    move-result-object p0

    .line 403
    return-object p0

    .line 404
    :pswitch_8
    iget-object p0, p0, Lacy;->a:Ljava/lang/Object;

    .line 405
    .line 406
    check-cast p0, Lcdy;

    .line 407
    .line 408
    iget-object p0, p0, Lcdy;->a:Ljava/lang/Object;

    .line 409
    .line 410
    check-cast p0, Ljava/lang/ClassLoader;

    .line 411
    .line 412
    invoke-virtual {p0, v2}, Ljava/lang/ClassLoader;->loadClass(Ljava/lang/String;)Ljava/lang/Class;

    .line 413
    .line 414
    .line 415
    move-result-object p0

    .line 416
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 417
    .line 418
    .line 419
    return-object p0

    .line 420
    :pswitch_9
    iget-object p0, p0, Lacy;->a:Ljava/lang/Object;

    .line 421
    .line 422
    new-instance v0, Ladin;

    .line 423
    .line 424
    check-cast p0, Lcdc;

    .line 425
    .line 426
    iget-object p0, p0, Lcdc;->d:Ladjd;

    .line 427
    .line 428
    invoke-direct {v0, p0, v4}, Ladin;-><init>(Ladjb;Ladds;)V

    .line 429
    .line 430
    .line 431
    goto :goto_0

    .line 432
    :pswitch_a
    sget-object v0, Lala;->a:Ljava/lang/Object;

    .line 433
    .line 434
    iget-object p0, p0, Lacy;->a:Ljava/lang/Object;

    .line 435
    .line 436
    new-instance v0, Lanc;

    .line 437
    .line 438
    check-cast p0, Landroid/content/Context;

    .line 439
    .line 440
    invoke-direct {v0, p0}, Lanc;-><init>(Landroid/content/Context;)V

    .line 441
    .line 442
    .line 443
    :goto_0
    move-object p0, v0

    .line 444
    goto :goto_1

    .line 445
    :pswitch_b
    iget-object p0, p0, Lacy;->a:Ljava/lang/Object;

    .line 446
    .line 447
    invoke-interface {p0}, Lacxh;->a()Ljava/lang/Object;

    .line 448
    .line 449
    .line 450
    move-result-object p0

    .line 451
    check-cast p0, Ljava/util/concurrent/Executor;

    .line 452
    .line 453
    goto :goto_1

    .line 454
    :pswitch_c
    iget-object p0, p0, Lacy;->a:Ljava/lang/Object;

    .line 455
    .line 456
    invoke-interface {p0}, Lacxh;->a()Ljava/lang/Object;

    .line 457
    .line 458
    .line 459
    move-result-object p0

    .line 460
    goto :goto_1

    .line 461
    :pswitch_d
    new-instance v0, Landroid/os/HandlerThread;

    .line 462
    .line 463
    const-string v1, "CXCP-Camera-H"

    .line 464
    .line 465
    const/4 v2, -0x3

    .line 466
    invoke-direct {v0, v1, v2}, Landroid/os/HandlerThread;-><init>(Ljava/lang/String;I)V

    .line 467
    .line 468
    .line 469
    new-instance v1, Lagh;

    .line 470
    .line 471
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 472
    .line 473
    .line 474
    invoke-virtual {v0, v1}, Landroid/os/HandlerThread;->setUncaughtExceptionHandler(Ljava/lang/Thread$UncaughtExceptionHandler;)V

    .line 475
    .line 476
    .line 477
    invoke-virtual {v0}, Landroid/os/HandlerThread;->start()V

    .line 478
    .line 479
    .line 480
    new-instance v1, Lms;

    .line 481
    .line 482
    const/16 v2, 0x9

    .line 483
    .line 484
    invoke-direct {v1, v0, v2}, Lms;-><init>(Ljava/lang/Object;I)V

    .line 485
    .line 486
    .line 487
    iget-object p0, p0, Lacy;->a:Ljava/lang/Object;

    .line 488
    .line 489
    check-cast p0, Laik;

    .line 490
    .line 491
    const/4 v2, 0x3

    .line 492
    invoke-virtual {p0, v2, v1}, Laik;->a(ILjava/lang/Runnable;)V

    .line 493
    .line 494
    .line 495
    new-instance p0, Landroid/os/Handler;

    .line 496
    .line 497
    invoke-virtual {v0}, Landroid/os/HandlerThread;->getLooper()Landroid/os/Looper;

    .line 498
    .line 499
    .line 500
    move-result-object v0

    .line 501
    invoke-direct {p0, v0}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 502
    .line 503
    .line 504
    goto :goto_1

    .line 505
    :pswitch_e
    iget-object p0, p0, Lacy;->a:Ljava/lang/Object;

    .line 506
    .line 507
    check-cast p0, Ladl;

    .line 508
    .line 509
    iget-object p0, p0, Ladl;->c:Lactd;

    .line 510
    .line 511
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 512
    .line 513
    .line 514
    move-result-object p0

    .line 515
    check-cast p0, Lpqu;

    .line 516
    .line 517
    goto :goto_1

    .line 518
    :pswitch_f
    iget-object p0, p0, Lacy;->a:Ljava/lang/Object;

    .line 519
    .line 520
    check-cast p0, Lacz;

    .line 521
    .line 522
    invoke-static {p0}, Lacz;->o(Lacz;)Ljava/util/Set;

    .line 523
    .line 524
    .line 525
    move-result-object p0

    .line 526
    goto :goto_1

    .line 527
    :pswitch_10
    iget-object p0, p0, Lacy;->a:Ljava/lang/Object;

    .line 528
    .line 529
    check-cast p0, Lacz;

    .line 530
    .line 531
    invoke-static {p0}, Lacz;->q(Lacz;)Ljava/util/Set;

    .line 532
    .line 533
    .line 534
    move-result-object p0

    .line 535
    goto :goto_1

    .line 536
    :pswitch_11
    iget-object p0, p0, Lacy;->a:Ljava/lang/Object;

    .line 537
    .line 538
    check-cast p0, Lacz;

    .line 539
    .line 540
    invoke-static {p0}, Lacz;->r(Lacz;)Ljava/util/Set;

    .line 541
    .line 542
    .line 543
    move-result-object p0

    .line 544
    goto :goto_1

    .line 545
    :pswitch_12
    iget-object p0, p0, Lacy;->a:Ljava/lang/Object;

    .line 546
    .line 547
    check-cast p0, Lacz;

    .line 548
    .line 549
    invoke-static {p0}, Lacz;->l(Lacz;)Ljava/util/Set;

    .line 550
    .line 551
    .line 552
    move-result-object p0

    .line 553
    goto :goto_1

    .line 554
    :pswitch_13
    iget-object p0, p0, Lacy;->a:Ljava/lang/Object;

    .line 555
    .line 556
    check-cast p0, Lacz;

    .line 557
    .line 558
    invoke-static {p0}, Lacz;->m(Lacz;)Ljava/util/Set;

    .line 559
    .line 560
    .line 561
    move-result-object p0

    .line 562
    :goto_1
    return-object p0

    .line 563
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
