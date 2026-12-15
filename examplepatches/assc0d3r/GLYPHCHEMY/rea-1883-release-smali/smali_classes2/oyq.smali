.class public final Loyq;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field private A:Z

.field private B:Z

.field private C:Lj$/time/Duration;

.field private D:Z

.field private E:Z

.field private F:Z

.field private G:Z

.field private H:Z

.field private I:Z

.field private J:I

.field public a:Loyw;

.field public b:Loyy;

.field public c:Loyy;

.field public d:Landroid/view/View;

.field public e:Loyv;

.field public f:Loys;

.field public g:Loys;

.field public h:Loyx;

.field public i:Ljava/lang/CharSequence;

.field public j:Ljava/util/function/Consumer;

.field public k:Ljava/lang/Runnable;

.field public l:Ljava/util/function/Consumer;

.field public m:Loyt;

.field private n:Ljava/lang/String;

.field private o:I

.field private p:Z

.field private q:I

.field private r:Z

.field private s:I

.field private t:I

.field private u:Lj$/time/Duration;

.field private v:Z

.field private w:Lj$/time/Duration;

.field private x:Ljava/lang/CharSequence;

.field private y:I

.field private z:I


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final A(I)V
    .locals 0

    .line 1
    iput p1, p0, Loyq;->o:I

    .line 2
    .line 3
    iget p1, p0, Loyq;->J:I

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x1

    .line 6
    .line 7
    iput p1, p0, Loyq;->J:I

    .line 8
    .line 9
    return-void
.end method

