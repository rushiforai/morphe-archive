.class public final Lrzk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lryg;


# static fields
.field public static final a:Ljava/lang/String;

.field public static final b:Ljava/lang/String;

.field public static final c:Ljava/lang/String;

.field private static final d:Lxhg;


# instance fields
.field private final e:Lscd;

.field private final f:Ljava/util/ArrayDeque;

.field private g:[B

.field private h:Lzlq;

.field private i:Lscx;

.field private j:I

.field private k:Z

.field private l:Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;

.field private m:Ljava/lang/String;

.field private n:Ljava/lang/String;

.field private final o:Lscn;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    sget-object v0, Lzls;->a:Lzls;

    .line 2
    .line 3
    iget-object v1, v0, Lzls;->d:Ljava/lang/String;

    .line 4
    .line 5
    sput-object v1, Lrzk;->a:Ljava/lang/String;

    .line 6
    .line 7
    iget-object v1, v0, Lzls;->c:Ljava/lang/String;

    .line 8
    .line 9
    sput-object v1, Lrzk;->b:Ljava/lang/String;

    .line 10
    .line 11
    iget-object v0, v0, Lzls;->b:Ljava/lang/String;

    .line 12
    .line 13
    sput-object v0, Lrzk;->c:Ljava/lang/String;

    .line 14
    .line 15
    const-string v0, "com/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/HandwritingMaterializer"

    .line 16
    .line 17
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    sput-object v0, Lrzk;->d:Lxhg;

    .line 22
    .line 23
    return-void
.end method

.method public constructor <init>(Lscn;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayDeque;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayDeque;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lrzk;->f:Ljava/util/ArrayDeque;

    .line 10
    .line 11
    sget-object v0, Lnih;->a:[B

    .line 12
    .line 13
    iput-object v0, p0, Lrzk;->g:[B

    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    iput v0, p0, Lrzk;->j:I

    .line 17
    .line 18
    iput-boolean v0, p0, Lrzk;->k:Z

    .line 19
    .line 20
    const-string v0, ""

    .line 21
    .line 22
    iput-object v0, p0, Lrzk;->m:Ljava/lang/String;

    .line 23
    .line 24
    iput-object v0, p0, Lrzk;->n:Ljava/lang/String;

    .line 25
    .line 26
    iput-object p1, p0, Lrzk;->o:Lscn;

    .line 27
    .line 28
    new-instance p1, Lscd;

    .line 29
    .line 30
    sget-object v0, Lnhz;->a:Lmph;

    .line 31
    .line 32
    invoke-direct {p1, v0}, Lscd;-><init>(Lmph;)V

    .line 33
    .line 34
    .line 35
    iput-object p1, p0, Lrzk;->e:Lscd;

    .line 36
    .line 37
    return-void
.end method

.method private final f(I)V
    .locals 17

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget-boolean v0, v1, Lrzk;->k:Z

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, v1, Lrzk;->l:Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;

    .line 8
    .line 9
    if-eqz v0, :cond_d

    .line 10
    .line 11
    :cond_0
    :goto_0
    iget-object v2, v1, Lrzk;->f:Ljava/util/ArrayDeque;

    .line 12
    .line 13
    invoke-virtual {v2}, Ljava/util/ArrayDeque;->size()I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    move/from16 v3, p1

    .line 18
    .line 19
    if-ge v0, v3, :cond_d

    .line 20
    .line 21
    iget-object v0, v1, Lrzk;->i:Lscx;

    .line 22
    .line 23
    if-eqz v0, :cond_d

    .line 24
    .line 25
    invoke-interface {v0}, Lscx;->hasNext()Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-eqz v0, :cond_d

    .line 30
    .line 31
    iget-object v0, v1, Lrzk;->i:Lscx;

    .line 32
    .line 33
    invoke-interface {v0}, Lscx;->next()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    iget-boolean v4, v1, Lrzk;->k:Z

    .line 38
    .line 39
    if-eqz v4, :cond_1

    .line 40
    .line 41
    iget-object v4, v1, Lrzk;->l:Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;

    .line 42
    .line 43
    if-nez v4, :cond_1

    .line 44
    .line 45
    sget-object v0, Lxed;->a:Lwyx;

    .line 46
    .line 47
    goto/16 :goto_6

    .line 48
    .line 49
    :cond_1
    check-cast v0, Lscw;

    .line 50
    .line 51
    iget-object v4, v0, Lscw;->a:Lj$/time/Instant;

    .line 52
    .line 53
    invoke-static {v4}, Lsdb;->a(Lj$/time/Instant;)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object v4

    .line 57
    new-instance v5, Ljava/util/ArrayList;

    .line 58
    .line 59
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v0}, Lscw;->b()Laayi;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    check-cast v0, Lzlu;

    .line 67
    .line 68
    new-instance v6, Ljava/util/ArrayList;

    .line 69
    .line 70
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 71
    .line 72
    .line 73
    iget-object v7, v0, Lzlu;->c:Ljava/lang/String;

    .line 74
    .line 75
    iget-object v0, v0, Lzlu;->d:Laaxu;

    .line 76
    .line 77
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 82
    .line 83
    .line 84
    move-result v8

    .line 85
    const/4 v9, 0x0

    .line 86
    if-eqz v8, :cond_7

    .line 87
    .line 88
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v8

    .line 92
    check-cast v8, Lzlp;

    .line 93
    .line 94
    iget v10, v8, Lzlp;->d:I

    .line 95
    .line 96
    invoke-static {v10}, La;->aD(I)I

    .line 97
    .line 98
    .line 99
    move-result v10

    .line 100
    if-nez v10, :cond_2

    .line 101
    .line 102
    const/4 v10, 0x1

    .line 103
    :cond_2
    const/4 v12, 0x5

    .line 104
    if-ne v10, v12, :cond_6

    .line 105
    .line 106
    iget v10, v8, Lzlp;->b:I

    .line 107
    .line 108
    const/4 v12, 0x4

    .line 109
    if-ne v10, v12, :cond_3

    .line 110
    .line 111
    iget-object v8, v8, Lzlp;->c:Ljava/lang/Object;

    .line 112
    .line 113
    check-cast v8, Lzlt;

    .line 114
    .line 115
    goto :goto_2

    .line 116
    :cond_3
    sget-object v8, Lzlt;->a:Lzlt;

    .line 117
    .line 118
    :goto_2
    iget-object v10, v8, Lzlt;->d:Ljava/lang/String;

    .line 119
    .line 120
    invoke-virtual {v10}, Ljava/lang/String;->isEmpty()Z

    .line 121
    .line 122
    .line 123
    move-result v12

    .line 124
    if-nez v12, :cond_6

    .line 125
    .line 126
    iget-object v12, v8, Lzlt;->c:Laaxu;

    .line 127
    .line 128
    invoke-interface {v12}, Laaxu;->size()I

    .line 129
    .line 130
    .line 131
    move-result v12

    .line 132
    if-eqz v12, :cond_4

    .line 133
    .line 134
    iget-object v12, v8, Lzlt;->c:Laaxu;

    .line 135
    .line 136
    invoke-interface {v12, v9}, Laaxu;->get(I)Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object v9

    .line 140
    check-cast v9, Ljava/lang/String;

    .line 141
    .line 142
    invoke-virtual {v10, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 143
    .line 144
    .line 145
    move-result v9

    .line 146
    if-nez v9, :cond_6

    .line 147
    .line 148
    :cond_4
    sget-object v9, Laeiu;->a:Laeiu;

    .line 149
    .line 150
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    .line 151
    .line 152
    .line 153
    move-result-object v9

    .line 154
    invoke-static {v9, v4}, Lsdb;->j(Laawz;Ljava/lang/String;)V

    .line 155
    .line 156
    .line 157
    sget-object v10, Laeio;->a:Laeio;

    .line 158
    .line 159
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    .line 160
    .line 161
    .line 162
    move-result-object v12

    .line 163
    iget-object v13, v8, Lzlt;->b:Laaxu;

    .line 164
    .line 165
    invoke-interface {v13}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 166
    .line 167
    .line 168
    move-result-object v13

    .line 169
    :goto_3
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    .line 170
    .line 171
    .line 172
    move-result v14

    .line 173
    if-eqz v14, :cond_5

    .line 174
    .line 175
    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 176
    .line 177
    .line 178
    move-result-object v14

    .line 179
    check-cast v14, Labdz;

    .line 180
    .line 181
    invoke-virtual {v14}, Laavp;->h()Laawg;

    .line 182
    .line 183
    .line 184
    move-result-object v14

    .line 185
    invoke-virtual {v12, v14}, Laawz;->dd(Laawg;)V

    .line 186
    .line 187
    .line 188
    goto :goto_3

    .line 189
    :cond_5
    sget-object v13, Lrzk;->a:Ljava/lang/String;

    .line 190
    .line 191
    sget-object v14, Laeir;->a:Laeir;

    .line 192
    .line 193
    invoke-virtual {v14}, Laaxe;->n()Laawz;

    .line 194
    .line 195
    .line 196
    move-result-object v15

    .line 197
    invoke-virtual {v15}, Laawz;->O()V

    .line 198
    .line 199
    .line 200
    iget-object v11, v15, Laawz;->b:Laaxe;

    .line 201
    .line 202
    check-cast v11, Laeir;

    .line 203
    .line 204
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    .line 205
    .line 206
    .line 207
    move-result-object v12

    .line 208
    check-cast v12, Laeio;

    .line 209
    .line 210
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 211
    .line 212
    .line 213
    iput-object v12, v11, Laeir;->c:Ljava/lang/Object;

    .line 214
    .line 215
    const/4 v12, 0x1

    .line 216
    iput v12, v11, Laeir;->b:I

    .line 217
    .line 218
    invoke-virtual {v15}, Laawz;->J()Laaxe;

    .line 219
    .line 220
    .line 221
    move-result-object v11

    .line 222
    check-cast v11, Laeir;

    .line 223
    .line 224
    invoke-virtual {v9, v13, v11}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 225
    .line 226
    .line 227
    sget-object v11, Lrzk;->b:Ljava/lang/String;

    .line 228
    .line 229
    invoke-virtual {v14}, Laaxe;->n()Laawz;

    .line 230
    .line 231
    .line 232
    move-result-object v12

    .line 233
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    .line 234
    .line 235
    .line 236
    move-result-object v13

    .line 237
    iget-object v8, v8, Lzlt;->d:Ljava/lang/String;

    .line 238
    .line 239
    invoke-static {v8}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 240
    .line 241
    .line 242
    move-result-object v8

    .line 243
    invoke-virtual {v13, v8}, Laawz;->dd(Laawg;)V

    .line 244
    .line 245
    .line 246
    invoke-virtual {v12}, Laawz;->O()V

    .line 247
    .line 248
    .line 249
    iget-object v8, v12, Laawz;->b:Laaxe;

    .line 250
    .line 251
    check-cast v8, Laeir;

    .line 252
    .line 253
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 254
    .line 255
    .line 256
    move-result-object v13

    .line 257
    check-cast v13, Laeio;

    .line 258
    .line 259
    invoke-static {v13}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 260
    .line 261
    .line 262
    iput-object v13, v8, Laeir;->c:Ljava/lang/Object;

    .line 263
    .line 264
    const/4 v13, 0x1

    .line 265
    iput v13, v8, Laeir;->b:I

    .line 266
    .line 267
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    .line 268
    .line 269
    .line 270
    move-result-object v8

    .line 271
    check-cast v8, Laeir;

    .line 272
    .line 273
    invoke-virtual {v9, v11, v8}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 274
    .line 275
    .line 276
    sget-object v8, Lrzk;->c:Ljava/lang/String;

    .line 277
    .line 278
    invoke-virtual {v14}, Laaxe;->n()Laawz;

    .line 279
    .line 280
    .line 281
    move-result-object v11

    .line 282
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    .line 283
    .line 284
    .line 285
    move-result-object v10

    .line 286
    invoke-static {v7}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 287
    .line 288
    .line 289
    move-result-object v12

    .line 290
    invoke-virtual {v10, v12}, Laawz;->dd(Laawg;)V

    .line 291
    .line 292
    .line 293
    invoke-virtual {v11}, Laawz;->O()V

    .line 294
    .line 295
    .line 296
    iget-object v12, v11, Laawz;->b:Laaxe;

    .line 297
    .line 298
    check-cast v12, Laeir;

    .line 299
    .line 300
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 301
    .line 302
    .line 303
    move-result-object v10

    .line 304
    check-cast v10, Laeio;

    .line 305
    .line 306
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 307
    .line 308
    .line 309
    iput-object v10, v12, Laeir;->c:Ljava/lang/Object;

    .line 310
    .line 311
    const/4 v13, 0x1

    .line 312
    iput v13, v12, Laeir;->b:I

    .line 313
    .line 314
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    .line 315
    .line 316
    .line 317
    move-result-object v10

    .line 318
    check-cast v10, Laeir;

    .line 319
    .line 320
    invoke-virtual {v9, v8, v10}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 321
    .line 322
    .line 323
    sget-object v8, Laeip;->a:Laeip;

    .line 324
    .line 325
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 326
    .line 327
    .line 328
    move-result-object v8

    .line 329
    invoke-virtual {v8}, Laawz;->O()V

    .line 330
    .line 331
    .line 332
    iget-object v10, v8, Laawz;->b:Laaxe;

    .line 333
    .line 334
    check-cast v10, Laeip;

    .line 335
    .line 336
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 337
    .line 338
    .line 339
    move-result-object v9

    .line 340
    check-cast v9, Laeiu;

    .line 341
    .line 342
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 343
    .line 344
    .line 345
    iput-object v9, v10, Laeip;->c:Laeiu;

    .line 346
    .line 347
    iget v9, v10, Laeip;->b:I

    .line 348
    .line 349
    const/16 v16, 0x1

    .line 350
    .line 351
    or-int/lit8 v9, v9, 0x1

    .line 352
    .line 353
    iput v9, v10, Laeip;->b:I

    .line 354
    .line 355
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 356
    .line 357
    .line 358
    move-result-object v8

    .line 359
    check-cast v8, Laeip;

    .line 360
    .line 361
    invoke-interface {v6, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 362
    .line 363
    .line 364
    :cond_6
    goto/16 :goto_1

    .line 365
    .line 366
    :cond_7
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 367
    .line 368
    .line 369
    move-result-object v6

    .line 370
    :goto_4
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 371
    .line 372
    .line 373
    move-result v0

    .line 374
    if-eqz v0, :cond_c

    .line 375
    .line 376
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 377
    .line 378
    .line 379
    move-result-object v0

    .line 380
    check-cast v0, Laeip;

    .line 381
    .line 382
    invoke-virtual {v0}, Laavp;->h()Laawg;

    .line 383
    .line 384
    .line 385
    move-result-object v0

    .line 386
    iget-object v7, v1, Lrzk;->l:Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;

    .line 387
    .line 388
    if-eqz v7, :cond_9

    .line 389
    .line 390
    :try_start_0
    iget-object v8, v1, Lrzk;->m:Ljava/lang/String;

    .line 391
    .line 392
    sget-object v10, Laejg;->a:Laejg;

    .line 393
    .line 394
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    .line 395
    .line 396
    .line 397
    move-result-object v10

    .line 398
    invoke-virtual {v10}, Laawz;->O()V

    .line 399
    .line 400
    .line 401
    iget-object v11, v10, Laawz;->b:Laaxe;

    .line 402
    .line 403
    check-cast v11, Laejg;

    .line 404
    .line 405
    const/16 v12, 0x9

    .line 406
    .line 407
    invoke-static {v12}, Laajx;->g(I)I

    .line 408
    .line 409
    .line 410
    move-result v12

    .line 411
    iput v12, v11, Laejg;->b:I

    .line 412
    .line 413
    invoke-virtual {v10, v0}, Laawz;->dj(Laawg;)V

    .line 414
    .line 415
    .line 416
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 417
    .line 418
    .line 419
    move-result-object v0

    .line 420
    check-cast v0, Laejg;

    .line 421
    .line 422
    invoke-static {v8, v0}, Lwze;->k(Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 423
    .line 424
    .line 425
    move-result-object v0

    .line 426
    iget-object v8, v1, Lrzk;->n:Ljava/lang/String;

    .line 427
    .line 428
    invoke-static {v8}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 429
    .line 430
    .line 431
    move-result-object v8

    .line 432
    iget-object v10, v1, Lrzk;->n:Ljava/lang/String;

    .line 433
    .line 434
    invoke-static {v10}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 435
    .line 436
    .line 437
    move-result-object v10

    .line 438
    invoke-virtual {v7, v0, v8, v10}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;->a(Ljava/util/Map;Ljava/util/Collection;Ljava/util/Collection;)Ljava/util/List;

    .line 439
    .line 440
    .line 441
    move-result-object v0

    .line 442
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 443
    .line 444
    .line 445
    move-result v7

    .line 446
    if-nez v7, :cond_8

    .line 447
    .line 448
    invoke-interface {v0, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 449
    .line 450
    .line 451
    move-result-object v0

    .line 452
    check-cast v0, Laejg;

    .line 453
    .line 454
    iget-object v0, v0, Laejg;->e:Laaxu;

    .line 455
    .line 456
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 457
    .line 458
    .line 459
    move-result v7

    .line 460
    if-nez v7, :cond_8

    .line 461
    .line 462
    invoke-interface {v0, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 463
    .line 464
    .line 465
    move-result-object v0

    .line 466
    check-cast v0, Laawg;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 467
    .line 468
    goto :goto_5

    .line 469
    :catch_0
    move-exception v0

    .line 470
    move-object/from16 v16, v0

    .line 471
    .line 472
    sget-object v0, Lrzk;->d:Lxhg;

    .line 473
    .line 474
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 475
    .line 476
    .line 477
    move-result-object v10

    .line 478
    const/16 v14, 0x122

    .line 479
    .line 480
    const-string v15, "HandwritingMaterializer.java"

    .line 481
    .line 482
    const-string v11, "Failed to run the post-processing TF runner."

    .line 483
    .line 484
    const-string v12, "com/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/HandwritingMaterializer"

    .line 485
    .line 486
    const-string v13, "postProcessTfExample"

    .line 487
    .line 488
    invoke-static/range {v10 .. v16}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 489
    .line 490
    .line 491
    :cond_8
    sget-object v0, Laawg;->d:Laawg;

    .line 492
    .line 493
    :cond_9
    :goto_5
    invoke-virtual {v0}, Laawg;->A()[B

    .line 494
    .line 495
    .line 496
    move-result-object v0

    .line 497
    array-length v7, v0

    .line 498
    if-eqz v7, :cond_b

    .line 499
    .line 500
    iget-object v7, v1, Lrzk;->l:Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;

    .line 501
    .line 502
    if-eqz v7, :cond_a

    .line 503
    .line 504
    invoke-static {v0, v4}, Lsdb;->h([BLjava/lang/String;)[B

    .line 505
    .line 506
    .line 507
    move-result-object v0

    .line 508
    :cond_a
    new-instance v7, Lryf;

    .line 509
    .line 510
    iget-object v8, v1, Lrzk;->g:[B

    .line 511
    .line 512
    invoke-direct {v7, v8, v0}, Lryf;-><init>([B[B)V

    .line 513
    .line 514
    .line 515
    invoke-interface {v5, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 516
    .line 517
    .line 518
    :cond_b
    goto/16 :goto_4

    .line 519
    .line 520
    :cond_c
    invoke-static {v5}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 521
    .line 522
    .line 523
    move-result-object v0

    .line 524
    :goto_6
    invoke-virtual {v2, v0}, Ljava/util/ArrayDeque;->addAll(Ljava/util/Collection;)Z

    .line 525
    .line 526
    .line 527
    goto/16 :goto_0

    .line 528
    .line 529
    :cond_d
    return-void
.end method

.method private final g()V
    .locals 3

    .line 1
    iget-object v0, p0, Lrzk;->f:Ljava/util/ArrayDeque;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayDeque;->clear()V

    .line 4
    .line 5
    .line 6
    sget-object v0, Lnih;->a:[B

    .line 7
    .line 8
    iput-object v0, p0, Lrzk;->g:[B

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    iput-object v0, p0, Lrzk;->h:Lzlq;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    iput v1, p0, Lrzk;->j:I

    .line 15
    .line 16
    iget-object v2, p0, Lrzk;->i:Lscx;

    .line 17
    .line 18
    if-eqz v2, :cond_0

    .line 19
    .line 20
    invoke-static {v2}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lrzk;->i:Lscx;

    .line 24
    .line 25
    :cond_0
    iget-object v2, p0, Lrzk;->l:Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;

    .line 26
    .line 27
    if-eqz v2, :cond_1

    .line 28
    .line 29
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;->close()V

    .line 30
    .line 31
    .line 32
    iput-object v0, p0, Lrzk;->l:Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;

    .line 33
    .line 34
    :cond_1
    iput-boolean v1, p0, Lrzk;->k:Z

    .line 35
    .line 36
    const-string v0, ""

    .line 37
    .line 38
    iput-object v0, p0, Lrzk;->m:Ljava/lang/String;

    .line 39
    .line 40
    iput-object v0, p0, Lrzk;->n:Ljava/lang/String;

    .line 41
    .line 42
    return-void
.end method


# virtual methods
.method public final a()Lwyx;
    .locals 6

    .line 1
    iget-object v0, p0, Lrzk;->h:Lzlq;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lxed;->a:Lwyx;

    .line 6
    .line 7
    goto :goto_1

    .line 8
    :cond_0
    iget v1, v0, Lzlq;->e:I

    .line 9
    .line 10
    iget v2, v0, Lzlq;->d:I

    .line 11
    .line 12
    iget v3, p0, Lrzk;->j:I

    .line 13
    .line 14
    sub-int/2addr v2, v3

    .line 15
    const/4 v3, 0x0

    .line 16
    invoke-static {v3, v2}, Ljava/lang/Math;->max(II)I

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    invoke-static {v1, v2}, Ljava/lang/Math;->min(II)I

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    if-gtz v1, :cond_1

    .line 25
    .line 26
    sget-object p0, Lxed;->a:Lwyx;

    .line 27
    .line 28
    goto :goto_1

    .line 29
    :cond_1
    invoke-direct {p0, v1}, Lrzk;->f(I)V

    .line 30
    .line 31
    .line 32
    iget-object v2, p0, Lrzk;->f:Ljava/util/ArrayDeque;

    .line 33
    .line 34
    new-instance v4, Ljava/util/ArrayList;

    .line 35
    .line 36
    invoke-virtual {v2}, Ljava/util/ArrayDeque;->size()I

    .line 37
    .line 38
    .line 39
    move-result v5

    .line 40
    invoke-static {v5, v1}, Ljava/lang/Math;->min(II)I

    .line 41
    .line 42
    .line 43
    move-result v5

    .line 44
    invoke-direct {v4, v5}, Ljava/util/ArrayList;-><init>(I)V

    .line 45
    .line 46
    .line 47
    :goto_0
    if-ge v3, v1, :cond_2

    .line 48
    .line 49
    invoke-virtual {v2}, Ljava/util/ArrayDeque;->pollFirst()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v5

    .line 53
    check-cast v5, Lryf;

    .line 54
    .line 55
    if-eqz v5, :cond_2

    .line 56
    .line 57
    invoke-interface {v4, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 58
    .line 59
    .line 60
    add-int/lit8 v3, v3, 0x1

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_2
    iget-boolean v0, v0, Lzlq;->f:Z

    .line 64
    .line 65
    if-eqz v0, :cond_3

    .line 66
    .line 67
    invoke-static {v4}, Ljava/util/Collections;->shuffle(Ljava/util/List;)V

    .line 68
    .line 69
    .line 70
    :cond_3
    iget v0, p0, Lrzk;->j:I

    .line 71
    .line 72
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 73
    .line 74
    .line 75
    move-result v1

    .line 76
    add-int/2addr v0, v1

    .line 77
    iput v0, p0, Lrzk;->j:I

    .line 78
    .line 79
    invoke-static {v4}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    :goto_1
    return-object p0
.end method

.method public final b(I)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lrzk;->f(I)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final c(Ljava/lang/String;[B[B)V
    .locals 7

    .line 1
    invoke-direct {p0}, Lrzk;->g()V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lrzk;->g:[B

    .line 5
    .line 6
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    sget-object p3, Laavs;->a:Laavs;

    .line 11
    .line 12
    invoke-static {p3, p2, p1}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    check-cast p1, Laavs;

    .line 17
    .line 18
    iget-object p1, p1, Laavs;->c:Laawg;

    .line 19
    .line 20
    invoke-static {}, Laawt;->a()Laawt;

    .line 21
    .line 22
    .line 23
    move-result-object p2

    .line 24
    sget-object p3, Lzlq;->a:Lzlq;

    .line 25
    .line 26
    invoke-static {p3, p1, p2}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    check-cast p1, Lzlq;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_1

    .line 31
    .line 32
    iput-object p1, p0, Lrzk;->h:Lzlq;

    .line 33
    .line 34
    iget p2, p1, Lzlq;->b:I

    .line 35
    .line 36
    and-int/lit8 p2, p2, 0x10

    .line 37
    .line 38
    const/4 p3, 0x1

    .line 39
    if-eqz p2, :cond_3

    .line 40
    .line 41
    iput-boolean p3, p0, Lrzk;->k:Z

    .line 42
    .line 43
    iget-object p1, p1, Lzlq;->g:Lznq;

    .line 44
    .line 45
    if-nez p1, :cond_0

    .line 46
    .line 47
    sget-object p1, Lznq;->a:Lznq;

    .line 48
    .line 49
    :cond_0
    iget-object p2, p1, Lznq;->b:Laawg;

    .line 50
    .line 51
    invoke-virtual {p2}, Laawg;->y()Z

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    if-nez v0, :cond_3

    .line 56
    .line 57
    :try_start_1
    new-instance v0, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;

    .line 58
    .line 59
    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;-><init>()V

    .line 60
    .line 61
    .line 62
    iput-object v0, p0, Lrzk;->l:Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;

    .line 63
    .line 64
    iget-object v1, p1, Lznq;->c:Laavs;

    .line 65
    .line 66
    if-nez v1, :cond_1

    .line 67
    .line 68
    sget-object v1, Laavs;->a:Laavs;

    .line 69
    .line 70
    :cond_1
    invoke-virtual {v0, p2, v1}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;->b(Laawg;Laavs;)V

    .line 71
    .line 72
    .line 73
    iget-object p2, p1, Lznq;->d:Ljava/lang/String;

    .line 74
    .line 75
    iput-object p2, p0, Lrzk;->m:Ljava/lang/String;

    .line 76
    .line 77
    iget-object p1, p1, Lznq;->e:Ljava/lang/String;

    .line 78
    .line 79
    iput-object p1, p0, Lrzk;->n:Ljava/lang/String;
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 80
    .line 81
    goto :goto_0

    .line 82
    :catch_0
    move-exception v0

    .line 83
    move-object p1, v0

    .line 84
    move-object v6, p1

    .line 85
    sget-object p1, Lrzk;->d:Lxhg;

    .line 86
    .line 87
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    const/16 v4, 0xff

    .line 92
    .line 93
    const-string v5, "HandwritingMaterializer.java"

    .line 94
    .line 95
    const-string v1, "Failed to initialize post-processing TF runner."

    .line 96
    .line 97
    const-string v2, "com/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/HandwritingMaterializer"

    .line 98
    .line 99
    const-string v3, "maybeLoadPostProcessingTfRunner"

    .line 100
    .line 101
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 102
    .line 103
    .line 104
    iget-object p1, p0, Lrzk;->l:Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;

    .line 105
    .line 106
    if-eqz p1, :cond_2

    .line 107
    .line 108
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;->close()V

    .line 109
    .line 110
    .line 111
    :cond_2
    const/4 p1, 0x0

    .line 112
    iput-object p1, p0, Lrzk;->l:Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;

    .line 113
    .line 114
    const-string p1, ""

    .line 115
    .line 116
    iput-object p1, p0, Lrzk;->m:Ljava/lang/String;

    .line 117
    .line 118
    iput-object p1, p0, Lrzk;->n:Ljava/lang/String;

    .line 119
    .line 120
    :cond_3
    :goto_0
    iget-boolean p1, p0, Lrzk;->k:Z

    .line 121
    .line 122
    if-eqz p1, :cond_4

    .line 123
    .line 124
    iget-object p1, p0, Lrzk;->l:Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;

    .line 125
    .line 126
    if-eqz p1, :cond_7

    .line 127
    .line 128
    :cond_4
    iget-object p1, p0, Lrzk;->h:Lzlq;

    .line 129
    .line 130
    iget p2, p1, Lzlq;->b:I

    .line 131
    .line 132
    and-int/2addr p2, p3

    .line 133
    iget-object p3, p0, Lrzk;->o:Lscn;

    .line 134
    .line 135
    if-eqz p2, :cond_6

    .line 136
    .line 137
    sget-object p2, Lsag;->a:Lsag;

    .line 138
    .line 139
    iget-object p1, p1, Lzlq;->c:Lznh;

    .line 140
    .line 141
    if-nez p1, :cond_5

    .line 142
    .line 143
    sget-object p1, Lznh;->a:Lznh;

    .line 144
    .line 145
    :cond_5
    iget-object v0, p0, Lrzk;->e:Lscd;

    .line 146
    .line 147
    invoke-virtual {p3, p2, p1, v0}, Lscn;->n(Lrdg;Laayi;Lscd;)Lscx;

    .line 148
    .line 149
    .line 150
    move-result-object p1

    .line 151
    iput-object p1, p0, Lrzk;->i:Lscx;

    .line 152
    .line 153
    goto :goto_1

    .line 154
    :cond_6
    sget-object p1, Lsag;->a:Lsag;

    .line 155
    .line 156
    invoke-virtual {p3, p1}, Lscn;->a(Lrdg;)Lscx;

    .line 157
    .line 158
    .line 159
    move-result-object p1

    .line 160
    iput-object p1, p0, Lrzk;->i:Lscx;

    .line 161
    .line 162
    :cond_7
    :goto_1
    return-void

    .line 163
    :catch_1
    move-exception v0

    .line 164
    move-object p0, v0

    .line 165
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 166
    .line 167
    const-string p2, "Failed to parse criteria"

    .line 168
    .line 169
    invoke-direct {p1, p2, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 170
    .line 171
    .line 172
    throw p1
.end method

.method public final close()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lrzk;->g()V

    .line 2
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
