.class public final synthetic Laeek;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Laeer;I[I)V
    .locals 0

    .line 1
    iput p2, p0, Laeek;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Laeek;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Laeek;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laeek;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 29

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const-string v1, "Content-Length"

    .line 4
    .line 5
    iget v2, v0, Laeek;->$cid:I

    .line 6
    .line 7
    const-string v3, "cn_"

    .line 8
    .line 9
    const/4 v4, 0x0

    .line 10
    packed-switch v2, :pswitch_data_0

    .line 11
    .line 12
    .line 13
    iget-object v0, v0, Laeek;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast v0, Laeeq;

    .line 16
    .line 17
    invoke-virtual {v0}, Laeeq;->a()V

    .line 18
    .line 19
    .line 20
    return-void

    .line 21
    :pswitch_0
    iget-object v0, v0, Laeek;->a:Ljava/lang/Object;

    .line 22
    .line 23
    :try_start_0
    move-object v2, v0

    .line 24
    check-cast v2, Laeep;

    .line 25
    .line 26
    iget-object v2, v2, Laeep;->d:Laeer;

    .line 27
    .line 28
    iget-object v4, v2, Laeer;->t:Laedy;

    .line 29
    .line 30
    iget v6, v2, Laeer;->s:I

    .line 31
    .line 32
    int-to-long v6, v6

    .line 33
    iget-object v8, v2, Laeer;->o:Laeez;

    .line 34
    .line 35
    if-eqz v8, :cond_0

    .line 36
    .line 37
    invoke-virtual {v8}, Laeez;->getAllHeaders()Ljava/util/Map;

    .line 38
    .line 39
    .line 40
    move-result-object v8

    .line 41
    iget-object v11, v2, Laeer;->o:Laeez;

    .line 42
    .line 43
    iget-object v12, v11, Laeez;->b:Ljava/lang/String;

    .line 44
    .line 45
    iget v11, v11, Laeez;->a:I

    .line 46
    .line 47
    move/from16 v18, v11

    .line 48
    .line 49
    const/16 v28, 0x2

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_0
    sget-object v8, Ljava/util/Collections;->EMPTY_MAP:Ljava/util/Map;

    .line 53
    .line 54
    const-string v12, ""

    .line 55
    .line 56
    const/16 v18, 0x0

    .line 57
    .line 58
    const/16 v28, 0x1

    .line 59
    .line 60
    :goto_0
    move-object/from16 v20, v12

    .line 61
    .line 62
    iget-object v2, v2, Laeer;->e:Ljava/util/Map;

    .line 63
    .line 64
    invoke-interface {v2}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 69
    .line 70
    .line 71
    move-result-object v2

    .line 72
    const-wide/16 v11, 0x0

    .line 73
    .line 74
    move-wide v14, v11

    .line 75
    move-wide v12, v14

    .line 76
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 77
    .line 78
    .line 79
    move-result v11

    .line 80
    if-eqz v11, :cond_3

    .line 81
    .line 82
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v11

    .line 86
    check-cast v11, Ljava/util/Map$Entry;

    .line 87
    .line 88
    invoke-interface {v11}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v16

    .line 92
    check-cast v16, Ljava/lang/String;

    .line 93
    .line 94
    if-eqz v16, :cond_1

    .line 95
    .line 96
    invoke-virtual/range {v16 .. v16}, Ljava/lang/String;->length()I

    .line 97
    .line 98
    .line 99
    move-result v5

    .line 100
    move-wide/from16 v21, v14

    .line 101
    .line 102
    int-to-long v14, v5

    .line 103
    add-long/2addr v12, v14

    .line 104
    goto :goto_2

    .line 105
    :cond_1
    move-wide/from16 v21, v14

    .line 106
    .line 107
    :goto_2
    invoke-interface {v11}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v5

    .line 111
    check-cast v5, Ljava/lang/String;

    .line 112
    .line 113
    if-eqz v5, :cond_2

    .line 114
    .line 115
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    .line 116
    .line 117
    .line 118
    move-result v5

    .line 119
    int-to-long v14, v5

    .line 120
    add-long/2addr v12, v14

    .line 121
    :cond_2
    move-wide/from16 v14, v21

    .line 122
    .line 123
    goto :goto_1

    .line 124
    :cond_3
    move-wide/from16 v21, v14

    .line 125
    .line 126
    const/16 v17, 0x1

    .line 127
    .line 128
    if-nez v8, :cond_4

    .line 129
    .line 130
    move-wide/from16 v14, v21

    .line 131
    .line 132
    goto :goto_5

    .line 133
    :cond_4
    invoke-interface {v8}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 134
    .line 135
    .line 136
    move-result-object v2

    .line 137
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 138
    .line 139
    .line 140
    move-result-object v2

    .line 141
    move-wide/from16 v14, v21

    .line 142
    .line 143
    :goto_3
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 144
    .line 145
    .line 146
    move-result v5

    .line 147
    if-eqz v5, :cond_8

    .line 148
    .line 149
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object v5

    .line 153
    check-cast v5, Ljava/util/Map$Entry;

    .line 154
    .line 155
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    move-result-object v11

    .line 159
    check-cast v11, Ljava/lang/String;

    .line 160
    .line 161
    if-eqz v11, :cond_5

    .line 162
    .line 163
    invoke-virtual {v11}, Ljava/lang/String;->length()I

    .line 164
    .line 165
    .line 166
    move-result v11

    .line 167
    int-to-long v9, v11

    .line 168
    add-long/2addr v14, v9

    .line 169
    :cond_5
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 170
    .line 171
    .line 172
    move-result-object v9

    .line 173
    if-eqz v9, :cond_7

    .line 174
    .line 175
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 176
    .line 177
    .line 178
    move-result-object v5

    .line 179
    check-cast v5, Ljava/util/List;

    .line 180
    .line 181
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 182
    .line 183
    .line 184
    move-result-object v5

    .line 185
    :goto_4
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 186
    .line 187
    .line 188
    move-result v9

    .line 189
    if-eqz v9, :cond_7

    .line 190
    .line 191
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    move-result-object v9

    .line 195
    check-cast v9, Ljava/lang/String;

    .line 196
    .line 197
    if-eqz v9, :cond_6

    .line 198
    .line 199
    invoke-virtual {v9}, Ljava/lang/String;->length()I

    .line 200
    .line 201
    .line 202
    move-result v9

    .line 203
    int-to-long v9, v9

    .line 204
    add-long/2addr v14, v9

    .line 205
    :cond_6
    goto :goto_4

    .line 206
    :cond_7
    goto :goto_3

    .line 207
    :cond_8
    :goto_5
    invoke-interface {v8, v1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 208
    .line 209
    .line 210
    move-result v2

    .line 211
    if-eqz v2, :cond_9

    .line 212
    .line 213
    invoke-interface {v8, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 214
    .line 215
    .line 216
    move-result-object v1

    .line 217
    check-cast v1, Ljava/util/List;

    .line 218
    .line 219
    const/4 v2, 0x0

    .line 220
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 221
    .line 222
    .line 223
    move-result-object v1

    .line 224
    check-cast v1, Ljava/lang/String;
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_1

    .line 225
    .line 226
    :try_start_1
    invoke-static {v1}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 227
    .line 228
    .line 229
    move-result-wide v8
    :try_end_1
    .catch Ljava/lang/NumberFormatException; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_1

    .line 230
    goto :goto_6

    .line 231
    :catch_0
    move-wide/from16 v8, v21

    .line 232
    .line 233
    goto :goto_6

    .line 234
    :cond_9
    const/4 v2, 0x0

    .line 235
    const-wide/16 v8, -0x1

    .line 236
    .line 237
    :goto_6
    :try_start_2
    invoke-static/range {v21 .. v22}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 238
    .line 239
    .line 240
    move-result-object v19

    .line 241
    check-cast v0, Laeep;

    .line 242
    .line 243
    iget-object v0, v0, Laeep;->d:Laeer;

    .line 244
    .line 245
    iget-object v1, v0, Laeer;->g:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 246
    .line 247
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 248
    .line 249
    .line 250
    move-result v1

    .line 251
    const/4 v5, 0x6

    .line 252
    if-eq v1, v5, :cond_c

    .line 253
    .line 254
    const/4 v5, 0x7

    .line 255
    if-eq v1, v5, :cond_b

    .line 256
    .line 257
    const/16 v5, 0x8

    .line 258
    .line 259
    if-ne v1, v5, :cond_a

    .line 260
    .line 261
    const/4 v5, 0x3

    .line 262
    move/from16 v21, v5

    .line 263
    .line 264
    goto :goto_7

    .line 265
    :cond_a
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 266
    .line 267
    const-string v2, "Internal Cronet error: attempted to report metrics but current state ("

    .line 268
    .line 269
    const-string v4, ") is not a done state!"

    .line 270
    .line 271
    invoke-static {v1, v2, v4}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 272
    .line 273
    .line 274
    move-result-object v1

    .line 275
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 276
    .line 277
    .line 278
    throw v0

    .line 279
    :cond_b
    move/from16 v21, v17

    .line 280
    .line 281
    goto :goto_7

    .line 282
    :cond_c
    const/16 v21, 0x2

    .line 283
    .line 284
    :goto_7
    new-instance v11, Laedw;

    .line 285
    .line 286
    iget v1, v0, Laeer;->w:I

    .line 287
    .line 288
    iget v5, v0, Laeer;->v:I

    .line 289
    .line 290
    iget-object v10, v0, Laeer;->y:Laeej;

    .line 291
    .line 292
    if-nez v10, :cond_d

    .line 293
    .line 294
    move/from16 v24, v2

    .line 295
    .line 296
    goto :goto_8

    .line 297
    :cond_d
    iget v10, v10, Laeej;->g:I

    .line 298
    .line 299
    move/from16 v24, v10

    .line 300
    .line 301
    :goto_8
    iget-boolean v0, v0, Laeer;->x:Z

    .line 302
    .line 303
    invoke-static {}, Landroid/os/Process;->myUid()I

    .line 304
    .line 305
    .line 306
    move-result v26

    .line 307
    sget-object v27, Laedv;->d:Laedv;

    .line 308
    .line 309
    move/from16 v25, v0

    .line 310
    .line 311
    move/from16 v22, v1

    .line 312
    .line 313
    move/from16 v23, v5

    .line 314
    .line 315
    move-wide/from16 v16, v8

    .line 316
    .line 317
    invoke-direct/range {v11 .. v28}, Laedw;-><init>(JJJILj$/time/Duration;Ljava/lang/String;IIIIZILaedv;I)V

    .line 318
    .line 319
    .line 320
    invoke-virtual {v4, v6, v7, v11}, Laedy;->d(JLaedw;)V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_1

    .line 321
    .line 322
    .line 323
    return-void

    .line 324
    :catch_1
    move-exception v0

    .line 325
    sget-object v1, Laeer;->a:Ljava/lang/String;

    .line 326
    .line 327
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 328
    .line 329
    .line 330
    move-result-object v1

    .line 331
    invoke-virtual {v3, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 332
    .line 333
    .line 334
    move-result-object v1

    .line 335
    const-string v2, "Error while trying to log CronetTrafficInfo: "

    .line 336
    .line 337
    invoke-static {v1, v2, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 338
    .line 339
    .line 340
    goto :goto_b

    .line 341
    :pswitch_1
    iget-object v0, v0, Laeek;->a:Ljava/lang/Object;

    .line 342
    .line 343
    check-cast v0, Laeer;

    .line 344
    .line 345
    iget-object v1, v0, Laeer;->p:Ljava/lang/String;

    .line 346
    .line 347
    iput-object v1, v0, Laeer;->m:Ljava/lang/String;

    .line 348
    .line 349
    iput-object v4, v0, Laeer;->p:Ljava/lang/String;

    .line 350
    .line 351
    invoke-virtual {v0}, Laeer;->h()V

    .line 352
    .line 353
    .line 354
    goto :goto_b

    .line 355
    :pswitch_2
    const/16 v17, 0x1

    .line 356
    .line 357
    iget-object v0, v0, Laeek;->a:Ljava/lang/Object;

    .line 358
    .line 359
    check-cast v0, Laeer;

    .line 360
    .line 361
    iget v1, v0, Laeer;->w:I

    .line 362
    .line 363
    add-int/lit8 v1, v1, 0x1

    .line 364
    .line 365
    iput v1, v0, Laeer;->w:I

    .line 366
    .line 367
    goto :goto_b

    .line 368
    :pswitch_3
    iget-object v0, v0, Laeek;->a:Ljava/lang/Object;

    .line 369
    .line 370
    move-object v1, v0

    .line 371
    check-cast v1, Laeer;

    .line 372
    .line 373
    iget-object v0, v1, Laeer;->n:Ljava/nio/channels/ReadableByteChannel;

    .line 374
    .line 375
    if-eqz v0, :cond_f

    .line 376
    .line 377
    :try_start_3
    invoke-interface {v0}, Ljava/nio/channels/ReadableByteChannel;->close()V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_2

    .line 378
    .line 379
    .line 380
    goto :goto_9

    .line 381
    :catch_2
    move-exception v0

    .line 382
    invoke-virtual {v0}, Ljava/io/IOException;->printStackTrace()V

    .line 383
    .line 384
    .line 385
    :goto_9
    iput-object v4, v1, Laeer;->n:Ljava/nio/channels/ReadableByteChannel;

    .line 386
    .line 387
    goto :goto_b

    .line 388
    :pswitch_4
    iget-object v0, v0, Laeek;->a:Ljava/lang/Object;

    .line 389
    .line 390
    check-cast v0, Laeer;

    .line 391
    .line 392
    iget-object v1, v0, Laeer;->m:Ljava/lang/String;

    .line 393
    .line 394
    iget-object v2, v0, Laeer;->f:Ljava/util/List;

    .line 395
    .line 396
    invoke-interface {v2, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 397
    .line 398
    .line 399
    invoke-virtual {v0}, Laeer;->h()V

    .line 400
    .line 401
    .line 402
    goto :goto_b

    .line 403
    :pswitch_5
    const/16 v17, 0x1

    .line 404
    .line 405
    iget-object v0, v0, Laeek;->a:Ljava/lang/Object;

    .line 406
    .line 407
    check-cast v0, Laeej;

    .line 408
    .line 409
    iget v1, v0, Laeej;->g:I

    .line 410
    .line 411
    add-int/lit8 v1, v1, 0x1

    .line 412
    .line 413
    iput v1, v0, Laeej;->g:I

    .line 414
    .line 415
    goto :goto_b

    .line 416
    :pswitch_6
    iget-object v0, v0, Laeek;->a:Ljava/lang/Object;

    .line 417
    .line 418
    move-object v1, v0

    .line 419
    check-cast v1, Laeer;

    .line 420
    .line 421
    iget-object v0, v1, Laeer;->y:Laeej;

    .line 422
    .line 423
    if-eqz v0, :cond_e

    .line 424
    .line 425
    :try_start_4
    invoke-virtual {v0}, Laeej;->e()V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_3

    .line 426
    .line 427
    .line 428
    goto :goto_a

    .line 429
    :catch_3
    move-exception v0

    .line 430
    sget-object v2, Laeer;->a:Ljava/lang/String;

    .line 431
    .line 432
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 433
    .line 434
    .line 435
    move-result-object v2

    .line 436
    invoke-virtual {v3, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 437
    .line 438
    .line 439
    move-result-object v2

    .line 440
    const-string v3, "Exception when closing OutputChannel"

    .line 441
    .line 442
    invoke-static {v2, v3, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 443
    .line 444
    .line 445
    :cond_e
    :goto_a
    iget-object v0, v1, Laeer;->q:Ljava/net/HttpURLConnection;

    .line 446
    .line 447
    if-eqz v0, :cond_f

    .line 448
    .line 449
    invoke-virtual {v0}, Ljava/net/HttpURLConnection;->disconnect()V

    .line 450
    .line 451
    .line 452
    iput-object v4, v1, Laeer;->q:Ljava/net/HttpURLConnection;

    .line 453
    .line 454
    :cond_f
    :goto_b
    return-void

    .line 455
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
