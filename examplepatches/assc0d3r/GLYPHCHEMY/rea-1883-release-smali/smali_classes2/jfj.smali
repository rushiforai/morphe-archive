.class public final synthetic Ljfj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Ljfk;

.field public final synthetic b:Ljava/util/List;

.field public final synthetic c:Ljex;


# direct methods
.method public synthetic constructor <init>(Ljfk;Ljava/util/List;Ljex;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljfj;->a:Ljfk;

    .line 5
    .line 6
    iput-object p2, p0, Ljfj;->b:Ljava/util/List;

    .line 7
    .line 8
    iput-object p3, p0, Ljfj;->c:Ljex;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 8

    .line 1
    check-cast p1, Lwyx;

    .line 2
    .line 3
    iget-object p1, p0, Ljfj;->b:Ljava/util/List;

    .line 4
    .line 5
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    sget-object p0, Lxed;->a:Lwyx;

    .line 12
    .line 13
    return-object p0

    .line 14
    :cond_0
    iget-object p0, p0, Ljfj;->c:Ljex;

    .line 15
    .line 16
    iget-boolean v0, p0, Ljex;->a:Z

    .line 17
    .line 18
    const/4 v1, 0x2

    .line 19
    const/4 v2, 0x1

    .line 20
    if-eq v2, v0, :cond_1

    .line 21
    .line 22
    const/4 v0, 0x3

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    move v0, v1

    .line 25
    :goto_0
    sget-object v3, Lzlb;->a:Lzlb;

    .line 26
    .line 27
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 28
    .line 29
    .line 30
    move-result-object v4

    .line 31
    invoke-virtual {v4, p1}, Laawz;->cn(Ljava/lang/Iterable;)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v4}, Laawz;->O()V

    .line 35
    .line 36
    .line 37
    iget-object p1, v4, Laawz;->b:Laaxe;

    .line 38
    .line 39
    check-cast p1, Lzlb;

    .line 40
    .line 41
    add-int/lit8 v0, v0, -0x1

    .line 42
    .line 43
    iput v0, p1, Lzlb;->d:I

    .line 44
    .line 45
    iget v5, p1, Lzlb;->b:I

    .line 46
    .line 47
    or-int/2addr v5, v2

    .line 48
    iput v5, p1, Lzlb;->b:I

    .line 49
    .line 50
    invoke-virtual {v4}, Laawz;->O()V

    .line 51
    .line 52
    .line 53
    iget-object p1, v4, Laawz;->b:Laaxe;

    .line 54
    .line 55
    check-cast p1, Lzlb;

    .line 56
    .line 57
    iput v0, p1, Lzlb;->e:I

    .line 58
    .line 59
    iget v0, p1, Lzlb;->b:I

    .line 60
    .line 61
    or-int/2addr v0, v1

    .line 62
    iput v0, p1, Lzlb;->b:I

    .line 63
    .line 64
    invoke-virtual {v4}, Laawz;->O()V

    .line 65
    .line 66
    .line 67
    iget-object p1, v4, Laawz;->b:Laaxe;

    .line 68
    .line 69
    check-cast p1, Lzlb;

    .line 70
    .line 71
    iget v0, p1, Lzlb;->b:I

    .line 72
    .line 73
    or-int/lit8 v0, v0, 0x10

    .line 74
    .line 75
    iput v0, p1, Lzlb;->b:I

    .line 76
    .line 77
    iput-boolean v2, p1, Lzlb;->f:Z

    .line 78
    .line 79
    invoke-virtual {v4}, Laawz;->O()V

    .line 80
    .line 81
    .line 82
    iget-object p1, v4, Laawz;->b:Laaxe;

    .line 83
    .line 84
    check-cast p1, Lzlb;

    .line 85
    .line 86
    iget v0, p1, Lzlb;->b:I

    .line 87
    .line 88
    or-int/lit8 v0, v0, 0x20

    .line 89
    .line 90
    iput v0, p1, Lzlb;->b:I

    .line 91
    .line 92
    iget-boolean v0, p0, Ljex;->c:Z

    .line 93
    .line 94
    iput-boolean v0, p1, Lzlb;->g:Z

    .line 95
    .line 96
    invoke-virtual {v4}, Laawz;->O()V

    .line 97
    .line 98
    .line 99
    iget-object p1, v4, Laawz;->b:Laaxe;

    .line 100
    .line 101
    check-cast p1, Lzlb;

    .line 102
    .line 103
    iget v0, p1, Lzlb;->b:I

    .line 104
    .line 105
    or-int/lit8 v0, v0, 0x40

    .line 106
    .line 107
    iput v0, p1, Lzlb;->b:I

    .line 108
    .line 109
    iget p0, p0, Ljex;->d:I

    .line 110
    .line 111
    iput p0, p1, Lzlb;->h:I

    .line 112
    .line 113
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    check-cast p0, Lzlb;

    .line 118
    .line 119
    const-string p1, "EmojiSearchJniImpl.java"

    .line 120
    .line 121
    sget-object v0, Lzlc;->a:Lzlc;

    .line 122
    .line 123
    sget-boolean v1, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->b:Z

    .line 124
    .line 125
    if-nez v1, :cond_2

    .line 126
    .line 127
    sget-object p0, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->a:Lxhg;

    .line 128
    .line 129
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    check-cast p0, Lxhd;

    .line 134
    .line 135
    const-string v1, "com/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl"

    .line 136
    .line 137
    const-string v2, "search"

    .line 138
    .line 139
    const/16 v3, 0xbf

    .line 140
    .line 141
    invoke-interface {p0, v1, v2, v3, p1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    check-cast p0, Lxhd;

    .line 146
    .line 147
    const-string p1, "search() called before native library loaded."

    .line 148
    .line 149
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    goto/16 :goto_4

    .line 153
    .line 154
    :cond_2
    iget-object v1, p0, Lzlb;->c:Laaxu;

    .line 155
    .line 156
    new-instance v4, Ljava/util/ArrayList;

    .line 157
    .line 158
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 159
    .line 160
    .line 161
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 162
    .line 163
    .line 164
    move-result-object v1

    .line 165
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 166
    .line 167
    .line 168
    move-result v5

    .line 169
    if-eqz v5, :cond_4

    .line 170
    .line 171
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    move-result-object v5

    .line 175
    check-cast v5, Ljava/lang/String;

    .line 176
    .line 177
    sget-object v6, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 178
    .line 179
    invoke-virtual {v5, v6}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 180
    .line 181
    .line 182
    move-result-object v5

    .line 183
    invoke-virtual {v5}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 184
    .line 185
    .line 186
    move-result-object v5

    .line 187
    const-string v6, "\\s+"

    .line 188
    .line 189
    const-string v7, " "

    .line 190
    .line 191
    invoke-virtual {v5, v6, v7}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 192
    .line 193
    .line 194
    move-result-object v5

    .line 195
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 196
    .line 197
    .line 198
    move-result v6

    .line 199
    if-nez v6, :cond_3

    .line 200
    .line 201
    invoke-interface {v4, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 202
    .line 203
    .line 204
    :cond_3
    goto :goto_1

    .line 205
    :cond_4
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 206
    .line 207
    .line 208
    move-result v1

    .line 209
    if-nez v1, :cond_8

    .line 210
    .line 211
    invoke-virtual {v3, p0}, Laaxe;->o(Laaxe;)Laawz;

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    invoke-virtual {p0}, Laawz;->O()V

    .line 216
    .line 217
    .line 218
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 219
    .line 220
    check-cast v1, Lzlb;

    .line 221
    .line 222
    sget-object v3, Laayr;->a:Laayr;

    .line 223
    .line 224
    iput-object v3, v1, Lzlb;->c:Laaxu;

    .line 225
    .line 226
    invoke-virtual {p0, v4}, Laawz;->cn(Ljava/lang/Iterable;)V

    .line 227
    .line 228
    .line 229
    invoke-virtual {p0}, Laawz;->O()V

    .line 230
    .line 231
    .line 232
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 233
    .line 234
    check-cast v1, Lzlb;

    .line 235
    .line 236
    iget v3, v1, Lzlb;->b:I

    .line 237
    .line 238
    or-int/lit8 v3, v3, 0x10

    .line 239
    .line 240
    iput v3, v1, Lzlb;->b:I

    .line 241
    .line 242
    iput-boolean v2, v1, Lzlb;->f:Z

    .line 243
    .line 244
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 245
    .line 246
    .line 247
    move-result-object p0

    .line 248
    check-cast p0, Lzlb;

    .line 249
    .line 250
    sget-object v1, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->c:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 251
    .line 252
    invoke-virtual {v1}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 253
    .line 254
    .line 255
    move-result-object v2

    .line 256
    invoke-virtual {v2}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->lock()V

    .line 257
    .line 258
    .line 259
    :try_start_0
    sget-object v2, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->e:Ljava/util/Set;

    .line 260
    .line 261
    invoke-interface {v2}, Ljava/util/Set;->isEmpty()Z

    .line 262
    .line 263
    .line 264
    move-result v2

    .line 265
    if-eqz v2, :cond_5

    .line 266
    .line 267
    sget-object p0, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->a:Lxhg;

    .line 268
    .line 269
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 270
    .line 271
    .line 272
    move-result-object p0

    .line 273
    check-cast p0, Lxhd;

    .line 274
    .line 275
    const-string v2, "com/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl"

    .line 276
    .line 277
    const-string v3, "search"

    .line 278
    .line 279
    const/16 v4, 0xcf

    .line 280
    .line 281
    invoke-interface {p0, v2, v3, v4, p1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 282
    .line 283
    .line 284
    move-result-object p0

    .line 285
    check-cast p0, Lxhd;

    .line 286
    .line 287
    const-string p1, "No data file is loaded."

    .line 288
    .line 289
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 290
    .line 291
    .line 292
    invoke-virtual {v1}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 293
    .line 294
    .line 295
    move-result-object p0

    .line 296
    goto :goto_3

    .line 297
    :cond_5
    :try_start_1
    sget-object v2, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->d:Ljava/util/HashMap;

    .line 298
    .line 299
    monitor-enter v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 300
    :try_start_2
    invoke-virtual {v2, p0}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 301
    .line 302
    .line 303
    move-result-object v3

    .line 304
    check-cast v3, Lzlc;

    .line 305
    .line 306
    if-eqz v3, :cond_6

    .line 307
    .line 308
    monitor-exit v2
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 309
    invoke-virtual {v1}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 310
    .line 311
    .line 312
    move-result-object p0

    .line 313
    invoke-virtual {p0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->unlock()V

    .line 314
    .line 315
    .line 316
    move-object v0, v3

    .line 317
    goto :goto_4

    .line 318
    :cond_6
    :try_start_3
    monitor-exit v2
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 319
    :try_start_4
    invoke-virtual {p0}, Laavp;->j()[B

    .line 320
    .line 321
    .line 322
    move-result-object v1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 323
    :try_start_5
    invoke-static {v1}, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->nativeSearch([B)[B

    .line 324
    .line 325
    .line 326
    move-result-object v1

    .line 327
    if-eqz v1, :cond_7

    .line 328
    .line 329
    invoke-static {}, Laawt;->a()Laawt;

    .line 330
    .line 331
    .line 332
    move-result-object v2

    .line 333
    sget-object v3, Lzlc;->a:Lzlc;

    .line 334
    .line 335
    invoke-static {v3, v1, v2}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 336
    .line 337
    .line 338
    move-result-object v1

    .line 339
    check-cast v1, Lzlc;
    :try_end_5
    .catch Laaya; {:try_start_5 .. :try_end_5} :catch_0
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 340
    .line 341
    move-object v0, v1

    .line 342
    goto :goto_2

    .line 343
    :catch_0
    move-exception v1

    .line 344
    :try_start_6
    sget-object v2, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->a:Lxhg;

    .line 345
    .line 346
    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    .line 347
    .line 348
    .line 349
    move-result-object v2

    .line 350
    check-cast v2, Lxhd;

    .line 351
    .line 352
    invoke-interface {v2, v1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 353
    .line 354
    .line 355
    move-result-object v1

    .line 356
    check-cast v1, Lxhd;

    .line 357
    .line 358
    const-string v2, "com/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl"

    .line 359
    .line 360
    const-string v3, "search"

    .line 361
    .line 362
    const/16 v4, 0xe2

    .line 363
    .line 364
    invoke-interface {v1, v2, v3, v4, p1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 365
    .line 366
    .line 367
    move-result-object p1

    .line 368
    check-cast p1, Lxhd;

    .line 369
    .line 370
    const-string v1, "Failed to parse emoji search response"

    .line 371
    .line 372
    invoke-interface {p1, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 373
    .line 374
    .line 375
    :cond_7
    :goto_2
    sget-object p1, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->d:Ljava/util/HashMap;

    .line 376
    .line 377
    monitor-enter p1
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 378
    :try_start_7
    invoke-virtual {p1}, Ljava/util/HashMap;->clear()V

    .line 379
    .line 380
    .line 381
    invoke-virtual {p1, p0, v0}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 382
    .line 383
    .line 384
    monitor-exit p1
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 385
    sget-object p0, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->c:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 386
    .line 387
    invoke-virtual {p0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 388
    .line 389
    .line 390
    move-result-object p0

    .line 391
    :goto_3
    invoke-virtual {p0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->unlock()V

    .line 392
    .line 393
    .line 394
    :cond_8
    :goto_4
    iget-object p0, v0, Lzlc;->b:Laaxu;

    .line 395
    .line 396
    new-instance p1, Limw;

    .line 397
    .line 398
    const/16 v0, 0x13

    .line 399
    .line 400
    invoke-direct {p1, v0}, Limw;-><init>(I)V

    .line 401
    .line 402
    .line 403
    invoke-static {p0, p1}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 404
    .line 405
    .line 406
    move-result-object p0

    .line 407
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 408
    .line 409
    .line 410
    move-result-object p0

    .line 411
    return-object p0

    .line 412
    :goto_5
    :try_start_8
    monitor-exit p1
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    .line 413
    :try_start_9
    throw p0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_2

    .line 414
    :catchall_0
    move-exception p0

    .line 415
    goto :goto_5

    .line 416
    :goto_6
    :try_start_a
    monitor-exit v2
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_1

    .line 417
    :try_start_b
    throw p0
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_2

    .line 418
    :catchall_1
    move-exception p0

    .line 419
    goto :goto_6

    .line 420
    :catchall_2
    move-exception p0

    .line 421
    sget-object p1, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->c:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 422
    .line 423
    invoke-virtual {p1}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 424
    .line 425
    .line 426
    move-result-object p1

    .line 427
    invoke-virtual {p1}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->unlock()V

    .line 428
    .line 429
    .line 430
    throw p0
.end method
