.class public final Luek;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:I

.field d:I

.field final synthetic e:Luel;

.field final synthetic f:Luea;

.field private synthetic g:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Luel;Luea;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Luek;->e:Luel;

    .line 2
    .line 3
    iput-object p2, p0, Luek;->f:Luea;

    .line 4
    .line 5
    const/4 p1, 0x2

    .line 6
    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladhe;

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
    check-cast p0, Luek;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Luek;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    sget-object v2, Lacwf;->a:Lacwf;

    .line 4
    .line 5
    iget v0, v1, Luek;->d:I

    .line 6
    .line 7
    const/4 v3, 0x6

    .line 8
    const/4 v4, 0x0

    .line 9
    const/4 v5, 0x5

    .line 10
    const/4 v6, 0x4

    .line 11
    const/4 v7, 0x3

    .line 12
    const/4 v8, 0x2

    .line 13
    const/4 v9, 0x1

    .line 14
    const/4 v10, 0x0

    .line 15
    if-eqz v0, :cond_5

    .line 16
    .line 17
    if-eq v0, v9, :cond_4

    .line 18
    .line 19
    if-eq v0, v8, :cond_3

    .line 20
    .line 21
    if-eq v0, v7, :cond_2

    .line 22
    .line 23
    if-eq v0, v6, :cond_1

    .line 24
    .line 25
    if-ne v0, v5, :cond_0

    .line 26
    .line 27
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    goto/16 :goto_4

    .line 31
    .line 32
    :cond_0
    iget-object v0, v1, Luek;->g:Ljava/lang/Object;

    .line 33
    .line 34
    check-cast v0, Ljava/lang/Throwable;

    .line 35
    .line 36
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    goto/16 :goto_8

    .line 40
    .line 41
    :cond_1
    iget v4, v1, Luek;->c:I

    .line 42
    .line 43
    iget-object v0, v1, Luek;->b:Ljava/lang/Object;

    .line 44
    .line 45
    iget-object v8, v1, Luek;->a:Ljava/lang/Object;

    .line 46
    .line 47
    iget-object v9, v1, Luek;->g:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast v9, Ladhe;

    .line 50
    .line 51
    :try_start_0
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_1
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 52
    .line 53
    .line 54
    goto/16 :goto_2

    .line 55
    .line 56
    :cond_2
    iget v4, v1, Luek;->c:I

    .line 57
    .line 58
    iget-object v0, v1, Luek;->b:Ljava/lang/Object;

    .line 59
    .line 60
    iget-object v8, v1, Luek;->a:Ljava/lang/Object;

    .line 61
    .line 62
    iget-object v9, v1, Luek;->g:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast v9, Ladhe;

    .line 65
    .line 66
    :try_start_1
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 67
    .line 68
    .line 69
    move-object/from16 v11, p1

    .line 70
    .line 71
    goto/16 :goto_3

    .line 72
    .line 73
    :cond_3
    iget v0, v1, Luek;->c:I

    .line 74
    .line 75
    iget-object v4, v1, Luek;->a:Ljava/lang/Object;

    .line 76
    .line 77
    iget-object v8, v1, Luek;->g:Ljava/lang/Object;

    .line 78
    .line 79
    check-cast v8, Ladhe;

    .line 80
    .line 81
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    move-object v9, v8

    .line 85
    goto/16 :goto_1

    .line 86
    .line 87
    :cond_4
    iget v0, v1, Luek;->c:I

    .line 88
    .line 89
    iget-object v9, v1, Luek;->g:Ljava/lang/Object;

    .line 90
    .line 91
    check-cast v9, Ladhe;

    .line 92
    .line 93
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 94
    .line 95
    .line 96
    goto :goto_0

    .line 97
    :cond_5
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    iget-object v0, v1, Luek;->g:Ljava/lang/Object;

    .line 101
    .line 102
    check-cast v0, Ladhe;

    .line 103
    .line 104
    iget-object v11, v1, Luek;->f:Luea;

    .line 105
    .line 106
    iget-object v11, v11, Luea;->a:Labhf;

    .line 107
    .line 108
    iget v12, v11, Labhf;->f:I

    .line 109
    .line 110
    iget v13, v11, Labhf;->e:I

    .line 111
    .line 112
    invoke-static {v13}, Lzzl;->b(I)I

    .line 113
    .line 114
    .line 115
    move-result v13

    .line 116
    if-nez v13, :cond_6

    .line 117
    .line 118
    move v13, v9

    .line 119
    :cond_6
    iget-object v14, v1, Luek;->e:Luel;

    .line 120
    .line 121
    const/16 v15, 0x192

    .line 122
    .line 123
    if-ne v13, v15, :cond_d

    .line 124
    .line 125
    if-lez v12, :cond_c

    .line 126
    .line 127
    iget-object v13, v14, Luel;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 128
    .line 129
    new-instance v15, Ljava/lang/Integer;

    .line 130
    .line 131
    invoke-direct {v15, v12}, Ljava/lang/Integer;-><init>(I)V

    .line 132
    .line 133
    .line 134
    invoke-virtual {v13, v15}, Lj$/util/concurrent/ConcurrentHashMap;->containsKey(Ljava/lang/Object;)Z

    .line 135
    .line 136
    .line 137
    move-result v13

    .line 138
    if-nez v13, :cond_b

    .line 139
    .line 140
    iget-object v13, v14, Luel;->e:Lj$/util/concurrent/ConcurrentHashMap;

    .line 141
    .line 142
    new-instance v15, Ljava/lang/Integer;

    .line 143
    .line 144
    invoke-direct {v15, v12}, Ljava/lang/Integer;-><init>(I)V

    .line 145
    .line 146
    .line 147
    invoke-virtual {v13, v15}, Lj$/util/concurrent/ConcurrentHashMap;->containsKey(Ljava/lang/Object;)Z

    .line 148
    .line 149
    .line 150
    move-result v13

    .line 151
    if-nez v13, :cond_b

    .line 152
    .line 153
    iget v11, v11, Labhf;->c:I

    .line 154
    .line 155
    const/16 v13, 0x10

    .line 156
    .line 157
    if-ne v11, v13, :cond_a

    .line 158
    .line 159
    iput-object v0, v1, Luek;->g:Ljava/lang/Object;

    .line 160
    .line 161
    iput v12, v1, Luek;->c:I

    .line 162
    .line 163
    iput v9, v1, Luek;->d:I

    .line 164
    .line 165
    invoke-virtual {v14, v4, v1}, Luel;->a(ZLacvx;)Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    move-result-object v9

    .line 169
    if-eq v9, v2, :cond_9

    .line 170
    .line 171
    move-object v9, v0

    .line 172
    move v0, v12

    .line 173
    :goto_0
    const v11, 0x7fffffff

    .line 174
    .line 175
    .line 176
    invoke-static {v11, v4, v10, v3}, Lacyz;->x(IILacxs;I)Ladgf;

    .line 177
    .line 178
    .line 179
    move-result-object v4

    .line 180
    iget-object v11, v1, Luek;->e:Luel;

    .line 181
    .line 182
    iput-object v9, v1, Luek;->g:Ljava/lang/Object;

    .line 183
    .line 184
    iput-object v4, v1, Luek;->a:Ljava/lang/Object;

    .line 185
    .line 186
    iput v0, v1, Luek;->c:I

    .line 187
    .line 188
    iput v8, v1, Luek;->d:I

    .line 189
    .line 190
    invoke-virtual {v11}, Luel;->g()Ljava/lang/Object;

    .line 191
    .line 192
    .line 193
    move-result-object v8

    .line 194
    if-eq v8, v2, :cond_9

    .line 195
    .line 196
    :goto_1
    move-object v8, v4

    .line 197
    move v4, v0

    .line 198
    iget-object v0, v1, Luek;->e:Luel;

    .line 199
    .line 200
    new-instance v11, Ljava/lang/Integer;

    .line 201
    .line 202
    invoke-direct {v11, v4}, Ljava/lang/Integer;-><init>(I)V

    .line 203
    .line 204
    .line 205
    iget-object v12, v0, Luel;->e:Lj$/util/concurrent/ConcurrentHashMap;

    .line 206
    .line 207
    invoke-interface {v12, v11, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 208
    .line 209
    .line 210
    :try_start_2
    iget-object v11, v0, Luel;->c:Ljava/lang/Object;

    .line 211
    .line 212
    iget-object v12, v1, Luek;->f:Luea;

    .line 213
    .line 214
    monitor-enter v11
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 215
    :try_start_3
    iget-object v0, v0, Luel;->f:Lwrk;

    .line 216
    .line 217
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 218
    .line 219
    .line 220
    move-result-object v0

    .line 221
    check-cast v0, Ludz;

    .line 222
    .line 223
    invoke-virtual {v0, v12}, Ludz;->c(Ljava/lang/Object;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 224
    .line 225
    .line 226
    :try_start_4
    monitor-exit v11

    .line 227
    invoke-interface {v8}, Ladgf;->A()Ladfu;

    .line 228
    .line 229
    .line 230
    move-result-object v0

    .line 231
    :goto_2
    iput-object v9, v1, Luek;->g:Ljava/lang/Object;

    .line 232
    .line 233
    iput-object v8, v1, Luek;->a:Ljava/lang/Object;

    .line 234
    .line 235
    iput-object v0, v1, Luek;->b:Ljava/lang/Object;

    .line 236
    .line 237
    iput v4, v1, Luek;->c:I

    .line 238
    .line 239
    iput v7, v1, Luek;->d:I

    .line 240
    .line 241
    move-object v11, v0

    .line 242
    check-cast v11, Ladfu;

    .line 243
    .line 244
    invoke-virtual {v11, v1}, Ladfu;->a(Lacvx;)Ljava/lang/Object;

    .line 245
    .line 246
    .line 247
    move-result-object v11
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_1
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 248
    if-eq v11, v2, :cond_9

    .line 249
    .line 250
    :goto_3
    move v15, v4

    .line 251
    move-object v13, v8

    .line 252
    :try_start_5
    check-cast v11, Ljava/lang/Boolean;

    .line 253
    .line 254
    invoke-virtual {v11}, Ljava/lang/Boolean;->booleanValue()Z

    .line 255
    .line 256
    .line 257
    move-result v4

    .line 258
    if-eqz v4, :cond_7

    .line 259
    .line 260
    move-object v4, v0

    .line 261
    check-cast v4, Ladfu;

    .line 262
    .line 263
    invoke-virtual {v4}, Ladfu;->b()Ljava/lang/Object;

    .line 264
    .line 265
    .line 266
    move-result-object v4

    .line 267
    check-cast v4, Labhg;

    .line 268
    .line 269
    iput-object v9, v1, Luek;->g:Ljava/lang/Object;

    .line 270
    .line 271
    iput-object v13, v1, Luek;->a:Ljava/lang/Object;

    .line 272
    .line 273
    iput-object v0, v1, Luek;->b:Ljava/lang/Object;

    .line 274
    .line 275
    iput v15, v1, Luek;->c:I

    .line 276
    .line 277
    iput v6, v1, Luek;->d:I

    .line 278
    .line 279
    invoke-interface {v9, v4, v1}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 280
    .line 281
    .line 282
    move-result-object v4
    :try_end_5
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_0
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 283
    if-eq v4, v2, :cond_9

    .line 284
    .line 285
    move-object v8, v13

    .line 286
    move v4, v15

    .line 287
    goto :goto_2

    .line 288
    :cond_7
    iget-object v14, v1, Luek;->e:Luel;

    .line 289
    .line 290
    sget-object v0, Ladel;->a:Ladel;

    .line 291
    .line 292
    new-instance v12, Lrne;

    .line 293
    .line 294
    const/16 v16, 0x0

    .line 295
    .line 296
    const/16 v17, 0x3

    .line 297
    .line 298
    invoke-direct/range {v12 .. v17}, Lrne;-><init>(Ladgf;Luel;ILacvx;I)V

    .line 299
    .line 300
    .line 301
    iput-object v10, v1, Luek;->g:Ljava/lang/Object;

    .line 302
    .line 303
    iput-object v10, v1, Luek;->a:Ljava/lang/Object;

    .line 304
    .line 305
    iput-object v10, v1, Luek;->b:Ljava/lang/Object;

    .line 306
    .line 307
    iput v5, v1, Luek;->d:I

    .line 308
    .line 309
    invoke-static {v0, v12, v1}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 310
    .line 311
    .line 312
    move-result-object v0

    .line 313
    if-eq v0, v2, :cond_9

    .line 314
    .line 315
    :goto_4
    sget-object v2, Lactx;->a:Lactx;

    .line 316
    .line 317
    goto :goto_9

    .line 318
    :catchall_0
    move-exception v0

    .line 319
    move-object v5, v13

    .line 320
    move v7, v15

    .line 321
    goto :goto_7

    .line 322
    :catch_0
    move-exception v0

    .line 323
    move-object v8, v13

    .line 324
    move v4, v15

    .line 325
    goto :goto_5

    .line 326
    :catchall_1
    move-exception v0

    .line 327
    :try_start_6
    monitor-exit v11

    .line 328
    throw v0
    :try_end_6
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_1
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 329
    :catch_1
    move-exception v0

    .line 330
    :goto_5
    :try_start_7
    instance-of v5, v0, Ljava/util/concurrent/CancellationException;
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 331
    .line 332
    const-string v6, "PrivateArateaClientImpl.kt"

    .line 333
    .line 334
    if-eqz v5, :cond_8

    .line 335
    .line 336
    :try_start_8
    sget-object v5, Luel;->a:Lxhg;

    .line 337
    .line 338
    invoke-virtual {v5}, Lxgw;->d()Lxhu;

    .line 339
    .line 340
    .line 341
    move-result-object v5

    .line 342
    check-cast v5, Lxhd;

    .line 343
    .line 344
    invoke-interface {v5, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 345
    .line 346
    .line 347
    move-result-object v5

    .line 348
    const-string v7, "com/google/android/libraries/mdi/privatearatea/client/PrivateArateaClientImpl"

    .line 349
    .line 350
    const-string v9, "sendWithStreamedResponse$<anonymous>"

    .line 351
    .line 352
    const/16 v11, 0xa7

    .line 353
    .line 354
    invoke-interface {v5, v7, v9, v11, v6}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 355
    .line 356
    .line 357
    move-result-object v5

    .line 358
    check-cast v5, Lxhd;

    .line 359
    .line 360
    const-string v6, "PrivateArateaClient streaming request was cancelled."

    .line 361
    .line 362
    invoke-interface {v5, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 363
    .line 364
    .line 365
    goto :goto_6

    .line 366
    :cond_8
    sget-object v5, Luel;->a:Lxhg;

    .line 367
    .line 368
    invoke-virtual {v5}, Lxgw;->d()Lxhu;

    .line 369
    .line 370
    .line 371
    move-result-object v5

    .line 372
    check-cast v5, Lxhd;

    .line 373
    .line 374
    invoke-interface {v5, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 375
    .line 376
    .line 377
    move-result-object v5

    .line 378
    const-string v7, "com/google/android/libraries/mdi/privatearatea/client/PrivateArateaClientImpl"

    .line 379
    .line 380
    const-string v9, "sendWithStreamedResponse$<anonymous>"

    .line 381
    .line 382
    const/16 v11, 0xa9

    .line 383
    .line 384
    invoke-interface {v5, v7, v9, v11, v6}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 385
    .line 386
    .line 387
    move-result-object v5

    .line 388
    check-cast v5, Lxhd;

    .line 389
    .line 390
    const-string v6, "PrivateArateaClient streaming request failed."

    .line 391
    .line 392
    invoke-interface {v5, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 393
    .line 394
    .line 395
    :goto_6
    throw v0
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 396
    :catchall_2
    move-exception v0

    .line 397
    move v7, v4

    .line 398
    move-object v5, v8

    .line 399
    :goto_7
    iget-object v6, v1, Luek;->e:Luel;

    .line 400
    .line 401
    sget-object v11, Ladel;->a:Ladel;

    .line 402
    .line 403
    new-instance v4, Lrne;

    .line 404
    .line 405
    const/4 v8, 0x0

    .line 406
    const/4 v9, 0x3

    .line 407
    invoke-direct/range {v4 .. v9}, Lrne;-><init>(Ladgf;Luel;ILacvx;I)V

    .line 408
    .line 409
    .line 410
    iput-object v0, v1, Luek;->g:Ljava/lang/Object;

    .line 411
    .line 412
    iput-object v10, v1, Luek;->a:Ljava/lang/Object;

    .line 413
    .line 414
    iput-object v10, v1, Luek;->b:Ljava/lang/Object;

    .line 415
    .line 416
    iput v3, v1, Luek;->d:I

    .line 417
    .line 418
    invoke-static {v11, v4, v1}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 419
    .line 420
    .line 421
    move-result-object v1

    .line 422
    if-eq v1, v2, :cond_9

    .line 423
    .line 424
    :goto_8
    throw v0

    .line 425
    :cond_9
    :goto_9
    return-object v2

    .line 426
    :cond_a
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 427
    .line 428
    const-string v1, "StreamGenerateContentRequest must be set in request to PrivateArateaClient for streaming."

    .line 429
    .line 430
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 431
    .line 432
    .line 433
    throw v0

    .line 434
    :cond_b
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 435
    .line 436
    const-string v1, "Request ID must be unique in request to PrivateArateaClient."

    .line 437
    .line 438
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 439
    .line 440
    .line 441
    throw v0

    .line 442
    :cond_c
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 443
    .line 444
    const-string v1, "Request ID must be set in request to PrivateArateaClient."

    .line 445
    .line 446
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 447
    .line 448
    .line 449
    throw v0

    .line 450
    :cond_d
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 451
    .line 452
    const-string v1, "Feature name in PrivateArateaClient request does not match feature name in the session\'s connection strategy."

    .line 453
    .line 454
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 455
    .line 456
    .line 457
    throw v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 2

    .line 1
    new-instance v0, Luek;

    .line 2
    .line 3
    iget-object v1, p0, Luek;->e:Luel;

    .line 4
    .line 5
    iget-object p0, p0, Luek;->f:Luea;

    .line 6
    .line 7
    invoke-direct {v0, v1, p0, p2}, Luek;-><init>(Luel;Luea;Lacvx;)V

    .line 8
    .line 9
    .line 10
    iput-object p1, v0, Luek;->g:Ljava/lang/Object;

    .line 11
    .line 12
    return-object v0
.end method
