.class final Lsp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labug;


# instance fields
.field private final a:Lso;

.field private final b:Lsq;

.field private final c:I

.field private final d:Laxn;


# direct methods
.method public constructor <init>(Laxn;Lso;Lsq;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lsp;->d:Laxn;

    .line 5
    .line 6
    iput-object p2, p0, Lsp;->a:Lso;

    .line 7
    .line 8
    iput-object p3, p0, Lsp;->b:Lsq;

    .line 9
    .line 10
    iput p4, p0, Lsp;->c:I

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 14

    .line 1
    iget v0, p0, Lsp;->c:I

    .line 2
    .line 3
    const-string v1, "cameraQuirks"

    .line 4
    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lsp;->b:Lsq;

    .line 9
    .line 10
    iget-object p0, p0, Lsq;->a:Lst;

    .line 11
    .line 12
    iget-object v2, p0, Lst;->b:Lql;

    .line 13
    .line 14
    return-object v2

    .line 15
    :pswitch_0
    iget-object v0, p0, Lsp;->a:Lso;

    .line 16
    .line 17
    new-instance v2, Lxq;

    .line 18
    .line 19
    iget-object v3, v0, Lso;->j:Labug;

    .line 20
    .line 21
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    check-cast v3, Laalt;

    .line 26
    .line 27
    iget-object v4, p0, Lsp;->d:Laxn;

    .line 28
    .line 29
    iget-object v4, v4, Laxn;->c:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast v4, Lagb;

    .line 32
    .line 33
    invoke-static {v4}, Lsk;->c(Lagb;)Lzq;

    .line 34
    .line 35
    .line 36
    move-result-object v4

    .line 37
    iget-object v0, v0, Lso;->i:Labug;

    .line 38
    .line 39
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    check-cast v0, Laxn;

    .line 44
    .line 45
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {v0}, Laxn;->t()Lya;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    const-class v1, Landroidx/camera/camera2/compat/quirk/ConfigureSurfaceToSecondarySessionFailQuirk;

    .line 53
    .line 54
    invoke-virtual {v0, v1}, Lya;->m(Ljava/lang/Class;)Z

    .line 55
    .line 56
    .line 57
    move-result v1

    .line 58
    if-nez v1, :cond_0

    .line 59
    .line 60
    const-class v1, Landroidx/camera/camera2/compat/quirk/PreviewOrientationIncorrectQuirk;

    .line 61
    .line 62
    invoke-virtual {v0, v1}, Lya;->m(Ljava/lang/Class;)Z

    .line 63
    .line 64
    .line 65
    move-result v1

    .line 66
    if-nez v1, :cond_0

    .line 67
    .line 68
    const-class v1, Landroidx/camera/camera2/compat/quirk/TextureViewIsClosedQuirk;

    .line 69
    .line 70
    invoke-virtual {v0, v1}, Lya;->m(Ljava/lang/Class;)Z

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    if-nez v0, :cond_0

    .line 75
    .line 76
    sget-object v0, Lry;->a:Lry;

    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_0
    new-instance v0, Lrw;

    .line 80
    .line 81
    invoke-direct {v0}, Lrw;-><init>()V

    .line 82
    .line 83
    .line 84
    :goto_0
    iget-object p0, p0, Lsp;->b:Lsq;

    .line 85
    .line 86
    iget-object p0, p0, Lsq;->i:Labug;

    .line 87
    .line 88
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    check-cast p0, Lql;

    .line 93
    .line 94
    invoke-direct {v2, v3, v4, v0, p0}, Lxq;-><init>(Laalt;Lzq;Lru;Lql;)V

    .line 95
    .line 96
    .line 97
    return-object v2

    .line 98
    :pswitch_1
    iget-object v0, p0, Lsp;->a:Lso;

    .line 99
    .line 100
    new-instance v2, Lrr;

    .line 101
    .line 102
    iget-object v1, v0, Lso;->e:Labug;

    .line 103
    .line 104
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v1

    .line 108
    check-cast v1, Lth;

    .line 109
    .line 110
    iget-object p0, p0, Lsp;->b:Lsq;

    .line 111
    .line 112
    iget-object v0, v0, Lso;->p:Labug;

    .line 113
    .line 114
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    check-cast v0, Lwn;

    .line 119
    .line 120
    iget-object p0, p0, Lsq;->f:Labug;

    .line 121
    .line 122
    invoke-direct {v2, v1, p0, v0}, Lrr;-><init>(Lth;Lactd;Lwn;)V

    .line 123
    .line 124
    .line 125
    return-object v2

    .line 126
    :pswitch_2
    iget-object v0, p0, Lsp;->b:Lsq;

    .line 127
    .line 128
    new-instance v2, Lxk;

    .line 129
    .line 130
    iget-object v0, v0, Lsq;->b:Labug;

    .line 131
    .line 132
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object v0

    .line 136
    check-cast v0, Lsw;

    .line 137
    .line 138
    iget-object p0, p0, Lsp;->a:Lso;

    .line 139
    .line 140
    invoke-virtual {p0}, Lso;->b()Lsd;

    .line 141
    .line 142
    .line 143
    move-result-object p0

    .line 144
    invoke-direct {v2, v0, p0}, Lxk;-><init>(Lsw;Lsd;)V

    .line 145
    .line 146
    .line 147
    return-object v2

    .line 148
    :pswitch_3
    iget-object v0, p0, Lsp;->a:Lso;

    .line 149
    .line 150
    new-instance v1, Lvql;

    .line 151
    .line 152
    iget-object v2, v0, Lso;->e:Labug;

    .line 153
    .line 154
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    move-result-object v2

    .line 158
    check-cast v2, Lth;

    .line 159
    .line 160
    iget-object p0, p0, Lsp;->b:Lsq;

    .line 161
    .line 162
    iget-object p0, p0, Lsq;->b:Labug;

    .line 163
    .line 164
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    move-object v3, p0

    .line 169
    check-cast v3, Lsw;

    .line 170
    .line 171
    iget-object p0, v0, Lso;->f:Labug;

    .line 172
    .line 173
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    move-result-object p0

    .line 177
    move-object v4, p0

    .line 178
    check-cast v4, Lqu;

    .line 179
    .line 180
    iget-object p0, v0, Lso;->j:Labug;

    .line 181
    .line 182
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 183
    .line 184
    .line 185
    move-result-object p0

    .line 186
    move-object v5, p0

    .line 187
    check-cast v5, Laalt;

    .line 188
    .line 189
    invoke-virtual {v0}, Lso;->b()Lsd;

    .line 190
    .line 191
    .line 192
    move-result-object v6

    .line 193
    invoke-direct/range {v1 .. v6}, Lvql;-><init>(Lth;Lsw;Lqu;Laalt;Lsd;)V

    .line 194
    .line 195
    .line 196
    goto/16 :goto_3

    .line 197
    .line 198
    :pswitch_4
    iget-object v0, p0, Lsp;->b:Lsq;

    .line 199
    .line 200
    new-instance v2, Luj;

    .line 201
    .line 202
    iget-object v3, v0, Lsq;->d:Labug;

    .line 203
    .line 204
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 205
    .line 206
    .line 207
    move-result-object v3

    .line 208
    check-cast v3, Lvql;

    .line 209
    .line 210
    iget-object p0, p0, Lsp;->a:Lso;

    .line 211
    .line 212
    iget-object v4, p0, Lso;->q:Labug;

    .line 213
    .line 214
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 215
    .line 216
    .line 217
    move-result-object v4

    .line 218
    check-cast v4, Lvk;

    .line 219
    .line 220
    iget-object v5, p0, Lso;->p:Labug;

    .line 221
    .line 222
    invoke-interface {v5}, Labug;->get()Ljava/lang/Object;

    .line 223
    .line 224
    .line 225
    move-result-object v5

    .line 226
    check-cast v5, Lwn;

    .line 227
    .line 228
    iget-object v6, p0, Lso;->v:Labug;

    .line 229
    .line 230
    invoke-interface {v6}, Labug;->get()Ljava/lang/Object;

    .line 231
    .line 232
    .line 233
    move-result-object v6

    .line 234
    check-cast v6, Lxs;

    .line 235
    .line 236
    iget-object v7, p0, Lso;->j:Labug;

    .line 237
    .line 238
    invoke-interface {v7}, Labug;->get()Ljava/lang/Object;

    .line 239
    .line 240
    .line 241
    move-result-object v7

    .line 242
    check-cast v7, Laalt;

    .line 243
    .line 244
    iget-object v8, p0, Lso;->l:Labug;

    .line 245
    .line 246
    invoke-interface {v8}, Labug;->get()Ljava/lang/Object;

    .line 247
    .line 248
    .line 249
    move-result-object v8

    .line 250
    check-cast v8, Lup;

    .line 251
    .line 252
    iget-object v9, p0, Lso;->i:Labug;

    .line 253
    .line 254
    invoke-interface {v9}, Labug;->get()Ljava/lang/Object;

    .line 255
    .line 256
    .line 257
    move-result-object v9

    .line 258
    check-cast v9, Laxn;

    .line 259
    .line 260
    iget-object v10, p0, Lso;->M:Laxn;

    .line 261
    .line 262
    invoke-virtual {v10}, Laxn;->r()Lya;

    .line 263
    .line 264
    .line 265
    move-result-object v10

    .line 266
    iget-object v11, p0, Lso;->w:Labug;

    .line 267
    .line 268
    invoke-interface {v11}, Labug;->get()Ljava/lang/Object;

    .line 269
    .line 270
    .line 271
    move-result-object v11

    .line 272
    check-cast v11, Lya;

    .line 273
    .line 274
    invoke-static {v9, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 275
    .line 276
    .line 277
    const-string v1, "intrinsicZoomCalculator"

    .line 278
    .line 279
    invoke-static {v11, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 280
    .line 281
    .line 282
    invoke-virtual {v9}, Laxn;->t()Lya;

    .line 283
    .line 284
    .line 285
    move-result-object v1

    .line 286
    const-class v12, Landroidx/camera/camera2/compat/quirk/UseTorchAsFlashQuirk;

    .line 287
    .line 288
    invoke-virtual {v1, v12}, Lya;->m(Ljava/lang/Class;)Z

    .line 289
    .line 290
    .line 291
    move-result v1

    .line 292
    if-eqz v1, :cond_1

    .line 293
    .line 294
    new-instance v1, Lsj;

    .line 295
    .line 296
    invoke-direct {v1, v9, v10, v11}, Lsj;-><init>(Laxn;Lya;Lya;)V

    .line 297
    .line 298
    .line 299
    goto :goto_1

    .line 300
    :cond_1
    sget-object v1, Lsa;->a:Lsa;

    .line 301
    .line 302
    :goto_1
    move-object v9, v1

    .line 303
    iget-object v1, p0, Lso;->e:Labug;

    .line 304
    .line 305
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 306
    .line 307
    .line 308
    move-result-object v1

    .line 309
    move-object v10, v1

    .line 310
    check-cast v10, Lth;

    .line 311
    .line 312
    iget-object v11, v0, Lsq;->e:Labug;

    .line 313
    .line 314
    iget-object v0, v0, Lsq;->b:Labug;

    .line 315
    .line 316
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 317
    .line 318
    .line 319
    move-result-object v0

    .line 320
    move-object v12, v0

    .line 321
    check-cast v12, Lsw;

    .line 322
    .line 323
    iget-object p0, p0, Lso;->m:Labug;

    .line 324
    .line 325
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 326
    .line 327
    .line 328
    move-result-object p0

    .line 329
    move-object v13, p0

    .line 330
    check-cast v13, Lvp;

    .line 331
    .line 332
    invoke-direct/range {v2 .. v13}, Luj;-><init>(Lvql;Lvk;Lwn;Lxs;Laalt;Lup;Lsh;Lth;Lactd;Lsw;Lvp;)V

    .line 333
    .line 334
    .line 335
    return-object v2

    .line 336
    :pswitch_5
    iget-object p0, p0, Lsp;->b:Lsq;

    .line 337
    .line 338
    sget-boolean v0, Lrr;->a:Z

    .line 339
    .line 340
    const-string v1, "get(...)"

    .line 341
    .line 342
    if-eqz v0, :cond_2

    .line 343
    .line 344
    iget-object p0, p0, Lsq;->g:Labug;

    .line 345
    .line 346
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 347
    .line 348
    .line 349
    move-result-object p0

    .line 350
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 351
    .line 352
    .line 353
    check-cast p0, Lti;

    .line 354
    .line 355
    goto :goto_2

    .line 356
    :cond_2
    iget-object p0, p0, Lsq;->f:Labug;

    .line 357
    .line 358
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 359
    .line 360
    .line 361
    move-result-object p0

    .line 362
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 363
    .line 364
    .line 365
    check-cast p0, Lti;

    .line 366
    .line 367
    :goto_2
    move-object v2, p0

    .line 368
    invoke-static {v2}, Lzws;->l(Ljava/lang/Object;)V

    .line 369
    .line 370
    .line 371
    return-object v2

    .line 372
    :pswitch_6
    iget-object v0, p0, Lsp;->b:Lsq;

    .line 373
    .line 374
    iget-object v1, p0, Lsp;->a:Lso;

    .line 375
    .line 376
    new-instance v2, Lxg;

    .line 377
    .line 378
    iget-object v3, v0, Lsq;->b:Labug;

    .line 379
    .line 380
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 381
    .line 382
    .line 383
    move-result-object v3

    .line 384
    move-object v6, v3

    .line 385
    check-cast v6, Lsw;

    .line 386
    .line 387
    iget-object v3, v1, Lso;->j:Labug;

    .line 388
    .line 389
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 390
    .line 391
    .line 392
    move-result-object v3

    .line 393
    move-object v8, v3

    .line 394
    check-cast v8, Laalt;

    .line 395
    .line 396
    iget-object p0, p0, Lsp;->d:Laxn;

    .line 397
    .line 398
    iget-object p0, p0, Laxn;->c:Ljava/lang/Object;

    .line 399
    .line 400
    check-cast p0, Lagb;

    .line 401
    .line 402
    iget-object p0, p0, Lagb;->c:Ljava/lang/Object;

    .line 403
    .line 404
    iget-object v3, v0, Lsq;->h:Labug;

    .line 405
    .line 406
    iget-object v4, v1, Lso;->k:Labug;

    .line 407
    .line 408
    move-object v9, p0

    .line 409
    check-cast v9, Lalb;

    .line 410
    .line 411
    iget-object v5, v0, Lsq;->e:Labug;

    .line 412
    .line 413
    iget-object v7, v0, Lsq;->j:Labug;

    .line 414
    .line 415
    iget-object v10, v0, Lsq;->i:Labug;

    .line 416
    .line 417
    invoke-direct/range {v2 .. v10}, Lxg;-><init>(Lactd;Lactd;Lactd;Lsw;Lactd;Laalt;Lalb;Lactd;)V

    .line 418
    .line 419
    .line 420
    goto :goto_4

    .line 421
    :pswitch_7
    iget-object v0, p0, Lsp;->b:Lsq;

    .line 422
    .line 423
    iget-object p0, p0, Lsp;->a:Lso;

    .line 424
    .line 425
    new-instance v2, Luz;

    .line 426
    .line 427
    iget-object p0, p0, Lso;->j:Labug;

    .line 428
    .line 429
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 430
    .line 431
    .line 432
    move-result-object p0

    .line 433
    check-cast p0, Laalt;

    .line 434
    .line 435
    iget-object v0, v0, Lsq;->k:Labug;

    .line 436
    .line 437
    invoke-direct {v2, v0, p0}, Luz;-><init>(Lactd;Laalt;)V

    .line 438
    .line 439
    .line 440
    goto :goto_4

    .line 441
    :pswitch_8
    iget-object p0, p0, Lsp;->b:Lsq;

    .line 442
    .line 443
    iget-object p0, p0, Lsq;->a:Lst;

    .line 444
    .line 445
    iget-object v2, p0, Lst;->c:Lasv;

    .line 446
    .line 447
    goto :goto_4

    .line 448
    :pswitch_9
    iget-object v0, p0, Lsp;->b:Lsq;

    .line 449
    .line 450
    iget-object p0, p0, Lsp;->a:Lso;

    .line 451
    .line 452
    iget-object p0, p0, Lso;->B:Labug;

    .line 453
    .line 454
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 455
    .line 456
    .line 457
    move-result-object p0

    .line 458
    check-cast p0, Lpn;

    .line 459
    .line 460
    const-string v1, "cameraStateAdapter"

    .line 461
    .line 462
    invoke-static {p0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 463
    .line 464
    .line 465
    const-string v1, "CXCP"

    .line 466
    .line 467
    const/4 v2, 0x3

    .line 468
    invoke-static {v1, v2}, Lamq;->f(Ljava/lang/String;I)Z

    .line 469
    .line 470
    .line 471
    new-instance v1, Lsr;

    .line 472
    .line 473
    iget-object v0, v0, Lsq;->a:Lst;

    .line 474
    .line 475
    const/4 v2, 0x1

    .line 476
    invoke-direct {v1, v0, v2}, Lsr;-><init>(Ljava/lang/Object;I)V

    .line 477
    .line 478
    .line 479
    new-instance v2, Lsr;

    .line 480
    .line 481
    const/4 v3, 0x0

    .line 482
    invoke-direct {v2, v0, v3}, Lsr;-><init>(Ljava/lang/Object;I)V

    .line 483
    .line 484
    .line 485
    iget-object v0, v0, Lst;->e:Lbfo;

    .line 486
    .line 487
    new-instance v3, Lsw;

    .line 488
    .line 489
    invoke-direct {v3, v1, p0, v0, v2}, Lsw;-><init>(Lactd;Lpn;Lbfo;Lactd;)V

    .line 490
    .line 491
    .line 492
    move-object v2, v3

    .line 493
    goto :goto_4

    .line 494
    :pswitch_a
    iget-object v0, p0, Lsp;->b:Lsq;

    .line 495
    .line 496
    new-instance v1, Lwr;

    .line 497
    .line 498
    iget-object v2, v0, Lsq;->b:Labug;

    .line 499
    .line 500
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 501
    .line 502
    .line 503
    move-result-object v2

    .line 504
    check-cast v2, Lsw;

    .line 505
    .line 506
    iget-object p0, p0, Lsp;->a:Lso;

    .line 507
    .line 508
    iget-object p0, p0, Lso;->j:Labug;

    .line 509
    .line 510
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 511
    .line 512
    .line 513
    move-result-object p0

    .line 514
    move-object v3, p0

    .line 515
    check-cast v3, Laalt;

    .line 516
    .line 517
    iget-object p0, v0, Lsq;->c:Labug;

    .line 518
    .line 519
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 520
    .line 521
    .line 522
    move-result-object p0

    .line 523
    move-object v4, p0

    .line 524
    check-cast v4, Lasv;

    .line 525
    .line 526
    iget-object p0, v0, Lsq;->l:Labug;

    .line 527
    .line 528
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 529
    .line 530
    .line 531
    move-result-object p0

    .line 532
    move-object v5, p0

    .line 533
    check-cast v5, Lwu;

    .line 534
    .line 535
    iget-object v6, v0, Lsq;->j:Labug;

    .line 536
    .line 537
    iget-object v7, v0, Lsq;->i:Labug;

    .line 538
    .line 539
    iget-object v8, v0, Lsq;->h:Labug;

    .line 540
    .line 541
    invoke-direct/range {v1 .. v8}, Lwr;-><init>(Lsw;Laalt;Lasv;Lwu;Lactd;Lactd;Lactd;)V

    .line 542
    .line 543
    .line 544
    :goto_3
    move-object v2, v1

    .line 545
    :goto_4
    return-object v2

    .line 546
    nop

    .line 547
    :pswitch_data_0
    .packed-switch 0x0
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
