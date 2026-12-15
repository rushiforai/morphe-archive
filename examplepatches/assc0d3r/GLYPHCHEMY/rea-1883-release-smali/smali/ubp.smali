.class public final synthetic Lubp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Lubv;

.field public final synthetic b:Ltxr;

.field public final synthetic c:Ltxn;

.field public final synthetic d:Ltya;

.field public final synthetic e:Ltxx;

.field public final synthetic f:I

.field public final synthetic g:J

.field public final synthetic h:Ljava/lang/String;

.field public final synthetic i:Ltxs;

.field public final synthetic j:I

.field public final synthetic k:Ljava/util/List;

.field public final synthetic l:Ljava/lang/Object;

.field public final synthetic m:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lubv;Ltya;Ljava/lang/String;Ltxn;Ltxr;Ltxx;IJLjava/lang/String;Ltxs;ILjava/util/List;Laavs;I)V
    .locals 1

    .line 1
    move/from16 v0, p15

    .line 2
    .line 3
    iput v0, p0, Lubp;->$cid:I

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lubp;->a:Lubv;

    .line 9
    .line 10
    iput-object p2, p0, Lubp;->d:Ltya;

    .line 11
    .line 12
    iput-object p3, p0, Lubp;->m:Ljava/lang/Object;

    .line 13
    .line 14
    iput-object p4, p0, Lubp;->c:Ltxn;

    .line 15
    .line 16
    iput-object p5, p0, Lubp;->b:Ltxr;

    .line 17
    .line 18
    iput-object p6, p0, Lubp;->e:Ltxx;

    .line 19
    .line 20
    iput p7, p0, Lubp;->f:I

    .line 21
    .line 22
    iput-wide p8, p0, Lubp;->g:J

    .line 23
    .line 24
    iput-object p10, p0, Lubp;->h:Ljava/lang/String;

    .line 25
    .line 26
    iput-object p11, p0, Lubp;->i:Ltxs;

    .line 27
    .line 28
    iput p12, p0, Lubp;->j:I

    .line 29
    .line 30
    iput-object p13, p0, Lubp;->k:Ljava/util/List;

    .line 31
    .line 32
    iput-object p14, p0, Lubp;->l:Ljava/lang/Object;

    .line 33
    .line 34
    return-void
.end method

