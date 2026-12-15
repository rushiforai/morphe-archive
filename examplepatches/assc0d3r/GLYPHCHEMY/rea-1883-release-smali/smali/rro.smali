.class public final Lrro;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field private final A:I

.field private final B:I

.field private final C:I

.field private final D:I

.field private final E:I

.field private final F:I

.field private final G:I

.field private final H:I

.field private final I:I

.field private final J:I

.field private final K:I

.field private final L:I

.field private final M:I

.field private final N:I

.field private final O:I

.field private final P:I

.field private final Q:I

.field private final R:I

.field private final S:I

.field private final T:I

.field private final U:I

.field private final V:I

.field private W:Ljava/lang/String;

.field public final a:Z

.field private final b:I

.field private final c:I

.field private final d:I

.field private final e:I

.field private final f:I

.field private final g:I

.field private final h:I

.field private final i:I

.field private final j:I

.field private final k:I

.field private final l:I

.field private final m:I

.field private final n:I

.field private final o:I

.field private final p:I

.field private final q:I

.field private final r:I

.field private final s:I

.field private final t:I

.field private final u:I

.field private final v:I

.field private final w:I

.field private final x:I

.field private final y:I

.field private final z:I


# direct methods
.method public constructor <init>(Landroid/content/Context;Z)V
    .locals 11

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-boolean p2, p0, Lrro;->a:Z

    .line 5
    .line 6
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    invoke-static {v0}, Lrrl;->f(Landroid/content/res/Resources$Theme;)Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    invoke-static {p1}, Lrrl;->g(Landroid/content/Context;)Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    sget-object v2, Lrrh;->i:Lomh;

    .line 19
    .line 20
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    check-cast v2, Ljava/lang/Boolean;

    .line 25
    .line 26
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    const/4 v3, 0x1

    .line 31
    const/4 v4, 0x0

    .line 32
    if-nez v2, :cond_0

    .line 33
    .line 34
    sget-object v2, Lrrh;->j:Lomh;

    .line 35
    .line 36
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v2

    .line 40
    check-cast v2, Ljava/lang/Boolean;

    .line 41
    .line 42
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 43
    .line 44
    .line 45
    move-result v2

    .line 46
    if-nez v2, :cond_0

    .line 47
    .line 48
    move v3, v4

    .line 49
    :cond_0
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    const v5, 0x7f0404c8

    .line 54
    .line 55
    .line 56
    invoke-static {v2, v5, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 57
    .line 58
    .line 59
    move-result v2

    .line 60
    iput v2, p0, Lrro;->b:I

    .line 61
    .line 62
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 63
    .line 64
    .line 65
    move-result-object v5

    .line 66
    const v6, 0x7f0404a6

    .line 67
    .line 68
    .line 69
    invoke-static {v5, v6, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 70
    .line 71
    .line 72
    move-result v5

    .line 73
    iput v5, p0, Lrro;->c:I

    .line 74
    .line 75
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 76
    .line 77
    .line 78
    move-result-object v6

    .line 79
    const v7, 0x7f0404c9

    .line 80
    .line 81
    .line 82
    invoke-static {v6, v7, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 83
    .line 84
    .line 85
    move-result v6

    .line 86
    iput v6, p0, Lrro;->d:I

    .line 87
    .line 88
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 89
    .line 90
    .line 91
    move-result-object v6

    .line 92
    const v7, 0x7f0404a7

    .line 93
    .line 94
    .line 95
    invoke-static {v6, v7, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 96
    .line 97
    .line 98
    move-result v6

    .line 99
    iput v6, p0, Lrro;->e:I

    .line 100
    .line 101
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 102
    .line 103
    .line 104
    move-result-object v6

    .line 105
    const v7, 0x7f0404cf

    .line 106
    .line 107
    .line 108
    invoke-static {v6, v7, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 109
    .line 110
    .line 111
    move-result v6

    .line 112
    iput v6, p0, Lrro;->f:I

    .line 113
    .line 114
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 115
    .line 116
    .line 117
    move-result-object v6

    .line 118
    const v7, 0x7f0404db

    .line 119
    .line 120
    .line 121
    invoke-static {v6, v7, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 122
    .line 123
    .line 124
    move-result v6

    .line 125
    iput v6, p0, Lrro;->k:I

    .line 126
    .line 127
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 128
    .line 129
    .line 130
    move-result-object v7

    .line 131
    const v8, 0x7f0404b1

    .line 132
    .line 133
    .line 134
    invoke-static {v7, v8, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 135
    .line 136
    .line 137
    move-result v7

    .line 138
    iput v7, p0, Lrro;->l:I

    .line 139
    .line 140
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 141
    .line 142
    .line 143
    move-result-object v8

    .line 144
    const v9, 0x7f0404dc

    .line 145
    .line 146
    .line 147
    invoke-static {v8, v9, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 148
    .line 149
    .line 150
    move-result v8

    .line 151
    iput v8, p0, Lrro;->m:I

    .line 152
    .line 153
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 154
    .line 155
    .line 156
    move-result-object v8

    .line 157
    const v9, 0x7f0404b2

    .line 158
    .line 159
    .line 160
    invoke-static {v8, v9, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 161
    .line 162
    .line 163
    move-result v8

    .line 164
    iput v8, p0, Lrro;->n:I

    .line 165
    .line 166
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 167
    .line 168
    .line 169
    move-result-object v8

    .line 170
    const v9, 0x7f0404ef

    .line 171
    .line 172
    .line 173
    invoke-static {v8, v9, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 174
    .line 175
    .line 176
    move-result v8

    .line 177
    iput v8, p0, Lrro;->s:I

    .line 178
    .line 179
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 180
    .line 181
    .line 182
    move-result-object v9

    .line 183
    const v10, 0x7f0404c0

    .line 184
    .line 185
    .line 186
    invoke-static {v9, v10, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 187
    .line 188
    .line 189
    move-result v9

    .line 190
    iput v9, p0, Lrro;->t:I

    .line 191
    .line 192
    if-nez v3, :cond_2

    .line 193
    .line 194
    if-nez p2, :cond_2

    .line 195
    .line 196
    if-nez v0, :cond_1

    .line 197
    .line 198
    if-eqz v1, :cond_2

    .line 199
    .line 200
    :cond_1
    iput v2, p0, Lrro;->g:I

    .line 201
    .line 202
    iput v2, p0, Lrro;->h:I

    .line 203
    .line 204
    iput v5, p0, Lrro;->i:I

    .line 205
    .line 206
    iput v5, p0, Lrro;->j:I

    .line 207
    .line 208
    iput v6, p0, Lrro;->o:I

    .line 209
    .line 210
    iput v6, p0, Lrro;->p:I

    .line 211
    .line 212
    iput v7, p0, Lrro;->q:I

    .line 213
    .line 214
    iput v7, p0, Lrro;->r:I

    .line 215
    .line 216
    iput v8, p0, Lrro;->w:I

    .line 217
    .line 218
    iput v8, p0, Lrro;->x:I

    .line 219
    .line 220
    iput v9, p0, Lrro;->C:I

    .line 221
    .line 222
    iput v9, p0, Lrro;->D:I

    .line 223
    .line 224
    goto/16 :goto_0

    .line 225
    .line 226
    :cond_2
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 227
    .line 228
    .line 229
    move-result-object p2

    .line 230
    const v0, 0x7f0404cb

    .line 231
    .line 232
    .line 233
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 234
    .line 235
    .line 236
    move-result p2

    .line 237
    iput p2, p0, Lrro;->g:I

    .line 238
    .line 239
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 240
    .line 241
    .line 242
    move-result-object p2

    .line 243
    const v0, 0x7f0404cc

    .line 244
    .line 245
    .line 246
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 247
    .line 248
    .line 249
    move-result p2

    .line 250
    iput p2, p0, Lrro;->h:I

    .line 251
    .line 252
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 253
    .line 254
    .line 255
    move-result-object p2

    .line 256
    const v0, 0x7f0404aa

    .line 257
    .line 258
    .line 259
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 260
    .line 261
    .line 262
    move-result p2

    .line 263
    iput p2, p0, Lrro;->i:I

    .line 264
    .line 265
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 266
    .line 267
    .line 268
    move-result-object p2

    .line 269
    const v0, 0x7f0404ab

    .line 270
    .line 271
    .line 272
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 273
    .line 274
    .line 275
    move-result p2

    .line 276
    iput p2, p0, Lrro;->j:I

    .line 277
    .line 278
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 279
    .line 280
    .line 281
    move-result-object p2

    .line 282
    const v0, 0x7f0404dd

    .line 283
    .line 284
    .line 285
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 286
    .line 287
    .line 288
    move-result p2

    .line 289
    iput p2, p0, Lrro;->o:I

    .line 290
    .line 291
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 292
    .line 293
    .line 294
    move-result-object p2

    .line 295
    const v0, 0x7f0404de

    .line 296
    .line 297
    .line 298
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 299
    .line 300
    .line 301
    move-result p2

    .line 302
    iput p2, p0, Lrro;->p:I

    .line 303
    .line 304
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 305
    .line 306
    .line 307
    move-result-object p2

    .line 308
    const v0, 0x7f0404b5

    .line 309
    .line 310
    .line 311
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 312
    .line 313
    .line 314
    move-result p2

    .line 315
    iput p2, p0, Lrro;->q:I

    .line 316
    .line 317
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 318
    .line 319
    .line 320
    move-result-object p2

    .line 321
    const v0, 0x7f0404b6

    .line 322
    .line 323
    .line 324
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 325
    .line 326
    .line 327
    move-result p2

    .line 328
    iput p2, p0, Lrro;->r:I

    .line 329
    .line 330
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 331
    .line 332
    .line 333
    move-result-object p2

    .line 334
    const v0, 0x7f0404f1

    .line 335
    .line 336
    .line 337
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 338
    .line 339
    .line 340
    move-result p2

    .line 341
    iput p2, p0, Lrro;->w:I

    .line 342
    .line 343
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 344
    .line 345
    .line 346
    move-result-object p2

    .line 347
    const v0, 0x7f0404f2

    .line 348
    .line 349
    .line 350
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 351
    .line 352
    .line 353
    move-result p2

    .line 354
    iput p2, p0, Lrro;->x:I

    .line 355
    .line 356
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 357
    .line 358
    .line 359
    move-result-object p2

    .line 360
    const v0, 0x7f0404c4

    .line 361
    .line 362
    .line 363
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 364
    .line 365
    .line 366
    move-result p2

    .line 367
    iput p2, p0, Lrro;->C:I

    .line 368
    .line 369
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 370
    .line 371
    .line 372
    move-result-object p2

    .line 373
    const v0, 0x7f0404c5

    .line 374
    .line 375
    .line 376
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 377
    .line 378
    .line 379
    move-result p2

    .line 380
    iput p2, p0, Lrro;->D:I

    .line 381
    .line 382
    :goto_0
    if-nez v3, :cond_3

    .line 383
    .line 384
    if-eqz v1, :cond_3

    .line 385
    .line 386
    iput v8, p0, Lrro;->u:I

    .line 387
    .line 388
    iput v9, p0, Lrro;->v:I

    .line 389
    .line 390
    goto :goto_1

    .line 391
    :cond_3
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 392
    .line 393
    .line 394
    move-result-object p2

    .line 395
    const v0, 0x7f0404f0

    .line 396
    .line 397
    .line 398
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 399
    .line 400
    .line 401
    move-result p2

    .line 402
    iput p2, p0, Lrro;->u:I

    .line 403
    .line 404
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 405
    .line 406
    .line 407
    move-result-object p2

    .line 408
    const v0, 0x7f0404c1

    .line 409
    .line 410
    .line 411
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 412
    .line 413
    .line 414
    move-result p2

    .line 415
    iput p2, p0, Lrro;->v:I

    .line 416
    .line 417
    :goto_1
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 418
    .line 419
    .line 420
    move-result-object p2

    .line 421
    const v0, 0x7f04049a

    .line 422
    .line 423
    .line 424
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 425
    .line 426
    .line 427
    move-result p2

    .line 428
    iput p2, p0, Lrro;->y:I

    .line 429
    .line 430
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 431
    .line 432
    .line 433
    move-result-object p2

    .line 434
    const v0, 0x7f0404a4

    .line 435
    .line 436
    .line 437
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 438
    .line 439
    .line 440
    move-result p2

    .line 441
    iput p2, p0, Lrro;->z:I

    .line 442
    .line 443
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 444
    .line 445
    .line 446
    move-result-object p2

    .line 447
    const v0, 0x7f04049b

    .line 448
    .line 449
    .line 450
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 451
    .line 452
    .line 453
    move-result p2

    .line 454
    iput p2, p0, Lrro;->A:I

    .line 455
    .line 456
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 457
    .line 458
    .line 459
    move-result-object p2

    .line 460
    const v0, 0x7f0404a5

    .line 461
    .line 462
    .line 463
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 464
    .line 465
    .line 466
    move-result p2

    .line 467
    iput p2, p0, Lrro;->B:I

    .line 468
    .line 469
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 470
    .line 471
    .line 472
    move-result-object p2

    .line 473
    const v0, 0x7f0404c6

    .line 474
    .line 475
    .line 476
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 477
    .line 478
    .line 479
    move-result p2

    .line 480
    iput p2, p0, Lrro;->E:I

    .line 481
    .line 482
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 483
    .line 484
    .line 485
    move-result-object p2

    .line 486
    const v0, 0x7f0404c7

    .line 487
    .line 488
    .line 489
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 490
    .line 491
    .line 492
    move-result p2

    .line 493
    iput p2, p0, Lrro;->F:I

    .line 494
    .line 495
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 496
    .line 497
    .line 498
    move-result-object p2

    .line 499
    const v0, 0x1010031

    .line 500
    .line 501
    .line 502
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 503
    .line 504
    .line 505
    move-result p2

    .line 506
    iput p2, p0, Lrro;->G:I

    .line 507
    .line 508
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 509
    .line 510
    .line 511
    move-result-object p2

    .line 512
    const v0, 0x7f04049e

    .line 513
    .line 514
    .line 515
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 516
    .line 517
    .line 518
    move-result p2

    .line 519
    iput p2, p0, Lrro;->H:I

    .line 520
    .line 521
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 522
    .line 523
    .line 524
    move-result-object p2

    .line 525
    const v0, 0x7f0404e4

    .line 526
    .line 527
    .line 528
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 529
    .line 530
    .line 531
    move-result p2

    .line 532
    iput p2, p0, Lrro;->I:I

    .line 533
    .line 534
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 535
    .line 536
    .line 537
    move-result-object p2

    .line 538
    const v0, 0x7f0404b9

    .line 539
    .line 540
    .line 541
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 542
    .line 543
    .line 544
    move-result p2

    .line 545
    iput p2, p0, Lrro;->J:I

    .line 546
    .line 547
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 548
    .line 549
    .line 550
    move-result-object p2

    .line 551
    const v0, 0x7f0404ed

    .line 552
    .line 553
    .line 554
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 555
    .line 556
    .line 557
    move-result p2

    .line 558
    iput p2, p0, Lrro;->K:I

    .line 559
    .line 560
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 561
    .line 562
    .line 563
    move-result-object p2

    .line 564
    const v0, 0x7f0404bd

    .line 565
    .line 566
    .line 567
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 568
    .line 569
    .line 570
    move-result p2

    .line 571
    iput p2, p0, Lrro;->L:I

    .line 572
    .line 573
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 574
    .line 575
    .line 576
    move-result-object p2

    .line 577
    const v0, 0x7f0404ec

    .line 578
    .line 579
    .line 580
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 581
    .line 582
    .line 583
    move-result p2

    .line 584
    iput p2, p0, Lrro;->M:I

    .line 585
    .line 586
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 587
    .line 588
    .line 589
    move-result-object p2

    .line 590
    const v0, 0x7f0404ba

    .line 591
    .line 592
    .line 593
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 594
    .line 595
    .line 596
    move-result p2

    .line 597
    iput p2, p0, Lrro;->N:I

    .line 598
    .line 599
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 600
    .line 601
    .line 602
    move-result-object p2

    .line 603
    const v0, 0x7f0404e5

    .line 604
    .line 605
    .line 606
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 607
    .line 608
    .line 609
    move-result p2

    .line 610
    iput p2, p0, Lrro;->O:I

    .line 611
    .line 612
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 613
    .line 614
    .line 615
    move-result-object p2

    .line 616
    const v0, 0x7f0404eb

    .line 617
    .line 618
    .line 619
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 620
    .line 621
    .line 622
    move-result p2

    .line 623
    iput p2, p0, Lrro;->P:I

    .line 624
    .line 625
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 626
    .line 627
    .line 628
    move-result-object p2

    .line 629
    const v0, 0x7f0404e6

    .line 630
    .line 631
    .line 632
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 633
    .line 634
    .line 635
    move-result p2

    .line 636
    iput p2, p0, Lrro;->Q:I

    .line 637
    .line 638
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 639
    .line 640
    .line 641
    move-result-object p2

    .line 642
    const v0, 0x7f0404e9

    .line 643
    .line 644
    .line 645
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 646
    .line 647
    .line 648
    move-result p2

    .line 649
    iput p2, p0, Lrro;->R:I

    .line 650
    .line 651
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 652
    .line 653
    .line 654
    move-result-object p2

    .line 655
    const v0, 0x7f0404ea

    .line 656
    .line 657
    .line 658
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 659
    .line 660
    .line 661
    move-result p2

    .line 662
    iput p2, p0, Lrro;->S:I

    .line 663
    .line 664
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 665
    .line 666
    .line 667
    move-result-object p2

    .line 668
    const v0, 0x7f0404e7

    .line 669
    .line 670
    .line 671
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 672
    .line 673
    .line 674
    move-result p2

    .line 675
    iput p2, p0, Lrro;->T:I

    .line 676
    .line 677
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 678
    .line 679
    .line 680
    move-result-object p2

    .line 681
    const v0, 0x7f0404e8

    .line 682
    .line 683
    .line 684
    invoke-static {p2, v0, v4}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 685
    .line 686
    .line 687
    move-result p2

    .line 688
    iput p2, p0, Lrro;->U:I

    .line 689
    .line 690
    const p2, 0x7f06031d

    .line 691
    .line 692
    .line 693
    invoke-virtual {p1, p2}, Landroid/content/Context;->getColor(I)I

    .line 694
    .line 695
    .line 696
    move-result p1

    .line 697
    iput p1, p0, Lrro;->V:I

    .line 698
    .line 699
    return-void
.end method

.method private static c(Ljava/lang/String;I)Lrwv;
    .locals 3

    .line 1
    sget-object v0, Lrwr;->c:Lrwr;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lrwr;

    .line 13
    .line 14
    iget v2, v1, Lrwr;->d:I

    .line 15
    .line 16
    or-int/lit8 v2, v2, 0x1

    .line 17
    .line 18
    iput v2, v1, Lrwr;->d:I

    .line 19
    .line 20
    iput p1, v1, Lrwr;->e:I

    .line 21
    .line 22
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    check-cast p1, Lrwr;

    .line 27
    .line 28
    sget-object v0, Lrvl;->a:Lomh;

    .line 29
    .line 30
    sget-object v0, Lrwv;->b:Lrwv;

    .line 31
    .line 32
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    invoke-virtual {v0}, Laawz;->O()V

    .line 37
    .line 38
    .line 39
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 40
    .line 41
    check-cast v1, Lrwv;

    .line 42
    .line 43
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    iget v2, v1, Lrwv;->c:I

    .line 47
    .line 48
    or-int/lit8 v2, v2, 0x1

    .line 49
    .line 50
    iput v2, v1, Lrwv;->c:I

    .line 51
    .line 52
    iput-object p0, v1, Lrwv;->d:Ljava/lang/String;

    .line 53
    .line 54
    invoke-virtual {v0}, Laawz;->O()V

    .line 55
    .line 56
    .line 57
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 58
    .line 59
    check-cast p0, Lrwv;

    .line 60
    .line 61
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    iput-object p1, p0, Lrwv;->e:Lrwr;

    .line 65
    .line 66
    iget p1, p0, Lrwv;->c:I

    .line 67
    .line 68
    or-int/lit8 p1, p1, 0x2

    .line 69
    .line 70
    iput p1, p0, Lrwv;->c:I

    .line 71
    .line 72
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    check-cast p0, Lrwv;

    .line 77
    .line 78
    return-object p0
.end method


# virtual methods
.method public final a()Lrwu;
    .locals 3

    .line 1
    sget-object v0, Lrwu;->a:Lrwu;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const-string v1, "color_gm3_primary"

    .line 8
    .line 9
    iget v2, p0, Lrro;->b:I

    .line 10
    .line 11
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 16
    .line 17
    .line 18
    const-string v1, "color_gm3_on_primary"

    .line 19
    .line 20
    iget v2, p0, Lrro;->c:I

    .line 21
    .line 22
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 27
    .line 28
    .line 29
    const-string v1, "color_gm3_primary_container"

    .line 30
    .line 31
    iget v2, p0, Lrro;->d:I

    .line 32
    .line 33
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 38
    .line 39
    .line 40
    const-string v1, "color_gm3_on_primary_container"

    .line 41
    .line 42
    iget v2, p0, Lrro;->e:I

    .line 43
    .line 44
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 49
    .line 50
    .line 51
    const-string v1, "color_gm3_primary_inverse"

    .line 52
    .line 53
    iget v2, p0, Lrro;->f:I

    .line 54
    .line 55
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 56
    .line 57
    .line 58
    move-result-object v1

    .line 59
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 60
    .line 61
    .line 62
    const-string v1, "color_gm3_primary_fixed"

    .line 63
    .line 64
    iget v2, p0, Lrro;->g:I

    .line 65
    .line 66
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 71
    .line 72
    .line 73
    const-string v1, "color_gm3_primary_fixed_dim"

    .line 74
    .line 75
    iget v2, p0, Lrro;->h:I

    .line 76
    .line 77
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 82
    .line 83
    .line 84
    const-string v1, "color_gm3_on_primary_fixed"

    .line 85
    .line 86
    iget v2, p0, Lrro;->i:I

    .line 87
    .line 88
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 89
    .line 90
    .line 91
    move-result-object v1

    .line 92
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 93
    .line 94
    .line 95
    const-string v1, "color_gm3_on_primary_fixed_variant"

    .line 96
    .line 97
    iget v2, p0, Lrro;->j:I

    .line 98
    .line 99
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 100
    .line 101
    .line 102
    move-result-object v1

    .line 103
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 104
    .line 105
    .line 106
    const-string v1, "color_gm3_secondary"

    .line 107
    .line 108
    iget v2, p0, Lrro;->k:I

    .line 109
    .line 110
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 111
    .line 112
    .line 113
    move-result-object v1

    .line 114
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 115
    .line 116
    .line 117
    const-string v1, "color_gm3_on_secondary"

    .line 118
    .line 119
    iget v2, p0, Lrro;->l:I

    .line 120
    .line 121
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 122
    .line 123
    .line 124
    move-result-object v1

    .line 125
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 126
    .line 127
    .line 128
    const-string v1, "color_gm3_secondary_container"

    .line 129
    .line 130
    iget v2, p0, Lrro;->m:I

    .line 131
    .line 132
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 133
    .line 134
    .line 135
    move-result-object v1

    .line 136
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 137
    .line 138
    .line 139
    const-string v1, "color_gm3_on_secondary_container"

    .line 140
    .line 141
    iget v2, p0, Lrro;->n:I

    .line 142
    .line 143
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 144
    .line 145
    .line 146
    move-result-object v1

    .line 147
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 148
    .line 149
    .line 150
    const-string v1, "color_gm3_secondary_fixed"

    .line 151
    .line 152
    iget v2, p0, Lrro;->o:I

    .line 153
    .line 154
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 155
    .line 156
    .line 157
    move-result-object v1

    .line 158
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 159
    .line 160
    .line 161
    const-string v1, "color_gm3_secondary_fixed_dim"

    .line 162
    .line 163
    iget v2, p0, Lrro;->p:I

    .line 164
    .line 165
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 166
    .line 167
    .line 168
    move-result-object v1

    .line 169
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 170
    .line 171
    .line 172
    const-string v1, "color_gm3_on_secondary_fixed"

    .line 173
    .line 174
    iget v2, p0, Lrro;->q:I

    .line 175
    .line 176
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 177
    .line 178
    .line 179
    move-result-object v1

    .line 180
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 181
    .line 182
    .line 183
    const-string v1, "color_gm3_on_secondary_fixed_variant"

    .line 184
    .line 185
    iget v2, p0, Lrro;->r:I

    .line 186
    .line 187
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 188
    .line 189
    .line 190
    move-result-object v1

    .line 191
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 192
    .line 193
    .line 194
    const-string v1, "color_gm3_tertiary"

    .line 195
    .line 196
    iget v2, p0, Lrro;->s:I

    .line 197
    .line 198
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 199
    .line 200
    .line 201
    move-result-object v1

    .line 202
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 203
    .line 204
    .line 205
    const-string v1, "color_gm3_on_tertiary"

    .line 206
    .line 207
    iget v2, p0, Lrro;->t:I

    .line 208
    .line 209
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 210
    .line 211
    .line 212
    move-result-object v1

    .line 213
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 214
    .line 215
    .line 216
    const-string v1, "color_gm3_tertiary_container"

    .line 217
    .line 218
    iget v2, p0, Lrro;->u:I

    .line 219
    .line 220
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 221
    .line 222
    .line 223
    move-result-object v1

    .line 224
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 225
    .line 226
    .line 227
    const-string v1, "color_gm3_on_tertiary_container"

    .line 228
    .line 229
    iget v2, p0, Lrro;->v:I

    .line 230
    .line 231
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 232
    .line 233
    .line 234
    move-result-object v1

    .line 235
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 236
    .line 237
    .line 238
    const-string v1, "color_gm3_tertiary_fixed"

    .line 239
    .line 240
    iget v2, p0, Lrro;->w:I

    .line 241
    .line 242
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 243
    .line 244
    .line 245
    move-result-object v1

    .line 246
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 247
    .line 248
    .line 249
    const-string v1, "color_gm3_tertiary_fixed_dim"

    .line 250
    .line 251
    iget v2, p0, Lrro;->x:I

    .line 252
    .line 253
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 254
    .line 255
    .line 256
    move-result-object v1

    .line 257
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 258
    .line 259
    .line 260
    const-string v1, "color_gm3_on_tertiary_fixed"

    .line 261
    .line 262
    iget v2, p0, Lrro;->C:I

    .line 263
    .line 264
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 265
    .line 266
    .line 267
    move-result-object v1

    .line 268
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 269
    .line 270
    .line 271
    const-string v1, "color_gm3_on_tertiary_fixed_variant"

    .line 272
    .line 273
    iget v2, p0, Lrro;->D:I

    .line 274
    .line 275
    invoke-static {v1, v2}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 276
    .line 277
    .line 278
    move-result-object v1

    .line 279
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 280
    .line 281
    .line 282
    iget v1, p0, Lrro;->y:I

    .line 283
    .line 284
    const-string v2, "color_gm3_error"

    .line 285
    .line 286
    invoke-static {v2, v1}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 287
    .line 288
    .line 289
    move-result-object v1

    .line 290
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 291
    .line 292
    .line 293
    iget v1, p0, Lrro;->z:I

    .line 294
    .line 295
    const-string v2, "color_gm3_onError"

    .line 296
    .line 297
    invoke-static {v2, v1}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 298
    .line 299
    .line 300
    move-result-object v1

    .line 301
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 302
    .line 303
    .line 304
    iget v1, p0, Lrro;->A:I

    .line 305
    .line 306
    const-string v2, "color_gm3_errorContainer"

    .line 307
    .line 308
    invoke-static {v2, v1}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 309
    .line 310
    .line 311
    move-result-object v1

    .line 312
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 313
    .line 314
    .line 315
    iget v1, p0, Lrro;->B:I

    .line 316
    .line 317
    const-string v2, "color_gm3_onErrorContainer"

    .line 318
    .line 319
    invoke-static {v2, v1}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 320
    .line 321
    .line 322
    move-result-object v1

    .line 323
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 324
    .line 325
    .line 326
    iget v1, p0, Lrro;->E:I

    .line 327
    .line 328
    const-string v2, "color_gm3_outline"

    .line 329
    .line 330
    invoke-static {v2, v1}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 331
    .line 332
    .line 333
    move-result-object v1

    .line 334
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 335
    .line 336
    .line 337
    iget v1, p0, Lrro;->F:I

    .line 338
    .line 339
    const-string v2, "color_gm3_outline_variant"

    .line 340
    .line 341
    invoke-static {v2, v1}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 342
    .line 343
    .line 344
    move-result-object v1

    .line 345
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 346
    .line 347
    .line 348
    iget v1, p0, Lrro;->G:I

    .line 349
    .line 350
    const-string v2, "color_gm3_background"

    .line 351
    .line 352
    invoke-static {v2, v1}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 353
    .line 354
    .line 355
    move-result-object v1

    .line 356
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 357
    .line 358
    .line 359
    iget v1, p0, Lrro;->H:I

    .line 360
    .line 361
    const-string v2, "color_gm3_on_background"

    .line 362
    .line 363
    invoke-static {v2, v1}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 364
    .line 365
    .line 366
    move-result-object v1

    .line 367
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 368
    .line 369
    .line 370
    iget v1, p0, Lrro;->I:I

    .line 371
    .line 372
    const-string v2, "color_gm3_surface"

    .line 373
    .line 374
    invoke-static {v2, v1}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 375
    .line 376
    .line 377
    move-result-object v1

    .line 378
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 379
    .line 380
    .line 381
    iget v1, p0, Lrro;->J:I

    .line 382
    .line 383
    const-string v2, "color_gm3_on_surface"

    .line 384
    .line 385
    invoke-static {v2, v1}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 386
    .line 387
    .line 388
    move-result-object v1

    .line 389
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 390
    .line 391
    .line 392
    iget v1, p0, Lrro;->K:I

    .line 393
    .line 394
    const-string v2, "color_gm3_surface_variant"

    .line 395
    .line 396
    invoke-static {v2, v1}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 397
    .line 398
    .line 399
    move-result-object v1

    .line 400
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 401
    .line 402
    .line 403
    iget v1, p0, Lrro;->L:I

    .line 404
    .line 405
    const-string v2, "color_gm3_on_surface_variant"

    .line 406
    .line 407
    invoke-static {v2, v1}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 408
    .line 409
    .line 410
    move-result-object v1

    .line 411
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 412
    .line 413
    .line 414
    iget v1, p0, Lrro;->M:I

    .line 415
    .line 416
    const-string v2, "color_gm3_surface_inverse"

    .line 417
    .line 418
    invoke-static {v2, v1}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 419
    .line 420
    .line 421
    move-result-object v1

    .line 422
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 423
    .line 424
    .line 425
    iget v1, p0, Lrro;->N:I

    .line 426
    .line 427
    const-string v2, "color_gm3_on_surface_inverse"

    .line 428
    .line 429
    invoke-static {v2, v1}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 430
    .line 431
    .line 432
    move-result-object v1

    .line 433
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 434
    .line 435
    .line 436
    iget v1, p0, Lrro;->O:I

    .line 437
    .line 438
    const-string v2, "color_gm3_surface_bright"

    .line 439
    .line 440
    invoke-static {v2, v1}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 441
    .line 442
    .line 443
    move-result-object v1

    .line 444
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 445
    .line 446
    .line 447
    iget v1, p0, Lrro;->P:I

    .line 448
    .line 449
    const-string v2, "color_gm3_surface_dim"

    .line 450
    .line 451
    invoke-static {v2, v1}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 452
    .line 453
    .line 454
    move-result-object v1

    .line 455
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 456
    .line 457
    .line 458
    iget v1, p0, Lrro;->Q:I

    .line 459
    .line 460
    const-string v2, "color_gm3_surface_container"

    .line 461
    .line 462
    invoke-static {v2, v1}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 463
    .line 464
    .line 465
    move-result-object v1

    .line 466
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 467
    .line 468
    .line 469
    iget v1, p0, Lrro;->R:I

    .line 470
    .line 471
    const-string v2, "color_gm3_surface_container_low"

    .line 472
    .line 473
    invoke-static {v2, v1}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 474
    .line 475
    .line 476
    move-result-object v1

    .line 477
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 478
    .line 479
    .line 480
    iget v1, p0, Lrro;->S:I

    .line 481
    .line 482
    const-string v2, "color_gm3_surface_container_lowest"

    .line 483
    .line 484
    invoke-static {v2, v1}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 485
    .line 486
    .line 487
    move-result-object v1

    .line 488
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 489
    .line 490
    .line 491
    iget v1, p0, Lrro;->T:I

    .line 492
    .line 493
    const-string v2, "color_gm3_surface_container_high"

    .line 494
    .line 495
    invoke-static {v2, v1}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 496
    .line 497
    .line 498
    move-result-object v1

    .line 499
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 500
    .line 501
    .line 502
    iget v1, p0, Lrro;->U:I

    .line 503
    .line 504
    const-string v2, "color_gm3_surface_container_highest"

    .line 505
    .line 506
    invoke-static {v2, v1}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 507
    .line 508
    .line 509
    move-result-object v1

    .line 510
    invoke-virtual {v0, v1}, Laawz;->aH(Lrwv;)V

    .line 511
    .line 512
    .line 513
    iget p0, p0, Lrro;->V:I

    .line 514
    .line 515
    const-string v1, "color_gm3_scrim"

    .line 516
    .line 517
    invoke-static {v1, p0}, Lrro;->c(Ljava/lang/String;I)Lrwv;

    .line 518
    .line 519
    .line 520
    move-result-object p0

    .line 521
    invoke-virtual {v0, p0}, Laawz;->aH(Lrwv;)V

    .line 522
    .line 523
    .line 524
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 525
    .line 526
    .line 527
    move-result-object p0

    .line 528
    check-cast p0, Lrwu;

    .line 529
    .line 530
    return-object p0
.end method

.method public final b()Ljava/lang/String;
    .locals 12

    .line 1
    iget-object v0, p0, Lrro;->W:Ljava/lang/String;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    new-instance v0, Lwrg;

    .line 6
    .line 7
    const-string v1, "-"

    .line 8
    .line 9
    invoke-direct {v0, v1}, Lwrg;-><init>(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    iget v1, p0, Lrro;->b:I

    .line 13
    .line 14
    iget v2, p0, Lrro;->c:I

    .line 15
    .line 16
    iget v3, p0, Lrro;->d:I

    .line 17
    .line 18
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 27
    .line 28
    .line 29
    move-result-object v3

    .line 30
    const/16 v4, 0x2d

    .line 31
    .line 32
    new-array v4, v4, [Ljava/lang/Object;

    .line 33
    .line 34
    const/4 v5, 0x0

    .line 35
    aput-object v3, v4, v5

    .line 36
    .line 37
    iget v3, p0, Lrro;->e:I

    .line 38
    .line 39
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 40
    .line 41
    .line 42
    move-result-object v3

    .line 43
    const/4 v6, 0x1

    .line 44
    aput-object v3, v4, v6

    .line 45
    .line 46
    iget v3, p0, Lrro;->f:I

    .line 47
    .line 48
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 49
    .line 50
    .line 51
    move-result-object v3

    .line 52
    const/4 v7, 0x2

    .line 53
    aput-object v3, v4, v7

    .line 54
    .line 55
    iget v3, p0, Lrro;->g:I

    .line 56
    .line 57
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    const/4 v8, 0x3

    .line 62
    aput-object v3, v4, v8

    .line 63
    .line 64
    iget v3, p0, Lrro;->h:I

    .line 65
    .line 66
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 67
    .line 68
    .line 69
    move-result-object v3

    .line 70
    const/4 v9, 0x4

    .line 71
    aput-object v3, v4, v9

    .line 72
    .line 73
    iget v3, p0, Lrro;->i:I

    .line 74
    .line 75
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 76
    .line 77
    .line 78
    move-result-object v3

    .line 79
    const/4 v10, 0x5

    .line 80
    aput-object v3, v4, v10

    .line 81
    .line 82
    iget v3, p0, Lrro;->j:I

    .line 83
    .line 84
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 85
    .line 86
    .line 87
    move-result-object v3

    .line 88
    const/4 v10, 0x6

    .line 89
    aput-object v3, v4, v10

    .line 90
    .line 91
    iget v3, p0, Lrro;->k:I

    .line 92
    .line 93
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 94
    .line 95
    .line 96
    move-result-object v3

    .line 97
    const/4 v10, 0x7

    .line 98
    aput-object v3, v4, v10

    .line 99
    .line 100
    iget v3, p0, Lrro;->l:I

    .line 101
    .line 102
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 103
    .line 104
    .line 105
    move-result-object v3

    .line 106
    const/16 v10, 0x8

    .line 107
    .line 108
    aput-object v3, v4, v10

    .line 109
    .line 110
    iget v3, p0, Lrro;->m:I

    .line 111
    .line 112
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 113
    .line 114
    .line 115
    move-result-object v3

    .line 116
    const/16 v10, 0x9

    .line 117
    .line 118
    aput-object v3, v4, v10

    .line 119
    .line 120
    iget v3, p0, Lrro;->n:I

    .line 121
    .line 122
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 123
    .line 124
    .line 125
    move-result-object v3

    .line 126
    const/16 v10, 0xa

    .line 127
    .line 128
    aput-object v3, v4, v10

    .line 129
    .line 130
    iget v3, p0, Lrro;->o:I

    .line 131
    .line 132
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 133
    .line 134
    .line 135
    move-result-object v3

    .line 136
    const/16 v10, 0xb

    .line 137
    .line 138
    aput-object v3, v4, v10

    .line 139
    .line 140
    iget v3, p0, Lrro;->p:I

    .line 141
    .line 142
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 143
    .line 144
    .line 145
    move-result-object v3

    .line 146
    const/16 v10, 0xc

    .line 147
    .line 148
    aput-object v3, v4, v10

    .line 149
    .line 150
    iget v3, p0, Lrro;->q:I

    .line 151
    .line 152
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 153
    .line 154
    .line 155
    move-result-object v3

    .line 156
    const/16 v10, 0xd

    .line 157
    .line 158
    aput-object v3, v4, v10

    .line 159
    .line 160
    iget v3, p0, Lrro;->r:I

    .line 161
    .line 162
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 163
    .line 164
    .line 165
    move-result-object v3

    .line 166
    const/16 v10, 0xe

    .line 167
    .line 168
    aput-object v3, v4, v10

    .line 169
    .line 170
    iget v3, p0, Lrro;->s:I

    .line 171
    .line 172
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 173
    .line 174
    .line 175
    move-result-object v3

    .line 176
    const/16 v10, 0xf

    .line 177
    .line 178
    aput-object v3, v4, v10

    .line 179
    .line 180
    iget v3, p0, Lrro;->t:I

    .line 181
    .line 182
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 183
    .line 184
    .line 185
    move-result-object v3

    .line 186
    const/16 v10, 0x10

    .line 187
    .line 188
    aput-object v3, v4, v10

    .line 189
    .line 190
    iget v3, p0, Lrro;->u:I

    .line 191
    .line 192
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 193
    .line 194
    .line 195
    move-result-object v3

    .line 196
    const/16 v10, 0x11

    .line 197
    .line 198
    aput-object v3, v4, v10

    .line 199
    .line 200
    iget v3, p0, Lrro;->v:I

    .line 201
    .line 202
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 203
    .line 204
    .line 205
    move-result-object v3

    .line 206
    const/16 v10, 0x12

    .line 207
    .line 208
    aput-object v3, v4, v10

    .line 209
    .line 210
    iget v3, p0, Lrro;->w:I

    .line 211
    .line 212
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 213
    .line 214
    .line 215
    move-result-object v3

    .line 216
    const/16 v10, 0x13

    .line 217
    .line 218
    aput-object v3, v4, v10

    .line 219
    .line 220
    iget v3, p0, Lrro;->x:I

    .line 221
    .line 222
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 223
    .line 224
    .line 225
    move-result-object v3

    .line 226
    const/16 v10, 0x14

    .line 227
    .line 228
    aput-object v3, v4, v10

    .line 229
    .line 230
    iget v3, p0, Lrro;->C:I

    .line 231
    .line 232
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 233
    .line 234
    .line 235
    move-result-object v3

    .line 236
    const/16 v10, 0x15

    .line 237
    .line 238
    aput-object v3, v4, v10

    .line 239
    .line 240
    iget v3, p0, Lrro;->D:I

    .line 241
    .line 242
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 243
    .line 244
    .line 245
    move-result-object v3

    .line 246
    const/16 v10, 0x16

    .line 247
    .line 248
    aput-object v3, v4, v10

    .line 249
    .line 250
    iget v3, p0, Lrro;->y:I

    .line 251
    .line 252
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 253
    .line 254
    .line 255
    move-result-object v3

    .line 256
    const/16 v10, 0x17

    .line 257
    .line 258
    aput-object v3, v4, v10

    .line 259
    .line 260
    iget v3, p0, Lrro;->z:I

    .line 261
    .line 262
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 263
    .line 264
    .line 265
    move-result-object v3

    .line 266
    const/16 v10, 0x18

    .line 267
    .line 268
    aput-object v3, v4, v10

    .line 269
    .line 270
    iget v3, p0, Lrro;->A:I

    .line 271
    .line 272
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 273
    .line 274
    .line 275
    move-result-object v3

    .line 276
    const/16 v10, 0x19

    .line 277
    .line 278
    aput-object v3, v4, v10

    .line 279
    .line 280
    iget v3, p0, Lrro;->B:I

    .line 281
    .line 282
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 283
    .line 284
    .line 285
    move-result-object v3

    .line 286
    const/16 v10, 0x1a

    .line 287
    .line 288
    aput-object v3, v4, v10

    .line 289
    .line 290
    iget v3, p0, Lrro;->E:I

    .line 291
    .line 292
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 293
    .line 294
    .line 295
    move-result-object v3

    .line 296
    const/16 v10, 0x1b

    .line 297
    .line 298
    aput-object v3, v4, v10

    .line 299
    .line 300
    iget v3, p0, Lrro;->F:I

    .line 301
    .line 302
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 303
    .line 304
    .line 305
    move-result-object v3

    .line 306
    const/16 v10, 0x1c

    .line 307
    .line 308
    aput-object v3, v4, v10

    .line 309
    .line 310
    iget v3, p0, Lrro;->G:I

    .line 311
    .line 312
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 313
    .line 314
    .line 315
    move-result-object v3

    .line 316
    iget v10, p0, Lrro;->H:I

    .line 317
    .line 318
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 319
    .line 320
    .line 321
    move-result-object v10

    .line 322
    const/16 v11, 0x1e

    .line 323
    .line 324
    aput-object v10, v4, v11

    .line 325
    .line 326
    iget v10, p0, Lrro;->I:I

    .line 327
    .line 328
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 329
    .line 330
    .line 331
    move-result-object v10

    .line 332
    const/16 v11, 0x1f

    .line 333
    .line 334
    aput-object v10, v4, v11

    .line 335
    .line 336
    iget v10, p0, Lrro;->J:I

    .line 337
    .line 338
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 339
    .line 340
    .line 341
    move-result-object v10

    .line 342
    const/16 v11, 0x20

    .line 343
    .line 344
    aput-object v10, v4, v11

    .line 345
    .line 346
    iget v10, p0, Lrro;->K:I

    .line 347
    .line 348
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 349
    .line 350
    .line 351
    move-result-object v10

    .line 352
    const/16 v11, 0x21

    .line 353
    .line 354
    aput-object v10, v4, v11

    .line 355
    .line 356
    iget v10, p0, Lrro;->L:I

    .line 357
    .line 358
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 359
    .line 360
    .line 361
    move-result-object v10

    .line 362
    const/16 v11, 0x22

    .line 363
    .line 364
    aput-object v10, v4, v11

    .line 365
    .line 366
    iget v10, p0, Lrro;->M:I

    .line 367
    .line 368
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 369
    .line 370
    .line 371
    move-result-object v10

    .line 372
    const/16 v11, 0x23

    .line 373
    .line 374
    aput-object v10, v4, v11

    .line 375
    .line 376
    iget v10, p0, Lrro;->N:I

    .line 377
    .line 378
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 379
    .line 380
    .line 381
    move-result-object v10

    .line 382
    const/16 v11, 0x24

    .line 383
    .line 384
    aput-object v10, v4, v11

    .line 385
    .line 386
    iget v10, p0, Lrro;->O:I

    .line 387
    .line 388
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 389
    .line 390
    .line 391
    move-result-object v10

    .line 392
    const/16 v11, 0x25

    .line 393
    .line 394
    aput-object v10, v4, v11

    .line 395
    .line 396
    iget v10, p0, Lrro;->P:I

    .line 397
    .line 398
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 399
    .line 400
    .line 401
    move-result-object v10

    .line 402
    const/16 v11, 0x26

    .line 403
    .line 404
    aput-object v10, v4, v11

    .line 405
    .line 406
    iget v10, p0, Lrro;->Q:I

    .line 407
    .line 408
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 409
    .line 410
    .line 411
    move-result-object v10

    .line 412
    const/16 v11, 0x27

    .line 413
    .line 414
    aput-object v10, v4, v11

    .line 415
    .line 416
    iget v10, p0, Lrro;->R:I

    .line 417
    .line 418
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 419
    .line 420
    .line 421
    move-result-object v10

    .line 422
    const/16 v11, 0x28

    .line 423
    .line 424
    aput-object v10, v4, v11

    .line 425
    .line 426
    iget v10, p0, Lrro;->S:I

    .line 427
    .line 428
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 429
    .line 430
    .line 431
    move-result-object v10

    .line 432
    const/16 v11, 0x29

    .line 433
    .line 434
    aput-object v10, v4, v11

    .line 435
    .line 436
    iget v10, p0, Lrro;->T:I

    .line 437
    .line 438
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 439
    .line 440
    .line 441
    move-result-object v10

    .line 442
    const/16 v11, 0x2a

    .line 443
    .line 444
    aput-object v10, v4, v11

    .line 445
    .line 446
    iget v10, p0, Lrro;->U:I

    .line 447
    .line 448
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 449
    .line 450
    .line 451
    move-result-object v10

    .line 452
    const/16 v11, 0x2b

    .line 453
    .line 454
    aput-object v10, v4, v11

    .line 455
    .line 456
    iget v10, p0, Lrro;->V:I

    .line 457
    .line 458
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 459
    .line 460
    .line 461
    move-result-object v10

    .line 462
    const/16 v11, 0x1d

    .line 463
    .line 464
    aput-object v3, v4, v11

    .line 465
    .line 466
    const/16 v11, 0x2c

    .line 467
    .line 468
    aput-object v10, v4, v11

    .line 469
    .line 470
    invoke-virtual {v0, v1, v2, v4}, Lwrg;->g(Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/String;

    .line 471
    .line 472
    .line 473
    move-result-object v0

    .line 474
    invoke-static {v0}, Lslv;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 475
    .line 476
    .line 477
    move-result-object v0

    .line 478
    iget-boolean v2, p0, Lrro;->a:Z

    .line 479
    .line 480
    sget-object v4, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 481
    .line 482
    if-eq v6, v2, :cond_0

    .line 483
    .line 484
    const-string v2, "dark"

    .line 485
    .line 486
    goto :goto_0

    .line 487
    :cond_0
    const-string v2, "light"

    .line 488
    .line 489
    :goto_0
    new-array v9, v9, [Ljava/lang/Object;

    .line 490
    .line 491
    aput-object v2, v9, v5

    .line 492
    .line 493
    aput-object v3, v9, v6

    .line 494
    .line 495
    aput-object v1, v9, v7

    .line 496
    .line 497
    aput-object v0, v9, v8

    .line 498
    .line 499
    const-string v0, "gm3-%s-%x-%x-%s"

    .line 500
    .line 501
    invoke-static {v4, v0, v9}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 502
    .line 503
    .line 504
    move-result-object v0

    .line 505
    iput-object v0, p0, Lrro;->W:Ljava/lang/String;

    .line 506
    .line 507
    :cond_1
    return-object v0
.end method
