.class final Ladmq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladhe;


# instance fields
.field final synthetic a:Ladmt;


# direct methods
.method public constructor <init>(Ladmt;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ladmq;->a:Ladmt;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;
    .locals 13

    .line 1
    check-cast p1, Labhg;

    .line 2
    .line 3
    iget v0, p1, Labhg;->b:I

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    and-int/2addr v0, v1

    .line 7
    iget-object p0, p0, Ladmq;->a:Ladmt;

    .line 8
    .line 9
    iget-object v2, p0, Ladmt;->g:Lactb;

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iget-object v0, v2, Lactb;->f:Laawz;

    .line 14
    .line 15
    iget v3, p1, Labhg;->e:I

    .line 16
    .line 17
    invoke-virtual {v0}, Laawz;->O()V

    .line 18
    .line 19
    .line 20
    iget-object v0, v0, Laawz;->b:Laaxe;

    .line 21
    .line 22
    check-cast v0, Labhg;

    .line 23
    .line 24
    iget v4, v0, Labhg;->b:I

    .line 25
    .line 26
    or-int/2addr v4, v1

    .line 27
    iput v4, v0, Labhg;->b:I

    .line 28
    .line 29
    iput v3, v0, Labhg;->e:I

    .line 30
    .line 31
    :cond_0
    iget v0, p1, Labhg;->c:I

    .line 32
    .line 33
    const/4 v3, 0x3

    .line 34
    if-ne v0, v3, :cond_12

    .line 35
    .line 36
    if-ne v0, v3, :cond_1

    .line 37
    .line 38
    iget-object p1, p1, Labhg;->d:Ljava/lang/Object;

    .line 39
    .line 40
    check-cast p1, Labhb;

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_1
    sget-object p1, Labhb;->a:Labhb;

    .line 44
    .line 45
    :goto_0
    iget v0, p1, Labhb;->b:I

    .line 46
    .line 47
    and-int/lit8 v0, v0, 0x4

    .line 48
    .line 49
    if-eqz v0, :cond_3

    .line 50
    .line 51
    iget-object v0, v2, Lactb;->g:Laawz;

    .line 52
    .line 53
    iget-object v3, p1, Labhb;->d:Labha;

    .line 54
    .line 55
    if-nez v3, :cond_2

    .line 56
    .line 57
    sget-object v3, Labha;->a:Labha;

    .line 58
    .line 59
    :cond_2
    invoke-virtual {v0}, Laawz;->O()V

    .line 60
    .line 61
    .line 62
    iget-object v0, v0, Laawz;->b:Laaxe;

    .line 63
    .line 64
    check-cast v0, Labhb;

    .line 65
    .line 66
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    iput-object v3, v0, Labhb;->d:Labha;

    .line 70
    .line 71
    iget v3, v0, Labhb;->b:I

    .line 72
    .line 73
    or-int/lit8 v3, v3, 0x4

    .line 74
    .line 75
    iput v3, v0, Labhb;->b:I

    .line 76
    .line 77
    :cond_3
    new-instance v0, Ljava/lang/StringBuilder;

    .line 78
    .line 79
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 80
    .line 81
    .line 82
    iget-object p1, p1, Labhb;->c:Laaxu;

    .line 83
    .line 84
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 89
    .line 90
    .line 91
    move-result v3

    .line 92
    if-eqz v3, :cond_11

    .line 93
    .line 94
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v3

    .line 98
    check-cast v3, Labgp;

    .line 99
    .line 100
    iget v4, v3, Labgp;->c:I

    .line 101
    .line 102
    iget-object v5, v2, Lactb;->b:Ljava/util/Map;

    .line 103
    .line 104
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 105
    .line 106
    .line 107
    move-result-object v6

    .line 108
    new-instance v7, Lnve;

    .line 109
    .line 110
    const/16 v8, 0xf

    .line 111
    .line 112
    invoke-direct {v7, v8}, Lnve;-><init>(I)V

    .line 113
    .line 114
    .line 115
    invoke-static {v5, v6, v7}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object v5

    .line 119
    check-cast v5, Laawz;

    .line 120
    .line 121
    iget-object v7, v2, Lactb;->c:Ljava/util/Map;

    .line 122
    .line 123
    new-instance v8, Lnve;

    .line 124
    .line 125
    const/16 v9, 0x10

    .line 126
    .line 127
    invoke-direct {v8, v9}, Lnve;-><init>(I)V

    .line 128
    .line 129
    .line 130
    invoke-static {v7, v6, v8}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object v6

    .line 134
    check-cast v6, Ljava/lang/StringBuilder;

    .line 135
    .line 136
    iget v7, v3, Labgp;->b:I

    .line 137
    .line 138
    const/4 v8, 0x2

    .line 139
    and-int/2addr v7, v8

    .line 140
    if-eqz v7, :cond_b

    .line 141
    .line 142
    iget-object v7, v3, Labgp;->d:Labgs;

    .line 143
    .line 144
    if-nez v7, :cond_4

    .line 145
    .line 146
    sget-object v7, Labgs;->a:Labgs;

    .line 147
    .line 148
    :cond_4
    iget v7, v7, Labgs;->b:I

    .line 149
    .line 150
    and-int/2addr v7, v1

    .line 151
    if-eqz v7, :cond_7

    .line 152
    .line 153
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 154
    .line 155
    check-cast v7, Labgp;

    .line 156
    .line 157
    iget-object v7, v7, Labgp;->d:Labgs;

    .line 158
    .line 159
    if-nez v7, :cond_5

    .line 160
    .line 161
    sget-object v7, Labgs;->a:Labgs;

    .line 162
    .line 163
    :cond_5
    invoke-virtual {v7}, Laaxe;->q()Laawz;

    .line 164
    .line 165
    .line 166
    move-result-object v7

    .line 167
    iget-object v10, v3, Labgp;->d:Labgs;

    .line 168
    .line 169
    if-nez v10, :cond_6

    .line 170
    .line 171
    sget-object v10, Labgs;->a:Labgs;

    .line 172
    .line 173
    :cond_6
    iget-object v10, v10, Labgs;->c:Ljava/lang/String;

    .line 174
    .line 175
    invoke-virtual {v7}, Laawz;->O()V

    .line 176
    .line 177
    .line 178
    iget-object v11, v7, Laawz;->b:Laaxe;

    .line 179
    .line 180
    check-cast v11, Labgs;

    .line 181
    .line 182
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 183
    .line 184
    .line 185
    iget v12, v11, Labgs;->b:I

    .line 186
    .line 187
    or-int/2addr v12, v1

    .line 188
    iput v12, v11, Labgs;->b:I

    .line 189
    .line 190
    iput-object v10, v11, Labgs;->c:Ljava/lang/String;

    .line 191
    .line 192
    invoke-virtual {v5}, Laawz;->O()V

    .line 193
    .line 194
    .line 195
    iget-object v10, v5, Laawz;->b:Laaxe;

    .line 196
    .line 197
    check-cast v10, Labgp;

    .line 198
    .line 199
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 200
    .line 201
    .line 202
    move-result-object v7

    .line 203
    check-cast v7, Labgs;

    .line 204
    .line 205
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 206
    .line 207
    .line 208
    iput-object v7, v10, Labgp;->d:Labgs;

    .line 209
    .line 210
    iget v7, v10, Labgp;->b:I

    .line 211
    .line 212
    or-int/2addr v7, v8

    .line 213
    iput v7, v10, Labgp;->b:I

    .line 214
    .line 215
    :cond_7
    iget-object v7, v3, Labgp;->d:Labgs;

    .line 216
    .line 217
    if-nez v7, :cond_8

    .line 218
    .line 219
    sget-object v7, Labgs;->a:Labgs;

    .line 220
    .line 221
    :cond_8
    iget-object v7, v7, Labgs;->d:Laaxu;

    .line 222
    .line 223
    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 224
    .line 225
    .line 226
    move-result-object v7

    .line 227
    :goto_2
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 228
    .line 229
    .line 230
    move-result v10

    .line 231
    if-eqz v10, :cond_b

    .line 232
    .line 233
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 234
    .line 235
    .line 236
    move-result-object v10

    .line 237
    check-cast v10, Labhe;

    .line 238
    .line 239
    iget-boolean v11, v10, Labhe;->d:Z

    .line 240
    .line 241
    if-nez v11, :cond_a

    .line 242
    .line 243
    iget-boolean v11, v10, Labhe;->e:Z

    .line 244
    .line 245
    if-nez v11, :cond_a

    .line 246
    .line 247
    iget v11, v10, Labhe;->b:I

    .line 248
    .line 249
    if-ne v11, v1, :cond_a

    .line 250
    .line 251
    if-ne v11, v1, :cond_9

    .line 252
    .line 253
    iget-object v10, v10, Labhe;->c:Ljava/lang/Object;

    .line 254
    .line 255
    check-cast v10, Ljava/lang/String;

    .line 256
    .line 257
    goto :goto_3

    .line 258
    :cond_9
    const-string v10, ""

    .line 259
    .line 260
    :goto_3
    invoke-virtual {v6, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 261
    .line 262
    .line 263
    if-nez v4, :cond_a

    .line 264
    .line 265
    invoke-virtual {v0, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 266
    .line 267
    .line 268
    :cond_a
    goto :goto_2

    .line 269
    :cond_b
    iget v4, v3, Labgp;->e:I

    .line 270
    .line 271
    invoke-static {v4}, La;->aA(I)I

    .line 272
    .line 273
    .line 274
    move-result v6

    .line 275
    if-eqz v6, :cond_c

    .line 276
    .line 277
    if-eq v6, v8, :cond_e

    .line 278
    .line 279
    :cond_c
    invoke-static {v4}, La;->aA(I)I

    .line 280
    .line 281
    .line 282
    move-result v6

    .line 283
    if-eqz v6, :cond_e

    .line 284
    .line 285
    if-eq v6, v1, :cond_e

    .line 286
    .line 287
    invoke-static {v4}, La;->aA(I)I

    .line 288
    .line 289
    .line 290
    move-result v4

    .line 291
    if-nez v4, :cond_d

    .line 292
    .line 293
    move v4, v1

    .line 294
    :cond_d
    invoke-virtual {v5}, Laawz;->O()V

    .line 295
    .line 296
    .line 297
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 298
    .line 299
    check-cast v6, Labgp;

    .line 300
    .line 301
    invoke-static {v4}, La;->an(I)I

    .line 302
    .line 303
    .line 304
    move-result v4

    .line 305
    iput v4, v6, Labgp;->e:I

    .line 306
    .line 307
    iget v4, v6, Labgp;->b:I

    .line 308
    .line 309
    or-int/lit8 v4, v4, 0x4

    .line 310
    .line 311
    iput v4, v6, Labgp;->b:I

    .line 312
    .line 313
    :cond_e
    iget v4, v3, Labgp;->b:I

    .line 314
    .line 315
    and-int/lit8 v4, v4, 0x8

    .line 316
    .line 317
    if-eqz v4, :cond_10

    .line 318
    .line 319
    iget-object v4, v3, Labgp;->f:Labgq;

    .line 320
    .line 321
    if-nez v4, :cond_f

    .line 322
    .line 323
    sget-object v4, Labgq;->a:Labgq;

    .line 324
    .line 325
    :cond_f
    invoke-virtual {v5}, Laawz;->O()V

    .line 326
    .line 327
    .line 328
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 329
    .line 330
    check-cast v6, Labgp;

    .line 331
    .line 332
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 333
    .line 334
    .line 335
    iput-object v4, v6, Labgp;->f:Labgq;

    .line 336
    .line 337
    iget v4, v6, Labgp;->b:I

    .line 338
    .line 339
    or-int/lit8 v4, v4, 0x8

    .line 340
    .line 341
    iput v4, v6, Labgp;->b:I

    .line 342
    .line 343
    :cond_10
    iget-object v4, v5, Laawz;->b:Laaxe;

    .line 344
    .line 345
    check-cast v4, Labgp;

    .line 346
    .line 347
    iget v4, v4, Labgp;->g:I

    .line 348
    .line 349
    iget v3, v3, Labgp;->g:I

    .line 350
    .line 351
    add-int/2addr v4, v3

    .line 352
    invoke-virtual {v5}, Laawz;->O()V

    .line 353
    .line 354
    .line 355
    iget-object v3, v5, Laawz;->b:Laaxe;

    .line 356
    .line 357
    check-cast v3, Labgp;

    .line 358
    .line 359
    iget v5, v3, Labgp;->b:I

    .line 360
    .line 361
    or-int/2addr v5, v9

    .line 362
    iput v5, v3, Labgp;->b:I

    .line 363
    .line 364
    iput v4, v3, Labgp;->g:I

    .line 365
    .line 366
    goto/16 :goto_1

    .line 367
    .line 368
    :cond_11
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 369
    .line 370
    .line 371
    move-result-object p1

    .line 372
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 373
    .line 374
    .line 375
    move-result v0

    .line 376
    if-nez v0, :cond_12

    .line 377
    .line 378
    :try_start_0
    iget-object v0, v2, Lactb;->d:Lote;

    .line 379
    .line 380
    invoke-interface {v0, p1}, Lote;->a(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 381
    .line 382
    .line 383
    goto :goto_4

    .line 384
    :catchall_0
    move-exception v0

    .line 385
    move-object p1, v0

    .line 386
    move-object v8, p1

    .line 387
    sget-object p1, Losz;->a:Lxhg;

    .line 388
    .line 389
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 390
    .line 391
    .line 392
    move-result-object v2

    .line 393
    const/16 v6, 0x1ce

    .line 394
    .line 395
    const-string v7, "GenAiPrivateInferenceAstreaHandler.java"

    .line 396
    .line 397
    const-string v3, "Failed to call streamingCallback"

    .line 398
    .line 399
    const-string v4, "com/google/android/libraries/inputmethod/genai/GenAiPrivateInferenceAstreaHandler$2"

    .line 400
    .line 401
    const-string v5, "onNext"

    .line 402
    .line 403
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 404
    .line 405
    .line 406
    :cond_12
    :goto_4
    iget-object p1, p0, Ladmt;->c:Ladbf;

    .line 407
    .line 408
    sget-object v0, Ladbf;->a:Ljava/util/concurrent/atomic/AtomicLongFieldUpdater;

    .line 409
    .line 410
    invoke-virtual {v0, p1}, Ljava/util/concurrent/atomic/AtomicLongFieldUpdater;->decrementAndGet(Ljava/lang/Object;)J

    .line 411
    .line 412
    .line 413
    move-result-wide v2

    .line 414
    iget-object p1, p1, Ladbf;->c:Lacyz;

    .line 415
    .line 416
    const-wide/16 v4, 0x0

    .line 417
    .line 418
    cmp-long p1, v2, v4

    .line 419
    .line 420
    if-gtz p1, :cond_14

    .line 421
    .line 422
    new-instance p1, Ladbs;

    .line 423
    .line 424
    invoke-static {p2}, Lzws;->D(Lacvx;)Lacvx;

    .line 425
    .line 426
    .line 427
    move-result-object v0

    .line 428
    invoke-direct {p1, v0, v1}, Ladbs;-><init>(Lacvx;I)V

    .line 429
    .line 430
    .line 431
    invoke-virtual {p1}, Ladbs;->A()V

    .line 432
    .line 433
    .line 434
    iget-object p0, p0, Ladmt;->f:Ladbg;

    .line 435
    .line 436
    invoke-virtual {p0, p1}, Ladbg;->c(Ljava/lang/Object;)V

    .line 437
    .line 438
    .line 439
    invoke-virtual {p1}, Ladbs;->n()Ljava/lang/Object;

    .line 440
    .line 441
    .line 442
    move-result-object p0

    .line 443
    sget-object p1, Lacwf;->a:Lacwf;

    .line 444
    .line 445
    if-ne p0, p1, :cond_13

    .line 446
    .line 447
    const-string p1, "frame"

    .line 448
    .line 449
    invoke-static {p2, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 450
    .line 451
    .line 452
    goto :goto_5

    .line 453
    :cond_13
    sget-object p0, Lactx;->a:Lactx;

    .line 454
    .line 455
    goto :goto_5

    .line 456
    :cond_14
    iget-object p0, p0, Ladbi;->a:Lacwc;

    .line 457
    .line 458
    invoke-static {p0}, Lacyz;->D(Lacwc;)V

    .line 459
    .line 460
    .line 461
    sget-object p0, Lactx;->a:Lactx;

    .line 462
    .line 463
    :goto_5
    return-object p0
.end method