.method public synthetic constructor <init>(Lubv;Lycb;Ltxr;Ltxn;Ltya;Ltxx;IJLjava/lang/String;Ltxs;ILjava/util/List;Laavs;I)V
    .locals 1

    .line 35
    move/from16 v0, p15

    iput v0, p0, Lubp;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lubp;->a:Lubv;

    iput-object p2, p0, Lubp;->l:Ljava/lang/Object;

    iput-object p3, p0, Lubp;->b:Ltxr;

    iput-object p4, p0, Lubp;->c:Ltxn;

    iput-object p5, p0, Lubp;->d:Ltya;

    iput-object p6, p0, Lubp;->e:Ltxx;

    iput p7, p0, Lubp;->f:I

    iput-wide p8, p0, Lubp;->g:J

    iput-object p10, p0, Lubp;->h:Ljava/lang/String;

    iput-object p11, p0, Lubp;->i:Ltxs;

    iput p12, p0, Lubp;->j:I

    iput-object p13, p0, Lubp;->k:Ljava/util/List;

    iput-object p14, p0, Lubp;->m:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 28

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lubp;->$cid:I

    .line 4
    .line 5
    if-eqz v1, :cond_3

    .line 6
    .line 7
    move-object/from16 v1, p1

    .line 8
    .line 9
    check-cast v1, Ltyb;

    .line 10
    .line 11
    iget v3, v1, Ltyb;->d:I

    .line 12
    .line 13
    invoke-static {v3}, Ltxw;->b(I)Ltxw;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    if-nez v3, :cond_0

    .line 18
    .line 19
    sget-object v3, Ltxw;->a:Ltxw;

    .line 20
    .line 21
    :cond_0
    sget-object v4, Ltxw;->e:Ltxw;

    .line 22
    .line 23
    if-ne v3, v4, :cond_1

    .line 24
    .line 25
    sget-object v0, Lybx;->a:Lycb;

    .line 26
    .line 27
    return-object v0

    .line 28
    :cond_1
    iget-object v6, v0, Lubp;->d:Ltya;

    .line 29
    .line 30
    invoke-virtual {v1}, Laaxe;->q()Laawz;

    .line 31
    .line 32
    .line 33
    move-result-object v5

    .line 34
    iget v1, v6, Ltya;->f:I

    .line 35
    .line 36
    invoke-static {v1}, La;->at(I)I

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    if-nez v1, :cond_2

    .line 41
    .line 42
    const/4 v2, 0x1

    .line 43
    goto :goto_0

    .line 44
    :cond_2
    move v2, v1

    .line 45
    :goto_0
    iget-object v1, v0, Lubp;->l:Ljava/lang/Object;

    .line 46
    .line 47
    iget-object v9, v0, Lubp;->k:Ljava/util/List;

    .line 48
    .line 49
    iget v15, v0, Lubp;->j:I

    .line 50
    .line 51
    iget-object v14, v0, Lubp;->i:Ltxs;

    .line 52
    .line 53
    iget-object v13, v0, Lubp;->h:Ljava/lang/String;

    .line 54
    .line 55
    iget-wide v11, v0, Lubp;->g:J

    .line 56
    .line 57
    iget v10, v0, Lubp;->f:I

    .line 58
    .line 59
    move-object/from16 v16, v9

    .line 60
    .line 61
    iget-object v9, v0, Lubp;->e:Ltxx;

    .line 62
    .line 63
    iget-object v3, v0, Lubp;->b:Ltxr;

    .line 64
    .line 65
    iget-object v4, v0, Lubp;->c:Ltxn;

    .line 66
    .line 67
    iget-object v7, v0, Lubp;->m:Ljava/lang/Object;

    .line 68
    .line 69
    iget-object v0, v0, Lubp;->a:Lubv;

    .line 70
    .line 71
    iget-object v8, v4, Ltxn;->g:Ljava/lang/String;

    .line 72
    .line 73
    check-cast v7, Ljava/lang/String;

    .line 74
    .line 75
    invoke-virtual {v0, v2, v7, v8}, Lubv;->j(ILjava/lang/String;Ljava/lang/String;)Lycb;

    .line 76
    .line 77
    .line 78
    move-result-object v2

    .line 79
    invoke-static {v2}, Luds;->d(Lycb;)Luds;

    .line 80
    .line 81
    .line 82
    move-result-object v7

    .line 83
    move-object v8, v3

    .line 84
    new-instance v3, Lqbl;

    .line 85
    .line 86
    move-object/from16 v17, v7

    .line 87
    .line 88
    const/16 v7, 0x13

    .line 89
    .line 90
    move-object/from16 v18, v8

    .line 91
    .line 92
    const/4 v8, 0x0

    .line 93
    move-object/from16 p0, v4

    .line 94
    .line 95
    move-object v4, v0

    .line 96
    move-object/from16 v0, v17

    .line 97
    .line 98
    invoke-direct/range {v3 .. v8}, Lqbl;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 99
    .line 100
    .line 101
    iget-object v5, v4, Lubv;->i:Ljava/lang/Object;

    .line 102
    .line 103
    invoke-virtual {v0, v3, v5}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    new-instance v3, Lubp;

    .line 108
    .line 109
    move-object/from16 v17, v1

    .line 110
    .line 111
    check-cast v17, Laavs;

    .line 112
    .line 113
    move-object/from16 v8, v18

    .line 114
    .line 115
    const/16 v18, 0x0

    .line 116
    .line 117
    move-object v1, v8

    .line 118
    move-object v8, v6

    .line 119
    move-object v6, v1

    .line 120
    move-object/from16 v7, p0

    .line 121
    .line 122
    move-object v1, v5

    .line 123
    move-object v5, v2

    .line 124
    invoke-direct/range {v3 .. v18}, Lubp;-><init>(Lubv;Lycb;Ltxr;Ltxn;Ltya;Ltxx;IJLjava/lang/String;Ltxs;ILjava/util/List;Laavs;I)V

    .line 125
    .line 126
    .line 127
    invoke-virtual {v0, v3, v1}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    return-object v0

    .line 132
    :cond_3
    move-object/from16 v1, p1

    .line 133
    .line 134
    check-cast v1, Ljava/lang/Boolean;

    .line 135
    .line 136
    iget-object v1, v0, Lubp;->l:Ljava/lang/Object;

    .line 137
    .line 138
    invoke-interface {v1}, Ljava/util/concurrent/Future;->isDone()Z

    .line 139
    .line 140
    .line 141
    move-result v3

    .line 142
    const-string v4, "Future was expected to be done: %s"

    .line 143
    .line 144
    invoke-static {v3, v4, v1}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 145
    .line 146
    .line 147
    invoke-static {v1}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 148
    .line 149
    .line 150
    move-result-object v1

    .line 151
    move-object v10, v1

    .line 152
    check-cast v10, Landroid/net/Uri;

    .line 153
    .line 154
    iget-object v1, v0, Lubp;->a:Lubv;

    .line 155
    .line 156
    iget-object v3, v1, Lubv;->e:Ljava/lang/Object;

    .line 157
    .line 158
    check-cast v3, Lwrk;

    .line 159
    .line 160
    invoke-virtual {v3}, Lwrk;->f()Z

    .line 161
    .line 162
    .line 163
    move-result v4

    .line 164
    iget-object v14, v0, Lubp;->c:Ltxn;

    .line 165
    .line 166
    iget-object v5, v0, Lubp;->d:Ltya;

    .line 167
    .line 168
    iget-object v6, v0, Lubp;->e:Ltxx;

    .line 169
    .line 170
    iget v7, v0, Lubp;->f:I

    .line 171
    .line 172
    iget-wide v8, v0, Lubp;->g:J

    .line 173
    .line 174
    iget-object v11, v0, Lubp;->h:Ljava/lang/String;

    .line 175
    .line 176
    iget-object v12, v0, Lubp;->i:Ltxs;

    .line 177
    .line 178
    iget v13, v0, Lubp;->j:I

    .line 179
    .line 180
    iget-object v15, v0, Lubp;->k:Ljava/util/List;

    .line 181
    .line 182
    iget-object v2, v0, Lubp;->m:Ljava/lang/Object;

    .line 183
    .line 184
    if-eqz v4, :cond_5

    .line 185
    .line 186
    iget-object v0, v0, Lubp;->b:Ltxr;

    .line 187
    .line 188
    if-eqz v0, :cond_5

    .line 189
    .line 190
    iget-object v4, v1, Lubv;->a:Ljava/lang/Object;

    .line 191
    .line 192
    move/from16 v17, v13

    .line 193
    .line 194
    iget-object v13, v1, Lubv;->b:Ljava/lang/Object;

    .line 195
    .line 196
    move-object/from16 v18, v0

    .line 197
    .line 198
    iget-object v0, v1, Lubv;->d:Ljava/lang/Object;

    .line 199
    .line 200
    move-object/from16 v21, v11

    .line 201
    .line 202
    new-instance v11, Lucq;

    .line 203
    .line 204
    move-object/from16 v19, v0

    .line 205
    .line 206
    iget v0, v5, Ltya;->f:I

    .line 207
    .line 208
    invoke-static {v0}, La;->at(I)I

    .line 209
    .line 210
    .line 211
    move-result v0

    .line 212
    if-nez v0, :cond_4

    .line 213
    .line 214
    const/16 v16, 0x1

    .line 215
    .line 216
    goto :goto_1

    .line 217
    :cond_4
    move/from16 v16, v0

    .line 218
    .line 219
    :goto_1
    invoke-virtual {v3}, Lwrk;->b()Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    move-result-object v0

    .line 223
    check-cast v0, Ltzc;

    .line 224
    .line 225
    iget-object v3, v1, Lubv;->l:Ljava/lang/Object;

    .line 226
    .line 227
    move-object/from16 p0, v0

    .line 228
    .line 229
    iget-object v0, v1, Lubv;->h:Ljava/lang/Object;

    .line 230
    .line 231
    move-object/from16 v20, v0

    .line 232
    .line 233
    iget-object v0, v1, Lubv;->g:Ljava/lang/Object;

    .line 234
    .line 235
    move-object/from16 v26, v0

    .line 236
    .line 237
    iget-object v0, v1, Lubv;->i:Ljava/lang/Object;

    .line 238
    .line 239
    move-object/from16 v25, v20

    .line 240
    .line 241
    check-cast v25, Lwrk;

    .line 242
    .line 243
    check-cast v3, Lvki;

    .line 244
    .line 245
    check-cast v19, Lysr;

    .line 246
    .line 247
    check-cast v4, Landroid/content/Context;

    .line 248
    .line 249
    move-object/from16 v27, v0

    .line 250
    .line 251
    move-object/from16 v20, v6

    .line 252
    .line 253
    move-wide/from16 v22, v8

    .line 254
    .line 255
    move-object v0, v12

    .line 256
    move-object/from16 v24, v21

    .line 257
    .line 258
    move-object v12, v4

    .line 259
    move/from16 v21, v7

    .line 260
    .line 261
    move-object v4, v15

    .line 262
    move-object v15, v14

    .line 263
    move-object/from16 v14, v19

    .line 264
    .line 265
    move-object/from16 v19, v3

    .line 266
    .line 267
    move/from16 v3, v17

    .line 268
    .line 269
    move-object/from16 v17, p0

    .line 270
    .line 271
    invoke-direct/range {v11 .. v27}, Lucq;-><init>(Landroid/content/Context;Lubx;Lysr;Ltxn;ILtzc;Ltxr;Lvki;Ltxx;IJLjava/lang/String;Lwrk;Ltxg;Ljava/util/concurrent/Executor;)V

    .line 272
    .line 273
    .line 274
    move-object v15, v11

    .line 275
    move-object/from16 v9, v18

    .line 276
    .line 277
    move/from16 v18, v21

    .line 278
    .line 279
    move-wide/from16 v7, v22

    .line 280
    .line 281
    move-object/from16 v21, v24

    .line 282
    .line 283
    invoke-virtual {v1, v6, v10}, Lubv;->h(Ltxx;Landroid/net/Uri;)V

    .line 284
    .line 285
    .line 286
    iget-object v1, v1, Lubv;->c:Ljava/lang/Object;

    .line 287
    .line 288
    move-object/from16 v17, v4

    .line 289
    .line 290
    iget-object v4, v5, Ltya;->e:Ljava/lang/String;

    .line 291
    .line 292
    iget-object v11, v9, Ltxr;->c:Ljava/lang/String;

    .line 293
    .line 294
    iget-wide v12, v9, Ltxr;->d:J

    .line 295
    .line 296
    check-cast v1, Lucv;

    .line 297
    .line 298
    check-cast v2, Laavs;

    .line 299
    .line 300
    move-object v14, v0

    .line 301
    move/from16 v16, v3

    .line 302
    .line 303
    move-object v5, v6

    .line 304
    move/from16 v6, v18

    .line 305
    .line 306
    move-object/from16 v9, v21

    .line 307
    .line 308
    move-object v3, v1

    .line 309
    move-object/from16 v18, v2

    .line 310
    .line 311
    invoke-virtual/range {v3 .. v18}, Lucv;->a(Ljava/lang/String;Ltxx;IJLjava/lang/String;Landroid/net/Uri;Ljava/lang/String;JLtxs;Lucu;ILjava/util/List;Laavs;)Lycb;

    .line 312
    .line 313
    .line 314
    move-result-object v0

    .line 315
    goto :goto_3

    .line 316
    :cond_5
    move-object/from16 v17, v6

    .line 317
    .line 318
    move/from16 v18, v7

    .line 319
    .line 320
    move-wide v7, v8

    .line 321
    move-object/from16 v21, v11

    .line 322
    .line 323
    move-object v0, v12

    .line 324
    move v3, v13

    .line 325
    move-object v4, v15

    .line 326
    iget-object v12, v1, Lubv;->b:Ljava/lang/Object;

    .line 327
    .line 328
    iget-object v6, v1, Lubv;->d:Ljava/lang/Object;

    .line 329
    .line 330
    new-instance v15, Lucr;

    .line 331
    .line 332
    iget v9, v5, Ltya;->f:I

    .line 333
    .line 334
    invoke-static {v9}, La;->at(I)I

    .line 335
    .line 336
    .line 337
    move-result v9

    .line 338
    if-nez v9, :cond_6

    .line 339
    .line 340
    const/16 v16, 0x1

    .line 341
    .line 342
    goto :goto_2

    .line 343
    :cond_6
    move/from16 v16, v9

    .line 344
    .line 345
    :goto_2
    iget-object v9, v1, Lubv;->l:Ljava/lang/Object;

    .line 346
    .line 347
    iget-object v11, v1, Lubv;->g:Ljava/lang/Object;

    .line 348
    .line 349
    iget-object v13, v1, Lubv;->i:Ljava/lang/Object;

    .line 350
    .line 351
    check-cast v9, Lvki;

    .line 352
    .line 353
    check-cast v6, Lysr;

    .line 354
    .line 355
    move-wide/from16 v19, v7

    .line 356
    .line 357
    move-object/from16 v22, v11

    .line 358
    .line 359
    move-object/from16 v23, v13

    .line 360
    .line 361
    move-object v11, v15

    .line 362
    move/from16 v15, v16

    .line 363
    .line 364
    move-object v13, v6

    .line 365
    move-object/from16 v16, v9

    .line 366
    .line 367
    invoke-direct/range {v11 .. v23}, Lucr;-><init>(Lubx;Lysr;Ltxn;ILvki;Ltxx;IJLjava/lang/String;Ltxg;Ljava/util/concurrent/Executor;)V

    .line 368
    .line 369
    .line 370
    move-object v15, v11

    .line 371
    move-object/from16 v6, v17

    .line 372
    .line 373
    invoke-virtual {v1, v6, v10}, Lubv;->h(Ltxx;Landroid/net/Uri;)V

    .line 374
    .line 375
    .line 376
    iget-object v1, v1, Lubv;->c:Ljava/lang/Object;

    .line 377
    .line 378
    iget-object v5, v5, Ltya;->e:Ljava/lang/String;

    .line 379
    .line 380
    iget-object v11, v14, Ltxn;->d:Ljava/lang/String;

    .line 381
    .line 382
    iget-wide v12, v14, Ltxn;->e:J

    .line 383
    .line 384
    check-cast v1, Lucv;

    .line 385
    .line 386
    check-cast v2, Laavs;

    .line 387
    .line 388
    move-object v14, v0

    .line 389
    move/from16 v16, v3

    .line 390
    .line 391
    move-object/from16 v17, v4

    .line 392
    .line 393
    move-object v4, v5

    .line 394
    move-object v5, v6

    .line 395
    move/from16 v6, v18

    .line 396
    .line 397
    move-object/from16 v9, v21

    .line 398
    .line 399
    move-object v3, v1

    .line 400
    move-object/from16 v18, v2

    .line 401
    .line 402
    invoke-virtual/range {v3 .. v18}, Lucv;->a(Ljava/lang/String;Ltxx;IJLjava/lang/String;Landroid/net/Uri;Ljava/lang/String;JLtxs;Lucu;ILjava/util/List;Laavs;)Lycb;

    .line 403
    .line 404
    .line 405
    move-result-object v0

    .line 406
    :goto_3
    return-object v0
.end method
