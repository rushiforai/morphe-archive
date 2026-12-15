.class public final synthetic Ladp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Ladp;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string p1, "SELECT * FROM workspec WHERE state=1"

    .line 7
    .line 8
    iput-object p1, p0, Ladp;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(I[B)V
    .locals 0

    .line 11
    iput p1, p0, Ladp;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p1, "SELECT id FROM workspec WHERE state=0 AND schedule_requested_at=-1 AND LENGTH(content_uri_triggers)=0 ORDER BY last_enqueue_time DESC LIMIT ?"

    iput-object p1, p0, Ladp;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Ladp;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ladp;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 8

    .line 1
    const-string v0, "<get-keys>(...)"

    .line 2
    .line 3
    iget v1, p0, Ladp;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "it"

    .line 7
    .line 8
    const/4 v4, 0x1

    .line 9
    packed-switch v1, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    check-cast p1, Ljava/lang/Boolean;

    .line 13
    .line 14
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 15
    .line 16
    .line 17
    iget-object p0, p0, Ladp;->a:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p0, Ldms;

    .line 20
    .line 21
    iget-object p0, p0, Ldms;->b:Ldmy;

    .line 22
    .line 23
    iget-object p1, p0, Ldmy;->o:Ldmt;

    .line 24
    .line 25
    invoke-virtual {p1}, Ldmt;->c()V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Ldmy;->l:Ldmq;

    .line 29
    .line 30
    invoke-virtual {p0}, Ldmq;->a()V

    .line 31
    .line 32
    .line 33
    sget-object p0, Lactx;->a:Lactx;

    .line 34
    .line 35
    return-object p0

    .line 36
    :pswitch_0
    check-cast p1, Ljava/lang/Boolean;

    .line 37
    .line 38
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 39
    .line 40
    .line 41
    iget-object p0, p0, Ladp;->a:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast p0, Ldmq;

    .line 44
    .line 45
    invoke-virtual {p0}, Ldmq;->a()V

    .line 46
    .line 47
    .line 48
    iget-object p0, p0, Ldmq;->b:Ldmy;

    .line 49
    .line 50
    iget-object p1, p0, Ldmy;->o:Ldmt;

    .line 51
    .line 52
    iget-object p1, p1, Ldmt;->d:Lbwc;

    .line 53
    .line 54
    const/high16 v0, 0x3f800000    # 1.0f

    .line 55
    .line 56
    iput v0, p1, Lbwc;->a:F

    .line 57
    .line 58
    invoke-virtual {p0}, Ldmy;->invalidate()V

    .line 59
    .line 60
    .line 61
    sget-object p0, Lactx;->a:Lactx;

    .line 62
    .line 63
    return-object p0

    .line 64
    :pswitch_1
    check-cast p1, Ljava/lang/RuntimeException;

    .line 65
    .line 66
    new-instance v0, Ldml;

    .line 67
    .line 68
    invoke-direct {v0, p1}, Ldml;-><init>(Ljava/lang/RuntimeException;)V

    .line 69
    .line 70
    .line 71
    iget-object p0, p0, Ladp;->a:Ljava/lang/Object;

    .line 72
    .line 73
    const-string p1, "onPlatformCallbackException"

    .line 74
    .line 75
    invoke-static {p0, p1, v0}, Ladcl;->j(Ladci;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 76
    .line 77
    .line 78
    sget-object p0, Lactx;->a:Lactx;

    .line 79
    .line 80
    return-object p0

    .line 81
    :pswitch_2
    check-cast p1, Lclq;

    .line 82
    .line 83
    if-nez p1, :cond_0

    .line 84
    .line 85
    const-string v0, "_connection"

    .line 86
    .line 87
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    :cond_0
    iget-object p0, p0, Ladp;->a:Ljava/lang/Object;

    .line 91
    .line 92
    check-cast p0, Ljava/lang/String;

    .line 93
    .line 94
    invoke-virtual {p1, p0}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    const-wide/16 v0, 0xa

    .line 99
    .line 100
    :try_start_0
    invoke-interface {p0, v4, v0, v1}, Lckx;->h(IJ)V

    .line 101
    .line 102
    .line 103
    new-instance p1, Ljava/util/ArrayList;

    .line 104
    .line 105
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 106
    .line 107
    .line 108
    :goto_0
    invoke-interface {p0}, Lckx;->m()Z

    .line 109
    .line 110
    .line 111
    move-result v0

    .line 112
    if-eqz v0, :cond_1

    .line 113
    .line 114
    invoke-interface {p0, v2}, Lckx;->e(I)Ljava/lang/String;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    invoke-interface {p1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 119
    .line 120
    .line 121
    goto :goto_0

    .line 122
    :cond_1
    invoke-interface {p0}, Lckx;->close()V

    .line 123
    .line 124
    .line 125
    goto/16 :goto_8

    .line 126
    .line 127
    :catchall_0
    move-exception p1

    .line 128
    invoke-interface {p0}, Lckx;->close()V

    .line 129
    .line 130
    .line 131
    throw p1

    .line 132
    :pswitch_3
    check-cast p1, Lclq;

    .line 133
    .line 134
    iget-object p0, p0, Ladp;->a:Ljava/lang/Object;

    .line 135
    .line 136
    check-cast p0, Ljava/lang/String;

    .line 137
    .line 138
    invoke-static {p0, p1}, Lgna;->I(Ljava/lang/String;Lclq;)Ljava/util/List;

    .line 139
    .line 140
    .line 141
    move-result-object p0

    .line 142
    return-object p0

    .line 143
    :pswitch_4
    check-cast p1, Ljava/util/List;

    .line 144
    .line 145
    const-string v1, "activityStacks"

    .line 146
    .line 147
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    iget-object p0, p0, Ladp;->a:Ljava/lang/Object;

    .line 151
    .line 152
    move-object v1, p0

    .line 153
    check-cast v1, Lcte;

    .line 154
    .line 155
    iget-object v1, v1, Lcte;->c:Ljava/lang/Object;

    .line 156
    .line 157
    invoke-interface {v1}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 158
    .line 159
    .line 160
    :try_start_1
    move-object v2, p0

    .line 161
    check-cast v2, Lcte;

    .line 162
    .line 163
    iget-object v2, v2, Lcte;->f:Ljava/lang/Object;

    .line 164
    .line 165
    move-object v3, v2

    .line 166
    check-cast v3, Landroid/util/ArrayMap;

    .line 167
    .line 168
    invoke-virtual {v3}, Landroid/util/ArrayMap;->keySet()Ljava/util/Set;

    .line 169
    .line 170
    .line 171
    move-result-object v3

    .line 172
    invoke-static {v3, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 173
    .line 174
    .line 175
    move-object v4, v2

    .line 176
    check-cast v4, Landroid/util/ArrayMap;

    .line 177
    .line 178
    invoke-virtual {v4}, Landroid/util/ArrayMap;->clear()V

    .line 179
    .line 180
    .line 181
    new-instance v4, Ljava/util/ArrayList;

    .line 182
    .line 183
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 184
    .line 185
    .line 186
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 187
    .line 188
    .line 189
    move-result-object p1

    .line 190
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 191
    .line 192
    .line 193
    move-result v5

    .line 194
    if-eqz v5, :cond_3

    .line 195
    .line 196
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 197
    .line 198
    .line 199
    move-result-object v5

    .line 200
    invoke-static {v5}, Lbv$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroidx/window/extensions/embedding/ActivityStack;

    .line 201
    .line 202
    .line 203
    move-result-object v6

    .line 204
    invoke-static {v6}, Lbv$$ExternalSyntheticApiModelOutline0;->m(Landroidx/window/extensions/embedding/ActivityStack;)Ljava/lang/String;

    .line 205
    .line 206
    .line 207
    move-result-object v6

    .line 208
    if-eqz v6, :cond_2

    .line 209
    .line 210
    invoke-interface {v4, v5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 211
    .line 212
    .line 213
    :cond_2
    goto :goto_1

    .line 214
    :cond_3
    invoke-static {v4}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 215
    .line 216
    .line 217
    move-result-object p1

    .line 218
    new-instance v4, Ljava/util/ArrayList;

    .line 219
    .line 220
    const/16 v5, 0xa

    .line 221
    .line 222
    invoke-static {p1, v5}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 223
    .line 224
    .line 225
    move-result v5

    .line 226
    invoke-direct {v4, v5}, Ljava/util/ArrayList;-><init>(I)V

    .line 227
    .line 228
    .line 229
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 230
    .line 231
    .line 232
    move-result-object p1

    .line 233
    :goto_2
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 234
    .line 235
    .line 236
    move-result v5

    .line 237
    if-eqz v5, :cond_4

    .line 238
    .line 239
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 240
    .line 241
    .line 242
    move-result-object v5

    .line 243
    invoke-static {v5}, Lbv$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroidx/window/extensions/embedding/ActivityStack;

    .line 244
    .line 245
    .line 246
    move-result-object v5

    .line 247
    new-instance v6, Lactk;

    .line 248
    .line 249
    invoke-static {v5}, Lbv$$ExternalSyntheticApiModelOutline0;->m(Landroidx/window/extensions/embedding/ActivityStack;)Ljava/lang/String;

    .line 250
    .line 251
    .line 252
    move-result-object v7

    .line 253
    invoke-static {v7}, Lacyo;->c(Ljava/lang/Object;)V

    .line 254
    .line 255
    .line 256
    invoke-direct {v6, v7, v5}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 257
    .line 258
    .line 259
    invoke-interface {v4, v6}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 260
    .line 261
    .line 262
    goto :goto_2

    .line 263
    :cond_4
    invoke-static {v2, v4}, Lzws;->ah(Ljava/util/Map;Ljava/lang/Iterable;)V

    .line 264
    .line 265
    .line 266
    invoke-interface {v3}, Ljava/util/Set;->isEmpty()Z

    .line 267
    .line 268
    .line 269
    move-result p1

    .line 270
    if-nez p1, :cond_7

    .line 271
    .line 272
    new-instance p1, Ljava/util/ArrayList;

    .line 273
    .line 274
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 275
    .line 276
    .line 277
    check-cast v2, Landroid/util/ArrayMap;

    .line 278
    .line 279
    invoke-virtual {v2}, Landroid/util/ArrayMap;->keySet()Ljava/util/Set;

    .line 280
    .line 281
    .line 282
    move-result-object v2

    .line 283
    invoke-static {v2, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 284
    .line 285
    .line 286
    invoke-interface {v3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 287
    .line 288
    .line 289
    move-result-object v0

    .line 290
    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 291
    .line 292
    .line 293
    move-result v3

    .line 294
    if-eqz v3, :cond_6

    .line 295
    .line 296
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 297
    .line 298
    .line 299
    move-result-object v3

    .line 300
    check-cast v3, Ljava/lang/String;

    .line 301
    .line 302
    invoke-interface {v2, v3}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 303
    .line 304
    .line 305
    move-result v4

    .line 306
    if-nez v4, :cond_5

    .line 307
    .line 308
    move-object v4, p0

    .line 309
    check-cast v4, Lcte;

    .line 310
    .line 311
    iget-object v4, v4, Lcte;->a:Ljava/lang/Object;

    .line 312
    .line 313
    invoke-static {v4, v3}, Lbv$$ExternalSyntheticApiModelOutline0;->m(Landroidx/window/extensions/embedding/ActivityEmbeddingComponent;Ljava/lang/String;)Landroidx/window/extensions/embedding/ActivityStack$Token;

    .line 314
    .line 315
    .line 316
    move-result-object v4

    .line 317
    if-nez v4, :cond_5

    .line 318
    .line 319
    invoke-virtual {p1, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 320
    .line 321
    .line 322
    :cond_5
    goto :goto_3

    .line 323
    :cond_6
    invoke-virtual {p1}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    .line 324
    .line 325
    .line 326
    move-result-object p1

    .line 327
    const-string v0, "iterator(...)"

    .line 328
    .line 329
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 330
    .line 331
    .line 332
    :goto_4
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 333
    .line 334
    .line 335
    move-result v0

    .line 336
    if-eqz v0, :cond_7

    .line 337
    .line 338
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 339
    .line 340
    .line 341
    move-result-object v0

    .line 342
    const-string v2, "next(...)"

    .line 343
    .line 344
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 345
    .line 346
    .line 347
    check-cast v0, Ljava/lang/String;

    .line 348
    .line 349
    move-object v2, p0

    .line 350
    check-cast v2, Lcte;

    .line 351
    .line 352
    iget-object v2, v2, Lcte;->d:Ljava/lang/Object;

    .line 353
    .line 354
    invoke-interface {v2, v0}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 355
    .line 356
    .line 357
    move-object v2, p0

    .line 358
    check-cast v2, Lcte;

    .line 359
    .line 360
    iget-object v2, v2, Lcte;->e:Ljava/lang/Object;

    .line 361
    .line 362
    check-cast v2, Landroid/util/ArrayMap;

    .line 363
    .line 364
    invoke-virtual {v2, v0}, Landroid/util/ArrayMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 365
    .line 366
    .line 367
    goto :goto_4

    .line 368
    :cond_7
    invoke-interface {v1}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 369
    .line 370
    .line 371
    sget-object p0, Lactx;->a:Lactx;

    .line 372
    .line 373
    return-object p0

    .line 374
    :catchall_1
    move-exception p0

    .line 375
    invoke-interface {v1}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 376
    .line 377
    .line 378
    throw p0

    .line 379
    :pswitch_5
    check-cast p1, Lckx;

    .line 380
    .line 381
    invoke-static {p1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 382
    .line 383
    .line 384
    const-string v0, "statement"

    .line 385
    .line 386
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 387
    .line 388
    .line 389
    iget-object p0, p0, Ladp;->a:Ljava/lang/Object;

    .line 390
    .line 391
    check-cast p0, Lcim;

    .line 392
    .line 393
    iget v0, p0, Lcim;->g:I

    .line 394
    .line 395
    if-lez v0, :cond_f

    .line 396
    .line 397
    move v1, v4

    .line 398
    :goto_5
    iget-object v2, p0, Lcim;->f:[I

    .line 399
    .line 400
    aget v2, v2, v1

    .line 401
    .line 402
    if-eq v2, v4, :cond_d

    .line 403
    .line 404
    const/4 v3, 0x2

    .line 405
    if-eq v2, v3, :cond_c

    .line 406
    .line 407
    const/4 v3, 0x3

    .line 408
    if-eq v2, v3, :cond_b

    .line 409
    .line 410
    const/4 v3, 0x4

    .line 411
    const-string v5, "Required value was null."

    .line 412
    .line 413
    if-eq v2, v3, :cond_9

    .line 414
    .line 415
    const/4 v3, 0x5

    .line 416
    if-ne v2, v3, :cond_e

    .line 417
    .line 418
    iget-object v2, p0, Lcim;->e:[[B

    .line 419
    .line 420
    aget-object v2, v2, v1

    .line 421
    .line 422
    if-eqz v2, :cond_8

    .line 423
    .line 424
    invoke-interface {p1, v1, v2}, Lckx;->f(I[B)V

    .line 425
    .line 426
    .line 427
    goto :goto_6

    .line 428
    :cond_8
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 429
    .line 430
    invoke-direct {p0, v5}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 431
    .line 432
    .line 433
    throw p0

    .line 434
    :cond_9
    iget-object v2, p0, Lcim;->d:[Ljava/lang/String;

    .line 435
    .line 436
    aget-object v2, v2, v1

    .line 437
    .line 438
    if-eqz v2, :cond_a

    .line 439
    .line 440
    invoke-interface {p1, v1, v2}, Lckx;->j(ILjava/lang/String;)V

    .line 441
    .line 442
    .line 443
    goto :goto_6

    .line 444
    :cond_a
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 445
    .line 446
    invoke-direct {p0, v5}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 447
    .line 448
    .line 449
    throw p0

    .line 450
    :cond_b
    iget-object v2, p0, Lcim;->c:[D

    .line 451
    .line 452
    aget-wide v5, v2, v1

    .line 453
    .line 454
    invoke-interface {p1, v1, v5, v6}, Lckx;->g(ID)V

    .line 455
    .line 456
    .line 457
    goto :goto_6

    .line 458
    :cond_c
    iget-object v2, p0, Lcim;->b:[J

    .line 459
    .line 460
    aget-wide v5, v2, v1

    .line 461
    .line 462
    invoke-interface {p1, v1, v5, v6}, Lckx;->h(IJ)V

    .line 463
    .line 464
    .line 465
    goto :goto_6

    .line 466
    :cond_d
    invoke-interface {p1, v1}, Lckx;->i(I)V

    .line 467
    .line 468
    .line 469
    :cond_e
    :goto_6
    if-eq v1, v0, :cond_f

    .line 470
    .line 471
    add-int/lit8 v1, v1, 0x1

    .line 472
    .line 473
    goto :goto_5

    .line 474
    :cond_f
    sget-object p0, Lactx;->a:Lactx;

    .line 475
    .line 476
    return-object p0

    .line 477
    :pswitch_6
    check-cast p1, Lckx;

    .line 478
    .line 479
    invoke-static {p1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 480
    .line 481
    .line 482
    new-instance v0, Lchh;

    .line 483
    .line 484
    invoke-direct {v0, p1}, Lchh;-><init>(Lckx;)V

    .line 485
    .line 486
    .line 487
    iget-object p0, p0, Ladp;->a:Ljava/lang/Object;

    .line 488
    .line 489
    invoke-interface {p0, v0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 490
    .line 491
    .line 492
    sget-object p0, Lactx;->a:Lactx;

    .line 493
    .line 494
    return-object p0

    .line 495
    :pswitch_7
    check-cast p1, Lclq;

    .line 496
    .line 497
    invoke-static {p1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 498
    .line 499
    .line 500
    iget-object p0, p0, Ladp;->a:Ljava/lang/Object;

    .line 501
    .line 502
    invoke-interface {p0}, Lacxh;->a()Ljava/lang/Object;

    .line 503
    .line 504
    .line 505
    move-result-object p0

    .line 506
    return-object p0

    .line 507
    :pswitch_8
    check-cast p1, Lckz;

    .line 508
    .line 509
    const-string v0, "db"

    .line 510
    .line 511
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 512
    .line 513
    .line 514
    iget-object p0, p0, Ladp;->a:Ljava/lang/Object;

    .line 515
    .line 516
    check-cast p0, Lchg;

    .line 517
    .line 518
    iput-object p1, p0, Lchg;->e:Lckz;

    .line 519
    .line 520
    sget-object p0, Lactx;->a:Lactx;

    .line 521
    .line 522
    return-object p0

    .line 523
    :pswitch_9
    check-cast p1, Lbzx;

    .line 524
    .line 525
    sget-object v0, Lbzy;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 526
    .line 527
    invoke-static {p1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 528
    .line 529
    .line 530
    iget-object p0, p0, Ladp;->a:Ljava/lang/Object;

    .line 531
    .line 532
    check-cast p0, Lbzx;

    .line 533
    .line 534
    invoke-virtual {p0}, Lbzx;->a()V

    .line 535
    .line 536
    .line 537
    sget-object p0, Lactx;->a:Lactx;

    .line 538
    .line 539
    return-object p0

    .line 540
    :pswitch_a
    check-cast p1, Lcbw;

    .line 541
    .line 542
    const-string v0, "releaseFence"

    .line 543
    .line 544
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 545
    .line 546
    .line 547
    iget-object p0, p0, Ladp;->a:Ljava/lang/Object;

    .line 548
    .line 549
    check-cast p0, Lbzl;

    .line 550
    .line 551
    iget-object v0, p0, Lbzl;->b:Lcbw;

    .line 552
    .line 553
    if-eqz v0, :cond_10

    .line 554
    .line 555
    invoke-virtual {v0}, Lcbw;->close()V

    .line 556
    .line 557
    .line 558
    :cond_10
    iput-object p1, p0, Lbzl;->b:Lcbw;

    .line 559
    .line 560
    sget-object p0, Lactx;->a:Lactx;

    .line 561
    .line 562
    return-object p0

    .line 563
    :pswitch_b
    iget-object p0, p0, Ladp;->a:Ljava/lang/Object;

    .line 564
    .line 565
    if-ne p1, p0, :cond_11

    .line 566
    .line 567
    const-string p0, "(this)"

    .line 568
    .line 569
    return-object p0

    .line 570
    :cond_11
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 571
    .line 572
    .line 573
    move-result-object p0

    .line 574
    return-object p0

    .line 575
    :pswitch_c
    check-cast p1, Ljava/lang/Void;

    .line 576
    .line 577
    iget-object p0, p0, Ladp;->a:Ljava/lang/Object;

    .line 578
    .line 579
    check-cast p0, Lala;

    .line 580
    .line 581
    iget-object p0, p0, Lala;->l:Lycb;

    .line 582
    .line 583
    return-object p0

    .line 584
    :pswitch_d
    iget-object p0, p0, Ladp;->a:Ljava/lang/Object;

    .line 585
    .line 586
    move-object v0, p0

    .line 587
    check-cast v0, Lauj;

    .line 588
    .line 589
    iget-object v0, v0, Lauj;->a:Loo;

    .line 590
    .line 591
    invoke-interface {v0, p1}, Loo;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 592
    .line 593
    .line 594
    move-result-object p1

    .line 595
    check-cast p0, Lcdr;

    .line 596
    .line 597
    invoke-virtual {p0, p1}, Lcdr;->i(Ljava/lang/Object;)V

    .line 598
    .line 599
    .line 600
    sget-object p0, Lactx;->a:Lactx;

    .line 601
    .line 602
    return-object p0

    .line 603
    :pswitch_e
    check-cast p1, Laqi;

    .line 604
    .line 605
    iget-object p1, p1, Laqi;->b:Layg;

    .line 606
    .line 607
    iget-object p0, p0, Ladp;->a:Ljava/lang/Object;

    .line 608
    .line 609
    invoke-static {p1, p0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 610
    .line 611
    .line 612
    move-result p0

    .line 613
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 614
    .line 615
    .line 616
    move-result-object p0

    .line 617
    goto :goto_9

    .line 618
    :pswitch_f
    check-cast p1, Laae;

    .line 619
    .line 620
    const-string v0, "frameMetadata"

    .line 621
    .line 622
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 623
    .line 624
    .line 625
    iget-object p0, p0, Ladp;->a:Ljava/lang/Object;

    .line 626
    .line 627
    invoke-interface {p0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 628
    .line 629
    .line 630
    move-result-object p0

    .line 631
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 632
    .line 633
    .line 634
    move-result-object p0

    .line 635
    :goto_7
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 636
    .line 637
    .line 638
    move-result v0

    .line 639
    if-eqz v0, :cond_12

    .line 640
    .line 641
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 642
    .line 643
    .line 644
    move-result-object v0

    .line 645
    check-cast v0, Ljava/util/Map$Entry;

    .line 646
    .line 647
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 648
    .line 649
    .line 650
    move-result-object v1

    .line 651
    check-cast v1, Landroid/hardware/camera2/CaptureResult$Key;

    .line 652
    .line 653
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 654
    .line 655
    .line 656
    move-result-object v0

    .line 657
    check-cast v0, Ljava/util/List;

    .line 658
    .line 659
    invoke-interface {p1, v1}, Laae;->b(Landroid/hardware/camera2/CaptureResult$Key;)Ljava/lang/Object;

    .line 660
    .line 661
    .line 662
    move-result-object v1

    .line 663
    invoke-static {v0, v1}, Lzws;->bl(Ljava/lang/Iterable;Ljava/lang/Object;)Z

    .line 664
    .line 665
    .line 666
    move-result v0

    .line 667
    if-eqz v0, :cond_13

    .line 668
    .line 669
    goto :goto_7

    .line 670
    :cond_12
    move v2, v4

    .line 671
    :cond_13
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 672
    .line 673
    .line 674
    move-result-object p0

    .line 675
    goto :goto_9

    .line 676
    :pswitch_10
    iget-object p0, p0, Ladp;->a:Ljava/lang/Object;

    .line 677
    .line 678
    check-cast p0, Lagb;

    .line 679
    .line 680
    iget-object p0, p0, Lagb;->b:Ljava/lang/Object;

    .line 681
    .line 682
    check-cast p0, Lacul;

    .line 683
    .line 684
    invoke-virtual {p0, p1}, Lacul;->addLast(Ljava/lang/Object;)V

    .line 685
    .line 686
    .line 687
    sget-object p0, Lactx;->a:Lactx;

    .line 688
    .line 689
    goto :goto_9

    .line 690
    :pswitch_11
    iget-object p0, p0, Ladp;->a:Ljava/lang/Object;

    .line 691
    .line 692
    check-cast p0, Lmbk;

    .line 693
    .line 694
    iget-object p0, p0, Lmbk;->c:Ljava/lang/Object;

    .line 695
    .line 696
    check-cast p0, Lacul;

    .line 697
    .line 698
    invoke-virtual {p0, p1}, Lacul;->addLast(Ljava/lang/Object;)V

    .line 699
    .line 700
    .line 701
    sget-object p0, Lactx;->a:Lactx;

    .line 702
    .line 703
    goto :goto_9

    .line 704
    :pswitch_12
    check-cast p1, Ljava/lang/Throwable;

    .line 705
    .line 706
    iget-object p0, p0, Ladp;->a:Ljava/lang/Object;

    .line 707
    .line 708
    sget-object p1, Lactx;->a:Lactx;

    .line 709
    .line 710
    check-cast p0, Ladef;

    .line 711
    .line 712
    invoke-virtual {p0, p1}, Ladef;->S(Ljava/lang/Object;)Z

    .line 713
    .line 714
    .line 715
    goto :goto_8

    .line 716
    :pswitch_13
    check-cast p1, Ljava/lang/Throwable;

    .line 717
    .line 718
    iget-object p0, p0, Ladp;->a:Ljava/lang/Object;

    .line 719
    .line 720
    check-cast p0, Lafq;

    .line 721
    .line 722
    iget-object p0, p0, Lafq;->b:Ladby;

    .line 723
    .line 724
    sget-object p1, Lactx;->a:Lactx;

    .line 725
    .line 726
    invoke-virtual {p0, p1}, Ladef;->S(Ljava/lang/Object;)Z

    .line 727
    .line 728
    .line 729
    :goto_8
    move-object p0, p1

    .line 730
    :goto_9
    return-object p0

    .line 731
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
