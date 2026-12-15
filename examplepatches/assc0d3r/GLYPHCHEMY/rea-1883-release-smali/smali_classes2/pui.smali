.class public final synthetic Lpui;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwsj;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lpui;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lpui;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 8

    .line 1
    iget v0, p0, Lpui;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lpui;->a:Ljava/lang/Object;

    .line 8
    .line 9
    move-object v0, p0

    .line 10
    check-cast v0, Lpvc;

    .line 11
    .line 12
    iget-boolean v0, v0, Lpvc;->z:Z

    .line 13
    .line 14
    if-eqz v0, :cond_e

    .line 15
    .line 16
    check-cast p0, Lpux;

    .line 17
    .line 18
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-virtual {p0}, Lptl;->l()I

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    goto/16 :goto_4

    .line 27
    .line 28
    :pswitch_0
    iget-object p0, p0, Lpui;->a:Ljava/lang/Object;

    .line 29
    .line 30
    move-object v0, p0

    .line 31
    check-cast v0, Lpvc;

    .line 32
    .line 33
    iget-boolean v0, v0, Lpvc;->z:Z

    .line 34
    .line 35
    if-nez v0, :cond_0

    .line 36
    .line 37
    move-object v0, p0

    .line 38
    check-cast v0, Lpux;

    .line 39
    .line 40
    invoke-virtual {v0}, Lpux;->ak()Lptl;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    invoke-virtual {v1}, Lptl;->i()I

    .line 45
    .line 46
    .line 47
    move-result v1

    .line 48
    invoke-virtual {v0}, Lpux;->aj()I

    .line 49
    .line 50
    .line 51
    move-result v0

    .line 52
    add-int/2addr v1, v0

    .line 53
    check-cast p0, Lpqz;

    .line 54
    .line 55
    invoke-virtual {p0, v1}, Lpqz;->iO(I)I

    .line 56
    .line 57
    .line 58
    move-result v1

    .line 59
    :cond_0
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    return-object p0

    .line 64
    :pswitch_1
    iget-object p0, p0, Lpui;->a:Ljava/lang/Object;

    .line 65
    .line 66
    check-cast p0, Lpux;

    .line 67
    .line 68
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    invoke-virtual {p0}, Lptl;->s()I

    .line 73
    .line 74
    .line 75
    move-result p0

    .line 76
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    return-object p0

    .line 81
    :pswitch_2
    iget-object p0, p0, Lpui;->a:Ljava/lang/Object;

    .line 82
    .line 83
    check-cast p0, Lpux;

    .line 84
    .line 85
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    invoke-virtual {p0}, Lptl;->m()I

    .line 90
    .line 91
    .line 92
    move-result p0

    .line 93
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    return-object p0

    .line 98
    :pswitch_3
    iget-object p0, p0, Lpui;->a:Ljava/lang/Object;

    .line 99
    .line 100
    check-cast p0, Lpux;

    .line 101
    .line 102
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    invoke-virtual {p0}, Lptl;->g()I

    .line 107
    .line 108
    .line 109
    move-result p0

    .line 110
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    return-object p0

    .line 115
    :pswitch_4
    iget-object p0, p0, Lpui;->a:Ljava/lang/Object;

    .line 116
    .line 117
    check-cast p0, Lptv;

    .line 118
    .line 119
    invoke-virtual {p0}, Lptv;->J()Lmrd;

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    return-object p0

    .line 124
    :pswitch_5
    iget-object p0, p0, Lpui;->a:Ljava/lang/Object;

    .line 125
    .line 126
    check-cast p0, Lpux;

    .line 127
    .line 128
    iget-boolean p0, p0, Lpux;->z:Z

    .line 129
    .line 130
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 131
    .line 132
    .line 133
    move-result-object p0

    .line 134
    return-object p0

    .line 135
    :pswitch_6
    iget-object p0, p0, Lpui;->a:Ljava/lang/Object;

    .line 136
    .line 137
    check-cast p0, Lpux;

    .line 138
    .line 139
    iget-object v0, p0, Lpux;->e:Landroid/graphics/Rect;

    .line 140
    .line 141
    iget-object p0, p0, Lpux;->j:Lpsu;

    .line 142
    .line 143
    invoke-interface {p0, v0}, Lpsu;->a(Landroid/graphics/Rect;)Landroid/graphics/Rect;

    .line 144
    .line 145
    .line 146
    move-result-object p0

    .line 147
    return-object p0

    .line 148
    :pswitch_7
    iget-object p0, p0, Lpui;->a:Ljava/lang/Object;

    .line 149
    .line 150
    return-object p0

    .line 151
    :pswitch_8
    iget-object p0, p0, Lpui;->a:Ljava/lang/Object;

    .line 152
    .line 153
    check-cast p0, Lpux;

    .line 154
    .line 155
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 156
    .line 157
    .line 158
    move-result-object p0

    .line 159
    invoke-virtual {p0}, Lptl;->d()F

    .line 160
    .line 161
    .line 162
    move-result p0

    .line 163
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 164
    .line 165
    .line 166
    move-result-object p0

    .line 167
    return-object p0

    .line 168
    :pswitch_9
    iget-object p0, p0, Lpui;->a:Ljava/lang/Object;

    .line 169
    .line 170
    check-cast p0, Lptv;

    .line 171
    .line 172
    invoke-virtual {p0}, Lptv;->J()Lmrd;

    .line 173
    .line 174
    .line 175
    move-result-object p0

    .line 176
    return-object p0

    .line 177
    :pswitch_a
    iget-object p0, p0, Lpui;->a:Ljava/lang/Object;

    .line 178
    .line 179
    move-object v0, p0

    .line 180
    check-cast v0, Lpun;

    .line 181
    .line 182
    iget-boolean v0, v0, Lpun;->z:Z

    .line 183
    .line 184
    if-eqz v0, :cond_1

    .line 185
    .line 186
    check-cast p0, Lpux;

    .line 187
    .line 188
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 189
    .line 190
    .line 191
    move-result-object p0

    .line 192
    invoke-virtual {p0}, Lptl;->u()Landroid/graphics/Rect;

    .line 193
    .line 194
    .line 195
    move-result-object p0

    .line 196
    return-object p0

    .line 197
    :cond_1
    sget-object p0, Lptk;->a:Landroid/graphics/Rect;

    .line 198
    .line 199
    return-object p0

    .line 200
    :pswitch_b
    iget-object p0, p0, Lpui;->a:Ljava/lang/Object;

    .line 201
    .line 202
    move-object v0, p0

    .line 203
    check-cast v0, Lpun;

    .line 204
    .line 205
    iget-boolean v0, v0, Lpun;->z:Z

    .line 206
    .line 207
    if-eqz v0, :cond_2

    .line 208
    .line 209
    check-cast p0, Lpux;

    .line 210
    .line 211
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    invoke-virtual {p0}, Lptl;->w()Landroid/graphics/Rect;

    .line 216
    .line 217
    .line 218
    move-result-object p0

    .line 219
    return-object p0

    .line 220
    :cond_2
    sget-object p0, Lptk;->a:Landroid/graphics/Rect;

    .line 221
    .line 222
    return-object p0

    .line 223
    :pswitch_c
    iget-object p0, p0, Lpui;->a:Ljava/lang/Object;

    .line 224
    .line 225
    move-object v0, p0

    .line 226
    check-cast v0, Lpun;

    .line 227
    .line 228
    iget-boolean v0, v0, Lpun;->z:Z

    .line 229
    .line 230
    if-eqz v0, :cond_3

    .line 231
    .line 232
    check-cast p0, Lpux;

    .line 233
    .line 234
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 235
    .line 236
    .line 237
    move-result-object p0

    .line 238
    invoke-virtual {p0}, Lptl;->v()Landroid/graphics/Rect;

    .line 239
    .line 240
    .line 241
    move-result-object p0

    .line 242
    return-object p0

    .line 243
    :cond_3
    sget-object p0, Lptk;->a:Landroid/graphics/Rect;

    .line 244
    .line 245
    return-object p0

    .line 246
    :pswitch_d
    iget-object p0, p0, Lpui;->a:Ljava/lang/Object;

    .line 247
    .line 248
    move-object v0, p0

    .line 249
    check-cast v0, Lpun;

    .line 250
    .line 251
    iget-boolean v0, v0, Lpun;->z:Z

    .line 252
    .line 253
    if-eqz v0, :cond_4

    .line 254
    .line 255
    check-cast p0, Lpux;

    .line 256
    .line 257
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 258
    .line 259
    .line 260
    move-result-object p0

    .line 261
    invoke-virtual {p0}, Lptl;->l()I

    .line 262
    .line 263
    .line 264
    move-result p0

    .line 265
    goto :goto_0

    .line 266
    :cond_4
    check-cast p0, Lpux;

    .line 267
    .line 268
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 269
    .line 270
    .line 271
    move-result-object p0

    .line 272
    invoke-virtual {p0}, Lptl;->h()I

    .line 273
    .line 274
    .line 275
    move-result p0

    .line 276
    :goto_0
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 277
    .line 278
    .line 279
    move-result-object p0

    .line 280
    return-object p0

    .line 281
    :pswitch_e
    iget-object p0, p0, Lpui;->a:Ljava/lang/Object;

    .line 282
    .line 283
    move-object v0, p0

    .line 284
    check-cast v0, Lpun;

    .line 285
    .line 286
    iget-boolean v1, v0, Lpun;->n:Z

    .line 287
    .line 288
    if-eqz v1, :cond_5

    .line 289
    .line 290
    const/high16 p0, 0x3f800000    # 1.0f

    .line 291
    .line 292
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 293
    .line 294
    .line 295
    move-result-object p0

    .line 296
    return-object p0

    .line 297
    :cond_5
    iget-boolean v0, v0, Lpun;->z:Z

    .line 298
    .line 299
    if-eqz v0, :cond_6

    .line 300
    .line 301
    check-cast p0, Lpux;

    .line 302
    .line 303
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 304
    .line 305
    .line 306
    move-result-object p0

    .line 307
    invoke-virtual {p0}, Lptl;->c()F

    .line 308
    .line 309
    .line 310
    move-result p0

    .line 311
    float-to-double v0, p0

    .line 312
    invoke-static {v0, v1}, Ljava/lang/Math;->sqrt(D)D

    .line 313
    .line 314
    .line 315
    move-result-wide v0

    .line 316
    double-to-float p0, v0

    .line 317
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 318
    .line 319
    .line 320
    move-result-object p0

    .line 321
    return-object p0

    .line 322
    :cond_6
    check-cast p0, Lpux;

    .line 323
    .line 324
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 325
    .line 326
    .line 327
    move-result-object p0

    .line 328
    invoke-virtual {p0}, Lptl;->b()F

    .line 329
    .line 330
    .line 331
    move-result p0

    .line 332
    float-to-double v0, p0

    .line 333
    invoke-static {v0, v1}, Ljava/lang/Math;->sqrt(D)D

    .line 334
    .line 335
    .line 336
    move-result-wide v0

    .line 337
    double-to-float p0, v0

    .line 338
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 339
    .line 340
    .line 341
    move-result-object p0

    .line 342
    return-object p0

    .line 343
    :pswitch_f
    iget-object p0, p0, Lpui;->a:Ljava/lang/Object;

    .line 344
    .line 345
    move-object v0, p0

    .line 346
    check-cast v0, Lpun;

    .line 347
    .line 348
    iget-boolean v0, v0, Lpun;->z:Z

    .line 349
    .line 350
    if-eqz v0, :cond_7

    .line 351
    .line 352
    check-cast p0, Lpux;

    .line 353
    .line 354
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 355
    .line 356
    .line 357
    move-result-object p0

    .line 358
    invoke-virtual {p0}, Lptl;->c()F

    .line 359
    .line 360
    .line 361
    move-result p0

    .line 362
    goto :goto_1

    .line 363
    :cond_7
    check-cast p0, Lpux;

    .line 364
    .line 365
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 366
    .line 367
    .line 368
    move-result-object p0

    .line 369
    invoke-virtual {p0}, Lptl;->b()F

    .line 370
    .line 371
    .line 372
    move-result p0

    .line 373
    :goto_1
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 374
    .line 375
    .line 376
    move-result-object p0

    .line 377
    return-object p0

    .line 378
    :pswitch_10
    iget-object p0, p0, Lpui;->a:Ljava/lang/Object;

    .line 379
    .line 380
    move-object v0, p0

    .line 381
    check-cast v0, Lpun;

    .line 382
    .line 383
    iget-boolean v0, v0, Lpun;->z:Z

    .line 384
    .line 385
    if-eqz v0, :cond_8

    .line 386
    .line 387
    check-cast p0, Lpux;

    .line 388
    .line 389
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 390
    .line 391
    .line 392
    move-result-object p0

    .line 393
    invoke-virtual {p0}, Lptl;->j()I

    .line 394
    .line 395
    .line 396
    move-result p0

    .line 397
    goto :goto_2

    .line 398
    :cond_8
    check-cast p0, Lpux;

    .line 399
    .line 400
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 401
    .line 402
    .line 403
    move-result-object p0

    .line 404
    invoke-virtual {p0}, Lptl;->i()I

    .line 405
    .line 406
    .line 407
    move-result p0

    .line 408
    :goto_2
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 409
    .line 410
    .line 411
    move-result-object p0

    .line 412
    return-object p0

    .line 413
    :pswitch_11
    iget-object p0, p0, Lpui;->a:Ljava/lang/Object;

    .line 414
    .line 415
    move-object v0, p0

    .line 416
    check-cast v0, Lpun;

    .line 417
    .line 418
    iget-object v2, v0, Lpun;->x:Lptl;

    .line 419
    .line 420
    if-eqz v2, :cond_a

    .line 421
    .line 422
    invoke-virtual {v2}, Lptl;->m()I

    .line 423
    .line 424
    .line 425
    move-result v2

    .line 426
    iget-object v3, v0, Lpun;->x:Lptl;

    .line 427
    .line 428
    invoke-virtual {v3}, Lptl;->s()I

    .line 429
    .line 430
    .line 431
    move-result v3

    .line 432
    invoke-static {v2, v3}, Ljava/lang/Math;->min(II)I

    .line 433
    .line 434
    .line 435
    move-result v2

    .line 436
    iget-object v3, v0, Lpun;->x:Lptl;

    .line 437
    .line 438
    invoke-virtual {v3}, Lptl;->m()I

    .line 439
    .line 440
    .line 441
    move-result v3

    .line 442
    iget-object v4, v0, Lpun;->x:Lptl;

    .line 443
    .line 444
    invoke-virtual {v4}, Lptl;->s()I

    .line 445
    .line 446
    .line 447
    move-result v4

    .line 448
    invoke-static {v3, v4}, Ljava/lang/Math;->max(II)I

    .line 449
    .line 450
    .line 451
    move-result v3

    .line 452
    iget-object v4, v0, Lpun;->x:Lptl;

    .line 453
    .line 454
    invoke-virtual {v4}, Lptl;->m()I

    .line 455
    .line 456
    .line 457
    move-result v4

    .line 458
    iget-object v5, v0, Lpun;->x:Lptl;

    .line 459
    .line 460
    iget-object v6, v0, Lpun;->o:Lpvm;

    .line 461
    .line 462
    sget-object v7, Lpvm;->b:Lpvm;

    .line 463
    .line 464
    if-eq v6, v7, :cond_9

    .line 465
    .line 466
    move v2, v3

    .line 467
    :cond_9
    invoke-virtual {v5, v2}, Lptl;->A(I)V

    .line 468
    .line 469
    .line 470
    iget-object v2, v0, Lpun;->x:Lptl;

    .line 471
    .line 472
    invoke-virtual {v2}, Lptl;->m()I

    .line 473
    .line 474
    .line 475
    move-result v2

    .line 476
    if-eq v4, v2, :cond_a

    .line 477
    .line 478
    invoke-virtual {v0}, Lpun;->H()V

    .line 479
    .line 480
    .line 481
    :cond_a
    iget-boolean v2, v0, Lpun;->z:Z

    .line 482
    .line 483
    if-eqz v2, :cond_c

    .line 484
    .line 485
    iget-object v2, v0, Lpun;->o:Lpvm;

    .line 486
    .line 487
    sget-object v3, Lpvm;->b:Lpvm;

    .line 488
    .line 489
    if-ne v2, v3, :cond_b

    .line 490
    .line 491
    check-cast p0, Lpux;

    .line 492
    .line 493
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 494
    .line 495
    .line 496
    move-result-object p0

    .line 497
    invoke-virtual {p0}, Lptl;->t()I

    .line 498
    .line 499
    .line 500
    move-result v1

    .line 501
    goto :goto_3

    .line 502
    :cond_b
    iget-object v2, v0, Lpun;->x:Lptl;

    .line 503
    .line 504
    if-eqz v2, :cond_d

    .line 505
    .line 506
    iget-object v0, v0, Lpun;->e:Landroid/graphics/Rect;

    .line 507
    .line 508
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 509
    .line 510
    .line 511
    move-result v0

    .line 512
    check-cast p0, Lpux;

    .line 513
    .line 514
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 515
    .line 516
    .line 517
    move-result-object v1

    .line 518
    invoke-virtual {v1}, Lptl;->t()I

    .line 519
    .line 520
    .line 521
    move-result v1

    .line 522
    sub-int/2addr v0, v1

    .line 523
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 524
    .line 525
    .line 526
    move-result-object p0

    .line 527
    invoke-virtual {p0}, Lptl;->l()I

    .line 528
    .line 529
    .line 530
    move-result p0

    .line 531
    sub-int v1, v0, p0

    .line 532
    .line 533
    goto :goto_3

    .line 534
    :cond_c
    check-cast p0, Lpux;

    .line 535
    .line 536
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 537
    .line 538
    .line 539
    move-result-object p0

    .line 540
    invoke-virtual {p0}, Lptl;->m()I

    .line 541
    .line 542
    .line 543
    move-result v1

    .line 544
    :cond_d
    :goto_3
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 545
    .line 546
    .line 547
    move-result-object p0

    .line 548
    goto :goto_5

    .line 549
    :pswitch_12
    iget-object p0, p0, Lpui;->a:Ljava/lang/Object;

    .line 550
    .line 551
    check-cast p0, Lpux;

    .line 552
    .line 553
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 554
    .line 555
    .line 556
    move-result-object p0

    .line 557
    invoke-virtual {p0}, Lptl;->s()I

    .line 558
    .line 559
    .line 560
    move-result p0

    .line 561
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 562
    .line 563
    .line 564
    move-result-object p0

    .line 565
    goto :goto_5

    .line 566
    :pswitch_13
    iget-object p0, p0, Lpui;->a:Ljava/lang/Object;

    .line 567
    .line 568
    check-cast p0, Lptv;

    .line 569
    .line 570
    invoke-virtual {p0}, Lptv;->J()Lmrd;

    .line 571
    .line 572
    .line 573
    move-result-object p0

    .line 574
    goto :goto_5

    .line 575
    :cond_e
    check-cast p0, Lpux;

    .line 576
    .line 577
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 578
    .line 579
    .line 580
    move-result-object p0

    .line 581
    invoke-virtual {p0}, Lptl;->h()I

    .line 582
    .line 583
    .line 584
    move-result p0

    .line 585
    :goto_4
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 586
    .line 587
    .line 588
    move-result-object p0

    .line 589
    :goto_5
    return-object p0

    .line 590
    nop

    .line 591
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
