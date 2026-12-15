.class public final synthetic Ltc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ltc;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ltc;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 4

    .line 1
    iget v0, p0, Ltc;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x0

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    check-cast p1, Labn;

    .line 10
    .line 11
    const-string v0, "activeCamera"

    .line 12
    .line 13
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    new-instance v0, Lafo;

    .line 17
    .line 18
    invoke-direct {v0, p1}, Lafo;-><init>(Labn;)V

    .line 19
    .line 20
    .line 21
    iget-object p0, p0, Ltc;->a:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p0, Laee;

    .line 24
    .line 25
    iget-object p0, p0, Laee;->c:Lagb;

    .line 26
    .line 27
    invoke-virtual {p0, v0}, Lagb;->h(Ljava/lang/Object;)Z

    .line 28
    .line 29
    .line 30
    sget-object p0, Lactx;->a:Lactx;

    .line 31
    .line 32
    return-object p0

    .line 33
    :pswitch_0
    check-cast p1, Lactx;

    .line 34
    .line 35
    const-string v0, "<unused var>"

    .line 36
    .line 37
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    iget-object p0, p0, Ltc;->a:Ljava/lang/Object;

    .line 41
    .line 42
    move-object p1, p0

    .line 43
    check-cast p1, Lacv;

    .line 44
    .line 45
    iget-object p1, p1, Lacv;->c:Ljava/lang/Object;

    .line 46
    .line 47
    monitor-enter p1

    .line 48
    :try_start_0
    check-cast p0, Lacv;

    .line 49
    .line 50
    iget-boolean p0, p0, Lacv;->d:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 51
    .line 52
    monitor-exit p1

    .line 53
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    return-object p0

    .line 58
    :catchall_0
    move-exception p0

    .line 59
    monitor-exit p1

    .line 60
    throw p0

    .line 61
    :pswitch_1
    check-cast p1, Ljava/lang/Throwable;

    .line 62
    .line 63
    iget-object p0, p0, Ltc;->a:Ljava/lang/Object;

    .line 64
    .line 65
    move-object p1, p0

    .line 66
    check-cast p1, Lacv;

    .line 67
    .line 68
    iget-object v0, p1, Lacv;->c:Ljava/lang/Object;

    .line 69
    .line 70
    monitor-enter v0

    .line 71
    :try_start_1
    sget-object v1, Lyp;->a:Lyp;

    .line 72
    .line 73
    move-object v3, p0

    .line 74
    check-cast v3, Lacv;

    .line 75
    .line 76
    iput-object v1, v3, Lacv;->l:Ljz;

    .line 77
    .line 78
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 79
    .line 80
    .line 81
    monitor-exit v0

    .line 82
    iget-object v0, p1, Lacv;->k:Laalt;

    .line 83
    .line 84
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    iget-object v1, v0, Laalt;->a:Ljava/lang/Object;

    .line 88
    .line 89
    monitor-enter v1

    .line 90
    :try_start_2
    iget-object v0, v0, Laalt;->c:Ljava/lang/Object;

    .line 91
    .line 92
    invoke-interface {v0, p0}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 93
    .line 94
    .line 95
    monitor-exit v1

    .line 96
    iget-object p0, p1, Lacv;->i:Ladby;

    .line 97
    .line 98
    sget-object v0, Lactx;->a:Lactx;

    .line 99
    .line 100
    invoke-virtual {p0, v0}, Ladef;->S(Ljava/lang/Object;)Z

    .line 101
    .line 102
    .line 103
    iget-object p0, p1, Lacv;->b:Ladci;

    .line 104
    .line 105
    invoke-static {p0, v2}, Ladcl;->i(Ladci;Ljava/util/concurrent/CancellationException;)V

    .line 106
    .line 107
    .line 108
    move-object p0, v0

    .line 109
    return-object p0

    .line 110
    :catchall_1
    move-exception p0

    .line 111
    monitor-exit v1

    .line 112
    throw p0

    .line 113
    :catchall_2
    move-exception p0

    .line 114
    monitor-exit v0

    .line 115
    throw p0

    .line 116
    :pswitch_2
    invoke-static {p1}, Lpz$$ExternalSyntheticApiModelOutline6;->m(Ljava/lang/Object;)Landroid/hardware/camera2/CameraExtensionSession;

    .line 117
    .line 118
    .line 119
    move-result-object p1

    .line 120
    sget v0, Labt;->b:I

    .line 121
    .line 122
    const-string v0, "it"

    .line 123
    .line 124
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 125
    .line 126
    .line 127
    iget-object p0, p0, Ltc;->a:Ljava/lang/Object;

    .line 128
    .line 129
    check-cast p0, Labu;

    .line 130
    .line 131
    iget-object p0, p0, Labu;->b:Ladbf;

    .line 132
    .line 133
    invoke-virtual {p0}, Ladbf;->c()J

    .line 134
    .line 135
    .line 136
    move-result-wide p0

    .line 137
    invoke-static {p0, p1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 138
    .line 139
    .line 140
    move-result-object p0

    .line 141
    return-object p0

    .line 142
    :pswitch_3
    invoke-static {p1}, Lpz$$ExternalSyntheticApiModelOutline6;->m(Ljava/lang/Object;)Landroid/hardware/camera2/CameraExtensionSession;

    .line 143
    .line 144
    .line 145
    move-result-object p1

    .line 146
    sget v0, Labr;->b:I

    .line 147
    .line 148
    const-string v0, "it"

    .line 149
    .line 150
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    iget-object p0, p0, Ltc;->a:Ljava/lang/Object;

    .line 154
    .line 155
    check-cast p0, Labu;

    .line 156
    .line 157
    iget-object p0, p0, Labu;->b:Ladbf;

    .line 158
    .line 159
    invoke-virtual {p0}, Ladbf;->c()J

    .line 160
    .line 161
    .line 162
    move-result-wide p0

    .line 163
    invoke-static {p0, p1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 164
    .line 165
    .line 166
    move-result-object p0

    .line 167
    return-object p0

    .line 168
    :pswitch_4
    check-cast p1, Ljava/lang/Throwable;

    .line 169
    .line 170
    iget-object p0, p0, Ltc;->a:Ljava/lang/Object;

    .line 171
    .line 172
    sget-object p1, Lactx;->a:Lactx;

    .line 173
    .line 174
    check-cast p0, Ladef;

    .line 175
    .line 176
    invoke-virtual {p0, p1}, Ladef;->S(Ljava/lang/Object;)Z

    .line 177
    .line 178
    .line 179
    goto/16 :goto_1

    .line 180
    .line 181
    :pswitch_5
    check-cast p1, Ljava/lang/Throwable;

    .line 182
    .line 183
    iget-object p0, p0, Ltc;->a:Ljava/lang/Object;

    .line 184
    .line 185
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 186
    .line 187
    .line 188
    move-result-object p0

    .line 189
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 190
    .line 191
    .line 192
    move-result p1

    .line 193
    if-eqz p1, :cond_0

    .line 194
    .line 195
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 196
    .line 197
    .line 198
    move-result-object p1

    .line 199
    check-cast p1, Lard;

    .line 200
    .line 201
    invoke-virtual {p1}, Lard;->e()V

    .line 202
    .line 203
    .line 204
    goto :goto_0

    .line 205
    :cond_0
    sget-object p0, Lactx;->a:Lactx;

    .line 206
    .line 207
    return-object p0

    .line 208
    :pswitch_6
    check-cast p1, Lzb;

    .line 209
    .line 210
    const-string v0, "config"

    .line 211
    .line 212
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 213
    .line 214
    .line 215
    iget-object p0, p0, Ltc;->a:Ljava/lang/Object;

    .line 216
    .line 217
    check-cast p0, Lxl;

    .line 218
    .line 219
    iget-object p0, p0, Lxl;->q:Lzq;

    .line 220
    .line 221
    invoke-virtual {p0, p1}, Lzq;->d(Lzb;)Lahd;

    .line 222
    .line 223
    .line 224
    move-result-object p0

    .line 225
    return-object p0

    .line 226
    :pswitch_7
    check-cast p1, Ljava/lang/Throwable;

    .line 227
    .line 228
    sget-object v0, Lxg;->j:Ladby;

    .line 229
    .line 230
    if-eqz p1, :cond_1

    .line 231
    .line 232
    iget-object p0, p0, Ltc;->a:Ljava/lang/Object;

    .line 233
    .line 234
    check-cast p0, Ladby;

    .line 235
    .line 236
    invoke-static {p0, p1}, Ljz;->E(Ladby;Ljava/lang/Throwable;)V

    .line 237
    .line 238
    .line 239
    :cond_1
    sget-object p0, Lactx;->a:Lactx;

    .line 240
    .line 241
    return-object p0

    .line 242
    :pswitch_8
    check-cast p1, Ljava/lang/Throwable;

    .line 243
    .line 244
    iget-object p0, p0, Ltc;->a:Ljava/lang/Object;

    .line 245
    .line 246
    sget-object p1, Lactx;->a:Lactx;

    .line 247
    .line 248
    check-cast p0, Ladef;

    .line 249
    .line 250
    invoke-virtual {p0, p1}, Ladef;->S(Ljava/lang/Object;)Z

    .line 251
    .line 252
    .line 253
    goto :goto_1

    .line 254
    :pswitch_9
    check-cast p1, Ljava/lang/Throwable;

    .line 255
    .line 256
    iget-object p0, p0, Ltc;->a:Ljava/lang/Object;

    .line 257
    .line 258
    check-cast p0, Lwn;

    .line 259
    .line 260
    iput-object v2, p0, Lwn;->b:Ladby;

    .line 261
    .line 262
    sget-object p0, Lactx;->a:Lactx;

    .line 263
    .line 264
    return-object p0

    .line 265
    :pswitch_a
    check-cast p1, Ljava/lang/Throwable;

    .line 266
    .line 267
    iget-object p0, p0, Ltc;->a:Ljava/lang/Object;

    .line 268
    .line 269
    sget-object p1, Lactx;->a:Lactx;

    .line 270
    .line 271
    check-cast p0, Ladef;

    .line 272
    .line 273
    invoke-virtual {p0, p1}, Ladef;->S(Ljava/lang/Object;)Z

    .line 274
    .line 275
    .line 276
    goto :goto_1

    .line 277
    :pswitch_b
    check-cast p1, Ljava/lang/Throwable;

    .line 278
    .line 279
    iget-object p0, p0, Ltc;->a:Ljava/lang/Object;

    .line 280
    .line 281
    check-cast p0, Ladef;

    .line 282
    .line 283
    invoke-virtual {p0, v2}, Ladef;->S(Ljava/lang/Object;)Z

    .line 284
    .line 285
    .line 286
    sget-object p0, Lactx;->a:Lactx;

    .line 287
    .line 288
    return-object p0

    .line 289
    :pswitch_c
    check-cast p1, Ljava/lang/Throwable;

    .line 290
    .line 291
    iget-object p0, p0, Ltc;->a:Ljava/lang/Object;

    .line 292
    .line 293
    sget-object p1, Lactx;->a:Lactx;

    .line 294
    .line 295
    check-cast p0, Ladef;

    .line 296
    .line 297
    invoke-virtual {p0, p1}, Ladef;->S(Ljava/lang/Object;)Z

    .line 298
    .line 299
    .line 300
    :goto_1
    move-object p0, p1

    .line 301
    return-object p0

    .line 302
    :pswitch_d
    check-cast p1, Lefl;

    .line 303
    .line 304
    iget-object p0, p0, Ltc;->a:Ljava/lang/Object;

    .line 305
    .line 306
    check-cast p0, Ljava/lang/String;

    .line 307
    .line 308
    invoke-static {p0, p1}, La;->bT(Ljava/lang/String;Lefl;)Z

    .line 309
    .line 310
    .line 311
    move-result p0

    .line 312
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 313
    .line 314
    .line 315
    move-result-object p0

    .line 316
    return-object p0

    .line 317
    :pswitch_e
    check-cast p1, Lefl;

    .line 318
    .line 319
    const-string v0, "it"

    .line 320
    .line 321
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 322
    .line 323
    .line 324
    iget-object v0, p1, Lefl;->c:Ljava/lang/Object;

    .line 325
    .line 326
    iget-object p0, p0, Ltc;->a:Ljava/lang/Object;

    .line 327
    .line 328
    check-cast p0, Lefl;

    .line 329
    .line 330
    iget-object p0, p0, Lefl;->c:Ljava/lang/Object;

    .line 331
    .line 332
    if-nez v0, :cond_2

    .line 333
    .line 334
    if-nez p0, :cond_3

    .line 335
    .line 336
    goto :goto_2

    .line 337
    :cond_2
    if-eqz p0, :cond_3

    .line 338
    .line 339
    invoke-static {v0, p0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 340
    .line 341
    .line 342
    move-result p0

    .line 343
    if-eqz p0, :cond_3

    .line 344
    .line 345
    :goto_2
    iget-boolean p0, p1, Lefl;->a:Z

    .line 346
    .line 347
    if-nez p0, :cond_4

    .line 348
    .line 349
    :cond_3
    move v1, v3

    .line 350
    :cond_4
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 351
    .line 352
    .line 353
    move-result-object p0

    .line 354
    return-object p0

    .line 355
    :pswitch_f
    check-cast p1, Lefl;

    .line 356
    .line 357
    iget-object p0, p0, Ltc;->a:Ljava/lang/Object;

    .line 358
    .line 359
    sget v0, Ltd;->b:I

    .line 360
    .line 361
    check-cast p0, Ljava/lang/String;

    .line 362
    .line 363
    invoke-static {p0, p1}, La;->bT(Ljava/lang/String;Lefl;)Z

    .line 364
    .line 365
    .line 366
    move-result p0

    .line 367
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 368
    .line 369
    .line 370
    move-result-object p0

    .line 371
    return-object p0

    .line 372
    :pswitch_10
    check-cast p1, Lefl;

    .line 373
    .line 374
    sget v0, Ltd;->b:I

    .line 375
    .line 376
    const-string v0, "it"

    .line 377
    .line 378
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 379
    .line 380
    .line 381
    iget-object p1, p1, Lefl;->c:Ljava/lang/Object;

    .line 382
    .line 383
    iget-object p0, p0, Ltc;->a:Ljava/lang/Object;

    .line 384
    .line 385
    if-nez p1, :cond_5

    .line 386
    .line 387
    if-nez p0, :cond_6

    .line 388
    .line 389
    goto :goto_3

    .line 390
    :cond_5
    if-nez p0, :cond_7

    .line 391
    .line 392
    :cond_6
    move v1, v3

    .line 393
    goto :goto_3

    .line 394
    :cond_7
    invoke-static {p1, p0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 395
    .line 396
    .line 397
    move-result v1

    .line 398
    :goto_3
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 399
    .line 400
    .line 401
    move-result-object p0

    .line 402
    goto :goto_7

    .line 403
    :pswitch_11
    check-cast p1, Ltf;

    .line 404
    .line 405
    sget v0, Ltd;->b:I

    .line 406
    .line 407
    const-string v0, "it"

    .line 408
    .line 409
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 410
    .line 411
    .line 412
    iget-object v0, p1, Ltf;->a:Ljava/lang/String;

    .line 413
    .line 414
    iget-object p0, p0, Ltc;->a:Ljava/lang/Object;

    .line 415
    .line 416
    if-nez v0, :cond_8

    .line 417
    .line 418
    if-nez p0, :cond_9

    .line 419
    .line 420
    goto :goto_4

    .line 421
    :cond_8
    if-eqz p0, :cond_9

    .line 422
    .line 423
    invoke-static {v0, p0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 424
    .line 425
    .line 426
    move-result p0

    .line 427
    if-eqz p0, :cond_9

    .line 428
    .line 429
    :goto_4
    iget-boolean p0, p1, Ltf;->e:Z

    .line 430
    .line 431
    if-nez p0, :cond_a

    .line 432
    .line 433
    :cond_9
    move v1, v3

    .line 434
    :cond_a
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 435
    .line 436
    .line 437
    move-result-object p0

    .line 438
    goto :goto_7

    .line 439
    :pswitch_12
    check-cast p1, Ljava/lang/Throwable;

    .line 440
    .line 441
    iget-object p0, p0, Ltc;->a:Ljava/lang/Object;

    .line 442
    .line 443
    if-eqz p1, :cond_c

    .line 444
    .line 445
    instance-of v0, p1, Ljava/util/concurrent/CancellationException;

    .line 446
    .line 447
    if-eqz v0, :cond_b

    .line 448
    .line 449
    check-cast p0, Lbdi;

    .line 450
    .line 451
    invoke-virtual {p0}, Lbdi;->c()Z

    .line 452
    .line 453
    .line 454
    goto :goto_5

    .line 455
    :cond_b
    check-cast p0, Lbdi;

    .line 456
    .line 457
    invoke-virtual {p0, p1}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 458
    .line 459
    .line 460
    goto :goto_5

    .line 461
    :cond_c
    check-cast p0, Lbdi;

    .line 462
    .line 463
    invoke-virtual {p0, v2}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 464
    .line 465
    .line 466
    :goto_5
    sget-object p0, Lactx;->a:Lactx;

    .line 467
    .line 468
    goto :goto_7

    .line 469
    :pswitch_13
    check-cast p1, Ljava/util/Map$Entry;

    .line 470
    .line 471
    sget v0, Ltd;->b:I

    .line 472
    .line 473
    const-string v0, "<destruct>"

    .line 474
    .line 475
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 476
    .line 477
    .line 478
    invoke-interface {p1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 479
    .line 480
    .line 481
    move-result-object p1

    .line 482
    check-cast p1, Ltf;

    .line 483
    .line 484
    iget-object v0, p1, Ltf;->a:Ljava/lang/String;

    .line 485
    .line 486
    iget-object p0, p0, Ltc;->a:Ljava/lang/Object;

    .line 487
    .line 488
    if-nez v0, :cond_d

    .line 489
    .line 490
    if-nez p0, :cond_e

    .line 491
    .line 492
    goto :goto_6

    .line 493
    :cond_d
    if-eqz p0, :cond_e

    .line 494
    .line 495
    invoke-static {v0, p0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 496
    .line 497
    .line 498
    move-result p0

    .line 499
    if-eqz p0, :cond_e

    .line 500
    .line 501
    :goto_6
    iget-boolean p0, p1, Ltf;->e:Z

    .line 502
    .line 503
    if-nez p0, :cond_f

    .line 504
    .line 505
    :cond_e
    move v1, v3

    .line 506
    :cond_f
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 507
    .line 508
    .line 509
    move-result-object p0

    .line 510
    :goto_7
    return-object p0

    .line 511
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
