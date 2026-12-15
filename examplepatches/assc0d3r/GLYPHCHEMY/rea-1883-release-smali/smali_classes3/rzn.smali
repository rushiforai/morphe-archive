.class public final Lrzn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lryg;


# static fields
.field public static final synthetic a:I

.field private static final b:Lzmo;


# instance fields
.field private final c:Landroid/content/Context;

.field private final d:Lqhw;

.field private final e:Lsda;

.field private f:Lznm;

.field private final g:Lscn;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Lzmo;->a:Lzmo;

    .line 2
    .line 3
    sput-object v0, Lrzn;->b:Lzmo;

    .line 4
    .line 5
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lscn;)V
    .locals 1

    .line 1
    sget-object v0, Lnhz;->a:Lmph;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lrzn;->c:Landroid/content/Context;

    .line 7
    .line 8
    iput-object p2, p0, Lrzn;->d:Lqhw;

    .line 9
    .line 10
    iput-object p3, p0, Lrzn;->g:Lscn;

    .line 11
    .line 12
    new-instance p1, Lsda;

    .line 13
    .line 14
    invoke-direct {p1, v0}, Lscd;-><init>(Lmph;)V

    .line 15
    .line 16
    .line 17
    iput-object p1, p0, Lrzn;->e:Lsda;

    .line 18
    .line 19
    return-void
.end method


