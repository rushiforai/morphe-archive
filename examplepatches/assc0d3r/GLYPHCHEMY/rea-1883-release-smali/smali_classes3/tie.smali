.class public final synthetic Ltie;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field public final synthetic a:Ltil;

.field public final synthetic b:Ljava/lang/String;

.field public final synthetic c:Lkyd;

.field public final synthetic d:Ltli;

.field public final synthetic e:Ltic;

.field public final synthetic f:Lesx;

.field public final synthetic g:Lacjv;


# direct methods
.method public synthetic constructor <init>(Ltil;Ljava/lang/String;Lkyd;Ltli;Lacjv;Ltic;Lesx;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltie;->a:Ltil;

    .line 5
    .line 6
    iput-object p2, p0, Ltie;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Ltie;->c:Lkyd;

    .line 9
    .line 10
    iput-object p4, p0, Ltie;->d:Ltli;

    .line 11
    .line 12
    iput-object p5, p0, Ltie;->g:Lacjv;

    .line 13
    .line 14
    iput-object p6, p0, Ltie;->e:Ltic;

    .line 15
    .line 16
    iput-object p7, p0, Ltie;->f:Lesx;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 34

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    sget-object v1, Ltil;->a:Lxhg;

    .line 4
    .line 5
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    check-cast v2, Lxhd;

    .line 10
    .line 11
    const/16 v3, 0x1c5

    .line 12
    .line 13
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 14
    .line 15
    const-string v5, "startAsrSession"

    .line 16
    .line 17
    const-string v11, "SbgAsrRunner.java"

    .line 18
    .line 19
    invoke-interface {v2, v4, v5, v3, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    check-cast v2, Lxhd;

    .line 24
    .line 25
    iget-object v3, v0, Ltie;->b:Ljava/lang/String;

    .line 26
    .line 27
    const-string v6, "Executing #startAsrSession(), id = %s  [SD]"

    .line 28
    .line 29
    invoke-interface {v2, v6, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    iget-object v2, v0, Ltie;->a:Ltil;

    .line 33
    .line 34
    iget-object v6, v2, Ltil;->B:Ljava/util/concurrent/atomic/AtomicReference;

    .line 35
    .line 36
    invoke-virtual {v6, v3}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    iget-object v6, v2, Ltil;->H:Ljava/util/concurrent/atomic/AtomicReference;

    .line 40
    .line 41
    iget-object v7, v0, Ltie;->c:Lkyd;

    .line 42
    .line 43
    invoke-virtual {v6, v7}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    iget-object v6, v2, Ltil;->G:Ljava/util/concurrent/atomic/AtomicReference;

    .line 47
    .line 48
    iget-object v7, v0, Ltie;->d:Ltli;

    .line 49
    .line 50
    invoke-virtual {v6, v7}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    iget-object v6, v2, Ltil;->N:Lvon;

    .line 54
    .line 55
    invoke-virtual {v6}, Lvon;->g()Z

    .line 56
    .line 57
    .line 58
    move-result v7

    .line 59
    if-eqz v7, :cond_0

    .line 60
    .line 61
    sget-object v7, Ltln;->c:Ltln;

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_0
    sget-object v7, Ltln;->a:Ltln;

    .line 65
    .line 66
    :goto_0
    iget-object v8, v0, Ltie;->e:Ltic;

    .line 67
    .line 68
    iget-object v9, v0, Ltie;->g:Lacjv;

    .line 69
    .line 70
    sget-object v10, Ltli;->a:Lxhg;

    .line 71
    .line 72
    invoke-static {v7}, Lswn;->h(Ltln;)V

    .line 73
    .line 74
    .line 75
    new-instance v7, Ltjz;

    .line 76
    .line 77
    sget-object v10, Ltil;->d:Lj$/time/Duration;

    .line 78
    .line 79
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    new-instance v12, Ltfh;

    .line 83
    .line 84
    const/4 v13, 0x7

    .line 85
    invoke-direct {v12, v9, v13}, Ltfh;-><init>(Ljava/lang/Object;I)V

    .line 86
    .line 87
    .line 88
    iget-object v13, v2, Ltil;->p:Lycf;

    .line 89
    .line 90
    invoke-direct {v7, v10, v12, v13}, Ltjz;-><init>(Lj$/time/Duration;Ljava/lang/Runnable;Lycf;)V

    .line 91
    .line 92
    .line 93
    invoke-virtual {v7}, Ltjz;->b()V

    .line 94
    .line 95
    .line 96
    iget-object v10, v2, Ltil;->A:Ljava/util/concurrent/atomic/AtomicReference;

    .line 97
    .line 98
    invoke-virtual {v10, v7}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 99
    .line 100
    .line 101
    iget-object v7, v2, Ltil;->F:Ljava/util/concurrent/atomic/AtomicReference;

    .line 102
    .line 103
    invoke-virtual {v7, v8}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 104
    .line 105
    .line 106
    iget-object v7, v2, Ltil;->t:Ljava/util/Map;

    .line 107
    .line 108
    invoke-interface {v7}, Ljava/util/Map;->clear()V

    .line 109
    .line 110
    .line 111
    iget-object v10, v2, Ltil;->v:Ljava/util/Queue;

    .line 112
    .line 113
    invoke-interface {v10}, Ljava/util/Queue;->clear()V

    .line 114
    .line 115
    .line 116
    iget-object v10, v2, Ltil;->w:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 117
    .line 118
    const/4 v12, 0x0

    .line 119
    invoke-virtual {v10, v12}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 120
    .line 121
    .line 122
    iget-object v10, v2, Ltil;->y:Ltii;

    .line 123
    .line 124
    invoke-static {v10}, Ltil;->e(Ltii;)V

    .line 125
    .line 126
    .line 127
    invoke-virtual {v2}, Ltil;->f()Z

    .line 128
    .line 129
    .line 130
    move-result v10

    .line 131
    if-eqz v10, :cond_1

    .line 132
    .line 133
    iget-object v10, v2, Ltil;->M:Lwcx;

    .line 134
    .line 135
    invoke-virtual {v10, v3, v9}, Lwcx;->j(Ljava/lang/String;Lacjv;)V

    .line 136
    .line 137
    .line 138
    :cond_1
    sget-object v3, Lvlc;->a:Lvlc;

    .line 139
    .line 140
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 141
    .line 142
    .line 143
    move-result-object v3

    .line 144
    sget-object v10, Lvkz;->a:Lvkz;

    .line 145
    .line 146
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    .line 147
    .line 148
    .line 149
    move-result-object v10

    .line 150
    invoke-virtual {v10}, Laawz;->O()V

    .line 151
    .line 152
    .line 153
    iget-object v13, v10, Laawz;->b:Laaxe;

    .line 154
    .line 155
    check-cast v13, Lvkz;

    .line 156
    .line 157
    const/4 v14, 0x2

    .line 158
    iput v14, v13, Lvkz;->d:I

    .line 159
    .line 160
    iget v15, v13, Lvkz;->b:I

    .line 161
    .line 162
    or-int/2addr v15, v14

    .line 163
    iput v15, v13, Lvkz;->b:I

    .line 164
    .line 165
    invoke-virtual {v10}, Laawz;->O()V

    .line 166
    .line 167
    .line 168
    iget-object v13, v10, Laawz;->b:Laaxe;

    .line 169
    .line 170
    check-cast v13, Lvkz;

    .line 171
    .line 172
    const/4 v15, 0x1

    .line 173
    iput v15, v13, Lvkz;->g:I

    .line 174
    .line 175
    move/from16 v16, v14

    .line 176
    .line 177
    iget v14, v13, Lvkz;->b:I

    .line 178
    .line 179
    const/16 v12, 0x8

    .line 180
    .line 181
    or-int/2addr v14, v12

    .line 182
    iput v14, v13, Lvkz;->b:I

    .line 183
    .line 184
    iget-object v13, v8, Ltic;->a:Ljava/util/Locale;

    .line 185
    .line 186
    invoke-virtual {v13}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 187
    .line 188
    .line 189
    move-result-object v14

    .line 190
    invoke-virtual {v10}, Laawz;->O()V

    .line 191
    .line 192
    .line 193
    move/from16 v18, v15

    .line 194
    .line 195
    iget-object v15, v10, Laawz;->b:Laaxe;

    .line 196
    .line 197
    check-cast v15, Lvkz;

    .line 198
    .line 199
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 200
    .line 201
    .line 202
    iget v12, v15, Lvkz;->b:I

    .line 203
    .line 204
    move-object/from16 v20, v1

    .line 205
    .line 206
    const/4 v1, 0x4

    .line 207
    or-int/2addr v12, v1

    .line 208
    iput v12, v15, Lvkz;->b:I

    .line 209
    .line 210
    iput-object v14, v15, Lvkz;->e:Ljava/lang/String;

    .line 211
    .line 212
    iget-object v12, v8, Ltic;->b:Ljava/util/List;

    .line 213
    .line 214
    invoke-static {v12}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 215
    .line 216
    .line 217
    move-result-object v14

    .line 218
    new-instance v15, Lref;

    .line 219
    .line 220
    move/from16 v21, v1

    .line 221
    .line 222
    const/16 v1, 0x13

    .line 223
    .line 224
    invoke-direct {v15, v8, v1}, Lref;-><init>(Ljava/lang/Object;I)V

    .line 225
    .line 226
    .line 227
    invoke-interface {v14, v15}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 228
    .line 229
    .line 230
    move-result-object v1

    .line 231
    new-instance v14, Ltcj;

    .line 232
    .line 233
    const/16 v15, 0x8

    .line 234
    .line 235
    invoke-direct {v14, v15}, Ltcj;-><init>(I)V

    .line 236
    .line 237
    .line 238
    invoke-interface {v1, v14}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 239
    .line 240
    .line 241
    move-result-object v1

    .line 242
    sget-object v14, Lwwd;->a:Lj$/util/stream/Collector;

    .line 243
    .line 244
    invoke-interface {v1, v14}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 245
    .line 246
    .line 247
    move-result-object v1

    .line 248
    check-cast v1, Ljava/lang/Iterable;

    .line 249
    .line 250
    invoke-virtual {v10, v1}, Laawz;->bj(Ljava/lang/Iterable;)V

    .line 251
    .line 252
    .line 253
    sget-object v1, Lvke;->a:Lvke;

    .line 254
    .line 255
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 256
    .line 257
    .line 258
    move-result-object v1

    .line 259
    check-cast v1, Laaxb;

    .line 260
    .line 261
    sget-object v15, Lvll;->a:Lvll;

    .line 262
    .line 263
    invoke-virtual {v15}, Laaxe;->n()Laawz;

    .line 264
    .line 265
    .line 266
    move-result-object v15

    .line 267
    invoke-virtual {v6}, Lvon;->f()Ltjh;

    .line 268
    .line 269
    .line 270
    move-result-object v6

    .line 271
    iget-object v6, v6, Ltjh;->b:Lvjw;

    .line 272
    .line 273
    invoke-virtual/range {v20 .. v20}, Lxgw;->b()Lxhu;

    .line 274
    .line 275
    .line 276
    move-result-object v22

    .line 277
    move-object/from16 v23, v9

    .line 278
    .line 279
    move-object/from16 v9, v22

    .line 280
    .line 281
    check-cast v9, Lxhd;

    .line 282
    .line 283
    move-object/from16 v22, v11

    .line 284
    .line 285
    const/16 v11, 0x2a4

    .line 286
    .line 287
    move-object/from16 v24, v12

    .line 288
    .line 289
    const-string v12, "getStartActionRequest"

    .line 290
    .line 291
    move-object/from16 v25, v13

    .line 292
    .line 293
    const-string v13, "SbgAsrRunner.java"

    .line 294
    .line 295
    invoke-interface {v9, v4, v12, v11, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 296
    .line 297
    .line 298
    move-result-object v9

    .line 299
    check-cast v9, Lxhd;

    .line 300
    .line 301
    const-string v11, "Setting asr enhancement policy: %s [SD]"

    .line 302
    .line 303
    move-object/from16 v26, v5

    .line 304
    .line 305
    invoke-virtual {v6}, Lvjw;->name()Ljava/lang/String;

    .line 306
    .line 307
    .line 308
    move-result-object v5

    .line 309
    invoke-interface {v9, v11, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 310
    .line 311
    .line 312
    sget-object v5, Lvjx;->a:Lvjx;

    .line 313
    .line 314
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 315
    .line 316
    .line 317
    move-result-object v5

    .line 318
    invoke-virtual {v5}, Laawz;->O()V

    .line 319
    .line 320
    .line 321
    iget-object v9, v5, Laawz;->b:Laaxe;

    .line 322
    .line 323
    check-cast v9, Lvjx;

    .line 324
    .line 325
    iget v11, v6, Lvjw;->e:I

    .line 326
    .line 327
    iput v11, v9, Lvjx;->c:I

    .line 328
    .line 329
    iget v11, v9, Lvjx;->b:I

    .line 330
    .line 331
    or-int/lit8 v11, v11, 0x1

    .line 332
    .line 333
    iput v11, v9, Lvjx;->b:I

    .line 334
    .line 335
    invoke-static {}, Lvon;->h()Z

    .line 336
    .line 337
    .line 338
    move-result v9

    .line 339
    invoke-virtual {v5}, Laawz;->O()V

    .line 340
    .line 341
    .line 342
    iget-object v11, v5, Laawz;->b:Laaxe;

    .line 343
    .line 344
    check-cast v11, Lvjx;

    .line 345
    .line 346
    move-object/from16 v27, v3

    .line 347
    .line 348
    iget v3, v11, Lvjx;->b:I

    .line 349
    .line 350
    or-int/lit8 v3, v3, 0x4

    .line 351
    .line 352
    iput v3, v11, Lvjx;->b:I

    .line 353
    .line 354
    iput-boolean v9, v11, Lvjx;->d:Z

    .line 355
    .line 356
    sget-object v3, Lsnk;->K:Lomh;

    .line 357
    .line 358
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 359
    .line 360
    .line 361
    move-result-object v3

    .line 362
    check-cast v3, Ljava/lang/Boolean;

    .line 363
    .line 364
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 365
    .line 366
    .line 367
    move-result v3

    .line 368
    if-eqz v3, :cond_2

    .line 369
    .line 370
    sget-object v3, Lsnk;->L:Lomh;

    .line 371
    .line 372
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 373
    .line 374
    .line 375
    move-result-object v3

    .line 376
    check-cast v3, Ljava/lang/Double;

    .line 377
    .line 378
    invoke-virtual {v3}, Ljava/lang/Double;->floatValue()F

    .line 379
    .line 380
    .line 381
    move-result v3

    .line 382
    invoke-virtual {v5}, Laawz;->O()V

    .line 383
    .line 384
    .line 385
    iget-object v9, v5, Laawz;->b:Laaxe;

    .line 386
    .line 387
    check-cast v9, Lvjx;

    .line 388
    .line 389
    iget v11, v9, Lvjx;->b:I

    .line 390
    .line 391
    const/16 v19, 0x8

    .line 392
    .line 393
    or-int/lit8 v11, v11, 0x8

    .line 394
    .line 395
    iput v11, v9, Lvjx;->b:I

    .line 396
    .line 397
    iput v3, v9, Lvjx;->e:F

    .line 398
    .line 399
    :cond_2
    invoke-virtual {v1}, Laawz;->O()V

    .line 400
    .line 401
    .line 402
    iget-object v3, v1, Laaxb;->b:Laaxe;

    .line 403
    .line 404
    check-cast v3, Lvke;

    .line 405
    .line 406
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 407
    .line 408
    .line 409
    move-result-object v5

    .line 410
    check-cast v5, Lvjx;

    .line 411
    .line 412
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 413
    .line 414
    .line 415
    iput-object v5, v3, Lvke;->j:Lvjx;

    .line 416
    .line 417
    iget v5, v3, Lvke;->b:I

    .line 418
    .line 419
    const/high16 v9, 0x10000

    .line 420
    .line 421
    or-int/2addr v5, v9

    .line 422
    iput v5, v3, Lvke;->b:I

    .line 423
    .line 424
    sget-object v3, Lvjw;->a:Lvjw;

    .line 425
    .line 426
    if-eq v6, v3, :cond_3

    .line 427
    .line 428
    invoke-virtual {v15}, Laawz;->O()V

    .line 429
    .line 430
    .line 431
    iget-object v3, v15, Laawz;->b:Laaxe;

    .line 432
    .line 433
    check-cast v3, Lvll;

    .line 434
    .line 435
    iget v5, v3, Lvll;->b:I

    .line 436
    .line 437
    or-int/lit8 v5, v5, 0x1

    .line 438
    .line 439
    iput v5, v3, Lvll;->b:I

    .line 440
    .line 441
    move/from16 v5, v18

    .line 442
    .line 443
    iput-boolean v5, v3, Lvll;->c:Z

    .line 444
    .line 445
    goto :goto_1

    .line 446
    :cond_3
    move/from16 v5, v18

    .line 447
    .line 448
    :goto_1
    invoke-virtual {v15}, Laawz;->O()V

    .line 449
    .line 450
    .line 451
    iget-object v3, v15, Laawz;->b:Laaxe;

    .line 452
    .line 453
    check-cast v3, Lvll;

    .line 454
    .line 455
    iget v6, v3, Lvll;->b:I

    .line 456
    .line 457
    or-int/lit8 v6, v6, 0x2

    .line 458
    .line 459
    iput v6, v3, Lvll;->b:I

    .line 460
    .line 461
    iput-boolean v5, v3, Lvll;->d:Z

    .line 462
    .line 463
    sget-object v3, Lsnk;->ad:Lomh;

    .line 464
    .line 465
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 466
    .line 467
    .line 468
    move-result-object v3

    .line 469
    check-cast v3, Ljava/lang/Boolean;

    .line 470
    .line 471
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 472
    .line 473
    .line 474
    move-result v3

    .line 475
    if-eqz v3, :cond_5

    .line 476
    .line 477
    sget-object v3, Ltiq;->a:Lwyx;

    .line 478
    .line 479
    invoke-virtual {v15}, Laawz;->O()V

    .line 480
    .line 481
    .line 482
    iget-object v5, v15, Laawz;->b:Laaxe;

    .line 483
    .line 484
    check-cast v5, Lvll;

    .line 485
    .line 486
    iget-object v6, v5, Lvll;->e:Laaxl;

    .line 487
    .line 488
    invoke-interface {v6}, Laaxl;->c()Z

    .line 489
    .line 490
    .line 491
    move-result v9

    .line 492
    if-nez v9, :cond_4

    .line 493
    .line 494
    invoke-static {v6}, Laaxe;->C(Laaxl;)Laaxl;

    .line 495
    .line 496
    .line 497
    move-result-object v6

    .line 498
    iput-object v6, v5, Lvll;->e:Laaxl;

    .line 499
    .line 500
    :cond_4
    const/4 v6, 0x0

    .line 501
    invoke-virtual {v3, v6}, Lwyx;->E(I)Lxfp;

    .line 502
    .line 503
    .line 504
    move-result-object v3

    .line 505
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 506
    .line 507
    .line 508
    move-result v6

    .line 509
    if-eqz v6, :cond_5

    .line 510
    .line 511
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 512
    .line 513
    .line 514
    move-result-object v6

    .line 515
    check-cast v6, Labbm;

    .line 516
    .line 517
    iget-object v9, v5, Lvll;->e:Laaxl;

    .line 518
    .line 519
    iget v6, v6, Labbm;->r:I

    .line 520
    .line 521
    invoke-interface {v9, v6}, Laaxl;->g(I)V

    .line 522
    .line 523
    .line 524
    goto :goto_2

    .line 525
    :cond_5
    iget-object v0, v0, Ltie;->f:Lesx;

    .line 526
    .line 527
    invoke-virtual {v1}, Laawz;->O()V

    .line 528
    .line 529
    .line 530
    iget-object v3, v1, Laaxb;->b:Laaxe;

    .line 531
    .line 532
    check-cast v3, Lvke;

    .line 533
    .line 534
    iget v5, v3, Lvke;->b:I

    .line 535
    .line 536
    or-int/lit8 v5, v5, 0x2

    .line 537
    .line 538
    iput v5, v3, Lvke;->b:I

    .line 539
    .line 540
    const/4 v5, 0x1

    .line 541
    iput-boolean v5, v3, Lvke;->c:Z

    .line 542
    .line 543
    iget-boolean v3, v8, Ltic;->d:Z

    .line 544
    .line 545
    invoke-virtual {v1}, Laawz;->O()V

    .line 546
    .line 547
    .line 548
    iget-object v5, v1, Laaxb;->b:Laaxe;

    .line 549
    .line 550
    check-cast v5, Lvke;

    .line 551
    .line 552
    iget v6, v5, Lvke;->b:I

    .line 553
    .line 554
    const/16 v19, 0x8

    .line 555
    .line 556
    or-int/lit8 v6, v6, 0x8

    .line 557
    .line 558
    iput v6, v5, Lvke;->b:I

    .line 559
    .line 560
    iput-boolean v3, v5, Lvke;->d:Z

    .line 561
    .line 562
    sget-object v3, Lvkw;->a:Lvkw;

    .line 563
    .line 564
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 565
    .line 566
    .line 567
    move-result-object v3

    .line 568
    invoke-virtual {v3}, Laawz;->O()V

    .line 569
    .line 570
    .line 571
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 572
    .line 573
    check-cast v5, Lvkw;

    .line 574
    .line 575
    const/4 v6, 0x1

    .line 576
    iput v6, v5, Lvkw;->b:I

    .line 577
    .line 578
    sget-object v6, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 579
    .line 580
    iput-object v6, v5, Lvkw;->c:Ljava/lang/Object;

    .line 581
    .line 582
    invoke-virtual {v1}, Laawz;->O()V

    .line 583
    .line 584
    .line 585
    iget-object v5, v1, Laaxb;->b:Laaxe;

    .line 586
    .line 587
    check-cast v5, Lvke;

    .line 588
    .line 589
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 590
    .line 591
    .line 592
    move-result-object v3

    .line 593
    check-cast v3, Lvkw;

    .line 594
    .line 595
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 596
    .line 597
    .line 598
    iput-object v3, v5, Lvke;->e:Lvkw;

    .line 599
    .line 600
    iget v3, v5, Lvke;->b:I

    .line 601
    .line 602
    or-int/lit8 v3, v3, 0x10

    .line 603
    .line 604
    iput v3, v5, Lvke;->b:I

    .line 605
    .line 606
    invoke-virtual {v2}, Ltil;->f()Z

    .line 607
    .line 608
    .line 609
    move-result v3

    .line 610
    if-eqz v3, :cond_15

    .line 611
    .line 612
    sget-object v3, Lvka;->a:Lvka;

    .line 613
    .line 614
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 615
    .line 616
    .line 617
    move-result-object v3

    .line 618
    invoke-virtual/range {v25 .. v25}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 619
    .line 620
    .line 621
    move-result-object v5

    .line 622
    invoke-static/range {v24 .. v24}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 623
    .line 624
    .line 625
    move-result-object v6

    .line 626
    new-instance v9, Ltcj;

    .line 627
    .line 628
    const/16 v11, 0x8

    .line 629
    .line 630
    invoke-direct {v9, v11}, Ltcj;-><init>(I)V

    .line 631
    .line 632
    .line 633
    invoke-interface {v6, v9}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 634
    .line 635
    .line 636
    move-result-object v6

    .line 637
    new-instance v9, Lref;

    .line 638
    .line 639
    const/16 v11, 0x14

    .line 640
    .line 641
    invoke-direct {v9, v8, v11}, Lref;-><init>(Ljava/lang/Object;I)V

    .line 642
    .line 643
    .line 644
    invoke-interface {v6, v9}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 645
    .line 646
    .line 647
    move-result-object v6

    .line 648
    invoke-interface {v6, v14}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 649
    .line 650
    .line 651
    move-result-object v6

    .line 652
    check-cast v6, Lwyx;

    .line 653
    .line 654
    sget-object v9, Labmb;->a:Labmb;

    .line 655
    .line 656
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    .line 657
    .line 658
    .line 659
    move-result-object v9

    .line 660
    check-cast v9, Laaxb;

    .line 661
    .line 662
    sget-object v11, Lably;->a:Lably;

    .line 663
    .line 664
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    .line 665
    .line 666
    .line 667
    move-result-object v11

    .line 668
    iget-object v12, v2, Ltil;->j:Lj$/util/Optional;

    .line 669
    .line 670
    invoke-virtual {v12}, Lj$/util/Optional;->isPresent()Z

    .line 671
    .line 672
    .line 673
    move-result v20

    .line 674
    if-eqz v20, :cond_7

    .line 675
    .line 676
    invoke-virtual {v12}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 677
    .line 678
    .line 679
    move-result-object v12

    .line 680
    check-cast v12, Lswa;

    .line 681
    .line 682
    sget-object v12, Lablx;->a:Lablx;

    .line 683
    .line 684
    invoke-virtual {v12}, Laaxe;->n()Laawz;

    .line 685
    .line 686
    .line 687
    move-result-object v12

    .line 688
    sget-object v20, Labls;->a:Labls;

    .line 689
    .line 690
    move-object/from16 v25, v15

    .line 691
    .line 692
    invoke-virtual/range {v20 .. v20}, Laaxe;->n()Laawz;

    .line 693
    .line 694
    .line 695
    move-result-object v15

    .line 696
    const-string v20, "ENHANCED_VOICE_DICTATION"

    .line 697
    .line 698
    move-object/from16 v28, v10

    .line 699
    .line 700
    invoke-static/range {v20 .. v20}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 701
    .line 702
    .line 703
    move-result-object v10

    .line 704
    invoke-virtual {v15, v10}, Laawz;->cR(Laawg;)V

    .line 705
    .line 706
    .line 707
    invoke-virtual {v12}, Laawz;->O()V

    .line 708
    .line 709
    .line 710
    iget-object v10, v12, Laawz;->b:Laaxe;

    .line 711
    .line 712
    check-cast v10, Lablx;

    .line 713
    .line 714
    invoke-virtual {v15}, Laawz;->J()Laaxe;

    .line 715
    .line 716
    .line 717
    move-result-object v15

    .line 718
    check-cast v15, Labls;

    .line 719
    .line 720
    invoke-static {v15}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 721
    .line 722
    .line 723
    iput-object v15, v10, Lablx;->c:Ljava/lang/Object;

    .line 724
    .line 725
    const/4 v15, 0x1

    .line 726
    iput v15, v10, Lablx;->b:I

    .line 727
    .line 728
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    .line 729
    .line 730
    .line 731
    move-result-object v10

    .line 732
    check-cast v10, Lablx;

    .line 733
    .line 734
    const-string v12, "client-id"

    .line 735
    .line 736
    invoke-virtual {v11, v12, v10}, Laawz;->cT(Ljava/lang/String;Lablx;)V

    .line 737
    .line 738
    .line 739
    new-instance v10, Lwys;

    .line 740
    .line 741
    move/from16 v12, v21

    .line 742
    .line 743
    invoke-direct {v10, v12}, Lwym;-><init>(I)V

    .line 744
    .line 745
    .line 746
    sget-object v12, Lspg;->f:Lomh;

    .line 747
    .line 748
    invoke-interface {v12}, Lomh;->g()Ljava/lang/Object;

    .line 749
    .line 750
    .line 751
    move-result-object v12

    .line 752
    check-cast v12, Ljava/lang/Boolean;

    .line 753
    .line 754
    invoke-virtual {v12}, Ljava/lang/Boolean;->booleanValue()Z

    .line 755
    .line 756
    .line 757
    move-result v12

    .line 758
    if-nez v12, :cond_6

    .line 759
    .line 760
    const-string v12, "enhanced-voice-dictation-commands"

    .line 761
    .line 762
    invoke-virtual {v10, v12}, Lwys;->h(Ljava/lang/Object;)V

    .line 763
    .line 764
    .line 765
    :cond_6
    invoke-virtual {v10}, Lwys;->g()Lwyx;

    .line 766
    .line 767
    .line 768
    move-result-object v10

    .line 769
    invoke-virtual {v9, v10}, Laaxb;->c(Ljava/lang/Iterable;)V

    .line 770
    .line 771
    .line 772
    goto :goto_3

    .line 773
    :cond_7
    move-object/from16 v28, v10

    .line 774
    .line 775
    move-object/from16 v25, v15

    .line 776
    .line 777
    :goto_3
    iget-object v10, v2, Ltil;->n:Labid;

    .line 778
    .line 779
    iget-object v12, v10, Labid;->c:Labic;

    .line 780
    .line 781
    if-nez v12, :cond_8

    .line 782
    .line 783
    sget-object v12, Labic;->a:Labic;

    .line 784
    .line 785
    :cond_8
    iget-object v12, v12, Labic;->b:Laaxu;

    .line 786
    .line 787
    invoke-interface {v12}, Ljava/util/List;->isEmpty()Z

    .line 788
    .line 789
    .line 790
    move-result v12

    .line 791
    if-nez v12, :cond_a

    .line 792
    .line 793
    sget-object v12, Lablx;->a:Lablx;

    .line 794
    .line 795
    invoke-virtual {v12}, Laaxe;->n()Laawz;

    .line 796
    .line 797
    .line 798
    move-result-object v12

    .line 799
    sget-object v15, Labls;->a:Labls;

    .line 800
    .line 801
    invoke-virtual {v15}, Laaxe;->n()Laawz;

    .line 802
    .line 803
    .line 804
    move-result-object v15

    .line 805
    move-object/from16 v29, v8

    .line 806
    .line 807
    iget-object v8, v10, Labid;->c:Labic;

    .line 808
    .line 809
    if-nez v8, :cond_9

    .line 810
    .line 811
    sget-object v8, Labic;->a:Labic;

    .line 812
    .line 813
    :cond_9
    iget-object v8, v8, Labic;->b:Laaxu;

    .line 814
    .line 815
    invoke-static {v8}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 816
    .line 817
    .line 818
    move-result-object v8

    .line 819
    move-object/from16 v30, v4

    .line 820
    .line 821
    new-instance v4, Ltcj;

    .line 822
    .line 823
    move-object/from16 v31, v13

    .line 824
    .line 825
    const/16 v13, 0x9

    .line 826
    .line 827
    invoke-direct {v4, v13}, Ltcj;-><init>(I)V

    .line 828
    .line 829
    .line 830
    invoke-interface {v8, v4}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 831
    .line 832
    .line 833
    move-result-object v4

    .line 834
    invoke-interface {v4, v14}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 835
    .line 836
    .line 837
    move-result-object v4

    .line 838
    check-cast v4, Ljava/lang/Iterable;

    .line 839
    .line 840
    invoke-virtual {v15}, Laawz;->O()V

    .line 841
    .line 842
    .line 843
    iget-object v8, v15, Laawz;->b:Laaxe;

    .line 844
    .line 845
    check-cast v8, Labls;

    .line 846
    .line 847
    invoke-virtual {v8}, Labls;->b()V

    .line 848
    .line 849
    .line 850
    iget-object v8, v8, Labls;->b:Laaxu;

    .line 851
    .line 852
    invoke-static {v4, v8}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 853
    .line 854
    .line 855
    invoke-virtual {v12}, Laawz;->O()V

    .line 856
    .line 857
    .line 858
    iget-object v4, v12, Laawz;->b:Laaxe;

    .line 859
    .line 860
    check-cast v4, Lablx;

    .line 861
    .line 862
    invoke-virtual {v15}, Laawz;->J()Laaxe;

    .line 863
    .line 864
    .line 865
    move-result-object v8

    .line 866
    check-cast v8, Labls;

    .line 867
    .line 868
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 869
    .line 870
    .line 871
    iput-object v8, v4, Lablx;->c:Ljava/lang/Object;

    .line 872
    .line 873
    const/4 v15, 0x1

    .line 874
    iput v15, v4, Lablx;->b:I

    .line 875
    .line 876
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    .line 877
    .line 878
    .line 879
    move-result-object v4

    .line 880
    check-cast v4, Lablx;

    .line 881
    .line 882
    const-string v8, "experiment-labels"

    .line 883
    .line 884
    invoke-virtual {v11, v8, v4}, Laawz;->cT(Ljava/lang/String;Lablx;)V

    .line 885
    .line 886
    .line 887
    goto :goto_4

    .line 888
    :cond_a
    move-object/from16 v30, v4

    .line 889
    .line 890
    move-object/from16 v29, v8

    .line 891
    .line 892
    move-object/from16 v31, v13

    .line 893
    .line 894
    :goto_4
    iget-object v4, v2, Ltil;->i:Lwsj;

    .line 895
    .line 896
    invoke-interface {v4}, Lwsj;->get()Ljava/lang/Object;

    .line 897
    .line 898
    .line 899
    move-result-object v4

    .line 900
    check-cast v4, Lxaf;

    .line 901
    .line 902
    invoke-virtual {v4}, Lxaf;->k()Lxfo;

    .line 903
    .line 904
    .line 905
    move-result-object v4

    .line 906
    :goto_5
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 907
    .line 908
    .line 909
    move-result v8

    .line 910
    if-eqz v8, :cond_e

    .line 911
    .line 912
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 913
    .line 914
    .line 915
    move-result-object v8

    .line 916
    check-cast v8, Lsnw;

    .line 917
    .line 918
    iget-object v12, v2, Ltil;->h:Ltip;

    .line 919
    .line 920
    invoke-virtual {v12, v5}, Ltip;->a(Ljava/lang/String;)I

    .line 921
    .line 922
    .line 923
    move-result v12

    .line 924
    invoke-interface {v8, v0, v12, v5, v6}, Lsnw;->b(Lesx;ILjava/lang/String;Lwyx;)Lablw;

    .line 925
    .line 926
    .line 927
    move-result-object v12

    .line 928
    iget-object v13, v12, Lablw;->e:Ljava/lang/String;

    .line 929
    .line 930
    iget v13, v12, Lablw;->c:I

    .line 931
    .line 932
    const/4 v15, 0x3

    .line 933
    if-ne v13, v15, :cond_b

    .line 934
    .line 935
    iget-object v13, v12, Lablw;->d:Ljava/lang/Object;

    .line 936
    .line 937
    check-cast v13, Lablt;

    .line 938
    .line 939
    goto :goto_6

    .line 940
    :cond_b
    sget-object v13, Lablt;->a:Lablt;

    .line 941
    .line 942
    :goto_6
    iget-object v13, v13, Lablt;->d:Laaxu;

    .line 943
    .line 944
    invoke-interface {v13}, Laaxu;->size()I

    .line 945
    .line 946
    .line 947
    invoke-virtual {v9, v12}, Laaxb;->d(Lablw;)V

    .line 948
    .line 949
    .line 950
    invoke-interface {v8, v0}, Lsnw;->a(Lesx;)Lwze;

    .line 951
    .line 952
    .line 953
    move-result-object v8

    .line 954
    invoke-virtual {v11}, Laawz;->O()V

    .line 955
    .line 956
    .line 957
    iget-object v13, v11, Laawz;->b:Laaxe;

    .line 958
    .line 959
    check-cast v13, Lably;

    .line 960
    .line 961
    invoke-virtual {v13}, Lably;->b()Laayf;

    .line 962
    .line 963
    .line 964
    move-result-object v13

    .line 965
    invoke-interface {v13, v8}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 966
    .line 967
    .line 968
    sget-object v8, Lsnk;->J:Lomh;

    .line 969
    .line 970
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 971
    .line 972
    .line 973
    move-result-object v8

    .line 974
    check-cast v8, Ljava/lang/Boolean;

    .line 975
    .line 976
    invoke-virtual {v8}, Ljava/lang/Boolean;->booleanValue()Z

    .line 977
    .line 978
    .line 979
    move-result v8

    .line 980
    if-eqz v8, :cond_d

    .line 981
    .line 982
    iget v8, v12, Lablw;->c:I

    .line 983
    .line 984
    if-ne v8, v15, :cond_c

    .line 985
    .line 986
    iget-object v8, v12, Lablw;->d:Ljava/lang/Object;

    .line 987
    .line 988
    check-cast v8, Lablt;

    .line 989
    .line 990
    goto :goto_7

    .line 991
    :cond_c
    sget-object v8, Lablt;->a:Lablt;

    .line 992
    .line 993
    :goto_7
    iget-object v8, v8, Lablt;->d:Laaxu;

    .line 994
    .line 995
    invoke-static {v8}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 996
    .line 997
    .line 998
    move-result-object v8

    .line 999
    new-instance v13, Ltcj;

    .line 1000
    .line 1001
    const/16 v15, 0xa

    .line 1002
    .line 1003
    invoke-direct {v13, v15}, Ltcj;-><init>(I)V

    .line 1004
    .line 1005
    .line 1006
    invoke-interface {v8, v13}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 1007
    .line 1008
    .line 1009
    move-result-object v8

    .line 1010
    new-instance v13, Ltgc;

    .line 1011
    .line 1012
    const/4 v15, 0x4

    .line 1013
    invoke-direct {v13, v15}, Ltgc;-><init>(I)V

    .line 1014
    .line 1015
    .line 1016
    invoke-interface {v8, v13}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 1017
    .line 1018
    .line 1019
    move-result-object v8

    .line 1020
    sget-object v13, Lwwd;->b:Lj$/util/stream/Collector;

    .line 1021
    .line 1022
    invoke-interface {v8, v13}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 1023
    .line 1024
    .line 1025
    move-result-object v8

    .line 1026
    check-cast v8, Lxaf;

    .line 1027
    .line 1028
    invoke-virtual {v8}, Lxaf;->isEmpty()Z

    .line 1029
    .line 1030
    .line 1031
    move-result v13

    .line 1032
    if-nez v13, :cond_d

    .line 1033
    .line 1034
    iget-object v12, v12, Lablw;->e:Ljava/lang/String;

    .line 1035
    .line 1036
    invoke-interface {v7, v12, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1037
    .line 1038
    .line 1039
    :cond_d
    goto/16 :goto_5

    .line 1040
    .line 1041
    :cond_e
    invoke-virtual {v9}, Laawz;->O()V

    .line 1042
    .line 1043
    .line 1044
    iget-object v4, v9, Laaxb;->b:Laaxe;

    .line 1045
    .line 1046
    check-cast v4, Labmb;

    .line 1047
    .line 1048
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    .line 1049
    .line 1050
    .line 1051
    move-result-object v5

    .line 1052
    check-cast v5, Lably;

    .line 1053
    .line 1054
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1055
    .line 1056
    .line 1057
    iput-object v5, v4, Labmb;->d:Lably;

    .line 1058
    .line 1059
    iget v5, v4, Labmb;->b:I

    .line 1060
    .line 1061
    const/16 v18, 0x1

    .line 1062
    .line 1063
    or-int/lit8 v5, v5, 0x1

    .line 1064
    .line 1065
    iput v5, v4, Labmb;->b:I

    .line 1066
    .line 1067
    iget-object v4, v10, Labid;->c:Labic;

    .line 1068
    .line 1069
    if-nez v4, :cond_f

    .line 1070
    .line 1071
    sget-object v4, Labic;->a:Labic;

    .line 1072
    .line 1073
    :cond_f
    iget-object v4, v4, Labic;->d:Labie;

    .line 1074
    .line 1075
    if-nez v4, :cond_10

    .line 1076
    .line 1077
    sget-object v4, Labie;->a:Labie;

    .line 1078
    .line 1079
    :cond_10
    invoke-virtual {v9}, Laawz;->O()V

    .line 1080
    .line 1081
    .line 1082
    iget-object v5, v9, Laaxb;->b:Laaxe;

    .line 1083
    .line 1084
    check-cast v5, Labmb;

    .line 1085
    .line 1086
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1087
    .line 1088
    .line 1089
    iput-object v4, v5, Labmb;->f:Labie;

    .line 1090
    .line 1091
    iget v4, v5, Labmb;->b:I

    .line 1092
    .line 1093
    const/16 v21, 0x4

    .line 1094
    .line 1095
    or-int/lit8 v4, v4, 0x4

    .line 1096
    .line 1097
    iput v4, v5, Labmb;->b:I

    .line 1098
    .line 1099
    iget-object v4, v10, Labid;->c:Labic;

    .line 1100
    .line 1101
    if-nez v4, :cond_11

    .line 1102
    .line 1103
    sget-object v4, Labic;->a:Labic;

    .line 1104
    .line 1105
    :cond_11
    iget-object v4, v4, Labic;->c:Laaxu;

    .line 1106
    .line 1107
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 1108
    .line 1109
    .line 1110
    move-result v4

    .line 1111
    if-nez v4, :cond_13

    .line 1112
    .line 1113
    iget-object v4, v10, Labid;->c:Labic;

    .line 1114
    .line 1115
    if-nez v4, :cond_12

    .line 1116
    .line 1117
    sget-object v4, Labic;->a:Labic;

    .line 1118
    .line 1119
    :cond_12
    iget-object v4, v4, Labic;->c:Laaxu;

    .line 1120
    .line 1121
    invoke-virtual {v9, v4}, Laaxb;->c(Ljava/lang/Iterable;)V

    .line 1122
    .line 1123
    .line 1124
    :cond_13
    iget v4, v10, Labid;->b:I

    .line 1125
    .line 1126
    const/16 v21, 0x4

    .line 1127
    .line 1128
    and-int/lit8 v4, v4, 0x4

    .line 1129
    .line 1130
    if-eqz v4, :cond_14

    .line 1131
    .line 1132
    iget-boolean v4, v10, Labid;->d:Z

    .line 1133
    .line 1134
    invoke-virtual {v9}, Laawz;->O()V

    .line 1135
    .line 1136
    .line 1137
    iget-object v5, v9, Laaxb;->b:Laaxe;

    .line 1138
    .line 1139
    check-cast v5, Labmb;

    .line 1140
    .line 1141
    iget v6, v5, Labmb;->b:I

    .line 1142
    .line 1143
    or-int/lit8 v6, v6, 0x10

    .line 1144
    .line 1145
    iput v6, v5, Labmb;->b:I

    .line 1146
    .line 1147
    iput-boolean v4, v5, Labmb;->g:Z

    .line 1148
    .line 1149
    :cond_14
    invoke-virtual {v9}, Laawz;->O()V

    .line 1150
    .line 1151
    .line 1152
    iget-object v4, v9, Laaxb;->b:Laaxe;

    .line 1153
    .line 1154
    check-cast v4, Labmb;

    .line 1155
    .line 1156
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    .line 1157
    .line 1158
    .line 1159
    move-result-object v5

    .line 1160
    check-cast v5, Lably;

    .line 1161
    .line 1162
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1163
    .line 1164
    .line 1165
    iput-object v5, v4, Labmb;->d:Lably;

    .line 1166
    .line 1167
    iget v5, v4, Labmb;->b:I

    .line 1168
    .line 1169
    const/16 v18, 0x1

    .line 1170
    .line 1171
    or-int/lit8 v5, v5, 0x1

    .line 1172
    .line 1173
    iput v5, v4, Labmb;->b:I

    .line 1174
    .line 1175
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 1176
    .line 1177
    .line 1178
    move-result-object v4

    .line 1179
    check-cast v4, Labmb;

    .line 1180
    .line 1181
    invoke-virtual {v3}, Laawz;->O()V

    .line 1182
    .line 1183
    .line 1184
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 1185
    .line 1186
    check-cast v5, Lvka;

    .line 1187
    .line 1188
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1189
    .line 1190
    .line 1191
    iput-object v4, v5, Lvka;->c:Labmb;

    .line 1192
    .line 1193
    iget v4, v5, Lvka;->b:I

    .line 1194
    .line 1195
    or-int/lit8 v4, v4, 0x1

    .line 1196
    .line 1197
    iput v4, v5, Lvka;->b:I

    .line 1198
    .line 1199
    invoke-virtual {v1}, Laawz;->O()V

    .line 1200
    .line 1201
    .line 1202
    iget-object v4, v1, Laaxb;->b:Laaxe;

    .line 1203
    .line 1204
    check-cast v4, Lvke;

    .line 1205
    .line 1206
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 1207
    .line 1208
    .line 1209
    move-result-object v3

    .line 1210
    check-cast v3, Lvka;

    .line 1211
    .line 1212
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1213
    .line 1214
    .line 1215
    iput-object v3, v4, Lvke;->k:Lvka;

    .line 1216
    .line 1217
    iget v3, v4, Lvke;->b:I

    .line 1218
    .line 1219
    const/high16 v5, 0x20000

    .line 1220
    .line 1221
    or-int/2addr v3, v5

    .line 1222
    iput v3, v4, Lvke;->b:I

    .line 1223
    .line 1224
    move-object/from16 v6, v30

    .line 1225
    .line 1226
    move-object/from16 v5, v31

    .line 1227
    .line 1228
    goto :goto_8

    .line 1229
    :cond_15
    move-object/from16 v30, v4

    .line 1230
    .line 1231
    move-object/from16 v29, v8

    .line 1232
    .line 1233
    move-object/from16 v28, v10

    .line 1234
    .line 1235
    move-object/from16 v31, v13

    .line 1236
    .line 1237
    move-object/from16 v25, v15

    .line 1238
    .line 1239
    invoke-virtual/range {v20 .. v20}, Lxgw;->b()Lxhu;

    .line 1240
    .line 1241
    .line 1242
    move-result-object v3

    .line 1243
    check-cast v3, Lxhd;

    .line 1244
    .line 1245
    const/16 v4, 0x2cb

    .line 1246
    .line 1247
    move-object/from16 v6, v30

    .line 1248
    .line 1249
    move-object/from16 v5, v31

    .line 1250
    .line 1251
    invoke-interface {v3, v6, v12, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1252
    .line 1253
    .line 1254
    move-result-object v3

    .line 1255
    check-cast v3, Lxhd;

    .line 1256
    .line 1257
    const-string v4, "Biasing is not supported for the current client type [SD]"

    .line 1258
    .line 1259
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 1260
    .line 1261
    .line 1262
    :goto_8
    invoke-virtual {v1}, Laawz;->O()V

    .line 1263
    .line 1264
    .line 1265
    iget-object v3, v1, Laaxb;->b:Laaxe;

    .line 1266
    .line 1267
    check-cast v3, Lvke;

    .line 1268
    .line 1269
    invoke-virtual/range {v25 .. v25}, Laawz;->J()Laaxe;

    .line 1270
    .line 1271
    .line 1272
    move-result-object v4

    .line 1273
    check-cast v4, Lvll;

    .line 1274
    .line 1275
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1276
    .line 1277
    .line 1278
    iput-object v4, v3, Lvke;->l:Lvll;

    .line 1279
    .line 1280
    iget v4, v3, Lvke;->b:I

    .line 1281
    .line 1282
    const/high16 v8, 0x40000

    .line 1283
    .line 1284
    or-int/2addr v4, v8

    .line 1285
    iput v4, v3, Lvke;->b:I

    .line 1286
    .line 1287
    move-object/from16 v3, v29

    .line 1288
    .line 1289
    iget-boolean v4, v3, Ltic;->e:Z

    .line 1290
    .line 1291
    if-eqz v4, :cond_17

    .line 1292
    .line 1293
    sget-object v4, Lvkd;->a:Lvkd;

    .line 1294
    .line 1295
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 1296
    .line 1297
    .line 1298
    move-result-object v4

    .line 1299
    sget-object v8, Lvkc;->b:Lvkc;

    .line 1300
    .line 1301
    invoke-virtual {v4}, Laawz;->O()V

    .line 1302
    .line 1303
    .line 1304
    iget-object v9, v4, Laawz;->b:Laaxe;

    .line 1305
    .line 1306
    check-cast v9, Lvkd;

    .line 1307
    .line 1308
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1309
    .line 1310
    .line 1311
    iget-object v10, v9, Lvkd;->b:Laaxl;

    .line 1312
    .line 1313
    invoke-interface {v10}, Laaxl;->c()Z

    .line 1314
    .line 1315
    .line 1316
    move-result v11

    .line 1317
    if-nez v11, :cond_16

    .line 1318
    .line 1319
    invoke-static {v10}, Laaxe;->C(Laaxl;)Laaxl;

    .line 1320
    .line 1321
    .line 1322
    move-result-object v10

    .line 1323
    iput-object v10, v9, Lvkd;->b:Laaxl;

    .line 1324
    .line 1325
    :cond_16
    iget-object v9, v9, Lvkd;->b:Laaxl;

    .line 1326
    .line 1327
    iget v8, v8, Lvkc;->c:I

    .line 1328
    .line 1329
    invoke-interface {v9, v8}, Laaxl;->g(I)V

    .line 1330
    .line 1331
    .line 1332
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 1333
    .line 1334
    .line 1335
    move-result-object v4

    .line 1336
    check-cast v4, Lvkd;

    .line 1337
    .line 1338
    invoke-virtual {v1}, Laawz;->O()V

    .line 1339
    .line 1340
    .line 1341
    iget-object v8, v1, Laaxb;->b:Laaxe;

    .line 1342
    .line 1343
    check-cast v8, Lvke;

    .line 1344
    .line 1345
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1346
    .line 1347
    .line 1348
    iput-object v4, v8, Lvke;->m:Lvkd;

    .line 1349
    .line 1350
    iget v4, v8, Lvke;->b:I

    .line 1351
    .line 1352
    const/high16 v9, 0x100000

    .line 1353
    .line 1354
    or-int/2addr v4, v9

    .line 1355
    iput v4, v8, Lvke;->b:I

    .line 1356
    .line 1357
    :cond_17
    iget-boolean v0, v0, Lesx;->J:Z

    .line 1358
    .line 1359
    if-eqz v0, :cond_18

    .line 1360
    .line 1361
    sget-object v0, Lvkf;->a:Lvkf;

    .line 1362
    .line 1363
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 1364
    .line 1365
    .line 1366
    move-result-object v0

    .line 1367
    invoke-virtual {v0}, Laawz;->O()V

    .line 1368
    .line 1369
    .line 1370
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 1371
    .line 1372
    check-cast v4, Lvkf;

    .line 1373
    .line 1374
    iget v8, v4, Lvkf;->b:I

    .line 1375
    .line 1376
    const/4 v15, 0x1

    .line 1377
    or-int/2addr v8, v15

    .line 1378
    iput v8, v4, Lvkf;->b:I

    .line 1379
    .line 1380
    iput-boolean v15, v4, Lvkf;->c:Z

    .line 1381
    .line 1382
    invoke-virtual {v0}, Laawz;->O()V

    .line 1383
    .line 1384
    .line 1385
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 1386
    .line 1387
    check-cast v4, Lvkf;

    .line 1388
    .line 1389
    iget v8, v4, Lvkf;->b:I

    .line 1390
    .line 1391
    const/16 v21, 0x4

    .line 1392
    .line 1393
    or-int/lit8 v8, v8, 0x4

    .line 1394
    .line 1395
    iput v8, v4, Lvkf;->b:I

    .line 1396
    .line 1397
    iput-boolean v15, v4, Lvkf;->d:Z

    .line 1398
    .line 1399
    invoke-virtual {v1}, Laawz;->O()V

    .line 1400
    .line 1401
    .line 1402
    iget-object v4, v1, Laaxb;->b:Laaxe;

    .line 1403
    .line 1404
    check-cast v4, Lvke;

    .line 1405
    .line 1406
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 1407
    .line 1408
    .line 1409
    move-result-object v0

    .line 1410
    check-cast v0, Lvkf;

    .line 1411
    .line 1412
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1413
    .line 1414
    .line 1415
    iput-object v0, v4, Lvke;->f:Lvkf;

    .line 1416
    .line 1417
    iget v0, v4, Lvke;->b:I

    .line 1418
    .line 1419
    or-int/lit8 v0, v0, 0x20

    .line 1420
    .line 1421
    iput v0, v4, Lvke;->b:I

    .line 1422
    .line 1423
    :cond_18
    iget-boolean v0, v3, Ltic;->c:Z

    .line 1424
    .line 1425
    if-eqz v0, :cond_1b

    .line 1426
    .line 1427
    invoke-interface/range {v24 .. v24}, Ljava/util/List;->isEmpty()Z

    .line 1428
    .line 1429
    .line 1430
    move-result v0

    .line 1431
    if-nez v0, :cond_1b

    .line 1432
    .line 1433
    sget-object v0, Lvjz;->a:Lvjz;

    .line 1434
    .line 1435
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 1436
    .line 1437
    .line 1438
    move-result-object v0

    .line 1439
    invoke-virtual {v0}, Laawz;->O()V

    .line 1440
    .line 1441
    .line 1442
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 1443
    .line 1444
    check-cast v3, Lvjz;

    .line 1445
    .line 1446
    iget v4, v3, Lvjz;->b:I

    .line 1447
    .line 1448
    const/4 v15, 0x1

    .line 1449
    or-int/2addr v4, v15

    .line 1450
    iput v4, v3, Lvjz;->b:I

    .line 1451
    .line 1452
    iput-boolean v15, v3, Lvjz;->c:Z

    .line 1453
    .line 1454
    invoke-virtual {v0}, Laawz;->O()V

    .line 1455
    .line 1456
    .line 1457
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 1458
    .line 1459
    check-cast v3, Lvjz;

    .line 1460
    .line 1461
    iget v4, v3, Lvjz;->b:I

    .line 1462
    .line 1463
    const/16 v19, 0x8

    .line 1464
    .line 1465
    or-int/lit8 v4, v4, 0x8

    .line 1466
    .line 1467
    iput v4, v3, Lvjz;->b:I

    .line 1468
    .line 1469
    iput-boolean v15, v3, Lvjz;->g:Z

    .line 1470
    .line 1471
    invoke-virtual {v0}, Laawz;->O()V

    .line 1472
    .line 1473
    .line 1474
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 1475
    .line 1476
    check-cast v3, Lvjz;

    .line 1477
    .line 1478
    iput v15, v3, Lvjz;->d:I

    .line 1479
    .line 1480
    iget v4, v3, Lvjz;->b:I

    .line 1481
    .line 1482
    or-int/lit8 v4, v4, 0x2

    .line 1483
    .line 1484
    iput v4, v3, Lvjz;->b:I

    .line 1485
    .line 1486
    sget-object v3, Lvlm;->a:Lvlm;

    .line 1487
    .line 1488
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 1489
    .line 1490
    .line 1491
    move-result-object v3

    .line 1492
    invoke-virtual {v3}, Laawz;->O()V

    .line 1493
    .line 1494
    .line 1495
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 1496
    .line 1497
    check-cast v4, Lvlm;

    .line 1498
    .line 1499
    iget v8, v4, Lvlm;->b:I

    .line 1500
    .line 1501
    or-int/2addr v8, v15

    .line 1502
    iput v8, v4, Lvlm;->b:I

    .line 1503
    .line 1504
    iput v15, v4, Lvlm;->c:I

    .line 1505
    .line 1506
    sget-object v4, Ltil;->b:Lj$/time/Duration;

    .line 1507
    .line 1508
    invoke-virtual {v4}, Lj$/time/Duration;->toMillis()J

    .line 1509
    .line 1510
    .line 1511
    move-result-wide v8

    .line 1512
    long-to-int v4, v8

    .line 1513
    invoke-virtual {v3}, Laawz;->O()V

    .line 1514
    .line 1515
    .line 1516
    iget-object v8, v3, Laawz;->b:Laaxe;

    .line 1517
    .line 1518
    check-cast v8, Lvlm;

    .line 1519
    .line 1520
    iget v9, v8, Lvlm;->b:I

    .line 1521
    .line 1522
    or-int/lit8 v9, v9, 0x2

    .line 1523
    .line 1524
    iput v9, v8, Lvlm;->b:I

    .line 1525
    .line 1526
    iput v4, v8, Lvlm;->d:I

    .line 1527
    .line 1528
    invoke-virtual {v3}, Laawz;->O()V

    .line 1529
    .line 1530
    .line 1531
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 1532
    .line 1533
    check-cast v4, Lvlm;

    .line 1534
    .line 1535
    const/4 v15, 0x1

    .line 1536
    iput v15, v4, Lvlm;->e:I

    .line 1537
    .line 1538
    iget v8, v4, Lvlm;->b:I

    .line 1539
    .line 1540
    const/16 v21, 0x4

    .line 1541
    .line 1542
    or-int/lit8 v8, v8, 0x4

    .line 1543
    .line 1544
    iput v8, v4, Lvlm;->b:I

    .line 1545
    .line 1546
    invoke-virtual {v0}, Laawz;->O()V

    .line 1547
    .line 1548
    .line 1549
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 1550
    .line 1551
    check-cast v4, Lvjz;

    .line 1552
    .line 1553
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 1554
    .line 1555
    .line 1556
    move-result-object v3

    .line 1557
    check-cast v3, Lvlm;

    .line 1558
    .line 1559
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1560
    .line 1561
    .line 1562
    iput-object v3, v4, Lvjz;->f:Lvlm;

    .line 1563
    .line 1564
    iget v3, v4, Lvjz;->b:I

    .line 1565
    .line 1566
    or-int/lit8 v3, v3, 0x4

    .line 1567
    .line 1568
    iput v3, v4, Lvjz;->b:I

    .line 1569
    .line 1570
    invoke-static/range {v24 .. v24}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 1571
    .line 1572
    .line 1573
    move-result-object v3

    .line 1574
    new-instance v4, Ltcj;

    .line 1575
    .line 1576
    const/16 v15, 0x8

    .line 1577
    .line 1578
    invoke-direct {v4, v15}, Ltcj;-><init>(I)V

    .line 1579
    .line 1580
    .line 1581
    invoke-interface {v3, v4}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 1582
    .line 1583
    .line 1584
    move-result-object v3

    .line 1585
    iget-object v4, v2, Ltil;->h:Ltip;

    .line 1586
    .line 1587
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1588
    .line 1589
    .line 1590
    new-instance v8, Ltmu;

    .line 1591
    .line 1592
    const/4 v15, 0x1

    .line 1593
    invoke-direct {v8, v4, v15}, Ltmu;-><init>(Ljava/lang/Object;I)V

    .line 1594
    .line 1595
    .line 1596
    invoke-interface {v3, v8}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 1597
    .line 1598
    .line 1599
    move-result-object v3

    .line 1600
    invoke-interface {v3, v14}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 1601
    .line 1602
    .line 1603
    move-result-object v3

    .line 1604
    check-cast v3, Ljava/lang/Iterable;

    .line 1605
    .line 1606
    invoke-virtual {v0}, Laawz;->O()V

    .line 1607
    .line 1608
    .line 1609
    iget-object v8, v0, Laawz;->b:Laaxe;

    .line 1610
    .line 1611
    check-cast v8, Lvjz;

    .line 1612
    .line 1613
    iget-object v9, v8, Lvjz;->e:Laaxu;

    .line 1614
    .line 1615
    invoke-interface {v9}, Laaxu;->c()Z

    .line 1616
    .line 1617
    .line 1618
    move-result v10

    .line 1619
    if-nez v10, :cond_19

    .line 1620
    .line 1621
    invoke-static {v9}, Laaxe;->E(Laaxu;)Laaxu;

    .line 1622
    .line 1623
    .line 1624
    move-result-object v9

    .line 1625
    iput-object v9, v8, Lvjz;->e:Laaxu;

    .line 1626
    .line 1627
    :cond_19
    iget-object v8, v8, Lvjz;->e:Laaxu;

    .line 1628
    .line 1629
    invoke-static {v3, v8}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 1630
    .line 1631
    .line 1632
    invoke-virtual {v1}, Laawz;->O()V

    .line 1633
    .line 1634
    .line 1635
    iget-object v3, v1, Laaxb;->b:Laaxe;

    .line 1636
    .line 1637
    check-cast v3, Lvke;

    .line 1638
    .line 1639
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 1640
    .line 1641
    .line 1642
    move-result-object v0

    .line 1643
    check-cast v0, Lvjz;

    .line 1644
    .line 1645
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1646
    .line 1647
    .line 1648
    iput-object v0, v3, Lvke;->h:Lvjz;

    .line 1649
    .line 1650
    iget v0, v3, Lvke;->b:I

    .line 1651
    .line 1652
    or-int/lit16 v0, v0, 0x80

    .line 1653
    .line 1654
    iput v0, v3, Lvke;->b:I

    .line 1655
    .line 1656
    sget-object v0, Lvkk;->a:Lvkk;

    .line 1657
    .line 1658
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 1659
    .line 1660
    .line 1661
    move-result-object v0

    .line 1662
    invoke-virtual {v0}, Laawz;->O()V

    .line 1663
    .line 1664
    .line 1665
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 1666
    .line 1667
    check-cast v3, Lvkk;

    .line 1668
    .line 1669
    iget v8, v3, Lvkk;->b:I

    .line 1670
    .line 1671
    const/4 v15, 0x1

    .line 1672
    or-int/2addr v8, v15

    .line 1673
    iput v8, v3, Lvkk;->b:I

    .line 1674
    .line 1675
    iput-boolean v15, v3, Lvkk;->c:Z

    .line 1676
    .line 1677
    invoke-static/range {v24 .. v24}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 1678
    .line 1679
    .line 1680
    move-result-object v3

    .line 1681
    new-instance v8, Ltcj;

    .line 1682
    .line 1683
    const/16 v11, 0x8

    .line 1684
    .line 1685
    invoke-direct {v8, v11}, Ltcj;-><init>(I)V

    .line 1686
    .line 1687
    .line 1688
    invoke-interface {v3, v8}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 1689
    .line 1690
    .line 1691
    move-result-object v3

    .line 1692
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1693
    .line 1694
    .line 1695
    new-instance v8, Ltmu;

    .line 1696
    .line 1697
    invoke-direct {v8, v4, v15}, Ltmu;-><init>(Ljava/lang/Object;I)V

    .line 1698
    .line 1699
    .line 1700
    invoke-interface {v3, v8}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 1701
    .line 1702
    .line 1703
    move-result-object v3

    .line 1704
    invoke-interface {v3, v14}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 1705
    .line 1706
    .line 1707
    move-result-object v3

    .line 1708
    check-cast v3, Ljava/lang/Iterable;

    .line 1709
    .line 1710
    invoke-virtual {v0}, Laawz;->O()V

    .line 1711
    .line 1712
    .line 1713
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 1714
    .line 1715
    check-cast v4, Lvkk;

    .line 1716
    .line 1717
    iget-object v8, v4, Lvkk;->d:Laaxu;

    .line 1718
    .line 1719
    invoke-interface {v8}, Laaxu;->c()Z

    .line 1720
    .line 1721
    .line 1722
    move-result v9

    .line 1723
    if-nez v9, :cond_1a

    .line 1724
    .line 1725
    invoke-static {v8}, Laaxe;->E(Laaxu;)Laaxu;

    .line 1726
    .line 1727
    .line 1728
    move-result-object v8

    .line 1729
    iput-object v8, v4, Lvkk;->d:Laaxu;

    .line 1730
    .line 1731
    :cond_1a
    iget-object v4, v4, Lvkk;->d:Laaxu;

    .line 1732
    .line 1733
    invoke-static {v3, v4}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 1734
    .line 1735
    .line 1736
    invoke-virtual {v1}, Laawz;->O()V

    .line 1737
    .line 1738
    .line 1739
    iget-object v3, v1, Laaxb;->b:Laaxe;

    .line 1740
    .line 1741
    check-cast v3, Lvke;

    .line 1742
    .line 1743
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 1744
    .line 1745
    .line 1746
    move-result-object v0

    .line 1747
    check-cast v0, Lvkk;

    .line 1748
    .line 1749
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1750
    .line 1751
    .line 1752
    iput-object v0, v3, Lvke;->g:Lvkk;

    .line 1753
    .line 1754
    iget v0, v3, Lvke;->b:I

    .line 1755
    .line 1756
    or-int/lit8 v0, v0, 0x40

    .line 1757
    .line 1758
    iput v0, v3, Lvke;->b:I

    .line 1759
    .line 1760
    :cond_1b
    sget-object v0, Lvkb;->a:Lvkb;

    .line 1761
    .line 1762
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 1763
    .line 1764
    .line 1765
    move-result-object v0

    .line 1766
    invoke-virtual {v0}, Laawz;->O()V

    .line 1767
    .line 1768
    .line 1769
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 1770
    .line 1771
    check-cast v3, Lvkb;

    .line 1772
    .line 1773
    const-string v4, "com.google.android.googlequicksearchbox/smartdictation"

    .line 1774
    .line 1775
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1776
    .line 1777
    .line 1778
    iget v8, v3, Lvkb;->b:I

    .line 1779
    .line 1780
    const/16 v18, 0x1

    .line 1781
    .line 1782
    or-int/lit8 v8, v8, 0x1

    .line 1783
    .line 1784
    iput v8, v3, Lvkb;->b:I

    .line 1785
    .line 1786
    iput-object v4, v3, Lvkb;->c:Ljava/lang/String;

    .line 1787
    .line 1788
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 1789
    .line 1790
    .line 1791
    move-result-object v0

    .line 1792
    check-cast v0, Lvkb;

    .line 1793
    .line 1794
    invoke-virtual/range {v28 .. v28}, Laawz;->O()V

    .line 1795
    .line 1796
    .line 1797
    move-object/from16 v3, v28

    .line 1798
    .line 1799
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 1800
    .line 1801
    check-cast v4, Lvkz;

    .line 1802
    .line 1803
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1804
    .line 1805
    .line 1806
    iput-object v0, v4, Lvkz;->c:Lvkb;

    .line 1807
    .line 1808
    iget v0, v4, Lvkz;->b:I

    .line 1809
    .line 1810
    or-int/lit8 v0, v0, 0x1

    .line 1811
    .line 1812
    iput v0, v4, Lvkz;->b:I

    .line 1813
    .line 1814
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 1815
    .line 1816
    .line 1817
    move-result-object v0

    .line 1818
    check-cast v0, Lvke;

    .line 1819
    .line 1820
    invoke-virtual {v3}, Laawz;->O()V

    .line 1821
    .line 1822
    .line 1823
    iget-object v1, v3, Laawz;->b:Laaxe;

    .line 1824
    .line 1825
    check-cast v1, Lvkz;

    .line 1826
    .line 1827
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1828
    .line 1829
    .line 1830
    iput-object v0, v1, Lvkz;->h:Lvke;

    .line 1831
    .line 1832
    iget v0, v1, Lvkz;->b:I

    .line 1833
    .line 1834
    or-int/lit8 v0, v0, 0x10

    .line 1835
    .line 1836
    iput v0, v1, Lvkz;->b:I

    .line 1837
    .line 1838
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 1839
    .line 1840
    .line 1841
    move-result-object v0

    .line 1842
    check-cast v0, Lvkz;

    .line 1843
    .line 1844
    invoke-virtual/range {v27 .. v27}, Laawz;->O()V

    .line 1845
    .line 1846
    .line 1847
    move-object/from16 v1, v27

    .line 1848
    .line 1849
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 1850
    .line 1851
    check-cast v3, Lvlc;

    .line 1852
    .line 1853
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1854
    .line 1855
    .line 1856
    iput-object v0, v3, Lvlc;->c:Ljava/lang/Object;

    .line 1857
    .line 1858
    const/4 v15, 0x1

    .line 1859
    iput v15, v3, Lvlc;->b:I

    .line 1860
    .line 1861
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 1862
    .line 1863
    .line 1864
    move-result-object v0

    .line 1865
    move-object v1, v0

    .line 1866
    check-cast v1, Lvlc;

    .line 1867
    .line 1868
    invoke-static {v7}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 1869
    .line 1870
    .line 1871
    move-result-object v16

    .line 1872
    sget-object v0, Lsnk;->S:Lomh;

    .line 1873
    .line 1874
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 1875
    .line 1876
    .line 1877
    move-result-object v0

    .line 1878
    check-cast v0, Ljava/lang/Boolean;

    .line 1879
    .line 1880
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1881
    .line 1882
    .line 1883
    move-result v3

    .line 1884
    const-wide/16 v7, 0x0

    .line 1885
    .line 1886
    const-wide/16 v9, -0x1

    .line 1887
    .line 1888
    if-eqz v3, :cond_1c

    .line 1889
    .line 1890
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 1891
    .line 1892
    const/16 v4, 0x1c

    .line 1893
    .line 1894
    if-lt v0, v4, :cond_1c

    .line 1895
    .line 1896
    :try_start_0
    iget-object v0, v2, Ltil;->f:Landroid/content/Context;

    .line 1897
    .line 1898
    invoke-virtual {v0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 1899
    .line 1900
    .line 1901
    move-result-object v0

    .line 1902
    const-string v4, "com.google.android.tts"
    :try_end_0
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_2

    .line 1903
    .line 1904
    const/4 v11, 0x0

    .line 1905
    :try_start_1
    invoke-virtual {v0, v4, v11}, Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    .line 1906
    .line 1907
    .line 1908
    move-result-object v0

    .line 1909
    invoke-static {v0}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageInfo;)J

    .line 1910
    .line 1911
    .line 1912
    move-result-wide v12
    :try_end_1
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0

    .line 1913
    cmp-long v0, v12, v7

    .line 1914
    .line 1915
    if-lez v0, :cond_1d

    .line 1916
    .line 1917
    move-wide v9, v12

    .line 1918
    goto :goto_b

    .line 1919
    :catch_0
    move-exception v0

    .line 1920
    goto :goto_a

    .line 1921
    :catch_1
    move-exception v0

    .line 1922
    goto :goto_a

    .line 1923
    :catch_2
    move-exception v0

    .line 1924
    goto :goto_9

    .line 1925
    :catch_3
    move-exception v0

    .line 1926
    :goto_9
    const/4 v11, 0x0

    .line 1927
    :goto_a
    move-object/from16 v33, v0

    .line 1928
    .line 1929
    sget-object v0, Ltil;->a:Lxhg;

    .line 1930
    .line 1931
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1932
    .line 1933
    .line 1934
    move-result-object v27

    .line 1935
    const/16 v31, 0x477

    .line 1936
    .line 1937
    const-string v32, "SbgAsrRunner.java"

    .line 1938
    .line 1939
    const-string v28, "Failed to get the SRSG version code [SD]"

    .line 1940
    .line 1941
    const-string v29, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 1942
    .line 1943
    const-string v30, "getSrsgVersionCode"

    .line 1944
    .line 1945
    invoke-static/range {v27 .. v33}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 1946
    .line 1947
    .line 1948
    goto :goto_b

    .line 1949
    :cond_1c
    const/4 v11, 0x0

    .line 1950
    :cond_1d
    :goto_b
    move-wide v13, v9

    .line 1951
    sget-object v0, Lsnk;->T:Lomh;

    .line 1952
    .line 1953
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 1954
    .line 1955
    .line 1956
    move-result-object v0

    .line 1957
    check-cast v0, Ljava/lang/Long;

    .line 1958
    .line 1959
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 1960
    .line 1961
    .line 1962
    move-result-wide v9

    .line 1963
    if-eqz v3, :cond_1e

    .line 1964
    .line 1965
    cmp-long v4, v9, v7

    .line 1966
    .line 1967
    if-lez v4, :cond_1e

    .line 1968
    .line 1969
    cmp-long v4, v13, v9

    .line 1970
    .line 1971
    if-ltz v4, :cond_1e

    .line 1972
    .line 1973
    move/from16 v18, v15

    .line 1974
    .line 1975
    goto :goto_c

    .line 1976
    :cond_1e
    move/from16 v18, v15

    .line 1977
    .line 1978
    move v15, v11

    .line 1979
    :goto_c
    if-eqz v3, :cond_1f

    .line 1980
    .line 1981
    sget-object v3, Ltil;->a:Lxhg;

    .line 1982
    .line 1983
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 1984
    .line 1985
    .line 1986
    move-result-object v3

    .line 1987
    check-cast v3, Lxhd;

    .line 1988
    .line 1989
    const-string v4, "createRecognizerReadySessionState"

    .line 1990
    .line 1991
    const/16 v7, 0x463

    .line 1992
    .line 1993
    invoke-interface {v3, v6, v4, v7, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1994
    .line 1995
    .line 1996
    move-result-object v3

    .line 1997
    check-cast v3, Lxhd;

    .line 1998
    .line 1999
    invoke-static {v13, v14}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 2000
    .line 2001
    .line 2002
    move-result-object v4

    .line 2003
    invoke-static {v15}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 2004
    .line 2005
    .line 2006
    move-result-object v5

    .line 2007
    const-string v7, "SRSG version code: %d, min version code: %d, wait for STATUS_RECOGNIZER_READY: %b [SD]"

    .line 2008
    .line 2009
    invoke-interface {v3, v7, v4, v0, v5}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 2010
    .line 2011
    .line 2012
    :cond_1f
    new-instance v12, Ltii;

    .line 2013
    .line 2014
    move/from16 v5, v18

    .line 2015
    .line 2016
    move-object/from16 v17, v23

    .line 2017
    .line 2018
    invoke-direct/range {v12 .. v17}, Ltii;-><init>(JZLwze;Lacjv;)V

    .line 2019
    .line 2020
    .line 2021
    move-object v3, v12

    .line 2022
    iput-object v3, v2, Ltil;->y:Ltii;

    .line 2023
    .line 2024
    :try_start_2
    invoke-static {}, Landroid/os/ParcelFileDescriptor;->createPipe()[Landroid/os/ParcelFileDescriptor;

    .line 2025
    .line 2026
    .line 2027
    move-result-object v0

    .line 2028
    iget-object v4, v2, Ltil;->D:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2029
    .line 2030
    new-instance v7, Landroid/os/ParcelFileDescriptor$AutoCloseOutputStream;

    .line 2031
    .line 2032
    aget-object v8, v0, v5

    .line 2033
    .line 2034
    invoke-direct {v7, v8}, Landroid/os/ParcelFileDescriptor$AutoCloseOutputStream;-><init>(Landroid/os/ParcelFileDescriptor;)V

    .line 2035
    .line 2036
    .line 2037
    invoke-virtual {v7}, Landroid/os/ParcelFileDescriptor$AutoCloseOutputStream;->getChannel()Ljava/nio/channels/FileChannel;

    .line 2038
    .line 2039
    .line 2040
    move-result-object v7

    .line 2041
    aget-object v0, v0, v11

    .line 2042
    .line 2043
    new-instance v8, Lwrl;

    .line 2044
    .line 2045
    invoke-direct {v8, v7, v0}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 2046
    .line 2047
    .line 2048
    invoke-virtual {v4, v8}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_4

    .line 2049
    .line 2050
    .line 2051
    move-object v4, v6

    .line 2052
    move-object/from16 v11, v22

    .line 2053
    .line 2054
    goto :goto_d

    .line 2055
    :catch_4
    move-exception v0

    .line 2056
    move-object v12, v0

    .line 2057
    sget-object v0, Ltil;->a:Lxhg;

    .line 2058
    .line 2059
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 2060
    .line 2061
    .line 2062
    move-result-object v0

    .line 2063
    const-string v9, "startAsrSession"

    .line 2064
    .line 2065
    const/16 v10, 0x1f1

    .line 2066
    .line 2067
    const-string v7, "Failed to create audio pipe [SD]"

    .line 2068
    .line 2069
    const-string v8, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 2070
    .line 2071
    move-object v4, v6

    .line 2072
    move-object/from16 v11, v22

    .line 2073
    .line 2074
    move-object v6, v0

    .line 2075
    invoke-static/range {v6 .. v12}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 2076
    .line 2077
    .line 2078
    :goto_d
    iget-object v0, v2, Ltil;->D:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2079
    .line 2080
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 2081
    .line 2082
    .line 2083
    move-result-object v0

    .line 2084
    check-cast v0, Lwrl;

    .line 2085
    .line 2086
    if-eqz v0, :cond_24

    .line 2087
    .line 2088
    new-instance v6, Ltik;

    .line 2089
    .line 2090
    invoke-direct {v6, v2, v3}, Ltik;-><init>(Ltil;Ltii;)V

    .line 2091
    .line 2092
    .line 2093
    iget-object v3, v2, Ltil;->g:Lvkh;

    .line 2094
    .line 2095
    iget-object v0, v0, Lwrl;->b:Ljava/lang/Object;

    .line 2096
    .line 2097
    sget-object v7, Lvkj;->a:Lywl;

    .line 2098
    .line 2099
    check-cast v0, Landroid/os/ParcelFileDescriptor;

    .line 2100
    .line 2101
    invoke-static {v3, v7, v0}, Lyxc;->e(Lacrs;Lywl;Landroid/os/Parcelable;)Lacrs;

    .line 2102
    .line 2103
    .line 2104
    move-result-object v0

    .line 2105
    move-object v3, v0

    .line 2106
    check-cast v3, Lvkh;

    .line 2107
    .line 2108
    invoke-virtual {v2}, Ltil;->f()Z

    .line 2109
    .line 2110
    .line 2111
    move-result v0

    .line 2112
    if-eqz v0, :cond_23

    .line 2113
    .line 2114
    iget-object v0, v2, Ltil;->N:Lvon;

    .line 2115
    .line 2116
    invoke-virtual {v0}, Lvon;->g()Z

    .line 2117
    .line 2118
    .line 2119
    move-result v0

    .line 2120
    if-eqz v0, :cond_23

    .line 2121
    .line 2122
    sget-object v0, Lsnk;->t:Lomh;

    .line 2123
    .line 2124
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 2125
    .line 2126
    .line 2127
    move-result-object v0

    .line 2128
    check-cast v0, Ljava/lang/Boolean;

    .line 2129
    .line 2130
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 2131
    .line 2132
    .line 2133
    move-result v0

    .line 2134
    const-string v12, "SbgAsrRunner.java"

    .line 2135
    .line 2136
    if-nez v0, :cond_20

    .line 2137
    .line 2138
    sget-object v0, Ltil;->a:Lxhg;

    .line 2139
    .line 2140
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 2141
    .line 2142
    .line 2143
    move-result-object v0

    .line 2144
    check-cast v0, Lxhd;

    .line 2145
    .line 2146
    const-string v5, "maybeWithNamCacheConfigs"

    .line 2147
    .line 2148
    const/16 v7, 0x219

    .line 2149
    .line 2150
    invoke-interface {v0, v4, v5, v7, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 2151
    .line 2152
    .line 2153
    move-result-object v0

    .line 2154
    check-cast v0, Lxhd;

    .line 2155
    .line 2156
    const-string v4, "NAM cache file manager is disabled [SD]"

    .line 2157
    .line 2158
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 2159
    .line 2160
    .line 2161
    goto :goto_e

    .line 2162
    :cond_20
    :try_start_3
    sget-object v0, Lvkj;->b:Lywl;

    .line 2163
    .line 2164
    iget-object v4, v2, Ltil;->f:Landroid/content/Context;

    .line 2165
    .line 2166
    invoke-static {v4}, Lsnz;->a(Landroid/content/Context;)Z

    .line 2167
    .line 2168
    .line 2169
    invoke-static {v4}, Lsnz;->a(Landroid/content/Context;)Z

    .line 2170
    .line 2171
    .line 2172
    move-result v7

    .line 2173
    const-string v8, "sd_ag_nam_cache_work"

    .line 2174
    .line 2175
    const-string v9, "sd_ag_nam_cache_nonwork"

    .line 2176
    .line 2177
    if-eq v5, v7, :cond_21

    .line 2178
    .line 2179
    move-object v8, v9

    .line 2180
    :cond_21
    new-instance v5, Ljava/io/File;

    .line 2181
    .line 2182
    invoke-virtual {v4}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 2183
    .line 2184
    .line 2185
    move-result-object v4

    .line 2186
    const-string v7, ".dat"

    .line 2187
    .line 2188
    invoke-virtual {v8, v7}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 2189
    .line 2190
    .line 2191
    move-result-object v7

    .line 2192
    invoke-direct {v5, v4, v7}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 2193
    .line 2194
    .line 2195
    invoke-virtual {v5}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 2196
    .line 2197
    .line 2198
    invoke-virtual {v5}, Ljava/io/File;->exists()Z

    .line 2199
    .line 2200
    .line 2201
    move-result v4

    .line 2202
    if-nez v4, :cond_22

    .line 2203
    .line 2204
    invoke-virtual {v5}, Ljava/io/File;->createNewFile()Z

    .line 2205
    .line 2206
    .line 2207
    move-result v4

    .line 2208
    if-nez v4, :cond_22

    .line 2209
    .line 2210
    new-instance v0, Ljava/io/IOException;

    .line 2211
    .line 2212
    invoke-virtual {v5}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 2213
    .line 2214
    .line 2215
    move-result-object v4

    .line 2216
    const-string v5, "Failed to create NAM cache file: "

    .line 2217
    .line 2218
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 2219
    .line 2220
    .line 2221
    move-result-object v4

    .line 2222
    invoke-virtual {v5, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 2223
    .line 2224
    .line 2225
    move-result-object v4

    .line 2226
    invoke-direct {v0, v4}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 2227
    .line 2228
    .line 2229
    throw v0

    .line 2230
    :cond_22
    const/high16 v4, 0x30000000

    .line 2231
    .line 2232
    invoke-static {v5, v4}, Landroid/os/ParcelFileDescriptor;->open(Ljava/io/File;I)Landroid/os/ParcelFileDescriptor;

    .line 2233
    .line 2234
    .line 2235
    move-result-object v4

    .line 2236
    invoke-static {v3, v0, v4}, Lyxc;->e(Lacrs;Lywl;Landroid/os/Parcelable;)Lacrs;

    .line 2237
    .line 2238
    .line 2239
    move-result-object v0

    .line 2240
    check-cast v0, Lvkh;
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_5

    .line 2241
    .line 2242
    move-object v3, v0

    .line 2243
    goto :goto_e

    .line 2244
    :catch_5
    move-exception v0

    .line 2245
    move-object v13, v0

    .line 2246
    sget-object v0, Ltil;->a:Lxhg;

    .line 2247
    .line 2248
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 2249
    .line 2250
    .line 2251
    move-result-object v7

    .line 2252
    const-string v10, "maybeWithNamCacheConfigs"

    .line 2253
    .line 2254
    const/16 v11, 0x222

    .line 2255
    .line 2256
    const-string v8, "Failed to create NAM cache file. NAM may still work but the performance may be degraded. [SD]"

    .line 2257
    .line 2258
    const-string v9, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 2259
    .line 2260
    invoke-static/range {v7 .. v13}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 2261
    .line 2262
    .line 2263
    :cond_23
    :goto_e
    invoke-virtual {v3, v6}, Lvkh;->b(Lacsc;)Lacsc;

    .line 2264
    .line 2265
    .line 2266
    move-result-object v0

    .line 2267
    iget-object v3, v2, Ltil;->E:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2268
    .line 2269
    invoke-virtual {v3, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 2270
    .line 2271
    .line 2272
    invoke-interface {v0, v1}, Lacsc;->c(Ljava/lang/Object;)V

    .line 2273
    .line 2274
    .line 2275
    iget-object v0, v2, Ltil;->z:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2276
    .line 2277
    sget-object v1, Ltij;->b:Ltij;

    .line 2278
    .line 2279
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 2280
    .line 2281
    .line 2282
    goto :goto_f

    .line 2283
    :cond_24
    sget-object v0, Ltil;->a:Lxhg;

    .line 2284
    .line 2285
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 2286
    .line 2287
    .line 2288
    move-result-object v0

    .line 2289
    check-cast v0, Lxhd;

    .line 2290
    .line 2291
    const/16 v1, 0x204

    .line 2292
    .line 2293
    move-object/from16 v2, v26

    .line 2294
    .line 2295
    invoke-interface {v0, v4, v2, v1, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 2296
    .line 2297
    .line 2298
    move-result-object v0

    .line 2299
    check-cast v0, Lxhd;

    .line 2300
    .line 2301
    const-string v1, "Audio pipe not created, skipping [SD]"

    .line 2302
    .line 2303
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 2304
    .line 2305
    .line 2306
    :goto_f
    sget-object v0, Lybx;->a:Lycb;

    .line 2307
    .line 2308
    return-object v0
.end method
