.class public final Ladvw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladst;


# direct methods
.method private static final b(Ladtd;I)I
    .locals 1

    .line 1
    const-string v0, "Retry-After"

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ladtd;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-eqz p0, :cond_1

    .line 8
    .line 9
    new-instance p1, Laday;

    .line 10
    .line 11
    const-string v0, "\\d+"

    .line 12
    .line 13
    invoke-direct {p1, v0}, Laday;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p1, p0}, Laday;->e(Ljava/lang/CharSequence;)Z

    .line 17
    .line 18
    .line 19
    move-result p1

    .line 20
    if-eqz p1, :cond_0

    .line 21
    .line 22
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(Ljava/lang/String;)Ljava/lang/Integer;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-virtual {p0}, Ljava/lang/Number;->intValue()I

    .line 27
    .line 28
    .line 29
    move-result p1

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    const p1, 0x7fffffff

    .line 32
    .line 33
    .line 34
    :cond_1
    :goto_0
    return p1
.end method


# virtual methods
.method public final a(Ladvu;)Ladtd;
    .locals 33

    .line 1
    move-object/from16 v1, p1

    .line 2
    .line 3
    iget-object v0, v1, Ladvu;->c:Ladsz;

    .line 4
    .line 5
    sget-object v2, Lacuo;->a:Lacuo;

    .line 6
    .line 7
    move-object v6, v2

    .line 8
    const/16 v18, 0x0

    .line 9
    .line 10
    const/16 v19, 0x0

    .line 11
    .line 12
    move-object v2, v0

    .line 13
    const/4 v0, 0x1

    .line 14
    :goto_0
    if-nez v2, :cond_0

    .line 15
    .line 16
    const-string v7, "request"

    .line 17
    .line 18
    invoke-static {v7}, Lacyo;->i(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    :cond_0
    iget-object v7, v1, Ladvu;->a:Laduv;

    .line 22
    .line 23
    iget-object v8, v7, Laduv;->h:Laduo;

    .line 24
    .line 25
    if-nez v8, :cond_27

    .line 26
    .line 27
    monitor-enter v7

    .line 28
    :try_start_0
    iget-boolean v8, v7, Laduv;->j:Z

    .line 29
    .line 30
    if-nez v8, :cond_26

    .line 31
    .line 32
    iget-boolean v8, v7, Laduv;->i:Z

    .line 33
    .line 34
    if-nez v8, :cond_25

    .line 35
    .line 36
    iget-boolean v8, v7, Laduv;->l:Z

    .line 37
    .line 38
    if-nez v8, :cond_25

    .line 39
    .line 40
    iget-boolean v8, v7, Laduv;->k:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_5

    .line 41
    .line 42
    if-nez v8, :cond_25

    .line 43
    .line 44
    monitor-exit v7

    .line 45
    if-eqz v0, :cond_2

    .line 46
    .line 47
    iget-object v0, v7, Laduv;->a:Ladsw;

    .line 48
    .line 49
    iget-object v8, v1, Ladvu;->r:Lzxb;

    .line 50
    .line 51
    iget v9, v1, Ladvu;->e:I

    .line 52
    .line 53
    iget v10, v1, Ladvu;->f:I

    .line 54
    .line 55
    iget v11, v1, Ladvu;->d:I

    .line 56
    .line 57
    iget-boolean v13, v1, Ladvu;->o:Z

    .line 58
    .line 59
    move-object v12, v6

    .line 60
    new-instance v6, Laduz;

    .line 61
    .line 62
    iget-object v14, v2, Ladsz;->a:Ladss;

    .line 63
    .line 64
    invoke-virtual {v14}, Ladss;->j()Z

    .line 65
    .line 66
    .line 67
    move-result v15

    .line 68
    if-eqz v15, :cond_1

    .line 69
    .line 70
    iget-object v15, v1, Ladvu;->q:Ljavax/net/ssl/SSLSocketFactory;

    .line 71
    .line 72
    iget-object v4, v1, Ladvu;->k:Ljavax/net/ssl/HostnameVerifier;

    .line 73
    .line 74
    iget-object v3, v1, Ladvu;->h:Ladsc;

    .line 75
    .line 76
    move-object/from16 v27, v3

    .line 77
    .line 78
    move-object/from16 v26, v4

    .line 79
    .line 80
    move-object/from16 v25, v15

    .line 81
    .line 82
    goto :goto_1

    .line 83
    :cond_1
    const/16 v25, 0x0

    .line 84
    .line 85
    const/16 v26, 0x0

    .line 86
    .line 87
    const/16 v27, 0x0

    .line 88
    .line 89
    :goto_1
    iget-object v3, v8, Lzxb;->a:Ljava/lang/Object;

    .line 90
    .line 91
    move-object/from16 v16, v7

    .line 92
    .line 93
    iget-object v7, v0, Ladsw;->z:Laduf;

    .line 94
    .line 95
    iget-object v4, v14, Ladss;->b:Ljava/lang/String;

    .line 96
    .line 97
    iget v8, v14, Ladss;->c:I

    .line 98
    .line 99
    iget-object v14, v1, Ladvu;->j:Ladsn;

    .line 100
    .line 101
    iget-object v15, v1, Ladvu;->p:Ljavax/net/SocketFactory;

    .line 102
    .line 103
    iget-object v5, v1, Ladvu;->m:Ladrr;

    .line 104
    .line 105
    move-object/from16 v17, v2

    .line 106
    .line 107
    iget-object v2, v1, Ladvu;->l:Ljava/net/Proxy;

    .line 108
    .line 109
    move-object/from16 v29, v2

    .line 110
    .line 111
    iget-object v2, v1, Ladvu;->n:Ljava/net/ProxySelector;

    .line 112
    .line 113
    move-object/from16 v32, v2

    .line 114
    .line 115
    iget-object v2, v0, Ladsw;->r:Ljava/util/List;

    .line 116
    .line 117
    move-object/from16 v31, v2

    .line 118
    .line 119
    iget-object v2, v0, Ladsw;->s:Ljava/util/List;

    .line 120
    .line 121
    new-instance v20, Ladrp;

    .line 122
    .line 123
    move-object/from16 v30, v2

    .line 124
    .line 125
    move-object/from16 v21, v4

    .line 126
    .line 127
    move-object/from16 v28, v5

    .line 128
    .line 129
    move/from16 v22, v8

    .line 130
    .line 131
    move-object/from16 v23, v14

    .line 132
    .line 133
    move-object/from16 v24, v15

    .line 134
    .line 135
    invoke-direct/range {v20 .. v32}, Ladrp;-><init>(Ljava/lang/String;ILadsn;Ljavax/net/SocketFactory;Ljavax/net/ssl/SSLSocketFactory;Ljavax/net/ssl/HostnameVerifier;Ladsc;Ladrr;Ljava/net/Proxy;Ljava/util/List;Ljava/util/List;Ljava/net/ProxySelector;)V

    .line 136
    .line 137
    .line 138
    move-object/from16 v14, v20

    .line 139
    .line 140
    iget-object v15, v0, Ladsw;->B:Lzxb;

    .line 141
    .line 142
    move-object v8, v3

    .line 143
    check-cast v8, Laduy;

    .line 144
    .line 145
    move-object v2, v12

    .line 146
    move v12, v9

    .line 147
    invoke-direct/range {v6 .. v17}, Laduz;-><init>(Laduf;Laduy;IIIIZLadrp;Lzxb;Laduv;Ladsz;)V

    .line 148
    .line 149
    .line 150
    move-object/from16 v4, v16

    .line 151
    .line 152
    move-object/from16 v3, v17

    .line 153
    .line 154
    new-instance v0, Ladur;

    .line 155
    .line 156
    invoke-direct {v0, v6, v7}, Ladur;-><init>(Laduz;Laduf;)V

    .line 157
    .line 158
    .line 159
    iput-object v0, v4, Laduv;->q:Ladur;

    .line 160
    .line 161
    goto :goto_2

    .line 162
    :cond_2
    move-object v3, v2

    .line 163
    move-object v2, v6

    .line 164
    move-object v4, v7

    .line 165
    :goto_2
    :try_start_1
    iget-boolean v0, v4, Laduv;->n:Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    .line 166
    .line 167
    if-nez v0, :cond_24

    .line 168
    .line 169
    :try_start_2
    invoke-virtual {v1, v3}, Ladvu;->a(Ladsz;)Ladtd;

    .line 170
    .line 171
    .line 172
    move-result-object v0
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_3

    .line 173
    :try_start_3
    new-instance v5, Ladtc;

    .line 174
    .line 175
    invoke-direct {v5, v0}, Ladtc;-><init>(Ladtd;)V

    .line 176
    .line 177
    .line 178
    invoke-virtual {v5, v3}, Ladtc;->g(Ladsz;)V

    .line 179
    .line 180
    .line 181
    if-eqz v18, :cond_3

    .line 182
    .line 183
    invoke-static/range {v18 .. v18}, Laeib;->d(Ladtd;)Ladtd;

    .line 184
    .line 185
    .line 186
    move-result-object v0

    .line 187
    goto :goto_3

    .line 188
    :cond_3
    const/4 v0, 0x0

    .line 189
    :goto_3
    iput-object v0, v5, Ladtc;->f:Ladtd;

    .line 190
    .line 191
    invoke-virtual {v5}, Ladtc;->a()Ladtd;

    .line 192
    .line 193
    .line 194
    move-result-object v0

    .line 195
    iget-object v3, v4, Laduv;->h:Laduo;

    .line 196
    .line 197
    if-eqz v3, :cond_4

    .line 198
    .line 199
    invoke-virtual {v3}, Laduo;->b()Laduw;

    .line 200
    .line 201
    .line 202
    move-result-object v5

    .line 203
    iget-object v5, v5, Laduw;->b:Ladtg;

    .line 204
    .line 205
    goto :goto_4

    .line 206
    :cond_4
    const/4 v5, 0x0

    .line 207
    :goto_4
    iget v6, v0, Ladtd;->d:I

    .line 208
    .line 209
    iget-object v7, v0, Ladtd;->a:Ladsz;

    .line 210
    .line 211
    iget-object v8, v7, Ladsz;->b:Ljava/lang/String;

    .line 212
    .line 213
    const/16 v9, 0x134

    .line 214
    .line 215
    const/16 v10, 0x133

    .line 216
    .line 217
    if-eq v6, v10, :cond_e

    .line 218
    .line 219
    if-eq v6, v9, :cond_e

    .line 220
    .line 221
    const/16 v11, 0x191

    .line 222
    .line 223
    if-eq v6, v11, :cond_10

    .line 224
    .line 225
    const/16 v11, 0x1a5

    .line 226
    .line 227
    if-eq v6, v11, :cond_c

    .line 228
    .line 229
    const/16 v3, 0x1f7

    .line 230
    .line 231
    if-eq v6, v3, :cond_a

    .line 232
    .line 233
    const/16 v3, 0x197

    .line 234
    .line 235
    if-eq v6, v3, :cond_8

    .line 236
    .line 237
    const/16 v3, 0x198

    .line 238
    .line 239
    if-eq v6, v3, :cond_5

    .line 240
    .line 241
    packed-switch v6, :pswitch_data_0

    .line 242
    .line 243
    .line 244
    goto/16 :goto_6

    .line 245
    .line 246
    :cond_5
    iget-boolean v5, v1, Ladvu;->o:Z

    .line 247
    .line 248
    if-eqz v5, :cond_10

    .line 249
    .line 250
    iget-object v5, v7, Ladsz;->d:Ladtb;

    .line 251
    .line 252
    if-eqz v5, :cond_6

    .line 253
    .line 254
    invoke-virtual {v5}, Ladtb;->c()Z

    .line 255
    .line 256
    .line 257
    move-result v5

    .line 258
    if-nez v5, :cond_10

    .line 259
    .line 260
    :cond_6
    iget-object v5, v0, Ladtd;->k:Ladtd;

    .line 261
    .line 262
    if-eqz v5, :cond_7

    .line 263
    .line 264
    iget v5, v5, Ladtd;->d:I

    .line 265
    .line 266
    if-eq v5, v3, :cond_10

    .line 267
    .line 268
    :cond_7
    const/4 v3, 0x0

    .line 269
    invoke-static {v0, v3}, Ladvw;->b(Ladtd;I)I

    .line 270
    .line 271
    .line 272
    move-result v5

    .line 273
    if-lez v5, :cond_17

    .line 274
    .line 275
    goto/16 :goto_6

    .line 276
    .line 277
    :cond_8
    if-nez v5, :cond_9

    .line 278
    .line 279
    invoke-static {}, Lacyo;->g()V

    .line 280
    .line 281
    .line 282
    :cond_9
    iget-object v3, v5, Ladtg;->b:Ljava/net/Proxy;

    .line 283
    .line 284
    invoke-virtual {v3}, Ljava/net/Proxy;->type()Ljava/net/Proxy$Type;

    .line 285
    .line 286
    .line 287
    move-result-object v3

    .line 288
    sget-object v5, Ljava/net/Proxy$Type;->HTTP:Ljava/net/Proxy$Type;

    .line 289
    .line 290
    if-eq v3, v5, :cond_10

    .line 291
    .line 292
    new-instance v0, Ljava/net/ProtocolException;

    .line 293
    .line 294
    const-string v1, "Received HTTP_PROXY_AUTH (407) code while not using proxy"

    .line 295
    .line 296
    invoke-direct {v0, v1}, Ljava/net/ProtocolException;-><init>(Ljava/lang/String;)V

    .line 297
    .line 298
    .line 299
    throw v0

    .line 300
    :cond_a
    iget-object v5, v0, Ladtd;->k:Ladtd;

    .line 301
    .line 302
    if-eqz v5, :cond_b

    .line 303
    .line 304
    iget v5, v5, Ladtd;->d:I

    .line 305
    .line 306
    if-eq v5, v3, :cond_10

    .line 307
    .line 308
    :cond_b
    const v3, 0x7fffffff

    .line 309
    .line 310
    .line 311
    invoke-static {v0, v3}, Ladvw;->b(Ladtd;I)I

    .line 312
    .line 313
    .line 314
    move-result v3

    .line 315
    if-nez v3, :cond_10

    .line 316
    .line 317
    goto/16 :goto_9

    .line 318
    .line 319
    :cond_c
    iget-object v5, v7, Ladsz;->d:Ladtb;

    .line 320
    .line 321
    if-eqz v5, :cond_d

    .line 322
    .line 323
    invoke-virtual {v5}, Ladtb;->c()Z

    .line 324
    .line 325
    .line 326
    move-result v5

    .line 327
    if-nez v5, :cond_10

    .line 328
    .line 329
    :cond_d
    if-eqz v3, :cond_10

    .line 330
    .line 331
    iget-object v5, v3, Laduo;->e:Ladur;

    .line 332
    .line 333
    iget-object v5, v5, Ladur;->f:Laduz;

    .line 334
    .line 335
    iget-object v5, v5, Laduz;->a:Ladrp;

    .line 336
    .line 337
    iget-object v5, v5, Ladrp;->i:Ladss;

    .line 338
    .line 339
    iget-object v5, v5, Ladss;->b:Ljava/lang/String;

    .line 340
    .line 341
    iget-object v6, v3, Laduo;->b:Ladvs;

    .line 342
    .line 343
    invoke-interface {v6}, Ladvs;->c()Ladvr;

    .line 344
    .line 345
    .line 346
    move-result-object v6

    .line 347
    invoke-interface {v6}, Ladvr;->a()Ladtg;

    .line 348
    .line 349
    .line 350
    move-result-object v6

    .line 351
    iget-object v6, v6, Ladtg;->a:Ladrp;

    .line 352
    .line 353
    iget-object v6, v6, Ladrp;->i:Ladss;

    .line 354
    .line 355
    iget-object v6, v6, Ladss;->b:Ljava/lang/String;

    .line 356
    .line 357
    invoke-static {v5, v6}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 358
    .line 359
    .line 360
    move-result v5

    .line 361
    if-nez v5, :cond_10

    .line 362
    .line 363
    invoke-virtual {v3}, Laduo;->b()Laduw;

    .line 364
    .line 365
    .line 366
    move-result-object v3

    .line 367
    monitor-enter v3
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 368
    const/4 v5, 0x1

    .line 369
    :try_start_4
    iput-boolean v5, v3, Laduw;->i:Z
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 370
    .line 371
    :try_start_5
    monitor-exit v3

    .line 372
    goto/16 :goto_9

    .line 373
    .line 374
    :catchall_0
    move-exception v0

    .line 375
    monitor-exit v3

    .line 376
    throw v0

    .line 377
    :cond_e
    :pswitch_0
    iget-object v3, v1, Ladvu;->a:Laduv;

    .line 378
    .line 379
    iget-object v3, v3, Laduv;->a:Ladsw;

    .line 380
    .line 381
    iget-boolean v3, v3, Ladsw;->h:Z

    .line 382
    .line 383
    if-eqz v3, :cond_10

    .line 384
    .line 385
    const-string v3, "Location"

    .line 386
    .line 387
    invoke-virtual {v0, v3}, Ladtd;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 388
    .line 389
    .line 390
    move-result-object v3

    .line 391
    if-eqz v3, :cond_10

    .line 392
    .line 393
    iget-object v5, v7, Ladsz;->a:Ladss;

    .line 394
    .line 395
    invoke-virtual {v5, v3}, Ladss;->i(Ljava/lang/String;)Ladsr;

    .line 396
    .line 397
    .line 398
    move-result-object v3

    .line 399
    if-eqz v3, :cond_f

    .line 400
    .line 401
    invoke-virtual {v3}, Ladsr;->a()Ladss;

    .line 402
    .line 403
    .line 404
    move-result-object v3

    .line 405
    goto :goto_5

    .line 406
    :cond_f
    const/4 v3, 0x0

    .line 407
    :goto_5
    if-nez v3, :cond_11

    .line 408
    .line 409
    :cond_10
    :goto_6
    const/4 v7, 0x0

    .line 410
    goto :goto_9

    .line 411
    :cond_11
    iget-object v11, v3, Ladss;->a:Ljava/lang/String;

    .line 412
    .line 413
    iget-object v12, v5, Ladss;->a:Ljava/lang/String;

    .line 414
    .line 415
    invoke-static {v11, v12}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 416
    .line 417
    .line 418
    new-instance v11, Ladsy;

    .line 419
    .line 420
    invoke-direct {v11, v7}, Ladsy;-><init>(Ladsz;)V

    .line 421
    .line 422
    .line 423
    invoke-static {v8}, Ladcl;->y(Ljava/lang/String;)Z

    .line 424
    .line 425
    .line 426
    move-result v12

    .line 427
    if-eqz v12, :cond_15

    .line 428
    .line 429
    const-string v12, "method"

    .line 430
    .line 431
    if-nez v8, :cond_12

    .line 432
    .line 433
    invoke-static {v12}, Lacyo;->i(Ljava/lang/String;)V

    .line 434
    .line 435
    .line 436
    :cond_12
    const/16 v12, 0x12f

    .line 437
    .line 438
    if-ne v6, v12, :cond_13

    .line 439
    .line 440
    const-string v6, "PROPFIND"

    .line 441
    .line 442
    invoke-static {v8, v6}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 443
    .line 444
    .line 445
    move-result v6

    .line 446
    if-nez v6, :cond_14

    .line 447
    .line 448
    goto :goto_7

    .line 449
    :cond_13
    if-eq v6, v10, :cond_14

    .line 450
    .line 451
    if-eq v6, v9, :cond_14

    .line 452
    .line 453
    const-string v6, "PROPFIND"

    .line 454
    .line 455
    invoke-static {v8, v6}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 456
    .line 457
    .line 458
    move-result v6

    .line 459
    if-nez v6, :cond_14

    .line 460
    .line 461
    const-string v6, "QUERY"

    .line 462
    .line 463
    invoke-static {v8, v6}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 464
    .line 465
    .line 466
    move-result v6

    .line 467
    if-nez v6, :cond_14

    .line 468
    .line 469
    :goto_7
    const-string v6, "GET"

    .line 470
    .line 471
    const/4 v9, 0x0

    .line 472
    invoke-virtual {v11, v6, v9}, Ladsy;->d(Ljava/lang/String;Ladtb;)V

    .line 473
    .line 474
    .line 475
    const-string v6, "Transfer-Encoding"

    .line 476
    .line 477
    invoke-virtual {v11, v6}, Ladsy;->e(Ljava/lang/String;)V

    .line 478
    .line 479
    .line 480
    const-string v6, "Content-Length"

    .line 481
    .line 482
    invoke-virtual {v11, v6}, Ladsy;->e(Ljava/lang/String;)V

    .line 483
    .line 484
    .line 485
    const-string v6, "Content-Type"

    .line 486
    .line 487
    invoke-virtual {v11, v6}, Ladsy;->e(Ljava/lang/String;)V

    .line 488
    .line 489
    .line 490
    goto :goto_8

    .line 491
    :cond_14
    iget-object v6, v7, Ladsz;->d:Ladtb;

    .line 492
    .line 493
    invoke-virtual {v11, v8, v6}, Ladsy;->d(Ljava/lang/String;Ladtb;)V

    .line 494
    .line 495
    .line 496
    :cond_15
    :goto_8
    invoke-static {v5, v3}, Ladtq;->j(Ladss;Ladss;)Z

    .line 497
    .line 498
    .line 499
    move-result v5

    .line 500
    if-nez v5, :cond_16

    .line 501
    .line 502
    const-string v5, "Authorization"

    .line 503
    .line 504
    invoke-virtual {v11, v5}, Ladsy;->e(Ljava/lang/String;)V

    .line 505
    .line 506
    .line 507
    :cond_16
    iput-object v3, v11, Ladsy;->a:Ljava/lang/Object;

    .line 508
    .line 509
    new-instance v7, Ladsz;

    .line 510
    .line 511
    invoke-direct {v7, v11}, Ladsz;-><init>(Ladsy;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 512
    .line 513
    .line 514
    :cond_17
    :goto_9
    if-nez v7, :cond_18

    .line 515
    .line 516
    :try_start_6
    iget-object v1, v4, Laduv;->c:Ladso;
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 517
    .line 518
    goto :goto_a

    .line 519
    :cond_18
    :try_start_7
    iget-object v3, v7, Ladsz;->d:Ladtb;

    .line 520
    .line 521
    if-eqz v3, :cond_19

    .line 522
    .line 523
    invoke-virtual {v3}, Ladtb;->c()Z

    .line 524
    .line 525
    .line 526
    move-result v3
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 527
    if-eqz v3, :cond_19

    .line 528
    .line 529
    :try_start_8
    iget-object v1, v4, Laduv;->c:Ladso;
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_1

    .line 530
    .line 531
    :goto_a
    const/4 v5, 0x0

    .line 532
    invoke-virtual {v4, v5}, Laduv;->j(Z)V

    .line 533
    .line 534
    .line 535
    return-object v0

    .line 536
    :catchall_1
    move-exception v0

    .line 537
    const/4 v5, 0x0

    .line 538
    move v3, v5

    .line 539
    goto/16 :goto_11

    .line 540
    .line 541
    :cond_19
    :try_start_9
    iget-object v3, v0, Ladtd;->g:Ladtf;

    .line 542
    .line 543
    invoke-static {v3}, Ladto;->j(Ljava/io/Closeable;)V

    .line 544
    .line 545
    .line 546
    add-int/lit8 v3, v19, 0x1

    .line 547
    .line 548
    const/16 v6, 0x14

    .line 549
    .line 550
    if-gt v3, v6, :cond_1a

    .line 551
    .line 552
    iget-object v6, v4, Laduv;->c:Ladso;
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 553
    .line 554
    const/4 v6, 0x1

    .line 555
    invoke-virtual {v4, v6}, Laduv;->j(Z)V

    .line 556
    .line 557
    .line 558
    move-object/from16 v18, v0

    .line 559
    .line 560
    move/from16 v19, v3

    .line 561
    .line 562
    const/4 v0, 0x1

    .line 563
    move-object v3, v2

    .line 564
    move-object v2, v7

    .line 565
    goto/16 :goto_f

    .line 566
    .line 567
    :cond_1a
    :try_start_a
    iget-object v0, v4, Laduv;->c:Ladso;

    .line 568
    .line 569
    new-instance v0, Ljava/net/ProtocolException;

    .line 570
    .line 571
    const-string v1, "Too many follow-up requests: "

    .line 572
    .line 573
    invoke-static {v3, v1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 574
    .line 575
    .line 576
    move-result-object v1

    .line 577
    invoke-direct {v0, v1}, Ljava/net/ProtocolException;-><init>(Ljava/lang/String;)V

    .line 578
    .line 579
    .line 580
    throw v0

    .line 581
    :catch_0
    move-exception v0

    .line 582
    const/4 v5, 0x0

    .line 583
    const/4 v9, 0x0

    .line 584
    instance-of v6, v0, Ladwg;

    .line 585
    .line 586
    iget-boolean v7, v1, Ladvu;->o:Z

    .line 587
    .line 588
    if-eqz v7, :cond_21

    .line 589
    .line 590
    if-nez v6, :cond_1c

    .line 591
    .line 592
    iget-object v7, v3, Ladsz;->d:Ladtb;

    .line 593
    .line 594
    if-eqz v7, :cond_1b

    .line 595
    .line 596
    invoke-virtual {v7}, Ladtb;->c()Z

    .line 597
    .line 598
    .line 599
    move-result v7

    .line 600
    if-nez v7, :cond_21

    .line 601
    .line 602
    :cond_1b
    instance-of v7, v0, Ljava/io/FileNotFoundException;

    .line 603
    .line 604
    if-nez v7, :cond_21

    .line 605
    .line 606
    :cond_1c
    instance-of v7, v0, Ljava/net/ProtocolException;

    .line 607
    .line 608
    if-nez v7, :cond_21

    .line 609
    .line 610
    instance-of v7, v0, Ljava/io/InterruptedIOException;

    .line 611
    .line 612
    if-eqz v7, :cond_1d

    .line 613
    .line 614
    instance-of v7, v0, Ljava/net/SocketTimeoutException;

    .line 615
    .line 616
    if-eqz v7, :cond_21

    .line 617
    .line 618
    if-eqz v6, :cond_21

    .line 619
    .line 620
    goto :goto_b

    .line 621
    :cond_1d
    instance-of v6, v0, Ljavax/net/ssl/SSLHandshakeException;

    .line 622
    .line 623
    if-eqz v6, :cond_1e

    .line 624
    .line 625
    invoke-virtual {v0}, Ljava/io/IOException;->getCause()Ljava/lang/Throwable;

    .line 626
    .line 627
    .line 628
    move-result-object v6

    .line 629
    instance-of v6, v6, Ljava/security/cert/CertificateException;

    .line 630
    .line 631
    if-nez v6, :cond_21

    .line 632
    .line 633
    :cond_1e
    instance-of v6, v0, Ljavax/net/ssl/SSLPeerUnverifiedException;

    .line 634
    .line 635
    if-nez v6, :cond_21

    .line 636
    .line 637
    :goto_b
    iget-object v6, v4, Laduv;->o:Laduo;

    .line 638
    .line 639
    if-eqz v6, :cond_21

    .line 640
    .line 641
    iget-boolean v6, v6, Laduo;->d:Z

    .line 642
    .line 643
    const/4 v7, 0x1

    .line 644
    if-ne v6, v7, :cond_21

    .line 645
    .line 646
    iget-object v6, v4, Laduv;->q:Ladur;

    .line 647
    .line 648
    if-nez v6, :cond_1f

    .line 649
    .line 650
    invoke-static {}, Lacyo;->g()V

    .line 651
    .line 652
    .line 653
    :cond_1f
    iget-object v6, v6, Ladur;->f:Laduz;

    .line 654
    .line 655
    iget-object v7, v4, Laduv;->o:Laduo;

    .line 656
    .line 657
    if-eqz v7, :cond_20

    .line 658
    .line 659
    invoke-virtual {v7}, Laduo;->b()Laduw;

    .line 660
    .line 661
    .line 662
    move-result-object v7

    .line 663
    goto :goto_c

    .line 664
    :cond_20
    move-object v7, v9

    .line 665
    :goto_c
    invoke-virtual {v6, v7}, Laduz;->c(Laduw;)Z

    .line 666
    .line 667
    .line 668
    move-result v6

    .line 669
    if-eqz v6, :cond_21

    .line 670
    .line 671
    const/4 v6, 0x1

    .line 672
    goto :goto_d

    .line 673
    :cond_21
    move v6, v5

    .line 674
    :goto_d
    iget-object v7, v4, Laduv;->c:Ladso;

    .line 675
    .line 676
    if-nez v6, :cond_23

    .line 677
    .line 678
    sget v1, Ladto;->a:I

    .line 679
    .line 680
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 681
    .line 682
    .line 683
    move-result-object v1

    .line 684
    :goto_e
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 685
    .line 686
    .line 687
    move-result v2

    .line 688
    if-eqz v2, :cond_22

    .line 689
    .line 690
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 691
    .line 692
    .line 693
    move-result-object v2

    .line 694
    check-cast v2, Ljava/lang/Exception;

    .line 695
    .line 696
    invoke-static {v0, v2}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 697
    .line 698
    .line 699
    goto :goto_e

    .line 700
    :cond_22
    throw v0

    .line 701
    :cond_23
    invoke-static {v2, v0}, Lzws;->aX(Ljava/util/Collection;Ljava/lang/Object;)Ljava/util/List;

    .line 702
    .line 703
    .line 704
    move-result-object v0
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_3

    .line 705
    const/4 v6, 0x1

    .line 706
    invoke-virtual {v4, v6}, Laduv;->j(Z)V

    .line 707
    .line 708
    .line 709
    move-object v2, v3

    .line 710
    move-object v3, v0

    .line 711
    move v0, v5

    .line 712
    :goto_f
    move-object v6, v3

    .line 713
    goto/16 :goto_0

    .line 714
    .line 715
    :cond_24
    const/4 v6, 0x1

    .line 716
    :try_start_b
    new-instance v0, Ljava/io/IOException;

    .line 717
    .line 718
    const-string v1, "Canceled"

    .line 719
    .line 720
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 721
    .line 722
    .line 723
    throw v0
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_2

    .line 724
    :catchall_2
    move-exception v0

    .line 725
    goto :goto_10

    .line 726
    :catchall_3
    move-exception v0

    .line 727
    const/4 v6, 0x1

    .line 728
    :goto_10
    move v3, v6

    .line 729
    :goto_11
    invoke-virtual {v4, v3}, Laduv;->j(Z)V

    .line 730
    .line 731
    .line 732
    throw v0

    .line 733
    :cond_25
    move-object v4, v7

    .line 734
    :try_start_c
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 735
    .line 736
    const-string v1, "Check failed."

    .line 737
    .line 738
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 739
    .line 740
    .line 741
    throw v0

    .line 742
    :cond_26
    move-object v4, v7

    .line 743
    const-string v0, "cannot make a new request because the previous response is still open: please call response.close()"

    .line 744
    .line 745
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 746
    .line 747
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 748
    .line 749
    .line 750
    throw v1
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_4

    .line 751
    :catchall_4
    move-exception v0

    .line 752
    goto :goto_12

    .line 753
    :catchall_5
    move-exception v0

    .line 754
    move-object v4, v7

    .line 755
    :goto_12
    monitor-exit v4

    .line 756
    throw v0

    .line 757
    :cond_27
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 758
    .line 759
    const-string v1, "Check failed."

    .line 760
    .line 761
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 762
    .line 763
    .line 764
    throw v0

    .line 765
    :pswitch_data_0
    .packed-switch 0x12c
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch
.end method
