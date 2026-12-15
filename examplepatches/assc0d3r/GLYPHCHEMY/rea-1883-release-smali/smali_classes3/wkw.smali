.class public final synthetic Lwkw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field public final synthetic a:Ljava/util/List;


# direct methods
.method public synthetic constructor <init>(Ljava/util/List;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lwkw;->a:Ljava/util/List;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 4

    .line 1
    check-cast p1, Lwky;

    .line 2
    .line 3
    const-string v0, "$this$copy"

    .line 4
    .line 5
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p1, Lwky;->b:Lwjy;

    .line 9
    .line 10
    iget-object p0, p0, Lwkw;->a:Ljava/util/List;

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    if-nez v0, :cond_2

    .line 14
    .line 15
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    if-eqz v2, :cond_0

    .line 24
    .line 25
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    move-object v3, v2

    .line 30
    check-cast v3, Lwjn;

    .line 31
    .line 32
    iget-object v3, v3, Lwjn;->b:Lwjy;

    .line 33
    .line 34
    if-nez v3, :cond_1

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    move-object v2, v1

    .line 38
    :cond_1
    check-cast v2, Lwjn;

    .line 39
    .line 40
    if-eqz v2, :cond_2

    .line 41
    .line 42
    iget-object v0, v2, Lwjn;->b:Lwjy;

    .line 43
    .line 44
    if-eqz v0, :cond_2

    .line 45
    .line 46
    new-instance v2, Lwkx;

    .line 47
    .line 48
    const/4 v3, 0x0

    .line 49
    invoke-direct {v2, v3}, Lwkx;-><init>(I)V

    .line 50
    .line 51
    .line 52
    invoke-static {v0, v2}, Lswn;->y(Lwjy;Lacxs;)Lwjy;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    iput-object v0, p1, Lwky;->b:Lwjy;

    .line 57
    .line 58
    :cond_2
    iget-object v0, p1, Lwky;->c:Lwjz;

    .line 59
    .line 60
    if-nez v0, :cond_5

    .line 61
    .line 62
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 67
    .line 68
    .line 69
    move-result v2

    .line 70
    if-eqz v2, :cond_3

    .line 71
    .line 72
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v2

    .line 76
    move-object v3, v2

    .line 77
    check-cast v3, Lwjn;

    .line 78
    .line 79
    iget-object v3, v3, Lwjn;->c:Lwjz;

    .line 80
    .line 81
    if-nez v3, :cond_4

    .line 82
    .line 83
    goto :goto_1

    .line 84
    :cond_3
    move-object v2, v1

    .line 85
    :cond_4
    check-cast v2, Lwjn;

    .line 86
    .line 87
    if-eqz v2, :cond_5

    .line 88
    .line 89
    iget-object v0, v2, Lwjn;->c:Lwjz;

    .line 90
    .line 91
    if-eqz v0, :cond_5

    .line 92
    .line 93
    new-instance v2, Lwkx;

    .line 94
    .line 95
    const/4 v3, 0x2

    .line 96
    invoke-direct {v2, v3}, Lwkx;-><init>(I)V

    .line 97
    .line 98
    .line 99
    invoke-static {v0, v2}, Lswn;->A(Lwjz;Lacxs;)Lwjz;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    iput-object v0, p1, Lwky;->c:Lwjz;

    .line 104
    .line 105
    :cond_5
    iget-object v0, p1, Lwky;->d:Lwka;

    .line 106
    .line 107
    if-nez v0, :cond_8

    .line 108
    .line 109
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 110
    .line 111
    .line 112
    move-result-object v0

    .line 113
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 114
    .line 115
    .line 116
    move-result v2

    .line 117
    if-eqz v2, :cond_6

    .line 118
    .line 119
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    move-result-object v2

    .line 123
    move-object v3, v2

    .line 124
    check-cast v3, Lwjn;

    .line 125
    .line 126
    iget-object v3, v3, Lwjn;->d:Lwka;

    .line 127
    .line 128
    if-nez v3, :cond_7

    .line 129
    .line 130
    goto :goto_2

    .line 131
    :cond_6
    move-object v2, v1

    .line 132
    :cond_7
    check-cast v2, Lwjn;

    .line 133
    .line 134
    if-eqz v2, :cond_8

    .line 135
    .line 136
    iget-object v0, v2, Lwjn;->d:Lwka;

    .line 137
    .line 138
    if-eqz v0, :cond_8

    .line 139
    .line 140
    new-instance v2, Lwkx;

    .line 141
    .line 142
    const/4 v3, 0x3

    .line 143
    invoke-direct {v2, v3}, Lwkx;-><init>(I)V

    .line 144
    .line 145
    .line 146
    invoke-static {v0, v2}, Lswn;->C(Lwka;Lacxs;)Lwka;

    .line 147
    .line 148
    .line 149
    move-result-object v0

    .line 150
    iput-object v0, p1, Lwky;->d:Lwka;

    .line 151
    .line 152
    :cond_8
    iget-object v0, p1, Lwky;->e:Lwkd;

    .line 153
    .line 154
    if-nez v0, :cond_b

    .line 155
    .line 156
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 157
    .line 158
    .line 159
    move-result-object v0

    .line 160
    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 161
    .line 162
    .line 163
    move-result v2

    .line 164
    if-eqz v2, :cond_9

    .line 165
    .line 166
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object v2

    .line 170
    move-object v3, v2

    .line 171
    check-cast v3, Lwjn;

    .line 172
    .line 173
    iget-object v3, v3, Lwjn;->e:Lwkd;

    .line 174
    .line 175
    if-nez v3, :cond_a

    .line 176
    .line 177
    goto :goto_3

    .line 178
    :cond_9
    move-object v2, v1

    .line 179
    :cond_a
    check-cast v2, Lwjn;

    .line 180
    .line 181
    if-eqz v2, :cond_b

    .line 182
    .line 183
    iget-object v0, v2, Lwjn;->e:Lwkd;

    .line 184
    .line 185
    if-eqz v0, :cond_b

    .line 186
    .line 187
    new-instance v2, Lwkx;

    .line 188
    .line 189
    const/4 v3, 0x4

    .line 190
    invoke-direct {v2, v3}, Lwkx;-><init>(I)V

    .line 191
    .line 192
    .line 193
    invoke-static {v0, v2}, Lswn;->E(Lwkd;Lacxs;)Lwkd;

    .line 194
    .line 195
    .line 196
    move-result-object v0

    .line 197
    iput-object v0, p1, Lwky;->e:Lwkd;

    .line 198
    .line 199
    :cond_b
    iget-object v0, p1, Lwky;->f:Lwjj;

    .line 200
    .line 201
    if-nez v0, :cond_e

    .line 202
    .line 203
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 204
    .line 205
    .line 206
    move-result-object v0

    .line 207
    :goto_4
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 208
    .line 209
    .line 210
    move-result v2

    .line 211
    if-eqz v2, :cond_c

    .line 212
    .line 213
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 214
    .line 215
    .line 216
    move-result-object v2

    .line 217
    move-object v3, v2

    .line 218
    check-cast v3, Lwjn;

    .line 219
    .line 220
    iget-object v3, v3, Lwjn;->f:Lwjj;

    .line 221
    .line 222
    if-nez v3, :cond_d

    .line 223
    .line 224
    goto :goto_4

    .line 225
    :cond_c
    move-object v2, v1

    .line 226
    :cond_d
    check-cast v2, Lwjn;

    .line 227
    .line 228
    if-eqz v2, :cond_e

    .line 229
    .line 230
    iget-object v0, v2, Lwjn;->f:Lwjj;

    .line 231
    .line 232
    if-eqz v0, :cond_e

    .line 233
    .line 234
    new-instance v2, Lwkx;

    .line 235
    .line 236
    const/4 v3, 0x5

    .line 237
    invoke-direct {v2, v3}, Lwkx;-><init>(I)V

    .line 238
    .line 239
    .line 240
    invoke-static {v0, v2}, Lswn;->q(Lwjj;Lacxs;)Lwjj;

    .line 241
    .line 242
    .line 243
    move-result-object v0

    .line 244
    iput-object v0, p1, Lwky;->f:Lwjj;

    .line 245
    .line 246
    :cond_e
    iget-object v0, p1, Lwky;->g:Lwjj;

    .line 247
    .line 248
    if-nez v0, :cond_11

    .line 249
    .line 250
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 251
    .line 252
    .line 253
    move-result-object v0

    .line 254
    :goto_5
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 255
    .line 256
    .line 257
    move-result v2

    .line 258
    if-eqz v2, :cond_f

    .line 259
    .line 260
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 261
    .line 262
    .line 263
    move-result-object v2

    .line 264
    move-object v3, v2

    .line 265
    check-cast v3, Lwjn;

    .line 266
    .line 267
    iget-object v3, v3, Lwjn;->g:Lwjj;

    .line 268
    .line 269
    if-nez v3, :cond_10

    .line 270
    .line 271
    goto :goto_5

    .line 272
    :cond_f
    move-object v2, v1

    .line 273
    :cond_10
    check-cast v2, Lwjn;

    .line 274
    .line 275
    if-eqz v2, :cond_11

    .line 276
    .line 277
    iget-object v0, v2, Lwjn;->g:Lwjj;

    .line 278
    .line 279
    if-eqz v0, :cond_11

    .line 280
    .line 281
    new-instance v2, Lwkx;

    .line 282
    .line 283
    const/4 v3, 0x6

    .line 284
    invoke-direct {v2, v3}, Lwkx;-><init>(I)V

    .line 285
    .line 286
    .line 287
    invoke-static {v0, v2}, Lswn;->q(Lwjj;Lacxs;)Lwjj;

    .line 288
    .line 289
    .line 290
    move-result-object v0

    .line 291
    iput-object v0, p1, Lwky;->g:Lwjj;

    .line 292
    .line 293
    :cond_11
    iget-object v0, p1, Lwky;->h:Lwkb;

    .line 294
    .line 295
    if-nez v0, :cond_14

    .line 296
    .line 297
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 298
    .line 299
    .line 300
    move-result-object v0

    .line 301
    :goto_6
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 302
    .line 303
    .line 304
    move-result v2

    .line 305
    if-eqz v2, :cond_12

    .line 306
    .line 307
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 308
    .line 309
    .line 310
    move-result-object v2

    .line 311
    move-object v3, v2

    .line 312
    check-cast v3, Lwjn;

    .line 313
    .line 314
    iget-object v3, v3, Lwjn;->h:Lwkb;

    .line 315
    .line 316
    if-nez v3, :cond_13

    .line 317
    .line 318
    goto :goto_6

    .line 319
    :cond_12
    move-object v2, v1

    .line 320
    :cond_13
    check-cast v2, Lwjn;

    .line 321
    .line 322
    if-eqz v2, :cond_14

    .line 323
    .line 324
    iget-object v0, v2, Lwjn;->h:Lwkb;

    .line 325
    .line 326
    if-eqz v0, :cond_14

    .line 327
    .line 328
    new-instance v2, Lwkx;

    .line 329
    .line 330
    const/4 v3, 0x7

    .line 331
    invoke-direct {v2, v3}, Lwkx;-><init>(I)V

    .line 332
    .line 333
    .line 334
    invoke-static {v0, v2}, Lswn;->D(Lwkb;Lacxs;)Lwkb;

    .line 335
    .line 336
    .line 337
    move-result-object v0

    .line 338
    iput-object v0, p1, Lwky;->h:Lwkb;

    .line 339
    .line 340
    :cond_14
    iget-object v0, p1, Lwky;->i:Lwjp;

    .line 341
    .line 342
    if-nez v0, :cond_17

    .line 343
    .line 344
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 345
    .line 346
    .line 347
    move-result-object v0

    .line 348
    :goto_7
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 349
    .line 350
    .line 351
    move-result v2

    .line 352
    if-eqz v2, :cond_15

    .line 353
    .line 354
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 355
    .line 356
    .line 357
    move-result-object v2

    .line 358
    move-object v3, v2

    .line 359
    check-cast v3, Lwjn;

    .line 360
    .line 361
    iget-object v3, v3, Lwjn;->i:Lwjp;

    .line 362
    .line 363
    if-nez v3, :cond_16

    .line 364
    .line 365
    goto :goto_7

    .line 366
    :cond_15
    move-object v2, v1

    .line 367
    :cond_16
    check-cast v2, Lwjn;

    .line 368
    .line 369
    if-eqz v2, :cond_17

    .line 370
    .line 371
    iget-object v0, v2, Lwjn;->i:Lwjp;

    .line 372
    .line 373
    if-eqz v0, :cond_17

    .line 374
    .line 375
    new-instance v2, Lwkx;

    .line 376
    .line 377
    const/16 v3, 0x8

    .line 378
    .line 379
    invoke-direct {v2, v3}, Lwkx;-><init>(I)V

    .line 380
    .line 381
    .line 382
    invoke-static {v0, v2}, Lswn;->v(Lwjp;Lacxs;)Lwjp;

    .line 383
    .line 384
    .line 385
    move-result-object v0

    .line 386
    iput-object v0, p1, Lwky;->i:Lwjp;

    .line 387
    .line 388
    :cond_17
    iget-object v0, p1, Lwky;->j:Lwjl;

    .line 389
    .line 390
    if-nez v0, :cond_1a

    .line 391
    .line 392
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 393
    .line 394
    .line 395
    move-result-object v0

    .line 396
    :goto_8
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 397
    .line 398
    .line 399
    move-result v2

    .line 400
    if-eqz v2, :cond_18

    .line 401
    .line 402
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 403
    .line 404
    .line 405
    move-result-object v2

    .line 406
    move-object v3, v2

    .line 407
    check-cast v3, Lwjn;

    .line 408
    .line 409
    iget-object v3, v3, Lwjn;->j:Lwjl;

    .line 410
    .line 411
    if-nez v3, :cond_19

    .line 412
    .line 413
    goto :goto_8

    .line 414
    :cond_18
    move-object v2, v1

    .line 415
    :cond_19
    check-cast v2, Lwjn;

    .line 416
    .line 417
    if-eqz v2, :cond_1a

    .line 418
    .line 419
    iget-object v0, v2, Lwjn;->j:Lwjl;

    .line 420
    .line 421
    if-eqz v0, :cond_1a

    .line 422
    .line 423
    new-instance v2, Lwkx;

    .line 424
    .line 425
    const/16 v3, 0x9

    .line 426
    .line 427
    invoke-direct {v2, v3}, Lwkx;-><init>(I)V

    .line 428
    .line 429
    .line 430
    invoke-static {v0, v2}, Lswn;->r(Lwjl;Lacxs;)Lwjl;

    .line 431
    .line 432
    .line 433
    move-result-object v0

    .line 434
    iput-object v0, p1, Lwky;->j:Lwjl;

    .line 435
    .line 436
    :cond_1a
    iget-object v0, p1, Lwky;->k:Lwjx;

    .line 437
    .line 438
    if-nez v0, :cond_1d

    .line 439
    .line 440
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 441
    .line 442
    .line 443
    move-result-object p0

    .line 444
    :goto_9
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 445
    .line 446
    .line 447
    move-result v0

    .line 448
    if-eqz v0, :cond_1c

    .line 449
    .line 450
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 451
    .line 452
    .line 453
    move-result-object v0

    .line 454
    move-object v2, v0

    .line 455
    check-cast v2, Lwjn;

    .line 456
    .line 457
    iget-object v2, v2, Lwjn;->k:Lwjx;

    .line 458
    .line 459
    if-eqz v2, :cond_1b

    .line 460
    .line 461
    move-object v1, v0

    .line 462
    goto :goto_a

    .line 463
    :cond_1b
    goto :goto_9

    .line 464
    :cond_1c
    :goto_a
    check-cast v1, Lwjn;

    .line 465
    .line 466
    if-eqz v1, :cond_1d

    .line 467
    .line 468
    iget-object p0, v1, Lwjn;->k:Lwjx;

    .line 469
    .line 470
    if-eqz p0, :cond_1d

    .line 471
    .line 472
    new-instance v0, Lwkx;

    .line 473
    .line 474
    const/4 v1, 0x1

    .line 475
    invoke-direct {v0, v1}, Lwkx;-><init>(I)V

    .line 476
    .line 477
    .line 478
    invoke-static {p0, v0}, Lswn;->x(Lwjx;Lacxs;)Lwjx;

    .line 479
    .line 480
    .line 481
    move-result-object p0

    .line 482
    iput-object p0, p1, Lwky;->k:Lwjx;

    .line 483
    .line 484
    :cond_1d
    sget-object p0, Lactx;->a:Lactx;

    .line 485
    .line 486
    return-object p0
.end method
