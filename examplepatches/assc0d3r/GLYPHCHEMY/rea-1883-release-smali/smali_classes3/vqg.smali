.class public final Lvqg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/app/Application$ActivityLifecycleCallbacks;
.implements Lvqd;


# static fields
.field private static final h:J


# instance fields
.field public final a:Ljava/util/concurrent/ScheduledExecutorService;

.field public final b:J

.field public c:Z

.field public final d:Ljava/util/concurrent/atomic/AtomicLong;

.field public e:Ljava/util/concurrent/ScheduledFuture;

.field protected final f:Ljava/lang/Object;

.field public g:Limy;

.field private final i:Lvqe;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MINUTES:Ljava/util/concurrent/TimeUnit;

    .line 2
    .line 3
    const-wide/32 v0, 0xea60

    .line 4
    .line 5
    .line 6
    sput-wide v0, Lvqg;->h:J

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Limy;Ljava/util/concurrent/ScheduledExecutorService;Lvqe;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicLong;

    .line 5
    .line 6
    const-wide/16 v1, 0x0

    .line 7
    .line 8
    invoke-direct {v0, v1, v2}, Ljava/util/concurrent/atomic/AtomicLong;-><init>(J)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Lvqg;->d:Ljava/util/concurrent/atomic/AtomicLong;

    .line 12
    .line 13
    iput-object p1, p0, Lvqg;->g:Limy;

    .line 14
    .line 15
    iput-object p2, p0, Lvqg;->a:Ljava/util/concurrent/ScheduledExecutorService;

    .line 16
    .line 17
    iput-object p3, p0, Lvqg;->i:Lvqe;

    .line 18
    .line 19
    sget-wide p1, Lvqg;->h:J

    .line 20
    .line 21
    iput-wide p1, p0, Lvqg;->b:J

    .line 22
    .line 23
    const/4 p1, 0x1

    .line 24
    iput-boolean p1, p0, Lvqg;->c:Z

    .line 25
    .line 26
    new-instance p1, Ljava/lang/Object;

    .line 27
    .line 28
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 29
    .line 30
    .line 31
    iput-object p1, p0, Lvqg;->f:Ljava/lang/Object;

    .line 32
    .line 33
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 3

    .line 1
    iget-object v0, p0, Lvqg;->f:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Lvqg;->e:Ljava/util/concurrent/ScheduledFuture;

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    invoke-interface {v1, v2}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 10
    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    iput-object v1, p0, Lvqg;->e:Ljava/util/concurrent/ScheduledFuture;

    .line 14
    .line 15
    :cond_0
    monitor-exit v0

    .line 16
    return-void

    .line 17
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    throw p0

    .line 19
    :catchall_0
    move-exception p0

    .line 20
    goto :goto_0
.end method

