.class public final Lsth;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladhe;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ladhe;

.field final synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacyu;Ladhe;Lacxw;I)V
    .locals 0

    .line 1
    iput p4, p0, Lsth;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lsth;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p2, p0, Lsth;->a:Ladhe;

    .line 6
    .line 7
    iput-object p3, p0, Lsth;->c:Ljava/lang/Object;

    .line 8
    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public constructor <init>(Lacyx;Lacxx;Ladhe;I)V
    .locals 0

    .line 13
    iput p4, p0, Lsth;->$cid:I

    iput-object p1, p0, Lsth;->b:Ljava/lang/Object;

    iput-object p2, p0, Lsth;->c:Ljava/lang/Object;

    iput-object p3, p0, Lsth;->a:Ladhe;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Ladhe;Ljcp;Lkwr;I)V
    .locals 0

    .line 14
    iput p4, p0, Lsth;->$cid:I

    iput-object p1, p0, Lsth;->a:Ladhe;

    iput-object p2, p0, Lsth;->c:Ljava/lang/Object;

    iput-object p3, p0, Lsth;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Ladhe;Lstl;Lssy;I)V
    .locals 0

    .line 15
    iput p4, p0, Lsth;->$cid:I

    iput-object p1, p0, Lsth;->a:Ladhe;

    iput-object p2, p0, Lsth;->b:Ljava/lang/Object;

    iput-object p3, p0, Lsth;->c:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    iget v3, v0, Lsth;->$cid:I

    .line 8
    .line 9
    const-string v4, "call to \'resume\' before \'invoke\' with coroutine"

    .line 10
    .line 11
    const/4 v5, 0x0

    .line 12
    const/high16 v6, -0x80000000

    .line 13
    .line 14
    const/4 v7, 0x2

    .line 15
    const/4 v8, 0x1

    .line 16
    if-eqz v3, :cond_11

    .line 17
    .line 18
    const/4 v9, 0x3

    .line 19
    if-eq v3, v8, :cond_c

    .line 20
    .line 21
    if-eq v3, v7, :cond_5

    .line 22
    .line 23
    instance-of v3, v2, Ladik;

    .line 24
    .line 25
    if-eqz v3, :cond_0

    .line 26
    .line 27
    move-object v3, v2

    .line 28
    check-cast v3, Ladik;

    .line 29
    .line 30
    iget v9, v3, Ladik;->b:I

    .line 31
    .line 32
    and-int v10, v9, v6

    .line 33
    .line 34
    if-eqz v10, :cond_0

    .line 35
    .line 36
    sub-int/2addr v9, v6

    .line 37
    iput v9, v3, Ladik;->b:I

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    new-instance v3, Ladik;

    .line 41
    .line 42
    invoke-direct {v3, v0, v2}, Ladik;-><init>(Lsth;Lacvx;)V

    .line 43
    .line 44
    .line 45
    :goto_0
    iget-object v2, v3, Ladik;->a:Ljava/lang/Object;

    .line 46
    .line 47
    sget-object v6, Lacwf;->a:Lacwf;

    .line 48
    .line 49
    iget v9, v3, Ladik;->b:I

    .line 50
    .line 51
    if-eqz v9, :cond_3

    .line 52
    .line 53
    if-eq v9, v8, :cond_2

    .line 54
    .line 55
    if-ne v9, v7, :cond_1

    .line 56
    .line 57
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    goto :goto_2

    .line 61
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 62
    .line 63
    invoke-direct {v0, v4}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    throw v0

    .line 67
    :cond_2
    iget-object v1, v3, Ladik;->c:Lacyx;

    .line 68
    .line 69
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    move-object/from16 v19, v2

    .line 73
    .line 74
    move-object v2, v1

    .line 75
    move-object/from16 v1, v19

    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_3
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    iget-object v2, v0, Lsth;->b:Ljava/lang/Object;

    .line 82
    .line 83
    move-object v4, v2

    .line 84
    check-cast v4, Lacyx;

    .line 85
    .line 86
    iget-object v9, v4, Lacyx;->a:Ljava/lang/Object;

    .line 87
    .line 88
    sget-object v10, Ladke;->a:Ladme;

    .line 89
    .line 90
    if-eq v9, v10, :cond_4

    .line 91
    .line 92
    iget-object v10, v0, Lsth;->c:Ljava/lang/Object;

    .line 93
    .line 94
    iput-object v4, v3, Ladik;->c:Lacyx;

    .line 95
    .line 96
    iput v8, v3, Ladik;->b:I

    .line 97
    .line 98
    invoke-interface {v10, v9, v1, v3}, Lacxx;->a(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object v1

    .line 102
    if-eq v1, v6, :cond_16

    .line 103
    .line 104
    :cond_4
    :goto_1
    check-cast v2, Lacyx;

    .line 105
    .line 106
    iput-object v1, v2, Lacyx;->a:Ljava/lang/Object;

    .line 107
    .line 108
    iget-object v1, v0, Lsth;->a:Ladhe;

    .line 109
    .line 110
    iget-object v0, v0, Lsth;->b:Ljava/lang/Object;

    .line 111
    .line 112
    check-cast v0, Lacyx;

    .line 113
    .line 114
    iget-object v0, v0, Lacyx;->a:Ljava/lang/Object;

    .line 115
    .line 116
    iput-object v5, v3, Ladik;->c:Lacyx;

    .line 117
    .line 118
    iput v7, v3, Ladik;->b:I

    .line 119
    .line 120
    invoke-interface {v1, v0, v3}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    if-eq v0, v6, :cond_16

    .line 125
    .line 126
    :goto_2
    sget-object v6, Lactx;->a:Lactx;

    .line 127
    .line 128
    return-object v6

    .line 129
    :cond_5
    instance-of v3, v2, Ladhr;

    .line 130
    .line 131
    if-eqz v3, :cond_6

    .line 132
    .line 133
    move-object v3, v2

    .line 134
    check-cast v3, Ladhr;

    .line 135
    .line 136
    iget v10, v3, Ladhr;->c:I

    .line 137
    .line 138
    and-int v11, v10, v6

    .line 139
    .line 140
    if-eqz v11, :cond_6

    .line 141
    .line 142
    sub-int/2addr v10, v6

    .line 143
    iput v10, v3, Ladhr;->c:I

    .line 144
    .line 145
    goto :goto_3

    .line 146
    :cond_6
    new-instance v3, Ladhr;

    .line 147
    .line 148
    invoke-direct {v3, v0, v2}, Ladhr;-><init>(Lsth;Lacvx;)V

    .line 149
    .line 150
    .line 151
    :goto_3
    iget-object v2, v3, Ladhr;->b:Ljava/lang/Object;

    .line 152
    .line 153
    sget-object v6, Lacwf;->a:Lacwf;

    .line 154
    .line 155
    iget v10, v3, Ladhr;->c:I

    .line 156
    .line 157
    if-eqz v10, :cond_9

    .line 158
    .line 159
    if-eq v10, v8, :cond_8

    .line 160
    .line 161
    if-eq v10, v7, :cond_7

    .line 162
    .line 163
    if-eq v10, v9, :cond_8

    .line 164
    .line 165
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 166
    .line 167
    invoke-direct {v0, v4}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    throw v0

    .line 171
    :cond_7
    iget-object v1, v3, Ladhr;->a:Ljava/lang/Object;

    .line 172
    .line 173
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 174
    .line 175
    .line 176
    goto :goto_4

    .line 177
    :cond_8
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 178
    .line 179
    .line 180
    goto :goto_5

    .line 181
    :cond_9
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 182
    .line 183
    .line 184
    iget-object v2, v0, Lsth;->b:Ljava/lang/Object;

    .line 185
    .line 186
    check-cast v2, Lacyu;

    .line 187
    .line 188
    iget-boolean v2, v2, Lacyu;->a:Z

    .line 189
    .line 190
    if-eqz v2, :cond_a

    .line 191
    .line 192
    iget-object v0, v0, Lsth;->a:Ladhe;

    .line 193
    .line 194
    iput v8, v3, Ladhr;->c:I

    .line 195
    .line 196
    invoke-interface {v0, v1, v3}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 197
    .line 198
    .line 199
    move-result-object v0

    .line 200
    if-ne v0, v6, :cond_b

    .line 201
    .line 202
    return-object v6

    .line 203
    :cond_a
    iget-object v2, v0, Lsth;->c:Ljava/lang/Object;

    .line 204
    .line 205
    iput-object v1, v3, Ladhr;->a:Ljava/lang/Object;

    .line 206
    .line 207
    iput v7, v3, Ladhr;->c:I

    .line 208
    .line 209
    invoke-interface {v2, v1, v3}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 210
    .line 211
    .line 212
    move-result-object v2

    .line 213
    if-eq v2, v6, :cond_16

    .line 214
    .line 215
    :goto_4
    check-cast v2, Ljava/lang/Boolean;

    .line 216
    .line 217
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 218
    .line 219
    .line 220
    move-result v2

    .line 221
    if-nez v2, :cond_b

    .line 222
    .line 223
    iget-object v2, v0, Lsth;->b:Ljava/lang/Object;

    .line 224
    .line 225
    check-cast v2, Lacyu;

    .line 226
    .line 227
    iput-boolean v8, v2, Lacyu;->a:Z

    .line 228
    .line 229
    iget-object v0, v0, Lsth;->a:Ladhe;

    .line 230
    .line 231
    iput-object v5, v3, Ladhr;->a:Ljava/lang/Object;

    .line 232
    .line 233
    iput v9, v3, Ladhr;->c:I

    .line 234
    .line 235
    invoke-interface {v0, v1, v3}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 236
    .line 237
    .line 238
    move-result-object v0

    .line 239
    if-eq v0, v6, :cond_16

    .line 240
    .line 241
    :cond_b
    :goto_5
    sget-object v6, Lactx;->a:Lactx;

    .line 242
    .line 243
    return-object v6

    .line 244
    :cond_c
    iget-object v3, v0, Lsth;->c:Ljava/lang/Object;

    .line 245
    .line 246
    move-object v11, v1

    .line 247
    check-cast v11, Ljava/util/List;

    .line 248
    .line 249
    iget-object v1, v0, Lsth;->b:Ljava/lang/Object;

    .line 250
    .line 251
    new-instance v10, Lafs;

    .line 252
    .line 253
    move-object v13, v1

    .line 254
    check-cast v13, Lkwr;

    .line 255
    .line 256
    move-object v12, v3

    .line 257
    check-cast v12, Ljcp;

    .line 258
    .line 259
    const/4 v14, 0x0

    .line 260
    const/4 v15, 0x2

    .line 261
    invoke-direct/range {v10 .. v15}, Lafs;-><init>(Ljava/util/List;Ljcp;Lkwr;Lacvx;I)V

    .line 262
    .line 263
    .line 264
    iget-object v1, v12, Ljcp;->g:Ladci;

    .line 265
    .line 266
    const/4 v3, 0x0

    .line 267
    invoke-static {v1, v5, v3, v10, v9}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 268
    .line 269
    .line 270
    iget-object v1, v13, Lkwr;->c:Ljava/util/List;

    .line 271
    .line 272
    new-instance v3, Ljava/util/ArrayList;

    .line 273
    .line 274
    const/16 v4, 0xa

    .line 275
    .line 276
    invoke-static {v1, v4}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 277
    .line 278
    .line 279
    move-result v4

    .line 280
    invoke-direct {v3, v4}, Ljava/util/ArrayList;-><init>(I)V

    .line 281
    .line 282
    .line 283
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 284
    .line 285
    .line 286
    move-result-object v1

    .line 287
    :goto_6
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 288
    .line 289
    .line 290
    move-result v4

    .line 291
    if-eqz v4, :cond_10

    .line 292
    .line 293
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 294
    .line 295
    .line 296
    move-result-object v4

    .line 297
    move-object v14, v4

    .line 298
    check-cast v14, Landroid/net/Uri;

    .line 299
    .line 300
    invoke-interface {v11}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 301
    .line 302
    .line 303
    move-result-object v4

    .line 304
    :goto_7
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 305
    .line 306
    .line 307
    move-result v6

    .line 308
    if-eqz v6, :cond_d

    .line 309
    .line 310
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 311
    .line 312
    .line 313
    move-result-object v6

    .line 314
    move-object v7, v6

    .line 315
    check-cast v7, Lgve;

    .line 316
    .line 317
    iget-object v7, v7, Lgve;->a:Lgvd;

    .line 318
    .line 319
    iget-object v7, v7, Lgvd;->a:Landroid/net/Uri;

    .line 320
    .line 321
    invoke-static {v7, v14}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 322
    .line 323
    .line 324
    move-result v7

    .line 325
    if-nez v7, :cond_e

    .line 326
    .line 327
    goto :goto_7

    .line 328
    :cond_d
    move-object v6, v5

    .line 329
    :cond_e
    check-cast v6, Lgve;

    .line 330
    .line 331
    if-nez v6, :cond_f

    .line 332
    .line 333
    new-instance v6, Lgve;

    .line 334
    .line 335
    new-instance v13, Lgvd;

    .line 336
    .line 337
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 338
    .line 339
    .line 340
    move-result-object v4

    .line 341
    const-string v7, "instant(...)"

    .line 342
    .line 343
    invoke-static {v4, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 344
    .line 345
    .line 346
    sget-object v17, Lxri;->n:Lxri;

    .line 347
    .line 348
    const/16 v18, 0x0

    .line 349
    .line 350
    const/4 v15, 0x0

    .line 351
    move-object/from16 v16, v4

    .line 352
    .line 353
    invoke-direct/range {v13 .. v18}, Lgvd;-><init>(Landroid/net/Uri;ZLj$/time/Instant;Lxri;Ljava/lang/String;)V

    .line 354
    .line 355
    .line 356
    sget-object v4, Lacuo;->a:Lacuo;

    .line 357
    .line 358
    invoke-direct {v6, v13, v4}, Lgve;-><init>(Lgvd;Ljava/util/List;)V

    .line 359
    .line 360
    .line 361
    :cond_f
    iget-object v4, v12, Ljcp;->b:Landroid/content/Context;

    .line 362
    .line 363
    new-instance v7, Ljbv;

    .line 364
    .line 365
    const v8, 0x7f140801

    .line 366
    .line 367
    .line 368
    invoke-virtual {v4, v8}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 369
    .line 370
    .line 371
    move-result-object v4

    .line 372
    const-string v8, "getString(...)"

    .line 373
    .line 374
    invoke-static {v4, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 375
    .line 376
    .line 377
    iget-object v8, v6, Lgve;->a:Lgvd;

    .line 378
    .line 379
    iget-object v6, v6, Lgve;->b:Ljava/util/List;

    .line 380
    .line 381
    invoke-direct {v7, v8, v6, v4}, Ljbv;-><init>(Lgvd;Ljava/util/List;Ljava/lang/String;)V

    .line 382
    .line 383
    .line 384
    invoke-interface {v3, v7}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 385
    .line 386
    .line 387
    goto :goto_6

    .line 388
    :cond_10
    iget-object v0, v0, Lsth;->a:Ladhe;

    .line 389
    .line 390
    new-instance v1, Ljbz;

    .line 391
    .line 392
    invoke-direct {v1, v3}, Ljbz;-><init>(Ljava/util/List;)V

    .line 393
    .line 394
    .line 395
    invoke-interface {v0, v1, v2}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 396
    .line 397
    .line 398
    move-result-object v6

    .line 399
    sget-object v0, Lacwf;->a:Lacwf;

    .line 400
    .line 401
    if-eq v6, v0, :cond_16

    .line 402
    .line 403
    sget-object v6, Lactx;->a:Lactx;

    .line 404
    .line 405
    goto :goto_b

    .line 406
    :cond_11
    instance-of v3, v2, Lstg;

    .line 407
    .line 408
    if-eqz v3, :cond_12

    .line 409
    .line 410
    move-object v3, v2

    .line 411
    check-cast v3, Lstg;

    .line 412
    .line 413
    iget v9, v3, Lstg;->b:I

    .line 414
    .line 415
    and-int v10, v9, v6

    .line 416
    .line 417
    if-eqz v10, :cond_12

    .line 418
    .line 419
    sub-int/2addr v9, v6

    .line 420
    iput v9, v3, Lstg;->b:I

    .line 421
    .line 422
    goto :goto_8

    .line 423
    :cond_12
    new-instance v3, Lstg;

    .line 424
    .line 425
    invoke-direct {v3, v0, v2}, Lstg;-><init>(Lsth;Lacvx;)V

    .line 426
    .line 427
    .line 428
    :goto_8
    iget-object v2, v3, Lstg;->a:Ljava/lang/Object;

    .line 429
    .line 430
    sget-object v6, Lacwf;->a:Lacwf;

    .line 431
    .line 432
    iget v9, v3, Lstg;->b:I

    .line 433
    .line 434
    if-eqz v9, :cond_15

    .line 435
    .line 436
    if-eq v9, v8, :cond_14

    .line 437
    .line 438
    if-ne v9, v7, :cond_13

    .line 439
    .line 440
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 441
    .line 442
    .line 443
    goto :goto_a

    .line 444
    :cond_13
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 445
    .line 446
    invoke-direct {v0, v4}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 447
    .line 448
    .line 449
    throw v0

    .line 450
    :cond_14
    iget-object v0, v3, Lstg;->c:Ljava/lang/Object;

    .line 451
    .line 452
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 453
    .line 454
    .line 455
    goto :goto_9

    .line 456
    :cond_15
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 457
    .line 458
    .line 459
    iget-object v2, v0, Lsth;->a:Ladhe;

    .line 460
    .line 461
    check-cast v1, Ljava/lang/String;

    .line 462
    .line 463
    iget-object v4, v0, Lsth;->b:Ljava/lang/Object;

    .line 464
    .line 465
    iget-object v0, v0, Lsth;->c:Ljava/lang/Object;

    .line 466
    .line 467
    check-cast v4, Lstl;

    .line 468
    .line 469
    iget-object v4, v4, Lstl;->a:Lacxw;

    .line 470
    .line 471
    invoke-interface {v4, v1, v0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 472
    .line 473
    .line 474
    move-result-object v0

    .line 475
    iput-object v2, v3, Lstg;->c:Ljava/lang/Object;

    .line 476
    .line 477
    iput v8, v3, Lstg;->b:I

    .line 478
    .line 479
    invoke-static {v0, v3}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 480
    .line 481
    .line 482
    move-result-object v0

    .line 483
    if-eq v0, v6, :cond_16

    .line 484
    .line 485
    move-object/from16 v19, v2

    .line 486
    .line 487
    move-object v2, v0

    .line 488
    move-object/from16 v0, v19

    .line 489
    .line 490
    :goto_9
    iput-object v5, v3, Lstg;->c:Ljava/lang/Object;

    .line 491
    .line 492
    iput v7, v3, Lstg;->b:I

    .line 493
    .line 494
    invoke-interface {v0, v2, v3}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 495
    .line 496
    .line 497
    move-result-object v0

    .line 498
    if-eq v0, v6, :cond_16

    .line 499
    .line 500
    :goto_a
    sget-object v6, Lactx;->a:Lactx;

    .line 501
    .line 502
    :cond_16
    :goto_b
    return-object v6
.end method
