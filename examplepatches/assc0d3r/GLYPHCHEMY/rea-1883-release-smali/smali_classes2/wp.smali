.class public final Lwp;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field final synthetic a:Lwr;


# direct methods
.method public constructor <init>(Lacvx;Lwr;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lwp;->a:Lwr;

    .line 2
    .line 3
    const/4 p2, 0x2

    .line 4
    invoke-direct {p0, p2, p1}, Lacws;-><init>(ILacvx;)V

    .line 5
    .line 6
    .line 7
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
    check-cast p0, Lwp;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lwp;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 11

    .line 1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Lwp;->a:Lwr;

    .line 5
    .line 6
    iget-object v0, p1, Lwr;->g:Ladbd;

    .line 7
    .line 8
    invoke-virtual {v0}, Ladbd;->a()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    const/4 v1, 0x3

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    const-string p0, "CXCP"

    .line 16
    .line 17
    invoke-static {p0, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 18
    .line 19
    .line 20
    goto/16 :goto_7

    .line 21
    .line 22
    :cond_0
    iget-object p1, p1, Lwr;->a:Lsw;

    .line 23
    .line 24
    invoke-virtual {p1}, Lsw;->d()Lahd;

    .line 25
    .line 26
    .line 27
    move-result-object v6

    .line 28
    invoke-virtual {p1}, Lsw;->d()Lahd;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    const-string v2, "<set-?>"

    .line 33
    .line 34
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    iget-object v2, p1, Lsw;->f:Lbfo;

    .line 38
    .line 39
    iput-object v0, v2, Lbfo;->b:Ljava/lang/Object;

    .line 40
    .line 41
    invoke-virtual {p1}, Lsw;->d()Lahd;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    const-string v2, "cameraGraph"

    .line 46
    .line 47
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    iget-object p1, p1, Lsw;->b:Lpn;

    .line 51
    .line 52
    iget-object v2, p1, Lpn;->a:Ljava/lang/Object;

    .line 53
    .line 54
    monitor-enter v2

    .line 55
    :try_start_0
    const-string v3, "CXCP"

    .line 56
    .line 57
    invoke-static {v3, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 58
    .line 59
    .line 60
    move-result v3

    .line 61
    if-eqz v3, :cond_1

    .line 62
    .line 63
    iget-object v3, p1, Lpn;->g:Lahd;

    .line 64
    .line 65
    invoke-static {v3}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    :cond_1
    iget-object v3, p1, Lpn;->d:Laqe;

    .line 72
    .line 73
    sget-object v4, Laqe;->c:Laqe;

    .line 74
    .line 75
    const/4 v9, 0x0

    .line 76
    if-eq v3, v4, :cond_2

    .line 77
    .line 78
    sget-object v3, Laqe;->e:Laqe;

    .line 79
    .line 80
    invoke-virtual {p1, v3, v9}, Lpn;->a(Laqe;Lakv;)V

    .line 81
    .line 82
    .line 83
    invoke-virtual {p1, v4, v9}, Lpn;->a(Laqe;Lakv;)V

    .line 84
    .line 85
    .line 86
    :cond_2
    iput-object v0, p1, Lpn;->g:Lahd;

    .line 87
    .line 88
    iput-object v9, p1, Lpn;->h:Lahd;

    .line 89
    .line 90
    iput-object v4, p1, Lpn;->d:Laqe;

    .line 91
    .line 92
    iput-object v9, p1, Lpn;->e:Lakv;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 93
    .line 94
    monitor-exit v2

    .line 95
    iget-object p1, v6, Lahd;->e:Ladbd;

    .line 96
    .line 97
    invoke-virtual {p1}, Ladbd;->a()Z

    .line 98
    .line 99
    .line 100
    move-result p1

    .line 101
    if-nez p1, :cond_10

    .line 102
    .line 103
    invoke-static {v6}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    const-string p1, "#start"

    .line 107
    .line 108
    invoke-virtual {v6}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 109
    .line 110
    .line 111
    move-result-object v0

    .line 112
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object p1

    .line 116
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 117
    .line 118
    .line 119
    const-string p1, "Starting "

    .line 120
    .line 121
    invoke-static {v6}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 122
    .line 123
    .line 124
    invoke-virtual {v6}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    invoke-virtual {p1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 129
    .line 130
    .line 131
    move-result-object p1

    .line 132
    const-string v0, "CXCP"

    .line 133
    .line 134
    invoke-static {v0, p1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 135
    .line 136
    .line 137
    iget-object p1, v6, Lahd;->f:Lahy;

    .line 138
    .line 139
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 140
    .line 141
    .line 142
    iget-object v0, p1, Lahy;->d:Ladjd;

    .line 143
    .line 144
    sget-object v2, Laah;->a:Laah;

    .line 145
    .line 146
    invoke-virtual {v0, v2}, Ladjd;->e(Ljava/lang/Object;)V

    .line 147
    .line 148
    .line 149
    iget-object p1, p1, Lahy;->c:Ljava/util/List;

    .line 150
    .line 151
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 152
    .line 153
    .line 154
    move-result-object p1

    .line 155
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 156
    .line 157
    .line 158
    move-result v0

    .line 159
    if-eqz v0, :cond_3

    .line 160
    .line 161
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    move-result-object v0

    .line 165
    check-cast v0, Lbfo;

    .line 166
    .line 167
    invoke-virtual {v0}, Lbfo;->c()Lahd;

    .line 168
    .line 169
    .line 170
    move-result-object v3

    .line 171
    iget-object v0, v0, Lbfo;->c:Ljava/lang/Object;

    .line 172
    .line 173
    check-cast v0, Lpn;

    .line 174
    .line 175
    invoke-virtual {v0, v3, v2}, Lpn;->b(Lahd;Laak;)V

    .line 176
    .line 177
    .line 178
    goto :goto_0

    .line 179
    :cond_3
    iget-object p1, v6, Lahd;->c:Lyw;

    .line 180
    .line 181
    invoke-interface {p1}, Lyw;->d()V

    .line 182
    .line 183
    .line 184
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 185
    .line 186
    .line 187
    iget-object p1, p0, Lwp;->a:Lwr;

    .line 188
    .line 189
    iget-object v0, p1, Lwr;->a:Lsw;

    .line 190
    .line 191
    invoke-virtual {v0}, Lsw;->b()Ljava/util/Map;

    .line 192
    .line 193
    .line 194
    move-result-object v7

    .line 195
    invoke-virtual {p1}, Lwr;->a()Lql;

    .line 196
    .line 197
    .line 198
    move-result-object v2

    .line 199
    invoke-virtual {v2}, Lql;->c()Lasu;

    .line 200
    .line 201
    .line 202
    move-result-object v2

    .line 203
    if-eqz v2, :cond_6

    .line 204
    .line 205
    iget-object v3, v2, Lasu;->g:Laqv;

    .line 206
    .line 207
    invoke-virtual {v3}, Laqv;->d()Ljava/util/List;

    .line 208
    .line 209
    .line 210
    move-result-object v3

    .line 211
    const-string v4, "getSurfaces(...)"

    .line 212
    .line 213
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 214
    .line 215
    .line 216
    invoke-virtual {v2}, Lasu;->g()Ljava/util/List;

    .line 217
    .line 218
    .line 219
    move-result-object v2

    .line 220
    const-string v4, "getSurfaces(...)"

    .line 221
    .line 222
    invoke-static {v2, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 223
    .line 224
    .line 225
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 226
    .line 227
    .line 228
    move-result-object v2

    .line 229
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 230
    .line 231
    .line 232
    move-result v4

    .line 233
    if-eqz v4, :cond_4

    .line 234
    .line 235
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 236
    .line 237
    .line 238
    move-result-object v4

    .line 239
    move-object v5, v4

    .line 240
    check-cast v5, Lard;

    .line 241
    .line 242
    invoke-interface {v3, v5}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 243
    .line 244
    .line 245
    move-result v5

    .line 246
    if-eqz v5, :cond_5

    .line 247
    .line 248
    goto :goto_1

    .line 249
    :cond_4
    move-object v4, v9

    .line 250
    :cond_5
    check-cast v4, Lard;

    .line 251
    .line 252
    if-eqz v4, :cond_6

    .line 253
    .line 254
    invoke-static {v4}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 255
    .line 256
    .line 257
    move-result-object v2

    .line 258
    invoke-virtual {v0, v2}, Lsw;->c(Ljava/util/Collection;)Ljava/util/Set;

    .line 259
    .line 260
    .line 261
    move-result-object v0

    .line 262
    invoke-static {v0}, Lzws;->aN(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 263
    .line 264
    .line 265
    move-result-object v0

    .line 266
    check-cast v0, Labm;

    .line 267
    .line 268
    :cond_6
    const-string v0, "CXCP"

    .line 269
    .line 270
    invoke-static {v0, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 271
    .line 272
    .line 273
    invoke-virtual {p1}, Lwr;->a()Lql;

    .line 274
    .line 275
    .line 276
    move-result-object v0

    .line 277
    invoke-virtual {v0}, Lql;->e()Z

    .line 278
    .line 279
    .line 280
    move-result v0

    .line 281
    if-eqz v0, :cond_d

    .line 282
    .line 283
    invoke-virtual {p1}, Lwr;->b()Lxq;

    .line 284
    .line 285
    .line 286
    move-result-object v4

    .line 287
    const-string v0, "access$getUseCaseSurfaceManager(...)"

    .line 288
    .line 289
    invoke-static {v4, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 290
    .line 291
    .line 292
    invoke-virtual {p1}, Lwr;->a()Lql;

    .line 293
    .line 294
    .line 295
    move-result-object v3

    .line 296
    const-string p1, "access$getSessionConfigAdapter(...)"

    .line 297
    .line 298
    invoke-static {v3, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 299
    .line 300
    .line 301
    const-string p1, "graph"

    .line 302
    .line 303
    invoke-static {v6, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 304
    .line 305
    .line 306
    const-string p1, "sessionConfigAdapter"

    .line 307
    .line 308
    invoke-static {v3, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 309
    .line 310
    .line 311
    const-string p1, "surfaceToStreamMap"

    .line 312
    .line 313
    invoke-static {v7, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 314
    .line 315
    .line 316
    iget-object p1, v4, Lxq;->b:Ljava/lang/Object;

    .line 317
    .line 318
    monitor-enter p1

    .line 319
    :try_start_1
    iget-object v0, v4, Lxq;->c:Ladco;

    .line 320
    .line 321
    if-nez v0, :cond_c

    .line 322
    .line 323
    iget-object v0, v4, Lxq;->g:Ladby;

    .line 324
    .line 325
    if-nez v0, :cond_b

    .line 326
    .line 327
    iget-object v0, v4, Lxq;->e:Ljava/util/Map;

    .line 328
    .line 329
    if-nez v0, :cond_a

    .line 330
    .line 331
    iget-object v0, v3, Lql;->f:Lacth;

    .line 332
    .line 333
    invoke-interface {v0}, Lacth;->a()Ljava/lang/Object;

    .line 334
    .line 335
    .line 336
    move-result-object v0

    .line 337
    const-string v2, "getValue(...)"

    .line 338
    .line 339
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 340
    .line 341
    .line 342
    move-object v5, v0

    .line 343
    check-cast v5, Ljava/util/List;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 344
    .line 345
    const/4 v10, 0x0

    .line 346
    :try_start_2
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 347
    .line 348
    .line 349
    move-result v0
    :try_end_2
    .catch Larb; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 350
    if-nez v0, :cond_8

    .line 351
    .line 352
    move v2, v10

    .line 353
    :goto_2
    :try_start_3
    invoke-interface {v5, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 354
    .line 355
    .line 356
    move-result-object v0

    .line 357
    check-cast v0, Lard;

    .line 358
    .line 359
    invoke-virtual {v0}, Lard;->f()V

    .line 360
    .line 361
    .line 362
    add-int/lit8 v2, v2, 0x1

    .line 363
    .line 364
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 365
    .line 366
    .line 367
    move-result v0
    :try_end_3
    .catch Larb; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 368
    if-ge v2, v0, :cond_8

    .line 369
    .line 370
    goto :goto_2

    .line 371
    :catch_0
    move-exception v0

    .line 372
    goto :goto_4

    .line 373
    :goto_3
    if-ltz v2, :cond_7

    .line 374
    .line 375
    :try_start_4
    invoke-interface {v5, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 376
    .line 377
    .line 378
    move-result-object v6

    .line 379
    check-cast v6, Lard;

    .line 380
    .line 381
    invoke-virtual {v6}, Lard;->e()V

    .line 382
    .line 383
    .line 384
    :goto_4
    add-int/lit8 v2, v2, -0x1

    .line 385
    .line 386
    goto :goto_3

    .line 387
    :cond_7
    throw v0
    :try_end_4
    .catch Larb; {:try_start_4 .. :try_end_4} :catch_1
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 388
    :cond_8
    :try_start_5
    iget-object v0, v4, Lxq;->i:Laalt;

    .line 389
    .line 390
    iget-object v0, v0, Laalt;->c:Ljava/lang/Object;

    .line 391
    .line 392
    new-instance v2, Lxp;

    .line 393
    .line 394
    const/4 v8, 0x0

    .line 395
    invoke-direct/range {v2 .. v8}, Lxp;-><init>(Lql;Lxq;Ljava/util/List;Lahd;Ljava/util/Map;Lacvx;)V

    .line 396
    .line 397
    .line 398
    invoke-static {v0, v9, v10, v2, v1}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 399
    .line 400
    .line 401
    move-result-object v0

    .line 402
    new-instance v1, Ltc;

    .line 403
    .line 404
    const/16 v2, 0xe

    .line 405
    .line 406
    invoke-direct {v1, v5, v2}, Ltc;-><init>(Ljava/lang/Object;I)V

    .line 407
    .line 408
    .line 409
    invoke-interface {v0, v1}, Ladco;->z(Lacxs;)V

    .line 410
    .line 411
    .line 412
    iput-object v0, v4, Lxq;->c:Ladco;

    .line 413
    .line 414
    goto :goto_5

    .line 415
    :catch_1
    move-exception v0

    .line 416
    const-string v2, "CXCP"

    .line 417
    .line 418
    const/4 v5, 0x5

    .line 419
    invoke-static {v2, v5}, Lamq;->f(Ljava/lang/String;I)Z

    .line 420
    .line 421
    .line 422
    move-result v2

    .line 423
    if-eqz v2, :cond_9

    .line 424
    .line 425
    const-string v2, "CXCP"

    .line 426
    .line 427
    const-string v5, "Failed to increment DeferrableSurfaces: Surfaces closed"

    .line 428
    .line 429
    invoke-static {v2, v5}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 430
    .line 431
    .line 432
    :cond_9
    iget-object v2, v4, Lxq;->i:Laalt;

    .line 433
    .line 434
    iget-object v2, v2, Laalt;->c:Ljava/lang/Object;

    .line 435
    .line 436
    new-instance v4, Lqk;

    .line 437
    .line 438
    invoke-direct {v4, v3, v0, v9, v1}, Lqk;-><init>(Lql;Larb;Lacvx;I)V

    .line 439
    .line 440
    .line 441
    invoke-static {v2, v9, v10, v4, v1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 442
    .line 443
    .line 444
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 445
    .line 446
    invoke-static {v0}, Ladcl;->q(Ljava/lang/Object;)Ladby;

    .line 447
    .line 448
    .line 449
    move-result-object v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 450
    :goto_5
    monitor-exit p1

    .line 451
    sget-object p1, Lwq;->a:Lwq;

    .line 452
    .line 453
    invoke-interface {v0, p1}, Ladco;->z(Lacxs;)V

    .line 454
    .line 455
    .line 456
    goto :goto_6

    .line 457
    :cond_a
    :try_start_6
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 458
    .line 459
    const-string v0, "Check failed."

    .line 460
    .line 461
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 462
    .line 463
    .line 464
    throw p0

    .line 465
    :cond_b
    const-string p0, "Surfaces being setup after stopped!"

    .line 466
    .line 467
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 468
    .line 469
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 470
    .line 471
    .line 472
    throw v0

    .line 473
    :cond_c
    const-string p0, "Surfaces should only be set up once!"

    .line 474
    .line 475
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 476
    .line 477
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 478
    .line 479
    .line 480
    throw v0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 481
    :catchall_0
    move-exception v0

    .line 482
    move-object p0, v0

    .line 483
    monitor-exit p1

    .line 484
    throw p0

    .line 485
    :cond_d
    const-string p1, "CXCP"

    .line 486
    .line 487
    const/4 v0, 0x6

    .line 488
    invoke-static {p1, v0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 489
    .line 490
    .line 491
    move-result p1

    .line 492
    if-eqz p1, :cond_e

    .line 493
    .line 494
    const-string p1, "CXCP"

    .line 495
    .line 496
    const-string v0, "Unable to create capture session due to conflicting configurations"

    .line 497
    .line 498
    invoke-static {p1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 499
    .line 500
    .line 501
    :cond_e
    :goto_6
    iget-object p0, p0, Lwp;->a:Lwr;

    .line 502
    .line 503
    iget-object p0, p0, Lwr;->b:Lasv;

    .line 504
    .line 505
    if-eqz p0, :cond_f

    .line 506
    .line 507
    invoke-interface {p0}, Lasv;->g()V

    .line 508
    .line 509
    .line 510
    :cond_f
    :goto_7
    sget-object p0, Lactx;->a:Lactx;

    .line 511
    .line 512
    return-object p0

    .line 513
    :cond_10
    const-string p0, "Cannot start "

    .line 514
    .line 515
    const-string p1, " after calling close()"

    .line 516
    .line 517
    invoke-static {v6, p0, p1}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 518
    .line 519
    .line 520
    move-result-object p0

    .line 521
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 522
    .line 523
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 524
    .line 525
    .line 526
    throw p1

    .line 527
    :catchall_1
    move-exception v0

    .line 528
    move-object p0, v0

    .line 529
    monitor-exit v2

    .line 530
    throw p0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 0

    .line 1
    iget-object p0, p0, Lwp;->a:Lwr;

    .line 2
    .line 3
    new-instance p1, Lwp;

    .line 4
    .line 5
    invoke-direct {p1, p2, p0}, Lwp;-><init>(Lacvx;Lwr;)V

    .line 6
    .line 7
    .line 8
    return-object p1
.end method
