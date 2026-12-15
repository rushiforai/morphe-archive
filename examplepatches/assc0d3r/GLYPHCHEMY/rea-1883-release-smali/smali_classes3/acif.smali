.class public final Lacif;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lacii;

.field public final b:Lzws;


# direct methods
.method public constructor <init>(Lacii;Lzws;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lacif;->a:Lacii;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    const-string p1, "savedListener"

    .line 10
    .line 11
    invoke-static {p2, p1}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    iput-object p2, p0, Lacif;->b:Lzws;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 27

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    const-string v2, "serviceConfig"

    .line 4
    .line 5
    sget-object v0, Lacii;->b:Ljava/util/logging/Logger;

    .line 6
    .line 7
    sget-object v3, Ljava/util/logging/Level;->FINER:Ljava/util/logging/Level;

    .line 8
    .line 9
    invoke-virtual {v0, v3}, Ljava/util/logging/Logger;->isLoggable(Ljava/util/logging/Level;)Z

    .line 10
    .line 11
    .line 12
    move-result v3

    .line 13
    const-string v4, "run"

    .line 14
    .line 15
    const-string v5, "io.grpc.internal.DnsNameResolver$Resolve"

    .line 16
    .line 17
    if-eqz v3, :cond_0

    .line 18
    .line 19
    iget-object v3, v1, Lacif;->a:Lacii;

    .line 20
    .line 21
    sget-object v6, Ljava/util/logging/Level;->FINER:Ljava/util/logging/Level;

    .line 22
    .line 23
    iget-object v3, v3, Lacii;->j:Ljava/lang/String;

    .line 24
    .line 25
    const-string v7, "Attempting DNS resolution of "

    .line 26
    .line 27
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    invoke-virtual {v7, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    invoke-virtual {v0, v6, v5, v4, v3}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    :cond_0
    const/16 v3, 0x10

    .line 39
    .line 40
    const/4 v6, 0x1

    .line 41
    const/4 v8, 0x0

    .line 42
    :try_start_0
    iget-object v9, v1, Lacif;->a:Lacii;

    .line 43
    .line 44
    iget-object v10, v9, Lacii;->j:Ljava/lang/String;

    .line 45
    .line 46
    iget v11, v9, Lacii;->k:I

    .line 47
    .line 48
    invoke-static {v10, v11}, Ljava/net/InetSocketAddress;->createUnresolved(Ljava/lang/String;I)Ljava/net/InetSocketAddress;

    .line 49
    .line 50
    .line 51
    move-result-object v12

    .line 52
    instance-of v13, v12, Ljava/net/InetSocketAddress;

    .line 53
    .line 54
    if-nez v13, :cond_1

    .line 55
    .line 56
    move-object v12, v8

    .line 57
    goto :goto_0

    .line 58
    :cond_1
    invoke-static {v12}, Lacmi;->a(Ljava/net/InetSocketAddress;)Laccy;

    .line 59
    .line 60
    .line 61
    move-result-object v12

    .line 62
    :goto_0
    if-eqz v12, :cond_2

    .line 63
    .line 64
    new-instance v13, Labzv;

    .line 65
    .line 66
    invoke-direct {v13, v12}, Labzv;-><init>(Ljava/net/SocketAddress;)V

    .line 67
    .line 68
    .line 69
    goto :goto_1

    .line 70
    :cond_2
    move-object v13, v8

    .line 71
    :goto_1
    if-eqz v13, :cond_4

    .line 72
    .line 73
    sget-object v2, Ljava/util/logging/Level;->FINER:Ljava/util/logging/Level;

    .line 74
    .line 75
    invoke-virtual {v0, v2}, Ljava/util/logging/Logger;->isLoggable(Ljava/util/logging/Level;)Z

    .line 76
    .line 77
    .line 78
    move-result v2

    .line 79
    if-eqz v2, :cond_3

    .line 80
    .line 81
    sget-object v2, Ljava/util/logging/Level;->FINER:Ljava/util/logging/Level;

    .line 82
    .line 83
    const-string v9, "Using proxy address "

    .line 84
    .line 85
    invoke-static {v13, v9}, Ldkc;->l(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v9

    .line 89
    invoke-virtual {v0, v2, v5, v4, v9}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    :cond_3
    sget-object v0, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 93
    .line 94
    sget-object v0, Labyv;->a:Labyv;

    .line 95
    .line 96
    invoke-static {v13}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    .line 97
    .line 98
    .line 99
    move-result-object v2

    .line 100
    new-instance v4, Lacdi;

    .line 101
    .line 102
    invoke-direct {v4, v8, v2}, Lacdi;-><init>(Lacdg;Ljava/lang/Object;)V

    .line 103
    .line 104
    .line 105
    new-instance v2, Lacco;

    .line 106
    .line 107
    invoke-direct {v2, v4, v0, v8}, Lacco;-><init>(Lacdi;Labyv;Laccm;)V

    .line 108
    .line 109
    .line 110
    move-object v8, v2

    .line 111
    const/16 v20, 0x0

    .line 112
    .line 113
    goto/16 :goto_18

    .line 114
    .line 115
    :cond_4
    sget-object v0, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 116
    .line 117
    sget-object v4, Labyv;->a:Labyv;
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_b
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 118
    .line 119
    :try_start_1
    iget v0, v9, Lacii;->r:I

    .line 120
    .line 121
    invoke-static {v10}, Ljava/net/InetAddress;->getAllByName(Ljava/lang/String;)[Ljava/net/InetAddress;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    invoke-static {v0}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 130
    .line 131
    .line 132
    move-result-object v0

    .line 133
    new-instance v5, Ljava/util/ArrayList;

    .line 134
    .line 135
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 136
    .line 137
    .line 138
    move-result v10

    .line 139
    invoke-direct {v5, v10}, Ljava/util/ArrayList;-><init>(I)V

    .line 140
    .line 141
    .line 142
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 143
    .line 144
    .line 145
    move-result-object v0

    .line 146
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 147
    .line 148
    .line 149
    move-result v10

    .line 150
    if-eqz v10, :cond_5

    .line 151
    .line 152
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 153
    .line 154
    .line 155
    move-result-object v10

    .line 156
    check-cast v10, Ljava/net/InetAddress;

    .line 157
    .line 158
    new-instance v12, Labzv;

    .line 159
    .line 160
    new-instance v13, Ljava/net/InetSocketAddress;

    .line 161
    .line 162
    invoke-direct {v13, v10, v11}, Ljava/net/InetSocketAddress;-><init>(Ljava/net/InetAddress;I)V

    .line 163
    .line 164
    .line 165
    invoke-direct {v12, v13}, Labzv;-><init>(Ljava/net/SocketAddress;)V

    .line 166
    .line 167
    .line 168
    invoke-interface {v5, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 169
    .line 170
    .line 171
    goto :goto_2

    .line 172
    :cond_5
    invoke-static {v5}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    new-instance v5, Lacdi;

    .line 177
    .line 178
    invoke-direct {v5, v8, v0}, Lacdi;-><init>(Lacdg;Ljava/lang/Object;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 179
    .line 180
    .line 181
    goto :goto_3

    .line 182
    :catch_0
    move-exception v0

    .line 183
    move-object v15, v0

    .line 184
    :try_start_2
    sget-object v10, Lacii;->b:Ljava/util/logging/Logger;

    .line 185
    .line 186
    sget-object v11, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 187
    .line 188
    const-string v12, "io.grpc.internal.DnsNameResolver"

    .line 189
    .line 190
    const-string v13, "doResolve"

    .line 191
    .line 192
    const-string v14, "Address resolution failure"

    .line 193
    .line 194
    invoke-virtual/range {v10 .. v15}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 195
    .line 196
    .line 197
    sget-object v0, Lacdg;->l:Lacdg;

    .line 198
    .line 199
    iget-object v5, v9, Lacii;->j:Ljava/lang/String;

    .line 200
    .line 201
    const-string v10, "Unable to resolve host "

    .line 202
    .line 203
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 204
    .line 205
    .line 206
    move-result-object v5

    .line 207
    invoke-virtual {v10, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 208
    .line 209
    .line 210
    move-result-object v5

    .line 211
    invoke-virtual {v0, v5}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 212
    .line 213
    .line 214
    move-result-object v0

    .line 215
    invoke-virtual {v0, v15}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 216
    .line 217
    .line 218
    move-result-object v0

    .line 219
    invoke-static {v0}, Lacdi;->b(Lacdg;)Lacdi;

    .line 220
    .line 221
    .line 222
    move-result-object v5

    .line 223
    :goto_3
    sget-boolean v0, Lacii;->f:Z

    .line 224
    .line 225
    if-eqz v0, :cond_1d

    .line 226
    .line 227
    sget-object v10, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 228
    .line 229
    sget-boolean v0, Lacii;->d:Z

    .line 230
    .line 231
    sget-boolean v11, Lacii;->e:Z

    .line 232
    .line 233
    iget-object v12, v9, Lacii;->j:Ljava/lang/String;

    .line 234
    .line 235
    if-eqz v0, :cond_a

    .line 236
    .line 237
    const-string v0, "localhost"

    .line 238
    .line 239
    invoke-virtual {v0, v12}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 240
    .line 241
    .line 242
    move-result v0

    .line 243
    if-eqz v0, :cond_6

    .line 244
    .line 245
    if-nez v11, :cond_b

    .line 246
    .line 247
    goto :goto_6

    .line 248
    :cond_6
    const-string v0, ":"

    .line 249
    .line 250
    invoke-virtual {v12, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 251
    .line 252
    .line 253
    move-result v0

    .line 254
    if-nez v0, :cond_a

    .line 255
    .line 256
    move v11, v6

    .line 257
    const/4 v0, 0x0

    .line 258
    :goto_4
    invoke-virtual {v12}, Ljava/lang/String;->length()I

    .line 259
    .line 260
    .line 261
    move-result v13

    .line 262
    if-ge v0, v13, :cond_9

    .line 263
    .line 264
    invoke-virtual {v12, v0}, Ljava/lang/String;->charAt(I)C

    .line 265
    .line 266
    .line 267
    move-result v13

    .line 268
    const/16 v14, 0x2e

    .line 269
    .line 270
    if-eq v13, v14, :cond_8

    .line 271
    .line 272
    const/16 v14, 0x30

    .line 273
    .line 274
    if-lt v13, v14, :cond_7

    .line 275
    .line 276
    const/16 v14, 0x39

    .line 277
    .line 278
    if-gt v13, v14, :cond_7

    .line 279
    .line 280
    move v13, v6

    .line 281
    goto :goto_5

    .line 282
    :cond_7
    const/4 v13, 0x0

    .line 283
    :goto_5
    and-int/2addr v11, v13

    .line 284
    :cond_8
    add-int/lit8 v0, v0, 0x1

    .line 285
    .line 286
    goto :goto_4

    .line 287
    :cond_9
    if-eqz v11, :cond_b

    .line 288
    .line 289
    :cond_a
    :goto_6
    move-object v0, v8

    .line 290
    goto :goto_7

    .line 291
    :cond_b
    iget-object v0, v9, Lacii;->i:Ljava/util/concurrent/atomic/AtomicReference;

    .line 292
    .line 293
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 294
    .line 295
    .line 296
    move-result-object v0

    .line 297
    check-cast v0, Lacig;

    .line 298
    .line 299
    if-nez v0, :cond_c

    .line 300
    .line 301
    sget-object v11, Lacii;->g:Lacih;

    .line 302
    .line 303
    if-eqz v11, :cond_c

    .line 304
    .line 305
    invoke-interface {v11}, Lacih;->a()Lacig;

    .line 306
    .line 307
    .line 308
    move-result-object v0
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_b
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 309
    :cond_c
    :goto_7
    if-eqz v0, :cond_d

    .line 310
    .line 311
    :try_start_3
    invoke-interface {v0}, Lacig;->a()Ljava/util/List;

    .line 312
    .line 313
    .line 314
    move-result-object v10
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_1
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 315
    goto :goto_8

    .line 316
    :catch_1
    move-exception v0

    .line 317
    move-object/from16 v16, v0

    .line 318
    .line 319
    :try_start_4
    sget-object v11, Lacii;->b:Ljava/util/logging/Logger;

    .line 320
    .line 321
    sget-object v12, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 322
    .line 323
    const-string v13, "io.grpc.internal.DnsNameResolver"

    .line 324
    .line 325
    const-string v14, "resolveServiceConfig"

    .line 326
    .line 327
    const-string v15, "ServiceConfig resolution failure"

    .line 328
    .line 329
    invoke-virtual/range {v11 .. v16}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 330
    .line 331
    .line 332
    :cond_d
    :goto_8
    invoke-interface {v10}, Ljava/util/List;->isEmpty()Z

    .line 333
    .line 334
    .line 335
    move-result v0

    .line 336
    if-nez v0, :cond_1c

    .line 337
    .line 338
    iget-object v11, v9, Lacii;->h:Ljava/util/Random;

    .line 339
    .line 340
    invoke-static {}, Lacii;->e()Ljava/lang/String;

    .line 341
    .line 342
    .line 343
    move-result-object v12
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_b
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 344
    :try_start_5
    new-instance v13, Ljava/util/ArrayList;

    .line 345
    .line 346
    invoke-direct {v13}, Ljava/util/ArrayList;-><init>()V

    .line 347
    .line 348
    .line 349
    invoke-interface {v10}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 350
    .line 351
    .line 352
    move-result-object v10

    .line 353
    :goto_9
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 354
    .line 355
    .line 356
    move-result v0

    .line 357
    if-eqz v0, :cond_10

    .line 358
    .line 359
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 360
    .line 361
    .line 362
    move-result-object v0

    .line 363
    check-cast v0, Ljava/lang/String;

    .line 364
    .line 365
    const-string v14, "grpc_config="

    .line 366
    .line 367
    invoke-virtual {v0, v14}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 368
    .line 369
    .line 370
    move-result v14

    .line 371
    if-nez v14, :cond_e

    .line 372
    .line 373
    sget-object v14, Lacii;->b:Ljava/util/logging/Logger;

    .line 374
    .line 375
    sget-object v15, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 376
    .line 377
    const-string v16, "io.grpc.internal.DnsNameResolver"

    .line 378
    .line 379
    const-string v17, "parseTxtResults"

    .line 380
    .line 381
    const-string v18, "Ignoring non service config {0}"
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_8
    .catch Ljava/lang/RuntimeException; {:try_start_5 .. :try_end_5} :catch_7
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 382
    .line 383
    const/16 v20, 0x0

    .line 384
    .line 385
    :try_start_6
    new-array v7, v6, [Ljava/lang/Object;

    .line 386
    .line 387
    aput-object v0, v7, v20

    .line 388
    .line 389
    move-object/from16 v19, v7

    .line 390
    .line 391
    invoke-virtual/range {v14 .. v19}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 392
    .line 393
    .line 394
    goto :goto_b

    .line 395
    :cond_e
    const/16 v20, 0x0

    .line 396
    .line 397
    const/16 v7, 0xc

    .line 398
    .line 399
    invoke-virtual {v0, v7}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 400
    .line 401
    .line 402
    move-result-object v0

    .line 403
    sget-object v7, Lacju;->a:Ljava/util/logging/Logger;

    .line 404
    .line 405
    new-instance v7, Lyxx;

    .line 406
    .line 407
    new-instance v14, Ljava/io/StringReader;

    .line 408
    .line 409
    invoke-direct {v14, v0}, Ljava/io/StringReader;-><init>(Ljava/lang/String;)V

    .line 410
    .line 411
    .line 412
    invoke-direct {v7, v14}, Lyxx;-><init>(Ljava/io/Reader;)V
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_5
    .catch Ljava/lang/RuntimeException; {:try_start_6 .. :try_end_6} :catch_4
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 413
    .line 414
    .line 415
    :try_start_7
    invoke-static {v7}, Lacju;->a(Lyxx;)Ljava/lang/Object;

    .line 416
    .line 417
    .line 418
    move-result-object v14
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 419
    :try_start_8
    invoke-virtual {v7}, Lyxx;->close()V
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_8 .. :try_end_8} :catch_4
    .catchall {:try_start_8 .. :try_end_8} :catchall_1

    .line 420
    .line 421
    .line 422
    goto :goto_a

    .line 423
    :catch_2
    move-exception v0

    .line 424
    move-object/from16 v26, v0

    .line 425
    .line 426
    :try_start_9
    sget-object v21, Lacju;->a:Ljava/util/logging/Logger;

    .line 427
    .line 428
    sget-object v22, Ljava/util/logging/Level;->WARNING:Ljava/util/logging/Level;

    .line 429
    .line 430
    const-string v23, "io.grpc.internal.JsonParser"

    .line 431
    .line 432
    const-string v24, "parse"

    .line 433
    .line 434
    const-string v25, "Failed to close"

    .line 435
    .line 436
    invoke-virtual/range {v21 .. v26}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 437
    .line 438
    .line 439
    :goto_a
    instance-of v0, v14, Ljava/util/List;

    .line 440
    .line 441
    if-eqz v0, :cond_f

    .line 442
    .line 443
    check-cast v14, Ljava/util/List;

    .line 444
    .line 445
    invoke-static {v14}, Lacfm;->m(Ljava/util/List;)V

    .line 446
    .line 447
    .line 448
    invoke-interface {v13, v14}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 449
    .line 450
    .line 451
    :goto_b
    goto :goto_9

    .line 452
    :cond_f
    new-instance v0, Ljava/lang/ClassCastException;

    .line 453
    .line 454
    invoke-static {v14}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 455
    .line 456
    .line 457
    move-result-object v2

    .line 458
    const-string v7, "wrong type "

    .line 459
    .line 460
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 461
    .line 462
    .line 463
    move-result-object v2

    .line 464
    invoke-virtual {v7, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 465
    .line 466
    .line 467
    move-result-object v2

    .line 468
    invoke-direct {v0, v2}, Ljava/lang/ClassCastException;-><init>(Ljava/lang/String;)V

    .line 469
    .line 470
    .line 471
    throw v0
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_5
    .catch Ljava/lang/RuntimeException; {:try_start_9 .. :try_end_9} :catch_4
    .catchall {:try_start_9 .. :try_end_9} :catchall_1

    .line 472
    :catchall_0
    move-exception v0

    .line 473
    move-object v2, v0

    .line 474
    :try_start_a
    invoke-virtual {v7}, Lyxx;->close()V
    :try_end_a
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_3
    .catch Ljava/lang/RuntimeException; {:try_start_a .. :try_end_a} :catch_4
    .catchall {:try_start_a .. :try_end_a} :catchall_1

    .line 475
    .line 476
    .line 477
    goto :goto_c

    .line 478
    :catch_3
    move-exception v0

    .line 479
    move-object v15, v0

    .line 480
    :try_start_b
    sget-object v10, Lacju;->a:Ljava/util/logging/Logger;

    .line 481
    .line 482
    sget-object v11, Ljava/util/logging/Level;->WARNING:Ljava/util/logging/Level;

    .line 483
    .line 484
    const-string v12, "io.grpc.internal.JsonParser"

    .line 485
    .line 486
    const-string v13, "parse"

    .line 487
    .line 488
    const-string v14, "Failed to close"

    .line 489
    .line 490
    invoke-virtual/range {v10 .. v15}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 491
    .line 492
    .line 493
    :goto_c
    throw v2
    :try_end_b
    .catch Ljava/io/IOException; {:try_start_b .. :try_end_b} :catch_5
    .catch Ljava/lang/RuntimeException; {:try_start_b .. :try_end_b} :catch_4
    .catchall {:try_start_b .. :try_end_b} :catchall_1

    .line 494
    :catch_4
    move-exception v0

    .line 495
    goto/16 :goto_14

    .line 496
    .line 497
    :catch_5
    move-exception v0

    .line 498
    goto/16 :goto_14

    .line 499
    .line 500
    :cond_10
    const/16 v20, 0x0

    .line 501
    .line 502
    :try_start_c
    invoke-interface {v13}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 503
    .line 504
    .line 505
    move-result-object v0

    .line 506
    move-object v7, v8

    .line 507
    :goto_d
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 508
    .line 509
    .line 510
    move-result v10

    .line 511
    if-eqz v10, :cond_19

    .line 512
    .line 513
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 514
    .line 515
    .line 516
    move-result-object v7

    .line 517
    check-cast v7, Ljava/util/Map;
    :try_end_c
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_a
    .catchall {:try_start_c .. :try_end_c} :catchall_1

    .line 518
    .line 519
    :try_start_d
    invoke-interface {v7}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 520
    .line 521
    .line 522
    move-result-object v10

    .line 523
    invoke-interface {v10}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 524
    .line 525
    .line 526
    move-result-object v10

    .line 527
    :goto_e
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 528
    .line 529
    .line 530
    move-result v13

    .line 531
    if-eqz v13, :cond_11

    .line 532
    .line 533
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 534
    .line 535
    .line 536
    move-result-object v13

    .line 537
    check-cast v13, Ljava/util/Map$Entry;

    .line 538
    .line 539
    sget-object v14, Lacii;->c:Ljava/util/Set;

    .line 540
    .line 541
    invoke-interface {v13}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 542
    .line 543
    .line 544
    move-result-object v15

    .line 545
    invoke-interface {v14, v15}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 546
    .line 547
    .line 548
    move-result v14

    .line 549
    const-string v15, "Bad key: %s"

    .line 550
    .line 551
    invoke-static {v14, v15, v13}, Lwcs;->aZ(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 552
    .line 553
    .line 554
    goto :goto_e

    .line 555
    :cond_11
    const-string v10, "clientLanguage"

    .line 556
    .line 557
    invoke-static {v7, v10}, Lacfm;->k(Ljava/util/Map;Ljava/lang/String;)Ljava/util/List;

    .line 558
    .line 559
    .line 560
    move-result-object v10

    .line 561
    if-eqz v10, :cond_12

    .line 562
    .line 563
    invoke-interface {v10}, Ljava/util/List;->isEmpty()Z

    .line 564
    .line 565
    .line 566
    move-result v13

    .line 567
    if-nez v13, :cond_12

    .line 568
    .line 569
    invoke-interface {v10}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 570
    .line 571
    .line 572
    move-result-object v10

    .line 573
    :goto_f
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 574
    .line 575
    .line 576
    move-result v13

    .line 577
    if-eqz v13, :cond_17

    .line 578
    .line 579
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 580
    .line 581
    .line 582
    move-result-object v13

    .line 583
    check-cast v13, Ljava/lang/String;

    .line 584
    .line 585
    const-string v14, "java"

    .line 586
    .line 587
    invoke-virtual {v14, v13}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 588
    .line 589
    .line 590
    move-result v13

    .line 591
    if-nez v13, :cond_12

    .line 592
    .line 593
    goto :goto_f

    .line 594
    :cond_12
    const-string v10, "percentage"

    .line 595
    .line 596
    invoke-static {v7, v10}, Lacfm;->e(Ljava/util/Map;Ljava/lang/String;)Ljava/lang/Double;

    .line 597
    .line 598
    .line 599
    move-result-object v10

    .line 600
    if-eqz v10, :cond_14

    .line 601
    .line 602
    invoke-virtual {v10}, Ljava/lang/Double;->intValue()I

    .line 603
    .line 604
    .line 605
    move-result v13

    .line 606
    const/16 v14, 0x64

    .line 607
    .line 608
    if-ltz v13, :cond_13

    .line 609
    .line 610
    if-gt v13, v14, :cond_13

    .line 611
    .line 612
    move v15, v6

    .line 613
    goto :goto_10

    .line 614
    :cond_13
    move/from16 v15, v20

    .line 615
    .line 616
    :goto_10
    const-string v8, "Bad percentage: %s"

    .line 617
    .line 618
    invoke-static {v15, v8, v10}, Lwcs;->aZ(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 619
    .line 620
    .line 621
    invoke-virtual {v11, v14}, Ljava/util/Random;->nextInt(I)I

    .line 622
    .line 623
    .line 624
    move-result v8

    .line 625
    if-ge v8, v13, :cond_15

    .line 626
    .line 627
    :cond_14
    const-string v8, "clientHostname"

    .line 628
    .line 629
    invoke-static {v7, v8}, Lacfm;->k(Ljava/util/Map;Ljava/lang/String;)Ljava/util/List;

    .line 630
    .line 631
    .line 632
    move-result-object v8

    .line 633
    if-eqz v8, :cond_16

    .line 634
    .line 635
    invoke-interface {v8}, Ljava/util/List;->isEmpty()Z

    .line 636
    .line 637
    .line 638
    move-result v10

    .line 639
    if-nez v10, :cond_16

    .line 640
    .line 641
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 642
    .line 643
    .line 644
    move-result-object v8

    .line 645
    :goto_11
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 646
    .line 647
    .line 648
    move-result v10

    .line 649
    if-eqz v10, :cond_15

    .line 650
    .line 651
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 652
    .line 653
    .line 654
    move-result-object v10

    .line 655
    check-cast v10, Ljava/lang/String;

    .line 656
    .line 657
    invoke-virtual {v10, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 658
    .line 659
    .line 660
    move-result v10

    .line 661
    if-nez v10, :cond_16

    .line 662
    .line 663
    goto :goto_11

    .line 664
    :cond_15
    const/4 v7, 0x0

    .line 665
    goto :goto_12

    .line 666
    :cond_16
    invoke-static {v7, v2}, Lacfm;->l(Ljava/util/Map;Ljava/lang/String;)Ljava/util/Map;

    .line 667
    .line 668
    .line 669
    move-result-object v8

    .line 670
    if-eqz v8, :cond_18

    .line 671
    .line 672
    :cond_17
    move-object v7, v8

    .line 673
    :goto_12
    if-nez v7, :cond_19

    .line 674
    .line 675
    const/4 v8, 0x0

    .line 676
    goto/16 :goto_d

    .line 677
    .line 678
    :cond_18
    new-instance v0, Lwsr;

    .line 679
    .line 680
    const-string v8, "key \'%s\' missing in \'%s\'"

    .line 681
    .line 682
    const/4 v10, 0x2

    .line 683
    new-array v10, v10, [Ljava/lang/Object;

    .line 684
    .line 685
    aput-object v7, v10, v20

    .line 686
    .line 687
    aput-object v2, v10, v6

    .line 688
    .line 689
    invoke-static {v8, v10}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 690
    .line 691
    .line 692
    move-result-object v2

    .line 693
    invoke-direct {v0, v2}, Lwsr;-><init>(Ljava/lang/String;)V

    .line 694
    .line 695
    .line 696
    throw v0
    :try_end_d
    .catch Ljava/lang/RuntimeException; {:try_start_d .. :try_end_d} :catch_6
    .catch Ljava/io/IOException; {:try_start_d .. :try_end_d} :catch_a
    .catchall {:try_start_d .. :try_end_d} :catchall_1

    .line 697
    :catch_6
    move-exception v0

    .line 698
    :try_start_e
    sget-object v2, Lacdg;->d:Lacdg;

    .line 699
    .line 700
    const-string v7, "failed to pick service config choice"

    .line 701
    .line 702
    invoke-virtual {v2, v7}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 703
    .line 704
    .line 705
    move-result-object v2

    .line 706
    invoke-virtual {v2, v0}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 707
    .line 708
    .line 709
    move-result-object v0

    .line 710
    new-instance v2, Laccm;

    .line 711
    .line 712
    invoke-direct {v2, v0}, Laccm;-><init>(Lacdg;)V

    .line 713
    .line 714
    .line 715
    goto :goto_15

    .line 716
    :cond_19
    if-nez v7, :cond_1a

    .line 717
    .line 718
    const/4 v2, 0x0

    .line 719
    goto :goto_15

    .line 720
    :cond_1a
    new-instance v2, Laccm;

    .line 721
    .line 722
    invoke-direct {v2, v7}, Laccm;-><init>(Ljava/lang/Object;)V

    .line 723
    .line 724
    .line 725
    goto :goto_15

    .line 726
    :catch_7
    move-exception v0

    .line 727
    goto :goto_13

    .line 728
    :catch_8
    move-exception v0

    .line 729
    :goto_13
    const/16 v20, 0x0

    .line 730
    .line 731
    :goto_14
    sget-object v2, Lacdg;->d:Lacdg;

    .line 732
    .line 733
    const-string v7, "failed to parse TXT records"

    .line 734
    .line 735
    invoke-virtual {v2, v7}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 736
    .line 737
    .line 738
    move-result-object v2

    .line 739
    invoke-virtual {v2, v0}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 740
    .line 741
    .line 742
    move-result-object v0

    .line 743
    new-instance v2, Laccm;

    .line 744
    .line 745
    invoke-direct {v2, v0}, Laccm;-><init>(Lacdg;)V

    .line 746
    .line 747
    .line 748
    :goto_15
    if-eqz v2, :cond_1e

    .line 749
    .line 750
    iget-object v0, v2, Laccm;->a:Lacdg;

    .line 751
    .line 752
    if-eqz v0, :cond_1b

    .line 753
    .line 754
    new-instance v2, Laccm;

    .line 755
    .line 756
    invoke-direct {v2, v0}, Laccm;-><init>(Lacdg;)V

    .line 757
    .line 758
    .line 759
    goto :goto_17

    .line 760
    :cond_1b
    iget-object v0, v2, Laccm;->b:Ljava/lang/Object;

    .line 761
    .line 762
    check-cast v0, Ljava/util/Map;

    .line 763
    .line 764
    iget-object v2, v9, Lacii;->n:Laccp;

    .line 765
    .line 766
    invoke-virtual {v2, v0}, Laccp;->a(Ljava/util/Map;)Laccm;

    .line 767
    .line 768
    .line 769
    move-result-object v2

    .line 770
    goto :goto_17

    .line 771
    :cond_1c
    const/16 v20, 0x0

    .line 772
    .line 773
    sget-object v10, Lacii;->b:Ljava/util/logging/Logger;

    .line 774
    .line 775
    sget-object v11, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 776
    .line 777
    const-string v12, "io.grpc.internal.DnsNameResolver"

    .line 778
    .line 779
    const-string v13, "resolveServiceConfig"

    .line 780
    .line 781
    const-string v14, "No TXT records found for {0}"

    .line 782
    .line 783
    iget-object v0, v9, Lacii;->j:Ljava/lang/String;

    .line 784
    .line 785
    new-array v15, v6, [Ljava/lang/Object;

    .line 786
    .line 787
    aput-object v0, v15, v20

    .line 788
    .line 789
    invoke-virtual/range {v10 .. v15}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 790
    .line 791
    .line 792
    goto :goto_16

    .line 793
    :cond_1d
    const/16 v20, 0x0

    .line 794
    .line 795
    :cond_1e
    :goto_16
    const/4 v2, 0x0

    .line 796
    :goto_17
    new-instance v0, Lacco;

    .line 797
    .line 798
    invoke-direct {v0, v5, v4, v2}, Lacco;-><init>(Lacdi;Labyv;Laccm;)V
    :try_end_e
    .catch Ljava/io/IOException; {:try_start_e .. :try_end_e} :catch_a
    .catchall {:try_start_e .. :try_end_e} :catchall_1

    .line 799
    .line 800
    .line 801
    move-object v8, v0

    .line 802
    :goto_18
    :try_start_f
    iget-object v0, v1, Lacif;->a:Lacii;

    .line 803
    .line 804
    iget-object v0, v0, Lacii;->m:Lacdm;

    .line 805
    .line 806
    new-instance v2, Lachu;

    .line 807
    .line 808
    const/16 v4, 0x8

    .line 809
    .line 810
    invoke-direct {v2, v1, v8, v4}, Lachu;-><init>(Lacif;Lacco;I)V

    .line 811
    .line 812
    .line 813
    invoke-virtual {v0, v2}, Lacdm;->execute(Ljava/lang/Runnable;)V
    :try_end_f
    .catch Ljava/io/IOException; {:try_start_f .. :try_end_f} :catch_9
    .catchall {:try_start_f .. :try_end_f} :catchall_3

    .line 814
    .line 815
    .line 816
    iget-object v0, v8, Lacco;->a:Lacdi;

    .line 817
    .line 818
    invoke-virtual {v0}, Lacdi;->d()Z

    .line 819
    .line 820
    .line 821
    move-result v0

    .line 822
    if-eqz v0, :cond_1f

    .line 823
    .line 824
    goto :goto_1c

    .line 825
    :catch_9
    move-exception v0

    .line 826
    goto :goto_1b

    .line 827
    :catchall_1
    move-exception v0

    .line 828
    goto :goto_19

    .line 829
    :catch_a
    move-exception v0

    .line 830
    goto :goto_1a

    .line 831
    :catchall_2
    move-exception v0

    .line 832
    const/16 v20, 0x0

    .line 833
    .line 834
    :goto_19
    const/4 v8, 0x0

    .line 835
    goto :goto_1d

    .line 836
    :catch_b
    move-exception v0

    .line 837
    const/16 v20, 0x0

    .line 838
    .line 839
    :goto_1a
    const/4 v8, 0x0

    .line 840
    :goto_1b
    :try_start_10
    iget-object v2, v1, Lacif;->a:Lacii;

    .line 841
    .line 842
    iget-object v2, v2, Lacii;->m:Lacdm;

    .line 843
    .line 844
    new-instance v4, Lachu;

    .line 845
    .line 846
    const/16 v5, 0x9

    .line 847
    .line 848
    invoke-direct {v4, v1, v0, v5}, Lachu;-><init>(Lacif;Ljava/io/IOException;I)V

    .line 849
    .line 850
    .line 851
    invoke-virtual {v2, v4}, Lacdm;->execute(Ljava/lang/Runnable;)V
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_3

    .line 852
    .line 853
    .line 854
    if-eqz v8, :cond_1f

    .line 855
    .line 856
    iget-object v0, v8, Lacco;->a:Lacdi;

    .line 857
    .line 858
    invoke-virtual {v0}, Lacdi;->d()Z

    .line 859
    .line 860
    .line 861
    move-result v0

    .line 862
    if-nez v0, :cond_20

    .line 863
    .line 864
    :cond_1f
    move/from16 v6, v20

    .line 865
    .line 866
    :cond_20
    :goto_1c
    iget-object v0, v1, Lacif;->a:Lacii;

    .line 867
    .line 868
    new-instance v2, Lefj;

    .line 869
    .line 870
    invoke-direct {v2, v1, v6, v3}, Lefj;-><init>(Lacif;ZI)V

    .line 871
    .line 872
    .line 873
    iget-object v0, v0, Lacii;->m:Lacdm;

    .line 874
    .line 875
    invoke-virtual {v0, v2}, Lacdm;->execute(Ljava/lang/Runnable;)V

    .line 876
    .line 877
    .line 878
    return-void

    .line 879
    :catchall_3
    move-exception v0

    .line 880
    :goto_1d
    if-eqz v8, :cond_21

    .line 881
    .line 882
    iget-object v2, v8, Lacco;->a:Lacdi;

    .line 883
    .line 884
    invoke-virtual {v2}, Lacdi;->d()Z

    .line 885
    .line 886
    .line 887
    move-result v2

    .line 888
    if-nez v2, :cond_22

    .line 889
    .line 890
    :cond_21
    move/from16 v6, v20

    .line 891
    .line 892
    :cond_22
    iget-object v2, v1, Lacif;->a:Lacii;

    .line 893
    .line 894
    new-instance v4, Lefj;

    .line 895
    .line 896
    invoke-direct {v4, v1, v6, v3}, Lefj;-><init>(Lacif;ZI)V

    .line 897
    .line 898
    .line 899
    iget-object v1, v2, Lacii;->m:Lacdm;

    .line 900
    .line 901
    invoke-virtual {v1, v4}, Lacdm;->execute(Ljava/lang/Runnable;)V

    .line 902
    .line 903
    .line 904
    throw v0
.end method
