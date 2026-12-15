.class public final synthetic Lyqo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lyqs;


# direct methods
.method public synthetic constructor <init>(Lyqs;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lyqo;->a:Lyqs;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lyqo;->a:Lyqs;

    .line 4
    .line 5
    invoke-virtual {v1}, Lyqs;->q()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_18

    .line 10
    .line 11
    :try_start_0
    iget-object v0, v1, Lyqs;->b:Lyqq;

    .line 12
    .line 13
    iget-object v2, v1, Lyqs;->a:Lyqu;

    .line 14
    .line 15
    iget-object v2, v2, Lyqu;->b:Ljava/lang/String;

    .line 16
    .line 17
    invoke-interface {v0, v2}, Lyqq;->a(Ljava/lang/String;)Ljava/net/HttpURLConnection;

    .line 18
    .line 19
    .line 20
    move-result-object v2
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_a

    .line 21
    monitor-enter v1

    .line 22
    :try_start_1
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    new-instance v0, Lweo;

    .line 26
    .line 27
    const/16 v3, 0xd

    .line 28
    .line 29
    invoke-direct {v0, v2, v3}, Lweo;-><init>(Ljava/lang/Object;I)V

    .line 30
    .line 31
    .line 32
    iput-object v0, v1, Lyqs;->h:Ljava/lang/Runnable;

    .line 33
    .line 34
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_c

    .line 35
    const/4 v3, 0x1

    .line 36
    :try_start_2
    const-string v0, "Accept-Encoding"

    .line 37
    .line 38
    invoke-virtual {v1, v0}, Lyqs;->g(Ljava/lang/String;)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v0
    :try_end_2
    .catch Lyqp; {:try_start_2 .. :try_end_2} :catch_9
    .catchall {:try_start_2 .. :try_end_2} :catchall_b

    .line 42
    :try_start_3
    const-string v4, "Content-Length"

    .line 43
    .line 44
    invoke-virtual {v1, v4}, Lyqs;->g(Ljava/lang/String;)Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v4
    :try_end_3
    .catch Lyqr; {:try_start_3 .. :try_end_3} :catch_8
    .catch Lyqp; {:try_start_3 .. :try_end_3} :catch_9
    .catchall {:try_start_3 .. :try_end_3} :catchall_b

    .line 48
    const/4 v7, 0x0

    .line 49
    if-nez v4, :cond_0

    .line 50
    .line 51
    const-wide/16 v8, -0x1

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    :try_start_4
    invoke-static {v4}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 55
    .line 56
    .line 57
    move-result-wide v8
    :try_end_4
    .catch Ljava/lang/NumberFormatException; {:try_start_4 .. :try_end_4} :catch_5
    .catch Lyqr; {:try_start_4 .. :try_end_4} :catch_7
    .catch Lyqp; {:try_start_4 .. :try_end_4} :catch_9
    .catchall {:try_start_4 .. :try_end_4} :catchall_9

    .line 58
    :goto_0
    :try_start_5
    invoke-virtual {v1, v2, v8, v9, v0}, Lyqs;->i(Ljava/net/HttpURLConnection;JLjava/lang/String;)V
    :try_end_5
    .catch Lyqr; {:try_start_5 .. :try_end_5} :catch_7
    .catch Lyqp; {:try_start_5 .. :try_end_5} :catch_9
    .catchall {:try_start_5 .. :try_end_5} :catchall_9

    .line 59
    .line 60
    .line 61
    :try_start_6
    iget-object v4, v1, Lyqs;->a:Lyqu;

    .line 62
    .line 63
    iget-boolean v4, v4, Lyqu;->e:Z
    :try_end_6
    .catch Lyqp; {:try_start_6 .. :try_end_6} :catch_9
    .catchall {:try_start_6 .. :try_end_6} :catchall_9

    .line 64
    .line 65
    const/4 v10, -0x1

    .line 66
    const-wide/16 v11, 0x0

    .line 67
    .line 68
    if-eqz v4, :cond_4

    .line 69
    .line 70
    :try_start_7
    invoke-virtual {v1}, Lyqs;->h()V

    .line 71
    .line 72
    .line 73
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->getOutputStream()Ljava/io/OutputStream;

    .line 74
    .line 75
    .line 76
    move-result-object v4
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_0
    .catch Lyqp; {:try_start_7 .. :try_end_7} :catch_9
    .catchall {:try_start_7 .. :try_end_7} :catchall_b

    .line 77
    cmp-long v13, v8, v11

    .line 78
    .line 79
    if-lez v13, :cond_1

    .line 80
    .line 81
    :try_start_8
    iget v13, v1, Lyqs;->c:I

    .line 82
    .line 83
    int-to-long v13, v13

    .line 84
    cmp-long v13, v8, v13

    .line 85
    .line 86
    if-gez v13, :cond_1

    .line 87
    .line 88
    long-to-int v8, v8

    .line 89
    goto :goto_1

    .line 90
    :cond_1
    iget v8, v1, Lyqs;->c:I

    .line 91
    .line 92
    :goto_1
    new-array v9, v8, [B

    .line 93
    .line 94
    new-array v13, v3, [I

    .line 95
    .line 96
    :goto_2
    int-to-long v14, v8

    .line 97
    invoke-virtual {v1, v9, v14, v15, v13}, Lyqs;->n([BJ[I)V

    .line 98
    .line 99
    .line 100
    aget v14, v13, v7

    .line 101
    .line 102
    if-ne v14, v10, :cond_2

    .line 103
    .line 104
    invoke-virtual {v4}, Ljava/io/OutputStream;->flush()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    .line 105
    .line 106
    .line 107
    if-eqz v4, :cond_4

    .line 108
    .line 109
    :try_start_9
    invoke-virtual {v4}, Ljava/io/OutputStream;->close()V
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_0
    .catch Lyqp; {:try_start_9 .. :try_end_9} :catch_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_b

    .line 110
    .line 111
    .line 112
    goto :goto_4

    .line 113
    :cond_2
    :try_start_a
    iget-wide v14, v1, Lyqs;->j:J

    .line 114
    .line 115
    aget v5, v13, v7

    .line 116
    .line 117
    int-to-long v5, v5

    .line 118
    add-long/2addr v14, v5

    .line 119
    iput-wide v14, v1, Lyqs;->j:J

    .line 120
    .line 121
    aget v5, v13, v7

    .line 122
    .line 123
    invoke-virtual {v4, v9, v7, v5}, Ljava/io/OutputStream;->write([BII)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {v1}, Lyqs;->h()V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_0

    .line 127
    .line 128
    .line 129
    goto :goto_2

    .line 130
    :catchall_0
    move-exception v0

    .line 131
    move-object v5, v0

    .line 132
    if-eqz v4, :cond_3

    .line 133
    .line 134
    :try_start_b
    invoke-virtual {v4}, Ljava/io/OutputStream;->close()V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_1

    .line 135
    .line 136
    .line 137
    goto :goto_3

    .line 138
    :catchall_1
    move-exception v0

    .line 139
    :try_start_c
    invoke-virtual {v5, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 140
    .line 141
    .line 142
    :cond_3
    :goto_3
    throw v5
    :try_end_c
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_0
    .catch Lyqp; {:try_start_c .. :try_end_c} :catch_9
    .catchall {:try_start_c .. :try_end_c} :catchall_b

    .line 143
    :catch_0
    move-exception v0

    .line 144
    :try_start_d
    const-string v4, "failure during request body send"

    .line 145
    .line 146
    invoke-virtual {v1, v4, v0}, Lyqs;->j(Ljava/lang/String;Ljava/lang/Exception;)V
    :try_end_d
    .catch Lyqp; {:try_start_d .. :try_end_d} :catch_9
    .catchall {:try_start_d .. :try_end_d} :catchall_b

    .line 147
    .line 148
    .line 149
    goto/16 :goto_1a

    .line 150
    .line 151
    :cond_4
    :goto_4
    :try_start_e
    invoke-virtual {v1}, Lyqs;->h()V
    :try_end_e
    .catch Lyqp; {:try_start_e .. :try_end_e} :catch_9
    .catchall {:try_start_e .. :try_end_e} :catchall_9

    .line 152
    .line 153
    .line 154
    :try_start_f
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->connect()V
    :try_end_f
    .catch Ljava/io/IOException; {:try_start_f .. :try_end_f} :catch_4
    .catch Lyqp; {:try_start_f .. :try_end_f} :catch_9
    .catchall {:try_start_f .. :try_end_f} :catchall_9

    .line 155
    .line 156
    .line 157
    :try_start_10
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->getResponseCode()I

    .line 158
    .line 159
    .line 160
    move-result v4

    .line 161
    iget-boolean v5, v1, Lyqs;->g:Z
    :try_end_10
    .catch Ljava/io/IOException; {:try_start_10 .. :try_end_10} :catch_3
    .catch Lyqp; {:try_start_10 .. :try_end_10} :catch_9
    .catchall {:try_start_10 .. :try_end_10} :catchall_9

    .line 162
    .line 163
    if-eqz v5, :cond_6

    .line 164
    .line 165
    if-nez v0, :cond_6

    .line 166
    .line 167
    :try_start_11
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->getHeaderFields()Ljava/util/Map;

    .line 168
    .line 169
    .line 170
    move-result-object v0

    .line 171
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 172
    .line 173
    .line 174
    move-result-object v0

    .line 175
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 176
    .line 177
    .line 178
    move-result-object v0

    .line 179
    :goto_5
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 180
    .line 181
    .line 182
    move-result v5

    .line 183
    if-eqz v5, :cond_6

    .line 184
    .line 185
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    move-result-object v5

    .line 189
    check-cast v5, Ljava/util/Map$Entry;

    .line 190
    .line 191
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    move-result-object v6

    .line 195
    check-cast v6, Ljava/util/List;

    .line 196
    .line 197
    const-string v8, "Content-Encoding"

    .line 198
    .line 199
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 200
    .line 201
    .line 202
    move-result-object v5

    .line 203
    check-cast v5, Ljava/lang/String;

    .line 204
    .line 205
    invoke-static {v5}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 206
    .line 207
    .line 208
    move-result-object v5

    .line 209
    invoke-static {v8, v5}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 210
    .line 211
    .line 212
    move-result v5

    .line 213
    if-eqz v5, :cond_5

    .line 214
    .line 215
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    .line 216
    .line 217
    .line 218
    move-result v5

    .line 219
    if-nez v5, :cond_5

    .line 220
    .line 221
    const-string v5, "gzip"

    .line 222
    .line 223
    invoke-interface {v6, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 224
    .line 225
    .line 226
    move-result-object v6

    .line 227
    check-cast v6, Ljava/lang/String;

    .line 228
    .line 229
    invoke-static {v6}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 230
    .line 231
    .line 232
    move-result-object v6

    .line 233
    invoke-static {v5, v6}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 234
    .line 235
    .line 236
    move-result v5
    :try_end_11
    .catch Ljava/io/IOException; {:try_start_11 .. :try_end_11} :catch_3
    .catch Lyqp; {:try_start_11 .. :try_end_11} :catch_9
    .catchall {:try_start_11 .. :try_end_11} :catchall_b

    .line 237
    if-eqz v5, :cond_5

    .line 238
    .line 239
    move v0, v3

    .line 240
    goto :goto_6

    .line 241
    :cond_5
    goto :goto_5

    .line 242
    :cond_6
    move v0, v7

    .line 243
    :goto_6
    :try_start_12
    sget-object v5, Lyqv;->a:Lyqv;

    .line 244
    .line 245
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 246
    .line 247
    .line 248
    move-result-object v5

    .line 249
    invoke-virtual {v5}, Laawz;->O()V

    .line 250
    .line 251
    .line 252
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 253
    .line 254
    check-cast v6, Lyqv;

    .line 255
    .line 256
    iput v4, v6, Lyqv;->b:I

    .line 257
    .line 258
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->getResponseMessage()Ljava/lang/String;

    .line 259
    .line 260
    .line 261
    move-result-object v4

    .line 262
    invoke-static {v4}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 263
    .line 264
    .line 265
    move-result-object v4

    .line 266
    iget-wide v8, v1, Lyqs;->k:J

    .line 267
    .line 268
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 269
    .line 270
    .line 271
    move-result v6

    .line 272
    add-int/lit8 v6, v6, 0xf

    .line 273
    .line 274
    int-to-long v13, v6

    .line 275
    add-long/2addr v8, v13

    .line 276
    iput-wide v8, v1, Lyqs;->k:J

    .line 277
    .line 278
    iget-wide v8, v1, Lyqs;->k:J

    .line 279
    .line 280
    const-wide/16 v13, 0x2

    .line 281
    .line 282
    add-long/2addr v8, v13

    .line 283
    iput-wide v8, v1, Lyqs;->k:J

    .line 284
    .line 285
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    .line 286
    .line 287
    .line 288
    move-result v4

    .line 289
    iput-boolean v4, v1, Lyqs;->m:Z

    .line 290
    .line 291
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->getHeaderFields()Ljava/util/Map;

    .line 292
    .line 293
    .line 294
    move-result-object v4

    .line 295
    invoke-interface {v4}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 296
    .line 297
    .line 298
    move-result-object v4

    .line 299
    invoke-interface {v4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 300
    .line 301
    .line 302
    move-result-object v4

    .line 303
    const-wide/16 v8, -0x1

    .line 304
    .line 305
    :goto_7
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 306
    .line 307
    .line 308
    move-result v6
    :try_end_12
    .catch Ljava/io/IOException; {:try_start_12 .. :try_end_12} :catch_3
    .catch Lyqp; {:try_start_12 .. :try_end_12} :catch_9
    .catchall {:try_start_12 .. :try_end_12} :catchall_9

    .line 309
    if-eqz v6, :cond_10

    .line 310
    .line 311
    :try_start_13
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 312
    .line 313
    .line 314
    move-result-object v6

    .line 315
    check-cast v6, Ljava/util/Map$Entry;

    .line 316
    .line 317
    invoke-interface {v6}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 318
    .line 319
    .line 320
    move-result-object v15

    .line 321
    if-eqz v15, :cond_e

    .line 322
    .line 323
    invoke-interface {v6}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 324
    .line 325
    .line 326
    move-result-object v15

    .line 327
    check-cast v15, Ljava/util/List;

    .line 328
    .line 329
    invoke-interface {v15}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 330
    .line 331
    .line 332
    move-result-object v15

    .line 333
    :goto_8
    invoke-interface {v15}, Ljava/util/Iterator;->hasNext()Z

    .line 334
    .line 335
    .line 336
    move-result v16

    .line 337
    if-eqz v16, :cond_9

    .line 338
    .line 339
    invoke-interface {v15}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 340
    .line 341
    .line 342
    move-result-object v16

    .line 343
    check-cast v16, Ljava/lang/String;

    .line 344
    .line 345
    iget-wide v11, v1, Lyqs;->k:J

    .line 346
    .line 347
    invoke-interface {v6}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 348
    .line 349
    .line 350
    move-result-object v18

    .line 351
    if-nez v18, :cond_7

    .line 352
    .line 353
    move-wide/from16 v19, v13

    .line 354
    .line 355
    const-wide/16 v13, 0x0

    .line 356
    .line 357
    goto :goto_9

    .line 358
    :cond_7
    invoke-interface {v6}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 359
    .line 360
    .line 361
    move-result-object v18

    .line 362
    check-cast v18, Ljava/lang/String;

    .line 363
    .line 364
    invoke-virtual/range {v18 .. v18}, Ljava/lang/String;->length()I

    .line 365
    .line 366
    .line 367
    move-result v18

    .line 368
    move-wide/from16 v19, v13

    .line 369
    .line 370
    add-int/lit8 v13, v18, 0x2

    .line 371
    .line 372
    int-to-long v13, v13

    .line 373
    :goto_9
    add-long/2addr v11, v13

    .line 374
    iput-wide v11, v1, Lyqs;->k:J

    .line 375
    .line 376
    iget-wide v11, v1, Lyqs;->k:J

    .line 377
    .line 378
    if-nez v16, :cond_8

    .line 379
    .line 380
    const-wide/16 v13, 0x0

    .line 381
    .line 382
    goto :goto_a

    .line 383
    :cond_8
    invoke-virtual/range {v16 .. v16}, Ljava/lang/String;->length()I

    .line 384
    .line 385
    .line 386
    move-result v13

    .line 387
    int-to-long v13, v13

    .line 388
    :goto_a
    add-long/2addr v11, v13

    .line 389
    iput-wide v11, v1, Lyqs;->k:J

    .line 390
    .line 391
    iget-wide v11, v1, Lyqs;->k:J

    .line 392
    .line 393
    add-long v11, v11, v19

    .line 394
    .line 395
    iput-wide v11, v1, Lyqs;->k:J

    .line 396
    .line 397
    move-wide/from16 v13, v19

    .line 398
    .line 399
    goto :goto_8

    .line 400
    :cond_9
    move-wide/from16 v19, v13

    .line 401
    .line 402
    const-string v11, "Transfer-Encoding"

    .line 403
    .line 404
    invoke-interface {v6}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 405
    .line 406
    .line 407
    move-result-object v12

    .line 408
    check-cast v12, Ljava/lang/CharSequence;

    .line 409
    .line 410
    invoke-static {v11, v12}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 411
    .line 412
    .line 413
    move-result v11

    .line 414
    if-eqz v11, :cond_a

    .line 415
    .line 416
    invoke-interface {v6}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 417
    .line 418
    .line 419
    move-result-object v11

    .line 420
    check-cast v11, Ljava/util/List;

    .line 421
    .line 422
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 423
    .line 424
    .line 425
    move-result v11

    .line 426
    if-ne v11, v3, :cond_a

    .line 427
    .line 428
    const-string v11, "chunked"

    .line 429
    .line 430
    invoke-interface {v6}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 431
    .line 432
    .line 433
    move-result-object v12

    .line 434
    check-cast v12, Ljava/util/List;

    .line 435
    .line 436
    invoke-interface {v12, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 437
    .line 438
    .line 439
    move-result-object v12

    .line 440
    check-cast v12, Ljava/lang/String;

    .line 441
    .line 442
    invoke-static {v12}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 443
    .line 444
    .line 445
    move-result-object v12

    .line 446
    invoke-static {v11, v12}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 447
    .line 448
    .line 449
    move-result v11

    .line 450
    if-nez v11, :cond_f

    .line 451
    .line 452
    :cond_a
    if-eqz v0, :cond_b

    .line 453
    .line 454
    const-string v11, "Content-Encoding"

    .line 455
    .line 456
    invoke-interface {v6}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 457
    .line 458
    .line 459
    move-result-object v12

    .line 460
    check-cast v12, Ljava/lang/CharSequence;

    .line 461
    .line 462
    invoke-static {v11, v12}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 463
    .line 464
    .line 465
    move-result v11

    .line 466
    if-nez v11, :cond_f

    .line 467
    .line 468
    :cond_b
    const-string v11, "Content-Length"

    .line 469
    .line 470
    invoke-interface {v6}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 471
    .line 472
    .line 473
    move-result-object v12

    .line 474
    check-cast v12, Ljava/lang/CharSequence;

    .line 475
    .line 476
    invoke-static {v11, v12}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 477
    .line 478
    .line 479
    move-result v11

    .line 480
    if-eqz v11, :cond_c

    .line 481
    .line 482
    invoke-interface {v6}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 483
    .line 484
    .line 485
    move-result-object v11

    .line 486
    check-cast v11, Ljava/util/List;

    .line 487
    .line 488
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 489
    .line 490
    .line 491
    move-result v11
    :try_end_13
    .catch Ljava/io/IOException; {:try_start_13 .. :try_end_13} :catch_3
    .catch Lyqp; {:try_start_13 .. :try_end_13} :catch_9
    .catchall {:try_start_13 .. :try_end_13} :catchall_b

    .line 492
    if-ne v11, v3, :cond_f

    .line 493
    .line 494
    :try_start_14
    invoke-interface {v6}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 495
    .line 496
    .line 497
    move-result-object v6

    .line 498
    check-cast v6, Ljava/util/List;

    .line 499
    .line 500
    invoke-interface {v6, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 501
    .line 502
    .line 503
    move-result-object v6

    .line 504
    check-cast v6, Ljava/lang/String;

    .line 505
    .line 506
    invoke-static {v6}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 507
    .line 508
    .line 509
    move-result-wide v8
    :try_end_14
    .catch Ljava/lang/NumberFormatException; {:try_start_14 .. :try_end_14} :catch_1
    .catch Ljava/io/IOException; {:try_start_14 .. :try_end_14} :catch_3
    .catch Lyqp; {:try_start_14 .. :try_end_14} :catch_9
    .catchall {:try_start_14 .. :try_end_14} :catchall_b

    .line 510
    goto :goto_c

    .line 511
    :cond_c
    :try_start_15
    invoke-interface {v6}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 512
    .line 513
    .line 514
    move-result-object v11

    .line 515
    check-cast v11, Ljava/util/List;

    .line 516
    .line 517
    invoke-interface {v11}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 518
    .line 519
    .line 520
    move-result-object v11

    .line 521
    :goto_b
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 522
    .line 523
    .line 524
    move-result v12

    .line 525
    if-eqz v12, :cond_f

    .line 526
    .line 527
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 528
    .line 529
    .line 530
    move-result-object v12

    .line 531
    check-cast v12, Ljava/lang/String;

    .line 532
    .line 533
    sget-object v13, Lyqt;->a:Lyqt;

    .line 534
    .line 535
    invoke-virtual {v13}, Laaxe;->n()Laawz;

    .line 536
    .line 537
    .line 538
    move-result-object v13

    .line 539
    invoke-interface {v6}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 540
    .line 541
    .line 542
    move-result-object v14

    .line 543
    check-cast v14, Ljava/lang/String;

    .line 544
    .line 545
    invoke-virtual {v13}, Laawz;->O()V

    .line 546
    .line 547
    .line 548
    iget-object v15, v13, Laawz;->b:Laaxe;

    .line 549
    .line 550
    check-cast v15, Lyqt;

    .line 551
    .line 552
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 553
    .line 554
    .line 555
    iput-object v14, v15, Lyqt;->b:Ljava/lang/String;

    .line 556
    .line 557
    invoke-virtual {v13}, Laawz;->O()V

    .line 558
    .line 559
    .line 560
    iget-object v14, v13, Laawz;->b:Laaxe;

    .line 561
    .line 562
    check-cast v14, Lyqt;

    .line 563
    .line 564
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 565
    .line 566
    .line 567
    iput-object v12, v14, Lyqt;->c:Ljava/lang/String;

    .line 568
    .line 569
    invoke-virtual {v5}, Laawz;->O()V

    .line 570
    .line 571
    .line 572
    iget-object v12, v5, Laawz;->b:Laaxe;

    .line 573
    .line 574
    check-cast v12, Lyqv;

    .line 575
    .line 576
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 577
    .line 578
    .line 579
    move-result-object v13

    .line 580
    check-cast v13, Lyqt;

    .line 581
    .line 582
    invoke-static {v13}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 583
    .line 584
    .line 585
    iget-object v14, v12, Lyqv;->c:Laaxu;

    .line 586
    .line 587
    invoke-interface {v14}, Laaxu;->c()Z

    .line 588
    .line 589
    .line 590
    move-result v15

    .line 591
    if-nez v15, :cond_d

    .line 592
    .line 593
    invoke-static {v14}, Laaxe;->E(Laaxu;)Laaxu;

    .line 594
    .line 595
    .line 596
    move-result-object v14

    .line 597
    iput-object v14, v12, Lyqv;->c:Laaxu;

    .line 598
    .line 599
    :cond_d
    iget-object v12, v12, Lyqv;->c:Laaxu;

    .line 600
    .line 601
    invoke-interface {v12, v13}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 602
    .line 603
    .line 604
    goto :goto_b

    .line 605
    :cond_e
    move-wide/from16 v19, v13

    .line 606
    .line 607
    :catch_1
    :cond_f
    :goto_c
    move-wide/from16 v13, v19

    .line 608
    .line 609
    goto/16 :goto_7

    .line 610
    .line 611
    :cond_10
    if-eqz v0, :cond_11

    .line 612
    .line 613
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->getResponseCode()I

    .line 614
    .line 615
    .line 616
    move-result v0
    :try_end_15
    .catch Ljava/io/IOException; {:try_start_15 .. :try_end_15} :catch_3
    .catch Lyqp; {:try_start_15 .. :try_end_15} :catch_9
    .catchall {:try_start_15 .. :try_end_15} :catchall_b

    .line 617
    const/16 v4, 0x130

    .line 618
    .line 619
    if-eq v0, v4, :cond_11

    .line 620
    .line 621
    move v0, v3

    .line 622
    goto :goto_d

    .line 623
    :cond_11
    move v0, v7

    .line 624
    :goto_d
    :try_start_16
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 625
    .line 626
    .line 627
    move-result-object v4

    .line 628
    check-cast v4, Lyqv;
    :try_end_16
    .catch Ljava/io/IOException; {:try_start_16 .. :try_end_16} :catch_3
    .catch Lyqp; {:try_start_16 .. :try_end_16} :catch_9
    .catchall {:try_start_16 .. :try_end_16} :catchall_9

    .line 629
    .line 630
    :try_start_17
    invoke-virtual {v4}, Laavp;->j()[B

    .line 631
    .line 632
    .line 633
    move-result-object v4

    .line 634
    invoke-virtual {v1, v4}, Lyqs;->m([B)V
    :try_end_17
    .catch Lyqp; {:try_start_17 .. :try_end_17} :catch_9
    .catchall {:try_start_17 .. :try_end_17} :catchall_9

    .line 635
    .line 636
    .line 637
    :try_start_18
    invoke-virtual {v1}, Lyqs;->h()V

    .line 638
    .line 639
    .line 640
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->getErrorStream()Ljava/io/InputStream;

    .line 641
    .line 642
    .line 643
    move-result-object v4
    :try_end_18
    .catch Ljava/io/IOException; {:try_start_18 .. :try_end_18} :catch_2
    .catch Lyqp; {:try_start_18 .. :try_end_18} :catch_9
    .catchall {:try_start_18 .. :try_end_18} :catchall_9

    .line 644
    if-nez v4, :cond_12

    .line 645
    .line 646
    :try_start_19
    new-instance v4, Lxnv;

    .line 647
    .line 648
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->getInputStream()Ljava/io/InputStream;

    .line 649
    .line 650
    .line 651
    move-result-object v5

    .line 652
    invoke-direct {v4, v5}, Lxnv;-><init>(Ljava/io/InputStream;)V
    :try_end_19
    .catch Ljava/io/IOException; {:try_start_19 .. :try_end_19} :catch_2
    .catch Lyqp; {:try_start_19 .. :try_end_19} :catch_9
    .catchall {:try_start_19 .. :try_end_19} :catchall_b

    .line 653
    .line 654
    .line 655
    goto :goto_e

    .line 656
    :cond_12
    :try_start_1a
    new-instance v5, Lxnv;

    .line 657
    .line 658
    invoke-direct {v5, v4}, Lxnv;-><init>(Ljava/io/InputStream;)V
    :try_end_1a
    .catch Ljava/io/IOException; {:try_start_1a .. :try_end_1a} :catch_2
    .catch Lyqp; {:try_start_1a .. :try_end_1a} :catch_9
    .catchall {:try_start_1a .. :try_end_1a} :catchall_9

    .line 659
    .line 660
    .line 661
    move-object v4, v5

    .line 662
    :goto_e
    if-eqz v0, :cond_13

    .line 663
    .line 664
    :try_start_1b
    new-instance v0, Ljava/util/zip/GZIPInputStream;

    .line 665
    .line 666
    iget v5, v1, Lyqs;->e:I

    .line 667
    .line 668
    invoke-direct {v0, v4, v5}, Ljava/util/zip/GZIPInputStream;-><init>(Ljava/io/InputStream;I)V
    :try_end_1b
    .catchall {:try_start_1b .. :try_end_1b} :catchall_2

    .line 669
    .line 670
    .line 671
    move-object v5, v0

    .line 672
    goto :goto_f

    .line 673
    :catchall_2
    move-exception v0

    .line 674
    move-object v3, v0

    .line 675
    move-object/from16 v17, v4

    .line 676
    .line 677
    goto/16 :goto_15

    .line 678
    .line 679
    :cond_13
    move-object v5, v4

    .line 680
    :goto_f
    :try_start_1c
    iget v0, v1, Lyqs;->d:I

    .line 681
    .line 682
    new-array v6, v0, [B

    .line 683
    .line 684
    move v13, v10

    .line 685
    const-wide/16 v11, 0x0

    .line 686
    .line 687
    :goto_10
    move v14, v7

    .line 688
    :goto_11
    if-ge v14, v0, :cond_15

    .line 689
    .line 690
    sub-int v13, v0, v14

    .line 691
    .line 692
    invoke-virtual {v5, v6, v14, v13}, Ljava/io/InputStream;->read([BII)I

    .line 693
    .line 694
    .line 695
    move-result v13

    .line 696
    move/from16 p0, v7

    .line 697
    .line 698
    move-wide v15, v8

    .line 699
    iget-wide v7, v4, Lxnv;->a:J
    :try_end_1c
    .catchall {:try_start_1c .. :try_end_1c} :catchall_5

    .line 700
    .line 701
    move-object/from16 v17, v4

    .line 702
    .line 703
    :try_start_1d
    iget-wide v3, v1, Lyqs;->l:J

    .line 704
    .line 705
    sub-long v11, v7, v11

    .line 706
    .line 707
    add-long/2addr v3, v11

    .line 708
    iput-wide v3, v1, Lyqs;->l:J

    .line 709
    .line 710
    if-ne v13, v10, :cond_14

    .line 711
    .line 712
    move-wide v11, v7

    .line 713
    goto :goto_12

    .line 714
    :cond_14
    add-int/2addr v14, v13

    .line 715
    move-wide v11, v7

    .line 716
    move-wide v8, v15

    .line 717
    move-object/from16 v4, v17

    .line 718
    .line 719
    move/from16 v7, p0

    .line 720
    .line 721
    goto :goto_11

    .line 722
    :cond_15
    move-object/from16 v17, v4

    .line 723
    .line 724
    move/from16 p0, v7

    .line 725
    .line 726
    move-wide v15, v8

    .line 727
    :goto_12
    if-eqz v14, :cond_16

    .line 728
    .line 729
    invoke-virtual {v1, v6, v14}, Lyqs;->k([BI)V

    .line 730
    .line 731
    .line 732
    invoke-virtual {v1}, Lyqs;->h()V
    :try_end_1d
    .catchall {:try_start_1d .. :try_end_1d} :catchall_4

    .line 733
    .line 734
    .line 735
    if-eq v13, v10, :cond_16

    .line 736
    .line 737
    move/from16 v7, p0

    .line 738
    .line 739
    move-wide v8, v15

    .line 740
    move-object/from16 v4, v17

    .line 741
    .line 742
    goto :goto_10

    .line 743
    :cond_16
    :try_start_1e
    invoke-virtual {v5}, Ljava/io/InputStream;->close()V
    :try_end_1e
    .catchall {:try_start_1e .. :try_end_1e} :catchall_7

    .line 744
    .line 745
    .line 746
    :try_start_1f
    invoke-virtual/range {v17 .. v17}, Lxnv;->close()V
    :try_end_1f
    .catch Ljava/io/IOException; {:try_start_1f .. :try_end_1f} :catch_2
    .catch Lyqp; {:try_start_1f .. :try_end_1f} :catch_9
    .catchall {:try_start_1f .. :try_end_1f} :catchall_9

    .line 747
    .line 748
    .line 749
    move-wide v8, v15

    .line 750
    :try_start_20
    invoke-virtual {v1, v8, v9}, Lyqs;->l(J)V
    :try_end_20
    .catch Lyqp; {:try_start_20 .. :try_end_20} :catch_b
    .catchall {:try_start_20 .. :try_end_20} :catchall_3

    .line 751
    .line 752
    .line 753
    goto :goto_1c

    .line 754
    :catchall_3
    move-exception v0

    .line 755
    move/from16 v3, p0

    .line 756
    .line 757
    goto :goto_19

    .line 758
    :catchall_4
    move-exception v0

    .line 759
    goto :goto_13

    .line 760
    :catchall_5
    move-exception v0

    .line 761
    move-object/from16 v17, v4

    .line 762
    .line 763
    :goto_13
    move-object v3, v0

    .line 764
    :try_start_21
    invoke-virtual {v5}, Ljava/io/InputStream;->close()V
    :try_end_21
    .catchall {:try_start_21 .. :try_end_21} :catchall_6

    .line 765
    .line 766
    .line 767
    goto :goto_14

    .line 768
    :catchall_6
    move-exception v0

    .line 769
    :try_start_22
    invoke-virtual {v3, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 770
    .line 771
    .line 772
    :goto_14
    throw v3
    :try_end_22
    .catchall {:try_start_22 .. :try_end_22} :catchall_7

    .line 773
    :catchall_7
    move-exception v0

    .line 774
    move-object v3, v0

    .line 775
    :goto_15
    :try_start_23
    invoke-virtual/range {v17 .. v17}, Lxnv;->close()V
    :try_end_23
    .catchall {:try_start_23 .. :try_end_23} :catchall_8

    .line 776
    .line 777
    .line 778
    goto :goto_16

    .line 779
    :catchall_8
    move-exception v0

    .line 780
    :try_start_24
    invoke-virtual {v3, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 781
    .line 782
    .line 783
    :goto_16
    throw v3
    :try_end_24
    .catch Ljava/io/IOException; {:try_start_24 .. :try_end_24} :catch_2
    .catch Lyqp; {:try_start_24 .. :try_end_24} :catch_9
    .catchall {:try_start_24 .. :try_end_24} :catchall_9

    .line 784
    :catch_2
    move-exception v0

    .line 785
    :try_start_25
    const-string v3, "failure during response body receive"

    .line 786
    .line 787
    invoke-virtual {v1, v3, v0}, Lyqs;->j(Ljava/lang/String;Ljava/lang/Exception;)V

    .line 788
    .line 789
    .line 790
    goto :goto_1a

    .line 791
    :catch_3
    move-exception v0

    .line 792
    const-string v3, "failure during response header receive"

    .line 793
    .line 794
    invoke-virtual {v1, v3, v0}, Lyqs;->j(Ljava/lang/String;Ljava/lang/Exception;)V

    .line 795
    .line 796
    .line 797
    goto :goto_1a

    .line 798
    :catch_4
    move-exception v0

    .line 799
    const-string v3, "failure during connect"

    .line 800
    .line 801
    invoke-virtual {v1, v3, v0}, Lyqs;->j(Ljava/lang/String;Ljava/lang/Exception;)V
    :try_end_25
    .catch Lyqp; {:try_start_25 .. :try_end_25} :catch_9
    .catchall {:try_start_25 .. :try_end_25} :catchall_9

    .line 802
    .line 803
    .line 804
    goto :goto_1a

    .line 805
    :catch_5
    move-exception v0

    .line 806
    move/from16 p0, v7

    .line 807
    .line 808
    :try_start_26
    new-instance v3, Lyqr;

    .line 809
    .line 810
    const-string v5, "invalid Content-Length request header value: %s"
    :try_end_26
    .catch Lyqr; {:try_start_26 .. :try_end_26} :catch_7
    .catch Lyqp; {:try_start_26 .. :try_end_26} :catch_9
    .catchall {:try_start_26 .. :try_end_26} :catchall_9

    .line 811
    .line 812
    const/4 v9, 0x1

    .line 813
    :try_start_27
    new-array v6, v9, [Ljava/lang/Object;

    .line 814
    .line 815
    aput-object v4, v6, p0

    .line 816
    .line 817
    invoke-static {v5, v6}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 818
    .line 819
    .line 820
    move-result-object v4

    .line 821
    invoke-direct {v3, v4, v0}, Lyqr;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 822
    .line 823
    .line 824
    throw v3
    :try_end_27
    .catch Lyqr; {:try_start_27 .. :try_end_27} :catch_6
    .catch Lyqp; {:try_start_27 .. :try_end_27} :catch_9
    .catchall {:try_start_27 .. :try_end_27} :catchall_a

    .line 825
    :catch_6
    move-exception v0

    .line 826
    goto :goto_17

    .line 827
    :catchall_9
    move-exception v0

    .line 828
    const/4 v9, 0x1

    .line 829
    goto :goto_18

    .line 830
    :catch_7
    move-exception v0

    .line 831
    const/4 v9, 0x1

    .line 832
    goto :goto_17

    .line 833
    :catch_8
    move-exception v0

    .line 834
    move v9, v3

    .line 835
    :goto_17
    :try_start_28
    const-string v3, "invalid request"

    .line 836
    .line 837
    invoke-virtual {v1, v3, v0}, Lyqs;->j(Ljava/lang/String;Ljava/lang/Exception;)V
    :try_end_28
    .catch Lyqp; {:try_start_28 .. :try_end_28} :catch_9
    .catchall {:try_start_28 .. :try_end_28} :catchall_a

    .line 838
    .line 839
    .line 840
    goto :goto_1a

    .line 841
    :catchall_a
    move-exception v0

    .line 842
    goto :goto_18

    .line 843
    :catchall_b
    move-exception v0

    .line 844
    move v9, v3

    .line 845
    :goto_18
    move v3, v9

    .line 846
    :goto_19
    if-eqz v3, :cond_17

    .line 847
    .line 848
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->disconnect()V

    .line 849
    .line 850
    .line 851
    :cond_17
    throw v0

    .line 852
    :catch_9
    :goto_1a
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->disconnect()V

    .line 853
    .line 854
    .line 855
    goto :goto_1c

    .line 856
    :goto_1b
    :try_start_29
    monitor-exit v1
    :try_end_29
    .catchall {:try_start_29 .. :try_end_29} :catchall_c

    .line 857
    throw v0

    .line 858
    :catchall_c
    move-exception v0

    .line 859
    goto :goto_1b

    .line 860
    :catch_a
    move-exception v0

    .line 861
    const-string v2, "failure during connection creation"

    .line 862
    .line 863
    invoke-virtual {v1, v2, v0}, Lyqs;->j(Ljava/lang/String;Ljava/lang/Exception;)V

    .line 864
    .line 865
    .line 866
    :catch_b
    :cond_18
    :goto_1c
    return-void
.end method