.method public final b()V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-boolean v1, v0, Lvqg;->c:Z

    .line 4
    .line 5
    if-eqz v1, :cond_11

    .line 6
    .line 7
    iget-object v1, v0, Lvqg;->d:Ljava/util/concurrent/atomic/AtomicLong;

    .line 8
    .line 9
    const-wide/16 v2, 0x0

    .line 10
    .line 11
    invoke-virtual {v1, v2, v3}, Ljava/util/concurrent/atomic/AtomicLong;->set(J)V

    .line 12
    .line 13
    .line 14
    iget-object v1, v0, Lvqg;->g:Limy;

    .line 15
    .line 16
    iget-object v0, v0, Lvqg;->i:Lvqe;

    .line 17
    .line 18
    new-instance v2, Ljava/util/ArrayList;

    .line 19
    .line 20
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 21
    .line 22
    .line 23
    iget-object v3, v0, Lvqe;->b:Ljava/lang/Object;

    .line 24
    .line 25
    monitor-enter v3

    .line 26
    :try_start_0
    iget-object v0, v0, Lvqe;->a:Ljava/util/Map;

    .line 27
    .line 28
    invoke-interface {v0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 37
    .line 38
    .line 39
    move-result v4

    .line 40
    const/4 v5, 0x0

    .line 41
    if-eqz v4, :cond_1

    .line 42
    .line 43
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v4

    .line 47
    check-cast v4, Lvqc;

    .line 48
    .line 49
    iget-object v7, v4, Lvqc;->d:[Lvqa;

    .line 50
    .line 51
    array-length v8, v7

    .line 52
    if-lez v8, :cond_0

    .line 53
    .line 54
    const/16 v6, 0xa

    .line 55
    .line 56
    goto :goto_1

    .line 57
    :cond_0
    const/4 v6, 0x1

    .line 58
    :goto_1
    new-instance v8, Ljava/util/HashMap;

    .line 59
    .line 60
    invoke-direct {v8, v6}, Ljava/util/HashMap;-><init>(I)V

    .line 61
    .line 62
    .line 63
    new-instance v6, Lvqb;

    .line 64
    .line 65
    iget-object v9, v4, Lvqc;->c:Ljava/lang/String;

    .line 66
    .line 67
    invoke-direct {v6, v9, v7}, Lvqb;-><init>(Ljava/lang/String;[Lvqa;)V

    .line 68
    .line 69
    .line 70
    iget-object v7, v4, Lvqc;->b:Ljava/lang/Object;

    .line 71
    .line 72
    monitor-enter v7
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 73
    :try_start_1
    iget-object v9, v4, Lvqc;->f:Ljava/util/HashMap;

    .line 74
    .line 75
    iput-object v9, v6, Lvqb;->c:Ljava/util/Map;

    .line 76
    .line 77
    iget v9, v4, Lvqc;->g:I

    .line 78
    .line 79
    iput v9, v6, Lvqb;->d:I

    .line 80
    .line 81
    iput-object v8, v4, Lvqc;->f:Ljava/util/HashMap;

    .line 82
    .line 83
    iput v5, v4, Lvqc;->g:I

    .line 84
    .line 85
    monitor-exit v7
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 86
    :try_start_2
    invoke-interface {v2, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 87
    .line 88
    .line 89
    goto :goto_0

    .line 90
    :goto_2
    :try_start_3
    monitor-exit v7
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 91
    :try_start_4
    throw v0

    .line 92
    :catchall_0
    move-exception v0

    .line 93
    goto :goto_2

    .line 94
    :cond_1
    monitor-exit v3
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 95
    sget-object v0, Lwpn;->a:Lwpn;

    .line 96
    .line 97
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 102
    .line 103
    .line 104
    move-result v3

    .line 105
    move v4, v5

    .line 106
    :goto_3
    const/4 v7, 0x0

    .line 107
    if-ge v4, v3, :cond_f

    .line 108
    .line 109
    invoke-interface {v2, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object v8

    .line 113
    check-cast v8, Lvqb;

    .line 114
    .line 115
    iget v9, v8, Lvqb;->d:I

    .line 116
    .line 117
    if-nez v9, :cond_2

    .line 118
    .line 119
    move-object/from16 v16, v2

    .line 120
    .line 121
    move/from16 v17, v3

    .line 122
    .line 123
    move/from16 v18, v4

    .line 124
    .line 125
    goto/16 :goto_9

    .line 126
    .line 127
    :cond_2
    sget-object v7, Lywr;->a:Lywr;

    .line 128
    .line 129
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 130
    .line 131
    .line 132
    move-result-object v7

    .line 133
    iget-object v9, v8, Lvqb;->a:Ljava/lang/String;

    .line 134
    .line 135
    invoke-static {v9}, Lvqe;->a(Ljava/lang/String;)J

    .line 136
    .line 137
    .line 138
    move-result-wide v10

    .line 139
    invoke-virtual {v7}, Laawz;->O()V

    .line 140
    .line 141
    .line 142
    iget-object v12, v7, Laawz;->b:Laaxe;

    .line 143
    .line 144
    check-cast v12, Lywr;

    .line 145
    .line 146
    iget v13, v12, Lywr;->b:I

    .line 147
    .line 148
    const/4 v14, 0x2

    .line 149
    or-int/2addr v13, v14

    .line 150
    iput v13, v12, Lywr;->b:I

    .line 151
    .line 152
    iput-wide v10, v12, Lywr;->c:J

    .line 153
    .line 154
    iget-object v10, v8, Lvqb;->b:[Lvqa;

    .line 155
    .line 156
    array-length v11, v10

    .line 157
    move v12, v5

    .line 158
    :goto_4
    if-ge v12, v11, :cond_4

    .line 159
    .line 160
    aget-object v13, v10, v12

    .line 161
    .line 162
    iget-object v13, v13, Lvqa;->a:Ljava/lang/String;

    .line 163
    .line 164
    invoke-static {v13}, Lvqe;->a(Ljava/lang/String;)J

    .line 165
    .line 166
    .line 167
    move-result-wide v14

    .line 168
    invoke-virtual {v7}, Laawz;->O()V

    .line 169
    .line 170
    .line 171
    iget-object v13, v7, Laawz;->b:Laaxe;

    .line 172
    .line 173
    check-cast v13, Lywr;

    .line 174
    .line 175
    iget-object v5, v13, Lywr;->d:Laaxo;

    .line 176
    .line 177
    invoke-interface {v5}, Laaxo;->c()Z

    .line 178
    .line 179
    .line 180
    move-result v16

    .line 181
    if-nez v16, :cond_3

    .line 182
    .line 183
    invoke-static {v5}, Laaxe;->D(Laaxo;)Laaxo;

    .line 184
    .line 185
    .line 186
    move-result-object v5

    .line 187
    iput-object v5, v13, Lywr;->d:Laaxo;

    .line 188
    .line 189
    :cond_3
    iget-object v5, v13, Lywr;->d:Laaxo;

    .line 190
    .line 191
    invoke-interface {v5, v14, v15}, Laaxo;->f(J)V

    .line 192
    .line 193
    .line 194
    add-int/lit8 v12, v12, 0x1

    .line 195
    .line 196
    goto :goto_4

    .line 197
    :cond_4
    iget-object v5, v8, Lvqb;->c:Ljava/util/Map;

    .line 198
    .line 199
    invoke-interface {v5}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 200
    .line 201
    .line 202
    move-result-object v5

    .line 203
    invoke-interface {v5}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 204
    .line 205
    .line 206
    move-result-object v5

    .line 207
    :goto_5
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 208
    .line 209
    .line 210
    move-result v8

    .line 211
    if-eqz v8, :cond_c

    .line 212
    .line 213
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 214
    .line 215
    .line 216
    move-result-object v8

    .line 217
    check-cast v8, Ljava/util/Map$Entry;

    .line 218
    .line 219
    sget-object v10, Lywq;->a:Lywq;

    .line 220
    .line 221
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    .line 222
    .line 223
    .line 224
    move-result-object v10

    .line 225
    invoke-interface {v8}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 226
    .line 227
    .line 228
    move-result-object v12

    .line 229
    check-cast v12, Lvpy;

    .line 230
    .line 231
    invoke-interface {v8}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 232
    .line 233
    .line 234
    move-result-object v8

    .line 235
    check-cast v8, Lvpz;

    .line 236
    .line 237
    if-lez v11, :cond_a

    .line 238
    .line 239
    new-instance v13, Ljava/util/ArrayList;

    .line 240
    .line 241
    iget-object v12, v12, Lvpy;->c:[Ljava/lang/Object;

    .line 242
    .line 243
    array-length v14, v12

    .line 244
    invoke-direct {v13, v14}, Ljava/util/ArrayList;-><init>(I)V

    .line 245
    .line 246
    .line 247
    const/4 v15, 0x0

    .line 248
    :goto_6
    if-ge v15, v14, :cond_8

    .line 249
    .line 250
    sget-object v16, Lywo;->a:Lywo;

    .line 251
    .line 252
    invoke-virtual/range {v16 .. v16}, Laaxe;->n()Laawz;

    .line 253
    .line 254
    .line 255
    move-result-object v6

    .line 256
    move-object/from16 v16, v2

    .line 257
    .line 258
    aget-object v2, v12, v15

    .line 259
    .line 260
    move/from16 v17, v3

    .line 261
    .line 262
    instance-of v3, v2, Ljava/lang/String;

    .line 263
    .line 264
    if-eqz v3, :cond_5

    .line 265
    .line 266
    check-cast v2, Ljava/lang/String;

    .line 267
    .line 268
    invoke-virtual {v6}, Laawz;->O()V

    .line 269
    .line 270
    .line 271
    iget-object v3, v6, Laawz;->b:Laaxe;

    .line 272
    .line 273
    check-cast v3, Lywo;

    .line 274
    .line 275
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 276
    .line 277
    .line 278
    move/from16 v18, v4

    .line 279
    .line 280
    const/4 v4, 0x1

    .line 281
    iput v4, v3, Lywo;->b:I

    .line 282
    .line 283
    iput-object v2, v3, Lywo;->c:Ljava/lang/Object;

    .line 284
    .line 285
    goto :goto_7

    .line 286
    :cond_5
    move/from16 v18, v4

    .line 287
    .line 288
    instance-of v3, v2, Ljava/lang/Integer;

    .line 289
    .line 290
    if-eqz v3, :cond_6

    .line 291
    .line 292
    check-cast v2, Ljava/lang/Integer;

    .line 293
    .line 294
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 295
    .line 296
    .line 297
    invoke-virtual {v6}, Laawz;->O()V

    .line 298
    .line 299
    .line 300
    iget-object v3, v6, Laawz;->b:Laaxe;

    .line 301
    .line 302
    check-cast v3, Lywo;

    .line 303
    .line 304
    const/4 v4, 0x2

    .line 305
    iput v4, v3, Lywo;->b:I

    .line 306
    .line 307
    iput-object v2, v3, Lywo;->c:Ljava/lang/Object;

    .line 308
    .line 309
    goto :goto_7

    .line 310
    :cond_6
    instance-of v3, v2, Ljava/lang/Boolean;

    .line 311
    .line 312
    if-eqz v3, :cond_7

    .line 313
    .line 314
    check-cast v2, Ljava/lang/Boolean;

    .line 315
    .line 316
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 317
    .line 318
    .line 319
    invoke-virtual {v6}, Laawz;->O()V

    .line 320
    .line 321
    .line 322
    iget-object v3, v6, Laawz;->b:Laaxe;

    .line 323
    .line 324
    check-cast v3, Lywo;

    .line 325
    .line 326
    const/4 v4, 0x3

    .line 327
    iput v4, v3, Lywo;->b:I

    .line 328
    .line 329
    iput-object v2, v3, Lywo;->c:Ljava/lang/Object;

    .line 330
    .line 331
    :goto_7
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 332
    .line 333
    .line 334
    move-result-object v2

    .line 335
    check-cast v2, Lywo;

    .line 336
    .line 337
    invoke-interface {v13, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 338
    .line 339
    .line 340
    add-int/lit8 v15, v15, 0x1

    .line 341
    .line 342
    move-object/from16 v2, v16

    .line 343
    .line 344
    move/from16 v3, v17

    .line 345
    .line 346
    move/from16 v4, v18

    .line 347
    .line 348
    goto :goto_6

    .line 349
    :cond_7
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 350
    .line 351
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 352
    .line 353
    .line 354
    move-result-object v1

    .line 355
    new-instance v2, Ljava/lang/StringBuilder;

    .line 356
    .line 357
    const-string v3, "Metric "

    .line 358
    .line 359
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 360
    .line 361
    .line 362
    invoke-virtual {v2, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 363
    .line 364
    .line 365
    const-string v3, " has field "

    .line 366
    .line 367
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 368
    .line 369
    .line 370
    invoke-virtual {v2, v15}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 371
    .line 372
    .line 373
    const-string v3, " with an unexpected value: "

    .line 374
    .line 375
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 376
    .line 377
    .line 378
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 379
    .line 380
    .line 381
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 382
    .line 383
    .line 384
    move-result-object v1

    .line 385
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 386
    .line 387
    .line 388
    throw v0

    .line 389
    :cond_8
    move-object/from16 v16, v2

    .line 390
    .line 391
    move/from16 v17, v3

    .line 392
    .line 393
    move/from16 v18, v4

    .line 394
    .line 395
    invoke-virtual {v10}, Laawz;->O()V

    .line 396
    .line 397
    .line 398
    iget-object v2, v10, Laawz;->b:Laaxe;

    .line 399
    .line 400
    check-cast v2, Lywq;

    .line 401
    .line 402
    iget-object v3, v2, Lywq;->c:Laaxu;

    .line 403
    .line 404
    invoke-interface {v3}, Laaxu;->c()Z

    .line 405
    .line 406
    .line 407
    move-result v4

    .line 408
    if-nez v4, :cond_9

    .line 409
    .line 410
    invoke-static {v3}, Laaxe;->E(Laaxu;)Laaxu;

    .line 411
    .line 412
    .line 413
    move-result-object v3

    .line 414
    iput-object v3, v2, Lywq;->c:Laaxu;

    .line 415
    .line 416
    :cond_9
    iget-object v2, v2, Lywq;->c:Laaxu;

    .line 417
    .line 418
    invoke-static {v13, v2}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 419
    .line 420
    .line 421
    goto :goto_8

    .line 422
    :cond_a
    move-object/from16 v16, v2

    .line 423
    .line 424
    move/from16 v17, v3

    .line 425
    .line 426
    move/from16 v18, v4

    .line 427
    .line 428
    :goto_8
    sget-object v2, Lywp;->a:Lywp;

    .line 429
    .line 430
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 431
    .line 432
    .line 433
    move-result-object v2

    .line 434
    iget-wide v3, v8, Lvpz;->a:J

    .line 435
    .line 436
    invoke-virtual {v2}, Laawz;->O()V

    .line 437
    .line 438
    .line 439
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 440
    .line 441
    check-cast v6, Lywp;

    .line 442
    .line 443
    const/4 v8, 0x1

    .line 444
    iput v8, v6, Lywp;->b:I

    .line 445
    .line 446
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 447
    .line 448
    .line 449
    move-result-object v3

    .line 450
    iput-object v3, v6, Lywp;->c:Ljava/lang/Object;

    .line 451
    .line 452
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 453
    .line 454
    .line 455
    move-result-object v2

    .line 456
    check-cast v2, Lywp;

    .line 457
    .line 458
    invoke-virtual {v10}, Laawz;->O()V

    .line 459
    .line 460
    .line 461
    iget-object v3, v10, Laawz;->b:Laaxe;

    .line 462
    .line 463
    check-cast v3, Lywq;

    .line 464
    .line 465
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 466
    .line 467
    .line 468
    iput-object v2, v3, Lywq;->d:Lywp;

    .line 469
    .line 470
    iget v2, v3, Lywq;->b:I

    .line 471
    .line 472
    or-int/2addr v2, v8

    .line 473
    iput v2, v3, Lywq;->b:I

    .line 474
    .line 475
    invoke-virtual {v7}, Laawz;->O()V

    .line 476
    .line 477
    .line 478
    iget-object v2, v7, Laawz;->b:Laaxe;

    .line 479
    .line 480
    check-cast v2, Lywr;

    .line 481
    .line 482
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 483
    .line 484
    .line 485
    move-result-object v3

    .line 486
    check-cast v3, Lywq;

    .line 487
    .line 488
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 489
    .line 490
    .line 491
    iget-object v4, v2, Lywr;->e:Laaxu;

    .line 492
    .line 493
    invoke-interface {v4}, Laaxu;->c()Z

    .line 494
    .line 495
    .line 496
    move-result v6

    .line 497
    if-nez v6, :cond_b

    .line 498
    .line 499
    invoke-static {v4}, Laaxe;->E(Laaxu;)Laaxu;

    .line 500
    .line 501
    .line 502
    move-result-object v4

    .line 503
    iput-object v4, v2, Lywr;->e:Laaxu;

    .line 504
    .line 505
    :cond_b
    iget-object v2, v2, Lywr;->e:Laaxu;

    .line 506
    .line 507
    invoke-interface {v2, v3}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 508
    .line 509
    .line 510
    move-object/from16 v2, v16

    .line 511
    .line 512
    move/from16 v3, v17

    .line 513
    .line 514
    move/from16 v4, v18

    .line 515
    .line 516
    goto/16 :goto_5

    .line 517
    .line 518
    :cond_c
    move-object/from16 v16, v2

    .line 519
    .line 520
    move/from16 v17, v3

    .line 521
    .line 522
    move/from16 v18, v4

    .line 523
    .line 524
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 525
    .line 526
    .line 527
    move-result-object v2

    .line 528
    move-object v7, v2

    .line 529
    check-cast v7, Lywr;

    .line 530
    .line 531
    :goto_9
    if-eqz v7, :cond_e

    .line 532
    .line 533
    invoke-virtual {v0}, Laawz;->O()V

    .line 534
    .line 535
    .line 536
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 537
    .line 538
    check-cast v2, Lwpn;

    .line 539
    .line 540
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 541
    .line 542
    .line 543
    iget-object v3, v2, Lwpn;->b:Laaxu;

    .line 544
    .line 545
    invoke-interface {v3}, Laaxu;->c()Z

    .line 546
    .line 547
    .line 548
    move-result v4

    .line 549
    if-nez v4, :cond_d

    .line 550
    .line 551
    invoke-static {v3}, Laaxe;->E(Laaxu;)Laaxu;

    .line 552
    .line 553
    .line 554
    move-result-object v3

    .line 555
    iput-object v3, v2, Lwpn;->b:Laaxu;

    .line 556
    .line 557
    :cond_d
    iget-object v2, v2, Lwpn;->b:Laaxu;

    .line 558
    .line 559
    invoke-interface {v2, v7}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 560
    .line 561
    .line 562
    :cond_e
    add-int/lit8 v4, v18, 0x1

    .line 563
    .line 564
    move-object/from16 v2, v16

    .line 565
    .line 566
    move/from16 v3, v17

    .line 567
    .line 568
    const/4 v5, 0x0

    .line 569
    goto/16 :goto_3

    .line 570
    .line 571
    :cond_f
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 572
    .line 573
    .line 574
    move-result-object v0

    .line 575
    check-cast v0, Lwpn;

    .line 576
    .line 577
    iget-object v2, v0, Lwpn;->b:Laaxu;

    .line 578
    .line 579
    invoke-interface {v2}, Laaxu;->size()I

    .line 580
    .line 581
    .line 582
    move-result v2

    .line 583
    if-eqz v2, :cond_10

    .line 584
    .line 585
    iget-object v2, v1, Limy;->b:Ljava/lang/Object;

    .line 586
    .line 587
    check-cast v2, Llgb;

    .line 588
    .line 589
    invoke-virtual {v2, v0}, Llgb;->f(Laayi;)Llga;

    .line 590
    .line 591
    .line 592
    move-result-object v7

    .line 593
    iget-object v0, v1, Limy;->c:Ljava/lang/Object;

    .line 594
    .line 595
    check-cast v0, Ljava/lang/String;

    .line 596
    .line 597
    iput-object v0, v7, Llfx;->h:Ljava/lang/String;

    .line 598
    .line 599
    iget-object v0, v1, Limy;->a:Ljava/lang/Object;

    .line 600
    .line 601
    check-cast v0, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 602
    .line 603
    invoke-virtual {v0}, Ljava/util/concurrent/CopyOnWriteArrayList;->iterator()Ljava/util/Iterator;

    .line 604
    .line 605
    .line 606
    move-result-object v0

    .line 607
    :goto_a
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 608
    .line 609
    .line 610
    move-result v1

    .line 611
    if-eqz v1, :cond_10

    .line 612
    .line 613
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 614
    .line 615
    .line 616
    move-result-object v1

    .line 617
    check-cast v1, Ljava/lang/String;

    .line 618
    .line 619
    invoke-virtual {v7, v1}, Llfx;->e(Ljava/lang/String;)V

    .line 620
    .line 621
    .line 622
    goto :goto_a

    .line 623
    :cond_10
    if-eqz v7, :cond_11

    .line 624
    .line 625
    invoke-virtual {v7}, Llfx;->c()Lmgt;

    .line 626
    .line 627
    .line 628
    :cond_11
    return-void

    .line 629
    :goto_b
    :try_start_5
    monitor-exit v3
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 630
    throw v0

    .line 631
    :catchall_1
    move-exception v0

    .line 632
    goto :goto_b
.end method

.method public final onActivityCreated(Landroid/app/Activity;Landroid/os/Bundle;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final onActivityDestroyed(Landroid/app/Activity;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final onActivityPaused(Landroid/app/Activity;)V
    .locals 0

    .line 1
    iget-object p1, p0, Lvqg;->f:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter p1

    .line 4
    :try_start_0
    invoke-virtual {p0}, Lvqg;->b()V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0}, Lvqg;->a()V

    .line 8
    .line 9
    .line 10
    monitor-exit p1

    .line 11
    return-void

    .line 12
    :goto_0
    monitor-exit p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    throw p0

    .line 14
    :catchall_0
    move-exception p0

    .line 15
    goto :goto_0
.end method

.method public final onActivityResumed(Landroid/app/Activity;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final onActivitySaveInstanceState(Landroid/app/Activity;Landroid/os/Bundle;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final onActivityStarted(Landroid/app/Activity;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final onActivityStopped(Landroid/app/Activity;)V
    .locals 0

    .line 1
    return-void
.end method
