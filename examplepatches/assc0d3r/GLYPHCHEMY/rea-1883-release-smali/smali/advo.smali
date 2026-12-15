.class public final Ladvo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladst;


# static fields
.field public static final a:Ladvo;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Ladvo;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ladvo;->a:Ladvo;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ladvu;)Ladtd;
    .locals 14

    .line 1
    iget-object v1, p1, Ladvu;->b:Laduo;

    .line 2
    .line 3
    if-nez v1, :cond_0

    .line 4
    .line 5
    invoke-static {}, Lacyo;->g()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p0, p1, Ladvu;->c:Ladsz;

    .line 9
    .line 10
    iget-object p1, p0, Ladsz;->d:Ladtb;

    .line 11
    .line 12
    iget-object v0, p0, Ladsz;->b:Ljava/lang/String;

    .line 13
    .line 14
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 15
    .line 16
    .line 17
    move-result-wide v6

    .line 18
    invoke-static {v0}, Ladcl;->y(Ljava/lang/String;)Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    const/4 v8, 0x1

    .line 23
    const/4 v9, 0x0

    .line 24
    if-eqz v0, :cond_1

    .line 25
    .line 26
    if-eqz p1, :cond_1

    .line 27
    .line 28
    move v0, v8

    .line 29
    goto :goto_0

    .line 30
    :cond_1
    move v0, v9

    .line 31
    :goto_0
    const-string v2, "Connection"

    .line 32
    .line 33
    invoke-virtual {p0, v2}, Ladsz;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    const-string v3, "upgrade"

    .line 38
    .line 39
    invoke-virtual {v3, v2}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 40
    .line 41
    .line 42
    move-result v10

    .line 43
    const/4 v11, 0x0

    .line 44
    :try_start_0
    const-string v2, "request"

    .line 45
    .line 46
    if-nez p0, :cond_2

    .line 47
    .line 48
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_5

    .line 49
    .line 50
    .line 51
    :cond_2
    :try_start_1
    iget-object v2, v1, Laduo;->a:Laduv;

    .line 52
    .line 53
    iget-object v3, v2, Laduv;->c:Ladso;

    .line 54
    .line 55
    iget-object v3, v1, Laduo;->b:Ladvs;

    .line 56
    .line 57
    invoke-interface {v3, p0}, Ladvs;->j(Ladsz;)V

    .line 58
    .line 59
    .line 60
    iget-object v2, v2, Laduv;->c:Ladso;

    .line 61
    .line 62
    invoke-virtual {v2, p0}, Ladso;->a(Ladsz;)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_4

    .line 63
    .line 64
    .line 65
    if-eqz v0, :cond_7

    .line 66
    .line 67
    :try_start_2
    const-string v0, "100-continue"

    .line 68
    .line 69
    const-string v2, "Expect"

    .line 70
    .line 71
    invoke-virtual {p0, v2}, Ladsz;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object v2

    .line 75
    invoke-virtual {v0, v2}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 76
    .line 77
    .line 78
    move-result v0
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_5

    .line 79
    if-eqz v0, :cond_3

    .line 80
    .line 81
    :try_start_3
    iget-object v0, v1, Laduo;->b:Ladvs;

    .line 82
    .line 83
    invoke-interface {v0}, Ladvs;->i()V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_1

    .line 84
    .line 85
    .line 86
    :try_start_4
    invoke-virtual {v1, v8}, Laduo;->a(Z)Ladtc;

    .line 87
    .line 88
    .line 89
    move-result-object v2
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_5

    .line 90
    :try_start_5
    invoke-virtual {v1}, Laduo;->e()V
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_0

    .line 91
    .line 92
    .line 93
    move-object v12, v2

    .line 94
    move v13, v9

    .line 95
    goto :goto_1

    .line 96
    :catch_0
    move-exception v0

    .line 97
    move-object p1, v0

    .line 98
    move-object v11, p1

    .line 99
    move-object v12, v2

    .line 100
    move v13, v8

    .line 101
    goto/16 :goto_4

    .line 102
    .line 103
    :catch_1
    move-exception v0

    .line 104
    move-object p1, v0

    .line 105
    :try_start_6
    iget-object v0, v1, Laduo;->a:Laduv;

    .line 106
    .line 107
    iget-object v0, v0, Laduv;->c:Ladso;

    .line 108
    .line 109
    invoke-virtual {v1, p1}, Laduo;->f(Ljava/io/IOException;)V

    .line 110
    .line 111
    .line 112
    throw p1
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_5

    .line 113
    :cond_3
    move v13, v8

    .line 114
    move-object v12, v11

    .line 115
    :goto_1
    if-eqz v12, :cond_4

    .line 116
    .line 117
    :try_start_7
    invoke-virtual {v1}, Laduo;->d()V

    .line 118
    .line 119
    .line 120
    invoke-virtual {v1}, Laduo;->b()Laduw;

    .line 121
    .line 122
    .line 123
    move-result-object p1

    .line 124
    invoke-virtual {p1}, Laduw;->e()Z

    .line 125
    .line 126
    .line 127
    move-result p1

    .line 128
    if-nez p1, :cond_8

    .line 129
    .line 130
    invoke-virtual {v1}, Laduo;->c()V

    .line 131
    .line 132
    .line 133
    goto :goto_2

    .line 134
    :cond_4
    const-string v0, "request"

    .line 135
    .line 136
    if-nez p0, :cond_5

    .line 137
    .line 138
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    :cond_5
    iput-boolean v9, v1, Laduo;->c:Z

    .line 142
    .line 143
    iget-object v0, p0, Ladsz;->d:Ladtb;

    .line 144
    .line 145
    if-nez v0, :cond_6

    .line 146
    .line 147
    invoke-static {}, Lacyo;->g()V

    .line 148
    .line 149
    .line 150
    :cond_6
    invoke-virtual {v0}, Ladtb;->b()J

    .line 151
    .line 152
    .line 153
    move-result-wide v3

    .line 154
    iget-object v0, v1, Laduo;->a:Laduv;

    .line 155
    .line 156
    iget-object v0, v0, Laduv;->c:Ladso;

    .line 157
    .line 158
    iget-object v0, v1, Laduo;->b:Ladvs;

    .line 159
    .line 160
    invoke-interface {v0, p0, v3, v4}, Ladvs;->d(Ladsz;J)Laeam;

    .line 161
    .line 162
    .line 163
    move-result-object v2

    .line 164
    new-instance v0, Ladul;

    .line 165
    .line 166
    const/4 v5, 0x0

    .line 167
    invoke-direct/range {v0 .. v5}, Ladul;-><init>(Laduo;Laeam;JZ)V

    .line 168
    .line 169
    .line 170
    new-instance v2, Laeag;

    .line 171
    .line 172
    invoke-direct {v2, v0}, Laeag;-><init>(Laeam;)V

    .line 173
    .line 174
    .line 175
    invoke-virtual {p1, v2}, Ladtb;->a(Ladzh;)V

    .line 176
    .line 177
    .line 178
    invoke-interface {v2}, Ladzh;->close()V
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_3

    .line 179
    .line 180
    .line 181
    goto :goto_2

    .line 182
    :cond_7
    :try_start_8
    invoke-virtual {v1}, Laduo;->d()V
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_5

    .line 183
    .line 184
    .line 185
    move v13, v8

    .line 186
    move-object v12, v11

    .line 187
    :cond_8
    :goto_2
    :try_start_9
    iget-object p1, v1, Laduo;->b:Ladvs;

    .line 188
    .line 189
    invoke-interface {p1}, Ladvs;->h()V
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_2

    .line 190
    .line 191
    .line 192
    goto :goto_5

    .line 193
    :catch_2
    move-exception v0

    .line 194
    move-object p1, v0

    .line 195
    :try_start_a
    iget-object v0, v1, Laduo;->a:Laduv;

    .line 196
    .line 197
    iget-object v0, v0, Laduv;->c:Ladso;

    .line 198
    .line 199
    invoke-virtual {v1, p1}, Laduo;->f(Ljava/io/IOException;)V

    .line 200
    .line 201
    .line 202
    throw p1
    :try_end_a
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_3

    .line 203
    :catch_3
    move-exception v0

    .line 204
    move-object p1, v0

    .line 205
    goto :goto_3

    .line 206
    :catch_4
    move-exception v0

    .line 207
    move-object p1, v0

    .line 208
    :try_start_b
    iget-object v0, v1, Laduo;->a:Laduv;

    .line 209
    .line 210
    iget-object v0, v0, Laduv;->c:Ladso;

    .line 211
    .line 212
    invoke-virtual {v1, p1}, Laduo;->f(Ljava/io/IOException;)V

    .line 213
    .line 214
    .line 215
    throw p1
    :try_end_b
    .catch Ljava/io/IOException; {:try_start_b .. :try_end_b} :catch_5

    .line 216
    :catch_5
    move-exception v0

    .line 217
    move-object p1, v0

    .line 218
    move v13, v8

    .line 219
    move-object v12, v11

    .line 220
    :goto_3
    move-object v11, p1

    .line 221
    :goto_4
    nop

    .line 222
    instance-of p1, v11, Ladwg;

    .line 223
    .line 224
    if-nez p1, :cond_1e

    .line 225
    .line 226
    iget-boolean p1, v1, Laduo;->d:Z

    .line 227
    .line 228
    if-eqz p1, :cond_1d

    .line 229
    .line 230
    :goto_5
    if-nez v12, :cond_a

    .line 231
    .line 232
    :try_start_c
    invoke-virtual {v1, v9}, Laduo;->a(Z)Ladtc;

    .line 233
    .line 234
    .line 235
    move-result-object v12

    .line 236
    if-nez v12, :cond_9

    .line 237
    .line 238
    invoke-static {}, Lacyo;->g()V

    .line 239
    .line 240
    .line 241
    :cond_9
    if-eqz v13, :cond_a

    .line 242
    .line 243
    invoke-virtual {v1}, Laduo;->e()V

    .line 244
    .line 245
    .line 246
    move v13, v9

    .line 247
    :cond_a
    invoke-virtual {v12, p0}, Ladtc;->g(Ladsz;)V

    .line 248
    .line 249
    .line 250
    invoke-virtual {v1}, Laduo;->b()Laduw;

    .line 251
    .line 252
    .line 253
    move-result-object p1

    .line 254
    iget-object p1, p1, Laduw;->d:Ladsp;

    .line 255
    .line 256
    iput-object p1, v12, Ladtc;->c:Ladsp;

    .line 257
    .line 258
    iput-wide v6, v12, Ladtc;->g:J

    .line 259
    .line 260
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 261
    .line 262
    .line 263
    move-result-wide v2

    .line 264
    iput-wide v2, v12, Ladtc;->h:J

    .line 265
    .line 266
    invoke-virtual {v12}, Ladtc;->a()Ladtd;

    .line 267
    .line 268
    .line 269
    move-result-object p1

    .line 270
    iget v0, p1, Ladtd;->d:I

    .line 271
    .line 272
    move v12, v0

    .line 273
    :goto_6
    const/16 v0, 0x64

    .line 274
    .line 275
    if-eq v12, v0, :cond_b

    .line 276
    .line 277
    const/16 v0, 0x66

    .line 278
    .line 279
    if-lt v12, v0, :cond_e

    .line 280
    .line 281
    const/16 v0, 0xc8

    .line 282
    .line 283
    if-ge v12, v0, :cond_e

    .line 284
    .line 285
    :cond_b
    invoke-virtual {v1, v9}, Laduo;->a(Z)Ladtc;

    .line 286
    .line 287
    .line 288
    move-result-object p1

    .line 289
    if-nez p1, :cond_c

    .line 290
    .line 291
    invoke-static {}, Lacyo;->g()V

    .line 292
    .line 293
    .line 294
    :cond_c
    if-eqz v13, :cond_d

    .line 295
    .line 296
    invoke-virtual {v1}, Laduo;->e()V

    .line 297
    .line 298
    .line 299
    :cond_d
    invoke-virtual {p1, p0}, Ladtc;->g(Ladsz;)V

    .line 300
    .line 301
    .line 302
    invoke-virtual {v1}, Laduo;->b()Laduw;

    .line 303
    .line 304
    .line 305
    move-result-object v0

    .line 306
    iget-object v0, v0, Laduw;->d:Ladsp;

    .line 307
    .line 308
    iput-object v0, p1, Ladtc;->c:Ladsp;

    .line 309
    .line 310
    iput-wide v6, p1, Ladtc;->g:J

    .line 311
    .line 312
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 313
    .line 314
    .line 315
    move-result-wide v2

    .line 316
    iput-wide v2, p1, Ladtc;->h:J

    .line 317
    .line 318
    invoke-virtual {p1}, Ladtc;->a()Ladtd;

    .line 319
    .line 320
    .line 321
    move-result-object p1

    .line 322
    iget v12, p1, Ladtd;->d:I

    .line 323
    .line 324
    goto :goto_6

    .line 325
    :cond_e
    iget-object p0, v1, Laduo;->a:Laduv;

    .line 326
    .line 327
    iget-object p0, p0, Laduv;->c:Ladso;

    .line 328
    .line 329
    invoke-virtual {p0}, Ladso;->b()V

    .line 330
    .line 331
    .line 332
    const/16 p0, 0x65

    .line 333
    .line 334
    if-ne v12, p0, :cond_10

    .line 335
    .line 336
    invoke-virtual {v1}, Laduo;->b()Laduw;

    .line 337
    .line 338
    .line 339
    move-result-object p0

    .line 340
    invoke-virtual {p0}, Laduw;->e()Z

    .line 341
    .line 342
    .line 343
    move-result p0

    .line 344
    if-nez p0, :cond_f

    .line 345
    .line 346
    const-string p0, "upgrade"

    .line 347
    .line 348
    const-string v0, "Connection"

    .line 349
    .line 350
    invoke-virtual {p1, v0}, Ladtd;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 351
    .line 352
    .line 353
    move-result-object v0

    .line 354
    invoke-virtual {p0, v0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 355
    .line 356
    .line 357
    move-result p0

    .line 358
    if-eqz p0, :cond_10

    .line 359
    .line 360
    move p0, v8

    .line 361
    goto :goto_7

    .line 362
    :cond_f
    new-instance p0, Ljava/net/ProtocolException;

    .line 363
    .line 364
    const-string p1, "Unexpected 101 code on HTTP/2 connection"

    .line 365
    .line 366
    invoke-direct {p0, p1}, Ljava/net/ProtocolException;-><init>(Ljava/lang/String;)V

    .line 367
    .line 368
    .line 369
    throw p0

    .line 370
    :cond_10
    move p0, v9

    .line 371
    :goto_7
    if-eqz v10, :cond_16

    .line 372
    .line 373
    if-eqz p0, :cond_16

    .line 374
    .line 375
    new-instance p0, Ladtc;

    .line 376
    .line 377
    invoke-direct {p0, p1}, Ladtc;-><init>(Ladtd;)V

    .line 378
    .line 379
    .line 380
    new-instance v0, Ladtm;

    .line 381
    .line 382
    iget-object p1, p1, Ladtd;->g:Ladtf;

    .line 383
    .line 384
    invoke-virtual {p1}, Ladtf;->jU()Ladsu;

    .line 385
    .line 386
    .line 387
    move-result-object v2

    .line 388
    invoke-virtual {p1}, Ladtf;->a()J

    .line 389
    .line 390
    .line 391
    move-result-wide v3

    .line 392
    invoke-direct {v0, v2, v3, v4}, Ladtm;-><init>(Ladsu;J)V

    .line 393
    .line 394
    .line 395
    iput-object v0, p0, Ladtc;->d:Ladtf;

    .line 396
    .line 397
    iget-object p1, v1, Laduo;->a:Laduv;

    .line 398
    .line 399
    iget-boolean v0, p1, Laduv;->g:Z

    .line 400
    .line 401
    if-nez v0, :cond_15

    .line 402
    .line 403
    iput-boolean v8, p1, Laduv;->g:Z

    .line 404
    .line 405
    iget-object v0, p1, Laduv;->d:Laduu;

    .line 406
    .line 407
    invoke-virtual {v0}, Ladzd;->e()Z

    .line 408
    .line 409
    .line 410
    monitor-enter p1
    :try_end_c
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_7

    .line 411
    :try_start_d
    iget-object v0, p1, Laduv;->o:Laduo;

    .line 412
    .line 413
    if-eqz v0, :cond_14

    .line 414
    .line 415
    iget-boolean v0, p1, Laduv;->k:Z

    .line 416
    .line 417
    if-nez v0, :cond_13

    .line 418
    .line 419
    iget-boolean v0, p1, Laduv;->l:Z

    .line 420
    .line 421
    if-nez v0, :cond_13

    .line 422
    .line 423
    iget-boolean v0, p1, Laduv;->i:Z

    .line 424
    .line 425
    if-nez v0, :cond_12

    .line 426
    .line 427
    iget-boolean v0, p1, Laduv;->j:Z

    .line 428
    .line 429
    if-eqz v0, :cond_11

    .line 430
    .line 431
    iput-boolean v9, p1, Laduv;->j:Z

    .line 432
    .line 433
    iput-boolean v8, p1, Laduv;->k:Z

    .line 434
    .line 435
    iput-boolean v8, p1, Laduv;->l:Z
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_0

    .line 436
    .line 437
    :try_start_e
    monitor-exit p1

    .line 438
    iget-object p1, v1, Laduo;->b:Ladvs;

    .line 439
    .line 440
    invoke-interface {p1}, Ladvs;->c()Ladvr;

    .line 441
    .line 442
    .line 443
    move-result-object p1

    .line 444
    check-cast p1, Laduw;

    .line 445
    .line 446
    iget-object v0, p1, Laduw;->c:Ljava/net/Socket;

    .line 447
    .line 448
    invoke-virtual {v0, v9}, Ljava/net/Socket;->setSoTimeout(I)V

    .line 449
    .line 450
    .line 451
    invoke-virtual {p1}, Laduw;->g()V

    .line 452
    .line 453
    .line 454
    new-instance p1, Ladun;

    .line 455
    .line 456
    invoke-direct {p1, v1}, Ladun;-><init>(Laduo;)V

    .line 457
    .line 458
    .line 459
    iput-object p1, p0, Ladtc;->e:Laean;

    .line 460
    .line 461
    invoke-virtual {p0}, Ladtc;->a()Ladtd;

    .line 462
    .line 463
    .line 464
    move-result-object p0
    :try_end_e
    .catch Ljava/io/IOException; {:try_start_e .. :try_end_e} :catch_7

    .line 465
    goto :goto_8

    .line 466
    :cond_11
    :try_start_f
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 467
    .line 468
    const-string v0, "Check failed."

    .line 469
    .line 470
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 471
    .line 472
    .line 473
    throw p0

    .line 474
    :cond_12
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 475
    .line 476
    const-string v0, "Check failed."

    .line 477
    .line 478
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 479
    .line 480
    .line 481
    throw p0

    .line 482
    :cond_13
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 483
    .line 484
    const-string v0, "Check failed."

    .line 485
    .line 486
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 487
    .line 488
    .line 489
    throw p0

    .line 490
    :cond_14
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 491
    .line 492
    const-string v0, "Check failed."

    .line 493
    .line 494
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 495
    .line 496
    .line 497
    throw p0
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_0

    .line 498
    :catchall_0
    move-exception v0

    .line 499
    move-object p0, v0

    .line 500
    :try_start_10
    monitor-exit p1

    .line 501
    throw p0

    .line 502
    :cond_15
    const-string p0, "Check failed."

    .line 503
    .line 504
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 505
    .line 506
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 507
    .line 508
    .line 509
    throw p1
    :try_end_10
    .catch Ljava/io/IOException; {:try_start_10 .. :try_end_10} :catch_7

    .line 510
    :cond_16
    :try_start_11
    const-string p0, "Content-Type"

    .line 511
    .line 512
    invoke-virtual {p1, p0}, Ladtd;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 513
    .line 514
    .line 515
    move-result-object p0

    .line 516
    iget-object v0, v1, Laduo;->b:Ladvs;

    .line 517
    .line 518
    invoke-interface {v0, p1}, Ladvs;->a(Ladtd;)J

    .line 519
    .line 520
    .line 521
    move-result-wide v3

    .line 522
    invoke-interface {v0, p1}, Ladvs;->f(Ladtd;)Laeao;

    .line 523
    .line 524
    .line 525
    move-result-object v2

    .line 526
    new-instance v0, Ladum;

    .line 527
    .line 528
    const/4 v5, 0x0

    .line 529
    invoke-direct/range {v0 .. v5}, Ladum;-><init>(Laduo;Laeao;JZ)V

    .line 530
    .line 531
    .line 532
    new-instance v2, Ladvv;

    .line 533
    .line 534
    new-instance v5, Laeai;

    .line 535
    .line 536
    invoke-direct {v5, v0}, Laeai;-><init>(Laeao;)V

    .line 537
    .line 538
    .line 539
    invoke-direct {v2, p0, v3, v4, v5}, Ladvv;-><init>(Ljava/lang/String;JLadzi;)V
    :try_end_11
    .catch Ljava/io/IOException; {:try_start_11 .. :try_end_11} :catch_6

    .line 540
    .line 541
    .line 542
    :try_start_12
    new-instance p0, Ladtc;

    .line 543
    .line 544
    invoke-direct {p0, p1}, Ladtc;-><init>(Ladtd;)V

    .line 545
    .line 546
    .line 547
    iput-object v2, p0, Ladtc;->d:Ladtf;

    .line 548
    .line 549
    new-instance p1, Ladvn;

    .line 550
    .line 551
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 552
    .line 553
    .line 554
    iput-object p1, p0, Ladtc;->j:Ladti;

    .line 555
    .line 556
    invoke-virtual {p0}, Ladtc;->a()Ladtd;

    .line 557
    .line 558
    .line 559
    move-result-object p0

    .line 560
    :goto_8
    const-string p1, "close"

    .line 561
    .line 562
    iget-object v0, p0, Ladtd;->a:Ladsz;

    .line 563
    .line 564
    const-string v2, "Connection"

    .line 565
    .line 566
    invoke-virtual {v0, v2}, Ladsz;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 567
    .line 568
    .line 569
    move-result-object v0

    .line 570
    invoke-virtual {p1, v0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 571
    .line 572
    .line 573
    move-result p1

    .line 574
    if-nez p1, :cond_17

    .line 575
    .line 576
    const-string p1, "close"

    .line 577
    .line 578
    const-string v0, "Connection"

    .line 579
    .line 580
    invoke-virtual {p0, v0}, Ladtd;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 581
    .line 582
    .line 583
    move-result-object v0

    .line 584
    invoke-virtual {p1, v0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 585
    .line 586
    .line 587
    move-result p1

    .line 588
    if-eqz p1, :cond_18

    .line 589
    .line 590
    :cond_17
    invoke-virtual {v1}, Laduo;->c()V

    .line 591
    .line 592
    .line 593
    :cond_18
    const/16 p1, 0xcc

    .line 594
    .line 595
    if-eq v12, p1, :cond_19

    .line 596
    .line 597
    const/16 p1, 0xcd

    .line 598
    .line 599
    if-ne v12, p1, :cond_1a

    .line 600
    .line 601
    move v12, p1

    .line 602
    :cond_19
    iget-object p1, p0, Ladtd;->g:Ladtf;

    .line 603
    .line 604
    invoke-virtual {p1}, Ladtf;->a()J

    .line 605
    .line 606
    .line 607
    move-result-wide v0

    .line 608
    const-wide/16 v2, 0x0

    .line 609
    .line 610
    cmp-long v0, v0, v2

    .line 611
    .line 612
    if-gtz v0, :cond_1b

    .line 613
    .line 614
    :cond_1a
    return-object p0

    .line 615
    :cond_1b
    new-instance p0, Ljava/net/ProtocolException;

    .line 616
    .line 617
    invoke-virtual {p1}, Ladtf;->a()J

    .line 618
    .line 619
    .line 620
    move-result-wide v0

    .line 621
    new-instance p1, Ljava/lang/StringBuilder;

    .line 622
    .line 623
    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    .line 624
    .line 625
    .line 626
    const-string v2, "HTTP "

    .line 627
    .line 628
    invoke-virtual {p1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 629
    .line 630
    .line 631
    invoke-virtual {p1, v12}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 632
    .line 633
    .line 634
    const-string v2, " had non-zero Content-Length: "

    .line 635
    .line 636
    invoke-virtual {p1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 637
    .line 638
    .line 639
    invoke-virtual {p1, v0, v1}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 640
    .line 641
    .line 642
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 643
    .line 644
    .line 645
    move-result-object p1

    .line 646
    invoke-direct {p0, p1}, Ljava/net/ProtocolException;-><init>(Ljava/lang/String;)V

    .line 647
    .line 648
    .line 649
    throw p0

    .line 650
    :catch_6
    move-exception v0

    .line 651
    move-object p0, v0

    .line 652
    iget-object p1, v1, Laduo;->a:Laduv;

    .line 653
    .line 654
    iget-object p1, p1, Laduv;->c:Ladso;

    .line 655
    .line 656
    invoke-virtual {v1, p0}, Laduo;->f(Ljava/io/IOException;)V

    .line 657
    .line 658
    .line 659
    throw p0
    :try_end_12
    .catch Ljava/io/IOException; {:try_start_12 .. :try_end_12} :catch_7

    .line 660
    :catch_7
    move-exception v0

    .line 661
    move-object p0, v0

    .line 662
    if-eqz v11, :cond_1c

    .line 663
    .line 664
    invoke-static {v11, p0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 665
    .line 666
    .line 667
    throw v11

    .line 668
    :cond_1c
    throw p0

    .line 669
    :cond_1d
    throw v11

    .line 670
    :cond_1e
    throw v11
.end method
