.class final Lxp;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field final synthetic b:Lql;

.field final synthetic c:Lxq;

.field final synthetic d:Ljava/util/List;

.field final synthetic e:Ljava/util/Map;

.field final synthetic f:Lahd;

.field private synthetic g:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lql;Lxq;Ljava/util/List;Lahd;Ljava/util/Map;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lxp;->b:Lql;

    .line 2
    .line 3
    iput-object p2, p0, Lxp;->c:Lxq;

    .line 4
    .line 5
    iput-object p3, p0, Lxp;->d:Ljava/util/List;

    .line 6
    .line 7
    iput-object p4, p0, Lxp;->f:Lahd;

    .line 8
    .line 9
    iput-object p5, p0, Lxp;->e:Ljava/util/Map;

    .line 10
    .line 11
    const/4 p1, 0x2

    .line 12
    invoke-direct {p0, p1, p6}, Lacws;-><init>(ILacvx;)V

    .line 13
    .line 14
    .line 15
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
    check-cast p0, Lxp;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lxp;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 12

    .line 1
    iget-object v0, p0, Lxp;->g:Ljava/lang/Object;

    .line 2
    .line 3
    move-object v1, v0

    .line 4
    check-cast v1, Ladci;

    .line 5
    .line 6
    sget-object v7, Lacwf;->a:Lacwf;

    .line 7
    .line 8
    iget v0, p0, Lxp;->a:I

    .line 9
    .line 10
    const/4 v8, 0x1

    .line 11
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    move-object v6, p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    iget-object v3, p0, Lxp;->b:Lql;

    .line 19
    .line 20
    invoke-virtual {v3}, Lql;->e()Z

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    if-eqz p1, :cond_11

    .line 25
    .line 26
    iget-object v0, p0, Lxp;->c:Lxq;

    .line 27
    .line 28
    iget-object v2, p0, Lxp;->d:Ljava/util/List;

    .line 29
    .line 30
    iput-object v1, p0, Lxp;->g:Ljava/lang/Object;

    .line 31
    .line 32
    iput v8, p0, Lxp;->a:I

    .line 33
    .line 34
    const-wide/16 v4, 0x1388

    .line 35
    .line 36
    move-object v6, p0

    .line 37
    invoke-virtual/range {v0 .. v6}, Lxq;->b(Ladci;Ljava/util/List;Lql;JLacvx;)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    if-eq p1, v7, :cond_10

    .line 42
    .line 43
    :goto_0
    check-cast p1, Ljava/util/List;

    .line 44
    .line 45
    if-nez p1, :cond_1

    .line 46
    .line 47
    sget-object v7, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 48
    .line 49
    return-object v7

    .line 50
    :cond_1
    iget-object p0, v6, Lxp;->c:Lxq;

    .line 51
    .line 52
    iget-object v2, v6, Lxp;->f:Lahd;

    .line 53
    .line 54
    iget-object v0, v6, Lxp;->d:Ljava/util/List;

    .line 55
    .line 56
    invoke-static {v0, p1}, Lzws;->bg(Ljava/lang/Iterable;Ljava/lang/Iterable;)Ljava/util/List;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    invoke-static {p1}, Lzws;->ae(Ljava/lang/Iterable;)Ljava/util/Map;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    iget-object v0, v6, Lxp;->e:Ljava/util/Map;

    .line 65
    .line 66
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 67
    .line 68
    .line 69
    move-result-object v3

    .line 70
    const/16 v4, 0xa

    .line 71
    .line 72
    invoke-static {v3, v4}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 73
    .line 74
    .line 75
    move-result v4

    .line 76
    invoke-static {v4}, Lzws;->Y(I)I

    .line 77
    .line 78
    .line 79
    move-result v4

    .line 80
    new-instance v5, Ljava/util/LinkedHashMap;

    .line 81
    .line 82
    const/16 v6, 0x10

    .line 83
    .line 84
    invoke-static {v4, v6}, Lacyo;->r(II)I

    .line 85
    .line 86
    .line 87
    move-result v4

    .line 88
    invoke-direct {v5, v4}, Ljava/util/LinkedHashMap;-><init>(I)V

    .line 89
    .line 90
    .line 91
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 92
    .line 93
    .line 94
    move-result-object v3

    .line 95
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 96
    .line 97
    .line 98
    move-result v4

    .line 99
    if-eqz v4, :cond_2

    .line 100
    .line 101
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object v4

    .line 105
    check-cast v4, Ljava/util/Map$Entry;

    .line 106
    .line 107
    invoke-interface {v4}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v6

    .line 111
    check-cast v6, Lard;

    .line 112
    .line 113
    invoke-interface {v4}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object v4

    .line 117
    check-cast v4, Landroid/view/Surface;

    .line 118
    .line 119
    new-instance v7, Lactk;

    .line 120
    .line 121
    invoke-direct {v7, v4, v6}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    iget-object v4, v7, Lactk;->a:Ljava/lang/Object;

    .line 125
    .line 126
    iget-object v6, v7, Lactk;->b:Ljava/lang/Object;

    .line 127
    .line 128
    invoke-interface {v5, v4, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    goto :goto_1

    .line 132
    :cond_2
    iget-object v3, p0, Lxq;->b:Ljava/lang/Object;

    .line 133
    .line 134
    monitor-enter v3

    .line 135
    :try_start_0
    invoke-static {v1}, Ladcl;->l(Ladci;)Z

    .line 136
    .line 137
    .line 138
    move-result v4

    .line 139
    const/4 v6, 0x4

    .line 140
    const/4 v7, 0x0

    .line 141
    if-eqz v4, :cond_e

    .line 142
    .line 143
    iget-object v4, p0, Lxq;->g:Ladby;

    .line 144
    .line 145
    if-nez v4, :cond_e

    .line 146
    .line 147
    iput-object v5, p0, Lxq;->e:Ljava/util/Map;

    .line 148
    .line 149
    iput-boolean v8, p0, Lxq;->f:Z

    .line 150
    .line 151
    iget-object v4, p0, Lxq;->h:Lzq;

    .line 152
    .line 153
    invoke-virtual {v4}, Lzq;->a()Lzw;

    .line 154
    .line 155
    .line 156
    move-result-object v4

    .line 157
    iget-object v5, v4, Lzw;->b:Ljava/lang/Object;

    .line 158
    .line 159
    monitor-enter v5
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_4

    .line 160
    :try_start_1
    iget-object v9, v4, Lzw;->d:Ljava/util/Set;

    .line 161
    .line 162
    invoke-interface {v9, p0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 163
    .line 164
    .line 165
    iget-object v4, v4, Lzw;->c:Ljava/util/Map;

    .line 166
    .line 167
    new-instance v9, Ljava/util/LinkedHashMap;

    .line 168
    .line 169
    invoke-direct {v9}, Ljava/util/LinkedHashMap;-><init>()V

    .line 170
    .line 171
    .line 172
    invoke-interface {v4}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 173
    .line 174
    .line 175
    move-result-object v4

    .line 176
    invoke-interface {v4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 177
    .line 178
    .line 179
    move-result-object v4

    .line 180
    :goto_2
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 181
    .line 182
    .line 183
    move-result v10

    .line 184
    if-eqz v10, :cond_4

    .line 185
    .line 186
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 187
    .line 188
    .line 189
    move-result-object v10

    .line 190
    check-cast v10, Ljava/util/Map$Entry;

    .line 191
    .line 192
    invoke-interface {v10}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    move-result-object v11

    .line 196
    check-cast v11, Ljava/lang/Number;

    .line 197
    .line 198
    invoke-virtual {v11}, Ljava/lang/Number;->intValue()I

    .line 199
    .line 200
    .line 201
    move-result v11

    .line 202
    if-lez v11, :cond_3

    .line 203
    .line 204
    invoke-interface {v10}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 205
    .line 206
    .line 207
    move-result-object v11

    .line 208
    invoke-interface {v10}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 209
    .line 210
    .line 211
    move-result-object v10

    .line 212
    invoke-interface {v9, v11, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 213
    .line 214
    .line 215
    :cond_3
    goto :goto_2

    .line 216
    :cond_4
    invoke-interface {v9}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 217
    .line 218
    .line 219
    move-result-object v4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    .line 220
    :try_start_2
    monitor-exit v5

    .line 221
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 222
    .line 223
    .line 224
    move-result-object v4

    .line 225
    :goto_3
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 226
    .line 227
    .line 228
    move-result v5

    .line 229
    if-eqz v5, :cond_5

    .line 230
    .line 231
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 232
    .line 233
    .line 234
    move-result-object v5

    .line 235
    check-cast v5, Landroid/view/Surface;

    .line 236
    .line 237
    invoke-virtual {p0, v5}, Lxq;->d(Landroid/view/Surface;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_4

    .line 238
    .line 239
    .line 240
    goto :goto_3

    .line 241
    :cond_5
    monitor-exit v3

    .line 242
    new-instance v3, Ljava/util/ArrayList;

    .line 243
    .line 244
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 245
    .line 246
    .line 247
    :try_start_3
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 248
    .line 249
    .line 250
    move-result-object v0

    .line 251
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 252
    .line 253
    .line 254
    move-result-object v0

    .line 255
    :goto_4
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 256
    .line 257
    .line 258
    move-result v4

    .line 259
    if-eqz v4, :cond_a

    .line 260
    .line 261
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 262
    .line 263
    .line 264
    move-result-object v4

    .line 265
    check-cast v4, Ljava/util/Map$Entry;

    .line 266
    .line 267
    invoke-interface {v4}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 268
    .line 269
    .line 270
    move-result-object v5

    .line 271
    check-cast v5, Lard;

    .line 272
    .line 273
    invoke-interface {v4}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 274
    .line 275
    .line 276
    move-result-object v4

    .line 277
    check-cast v4, Labm;

    .line 278
    .line 279
    iget v4, v4, Labm;->a:I

    .line 280
    .line 281
    iget-object v9, p0, Lxq;->b:Ljava/lang/Object;

    .line 282
    .line 283
    monitor-enter v9
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 284
    :try_start_4
    invoke-static {v1}, Ladcl;->l(Ladci;)Z

    .line 285
    .line 286
    .line 287
    move-result v10

    .line 288
    if-eqz v10, :cond_6

    .line 289
    .line 290
    iget-object v10, p0, Lxq;->g:Ladby;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 291
    .line 292
    if-nez v10, :cond_6

    .line 293
    .line 294
    move v10, v8

    .line 295
    goto :goto_5

    .line 296
    :cond_6
    move v10, v7

    .line 297
    :goto_5
    :try_start_5
    monitor-exit v9
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 298
    if-nez v10, :cond_7

    .line 299
    .line 300
    invoke-virtual {p0, v2, v3}, Lxq;->f(Lahd;Ljava/util/List;)V

    .line 301
    .line 302
    .line 303
    goto/16 :goto_7

    .line 304
    .line 305
    :cond_7
    :try_start_6
    invoke-interface {p1, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 306
    .line 307
    .line 308
    move-result-object v9

    .line 309
    if-eqz v9, :cond_9

    .line 310
    .line 311
    check-cast v9, Landroid/view/Surface;

    .line 312
    .line 313
    const-string v10, "CXCP"

    .line 314
    .line 315
    const/4 v11, 0x3

    .line 316
    invoke-static {v10, v11}, Lamq;->f(Ljava/lang/String;I)Z

    .line 317
    .line 318
    .line 319
    move-result v10

    .line 320
    if-eqz v10, :cond_8

    .line 321
    .line 322
    invoke-static {v4}, Labm;->a(I)Ljava/lang/String;

    .line 323
    .line 324
    .line 325
    invoke-static {v9}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 326
    .line 327
    .line 328
    :cond_8
    invoke-virtual {v2, v4, v9}, Lahd;->c(ILandroid/view/Surface;)V

    .line 329
    .line 330
    .line 331
    new-instance v9, Labm;

    .line 332
    .line 333
    invoke-direct {v9, v4}, Labm;-><init>(I)V

    .line 334
    .line 335
    .line 336
    invoke-interface {v3, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 337
    .line 338
    .line 339
    iget-object v9, p0, Lxq;->a:Lru;

    .line 340
    .line 341
    invoke-interface {v9, v4, v5, v2}, Lru;->c(ILard;Lahd;)V

    .line 342
    .line 343
    .line 344
    goto :goto_4

    .line 345
    :cond_9
    const-string p1, "Required value was null."

    .line 346
    .line 347
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 348
    .line 349
    invoke-direct {v0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 350
    .line 351
    .line 352
    throw v0

    .line 353
    :catchall_0
    move-exception v0

    .line 354
    move-object p1, v0

    .line 355
    monitor-exit v9

    .line 356
    throw p1

    .line 357
    :cond_a
    iget-object p1, p0, Lxq;->b:Ljava/lang/Object;

    .line 358
    .line 359
    monitor-enter p1
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 360
    :try_start_7
    invoke-static {v1}, Ladcl;->l(Ladci;)Z

    .line 361
    .line 362
    .line 363
    move-result v0

    .line 364
    if-eqz v0, :cond_b

    .line 365
    .line 366
    iget-object v0, p0, Lxq;->g:Ladby;

    .line 367
    .line 368
    if-nez v0, :cond_b

    .line 369
    .line 370
    iput-boolean v7, p0, Lxq;->f:Z

    .line 371
    .line 372
    const-string v0, "CXCP"

    .line 373
    .line 374
    invoke-static {v0, v6}, Lamq;->f(Ljava/lang/String;I)Z

    .line 375
    .line 376
    .line 377
    move-result v0

    .line 378
    if-eqz v0, :cond_c

    .line 379
    .line 380
    const-string v0, "CXCP"

    .line 381
    .line 382
    const-string v1, "Surface setup complete"

    .line 383
    .line 384
    invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 385
    .line 386
    .line 387
    goto :goto_6

    .line 388
    :cond_b
    move v8, v7

    .line 389
    :cond_c
    :goto_6
    :try_start_8
    monitor-exit p1
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 390
    if-nez v8, :cond_d

    .line 391
    .line 392
    invoke-virtual {p0, v2, v3}, Lxq;->f(Lahd;Ljava/util/List;)V

    .line 393
    .line 394
    .line 395
    :cond_d
    move v7, v8

    .line 396
    goto :goto_7

    .line 397
    :catchall_1
    move-exception v0

    .line 398
    :try_start_9
    monitor-exit p1

    .line 399
    throw v0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_2

    .line 400
    :catchall_2
    move-exception v0

    .line 401
    move-object p1, v0

    .line 402
    invoke-virtual {p0, v2, v3}, Lxq;->f(Lahd;Ljava/util/List;)V

    .line 403
    .line 404
    .line 405
    throw p1

    .line 406
    :catchall_3
    move-exception v0

    .line 407
    move-object p0, v0

    .line 408
    :try_start_a
    monitor-exit v5

    .line 409
    throw p0

    .line 410
    :cond_e
    const-string p1, "CXCP"

    .line 411
    .line 412
    invoke-static {p1, v6}, Lamq;->f(Ljava/lang/String;I)Z

    .line 413
    .line 414
    .line 415
    move-result p1

    .line 416
    if-eqz p1, :cond_f

    .line 417
    .line 418
    const-string p1, "CXCP"

    .line 419
    .line 420
    invoke-static {v1}, Ladcl;->l(Ladci;)Z

    .line 421
    .line 422
    .line 423
    move-result v0

    .line 424
    iget-object p0, p0, Lxq;->g:Ladby;

    .line 425
    .line 426
    new-instance v1, Ljava/lang/StringBuilder;

    .line 427
    .line 428
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 429
    .line 430
    .line 431
    const-string v2, "Failed to configure Surfaces: isActive="

    .line 432
    .line 433
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 434
    .line 435
    .line 436
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 437
    .line 438
    .line 439
    const-string v0, ", stopDeferred="

    .line 440
    .line 441
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 442
    .line 443
    .line 444
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 445
    .line 446
    .line 447
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 448
    .line 449
    .line 450
    move-result-object p0

    .line 451
    invoke-static {p1, p0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_4

    .line 452
    .line 453
    .line 454
    :cond_f
    monitor-exit v3

    .line 455
    :goto_7
    invoke-static {v7}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 456
    .line 457
    .line 458
    move-result-object v7

    .line 459
    :cond_10
    return-object v7

    .line 460
    :catchall_4
    move-exception v0

    .line 461
    move-object p0, v0

    .line 462
    monitor-exit v3

    .line 463
    throw p0

    .line 464
    :cond_11
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 465
    .line 466
    const-string p1, "Check failed."

    .line 467
    .line 468
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 469
    .line 470
    .line 471
    throw p0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 7

    .line 1
    new-instance v0, Lxp;

    .line 2
    .line 3
    iget-object v1, p0, Lxp;->b:Lql;

    .line 4
    .line 5
    iget-object v2, p0, Lxp;->c:Lxq;

    .line 6
    .line 7
    iget-object v3, p0, Lxp;->d:Ljava/util/List;

    .line 8
    .line 9
    iget-object v4, p0, Lxp;->f:Lahd;

    .line 10
    .line 11
    iget-object v5, p0, Lxp;->e:Ljava/util/Map;

    .line 12
    .line 13
    move-object v6, p2

    .line 14
    invoke-direct/range {v0 .. v6}, Lxp;-><init>(Lql;Lxq;Ljava/util/List;Lahd;Ljava/util/Map;Lacvx;)V

    .line 15
    .line 16
    .line 17
    iput-object p1, v0, Lxp;->g:Ljava/lang/Object;

    .line 18
    .line 19
    return-object v0
.end method
