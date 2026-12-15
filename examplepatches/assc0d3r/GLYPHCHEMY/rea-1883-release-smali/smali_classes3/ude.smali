.class public final synthetic Lude;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/String;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Landroid/content/Context;Ljava/lang/String;Lysr;Ltxn;Ltxq;I)V
    .locals 0

    .line 1
    iput p6, p0, Lude;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lude;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lude;->a:Ljava/lang/String;

    .line 9
    .line 10
    iput-object p3, p0, Lude;->c:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Lude;->d:Ljava/lang/Object;

    .line 13
    .line 14
    iput-object p5, p0, Lude;->e:Ljava/lang/Object;

    .line 15
    .line 16
    return-void
.end method

.method public synthetic constructor <init>(Ljhl;Lorm;Lorm;Lwyx;Ljava/lang/String;I)V
    .locals 0

    .line 17
    iput p6, p0, Lude;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lude;->b:Ljava/lang/Object;

    iput-object p2, p0, Lude;->d:Ljava/lang/Object;

    iput-object p3, p0, Lude;->e:Ljava/lang/Object;

    iput-object p4, p0, Lude;->c:Ljava/lang/Object;

    iput-object p5, p0, Lude;->a:Ljava/lang/String;

    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const-string v1, ""

    .line 4
    .line 5
    const-string v2, "AndroidSharingUtil"

    .line 6
    .line 7
    iget v3, v0, Lude;->$cid:I

    .line 8
    .line 9
    const/4 v4, 0x1

    .line 10
    const/4 v5, 0x0

    .line 11
    if-eqz v3, :cond_3

    .line 12
    .line 13
    iget-object v1, v0, Lude;->d:Ljava/lang/Object;

    .line 14
    .line 15
    sget-object v2, Lxed;->a:Lwyx;

    .line 16
    .line 17
    check-cast v1, Lorm;

    .line 18
    .line 19
    invoke-virtual {v1, v2}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    check-cast v1, Lwyx;

    .line 24
    .line 25
    iget-object v3, v0, Lude;->e:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast v3, Lorm;

    .line 28
    .line 29
    invoke-virtual {v3, v2}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v3

    .line 33
    check-cast v3, Lwyx;

    .line 34
    .line 35
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 36
    .line 37
    .line 38
    move-result v6

    .line 39
    iget-object v7, v0, Lude;->c:Ljava/lang/Object;

    .line 40
    .line 41
    iget-object v8, v0, Lude;->b:Ljava/lang/Object;

    .line 42
    .line 43
    if-eqz v6, :cond_0

    .line 44
    .line 45
    invoke-static {v3}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    check-cast v8, Ljhl;

    .line 50
    .line 51
    check-cast v7, Lwyx;

    .line 52
    .line 53
    invoke-virtual {v8, v0, v7}, Ljhl;->h(Lorm;Lwyx;)Lorm;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    return-object v0

    .line 58
    :cond_0
    iget-object v0, v0, Lude;->a:Ljava/lang/String;

    .line 59
    .line 60
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 61
    .line 62
    .line 63
    move-result-object v6

    .line 64
    new-instance v9, Lipi;

    .line 65
    .line 66
    const/16 v10, 0xd

    .line 67
    .line 68
    invoke-direct {v9, v10}, Lipi;-><init>(I)V

    .line 69
    .line 70
    .line 71
    invoke-interface {v6, v9}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 72
    .line 73
    .line 74
    move-result-object v6

    .line 75
    new-instance v9, Ljhb;

    .line 76
    .line 77
    const/4 v10, 0x5

    .line 78
    invoke-direct {v9, v10}, Ljhb;-><init>(I)V

    .line 79
    .line 80
    .line 81
    invoke-interface {v6, v9}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 82
    .line 83
    .line 84
    move-result-object v6

    .line 85
    sget-object v9, Lwwd;->a:Lj$/util/stream/Collector;

    .line 86
    .line 87
    invoke-interface {v6, v9}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v6

    .line 91
    check-cast v6, Lwyx;

    .line 92
    .line 93
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 94
    .line 95
    .line 96
    move-result-object v1

    .line 97
    new-instance v11, Lipi;

    .line 98
    .line 99
    const/16 v12, 0xc

    .line 100
    .line 101
    invoke-direct {v11, v12}, Lipi;-><init>(I)V

    .line 102
    .line 103
    .line 104
    invoke-interface {v1, v11}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 105
    .line 106
    .line 107
    move-result-object v1

    .line 108
    new-instance v11, Ljhb;

    .line 109
    .line 110
    invoke-direct {v11, v10}, Ljhb;-><init>(I)V

    .line 111
    .line 112
    .line 113
    invoke-interface {v1, v11}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 114
    .line 115
    .line 116
    move-result-object v1

    .line 117
    invoke-interface {v1, v9}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    move-result-object v1

    .line 121
    check-cast v1, Lwyx;

    .line 122
    .line 123
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 124
    .line 125
    .line 126
    move-result-object v1

    .line 127
    const-wide/16 v10, 0x3

    .line 128
    .line 129
    invoke-interface {v1, v10, v11}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 130
    .line 131
    .line 132
    move-result-object v1

    .line 133
    invoke-interface {v1, v9}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    move-result-object v1

    .line 137
    check-cast v1, Lwyx;

    .line 138
    .line 139
    invoke-static {v7}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 140
    .line 141
    .line 142
    move-result-object v7

    .line 143
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 144
    .line 145
    .line 146
    move-result v12

    .line 147
    if-eqz v12, :cond_1

    .line 148
    .line 149
    invoke-static {v2}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    goto :goto_0

    .line 154
    :cond_1
    move-object v2, v8

    .line 155
    check-cast v2, Ljhl;

    .line 156
    .line 157
    iget-object v12, v2, Ljhl;->d:Lizz;

    .line 158
    .line 159
    const/16 v13, 0x3c

    .line 160
    .line 161
    invoke-virtual {v12, v0, v5, v13}, Lizz;->a(Ljava/lang/String;II)Lorm;

    .line 162
    .line 163
    .line 164
    move-result-object v0

    .line 165
    new-instance v5, Limw;

    .line 166
    .line 167
    const/16 v12, 0x14

    .line 168
    .line 169
    invoke-direct {v5, v12}, Limw;-><init>(I)V

    .line 170
    .line 171
    .line 172
    iget-object v2, v2, Ljhl;->g:Ljava/util/concurrent/Executor;

    .line 173
    .line 174
    invoke-virtual {v0, v5, v2}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 175
    .line 176
    .line 177
    move-result-object v0

    .line 178
    :goto_0
    move-object v12, v8

    .line 179
    check-cast v12, Ljhl;

    .line 180
    .line 181
    iget-object v2, v12, Ljhl;->c:Lntb;

    .line 182
    .line 183
    const/4 v5, 0x0

    .line 184
    const v8, 0x7fffffff

    .line 185
    .line 186
    .line 187
    invoke-interface {v2, v6, v5, v8}, Lntb;->e(Lwyx;Ljava/lang/String;I)Lorm;

    .line 188
    .line 189
    .line 190
    move-result-object v2

    .line 191
    new-instance v5, Ljhi;

    .line 192
    .line 193
    const/4 v6, 0x6

    .line 194
    invoke-direct {v5, v6}, Ljhi;-><init>(I)V

    .line 195
    .line 196
    .line 197
    iget-object v6, v12, Ljhl;->g:Ljava/util/concurrent/Executor;

    .line 198
    .line 199
    invoke-virtual {v2, v5, v6}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 200
    .line 201
    .line 202
    move-result-object v2

    .line 203
    invoke-virtual {v12, v1}, Ljhl;->b(Lwyx;)Lorm;

    .line 204
    .line 205
    .line 206
    move-result-object v5

    .line 207
    invoke-static {v7, v0, v2, v5}, Lwyx;->t(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 208
    .line 209
    .line 210
    move-result-object v13

    .line 211
    invoke-static {v3}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 212
    .line 213
    .line 214
    move-result-object v0

    .line 215
    invoke-interface {v0, v10, v11}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 216
    .line 217
    .line 218
    move-result-object v0

    .line 219
    invoke-interface {v0, v9}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    move-result-object v0

    .line 223
    check-cast v0, Lwyx;

    .line 224
    .line 225
    invoke-virtual {v12, v0}, Ljhl;->b(Lwyx;)Lorm;

    .line 226
    .line 227
    .line 228
    move-result-object v0

    .line 229
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 230
    .line 231
    .line 232
    move-result-object v14

    .line 233
    sget-object v0, Ljhn;->d:Lomh;

    .line 234
    .line 235
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 236
    .line 237
    .line 238
    move-result-object v0

    .line 239
    check-cast v0, Ljava/lang/Long;

    .line 240
    .line 241
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 242
    .line 243
    .line 244
    move-result v0

    .line 245
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 246
    .line 247
    .line 248
    move-result v2

    .line 249
    if-eqz v2, :cond_2

    .line 250
    .line 251
    invoke-virtual {v12, v0}, Ljhl;->d(I)Lorm;

    .line 252
    .line 253
    .line 254
    move-result-object v1

    .line 255
    invoke-static {v1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 256
    .line 257
    .line 258
    move-result-object v1

    .line 259
    goto :goto_1

    .line 260
    :cond_2
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 261
    .line 262
    .line 263
    move-result-object v1

    .line 264
    new-instance v2, Ljhb;

    .line 265
    .line 266
    const/4 v3, 0x4

    .line 267
    invoke-direct {v2, v3}, Ljhb;-><init>(I)V

    .line 268
    .line 269
    .line 270
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 271
    .line 272
    .line 273
    move-result-object v1

    .line 274
    invoke-interface {v1, v9}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 275
    .line 276
    .line 277
    move-result-object v1

    .line 278
    check-cast v1, Lwyx;

    .line 279
    .line 280
    invoke-virtual {v12, v1}, Ljhl;->b(Lwyx;)Lorm;

    .line 281
    .line 282
    .line 283
    move-result-object v1

    .line 284
    new-instance v2, Ljhi;

    .line 285
    .line 286
    invoke-direct {v2, v4}, Ljhi;-><init>(I)V

    .line 287
    .line 288
    .line 289
    invoke-virtual {v1, v2, v6}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 290
    .line 291
    .line 292
    move-result-object v1

    .line 293
    invoke-static {v1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 294
    .line 295
    .line 296
    move-result-object v1

    .line 297
    :goto_1
    move-object v15, v1

    .line 298
    const/16 v16, 0x0

    .line 299
    .line 300
    move/from16 v17, v0

    .line 301
    .line 302
    invoke-virtual/range {v12 .. v17}, Ljhl;->e(Lwyx;Lwyx;Lwyx;ZI)Lorm;

    .line 303
    .line 304
    .line 305
    move-result-object v0

    .line 306
    return-object v0

    .line 307
    :cond_3
    iget-object v3, v0, Lude;->e:Ljava/lang/Object;

    .line 308
    .line 309
    iget-object v6, v0, Lude;->d:Ljava/lang/Object;

    .line 310
    .line 311
    iget-object v7, v0, Lude;->c:Ljava/lang/Object;

    .line 312
    .line 313
    iget-object v8, v0, Lude;->a:Ljava/lang/String;

    .line 314
    .line 315
    iget-object v0, v0, Lude;->b:Ljava/lang/Object;

    .line 316
    .line 317
    const/4 v9, 0x3

    .line 318
    const/4 v10, 0x2

    .line 319
    :try_start_0
    check-cast v0, Landroid/content/Context;

    .line 320
    .line 321
    invoke-static {v0, v8}, Lvki;->af(Landroid/content/Context;Ljava/lang/String;)Landroid/net/Uri;

    .line 322
    .line 323
    .line 324
    move-result-object v0

    .line 325
    check-cast v7, Lysr;

    .line 326
    .line 327
    invoke-virtual {v7, v0}, Lysr;->n(Landroid/net/Uri;)Z

    .line 328
    .line 329
    .line 330
    move-result v0
    :try_end_0
    .catch Lvna; {:try_start_0 .. :try_end_0} :catch_2
    .catch Lvmx; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 331
    goto/16 :goto_3

    .line 332
    .line 333
    :catch_0
    check-cast v6, Ltxn;

    .line 334
    .line 335
    iget-object v0, v6, Ltxn;->c:Ljava/lang/String;

    .line 336
    .line 337
    check-cast v3, Ltxq;

    .line 338
    .line 339
    iget-object v1, v3, Ltxq;->d:Ljava/lang/String;

    .line 340
    .line 341
    new-array v7, v9, [Ljava/lang/Object;

    .line 342
    .line 343
    aput-object v2, v7, v5

    .line 344
    .line 345
    aput-object v0, v7, v4

    .line 346
    .line 347
    aput-object v1, v7, v10

    .line 348
    .line 349
    const-string v0, "%s: Failed to check existence in the shared storage for file %s, file group %s"

    .line 350
    .line 351
    invoke-static {v0, v7}, Lucy;->d(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 352
    .line 353
    .line 354
    iget-object v0, v6, Ltxn;->c:Ljava/lang/String;

    .line 355
    .line 356
    iget-object v1, v3, Ltxq;->d:Ljava/lang/String;

    .line 357
    .line 358
    new-array v2, v10, [Ljava/lang/Object;

    .line 359
    .line 360
    aput-object v0, v2, v5

    .line 361
    .line 362
    aput-object v1, v2, v4

    .line 363
    .line 364
    const-string v0, "Error while checking if file %s, group %s, exists in the shared blob storage."

    .line 365
    .line 366
    invoke-static {v0, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 367
    .line 368
    .line 369
    move-result-object v1

    .line 370
    const/16 v0, 0x13

    .line 371
    .line 372
    goto :goto_2

    .line 373
    :catch_1
    check-cast v6, Ltxn;

    .line 374
    .line 375
    iget-object v0, v6, Ltxn;->c:Ljava/lang/String;

    .line 376
    .line 377
    check-cast v3, Ltxq;

    .line 378
    .line 379
    iget-object v1, v3, Ltxq;->d:Ljava/lang/String;

    .line 380
    .line 381
    new-array v7, v9, [Ljava/lang/Object;

    .line 382
    .line 383
    aput-object v2, v7, v5

    .line 384
    .line 385
    aput-object v0, v7, v4

    .line 386
    .line 387
    aput-object v1, v7, v10

    .line 388
    .line 389
    const-string v0, "%s: Malformed lease uri file %s, file group %s"

    .line 390
    .line 391
    invoke-static {v0, v7}, Lucy;->d(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 392
    .line 393
    .line 394
    iget-object v0, v6, Ltxn;->c:Ljava/lang/String;

    .line 395
    .line 396
    iget-object v1, v3, Ltxq;->d:Ljava/lang/String;

    .line 397
    .line 398
    new-array v2, v10, [Ljava/lang/Object;

    .line 399
    .line 400
    aput-object v0, v2, v5

    .line 401
    .line 402
    aput-object v1, v2, v4

    .line 403
    .line 404
    const-string v0, "Malformed blob Uri for file %s, group %s"

    .line 405
    .line 406
    invoke-static {v0, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 407
    .line 408
    .line 409
    move-result-object v1

    .line 410
    const/16 v0, 0x11

    .line 411
    .line 412
    goto :goto_2

    .line 413
    :catch_2
    move-exception v0

    .line 414
    invoke-virtual {v0}, Lvna;->getMessage()Ljava/lang/String;

    .line 415
    .line 416
    .line 417
    move-result-object v2

    .line 418
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 419
    .line 420
    .line 421
    move-result v2

    .line 422
    if-nez v2, :cond_4

    .line 423
    .line 424
    invoke-virtual {v0}, Lvna;->getMessage()Ljava/lang/String;

    .line 425
    .line 426
    .line 427
    move-result-object v1

    .line 428
    :cond_4
    check-cast v6, Ltxn;

    .line 429
    .line 430
    iget-object v0, v6, Ltxn;->c:Ljava/lang/String;

    .line 431
    .line 432
    check-cast v3, Ltxq;

    .line 433
    .line 434
    iget-object v0, v3, Ltxq;->d:Ljava/lang/String;

    .line 435
    .line 436
    sget v0, Lucy;->a:I

    .line 437
    .line 438
    const-string v0, "UnsupportedFileStorageOperation was thrown: "

    .line 439
    .line 440
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 441
    .line 442
    .line 443
    move-result-object v1

    .line 444
    invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 445
    .line 446
    .line 447
    move-result-object v1

    .line 448
    const/16 v0, 0x18

    .line 449
    .line 450
    :goto_2
    move/from16 v18, v5

    .line 451
    .line 452
    move v5, v0

    .line 453
    move/from16 v0, v18

    .line 454
    .line 455
    :goto_3
    if-nez v5, :cond_5

    .line 456
    .line 457
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 458
    .line 459
    .line 460
    move-result-object v0

    .line 461
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 462
    .line 463
    .line 464
    move-result-object v0

    .line 465
    return-object v0

    .line 466
    :cond_5
    new-instance v0, Ludf;

    .line 467
    .line 468
    invoke-direct {v0, v5, v1}, Ludf;-><init>(ILjava/lang/String;)V

    .line 469
    .line 470
    .line 471
    throw v0
.end method
