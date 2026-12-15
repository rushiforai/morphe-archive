.class public final Lcjc;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:Ljava/lang/Object;

.field b:I

.field synthetic c:Ljava/lang/Object;

.field final synthetic d:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lbua;Lacvx;I)V
    .locals 0

    .line 1
    iput p3, p0, Lcjc;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lcjc;->d:Ljava/lang/Object;

    .line 4
    .line 5
    const/4 p1, 0x2

    .line 6
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lcjd;Lacvx;I)V
    .locals 0

    .line 10
    iput p3, p0, Lcjc;->$cid:I

    iput-object p1, p0, Lcjc;->d:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget v0, p0, Lcjc;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Ladhe;

    .line 6
    .line 7
    check-cast p2, Lacvx;

    .line 8
    .line 9
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    sget-object p1, Lactx;->a:Lactx;

    .line 14
    .line 15
    check-cast p0, Lcjc;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Lcjc;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    check-cast p1, Lcjn;

    .line 23
    .line 24
    check-cast p2, Lacvx;

    .line 25
    .line 26
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    sget-object p1, Lactx;->a:Lactx;

    .line 31
    .line 32
    check-cast p0, Lcjc;

    .line 33
    .line 34
    invoke-virtual {p0, p1}, Lcjc;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lcjc;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x2

    .line 6
    const/4 v3, 0x0

    .line 7
    const/4 v4, 0x0

    .line 8
    const/4 v5, 0x1

    .line 9
    if-eqz v1, :cond_9

    .line 10
    .line 11
    iget-object v1, v0, Lcjc;->c:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast v1, Ladhe;

    .line 14
    .line 15
    sget-object v6, Lacwf;->a:Lacwf;

    .line 16
    .line 17
    iget v7, v0, Lcjc;->b:I

    .line 18
    .line 19
    const/4 v8, 0x3

    .line 20
    if-eqz v7, :cond_3

    .line 21
    .line 22
    if-eq v7, v5, :cond_2

    .line 23
    .line 24
    if-eq v7, v2, :cond_1

    .line 25
    .line 26
    if-eq v7, v8, :cond_0

    .line 27
    .line 28
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    goto/16 :goto_3

    .line 32
    .line 33
    :cond_0
    iget-object v2, v0, Lcjc;->a:Ljava/lang/Object;

    .line 34
    .line 35
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    goto :goto_2

    .line 39
    :cond_1
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    move-object/from16 v2, p1

    .line 43
    .line 44
    goto :goto_1

    .line 45
    :cond_2
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    move-object/from16 v7, p1

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_3
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    iget-object v7, v0, Lcjc;->d:Ljava/lang/Object;

    .line 55
    .line 56
    check-cast v7, Lbua;

    .line 57
    .line 58
    iget-object v7, v7, Lbua;->c:Ladci;

    .line 59
    .line 60
    check-cast v7, Ladlb;

    .line 61
    .line 62
    iget-object v7, v7, Ladlb;->a:Lacwc;

    .line 63
    .line 64
    invoke-static {v7}, Lacyz;->D(Lacwc;)V

    .line 65
    .line 66
    .line 67
    iput-object v1, v0, Lcjc;->c:Ljava/lang/Object;

    .line 68
    .line 69
    iput v5, v0, Lcjc;->b:I

    .line 70
    .line 71
    move-object v7, v4

    .line 72
    :goto_0
    iget-object v9, v0, Lcjc;->d:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast v7, Lair;

    .line 75
    .line 76
    iput-object v1, v0, Lcjc;->c:Ljava/lang/Object;

    .line 77
    .line 78
    iput v2, v0, Lcjc;->b:I

    .line 79
    .line 80
    check-cast v9, Lbua;

    .line 81
    .line 82
    invoke-virtual {v9, v0}, Lbua;->k(Lacvx;)Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v2

    .line 86
    if-eq v2, v6, :cond_14

    .line 87
    .line 88
    :goto_1
    check-cast v2, Lbut;

    .line 89
    .line 90
    instance-of v7, v2, Lbsi;

    .line 91
    .line 92
    if-eqz v7, :cond_4

    .line 93
    .line 94
    move-object v7, v2

    .line 95
    check-cast v7, Lbsi;

    .line 96
    .line 97
    iget-object v7, v7, Lbsi;->a:Ljava/lang/Object;

    .line 98
    .line 99
    iput-object v1, v0, Lcjc;->c:Ljava/lang/Object;

    .line 100
    .line 101
    iput-object v2, v0, Lcjc;->a:Ljava/lang/Object;

    .line 102
    .line 103
    iput v8, v0, Lcjc;->b:I

    .line 104
    .line 105
    invoke-interface {v1, v7, v0}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object v7

    .line 109
    if-eq v7, v6, :cond_14

    .line 110
    .line 111
    :goto_2
    iget-object v7, v0, Lcjc;->d:Ljava/lang/Object;

    .line 112
    .line 113
    new-instance v8, Laha;

    .line 114
    .line 115
    check-cast v7, Lbua;

    .line 116
    .line 117
    const/16 v9, 0x8

    .line 118
    .line 119
    invoke-direct {v8, v7, v4, v9}, Laha;-><init>(Lbua;Lacvx;I)V

    .line 120
    .line 121
    .line 122
    iget-object v9, v7, Lbua;->i:Llhc;

    .line 123
    .line 124
    new-instance v10, Ladhm;

    .line 125
    .line 126
    iget-object v9, v9, Llhc;->a:Ljava/lang/Object;

    .line 127
    .line 128
    invoke-direct {v10, v8, v9, v3}, Ladhm;-><init>(Lacxw;Ladhd;I)V

    .line 129
    .line 130
    .line 131
    new-instance v8, Labx;

    .line 132
    .line 133
    const/4 v9, 0x4

    .line 134
    invoke-direct {v8, v4, v9, v4}, Labx;-><init>(Lacvx;I[I)V

    .line 135
    .line 136
    .line 137
    new-instance v11, Ljds;

    .line 138
    .line 139
    const/4 v12, 0x5

    .line 140
    invoke-direct {v11, v10, v8, v12}, Ljds;-><init>(Ladhd;Ljava/lang/Object;I)V

    .line 141
    .line 142
    .line 143
    new-instance v8, Lcde;

    .line 144
    .line 145
    check-cast v2, Lbut;

    .line 146
    .line 147
    invoke-direct {v8, v2, v4, v5}, Lcde;-><init>(Lbut;Lacvx;I)V

    .line 148
    .line 149
    .line 150
    new-instance v2, Ljds;

    .line 151
    .line 152
    invoke-direct {v2, v11, v8, v9}, Ljds;-><init>(Ladhd;Ljava/lang/Object;I)V

    .line 153
    .line 154
    .line 155
    new-instance v8, Lbsx;

    .line 156
    .line 157
    invoke-direct {v8, v2, v3}, Lbsx;-><init>(Ljava/lang/Object;I)V

    .line 158
    .line 159
    .line 160
    new-instance v2, Lbst;

    .line 161
    .line 162
    invoke-direct {v2, v7, v4}, Lbst;-><init>(Lbua;Lacvx;)V

    .line 163
    .line 164
    .line 165
    new-instance v3, Ladhm;

    .line 166
    .line 167
    invoke-direct {v3, v8, v2, v5}, Ladhm;-><init>(Ladhd;Ljava/lang/Object;I)V

    .line 168
    .line 169
    .line 170
    iput-object v4, v0, Lcjc;->c:Ljava/lang/Object;

    .line 171
    .line 172
    iput-object v4, v0, Lcjc;->a:Ljava/lang/Object;

    .line 173
    .line 174
    iput v9, v0, Lcjc;->b:I

    .line 175
    .line 176
    invoke-static {v1, v3, v0}, Laegz;->B(Ladhe;Ladhd;Lacvx;)Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    if-ne v0, v6, :cond_6

    .line 181
    .line 182
    return-object v6

    .line 183
    :cond_4
    instance-of v0, v2, Lbuw;

    .line 184
    .line 185
    const-string v1, "This is a bug in DataStore. Please file a bug at: https://issuetracker.google.com/issues/new?component=907884&template=1466542"

    .line 186
    .line 187
    if-nez v0, :cond_8

    .line 188
    .line 189
    instance-of v0, v2, Lbun;

    .line 190
    .line 191
    if-nez v0, :cond_7

    .line 192
    .line 193
    instance-of v0, v2, Lbul;

    .line 194
    .line 195
    if-nez v0, :cond_6

    .line 196
    .line 197
    instance-of v0, v2, Lbum;

    .line 198
    .line 199
    if-eqz v0, :cond_5

    .line 200
    .line 201
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 202
    .line 203
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 204
    .line 205
    .line 206
    throw v0

    .line 207
    :cond_5
    new-instance v0, Lacti;

    .line 208
    .line 209
    invoke-direct {v0}, Lacti;-><init>()V

    .line 210
    .line 211
    .line 212
    throw v0

    .line 213
    :cond_6
    :goto_3
    sget-object v6, Lactx;->a:Lactx;

    .line 214
    .line 215
    return-object v6

    .line 216
    :cond_7
    check-cast v2, Lbun;

    .line 217
    .line 218
    iget-object v0, v2, Lbun;->a:Ljava/lang/Throwable;

    .line 219
    .line 220
    throw v0

    .line 221
    :cond_8
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 222
    .line 223
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 224
    .line 225
    .line 226
    throw v0

    .line 227
    :cond_9
    sget-object v6, Lacwf;->a:Lacwf;

    .line 228
    .line 229
    iget v1, v0, Lcjc;->b:I

    .line 230
    .line 231
    if-eqz v1, :cond_b

    .line 232
    .line 233
    if-eq v1, v5, :cond_a

    .line 234
    .line 235
    iget-object v1, v0, Lcjc;->a:Ljava/lang/Object;

    .line 236
    .line 237
    iget-object v0, v0, Lcjc;->c:Ljava/lang/Object;

    .line 238
    .line 239
    move-object v2, v0

    .line 240
    check-cast v2, Lchv;

    .line 241
    .line 242
    :try_start_0
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 243
    .line 244
    .line 245
    goto/16 :goto_9

    .line 246
    .line 247
    :catchall_0
    move-exception v0

    .line 248
    goto/16 :goto_8

    .line 249
    .line 250
    :cond_a
    iget-object v1, v0, Lcjc;->c:Ljava/lang/Object;

    .line 251
    .line 252
    check-cast v1, Lcjn;

    .line 253
    .line 254
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 255
    .line 256
    .line 257
    move-object/from16 v7, p1

    .line 258
    .line 259
    goto :goto_4

    .line 260
    :cond_b
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 261
    .line 262
    .line 263
    iget-object v1, v0, Lcjc;->c:Ljava/lang/Object;

    .line 264
    .line 265
    check-cast v1, Lcjn;

    .line 266
    .line 267
    iput-object v1, v0, Lcjc;->c:Ljava/lang/Object;

    .line 268
    .line 269
    iput v5, v0, Lcjc;->b:I

    .line 270
    .line 271
    invoke-virtual {v1}, Lcjn;->e()Ljava/lang/Object;

    .line 272
    .line 273
    .line 274
    move-result-object v7

    .line 275
    if-eq v7, v6, :cond_14

    .line 276
    .line 277
    :goto_4
    check-cast v7, Ljava/lang/Boolean;

    .line 278
    .line 279
    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    .line 280
    .line 281
    .line 282
    move-result v7

    .line 283
    if-eqz v7, :cond_c

    .line 284
    .line 285
    sget-object v6, Lactx;->a:Lactx;

    .line 286
    .line 287
    goto :goto_a

    .line 288
    :cond_c
    iget-object v7, v0, Lcjc;->d:Ljava/lang/Object;

    .line 289
    .line 290
    move-object v8, v7

    .line 291
    check-cast v8, Lcjd;

    .line 292
    .line 293
    iget-object v8, v8, Lcjd;->c:Lchv;

    .line 294
    .line 295
    iget-object v9, v8, Lchv;->e:Ljava/util/concurrent/locks/ReentrantLock;

    .line 296
    .line 297
    invoke-virtual {v9}, Ljava/util/concurrent/locks/ReentrantLock;->lock()V

    .line 298
    .line 299
    .line 300
    :try_start_1
    iput-boolean v5, v8, Lchv;->f:Z

    .line 301
    .line 302
    iget-object v10, v8, Lchv;->a:Ljava/util/concurrent/locks/ReentrantLock;

    .line 303
    .line 304
    invoke-virtual {v10}, Ljava/util/concurrent/locks/ReentrantLock;->lock()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_4

    .line 305
    .line 306
    .line 307
    :try_start_2
    iget-boolean v11, v8, Lchv;->d:Z

    .line 308
    .line 309
    if-eqz v11, :cond_11

    .line 310
    .line 311
    iput-boolean v3, v8, Lchv;->d:Z

    .line 312
    .line 313
    iget-object v11, v8, Lchv;->b:[J

    .line 314
    .line 315
    array-length v12, v11

    .line 316
    new-array v13, v12, [Lchu;

    .line 317
    .line 318
    move v14, v3

    .line 319
    move v15, v14

    .line 320
    :goto_5
    if-ge v14, v12, :cond_10

    .line 321
    .line 322
    aget-wide v16, v11, v14

    .line 323
    .line 324
    const-wide/16 v18, 0x0

    .line 325
    .line 326
    cmp-long v16, v16, v18

    .line 327
    .line 328
    if-gtz v16, :cond_d

    .line 329
    .line 330
    move v5, v3

    .line 331
    :cond_d
    iget-object v3, v8, Lchv;->c:[Z

    .line 332
    .line 333
    aget-boolean v2, v3, v14

    .line 334
    .line 335
    if-eq v5, v2, :cond_f

    .line 336
    .line 337
    aput-boolean v5, v3, v14

    .line 338
    .line 339
    if-eqz v5, :cond_e

    .line 340
    .line 341
    sget-object v2, Lchu;->b:Lchu;

    .line 342
    .line 343
    goto :goto_6

    .line 344
    :cond_e
    sget-object v2, Lchu;->c:Lchu;

    .line 345
    .line 346
    :goto_6
    const/4 v15, 0x1

    .line 347
    goto :goto_7

    .line 348
    :cond_f
    sget-object v2, Lchu;->a:Lchu;

    .line 349
    .line 350
    :goto_7
    aput-object v2, v13, v14
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_3

    .line 351
    .line 352
    add-int/lit8 v14, v14, 0x1

    .line 353
    .line 354
    const/4 v3, 0x0

    .line 355
    const/4 v5, 0x1

    .line 356
    goto :goto_5

    .line 357
    :cond_10
    if-nez v15, :cond_12

    .line 358
    .line 359
    :cond_11
    move-object v13, v4

    .line 360
    :cond_12
    :try_start_3
    invoke-virtual {v10}, Ljava/util/concurrent/locks/ReentrantLock;->unlock()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_4

    .line 361
    .line 362
    .line 363
    if-eqz v13, :cond_13

    .line 364
    .line 365
    :try_start_4
    sget-object v2, Lciq;->b:Lciq;

    .line 366
    .line 367
    new-instance v3, Lcjb;

    .line 368
    .line 369
    check-cast v7, Lcjd;

    .line 370
    .line 371
    invoke-direct {v3, v13, v7, v1, v4}, Lcjb;-><init>([Lchu;Lcjd;Lcjn;Lacvx;)V

    .line 372
    .line 373
    .line 374
    iput-object v8, v0, Lcjc;->c:Ljava/lang/Object;

    .line 375
    .line 376
    iput-object v9, v0, Lcjc;->a:Ljava/lang/Object;

    .line 377
    .line 378
    const/4 v4, 0x2

    .line 379
    iput v4, v0, Lcjc;->b:I

    .line 380
    .line 381
    invoke-virtual {v1, v2, v3, v0}, Lcjn;->d(Lciq;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 382
    .line 383
    .line 384
    move-result-object v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 385
    if-ne v0, v6, :cond_13

    .line 386
    .line 387
    goto :goto_a

    .line 388
    :catchall_1
    move-exception v0

    .line 389
    move-object v2, v8

    .line 390
    move-object v1, v9

    .line 391
    const/4 v3, 0x0

    .line 392
    :goto_8
    :try_start_5
    iput-boolean v3, v2, Lchv;->f:Z

    .line 393
    .line 394
    throw v0

    .line 395
    :cond_13
    const/4 v3, 0x0

    .line 396
    move-object v2, v8

    .line 397
    move-object v1, v9

    .line 398
    :goto_9
    iput-boolean v3, v2, Lchv;->f:Z
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 399
    .line 400
    check-cast v1, Ljava/util/concurrent/locks/ReentrantLock;

    .line 401
    .line 402
    invoke-virtual {v1}, Ljava/util/concurrent/locks/ReentrantLock;->unlock()V

    .line 403
    .line 404
    .line 405
    sget-object v6, Lactx;->a:Lactx;

    .line 406
    .line 407
    :cond_14
    :goto_a
    return-object v6

    .line 408
    :catchall_2
    move-exception v0

    .line 409
    move-object v9, v1

    .line 410
    goto :goto_b

    .line 411
    :catchall_3
    move-exception v0

    .line 412
    :try_start_6
    invoke-virtual {v10}, Ljava/util/concurrent/locks/ReentrantLock;->unlock()V

    .line 413
    .line 414
    .line 415
    throw v0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 416
    :catchall_4
    move-exception v0

    .line 417
    :goto_b
    check-cast v9, Ljava/util/concurrent/locks/ReentrantLock;

    .line 418
    .line 419
    invoke-virtual {v9}, Ljava/util/concurrent/locks/ReentrantLock;->unlock()V

    .line 420
    .line 421
    .line 422
    throw v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 2

    .line 1
    iget v0, p0, Lcjc;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Lcjc;->d:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    new-instance v0, Lcjc;

    .line 8
    .line 9
    check-cast p0, Lbua;

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-direct {v0, p0, p2, v1}, Lcjc;-><init>(Lbua;Lacvx;I)V

    .line 13
    .line 14
    .line 15
    iput-object p1, v0, Lcjc;->c:Ljava/lang/Object;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    new-instance v0, Lcjc;

    .line 19
    .line 20
    check-cast p0, Lcjd;

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    invoke-direct {v0, p0, p2, v1}, Lcjc;-><init>(Lcjd;Lacvx;I)V

    .line 24
    .line 25
    .line 26
    iput-object p1, v0, Lcjc;->c:Ljava/lang/Object;

    .line 27
    .line 28
    :goto_0
    return-object v0
.end method
