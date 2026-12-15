.class public final Laear;
.super Ladzn;
.source "PG"


# static fields
.field private static final c:Laeaa;


# instance fields
.field private final d:Laeaa;

.field private final e:Ladzn;

.field private final f:Ljava/util/Map;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Laeaa;->a:Ljava/lang/String;

    .line 2
    .line 3
    const-string v0, "/"

    .line 4
    .line 5
    invoke-static {v0}, Lzzn;->c(Ljava/lang/String;)Laeaa;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Laear;->c:Laeaa;

    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Laeaa;Ladzn;Ljava/util/Map;)V
    .locals 1

    .line 1
    const-string v0, "fileSystem"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ladzn;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Laear;->d:Laeaa;

    .line 10
    .line 11
    iput-object p2, p0, Laear;->e:Ladzn;

    .line 12
    .line 13
    iput-object p3, p0, Laear;->f:Ljava/util/Map;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final a(Laeaa;)Laeam;
    .locals 0

    .line 1
    const-string p0, "file"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance p0, Ljava/io/IOException;

    .line 7
    .line 8
    const-string p1, "zip file systems are read-only"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final b(Laeaa;)Ljava/util/List;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final c(Laeaa;)Ladzl;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final e(Laeaa;)Ladzm;
    .locals 28

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    const-string v2, "bad zip: expected "

    .line 6
    .line 7
    const-string v3, "path"

    .line 8
    .line 9
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    sget-object v3, Laear;->c:Laeaa;

    .line 13
    .line 14
    const/4 v4, 0x1

    .line 15
    invoke-virtual {v3, v1, v4}, Laeaa;->i(Laeaa;Z)Laeaa;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    iget-object v3, v0, Laear;->f:Ljava/util/Map;

    .line 20
    .line 21
    invoke-interface {v3, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Laebb;

    .line 26
    .line 27
    if-nez v1, :cond_0

    .line 28
    .line 29
    const/4 v3, 0x0

    .line 30
    return-object v3

    .line 31
    :cond_0
    iget-wide v5, v1, Laebb;->h:J

    .line 32
    .line 33
    const-wide/16 v7, -0x1

    .line 34
    .line 35
    cmp-long v7, v5, v7

    .line 36
    .line 37
    if-eqz v7, :cond_4

    .line 38
    .line 39
    iget-object v7, v0, Laear;->e:Ladzn;

    .line 40
    .line 41
    iget-object v0, v0, Laear;->d:Laeaa;

    .line 42
    .line 43
    invoke-virtual {v7, v0}, Ladzn;->c(Laeaa;)Ladzl;

    .line 44
    .line 45
    .line 46
    move-result-object v7

    .line 47
    :try_start_0
    invoke-virtual {v7, v5, v6}, Ladzl;->b(J)Laeao;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    invoke-static {v0}, Laegz;->o(Laeao;)Ladzi;

    .line 52
    .line 53
    .line 54
    move-result-object v9
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_a

    .line 55
    :try_start_1
    invoke-interface {v9}, Ladzi;->g()I

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    const v8, 0x4034b50

    .line 60
    .line 61
    .line 62
    if-ne v0, v8, :cond_2

    .line 63
    .line 64
    const-wide/16 v10, 0x2

    .line 65
    .line 66
    invoke-interface {v9, v10, v11}, Ladzi;->B(J)V

    .line 67
    .line 68
    .line 69
    invoke-interface {v9}, Ladzi;->y()S

    .line 70
    .line 71
    .line 72
    move-result v0

    .line 73
    int-to-char v0, v0

    .line 74
    and-int/lit8 v2, v0, 0x1

    .line 75
    .line 76
    if-nez v2, :cond_1

    .line 77
    .line 78
    const-wide/16 v10, 0x12

    .line 79
    .line 80
    invoke-interface {v9, v10, v11}, Ladzi;->B(J)V

    .line 81
    .line 82
    .line 83
    invoke-interface {v9}, Ladzi;->y()S

    .line 84
    .line 85
    .line 86
    move-result v0

    .line 87
    int-to-long v10, v0

    .line 88
    invoke-interface {v9}, Ladzi;->y()S

    .line 89
    .line 90
    .line 91
    move-result v0

    .line 92
    const-wide/32 v12, 0xffff

    .line 93
    .line 94
    .line 95
    and-long/2addr v10, v12

    .line 96
    int-to-char v0, v0

    .line 97
    invoke-interface {v9, v10, v11}, Ladzi;->B(J)V

    .line 98
    .line 99
    .line 100
    new-instance v10, Lacyx;

    .line 101
    .line 102
    invoke-direct {v10}, Ljava/lang/Object;-><init>()V

    .line 103
    .line 104
    .line 105
    new-instance v11, Lacyx;

    .line 106
    .line 107
    invoke-direct {v11}, Ljava/lang/Object;-><init>()V

    .line 108
    .line 109
    .line 110
    new-instance v12, Lacyx;

    .line 111
    .line 112
    invoke-direct {v12}, Ljava/lang/Object;-><init>()V

    .line 113
    .line 114
    .line 115
    new-instance v8, Laebc;

    .line 116
    .line 117
    const/4 v13, 0x0

    .line 118
    invoke-direct/range {v8 .. v13}, Laebc;-><init>(Ladzi;Lacyx;Lacyx;Lacyx;I)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_6

    .line 119
    .line 120
    .line 121
    move-object v2, v9

    .line 122
    :try_start_2
    invoke-static {v2, v0, v8}, Lzzp;->c(Ladzi;ILacxw;)V

    .line 123
    .line 124
    .line 125
    iget-object v0, v10, Lacyx;->a:Ljava/lang/Object;

    .line 126
    .line 127
    move-object/from16 v23, v0

    .line 128
    .line 129
    check-cast v23, Ljava/lang/Integer;

    .line 130
    .line 131
    iget-object v0, v11, Lacyx;->a:Ljava/lang/Object;

    .line 132
    .line 133
    move-object/from16 v24, v0

    .line 134
    .line 135
    check-cast v24, Ljava/lang/Integer;

    .line 136
    .line 137
    iget-object v0, v12, Lacyx;->a:Ljava/lang/Object;

    .line 138
    .line 139
    move-object/from16 v25, v0

    .line 140
    .line 141
    check-cast v25, Ljava/lang/Integer;

    .line 142
    .line 143
    iget-object v0, v1, Laebb;->m:Ljava/lang/Long;

    .line 144
    .line 145
    iget-object v8, v1, Laebb;->l:Ljava/lang/Long;

    .line 146
    .line 147
    iget-object v9, v1, Laebb;->k:Ljava/lang/Long;

    .line 148
    .line 149
    iget v10, v1, Laebb;->j:I

    .line 150
    .line 151
    iget v11, v1, Laebb;->i:I

    .line 152
    .line 153
    iget v15, v1, Laebb;->g:I

    .line 154
    .line 155
    iget-wide v13, v1, Laebb;->f:J

    .line 156
    .line 157
    move/from16 v18, v11

    .line 158
    .line 159
    iget-wide v11, v1, Laebb;->e:J

    .line 160
    .line 161
    move-object/from16 v20, v9

    .line 162
    .line 163
    move/from16 v19, v10

    .line 164
    .line 165
    iget-wide v9, v1, Laebb;->d:J

    .line 166
    .line 167
    move-object/from16 v21, v8

    .line 168
    .line 169
    iget-object v8, v1, Laebb;->c:Ljava/lang/String;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_3

    .line 170
    .line 171
    move-object/from16 v16, v7

    .line 172
    .line 173
    :try_start_3
    iget-boolean v7, v1, Laebb;->b:Z
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 174
    .line 175
    move-wide/from16 v26, v5

    .line 176
    .line 177
    move-object/from16 v5, v16

    .line 178
    .line 179
    move-wide/from16 v16, v26

    .line 180
    .line 181
    :try_start_4
    iget-object v6, v1, Laebb;->a:Laeaa;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 182
    .line 183
    move-object v1, v5

    .line 184
    :try_start_5
    new-instance v5, Laebb;

    .line 185
    .line 186
    move-object/from16 v22, v0

    .line 187
    .line 188
    invoke-direct/range {v5 .. v25}, Laebb;-><init>(Laeaa;ZLjava/lang/String;JJJIJIILjava/lang/Long;Ljava/lang/Long;Ljava/lang/Long;Ljava/lang/Integer;Ljava/lang/Integer;Ljava/lang/Integer;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_4

    .line 189
    .line 190
    .line 191
    :try_start_6
    invoke-interface {v2}, Ljava/io/Closeable;->close()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 192
    .line 193
    .line 194
    const/4 v0, 0x0

    .line 195
    goto :goto_3

    .line 196
    :catchall_0
    move-exception v0

    .line 197
    goto :goto_3

    .line 198
    :catchall_1
    move-exception v0

    .line 199
    move-object v1, v5

    .line 200
    goto :goto_0

    .line 201
    :catchall_2
    move-exception v0

    .line 202
    move-object/from16 v1, v16

    .line 203
    .line 204
    goto :goto_0

    .line 205
    :catchall_3
    move-exception v0

    .line 206
    move-object v1, v7

    .line 207
    goto :goto_0

    .line 208
    :cond_1
    move-object v1, v7

    .line 209
    move-object v2, v9

    .line 210
    :try_start_7
    new-instance v5, Ljava/io/IOException;

    .line 211
    .line 212
    invoke-static {v0}, Lzzp;->b(I)Ljava/lang/String;

    .line 213
    .line 214
    .line 215
    move-result-object v0

    .line 216
    const-string v6, "unsupported zip: general purpose bit flag="

    .line 217
    .line 218
    invoke-virtual {v6, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 219
    .line 220
    .line 221
    move-result-object v0

    .line 222
    invoke-direct {v5, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 223
    .line 224
    .line 225
    throw v5
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_4

    .line 226
    :catchall_4
    move-exception v0

    .line 227
    :goto_0
    move-object v9, v2

    .line 228
    goto :goto_1

    .line 229
    :cond_2
    move-object v1, v7

    .line 230
    :try_start_8
    new-instance v5, Ljava/io/IOException;

    .line 231
    .line 232
    invoke-static {v8}, Lzzp;->b(I)Ljava/lang/String;

    .line 233
    .line 234
    .line 235
    move-result-object v6

    .line 236
    invoke-static {v0}, Lzzp;->b(I)Ljava/lang/String;

    .line 237
    .line 238
    .line 239
    move-result-object v0

    .line 240
    new-instance v7, Ljava/lang/StringBuilder;

    .line 241
    .line 242
    invoke-direct {v7, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 243
    .line 244
    .line 245
    invoke-virtual {v7, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 246
    .line 247
    .line 248
    const-string v2, " but was "

    .line 249
    .line 250
    invoke-virtual {v7, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 251
    .line 252
    .line 253
    invoke-virtual {v7, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 254
    .line 255
    .line 256
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 257
    .line 258
    .line 259
    move-result-object v0

    .line 260
    invoke-direct {v5, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 261
    .line 262
    .line 263
    throw v5
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_5

    .line 264
    :catchall_5
    move-exception v0

    .line 265
    goto :goto_1

    .line 266
    :catchall_6
    move-exception v0

    .line 267
    move-object v1, v7

    .line 268
    :goto_1
    move-object v2, v0

    .line 269
    :try_start_9
    invoke-interface {v9}, Ljava/io/Closeable;->close()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_7

    .line 270
    .line 271
    .line 272
    goto :goto_2

    .line 273
    :catchall_7
    move-exception v0

    .line 274
    :try_start_a
    invoke-static {v2, v0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_9

    .line 275
    .line 276
    .line 277
    :goto_2
    move-object v0, v2

    .line 278
    const/4 v5, 0x0

    .line 279
    :goto_3
    if-nez v0, :cond_3

    .line 280
    .line 281
    :try_start_b
    invoke-interface {v1}, Ljava/io/Closeable;->close()V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_8

    .line 282
    .line 283
    .line 284
    move-object v1, v5

    .line 285
    const/4 v0, 0x0

    .line 286
    goto :goto_6

    .line 287
    :catchall_8
    move-exception v0

    .line 288
    move-object v1, v5

    .line 289
    goto :goto_6

    .line 290
    :cond_3
    :try_start_c
    throw v0
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_9

    .line 291
    :catchall_9
    move-exception v0

    .line 292
    goto :goto_4

    .line 293
    :catchall_a
    move-exception v0

    .line 294
    move-object v1, v7

    .line 295
    :goto_4
    move-object v2, v0

    .line 296
    :try_start_d
    invoke-interface {v1}, Ljava/io/Closeable;->close()V
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_b

    .line 297
    .line 298
    .line 299
    goto :goto_5

    .line 300
    :catchall_b
    move-exception v0

    .line 301
    invoke-static {v2, v0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 302
    .line 303
    .line 304
    :goto_5
    move-object v0, v2

    .line 305
    const/4 v1, 0x0

    .line 306
    :goto_6
    if-eqz v0, :cond_4

    .line 307
    .line 308
    throw v0

    .line 309
    :cond_4
    iget-boolean v7, v1, Laebb;->b:Z

    .line 310
    .line 311
    xor-int/lit8 v6, v7, 0x1

    .line 312
    .line 313
    new-instance v5, Ladzm;

    .line 314
    .line 315
    if-eqz v7, :cond_5

    .line 316
    .line 317
    const/4 v9, 0x0

    .line 318
    goto :goto_7

    .line 319
    :cond_5
    iget-wide v8, v1, Laebb;->f:J

    .line 320
    .line 321
    invoke-static {v8, v9}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 322
    .line 323
    .line 324
    move-result-object v0

    .line 325
    move-object v9, v0

    .line 326
    :goto_7
    iget-object v0, v1, Laebb;->m:Ljava/lang/Long;

    .line 327
    .line 328
    const-wide/16 v10, 0x3e8

    .line 329
    .line 330
    const-wide v12, -0xa9730b66800L

    .line 331
    .line 332
    .line 333
    .line 334
    .line 335
    const-wide/16 v14, 0x2710

    .line 336
    .line 337
    if-eqz v0, :cond_6

    .line 338
    .line 339
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 340
    .line 341
    .line 342
    move-result-wide v16

    .line 343
    div-long v16, v16, v14

    .line 344
    .line 345
    add-long v16, v16, v12

    .line 346
    .line 347
    invoke-static/range {v16 .. v17}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 348
    .line 349
    .line 350
    move-result-object v0

    .line 351
    move v2, v4

    .line 352
    goto :goto_8

    .line 353
    :cond_6
    iget-object v0, v1, Laebb;->p:Ljava/lang/Integer;

    .line 354
    .line 355
    if-eqz v0, :cond_7

    .line 356
    .line 357
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 358
    .line 359
    .line 360
    move-result v0

    .line 361
    move v2, v4

    .line 362
    int-to-long v3, v0

    .line 363
    mul-long/2addr v3, v10

    .line 364
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 365
    .line 366
    .line 367
    move-result-object v0

    .line 368
    goto :goto_8

    .line 369
    :cond_7
    move v2, v4

    .line 370
    const/4 v0, 0x0

    .line 371
    :goto_8
    iget-object v3, v1, Laebb;->k:Ljava/lang/Long;

    .line 372
    .line 373
    if-eqz v3, :cond_8

    .line 374
    .line 375
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 376
    .line 377
    .line 378
    move-result-wide v2

    .line 379
    div-long/2addr v2, v14

    .line 380
    add-long/2addr v2, v12

    .line 381
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 382
    .line 383
    .line 384
    move-result-object v2

    .line 385
    goto :goto_9

    .line 386
    :cond_8
    iget-object v3, v1, Laebb;->n:Ljava/lang/Integer;

    .line 387
    .line 388
    if-eqz v3, :cond_9

    .line 389
    .line 390
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 391
    .line 392
    .line 393
    move-result v2

    .line 394
    int-to-long v2, v2

    .line 395
    mul-long/2addr v2, v10

    .line 396
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 397
    .line 398
    .line 399
    move-result-object v2

    .line 400
    :goto_9
    move-wide/from16 v23, v10

    .line 401
    .line 402
    goto :goto_a

    .line 403
    :cond_9
    iget v3, v1, Laebb;->j:I

    .line 404
    .line 405
    const/4 v4, -0x1

    .line 406
    if-eq v3, v4, :cond_a

    .line 407
    .line 408
    iget v8, v1, Laebb;->i:I

    .line 409
    .line 410
    move/from16 p0, v2

    .line 411
    .line 412
    new-instance v2, Ljava/util/GregorianCalendar;

    .line 413
    .line 414
    invoke-direct {v2}, Ljava/util/GregorianCalendar;-><init>()V

    .line 415
    .line 416
    .line 417
    move/from16 v16, v4

    .line 418
    .line 419
    const/16 v4, 0xe

    .line 420
    .line 421
    move-wide/from16 v23, v10

    .line 422
    .line 423
    const/4 v10, 0x0

    .line 424
    invoke-virtual {v2, v4, v10}, Ljava/util/GregorianCalendar;->set(II)V

    .line 425
    .line 426
    .line 427
    shr-int/lit8 v4, v8, 0x5

    .line 428
    .line 429
    and-int/lit8 v4, v4, 0xf

    .line 430
    .line 431
    add-int/lit8 v18, v4, -0x1

    .line 432
    .line 433
    and-int/lit8 v4, v3, 0x1f

    .line 434
    .line 435
    shr-int/lit8 v10, v3, 0x5

    .line 436
    .line 437
    shr-int/lit8 v20, v3, 0xb

    .line 438
    .line 439
    shr-int/lit8 v3, v8, 0x9

    .line 440
    .line 441
    and-int/lit8 v3, v3, 0x7f

    .line 442
    .line 443
    and-int/lit8 v21, v10, 0x3f

    .line 444
    .line 445
    and-int/lit8 v19, v8, 0x1f

    .line 446
    .line 447
    add-int/lit16 v3, v3, 0x7bc

    .line 448
    .line 449
    shl-int/lit8 v22, v4, 0x1

    .line 450
    .line 451
    move-object/from16 v16, v2

    .line 452
    .line 453
    move/from16 v17, v3

    .line 454
    .line 455
    invoke-virtual/range {v16 .. v22}, Ljava/util/GregorianCalendar;->set(IIIIII)V

    .line 456
    .line 457
    .line 458
    invoke-virtual/range {v16 .. v16}, Ljava/util/GregorianCalendar;->getTime()Ljava/util/Date;

    .line 459
    .line 460
    .line 461
    move-result-object v2

    .line 462
    invoke-virtual {v2}, Ljava/util/Date;->getTime()J

    .line 463
    .line 464
    .line 465
    move-result-wide v2

    .line 466
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 467
    .line 468
    .line 469
    move-result-object v2

    .line 470
    :goto_a
    move-object v11, v2

    .line 471
    goto :goto_b

    .line 472
    :cond_a
    move-wide/from16 v23, v10

    .line 473
    .line 474
    const/4 v11, 0x0

    .line 475
    :goto_b
    iget-object v2, v1, Laebb;->l:Ljava/lang/Long;

    .line 476
    .line 477
    if-eqz v2, :cond_b

    .line 478
    .line 479
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 480
    .line 481
    .line 482
    move-result-wide v1

    .line 483
    div-long/2addr v1, v14

    .line 484
    add-long/2addr v1, v12

    .line 485
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 486
    .line 487
    .line 488
    move-result-object v3

    .line 489
    goto :goto_c

    .line 490
    :cond_b
    iget-object v1, v1, Laebb;->o:Ljava/lang/Integer;

    .line 491
    .line 492
    if-eqz v1, :cond_c

    .line 493
    .line 494
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 495
    .line 496
    .line 497
    move-result v1

    .line 498
    int-to-long v1, v1

    .line 499
    mul-long v1, v1, v23

    .line 500
    .line 501
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 502
    .line 503
    .line 504
    move-result-object v3

    .line 505
    :goto_c
    move-object v12, v3

    .line 506
    goto :goto_d

    .line 507
    :cond_c
    const/4 v12, 0x0

    .line 508
    :goto_d
    const/4 v8, 0x0

    .line 509
    move-object v10, v0

    .line 510
    invoke-direct/range {v5 .. v12}, Ladzm;-><init>(ZZLaeaa;Ljava/lang/Long;Ljava/lang/Long;Ljava/lang/Long;Ljava/lang/Long;)V

    .line 511
    .line 512
    .line 513
    move-object v3, v5

    .line 514
    return-object v3
.end method

.method public final g(Laeaa;)Laeao;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final h(Laeaa;Laeaa;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final k(Laeaa;)Laeam;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final l(Laeaa;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final m(Laeaa;)V
    .locals 0

    .line 1
    const-string p0, "path"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance p0, Ljava/io/IOException;

    .line 7
    .line 8
    const-string p1, "zip file systems are read-only"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method
