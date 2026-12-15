.class public final synthetic Lmal;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmav;


# instance fields
.field public final synthetic a:Lmaw;

.field public final synthetic b:Ljava/lang/String;

.field public final synthetic c:Z

.field public final synthetic d:I

.field public final synthetic e:Ljava/lang/String;

.field public final synthetic f:Landroid/net/Uri;

.field public final synthetic g:Landroid/net/Uri;

.field public final synthetic h:Landroid/net/Uri;

.field public final synthetic i:Ljava/util/List;

.field public final synthetic j:Llue;

.field public final synthetic k:Ljava/lang/String;

.field public final synthetic l:Luff;

.field public final synthetic m:J


# direct methods
.method public synthetic constructor <init>(Lmaw;Ljava/lang/String;ZILjava/lang/String;Landroid/net/Uri;Landroid/net/Uri;Landroid/net/Uri;Ljava/util/List;Llue;Ljava/lang/String;Luff;J)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmal;->a:Lmaw;

    .line 5
    .line 6
    iput-object p2, p0, Lmal;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-boolean p3, p0, Lmal;->c:Z

    .line 9
    .line 10
    iput p4, p0, Lmal;->d:I

    .line 11
    .line 12
    iput-object p5, p0, Lmal;->e:Ljava/lang/String;

    .line 13
    .line 14
    iput-object p6, p0, Lmal;->f:Landroid/net/Uri;

    .line 15
    .line 16
    iput-object p7, p0, Lmal;->g:Landroid/net/Uri;

    .line 17
    .line 18
    iput-object p8, p0, Lmal;->h:Landroid/net/Uri;

    .line 19
    .line 20
    iput-object p9, p0, Lmal;->i:Ljava/util/List;

    .line 21
    .line 22
    iput-object p10, p0, Lmal;->j:Llue;

    .line 23
    .line 24
    iput-object p11, p0, Lmal;->k:Ljava/lang/String;

    .line 25
    .line 26
    iput-object p12, p0, Lmal;->l:Luff;

    .line 27
    .line 28
    iput-wide p13, p0, Lmal;->m:J

    .line 29
    .line 30
    return-void
.end method


