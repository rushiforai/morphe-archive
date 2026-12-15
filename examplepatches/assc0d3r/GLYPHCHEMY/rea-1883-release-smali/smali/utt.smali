.class public final Lutt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lutm;


# instance fields
.field public final a:Lwrk;

.field public final b:Lmph;

.field public final c:Lactd;

.field public final d:Lactd;

.field public final e:Lactd;

.field public final f:Lactd;

.field public final g:Lutk;

.field private final h:Lactd;

.field private final i:Lactd;

.field private final j:Lactd;

.field private final k:Lactd;

.field private final l:Lactd;


# direct methods
.method public constructor <init>(Lutk;Lwrk;Lmph;Lactd;Lactd;Lactd;Lactd;Lactd;Lactd;Lactd;Lactd;Lactd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lutt;->g:Lutk;

    .line 5
    .line 6
    iput-object p2, p0, Lutt;->a:Lwrk;

    .line 7
    .line 8
    iput-object p3, p0, Lutt;->b:Lmph;

    .line 9
    .line 10
    iput-object p4, p0, Lutt;->c:Lactd;

    .line 11
    .line 12
    iput-object p5, p0, Lutt;->d:Lactd;

    .line 13
    .line 14
    iput-object p6, p0, Lutt;->e:Lactd;

    .line 15
    .line 16
    iput-object p7, p0, Lutt;->f:Lactd;

    .line 17
    .line 18
    iput-object p8, p0, Lutt;->h:Lactd;

    .line 19
    .line 20
    iput-object p9, p0, Lutt;->i:Lactd;

    .line 21
    .line 22
    iput-object p10, p0, Lutt;->j:Lactd;

    .line 23
    .line 24
    iput-object p11, p0, Lutt;->k:Lactd;

    .line 25
    .line 26
    iput-object p12, p0, Lutt;->l:Lactd;

    .line 27
    .line 28
    return-void
.end method


# virtual methods
.method public final a(Lutd;Laawz;)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 6
    .line 7
    check-cast v2, Ladoz;

    .line 8
    .line 9
    iget v2, v2, Ladoz;->b:I

    .line 10
    .line 11
    and-int/lit16 v2, v2, 0x200

    .line 12
    .line 13
    if-eqz v2, :cond_10

    .line 14
    .line 15
    iget-object v2, v0, Lutt;->h:Lactd;

    .line 16
    .line 17
    invoke-interface {v2}, Lactd;->get()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    check-cast v2, Ljava/lang/Boolean;

    .line 22
    .line 23
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    if-eqz v2, :cond_10

    .line 28
    .line 29
    move-object/from16 v2, p1

    .line 30
    .line 31
    iget-object v2, v2, Lutd;->e:Laaxu;

    .line 32
    .line 33
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 38
    .line 39
    .line 40
    move-result v3

    .line 41
    if-eqz v3, :cond_10

    .line 42
    .line 43
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v3

    .line 47
    check-cast v3, Lusz;

    .line 48
    .line 49
    iget v4, v3, Lusz;->b:I

    .line 50
    .line 51
    const/4 v5, 0x3

    .line 52
    if-ne v4, v5, :cond_f

    .line 53
    .line 54
    if-ne v4, v5, :cond_0

    .line 55
    .line 56
    iget-object v3, v3, Lusz;->c:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast v3, Lutb;

    .line 59
    .line 60
    goto :goto_1

    .line 61
    :cond_0
    sget-object v3, Lutb;->a:Lutb;

    .line 62
    .line 63
    :goto_1
    iget-object v4, v0, Lutt;->j:Lactd;

    .line 64
    .line 65
    iget-object v6, v3, Lutb;->c:Laaxu;

    .line 66
    .line 67
    invoke-interface {v4}, Lactd;->get()Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v7

    .line 71
    check-cast v7, Ljava/lang/Long;

    .line 72
    .line 73
    invoke-virtual {v7}, Ljava/lang/Long;->longValue()J

    .line 74
    .line 75
    .line 76
    move-result-wide v7

    .line 77
    const-wide/16 v9, 0x0

    .line 78
    .line 79
    cmp-long v7, v7, v9

    .line 80
    .line 81
    if-ltz v7, :cond_2

    .line 82
    .line 83
    iget-object v7, v1, Laawz;->b:Laaxe;

    .line 84
    .line 85
    check-cast v7, Ladoz;

    .line 86
    .line 87
    iget-wide v7, v7, Ladoz;->g:J

    .line 88
    .line 89
    invoke-static {v7, v8}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 90
    .line 91
    .line 92
    move-result-object v7

    .line 93
    invoke-interface {v4}, Lactd;->get()Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object v4

    .line 97
    check-cast v4, Ljava/lang/Long;

    .line 98
    .line 99
    invoke-virtual {v4}, Ljava/lang/Long;->longValue()J

    .line 100
    .line 101
    .line 102
    move-result-wide v11

    .line 103
    invoke-virtual {v7, v11, v12}, Lj$/time/Instant;->minusSeconds(J)Lj$/time/Instant;

    .line 104
    .line 105
    .line 106
    move-result-object v4

    .line 107
    iget-object v7, v3, Lutb;->d:Laazg;

    .line 108
    .line 109
    if-nez v7, :cond_1

    .line 110
    .line 111
    sget-object v7, Laazg;->a:Laazg;

    .line 112
    .line 113
    :cond_1
    invoke-static {v7}, Laatr;->i(Laazg;)Lj$/time/Instant;

    .line 114
    .line 115
    .line 116
    move-result-object v7

    .line 117
    invoke-virtual {v7, v4}, Lj$/time/Instant;->isBefore(Lj$/time/Instant;)Z

    .line 118
    .line 119
    .line 120
    move-result v4

    .line 121
    if-nez v4, :cond_f

    .line 122
    .line 123
    :cond_2
    iget-object v4, v0, Lutt;->i:Lactd;

    .line 124
    .line 125
    invoke-interface {v4}, Lactd;->get()Ljava/lang/Object;

    .line 126
    .line 127
    .line 128
    move-result-object v7

    .line 129
    check-cast v7, Ljava/lang/Long;

    .line 130
    .line 131
    invoke-virtual {v7}, Ljava/lang/Long;->longValue()J

    .line 132
    .line 133
    .line 134
    move-result-wide v7

    .line 135
    cmp-long v7, v7, v9

    .line 136
    .line 137
    if-ltz v7, :cond_3

    .line 138
    .line 139
    iget-object v7, v1, Laawz;->b:Laaxe;

    .line 140
    .line 141
    check-cast v7, Ladoz;

    .line 142
    .line 143
    iget-wide v7, v7, Ladoz;->g:J

    .line 144
    .line 145
    invoke-static {v7, v8}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 146
    .line 147
    .line 148
    move-result-object v7

    .line 149
    invoke-interface {v4}, Lactd;->get()Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object v4

    .line 153
    check-cast v4, Ljava/lang/Long;

    .line 154
    .line 155
    invoke-virtual {v4}, Ljava/lang/Long;->longValue()J

    .line 156
    .line 157
    .line 158
    move-result-wide v8

    .line 159
    invoke-virtual {v7, v8, v9}, Lj$/time/Instant;->minusSeconds(J)Lj$/time/Instant;

    .line 160
    .line 161
    .line 162
    move-result-object v4

    .line 163
    invoke-static {v6}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 164
    .line 165
    .line 166
    move-result-object v6

    .line 167
    new-instance v7, Ltmu;

    .line 168
    .line 169
    const/4 v8, 0x4

    .line 170
    invoke-direct {v7, v4, v8}, Ltmu;-><init>(Ljava/lang/Object;I)V

    .line 171
    .line 172
    .line 173
    invoke-interface {v6, v7}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 174
    .line 175
    .line 176
    move-result-object v4

    .line 177
    sget-object v6, Lwwd;->a:Lj$/util/stream/Collector;

    .line 178
    .line 179
    invoke-interface {v4, v6}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 180
    .line 181
    .line 182
    move-result-object v4

    .line 183
    move-object v6, v4

    .line 184
    check-cast v6, Ljava/util/List;

    .line 185
    .line 186
    :cond_3
    iget-object v4, v0, Lutt;->k:Lactd;

    .line 187
    .line 188
    invoke-interface {v4}, Lactd;->get()Ljava/lang/Object;

    .line 189
    .line 190
    .line 191
    move-result-object v4

    .line 192
    check-cast v4, Ljava/lang/Long;

    .line 193
    .line 194
    invoke-virtual {v4}, Ljava/lang/Long;->longValue()J

    .line 195
    .line 196
    .line 197
    move-result-wide v7

    .line 198
    iget-object v4, v0, Lutt;->l:Lactd;

    .line 199
    .line 200
    invoke-interface {v4}, Lactd;->get()Ljava/lang/Object;

    .line 201
    .line 202
    .line 203
    move-result-object v4

    .line 204
    check-cast v4, Ljava/lang/Long;

    .line 205
    .line 206
    invoke-virtual {v4}, Ljava/lang/Long;->longValue()J

    .line 207
    .line 208
    .line 209
    move-result-wide v9

    .line 210
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 211
    .line 212
    .line 213
    move-result-object v4

    .line 214
    const/4 v11, 0x0

    .line 215
    move v12, v11

    .line 216
    move v13, v12

    .line 217
    :goto_2
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 218
    .line 219
    .line 220
    move-result v14

    .line 221
    const/4 v15, 0x1

    .line 222
    if-eqz v14, :cond_6

    .line 223
    .line 224
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 225
    .line 226
    .line 227
    move-result-object v14

    .line 228
    check-cast v14, Ladrh;

    .line 229
    .line 230
    iget v14, v14, Ladrh;->c:I

    .line 231
    .line 232
    if-ne v14, v15, :cond_4

    .line 233
    .line 234
    move/from16 v16, v15

    .line 235
    .line 236
    goto :goto_3

    .line 237
    :cond_4
    move/from16 v16, v11

    .line 238
    .line 239
    :goto_3
    or-int v12, v12, v16

    .line 240
    .line 241
    if-eq v14, v5, :cond_5

    .line 242
    .line 243
    move v15, v11

    .line 244
    :cond_5
    or-int/2addr v13, v15

    .line 245
    goto :goto_2

    .line 246
    :cond_6
    const-string v4, "filterTraceContexts"

    .line 247
    .line 248
    const-string v11, "com/google/android/libraries/performance/primes/flightrecorder/datasources/trace/TraceFilter"

    .line 249
    .line 250
    const-string v14, "TraceFilter.java"

    .line 251
    .line 252
    if-eqz v12, :cond_8

    .line 253
    .line 254
    if-eqz v13, :cond_7

    .line 255
    .line 256
    sget-object v6, Lusp;->a:Lxhg;

    .line 257
    .line 258
    invoke-virtual {v6}, Lxgw;->d()Lxhu;

    .line 259
    .line 260
    .line 261
    move-result-object v6

    .line 262
    check-cast v6, Lxhd;

    .line 263
    .line 264
    const/16 v7, 0x3d

    .line 265
    .line 266
    invoke-interface {v6, v11, v4, v7, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 267
    .line 268
    .line 269
    move-result-object v4

    .line 270
    check-cast v4, Lxhd;

    .line 271
    .line 272
    const-string v6, "TraceContext list contains both Trace and TraceRecord"

    .line 273
    .line 274
    invoke-interface {v4, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 275
    .line 276
    .line 277
    sget-object v4, Lxed;->a:Lwyx;

    .line 278
    .line 279
    goto :goto_4

    .line 280
    :cond_7
    invoke-static {v6}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 281
    .line 282
    .line 283
    move-result-object v4

    .line 284
    new-instance v6, Ltcj;

    .line 285
    .line 286
    const/16 v11, 0x14

    .line 287
    .line 288
    invoke-direct {v6, v11}, Ltcj;-><init>(I)V

    .line 289
    .line 290
    .line 291
    invoke-interface {v4, v6}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 292
    .line 293
    .line 294
    move-result-object v4

    .line 295
    sget-object v6, Lwwd;->a:Lj$/util/stream/Collector;

    .line 296
    .line 297
    invoke-interface {v4, v6}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 298
    .line 299
    .line 300
    move-result-object v4

    .line 301
    check-cast v4, Ljava/util/List;

    .line 302
    .line 303
    invoke-static {v4, v7, v8, v9, v10}, Lvae;->a(Ljava/util/List;JJ)Lwyx;

    .line 304
    .line 305
    .line 306
    move-result-object v4

    .line 307
    goto :goto_4

    .line 308
    :cond_8
    if-eqz v13, :cond_9

    .line 309
    .line 310
    invoke-static {v6}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 311
    .line 312
    .line 313
    move-result-object v4

    .line 314
    new-instance v6, Ltcj;

    .line 315
    .line 316
    const/16 v11, 0x12

    .line 317
    .line 318
    invoke-direct {v6, v11}, Ltcj;-><init>(I)V

    .line 319
    .line 320
    .line 321
    invoke-interface {v4, v6}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 322
    .line 323
    .line 324
    move-result-object v4

    .line 325
    sget-object v6, Lwwd;->a:Lj$/util/stream/Collector;

    .line 326
    .line 327
    invoke-interface {v4, v6}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 328
    .line 329
    .line 330
    move-result-object v4

    .line 331
    check-cast v4, Ljava/util/List;

    .line 332
    .line 333
    invoke-static {v4, v7, v8, v9, v10}, Lvae;->a(Ljava/util/List;JJ)Lwyx;

    .line 334
    .line 335
    .line 336
    move-result-object v4

    .line 337
    goto :goto_4

    .line 338
    :cond_9
    sget-object v6, Lusp;->a:Lxhg;

    .line 339
    .line 340
    invoke-virtual {v6}, Lxgw;->d()Lxhu;

    .line 341
    .line 342
    .line 343
    move-result-object v6

    .line 344
    check-cast v6, Lxhd;

    .line 345
    .line 346
    const/16 v7, 0x48

    .line 347
    .line 348
    invoke-interface {v6, v11, v4, v7, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 349
    .line 350
    .line 351
    move-result-object v4

    .line 352
    check-cast v4, Lxhd;

    .line 353
    .line 354
    const-string v6, "TraceContext list contains neither Trace nor TraceRecord"

    .line 355
    .line 356
    invoke-interface {v4, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 357
    .line 358
    .line 359
    sget-object v4, Lxed;->a:Lwyx;

    .line 360
    .line 361
    :goto_4
    invoke-virtual {v4}, Lwyx;->isEmpty()Z

    .line 362
    .line 363
    .line 364
    move-result v6

    .line 365
    if-nez v6, :cond_f

    .line 366
    .line 367
    sget-object v6, Ladri;->a:Ladri;

    .line 368
    .line 369
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 370
    .line 371
    .line 372
    move-result-object v6

    .line 373
    invoke-virtual {v6}, Laawz;->O()V

    .line 374
    .line 375
    .line 376
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 377
    .line 378
    check-cast v7, Ladri;

    .line 379
    .line 380
    iget-object v8, v7, Ladri;->c:Laaxu;

    .line 381
    .line 382
    invoke-interface {v8}, Laaxu;->c()Z

    .line 383
    .line 384
    .line 385
    move-result v9

    .line 386
    if-nez v9, :cond_a

    .line 387
    .line 388
    invoke-static {v8}, Laaxe;->E(Laaxu;)Laaxu;

    .line 389
    .line 390
    .line 391
    move-result-object v8

    .line 392
    iput-object v8, v7, Ladri;->c:Laaxu;

    .line 393
    .line 394
    :cond_a
    iget-object v7, v7, Ladri;->c:Laaxu;

    .line 395
    .line 396
    invoke-static {v4, v7}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 397
    .line 398
    .line 399
    iget-object v4, v3, Lutb;->d:Laazg;

    .line 400
    .line 401
    if-nez v4, :cond_b

    .line 402
    .line 403
    sget-object v4, Laazg;->a:Laazg;

    .line 404
    .line 405
    :cond_b
    invoke-virtual {v6}, Laawz;->O()V

    .line 406
    .line 407
    .line 408
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 409
    .line 410
    check-cast v7, Ladri;

    .line 411
    .line 412
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 413
    .line 414
    .line 415
    iput-object v4, v7, Ladri;->d:Laazg;

    .line 416
    .line 417
    iget v4, v7, Ladri;->b:I

    .line 418
    .line 419
    or-int/2addr v4, v15

    .line 420
    iput v4, v7, Ladri;->b:I

    .line 421
    .line 422
    iget v3, v3, Lutb;->e:I

    .line 423
    .line 424
    invoke-static {v3}, La;->at(I)I

    .line 425
    .line 426
    .line 427
    move-result v3

    .line 428
    if-nez v3, :cond_c

    .line 429
    .line 430
    move v3, v15

    .line 431
    :cond_c
    add-int/lit8 v3, v3, -0x1

    .line 432
    .line 433
    const/4 v4, 0x2

    .line 434
    if-eqz v3, :cond_d

    .line 435
    .line 436
    if-ne v3, v15, :cond_e

    .line 437
    .line 438
    move v5, v4

    .line 439
    goto :goto_5

    .line 440
    :cond_d
    move v5, v15

    .line 441
    :cond_e
    :goto_5
    invoke-virtual {v6}, Laawz;->O()V

    .line 442
    .line 443
    .line 444
    iget-object v3, v6, Laawz;->b:Laaxe;

    .line 445
    .line 446
    check-cast v3, Ladri;

    .line 447
    .line 448
    add-int/lit8 v5, v5, -0x1

    .line 449
    .line 450
    iput v5, v3, Ladri;->e:I

    .line 451
    .line 452
    iget v5, v3, Ladri;->b:I

    .line 453
    .line 454
    or-int/2addr v5, v4

    .line 455
    iput v5, v3, Ladri;->b:I

    .line 456
    .line 457
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 458
    .line 459
    .line 460
    move-result-object v3

    .line 461
    check-cast v3, Ladri;

    .line 462
    .line 463
    invoke-virtual {v1}, Laawz;->O()V

    .line 464
    .line 465
    .line 466
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 467
    .line 468
    check-cast v4, Ladoz;

    .line 469
    .line 470
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 471
    .line 472
    .line 473
    iput-object v3, v4, Ladoz;->n:Ladri;

    .line 474
    .line 475
    iget v3, v4, Ladoz;->b:I

    .line 476
    .line 477
    or-int/lit16 v3, v3, 0x800

    .line 478
    .line 479
    iput v3, v4, Ladoz;->b:I

    .line 480
    .line 481
    :cond_f
    goto/16 :goto_0

    .line 482
    .line 483
    :cond_10
    return-void
.end method
