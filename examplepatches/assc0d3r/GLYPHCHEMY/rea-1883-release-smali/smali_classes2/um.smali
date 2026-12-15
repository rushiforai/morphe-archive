.class public final Lum;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:J

.field final synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljava/lang/Object;

.field final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lfgk;JLoki;Ljava/lang/Boolean;I)V
    .locals 0

    .line 20
    iput p6, p0, Lum;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lum;->b:Ljava/lang/Object;

    iput-wide p2, p0, Lum;->a:J

    iput-object p4, p0, Lum;->d:Ljava/lang/Object;

    iput-object p5, p0, Lum;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lryf;Labf;JLjava/lang/Object;I)V
    .locals 0

    .line 18
    iput p6, p0, Lum;->$cid:I

    iput-object p1, p0, Lum;->b:Ljava/lang/Object;

    iput-object p2, p0, Lum;->c:Ljava/lang/Object;

    iput-wide p3, p0, Lum;->a:J

    iput-object p5, p0, Lum;->d:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lvfk;Ljava/lang/Runnable;Lycf;JLjava/util/concurrent/TimeUnit;I)V
    .locals 0

    .line 1
    iput p7, p0, Lum;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lum;->d:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p3, p0, Lum;->b:Ljava/lang/Object;

    .line 6
    .line 7
    iput-wide p4, p0, Lum;->a:J

    .line 8
    .line 9
    iput-object p6, p0, Lum;->c:Ljava/lang/Object;

    .line 10
    .line 11
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public synthetic constructor <init>(Lvqp;Ljava/lang/String;JLffr;I)V
    .locals 0

    .line 19
    iput p6, p0, Lum;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lum;->d:Ljava/lang/Object;

    iput-object p2, p0, Lum;->c:Ljava/lang/Object;

    iput-wide p3, p0, Lum;->a:J

    iput-object p5, p0, Lum;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lum;->$cid:I

    .line 4
    .line 5
    if-eqz v1, :cond_14

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    if-eq v1, v2, :cond_13

    .line 9
    .line 10
    const/4 v3, 0x2

    .line 11
    if-eq v1, v3, :cond_12

    .line 12
    .line 13
    const/4 v3, 0x3

    .line 14
    if-eq v1, v3, :cond_11

    .line 15
    .line 16
    const/4 v3, 0x4

    .line 17
    const/4 v4, 0x0

    .line 18
    if-eq v1, v3, :cond_8

    .line 19
    .line 20
    const/4 v3, 0x5

    .line 21
    if-eq v1, v3, :cond_0

    .line 22
    .line 23
    iget-object v1, v0, Lum;->d:Ljava/lang/Object;

    .line 24
    .line 25
    invoke-interface {v1}, Ljava/lang/Runnable;->run()V

    .line 26
    .line 27
    .line 28
    iget-object v1, v0, Lum;->b:Ljava/lang/Object;

    .line 29
    .line 30
    iget-wide v2, v0, Lum;->a:J

    .line 31
    .line 32
    iget-object v4, v0, Lum;->c:Ljava/lang/Object;

    .line 33
    .line 34
    check-cast v4, Ljava/util/concurrent/TimeUnit;

    .line 35
    .line 36
    invoke-interface {v1, v0, v2, v3, v4}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    new-instance v1, Lqvl;

    .line 41
    .line 42
    const/16 v2, 0x12

    .line 43
    .line 44
    invoke-direct {v1, v0, v2}, Lqvl;-><init>(Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    sget-object v2, Lyav;->a:Lyav;

    .line 48
    .line 49
    invoke-interface {v0, v1, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 50
    .line 51
    .line 52
    return-void

    .line 53
    :cond_0
    iget-wide v5, v0, Lum;->a:J

    .line 54
    .line 55
    iget-object v1, v0, Lum;->b:Ljava/lang/Object;

    .line 56
    .line 57
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    check-cast v1, Lfgk;

    .line 62
    .line 63
    iget-object v7, v1, Lfgk;->d:Lfgp;

    .line 64
    .line 65
    iget-object v8, v7, Lfgp;->Y:Ldir;

    .line 66
    .line 67
    iget-object v8, v8, Ldir;->a:Ljava/lang/Object;

    .line 68
    .line 69
    check-cast v8, Ljava/util/ArrayDeque;

    .line 70
    .line 71
    invoke-virtual {v8, v3}, Ljava/util/ArrayDeque;->offer(Ljava/lang/Object;)Z

    .line 72
    .line 73
    .line 74
    invoke-virtual {v8}, Ljava/util/ArrayDeque;->size()I

    .line 75
    .line 76
    .line 77
    move-result v3

    .line 78
    const/16 v9, 0x1e

    .line 79
    .line 80
    if-le v3, v9, :cond_1

    .line 81
    .line 82
    invoke-virtual {v8}, Ljava/util/ArrayDeque;->poll()Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    :cond_1
    invoke-virtual {v8}, Ljava/util/ArrayDeque;->size()I

    .line 86
    .line 87
    .line 88
    move-result v3

    .line 89
    const/16 v9, 0xf

    .line 90
    .line 91
    const/4 v10, 0x0

    .line 92
    if-gt v3, v9, :cond_2

    .line 93
    .line 94
    move v3, v10

    .line 95
    goto :goto_0

    .line 96
    :cond_2
    int-to-float v3, v3

    .line 97
    invoke-virtual {v8}, Ljava/util/ArrayDeque;->getLast()Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v9

    .line 101
    check-cast v9, Ljava/lang/Long;

    .line 102
    .line 103
    invoke-virtual {v9}, Ljava/lang/Long;->longValue()J

    .line 104
    .line 105
    .line 106
    move-result-wide v11

    .line 107
    invoke-virtual {v8}, Ljava/util/ArrayDeque;->getFirst()Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v8

    .line 111
    check-cast v8, Ljava/lang/Long;

    .line 112
    .line 113
    invoke-virtual {v8}, Ljava/lang/Long;->longValue()J

    .line 114
    .line 115
    .line 116
    move-result-wide v8

    .line 117
    sub-long/2addr v11, v8

    .line 118
    const/high16 v8, 0x447a0000    # 1000.0f

    .line 119
    .line 120
    mul-float/2addr v3, v8

    .line 121
    long-to-float v8, v11

    .line 122
    div-float/2addr v3, v8

    .line 123
    :goto_0
    iget-object v8, v0, Lum;->d:Ljava/lang/Object;

    .line 124
    .line 125
    cmpl-float v9, v3, v10

    .line 126
    .line 127
    const-wide/16 v10, 0x7d0

    .line 128
    .line 129
    const-wide/16 v12, 0x0

    .line 130
    .line 131
    if-lez v9, :cond_4

    .line 132
    .line 133
    const/high16 v9, 0x41700000    # 15.0f

    .line 134
    .line 135
    cmpg-float v3, v3, v9

    .line 136
    .line 137
    if-gez v3, :cond_4

    .line 138
    .line 139
    iget-wide v14, v1, Lfgk;->a:J

    .line 140
    .line 141
    cmp-long v3, v14, v12

    .line 142
    .line 143
    if-nez v3, :cond_3

    .line 144
    .line 145
    iput-wide v5, v1, Lfgk;->a:J

    .line 146
    .line 147
    goto :goto_1

    .line 148
    :cond_3
    add-long/2addr v14, v10

    .line 149
    cmp-long v3, v5, v14

    .line 150
    .line 151
    if-lez v3, :cond_5

    .line 152
    .line 153
    iget-boolean v3, v1, Lfgk;->c:Z

    .line 154
    .line 155
    if-nez v3, :cond_5

    .line 156
    .line 157
    iget-object v3, v7, Lfgp;->z:Lfhc;

    .line 158
    .line 159
    move-object v9, v8

    .line 160
    check-cast v9, Loki;

    .line 161
    .line 162
    invoke-virtual {v9}, Loki;->j()Landroid/content/Context;

    .line 163
    .line 164
    .line 165
    move-result-object v9

    .line 166
    const v14, 0x7f140d31

    .line 167
    .line 168
    .line 169
    new-array v15, v4, [Ljava/lang/Object;

    .line 170
    .line 171
    invoke-virtual {v3, v9, v14, v15}, Lfhc;->a(Landroid/content/Context;I[Ljava/lang/Object;)V

    .line 172
    .line 173
    .line 174
    iput-boolean v2, v1, Lfgk;->c:Z

    .line 175
    .line 176
    goto :goto_1

    .line 177
    :cond_4
    iput-wide v12, v1, Lfgk;->a:J

    .line 178
    .line 179
    iput-boolean v4, v1, Lfgk;->c:Z

    .line 180
    .line 181
    :cond_5
    :goto_1
    iget-object v0, v0, Lum;->c:Ljava/lang/Object;

    .line 182
    .line 183
    check-cast v0, Ljava/lang/Boolean;

    .line 184
    .line 185
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 186
    .line 187
    .line 188
    move-result v0

    .line 189
    if-nez v0, :cond_7

    .line 190
    .line 191
    iget-wide v2, v1, Lfgk;->b:J

    .line 192
    .line 193
    cmp-long v0, v2, v12

    .line 194
    .line 195
    if-nez v0, :cond_6

    .line 196
    .line 197
    iput-wide v5, v1, Lfgk;->b:J

    .line 198
    .line 199
    return-void

    .line 200
    :cond_6
    add-long/2addr v2, v10

    .line 201
    cmp-long v0, v2, v5

    .line 202
    .line 203
    if-gez v0, :cond_15

    .line 204
    .line 205
    iget-object v0, v7, Lfgp;->B:Lfed;

    .line 206
    .line 207
    iget v0, v0, Lfed;->a:F

    .line 208
    .line 209
    const/high16 v2, 0x41f00000    # 30.0f

    .line 210
    .line 211
    cmpg-float v0, v0, v2

    .line 212
    .line 213
    if-gez v0, :cond_15

    .line 214
    .line 215
    iput-wide v12, v1, Lfgk;->b:J

    .line 216
    .line 217
    iget-object v0, v7, Lfgp;->z:Lfhc;

    .line 218
    .line 219
    check-cast v8, Loki;

    .line 220
    .line 221
    invoke-virtual {v8}, Loki;->j()Landroid/content/Context;

    .line 222
    .line 223
    .line 224
    move-result-object v1

    .line 225
    const v2, 0x7f140d32

    .line 226
    .line 227
    .line 228
    new-array v3, v4, [Ljava/lang/Object;

    .line 229
    .line 230
    invoke-virtual {v0, v1, v2, v3}, Lfhc;->a(Landroid/content/Context;I[Ljava/lang/Object;)V

    .line 231
    .line 232
    .line 233
    return-void

    .line 234
    :cond_7
    iput-wide v12, v1, Lfgk;->b:J

    .line 235
    .line 236
    return-void

    .line 237
    :cond_8
    iget-object v1, v0, Lum;->d:Ljava/lang/Object;

    .line 238
    .line 239
    check-cast v1, Lvqp;

    .line 240
    .line 241
    iget-object v1, v1, Lvqp;->b:Ljava/lang/Object;

    .line 242
    .line 243
    check-cast v1, Lfgp;

    .line 244
    .line 245
    iget-object v3, v1, Lfgp;->M:Ljava/util/concurrent/atomic/AtomicLong;

    .line 246
    .line 247
    invoke-virtual {v3}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 248
    .line 249
    .line 250
    move-result-wide v5

    .line 251
    iget-wide v7, v0, Lum;->a:J

    .line 252
    .line 253
    cmp-long v3, v5, v7

    .line 254
    .line 255
    if-eqz v3, :cond_9

    .line 256
    .line 257
    sget-object v0, Lfgp;->a:Lxhg;

    .line 258
    .line 259
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 260
    .line 261
    .line 262
    move-result-object v0

    .line 263
    check-cast v0, Lxhd;

    .line 264
    .line 265
    const/16 v1, 0x22d

    .line 266
    .line 267
    const-string v2, "SignboardPopup.java"

    .line 268
    .line 269
    const-string v3, "com/google/android/apps/inputmethod/latin/signboard/SignboardPopup$3"

    .line 270
    .line 271
    const-string v4, "showPartialTranscription"

    .line 272
    .line 273
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 274
    .line 275
    .line 276
    move-result-object v0

    .line 277
    check-cast v0, Lxhd;

    .line 278
    .line 279
    const-string v1, "ignoring out of date results"

    .line 280
    .line 281
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 282
    .line 283
    .line 284
    return-void

    .line 285
    :cond_9
    invoke-virtual {v1}, Lfgp;->z()Z

    .line 286
    .line 287
    .line 288
    move-result v3

    .line 289
    if-eqz v3, :cond_15

    .line 290
    .line 291
    invoke-static {}, Ltsh;->w()I

    .line 292
    .line 293
    .line 294
    move-result v3

    .line 295
    invoke-static {}, Ltsh;->u()I

    .line 296
    .line 297
    .line 298
    move-result v5

    .line 299
    invoke-virtual {v1}, Lfgp;->b()I

    .line 300
    .line 301
    .line 302
    move-result v6

    .line 303
    invoke-virtual {v1}, Lfgp;->a()I

    .line 304
    .line 305
    .line 306
    move-result v7

    .line 307
    iget v9, v1, Lfgp;->r:I

    .line 308
    .line 309
    div-int/lit8 v8, v6, 0x2

    .line 310
    .line 311
    add-int/2addr v8, v9

    .line 312
    if-ltz v8, :cond_a

    .line 313
    .line 314
    if-le v8, v3, :cond_b

    .line 315
    .line 316
    :cond_a
    move v4, v2

    .line 317
    :cond_b
    iget v10, v1, Lfgp;->W:I

    .line 318
    .line 319
    const/4 v11, -0x1

    .line 320
    if-ne v10, v11, :cond_c

    .line 321
    .line 322
    if-eqz v4, :cond_f

    .line 323
    .line 324
    move v10, v11

    .line 325
    :cond_c
    iget v15, v1, Lfgp;->y:I

    .line 326
    .line 327
    sub-int/2addr v5, v7

    .line 328
    sub-int v16, v5, v15

    .line 329
    .line 330
    if-ne v10, v11, :cond_e

    .line 331
    .line 332
    div-int/lit8 v4, v3, 0x2

    .line 333
    .line 334
    if-ge v8, v4, :cond_d

    .line 335
    .line 336
    move v13, v15

    .line 337
    goto :goto_2

    .line 338
    :cond_d
    sub-int/2addr v3, v6

    .line 339
    sub-int v10, v3, v15

    .line 340
    .line 341
    :cond_e
    move v13, v10

    .line 342
    :goto_2
    iput v11, v1, Lfgp;->W:I

    .line 343
    .line 344
    iget-object v8, v1, Lfgp;->D:Lfeg;

    .line 345
    .line 346
    iget v10, v1, Lfgp;->s:I

    .line 347
    .line 348
    const/4 v11, 0x0

    .line 349
    const/4 v12, 0x0

    .line 350
    move v14, v13

    .line 351
    invoke-virtual/range {v8 .. v16}, Lfeg;->b(IIFFIIII)V

    .line 352
    .line 353
    .line 354
    :cond_f
    iget-object v3, v0, Lum;->b:Ljava/lang/Object;

    .line 355
    .line 356
    iget-object v4, v1, Lfgp;->R:Lfhb;

    .line 357
    .line 358
    invoke-virtual {v4}, Lfhb;->c()V

    .line 359
    .line 360
    .line 361
    check-cast v3, Lffr;

    .line 362
    .line 363
    iget-object v3, v3, Lffr;->p:Lfgu;

    .line 364
    .line 365
    if-eqz v3, :cond_10

    .line 366
    .line 367
    invoke-virtual {v3}, Lfgu;->a()V

    .line 368
    .line 369
    .line 370
    :cond_10
    iget-object v0, v0, Lum;->c:Ljava/lang/Object;

    .line 371
    .line 372
    check-cast v0, Ljava/lang/String;

    .line 373
    .line 374
    invoke-virtual {v1, v0, v2}, Lfgp;->n(Ljava/lang/String;Z)V

    .line 375
    .line 376
    .line 377
    iget-object v0, v1, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 378
    .line 379
    if-eqz v0, :cond_15

    .line 380
    .line 381
    const/16 v1, 0x64

    .line 382
    .line 383
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->d(I)V

    .line 384
    .line 385
    .line 386
    goto :goto_3

    .line 387
    :cond_11
    iget-object v1, v0, Lum;->b:Ljava/lang/Object;

    .line 388
    .line 389
    check-cast v1, Lryf;

    .line 390
    .line 391
    iget-object v1, v1, Lryf;->b:Ljava/lang/Object;

    .line 392
    .line 393
    iget-object v2, v0, Lum;->c:Ljava/lang/Object;

    .line 394
    .line 395
    iget-wide v3, v0, Lum;->a:J

    .line 396
    .line 397
    iget-object v0, v0, Lum;->d:Ljava/lang/Object;

    .line 398
    .line 399
    invoke-interface {v1, v2, v3, v4, v0}, Labc;->m(Labf;JLaad;)V

    .line 400
    .line 401
    .line 402
    goto :goto_3

    .line 403
    :cond_12
    iget-object v1, v0, Lum;->b:Ljava/lang/Object;

    .line 404
    .line 405
    check-cast v1, Lryf;

    .line 406
    .line 407
    iget-object v1, v1, Lryf;->b:Ljava/lang/Object;

    .line 408
    .line 409
    iget-object v2, v0, Lum;->c:Ljava/lang/Object;

    .line 410
    .line 411
    iget-wide v3, v0, Lum;->a:J

    .line 412
    .line 413
    iget-object v0, v0, Lum;->d:Ljava/lang/Object;

    .line 414
    .line 415
    invoke-interface {v1, v2, v3, v4, v0}, Labc;->f(Labf;JLaae;)V

    .line 416
    .line 417
    .line 418
    goto :goto_3

    .line 419
    :cond_13
    iget-object v1, v0, Lum;->b:Ljava/lang/Object;

    .line 420
    .line 421
    check-cast v1, Lryf;

    .line 422
    .line 423
    iget-object v1, v1, Lryf;->b:Ljava/lang/Object;

    .line 424
    .line 425
    iget-object v2, v0, Lum;->c:Ljava/lang/Object;

    .line 426
    .line 427
    iget-wide v3, v0, Lum;->a:J

    .line 428
    .line 429
    iget-object v0, v0, Lum;->d:Ljava/lang/Object;

    .line 430
    .line 431
    invoke-interface {v1, v2, v3, v4, v0}, Labc;->d(Labf;JLaad;)V

    .line 432
    .line 433
    .line 434
    goto :goto_3

    .line 435
    :cond_14
    iget-object v1, v0, Lum;->b:Ljava/lang/Object;

    .line 436
    .line 437
    check-cast v1, Lryf;

    .line 438
    .line 439
    iget-object v1, v1, Lryf;->b:Ljava/lang/Object;

    .line 440
    .line 441
    iget-object v2, v0, Lum;->c:Ljava/lang/Object;

    .line 442
    .line 443
    iget-wide v3, v0, Lum;->a:J

    .line 444
    .line 445
    iget-object v0, v0, Lum;->d:Ljava/lang/Object;

    .line 446
    .line 447
    invoke-interface {v1, v2, v3, v4, v0}, Labc;->e(Labf;JLabe;)V

    .line 448
    .line 449
    .line 450
    :cond_15
    :goto_3
    return-void
.end method
