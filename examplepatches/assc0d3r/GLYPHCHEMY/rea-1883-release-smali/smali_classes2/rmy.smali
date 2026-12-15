.class final Lrmy;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:Ljava/lang/Object;

.field d:Ljava/lang/Object;

.field e:Ljava/lang/Object;

.field f:Ljava/lang/Object;

.field g:Ljava/lang/Object;

.field h:Ljava/lang/Object;

.field i:Ljava/lang/Object;

.field j:I

.field k:I

.field l:I

.field final synthetic m:Lrnh;

.field final synthetic n:Lrmg;

.field final synthetic o:Ljava/lang/Object;

.field final synthetic p:Lacwc;

.field final synthetic q:Lrmf;

.field final synthetic r:I

.field final synthetic s:I

.field final synthetic t:Landroid/content/res/Configuration;

.field final synthetic u:Landroid/window/InputTransferToken;

.field final synthetic v:Ladno;


# direct methods
.method public constructor <init>(Ladno;Lrnh;Lrmg;Ljava/lang/Object;Lacwc;Lrmf;IILandroid/content/res/Configuration;Landroid/window/InputTransferToken;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lrmy;->v:Ladno;

    .line 2
    .line 3
    iput-object p2, p0, Lrmy;->m:Lrnh;

    .line 4
    .line 5
    iput-object p3, p0, Lrmy;->n:Lrmg;

    .line 6
    .line 7
    iput-object p4, p0, Lrmy;->o:Ljava/lang/Object;

    .line 8
    .line 9
    iput-object p5, p0, Lrmy;->p:Lacwc;

    .line 10
    .line 11
    iput-object p6, p0, Lrmy;->q:Lrmf;

    .line 12
    .line 13
    iput p7, p0, Lrmy;->r:I

    .line 14
    .line 15
    iput p8, p0, Lrmy;->s:I

    .line 16
    .line 17
    iput-object p9, p0, Lrmy;->t:Landroid/content/res/Configuration;

    .line 18
    .line 19
    iput-object p10, p0, Lrmy;->u:Landroid/window/InputTransferToken;

    .line 20
    .line 21
    const/4 p1, 0x2

    .line 22
    invoke-direct {p0, p1, p11}, Lacws;-><init>(ILacvx;)V

    .line 23
    .line 24
    .line 25
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladci;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Lrmy;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lrmy;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 20

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    sget-object v0, Lacwf;->a:Lacwf;

    .line 4
    .line 5
    iget v2, v1, Lrmy;->l:I

    .line 6
    .line 7
    const-string v4, "dispatchRenderWithOptions$<anonymous>$<anonymous>"

    .line 8
    .line 9
    const-string v5, "com/google/android/libraries/inputmethod/supericon/impl/RemoteSuperIconRenderService"

    .line 10
    .line 11
    const/4 v6, 0x1

    .line 12
    const-string v8, "RemoteSuperIconRenderService.kt"

    .line 13
    .line 14
    if-eqz v2, :cond_1

    .line 15
    .line 16
    iget v9, v1, Lrmy;->k:I

    .line 17
    .line 18
    if-eq v2, v6, :cond_0

    .line 19
    .line 20
    iget v0, v1, Lrmy;->j:I

    .line 21
    .line 22
    iget-object v2, v1, Lrmy;->i:Ljava/lang/Object;

    .line 23
    .line 24
    iget-object v6, v1, Lrmy;->h:Ljava/lang/Object;

    .line 25
    .line 26
    iget-object v10, v1, Lrmy;->g:Ljava/lang/Object;

    .line 27
    .line 28
    iget-object v11, v1, Lrmy;->f:Ljava/lang/Object;

    .line 29
    .line 30
    iget-object v12, v1, Lrmy;->e:Ljava/lang/Object;

    .line 31
    .line 32
    iget-object v13, v1, Lrmy;->d:Ljava/lang/Object;

    .line 33
    .line 34
    iget-object v14, v1, Lrmy;->c:Ljava/lang/Object;

    .line 35
    .line 36
    iget-object v15, v1, Lrmy;->b:Ljava/lang/Object;

    .line 37
    .line 38
    iget-object v3, v1, Lrmy;->a:Ljava/lang/Object;

    .line 39
    .line 40
    :try_start_0
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 41
    .line 42
    .line 43
    move-object/from16 v16, v4

    .line 44
    .line 45
    move-object/from16 v17, v5

    .line 46
    .line 47
    move-object/from16 v18, v8

    .line 48
    .line 49
    move-object v4, v2

    .line 50
    move-object/from16 v2, p1

    .line 51
    .line 52
    goto/16 :goto_1

    .line 53
    .line 54
    :catchall_0
    move-exception v0

    .line 55
    goto/16 :goto_7

    .line 56
    .line 57
    :cond_0
    iget v2, v1, Lrmy;->j:I

    .line 58
    .line 59
    iget-object v3, v1, Lrmy;->h:Ljava/lang/Object;

    .line 60
    .line 61
    iget-object v6, v1, Lrmy;->g:Ljava/lang/Object;

    .line 62
    .line 63
    iget-object v10, v1, Lrmy;->f:Ljava/lang/Object;

    .line 64
    .line 65
    iget-object v11, v1, Lrmy;->e:Ljava/lang/Object;

    .line 66
    .line 67
    iget-object v12, v1, Lrmy;->d:Ljava/lang/Object;

    .line 68
    .line 69
    iget-object v13, v1, Lrmy;->c:Ljava/lang/Object;

    .line 70
    .line 71
    iget-object v14, v1, Lrmy;->b:Ljava/lang/Object;

    .line 72
    .line 73
    iget-object v15, v1, Lrmy;->a:Ljava/lang/Object;

    .line 74
    .line 75
    :try_start_1
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    .line 76
    .line 77
    .line 78
    move-object/from16 v19, v6

    .line 79
    .line 80
    move-object v6, v3

    .line 81
    move-object v3, v15

    .line 82
    move-object v15, v14

    .line 83
    move-object v14, v13

    .line 84
    move-object v13, v12

    .line 85
    move-object v12, v11

    .line 86
    move-object v11, v10

    .line 87
    move-object/from16 v10, v19

    .line 88
    .line 89
    goto :goto_0

    .line 90
    :cond_1
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 91
    .line 92
    .line 93
    :try_start_2
    iget-object v2, v1, Lrmy;->v:Ladno;

    .line 94
    .line 95
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    iget-object v3, v1, Lrmy;->m:Lrnh;

    .line 99
    .line 100
    iget v9, v1, Lrmy;->r:I

    .line 101
    .line 102
    iget-object v10, v1, Lrmy;->n:Lrmg;

    .line 103
    .line 104
    iget-object v11, v1, Lrmy;->o:Ljava/lang/Object;

    .line 105
    .line 106
    iget-object v12, v1, Lrmy;->p:Lacwc;

    .line 107
    .line 108
    iget-object v13, v1, Lrmy;->q:Lrmf;

    .line 109
    .line 110
    iget v14, v1, Lrmy;->s:I

    .line 111
    .line 112
    iget-object v15, v1, Lrmy;->t:Landroid/content/res/Configuration;

    .line 113
    .line 114
    iget-object v7, v1, Lrmy;->u:Landroid/window/InputTransferToken;

    .line 115
    .line 116
    iput-object v2, v1, Lrmy;->a:Ljava/lang/Object;

    .line 117
    .line 118
    iput-object v3, v1, Lrmy;->b:Ljava/lang/Object;

    .line 119
    .line 120
    iput-object v10, v1, Lrmy;->c:Ljava/lang/Object;

    .line 121
    .line 122
    iput-object v11, v1, Lrmy;->d:Ljava/lang/Object;

    .line 123
    .line 124
    iput-object v12, v1, Lrmy;->e:Ljava/lang/Object;

    .line 125
    .line 126
    iput-object v13, v1, Lrmy;->f:Ljava/lang/Object;

    .line 127
    .line 128
    iput-object v15, v1, Lrmy;->g:Ljava/lang/Object;

    .line 129
    .line 130
    iput-object v7, v1, Lrmy;->h:Ljava/lang/Object;

    .line 131
    .line 132
    iput v9, v1, Lrmy;->j:I

    .line 133
    .line 134
    iput v14, v1, Lrmy;->k:I

    .line 135
    .line 136
    iput v6, v1, Lrmy;->l:I

    .line 137
    .line 138
    invoke-virtual {v2, v1}, Ladno;->b(Lacvx;)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    move-result-object v6
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_1

    .line 142
    if-eq v6, v0, :cond_6

    .line 143
    .line 144
    move-object v6, v3

    .line 145
    move-object v3, v2

    .line 146
    move v2, v9

    .line 147
    move v9, v14

    .line 148
    move-object v14, v10

    .line 149
    move-object v10, v15

    .line 150
    move-object v15, v6

    .line 151
    move-object v6, v13

    .line 152
    move-object v13, v11

    .line 153
    move-object v11, v6

    .line 154
    move-object v6, v7

    .line 155
    :goto_0
    :try_start_3
    sget-object v7, Lrnh;->a:Lxhg;

    .line 156
    .line 157
    move-object v7, v15

    .line 158
    check-cast v7, Lrnh;

    .line 159
    .line 160
    iget-object v7, v7, Lrnh;->f:Lj$/util/concurrent/ConcurrentHashMap;

    .line 161
    .line 162
    move-object/from16 v16, v4

    .line 163
    .line 164
    new-instance v4, Ljava/lang/Integer;

    .line 165
    .line 166
    invoke-direct {v4, v2}, Ljava/lang/Integer;-><init>(I)V

    .line 167
    .line 168
    .line 169
    invoke-virtual {v7, v4}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 170
    .line 171
    .line 172
    move-result-object v4

    .line 173
    check-cast v4, Lrmq;

    .line 174
    .line 175
    if-eqz v4, :cond_3

    .line 176
    .line 177
    iget-object v7, v4, Lrmq;->e:Laddu;

    .line 178
    .line 179
    invoke-virtual {v7}, Ladef;->w()Z

    .line 180
    .line 181
    .line 182
    move-result v7

    .line 183
    if-nez v7, :cond_3

    .line 184
    .line 185
    new-instance v7, Ljcr;

    .line 186
    .line 187
    move-object/from16 v17, v5

    .line 188
    .line 189
    const/16 v5, 0x12

    .line 190
    .line 191
    move-object/from16 v18, v8

    .line 192
    .line 193
    const/4 v8, 0x0

    .line 194
    invoke-direct {v7, v4, v8, v5}, Ljcr;-><init>(Lrmq;Lacvx;I)V

    .line 195
    .line 196
    .line 197
    iput-object v3, v1, Lrmy;->a:Ljava/lang/Object;

    .line 198
    .line 199
    iput-object v15, v1, Lrmy;->b:Ljava/lang/Object;

    .line 200
    .line 201
    iput-object v14, v1, Lrmy;->c:Ljava/lang/Object;

    .line 202
    .line 203
    iput-object v13, v1, Lrmy;->d:Ljava/lang/Object;

    .line 204
    .line 205
    iput-object v12, v1, Lrmy;->e:Ljava/lang/Object;

    .line 206
    .line 207
    iput-object v11, v1, Lrmy;->f:Ljava/lang/Object;

    .line 208
    .line 209
    iput-object v10, v1, Lrmy;->g:Ljava/lang/Object;

    .line 210
    .line 211
    iput-object v6, v1, Lrmy;->h:Ljava/lang/Object;

    .line 212
    .line 213
    iput-object v4, v1, Lrmy;->i:Ljava/lang/Object;

    .line 214
    .line 215
    iput v2, v1, Lrmy;->j:I

    .line 216
    .line 217
    iput v9, v1, Lrmy;->k:I

    .line 218
    .line 219
    const/4 v5, 0x2

    .line 220
    iput v5, v1, Lrmy;->l:I
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_4

    .line 221
    .line 222
    move v5, v2

    .line 223
    move-object v8, v3

    .line 224
    const-wide/16 v2, 0x3e8

    .line 225
    .line 226
    :try_start_4
    invoke-static {v2, v3, v7, v1}, Lzyx;->g(JLacxw;Lacvx;)Ljava/lang/Object;

    .line 227
    .line 228
    .line 229
    move-result-object v2
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 230
    if-eq v2, v0, :cond_6

    .line 231
    .line 232
    move v0, v5

    .line 233
    move-object v3, v8

    .line 234
    :goto_1
    if-nez v2, :cond_2

    .line 235
    .line 236
    :try_start_5
    sget-object v2, Lrnh;->a:Lxhg;

    .line 237
    .line 238
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 239
    .line 240
    .line 241
    move-result-object v2
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 242
    const/16 v5, 0x277

    .line 243
    .line 244
    move-object/from16 p1, v3

    .line 245
    .line 246
    move-object/from16 v7, v16

    .line 247
    .line 248
    move-object/from16 v8, v17

    .line 249
    .line 250
    move-object/from16 v3, v18

    .line 251
    .line 252
    :try_start_6
    invoke-interface {v2, v8, v7, v5, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 253
    .line 254
    .line 255
    move-result-object v2

    .line 256
    check-cast v2, Lxhd;

    .line 257
    .line 258
    const-string v5, "Timed out waiting for previous render of uiType=%d to complete"

    .line 259
    .line 260
    invoke-interface {v2, v5, v0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 261
    .line 262
    .line 263
    move-object v2, v15

    .line 264
    check-cast v2, Lrnh;

    .line 265
    .line 266
    check-cast v4, Lrmq;

    .line 267
    .line 268
    invoke-virtual {v2, v0, v4}, Lrnh;->h(ILrmq;)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 269
    .line 270
    .line 271
    goto :goto_3

    .line 272
    :catchall_1
    move-exception v0

    .line 273
    goto :goto_2

    .line 274
    :catchall_2
    move-exception v0

    .line 275
    move-object/from16 p1, v3

    .line 276
    .line 277
    :goto_2
    move-object/from16 v3, p1

    .line 278
    .line 279
    goto/16 :goto_7

    .line 280
    .line 281
    :cond_2
    move-object/from16 p1, v3

    .line 282
    .line 283
    move-object/from16 v7, v16

    .line 284
    .line 285
    move-object/from16 v8, v17

    .line 286
    .line 287
    move-object/from16 v3, v18

    .line 288
    .line 289
    :goto_3
    move v2, v0

    .line 290
    move-object v0, v8

    .line 291
    move-object/from16 v8, p1

    .line 292
    .line 293
    goto :goto_4

    .line 294
    :cond_3
    move-object v0, v8

    .line 295
    move-object v8, v3

    .line 296
    move-object v3, v0

    .line 297
    move-object v0, v5

    .line 298
    move-object/from16 v7, v16

    .line 299
    .line 300
    move v5, v2

    .line 301
    move v2, v5

    .line 302
    :goto_4
    move-object v4, v11

    .line 303
    move v11, v9

    .line 304
    :try_start_7
    sget-object v5, Lrnh;->a:Lxhg;

    .line 305
    .line 306
    move-object v5, v15

    .line 307
    check-cast v5, Lrnh;

    .line 308
    .line 309
    move-object v9, v14

    .line 310
    check-cast v9, Lrmg;

    .line 311
    .line 312
    invoke-virtual {v5, v9, v13}, Lrnh;->i(Lrmg;Ljava/lang/Object;)Z

    .line 313
    .line 314
    .line 315
    move-result v5

    .line 316
    if-nez v5, :cond_4

    .line 317
    .line 318
    check-cast v14, Lrmg;

    .line 319
    .line 320
    iget v0, v14, Lrmg;->I:I

    .line 321
    .line 322
    goto/16 :goto_5

    .line 323
    .line 324
    :cond_4
    move-object v5, v15

    .line 325
    check-cast v5, Lrnh;

    .line 326
    .line 327
    iget-object v9, v5, Lrnh;->g:Lkvx;

    .line 328
    .line 329
    const/4 v5, 0x0

    .line 330
    if-nez v9, :cond_5

    .line 331
    .line 332
    sget-object v2, Lrnh;->a:Lxhg;

    .line 333
    .line 334
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 335
    .line 336
    .line 337
    move-result-object v2

    .line 338
    const/16 v6, 0x28b

    .line 339
    .line 340
    invoke-interface {v2, v0, v7, v6, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 341
    .line 342
    .line 343
    move-result-object v0

    .line 344
    check-cast v0, Lxhd;

    .line 345
    .line 346
    const-string v2, "The remote service disconnected while waiting for previous render."

    .line 347
    .line 348
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 349
    .line 350
    .line 351
    check-cast v15, Lrnh;

    .line 352
    .line 353
    iget-object v0, v15, Lrnh;->c:Ladci;

    .line 354
    .line 355
    new-instance v2, Lvj;

    .line 356
    .line 357
    const/16 v3, 0xf

    .line 358
    .line 359
    const/4 v6, 0x0

    .line 360
    invoke-direct {v2, v4, v6, v3}, Lvj;-><init>(Lrmf;Lacvx;I)V

    .line 361
    .line 362
    .line 363
    const/4 v3, 0x2

    .line 364
    invoke-static {v0, v12, v5, v2, v3}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 365
    .line 366
    .line 367
    goto :goto_5

    .line 368
    :cond_5
    new-instance v3, Lrmq;

    .line 369
    .line 370
    move-object v0, v14

    .line 371
    check-cast v0, Lrmg;

    .line 372
    .line 373
    iget v0, v0, Lrmg;->I:I

    .line 374
    .line 375
    new-instance v7, Laddu;

    .line 376
    .line 377
    const/4 v13, 0x0

    .line 378
    invoke-direct {v7, v13}, Laddu;-><init>(Ladds;)V

    .line 379
    .line 380
    .line 381
    invoke-direct {v3, v4, v0, v12, v7}, Lrmq;-><init>(Lrmf;ILacwc;Laddu;)V

    .line 382
    .line 383
    .line 384
    move-object v0, v15

    .line 385
    check-cast v0, Lrnh;

    .line 386
    .line 387
    iget-object v0, v0, Lrnh;->f:Lj$/util/concurrent/ConcurrentHashMap;

    .line 388
    .line 389
    new-instance v7, Ljava/lang/Integer;

    .line 390
    .line 391
    invoke-direct {v7, v2}, Ljava/lang/Integer;-><init>(I)V

    .line 392
    .line 393
    .line 394
    invoke-interface {v0, v7, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 395
    .line 396
    .line 397
    :try_start_8
    check-cast v14, Lrmg;

    .line 398
    .line 399
    invoke-static {v14}, Lkwf;->G(Lrmg;)Lkwb;

    .line 400
    .line 401
    .line 402
    move-result-object v0

    .line 403
    move-object v7, v15

    .line 404
    check-cast v7, Lrnh;

    .line 405
    .line 406
    invoke-virtual {v7, v12, v4, v2, v3}, Lrnh;->a(Lacwc;Lrmf;ILrmq;)Lkvw;

    .line 407
    .line 408
    .line 409
    move-result-object v14

    .line 410
    move-object v12, v10

    .line 411
    check-cast v12, Landroid/content/res/Configuration;

    .line 412
    .line 413
    invoke-static {v6}, Lmr$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/window/InputTransferToken;

    .line 414
    .line 415
    .line 416
    move-result-object v13

    .line 417
    move-object v10, v0

    .line 418
    invoke-virtual/range {v9 .. v14}, Lkvx;->e(Lkwb;ILandroid/content/res/Configuration;Landroid/window/InputTransferToken;Lkvw;)V

    .line 419
    .line 420
    .line 421
    move-object v0, v15

    .line 422
    check-cast v0, Lrnh;

    .line 423
    .line 424
    iget-object v0, v0, Lrnh;->c:Ladci;

    .line 425
    .line 426
    new-instance v4, Lrng;

    .line 427
    .line 428
    move-object v6, v15

    .line 429
    check-cast v6, Lrnh;

    .line 430
    .line 431
    const/4 v13, 0x0

    .line 432
    invoke-direct {v4, v2, v6, v3, v13}, Lrng;-><init>(ILrnh;Lrmq;Lacvx;)V

    .line 433
    .line 434
    .line 435
    const/4 v6, 0x3

    .line 436
    invoke-static {v0, v13, v5, v4, v6}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 437
    .line 438
    .line 439
    move-result-object v0

    .line 440
    iget-object v4, v3, Lrmq;->e:Laddu;

    .line 441
    .line 442
    new-instance v5, Lqda;

    .line 443
    .line 444
    const/4 v6, 0x7

    .line 445
    invoke-direct {v5, v0, v6}, Lqda;-><init>(Ljava/lang/Object;I)V

    .line 446
    .line 447
    .line 448
    invoke-virtual {v4, v5}, Ladef;->z(Lacxs;)V
    :try_end_8
    .catch Ljava/lang/Exception; {:try_start_8 .. :try_end_8} :catch_0
    .catchall {:try_start_8 .. :try_end_8} :catchall_3

    .line 449
    .line 450
    .line 451
    :goto_5
    :try_start_9
    check-cast v8, Ladno;

    .line 452
    .line 453
    invoke-virtual {v8}, Ladno;->d()V
    :try_end_9
    .catch Ljava/lang/Exception; {:try_start_9 .. :try_end_9} :catch_1

    .line 454
    .line 455
    .line 456
    goto :goto_8

    .line 457
    :catch_0
    move-exception v0

    .line 458
    :try_start_a
    invoke-virtual {v3}, Lrmq;->a()V

    .line 459
    .line 460
    .line 461
    check-cast v15, Lrnh;

    .line 462
    .line 463
    iget-object v4, v15, Lrnh;->f:Lj$/util/concurrent/ConcurrentHashMap;

    .line 464
    .line 465
    new-instance v5, Ljava/lang/Integer;

    .line 466
    .line 467
    invoke-direct {v5, v2}, Ljava/lang/Integer;-><init>(I)V

    .line 468
    .line 469
    .line 470
    invoke-virtual {v4, v5, v3}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 471
    .line 472
    .line 473
    throw v0
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_3

    .line 474
    :catchall_3
    move-exception v0

    .line 475
    goto :goto_6

    .line 476
    :catchall_4
    move-exception v0

    .line 477
    move-object v8, v3

    .line 478
    :goto_6
    move-object v3, v8

    .line 479
    :goto_7
    :try_start_b
    check-cast v3, Ladno;

    .line 480
    .line 481
    invoke-virtual {v3}, Ladno;->d()V

    .line 482
    .line 483
    .line 484
    throw v0
    :try_end_b
    .catch Ljava/lang/Exception; {:try_start_b .. :try_end_b} :catch_1

    .line 485
    :catch_1
    move-exception v0

    .line 486
    iget-object v2, v1, Lrmy;->m:Lrnh;

    .line 487
    .line 488
    iget-object v3, v1, Lrmy;->n:Lrmg;

    .line 489
    .line 490
    iget-object v4, v1, Lrmy;->o:Ljava/lang/Object;

    .line 491
    .line 492
    invoke-virtual {v2, v3, v4}, Lrnh;->i(Lrmg;Ljava/lang/Object;)Z

    .line 493
    .line 494
    .line 495
    iget-object v3, v1, Lrmy;->p:Lacwc;

    .line 496
    .line 497
    iget-object v1, v1, Lrmy;->q:Lrmf;

    .line 498
    .line 499
    invoke-virtual {v2, v0, v3, v1}, Lrnh;->g(Ljava/lang/Exception;Lacwc;Lrmf;)V

    .line 500
    .line 501
    .line 502
    :goto_8
    sget-object v0, Lactx;->a:Lactx;

    .line 503
    .line 504
    :cond_6
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 12

    .line 1
    new-instance v0, Lrmy;

    .line 2
    .line 3
    iget-object v1, p0, Lrmy;->v:Ladno;

    .line 4
    .line 5
    iget-object v2, p0, Lrmy;->m:Lrnh;

    .line 6
    .line 7
    iget-object v3, p0, Lrmy;->n:Lrmg;

    .line 8
    .line 9
    iget-object v4, p0, Lrmy;->o:Ljava/lang/Object;

    .line 10
    .line 11
    iget-object v5, p0, Lrmy;->p:Lacwc;

    .line 12
    .line 13
    iget-object v6, p0, Lrmy;->q:Lrmf;

    .line 14
    .line 15
    iget v7, p0, Lrmy;->r:I

    .line 16
    .line 17
    iget v8, p0, Lrmy;->s:I

    .line 18
    .line 19
    iget-object v9, p0, Lrmy;->t:Landroid/content/res/Configuration;

    .line 20
    .line 21
    iget-object v10, p0, Lrmy;->u:Landroid/window/InputTransferToken;

    .line 22
    .line 23
    move-object v11, p2

    .line 24
    invoke-direct/range {v0 .. v11}, Lrmy;-><init>(Ladno;Lrnh;Lrmg;Ljava/lang/Object;Lacwc;Lrmf;IILandroid/content/res/Configuration;Landroid/window/InputTransferToken;Lacvx;)V

    .line 25
    .line 26
    .line 27
    return-object v0
.end method