.method public final a()Loyz;
    .locals 37

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-virtual {v0}, Loyq;->c()Lj$/time/Duration;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v1}, Lj$/time/Duration;->isNegative()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-nez v1, :cond_2a

    .line 12
    .line 13
    invoke-virtual {v0}, Loyq;->d()Lj$/time/Duration;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    invoke-virtual {v1}, Lj$/time/Duration;->isNegative()Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-nez v1, :cond_29

    .line 22
    .line 23
    iget-object v1, v0, Loyq;->C:Lj$/time/Duration;

    .line 24
    .line 25
    if-eqz v1, :cond_28

    .line 26
    .line 27
    invoke-virtual {v1}, Lj$/time/Duration;->isNegative()Z

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    if-nez v1, :cond_27

    .line 32
    .line 33
    invoke-virtual {v0}, Loyq;->c()Lj$/time/Duration;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    invoke-virtual {v1}, Lj$/time/Duration;->isZero()Z

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    if-nez v1, :cond_0

    .line 42
    .line 43
    invoke-virtual {v0}, Loyq;->d()Lj$/time/Duration;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    invoke-virtual {v0}, Loyq;->c()Lj$/time/Duration;

    .line 48
    .line 49
    .line 50
    move-result-object v2

    .line 51
    invoke-virtual {v1, v2}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 52
    .line 53
    .line 54
    move-result v1

    .line 55
    if-lez v1, :cond_0

    .line 56
    .line 57
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 58
    .line 59
    const-string v1, "Tooltip displayDuration should be larger or equal to minDisplayDuration."

    .line 60
    .line 61
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    throw v0

    .line 65
    :cond_0
    iget v1, v0, Loyq;->J:I

    .line 66
    .line 67
    and-int/lit8 v2, v1, 0x1

    .line 68
    .line 69
    if-eqz v2, :cond_26

    .line 70
    .line 71
    iget v2, v0, Loyq;->o:I

    .line 72
    .line 73
    if-eqz v2, :cond_25

    .line 74
    .line 75
    and-int/lit8 v1, v1, 0x40

    .line 76
    .line 77
    if-eqz v1, :cond_24

    .line 78
    .line 79
    iget-boolean v1, v0, Loyq;->v:Z

    .line 80
    .line 81
    if-eqz v1, :cond_1

    .line 82
    .line 83
    invoke-virtual {v0}, Loyq;->b()Loyw;

    .line 84
    .line 85
    .line 86
    move-result-object v1

    .line 87
    sget-object v2, Loyw;->b:Loyw;

    .line 88
    .line 89
    if-eq v1, v2, :cond_1

    .line 90
    .line 91
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 92
    .line 93
    const-string v1, "shouldHideKeyboardHeaderView only supports ONBOARDING_BANNER"

    .line 94
    .line 95
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    throw v0

    .line 99
    :cond_1
    iget-object v1, v0, Loyq;->h:Loyx;

    .line 100
    .line 101
    if-eqz v1, :cond_23

    .line 102
    .line 103
    sget-object v2, Loyx;->a:Loyx;

    .line 104
    .line 105
    if-eq v1, v2, :cond_3

    .line 106
    .line 107
    invoke-virtual {v0}, Loyq;->b()Loyw;

    .line 108
    .line 109
    .line 110
    move-result-object v1

    .line 111
    sget-object v2, Loyw;->a:Loyw;

    .line 112
    .line 113
    if-eq v1, v2, :cond_2

    .line 114
    .line 115
    invoke-virtual {v0}, Loyq;->b()Loyw;

    .line 116
    .line 117
    .line 118
    move-result-object v1

    .line 119
    sget-object v2, Loyw;->d:Loyw;

    .line 120
    .line 121
    if-eq v1, v2, :cond_2

    .line 122
    .line 123
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 124
    .line 125
    invoke-virtual {v0}, Loyq;->b()Loyw;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    invoke-virtual {v0}, Loyw;->name()Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object v0

    .line 133
    new-instance v2, Ljava/lang/StringBuilder;

    .line 134
    .line 135
    const-string v3, "Type "

    .line 136
    .line 137
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 138
    .line 139
    .line 140
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 141
    .line 142
    .line 143
    const-string v0, ": touch to dismiss not supported for this type."

    .line 144
    .line 145
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 146
    .line 147
    .line 148
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 149
    .line 150
    .line 151
    move-result-object v0

    .line 152
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    throw v1

    .line 156
    :cond_2
    invoke-virtual {v0}, Loyq;->e()Z

    .line 157
    .line 158
    .line 159
    move-result v1

    .line 160
    if-nez v1, :cond_3

    .line 161
    .line 162
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 163
    .line 164
    const-string v1, "Tooltip displayExclusively should be true if touchToDismiss is true."

    .line 165
    .line 166
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 167
    .line 168
    .line 169
    throw v0

    .line 170
    :cond_3
    iget v1, v0, Loyq;->J:I

    .line 171
    .line 172
    and-int/lit16 v1, v1, 0x400

    .line 173
    .line 174
    if-eqz v1, :cond_22

    .line 175
    .line 176
    iget-boolean v1, v0, Loyq;->B:Z

    .line 177
    .line 178
    if-eqz v1, :cond_4

    .line 179
    .line 180
    invoke-virtual {v0}, Loyq;->e()Z

    .line 181
    .line 182
    .line 183
    move-result v1

    .line 184
    if-nez v1, :cond_4

    .line 185
    .line 186
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 187
    .line 188
    const-string v1, "Tooltip displayExclusively should be true if displayAggressively is true."

    .line 189
    .line 190
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 191
    .line 192
    .line 193
    throw v0

    .line 194
    :cond_4
    invoke-virtual {v0}, Loyq;->b()Loyw;

    .line 195
    .line 196
    .line 197
    move-result-object v1

    .line 198
    sget-object v2, Loyw;->a:Loyw;

    .line 199
    .line 200
    if-ne v1, v2, :cond_5

    .line 201
    .line 202
    iget-object v1, v0, Loyq;->e:Loyv;

    .line 203
    .line 204
    if-nez v1, :cond_8

    .line 205
    .line 206
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 207
    .line 208
    const-string v1, "Type TOOLTIP: positionProvider should not be null."

    .line 209
    .line 210
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 211
    .line 212
    .line 213
    throw v0

    .line 214
    :cond_5
    invoke-virtual {v0}, Loyq;->b()Loyw;

    .line 215
    .line 216
    .line 217
    move-result-object v1

    .line 218
    sget-object v2, Loyw;->b:Loyw;

    .line 219
    .line 220
    if-ne v1, v2, :cond_8

    .line 221
    .line 222
    iget-object v1, v0, Loyq;->d:Landroid/view/View;

    .line 223
    .line 224
    if-nez v1, :cond_7

    .line 225
    .line 226
    iget v1, v0, Loyq;->J:I

    .line 227
    .line 228
    and-int/lit8 v1, v1, 0x4

    .line 229
    .line 230
    if-eqz v1, :cond_6

    .line 231
    .line 232
    iget v1, v0, Loyq;->q:I

    .line 233
    .line 234
    if-nez v1, :cond_7

    .line 235
    .line 236
    iget-object v1, v0, Loyq;->e:Loyv;

    .line 237
    .line 238
    if-eqz v1, :cond_8

    .line 239
    .line 240
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 241
    .line 242
    const-string v1, "Type ONBOARDING_TOOLTIP: positionProvider should not be set."

    .line 243
    .line 244
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 245
    .line 246
    .line 247
    throw v0

    .line 248
    :cond_6
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 249
    .line 250
    const-string v1, "Property \"anchorViewResId\" has not been set"

    .line 251
    .line 252
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 253
    .line 254
    .line 255
    throw v0

    .line 256
    :cond_7
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 257
    .line 258
    const-string v1, "Type ONBOARDING_TOOLTIP: there should not be either anchorView or anchorViewResId."

    .line 259
    .line 260
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 261
    .line 262
    .line 263
    throw v0

    .line 264
    :cond_8
    iget v1, v0, Loyq;->J:I

    .line 265
    .line 266
    const v2, 0x1ffff

    .line 267
    .line 268
    .line 269
    if-ne v1, v2, :cond_9

    .line 270
    .line 271
    iget-object v1, v0, Loyq;->n:Ljava/lang/String;

    .line 272
    .line 273
    if-eqz v1, :cond_9

    .line 274
    .line 275
    iget-object v1, v0, Loyq;->a:Loyw;

    .line 276
    .line 277
    if-eqz v1, :cond_9

    .line 278
    .line 279
    iget-object v1, v0, Loyq;->u:Lj$/time/Duration;

    .line 280
    .line 281
    if-eqz v1, :cond_9

    .line 282
    .line 283
    iget-object v1, v0, Loyq;->h:Loyx;

    .line 284
    .line 285
    if-eqz v1, :cond_9

    .line 286
    .line 287
    iget-object v1, v0, Loyq;->w:Lj$/time/Duration;

    .line 288
    .line 289
    if-eqz v1, :cond_9

    .line 290
    .line 291
    iget-object v1, v0, Loyq;->x:Ljava/lang/CharSequence;

    .line 292
    .line 293
    if-eqz v1, :cond_9

    .line 294
    .line 295
    iget-object v1, v0, Loyq;->C:Lj$/time/Duration;

    .line 296
    .line 297
    if-eqz v1, :cond_9

    .line 298
    .line 299
    new-instance v1, Loyz;

    .line 300
    .line 301
    move-object v2, v1

    .line 302
    iget-object v1, v0, Loyq;->n:Ljava/lang/String;

    .line 303
    .line 304
    move-object v3, v2

    .line 305
    iget-object v2, v0, Loyq;->a:Loyw;

    .line 306
    .line 307
    move-object v4, v3

    .line 308
    iget v3, v0, Loyq;->o:I

    .line 309
    .line 310
    move-object v5, v4

    .line 311
    iget-boolean v4, v0, Loyq;->p:Z

    .line 312
    .line 313
    move-object v6, v5

    .line 314
    iget-object v5, v0, Loyq;->b:Loyy;

    .line 315
    .line 316
    move-object v7, v6

    .line 317
    iget-object v6, v0, Loyq;->c:Loyy;

    .line 318
    .line 319
    move-object v8, v7

    .line 320
    iget-object v7, v0, Loyq;->d:Landroid/view/View;

    .line 321
    .line 322
    move-object v9, v8

    .line 323
    iget v8, v0, Loyq;->q:I

    .line 324
    .line 325
    move-object v10, v9

    .line 326
    iget-object v9, v0, Loyq;->e:Loyv;

    .line 327
    .line 328
    move-object v11, v10

    .line 329
    iget-boolean v10, v0, Loyq;->r:Z

    .line 330
    .line 331
    move-object v12, v11

    .line 332
    iget v11, v0, Loyq;->s:I

    .line 333
    .line 334
    move-object v13, v12

    .line 335
    iget-object v12, v0, Loyq;->f:Loys;

    .line 336
    .line 337
    move-object v14, v13

    .line 338
    iget v13, v0, Loyq;->t:I

    .line 339
    .line 340
    move-object v15, v14

    .line 341
    iget-object v14, v0, Loyq;->g:Loys;

    .line 342
    .line 343
    move-object/from16 v16, v15

    .line 344
    .line 345
    iget-object v15, v0, Loyq;->u:Lj$/time/Duration;

    .line 346
    .line 347
    move-object/from16 v17, v1

    .line 348
    .line 349
    iget-boolean v1, v0, Loyq;->v:Z

    .line 350
    .line 351
    move/from16 v18, v1

    .line 352
    .line 353
    iget-object v1, v0, Loyq;->h:Loyx;

    .line 354
    .line 355
    move-object/from16 v19, v1

    .line 356
    .line 357
    iget-object v1, v0, Loyq;->w:Lj$/time/Duration;

    .line 358
    .line 359
    move-object/from16 v20, v1

    .line 360
    .line 361
    iget-object v1, v0, Loyq;->x:Ljava/lang/CharSequence;

    .line 362
    .line 363
    move-object/from16 v21, v1

    .line 364
    .line 365
    iget v1, v0, Loyq;->y:I

    .line 366
    .line 367
    move/from16 v22, v1

    .line 368
    .line 369
    iget v1, v0, Loyq;->z:I

    .line 370
    .line 371
    move/from16 v23, v1

    .line 372
    .line 373
    iget-object v1, v0, Loyq;->i:Ljava/lang/CharSequence;

    .line 374
    .line 375
    move-object/from16 v24, v1

    .line 376
    .line 377
    iget-boolean v1, v0, Loyq;->A:Z

    .line 378
    .line 379
    move/from16 v25, v1

    .line 380
    .line 381
    iget-boolean v1, v0, Loyq;->B:Z

    .line 382
    .line 383
    move/from16 v26, v1

    .line 384
    .line 385
    iget-object v1, v0, Loyq;->C:Lj$/time/Duration;

    .line 386
    .line 387
    move-object/from16 v27, v1

    .line 388
    .line 389
    iget-boolean v1, v0, Loyq;->D:Z

    .line 390
    .line 391
    move/from16 v28, v1

    .line 392
    .line 393
    iget-boolean v1, v0, Loyq;->E:Z

    .line 394
    .line 395
    move/from16 v29, v1

    .line 396
    .line 397
    iget-boolean v1, v0, Loyq;->F:Z

    .line 398
    .line 399
    move/from16 v30, v1

    .line 400
    .line 401
    iget-boolean v1, v0, Loyq;->G:Z

    .line 402
    .line 403
    move/from16 v31, v1

    .line 404
    .line 405
    iget-object v1, v0, Loyq;->j:Ljava/util/function/Consumer;

    .line 406
    .line 407
    move-object/from16 v32, v1

    .line 408
    .line 409
    iget-object v1, v0, Loyq;->k:Ljava/lang/Runnable;

    .line 410
    .line 411
    move-object/from16 v33, v1

    .line 412
    .line 413
    iget-object v1, v0, Loyq;->l:Ljava/util/function/Consumer;

    .line 414
    .line 415
    move-object/from16 v34, v1

    .line 416
    .line 417
    iget-object v1, v0, Loyq;->m:Loyt;

    .line 418
    .line 419
    move-object/from16 v35, v1

    .line 420
    .line 421
    iget-boolean v1, v0, Loyq;->H:Z

    .line 422
    .line 423
    iget-boolean v0, v0, Loyq;->I:Z

    .line 424
    .line 425
    move-object/from16 v36, v35

    .line 426
    .line 427
    move/from16 v35, v0

    .line 428
    .line 429
    move-object/from16 v0, v16

    .line 430
    .line 431
    move/from16 v16, v18

    .line 432
    .line 433
    move-object/from16 v18, v20

    .line 434
    .line 435
    move/from16 v20, v22

    .line 436
    .line 437
    move-object/from16 v22, v24

    .line 438
    .line 439
    move/from16 v24, v26

    .line 440
    .line 441
    move/from16 v26, v28

    .line 442
    .line 443
    move/from16 v28, v30

    .line 444
    .line 445
    move-object/from16 v30, v32

    .line 446
    .line 447
    move-object/from16 v32, v34

    .line 448
    .line 449
    move/from16 v34, v1

    .line 450
    .line 451
    move-object/from16 v1, v17

    .line 452
    .line 453
    move-object/from16 v17, v19

    .line 454
    .line 455
    move-object/from16 v19, v21

    .line 456
    .line 457
    move/from16 v21, v23

    .line 458
    .line 459
    move/from16 v23, v25

    .line 460
    .line 461
    move-object/from16 v25, v27

    .line 462
    .line 463
    move/from16 v27, v29

    .line 464
    .line 465
    move/from16 v29, v31

    .line 466
    .line 467
    move-object/from16 v31, v33

    .line 468
    .line 469
    move-object/from16 v33, v36

    .line 470
    .line 471
    invoke-direct/range {v0 .. v35}, Loyz;-><init>(Ljava/lang/String;Loyw;IZLoyy;Loyy;Landroid/view/View;ILoyv;ZILoys;ILoys;Lj$/time/Duration;ZLoyx;Lj$/time/Duration;Ljava/lang/CharSequence;IILjava/lang/CharSequence;ZZLj$/time/Duration;ZZZZLjava/util/function/Consumer;Ljava/lang/Runnable;Ljava/util/function/Consumer;Loyt;ZZ)V

    .line 472
    .line 473
    .line 474
    return-object v0

    .line 475
    :cond_9
    new-instance v1, Ljava/lang/StringBuilder;

    .line 476
    .line 477
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 478
    .line 479
    .line 480
    iget-object v2, v0, Loyq;->n:Ljava/lang/String;

    .line 481
    .line 482
    if-nez v2, :cond_a

    .line 483
    .line 484
    const-string v2, " id"

    .line 485
    .line 486
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 487
    .line 488
    .line 489
    :cond_a
    iget-object v2, v0, Loyq;->a:Loyw;

    .line 490
    .line 491
    if-nez v2, :cond_b

    .line 492
    .line 493
    const-string v2, " tooltipType"

    .line 494
    .line 495
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 496
    .line 497
    .line 498
    :cond_b
    iget v2, v0, Loyq;->J:I

    .line 499
    .line 500
    and-int/lit8 v2, v2, 0x1

    .line 501
    .line 502
    if-nez v2, :cond_c

    .line 503
    .line 504
    const-string v2, " tooltipViewResId"

    .line 505
    .line 506
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 507
    .line 508
    .line 509
    :cond_c
    iget v2, v0, Loyq;->J:I

    .line 510
    .line 511
    and-int/lit8 v2, v2, 0x2

    .line 512
    .line 513
    if-nez v2, :cond_d

    .line 514
    .line 515
    const-string v2, " enableDynamicColor"

    .line 516
    .line 517
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 518
    .line 519
    .line 520
    :cond_d
    iget v2, v0, Loyq;->J:I

    .line 521
    .line 522
    and-int/lit8 v2, v2, 0x4

    .line 523
    .line 524
    if-nez v2, :cond_e

    .line 525
    .line 526
    const-string v2, " anchorViewResId"

    .line 527
    .line 528
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 529
    .line 530
    .line 531
    :cond_e
    iget v2, v0, Loyq;->J:I

    .line 532
    .line 533
    and-int/lit8 v2, v2, 0x8

    .line 534
    .line 535
    if-nez v2, :cond_f

    .line 536
    .line 537
    const-string v2, " adjustPositionOnLayoutChange"

    .line 538
    .line 539
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 540
    .line 541
    .line 542
    :cond_f
    iget v2, v0, Loyq;->J:I

    .line 543
    .line 544
    and-int/lit8 v2, v2, 0x10

    .line 545
    .line 546
    if-nez v2, :cond_10

    .line 547
    .line 548
    const-string v2, " displayAnimatorResId"

    .line 549
    .line 550
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 551
    .line 552
    .line 553
    :cond_10
    iget v2, v0, Loyq;->J:I

    .line 554
    .line 555
    and-int/lit8 v2, v2, 0x20

    .line 556
    .line 557
    if-nez v2, :cond_11

    .line 558
    .line 559
    const-string v2, " dismissAnimatorResId"

    .line 560
    .line 561
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 562
    .line 563
    .line 564
    :cond_11
    iget-object v2, v0, Loyq;->u:Lj$/time/Duration;

    .line 565
    .line 566
    if-nez v2, :cond_12

    .line 567
    .line 568
    const-string v2, " displayDuration"

    .line 569
    .line 570
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 571
    .line 572
    .line 573
    :cond_12
    iget v2, v0, Loyq;->J:I

    .line 574
    .line 575
    and-int/lit8 v2, v2, 0x40

    .line 576
    .line 577
    if-nez v2, :cond_13

    .line 578
    .line 579
    const-string v2, " shouldHideKeyboardHeaderView"

    .line 580
    .line 581
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 582
    .line 583
    .line 584
    :cond_13
    iget-object v2, v0, Loyq;->h:Loyx;

    .line 585
    .line 586
    if-nez v2, :cond_14

    .line 587
    .line 588
    const-string v2, " touchToDismissMode"

    .line 589
    .line 590
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 591
    .line 592
    .line 593
    :cond_14
    iget-object v2, v0, Loyq;->w:Lj$/time/Duration;

    .line 594
    .line 595
    if-nez v2, :cond_15

    .line 596
    .line 597
    const-string v2, " minDisplayDuration"

    .line 598
    .line 599
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 600
    .line 601
    .line 602
    :cond_15
    iget-object v2, v0, Loyq;->x:Ljava/lang/CharSequence;

    .line 603
    .line 604
    if-nez v2, :cond_16

    .line 605
    .line 606
    const-string v2, " contentDescription"

    .line 607
    .line 608
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 609
    .line 610
    .line 611
    :cond_16
    iget v2, v0, Loyq;->J:I

    .line 612
    .line 613
    and-int/lit16 v2, v2, 0x80

    .line 614
    .line 615
    if-nez v2, :cond_17

    .line 616
    .line 617
    const-string v2, " contentDescriptionResId"

    .line 618
    .line 619
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 620
    .line 621
    .line 622
    :cond_17
    iget v2, v0, Loyq;->J:I

    .line 623
    .line 624
    and-int/lit16 v2, v2, 0x100

    .line 625
    .line 626
    if-nez v2, :cond_18

    .line 627
    .line 628
    const-string v2, " initiallyFocusedViewId"

    .line 629
    .line 630
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 631
    .line 632
    .line 633
    :cond_18
    iget v2, v0, Loyq;->J:I

    .line 634
    .line 635
    and-int/lit16 v2, v2, 0x200

    .line 636
    .line 637
    if-nez v2, :cond_19

    .line 638
    .line 639
    const-string v2, " displayExclusively"

    .line 640
    .line 641
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 642
    .line 643
    .line 644
    :cond_19
    iget v2, v0, Loyq;->J:I

    .line 645
    .line 646
    and-int/lit16 v2, v2, 0x400

    .line 647
    .line 648
    if-nez v2, :cond_1a

    .line 649
    .line 650
    const-string v2, " displayAggressively"

    .line 651
    .line 652
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 653
    .line 654
    .line 655
    :cond_1a
    iget-object v2, v0, Loyq;->C:Lj$/time/Duration;

    .line 656
    .line 657
    if-nez v2, :cond_1b

    .line 658
    .line 659
    const-string v2, " maxWaitTime"

    .line 660
    .line 661
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 662
    .line 663
    .line 664
    :cond_1b
    iget v2, v0, Loyq;->J:I

    .line 665
    .line 666
    and-int/lit16 v2, v2, 0x800

    .line 667
    .line 668
    if-nez v2, :cond_1c

    .line 669
    .line 670
    const-string v2, " dismissOnFinishInputView"

    .line 671
    .line 672
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 673
    .line 674
    .line 675
    :cond_1c
    iget v2, v0, Loyq;->J:I

    .line 676
    .line 677
    and-int/lit16 v2, v2, 0x1000

    .line 678
    .line 679
    if-nez v2, :cond_1d

    .line 680
    .line 681
    const-string v2, " dismissOnInputMethodEntryChanged"

    .line 682
    .line 683
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 684
    .line 685
    .line 686
    :cond_1d
    iget v2, v0, Loyq;->J:I

    .line 687
    .line 688
    and-int/lit16 v2, v2, 0x2000

    .line 689
    .line 690
    if-nez v2, :cond_1e

    .line 691
    .line 692
    const-string v2, " supportBannerInLandscapeMode"

    .line 693
    .line 694
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 695
    .line 696
    .line 697
    :cond_1e
    iget v2, v0, Loyq;->J:I

    .line 698
    .line 699
    and-int/lit16 v2, v2, 0x4000

    .line 700
    .line 701
    if-nez v2, :cond_1f

    .line 702
    .line 703
    const-string v2, " supportTooltipInLandscapeModeOnPhone"

    .line 704
    .line 705
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 706
    .line 707
    .line 708
    :cond_1f
    iget v2, v0, Loyq;->J:I

    .line 709
    .line 710
    const v3, 0x8000

    .line 711
    .line 712
    .line 713
    and-int/2addr v2, v3

    .line 714
    if-nez v2, :cond_20

    .line 715
    .line 716
    const-string v2, " dimBackground"

    .line 717
    .line 718
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 719
    .line 720
    .line 721
    :cond_20
    iget v0, v0, Loyq;->J:I

    .line 722
    .line 723
    const/high16 v2, 0x10000

    .line 724
    .line 725
    and-int/2addr v0, v2

    .line 726
    if-nez v0, :cond_21

    .line 727
    .line 728
    const-string v0, " needToShowBeforeInputViewStarted"

    .line 729
    .line 730
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 731
    .line 732
    .line 733
    :cond_21
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 734
    .line 735
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 736
    .line 737
    .line 738
    move-result-object v1

    .line 739
    const-string v2, "Missing required properties:"

    .line 740
    .line 741
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 742
    .line 743
    .line 744
    move-result-object v1

    .line 745
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 746
    .line 747
    .line 748
    throw v0

    .line 749
    :cond_22
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 750
    .line 751
    const-string v1, "Property \"displayAggressively\" has not been set"

    .line 752
    .line 753
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 754
    .line 755
    .line 756
    throw v0

    .line 757
    :cond_23
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 758
    .line 759
    const-string v1, "Property \"touchToDismissMode\" has not been set"

    .line 760
    .line 761
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 762
    .line 763
    .line 764
    throw v0

    .line 765
    :cond_24
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 766
    .line 767
    const-string v1, "Property \"shouldHideKeyboardHeaderView\" has not been set"

    .line 768
    .line 769
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 770
    .line 771
    .line 772
    throw v0

    .line 773
    :cond_25
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 774
    .line 775
    const-string v1, "Tooltip tooltipViewResId should not be 0."

    .line 776
    .line 777
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 778
    .line 779
    .line 780
    throw v0

    .line 781
    :cond_26
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 782
    .line 783
    const-string v1, "Property \"tooltipViewResId\" has not been set"

    .line 784
    .line 785
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 786
    .line 787
    .line 788
    throw v0

    .line 789
    :cond_27
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 790
    .line 791
    const-string v1, "Tooltip maxWaitTime must be zero or positive."

    .line 792
    .line 793
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 794
    .line 795
    .line 796
    throw v0

    .line 797
    :cond_28
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 798
    .line 799
    const-string v1, "Property \"maxWaitTime\" has not been set"

    .line 800
    .line 801
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 802
    .line 803
    .line 804
    throw v0

    .line 805
    :cond_29
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 806
    .line 807
    const-string v1, "Tooltip minDisplayDuration must be zero or positive."

    .line 808
    .line 809
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 810
    .line 811
    .line 812
    throw v0

    .line 813
    :cond_2a
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 814
    .line 815
    const-string v1, "Tooltip displayDuration must be zero or positive."

    .line 816
    .line 817
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 818
    .line 819
    .line 820
    throw v0
