.class final Lsn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labug;


# instance fields
.field private final a:Lso;

.field private final b:I

.field private final c:Laxn;


# direct methods
.method public constructor <init>(Laxn;Lso;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lsn;->c:Laxn;

    .line 5
    .line 6
    iput-object p2, p0, Lsn;->a:Lso;

    .line 7
    .line 8
    iput p3, p0, Lsn;->b:I

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lsn;->b:I

    .line 4
    .line 5
    const-string v2, "cameraProperties"

    .line 6
    .line 7
    const-string v3, "cameraQuirks"

    .line 8
    .line 9
    const/4 v4, 0x0

    .line 10
    packed-switch v1, :pswitch_data_0

    .line 11
    .line 12
    .line 13
    iget-object v0, v0, Lsn;->a:Lso;

    .line 14
    .line 15
    iget-object v1, v0, Lso;->e:Labug;

    .line 16
    .line 17
    new-instance v2, Lpb;

    .line 18
    .line 19
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    move-object v3, v1

    .line 24
    check-cast v3, Lth;

    .line 25
    .line 26
    iget-object v1, v0, Lso;->o:Labug;

    .line 27
    .line 28
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    move-object v4, v1

    .line 33
    check-cast v4, Lvb;

    .line 34
    .line 35
    iget-object v1, v0, Lso;->q:Labug;

    .line 36
    .line 37
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    move-object v5, v1

    .line 42
    check-cast v5, Lvk;

    .line 43
    .line 44
    iget-object v1, v0, Lso;->r:Labug;

    .line 45
    .line 46
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    move-object v6, v1

    .line 51
    check-cast v6, Lvl;

    .line 52
    .line 53
    iget-object v1, v0, Lso;->t:Labug;

    .line 54
    .line 55
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v1

    .line 59
    move-object v7, v1

    .line 60
    check-cast v7, Lwk;

    .line 61
    .line 62
    iget-object v1, v0, Lso;->p:Labug;

    .line 63
    .line 64
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    move-object v8, v1

    .line 69
    check-cast v8, Lwn;

    .line 70
    .line 71
    iget-object v1, v0, Lso;->m:Labug;

    .line 72
    .line 73
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    move-object v9, v1

    .line 78
    check-cast v9, Lvp;

    .line 79
    .line 80
    iget-object v1, v0, Lso;->y:Labug;

    .line 81
    .line 82
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    move-object v10, v1

    .line 87
    check-cast v10, Lxv;

    .line 88
    .line 89
    iget-object v1, v0, Lso;->f:Labug;

    .line 90
    .line 91
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object v1

    .line 95
    move-object v11, v1

    .line 96
    check-cast v11, Lqu;

    .line 97
    .line 98
    iget-object v1, v0, Lso;->A:Labug;

    .line 99
    .line 100
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v1

    .line 104
    move-object v12, v1

    .line 105
    check-cast v12, Lxz;

    .line 106
    .line 107
    iget-object v1, v0, Lso;->K:Labug;

    .line 108
    .line 109
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object v1

    .line 113
    move-object v13, v1

    .line 114
    check-cast v13, Lxl;

    .line 115
    .line 116
    iget-object v1, v0, Lso;->j:Labug;

    .line 117
    .line 118
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v1

    .line 122
    move-object v14, v1

    .line 123
    check-cast v14, Laalt;

    .line 124
    .line 125
    iget-object v0, v0, Lso;->v:Labug;

    .line 126
    .line 127
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    move-object v15, v0

    .line 132
    check-cast v15, Lxs;

    .line 133
    .line 134
    invoke-direct/range {v2 .. v15}, Lpb;-><init>(Lth;Lvb;Lvk;Lvl;Lwk;Lwn;Lvp;Lxv;Lqu;Lxz;Lxl;Laalt;Lxs;)V

    .line 135
    .line 136
    .line 137
    goto/16 :goto_4

    .line 138
    .line 139
    :pswitch_0
    iget-object v1, v0, Lsn;->a:Lso;

    .line 140
    .line 141
    iget-object v2, v1, Lso;->x:Labug;

    .line 142
    .line 143
    new-instance v3, Ltb;

    .line 144
    .line 145
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 146
    .line 147
    .line 148
    move-result-object v2

    .line 149
    move-object v4, v2

    .line 150
    check-cast v4, Lta;

    .line 151
    .line 152
    iget-object v2, v1, Lso;->l:Labug;

    .line 153
    .line 154
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    move-result-object v2

    .line 158
    move-object v5, v2

    .line 159
    check-cast v5, Lup;

    .line 160
    .line 161
    iget-object v2, v1, Lso;->i:Labug;

    .line 162
    .line 163
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    move-result-object v2

    .line 167
    move-object v7, v2

    .line 168
    check-cast v7, Laxn;

    .line 169
    .line 170
    iget-object v2, v1, Lso;->f:Labug;

    .line 171
    .line 172
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object v2

    .line 176
    move-object v8, v2

    .line 177
    check-cast v8, Lqu;

    .line 178
    .line 179
    iget-object v2, v1, Lso;->d:Labug;

    .line 180
    .line 181
    invoke-virtual {v1}, Lso;->b()Lsd;

    .line 182
    .line 183
    .line 184
    move-result-object v9

    .line 185
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    move-result-object v2

    .line 189
    move-object v10, v2

    .line 190
    check-cast v10, Lzk;

    .line 191
    .line 192
    iget-object v0, v0, Lsn;->c:Laxn;

    .line 193
    .line 194
    iget-object v0, v0, Laxn;->c:Ljava/lang/Object;

    .line 195
    .line 196
    check-cast v0, Lagb;

    .line 197
    .line 198
    iget-object v2, v0, Lagb;->c:Ljava/lang/Object;

    .line 199
    .line 200
    iget-object v0, v0, Lagb;->b:Ljava/lang/Object;

    .line 201
    .line 202
    move-object v12, v0

    .line 203
    check-cast v12, Lagb;

    .line 204
    .line 205
    move-object v11, v2

    .line 206
    check-cast v11, Lalb;

    .line 207
    .line 208
    iget-object v6, v1, Lso;->a:Lsl;

    .line 209
    .line 210
    invoke-direct/range {v3 .. v12}, Ltb;-><init>(Lta;Lup;Lsl;Laxn;Lqu;Lsd;Lzk;Lalb;Lagb;)V

    .line 211
    .line 212
    .line 213
    goto/16 :goto_3

    .line 214
    .line 215
    :pswitch_1
    iget-object v1, v0, Lsn;->c:Laxn;

    .line 216
    .line 217
    iget-object v0, v0, Lsn;->a:Lso;

    .line 218
    .line 219
    iget-object v3, v1, Laxn;->c:Ljava/lang/Object;

    .line 220
    .line 221
    check-cast v3, Lagb;

    .line 222
    .line 223
    invoke-static {v3}, Lsk;->b(Lagb;)Landroid/content/Context;

    .line 224
    .line 225
    .line 226
    move-result-object v4

    .line 227
    iget-object v3, v0, Lso;->e:Labug;

    .line 228
    .line 229
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 230
    .line 231
    .line 232
    move-result-object v3

    .line 233
    check-cast v3, Lth;

    .line 234
    .line 235
    iget-object v0, v0, Lso;->F:Labug;

    .line 236
    .line 237
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 238
    .line 239
    .line 240
    move-result-object v0

    .line 241
    move-object v6, v0

    .line 242
    check-cast v6, Lare;

    .line 243
    .line 244
    iget-object v0, v1, Laxn;->b:Ljava/lang/Object;

    .line 245
    .line 246
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 247
    .line 248
    .line 249
    move-result-object v0

    .line 250
    move-object v8, v0

    .line 251
    check-cast v8, Lrt;

    .line 252
    .line 253
    invoke-static {v3, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 254
    .line 255
    .line 256
    const-string v0, "encoderProfilesProvider"

    .line 257
    .line 258
    invoke-static {v6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 259
    .line 260
    .line 261
    const-string v0, "extraSupportedSurfaceCombinationsContainer"

    .line 262
    .line 263
    invoke-static {v8, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 264
    .line 265
    .line 266
    move-object v0, v3

    .line 267
    new-instance v3, Lqr;

    .line 268
    .line 269
    invoke-interface {v0}, Lth;->a()Lzk;

    .line 270
    .line 271
    .line 272
    move-result-object v5

    .line 273
    sget-object v7, Lanx;->b:Lanx;

    .line 274
    .line 275
    invoke-direct/range {v3 .. v8}, Lqr;-><init>(Landroid/content/Context;Lzk;Lare;Lanx;Lrt;)V

    .line 276
    .line 277
    .line 278
    goto/16 :goto_3

    .line 279
    .line 280
    :pswitch_2
    iget-object v1, v0, Lsn;->c:Laxn;

    .line 281
    .line 282
    iget-object v1, v1, Laxn;->c:Ljava/lang/Object;

    .line 283
    .line 284
    new-instance v4, La;

    .line 285
    .line 286
    check-cast v1, Lagb;

    .line 287
    .line 288
    invoke-static {v1}, Lsk;->c(Lagb;)Lzq;

    .line 289
    .line 290
    .line 291
    iget-object v0, v0, Lsn;->a:Lso;

    .line 292
    .line 293
    iget-object v1, v0, Lso;->e:Labug;

    .line 294
    .line 295
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 296
    .line 297
    .line 298
    move-result-object v1

    .line 299
    check-cast v1, Lth;

    .line 300
    .line 301
    iget-object v0, v0, Lso;->i:Labug;

    .line 302
    .line 303
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 304
    .line 305
    .line 306
    move-result-object v0

    .line 307
    check-cast v0, Laxn;

    .line 308
    .line 309
    invoke-direct {v4, v1, v0}, La;-><init>(Lth;Laxn;)V

    .line 310
    .line 311
    .line 312
    return-object v4

    .line 313
    :pswitch_3
    iget-object v0, v0, Lsn;->a:Lso;

    .line 314
    .line 315
    iget-object v0, v0, Lso;->a:Lsl;

    .line 316
    .line 317
    iget-object v4, v0, Lsl;->a:Ljava/lang/Object;

    .line 318
    .line 319
    invoke-static {v4}, Lzws;->l(Ljava/lang/Object;)V

    .line 320
    .line 321
    .line 322
    return-object v4

    .line 323
    :pswitch_4
    iget-object v0, v0, Lsn;->a:Lso;

    .line 324
    .line 325
    iget-object v1, v0, Lso;->E:Labug;

    .line 326
    .line 327
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 328
    .line 329
    .line 330
    move-result-object v1

    .line 331
    check-cast v1, Ljava/lang/String;

    .line 332
    .line 333
    iget-object v0, v0, Lso;->i:Labug;

    .line 334
    .line 335
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 336
    .line 337
    .line 338
    move-result-object v0

    .line 339
    check-cast v0, Laxn;

    .line 340
    .line 341
    invoke-static {v1, v0}, La;->ca(Ljava/lang/String;Laxn;)Lare;

    .line 342
    .line 343
    .line 344
    move-result-object v4

    .line 345
    return-object v4

    .line 346
    :pswitch_5
    iget-object v0, v0, Lsn;->a:Lso;

    .line 347
    .line 348
    iget-object v1, v0, Lso;->y:Labug;

    .line 349
    .line 350
    new-instance v4, Lpc;

    .line 351
    .line 352
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 353
    .line 354
    .line 355
    move-result-object v1

    .line 356
    check-cast v1, Lxv;

    .line 357
    .line 358
    iget-object v2, v0, Lso;->o:Labug;

    .line 359
    .line 360
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 361
    .line 362
    .line 363
    move-result-object v2

    .line 364
    check-cast v2, Lvb;

    .line 365
    .line 366
    iget-object v3, v0, Lso;->p:Labug;

    .line 367
    .line 368
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 369
    .line 370
    .line 371
    move-result-object v3

    .line 372
    check-cast v3, Lwn;

    .line 373
    .line 374
    iget-object v0, v0, Lso;->m:Labug;

    .line 375
    .line 376
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 377
    .line 378
    .line 379
    move-result-object v0

    .line 380
    check-cast v0, Lvp;

    .line 381
    .line 382
    invoke-direct {v4, v1, v2, v3, v0}, Lpc;-><init>(Lxv;Lvb;Lwn;Lvp;)V

    .line 383
    .line 384
    .line 385
    return-object v4

    .line 386
    :pswitch_6
    iget-object v1, v0, Lsn;->a:Lso;

    .line 387
    .line 388
    iget-object v2, v1, Lso;->e:Labug;

    .line 389
    .line 390
    new-instance v3, Lph;

    .line 391
    .line 392
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 393
    .line 394
    .line 395
    move-result-object v2

    .line 396
    move-object v4, v2

    .line 397
    check-cast v4, Lth;

    .line 398
    .line 399
    iget-object v2, v1, Lso;->B:Labug;

    .line 400
    .line 401
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 402
    .line 403
    .line 404
    move-result-object v2

    .line 405
    move-object v6, v2

    .line 406
    check-cast v6, Lpn;

    .line 407
    .line 408
    iget-object v2, v1, Lso;->D:Labug;

    .line 409
    .line 410
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 411
    .line 412
    .line 413
    move-result-object v2

    .line 414
    move-object v7, v2

    .line 415
    check-cast v7, Lpc;

    .line 416
    .line 417
    iget-object v2, v1, Lso;->u:Labug;

    .line 418
    .line 419
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 420
    .line 421
    .line 422
    move-result-object v2

    .line 423
    move-object v8, v2

    .line 424
    check-cast v8, Lvx;

    .line 425
    .line 426
    iget-object v2, v1, Lso;->x:Labug;

    .line 427
    .line 428
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 429
    .line 430
    .line 431
    move-result-object v2

    .line 432
    move-object v9, v2

    .line 433
    check-cast v9, Lta;

    .line 434
    .line 435
    iget-object v2, v1, Lso;->r:Labug;

    .line 436
    .line 437
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 438
    .line 439
    .line 440
    move-result-object v2

    .line 441
    move-object v10, v2

    .line 442
    check-cast v10, Lvl;

    .line 443
    .line 444
    iget-object v2, v1, Lso;->i:Labug;

    .line 445
    .line 446
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 447
    .line 448
    .line 449
    move-result-object v2

    .line 450
    move-object v11, v2

    .line 451
    check-cast v11, Laxn;

    .line 452
    .line 453
    iget-object v2, v1, Lso;->F:Labug;

    .line 454
    .line 455
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 456
    .line 457
    .line 458
    move-result-object v2

    .line 459
    move-object v12, v2

    .line 460
    check-cast v12, Lare;

    .line 461
    .line 462
    iget-object v2, v1, Lso;->h:Labug;

    .line 463
    .line 464
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 465
    .line 466
    .line 467
    move-result-object v2

    .line 468
    move-object v13, v2

    .line 469
    check-cast v13, Lagb;

    .line 470
    .line 471
    iget-object v2, v1, Lso;->w:Labug;

    .line 472
    .line 473
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 474
    .line 475
    .line 476
    move-result-object v2

    .line 477
    move-object v14, v2

    .line 478
    check-cast v14, Lya;

    .line 479
    .line 480
    iget-object v2, v1, Lso;->s:Labug;

    .line 481
    .line 482
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 483
    .line 484
    .line 485
    move-result-object v2

    .line 486
    move-object/from16 v16, v2

    .line 487
    .line 488
    check-cast v16, Lapc;

    .line 489
    .line 490
    iget-object v2, v1, Lso;->G:Labug;

    .line 491
    .line 492
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 493
    .line 494
    .line 495
    move-result-object v2

    .line 496
    check-cast v2, La;

    .line 497
    .line 498
    iget-object v0, v0, Lsn;->c:Laxn;

    .line 499
    .line 500
    invoke-virtual {v0}, Laxn;->o()Lva;

    .line 501
    .line 502
    .line 503
    move-result-object v17

    .line 504
    iget-object v15, v1, Lso;->b:Lavp;

    .line 505
    .line 506
    iget-object v5, v1, Lso;->a:Lsl;

    .line 507
    .line 508
    invoke-direct/range {v3 .. v17}, Lph;-><init>(Lth;Lsl;Lpn;Lpc;Lvx;Lta;Lvl;Laxn;Lare;Lagb;Lya;Lavp;Lapc;Lva;)V

    .line 509
    .line 510
    .line 511
    goto/16 :goto_3

    .line 512
    .line 513
    :pswitch_7
    iget-object v0, v0, Lsn;->a:Lso;

    .line 514
    .line 515
    iget-object v0, v0, Lso;->s:Labug;

    .line 516
    .line 517
    new-instance v4, Lpn;

    .line 518
    .line 519
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 520
    .line 521
    .line 522
    move-result-object v0

    .line 523
    check-cast v0, Lapc;

    .line 524
    .line 525
    invoke-direct {v4, v0}, Lpn;-><init>(Lapc;)V

    .line 526
    .line 527
    .line 528
    return-object v4

    .line 529
    :pswitch_8
    new-instance v4, Lqz;

    .line 530
    .line 531
    invoke-direct {v4}, Lqz;-><init>()V

    .line 532
    .line 533
    .line 534
    return-object v4

    .line 535
    :pswitch_9
    iget-object v0, v0, Lsn;->a:Lso;

    .line 536
    .line 537
    iget-object v1, v0, Lso;->z:Labug;

    .line 538
    .line 539
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 540
    .line 541
    .line 542
    move-result-object v1

    .line 543
    check-cast v1, Lqz;

    .line 544
    .line 545
    iget-object v0, v0, Lso;->l:Labug;

    .line 546
    .line 547
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 548
    .line 549
    .line 550
    move-result-object v0

    .line 551
    check-cast v0, Lup;

    .line 552
    .line 553
    const-string v2, "compat"

    .line 554
    .line 555
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 556
    .line 557
    .line 558
    const-string v3, "requestListener"

    .line 559
    .line 560
    invoke-static {v0, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 561
    .line 562
    .line 563
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 564
    .line 565
    .line 566
    invoke-static {v0, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 567
    .line 568
    .line 569
    new-instance v4, Lxz;

    .line 570
    .line 571
    invoke-direct {v4, v1}, Lxz;-><init>(Lqz;)V

    .line 572
    .line 573
    .line 574
    return-object v4

    .line 575
    :pswitch_a
    new-instance v4, Lta;

    .line 576
    .line 577
    invoke-direct {v4}, Lta;-><init>()V

    .line 578
    .line 579
    .line 580
    return-object v4

    .line 581
    :pswitch_b
    iget-object v0, v0, Lsn;->c:Laxn;

    .line 582
    .line 583
    new-instance v1, Lya;

    .line 584
    .line 585
    invoke-virtual {v0}, Laxn;->r()Lya;

    .line 586
    .line 587
    .line 588
    move-result-object v0

    .line 589
    invoke-direct {v1, v0, v4}, Lya;-><init>(Ljava/lang/Object;[B)V

    .line 590
    .line 591
    .line 592
    move-object v4, v1

    .line 593
    return-object v4

    .line 594
    :pswitch_c
    iget-object v1, v0, Lsn;->a:Lso;

    .line 595
    .line 596
    iget-object v0, v0, Lsn;->c:Laxn;

    .line 597
    .line 598
    iget-object v2, v1, Lso;->w:Labug;

    .line 599
    .line 600
    new-instance v3, Lxv;

    .line 601
    .line 602
    invoke-virtual {v1}, Lso;->a()Lrl;

    .line 603
    .line 604
    .line 605
    move-result-object v4

    .line 606
    invoke-virtual {v0}, Laxn;->r()Lya;

    .line 607
    .line 608
    .line 609
    move-result-object v5

    .line 610
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 611
    .line 612
    .line 613
    move-result-object v0

    .line 614
    move-object v6, v0

    .line 615
    check-cast v6, Lya;

    .line 616
    .line 617
    iget-object v0, v1, Lso;->x:Labug;

    .line 618
    .line 619
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 620
    .line 621
    .line 622
    move-result-object v0

    .line 623
    move-object v7, v0

    .line 624
    check-cast v7, Lta;

    .line 625
    .line 626
    iget-object v0, v1, Lso;->j:Labug;

    .line 627
    .line 628
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 629
    .line 630
    .line 631
    move-result-object v0

    .line 632
    move-object v8, v0

    .line 633
    check-cast v8, Laalt;

    .line 634
    .line 635
    invoke-direct/range {v3 .. v8}, Lxv;-><init>(Lrl;Lya;Lya;Lta;Laalt;)V

    .line 636
    .line 637
    .line 638
    goto/16 :goto_3

    .line 639
    .line 640
    :pswitch_d
    new-instance v4, Lxs;

    .line 641
    .line 642
    invoke-direct {v4}, Lxs;-><init>()V

    .line 643
    .line 644
    .line 645
    return-object v4

    .line 646
    :pswitch_e
    iget-object v0, v0, Lsn;->a:Lso;

    .line 647
    .line 648
    iget-object v1, v0, Lso;->d:Labug;

    .line 649
    .line 650
    new-instance v4, Lvx;

    .line 651
    .line 652
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 653
    .line 654
    .line 655
    move-result-object v1

    .line 656
    check-cast v1, Lzk;

    .line 657
    .line 658
    iget-object v0, v0, Lso;->l:Labug;

    .line 659
    .line 660
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 661
    .line 662
    .line 663
    move-result-object v0

    .line 664
    check-cast v0, Lup;

    .line 665
    .line 666
    invoke-direct {v4, v1, v0}, Lvx;-><init>(Lzk;Lup;)V

    .line 667
    .line 668
    .line 669
    return-object v4

    .line 670
    :pswitch_f
    new-instance v0, Lapc;

    .line 671
    .line 672
    invoke-direct {v0, v4}, Lapc;-><init>([B)V

    .line 673
    .line 674
    .line 675
    move-object v4, v0

    .line 676
    return-object v4

    .line 677
    :pswitch_10
    iget-object v0, v0, Lsn;->a:Lso;

    .line 678
    .line 679
    iget-object v1, v0, Lso;->q:Labug;

    .line 680
    .line 681
    new-instance v4, Lwk;

    .line 682
    .line 683
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 684
    .line 685
    .line 686
    move-result-object v1

    .line 687
    check-cast v1, Lvk;

    .line 688
    .line 689
    iget-object v2, v0, Lso;->j:Labug;

    .line 690
    .line 691
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 692
    .line 693
    .line 694
    move-result-object v2

    .line 695
    check-cast v2, Laalt;

    .line 696
    .line 697
    iget-object v0, v0, Lso;->s:Labug;

    .line 698
    .line 699
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 700
    .line 701
    .line 702
    move-result-object v0

    .line 703
    check-cast v0, Lapc;

    .line 704
    .line 705
    invoke-direct {v4, v1, v2, v0}, Lwk;-><init>(Lvk;Laalt;Lapc;)V

    .line 706
    .line 707
    .line 708
    return-object v4

    .line 709
    :pswitch_11
    iget-object v0, v0, Lsn;->a:Lso;

    .line 710
    .line 711
    iget-object v1, v0, Lso;->e:Labug;

    .line 712
    .line 713
    new-instance v4, Lvl;

    .line 714
    .line 715
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 716
    .line 717
    .line 718
    move-result-object v1

    .line 719
    check-cast v1, Lth;

    .line 720
    .line 721
    iget-object v2, v0, Lso;->i:Labug;

    .line 722
    .line 723
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 724
    .line 725
    .line 726
    move-result-object v2

    .line 727
    check-cast v2, Laxn;

    .line 728
    .line 729
    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 730
    .line 731
    .line 732
    invoke-virtual {v2}, Laxn;->t()Lya;

    .line 733
    .line 734
    .line 735
    move-result-object v2

    .line 736
    const-class v3, Landroidx/camera/camera2/compat/quirk/AfRegionFlipHorizontallyQuirk;

    .line 737
    .line 738
    invoke-virtual {v2, v3}, Lya;->m(Ljava/lang/Class;)Z

    .line 739
    .line 740
    .line 741
    iget-object v2, v0, Lso;->k:Labug;

    .line 742
    .line 743
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 744
    .line 745
    .line 746
    move-result-object v2

    .line 747
    check-cast v2, Lwb;

    .line 748
    .line 749
    iget-object v3, v0, Lso;->j:Labug;

    .line 750
    .line 751
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 752
    .line 753
    .line 754
    move-result-object v3

    .line 755
    check-cast v3, Laalt;

    .line 756
    .line 757
    invoke-virtual {v0}, Lso;->a()Lrl;

    .line 758
    .line 759
    .line 760
    invoke-direct {v4, v1, v2, v3}, Lvl;-><init>(Lth;Lwb;Laalt;)V

    .line 761
    .line 762
    .line 763
    return-object v4

    .line 764
    :pswitch_12
    iget-object v0, v0, Lsn;->a:Lso;

    .line 765
    .line 766
    iget-object v1, v0, Lso;->e:Labug;

    .line 767
    .line 768
    new-instance v4, Lwn;

    .line 769
    .line 770
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 771
    .line 772
    .line 773
    move-result-object v1

    .line 774
    check-cast v1, Lth;

    .line 775
    .line 776
    iget-object v2, v0, Lso;->k:Labug;

    .line 777
    .line 778
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 779
    .line 780
    .line 781
    move-result-object v2

    .line 782
    check-cast v2, Lwb;

    .line 783
    .line 784
    iget-object v0, v0, Lso;->j:Labug;

    .line 785
    .line 786
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 787
    .line 788
    .line 789
    move-result-object v0

    .line 790
    check-cast v0, Laalt;

    .line 791
    .line 792
    invoke-direct {v4, v1, v2, v0}, Lwn;-><init>(Lth;Lwb;Laalt;)V

    .line 793
    .line 794
    .line 795
    return-object v4

    .line 796
    :pswitch_13
    iget-object v0, v0, Lsn;->a:Lso;

    .line 797
    .line 798
    iget-object v1, v0, Lso;->e:Labug;

    .line 799
    .line 800
    new-instance v4, Lvk;

    .line 801
    .line 802
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 803
    .line 804
    .line 805
    move-result-object v1

    .line 806
    move-object v5, v1

    .line 807
    check-cast v5, Lth;

    .line 808
    .line 809
    iget-object v1, v0, Lso;->k:Labug;

    .line 810
    .line 811
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 812
    .line 813
    .line 814
    move-result-object v1

    .line 815
    move-object v6, v1

    .line 816
    check-cast v6, Lwb;

    .line 817
    .line 818
    iget-object v1, v0, Lso;->j:Labug;

    .line 819
    .line 820
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 821
    .line 822
    .line 823
    move-result-object v1

    .line 824
    move-object v7, v1

    .line 825
    check-cast v7, Laalt;

    .line 826
    .line 827
    iget-object v1, v0, Lso;->p:Labug;

    .line 828
    .line 829
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 830
    .line 831
    .line 832
    move-result-object v1

    .line 833
    move-object v8, v1

    .line 834
    check-cast v8, Lwn;

    .line 835
    .line 836
    iget-object v0, v0, Lso;->i:Labug;

    .line 837
    .line 838
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 839
    .line 840
    .line 841
    move-result-object v0

    .line 842
    check-cast v0, Laxn;

    .line 843
    .line 844
    invoke-static {v0, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 845
    .line 846
    .line 847
    invoke-virtual {v0}, Laxn;->t()Lya;

    .line 848
    .line 849
    .line 850
    move-result-object v0

    .line 851
    const-class v1, Landroidx/camera/camera2/compat/quirk/TorchFlashRequiredFor3aUpdateQuirk;

    .line 852
    .line 853
    invoke-virtual {v0, v1}, Lya;->m(Ljava/lang/Class;)Z

    .line 854
    .line 855
    .line 856
    move-result v0

    .line 857
    if-eqz v0, :cond_0

    .line 858
    .line 859
    sget-object v0, Lsg;->a:Lsg;

    .line 860
    .line 861
    goto :goto_0

    .line 862
    :cond_0
    sget-object v0, Lsg;->b:Lsg;

    .line 863
    .line 864
    :goto_0
    move-object v9, v0

    .line 865
    invoke-direct/range {v4 .. v9}, Lvk;-><init>(Lth;Lwb;Laalt;Lwn;Lsf;)V

    .line 866
    .line 867
    .line 868
    return-object v4

    .line 869
    :pswitch_14
    iget-object v0, v0, Lsn;->a:Lso;

    .line 870
    .line 871
    iget-object v1, v0, Lso;->e:Labug;

    .line 872
    .line 873
    new-instance v4, Lrg;

    .line 874
    .line 875
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 876
    .line 877
    .line 878
    move-result-object v1

    .line 879
    check-cast v1, Lth;

    .line 880
    .line 881
    iget-object v2, v0, Lso;->j:Labug;

    .line 882
    .line 883
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 884
    .line 885
    .line 886
    move-result-object v2

    .line 887
    check-cast v2, Laalt;

    .line 888
    .line 889
    iget-object v0, v0, Lso;->l:Labug;

    .line 890
    .line 891
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 892
    .line 893
    .line 894
    move-result-object v0

    .line 895
    check-cast v0, Lup;

    .line 896
    .line 897
    invoke-direct {v4, v1, v2, v0}, Lrg;-><init>(Lth;Laalt;Lup;)V

    .line 898
    .line 899
    .line 900
    return-object v4

    .line 901
    :pswitch_15
    iget-object v0, v0, Lsn;->a:Lso;

    .line 902
    .line 903
    iget-object v0, v0, Lso;->n:Labug;

    .line 904
    .line 905
    new-instance v4, Lvb;

    .line 906
    .line 907
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 908
    .line 909
    .line 910
    move-result-object v0

    .line 911
    check-cast v0, Lrg;

    .line 912
    .line 913
    invoke-direct {v4, v0}, Lvb;-><init>(Lrg;)V

    .line 914
    .line 915
    .line 916
    return-object v4

    .line 917
    :pswitch_16
    new-instance v4, Lup;

    .line 918
    .line 919
    invoke-direct {v4}, Lup;-><init>()V

    .line 920
    .line 921
    .line 922
    return-object v4

    .line 923
    :pswitch_17
    iget-object v1, v0, Lsn;->a:Lso;

    .line 924
    .line 925
    iget-object v0, v0, Lsn;->c:Laxn;

    .line 926
    .line 927
    iget-object v0, v0, Laxn;->c:Ljava/lang/Object;

    .line 928
    .line 929
    check-cast v0, Lagb;

    .line 930
    .line 931
    iget-object v0, v0, Lagb;->f:Ljava/lang/Object;

    .line 932
    .line 933
    check-cast v0, Laqp;

    .line 934
    .line 935
    iget-object v0, v0, Laqp;->a:Ljava/util/concurrent/Executor;

    .line 936
    .line 937
    invoke-static {v0}, Lacyo;->aN(Ljava/util/concurrent/Executor;)Ladcf;

    .line 938
    .line 939
    .line 940
    move-result-object v2

    .line 941
    new-instance v3, Ladfb;

    .line 942
    .line 943
    invoke-direct {v3, v4}, Laddu;-><init>(Ladds;)V

    .line 944
    .line 945
    .line 946
    invoke-static {v3, v2}, Lzws;->G(Lacwa;Lacwc;)Lacwc;

    .line 947
    .line 948
    .line 949
    move-result-object v2

    .line 950
    iget-object v1, v1, Lso;->a:Lsl;

    .line 951
    .line 952
    iget-object v1, v1, Lsl;->a:Ljava/lang/Object;

    .line 953
    .line 954
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 955
    .line 956
    .line 957
    move-result-object v1

    .line 958
    new-instance v3, Ladch;

    .line 959
    .line 960
    const-string v4, "CXCP-UseCase-"

    .line 961
    .line 962
    invoke-virtual {v4, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 963
    .line 964
    .line 965
    move-result-object v1

    .line 966
    invoke-direct {v3, v1}, Ladch;-><init>(Ljava/lang/String;)V

    .line 967
    .line 968
    .line 969
    invoke-interface {v2, v3}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 970
    .line 971
    .line 972
    move-result-object v1

    .line 973
    invoke-static {v1}, Ladcl;->g(Lacwc;)Ladci;

    .line 974
    .line 975
    .line 976
    move-result-object v1

    .line 977
    new-instance v4, Laalt;

    .line 978
    .line 979
    invoke-direct {v4, v1, v0}, Laalt;-><init>(Ladci;Ljava/util/concurrent/Executor;)V

    .line 980
    .line 981
    .line 982
    return-object v4

    .line 983
    :pswitch_18
    iget-object v0, v0, Lsn;->a:Lso;

    .line 984
    .line 985
    iget-object v0, v0, Lso;->d:Labug;

    .line 986
    .line 987
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 988
    .line 989
    .line 990
    move-result-object v0

    .line 991
    check-cast v0, Lzk;

    .line 992
    .line 993
    if-eqz v0, :cond_4

    .line 994
    .line 995
    sget-object v1, Landroid/hardware/camera2/CameraCharacteristics;->SCALER_STREAM_CONFIGURATION_MAP:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 996
    .line 997
    const-string v2, "SCALER_STREAM_CONFIGURATION_MAP"

    .line 998
    .line 999
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1000
    .line 1001
    .line 1002
    invoke-interface {v0, v1}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 1003
    .line 1004
    .line 1005
    move-result-object v0

    .line 1006
    move-object v4, v0

    .line 1007
    check-cast v4, Landroid/hardware/camera2/params/StreamConfigurationMap;

    .line 1008
    .line 1009
    return-object v4

    .line 1010
    :pswitch_19
    iget-object v0, v0, Lsn;->a:Lso;

    .line 1011
    .line 1012
    iget-object v1, v0, Lso;->g:Labug;

    .line 1013
    .line 1014
    new-instance v4, Lagb;

    .line 1015
    .line 1016
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 1017
    .line 1018
    .line 1019
    move-result-object v1

    .line 1020
    check-cast v1, Landroid/hardware/camera2/params/StreamConfigurationMap;

    .line 1021
    .line 1022
    iget-object v0, v0, Lso;->d:Labug;

    .line 1023
    .line 1024
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 1025
    .line 1026
    .line 1027
    move-result-object v0

    .line 1028
    check-cast v0, Lzk;

    .line 1029
    .line 1030
    invoke-direct {v4, v1, v0}, Lagb;-><init>(Landroid/hardware/camera2/params/StreamConfigurationMap;Lzk;)V

    .line 1031
    .line 1032
    .line 1033
    return-object v4

    .line 1034
    :pswitch_1a
    iget-object v0, v0, Lsn;->a:Lso;

    .line 1035
    .line 1036
    iget-object v1, v0, Lso;->d:Labug;

    .line 1037
    .line 1038
    new-instance v4, Laxn;

    .line 1039
    .line 1040
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 1041
    .line 1042
    .line 1043
    move-result-object v1

    .line 1044
    check-cast v1, Lzk;

    .line 1045
    .line 1046
    iget-object v0, v0, Lso;->h:Labug;

    .line 1047
    .line 1048
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 1049
    .line 1050
    .line 1051
    move-result-object v0

    .line 1052
    check-cast v0, Lagb;

    .line 1053
    .line 1054
    invoke-direct {v4, v1, v0}, Laxn;-><init>(Lzk;Lagb;)V

    .line 1055
    .line 1056
    .line 1057
    return-object v4

    .line 1058
    :pswitch_1b
    iget-object v0, v0, Lsn;->a:Lso;

    .line 1059
    .line 1060
    iget-object v1, v0, Lso;->e:Labug;

    .line 1061
    .line 1062
    new-instance v4, Lwb;

    .line 1063
    .line 1064
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 1065
    .line 1066
    .line 1067
    move-result-object v1

    .line 1068
    check-cast v1, Lth;

    .line 1069
    .line 1070
    iget-object v2, v0, Lso;->i:Labug;

    .line 1071
    .line 1072
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 1073
    .line 1074
    .line 1075
    move-result-object v2

    .line 1076
    check-cast v2, Laxn;

    .line 1077
    .line 1078
    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1079
    .line 1080
    .line 1081
    invoke-virtual {v2}, Laxn;->t()Lya;

    .line 1082
    .line 1083
    .line 1084
    move-result-object v2

    .line 1085
    const-class v3, Landroidx/camera/camera2/compat/quirk/ImageCaptureFailWithAutoFlashQuirk;

    .line 1086
    .line 1087
    invoke-virtual {v2, v3}, Lya;->m(Ljava/lang/Class;)Z

    .line 1088
    .line 1089
    .line 1090
    move-result v2

    .line 1091
    sget-object v3, Lro;->a:Lya;

    .line 1092
    .line 1093
    const-class v3, Landroidx/camera/camera2/compat/quirk/CrashWhenTakingPhotoWithAutoFlashAEModeQuirk;

    .line 1094
    .line 1095
    invoke-static {v3}, Lro;->a(Ljava/lang/Class;)Lase;

    .line 1096
    .line 1097
    .line 1098
    move-result-object v3

    .line 1099
    if-nez v3, :cond_1

    .line 1100
    .line 1101
    if-nez v2, :cond_1

    .line 1102
    .line 1103
    sget-object v2, Lrx;->a:Lrx;

    .line 1104
    .line 1105
    goto :goto_1

    .line 1106
    :cond_1
    sget-object v2, Lrx;->b:Lrx;

    .line 1107
    .line 1108
    :goto_1
    iget-object v0, v0, Lso;->j:Labug;

    .line 1109
    .line 1110
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 1111
    .line 1112
    .line 1113
    move-result-object v0

    .line 1114
    check-cast v0, Laalt;

    .line 1115
    .line 1116
    invoke-direct {v4, v1, v2, v0}, Lwb;-><init>(Lth;Lrq;Laalt;)V

    .line 1117
    .line 1118
    .line 1119
    return-object v4

    .line 1120
    :pswitch_1c
    iget-object v0, v0, Lsn;->a:Lso;

    .line 1121
    .line 1122
    iget-object v1, v0, Lso;->d:Labug;

    .line 1123
    .line 1124
    new-instance v4, Lvp;

    .line 1125
    .line 1126
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 1127
    .line 1128
    .line 1129
    move-result-object v1

    .line 1130
    check-cast v1, Lzk;

    .line 1131
    .line 1132
    iget-object v2, v0, Lso;->k:Labug;

    .line 1133
    .line 1134
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 1135
    .line 1136
    .line 1137
    move-result-object v2

    .line 1138
    check-cast v2, Lwb;

    .line 1139
    .line 1140
    iget-object v3, v0, Lso;->j:Labug;

    .line 1141
    .line 1142
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 1143
    .line 1144
    .line 1145
    move-result-object v3

    .line 1146
    check-cast v3, Laalt;

    .line 1147
    .line 1148
    iget-object v0, v0, Lso;->l:Labug;

    .line 1149
    .line 1150
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 1151
    .line 1152
    .line 1153
    move-result-object v0

    .line 1154
    check-cast v0, Lup;

    .line 1155
    .line 1156
    invoke-direct {v4, v1, v2, v3, v0}, Lvp;-><init>(Lzk;Lwb;Laalt;Lup;)V

    .line 1157
    .line 1158
    .line 1159
    return-object v4

    .line 1160
    :pswitch_1d
    iget-object v1, v0, Lsn;->c:Laxn;

    .line 1161
    .line 1162
    iget-object v0, v0, Lsn;->a:Lso;

    .line 1163
    .line 1164
    iget-object v1, v1, Laxn;->c:Ljava/lang/Object;

    .line 1165
    .line 1166
    check-cast v1, Lagb;

    .line 1167
    .line 1168
    invoke-static {v1}, Lsk;->c(Lagb;)Lzq;

    .line 1169
    .line 1170
    .line 1171
    move-result-object v1

    .line 1172
    iget-object v0, v0, Lso;->a:Lsl;

    .line 1173
    .line 1174
    :try_start_0
    invoke-virtual {v1}, Lzq;->e()Lya;

    .line 1175
    .line 1176
    .line 1177
    move-result-object v1

    .line 1178
    iget-object v0, v0, Lsl;->a:Ljava/lang/Object;

    .line 1179
    .line 1180
    check-cast v0, Ljava/lang/String;

    .line 1181
    .line 1182
    invoke-static {v1, v0}, Ljz;->aa(Lya;Ljava/lang/String;)Lzk;

    .line 1183
    .line 1184
    .line 1185
    move-result-object v4
    :try_end_0
    .catch Laab; {:try_start_0 .. :try_end_0} :catch_0

    .line 1186
    return-object v4

    .line 1187
    :catch_0
    const/4 v0, 0x6

    .line 1188
    const-string v1, "CXCP"

    .line 1189
    .line 1190
    invoke-static {v1, v0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 1191
    .line 1192
    .line 1193
    move-result v0

    .line 1194
    if-eqz v0, :cond_4

    .line 1195
    .line 1196
    const-string v0, "Failed to inject camera metadata: Do Not Disturb mode is on."

    .line 1197
    .line 1198
    invoke-static {v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 1199
    .line 1200
    .line 1201
    return-object v4

    .line 1202
    :pswitch_1e
    iget-object v0, v0, Lsn;->a:Lso;

    .line 1203
    .line 1204
    iget-object v1, v0, Lso;->d:Labug;

    .line 1205
    .line 1206
    new-instance v4, Ltg;

    .line 1207
    .line 1208
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 1209
    .line 1210
    .line 1211
    move-result-object v1

    .line 1212
    check-cast v1, Lzk;

    .line 1213
    .line 1214
    iget-object v0, v0, Lso;->a:Lsl;

    .line 1215
    .line 1216
    invoke-direct {v4, v0, v1}, Ltg;-><init>(Lsl;Lzk;)V

    .line 1217
    .line 1218
    .line 1219
    return-object v4

    .line 1220
    :pswitch_1f
    iget-object v0, v0, Lsn;->a:Lso;

    .line 1221
    .line 1222
    iget-object v0, v0, Lso;->e:Labug;

    .line 1223
    .line 1224
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 1225
    .line 1226
    .line 1227
    move-result-object v0

    .line 1228
    check-cast v0, Lth;

    .line 1229
    .line 1230
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1231
    .line 1232
    .line 1233
    new-instance v4, Lqv;

    .line 1234
    .line 1235
    invoke-direct {v4, v0}, Lqv;-><init>(Lth;)V

    .line 1236
    .line 1237
    .line 1238
    return-object v4

    .line 1239
    :pswitch_20
    iget-object v1, v0, Lsn;->c:Laxn;

    .line 1240
    .line 1241
    iget-object v0, v0, Lsn;->a:Lso;

    .line 1242
    .line 1243
    new-instance v4, Lvlw;

    .line 1244
    .line 1245
    invoke-direct {v4, v1, v0}, Lvlw;-><init>(Laxn;Lso;)V

    .line 1246
    .line 1247
    .line 1248
    return-object v4

    .line 1249
    :pswitch_21
    iget-object v1, v0, Lsn;->c:Laxn;

    .line 1250
    .line 1251
    iget-object v0, v0, Lsn;->a:Lso;

    .line 1252
    .line 1253
    iget-object v2, v1, Laxn;->c:Ljava/lang/Object;

    .line 1254
    .line 1255
    new-instance v3, Lxl;

    .line 1256
    .line 1257
    check-cast v2, Lagb;

    .line 1258
    .line 1259
    invoke-static {v2}, Lsk;->c(Lagb;)Lzq;

    .line 1260
    .line 1261
    .line 1262
    move-result-object v4

    .line 1263
    iget-object v5, v0, Lso;->f:Labug;

    .line 1264
    .line 1265
    invoke-interface {v5}, Labug;->get()Ljava/lang/Object;

    .line 1266
    .line 1267
    .line 1268
    move-result-object v5

    .line 1269
    move-object v7, v5

    .line 1270
    check-cast v7, Lqu;

    .line 1271
    .line 1272
    iget-object v5, v0, Lso;->m:Labug;

    .line 1273
    .line 1274
    invoke-interface {v5}, Labug;->get()Ljava/lang/Object;

    .line 1275
    .line 1276
    .line 1277
    move-result-object v6

    .line 1278
    move-object v8, v6

    .line 1279
    check-cast v8, Lvp;

    .line 1280
    .line 1281
    new-instance v6, Ljava/util/ArrayList;

    .line 1282
    .line 1283
    const/16 v9, 0xa

    .line 1284
    .line 1285
    invoke-direct {v6, v9}, Ljava/util/ArrayList;-><init>(I)V

    .line 1286
    .line 1287
    .line 1288
    iget-object v9, v0, Lso;->o:Labug;

    .line 1289
    .line 1290
    invoke-interface {v9}, Labug;->get()Ljava/lang/Object;

    .line 1291
    .line 1292
    .line 1293
    move-result-object v9

    .line 1294
    invoke-static {v9, v6}, Laake;->a(Ljava/lang/Object;Ljava/util/List;)V

    .line 1295
    .line 1296
    .line 1297
    iget-object v9, v0, Lso;->q:Labug;

    .line 1298
    .line 1299
    invoke-interface {v9}, Labug;->get()Ljava/lang/Object;

    .line 1300
    .line 1301
    .line 1302
    move-result-object v9

    .line 1303
    invoke-static {v9, v6}, Laake;->a(Ljava/lang/Object;Ljava/util/List;)V

    .line 1304
    .line 1305
    .line 1306
    iget-object v9, v0, Lso;->r:Labug;

    .line 1307
    .line 1308
    invoke-interface {v9}, Labug;->get()Ljava/lang/Object;

    .line 1309
    .line 1310
    .line 1311
    move-result-object v9

    .line 1312
    invoke-static {v9, v6}, Laake;->a(Ljava/lang/Object;Ljava/util/List;)V

    .line 1313
    .line 1314
    .line 1315
    iget-object v9, v0, Lso;->k:Labug;

    .line 1316
    .line 1317
    invoke-interface {v9}, Labug;->get()Ljava/lang/Object;

    .line 1318
    .line 1319
    .line 1320
    move-result-object v9

    .line 1321
    invoke-static {v9, v6}, Laake;->a(Ljava/lang/Object;Ljava/util/List;)V

    .line 1322
    .line 1323
    .line 1324
    iget-object v9, v0, Lso;->t:Labug;

    .line 1325
    .line 1326
    invoke-interface {v9}, Labug;->get()Ljava/lang/Object;

    .line 1327
    .line 1328
    .line 1329
    move-result-object v9

    .line 1330
    invoke-static {v9, v6}, Laake;->a(Ljava/lang/Object;Ljava/util/List;)V

    .line 1331
    .line 1332
    .line 1333
    iget-object v9, v0, Lso;->p:Labug;

    .line 1334
    .line 1335
    invoke-interface {v9}, Labug;->get()Ljava/lang/Object;

    .line 1336
    .line 1337
    .line 1338
    move-result-object v9

    .line 1339
    invoke-static {v9, v6}, Laake;->a(Ljava/lang/Object;Ljava/util/List;)V

    .line 1340
    .line 1341
    .line 1342
    invoke-interface {v5}, Labug;->get()Ljava/lang/Object;

    .line 1343
    .line 1344
    .line 1345
    move-result-object v5

    .line 1346
    invoke-static {v5, v6}, Laake;->a(Ljava/lang/Object;Ljava/util/List;)V

    .line 1347
    .line 1348
    .line 1349
    iget-object v5, v0, Lso;->u:Labug;

    .line 1350
    .line 1351
    invoke-interface {v5}, Labug;->get()Ljava/lang/Object;

    .line 1352
    .line 1353
    .line 1354
    move-result-object v5

    .line 1355
    invoke-static {v5, v6}, Laake;->a(Ljava/lang/Object;Ljava/util/List;)V

    .line 1356
    .line 1357
    .line 1358
    iget-object v5, v0, Lso;->v:Labug;

    .line 1359
    .line 1360
    invoke-interface {v5}, Labug;->get()Ljava/lang/Object;

    .line 1361
    .line 1362
    .line 1363
    move-result-object v5

    .line 1364
    invoke-static {v5, v6}, Laake;->a(Ljava/lang/Object;Ljava/util/List;)V

    .line 1365
    .line 1366
    .line 1367
    iget-object v5, v0, Lso;->y:Labug;

    .line 1368
    .line 1369
    invoke-interface {v5}, Labug;->get()Ljava/lang/Object;

    .line 1370
    .line 1371
    .line 1372
    move-result-object v5

    .line 1373
    invoke-static {v5, v6}, Laake;->a(Ljava/lang/Object;Ljava/util/List;)V

    .line 1374
    .line 1375
    .line 1376
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    .line 1377
    .line 1378
    .line 1379
    move-result v5

    .line 1380
    if-eqz v5, :cond_2

    .line 1381
    .line 1382
    sget-object v5, Ljava/util/Collections;->EMPTY_SET:Ljava/util/Set;

    .line 1383
    .line 1384
    goto :goto_2

    .line 1385
    :cond_2
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 1386
    .line 1387
    .line 1388
    move-result v5

    .line 1389
    const/4 v9, 0x1

    .line 1390
    if-ne v5, v9, :cond_3

    .line 1391
    .line 1392
    const/4 v5, 0x0

    .line 1393
    invoke-interface {v6, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1394
    .line 1395
    .line 1396
    move-result-object v5

    .line 1397
    invoke-static {v5}, Ljava/util/Collections;->singleton(Ljava/lang/Object;)Ljava/util/Set;

    .line 1398
    .line 1399
    .line 1400
    move-result-object v5

    .line 1401
    goto :goto_2

    .line 1402
    :cond_3
    new-instance v5, Ljava/util/HashSet;

    .line 1403
    .line 1404
    invoke-direct {v5, v6}, Ljava/util/HashSet;-><init>(Ljava/util/Collection;)V

    .line 1405
    .line 1406
    .line 1407
    invoke-static {v5}, Lj$/util/DesugarCollections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;

    .line 1408
    .line 1409
    .line 1410
    move-result-object v5

    .line 1411
    :goto_2
    move-object v9, v5

    .line 1412
    iget-object v6, v0, Lso;->c:Labug;

    .line 1413
    .line 1414
    iget-object v5, v2, Lagb;->a:Ljava/lang/Object;

    .line 1415
    .line 1416
    iget-object v10, v0, Lso;->A:Labug;

    .line 1417
    .line 1418
    invoke-interface {v10}, Labug;->get()Ljava/lang/Object;

    .line 1419
    .line 1420
    .line 1421
    move-result-object v10

    .line 1422
    check-cast v10, Lxz;

    .line 1423
    .line 1424
    iget-object v11, v0, Lso;->B:Labug;

    .line 1425
    .line 1426
    invoke-interface {v11}, Labug;->get()Ljava/lang/Object;

    .line 1427
    .line 1428
    .line 1429
    move-result-object v11

    .line 1430
    check-cast v11, Lpn;

    .line 1431
    .line 1432
    iget-object v12, v0, Lso;->C:Labug;

    .line 1433
    .line 1434
    iget-object v13, v0, Lso;->I:Labug;

    .line 1435
    .line 1436
    iget-object v14, v0, Lso;->F:Labug;

    .line 1437
    .line 1438
    invoke-interface {v14}, Labug;->get()Ljava/lang/Object;

    .line 1439
    .line 1440
    .line 1441
    move-result-object v14

    .line 1442
    check-cast v14, Lare;

    .line 1443
    .line 1444
    iget-object v15, v0, Lso;->e:Labug;

    .line 1445
    .line 1446
    invoke-interface {v15}, Labug;->get()Ljava/lang/Object;

    .line 1447
    .line 1448
    .line 1449
    move-result-object v15

    .line 1450
    check-cast v15, Lth;

    .line 1451
    .line 1452
    move-object/from16 v16, v1

    .line 1453
    .line 1454
    iget-object v1, v2, Lagb;->c:Ljava/lang/Object;

    .line 1455
    .line 1456
    move-object/from16 v17, v1

    .line 1457
    .line 1458
    iget-object v1, v0, Lso;->J:Labug;

    .line 1459
    .line 1460
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 1461
    .line 1462
    .line 1463
    move-result-object v1

    .line 1464
    check-cast v1, Ltb;

    .line 1465
    .line 1466
    iget-object v0, v0, Lso;->H:Labug;

    .line 1467
    .line 1468
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 1469
    .line 1470
    .line 1471
    move-result-object v0

    .line 1472
    move-object/from16 v18, v0

    .line 1473
    .line 1474
    check-cast v18, Lqr;

    .line 1475
    .line 1476
    invoke-static {v2}, Lsk;->b(Lagb;)Landroid/content/Context;

    .line 1477
    .line 1478
    .line 1479
    invoke-virtual/range {v16 .. v16}, Laxn;->o()Lva;

    .line 1480
    .line 1481
    .line 1482
    move-result-object v19

    .line 1483
    move-object/from16 v16, v17

    .line 1484
    .line 1485
    check-cast v16, Lalb;

    .line 1486
    .line 1487
    check-cast v5, Lpd;

    .line 1488
    .line 1489
    move-object/from16 v17, v1

    .line 1490
    .line 1491
    invoke-direct/range {v3 .. v19}, Lxl;-><init>(Lzq;Lpd;Lactd;Lqu;Lvp;Ljava/util/Set;Lxz;Lpn;Lactd;Lactd;Lare;Lth;Lalb;Ltb;Lqr;Lva;)V

    .line 1492
    .line 1493
    .line 1494
    :goto_3
    move-object v4, v3

    .line 1495
    goto :goto_5

    .line 1496
    :pswitch_22
    iget-object v0, v0, Lsn;->a:Lso;

    .line 1497
    .line 1498
    iget-object v1, v0, Lso;->K:Labug;

    .line 1499
    .line 1500
    new-instance v2, Lpj;

    .line 1501
    .line 1502
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 1503
    .line 1504
    .line 1505
    move-result-object v1

    .line 1506
    move-object v4, v1

    .line 1507
    check-cast v4, Lxl;

    .line 1508
    .line 1509
    iget-object v1, v0, Lso;->I:Labug;

    .line 1510
    .line 1511
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 1512
    .line 1513
    .line 1514
    move-result-object v1

    .line 1515
    move-object v5, v1

    .line 1516
    check-cast v5, Laqd;

    .line 1517
    .line 1518
    iget-object v1, v0, Lso;->L:Labug;

    .line 1519
    .line 1520
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 1521
    .line 1522
    .line 1523
    move-result-object v1

    .line 1524
    move-object v6, v1

    .line 1525
    check-cast v6, Lapz;

    .line 1526
    .line 1527
    iget-object v1, v0, Lso;->j:Labug;

    .line 1528
    .line 1529
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 1530
    .line 1531
    .line 1532
    move-result-object v1

    .line 1533
    move-object v7, v1

    .line 1534
    check-cast v7, Laalt;

    .line 1535
    .line 1536
    iget-object v1, v0, Lso;->B:Labug;

    .line 1537
    .line 1538
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 1539
    .line 1540
    .line 1541
    move-result-object v1

    .line 1542
    move-object v8, v1

    .line 1543
    check-cast v8, Lpn;

    .line 1544
    .line 1545
    iget-object v3, v0, Lso;->a:Lsl;

    .line 1546
    .line 1547
    invoke-direct/range {v2 .. v8}, Lpj;-><init>(Lsl;Lxl;Laqd;Lapz;Laalt;Lpn;)V

    .line 1548
    .line 1549
    .line 1550
    :goto_4
    move-object v4, v2

    .line 1551
    :cond_4
    :goto_5
    return-object v4

    .line 1552
    nop

    .line 1553
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_22
        :pswitch_21
        :pswitch_20
        :pswitch_1f
        :pswitch_1e
        :pswitch_1d
        :pswitch_1c
        :pswitch_1b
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
