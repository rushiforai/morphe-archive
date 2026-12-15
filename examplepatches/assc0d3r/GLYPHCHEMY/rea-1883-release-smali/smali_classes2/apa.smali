.class public final Lapa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lalh;


# instance fields
.field public final a:Ljava/util/Deque;

.field public b:Laon;

.field public c:Laox;

.field public final d:Ljava/util/List;

.field public e:Z

.field public final f:Lacjv;


# direct methods
.method public constructor <init>(Lacjv;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayDeque;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayDeque;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lapa;->a:Ljava/util/Deque;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-boolean v0, p0, Lapa;->e:Z

    .line 13
    .line 14
    invoke-static {}, Laus;->h()V

    .line 15
    .line 16
    .line 17
    iput-object p1, p0, Lapa;->f:Lacjv;

    .line 18
    .line 19
    new-instance p1, Ljava/util/ArrayList;

    .line 20
    .line 21
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object p1, p0, Lapa;->d:Ljava/util/List;

    .line 25
    .line 26
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 5

    .line 1
    invoke-static {}, Laus;->h()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lamf;

    .line 5
    .line 6
    const/4 v1, 0x3

    .line 7
    const-string v2, "Camera is closed."

    .line 8
    .line 9
    const/4 v3, 0x0

    .line 10
    invoke-direct {v0, v1, v2, v3}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 11
    .line 12
    .line 13
    iget-object v1, p0, Lapa;->a:Ljava/util/Deque;

    .line 14
    .line 15
    invoke-interface {v1}, Ljava/util/Deque;->iterator()Ljava/util/Iterator;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 20
    .line 21
    .line 22
    move-result v4

    .line 23
    if-nez v4, :cond_2

    .line 24
    .line 25
    invoke-interface {v1}, Ljava/util/Deque;->clear()V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Lapa;->d:Ljava/util/List;

    .line 29
    .line 30
    new-instance v1, Ljava/util/ArrayList;

    .line 31
    .line 32
    invoke-direct {v1, p0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 33
    .line 34
    .line 35
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 36
    .line 37
    .line 38
    move-result p0

    .line 39
    const/4 v2, 0x0

    .line 40
    :goto_0
    if-ge v2, p0, :cond_1

    .line 41
    .line 42
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    check-cast v3, Laox;

    .line 47
    .line 48
    invoke-static {}, Laus;->h()V

    .line 49
    .line 50
    .line 51
    iget-object v4, v3, Laox;->b:Lycb;

    .line 52
    .line 53
    invoke-interface {v4}, Lycb;->isDone()Z

    .line 54
    .line 55
    .line 56
    move-result v4

    .line 57
    if-nez v4, :cond_0

    .line 58
    .line 59
    invoke-virtual {v3, v0}, Laox;->b(Lamf;)V

    .line 60
    .line 61
    .line 62
    invoke-static {}, Laox;->f()V

    .line 63
    .line 64
    .line 65
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_1
    return-void

    .line 69
    :cond_2
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    check-cast p0, Lapb;

    .line 74
    .line 75
    throw v3
.end method

.method public final b()V
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-static {}, Laus;->h()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0}, Lapa;->c()Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-nez v1, :cond_a

    .line 11
    .line 12
    iget-boolean v1, v0, Lapa;->e:Z

    .line 13
    .line 14
    if-nez v1, :cond_a

    .line 15
    .line 16
    iget-object v1, v0, Lapa;->b:Laon;

    .line 17
    .line 18
    invoke-static {}, Laus;->h()V

    .line 19
    .line 20
    .line 21
    iget-object v1, v1, Laon;->f:Laaqb;

    .line 22
    .line 23
    invoke-virtual {v1}, Laaqb;->h()I

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-eqz v1, :cond_a

    .line 28
    .line 29
    iget-object v1, v0, Lapa;->a:Ljava/util/Deque;

    .line 30
    .line 31
    invoke-interface {v1}, Ljava/util/Deque;->poll()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    move-object v3, v1

    .line 36
    check-cast v3, Lapb;

    .line 37
    .line 38
    if-eqz v3, :cond_a

    .line 39
    .line 40
    new-instance v4, Laox;

    .line 41
    .line 42
    invoke-direct {v4, v3, v0}, Laox;-><init>(Lapb;Lapa;)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {v0}, Lapa;->c()Z

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    const/4 v7, 0x1

    .line 50
    xor-int/2addr v1, v7

    .line 51
    const/4 v2, 0x0

    .line 52
    invoke-static {v1, v2}, Lbou;->i(ZLjava/lang/String;)V

    .line 53
    .line 54
    .line 55
    iput-object v4, v0, Lapa;->c:Laox;

    .line 56
    .line 57
    invoke-virtual {v4}, Laox;->a()Lycb;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    new-instance v5, Laos;

    .line 62
    .line 63
    const/4 v6, 0x4

    .line 64
    invoke-direct {v5, v0, v6}, Laos;-><init>(Ljava/lang/Object;I)V

    .line 65
    .line 66
    .line 67
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 68
    .line 69
    .line 70
    move-result-object v6

    .line 71
    invoke-interface {v1, v5, v6}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 72
    .line 73
    .line 74
    iget-object v1, v0, Lapa;->d:Ljava/util/List;

    .line 75
    .line 76
    invoke-interface {v1, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 77
    .line 78
    .line 79
    invoke-static {}, Laus;->h()V

    .line 80
    .line 81
    .line 82
    iget-object v1, v4, Laox;->b:Lycb;

    .line 83
    .line 84
    new-instance v5, Lvq;

    .line 85
    .line 86
    const/16 v6, 0x14

    .line 87
    .line 88
    invoke-direct {v5, v0, v4, v6}, Lvq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 89
    .line 90
    .line 91
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 92
    .line 93
    .line 94
    move-result-object v6

    .line 95
    invoke-interface {v1, v5, v6}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 96
    .line 97
    .line 98
    iget-object v1, v0, Lapa;->b:Laon;

    .line 99
    .line 100
    invoke-virtual {v4}, Laox;->a()Lycb;

    .line 101
    .line 102
    .line 103
    move-result-object v5

    .line 104
    invoke-static {}, Laus;->h()V

    .line 105
    .line 106
    .line 107
    iget-object v6, v1, Laon;->b:Larn;

    .line 108
    .line 109
    new-array v8, v7, [Lya;

    .line 110
    .line 111
    new-instance v9, Lya;

    .line 112
    .line 113
    invoke-direct {v9, v2, v2, v2}, Lya;-><init>([B[B[B)V

    .line 114
    .line 115
    .line 116
    const/4 v10, 0x0

    .line 117
    aput-object v9, v8, v10

    .line 118
    .line 119
    new-instance v9, Lalc;

    .line 120
    .line 121
    invoke-static {v8}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 122
    .line 123
    .line 124
    move-result-object v8

    .line 125
    invoke-direct {v9, v8}, Lalc;-><init>(Ljava/util/List;)V

    .line 126
    .line 127
    .line 128
    sget-object v8, Larn;->c:Laqw;

    .line 129
    .line 130
    invoke-static {v6, v8, v9}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object v6

    .line 134
    check-cast v6, Laqt;

    .line 135
    .line 136
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object v6

    .line 140
    check-cast v6, Laqt;

    .line 141
    .line 142
    move-object v8, v6

    .line 143
    sget v6, Laon;->a:I

    .line 144
    .line 145
    add-int/lit8 v9, v6, 0x1

    .line 146
    .line 147
    sput v9, Laon;->a:I

    .line 148
    .line 149
    new-instance v9, Lbmt;

    .line 150
    .line 151
    new-instance v11, Ljava/util/ArrayList;

    .line 152
    .line 153
    invoke-direct {v11}, Ljava/util/ArrayList;-><init>()V

    .line 154
    .line 155
    .line 156
    invoke-virtual {v8}, Ljava/lang/Object;->hashCode()I

    .line 157
    .line 158
    .line 159
    move-result v12

    .line 160
    invoke-static {v12}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 161
    .line 162
    .line 163
    move-result-object v12

    .line 164
    invoke-interface {v8}, Laqt;->a()Ljava/util/List;

    .line 165
    .line 166
    .line 167
    move-result-object v13

    .line 168
    invoke-static {v13}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object v13

    .line 172
    check-cast v13, Ljava/util/List;

    .line 173
    .line 174
    invoke-interface {v13}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 175
    .line 176
    .line 177
    move-result-object v13

    .line 178
    :goto_0
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    .line 179
    .line 180
    .line 181
    move-result v14

    .line 182
    if-eqz v14, :cond_7

    .line 183
    .line 184
    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 185
    .line 186
    .line 187
    move-result-object v14

    .line 188
    check-cast v14, Lya;

    .line 189
    .line 190
    new-instance v15, Lrdr;

    .line 191
    .line 192
    invoke-direct {v15, v2}, Lrdr;-><init>([B)V

    .line 193
    .line 194
    .line 195
    iget-object v2, v1, Laon;->c:Laqv;

    .line 196
    .line 197
    move/from16 v16, v10

    .line 198
    .line 199
    iget v10, v2, Laqv;->f:I

    .line 200
    .line 201
    iput v10, v15, Lrdr;->b:I

    .line 202
    .line 203
    iget-object v2, v2, Laqv;->e:Laqz;

    .line 204
    .line 205
    invoke-virtual {v15, v2}, Lrdr;->k(Laqz;)V

    .line 206
    .line 207
    .line 208
    invoke-virtual {v3}, Lapb;->i()Ljava/util/List;

    .line 209
    .line 210
    .line 211
    move-result-object v2

    .line 212
    invoke-virtual {v15, v2}, Lrdr;->h(Ljava/util/Collection;)V

    .line 213
    .line 214
    .line 215
    iget-object v2, v1, Laon;->d:Laoi;

    .line 216
    .line 217
    invoke-virtual {v2}, Laoi;->a()Lard;

    .line 218
    .line 219
    .line 220
    move-result-object v10

    .line 221
    invoke-virtual {v15, v10}, Lrdr;->l(Lard;)V

    .line 222
    .line 223
    .line 224
    iget-object v10, v2, Laoi;->f:Ljava/util/List;

    .line 225
    .line 226
    move-object/from16 v17, v1

    .line 227
    .line 228
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 229
    .line 230
    .line 231
    move-result v1

    .line 232
    if-le v1, v7, :cond_0

    .line 233
    .line 234
    iget-object v1, v2, Laoi;->b:Lard;

    .line 235
    .line 236
    if-eqz v1, :cond_0

    .line 237
    .line 238
    invoke-virtual {v15, v1}, Lrdr;->l(Lard;)V

    .line 239
    .line 240
    .line 241
    :cond_0
    iget-object v1, v2, Laoi;->c:Lard;

    .line 242
    .line 243
    if-eqz v1, :cond_1

    .line 244
    .line 245
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 246
    .line 247
    .line 248
    move-result-object v1

    .line 249
    check-cast v1, Lard;

    .line 250
    .line 251
    invoke-virtual {v15, v1}, Lrdr;->l(Lard;)V

    .line 252
    .line 253
    .line 254
    :cond_1
    iget v1, v2, Laoi;->e:I

    .line 255
    .line 256
    invoke-static {v1}, Laus;->B(I)Z

    .line 257
    .line 258
    .line 259
    move-result v18

    .line 260
    if-nez v18, :cond_2

    .line 261
    .line 262
    invoke-static {v1}, Laus;->C(I)Z

    .line 263
    .line 264
    .line 265
    move-result v1

    .line 266
    if-nez v1, :cond_2

    .line 267
    .line 268
    move-object/from16 v18, v3

    .line 269
    .line 270
    move-object/from16 v19, v5

    .line 271
    .line 272
    goto :goto_2

    .line 273
    :cond_2
    invoke-static {}, Laus;->E()Z

    .line 274
    .line 275
    .line 276
    move-result v1

    .line 277
    if-eqz v1, :cond_3

    .line 278
    .line 279
    sget-object v1, Laqv;->a:Laqw;

    .line 280
    .line 281
    invoke-virtual {v3}, Lapb;->c()I

    .line 282
    .line 283
    .line 284
    move-result v18

    .line 285
    invoke-static/range {v18 .. v18}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 286
    .line 287
    .line 288
    move-result-object v7

    .line 289
    invoke-virtual {v15, v1, v7}, Lrdr;->j(Laqw;Ljava/lang/Object;)V

    .line 290
    .line 291
    .line 292
    :cond_3
    sget-object v1, Laqv;->b:Laqw;

    .line 293
    .line 294
    invoke-virtual {v3}, Lapb;->f()Lama;

    .line 295
    .line 296
    .line 297
    move-result-object v7

    .line 298
    move-object/from16 v18, v3

    .line 299
    .line 300
    invoke-virtual/range {v18 .. v18}, Lapb;->e()Landroid/graphics/Rect;

    .line 301
    .line 302
    .line 303
    move-result-object v3

    .line 304
    move-object/from16 v19, v5

    .line 305
    .line 306
    iget-object v5, v2, Laoi;->d:Landroid/util/Size;

    .line 307
    .line 308
    invoke-static {v3, v5}, Lauk;->i(Landroid/graphics/Rect;Landroid/util/Size;)Z

    .line 309
    .line 310
    .line 311
    move-result v3

    .line 312
    if-eqz v7, :cond_5

    .line 313
    .line 314
    if-eqz v3, :cond_5

    .line 315
    .line 316
    invoke-virtual/range {v18 .. v18}, Lapb;->a()I

    .line 317
    .line 318
    .line 319
    move-result v3

    .line 320
    if-nez v3, :cond_4

    .line 321
    .line 322
    const/16 v3, 0x64

    .line 323
    .line 324
    goto :goto_1

    .line 325
    :cond_4
    const/16 v3, 0x5f

    .line 326
    .line 327
    goto :goto_1

    .line 328
    :cond_5
    invoke-virtual/range {v18 .. v18}, Lapb;->b()I

    .line 329
    .line 330
    .line 331
    move-result v3

    .line 332
    :goto_1
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 333
    .line 334
    .line 335
    move-result-object v3

    .line 336
    invoke-virtual {v15, v1, v3}, Lrdr;->j(Laqw;Ljava/lang/Object;)V

    .line 337
    .line 338
    .line 339
    :goto_2
    iget-object v1, v14, Lya;->a:Ljava/lang/Object;

    .line 340
    .line 341
    check-cast v1, Laqv;

    .line 342
    .line 343
    iget-object v1, v1, Laqv;->e:Laqz;

    .line 344
    .line 345
    invoke-virtual {v15, v1}, Lrdr;->k(Laqz;)V

    .line 346
    .line 347
    .line 348
    invoke-static/range {v16 .. v16}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 349
    .line 350
    .line 351
    move-result-object v1

    .line 352
    iget-object v3, v15, Lrdr;->c:Ljava/lang/Object;

    .line 353
    .line 354
    check-cast v3, Latg;

    .line 355
    .line 356
    invoke-virtual {v3, v12, v1}, Latg;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 357
    .line 358
    .line 359
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 360
    .line 361
    .line 362
    move-result-object v1

    .line 363
    const-string v5, "CAPTURE_CONFIG_ID_KEY"

    .line 364
    .line 365
    invoke-virtual {v3, v5, v1}, Latg;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 366
    .line 367
    .line 368
    iget-object v1, v2, Laoi;->l:Laki;

    .line 369
    .line 370
    invoke-virtual {v15, v1}, Lrdr;->q(Laki;)V

    .line 371
    .line 372
    .line 373
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 374
    .line 375
    .line 376
    move-result v1

    .line 377
    const/4 v7, 0x1

    .line 378
    if-le v1, v7, :cond_6

    .line 379
    .line 380
    iget-object v1, v2, Laoi;->m:Laki;

    .line 381
    .line 382
    if-eqz v1, :cond_6

    .line 383
    .line 384
    invoke-virtual {v15, v1}, Lrdr;->q(Laki;)V

    .line 385
    .line 386
    .line 387
    :cond_6
    invoke-virtual {v15}, Lrdr;->g()Laqv;

    .line 388
    .line 389
    .line 390
    move-result-object v1

    .line 391
    invoke-interface {v11, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 392
    .line 393
    .line 394
    move/from16 v10, v16

    .line 395
    .line 396
    move-object/from16 v1, v17

    .line 397
    .line 398
    move-object/from16 v3, v18

    .line 399
    .line 400
    move-object/from16 v5, v19

    .line 401
    .line 402
    const/4 v2, 0x0

    .line 403
    goto/16 :goto_0

    .line 404
    .line 405
    :cond_7
    move/from16 v16, v10

    .line 406
    .line 407
    new-instance v10, Lapc;

    .line 408
    .line 409
    invoke-direct {v10, v11, v4}, Lapc;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 410
    .line 411
    .line 412
    new-instance v1, Laow;

    .line 413
    .line 414
    move-object v2, v8

    .line 415
    invoke-direct/range {v1 .. v6}, Laow;-><init>(Laqt;Lapb;Laox;Lycb;I)V

    .line 416
    .line 417
    .line 418
    invoke-direct {v9, v10, v1}, Lbmt;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 419
    .line 420
    .line 421
    iget-object v1, v9, Lbmt;->a:Ljava/lang/Object;

    .line 422
    .line 423
    check-cast v1, Lapc;

    .line 424
    .line 425
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 426
    .line 427
    .line 428
    move-result-object v1

    .line 429
    check-cast v1, Lapc;

    .line 430
    .line 431
    iget-object v2, v9, Lbmt;->b:Ljava/lang/Object;

    .line 432
    .line 433
    check-cast v2, Laow;

    .line 434
    .line 435
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 436
    .line 437
    .line 438
    move-result-object v2

    .line 439
    check-cast v2, Laow;

    .line 440
    .line 441
    iget-object v3, v0, Lapa;->b:Laon;

    .line 442
    .line 443
    invoke-static {}, Laus;->h()V

    .line 444
    .line 445
    .line 446
    iget-object v3, v3, Laon;->d:Laoi;

    .line 447
    .line 448
    iget-object v3, v3, Laoi;->j:Lawh;

    .line 449
    .line 450
    invoke-virtual {v3, v2}, Lawh;->accept(Ljava/lang/Object;)V

    .line 451
    .line 452
    .line 453
    invoke-static {}, Laus;->h()V

    .line 454
    .line 455
    .line 456
    iget-object v2, v0, Lapa;->f:Lacjv;

    .line 457
    .line 458
    iget-object v2, v2, Lacjv;->a:Ljava/lang/Object;

    .line 459
    .line 460
    move-object v3, v2

    .line 461
    check-cast v3, Lame;

    .line 462
    .line 463
    iget-object v3, v3, Lame;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 464
    .line 465
    monitor-enter v3

    .line 466
    :try_start_0
    invoke-virtual {v3}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 467
    .line 468
    .line 469
    move-result-object v5

    .line 470
    if-eqz v5, :cond_8

    .line 471
    .line 472
    monitor-exit v3

    .line 473
    goto :goto_3

    .line 474
    :cond_8
    check-cast v2, Lame;

    .line 475
    .line 476
    invoke-virtual {v2}, Lame;->a()I

    .line 477
    .line 478
    .line 479
    move-result v2

    .line 480
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 481
    .line 482
    .line 483
    move-result-object v2

    .line 484
    invoke-virtual {v3, v2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 485
    .line 486
    .line 487
    monitor-exit v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 488
    :goto_3
    iget-object v2, v0, Lapa;->f:Lacjv;

    .line 489
    .line 490
    iget-object v3, v1, Lapc;->a:Ljava/lang/Object;

    .line 491
    .line 492
    iget-object v2, v2, Lacjv;->a:Ljava/lang/Object;

    .line 493
    .line 494
    invoke-static {}, Laus;->h()V

    .line 495
    .line 496
    .line 497
    move-object v5, v2

    .line 498
    check-cast v5, Lans;

    .line 499
    .line 500
    invoke-virtual {v5}, Lans;->B()Lapz;

    .line 501
    .line 502
    .line 503
    move-result-object v5

    .line 504
    check-cast v2, Lame;

    .line 505
    .line 506
    iget v6, v2, Lame;->a:I

    .line 507
    .line 508
    iget v2, v2, Lame;->c:I

    .line 509
    .line 510
    invoke-interface {v5, v3, v6, v2}, Lapz;->c(Ljava/util/List;II)Lycb;

    .line 511
    .line 512
    .line 513
    move-result-object v2

    .line 514
    new-instance v3, Lalx;

    .line 515
    .line 516
    move/from16 v5, v16

    .line 517
    .line 518
    invoke-direct {v3, v5}, Lalx;-><init>(I)V

    .line 519
    .line 520
    .line 521
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 522
    .line 523
    .line 524
    move-result-object v6

    .line 525
    invoke-static {v2, v3, v6}, Laus;->q(Lycb;Loo;Ljava/util/concurrent/Executor;)Lycb;

    .line 526
    .line 527
    .line 528
    move-result-object v2

    .line 529
    new-instance v3, Lanl;

    .line 530
    .line 531
    const/4 v6, 0x3

    .line 532
    invoke-direct {v3, v0, v1, v6}, Lanl;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 533
    .line 534
    .line 535
    invoke-static {}, Laus;->a()Ljava/util/concurrent/ScheduledExecutorService;

    .line 536
    .line 537
    .line 538
    move-result-object v0

    .line 539
    invoke-static {v2, v3, v0}, Laus;->t(Lycb;Lauw;Ljava/util/concurrent/Executor;)V

    .line 540
    .line 541
    .line 542
    invoke-static {}, Laus;->h()V

    .line 543
    .line 544
    .line 545
    iget-object v0, v4, Laox;->g:Lycb;

    .line 546
    .line 547
    if-eqz v0, :cond_9

    .line 548
    .line 549
    move v7, v5

    .line 550
    :cond_9
    const-string v0, "CaptureRequestFuture can only be set once."

    .line 551
    .line 552
    invoke-static {v7, v0}, Lbou;->i(ZLjava/lang/String;)V

    .line 553
    .line 554
    .line 555
    iput-object v2, v4, Laox;->g:Lycb;

    .line 556
    .line 557
    goto :goto_5

    .line 558
    :goto_4
    :try_start_1
    monitor-exit v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 559
    throw v0

    .line 560
    :catchall_0
    move-exception v0

    .line 561
    goto :goto_4

    .line 562
    :cond_a
    :goto_5
    return-void
.end method

.method public final c()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lapa;->c:Laox;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final k(Lamm;)V
    .locals 2

    .line 1
    invoke-static {}, Laus;->a()Ljava/util/concurrent/ScheduledExecutorService;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    new-instance v0, Laos;

    .line 6
    .line 7
    const/4 v1, 0x3

    .line 8
    invoke-direct {v0, p0, v1}, Laos;-><init>(Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    invoke-interface {p1, v0}, Ljava/util/concurrent/ScheduledExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method