.end method

.method public final b()Loyw;
    .locals 1

    .line 1
    iget-object p0, p0, Loyq;->a:Loyw;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    return-object p0

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 7
    .line 8
    const-string v0, "Property \"tooltipType\" has not been set"

    .line 9
    .line 10
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final c()Lj$/time/Duration;
    .locals 1

    .line 1
    iget-object p0, p0, Loyq;->u:Lj$/time/Duration;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    return-object p0

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 7
    .line 8
    const-string v0, "Property \"displayDuration\" has not been set"

    .line 9
    .line 10
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final d()Lj$/time/Duration;
    .locals 1

    .line 1
    iget-object p0, p0, Loyq;->w:Lj$/time/Duration;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    return-object p0

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 7
    .line 8
    const-string v0, "Property \"minDisplayDuration\" has not been set"

    .line 9
    .line 10
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final e()Z
    .locals 1

    .line 1
    iget v0, p0, Loyq;->J:I

    .line 2
    .line 3
    and-int/lit16 v0, v0, 0x200

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-boolean p0, p0, Loyq;->A:Z

    .line 8
    .line 9
    return p0

    .line 10
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 11
    .line 12
    const-string v0, "Property \"displayExclusively\" has not been set"

    .line 13
    .line 14
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    throw p0
.end method