# virtual methods
.method public final a(Lufn;)Lwrl;
    .locals 30

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-virtual/range {p1 .. p1}, Laaxe;->q()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    new-instance v2, Lhdr;

    .line 8
    .line 9
    iget-object v3, v0, Lmal;->b:Ljava/lang/String;

    .line 10
    .line 11
    const/16 v4, 0xc

    .line 12
    .line 13
    invoke-direct {v2, v3, v4}, Lhdr;-><init>(Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    invoke-static {v1, v2}, Lmaw;->p(Laawz;Lwrm;)Lufm;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    new-instance v4, Ljava/util/HashSet;

    .line 21
    .line 22
    invoke-direct {v4}, Ljava/util/HashSet;-><init>()V

    .line 23
    .line 24
    .line 25
    iget-object v5, v0, Lmal;->a:Lmaw;

    .line 26
    .line 27
    iget v6, v0, Lmal;->d:I

    .line 28
    .line 29
    iget-boolean v7, v0, Lmal;->c:Z

    .line 30
    .line 31
    const/4 v8, 0x2

    .line 32
    const/4 v12, 0x1

    .line 33
    const/4 v9, 0x0

    .line 34
    if-eqz v7, :cond_0

    .line 35
    .line 36
    iget-object v10, v0, Lmal;->e:Ljava/lang/String;

    .line 37
    .line 38
    invoke-virtual {v5, v6, v1}, Lmaw;->s(ILaawz;)V

    .line 39
    .line 40
    .line 41
    new-instance v11, Lglv;

    .line 42
    .line 43
    invoke-direct {v11, v10, v8}, Lglv;-><init>(Ljava/lang/Object;I)V

    .line 44
    .line 45
    .line 46
    invoke-static {v1, v11}, Lmaw;->p(Laawz;Lwrm;)Lufm;

    .line 47
    .line 48
    .line 49
    move-result-object v10

    .line 50
    if-eqz v10, :cond_4

    .line 51
    .line 52
    iget-object v11, v5, Lmaw;->d:Llug;

    .line 53
    .line 54
    sget-object v13, Lufj;->cR:Lufj;

    .line 55
    .line 56
    invoke-interface {v11, v13}, Llug;->e(Lufj;)V

    .line 57
    .line 58
    .line 59
    invoke-interface {v4, v10}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    goto :goto_1

    .line 63
    :cond_0
    iget-object v10, v0, Lmal;->h:Landroid/net/Uri;

    .line 64
    .line 65
    iget-object v11, v0, Lmal;->g:Landroid/net/Uri;

    .line 66
    .line 67
    iget-object v13, v0, Lmal;->f:Landroid/net/Uri;

    .line 68
    .line 69
    invoke-virtual {v13}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object v13

    .line 73
    invoke-virtual {v11}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v11

    .line 77
    if-nez v10, :cond_1

    .line 78
    .line 79
    const-string v10, ""

    .line 80
    .line 81
    goto :goto_0

    .line 82
    :cond_1
    invoke-virtual {v10}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v10

    .line 86
    :goto_0
    invoke-virtual {v5, v6, v1}, Lmaw;->s(ILaawz;)V

    .line 87
    .line 88
    .line 89
    new-instance v14, Lmaq;

    .line 90
    .line 91
    invoke-direct {v14, v13, v10, v9}, Lmaq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 92
    .line 93
    .line 94
    invoke-static {v1, v14}, Lmaw;->p(Laawz;Lwrm;)Lufm;

    .line 95
    .line 96
    .line 97
    move-result-object v10

    .line 98
    if-eqz v10, :cond_2

    .line 99
    .line 100
    iget-object v14, v5, Lmaw;->d:Llug;

    .line 101
    .line 102
    sget-object v15, Lufj;->di:Lufj;

    .line 103
    .line 104
    invoke-interface {v14, v15}, Llug;->e(Lufj;)V

    .line 105
    .line 106
    .line 107
    invoke-interface {v4, v10}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 108
    .line 109
    .line 110
    :cond_2
    iget-object v10, v0, Lmal;->i:Ljava/util/List;

    .line 111
    .line 112
    new-instance v14, Lmaq;

    .line 113
    .line 114
    invoke-direct {v14, v13, v10, v12}, Lmaq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 115
    .line 116
    .line 117
    invoke-static {v1, v14}, Lmaw;->p(Laawz;Lwrm;)Lufm;

    .line 118
    .line 119
    .line 120
    move-result-object v10

    .line 121
    if-eqz v10, :cond_3

    .line 122
    .line 123
    iget-object v13, v5, Lmaw;->d:Llug;

    .line 124
    .line 125
    sget-object v14, Lufj;->di:Lufj;

    .line 126
    .line 127
    invoke-interface {v13, v14}, Llug;->e(Lufj;)V

    .line 128
    .line 129
    .line 130
    invoke-interface {v4, v10}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 131
    .line 132
    .line 133
    :cond_3
    new-instance v10, Lhdr;

    .line 134
    .line 135
    const/16 v13, 0xb

    .line 136
    .line 137
    invoke-direct {v10, v11, v13}, Lhdr;-><init>(Ljava/lang/Object;I)V

    .line 138
    .line 139
    .line 140
    invoke-static {v1, v10}, Lmaw;->p(Laawz;Lwrm;)Lufm;

    .line 141
    .line 142
    .line 143
    move-result-object v10

    .line 144
    if-eqz v10, :cond_4

    .line 145
    .line 146
    iget-object v11, v5, Lmaw;->d:Llug;

    .line 147
    .line 148
    sget-object v13, Lufj;->cU:Lufj;

    .line 149
    .line 150
    invoke-interface {v11, v13}, Llug;->e(Lufj;)V

    .line 151
    .line 152
    .line 153
    invoke-interface {v4, v10}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 154
    .line 155
    .line 156
    :cond_4
    :goto_1
    iget-wide v13, v0, Lmal;->m:J

    .line 157
    .line 158
    iget-object v10, v0, Lmal;->k:Ljava/lang/String;

    .line 159
    .line 160
    iget-object v11, v0, Lmal;->j:Llue;

    .line 161
    .line 162
    iget-object v15, v5, Lmaw;->e:Luev;

    .line 163
    .line 164
    invoke-interface {v15}, Luev;->a()J

    .line 165
    .line 166
    .line 167
    move-result-wide v15

    .line 168
    const-wide/16 v17, 0x3e8

    .line 169
    .line 170
    move/from16 p1, v8

    .line 171
    .line 172
    div-long v8, v15, v17

    .line 173
    .line 174
    rem-long v19, v15, v17

    .line 175
    .line 176
    const-wide/32 v21, 0xf4240

    .line 177
    .line 178
    .line 179
    move/from16 v23, v12

    .line 180
    .line 181
    move-wide/from16 v24, v13

    .line 182
    .line 183
    mul-long v12, v19, v21

    .line 184
    .line 185
    long-to-int v12, v12

    .line 186
    invoke-static {v8, v9, v12}, Labak;->c(JI)Laazg;

    .line 187
    .line 188
    .line 189
    move-result-object v8

    .line 190
    const-string v9, "Expected no InvalidProtocolBufferException as data UTF8 validity is not checked."

    .line 191
    .line 192
    const/4 v13, 0x4

    .line 193
    const/16 v14, 0xd

    .line 194
    .line 195
    if-nez v2, :cond_6

    .line 196
    .line 197
    sget-object v0, Lufm;->a:Lufm;

    .line 198
    .line 199
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 200
    .line 201
    .line 202
    move-result-object v0

    .line 203
    iget-object v2, v5, Lmaw;->b:Landroid/content/Context;

    .line 204
    .line 205
    invoke-virtual {v2}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 206
    .line 207
    .line 208
    move-result-object v2

    .line 209
    invoke-virtual {v0}, Laawz;->O()V

    .line 210
    .line 211
    .line 212
    iget-object v12, v0, Laawz;->b:Laaxe;

    .line 213
    .line 214
    check-cast v12, Lufm;

    .line 215
    .line 216
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 217
    .line 218
    .line 219
    iput-object v2, v12, Lufm;->e:Ljava/lang/String;

    .line 220
    .line 221
    invoke-virtual {v0}, Laawz;->O()V

    .line 222
    .line 223
    .line 224
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 225
    .line 226
    check-cast v2, Lufm;

    .line 227
    .line 228
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 229
    .line 230
    .line 231
    iput-object v3, v2, Lufm;->f:Ljava/lang/String;

    .line 232
    .line 233
    invoke-virtual {v0}, Laawz;->O()V

    .line 234
    .line 235
    .line 236
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 237
    .line 238
    check-cast v2, Lufm;

    .line 239
    .line 240
    iput v6, v2, Lufm;->g:I

    .line 241
    .line 242
    invoke-virtual {v5, v11, v10}, Lmaw;->o(Llue;Ljava/lang/String;)Laawz;

    .line 243
    .line 244
    .line 245
    move-result-object v2

    .line 246
    invoke-virtual {v0}, Laawz;->O()V

    .line 247
    .line 248
    .line 249
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 250
    .line 251
    check-cast v3, Lufm;

    .line 252
    .line 253
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 254
    .line 255
    .line 256
    move-result-object v2

    .line 257
    check-cast v2, Lufk;

    .line 258
    .line 259
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 260
    .line 261
    .line 262
    iput-object v2, v3, Lufm;->n:Lufk;

    .line 263
    .line 264
    iget v2, v3, Lufm;->b:I

    .line 265
    .line 266
    or-int/lit8 v2, v2, 0x20

    .line 267
    .line 268
    iput v2, v3, Lufm;->b:I

    .line 269
    .line 270
    invoke-virtual {v0}, Laawz;->O()V

    .line 271
    .line 272
    .line 273
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 274
    .line 275
    check-cast v2, Lufm;

    .line 276
    .line 277
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 278
    .line 279
    .line 280
    iput-object v8, v2, Lufm;->h:Laazg;

    .line 281
    .line 282
    iget v3, v2, Lufm;->b:I

    .line 283
    .line 284
    or-int/lit8 v3, v3, 0x1

    .line 285
    .line 286
    iput v3, v2, Lufm;->b:I

    .line 287
    .line 288
    invoke-virtual {v0}, Laawz;->O()V

    .line 289
    .line 290
    .line 291
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 292
    .line 293
    check-cast v2, Lufm;

    .line 294
    .line 295
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 296
    .line 297
    .line 298
    iput-object v8, v2, Lufm;->i:Laazg;

    .line 299
    .line 300
    iget v3, v2, Lufm;->b:I

    .line 301
    .line 302
    or-int/lit8 v3, v3, 0x2

    .line 303
    .line 304
    iput v3, v2, Lufm;->b:I

    .line 305
    .line 306
    invoke-virtual {v0}, Laawz;->O()V

    .line 307
    .line 308
    .line 309
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 310
    .line 311
    check-cast v2, Lufm;

    .line 312
    .line 313
    move/from16 v3, v23

    .line 314
    .line 315
    iput v3, v2, Lufm;->o:I

    .line 316
    .line 317
    invoke-virtual {v11}, Llue;->c()[B

    .line 318
    .line 319
    .line 320
    move-result-object v2

    .line 321
    sget-object v3, Laawg;->d:Laawg;

    .line 322
    .line 323
    array-length v3, v2

    .line 324
    const/4 v6, 0x0

    .line 325
    :try_start_0
    invoke-static {v2, v6, v3}, Laawg;->B([BII)Laawg;

    .line 326
    .line 327
    .line 328
    move-result-object v2
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_1

    .line 329
    invoke-virtual {v0}, Laawz;->O()V

    .line 330
    .line 331
    .line 332
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 333
    .line 334
    check-cast v3, Lufm;

    .line 335
    .line 336
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 337
    .line 338
    .line 339
    iput-object v2, v3, Lufm;->p:Laawg;

    .line 340
    .line 341
    iget-object v2, v11, Llue;->n:[B

    .line 342
    .line 343
    array-length v3, v2

    .line 344
    :try_start_1
    invoke-static {v2, v6, v3}, Laawg;->B([BII)Laawg;

    .line 345
    .line 346
    .line 347
    move-result-object v2
    :try_end_1
    .catch Laaya; {:try_start_1 .. :try_end_1} :catch_0

    .line 348
    invoke-virtual {v0}, Laawz;->O()V

    .line 349
    .line 350
    .line 351
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 352
    .line 353
    check-cast v3, Lufm;

    .line 354
    .line 355
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 356
    .line 357
    .line 358
    iput-object v2, v3, Lufm;->r:Laawg;

    .line 359
    .line 360
    if-eqz v7, :cond_5

    .line 361
    .line 362
    invoke-static {v11}, Llqe;->d(Llue;)Lufg;

    .line 363
    .line 364
    .line 365
    move-result-object v2

    .line 366
    invoke-virtual {v0}, Laawz;->O()V

    .line 367
    .line 368
    .line 369
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 370
    .line 371
    check-cast v3, Lufm;

    .line 372
    .line 373
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 374
    .line 375
    .line 376
    iput-object v2, v3, Lufm;->d:Ljava/lang/Object;

    .line 377
    .line 378
    iput v13, v3, Lufm;->c:I

    .line 379
    .line 380
    const-wide/16 v8, 0x0

    .line 381
    .line 382
    move-object v10, v11

    .line 383
    const/4 v11, 0x1

    .line 384
    move-wide v6, v15

    .line 385
    invoke-virtual/range {v5 .. v11}, Lmaw;->h(JJLlue;Z)Laazg;

    .line 386
    .line 387
    .line 388
    move-result-object v2

    .line 389
    invoke-virtual {v0}, Laawz;->O()V

    .line 390
    .line 391
    .line 392
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 393
    .line 394
    check-cast v3, Lufm;

    .line 395
    .line 396
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 397
    .line 398
    .line 399
    iput-object v2, v3, Lufm;->l:Laazg;

    .line 400
    .line 401
    iget v2, v3, Lufm;->b:I

    .line 402
    .line 403
    or-int/lit8 v2, v2, 0x10

    .line 404
    .line 405
    iput v2, v3, Lufm;->b:I

    .line 406
    .line 407
    goto :goto_2

    .line 408
    :cond_5
    move-object v10, v11

    .line 409
    move-wide v6, v15

    .line 410
    invoke-static {v10}, Llqe;->e(Llue;)Lufi;

    .line 411
    .line 412
    .line 413
    move-result-object v2

    .line 414
    invoke-virtual {v0}, Laawz;->O()V

    .line 415
    .line 416
    .line 417
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 418
    .line 419
    check-cast v3, Lufm;

    .line 420
    .line 421
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 422
    .line 423
    .line 424
    iput-object v2, v3, Lufm;->d:Ljava/lang/Object;

    .line 425
    .line 426
    iput v14, v3, Lufm;->c:I

    .line 427
    .line 428
    const-wide/16 v8, 0x0

    .line 429
    .line 430
    const/4 v11, 0x0

    .line 431
    invoke-virtual/range {v5 .. v11}, Lmaw;->h(JJLlue;Z)Laazg;

    .line 432
    .line 433
    .line 434
    move-result-object v2

    .line 435
    invoke-virtual {v0}, Laawz;->O()V

    .line 436
    .line 437
    .line 438
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 439
    .line 440
    check-cast v3, Lufm;

    .line 441
    .line 442
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 443
    .line 444
    .line 445
    iput-object v2, v3, Lufm;->l:Laazg;

    .line 446
    .line 447
    iget v2, v3, Lufm;->b:I

    .line 448
    .line 449
    or-int/lit8 v2, v2, 0x10

    .line 450
    .line 451
    iput v2, v3, Lufm;->b:I

    .line 452
    .line 453
    :goto_2
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 454
    .line 455
    .line 456
    move-result-object v0

    .line 457
    check-cast v0, Lufm;

    .line 458
    .line 459
    move-object/from16 v26, v4

    .line 460
    .line 461
    const/4 v12, 0x1

    .line 462
    goto/16 :goto_1d

    .line 463
    .line 464
    :catch_0
    move-exception v0

    .line 465
    new-instance v1, Ljava/lang/AssertionError;

    .line 466
    .line 467
    invoke-direct {v1, v9, v0}, Ljava/lang/AssertionError;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 468
    .line 469
    .line 470
    throw v1

    .line 471
    :catch_1
    move-exception v0

    .line 472
    new-instance v1, Ljava/lang/AssertionError;

    .line 473
    .line 474
    invoke-direct {v1, v9, v0}, Ljava/lang/AssertionError;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 475
    .line 476
    .line 477
    throw v1

    .line 478
    :cond_6
    move-object v3, v11

    .line 479
    move-wide v11, v15

    .line 480
    invoke-virtual {v2}, Laaxe;->q()Laawz;

    .line 481
    .line 482
    .line 483
    move-result-object v15

    .line 484
    invoke-virtual {v15}, Laawz;->O()V

    .line 485
    .line 486
    .line 487
    iget-object v13, v15, Laawz;->b:Laaxe;

    .line 488
    .line 489
    check-cast v13, Lufm;

    .line 490
    .line 491
    iput v6, v13, Lufm;->g:I

    .line 492
    .line 493
    invoke-virtual {v5, v3, v10}, Lmaw;->o(Llue;Ljava/lang/String;)Laawz;

    .line 494
    .line 495
    .line 496
    move-result-object v6

    .line 497
    invoke-virtual {v15}, Laawz;->O()V

    .line 498
    .line 499
    .line 500
    iget-object v13, v15, Laawz;->b:Laaxe;

    .line 501
    .line 502
    check-cast v13, Lufm;

    .line 503
    .line 504
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 505
    .line 506
    .line 507
    move-result-object v6

    .line 508
    check-cast v6, Lufk;

    .line 509
    .line 510
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 511
    .line 512
    .line 513
    iput-object v6, v13, Lufm;->n:Lufk;

    .line 514
    .line 515
    iget v6, v13, Lufm;->b:I

    .line 516
    .line 517
    or-int/lit8 v6, v6, 0x20

    .line 518
    .line 519
    iput v6, v13, Lufm;->b:I

    .line 520
    .line 521
    invoke-virtual {v15}, Laawz;->O()V

    .line 522
    .line 523
    .line 524
    iget-object v6, v15, Laawz;->b:Laaxe;

    .line 525
    .line 526
    check-cast v6, Lufm;

    .line 527
    .line 528
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 529
    .line 530
    .line 531
    iput-object v8, v6, Lufm;->i:Laazg;

    .line 532
    .line 533
    iget v8, v6, Lufm;->b:I

    .line 534
    .line 535
    or-int/lit8 v8, v8, 0x2

    .line 536
    .line 537
    iput v8, v6, Lufm;->b:I

    .line 538
    .line 539
    invoke-virtual {v3}, Llue;->c()[B

    .line 540
    .line 541
    .line 542
    move-result-object v6

    .line 543
    sget-object v8, Laawg;->d:Laawg;

    .line 544
    .line 545
    array-length v8, v6

    .line 546
    const/4 v13, 0x0

    .line 547
    :try_start_2
    invoke-static {v6, v13, v8}, Laawg;->B([BII)Laawg;

    .line 548
    .line 549
    .line 550
    move-result-object v6
    :try_end_2
    .catch Laaya; {:try_start_2 .. :try_end_2} :catch_3

    .line 551
    invoke-virtual {v15}, Laawz;->O()V

    .line 552
    .line 553
    .line 554
    iget-object v8, v15, Laawz;->b:Laaxe;

    .line 555
    .line 556
    check-cast v8, Lufm;

    .line 557
    .line 558
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 559
    .line 560
    .line 561
    iput-object v6, v8, Lufm;->p:Laawg;

    .line 562
    .line 563
    iget-object v6, v3, Llue;->n:[B

    .line 564
    .line 565
    array-length v8, v6

    .line 566
    :try_start_3
    invoke-static {v6, v13, v8}, Laawg;->B([BII)Laawg;

    .line 567
    .line 568
    .line 569
    move-result-object v6
    :try_end_3
    .catch Laaya; {:try_start_3 .. :try_end_3} :catch_2

    .line 570
    invoke-virtual {v15}, Laawz;->O()V

    .line 571
    .line 572
    .line 573
    iget-object v8, v15, Laawz;->b:Laaxe;

    .line 574
    .line 575
    check-cast v8, Lufm;

    .line 576
    .line 577
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 578
    .line 579
    .line 580
    iput-object v6, v8, Lufm;->r:Laawg;

    .line 581
    .line 582
    iget v6, v3, Llue;->c:I

    .line 583
    .line 584
    iget v8, v2, Lufm;->g:I

    .line 585
    .line 586
    if-eq v8, v6, :cond_7

    .line 587
    .line 588
    const/4 v6, 0x1

    .line 589
    goto :goto_3

    .line 590
    :cond_7
    const/4 v6, 0x0

    .line 591
    :goto_3
    if-eqz v6, :cond_8

    .line 592
    .line 593
    iget-object v8, v5, Lmaw;->d:Llug;

    .line 594
    .line 595
    sget-object v9, Lufj;->cX:Lufj;

    .line 596
    .line 597
    invoke-interface {v8, v9}, Llug;->e(Lufj;)V

    .line 598
    .line 599
    .line 600
    invoke-interface {v4, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 601
    .line 602
    .line 603
    :cond_8
    iget-object v8, v3, Llue;->e:Ljava/lang/String;

    .line 604
    .line 605
    iget-object v9, v3, Llue;->g:Landroid/net/Uri;

    .line 606
    .line 607
    invoke-static {v8}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 608
    .line 609
    .line 610
    move-result v13

    .line 611
    if-nez v13, :cond_9

    .line 612
    .line 613
    iget v13, v2, Lufm;->c:I

    .line 614
    .line 615
    if-ne v13, v14, :cond_9

    .line 616
    .line 617
    const/4 v13, 0x1

    .line 618
    goto :goto_4

    .line 619
    :cond_9
    const/4 v13, 0x0

    .line 620
    :goto_4
    if-eqz v9, :cond_a

    .line 621
    .line 622
    iget v14, v2, Lufm;->c:I

    .line 623
    .line 624
    move-object/from16 v26, v4

    .line 625
    .line 626
    const/4 v4, 0x4

    .line 627
    if-ne v14, v4, :cond_b

    .line 628
    .line 629
    const/4 v4, 0x1

    .line 630
    goto :goto_5

    .line 631
    :cond_a
    move-object/from16 v26, v4

    .line 632
    .line 633
    :cond_b
    const/4 v4, 0x0

    .line 634
    :goto_5
    or-int/2addr v13, v4

    .line 635
    if-eqz v13, :cond_c

    .line 636
    .line 637
    iget-object v4, v5, Lmaw;->d:Llug;

    .line 638
    .line 639
    sget-object v14, Lufj;->cY:Lufj;

    .line 640
    .line 641
    invoke-interface {v4, v14}, Llug;->e(Lufj;)V

    .line 642
    .line 643
    .line 644
    :cond_c
    iget v4, v2, Lufm;->c:I

    .line 645
    .line 646
    const/4 v14, 0x4

    .line 647
    if-ne v4, v14, :cond_e

    .line 648
    .line 649
    if-ne v4, v14, :cond_d

    .line 650
    .line 651
    iget-object v4, v2, Lufm;->d:Ljava/lang/Object;

    .line 652
    .line 653
    check-cast v4, Lufg;

    .line 654
    .line 655
    goto :goto_6

    .line 656
    :cond_d
    sget-object v4, Lufg;->a:Lufg;

    .line 657
    .line 658
    :goto_6
    iget-object v4, v4, Lufg;->c:Ljava/lang/String;

    .line 659
    .line 660
    invoke-virtual {v4, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 661
    .line 662
    .line 663
    move-result v4

    .line 664
    if-nez v4, :cond_e

    .line 665
    .line 666
    const/4 v4, 0x1

    .line 667
    goto :goto_7

    .line 668
    :cond_e
    const/4 v4, 0x0

    .line 669
    :goto_7
    if-eqz v4, :cond_f

    .line 670
    .line 671
    iget-object v14, v5, Lmaw;->d:Llug;

    .line 672
    .line 673
    move/from16 v27, v4

    .line 674
    .line 675
    sget-object v4, Lufj;->cZ:Lufj;

    .line 676
    .line 677
    invoke-interface {v14, v4}, Llug;->e(Lufj;)V

    .line 678
    .line 679
    .line 680
    goto :goto_8

    .line 681
    :cond_f
    move/from16 v27, v4

    .line 682
    .line 683
    :goto_8
    iget v4, v2, Lufm;->c:I

    .line 684
    .line 685
    const/16 v14, 0xd

    .line 686
    .line 687
    if-ne v4, v14, :cond_14

    .line 688
    .line 689
    if-ne v4, v14, :cond_10

    .line 690
    .line 691
    iget-object v4, v2, Lufm;->d:Ljava/lang/Object;

    .line 692
    .line 693
    check-cast v4, Lufi;

    .line 694
    .line 695
    goto :goto_9

    .line 696
    :cond_10
    sget-object v4, Lufi;->a:Lufi;

    .line 697
    .line 698
    :goto_9
    iget-object v4, v4, Lufi;->c:Ljava/lang/String;

    .line 699
    .line 700
    invoke-static {v9, v4}, Lmaw;->l(Landroid/net/Uri;Ljava/lang/String;)Z

    .line 701
    .line 702
    .line 703
    move-result v4

    .line 704
    if-eqz v4, :cond_13

    .line 705
    .line 706
    iget-object v4, v3, Llue;->l:Landroid/net/Uri;

    .line 707
    .line 708
    iget v9, v2, Lufm;->c:I

    .line 709
    .line 710
    if-ne v9, v14, :cond_11

    .line 711
    .line 712
    iget-object v9, v2, Lufm;->d:Ljava/lang/Object;

    .line 713
    .line 714
    check-cast v9, Lufi;

    .line 715
    .line 716
    goto :goto_a

    .line 717
    :cond_11
    sget-object v9, Lufi;->a:Lufi;

    .line 718
    .line 719
    :goto_a
    iget-object v9, v9, Lufi;->g:Ljava/lang/String;

    .line 720
    .line 721
    invoke-static {v4, v9}, Lmaw;->l(Landroid/net/Uri;Ljava/lang/String;)Z

    .line 722
    .line 723
    .line 724
    move-result v4

    .line 725
    if-eqz v4, :cond_13

    .line 726
    .line 727
    iget v4, v2, Lufm;->c:I

    .line 728
    .line 729
    if-ne v4, v14, :cond_12

    .line 730
    .line 731
    iget-object v4, v2, Lufm;->d:Ljava/lang/Object;

    .line 732
    .line 733
    check-cast v4, Lufi;

    .line 734
    .line 735
    goto :goto_b

    .line 736
    :cond_12
    sget-object v4, Lufi;->a:Lufi;

    .line 737
    .line 738
    :goto_b
    iget-object v9, v3, Llue;->m:Landroid/os/Bundle;

    .line 739
    .line 740
    iget-object v4, v4, Lufi;->h:Laaxu;

    .line 741
    .line 742
    invoke-static {v9}, Llqe;->g(Landroid/os/Bundle;)Ljava/util/List;

    .line 743
    .line 744
    .line 745
    move-result-object v9

    .line 746
    invoke-interface {v4, v9}, Ljava/util/List;->equals(Ljava/lang/Object;)Z

    .line 747
    .line 748
    .line 749
    move-result v4

    .line 750
    if-nez v4, :cond_14

    .line 751
    .line 752
    :cond_13
    const/4 v4, 0x1

    .line 753
    goto :goto_c

    .line 754
    :cond_14
    const/4 v4, 0x0

    .line 755
    :goto_c
    if-eqz v4, :cond_15

    .line 756
    .line 757
    iget-object v9, v5, Lmaw;->d:Llug;

    .line 758
    .line 759
    sget-object v14, Lufj;->da:Lufj;

    .line 760
    .line 761
    invoke-interface {v9, v14}, Llug;->e(Lufj;)V

    .line 762
    .line 763
    .line 764
    :cond_15
    iget v9, v2, Lufm;->c:I

    .line 765
    .line 766
    const/16 v14, 0xd

    .line 767
    .line 768
    if-ne v9, v14, :cond_17

    .line 769
    .line 770
    if-ne v9, v14, :cond_16

    .line 771
    .line 772
    iget-object v9, v2, Lufm;->d:Ljava/lang/Object;

    .line 773
    .line 774
    check-cast v9, Lufi;

    .line 775
    .line 776
    goto :goto_d

    .line 777
    :cond_16
    sget-object v9, Lufi;->a:Lufi;

    .line 778
    .line 779
    :goto_d
    iget-object v14, v3, Llue;->j:Landroid/net/Uri;

    .line 780
    .line 781
    iget-object v9, v9, Lufi;->e:Ljava/lang/String;

    .line 782
    .line 783
    invoke-virtual {v14}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 784
    .line 785
    .line 786
    move-result-object v14

    .line 787
    invoke-virtual {v9, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 788
    .line 789
    .line 790
    move-result v9

    .line 791
    if-nez v9, :cond_17

    .line 792
    .line 793
    const/4 v9, 0x1

    .line 794
    goto :goto_e

    .line 795
    :cond_17
    const/4 v9, 0x0

    .line 796
    :goto_e
    if-eqz v9, :cond_18

    .line 797
    .line 798
    iget-object v14, v5, Lmaw;->d:Llug;

    .line 799
    .line 800
    move/from16 v28, v4

    .line 801
    .line 802
    sget-object v4, Lufj;->dc:Lufj;

    .line 803
    .line 804
    invoke-interface {v14, v4}, Llug;->e(Lufj;)V

    .line 805
    .line 806
    .line 807
    goto :goto_f

    .line 808
    :cond_18
    move/from16 v28, v4

    .line 809
    .line 810
    :goto_f
    iget-object v4, v3, Llue;->k:Llui;

    .line 811
    .line 812
    iget v14, v2, Lufm;->c:I

    .line 813
    .line 814
    move-object/from16 v29, v3

    .line 815
    .line 816
    const/4 v3, 0x4

    .line 817
    if-ne v14, v3, :cond_19

    .line 818
    .line 819
    iget-object v3, v2, Lufm;->d:Ljava/lang/Object;

    .line 820
    .line 821
    check-cast v3, Lufg;

    .line 822
    .line 823
    iget v14, v3, Lufg;->b:I

    .line 824
    .line 825
    const/16 v23, 0x1

    .line 826
    .line 827
    and-int/lit8 v14, v14, 0x1

    .line 828
    .line 829
    if-eqz v14, :cond_1b

    .line 830
    .line 831
    iget-object v3, v3, Lufg;->e:Lufl;

    .line 832
    .line 833
    if-nez v3, :cond_1c

    .line 834
    .line 835
    sget-object v3, Lufl;->a:Lufl;

    .line 836
    .line 837
    goto :goto_11

    .line 838
    :cond_19
    const/16 v3, 0xd

    .line 839
    .line 840
    if-ne v14, v3, :cond_1a

    .line 841
    .line 842
    iget-object v3, v2, Lufm;->d:Ljava/lang/Object;

    .line 843
    .line 844
    check-cast v3, Lufi;

    .line 845
    .line 846
    goto :goto_10

    .line 847
    :cond_1a
    sget-object v3, Lufi;->a:Lufi;

    .line 848
    .line 849
    :goto_10
    iget v14, v3, Lufi;->b:I

    .line 850
    .line 851
    const/16 v23, 0x1

    .line 852
    .line 853
    and-int/lit8 v14, v14, 0x1

    .line 854
    .line 855
    if-eqz v14, :cond_1b

    .line 856
    .line 857
    iget-object v3, v3, Lufi;->f:Lufl;

    .line 858
    .line 859
    if-nez v3, :cond_1c

    .line 860
    .line 861
    sget-object v3, Lufl;->a:Lufl;

    .line 862
    .line 863
    goto :goto_11

    .line 864
    :cond_1b
    const/4 v3, 0x0

    .line 865
    :cond_1c
    :goto_11
    if-nez v4, :cond_1d

    .line 866
    .line 867
    const/4 v14, 0x0

    .line 868
    goto :goto_12

    .line 869
    :cond_1d
    invoke-static {v4}, Llqe;->f(Llui;)Lufl;

    .line 870
    .line 871
    .line 872
    move-result-object v14

    .line 873
    :goto_12
    invoke-static {v14, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 874
    .line 875
    .line 876
    move-result v3

    .line 877
    if-nez v3, :cond_1f

    .line 878
    .line 879
    if-eqz v8, :cond_1e

    .line 880
    .line 881
    iget-object v8, v5, Lmaw;->d:Llug;

    .line 882
    .line 883
    sget-object v14, Lufj;->de:Lufj;

    .line 884
    .line 885
    invoke-interface {v8, v14}, Llug;->e(Lufj;)V

    .line 886
    .line 887
    .line 888
    goto :goto_13

    .line 889
    :cond_1e
    iget-object v8, v5, Lmaw;->d:Llug;

    .line 890
    .line 891
    sget-object v14, Lufj;->dd:Lufj;

    .line 892
    .line 893
    invoke-interface {v8, v14}, Llug;->e(Lufj;)V

    .line 894
    .line 895
    .line 896
    :cond_1f
    :goto_13
    if-nez v6, :cond_2f

    .line 897
    .line 898
    if-nez v13, :cond_2f

    .line 899
    .line 900
    if-nez v27, :cond_2f

    .line 901
    .line 902
    if-nez v28, :cond_2f

    .line 903
    .line 904
    if-nez v9, :cond_2f

    .line 905
    .line 906
    if-eqz v3, :cond_2f

    .line 907
    .line 908
    iget-object v3, v2, Lufm;->l:Laazg;

    .line 909
    .line 910
    if-nez v3, :cond_20

    .line 911
    .line 912
    sget-object v3, Laazg;->a:Laazg;

    .line 913
    .line 914
    :cond_20
    invoke-static {v3}, Labak;->a(Laazg;)J

    .line 915
    .line 916
    .line 917
    move-result-wide v8

    .line 918
    sub-long/2addr v8, v11

    .line 919
    if-eqz v4, :cond_21

    .line 920
    .line 921
    iget v3, v4, Llui;->a:I

    .line 922
    .line 923
    invoke-static {v3}, Llqe;->h(I)I

    .line 924
    .line 925
    .line 926
    move-result v3

    .line 927
    goto :goto_14

    .line 928
    :cond_21
    move/from16 v3, p1

    .line 929
    .line 930
    :goto_14
    invoke-virtual {v5, v8, v9, v3, v7}, Lmaw;->m(JIZ)J

    .line 931
    .line 932
    .line 933
    move-result-wide v3

    .line 934
    if-eqz v7, :cond_23

    .line 935
    .line 936
    iget-object v6, v15, Laawz;->b:Laaxe;

    .line 937
    .line 938
    check-cast v6, Lufm;

    .line 939
    .line 940
    iget v7, v6, Lufm;->c:I

    .line 941
    .line 942
    const/4 v14, 0x4

    .line 943
    if-ne v7, v14, :cond_22

    .line 944
    .line 945
    iget-object v6, v6, Lufm;->d:Ljava/lang/Object;

    .line 946
    .line 947
    check-cast v6, Lufg;

    .line 948
    .line 949
    goto :goto_15

    .line 950
    :cond_22
    sget-object v6, Lufg;->a:Lufg;

    .line 951
    .line 952
    :goto_15
    iget-object v0, v0, Lmal;->l:Luff;

    .line 953
    .line 954
    invoke-virtual {v6}, Laaxe;->q()Laawz;

    .line 955
    .line 956
    .line 957
    move-result-object v6

    .line 958
    invoke-virtual {v6}, Laawz;->O()V

    .line 959
    .line 960
    .line 961
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 962
    .line 963
    check-cast v7, Lufg;

    .line 964
    .line 965
    invoke-virtual {v0}, Luff;->a()I

    .line 966
    .line 967
    .line 968
    move-result v0

    .line 969
    iput v0, v7, Lufg;->d:I

    .line 970
    .line 971
    invoke-virtual {v15}, Laawz;->O()V

    .line 972
    .line 973
    .line 974
    iget-object v0, v15, Laawz;->b:Laaxe;

    .line 975
    .line 976
    check-cast v0, Lufm;

    .line 977
    .line 978
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 979
    .line 980
    .line 981
    move-result-object v6

    .line 982
    check-cast v6, Lufg;

    .line 983
    .line 984
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 985
    .line 986
    .line 987
    iput-object v6, v0, Lufm;->d:Ljava/lang/Object;

    .line 988
    .line 989
    const/4 v14, 0x4

    .line 990
    iput v14, v0, Lufm;->c:I

    .line 991
    .line 992
    :cond_23
    iget-object v0, v5, Lmaw;->c:Llty;

    .line 993
    .line 994
    invoke-interface {v0, v10}, Llty;->G(Ljava/lang/String;)J

    .line 995
    .line 996
    .line 997
    move-result-wide v6

    .line 998
    const-wide/16 v8, 0x1e

    .line 999
    .line 1000
    add-long/2addr v6, v8

    .line 1001
    iget-object v0, v2, Lufm;->j:Laazg;

    .line 1002
    .line 1003
    if-nez v0, :cond_24

    .line 1004
    .line 1005
    sget-object v0, Laazg;->a:Laazg;

    .line 1006
    .line 1007
    :cond_24
    invoke-static {v0}, Labak;->a(Laazg;)J

    .line 1008
    .line 1009
    .line 1010
    move-result-wide v8

    .line 1011
    cmp-long v0, v8, v11

    .line 1012
    .line 1013
    if-gez v0, :cond_28

    .line 1014
    .line 1015
    iget-object v0, v2, Lufm;->j:Laazg;

    .line 1016
    .line 1017
    if-nez v0, :cond_25

    .line 1018
    .line 1019
    sget-object v0, Laazg;->a:Laazg;

    .line 1020
    .line 1021
    :cond_25
    invoke-static {v0}, Labak;->a(Laazg;)J

    .line 1022
    .line 1023
    .line 1024
    move-result-wide v8

    .line 1025
    sub-long v8, v11, v8

    .line 1026
    .line 1027
    mul-long v6, v6, v17

    .line 1028
    .line 1029
    cmp-long v0, v8, v6

    .line 1030
    .line 1031
    if-gez v0, :cond_28

    .line 1032
    .line 1033
    iget-object v0, v2, Lufm;->j:Laazg;

    .line 1034
    .line 1035
    if-nez v0, :cond_26

    .line 1036
    .line 1037
    sget-object v0, Laazg;->a:Laazg;

    .line 1038
    .line 1039
    :cond_26
    iget-object v6, v2, Lufm;->k:Laazg;

    .line 1040
    .line 1041
    if-nez v6, :cond_27

    .line 1042
    .line 1043
    sget-object v6, Laazg;->a:Laazg;

    .line 1044
    .line 1045
    :cond_27
    invoke-static {v0, v6}, Lzzf;->a(Laazg;Laazg;)I

    .line 1046
    .line 1047
    .line 1048
    move-result v0

    .line 1049
    if-lez v0, :cond_28

    .line 1050
    .line 1051
    const/4 v0, 0x1

    .line 1052
    goto :goto_16

    .line 1053
    :cond_28
    const/4 v0, 0x0

    .line 1054
    :goto_16
    add-long/2addr v3, v11

    .line 1055
    rem-long v6, v3, v17

    .line 1056
    .line 1057
    mul-long v6, v6, v21

    .line 1058
    .line 1059
    div-long v3, v3, v17

    .line 1060
    .line 1061
    long-to-int v6, v6

    .line 1062
    invoke-static {v3, v4, v6}, Labak;->c(JI)Laazg;

    .line 1063
    .line 1064
    .line 1065
    move-result-object v3

    .line 1066
    if-nez v0, :cond_2d

    .line 1067
    .line 1068
    iget-object v0, v5, Lmaw;->f:Lmax;

    .line 1069
    .line 1070
    iget v4, v2, Lufm;->g:I

    .line 1071
    .line 1072
    invoke-virtual {v0, v4}, Lmax;->a(I)Landroid/app/job/JobInfo;

    .line 1073
    .line 1074
    .line 1075
    move-result-object v0

    .line 1076
    if-eqz v0, :cond_2c

    .line 1077
    .line 1078
    iget-object v0, v2, Lufm;->n:Lufk;

    .line 1079
    .line 1080
    if-nez v0, :cond_29

    .line 1081
    .line 1082
    sget-object v0, Lufk;->a:Lufk;

    .line 1083
    .line 1084
    :cond_29
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 1085
    .line 1086
    check-cast v4, Lufm;

    .line 1087
    .line 1088
    iget-object v4, v4, Lufm;->n:Lufk;

    .line 1089
    .line 1090
    if-nez v4, :cond_2a

    .line 1091
    .line 1092
    sget-object v4, Lufk;->a:Lufk;

    .line 1093
    .line 1094
    :cond_2a
    invoke-virtual {v0, v4}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 1095
    .line 1096
    .line 1097
    move-result v0

    .line 1098
    if-eqz v0, :cond_2c

    .line 1099
    .line 1100
    iget-object v0, v2, Lufm;->l:Laazg;

    .line 1101
    .line 1102
    if-nez v0, :cond_2b

    .line 1103
    .line 1104
    sget-object v0, Laazg;->a:Laazg;

    .line 1105
    .line 1106
    :cond_2b
    invoke-virtual {v0, v3}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 1107
    .line 1108
    .line 1109
    move-result v0

    .line 1110
    if-eqz v0, :cond_2c

    .line 1111
    .line 1112
    const-wide/16 v6, 0x0

    .line 1113
    .line 1114
    cmp-long v0, v24, v6

    .line 1115
    .line 1116
    if-lez v0, :cond_2d

    .line 1117
    .line 1118
    :cond_2c
    const/4 v9, 0x1

    .line 1119
    goto :goto_17

    .line 1120
    :cond_2d
    const/4 v9, 0x0

    .line 1121
    :goto_17
    if-nez v9, :cond_2e

    .line 1122
    .line 1123
    iget-object v3, v2, Lufm;->l:Laazg;

    .line 1124
    .line 1125
    if-nez v3, :cond_2e

    .line 1126
    .line 1127
    sget-object v3, Laazg;->a:Laazg;

    .line 1128
    .line 1129
    :cond_2e
    invoke-virtual {v15}, Laawz;->O()V

    .line 1130
    .line 1131
    .line 1132
    iget-object v0, v15, Laawz;->b:Laaxe;

    .line 1133
    .line 1134
    check-cast v0, Lufm;

    .line 1135
    .line 1136
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1137
    .line 1138
    .line 1139
    iput-object v3, v0, Lufm;->l:Laazg;

    .line 1140
    .line 1141
    iget v3, v0, Lufm;->b:I

    .line 1142
    .line 1143
    or-int/lit8 v3, v3, 0x10

    .line 1144
    .line 1145
    iput v3, v0, Lufm;->b:I

    .line 1146
    .line 1147
    move v3, v9

    .line 1148
    goto/16 :goto_1a

    .line 1149
    .line 1150
    :cond_2f
    iget-object v0, v15, Laawz;->b:Laaxe;

    .line 1151
    .line 1152
    check-cast v0, Lufm;

    .line 1153
    .line 1154
    iget-object v0, v0, Lufm;->k:Laazg;

    .line 1155
    .line 1156
    if-nez v0, :cond_30

    .line 1157
    .line 1158
    sget-object v0, Laazg;->a:Laazg;

    .line 1159
    .line 1160
    :cond_30
    invoke-static {v0}, Labak;->a(Laazg;)J

    .line 1161
    .line 1162
    .line 1163
    move-result-wide v8

    .line 1164
    invoke-virtual {v15}, Laawz;->O()V

    .line 1165
    .line 1166
    .line 1167
    iget-object v0, v15, Laawz;->b:Laaxe;

    .line 1168
    .line 1169
    check-cast v0, Lufm;

    .line 1170
    .line 1171
    iget v3, v0, Lufm;->c:I

    .line 1172
    .line 1173
    const/4 v14, 0x4

    .line 1174
    if-ne v3, v14, :cond_31

    .line 1175
    .line 1176
    const/4 v6, 0x0

    .line 1177
    iput v6, v0, Lufm;->c:I

    .line 1178
    .line 1179
    const/4 v3, 0x0

    .line 1180
    iput-object v3, v0, Lufm;->d:Ljava/lang/Object;

    .line 1181
    .line 1182
    goto :goto_18

    .line 1183
    :cond_31
    const/4 v3, 0x0

    .line 1184
    const/4 v6, 0x0

    .line 1185
    :goto_18
    invoke-virtual {v15}, Laawz;->O()V

    .line 1186
    .line 1187
    .line 1188
    iget-object v0, v15, Laawz;->b:Laaxe;

    .line 1189
    .line 1190
    check-cast v0, Lufm;

    .line 1191
    .line 1192
    iget v4, v0, Lufm;->c:I

    .line 1193
    .line 1194
    const/16 v14, 0xd

    .line 1195
    .line 1196
    if-ne v4, v14, :cond_32

    .line 1197
    .line 1198
    iput v6, v0, Lufm;->c:I

    .line 1199
    .line 1200
    iput-object v3, v0, Lufm;->d:Ljava/lang/Object;

    .line 1201
    .line 1202
    :cond_32
    invoke-virtual {v15}, Laawz;->O()V

    .line 1203
    .line 1204
    .line 1205
    iget-object v0, v15, Laawz;->b:Laaxe;

    .line 1206
    .line 1207
    check-cast v0, Lufm;

    .line 1208
    .line 1209
    iput-object v3, v0, Lufm;->j:Laazg;

    .line 1210
    .line 1211
    iget v4, v0, Lufm;->b:I

    .line 1212
    .line 1213
    and-int/lit8 v4, v4, -0x5

    .line 1214
    .line 1215
    iput v4, v0, Lufm;->b:I

    .line 1216
    .line 1217
    invoke-virtual {v15}, Laawz;->O()V

    .line 1218
    .line 1219
    .line 1220
    iget-object v0, v15, Laawz;->b:Laaxe;

    .line 1221
    .line 1222
    check-cast v0, Lufm;

    .line 1223
    .line 1224
    iput-object v3, v0, Lufm;->k:Laazg;

    .line 1225
    .line 1226
    iget v3, v0, Lufm;->b:I

    .line 1227
    .line 1228
    and-int/lit8 v3, v3, -0x9

    .line 1229
    .line 1230
    iput v3, v0, Lufm;->b:I

    .line 1231
    .line 1232
    invoke-virtual {v15}, Laawz;->O()V

    .line 1233
    .line 1234
    .line 1235
    iget-object v0, v15, Laawz;->b:Laaxe;

    .line 1236
    .line 1237
    check-cast v0, Lufm;

    .line 1238
    .line 1239
    sget-object v3, Lufm;->a:Lufm;

    .line 1240
    .line 1241
    iget-object v3, v3, Lufm;->m:Ljava/lang/String;

    .line 1242
    .line 1243
    iput-object v3, v0, Lufm;->m:Ljava/lang/String;

    .line 1244
    .line 1245
    if-eqz v7, :cond_33

    .line 1246
    .line 1247
    invoke-static/range {v29 .. v29}, Llqe;->d(Llue;)Lufg;

    .line 1248
    .line 1249
    .line 1250
    move-result-object v0

    .line 1251
    invoke-virtual {v15}, Laawz;->O()V

    .line 1252
    .line 1253
    .line 1254
    iget-object v3, v15, Laawz;->b:Laaxe;

    .line 1255
    .line 1256
    check-cast v3, Lufm;

    .line 1257
    .line 1258
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1259
    .line 1260
    .line 1261
    iput-object v0, v3, Lufm;->d:Ljava/lang/Object;

    .line 1262
    .line 1263
    const/4 v14, 0x4

    .line 1264
    iput v14, v3, Lufm;->c:I

    .line 1265
    .line 1266
    move-wide v6, v11

    .line 1267
    const/4 v11, 0x1

    .line 1268
    move-object/from16 v10, v29

    .line 1269
    .line 1270
    invoke-virtual/range {v5 .. v11}, Lmaw;->h(JJLlue;Z)Laazg;

    .line 1271
    .line 1272
    .line 1273
    move-result-object v0

    .line 1274
    invoke-virtual {v15}, Laawz;->O()V

    .line 1275
    .line 1276
    .line 1277
    iget-object v3, v15, Laawz;->b:Laaxe;

    .line 1278
    .line 1279
    check-cast v3, Lufm;

    .line 1280
    .line 1281
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1282
    .line 1283
    .line 1284
    iput-object v0, v3, Lufm;->l:Laazg;

    .line 1285
    .line 1286
    iget v0, v3, Lufm;->b:I

    .line 1287
    .line 1288
    or-int/lit8 v0, v0, 0x10

    .line 1289
    .line 1290
    iput v0, v3, Lufm;->b:I

    .line 1291
    .line 1292
    goto :goto_19

    .line 1293
    :cond_33
    move-wide v6, v11

    .line 1294
    move-object/from16 v10, v29

    .line 1295
    .line 1296
    invoke-static {v10}, Llqe;->e(Llue;)Lufi;

    .line 1297
    .line 1298
    .line 1299
    move-result-object v0

    .line 1300
    invoke-virtual {v15}, Laawz;->O()V

    .line 1301
    .line 1302
    .line 1303
    iget-object v3, v15, Laawz;->b:Laaxe;

    .line 1304
    .line 1305
    check-cast v3, Lufm;

    .line 1306
    .line 1307
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1308
    .line 1309
    .line 1310
    iput-object v0, v3, Lufm;->d:Ljava/lang/Object;

    .line 1311
    .line 1312
    const/16 v14, 0xd

    .line 1313
    .line 1314
    iput v14, v3, Lufm;->c:I

    .line 1315
    .line 1316
    const/4 v11, 0x0

    .line 1317
    invoke-virtual/range {v5 .. v11}, Lmaw;->h(JJLlue;Z)Laazg;

    .line 1318
    .line 1319
    .line 1320
    move-result-object v0

    .line 1321
    invoke-virtual {v15}, Laawz;->O()V

    .line 1322
    .line 1323
    .line 1324
    iget-object v3, v15, Laawz;->b:Laaxe;

    .line 1325
    .line 1326
    check-cast v3, Lufm;

    .line 1327
    .line 1328
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1329
    .line 1330
    .line 1331
    iput-object v0, v3, Lufm;->l:Laazg;

    .line 1332
    .line 1333
    iget v0, v3, Lufm;->b:I

    .line 1334
    .line 1335
    or-int/lit8 v0, v0, 0x10

    .line 1336
    .line 1337
    iput v0, v3, Lufm;->b:I

    .line 1338
    .line 1339
    :goto_19
    const/4 v3, 0x1

    .line 1340
    :goto_1a
    if-eqz v3, :cond_34

    .line 1341
    .line 1342
    const/4 v0, 0x3

    .line 1343
    goto :goto_1b

    .line 1344
    :cond_34
    iget v0, v2, Lufm;->o:I

    .line 1345
    .line 1346
    invoke-static {v0}, La;->aA(I)I

    .line 1347
    .line 1348
    .line 1349
    move-result v0

    .line 1350
    if-nez v0, :cond_35

    .line 1351
    .line 1352
    const/4 v0, 0x1

    .line 1353
    :cond_35
    :goto_1b
    invoke-virtual {v15}, Laawz;->O()V

    .line 1354
    .line 1355
    .line 1356
    iget-object v2, v15, Laawz;->b:Laaxe;

    .line 1357
    .line 1358
    check-cast v2, Lufm;

    .line 1359
    .line 1360
    const/4 v4, 0x1

    .line 1361
    if-ne v0, v4, :cond_36

    .line 1362
    .line 1363
    invoke-static {}, Laaxv;->b()I

    .line 1364
    .line 1365
    .line 1366
    move-result v0

    .line 1367
    goto :goto_1c

    .line 1368
    :cond_36
    add-int/lit8 v0, v0, -0x2

    .line 1369
    .line 1370
    :goto_1c
    iput v0, v2, Lufm;->o:I

    .line 1371
    .line 1372
    invoke-virtual {v15}, Laawz;->J()Laaxe;

    .line 1373
    .line 1374
    .line 1375
    move-result-object v0

    .line 1376
    check-cast v0, Lufm;

    .line 1377
    .line 1378
    move v12, v3

    .line 1379
    :goto_1d
    invoke-virtual {v1, v0}, Laawz;->bf(Lufm;)V

    .line 1380
    .line 1381
    .line 1382
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 1383
    .line 1384
    .line 1385
    move-result-object v1

    .line 1386
    check-cast v1, Lufn;

    .line 1387
    .line 1388
    if-eqz v12, :cond_37

    .line 1389
    .line 1390
    iget-object v2, v5, Lmaw;->f:Lmax;

    .line 1391
    .line 1392
    move-wide/from16 v3, v24

    .line 1393
    .line 1394
    invoke-virtual {v2, v0, v3, v4}, Lmax;->c(Lufm;J)Z

    .line 1395
    .line 1396
    .line 1397
    move-result v0

    .line 1398
    if-nez v0, :cond_37

    .line 1399
    .line 1400
    sget-object v0, Lmaw;->a:Luey;

    .line 1401
    .line 1402
    const-string v1, "JobScheduler returned failure when starting training job!"

    .line 1403
    .line 1404
    invoke-virtual {v0, v1}, Luey;->h(Ljava/lang/String;)V

    .line 1405
    .line 1406
    .line 1407
    iget-object v0, v5, Lmaw;->d:Llug;

    .line 1408
    .line 1409
    sget-object v1, Lufj;->cI:Lufj;

    .line 1410
    .line 1411
    invoke-interface {v0, v1}, Llug;->e(Lufj;)V

    .line 1412
    .line 1413
    .line 1414
    new-instance v0, Lmau;

    .line 1415
    .line 1416
    invoke-direct {v0}, Lmau;-><init>()V

    .line 1417
    .line 1418
    .line 1419
    throw v0

    .line 1420
    :cond_37
    invoke-interface/range {v26 .. v26}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 1421
    .line 1422
    .line 1423
    move-result-object v0

    .line 1424
    :goto_1e
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 1425
    .line 1426
    .line 1427
    move-result v2

    .line 1428
    if-eqz v2, :cond_38

    .line 1429
    .line 1430
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1431
    .line 1432
    .line 1433
    move-result-object v2

    .line 1434
    check-cast v2, Lufm;

    .line 1435
    .line 1436
    iget-object v3, v5, Lmaw;->f:Lmax;

    .line 1437
    .line 1438
    invoke-virtual {v3, v2}, Lmax;->b(Lufm;)V

    .line 1439
    .line 1440
    .line 1441
    goto :goto_1e

    .line 1442
    :cond_38
    new-instance v0, Lwrl;

    .line 1443
    .line 1444
    const/4 v3, 0x0

    .line 1445
    invoke-direct {v0, v1, v3}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1446
    .line 1447
    .line 1448
    return-object v0

    .line 1449
    :catch_2
    move-exception v0

    .line 1450
    new-instance v1, Ljava/lang/AssertionError;

    .line 1451
    .line 1452
    invoke-direct {v1, v9, v0}, Ljava/lang/AssertionError;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 1453
    .line 1454
    .line 1455
    throw v1

    .line 1456
    :catch_3
    move-exception v0

    .line 1457
    new-instance v1, Ljava/lang/AssertionError;

    .line 1458
    .line 1459
    invoke-direct {v1, v9, v0}, Ljava/lang/AssertionError;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 1460
    .line 1461
    .line 1462
    throw v1
.end method
