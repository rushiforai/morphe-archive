.class final Ltvq;
.super Ltvk;
.source "PG"


# instance fields
.field final synthetic a:Ltvr;


# direct methods
.method public constructor <init>(Ltvr;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltvq;->a:Ltvr;

    .line 5
    .line 6
    invoke-direct {p0}, Ltvk;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(J)V
    .locals 34

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v0, v0, Ltvq;->a:Ltvr;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    iput-boolean v1, v0, Ltvr;->e:Z

    .line 7
    .line 8
    iget-wide v1, v0, Ltvr;->d:J

    .line 9
    .line 10
    const-wide/16 v3, -0x1

    .line 11
    .line 12
    cmp-long v3, v1, v3

    .line 13
    .line 14
    const-wide/32 v4, 0xf4240

    .line 15
    .line 16
    .line 17
    div-long v4, p1, v4

    .line 18
    .line 19
    if-nez v3, :cond_0

    .line 20
    .line 21
    move-wide v1, v4

    .line 22
    :cond_0
    iput-wide v4, v0, Ltvr;->d:J

    .line 23
    .line 24
    iget v3, v0, Ltvr;->c:I

    .line 25
    .line 26
    if-eqz v3, :cond_e

    .line 27
    .line 28
    sub-long/2addr v4, v1

    .line 29
    long-to-double v1, v4

    .line 30
    const-wide v3, 0x408f400000000000L    # 1000.0

    .line 31
    .line 32
    .line 33
    .line 34
    .line 35
    div-double/2addr v1, v3

    .line 36
    const-wide v3, 0x3fb0624dd2f1a9fcL    # 0.064

    .line 37
    .line 38
    .line 39
    .line 40
    .line 41
    cmpl-double v5, v1, v3

    .line 42
    .line 43
    if-lez v5, :cond_1

    .line 44
    .line 45
    move-wide v1, v3

    .line 46
    :cond_1
    iget-object v3, v0, Ltvr;->a:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 47
    .line 48
    invoke-virtual {v3}, Ljava/util/concurrent/CopyOnWriteArrayList;->iterator()Ljava/util/Iterator;

    .line 49
    .line 50
    .line 51
    move-result-object v3

    .line 52
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 53
    .line 54
    .line 55
    move-result v4

    .line 56
    if-eqz v4, :cond_d

    .line 57
    .line 58
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v4

    .line 62
    check-cast v4, Ltvo;

    .line 63
    .line 64
    iget-object v5, v0, Ltvr;->b:Lbar;

    .line 65
    .line 66
    invoke-virtual {v5, v4}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v6

    .line 70
    check-cast v6, Ljava/lang/Boolean;

    .line 71
    .line 72
    if-eqz v6, :cond_b

    .line 73
    .line 74
    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    .line 75
    .line 76
    .line 77
    move-result v6

    .line 78
    if-eqz v6, :cond_b

    .line 79
    .line 80
    invoke-virtual {v4}, Ltvo;->a()Z

    .line 81
    .line 82
    .line 83
    move-result v6

    .line 84
    if-eqz v6, :cond_2

    .line 85
    .line 86
    iget-boolean v7, v4, Ltvo;->k:Z

    .line 87
    .line 88
    if-eqz v7, :cond_2

    .line 89
    .line 90
    move-wide/from16 p0, v1

    .line 91
    .line 92
    move-object/from16 p2, v5

    .line 93
    .line 94
    goto/16 :goto_5

    .line 95
    .line 96
    :cond_2
    iget-wide v7, v4, Ltvo;->m:D

    .line 97
    .line 98
    add-double/2addr v7, v1

    .line 99
    iput-wide v7, v4, Ltvo;->m:D

    .line 100
    .line 101
    iget-wide v7, v4, Ltvo;->f:D

    .line 102
    .line 103
    iget-wide v9, v4, Ltvo;->g:D

    .line 104
    .line 105
    iget-wide v11, v4, Ltvo;->h:D

    .line 106
    .line 107
    iget-wide v13, v4, Ltvo;->d:D

    .line 108
    .line 109
    move-wide/from16 p0, v1

    .line 110
    .line 111
    iget-wide v1, v4, Ltvo;->e:D

    .line 112
    .line 113
    move-object/from16 p2, v5

    .line 114
    .line 115
    move v15, v6

    .line 116
    :goto_1
    iget-wide v5, v4, Ltvo;->m:D

    .line 117
    .line 118
    const-wide v16, 0x3f50624dd2f1a9fcL    # 0.001

    .line 119
    .line 120
    .line 121
    .line 122
    .line 123
    cmpl-double v18, v5, v16

    .line 124
    .line 125
    move-wide/from16 v19, v5

    .line 126
    .line 127
    const-wide/16 v5, 0x0

    .line 128
    .line 129
    if-ltz v18, :cond_5

    .line 130
    .line 131
    const-wide v1, -0x40af9db22d0e5604L    # -0.001

    .line 132
    .line 133
    .line 134
    .line 135
    .line 136
    add-double v1, v19, v1

    .line 137
    .line 138
    iput-wide v1, v4, Ltvo;->m:D

    .line 139
    .line 140
    iget-wide v1, v4, Ltvo;->a:D

    .line 141
    .line 142
    iget-wide v1, v4, Ltvo;->j:D

    .line 143
    .line 144
    sub-double v11, v1, v7

    .line 145
    .line 146
    iget-wide v13, v4, Ltvo;->b:D

    .line 147
    .line 148
    const-wide/high16 v13, 0x4059000000000000L    # 100.0

    .line 149
    .line 150
    mul-double/2addr v11, v13

    .line 151
    const-wide/high16 v18, 0x4032000000000000L    # 18.0

    .line 152
    .line 153
    mul-double v20, v9, v18

    .line 154
    .line 155
    mul-double v22, v9, v16

    .line 156
    .line 157
    const-wide/high16 v24, 0x3fe0000000000000L    # 0.5

    .line 158
    .line 159
    mul-double v22, v22, v24

    .line 160
    .line 161
    add-double v22, v7, v22

    .line 162
    .line 163
    sub-double v11, v11, v20

    .line 164
    .line 165
    mul-double v20, v11, v16

    .line 166
    .line 167
    mul-double v20, v20, v24

    .line 168
    .line 169
    add-double v20, v9, v20

    .line 170
    .line 171
    sub-double v22, v1, v22

    .line 172
    .line 173
    mul-double v26, v20, v16

    .line 174
    .line 175
    mul-double v26, v26, v24

    .line 176
    .line 177
    add-double v26, v7, v26

    .line 178
    .line 179
    mul-double v22, v22, v13

    .line 180
    .line 181
    mul-double v28, v20, v18

    .line 182
    .line 183
    sub-double v22, v22, v28

    .line 184
    .line 185
    mul-double v28, v22, v16

    .line 186
    .line 187
    mul-double v28, v28, v24

    .line 188
    .line 189
    add-double v28, v9, v28

    .line 190
    .line 191
    sub-double v24, v1, v26

    .line 192
    .line 193
    mul-double v26, v28, v16

    .line 194
    .line 195
    add-double v26, v7, v26

    .line 196
    .line 197
    mul-double v24, v24, v13

    .line 198
    .line 199
    mul-double v30, v28, v18

    .line 200
    .line 201
    sub-double v24, v24, v30

    .line 202
    .line 203
    mul-double v30, v24, v16

    .line 204
    .line 205
    add-double v30, v9, v30

    .line 206
    .line 207
    sub-double v32, v1, v26

    .line 208
    .line 209
    add-double v20, v20, v28

    .line 210
    .line 211
    add-double v20, v20, v20

    .line 212
    .line 213
    add-double v20, v9, v20

    .line 214
    .line 215
    add-double v20, v20, v30

    .line 216
    .line 217
    const-wide/high16 v28, 0x4018000000000000L    # 6.0

    .line 218
    .line 219
    div-double v20, v20, v28

    .line 220
    .line 221
    mul-double v20, v20, v16

    .line 222
    .line 223
    add-double v20, v7, v20

    .line 224
    .line 225
    add-double v22, v22, v24

    .line 226
    .line 227
    add-double v22, v22, v22

    .line 228
    .line 229
    add-double v11, v11, v22

    .line 230
    .line 231
    mul-double v32, v32, v13

    .line 232
    .line 233
    mul-double v30, v30, v18

    .line 234
    .line 235
    sub-double v32, v32, v30

    .line 236
    .line 237
    add-double v11, v11, v32

    .line 238
    .line 239
    div-double v11, v11, v28

    .line 240
    .line 241
    mul-double v11, v11, v16

    .line 242
    .line 243
    add-double/2addr v11, v9

    .line 244
    iget-boolean v13, v4, Ltvo;->l:Z

    .line 245
    .line 246
    if-eqz v13, :cond_3

    .line 247
    .line 248
    iget-wide v13, v4, Ltvo;->i:D

    .line 249
    .line 250
    move-wide/from16 v22, v1

    .line 251
    .line 252
    move-wide/from16 v18, v20

    .line 253
    .line 254
    move-wide/from16 v20, v13

    .line 255
    .line 256
    invoke-static/range {v18 .. v23}, Ltvo;->e(DDD)Z

    .line 257
    .line 258
    .line 259
    move-result v1

    .line 260
    if-eqz v1, :cond_4

    .line 261
    .line 262
    iput-wide v5, v4, Ltvo;->m:D

    .line 263
    .line 264
    goto :goto_2

    .line 265
    :cond_3
    move-wide/from16 v18, v20

    .line 266
    .line 267
    :cond_4
    :goto_2
    move-wide v13, v7

    .line 268
    move-wide v1, v9

    .line 269
    move-wide v9, v11

    .line 270
    move-wide/from16 v7, v18

    .line 271
    .line 272
    move-wide/from16 v11, v26

    .line 273
    .line 274
    goto/16 :goto_1

    .line 275
    .line 276
    :cond_5
    iput-wide v11, v4, Ltvo;->h:D

    .line 277
    .line 278
    iput-wide v7, v4, Ltvo;->f:D

    .line 279
    .line 280
    iput-wide v9, v4, Ltvo;->g:D

    .line 281
    .line 282
    iput-wide v13, v4, Ltvo;->d:D

    .line 283
    .line 284
    iput-wide v1, v4, Ltvo;->e:D

    .line 285
    .line 286
    cmpl-double v11, v19, v5

    .line 287
    .line 288
    if-lez v11, :cond_6

    .line 289
    .line 290
    div-double v11, v19, v16

    .line 291
    .line 292
    mul-double/2addr v7, v11

    .line 293
    const-wide/high16 v16, 0x3ff0000000000000L    # 1.0

    .line 294
    .line 295
    sub-double v16, v16, v11

    .line 296
    .line 297
    mul-double v13, v13, v16

    .line 298
    .line 299
    add-double/2addr v7, v13

    .line 300
    iput-wide v7, v4, Ltvo;->f:D

    .line 301
    .line 302
    mul-double/2addr v9, v11

    .line 303
    mul-double v1, v1, v16

    .line 304
    .line 305
    add-double/2addr v9, v1

    .line 306
    iput-wide v9, v4, Ltvo;->g:D

    .line 307
    .line 308
    :cond_6
    iget-boolean v1, v4, Ltvo;->l:Z

    .line 309
    .line 310
    if-eqz v1, :cond_7

    .line 311
    .line 312
    iget-wide v1, v4, Ltvo;->a:D

    .line 313
    .line 314
    iget-wide v9, v4, Ltvo;->i:D

    .line 315
    .line 316
    iget-wide v11, v4, Ltvo;->j:D

    .line 317
    .line 318
    invoke-static/range {v7 .. v12}, Ltvo;->e(DDD)Z

    .line 319
    .line 320
    .line 321
    move-result v1

    .line 322
    if-nez v1, :cond_8

    .line 323
    .line 324
    :cond_7
    invoke-virtual {v4}, Ltvo;->a()Z

    .line 325
    .line 326
    .line 327
    move-result v1

    .line 328
    if-eqz v1, :cond_9

    .line 329
    .line 330
    :cond_8
    iget-wide v1, v4, Ltvo;->a:D

    .line 331
    .line 332
    iget-wide v1, v4, Ltvo;->j:D

    .line 333
    .line 334
    iput-wide v1, v4, Ltvo;->i:D

    .line 335
    .line 336
    iput-wide v1, v4, Ltvo;->f:D

    .line 337
    .line 338
    iput-wide v5, v4, Ltvo;->g:D

    .line 339
    .line 340
    iput-wide v5, v4, Ltvo;->m:D

    .line 341
    .line 342
    const/4 v6, 0x1

    .line 343
    goto :goto_3

    .line 344
    :cond_9
    move v6, v15

    .line 345
    :goto_3
    iget-boolean v1, v4, Ltvo;->k:Z

    .line 346
    .line 347
    iput-boolean v6, v4, Ltvo;->k:Z

    .line 348
    .line 349
    iget-object v1, v4, Ltvo;->c:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 350
    .line 351
    invoke-virtual {v1}, Ljava/util/concurrent/CopyOnWriteArrayList;->iterator()Ljava/util/Iterator;

    .line 352
    .line 353
    .line 354
    move-result-object v1

    .line 355
    :goto_4
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 356
    .line 357
    .line 358
    move-result v2

    .line 359
    if-eqz v2, :cond_a

    .line 360
    .line 361
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 362
    .line 363
    .line 364
    move-result-object v2

    .line 365
    check-cast v2, Ltre;

    .line 366
    .line 367
    iget-wide v7, v4, Ltvo;->f:D

    .line 368
    .line 369
    invoke-virtual {v2, v7, v8}, Ltre;->b(D)V

    .line 370
    .line 371
    .line 372
    goto :goto_4

    .line 373
    :cond_a
    if-eqz v6, :cond_c

    .line 374
    .line 375
    :goto_5
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 376
    .line 377
    move-object/from16 v2, p2

    .line 378
    .line 379
    invoke-virtual {v2, v4, v1}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 380
    .line 381
    .line 382
    iget v1, v0, Ltvr;->c:I

    .line 383
    .line 384
    add-int/lit8 v1, v1, -0x1

    .line 385
    .line 386
    iput v1, v0, Ltvr;->c:I

    .line 387
    .line 388
    goto :goto_6

    .line 389
    :cond_b
    move-wide/from16 p0, v1

    .line 390
    .line 391
    :cond_c
    :goto_6
    move-wide/from16 v1, p0

    .line 392
    .line 393
    goto/16 :goto_0

    .line 394
    .line 395
    :cond_d
    invoke-virtual {v0}, Ltvr;->a()V

    .line 396
    .line 397
    .line 398
    :cond_e
    return-void
.end method
