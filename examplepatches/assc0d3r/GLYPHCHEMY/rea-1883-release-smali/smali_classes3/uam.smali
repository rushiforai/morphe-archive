.class public final synthetic Luam;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Luam;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Luam;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    const-string v0, "ProtoDataStoreSharedFilesMetadata"

    .line 2
    .line 3
    iget v1, p0, Luam;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    const/4 v4, 0x0

    .line 8
    packed-switch v1, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    check-cast p1, Ljava/lang/Void;

    .line 12
    .line 13
    iget-object p0, p0, Luam;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 16
    .line 17
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    move-object v2, p0

    .line 22
    check-cast v2, Ljava/util/List;

    .line 23
    .line 24
    return-object v2

    .line 25
    :pswitch_0
    check-cast p1, Ltyc;

    .line 26
    .line 27
    sget v1, Lucy;->a:I

    .line 28
    .line 29
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    iget-object v3, p1, Ltyc;->b:Laayf;

    .line 34
    .line 35
    invoke-static {v3}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    invoke-interface {v3}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 40
    .line 41
    .line 42
    move-result-object v3

    .line 43
    invoke-interface {v3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 44
    .line 45
    .line 46
    move-result-object v3

    .line 47
    iget-object p0, p0, Luam;->a:Ljava/lang/Object;

    .line 48
    .line 49
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 50
    .line 51
    .line 52
    move-result v4

    .line 53
    if-eqz v4, :cond_2

    .line 54
    .line 55
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v4

    .line 59
    check-cast v4, Ljava/lang/String;

    .line 60
    .line 61
    :try_start_0
    move-object v5, p0

    .line 62
    check-cast v5, Lubo;

    .line 63
    .line 64
    iget-object v5, v5, Lubo;->a:Landroid/content/Context;

    .line 65
    .line 66
    invoke-static {v4, v5}, Lvki;->R(Ljava/lang/String;Landroid/content/Context;)Ltya;

    .line 67
    .line 68
    .line 69
    move-result-object v5
    :try_end_0
    .catch Ludj; {:try_start_0 .. :try_end_0} :catch_0

    .line 70
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    iget-object v6, p1, Ltyc;->b:Laayf;

    .line 74
    .line 75
    invoke-interface {v6, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v6

    .line 79
    check-cast v6, Ltyb;

    .line 80
    .line 81
    if-nez v6, :cond_0

    .line 82
    .line 83
    move-object v6, v2

    .line 84
    :cond_0
    invoke-virtual {v1, v4}, Laawz;->bd(Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    if-nez v6, :cond_1

    .line 88
    .line 89
    const-string v4, "%s: Unable to read sharedFile from ProtoDataStore."

    .line 90
    .line 91
    invoke-static {v4, v0}, Lucy;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 92
    .line 93
    .line 94
    goto :goto_1

    .line 95
    :cond_1
    invoke-static {v5}, Lvki;->P(Ltya;)Ljava/lang/String;

    .line 96
    .line 97
    .line 98
    move-result-object v4

    .line 99
    invoke-virtual {v1, v4, v6}, Laawz;->bc(Ljava/lang/String;Ltyb;)V

    .line 100
    .line 101
    .line 102
    goto :goto_1

    .line 103
    :catch_0
    const-string v5, "%s Failed to deserialize file key %s, remove and continue."

    .line 104
    .line 105
    invoke-static {v5, v0, v4}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 106
    .line 107
    .line 108
    invoke-virtual {v1, v4}, Laawz;->bd(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    :goto_1
    goto :goto_0

    .line 112
    :cond_2
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    move-object v2, p0

    .line 117
    check-cast v2, Ltyc;

    .line 118
    .line 119
    return-object v2

    .line 120
    :pswitch_1
    check-cast p1, Ltyc;

    .line 121
    .line 122
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 123
    .line 124
    .line 125
    move-result-object p1

    .line 126
    iget-object p0, p0, Luam;->a:Ljava/lang/Object;

    .line 127
    .line 128
    check-cast p0, Ljava/lang/String;

    .line 129
    .line 130
    invoke-virtual {p1, p0}, Laawz;->bd(Ljava/lang/String;)V

    .line 131
    .line 132
    .line 133
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 134
    .line 135
    .line 136
    move-result-object p0

    .line 137
    move-object v2, p0

    .line 138
    check-cast v2, Ltyc;

    .line 139
    .line 140
    return-object v2

    .line 141
    :pswitch_2
    check-cast p1, Lwze;

    .line 142
    .line 143
    iget-object p0, p0, Luam;->a:Ljava/lang/Object;

    .line 144
    .line 145
    invoke-virtual {p1, p0}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 146
    .line 147
    .line 148
    move-result-object p0

    .line 149
    move-object v2, p0

    .line 150
    check-cast v2, Ltyb;

    .line 151
    .line 152
    return-object v2

    .line 153
    :pswitch_3
    check-cast p1, Ljava/lang/Void;

    .line 154
    .line 155
    iget-object v2, p0, Luam;->a:Ljava/lang/Object;

    .line 156
    .line 157
    return-object v2

    .line 158
    :pswitch_4
    check-cast p1, Ltxv;

    .line 159
    .line 160
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 161
    .line 162
    .line 163
    move-result-object v0

    .line 164
    iget-object p1, p1, Ltxv;->b:Laayf;

    .line 165
    .line 166
    invoke-static {p1}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 167
    .line 168
    .line 169
    move-result-object p1

    .line 170
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 171
    .line 172
    .line 173
    move-result-object p1

    .line 174
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 175
    .line 176
    .line 177
    move-result-object p1

    .line 178
    iget-object p0, p0, Luam;->a:Ljava/lang/Object;

    .line 179
    .line 180
    :goto_2
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 181
    .line 182
    .line 183
    move-result v1

    .line 184
    if-eqz v1, :cond_3

    .line 185
    .line 186
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 187
    .line 188
    .line 189
    move-result-object v1

    .line 190
    check-cast v1, Ljava/util/Map$Entry;

    .line 191
    .line 192
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    move-result-object v2

    .line 196
    check-cast v2, Ljava/lang/String;

    .line 197
    .line 198
    :try_start_1
    invoke-static {v2}, Lvki;->T(Ljava/lang/String;)Ltxx;

    .line 199
    .line 200
    .line 201
    move-result-object v3

    .line 202
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 203
    .line 204
    .line 205
    move-result-object v1

    .line 206
    check-cast v1, Ltxq;

    .line 207
    .line 208
    new-instance v4, Luce;

    .line 209
    .line 210
    invoke-direct {v4, v3, v1}, Luce;-><init>(Ltxx;Ltxq;)V

    .line 211
    .line 212
    .line 213
    invoke-interface {p0, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_1
    .catch Ludh; {:try_start_1 .. :try_end_1} :catch_1

    .line 214
    .line 215
    .line 216
    goto :goto_3

    .line 217
    :catch_1
    move-exception v1

    .line 218
    invoke-virtual {v0, v2}, Laawz;->bb(Ljava/lang/String;)V

    .line 219
    .line 220
    .line 221
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 222
    .line 223
    .line 224
    move-result-object v2

    .line 225
    const-string v3, "Failed to deserialized file group key: "

    .line 226
    .line 227
    invoke-virtual {v3, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 228
    .line 229
    .line 230
    move-result-object v2

    .line 231
    invoke-static {v1, v2}, Lucy;->e(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 232
    .line 233
    .line 234
    :goto_3
    goto :goto_2

    .line 235
    :cond_3
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 236
    .line 237
    .line 238
    move-result-object p0

    .line 239
    move-object v2, p0

    .line 240
    check-cast v2, Ltxv;

    .line 241
    .line 242
    return-object v2

    .line 243
    :pswitch_5
    check-cast p1, Ltxv;

    .line 244
    .line 245
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 246
    .line 247
    .line 248
    move-result-object p1

    .line 249
    iget-object p0, p0, Luam;->a:Ljava/lang/Object;

    .line 250
    .line 251
    check-cast p0, Ljava/lang/String;

    .line 252
    .line 253
    invoke-virtual {p1, p0}, Laawz;->bb(Ljava/lang/String;)V

    .line 254
    .line 255
    .line 256
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 257
    .line 258
    .line 259
    move-result-object p0

    .line 260
    move-object v2, p0

    .line 261
    check-cast v2, Ltxv;

    .line 262
    .line 263
    return-object v2

    .line 264
    :pswitch_6
    check-cast p1, Ltxv;

    .line 265
    .line 266
    iget-object p1, p1, Ltxv;->b:Laayf;

    .line 267
    .line 268
    invoke-static {p1}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 269
    .line 270
    .line 271
    move-result-object p1

    .line 272
    iget-object p0, p0, Luam;->a:Ljava/lang/Object;

    .line 273
    .line 274
    invoke-interface {p1, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 275
    .line 276
    .line 277
    move-result-object p0

    .line 278
    move-object v2, p0

    .line 279
    check-cast v2, Ltxq;

    .line 280
    .line 281
    return-object v2

    .line 282
    :pswitch_7
    check-cast p1, Ljava/lang/Void;

    .line 283
    .line 284
    iget-object v2, p0, Luam;->a:Ljava/lang/Object;

    .line 285
    .line 286
    return-object v2

    .line 287
    :pswitch_8
    check-cast p1, Ltxv;

    .line 288
    .line 289
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 290
    .line 291
    .line 292
    move-result-object v0

    .line 293
    iget-object p1, p1, Ltxv;->b:Laayf;

    .line 294
    .line 295
    invoke-static {p1}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 296
    .line 297
    .line 298
    move-result-object p1

    .line 299
    invoke-interface {p1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 300
    .line 301
    .line 302
    move-result-object p1

    .line 303
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 304
    .line 305
    .line 306
    move-result-object p1

    .line 307
    iget-object p0, p0, Luam;->a:Ljava/lang/Object;

    .line 308
    .line 309
    :goto_4
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 310
    .line 311
    .line 312
    move-result v1

    .line 313
    if-eqz v1, :cond_4

    .line 314
    .line 315
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 316
    .line 317
    .line 318
    move-result-object v1

    .line 319
    check-cast v1, Ljava/lang/String;

    .line 320
    .line 321
    :try_start_2
    invoke-static {v1}, Lvki;->T(Ljava/lang/String;)Ltxx;

    .line 322
    .line 323
    .line 324
    move-result-object v2

    .line 325
    invoke-interface {p0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_2
    .catch Ludh; {:try_start_2 .. :try_end_2} :catch_2

    .line 326
    .line 327
    .line 328
    goto :goto_5

    .line 329
    :catch_2
    move-exception v2

    .line 330
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 331
    .line 332
    .line 333
    move-result-object v3

    .line 334
    const-string v4, "Failed to deserialize groupKey:"

    .line 335
    .line 336
    invoke-virtual {v4, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 337
    .line 338
    .line 339
    move-result-object v3

    .line 340
    invoke-static {v2, v3}, Lucy;->e(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 341
    .line 342
    .line 343
    invoke-virtual {v0, v1}, Laawz;->bb(Ljava/lang/String;)V

    .line 344
    .line 345
    .line 346
    :goto_5
    goto :goto_4

    .line 347
    :cond_4
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 348
    .line 349
    .line 350
    move-result-object p0

    .line 351
    move-object v2, p0

    .line 352
    check-cast v2, Ltxv;

    .line 353
    .line 354
    return-object v2

    .line 355
    :pswitch_9
    check-cast p1, Ltxv;

    .line 356
    .line 357
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 358
    .line 359
    .line 360
    move-result-object p1

    .line 361
    iget-object p0, p0, Luam;->a:Ljava/lang/Object;

    .line 362
    .line 363
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 364
    .line 365
    .line 366
    move-result-object p0

    .line 367
    :goto_6
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 368
    .line 369
    .line 370
    move-result v0

    .line 371
    if-eqz v0, :cond_5

    .line 372
    .line 373
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 374
    .line 375
    .line 376
    move-result-object v0

    .line 377
    check-cast v0, Ltxx;

    .line 378
    .line 379
    iget-object v1, v0, Ltxx;->c:Ljava/lang/String;

    .line 380
    .line 381
    iget-object v1, v0, Ltxx;->d:Ljava/lang/String;

    .line 382
    .line 383
    sget v1, Lucy;->a:I

    .line 384
    .line 385
    invoke-static {v0}, Lvki;->V(Ltxx;)Ljava/lang/String;

    .line 386
    .line 387
    .line 388
    move-result-object v0

    .line 389
    invoke-virtual {p1, v0}, Laawz;->bb(Ljava/lang/String;)V

    .line 390
    .line 391
    .line 392
    goto :goto_6

    .line 393
    :cond_5
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 394
    .line 395
    .line 396
    move-result-object p0

    .line 397
    move-object v2, p0

    .line 398
    check-cast v2, Ltxv;

    .line 399
    .line 400
    return-object v2

    .line 401
    :pswitch_a
    check-cast p1, Ltxv;

    .line 402
    .line 403
    iget-object p1, p1, Ltxv;->c:Laayf;

    .line 404
    .line 405
    invoke-static {p1}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 406
    .line 407
    .line 408
    move-result-object p1

    .line 409
    iget-object p0, p0, Luam;->a:Ljava/lang/Object;

    .line 410
    .line 411
    invoke-interface {p1, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 412
    .line 413
    .line 414
    move-result-object p0

    .line 415
    move-object v2, p0

    .line 416
    check-cast v2, Ltxy;

    .line 417
    .line 418
    return-object v2

    .line 419
    :pswitch_b
    check-cast p1, Ltxv;

    .line 420
    .line 421
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 422
    .line 423
    .line 424
    move-result-object p1

    .line 425
    invoke-virtual {p1}, Laawz;->O()V

    .line 426
    .line 427
    .line 428
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 429
    .line 430
    check-cast v0, Ltxv;

    .line 431
    .line 432
    iget-object v1, v0, Ltxv;->d:Laaxu;

    .line 433
    .line 434
    invoke-interface {v1}, Laaxu;->c()Z

    .line 435
    .line 436
    .line 437
    move-result v2

    .line 438
    if-nez v2, :cond_6

    .line 439
    .line 440
    invoke-static {v1}, Laaxe;->E(Laaxu;)Laaxu;

    .line 441
    .line 442
    .line 443
    move-result-object v1

    .line 444
    iput-object v1, v0, Ltxv;->d:Laaxu;

    .line 445
    .line 446
    :cond_6
    iget-object p0, p0, Luam;->a:Ljava/lang/Object;

    .line 447
    .line 448
    iget-object v0, v0, Ltxv;->d:Laaxu;

    .line 449
    .line 450
    invoke-static {p0, v0}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 451
    .line 452
    .line 453
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 454
    .line 455
    .line 456
    move-result-object p0

    .line 457
    move-object v2, p0

    .line 458
    check-cast v2, Ltxv;

    .line 459
    .line 460
    return-object v2

    .line 461
    :pswitch_c
    check-cast p1, Lwze;

    .line 462
    .line 463
    new-instance v0, Lwza;

    .line 464
    .line 465
    const/4 v1, 0x4

    .line 466
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 467
    .line 468
    .line 469
    invoke-virtual {p1}, Lwze;->js()Lxaf;

    .line 470
    .line 471
    .line 472
    move-result-object p1

    .line 473
    invoke-virtual {p1}, Lxaf;->k()Lxfo;

    .line 474
    .line 475
    .line 476
    move-result-object p1

    .line 477
    :goto_7
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 478
    .line 479
    .line 480
    move-result v1

    .line 481
    if-eqz v1, :cond_b

    .line 482
    .line 483
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 484
    .line 485
    .line 486
    move-result-object v1

    .line 487
    check-cast v1, Ljava/util/Map$Entry;

    .line 488
    .line 489
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 490
    .line 491
    .line 492
    move-result-object v2

    .line 493
    check-cast v2, Ltxn;

    .line 494
    .line 495
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 496
    .line 497
    .line 498
    move-result-object v3

    .line 499
    if-eqz v3, :cond_a

    .line 500
    .line 501
    iget v3, v2, Ltxn;->b:I

    .line 502
    .line 503
    and-int/lit16 v3, v3, 0x100

    .line 504
    .line 505
    if-eqz v3, :cond_9

    .line 506
    .line 507
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 508
    .line 509
    .line 510
    move-result-object v1

    .line 511
    check-cast v1, Landroid/net/Uri;

    .line 512
    .line 513
    iget-object v3, v2, Ltxn;->k:Labnr;

    .line 514
    .line 515
    if-nez v3, :cond_7

    .line 516
    .line 517
    sget-object v3, Labnr;->a:Labnr;

    .line 518
    .line 519
    :cond_7
    iget-object v5, p0, Luam;->a:Ljava/lang/Object;

    .line 520
    .line 521
    check-cast v5, Lubk;

    .line 522
    .line 523
    iget-object v5, v5, Lubk;->i:Ltxg;

    .line 524
    .line 525
    invoke-interface {v5}, Ltxg;->l()V

    .line 526
    .line 527
    .line 528
    iget-object v5, v3, Labnr;->b:Laaxu;

    .line 529
    .line 530
    invoke-interface {v5}, Laaxu;->size()I

    .line 531
    .line 532
    .line 533
    move-result v5

    .line 534
    if-eqz v5, :cond_8

    .line 535
    .line 536
    invoke-virtual {v1}, Landroid/net/Uri;->buildUpon()Landroid/net/Uri$Builder;

    .line 537
    .line 538
    .line 539
    move-result-object v1

    .line 540
    invoke-static {v3}, Lvoi;->a(Labnr;)Ljava/lang/String;

    .line 541
    .line 542
    .line 543
    move-result-object v3

    .line 544
    invoke-virtual {v1, v3}, Landroid/net/Uri$Builder;->encodedFragment(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 545
    .line 546
    .line 547
    move-result-object v1

    .line 548
    invoke-virtual {v1}, Landroid/net/Uri$Builder;->build()Landroid/net/Uri;

    .line 549
    .line 550
    .line 551
    move-result-object v1

    .line 552
    :cond_8
    invoke-virtual {v0, v2, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 553
    .line 554
    .line 555
    goto :goto_8

    .line 556
    :cond_9
    invoke-virtual {v0, v1}, Lwza;->g(Ljava/util/Map$Entry;)V

    .line 557
    .line 558
    .line 559
    :cond_a
    :goto_8
    goto :goto_7

    .line 560
    :cond_b
    invoke-virtual {v0, v4}, Lwza;->f(Z)Lwze;

    .line 561
    .line 562
    .line 563
    move-result-object v2

    .line 564
    return-object v2

    .line 565
    :pswitch_d
    check-cast p1, Ljava/lang/Void;

    .line 566
    .line 567
    sget-boolean p1, Lubk;->a:Z

    .line 568
    .line 569
    iget-object p0, p0, Luam;->a:Ljava/lang/Object;

    .line 570
    .line 571
    invoke-interface {p0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 572
    .line 573
    .line 574
    move-result-object p0

    .line 575
    const-string p1, "mdd_migrated_to_offroad"

    .line 576
    .line 577
    invoke-interface {p0, p1, v3}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    .line 578
    .line 579
    .line 580
    move-result-object p0

    .line 581
    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->commit()Z

    .line 582
    .line 583
    .line 584
    return-object v2

    .line 585
    :pswitch_e
    check-cast p1, Ljava/lang/Boolean;

    .line 586
    .line 587
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 588
    .line 589
    .line 590
    move-result p1

    .line 591
    if-eqz p1, :cond_c

    .line 592
    .line 593
    iget-object p0, p0, Luam;->a:Ljava/lang/Object;

    .line 594
    .line 595
    check-cast p0, Ljava/lang/Boolean;

    .line 596
    .line 597
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 598
    .line 599
    .line 600
    move-result p0

    .line 601
    if-nez p0, :cond_d

    .line 602
    .line 603
    :cond_c
    move v3, v4

    .line 604
    :cond_d
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 605
    .line 606
    .line 607
    move-result-object v2

    .line 608
    return-object v2

    .line 609
    :pswitch_f
    check-cast p1, Ljava/lang/Boolean;

    .line 610
    .line 611
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 612
    .line 613
    .line 614
    move-result p1

    .line 615
    if-eqz p1, :cond_e

    .line 616
    .line 617
    iget-object p0, p0, Luam;->a:Ljava/lang/Object;

    .line 618
    .line 619
    check-cast p0, Ljava/lang/Boolean;

    .line 620
    .line 621
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 622
    .line 623
    .line 624
    move-result p0

    .line 625
    if-nez p0, :cond_f

    .line 626
    .line 627
    :cond_e
    move v3, v4

    .line 628
    :cond_f
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 629
    .line 630
    .line 631
    move-result-object v2

    .line 632
    goto :goto_b

    .line 633
    :pswitch_10
    check-cast p1, Ljava/util/List;

    .line 634
    .line 635
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 636
    .line 637
    .line 638
    move-result-object p1

    .line 639
    new-instance v0, Lrrf;

    .line 640
    .line 641
    const/16 v1, 0xd

    .line 642
    .line 643
    invoke-direct {v0, v1}, Lrrf;-><init>(I)V

    .line 644
    .line 645
    .line 646
    new-instance v1, Lsog;

    .line 647
    .line 648
    iget-object p0, p0, Luam;->a:Ljava/lang/Object;

    .line 649
    .line 650
    const/16 v2, 0xb

    .line 651
    .line 652
    invoke-direct {v1, p0, v2}, Lsog;-><init>(Ljava/lang/Object;I)V

    .line 653
    .line 654
    .line 655
    invoke-static {v0, v1}, Lwwd;->a(Ljava/util/function/Function;Ljava/util/function/Function;)Lj$/util/stream/Collector;

    .line 656
    .line 657
    .line 658
    move-result-object p0

    .line 659
    invoke-interface {p1, p0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 660
    .line 661
    .line 662
    move-result-object p0

    .line 663
    move-object v2, p0

    .line 664
    check-cast v2, Lwze;

    .line 665
    .line 666
    goto :goto_b

    .line 667
    :pswitch_11
    check-cast p1, Ljava/util/List;

    .line 668
    .line 669
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 670
    .line 671
    .line 672
    move-result-object p1

    .line 673
    :goto_9
    iget-object v0, p0, Luam;->a:Ljava/lang/Object;

    .line 674
    .line 675
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 676
    .line 677
    .line 678
    move-result v1

    .line 679
    if-eqz v1, :cond_12

    .line 680
    .line 681
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 682
    .line 683
    .line 684
    move-result-object v1

    .line 685
    check-cast v1, Luce;

    .line 686
    .line 687
    iget-object v1, v1, Luce;->b:Ltxq;

    .line 688
    .line 689
    iget-object v2, v1, Ltxq;->o:Laaxu;

    .line 690
    .line 691
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 692
    .line 693
    .line 694
    move-result-object v2

    .line 695
    :goto_a
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 696
    .line 697
    .line 698
    move-result v4

    .line 699
    if-eqz v4, :cond_11

    .line 700
    .line 701
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 702
    .line 703
    .line 704
    move-result-object v4

    .line 705
    check-cast v4, Ltxn;

    .line 706
    .line 707
    iget v5, v1, Ltxq;->j:I

    .line 708
    .line 709
    invoke-static {v5}, La;->at(I)I

    .line 710
    .line 711
    .line 712
    move-result v5

    .line 713
    if-nez v5, :cond_10

    .line 714
    .line 715
    move v5, v3

    .line 716
    :cond_10
    invoke-static {v4, v5}, Lvki;->an(Ltxn;I)Ltya;

    .line 717
    .line 718
    .line 719
    move-result-object v4

    .line 720
    move-object v5, v0

    .line 721
    check-cast v5, Lxad;

    .line 722
    .line 723
    invoke-virtual {v5, v4}, Lxad;->h(Ljava/lang/Object;)V

    .line 724
    .line 725
    .line 726
    goto :goto_a

    .line 727
    :cond_11
    goto :goto_9

    .line 728
    :cond_12
    check-cast v0, Lxad;

    .line 729
    .line 730
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 731
    .line 732
    .line 733
    move-result-object v2

    .line 734
    goto :goto_b

    .line 735
    :pswitch_12
    check-cast p1, Ljava/util/List;

    .line 736
    .line 737
    iget-object p0, p0, Luam;->a:Ljava/lang/Object;

    .line 738
    .line 739
    invoke-interface {p0, p1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 740
    .line 741
    .line 742
    goto :goto_b

    .line 743
    :pswitch_13
    check-cast p1, Ljava/lang/Boolean;

    .line 744
    .line 745
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 746
    .line 747
    .line 748
    iget-object v2, p0, Luam;->a:Ljava/lang/Object;

    .line 749
    .line 750
    :goto_b
    return-object v2

    .line 751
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
