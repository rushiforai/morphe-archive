.class public final Lnjr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lobz;


# static fields
.field public static final a:Lxin;

.field public static final b:Lnjr;


# instance fields
.field public final c:Ljava/lang/ref/ReferenceQueue;

.field public final d:Lj$/util/concurrent/ConcurrentHashMap;

.field final e:Ljava/lang/Thread;

.field public volatile f:Ljava/util/concurrent/CountDownLatch;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "AutoCloseableTracker"

    .line 2
    .line 3
    invoke-static {v0}, Lxin;->i(Ljava/lang/String;)Lxin;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnjr;->a:Lxin;

    .line 8
    .line 9
    new-instance v0, Lnjr;

    .line 10
    .line 11
    invoke-direct {v0}, Lnjr;-><init>()V

    .line 12
    .line 13
    .line 14
    sput-object v0, Lnjr;->b:Lnjr;

    .line 15
    .line 16
    return-void
.end method

.method private constructor <init>()V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/lang/ref/ReferenceQueue;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/lang/ref/ReferenceQueue;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lnjr;->c:Ljava/lang/ref/ReferenceQueue;

    .line 10
    .line 11
    new-instance v0, Lj$/util/concurrent/ConcurrentHashMap;

    .line 12
    .line 13
    invoke-direct {v0}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lnjr;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 17
    .line 18
    new-instance v0, Ljava/lang/Thread;

    .line 19
    .line 20
    new-instance v1, Lnbe;

    .line 21
    .line 22
    const/4 v2, 0x3

    .line 23
    invoke-direct {v1, p0, v2}, Lnbe;-><init>(Ljava/lang/Object;I)V

    .line 24
    .line 25
    .line 26
    invoke-direct {v0, v1}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;)V

    .line 27
    .line 28
    .line 29
    iput-object v0, p0, Lnjr;->e:Ljava/lang/Thread;

    .line 30
    .line 31
    const-string v1, "AutoCloseableTracker"

    .line 32
    .line 33
    invoke-virtual {v0, v1}, Ljava/lang/Thread;->setName(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    const/4 v1, 0x1

    .line 37
    invoke-virtual {v0, v1}, Ljava/lang/Thread;->setDaemon(Z)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {v0}, Ljava/lang/Thread;->start()V

    .line 41
    .line 42
    .line 43
    sget-object v0, Lobw;->b:Lobw;

    .line 44
    .line 45
    invoke-virtual {v0, p0}, Lobw;->a(Lobz;)V

    .line 46
    .line 47
    .line 48
    return-void
.end method


# virtual methods
.method public final dump(Landroid/util/Printer;Z)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    new-instance v2, Ljava/util/ArrayList;

    .line 6
    .line 7
    iget-object v3, v0, Lnjr;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 8
    .line 9
    invoke-virtual {v3}, Lj$/util/concurrent/ConcurrentHashMap;->entrySet()Ljava/util/Set;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    invoke-direct {v2, v3}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 14
    .line 15
    .line 16
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 17
    .line 18
    .line 19
    move-result v3

    .line 20
    new-instance v4, Ljava/lang/StringBuilder;

    .line 21
    .line 22
    const-string v5, "trackingObjects size: "

    .line 23
    .line 24
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 28
    .line 29
    .line 30
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    invoke-interface {v1, v3}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    iget-object v0, v0, Lnjr;->e:Ljava/lang/Thread;

    .line 38
    .line 39
    invoke-virtual {v0}, Ljava/lang/Thread;->isAlive()Z

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    new-instance v3, Ljava/lang/StringBuilder;

    .line 44
    .line 45
    const-string v4, "cleanerThreadAlive: "

    .line 46
    .line 47
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    invoke-interface {v1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    if-nez v0, :cond_b

    .line 65
    .line 66
    new-instance v0, Ljava/util/HashMap;

    .line 67
    .line 68
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 69
    .line 70
    .line 71
    new-instance v3, Ljava/util/HashMap;

    .line 72
    .line 73
    invoke-direct {v3}, Ljava/util/HashMap;-><init>()V

    .line 74
    .line 75
    .line 76
    new-instance v4, Ljava/util/ArrayList;

    .line 77
    .line 78
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 79
    .line 80
    .line 81
    move-result v5

    .line 82
    invoke-direct {v4, v5}, Ljava/util/ArrayList;-><init>(I)V

    .line 83
    .line 84
    .line 85
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 86
    .line 87
    .line 88
    move-result v5

    .line 89
    const/4 v7, 0x0

    .line 90
    :goto_0
    const/4 v8, 0x6

    .line 91
    const/4 v9, 0x1

    .line 92
    if-ge v7, v5, :cond_6

    .line 93
    .line 94
    invoke-interface {v2, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v10

    .line 98
    check-cast v10, Ljava/util/Map$Entry;

    .line 99
    .line 100
    invoke-interface {v10}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v11

    .line 104
    check-cast v11, Ljava/lang/ref/PhantomReference;

    .line 105
    .line 106
    invoke-interface {v10}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object v10

    .line 110
    check-cast v10, Lnjt;

    .line 111
    .line 112
    iget-object v12, v10, Lnjt;->b:Ljava/lang/String;

    .line 113
    .line 114
    if-nez v12, :cond_0

    .line 115
    .line 116
    invoke-virtual {v11}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 117
    .line 118
    .line 119
    move-result-object v12

    .line 120
    invoke-virtual {v12}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 121
    .line 122
    .line 123
    move-result-object v12

    .line 124
    :cond_0
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 125
    .line 126
    .line 127
    move-result-object v13

    .line 128
    new-instance v14, Lhch;

    .line 129
    .line 130
    invoke-direct {v14, v8}, Lhch;-><init>(I)V

    .line 131
    .line 132
    .line 133
    invoke-static {v0, v12, v13, v14}, Lj$/util/Map$-EL;->merge(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;Ljava/util/function/BiFunction;)Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    invoke-virtual {v10}, Lnjt;->getStackTrace()[Ljava/lang/StackTraceElement;

    .line 137
    .line 138
    .line 139
    move-result-object v8

    .line 140
    array-length v12, v8

    .line 141
    const/4 v13, 0x0

    .line 142
    :goto_1
    if-ge v13, v12, :cond_2

    .line 143
    .line 144
    aget-object v14, v8, v13

    .line 145
    .line 146
    invoke-virtual {v14}, Ljava/lang/StackTraceElement;->getClassName()Ljava/lang/String;

    .line 147
    .line 148
    .line 149
    move-result-object v15

    .line 150
    const/16 p0, 0x0

    .line 151
    .line 152
    const-string v6, "com.google.android.libraries.inputmethod.closeable."

    .line 153
    .line 154
    invoke-virtual {v15, v6}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 155
    .line 156
    .line 157
    move-result v6

    .line 158
    if-eqz v6, :cond_1

    .line 159
    .line 160
    const-string v6, "Test"

    .line 161
    .line 162
    invoke-virtual {v15, v6}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 163
    .line 164
    .line 165
    move-result v6

    .line 166
    if-nez v6, :cond_1

    .line 167
    .line 168
    add-int/lit8 v13, v13, 0x1

    .line 169
    .line 170
    goto :goto_1

    .line 171
    :cond_1
    invoke-virtual {v14}, Ljava/lang/StackTraceElement;->toString()Ljava/lang/String;

    .line 172
    .line 173
    .line 174
    move-result-object v6

    .line 175
    goto :goto_2

    .line 176
    :cond_2
    const/16 p0, 0x0

    .line 177
    .line 178
    invoke-virtual {v10}, Lnjt;->getStackTrace()[Ljava/lang/StackTraceElement;

    .line 179
    .line 180
    .line 181
    move-result-object v6

    .line 182
    array-length v8, v6

    .line 183
    if-lez v8, :cond_3

    .line 184
    .line 185
    aget-object v6, v6, p0

    .line 186
    .line 187
    invoke-virtual {v6}, Ljava/lang/StackTraceElement;->toString()Ljava/lang/String;

    .line 188
    .line 189
    .line 190
    move-result-object v6

    .line 191
    goto :goto_2

    .line 192
    :cond_3
    const-string v6, "unknown"

    .line 193
    .line 194
    :goto_2
    instance-of v8, v11, Lnjp;

    .line 195
    .line 196
    if-eqz v8, :cond_4

    .line 197
    .line 198
    move-object v8, v11

    .line 199
    check-cast v8, Lnjp;

    .line 200
    .line 201
    invoke-virtual {v8}, Lnjp;->c()Z

    .line 202
    .line 203
    .line 204
    move-result v8

    .line 205
    if-nez v8, :cond_4

    .line 206
    .line 207
    move/from16 v8, p0

    .line 208
    .line 209
    goto :goto_3

    .line 210
    :cond_4
    move v8, v9

    .line 211
    :goto_3
    new-instance v12, Lmrx;

    .line 212
    .line 213
    const/4 v13, 0x7

    .line 214
    invoke-direct {v12, v13}, Lmrx;-><init>(I)V

    .line 215
    .line 216
    .line 217
    invoke-static {v3, v6, v12}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 218
    .line 219
    .line 220
    move-result-object v12

    .line 221
    check-cast v12, [I

    .line 222
    .line 223
    aget v13, v12, p0

    .line 224
    .line 225
    add-int/2addr v13, v9

    .line 226
    aput v13, v12, p0

    .line 227
    .line 228
    if-eqz v8, :cond_5

    .line 229
    .line 230
    aget v13, v12, v9

    .line 231
    .line 232
    add-int/2addr v13, v9

    .line 233
    aput v13, v12, v9

    .line 234
    .line 235
    :cond_5
    new-instance v9, Lnjq;

    .line 236
    .line 237
    invoke-direct {v9, v11, v10, v6, v8}, Lnjq;-><init>(Ljava/lang/ref/PhantomReference;Lnjt;Ljava/lang/String;Z)V

    .line 238
    .line 239
    .line 240
    invoke-interface {v4, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 241
    .line 242
    .line 243
    add-int/lit8 v7, v7, 0x1

    .line 244
    .line 245
    goto/16 :goto_0

    .line 246
    .line 247
    :cond_6
    const/16 p0, 0x0

    .line 248
    .line 249
    new-instance v2, Ljava/util/ArrayList;

    .line 250
    .line 251
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 252
    .line 253
    .line 254
    move-result-object v0

    .line 255
    invoke-direct {v2, v0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 256
    .line 257
    .line 258
    new-instance v0, Lgbz;

    .line 259
    .line 260
    const/16 v5, 0x8

    .line 261
    .line 262
    invoke-direct {v0, v5}, Lgbz;-><init>(I)V

    .line 263
    .line 264
    .line 265
    invoke-static {v0}, Lj$/util/Comparator$-CC;->comparingInt(Ljava/util/function/ToIntFunction;)Ljava/util/Comparator;

    .line 266
    .line 267
    .line 268
    move-result-object v0

    .line 269
    invoke-static {v0}, Lj$/util/Comparator$-EL;->reversed(Ljava/util/Comparator;)Ljava/util/Comparator;

    .line 270
    .line 271
    .line 272
    move-result-object v0

    .line 273
    new-instance v6, Lmrx;

    .line 274
    .line 275
    invoke-direct {v6, v5}, Lmrx;-><init>(I)V

    .line 276
    .line 277
    .line 278
    invoke-static {v0, v6}, Lj$/util/Comparator$-EL;->thenComparing(Ljava/util/Comparator;Ljava/util/function/Function;)Ljava/util/Comparator;

    .line 279
    .line 280
    .line 281
    move-result-object v0

    .line 282
    invoke-static {v2, v0}, Lj$/util/List$-EL;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 283
    .line 284
    .line 285
    const-string v0, "trackedByClass:"

    .line 286
    .line 287
    invoke-interface {v1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 288
    .line 289
    .line 290
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 291
    .line 292
    .line 293
    move-result v0

    .line 294
    move/from16 v6, p0

    .line 295
    .line 296
    :goto_4
    if-ge v6, v0, :cond_7

    .line 297
    .line 298
    invoke-interface {v2, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 299
    .line 300
    .line 301
    move-result-object v7

    .line 302
    check-cast v7, Ljava/util/Map$Entry;

    .line 303
    .line 304
    invoke-interface {v7}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 305
    .line 306
    .line 307
    move-result-object v10

    .line 308
    check-cast v10, Ljava/lang/String;

    .line 309
    .line 310
    invoke-interface {v7}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 311
    .line 312
    .line 313
    move-result-object v7

    .line 314
    invoke-static {v7}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 315
    .line 316
    .line 317
    move-result-object v7

    .line 318
    new-instance v11, Ljava/lang/StringBuilder;

    .line 319
    .line 320
    const-string v12, "  "

    .line 321
    .line 322
    invoke-direct {v11, v12}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 323
    .line 324
    .line 325
    invoke-virtual {v11, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 326
    .line 327
    .line 328
    const-string v10, ": "

    .line 329
    .line 330
    invoke-virtual {v11, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 331
    .line 332
    .line 333
    invoke-virtual {v11, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 334
    .line 335
    .line 336
    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 337
    .line 338
    .line 339
    move-result-object v7

    .line 340
    invoke-interface {v1, v7}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 341
    .line 342
    .line 343
    add-int/lit8 v6, v6, 0x1

    .line 344
    .line 345
    goto :goto_4

    .line 346
    :cond_7
    new-instance v0, Ljava/util/ArrayList;

    .line 347
    .line 348
    invoke-interface {v3}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 349
    .line 350
    .line 351
    move-result-object v2

    .line 352
    invoke-direct {v0, v2}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 353
    .line 354
    .line 355
    new-instance v2, Lgbz;

    .line 356
    .line 357
    const/16 v3, 0x9

    .line 358
    .line 359
    invoke-direct {v2, v3}, Lgbz;-><init>(I)V

    .line 360
    .line 361
    .line 362
    invoke-static {v2}, Lj$/util/Comparator$-CC;->comparingInt(Ljava/util/function/ToIntFunction;)Ljava/util/Comparator;

    .line 363
    .line 364
    .line 365
    move-result-object v2

    .line 366
    new-instance v3, Lgbz;

    .line 367
    .line 368
    const/16 v6, 0xa

    .line 369
    .line 370
    invoke-direct {v3, v6}, Lgbz;-><init>(I)V

    .line 371
    .line 372
    .line 373
    invoke-static {v2, v3}, Lj$/util/Comparator$-EL;->thenComparingInt(Ljava/util/Comparator;Ljava/util/function/ToIntFunction;)Ljava/util/Comparator;

    .line 374
    .line 375
    .line 376
    move-result-object v2

    .line 377
    invoke-static {v2}, Lj$/util/Comparator$-EL;->reversed(Ljava/util/Comparator;)Ljava/util/Comparator;

    .line 378
    .line 379
    .line 380
    move-result-object v2

    .line 381
    new-instance v3, Lmrx;

    .line 382
    .line 383
    invoke-direct {v3, v5}, Lmrx;-><init>(I)V

    .line 384
    .line 385
    .line 386
    invoke-static {v2, v3}, Lj$/util/Comparator$-EL;->thenComparing(Ljava/util/Comparator;Ljava/util/function/Function;)Ljava/util/Comparator;

    .line 387
    .line 388
    .line 389
    move-result-object v2

    .line 390
    invoke-static {v0, v2}, Lj$/util/List$-EL;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 391
    .line 392
    .line 393
    const-string v2, "trackedByAllocationSite:"

    .line 394
    .line 395
    invoke-interface {v1, v2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 396
    .line 397
    .line 398
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 399
    .line 400
    .line 401
    move-result v2

    .line 402
    move/from16 v3, p0

    .line 403
    .line 404
    :goto_5
    const/4 v5, 0x3

    .line 405
    const/4 v6, 0x2

    .line 406
    if-ge v3, v2, :cond_8

    .line 407
    .line 408
    invoke-interface {v0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 409
    .line 410
    .line 411
    move-result-object v7

    .line 412
    check-cast v7, Ljava/util/Map$Entry;

    .line 413
    .line 414
    invoke-interface {v7}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 415
    .line 416
    .line 417
    move-result-object v10

    .line 418
    check-cast v10, [I

    .line 419
    .line 420
    sget-object v11, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 421
    .line 422
    invoke-interface {v7}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 423
    .line 424
    .line 425
    move-result-object v7

    .line 426
    new-array v5, v5, [Ljava/lang/Object;

    .line 427
    .line 428
    aput-object v7, v5, p0

    .line 429
    .line 430
    aget v7, v10, p0

    .line 431
    .line 432
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 433
    .line 434
    .line 435
    move-result-object v7

    .line 436
    aput-object v7, v5, v9

    .line 437
    .line 438
    aget v7, v10, v9

    .line 439
    .line 440
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 441
    .line 442
    .line 443
    move-result-object v7

    .line 444
    aput-object v7, v5, v6

    .line 445
    .line 446
    const-string v6, "  %s: %d (active=%d)"

    .line 447
    .line 448
    invoke-static {v11, v6, v5}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 449
    .line 450
    .line 451
    move-result-object v5

    .line 452
    invoke-interface {v1, v5}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 453
    .line 454
    .line 455
    add-int/lit8 v3, v3, 0x1

    .line 456
    .line 457
    goto :goto_5

    .line 458
    :cond_8
    new-instance v0, Lgbz;

    .line 459
    .line 460
    const/16 v2, 0xb

    .line 461
    .line 462
    invoke-direct {v0, v2}, Lgbz;-><init>(I)V

    .line 463
    .line 464
    .line 465
    invoke-static {v0}, Lj$/util/Comparator$-CC;->comparingInt(Ljava/util/function/ToIntFunction;)Ljava/util/Comparator;

    .line 466
    .line 467
    .line 468
    move-result-object v0

    .line 469
    new-instance v2, Lmrx;

    .line 470
    .line 471
    invoke-direct {v2, v8}, Lmrx;-><init>(I)V

    .line 472
    .line 473
    .line 474
    invoke-static {v0, v2}, Lj$/util/Comparator$-EL;->thenComparing(Ljava/util/Comparator;Ljava/util/function/Function;)Ljava/util/Comparator;

    .line 475
    .line 476
    .line 477
    move-result-object v0

    .line 478
    invoke-static {v4, v0}, Lj$/util/List$-EL;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 479
    .line 480
    .line 481
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 482
    .line 483
    .line 484
    move-result v0

    .line 485
    const/16 v2, 0x14

    .line 486
    .line 487
    invoke-static {v0, v2}, Ljava/lang/Math;->min(II)I

    .line 488
    .line 489
    .line 490
    move-result v0

    .line 491
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 492
    .line 493
    .line 494
    move-result v2

    .line 495
    new-instance v3, Ljava/lang/StringBuilder;

    .line 496
    .line 497
    const-string v7, "trackedEntries (showing "

    .line 498
    .line 499
    invoke-direct {v3, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 500
    .line 501
    .line 502
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 503
    .line 504
    .line 505
    const-string v7, " of "

    .line 506
    .line 507
    invoke-virtual {v3, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 508
    .line 509
    .line 510
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 511
    .line 512
    .line 513
    const-string v2, "):"

    .line 514
    .line 515
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 516
    .line 517
    .line 518
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 519
    .line 520
    .line 521
    move-result-object v2

    .line 522
    invoke-interface {v1, v2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 523
    .line 524
    .line 525
    move/from16 v2, p0

    .line 526
    .line 527
    :goto_6
    if-ge v2, v0, :cond_b

    .line 528
    .line 529
    invoke-interface {v4, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 530
    .line 531
    .line 532
    move-result-object v3

    .line 533
    check-cast v3, Lnjq;

    .line 534
    .line 535
    iget-object v7, v3, Lnjq;->a:Ljava/lang/ref/PhantomReference;

    .line 536
    .line 537
    iget-object v8, v3, Lnjq;->b:Lnjt;

    .line 538
    .line 539
    iget-object v10, v8, Lnjt;->b:Ljava/lang/String;

    .line 540
    .line 541
    const-string v11, "%s@%x"

    .line 542
    .line 543
    if-eqz v10, :cond_9

    .line 544
    .line 545
    sget-object v12, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 546
    .line 547
    iget v13, v8, Lnjt;->c:I

    .line 548
    .line 549
    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 550
    .line 551
    .line 552
    move-result-object v13

    .line 553
    new-array v14, v6, [Ljava/lang/Object;

    .line 554
    .line 555
    aput-object v10, v14, p0

    .line 556
    .line 557
    aput-object v13, v14, v9

    .line 558
    .line 559
    invoke-static {v12, v11, v14}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 560
    .line 561
    .line 562
    move-result-object v10

    .line 563
    goto :goto_7

    .line 564
    :cond_9
    sget-object v10, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 565
    .line 566
    invoke-virtual {v7}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 567
    .line 568
    .line 569
    move-result-object v12

    .line 570
    invoke-virtual {v12}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 571
    .line 572
    .line 573
    move-result-object v12

    .line 574
    new-array v13, v6, [Ljava/lang/Object;

    .line 575
    .line 576
    aput-object v12, v13, p0

    .line 577
    .line 578
    invoke-static {v7}, Ljava/lang/System;->identityHashCode(Ljava/lang/Object;)I

    .line 579
    .line 580
    .line 581
    move-result v12

    .line 582
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 583
    .line 584
    .line 585
    move-result-object v12

    .line 586
    aput-object v12, v13, v9

    .line 587
    .line 588
    invoke-static {v10, v11, v13}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 589
    .line 590
    .line 591
    move-result-object v10

    .line 592
    :goto_7
    instance-of v11, v7, Lnjp;

    .line 593
    .line 594
    if-eqz v11, :cond_a

    .line 595
    .line 596
    check-cast v7, Lnjp;

    .line 597
    .line 598
    invoke-virtual {v7}, Lnjp;->a()Ljava/lang/String;

    .line 599
    .line 600
    .line 601
    move-result-object v7

    .line 602
    goto :goto_8

    .line 603
    :cond_a
    invoke-virtual {v7}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 604
    .line 605
    .line 606
    move-result-object v7

    .line 607
    invoke-virtual {v7}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 608
    .line 609
    .line 610
    move-result-object v7

    .line 611
    invoke-static {v7}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 612
    .line 613
    .line 614
    move-result-object v7

    .line 615
    const-string v11, "reference="

    .line 616
    .line 617
    invoke-virtual {v11, v7}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 618
    .line 619
    .line 620
    move-result-object v7

    .line 621
    :goto_8
    sget-object v11, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 622
    .line 623
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 624
    .line 625
    .line 626
    move-result-object v12

    .line 627
    const/4 v13, 0x5

    .line 628
    new-array v13, v13, [Ljava/lang/Object;

    .line 629
    .line 630
    aput-object v12, v13, p0

    .line 631
    .line 632
    iget-boolean v8, v8, Lnjt;->a:Z

    .line 633
    .line 634
    invoke-static {v8}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 635
    .line 636
    .line 637
    move-result-object v8

    .line 638
    aput-object v8, v13, v5

    .line 639
    .line 640
    iget-object v3, v3, Lnjq;->c:Ljava/lang/String;

    .line 641
    .line 642
    aput-object v10, v13, v9

    .line 643
    .line 644
    aput-object v7, v13, v6

    .line 645
    .line 646
    const/4 v7, 0x4

    .line 647
    aput-object v3, v13, v7

    .line 648
    .line 649
    const-string v3, "  [%d] %s (%s, throwIfLeaking=%b) allocated at %s"

    .line 650
    .line 651
    invoke-static {v11, v3, v13}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 652
    .line 653
    .line 654
    move-result-object v3

    .line 655
    invoke-interface {v1, v3}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 656
    .line 657
    .line 658
    add-int/lit8 v2, v2, 0x1

    .line 659
    .line 660
    goto/16 :goto_6

    .line 661
    .line 662
    :cond_b
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 663
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "AutoCloseableTracker"

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
