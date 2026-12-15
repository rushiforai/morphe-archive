.class public final synthetic Lqda;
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
    iput p2, p0, Lqda;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lqda;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 27

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lqda;->$cid:I

    .line 4
    .line 5
    const-string v2, "getDelegate(...)"

    .line 6
    .line 7
    const-string v3, "sequence"

    .line 8
    .line 9
    const-string v4, "result"

    .line 10
    .line 11
    const/4 v5, 0x2

    .line 12
    const/4 v6, 0x1

    .line 13
    const/4 v7, 0x3

    .line 14
    const/4 v8, 0x0

    .line 15
    const-string v9, "it"

    .line 16
    .line 17
    const/4 v10, 0x0

    .line 18
    packed-switch v1, :pswitch_data_0

    .line 19
    .line 20
    .line 21
    move-object/from16 v11, p1

    .line 22
    .line 23
    check-cast v11, Ltaq;

    .line 24
    .line 25
    invoke-static {v11, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    new-instance v15, Ltao;

    .line 29
    .line 30
    invoke-direct {v15, v10, v10, v10, v10}, Ltao;-><init>(ZZZZ)V

    .line 31
    .line 32
    .line 33
    iget-object v0, v0, Lqda;->a:Ljava/lang/Object;

    .line 34
    .line 35
    move-object/from16 v16, v0

    .line 36
    .line 37
    check-cast v16, Lkyp;

    .line 38
    .line 39
    const/16 v25, 0x0

    .line 40
    .line 41
    const/16 v26, 0x3fe7

    .line 42
    .line 43
    const/4 v12, 0x0

    .line 44
    const/4 v13, 0x0

    .line 45
    const/4 v14, 0x0

    .line 46
    const/16 v17, 0x0

    .line 47
    .line 48
    const/16 v18, 0x0

    .line 49
    .line 50
    const/16 v19, 0x0

    .line 51
    .line 52
    const/16 v20, 0x0

    .line 53
    .line 54
    const/16 v21, 0x0

    .line 55
    .line 56
    const/16 v22, 0x0

    .line 57
    .line 58
    const/16 v23, 0x0

    .line 59
    .line 60
    const/16 v24, 0x0

    .line 61
    .line 62
    invoke-static/range {v11 .. v26}, Ltaq;->f(Ltaq;Ltjn;Lycb;ZLtao;Lkyp;ILkxw;ZLtan;Lwyx;ZLkyi;Lj$/util/Optional;ZI)Ltaq;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    return-object v0

    .line 67
    :pswitch_0
    move-object/from16 v1, p1

    .line 68
    .line 69
    check-cast v1, Lsyh;

    .line 70
    .line 71
    invoke-static {v1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    iget-object v0, v0, Lqda;->a:Ljava/lang/Object;

    .line 75
    .line 76
    move-object v3, v0

    .line 77
    check-cast v3, Lkxw;

    .line 78
    .line 79
    const/4 v6, 0x0

    .line 80
    const/16 v7, 0x77

    .line 81
    .line 82
    move-object v0, v1

    .line 83
    const/4 v1, 0x0

    .line 84
    const/4 v2, 0x0

    .line 85
    const/4 v4, 0x0

    .line 86
    const/4 v5, 0x0

    .line 87
    invoke-static/range {v0 .. v7}, Lsyh;->a(Lsyh;Ljava/util/Map;Ljava/util/Map;Lkxw;ZLj$/time/Instant;Lj$/time/Instant;I)Lsyh;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    return-object v0

    .line 92
    :pswitch_1
    move-object/from16 v0, p1

    .line 93
    .line 94
    check-cast v0, Lsyh;

    .line 95
    .line 96
    invoke-static {v0, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 100
    .line 101
    .line 102
    move-result-object v6

    .line 103
    const-string v1, "instant(...)"

    .line 104
    .line 105
    invoke-static {v6, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    const/16 v7, 0x3f

    .line 109
    .line 110
    const/4 v1, 0x0

    .line 111
    const/4 v2, 0x0

    .line 112
    const/4 v3, 0x0

    .line 113
    const/4 v4, 0x0

    .line 114
    const/4 v5, 0x0

    .line 115
    invoke-static/range {v0 .. v7}, Lsyh;->a(Lsyh;Ljava/util/Map;Ljava/util/Map;Lkxw;ZLj$/time/Instant;Lj$/time/Instant;I)Lsyh;

    .line 116
    .line 117
    .line 118
    move-result-object v0

    .line 119
    return-object v0

    .line 120
    :pswitch_2
    move-object/from16 v1, p1

    .line 121
    .line 122
    check-cast v1, Laday;

    .line 123
    .line 124
    invoke-static {v1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 125
    .line 126
    .line 127
    iget-object v0, v0, Lqda;->a:Ljava/lang/Object;

    .line 128
    .line 129
    sget-object v2, Lsxe;->i:Ljava/util/Map;

    .line 130
    .line 131
    check-cast v0, Ljava/lang/String;

    .line 132
    .line 133
    invoke-static {v1, v0, v2}, Lswa;->d(Laday;Ljava/lang/String;Ljava/util/Map;)Lactk;

    .line 134
    .line 135
    .line 136
    move-result-object v0

    .line 137
    return-object v0

    .line 138
    :pswitch_3
    move-object/from16 v1, p1

    .line 139
    .line 140
    check-cast v1, Laday;

    .line 141
    .line 142
    iget-object v0, v0, Lqda;->a:Ljava/lang/Object;

    .line 143
    .line 144
    sget-object v2, Lswz;->a:Lswy;

    .line 145
    .line 146
    invoke-static {v1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 147
    .line 148
    .line 149
    sget-object v2, Lswz;->n:Ljava/util/Map;

    .line 150
    .line 151
    check-cast v0, Ljava/lang/String;

    .line 152
    .line 153
    invoke-static {v1, v0, v2}, Lswa;->d(Laday;Ljava/lang/String;Ljava/util/Map;)Lactk;

    .line 154
    .line 155
    .line 156
    move-result-object v0

    .line 157
    return-object v0

    .line 158
    :pswitch_4
    move-object/from16 v1, p1

    .line 159
    .line 160
    check-cast v1, Laday;

    .line 161
    .line 162
    invoke-static {v1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 163
    .line 164
    .line 165
    iget-object v0, v0, Lqda;->a:Ljava/lang/Object;

    .line 166
    .line 167
    sget-object v2, Lsww;->m:Ljava/util/Map;

    .line 168
    .line 169
    check-cast v0, Ljava/lang/String;

    .line 170
    .line 171
    invoke-static {v1, v0, v2}, Lswa;->d(Laday;Ljava/lang/String;Ljava/util/Map;)Lactk;

    .line 172
    .line 173
    .line 174
    move-result-object v0

    .line 175
    return-object v0

    .line 176
    :pswitch_5
    move-object/from16 v1, p1

    .line 177
    .line 178
    check-cast v1, Laday;

    .line 179
    .line 180
    iget-object v0, v0, Lqda;->a:Ljava/lang/Object;

    .line 181
    .line 182
    sget-object v2, Lswo;->a:Lswn;

    .line 183
    .line 184
    invoke-static {v1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 185
    .line 186
    .line 187
    sget-object v2, Lswo;->l:Ljava/util/Map;

    .line 188
    .line 189
    check-cast v0, Ljava/lang/String;

    .line 190
    .line 191
    invoke-static {v1, v0, v2}, Lswa;->d(Laday;Ljava/lang/String;Ljava/util/Map;)Lactk;

    .line 192
    .line 193
    .line 194
    move-result-object v0

    .line 195
    return-object v0

    .line 196
    :pswitch_6
    move-object/from16 v1, p1

    .line 197
    .line 198
    check-cast v1, Laday;

    .line 199
    .line 200
    invoke-static {v1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 201
    .line 202
    .line 203
    iget-object v0, v0, Lqda;->a:Ljava/lang/Object;

    .line 204
    .line 205
    sget-object v2, Lswi;->j:Ljava/util/Map;

    .line 206
    .line 207
    check-cast v0, Ljava/lang/String;

    .line 208
    .line 209
    invoke-static {v1, v0, v2}, Lswa;->d(Laday;Ljava/lang/String;Ljava/util/Map;)Lactk;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    return-object v0

    .line 214
    :pswitch_7
    move-object/from16 v1, p1

    .line 215
    .line 216
    check-cast v1, Lacsc;

    .line 217
    .line 218
    const-string v2, "delegate"

    .line 219
    .line 220
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 221
    .line 222
    .line 223
    iget-object v0, v0, Lqda;->a:Ljava/lang/Object;

    .line 224
    .line 225
    check-cast v0, Ljava/lang/Throwable;

    .line 226
    .line 227
    invoke-interface {v1, v0}, Lacsc;->b(Ljava/lang/Throwable;)V

    .line 228
    .line 229
    .line 230
    sget-object v0, Lactx;->a:Lactx;

    .line 231
    .line 232
    return-object v0

    .line 233
    :pswitch_8
    move-object/from16 v1, p1

    .line 234
    .line 235
    check-cast v1, Ljava/util/List;

    .line 236
    .line 237
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 238
    .line 239
    .line 240
    iget-object v0, v0, Lqda;->a:Ljava/lang/Object;

    .line 241
    .line 242
    move-object v3, v0

    .line 243
    check-cast v3, Lojv;

    .line 244
    .line 245
    invoke-virtual {v3}, Lojv;->aj()Loki;

    .line 246
    .line 247
    .line 248
    move-result-object v3

    .line 249
    invoke-static {v3, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 250
    .line 251
    .line 252
    sget-object v2, Lseg;->b:Ljava/util/Map;

    .line 253
    .line 254
    invoke-static {v3, v2}, Lseg;->w(Loki;Ljava/util/Map;)Lpfg;

    .line 255
    .line 256
    .line 257
    move-result-object v2

    .line 258
    check-cast v0, Lseg;

    .line 259
    .line 260
    invoke-virtual {v0, v2, v1}, Lseg;->e(Lpfg;Ljava/util/List;)V

    .line 261
    .line 262
    .line 263
    sget-object v0, Lactx;->a:Lactx;

    .line 264
    .line 265
    return-object v0

    .line 266
    :pswitch_9
    move-object/from16 v1, p1

    .line 267
    .line 268
    check-cast v1, Ljava/util/List;

    .line 269
    .line 270
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 271
    .line 272
    .line 273
    iget-object v0, v0, Lqda;->a:Ljava/lang/Object;

    .line 274
    .line 275
    move-object v3, v0

    .line 276
    check-cast v3, Lojv;

    .line 277
    .line 278
    invoke-virtual {v3}, Lojv;->aj()Loki;

    .line 279
    .line 280
    .line 281
    move-result-object v3

    .line 282
    invoke-static {v3, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 283
    .line 284
    .line 285
    sget-object v2, Lseg;->b:Ljava/util/Map;

    .line 286
    .line 287
    invoke-static {v3, v2}, Lseg;->w(Loki;Ljava/util/Map;)Lpfg;

    .line 288
    .line 289
    .line 290
    move-result-object v2

    .line 291
    check-cast v0, Lseg;

    .line 292
    .line 293
    invoke-virtual {v0, v2, v1}, Lseg;->e(Lpfg;Ljava/util/List;)V

    .line 294
    .line 295
    .line 296
    sget-object v0, Lactx;->a:Lactx;

    .line 297
    .line 298
    return-object v0

    .line 299
    :pswitch_a
    move-object/from16 v1, p1

    .line 300
    .line 301
    check-cast v1, Ljava/lang/Integer;

    .line 302
    .line 303
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 304
    .line 305
    .line 306
    move-result v1

    .line 307
    sget-object v2, Lsdu;->a:Lnrp;

    .line 308
    .line 309
    iget-object v0, v0, Lqda;->a:Ljava/lang/Object;

    .line 310
    .line 311
    check-cast v0, Landroid/view/View;

    .line 312
    .line 313
    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 314
    .line 315
    .line 316
    move-result-object v0

    .line 317
    return-object v0

    .line 318
    :pswitch_b
    move-object/from16 v1, p1

    .line 319
    .line 320
    check-cast v1, Ljava/lang/Throwable;

    .line 321
    .line 322
    iget-object v0, v0, Lqda;->a:Ljava/lang/Object;

    .line 323
    .line 324
    check-cast v0, Lrmv;

    .line 325
    .line 326
    iget-object v0, v0, Lrmv;->d:Lacxh;

    .line 327
    .line 328
    invoke-interface {v0}, Lacxh;->a()Ljava/lang/Object;

    .line 329
    .line 330
    .line 331
    sget-object v0, Lactx;->a:Lactx;

    .line 332
    .line 333
    return-object v0

    .line 334
    :pswitch_c
    move-object/from16 v1, p1

    .line 335
    .line 336
    check-cast v1, Ljava/lang/Throwable;

    .line 337
    .line 338
    sget-object v1, Lrnh;->a:Lxhg;

    .line 339
    .line 340
    iget-object v0, v0, Lqda;->a:Ljava/lang/Object;

    .line 341
    .line 342
    invoke-interface {v0, v8}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 343
    .line 344
    .line 345
    sget-object v0, Lactx;->a:Lactx;

    .line 346
    .line 347
    return-object v0

    .line 348
    :pswitch_d
    move-object/from16 v1, p1

    .line 349
    .line 350
    check-cast v1, Lkvz;

    .line 351
    .line 352
    sget-object v2, Lrnh;->a:Lxhg;

    .line 353
    .line 354
    const-string v2, "superUi"

    .line 355
    .line 356
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 357
    .line 358
    .line 359
    iget-object v0, v0, Lqda;->a:Ljava/lang/Object;

    .line 360
    .line 361
    check-cast v0, Ljava/lang/ref/WeakReference;

    .line 362
    .line 363
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 364
    .line 365
    .line 366
    move-result-object v0

    .line 367
    check-cast v0, Lrnh;

    .line 368
    .line 369
    if-eqz v0, :cond_0

    .line 370
    .line 371
    iget-object v0, v0, Lrnh;->e:Lj$/util/concurrent/ConcurrentHashMap;

    .line 372
    .line 373
    invoke-virtual {v0, v1}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 374
    .line 375
    .line 376
    move-result-object v0

    .line 377
    check-cast v0, Lrmp;

    .line 378
    .line 379
    :cond_0
    sget-object v0, Lactx;->a:Lactx;

    .line 380
    .line 381
    return-object v0

    .line 382
    :pswitch_e
    move-object/from16 v1, p1

    .line 383
    .line 384
    check-cast v1, Ljava/lang/String;

    .line 385
    .line 386
    invoke-static {v1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 387
    .line 388
    .line 389
    iget-object v0, v0, Lqda;->a:Ljava/lang/Object;

    .line 390
    .line 391
    check-cast v0, Lrmo;

    .line 392
    .line 393
    iget-object v0, v0, Lrmo;->b:Lrmn;

    .line 394
    .line 395
    invoke-interface {v0, v1}, Lrmn;->i(Ljava/lang/String;)V

    .line 396
    .line 397
    .line 398
    sget-object v0, Lactx;->a:Lactx;

    .line 399
    .line 400
    return-object v0

    .line 401
    :pswitch_f
    move-object/from16 v1, p1

    .line 402
    .line 403
    check-cast v1, Lrmc;

    .line 404
    .line 405
    const-string v2, "superIconConversationData"

    .line 406
    .line 407
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 408
    .line 409
    .line 410
    iget-object v0, v0, Lqda;->a:Ljava/lang/Object;

    .line 411
    .line 412
    check-cast v0, Lrhw;

    .line 413
    .line 414
    iget-object v0, v0, Lrhw;->g:Lacjv;

    .line 415
    .line 416
    invoke-virtual {v0}, Lacjv;->M()Landroid/view/inputmethod/EditorInfo;

    .line 417
    .line 418
    .line 419
    move-result-object v2

    .line 420
    if-eqz v2, :cond_1

    .line 421
    .line 422
    iget-object v2, v2, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 423
    .line 424
    goto :goto_0

    .line 425
    :cond_1
    move-object v2, v8

    .line 426
    :goto_0
    invoke-static {v2}, Lpjh;->bW(Ljava/lang/String;)Z

    .line 427
    .line 428
    .line 429
    move-result v3

    .line 430
    iget-object v4, v1, Lrmc;->b:Ljava/lang/String;

    .line 431
    .line 432
    invoke-static {v2, v4}, Lpjh;->bX(Ljava/lang/String;Ljava/lang/String;)Z

    .line 433
    .line 434
    .line 435
    move-result v2

    .line 436
    if-eqz v3, :cond_2

    .line 437
    .line 438
    if-eqz v2, :cond_2

    .line 439
    .line 440
    invoke-static {v1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 441
    .line 442
    .line 443
    move-result-object v1

    .line 444
    goto :goto_1

    .line 445
    :cond_2
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 446
    .line 447
    .line 448
    move-result-object v1

    .line 449
    :goto_1
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 450
    .line 451
    .line 452
    invoke-static {}, Lrco;->a()Lrcm;

    .line 453
    .line 454
    .line 455
    move-result-object v2

    .line 456
    sget-object v3, Lxtw;->z:Lxtw;

    .line 457
    .line 458
    iput-object v3, v2, Lrcm;->a:Lxtw;

    .line 459
    .line 460
    invoke-virtual {v2, v1}, Lrcm;->c(Lj$/util/Optional;)V

    .line 461
    .line 462
    .line 463
    invoke-virtual {v2}, Lrcm;->a()Lrco;

    .line 464
    .line 465
    .line 466
    move-result-object v1

    .line 467
    new-array v2, v7, [Lactk;

    .line 468
    .line 469
    sget-object v3, Lojw;->k:Lojw;

    .line 470
    .line 471
    new-instance v4, Lactk;

    .line 472
    .line 473
    const-string v7, "activation_source"

    .line 474
    .line 475
    invoke-direct {v4, v7, v3}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 476
    .line 477
    .line 478
    aput-object v4, v2, v10

    .line 479
    .line 480
    new-instance v3, Lactk;

    .line 481
    .line 482
    const-string v4, "trigger_info"

    .line 483
    .line 484
    invoke-direct {v3, v4, v1}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 485
    .line 486
    .line 487
    aput-object v3, v2, v6

    .line 488
    .line 489
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 490
    .line 491
    new-instance v3, Lactk;

    .line 492
    .line 493
    const-string v4, "from_more_fixes"

    .line 494
    .line 495
    invoke-direct {v3, v4, v1}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 496
    .line 497
    .line 498
    aput-object v3, v2, v5

    .line 499
    .line 500
    invoke-static {v2}, Lzws;->aa([Lactk;)Ljava/util/Map;

    .line 501
    .line 502
    .line 503
    move-result-object v1

    .line 504
    new-instance v2, Lqey;

    .line 505
    .line 506
    const/16 v3, -0x27c8

    .line 507
    .line 508
    const v4, 0x7fffffff

    .line 509
    .line 510
    .line 511
    invoke-direct {v2, v3, v8, v1, v4}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 512
    .line 513
    .line 514
    invoke-static {v2}, Lojj;->d(Lqey;)Lojj;

    .line 515
    .line 516
    .line 517
    move-result-object v1

    .line 518
    iget-object v0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 519
    .line 520
    check-cast v0, Lojv;

    .line 521
    .line 522
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 523
    .line 524
    .line 525
    move-result-object v0

    .line 526
    invoke-virtual {v0, v1}, Loki;->O(Lojj;)V

    .line 527
    .line 528
    .line 529
    sget-object v0, Lactx;->a:Lactx;

    .line 530
    .line 531
    return-object v0

    .line 532
    :pswitch_10
    move-object/from16 v1, p1

    .line 533
    .line 534
    check-cast v1, Ljava/lang/String;

    .line 535
    .line 536
    invoke-static {v1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 537
    .line 538
    .line 539
    iget-object v0, v0, Lqda;->a:Ljava/lang/Object;

    .line 540
    .line 541
    check-cast v0, Lrhw;

    .line 542
    .line 543
    iget-object v0, v0, Lrhw;->g:Lacjv;

    .line 544
    .line 545
    iget-object v0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 546
    .line 547
    check-cast v0, Lojv;

    .line 548
    .line 549
    invoke-virtual {v0}, Lojv;->af()Landroid/content/Context;

    .line 550
    .line 551
    .line 552
    move-result-object v0

    .line 553
    invoke-static {v0, v1}, Lrmb;->a(Landroid/content/Context;Ljava/lang/String;)V

    .line 554
    .line 555
    .line 556
    sget-object v0, Lactx;->a:Lactx;

    .line 557
    .line 558
    return-object v0

    .line 559
    :pswitch_11
    move-object/from16 v1, p1

    .line 560
    .line 561
    check-cast v1, Ljava/lang/Long;

    .line 562
    .line 563
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 564
    .line 565
    .line 566
    move-result-wide v1

    .line 567
    iget-object v0, v0, Lqda;->a:Ljava/lang/Object;

    .line 568
    .line 569
    new-instance v3, Lqdc;

    .line 570
    .line 571
    check-cast v0, Lqdd;

    .line 572
    .line 573
    invoke-direct {v3, v0, v1, v2, v8}, Lqdc;-><init>(Lqdd;JLacvx;)V

    .line 574
    .line 575
    .line 576
    iget-object v0, v0, Lqdd;->d:Ladci;

    .line 577
    .line 578
    invoke-static {v0, v8, v10, v3, v7}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 579
    .line 580
    .line 581
    sget-object v0, Lactx;->a:Lactx;

    .line 582
    .line 583
    return-object v0

    .line 584
    :pswitch_12
    move-object/from16 v1, p1

    .line 585
    .line 586
    check-cast v1, Landroid/view/MotionEvent;

    .line 587
    .line 588
    const-string v2, "motionEvent"

    .line 589
    .line 590
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 591
    .line 592
    .line 593
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 594
    .line 595
    .line 596
    move-result v2

    .line 597
    iget-object v0, v0, Lqda;->a:Ljava/lang/Object;

    .line 598
    .line 599
    const-string v3, "ofMillis(...)"

    .line 600
    .line 601
    if-eqz v2, :cond_7

    .line 602
    .line 603
    if-eq v2, v6, :cond_6

    .line 604
    .line 605
    if-eq v2, v5, :cond_3

    .line 606
    .line 607
    if-eq v2, v7, :cond_6

    .line 608
    .line 609
    return-object v0

    .line 610
    :cond_3
    check-cast v0, Loqt;

    .line 611
    .line 612
    iget-object v2, v0, Loqt;->b:Landroid/graphics/PointF;

    .line 613
    .line 614
    iget-object v4, v0, Loqt;->c:Landroid/graphics/PointF;

    .line 615
    .line 616
    iget-object v5, v0, Loqt;->d:Lj$/time/Duration;

    .line 617
    .line 618
    if-eqz v2, :cond_5

    .line 619
    .line 620
    if-eqz v4, :cond_5

    .line 621
    .line 622
    iget-object v3, v0, Loqt;->g:Lsl;

    .line 623
    .line 624
    invoke-virtual {v3, v1, v2, v4, v5}, Lsl;->k(Landroid/view/MotionEvent;Landroid/graphics/PointF;Landroid/graphics/PointF;Lj$/time/Duration;)Loqr;

    .line 625
    .line 626
    .line 627
    move-result-object v1

    .line 628
    iget-object v3, v0, Loqt;->a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 629
    .line 630
    iget-object v4, v1, Loqr;->a:Landroid/graphics/PointF;

    .line 631
    .line 632
    iget-object v5, v1, Loqr;->b:Landroid/graphics/PointF;

    .line 633
    .line 634
    iget-object v6, v1, Loqr;->d:Lj$/time/Duration;

    .line 635
    .line 636
    new-instance v2, Loqt;

    .line 637
    .line 638
    iget-object v7, v0, Loqt;->e:Ladds;

    .line 639
    .line 640
    invoke-direct/range {v2 .. v7}, Loqt;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;Landroid/graphics/PointF;Landroid/graphics/PointF;Lj$/time/Duration;Ladds;)V

    .line 641
    .line 642
    .line 643
    iget-boolean v0, v1, Loqr;->c:Z

    .line 644
    .line 645
    if-eqz v0, :cond_4

    .line 646
    .line 647
    invoke-virtual {v2}, Loqt;->e()V

    .line 648
    .line 649
    .line 650
    :cond_4
    move-object v0, v2

    .line 651
    goto :goto_3

    .line 652
    :cond_5
    iget-object v5, v0, Loqt;->a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 653
    .line 654
    invoke-static {v5}, Lotv;->d(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;)Landroid/graphics/PointF;

    .line 655
    .line 656
    .line 657
    move-result-object v6

    .line 658
    invoke-static {v1, v10}, Loqe;->f(Landroid/view/MotionEvent;I)Landroid/graphics/PointF;

    .line 659
    .line 660
    .line 661
    move-result-object v7

    .line 662
    invoke-virtual {v0}, Loqt;->d()V

    .line 663
    .line 664
    .line 665
    new-instance v4, Loqt;

    .line 666
    .line 667
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 668
    .line 669
    .line 670
    move-result-wide v0

    .line 671
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 672
    .line 673
    .line 674
    move-result-object v8

    .line 675
    invoke-static {v8, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 676
    .line 677
    .line 678
    const/16 v9, 0x10

    .line 679
    .line 680
    invoke-direct/range {v4 .. v9}, Loqt;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;Landroid/graphics/PointF;Landroid/graphics/PointF;Lj$/time/Duration;I)V

    .line 681
    .line 682
    .line 683
    invoke-virtual {v4}, Loqt;->e()V

    .line 684
    .line 685
    .line 686
    goto :goto_2

    .line 687
    :cond_6
    check-cast v0, Loqt;

    .line 688
    .line 689
    invoke-virtual {v0}, Loqt;->d()V

    .line 690
    .line 691
    .line 692
    iget-object v1, v0, Loqt;->a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 693
    .line 694
    new-instance v0, Loqt;

    .line 695
    .line 696
    const/4 v4, 0x0

    .line 697
    const/16 v5, 0x1e

    .line 698
    .line 699
    const/4 v2, 0x0

    .line 700
    const/4 v3, 0x0

    .line 701
    invoke-direct/range {v0 .. v5}, Loqt;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;Landroid/graphics/PointF;Landroid/graphics/PointF;Lj$/time/Duration;I)V

    .line 702
    .line 703
    .line 704
    goto :goto_3

    .line 705
    :cond_7
    check-cast v0, Loqt;

    .line 706
    .line 707
    iget-object v5, v0, Loqt;->a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 708
    .line 709
    invoke-static {v5}, Lotv;->d(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;)Landroid/graphics/PointF;

    .line 710
    .line 711
    .line 712
    move-result-object v6

    .line 713
    invoke-virtual {v0}, Loqt;->d()V

    .line 714
    .line 715
    .line 716
    new-instance v4, Loqt;

    .line 717
    .line 718
    invoke-static {v1, v10}, Loqe;->f(Landroid/view/MotionEvent;I)Landroid/graphics/PointF;

    .line 719
    .line 720
    .line 721
    move-result-object v7

    .line 722
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 723
    .line 724
    .line 725
    move-result-wide v0

    .line 726
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 727
    .line 728
    .line 729
    move-result-object v8

    .line 730
    invoke-static {v8, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 731
    .line 732
    .line 733
    const/16 v9, 0x10

    .line 734
    .line 735
    invoke-direct/range {v4 .. v9}, Loqt;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;Landroid/graphics/PointF;Landroid/graphics/PointF;Lj$/time/Duration;I)V

    .line 736
    .line 737
    .line 738
    invoke-virtual {v4}, Loqt;->e()V

    .line 739
    .line 740
    .line 741
    :goto_2
    move-object v0, v4

    .line 742
    goto :goto_3

    .line 743
    :pswitch_13
    move-object/from16 v1, p1

    .line 744
    .line 745
    check-cast v1, Ljava/lang/Throwable;

    .line 746
    .line 747
    iget-object v0, v0, Lqda;->a:Ljava/lang/Object;

    .line 748
    .line 749
    check-cast v0, Lqdd;

    .line 750
    .line 751
    iget-object v0, v0, Lqdd;->d:Ladci;

    .line 752
    .line 753
    invoke-static {v0, v8}, Ladcl;->i(Ladci;Ljava/util/concurrent/CancellationException;)V

    .line 754
    .line 755
    .line 756
    sget-object v0, Lactx;->a:Lactx;

    .line 757
    .line 758
    :goto_3
    return-object v0

    .line 759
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
