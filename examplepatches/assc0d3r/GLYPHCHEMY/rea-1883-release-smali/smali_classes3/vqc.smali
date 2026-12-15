.class public final Lvqc;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lactd;

.field final b:Ljava/lang/Object;

.field public final c:Ljava/lang/String;

.field public final d:[Lvqa;

.field public e:Z

.field f:Ljava/util/HashMap;

.field public g:I


# direct methods
.method public varargs constructor <init>(Ljava/lang/String;Lactd;[Lvqa;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput-boolean v0, p0, Lvqc;->e:Z

    .line 6
    .line 7
    iput-object p1, p0, Lvqc;->c:Ljava/lang/String;

    .line 8
    .line 9
    iput-object p3, p0, Lvqc;->d:[Lvqa;

    .line 10
    .line 11
    array-length p1, p3

    .line 12
    if-lez p1, :cond_0

    .line 13
    .line 14
    const/16 v0, 0xa

    .line 15
    .line 16
    :cond_0
    new-instance p3, Ljava/util/HashMap;

    .line 17
    .line 18
    invoke-direct {p3, v0}, Ljava/util/HashMap;-><init>(I)V

    .line 19
    .line 20
    .line 21
    iput-object p3, p0, Lvqc;->f:Ljava/util/HashMap;

    .line 22
    .line 23
    if-nez p1, :cond_1

    .line 24
    .line 25
    sget-object p1, Lvpy;->b:Lvpy;

    .line 26
    .line 27
    new-instance v0, Lvpz;

    .line 28
    .line 29
    const/4 v1, 0x0

    .line 30
    invoke-direct {v0, v1}, Lvpz;-><init>([B)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {p3, p1, v0}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    :cond_1
    const/4 p1, 0x0

    .line 37
    iput p1, p0, Lvqc;->g:I

    .line 38
    .line 39
    iput-object p2, p0, Lvqc;->a:Lactd;

    .line 40
    .line 41
    new-instance p1, Ljava/lang/Object;

    .line 42
    .line 43
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 44
    .line 45
    .line 46
    iput-object p1, p0, Lvqc;->b:Ljava/lang/Object;

    .line 47
    .line 48
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lvqc;->e:Z

    .line 3
    .line 4
    return-void
.end method

.method public final varargs b(J[Ljava/lang/Object;)V
    .locals 7

    .line 1
    iget-object v0, p0, Lvqc;->d:[Lvqa;

    .line 2
    .line 3
    array-length v1, v0

    .line 4
    array-length v2, p3

    .line 5
    const/4 v3, 0x0

    .line 6
    const/4 v4, 0x1

    .line 7
    if-ne v1, v2, :cond_0

    .line 8
    .line 9
    move v1, v4

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    move v1, v3

    .line 12
    :goto_0
    invoke-static {v1}, Lwcs;->bh(Z)V

    .line 13
    .line 14
    .line 15
    iget-boolean v1, p0, Lvqc;->e:Z

    .line 16
    .line 17
    if-eqz v1, :cond_3

    .line 18
    .line 19
    :goto_1
    if-ge v3, v2, :cond_3

    .line 20
    .line 21
    aget-object v1, p3, v3

    .line 22
    .line 23
    if-eqz v1, :cond_2

    .line 24
    .line 25
    aget-object v5, v0, v3

    .line 26
    .line 27
    iget-object v5, v5, Lvqa;->b:Ljava/lang/Class;

    .line 28
    .line 29
    invoke-virtual {v5, v1}, Ljava/lang/Class;->isInstance(Ljava/lang/Object;)Z

    .line 30
    .line 31
    .line 32
    move-result v5

    .line 33
    if-eqz v5, :cond_1

    .line 34
    .line 35
    add-int/lit8 v3, v3, 0x1

    .line 36
    .line 37
    goto :goto_1

    .line 38
    :cond_1
    iget-object p1, p0, Lvqc;->c:Ljava/lang/String;

    .line 39
    .line 40
    new-instance p2, Ljava/lang/IllegalArgumentException;

    .line 41
    .line 42
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p3

    .line 46
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    iget-object p0, p0, Lvqc;->d:[Lvqa;

    .line 51
    .line 52
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    aget-object p0, p0, v3

    .line 57
    .line 58
    iget-object v1, p0, Lvqa;->a:Ljava/lang/String;

    .line 59
    .line 60
    iget-object p0, p0, Lvqa;->b:Ljava/lang/Class;

    .line 61
    .line 62
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    new-instance v2, Ljava/lang/StringBuilder;

    .line 67
    .line 68
    const-string v4, "Streamz "

    .line 69
    .line 70
    invoke-direct {v2, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 74
    .line 75
    .line 76
    const-string p1, " has parameter {index: "

    .line 77
    .line 78
    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 79
    .line 80
    .line 81
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 82
    .line 83
    .line 84
    const-string p1, ", value: "

    .line 85
    .line 86
    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 87
    .line 88
    .line 89
    invoke-virtual {v2, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 90
    .line 91
    .line 92
    const-string p1, ", type: "

    .line 93
    .line 94
    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 95
    .line 96
    .line 97
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 98
    .line 99
    .line 100
    const-string p1, "}, but expected: {name: "

    .line 101
    .line 102
    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 103
    .line 104
    .line 105
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 106
    .line 107
    .line 108
    const-string p1, ", type: "

    .line 109
    .line 110
    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 111
    .line 112
    .line 113
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 114
    .line 115
    .line 116
    const/16 p0, 0x7d

    .line 117
    .line 118
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 119
    .line 120
    .line 121
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 122
    .line 123
    .line 124
    move-result-object p0

    .line 125
    invoke-direct {p2, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    throw p2

    .line 129
    :cond_2
    iget-object p0, p0, Lvqc;->c:Ljava/lang/String;

    .line 130
    .line 131
    new-instance p1, Ljava/lang/NullPointerException;

    .line 132
    .line 133
    invoke-static {p3}, Ljava/util/Arrays;->toString([Ljava/lang/Object;)Ljava/lang/String;

    .line 134
    .line 135
    .line 136
    move-result-object p2

    .line 137
    new-instance p3, Ljava/lang/StringBuilder;

    .line 138
    .line 139
    const-string v0, "Streamz "

    .line 140
    .line 141
    invoke-direct {p3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    invoke-virtual {p3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 145
    .line 146
    .line 147
    const-string p0, " has null parameter: "

    .line 148
    .line 149
    invoke-virtual {p3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 150
    .line 151
    .line 152
    invoke-virtual {p3, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 153
    .line 154
    .line 155
    invoke-virtual {p3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 156
    .line 157
    .line 158
    move-result-object p0

    .line 159
    invoke-direct {p1, p0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    throw p1

    .line 163
    :cond_3
    invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 164
    .line 165
    .line 166
    move-result-object v0

    .line 167
    new-instance v1, Lvpy;

    .line 168
    .line 169
    invoke-direct {v1, p3}, Lvpy;-><init>([Ljava/lang/Object;)V

    .line 170
    .line 171
    .line 172
    iget-object p3, p0, Lvqc;->b:Ljava/lang/Object;

    .line 173
    .line 174
    monitor-enter p3

    .line 175
    :try_start_0
    iget-object v2, p0, Lvqc;->f:Ljava/util/HashMap;

    .line 176
    .line 177
    invoke-virtual {v2, v1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 178
    .line 179
    .line 180
    move-result-object v2

    .line 181
    check-cast v2, Lvpz;

    .line 182
    .line 183
    if-nez v2, :cond_4

    .line 184
    .line 185
    new-instance v2, Lvpz;

    .line 186
    .line 187
    const/4 v3, 0x0

    .line 188
    invoke-direct {v2, v3}, Lvpz;-><init>([B)V

    .line 189
    .line 190
    .line 191
    iget-object v3, p0, Lvqc;->f:Ljava/util/HashMap;

    .line 192
    .line 193
    invoke-virtual {v3, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 194
    .line 195
    .line 196
    :cond_4
    iget-wide v5, v2, Lvpz;->a:J

    .line 197
    .line 198
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 199
    .line 200
    .line 201
    add-long/2addr v5, p1

    .line 202
    iput-wide v5, v2, Lvpz;->a:J

    .line 203
    .line 204
    iget p1, p0, Lvqc;->g:I

    .line 205
    .line 206
    add-int/2addr p1, v4

    .line 207
    iput p1, p0, Lvqc;->g:I

    .line 208
    .line 209
    monitor-exit p3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 210
    iget-object p0, p0, Lvqc;->a:Lactd;

    .line 211
    .line 212
    check-cast p0, Lvqe;

    .line 213
    .line 214
    iget-object p0, p0, Lvqe;->c:Lvqd;

    .line 215
    .line 216
    if-eqz p0, :cond_b

    .line 217
    .line 218
    move-object p1, p0

    .line 219
    check-cast p1, Lvqg;

    .line 220
    .line 221
    iget-boolean p2, p1, Lvqg;->c:Z

    .line 222
    .line 223
    if-eqz p2, :cond_b

    .line 224
    .line 225
    iget-object p2, p1, Lvqg;->d:Ljava/util/concurrent/atomic/AtomicLong;

    .line 226
    .line 227
    invoke-virtual {p2}, Ljava/util/concurrent/atomic/AtomicLong;->incrementAndGet()J

    .line 228
    .line 229
    .line 230
    move-result-wide v0

    .line 231
    const-wide/16 v2, 0x64

    .line 232
    .line 233
    cmp-long p3, v0, v2

    .line 234
    .line 235
    const/4 v0, 0x7

    .line 236
    if-ltz p3, :cond_8

    .line 237
    .line 238
    iget-object p3, p1, Lvqg;->f:Ljava/lang/Object;

    .line 239
    .line 240
    monitor-enter p3

    .line 241
    :try_start_1
    invoke-virtual {p2}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 242
    .line 243
    .line 244
    move-result-wide v4

    .line 245
    cmp-long p2, v4, v2

    .line 246
    .line 247
    if-gez p2, :cond_5

    .line 248
    .line 249
    monitor-exit p3

    .line 250
    goto :goto_5

    .line 251
    :cond_5
    monitor-enter p3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 252
    :try_start_2
    move-object p1, p0

    .line 253
    check-cast p1, Lvqg;

    .line 254
    .line 255
    iget-object p1, p1, Lvqg;->e:Ljava/util/concurrent/ScheduledFuture;

    .line 256
    .line 257
    const-wide/16 v4, 0x1

    .line 258
    .line 259
    if-eqz p1, :cond_6

    .line 260
    .line 261
    invoke-interface {p1}, Ljava/util/concurrent/ScheduledFuture;->isDone()Z

    .line 262
    .line 263
    .line 264
    move-result p1

    .line 265
    if-nez p1, :cond_6

    .line 266
    .line 267
    move-object p1, p0

    .line 268
    check-cast p1, Lvqg;

    .line 269
    .line 270
    iget-object p1, p1, Lvqg;->e:Ljava/util/concurrent/ScheduledFuture;

    .line 271
    .line 272
    invoke-interface {p1}, Ljava/util/concurrent/ScheduledFuture;->isCancelled()Z

    .line 273
    .line 274
    .line 275
    move-result p1

    .line 276
    if-nez p1, :cond_6

    .line 277
    .line 278
    move-object p1, p0

    .line 279
    check-cast p1, Lvqg;

    .line 280
    .line 281
    iget-object p1, p1, Lvqg;->e:Ljava/util/concurrent/ScheduledFuture;

    .line 282
    .line 283
    sget-object p2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 284
    .line 285
    invoke-interface {p1, p2}, Ljava/util/concurrent/ScheduledFuture;->getDelay(Ljava/util/concurrent/TimeUnit;)J

    .line 286
    .line 287
    .line 288
    move-result-wide p1

    .line 289
    cmp-long p1, p1, v2

    .line 290
    .line 291
    if-lez p1, :cond_7

    .line 292
    .line 293
    move-object p1, p0

    .line 294
    check-cast p1, Lvqg;

    .line 295
    .line 296
    invoke-virtual {p1}, Lvqg;->a()V

    .line 297
    .line 298
    .line 299
    move-object p1, p0

    .line 300
    check-cast p1, Lvqg;

    .line 301
    .line 302
    iget-object p1, p1, Lvqg;->a:Ljava/util/concurrent/ScheduledExecutorService;

    .line 303
    .line 304
    new-instance p2, Lviy;

    .line 305
    .line 306
    invoke-direct {p2, p0, v0}, Lviy;-><init>(Ljava/lang/Object;I)V

    .line 307
    .line 308
    .line 309
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 310
    .line 311
    check-cast p1, Lnpy;

    .line 312
    .line 313
    invoke-virtual {p1, p2, v4, v5, v0}, Lnpy;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 314
    .line 315
    .line 316
    move-result-object p1

    .line 317
    check-cast p0, Lvqg;

    .line 318
    .line 319
    iput-object p1, p0, Lvqg;->e:Ljava/util/concurrent/ScheduledFuture;

    .line 320
    .line 321
    goto :goto_2

    .line 322
    :cond_6
    move-object p1, p0

    .line 323
    check-cast p1, Lvqg;

    .line 324
    .line 325
    iget-object p1, p1, Lvqg;->a:Ljava/util/concurrent/ScheduledExecutorService;

    .line 326
    .line 327
    new-instance p2, Lviy;

    .line 328
    .line 329
    invoke-direct {p2, p0, v0}, Lviy;-><init>(Ljava/lang/Object;I)V

    .line 330
    .line 331
    .line 332
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 333
    .line 334
    check-cast p1, Lnpy;

    .line 335
    .line 336
    invoke-virtual {p1, p2, v4, v5, v0}, Lnpy;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 337
    .line 338
    .line 339
    move-result-object p1

    .line 340
    check-cast p0, Lvqg;

    .line 341
    .line 342
    iput-object p1, p0, Lvqg;->e:Ljava/util/concurrent/ScheduledFuture;

    .line 343
    .line 344
    :cond_7
    :goto_2
    monitor-exit p3
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 345
    :try_start_3
    monitor-exit p3
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 346
    goto :goto_7

    .line 347
    :goto_3
    :try_start_4
    monitor-exit p3
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 348
    :try_start_5
    throw p0

    .line 349
    :catchall_0
    move-exception p0

    .line 350
    goto :goto_3

    .line 351
    :goto_4
    monitor-exit p3
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 352
    throw p0

    .line 353
    :catchall_1
    move-exception p0

    .line 354
    goto :goto_4

    .line 355
    :cond_8
    :goto_5
    iget-object p1, p1, Lvqg;->f:Ljava/lang/Object;

    .line 356
    .line 357
    monitor-enter p1

    .line 358
    :try_start_6
    move-object p2, p0

    .line 359
    check-cast p2, Lvqg;

    .line 360
    .line 361
    iget-object p2, p2, Lvqg;->e:Ljava/util/concurrent/ScheduledFuture;

    .line 362
    .line 363
    if-eqz p2, :cond_9

    .line 364
    .line 365
    invoke-interface {p2}, Ljava/util/concurrent/ScheduledFuture;->isDone()Z

    .line 366
    .line 367
    .line 368
    move-result p2

    .line 369
    if-nez p2, :cond_9

    .line 370
    .line 371
    move-object p2, p0

    .line 372
    check-cast p2, Lvqg;

    .line 373
    .line 374
    iget-object p2, p2, Lvqg;->e:Ljava/util/concurrent/ScheduledFuture;

    .line 375
    .line 376
    invoke-interface {p2}, Ljava/util/concurrent/ScheduledFuture;->isCancelled()Z

    .line 377
    .line 378
    .line 379
    move-result p2

    .line 380
    if-eqz p2, :cond_a

    .line 381
    .line 382
    :cond_9
    move-object p2, p0

    .line 383
    check-cast p2, Lvqg;

    .line 384
    .line 385
    iget-object p2, p2, Lvqg;->a:Ljava/util/concurrent/ScheduledExecutorService;

    .line 386
    .line 387
    new-instance p3, Lviy;

    .line 388
    .line 389
    invoke-direct {p3, p0, v0}, Lviy;-><init>(Ljava/lang/Object;I)V

    .line 390
    .line 391
    .line 392
    move-object v0, p0

    .line 393
    check-cast v0, Lvqg;

    .line 394
    .line 395
    iget-wide v0, v0, Lvqg;->b:J

    .line 396
    .line 397
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 398
    .line 399
    check-cast p2, Lnpy;

    .line 400
    .line 401
    invoke-virtual {p2, p3, v0, v1, v2}, Lnpy;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 402
    .line 403
    .line 404
    move-result-object p2

    .line 405
    check-cast p0, Lvqg;

    .line 406
    .line 407
    iput-object p2, p0, Lvqg;->e:Ljava/util/concurrent/ScheduledFuture;

    .line 408
    .line 409
    :cond_a
    monitor-exit p1

    .line 410
    goto :goto_7

    .line 411
    :goto_6
    monitor-exit p1
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 412
    throw p0

    .line 413
    :catchall_2
    move-exception p0

    .line 414
    goto :goto_6

    .line 415
    :cond_b
    :goto_7
    return-void

    .line 416
    :goto_8
    :try_start_7
    monitor-exit p3
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 417
    throw p0

    .line 418
    :catchall_3
    move-exception p0

    .line 419
    goto :goto_8
.end method
