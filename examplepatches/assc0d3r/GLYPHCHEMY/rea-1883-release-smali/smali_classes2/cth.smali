.class public final synthetic Lcth;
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
    iput p2, p0, Lcth;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lcth;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 11

    .line 1
    iget v0, p0, Lcth;->$cid:I

    .line 2
    .line 3
    const-string v1, "removeWindowLayoutInfoListener"

    .line 4
    .line 5
    const-string v2, "addWindowLayoutInfoListener"

    .line 6
    .line 7
    const-string v3, "getType"

    .line 8
    .line 9
    const-string v4, "setSplitInfoCallback"

    .line 10
    .line 11
    const-class v5, Landroid/app/Activity;

    .line 12
    .line 13
    const-string v6, "loadClass(...)"

    .line 14
    .line 15
    const/4 v7, 0x2

    .line 16
    const/4 v8, 0x0

    .line 17
    const/4 v9, 0x1

    .line 18
    const/4 v10, 0x0

    .line 19
    packed-switch v0, :pswitch_data_0

    .line 20
    .line 21
    .line 22
    iget-object p0, p0, Lcth;->a:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast p0, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;

    .line 25
    .line 26
    invoke-virtual {p0}, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;->getBackgroundColor()Landroid/graphics/Color;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    if-eqz p0, :cond_17

    .line 31
    .line 32
    invoke-static {p0}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/graphics/Color;)I

    .line 33
    .line 34
    .line 35
    move-result p0

    .line 36
    invoke-static {p0}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    const-string v0, "#"

    .line 45
    .line 46
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v8

    .line 50
    goto/16 :goto_0

    .line 51
    .line 52
    :pswitch_0
    iget-object p0, p0, Lcth;->a:Ljava/lang/Object;

    .line 53
    .line 54
    check-cast p0, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;

    .line 55
    .line 56
    invoke-virtual {p0}, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;->getMeasureSpecHeight()I

    .line 57
    .line 58
    .line 59
    move-result p0

    .line 60
    new-instance v0, Ljava/lang/StringBuilder;

    .line 61
    .line 62
    const-string v1, "measureSpecHeight="

    .line 63
    .line 64
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 68
    .line 69
    .line 70
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    return-object p0

    .line 75
    :pswitch_1
    iget-object p0, p0, Lcth;->a:Ljava/lang/Object;

    .line 76
    .line 77
    check-cast p0, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;

    .line 78
    .line 79
    invoke-virtual {p0}, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;->getMeasureSpecWidth()I

    .line 80
    .line 81
    .line 82
    move-result p0

    .line 83
    new-instance v0, Ljava/lang/StringBuilder;

    .line 84
    .line 85
    const-string v1, "measureSpecWidth="

    .line 86
    .line 87
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 91
    .line 92
    .line 93
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    return-object p0

    .line 98
    :pswitch_2
    iget-object p0, p0, Lcth;->a:Ljava/lang/Object;

    .line 99
    .line 100
    check-cast p0, Landroidx/work/Worker;

    .line 101
    .line 102
    invoke-virtual {p0}, Landroidx/work/Worker;->c()Lbou;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    return-object p0

    .line 107
    :pswitch_3
    iget-object p0, p0, Lcth;->a:Ljava/lang/Object;

    .line 108
    .line 109
    check-cast p0, Laxn;

    .line 110
    .line 111
    invoke-virtual {p0}, Laxn;->k()Ljava/lang/Class;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    invoke-static {}, Lbv$$ExternalSyntheticApiModelOutline0;->m$3()Ljava/lang/Class;

    .line 116
    .line 117
    .line 118
    move-result-object v0

    .line 119
    new-array v3, v7, [Ljava/lang/Class;

    .line 120
    .line 121
    const-class v4, Landroid/content/Context;

    .line 122
    .line 123
    aput-object v4, v3, v10

    .line 124
    .line 125
    aput-object v0, v3, v9

    .line 126
    .line 127
    invoke-virtual {p0, v2, v3}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    invoke-static {}, Lbv$$ExternalSyntheticApiModelOutline0;->m$3()Ljava/lang/Class;

    .line 132
    .line 133
    .line 134
    move-result-object v2

    .line 135
    new-array v3, v9, [Ljava/lang/Class;

    .line 136
    .line 137
    aput-object v2, v3, v10

    .line 138
    .line 139
    invoke-virtual {p0, v1, v3}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 140
    .line 141
    .line 142
    move-result-object p0

    .line 143
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 144
    .line 145
    .line 146
    invoke-static {v0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 147
    .line 148
    .line 149
    move-result v0

    .line 150
    if-eqz v0, :cond_0

    .line 151
    .line 152
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 153
    .line 154
    .line 155
    invoke-static {p0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 156
    .line 157
    .line 158
    move-result p0

    .line 159
    if-nez p0, :cond_1

    .line 160
    .line 161
    :cond_0
    move v9, v10

    .line 162
    :cond_1
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 163
    .line 164
    .line 165
    move-result-object p0

    .line 166
    return-object p0

    .line 167
    :pswitch_4
    iget-object p0, p0, Lcth;->a:Ljava/lang/Object;

    .line 168
    .line 169
    check-cast p0, Laxn;

    .line 170
    .line 171
    iget-object p0, p0, Laxn;->b:Ljava/lang/Object;

    .line 172
    .line 173
    check-cast p0, Ljava/lang/ClassLoader;

    .line 174
    .line 175
    const-string v0, "androidx.window.extensions.layout.WindowLayoutInfo"

    .line 176
    .line 177
    invoke-virtual {p0, v0}, Ljava/lang/ClassLoader;->loadClass(Ljava/lang/String;)Ljava/lang/Class;

    .line 178
    .line 179
    .line 180
    move-result-object v0

    .line 181
    invoke-static {v0, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 182
    .line 183
    .line 184
    const-string v1, "getEngagementModeFlags"

    .line 185
    .line 186
    invoke-virtual {v0, v1, v8}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 187
    .line 188
    .line 189
    move-result-object v1

    .line 190
    new-array v2, v9, [Ljava/lang/Class;

    .line 191
    .line 192
    sget-object v3, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 193
    .line 194
    aput-object v3, v2, v10

    .line 195
    .line 196
    const-string v3, "hasEngagementModeFlag"

    .line 197
    .line 198
    invoke-virtual {v0, v3, v2}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 199
    .line 200
    .line 201
    move-result-object v2

    .line 202
    const-string v3, "androidx.window.extensions.layout.WindowLayoutInfo$Builder"

    .line 203
    .line 204
    invoke-virtual {p0, v3}, Ljava/lang/ClassLoader;->loadClass(Ljava/lang/String;)Ljava/lang/Class;

    .line 205
    .line 206
    .line 207
    move-result-object p0

    .line 208
    invoke-static {p0, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    new-array v3, v9, [Ljava/lang/Class;

    .line 212
    .line 213
    sget-object v4, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 214
    .line 215
    aput-object v4, v3, v10

    .line 216
    .line 217
    const-string v4, "setEngagementModeFlags"

    .line 218
    .line 219
    invoke-virtual {p0, v4, v3}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 220
    .line 221
    .line 222
    move-result-object v3

    .line 223
    const-string v4, "build"

    .line 224
    .line 225
    invoke-virtual {p0, v4, v8}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 226
    .line 227
    .line 228
    move-result-object p0

    .line 229
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 230
    .line 231
    .line 232
    invoke-static {v1}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 233
    .line 234
    .line 235
    move-result v4

    .line 236
    if-eqz v4, :cond_2

    .line 237
    .line 238
    sget-object v4, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 239
    .line 240
    sget v5, Lacyy;->a:I

    .line 241
    .line 242
    new-instance v5, Lacyj;

    .line 243
    .line 244
    invoke-direct {v5, v4}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 245
    .line 246
    .line 247
    invoke-static {v1, v5}, Lfhf;->aS(Ljava/lang/reflect/Method;Laczr;)Z

    .line 248
    .line 249
    .line 250
    move-result v1

    .line 251
    if-eqz v1, :cond_2

    .line 252
    .line 253
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 254
    .line 255
    .line 256
    invoke-static {v2}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 257
    .line 258
    .line 259
    move-result v1

    .line 260
    if-eqz v1, :cond_2

    .line 261
    .line 262
    sget-object v1, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 263
    .line 264
    new-instance v4, Lacyj;

    .line 265
    .line 266
    invoke-direct {v4, v1}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 267
    .line 268
    .line 269
    invoke-static {v2, v4}, Lfhf;->aS(Ljava/lang/reflect/Method;Laczr;)Z

    .line 270
    .line 271
    .line 272
    move-result v1

    .line 273
    if-eqz v1, :cond_2

    .line 274
    .line 275
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 276
    .line 277
    .line 278
    invoke-static {v3}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 279
    .line 280
    .line 281
    move-result v1

    .line 282
    if-eqz v1, :cond_2

    .line 283
    .line 284
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 285
    .line 286
    .line 287
    invoke-static {p0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 288
    .line 289
    .line 290
    move-result v1

    .line 291
    if-eqz v1, :cond_2

    .line 292
    .line 293
    invoke-static {p0, v0}, Lfhf;->aO(Ljava/lang/reflect/Method;Ljava/lang/Class;)Z

    .line 294
    .line 295
    .line 296
    move-result p0

    .line 297
    if-nez p0, :cond_3

    .line 298
    .line 299
    :cond_2
    move v9, v10

    .line 300
    :cond_3
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 301
    .line 302
    .line 303
    move-result-object p0

    .line 304
    return-object p0

    .line 305
    :pswitch_5
    iget-object p0, p0, Lcth;->a:Ljava/lang/Object;

    .line 306
    .line 307
    check-cast p0, Laxn;

    .line 308
    .line 309
    iget-object v0, p0, Laxn;->c:Ljava/lang/Object;

    .line 310
    .line 311
    check-cast v0, Lcrm;

    .line 312
    .line 313
    invoke-virtual {v0}, Lcrm;->a()Ljava/lang/Class;

    .line 314
    .line 315
    .line 316
    move-result-object v0

    .line 317
    if-eqz v0, :cond_4

    .line 318
    .line 319
    invoke-virtual {p0}, Laxn;->k()Ljava/lang/Class;

    .line 320
    .line 321
    .line 322
    move-result-object p0

    .line 323
    new-array v3, v7, [Ljava/lang/Class;

    .line 324
    .line 325
    aput-object v5, v3, v10

    .line 326
    .line 327
    aput-object v0, v3, v9

    .line 328
    .line 329
    invoke-virtual {p0, v2, v3}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 330
    .line 331
    .line 332
    move-result-object v2

    .line 333
    new-array v3, v9, [Ljava/lang/Class;

    .line 334
    .line 335
    aput-object v0, v3, v10

    .line 336
    .line 337
    invoke-virtual {p0, v1, v3}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 338
    .line 339
    .line 340
    move-result-object p0

    .line 341
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 342
    .line 343
    .line 344
    invoke-static {v2}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 345
    .line 346
    .line 347
    move-result v0

    .line 348
    if-eqz v0, :cond_4

    .line 349
    .line 350
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 351
    .line 352
    .line 353
    invoke-static {p0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 354
    .line 355
    .line 356
    move-result p0

    .line 357
    if-nez p0, :cond_5

    .line 358
    .line 359
    :cond_4
    move v9, v10

    .line 360
    :cond_5
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 361
    .line 362
    .line 363
    move-result-object p0

    .line 364
    return-object p0

    .line 365
    :pswitch_6
    iget-object p0, p0, Lcth;->a:Ljava/lang/Object;

    .line 366
    .line 367
    check-cast p0, Laxn;

    .line 368
    .line 369
    invoke-virtual {p0}, Laxn;->k()Ljava/lang/Class;

    .line 370
    .line 371
    .line 372
    move-result-object v0

    .line 373
    const-string v1, "getSupportedWindowFeatures"

    .line 374
    .line 375
    invoke-virtual {v0, v1, v8}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 376
    .line 377
    .line 378
    move-result-object v0

    .line 379
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 380
    .line 381
    .line 382
    invoke-static {v0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 383
    .line 384
    .line 385
    move-result v1

    .line 386
    if-eqz v1, :cond_6

    .line 387
    .line 388
    invoke-virtual {p0}, Laxn;->j()Ljava/lang/Class;

    .line 389
    .line 390
    .line 391
    move-result-object p0

    .line 392
    invoke-static {v0, p0}, Lfhf;->aO(Ljava/lang/reflect/Method;Ljava/lang/Class;)Z

    .line 393
    .line 394
    .line 395
    move-result p0

    .line 396
    if-nez p0, :cond_7

    .line 397
    .line 398
    :cond_6
    move v9, v10

    .line 399
    :cond_7
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 400
    .line 401
    .line 402
    move-result-object p0

    .line 403
    return-object p0

    .line 404
    :pswitch_7
    iget-object p0, p0, Lcth;->a:Ljava/lang/Object;

    .line 405
    .line 406
    check-cast p0, Laxn;

    .line 407
    .line 408
    invoke-virtual {p0}, Laxn;->i()Ljava/lang/Class;

    .line 409
    .line 410
    .line 411
    move-result-object p0

    .line 412
    invoke-virtual {p0, v3, v8}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 413
    .line 414
    .line 415
    move-result-object v0

    .line 416
    new-array v1, v9, [Ljava/lang/Class;

    .line 417
    .line 418
    sget-object v2, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 419
    .line 420
    aput-object v2, v1, v10

    .line 421
    .line 422
    const-string v2, "hasProperty"

    .line 423
    .line 424
    invoke-virtual {p0, v2, v1}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 425
    .line 426
    .line 427
    move-result-object v1

    .line 428
    new-array v2, v9, [Ljava/lang/Class;

    .line 429
    .line 430
    const-class v3, [I

    .line 431
    .line 432
    aput-object v3, v2, v10

    .line 433
    .line 434
    const-string v3, "hasProperties"

    .line 435
    .line 436
    invoke-virtual {p0, v3, v2}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 437
    .line 438
    .line 439
    move-result-object p0

    .line 440
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 441
    .line 442
    .line 443
    invoke-static {v0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 444
    .line 445
    .line 446
    move-result v2

    .line 447
    if-eqz v2, :cond_8

    .line 448
    .line 449
    sget-object v2, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 450
    .line 451
    invoke-static {v0, v2}, Lfhf;->aO(Ljava/lang/reflect/Method;Ljava/lang/Class;)Z

    .line 452
    .line 453
    .line 454
    move-result v0

    .line 455
    if-eqz v0, :cond_8

    .line 456
    .line 457
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 458
    .line 459
    .line 460
    invoke-static {v1}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 461
    .line 462
    .line 463
    move-result v0

    .line 464
    if-eqz v0, :cond_8

    .line 465
    .line 466
    sget-object v0, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 467
    .line 468
    invoke-static {v1, v0}, Lfhf;->aO(Ljava/lang/reflect/Method;Ljava/lang/Class;)Z

    .line 469
    .line 470
    .line 471
    move-result v0

    .line 472
    if-eqz v0, :cond_8

    .line 473
    .line 474
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 475
    .line 476
    .line 477
    invoke-static {p0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 478
    .line 479
    .line 480
    move-result v0

    .line 481
    if-eqz v0, :cond_8

    .line 482
    .line 483
    sget-object v0, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 484
    .line 485
    invoke-static {p0, v0}, Lfhf;->aO(Ljava/lang/reflect/Method;Ljava/lang/Class;)Z

    .line 486
    .line 487
    .line 488
    move-result p0

    .line 489
    if-nez p0, :cond_9

    .line 490
    .line 491
    :cond_8
    move v9, v10

    .line 492
    :cond_9
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 493
    .line 494
    .line 495
    move-result-object p0

    .line 496
    return-object p0

    .line 497
    :pswitch_8
    iget-object p0, p0, Lcth;->a:Ljava/lang/Object;

    .line 498
    .line 499
    check-cast p0, Laxn;

    .line 500
    .line 501
    invoke-virtual {p0}, Laxn;->j()Ljava/lang/Class;

    .line 502
    .line 503
    .line 504
    move-result-object v0

    .line 505
    const-string v1, "getDisplayFoldFeatures"

    .line 506
    .line 507
    invoke-virtual {v0, v1, v8}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 508
    .line 509
    .line 510
    move-result-object v0

    .line 511
    invoke-virtual {v0}, Ljava/lang/reflect/Method;->getGenericReturnType()Ljava/lang/reflect/Type;

    .line 512
    .line 513
    .line 514
    move-result-object v1

    .line 515
    const-string v2, "null cannot be cast to non-null type java.lang.reflect.ParameterizedType"

    .line 516
    .line 517
    invoke-static {v1, v2}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 518
    .line 519
    .line 520
    check-cast v1, Ljava/lang/reflect/ParameterizedType;

    .line 521
    .line 522
    invoke-interface {v1}, Ljava/lang/reflect/ParameterizedType;->getActualTypeArguments()[Ljava/lang/reflect/Type;

    .line 523
    .line 524
    .line 525
    move-result-object v1

    .line 526
    aget-object v1, v1, v10

    .line 527
    .line 528
    const-string v2, "null cannot be cast to non-null type java.lang.Class<*>"

    .line 529
    .line 530
    invoke-static {v1, v2}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 531
    .line 532
    .line 533
    check-cast v1, Ljava/lang/Class;

    .line 534
    .line 535
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 536
    .line 537
    .line 538
    invoke-static {v0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 539
    .line 540
    .line 541
    move-result v2

    .line 542
    if-eqz v2, :cond_a

    .line 543
    .line 544
    const-class v2, Ljava/util/List;

    .line 545
    .line 546
    invoke-static {v0, v2}, Lfhf;->aO(Ljava/lang/reflect/Method;Ljava/lang/Class;)Z

    .line 547
    .line 548
    .line 549
    move-result v0

    .line 550
    if-eqz v0, :cond_a

    .line 551
    .line 552
    invoke-virtual {p0}, Laxn;->i()Ljava/lang/Class;

    .line 553
    .line 554
    .line 555
    move-result-object p0

    .line 556
    invoke-static {v1, p0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 557
    .line 558
    .line 559
    move-result p0

    .line 560
    if-nez p0, :cond_b

    .line 561
    .line 562
    :cond_a
    move v9, v10

    .line 563
    :cond_b
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 564
    .line 565
    .line 566
    move-result-object p0

    .line 567
    return-object p0

    .line 568
    :pswitch_9
    iget-object p0, p0, Lcth;->a:Ljava/lang/Object;

    .line 569
    .line 570
    check-cast p0, Laxn;

    .line 571
    .line 572
    iget-object p0, p0, Laxn;->b:Ljava/lang/Object;

    .line 573
    .line 574
    check-cast p0, Ljava/lang/ClassLoader;

    .line 575
    .line 576
    const-string v0, "androidx.window.extensions.layout.FoldingFeature"

    .line 577
    .line 578
    invoke-virtual {p0, v0}, Ljava/lang/ClassLoader;->loadClass(Ljava/lang/String;)Ljava/lang/Class;

    .line 579
    .line 580
    .line 581
    move-result-object p0

    .line 582
    invoke-static {p0, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 583
    .line 584
    .line 585
    const-string v0, "getBounds"

    .line 586
    .line 587
    invoke-virtual {p0, v0, v8}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 588
    .line 589
    .line 590
    move-result-object v0

    .line 591
    invoke-virtual {p0, v3, v8}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 592
    .line 593
    .line 594
    move-result-object v1

    .line 595
    const-string v2, "getState"

    .line 596
    .line 597
    invoke-virtual {p0, v2, v8}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 598
    .line 599
    .line 600
    move-result-object p0

    .line 601
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 602
    .line 603
    .line 604
    sget v2, Lacyy;->a:I

    .line 605
    .line 606
    new-instance v2, Lacyj;

    .line 607
    .line 608
    const-class v3, Landroid/graphics/Rect;

    .line 609
    .line 610
    invoke-direct {v2, v3}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 611
    .line 612
    .line 613
    invoke-static {v0, v2}, Lfhf;->aS(Ljava/lang/reflect/Method;Laczr;)Z

    .line 614
    .line 615
    .line 616
    move-result v2

    .line 617
    if-eqz v2, :cond_c

    .line 618
    .line 619
    invoke-static {v0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 620
    .line 621
    .line 622
    move-result v0

    .line 623
    if-eqz v0, :cond_c

    .line 624
    .line 625
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 626
    .line 627
    .line 628
    sget-object v0, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 629
    .line 630
    new-instance v2, Lacyj;

    .line 631
    .line 632
    invoke-direct {v2, v0}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 633
    .line 634
    .line 635
    invoke-static {v1, v2}, Lfhf;->aS(Ljava/lang/reflect/Method;Laczr;)Z

    .line 636
    .line 637
    .line 638
    move-result v0

    .line 639
    if-eqz v0, :cond_c

    .line 640
    .line 641
    invoke-static {v1}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 642
    .line 643
    .line 644
    move-result v0

    .line 645
    if-eqz v0, :cond_c

    .line 646
    .line 647
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 648
    .line 649
    .line 650
    sget-object v0, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 651
    .line 652
    new-instance v1, Lacyj;

    .line 653
    .line 654
    invoke-direct {v1, v0}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 655
    .line 656
    .line 657
    invoke-static {p0, v1}, Lfhf;->aS(Ljava/lang/reflect/Method;Laczr;)Z

    .line 658
    .line 659
    .line 660
    move-result v0

    .line 661
    if-eqz v0, :cond_c

    .line 662
    .line 663
    invoke-static {p0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 664
    .line 665
    .line 666
    move-result p0

    .line 667
    if-nez p0, :cond_d

    .line 668
    .line 669
    :cond_c
    move v9, v10

    .line 670
    :cond_d
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 671
    .line 672
    .line 673
    move-result-object p0

    .line 674
    return-object p0

    .line 675
    :pswitch_a
    iget-object p0, p0, Lcth;->a:Ljava/lang/Object;

    .line 676
    .line 677
    check-cast p0, Laxn;

    .line 678
    .line 679
    iget-object v0, p0, Laxn;->a:Ljava/lang/Object;

    .line 680
    .line 681
    check-cast v0, Lcdy;

    .line 682
    .line 683
    invoke-virtual {v0}, Lcdy;->a()Ljava/lang/Class;

    .line 684
    .line 685
    .line 686
    move-result-object v0

    .line 687
    const-string v1, "getWindowLayoutComponent"

    .line 688
    .line 689
    invoke-virtual {v0, v1, v8}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 690
    .line 691
    .line 692
    move-result-object v0

    .line 693
    invoke-virtual {p0}, Laxn;->k()Ljava/lang/Class;

    .line 694
    .line 695
    .line 696
    move-result-object p0

    .line 697
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 698
    .line 699
    .line 700
    invoke-static {v0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 701
    .line 702
    .line 703
    move-result v1

    .line 704
    if-eqz v1, :cond_e

    .line 705
    .line 706
    invoke-static {v0, p0}, Lfhf;->aO(Ljava/lang/reflect/Method;Ljava/lang/Class;)Z

    .line 707
    .line 708
    .line 709
    move-result p0

    .line 710
    if-nez p0, :cond_f

    .line 711
    .line 712
    :cond_e
    move v9, v10

    .line 713
    :cond_f
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 714
    .line 715
    .line 716
    move-result-object p0

    .line 717
    return-object p0

    .line 718
    :pswitch_b
    iget-object p0, p0, Lcth;->a:Ljava/lang/Object;

    .line 719
    .line 720
    check-cast p0, Lcsv;

    .line 721
    .line 722
    invoke-virtual {p0}, Lcsv;->c()Ljava/lang/Class;

    .line 723
    .line 724
    .line 725
    move-result-object p0

    .line 726
    invoke-static {}, Lbv$$ExternalSyntheticApiModelOutline0;->m$3()Ljava/lang/Class;

    .line 727
    .line 728
    .line 729
    move-result-object v0

    .line 730
    new-array v1, v9, [Ljava/lang/Class;

    .line 731
    .line 732
    aput-object v0, v1, v10

    .line 733
    .line 734
    const-string v0, "unregisterActivityStackCallback"

    .line 735
    .line 736
    invoke-virtual {p0, v0, v1}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 737
    .line 738
    .line 739
    move-result-object p0

    .line 740
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 741
    .line 742
    .line 743
    invoke-static {p0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 744
    .line 745
    .line 746
    move-result p0

    .line 747
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 748
    .line 749
    .line 750
    move-result-object p0

    .line 751
    return-object p0

    .line 752
    :pswitch_c
    iget-object p0, p0, Lcth;->a:Ljava/lang/Object;

    .line 753
    .line 754
    check-cast p0, Lcsv;

    .line 755
    .line 756
    iget-object v0, p0, Lcsv;->c:Ljava/lang/Object;

    .line 757
    .line 758
    check-cast v0, Lcdy;

    .line 759
    .line 760
    invoke-virtual {v0}, Lcdy;->a()Ljava/lang/Class;

    .line 761
    .line 762
    .line 763
    move-result-object v0

    .line 764
    const-string v1, "getActivityEmbeddingComponent"

    .line 765
    .line 766
    invoke-virtual {v0, v1, v8}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 767
    .line 768
    .line 769
    move-result-object v0

    .line 770
    invoke-virtual {p0}, Lcsv;->c()Ljava/lang/Class;

    .line 771
    .line 772
    .line 773
    move-result-object p0

    .line 774
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 775
    .line 776
    .line 777
    invoke-static {v0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 778
    .line 779
    .line 780
    move-result v1

    .line 781
    if-eqz v1, :cond_10

    .line 782
    .line 783
    invoke-static {v0, p0}, Lfhf;->aO(Ljava/lang/reflect/Method;Ljava/lang/Class;)Z

    .line 784
    .line 785
    .line 786
    move-result p0

    .line 787
    if-nez p0, :cond_11

    .line 788
    .line 789
    :cond_10
    move v9, v10

    .line 790
    :cond_11
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 791
    .line 792
    .line 793
    move-result-object p0

    .line 794
    return-object p0

    .line 795
    :pswitch_d
    iget-object p0, p0, Lcth;->a:Ljava/lang/Object;

    .line 796
    .line 797
    check-cast p0, Lcsv;

    .line 798
    .line 799
    invoke-virtual {p0}, Lcsv;->c()Ljava/lang/Class;

    .line 800
    .line 801
    .line 802
    move-result-object p0

    .line 803
    invoke-static {}, Lbv$$ExternalSyntheticApiModelOutline0;->m$8()Ljava/lang/Class;

    .line 804
    .line 805
    .line 806
    move-result-object v0

    .line 807
    new-array v1, v7, [Ljava/lang/Class;

    .line 808
    .line 809
    aput-object v0, v1, v10

    .line 810
    .line 811
    invoke-static {}, Lbv$$ExternalSyntheticApiModelOutline0;->m$1()Ljava/lang/Class;

    .line 812
    .line 813
    .line 814
    move-result-object v0

    .line 815
    aput-object v0, v1, v9

    .line 816
    .line 817
    const-string v0, "updateSplitAttributes"

    .line 818
    .line 819
    invoke-virtual {p0, v0, v1}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 820
    .line 821
    .line 822
    move-result-object p0

    .line 823
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 824
    .line 825
    .line 826
    invoke-static {p0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 827
    .line 828
    .line 829
    move-result p0

    .line 830
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 831
    .line 832
    .line 833
    move-result-object p0

    .line 834
    return-object p0

    .line 835
    :pswitch_e
    iget-object p0, p0, Lcth;->a:Ljava/lang/Object;

    .line 836
    .line 837
    check-cast p0, Lcsv;

    .line 838
    .line 839
    invoke-virtual {p0}, Lcsv;->c()Ljava/lang/Class;

    .line 840
    .line 841
    .line 842
    move-result-object p0

    .line 843
    invoke-static {}, Lbv$$ExternalSyntheticApiModelOutline0;->m$3()Ljava/lang/Class;

    .line 844
    .line 845
    .line 846
    move-result-object v0

    .line 847
    new-array v1, v7, [Ljava/lang/Class;

    .line 848
    .line 849
    const-class v2, Ljava/util/concurrent/Executor;

    .line 850
    .line 851
    aput-object v2, v1, v10

    .line 852
    .line 853
    aput-object v0, v1, v9

    .line 854
    .line 855
    const-string v0, "registerActivityStackCallback"

    .line 856
    .line 857
    invoke-virtual {p0, v0, v1}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 858
    .line 859
    .line 860
    move-result-object p0

    .line 861
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 862
    .line 863
    .line 864
    invoke-static {p0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 865
    .line 866
    .line 867
    move-result p0

    .line 868
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 869
    .line 870
    .line 871
    move-result-object p0

    .line 872
    return-object p0

    .line 873
    :pswitch_f
    iget-object p0, p0, Lcth;->a:Ljava/lang/Object;

    .line 874
    .line 875
    check-cast p0, Lcsv;

    .line 876
    .line 877
    invoke-virtual {p0}, Lcsv;->c()Ljava/lang/Class;

    .line 878
    .line 879
    .line 880
    move-result-object v0

    .line 881
    invoke-static {}, Lbv$$ExternalSyntheticApiModelOutline0;->m$30()Ljava/lang/Class;

    .line 882
    .line 883
    .line 884
    move-result-object v1

    .line 885
    new-array v2, v9, [Ljava/lang/Class;

    .line 886
    .line 887
    aput-object v1, v2, v10

    .line 888
    .line 889
    const-string v1, "setSplitAttributesCalculator"

    .line 890
    .line 891
    invoke-virtual {v0, v1, v2}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 892
    .line 893
    .line 894
    move-result-object v0

    .line 895
    invoke-virtual {p0}, Lcsv;->c()Ljava/lang/Class;

    .line 896
    .line 897
    .line 898
    move-result-object p0

    .line 899
    const-string v1, "clearSplitAttributesCalculator"

    .line 900
    .line 901
    invoke-virtual {p0, v1, v8}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 902
    .line 903
    .line 904
    move-result-object p0

    .line 905
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 906
    .line 907
    .line 908
    invoke-static {v0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 909
    .line 910
    .line 911
    move-result v0

    .line 912
    if-eqz v0, :cond_12

    .line 913
    .line 914
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 915
    .line 916
    .line 917
    invoke-static {p0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 918
    .line 919
    .line 920
    move-result p0

    .line 921
    if-nez p0, :cond_13

    .line 922
    .line 923
    :cond_12
    move v9, v10

    .line 924
    :cond_13
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 925
    .line 926
    .line 927
    move-result-object p0

    .line 928
    return-object p0

    .line 929
    :pswitch_10
    iget-object p0, p0, Lcth;->a:Ljava/lang/Object;

    .line 930
    .line 931
    check-cast p0, Lcsv;

    .line 932
    .line 933
    invoke-virtual {p0}, Lcsv;->c()Ljava/lang/Class;

    .line 934
    .line 935
    .line 936
    move-result-object p0

    .line 937
    new-array v0, v9, [Ljava/lang/Class;

    .line 938
    .line 939
    const-class v1, Ljava/util/Set;

    .line 940
    .line 941
    aput-object v1, v0, v10

    .line 942
    .line 943
    const-string v1, "setEmbeddingRules"

    .line 944
    .line 945
    invoke-virtual {p0, v1, v0}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 946
    .line 947
    .line 948
    move-result-object p0

    .line 949
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 950
    .line 951
    .line 952
    invoke-static {p0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 953
    .line 954
    .line 955
    move-result p0

    .line 956
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 957
    .line 958
    .line 959
    move-result-object p0

    .line 960
    goto :goto_1

    .line 961
    :pswitch_11
    iget-object p0, p0, Lcth;->a:Ljava/lang/Object;

    .line 962
    .line 963
    check-cast p0, Lcsv;

    .line 964
    .line 965
    invoke-virtual {p0}, Lcsv;->c()Ljava/lang/Class;

    .line 966
    .line 967
    .line 968
    move-result-object p0

    .line 969
    invoke-static {}, Lbv$$ExternalSyntheticApiModelOutline0;->m$3()Ljava/lang/Class;

    .line 970
    .line 971
    .line 972
    move-result-object v0

    .line 973
    new-array v1, v9, [Ljava/lang/Class;

    .line 974
    .line 975
    aput-object v0, v1, v10

    .line 976
    .line 977
    invoke-virtual {p0, v4, v1}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 978
    .line 979
    .line 980
    move-result-object p0

    .line 981
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 982
    .line 983
    .line 984
    invoke-static {p0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 985
    .line 986
    .line 987
    move-result p0

    .line 988
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 989
    .line 990
    .line 991
    move-result-object p0

    .line 992
    goto :goto_1

    .line 993
    :pswitch_12
    iget-object p0, p0, Lcth;->a:Ljava/lang/Object;

    .line 994
    .line 995
    check-cast p0, Lcsv;

    .line 996
    .line 997
    invoke-virtual {p0}, Lcsv;->c()Ljava/lang/Class;

    .line 998
    .line 999
    .line 1000
    move-result-object p0

    .line 1001
    new-array v0, v9, [Ljava/lang/Class;

    .line 1002
    .line 1003
    aput-object v5, v0, v10

    .line 1004
    .line 1005
    const-string v1, "isActivityEmbedded"

    .line 1006
    .line 1007
    invoke-virtual {p0, v1, v0}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 1008
    .line 1009
    .line 1010
    move-result-object p0

    .line 1011
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 1012
    .line 1013
    .line 1014
    invoke-static {p0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 1015
    .line 1016
    .line 1017
    move-result v0

    .line 1018
    if-eqz v0, :cond_14

    .line 1019
    .line 1020
    sget-object v0, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 1021
    .line 1022
    invoke-static {p0, v0}, Lfhf;->aO(Ljava/lang/reflect/Method;Ljava/lang/Class;)Z

    .line 1023
    .line 1024
    .line 1025
    move-result p0

    .line 1026
    if-nez p0, :cond_15

    .line 1027
    .line 1028
    :cond_14
    move v9, v10

    .line 1029
    :cond_15
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1030
    .line 1031
    .line 1032
    move-result-object p0

    .line 1033
    goto :goto_1

    .line 1034
    :pswitch_13
    iget-object p0, p0, Lcth;->a:Ljava/lang/Object;

    .line 1035
    .line 1036
    check-cast p0, Lcsv;

    .line 1037
    .line 1038
    iget-object v0, p0, Lcsv;->d:Ljava/lang/Object;

    .line 1039
    .line 1040
    check-cast v0, Lcrm;

    .line 1041
    .line 1042
    invoke-virtual {v0}, Lcrm;->a()Ljava/lang/Class;

    .line 1043
    .line 1044
    .line 1045
    move-result-object v0

    .line 1046
    if-eqz v0, :cond_16

    .line 1047
    .line 1048
    invoke-virtual {p0}, Lcsv;->c()Ljava/lang/Class;

    .line 1049
    .line 1050
    .line 1051
    move-result-object p0

    .line 1052
    new-array v1, v9, [Ljava/lang/Class;

    .line 1053
    .line 1054
    aput-object v0, v1, v10

    .line 1055
    .line 1056
    invoke-virtual {p0, v4, v1}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 1057
    .line 1058
    .line 1059
    move-result-object p0

    .line 1060
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 1061
    .line 1062
    .line 1063
    invoke-static {p0}, Lfhf;->aR(Ljava/lang/reflect/Method;)Z

    .line 1064
    .line 1065
    .line 1066
    move-result v10

    .line 1067
    :cond_16
    invoke-static {v10}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1068
    .line 1069
    .line 1070
    move-result-object p0

    .line 1071
    goto :goto_1

    .line 1072
    :cond_17
    :goto_0
    const-string p0, "backgroundColor="

    .line 1073
    .line 1074
    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1075
    .line 1076
    .line 1077
    move-result-object v0

    .line 1078
    invoke-virtual {p0, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1079
    .line 1080
    .line 1081
    move-result-object p0

    .line 1082
    :goto_1
    return-object p0

    .line 1083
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
