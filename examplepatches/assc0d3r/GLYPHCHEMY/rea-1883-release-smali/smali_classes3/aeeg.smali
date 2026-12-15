.class public final synthetic Laeeg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laees;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Laeeg;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Laeeg;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 14

    .line 1
    iget v0, p0, Laeeg;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0xa

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    if-eqz v0, :cond_13

    .line 8
    .line 9
    if-eq v0, v3, :cond_12

    .line 10
    .line 11
    const/4 v4, 0x2

    .line 12
    const/4 v5, 0x0

    .line 13
    if-eq v0, v4, :cond_8

    .line 14
    .line 15
    const/4 v1, 0x3

    .line 16
    if-eq v0, v1, :cond_7

    .line 17
    .line 18
    iget-object v7, p0, Laeeg;->a:Ljava/lang/Object;

    .line 19
    .line 20
    const/4 p0, 0x4

    .line 21
    if-eq v0, p0, :cond_0

    .line 22
    .line 23
    check-cast v7, Laeep;

    .line 24
    .line 25
    iget-object v0, v7, Laeep;->d:Laeer;

    .line 26
    .line 27
    iget-object v1, v0, Laeer;->g:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 28
    .line 29
    invoke-virtual {v1, v3, p0}, Ljava/util/concurrent/atomic/AtomicInteger;->compareAndSet(II)Z

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    if-eqz p0, :cond_15

    .line 34
    .line 35
    iget-object p0, v7, Laeep;->a:Laefd;

    .line 36
    .line 37
    iget-object v1, v0, Laeer;->o:Laeez;

    .line 38
    .line 39
    invoke-virtual {p0, v0, v1}, Laefd;->onResponseStarted(Lorg/chromium/net/UrlRequest;Lorg/chromium/net/UrlResponseInfo;)V

    .line 40
    .line 41
    .line 42
    return-void

    .line 43
    :cond_0
    move-object p0, v7

    .line 44
    check-cast p0, Laeer;

    .line 45
    .line 46
    iget-object v0, p0, Laeer;->q:Ljava/net/HttpURLConnection;

    .line 47
    .line 48
    if-eqz v0, :cond_15

    .line 49
    .line 50
    new-instance v0, Ljava/util/ArrayList;

    .line 51
    .line 52
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 53
    .line 54
    .line 55
    const-string v1, "http/1.1"

    .line 56
    .line 57
    move-object v13, v1

    .line 58
    move v1, v2

    .line 59
    :goto_0
    iget-object v6, p0, Laeer;->q:Ljava/net/HttpURLConnection;

    .line 60
    .line 61
    invoke-virtual {v6, v1}, Ljava/net/HttpURLConnection;->getHeaderFieldKey(I)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v6

    .line 65
    if-eqz v6, :cond_3

    .line 66
    .line 67
    const-string v8, "X-Android-Selected-Transport"

    .line 68
    .line 69
    invoke-virtual {v8, v6}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 70
    .line 71
    .line 72
    move-result v8

    .line 73
    if-eqz v8, :cond_1

    .line 74
    .line 75
    iget-object v8, p0, Laeer;->q:Ljava/net/HttpURLConnection;

    .line 76
    .line 77
    invoke-virtual {v8, v1}, Ljava/net/HttpURLConnection;->getHeaderField(I)Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v8

    .line 81
    move-object v13, v8

    .line 82
    :cond_1
    const-string v8, "X-Android"

    .line 83
    .line 84
    invoke-virtual {v6, v8}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 85
    .line 86
    .line 87
    move-result v8

    .line 88
    if-nez v8, :cond_2

    .line 89
    .line 90
    new-instance v8, Ljava/util/AbstractMap$SimpleEntry;

    .line 91
    .line 92
    iget-object v9, p0, Laeer;->q:Ljava/net/HttpURLConnection;

    .line 93
    .line 94
    invoke-virtual {v9, v1}, Ljava/net/HttpURLConnection;->getHeaderField(I)Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object v9

    .line 98
    invoke-direct {v8, v6, v9}, Ljava/util/AbstractMap$SimpleEntry;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 99
    .line 100
    .line 101
    invoke-interface {v0, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 102
    .line 103
    .line 104
    :cond_2
    add-int/lit8 v1, v1, 0x1

    .line 105
    .line 106
    goto :goto_0

    .line 107
    :cond_3
    iget-object v1, p0, Laeer;->q:Ljava/net/HttpURLConnection;

    .line 108
    .line 109
    invoke-virtual {v1}, Ljava/net/HttpURLConnection;->getResponseCode()I

    .line 110
    .line 111
    .line 112
    move-result v10

    .line 113
    iget-object v1, p0, Laeer;->f:Ljava/util/List;

    .line 114
    .line 115
    new-instance v8, Laeez;

    .line 116
    .line 117
    new-instance v9, Ljava/util/ArrayList;

    .line 118
    .line 119
    invoke-direct {v9, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 120
    .line 121
    .line 122
    iget-object v1, p0, Laeer;->q:Ljava/net/HttpURLConnection;

    .line 123
    .line 124
    invoke-virtual {v1}, Ljava/net/HttpURLConnection;->getResponseMessage()Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object v11

    .line 128
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 129
    .line 130
    .line 131
    move-result-object v12

    .line 132
    invoke-direct/range {v8 .. v13}, Laeez;-><init>(Ljava/util/List;ILjava/lang/String;Ljava/util/List;Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    const/16 v0, 0x12c

    .line 136
    .line 137
    const/16 v1, 0x190

    .line 138
    .line 139
    if-lt v10, v0, :cond_4

    .line 140
    .line 141
    if-ge v10, v1, :cond_4

    .line 142
    .line 143
    invoke-virtual {v8}, Laeez;->getAllHeaders()Ljava/util/Map;

    .line 144
    .line 145
    .line 146
    move-result-object v0

    .line 147
    const-string v6, "location"

    .line 148
    .line 149
    invoke-interface {v0, v6}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    check-cast v0, Ljava/util/List;

    .line 154
    .line 155
    if-eqz v0, :cond_4

    .line 156
    .line 157
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object v0

    .line 161
    check-cast v0, Ljava/lang/String;

    .line 162
    .line 163
    new-instance v6, Lwhj;

    .line 164
    .line 165
    const/16 v10, 0xf

    .line 166
    .line 167
    const/4 v11, 0x0

    .line 168
    move-object v9, v8

    .line 169
    move-object v8, v0

    .line 170
    invoke-direct/range {v6 .. v11}, Lwhj;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 171
    .line 172
    .line 173
    invoke-virtual {p0, v3, v4, v6}, Laeer;->j(IILjava/lang/Runnable;)V

    .line 174
    .line 175
    .line 176
    return-void

    .line 177
    :cond_4
    iput-object v8, p0, Laeer;->o:Laeez;

    .line 178
    .line 179
    invoke-virtual {p0}, Laeer;->e()V

    .line 180
    .line 181
    .line 182
    if-lt v10, v1, :cond_6

    .line 183
    .line 184
    iget-object v0, p0, Laeer;->q:Ljava/net/HttpURLConnection;

    .line 185
    .line 186
    invoke-virtual {v0}, Ljava/net/HttpURLConnection;->getErrorStream()Ljava/io/InputStream;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    if-eqz v0, :cond_5

    .line 191
    .line 192
    invoke-static {v0}, Laeec;->a(Ljava/io/InputStream;)Ljava/nio/channels/ReadableByteChannel;

    .line 193
    .line 194
    .line 195
    move-result-object v5

    .line 196
    :cond_5
    iput-object v5, p0, Laeer;->n:Ljava/nio/channels/ReadableByteChannel;

    .line 197
    .line 198
    iget-object p0, p0, Laeer;->b:Laeep;

    .line 199
    .line 200
    invoke-virtual {p0}, Laeep;->d()V

    .line 201
    .line 202
    .line 203
    return-void

    .line 204
    :cond_6
    iget-object v0, p0, Laeer;->q:Ljava/net/HttpURLConnection;

    .line 205
    .line 206
    invoke-virtual {v0}, Ljava/net/HttpURLConnection;->getInputStream()Ljava/io/InputStream;

    .line 207
    .line 208
    .line 209
    move-result-object v0

    .line 210
    invoke-static {v0}, Laeec;->a(Ljava/io/InputStream;)Ljava/nio/channels/ReadableByteChannel;

    .line 211
    .line 212
    .line 213
    move-result-object v0

    .line 214
    iput-object v0, p0, Laeer;->n:Ljava/nio/channels/ReadableByteChannel;

    .line 215
    .line 216
    iget-object p0, p0, Laeer;->b:Laeep;

    .line 217
    .line 218
    invoke-virtual {p0}, Laeep;->d()V

    .line 219
    .line 220
    .line 221
    return-void

    .line 222
    :cond_7
    iget-object p0, p0, Laeeg;->a:Ljava/lang/Object;

    .line 223
    .line 224
    check-cast p0, Lorg/chromium/net/UploadDataProvider;

    .line 225
    .line 226
    invoke-virtual {p0}, Lorg/chromium/net/UploadDataProvider;->close()V

    .line 227
    .line 228
    .line 229
    return-void

    .line 230
    :cond_8
    iget-object p0, p0, Laeeg;->a:Ljava/lang/Object;

    .line 231
    .line 232
    move-object v7, p0

    .line 233
    check-cast v7, Laeer;

    .line 234
    .line 235
    iget-object p0, v7, Laeer;->g:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 236
    .line 237
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 238
    .line 239
    .line 240
    move-result p0

    .line 241
    const/16 v0, 0x8

    .line 242
    .line 243
    if-eq p0, v0, :cond_15

    .line 244
    .line 245
    new-instance p0, Ljava/net/URL;

    .line 246
    .line 247
    iget-object v0, v7, Laeer;->m:Ljava/lang/String;

    .line 248
    .line 249
    invoke-direct {p0, v0}, Ljava/net/URL;-><init>(Ljava/lang/String;)V

    .line 250
    .line 251
    .line 252
    iget-object v0, v7, Laeer;->q:Ljava/net/HttpURLConnection;

    .line 253
    .line 254
    if-eqz v0, :cond_9

    .line 255
    .line 256
    invoke-virtual {v0}, Ljava/net/HttpURLConnection;->disconnect()V

    .line 257
    .line 258
    .line 259
    iput-object v5, v7, Laeer;->q:Ljava/net/HttpURLConnection;

    .line 260
    .line 261
    :cond_9
    iget-wide v8, v7, Laeer;->u:J

    .line 262
    .line 263
    const-wide/16 v10, -0x1

    .line 264
    .line 265
    cmp-long v0, v8, v10

    .line 266
    .line 267
    if-nez v0, :cond_a

    .line 268
    .line 269
    invoke-virtual {p0}, Ljava/net/URL;->openConnection()Ljava/net/URLConnection;

    .line 270
    .line 271
    .line 272
    move-result-object p0

    .line 273
    check-cast p0, Ljava/net/HttpURLConnection;

    .line 274
    .line 275
    iput-object p0, v7, Laeer;->q:Ljava/net/HttpURLConnection;

    .line 276
    .line 277
    goto :goto_3

    .line 278
    :cond_a
    iget-object v0, v7, Laeer;->r:Laeee;

    .line 279
    .line 280
    iget-object v0, v0, Laeee;->d:Landroid/content/Context;

    .line 281
    .line 282
    const-string v4, "connectivity"

    .line 283
    .line 284
    invoke-virtual {v0, v4}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 285
    .line 286
    .line 287
    move-result-object v0

    .line 288
    check-cast v0, Landroid/net/ConnectivityManager;

    .line 289
    .line 290
    invoke-virtual {v0}, Landroid/net/ConnectivityManager;->getAllNetworks()[Landroid/net/Network;

    .line 291
    .line 292
    .line 293
    move-result-object v0

    .line 294
    array-length v4, v0

    .line 295
    move v6, v2

    .line 296
    :goto_1
    if-ge v6, v4, :cond_c

    .line 297
    .line 298
    aget-object v10, v0, v6

    .line 299
    .line 300
    invoke-virtual {v10}, Landroid/net/Network;->getNetworkHandle()J

    .line 301
    .line 302
    .line 303
    move-result-wide v11

    .line 304
    cmp-long v11, v11, v8

    .line 305
    .line 306
    if-nez v11, :cond_b

    .line 307
    .line 308
    move-object v5, v10

    .line 309
    goto :goto_2

    .line 310
    :cond_b
    add-int/lit8 v6, v6, 0x1

    .line 311
    .line 312
    goto :goto_1

    .line 313
    :cond_c
    :goto_2
    if-eqz v5, :cond_11

    .line 314
    .line 315
    invoke-virtual {v5, p0}, Landroid/net/Network;->openConnection(Ljava/net/URL;)Ljava/net/URLConnection;

    .line 316
    .line 317
    .line 318
    move-result-object p0

    .line 319
    check-cast p0, Ljava/net/HttpURLConnection;

    .line 320
    .line 321
    iput-object p0, v7, Laeer;->q:Ljava/net/HttpURLConnection;

    .line 322
    .line 323
    :goto_3
    iget-object p0, v7, Laeer;->q:Ljava/net/HttpURLConnection;

    .line 324
    .line 325
    invoke-virtual {p0, v2}, Ljava/net/HttpURLConnection;->setInstanceFollowRedirects(Z)V

    .line 326
    .line 327
    .line 328
    iget-object p0, v7, Laeer;->e:Ljava/util/Map;

    .line 329
    .line 330
    const-string v0, "User-Agent"

    .line 331
    .line 332
    invoke-interface {p0, v0}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 333
    .line 334
    .line 335
    move-result v4

    .line 336
    if-nez v4, :cond_d

    .line 337
    .line 338
    iget-object v4, v7, Laeer;->d:Ljava/lang/String;

    .line 339
    .line 340
    invoke-interface {p0, v0, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 341
    .line 342
    .line 343
    :cond_d
    invoke-interface {p0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 344
    .line 345
    .line 346
    move-result-object p0

    .line 347
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 348
    .line 349
    .line 350
    move-result-object p0

    .line 351
    :goto_4
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 352
    .line 353
    .line 354
    move-result v0

    .line 355
    if-eqz v0, :cond_e

    .line 356
    .line 357
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 358
    .line 359
    .line 360
    move-result-object v0

    .line 361
    check-cast v0, Ljava/util/Map$Entry;

    .line 362
    .line 363
    iget-object v4, v7, Laeer;->q:Ljava/net/HttpURLConnection;

    .line 364
    .line 365
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 366
    .line 367
    .line 368
    move-result-object v5

    .line 369
    check-cast v5, Ljava/lang/String;

    .line 370
    .line 371
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 372
    .line 373
    .line 374
    move-result-object v0

    .line 375
    check-cast v0, Ljava/lang/String;

    .line 376
    .line 377
    invoke-virtual {v4, v5, v0}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V

    .line 378
    .line 379
    .line 380
    goto :goto_4

    .line 381
    :cond_e
    iget-object p0, v7, Laeer;->q:Ljava/net/HttpURLConnection;

    .line 382
    .line 383
    iget-object v0, v7, Laeer;->i:Ljava/lang/String;

    .line 384
    .line 385
    invoke-virtual {p0, v0}, Ljava/net/HttpURLConnection;->setRequestMethod(Ljava/lang/String;)V

    .line 386
    .line 387
    .line 388
    iget-object v11, v7, Laeer;->j:Laefc;

    .line 389
    .line 390
    if-eqz v11, :cond_10

    .line 391
    .line 392
    iget-object v8, v7, Laeer;->k:Ljava/util/concurrent/Executor;

    .line 393
    .line 394
    iget-object v9, v7, Laeer;->c:Ljava/util/concurrent/Executor;

    .line 395
    .line 396
    new-instance v6, Laeej;

    .line 397
    .line 398
    iget-object v10, v7, Laeer;->q:Ljava/net/HttpURLConnection;

    .line 399
    .line 400
    invoke-direct/range {v6 .. v11}, Laeej;-><init>(Laeer;Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;Ljava/net/HttpURLConnection;Laefc;)V

    .line 401
    .line 402
    .line 403
    iput-object v6, v7, Laeer;->y:Laeej;

    .line 404
    .line 405
    iget-object p0, v7, Laeer;->y:Laeej;

    .line 406
    .line 407
    iget-object v0, v7, Laeer;->f:Ljava/util/List;

    .line 408
    .line 409
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 410
    .line 411
    .line 412
    move-result v0

    .line 413
    if-ne v0, v3, :cond_f

    .line 414
    .line 415
    move v2, v3

    .line 416
    :cond_f
    new-instance v0, Laeeh;

    .line 417
    .line 418
    invoke-direct {v0, p0, v2, v3}, Laeeh;-><init>(Laeej;ZI)V

    .line 419
    .line 420
    .line 421
    const-string v1, "start"

    .line 422
    .line 423
    invoke-virtual {p0, v0, v1}, Laeej;->a(Laees;Ljava/lang/String;)V

    .line 424
    .line 425
    .line 426
    goto :goto_5

    .line 427
    :cond_10
    iput v1, v7, Laeer;->l:I

    .line 428
    .line 429
    iget-object p0, v7, Laeer;->q:Ljava/net/HttpURLConnection;

    .line 430
    .line 431
    invoke-virtual {p0}, Ljava/net/HttpURLConnection;->connect()V

    .line 432
    .line 433
    .line 434
    invoke-virtual {v7}, Laeer;->g()V

    .line 435
    .line 436
    .line 437
    goto :goto_5

    .line 438
    :cond_11
    new-instance p0, Laeeu;

    .line 439
    .line 440
    invoke-direct {p0}, Laeeu;-><init>()V

    .line 441
    .line 442
    .line 443
    throw p0

    .line 444
    :cond_12
    iget-object p0, p0, Laeeg;->a:Ljava/lang/Object;

    .line 445
    .line 446
    move-object v0, p0

    .line 447
    check-cast v0, Laeej;

    .line 448
    .line 449
    iget-object v1, v0, Laeej;->d:Ljava/nio/ByteBuffer;

    .line 450
    .line 451
    iget-object v2, v0, Laeej;->c:Laefc;

    .line 452
    .line 453
    move-object v4, p0

    .line 454
    check-cast v4, Lorg/chromium/net/UploadDataSink;

    .line 455
    .line 456
    invoke-virtual {v2, v4, v1}, Laefc;->read(Lorg/chromium/net/UploadDataSink;Ljava/nio/ByteBuffer;)V

    .line 457
    .line 458
    .line 459
    new-instance v1, Laeek;

    .line 460
    .line 461
    invoke-direct {v1, p0, v3}, Laeek;-><init>(Ljava/lang/Object;I)V

    .line 462
    .line 463
    .line 464
    iget-object p0, v0, Laeej;->b:Ljava/util/concurrent/Executor;

    .line 465
    .line 466
    invoke-interface {p0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 467
    .line 468
    .line 469
    goto :goto_5

    .line 470
    :cond_13
    iget-object p0, p0, Laeeg;->a:Ljava/lang/Object;

    .line 471
    .line 472
    check-cast p0, Laeej;

    .line 473
    .line 474
    iget-object v0, p0, Laeej;->i:Ljava/nio/channels/WritableByteChannel;

    .line 475
    .line 476
    if-nez v0, :cond_14

    .line 477
    .line 478
    iget-object v0, p0, Laeej;->k:Laeer;

    .line 479
    .line 480
    iput v1, v0, Laeer;->l:I

    .line 481
    .line 482
    iget-object v1, p0, Laeej;->h:Ljava/net/HttpURLConnection;

    .line 483
    .line 484
    invoke-virtual {v1, v3}, Ljava/net/HttpURLConnection;->setDoOutput(Z)V

    .line 485
    .line 486
    .line 487
    invoke-virtual {v1}, Ljava/net/HttpURLConnection;->connect()V

    .line 488
    .line 489
    .line 490
    const/16 v3, 0xc

    .line 491
    .line 492
    iput v3, v0, Laeer;->l:I

    .line 493
    .line 494
    invoke-virtual {v1}, Ljava/net/HttpURLConnection;->getOutputStream()Ljava/io/OutputStream;

    .line 495
    .line 496
    .line 497
    move-result-object v0

    .line 498
    iput-object v0, p0, Laeej;->j:Ljava/io/OutputStream;

    .line 499
    .line 500
    iget-object v0, p0, Laeej;->j:Ljava/io/OutputStream;

    .line 501
    .line 502
    invoke-static {v0}, Ljava/nio/channels/Channels;->newChannel(Ljava/io/OutputStream;)Ljava/nio/channels/WritableByteChannel;

    .line 503
    .line 504
    .line 505
    move-result-object v0

    .line 506
    iput-object v0, p0, Laeej;->i:Ljava/nio/channels/WritableByteChannel;

    .line 507
    .line 508
    :cond_14
    iget-object v0, p0, Laeej;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 509
    .line 510
    invoke-virtual {v0, v2}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 511
    .line 512
    .line 513
    invoke-virtual {p0}, Laeej;->b()V

    .line 514
    .line 515
    .line 516
    :cond_15
    :goto_5
    return-void
.end method
