.class public final synthetic Lsu;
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
    iput p2, p0, Lsu;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lsu;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 5

    .line 1
    iget v0, p0, Lsu;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lsu;->a:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p0, Lacz;

    .line 11
    .line 12
    invoke-static {p0}, Lacz;->p(Lacz;)Ljava/util/Set;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    return-object v1

    .line 17
    :pswitch_0
    iget-object p0, p0, Lsu;->a:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p0, Lacz;

    .line 20
    .line 21
    invoke-static {p0}, Lacz;->n(Lacz;)Ljava/util/Set;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    return-object v1

    .line 26
    :pswitch_1
    iget-object p0, p0, Lsu;->a:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast p0, Lacz;

    .line 29
    .line 30
    invoke-static {p0}, Lacz;->j(Lacz;)Ljava/util/Set;

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    return-object v1

    .line 35
    :pswitch_2
    iget-object p0, p0, Lsu;->a:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast p0, Lacz;

    .line 38
    .line 39
    invoke-static {p0}, Lacz;->s(Lacz;)Ljava/util/Set;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    return-object v1

    .line 44
    :pswitch_3
    iget-object p0, p0, Lsu;->a:Ljava/lang/Object;

    .line 45
    .line 46
    check-cast p0, Lxx;

    .line 47
    .line 48
    invoke-virtual {p0}, Lxx;->f()Lagb;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    iget-object p0, p0, Lagb;->e:Ljava/lang/Object;

    .line 53
    .line 54
    check-cast p0, Lrk;

    .line 55
    .line 56
    iget-object p0, p0, Lrk;->a:Landroid/hardware/camera2/params/StreamConfigurationMap;

    .line 57
    .line 58
    if-eqz p0, :cond_0

    .line 59
    .line 60
    invoke-virtual {p0}, Landroid/hardware/camera2/params/StreamConfigurationMap;->getHighSpeedVideoSizes()[Landroid/util/Size;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    :cond_0
    if-eqz v1, :cond_1

    .line 65
    .line 66
    invoke-static {v1}, Lacsp;->s([Ljava/lang/Object;)Ljava/util/List;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    if-nez v1, :cond_b

    .line 71
    .line 72
    :cond_1
    sget-object v1, Lacuo;->a:Lacuo;

    .line 73
    .line 74
    return-object v1

    .line 75
    :pswitch_4
    sget-object v0, Landroid/hardware/camera2/CameraCharacteristics;->SCALER_STREAM_CONFIGURATION_MAP:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 76
    .line 77
    const-string v1, "SCALER_STREAM_CONFIGURATION_MAP"

    .line 78
    .line 79
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    iget-object p0, p0, Lsu;->a:Ljava/lang/Object;

    .line 83
    .line 84
    check-cast p0, Lxx;

    .line 85
    .line 86
    iget-object p0, p0, Lxx;->b:Lzk;

    .line 87
    .line 88
    invoke-interface {p0, v0}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    check-cast v0, Landroid/hardware/camera2/params/StreamConfigurationMap;

    .line 93
    .line 94
    if-eqz v0, :cond_2

    .line 95
    .line 96
    new-instance v1, Lagb;

    .line 97
    .line 98
    invoke-direct {v1, v0, p0}, Lagb;-><init>(Landroid/hardware/camera2/params/StreamConfigurationMap;Lzk;)V

    .line 99
    .line 100
    .line 101
    return-object v1

    .line 102
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 103
    .line 104
    const-string v0, "Cannot retrieve SCALER_STREAM_CONFIGURATION_MAP"

    .line 105
    .line 106
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    throw p0

    .line 110
    :pswitch_5
    iget-object p0, p0, Lsu;->a:Ljava/lang/Object;

    .line 111
    .line 112
    check-cast p0, Lxx;

    .line 113
    .line 114
    invoke-virtual {p0}, Lxx;->b()Ljava/util/List;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    invoke-interface {p0}, Ljava/util/Collection;->isEmpty()Z

    .line 119
    .line 120
    .line 121
    move-result v0

    .line 122
    if-ne v2, v0, :cond_3

    .line 123
    .line 124
    move-object p0, v1

    .line 125
    :cond_3
    if-eqz p0, :cond_b

    .line 126
    .line 127
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 128
    .line 129
    .line 130
    move-result-object p0

    .line 131
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 132
    .line 133
    .line 134
    move-result v0

    .line 135
    if-eqz v0, :cond_6

    .line 136
    .line 137
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 138
    .line 139
    .line 140
    move-result-object v0

    .line 141
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 142
    .line 143
    .line 144
    move-result v1

    .line 145
    if-eqz v1, :cond_5

    .line 146
    .line 147
    move-object v1, v0

    .line 148
    check-cast v1, Landroid/util/Size;

    .line 149
    .line 150
    invoke-static {v1}, Lavx;->a(Landroid/util/Size;)I

    .line 151
    .line 152
    .line 153
    move-result v1

    .line 154
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    move-result-object v2

    .line 158
    move-object v3, v2

    .line 159
    check-cast v3, Landroid/util/Size;

    .line 160
    .line 161
    invoke-static {v3}, Lavx;->a(Landroid/util/Size;)I

    .line 162
    .line 163
    .line 164
    move-result v3

    .line 165
    if-ge v1, v3, :cond_4

    .line 166
    .line 167
    move-object v0, v2

    .line 168
    move v1, v3

    .line 169
    :cond_4
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 170
    .line 171
    .line 172
    move-result v2

    .line 173
    if-eqz v2, :cond_5

    .line 174
    .line 175
    goto :goto_0

    .line 176
    :cond_5
    move-object v1, v0

    .line 177
    check-cast v1, Landroid/util/Size;

    .line 178
    .line 179
    return-object v1

    .line 180
    :cond_6
    new-instance p0, Ljava/util/NoSuchElementException;

    .line 181
    .line 182
    invoke-direct {p0}, Ljava/util/NoSuchElementException;-><init>()V

    .line 183
    .line 184
    .line 185
    throw p0

    .line 186
    :pswitch_6
    sget-object v0, Landroid/hardware/camera2/CameraCharacteristics;->REQUEST_AVAILABLE_CAPABILITIES:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 187
    .line 188
    const-string v1, "REQUEST_AVAILABLE_CAPABILITIES"

    .line 189
    .line 190
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 191
    .line 192
    .line 193
    iget-object p0, p0, Lsu;->a:Ljava/lang/Object;

    .line 194
    .line 195
    check-cast p0, Lxx;

    .line 196
    .line 197
    iget-object p0, p0, Lxx;->b:Lzk;

    .line 198
    .line 199
    invoke-interface {p0, v0}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 200
    .line 201
    .line 202
    move-result-object p0

    .line 203
    check-cast p0, [I

    .line 204
    .line 205
    const/4 v0, 0x0

    .line 206
    if-eqz p0, :cond_7

    .line 207
    .line 208
    move v1, v0

    .line 209
    :goto_1
    array-length v3, p0

    .line 210
    if-ge v1, v3, :cond_7

    .line 211
    .line 212
    aget v3, p0, v1

    .line 213
    .line 214
    const/16 v4, 0x9

    .line 215
    .line 216
    if-eq v3, v4, :cond_8

    .line 217
    .line 218
    add-int/lit8 v1, v1, 0x1

    .line 219
    .line 220
    goto :goto_1

    .line 221
    :cond_7
    move v2, v0

    .line 222
    :cond_8
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 223
    .line 224
    .line 225
    move-result-object v1

    .line 226
    return-object v1

    .line 227
    :pswitch_7
    iget-object p0, p0, Lsu;->a:Ljava/lang/Object;

    .line 228
    .line 229
    new-instance v1, Lcdr;

    .line 230
    .line 231
    check-cast p0, Lxv;

    .line 232
    .line 233
    invoke-virtual {p0}, Lxv;->c()Lqt;

    .line 234
    .line 235
    .line 236
    move-result-object p0

    .line 237
    invoke-direct {v1, p0}, Lcdo;-><init>(Ljava/lang/Object;)V

    .line 238
    .line 239
    .line 240
    return-object v1

    .line 241
    :pswitch_8
    iget-object p0, p0, Lsu;->a:Ljava/lang/Object;

    .line 242
    .line 243
    check-cast p0, Lxv;

    .line 244
    .line 245
    iget v0, p0, Lxv;->b:F

    .line 246
    .line 247
    iget p0, p0, Lxv;->a:F

    .line 248
    .line 249
    new-instance v1, Lqt;

    .line 250
    .line 251
    const/high16 v2, 0x3f800000    # 1.0f

    .line 252
    .line 253
    invoke-direct {v1, v2, p0, v0, v2}, Lqt;-><init>(FFFF)V

    .line 254
    .line 255
    .line 256
    return-object v1

    .line 257
    :pswitch_9
    iget-object p0, p0, Lsu;->a:Ljava/lang/Object;

    .line 258
    .line 259
    check-cast p0, Lxg;

    .line 260
    .line 261
    iget-object p0, p0, Lxg;->c:Lactd;

    .line 262
    .line 263
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 264
    .line 265
    .line 266
    move-result-object p0

    .line 267
    move-object v1, p0

    .line 268
    check-cast v1, Lxk;

    .line 269
    .line 270
    return-object v1

    .line 271
    :pswitch_a
    iget-object p0, p0, Lsu;->a:Ljava/lang/Object;

    .line 272
    .line 273
    check-cast p0, Lxg;

    .line 274
    .line 275
    iget-object p0, p0, Lxg;->e:Lactd;

    .line 276
    .line 277
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 278
    .line 279
    .line 280
    move-result-object p0

    .line 281
    move-object v1, p0

    .line 282
    check-cast v1, Lxq;

    .line 283
    .line 284
    return-object v1

    .line 285
    :pswitch_b
    iget-object p0, p0, Lsu;->a:Ljava/lang/Object;

    .line 286
    .line 287
    check-cast p0, Lxg;

    .line 288
    .line 289
    iget-object p0, p0, Lxg;->b:Lactd;

    .line 290
    .line 291
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 292
    .line 293
    .line 294
    move-result-object p0

    .line 295
    move-object v1, p0

    .line 296
    check-cast v1, Lwb;

    .line 297
    .line 298
    return-object v1

    .line 299
    :pswitch_c
    iget-object p0, p0, Lsu;->a:Ljava/lang/Object;

    .line 300
    .line 301
    check-cast p0, Lxg;

    .line 302
    .line 303
    iget-object p0, p0, Lxg;->a:Lactd;

    .line 304
    .line 305
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 306
    .line 307
    .line 308
    move-result-object p0

    .line 309
    move-object v1, p0

    .line 310
    check-cast v1, Lti;

    .line 311
    .line 312
    return-object v1

    .line 313
    :pswitch_d
    iget-object p0, p0, Lsu;->a:Ljava/lang/Object;

    .line 314
    .line 315
    check-cast p0, Lwr;

    .line 316
    .line 317
    iget-object p0, p0, Lwr;->f:Lactd;

    .line 318
    .line 319
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 320
    .line 321
    .line 322
    move-result-object p0

    .line 323
    move-object v1, p0

    .line 324
    check-cast v1, Lti;

    .line 325
    .line 326
    return-object v1

    .line 327
    :pswitch_e
    iget-object p0, p0, Lsu;->a:Ljava/lang/Object;

    .line 328
    .line 329
    check-cast p0, Lwr;

    .line 330
    .line 331
    iget-object p0, p0, Lwr;->e:Lactd;

    .line 332
    .line 333
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 334
    .line 335
    .line 336
    move-result-object p0

    .line 337
    move-object v1, p0

    .line 338
    check-cast v1, Lql;

    .line 339
    .line 340
    return-object v1

    .line 341
    :pswitch_f
    iget-object p0, p0, Lsu;->a:Ljava/lang/Object;

    .line 342
    .line 343
    check-cast p0, Lwr;

    .line 344
    .line 345
    iget-object p0, p0, Lwr;->d:Lactd;

    .line 346
    .line 347
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 348
    .line 349
    .line 350
    move-result-object p0

    .line 351
    move-object v1, p0

    .line 352
    check-cast v1, Lxq;

    .line 353
    .line 354
    goto :goto_3

    .line 355
    :pswitch_10
    iget-object p0, p0, Lsu;->a:Ljava/lang/Object;

    .line 356
    .line 357
    check-cast p0, Luj;

    .line 358
    .line 359
    iget-object p0, p0, Luj;->c:Lactd;

    .line 360
    .line 361
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 362
    .line 363
    .line 364
    move-result-object p0

    .line 365
    move-object v1, p0

    .line 366
    check-cast v1, Lxk;

    .line 367
    .line 368
    goto :goto_3

    .line 369
    :pswitch_11
    iget-object p0, p0, Lsu;->a:Ljava/lang/Object;

    .line 370
    .line 371
    check-cast p0, Luj;

    .line 372
    .line 373
    iget-object p0, p0, Luj;->b:Lth;

    .line 374
    .line 375
    invoke-static {p0}, La;->bR(Lth;)Z

    .line 376
    .line 377
    .line 378
    move-result p0

    .line 379
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 380
    .line 381
    .line 382
    move-result-object v1

    .line 383
    goto :goto_3

    .line 384
    :pswitch_12
    iget-object p0, p0, Lsu;->a:Ljava/lang/Object;

    .line 385
    .line 386
    check-cast p0, Lsw;

    .line 387
    .line 388
    iget-object p0, p0, Lsw;->a:Lactd;

    .line 389
    .line 390
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 391
    .line 392
    .line 393
    move-result-object v1

    .line 394
    goto :goto_3

    .line 395
    :pswitch_13
    new-instance v0, Ljava/util/LinkedHashMap;

    .line 396
    .line 397
    invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

    .line 398
    .line 399
    .line 400
    iget-object p0, p0, Lsu;->a:Ljava/lang/Object;

    .line 401
    .line 402
    check-cast p0, Lsw;

    .line 403
    .line 404
    iget-object v1, p0, Lsw;->c:Lactd;

    .line 405
    .line 406
    invoke-interface {v1}, Lactd;->get()Ljava/lang/Object;

    .line 407
    .line 408
    .line 409
    move-result-object v1

    .line 410
    const-string v2, "get(...)"

    .line 411
    .line 412
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 413
    .line 414
    .line 415
    invoke-interface {v1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 416
    .line 417
    .line 418
    move-result-object v1

    .line 419
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 420
    .line 421
    .line 422
    move-result-object v1

    .line 423
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 424
    .line 425
    .line 426
    move-result v2

    .line 427
    if-eqz v2, :cond_a

    .line 428
    .line 429
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 430
    .line 431
    .line 432
    move-result-object v2

    .line 433
    check-cast v2, Ljava/util/Map$Entry;

    .line 434
    .line 435
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 436
    .line 437
    .line 438
    move-result-object v3

    .line 439
    check-cast v3, Lzs;

    .line 440
    .line 441
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 442
    .line 443
    .line 444
    move-result-object v2

    .line 445
    check-cast v2, Lard;

    .line 446
    .line 447
    invoke-virtual {p0}, Lsw;->d()Lahd;

    .line 448
    .line 449
    .line 450
    move-result-object v4

    .line 451
    iget-object v4, v4, Lahd;->b:Laih;

    .line 452
    .line 453
    invoke-interface {v4, v3}, Labl;->a(Lzs;)Lzt;

    .line 454
    .line 455
    .line 456
    move-result-object v3

    .line 457
    if-eqz v3, :cond_9

    .line 458
    .line 459
    new-instance v4, Labm;

    .line 460
    .line 461
    iget v3, v3, Lzt;->a:I

    .line 462
    .line 463
    invoke-direct {v4, v3}, Labm;-><init>(I)V

    .line 464
    .line 465
    .line 466
    invoke-interface {v0, v2, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 467
    .line 468
    .line 469
    :cond_9
    goto :goto_2

    .line 470
    :cond_a
    invoke-static {v0}, Lzws;->af(Ljava/util/Map;)Ljava/util/Map;

    .line 471
    .line 472
    .line 473
    move-result-object v1

    .line 474
    :cond_b
    :goto_3
    return-object v1

    .line 475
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
