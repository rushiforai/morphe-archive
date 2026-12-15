.class public final Loqx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loqy;


# instance fields
.field final synthetic a:Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;)V
    .locals 0

    .line 1
    iput-object p1, p0, Loqx;->a:Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/MotionEvent;)Loqy;
    .locals 22

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    const-string v1, "event"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    if-nez v1, :cond_11

    .line 13
    .line 14
    invoke-virtual {v0}, Landroid/view/MotionEvent;->getEventTime()J

    .line 15
    .line 16
    .line 17
    move-result-wide v1

    .line 18
    invoke-static {v1, v2}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    move-object/from16 v2, p0

    .line 23
    .line 24
    iget-object v3, v2, Loqx;->a:Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;

    .line 25
    .line 26
    iget-object v4, v3, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->e:Lj$/time/Duration;

    .line 27
    .line 28
    invoke-virtual {v1, v4}, Lj$/time/Duration;->minus(Lj$/time/Duration;)Lj$/time/Duration;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    sget-object v4, Loou;->d:Lomh;

    .line 33
    .line 34
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v4

    .line 38
    const-string v5, "getValue(...)"

    .line 39
    .line 40
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    check-cast v4, Ljava/lang/Number;

    .line 44
    .line 45
    invoke-virtual {v4}, Ljava/lang/Number;->longValue()J

    .line 46
    .line 47
    .line 48
    move-result-wide v6

    .line 49
    invoke-static {v6, v7}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 50
    .line 51
    .line 52
    move-result-object v4

    .line 53
    invoke-virtual {v1, v4}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    if-lez v1, :cond_0

    .line 58
    .line 59
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->b()V

    .line 60
    .line 61
    .line 62
    :cond_0
    iget-object v1, v3, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 63
    .line 64
    if-eqz v1, :cond_12

    .line 65
    .line 66
    invoke-virtual {v0}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 67
    .line 68
    .line 69
    move-result v4

    .line 70
    invoke-virtual {v1, v0, v4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->A(Landroid/view/MotionEvent;I)Landroid/view/View;

    .line 71
    .line 72
    .line 73
    move-result-object v1

    .line 74
    if-eqz v1, :cond_12

    .line 75
    .line 76
    instance-of v4, v1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 77
    .line 78
    const/4 v6, 0x0

    .line 79
    if-eqz v4, :cond_1

    .line 80
    .line 81
    move-object v7, v1

    .line 82
    check-cast v7, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 83
    .line 84
    goto :goto_0

    .line 85
    :cond_1
    move-object v7, v6

    .line 86
    :goto_0
    const/4 v8, 0x0

    .line 87
    if-eqz v7, :cond_2

    .line 88
    .line 89
    sget-object v9, Lqdz;->a:Lqdz;

    .line 90
    .line 91
    invoke-virtual {v7, v9}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->f(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 92
    .line 93
    .line 94
    move-result-object v7

    .line 95
    if-eqz v7, :cond_2

    .line 96
    .line 97
    invoke-virtual {v7}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 98
    .line 99
    .line 100
    move-result-object v7

    .line 101
    if-eqz v7, :cond_2

    .line 102
    .line 103
    iget v7, v7, Lqey;->c:I

    .line 104
    .line 105
    goto :goto_1

    .line 106
    :cond_2
    move v7, v8

    .line 107
    :goto_1
    const/4 v9, 0x1

    .line 108
    if-eqz v4, :cond_3

    .line 109
    .line 110
    move-object v4, v1

    .line 111
    check-cast v4, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 112
    .line 113
    move v10, v9

    .line 114
    goto :goto_2

    .line 115
    :cond_3
    move-object v4, v6

    .line 116
    move v10, v8

    .line 117
    :goto_2
    if-eqz v4, :cond_12

    .line 118
    .line 119
    sget-object v11, Lqdz;->a:Lqdz;

    .line 120
    .line 121
    invoke-virtual {v4, v11}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->f(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 122
    .line 123
    .line 124
    move-result-object v4

    .line 125
    if-eqz v4, :cond_4

    .line 126
    .line 127
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 128
    .line 129
    .line 130
    move-result-object v4

    .line 131
    if-eqz v4, :cond_4

    .line 132
    .line 133
    iget v4, v4, Lqey;->c:I

    .line 134
    .line 135
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 136
    .line 137
    .line 138
    move-result-object v4

    .line 139
    goto :goto_3

    .line 140
    :cond_4
    move-object v4, v6

    .line 141
    :goto_3
    if-eqz v4, :cond_5

    .line 142
    .line 143
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 144
    .line 145
    .line 146
    move-result v11

    .line 147
    const/16 v12, 0x43

    .line 148
    .line 149
    if-ne v11, v12, :cond_5

    .line 150
    .line 151
    iget-object v4, v3, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->o:Landroid/content/Context;

    .line 152
    .line 153
    sget-object v11, Loou;->ap:Lomd;

    .line 154
    .line 155
    invoke-virtual {v11, v4}, Lomd;->d(Landroid/content/Context;)Lomh;

    .line 156
    .line 157
    .line 158
    move-result-object v4

    .line 159
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    move-result-object v4

    .line 163
    check-cast v4, Ljava/lang/Boolean;

    .line 164
    .line 165
    goto :goto_4

    .line 166
    :cond_5
    sget-object v11, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->a:Ljava/util/Set;

    .line 167
    .line 168
    invoke-static {v11, v4}, Lzws;->bl(Ljava/lang/Iterable;Ljava/lang/Object;)Z

    .line 169
    .line 170
    .line 171
    move-result v4

    .line 172
    if-eqz v4, :cond_6

    .line 173
    .line 174
    sget-object v4, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 175
    .line 176
    goto :goto_4

    .line 177
    :cond_6
    sget-object v4, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 178
    .line 179
    :goto_4
    sget-object v11, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 180
    .line 181
    invoke-static {v4, v11}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 182
    .line 183
    .line 184
    move-result v4

    .line 185
    if-eqz v4, :cond_12

    .line 186
    .line 187
    iget-object v4, v3, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->p:Lqml;

    .line 188
    .line 189
    invoke-interface {v4}, Lqml;->b()J

    .line 190
    .line 191
    .line 192
    move-result-wide v11

    .line 193
    invoke-static {v11, v12}, Lqev;->x(J)Z

    .line 194
    .line 195
    .line 196
    move-result v4

    .line 197
    if-nez v4, :cond_12

    .line 198
    .line 199
    sget-object v2, Lpdp;->a:Lqpc;

    .line 200
    .line 201
    invoke-static {v2}, Lqpg;->f(Lqpc;)Z

    .line 202
    .line 203
    .line 204
    move-result v2

    .line 205
    sget-object v4, Loqe;->a:Lxhg;

    .line 206
    .line 207
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 208
    .line 209
    .line 210
    move-result-object v4

    .line 211
    const/16 v11, 0xdb

    .line 212
    .line 213
    const-string v12, "TriggerFreeCursorMotionEventHandler.kt"

    .line 214
    .line 215
    const-string v13, "com/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler$NoPointers"

    .line 216
    .line 217
    const-string v14, "getAllowedDirections"

    .line 218
    .line 219
    invoke-interface {v4, v13, v14, v11, v12}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 220
    .line 221
    .line 222
    move-result-object v4

    .line 223
    check-cast v4, Lxhd;

    .line 224
    .line 225
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 226
    .line 227
    .line 228
    move-result-object v11

    .line 229
    const-string v12, "getAllowedDirections: SMART_COMPOSE_SHOWN ready=%b"

    .line 230
    .line 231
    invoke-interface {v4, v12, v11}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 232
    .line 233
    .line 234
    if-nez v2, :cond_7

    .line 235
    .line 236
    sget-object v2, Loqw;->e:Lacwt;

    .line 237
    .line 238
    goto :goto_5

    .line 239
    :cond_7
    invoke-static {}, Lphf;->d()Lskw;

    .line 240
    .line 241
    .line 242
    move-result-object v2

    .line 243
    const/4 v4, 0x2

    .line 244
    const/4 v11, 0x3

    .line 245
    if-eqz v2, :cond_8

    .line 246
    .line 247
    invoke-virtual {v2}, Lskw;->G()Z

    .line 248
    .line 249
    .line 250
    move-result v2

    .line 251
    if-ne v2, v9, :cond_8

    .line 252
    .line 253
    new-array v2, v11, [Loqw;

    .line 254
    .line 255
    sget-object v11, Loqw;->c:Loqw;

    .line 256
    .line 257
    aput-object v11, v2, v8

    .line 258
    .line 259
    sget-object v8, Loqw;->d:Loqw;

    .line 260
    .line 261
    aput-object v8, v2, v9

    .line 262
    .line 263
    sget-object v8, Loqw;->b:Loqw;

    .line 264
    .line 265
    aput-object v8, v2, v4

    .line 266
    .line 267
    invoke-static {v2}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 268
    .line 269
    .line 270
    move-result-object v2

    .line 271
    goto :goto_5

    .line 272
    :cond_8
    new-array v2, v11, [Loqw;

    .line 273
    .line 274
    sget-object v11, Loqw;->c:Loqw;

    .line 275
    .line 276
    aput-object v11, v2, v8

    .line 277
    .line 278
    sget-object v8, Loqw;->d:Loqw;

    .line 279
    .line 280
    aput-object v8, v2, v9

    .line 281
    .line 282
    sget-object v8, Loqw;->a:Loqw;

    .line 283
    .line 284
    aput-object v8, v2, v4

    .line 285
    .line 286
    invoke-static {v2}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 287
    .line 288
    .line 289
    move-result-object v2

    .line 290
    :goto_5
    if-eqz v10, :cond_9

    .line 291
    .line 292
    move-object v6, v1

    .line 293
    check-cast v6, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 294
    .line 295
    :cond_9
    if-eqz v6, :cond_c

    .line 296
    .line 297
    new-instance v1, Ljava/util/ArrayList;

    .line 298
    .line 299
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 300
    .line 301
    .line 302
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 303
    .line 304
    .line 305
    move-result-object v2

    .line 306
    :goto_6
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 307
    .line 308
    .line 309
    move-result v4

    .line 310
    if-eqz v4, :cond_b

    .line 311
    .line 312
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 313
    .line 314
    .line 315
    move-result-object v4

    .line 316
    move-object v8, v4

    .line 317
    check-cast v8, Loqw;

    .line 318
    .line 319
    iget-object v8, v8, Loqw;->f:Lqdz;

    .line 320
    .line 321
    invoke-virtual {v6, v8}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->f(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 322
    .line 323
    .line 324
    move-result-object v8

    .line 325
    if-nez v8, :cond_a

    .line 326
    .line 327
    invoke-interface {v1, v4}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 328
    .line 329
    .line 330
    :cond_a
    goto :goto_6

    .line 331
    :cond_b
    move-object v2, v1

    .line 332
    :cond_c
    invoke-virtual {v0}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 333
    .line 334
    .line 335
    move-result v1

    .line 336
    iget-object v4, v3, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->c:Landroid/view/VelocityTracker;

    .line 337
    .line 338
    if-eqz v4, :cond_d

    .line 339
    .line 340
    invoke-virtual {v4, v0}, Landroid/view/VelocityTracker;->addMovement(Landroid/view/MotionEvent;)V

    .line 341
    .line 342
    .line 343
    :cond_d
    move v6, v7

    .line 344
    move-object v7, v2

    .line 345
    new-instance v2, Loqv;

    .line 346
    .line 347
    invoke-virtual {v0, v1}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 348
    .line 349
    .line 350
    move-result v4

    .line 351
    new-instance v8, Landroid/graphics/PointF;

    .line 352
    .line 353
    invoke-virtual {v0, v1}, Landroid/view/MotionEvent;->getX(I)F

    .line 354
    .line 355
    .line 356
    move-result v9

    .line 357
    invoke-virtual {v0, v1}, Landroid/view/MotionEvent;->getY(I)F

    .line 358
    .line 359
    .line 360
    move-result v1

    .line 361
    invoke-direct {v8, v9, v1}, Landroid/graphics/PointF;-><init>(FF)V

    .line 362
    .line 363
    .line 364
    move-object v1, v8

    .line 365
    invoke-virtual {v0}, Landroid/view/MotionEvent;->getEventTime()J

    .line 366
    .line 367
    .line 368
    move-result-wide v8

    .line 369
    iget v10, v3, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->d:I

    .line 370
    .line 371
    invoke-virtual {v0}, Landroid/view/MotionEvent;->getEventTime()J

    .line 372
    .line 373
    .line 374
    move-result-wide v11

    .line 375
    sget-object v0, Loou;->aa:Lomh;

    .line 376
    .line 377
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 378
    .line 379
    .line 380
    move-result-object v0

    .line 381
    invoke-static {v0, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 382
    .line 383
    .line 384
    check-cast v0, Ljava/lang/Number;

    .line 385
    .line 386
    invoke-virtual {v0}, Ljava/lang/Number;->longValue()J

    .line 387
    .line 388
    .line 389
    move-result-wide v13

    .line 390
    sget-object v0, Loou;->b:Lomh;

    .line 391
    .line 392
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 393
    .line 394
    .line 395
    move-result-object v0

    .line 396
    check-cast v0, Ljava/lang/Boolean;

    .line 397
    .line 398
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 399
    .line 400
    .line 401
    move-result v0

    .line 402
    const-string v15, "ofMillis(...)"

    .line 403
    .line 404
    if-nez v0, :cond_e

    .line 405
    .line 406
    invoke-static {v13, v14}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 407
    .line 408
    .line 409
    move-result-object v0

    .line 410
    invoke-static {v0, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 411
    .line 412
    .line 413
    goto :goto_7

    .line 414
    :cond_e
    iget-object v0, v3, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->e:Lj$/time/Duration;

    .line 415
    .line 416
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 417
    .line 418
    .line 419
    move-result-wide v16

    .line 420
    sub-long v11, v11, v16

    .line 421
    .line 422
    const-wide/16 v16, 0x0

    .line 423
    .line 424
    cmp-long v0, v11, v16

    .line 425
    .line 426
    if-gez v0, :cond_f

    .line 427
    .line 428
    invoke-static {v13, v14}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 429
    .line 430
    .line 431
    move-result-object v0

    .line 432
    invoke-static {v0, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 433
    .line 434
    .line 435
    :goto_7
    move-object v11, v0

    .line 436
    move-object v5, v1

    .line 437
    goto :goto_9

    .line 438
    :cond_f
    sget-object v0, Loou;->ab:Lomh;

    .line 439
    .line 440
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 441
    .line 442
    .line 443
    move-result-object v0

    .line 444
    invoke-static {v0, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 445
    .line 446
    .line 447
    check-cast v0, Ljava/lang/Number;

    .line 448
    .line 449
    invoke-virtual {v0}, Ljava/lang/Number;->longValue()J

    .line 450
    .line 451
    .line 452
    move-result-wide v18

    .line 453
    sget-object v0, Loou;->ac:Lomh;

    .line 454
    .line 455
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 456
    .line 457
    .line 458
    move-result-object v0

    .line 459
    invoke-static {v0, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 460
    .line 461
    .line 462
    check-cast v0, Ljava/lang/Number;

    .line 463
    .line 464
    move-object/from16 p0, v1

    .line 465
    .line 466
    invoke-virtual {v0}, Ljava/lang/Number;->longValue()J

    .line 467
    .line 468
    .line 469
    move-result-wide v0

    .line 470
    sget-object v20, Loou;->c:Lomh;

    .line 471
    .line 472
    move-object/from16 v21, v2

    .line 473
    .line 474
    invoke-interface/range {v20 .. v20}, Lomh;->g()Ljava/lang/Object;

    .line 475
    .line 476
    .line 477
    move-result-object v2

    .line 478
    invoke-static {v2, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 479
    .line 480
    .line 481
    check-cast v2, Ljava/lang/Number;

    .line 482
    .line 483
    move-object v5, v3

    .line 484
    invoke-virtual {v2}, Ljava/lang/Number;->longValue()J

    .line 485
    .line 486
    .line 487
    move-result-wide v2

    .line 488
    move/from16 v20, v4

    .line 489
    .line 490
    move-object/from16 p1, v5

    .line 491
    .line 492
    int-to-long v4, v10

    .line 493
    mul-long v4, v4, v18

    .line 494
    .line 495
    invoke-static {v4, v5, v0, v1}, Lacyo;->w(JJ)J

    .line 496
    .line 497
    .line 498
    move-result-wide v0

    .line 499
    cmp-long v4, v0, v16

    .line 500
    .line 501
    if-gtz v4, :cond_10

    .line 502
    .line 503
    invoke-static {v13, v14}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 504
    .line 505
    .line 506
    move-result-object v0

    .line 507
    invoke-static {v0, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 508
    .line 509
    .line 510
    goto :goto_8

    .line 511
    :cond_10
    long-to-double v4, v11

    .line 512
    long-to-double v2, v2

    .line 513
    long-to-double v0, v0

    .line 514
    const-wide/high16 v11, 0x3ff0000000000000L    # 1.0

    .line 515
    .line 516
    div-double/2addr v4, v2

    .line 517
    sub-double/2addr v11, v4

    .line 518
    invoke-static {v11, v12}, Lacyo;->B(D)D

    .line 519
    .line 520
    .line 521
    move-result-wide v2

    .line 522
    mul-double/2addr v0, v2

    .line 523
    double-to-long v0, v0

    .line 524
    add-long/2addr v13, v0

    .line 525
    invoke-static {v13, v14}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 526
    .line 527
    .line 528
    move-result-object v0

    .line 529
    invoke-static {v0, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 530
    .line 531
    .line 532
    :goto_8
    move-object/from16 v5, p0

    .line 533
    .line 534
    move-object/from16 v3, p1

    .line 535
    .line 536
    move-object v11, v0

    .line 537
    move/from16 v4, v20

    .line 538
    .line 539
    move-object/from16 v2, v21

    .line 540
    .line 541
    :goto_9
    invoke-direct/range {v2 .. v11}, Loqv;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;ILandroid/graphics/PointF;ILjava/util/Collection;JILj$/time/Duration;)V

    .line 542
    .line 543
    .line 544
    goto :goto_a

    .line 545
    :cond_11
    move-object/from16 v2, p0

    .line 546
    .line 547
    :cond_12
    :goto_a
    return-object v2
.end method
