.class public final Linn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field private static final b:Lxhg;


# instance fields
.field public final a:Lino;

.field private final c:Landroid/content/Context;

.field private final d:Lqhw;

.field private volatile e:Lioa;

.field private final f:Ltli;

.field private final g:Ljava/util/concurrent/atomic/AtomicBoolean;

.field private final h:Ljava/util/concurrent/atomic/AtomicBoolean;

.field private final i:Ljava/util/concurrent/atomic/AtomicBoolean;

.field private j:Lwyx;

.field private k:Lwyx;

.field private final l:Ljava/util/concurrent/atomic/AtomicBoolean;

.field private final m:Ljava/util/concurrent/atomic/AtomicBoolean;

.field private n:I

.field private o:I

.field private p:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/news3/recognition/DualStreamArbitrator"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Linn;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lino;Ltli;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Linn;->e:Lioa;

    .line 6
    .line 7
    new-instance v1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    invoke-direct {v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 11
    .line 12
    .line 13
    iput-object v1, p0, Linn;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 14
    .line 15
    new-instance v1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 16
    .line 17
    invoke-direct {v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 18
    .line 19
    .line 20
    iput-object v1, p0, Linn;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 21
    .line 22
    new-instance v1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 23
    .line 24
    invoke-direct {v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 25
    .line 26
    .line 27
    iput-object v1, p0, Linn;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 28
    .line 29
    iput-object v0, p0, Linn;->j:Lwyx;

    .line 30
    .line 31
    iput-object v0, p0, Linn;->k:Lwyx;

    .line 32
    .line 33
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 34
    .line 35
    invoke-direct {v0, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 36
    .line 37
    .line 38
    iput-object v0, p0, Linn;->l:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 39
    .line 40
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 41
    .line 42
    invoke-direct {v0, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 43
    .line 44
    .line 45
    iput-object v0, p0, Linn;->m:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 46
    .line 47
    iput v2, p0, Linn;->n:I

    .line 48
    .line 49
    iput v2, p0, Linn;->o:I

    .line 50
    .line 51
    iput-boolean v2, p0, Linn;->p:Z

    .line 52
    .line 53
    iput-object p1, p0, Linn;->c:Landroid/content/Context;

    .line 54
    .line 55
    iput-object p2, p0, Linn;->d:Lqhw;

    .line 56
    .line 57
    iput-object p3, p0, Linn;->a:Lino;

    .line 58
    .line 59
    iput-object p4, p0, Linn;->f:Ltli;

    .line 60
    .line 61
    return-void
.end method

.method private final f(Ljava/lang/String;Ljava/lang/String;)Linl;
    .locals 38

    .line 1
    move-object/from16 v0, p2

    .line 2
    .line 3
    invoke-virtual/range {p1 .. p1}, Ljava/lang/String;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_14

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-nez v1, :cond_14

    .line 14
    .line 15
    invoke-virtual/range {p1 .. p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-nez v1, :cond_14

    .line 20
    .line 21
    invoke-static {v0}, Liod;->h(Ljava/lang/String;)Ljava/util/List;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-static/range {p1 .. p1}, Liod;->h(Ljava/lang/String;)Ljava/util/List;

    .line 26
    .line 27
    .line 28
    move-result-object v5

    .line 29
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 30
    .line 31
    .line 32
    move-result v6

    .line 33
    if-nez v6, :cond_13

    .line 34
    .line 35
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 36
    .line 37
    .line 38
    move-result v6

    .line 39
    if-nez v6, :cond_13

    .line 40
    .line 41
    new-instance v6, Ljava/util/ArrayList;

    .line 42
    .line 43
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 44
    .line 45
    .line 46
    new-instance v7, Ljava/util/ArrayList;

    .line 47
    .line 48
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 49
    .line 50
    .line 51
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 52
    .line 53
    .line 54
    move-result v8

    .line 55
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 56
    .line 57
    .line 58
    move-result v9

    .line 59
    if-ne v8, v9, :cond_1

    .line 60
    .line 61
    const/4 v8, 0x0

    .line 62
    :goto_0
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 63
    .line 64
    .line 65
    move-result v9

    .line 66
    if-ge v8, v9, :cond_2

    .line 67
    .line 68
    invoke-interface {v1, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v9

    .line 72
    check-cast v9, Lioc;

    .line 73
    .line 74
    invoke-interface {v5, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object v10

    .line 78
    check-cast v10, Lioc;

    .line 79
    .line 80
    iget-object v10, v10, Lioc;->a:Ljava/lang/String;

    .line 81
    .line 82
    iget-object v11, v9, Lioc;->a:Ljava/lang/String;

    .line 83
    .line 84
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 85
    .line 86
    .line 87
    move-result v12

    .line 88
    if-nez v12, :cond_0

    .line 89
    .line 90
    invoke-static {v10, v11}, Liod;->j(Ljava/lang/String;Ljava/lang/String;)Z

    .line 91
    .line 92
    .line 93
    move-result v12

    .line 94
    if-eqz v12, :cond_0

    .line 95
    .line 96
    iget v12, v9, Lioc;->c:I

    .line 97
    .line 98
    iget v9, v9, Lioc;->d:I

    .line 99
    .line 100
    invoke-static {v10, v11, v0, v12, v9}, Liod;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;II)Ljava/lang/String;

    .line 101
    .line 102
    .line 103
    move-result-object v10

    .line 104
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 105
    .line 106
    .line 107
    move-result v13

    .line 108
    if-nez v13, :cond_0

    .line 109
    .line 110
    invoke-static {v10, v11}, Liod;->i(Ljava/lang/String;Ljava/lang/String;)Z

    .line 111
    .line 112
    .line 113
    move-result v11

    .line 114
    if-nez v11, :cond_0

    .line 115
    .line 116
    new-instance v11, Liob;

    .line 117
    .line 118
    invoke-direct {v11, v12, v9, v10}, Liob;-><init>(IILjava/lang/String;)V

    .line 119
    .line 120
    .line 121
    invoke-interface {v6, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 122
    .line 123
    .line 124
    invoke-interface {v7, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 125
    .line 126
    .line 127
    :cond_0
    add-int/lit8 v8, v8, 0x1

    .line 128
    .line 129
    goto :goto_0

    .line 130
    :cond_1
    const/4 v8, 0x0

    .line 131
    const/4 v9, 0x0

    .line 132
    :goto_1
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 133
    .line 134
    .line 135
    move-result v10

    .line 136
    if-lt v8, v10, :cond_5

    .line 137
    .line 138
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 139
    .line 140
    .line 141
    move-result v10

    .line 142
    if-lt v9, v10, :cond_5

    .line 143
    .line 144
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 145
    .line 146
    .line 147
    move-result v10

    .line 148
    if-lt v8, v10, :cond_4

    .line 149
    .line 150
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 151
    .line 152
    .line 153
    move-result v8

    .line 154
    if-lt v9, v8, :cond_4

    .line 155
    .line 156
    :cond_2
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    .line 157
    .line 158
    .line 159
    move-result v1

    .line 160
    if-eqz v1, :cond_3

    .line 161
    .line 162
    invoke-static {v0}, Linl;->a(Ljava/lang/String;)Linl;

    .line 163
    .line 164
    .line 165
    move-result-object v1

    .line 166
    goto :goto_2

    .line 167
    :cond_3
    new-instance v1, Linl;

    .line 168
    .line 169
    invoke-static {v0, v6}, Liod;->d(Ljava/lang/String;Ljava/util/List;)Ljava/lang/String;

    .line 170
    .line 171
    .line 172
    move-result-object v5

    .line 173
    invoke-static {v7}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 174
    .line 175
    .line 176
    move-result-object v7

    .line 177
    invoke-static {v0, v6}, Liod;->b(Ljava/lang/String;Ljava/util/List;)Lwyx;

    .line 178
    .line 179
    .line 180
    move-result-object v6

    .line 181
    invoke-direct {v1, v5, v7, v6}, Linl;-><init>(Ljava/lang/String;Lwyx;Lwyx;)V

    .line 182
    .line 183
    .line 184
    :goto_2
    const/16 v16, 0x0

    .line 185
    .line 186
    goto/16 :goto_c

    .line 187
    .line 188
    :cond_4
    const/16 v16, 0x0

    .line 189
    .line 190
    goto/16 :goto_b

    .line 191
    .line 192
    :cond_5
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 193
    .line 194
    .line 195
    move-result v10

    .line 196
    if-ge v8, v10, :cond_6

    .line 197
    .line 198
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 199
    .line 200
    .line 201
    move-result v10

    .line 202
    if-ge v9, v10, :cond_6

    .line 203
    .line 204
    invoke-interface {v1, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 205
    .line 206
    .line 207
    move-result-object v10

    .line 208
    check-cast v10, Lioc;

    .line 209
    .line 210
    iget-object v10, v10, Lioc;->b:Ljava/lang/String;

    .line 211
    .line 212
    invoke-interface {v5, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 213
    .line 214
    .line 215
    move-result-object v11

    .line 216
    check-cast v11, Lioc;

    .line 217
    .line 218
    iget-object v11, v11, Lioc;->b:Ljava/lang/String;

    .line 219
    .line 220
    invoke-virtual {v10, v11}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 221
    .line 222
    .line 223
    move-result v10

    .line 224
    if-eqz v10, :cond_6

    .line 225
    .line 226
    add-int/lit8 v8, v8, 0x1

    .line 227
    .line 228
    add-int/lit8 v9, v9, 0x1

    .line 229
    .line 230
    goto/16 :goto_a

    .line 231
    .line 232
    :cond_6
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 233
    .line 234
    .line 235
    move-result v10

    .line 236
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 237
    .line 238
    .line 239
    move-result v11

    .line 240
    move v12, v8

    .line 241
    const v13, 0x7fffffff

    .line 242
    .line 243
    .line 244
    :goto_3
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 245
    .line 246
    .line 247
    move-result v14

    .line 248
    const/4 v15, 0x5

    .line 249
    if-ge v12, v14, :cond_9

    .line 250
    .line 251
    sub-int v14, v12, v8

    .line 252
    .line 253
    if-gt v14, v15, :cond_9

    .line 254
    .line 255
    move v4, v9

    .line 256
    :goto_4
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 257
    .line 258
    .line 259
    move-result v3

    .line 260
    if-ge v4, v3, :cond_8

    .line 261
    .line 262
    sub-int v3, v4, v9

    .line 263
    .line 264
    if-gt v3, v15, :cond_8

    .line 265
    .line 266
    invoke-interface {v1, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 267
    .line 268
    .line 269
    move-result-object v17

    .line 270
    move-object/from16 v2, v17

    .line 271
    .line 272
    check-cast v2, Lioc;

    .line 273
    .line 274
    iget-object v2, v2, Lioc;->b:Ljava/lang/String;

    .line 275
    .line 276
    invoke-interface {v5, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 277
    .line 278
    .line 279
    move-result-object v17

    .line 280
    move-object/from16 v15, v17

    .line 281
    .line 282
    check-cast v15, Lioc;

    .line 283
    .line 284
    iget-object v15, v15, Lioc;->b:Ljava/lang/String;

    .line 285
    .line 286
    invoke-virtual {v2, v15}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 287
    .line 288
    .line 289
    move-result v2

    .line 290
    if-eqz v2, :cond_7

    .line 291
    .line 292
    add-int/2addr v3, v14

    .line 293
    if-lez v3, :cond_7

    .line 294
    .line 295
    if-ge v3, v13, :cond_7

    .line 296
    .line 297
    move v13, v3

    .line 298
    move v11, v4

    .line 299
    move v10, v12

    .line 300
    :cond_7
    add-int/lit8 v4, v4, 0x1

    .line 301
    .line 302
    const/4 v15, 0x5

    .line 303
    goto :goto_4

    .line 304
    :cond_8
    add-int/lit8 v12, v12, 0x1

    .line 305
    .line 306
    goto :goto_3

    .line 307
    :cond_9
    const/16 v16, 0x0

    .line 308
    .line 309
    sub-int v2, v10, v8

    .line 310
    .line 311
    const/4 v3, 0x5

    .line 312
    if-gt v2, v3, :cond_12

    .line 313
    .line 314
    sub-int v4, v11, v9

    .line 315
    .line 316
    if-gt v4, v3, :cond_12

    .line 317
    .line 318
    if-eqz v2, :cond_12

    .line 319
    .line 320
    if-eqz v4, :cond_12

    .line 321
    .line 322
    if-ne v2, v4, :cond_c

    .line 323
    .line 324
    if-lez v2, :cond_c

    .line 325
    .line 326
    move/from16 v3, v16

    .line 327
    .line 328
    :goto_5
    if-ge v3, v2, :cond_a

    .line 329
    .line 330
    add-int v4, v9, v3

    .line 331
    .line 332
    invoke-interface {v5, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 333
    .line 334
    .line 335
    move-result-object v4

    .line 336
    check-cast v4, Lioc;

    .line 337
    .line 338
    iget-object v4, v4, Lioc;->a:Ljava/lang/String;

    .line 339
    .line 340
    add-int v12, v8, v3

    .line 341
    .line 342
    invoke-interface {v1, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 343
    .line 344
    .line 345
    move-result-object v12

    .line 346
    check-cast v12, Lioc;

    .line 347
    .line 348
    iget-object v12, v12, Lioc;->a:Ljava/lang/String;

    .line 349
    .line 350
    invoke-static {v4, v12}, Liod;->j(Ljava/lang/String;Ljava/lang/String;)Z

    .line 351
    .line 352
    .line 353
    move-result v4

    .line 354
    if-eqz v4, :cond_c

    .line 355
    .line 356
    add-int/lit8 v3, v3, 0x1

    .line 357
    .line 358
    goto :goto_5

    .line 359
    :cond_a
    move/from16 v3, v16

    .line 360
    .line 361
    :goto_6
    if-ge v3, v2, :cond_11

    .line 362
    .line 363
    add-int v4, v8, v3

    .line 364
    .line 365
    invoke-interface {v1, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 366
    .line 367
    .line 368
    move-result-object v4

    .line 369
    check-cast v4, Lioc;

    .line 370
    .line 371
    add-int v12, v9, v3

    .line 372
    .line 373
    invoke-interface {v5, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 374
    .line 375
    .line 376
    move-result-object v12

    .line 377
    check-cast v12, Lioc;

    .line 378
    .line 379
    iget-object v12, v12, Lioc;->a:Ljava/lang/String;

    .line 380
    .line 381
    iget-object v13, v4, Lioc;->a:Ljava/lang/String;

    .line 382
    .line 383
    invoke-virtual {v12, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 384
    .line 385
    .line 386
    move-result v14

    .line 387
    if-nez v14, :cond_b

    .line 388
    .line 389
    iget v14, v4, Lioc;->c:I

    .line 390
    .line 391
    iget v4, v4, Lioc;->d:I

    .line 392
    .line 393
    invoke-static {v12, v13, v0, v14, v4}, Liod;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;II)Ljava/lang/String;

    .line 394
    .line 395
    .line 396
    move-result-object v12

    .line 397
    invoke-virtual {v12, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 398
    .line 399
    .line 400
    move-result v15

    .line 401
    if-nez v15, :cond_b

    .line 402
    .line 403
    invoke-static {v12, v13}, Liod;->i(Ljava/lang/String;Ljava/lang/String;)Z

    .line 404
    .line 405
    .line 406
    move-result v13

    .line 407
    if-nez v13, :cond_b

    .line 408
    .line 409
    new-instance v13, Liob;

    .line 410
    .line 411
    invoke-direct {v13, v14, v4, v12}, Liob;-><init>(IILjava/lang/String;)V

    .line 412
    .line 413
    .line 414
    invoke-interface {v6, v13}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 415
    .line 416
    .line 417
    invoke-interface {v7, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 418
    .line 419
    .line 420
    :cond_b
    add-int/lit8 v3, v3, 0x1

    .line 421
    .line 422
    goto :goto_6

    .line 423
    :cond_c
    new-instance v2, Ljava/lang/StringBuilder;

    .line 424
    .line 425
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 426
    .line 427
    .line 428
    move v3, v8

    .line 429
    :goto_7
    if-ge v3, v10, :cond_d

    .line 430
    .line 431
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 432
    .line 433
    .line 434
    move-result-object v4

    .line 435
    check-cast v4, Lioc;

    .line 436
    .line 437
    iget-object v4, v4, Lioc;->a:Ljava/lang/String;

    .line 438
    .line 439
    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 440
    .line 441
    .line 442
    add-int/lit8 v3, v3, 0x1

    .line 443
    .line 444
    goto :goto_7

    .line 445
    :cond_d
    new-instance v3, Ljava/lang/StringBuilder;

    .line 446
    .line 447
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 448
    .line 449
    .line 450
    new-instance v4, Ljava/lang/StringBuilder;

    .line 451
    .line 452
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 453
    .line 454
    .line 455
    new-instance v12, Ljava/util/ArrayList;

    .line 456
    .line 457
    invoke-direct {v12}, Ljava/util/ArrayList;-><init>()V

    .line 458
    .line 459
    .line 460
    new-instance v13, Lwys;

    .line 461
    .line 462
    const/4 v14, 0x4

    .line 463
    invoke-direct {v13, v14}, Lwym;-><init>(I)V

    .line 464
    .line 465
    .line 466
    :goto_8
    if-ge v9, v11, :cond_10

    .line 467
    .line 468
    invoke-interface {v5, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 469
    .line 470
    .line 471
    move-result-object v14

    .line 472
    check-cast v14, Lioc;

    .line 473
    .line 474
    iget-object v14, v14, Lioc;->a:Ljava/lang/String;

    .line 475
    .line 476
    invoke-virtual {v3, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 477
    .line 478
    .line 479
    invoke-interface {v5, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 480
    .line 481
    .line 482
    move-result-object v14

    .line 483
    check-cast v14, Lioc;

    .line 484
    .line 485
    iget-object v14, v14, Lioc;->a:Ljava/lang/String;

    .line 486
    .line 487
    add-int/lit8 v15, v11, -0x1

    .line 488
    .line 489
    if-ne v9, v15, :cond_e

    .line 490
    .line 491
    add-int/lit8 v15, v10, -0x1

    .line 492
    .line 493
    invoke-interface {v1, v15}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 494
    .line 495
    .line 496
    move-result-object v15

    .line 497
    check-cast v15, Lioc;

    .line 498
    .line 499
    move-object/from16 v17, v2

    .line 500
    .line 501
    iget-object v2, v15, Lioc;->a:Ljava/lang/String;

    .line 502
    .line 503
    move-object/from16 v18, v3

    .line 504
    .line 505
    iget v3, v15, Lioc;->c:I

    .line 506
    .line 507
    iget v15, v15, Lioc;->d:I

    .line 508
    .line 509
    invoke-static {v14, v2, v0, v3, v15}, Liod;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;II)Ljava/lang/String;

    .line 510
    .line 511
    .line 512
    move-result-object v14

    .line 513
    goto :goto_9

    .line 514
    :cond_e
    move-object/from16 v17, v2

    .line 515
    .line 516
    move-object/from16 v18, v3

    .line 517
    .line 518
    :goto_9
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->length()I

    .line 519
    .line 520
    .line 521
    move-result v2

    .line 522
    if-lez v2, :cond_f

    .line 523
    .line 524
    const/16 v2, 0x20

    .line 525
    .line 526
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 527
    .line 528
    .line 529
    :cond_f
    invoke-virtual {v4, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 530
    .line 531
    .line 532
    invoke-interface {v12, v14}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 533
    .line 534
    .line 535
    invoke-virtual {v13, v14}, Lwys;->h(Ljava/lang/Object;)V

    .line 536
    .line 537
    .line 538
    add-int/lit8 v9, v9, 0x1

    .line 539
    .line 540
    move-object/from16 v2, v17

    .line 541
    .line 542
    move-object/from16 v3, v18

    .line 543
    .line 544
    goto :goto_8

    .line 545
    :cond_10
    move-object/from16 v17, v2

    .line 546
    .line 547
    move-object/from16 v18, v3

    .line 548
    .line 549
    invoke-virtual/range {v17 .. v17}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 550
    .line 551
    .line 552
    move-result-object v2

    .line 553
    invoke-virtual/range {v18 .. v18}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 554
    .line 555
    .line 556
    move-result-object v3

    .line 557
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 558
    .line 559
    .line 560
    move-result v9

    .line 561
    if-nez v9, :cond_12

    .line 562
    .line 563
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 564
    .line 565
    .line 566
    move-result v9

    .line 567
    if-nez v9, :cond_12

    .line 568
    .line 569
    if-le v10, v8, :cond_12

    .line 570
    .line 571
    invoke-static {v3, v2}, Liod;->j(Ljava/lang/String;Ljava/lang/String;)Z

    .line 572
    .line 573
    .line 574
    move-result v2

    .line 575
    if-eqz v2, :cond_12

    .line 576
    .line 577
    invoke-interface {v1, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 578
    .line 579
    .line 580
    move-result-object v2

    .line 581
    check-cast v2, Lioc;

    .line 582
    .line 583
    iget v2, v2, Lioc;->c:I

    .line 584
    .line 585
    add-int/lit8 v3, v10, -0x1

    .line 586
    .line 587
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 588
    .line 589
    .line 590
    move-result-object v3

    .line 591
    check-cast v3, Lioc;

    .line 592
    .line 593
    iget v3, v3, Lioc;->d:I

    .line 594
    .line 595
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 596
    .line 597
    .line 598
    move-result-object v4

    .line 599
    invoke-virtual {v0, v2, v3}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 600
    .line 601
    .line 602
    move-result-object v8

    .line 603
    invoke-static {v4, v8}, Liod;->i(Ljava/lang/String;Ljava/lang/String;)Z

    .line 604
    .line 605
    .line 606
    move-result v8

    .line 607
    if-nez v8, :cond_11

    .line 608
    .line 609
    new-instance v8, Liob;

    .line 610
    .line 611
    invoke-virtual {v13}, Lwys;->g()Lwyx;

    .line 612
    .line 613
    .line 614
    move-result-object v9

    .line 615
    invoke-direct {v8, v2, v3, v4, v9}, Liob;-><init>(IILjava/lang/String;Lwyx;)V

    .line 616
    .line 617
    .line 618
    invoke-interface {v6, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 619
    .line 620
    .line 621
    invoke-interface {v7, v12}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 622
    .line 623
    .line 624
    :cond_11
    move v8, v10

    .line 625
    move v9, v11

    .line 626
    :goto_a
    goto/16 :goto_1

    .line 627
    .line 628
    :cond_12
    :goto_b
    sget-object v2, Linn;->b:Lxhg;

    .line 629
    .line 630
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 631
    .line 632
    .line 633
    move-result-object v2

    .line 634
    check-cast v2, Lxhd;

    .line 635
    .line 636
    const/16 v3, 0x183

    .line 637
    .line 638
    const-string v4, "DualStreamArbitrator.java"

    .line 639
    .line 640
    const-string v6, "com/google/android/apps/inputmethod/libs/news3/recognition/DualStreamArbitrator"

    .line 641
    .line 642
    const-string v7, "arbitrateSegmentWithAnchorAlignment"

    .line 643
    .line 644
    invoke-interface {v2, v6, v7, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 645
    .line 646
    .line 647
    move-result-object v2

    .line 648
    check-cast v2, Lxhd;

    .line 649
    .line 650
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 651
    .line 652
    .line 653
    move-result v3

    .line 654
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 655
    .line 656
    .line 657
    move-result v1

    .line 658
    const-string v4, "Segment anchor alignment failed: biased=%d, unbiased=%d [news3]"

    .line 659
    .line 660
    invoke-interface {v2, v4, v3, v1}, Lxhd;->z(Ljava/lang/String;II)V

    .line 661
    .line 662
    .line 663
    invoke-static {v0}, Linl;->a(Ljava/lang/String;)Linl;

    .line 664
    .line 665
    .line 666
    move-result-object v1

    .line 667
    goto :goto_c

    .line 668
    :cond_13
    const/16 v16, 0x0

    .line 669
    .line 670
    invoke-static {v0}, Linl;->a(Ljava/lang/String;)Linl;

    .line 671
    .line 672
    .line 673
    move-result-object v1

    .line 674
    goto :goto_c

    .line 675
    :cond_14
    const/16 v16, 0x0

    .line 676
    .line 677
    invoke-static {v0}, Linl;->a(Ljava/lang/String;)Linl;

    .line 678
    .line 679
    .line 680
    move-result-object v1

    .line 681
    :goto_c
    invoke-virtual {v1}, Linl;->r()Z

    .line 682
    .line 683
    .line 684
    move-result v2

    .line 685
    if-nez v2, :cond_3e

    .line 686
    .line 687
    sget-object v2, Linh;->j:Lomh;

    .line 688
    .line 689
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 690
    .line 691
    .line 692
    move-result-object v2

    .line 693
    check-cast v2, Ljava/lang/Boolean;

    .line 694
    .line 695
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 696
    .line 697
    .line 698
    move-result v2

    .line 699
    if-eqz v2, :cond_3e

    .line 700
    .line 701
    invoke-virtual/range {p1 .. p1}, Ljava/lang/String;->isEmpty()Z

    .line 702
    .line 703
    .line 704
    move-result v2

    .line 705
    if-nez v2, :cond_3e

    .line 706
    .line 707
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 708
    .line 709
    .line 710
    move-result v2

    .line 711
    if-nez v2, :cond_3e

    .line 712
    .line 713
    invoke-virtual/range {p1 .. p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 714
    .line 715
    .line 716
    move-result v2

    .line 717
    if-nez v2, :cond_3e

    .line 718
    .line 719
    invoke-direct/range {p0 .. p0}, Linn;->g()Lioa;

    .line 720
    .line 721
    .line 722
    move-result-object v2

    .line 723
    invoke-virtual/range {p1 .. p1}, Ljava/lang/String;->isEmpty()Z

    .line 724
    .line 725
    .line 726
    move-result v3

    .line 727
    if-nez v3, :cond_3c

    .line 728
    .line 729
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 730
    .line 731
    .line 732
    move-result v3

    .line 733
    if-nez v3, :cond_3c

    .line 734
    .line 735
    invoke-virtual/range {p1 .. p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 736
    .line 737
    .line 738
    move-result v3

    .line 739
    if-nez v3, :cond_3c

    .line 740
    .line 741
    invoke-virtual {v2}, Lioa;->d()Z

    .line 742
    .line 743
    .line 744
    move-result v3

    .line 745
    if-nez v3, :cond_3c

    .line 746
    .line 747
    invoke-static/range {p1 .. p1}, Liod;->h(Ljava/lang/String;)Ljava/util/List;

    .line 748
    .line 749
    .line 750
    move-result-object v4

    .line 751
    invoke-static {v0}, Liod;->h(Ljava/lang/String;)Ljava/util/List;

    .line 752
    .line 753
    .line 754
    move-result-object v7

    .line 755
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 756
    .line 757
    .line 758
    move-result v3

    .line 759
    if-nez v3, :cond_3b

    .line 760
    .line 761
    invoke-interface {v7}, Ljava/util/List;->isEmpty()Z

    .line 762
    .line 763
    .line 764
    move-result v3

    .line 765
    if-nez v3, :cond_3b

    .line 766
    .line 767
    new-instance v9, Ljava/util/ArrayList;

    .line 768
    .line 769
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    .line 770
    .line 771
    .line 772
    move/from16 v3, v16

    .line 773
    .line 774
    :goto_d
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 775
    .line 776
    .line 777
    move-result v5

    .line 778
    if-ge v3, v5, :cond_17

    .line 779
    .line 780
    add-int/lit8 v5, v3, 0x1

    .line 781
    .line 782
    invoke-interface {v4, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 783
    .line 784
    .line 785
    move-result-object v6

    .line 786
    check-cast v6, Lioc;

    .line 787
    .line 788
    iget-object v6, v6, Lioc;->a:Ljava/lang/String;

    .line 789
    .line 790
    invoke-virtual {v2, v6}, Lioa;->c(Ljava/lang/String;)Z

    .line 791
    .line 792
    .line 793
    move-result v6

    .line 794
    if-eqz v6, :cond_16

    .line 795
    .line 796
    :goto_e
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 797
    .line 798
    .line 799
    move-result v6

    .line 800
    if-ge v5, v6, :cond_15

    .line 801
    .line 802
    sub-int v6, v5, v3

    .line 803
    .line 804
    const/16 v8, 0x8

    .line 805
    .line 806
    if-ge v6, v8, :cond_15

    .line 807
    .line 808
    invoke-interface {v4, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 809
    .line 810
    .line 811
    move-result-object v6

    .line 812
    check-cast v6, Lioc;

    .line 813
    .line 814
    iget-object v6, v6, Lioc;->a:Ljava/lang/String;

    .line 815
    .line 816
    invoke-virtual {v2, v6}, Lioa;->c(Ljava/lang/String;)Z

    .line 817
    .line 818
    .line 819
    move-result v6

    .line 820
    if-eqz v6, :cond_15

    .line 821
    .line 822
    add-int/lit8 v5, v5, 0x1

    .line 823
    .line 824
    goto :goto_e

    .line 825
    :cond_15
    filled-new-array {v3, v5}, [I

    .line 826
    .line 827
    .line 828
    move-result-object v3

    .line 829
    invoke-interface {v9, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 830
    .line 831
    .line 832
    :cond_16
    move v3, v5

    .line 833
    goto :goto_d

    .line 834
    :cond_17
    invoke-interface {v9}, Ljava/util/List;->isEmpty()Z

    .line 835
    .line 836
    .line 837
    move-result v2

    .line 838
    if-eqz v2, :cond_18

    .line 839
    .line 840
    invoke-static {v0}, Linl;->a(Ljava/lang/String;)Linl;

    .line 841
    .line 842
    .line 843
    move-result-object v0

    .line 844
    move-object/from16 v17, v1

    .line 845
    .line 846
    goto/16 :goto_25

    .line 847
    .line 848
    :cond_18
    invoke-static {v4}, Lior;->b(Ljava/util/List;)[Ljava/lang/String;

    .line 849
    .line 850
    .line 851
    move-result-object v5

    .line 852
    invoke-static {v7}, Lior;->b(Ljava/util/List;)[Ljava/lang/String;

    .line 853
    .line 854
    .line 855
    move-result-object v8

    .line 856
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 857
    .line 858
    .line 859
    move-result v2

    .line 860
    new-array v6, v2, [Z

    .line 861
    .line 862
    invoke-interface {v9}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 863
    .line 864
    .line 865
    move-result-object v2

    .line 866
    :goto_f
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 867
    .line 868
    .line 869
    move-result v3

    .line 870
    const/4 v10, 0x1

    .line 871
    if-eqz v3, :cond_1a

    .line 872
    .line 873
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 874
    .line 875
    .line 876
    move-result-object v3

    .line 877
    check-cast v3, [I

    .line 878
    .line 879
    aget v11, v3, v16

    .line 880
    .line 881
    :goto_10
    aget v12, v3, v10

    .line 882
    .line 883
    if-ge v11, v12, :cond_19

    .line 884
    .line 885
    aput-boolean v10, v6, v11

    .line 886
    .line 887
    add-int/lit8 v11, v11, 0x1

    .line 888
    .line 889
    goto :goto_10

    .line 890
    :cond_19
    goto :goto_f

    .line 891
    :cond_1a
    new-instance v18, Lmbk;

    .line 892
    .line 893
    move-object/from16 v3, v18

    .line 894
    .line 895
    invoke-direct/range {v3 .. v8}, Lmbk;-><init>(Ljava/util/List;[Ljava/lang/String;[ZLjava/util/List;[Ljava/lang/String;)V

    .line 896
    .line 897
    .line 898
    sget-object v2, Linh;->i:Lomh;

    .line 899
    .line 900
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 901
    .line 902
    .line 903
    move-result-object v2

    .line 904
    check-cast v2, Ljava/lang/Long;

    .line 905
    .line 906
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 907
    .line 908
    .line 909
    move-result-wide v5

    .line 910
    const-wide/16 v11, 0x0

    .line 911
    .line 912
    invoke-static {v11, v12, v5, v6}, Ljava/lang/Math;->max(JJ)J

    .line 913
    .line 914
    .line 915
    move-result-wide v5

    .line 916
    long-to-int v2, v5

    .line 917
    new-instance v5, Ljava/util/ArrayList;

    .line 918
    .line 919
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 920
    .line 921
    .line 922
    new-instance v6, Ljava/util/ArrayList;

    .line 923
    .line 924
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 925
    .line 926
    .line 927
    invoke-interface {v9}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 928
    .line 929
    .line 930
    move-result-object v8

    .line 931
    move/from16 v9, v16

    .line 932
    .line 933
    :goto_11
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 934
    .line 935
    .line 936
    move-result v11

    .line 937
    const-string v12, "WindowPhoneticArbitrator.java"

    .line 938
    .line 939
    const-string v13, "com/google/android/apps/inputmethod/libs/news3/recognition/WindowPhoneticArbitrator"

    .line 940
    .line 941
    if-eqz v11, :cond_39

    .line 942
    .line 943
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 944
    .line 945
    .line 946
    move-result-object v11

    .line 947
    check-cast v11, [I

    .line 948
    .line 949
    aget v14, v11, v16

    .line 950
    .line 951
    aget v15, v11, v10

    .line 952
    .line 953
    move/from16 p0, v10

    .line 954
    .line 955
    iget-object v10, v3, Lmbk;->d:Ljava/lang/Object;

    .line 956
    .line 957
    move-object/from16 v17, v1

    .line 958
    .line 959
    iget-object v1, v3, Lmbk;->e:Ljava/lang/Object;

    .line 960
    .line 961
    move-object/from16 v24, v1

    .line 962
    .line 963
    sub-int v1, v15, v14

    .line 964
    .line 965
    move/from16 p1, v2

    .line 966
    .line 967
    const/4 v2, 0x2

    .line 968
    invoke-static {v2, v14}, Ljava/lang/Math;->min(II)I

    .line 969
    .line 970
    .line 971
    move-result v18

    .line 972
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 973
    .line 974
    .line 975
    move-result v19

    .line 976
    move-object/from16 v20, v3

    .line 977
    .line 978
    sub-int v3, v19, v15

    .line 979
    .line 980
    invoke-static {v2, v3}, Ljava/lang/Math;->min(II)I

    .line 981
    .line 982
    .line 983
    move-result v2

    .line 984
    if-nez v18, :cond_1c

    .line 985
    .line 986
    if-nez v2, :cond_1b

    .line 987
    .line 988
    move/from16 v3, p0

    .line 989
    .line 990
    move/from16 v2, v16

    .line 991
    .line 992
    move/from16 v22, v2

    .line 993
    .line 994
    goto :goto_12

    .line 995
    :cond_1b
    move/from16 v3, v16

    .line 996
    .line 997
    move/from16 v22, v3

    .line 998
    .line 999
    goto :goto_12

    .line 1000
    :cond_1c
    move/from16 v3, v16

    .line 1001
    .line 1002
    move/from16 v22, v18

    .line 1003
    .line 1004
    :goto_12
    add-int/lit8 v25, v1, 0x2

    .line 1005
    .line 1006
    move/from16 v26, v2

    .line 1007
    .line 1008
    invoke-interface/range {v24 .. v24}, Ljava/util/List;->size()I

    .line 1009
    .line 1010
    .line 1011
    move-result v2

    .line 1012
    const/16 v27, 0x0

    .line 1013
    .line 1014
    move/from16 v28, v3

    .line 1015
    .line 1016
    move v3, v9

    .line 1017
    move/from16 v30, v16

    .line 1018
    .line 1019
    move-object/from16 v29, v27

    .line 1020
    .line 1021
    :goto_13
    if-ge v3, v2, :cond_2e

    .line 1022
    .line 1023
    if-eqz v28, :cond_1d

    .line 1024
    .line 1025
    if-ne v3, v9, :cond_2e

    .line 1026
    .line 1027
    :cond_1d
    add-int/lit8 v31, v3, 0x1

    .line 1028
    .line 1029
    move/from16 v32, v3

    .line 1030
    .line 1031
    const/4 v3, -0x1

    .line 1032
    if-nez v22, :cond_1e

    .line 1033
    .line 1034
    move-object/from16 v33, v8

    .line 1035
    .line 1036
    move/from16 v8, v16

    .line 1037
    .line 1038
    move-object/from16 v18, v20

    .line 1039
    .line 1040
    move/from16 v34, v22

    .line 1041
    .line 1042
    goto :goto_14

    .line 1043
    :cond_1e
    move-object/from16 v18, v20

    .line 1044
    .line 1045
    add-int/lit8 v20, v14, -0x1

    .line 1046
    .line 1047
    add-int/lit8 v21, v32, -0x1

    .line 1048
    .line 1049
    const/16 v23, 0x0

    .line 1050
    .line 1051
    const/16 v19, 0x1

    .line 1052
    .line 1053
    move-object/from16 v33, v8

    .line 1054
    .line 1055
    invoke-static/range {v18 .. v23}, Lior;->c(Lmbk;ZIIIZ)I

    .line 1056
    .line 1057
    .line 1058
    move-result v8

    .line 1059
    move/from16 v34, v22

    .line 1060
    .line 1061
    if-ne v8, v3, :cond_1f

    .line 1062
    .line 1063
    move/from16 v37, v9

    .line 1064
    .line 1065
    goto/16 :goto_1d

    .line 1066
    .line 1067
    :cond_1f
    :goto_14
    add-int v3, v32, v25

    .line 1068
    .line 1069
    invoke-static {v2, v3}, Ljava/lang/Math;->min(II)I

    .line 1070
    .line 1071
    .line 1072
    move-result v3

    .line 1073
    move/from16 v36, v8

    .line 1074
    .line 1075
    move/from16 v37, v9

    .line 1076
    .line 1077
    move-object/from16 v8, v29

    .line 1078
    .line 1079
    move/from16 v9, v31

    .line 1080
    .line 1081
    :goto_15
    if-gt v9, v3, :cond_2d

    .line 1082
    .line 1083
    if-eqz v28, :cond_20

    .line 1084
    .line 1085
    if-eq v9, v2, :cond_20

    .line 1086
    .line 1087
    move/from16 v35, v2

    .line 1088
    .line 1089
    move/from16 v19, v14

    .line 1090
    .line 1091
    move/from16 v20, v15

    .line 1092
    .line 1093
    move-object/from16 v15, v18

    .line 1094
    .line 1095
    move-object/from16 v21, v24

    .line 1096
    .line 1097
    move/from16 v24, p1

    .line 1098
    .line 1099
    move/from16 p1, v1

    .line 1100
    .line 1101
    move v14, v9

    .line 1102
    move-object/from16 v18, v10

    .line 1103
    .line 1104
    move/from16 v10, v32

    .line 1105
    .line 1106
    goto/16 :goto_1c

    .line 1107
    .line 1108
    :cond_20
    if-nez v26, :cond_21

    .line 1109
    .line 1110
    move/from16 v35, v2

    .line 1111
    .line 1112
    move/from16 v21, v9

    .line 1113
    .line 1114
    move/from16 v20, v15

    .line 1115
    .line 1116
    move/from16 v9, v16

    .line 1117
    .line 1118
    move-object/from16 v15, v18

    .line 1119
    .line 1120
    goto :goto_16

    .line 1121
    :cond_21
    const/16 v19, 0x0

    .line 1122
    .line 1123
    const/16 v23, 0x0

    .line 1124
    .line 1125
    move/from16 v21, v9

    .line 1126
    .line 1127
    move/from16 v20, v15

    .line 1128
    .line 1129
    move/from16 v22, v26

    .line 1130
    .line 1131
    invoke-static/range {v18 .. v23}, Lior;->c(Lmbk;ZIIIZ)I

    .line 1132
    .line 1133
    .line 1134
    move-result v9

    .line 1135
    move/from16 v35, v2

    .line 1136
    .line 1137
    move-object/from16 v15, v18

    .line 1138
    .line 1139
    const/4 v2, -0x1

    .line 1140
    if-eq v9, v2, :cond_22

    .line 1141
    .line 1142
    :goto_16
    if-nez v28, :cond_23

    .line 1143
    .line 1144
    add-int v9, v36, v9

    .line 1145
    .line 1146
    if-nez v9, :cond_23

    .line 1147
    .line 1148
    :cond_22
    move-object/from16 v18, v10

    .line 1149
    .line 1150
    move/from16 v19, v14

    .line 1151
    .line 1152
    move/from16 v14, v21

    .line 1153
    .line 1154
    move-object/from16 v21, v24

    .line 1155
    .line 1156
    move/from16 v10, v32

    .line 1157
    .line 1158
    move/from16 v24, p1

    .line 1159
    .line 1160
    move/from16 p1, v1

    .line 1161
    .line 1162
    goto/16 :goto_1c

    .line 1163
    .line 1164
    :cond_23
    move-object/from16 v18, v10

    .line 1165
    .line 1166
    move/from16 v19, v14

    .line 1167
    .line 1168
    move/from16 v23, v21

    .line 1169
    .line 1170
    move-object/from16 v21, v24

    .line 1171
    .line 1172
    move/from16 v22, v32

    .line 1173
    .line 1174
    move/from16 v24, p1

    .line 1175
    .line 1176
    invoke-static/range {v18 .. v24}, Lior;->a(Ljava/util/List;IILjava/util/List;III)I

    .line 1177
    .line 1178
    .line 1179
    move-result v9

    .line 1180
    move/from16 v10, v22

    .line 1181
    .line 1182
    move/from16 v14, v23

    .line 1183
    .line 1184
    const v2, 0x7fffffff

    .line 1185
    .line 1186
    .line 1187
    if-ne v9, v2, :cond_24

    .line 1188
    .line 1189
    move/from16 p1, v1

    .line 1190
    .line 1191
    goto :goto_19

    .line 1192
    :cond_24
    sub-int v2, v14, v10

    .line 1193
    .line 1194
    move/from16 p1, v1

    .line 1195
    .line 1196
    if-le v2, v1, :cond_28

    .line 1197
    .line 1198
    move v2, v10

    .line 1199
    :goto_17
    sub-int v1, v14, p1

    .line 1200
    .line 1201
    if-gt v2, v1, :cond_28

    .line 1202
    .line 1203
    add-int v1, v2, p1

    .line 1204
    .line 1205
    :goto_18
    if-gt v1, v14, :cond_27

    .line 1206
    .line 1207
    if-ne v2, v10, :cond_25

    .line 1208
    .line 1209
    if-ne v1, v14, :cond_25

    .line 1210
    .line 1211
    move/from16 v23, v1

    .line 1212
    .line 1213
    move/from16 v22, v2

    .line 1214
    .line 1215
    goto :goto_1a

    .line 1216
    :cond_25
    move/from16 v23, v1

    .line 1217
    .line 1218
    move/from16 v22, v2

    .line 1219
    .line 1220
    invoke-static/range {v18 .. v24}, Lior;->a(Ljava/util/List;IILjava/util/List;III)I

    .line 1221
    .line 1222
    .line 1223
    move-result v1

    .line 1224
    if-gt v1, v9, :cond_26

    .line 1225
    .line 1226
    :goto_19
    const v2, 0x7fffffff

    .line 1227
    .line 1228
    .line 1229
    const v9, 0x7fffffff

    .line 1230
    .line 1231
    .line 1232
    goto :goto_1b

    .line 1233
    :cond_26
    :goto_1a
    add-int/lit8 v1, v23, 0x1

    .line 1234
    .line 1235
    move/from16 v2, v22

    .line 1236
    .line 1237
    goto :goto_18

    .line 1238
    :cond_27
    move/from16 v22, v2

    .line 1239
    .line 1240
    add-int/lit8 v2, v22, 0x1

    .line 1241
    .line 1242
    goto :goto_17

    .line 1243
    :cond_28
    const v2, 0x7fffffff

    .line 1244
    .line 1245
    .line 1246
    :goto_1b
    if-eq v9, v2, :cond_2c

    .line 1247
    .line 1248
    sub-int v1, v10, v19

    .line 1249
    .line 1250
    new-instance v2, Lioq;

    .line 1251
    .line 1252
    invoke-static {v1}, Ljava/lang/Math;->abs(I)I

    .line 1253
    .line 1254
    .line 1255
    move-result v1

    .line 1256
    invoke-direct {v2, v10, v14, v1, v9}, Lioq;-><init>(IIII)V

    .line 1257
    .line 1258
    .line 1259
    if-nez v8, :cond_29

    .line 1260
    .line 1261
    move-object v8, v2

    .line 1262
    goto :goto_1c

    .line 1263
    :cond_29
    iget v1, v2, Lioq;->d:I

    .line 1264
    .line 1265
    iget v9, v8, Lioq;->d:I

    .line 1266
    .line 1267
    invoke-static {v1, v9}, Ljava/lang/Integer;->compare(II)I

    .line 1268
    .line 1269
    .line 1270
    move-result v1

    .line 1271
    if-nez v1, :cond_2a

    .line 1272
    .line 1273
    iget v1, v2, Lioq;->c:I

    .line 1274
    .line 1275
    iget v9, v8, Lioq;->c:I

    .line 1276
    .line 1277
    invoke-static {v1, v9}, Ljava/lang/Integer;->compare(II)I

    .line 1278
    .line 1279
    .line 1280
    move-result v1

    .line 1281
    if-nez v1, :cond_2a

    .line 1282
    .line 1283
    iget v1, v2, Lioq;->b:I

    .line 1284
    .line 1285
    iget v9, v2, Lioq;->a:I

    .line 1286
    .line 1287
    move/from16 v22, v1

    .line 1288
    .line 1289
    iget v1, v8, Lioq;->b:I

    .line 1290
    .line 1291
    move/from16 v23, v1

    .line 1292
    .line 1293
    iget v1, v8, Lioq;->a:I

    .line 1294
    .line 1295
    sub-int v9, v22, v9

    .line 1296
    .line 1297
    sub-int v1, v23, v1

    .line 1298
    .line 1299
    invoke-static {v9, v1}, Ljava/lang/Integer;->compare(II)I

    .line 1300
    .line 1301
    .line 1302
    move-result v1

    .line 1303
    :cond_2a
    if-gez v1, :cond_2b

    .line 1304
    .line 1305
    move-object v8, v2

    .line 1306
    move/from16 v30, v16

    .line 1307
    .line 1308
    goto :goto_1c

    .line 1309
    :cond_2b
    if-nez v1, :cond_2c

    .line 1310
    .line 1311
    move/from16 v30, p0

    .line 1312
    .line 1313
    :cond_2c
    :goto_1c
    add-int/lit8 v9, v14, 0x1

    .line 1314
    .line 1315
    move/from16 v1, p1

    .line 1316
    .line 1317
    move/from16 v32, v10

    .line 1318
    .line 1319
    move-object/from16 v10, v18

    .line 1320
    .line 1321
    move/from16 v14, v19

    .line 1322
    .line 1323
    move/from16 p1, v24

    .line 1324
    .line 1325
    move/from16 v2, v35

    .line 1326
    .line 1327
    move-object/from16 v18, v15

    .line 1328
    .line 1329
    move/from16 v15, v20

    .line 1330
    .line 1331
    move-object/from16 v24, v21

    .line 1332
    .line 1333
    goto/16 :goto_15

    .line 1334
    .line 1335
    :cond_2d
    move-object/from16 v29, v8

    .line 1336
    .line 1337
    :goto_1d
    move/from16 v35, v2

    .line 1338
    .line 1339
    move/from16 v19, v14

    .line 1340
    .line 1341
    move/from16 v20, v15

    .line 1342
    .line 1343
    move-object/from16 v15, v18

    .line 1344
    .line 1345
    move-object/from16 v21, v24

    .line 1346
    .line 1347
    move/from16 v24, p1

    .line 1348
    .line 1349
    move/from16 p1, v1

    .line 1350
    .line 1351
    move-object/from16 v18, v10

    .line 1352
    .line 1353
    move/from16 v1, v20

    .line 1354
    .line 1355
    move-object/from16 v20, v15

    .line 1356
    .line 1357
    move v15, v1

    .line 1358
    move/from16 v1, p1

    .line 1359
    .line 1360
    move-object/from16 v10, v18

    .line 1361
    .line 1362
    move/from16 v14, v19

    .line 1363
    .line 1364
    move/from16 p1, v24

    .line 1365
    .line 1366
    move/from16 v3, v31

    .line 1367
    .line 1368
    move-object/from16 v8, v33

    .line 1369
    .line 1370
    move/from16 v22, v34

    .line 1371
    .line 1372
    move/from16 v2, v35

    .line 1373
    .line 1374
    move/from16 v9, v37

    .line 1375
    .line 1376
    move-object/from16 v24, v21

    .line 1377
    .line 1378
    goto/16 :goto_13

    .line 1379
    .line 1380
    :cond_2e
    move/from16 v24, p1

    .line 1381
    .line 1382
    move-object/from16 v33, v8

    .line 1383
    .line 1384
    move/from16 v37, v9

    .line 1385
    .line 1386
    move-object/from16 v15, v20

    .line 1387
    .line 1388
    if-eqz v30, :cond_2f

    .line 1389
    .line 1390
    sget-object v1, Lior;->a:Lxhg;

    .line 1391
    .line 1392
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 1393
    .line 1394
    .line 1395
    move-result-object v1

    .line 1396
    check-cast v1, Lxhd;

    .line 1397
    .line 1398
    const-string v2, "findBestMatch"

    .line 1399
    .line 1400
    const/16 v3, 0x114

    .line 1401
    .line 1402
    invoke-interface {v1, v13, v2, v3, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1403
    .line 1404
    .line 1405
    move-result-object v1

    .line 1406
    check-cast v1, Lxhd;

    .line 1407
    .line 1408
    const-string v2, "Ambiguous biasing window; keeping the unbiased words [news3]"

    .line 1409
    .line 1410
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 1411
    .line 1412
    .line 1413
    move-object/from16 v1, v27

    .line 1414
    .line 1415
    goto :goto_1e

    .line 1416
    :cond_2f
    move-object/from16 v1, v29

    .line 1417
    .line 1418
    :goto_1e
    if-eqz v1, :cond_38

    .line 1419
    .line 1420
    aget v2, v11, v16

    .line 1421
    .line 1422
    aget v3, v11, p0

    .line 1423
    .line 1424
    new-instance v8, Ljava/util/ArrayList;

    .line 1425
    .line 1426
    invoke-direct {v8}, Ljava/util/ArrayList;-><init>()V

    .line 1427
    .line 1428
    .line 1429
    new-instance v9, Ljava/util/ArrayList;

    .line 1430
    .line 1431
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    .line 1432
    .line 1433
    .line 1434
    sub-int v10, v3, v2

    .line 1435
    .line 1436
    iget v11, v1, Lioq;->a:I

    .line 1437
    .line 1438
    iget v1, v1, Lioq;->b:I

    .line 1439
    .line 1440
    sub-int v12, v1, v11

    .line 1441
    .line 1442
    if-ne v10, v12, :cond_33

    .line 1443
    .line 1444
    move/from16 v3, v16

    .line 1445
    .line 1446
    :goto_1f
    if-ge v3, v10, :cond_32

    .line 1447
    .line 1448
    add-int v12, v11, v3

    .line 1449
    .line 1450
    invoke-interface {v7, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1451
    .line 1452
    .line 1453
    move-result-object v12

    .line 1454
    check-cast v12, Lioc;

    .line 1455
    .line 1456
    add-int v13, v2, v3

    .line 1457
    .line 1458
    invoke-interface {v4, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1459
    .line 1460
    .line 1461
    move-result-object v13

    .line 1462
    check-cast v13, Lioc;

    .line 1463
    .line 1464
    iget-object v13, v13, Lioc;->a:Ljava/lang/String;

    .line 1465
    .line 1466
    iget-object v14, v12, Lioc;->a:Ljava/lang/String;

    .line 1467
    .line 1468
    invoke-virtual {v13, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1469
    .line 1470
    .line 1471
    move-result v18

    .line 1472
    if-eqz v18, :cond_30

    .line 1473
    .line 1474
    move/from16 v18, v1

    .line 1475
    .line 1476
    goto :goto_20

    .line 1477
    :cond_30
    move/from16 v18, v1

    .line 1478
    .line 1479
    iget v1, v12, Lioc;->c:I

    .line 1480
    .line 1481
    iget v12, v12, Lioc;->d:I

    .line 1482
    .line 1483
    invoke-static {v13, v14, v0, v1, v12}, Liod;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;II)Ljava/lang/String;

    .line 1484
    .line 1485
    .line 1486
    move-result-object v13

    .line 1487
    invoke-virtual {v13, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1488
    .line 1489
    .line 1490
    move-result v19

    .line 1491
    if-nez v19, :cond_31

    .line 1492
    .line 1493
    invoke-static {v13, v14}, Liod;->i(Ljava/lang/String;Ljava/lang/String;)Z

    .line 1494
    .line 1495
    .line 1496
    move-result v14

    .line 1497
    if-nez v14, :cond_31

    .line 1498
    .line 1499
    new-instance v14, Liob;

    .line 1500
    .line 1501
    invoke-direct {v14, v1, v12, v13}, Liob;-><init>(IILjava/lang/String;)V

    .line 1502
    .line 1503
    .line 1504
    invoke-interface {v8, v14}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1505
    .line 1506
    .line 1507
    invoke-interface {v9, v13}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1508
    .line 1509
    .line 1510
    :cond_31
    :goto_20
    add-int/lit8 v3, v3, 0x1

    .line 1511
    .line 1512
    move/from16 v1, v18

    .line 1513
    .line 1514
    goto :goto_1f

    .line 1515
    :cond_32
    move/from16 v18, v1

    .line 1516
    .line 1517
    goto/16 :goto_23

    .line 1518
    .line 1519
    :cond_33
    move/from16 v18, v1

    .line 1520
    .line 1521
    add-int/lit8 v1, v18, -0x1

    .line 1522
    .line 1523
    invoke-interface {v7, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1524
    .line 1525
    .line 1526
    move-result-object v1

    .line 1527
    check-cast v1, Lioc;

    .line 1528
    .line 1529
    new-instance v10, Ljava/lang/StringBuilder;

    .line 1530
    .line 1531
    invoke-direct {v10}, Ljava/lang/StringBuilder;-><init>()V

    .line 1532
    .line 1533
    .line 1534
    :goto_21
    if-ge v2, v3, :cond_36

    .line 1535
    .line 1536
    invoke-interface {v4, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1537
    .line 1538
    .line 1539
    move-result-object v12

    .line 1540
    check-cast v12, Lioc;

    .line 1541
    .line 1542
    iget-object v12, v12, Lioc;->a:Ljava/lang/String;

    .line 1543
    .line 1544
    add-int/lit8 v13, v3, -0x1

    .line 1545
    .line 1546
    if-ne v2, v13, :cond_34

    .line 1547
    .line 1548
    iget-object v13, v1, Lioc;->a:Ljava/lang/String;

    .line 1549
    .line 1550
    iget v14, v1, Lioc;->c:I

    .line 1551
    .line 1552
    move/from16 v19, v2

    .line 1553
    .line 1554
    iget v2, v1, Lioc;->d:I

    .line 1555
    .line 1556
    invoke-static {v12, v13, v0, v14, v2}, Liod;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;II)Ljava/lang/String;

    .line 1557
    .line 1558
    .line 1559
    move-result-object v12

    .line 1560
    goto :goto_22

    .line 1561
    :cond_34
    move/from16 v19, v2

    .line 1562
    .line 1563
    :goto_22
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->length()I

    .line 1564
    .line 1565
    .line 1566
    move-result v2

    .line 1567
    if-lez v2, :cond_35

    .line 1568
    .line 1569
    const/16 v2, 0x20

    .line 1570
    .line 1571
    invoke-virtual {v10, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 1572
    .line 1573
    .line 1574
    :cond_35
    invoke-virtual {v10, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1575
    .line 1576
    .line 1577
    invoke-interface {v9, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1578
    .line 1579
    .line 1580
    add-int/lit8 v12, v19, 0x1

    .line 1581
    .line 1582
    move v2, v12

    .line 1583
    goto :goto_21

    .line 1584
    :cond_36
    invoke-interface {v7, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1585
    .line 1586
    .line 1587
    move-result-object v3

    .line 1588
    check-cast v3, Lioc;

    .line 1589
    .line 1590
    iget v3, v3, Lioc;->c:I

    .line 1591
    .line 1592
    iget v1, v1, Lioc;->d:I

    .line 1593
    .line 1594
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1595
    .line 1596
    .line 1597
    move-result-object v10

    .line 1598
    invoke-virtual {v0, v3, v1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 1599
    .line 1600
    .line 1601
    move-result-object v11

    .line 1602
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1603
    .line 1604
    .line 1605
    move-result v12

    .line 1606
    if-nez v12, :cond_37

    .line 1607
    .line 1608
    invoke-static {v10, v11}, Liod;->i(Ljava/lang/String;Ljava/lang/String;)Z

    .line 1609
    .line 1610
    .line 1611
    move-result v11

    .line 1612
    if-nez v11, :cond_37

    .line 1613
    .line 1614
    new-instance v11, Liob;

    .line 1615
    .line 1616
    invoke-static {v9}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 1617
    .line 1618
    .line 1619
    move-result-object v12

    .line 1620
    invoke-direct {v11, v3, v1, v10, v12}, Liob;-><init>(IILjava/lang/String;Lwyx;)V

    .line 1621
    .line 1622
    .line 1623
    invoke-interface {v8, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1624
    .line 1625
    .line 1626
    goto :goto_23

    .line 1627
    :cond_37
    invoke-interface {v9}, Ljava/util/List;->clear()V

    .line 1628
    .line 1629
    .line 1630
    :goto_23
    new-instance v1, Liop;

    .line 1631
    .line 1632
    invoke-static {v8}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 1633
    .line 1634
    .line 1635
    move-result-object v3

    .line 1636
    invoke-static {v9}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 1637
    .line 1638
    .line 1639
    move-result-object v8

    .line 1640
    invoke-direct {v1, v3, v8}, Liop;-><init>(Lwyx;Lwyx;)V

    .line 1641
    .line 1642
    .line 1643
    iget-object v3, v1, Liop;->a:Lwyx;

    .line 1644
    .line 1645
    invoke-interface {v5, v3}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 1646
    .line 1647
    .line 1648
    iget-object v1, v1, Liop;->b:Lwyx;

    .line 1649
    .line 1650
    invoke-interface {v6, v1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 1651
    .line 1652
    .line 1653
    move/from16 v9, v18

    .line 1654
    .line 1655
    goto :goto_24

    .line 1656
    :cond_38
    move/from16 v9, v37

    .line 1657
    .line 1658
    :goto_24
    move/from16 v10, p0

    .line 1659
    .line 1660
    move-object v3, v15

    .line 1661
    move-object/from16 v1, v17

    .line 1662
    .line 1663
    move/from16 v2, v24

    .line 1664
    .line 1665
    move-object/from16 v8, v33

    .line 1666
    .line 1667
    goto/16 :goto_11

    .line 1668
    .line 1669
    :cond_39
    move-object/from16 v17, v1

    .line 1670
    .line 1671
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 1672
    .line 1673
    .line 1674
    move-result v1

    .line 1675
    if-eqz v1, :cond_3a

    .line 1676
    .line 1677
    invoke-static {v0}, Linl;->a(Ljava/lang/String;)Linl;

    .line 1678
    .line 1679
    .line 1680
    move-result-object v0

    .line 1681
    goto :goto_25

    .line 1682
    :cond_3a
    sget-object v1, Lior;->a:Lxhg;

    .line 1683
    .line 1684
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 1685
    .line 1686
    .line 1687
    move-result-object v1

    .line 1688
    check-cast v1, Lxhd;

    .line 1689
    .line 1690
    const-string v2, "arbitrate"

    .line 1691
    .line 1692
    const/16 v3, 0x88

    .line 1693
    .line 1694
    invoke-interface {v1, v13, v2, v3, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1695
    .line 1696
    .line 1697
    move-result-object v1

    .line 1698
    check-cast v1, Lxhd;

    .line 1699
    .line 1700
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1701
    .line 1702
    .line 1703
    move-result v2

    .line 1704
    const-string v3, "Window arbitration grafted %d biasing edit(s) [news3]"

    .line 1705
    .line 1706
    invoke-interface {v1, v3, v2}, Lxhd;->u(Ljava/lang/String;I)V

    .line 1707
    .line 1708
    .line 1709
    new-instance v1, Linl;

    .line 1710
    .line 1711
    invoke-static {v0, v5}, Liod;->d(Ljava/lang/String;Ljava/util/List;)Ljava/lang/String;

    .line 1712
    .line 1713
    .line 1714
    move-result-object v2

    .line 1715
    invoke-static {v6}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 1716
    .line 1717
    .line 1718
    move-result-object v3

    .line 1719
    invoke-static {v0, v5}, Liod;->b(Ljava/lang/String;Ljava/util/List;)Lwyx;

    .line 1720
    .line 1721
    .line 1722
    move-result-object v0

    .line 1723
    invoke-direct {v1, v2, v3, v0}, Linl;-><init>(Ljava/lang/String;Lwyx;Lwyx;)V

    .line 1724
    .line 1725
    .line 1726
    move-object v0, v1

    .line 1727
    goto :goto_25

    .line 1728
    :cond_3b
    move-object/from16 v17, v1

    .line 1729
    .line 1730
    invoke-static {v0}, Linl;->a(Ljava/lang/String;)Linl;

    .line 1731
    .line 1732
    .line 1733
    move-result-object v0

    .line 1734
    goto :goto_25

    .line 1735
    :cond_3c
    move-object/from16 v17, v1

    .line 1736
    .line 1737
    invoke-static {v0}, Linl;->a(Ljava/lang/String;)Linl;

    .line 1738
    .line 1739
    .line 1740
    move-result-object v0

    .line 1741
    :goto_25
    invoke-virtual {v0}, Linl;->r()Z

    .line 1742
    .line 1743
    .line 1744
    move-result v1

    .line 1745
    if-eqz v1, :cond_3d

    .line 1746
    .line 1747
    move-object v1, v0

    .line 1748
    goto :goto_26

    .line 1749
    :cond_3d
    move-object/from16 v1, v17

    .line 1750
    .line 1751
    :cond_3e
    :goto_26
    return-object v1
.end method

.method private final g()Lioa;
    .locals 1

    .line 1
    iget-object v0, p0, Linn;->e:Lioa;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Linn;->c:Landroid/content/Context;

    .line 6
    .line 7
    invoke-static {v0}, Lioa;->a(Landroid/content/Context;)Lioa;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iput-object v0, p0, Linn;->e:Lioa;

    .line 12
    .line 13
    :cond_0
    return-object v0
.end method

.method private final h(Lwyx;Lwyx;)Lwyx;
    .locals 13

    .line 1
    invoke-direct {p0}, Linn;->n()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p2}, Lwyx;->isEmpty()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-nez v0, :cond_e

    .line 9
    .line 10
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-nez v0, :cond_e

    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    invoke-virtual {p2, v0}, Lwyx;->get(I)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Labib;

    .line 22
    .line 23
    invoke-virtual {p1, v0}, Lwyx;->get(I)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    check-cast v2, Labib;

    .line 28
    .line 29
    iget-boolean v3, v2, Labib;->k:Z

    .line 30
    .line 31
    const-string v4, "selectBestResult"

    .line 32
    .line 33
    const-string v5, "DualStreamArbitrator.java"

    .line 34
    .line 35
    const-string v6, "com/google/android/apps/inputmethod/libs/news3/recognition/DualStreamArbitrator"

    .line 36
    .line 37
    if-eqz v3, :cond_0

    .line 38
    .line 39
    sget-object p0, Linn;->b:Lxhg;

    .line 40
    .line 41
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    check-cast p0, Lxhd;

    .line 46
    .line 47
    const/16 p1, 0x22f

    .line 48
    .line 49
    invoke-interface {p0, v6, v4, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    check-cast p0, Lxhd;

    .line 54
    .line 55
    const-string p1, "Biased stream is safety-blocked; returning unbiased result [news3]"

    .line 56
    .line 57
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    return-object p2

    .line 61
    :cond_0
    invoke-static {v1}, Linn;->o(Labib;)Z

    .line 62
    .line 63
    .line 64
    move-result v3

    .line 65
    const/4 v7, 0x1

    .line 66
    if-eqz v3, :cond_b

    .line 67
    .line 68
    invoke-static {v2}, Linn;->o(Labib;)Z

    .line 69
    .line 70
    .line 71
    move-result p1

    .line 72
    if-eqz p1, :cond_a

    .line 73
    .line 74
    iget-object p1, v2, Labib;->c:Ljava/lang/String;

    .line 75
    .line 76
    iget-object p2, v1, Labib;->c:Ljava/lang/String;

    .line 77
    .line 78
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 79
    .line 80
    .line 81
    move-result p1

    .line 82
    if-nez p1, :cond_1

    .line 83
    .line 84
    iget-object p1, p0, Linn;->l:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 85
    .line 86
    invoke-virtual {p1, v7}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 87
    .line 88
    .line 89
    :cond_1
    iget-object p1, v2, Labib;->j:Labia;

    .line 90
    .line 91
    if-nez p1, :cond_2

    .line 92
    .line 93
    sget-object p1, Labia;->a:Labia;

    .line 94
    .line 95
    :cond_2
    iget-object p1, p1, Labia;->e:Labiz;

    .line 96
    .line 97
    if-nez p1, :cond_3

    .line 98
    .line 99
    sget-object p1, Labiz;->a:Labiz;

    .line 100
    .line 101
    :cond_3
    iget-object p2, v1, Labib;->j:Labia;

    .line 102
    .line 103
    if-nez p2, :cond_4

    .line 104
    .line 105
    sget-object p2, Labia;->a:Labia;

    .line 106
    .line 107
    :cond_4
    iget-object p2, p2, Labia;->e:Labiz;

    .line 108
    .line 109
    if-nez p2, :cond_5

    .line 110
    .line 111
    sget-object p2, Labiz;->a:Labiz;

    .line 112
    .line 113
    :cond_5
    iget-object v2, p1, Labiz;->c:Ljava/lang/String;

    .line 114
    .line 115
    iget-object v3, p2, Labiz;->c:Ljava/lang/String;

    .line 116
    .line 117
    invoke-direct {p0, v2, v3}, Linn;->f(Ljava/lang/String;Ljava/lang/String;)Linl;

    .line 118
    .line 119
    .line 120
    move-result-object v2

    .line 121
    iget-object v3, p1, Labiz;->d:Ljava/lang/String;

    .line 122
    .line 123
    iget-object v4, p2, Labiz;->d:Ljava/lang/String;

    .line 124
    .line 125
    invoke-direct {p0, v3, v4}, Linn;->f(Ljava/lang/String;Ljava/lang/String;)Linl;

    .line 126
    .line 127
    .line 128
    move-result-object v3

    .line 129
    iget-object p1, p1, Labiz;->e:Ljava/lang/String;

    .line 130
    .line 131
    iget-object p2, p2, Labiz;->e:Ljava/lang/String;

    .line 132
    .line 133
    invoke-direct {p0, p1, p2}, Linn;->f(Ljava/lang/String;Ljava/lang/String;)Linl;

    .line 134
    .line 135
    .line 136
    move-result-object p1

    .line 137
    invoke-virtual {v2}, Linl;->r()Z

    .line 138
    .line 139
    .line 140
    move-result p2

    .line 141
    if-nez p2, :cond_6

    .line 142
    .line 143
    invoke-virtual {v3}, Linl;->r()Z

    .line 144
    .line 145
    .line 146
    move-result p2

    .line 147
    if-nez p2, :cond_6

    .line 148
    .line 149
    invoke-virtual {p1}, Linl;->r()Z

    .line 150
    .line 151
    .line 152
    move-result p2

    .line 153
    if-nez p2, :cond_6

    .line 154
    .line 155
    invoke-static {v1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 156
    .line 157
    .line 158
    move-result-object p2

    .line 159
    return-object p2

    .line 160
    :cond_6
    iput-boolean v7, p0, Linn;->p:Z

    .line 161
    .line 162
    iget-object p2, p0, Linn;->m:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 163
    .line 164
    invoke-virtual {p2, v7}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 165
    .line 166
    .line 167
    new-instance p2, Ljava/util/ArrayList;

    .line 168
    .line 169
    invoke-direct {p2}, Ljava/util/ArrayList;-><init>()V

    .line 170
    .line 171
    .line 172
    iget-object v4, v2, Linl;->b:Lwyx;

    .line 173
    .line 174
    invoke-interface {p2, v4}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 175
    .line 176
    .line 177
    iget-object v4, v3, Linl;->b:Lwyx;

    .line 178
    .line 179
    invoke-interface {p2, v4}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 180
    .line 181
    .line 182
    iget-object v4, p1, Linl;->b:Lwyx;

    .line 183
    .line 184
    invoke-interface {p2, v4}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 185
    .line 186
    .line 187
    invoke-direct {p0, p2}, Linn;->j(Ljava/util/List;)V

    .line 188
    .line 189
    .line 190
    iget-object p0, v2, Linl;->a:Ljava/lang/String;

    .line 191
    .line 192
    iget-object p2, v3, Linl;->a:Ljava/lang/String;

    .line 193
    .line 194
    iget-object v4, p1, Linl;->a:Ljava/lang/String;

    .line 195
    .line 196
    sget-object v5, Labiz;->a:Labiz;

    .line 197
    .line 198
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 199
    .line 200
    .line 201
    move-result-object v5

    .line 202
    invoke-virtual {v5}, Laawz;->O()V

    .line 203
    .line 204
    .line 205
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 206
    .line 207
    check-cast v6, Labiz;

    .line 208
    .line 209
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 210
    .line 211
    .line 212
    iget v8, v6, Labiz;->b:I

    .line 213
    .line 214
    or-int/2addr v8, v7

    .line 215
    iput v8, v6, Labiz;->b:I

    .line 216
    .line 217
    iput-object p0, v6, Labiz;->c:Ljava/lang/String;

    .line 218
    .line 219
    invoke-virtual {v5}, Laawz;->O()V

    .line 220
    .line 221
    .line 222
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 223
    .line 224
    check-cast v6, Labiz;

    .line 225
    .line 226
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 227
    .line 228
    .line 229
    iget v8, v6, Labiz;->b:I

    .line 230
    .line 231
    or-int/lit8 v8, v8, 0x2

    .line 232
    .line 233
    iput v8, v6, Labiz;->b:I

    .line 234
    .line 235
    iput-object p2, v6, Labiz;->d:Ljava/lang/String;

    .line 236
    .line 237
    invoke-virtual {v5}, Laawz;->O()V

    .line 238
    .line 239
    .line 240
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 241
    .line 242
    check-cast v6, Labiz;

    .line 243
    .line 244
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 245
    .line 246
    .line 247
    iget v8, v6, Labiz;->b:I

    .line 248
    .line 249
    or-int/lit8 v8, v8, 0x4

    .line 250
    .line 251
    iput v8, v6, Labiz;->b:I

    .line 252
    .line 253
    iput-object v4, v6, Labiz;->e:Ljava/lang/String;

    .line 254
    .line 255
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 256
    .line 257
    .line 258
    move-result-object v5

    .line 259
    check-cast v5, Labiz;

    .line 260
    .line 261
    new-instance v6, Ljava/lang/StringBuilder;

    .line 262
    .line 263
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 264
    .line 265
    .line 266
    invoke-virtual {v6, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 267
    .line 268
    .line 269
    invoke-virtual {v6, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 270
    .line 271
    .line 272
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 273
    .line 274
    .line 275
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 276
    .line 277
    .line 278
    move-result-object v4

    .line 279
    iget-object v6, v1, Labib;->j:Labia;

    .line 280
    .line 281
    if-nez v6, :cond_7

    .line 282
    .line 283
    sget-object v6, Labia;->a:Labia;

    .line 284
    .line 285
    :cond_7
    invoke-virtual {v6}, Laaxe;->q()Laawz;

    .line 286
    .line 287
    .line 288
    move-result-object v6

    .line 289
    invoke-virtual {v6}, Laawz;->O()V

    .line 290
    .line 291
    .line 292
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 293
    .line 294
    check-cast v8, Labia;

    .line 295
    .line 296
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 297
    .line 298
    .line 299
    iput-object v5, v8, Labia;->e:Labiz;

    .line 300
    .line 301
    iget v5, v8, Labia;->b:I

    .line 302
    .line 303
    or-int/lit8 v5, v5, 0x10

    .line 304
    .line 305
    iput v5, v8, Labia;->b:I

    .line 306
    .line 307
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 308
    .line 309
    .line 310
    move-result-object v5

    .line 311
    check-cast v5, Labia;

    .line 312
    .line 313
    new-instance v6, Ljava/util/ArrayList;

    .line 314
    .line 315
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 316
    .line 317
    .line 318
    iget-object v2, v2, Linl;->c:Lwyx;

    .line 319
    .line 320
    invoke-interface {v6, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 321
    .line 322
    .line 323
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 324
    .line 325
    .line 326
    move-result v2

    .line 327
    invoke-virtual {p0, v0, v2}, Ljava/lang/String;->codePointCount(II)I

    .line 328
    .line 329
    .line 330
    move-result p0

    .line 331
    iget-object v2, v3, Linl;->c:Lwyx;

    .line 332
    .line 333
    move v3, v0

    .line 334
    :goto_0
    move-object v8, v2

    .line 335
    check-cast v8, Lxed;

    .line 336
    .line 337
    iget v8, v8, Lxed;->d:I

    .line 338
    .line 339
    if-ge v3, v8, :cond_8

    .line 340
    .line 341
    invoke-interface {v2, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 342
    .line 343
    .line 344
    move-result-object v8

    .line 345
    check-cast v8, Labhz;

    .line 346
    .line 347
    invoke-virtual {v8}, Laaxe;->q()Laawz;

    .line 348
    .line 349
    .line 350
    move-result-object v9

    .line 351
    iget v10, v8, Labhz;->c:I

    .line 352
    .line 353
    add-int/2addr v10, p0

    .line 354
    invoke-virtual {v9}, Laawz;->O()V

    .line 355
    .line 356
    .line 357
    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 358
    .line 359
    check-cast v11, Labhz;

    .line 360
    .line 361
    iget v12, v11, Labhz;->b:I

    .line 362
    .line 363
    or-int/2addr v12, v7

    .line 364
    iput v12, v11, Labhz;->b:I

    .line 365
    .line 366
    iput v10, v11, Labhz;->c:I

    .line 367
    .line 368
    iget v8, v8, Labhz;->d:I

    .line 369
    .line 370
    add-int/2addr v8, p0

    .line 371
    invoke-virtual {v9}, Laawz;->O()V

    .line 372
    .line 373
    .line 374
    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 375
    .line 376
    check-cast v10, Labhz;

    .line 377
    .line 378
    iget v11, v10, Labhz;->b:I

    .line 379
    .line 380
    or-int/lit8 v11, v11, 0x2

    .line 381
    .line 382
    iput v11, v10, Labhz;->b:I

    .line 383
    .line 384
    iput v8, v10, Labhz;->d:I

    .line 385
    .line 386
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 387
    .line 388
    .line 389
    move-result-object v8

    .line 390
    check-cast v8, Labhz;

    .line 391
    .line 392
    invoke-interface {v6, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 393
    .line 394
    .line 395
    add-int/lit8 v3, v3, 0x1

    .line 396
    .line 397
    goto :goto_0

    .line 398
    :cond_8
    invoke-virtual {p2}, Ljava/lang/String;->length()I

    .line 399
    .line 400
    .line 401
    move-result v2

    .line 402
    invoke-virtual {p2, v0, v2}, Ljava/lang/String;->codePointCount(II)I

    .line 403
    .line 404
    .line 405
    move-result p2

    .line 406
    add-int/2addr p0, p2

    .line 407
    iget-object p1, p1, Linl;->c:Lwyx;

    .line 408
    .line 409
    :goto_1
    move-object p2, p1

    .line 410
    check-cast p2, Lxed;

    .line 411
    .line 412
    iget p2, p2, Lxed;->d:I

    .line 413
    .line 414
    if-ge v0, p2, :cond_9

    .line 415
    .line 416
    invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 417
    .line 418
    .line 419
    move-result-object p2

    .line 420
    check-cast p2, Labhz;

    .line 421
    .line 422
    invoke-virtual {p2}, Laaxe;->q()Laawz;

    .line 423
    .line 424
    .line 425
    move-result-object v2

    .line 426
    iget v3, p2, Labhz;->c:I

    .line 427
    .line 428
    add-int/2addr v3, p0

    .line 429
    invoke-virtual {v2}, Laawz;->O()V

    .line 430
    .line 431
    .line 432
    iget-object v8, v2, Laawz;->b:Laaxe;

    .line 433
    .line 434
    check-cast v8, Labhz;

    .line 435
    .line 436
    iget v9, v8, Labhz;->b:I

    .line 437
    .line 438
    or-int/2addr v9, v7

    .line 439
    iput v9, v8, Labhz;->b:I

    .line 440
    .line 441
    iput v3, v8, Labhz;->c:I

    .line 442
    .line 443
    iget p2, p2, Labhz;->d:I

    .line 444
    .line 445
    add-int/2addr p2, p0

    .line 446
    invoke-virtual {v2}, Laawz;->O()V

    .line 447
    .line 448
    .line 449
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 450
    .line 451
    check-cast v3, Labhz;

    .line 452
    .line 453
    iget v8, v3, Labhz;->b:I

    .line 454
    .line 455
    or-int/lit8 v8, v8, 0x2

    .line 456
    .line 457
    iput v8, v3, Labhz;->b:I

    .line 458
    .line 459
    iput p2, v3, Labhz;->d:I

    .line 460
    .line 461
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 462
    .line 463
    .line 464
    move-result-object p2

    .line 465
    check-cast p2, Labhz;

    .line 466
    .line 467
    invoke-interface {v6, p2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 468
    .line 469
    .line 470
    add-int/lit8 v0, v0, 0x1

    .line 471
    .line 472
    goto :goto_1

    .line 473
    :cond_9
    invoke-virtual {v1}, Laaxe;->q()Laawz;

    .line 474
    .line 475
    .line 476
    move-result-object p0

    .line 477
    invoke-virtual {p0}, Laawz;->O()V

    .line 478
    .line 479
    .line 480
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 481
    .line 482
    check-cast p1, Labib;

    .line 483
    .line 484
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 485
    .line 486
    .line 487
    iget p2, p1, Labib;->b:I

    .line 488
    .line 489
    or-int/2addr p2, v7

    .line 490
    iput p2, p1, Labib;->b:I

    .line 491
    .line 492
    iput-object v4, p1, Labib;->c:Ljava/lang/String;

    .line 493
    .line 494
    invoke-virtual {p0}, Laawz;->O()V

    .line 495
    .line 496
    .line 497
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 498
    .line 499
    check-cast p1, Labib;

    .line 500
    .line 501
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 502
    .line 503
    .line 504
    iput-object v5, p1, Labib;->j:Labia;

    .line 505
    .line 506
    iget p2, p1, Labib;->b:I

    .line 507
    .line 508
    or-int/lit8 p2, p2, 0x40

    .line 509
    .line 510
    iput p2, p1, Labib;->b:I

    .line 511
    .line 512
    invoke-virtual {p0, v6}, Laawz;->cM(Ljava/lang/Iterable;)V

    .line 513
    .line 514
    .line 515
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 516
    .line 517
    .line 518
    move-result-object p0

    .line 519
    check-cast p0, Labib;

    .line 520
    .line 521
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 522
    .line 523
    .line 524
    move-result-object p2

    .line 525
    return-object p2

    .line 526
    :cond_a
    sget-object p0, Linn;->b:Lxhg;

    .line 527
    .line 528
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 529
    .line 530
    .line 531
    move-result-object p0

    .line 532
    check-cast p0, Lxhd;

    .line 533
    .line 534
    const/16 p1, 0x23d

    .line 535
    .line 536
    invoke-interface {p0, v6, v4, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 537
    .line 538
    .line 539
    move-result-object p0

    .line 540
    check-cast p0, Lxhd;

    .line 541
    .line 542
    const-string p1, "Biased stream missing cursor-awareness; returning unbiased [news3]"

    .line 543
    .line 544
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 545
    .line 546
    .line 547
    return-object p2

    .line 548
    :cond_b
    invoke-static {p1}, Linn;->i(Ljava/util/List;)Ljava/lang/String;

    .line 549
    .line 550
    .line 551
    move-result-object p1

    .line 552
    invoke-static {p2}, Linn;->i(Ljava/util/List;)Ljava/lang/String;

    .line 553
    .line 554
    .line 555
    move-result-object v1

    .line 556
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 557
    .line 558
    .line 559
    move-result v2

    .line 560
    if-nez v2, :cond_d

    .line 561
    .line 562
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 563
    .line 564
    .line 565
    move-result v2

    .line 566
    if-nez v2, :cond_d

    .line 567
    .line 568
    invoke-virtual {p2}, Lwyx;->isEmpty()Z

    .line 569
    .line 570
    .line 571
    move-result v2

    .line 572
    if-nez v2, :cond_d

    .line 573
    .line 574
    iput-boolean v7, p0, Linn;->p:Z

    .line 575
    .line 576
    invoke-virtual {p1, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 577
    .line 578
    .line 579
    move-result v2

    .line 580
    if-nez v2, :cond_c

    .line 581
    .line 582
    iget-object v2, p0, Linn;->l:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 583
    .line 584
    invoke-virtual {v2, v7}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 585
    .line 586
    .line 587
    :cond_c
    invoke-direct {p0, p1, v1}, Linn;->f(Ljava/lang/String;Ljava/lang/String;)Linl;

    .line 588
    .line 589
    .line 590
    move-result-object p1

    .line 591
    invoke-virtual {p1}, Linl;->r()Z

    .line 592
    .line 593
    .line 594
    move-result v1

    .line 595
    if-eqz v1, :cond_e

    .line 596
    .line 597
    iget-object v1, p0, Linn;->m:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 598
    .line 599
    invoke-virtual {v1, v7}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 600
    .line 601
    .line 602
    iget-object v1, p1, Linl;->b:Lwyx;

    .line 603
    .line 604
    invoke-direct {p0, v1}, Linn;->j(Ljava/util/List;)V

    .line 605
    .line 606
    .line 607
    invoke-virtual {p2, v0}, Lwyx;->get(I)Ljava/lang/Object;

    .line 608
    .line 609
    .line 610
    move-result-object p0

    .line 611
    check-cast p0, Labib;

    .line 612
    .line 613
    invoke-virtual {p0}, Laaxe;->q()Laawz;

    .line 614
    .line 615
    .line 616
    move-result-object p0

    .line 617
    iget-object p2, p1, Linl;->a:Ljava/lang/String;

    .line 618
    .line 619
    invoke-virtual {p0}, Laawz;->O()V

    .line 620
    .line 621
    .line 622
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 623
    .line 624
    check-cast v0, Labib;

    .line 625
    .line 626
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 627
    .line 628
    .line 629
    iget v1, v0, Labib;->b:I

    .line 630
    .line 631
    or-int/2addr v1, v7

    .line 632
    iput v1, v0, Labib;->b:I

    .line 633
    .line 634
    iput-object p2, v0, Labib;->c:Ljava/lang/String;

    .line 635
    .line 636
    iget-object p1, p1, Linl;->c:Lwyx;

    .line 637
    .line 638
    invoke-virtual {p0, p1}, Laawz;->cM(Ljava/lang/Iterable;)V

    .line 639
    .line 640
    .line 641
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 642
    .line 643
    .line 644
    move-result-object p0

    .line 645
    check-cast p0, Labib;

    .line 646
    .line 647
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 648
    .line 649
    .line 650
    move-result-object p2

    .line 651
    goto :goto_2

    .line 652
    :cond_d
    sget-object p0, Linn;->b:Lxhg;

    .line 653
    .line 654
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 655
    .line 656
    .line 657
    move-result-object p0

    .line 658
    check-cast p0, Lxhd;

    .line 659
    .line 660
    const-string p1, "arbitrateLegacySpans"

    .line 661
    .line 662
    const/16 v0, 0x201

    .line 663
    .line 664
    invoke-interface {p0, v6, p1, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 665
    .line 666
    .line 667
    move-result-object p0

    .line 668
    check-cast p0, Lxhd;

    .line 669
    .line 670
    const-string p1, "Selected Unbiased result due to empty text/spans [news3]"

    .line 671
    .line 672
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 673
    .line 674
    .line 675
    :cond_e
    :goto_2
    return-object p2
.end method

.method private static i(Ljava/util/List;)Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    check-cast v1, Labib;

    .line 21
    .line 22
    iget-object v1, v1, Labib;->c:Ljava/lang/String;

    .line 23
    .line 24
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    invoke-virtual {p0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    return-object p0
.end method

.method private final j(Ljava/util/List;)V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput v0, p0, Linn;->n:I

    .line 3
    .line 4
    iput v0, p0, Linn;->o:I

    .line 5
    .line 6
    sget-object v0, Linh;->c:Lomh;

    .line 7
    .line 8
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Ljava/lang/Boolean;

    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_2

    .line 19
    .line 20
    iget-object v0, p0, Linn;->c:Landroid/content/Context;

    .line 21
    .line 22
    if-eqz v0, :cond_2

    .line 23
    .line 24
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-nez v0, :cond_2

    .line 29
    .line 30
    invoke-direct {p0}, Linn;->g()Lioa;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    invoke-virtual {v0}, Lioa;->d()Z

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    if-nez v1, :cond_2

    .line 39
    .line 40
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 45
    .line 46
    .line 47
    move-result v1

    .line 48
    if-eqz v1, :cond_2

    .line 49
    .line 50
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    check-cast v1, Ljava/lang/String;

    .line 55
    .line 56
    iget-object v2, v0, Lioa;->a:Lwze;

    .line 57
    .line 58
    invoke-static {v1}, Lioa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    invoke-virtual {v2, v1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v1

    .line 66
    check-cast v1, Ljava/lang/String;

    .line 67
    .line 68
    const-string v2, "PROPER_NOUN"

    .line 69
    .line 70
    invoke-virtual {v2, v1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 71
    .line 72
    .line 73
    move-result v2

    .line 74
    if-nez v2, :cond_0

    .line 75
    .line 76
    const-string v2, "USER_ADDED"

    .line 77
    .line 78
    invoke-virtual {v2, v1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 79
    .line 80
    .line 81
    move-result v2

    .line 82
    if-nez v2, :cond_0

    .line 83
    .line 84
    const-string v2, "CONTACT"

    .line 85
    .line 86
    invoke-virtual {v2, v1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 87
    .line 88
    .line 89
    move-result v1

    .line 90
    if-eqz v1, :cond_1

    .line 91
    .line 92
    iget v1, p0, Linn;->o:I

    .line 93
    .line 94
    add-int/lit8 v1, v1, 0x1

    .line 95
    .line 96
    iput v1, p0, Linn;->o:I

    .line 97
    .line 98
    goto :goto_1

    .line 99
    :cond_0
    iget v1, p0, Linn;->n:I

    .line 100
    .line 101
    add-int/lit8 v1, v1, 0x1

    .line 102
    .line 103
    iput v1, p0, Linn;->n:I

    .line 104
    .line 105
    :cond_1
    :goto_1
    goto :goto_0

    .line 106
    :cond_2
    return-void
.end method

.method private final declared-synchronized k(Lwyx;Z)V
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Linn;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 3
    .line 4
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    sget-object v0, Linn;->b:Lxhg;

    .line 11
    .line 12
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Lxhd;

    .line 17
    .line 18
    const-string v1, "com/google/android/apps/inputmethod/libs/news3/recognition/DualStreamArbitrator"

    .line 19
    .line 20
    const-string v2, "deliverResults"

    .line 21
    .line 22
    const-string v3, "DualStreamArbitrator.java"

    .line 23
    .line 24
    const/16 v4, 0x27c

    .line 25
    .line 26
    invoke-interface {v0, v1, v2, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Lxhd;

    .line 31
    .line 32
    invoke-virtual {p1}, Lwyx;->size()I

    .line 33
    .line 34
    .line 35
    move-result v1

    .line 36
    const-string v2, "deliverResults: isFinished=%s, spansCount=%d [news3]"

    .line 37
    .line 38
    invoke-interface {v0, v2, p2, v1}, Lxhd;->K(Ljava/lang/String;ZI)V

    .line 39
    .line 40
    .line 41
    iget-object v0, p0, Linn;->a:Lino;

    .line 42
    .line 43
    invoke-interface {v0, p1}, Lino;->i(Lwyx;)V

    .line 44
    .line 45
    .line 46
    if-eqz p2, :cond_0

    .line 47
    .line 48
    invoke-direct {p0}, Linn;->l()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 49
    .line 50
    .line 51
    monitor-exit p0

    .line 52
    goto :goto_0

    .line 53
    :cond_0
    monitor-exit p0

    .line 54
    :goto_0
    return-void

    .line 55
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 56
    throw p1

    .line 57
    :catchall_0
    move-exception p1

    .line 58
    goto :goto_1
.end method

.method private final l()V
    .locals 6

    .line 1
    iget-object v0, p0, Linn;->a:Lino;

    .line 2
    .line 3
    invoke-interface {v0}, Lino;->g()V

    .line 4
    .line 5
    .line 6
    iget-boolean v0, p0, Linn;->p:Z

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    if-eqz v0, :cond_3

    .line 10
    .line 11
    iget-object v0, p0, Linn;->d:Lqhw;

    .line 12
    .line 13
    sget-object v2, Lfkv;->O:Lfkv;

    .line 14
    .line 15
    new-array v3, v1, [Ljava/lang/Object;

    .line 16
    .line 17
    invoke-interface {v0, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    iget-object v2, p0, Linn;->l:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 21
    .line 22
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    if-eqz v2, :cond_0

    .line 27
    .line 28
    sget-object v2, Lfkv;->I:Lfkv;

    .line 29
    .line 30
    new-array v3, v1, [Ljava/lang/Object;

    .line 31
    .line 32
    invoke-interface {v0, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    :cond_0
    iget-object v2, p0, Linn;->m:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 36
    .line 37
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 38
    .line 39
    .line 40
    move-result v2

    .line 41
    if-eqz v2, :cond_1

    .line 42
    .line 43
    sget-object v2, Lfkv;->J:Lfkv;

    .line 44
    .line 45
    new-array v3, v1, [Ljava/lang/Object;

    .line 46
    .line 47
    invoke-interface {v0, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    :cond_1
    iget v2, p0, Linn;->n:I

    .line 51
    .line 52
    const/4 v3, 0x1

    .line 53
    if-lez v2, :cond_2

    .line 54
    .line 55
    sget-object v4, Lfkv;->K:Lfkv;

    .line 56
    .line 57
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 58
    .line 59
    .line 60
    move-result-object v2

    .line 61
    new-array v5, v3, [Ljava/lang/Object;

    .line 62
    .line 63
    aput-object v2, v5, v1

    .line 64
    .line 65
    invoke-interface {v0, v4, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 66
    .line 67
    .line 68
    :cond_2
    iget v2, p0, Linn;->o:I

    .line 69
    .line 70
    if-lez v2, :cond_3

    .line 71
    .line 72
    sget-object v4, Lfkv;->L:Lfkv;

    .line 73
    .line 74
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    new-array v3, v3, [Ljava/lang/Object;

    .line 79
    .line 80
    aput-object v2, v3, v1

    .line 81
    .line 82
    invoke-interface {v0, v4, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 83
    .line 84
    .line 85
    :cond_3
    iget-object v0, p0, Linn;->l:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 86
    .line 87
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 88
    .line 89
    .line 90
    iget-object v0, p0, Linn;->m:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 91
    .line 92
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 93
    .line 94
    .line 95
    invoke-direct {p0}, Linn;->n()V

    .line 96
    .line 97
    .line 98
    invoke-virtual {p0}, Linn;->close()V

    .line 99
    .line 100
    .line 101
    return-void
.end method

.method private final declared-synchronized m()V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Linn;->j:Lwyx;

    .line 3
    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    iget-object v1, p0, Linn;->k:Lwyx;

    .line 7
    .line 8
    if-eqz v1, :cond_1

    .line 9
    .line 10
    invoke-direct {p0, v0, v1}, Linn;->h(Lwyx;Lwyx;)Lwyx;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iget-object v1, p0, Linn;->j:Lwyx;

    .line 15
    .line 16
    invoke-static {v1}, Linn;->p(Lwyx;)Z

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-eqz v1, :cond_0

    .line 21
    .line 22
    iget-object v0, p0, Linn;->j:Lwyx;

    .line 23
    .line 24
    :cond_0
    const/4 v1, 0x0

    .line 25
    invoke-direct {p0, v0, v1}, Linn;->k(Lwyx;Z)V

    .line 26
    .line 27
    .line 28
    const/4 v0, 0x0

    .line 29
    iput-object v0, p0, Linn;->j:Lwyx;

    .line 30
    .line 31
    iput-object v0, p0, Linn;->k:Lwyx;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 32
    .line 33
    :cond_1
    monitor-exit p0

    .line 34
    return-void

    .line 35
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 36
    throw v0

    .line 37
    :catchall_0
    move-exception v0

    .line 38
    goto :goto_0
.end method

.method private final n()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput v0, p0, Linn;->n:I

    .line 3
    .line 4
    iput v0, p0, Linn;->o:I

    .line 5
    .line 6
    iput-boolean v0, p0, Linn;->p:Z

    .line 7
    .line 8
    return-void
.end method

.method private static o(Labib;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Labib;->j:Labia;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    sget-object p0, Labia;->a:Labia;

    .line 6
    .line 7
    :cond_0
    iget p0, p0, Labia;->b:I

    .line 8
    .line 9
    and-int/lit8 p0, p0, 0x10

    .line 10
    .line 11
    if-eqz p0, :cond_1

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_1
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method

.method private static p(Lwyx;)Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const-string v0, ""

    .line 8
    .line 9
    invoke-static {p0, v0}, Lipb;->a(Lwyx;Ljava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-static {}, Liox;->c()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    sget-object v0, Liox;->a:Lomh;

    .line 20
    .line 21
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    check-cast v0, Ljava/lang/Boolean;

    .line 26
    .line 27
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    if-eqz v0, :cond_0

    .line 32
    .line 33
    sget-object v0, Liow;->a:Lxhg;

    .line 34
    .line 35
    invoke-static {p0}, Liou;->a(Ljava/lang/String;)Z

    .line 36
    .line 37
    .line 38
    move-result p0

    .line 39
    if-eqz p0, :cond_0

    .line 40
    .line 41
    const/4 p0, 0x1

    .line 42
    goto :goto_0

    .line 43
    :cond_0
    const/4 p0, 0x0

    .line 44
    :goto_0
    return p0
.end method


# virtual methods
.method public final declared-synchronized a(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Linn;->b:Lxhg;

    .line 3
    .line 4
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    const-string v1, "Recognition stream encountered error [news3]"

    .line 9
    .line 10
    const-string v2, "com/google/android/apps/inputmethod/libs/news3/recognition/DualStreamArbitrator"

    .line 11
    .line 12
    const-string v3, "onError"

    .line 13
    .line 14
    const-string v5, "DualStreamArbitrator.java"

    .line 15
    .line 16
    const/16 v4, 0x2dc

    .line 17
    .line 18
    move-object v6, p1

    .line 19
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 20
    .line 21
    .line 22
    iget-object p1, p0, Linn;->a:Lino;

    .line 23
    .line 24
    invoke-interface {p1, v6}, Lino;->d(Ljava/lang/Throwable;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {p0}, Linn;->close()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 28
    .line 29
    .line 30
    monitor-exit p0

    .line 31
    return-void

    .line 32
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 33
    throw p1

    .line 34
    :catchall_0
    move-exception v0

    .line 35
    move-object p1, v0

    .line 36
    goto :goto_0
.end method

.method public final declared-synchronized b(ZLwyx;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Linn;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 3
    .line 4
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    if-nez p1, :cond_0

    .line 11
    .line 12
    iget-object p1, p0, Linn;->a:Lino;

    .line 13
    .line 14
    invoke-interface {p1, p2}, Lino;->f(Lwyx;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    .line 16
    .line 17
    monitor-exit p0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    monitor-exit p0

    .line 20
    :goto_0
    return-void

    .line 21
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 22
    throw p1

    .line 23
    :catchall_0
    move-exception p1

    .line 24
    goto :goto_1
.end method

.method public final declared-synchronized c(Z)V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    const/4 v0, 0x1

    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    :try_start_0
    iget-object p1, p0, Linn;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 6
    .line 7
    invoke-virtual {p1, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    iget-object p1, p0, Linn;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 12
    .line 13
    invoke-virtual {p1, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 14
    .line 15
    .line 16
    :goto_0
    iget-object p1, p0, Linn;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 17
    .line 18
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 19
    .line 20
    .line 21
    move-result p1

    .line 22
    if-eqz p1, :cond_5

    .line 23
    .line 24
    iget-object p1, p0, Linn;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 25
    .line 26
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 27
    .line 28
    .line 29
    move-result p1

    .line 30
    if-eqz p1, :cond_5

    .line 31
    .line 32
    iget-object p1, p0, Linn;->j:Lwyx;

    .line 33
    .line 34
    if-nez p1, :cond_2

    .line 35
    .line 36
    iget-object p1, p0, Linn;->k:Lwyx;

    .line 37
    .line 38
    if-eqz p1, :cond_1

    .line 39
    .line 40
    sget-object p1, Lxed;->a:Lwyx;

    .line 41
    .line 42
    goto :goto_1

    .line 43
    :cond_1
    invoke-direct {p0}, Linn;->l()V

    .line 44
    .line 45
    .line 46
    goto :goto_2

    .line 47
    :cond_2
    :goto_1
    iget-object v1, p0, Linn;->k:Lwyx;

    .line 48
    .line 49
    if-nez v1, :cond_3

    .line 50
    .line 51
    sget-object v1, Lxed;->a:Lwyx;

    .line 52
    .line 53
    :cond_3
    invoke-direct {p0, p1, v1}, Linn;->h(Lwyx;Lwyx;)Lwyx;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    invoke-static {p1}, Linn;->p(Lwyx;)Z

    .line 58
    .line 59
    .line 60
    move-result v2

    .line 61
    if-eq v0, v2, :cond_4

    .line 62
    .line 63
    move-object p1, v1

    .line 64
    :cond_4
    invoke-direct {p0, p1, v0}, Linn;->k(Lwyx;Z)V

    .line 65
    .line 66
    .line 67
    const/4 p1, 0x0

    .line 68
    iput-object p1, p0, Linn;->j:Lwyx;

    .line 69
    .line 70
    iput-object p1, p0, Linn;->k:Lwyx;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 71
    .line 72
    monitor-exit p0

    .line 73
    goto :goto_3

    .line 74
    :cond_5
    :goto_2
    monitor-exit p0

    .line 75
    :goto_3
    return-void

    .line 76
    :goto_4
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 77
    throw p1

    .line 78
    :catchall_0
    move-exception p1

    .line 79
    goto :goto_4
.end method

.method public final declared-synchronized close()V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Linn;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 3
    .line 4
    const/4 v1, 0x1

    .line 5
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 6
    .line 7
    .line 8
    monitor-exit p0

    .line 9
    return-void

    .line 10
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 11
    throw v0

    .line 12
    :catchall_0
    move-exception v0

    .line 13
    goto :goto_0
.end method

.method public final declared-synchronized d()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Linn;->a:Lino;

    .line 3
    .line 4
    invoke-interface {v0}, Lino;->h()V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0}, Linn;->close()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    .line 9
    .line 10
    monitor-exit p0

    .line 11
    return-void

    .line 12
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 13
    throw v0

    .line 14
    :catchall_0
    move-exception v0

    .line 15
    goto :goto_0
.end method

.method public final declared-synchronized e(ZLwyx;)V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Linn;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 3
    .line 4
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 5
    .line 6
    .line 7
    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    monitor-exit p0

    .line 11
    goto :goto_1

    .line 12
    :cond_0
    :try_start_1
    iget-object v0, p0, Linn;->f:Ltli;

    .line 13
    .line 14
    invoke-virtual {v0}, Ltli;->f()Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    if-eqz v1, :cond_1

    .line 19
    .line 20
    const/4 v1, 0x1

    .line 21
    shl-int/2addr v1, p1

    .line 22
    const/4 v2, -0x1

    .line 23
    invoke-virtual {v0, p2, v2, v1}, Ltli;->h(Ljava/util/List;II)V

    .line 24
    .line 25
    .line 26
    :cond_1
    if-eqz p1, :cond_2

    .line 27
    .line 28
    iput-object p2, p0, Linn;->j:Lwyx;

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_2
    iput-object p2, p0, Linn;->k:Lwyx;

    .line 32
    .line 33
    :goto_0
    invoke-direct {p0}, Linn;->m()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 34
    .line 35
    .line 36
    monitor-exit p0

    .line 37
    :goto_1
    return-void

    .line 38
    :goto_2
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 39
    throw p1

    .line 40
    :catchall_0
    move-exception p1

    .line 41
    goto :goto_2
.end method