# virtual methods
.method public final a()Lwyx;
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lrzn;->f:Lznm;

    .line 4
    .line 5
    if-eqz v1, :cond_11

    .line 6
    .line 7
    new-instance v2, Lryf;

    .line 8
    .line 9
    sget-object v3, Laeiu;->a:Laeiu;

    .line 10
    .line 11
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 12
    .line 13
    .line 14
    move-result-object v3

    .line 15
    sget-object v4, Lrzn;->b:Lzmo;

    .line 16
    .line 17
    iget-object v5, v4, Lzmo;->j:Ljava/lang/String;

    .line 18
    .line 19
    sget-object v6, Laeir;->a:Laeir;

    .line 20
    .line 21
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 22
    .line 23
    .line 24
    move-result-object v7

    .line 25
    sget-object v8, Laeio;->a:Laeio;

    .line 26
    .line 27
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 28
    .line 29
    .line 30
    move-result-object v9

    .line 31
    sget-object v10, Landroid/os/Build;->MANUFACTURER:Ljava/lang/String;

    .line 32
    .line 33
    invoke-static {v10}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 34
    .line 35
    .line 36
    move-result-object v10

    .line 37
    invoke-virtual {v9, v10}, Laawz;->dd(Laawg;)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {v7}, Laawz;->O()V

    .line 41
    .line 42
    .line 43
    iget-object v10, v7, Laawz;->b:Laaxe;

    .line 44
    .line 45
    check-cast v10, Laeir;

    .line 46
    .line 47
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 48
    .line 49
    .line 50
    move-result-object v9

    .line 51
    check-cast v9, Laeio;

    .line 52
    .line 53
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    iput-object v9, v10, Laeir;->c:Ljava/lang/Object;

    .line 57
    .line 58
    const/4 v9, 0x1

    .line 59
    iput v9, v10, Laeir;->b:I

    .line 60
    .line 61
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 62
    .line 63
    .line 64
    move-result-object v7

    .line 65
    check-cast v7, Laeir;

    .line 66
    .line 67
    invoke-virtual {v3, v5, v7}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 68
    .line 69
    .line 70
    iget-object v5, v4, Lzmo;->i:Ljava/lang/String;

    .line 71
    .line 72
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 73
    .line 74
    .line 75
    move-result-object v7

    .line 76
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 77
    .line 78
    .line 79
    move-result-object v10

    .line 80
    sget-object v11, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 81
    .line 82
    invoke-static {v11}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 83
    .line 84
    .line 85
    move-result-object v11

    .line 86
    invoke-virtual {v10, v11}, Laawz;->dd(Laawg;)V

    .line 87
    .line 88
    .line 89
    invoke-virtual {v7}, Laawz;->O()V

    .line 90
    .line 91
    .line 92
    iget-object v11, v7, Laawz;->b:Laaxe;

    .line 93
    .line 94
    check-cast v11, Laeir;

    .line 95
    .line 96
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 97
    .line 98
    .line 99
    move-result-object v10

    .line 100
    check-cast v10, Laeio;

    .line 101
    .line 102
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    iput-object v10, v11, Laeir;->c:Ljava/lang/Object;

    .line 106
    .line 107
    iput v9, v11, Laeir;->b:I

    .line 108
    .line 109
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 110
    .line 111
    .line 112
    move-result-object v7

    .line 113
    check-cast v7, Laeir;

    .line 114
    .line 115
    invoke-virtual {v3, v5, v7}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 116
    .line 117
    .line 118
    invoke-static {}, Lriy;->a()Lriy;

    .line 119
    .line 120
    .line 121
    move-result-object v5

    .line 122
    if-nez v5, :cond_0

    .line 123
    .line 124
    const/4 v10, 0x0

    .line 125
    goto :goto_0

    .line 126
    :cond_0
    iget-object v10, v5, Lriy;->a:Ljava/lang/String;

    .line 127
    .line 128
    :goto_0
    invoke-static {v10}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 129
    .line 130
    .line 131
    move-result-object v10

    .line 132
    invoke-static {v10}, Lwcs;->A(Ljava/lang/String;)Ljava/lang/String;

    .line 133
    .line 134
    .line 135
    move-result-object v10

    .line 136
    if-nez v5, :cond_1

    .line 137
    .line 138
    const/4 v5, 0x0

    .line 139
    goto :goto_1

    .line 140
    :cond_1
    iget-object v5, v5, Lriy;->b:Ljava/lang/String;

    .line 141
    .line 142
    :goto_1
    invoke-static {v5}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 143
    .line 144
    .line 145
    move-result-object v5

    .line 146
    invoke-static {v5}, Lwcs;->A(Ljava/lang/String;)Ljava/lang/String;

    .line 147
    .line 148
    .line 149
    move-result-object v5

    .line 150
    iget-object v11, v4, Lzmo;->k:Ljava/lang/String;

    .line 151
    .line 152
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 153
    .line 154
    .line 155
    move-result-object v12

    .line 156
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 157
    .line 158
    .line 159
    move-result-object v13

    .line 160
    invoke-static {v10}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 161
    .line 162
    .line 163
    move-result-object v10

    .line 164
    invoke-virtual {v13, v10}, Laawz;->dd(Laawg;)V

    .line 165
    .line 166
    .line 167
    invoke-virtual {v12}, Laawz;->O()V

    .line 168
    .line 169
    .line 170
    iget-object v10, v12, Laawz;->b:Laaxe;

    .line 171
    .line 172
    check-cast v10, Laeir;

    .line 173
    .line 174
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 175
    .line 176
    .line 177
    move-result-object v13

    .line 178
    check-cast v13, Laeio;

    .line 179
    .line 180
    invoke-static {v13}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 181
    .line 182
    .line 183
    iput-object v13, v10, Laeir;->c:Ljava/lang/Object;

    .line 184
    .line 185
    iput v9, v10, Laeir;->b:I

    .line 186
    .line 187
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    .line 188
    .line 189
    .line 190
    move-result-object v10

    .line 191
    check-cast v10, Laeir;

    .line 192
    .line 193
    invoke-virtual {v3, v11, v10}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 194
    .line 195
    .line 196
    iget-object v10, v4, Lzmo;->l:Ljava/lang/String;

    .line 197
    .line 198
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 199
    .line 200
    .line 201
    move-result-object v11

    .line 202
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 203
    .line 204
    .line 205
    move-result-object v12

    .line 206
    invoke-static {v5}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 207
    .line 208
    .line 209
    move-result-object v5

    .line 210
    invoke-virtual {v12, v5}, Laawz;->dd(Laawg;)V

    .line 211
    .line 212
    .line 213
    invoke-virtual {v11}, Laawz;->O()V

    .line 214
    .line 215
    .line 216
    iget-object v5, v11, Laawz;->b:Laaxe;

    .line 217
    .line 218
    check-cast v5, Laeir;

    .line 219
    .line 220
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    .line 221
    .line 222
    .line 223
    move-result-object v12

    .line 224
    check-cast v12, Laeio;

    .line 225
    .line 226
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 227
    .line 228
    .line 229
    iput-object v12, v5, Laeir;->c:Ljava/lang/Object;

    .line 230
    .line 231
    iput v9, v5, Laeir;->b:I

    .line 232
    .line 233
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    .line 234
    .line 235
    .line 236
    move-result-object v5

    .line 237
    check-cast v5, Laeir;

    .line 238
    .line 239
    invoke-virtual {v3, v10, v5}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 240
    .line 241
    .line 242
    iget-object v5, v4, Lzmo;->b:Ljava/lang/String;

    .line 243
    .line 244
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 245
    .line 246
    .line 247
    move-result-object v10

    .line 248
    sget-object v11, Laeiw;->a:Laeiw;

    .line 249
    .line 250
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    .line 251
    .line 252
    .line 253
    move-result-object v12

    .line 254
    iget-object v13, v0, Lrzn;->c:Landroid/content/Context;

    .line 255
    .line 256
    invoke-static {v13}, Lskm;->a(Landroid/content/Context;)I

    .line 257
    .line 258
    .line 259
    move-result v14

    .line 260
    int-to-long v14, v14

    .line 261
    invoke-virtual {v12, v14, v15}, Laawz;->dh(J)V

    .line 262
    .line 263
    .line 264
    invoke-virtual {v10}, Laawz;->O()V

    .line 265
    .line 266
    .line 267
    iget-object v14, v10, Laawz;->b:Laaxe;

    .line 268
    .line 269
    check-cast v14, Laeir;

    .line 270
    .line 271
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    .line 272
    .line 273
    .line 274
    move-result-object v12

    .line 275
    check-cast v12, Laeiw;

    .line 276
    .line 277
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 278
    .line 279
    .line 280
    iput-object v12, v14, Laeir;->c:Ljava/lang/Object;

    .line 281
    .line 282
    const/4 v12, 0x3

    .line 283
    iput v12, v14, Laeir;->b:I

    .line 284
    .line 285
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 286
    .line 287
    .line 288
    move-result-object v10

    .line 289
    check-cast v10, Laeir;

    .line 290
    .line 291
    invoke-virtual {v3, v5, v10}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 292
    .line 293
    .line 294
    iget-object v5, v4, Lzmo;->c:Ljava/lang/String;

    .line 295
    .line 296
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 297
    .line 298
    .line 299
    move-result-object v10

    .line 300
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 301
    .line 302
    .line 303
    move-result-object v14

    .line 304
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m()Landroid/os/LocaleList;

    .line 305
    .line 306
    .line 307
    move-result-object v15

    .line 308
    invoke-static {v15}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/LocaleList;)I

    .line 309
    .line 310
    .line 311
    move-result v7

    .line 312
    new-array v12, v7, [Ljava/util/Locale;

    .line 313
    .line 314
    const/4 v9, 0x0

    .line 315
    :goto_2
    if-ge v9, v7, :cond_2

    .line 316
    .line 317
    invoke-static {v15, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/LocaleList;I)Ljava/util/Locale;

    .line 318
    .line 319
    .line 320
    move-result-object v18

    .line 321
    aput-object v18, v12, v9

    .line 322
    .line 323
    add-int/lit8 v9, v9, 0x1

    .line 324
    .line 325
    goto :goto_2

    .line 326
    :cond_2
    invoke-static {v12}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 327
    .line 328
    .line 329
    move-result-object v7

    .line 330
    new-instance v9, Lrzm;

    .line 331
    .line 332
    const/4 v12, 0x2

    .line 333
    invoke-direct {v9, v12}, Lrzm;-><init>(I)V

    .line 334
    .line 335
    .line 336
    invoke-static {v7, v9}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 337
    .line 338
    .line 339
    move-result-object v7

    .line 340
    invoke-virtual {v14, v7}, Laawz;->dc(Ljava/lang/Iterable;)V

    .line 341
    .line 342
    .line 343
    invoke-virtual {v10}, Laawz;->O()V

    .line 344
    .line 345
    .line 346
    iget-object v7, v10, Laawz;->b:Laaxe;

    .line 347
    .line 348
    check-cast v7, Laeir;

    .line 349
    .line 350
    invoke-virtual {v14}, Laawz;->J()Laaxe;

    .line 351
    .line 352
    .line 353
    move-result-object v9

    .line 354
    check-cast v9, Laeio;

    .line 355
    .line 356
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 357
    .line 358
    .line 359
    iput-object v9, v7, Laeir;->c:Ljava/lang/Object;

    .line 360
    .line 361
    const/4 v9, 0x1

    .line 362
    iput v9, v7, Laeir;->b:I

    .line 363
    .line 364
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 365
    .line 366
    .line 367
    move-result-object v7

    .line 368
    check-cast v7, Laeir;

    .line 369
    .line 370
    invoke-virtual {v3, v5, v7}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 371
    .line 372
    .line 373
    invoke-static {v13}, Lpid;->b(Landroid/content/Context;)Lxaf;

    .line 374
    .line 375
    .line 376
    move-result-object v5

    .line 377
    iget-object v7, v4, Lzmo;->d:Ljava/lang/String;

    .line 378
    .line 379
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 380
    .line 381
    .line 382
    move-result-object v9

    .line 383
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 384
    .line 385
    .line 386
    move-result-object v10

    .line 387
    invoke-static {v5}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 388
    .line 389
    .line 390
    move-result-object v14

    .line 391
    new-instance v15, Lryb;

    .line 392
    .line 393
    const/4 v12, 0x5

    .line 394
    invoke-direct {v15, v12}, Lryb;-><init>(I)V

    .line 395
    .line 396
    .line 397
    invoke-interface {v14, v15}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 398
    .line 399
    .line 400
    move-result-object v12

    .line 401
    sget-object v14, Lwwd;->a:Lj$/util/stream/Collector;

    .line 402
    .line 403
    invoke-interface {v12, v14}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 404
    .line 405
    .line 406
    move-result-object v12

    .line 407
    check-cast v12, Ljava/lang/Iterable;

    .line 408
    .line 409
    invoke-virtual {v10, v12}, Laawz;->dc(Ljava/lang/Iterable;)V

    .line 410
    .line 411
    .line 412
    invoke-virtual {v9}, Laawz;->O()V

    .line 413
    .line 414
    .line 415
    iget-object v12, v9, Laawz;->b:Laaxe;

    .line 416
    .line 417
    check-cast v12, Laeir;

    .line 418
    .line 419
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 420
    .line 421
    .line 422
    move-result-object v10

    .line 423
    check-cast v10, Laeio;

    .line 424
    .line 425
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 426
    .line 427
    .line 428
    iput-object v10, v12, Laeir;->c:Ljava/lang/Object;

    .line 429
    .line 430
    const/4 v10, 0x1

    .line 431
    iput v10, v12, Laeir;->b:I

    .line 432
    .line 433
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 434
    .line 435
    .line 436
    move-result-object v9

    .line 437
    check-cast v9, Laeir;

    .line 438
    .line 439
    invoke-virtual {v3, v7, v9}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 440
    .line 441
    .line 442
    iget-object v7, v4, Lzmo;->h:Ljava/lang/String;

    .line 443
    .line 444
    new-instance v9, Laaxn;

    .line 445
    .line 446
    iget-object v10, v1, Lznm;->e:Laaxl;

    .line 447
    .line 448
    sget-object v12, Lznm;->a:Laaxm;

    .line 449
    .line 450
    invoke-direct {v9, v10, v12}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 451
    .line 452
    .line 453
    invoke-static {v9}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 454
    .line 455
    .line 456
    move-result-object v9

    .line 457
    invoke-interface {v9}, Ljava/util/Set;->isEmpty()Z

    .line 458
    .line 459
    .line 460
    move-result v10

    .line 461
    if-nez v10, :cond_3

    .line 462
    .line 463
    iget-object v10, v0, Lrzn;->d:Lqhw;

    .line 464
    .line 465
    invoke-static {v13, v5, v9, v10}, Lnrp;->ag(Landroid/content/Context;Ljava/util/Set;Ljava/util/Set;Lqhw;)Lwyx;

    .line 466
    .line 467
    .line 468
    move-result-object v5

    .line 469
    invoke-virtual {v5}, Lwyx;->isEmpty()Z

    .line 470
    .line 471
    .line 472
    move-result v9

    .line 473
    if-eqz v9, :cond_4

    .line 474
    .line 475
    :cond_3
    move-object v5, v6

    .line 476
    goto :goto_3

    .line 477
    :cond_4
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 478
    .line 479
    .line 480
    move-result-object v9

    .line 481
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 482
    .line 483
    .line 484
    move-result-object v8

    .line 485
    new-instance v10, Lrzm;

    .line 486
    .line 487
    const/4 v12, 0x0

    .line 488
    invoke-direct {v10, v12}, Lrzm;-><init>(I)V

    .line 489
    .line 490
    .line 491
    invoke-static {v5, v10}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 492
    .line 493
    .line 494
    move-result-object v5

    .line 495
    invoke-virtual {v8, v5}, Laawz;->dc(Ljava/lang/Iterable;)V

    .line 496
    .line 497
    .line 498
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 499
    .line 500
    .line 501
    move-result-object v5

    .line 502
    check-cast v5, Laeio;

    .line 503
    .line 504
    invoke-virtual {v9}, Laawz;->O()V

    .line 505
    .line 506
    .line 507
    iget-object v8, v9, Laawz;->b:Laaxe;

    .line 508
    .line 509
    check-cast v8, Laeir;

    .line 510
    .line 511
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 512
    .line 513
    .line 514
    iput-object v5, v8, Laeir;->c:Ljava/lang/Object;

    .line 515
    .line 516
    const/4 v10, 0x1

    .line 517
    iput v10, v8, Laeir;->b:I

    .line 518
    .line 519
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 520
    .line 521
    .line 522
    move-result-object v5

    .line 523
    check-cast v5, Laeir;

    .line 524
    .line 525
    :goto_3
    invoke-virtual {v3, v7, v5}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 526
    .line 527
    .line 528
    iget-object v5, v4, Lzmo;->e:Ljava/lang/String;

    .line 529
    .line 530
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 531
    .line 532
    .line 533
    move-result-object v7

    .line 534
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    .line 535
    .line 536
    .line 537
    move-result-object v8

    .line 538
    iget-object v9, v0, Lrzn;->g:Lscn;

    .line 539
    .line 540
    iget-object v10, v0, Lrzn;->e:Lsda;

    .line 541
    .line 542
    sget-object v12, Lsac;->k:Lsac;

    .line 543
    .line 544
    sget-object v13, Lznh;->a:Lznh;

    .line 545
    .line 546
    invoke-virtual {v9, v12, v13, v10}, Lscn;->m(Lrdg;Laayi;Lscd;)J

    .line 547
    .line 548
    .line 549
    move-result-wide v14

    .line 550
    invoke-virtual {v8, v14, v15}, Laawz;->dh(J)V

    .line 551
    .line 552
    .line 553
    invoke-virtual {v7}, Laawz;->O()V

    .line 554
    .line 555
    .line 556
    iget-object v14, v7, Laawz;->b:Laaxe;

    .line 557
    .line 558
    check-cast v14, Laeir;

    .line 559
    .line 560
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 561
    .line 562
    .line 563
    move-result-object v8

    .line 564
    check-cast v8, Laeiw;

    .line 565
    .line 566
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 567
    .line 568
    .line 569
    iput-object v8, v14, Laeir;->c:Ljava/lang/Object;

    .line 570
    .line 571
    const/4 v8, 0x3

    .line 572
    iput v8, v14, Laeir;->b:I

    .line 573
    .line 574
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 575
    .line 576
    .line 577
    move-result-object v7

    .line 578
    check-cast v7, Laeir;

    .line 579
    .line 580
    invoke-virtual {v3, v5, v7}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 581
    .line 582
    .line 583
    iget-object v5, v1, Lznm;->c:Laaxu;

    .line 584
    .line 585
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 586
    .line 587
    .line 588
    move-result-object v5

    .line 589
    :goto_4
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 590
    .line 591
    .line 592
    move-result v7

    .line 593
    if-eqz v7, :cond_6

    .line 594
    .line 595
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 596
    .line 597
    .line 598
    move-result-object v7

    .line 599
    check-cast v7, Lznk;

    .line 600
    .line 601
    iget-object v8, v4, Lzmo;->f:Ljava/lang/String;

    .line 602
    .line 603
    iget-object v14, v7, Lznk;->b:Ljava/lang/String;

    .line 604
    .line 605
    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 606
    .line 607
    .line 608
    move-result-object v8

    .line 609
    invoke-static {v14}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 610
    .line 611
    .line 612
    move-result-object v14

    .line 613
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 614
    .line 615
    .line 616
    move-result-object v15

    .line 617
    move-object/from16 v19, v5

    .line 618
    .line 619
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    .line 620
    .line 621
    .line 622
    move-result-object v5

    .line 623
    iget-object v7, v7, Lznk;->c:Lznh;

    .line 624
    .line 625
    if-nez v7, :cond_5

    .line 626
    .line 627
    move-object v7, v13

    .line 628
    :cond_5
    invoke-virtual {v8, v14}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 629
    .line 630
    .line 631
    move-result-object v8

    .line 632
    move-object v14, v6

    .line 633
    invoke-virtual {v9, v12, v7, v10}, Lscn;->m(Lrdg;Laayi;Lscd;)J

    .line 634
    .line 635
    .line 636
    move-result-wide v6

    .line 637
    invoke-virtual {v5, v6, v7}, Laawz;->dh(J)V

    .line 638
    .line 639
    .line 640
    invoke-virtual {v15}, Laawz;->O()V

    .line 641
    .line 642
    .line 643
    iget-object v6, v15, Laawz;->b:Laaxe;

    .line 644
    .line 645
    check-cast v6, Laeir;

    .line 646
    .line 647
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 648
    .line 649
    .line 650
    move-result-object v5

    .line 651
    check-cast v5, Laeiw;

    .line 652
    .line 653
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 654
    .line 655
    .line 656
    iput-object v5, v6, Laeir;->c:Ljava/lang/Object;

    .line 657
    .line 658
    const/4 v5, 0x3

    .line 659
    iput v5, v6, Laeir;->b:I

    .line 660
    .line 661
    invoke-virtual {v15}, Laawz;->J()Laaxe;

    .line 662
    .line 663
    .line 664
    move-result-object v6

    .line 665
    check-cast v6, Laeir;

    .line 666
    .line 667
    invoke-virtual {v3, v8, v6}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 668
    .line 669
    .line 670
    move-object v6, v14

    .line 671
    move-object/from16 v5, v19

    .line 672
    .line 673
    goto :goto_4

    .line 674
    :cond_6
    move-object v14, v6

    .line 675
    iget-object v1, v1, Lznm;->d:Laaxu;

    .line 676
    .line 677
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 678
    .line 679
    .line 680
    move-result-object v1

    .line 681
    :goto_5
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 682
    .line 683
    .line 684
    move-result v5

    .line 685
    if-eqz v5, :cond_10

    .line 686
    .line 687
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 688
    .line 689
    .line 690
    move-result-object v5

    .line 691
    check-cast v5, Lznl;

    .line 692
    .line 693
    iget-object v6, v4, Lzmo;->g:Ljava/lang/String;

    .line 694
    .line 695
    iget-object v7, v5, Lznl;->b:Ljava/lang/String;

    .line 696
    .line 697
    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 698
    .line 699
    .line 700
    move-result-object v6

    .line 701
    invoke-static {v7}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 702
    .line 703
    .line 704
    move-result-object v7

    .line 705
    invoke-virtual {v14}, Laaxe;->n()Laawz;

    .line 706
    .line 707
    .line 708
    move-result-object v8

    .line 709
    sget-object v11, Laeiv;->a:Laeiv;

    .line 710
    .line 711
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    .line 712
    .line 713
    .line 714
    move-result-object v11

    .line 715
    iget-object v15, v5, Lznl;->d:Lznh;

    .line 716
    .line 717
    if-nez v15, :cond_7

    .line 718
    .line 719
    move-object v15, v13

    .line 720
    :cond_7
    invoke-virtual {v6, v7}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 721
    .line 722
    .line 723
    move-result-object v6

    .line 724
    iget-object v5, v5, Lznl;->c:Ljava/lang/String;

    .line 725
    .line 726
    invoke-virtual {v9, v12}, Lscn;->l(Lrdg;)Z

    .line 727
    .line 728
    .line 729
    move-result v7

    .line 730
    const-wide/16 v19, 0x0

    .line 731
    .line 732
    if-eqz v7, :cond_8

    .line 733
    .line 734
    move-object/from16 v16, v1

    .line 735
    .line 736
    move-object/from16 v21, v4

    .line 737
    .line 738
    goto/16 :goto_7

    .line 739
    .line 740
    :cond_8
    iget-object v7, v9, Lscn;->a:Lsci;

    .line 741
    .line 742
    move-object/from16 v16, v1

    .line 743
    .line 744
    const-string v1, "session"

    .line 745
    .line 746
    move-object/from16 v21, v4

    .line 747
    .line 748
    invoke-interface {v7, v1}, Lsci;->b(Ljava/lang/String;)Lwze;

    .line 749
    .line 750
    .line 751
    move-result-object v4

    .line 752
    invoke-virtual {v10, v15, v4}, Lscd;->a(Lznh;Lwze;)Lrea;

    .line 753
    .line 754
    .line 755
    move-result-object v4

    .line 756
    check-cast v7, Lscj;

    .line 757
    .line 758
    invoke-virtual {v7}, Lscj;->f()V

    .line 759
    .line 760
    .line 761
    iget-object v7, v7, Lscj;->c:Lrdf;

    .line 762
    .line 763
    check-cast v7, Lrdh;

    .line 764
    .line 765
    iget-object v7, v7, Lrdh;->b:Lwze;

    .line 766
    .line 767
    invoke-virtual {v7, v1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 768
    .line 769
    .line 770
    move-result-object v7

    .line 771
    check-cast v7, Lrdn;

    .line 772
    .line 773
    if-eqz v7, :cond_f

    .line 774
    .line 775
    new-instance v1, Ljava/lang/StringBuilder;

    .line 776
    .line 777
    const-string v15, "SELECT SUM("

    .line 778
    .line 779
    invoke-direct {v1, v15}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 780
    .line 781
    .line 782
    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 783
    .line 784
    .line 785
    const-string v5, ") FROM "

    .line 786
    .line 787
    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 788
    .line 789
    .line 790
    iget-object v5, v7, Lrdn;->c:Ljava/lang/String;

    .line 791
    .line 792
    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 793
    .line 794
    .line 795
    iget-object v5, v4, Lrea;->d:Ljava/lang/String;

    .line 796
    .line 797
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 798
    .line 799
    .line 800
    move-result v15

    .line 801
    if-nez v15, :cond_9

    .line 802
    .line 803
    const-string v15, " WHERE "

    .line 804
    .line 805
    invoke-virtual {v1, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 806
    .line 807
    .line 808
    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 809
    .line 810
    .line 811
    :cond_9
    iget-object v5, v4, Lrea;->f:Ljava/lang/String;

    .line 812
    .line 813
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 814
    .line 815
    .line 816
    move-result v15

    .line 817
    if-nez v15, :cond_a

    .line 818
    .line 819
    const-string v15, " ORDER BY "

    .line 820
    .line 821
    invoke-virtual {v1, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 822
    .line 823
    .line 824
    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 825
    .line 826
    .line 827
    :cond_a
    iget-object v5, v4, Lrea;->g:Ljava/lang/String;

    .line 828
    .line 829
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 830
    .line 831
    .line 832
    move-result v15

    .line 833
    if-nez v15, :cond_b

    .line 834
    .line 835
    const-string v15, " LIMIT "

    .line 836
    .line 837
    invoke-virtual {v1, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 838
    .line 839
    .line 840
    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 841
    .line 842
    .line 843
    :cond_b
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 844
    .line 845
    .line 846
    move-result-object v1

    .line 847
    iget-object v5, v7, Lrdn;->e:Landroid/database/sqlite/SQLiteDatabase;

    .line 848
    .line 849
    iget-object v4, v4, Lrea;->e:[Ljava/lang/String;

    .line 850
    .line 851
    invoke-virtual {v5, v1, v4}, Landroid/database/sqlite/SQLiteDatabase;->rawQuery(Ljava/lang/String;[Ljava/lang/String;)Landroid/database/Cursor;

    .line 852
    .line 853
    .line 854
    move-result-object v1

    .line 855
    :try_start_0
    invoke-interface {v1}, Landroid/database/Cursor;->moveToFirst()Z

    .line 856
    .line 857
    .line 858
    move-result v4

    .line 859
    if-eqz v4, :cond_c

    .line 860
    .line 861
    const/4 v4, 0x0

    .line 862
    invoke-interface {v1, v4}, Landroid/database/Cursor;->getDouble(I)D

    .line 863
    .line 864
    .line 865
    move-result-wide v19
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 866
    if-eqz v1, :cond_d

    .line 867
    .line 868
    goto :goto_6

    .line 869
    :cond_c
    if-eqz v1, :cond_d

    .line 870
    .line 871
    :goto_6
    invoke-interface {v1}, Landroid/database/Cursor;->close()V

    .line 872
    .line 873
    .line 874
    :cond_d
    :goto_7
    move-object/from16 v22, v9

    .line 875
    .line 876
    goto :goto_9

    .line 877
    :catchall_0
    move-exception v0

    .line 878
    move-object v2, v0

    .line 879
    if-eqz v1, :cond_e

    .line 880
    .line 881
    :try_start_1
    invoke-interface {v1}, Landroid/database/Cursor;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 882
    .line 883
    .line 884
    goto :goto_8

    .line 885
    :catchall_1
    move-exception v0

    .line 886
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 887
    .line 888
    .line 889
    :cond_e
    :goto_8
    throw v2

    .line 890
    :cond_f
    sget-object v5, Lrdh;->a:Lxhg;

    .line 891
    .line 892
    invoke-virtual {v5}, Lxgw;->c()Lxhu;

    .line 893
    .line 894
    .line 895
    move-result-object v5

    .line 896
    check-cast v5, Lxhd;

    .line 897
    .line 898
    const/16 v7, 0xe0

    .line 899
    .line 900
    const-string v15, "ProtoxDb.java"

    .line 901
    .line 902
    const-string v4, "com/google/android/libraries/inputmethod/protoxdb/ProtoxDb"

    .line 903
    .line 904
    move-object/from16 v22, v9

    .line 905
    .line 906
    const-string v9, "selectFieldSum"

    .line 907
    .line 908
    invoke-interface {v5, v4, v9, v7, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 909
    .line 910
    .line 911
    move-result-object v4

    .line 912
    check-cast v4, Lxhd;

    .line 913
    .line 914
    const-string v5, "Failed to select field sum because given table name [%s] not exists"

    .line 915
    .line 916
    invoke-interface {v4, v5, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 917
    .line 918
    .line 919
    :goto_9
    move-wide/from16 v4, v19

    .line 920
    .line 921
    double-to-float v1, v4

    .line 922
    invoke-virtual {v11, v1}, Laawz;->df(F)V

    .line 923
    .line 924
    .line 925
    invoke-virtual {v8}, Laawz;->O()V

    .line 926
    .line 927
    .line 928
    iget-object v1, v8, Laawz;->b:Laaxe;

    .line 929
    .line 930
    check-cast v1, Laeir;

    .line 931
    .line 932
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    .line 933
    .line 934
    .line 935
    move-result-object v4

    .line 936
    check-cast v4, Laeiv;

    .line 937
    .line 938
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 939
    .line 940
    .line 941
    iput-object v4, v1, Laeir;->c:Ljava/lang/Object;

    .line 942
    .line 943
    const/4 v4, 0x2

    .line 944
    iput v4, v1, Laeir;->b:I

    .line 945
    .line 946
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 947
    .line 948
    .line 949
    move-result-object v1

    .line 950
    check-cast v1, Laeir;

    .line 951
    .line 952
    invoke-virtual {v3, v6, v1}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 953
    .line 954
    .line 955
    move-object/from16 v1, v16

    .line 956
    .line 957
    move-object/from16 v4, v21

    .line 958
    .line 959
    move-object/from16 v9, v22

    .line 960
    .line 961
    goto/16 :goto_5

    .line 962
    .line 963
    :cond_10
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 964
    .line 965
    .line 966
    move-result-object v1

    .line 967
    invoke-static {v1}, Lsdb;->a(Lj$/time/Instant;)Ljava/lang/String;

    .line 968
    .line 969
    .line 970
    move-result-object v1

    .line 971
    invoke-static {v3, v1}, Lsdb;->j(Laawz;Ljava/lang/String;)V

    .line 972
    .line 973
    .line 974
    sget-object v1, Laeip;->a:Laeip;

    .line 975
    .line 976
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 977
    .line 978
    .line 979
    move-result-object v1

    .line 980
    invoke-virtual {v1}, Laawz;->O()V

    .line 981
    .line 982
    .line 983
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 984
    .line 985
    check-cast v4, Laeip;

    .line 986
    .line 987
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 988
    .line 989
    .line 990
    move-result-object v3

    .line 991
    check-cast v3, Laeiu;

    .line 992
    .line 993
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 994
    .line 995
    .line 996
    iput-object v3, v4, Laeip;->c:Laeiu;

    .line 997
    .line 998
    iget v3, v4, Laeip;->b:I

    .line 999
    .line 1000
    const/16 v17, 0x1

    .line 1001
    .line 1002
    or-int/lit8 v3, v3, 0x1

    .line 1003
    .line 1004
    iput v3, v4, Laeip;->b:I

    .line 1005
    .line 1006
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 1007
    .line 1008
    .line 1009
    move-result-object v1

    .line 1010
    check-cast v1, Laeip;

    .line 1011
    .line 1012
    invoke-virtual {v1}, Laavp;->j()[B

    .line 1013
    .line 1014
    .line 1015
    move-result-object v1

    .line 1016
    const/4 v3, 0x0

    .line 1017
    invoke-direct {v2, v3, v1}, Lryf;-><init>([B[B)V

    .line 1018
    .line 1019
    .line 1020
    invoke-static {v2}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 1021
    .line 1022
    .line 1023
    move-result-object v1

    .line 1024
    iput-object v3, v0, Lrzn;->f:Lznm;

    .line 1025
    .line 1026
    goto :goto_a

    .line 1027
    :cond_11
    sget-object v1, Lxed;->a:Lwyx;

    .line 1028
    .line 1029
    :goto_a
    return-object v1
.end method

.method public final b(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final c(Ljava/lang/String;[B[B)V
    .locals 0

    .line 1
    const/4 p1, 0x0

    .line 2
    iput-object p1, p0, Lrzn;->f:Lznm;

    .line 3
    .line 4
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    sget-object p3, Laavs;->a:Laavs;

    .line 9
    .line 10
    invoke-static {p3, p2, p1}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    check-cast p1, Laavs;

    .line 15
    .line 16
    iget-object p1, p1, Laavs;->c:Laawg;

    .line 17
    .line 18
    invoke-static {}, Laawt;->a()Laawt;

    .line 19
    .line 20
    .line 21
    move-result-object p2

    .line 22
    sget-object p3, Lznm;->b:Lznm;

    .line 23
    .line 24
    invoke-static {p3, p1, p2}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    check-cast p1, Lznm;

    .line 29
    .line 30
    iput-object p1, p0, Lrzn;->f:Lznm;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 31
    .line 32
    return-void

    .line 33
    :catch_0
    move-exception p0

    .line 34
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 35
    .line 36
    const-string p2, "Failed to parse criteria"

    .line 37
    .line 38
    invoke-direct {p1, p2, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 39
    .line 40
    .line 41
    throw p1
.end method

.method public final close()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lrzn;->f:Lznm;

    .line 3
    .line 4
    return-void
.end method

.method public final d()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic e(Ljava/lang/String;[B[BLsbo;)V
    .locals 0

    .line 1
    invoke-interface {p0, p1, p2, p3}, Lryg;->c(Ljava/lang/String;[B[B)V

    .line 2
    .line 3
    .line 4
    return-void
.end method