.method public final f(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Loyq;->r:Z

    .line 2
    .line 3
    iget p1, p0, Loyq;->J:I

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x8

    .line 6
    .line 7
    iput p1, p0, Loyq;->J:I

    .line 8
    .line 9
    return-void
.end method

.method public final g(I)V
    .locals 0

    .line 1
    iput p1, p0, Loyq;->q:I

    .line 2
    .line 3
    iget p1, p0, Loyq;->J:I

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x4

    .line 6
    .line 7
    iput p1, p0, Loyq;->J:I

    .line 8
    .line 9
    return-void
.end method

.method public final h(Ljava/lang/CharSequence;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Loyq;->x:Ljava/lang/CharSequence;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null contentDescription"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final i(I)V
    .locals 0

    .line 1
    iput p1, p0, Loyq;->y:I

    .line 2
    .line 3
    iget p1, p0, Loyq;->J:I

    .line 4
    .line 5
    or-int/lit16 p1, p1, 0x80

    .line 6
    .line 7
    iput p1, p0, Loyq;->J:I

    .line 8
    .line 9
    return-void
.end method

.method public final j(Z)V
    .locals 1

    .line 1
    iput-boolean p1, p0, Loyq;->H:Z

    .line 2
    .line 3
    iget p1, p0, Loyq;->J:I

    .line 4
    .line 5
    const v0, 0x8000

    .line 6
    .line 7
    .line 8
    or-int/2addr p1, v0

    .line 9
    iput p1, p0, Loyq;->J:I

    .line 10
    .line 11
    return-void
.end method

.method public final k(I)V
    .locals 0

    .line 1
    iput p1, p0, Loyq;->t:I

    .line 2
    .line 3
    iget p1, p0, Loyq;->J:I

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x20

    .line 6
    .line 7
    iput p1, p0, Loyq;->J:I

    .line 8
    .line 9
    return-void
.end method

.method public final l(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Loyq;->D:Z

    .line 2
    .line 3
    iget p1, p0, Loyq;->J:I

    .line 4
    .line 5
    or-int/lit16 p1, p1, 0x800

    .line 6
    .line 7
    iput p1, p0, Loyq;->J:I

    .line 8
    .line 9
    return-void
.end method

.method public final m(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Loyq;->E:Z

    .line 2
    .line 3
    iget p1, p0, Loyq;->J:I

    .line 4
    .line 5
    or-int/lit16 p1, p1, 0x1000

    .line 6
    .line 7
    iput p1, p0, Loyq;->J:I

    .line 8
    .line 9
    return-void
.end method

.method public final n(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Loyq;->B:Z

    .line 2
    .line 3
    iget p1, p0, Loyq;->J:I

    .line 4
    .line 5
    or-int/lit16 p1, p1, 0x400

    .line 6
    .line 7
    iput p1, p0, Loyq;->J:I

    .line 8
    .line 9
    return-void
.end method

.method public final o(I)V
    .locals 0

    .line 1
    iput p1, p0, Loyq;->s:I

    .line 2
    .line 3
    iget p1, p0, Loyq;->J:I

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x10

    .line 6
    .line 7
    iput p1, p0, Loyq;->J:I

    .line 8
    .line 9
    return-void
.end method

.method public final p(Lj$/time/Duration;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Loyq;->u:Lj$/time/Duration;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null displayDuration"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final q(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Loyq;->A:Z

    .line 2
    .line 3
    iget p1, p0, Loyq;->J:I

    .line 4
    .line 5
    or-int/lit16 p1, p1, 0x200

    .line 6
    .line 7
    iput p1, p0, Loyq;->J:I

    .line 8
    .line 9
    return-void
.end method

.method public final r(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Loyq;->p:Z

    .line 2
    .line 3
    iget p1, p0, Loyq;->J:I

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x2

    .line 6
    .line 7
    iput p1, p0, Loyq;->J:I

    .line 8
    .line 9
    return-void
.end method

.method public final s(Ljava/lang/String;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Loyq;->n:Ljava/lang/String;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null id"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final t(I)V
    .locals 0

    .line 1
    iput p1, p0, Loyq;->z:I

    .line 2
    .line 3
    iget p1, p0, Loyq;->J:I

    .line 4
    .line 5
    or-int/lit16 p1, p1, 0x100

    .line 6
    .line 7
    iput p1, p0, Loyq;->J:I

    .line 8
    .line 9
    return-void
.end method

.method public final u(Lj$/time/Duration;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Loyq;->C:Lj$/time/Duration;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null maxWaitTime"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final v(Lj$/time/Duration;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Loyq;->w:Lj$/time/Duration;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null minDisplayDuration"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final w(Z)V
    .locals 1

    .line 1
    iput-boolean p1, p0, Loyq;->I:Z

    .line 2
    .line 3
    iget p1, p0, Loyq;->J:I

    .line 4
    .line 5
    const/high16 v0, 0x10000

    .line 6
    .line 7
    or-int/2addr p1, v0

    .line 8
    iput p1, p0, Loyq;->J:I

    .line 9
    .line 10
    return-void
.end method

.method public final x(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Loyq;->v:Z

    .line 2
    .line 3
    iget p1, p0, Loyq;->J:I

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x40

    .line 6
    .line 7
    iput p1, p0, Loyq;->J:I

    .line 8
    .line 9
    return-void
.end method

.method public final y(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Loyq;->F:Z

    .line 2
    .line 3
    iget p1, p0, Loyq;->J:I

    .line 4
    .line 5
    or-int/lit16 p1, p1, 0x2000

    .line 6
    .line 7
    iput p1, p0, Loyq;->J:I

    .line 8
    .line 9
    return-void
.end method

.method public final z(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Loyq;->G:Z

    .line 2
    .line 3
    iget p1, p0, Loyq;->J:I

    .line 4
    .line 5
    or-int/lit16 p1, p1, 0x4000

    .line 6
    .line 7
    iput p1, p0, Loyq;->J:I

    .line 8
    .line 9
    return-void
.end method
